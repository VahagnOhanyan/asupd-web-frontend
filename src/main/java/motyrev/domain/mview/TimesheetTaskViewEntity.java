package motyrev.domain.mview;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import javax.persistence.*;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "timesheet_task_view")
public class TimesheetTaskViewEntity {
    @EmbeddedId
    private TimesheetTaskViewIdEntity id;
    @Basic
    @Column(insertable = false, updatable = false)
    private String taskNumber;
    @Basic
    @Column(insertable = false, updatable = false)
    private String statusName;
    @Basic
    @Column(insertable = false, updatable = false)
    private String userIdNumber;
}