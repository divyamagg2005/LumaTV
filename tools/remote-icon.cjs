const {chromium}=require('../.build/remote-tests/node_modules/playwright-core');
(async()=>{const b=await chromium.launch({channel:'chrome'});const p=await b.newPage();
for(const size of [192,512]){
const data=await p.evaluate(n=>{
const canvas=document.createElement('canvas');canvas.width=canvas.height=n;
const c=canvas.getContext('2d');c.scale(n/100,n/100);
const g=c.createLinearGradient(0,0,0,100);g.addColorStop(0,'#0c1530');g.addColorStop(1,'#514067');c.fillStyle=g;c.fillRect(0,0,100,100);
c.fillStyle='#ffbc98';c.beginPath();c.arc(50,50,33,0,2*Math.PI);c.fill();
c.clip();c.fillStyle='#55446a';c.fill(new Path2D('M0 75L90 32V100H0Z'));c.fillStyle='#a0f2e7';c.fill(new Path2D('M0 40L100 70V100H0Z'));return canvas.toDataURL().split(',')[1]},size);
require('fs').writeFileSync('launcher/src/main/assets/remote/icon'+size+'.png',Buffer.from(data,'base64'))}
await b.close()})();