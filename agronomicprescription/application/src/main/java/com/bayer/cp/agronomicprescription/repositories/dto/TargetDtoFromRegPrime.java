package com.bayer.cp.agronomicprescription.repositories.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TargetDtoFromRegPrime {

    private String trgtCode;

    private String trgtName;
}
