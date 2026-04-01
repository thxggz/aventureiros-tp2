package com.infnet.aventureiros.aventura.repository;

import com.infnet.aventureiros.aventura.entity.ParticipacaoMissao;
import com.infnet.aventureiros.aventura.entity.ParticipacaoMissaoId;
import com.infnet.aventureiros.aventura.entity.StatusMissao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface ParticipacaoMissaoRepository extends JpaRepository<ParticipacaoMissao, ParticipacaoMissaoId> {

    @Query("""
        SELECT
            a.id,
            a.nome,
            COUNT(p) AS totalParticipacoes,
            COALESCE(SUM(p.recompensaOuro), 0) AS totalRecompensa,
            SUM(CASE WHEN p.mvp = true THEN 1 ELSE 0 END) AS totalDestaques
        FROM ParticipacaoMissao p
        JOIN p.aventureiro a
        JOIN p.missao m
        WHERE (:dataInicio IS NULL OR m.dataInicio >= :dataInicio)
          AND (:dataFim IS NULL OR m.dataTermino <= :dataFim)
          AND (:status IS NULL OR m.status = :status)
        GROUP BY a.id, a.nome
        ORDER BY totalParticipacoes DESC, totalRecompensa DESC
        """)
    List<Object[]> findRankingParticipacao(
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim,
            @Param("status") StatusMissao status
    );

    @Query("""
        SELECT
            m.id,
            m.titulo,
            m.status,
            m.nivelPerigo,
            COUNT(p) AS totalParticipantes,
            COALESCE(SUM(p.recompensaOuro), 0) AS totalRecompensas
        FROM Missao m
        LEFT JOIN m.participacoes p
        GROUP BY m.id, m.titulo, m.status, m.nivelPerigo
        ORDER BY m.id
        """)
    List<Object[]> findRelatorioMissoes(
            @Param("dataInicio") OffsetDateTime dataInicio,
            @Param("dataFim") OffsetDateTime dataFim
    );
}