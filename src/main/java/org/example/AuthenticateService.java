package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.nio.charset.StandardCharsets;

public class AuthenticateService {
    private final String SERVER_RUNA_URL ;
    private final String AUTH_BASIC_URL;
    private final String LOGIN;
    private final String PASSWORD;

    public AuthenticateService() {
        this.SERVER_RUNA_URL = EnvConfig.getInstance().getServerRunaUrl();
        this.AUTH_BASIC_URL = EnvConfig.getInstance().getAuthBasicURL();
        this.LOGIN = EnvConfig.getInstance().getLogin();
        this.PASSWORD = EnvConfig.getInstance().getPassword();
    }

    public AuthenticateService(String SERVER_RUNA_URL, String AUTH_BASIC_URL, String LOGIN, String PASSWORD) {
        this.SERVER_RUNA_URL = SERVER_RUNA_URL;
        this.AUTH_BASIC_URL = AUTH_BASIC_URL;
        this.LOGIN = LOGIN;
        this.PASSWORD = PASSWORD;
    }

    /**
     * Авторизация: получение JWT
     *
     * @return JWT-токен
     */
    public String authenticate() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode credentials = mapper.createObjectNode()
                .put("login", LOGIN)
                .put("password", PASSWORD);

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(SERVER_RUNA_URL + AUTH_BASIC_URL);
            post.setEntity(new StringEntity(
                    mapper.writeValueAsString(credentials),
                    ContentType.APPLICATION_JSON.withCharset(StandardCharsets.UTF_8)
            ));

            HttpResponse response = client.execute(post);
            if (response.getStatusLine().getStatusCode() != 200) {
                throw new RuntimeException("Ошибка авторизации: " + response.getStatusLine());
            }
            return EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8).trim();
        }
    }


}
