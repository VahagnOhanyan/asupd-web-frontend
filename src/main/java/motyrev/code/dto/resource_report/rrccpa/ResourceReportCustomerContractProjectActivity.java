package motyrev.code.dto.resource_report.rrccpa;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class ResourceReportCustomerContractProjectActivity implements Comparable<ResourceReportCustomerContractProjectActivity> {
    String customerName;
    String contractNumber;
    String projectName;
    Integer projectId;
    BigDecimal totalIntensity;

    @Override
    public int compareTo(ResourceReportCustomerContractProjectActivity o) {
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
            if (this.getProjectId() == null && o.getProjectId() == null) {
                return 0;
            } else if (this.getProjectId() == null) {
                return 1;
            } else if (o.getProjectId() == null) {
                return -1;
            }
            result = this.getProjectId().compareTo(o.getProjectId());
        }
        return result;
    }
}
