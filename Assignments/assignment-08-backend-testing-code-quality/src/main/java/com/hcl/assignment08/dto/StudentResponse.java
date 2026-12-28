package com.hcl.assignment08.dto;

import com.hcl.assignment08.model.Grade;

public record StudentResponse(Long id, String name, int marks, Grade grade) {
}
