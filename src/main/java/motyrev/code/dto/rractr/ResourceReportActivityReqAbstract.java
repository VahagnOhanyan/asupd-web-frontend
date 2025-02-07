package motyrev.code.dto.rractr;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public abstract class ResourceReportActivityReqAbstract {
    String userIdNumber;
    Integer requestId;
    BigDecimal totalIntensity;
}
