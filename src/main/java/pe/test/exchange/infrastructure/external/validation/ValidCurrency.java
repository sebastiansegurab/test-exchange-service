package pe.test.exchange.infrastructure.external.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CurrencyValidator.class)
@Documented
public @interface ValidCurrency {
    String message() default "La moneda ingresada no es válida o no está soportada.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}