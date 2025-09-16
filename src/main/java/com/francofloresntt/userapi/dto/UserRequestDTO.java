package com.francofloresntt.userapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;

public class UserRequestDTO {

    @Schema(example = "Franco Flores")
    @NotBlank(message = "El nombre no puede estar vacío")
    private String name;

    @Schema(example = "franco.flores@mail.com")
    @NotBlank(message = "El email no puede estar vacío")
    @Pattern(
            regexp = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$",
            message = "El correo debe tener un formato válido"
    )
    private String email;

    @Schema(example = "Password123")
    @NotBlank(message = "La contraseña no puede estar vacía")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=(?:.*\\d){2,}).+$",
            message = "Contraseña insegura: debe tener al menos una mayúscula, letras minúsculas y dos números"
    )
    private String password;

    @Schema(example = "[{\"number\":\"987654321\",\"citycode\":\"2\",\"countrycode\":\"56\"}]")
    private List<PhoneDTO> phones;

    // Getters y setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public List<PhoneDTO> getPhones() { return phones; }
    public void setPhones(List<PhoneDTO> phones) { this.phones = phones; }
}
