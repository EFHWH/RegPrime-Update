package com.bayer.cp.agronomicprescription.controllers.odata.model;

import com.sap.cloud.sdk.service.prov.api.annotations.Key;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class MaterialGrp3CodeToDesc {
   
    @Key
    String mvGr3;
    String desc3En;
    String desc3En_upper;
    String desc3Pt_upper;
    String desc3Pt;
    
}
