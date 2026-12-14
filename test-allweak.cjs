const fs=require('fs'),assert=require('assert'),vm=require('vm');
const r='fabric/src/main/resources/data/',s=r+'rocomon/mega_showdown/showdown/';
const chart=vm.runInNewContext('('+fs.readFileSync(s+'conditions/rocochart.js','utf8')+')');
const rows={};
for(const f of fs.readdirSync(s+'typecharts')){
 const row=JSON.parse(fs.readFileSync(s+'typecharts/'+f)).damageTaken;
 rows[f.slice(0,-3)]=Object.fromEntries(Object.entries(row).map(([a,v])=>[a.toLowerCase(),v]));
}
for(const roco of [true,false]){
 const types=Object.keys(rows).filter(x=>x!=='stellar'&&(x.startsWith('roco')===roco||x==='rocolight'));
 let n=0,high=0;
 function test(defs){
 for(const a of types){
 const codes=defs.map(d=>rows[d][a]??0);
 const v=codes.reduce((v,c)=>v*[1,2,.5,0][c],1);
 const expected=codes.includes(3)?0:codes.every(x=>x===1)&&defs.length===2?(roco?3:4):v;
 const hit={typeMod:Math.log2(v)};
 const damage=chart.onFoeModifyDamage.call({__gbRocoEnabled:roco},100*v,{}, {getSlot:()=>1},{type:a,moveHitData:{1:hit}})??100*v;
 assert.equal(damage,100*expected);n++;if(expected>2)high++;
 }}
 for(let i=0;i<types.length;i++){test([types[i]]);for(let k=0;k<i;k++)test([types[i],types[k]]);}
 const path=r+(roco?'rocomon':'cobblemon')+'/species_modes/';
 const files=fs.readdirSync(path);
 for(const f of files){const t=JSON.parse(fs.readFileSync(path+f)).types;assert(t.every(x=>types.includes(x)),f);test(t);}
 console.log({roco,n,high,profiles:files.length});
}
