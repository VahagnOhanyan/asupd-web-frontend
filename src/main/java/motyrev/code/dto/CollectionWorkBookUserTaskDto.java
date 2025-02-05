package motyrev.code.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class CollectionWorkBookUserTaskDto {
    private String userIdNumber;
    private String userFullname;
    private String customerName;
    private String requestNumber;
    private String taskNumber;
    private BigDecimal taskPaIntensity;
    private BigDecimal taskTzIntensity;
    private String taskUomName;
    private BigDecimal taskUnitPlan;
    private BigDecimal taskUnitFact;
    private String statusName;
    private Boolean taskOut;
    private String projectName;
    private String contractNumber;


}