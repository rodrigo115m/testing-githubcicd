package com.francofloresntt.userapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.francofloresntt.userapi.dto.UserRequestDTO;
import com.francofloresntt.userapi.dto.UserResponseDTO;
import com.francofloresntt.userapi.exception.BusinessException;
import com.francofloresntt.userapi.service.UserServiceImpl;
import com.francofloresntt.userapi.util.JwtAuthFilter;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)   // 🚀 SOLO carga el controlador
@AutoConfigureMockMvc(addFilters = false) // 🚀 ignora filtros de seguridad
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // 🚀 Mockeamos dependencias externas
    @MockBean
    private UserServiceImpl userService;

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    // -------------------------
    // POST /api/users/register
    // -------------------------

    @Test
    void testRegistroUsuario_Exitoso() throws Exception {
        UserRequestDTO request = new UserRequestDTO();
        request.setName("Franco");
        request.setEmail("franco@correo.cl");
        request.setPassword("Password12");

        UserResponseDTO response = new UserResponseDTO();
        response.setId(UUID.randomUUID());
        response.setCreated(LocalDateTime.now());
        response.setModified(LocalDateTime.now());
        response.setLastLogin(LocalDateTime.now());
        response.setToken("token123");
        response.setActive(true);

        when(userService.register(Mockito.any(UserRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.token").value("token123"));
    }

    @Test
    void testCorreoFormatoInvalido() throws Exception {
        String json = """
            { "name":"Franco", "email":"correo-invalido", "password":"Password12", "phones":[] }
            """;

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El correo debe tener un formato válido"));
    }

    @Test
    void testPasswordInvalida() throws Exception {
        String json = """
            { "name":"Franco", "email":"franco@correo.cl", "password":"simple", "phones":[] }
            """;

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Contraseña insegura: debe tener al menos una mayúscula, letras minúsculas y dos números"));
    }

    @Test
    void testEmailDuplicado_DataIntegrity() throws Exception {
        UserRequestDTO request = new UserRequestDTO();
        request.setName("Franco");
        request.setEmail("franco@correo.cl");
        request.setPassword("Password12");

        when(userService.register(Mockito.any(UserRequestDTO.class)))
                .thenThrow(new DataIntegrityViolationException("Unique constraint"));

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El correo ya está registrado"));
    }

    // -------------------------
    // GET /api/users/{id}
    // -------------------------

    @Test
    void testGetById_Exitoso() throws Exception {
        UUID id = UUID.randomUUID();

        UserResponseDTO response = new UserResponseDTO();
        response.setId(id);
        response.setCreated(LocalDateTime.now());
        response.setModified(LocalDateTime.now());
        response.setLastLogin(LocalDateTime.now());
        response.setToken("token-abc");
        response.setActive(true);

        when(userService.getById(id)).thenReturn(response);

        mockMvc.perform(get("/api/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void testGetById_NoEncontrado() throws Exception {
        UUID id = UUID.randomUUID();
        when(userService.getById(id))
                .thenThrow(new BusinessException("Usuario no encontrado", HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/users/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Usuario no encontrado"));
    }

    // -------------------------
    // PUT /api/users/{id}
    // -------------------------

    @Test
    void testPut_Exitoso() throws Exception {
        UUID id = UUID.randomUUID();

        UserRequestDTO req = new UserRequestDTO();
        req.setName("Nombre PUT");
        req.setEmail("put@correo.cl");
        req.setPassword("Abc12345");

        UserResponseDTO res = new UserResponseDTO();
        res.setId(id);
        res.setCreated(LocalDateTime.now().minusDays(1));
        res.setModified(LocalDateTime.now());
        res.setLastLogin(LocalDateTime.now().minusHours(1));
        res.setToken("jwt-put");
        res.setActive(true);

        when(userService.update(Mockito.eq(id), Mockito.any(UserRequestDTO.class))).thenReturn(res);

        mockMvc.perform(put("/api/users/{id}", id)
                        .header("Authorization", "Bearer jwt-put")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.token").value("jwt-put"));
    }

    @Test
    void testPut_EmailDuplicado() throws Exception {
        UUID id = UUID.randomUUID();

        UserRequestDTO req = new UserRequestDTO();
        req.setName("Nombre PUT");
        req.setEmail("yaexiste@correo.cl");
        req.setPassword("Abc12345");

        when(userService.update(Mockito.eq(id), Mockito.any(UserRequestDTO.class)))
                .thenThrow(new BusinessException("El correo ya está registrado", HttpStatus.CONFLICT));

        mockMvc.perform(put("/api/users/{id}", id)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El correo ya está registrado"));
    }

    @Test
    void testPut_UsuarioInactivo() throws Exception {
        UUID id = UUID.randomUUID();

        UserRequestDTO req = new UserRequestDTO();
        req.setName("Nombre PUT");
        req.setEmail("put@correo.cl");
        req.setPassword("Abc12345");

        when(userService.update(Mockito.eq(id), Mockito.any(UserRequestDTO.class)))
                .thenThrow(new BusinessException("Usuario inactivo", HttpStatus.CONFLICT));

        mockMvc.perform(put("/api/users/{id}", id)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Usuario inactivo"));
    }

    // -------------------------
    // PATCH /api/users/{id}
    // -------------------------

    @Test
    void testPatch_Exitoso() throws Exception {
        UUID id = UUID.randomUUID();

        String patchJson = """
            {
              "name": "Nombre PATCH",
              "password": "Abc12345",
              "phones": [{ "number":"7654321","citycode":"2","countrycode":"56"}]
            }
            """;

        UserResponseDTO res = new UserResponseDTO();
        res.setId(id);
        res.setCreated(LocalDateTime.now().minusDays(1));
        res.setModified(LocalDateTime.now());
        res.setLastLogin(LocalDateTime.now().minusHours(1));
        res.setToken("jwt-patch");
        res.setActive(true);

        when(userService.patch(Mockito.eq(id), Mockito.anyMap())).thenReturn(res);

        mockMvc.perform(patch("/api/users/{id}", id)
                        .header("Authorization", "Bearer jwt-patch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.token").value("jwt-patch"));
    }

    @Test
    void testPatch_EmailDuplicado() throws Exception {
        UUID id = UUID.randomUUID();
        String patchJson = """
            { "email": "yaexiste@correo.cl" }
            """;

        when(userService.patch(Mockito.eq(id), Mockito.anyMap()))
                .thenThrow(new BusinessException("El correo ya está registrado", HttpStatus.CONFLICT));

        mockMvc.perform(patch("/api/users/{id}", id)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El correo ya está registrado"));
    }

    // -------------------------
    // DELETE /api/users/{id}
    // -------------------------

    @Test
    void testDelete_Exitoso() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/users/{id}", id)
                        .header("Authorization", "Bearer token"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDelete_NoExiste() throws Exception {
        UUID id = UUID.randomUUID();

        Mockito.doThrow(new BusinessException("Usuario no encontrado", HttpStatus.NOT_FOUND))
                .when(userService).deactivate(Mockito.eq(id));

        mockMvc.perform(delete("/api/users/{id}", id)
                        .header("Authorization", "Bearer token"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Usuario no encontrado"));
    }
}
