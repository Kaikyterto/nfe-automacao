package com.kaiky.nfse_automacao.repository;

import com.kaiky.nfse_automacao.model.EmissaoFiscal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmissaoFiscalRepository extends JpaRepository<EmissaoFiscal, UUID> {

    Optional<EmissaoFiscal> findByReferenciaExterna(String referenciaExterna);

    List<EmissaoFiscal> findBySolicitacaoIdOrderByCreatedAtDesc(UUID solicitacaoId);

    Optional<EmissaoFiscal> findTopBySolicitacaoIdOrderByCreatedAtDesc(UUID solicitacaoId);

    @Query("""
            SELECT e
            FROM EmissaoFiscal e
            JOIN FETCH e.solicitacao s
            LEFT JOIN FETCH s.empresaEmitente
            WHERE e.referenciaExterna = :referenciaExterna
            """)
    Optional<EmissaoFiscal> findByReferenciaExternaComSolicitacao(
            @Param("referenciaExterna") String referenciaExterna
    );
}