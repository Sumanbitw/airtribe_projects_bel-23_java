#!/bin/sh
# Usage: sh run.sh          -> compile and run Main
#        sh run.sh --demo   -> compile and run the demo walkthrough
#        sh run.sh test     -> compile and run TestRunner
cd "$(dirname "$0")" || exit 1
if [ -x /usr/libexec/java_home ]; then
    JAVA_HOME="$(/usr/libexec/java_home 2>/dev/null)"
    PATH="$JAVA_HOME/bin:$PATH"
    export PATH
fi
mkdir -p out
find . -name "*.java" > out/sources.txt
javac --release 17 -d out @out/sources.txt || exit 1
if [ "$1" = "test" ]; then
    java -cp out airtribe.projects.library_management_system.test.TestRunner
else
    java -cp out airtribe.projects.library_management_system.Main "$@"
fi
