const fs=require('fs'),vm=require('vm'),assert=require('assert');const {Battle}=require('./engine-verification/sim');
const r='fabric/src/main/resources/data/';const load=p=>vm.runInThisContext('('+fs.readFileSync(p,'utf8')+')');const gate=load(r+'rocomon/mega_showdown/showdown/conditions/rocosystemgate.js');
function battle(roco){const b=new Battle({formatid:'gen9customgame',seed:[4,3,2,1]});b.dex.data.TypeChart.rocolight={damageTaken:{},name:'rocolight'};b.dex.data.Conditions.rocoacademy=load(r+'rocomon/mega_showdown/showdown/conditions/rocoacademy.js');b.dex.data.Conditions.rocoborrow=load(r+'rocomon/mega_showdown/showdown/conditions/rocoborrow.js');b.dex.data.Conditions.fangqingbuff=load(r+'rocomon/mega_showdown/showdown/conditions/fangqingbuff.js');b.__gbRocoEnabled=roco;b.__gbModeEffects={namespaceData:{moves:{fangqing:fs.readFileSync(r+(roco?'rocomon':'cobblemon')+'/moves/fangqing.js','utf8')}}};gate.install(b);const mon={species:'Snorlax',ability:'pressure',moves:['fangqing','tackle'],movesInfo:[{pp:15,maxPp:15},{pp:35,maxPp:35}]};b.setPlayer('p1',{team:[mon,{species:'Pikachu',ability:'static',moves:['splash'],movesInfo:[{pp:40,maxPp:40}]}]});b.setPlayer('p2',{team:[{species:'Blissey',ability:'naturalcure',moves:['splash','protect'],movesInfo:[{pp:40,maxPp:40},{pp:10,maxPp:10}]}]});b.makeChoices('team 12','team 1');return b;}
for(const roco of [false,true]){const b=battle(roco),p=b.p1.active[0];b.makeChoices('move 1','move 1');assert.equal(p.m.fangqingStacks,5);assert(!b.log.some(l=>l.includes("-rocoresponse")));assert.equal(p.moveSlots[0].pp,14);assert(b.log.some(l=>l==='|-rocomarks|p1|fangqingbuff:5:0'));
const power=type=>gate.withBattle(b,()=>b.runEvent('BasePower',p,b.p2.active[0],{id:'powercheck',effectType:'Move',type},100));assert.equal(power('rocolight'),150);assert.equal(power('Normal'),100);assert.equal(p.boosts.spa,0);assert(!p.m.rocoBoosts);
let start=b.log.length;b.makeChoices('move 1','move 2');assert.equal(p.m.fangqingStacks,15);assert.deepEqual(b.log.filter(l=>l.includes("-rocoresponse")),roco?["|-rocoresponse|fangqing|defend"]:[]);const moves=b.log.slice(start).filter(l=>l.startsWith('|move|'));assert(moves[0].includes('Fangqing'),moves.join('\n'));assert.equal(power('rocolight'),250);assert(b.log.some(l=>l==='|-rocomarks|p1|fangqingbuff:15:0'));
b.makeChoices('switch 2','move 1');assert.equal(p.m.fangqingStacks,15);assert.equal(b.p1.active[0].m.fangqingStacks,undefined);assert.equal(b.__gbMarkSignatures.p1,'');b.makeChoices('switch '+(b.p1.pokemon.indexOf(p)+1),'move 1');assert.equal(b.p1.active[0],p);assert.equal(b.__gbMarkSignatures.p1,'fangqingbuff:15:0');assert.equal(power('rocolight'),250);assert.equal(b.field.weather,'');console.log('PASS '+(roco?'Roco':'Pokemon')+': 5/15 stacks, 150%/250% light power, unchanged other types/native stages, native PP, defense response first, switch hides/restores personal permanent buff, no weather');}
const fresh=battle(false);assert(!fresh.p1.active[0].m.fangqingStacks);console.log('PASS fresh battle resets Fangqing');
for(const roco of [false,true]){const b=battle(roco),p=b.p1.active[0];b.dex.data.Conditions.rocoenergy=load(r+'rocomon/mega_showdown/showdown/conditions/rocoenergy.js');gate.withBattle(b,()=>p.side.addSideCondition('rocoenergy',p));const before=p.m.rocoEnergy;b.makeChoices('move 1','move 1');assert.equal(p.m.fangqingStacks,5);assert(!b.log.some(l=>l.includes("-rocoresponse")));if(roco){assert.equal(p.m.rocoEnergy,before-1);assert.equal(p.moveSlots[0].pp,p.moveSlots[0].maxpp);}else{assert.equal(p.m.rocoEnergy,before);assert.equal(p.moveSlots[0].pp,14);}console.log('PASS real energy condition: '+(roco?'Roco spends exactly 1 energy':'Pokemon spends PP only, no energy'));}

const counter=load(r+'rocomon/mega_showdown/showdown/conditions/rococounter.js');
const lang=JSON.parse(fs.readFileSync('fabric/src/main/resources/assets/cobblemon/lang/zh_cn.json','utf8'));
const charge={...load(r+'rocomon/moves/jueneng.js'),id:'jueneng',exists:true};
assert.equal(counter.classify(charge),'status');
let chargeResponses=0;
let count=0;
for(const file of fs.readdirSync(r+'rocomon/moves').filter(f=>f.endsWith('.js'))){
 const m=load(r+'rocomon/moves/'+file);
 if(!m.rocoCounter)continue;
 count++;
 const id=file.slice(0,-3);
 assert(lang['cobblemon.move.'+id],id);
 // Give every response its normal prerequisites, then test the fixed button.
 const side={},foe={choice:{actions:[]}};
 const user={side,m:{rocoModes:{[id]:true}},volatiles:{twoturnmove:{move:id}}};
 const opponent={side:foe,hp:10,isActive:true,volatiles:{}};
 const match={turn:1,__gbRocoEnabled:true,sides:[side,foe],dex:{moves:{get:()=>charge}}};
 foe.choice.actions.push({choice:'move',pokemon:opponent,moveid:charge.id});
 assert.equal(counter.succeeded(match,user,{...m,id}),m.rocoCounter==='status',id);
 if (m.rocoCounter==='status') chargeResponses++;
 opponent.volatiles.rocoduckdefense={stunTurn:1};
 assert.equal(counter.succeeded(match,user,{...m,id}),false,id);
 for(const enabled of [true,false])for(const success of [true,false]){
 const side={},foe={choice:{actions:[]}},logs=[];
 const source={side,m:{rocoModes:{[id]:true}},volatiles:{twoturnmove:{move:id}}},move={...m,id};
 const b={__gbRocoEnabled:enabled,sides:[side,foe],dex:{moves:{get:()=>({exists:true,category:success===(m.rocoCounter==='status')?'Status':'Physical',rocoDefend:success&&m.rocoCounter==='defend'})}},add:(...a)=>logs.push(a)};
 foe.choice.actions.push({choice:'move',pokemon:{side:foe,hp:10,isActive:true},moveid:'test'});
 assert.equal(counter.succeeded(b,source,move),success);assert.equal(logs.length,0);
 for(let n=0;n<2;n++)assert.equal(counter.resolveResponse(b,source,move),success);
 assert.deepEqual(logs,enabled&&success?[['-rocoresponse',id,m.rocoCounter]]:[]);
 }
}
assert.equal(count,146);console.log('PASS',count,'counter definitions including skill stones, mode, failure, deduplication, translation keys and Fangqing engine log');

assert(chargeResponses>0);console.log('PASS Charge classification for',chargeResponses,'status responses, other response classes and stun exclusion');
