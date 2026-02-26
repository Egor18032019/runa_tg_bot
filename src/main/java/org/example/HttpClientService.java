package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

public class HttpClientService {
    private final String baseUrl;
    private final AuthenticateService authenticateService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public HttpClientService() {
        System.out.println("\n⏳ Авторизация в RunaWFE...");
        this.authenticateService = new AuthenticateService();

        this.baseUrl = EnvConfig.getInstance().getRestApiUrl();
    }

    public boolean sendMessage(String processName, String userName, String userMessage) {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            MessageData data = new MessageData(userName, userMessage,1);
            String json = objectMapper.writeValueAsString(data);
            String encodedName = java.net.URLEncoder.encode(processName, StandardCharsets.UTF_8);
            String url = baseUrl +"?name="+ encodedName;
            HttpPut put = new HttpPut(url);
            put.setHeader("Content-Type", "application/json");
            put.setEntity(new StringEntity(json, "UTF-8"));

            String jwtToken = authenticateService.authenticate(); //todo сколько хранить токен? Подумать как лучше
            put.setHeader("Authorization", "Bearer " + jwtToken);

            var response = client.execute(put);
            int statusCode = response.getStatusLine().getStatusCode();

            System.out.println("Отправлен JSON: " + json);
            System.out.println("Статус ответа: " + statusCode);

            return statusCode >= 200 && statusCode < 300;

        } catch (Exception e) {
            System.err.println("Ошибка отправки на REST API: " + e.getMessage());
            return false;
        }
    }
}