const {chromium}=require('../.build/remote-tests/node_modules/playwright-core');
(async()=>{
 const browser=await chromium.launch({channel:'chrome'});
 try {
 const page=await browser.newPage({viewport:{width:390,height:844},hasTouch:true,isMobile:true,colorScheme:'dark'});
 page.on('pageerror',e=>console.error(e.message));
 page.on('dialog',d=>d.accept());
 const shot=async name=>{
 await page.waitForTimeout(500);
 if(await page.evaluate(()=>document.documentElement.scrollWidth>innerWidth+1))throw Error('overflow '+name);
 await page.screenshot({path:'docs/screens/remote111-'+name+'.png',fullPage:true})
 };
 await page.goto(process.env.TVURL);await page.waitForSelector('body.online');
 await shot('mobile');
 for(const mode of ['touch','keys','apps','centre']){
 await page.click('[data-mode='+mode+']');
 if(mode==='apps')await page.waitForSelector('#results img[src]');
 await shot(mode)
 }
 await page.setViewportSize({width:1280,height:800});await page.reload();await page.waitForSelector('body.online');await page.waitForFunction(()=>document.querySelectorAll('#quick img').length>0 && [...document.querySelectorAll('#quick img')].every(i=>i.naturalWidth));await shot('desktop');
 await page.emulateMedia({colorScheme:'light',reducedMotion:'reduce'});
 for(const [width,height] of [[320,568],[844,390]]){await page.setViewportSize({width,height});await shot('light'+width)}
 if(await page.locator('#pin,#pair,#forget').count())throw Error('obsolete controls'); console.log('UI PASS')
 }finally{await browser.close()}
})().catch(e=>{console.error(e.message);process.exitCode=1})