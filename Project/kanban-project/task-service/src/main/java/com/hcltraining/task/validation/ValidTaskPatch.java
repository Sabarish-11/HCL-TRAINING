package com.hcltraining.task.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Documented
@Constraint(validatedBy = TaskPatchValidator.class)
@Target(TYPE)
@Retention(RUNTIME)
public @interface ValidTaskPatch {
    String message() default "PATCH must include at least one editable task field";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
