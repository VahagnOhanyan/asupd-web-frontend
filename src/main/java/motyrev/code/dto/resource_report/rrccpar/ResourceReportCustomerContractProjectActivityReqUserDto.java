package motyrev.code.dto.resource_report.rrccpar;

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
public class ResourceReportCustomerContractProjectActivityReqUserDto extends ResourceReportCustomerContractProjectActivityReq {
    private String customerName;
    private String contractNumber;
    private String requestNumber;
    private Integer requestId;
    private BigDecimal totalIntensity;
    private Integer sort;


}