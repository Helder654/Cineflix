package br.com.cineflix;

import br.com.cineflix.config.JWTUserData;
import br.com.cineflix.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class TokenServiceTest {

    private TokenService tokenService;

    private final User user = User.builder()
            .id(7L)
            .name("Helder")
            .email("helder@email.com")
            .password("x")
            .build();

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        // O campo "secret" vem do application.yaml via @Value; no teste injetamos na mao.
        ReflectionTestUtils.setField(tokenService, "secret", "segredo-de-teste");
    }

    @Test
    @DisplayName("verifyToken: um token gerado pela propria API e valido e traz email e nome")
    void verifyToken_deveAceitarTokenGeradoPelaApi() {
        String token = tokenService.generateToken(user);

        Optional<JWTUserData> result = tokenService.verifyToken(token);

        assertThat(result).isPresent();
        assertThat(result.get().email()).isEqualTo("helder@email.com");
        assertThat(result.get().name()).isEqualTo("Helder");
    }

    @Test
    @DisplayName("verifyToken: devolve vazio para um texto que nao e um JWT")
    void verifyToken_deveRetornarVazioParaTokenInvalido() {
        assertThat(tokenService.verifyToken("isso-nao-e-um-token")).isEmpty();
    }

    @Test
    @DisplayName("verifyToken: devolve vazio para token assinado com outro segredo")
    void verifyToken_deveRetornarVazioParaTokenDeOutroSegredo() {
        TokenService outraApi = new TokenService();
        ReflectionTestUtils.setField(outraApi, "secret", "outro-segredo");
        String tokenFalso = outraApi.generateToken(user);

        assertThat(tokenService.verifyToken(tokenFalso)).isEmpty();
    }
}
