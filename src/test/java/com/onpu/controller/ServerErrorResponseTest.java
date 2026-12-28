package com.onpu.controller;

import com.onpu.security.JwtService;
import com.onpu.service.AuthService;
import com.onpu.service.HealthService;
import org.jooq.exception.DataAccessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

/**
 * DB の障害などで失敗したときのステータスを確かめる。画面側は 403 を認証切れとみなしてログアウトさせるので、
 * サーバー側の失敗が 403 に化けないようにする。
 * エラー応答への内部の転送は MockMvc では動かないので、実際にサーバーを立てて呼ぶ。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ServerErrorResponseTest {

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private HealthService healthService;

    @Test
    void me_returns500WhenDatabaseFails() throws Exception {
        when(authService.getUser(anyLong())).thenThrow(new DataAccessException("secret-host:5432"));

        HttpResponse<String> res = get("/api/auth/me", jwtService.generateToken(1L, "taro"));

        assertThat(res.statusCode()).isEqualTo(500);
        assertThat(res.body()).doesNotContain("secret-host");
    }

    @Test
    void me_stillReturns403WithoutValidToken() throws Exception {
        assertThat(get("/api/auth/me", null).statusCode()).isEqualTo(403);
        assertThat(get("/api/auth/me", "broken").statusCode()).isEqualTo(403);
    }

    @Test
    void health_returns503WhenJooqCannotConnect() throws Exception {
        doThrow(new DataAccessException("secret-host:5432")).when(healthService).checkDatabase();

        HttpResponse<String> res = get("/api/health", null);

        assertThat(res.statusCode()).isEqualTo(503);
        assertThat(res.body()).isEqualTo("{\"status\":\"error\"}");
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (token != null) {
            req.header("Authorization", "Bearer " + token);
        }
        return HttpClient.newHttpClient().send(req.build(), HttpResponse.BodyHandlers.ofString());
    }
}
