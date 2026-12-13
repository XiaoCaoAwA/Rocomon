from pathlib import Path
import zipfile,io
with zipfile.ZipFile('fabric/libs/cobblemon-fabric-1.8.2+1.21.1.jar') as jar:
 with zipfile.ZipFile(io.BytesIO(jar.read('data/cobblemon/showdown.zip'))) as z:
  print('\n'.join(z.namelist()[:18]));z.extractall('engine-verification')
