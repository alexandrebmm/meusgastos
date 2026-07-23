/**
 * MeusGastos - endpoint de sincronização.
 *
 * Este arquivo é colado no editor do Apps Script (Extensions > Apps Script, dentro do
 * próprio Google Sheets) e implantado como Web App. Não faz parte do build do Android -
 * é referência para colar manualmente. Passo a passo completo em ../SETUP.md.
 */

// Precisa ser IDÊNTICO ao valor de APPS_SCRIPT_SHARED_SECRET em local.properties.
var SHARED_SECRET = '4quiN#oH3in!@google';

// Nome da aba onde as despesas serão gravadas. Deixe '' para usar a primeira aba.
var SHEET_NAME = 'julho/2026';

function doPost(e) {
  try {
    var data = JSON.parse(e.postData.contents);

    if (data.token !== SHARED_SECRET) {
      return jsonResponse({ ok: false, error: 'token inválido' });
    }

    var sheet = SHEET_NAME
      ? SpreadsheetApp.getActiveSpreadsheet().getSheetByName(SHEET_NAME)
      : SpreadsheetApp.getActiveSpreadsheet().getSheets()[0];

    if (!sheet) {
      return jsonResponse({ ok: false, error: 'aba "' + SHEET_NAME + '" não encontrada' });
    }

    var rows = data.rows || [];
    rows.forEach(function (row) {
      sheet.appendRow(row);
    });

    return jsonResponse({ ok: true, inserted: rows.length });
  } catch (err) {
    return jsonResponse({ ok: false, error: String(err) });
  }
}

// GET simples para testar a implantação colando a URL no navegador.
function doGet() {
  return ContentService
    .createTextOutput('MeusGastos Apps Script está no ar.')
    .setMimeType(ContentService.MimeType.TEXT);
}

function jsonResponse(obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}
