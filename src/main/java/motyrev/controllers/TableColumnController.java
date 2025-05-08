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
package motyrev.controllers;

import java.util.Arrays;

/**
 * todo Document type TableColumnController
 */
public class TableColumnController {

    private final String[] days = new String[31];

    private String tableColName;
    private String tableColValue;

    private String percentage;
    private String user_id_number;
    private String task_name;
    private String task_id;


    private String tech_act_id;

    private String tech_act_number;

    private String tech_act_name;


    private String tech_act_state;

    private String tech_act_description;
    private String period_start;
    private String period_end;


    private String approved;
    private String intensity;
    private String inherited;
    private String customer_name;
    private String contract_number;
    private String project_name;
    private String request_number;
    private String task_number;
    private String task_income_date;
    private String task_pa_intensity;
    private String task_tz_intensity;
    private String task_out;
    private String status_name;
    private String project_id;
    private String contract_id;
    private String contract_name;
    private String user_fullname;
    private String user_tel;
    private String user_adress;
    private String user_email;
    private String customer_id;
    private String customer_full_name;
    private String user_role_name;
    private String site_name;
    private String user_activity_name;
    private String request_id;
    private String request_description;
    private String task_unit_plan;
    private String task_unit_fact;
    private String task_uom_name;
    private String task_state;
    private String site_id;
    private String site_code;
    private String МП;
    private String АУП;

    private String Заказчик;

    private String has_ind_plan;
    private String НО;
    private String В;
    private String Итого;


    private String end_date;
    private String start_date;
    private String intensity_tz;
    private String outsource;
    private String effect;
    private String sum;
    private String total_sum;

    public TableColumnController(String bdColName, String value) {
        tableColValue = value;
        generateColName(bdColName);

    }

    public TableColumnController() {

    }

