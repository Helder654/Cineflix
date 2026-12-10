package br.com.cineflix.service;

import br.com.cineflix.entity.Category;
import br.com.cineflix.entity.Movie;
import br.com.cineflix.entity.Streaming;
import br.com.cineflix.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository repository;

    @Mock
    private CategoryService categoryService;

    @Mock
    private StreamingService streamingService;

    @InjectMocks
    private MovieService movieService;

    @Test
    @DisplayName("save: mantem apenas as categorias e streamings que existem no banco")
    void save_deveManterSomenteCategoriasEStreamingsExistentes() {
        Category acao = Category.builder().id(1L).name("Acao").build();
        Streaming netflix = Streaming.builder().id(10L).name("Netflix").build();

        Movie movie = Movie.builder()
                .title("Matrix")
                .categories(List.of(Category.builder().id(1L).build(), Category.builder().id(99L).build()))
                .streamings(List.of(Streaming.builder().id(10L).build()))
                .build();

        when(categoryService.findById(1L)).thenReturn(Optional.of(acao));
        when(categoryService.findById(99L)).thenReturn(Optional.empty());
        when(streamingService.findById(10L)).thenReturn(Optional.of(netflix));
        when(repository.save(any(Movie.class))).thenAnswer(inv -> inv.getArgument(0));

        Movie saved = movieService.save(movie);

        assertThat(saved.getCategories()).containsExactly(acao);
        assertThat(saved.getStreamings()).containsExactly(netflix);
        verify(repository).save(movie);
    }

    @Test
    @DisplayName("update: retorna vazio e nao salva quando o filme nao existe")
    void update_deveRetornarVazioQuandoFilmeNaoExiste() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        Optional<Movie> result = movieService.update(42L, Movie.builder().title("Qualquer").build());

        assertThat(result).isEmpty();
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update: atualiza os campos e as listas do filme existente")
    void update_deveAtualizarCamposDoFilmeExistente() {
        Category drama = Category.builder().id(2L).name("Drama").build();
        Streaming prime = Streaming.builder().id(20L).name("Prime").build();

        Movie existente = Movie.builder()
                .id(5L)
                .title("Titulo antigo")
                .rating(3.0)
                .categories(new ArrayList<>(List.of(Category.builder().id(1L).name("Acao").build())))
                .streamings(new ArrayList<>(List.of(Streaming.builder().id(10L).name("Netflix").build())))
                .build();

        Movie novosDados = Movie.builder()
                .title("Titulo novo")
                .description("Nova descricao")
                .rating(9.5)
                .categories(List.of(Category.builder().id(2L).build()))
                .streamings(List.of(Streaming.builder().id(20L).build()))
                .build();

        when(repository.findById(5L)).thenReturn(Optional.of(existente));
        when(categoryService.findById(2L)).thenReturn(Optional.of(drama));
        when(streamingService.findById(20L)).thenReturn(Optional.of(prime));

        Optional<Movie> result = movieService.update(5L, novosDados);

        assertThat(result).isPresent();
        Movie atualizado = result.get();
        assertThat(atualizado.getId()).isEqualTo(5L);
        assertThat(atualizado.getTitle()).isEqualTo("Titulo novo");
        assertThat(atualizado.getDescription()).isEqualTo("Nova descricao");
        assertThat(atualizado.getRating()).isEqualTo(9.5);
        assertThat(atualizado.getCategories()).containsExactly(drama);
        assertThat(atualizado.getStreamings()).containsExactly(prime);
        verify(repository).save(existente);
    }

    @Test
    @DisplayName("findByCategories: repassa os ids para o repository e devolve o resultado")
    void findByCategories_deveDelegarParaORepository() {
        List<Long> ids = List.of(1L, 2L);
        List<Movie> filmes = List.of(Movie.builder().id(1L).title("Matrix").build());
        when(repository.findDistinctByCategories_IdIn(ids)).thenReturn(filmes);

        List<Movie> result = movieService.findByCategories(ids);

        assertThat(result).isEqualTo(filmes);
        verify(repository).findDistinctByCategories_IdIn(ids);
    }
}
