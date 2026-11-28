package net.datafaker.benchmark.performance;

import net.datafaker.Faker;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import java.util.Locale;
import java.util.Random;

@State(Scope.Thread)
public class LocaleLookupBenchmark {
    private Faker english;
    private Faker german;

    @Setup
    public void setup() {
        english = new Faker(Locale.ENGLISH, new Random(42));
        german = new Faker(Locale.GERMANY, new Random(42));
        if (!english.rickAndMorty().character().equals(german.rickAndMorty().character())) {
            throw new IllegalStateException("Expected both locales to use the same English data");
        }
    }

    @Benchmark
    public String directEnglish() {
        return english.rickAndMorty().character();
    }

    @Benchmark
    public String fallbackToEnglish() {
        return german.rickAndMorty().character();
    }
}
