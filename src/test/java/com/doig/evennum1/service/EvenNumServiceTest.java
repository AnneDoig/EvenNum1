package com.doig.evennum1.service;

import com.doig.evennum1.model.EvenNumResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EvenNumServiceTest {

    private final EvenNumService service = new EvenNumService();

    @Test
    void returnsExpectedEvensForSimpleAlgorithm() {
        EvenNumResult result = service.getEvenNumbers(10, "simple");

        assertEquals(List.of(0, 2, 4, 6, 8, 10), result.getEvenNumbers());
        assertEquals(6, result.getEvenCount());
        assertEquals("simple", result.getRequestedAlgorithm());
        assertEquals("simple", result.getResolvedAlgorithm());
        assertEquals("Simple Loop", result.getAlgorithmDisplay());
    }

    @Test
    void returnsExpectedEvensForStreamAlgorithm() {
        EvenNumResult result = service.getEvenNumbers(10, "stream");

        assertEquals(List.of(0, 2, 4, 6, 8, 10), result.getEvenNumbers());
        assertEquals(6, result.getEvenCount());
        assertEquals("stream", result.getResolvedAlgorithm());
        assertEquals("Java Stream", result.getAlgorithmDisplay());
    }

    @Test
    void returnsExpectedEvensForBitwiseAlgorithm() {
        EvenNumResult result = service.getEvenNumbers(10, "bitwise");

        assertEquals(List.of(0, 2, 4, 6, 8, 10), result.getEvenNumbers());
        assertEquals(6, result.getEvenCount());
        assertEquals("bitwise", result.getResolvedAlgorithm());
        assertEquals("Bitwise Check", result.getAlgorithmDisplay());
    }

    @Test
    void resolvesAutoAlgorithmBasedOnInputSize() {
        EvenNumResult small = service.getEvenNumbers(10, "auto");
        EvenNumResult large = service.getEvenNumbers(100_001, "auto");

        assertEquals("simple", small.getResolvedAlgorithm());
        assertEquals("bitwise", large.getResolvedAlgorithm());
    }

    @Test
    void rejectsNegativeInput() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getEvenNumbers(-1, "simple"));

        assertEquals("upTo must be greater than or equal to 0", ex.getMessage());
    }

    @Test
    void rejectsUnsupportedAlgorithm() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getEvenNumbers(10, "fastest"));

        assertEquals("algorithm must be one of: auto, simple, stream, bitwise", ex.getMessage());
    }

    // --- Cache reuse tests ---

    @Test
    void returnsExactCacheHitWithoutRecomputing() {
        EvenNumResult first = service.getEvenNumbers(10, "simple");
        assertEquals("MISS", first.getCacheStatus());

        EvenNumResult second = service.getEvenNumbers(10, "simple");
        assertEquals("EXACT_HIT", second.getCacheStatus());
        assertEquals("Served directly from cache for upTo=10", second.getCacheDetail());
    }

    @Test
    void trimsLargerCachedResultWhenSmallerUpToRequested() {
        service.getEvenNumbers(20, "simple");

        EvenNumResult result = service.getEvenNumbers(10, "simple");

        assertEquals(List.of(0, 2, 4, 6, 8, 10), result.getEvenNumbers());
        assertEquals(6, result.getEvenCount());
        assertEquals("TRIMMED", result.getCacheStatus());
        assertEquals("Trimmed from cached upTo=20 (5 numbers removed)", result.getCacheDetail());
    }

    @Test
    void extendsSmallCachedResultWhenLargerUpToRequested() {
        service.getEvenNumbers(10, "simple");

        EvenNumResult result = service.getEvenNumbers(20, "simple");

        assertEquals(List.of(0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20), result.getEvenNumbers());
        assertEquals(11, result.getEvenCount());
        assertEquals("EXTENDED", result.getCacheStatus());
        assertEquals("Extended from cached upTo=10 (5 new numbers added)", result.getCacheDetail());
    }

    @Test
    void freshComputeProducesMissStatus() {
        EvenNumResult result = service.getEvenNumbers(10, "simple");

        assertEquals("MISS", result.getCacheStatus());
        assertEquals("Computed fresh using Simple Loop", result.getCacheDetail());
    }

    @Test
    void cacheIsIndependentPerAlgorithm() {
        service.getEvenNumbers(20, "simple");

        EvenNumResult streamResult = service.getEvenNumbers(10, "stream");

        assertEquals(List.of(0, 2, 4, 6, 8, 10), streamResult.getEvenNumbers());
        assertEquals("stream", streamResult.getResolvedAlgorithm());
        assertEquals("MISS", streamResult.getCacheStatus());
    }
}

