package motyrev.code.dto.rractr;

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
public class ResourceReportActivityReqPmDto extends ResourceReportActivityReqAbstract {
    private String userIdNumber;
    private Integer requestId;
    private BigDecimal totalIntensity;


}