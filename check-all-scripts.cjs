const fs=require('fs'),path=require('path'),vm=require('vm');
let count=0,errors=[];
function scan(p){for(const e of fs.readdirSync(p,{withFileTypes:true})){const f=path.join(p,e.name);if(e.isDirectory())scan(f);else if(f.endsWith('.js')){count++;try{new vm.Script('('+fs.readFileSync(f,'utf8')+'\n)',{filename:f});}catch(e){errors.push({file:f,error:e.stack});}}}}
scan('fabric/src/main/resources');console.log(JSON.stringify({count,errors},null,2));if(errors.length)process.exitCode=1;
