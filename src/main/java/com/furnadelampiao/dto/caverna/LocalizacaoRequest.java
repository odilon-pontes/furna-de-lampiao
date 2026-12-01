package com.furnadelampiao.dto.caverna;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;


@JsonIgnoreProperties(ignoreUnknown = false)
public record LocalizacaoRequest(
        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") @Digits(integer = 3, fraction = 6)
        BigDecimal latitude,

        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") @Digits(integer = 3, fraction = 6)
        BigDecimal longitude,

        @NotBlank @Size(max = 20)
        String datumGeodesico) {
}
