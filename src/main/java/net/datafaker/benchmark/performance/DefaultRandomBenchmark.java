package net.datafaker.benchmark.performance;

import net.datafaker.Faker;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.infra.ThreadParams;

import java.util.Random;

@State(Scope.Thread)
@Threads(4)
public class DefaultRandomBenchmark {
    private Faker defaultFaker;
    private Faker seededFaker;

    @Setup
    public void setup(ThreadParams threads) {
        defaultFaker = new Faker();
        seededFaker = new Faker(new Random(42 + threads.getThreadIndex()));
    }

    @Benchmark
    public int defaultRandom() {
        return defaultFaker.random().nextInt(1000);
    }

    @Benchmark
    public int seededRandom() {
        return seededFaker.random().nextInt(1000);
    }

    @Benchmark
    public String defaultName() {
        return defaultFaker.name().firstName();
    }

    @Benchmark
    public String seededName() {
        return seededFaker.name().firstName();
    }
}
