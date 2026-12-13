/**
 * MeusGastos - endpoint de sincronização.
 *
 * Este arquivo é colado no editor do Apps Script (Extensions > Apps Script, dentro do
 * próprio Google Sheets) e implantado como Web App. Não faz parte do build do Android -
 * é referência para colar manualmente. Passo a passo completo em ../SETUP.md.
 */

// Aba Configurações. A linha 1 tem os títulos (fundo preto, letra branca, negrito):
//   A "Login"                 | A2: login do usuário
//   B "Password"              | B2: senha usada para autorizar o app (pode ser alterada à mão)
//   C "Áreas"                 | uma Área por linha, a partir da linha 2
//   D "Cor"                   | cor de fundo da Área da mesma linha (#rrggbb)
//   E "Cor da letra"          | cor da letra da Área da mesma linha (#ffffff ou #000000)
//   F "Formas"                | uma Forma por linha, a partir da linha 2
//   G "Cor"                   | cor de fundo da Forma da mesma linha
//   H "Cor da letra"          | cor da letra da Forma da mesma linha
//   I "Aceita ressarcimento"  | caixa de seleção: a Forma pode receber um ressarcimento
//   J "Esconde ressarcimento" | caixa de seleção: com essa Forma, o app esconde o campo
//                             | "Requer ressarcimento?" (ex.: a Forma de quem já vai pagar)
// Sem cor de fundo (ou com uma cor inválida), vale DEFAULT_ITEM_BACKGROUND. Sem cor da
// letra, ela é branca ou preta, o que contrastar mais com o fundo.
var CONFIG_SHEET_NAME = 'Configurações';
var CONFIG_HEADERS = [
  'Login', 'Password',
  'Áreas', 'Cor', 'Cor da letra',
  'Formas', 'Cor', 'Cor da letra', 'Aceita ressarcimento', 'Esconde ressarcimento'
];
var CONFIG_LOGIN_CELL = 'A2';
var CONFIG_PASSWORD_CELL = 'B2';
var CONFIG_FIRST_DATA_ROW = 2;
var DEFAULT_ITEM_BACKGROUND = '#b7b7b7';

// Nome das abas dos meses: "dezembro/2026" (mês por extenso em pt-BR, barra e ano).
var MONTH_SHEET_NAME_PATTERN = /^[a-zç]+\/\d{4}$/i;

// Meses por extenso em pt-BR, na ordem do ano: usados para ordenar as abas dos meses.
var MONTH_NAMES = [
  'janeiro', 'fevereiro', 'março', 'abril', 'maio', 'junho',
  'julho', 'agosto', 'setembro', 'outubro', 'novembro', 'dezembro'
];

// Código devolvido quando a senha enviada (token) não bate com a célula B2 da aba
// Configurações. O app usa esse código para distinguir "senha errada" de outras falhas.
var ERROR_CODE_UNAUTHORIZED = 'UNAUTHORIZED';

// Código devolvido pela configuração inicial quando a aba Configurações já existe.
var ERROR_CODE_ALREADY_CONFIGURED = 'ALREADY_CONFIGURED';

// Código devolvido quando a linha de ressarcimento a atualizar (ou a aba do mês pedida)
// não é encontrada.
var ERROR_CODE_NOT_FOUND = 'NOT_FOUND';

// Finalização de um mês (tela Detalhes): a aba ganha, no fim, uma linha com as colunas A a
// G mescladas, fundo preto, letra branca em Courier New negrito e o texto CLOSED_MARKER.
// Depois disso o mês fica só para consulta: não aceita linhas novas nem edições.
var CLOSED_MARKER = 'encerrado';
// O mês está encerrado: não aceita linhas novas nem edições.
var ERROR_CODE_MONTH_CLOSED = 'MONTH_CLOSED';
// Ainda há ressarcimentos pendentes (Local "ressarcimento ..." sem Preço) na aba do mês.
var ERROR_CODE_PENDING_REIMBURSEMENTS = 'PENDING_REIMBURSEMENTS';
// Só meses que já terminaram podem ser finalizados.
var ERROR_CODE_MONTH_NOT_PAST = 'MONTH_NOT_PAST';

// Coluna oculta (H) com o ID de cada linha das abas dos meses: um número inteiro
// sequencial (1, 2, 3...), único na planilha toda. O app usa o ID para achar a linha ao
// editar um gasto. Quem gera é sempre o script (ao gravar uma linha nova); linhas sem ID
// válido (antigas, digitadas à mão ou com o ID antigo em texto) ganham um na próxima
// leitura da aba. O próximo número fica nas propriedades do documento (NEXT_ROW_ID).
var ID_COLUMN = 8;
var ID_HEADER = 'ID';
var NEXT_ROW_ID_PROPERTY = 'NEXT_ROW_ID';

// Célula (mesclada com C1) que guarda o total da aba do mês: =SUM(B3:B).
var MONTH_TOTAL_CELL = 'B1';

// Códigos devolvidos ao tentar remover Áreas ou Formas que ainda aparecem em alguma aba
// de mês.
var ERROR_CODE_CATEGORY_IN_USE = 'CATEGORY_IN_USE';
var ERROR_CODE_PAYMENT_METHOD_IN_USE = 'PAYMENT_METHOD_IN_USE';

// Aba usada como modelo para criar as abas de cada mês. Se não existir, é criada
// automaticamente (oculta) na primeira vez. Para mudar o visual das próximas abas, basta
// reexibir e editar esta aba na planilha.
var TEMPLATE_SHEET_NAME = 'modelo';

// Formato da coluna Preço e do total: "€ 13,56" (os separadores seguem a localidade da planilha).
var EURO_FORMAT = '"€ "#,##0.00';

// Fonte usada em todas as células das abas.
var FONT_FAMILY = 'Arial';

// Layout das abas: colunas A-G (Data ... Companhia), 2 linhas de cabeçalho congeladas e
// 10 linhas iniciais. Novas linhas são acrescentadas conforme os gastos chegam.
var COLUMN_COUNT = 7;
var HEADER_ROWS = 2;
var INITIAL_ROW_COUNT = 10;

// Colunas centralizadas horizontalmente: A-D (Data, Preço, Forma, Área).
var CENTERED_COLUMN_COUNT = 4;

// Larguras (em pixels) das colunas Local (E) e Descrição (F) no modelo: a largura padrão
// do Google Sheets (100 px) com 50% e 75% a mais. As demais colunas ficam no padrão.
var PLACE_COLUMN = 5;
var DESCRIPTION_COLUMN = 6;
var PLACE_COLUMN_WIDTH = 150;
var DESCRIPTION_COLUMN_WIDTH = 175;

// Formas iniciais, gravadas nas colunas F a J da aba Configurações quando ainda não há
// nenhuma. A primeira é a que vem marcada no app ao adicionar um gasto. Daí em diante, a
// lista (e as cores da formatação condicional da coluna Forma) vem sempre de lá.
var DEFAULT_PAYMENT_METHODS = [
  { text: 'ActivoBank', background: '#c9daf8', fontColor: '#000000', acceptsReimbursement: true },  // azul-centáurea-claro 3
  { text: 'Revolut', background: '#b7b7b7', fontColor: '#000000', acceptsReimbursement: true },     // cinza-escuro 1
  { text: 'Coverflex', background: '#e06666', fontColor: '#ffffff' },                               // vermelho-claro 1
  { text: 'Thiago', background: '#fce8b2', fontColor: '#000000', hidesReimbursement: true },
  { text: 'Montepio', background: '#ffd966', fontColor: '#000000', acceptsReimbursement: true },    // amarelo-claro 1
  { text: 'Dinheiro', background: '#93c47d', fontColor: '#000000' }                                 // verde-claro 1
];

// Áreas iniciais, gravadas nas colunas C a E da aba Configurações quando ainda não há
// nenhuma. Daí em diante, a lista (e as cores da formatação condicional da coluna Área)
// vem sempre de lá. Cores vivas e letra branca, salvo quando indicado.
var DEFAULT_CATEGORY_COLORS = [
  { text: 'Alimentação', background: '#3d85c6', fontColor: '#ffffff' }, // azul-escuro 1
  { text: 'Comunicação', background: '#660000', fontColor: '#ffffff' }, // vermelho-escuro 3
  { text: 'Documentos', background: '#783f04', fontColor: '#ffffff' },  // laranja-escuro 3
  { text: 'Educação', background: '#38761d', fontColor: '#ffffff' },    // verde-escuro 2
  { text: 'Escritório', background: '#134f5c', fontColor: '#ffffff' },  // ciano, letra preta-escuro 2
  { text: 'Lanche', background: '#cc0000', fontColor: '#ffffff' },      // vermelho-escuro 1
  { text: 'Lazer', background: '#00be00', fontColor: '#ffffff' },
  { text: 'Moradia', background: '#7f6000', fontColor: '#ffffff' },     // amarelo-escuro 3
  { text: 'Objetos', background: '#6f7e1f', fontColor: '#ffffff' },
  { text: 'Outro', background: '#ff9900', fontColor: '#ffffff' },       // laranja
  { text: 'Presente', background: '#00ffff', fontColor: '#000000' },    // ciano, letra preta
  { text: 'Previdência', background: '#674ea7', fontColor: '#ffffff' }, // roxo-escuro 1
  { text: 'Saúde', background: '#cc4125', fontColor: '#ffffff' },       // vermelho-cereja-claro 1
  { text: 'Transporte', background: '#073763', fontColor: '#ffffff' },  // azul-escuro 3
  { text: 'Vestuário', background: '#666666', fontColor: '#ffffff' },   // cinza-escuro 3
  { text: 'Viagem', background: '#ff00ff', fontColor: '#ffffff' }       // magenta
];

