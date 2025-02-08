package motyrev.code.dto.resource_report.rract;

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
public class ResourceReportActivityDto extends ResourceReportActivityAbstract {

    private String userIdNumber;

    private Integer projectId;

    private BigDecimal totalIntensity;


}