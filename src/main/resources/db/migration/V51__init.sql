------------CollectionUserState
-------------------------------------------------------
-- 1. Общий индекс для таблицы non_project_intensity
-------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_npi_uid_stage_date
    ON public.non_project_intensity (user_id_number, user_stage_type_name, daily_work_date);
-------------------------------------------------------
-- 2. Индексы для представлений "PM" (Project Manager)
-------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_cuspm_date_pmuid
    ON public.collection_user_state_users_pm (daily_work_date, pm_user_id);

CREATE INDEX IF NOT EXISTS idx_cusspm_uid_stage_date_user
    ON public.collection_user_state_sum_project_pm (user_id_number, stage_type_name, daily_work_date, user_id);

CREATE INDEX IF NOT EXISTS idx_cussrpm_uid_stage_date_user
    ON public.collection_user_state_sum_request_pm (user_id_number, stage_type_name, daily_work_date, user_id);

-------------------------------------------------------
-- 3. Индексы для представлений "LS"
-------------------------------------------------------

CREATE INDEX IF NOT EXISTS idx_cusls_date_user
    ON public.collection_user_state_users_ls (daily_work_date, user_id);

CREATE INDEX IF NOT EXISTS idx_cusls_date_usuid
    ON public.collection_user_state_users_ls (daily_work_date, us_user_id);

-------------------------------------------------------
-- 4. Индексы для представлений "User"
-------------------------------------------------------

-- Для collection_user_state_sum_project_user
CREATE INDEX IF NOT EXISTS idx_cusspu_uid_stage_date
    ON public.collection_user_state_sum_project_user (user_id_number, stage_type_name, daily_work_date);

-- Для collection_user_state_sum_request_user
CREATE INDEX IF NOT EXISTS idx_cussru_uid_stage_date
    ON public.collection_user_state_sum_request_user (user_id_number, stage_type_name, daily_work_date);

CREATE INDEX IF NOT EXISTS idx_cusssis_uid_stage_date
    ON public.collection_user_state_sum_intensity_super (user_id_number, user_stage_type_name, daily_work_date);

------------CollectionWorkBook

CREATE INDEX IF NOT EXISTS idx_sbutsp_user_task_stage_date
    ON public.sum_by_user_task_stage_period (user_fullname, task_number, stage_type_name, daily_work_date);

CREATE INDEX IF NOT EXISTS idx_task_intensity_tid_stage_date
    ON public.task_intensity (task_id, stage_type_name, daily_work_date);

CREATE INDEX IF NOT EXISTS idx_task_intensity_tid_stage_date
    ON public.task_intensity (task_id, stage_type_name, daily_work_date);

CREATE INDEX IF NOT EXISTS idx_task_intensity_tid_stage
    ON public.task_intensity (task_id, stage_type_name);

CREATE INDEX IF NOT EXISTS idx_cwbut_date_user
    ON public.collection_work_book_user_tasks (daily_work_date, user_id);

CREATE INDEX IF NOT EXISTS idx_cwbut_date_user_us
    ON public.collection_work_book_user_tasks (daily_work_date, us_user_id);

CREATE INDEX IF NOT EXISTS idx_cwbts_contract_date
    ON public.collection_work_book_task_super (contract_number, daily_work_date);

CREATE INDEX IF NOT EXISTS idx_cwbtl_contract_date_user
    ON public.collection_work_book_task_ls (contract_number, daily_work_date, user_id);

CREATE INDEX IF NOT EXISTS idx_cwbtl_contract_date_user_us
    ON public.collection_work_book_task_ls (contract_number, daily_work_date, us_user_id);

CREATE INDEX IF NOT EXISTS idx_cwbut_contract_date_userfullname
    ON public.collection_work_book_task_user (contract_number, daily_work_date, user_fullname);

CREATE INDEX IF NOT EXISTS idx_cwbsis_task_stage_date
    ON public.collection_work_book_sum_intensity_super (task_number, stage_type_name, daily_work_date);


CREATE INDEX IF NOT EXISTS idx_cwbsils_task_stage_user_date
    ON public.collection_work_book_sum_intensity_ls (task_number, stage_type_name, user_id, daily_work_date);

CREATE INDEX IF NOT EXISTS idx_cwbsils_task_stage_us_date
    ON public.collection_work_book_sum_intensity_ls (task_number, stage_type_name, us_user_id, daily_work_date);

CREATE INDEX IF NOT EXISTS idx_cwbsiu_task_stage_userfull_date
    ON public.collection_work_book_sum_intensity_user (task_number, stage_type_name, user_fullname, daily_work_date);







