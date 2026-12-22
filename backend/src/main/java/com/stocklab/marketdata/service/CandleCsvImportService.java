package com.stocklab.marketdata.service;

import com.stocklab.marketdata.dto.CsvImportResponse;
import com.stocklab.marketdata.entity.Candle;
import com.stocklab.marketdata.repository.CandleRepository;
import com.stocklab.strategy.enums.Timeframe;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

@Service
public class CandleCsvImportService {

    private final CandleRepository candleRepository;

    public CandleCsvImportService(CandleRepository candleRepository) {
        this.candleRepository = candleRepository;
    }

    @Transactional
    public CsvImportResponse importCsv(
            MultipartFile file, String symbol, Timeframe timeframe) {

        if (file == null || file.isEmpty())
            throw new IllegalArgumentException("CSV file is empty.");

        if (symbol == null || symbol.isBlank())
            throw new IllegalArgumentException("Symbol is required.");

        if (timeframe == null)
            throw new IllegalArgumentException("Timeframe is required.");

        symbol = symbol.trim().toUpperCase(Locale.ROOT);

        int totalRows = 0;
        int importedRows = 0;
        int skippedDuplicates = 0;

        ArrayList<Candle> candlesToSave = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .get();

        try (
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream(),
                            StandardCharsets.UTF_8));
            CSVParser parser = format.parse(reader)
        ) {
            Map<String, Integer> headers = parser.getHeaderMap();

            requireHeader(headers, "Date");
            requireHeader(headers, "Open");
            requireHeader(headers, "High");
            requireHeader(headers, "Low");
            requireHeader(headers, "Close");
            requireHeader(headers, "Volume");

            for (CSVRecord record : parser) {
                totalRows++;

                try {
                    LocalDateTime candleTime =
                            parseCandleTime(record.get("Date"));

                    BigDecimal open = parsePrice(record.get("Open"));
                    BigDecimal high = parsePrice(record.get("High"));
                    BigDecimal low = parsePrice(record.get("Low"));
                    BigDecimal close = parsePrice(record.get("Close"));

                    long volume = Long.parseLong(
                            record.get("Volume").trim());

                    validateCandle(open, high, low, close, volume);

                    if (candleRepository
                            .existsBySymbolAndTimeframeAndCandleTime(
                                    symbol, timeframe, candleTime)) {
                        skippedDuplicates++;
                        continue;
                    }

                    Candle candle = new Candle();
                    candle.setSymbol(symbol);
                    candle.setTimeframe(timeframe);
                    candle.setCandleTime(candleTime);
                    candle.setOpen(open);
                    candle.setHigh(high);
                    candle.setLow(low);
                    candle.setClose(close);
                    candle.setVolume(volume);

                    candlesToSave.add(candle);
                    importedRows++;

                } catch (Exception exception) {
                    throw new IllegalArgumentException(
                            "Invalid CSV data at row "
                            + (record.getRecordNumber() + 1)
                            + ": " + exception.getMessage(), exception);
                }
            }

            if (totalRows == 0)
                throw new IllegalArgumentException(
                        "CSV contains no data rows.");

            candleRepository.saveAll(candlesToSave);

            return new CsvImportResponse(symbol, timeframe.name(),
                    totalRows, importedRows, skippedDuplicates);

        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Unable to read CSV file.", exception);
        }
    }

    private void requireHeader(Map<String, Integer> headers,
            String requiredHeader) {
        boolean found = headers.keySet().stream()
                .anyMatch(header ->
                        header.trim().equalsIgnoreCase(requiredHeader));

        if (!found)
            throw new IllegalArgumentException(
                    "Missing required CSV column: " + requiredHeader);
    }

    private BigDecimal parsePrice(String value) {
        BigDecimal price = new BigDecimal(value.trim());

        if (price.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException(
                    "Prices must be greater than zero.");

        return price;
    }

    private LocalDateTime parseCandleTime(String value) {
        String date = value.trim();

        try {
            return LocalDateTime.parse(date);
        } catch (DateTimeParseException ignored) {}

        String[] dateTimePatterns = {
                "yyyy-MM-dd HH:mm:ss",
                "dd-MM-yyyy HH:mm:ss",
                "dd/MM/yyyy HH:mm:ss"
        };

        for (String pattern : dateTimePatterns) {
            try {
                return LocalDateTime.parse(date,
                        DateTimeFormatter.ofPattern(pattern));
            } catch (DateTimeParseException ignored) {}
        }

        String[] datePatterns = {
                "yyyy-MM-dd", "dd-MM-yyyy", "dd/MM/yyyy"
        };

        for (String pattern : datePatterns) {
            try {
                return LocalDate.parse(date,
                        DateTimeFormatter.ofPattern(pattern))
                        .atStartOfDay();
            } catch (DateTimeParseException ignored) {}
        }

        throw new IllegalArgumentException(
                "Unsupported Date format: " + date);
    }

    private void validateCandle(BigDecimal open, BigDecimal high,
            BigDecimal low, BigDecimal close, long volume) {

        if (volume < 0)
            throw new IllegalArgumentException(
                    "Volume cannot be negative.");

        if (high.compareTo(low) < 0
                || high.compareTo(open) < 0
                || high.compareTo(close) < 0
                || low.compareTo(open) > 0
                || low.compareTo(close) > 0) {
            throw new IllegalArgumentException("Invalid OHLC values.");
        }
    }
}
