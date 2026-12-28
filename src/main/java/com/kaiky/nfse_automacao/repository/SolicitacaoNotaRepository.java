package com.kaiky.nfse_automacao.repository;

import com.kaiky.nfse_automacao.model.SolicitacaoNota;
import com.kaiky.nfse_automacao.model.StatusSolicitacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SolicitacaoNotaRepository extends JpaRepository<SolicitacaoNota, UUID> {

    Optional<SolicitacaoNota> findByToken(String token);

    List<SolicitacaoNota> findByStatusOrderByCreatedAtDesc(StatusSolicitacao status);

    @Query("""
            SELECT COALESCE(SUM(s.valor), 0)
            FROM SolicitacaoNota s
            WHERE s.status = :status
            """)
    BigDecimal somarValorPorStatus(@Param("status") StatusSolicitacao status);

    @Modifying
    @Query("""
            UPDATE SolicitacaoNota s
            SET s.status = :novoStatus
            WHERE s.status = com.kaiky.nfse_automacao.model.StatusSolicitacao.PENDENTE
              AND s.expiresAt IS NOT NULL
              AND s.expiresAt < :agora
            """)
    int expirarPendentesVencidas(
            @Param("novoStatus") StatusSolicitacao novoStatus,
            @Param("agora") OffsetDateTime agora
    );
}
