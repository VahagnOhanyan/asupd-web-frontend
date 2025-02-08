package motyrev.code.dto.resource_report.rrccpa;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public abstract class ResourceReportCustomerContractProjectActivity {
    String customerName;
    String contractNumber;
    String projectName;
    Integer projectId;
    BigDecimal totalIntensity;
}
