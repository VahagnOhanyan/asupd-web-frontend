package motyrev.code.dto.resource_report.rrr;

import lombok.Getter;

@Getter
public abstract class ResourceReportRequest {
    String customerName = "";
    String contractNumber = "";
    String requestNumber = "";
    Integer requestId = null;
}
