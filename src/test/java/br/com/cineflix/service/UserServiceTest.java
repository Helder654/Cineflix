package br.com.cineflix.service;

import br.com.cineflix.entity.User;
import br.com.cineflix.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("saveUser: criptografa a senha antes de salvar")
    void saveUser_deveCriptografarSenhaAntesDeSalvar() {
        User user = User.builder().name("Helder").email("helder@email.com").password("123456").build();
        when(passwordEncoder.encode("123456")).thenReturn("senha-criptografada");
        when(repository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.saveUser(user);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPassword())
                .isEqualTo("senha-criptografada")
                .isNotEqualTo("123456");
    }
}
