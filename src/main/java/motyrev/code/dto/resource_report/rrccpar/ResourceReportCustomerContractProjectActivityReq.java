package motyrev.code.dto.resource_report.rrccpar;

import lombok.Getter;
import motyrev.code.dto.resource_report.rrccpa.ResourceReportCustomerContractProjectActivity;

import java.math.BigDecimal;

@Getter
public class ResourceReportCustomerContractProjectActivityReq implements Comparable<ResourceReportCustomerContractProjectActivityReq> {
    String customerName;
    String contractNumber;
    String requestNumber;
    Integer requestId;
    BigDecimal totalIntensity;

    @Override
    public int compareTo(ResourceReportCustomerContractProjectActivityReq o) {
        if (this.getCustomerName() == null && o.getCustomerName() == null) {
            return 0;
        } else if (this.getCustomerName() == null) {
            return 1; // Non-null comes first
        } else if (o.getCustomerName() == null) {
            return -1; // Null is considered greater
        }
        int result = this.getCustomerName().compareTo(o.getCustomerName());

        if (result == 0) {
            if (this.getContractNumber() == null && o.getContractNumber() == null) {
                return 0;
            } else if (this.getContractNumber() == null) {
                return 1;
            } else if (o.getContractNumber() == null) {
                return -1;
            }
            result = this.getContractNumber().compareTo(o.getContractNumber());
        }
        if (result == 0) {
            if (this.getRequestId() == null && o.getRequestId() == null) {
                return 0;
            } else if (this.getRequestId() == null) {
                return 1;
            } else if (o.getRequestId() == null) {
                return -1;
            }
            result = this.getRequestId().compareTo(o.getRequestId());
        }
        return result;
    }
}

