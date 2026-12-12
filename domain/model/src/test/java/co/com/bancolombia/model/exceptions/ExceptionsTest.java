package co.com.bancolombia.model.exceptions;

import co.com.bancolombia.model.enums.ErrorTypeEnum;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExceptionsTest {

    @Test
    void businessExceptionWithField() {
        BusinessException exception = new BusinessException(ExceptionCodeEnum.USR002, "documentNumber");

        assertEquals(ExceptionCodeEnum.USR002, exception.getCode());
        assertEquals("documentNumber", exception.getField());
        assertEquals(ExceptionCodeEnum.USR002.getDescription(), exception.getMessage());
    }

    @Test
    void businessExceptionWithoutField() {
        BusinessException exception = new BusinessException(ExceptionCodeEnum.USR001);

        assertEquals(ExceptionCodeEnum.USR001, exception.getCode());
        assertNull(exception.getField());
    }

    @Test
    void errorCreatesFailingMono() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> BusinessException.error(ExceptionCodeEnum.USR005).block());

        assertEquals(ExceptionCodeEnum.USR005, exception.getCode());
        assertNull(exception.getField());
    }

    @Test
    void errorWithFieldCreatesFailingMono() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> BusinessException.error(ExceptionCodeEnum.USR003, "email").block());

        assertEquals(ExceptionCodeEnum.USR003, exception.getCode());
        assertEquals("email", exception.getField());
    }

    @Test
    void fieldErrorMessageComesFromCode() {
        FieldError error = new FieldError("name", ExceptionCodeEnum.USR010);

        assertEquals("name", error.field());
        assertEquals(ExceptionCodeEnum.USR010.getDescription(), error.message());
    }

    @Test
    void validationExceptionKeepsErrorsAndUsesGen001() {
        List<FieldError> errors = List.of(new FieldError("email", ExceptionCodeEnum.USR007));

        ValidationException exception = new ValidationException(errors);

        assertEquals(errors, exception.getErrors());
        assertEquals(ExceptionCodeEnum.GEN001, exception.getCode());
    }

    @Test
    void exceptionCodeUsesItsNameAsCode() {
        assertEquals("USR001", ExceptionCodeEnum.USR001.getCode());
        assertEquals(ErrorTypeEnum.NOT_FOUND, ExceptionCodeEnum.USR001.getType());
    }
}
