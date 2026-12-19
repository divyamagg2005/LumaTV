// Run from the repo root. TVURL must point at the TV debug service.
const {chromium}=require('../.build/remote-tests/node_modules/playwright-core');
const fs=require('fs'),url=process.env.TVURL,mode=process.argv[2]||'ui';
const wait=n=>new Promise(ok=>setTimeout(ok,n));
async function client(browser){
 const p=await browser.newPage({viewport:{width:390,height:844},isMobile:true,hasTouch:true});
 p.on('pageerror',e=>console.error(e.message));
 await p.addInitScript(()=>{
 localStorage.setItem('session','obsolete');
 window.events=[];window.tx=new Map();
 for(const name of ['pointerdown','click','keydown','pointerup'])document.addEventListener(name,()=>window.startTime=performance.now(),true);
 const send=WebSocket.prototype.send;
 WebSocket.prototype.send=function(raw){
 const m=JSON.parse(raw),now=performance.now();
 if(!this.hooked){
 this.hooked=true;
 this.addEventListener('message',e=>{
 const r=JSON.parse(e.data),tx=window.tx.get(r.id);
 if(!tx)return;
 const dt=performance.now()-tx.start;
 if(r.status==='accepted')tx.ack=dt;
 else{events.push({...tx,...r,total:dt});window.tx.delete(r.id)}
 })
 }
 window.tx.set(m.id,{type:m.type,start:now,frontend:now-window.startTime});send.call(this,raw)
 };
 });
 await p.goto(url);await p.waitForSelector('body.online',{timeout:15000});
 if(await p.evaluate(()=>!!localStorage.getItem('session')))throw Error('stale credential');
 return p
}
async function command(p,type,payload,selector){
 const n=await p.evaluate(()=>events.length);
 if(selector)await p.locator(selector).first().tap();
 else await p.evaluate(([type,payload])=>{window.startTime=performance.now();send(type,payload)},[type,payload]);
 await p.waitForFunction(([n,type])=>events.slice(n).some(e=>e.type===type),[n,type],{timeout:14000});
 const item=await p.evaluate(([n,type])=>events.slice(n).find(e=>e.type===type),[n,type]);
 delete item.device;delete item.start;delete item.id;console.log(JSON.stringify(item));
 if(item.status!=='ok')throw Error(item.status);
 return item
}
async function run(){
 const browser=await chromium.launch({channel:'chrome'});
 try{
 const a=await client(browser);
 if(mode==='ui'){
 const b=await client(browser);
 await a.screenshot({path:'docs/screens/remote111-mobile.png'});
 await command(a,'audio.volume',{},'[data-audio=down]');
 await command(b,'audio.volume',{},'[data-audio=up]');
 await b.close();await a.reload();await a.waitForSelector('body.online');
 await a.evaluate(()=>socket.close());await a.waitForFunction(()=>!online);await a.waitForSelector('body.online');
 await a.context().setOffline(true);await a.evaluate(()=>window.dispatchEvent(new Event('offline')));
 await wait(1200);await a.context().setOffline(false);await a.waitForSelector('body.online');
 await a.click('[data-mode=apps]');await a.waitForSelector('#results img[src]');
 await a.close();const c=await client(browser);await c.close();console.log('reopen and reconnect passed')
 }else if(mode==='restart'){
 console.log('waiting for restart');await a.waitForFunction(()=>!online,null,{timeout:45000});
 await a.waitForSelector('body.online',{timeout:45000});console.log('reconnected')
 }else if(mode==='external'){
 await command(a,'television.source',{target:'settings'});await wait(2400);
 for(const key of ['RIGHT','LEFT','RIGHT','LEFT','BACK'])await command(a,'input.key',{key});
 }else if(mode==='gesture'){
 await a.click('[data-mode=touch]');
 const area=await a.locator('#surface').boundingBox();
 const x=area.x+area.width*.5,y=area.y+area.height*.5;
 async function drag(dx,dy){
 await a.mouse.move(x,y);await a.mouse.down();await a.mouse.move(x+dx,y+dy,{steps:10});await a.mouse.up();await wait(600)
 }
 await drag(92,0);await drag(-92,0);
 await command(a,'input.click',{x:1067,y:458});await wait(2000);
 await a.check('#absolute');await drag(0,-110);await drag(0,110);
 console.log(await a.evaluate(()=>events.filter(e=>e.type==='input.pointer'||e.type==='input.key')));
 await command(a,'input.key',{key:'BACK'});await wait(1200);
 await a.click('[data-mode=remote]');
 for(const k of ['RIGHT','LEFT']){
 const rect=await a.locator('.pad [data-key='+k+']').boundingBox();
 await a.mouse.move(rect.x+rect.width/2,rect.y+rect.height/2);await a.mouse.down();await wait(850);await a.mouse.up();await wait(600);
 }
 console.log(await a.evaluate(()=>events.filter(e=>e.type==='input.key').map(e=>[e.status,e.moved,e.queue])));
 }else if(mode==='local'){
 for(let i=0;i<5;i++)for(const key of ['RIGHT','LEFT'])await command(a,'input.key',{},'[data-key='+key+']');
 }else if(mode==='tap'){
 for(let i=0;i<4;i++)await command(a,'input.click',{x:45,y:330});
 }else if(mode==='picker')await command(a,'television.source',{target:'picker'});
 else if(mode==='list')await command(a,'input.click',{x:1067,y:458});
 else if(mode==='back')await command(a,'input.key',{key:'BACK'});
 else throw Error('unknown mode')
 }finally{await browser.close()}
}
if(require.main===module)run().catch(e=>{console.error(e.message);process.exitCode=1});
module.exports={client,command,wait,chromium};