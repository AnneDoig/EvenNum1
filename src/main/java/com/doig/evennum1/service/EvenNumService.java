package com.doig.evennum1.service;

import com.doig.evennum1.model.EvenNumResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.IntStream;

@Service
public class EvenNumService {

    private static final int MAX_UP_TO = 1_000_000;

    private static final String ALGORITHM_AUTO = "auto";
    private static final String ALGORITHM_SIMPLE = "simple";
    private static final String ALGORITHM_STREAM = "stream";
    private static final String ALGORITHM_BITWISE = "bitwise";

    private final Map<String, TreeMap<Integer, List<Integer>>> cacheByAlgorithm = new HashMap<>();

    public synchronized EvenNumResult getEvenNumbers(int upTo, String algorithm) {
        validateInput(upTo);

        String requested = normalizeAlgorithm(algorithm);
        String resolved = resolveAlgorithm(requested, upTo);
        CachedResult cached = getOrComputeEvenNumbers(resolved, upTo);

        EvenNumResult result = new EvenNumResult();
        result.setUpTo(upTo);
        result.setSource("EvenNumService");
        result.setRequestedAlgorithm(requested);
        result.setResolvedAlgorithm(resolved);
        result.setAlgorithmDisplay(toDisplayName(resolved));
        result.setEvenNumbers(new ArrayList<>(cached.evenNumbers()));
        result.setEvenCount(cached.evenNumbers().size());
        result.setCacheStatus(cached.status());
        result.setCacheDetail(cached.detail());

        return result;
    }

    private void validateInput(int upTo) {
        if (upTo < 0) {
            throw new IllegalArgumentException("upTo must be greater than or equal to 0");
        }
        if (upTo > MAX_UP_TO) {
            throw new IllegalArgumentException("upTo must be less than or equal to " + MAX_UP_TO);
        }
    }

    private String normalizeAlgorithm(String algorithm) {
        if (algorithm == null || algorithm.isBlank()) {
            return ALGORITHM_AUTO;
        }

        String normalized = algorithm.trim().toLowerCase();
        if (ALGORITHM_AUTO.equals(normalized)
                || ALGORITHM_SIMPLE.equals(normalized)
                || ALGORITHM_STREAM.equals(normalized)
                || ALGORITHM_BITWISE.equals(normalized)) {
            return normalized;
        }

        throw new IllegalArgumentException("algorithm must be one of: auto, simple, stream, bitwise");
    }

    private String resolveAlgorithm(String requestedAlgorithm, int upTo) {
        if (!ALGORITHM_AUTO.equals(requestedAlgorithm)) {
            return requestedAlgorithm;
        }

        return upTo > 100_000 ? ALGORITHM_BITWISE : ALGORITHM_SIMPLE;
    }

    private CachedResult getOrComputeEvenNumbers(String algorithm, int upTo) {
        TreeMap<Integer, List<Integer>> algorithmCache = cacheByAlgorithm.computeIfAbsent(algorithm, key -> new TreeMap<>());

        // 1. Exact cache hit
        List<Integer> exact = algorithmCache.get(upTo);
        if (exact != null) {
            return new CachedResult(
                    exact,
                    "EXACT_HIT",
                    "Served directly from cache for upTo=" + upTo
            );
        }

        // 2. A larger result is already cached — trim it down to the requested upTo
        Integer ceilingKey = algorithmCache.ceilingKey(upTo);
        if (ceilingKey != null) {
            List<Integer> larger = algorithmCache.get(ceilingKey);
            int count = (upTo / 2) + 1;
            List<Integer> trimmed = new ArrayList<>(larger.subList(0, count));
            algorithmCache.put(upTo, trimmed);
            int removed = larger.size() - trimmed.size();
            return new CachedResult(
                    trimmed,
                    "TRIMMED",
                    "Trimmed from cached upTo=" + ceilingKey + " (" + removed + " number" + (removed == 1 ? "" : "s") + " removed)"
            );
        }

        // 3. A smaller result is already cached — extend it up to upTo
        Integer floorKey = algorithmCache.floorKey(upTo);
        if (floorKey != null) {
            List<Integer> smaller = algorithmCache.get(floorKey);
            List<Integer> extended = new ArrayList<>(smaller);
            int lastEven = smaller.isEmpty() ? -2 : smaller.get(smaller.size() - 1);
            for (int i = lastEven + 2; i <= upTo; i += 2) {
                extended.add(i);
            }
            algorithmCache.put(upTo, extended);
            int added = extended.size() - smaller.size();
            return new CachedResult(
                    extended,
                    "EXTENDED",
                    "Extended from cached upTo=" + floorKey + " (" + added + " new number" + (added == 1 ? "" : "s") + " added)"
            );
        }

        // 4. No usable cache at all — compute from scratch
        List<Integer> computed = computeEvenNumbers(algorithm, upTo);
        algorithmCache.put(upTo, computed);
        return new CachedResult(
                computed,
                "MISS",
                "Computed fresh using " + toDisplayName(algorithm)
        );
    }

    private record CachedResult(List<Integer> evenNumbers, String status, String detail) {}

    private List<Integer> computeEvenNumbers(String algorithm, int upTo) {
        return switch (algorithm) {
            case ALGORITHM_SIMPLE -> computeWithSimpleLoop(upTo);
            case ALGORITHM_STREAM -> computeWithStream(upTo);
            case ALGORITHM_BITWISE -> computeWithBitwise(upTo);
            default -> throw new IllegalArgumentException("Unsupported algorithm: " + algorithm);
        };
    }

    private List<Integer> computeWithSimpleLoop(int upTo) {
        List<Integer> evens = new ArrayList<>((upTo / 2) + 1);
        for (int i = 0; i <= upTo; i += 2) {
            evens.add(i);
        }
        return evens;
    }

    private List<Integer> computeWithStream(int upTo) {
        return IntStream.rangeClosed(0, upTo)
                .filter(value -> value % 2 == 0)
                .boxed()
                .toList();
    }

    private List<Integer> computeWithBitwise(int upTo) {
        List<Integer> evens = new ArrayList<>((upTo / 2) + 1);
        for (int i = 0; i <= upTo; i++) {
            if ((i & 1) == 0) {
                evens.add(i);
            }
        }
        return evens;
    }

    private String toDisplayName(String algorithm) {
        return switch (algorithm) {
            case ALGORITHM_SIMPLE -> "Simple Loop";
            case ALGORITHM_STREAM -> "Java Stream";
            case ALGORITHM_BITWISE -> "Bitwise Check";
            default -> "Unknown";
        };
    }
}
