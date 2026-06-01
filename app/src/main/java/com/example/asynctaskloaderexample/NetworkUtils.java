package com.example.asynctaskloaderexample;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class NetworkUtils {

    public static String getBookInfo(String queryString) {
        try {
            String apiKey = BuildConfig.GEMINI_API_KEY;
            if (apiKey.isEmpty()) {
                return getMockData(queryString);
            }

            URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + apiKey);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);

            String prompt = "Given the book query \"" + queryString + "\", "
                    + "return ONLY a JSON object with \"title\" and \"author\" fields. "
                    + "If the book is not found, return {\"title\": \"Không tìm thấy\", \"author\": \"Không rõ\"}. "
                    + "No other text.";

            String jsonInput = "{\"contents\":[{\"parts\":[{\"text\":\"" + escapeJson(prompt) + "\"}]}]}";

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                android.util.Log.e("NetworkUtils", "API error " + responseCode + ", fallback to mock");
                return getMockData(queryString);
            }

            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
            }

            return extractJsonFromGemini(response.toString());
        } catch (Exception e) {
            android.util.Log.e("NetworkUtils", "Exception: " + e.getMessage() + ", fallback to mock");
            return getMockData(queryString);
        }
    }

    private static String getMockData(String queryString) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if (queryString != null && queryString.toLowerCase().contains("android")) {
            return "{\"title\": \"Android Professional Guide\", \"author\": \"Nguyễn Văn A\"}";
        }
        return "{\"title\": \"Sách Học Lập Trình Khác\", \"author\": \"Chưa rõ tác giả\"}";
    }

    private static String extractJsonFromGemini(String geminiResponse) {
        try {
            org.json.JSONObject root = new org.json.JSONObject(geminiResponse);
            String text = root.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text");

            text = text.trim();
            if (text.startsWith("```")) {
                text = text.replaceAll("```[a-zA-Z]*\\n?", "").trim();
            }
            if (text.startsWith("{")) {
                return text;
            }
            return "{\"title\": \"Kết quả\", \"author\": \"" + text.replace("\"", "'") + "\"}";
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"title\": \"Lỗi xử lý phản hồi\", \"author\": \"\"}";
        }
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
