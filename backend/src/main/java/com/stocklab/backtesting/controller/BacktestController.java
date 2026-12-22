package com.stocklab.backtesting.controller;

import com.stocklab.backtesting.dto.BacktestRequest;
import com.stocklab.backtesting.dto.CompareBacktestsRequest;
import com.stocklab.backtesting.dto.BacktestComparisonResult;
import com.stocklab.backtesting.model.BacktestResult;
import com.stocklab.backtesting.service.BacktestService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/backtests")
public class BacktestController {

    private final BacktestService backtestService;

    public BacktestController(BacktestService backtestService) {
        this.backtestService = backtestService;
    }

    @PostMapping("/run")
    @ResponseStatus(HttpStatus.OK)
    public BacktestResult runBacktest(
            @Valid @RequestBody BacktestRequest request) {

        return backtestService.runBacktest(request);
    }

    @PostMapping("/compare")
    @ResponseStatus(HttpStatus.OK)
    public List<BacktestComparisonResult> compareBacktests(
            @Valid @RequestBody CompareBacktestsRequest request) {

        return backtestService.compareBacktests(request);
    }
}
