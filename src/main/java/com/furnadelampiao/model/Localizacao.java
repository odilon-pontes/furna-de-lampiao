package com.furnadelampiao.model;

import lombok.*;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;


@Embeddable
@Getter
@Setter 
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Localizacao {

    @Column(name = "latitude", nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(name = "datum_geodesico", nullable = false, length = 20)
    private String datumGeodesico;
}