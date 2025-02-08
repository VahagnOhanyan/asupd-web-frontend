package motyrev.code.dto.resource_report.rrp;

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
public class ResourceReportProjectUserDto extends ResourceReportProject {
    private String customerName;
    private String contractNumber;
    private String projectName;
    private Integer projectId;



}