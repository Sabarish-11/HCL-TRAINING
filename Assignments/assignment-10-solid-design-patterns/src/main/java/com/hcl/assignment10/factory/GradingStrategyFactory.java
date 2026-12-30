package com.hcl.assignment10.factory;

import com.hcl.assignment10.strategy.GradingStrategy;
import com.hcl.assignment10.strategy.PercentageGradingStrategy;
import com.hcl.assignment10.strategy.WeightedGradingStrategy;
import org.springframework.stereotype.Component;

@Component
public class GradingStrategyFactory {
    public GradingStrategy create(String strategyName) {
        if ("WEIGHTED".equalsIgnoreCase(strategyName)) {
            return new WeightedGradingStrategy();
        }
        if ("PERCENTAGE".equalsIgnoreCase(strategyName)) {
            return new PercentageGradingStrategy();
        }
        throw new IllegalArgumentException("Unknown grading strategy: " + strategyName);
    }
}
