package com.hcl.assignment10.strategy;

import java.util.List;

public interface GradingStrategy {
    double calculate(List<Double> scores);
    String name();
}
