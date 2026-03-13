package com.bayer.cp.agronomicprescription.controllers.odata.model;

import com.sap.cloud.sdk.service.prov.api.annotations.Key;

import lombok.Builder;

@Builder
public class MaterialNumAndDesc {
    
@Key
String matNr;
String makTx;

public String getMatNr() {
    return matNr;
}
public void setMatNr(String matNr) {
    this.matNr = matNr;
}


public String getMakTx() {
    return makTx;
}
public void setMakTx(String makTx) {
    this.makTx = makTx;
}


}
