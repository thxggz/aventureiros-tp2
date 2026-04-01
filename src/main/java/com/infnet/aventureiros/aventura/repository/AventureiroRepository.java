package com.infnet.aventureiros.aventura.repository;

import com.infnet.aventureiros.aventura.entity.Aventureiro;
import com.infnet.aventureiros.aventura.entity.ClasseAventureiro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AventureiroRepository extends JpaRepository<Aventureiro, Long> {

    @Query("""
        SELECT a FROM Aventureiro a
        WHERE (:ativo IS NULL OR a.ativo = :ativo)
          AND (:classe IS NULL OR a.classe = :classe)
          AND (:nivelMinimo IS NULL OR a.nivel >= :nivelMinimo)
        """)
    Page<Aventureiro> findWithFilters(
        @Param("ativo") Boolean ativo,
        @Param("classe") ClasseAventureiro classe,
        @Param("nivelMinimo") Integer nivelMinimo,
        Pageable pageable
    );

    @Query("""
        SELECT a FROM Aventureiro a
        WHERE LOWER(a.nome) LIKE LOWER(CONCAT('%', :nome, '%'))
        """)
    Page<Aventureiro> findByNomeContainingIgnoreCase(@Param("nome") String nome, Pageable pageable);

    @Query("""
        SELECT DISTINCT a FROM Aventureiro a
        LEFT JOIN FETCH a.companheiro
        LEFT JOIN FETCH a.participacoes p
        LEFT JOIN FETCH p.missao
        WHERE a.id = :id
        """)
    Optional<Aventureiro> findByIdCompleto(@Param("id") Long id);

    @Query("SELECT COUNT(p) FROM ParticipacaoMissao p WHERE p.aventureiro.id = :aventureiroId")
    Long countParticipacoes(@Param("aventureiroId") Long aventureiroId);
}