// As duas listas editáveis da aba Configurações. Cada uma ocupa colunas seguidas a partir
// de configColumn (nome, fundo, letra e, nas Formas, as caixas de seleção de flags) e
// alimenta uma coluna das abas dos meses (monthColumn), com lista suspensa e cores.
var CATEGORY_LIST = {
  itemLabel: 'Área',
  responseKey: 'categories',
  configColumn: 3,      // C
  flags: [],
  monthColumn: 4,       // D
  monthRange: 'D3:D',
  inUseCode: ERROR_CODE_CATEGORY_IN_USE,
  defaults: DEFAULT_CATEGORY_COLORS
};
var PAYMENT_METHOD_LIST = {
  itemLabel: 'Forma',
  responseKey: 'paymentMethods',
  configColumn: 6,      // F
  flags: ['acceptsReimbursement', 'hidesReimbursement'],
  monthColumn: 3,       // C
  monthRange: 'C3:C',
  inUseCode: ERROR_CODE_PAYMENT_METHOD_IN_USE,
  defaults: DEFAULT_PAYMENT_METHODS
};
var CONFIG_LISTS = [CATEGORY_LIST, PAYMENT_METHOD_LIST];

/**
 * POST { token, month: "dezembro/2026", rows: [[Data, Preço, Forma, Área, Local, Descrição], ...] }
 * Grava as linhas na aba do mês. Se a aba ainda não existir, ela é criada a partir do
 * modelo antes da gravação.
 */
function doPost(e) {
  // Evita que dois envios simultâneos criem a mesma aba duas vezes.
  var lock = LockService.getScriptLock();
  lock.waitLock(30000);
  try {
    var data = JSON.parse(e.postData.contents);

    // Ações sem senha (token): a configuração inicial e o login com as credenciais que já
    // estão na planilha. As duas conferem login e senha por conta própria.
    if (data.action === 'setupCredentials') {
      return setupCredentials(data.login, data.password);
    }

    if (data.action === 'signIn') {
      return signIn(data.login, data.password);
    }

    // Todas as outras precisam trazer, no token, a senha atual da célula B2.
    if (!isAuthorized(data.token)) {
      return unauthorizedResponse();
    }

    if (data.action === 'verifyPassword') {
      // Chegar aqui já significa que o token é a senha da B2.
      return jsonResponse({ ok: true });
    }

    if (data.action === 'changePassword') {
      return changePassword(data.newPassword);
    }

    if (data.action === 'changeLogin') {
      return changeLogin(data.newLogin);
    }

    if (data.action === 'settleReimbursement') {
      return settleReimbursement(data);
    }

    if (data.action === 'getCategories') {
      return getListResponse(CATEGORY_LIST);
    }

    if (data.action === 'setCategories') {
      return setList(CATEGORY_LIST, data.categories);
    }

    if (data.action === 'getPaymentMethods') {
      return getListResponse(PAYMENT_METHOD_LIST);
    }

    if (data.action === 'setPaymentMethods') {
      return setList(PAYMENT_METHOD_LIST, data.paymentMethods);
    }

    if (data.action === 'getMonthSheets') {
      return getMonthSheets();
    }

    if (data.action === 'getMonthTotal') {
      return getMonthTotal(data.month);
    }

    if (data.action === 'updateExpenses') {
      return updateExpenses(data.edits);
    }

    if (data.action === 'closeMonth') {
      return closeMonth(data.month);
    }

    var month = String(data.month || '').trim().toLowerCase();
    if (!month) {
      return jsonResponse({ ok: false, error: 'campo month ausente (formato MMMM/yyyy, ex.: dezembro/2026)' });
    }

    var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
    var existing = findSheetByMonth(spreadsheet, month);
    if (existing && isMonthClosed(existing)) {
      return jsonResponse({ ok: false, code: ERROR_CODE_MONTH_CLOSED, error: 'o mês ' + month + ' está encerrado' });
    }
    var sheet = getOrCreateMonthSheet(spreadsheet, month);

    var rows = data.rows || [];
    var ids = [];
    rows.forEach(function (row) {
      // Colunas A-F: Data, Preço, Forma, Área, Local, Descrição. O ID (coluna H) é
      // gerado aqui e devolvido ao app, na mesma ordem das linhas.
      // O app envia o preço como texto ("13,56"); gravamos como número para o formato
      // em euro e a soma do total funcionarem. Preço vazio (ex.: linha de ressarcimento)
      // fica com a célula vazia, e não € 0,00.
      var values = row.slice(0, 6);
      var amount = parseAmount(values[1]);
      values[1] = amount === null ? '' : signedAmountForPlace(values[4], amount);
      var id = nextRowId(spreadsheet);
      // G (Companhia) fica vazia; H recebe o ID.
      values.push('', id);
      appendFormattedRow(sheet, values);
      ids.push(String(id));
    });

    return jsonResponse({ ok: true, inserted: rows.length, ids: ids });
  } catch (err) {
    return jsonResponse({ ok: false, error: String(err) });
  } finally {
    lock.releaseLock();
  }
}

/**
 * GET sem parâmetros: teste simples da implantação (colar a URL no navegador).
 * GET com ?login=...: se o login for o da aba Configurações (A2), devolve a senha (B2):
 *   { ok: true, password: "..." }
 * GET com ?token=...&month=novembro/2026: devolve os gastos da aba com esse nome
 * (formato MMMM/yyyy, em português do Brasil), em JSON:
 *   { ok: true, month: "novembro/2026", closed: false, expenses: [{ id, date: "yyyy-MM-dd", amount: 12.34, paymentMethod, category, place, description }] }
 * closed = true quando o mês foi finalizado (a aba tem a linha "encerrado").
 * Linhas de gasto sem ID válido na coluna H (antigas ou digitadas à mão) ganham um agora.
 * Se a aba não existir, devolve a lista vazia. Linhas sem uma data válida na coluna A
 * (cabeçalhos, totais, linhas vazias) são ignoradas.
 */
function doGet(e) {
  var params = e && e.parameter ? e.parameter : {};
  if (!params.token && params.login) {
    return passwordForLogin(params.login);
  }
  if (!params.token) {
    return ContentService
      .createTextOutput('MeusGastos Apps Script está no ar.')
      .setMimeType(ContentService.MimeType.TEXT);
  }

  // A leitura também grava (IDs das linhas que ainda não têm): evita disputar com um envio.
  var lock = LockService.getScriptLock();
  lock.waitLock(30000);
  try {
    if (!isAuthorized(params.token)) {
      return unauthorizedResponse();
    }

    var month = String(params.month || '').trim().toLowerCase();
    if (!month) {
      return jsonResponse({ ok: false, error: 'parâmetro month ausente (formato MMMM/yyyy, ex.: novembro/2026)' });
    }

    var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
    var sheet = findSheetByMonth(spreadsheet, month);
    if (!sheet) {
      return jsonResponse({ ok: true, month: month, closed: false, expenses: [] });
    }

    var timeZone = spreadsheet.getSpreadsheetTimeZone();
    var expenses = [];
    var lastRow = sheet.getLastRow();
    if (lastRow >= 1) {
      ensureIdColumn(sheet);
      // Colunas A-F: Data, Valor, Forma, Área, Local, Descrição; H: ID.
      var values = sheet.getRange(1, 1, lastRow, ID_COLUMN).getValues();
      values.forEach(function (row, index) {
        var date = parseDate(row[0]);
        if (!date) return;

        var id = row[ID_COLUMN - 1];
        if (!isRowId(id)) {
          id = nextRowId(spreadsheet);
          sheet.getRange(index + 1, ID_COLUMN).setValue(id);
        }
        id = String(Number(id));

        expenses.push({
          id: id,
          date: Utilities.formatDate(date, timeZone, 'yyyy-MM-dd'),
          amount: parseAmount(row[1]),
          paymentMethod: String(row[2]).trim(),
          category: String(row[3]).trim(),
          place: String(row[4]).trim(),
          description: String(row[5]).trim()
        });
      });
    }

    return jsonResponse({ ok: true, month: month, closed: isMonthClosed(sheet), expenses: expenses });
  } catch (err) {
    return jsonResponse({ ok: false, error: String(err) });
  } finally {
    lock.releaseLock();
  }
}

// region Abas dos meses (tela Detalhes)

/**
 * POST { token, action: "getMonthSheets" }
 * Nomes das abas dos meses ("dezembro/2026"), em minúsculas, e quais delas estão
 * encerradas (finalizadas):
 *   { ok: true, months: ["dezembro/2026", "novembro/2026", ...], closed: ["outubro/2026"] }
 */
function getMonthSheets() {
  var sheets = monthSheets(SpreadsheetApp.getActiveSpreadsheet());
  var months = sheets.map(function (sheet) {
    return sheet.getName().trim().toLowerCase();
  });
  var closed = sheets.filter(isMonthClosed).map(function (sheet) {
    return sheet.getName().trim().toLowerCase();
  });
  return jsonResponse({ ok: true, months: months, closed: closed });
}

/**
 * POST { token, action: "getMonthTotal", month: "dezembro/2026" }
 * Só o total da aba (célula B1, mesclada com C1), sem ler os gastos:
 *   { ok: true, month: "dezembro/2026", total: "1234.56" }
 * O total vai como texto com duas casas e ponto decimal, para o app não perder precisão.
 * Célula vazia ou que não é um número: total = null. Aba inexistente: code = NOT_FOUND.
 */
