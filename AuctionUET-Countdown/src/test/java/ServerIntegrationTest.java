import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import client.ServerConnection;
import com.google.gson.JsonElement;
import dao.DataStore;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import manager.UserManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import server.ServerApp;

class ServerIntegrationTest {
  @TempDir Path dir;

  private static JsonElement call(ServerConnection c, String action, Map<String, String> params)
      throws Exception {
    return c.send(action, params).get(5, TimeUnit.SECONDS);
  }

  private static Map<String, String> account(String name, String role) {
    return Map.of(
        "username",
        name,
        "password",
        "123",
        "email",
        name + "@uet.vn",
        "fullName",
        name,
        "role",
        role);
  }

  @Test
  void socketFlowPermissionsRealtimeAndPersistence() throws Exception {
    Path data = dir.resolve("data.dat");
    try (ServerApp server = new ServerApp(0, data)) {
      server.start();
      try (ServerConnection seller = new ServerConnection("localhost", server.port());
          ServerConnection watcher = new ServerConnection("localhost", server.port())) {
        call(seller, "register", account("seller1", "SELLER"));
        call(seller, "register", account("bidder1", "BIDDER"));
        call(seller, "login", Map.of("username", "seller1", "password", "123"));
        call(watcher, "login", Map.of("username", "bidder1", "password", "123"));
        CountDownLatch notified = new CountDownLatch(1);
        watcher.setListeners(notified::countDown, () -> {});

        call(
            seller,
            "createItem",
            Map.of(
                "type",
                "ART",
                "name",
                "Tranh",
                "description",
                "Sơn dầu",
                "maker",
                "An",
                "number",
                "2020"));

        assertEquals(true, notified.await(5, TimeUnit.SECONDS));
        assertEquals(1, call(seller, "listItems", Map.of()).getAsJsonArray().size());
        assertThrows(ExecutionException.class, () -> call(watcher, "listUsers", Map.of()));
      }
    }
    UserManager.getInstance().restore(java.util.List.of());
    new DataStore(data).load();
    assertEquals("seller1", UserManager.getInstance().getUserByUsername("seller1").getUsername());
  }
}
