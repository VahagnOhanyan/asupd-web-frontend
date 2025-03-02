CREATE INDEX IF NOT EXISTS idx_daily_work_date ON public.daily_work (daily_work_date);
CREATE INDEX IF NOT EXISTS idx_daily_work_user_id ON daily_work (user_id);
CREATE INDEX IF NOT EXISTS idx_user_subordination_user_id ON user_subordination (user_id);
CREATE INDEX IF NOT EXISTS idx_user_subordination_user_sub_id ON user_subordination (user_sub_id);
CREATE INDEX IF NOT EXISTS idx_project_manager_user_id ON project_manager (user_id);
CREATE INDEX IF NOT EXISTS idx_user_stage_user_id ON user_stage (user_id);
CREATE INDEX if not exists idx_stage_task_id ON public.stage (task_id);
CREATE INDEX if not exists idx_stage_daily_stage_id ON public.stage_daily (stage_id);
CREATE INDEX if not exists idx_stage_daily_daily_work_id ON public.stage_daily (daily_work_id);
CREATE INDEX if not exists idx_contract_project_project_id ON public.contract_project (project_id);
CREATE INDEX if not exists idx_contract_project_contract_id ON public.contract_project (contract_id);
CREATE INDEX if not exists idx_contract_customer_id ON public.contract (customer_id);








