/**
 * MeusGastos - endpoint de sincronização.
 *
 * Este arquivo é colado no editor do Apps Script (Extensions > Apps Script, dentro do
 * próprio Google Sheets) e implantado como Web App. Não faz parte do build do Android -
 * é referência para colar manualmente. Passo a passo completo em ../SETUP.md.
 */

// Precisa ser IDÊNTICO ao valor de APPS_SCRIPT_SHARED_SECRET em local.properties.
var SHARED_SECRET = '@quiN#oH3in!@GooGl3_SHEE7!2';

function doPost(e) {
  try {
    var data = JSON.parse(e.postData.contents);

    if (data.token !== SHARED_SECRET) {
      return jsonResponse({ ok: false, error: 'token inválido' });
    }

    var sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(data.month)
 //     ?? SpreadsheetApp.getActiveSpreadsheet().getSheets()[0];

    if (!sheet) {
      return jsonResponse({ ok: false, error: 'aba "' + sheet + '" não encontrada' });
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
