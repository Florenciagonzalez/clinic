package com.clinic.patient.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatientDTO {
    private Long id;
    @NotBlank
    private String name;
    @NotBlank
    private String lastname;
    @NotNull
    private LocalDate birthDate;
    @NotBlank
    private String dni;
    @NotBlank
    private String tel;
}
