package com.bayer.cp.agronomicprescription.repositories.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CropDtoFromRegPrime {

    private String crpCode;

    private String crpName;

}  
