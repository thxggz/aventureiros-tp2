package com.infnet.aventureiros.aventura.repository;

import com.infnet.aventureiros.aventura.entity.Missao;
import com.infnet.aventureiros.aventura.entity.NivelPerigo;
import com.infnet.aventureiros.aventura.entity.StatusMissao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface MissaoRepository extends JpaRepository<Missao, Long> {

    @Query("""
        SELECT m FROM Missao m
        WHERE (:status IS NULL OR m.status = :status)
          AND (:nivelPerigo IS NULL OR m.nivelPerigo = :nivelPerigo)
          AND (:dataInicio IS NULL OR m.dataInicio >= :dataInicio)
          AND (:dataFim IS NULL OR m.dataTermino <= :dataFim)
        """)
    Page<Missao> findWithFilters(
        @Param("status") StatusMissao status,
        @Param("nivelPerigo") NivelPerigo nivelPerigo,
        @Param("dataInicio") LocalDate dataInicio,
        @Param("dataFim") LocalDate dataFim,
        Pageable pageable
    );

    @Query("""
        SELECT DISTINCT m FROM Missao m
        LEFT JOIN FETCH m.participacoes p
        LEFT JOIN FETCH p.aventureiro
        WHERE m.id = :id
        """)
    Optional<Missao> findByIdComParticipantes(@Param("id") Long id);
}
