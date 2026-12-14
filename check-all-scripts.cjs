const fs = require('node:fs'), path = require('node:path'), vm = require('node:vm');
let count = 0, flattened = 0;
const errors = [];
function check(file, mode, source) {
  try { new vm.Script('(' + source + ')', {filename:file}); }
  catch (error) { errors.push({file,mode,error:error.message}); }
}
function scan(dir) {
  for (const entry of fs.readdirSync(dir,{withFileTypes:true})) {
    const file = path.join(dir,entry.name);
    if (entry.isDirectory()) { scan(file); continue; }
    if (!file.endsWith('.js')) continue;
    const source = fs.readFileSync(file,'utf8');
    check(file,'multiline',source+'\n');
    count++;
    if (file.split(path.sep).includes('mega_showdown')) {
      // Mega Showdown joins BufferedReader.lines() with spaces before eval.
      // A line comment swallows the rest of the object, including its closing brace.
      const single = source.replace(/(?:\r\n?|\n)$/, '').replace(/\r\n?|\n/g,' ');
      check(file,'mega_showdown',single);
      flattened++;
    }
  }
}
scan(process.argv[2] || path.join(__dirname,'fabric/src/main/resources'));
if (!count || !flattened) throw new Error('Missing Showdown script resources');
console.log(JSON.stringify({count,flattened,errors},null,2));
if (errors.length) process.exitCode=1;
