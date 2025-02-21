CREATE INDEX if not exists idx_stage_task_id ON public.stage(task_id);
CREATE INDEX if not exists idx_stage_daily_stage_id ON public.stage_daily(stage_id);
CREATE INDEX if not exists idx_stage_daily_daily_work_id ON public.stage_daily(daily_work_id);
CREATE INDEX if not exists idx_contract_project_project_id ON public.contract_project(project_id);
CREATE INDEX if not exists idx_contract_project_contract_id ON public.contract_project(contract_id);
CREATE INDEX if not exists idx_contract_customer_id ON public.contract(customer_id);

