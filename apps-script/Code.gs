/**
 * MeusGastos - endpoint de sincronização.
 *
 * Este arquivo é colado no editor do Apps Script (Extensions > Apps Script, dentro do
 * próprio Google Sheets) e implantado como Web App. Não faz parte do build do Android -
 * é referência para colar manualmente. Passo a passo completo em ../SETUP.md.
 */

// Aba de configurações: pares Chave/Valor nas colunas A e B, com cabeçalho na linha 1.
// O Password (B3) é a senha usada para autorizar o app; pode ser alterada à mão na planilha.
var CONFIG_SHEET_NAME = 'Configurações';
var CONFIG_LOGIN_KEY = 'Login';
var CONFIG_PASSWORD_KEY = 'Password';

// Código devolvido quando a senha enviada (token) não bate com a célula B3 da aba
// Configurações. O app usa esse código para distinguir "senha errada" de outras falhas.
var ERROR_CODE_UNAUTHORIZED = 'UNAUTHORIZED';

// Código devolvido pela configuração inicial quando a aba Configurações já existe.
var ERROR_CODE_ALREADY_CONFIGURED = 'ALREADY_CONFIGURED';

// Código devolvido quando a linha de ressarcimento a atualizar não é encontrada na aba.
var ERROR_CODE_NOT_FOUND = 'NOT_FOUND';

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
var LOCAL_COLUMN = 5;
var DESCRIPTION_COLUMN = 6;
var LOCAL_COLUMN_WIDTH = 150;
var DESCRIPTION_COLUMN_WIDTH = 175;

// Formatação condicional da coluna Forma (C), da linha 3 para baixo. As cores são as da
// paleta padrão do Google Planilhas.
var PAYMENT_METHOD_COLORS = [
  { text: 'ActivoBank', background: '#c9daf8' },                    // azul-centáurea-claro 3
  { text: 'Coverflex', background: '#e06666', fontColor: '#ffffff' }, // vermelho-claro 1, letra branca
  { text: 'Dinheiro', background: '#93c47d' },                      // verde-claro 1
  { text: 'Thiago', background: '#fce8b2' },
  { text: 'Montepio', background: '#ffd966' },                      // amarelo-claro 1
  { text: 'Revolut', background: '#b7b7b7' }                        // cinza-escuro 1
];

// Formatação condicional da coluna Área (D), da linha 3 para baixo. Cores vivas e letra
// branca, salvo quando indicado.
var CATEGORY_COLORS = [
  { text: 'Alimentação', background: '#3d85c6', fontColor: '#ffffff' }, // azul-escuro 1
  { text: 'Saúde', background: '#cc4125', fontColor: '#ffffff' },       // vermelho-cereja-claro 1
  { text: 'Educação', background: '#38761d', fontColor: '#ffffff' },    // verde-escuro 2
  { text: 'Lanche', background: '#cc0000', fontColor: '#ffffff' },      // vermelho-escuro 1
  { text: 'Lazer', background: '#00be00', fontColor: '#ffffff' },
  { text: 'Previdência', background: '#674ea7', fontColor: '#ffffff' }, // roxo-escuro 1
  { text: 'Transporte', background: '#073763', fontColor: '#ffffff' },  // azul-escuro 3
  { text: 'Vestuário', background: '#666666', fontColor: '#ffffff' },   // cinza-escuro 3
  { text: 'Outro', background: '#ff9900', fontColor: '#ffffff' },       // laranja
  { text: 'Objetos', background: '#6f7e1f', fontColor: '#ffffff' },
  { text: 'Comunicação', background: '#660000', fontColor: '#ffffff' }, // vermelho-escuro 3
  { text: 'Viagem', background: '#ff00ff', fontColor: '#ffffff' },      // magenta
  { text: 'Moradia', background: '#7f6000', fontColor: '#ffffff' },     // amarelo-escuro 3
  { text: 'Presente', background: '#00ffff', fontColor: '#000000' },    // ciano, letra preta
  { text: 'Documentos', background: '#783f04', fontColor: '#ffffff' },  // laranja-escuro 3
  { text: 'Escritório', background: '#134f5c', fontColor: '#ffffff' }   // ciano-escuro 2
];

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

    // Única ação sem senha: só funciona enquanto a aba Configurações não existir.
    if (data.action === 'setupCredentials') {
      return setupCredentials(data.login, data.password);
    }

    // Todas as outras precisam trazer, no token, a senha atual da célula B3.
    if (!isAuthorized(data.token)) {
      return unauthorizedResponse();
    }

    if (data.action === 'verifyPassword') {
      // Chegar aqui já significa que o token é a senha da B3.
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

    var month = String(data.month || '').trim().toLowerCase();
    if (!month) {
      return jsonResponse({ ok: false, error: 'campo month ausente (formato MMMM/yyyy, ex.: dezembro/2026)' });
    }

    var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
    var sheet = getOrCreateMonthSheet(spreadsheet, month);

    var rows = data.rows || [];
    rows.forEach(function (row) {
      // O app envia o preço como texto ("13,56"); gravamos como número para o formato
      // em euro e a soma do total funcionarem. Preço vazio (ex.: linha de ressarcimento)
      // fica com a célula vazia, e não € 0,00.
      var values = row.slice();
      var amount = parseAmount(values[1]);
      values[1] = amount === null ? '' : amount;
      appendFormattedRow(sheet, values);
    });

    return jsonResponse({ ok: true, inserted: rows.length });
  } catch (err) {
    return jsonResponse({ ok: false, error: String(err) });
  } finally {
    lock.releaseLock();
  }
}

