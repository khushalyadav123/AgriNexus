package com.kisanvalue.controller;

import com.kisanvalue.Service.MandiService;
import com.kisanvalue.dto.MandiRatesResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mandi")
public class MandiController {
    private final MandiService mandiService;

    public MandiController(MandiService mandiService) {
        this.mandiService = mandiService;
    }

    @GetMapping("/rates")
    public MandiRatesResponse getRates(
            @RequestParam String crop,
            @RequestParam String state,
            @RequestParam String district) {
        return mandiService.findRates(crop, state, district);
    }
}
