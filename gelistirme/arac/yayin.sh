#!/bin/bash
# yayin.sh DAL KOD : imzayı doğrula, main'e al, canlıyı kontrol et
S=${S:-/tmp/hafizlik}; cd /home/user/hafizlik-takip; set -e; git checkout -q $1; git pull -q --ff-only origin $1; git log --oneline -2; git diff --stat HEAD~1
cmp sayfa.html gelistirme/android/assets/index.html
python3 -I -c "
import json,base64,hashlib
S=${S:-/tmp/hafizlik};d=json.load(open('sayfa.json'));open(S+'v','w').write(d['veri']);open(S+'i','wb').write(base64.b64decode(d['imza']));o=json.loads(d['veri']);print(o)
assert o['kod']==$2 and o['sha256']==hashlib.sha256(open('sayfa.html','rb').read()).hexdigest()"
openssl dgst -sha256 -verify gelistirme/arac/imza-acik.pem -signature $S/i $S/v
[ -z "$(git status --porcelain)" ]; git fetch -q origin main; git checkout -q main; git merge -q --ff-only $1; git push origin main 2>&1 | tail -1
U=https://karahan36.github.io/hafizlik-takip; for i in $(seq 12); do sleep 5; curl -sm 15 $U/sayfa.json | cmp -s - sayfa.json && break; done
for f in sayfa.html sayfa.json index.html sw.js; do curl -sm 20 $U/$f | cmp - $f && echo "$f canli"; done
