const {chromium}=require('playwright'),fs=require('fs'),K=process.argv[2],O=process.argv[3];
(async()=>{const b=await chromium.launch(),p=await b.newPage({viewport:{width:640,height:640}});
for(const a of process.argv.slice(4)){const m=a.split('/')[0];let L=fs.readFileSync(`${K}/icons/${a}.svg`,'utf8').split('\n');
 L=m=='briar'?L.filter(l=>!l.startsWith('<rect')):[L[0],...L.slice(5)];
 await p.setContent('<body style="margin:0;background:transparent">'+L.join('\n').replace('<svg ','<svg width=640 height=640 '),{javaScriptEnabled:false});
 await p.screenshot({path:`${O}/${a.replace('/','_')}.png`,omitBackground:true})}
await b.close()})()