function getMonthTotal(rawMonth) {
  var month = String(rawMonth || '').trim().toLowerCase();
  var sheet = findSheetByMonth(SpreadsheetApp.getActiveSpreadsheet(), month);
  if (!sheet) {
    return jsonResponse({
      ok: false,
      code: ERROR_CODE_NOT_FOUND,
      error: 'aba "' + month + '" não encontrada'
    });
  }
  var total = parseAmount(sheet.getRange(MONTH_TOTAL_CELL).getValue());
  return jsonResponse({ ok: true, month: month, total: total === null ? null : total.toFixed(2) });
}

// endregion

// region Finalização do mês (tela Detalhes)

/**
 * POST { token, action: "closeMonth", month: "novembro/2026" }
 * Finaliza o mês: acrescenta no fim da aba a linha "encerrado" (A a G mescladas, fundo
 * preto, letra branca em Courier New negrito). Depois disso a aba fica só para consulta:
 * o envio de linhas novas, as edições e os ressarcimentos são recusados com
 * ERROR_CODE_MONTH_CLOSED. Recusa também:
 * - aba inexistente: ERROR_CODE_NOT_FOUND;
 * - mês atual ou futuro: ERROR_CODE_MONTH_NOT_PAST;
 * - aba com ressarcimentos pendentes (Local "ressarcimento ..." sem Preço):
 *   ERROR_CODE_PENDING_REIMBURSEMENTS, com quantos em "pending".
 * Em seguida, todas as linhas abaixo dela são excluídas: a "encerrado" é a última linha da
 * aba. Um mês já encerrado responde ok, só excluindo o que estiver abaixo da linha.
 */
function closeMonth(rawMonth) {
  var month = String(rawMonth || '').trim().toLowerCase();
  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  var sheet = month ? findSheetByMonth(spreadsheet, month) : null;
  if (!sheet) {
    return jsonResponse({ ok: false, code: ERROR_CODE_NOT_FOUND, error: 'aba "' + month + '" não encontrada' });
  }
  if (isMonthClosed(sheet)) {
    // Já encerrado: só garante que a linha "encerrado" seja a última da aba.
    deleteRowsBelowClosed(sheet);
    return jsonResponse({ ok: true, alreadyClosed: true });
  }

  var timeZone = spreadsheet.getSpreadsheetTimeZone();
  var currentKey = Number(Utilities.formatDate(new Date(), timeZone, 'yyyy')) * 12 +
    Number(Utilities.formatDate(new Date(), timeZone, 'M')) - 1;
  if (monthSheetKey(sheet) >= currentKey) {
    return jsonResponse({ ok: false, code: ERROR_CODE_MONTH_NOT_PAST, error: 'só meses que já terminaram podem ser finalizados' });
  }

  var pending = pendingReimbursementCount(sheet);
  if (pending > 0) {
    return jsonResponse({
      ok: false,
      code: ERROR_CODE_PENDING_REIMBURSEMENTS,
      pending: pending,
      error: 'o mês ainda tem ' + pending + ' ressarcimento(s) pendente(s)'
    });
  }

  appendClosedRow(sheet);
  return jsonResponse({ ok: true });
}

/** true se a aba do mês tem a linha "encerrado" (CLOSED_MARKER na coluna A). */
function isMonthClosed(sheet) {
  var lastRow = sheet.getLastRow();
  if (lastRow < 1) return false;
  return sheet.getRange(1, 1, lastRow, 1).getValues().some(function (row) {
    return String(row[0]).trim().toLowerCase() === CLOSED_MARKER;
  });
}

/** Quantas linhas de ressarcimento (Local "ressarcimento ...") estão sem Preço na aba. */
function pendingReimbursementCount(sheet) {
  var lastRow = sheet.getLastRow();
  if (lastRow <= HEADER_ROWS) return 0;
  // Colunas A-F: Data, Preço, Forma, Área, Local, Descrição.
  return sheet.getRange(HEADER_ROWS + 1, 1, lastRow - HEADER_ROWS, 6).getValues()
    .filter(function (row) {
      return isReimbursementPlace(row[4]) && parseAmount(row[1]) === null;
    }).length;
}

/**
 * Acrescenta, depois da última linha preenchida, a linha "encerrado": colunas A a G
 * mescladas, fundo preto, letra branca em Courier New negrito, centralizada. A linha não
 * tem data, então a leitura da aba (doGet) a ignora como gasto. Depois, as linhas abaixo
 * dela são excluídas: a "encerrado" fica sendo a última linha da aba.
 */
function appendClosedRow(sheet) {
  var row = sheet.getLastRow() + 1;
  if (row > sheet.getMaxRows()) {
    sheet.insertRowsAfter(sheet.getMaxRows(), row - sheet.getMaxRows());
  }
  var range = sheet.getRange(row, 1, 1, COLUMN_COUNT);
  range.clearDataValidations();
  range.clearContent();
  range.merge();
  range
    .setValue(CLOSED_MARKER)
    .setBackground('#000000')
    .setFontColor('#ffffff')
    .setFontFamily('Courier New')
    .setFontWeight('bold')
    .setHorizontalAlignment('center');
  deleteRowsBelowClosed(sheet);
}

/**
 * Exclui todas as linhas abaixo da linha "encerrado" (as vazias que sobram do modelo e
 * qualquer outra), para que ela seja a última linha da aba. Sem a linha, nada muda.
 */
function deleteRowsBelowClosed(sheet) {
  var lastRow = sheet.getLastRow();
  if (lastRow < 1) return;
  var values = sheet.getRange(1, 1, lastRow, 1).getValues();
  var closedRow = 0;
  for (var i = values.length - 1; i >= 0; i--) {
    if (String(values[i][0]).trim().toLowerCase() === CLOSED_MARKER) {
      closedRow = i + 1;
      break;
    }
  }
  if (!closedRow) return;
  var maxRows = sheet.getMaxRows();
  if (maxRows > closedRow) sheet.deleteRows(closedRow + 1, maxRows - closedRow);
}

// endregion

// region Edição de gastos (coluna de ID)

/**
 * Garante a coluna H (ID) na aba do mês: cria a coluna se a aba terminar em G (o modelo
 * tem só A-G), põe o título "ID" em H2 e deixa a coluna oculta.
 */
function ensureIdColumn(sheet) {
  if (sheet.getMaxColumns() < ID_COLUMN) {
    sheet.insertColumnsAfter(sheet.getMaxColumns(), ID_COLUMN - sheet.getMaxColumns());
  }
  var header = sheet.getRange(HEADER_ROWS, ID_COLUMN);
  if (String(header.getValue()).trim() === '') header.setValue(ID_HEADER);
  sheet.hideColumns(ID_COLUMN);
}

/**
 * POST { token, action: "updateExpenses", edits: [{ id, month: "dezembro/2026", row: [Data, Preço, Forma, Área, Local, Descrição] }] }
 * Grava as colunas A-F de cada linha achada pelo ID (coluna H). Procura primeiro na aba de
 * "month" e, se não achar, em todas as abas dos meses. Resposta:
 *   { ok: true, updated: 2, notFound: ["id..."] }
 * IDs não encontrados (ex.: linha apagada à mão) só voltam em notFound.
 */
function updateExpenses(edits) {
  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  var updated = 0;
  var notFound = [];
  var closed = [];
  (edits || []).forEach(function (edit) {
    var id = String(edit.id || '').trim();
    var location = id ? findRowById(spreadsheet, id, String(edit.month || '').trim().toLowerCase()) : null;
    if (!location) {
      notFound.push(id);
      return;
    }
    // Mês encerrado: só para consulta, a linha não muda.
    if (isMonthClosed(location.sheet)) {
      closed.push(id);
      return;
    }
    var values = (edit.row || []).slice(0, 6);
    while (values.length < 6) values.push('');
    var amount = parseAmount(values[1]);
    values[1] = amount === null ? '' : signedAmountForPlace(values[4], amount);
    location.sheet.getRange(location.row, 1, 1, 6).setValues([values]);
    location.sheet.getRange(location.row, 2).setNumberFormat(EURO_FORMAT);
    updated++;
  });
  return jsonResponse({ ok: true, updated: updated, notFound: notFound, closed: closed });
}

/** true se o valor é um ID válido: número inteiro maior que zero. */
function isRowId(value) {
  var text = String(value).trim();
  return /^[0-9]+$/.test(text) && Number(text) > 0;
}

/**
 * Próximo ID (e já reserva o seguinte). Se a propriedade não existir (primeira vez ou
 * apagada), recomeça depois do maior ID que já está nas abas dos meses. Quem chama já
 * segura o LockService (doPost/doGet/onEdit), então dois pedidos não pegam o mesmo número.
 */
function nextRowId(spreadsheet) {
  var properties = PropertiesService.getDocumentProperties();
  var next = parseInt(properties.getProperty(NEXT_ROW_ID_PROPERTY), 10);
  if (!(next > 0)) next = maxRowId(spreadsheet) + 1;
  properties.setProperty(NEXT_ROW_ID_PROPERTY, String(next + 1));
  return next;
}

/** Maior ID (coluna H) em todas as abas dos meses; 0 se não houver nenhum. */
function maxRowId(spreadsheet) {
  var max = 0;
  monthSheets(spreadsheet).forEach(function (sheet) {
    var lastRow = sheet.getLastRow();
    if (lastRow < 1 || sheet.getMaxColumns() < ID_COLUMN) return;
    sheet.getRange(1, ID_COLUMN, lastRow, 1).getValues().forEach(function (row) {
      if (isRowId(row[0])) max = Math.max(max, Number(row[0]));
    });
  });
  return max;
}

