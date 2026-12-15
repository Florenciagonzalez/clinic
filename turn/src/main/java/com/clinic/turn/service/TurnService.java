package com.clinic.turn.service;

import com.clinic.turn.dto.RequestTurnDTO;
import com.clinic.turn.dto.ResponseTurnDTO;
import com.clinic.turn.mapper.TurnMapper;
import com.clinic.turn.model.Patient;
import com.clinic.turn.model.Turn;
import com.clinic.turn.repository.IPatientAPIClient;
import com.clinic.turn.repository.ITurnRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TurnService implements ITurnService{
    @Autowired
    private ITurnRepository repository;
    @Autowired
    private IPatientAPIClient patientAPIClient;


    @Override
    public List<ResponseTurnDTO> getAllTurns() {
        return repository.findAll().stream().map(TurnMapper::toDTO).toList();
    }

    @Override
    public ResponseTurnDTO findById(Long id) {
        Turn t = repository.findById(id).orElseThrow(() -> new RuntimeException("El turno no pudo ser encontrado."));
        return TurnMapper.toDTO(t);
    }

    @Override
    public List<ResponseTurnDTO> findTurnsByDni(String dni) {
        Patient p = patientAPIClient.findByDni(dni);
        if (p == null) throw new RuntimeException("El paciente con el dni " + dni + " no fue encontrado en el sistema.");
        List<Turn> turns = repository.findByPatientDni(dni);

        if (turns.isEmpty()) throw new RuntimeException("El paciente con el dni " + dni + " no tiene turnos agendados.");

        return turns.stream().map(TurnMapper::toDTO).toList();
    }

    @Override
    public ResponseTurnDTO save(RequestTurnDTO t) {
        Patient p = patientAPIClient.findByDni(t.getDni());
        String fullName = p.getName() + " " + p.getSurname();

        Turn newTurn = Turn.builder()
                .date(t.getDate())
                .patientFullname(fullName)
                .patientDni(t.getDni())
                .treatment(t.getTreatment())
                .build();

        repository.save(newTurn);
        return TurnMapper.toDTO(newTurn);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)){
            throw new RuntimeException("El turno no fue encontrado");
        }
        repository.deleteById(id);
    }

    @Override
    public void update(Long id, ResponseTurnDTO t) {
        Turn updated = Turn.builder()
                .id(t.getId())
                .date(t.getDate())
                .patientFullname(t.getPatientFullname())
                .patientDni(t.getPatientDni())
                .treatment(t.getTreatment())
                .build();

        repository.save(updated);
    }
}
