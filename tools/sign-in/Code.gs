/**
 * Luna sign-in: the small online helper that lets people in by email.
 *
 * - "Allowed" sheet, column A: the email addresses that may sign in (one per row, no heading needed).
 * - "Sessions" sheet (made automatically): who is signed in, on what, and when it was last used. Delete a row to sign that
 *   person out; remove their email from "Allowed" and they are signed out the next time Luna opens online.
 * - Codes are 6 digits, last 10 minutes, and allow 5 wrong tries. They are emailed from this Google account.
 *
 * Nothing secret is in the Luna app: it only knows this script's web address.
 */
var CODE_MINUTES = 10;
var MAX_WRONG = 5;
var MAX_REQUESTS_PER_HOUR = 5;
var SESSION_DAYS = 120;
// Leave empty when the script is opened from the sheet (Extensions > Apps Script). For a stand-alone script, the sheet's id (the long part of its address).
var SHEET_ID = '';

function book_() { return SHEET_ID ? SpreadsheetApp.openById(SHEET_ID) : SpreadsheetApp.getActive(); }

function doGet() { return json_({ ok: true, service: 'luna-sign-in' }); }

function doPost(e) {
  var lock = LockService.getScriptLock();
  lock.waitLock(20000);
  try {
    var b = JSON.parse(e.postData.contents);
    if (b.action === 'request') return json_(requestCode_(b));
    if (b.action === 'verify') return json_(verify_(b));
    if (b.action === 'check') return json_(check_(b));
    return json_({ ok: false, error: 'bad' });
  } catch (err) {
    return json_({ ok: false, error: 'server' });
  } finally {
    lock.releaseLock();
  }
}

function json_(o) { return ContentService.createTextOutput(JSON.stringify(o)).setMimeType(ContentService.MimeType.JSON); }

function norm_(s) { return String(s || '').trim().toLowerCase(); }

function hash_(s) {
  var salt = PropertiesService.getScriptProperties().getProperty('SALT');
  if (!salt) { salt = Utilities.getUuid() + Utilities.getUuid(); PropertiesService.getScriptProperties().setProperty('SALT', salt); }
  return Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_256, salt + s).map(function (b) { return ('0' + (b & 0xff).toString(16)).slice(-2); }).join('');
}

function allowed_(email) {
  var sheet = book_().getSheetByName('Allowed');
  if (!sheet || sheet.getLastRow() < 1) return false;
  var rows = sheet.getRange(1, 1, sheet.getLastRow(), 1).getValues();
  for (var i = 0; i < rows.length; i++) if (norm_(rows[i][0]) === email) return true;
  return false;
}

function sessions_() {
  var ss = book_();
  var s = ss.getSheetByName('Sessions');
  if (!s) { s = ss.insertSheet('Sessions'); s.appendRow(['Email', 'Key (do not change)', 'Device', 'Signed in', 'Last used']); }
  return s;
}