    public String generateColName(String bdColName) {
        switch (bdColName) {
            case "user_id_number":
                tableColName = "Таб. номер";
                user_id_number = tableColValue;
                break;
            case "task_name":
                tableColName = "Наименование задачи";
                task_name = tableColValue;
                break;
            case "task_id":
                tableColName = "ID задачи";
                task_id = tableColValue;
                break;
            case "customer_name":
                tableColName = "Заказчик";
                customer_name = tableColValue;
                break;
            case "contract_number":
                tableColName = "Номер контракта";
                contract_number = tableColValue;
                break;
            case "project_name":
                tableColName = "Проект";
                project_name = tableColValue;
                break;
            case "request_number":
                tableColName = "Номер заявки";
                request_number = tableColValue;
                break;
            case "tech_act_id":
                tableColName = "ID техакта";
                tech_act_id = tableColValue;
                break;
            case "tech_act_number":
                tableColName = "Номер техакта";
                tech_act_number = tableColValue;
                break;
            case "tech_act_name":
                tableColName = "Название техакта";
                tech_act_name = tableColValue;
                break;
            case "tech_act_description":
                tableColName = "Описание техакта";
                tech_act_description = tableColValue;
                break;
            case "tech_act_state":
                tableColName = "Статус";
                tech_act_state = tableColValue;
                break;
            case "period_start":
                tableColName = "От";
                period_start = tableColValue;
                break;
            case "period_end":
                tableColName = "До";
                period_end = tableColValue;
                break;
            case "approved":
                tableColName = "Дата утв.";
                approved = tableColValue;
                break;
            case "intensity":
                tableColName = "Фактические затраты";
                intensity = tableColValue;
                break;
            case "start_date":
                tableColName = "Дата начала";
                start_date = tableColValue;
                break;
            case "end_date":
                tableColName = "Дата завершения";
                end_date = tableColValue;
                break;
            case "inherited":
                tableColName = "Унаследовано";
                inherited = tableColValue;
                break;
            case "task_number":
                tableColName = "Номер задачи";
                task_number = tableColValue;
                break;
            case "task_income_date":
                tableColName = "Дата получения";
                task_income_date = tableColValue;
                break;
            case "task_pa_intensity":
                tableColName = "Тр-ть план. внутр.";
                task_pa_intensity = tableColValue;
                break;
            case "task_tz_intensity":
                tableColName = "Тр-ть план. внешн.";
                task_tz_intensity = tableColValue;
                break;
            case "intensity_tz":
                tableColName = "Тр-ть план. внешн.";
                intensity_tz = tableColValue;
                break;
            case "task_out":
                tableColName = "Аутсорс";
                task_out = tableColValue;
                break;
            case "effect":
                tableColName = "Эффективность";
                effect = tableColValue;
                break;
            case "outsource":
                tableColName = "Аутсорс";
                outsource = tableColValue;
                break;
            case "total_sum":
                tableColName = "Полные";
                total_sum = tableColValue;
                break;
            case "sum":
                tableColName = "Собственные";
                sum = tableColValue;
                break;
            case "has_ind_plan":
                tableColName = "Индивид. план";
                has_ind_plan = tableColValue;
                break;
            case "status_name":
                tableColName = "Статус";
                status_name = tableColValue;
                break;
            case "project_id":
                tableColName = "ID проекта";
                project_id = tableColValue;
                break;
            case "contract_id":
                tableColName = "ID контракта";
                contract_id = tableColValue;
                break;
            case "contract_name":
                tableColName = "Название контракта";
                contract_name = tableColValue;
                break;
            case "user_fullname":
                tableColName = "ФИО";
                user_fullname = tableColValue;
                break;
            case "user_tel":
                tableColName = "Телефон";
                user_tel = tableColValue;
                break;
            case "user_adress":
                tableColName = "Адрес";
                user_adress = tableColValue;
                break;
            case "user_email":
                tableColName = "Email";
                user_email = tableColValue;
                break;
            case "customer_id":
                tableColName = "ID заказчика";
                customer_id = tableColValue;
                break;
            case "customer_full_name":
                tableColName = "Полное наименование";
                customer_full_name = tableColValue;
                break;
            case "user_role_name":
                tableColName = "Роль";
                user_role_name = tableColValue;
                break;
            case "site_name":
                tableColName = "Площадка";
                site_name = tableColValue;
                break;
            case "user_activity_name":
                tableColName = "Статус пользователя";
                user_activity_name = tableColValue;
                break;
            case "request_id":
                tableColName = "ID заявки";
                request_id = tableColValue;
                break;
            case "request_description":
                tableColName = "Описание заявки";
                request_description = tableColValue;
                break;
            case "task_unit_plan":
                tableColName = "Ед. план";
                task_unit_plan = tableColValue;
                break;
            case "task_unit_fact":
                tableColName = "Ед. факт";
                task_unit_fact = tableColValue;
                break;
            case "task_uom_name":
                tableColName = "Ед. изм. задачи";
                task_uom_name = tableColValue;
                break;
            case "task_state":
                tableColName = "Состояние задач";
                task_state = tableColValue;
                break;
            case "МП":
                tableColName = "МП";
                МП = tableColValue;
                break;
            case "АУП":
                tableColName = "АУП";
                АУП = tableColValue;
                break;
            case "Заказчик":
                tableColName = "Заказчик";
                Заказчик = tableColValue;
                break;
            case "site_id":
                tableColName = "ID площадки";
                site_id = tableColValue;
                break;
            case "site_code":
                tableColName = "Код";
                site_code = tableColValue;
                break;
            case "userIdNumber":
                tableColName = "Таб. номер";
                break;
            case "taskName":
                tableColName = "Наименование задачи";
                break;
            case "taskId":
                tableColName = "ID задачи";
                break;
            case "customerName":
                tableColName = "Заказчик";
                break;
            case "contractNumber":
                tableColName = "Номер контракта";
                break;
            case "projectName":
                tableColName = "Проект";
                break;
            case "requestNumber":
                tableColName = "Номер заявки";
                break;
            case "taskNumber":
                tableColName = "Номер задачи";
                break;
            case "taskIncomeDate":
                tableColName = "Дата получения";
                break;
            case "taskPaIntensity":
                tableColName = "Тр-ть план. внутр.";
                break;
            case "taskTzIntensity":
                tableColName = "Тр-ть план. внешн.";
                break;
            case "taskOut":
                tableColName = "Аутсорс";
                break;
            case "statusName":
                tableColName = "Статус";
                break;
            case "projectId":
                tableColName = "ID проекта";
                break;
            case "contractId":
                tableColName = "ID контракта";
                break;
            case "contractName":
                tableColName = "Название контракта";
                break;
            case "userFullname":
                tableColName = "ФИО";
                break;
            case "userTel":
                tableColName = "Телефон";
                break;
            case "userAdress":
                tableColName = "Адрес";
                break;
            case "userEmail":
                tableColName = "Email";
                break;
            case "customerId":
                tableColName = "ID заказчика";
                break;
            case "customerFullName":
                tableColName = "Полное наименование";
                break;
            case "userRoleName":
                tableColName = "Роль";
                break;
            case "siteName":
                tableColName = "Площадка";
                break;
            case "userActivityName":
                tableColName = "Статус пользователя";
                break;
            case "requestId":
                tableColName = "ID заявки";
                break;
            case "requestDescription":
                tableColName = "Описание заявки";
                break;
            case "taskUnitPlan":
                tableColName = "Ед. план";
                break;
            case "taskUnitFact":
                tableColName = "Ед. факт";
                break;
            case "taskUomName":
                tableColName = "Ед. изм. задачи";
                break;
            case "taskState":
                tableColName = "Состояние задач";
                break;
            case "siteId":
                tableColName = "ID площадки";
                break;
            case "siteCode":
                tableColName = "Код";
                break;
            case "percentage":
                tableColName = "% заполн.";
                percentage = tableColValue;
                break;
            case "Итого":
                tableColName = "Итого";
                Итого = tableColValue;
                break;
            case "НО":
                tableColName = "НО";
                НО = tableColValue;
                break;
            case "В":
                tableColName = "В";
                В = tableColValue;
                break;
            case "day1":
                tableColName = "01";
                days[0] = tableColValue;
                break;
            case "day2":
                tableColName = "02";
                days[1] = tableColValue;
                break;
            case "day3":
                tableColName = "03";
                days[2] = tableColValue;
                break;
            case "day4":
                tableColName = "04";
                days[3] = tableColValue;
                break;
            case "day5":
                tableColName = "05";
                days[4] = tableColValue;
                break;
            case "day6":
                tableColName = "06";
                days[5] = tableColValue;
                break;
            case "day7":
                tableColName = "07";
                days[6] = tableColValue;
                break;
            case "day8":
                tableColName = "08";
                days[7] = tableColValue;
                break;
            case "day9":
                tableColName = "09";
                days[8] = tableColValue;
                break;
            case "day10":
                tableColName = "10";
                days[9] = tableColValue;
                break;
            case "day11":
                tableColName = "11";
                days[10] = tableColValue;
                break;
            case "day12":
                tableColName = "12";
                days[11] = tableColValue;
                break;
            case "day13":
                tableColName = "13";
                days[12] = tableColValue;
                break;
            case "day14":
                tableColName = "14";
                days[13] = tableColValue;
                break;
            case "day15":
                tableColName = "15";
                days[14] = tableColValue;
                break;
            case "day16":
                tableColName = "16";
                days[15] = tableColValue;
                break;
            case "day17":
                tableColName = "17";
                days[16] = tableColValue;
                break;
            case "day18":
                tableColName = "18";
                days[17] = tableColValue;
                break;
            case "day19":
                tableColName = "19";
                days[18] = tableColValue;
                break;
            case "day20":
                tableColName = "20";
                days[19] = tableColValue;
                break;
            case "day21":
                tableColName = "21";
                days[20] = tableColValue;
                break;
            case "day22":
                tableColName = "22";
                days[21] = tableColValue;
                break;
            case "day23":
                tableColName = "23";
                days[22] = tableColValue;
                break;
            case "day24":
                tableColName = "24";
                days[23] = tableColValue;
                break;
            case "day25":
                tableColName = "25";
                days[24] = tableColValue;
                break;
            case "day26":
                tableColName = "26";
                days[25] = tableColValue;
                break;
            case "day27":
                tableColName = "27";
                days[26] = tableColValue;
                break;
            case "day28":
                tableColName = "28";
                days[27] = tableColValue;
                break;
            case "day29":
                tableColName = "29";
                days[28] = tableColValue;
                break;
            case "day30":
                tableColName = "30";
                days[29] = tableColValue;
                break;
            case "day31":
                tableColName = "31";
                days[30] = tableColValue;
                break;
        }
        return tableColName;
    }

