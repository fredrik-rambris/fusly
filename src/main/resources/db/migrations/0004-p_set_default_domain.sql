--liquibase formatted sql
--changeset fredrik.rambris:0004

set timezone = 'UTC';


create or replace procedure p_set_default_domain(_domain_id int) as
'
    update "domain"
    set default_domain = false
    where default_domain = true;

    update "domain"
    set default_domain = true
    where domain_id = _domain_id;
' language sql;