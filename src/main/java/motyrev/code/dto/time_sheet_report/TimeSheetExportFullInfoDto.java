package motyrev.code.dto.time_sheet_report;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
public class TimeSheetExportFullInfoDto implements Comparable<TimeSheetExportFullInfoDto> {
    private String requestNumber;
    private String taskNumber;
    private BigDecimal totalIntensity;
    private String statusName;
    private String fullInfo;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimeSheetExportFullInfoDto that = (TimeSheetExportFullInfoDto) o;
        return Objects.equals(requestNumber, that.requestNumber) &&
                Objects.equals(taskNumber, that.taskNumber) &&
                Objects.equals(statusName, that.statusName) &&
                Objects.equals(fullInfo, that.fullInfo);
    }

    // hashCode() method
    @Override
    public int hashCode() {
        return Objects.hash(requestNumber, taskNumber, statusName, fullInfo);
    }

    @Override
    public int compareTo(TimeSheetExportFullInfoDto o) {
        // First priority: Compare taskNumber (handling nulls)
        if (this.getRequestNumber() == null && o.getRequestNumber() == null) {
            return 0;
        } else if (this.getRequestNumber() == null) {
            return 1; // Non-null comes first
        } else if (o.getRequestNumber() == null) {
            return -1; // Null is considered greater
        }

        int result = this.getRequestNumber().compareTo(o.getRequestNumber());

        // If taskNumber is equal, compare stageTypeName as second priority
        if (result == 0) {
            if (this.getTaskNumber() == null && o.getTaskNumber() == null) {
                return 0;
            } else if (this.getTaskNumber() == null) {
                return 1;
            } else if (o.getTaskNumber() == null) {
                return -1;
            }
            return this.getTaskNumber().compareTo(o.getTaskNumber());
        }

        return result;
    }
}