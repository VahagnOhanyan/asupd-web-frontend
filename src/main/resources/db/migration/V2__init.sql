CREATE TABLE public."user_privileges"
(
    user_info_id      serial4             NOT NULL,
    privilege_id      serial4             NOT NULL,
    user_privilege_id serial4 primary key NOT NULL UNIQUE
);

CREATE TABLE public."role_privileges"
(
    user_role_id      serial4             NOT NULL,
    privilege_id      serial4             NOT NULL,
    role_privilege_id serial4 primary key NOT NULL UNIQUE
);
