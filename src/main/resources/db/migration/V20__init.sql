/*
CREATE TABLE public."tech_act" (
	tech_act_id serial4 NOT NULL,
	tech_act_number text NOT NULL,
	tech_act_name text NOT NULL,
	tech_act_description text NULL,
	parent_request_id int4 NOT NULL,
	status_id int4 NULL,
	approved date NULL,
	period_start date NULL,
	period_end date NULL,
	intensity numeric NULL,
	inherited bool NOT NULL
);

ALTER TABLE public.task add column tech_act_id int4;

INSERT INTO public."module" (module_id, module_name, access_section_id) VALUES(18, 'ТехАкты', 2);*/
