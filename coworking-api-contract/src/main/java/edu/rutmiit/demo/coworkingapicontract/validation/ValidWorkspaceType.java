package edu.rutmiit.demo.coworkingapicontract.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = WorkspaceTypeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidWorkspaceType {
    String message() default "Недопустимый тип пространства. Допустимые значения: DESK, MEETING_ROOM, PRIVATE_OFFICE, EVENT_HALL";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
