CREATE TABLE public."task_plan" (
	task_plan_id serial4 NOT NULL,
	task_id int4 NOT NULL,
	user_id int4 NOT NULL,
	plan_intensity numeric NOT NULL,
	date_start date NOT NULL,
	date_end date NULL
	);