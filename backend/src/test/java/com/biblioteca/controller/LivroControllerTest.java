package com.biblioteca.controller;

import com.biblioteca.model.Autor;
import com.biblioteca.model.Livro;
import com.biblioteca.repository.AutorRepository;
import com.biblioteca.repository.LivroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LivroController.class)
class LivroControllerTest {

    private static final String JSON_DOM_CASMURRO = """
            { "titulo": "Dom Casmurro", "isbn": "978-8535910667", "anoPublicacao": 1899,
              "genero": "Romance", "autor": { "id": 1 } }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LivroRepository livroRepository;

    @MockBean
    private AutorRepository autorRepository;

    private Autor machado;

    @BeforeEach
    void setUp() {
        machado = new Autor();
        machado.setId(1L);
        machado.setNome("Machado de Assis");
    }

    private Livro novoLivro(Long id, String titulo, Autor autor) {
        Livro livro = new Livro();
        livro.setId(id);
        livro.setTitulo(titulo);
        livro.setAutor(autor);
        return livro;
    }

    @Test
    @DisplayName("Deve criar livro vinculado a um autor com sucesso (201)")
    void deveCriarLivroComSucesso() throws Exception {
        when(autorRepository.findById(1L)).thenReturn(Optional.of(machado));
        when(livroRepository.save(any(Livro.class))).thenAnswer(inv -> {
            Livro l = inv.getArgument(0);
            l.setId(10L);
            return l;
        });

        mockMvc.perform(post("/api/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_DOM_CASMURRO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.titulo").value("Dom Casmurro"))
                .andExpect(jsonPath("$.anoPublicacao").value(1899))
                .andExpect(jsonPath("$.autor.id").value(1))
                .andExpect(jsonPath("$.autor.nome").value("Machado de Assis"));
    }

    @Test
    @DisplayName("Deve retornar 400 ao criar livro sem autor")
    void deveRetornar400AoCriarLivroSemAutor() throws Exception {
        mockMvc.perform(post("/api/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"titulo\": \"Sem autor\" }"))
                .andExpect(status().isBadRequest());

        verify(livroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve retornar 400 ao criar livro com autor inexistente")
    void deveRetornar400AoCriarLivroComAutorInexistente() throws Exception {
        when(autorRepository.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_DOM_CASMURRO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());

        verify(livroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve retornar 404 para id inexistente")
    void deveRetornar404ParaIdInexistente() throws Exception {
        when(livroRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/livros/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve listar livros ordenados por título")
    void deveListarLivrosOrdenados() throws Exception {
        when(livroRepository.findAllByOrderByTituloAsc()).thenReturn(List.of(
                novoLivro(2L, "Dom Casmurro", machado),
                novoLivro(1L, "Memórias Póstumas de Brás Cubas", machado)));

        mockMvc.perform(get("/api/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].titulo").value("Dom Casmurro"))
                .andExpect(jsonPath("$[1].titulo").value("Memórias Póstumas de Brás Cubas"))
                .andExpect(jsonPath("$[0].autor.nome").value("Machado de Assis"));
    }

    @Test
    @DisplayName("Deve listar os livros de um autor")
    void deveListarLivrosPorAutor() throws Exception {
        when(livroRepository.findByAutorIdOrderByTituloAsc(1L))
                .thenReturn(List.of(novoLivro(2L, "Dom Casmurro", machado)));

        mockMvc.perform(get("/api/livros/autor/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].autor.id").value(1));
    }

    @Test
    @DisplayName("Deve atualizar livro, inclusive o autor (200)")
    void deveAtualizarLivroInclusiveAutor() throws Exception {
        Autor clarice = new Autor();
        clarice.setId(2L);
        clarice.setNome("Clarice Lispector");

        when(livroRepository.findById(10L)).thenReturn(Optional.of(novoLivro(10L, "Titulo antigo", machado)));
        when(autorRepository.findById(2L)).thenReturn(Optional.of(clarice));
        when(livroRepository.save(any(Livro.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(put("/api/livros/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"titulo\": \"A Hora da Estrela\", \"anoPublicacao\": 1977, \"autor\": { \"id\": 2 } }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.titulo").value("A Hora da Estrela"))
                .andExpect(jsonPath("$.autor.id").value(2))
                .andExpect(jsonPath("$.autor.nome").value("Clarice Lispector"));
    }

    @Test
    @DisplayName("Deve retornar 404 ao atualizar livro inexistente")
    void deveRetornar404AoAtualizarInexistente() throws Exception {
        when(livroRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/livros/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_DOM_CASMURRO))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve deletar livro existente (200)")
    void deveDeletarLivro() throws Exception {
        when(livroRepository.existsById(10L)).thenReturn(true);

        mockMvc.perform(delete("/api/livros/10"))
                .andExpect(status().isOk());

        verify(livroRepository).deleteById(10L);
    }

    @Test
    @DisplayName("Deve retornar 404 ao deletar livro inexistente")
    void deveRetornar404AoDeletarInexistente() throws Exception {
        when(livroRepository.existsById(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/livros/99"))
                .andExpect(status().isNotFound());
    }
}
