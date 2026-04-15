package com.doig.evennum1.controller;

import com.doig.evennum1.model.EvenNumResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvenNumControllerContentNegotiationTest {

    @Test
    void serializesEvenCountInJson() throws Exception {
        EvenNumResult result = new EvenNumResult(
                10, "EvenNumService", "simple", "simple", "Simple Loop",
                6, "MISS", "Computed fresh using Simple Loop",
                List.of(0, 2, 4, 6, 8, 10)
        );

        String json = new ObjectMapper().writeValueAsString(result);
        assertTrue(json.contains("\"evenCount\":6"));
        assertTrue(json.contains("\"cacheStatus\":\"MISS\""));
    }

    @Test
    void serializesEvenCountInXml() throws Exception {
        EvenNumResult result = new EvenNumResult(
                10, "EvenNumService", "simple", "simple", "Simple Loop",
                6, "MISS", "Computed fresh using Simple Loop",
                List.of(0, 2, 4, 6, 8, 10)
        );

        String xml = new XmlMapper().writeValueAsString(result);
        assertTrue(xml.contains("<evenCount>6</evenCount>"));
        assertTrue(xml.contains("<cacheStatus>MISS</cacheStatus>"));
    }

    @Test
    void controllerProducesJsonFirstThenXml() throws NoSuchMethodException {
        var method = EvenNumController.class.getMethod("getEvenNumbers", int.class, String.class);
        var getMapping = method.getAnnotation(org.springframework.web.bind.annotation.GetMapping.class);

        assertEquals(MediaType.APPLICATION_JSON_VALUE, getMapping.produces()[0]);
        assertEquals(MediaType.APPLICATION_XML_VALUE, getMapping.produces()[1]);
    }
}

