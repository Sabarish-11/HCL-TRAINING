package com.hcltraining.task.validation;

import com.hcltraining.task.dto.TaskUpdateRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public final class TaskPatchValidator implements ConstraintValidator<ValidTaskPatch, TaskUpdateRequest> {
    @Override
    public boolean isValid(TaskUpdateRequest request, ConstraintValidatorContext context) {
        if (request == null) return true;

        // This matches the existing TaskService invariant: a general PATCH
        // needs at least one editable task property, excluding the version token.
        boolean hasEditableField = request.title() != null
                || request.description() != null
                || request.status() != null
                || request.priority() != null;
        if (hasEditableField) return true;

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("request")
                .addConstraintViolation();
        return false;
    }
}
