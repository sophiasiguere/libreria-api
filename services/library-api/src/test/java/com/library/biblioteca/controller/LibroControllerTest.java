package com.library.biblioteca.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.biblioteca.BaseIntegrationTest;
import com.library.biblioteca.application.dto.request.LibroRequest;
import com.library.biblioteca.application.dto.request.LoginRequest;
import com.library.biblioteca.application.dto.request.RegisterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LibroControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = loginAsAdmin();
        userToken = registerAndGetToken("librouser@test.com");
    }

    @Test
    void crear_asAdmin_shouldReturn201() throws Exception {
        LibroRequest request = buildLibroRequest("978-0-123456-47-1");

        mockMvc.perform(post("/api/libros")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Clean Code"))
                .andExpect(jsonPath("$.cantidadDisponible").value(5));
    }

    @Test
    void crear_asUser_shouldReturn403() throws Exception {
        LibroRequest request = buildLibroRequest("978-0-123456-47-2");

        mockMvc.perform(post("/api/libros")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void actualizar_shouldUpdateBook() throws Exception {
        LibroRequest createReq = buildLibroRequest("978-0-123456-47-3");
        MvcResult result = mockMvc.perform(post("/api/libros")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andReturn();

        Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        LibroRequest updateReq = LibroRequest.builder()
                .titulo("Clean Code Updated")
                .autor("Robert C. Martin")
                .isbn("978-0-123456-47-3")
                .anioPublicacion(2008)
                .genero("Software")
                .cantidadTotal(10)
                .build();

        mockMvc.perform(put("/api/libros/" + id)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clean Code Updated"))
                .andExpect(jsonPath("$.cantidadTotal").value(10));
    }

    @Test
    void eliminar_shouldReturn204() throws Exception {
        LibroRequest request = buildLibroRequest("978-0-123456-47-4");
        MvcResult result = mockMvc.perform(post("/api/libros")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();

        Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/libros/" + id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void obtenerPorId_shouldReturnBook() throws Exception {
        LibroRequest request = buildLibroRequest("978-0-123456-47-5");
        MvcResult result = mockMvc.perform(post("/api/libros")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();

        Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/libros/" + id)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("978-0-123456-47-5"));
    }

    private LibroRequest buildLibroRequest(String isbn) {
        return LibroRequest.builder()
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn(isbn)
                .anioPublicacion(2008)
                .genero("Software")
                .cantidadTotal(5)
                .build();
    }

    private String loginAsAdmin() throws Exception {
        LoginRequest login = LoginRequest.builder()
                .email("admin@biblioteca.com")
                .password("admin123")
                .build();

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private String registerAndGetToken(String email) throws Exception {
        RegisterRequest register = RegisterRequest.builder()
                .nombre("Test User")
                .email(email)
                .password("password123")
                .build();

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
