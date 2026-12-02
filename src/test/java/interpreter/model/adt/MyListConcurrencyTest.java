package interpreter.model.adt;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

public class MyListConcurrencyTest {

    @Test
    void testConcurrentAdd() throws Exception {

        IList<Integer> list = new MyList<>();

        int numberOfElements = 10_000;

        try (var executor = Executors.newFixedThreadPool(8)) {

            IntStream.range(0, numberOfElements)
                    .forEach(i ->
                            executor.submit(() -> list.add(i))
                    );
        }

        assertEquals(numberOfElements, list.size());

        assertEquals(
                numberOfElements,
                new HashSet<>(list.toList()).size()
        );
    }
}