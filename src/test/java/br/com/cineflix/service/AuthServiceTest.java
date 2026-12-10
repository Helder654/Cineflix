package br.com.cineflix.service;

import br.com.cineflix.entity.User;
import br.com.cineflix.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("loadUserByUsername: devolve o usuario quando o email existe")
    void loadUserByUsername_deveRetornarUsuarioQuandoEmailExiste() {
        User user = User.builder().id(1L).email("helder@email.com").password("x").name("Helder").build();
        when(userRepository.findUserByEmail("helder@email.com")).thenReturn(Optional.of(user));

        UserDetails result = authService.loadUserByUsername("helder@email.com");

        assertThat(result).isSameAs(user);
    }

    @Test
    @DisplayName("loadUserByUsername: lanca excecao quando o email nao existe")
    void loadUserByUsername_deveLancarExcecaoQuandoEmailNaoExiste() {
        when(userRepository.findUserByEmail("naoexiste@email.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.loadUserByUsername("naoexiste@email.com"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Usuario ou senha invalido");
    }
}
