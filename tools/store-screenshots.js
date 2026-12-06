// Frames the raw emulator captures in store/screenshots/src/*.png (1080x2400) as 1080x1920 (9:16) Play
// phone screenshots with a caption, or --tablet 7|10 for 7-inch (1080x1920) and 10-inch (1440x2560)
// tablet captures from store/screenshots-{7,10}in/src/*.png (1200x1920 / 1600x2560).
// Play rejects images taller than 2:1, so raw captures cannot be uploaded as they are.
//   node tools/store-screenshots.js               (phone; default)
//   node tools/store-screenshots.js --tablet 7    (7-inch tablet, en-US)
//   node tools/store-screenshots.js --tablet 10   (10-inch tablet, en-US)
// Every NN-*.png in the target directory is rebuilt; old framed files without a source are removed.
const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');
const CHROME = process.env.CHROME || 'C:/Program Files/Google/Chrome/Application/chrome.exe';

function parseTabletArg(argv) {
  for (let i = 0; i < argv.length; i++) {
    if (argv[i] === '--tablet' && argv[i + 1]) return argv[i + 1];
    if (argv[i].startsWith('--tablet=')) return argv[i].slice('--tablet='.length);
  }
  return null;
}

const tablet = parseTabletArg(process.argv.slice(2));
if (tablet !== null && tablet !== '7' && tablet !== '10') {
  console.error('usage: node tools/store-screenshots.js [--tablet 7|10]');
  process.exit(2);
}

const CONFIG = tablet === null ? {
  dir: path.resolve(__dirname, '../store/screenshots').replace(/\\/g, '/'),
  w: 1080, h: 1920, top: 96, pad: 70, titlePx: 60, subPx: 31, subGap: 16,
  devW: 702, devH: 1560, devTop: 330, radius: 52, border: 6,
  shots: [
    ['01-board', 'Tap. Slide. Bloom.', 'Every arrow leaves along its own line', '#3049D8', '#E9EDF8'],
    ['02-hint', 'Stuck? A hint lights the way', 'It shows an arrow that can leave now', '#0B7C75', '#E0F4F1'],
    ['03-shapes', 'Boards that bloom into shapes', 'Hearts, flowers, diamonds and circles', '#237A4B', '#E6F4E9'],
    ['04-hearts', 'Three hearts per board', 'A blocked arrow bumps back. No timer, ever', '#E5484D', '#E6F4E9'],
    ['05-daily', 'One Daily Bloom for everyone', 'Keep your streak, share a spoiler-free result', '#C23468', '#FCE6EF'],
    ['06-home', '2,000 levels, then Infinite Bloom', 'Calm, offline, and always solvable', '#3049D8', '#E9EDF8'],
  ],
} : tablet === '7' ? {
  dir: path.resolve(__dirname, '../store/screenshots-7in').replace(/\\/g, '/'),
  w: 1080, h: 1920, top: 96, pad: 70, titlePx: 60, subPx: 31, subGap: 16,
  devW: 900, devH: 1440, devTop: 400, radius: 40, border: 6,
  shots: [
    ['01-board', 'Tap. Slide. Bloom.', 'Every arrow leaves along its own line', '#3049D8', '#E9EDF8'],
    ['02-shapes', 'Boards that bloom into shapes', 'Hearts, flowers, diamonds and circles', '#237A4B', '#E6F4E9'],
    ['03-daily', 'One Daily Bloom for everyone', 'Keep your streak, share a spoiler-free result', '#C23468', '#FCE6EF'],
    ['04-home', '2,000 levels, then Infinite Bloom', 'Calm, offline, and always solvable', '#3049D8', '#E9EDF8'],
  ],
} : {
  dir: path.resolve(__dirname, '../store/screenshots-10in').replace(/\\/g, '/'),
  w: 1440, h: 2560, top: 128, pad: 94, titlePx: 80, subPx: 41, subGap: 22,
  devW: 1200, devH: 1920, devTop: 540, radius: 52, border: 8,
  shots: [
    ['01-board', 'Tap. Slide. Bloom.', 'Every arrow leaves along its own line', '#3049D8', '#E9EDF8'],
    ['02-shapes', 'Boards that bloom into shapes', 'Hearts, flowers, diamonds and circles', '#237A4B', '#E6F4E9'],
    ['03-daily', 'One Daily Bloom for everyone', 'Keep your streak, share a spoiler-free result', '#C23468', '#FCE6EF'],
    ['04-home', '2,000 levels, then Infinite Bloom', 'Calm, offline, and always solvable', '#3049D8', '#E9EDF8'],
  ],
};

const DIR = CONFIG.dir;
fs.mkdirSync(DIR, { recursive: true });
for (const f of fs.readdirSync(DIR)) {
  if (/^\d\d-.*\.png$/.test(f) && !CONFIG.shots.some(s => s[0] + '.png' === f)) fs.unlinkSync(`${DIR}/${f}`);
}
for (const [name, title, sub, accent, tint] of CONFIG.shots) {
  const srcImg = `${DIR}/src/${name}.png`;
  if (!fs.existsSync(srcImg)) {
    console.error('Missing raw capture:', srcImg);
    process.exit(3);
  }
  const html = `<!doctype html><html><head><meta charset="utf-8"><style>
html,body{margin:0;width:${CONFIG.w}px;height:${CONFIG.h}px;overflow:hidden;font-family:"Segoe UI",Roboto,Arial,sans-serif;background:#FFFFFF}
.bg{position:absolute;inset:0;background:linear-gradient(180deg,${tint} 0%,#FFFFFF 62%)}
.cap{position:absolute;left:0;right:0;top:${CONFIG.top}px;text-align:center;padding:0 ${CONFIG.pad}px}
.t{color:#1D2A4D;font-size:${CONFIG.titlePx}px;font-weight:900;line-height:1.1;letter-spacing:.3px;text-wrap:balance}
.s{color:${accent};font-size:${CONFIG.subPx}px;font-weight:600;margin-top:${CONFIG.subGap}px}
.ph{position:absolute;left:50%;top:${CONFIG.devTop}px;transform:translateX(-50%);width:${CONFIG.devW}px;height:${CONFIG.devH}px;border-radius:${CONFIG.radius}px;overflow:hidden;border:${CONFIG.border}px solid #FFFFFF;box-shadow:0 26px 70px rgba(29,42,77,.22),0 0 0 2px #DCE1EA}
.ph img{width:${CONFIG.devW}px;height:${CONFIG.devH}px;object-fit:contain;display:block}
</style></head><body><div class="bg"></div>
<div class="cap"><div class="t">${title}</div><div class="s">${sub}</div></div>
<div class="ph"><img src="file:///${srcImg}"></div>
</body></html>`;
  const htmlPath = `${DIR}/${name}.html`;
  fs.writeFileSync(htmlPath, html, 'utf8');
  const out = `${DIR}/${name}.png`.replace(/\//g, '\\');
  execSync(`"${CHROME}" --headless=new --disable-gpu --hide-scrollbars --no-sandbox --window-size=${CONFIG.w},${CONFIG.h} --screenshot="${out}" "file:///${DIR}/${name}.html"`, { stdio: 'ignore', timeout: 90000 });
  const b = fs.readFileSync(`${DIR}/${name}.png`);
  console.log(name, b.readUInt32BE(16) + 'x' + b.readUInt32BE(20), Math.round(b.length / 1024) + ' KB');
  fs.unlinkSync(htmlPath);
}
