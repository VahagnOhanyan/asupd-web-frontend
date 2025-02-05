package motyrev.code.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class ResourceReportContractCustomerPmDto {

    private String customerName;
    private String contractNumber;

}
