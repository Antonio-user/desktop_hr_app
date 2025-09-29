-- Core schema init
create table if not exists employee (
    id              serial primary key,
    first_name      varchar(100) not null,
    last_name       varchar(100) not null,
    position        varchar(100),
    contract_type   varchar(50),
    hire_date       date,
    status          varchar(30) default 'active'
);

create table if not exists leave_request (
    id              serial primary key,
    employee_id     int not null references employee(id) on delete cascade,
    type            varchar(50) not null,
    start_date      date not null,
    end_date        date not null,
    status          varchar(30) default 'pending'
);

create table if not exists presence (
    id              serial primary key,
    employee_id     int not null references employee(id) on delete cascade,
    day             date not null,
    check_in        time,
    check_out       time
);

create table if not exists evaluation (
    id              serial primary key,
    employee_id     int not null references employee(id) on delete cascade,
    score           int,
    comment         text,
    eval_date       date not null default CURRENT_DATE
);

create table if not exists client (
    id              serial primary key,
    name            varchar(200) not null,
    contact         varchar(200),
    email           varchar(200),
    phone           varchar(50)
);

create table if not exists supplier (
    id              serial primary key,
    name            varchar(200) not null,
    service         varchar(200),
    contact         varchar(200)
);

create table if not exists invoice (
    id              serial primary key,
    type            varchar(20) not null, -- incoming/outgoing
    amount          numeric(12,2) not null,
    client_id       int references client(id) on delete set null,
    supplier_id     int references supplier(id) on delete set null,
    issue_date      date not null,
    status          varchar(30) default 'draft'
);

create table if not exists project (
    id              serial primary key,
    name            varchar(200) not null,
    description     text,
    manager_id      int references employee(id) on delete set null,
    deadline        date,
    status          varchar(30) default 'active'
);

create table if not exists task (
    id              serial primary key,
    project_id      int not null references project(id) on delete cascade,
    title           varchar(200) not null,
    description     text,
    assignee_id     int references employee(id) on delete set null,
    status          varchar(30) default 'todo', -- todo/in_progress/done
    deadline        date
);

create table if not exists work_log (
    id              serial primary key,
    task_id         int not null references task(id) on delete cascade,
    employee_id     int not null references employee(id) on delete cascade,
    hours           numeric(6,2) not null,
    work_date       date not null default CURRENT_DATE
);
