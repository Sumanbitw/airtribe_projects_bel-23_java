#!/bin/sh
# Usage: sh run.sh              -> compile and run Main
#        sh run.sh --loadData   -> compile, load persisted CSV, then run Main
#        sh run.sh test         -> compile and run TestRunner
cd "$(dirname "$0")" || exit 1
mkdir -p out data
find src -name "*.java" > out/sources.txt
javac -d out @out/sources.txt || exit 1
if [ "$1" = "test" ]; then
    java -cp out com.airtribe.meditrack.test.TestRunner
else
    java -cp out com.airtribe.meditrack.Main "$@"
fi
