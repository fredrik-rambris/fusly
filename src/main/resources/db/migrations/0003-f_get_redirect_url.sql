--liquibase formatted sql
--changeset fredrik.rambris:0003

set timezone = 'UTC';

drop function if exists f_get_redirect_url;
create or replace function f_get_redirect_url(_domain varchar(100), _short_id varchar(64))
    returns table (
                      url_id int,
                      domain_id int,
                      domain_name varchar(100),
                      short_id varchar(64),
                      destination text,
                      http_status int,
                      visits int,
                      max_visits int
                  )
as '
declare
    redirect record;
begin
update
    "url" u
set
    visits = u.visits + 1
from
    "domain" d
where
    d.domain_id = u.domain_id and
    (
        (_domain is not null and d.name = _domain) or
        (_domain is null and d.default_domain = true)
    ) and
    u.short_id = _short_id and
    u.active = true and
    (u.active_from is null or u.active_from <= current_timestamp) and
    (u.active_to is null or u.active_to >= current_timestamp) and
    (u.max_visits is null or u.visits < u.max_visits)
returning
    u.url_id, d.domain_id, d.name as domain_name, u.short_id, u.destination, u.http_status, u.visits, u.max_visits
into
    redirect;

if not found then
    return query select
        u.url_id,
        d.domain_id,
        d.name as domain_name,
        u.short_id,
        null::text as destination,
        410::int as http_status,
        u.visits,
        u.max_visits
    from
        "url" u
    join
        "domain" d on d.domain_id = u.domain_id
    where
        (
            (_domain is not null and d.name = _domain) or
            (_domain is null and d.default_domain = true)
        ) and
        u.short_id = _short_id;
else
    return query select
        redirect.url_id,
        redirect.domain_id,
        redirect.domain_name,
        redirect.short_id,
        redirect.destination,
        redirect.http_status,
        redirect.visits,
        redirect.max_visits;
end if;
end
' language plpgsql volatile;
