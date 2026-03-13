package com.bayer.cp.agronomicprescription.controllers.odata.model;

import java.util.ArrayList;
import java.util.List;

import com.bayer.cp.agronomicprescription.repositories.entities.CropCodeByMaterialGrp3;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
public class CropCodeResponseDto {

    private List<String> errorMessage = new ArrayList<>();

    private CropCodeByMaterialGrp3 cropCode;
    
}