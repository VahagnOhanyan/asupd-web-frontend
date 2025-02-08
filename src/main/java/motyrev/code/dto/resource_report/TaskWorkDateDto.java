package motyrev.code.dto.resource_report;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class TaskWorkDateDto {
    private LocalDate dailyWorkDate;
    private Integer taskId;

}