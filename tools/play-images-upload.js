/* Arrow Bloom — upload store listing graphics (icon, feature graphic, phone + tablet screenshots)
 * for ONE language in ONE edit + ONE commit via the Play Developer API (edits.images.*).
 * Usage: node tools/play-images-upload.js <sa.json> <package> [lang=en-US] [--dry-run] [--list] [--only=t1,t2] [--root=dir]
 *   --list          open an edit, print the images currently on that listing, discard the edit (read-only)
 *   --dry-run       deleteall + upload inside an edit, read the counts back, then DELETE the edit (nothing published)
 *   --only=t1,t2    restrict to comma-separated types (e.g. sevenInchScreenshots,tenInchScreenshots)
 *   --root=dir      override repo root holding store/ (used for isolated dry-run validation tests)
 * Files, relative to root: store/icon-512.png, store/feature-1024x500.png,
 *   store/screenshots/NN-*.png, store/screenshots-7in/NN-*.png, store/screenshots-10in/NN-*.png.
 * Languages without their own graphics fall back to the default language's graphics on Play.
 * Fails CLOSED: every file is checked (PNG, size, dimensions, aspect, count) before the edit is opened.
 * Node 16 compatible: built-in https + crypto only. */
const fs=require('fs'),path=require('path'),crypto=require('crypto'),https=require('https');
const rawArgs=process.argv.slice(2);
const pos=[],flags=[];
for(const a of rawArgs){
 if(a.startsWith('--'))flags.push(a);
 else pos.push(a);
}
for(const f of flags){
 if(f!=='--dry-run'&&f!=='--list'&&!f.startsWith('--only=')&&!f.startsWith('--root=')){
  console.error('unknown flag: '+f);process.exit(2);
 }
}
if(pos.length>3){console.error('unexpected argument: '+pos.slice(3).join(' '));process.exit(2);}
const [KEY,PKG,LANG='en-US']=pos;
const DRY=flags.includes('--dry-run'),LIST=flags.includes('--list');
const onlyFlag=flags.find(f=>f.startsWith('--only='));
const rootFlag=flags.find(f=>f.startsWith('--root='));
if(!KEY||!PKG){console.error('usage: <sa.json> <package> [lang] [--dry-run] [--list] [--only=t1,t2] [--root=dir]');process.exit(2);}
const ROOT=rootFlag?path.resolve(rootFlag.slice('--root='.length)):path.resolve(__dirname,'..');
const listPngs=sub=>{const d=path.join(ROOT,sub);return fs.existsSync(d)?fs.readdirSync(d).filter(f=>/^\d\d-.*\.png$/.test(f)).sort().map(f=>path.join(d,f)):[];};
const ALL_PLAN=[
 {type:'icon',min:1,max:1,files:[path.join(ROOT,'store/icon-512.png')]},
 {type:'featureGraphic',min:1,max:1,files:[path.join(ROOT,'store/feature-1024x500.png')]},
 {type:'phoneScreenshots',min:2,max:8,files:listPngs('store/screenshots')},
 {type:'sevenInchScreenshots',min:1,max:8,files:listPngs('store/screenshots-7in')},
 {type:'tenInchScreenshots',min:1,max:8,files:listPngs('store/screenshots-10in')},
];
const VALID_TYPES=new Set(ALL_PLAN.map(p=>p.type));
let onlySet=null;
if(onlyFlag){
 const parts=onlyFlag.slice('--only='.length).split(',').map(s=>s.trim()).filter(Boolean);
 for(const t of parts){if(!VALID_TYPES.has(t)){console.error('unknown image type in --only: '+t);process.exit(2);}}
 if(!parts.length){console.error('empty --only flag');process.exit(2);}
 onlySet=new Set(parts);
}
const PLAN=LIST?(onlySet?ALL_PLAN.filter(p=>onlySet.has(p.type)):ALL_PLAN)
 :onlySet?ALL_PLAN.filter(p=>onlySet.has(p.type))
 :ALL_PLAN.filter(p=>!p.type.includes('Inch')||p.files.length>0);
