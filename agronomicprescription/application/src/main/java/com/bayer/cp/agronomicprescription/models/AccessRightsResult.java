package com.bayer.cp.agronomicprescription.models;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.sap.cloud.sdk.s4hana.datamodel.odata.adapter.ODataField;

import lombok.Data;
@Data
public class AccessRightsResult {
    @JsonProperty("hasChangeAccess")
    @ODataField(odataName = "hasChangeAccess")
    private Boolean hasChangeAccess;

    @JsonProperty("hasUploadAccess")
    @ODataField(odataName = "hasUploadAccess")
    private Boolean hasUploadAccess;
}