/**
 * GET sem parâmetros: teste simples da implantação (colar a URL no navegador).
 * GET com ?login=...: se o login for o da aba Configurações (B2), devolve a senha (B3):
 *   { ok: true, password: "..." }
 * GET com ?token=...&month=novembro/2026: devolve os gastos da aba com esse nome
 * (formato MMMM/yyyy, em português do Brasil), em JSON:
 *   { ok: true, month: "novembro/2026", expenses: [{ date: "yyyy-MM-dd", amount: 12.34, paymentMethod, category, place, description }] }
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
      return jsonResponse({ ok: true, month: month, expenses: [] });
    }

    var timeZone = spreadsheet.getSpreadsheetTimeZone();
    var expenses = [];
    var lastRow = sheet.getLastRow();
    if (lastRow >= 1) {
      // Colunas A-F: Data, Valor, Forma, Área, Local, Descrição.
      var values = sheet.getRange(1, 1, lastRow, 6).getValues();
      values.forEach(function (row) {
        var date = parseDate(row[0]);
        if (!date) return;

        expenses.push({
          date: Utilities.formatDate(date, timeZone, 'yyyy-MM-dd'),
          amount: parseAmount(row[1]),
          paymentMethod: String(row[2]).trim(),
          category: String(row[3]).trim(),
          place: String(row[4]).trim(),
          description: String(row[5]).trim()
        });
      });
    }

    return jsonResponse({ ok: true, month: month, expenses: expenses });
  } catch (err) {
    return jsonResponse({ ok: false, error: String(err) });
  }
}

// region Configurações

/**
 * Execute esta função uma vez pelo editor do Apps Script (selecione-a e clique em
 * "Executar") para criar a aba Configurações. Depois, preencha B2 (login) e B3 (senha)
 * na própria planilha. Se a aba já existir, nada é alterado.
 */
function criarAbaConfiguracoes() {
  ensureConfigSheet(SpreadsheetApp.getActiveSpreadsheet());
}

/**
 * Garante a aba Configurações:
 *   A1 "Chave" | B1 "Valor"   (fundo preto, letra branca, negrito)
 *   A2 "Login"    | B2 login do usuário
 *   A3 "Password" | B3 senha
 * B2 e B3 ficam em formato de texto, para que uma senha só com números (ou com zeros à
 * esquerda) não vire número. Valores já preenchidos nunca são sobrescritos.
 */
function ensureConfigSheet(spreadsheet) {
  var sheet = spreadsheet.getSheetByName(CONFIG_SHEET_NAME);
  if (sheet) return sheet;

  sheet = spreadsheet.insertSheet(CONFIG_SHEET_NAME, spreadsheet.getSheets().length);
  sheet.getRange('A1:B1')
    .setValues([['Chave', 'Valor']])
    .setBackground('#000000')
    .setFontColor('#ffffff')
    .setFontWeight('bold');
  sheet.getRange('A2:A3').setValues([[CONFIG_LOGIN_KEY], [CONFIG_PASSWORD_KEY]]);
  sheet.getRange('B2:B3').setNumberFormat('@');
  return sheet;
}

