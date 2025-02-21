package motyrev.code.dto.time_sheet_report;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
public class CrossTabTimeSheetProjectExportDto implements Comparable<CrossTabTimeSheetProjectExportDto> {
    private Long id;

    private String taskNumber;

    private String stageTypeName;

    private BigDecimal day1;
    private BigDecimal day2;
    private BigDecimal day3;
    private BigDecimal day4;
    private BigDecimal day5;
    private BigDecimal day6;
    private BigDecimal day7;
    private BigDecimal day8;
    private BigDecimal day9;
    private BigDecimal day10;
    private BigDecimal day11;
    private BigDecimal day12;
    private BigDecimal day13;
    private BigDecimal day14;
    private BigDecimal day15;
    private BigDecimal day16;
    private BigDecimal day17;
    private BigDecimal day18;
    private BigDecimal day19;
    private BigDecimal day20;
    private BigDecimal day21;
    private BigDecimal day22;
    private BigDecimal day23;
    private BigDecimal day24;
    private BigDecimal day25;
    private BigDecimal day26;
    private BigDecimal day27;
    private BigDecimal day28;
    private BigDecimal day29;
    private BigDecimal day30;
    private BigDecimal day31;


    // Method to sum all days
    public BigDecimal sumAllDays() {
        return day1.add(day2).add(day3).add(day4).add(day5)
                .add(day6).add(day7).add(day8).add(day9).add(day10)
                .add(day11).add(day12).add(day13).add(day14).add(day15)
                .add(day16).add(day17).add(day18).add(day19).add(day20)
                .add(day21).add(day22).add(day23).add(day24).add(day25)
                .add(day26).add(day27).add(day28).add(day29).add(day30)
                .add(day31);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CrossTabTimeSheetProjectExportDto)) return false;
        CrossTabTimeSheetProjectExportDto that = (CrossTabTimeSheetProjectExportDto) o;
        return Objects.equals(taskNumber, that.taskNumber) && Objects.equals(stageTypeName, that.stageTypeName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskNumber, stageTypeName);
    }

    @Override
    public int compareTo(CrossTabTimeSheetProjectExportDto o) {
        // First priority: Compare taskNumber (handling nulls)
        if (this.getTaskNumber() == null && o.getTaskNumber() == null) {
            return 0;
        } else if (this.getTaskNumber() == null) {
            return 1; // Non-null comes first
        } else if (o.getTaskNumber() == null) {
            return -1; // Null is considered greater
        }

        int result = this.getTaskNumber().compareTo(o.getTaskNumber());

        // If taskNumber is equal, compare stageTypeName as second priority
        if (result == 0) {
            if (this.getStageTypeName() == null && o.getStageTypeName() == null) {
                return 0;
            } else if (this.getStageTypeName() == null) {
                return 1;
            } else if (o.getStageTypeName() == null) {
                return -1;
            }
            return this.getStageTypeName().compareTo(o.getStageTypeName());
        }

        return result;
    }

}
