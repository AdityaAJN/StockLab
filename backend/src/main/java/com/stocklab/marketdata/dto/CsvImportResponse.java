package com.stocklab.marketdata.dto;

public class CsvImportResponse {

    private String symbol;
    private String timeframe;
    private int totalRows;
    private int importedRows;
    private int skippedDuplicates;

    public CsvImportResponse(String symbol, String timeframe,
            int totalRows, int importedRows, int skippedDuplicates) {
        this.symbol = symbol;
        this.timeframe = timeframe;
        this.totalRows = totalRows;
        this.importedRows = importedRows;
        this.skippedDuplicates = skippedDuplicates;
    }

    public String getSymbol() { return symbol; }
    public String getTimeframe() { return timeframe; }
    public int getTotalRows() { return totalRows; }
    public int getImportedRows() { return importedRows; }
    public int getSkippedDuplicates() { return skippedDuplicates; }
}
