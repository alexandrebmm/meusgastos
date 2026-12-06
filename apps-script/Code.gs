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

/**
 * GET sem token: teste simples da implantação (colar a URL no navegador).
 * GET com ?token=...&month=novembro/2026: devolve os gastos da aba com esse nome
 * (formato MMMM/yyyy, em português do Brasil), em JSON:
 *   { ok: true, month: "novembro/2026", expenses: [{ date: "yyyy-MM-dd", amount: 12.34, paymentMethod, category, place, description }] }
 * Se a aba não existir, devolve a lista vazia. Linhas sem uma data válida na coluna A
 * (cabeçalhos, totais, linhas vazias) são ignoradas.
 */
function doGet(e) {
  var params = e && e.parameter ? e.parameter : {};
  if (!params.token) {
    return ContentService
      .createTextOutput('MeusGastos Apps Script está no ar.')
      .setMimeType(ContentService.MimeType.TEXT);
  }

  try {
    if (params.token !== SHARED_SECRET) {
      return jsonResponse({ ok: false, error: 'token inválido' });
    }

    var month = String(params.month || '').trim().toLowerCase();
    if (!month) {
      return jsonResponse({ ok: false, error: 'parâmetro month ausente (formato MMMM/yyyy, ex.: novembro/2026)' });
    }

    var spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
    // Procura a aba pelo nome sem diferenciar maiúsculas ("Novembro/2026" = "novembro/2026").
    var sheet = spreadsheet.getSheets().filter(function (candidate) {
      return candidate.getName().trim().toLowerCase() === month;
    })[0];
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
  var text = String(value).replace(/[^\d,.-]/g, '');
  if (text.indexOf(',') >= 0) text = text.replace(/\./g, '').replace(',', '.');
  var number = parseFloat(text);
  return isNaN(number) ? 0 : number;
}

function jsonResponse(obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}
