package interpreter.model.adt;

import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

public class MyHeapConcurrencyTest {

    @Test
    void testConcurrentAllocations() throws Exception {

        IHeap heap = new MyHeap();

        int numberOfAllocations = 10_000;

        List<Future<Integer>> futures = new ArrayList<>();

        try (var executor = Executors.newFixedThreadPool(8)) {

            IntStream.range(0, numberOfAllocations)
                    .forEach(i ->
                            futures.add(
                                    executor.submit(
                                            () -> heap.allocate(new IntValue(i))
                                    )
                            )
                    );
        }

        var addresses = new HashSet<Integer>();

        for (Future<Integer> future : futures) {
            addresses.add(future.get());
        }

        assertEquals(numberOfAllocations, addresses.size());

        assertEquals(numberOfAllocations, heap.getContent().size());
    }
}