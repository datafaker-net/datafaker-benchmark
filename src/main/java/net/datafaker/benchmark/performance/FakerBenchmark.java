package net.datafaker.benchmark.performance;

import net.datafaker.Faker;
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

import java.util.Locale;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(value = 3, jvmArgsAppend = {"-Xms512m", "-Xmx512m"})
@Warmup(iterations = 4, time = 1)
@Measurement(iterations = 5, time = 1)
@State(Scope.Thread)
public class FakerBenchmark {
    private static final String EXPRESSION = "#{Name.first_name} #{Name.last_name}";
    private static final String REGEX = "[A-Z]{3}-[0-9]{6}";

    private final Faker faker = new Faker(Locale.ENGLISH, new Random(42));
    private final Random random = new Random(42);

    @Benchmark
    public String reusedFakerName() {
        return faker.name().firstName();
    }

    @Benchmark
    public String reusedFakerExpression() {
        return faker.expression(EXPRESSION);
    }

    @Benchmark
    public String freshFakerExpression() {
        return new Faker(Locale.ENGLISH, random).expression(EXPRESSION);
    }

    @Benchmark
    public String reusedFakerRegex() {
        return faker.regexify(REGEX);
    }

    @Benchmark
    public String freshFakerRegex() {
        return new Faker(Locale.ENGLISH, random).regexify(REGEX);
    }

    @Benchmark
    @Threads(4)
    public String sharedFakerName(SharedFaker shared) {
        return shared.faker.name().firstName();
    }

    @State(Scope.Benchmark)
    public static class SharedFaker {
        private final Faker faker = new Faker();
    }
}
