/**
 * MeusGastos - endpoint de sincronização.
 *
 * Este arquivo é colado no editor do Apps Script (Extensions > Apps Script, dentro do
 * próprio Google Sheets) e implantado como Web App. Não faz parte do build do Android -
 * é referência para colar manualmente. Passo a passo completo em ../SETUP.md.
 */

// Aba Configurações. A linha 1 tem os títulos (fundo preto, letra branca, negrito):
//   A1 "Login"    | A2 login do usuário
//   B1 "Password" | B2 senha usada para autorizar o app (pode ser alterada à mão)
//   C1 "Áreas"        | C2, C3, ... uma Área por linha
//   D1 "Cor"          | D2, D3, ... cor de fundo da Área da mesma linha (#rrggbb)
//   E1 "Cor da letra" | E2, E3, ... cor da letra da Área da mesma linha (#ffffff ou #000000)
// Sem cor em D (ou com uma cor inválida), vale DEFAULT_CATEGORY_BACKGROUND. Sem cor em E,
// a letra é branca ou preta, o que contrastar mais com o fundo.
var CONFIG_SHEET_NAME = 'Configurações';
var CONFIG_HEADERS = ['Login', 'Password', 'Áreas', 'Cor', 'Cor da letra'];
var CONFIG_LOGIN_CELL = 'A2';
var CONFIG_PASSWORD_CELL = 'B2';
var CONFIG_FIRST_DATA_ROW = 2;
var CONFIG_CATEGORY_NAME_COLUMN = 3;   // C
var CONFIG_CATEGORY_COLOR_COLUMN = 4;  // D
var CONFIG_CATEGORY_FONT_COLOR_COLUMN = 5;  // E
var CONFIG_CATEGORY_COLUMN_COUNT = 3;  // C, D e E
var CONFIG_CATEGORIES_RANGE = 'C2:C';  // usado pela lista suspensa da coluna Área
var DEFAULT_CATEGORY_BACKGROUND = '#b7b7b7';

// Coluna Área (D) nas abas dos meses e no modelo.
var CATEGORY_COLUMN = 4;
var CATEGORY_RANGE = 'D3:D';

// Nome das abas dos meses: "dezembro/2026" (mês por extenso em pt-BR, barra e ano).
var MONTH_SHEET_NAME_PATTERN = /^[a-zç]+\/\d{4}$/i;

// Código devolvido quando a senha enviada (token) não bate com a célula B2 da aba
// Configurações. O app usa esse código para distinguir "senha errada" de outras falhas.
var ERROR_CODE_UNAUTHORIZED = 'UNAUTHORIZED';

// Código devolvido pela configuração inicial quando a aba Configurações já existe.
var ERROR_CODE_ALREADY_CONFIGURED = 'ALREADY_CONFIGURED';

// Código devolvido quando a linha de ressarcimento a atualizar não é encontrada na aba.
var ERROR_CODE_NOT_FOUND = 'NOT_FOUND';

// Código devolvido ao tentar remover Áreas que ainda aparecem em alguma aba de mês.
var ERROR_CODE_CATEGORY_IN_USE = 'CATEGORY_IN_USE';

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

// Áreas iniciais, gravadas nas colunas C/D/E da aba Configurações quando ainda não há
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
      return jsonResponse({ ok: true, categories: readCategories() });
    }

    if (data.action === 'setCategories') {
      return setCategories(data.categories);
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
 * GET com ?login=...: se o login for o da aba Configurações (A2), devolve a senha (B2):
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
 * da coluna "Cor da letra" ganha o título em E1; as Áreas dela ficam com a letra calculada
 * até serem gravadas de novo.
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
 * números não vire número) e as Áreas iniciais em C/D/E.
 */
function ensureConfigSheet(spreadsheet) {
  var sheet = getConfigSheet(spreadsheet);
  if (sheet) return sheet;

  sheet = spreadsheet.insertSheet(CONFIG_SHEET_NAME, spreadsheet.getSheets().length);
  writeConfigSheet(sheet, '', '', defaultCategories());
  return sheet;
}

/**
 * Escreve a aba inteira: títulos (fundo preto, letra branca, negrito), login em A2,
 * senha em B2 e as Áreas em C/D/E a partir da linha 2.
 */
