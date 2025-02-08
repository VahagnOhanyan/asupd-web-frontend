package motyrev.code.dto.resource_report.rractr;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public abstract class ResourceReportActivityReqAbstract {
    String userIdNumber;
    Integer requestId;
    BigDecimal totalIntensity;
}
