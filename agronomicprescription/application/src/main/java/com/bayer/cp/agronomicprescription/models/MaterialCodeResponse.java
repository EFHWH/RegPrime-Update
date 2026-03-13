package com.bayer.cp.agronomicprescription.models;

import java.util.List;

import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MaterialCodeResponse {

    @JsonProperty("data")
    private  List<MaterialCodeByMaterialGrp3Grp4> materialCodeByMaterialGrp3Grp4s;

    @JsonProperty("pagination")
    private PageMetaData pageMetaData;
}
