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

/** 网络传输层：组 JSON、POST、检查 HTTP、取回复；不操作任何 TextView。 */
final class DeepSeekClient {
    private static final String ENDPOINT = "https://api.deepseek.com/chat/completions";
    // 模型名称取自 DeepSeek 官方文档；后续换服务时也要核对请求和响应格式。
    private static final String MODEL = "deepseek-flash";
    private static final int MAX_RESPONSE_BYTES = 128 * 1024;

    private DeepSeekClient() {}

    static String fetchAdvice(int minutes, String vehicleType, double fee, boolean chinese, String key)
            throws IOException, JSONException {
        HttpsURLConnection connection = (HttpsURLConnection) new URL(ENDPOINT).openConnection();
        return request(connection, minutes, vehicleType, fee, chinese, key);
    }

    static String request(
            HttpURLConnection connection,
            int minutes,
            String vehicleType,
            double fee,
            boolean chinese,
            String key)
            throws IOException, JSONException {
        // 可能失败的操作放进 try，下面 catch 负责显示明确错误。
        try {
            byte[] body =
                    buildRequest(minutes, vehicleType, fee, chinese)
                            .toString()
                            .getBytes(StandardCharsets.UTF_8);
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(12_000);
            connection.setReadTimeout(25_000);
            connection.setInstanceFollowRedirects(false);
            connection.setDoOutput(true);
            // 设置 HTTP 请求头；授权值只在运行时使用。
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            // 设置 HTTP 请求头；授权值只在运行时使用。
            connection.setRequestProperty("Authorization", "Bearer " + key);
            connection.setFixedLengthStreamingMode(body.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }
            // 取得 HTTP 状态码，先判断成功再解析正文。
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
                        // 返回数据不符合约定，交给上层错误状态处理。
                        throw new JSONException("Response too large");
                    }
                    response.write(buffer, 0, length);
                }
                return parseAdvice(new JSONObject(response.toString("UTF-8")));
            }
        // 无论成功失败都执行清理，释放网络连接。
        } finally {
            // 结束本次连接，不让请求一直占用资源。
            connection.disconnect();
        }
    }

    static JSONObject buildRequest(int minutes, String vehicleType, double fee, boolean chinese)
            throws JSONException {
        String language = chinese ? "Simplified Chinese (简体中文)" : "English";

        String instructions =
                "Explain a fictional coursework parking fee in " + language
                + ". Rules: first 30 minutes free; afterwards each started hour costs 5 units for SMALL"
                + " or 8 units for LARGE; no daily cap. Use exactly 3 short plain-text bullets."
                + " Explain the supplied fee and offer simple parking planning tips."
                + " Do not invent actual parking rates, laws or locations. This is a practice app.";
        String data = String.format(Locale.US, "Minutes: %d\nVehicle type: %s\nCalculated fee: %.2f",
                minutes, vehicleType, fee); // 新主题的数据，不再发送年龄、性别、BMI。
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
            // 返回数据不符合约定，交给上层错误状态处理。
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
