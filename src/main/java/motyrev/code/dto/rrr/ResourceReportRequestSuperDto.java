package motyrev.code.dto.rrr;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ResourceReportRequestSuperDto extends ResourceReportRequest {
    private String customerName;
    private String contractNumber;
    private String requestNumber;
    private Integer requestId;

}