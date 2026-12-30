package com.hcl.assignment10.strategy;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WeightedGradingStrategy implements GradingStrategy {
    @Override
    public double calculate(List<Double> scores) {
        if (scores == null || scores.isEmpty()) {
            throw new IllegalArgumentException("At least one score is required");
        }
        if (scores.stream().anyMatch(score -> score == null || score < 0 || score > 100)) {
            throw new IllegalArgumentException("Scores must be between 0 and 100");
        }
        if (scores.size() == 1) {
            return scores.get(0);
        }
        double courseworkAverage = scores.subList(0, scores.size() - 1)
                .stream().mapToDouble(Double::doubleValue).average().orElseThrow();
        double finalExam = scores.get(scores.size() - 1);
        return (courseworkAverage * 0.40) + (finalExam * 0.60);
    }

    @Override
    public String name() {
        return "WEIGHTED";
    }
}