    public void setTableColValue(String bdColName, String value) {
        tableColValue = value;
        tableColName = bdColName;
        generateColName(bdColName);

    }

    public String getTableColName() {
        return tableColName;
    }

    public String getTableColValue() {
        return tableColValue;
    }

    public String getUser_id_number() {
        return user_id_number;
    }

    public String getTask_name() {
        return task_name;
    }

    public String getTask_id() {
        return task_id;
    }

    public String getCustomer_name() {
        return customer_name;
    }

    public String getContract_number() {
        return contract_number;
    }

    public String getProject_name() {
        return project_name;
    }

    public String getRequest_number() {
        return request_number;
    }

    public String getTask_number() {
        return task_number;
    }

    public String getTask_income_date() {
        return task_income_date;
    }

    public String getTask_pa_intensity() {
        return task_pa_intensity;
    }

    public String getTask_tz_intensity() {
        return task_tz_intensity;
    }

    public String getTask_out() {
        return task_out;
    }

    public String getStatus_name() {
        return status_name;
    }

    public String getProject_id() {
        return project_id;
    }

    public String getContract_id() {
        return contract_id;
    }

    public String getContract_name() {
        return contract_name;
    }

    public String getUser_fullname() {
        return user_fullname;
    }

    public String getUser_tel() {
        return user_tel;
    }

