package com.clinic.patient.service;

import com.clinic.patient.dto.PatientDTO;
import com.clinic.patient.exception.PatientNotFoundException;
import com.clinic.patient.mapper.PatientMapper;
import com.clinic.patient.model.Patient;
import com.clinic.patient.repository.IPatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService implements IPatientService{
    private final IPatientRepository repository;

    public PatientService(IPatientRepository repository){
        this.repository = repository;
    }

    @Override
    public List<PatientDTO> getAllPatients() {
        return repository.findAll().stream().map(PatientMapper::toDTO).toList();
    }

    @Override
    public PatientDTO save(PatientDTO p) {
        Patient patient = Patient.builder()
                .name(p.getName())
                .lastname(p.getLastname())
                .birthDate(p.getBirthDate())
                .dni(p.getDni())
                .tel(p.getTel())
                .build();

        return PatientMapper.toDTO(repository.save(patient));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)){
            throw new PatientNotFoundException("El paciente con el id " + id + " no fue encontrado");
        }
       repository.deleteById(id);
    }

    @Override
    public PatientDTO findById(Long id) {
        Patient p = repository.findById(id).orElseThrow(() -> new PatientNotFoundException("El paciente con el id " + id + " no fue encontrado"));
        return PatientMapper.toDTO(p);
    }

    @Override
    public PatientDTO update(PatientDTO p, Long id) {
        Patient updated = repository.findById(id).orElseThrow(() -> new PatientNotFoundException("El paciente con el id " + id + " no fue encontrado"));

        updated.setName(p.getName());
        updated.setLastname(p.getLastname());
        updated.setBirthDate(p.getBirthDate());
        updated.setDni(p.getDni());
        updated.setTel(p.getTel());

        repository.save(updated);
        return PatientMapper.toDTO(updated);
    }

    @Override
    public PatientDTO findByDni(String dni) {
        Patient p = repository.findByDni(dni);

        if(p == null) throw new PatientNotFoundException("El paciente con el dni " + dni + " no fue encontrado");
        return PatientMapper.toDTO(p);
    }
}
