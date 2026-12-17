package com.clinic.turn.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResponseTurnDTO {
    private Long id;
    private LocalDateTime date;
    private String patientFullname;
    private String patientDni;
    private String treatment;
}
