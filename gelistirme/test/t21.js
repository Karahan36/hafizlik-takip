// Günün dersleri, tahmini bitiş ve haftalık özet (2.1)
const {chromium,devices}=require('playwright'),A=require('assert');(async()=>{const b=await chromium.launch(),c=await b.newContext({...devices['iPhone 13'],timezoneId:'Europe/Istanbul',locale:'tr-TR',serviceWorkers:'block'}),p=await c.newPage(),errs=[];p.setDefaultTimeout(6000);p.on('pageerror',e=>errs.push(e.message));p.on('dialog',d=>d.accept());
await p.clock.install({time:new Date('2026-12-30T10:00:00+03:00')});await p.addInitScript(()=>{window.G=[];window.Telefon={paylas:t=>G.push(t)}});
await p.goto('http://localhost:8123/hafizlik/');await p.waitForSelector('#login');await p.fill('[name=eposta]','yonetici@ornek.tr');await p.fill('[name=sifre]','12345678');await p.click('#login button');await p.waitForSelector('nav',{state:'attached'});
await p.evaluate(()=>{const K=db.kurslar;db.ezber=[];db.devam=[];db.sinav=[];let e=0;const st=(id,ad,k,x)=>db.students.push({id,ad,hoca:2,ilce:k.ilce,kurs:k.ad,kod:'Q'+id,...x});db.students=[];
st(1,'Çağla <b>K</b>',K[0],{});st(2,'Ali',K[0],{donus:3,cuz:1});st(3,'Zeynep',K[1],{donus:2,cuz:5});st(4,'Biten',K[0],{donus:21,cuz:1});st(5,'Durgun',K[0],{donus:2,cuz:1});
for(let i=0;i<30;i++)db.ezber.push({id:++e,s:2,tarih:gunEkle(today(),-30+i),tur:'Yeni ezber',a:(i%29)*20+19,b:(i%29)*20+19+(i>28),puan:80,not:''});
for(let i=0;i<9;i++)db.ezber.push({id:++e,s:5,tarih:gunEkle(today(),-90+i),tur:'Yeni ezber',a:i*20+21,b:i*20+21,puan:80,not:''});
db.ezber.push({id:++e,s:3,tarih:'2026-12-28',tur:'Yeni ezber',a:100,b:100,puan:90,not:'2. dönüş, 4. cüz. güzel'},{id:++e,s:3,tarih:'2026-12-28',tur:'Haslama',a:101,b:101,puan:90,not:'2. dönüş, 4. cüz. güzel'},{id:++e,s:3,tarih:'2026-12-24',tur:'Tekrar',a:21,b:22,puan:70,not:''},{id:++e,s:3,tarih:'2026-12-23',tur:'Tekrar',a:1,b:2,puan:10,not:''});
db.devam.push({id:1,s:3,tarih:'2026-12-28',durum:'Geldi',not:''},{id:2,s:3,tarih:'2026-12-29',durum:'Gelmedi',not:''});db.sinav.push({id:1,s:3,tur:'Ön Değerlendirme',tarih:'2027-01-05',yer:''});save();render()});
// tahmin: 30 ders / 31 gün, kalan 540 ders => 558 gün
const t=await p.evaluate(()=>[1,2,3,4,5].map(i=>tahmin(db.students.find(s=>s.id===i))));A.equal(t[1].g,558);A.equal(t[1].tarih,'2028-07-10');A(t[0].yok.startsWith('en az'));A(t[2].yok);A.equal(t[3],null);A(t[4].yok.startsWith('son 60'));
await p.evaluate(()=>{bak=2;render()});A(await p.getByText('yaklaşık Temmuz 2028').count());console.log('ok tahmin');
// günün dersleri: ada göre sıra
await p.click('#menu');await p.waitForTimeout(400);await p.click('nav [data-page=gunders]');const kim=()=>p.locator('#gSimdi h3').textContent(),der=async(pu,s='gecti')=>{await p.fill('#plan [name=puan]',''+pu);await p.click(`#plan [value=${s}]`);await p.waitForTimeout(60)};
A.equal(await kim(),'Ali');await p.clock.runFor(4000);await p.screenshot({path:'gun1.png',fullPage:true});await p.click('[data-act=gAtla]');A.equal(await kim(),'Çağla <b>K</b>');await der(85);A.equal(await kim(),'Durgun');A.equal(await p.locator('#msg').textContent(),'Kaydedildi. Sıradaki: Durgun');
A.deepEqual(await p.evaluate(()=>db.students.find(s=>s.id===1).cuz),2);await p.click('[data-act=gGeri]');A.equal(await kim(),'Çağla <b>K</b>');A.equal(await p.evaluate(()=>db.ezber.filter(e=>e.s===1).length),0);await der(85);
await p.click('[data-act=gYok]');A.equal(await kim(),'Zeynep');A.equal(await p.evaluate(()=>db.devam.find(x=>x.s===5).durum),'Gelmedi');await p.click('[data-ggeldi]');A.equal(await kim(),'Durgun');A.equal(await p.evaluate(()=>db.devam.filter(x=>x.s===5).length),1);
await p.click('[data-gsec="2"]');A.equal(await kim(),'Ali');await der(60,'kaldi');A.equal(await p.evaluate(()=>db.students.find(s=>s.id===2).cuz),1);await der(90);await der(95);A(await p.getByText('Liste tamam').count());A(await p.getByText('Bugün girilecek ders kalmadı').count());A(!(await p.locator('#app').textContent()).includes('Biten'));
await p.selectOption('#gK','1');A(await p.getByText('Liste tamam').count());console.log('ok günün dersleri');
// haftalık özet
await p.click('#menu');await p.waitForTimeout(400);await p.click('nav [data-page=rapor]');await p.click('[data-hafta="3"]');A(/Yeniden/.test(await p.locator('[data-hafta="3"]').textContent()));const m=(await p.evaluate(()=>G))[0];console.log(m);
A(m.includes('(24.12 – 30.12.2026)'));A(m.includes('Yeni ezber s. 100, Haslama s. 101, puan 90 (2. dönüş, 4. cüz. güzel)'));A(!m.includes('puan 10'));A(/Geldi 2 gün, Gelmedi 1 gün \(\S+ 29\.12\)/.test(m));A(m.includes('Yaklaşan sınav: 05.01.2027'));A(!/undefined|NaN/.test(m));A((await p.evaluate(()=>haftaMetni(db.students.find(s=>s.id===4)))).includes('Bu hafta ders kaydı yok.'));
await p.screenshot({path:'gun2.png',fullPage:true});A(await p.evaluate(()=>document.documentElement.scrollWidth<=innerWidth));
// öğrenci ve veli hesabı bu sayfayı açamaz
await p.evaluate(()=>{me=db.users.find(u=>u.rol==='veli');page='gunders';render()});A.equal(await p.locator('#plan').count(),0);A.equal(await p.locator('nav [data-page=gunders]').count(),0);A.deepEqual(errs,[]);await b.close();console.log('ALL PASS')})().catch(e=>{console.log('FAIL',e);process.exit(1)})
