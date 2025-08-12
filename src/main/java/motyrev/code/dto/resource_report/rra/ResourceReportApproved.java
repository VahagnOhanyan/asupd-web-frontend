package motyrev.code.dto.resource_report.rra;

import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public abstract class ResourceReportApproved {
    String userFullname = "";
    String workMonthYear = "";
    String sheetMonth = "";
    String sheetYear = "";
    Boolean leadApprove = false;
    Boolean depHeadApprove = false;
    Boolean managerApprove = false;
}
