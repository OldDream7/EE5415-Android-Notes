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

    static String fetchAdvice(double bmi, int age, String gender, boolean chinese, String key)
            throws IOException, JSONException {
        HttpsURLConnection connection = (HttpsURLConnection) new URL(ENDPOINT).openConnection();
        return request(connection, bmi, age, gender, chinese, key);
    }

    static String request(
            HttpURLConnection connection,
            double bmi,
            int age,
            String gender,
            boolean chinese,
            String key)
            throws IOException, JSONException {
        try {
            byte[] body =
                    buildRequest(bmi, age, gender, chinese)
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

    static JSONObject buildRequest(double bmi, int age, String gender, boolean chinese)
            throws JSONException {
        String language = chinese ? "Simplified Chinese (简体中文)" : "English";

        String instructions =
                "You write short educational wellness tips for a BMI coursework app. "
                        + "Reply entirely in "
                        + language
                        + ". Give exactly 3 short plain-text bullets, under 110 Chinese characters"
                        + " or 65 English words total. Give age-appropriate tips about balanced"
                        + " meals, enjoyable movement or sleep. Explain that BMI alone is not a"
                        + " diagnosis. Do not give a diagnosis, treatment, medicine, calorie"
                        + " targets or weight-loss plans. For ages 6–18, focus on healthy growth"
                        + " and suggest asking a trusted adult or health professional if concerned."
                        + " Do not apply adult BMI thresholds to children.";

        String data = String.format(Locale.US, "BMI: %.2f\nAge: %d\nGender: %s", bmi, age, gender);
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
