package motyrev.code.dto.resource_report.workbook.task;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CollectionWorkBookTaskSuperDto extends CollectionWorkBookTask {
    private String customerName;
    private String requestNumber;
    private String techActNumber;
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