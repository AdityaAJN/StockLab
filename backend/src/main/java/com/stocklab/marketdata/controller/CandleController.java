package com.stocklab.marketdata.controller;

import com.stocklab.marketdata.dto.CreateCandleRequest;
import com.stocklab.marketdata.dto.CsvImportResponse;
import com.stocklab.marketdata.entity.Candle;
import com.stocklab.marketdata.service.CandleService;
import com.stocklab.marketdata.service.CandleCsvImportService;
import com.stocklab.strategy.enums.Timeframe;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/market-data")
public class CandleController {

    private final CandleService candleService;
    private final CandleCsvImportService candleCsvImportService;

    public CandleController(CandleService candleService,
            CandleCsvImportService candleCsvImportService) {
        this.candleService = candleService;
        this.candleCsvImportService = candleCsvImportService;
    }

    @GetMapping("/candles")
    public ResponseEntity<List<Candle>> getCandles(
            @RequestParam String symbol,
            @RequestParam Timeframe timeframe,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {

        return ResponseEntity.ok(
                candleService.getCandles(
                        symbol, timeframe, startTime, endTime));
    }

    @PostMapping("/candles")
    public ResponseEntity<Candle> saveCandle(
            @RequestBody CreateCandleRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(candleService.saveCandle(request));
    }

    @PostMapping("/candles/import")
    public ResponseEntity<CsvImportResponse> importCandles(
            @RequestParam("file") MultipartFile file,
            @RequestParam("symbol") String symbol,
            @RequestParam("timeframe") Timeframe timeframe) {

        CsvImportResponse response =
                candleCsvImportService.importCsv(
                        file, symbol, timeframe);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }


}
