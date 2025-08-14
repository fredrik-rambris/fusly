--liquibase formatted sql
--changeset fredrik.rambris:0005

set timezone = 'UTC';

insert into "domain" (name, default_domain) values
    ('example.com', true),
    ('example.org', false),
    ('example.net', false);

insert into "url" (domain_id, short_id, destination, active, active_from, active_to, max_visits) values
    (1, 'abc123', 'https://mysite.example/product/1222334455/wizbang-bazooka', true, null, null, 100),
    (1, 'xyz789', 'https://mysite.example/campaign/buy-now-not-later', true, null, null, 5),
    (2, 'test456', 'https://mysite.example/about-us', true, null, null, null),
    (3, 'dead123', 'https://mysite.example/dead', false, null, null, 150);