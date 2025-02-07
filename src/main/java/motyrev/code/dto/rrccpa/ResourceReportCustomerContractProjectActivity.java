package motyrev.code.dto.rrccpa;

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
