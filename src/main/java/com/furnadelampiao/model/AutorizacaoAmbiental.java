package com.furnadelampiao.model;

import com.furnadelampiao.model.enums.SituacaoAutorizacao;
import lombok.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "tb_autorizacao_ambiental")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AutorizacaoAmbiental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "num", nullable = false)
    private Integer num;

    @Column(name = "orgao_emissor", nullable = false, length = 50)
    private String orgaoEmissor;

    @Column(name = "data_emissao", nullable = false)
    private LocalDate dataEmissao;

    @Column(name = "validade", nullable = false)
    private LocalDate validade;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false, length = 20)
    private SituacaoAutorizacao situacao;

    @Column(name = "observacoes", length = 500)
    private String observacoes;

    @Basic(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "arquivo_pdf_assinado", columnDefinition = "bytea")
    private byte[] arquivoPdfAssinado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expedicao_id", nullable = false)
    private Expedicao expedicao;
}
