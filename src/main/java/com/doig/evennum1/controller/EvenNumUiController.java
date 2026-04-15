package com.doig.evennum1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EvenNumUiController {

    @GetMapping({"/", "/ui/evennum"})
    public String showUi() {
        return "evennum-ui";
    }
}

