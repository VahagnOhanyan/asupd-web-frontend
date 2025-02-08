package motyrev.code.dto.resource_report.rrr;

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
public class ResourceReportRequestUserDto extends ResourceReportRequest {
    private String customerName;
    private String contractNumber;
    private String requestNumber;
    private Integer requestId;


}