package motyrev.code.dto.resource_report.workbook.task;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public abstract class CollectionWorkBookTask {
    String customerName;
    String requestNumber;
    String techActNumber;
    String taskNumber;
    BigDecimal taskPaIntensity;
    BigDecimal taskTzIntensity;
    String taskUomName;
    BigDecimal taskUnitPlan;
    BigDecimal taskUnitFact;
    String statusName;
    Boolean taskOut;
    String projectName;
    String contractNumber;
}
