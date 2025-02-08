package motyrev.code.dto.resource_report.rra;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ResourceReportApprovedSuperDto extends ResourceReportApproved {
    private String userFullname;
    private String workMonthYear;
    private String sheetMonth;
    private String sheetYear;
    private Boolean leadApprove;
    private Boolean depHeadApprove;
    private Boolean managerApprove;

}