package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.integration;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JiraClientTest {

    private MockWebServer server;
    private JiraClient client;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        client = new JiraClient();
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    void parsesCurrentUserOnSuccess() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"accountId\":\"abc123\",\"displayName\":\"Ada Lovelace\","
                        + "\"emailAddress\":\"ada@example.com\",\"active\":true}"));

        CurrentUserDto me = client.getCurrentUser(server.url("/rest/api/3").toString(), "Basic dGVzdDp0ZXN0");

        assertEquals("abc123", me.accountId);
        assertEquals("Ada Lovelace", me.displayName);
        assertEquals("ada@example.com", me.emailAddress);
        assertTrue(me.active);
    }

    @Test
    void sendsTheGivenAuthorizationHeaderAndCorrectPath() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"accountId\":\"x\"}"));

        client.getCurrentUser(server.url("/rest/api/3").toString(), "Bearer test-token");

        RecordedRequest recorded = server.takeRequest();
        assertEquals("/rest/api/3/myself", recorded.getPath());
        assertEquals("Bearer test-token", recorded.getHeader("Authorization"));
        assertEquals("GET", recorded.getMethod());
    }

    @Test
    void mapsUnauthorizedToIOException() {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{\"message\":\"Unauthorized\"}"));

        IOException thrown = assertThrows(IOException.class,
                () -> client.getCurrentUser(server.url("/rest/api/3").toString(), "Basic bad"));

        assertTrue(thrown.getMessage().contains("401"));
    }

    @Test
    void mapsNotFoundToIOException() {
        server.enqueue(new MockResponse().setResponseCode(404).setBody("not found"));

        IOException thrown = assertThrows(IOException.class,
                () -> client.getCurrentUser(server.url("/rest/api/3").toString(), "Basic test"));

        assertTrue(thrown.getMessage().contains("404"));
        assertFalse(thrown.getMessage().isBlank());
    }
}
