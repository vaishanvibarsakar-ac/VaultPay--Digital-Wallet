package com.vaultpay.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class RegisterRequestValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void acceptsSixCharacterAlphanumericPasswordWithLettersAndDigits() {
        assertTrue(validator.validate(validRequest("abc123")).isEmpty());
    }

    @Test
    void rejectsPasswordsThatAreShortOrNotAlphanumeric() {
        assertFalse(validator.validate(validRequest("ab123")).isEmpty());
        assertFalse(validator.validate(validRequest("abcdef")).isEmpty());
        assertFalse(validator.validate(validRequest("abc12!")).isEmpty());
    }

    private RegisterRequest validRequest(String password) {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Test User");
        request.setEmail("test@example.com");
        request.setPhone("1234567890");
        request.setPassword(password);
        return request;
    }
}
