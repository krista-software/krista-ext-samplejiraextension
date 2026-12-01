package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.integration;

import com.google.gson.Gson;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.jvnet.hk2.annotations.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Framework-free HTTP layer for Jira Cloud's REST API v3 — kept free of any Krista/Atlassian-SDK
 * types so it is fully unit-testable with okhttp MockWebServer. Credential resolution (which auth
 * mode is active, which base URL/header to send) is SDK-coupled and lives one layer up, in
 * JiraConnectionVerifier; this class only knows how to make the already-resolved call.
 */
@Service
public class JiraClient {

    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();

    private static final Gson GSON = new Gson();

    /**
     * Calls GET {@code <baseUrl>/myself} with the given pre-resolved Authorization header value
     * (either a Basic header or a Bearer token) and parses the current-user response.
     *
     * @throws IOException on a non-2xx response or a transport failure.
     */
    public CurrentUserDto getCurrentUser(String baseUrl, String authorizationHeader) throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + "/myself")
                .header("Authorization", authorizationHeader)
                .header("Accept", "application/json")
                .get()
                .build();
        try (Response response = HTTP.newCall(request).execute()) {
            ResponseBody body = response.body();
            String bodyText = body == null ? "" : body.string();
            if (!response.isSuccessful()) {
                throw new IOException("Jira responded " + response.code() + " for GET " + baseUrl
                        + "/myself: " + truncate(bodyText));
            }
            return GSON.fromJson(bodyText, CurrentUserDto.class);
        }
    }

    private static String truncate(String text) {
        if (text == null) {
            return "";
        }
        return text.length() <= 300 ? text : text.substring(0, 300) + "...";
    }
}
