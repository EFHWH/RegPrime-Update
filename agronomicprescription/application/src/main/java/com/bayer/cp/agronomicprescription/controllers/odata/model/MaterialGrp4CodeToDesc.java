package com.bayer.cp.agronomicprescription.controllers.odata.model;

import com.sap.cloud.sdk.service.prov.api.annotations.Key;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class MaterialGrp4CodeToDesc {
    @Key
    String mvGr4;
    String desc4En;
    String desc4Pt;
    String desc4En_upper;
    String desc4Pt_upper;
}
