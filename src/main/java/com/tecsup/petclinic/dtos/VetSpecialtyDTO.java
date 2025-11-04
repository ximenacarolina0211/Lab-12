package com.tecsup.petclinic.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VetSpecialtyDTO {
    private Integer vetId;
    private Integer specialtyId;
    private String certificationDate; // ISO-8601 yyyy-MM-dd
    private Integer yearsExperience;
    private Boolean isPrimary;
    private String notes;
}