/** Valor da chave [key] na aba Configurações (coluna B), ou '' se não existir. */
function getConfigValue(key) {
  var sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(CONFIG_SHEET_NAME);
  if (!sheet || sheet.getLastRow() < 2) return '';

  var rows = sheet.getRange(2, 1, sheet.getLastRow() - 1, 2).getValues();
  for (var i = 0; i < rows.length; i++) {
    if (String(rows[i][0]).trim() === key) return String(rows[i][1]).trim();
  }
  return '';
}

/** true se [token] for igual à senha (Password) da aba Configurações. */
/**
 * Grava [value] na coluna Valor da linha cuja Chave é [key], na aba Configurações.
 * Cria a aba (e a linha) se ainda não existirem.
 */
function setConfigValue(key, value) {
  var sheet = ensureConfigSheet(SpreadsheetApp.getActiveSpreadsheet());
  var lastRow = sheet.getLastRow();
  if (lastRow >= 2) {
    var keys = sheet.getRange(2, 1, lastRow - 1, 1).getValues();
    for (var i = 0; i < keys.length; i++) {
      if (String(keys[i][0]).trim() === key) {
        sheet.getRange(i + 2, 2).setNumberFormat('@').setValue(value);
        return;
      }
    }
  }
  sheet.appendRow([key, value]);
  sheet.getRange(sheet.getLastRow(), 2).setNumberFormat('@');
}

/**
 * POST { action: 'changePassword', token: <senha atual>, newPassword: <nova senha> }.
 * A senha atual já foi conferida em doPost (isAuthorized); aqui só troca a célula B3.
 */
function changePassword(newPassword) {
  var password = String(newPassword || '');
  if (!password.trim()) {
    return jsonResponse({ ok: false, error: 'campo newPassword ausente' });
  }
  setConfigValue(CONFIG_PASSWORD_KEY, password);
  return jsonResponse({ ok: true });
}

/**
 * POST { action: 'setupCredentials', login, password }: configuração inicial feita pelo app.
 * Se a aba Configurações ainda não existe, cria (mesmo modelo de criarAbaConfiguracoes) e
 * grava login em B2 e senha em B3. Se já existe, não mexe em nada e devolve
 * ERROR_CODE_ALREADY_CONFIGURED.
 */
function setupCredentials(login, password) {
  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  if (spreadsheet.getSheetByName(CONFIG_SHEET_NAME)) {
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
  setConfigValue(CONFIG_LOGIN_KEY, trimmedLogin);
  setConfigValue(CONFIG_PASSWORD_KEY, newPassword);
  return jsonResponse({ ok: true });
}

/**
 * POST { action: 'changeLogin', token: <senha da B3>, newLogin: <novo login> }.
 * A senha já foi conferida em doPost (isAuthorized); aqui só troca a célula B2.
 */
function changeLogin(newLogin) {
  var login = String(newLogin || '').trim();
  if (!login) {
    return jsonResponse({ ok: false, error: 'campo newLogin ausente' });
  }
  setConfigValue(CONFIG_LOGIN_KEY, login);
  return jsonResponse({ ok: true });
}

/**
 * POST { action: 'settleReimbursement', token, month, date (yyyy-MM-dd), category, place,
 * description, amount ("12,34"), paymentMethod, newDate ("08/dez/2026"), newMonth }.
 *
 * Procura, na aba de month, a primeira linha de ressarcimento (Preço e Forma vazios) com
 * a mesma Data, Área, Local e Descrição, e preenche Data (a de hoje, newDate), Preço (em
 * euro) e Forma. Se newMonth for outro mês, a linha sai da aba antiga e vai para o fim da
 * aba de newMonth (criada se preciso). Se não achar a linha, devolve
 * ERROR_CODE_NOT_FOUND e não altera nada.
 */
function settleReimbursement(data) {
  var month = String(data.month || '').trim().toLowerCase();
  var newMonth = String(data.newMonth || '').trim().toLowerCase();
  var newDate = String(data.newDate || '').trim();
  var amount = parseAmount(data.amount);
  var paymentMethod = String(data.paymentMethod || '').trim();
  if (!month || !newMonth || !newDate || amount === null || !paymentMethod) {
    return jsonResponse({
      ok: false,
      error: 'campos month, newMonth, newDate, amount e paymentMethod são obrigatórios'
    });
  }

  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  var sheet = findSheetByMonth(spreadsheet, month);
  if (!sheet) {
    return jsonResponse({ ok: false, code: ERROR_CODE_NOT_FOUND, error: 'aba ' + month + ' não encontrada' });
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
      if (newMonth === month) {
        // Mesmo mês: atualiza a linha onde ela está (Data, Preço e Forma são A, B e C).
        sheet.getRange(rowNumber, 1, 1, 3).setValues([[newDate, amount, paymentMethod]]);
        sheet.getRange(rowNumber, 2).setNumberFormat(EURO_FORMAT);
      } else {
        // Outro mês: a linha muda de aba, mantendo Área, Local, Descrição e Companhia.
        var fullRow = sheet.getRange(rowNumber, 1, 1, COLUMN_COUNT).getValues()[0];
        var movedRow = [newDate, amount, paymentMethod].concat(fullRow.slice(3));
        appendFormattedRow(getOrCreateMonthSheet(spreadsheet, newMonth), movedRow);
        sheet.deleteRow(rowNumber);
      }
      return jsonResponse({ ok: true });
    }
  }
  return jsonResponse({ ok: false, code: ERROR_CODE_NOT_FOUND, error: 'linha de ressarcimento não encontrada' });
}

