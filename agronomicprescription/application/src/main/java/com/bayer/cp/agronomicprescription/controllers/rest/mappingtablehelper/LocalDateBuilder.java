package com.bayer.cp.agronomicprescription.controllers.rest.mappingtablehelper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class LocalDateBuilder {

    private LocalDate localDate;

    private String dateFormat = "yyyy-MM-dd";

    public LocalDateBuilder(String dateFormat) {
        this.dateFormat = dateFormat;
    }

    public LocalDateBuilder buildLocalDate(String givenDate) {
        LocalDateBuilder localDateBuilder = new LocalDateBuilder();
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(this.dateFormat);
        try {
            this.localDate = LocalDate.parse(givenDate, formatter);
            localDateBuilder.setLocalDate(this.localDate);
        } catch (DateTimeParseException e) {
            localDateBuilder.setLocalDate(null);
        }
        return localDateBuilder;
    }

}