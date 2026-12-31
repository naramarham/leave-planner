/* Leave Planner reports
   Receives the messages people write in the app under Settings, Report a problem or idea, and emails them to the
   Google account that owns this script. Setup and changes: see README.md in this folder. */
var OWNER = 'naramarham';                 // start of every email subject
var PER_MINUTE = 5, PER_DAY = 50;         // for everybody together. Google allows about 100 emails a day on a free account
var KINDS = { bug: 'Problem', holiday: 'Wrong holiday', idea: 'Suggestion', other: 'Other' };

/* Choose sendTest at the top and press Run to email yourself a test and see any error in the log */
function sendTest() { console.log(JSON.stringify(receive({ k: 'other', m: 'Test ' + new Date().toISOString() }))); }

function doPost(e) {
  var lock = LockService.getScriptLock();
  try {
    lock.waitLock(15000);
    return reply(receive(JSON.parse(e.postData.contents)));
  } catch (err) {
    console.error(err);
    return reply({ ok: false, e: 'error' });
  } finally {
    lock.releaseLock();
  }
}

function doGet() { return reply({ ok: true }); } // only says that the address works

function receive(o) {
  var text = clean(o.m, 1000, true), kind = KINDS.hasOwnProperty(o.k) ? o.k : 'other';
  if (o.w) return { ok: true };           // a hidden box that only robots fill in
  if (text.length < 3) return { ok: false, e: 'text' };

  var cache = CacheService.getScriptCache(), same = 'm' + hash(kind + text), minute = 't' + Math.floor(Date.now() / 60000);
  if (cache.get(same)) return { ok: true }; // the same message again, for example after a slow connection: already sent
  var props = PropertiesService.getScriptProperties(), today = new Date().toISOString().slice(0, 10);
  var saved = String(props.getProperty('day') || '').split(' '), sent = saved[0] === today ? +saved[1] || 0 : 0, now = +cache.get(minute) || 0;
  if (sent >= PER_DAY) return { ok: false, e: 'day' };
  if (now >= PER_MINUTE) return { ok: false, e: 'busy' };

  var from = clean(o.r, 100);
  if (!/^[^\s@<>,;"]+@[^\s@<>,;"]+\.[^\s@<>,;"]+$/.test(from)) from = '';
  var mail = {
    to: Session.getEffectiveUser().getEmail(),
    subject: OWNER + ' | ' + KINDS[kind] + ' | ' + clean(text, 60),
    name: 'Leave Planner',
    body: text + '\n\n----------\n' +
      'Type: ' + KINDS[kind] + '\n' +
      'Reply to: ' + (from || 'not given') + '\n' +
      'App version: ' + clean(o.v, 40) + '\n' +
      'Country: ' + clean(o.c, 40) + (o.y ? ', year viewed: ' + clean(o.y, 4) : '') + '\n' +
      'Language: ' + clean(o.l, 10) + '\n' +
      'Device: ' + clean(o.d, 300) + '\n\n' +
      'Written by somebody using the app. Be careful with links in it.'
  };
  if (from) mail.replyTo = from;
  MailApp.sendEmail(mail);

  props.setProperty('day', today + ' ' + (sent + 1));
  cache.put(minute, String(now + 1), 120);
  cache.put(same, '1', 21600);
  return { ok: true };
}

function clean(v, max, lines) {
  v = String(v === undefined || v === null ? '' : v).replace(lines ? /[\u0000-\u0009\u000b-\u001f\u007f]/g : /[\u0000-\u001f\u007f\u2028\u2029]+/g, lines ? '' : ' ').trim();
  return v.slice(0, max);
}
function hash(s) { return Utilities.base64EncodeWebSafe(Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_256, s, Utilities.Charset.UTF_8)); }
function reply(o) { return ContentService.createTextOutput(JSON.stringify(o)).setMimeType(ContentService.MimeType.JSON); }
