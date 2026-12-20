package com.stocklab.strategy.controller;

import com.stocklab.strategy.dto.CreateStrategyRequest;
import com.stocklab.strategy.dto.StrategyResponse;
import com.stocklab.strategy.service.StrategyService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/strategies")
public class StrategyController {

    private final StrategyService strategyService;

    public StrategyController(StrategyService strategyService) {
        this.strategyService = strategyService;
    }

    // Create Strategy
    @PostMapping
    public ResponseEntity<StrategyResponse> createStrategy(
            @Valid @RequestBody CreateStrategyRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(strategyService.createStrategy(request));
    }

    // Get All Strategies
    @GetMapping
    public ResponseEntity<List<StrategyResponse>> getAllStrategies() {

        return ResponseEntity.ok(strategyService.getAllStrategies());
    }

    // Get Strategy By ID
    @GetMapping("/{id}")
    public ResponseEntity<StrategyResponse> getStrategyById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(strategyService.getStrategyById(id));
    }

    // Update Strategy
    @PutMapping("/{id}")
    public ResponseEntity<StrategyResponse> updateStrategy(
            @PathVariable UUID id,
            @Valid @RequestBody CreateStrategyRequest request) {

        return ResponseEntity.ok(
                strategyService.updateStrategy(id, request)
        );
    }

    // Delete Strategy
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStrategy(
            @PathVariable UUID id) {

        strategyService.deleteStrategy(id);

        return ResponseEntity.noContent().build();
    }
}