    public String getUser_adress() {
        return user_adress;
    }

    public String getUser_email() {
        return user_email;
    }

    public String getCustomer_id() {
        return customer_id;
    }

    public String getCustomer_full_name() {
        return customer_full_name;
    }

    public String getUser_role_name() {
        return user_role_name;
    }

    public String getSite_name() {
        return site_name;
    }

    public String getUser_activity_name() {
        return user_activity_name;
    }

    public String getRequest_id() {
        return request_id;
    }

    public String getRequest_description() {
        return request_description;
    }

    public String getTask_unit_plan() {
        return task_unit_plan;
    }

    public String getTask_unit_fact() {
        return task_unit_fact;
    }

    public String getTask_uom_name() {
        return task_uom_name;
    }

    public String getTask_state() {
        return task_state;
    }

    public String getМП() {
        return МП;
    }

    public String getАУП() {
        return АУП;
    }

    public String getЗаказчик() {
        return Заказчик;
    }

    public String getSite_id() {
        return site_id;
    }

    public String getSite_code() {
        return site_code;
    }


    public String getDay1() {
        return days[0];
    }

    public String getDay2() {
        return days[1];
    }

    public String getDay3() {
        return days[2];
    }

    public String getDay4() {
        return days[3];
    }

    public String getDay5() {
        return days[4];
    }

    public String getDay6() {
        return days[5];
    }

    public String getDay7() {
        return days[6];
    }

    public String getDay8() {
        return days[7];
    }

    public String getDay9() {
        return days[8];
    }

    public String getDay10() {
        return days[9];
    }

    public String getDay11() {
        return days[10];
    }

    public String getDay12() {
        return days[11];
    }

    public String getDay13() {
        return days[12];
    }

    public String getDay14() {
        return days[13];
    }

    public String getDay15() {
        return days[14];
    }

    public String getDay16() {
        return days[15];
    }

    public String getDay17() {
        return days[16];
    }

    public String getDay18() {
        return days[17];
    }

    public String getDay19() {
        return days[18];
    }

    public String getDay20() {
        return days[19];
    }

    public String getDay21() {
        return days[20];
    }

    public String getDay22() {
        return days[21];
    }

    public String getDay23() {
        return days[22];
    }

    public String getDay24() {
        return days[23];
    }

    public String getDay25() {
        return days[24];
    }

    public String getDay26() {
        return days[25];
    }

    public String getDay27() {
        return days[26];
    }

    public String getDay28() {
        return days[27];
    }

    public String getDay29() {
        return days[28];
    }

    public String getDay30() {
        return days[29];
    }

    public String getDay31() {
        return days[30];
    }

    public String[] getDays() {
        return days;
    }

    public String getPercentage() {
        return percentage;
    }

    public String getTech_act_id() {
        return tech_act_id;
    }

    public String getTech_act_number() {
        return tech_act_number;
    }


    public String getTech_act_name() {
        return tech_act_name;
    }

