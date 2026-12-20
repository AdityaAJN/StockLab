package com.stocklab.strategy.service;

import com.stocklab.strategy.dto.CreateStrategyRequest;
import com.stocklab.strategy.dto.StrategyResponse;
import com.stocklab.strategy.entity.Strategy;
import com.stocklab.strategy.repository.StrategyRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class StrategyService {

    private final StrategyRepository strategyRepository;

    public StrategyService(StrategyRepository strategyRepository) {
        this.strategyRepository = strategyRepository;
    }

    // Create Strategy
    public StrategyResponse createStrategy(CreateStrategyRequest request) {

        Strategy strategy = new Strategy();

        strategy.setName(request.name().trim());
        strategy.setDescription(request.description());
        strategy.setSymbol(request.symbol().trim().toUpperCase());
        strategy.setTimeframe(request.timeframe());
        strategy.setStrategyType(request.strategyType());

        strategy.setConfiguration(
                request.configuration() != null
                        ? request.configuration()
                        : new HashMap<>()
        );

        Strategy savedStrategy = strategyRepository.save(strategy);

        return mapToResponse(savedStrategy);
    }

    // Get All Strategies
    @Transactional(readOnly = true)
    public List<StrategyResponse> getAllStrategies() {

        return strategyRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Strategy By ID
    @Transactional(readOnly = true)
    public StrategyResponse getStrategyById(UUID id) {

        Strategy strategy = strategyRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Strategy not found with ID: " + id));

        return mapToResponse(strategy);
    }

    // Update Strategy
    public StrategyResponse updateStrategy(
            UUID id,
            CreateStrategyRequest request) {

        Strategy strategy = strategyRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Strategy not found with ID: " + id));

        strategy.setName(request.name().trim());
        strategy.setDescription(request.description());
        strategy.setSymbol(request.symbol().trim().toUpperCase());
        strategy.setTimeframe(request.timeframe());
        strategy.setStrategyType(request.strategyType());

        strategy.setConfiguration(
                request.configuration() != null
                        ? request.configuration()
                        : new HashMap<>()
        );

        Strategy updatedStrategy = strategyRepository.save(strategy);

        return mapToResponse(updatedStrategy);
    }

    // Delete Strategy
    public void deleteStrategy(UUID id) {

        Strategy strategy = strategyRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Strategy not found with ID: " + id));

        strategyRepository.delete(strategy);
    }

    // Convert Entity to Response DTO
    private StrategyResponse mapToResponse(Strategy strategy) {

        return new StrategyResponse(
                strategy.getId(),
                strategy.getName(),
                strategy.getDescription(),
                strategy.getSymbol(),
                strategy.getTimeframe(),
                strategy.getStrategyType(),
                strategy.getConfiguration(),
                strategy.getCreatedAt(),
                strategy.getUpdatedAt()
        );
    }
}
