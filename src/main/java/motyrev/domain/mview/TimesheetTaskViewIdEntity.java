
package motyrev.domain.mview;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class TimesheetTaskViewIdEntity implements Serializable {
    private static final long serialVersionUID = -7714483545070329536L;
    @Column(name = "taskNumber", nullable = false)
    @Type(type = "org.hibernate.type.TextType")
    private String taskNumber;

    @Column(name = "statusName", nullable = false)
    @Type(type = "org.hibernate.type.TextType")
    private String statusName;

    @Column(name = "userIdNumber", nullable = false)
    @Type(type = "org.hibernate.type.TextType")
    private String userIdNumber;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        TimesheetTaskViewIdEntity entity = (TimesheetTaskViewIdEntity) o;
        return Objects.equals(this.taskNumber, entity.taskNumber) &&
                Objects.equals(this.statusName, entity.statusName) &&
                Objects.equals(this.userIdNumber, entity.userIdNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskNumber, statusName, userIdNumber);
    }

}