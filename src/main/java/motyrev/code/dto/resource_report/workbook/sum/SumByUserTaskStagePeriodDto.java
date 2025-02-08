package motyrev.code.dto.resource_report.workbook.sum;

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
@EqualsAndHashCode
public class SumByUserTaskStagePeriodDto {

    private BigDecimal sum;

}