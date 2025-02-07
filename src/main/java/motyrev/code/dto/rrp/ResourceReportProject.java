package motyrev.code.dto.rrp;

import lombok.Getter;

@Getter
public abstract class ResourceReportProject {
    String customerName = "";
    String contractNumber = "";
    String projectName = "";
    Integer projectId = null;
}
