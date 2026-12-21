// 1.2.0 debug. Start on the LumaTV debug dock, with server on port 8081.
const {client,command,wait,chromium}=require('./remote-bench.cjs');
const fs=require('fs'),{execFileSync}=require('child_process');
const url=new URL(process.env.TVURL);
if(!/^192\.168\.\d+\.\d+$/.test(url.hostname)||url.port!=='8081')throw Error('debug TV URL required');
const serial=url.hostname+':5555',pkg='com.lumatv.launcher.debug';
const adb=(...a)=>execFileSync('C:/Android/platform-tools/adb.exe',a,{encoding:'utf8',timeout:15000}).trim();
const shell=(...a)=>adb('-s',serial,'shell',...a);
const start=Date.now(),log='build/soak-'+start+'.ndjson';
function report(o){fs.appendFileSync(log,JSON.stringify({ms:Date.now()-start,...o})+'\n')}
const focus=()=>shell('dumpsys','window','windows').split('\n').find(l=>l.includes('mCurrentFocus'))?.trim();
function sample(i){
 const pid=shell('ps').split('\n').find(l=>l.trim().endsWith(pkg))?.trim().split(/\s+/)[1];
 if(!pid||!/^\d+$/.test(pid))throw Error('PID');
 const stat=shell('cat','/proc/'+pid+'/stat').split(/\s+/);
 const mem=shell('dumpsys','meminfo',pkg).split('\n').find(l=>/TOTAL\s+\d/.test(l)).trim().split(/\s+/);
 const cpu=shell('dumpsys','cpuinfo').split('\n').find(l=>l.includes('/'+pkg+':'))?.trim();
 const sockets=shell('cat','/proc/net/tcp6').split('\n').filter(l=>l.includes(':1F91 ')&&/ 0[1A] /.test(l)).length;
 const data={i,focus:focus(),pid,pss:+mem[1],ticks:+stat[13]+ +stat[14],threads:+stat[19],sockets,cpu};
 report(data);console.error(JSON.stringify(data));
 if(!data.focus?.includes(pkg+'/org.cosinus.launchertv.Launcher'))throw Error('Unexpected foreground');
}
(async()=>{
 if(shell('getprop','ro.product.model')!=='CVTE_MSD338_1G')throw Error('Wrong target');
 console.error(log);
 const b=await chromium.launch({channel:'chrome'});
 try{
 for(let i=0;i<30;i++){
 if(i%5===0)sample(i);
 const p=await client(b);
 const run=async(type,payload,selector)=>report({i,...await command(p,type,payload,selector)});
 for(let k=0;k<3;k++)for(const key of ['RIGHT','LEFT']){
 await run('input.key',{},'[data-key='+key+']');await wait(130)
 }
 await wait(900);
 await p.tap('#keypad');
 if(i%5===1){
  await run('audio.volume',{},'.rocker [data-audio=down]');
  await wait(500);await run('audio.volume',{},'.rocker [data-audio=up]');
 }
 await p.tap('#keypad');
 await run('input.click',{x:1067,y:458});await wait(1900);
 if(!focus()?.includes('ApplicationList'))throw Error('library');
 await run('input.key',{key:'BACK'});await wait(1600);
 if(i%5===0){
 await run('application.launch',{id:'com.cvte.tv.androidsetting'});await wait(2200);
 const f=focus();if(!f?.includes('com.cvte.tv.androidsetting'))throw Error('launch');
 adb('disconnect',serial);
 try{
 await wait(1600);
 for(const key of ['RIGHT','LEFT','BACK'])await run('input.key',{key});
 }finally{await wait(1500);adb('connect',serial);await wait(2200)}
 }
 if(i%5===2){
  // Only send numbers to the tested browser address field. Never submit the URL.
  shell('am','start','-W','-a','android.intent.action.VIEW','-d','http://'+url.hostname+':8080/health','-n','com.android.browser/.BrowserActivity');
  await wait(2200);
  if(!focus()?.includes('com.android.browser/'))throw Error('browser');
  shell('input','tap','529','75');await wait(1000);
  const field=()=>shell('uiautomator','dump','/dev/tty').match(/<node [^>]*resource-id="com.android.browser:id\/url"[^>]*>/)?.[0]||'';
  if(!field().includes('focused="true"'))throw Error('URL not focused');
  adb('disconnect',serial);
  try{
   await wait(1700);await p.tap('#keypad');
   for(const digit of '112200')await p.tap('[data-digit="'+digit+'"]');
   await p.waitForFunction(()=>!flight&&!sequence.length,null,{timeout:20000});
   const ev=await p.evaluate(()=>events.filter(e=>e.type==='input.digits'));
   if(!ev.length||ev.some(e=>e.status!=='ok'))throw Error('digits');
   for(const {type,ack,total,adapter,queue,status} of ev)report({i,type,ack,total,adapter,queue,status});
  }finally{await wait(1200);adb('connect',serial);await wait(2100)}
  if(!field().includes('112200"'))throw Error('digit order');
  report({i,ordered:true});
  shell('input','keyevent','4');await wait(1100);
  shell('am','start','-W','-n',pkg+'/org.cosinus.launchertv.Launcher');await wait(1600)
 }
 if(!focus()?.includes(pkg+'/org.cosinus.launchertv.Launcher'))throw Error('return');
 while(Date.now()-start<(i+1)*60000){
 await wait(Math.min(12000,Math.max(1,(i+1)*60000-Date.now()+start)));
 if(!await p.evaluate(()=>online&&Date.now()-lastReply<20000))throw Error('heartbeat')
 }
 await p.close();report({cycle:i+1});
 }
 sample(30);report({complete:true})
 }finally{await b.close()}
})().catch(e=>{report({error:e.message});console.error(e.message);process.exitCode=1});