package com.doig.evennum1.controller;

import com.doig.evennum1.model.EvenNumResult;
import com.doig.evennum1.service.EvenNumService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EvenNumControllerTest {

    @Mock
    private EvenNumService evenNumService;

    @InjectMocks
    private EvenNumController controller;

    @Test
    void returnsServiceResponseForValidRequest() {
        EvenNumResult expected = new EvenNumResult(
                10,
                "EvenNumService",
                "simple",
                "simple",
                "Simple Loop",
                6,
                "MISS",
                "Computed fresh using Simple Loop",
                List.of(0, 2, 4, 6, 8, 10)
        );

        when(evenNumService.getEvenNumbers(10, "simple")).thenReturn(expected);

        EvenNumResult actual = controller.getEvenNumbers(10, "simple");

        assertEquals(expected, actual);
        verify(evenNumService).getEvenNumbers(10, "simple");
    }

    @Test
    void mapsIllegalArgumentExceptionToBadRequest() {
        when(evenNumService.getEvenNumbers(-1, "simple"))
                .thenThrow(new IllegalArgumentException("upTo must be greater than or equal to 0"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> controller.getEvenNumbers(-1, "simple"));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("400 BAD_REQUEST \"upTo must be greater than or equal to 0\"", ex.getMessage());
    }
}

