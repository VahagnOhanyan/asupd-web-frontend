package motyrev.code.dto.resource_report.rrcc;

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
public class ResourceReportContractCustomerSuperDto extends ResourceReportContractCustomer{
    private String contractNumber;
    private String customerName;


}