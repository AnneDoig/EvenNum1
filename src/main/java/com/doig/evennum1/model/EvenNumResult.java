package com.doig.evennum1.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JacksonXmlRootElement(localName = "EvenNumResult")
public class EvenNumResult {

    private int upTo;

    private String source;

    private String requestedAlgorithm;

    private String resolvedAlgorithm;

    private String algorithmDisplay;

    private int evenCount;

    private String cacheStatus;

    private String cacheDetail;

    @JacksonXmlElementWrapper(localName = "evenNumbers")
    @JacksonXmlProperty(localName = "evenNumber")
    private List<Integer> evenNumbers = new ArrayList<>();

}
