package motyrev.code.dto.resource_report.rractr;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class ResourceReportActivityReqAbstract implements Comparable<ResourceReportActivityReqAbstract> {
    String userIdNumber;
    Integer requestId;
    BigDecimal totalIntensity;

    @Override
    public int compareTo(ResourceReportActivityReqAbstract o) {
        if (this.getUserIdNumber() == null && o.getUserIdNumber() == null) {
            return 0;
        } else if (this.getUserIdNumber() == null) {
            return 1; // Non-null comes first
        } else if (o.getUserIdNumber() == null) {
            return -1; // Null is considered greater
        }

        int result = this.getUserIdNumber().compareTo(o.getUserIdNumber());

        if (result == 0) {
            if (this.getRequestId() == null && o.getRequestId() == null) {
                return 0;
            } else if (this.getRequestId() == null) {
                return 1;
            } else if (o.getRequestId() == null) {
                return -1;
            }
            return this.getRequestId().compareTo(o.getRequestId());
        }
        return result;
    }
}