const b64=s=>Buffer.from(s).toString('base64').replace(/\+/g,'-').replace(/\//g,'_').replace(/=+$/,'');
const req=(o,b)=>new Promise((res,rej)=>{const r=https.request(o,x=>{let d=[];x.on('data',c=>d.push(c));x.on('end',()=>res({status:x.statusCode,body:Buffer.concat(d).toString('utf8')}))});r.on('error',rej);if(b)r.write(b);r.end()});
async function token(){const sa=JSON.parse(fs.readFileSync(KEY,'utf8'));const now=Math.floor(Date.now()/1000);
 const si=`${b64(JSON.stringify({alg:'RS256',typ:'JWT'}))}.${b64(JSON.stringify({iss:sa.client_email,scope:'https://www.googleapis.com/auth/androidpublisher',aud:sa.token_uri,iat:now,exp:now+3600}))}`;
 const sg=crypto.createSign('RSA-SHA256');sg.update(si);
 const form=`grant_type=${encodeURIComponent('urn:ietf:params:oauth:grant-type:jwt-bearer')}&assertion=${si}.${b64(sg.sign(sa.private_key))}`;
 const r=await req({method:'POST',hostname:'oauth2.googleapis.com',path:'/token',headers:{'Content-Type':'application/x-www-form-urlencoded','Content-Length':Buffer.byteLength(form)}},form);
 const j=JSON.parse(r.body);if(!j.access_token)throw new Error('auth: '+r.body.slice(0,200));return j.access_token;}
const H='androidpublisher.googleapis.com';
function png(file){const b=fs.readFileSync(file);if(b.length<24||b.readUInt32BE(0)!==0x89504e47)throw new Error('not a PNG: '+file);return{b,w:b.readUInt32BE(16),h:b.readUInt32BE(20)};}
function validate(){let bad=false;
 for(const p of PLAN){
  if(p.files.length<p.min||p.files.length>p.max){console.log(`✗ ${p.type} count ${p.files.length} (Play needs ${p.min}–${p.max})`);bad=true;}
  for(const f of p.files){
   if(!fs.existsSync(f)){console.log(`✗ missing ${f}`);bad=true;continue;}
   let info;try{info=png(f);}catch(e){console.log(`✗ ${e.message}`);bad=true;continue;}
   const{b,w,h}=info;
   const ratio=Math.max(w,h)/Math.min(w,h);
   let ok=b.length<=8*1024*1024;
   if(p.type==='icon')ok=ok&&w===512&&h===512;
   if(p.type==='featureGraphic')ok=ok&&w===1024&&h===500;
   if(p.type==='phoneScreenshots'||p.type==='sevenInchScreenshots')ok=ok&&w>=320&&h>=320&&w<=3840&&h<=3840&&ratio<=2;
   if(p.type==='tenInchScreenshots')ok=ok&&w>=1080&&h>=1080&&w<=7680&&h<=7680&&ratio<=2;
   console.log(`${ok?'✓':'✗'} ${p.type.padEnd(20)} ${path.basename(f).padEnd(24)} ${w}x${h} (ratio ${ratio.toFixed(2)}) ${Math.round(b.length/1024)} KB`);if(!ok)bad=true;}}
 return!bad;}
(async()=>{
 if(!LIST&&!validate()){console.error('\nVALIDATION FAILED — nothing sent.');process.exit(3);}
 const tk=await token();const A={Authorization:`Bearer ${tk}`};
 const base=`/androidpublisher/v3/applications/${PKG}/edits`;
 const mk=await req({method:'POST',hostname:H,path:base,headers:{...A,'Content-Length':0}});
 if(mk.status!==200)throw new Error('edits.insert '+mk.status+' '+mk.body.slice(0,300));
 const id=JSON.parse(mk.body).id;console.log(`edit ${id} opened${LIST?' (LIST — read-only, will be discarded)':DRY?' (DRY RUN — will be discarded)':''}`);
 const list=async t=>{const g=await req({method:'GET',hostname:H,path:`${base}/${id}/listings/${LANG}/${t}`,headers:A});if(g.status!==200)return{err:g.status+' '+g.body.slice(0,120)};return{images:(JSON.parse(g.body||'{}').images||[])};};
 let fail=false;
 if(LIST){for(const p of PLAN){const r=await list(p.type);console.log(`${p.type.padEnd(16)} ${r.err?'HTTP '+r.err:r.images.length+' image(s)'+(r.images.length?': '+r.images.map(i=>i.id).join(', '):'')}`);}}
 else{for(const p of PLAN){
  const del=await req({method:'DELETE',hostname:H,path:`${base}/${id}/listings/${LANG}/${p.type}`,headers:A});
  console.log(`${p.type}: deleteall → HTTP ${del.status}`);if(del.status!==200){fail=true;continue;}
  for(const f of p.files){const{b}=png(f);let up,tries=0;
   for(;;){up=await req({method:'POST',hostname:H,path:`/upload/androidpublisher/v3/applications/${PKG}/edits/${id}/listings/${LANG}/${p.type}?uploadType=media`,headers:{...A,'Content-Type':'image/png','Content-Length':b.length}},b);if(up.status<500||++tries>=4)break;await new Promise(r=>setTimeout(r,800*tries));}
   console.log(`  upload ${path.basename(f).padEnd(24)} → HTTP ${up.status}${up.status!==200?'  '+up.body.slice(0,200):''}`);if(up.status!==200)fail=true;}
  const r=await list(p.type);const n=r.images?r.images.length:-1;const ok=n===p.files.length;console.log(`  read-back ${n}/${p.files.length} ${ok?'✓':'✗'}`);if(!ok)fail=true;}}
 if(LIST||DRY||fail){const d=await req({method:'DELETE',hostname:H,path:`${base}/${id}`,headers:A});console.log(`edit discarded (HTTP ${d.status}). Nothing published.${fail?' (FAILURES above)':''}`);process.exit(fail?5:0);}
 const cm=await req({method:'POST',hostname:H,path:`${base}/${id}:commit`,headers:{...A,'Content-Length':0}});
 console.log(`edits.commit → HTTP ${cm.status}`);if(cm.status!==200){console.log(cm.body.slice(0,600));process.exit(6);}
 console.log(`\n✔ graphics for ${LANG} COMMITTED in one edit.`);
})().catch(e=>{console.error('FATAL',e.message);process.exit(1)});
