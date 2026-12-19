// Post-1.1.0 LAN protocol smoke. No changes to TV settings.
const {chromium}=require('./remote-bench.cjs'),assert=require('node:assert/strict');
const base=process.env.TVURL;
if(!/^http:\/\/192\.168\.\d+\.\d+:\d+$/.test(base))throw Error('Use local TVURL');
function request(path,headers={},method='GET'){
 return new Promise((ok,no)=>{
 const r=require('http').request(base+path,{method,headers,timeout:6000},res=>{res.resume();ok(res.statusCode)});
 r.on('error',no);r.on('timeout',()=>r.destroy(Error('timeout')));r.end()
 })
}
(async()=>{
 const header={'X-Luma-Remote':'1'};
 assert.equal(await request('/health'),200);
 assert.equal(await request('/status'),403);
 assert.equal(await request('/status',header),200);
 assert.equal(await request('/apps',{...header,Origin:'https://invalid.example'}),403);
 assert.equal(await request('/status',{...header,Host:'invalid.example'}),403);
 assert.equal(await request('/pair',{},'POST'),405);
 const browser=await chromium.launch({channel:'chrome'});
 try{
 const p=await browser.newPage();await p.goto(base+'/health');
 const statuses=await p.evaluate(async()=>{
 const ws=new WebSocket('ws://'+location.host+'/ws');
 function read(){return new Promise((ok,no)=>{
 const t=setTimeout(()=>no(Error('timeout')),6000);
 ws.onmessage=e=>{clearTimeout(t);ok(JSON.parse(e.data))}
 })}
 const first=await read();if(first.id!=='ready')throw Error('ready');
 const results=[];
 for(const [type,payload,version=1] of [['input.key',{key:'INVALID'}],['input.click',{x:-1,y:90}],['television.power',{}],['device.status',{},2],['input.text',{text:';'}],['device.status',{}]]){
 const reply=read();ws.send(JSON.stringify({version,type,id:'test'+results.length,payload}));results.push((await reply).status)}
 const bad=read();ws.send('{');results.push((await bad).status);ws.close();return results
 });
 assert.deepEqual(statuses,['invalid','unsupported','unsupported','incompatible','unsupported','ok','invalid']);
 console.log('LAN access, Host, Origin, retired pairing, ready, validation and malformed request checks passed')
 }finally{await browser.close()}
})().catch(e=>{console.error(e.message);process.exitCode=1});