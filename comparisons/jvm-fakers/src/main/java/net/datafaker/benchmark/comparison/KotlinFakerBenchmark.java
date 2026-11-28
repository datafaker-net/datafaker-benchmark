package net.datafaker.benchmark.comparison;

import io.github.serpro69.kfaker.Faker;
import io.github.serpro69.kfaker.FakerConfig;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(value = 3, jvmArgsAppend = {"-Xms512m", "-Xmx512m"})
@Warmup(iterations = 4, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@State(Scope.Thread)
@Threads(1)
public class KotlinFakerBenchmark {
    private final Faker faker = new Faker(FakerConfig.builder().withLocale("en").build());

    @Benchmark
    public String firstName() {
        return faker.getName().firstName();
    }

    @Benchmark
    public String fullName() {
        return faker.getName().name();
    }

    @Benchmark
    public String streetAddress() {
        return faker.getAddress().streetAddress();
    }
}
