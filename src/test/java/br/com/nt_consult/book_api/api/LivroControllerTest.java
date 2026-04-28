package br.com.nt_consult.book_api.api;

import br.com.nt_consult.book_api.api.dto.livro.LivroRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
class LivroControllerTest {

    private static final String ROOT_PATH = "/v1/livro";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Deve Criar o registro de Livro com sucesso")
    void shouldCreateLivroSuccessfully() throws Exception {
        LivroRequest request = validRequest();

        mockMvc.perform(post(ROOT_PATH)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.titulo").value("Clean Code"));
    }

    @Test
    @DisplayName("Deve retornar 400 quando request é inválido")
    void shouldReturn400WhenInvalidData() throws Exception {
        LivroRequest request = new LivroRequest(null, "", "", 9999L);

        mockMvc.perform(
                        post(ROOT_PATH)
                                .content(objectMapper.writeValueAsString(request))
                                .contentType(APPLICATION_JSON)
                )
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors").isArray())
                .andExpect(status().isBadRequest())
                .andDo(print());
    }

    @Test
    @DisplayName("Deve retornar 500 quando houver título duplicado.")
    void shouldReturn500WhenDuplicateTitle() throws Exception {
        LivroRequest request = validRequest();

        mockMvc.perform(post(ROOT_PATH)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post(ROOT_PATH)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Deve buscar registro de Livro por ID com sucesso")
    void shouldFindByIdSuccessfully() throws Exception {
        Long id = createLivroAndReturnId();

        mockMvc.perform(get(ROOT_PATH + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    @DisplayName("Deve retornar 404 quando buscar registro de livro por ID que não existe")
    void shouldReturn404WhenFindByIdNotExists() throws Exception {
        mockMvc.perform(get(ROOT_PATH + "/{id}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("Deve atualizar registro de Livro com sucesso")
    void shouldUpdateLivroSuccessfully() throws Exception {
        Long id = createLivroAndReturnId();

        LivroRequest update = new LivroRequest(null, "Updated", "Autor", 2010L);

        mockMvc.perform(put(ROOT_PATH + "/{id}", id)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Updated"));
    }

    @Test
    @DisplayName("Deve retornar 404 quando tentar atualizar registro de Livro que não existe")
    void shouldReturn404WhenUpdateNotExists() throws Exception {
        LivroRequest update = validRequest();

        mockMvc.perform(put(ROOT_PATH + "/{id}", 9999L)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve excluir registro de Livro com sucesso")
    void shouldDeleteLivroSuccessfully() throws Exception {
        Long id = createLivroAndReturnId();

        mockMvc.perform(delete(ROOT_PATH + "/{id}", id)).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Deve retornar 404 quando tentar excluir registro de Livro que não existe")
    void shouldReturn404WhenDeleteNotExists() throws Exception {
        mockMvc.perform(
                delete(ROOT_PATH + "/{id}", 9999L)
        ).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve retornar uma lista de registros de Livro")
    void shouldReturnListOfLivros() throws Exception {
        createLivroAndReturnId();

        mockMvc.perform(get(ROOT_PATH + "/all")
                        .param("titulo", "Clean Code")
                )
                .andExpect(jsonPath("$.length()").value(greaterThan(0)))
                .andExpect(jsonPath("$").isArray())
                .andExpect(status().isOk())
                .andDo(print());
    }

    @Test
    @DisplayName("Deve retornar uma lista de registros de Livro de forma paginada")
    void shouldReturnPageableLivros() throws Exception {
        createLivroAndReturnId();

        mockMvc.perform(get(ROOT_PATH + "/pageable")
                        .param("anoPublicacao", "2008")
                        .param("titulo", "Clean Code")
                        .param("page", "0")
                        .param("size", "10")
                )
                .andExpect(jsonPath("$.content.length()").value(greaterThan(0)))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(status().isOk())
                .andDo(print());
    }

    //<editor-fold desc="Aux" defaultstate="collapsed">

    private LivroRequest validRequest() {
        return new LivroRequest(null, "Clean Code", "Robert Martin", 2008L);
    }

    private Long createLivroAndReturnId() throws Exception {
        MvcResult result = mockMvc.perform(post(ROOT_PATH)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        Number id = JsonPath.read(response, "$.id");
        return id.longValue();
    }

    //</editor-fold>

}
