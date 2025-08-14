--liquibase formatted sql
--changeset fredrik.rambris:0002

set timezone = 'UTC';

create table if not exists "url"
(
    url_id serial primary key not null,
    domain_id int not null references "domain",
    short_id varchar(64) not null constraint url_safe_chars check (short_id ~ '^[a-zA-Z0-9_-]+$'),
    destination text not null,
    active boolean default true not null,
    http_status int not null default 301 constraint valid_http_status check (http_status in (301, 302)),
    active_from timestamptz,
    active_to timestamptz,
    visits int default 0 not null,
    max_visits int,
    inserted_at timestamptz default current_timestamp not null,
    updated_at timestamptz default current_timestamp not null
);

create unique index if not exists url_short_id_unique on "url" (domain_id, short_id);