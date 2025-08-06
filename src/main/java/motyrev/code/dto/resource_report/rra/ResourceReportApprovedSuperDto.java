package motyrev.code.dto.resource_report.rra;

import lombok.*;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString
public class ResourceReportApprovedSuperDto extends ResourceReportApproved {
    private String userFullname;
    private String workMonthYear;
    private String sheetMonth;
    private String sheetYear;
    private Boolean leadApprove;
    private Boolean depHeadApprove;
    private Boolean managerApprove;

}