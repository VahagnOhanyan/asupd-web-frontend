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
        return Objects.equals(taskId, that.taskId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(taskId);
    }
}