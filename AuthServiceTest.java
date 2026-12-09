package entityService;

import entity.Role;
import entity.User;
import exception.AuthenticationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private static final String PASSWORD = "Passw0rd";

    private AuthService authService;
    private final List<String> createdUsernames = new ArrayList<>();

    @BeforeEach
    void setUp() {
        authService = new AuthService();
    }

    // UserManager là singleton lưu trong bộ nhớ, phải dọn user sau mỗi test
    @AfterEach
    void cleanUp() {
        UserManager manager = UserManager.getInstance();
        for (String username : createdUsernames) {
            User user = manager.getUserByUsername(username);
            if (user != null) {
                manager.remove(user.getId());
            }
        }
        createdUsernames.clear();
    }

    private boolean registerAndTrack(String username, Role role) {
        createdUsernames.add(username);
        return authService.register(username, PASSWORD,
                username + "@mail.com", "Test User", role);
    }

    @Test
    void registerValidBidderSucceeds() {
        assertTrue(registerAndTrack("bidder_t01", Role.BIDDER));
    }

    @Test
    void registerValidSellerSucceeds() {
        assertTrue(registerAndTrack("seller_t01", Role.SELLER));
    }

    @Test
    void registerAdminIsNotAllowed() {
        assertFalse(registerAndTrack("admin_t01", Role.ADMIN));
    }

    @Test
    void registerDuplicateUsernameFails() {
        assertTrue(registerAndTrack("dup_t01", Role.BIDDER));
        assertFalse(registerAndTrack("dup_t01", Role.BIDDER));
    }

    @Test
    void registerWeakPasswordFails() {
        createdUsernames.add("weak_t01");
        assertFalse(authService.register("weak_t01", "abc",
                "weak_t01@mail.com", "Test User", Role.BIDDER));
    }

    @Test
    void loginWithCorrectCredentialsReturnsUser() {
        registerAndTrack("login_t01", Role.BIDDER);
        User user = authService.login("login_t01", PASSWORD);
        assertNotNull(user);
        assertEquals(Role.BIDDER, user.getRole());
    }

    @Test
    void loginWithWrongPasswordReturnsNull() {
        registerAndTrack("login_t02", Role.BIDDER);
        assertNull(authService.login("login_t02", "Wrong123"));
    }

    @Test
    void loginWithUnknownUserReturnsNull() {
        assertNull(authService.login("nobody_t01", PASSWORD));
    }

    @Test
    void loginOrThrowWithWrongPasswordThrows() {
        registerAndTrack("login_t03", Role.BIDDER);
        assertThrows(AuthenticationException.class,
                () -> authService.loginOrThrow("login_t03", "Wrong123"));
    }

    @Test
    void loginOrThrowWithCorrectCredentialsReturnsUser() {
        registerAndTrack("login_t04", Role.SELLER);
        User user = authService.loginOrThrow("login_t04", PASSWORD);
        assertEquals(Role.SELLER, user.getRole());
    }
}
