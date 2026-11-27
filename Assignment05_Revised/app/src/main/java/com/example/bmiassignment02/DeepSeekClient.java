package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import org.json.JSONArray;  // 【逐行】引入 JSONArray 的类型定义，便于后面直接使用短类名。
import org.json.JSONException;  // 【逐行】引入 JSONException 的类型定义，便于后面直接使用短类名。
import org.json.JSONObject;  // 【逐行】引入 JSONObject 的类型定义，便于后面直接使用短类名。

import java.io.ByteArrayOutputStream;  // 【逐行】引入 ByteArrayOutputStream 的类型定义，便于后面直接使用短类名。
import java.io.IOException;  // 【逐行】引入 IOException 的类型定义，便于后面直接使用短类名。
import java.io.InputStream;  // 【逐行】引入 InputStream 的类型定义，便于后面直接使用短类名。
import java.io.OutputStream;  // 【逐行】引入 OutputStream 的类型定义，便于后面直接使用短类名。
import java.net.HttpURLConnection;  // 【逐行】引入 HttpURLConnection 的类型定义，便于后面直接使用短类名。
import java.net.URL;  // 【逐行】引入 URL 的类型定义，便于后面直接使用短类名。
import java.nio.charset.StandardCharsets;  // 【逐行】引入 StandardCharsets 的类型定义，便于后面直接使用短类名。
import java.util.Locale;  // 【逐行】引入 Locale 的类型定义，便于后面直接使用短类名。

import javax.net.ssl.HttpsURLConnection;  // 【逐行】引入 HttpsURLConnection 的类型定义，便于后面直接使用短类名。

/**
 * 【AS4 新增】仅接收 AS2 已传来的 BMI、AGE、GENDER 三项数据。 MVVM 的数据层。把 BMI、性别、年龄和语言写入 JSON，再从 DeepSeek 的回复中取建议文字。
 * 考试要改模型、提示词或响应格式时，先看这个文件。
 */
final class DeepSeekClient {  // 【逐行】定义 DeepSeekClient；负责 HTTP、JSON 和返回值解析，不直接更新页面。
    private static final String ENDPOINT = "https://api.deepseek.com/chat/completions";  // 【逐行】将 "https://api.deepseek.com/chat/completions" 的结果保存到接口地址常量。
    private static final String MODEL = "deepseek-flash";  // 【逐行】将 "deepseek-flash" 的结果保存到模型名称常量。
    private static final int MAX_RESPONSE_BYTES = 128 * 1024;  // 【逐行】将 128 * 1024 的结果保存到允许接收的最大响应字节数。

    private DeepSeekClient() {}  // 【逐行】构造 DeepSeekClient 对象；把调用者传入的数据保存到成员，供后面使用。

    static String fetchAdvice(double bmi, int age, String gender, boolean chinese, String key)  // 【逐行】真实请求入口：接收报告数据、语言和运行时 Key，返回建议正文。
            throws IOException, JSONException {  // 【逐行】声明网络或 JSON 异常可能交给调用者，由 ViewModel 转为错误状态。
        HttpsURLConnection connection = (HttpsURLConnection) new URL(ENDPOINT).openConnection();  // 【逐行】创建URL 并保存为本次 HTTP 连接；后续复用该对象。
        return request(connection, bmi, age, gender, chinese, key);  // 【逐行】返回表达式 request(connection, bmi, age, gender, chinese, key) 的结果；调用者接收后继续后续流程。
    }

