package motyrev.code.dto.resource_report.rrccpa;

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
public class ResourceReportCustomerContractProjectActivitySuperDto extends ResourceReportCustomerContractProjectActivity {
    private String customerName;
    private String contractNumber;
    private String projectName;
    private Integer projectId;
    private BigDecimal totalIntensity;


}