/** { sheet, row } da linha com o ID na coluna H, ou null. Começa pela aba [monthHint]. */
function findRowById(spreadsheet, id, monthHint) {
  var hinted = monthHint ? findSheetByMonth(spreadsheet, monthHint) : null;
  var sheets = monthSheets(spreadsheet).filter(function (sheet) { return sheet !== hinted; });
  if (hinted) sheets.unshift(hinted);
  for (var s = 0; s < sheets.length; s++) {
    var sheet = sheets[s];
    var lastRow = sheet.getLastRow();
    if (lastRow < 1 || sheet.getMaxColumns() < ID_COLUMN) continue;
    var ids = sheet.getRange(1, ID_COLUMN, lastRow, 1).getValues();
    for (var r = 0; r < ids.length; r++) {
      if (isRowId(ids[r][0]) && String(Number(ids[r][0])) === id) return { sheet: sheet, row: r + 1 };
    }
  }
  return null;
}

// endregion

// region Configurações

/**
 * Execute esta função uma vez pelo editor do Apps Script (selecione-a e clique em
 * "Executar") para criar a aba Configurações. Depois, preencha A2 (login) e B2 (senha)
 * na própria planilha. Se a aba já existir, nada é alterado (a não ser converter o
 * formato antigo, ver migrateLegacyConfigSheet).
 */
function createConfigSheet() {
  ensureConfigSheet(SpreadsheetApp.getActiveSpreadsheet());
}

/**
 * Aba Configurações, já no formato atual (ver o comentário de CONFIG_HEADERS), ou null se
 * ainda não existir. Uma aba no formato antigo é convertida na primeira leitura.
 */
function getConfigSheet(spreadsheet) {
  var sheet = spreadsheet.getSheetByName(CONFIG_SHEET_NAME);
  if (sheet) {
    migrateLegacyConfigSheet(spreadsheet, sheet);
    ensureConfigHeaders(sheet);
  }
  return sheet;
}

/**
 * Garante os títulos da linha 1 (fundo preto, letra branca, negrito). Uma aba criada antes
 * de alguma coluna (ex.: as Formas, de F a J) ganha os títulos que faltam; as Formas
 * iniciais são gravadas na primeira leitura (readList).
 */
function ensureConfigHeaders(sheet) {
  var headers = sheet.getRange(1, 1, 1, CONFIG_HEADERS.length);
  var current = headers.getValues()[0];
  var complete = CONFIG_HEADERS.every(function (title, index) {
    return String(current[index]).trim() === title;
  });
  if (complete) return;
  styleConfigHeaders(headers.setValues([CONFIG_HEADERS]));
}

/** Títulos da aba Configurações: fundo preto, letra branca, negrito. */
function styleConfigHeaders(range) {
  range
    .setBackground('#000000')
    .setFontColor('#ffffff')
    .setFontWeight('bold');
}

/**
 * Garante a aba Configurações no formato atual. Se ainda não existir, cria com os
 * títulos na linha 1, A2/B2 vazios (em formato de texto, para que uma senha só com
 * números não vire número), as Áreas iniciais em C a E e as Formas iniciais em F a J.
 */
function ensureConfigSheet(spreadsheet) {
  var sheet = getConfigSheet(spreadsheet);
  if (sheet) return sheet;

  sheet = spreadsheet.insertSheet(CONFIG_SHEET_NAME, spreadsheet.getSheets().length);
  writeConfigSheet(sheet, '', '', defaultListItems(CATEGORY_LIST), defaultListItems(PAYMENT_METHOD_LIST));
  removeUnusedDefaultSheets(spreadsheet);
  sortSheets(spreadsheet);
  return sheet;
}

/**
 * Escreve a aba inteira: títulos (fundo preto, letra branca, negrito), login em A2,
 * senha em B2, as Áreas em C a E e as Formas em F a J, a partir da linha 2.
 */
function writeConfigSheet(sheet, login, password, categories, paymentMethods) {
  sheet.clear();
  styleConfigHeaders(sheet.getRange(1, 1, 1, CONFIG_HEADERS.length).setValues([CONFIG_HEADERS]));
  sheet.setFrozenRows(1);
  sheet.getRange(CONFIG_LOGIN_CELL).setNumberFormat('@').setValue(login);
  sheet.getRange(CONFIG_PASSWORD_CELL).setNumberFormat('@').setValue(password);
  writeList(sheet, CATEGORY_LIST, categories);
  writeList(sheet, PAYMENT_METHOD_LIST, paymentMethods);
}

/**
 * Converte a aba do formato antigo (A1 "Chave" / B1 "Valor", login em B2, senha em B3 e
 * Áreas em B4 no formato "Nome:#fundo:#letra;...") para o formato atual, mantendo login,
 * senha e Áreas. Não faz nada se a aba já estiver no formato atual.
 */
function migrateLegacyConfigSheet(spreadsheet, sheet) {
  if (String(sheet.getRange('A1').getValue()).trim() !== 'Chave') return;

  var legacy = {};
  var lastRow = sheet.getLastRow();
  if (lastRow >= 2) {
    sheet.getRange(2, 1, lastRow - 1, 2).getValues().forEach(function (row) {
      legacy[String(row[0]).trim()] = String(row[1]).trim();
    });
  }
  var categories = parseLegacyCategories(legacy['Áreas']);
  if (categories.length === 0) categories = defaultListItems(CATEGORY_LIST);
  var paymentMethods = defaultListItems(PAYMENT_METHOD_LIST);

  writeConfigSheet(sheet, legacy['Login'] || '', legacy['Password'] || '', categories, paymentMethods);
  // As listas suspensas das abas passam a ler as colunas C e F desta aba.
  applyListToSheets(spreadsheet, CATEGORY_LIST, categories, false);
  applyListToSheets(spreadsheet, PAYMENT_METHOD_LIST, paymentMethods, false);
}

/** Login (A2) da aba Configurações, ou '' se a aba não existir. */
function getLogin() {
  var sheet = getConfigSheet(SpreadsheetApp.getActiveSpreadsheet());
  return sheet ? String(sheet.getRange(CONFIG_LOGIN_CELL).getValue()).trim() : '';
}

/** Senha (B2) da aba Configurações, ou '' se a aba não existir. */
function getPassword() {
  var sheet = getConfigSheet(SpreadsheetApp.getActiveSpreadsheet());
  return sheet ? String(sheet.getRange(CONFIG_PASSWORD_CELL).getValue()).trim() : '';
}

/** Grava [value] em [cell] (A2 ou B2) da aba Configurações, como texto. */
function setConfigCell(cell, value) {
  var sheet = ensureConfigSheet(SpreadsheetApp.getActiveSpreadsheet());
  sheet.getRange(cell).setNumberFormat('@').setValue(value);
}

/**
 * POST { action: 'changePassword', token: <senha atual>, newPassword: <nova senha> }.
 * A senha atual já foi conferida em doPost (isAuthorized); aqui só troca a célula B2.
 */
function changePassword(newPassword) {
  var password = String(newPassword || '');
  if (!password.trim()) {
    return jsonResponse({ ok: false, error: 'campo newPassword ausente' });
  }
  setConfigCell(CONFIG_PASSWORD_CELL, password);
  return jsonResponse({ ok: true });
}

/**
 * POST { action: 'setupCredentials', login, password }: configuração inicial feita pelo app.
 * Se a aba Configurações ainda não existe, cria (mesmo modelo de createConfigSheet) e
 * grava login em A2 e senha em B2. Se já existe, não mexe em nada e devolve
 * ERROR_CODE_ALREADY_CONFIGURED: com ok = true se o login e a senha enviados forem os
 * mesmos da planilha (o app então só salva as credenciais), ou ok = false se não forem.
 */
function setupCredentials(login, password) {
  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  if (spreadsheet.getSheetByName(CONFIG_SHEET_NAME)) {
    if (credentialsMatch(login, password)) {
      return jsonResponse({ ok: true, code: ERROR_CODE_ALREADY_CONFIGURED });
    }
    return jsonResponse({
      ok: false,
      code: ERROR_CODE_ALREADY_CONFIGURED,
      error: 'a aba ' + CONFIG_SHEET_NAME + ' já existe'
    });
  }

  var trimmedLogin = String(login || '').trim();
  var newPassword = String(password || '');
  if (!trimmedLogin || !newPassword.trim()) {
    return jsonResponse({ ok: false, error: 'login e senha são obrigatórios' });
  }

  ensureConfigSheet(spreadsheet);
  setConfigCell(CONFIG_LOGIN_CELL, trimmedLogin);
  setConfigCell(CONFIG_PASSWORD_CELL, newPassword);
  return jsonResponse({ ok: true });
}

/**
 * POST { action: 'signIn', login, password }: confere se login (A2) e senha (B2) são os da
 * aba Configurações, sem alterar nada. Usado pelo app para entrar com credenciais que já
 * estão na planilha. Errados (ou planilha sem credenciais): ERROR_CODE_UNAUTHORIZED.
 */
function signIn(login, password) {
  if (!credentialsMatch(login, password)) {
    return jsonResponse({ ok: false, code: ERROR_CODE_UNAUTHORIZED, error: 'login ou senha inválidos' });
  }
  return jsonResponse({ ok: true });
}

/**
 * true se [login] (sem espaços nas pontas) e [password] forem os da aba Configurações.
 * Com a senha ainda vazia na planilha, nunca confere.
 */
function credentialsMatch(login, password) {
  var expectedPassword = getPassword();
  return expectedPassword !== '' &&
    String(login || '').trim() === getLogin() &&
    String(password || '') === expectedPassword;
}

