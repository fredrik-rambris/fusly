--liquibase formatted sql
--changeset fredrik.rambris:0001

set timezone = 'UTC';

create table if not exists "domain"
(
    domain_id serial primary key not null,
    name varchar(100) not null unique constraint domain_safe_chars check (name ~ '[a-z0-9.-]+'),
    default_domain boolean default false not null,
    inserted_at timestamptz default current_timestamp not null,
    updated_at timestamptz default current_timestamp not null
);

create unique index if not exists domain_default
    on "domain" (default_domain) where default_domain = true;
