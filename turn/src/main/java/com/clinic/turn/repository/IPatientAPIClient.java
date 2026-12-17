package com.clinic.turn.repository;

import com.clinic.turn.configuration.PatientFeignConfig;
import com.clinic.turn.model.Patient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "patient-service",
configuration = PatientFeignConfig.class)
public interface IPatientAPIClient {
    @GetMapping("api/patients/dni/{dni}")
    Patient findByDni(@PathVariable("dni") String dni);
}
