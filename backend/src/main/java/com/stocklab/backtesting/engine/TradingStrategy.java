
package com.stocklab.backtesting.engine;

import com.stocklab.backtesting.enums.SignalType;
import com.stocklab.backtesting.model.Candle;

import java.util.List;

public interface TradingStrategy {

    SignalType generateSignal(List<Candle> candles, int currentIndex);

}
