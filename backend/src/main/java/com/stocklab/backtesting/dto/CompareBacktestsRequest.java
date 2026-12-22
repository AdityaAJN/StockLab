package com.stocklab.backtesting.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CompareBacktestsRequest(

        @NotEmpty
        @Size(min = 2, max = 5)
        List<@NotNull @Valid BacktestRequest> backtests

) {}
