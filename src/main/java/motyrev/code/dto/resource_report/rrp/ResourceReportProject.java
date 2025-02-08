package motyrev.code.dto.resource_report.rrp;

import lombok.Getter;

@Getter
public abstract class ResourceReportProject {
    String customerName = "";
    String contractNumber = "";
    String projectName = "";
    Integer projectId = null;
}
