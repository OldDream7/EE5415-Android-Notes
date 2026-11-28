package com.example.bmiassignment02;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import javax.net.ssl.HttpsURLConnection;


final class DeepSeekClient {
    private static final String ENDPOINT = "https://api.deepseek.com/chat/completions";

    private static final String MODEL = "deepseek-flash";
    private static final int MAX_RESPONSE_BYTES = 128 * 1024;

    private DeepSeekClient() {}

    static String fetchAdvice(String summary, boolean chinese, String key)
            throws IOException, JSONException {
        HttpsURLConnection connection = (HttpsURLConnection) new URL(ENDPOINT).openConnection();
        return request(connection, summary, chinese, key);
    }

    static String request(
            HttpURLConnection connection,
            String summary,
            boolean chinese,
            String key)
            throws IOException, JSONException {

        try {
            byte[] body =
                    buildRequest(summary, chinese)
                            .toString()
                            .getBytes(StandardCharsets.UTF_8);
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(12_000);
            connection.setReadTimeout(25_000);
            connection.setInstanceFollowRedirects(false);
            connection.setDoOutput(true);

            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

            connection.setRequestProperty("Authorization", "Bearer " + key);
            connection.setFixedLengthStreamingMode(body.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }

            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {

                throw new ApiException(status);
            }
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream response = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int length;
                while ((length = input.read(buffer)) != -1) {
                    if (response.size() + length > MAX_RESPONSE_BYTES) {

                        throw new JSONException("Response too large");
                    }
                    response.write(buffer, 0, length);
                }
                return parseAdvice(new JSONObject(response.toString("UTF-8")));
            }

        } finally {

            connection.disconnect();
        }
    }

    static JSONObject buildRequest(String summary, boolean chinese)
            throws JSONException {
        String language = chinese ? "Simplified Chinese (简体中文)" : "English";

        String instructions="Reply entirely in "+language+". Explain this fictional coursework example in electricity billing. Usage is 0 to 100000 kWh. RESIDENT: first 200 kWh at 0.50 units each, next 200 at 0.80, remainder at 1.00. BUSINESS: all usage at 1.20. These are progressive tiers, not one rate for all usage. Round only the final bill to 2 decimals with HALF_UP. No real utility rates, tax or fixed charges. Use three short plain-text bullets. Do not invent actual university policies or utility rates.";
        String data=summary;
        JSONArray messages =
                new JSONArray()
                        .put(new JSONObject().put("role", "system").put("content", instructions))
                        .put(new JSONObject().put("role", "user").put("content", data));
        return new JSONObject()
                .put("model", MODEL)
                .put("messages", messages)
                .put("stream", false)
                .put("thinking", new JSONObject().put("type", "disabled"))
                .put("max_tokens", 500)
                .put("temperature", 0.3);
    }

    static String parseAdvice(JSONObject response) throws JSONException {

        JSONObject choice = response.getJSONArray("choices").getJSONObject(0);
        Object content = choice.getJSONObject("message").get("content");
        if (!(content instanceof String) || ((String) content).trim().isEmpty()) {

            throw new JSONException("Missing advice text");
        }
        return ((String) content).trim();
    }

    static final class ApiException extends IOException {
        final int status;

        ApiException(int status) {
            super("HTTP " + status);
            this.status = status;
        }
    }
}
