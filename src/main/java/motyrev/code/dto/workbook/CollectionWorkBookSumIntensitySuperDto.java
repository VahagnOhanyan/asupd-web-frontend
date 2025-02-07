package motyrev.code.dto.workbook;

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
public class CollectionWorkBookSumIntensitySuperDto {

    private BigDecimal totalIntensity;

}