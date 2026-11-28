package com.furnadelampiao.model;

import com.furnadelampiao.model.enums.UnidadeFederativa;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Column;

@Embeddable
@Getter
@Setter 
@NoArgsConstructor
@AllArgsConstructor
public class Endereco {
    @Column(name = "logradouro", length = 50)
    private String logradouro;

    @Column(name = "numero", length = 6)
    private String numero;

    @Column(name = "complemento", length = 40)
    private String complemento;

    @Column(name = "bairro", length = 30)
    private String bairro;

    @Column(name = "cidade", length = 30)
    private String cidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "uf", length = 2)
    private UnidadeFederativa uf;

    @Column(name = "cep", length = 9)
    private String cep;
}
