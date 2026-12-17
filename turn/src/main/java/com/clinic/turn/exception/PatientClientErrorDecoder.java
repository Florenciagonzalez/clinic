package com.clinic.turn.exception;

import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

@Component
public class PatientClientErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String methodKey, Response response) {
        switch ((response.status())) {
            case 404:
                return new PatientNotFoundException("No se encontró el paciente solicitado."
                );

            case 400:
                return new BadRequestException("La solicitud al servicio de pacientes es inválida."
                );

            default:
                return new ServiceUnavailableException("El servicio de pacientes no se encuentra disponible"
                );

        }
    }
}