    public String getTech_act_description() {
        return tech_act_description;
    }

    public String getTech_act_state() {
        return tech_act_state;
    }

    public String getPeriod_start() {
        return period_start;
    }

    public String getPeriod_end() {
        return period_end;
    }

    public String getApproved() {
        return approved;
    }

    public String getEnd_date() {
        return end_date;
    }

    public String getStart_date() {
        return start_date;
    }

    public String getIntensity() {
        return intensity;
    }


    public String getInherited() {
        return inherited;
    }

    public String getHas_ind_plan() {
        return has_ind_plan;
    }


    public String getНО() {
        return НО;
    }

    public String getВ() {
        return В;
    }

    public String getИтого() {
        return Итого;
    }

    public String getIntensity_tz() {
        return intensity_tz;
    }

    public String getOutsource() {
        return outsource;
    }

    public String getEffect() {
        return effect;
    }

    public String getSum() {
        return sum;
    }

    public String getTotal_sum() {
        return total_sum;
    }

    @Override
    public String toString() {
        return "TableColumnController{" +
                "days=" + Arrays.toString(days) +
                ", tableColName='" + tableColName + '\'' +
                ", tableColValue='" + tableColValue + '\'' +
                ", percentage='" + percentage + '\'' +
                ", user_id_number='" + user_id_number + '\'' +
                ", task_name='" + task_name + '\'' +
                ", task_id='" + task_id + '\'' +
                ", tech_act_id='" + tech_act_id + '\'' +
                ", tech_act_number='" + tech_act_number + '\'' +
                ", tech_act_name='" + tech_act_name + '\'' +
                ", tech_act_state='" + tech_act_state + '\'' +
                ", tech_act_description='" + tech_act_description + '\'' +
                ", period_start='" + period_start + '\'' +
                ", period_end='" + period_end + '\'' +
                ", approved='" + approved + '\'' +
                ", intensity='" + intensity + '\'' +
                ", intensity_tz='" + intensity_tz + '\'' +
                ", start_date='" + start_date + '\'' +
                ", end_date='" + end_date + '\'' +
                ", inherited='" + inherited + '\'' +
                ", customer_name='" + customer_name + '\'' +
                ", contract_number='" + contract_number + '\'' +
                ", project_name='" + project_name + '\'' +
                ", request_number='" + request_number + '\'' +
                ", task_number='" + task_number + '\'' +
                ", task_income_date='" + task_income_date + '\'' +
                ", task_pa_intensity='" + task_pa_intensity + '\'' +
                ", task_tz_intensity='" + task_tz_intensity + '\'' +
                ", task_out='" + task_out + '\'' +
                ", status_name='" + status_name + '\'' +
                ", project_id='" + project_id + '\'' +
                ", contract_id='" + contract_id + '\'' +
                ", contract_name='" + contract_name + '\'' +
                ", user_fullname='" + user_fullname + '\'' +
                ", user_tel='" + user_tel + '\'' +
                ", user_adress='" + user_adress + '\'' +
                ", user_email='" + user_email + '\'' +
                ", customer_id='" + customer_id + '\'' +
                ", customer_full_name='" + customer_full_name + '\'' +
                ", user_role_name='" + user_role_name + '\'' +
                ", site_name='" + site_name + '\'' +
                ", user_activity_name='" + user_activity_name + '\'' +
                ", request_id='" + request_id + '\'' +
                ", request_description='" + request_description + '\'' +
                ", task_unit_plan='" + task_unit_plan + '\'' +
                ", task_unit_fact='" + task_unit_fact + '\'' +
                ", task_uom_name='" + task_uom_name + '\'' +
                ", task_state='" + task_state + '\'' +
                ", site_id='" + site_id + '\'' +
                ", site_code='" + site_code + '\'' +
                ", МП='" + МП + '\'' +
                ", НО='" + НО + '\'' +
                ", В='" + В + '\'' +
                ", Итого='" + Итого + '\'' +
                ", АУП='" + АУП + '\'' +
                ", Заказчик='" + Заказчик + '\'' +
                ", has_ind_plan='" + has_ind_plan + '\'' +
                ", outsource='" + outsource + '\'' +
                ", effect='" + effect + '\'' +
                '}';
    }
}