function unauthorizedResponse() {
  return jsonResponse({ ok: false, code: ERROR_CODE_UNAUTHORIZED, error: 'senha inválida' });
}

function isAuthorized(token) {
  var password = getConfigValue(CONFIG_PASSWORD_KEY);
  return password !== '' && String(token || '') === password;
}

/** Resposta do GET ?login=...: a senha, se o login conferir com o da planilha. */
function passwordForLogin(login) {
  try {
    var expectedLogin = getConfigValue(CONFIG_LOGIN_KEY);
    var password = getConfigValue(CONFIG_PASSWORD_KEY);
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

/** Procura a aba pelo nome sem diferenciar maiúsculas ("Dezembro/2026" = "dezembro/2026"). */
function findSheetByMonth(spreadsheet, month) {
  return spreadsheet.getSheets().filter(function (candidate) {
    return candidate.getName().trim().toLowerCase() === month;
  })[0] || null;
}

/**
 * Cria a aba do mês copiando a aba modelo (formatação, células mescladas e fórmula
 * incluídas) e a coloca como primeira aba da planilha.
 */
/**
 * Para rodar uma vez, à mão, no editor do Apps Script: aplica as larguras de Local e
 * Descrição na aba "modelo" que já existe (abas criadas antes dessa mudança). Só afeta os
 * próximos meses; as abas de meses já criadas ficam como estão. Pode ser rodada de novo
 * sem problema: as larguras são fixas, não acumulam.
 */
function ajustarLargurasDoModelo() {
  var template = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(TEMPLATE_SHEET_NAME);
  if (template) applyColumnWidths(template);
}

/** Aba do mês; se não existir, é criada a partir do modelo. */
function getOrCreateMonthSheet(spreadsheet, month) {
  var sheet = findSheetByMonth(spreadsheet, month) || createMonthSheet(spreadsheet, month);
  // Abas antigas, criadas antes do modelo, ganham as cores das colunas Forma e Área.
  if (!hasConditionalRulesInColumn(sheet, 3)) {
    applyColorRules(sheet, 'C3:C', PAYMENT_METHOD_COLORS);
  }
  if (!hasConditionalRulesInColumn(sheet, 4)) {
    applyColorRules(sheet, 'D3:D', CATEGORY_COLORS);
  }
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
}

function createMonthSheet(spreadsheet, month) {
  var template = spreadsheet.getSheetByName(TEMPLATE_SHEET_NAME) || createTemplateSheet(spreadsheet);

  var sheet = template.copyTo(spreadsheet).setName(month);
  sheet.showSheet(); // a cópia de uma aba oculta também nasce oculta
  sheet.setFrozenRows(HEADER_ROWS); // garante o congelamento mesmo que a cópia não o traga
  spreadsheet.setActiveSheet(sheet);
  spreadsheet.moveActiveSheet(1);
  return sheet;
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
 * - colunas Forma (C3 para baixo) e Área (D3 para baixo) com cores conforme o valor;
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
  sheet.getRange('B1').setFormula('=SUM(B3:B)');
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

  applyColorRules(sheet, 'C3:C', PAYMENT_METHOD_COLORS);
  applyColorRules(sheet, 'D3:D', CATEGORY_COLORS);

  applyColumnWidths(sheet);

  sheet.hideSheet();
  return sheet;
}

/** Local (E) 50% e Descrição (F) 75% mais largas que o padrão. */
function applyColumnWidths(sheet) {
  sheet.setColumnWidth(LOCAL_COLUMN, LOCAL_COLUMN_WIDTH);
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
