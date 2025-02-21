package motyrev.code.dto.resource_report.rract;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class ResourceReportActivityAbstract implements Comparable<ResourceReportActivityAbstract> {
    String userIdNumber;
    Integer projectId;
    BigDecimal totalIntensity;

    @Override
    public int compareTo(ResourceReportActivityAbstract o) {
        if (this.getUserIdNumber() == null && o.getUserIdNumber() == null) {
            return 0;
        } else if (this.getUserIdNumber() == null) {
            return 1; // Non-null comes first
        } else if (o.getUserIdNumber() == null) {
            return -1; // Null is considered greater
        }
        int result = this.getUserIdNumber().compareTo(o.getUserIdNumber());

        if (result == 0) {
            if (this.getProjectId() == null && o.getProjectId() == null) {
                return 0;
            } else if (this.getProjectId() == null) {
                return 1;
            } else if (o.getProjectId() == null) {
                return -1;
            }
            return this.getProjectId().compareTo(o.getProjectId());
        }
        return result;
    }
}
