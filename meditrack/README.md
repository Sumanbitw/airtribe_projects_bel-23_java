# MediTrack

Console-based clinic management system in Core Java.

Package: `com.airtribe.meditrack`

Java does not allow a package named `interface`, so `Searchable` and `Payable` live in `interfaces`.

## Compile and run

From this folder:

```bash
sh run.sh
sh run.sh --loadData
sh run.sh test
```

Or:

```bash
mkdir -p out data
javac -d out $(find src -name "*.java")
java -cp out com.airtribe.meditrack.Main
java -cp out com.airtribe.meditrack.Main --loadData
java -cp out com.airtribe.meditrack.test.TestRunner
```



