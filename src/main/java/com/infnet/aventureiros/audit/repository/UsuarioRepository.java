package com.infnet.aventureiros.audit.repository;

import com.infnet.aventureiros.audit.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    List<Usuario> findByOrganizacaoId(Long organizacaoId);

    @Query("SELECT DISTINCT u FROM Usuario u JOIN FETCH u.roles r JOIN FETCH r.permissions WHERE u.id = :id")
    Optional<Usuario> findByIdWithRolesAndPermissions(@Param("id") Long id);
}
