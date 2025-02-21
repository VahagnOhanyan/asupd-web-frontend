-------------------------------------------------------
-- 1. Общий индекс для таблицы daily_work
-------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_daily_work_date
    ON public.daily_work (daily_work_date);

-------------------------------------------------------
-- 2. Индексы для представлений "PM" (Project Manager)
-------------------------------------------------------
-- resource_report_contract_customer_pm
CREATE INDEX IF NOT EXISTS idx_rrccpm_date_user
    ON public.resource_report_contract_customer_pm (daily_work_date, user_id);

-- resource_report_project_pm
CREATE INDEX IF NOT EXISTS idx_rrppm_date_user
    ON public.resource_report_project_pm (daily_work_date, user_id);

-- resource_report_request_pm
CREATE INDEX IF NOT EXISTS idx_rrrpm_date_user
    ON public.resource_report_request_pm (daily_work_date, user_id);

-- resource_report_activity_pm
CREATE INDEX IF NOT EXISTS idx_rapm_date_user
    ON public.resource_report_activity_pm (daily_work_date, user_id);

-- resource_report_activity_req_pm
CREATE INDEX IF NOT EXISTS idx_rareqpm_date_user
    ON public.resource_report_activity_req_pm (daily_work_date, user_id);

-- resource_report_customer_contract_project_activity_pm
CREATE INDEX IF NOT EXISTS idx_rrccpapm_date_user
    ON public.resource_report_customer_contract_project_activity_pm (daily_work_date, user_id);

-- resource_report_customer_contract_project_activity_req_pm
CREATE INDEX IF NOT EXISTS idx_rrccpapreqpm_date_user
    ON public.resource_report_customer_contract_project_activity_req_pm (daily_work_date, user_id);

/*-- resource_report_approved_pm
CREATE INDEX IF NOT EXISTS idx_rappr_date_user
    ON public.resource_report_approved_pm (daily_work_date, user_id);

-- resource_report_approved_active_pm
CREATE INDEX IF NOT EXISTS idx_raapm_date_user
    ON public.resource_report_approved_active_pm (daily_work_date, user_id);*/

-------------------------------------------------------
-- 3. Индексы для представлений "LS"
-------------------------------------------------------
-- resource_report_contract_customer_ls
CREATE INDEX IF NOT EXISTS idx_rrcc_ls_date_user
    ON public.resource_report_contract_customer_ls (daily_work_date, user_id);
CREATE INDEX IF NOT EXISTS idx_rrcc_ls_date_user_us
    ON public.resource_report_contract_customer_ls (daily_work_date, user_id_us);

-- resource_report_project_ls
CREATE INDEX IF NOT EXISTS idx_rrp_ls_date_user
    ON public.resource_report_project_ls (daily_work_date, user_id);
CREATE INDEX IF NOT EXISTS idx_rrp_ls_date_user_us
    ON public.resource_report_project_ls (daily_work_date, user_id_us);

-- resource_report_request_ls
CREATE INDEX IF NOT EXISTS idx_rrr_ls_date_user
    ON public.resource_report_request_ls (daily_work_date, user_id);
CREATE INDEX IF NOT EXISTS idx_rrr_ls_date_user_us
    ON public.resource_report_request_ls (daily_work_date, user_id_us);

-- resource_report_customer_contract_project_activity_ls
CREATE INDEX IF NOT EXISTS idx_rrccpapls_date_user
    ON public.resource_report_customer_contract_project_activity_ls (daily_work_date, user_id);
CREATE INDEX IF NOT EXISTS idx_rrccpapls_date_user_us
    ON public.resource_report_customer_contract_project_activity_ls (daily_work_date, user_id_us);

-- resource_report_customer_contract_project_activity_req_ls
CREATE INDEX IF NOT EXISTS idx_rrccpapreqls_date_user
    ON public.resource_report_customer_contract_project_activity_req_ls (daily_work_date, user_id);
CREATE INDEX IF NOT EXISTS idx_rrccpapreqls_date_user_us
    ON public.resource_report_customer_contract_project_activity_req_ls (daily_work_date, user_id_us);

/*-- resource_report_approved_ls
CREATE INDEX IF NOT EXISTS idx_ra_ls_date_user
    ON public.resource_report_approved_ls (daily_work_date, user_id);
CREATE INDEX IF NOT EXISTS idx_ra_ls_date_user_us
    ON public.resource_report_approved_ls (daily_work_date, us_user_id);

-- resource_report_approved_active_ls
CREATE INDEX IF NOT EXISTS idx_raal_date_user
    ON public.resource_report_approved_active_ls (daily_work_date, user_id);
CREATE INDEX IF NOT EXISTS idx_raal_date_user_us
    ON public.resource_report_approved_active_ls (daily_work_date, us_user_id);*/

-------------------------------------------------------
-- 4. Индексы для представлений "User"
-------------------------------------------------------
-- resource_report_contract_customer_user
CREATE INDEX IF NOT EXISTS idx_rrccu_date_user
    ON public.resource_report_contract_customer_user (daily_work_date, user_id);

-- resource_report_project_user
CREATE INDEX IF NOT EXISTS idx_rrpu_date_user
    ON public.resource_report_project_user (daily_work_date, user_id);

-- resource_report_request_user
CREATE INDEX IF NOT EXISTS idx_rrru_date_user
    ON public.resource_report_request_user (daily_work_date, user_id);

-- resource_report_customer_contract_project_activity_user
CREATE INDEX IF NOT EXISTS idx_rrccpau_date_user
    ON public.resource_report_customer_contract_project_activity_user (daily_work_date, user_id);

-- resource_report_customer_contract_project_activity_req_user
CREATE INDEX IF NOT EXISTS idx_rrccpapreu_date_user
    ON public.resource_report_customer_contract_project_activity_req_user (daily_work_date, user_id);










