ALTER TABLE public.tech_act add column parent_contract_id int4;
ALTER TABLE public.tech_act alter column parent_request_id drop not null;


