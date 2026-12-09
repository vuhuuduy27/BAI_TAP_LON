package entityService;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorTest {

    @Test
    void validUsernameIsAccepted() {
        assertTrue(Validator.validateUsername("user_01"));
    }

    @Test
    void usernameTooShortIsRejected() {
        assertFalse(Validator.validateUsername("abc"));
    }

    @Test
    void usernameTooLongIsRejected() {
        assertFalse(Validator.validateUsername("a".repeat(21)));
    }

    @Test
    void usernameWithSpecialCharacterIsRejected() {
        assertFalse(Validator.validateUsername("user@01"));
    }

    @Test
    void nullUsernameIsRejected() {
        assertFalse(Validator.validateUsername(null));
    }

    @Test
    void validEmailIsAccepted() {
        assertTrue(Validator.validateEmail("someone@mail.com"));
    }

    @Test
    void emailWithoutAtSignIsRejected() {
        assertFalse(Validator.validateEmail("someone.mail.com"));
    }

    @Test
    void nullEmailIsRejected() {
        assertFalse(Validator.validateEmail(null));
    }

    @Test
    void validPasswordIsAccepted() {
        assertTrue(Validator.validatePassword("Passw0rd"));
    }

    @Test
    void passwordWithoutUppercaseIsRejected() {
        assertFalse(Validator.validatePassword("passw0rd"));
    }

    @Test
    void passwordWithoutDigitIsRejected() {
        assertFalse(Validator.validatePassword("Password"));
    }

    @Test
    void passwordTooShortIsRejected() {
        assertFalse(Validator.validatePassword("Pass1"));
    }

    @Test
    void nullPasswordIsRejected() {
        assertFalse(Validator.validatePassword(null));
    }
}
