package com.outsera.challenge.controller;

import com.outsera.challenge.dto.ProducerIntervalResponse;
import com.outsera.challenge.service.ProducerIntervalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/movies/producers")
public class ProducerIntervalController {

    private final ProducerIntervalService service;

    public ProducerIntervalController(ProducerIntervalService service) {
        this.service = service;
    }

    @GetMapping("/award-intervals")
    public ResponseEntity<ProducerIntervalResponse> getAwardIntervals() {
        return ResponseEntity.ok(service.calculate());
    }
}