
CREATE TABLE market_candles (
    id UUID PRIMARY KEY,

    symbol VARCHAR(30) NOT NULL,

    timeframe VARCHAR(20) NOT NULL,

    candle_time TIMESTAMP NOT NULL,

    open NUMERIC(19,6) NOT NULL,
    high NUMERIC(19,6) NOT NULL,
    low NUMERIC(19,6) NOT NULL,
    close NUMERIC(19,6) NOT NULL,

    volume BIGINT NOT NULL,

    CONSTRAINT uk_candle_symbol_timeframe_time
        UNIQUE (symbol, timeframe, candle_time),

    CONSTRAINT chk_candle_prices
        CHECK (
            high >= low
            AND high >= open
            AND high >= close
            AND low <= open
            AND low <= close
        ),

    CONSTRAINT chk_candle_volume
        CHECK (volume >= 0)
);

CREATE INDEX idx_candle_symbol_time
ON market_candles (symbol, candle_time);
