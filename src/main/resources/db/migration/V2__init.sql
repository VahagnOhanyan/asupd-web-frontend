CREATE TABLE IF NOT EXISTS public."privileges" (
	privilege_id serial4 primary key NOT NULL UNIQUE,
	privilege_name text NOT NULL,
	access_type_id int4 NOT NULL,
	module_id int4 NULL
);

CREATE TABLE IF NOT EXISTS public."user_privileges"
(
    user_info_id      serial4             NOT NULL,
    privilege_id      serial4             NOT NULL,
    user_privilege_id serial4 primary key NOT NULL UNIQUE
);

truncate public."privileges";

truncate public."user_privileges";

CREATE TABLE public."role_privileges"
(
    user_role_id      serial4             NOT NULL,
    privilege_id      serial4             NOT NULL,
    role_privilege_id serial4 primary key NOT NULL UNIQUE
);
