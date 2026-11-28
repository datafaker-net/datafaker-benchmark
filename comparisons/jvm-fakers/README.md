# JVM faker comparison

The suite compares Datafaker 2.7.0, Datafaker 3.0.0-SNAPSHOT, Kotlin Faker 2.0.0-rc.13, and JFairy 0.10.0. It measures first-name, full-name, and street-address generation with one reusable English-language generator per trial. Each library uses its default random source. JFairy supplies all three values through a generated `Person`.

Each Maven profile builds a JMH JAR with one library and its dependencies. Both Datafaker versions run the same benchmark class. JMH uses one worker, three forks, four 500 ms warmup iterations, and five 500 ms measurement iterations per fork. The result is average microseconds per operation.

## Run the comparison

Use the same JDK and machine for all four runs. Install the Datafaker snapshot into your Maven local repository from the pinned [Datafaker checkout](https://github.com/datafaker-net/datafaker/tree/b9762fc51990ef1bf09723b577492bc2454364c2).

```sh
./mvnw -PnoGpg -Dmaven.test.skip=true -Dmaven.javadoc.skip=true install
```

From the root of `datafaker-benchmark`, build and run each profile in turn.

```sh
mkdir -p comparison-results

run_comparison() {
    profile="$1"
    name="$2"
    shift 2
    ./mvnw -f comparisons/jvm-fakers/pom.xml "-P$profile" "$@" clean package
    java -jar comparisons/jvm-fakers/target/benchmarks.jar \
        -foe true -prof gc -rf json -rff "comparison-results/$name.json"
}

run_comparison datafaker datafaker-2 -Ddatafaker.version=2.7.0
run_comparison datafaker datafaker-3 -Ddatafaker.version=3.0.0-SNAPSHOT
run_comparison kotlin-faker kotlin-faker
run_comparison jfairy jfairy
```

## Regenerate the graph

```sh
python3 -m venv .plot-env
.plot-env/bin/python -m pip install matplotlib
.plot-env/bin/python comparisons/jvm-fakers/plot.py comparison-results comparison-results/latency.png
```
