package com.bayer.cp.agronomicprescription.controllers.odata.filter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;
@Data
@AllArgsConstructor
@NoArgsConstructor
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "visitor")
@Component
public class QueryProperties {
    
    private Map<String, String> entities;
    private Map<String, String> operators;
    private Map<String, String> properties;
    private Map<String, String> formatprops;
}
