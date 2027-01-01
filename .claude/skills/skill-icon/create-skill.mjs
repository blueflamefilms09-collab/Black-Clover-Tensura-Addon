// Node 20+; depends only on built-ins. No transfer occurs without --online.
import fs from 'node:fs'
import path from 'node:path'
import {fileURLToPath} from 'node:url'
import {spawnSync} from 'node:child_process'
import {createHash} from 'node:crypto'
const here=path.dirname(fileURLToPath(import.meta.url))
const style={
   active: "Show the instant an active ability fires. One clear diagonal action and a single point of impact.",
   passive: "Use a quiet, emblematic contour. Show the permanent property in one recognizable motif.",
   unique: "Concentrate on the skill's signature object. Keep the reference silhouette immediately recognizable.",
   ultimate: "Preserve the original identity and show its evolved form. One new major shape or scene, a brighter focal point, and a stronger value contrast.",
   status: "Use a simple positive or negative condition cue. Its silhouette must remain unambiguous without color.",
   node: "A skill tree node glyph with compact shape, clean outer edge, no baked-in frame or locked overlay.",
   effect: "One isolated luminous effect sprite at a fixed pivot. Reserve transparent room for its widest arc. No UI or scenery.",
   item: "A single collectible object with clear top-left lighting, readable contour and one distinctive detail."
}
function must(ok,msg){if(!ok)throw new Error(msg)}
function readBrief(file){
 const b=JSON.parse(fs.readFileSync(file,'utf8').replace(/^\uFEFF/,''))
 must(/^[a-z0-9][a-z0-9_]{0,79}$/.test(b.id||'')&&typeof b.id==='string','id must be lowercase with underscores')
 must(Object.hasOwn(style,b.kind),'kind must be '+Object.keys(style).join(', '))
 must(['cutout','scene','effect'].includes(b.mode),'mode must be cutout, scene or effect')
 for (const k of ['subject','palette','keep'])must(typeof b[k]==='string'&&b[k].trim(),'Specify '+k)
 return b
}
function artPrompt(b,reference){
 const lines=[
  'Draw ONE square Minecraft fantasy RPG skill icon. The request is for pixel art, shown zoomed in. The underlying logical grid is approximately 32 by 32 pixels.',
  'Use large square, evenly spaced steps, tightly grouped colors, and intentional solid clusters. A single-subject 16-bit RPG sprite with a distinctive silhouette and up to three value levels per material. Strong near-black indigo contact shadows and one luminous highlight. No soft gradients, tiny noise, blurry edges, letters, numbers, watermark, menu UI, captions or icon sheet.',
  style[b.kind], 'Main subject — '+b.subject, 'Palette — '+b.palette, 'Required features — '+b.keep,
  b.mode==='cutout'?'Fully transparent alpha, no checkerboard. Center the object. Leave one logical pixel clear around the contour. A continuous dark edge supports visibility on light and dark slots.':
  b.mode==='scene'?'Opaque square. Group the setting into a dark two-tone background with a maximum of three distinct foreground shapes. Recompose wide images without distorting them. Fill all four corners.':
  'Fully transparent alpha outside the effect. Preserve gentle opacity transitions for energy trails. Keep the pivot at the center.',
  reference?'Use the attached picture for the subject. Match its pose, orientation, colors and main shapes. Retain identity while simplifying fine detail.':'Create an original design.',
  b.avoid?'Avoid — '+b.avoid:'',
  'At 16 pixels the subject must still be distinct. Protect negative spaces and use widescale shapes. No extra motifs.'
 ]
 return lines.filter(Boolean).join('\n')
}
async function main(){
 const [brief,dir,...flags]=process.argv.slice(2)
 must(brief&&dir,'Usage: node create-skill.mjs brief.json NEW_FOLDER [--source art.png | --reference ref.png] [--online]')
 let source,ref,online=false
 for(let i=0;i<flags.length;i++){
   const k=flags[i]
   if(k==='--online')online=true
   else if(k==='--source'||k==='--reference'){
     const f=flags[++i];must(f&&fs.statSync(f).isFile(),'Missing file for '+k)
     if(k==='--source')source=f;else ref=f
   }else throw new Error('Unknown argument '+k)
 }
 must(!(source&&(ref||online)),'Use --source alone for approved artwork. It never uploads anything.')
 const b=readBrief(brief),prompt=artPrompt(b,!!ref)
 must(!fs.existsSync(dir),'Use a new folder to protect previous artwork.')
 if(online)must(process.env.OPENAI_API_KEY,'Set OPENAI_API_KEY in the local environment. Never put a key in this project.')
 const opts={model:process.env.OPENAI_IMAGE_MODEL||'gpt-image-2.5-sunburst',size:'1024x1024',quality:'high',output_format:'png',background:b.mode==='scene'?'opaque':'transparent',n:1}
 fs.mkdirSync(dir,{recursive:true})
 fs.writeFileSync(path.join(dir,'art-prompt.txt'),prompt+'\n')
 fs.writeFileSync(path.join(dir,'brief.json'),JSON.stringify(b,null,2)+'\n')
 if(!source&&!online){console.log('Offline prompt saved at '+path.join(dir,'art-prompt.txt')+'. No request sent.');return}
 const file=path.join(dir,b.id+'.png')
 let bytes
 if(source)bytes=fs.readFileSync(source)
 else{
   const body={...opts,prompt}
   if(ref){
     const mime={'.png':'image/png','.webp':'image/webp','.jpg':'image/jpeg','.jpeg':'image/jpeg'}[path.extname(ref).toLowerCase()]
     must(mime,'Provide a PNG, JPEG or WebP reference.')
     must(fs.statSync(ref).size<=14000000,'Use a reference under 14 MB.')
     body.images=[{image_url:'data:'+mime+';base64,'+fs.readFileSync(ref).toString('base64')}]
   }
   const target='https://api.openai.com/v1/images/'+(ref?'edits':'generations')
   console.log('Requesting one image with '+opts.model+'. This uses the configured API account.')
   const res=await fetch(target,{method:'POST',headers:{Authorization:'Bearer '+process.env.OPENAI_API_KEY,'Content-Type':'application/json'},body:JSON.stringify(body),signal:AbortSignal.timeout(300000),redirect:'error'})
   const reply=await res.json()
   must(res.ok,'Image API error '+res.status+' ('+(reply.error?.code||'check account, model and image settings')+'). No automatic retry.')
   must(reply.data?.[0]?.b64_json,'No PNG returned. Inspect the request status before trying again.')
   bytes=Buffer.from(reply.data[0].b64_json,'base64')
 }
 must(bytes.subarray(0,8).toString('hex')==='89504e470d0a1a0a','Expected PNG artwork.')
 fs.writeFileSync(file,bytes,{flag:'wx'})
 fs.writeFileSync(path.join(dir,'source.json'),JSON.stringify({input:source?'local':ref?'image edit':'image generation',sha256:createHash('sha256').update(bytes).digest('hex'),...(online?opts:{})},null,2)+'\n')
 const java=process.env.JAVA_HOME?path.join(process.env.JAVA_HOME,'bin',process.platform==='win32'?'java.exe':'java'):'java'
 const result=spawnSync(java,['-Djava.awt.headless=true',path.join(here,'SkillIcons.java'),file,path.join(dir,'sprites'),b.mode],{stdio:'inherit',shell:false})
 if(result.error||result.status!==0)throw new Error('PNG saved. Check the local JDK or artwork, then rerun SkillIcons.java on that PNG. No new image request needed.')
 console.log('Review '+path.join(dir,'sprites','review',b.id+'.png')+' at native size before installation.')
}
main().catch(e=>{console.error(e.message);process.exitCode=1})
