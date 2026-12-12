package co.com.bancolombia.usecase.validations;

import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.FieldError;
import co.com.bancolombia.model.exceptions.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FieldValidatorTest {

    private static final Pattern DIGITS = Pattern.compile("^\\d+$");

    /** Ejecuta validate() y devuelve los errores (lista vacía si no hubo). */
    private List<FieldError> errorsOf(FieldValidator validator) {
        try {
            validator.validate().block();
            return List.of();
        } catch (ValidationException e) {
            return e.getErrors();
        }
    }

    @Test
    void validateIsEmptyWhenThereAreNoErrors() {
        assertNull(new FieldValidator().validate().block());
    }

    @Test
    void requiredRejectsNullBlankAndAcceptsValues() {
        List<FieldError> errors = errorsOf(new FieldValidator()
                .required("nullField", null)
                .required("blankField", "   ")
                .required("textField", "ok")
                .required("objectField", 5));

        assertEquals(List.of(
                new FieldError("nullField", ExceptionCodeEnum.USR010),
                new FieldError("blankField", ExceptionCodeEnum.USR010)), errors);
    }

    @Test
    void maxLengthChecksOnlyPresentValues() {
        List<FieldError> errors = errorsOf(new FieldValidator()
                .maxLength("nullField", null, 3)
                .maxLength("blankField", " ", 3)
                .maxLength("okField", "abc", 3)
                .maxLength("longField", "abcd", 3));

        assertEquals(List.of(new FieldError("longField", ExceptionCodeEnum.USR011)), errors);
    }

    @Test
    void maxLengthSkipsFieldWithPreviousError() {
        List<FieldError> errors = errorsOf(new FieldValidator()
                .isTrue("field", false, ExceptionCodeEnum.USR012)
                .maxLength("field", "abcd", 3));

        assertEquals(List.of(new FieldError("field", ExceptionCodeEnum.USR012)), errors);
    }

    @Test
    void matchesValidatesPatternOnlyWhenItCan() {
        List<FieldError> errors = errorsOf(new FieldValidator()
                .matches("nullField", null, DIGITS, ExceptionCodeEnum.USR009)
                .matches("okField", " 123 ", DIGITS, ExceptionCodeEnum.USR009)
                .matches("badField", "12a", DIGITS, ExceptionCodeEnum.USR009));

        assertEquals(List.of(new FieldError("badField", ExceptionCodeEnum.USR009)), errors);
    }

    @Test
    void matchesSkipsFieldWithPreviousError() {
        List<FieldError> errors = errorsOf(new FieldValidator()
                .required("field", "")
                .matches("field", "abc", DIGITS, ExceptionCodeEnum.USR009));

        assertEquals(List.of(new FieldError("field", ExceptionCodeEnum.USR010)), errors);
    }

    @Test
    void isTrueAddsErrorOnlyWhenConditionFailsAndFieldHasNoError() {
        List<FieldError> errors = errorsOf(new FieldValidator()
                .isTrue("okField", true, ExceptionCodeEnum.USR012)
                .isTrue("badField", false, ExceptionCodeEnum.USR012)
                .isTrue("badField", false, ExceptionCodeEnum.USR004));

        assertEquals(List.of(new FieldError("badField", ExceptionCodeEnum.USR012)), errors);
    }

    @Test
    void validateFailsWithValidationException() {
        FieldValidator validator = new FieldValidator().required("name", null);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validate().block());

        assertEquals(ExceptionCodeEnum.GEN001, exception.getCode());
    }
}
