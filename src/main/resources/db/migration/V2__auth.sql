-- Authentication and RBAC schema
create table if not exists app_user (
    id          serial primary key,
    username    varchar(100) not null unique,
    password    varchar(255) not null,
    full_name   varchar(200),
    status      varchar(30) default 'active'
);

create table if not exists user_role (
    user_id     int not null references app_user(id) on delete cascade,
    role        varchar(50) not null,
    primary key (user_id, role)
);

-- Seed default admin user (password: admin)
insert into app_user (username, password, full_name)
select 'admin', 'admin', 'Administrator'
where not exists (select 1 from app_user where username = 'admin');

insert into user_role (user_id, role)
select u.id, r.role
from app_user u
cross join (values ('ADMIN'), ('ACCOUNTANT'), ('PROJECT_MANAGER')) as r(role)
where u.username = 'admin'
on conflict do nothing;
