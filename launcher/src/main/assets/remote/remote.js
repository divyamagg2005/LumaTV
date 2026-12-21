'use strict';
const $=s=>document.querySelector(s),all=s=>Array.from(document.querySelectorAll(s));
const paths={
 up:'M6 15l6-6 6 6',down:'M6 9l6 6 6-6',left:'M15 6l-6 6 6 6',right:'M9 6l6 6-6 6',
 remote:'M12 2a10 10 0 1 0 .01 0M12 9a3 3 0 1 0 .01 0M12 5v.4M12 19v-.4M5 12h.4M19 12h-.4',
 input:'M3 7V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-2M2 12h13m-4-4 4 4-4 4',
 home:'M3 10l9-8 9 8v10a1 1 0 0 1-1 1h-5v-7H9v7H4a1 1 0 0 1-1-1z',
 back:'M9 5l-6 6 6 6M3 11h11q7 0 7 8',
 menu:'M4 6h16M4 12h16M4 18h16',plus:'M5 12h14M12 5v14',minus:'M5 12h14',
 sound:'M3 9h4l5-5v16l-5-5H3zM16 8q4 4 0 8M19 5q6 7 0 14',
 mute:'M3 9h4l5-5v16l-5-5H3zM16 10l5 5m0-5-5 5',
 touch:'M6 3H4q-2 0-2 2v3m16-5h2q2 0 2 2v3M2 16v3q0 2 2 2h2m16-5v3q0 2-2 2h-2M7 15 15 7M9 7h6v6',
 keys:'M2 5h20v14H2zM6 9h.2m3.7 0h.2m3.7 0h.2m3.7 0h.2M6 12h.2m3.7 0h.2m3.7 0h.2m3.7 0h.2M9 15.5h6',
 apps:'M3 3h7v7H3zM14 3h7v7h-7zM3 14h7v7H3zM14 14h7v7h-7z',
 centre:'M3 7h9m6 0h3M3 17h3m6 0h9M15 4a3 3 0 1 0 .01 0M9 14a3 3 0 1 0 .01 0',
 delete:'M8 5h14v14H8l-6-7zM12 10l5 5m0-5-5 5',
 wifi:'M2 8q10-9 20 0M5 12q7-6 14 0M8 16q4-3 8 0M12 19h.1',
 gear:'M12 4a8 8 0 1 0 .01 0M12 9a3 3 0 1 0 .01 0M12 2v2M12 20v2M2 12h2M20 12h2',
 play:'M5 3v18l15-9z'
};
function tab(mode){
 stopHold();
 all('#workspace section').forEach(s=>s.hidden=s.id!==mode);
 all('nav button').forEach(b=>b.dataset.mode===mode?b.setAttribute('aria-current','page'):b.removeAttribute('aria-current'));
 if(mode==='apps')loadApps();
 if(mode==='centre')send('device.status',{});
 window.scrollTo(0,0)
}
for(const [mode,title] of Object.entries({remote:'Remote',touch:'Touchpad',keys:'Keyboard',apps:'Apps',centre:'Controls'})){
 const b=document.createElement('button');b.textContent=title;b.dataset.mode=b.dataset.icon=mode;
 b.onclick=()=>tab(mode);$('nav').append(b)
}
all('[data-icon]').forEach(b=>b.insertAdjacentHTML('afterbegin','<svg viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linejoin="round" stroke-linecap="round"><path d="'+paths[b.dataset.icon]+'"/></svg>'));
save('session',null);
let socket,online=false,retry,heartbeat,backoff=750,seq=0,noticeTimer,apps=[],loading=false;
const pending=new Map(),urls=new Map();
function read(k){try{return localStorage.getItem(k)}catch{return null}}
function save(k,v){try{if(v)localStorage.setItem(k,v);else localStorage.removeItem(k)}catch{}}
function note(t){const n=$('#notice');n.textContent=t;n.hidden=false;clearTimeout(noticeTimer);noticeTimer=setTimeout(()=>n.hidden=true,3200)}
function state(ok,title){online=ok;document.body.classList.toggle('online',ok);$('#connection').textContent=title}
function update(d){
 const caps=d.capabilities;
 toggle.disabled=!caps.includes('input.digits');
 tvMenu.hidden=!caps.includes('television.menu');
 $('#device').textContent=d.model+' · Android '+d.android;
 all('.level').forEach(x=>x.textContent=d.muted?'Muted':d.volume);
 all('[data-audio]').forEach(b=>{b.disabled=!caps.includes('audio.volume');if(b.dataset.audio==='mute')b.setAttribute('aria-pressed',String(d.muted))});
 all('[data-target]').forEach(b=>b.hidden=!caps.includes(b.dataset.target));
 all('[data-key]').forEach(b=>b.disabled=!caps.includes('input.key'));
 $('#send').disabled=!caps.includes('input.text');
 $('#hint').textContent=$('#send').disabled?'Text unavailable':'English letters, digits, spaces and . : / _ ? @ & = + # -';
 $('#coord').hidden=!caps.includes('input.click')||!caps.includes('input.pointer');
}
let lastReply=0;
function connect(){
 clearTimeout(retry);clearInterval(heartbeat);
 cancelSequence();pending.clear();stopHold();
 if(socket)socket.close();
 state(false,'Connecting');
 const ws=socket=new WebSocket((location.protocol==='https:'?'wss:':'ws:')+'//'+location.host+'/ws');
 const timer=setTimeout(()=>{if(socket===ws&&!online)connect()},8000);
 ws.onmessage=e=>{
  if(ws!==socket)return;
  const m=JSON.parse(e.data);lastReply=Date.now();
  if(m.id==='ready'&&m.status==='ok'){
   clearTimeout(timer);backoff=750;state(true,'Connected');
   heartbeat=setInterval(()=>{if(Date.now()-lastReply>18000)connect();else send('device.status',{})},8000);
   if(matchMedia('(min-width:900px)').matches || !$('#apps').hidden)loadApps()
  }
  if(m.device)update(m.device);
  if(m.status==='accepted')return;
  const cmd=pending.get(m.id);pending.delete(m.id);
  if(flight===m.id){
   flight=null;$('#sequence').textContent='';
   if(m.status==='ok')pump();else cancelSequence()
  }
  if(m.status!=='ok')note(m.status==='unavailable'?'TV input unavailable. Disconnect desktop ADB and retry.':'Command '+m.status);
  else if(cmd==='audio.volume')send('device.status',{});
 };
 ws.onclose=()=>{
  clearTimeout(timer);if(socket!==ws)return;
  clearInterval(heartbeat);cancelSequence();pending.clear();stopHold();state(false,'Reconnecting');
  retry=setTimeout(connect,backoff);backoff=Math.min(10000,backoff*1.8);
 };
}
function send(type,payload,serial=false){
 if(!serial&&(flight||sequence.length)&&!['audio.volume','device.status'].includes(type)){
  if(type==='input.key'&&['OK','ENTER','BACKSPACE'].includes(payload.key))ordered(type,payload);
  else note('Wait for the current command to finish');
  return false
 }
 if(type==='input.key' && [...pending.values()].includes(type) && ['UP','DOWN','LEFT','RIGHT'].includes(payload.key))return false;
 if(!online||!socket||socket.readyState!==1){note('Waiting for TV');return false}
 if(pending.size>=3 || socket.bufferedAmount>4096){note('TV busy');return false}
 const id=Date.now().toString(36)+'-'+(++seq)+'-'+Math.random().toString(36).slice(2,8);
 pending.set(id,type);
 socket.send(JSON.stringify({version:1,id,type,payload}));return id
}
$('#buzzRow').hidden=typeof navigator.vibrate!=='function';$('#buzz').checked=read('vibrate')==='on';
$('#buzz').onchange=e=>save('vibrate',e.target.checked?'on':null);
function pulse(){if($('#buzz').checked && navigator.vibrate)navigator.vibrate(12)}
const key=k=>!numeric.hidden && ['OK','BACKSPACE','ENTER'].includes(k)?ordered('input.key',{key:k}):send('input.key',{key:k});
let hold,held;
function stopHold(){clearTimeout(hold);if(held)held.classList.remove('pressed');held=null}
all('button[data-key],button[data-audio],button[data-target]').forEach(b=>{
 const d=b.dataset,repeat=['UP','DOWN','LEFT','RIGHT'].includes(d.key)||['up','down'].includes(d.audio);
 function fire(){pulse();if(d.key)key(d.key);else if(d.audio)send('audio.volume',{action:d.audio});else send('television.source',{target:d.target})}
 b.onclick=e=>{if(!repeat||e.detail===0)fire()};
 if(!repeat)return;
 b.onpointerdown=e=>{
  if(e.button!==0||!e.isPrimary)return;
  stopHold();held=b;b.classList.add('pressed');b.setPointerCapture(e.pointerId);fire();
  hold=setTimeout(function again(){if(held!==b)return;if(!pending.size)fire();hold=setTimeout(again,d.key?160:180)},530)
 };
 b.onlostpointercapture=b.onpointercancel=b.onpointerup=stopHold
});
window.addEventListener('blur',stopHold);
function resume(){
 if(document.hidden)return;
 if(!online || socket.readyState!==1 || Date.now()-lastReply>10000)connect();
 else send('device.status',{});
}
function pause(){
 stopHold();clearTimeout(retry);clearInterval(heartbeat);cancelSequence();pending.clear();
 if(socket){const old=socket;socket=null;old.close()}
 state(false,'Reconnecting');
}
document.addEventListener('visibilitychange',()=>document.hidden?pause():resume());
window.addEventListener('pagehide',pause);
window.addEventListener('pageshow',e=>{if(e.persisted)resume()});
window.addEventListener('online',resume);
window.addEventListener('offline',pause);
window.addEventListener('keydown',e=>{
 if(!online||e.ctrlKey||e.metaKey||e.altKey||e.target.closest('input,textarea'))return;
 if(e.target.closest('button') && (e.key==='Enter'||e.key===' ') && e.repeat){e.preventDefault();return}
 if(!numeric.hidden&&!$('#remote').hidden&&/^[0-9]$/.test(e.key)){e.preventDefault();if(!e.repeat)digit(e.key);return}
 const k={ArrowUp:'UP',ArrowDown:'DOWN',ArrowLeft:'LEFT',ArrowRight:'RIGHT',Escape:'BACK',Enter:'OK',Home:'HOME',ContextMenu:'MENU',Backspace:'BACKSPACE'}[e.key];
 if(!k || (e.key==='Enter'&&e.target.closest('button')))return;
 e.preventDefault();if(e.repeat&&(!e.key.startsWith('Arrow')||pending.size))return;key(k)
});
const surface=$('#surface'),speed=$('#speed');speed.value=read('speed')||3;speed.onchange=()=>save('speed',speed.value);
$('#absolute').onchange=e=>{
 surface.querySelector('strong').textContent=e.target.checked?'TV coordinates':'Swipe to navigate';
 surface.querySelector('span').textContent=e.target.checked?'Tap a location or swipe':'Tap to select';
 speed.disabled=e.target.checked;surface.setAttribute('aria-label',e.target.checked?'Tap or swipe at TV coordinates':'Swipe for directions, tap for OK');
};
let down;
surface.onlostpointercapture=()=>surface.onpointercancel();
surface.onpointerdown=e=>{if(e.button!==0||!e.isPrimary)return;surface.setPointerCapture(e.pointerId);surface.classList.add('active');down=[e.clientX,e.clientY]};
surface.onpointercancel=()=>{down=null;surface.classList.remove('active')};
surface.onpointerup=e=>{
 if(!down||!e.isPrimary)return;let x=e.clientX-down[0],y=e.clientY-down[1];
 const distance=Math.hypot(x,y);
 if($('#absolute').checked){
  const r=surface.getBoundingClientRect();
  const X=v=>Math.max(0,Math.min(1279,Math.floor((v-r.left)*1280/r.width)));
  const Y=v=>Math.max(0,Math.min(719,Math.floor((v-r.top)*720/r.height)));
  const p={x:X(down[0]),y:Y(down[1])};surface.onpointercancel();pulse();
  if([...pending.values()].includes('input.pointer')){note('Finishing swipe');return}
  if(distance<9)send('input.click',p);
  else send('input.pointer',{...p,endX:X(e.clientX),endY:Y(e.clientY)});
  return
 }surface.onpointercancel();pulse();
 if(distance<9)key('OK');else if(distance>64-10*speed.value)key(Math.abs(x)>Math.abs(y)?x>0?'RIGHT':'LEFT':y>0?'DOWN':'UP')
};
$('#clear').onclick=()=>{$('#text').value='';$('#text').focus()};
$('#send').onclick=()=>{
 const text=$('#text').value;
 if(!/^[A-Za-z0-9 .:/_?@&=+#-]{1,60}$/.test(text)){note('Use 1–60 supported characters');return}
 send('input.text',{text})
};
async function api(path){
 const ctrl=new AbortController(),timer=setTimeout(()=>ctrl.abort(),8000);
 try{return await fetch(path,{headers:{'X-Luma-Remote':'1'},signal:ctrl.signal})}
 finally{clearTimeout(timer)}
}
function appButton(a){
 const b=document.createElement('button');b.className='app';b.textContent=a.name;
 const img=document.createElement('img');img.alt='';img.dataset.id=a.id;if(urls.has(a.id))img.src=urls.get(a.id);b.prepend(img);
 b.onclick=()=>send('application.launch',{id:a.id});return b
}
function draw(){
 const q=$('#search').value.trim().toLowerCase();
 const favorites=apps.filter(a=>a.favorite>=0).sort((a,b)=>a.favorite-b.favorite);
 const results=$('#results');results.replaceChildren();
 function group(name,items){if(items.length){const title=document.createElement('h2');title.textContent=name;results.append(title,...items.map(appButton))}}
 if(!q)group('Favorites',favorites);
 group(q?'Results':'All apps',apps.filter(a=>a.name.toLowerCase().includes(q)));
 if(!results.children.length)results.textContent='No matching apps';
 $('#quick').replaceChildren(...favorites.slice(0,6).map(appButton))
}
$('#search').oninput=draw;
async function loadApps(){
 if(loading===socket)return;loading=socket;
 const session=socket;
 try{
 const r=await api('/apps');if(!r.ok)throw Error();
 const list=(await r.json()).apps;if(socket!==session)return;
 apps=list;draw();
 for(const a of apps.slice().sort((a,b)=>(b.favorite>=0)-(a.favorite>=0))){
  if(!online||session!==socket)return;
  if($('#apps').hidden&&a.favorite<0)continue;
  if(urls.has(a.id))continue;
  const r=await api('/icon/'+encodeURIComponent(a.id));if(!r.ok)continue;
  const blob=await r.blob();if(socket!==session)return;
  const src=URL.createObjectURL(blob);urls.set(a.id,src);
  all('.app img').filter(i=>i.dataset.id===a.id).forEach(i=>i.src=src)
 }
 }catch{note('Could not load apps. Reopen Apps to retry.')}finally{if(loading===session)loading=false}
}

// Serial admission for numbers and the commands that delimit them.
// Never replay a command after a socket change or ambiguous result.
const numeric=$('#numbers'),toggle=$('#keypad'),tvMenu=$('#tvMenu');
let sequence=[],flight=null,delay;
function cancelSequence(){
 clearTimeout(delay);flight=null;sequence=[];
 $('#sequence').textContent='';
}
function pump(){
 clearTimeout(delay);
 if(flight||!sequence.length)return;
 if(!online||Date.now()-sequence[0].at>10000){cancelSequence();note('Input expired');return}
 if(pending.size){delay=setTimeout(pump,50);return}
 const next=sequence.shift();
 if(next.type==='input.digits'){
  while(sequence.length && sequence[0].type===next.type && next.payload.digits.length<16)
   next.payload.digits+=sequence.shift().payload.digits
 }
 flight=send(next.type,next.payload,true);
 if(!flight){cancelSequence();return}
 $('#sequence').textContent=next.type==='input.digits'?'Sending numbers…':next.type==='television.menu'?'Opening TV Menu…':'Sending…';
 if(next.type==='television.menu')note('Opening TV Menu… allow a few seconds')
}
function ordered(type,payload){
 if(!online){note('Waiting for TV');return}
 if(sequence.length>=32){note('Number queue full');return}
 sequence.push({type,payload,at:Date.now()});
 if(!flight&&sequence.length===1)delay=setTimeout(pump,type==='input.digits'?85:0)
}
function digit(n){pulse();ordered('input.digits',{digits:n})}
for(const b of all('[data-digit]'))b.onclick=()=>digit(b.dataset.digit);
tvMenu.onclick=()=>{
 if([...pending.values()].includes('television.menu')||sequence.some(c=>c.type==='television.menu'))return;
 pulse();ordered('television.menu',{action:'open'})
};
toggle.onclick=()=>{
 stopHold();numeric.hidden=!numeric.hidden;$('.pad').hidden=!numeric.hidden;
 toggle.setAttribute('aria-expanded',String(!numeric.hidden));
 toggle.textContent=numeric.hidden?'123':'D-pad';
 toggle.setAttribute('aria-label',numeric.hidden?'Numeric keypad':'Directional pad');
};

tab('remote');connect();