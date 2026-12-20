CREATE TABLE strategies (
    id UUID PRIMARY KEY,

    name VARCHAR(100) NOT NULL,

    description TEXT,

    symbol VARCHAR(30) NOT NULL,

    timeframe VARCHAR(20) NOT NULL,

    strategy_type VARCHAR(20) NOT NULL,

    configuration JSONB NOT NULL DEFAULT '{}'::jsonb,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_strategy_type
        CHECK (strategy_type IN ('VISUAL', 'CODE')),

    CONSTRAINT chk_strategy_name
        CHECK (LENGTH(TRIM(name)) > 0),

    CONSTRAINT chk_strategy_symbol
        CHECK (LENGTH(TRIM(symbol)) > 0)
);

CREATE INDEX idx_strategies_symbol
ON strategies(symbol);

CREATE INDEX idx_strategies_created_at
ON strategies(created_at);
