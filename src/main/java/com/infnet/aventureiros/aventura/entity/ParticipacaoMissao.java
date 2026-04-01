package com.infnet.aventureiros.aventura.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(
    name = "participacoes_missao",
    schema = "aventura",
    uniqueConstraints = @UniqueConstraint(columnNames = {"missao_id", "aventureiro_id"})
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ParticipacaoMissao {

    @EmbeddedId
    private ParticipacaoMissaoId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("missaoId")
    @JoinColumn(name = "missao_id", nullable = false)
    private Missao missao;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("aventureiroId")
    @JoinColumn(name = "aventureiro_id", nullable = false)
    private Aventureiro aventureiro;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "papel_missao", nullable = false, length = 30)
    private PapelMissao papelMissao;

    @DecimalMin("0.0")
    @Column(name = "recompensa_ouro", precision = 12, scale = 2)
    private BigDecimal recompensaOuro;

    @NotNull
    @Column(name = "is_mvp", nullable = false)
    private Boolean mvp;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
        if (mvp == null) mvp = false;
    }
}
