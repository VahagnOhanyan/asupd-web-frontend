package motyrev.code.dto.rrr;

import lombok.Getter;

@Getter
public abstract class ResourceReportRequest {
    String customerName = "";
    String contractNumber = "";
    String requestNumber = "";
    Integer requestId = null;
}
