package motyrev.code.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class ResourceReportRequestPmDto {

    private String customerName;
    private String contractNumber;
    private String requestNumber;
    private Integer requestId;
}
