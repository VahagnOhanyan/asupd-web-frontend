package motyrev.code.dto.resource_report.rrcc;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ResourceReportContractCustomerPmDto extends ResourceReportContractCustomer{
    private String customerName;
    private String contractNumber;

}
