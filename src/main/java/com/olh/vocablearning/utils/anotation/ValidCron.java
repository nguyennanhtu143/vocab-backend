package com.olh.vocablearning.utils.anotation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import org.quartz.CronExpression;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidCron.CronValidator.class)
public @interface ValidCron {
  String message() default "Invalid cron expression";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  class CronValidator implements ConstraintValidator<ValidCron, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
      return value == null || CronExpression.isValidExpression(value);
    }
  }
}
