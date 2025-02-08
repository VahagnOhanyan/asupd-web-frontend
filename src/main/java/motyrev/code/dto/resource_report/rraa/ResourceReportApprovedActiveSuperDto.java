package motyrev.code.dto.resource_report.rraa;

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
public class ResourceReportApprovedActiveSuperDto  extends ResourceReportApprovedActive{
    private String userFullname;
    private String workMonth;
    private String workYear;


}