/**
 * POST { action: 'changeLogin', token: <senha da B2>, newLogin: <novo login> }.
 * A senha já foi conferida em doPost (isAuthorized); aqui só troca a célula A2.
 */
function changeLogin(newLogin) {
  var login = String(newLogin || '').trim();
  if (!login) {
    return jsonResponse({ ok: false, error: 'campo newLogin ausente' });
  }
  setConfigCell(CONFIG_LOGIN_CELL, login);
  return jsonResponse({ ok: true });
}

/**
 * POST { action: 'settleReimbursement', token, month, date (yyyy-MM-dd), category, place,
 * description, amount ("12,34"), paymentMethod, newDate ("08/dez/2026") }.
 *
 * Procura, na aba de month, a primeira linha de ressarcimento (Preço e Forma vazios) com
 * a mesma Data, Área, Local e Descrição, e preenche Data (a de hoje, newDate), Preço (em
 * euro) e Forma. A linha fica onde está (logo abaixo do gasto original), mesmo que a
 * nova data seja de outro mês: é a posição que liga o ressarcimento ao gasto. Se não
 * achar a linha, devolve ERROR_CODE_NOT_FOUND e não altera nada.
 */
function settleReimbursement(data) {
  var month = String(data.month || '').trim().toLowerCase();
  var newDate = String(data.newDate || '').trim();
  var amount = parseAmount(data.amount);
  // Ressarcimento entra sempre negativo (é dinheiro que volta): 3,00 ou -3,00 viram -3,00.
  if (amount !== null) amount = -Math.abs(amount);
  var paymentMethod = String(data.paymentMethod || '').trim();
  if (!month || !newDate || amount === null || !paymentMethod) {
    return jsonResponse({
      ok: false,
      error: 'campos month, newDate, amount e paymentMethod são obrigatórios'
    });
  }

  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  var sheet = findSheetByMonth(spreadsheet, month);
  if (!sheet) {
    return jsonResponse({ ok: false, code: ERROR_CODE_NOT_FOUND, error: 'aba ' + month + ' não encontrada' });
  }
  if (isMonthClosed(sheet)) {
    return jsonResponse({ ok: false, code: ERROR_CODE_MONTH_CLOSED, error: 'o mês ' + month + ' está encerrado' });
  }

  var timeZone = spreadsheet.getSpreadsheetTimeZone();
  var lastRow = sheet.getLastRow();
  if (lastRow > HEADER_ROWS) {
    // Colunas A-F: Data, Preço, Forma, Área, Local, Descrição.
    var values = sheet.getRange(HEADER_ROWS + 1, 1, lastRow - HEADER_ROWS, 6).getValues();
    for (var i = 0; i < values.length; i++) {
      var row = values[i];
      var date = parseDate(row[0]);
      if (!date || Utilities.formatDate(date, timeZone, 'yyyy-MM-dd') !== String(data.date)) continue;
      if (String(row[1]).trim() !== '' || String(row[2]).trim() !== '') continue;
      if (String(row[3]).trim() !== String(data.category || '').trim()) continue;
      if (String(row[4]).trim() !== String(data.place || '').trim()) continue;
      if (String(row[5]).trim() !== String(data.description || '').trim()) continue;

      var rowNumber = HEADER_ROWS + 1 + i;
      // Atualiza a linha onde ela está (Data, Preço e Forma são A, B e C).
      sheet.getRange(rowNumber, 1, 1, 3).setValues([[newDate, amount, paymentMethod]]);
      sheet.getRange(rowNumber, 2).setNumberFormat(EURO_FORMAT);
      return jsonResponse({ ok: true });
    }
  }
  return jsonResponse({ ok: false, code: ERROR_CODE_NOT_FOUND, error: 'linha de ressarcimento não encontrada' });
}

function unauthorizedResponse() {
  return jsonResponse({ ok: false, code: ERROR_CODE_UNAUTHORIZED, error: 'senha inválida' });
}

/** true se [token] for igual à senha (B2) da aba Configurações. */
function isAuthorized(token) {
  var password = getPassword();
  return password !== '' && String(token || '') === password;
}

/** Resposta do GET ?login=...: a senha, se o login conferir com o da planilha. */
function passwordForLogin(login) {
  try {
    var expectedLogin = getLogin();
    var password = getPassword();
    if (!expectedLogin || !password) {
      return jsonResponse({ ok: false, error: 'login ou senha não configurados na aba ' + CONFIG_SHEET_NAME });
    }
    if (String(login).trim() !== expectedLogin) {
      return jsonResponse({ ok: false, error: 'login inválido' });
    }
    return jsonResponse({ ok: true, password: password });
  } catch (err) {
    return jsonResponse({ ok: false, error: String(err) });
  }
}

// endregion

// region Áreas e Formas

/** { ok: true, <responseKey>: [...] } com a lista de [spec] (CATEGORY_LIST ou PAYMENT_METHOD_LIST). */
function getListResponse(spec) {
  var response = { ok: true };
  response[spec.responseKey] = readList(spec);
  return jsonResponse(response);
}

/** Quantas colunas a lista ocupa na aba Configurações: nome, fundo, letra e as flags. */
function listColumnCount(spec) {
  return 3 + spec.flags.length;
}

/**
 * Itens da lista [spec] na aba Configurações, na ordem das linhas:
 *   [{ name, background: "#rrggbb", fontColor: "#rrggbb", <flags>: true/false }, ...]
 * Linhas sem nome são ignoradas, assim como nomes repetidos. Se não houver nenhum item
 * (aba criada antes da lista, ou colunas apagadas à mão), grava os iniciais e os devolve.
 */
function readList(spec) {
  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  var sheet = getConfigSheet(spreadsheet);
  if (!sheet) return defaultListItems(spec);

  var items = [];
  var seen = {};
  var lastRow = sheet.getLastRow();
  if (lastRow >= CONFIG_FIRST_DATA_ROW) {
    sheet.getRange(CONFIG_FIRST_DATA_ROW, spec.configColumn, lastRow - 1, listColumnCount(spec))
      .getValues()
      .forEach(function (row) {
        var name = String(row[0]).trim();
        if (!name || seen[name.toLowerCase()]) return;
        seen[name.toLowerCase()] = true;
        var background = normalizeHexColor(row[1]) || DEFAULT_ITEM_BACKGROUND;
        var item = {
          name: name,
          background: background,
          fontColor: normalizeHexColor(row[2]) || contrastingFontColor(background)
        };
        spec.flags.forEach(function (flag, index) {
          item[flag] = isChecked(row[3 + index]);
        });
        items.push(item);
      });
  }
  if (items.length > 0) return items;

  items = defaultListItems(spec);
  writeList(sheet, spec, items);
  return items;
}

/**
 * Escreve a lista [spec] na aba Configurações (a partir da linha 2), apagando o que
 * estava nas colunas dela. As flags viram caixas de seleção. Cada nome fica pintado com
 * as suas cores, como uma legenda.
 */
function writeList(sheet, spec, items) {
  var columnCount = listColumnCount(spec);
  var lastRow = Math.max(sheet.getLastRow(), CONFIG_FIRST_DATA_ROW);
  sheet.getRange(CONFIG_FIRST_DATA_ROW, spec.configColumn, lastRow - 1, columnCount).clear();
  if (items.length === 0) return;

  sheet.getRange(CONFIG_FIRST_DATA_ROW, spec.configColumn, items.length, 3).setNumberFormat('@');
  if (spec.flags.length > 0) {
    sheet.getRange(CONFIG_FIRST_DATA_ROW, spec.configColumn + 3, items.length, spec.flags.length)
      .insertCheckboxes();
  }
  sheet.getRange(CONFIG_FIRST_DATA_ROW, spec.configColumn, items.length, columnCount)
    .setValues(items.map(function (item) {
      return [item.name, item.background, item.fontColor].concat(
        spec.flags.map(function (flag) { return item[flag] === true; })
      );
    }));
  paintListNames(sheet, spec, items);
}

/** Pinta cada nome da lista [spec] com o fundo e a letra do seu item. */
function paintListNames(sheet, spec, items) {
  if (items.length === 0) return;
  sheet.getRange(CONFIG_FIRST_DATA_ROW, spec.configColumn, items.length, 1)
    .setBackgrounds(items.map(function (item) { return [item.background]; }))
    .setFontColors(items.map(function (item) { return [item.fontColor]; }));
}

/**
 * POST { action: 'setCategories', token, categories: [{ name, background, fontColor }] } ou
 * POST { action: 'setPaymentMethods', token, paymentMethods: [{ name, background, fontColor,
 * acceptsReimbursement, hidesReimbursement }] }.
 *
 * Substitui a lista inteira (adicionar ou remover é sempre mandar a lista nova). Recusa
 * nomes vazios ou repetidos e fundos fora do formato "#rrggbb" (sem cor da letra válida,
 * ela é calculada). Se algum item removido ainda aparecer em uma aba de mês, devolve
 * spec.inUseCode (com a lista em "inUse") e não altera nada.
 *
 * Depois de gravar, atualiza as cores da coluna correspondente no modelo e em todas as
 * abas dos meses (a lista suspensa lê a aba Configurações e se atualiza sozinha).
 */
