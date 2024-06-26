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
import java.sql.Date;
import java.util.Objects;

/**
 * todo Document type RequestEntity
 */
@Getter
@Setter
@Entity
@Table(name = "tech_act", schema = "public", catalog = "pm_db_alpha")
public class TechActEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "tech_act_id")
    private int techActId;
    @Basic
    @Column(name = "tech_act_number")
    private String techActNumber;
    @Basic
    @Column(name = "tech_act_name")
    private String techActName;
    @Basic
    @Column(name = "tech_act_description")
    private String techActDescription;
    @ManyToOne
    @JoinColumn(name = "parent_request_id", referencedColumnName = "request_id")
    private RequestEntity parentRequestId;
    @ManyToOne
    @JoinColumn(name = "parent_contract_id", referencedColumnName = "contract_id")
    private ContractEntity parentContractId;
    @ManyToOne
    @JoinColumn(name = "status_id")
    private StatusEntity statusId;
    @Basic
    @Column(name = "approved")
    private Date approved;
    @Basic
    @Column(name = "period_start")
    private Date start;
    @Basic
    @Column(name = "period_end")
    private Date end;
    @Basic
    @Column(name = "intensity")
    private Double intensity;
    @Basic
    @Column(name = "intensity_tz")
    private Double intensityTz;
    @Basic
    @Column(name = "inherited")
    private Boolean inherited;

}
