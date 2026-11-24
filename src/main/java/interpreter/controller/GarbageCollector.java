package interpreter.controller;

import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.*;
import java.util.stream.Collectors;

public final class GarbageCollector {

    private GarbageCollector() {
    }

    // Gets the addresses referenced by the symbol table
    public static Set<Integer> getAddrFromSymTable(
            Collection<IValue> symTableValues) {

        return symTableValues.stream()
                .filter(v -> v instanceof RefValue)
                .map(v -> ((RefValue) v).address())
                .collect(Collectors.toSet());
    }

    // Keeps only addresses directly referenced by the symbol table
    public static Map<Integer, IValue> unsafeGarbageCollector(
            Set<Integer> symTableAddr,
            Map<Integer, IValue> heap) {

        return heap.entrySet().stream()
                .filter(e -> symTableAddr.contains(e.getKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
    }

    // Finds all reachable addresses, including nested references
    public static Set<Integer> reachableAddresses(
            Set<Integer> roots,
            Map<Integer, IValue> heap) {

        Set<Integer> visited = new HashSet<>();
        Queue<Integer> pending = new LinkedList<>(roots);

        while (!pending.isEmpty()) {

            int address = pending.poll();

            if (visited.contains(address) || !heap.containsKey(address)) {
                continue;
            }

            visited.add(address);

            IValue value = heap.get(address);

            if (value instanceof RefValue ref) {
                pending.add(ref.address());
            }
        }

        return visited;
    }

    // Keeps all reachable heap locations
    public static Map<Integer, IValue> safeGarbageCollector(
            Set<Integer> symTableAddr,
            Map<Integer, IValue> heap) {

        Set<Integer> reachable = reachableAddresses(symTableAddr, heap);

        return heap.entrySet().stream()
                .filter(e -> reachable.contains(e.getKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
    }
}