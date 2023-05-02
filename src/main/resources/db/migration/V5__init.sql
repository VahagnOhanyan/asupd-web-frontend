truncate public.access_section;

INSERT INTO public.access_section
(access_section_id, access_section_name)
VALUES(1, 'Справочники');
INSERT INTO public.access_section
(access_section_id, access_section_name)
VALUES(2, 'Менеджмент');
INSERT INTO public.access_section
(access_section_id, access_section_name)
VALUES(3, 'Задачи');
INSERT INTO public.access_section
(access_section_id, access_section_name)
VALUES(4, 'Отчёты');
INSERT INTO public.access_section
(access_section_id, access_section_name)
VALUES(5, 'Роль для согласования/ Доступ');
INSERT INTO public.access_section
(access_section_id, access_section_name)
VALUES(6, 'Табель');

truncate public."role_access";

truncate public."module" cascade;

INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(1, 'Заказчик', 1);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(2, 'Площадка (Подразделение)', 1);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(3, 'Сотрудники', 1);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(4, 'Контракты', 2);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(5, 'Заявки', 2);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(6, 'Проекты (Направления)', 2);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(7, 'Задача', 3);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(9, 'Ресурсный отчёт', 4);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(10, 'Эффективность сотрудников', 4);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(11, 'АСУ ПД vs 1C', 4);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(14, 'Согласование', NULL);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(15, 'Управление подчинением', NULL);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(16, 'Назначение исполнителей', NULL);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(13, 'Табель', 4);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(17, 'Табель', 6);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(12, 'Календарь', NULL);
INSERT INTO public."module"
(module_id, module_name, access_section_id)
VALUES(8, 'Права доступа', NULL);

INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(1, 3, 1, 3);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(2, 3, 2, 3);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(3, 3, 3, 3);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(4, 3, 4, 3);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(5, 3, 5, 3);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(6, 3, 6, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(7, 3, 7, 2);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(8, 3, 8, 2);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(9, 3, 9, 2);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(10, 3, 10, 1);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(41, 7, 1, 3);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(42, 7, 2, 3);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(44, 7, 4, 3);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(43, 7, 3, 2);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(45, 7, 5, 3);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(46, 7, 6, 2);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(47, 7, 7, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(48, 7, 8, 3);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(49, 7, 9, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(50, 7, 10, 1);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(20, 4, 10, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(19, 4, 9, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(18, 4, 8, 2);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(17, 4, 7, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(16, 4, 6, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(14, 4, 4, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(15, 4, 5, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(13, 4, 3, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(12, 4, 2, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(11, 4, 1, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(40, 6, 10, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(39, 6, 9, 2);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(38, 6, 8, 2);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(37, 6, 7, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(36, 6, 6, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(35, 6, 5, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(34, 6, 4, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(33, 6, 3, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(32, 6, 2, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(31, 6, 1, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(21, 5, 1, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(22, 5, 2, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(23, 5, 3, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(24, 5, 4, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(25, 5, 5, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(26, 5, 6, 2);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(27, 5, 7, 4);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(28, 5, 8, 2);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(29, 5, 9, 2);
INSERT INTO public.role_access
(role_access_id, user_role_id, module_id, access_type_id)
VALUES(30, 5, 10, 4);
