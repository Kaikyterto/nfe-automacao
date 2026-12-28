package com.kaiky.nfse_automacao.repository;

import com.kaiky.nfse_automacao.model.EmpresaEmitente;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpresaEmitenteRepository extends JpaRepository<EmpresaEmitente, UUID> {

    Optional<EmpresaEmitente> findByCnpj(String cnpj);

    Optional<EmpresaEmitente> findByIdAndAtivoTrue(UUID id);

    List<EmpresaEmitente> findAllByAtivoTrueOrderByRazaoSocialAsc();

    boolean existsByCnpj(String cnpj);
}
