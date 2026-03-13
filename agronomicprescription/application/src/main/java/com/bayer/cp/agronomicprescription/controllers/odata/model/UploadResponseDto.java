package com.bayer.cp.agronomicprescription.controllers.odata.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sap.cloud.sdk.s4hana.datamodel.odata.adapter.ODataField;

import lombok.Data;

@Data
public class UploadResponseDto {
    
    @JsonProperty("data")
    @ODataField(odataName = "data")    
    private String data;
}