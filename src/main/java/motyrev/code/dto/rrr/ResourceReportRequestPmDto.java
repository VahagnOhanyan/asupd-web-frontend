package motyrev.code.dto.rrr;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ResourceReportRequestPmDto extends ResourceReportRequest {

    private String customerName;
    private String contractNumber;
    private String requestNumber;
    private Integer requestId;
}
