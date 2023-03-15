UPDATE public.access_section
SET access_section_name='Справочники'
WHERE access_section_id=1;
UPDATE public.access_section
SET access_section_name='Менеджмент'
WHERE access_section_id=2;
UPDATE public.access_section
SET access_section_name='Задачи'
WHERE access_section_id=3;
UPDATE public.access_section
SET access_section_name='Отчёты'
WHERE access_section_id=4;
UPDATE public.access_section
SET access_section_name='Роль для согласования/ Доступ'
WHERE access_section_id=5;
UPDATE public.access_section
SET access_section_name='Табель'
WHERE access_section_id=6;

UPDATE public."module"
SET module_name='Заказчик', access_section_id=1
WHERE module_id=1;
UPDATE public."module"
SET module_name='Площадка (Подразделение)', access_section_id=1
WHERE module_id=2;
UPDATE public."module"
SET module_name='Сотрудники', access_section_id=1
WHERE module_id=3;
UPDATE public."module"
SET module_name='Контракты', access_section_id=2
WHERE module_id=4;
UPDATE public."module"
SET module_name='Заявки', access_section_id=2
WHERE module_id=5;
UPDATE public."module"
SET module_name='Проекты (Направления)', access_section_id=2
WHERE module_id=6;
UPDATE public."module"
SET module_name='Задача', access_section_id=3
WHERE module_id=7;
UPDATE public."module"
SET module_name='Ресурсный отчёт', access_section_id=4
WHERE module_id=9;
UPDATE public."module"
SET module_name='Эффективность сотрудников', access_section_id=4
WHERE module_id=10;
UPDATE public."module"
SET module_name='АСУ ПД vs 1C', access_section_id=4
WHERE module_id=11;
UPDATE public."module"
SET module_name='Согласование', access_section_id=NULL
WHERE module_id=14;
UPDATE public."module"
SET module_name='Управление подчинением', access_section_id=NULL
WHERE module_id=15;
UPDATE public."module"
SET module_name='Назначение исполнителей', access_section_id=NULL
WHERE module_id=16;
UPDATE public."module"
SET module_name='Табель', access_section_id=4
WHERE module_id=13;
UPDATE public."module"
SET module_name='Табель', access_section_id=6
WHERE module_id=17;
UPDATE public."module"
SET module_name='Календарь', access_section_id=NULL
WHERE module_id=12;
UPDATE public."module"
SET module_name='Права доступа', access_section_id=NULL
WHERE module_id=8;





