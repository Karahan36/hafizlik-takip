const {chromium,devices}=require('playwright'),A=require('assert'),fs=require('fs');const S='/tmp/claude-0/s/544554899789/scratchpad/';(async()=>{
const b=await chromium.launch();const ic=await b.newPage();const src='data:image/png;base64,'+fs.readFileSync(S+'amblem.png','base64');
for(const n of [180,192,512]){await ic.setViewportSize({width:n,height:n});await ic.setContent(`<body style="margin:0;background:#fff;display:grid;place-items:center;height:100vh"><img src="${src}" style="width:80%">`);await ic.waitForTimeout(100);await ic.screenshot({path:`/home/user/telefon/icon-${n}.png`})}
const c=await b.newContext({...devices['iPhone 13']}),p=await c.newPage(),errs=[];p.on('pageerror',e=>errs.push(e.message));p.on('dialog',d=>d.accept());
await p.addInitScript(()=>{window.shared=[];navigator.canShare=()=>true;navigator.share=async o=>{shared.push(o.files[0].name+':'+o.files[0].size)}});
await p.goto('http://localhost:8123/hafizlik/');await p.waitForSelector('#login');A(await p.getByText('Önce telefonunuza ekleyin').count());await p.screenshot({path:S+'ios1.png',fullPage:true});
await p.evaluate(()=>navigator.serviceWorker.ready);await p.waitForTimeout(400);
const cdp=await c.newCDPSession(p);console.log('manifest errors',JSON.stringify((await cdp.send('Page.getAppManifest')).errors),'install errors',JSON.stringify((await cdp.send('Page.getInstallabilityErrors')).installabilityErrors));
await c.setOffline(true);await p.reload();await p.waitForSelector('#login');console.log('ok offline');
await p.fill('[name=eposta]','yonetici@ornek.tr');await p.fill('[name=sifre]','12345678');await p.click('#login button');await p.waitForSelector('nav');
for(const g of ['ogr','hoca','kurs','ders','yoklama','sinav','onay','ayar','ozet']){await p.click(`nav [data-page=${g}]`);const w=await p.evaluate(()=>[document.documentElement.scrollWidth,innerWidth]);A(w[0]<=w[1],g+w)}
await p.evaluate(i=>{sel=bak=i;oSek='ozet';page='ogr';duz=null;render()},1);await p.click('[data-act=pdf]');await p.click('nav [data-page=ayar]');await p.evaluate(async()=>yedekAnahtarYaz(await yedekTuret('denemesifre',new Uint8Array(16),1000)));await p.click('.card [data-act=backup]');await p.waitForTimeout(200);console.log('shared',await p.evaluate(()=>shared));
await p.click('nav [data-page=ders]');await p.selectOption('#sel','1');await p.screenshot({path:S+'ios2.png'});
await p.click('nav [data-page=ayar]');await p.screenshot({path:S+'ios3.png'});A.deepEqual(errs,[]);await b.close();console.log('ALL PASS')})().catch(e=>{console.log('FAIL',e);process.exit(1)})
