package motyrev.code.dto.resource_report.rract;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public abstract class ResourceReportActivityAbstract {
    String userIdNumber;
    Integer projectId;
    BigDecimal totalIntensity;
}
