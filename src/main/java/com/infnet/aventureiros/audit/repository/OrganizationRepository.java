package com.infnet.aventureiros.audit.repository;

import com.infnet.aventureiros.audit.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    Optional<Organization> findByNome(String nome);
}
