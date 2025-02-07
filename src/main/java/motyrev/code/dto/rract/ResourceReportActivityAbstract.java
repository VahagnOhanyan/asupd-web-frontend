package motyrev.code.dto.rract;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public abstract class ResourceReportActivityAbstract {
    String userIdNumber;
    Integer projectId;
    BigDecimal totalIntensity;
}
