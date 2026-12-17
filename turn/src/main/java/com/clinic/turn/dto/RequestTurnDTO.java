package com.clinic.turn.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RequestTurnDTO {
    @NotNull
    private LocalDateTime date;
    @NotBlank
    private String treatment;
    @NotBlank
    private String patientDni;
}
