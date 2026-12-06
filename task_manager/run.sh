#!/bin/sh
# Usage: sh run.sh          -> compile and run Main
#        sh run.sh test     -> compile and run TestRunner
# Only relative paths are used, so this works after unzipping on any machine with JDK 17+.
cd "$(dirname "$0")" || exit 1
mkdir -p out
find . -name "*.java" > out/sources.txt
javac --release 17 -d out @out/sources.txt || exit 1
if [ "$1" = "test" ]; then
    java -cp out airtribe.projects.task_manager.app.TestRunner
else
    java -cp out airtribe.projects.task_manager.app.Main
fi
