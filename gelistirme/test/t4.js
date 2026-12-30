const {chromium}=require('playwright'),A=require('assert');(async()=>{
const b=await chromium.launch(),p=await(await b.newContext({viewport:{width:1200,height:900}})).newPage();let errs=[],dlg='';
p.on('pageerror',e=>errs.push(e.message));p.on('dialog',d=>{dlg=d.message();d.accept()});
const w=()=>p.waitForTimeout(120),D=()=>p.evaluate(()=>JSON.parse(localStorage.getItem('hafizlik-v2'))),nav=async x=>{await p.click(`nav [data-page=${x}]`)};
const login=async(e,s)=>{await p.fill('[name=eposta]',e);await p.fill('[name=sifre]',s);await p.click('#login button');await w()};
const pass=async v=>{await p.fill('#plan [name=puan]','90');await p.click(`#plan [value=${v}]`);await w()},ok=m=>console.log('ok',m);
await p.goto('file:///home/user/telefon/index.html');await p.waitForSelector('#login');A.equal(await p.getByText('Deneme: yonetici').count(),0);
await login('yonetici@ornek.tr','12345678');A(await p.getByText('Şifre uyarısı').count());
await nav('ders');await p.selectOption('#sel','1');const s0=(await D());
await p.fill('#plan [name=puan]','20');await p.press('#plan [name=puan]','Enter');await w();A.deepEqual(await D(),s0);ok('Enter');
await pass('gecti');await pass('gecti');A.equal((await D()).students[0].cuz,3);
await p.click('[data-act=geri]');await w();let d=await D();A.equal(d.students[0].cuz,2);A.equal(d.ezber.length,2);ok('undo');
await pass('kaldi');A((await D()).students[0].tekrar);await p.click('[data-act=geri]');await w();d=await D();A(!d.students[0].tekrar&&d.students[0].cuz===2);ok('undo repeat');
await pass('gecti');await p.evaluate(i=>{sel=bak=i;oSek='ders';page='ogr';duz=null;render()},1);
await p.click('[data-del=ezber][data-id="2"]');await w();A.equal((await D()).ezber.length,3);ok('older blocked');
for(const i of [3,2,1]){await p.click(`[data-del=ezber][data-id="${i}"]`);await w()}
d=await D();A.equal(d.ezber.length,0);A.equal(d.students[0].donus,undefined);await p.click('[data-sek=harita]');A.equal(await p.locator('.pages i.f').count(),0);ok('delete clears map');
// 3-part lesson at end of a round
await nav('ders');await p.selectOption('#sel','1');await p.click('summary');await p.fill('#konumF [name=donus]','3');await p.fill('#konumF [name=cuz]','29');await p.click('#konumF button');await w();
await pass('gecti');await pass('gecti');d=await D();A.equal(d.ezber.length,4);A.equal(d.students[0].donus,4);await p.click('[data-act=geri]');await w();await p.click('[data-act=geri]');await w();d=await D();A.equal(d.ezber.length,0);A.deepEqual([d.students[0].donus,d.students[0].cuz],[3,29]);ok('multi-part undo');
await p.reload();await p.waitForSelector('nav');A(await p.locator('nav .on[data-page=ders]').count());ok('reload keeps session');
const reg=async(ad,e)=>{await p.click('[data-act=out]');await p.click('[data-reg="1"]');await p.fill('[name=ad]',ad);await p.fill('[name=eposta]',e);await p.fill('[name=sifre]','abcdefgh');await p.click('#kayit button');await w();await login('yonetici@ornek.tr','12345678');await nav('onay')};
await reg('örnek  öğrenci','m@x.tr');await p.click('[data-ok]');await w();A.equal((await D()).users.at(-1).durum,'bekliyor');
await p.selectOption('[data-bag]','1');await p.click('[data-ok]');await w();d=await D();A.equal(d.students.length,1);A.deepEqual(d.users.at(-1).cocuk,[1]);ok('link existing');
await reg('Yeni Kişi','y@x.tr');await p.screenshot({path:'/tmp/claude-0/s/544554899789/scratchpad/onay.png'});await p.click('[data-ok]');await w();A.equal((await D()).students.length,2);ok('new student');
await nav('ayar');await p.fill('#sifreF [name=sifre]','12345678');await p.click('#sifreF button');await w();A(await p.getByText('Deneme şifresi kullanılamaz').count());
await p.fill('#sifreF [name=sifre]','yeniSifre99');await p.click('#sifreF button');await w();
await p.evaluate(async()=>yedekAnahtarYaz(await yedekTuret('denemesifre',new Uint8Array(16),1000)));const [dl]=await Promise.all([p.waitForEvent('download'),p.click('[data-act=backup]')]);await dl.saveAs('/tmp/claude-0/s/544554899789/scratchpad/y.json');
await p.click('[data-act=clear]');await w();console.log(dlg);A.equal((await D()).students.length,0);
await p.setInputFiles('#load','/tmp/claude-0/s/544554899789/scratchpad/y.json');await p.fill('#yukF [name=sifre]','denemesifre');await p.click('#yukF .p');await p.waitForSelector('#login');A.equal((await D()).students.length,2);ok('backup restore');
A.equal(await p.getByText('Deneme: yonetici').count(),0);await p.reload();await p.waitForSelector('#login');ok('hint gone, logged out stays out');
await login('m@x.tr','abcdefgh');A(await p.locator('nav').count());A.equal(await p.locator('[data-del]').count(),0);ok('student view');
A.deepEqual(errs,[]);await b.close();console.log('ALL PASS')})().catch(e=>{console.log('FAIL',e);process.exit(1)})