function setList(spec, rawItems) {
  var items = [];
  var seen = {};
  var list = rawItems || [];
  for (var i = 0; i < list.length; i++) {
    var name = String(list[i].name || '').trim();
    var background = normalizeHexColor(list[i].background);
    if (!name) {
      return jsonResponse({ ok: false, error: spec.itemLabel + ' sem nome' });
    }
    if (!background) {
      return jsonResponse({ ok: false, error: 'cor inválida em ' + name + ' (use #rrggbb)' });
    }
    if (seen[name.toLowerCase()]) {
      return jsonResponse({ ok: false, error: spec.itemLabel + ' repetida: ' + name });
    }
    seen[name.toLowerCase()] = true;
    var item = {
      name: name,
      background: background,
      fontColor: normalizeHexColor(list[i].fontColor) || contrastingFontColor(background)
    };
    spec.flags.forEach(function (flag) {
      item[flag] = list[i][flag] === true;
    });
    items.push(item);
  }
  if (items.length === 0) {
    return jsonResponse({ ok: false, error: 'a lista não pode ficar vazia' });
  }

  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  var removed = readList(spec)
    .map(function (item) { return item.name; })
    .filter(function (name) { return !seen[name.toLowerCase()]; });
  var inUse = listItemsInUse(spreadsheet, spec, removed);
  if (inUse.length > 0) {
    return jsonResponse({
      ok: false,
      code: spec.inUseCode,
      error: 'em uso em gastos da planilha: ' + inUse.join(', '),
      inUse: inUse
    });
  }

  writeList(ensureConfigSheet(spreadsheet), spec, items);
  applyListToSheets(spreadsheet, spec, items, false);
  var response = { ok: true };
  response[spec.responseKey] = items;
  return jsonResponse(response);
}

/**
 * Gatilho simples do Google Planilhas: roda sozinho a cada edição feita à mão.
 * - Aba de mês: dá um ID (coluna H) às linhas editadas que têm data na coluna A e ainda
 *   não têm ID. Vale também para várias linhas coladas de uma vez.
 * - Aba Configurações: quando a edição é nas colunas de uma das listas (Áreas: C a E;
 *   Formas: F a J), repinta os nomes e refaz as cores da coluna correspondente no modelo
 *   e nas abas dos meses. As listas suspensas não precisam: elas leem a aba diretamente.
 * Gatilhos simples não rodam para gravações feitas por script ou pela API; as linhas que
 * escaparem daqui ganham ID na próxima leitura da aba (doGet).
 */
function onEdit(e) {
  if (!e || !e.range) return;
  var range = e.range;
  var sheetName = range.getSheet().getName();
  if (MONTH_SHEET_NAME_PATTERN.test(sheetName)) {
    assignIdsOnEdit(e.source, range);
    return;
  }
  if (sheetName !== CONFIG_SHEET_NAME) return;
  if (range.getLastRow() < CONFIG_FIRST_DATA_ROW) return;
  CONFIG_LISTS.forEach(function (spec) {
    var firstColumn = spec.configColumn;
    var lastColumn = spec.configColumn + listColumnCount(spec) - 1;
    if (range.getColumn() <= lastColumn && range.getLastColumn() >= firstColumn) {
      applyListToSheets(e.source, spec, readList(spec), true);
    }
  });
}

/**
 * Dá IDs às linhas da área editada numa aba de mês: linha com data na coluna A e sem ID
 * válido na H recebe o próximo número. Se a colagem trouxe a coluna H junto (ex.: linha
 * inteira copiada de outra), um ID repetido também é trocado por um novo, para que cada
 * linha continue com um ID só dela. Segura o mesmo lock do doPost/doGet, então o número
 * não colide com um envio do app que chegue ao mesmo tempo.
 */
function assignIdsOnEdit(spreadsheet, range) {
  var sheet = range.getSheet();
  var firstRow = Math.max(range.getRow(), HEADER_ROWS + 1);
  var lastRow = range.getLastRow();
  if (lastRow < firstRow) return;

  var lock = LockService.getScriptLock();
  if (!lock.tryLock(10000)) return; // Sem lock, deixa para o próximo doGet.
  try {
    ensureIdColumn(sheet);
    var count = lastRow - firstRow + 1;
    var dates = sheet.getRange(firstRow, 1, count, 1).getValues();
    var idRange = sheet.getRange(firstRow, ID_COLUMN, count, 1);
    var ids = idRange.getValues();

    // Só procura repetidos quando a edição alcançou a coluna H (colagem de linha inteira).
    var usedIds = range.getLastColumn() >= ID_COLUMN
      ? idsOutsideRows(spreadsheet, sheet, firstRow, lastRow)
      : null;

    var changed = false;
    for (var i = 0; i < count; i++) {
      if (!parseDate(dates[i][0])) continue;
      var current = ids[i][0];
      var valid = isRowId(current);
      var duplicated = valid && usedIds !== null && usedIds[String(Number(current))] === true;
      if (!valid || duplicated) {
        ids[i][0] = nextRowId(spreadsheet);
        changed = true;
      }
      if (usedIds !== null) usedIds[String(Number(ids[i][0]))] = true;
    }
    if (changed) idRange.setValues(ids);
  } finally {
    lock.releaseLock();
  }
}

/** IDs (coluna H) de todas as abas dos meses, menos as linhas firstRow..lastRow de [sheet]. */
function idsOutsideRows(spreadsheet, sheet, firstRow, lastRow) {
  var used = {};
  monthSheets(spreadsheet).forEach(function (monthSheet) {
    var last = monthSheet.getLastRow();
    if (last <= HEADER_ROWS || monthSheet.getMaxColumns() < ID_COLUMN) return;
    var values = monthSheet.getRange(HEADER_ROWS + 1, ID_COLUMN, last - HEADER_ROWS, 1).getValues();
    values.forEach(function (row, index) {
      var rowNumber = HEADER_ROWS + 1 + index;
      if (monthSheet.getSheetId() === sheet.getSheetId() && rowNumber >= firstRow && rowNumber <= lastRow) return;
      if (isRowId(row[0])) used[String(Number(row[0]))] = true;
    });
  });
  return used;
}

/**
 * Para rodar à mão no editor do Apps Script (o onEdit já faz isso a cada edição): repinta
 * os nomes das Áreas e das Formas e aplica as listas suspensas e as cores no modelo e em
 * todas as abas dos meses.
 */
function applyListsToAllSheets() {
  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  CONFIG_LISTS.forEach(function (spec) {
    applyListToSheets(spreadsheet, spec, readList(spec), true);
  });
}

/**
 * Nomes de [names] que aparecem na coluna da lista [spec] em alguma aba de mês (sem
 * diferenciar maiúsculas).
 */
function listItemsInUse(spreadsheet, spec, names) {
  if (names.length === 0) return [];
  var pending = {};
  names.forEach(function (name) { pending[name.toLowerCase()] = name; });

  var found = [];
  monthSheets(spreadsheet).forEach(function (sheet) {
    var lastRow = sheet.getLastRow();
    if (lastRow <= HEADER_ROWS) return;
    sheet.getRange(HEADER_ROWS + 1, spec.monthColumn, lastRow - HEADER_ROWS, 1).getValues()
      .forEach(function (row) {
        var key = String(row[0]).trim().toLowerCase();
        if (pending[key]) {
          found.push(pending[key]);
          delete pending[key];
        }
      });
  });
  return found;
}

/**
 * Aplica lista suspensa e cores da lista [spec] no modelo (se existir) e nas abas dos
 * meses. Com [paintNames], também repinta os nomes na aba Configurações (quando a lista
 * foi editada à mão; ao gravar pelo app, writeList já pinta).
 */
function applyListToSheets(spreadsheet, spec, items, paintNames) {
  if (paintNames) {
    var configSheet = getConfigSheet(spreadsheet);
    if (configSheet) paintListNames(configSheet, spec, items);
  }
  var template = spreadsheet.getSheetByName(TEMPLATE_SHEET_NAME);
  var sheets = monthSheets(spreadsheet);
  if (template) sheets.push(template);
  sheets.forEach(function (sheet) {
    applyListFormatting(sheet, spec, items);
  });
}

/**
 * Na coluna da lista [spec] (da linha 3 para baixo) de [sheet]: troca as regras de
 * formatação condicional pelas cores dos itens e define a lista suspensa, que lê os nomes
 * da aba Configurações. As regras das outras colunas ficam como estão.
 */
function applyListFormatting(sheet, spec, items) {
  var otherRules = sheet.getConditionalFormatRules().filter(function (rule) {
    return !rule.getRanges().some(function (range) {
      return range.getColumn() === spec.monthColumn;
    });
  });
  sheet.setConditionalFormatRules(otherRules);
  applyColorRules(sheet, spec.monthRange, toColorRules(items));
  var rule = listValidationRule(sheet.getParent(), spec);
  if (rule) sheet.getRange(spec.monthRange).setDataValidation(rule);
}

/**
 * Lista suspensa da coluna da lista [spec]: as opções vêm da coluna de nomes da aba
 * Configurações (ex.: C2:C para as Áreas), então acompanham na hora qualquer item
 * adicionado ou removido (inclusive à mão). Outros valores são recusados; célula vazia é
 * permitida (ex.: Forma de um ressarcimento pendente). Null se a aba ainda não existir.
 */
function listValidationRule(spreadsheet, spec) {
  var configSheet = spreadsheet.getSheetByName(CONFIG_SHEET_NAME);
  if (!configSheet) return null;
  var names = configSheet.getRange(
    CONFIG_FIRST_DATA_ROW, spec.configColumn, configSheet.getMaxRows() - 1, 1
  );
  return SpreadsheetApp.newDataValidation()
    .requireValueInRange(names, true)
    .setAllowInvalid(false)
    .build();
}

