package com.lucas.rodrigues.cunha.transaction_api.dto;

import java.util.DoubleSummaryStatistics;

public record StatisticsResponse(
    Long count,
    Double sum,
    Double avg,
    Double min,
    Double max
) {
    public static StatisticsResponse from(DoubleSummaryStatistics statistics) {
        if (statistics.getCount() == 0) {
            return new StatisticsResponse(0L, 0.0, 0.0, 0.0, 0.0);
        }

        return new StatisticsResponse(
            statistics.getCount(),
            statistics.getSum(),
            statistics.getAverage(),
            statistics.getMin(),
            statistics.getMax()
        );
    }
}