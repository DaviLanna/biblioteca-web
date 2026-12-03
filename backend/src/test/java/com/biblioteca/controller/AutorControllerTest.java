package com.biblioteca.controller;

import com.biblioteca.model.Autor;
import com.biblioteca.repository.AutorRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AutorController.class)
class AutorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AutorRepository autorRepository;

    private Autor novoAutor(Long id, String nome) {
        Autor autor = new Autor();
        autor.setId(id);
        autor.setNome(nome);
        autor.setNacionalidade("Brasileira");
        autor.setDataNascimento(LocalDate.of(1839, 6, 21));
        return autor;
    }

    @Test
    @DisplayName("Deve criar autor com sucesso (201)")
    void deveCriarAutorComSucesso() throws Exception {
        Autor entrada = novoAutor(null, "Machado de Assis");
        Autor salvo = novoAutor(1L, "Machado de Assis");
        when(autorRepository.save(any(Autor.class))).thenReturn(salvo);

        mockMvc.perform(post("/api/autores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(entrada)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Machado de Assis"))
                .andExpect(jsonPath("$.dataNascimento").value("1839-06-21"));
    }

    @Test
    @DisplayName("Deve retornar 400 ao criar autor sem nome")
    void deveRetornar400AoCriarAutorSemNome() throws Exception {
        Autor entrada = novoAutor(null, "");

        mockMvc.perform(post("/api/autores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(entrada)))
                .andExpect(status().isBadRequest());

        verify(autorRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve retornar 404 para id inexistente")
    void deveRetornar404ParaIdInexistente() throws Exception {
        when(autorRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/autores/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve buscar autor existente (200)")
    void deveBuscarAutorExistente() throws Exception {
        when(autorRepository.findById(1L)).thenReturn(Optional.of(novoAutor(1L, "Clarice Lispector")));

        mockMvc.perform(get("/api/autores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Clarice Lispector"));
    }

    @Test
    @DisplayName("Deve listar autores ordenados por nome")
    void deveListarAutoresOrdenados() throws Exception {
        when(autorRepository.findAllByOrderByNomeAsc()).thenReturn(List.of(
                novoAutor(2L, "Cecília Meireles"),
                novoAutor(1L, "Machado de Assis")));

        mockMvc.perform(get("/api/autores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nome").value("Cecília Meireles"))
                .andExpect(jsonPath("$[1].nome").value("Machado de Assis"));
    }

    @Test
    @DisplayName("Deve atualizar autor existente (200)")
    void deveAtualizarAutor() throws Exception {
        Autor existente = novoAutor(1L, "Machado");
        Autor dados = novoAutor(null, "Machado de Assis");
        when(autorRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(autorRepository.save(any(Autor.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(put("/api/autores/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dados)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Machado de Assis"));
    }

    @Test
    @DisplayName("Deve retornar 404 ao atualizar autor inexistente")
    void deveRetornar404AoAtualizarInexistente() throws Exception {
        when(autorRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/autores/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novoAutor(null, "Fulano"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve deletar autor existente (200)")
    void deveDeletarAutor() throws Exception {
        when(autorRepository.existsById(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/autores/1"))
                .andExpect(status().isOk());

        verify(autorRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Deve retornar 404 ao deletar autor inexistente")
    void deveRetornar404AoDeletarInexistente() throws Exception {
        when(autorRepository.existsById(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/autores/99"))
                .andExpect(status().isNotFound());

        verify(autorRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Deve retornar 409 ao deletar autor que possui livros")
    void deveRetornar409AoDeletarAutorComLivros() throws Exception {
        when(autorRepository.existsById(1L)).thenReturn(true);
        doThrow(new DataIntegrityViolationException("FK autor_id")).when(autorRepository).deleteById(1L);

        mockMvc.perform(delete("/api/autores/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").exists());
    }
}
