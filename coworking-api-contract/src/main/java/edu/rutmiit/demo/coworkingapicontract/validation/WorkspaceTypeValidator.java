package edu.rutmiit.demo.coworkingapicontract.validation;

import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class WorkspaceTypeValidator implements ConstraintValidator<ValidWorkspaceType, WorkspaceType> {
    @Override
    public boolean isValid(WorkspaceType value, ConstraintValidatorContext context) {

        return value != null;
    }
}
