package motyrev.code.dto.resource_report.rrp;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ResourceReportProjectPmDto extends ResourceReportProject {

    private String contractNumber;
    private String customerName;
    private String projectName;
    private Integer projectId;
}
