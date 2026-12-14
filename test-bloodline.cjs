const fs=require('fs'),vm=require('vm'),assert=require('assert');
const {Battle}=require('./engine-verification/sim');
const root='fabric/src/main/resources/data/rocomon/';
const read=f=>fs.readFileSync(root+f,'utf8');
const script=f=>vm.runInThisContext('('+read(f)+')');
const gate=script('mega_showdown/showdown/conditions/rocosystemgate.js');
for(const roco of [false,true]){
 const b=new Battle({formatid:'gen9customgame',seed:[4,3,2,1]});
 b.__gbRocoEnabled=roco;b.__gbModeEffects={bloodlineHidden:{abc:'tackle'}};
 gate.install(b);
 for(const [player,uuid] of [['p1','abc'],['p2','xyz']])b.setPlayer(player,{team:[{uuid,species:'Snorlax',ability:'pressure',moves:['splash','tackle'],movesInfo:[{pp:40,maxPp:40},{pp:35,maxPp:35}]}]});
 b.makeChoices('team 1','team 1');
 for(const key of ['moveSlots','baseMoveSlots']){
 assert.deepEqual(b.p1.active[0][key].map(m=>m.id),roco?['splash','tackle']:['splash']);
 assert.equal(b.p2.active[0][key].length,2);
 }
 b.makeChoices('move 1','move 1');assert.equal(b.turn,2);
}
const ids=fs.readdirSync(root+'moves').filter(n=>n.endsWith('.js')).map(n=>n.slice(0,-3));
const banned=new Set(JSON.parse(read('roco_banlist.json')).moves.map(m=>m.id));
const pool=ids.map(id=>[id,script('moves/'+id+'.js')]).filter(([id,m])=>m.type.startsWith('roco')&&!banned.has(id)&&m.rocoEnergy!==undefined);
assert.equal(new Set(pool.map(x=>x[1].type)).size,18);
let empty=[];
for(const file of fs.readdirSync(root+'species_modes')){
 const s=JSON.parse(read('species_modes/'+file));
 const moves=s.moves.map(m=>m.split(':').pop());
 for(const [type,ids] of Object.entries(s.bloodlineMoves||{})){
  for(const id of ids)assert(pool.some(([key,m])=>key===id&&m.type===type)&&!moves.includes(id),file+' '+id);
 }
 const possible=s.bloodlineMoves?.[s.types[0]]||[];
 if(!possible.length)empty.push(file);
}
console.log('PASS mode isolation, 18 types, moves',pool.length,'no extra moves',empty);
assert.deepEqual(empty,[]);
const dimo=JSON.parse(read('species_modes/dimo.json'));
assert.equal(dimo.moves.length,19);
assert.equal(Object.keys(dimo.bloodlineMoves).length,18);
assert.equal(new Set(Object.values(dimo.bloodlineMoves).flat()).size,18);
for (const ids of Object.values(dimo.bloodlineMoves)) assert.equal(ids.length,1);
