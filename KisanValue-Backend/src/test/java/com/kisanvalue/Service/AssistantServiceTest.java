package com.kisanvalue.Service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssistantServiceTest {
    private final AssistantService service = new AssistantService();

    @Test
    void providesWeatherAdviceForRainQuestions() {
        var response = service.answer("Barish ke samay kya karna chahiye?");

        assertTrue(response.answer().contains("जल-निकासी"));
        assertEquals("rule-based-farming-guidance", response.source());
    }
}
