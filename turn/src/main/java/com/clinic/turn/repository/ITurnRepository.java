package com.clinic.turn.repository;

import com.clinic.turn.model.Turn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ITurnRepository extends JpaRepository<Turn, Long> {
    List<Turn> findByPatientDni(String patientDni);
}
