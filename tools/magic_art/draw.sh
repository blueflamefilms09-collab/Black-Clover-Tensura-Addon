#!/bin/bash
# bash draw.sh <folder in work> [page,page | -]   compiles <folder>/*Spells.java, films every line of its .sheet, writes <folder>/sheet.jpg
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS; M=/tmp/claude-0/s/965077976365/scratchpad/magic; D=$M/work/$1; R=/home/user/Black-Clover-Tensura-Addon; L=/opt/gradle-8.14.3/lib/slf4j-api-1.7.36.jar
O=$D/sheet.jpg; [ "${2:--}" != - ] && O=$D/some.jpg; rm -rf $D/cls; mkdir -p $D/cls $D/tex
javac -nowarn -d $D/cls -cp $M/cls:$M/../spells/cls:$L $D/*.java 2>&1 | grep -v "^Note" && { echo "DOES NOT COMPILE"; exit 1; }
C=$(basename $(ls $D/*Spells.java | head -1) .java)
for i in 1 2 3; do exec 9>$M/lock$i; flock -n 9 && break; [ $i = 3 ] && flock 9; done
java -Xmx900m -XX:+UseSerialGC -XX:ActiveProcessorCount=2 -Dday=true -Dpaint=$M/tex/ -cp $D/cls:$D:$M/cls:$M/../spells/cls:$R/src/main/resources:$L MagicFilm $C $(ls $D/*.sheet) $O $D/tex ${2:--} && echo "pictures: $O (3 from behind the caster, 2 from the side)"
