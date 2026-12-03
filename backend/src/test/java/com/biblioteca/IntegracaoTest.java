package com.biblioteca;

import com.biblioteca.repository.AutorRepository;
import com.biblioteca.repository.LivroRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração: sobe a aplicação inteira (controllers + repositories + JPA)
 * usando o H2 em memória do perfil "test".
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private AutorRepository autorRepository;

    @BeforeEach
    void limparBanco() {
        livroRepository.deleteAll();
        autorRepository.deleteAll();
    }

    private long criarAutor(String nome) throws Exception {
        String json = """
                { "nome": "%s", "nacionalidade": "Brasileira", "dataNascimento": "1839-06-21" }
                """.formatted(nome);
        MvcResult resultado = mockMvc.perform(post("/api/autores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode body = objectMapper.readTree(resultado.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    @Test
    @DisplayName("Deve vincular livro a autor")
    void deveVincularLivroAAutor() throws Exception {
        // 1) cria o autor via POST e pega o id
        long autorId = criarAutor("Machado de Assis");

        // 2) cria o livro enviando só o id do autor
        String livroJson = """
                { "titulo": "Dom Casmurro", "isbn": "978-8535910667", "anoPublicacao": 1899,
                  "genero": "Romance", "autor": { "id": %d } }
                """.formatted(autorId);

        MvcResult resultado = mockMvc.perform(post("/api/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(livroJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.criadoEm").exists())
                .andExpect(jsonPath("$.autor.id").value(autorId))
                .andExpect(jsonPath("$.autor.nome").value("Machado de Assis"))
                .andReturn();

        long livroId = objectMapper.readTree(resultado.getResponse().getContentAsString()).get("id").asLong();

        // 3) busca o livro de novo: o vínculo foi gravado no banco (autor_id)
        mockMvc.perform(get("/api/livros/" + livroId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Dom Casmurro"))
                .andExpect(jsonPath("$.autor.id").value(autorId));

        // 4) e aparece na listagem por autor
        mockMvc.perform(get("/api/livros/autor/" + autorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Dom Casmurro"));
    }

    @Test
    @DisplayName("Deve executar o fluxo completo de autor: criar -> buscar -> atualizar -> deletar")
    void deveExecutarFluxoCompletoAutor() throws Exception {
        long id = criarAutor("Clarice");

        mockMvc.perform(get("/api/autores/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Clarice"))
                .andExpect(jsonPath("$.dataNascimento").value("1839-06-21"));

        mockMvc.perform(put("/api/autores/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"nome\": \"Clarice Lispector\", \"nacionalidade\": \"Brasileira\", \"dataNascimento\": \"1920-12-10\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Clarice Lispector"))
                .andExpect(jsonPath("$.dataNascimento").value("1920-12-10"));

        mockMvc.perform(delete("/api/autores/" + id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/autores/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve listar autores em ordem de nome e livros em ordem de título")
    void deveListarOrdenado() throws Exception {
        long machado = criarAutor("Machado de Assis");
        criarAutor("Cecília Meireles");

        for (String titulo : new String[]{"Quincas Borba", "Dom Casmurro"}) {
            mockMvc.perform(post("/api/livros")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{ \"titulo\": \"%s\", \"autor\": { \"id\": %d } }".formatted(titulo, machado)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/autores"))
                .andExpect(jsonPath("$[0].nome").value("Cecília Meireles"))
                .andExpect(jsonPath("$[1].nome").value("Machado de Assis"));

        mockMvc.perform(get("/api/livros"))
                .andExpect(jsonPath("$[0].titulo").value("Dom Casmurro"))
                .andExpect(jsonPath("$[1].titulo").value("Quincas Borba"));
    }

    @Test
    @DisplayName("Não deve excluir autor que possui livros (409)")
    void naoDeveExcluirAutorComLivros() throws Exception {
        long autorId = criarAutor("Machado de Assis");
        mockMvc.perform(post("/api/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"titulo\": \"Dom Casmurro\", \"autor\": { \"id\": %d } }".formatted(autorId)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/autores/" + autorId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").exists());

        // o autor continua lá
        mockMvc.perform(get("/api/autores/" + autorId))
                .andExpect(status().isOk());
    }
}
