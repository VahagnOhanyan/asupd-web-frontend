package motyrev.code.dto.tasks.all_pm;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@AllArgsConstructor
public class TasksAllPmDto {
    private Integer userId;

    private Integer taskUserId;

    private Integer uteUserId;

    private Integer taskId;

    private String customerName;

    private String contractNumber;

    private String projectName;

    private String requestNumber;

    private String techActNumber;

    private String taskNumber;

    private String taskName;

    private LocalDate taskIncomeDate;

    private BigDecimal intensity;

    private BigDecimal outsource;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal taskPaIntensity;

    private BigDecimal taskTzIntensity;

    private String taskUomName;

    private BigDecimal taskUnitPlan;

    private BigDecimal taskUnitFact;

    private Boolean taskOut;

    private String statusName;

    private Boolean hasIndPlan;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TasksAllPmDto)) return false;
        TasksAllPmDto that = (TasksAllPmDto) o;
        return Objects.equals(taskId, that.taskId) && Objects.equals(customerName, that.customerName) && Objects.equals(contractNumber, that.contractNumber) && Objects.equals(projectName, that.projectName) && Objects.equals(requestNumber, that.requestNumber) && Objects.equals(techActNumber, that.techActNumber) && Objects.equals(taskNumber, that.taskNumber) && Objects.equals(taskName, that.taskName) && Objects.equals(taskIncomeDate, that.taskIncomeDate) && Objects.equals(intensity, that.intensity) && Objects.equals(outsource, that.outsource) && Objects.equals(startDate, that.startDate) && Objects.equals(endDate, that.endDate) && Objects.equals(taskPaIntensity, that.taskPaIntensity) && Objects.equals(taskTzIntensity, that.taskTzIntensity) && Objects.equals(taskUomName, that.taskUomName) && Objects.equals(taskUnitPlan, that.taskUnitPlan) && Objects.equals(taskUnitFact, that.taskUnitFact) && Objects.equals(taskOut, that.taskOut) && Objects.equals(statusName, that.statusName) && Objects.equals(hasIndPlan, that.hasIndPlan);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskId, customerName, contractNumber, projectName, requestNumber, techActNumber, taskNumber, taskName, taskIncomeDate, intensity, outsource, startDate, endDate, taskPaIntensity, taskTzIntensity, taskUomName, taskUnitPlan, taskUnitFact, taskOut, statusName, hasIndPlan);
    }
/*   @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TasksAllPmDto)) return false;
        TasksAllPmDto that = (TasksAllPmDto) o;
        return Objects.equals(taskId, that.taskId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(taskId);
    }*/
}