package com.hcl.assignment10.strategy;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GradingStrategyTest {
    @Test
    void percentageStrategyCalculatesAverage() {
        GradingStrategy strategy = new PercentageGradingStrategy();
        assertEquals(80.0, strategy.calculate(List.of(70.0, 80.0, 90.0)));
    }

    @Test
    void weightedStrategyWeightsFinalExamAtSixtyPercent() {
        GradingStrategy strategy = new WeightedGradingStrategy();
        assertEquals(80.0, strategy.calculate(List.of(70.0, 90.0, 80.0)));
    }

    @Test
    void strategiesCanBeInterchangedWithSameInput() {
        List<Double> scores = List.of(70.0, 80.0);
        assertEquals(75.0, new PercentageGradingStrategy().calculate(scores));
        assertEquals(76.0, new WeightedGradingStrategy().calculate(scores));
    }
}
