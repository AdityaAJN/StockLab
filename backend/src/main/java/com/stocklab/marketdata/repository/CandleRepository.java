
package com.stocklab.marketdata.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.stocklab.marketdata.entity.Candle;
import com.stocklab.strategy.enums.Timeframe;

@Repository
public interface CandleRepository extends JpaRepository<Candle, UUID> {

    List<Candle> findBySymbolAndTimeframeAndCandleTimeBetweenOrderByCandleTimeAsc(
        String symbol,
        Timeframe timeframe,
        LocalDateTime startTime,
        LocalDateTime endTime
    );

    boolean existsBySymbolAndTimeframeAndCandleTime(
        String symbol,
        Timeframe timeframe,
        LocalDateTime candleTime
    );
}
