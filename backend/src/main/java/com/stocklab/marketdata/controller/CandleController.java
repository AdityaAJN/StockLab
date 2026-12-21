
package com.stocklab.marketdata.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stocklab.marketdata.dto.CreateCandleRequest;
import com.stocklab.marketdata.entity.Candle;
import com.stocklab.marketdata.service.CandleService;
import com.stocklab.strategy.enums.Timeframe;

@RestController
@RequestMapping("/api/market-data")
public class CandleController {

    private final CandleService candleService;

    public CandleController(CandleService candleService) {
        this.candleService = candleService;
    }

    @GetMapping("/candles")
    public ResponseEntity<List<Candle>> getCandles(
            @RequestParam String symbol,
            @RequestParam Timeframe timeframe,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTime,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endTime) {

        List<Candle> candles = candleService.getCandles(
                symbol,
                timeframe,
                startTime,
                endTime
        );

        return ResponseEntity.ok(candles);
    }

    @PostMapping("/candles")
    public ResponseEntity<Candle> createCandle(
            @RequestBody CreateCandleRequest request) {

        Candle savedCandle = candleService.saveCandle(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedCandle);
    }
}
