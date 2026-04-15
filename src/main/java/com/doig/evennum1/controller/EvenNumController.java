package com.doig.evennum1.controller;

import com.doig.evennum1.model.EvenNumResult;
import com.doig.evennum1.service.EvenNumService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/evennum")
public class EvenNumController {

    private final EvenNumService evenNumService;

    public EvenNumController(EvenNumService evenNumService) {this.evenNumService = evenNumService;}
    @GetMapping(value = "/evenNumbers",
    produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
        public EvenNumResult getEvenNumbers(@RequestParam int upTo,
                                            @RequestParam(defaultValue = "auto") String algorithm)
    {
        try{
            return evenNumService.getEvenNumbers(upTo, algorithm);
        } catch (IllegalArgumentException ex){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        }
    }
}