// A request always answers "ok", so nobody can use it to find out who is on the list.
function requestCode_(b) {
  var email = norm_(b.email);
  if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email) || !allowed_(email)) return { ok: true };
  var cache = CacheService.getScriptCache();
  var n = Number(cache.get('req:' + email) || 0);
  if (n >= MAX_REQUESTS_PER_HOUR) return { ok: true };
  cache.put('req:' + email, String(n + 1), 3600);
  var code = ('000000' + (parseInt(Utilities.getUuid().replace(/-/g, '').slice(0, 8), 16) % 1000000)).slice(-6);
  cache.put('code:' + email, JSON.stringify({ h: hash_(email + ':' + code), t: 0 }), CODE_MINUTES * 60);
  try {
    var spaced = code.slice(0, 3) + ' ' + code.slice(3);
    var plain = 'Luna sign-in code: ' + spaced + '\n\nEnter this code in Luna to sign in. It works for ' + CODE_MINUTES +
      ' minutes and can only be used once.\n\nDid not ask for this? You can safely ignore this email.\n\n' +
      '--\nThis is an automatic message from a no-reply address. Please do not reply to it.';
    // Colours match the app's blue look: deep navy to bright blue, white text, light-blue accent.
    var html = '<div style="background:#0A2C86;background-image:linear-gradient(160deg,#030B2E 0%,#0A2C86 55%,#1F63E0 100%);padding:36px 12px;font-family:Arial,Helvetica,sans-serif;">' +
      '<table role="presentation" align="center" width="100%" style="max-width:460px;background:#020822;border:1px solid #1F63E0;border-radius:18px;overflow:hidden;">' +
      '<tr><td align="center" style="padding:30px 28px 6px 28px;color:#ffffff;font-size:30px;font-weight:bold;letter-spacing:6px;">LUNA</td></tr>' +
      '<tr><td align="center" style="padding:0 28px 22px 28px;color:#5CB8FF;font-size:13px;letter-spacing:2px;">SIGN IN</td></tr>' +
      '<tr><td align="center" style="padding:0 28px 14px 28px;color:#ffffff;font-size:16px;line-height:1.5;">Enter this code on your TV to sign in:</td></tr>' +
      '<tr><td align="center" style="padding:4px 28px 20px 28px;"><div bgcolor="#EEF3FF" style="background:#EEF3FF;border:2px solid #5CB8FF;border-radius:12px;padding:20px 0;' +
      'font-size:40px;font-weight:bold;letter-spacing:9px;color:#030B2E;font-family:Consolas,Menlo,monospace;">' + spaced + '</div></td></tr>' +
      '<tr><td align="center" style="padding:0 34px 26px 34px;color:rgba(255,255,255,0.62);font-size:14px;line-height:1.55;">It works for ' + CODE_MINUTES +
      ' minutes and can only be used once. Did not ask for this? You can safely ignore this email.</td></tr>' +
      '<tr><td align="center" style="background:#030B2E;padding:14px 28px;color:rgba(255,255,255,0.45);font-size:12px;line-height:1.5;">' +
      'This is an automatic message from a no-reply address. Please do not reply to it.</td></tr>' +
      '</table></div>';
    MailApp.sendEmail({
      to: email,
      name: 'Luna (no reply)',
      replyTo: 'noreply@example.com',
      subject: 'Your Luna sign-in code: ' + spaced,
      body: plain,
      htmlBody: html,
    });
  } catch (err) { /* over the daily email limit: the person just asks again tomorrow */ }
  return { ok: true };
}

function verify_(b) {
  var email = norm_(b.email), code = String(b.code || '').replace(/\D/g, '');
  var cache = CacheService.getScriptCache();
  var raw = cache.get('code:' + email);
  if (!raw || !allowed_(email)) return { ok: false, error: 'expired' };
  var entry = JSON.parse(raw);
  if (entry.t >= MAX_WRONG) { cache.remove('code:' + email); return { ok: false, error: 'locked' }; }
  if (entry.h !== hash_(email + ':' + code)) {
    entry.t += 1;
    cache.put('code:' + email, JSON.stringify(entry), CODE_MINUTES * 60);
    return { ok: false, error: entry.t >= MAX_WRONG ? 'locked' : 'wrong' };
  }
  cache.remove('code:' + email);
  var token = Utilities.getUuid() + Utilities.getUuid();
  var now = new Date();
  sessions_().appendRow([email, hash_(token), String(b.device || '').slice(0, 60), now, now]);
  return { ok: true, token: token };
}

// Is this sign-in still wanted? Yes while the person is on the "Allowed" list and the sign-in has been used recently.
function check_(b) {
  var key = hash_(String(b.token || ''));
  var s = sessions_();
  var last = s.getLastRow();
  if (last < 2) return { ok: false };
  var rows = s.getRange(2, 1, last - 1, 5).getValues();
  for (var i = 0; i < rows.length; i++) {
    if (rows[i][1] !== key) continue;
    var ageDays = (new Date() - new Date(rows[i][4])) / 86400000;
    if (!allowed_(norm_(rows[i][0])) || ageDays > SESSION_DAYS) { s.deleteRow(i + 2); return { ok: false }; }
    s.getRange(i + 2, 5).setValue(new Date());
    return { ok: true };
  }
  return { ok: false };
}