/** Abas dos meses ("dezembro/2026"), sem o modelo nem a aba Configurações. */
function monthSheets(spreadsheet) {
  return spreadsheet.getSheets().filter(function (sheet) {
    return MONTH_SHEET_NAME_PATTERN.test(sheet.getName().trim());
  });
}

/** Itens iniciais da lista [spec], no mesmo formato de readList. */
function defaultListItems(spec) {
  return spec.defaults.map(function (color) {
    var item = {
      name: color.text,
      background: color.background,
      fontColor: color.fontColor || contrastingFontColor(color.background)
    };
    spec.flags.forEach(function (flag) {
      item[flag] = color[flag] === true;
    });
    return item;
  });
}

/** Itens no formato de applyColorRules ({ text, background, fontColor }). */
function toColorRules(items) {
  return items.map(function (item) {
    return { text: item.name, background: item.background, fontColor: item.fontColor };
  });
}

/** true para uma caixa de seleção marcada (o valor vem como true ou "TRUE"). */
function isChecked(value) {
  return value === true || String(value).trim().toUpperCase() === 'TRUE';
}

/** Formato antigo da B4 ("Nome:#fundo:#letra;...") -> lista de Áreas (só para a conversão). */
function parseLegacyCategories(text) {
  var categories = [];
  var seen = {};
  String(text || '').split(';').forEach(function (entry) {
    var parts = entry.split(':');
    var name = String(parts[0] || '').trim();
    if (!name || seen[name.toLowerCase()]) return;
    seen[name.toLowerCase()] = true;
    var background = normalizeHexColor(parts[1]) || DEFAULT_ITEM_BACKGROUND;
    var fontColor = normalizeHexColor(parts[2]) || contrastingFontColor(background);
    categories.push({ name: name, background: background, fontColor: fontColor });
  });
  return categories;
}

