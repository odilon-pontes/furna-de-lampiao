package com.furnadelampiao.dto.caverna;

import java.math.BigDecimal;

public record LocalizacaoResponse(BigDecimal latitude, BigDecimal longitude, String datumGeodesico) {
}
