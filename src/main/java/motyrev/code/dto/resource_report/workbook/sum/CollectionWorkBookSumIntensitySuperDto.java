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
@EqualsAndHashCode(callSuper = true)
public class CollectionWorkBookSumIntensitySuperDto extends CollectionWorkBookSumIntensity {
    private BigDecimal totalIntensity;

}