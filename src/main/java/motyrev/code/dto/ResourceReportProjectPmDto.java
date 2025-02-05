package motyrev.code.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class ResourceReportProjectPmDto {

    private String contractNumber;
    private String customerName;
    private String projectName;
    private Integer projectId;
}
