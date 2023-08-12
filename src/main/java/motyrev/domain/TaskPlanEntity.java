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

import lombok.*;

import javax.persistence.*;
import java.sql.Date;

/**
 * todo Document type TaskEntity
 */
@Getter
@Setter
@ToString
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "task_plan", schema = "public", catalog = "pm_db_alpha")
public class TaskPlanEntity {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "task_plan_id")
    private int taskPlanId;
    @ManyToOne
    @JoinColumn(name = "task_id")
    private TaskEntity taskId;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity userId;
    @Basic
    @Column(name = "plan_intensity")
    private Double planIntensity;
    @Basic
    @Column(name = "plan_intensity_out")
    private Double planIntensityOut;
    @Basic
    @Column(name = "fact_intensity")
    private Double factIntensity;
    @Basic
    @Column(name = "date_start")
    private Date dateStart;
    @Basic
    @Column(name = "date_end")
    private Date dateEnd;
    @Basic
    @Column(name = "is_current_executor")
    private Boolean isCurrentExecutor;


}