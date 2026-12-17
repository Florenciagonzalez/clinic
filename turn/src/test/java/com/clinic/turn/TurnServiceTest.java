package com.clinic.turn;

import com.clinic.turn.dto.RequestTurnDTO;
import com.clinic.turn.dto.ResponseTurnDTO;
import com.clinic.turn.exception.BadRequestException;
import com.clinic.turn.exception.PatientNotFoundException;
import com.clinic.turn.exception.ServiceUnavailableException;
import com.clinic.turn.model.Patient;
import com.clinic.turn.model.Turn;
import com.clinic.turn.repository.IPatientAPIClient;
import com.clinic.turn.repository.ITurnRepository;
import com.clinic.turn.service.TurnService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TurnServiceTest {
    @Mock
    private ITurnRepository repository;
    @Mock
    private IPatientAPIClient patientAPIClient;
    @InjectMocks
    private TurnService turnService;

    @Test
    void save_shouldSaveTurn_whenPatientExistsAndDateIsValid(){
        Patient patient = createPatient();
        RequestTurnDTO request = createRequest();

        when(patientAPIClient.findByDni(request.getPatientDni())).thenReturn(patient);

        Turn savedTurn = Turn.builder()
                .id(1L)
                .date(request.getDate())
                .patientFullname("Juan Perez")
                .patientDni("123456")
                .treatment(request.getTreatment())
                .build();

        when(repository.save(any(Turn.class)))
                .thenReturn(savedTurn);

        ResponseTurnDTO response = turnService.save(request);

        assertNotNull(response);
        assertEquals("Juan Perez", response.getPatientFullname());
        assertEquals("123456", response.getPatientDni());
        assertEquals("Consulta oftalmologo", response.getTreatment());
        verify(repository).save(any(Turn.class));
        verify(patientAPIClient).findByDni("123456");
    }

    @Test
    void save_shouldThrowBadRequest_whenDateIsInvalid(){
        Patient patient = createPatient();
        RequestTurnDTO request = createInvalidRequest();

        when(patientAPIClient.findByDni(request.getPatientDni())).thenReturn(patient);

        assertThrows(BadRequestException.class, () -> {
            turnService.save(request);
        });

        verify(repository, never()).save(any(Turn.class));
    }

    @Test
    void save_shouldThrowPatientNotFound_whenPatientDoesntExists(){
        RequestTurnDTO request = createRequest();

        when(patientAPIClient.findByDni("123456"))
                .thenThrow(new PatientNotFoundException("El paciente no existe"));

        assertThrows(PatientNotFoundException.class, () ->
                turnService.save(request));

        verify(repository, never()).save(any(Turn.class));

    }

    @Test
    void save_shouldThrowServiceUnavailable_whenPatientServiceIsUnavailable() {
        RequestTurnDTO request = createRequest();

        when(patientAPIClient.findByDni(request.getPatientDni()))
                .thenThrow(new ServiceUnavailableException("El servicio de pacientes no se encuentra disponible"));

        assertThrows(ServiceUnavailableException.class, () ->
                turnService.save(request));

        verify(repository, never()).save(any(Turn.class));
    }

    private Patient createPatient(){
        return Patient.builder()
                .name("Juan")
                .lastname("Perez")
                .birthDate(LocalDate.of(1995, 10,05))
                .dni("123456")
                .tel("2396478954")
                .build();
    }

    private RequestTurnDTO createRequest() {
       return RequestTurnDTO.builder()
                .patientDni("123456")
                .date(LocalDateTime.now().plusDays(1))
                .treatment("Consulta oftalmologo")
                .build();
    }

    //fecha invalida
    private RequestTurnDTO createInvalidRequest(){
        return RequestTurnDTO.builder()
                .patientDni("123456")
                .date(LocalDateTime.now().minusDays(1))
                .treatment("Consulta oftalmologo")
                .build();
    }


}


