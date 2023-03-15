/*
 * Copyright (c) 2008-2022
 * LANIT
 * All rights reserved.
 *
 * This product and related documentation are protected by copyright and
 * distributed under licenses restricting its use, copying, distribution, and
 * decompilation. No part of this product or related documentation may be
 * reproduced in any form by any means without prior written authorization of
 * LANIT and its licensors, if any.
 *
 * $
 */
package motyrev.domain;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Objects;

/**
 * todo Document type NotificationTypeEntity
 */
@Getter
@Setter
@Entity
@Table(name = "notification_type", schema = "public", catalog = "pm_db_alpha")
public class NotificationTypeEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "notification_type_id")
    private int notificationTypeId;
    @Basic
    @Column(name = "notification_type_name")
    private String notificationTypeName;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        NotificationTypeEntity that = (NotificationTypeEntity) o;
        return notificationTypeId == that.notificationTypeId && Objects.equals(notificationTypeName, that.notificationTypeName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(notificationTypeId, notificationTypeName);
    }
}
