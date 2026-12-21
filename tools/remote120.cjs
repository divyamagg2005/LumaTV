const {chromium,client,wait,command}=require('./remote-bench.cjs');
const mode=process.argv[2];
(async()=>{
 const b=await chromium.launch({channel:'chrome'});
 try{
 const p=await client(b);
 const shot=async name=>{
 await wait(450);
 const sizes=await p.evaluate(()=>[innerWidth,document.documentElement.scrollWidth,...[...document.querySelectorAll('#remote button')].filter(x=>x.offsetWidth&&(x.offsetWidth<44||x.offsetHeight<44)).map(x=>x.outerHTML.slice(0,40))]);
 console.log(name,sizes);
 await p.screenshot({path:'docs/screens/remote120-'+name+'.png',fullPage:true})
 };
 if(mode==='screens'){
 await shot('mobile');await p.tap('#keypad');await shot('keypad');
 for(const [width,height] of [[844,390],[320,568],[768,1024],[1280,800]]){
 await p.setViewportSize({width,height});
 if(width===1280){await p.reload();await p.waitForSelector('body.online');await p.waitForSelector('#quick img[src]');await wait(2500);await p.tap('#keypad')}
 await shot('keypad'+width)
 }
 await p.tap('#keypad');await shot('desktop');return
 }
 if(mode==='menudigit'){
 await p.tap('#tvMenu');await p.tap('#keypad');await p.tap('[data-digit="1"]');
 await p.waitForFunction(()=>!flight&&!sequence.length,null,{timeout:16000});
 console.log(await p.evaluate(()=>events.map(({type,status,total})=>({type,status,total}))));return
 }
 if(mode==='menu')return await command(p,'television.menu',{},'#tvMenu');
 if(mode==='keyboard'){
 await p.tap('[data-mode=keys]');await p.fill('#text','Luma120');
 return await command(p,'input.text',{},'#send')
 }
 if(mode==='hold'){
 const volume=()=>p.evaluate(async()=> (await (await api('/status')).json()).volume);
 const v=await volume();
 const down=p.locator('.rocker [data-audio=down]'),box=await down.boundingBox();
 await p.mouse.move(box.x+box.width/2,box.y+box.height/2);
 await p.mouse.down();await wait(840);
 await p.evaluate(()=>tab('touch'));await wait(350);const end=await volume();await wait(850);
 const rest=await volume();await p.mouse.up();console.log({v,end,rest});
 await p.tap('[data-mode=remote]');
 for(let i=rest;i<v&&i<rest+6;i++){await command(p,'audio.volume',{},'.rocker [data-audio=up]');await wait(300)}
 console.log('restored',await volume());return
 }
 if(mode==='mute'){
 await command(p,'audio.volume',{},'[data-audio=mute]');await wait(900);await command(p,'audio.volume',{},'[data-audio=mute]');return
 }
 if(mode==='home')return await command(p,'input.key',{key:'HOME'});
 if(mode==='test'){
 const r=await p.evaluate(async()=>{
 for(const digits of ['',42,'1;2','3 4','1'.repeat(17),'２']){
 send('input.digits',{digits});await new Promise(r=>setTimeout(r,220))
 }
 return events.filter(e=>e.type==='input.digits').map(e=>e.status)
 });
 console.log(r);if(r.length!==6||r.some(s=>!['unsupported','invalid'].includes(s)))throw Error('validation');return
 }
 if(!['digits','single','individual'].includes(mode))throw Error('unknown test');
 await p.tap('#keypad');const seq=mode==='single'?'1':mode==='individual'?'0123456789':'01234567899887766000';
 for(const n of seq){
 await p.tap('[data-digit="'+n+'"]');
 if(mode==='individual')await p.waitForFunction(()=>!flight&&!sequence.length,null,{timeout:9000})
 }
 await p.waitForFunction(()=>!flight&&!sequence.length,null,{timeout:16000});
 const e=await p.evaluate(()=>events.filter(e=>e.type==='input.digits').map(({status,ack,total,parse,adapter})=>({status,ack,total,parse,adapter})));
 console.log(JSON.stringify(e));if(!e.length||e.some(x=>x.status!=='ok'))throw Error('digit failed')
 }finally{await b.close()}
})().catch(e=>{console.error(e.message);process.exitCode=1})