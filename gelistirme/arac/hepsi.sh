S=${S:-/tmp/hafizlik}; cd /home/user/hafizlik-takip; cp gelistirme/android/assets/index.html $S/apk/assets/; for f in gelistirme/test/*.js; do sed "s#/tmp/claude-0/s/544554899789/scratchpad#$S#g" $f > $S/t/$(basename $f); done; sed -i "s#/home/user/telefon/icon#$S/icon#g" $S/t/t3.js
curl -sf -o /dev/null localhost:8123/hafizlik/ || { (cd $S/srv; setsid python3 -m http.server 8123 >/dev/null 2>&1 &) ; sleep 1; }
cd $S/t; run(){ timeout 100 node -r ./menu.js t$1.js > o$1.txt 2>&1; echo "t$1 $(grep -E 'ALL PASS|FAIL' o$1.txt | cut -c1-250)"; }; export -f run
printf "%s\n" ${T:-29 28 27 26 25 24 15 12 19 7 8 3 4 5 9 10 14 17 18 20 21 22 23} | xargs -P4 -I{} bash -c 'run {}'
