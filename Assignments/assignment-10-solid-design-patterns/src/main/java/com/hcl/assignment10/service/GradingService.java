package com.hcl.assignment10.service;

import com.hcl.assignment10.dto.GradeRequest;
import com.hcl.assignment10.dto.GradeResponse;
import com.hcl.assignment10.factory.GradingStrategyFactory;
import com.hcl.assignment10.strategy.GradingStrategy;
import org.springframework.stereotype.Service;

@Service
public class GradingService {
    private final GradingStrategy defaultStrategy;
    private final GradingStrategyFactory factory;

    public GradingService(GradingStrategy defaultStrategy, GradingStrategyFactory factory) {
        this.defaultStrategy = defaultStrategy;
        this.factory = factory;
    }

    public GradeResponse calculate(GradeRequest request) {
        GradingStrategy strategy = request.strategy() == null || request.strategy().isBlank()
                ? defaultStrategy
                : factory.create(request.strategy());
        double result = round(strategy.calculate(request.scores()));
        return new GradeResponse(request.studentName(), strategy.name(), result, letterGrade(result));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private String letterGrade(double result) {
        if (result >= 75) return "DISTINCTION";
        if (result >= 50) return "PASS";
        return "FAIL";
    }
}
