package com.hcl.assignment10.controller;

import com.hcl.assignment10.dto.GradeRequest;
import com.hcl.assignment10.dto.GradeResponse;
import com.hcl.assignment10.service.GradingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grades")
public class GradeController {
    private final GradingService gradingService;

    public GradeController(GradingService gradingService) {
        this.gradingService = gradingService;
    }

    @PostMapping
    public GradeResponse calculate(@Valid @RequestBody GradeRequest request) {
        return gradingService.calculate(request);
    }
}
