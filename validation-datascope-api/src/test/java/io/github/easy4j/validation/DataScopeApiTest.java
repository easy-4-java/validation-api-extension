package io.github.easy4j.validation;

import io.github.easy4j.validation.constraints.RequiresDataPermissions;
import io.github.easy4j.validation.constraintvalidators.RequiresDataPermissionsValidator;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataScopeApiTest {

    @RequiresDataPermissions(dataType = "order")
    private String order;

    @Test
    void delegatesToTheProviderWithoutTheRegularExpressionEngine() throws NoSuchFieldException {
        RequiresDataPermissions annotation = getClass().getDeclaredField("order")
                .getAnnotation(RequiresDataPermissions.class);
        RequiresDataPermissionsValidator validator = new RequiresDataPermissionsValidator(
                (type, value) -> "order".equals(type) && "owned".equals(value));
        validator.initialize(annotation);
        assertTrue(validator.isValid("owned", null));
        assertFalse(validator.isValid("other", null));
        assertFalse(validator.isValid(null, null));
        assertThrows(ClassNotFoundException.class, () -> Class.forName("org.apache.oro.text.regex.Perl5Compiler"));
    }

    @Test
    void missingProviderMustNotAuthorizeAccess() {
        RequiresDataPermissionsValidator validator = new RequiresDataPermissionsValidator();
        assertThrows(ValidationException.class, () -> validator.isValid("owned", null));
        assertThrows(ValidationException.class, () -> validator.isValid(null, null));
    }
}
