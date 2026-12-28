package com.kaiky.nfse_automacao.repository;

import com.kaiky.nfse_automacao.model.WebhookEvento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WebhookEventoRepository extends JpaRepository<WebhookEvento, UUID> {

    Optional<WebhookEvento> findByEventoExternoId(String eventoExternoId);

    boolean existsByEventoExternoId(String eventoExternoId);
}
