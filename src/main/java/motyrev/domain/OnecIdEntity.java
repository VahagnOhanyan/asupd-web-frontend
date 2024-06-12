package motyrev.domain;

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
public class OnecIdEntity implements Serializable {
    private static final long serialVersionUID = -7714483545070329536L;
    @Column(name = "num", nullable = false)
    @Type(type = "org.hibernate.type.TextType")
    private String num;

    @Column(name = "monthyear", nullable = false)
    @Type(type = "org.hibernate.type.TextType")
    private String monthyear;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        OnecIdEntity entity = (OnecIdEntity) o;
        return Objects.equals(this.num, entity.num) &&
                Objects.equals(this.monthyear, entity.monthyear);
    }

    @Override
    public int hashCode() {
        return Objects.hash(num, monthyear);
    }

}