drop table public."years";

create TABLE public."years_range"
(
   years_range_id serial4 NOT NULL,
   start_year text not null,
   current_year text not null
);


INSERT INTO public."years_range" ("years_range_id", "start_year", "current_year") VALUES(1, '2018', '2023');