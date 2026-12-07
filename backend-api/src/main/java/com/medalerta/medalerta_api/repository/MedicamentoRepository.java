package com.medalerta.medalerta_api.repository;

import com.medalerta.medalerta_api.model.Medicamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {
}