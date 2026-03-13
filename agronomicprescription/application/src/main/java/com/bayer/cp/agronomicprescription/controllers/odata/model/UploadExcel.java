package com.bayer.cp.agronomicprescription.controllers.odata.model;


import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UploadExcel {
    
    @JsonProperty("payload")
    private String payload;
    
    @JsonProperty("entityName")
    private String entityName;

}