/** "#RRGGBB" (com ou sem #, maiúsculas ou não) -> "#rrggbb"; qualquer outra coisa -> null. */
function normalizeHexColor(value) {
  var text = String(value || '').trim().replace(/^#/, '');
  return /^[0-9a-f]{6}$/i.test(text) ? '#' + text.toLowerCase() : null;
}

/**
 * Branco ou preto para a letra sobre o fundo [background] ("#rrggbb"), pelo brilho
 * percebido (fórmula YIQ): fundos claros (brilho >= 150) ficam com letra preta. Usado
 * quando não há cor da letra na planilha; a mesma regra é a sugestão inicial no app.
 */
function contrastingFontColor(background) {
  var hex = background.replace('#', '');
  var r = parseInt(hex.substr(0, 2), 16);
  var g = parseInt(hex.substr(2, 2), 16);
  var b = parseInt(hex.substr(4, 2), 16);
  var brightness = (r * 299 + g * 587 + b * 114) / 1000;
  return brightness >= 150 ? '#000000' : '#ffffff';
}

// endregion

/** Procura a aba pelo nome sem diferenciar maiúsculas ("Dezembro/2026" = "dezembro/2026"). */
function findSheetByMonth(spreadsheet, month) {
  return spreadsheet.getSheets().filter(function (candidate) {
    return candidate.getName().trim().toLowerCase() === month;
  })[0] || null;
}

/**
 * Para rodar uma vez, à mão, no editor do Apps Script: aplica as larguras de Local e
 * Descrição na aba "modelo" que já existe (abas criadas antes dessa mudança). Só afeta os
 * próximos meses; as abas de meses já criadas ficam como estão. Pode ser rodada de novo
 * sem problema: as larguras são fixas, não acumulam.
 */
function applyTemplateColumnWidths() {
  var template = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(TEMPLATE_SHEET_NAME);
  if (template) applyColumnWidths(template);
}

/** Aba do mês; se não existir, é criada a partir do modelo. */
function getOrCreateMonthSheet(spreadsheet, month) {
  var sheet = findSheetByMonth(spreadsheet, month) || createMonthSheet(spreadsheet, month);
  ensureIdColumn(sheet);
  // Abas antigas, criadas antes do modelo, ganham as cores e as listas suspensas das
  // colunas Forma e Área.
  CONFIG_LISTS.forEach(function (spec) {
    if (!hasConditionalRulesInColumn(sheet, spec.monthColumn)) {
      applyListFormatting(sheet, spec, readList(spec));
    }
  });
  return sheet;
}

/**
 * Acrescenta uma linha no fim da aba e a formata: vale para linhas novas criadas quando a
 * aba "cresce" e para abas antigas, criadas antes do modelo.
 */
function appendFormattedRow(sheet, values) {
  sheet.appendRow(values);
  var lastRow = sheet.getLastRow();
  applyBodyStyle(sheet.getRange(lastRow, 1, 1, COLUMN_COUNT));
  sheet.getRange(lastRow, 1, 1, CENTERED_COLUMN_COUNT).setHorizontalAlignment('center');
  applyThinBorders(sheet.getRange(lastRow, 1, 1, COLUMN_COUNT));
  sheet.getRange(lastRow, 2).setNumberFormat(EURO_FORMAT);
  // Linhas novas além do fim da aba não herdam as listas suspensas de Forma e Área.
  CONFIG_LISTS.forEach(function (spec) {
    var rule = cachedListValidationRule(spec);
    if (rule) sheet.getRange(lastRow, spec.monthColumn).setDataValidation(rule);
  });
}

// Regras de validação das listas, montadas uma vez por execução (cada execução do Web App
// começa com as variáveis globais zeradas), indexadas pela coluna da aba do mês.
var listValidationRuleCache = {};

function cachedListValidationRule(spec) {
  if (!(spec.monthColumn in listValidationRuleCache)) {
    listValidationRuleCache[spec.monthColumn] =
      listValidationRule(SpreadsheetApp.getActiveSpreadsheet(), spec);
  }
  return listValidationRuleCache[spec.monthColumn];
}

/**
 * Cria a aba do mês copiando a aba modelo (formatação, células mescladas e fórmula
 * incluídas) e a coloca no lugar certo entre os meses (ver sortSheets).
 */
function createMonthSheet(spreadsheet, month) {
  var template = spreadsheet.getSheetByName(TEMPLATE_SHEET_NAME) || createTemplateSheet(spreadsheet);

  var sheet = template.copyTo(spreadsheet).setName(month);
  sheet.showSheet(); // a cópia de uma aba oculta também nasce oculta
  sheet.setFrozenRows(HEADER_ROWS); // garante o congelamento mesmo que a cópia não o traga
  removeUnusedDefaultSheets(spreadsheet);
  sortSheets(spreadsheet);
  spreadsheet.setActiveSheet(sheet);
  return sheet;
}

/**
 * Ordena as abas da planilha, da esquerda para a direita:
 * - as abas dos meses, do mais recente para o mais antigo (dezembro/2026, novembro/2026,
 *   ..., janeiro/2026, dezembro/2025, ...);
 * - depois o modelo (oculto) e, por último, Configurações.
 * Abas com outros nomes ficam entre os meses e Configurações. Só move as abas que estão
 * fora do lugar. Chamada ao criar a aba Configurações e cada aba de mês.
 */
function sortSheets(spreadsheet) {
  var active = spreadsheet.getActiveSheet();

  // Abas ocultas não são ativadas (ativar uma aba oculta a reexibe). Os meses nascem
  // visíveis; o modelo, oculto, acaba depois dos meses porque eles vão para o começo.
  var months = monthSheets(spreadsheet)
    .filter(function (sheet) { return !sheet.isSheetHidden(); })
    .sort(function (a, b) { return monthSheetKey(b) - monthSheetKey(a); });
  months.forEach(function (sheet, index) {
    moveSheetTo(spreadsheet, sheet, index + 1);
  });

  var config = spreadsheet.getSheetByName(CONFIG_SHEET_NAME);
  if (config && !config.isSheetHidden()) {
    moveSheetTo(spreadsheet, config, spreadsheet.getSheets().length);
  }

  if (active && !active.isSheetHidden()) spreadsheet.setActiveSheet(active);
}

/** Move [sheet] para a posição [position] (começando em 1), se ainda não estiver lá. */
function moveSheetTo(spreadsheet, sheet, position) {
  if (sheet.getIndex() === position) return;
  spreadsheet.setActiveSheet(sheet);
  spreadsheet.moveActiveSheet(position);
}

/**
 * Chave para ordenar as abas dos meses: ano * 12 + mês ("dezembro/2026" > "janeiro/2026" >
 * "dezembro/2025"). Um nome de mês desconhecido fica antes de janeiro do mesmo ano.
 */
function monthSheetKey(sheet) {
  var parts = sheet.getName().trim().toLowerCase().split('/');
  return Number(parts[1]) * 12 + MONTH_NAMES.indexOf(parts[0]);
}

/**
 * Para rodar uma vez, à mão, no editor do Apps Script: coloca na ordem as abas de uma
 * planilha criada antes dessa mudança (ver sortSheets).
 */
function sortAllSheets() {
  sortSheets(SpreadsheetApp.getActiveSpreadsheet());
}

/**
 * Para rodar uma vez, à mão, no editor do Apps Script: nas abas de meses já encerrados,
 * exclui as linhas abaixo da "encerrado" (ver deleteRowsBelowClosed).
 */
function trimClosedMonthSheets() {
  monthSheets(SpreadsheetApp.getActiveSpreadsheet()).forEach(deleteRowsBelowClosed);
}

/**
 * Remove a aba padrão que o Google cria junto com uma planilha nova ("Página1", "Sheet1"
 * etc., conforme o idioma), que não tem serventia depois que existem as abas Configurações,
 * modelo e dos meses. Por segurança, só remove abas que não são de mês, nem Configurações,
 * nem modelo, e que estão totalmente vazias; e nunca deixa a planilha sem nenhuma aba
 * visível (o modelo é oculto). Chamada ao criar a aba Configurações e cada aba de mês.
 */
function removeUnusedDefaultSheets(spreadsheet) {
  var sheets = spreadsheet.getSheets();
  var unused = sheets.filter(function (sheet) {
    var name = sheet.getName().trim();
    return name !== CONFIG_SHEET_NAME &&
      name !== TEMPLATE_SHEET_NAME &&
      !MONTH_SHEET_NAME_PATTERN.test(name) &&
      sheet.getLastRow() === 0 &&
      sheet.getLastColumn() === 0;
  });
  if (!unused.length) return;

  var visibleKept = sheets.filter(function (sheet) {
    return unused.indexOf(sheet) === -1 && !sheet.isSheetHidden();
  });
  if (!visibleKept.length) return;

  unused.forEach(function (sheet) { spreadsheet.deleteSheet(sheet); });
}

/**
 * Para rodar uma vez, à mão, no editor do Apps Script: remove a aba padrão vazia de uma
 * planilha já configurada antes dessa mudança (ver removeUnusedDefaultSheets).
 */
function removeDefaultSheet() {
  removeUnusedDefaultSheets(SpreadsheetApp.getActiveSpreadsheet());
}

/**
 * Monta a aba modelo do zero:
 * - apenas as colunas A-G e 10 linhas (as demais são excluídas);
 * - toda a aba na fonte Arial, com textos e valores centralizados verticalmente;
 * - linhas 1 e 2 congeladas (sempre visíveis; só os gastos rolam);
 * - A1 "Total" em negrito e centralizado horizontalmente; B1:C1 mescladas com =SUM(B3:B), fundo amarelo, texto vermelho, tamanho 15,
 *   negrito e centralizado horizontalmente;
 * - colunas Data, Preço, Forma e Área (A-D) centralizadas horizontalmente;
 * - coluna Preço (B1 e B3 em diante) no formato "€ 13,56";
 * - linha 2 (A2:G2) com os títulos das colunas, em negrito, fundo preto e texto branco;
 * - da linha 3 para baixo (A3:G), borda preta simples e fina em todas as células;
 * - colunas Forma (C3 para baixo) e Área (D3 para baixo) com cores conforme o valor; a
 *   as duas têm lista suspensa com as Formas (F2:F) e as Áreas (C2:C) da aba Configurações;
 * - todas as demais células vazias, fundo branco e texto preto.
 * A aba fica oculta para não aparecer no meio dos meses.
 */
function createTemplateSheet(spreadsheet) {
  var sheet = spreadsheet.insertSheet(TEMPLATE_SHEET_NAME, spreadsheet.getSheets().length);

  // Exclui as colunas a partir de H e as linhas a partir da 11.
  if (sheet.getMaxColumns() > COLUMN_COUNT) {
    sheet.deleteColumns(COLUMN_COUNT + 1, sheet.getMaxColumns() - COLUMN_COUNT);
  }
  if (sheet.getMaxRows() > INITIAL_ROW_COUNT) {
    sheet.deleteRows(INITIAL_ROW_COUNT + 1, sheet.getMaxRows() - INITIAL_ROW_COUNT);
  }

  applyBodyStyle(sheet.getRange(1, 1, INITIAL_ROW_COUNT, COLUMN_COUNT));
  sheet.setFrozenRows(HEADER_ROWS);

  sheet.getRange('A1')
    .setValue('Total')
    .setFontWeight('bold')
    .setHorizontalAlignment('center');

  // A fórmula vai em B1 antes de mesclar: a mesclagem mantém o conteúdo da primeira célula.
  sheet.getRange(MONTH_TOTAL_CELL).setFormula('=SUM(B3:B)');
  sheet.getRange('B1:C1')
    .merge()
    .setBackground('#ffff00')
    .setFontColor('#ff0000')
    .setFontSize(15)
    .setFontWeight('bold')
    .setHorizontalAlignment('center')
    .setNumberFormat(EURO_FORMAT);

  // Data, Preço, Forma e Área centralizadas (do cabeçalho para baixo).
  sheet.getRange(HEADER_ROWS, 1, INITIAL_ROW_COUNT - HEADER_ROWS + 1, CENTERED_COLUMN_COUNT)
    .setHorizontalAlignment('center');

  // Coluna Preço (da linha 3 para baixo) em euro.
  sheet.getRange(HEADER_ROWS + 1, 2, INITIAL_ROW_COUNT - HEADER_ROWS, 1).setNumberFormat(EURO_FORMAT);

  sheet.getRange('A2:G2')
    .setValues([['Data', 'Preço', 'Forma', 'Área', 'Local', 'Descrição', 'Companhia']])
    .setFontWeight('bold')
    .setBackground('#000000')
    .setFontColor('#ffffff');

  // Linhas de gastos (A3:G10) com borda fina em todas as células.
  applyThinBorders(sheet.getRange(HEADER_ROWS + 1, 1, INITIAL_ROW_COUNT - HEADER_ROWS, COLUMN_COUNT));

  CONFIG_LISTS.forEach(function (spec) {
    applyListFormatting(sheet, spec, readList(spec));
  });

  applyColumnWidths(sheet);

  sheet.hideSheet();
  return sheet;
}

/** Local (E) 50% e Descrição (F) 75% mais largas que o padrão. */
function applyColumnWidths(sheet) {
  sheet.setColumnWidth(PLACE_COLUMN, PLACE_COLUMN_WIDTH);
  sheet.setColumnWidth(DESCRIPTION_COLUMN, DESCRIPTION_COLUMN_WIDTH);
}

/** Estilo padrão das células: Arial, fundo branco, texto preto, centralizado verticalmente. */
function applyBodyStyle(range) {
  range
    .setFontFamily(FONT_FAMILY)
    .setBackground('#ffffff')
    .setFontColor('#000000')
    .setVerticalAlignment('middle');
}

/** Borda preta, simples e fina, em volta e entre todas as células do intervalo. */
function applyThinBorders(range) {
  range.setBorder(true, true, true, true, true, true, '#000000', SpreadsheetApp.BorderStyle.SOLID);
}

/**
 * Cria regras de formatação condicional "texto é exatamente" para o intervalo [a1Notation].
 * Intervalos abertos como "C3:C" valem também para as linhas acrescentadas depois.
 */
function applyColorRules(sheet, a1Notation, colors) {
  var range = sheet.getRange(a1Notation);
  var rules = colors.map(function (color) {
    var builder = SpreadsheetApp.newConditionalFormatRule()
      .whenTextEqualTo(color.text)
      .setBackground(color.background)
      .setRanges([range]);
    if (color.fontColor) builder.setFontColor(color.fontColor);
    return builder.build();
  });
  sheet.setConditionalFormatRules(sheet.getConditionalFormatRules().concat(rules));
}

/** true se a aba já tiver alguma regra de formatação condicional na coluna [column]. */
function hasConditionalRulesInColumn(sheet, column) {
  return sheet.getConditionalFormatRules().some(function (rule) {
    return rule.getRanges().some(function (range) {
      return range.getColumn() === column;
    });
  });
}

// Abreviações de mês em português do Brasil, como o app grava (ex.: "22/nov./2026").
var MONTHS_PT_BR = ['jan', 'fev', 'mar', 'abr', 'mai', 'jun', 'jul', 'ago', 'set', 'out', 'nov', 'dez'];

/** Aceita uma data da planilha (Date), "dd/mm/aaaa" ou "dd/mmm/aaaa" (com ou sem ponto). */
function parseDate(value) {
  if (value instanceof Date && !isNaN(value)) return value;

  var text = String(value).trim().toLowerCase();
  var numeric = /^(\d{1,2})\/(\d{1,2})\/(\d{4})$/.exec(text);
  if (numeric) {
    return new Date(Number(numeric[3]), Number(numeric[2]) - 1, Number(numeric[1]));
  }

  var named = /^(\d{1,2})\/([a-zç]{3})\.?\/(\d{4})$/.exec(text);
  if (named) {
    var month = MONTHS_PT_BR.indexOf(named[2]);
    if (month >= 0) return new Date(Number(named[3]), month, Number(named[1]));
  }
  return null;
}

/** Aceita número ou texto como "12,34", "1.234,56" ou "€ 12,34". */
/** Começo do Local de uma linha de ressarcimento (ex.: "ressarcimento Thiago"). */
var REIMBURSEMENT_PLACE_PREFIX = 'ressarcimento';

/** true se [place] é o Local de uma linha de ressarcimento, com maiúscula ou não. */
function isReimbursementPlace(place) {
  return String(place || '').trim().toLowerCase().indexOf(REIMBURSEMENT_PLACE_PREFIX) === 0;
}

/**
 * Valor a gravar na coluna Preço: numa linha de ressarcimento, sempre negativo (é dinheiro
 * que volta: 3,00 vira -3,00); nas outras, como veio.
 */
function signedAmountForPlace(place, amount) {
  return isReimbursementPlace(place) ? -Math.abs(amount) : amount;
}

function parseAmount(value) {
  if (typeof value === 'number') return value;
  // Vazio vira null: no doPost a célula fica vazia e no doGet o app recebe amount = null.
  if (value === null || value === undefined || String(value).trim() === '') return null;
  var text = String(value).replace(/[^\d,.-]/g, '');
  if (text.indexOf(',') >= 0) text = text.replace(/\./g, '').replace(',', '.');
  var number = parseFloat(text);
  return isNaN(number) ? null : number;
}

function jsonResponse(obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}
