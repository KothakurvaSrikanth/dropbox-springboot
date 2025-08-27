package com.example.dropBoxApp.Service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;


import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@Service
public class DropboxService {

	@Value("${dropbox.client.id}")
    private String clientId;

    @Value("${dropbox.client.secret}")
    private String clientSecret;

    @Value("${dropbox.redirect.uri}")
    private String redirectUri;
    
    private final RestTemplate restTemplate = new RestTemplate();

    private String accessToken;


    public String buildLoginUrl() {
        return "https://www.dropbox.com/oauth2/authorize" +
                "?response_type=code" +
                "&token_access_type=offline" +
                "&client_id=" + clientId +
                "&redirect_uri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);
    }

    public String exchangeCodeForToken(String code) {
        String url = "https://api.dropboxapi.com/oauth2/token";

        String body = "code=" + URLEncoder.encode(code, StandardCharsets.UTF_8) +
                "&grant_type=authorization_code" +
                "&redirect_uri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);

        String basicAuth = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret).getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Basic " + basicAuth);
        headers.add("Content-Type", "application/x-www-form-urlencoded");

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        Map<?, ?> response = restTemplate.postForObject(url, entity, Map.class);
        this.accessToken = (String) response.get("access_token");

        return this.accessToken;
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + accessToken);
        headers.add("Content-Type", "application/json");
        return headers;
    }

    public String getTeamMembersList() {
        String url = "https://api.dropboxapi.com/2/team/members/list";
        String requestBody = "{\"limit\": 1000}";

        RequestEntity<String> request = RequestEntity
                .post(url)
                .headers(authHeaders())
                .body(requestBody);

        return restTemplate.exchange(request, String.class).getBody();
    }

    public String getTeamEvents() {
        String url = "https://api.dropboxapi.com/2/team_log/get_events";
        String requestBody = "{\"limit\": 1000}";

        RequestEntity<String> request = RequestEntity
                .post(url)
                .headers(authHeaders())
                .body(requestBody);

        return restTemplate.exchange(request, String.class).getBody();
    }

    public boolean hasAccessToken() {
        return accessToken != null;
    }
}
