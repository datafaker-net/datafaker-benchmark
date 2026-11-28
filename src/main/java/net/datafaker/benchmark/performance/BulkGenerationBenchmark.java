package net.datafaker.benchmark.performance;

import net.datafaker.transformations.CsvTransformer;
import net.datafaker.transformations.JavaObjectTransformer;
import net.datafaker.transformations.JsonTransformer;
import net.datafaker.transformations.Schema;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;

import java.util.Collection;

import static net.datafaker.transformations.Field.field;

@State(Scope.Thread)
@OperationsPerInvocation(BulkGenerationBenchmark.ROWS)
public class BulkGenerationBenchmark {
    static final int ROWS = 256;
    private final Schema<Object, Object> schema = Schema.of(
        field("name", () -> "Ada \"Ace\" Lovelace"),
        field("city", () -> "London"),
        field("number", () -> 42)
    );
    private final JavaObjectTransformer pojo = new JavaObjectTransformer().from(Row.class);
    private final JavaObjectTransformer record = new JavaObjectTransformer().from(RecordRow.class);
    private final JsonTransformer<Object> json = JsonTransformer.builder().build();
    private final CsvTransformer<Object> csv = CsvTransformer.builder().build();

    @Benchmark
    public Collection<Object> javaObjects() {
        return pojo.generate(schema, ROWS);
    }

    @Benchmark
    public Collection<Object> javaRecords() {
        return record.generate(schema, ROWS);
    }

    @Benchmark
    public String json() {
        return json.generate(schema, ROWS);
    }

    @Benchmark
    public String csv() {
        return csv.generate(schema, ROWS);
    }

    public static class Row {
        private String name;
        private String city;
        private int number;
    }

    public record RecordRow(String name, String city, int number) {
    }
}
