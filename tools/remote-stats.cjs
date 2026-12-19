const fs=require('fs');
const rows=fs.readFileSync(process.argv[2]||'docs/remote111.ndjson','utf8').trim().split(/\r?\n/).map(JSON.parse);
function stats(items){
 const r={n:items.length};
 for(const k of ['frontend','ack','parse','queue','adapter','connect','shell','dispatch','total','rest']){
 let values=items.map(e=>k==='rest'?e.adapter-e.connect-e.shell:e[k]).filter(Number.isFinite).sort((a,b)=>a-b);
 if(!values.length)continue;
 const q=f=>Math.round(values[Math.ceil(f*values.length)-1]*100)/100;
 r[k]=[q(.5),q(.95),q(1)]
 }
 return r
}
const local=rows.filter(r=>r.type==='input.key'&&r.dispatch!=null&&r.moved);
const external=rows.filter(r=>r.connect!=null);
console.log({cycles:rows.filter(r=>r.cycle).length,finished:rows.at(-1),commands:stats(rows.filter(r=>r.type)),local:stats(local),external:stats(external),tap:stats(rows.filter(r=>r.type==='input.click'))});
console.table(rows.filter(r=>r.pss).map(({i,pid,threads,pss,sockets,ticks,cpu})=>({i,pid,threads,pss,sockets,ticks,cpu:cpu?.split(' ')[0]})));