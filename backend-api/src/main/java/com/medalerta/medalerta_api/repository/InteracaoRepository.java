package com.medalerta.medalerta_api.repository;

import com.medalerta.medalerta_api.model.Interacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InteracaoRepository extends JpaRepository<Interacao, Long> {
}