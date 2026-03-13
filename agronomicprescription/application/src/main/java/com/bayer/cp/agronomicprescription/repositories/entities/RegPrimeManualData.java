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
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import javax.persistence.GenerationType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

@Entity
@Table(name = "regprime_manual_data")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegPrimeManualData {   

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "regmanual_seq" )
    @SequenceGenerator(name = "regmanual_seq", sequenceName = "regseq", allocationSize = 100)
    private Long id;

    @Size(max = 8)
    @NotBlank
    @Column(name = "reguvp")
    private String regUvp;
   
    
    @Column(name = "regnum")
    private String regNum;

    @Size(max = 6)
    @NotBlank
    @Column(name = "crpcode")
    private String crpCode;

    @Size(max = 100)
    @Column(name = "crpname")
    private String crpName;

    @Size(max = 6)
    @NotBlank
    @Column(name = "trgtcode")
    private String trgtCode;

    @Size(max = 100)
    @Column(name = "trgtname")
    private String trgtName;
   
    @Size(max = 1)
    @Column(name = "third_party")
    private String thirdParty;

    @Column(name = "erdat")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate erDat;
   
    @Size(max = 30)
    @Column(name = "regnum_org")
    private String regnumOrg;
    @Version
    private Integer version;

    @Override
    public int hashCode() {
        return Objects.hash(regUvp.toUpperCase(), regNum.toUpperCase() , crpCode.toUpperCase(), trgtCode.toUpperCase());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        RegPrimeManualData regManualData = (RegPrimeManualData) o;

        return regUvp.toUpperCase().equals(regManualData.getRegUvp().toUpperCase()) && regNum.toUpperCase().equals(regManualData.getRegNum().toUpperCase())
                && crpCode.toUpperCase().equals(regManualData.getCrpCode().toUpperCase()) && (trgtCode.toUpperCase().equals(regManualData.getTrgtCode().toUpperCase()));
    }
   
}
