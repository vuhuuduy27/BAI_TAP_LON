package entityService;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class PasswordHasherTest {

    @Test
    void sameInputGivesSameHash() {
        assertEquals(
                PasswordHasher.hashPassword("Passw0rd"),
                PasswordHasher.hashPassword("Passw0rd"));
    }

    @Test
    void differentInputGivesDifferentHash() {
        assertNotEquals(
                PasswordHasher.hashPassword("Passw0rd"),
                PasswordHasher.hashPassword("Passw0rd!"));
    }

    @Test
    void hashIsSha256HexLength() {
        assertEquals(64, PasswordHasher.hashPassword("Passw0rd").length());
    }

    @Test
    void hashIsNotPlainText() {
        assertNotEquals("Passw0rd", PasswordHasher.hashPassword("Passw0rd"));
    }
}
