package motyrev.code.dto.resource_report.rrccpar;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public abstract class ResourceReportCustomerContractProjectActivityReq {
    String customerName;
    String contractNumber;
    String requestNumber;
    Integer requestId;
    BigDecimal totalIntensity;
}