function writeConfigSheet(sheet, login, password, categories) {
  sheet.clear();
  styleConfigHeaders(sheet.getRange(1, 1, 1, CONFIG_HEADERS.length).setValues([CONFIG_HEADERS]));
  sheet.setFrozenRows(1);
  sheet.getRange(CONFIG_LOGIN_CELL).setNumberFormat('@').setValue(login);
  sheet.getRange(CONFIG_PASSWORD_CELL).setNumberFormat('@').setValue(password);
  writeCategories(sheet, categories);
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
  if (categories.length === 0) categories = defaultCategories();

  writeConfigSheet(sheet, legacy['Login'] || '', legacy['Password'] || '', categories);
  // A lista suspensa das abas passa a ler a coluna C desta aba.
  applyCategoriesToSheets(spreadsheet, categories, false);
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
  setConfigCell(CONFIG_LOGIN_CELL, trimmedLogin);
  setConfigCell(CONFIG_PASSWORD_CELL, newPassword);
  return jsonResponse({ ok: true });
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

// region Áreas

/**
 * Áreas das colunas C/D/E da aba Configurações, na ordem das linhas:
 *   [{ name: "Alimentação", background: "#3d85c6", fontColor: "#ffffff" }, ...]
 * Linhas sem nome são ignoradas, assim como nomes repetidos. Se não houver nenhuma Área
 * (ex.: colunas apagadas à mão), grava as Áreas iniciais e as devolve.
 */
function readCategories() {
  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  var sheet = getConfigSheet(spreadsheet);
  if (!sheet) return defaultCategories();

  var categories = [];
  var seen = {};
  var lastRow = sheet.getLastRow();
  if (lastRow >= CONFIG_FIRST_DATA_ROW) {
    sheet.getRange(
      CONFIG_FIRST_DATA_ROW, CONFIG_CATEGORY_NAME_COLUMN, lastRow - 1, CONFIG_CATEGORY_COLUMN_COUNT
    ).getValues().forEach(function (row) {
      var name = String(row[0]).trim();
      if (!name || seen[name.toLowerCase()]) return;
      seen[name.toLowerCase()] = true;
      var background = normalizeHexColor(row[1]) || DEFAULT_CATEGORY_BACKGROUND;
      categories.push({
        name: name,
        background: background,
        fontColor: normalizeHexColor(row[2]) || contrastingFontColor(background)
      });
    });
  }
  if (categories.length > 0) return categories;

  categories = defaultCategories();
  writeCategories(sheet, categories);
  return categories;
}

/**
 * Escreve as Áreas nas colunas C/D/E da aba Configurações (a partir da linha 2), apagando
 * as que estavam lá. Cada nome fica pintado com as suas cores, como uma legenda.
 */
function writeCategories(sheet, categories) {
  var lastRow = Math.max(sheet.getLastRow(), CONFIG_FIRST_DATA_ROW);
  sheet.getRange(
    CONFIG_FIRST_DATA_ROW, CONFIG_CATEGORY_NAME_COLUMN, lastRow - 1, CONFIG_CATEGORY_COLUMN_COUNT
  ).clear();
  if (categories.length === 0) return;

  var range = sheet.getRange(
    CONFIG_FIRST_DATA_ROW, CONFIG_CATEGORY_NAME_COLUMN, categories.length, CONFIG_CATEGORY_COLUMN_COUNT
  );
  range.setNumberFormat('@');
  range.setValues(categories.map(function (category) {
    return [category.name, category.background, category.fontColor];
  }));
  paintCategoryNames(sheet, categories);
}

/** Pinta cada nome da coluna C com o fundo e a letra da sua Área. */
function paintCategoryNames(sheet, categories) {
  if (categories.length === 0) return;
  sheet.getRange(CONFIG_FIRST_DATA_ROW, CONFIG_CATEGORY_NAME_COLUMN, categories.length, 1)
    .setBackgrounds(categories.map(function (category) { return [category.background]; }))
    .setFontColors(categories.map(function (category) { return [category.fontColor]; }));
}

/**
 * POST { action: 'setCategories', token, categories: [{ name, background, fontColor }] }.
 *
 * Substitui a lista inteira de Áreas (adicionar, remover ou mudar a cor é sempre mandar a
 * lista nova). Recusa nomes vazios ou repetidos e fundos fora do formato "#rrggbb" (sem
 * cor da letra válida, ela é calculada). Se
 * alguma Área removida ainda aparecer em uma aba de mês, devolve
 * ERROR_CODE_CATEGORY_IN_USE (com a lista em "inUse") e não altera nada.
 *
 * Depois de gravar as colunas C/D/E, atualiza as cores da coluna Área do modelo e de todas
 * as abas dos meses (a lista suspensa já lê a coluna C e se atualiza sozinha).
 */
function setCategories(rawCategories) {
  var categories = [];
  var seen = {};
  var list = rawCategories || [];
  for (var i = 0; i < list.length; i++) {
    var name = String(list[i].name || '').trim();
    var background = normalizeHexColor(list[i].background);
    if (!name) {
      return jsonResponse({ ok: false, error: 'Área sem nome' });
    }
    if (!background) {
      return jsonResponse({ ok: false, error: 'cor inválida na Área ' + name + ' (use #rrggbb)' });
    }
    if (seen[name.toLowerCase()]) {
      return jsonResponse({ ok: false, error: 'Área repetida: ' + name });
    }
    seen[name.toLowerCase()] = true;
    var fontColor = normalizeHexColor(list[i].fontColor) || contrastingFontColor(background);
    categories.push({ name: name, background: background, fontColor: fontColor });
  }
  if (categories.length === 0) {
    return jsonResponse({ ok: false, error: 'a lista de Áreas não pode ficar vazia' });
  }

  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  var removed = readCategories()
    .map(function (category) { return category.name; })
    .filter(function (name) { return !seen[name.toLowerCase()]; });
  var inUse = categoriesInUse(spreadsheet, removed);
  if (inUse.length > 0) {
    return jsonResponse({
      ok: false,
      code: ERROR_CODE_CATEGORY_IN_USE,
      error: 'Áreas usadas em gastos da planilha: ' + inUse.join(', '),
      inUse: inUse
    });
  }

  writeCategories(ensureConfigSheet(spreadsheet), categories);
  applyCategoriesToSheets(spreadsheet, categories, false);
  return jsonResponse({ ok: true, categories: categories });
}

/**
 * Gatilho simples do Google Planilhas: roda sozinho a cada edição feita à mão. Quando a
 * edição é nas Áreas (colunas C/D/E da aba Configurações), repinta os nomes e refaz as cores
 * da coluna Área no modelo e nas abas dos meses. A lista suspensa não precisa: ela lê a
 * coluna C diretamente.
 */
function onEdit(e) {
  if (!e || !e.range) return;
  var range = e.range;
  if (range.getSheet().getName() !== CONFIG_SHEET_NAME) return;
  var touchesCategories = range.getColumn() <= CONFIG_CATEGORY_FONT_COLOR_COLUMN &&
    range.getLastColumn() >= CONFIG_CATEGORY_NAME_COLUMN &&
    range.getLastRow() >= CONFIG_FIRST_DATA_ROW;
  if (!touchesCategories) return;
  applyCategoriesToAllSheets();
}

/**
 * Para rodar à mão no editor do Apps Script (o onEdit já faz isso a cada edição): repinta
 * os nomes das Áreas e aplica a lista suspensa e as cores da coluna Área no modelo e em
 * todas as abas dos meses.
 */
function applyCategoriesToAllSheets() {
  var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  applyCategoriesToSheets(spreadsheet, readCategories(), true);
}

/** Nomes de [names] que aparecem na coluna Área de alguma aba de mês (sem diferenciar maiúsculas). */
function categoriesInUse(spreadsheet, names) {
  if (names.length === 0) return [];
  var pending = {};
  names.forEach(function (name) { pending[name.toLowerCase()] = name; });

  var found = [];
  monthSheets(spreadsheet).forEach(function (sheet) {
    var lastRow = sheet.getLastRow();
    if (lastRow <= HEADER_ROWS) return;
    sheet.getRange(HEADER_ROWS + 1, CATEGORY_COLUMN, lastRow - HEADER_ROWS, 1).getValues()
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
 * Aplica lista suspensa e cores das Áreas no modelo (se existir) e nas abas dos meses.
 * Com [paintNames], também repinta os nomes na aba Configurações (quando a lista foi
 * editada à mão; ao gravar pelo app, writeCategories já pinta).
 */
function applyCategoriesToSheets(spreadsheet, categories, paintNames) {
  if (paintNames) {
    var configSheet = getConfigSheet(spreadsheet);
    if (configSheet) paintCategoryNames(configSheet, categories);
  }
  var template = spreadsheet.getSheetByName(TEMPLATE_SHEET_NAME);
  var sheets = monthSheets(spreadsheet);
  if (template) sheets.push(template);
  sheets.forEach(function (sheet) {
    applyCategoryFormatting(sheet, categories);
  });
}

/**
 * Na coluna Área (D3 para baixo) de [sheet]: troca as regras de formatação condicional
 * pelas cores de [categories] e define a lista suspensa, que lê os nomes da coluna C da
 * aba Configurações. As regras das outras colunas (ex.: Forma) ficam como estão.
 */
function applyCategoryFormatting(sheet, categories) {
  var otherRules = sheet.getConditionalFormatRules().filter(function (rule) {
    return !rule.getRanges().some(function (range) {
      return range.getColumn() === CATEGORY_COLUMN;
    });
  });
  sheet.setConditionalFormatRules(otherRules);
  applyColorRules(sheet, CATEGORY_RANGE, toColorRules(categories));
  var rule = categoryValidationRule(sheet.getParent());
  if (rule) sheet.getRange(CATEGORY_RANGE).setDataValidation(rule);
}

/**
 * Lista suspensa da coluna Área: as opções vêm do intervalo C2:C da aba Configurações,
 * então acompanham na hora qualquer Área adicionada ou removida (inclusive à mão). Outros
 * valores são recusados. Null se a aba Configurações ainda não existir.
 */
function categoryValidationRule(spreadsheet) {
  var configSheet = spreadsheet.getSheetByName(CONFIG_SHEET_NAME);
  if (!configSheet) return null;
  return SpreadsheetApp.newDataValidation()
    .requireValueInRange(configSheet.getRange(CONFIG_CATEGORIES_RANGE), true)
    .setAllowInvalid(false)
    .build();
}

/** Abas dos meses ("dezembro/2026"), sem o modelo nem a aba Configurações. */
function monthSheets(spreadsheet) {
  return spreadsheet.getSheets().filter(function (sheet) {
    return MONTH_SHEET_NAME_PATTERN.test(sheet.getName().trim());
  });
}

/** Áreas iniciais, no mesmo formato de readCategories. */
function defaultCategories() {
  return DEFAULT_CATEGORY_COLORS.map(function (color) {
    return {
      name: color.text,
      background: color.background,
      fontColor: color.fontColor || contrastingFontColor(color.background)
    };
  });
}

/** Áreas no formato de applyColorRules ({ text, background, fontColor }). */
function toColorRules(categories) {
  return categories.map(function (category) {
    return { text: category.name, background: category.background, fontColor: category.fontColor };
  });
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
    var background = normalizeHexColor(parts[1]) || DEFAULT_CATEGORY_BACKGROUND;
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
 * quando a coluna E está vazia; a mesma regra é a sugestão inicial no app.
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
 * Cria a aba do mês copiando a aba modelo (formatação, células mescladas e fórmula
 * incluídas) e a coloca como primeira aba da planilha.
 */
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
  // Abas antigas, criadas antes do modelo, ganham as cores das colunas Forma e Área (e a
  // lista suspensa das Áreas).
  if (!hasConditionalRulesInColumn(sheet, 3)) {
    applyColorRules(sheet, 'C3:C', PAYMENT_METHOD_COLORS);
  }
  if (!hasConditionalRulesInColumn(sheet, CATEGORY_COLUMN)) {
    applyCategoryFormatting(sheet, readCategories());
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
  // Linhas novas além do fim da aba não herdam a lista suspensa da coluna Área.
  var rule = cachedCategoryValidationRule();
  if (rule) sheet.getRange(lastRow, CATEGORY_COLUMN).setDataValidation(rule);
}

// Regra de validação das Áreas, montada uma vez por execução (cada execução do Web App
// começa com as variáveis globais zeradas).
var categoryValidationRuleCache = null;

function cachedCategoryValidationRule() {
  if (!categoryValidationRuleCache) {
    categoryValidationRuleCache = categoryValidationRule(SpreadsheetApp.getActiveSpreadsheet());
  }
  return categoryValidationRuleCache;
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
 * - colunas Forma (C3 para baixo) e Área (D3 para baixo) com cores conforme o valor; a
 *   coluna Área também tem a lista suspensa com as Áreas da aba Configurações (C2:C);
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
  applyCategoryFormatting(sheet, readCategories());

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
