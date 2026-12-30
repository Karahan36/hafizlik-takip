// Yedek hatırlatması (2.7)
const {chromium,devices}=require('playwright'),A=require('assert');(async()=>{const b=await chromium.launch(),errs=[];
const ac=async(o,tel)=>{const p=await(await b.newContext({...o,timezoneId:'Europe/Istanbul',serviceWorkers:'block',acceptDownloads:true})).newPage();p.setDefaultTimeout(6000);p.on('pageerror',e=>errs.push(e.message));p.on('dialog',d=>d.accept());await p.clock.install({time:new Date('2026-12-30T12:00:00+03:00')});if(tel)await p.addInitScript(()=>{window.D=[];window.Z=[];window.Telefon={paylasDosya:(v,a,t)=>D.push([v,a,t]),yedekDurum:z=>Z.push(z)}});await p.goto('http://localhost:8123/hafizlik/');await p.waitForSelector('#login');await p.fill('[name=eposta]','yonetici@ornek.tr');await p.fill('[name=sifre]','12345678');await p.click('#login button');await p.waitForSelector('#app nav',{state:'attached'});return p};
const p=await ac(devices['Pixel 7'],true),K=()=>p.locator('.yedekK').count(),cl=()=>p.locator('.yedekK').getAttribute('class');
const Z=()=>p.evaluate(()=>Z.map(z=>z&&new Date(z).toLocaleString('sv')));A.deepEqual(await Z(),['2026-12-30 18:00:00']);A.equal(await K(),1);A.equal(await cl(),'yedekK kotu');A(await p.getByText('Henüz yedek alınmadı').count());A(await p.evaluate(()=>document.querySelector('.yedekK').compareDocumentPosition(document.querySelector('.olculer'))&4));
await p.clock.runFor(4000);await p.screenshot({path:'yedek1.png'});
// gönder: onaylanana kadar alınmış sayılmaz, dosya geçerli yedektir
await p.click('[data-act=yedekGonder]');await p.waitForFunction(()=>D.length);const[v,a,t]=(await p.evaluate(()=>D))[0];A.equal(a,'hafizlik-yedek-2026-12-30.json');A.equal(t,'application/json');A.equal(JSON.parse(Buffer.from(v,'base64')).students.length,1);A.equal(await p.evaluate(()=>db.yedek),undefined);await p.screenshot({path:'yedek2.png'});
await p.click('[data-act=yedekOlmadi]');A.equal(await K(),1);await p.click('[data-act=yedekGonder]');await p.click('[data-act=yedekTamam]');A.equal(await p.evaluate(()=>db.yedek),'2026-12-30');A.equal((await Z()).at(-1),0);A.equal(await K(),0);
// değişiklik yoksa hiç çıkmaz; değişince 3. gün turuncu, 7. gün kırmızı
const gun=async n=>{await p.clock.fastForward(n*864e5);await p.evaluate(()=>render())};await gun(5);A.equal(await K(),0);
await p.evaluate(()=>{db.ezber.push({id:9,s:1,tarih:today(),tur:'Tekrar',a:21,b:21,puan:80,not:''});save();save();render()});A.deepEqual((await Z()).slice(1),[0,'2027-01-02 18:00:00']);A.equal(await cl(),'yedekK orta');A(/5 gün önce/.test(await p.textContent('.yedekK')));A(/1 ders kaydı/.test(await p.textContent('.yedekK')));
await p.click('[data-act=yedekSonra]');A.equal(await K(),0);A.equal(await K(),0);await p.evaluate(()=>{page='ogr';render();yedekAc()});A.equal(await K(),1);await gun(2);A.equal(await cl(),'yedekK kotu');
await p.evaluate(()=>{yedekAlindi();db.ezber.push({id:10,s:1,tarih:today(),tur:'Tekrar',a:21,b:21,puan:80,not:''});save();render()});await gun(2);A.equal(await K(),0);await gun(1);A.equal(await K(),1);
await p.evaluate(()=>{page='ayar';render()});A.equal(await p.locator('[data-act=yedekGonder]').count(),1);A(await p.getByText('Son yedek: 3 gün önce').count());
await p.evaluate(()=>{me=db.users.find(u=>u.rol==='hoca');page='ozet';render()});A.equal(await K(),0);
// bilgisayar: yalnızca indir
const q=await ac({viewport:{width:1280,height:800}});A.equal(await q.locator('[data-act=yedekGonder]').count(),0);const[dl]=await Promise.all([q.waitForEvent('download'),q.click('[data-act=backup]')]);A.equal(dl.suggestedFilename(),'hafizlik-yedek-2026-12-30.json');A.equal(await q.locator('.yedekK').count(),0);
A.deepEqual(errs,[]);await b.close();console.log('ALL PASS')})().catch(e=>{console.log('FAIL',e);process.exit(1)})
