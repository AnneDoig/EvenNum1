package com.doig.evennum1.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EvenNumUiControllerTest {

    @Test
    void returnsTemplateNameForUiPage() {
        EvenNumUiController controller = new EvenNumUiController();

        assertEquals("evennum-ui", controller.showUi());
    }
}

