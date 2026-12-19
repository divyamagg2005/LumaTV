const fs=require('fs');
const rows=fs.readFileSync(process.argv[2]||'build/endurance.ndjson','utf8').trim().split(/\r?\n/).map(JSON.parse);
const events=rows.flatMap(r=>r.calls||[]);
function summary(list){
 return [1,2].map(index=>{
 const sorted=list.map(v=>v[index]).sort((a,b)=>a-b);
 const q=f=>sorted[Math.ceil(f*sorted.length)-1];
 return {n:sorted.length,median:q(.5),p95:q(.95),max:q(1)}
 })
}
console.log(JSON.stringify({
 duration:rows.at(-1).durationMs,cycles:rows.filter(r=>r.calls).length,
 errors:rows.filter(r=>r.error),auth:summary(events.filter(v=>v[0]==='auth')),
 commands:summary(events.filter(v=>v[0]!=='auth')),
 keys:summary(events.filter(v=>v[0]==='input.key')),
 shortcuts:summary(events.filter(v=>v[0]==='television.source')),
 memory:rows.filter(r=>r.mem).map(r=>({s:r.seconds,pss:+r.mem[2].trim().split(/\s+/)[1],java:+r.mem[1].trim().split(/\s+/)[7],native:+r.mem[0].trim().split(/\s+/)[7],threads:r.threads,sockets:r.sockets,pid:r.pid}))
},null,2));