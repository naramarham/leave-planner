// Run this before every release: node tools/check-release.js
// It stops a version from going out without a "What's new" text for the people who use the app.
const fs = require('fs'), path = require('path');
const root = path.join(__dirname, '..'), read = f => fs.readFileSync(path.join(root, f), 'utf8');
const LANGS = ['en', 'ur', 'ar', 'zh', 'hi', 'es', ...fs.readdirSync(path.join(root, 'lang')).map(f => f.replace('.json', ''))];
const problems = [], bad = m => problems.push(m);

const version = (/var VERSION = '(\d+\.\d+\.\d+)'/.exec(read('index.html')) || [])[1];
let news = [];
try { news = JSON.parse(read('whatsnew.json')).versions; } catch (e) { bad('whatsnew.json cannot be read: ' + e.message); }

const num = v => v.split('.').reduce((a, x) => a * 1000 + +x, 0);
if (!news.length || news[0].v !== version) bad(`whatsnew.json must start with version ${version}, but starts with ${news.length ? news[0].v : 'nothing'}`);
news.forEach((n, i) => {
  if (i && num(n.v) >= num(news[i - 1].v)) bad(`${n.v}: the newest version comes first`);
  if (!/^20\d\d-\d\d-\d\d$/.test(n.d)) bad(`${n.v}: needs a date like 2027-01-31`);
  const items = [...(n.new || []), ...(n.fixed || [])];
  if (!items.length && !n.none) bad(`${n.v}: no text. If nobody will notice this version, write "none": true`);
  items.forEach(x => LANGS.forEach(l => {
    if (!x[l] || !x[l].trim()) bad(`${n.v}: "${(x.en || '').slice(0, 40)}" is missing in ${l}`);
    else if (x[l].length > 170) bad(`${n.v}: "${x[l].slice(0, 40)}" is too long in ${l}`);
  }));
});

// Only what people notice belongs in these texts. Nothing private, and nothing about how the app is built.
const PRIVATE = [
  [/[\w.+-]+@[\w-]+\.\w+/, 'an email address'], [/\b[A-Z]:\\|\/home\/|\/Users\//, 'a folder on a computer'],
  [/\b(password|passcode|secret|private key|signing key|keystore|access token|api key)\b/i, 'a word about passwords or keys'],
  [/\b(localStorage|JSON|regex|commit|refactor|unit test|test suite|function|variable|cache|sha-?256|xss|vulnerab\w+|exploit|bypass)\b/i, 'a technical word'],
  [/\b(tester|colleague at|office laptop)\b/i, 'a word about people behind the app'], [/\+?\d[\d ()-]{9,}\d/, 'a phone number']
];
const scan = (where, text) => PRIVATE.forEach(([re, what]) => { const m = re.exec(text); if (m) bad(`${where} has ${what}: "${m[0]}"`); });
news.forEach(n => [...(n.new || []), ...(n.fixed || [])].forEach(x => scan('whatsnew.json ' + n.v, x.en || '')));

const log = read('CHANGELOG.md');
if (!log.includes(`\n## ${version}\n`)) bad(`CHANGELOG.md has no heading for ${version}`);
log.split(/\n(?=## )/).slice(1).forEach(part => scan('CHANGELOG.md ' + part.slice(3, part.indexOf('\n')), part));
if (!read('README.md').includes(`**Latest version:** ${version} `)) bad(`README.md does not say that ${version} is the latest version`);

if (problems.length) { console.error('Not ready to release:\n- ' + problems.join('\n- ')); process.exit(1); }
console.log(`Version ${version} is ready: its texts are complete in ${LANGS.length} languages.`);
