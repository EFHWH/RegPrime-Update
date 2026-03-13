package com.bayer.cp.agronomicprescription.repositories.entities;

import java.time.LocalDate;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.persistence.GenerationType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

@Entity
@Table(name = "regprime_data")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegPrimeData {
   
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "regprime_seq" )
    @SequenceGenerator(name = "regprime_seq", sequenceName = "regseq", allocationSize = 100)
    private Long id;
    
    @Column(name = "reguvp")
    private String regUvp;
    @Column(name = "regnum")
    private String regNum;
    @Column(name = "crpcode")
    private String crpCode;
    @Column(name = "crpname")
    private String crpName;
    @Column(name = "trgtcode")
    private String trgtCode;
    @Column(name = "trgtname")    
    private String trgtName;
    @Column(name = "third_party")
    private String thirdParty;
    @Column(name = "erdat")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate erDat;
    @Column(name = "regnum_org")
    private String regnumOrg;
    @Version
    private Integer version;   

    @Override
    public int hashCode() {
        return Objects.hash(regUvp.toUpperCase(), regNum.toUpperCase(), crpCode.toUpperCase(), trgtCode.toUpperCase());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        RegPrimeData regPrimeData = (RegPrimeData) o;
        return regUvp.toUpperCase().equals(regPrimeData.getRegUvp().toUpperCase()) && regNum.toUpperCase().equals(regPrimeData.getRegNum().toUpperCase())
                && crpCode.toUpperCase().equals(regPrimeData.getCrpCode().toUpperCase()) && (trgtCode.toUpperCase().equals(regPrimeData.getTrgtCode().toUpperCase()));
    }
    

}