    // 调用者负责在后台线程运行。分开“打开连接”和“处理请求”，便于用本地模拟服务测试。
    static String request(  // 【逐行】定义请求处理方法，下一行继续声明连接与数据参数。
            HttpURLConnection connection,  // 【逐行】接收已经打开的连接，便于统一处理真实请求或测试连接。
            double bmi,  // 【逐行】传入 double 类型 BMI，不从界面字符串反向解析。
            int age,  // 【逐行】整数年龄参数，沿用原输入。
            String gender,  // 【逐行】性别英文标识，与原 AS2 页面传值约定一致。
            boolean chinese,  // 【逐行】是否要求接口回复简体中文。
            String key)  // 【逐行】此次 HTTP 请求认证使用的内存 Key。
            throws IOException, JSONException {  // 【逐行】声明网络或 JSON 异常可能交给调用者，由 ViewModel 转为错误状态。
        try {  // 【逐行】进入受保护的操作；转换或 I/O 失败会进入相应 catch。
            byte[] body =  // 【逐行】开始给UTF-8 编码的请求正文赋值，具体表达式继续写在下面几行。
                    buildRequest(bmi, age, gender, chinese)  // 【逐行】根据报告三项数据和界面语言组装 JSON 请求。
                            .toString()  // 【逐行】继续对上一行对象调用 toString；点号表示同一条调用链。
                            .getBytes(StandardCharsets.UTF_8);  // 【逐行】按 UTF-8 把 JSON 文本转换为网络字节。
            connection.setRequestMethod("POST");  // 【逐行】将请求方法设为 POST。
            connection.setConnectTimeout(12_000);  // 【逐行】设置建立网络连接的最长等待毫秒数。
            connection.setReadTimeout(25_000);  // 【逐行】设置读取响应的最长等待毫秒数。
            connection.setInstanceFollowRedirects(false);  // 【逐行】禁止携带认证信息自动跟随重定向。
            connection.setDoOutput(true);  // 【逐行】允许此连接发送请求正文。
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");  // 【逐行】将 UTF-8") 的结果保存到charset。
            connection.setRequestProperty("Authorization", "Bearer " + key);  // 【逐行】设置请求头：JSON 类型或 Bearer 身份认证。
            connection.setFixedLengthStreamingMode(body.length);  // 【逐行】告诉连接请求正文的准确字节长度。
            try (OutputStream output = connection.getOutputStream()) {  // 【逐行】进入受保护的操作；括号内资源会在离开作用域时自动关闭。
                output.write(body);  // 【逐行】把请求字节写入输出流，或把读到的响应字节追加到缓冲区。
            }
            int status = connection.getResponseCode();  // 【逐行】将 connection.getResponseCode() 的结果保存到HTTP 状态码。
            if (status != HttpURLConnection.HTTP_OK) {  // 【逐行】条件判断 status != HttpURLConnection.HTTP_OK；成立时执行本分支。
                // 只保留状态码，界面不会显示服务端原始错误，也不会记录 API Key。
                throw new ApiException(status);  // 【逐行】抛出异常并交给上层处理；当前流程不再按成功结果继续。
            }
            try (InputStream input = connection.getInputStream()) {  // 【逐行】进入受保护的操作；括号内资源会在离开作用域时自动关闭。
                ByteArrayOutputStream response = new ByteArrayOutputStream();  // 【逐行】创建ByteArrayOutputStream 并保存为接口响应内容；后续复用该对象。
                byte[] buffer = new byte[4096];  // 【逐行】创建byte[4096] 并保存为读取响应时复用的字节数组；后续复用该对象。
                int length;  // 【逐行】声明 length：本次读取的字节数；先保留字段/局部变量，稍后在对应位置赋值。
                while ((length = input.read(buffer)) != -1) {  // 【逐行】循环处理尚未读完的数据；条件不成立时结束。
                    if (response.size() + length > MAX_RESPONSE_BYTES) {  // 【逐行】条件判断 response.size() + length > MAX_RESPONSE_BYTES；成立时执行本分支。
                        throw new JSONException("Response too large");  // 【逐行】抛出异常并交给上层处理；当前流程不再按成功结果继续。
                    }
                    response.write(buffer, 0, length);  // 【逐行】把请求字节写入输出流，或把读到的响应字节追加到缓冲区。
                }
                return parseAdvice(new JSONObject(response.toString("UTF-8")));  // 【逐行】创建并返回结果对象；各参数按构造方法顺序传入。
            }
        } finally {  // 【逐行】无论请求成功或抛异常都进入清理分支，避免连接泄漏。
            connection.disconnect();  // 【逐行】释放本次 HTTP 连接，finally 保证成功或失败都执行。
        }
    }

    static JSONObject buildRequest(double bmi, int age, String gender, boolean chinese)  // 【逐行】定义 JSON 请求组装方法，返回包含模型与角色消息的对象。
            throws JSONException {  // 【逐行】声明网络或 JSON 异常可能交给调用者，由 ViewModel 转为错误状态。
        String language = chinese ? "Simplified Chinese (简体中文)" : "English";  // 【逐行】将 chinese ? "Simplified Chinese (简体中文)" : "English" 的结果保存到保存的语言代码。
        // system 指定语言和回复边界，user 只提供题目要求的三项数据。
        String instructions =  // 【逐行】开始给约束回复语言和内容的系统提示词赋值，具体表达式继续写在下面几行。
                "You write short educational wellness tips for a BMI coursework app. "  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        + "Reply entirely in "  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        + language  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
                        + ". Give exactly 3 short plain-text bullets, under 110 Chinese characters"  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        + " or 65 English words total. Give age-appropriate tips about balanced"  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        + " meals, enjoyable movement or sleep. Explain that BMI alone is not a"  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        + " diagnosis. Do not give a diagnosis, treatment, medicine, calorie"  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        + " targets or weight-loss plans. For ages 6–18, focus on healthy growth"  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        + " and suggest asking a trusted adult or health professional if concerned."  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        + " Do not apply adult BMI thresholds to children.";  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
        // Locale.US 固定小数点格式，避免系统使用逗号作为小数点时影响理解。
        String data = String.format(Locale.US, "BMI: %.2f\nAge: %d\nGender: %s", bmi, age, gender);  // 【逐行】将 String.format(Locale.US, "BMI: %.2f\nAge: %d\nGender: %s", bmi, age, gender) 的结果保存到仅含 BMI、年龄和性别的用户消息。
        JSONArray messages =  // 【逐行】开始给按角色组织的 JSON 消息数组赋值，具体表达式继续写在下面几行。
                new JSONArray()  // 【逐行】构造 JSONArray 对象，接下来的多行继续提供构造参数。
                        .put(new JSONObject().put("role", "system").put("content", instructions))  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
                        .put(new JSONObject().put("role", "user").put("content", data));  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
        return new JSONObject()  // 【逐行】创建并返回结果对象；各参数按构造方法顺序传入。
                .put("model", MODEL)  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
                .put("messages", messages)  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
                .put("stream", false)  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
                .put("thinking", new JSONObject().put("type", "disabled"))  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
                .put("max_tokens", 500)  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
                .put("temperature", 0.3);  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
    }

    static String parseAdvice(JSONObject response) throws JSONException {  // 【逐行】定义 parseAdvice：取出 choices[0].message.content 并验证正文非空。
        // DeepSeek 返回 choices 数组，第一条回复的 message.content 就是正文。
        JSONObject choice = response.getJSONArray("choices").getJSONObject(0);  // 【逐行】将 response.getJSONArray("choices").getJSONObject(0) 的结果保存到第一条接口回复。
        Object content = choice.getJSONObject("message").get("content");  // 【逐行】将 choice.getJSONObject("message").get("content") 的结果保存到接口回复正文。
        if (!(content instanceof String) || ((String) content).trim().isEmpty()) {  // 【逐行】条件判断 !(content instanceof String) || ((String) content).trim().isEmpty()；成立时执行本分支。
            throw new JSONException("Missing advice text");  // 【逐行】抛出异常并交给上层处理；当前流程不再按成功结果继续。
        }
        return ((String) content).trim();  // 【逐行】返回表达式 ((String) content).trim() 的结果；调用者接收后继续后续流程。
    }

    static final class ApiException extends IOException {  // 【逐行】定义 ApiException；把非成功 HTTP 状态包装为可处理的异常。
        final int status;  // 【逐行】声明 status：HTTP 状态码；先保留字段/局部变量，稍后在对应位置赋值。

        ApiException(int status) {  // 【逐行】构造保留 HTTP 状态码的异常，供上层转换为友好提示。
            super("HTTP " + status);  // 【逐行】调用父类构造方法，传入 Context、数据库名或其他基础参数。
            this.status = status;  // 【逐行】把HTTP 状态码保存为HTTP 状态码。
        }
    }
}
