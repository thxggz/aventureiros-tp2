package com.infnet.aventureiros.audit;

import com.infnet.aventureiros.audit.entity.Organization;
import com.infnet.aventureiros.audit.entity.Role;
import com.infnet.aventureiros.audit.entity.Usuario;
import com.infnet.aventureiros.audit.repository.OrganizationRepository;
import com.infnet.aventureiros.audit.repository.RoleRepository;
import com.infnet.aventureiros.audit.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("Parte 1 — Mapeamento do Schema Audit")
class AuditMappingTest {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private OrganizationRepository organizationRepository;
    @Autowired private RoleRepository roleRepository;

    @Test
    @DisplayName("Deve carregar usuários existentes do banco legado")
    void deveCarregarUsuarios() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        assertThat(usuarios).isNotEmpty();
        usuarios.forEach(u -> System.out.println(">>> " + u.getNome() + " | " + u.getEmail()));
    }

    @Test
    @DisplayName("Deve carregar organização associada ao usuário")
    void deveCarregarOrganizacaoDoUsuario() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        assertThat(usuarios).isNotEmpty();
        Organization org = usuarios.get(0).getOrganizacao();
        assertThat(org).isNotNull();
        System.out.println(">>> Usuário: " + usuarios.get(0).getNome() + " → Org: " + org.getNome());
    }

    @Test
    @DisplayName("Deve carregar roles com suas permissions")
    void deveCarregarRolesComPermissions() {
        List<Role> roles = roleRepository.findAllWithPermissions();
        assertThat(roles).isNotEmpty();
        roles.forEach(r -> {
            System.out.println(">>> Role: " + r.getNome());
            r.getPermissions().forEach(p -> System.out.println("    - " + p.getCode()));
        });
    }

    @Test
    @DisplayName("Deve carregar usuário com roles e permissions via JOIN FETCH")
    void deveCarregarUsuarioComRolesEPermissions() {
        Long id = usuarioRepository.findAll().get(0).getId();
        Optional<Usuario> result = usuarioRepository.findByIdWithRolesAndPermissions(id);
        assertThat(result).isPresent();
        Usuario u = result.get();
        System.out.println(">>> Usuário: " + u.getNome());
        u.getRoles().forEach(r -> {
            System.out.println("  Role: " + r.getNome());
            r.getPermissions().forEach(p -> System.out.println("    Permission: " + p.getCode()));
        });
    }

    @Test
    @DisplayName("Deve persistir novo usuário associado a organização existente")
    void devePersistirNovoUsuario() {
        Organization org = organizationRepository.findAll().get(0);
        Usuario novo = Usuario.builder()
                .organizacao(org)
                .nome("Aventureiro Teste")
                .email("teste.tp2@infnet.com")
                .senhaHash("hash123")
                .status("ATIVO")
                .build();
        Usuario salvo = usuarioRepository.saveAndFlush(novo);
        assertThat(salvo.getId()).isNotNull();
        System.out.println(">>> Salvo id=" + salvo.getId() + " org=" + org.getNome());
    }
}