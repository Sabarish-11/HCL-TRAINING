package com.hcl.assignment10.strategy;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Primary
public class PercentageGradingStrategy implements GradingStrategy {
    @Override
    public double calculate(List<Double> scores) {
        validate(scores);
        return scores.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
    }

    @Override
    public String name() {
        return "PERCENTAGE";
    }

    private void validate(List<Double> scores) {
        if (scores == null || scores.isEmpty()) {
            throw new IllegalArgumentException("At least one score is required");
        }
        if (scores.stream().anyMatch(score -> score == null || score < 0 || score > 100)) {
            throw new IllegalArgumentException("Scores must be between 0 and 100");
        }
    }
}
