package com.francofloresntt.userapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public class PhoneDTO {

    @Schema(example = "987654321")
    @NotBlank(message = "El número no puede estar vacío")
    private String number;

    @Schema(example = "2")
    @NotBlank(message = "El código de ciudad no puede estar vacío")
    private String citycode;

    @Schema(example = "56")
    @NotBlank(message = "El código de país no puede estar vacío")
    private String countrycode;

    // Getters y setters
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }

    public String getCitycode() { return citycode; }
    public void setCitycode(String citycode) { this.citycode = citycode; }

    public String getCountrycode() { return countrycode; }
    public void setCountrycode(String countrycode) { this.countrycode = countrycode; }
}
