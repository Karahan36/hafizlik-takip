const {chromium,devices}=require('playwright'),A=require('assert'),fs=require('fs');const S='/tmp/claude-0/s/544554899789/scratchpad/';(async()=>{const b=await chromium.launch(),errs=[];
const tel=async()=>{const c=await b.newContext({...devices['iPhone 13'],timezoneId:'Europe/Istanbul',serviceWorkers:'block',acceptDownloads:true}),p=await c.newPage();p.on('pageerror',e=>errs.push(e.message));p.on('dialog',d=>d.accept());await p.addInitScript(()=>{window.dosya=[];window.Telefon={kaydet:(v,a)=>dosya.push([a,v]),paylasDosya:(v,a)=>dosya.push([a,v])}});await p.goto('file://'+S+'apk/assets/index.html');await p.fill('[name=eposta]','yonetici@ornek.tr');await p.fill('[name=sifre]','12345678');await p.click('#login button');await p.waitForSelector('nav');
p.D=()=>p.evaluate(()=>JSON.parse(localStorage.getItem('hafizlik-v2')));p.nav=g=>p.click(`nav [data-page=${g}]`);p.w=()=>p.waitForTimeout(120);
p.ekle=async ad=>{await p.nav('ogr');await p.fill('#ogrF [name=ad]',ad);await p.click('#ogrF button');await p.w()};
p.ders=async(id,v,n=1)=>{await p.nav('ders');await p.selectOption('#sel',''+id);for(;n--;){await p.fill('#plan [name=puan]','90');await p.click(`#plan [value=${v}]`);await p.w()}};
p.gon=async kim=>{await p.nav('aktarim');await p.fill('#gonF [name=kim]',kim);await p.click('#gonF button');await p.waitForTimeout(200);const x=await p.evaluate(()=>dosya.pop());return Buffer.from(x[1],'base64')};
p.sec=async f=>{await p.nav('aktarim');await p.setInputFiles('#paket',{name:'a.json',mimeType:'application/json',buffer:f});await p.w()};
p.al=async f=>{await p.sec(f);if(await p.locator('#birF').count()){await p.click('#birF .p');await p.w();return true}return false};return p};
const say=d=>[d.students.length,d.ezber.length,d.devam.length];const og=(d,ad)=>d.students.find(s=>s.ad===ad);
const y=await tel(),h=await tel(),z=await tel();
// both phones use the same local ids for different students
await y.ekle('Ali ADMIN');await h.ekle('Veli HOCA');await h.ders(2,'gecti',3);await h.ders(1,'gecti');
let f=await h.gon('Hoca Bir');A(!f.toString().includes('sifre'));let d0=await y.D();await y.sec(f);A.deepEqual(await y.D(),d0);await y.screenshot({path:S+'m1.png',fullPage:true});await y.click('#birF .p');await y.w();
let d=await y.D();A.equal(og(d,'Veli HOCA').cuz,4);A.equal(d.ezber.filter(e=>e.s===og(d,'Veli HOCA').id).length,3);A.equal(d.ezber.filter(e=>e.s===og(d,'Ali ADMIN').id).length,0);A.equal(d.students.length,3);console.log('ok merge without id clashes');
const n1=say(d);A.equal(await y.al(f),false);A.deepEqual(say(await y.D()),n1);console.log('ok same file twice');
// edit, delete, undo on teacher phone propagate; admin rename survives
await y.nav('ogr');await y.selectOption('#sel',''+og(d,'Veli HOCA').id);await y.fill('#ata [name=ad]','Veli YENİAD');await y.click('#ata button');await y.w();
await h.nav('ders');await h.selectOption('#sel','2');await h.click('[data-act=geri]');await h.w();await h.ders(2,'kaldi');
await h.nav('yoklama');await h.selectOption('#sel','2');await h.selectOption('#yok [name=durum]','Gelmedi');await h.click('#yok button');await h.w();
A(await y.al(await h.gon('Hoca Bir')));d=await y.D();let v=og(d,'Veli YENİAD');A(v);A.equal(v.cuz,3);A(v.tekrar);A.equal(d.ezber.filter(e=>e.s===v.id).length,3);A.equal(d.devam.length,1);console.log('ok edits, undo, rename');
// undo of lesson still works after merge
await y.nav('ders');await y.selectOption('#sel',''+v.id);await y.click('[data-act=geri]');await y.w();d=await y.D();v=og(d,'Veli YENİAD');A(!v.tekrar);A.equal(d.ezber.filter(e=>e.s===v.id).length,2);console.log('ok lesson undo after merge');
// back to teacher: roundtrip converges
A(await h.al(await y.gon('Merkez')));let e=await h.D();A(og(e,'Veli YENİAD'));A(og(e,'Ali ADMIN'));A.equal(e.ezber.filter(x=>x.s===og(e,'Veli YENİAD').id).length,2);await y.al(await h.gon('Hoca'));A.deepEqual(say(await y.D()),say(await h.D()));console.log('ok roundtrip',say(await h.D()));
// merge undo
const once=await y.D();await z.ekle('Üçüncü ÖĞRENCİ');A(await y.al(await z.gon('Z')));A(og(await y.D(),'Üçüncü ÖĞRENCİ'));await y.click('[data-act=birGeri]');await y.w();A.deepEqual(say(await y.D()),say(once));A(!og(await y.D(),'Üçüncü ÖĞRENCİ'));A(await y.al(await z.gon('Z')));A(og(await y.D(),'Üçüncü ÖĞRENCİ'));console.log('ok merge undo and redo');
// deleted student is not resurrected
await y.nav('ogr');await y.click(`[data-del=students][data-id="${og(await y.D(),'Üçüncü ÖĞRENCİ').id}"]`);await y.w();await y.al(await z.gon('Z'));A(!og(await y.D(),'Üçüncü ÖĞRENCİ'));console.log('ok deleted stays deleted');
// full old-version backup (no uids) merges, twice = no duplicates; hostile file is filtered
const eski=await z.D();delete eski.silinen;['ezber','devam','sinav'].forEach(k=>eski[k].forEach(x=>{delete x.u;delete x.g}));eski.students=[{id:1,ad:'Eski KAYIT',hoca:2,ilce:'',kurs:'',kod:'ESKI99',donus:2,cuz:5}];const B=Buffer.from(JSON.stringify(eski));A(await y.al(B));const n2=say(await y.D());A.equal(await y.al(B),false);A.deepEqual(say(await y.D()),n2);console.log('ok old backup');
const kotu={tur:'hafizlik-paket',surum:1,tarih:'<b>',gonderen:'<img src=x onerror=alert(1)>',students:[{ad:'<img src=x>',kod:'KOTU11',donus:3,cuz:2,gd:9e15,tekrar:{a:'<img src=x>',b:3},gecmis:[{ids:['yok']}]}],ezber:[{kod:'KOTU11',u:'q1',tarih:'2026-01-01',tur:'<img src=x>',a:1,b:'9999',puan:5},{kod:'KOTU11',u:'q2',tarih:'2026-01-01',tur:'<img src=x>',a:1,b:2,puan:'50',not:'<img src=x>'}],devam:[{kod:'KOTU11',u:'q3',tarih:'2026-01-01',durum:'<img src=x>'}],sinav:[],silinen:[{k:'users',u:'1',g:1},{k:'students',u:og(await y.D(),'Ali ADMIN').kod,g:9e15}]};
A(await y.al(Buffer.from(JSON.stringify(kotu))));d=await y.D();const kt=og(d,'<img src=x>');A(kt&&!kt.tekrar&&!kt.gecmis&&kt.gd<=Date.now());A.equal(d.ezber.filter(x=>x.s===kt.id).length,1);A(og(d,'Ali ADMIN'));await y.nav('ozet');await y.selectOption('#bak',''+kt.id);A.equal(await y.locator('main img').count(),0);await y.sec(Buffer.from('{"a":1}'));A.equal(await y.locator('#birF').count(),0);console.log('ok hostile/invalid files');
// report
await y.evaluate(()=>{const k=db.kurslar;db.students.forEach((s,i)=>{s.ilce=k[i*30].ilce;s.kurs=k[i*30].ad});for(let i=0;i<60;i++)db.students.push({id:100+i,ad:'Ö '+i,hoca:0,ilce:k[i*4].ilce,kurs:k[i*4].ad,kod:'R'+i,donus:1+i%20,cuz:1+i%30});for(let i=1;i<4;i++)db.devam.push({id:500+i,s:100,tarih:new Date(Date.now()-864e5*i).toISOString().slice(0,10),durum:'Gelmedi',not:''});save()});
await y.nav('rapor');A((await y.locator('.kart tr').count())>50);await y.screenshot({path:S+'m2.png'});A(await y.evaluate(()=>document.documentElement.scrollWidth<=innerWidth));await y.click('[data-act=rapPdf]');await y.click('[data-act=rapCsv]');await y.waitForTimeout(400);const ds=await y.evaluate(()=>dosya);fs.writeFileSync(S+'rapor.pdf',Buffer.from(ds.find(x=>x[0].endsWith('.pdf'))[1],'base64'));const cs=Buffer.from(ds.find(x=>x[0].endsWith('.csv'))[1],'base64').toString();A(cs.includes('Toplam;;'));await y.nav('ozet');A(await y.getByText('Son 30 günde 3 gün gelmedi').count());console.log('ok report');
A.deepEqual(errs,[]);await b.close();console.log('ALL PASS')})().catch(e=>{console.log('FAIL',e);process.exit(1)})
