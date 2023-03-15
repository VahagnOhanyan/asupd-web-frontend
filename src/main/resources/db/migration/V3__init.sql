ALTER TABLE public.user_role add column sort int;
UPDATE public.user_role
SET sort=1 WHERE user_role_name ='Super_user';
UPDATE public.user_role
SET sort=2 WHERE user_role_name ='АУП';
UPDATE public.user_role
SET sort=3 WHERE user_role_name ='Менеджер проекта';
UPDATE public.user_role
SET sort=4 WHERE user_role_name ='Начальник отдела';
UPDATE public.user_role
SET sort=5 WHERE user_role_name ='Ведущий специалист';
UPDATE public.user_role
SET sort=6 WHERE user_role_name ='Сотрудник';


