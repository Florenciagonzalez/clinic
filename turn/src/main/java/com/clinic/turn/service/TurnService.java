package com.clinic.turn.service;

import com.clinic.turn.dto.RequestTurnDTO;
import com.clinic.turn.dto.ResponseTurnDTO;
import com.clinic.turn.exception.BadRequestException;
import com.clinic.turn.exception.PatientNotFoundException;
import com.clinic.turn.exception.TurnNotFoundException;
import com.clinic.turn.mapper.TurnMapper;
import com.clinic.turn.model.Patient;
import com.clinic.turn.model.Turn;
import com.clinic.turn.repository.IPatientAPIClient;
import com.clinic.turn.repository.ITurnRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TurnService implements ITurnService{
    private final ITurnRepository repository;
    private final IPatientAPIClient patientAPIClient;

    public TurnService(ITurnRepository repository, IPatientAPIClient patientAPIClient) {
        this.repository = repository;
        this.patientAPIClient = patientAPIClient;
    }

    @Override
    public List<ResponseTurnDTO> getAllTurns() {
        return repository.findAll().stream().map(TurnMapper::toDTO).toList();
    }

    @Override
    public ResponseTurnDTO findById(Long id) {
        Turn t = repository.findById(id).orElseThrow(() -> new TurnNotFoundException("El turno no pudo ser encontrado."));
        return TurnMapper.toDTO(t);
    }

    @Override
    public List<ResponseTurnDTO> findTurnsByDni(String dni) {
        Patient p;
        try {
            p = patientAPIClient.findByDni(dni);
        } catch (FeignException.NotFound e) {
            throw new PatientNotFoundException("El paciente con dni " + dni + " no está registrado.");
        }
        List<Turn> turns = repository.findByPatientDni(dni);

        return turns.stream().map(TurnMapper::toDTO).toList();
    }

    @Override
    public ResponseTurnDTO save(RequestTurnDTO t) {
        Patient p;
        try {
            p = patientAPIClient.findByDni(t.getPatientDni());
        } catch (FeignException.NotFound e){
            throw new PatientNotFoundException("El paciente con dni " + t.getPatientDni() + " no está registrado.");
        }

        String fullName = p.getName() + " " + p.getSurname();

        if (!t.getDate().isAfter(LocalDateTime.now())) throw new BadRequestException("El turno debe tener una fecha válida.");

        Turn newTurn = Turn.builder()
                .date(t.getDate())
                .patientFullname(fullName)
                .patientDni(t.getPatientDni())
                .treatment(t.getTreatment())
                .build();

        return TurnMapper.toDTO(repository.save(newTurn));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)){
            throw new TurnNotFoundException("El turno no fue encontrado");
        }
        repository.deleteById(id);
    }

    @Override
    public ResponseTurnDTO update(Long id, RequestTurnDTO t) {
        Turn updated = repository.findById(id).orElseThrow(() -> new TurnNotFoundException("El turno con el ID " + id + " no fue encontrado."));
        if (!t.getDate().isAfter(LocalDateTime.now())) throw new BadRequestException("Debe ingresar una fecha válida");

        updated.setDate(t.getDate());
        updated.setTreatment(t.getTreatment());

       return TurnMapper.toDTO(repository.save(updated));
    }
}
