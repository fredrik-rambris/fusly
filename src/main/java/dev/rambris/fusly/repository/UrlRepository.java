package dev.rambris.fusly.repository;

import dev.rambris.fusly.exception.InvalidCharsException;
import dev.rambris.fusly.exception.InvalidHttpStatusException;
import dev.rambris.fusly.model.Domain;
import dev.rambris.fusly.model.RedirectTo;
import dev.rambris.fusly.model.UrlConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Slf4j
public class UrlRepository {

    private final JdbcClient db;

    public List<Domain> listDomains() {
        return db.sql("""
                select
                    domain_id, name, default_domain, inserted_at, updated_at
                from
                    domain
                order by
                    name
                """).query(Domain.class).list();
    }


    public void setDefaultDomain(int domainId) {
        db.sql("call public.p_set_default_domain(:domainId)")
                .param("domainId", domainId)
                .update();
    }

    public Domain insertDomain(Domain domain) {
        var sql = """
                insert into public.domain (
                    name
                ) values (
                    :name
                ) returning domain_id, name, default_domain, inserted_at, updated_at
                """;
        var newDomain = db.sql(sql)
                .param("name", domain.name(), Types.VARCHAR)
                .query(Domain.class)
                .single();

        if (domain.defaultDomain()) {
            setDefaultDomain(newDomain.domainId());
            newDomain = newDomain.withDefaultDomain(true);
        }

        return newDomain;
    }

    public Domain updateDomain(Domain domain) {
        var sql = """
                update public.domain
                set name = :name
                where domain_id = :domainId
                returning domain_id, name, default_domain, inserted_at, updated_at
                """;

        var updatedDomain = db.sql(sql)
                .param("name", domain.name(), Types.VARCHAR)
                .param("domainId", domain.domainId(), Types.INTEGER)
                .query(Domain.class)
                .single();

        if (domain.defaultDomain()) {
            setDefaultDomain(updatedDomain.domainId());
            updatedDomain = updatedDomain.withDefaultDomain(true);
        } else {
            updatedDomain = updatedDomain.withDefaultDomain(false);
        }

        return updatedDomain;
    }

    public Optional<Domain> getDomainById(int domainId) {
        return db.sql("""
                        select
                            domain_id, name, default_domain, inserted_at, updated_at
                        from
                            domain
                        where
                            domain_id = :domainId
                        """)
                .param("domainId", domainId, Types.INTEGER)
                .query(Domain.class)
                .optional();
    }

    public void deleteDomain(int domainId) {
        var oldDomain = getDomainById(domainId);

        if (oldDomain.isPresent() && oldDomain.get().defaultDomain()) {
            throw new IllegalStateException("Cannot delete default domain");
        }

        db.sql("delete from public.domain where domain_id = :domainId")
                .param("domainId", domainId)
                .update();
    }

    public Optional<RedirectTo> getRedirectUrl(String domain, String shortId) {
        return db.sql("select * from f_get_redirect_url(:domain, :shortId)")
                .param("domain", domain, Types.VARCHAR)
                .param("shortId", shortId)
                .query(RedirectTo.class)
                .optional();
    }


    public List<UrlConfig> listUrls() {
        return db.sql("""
                        select
                            u.url_id,
                            u.domain_id,
                            d.name as domain_name,
                            u.short_id,
                            u.destination,
                            u.active,
                            u.active_from,
                            u.active_to,
                            u.visits,
                            u.max_visits,
                            u.http_status,
                            u.inserted_at,
                            u.updated_at
                        from
                            public.url u
                        join
                            public.domain d on u.domain_id = d.domain_id
                        order by domain_id, short_id
                        """)
                .query(UrlConfig.class)
                .list();
    }

    public Optional<UrlConfig> getUrlById(int urlId) {
        return db.sql("""
                        select
                            u.url_id,
                            u.domain_id,
                            d.name as domain_name,
                            u.short_id,
                            u.destination,
                            u.active,
                            u.active_from,
                            u.active_to,
                            u.visits,
                            u.max_visits,
                            u.http_status,
                            u.inserted_at,
                            u.updated_at
                        from
                            public.url u
                        join
                            public.domain d on u.domain_id = d.domain_id
                        where
                            u.url_id = :urlId
                        """)
                .param("urlId", urlId)
                .query(UrlConfig.class)
                .optional();
    }

    public UrlConfig insertUrl(UrlConfig urlConfig) {
        var sql = """
                insert into public.url (
                    domain_id, short_id, destination, active, active_from, active_to, max_visits, http_status
                ) values (
                    :domainId, :shortId, :destination, :active, :activeFrom, :activeTo, :maxVisits, :httpStatus
                ) returning url_id
                """;

        try {
            var urlId = db.sql(sql)
                    .param("domainId", urlConfig.domainId(), Types.INTEGER)
                    .param("shortId", urlConfig.shortId(), Types.VARCHAR)
                    .param("destination", urlConfig.destination().toString(), Types.VARCHAR)
                    .param("active", urlConfig.active(), Types.BOOLEAN)
                    .param("activeFrom", urlConfig.activeFrom().map(Timestamp::from).orElse(null), Types.TIMESTAMP)
                    .param("activeTo", urlConfig.activeTo().map(Timestamp::from).orElse(null), Types.TIMESTAMP)
                    .param("maxVisits", urlConfig.maxVisits().orElse(null), Types.INTEGER)
                    .param("httpStatus", urlConfig.httpStatus(), Types.INTEGER)
                    .query(Integer.class)
                    .single();

            return getUrlById(urlId)
                    .orElseThrow(() -> new IllegalStateException("Failed to retrieve URL after insertion"));

        } catch (DataIntegrityViolationException e) {
            throw checkDataIntegrityViolationException(e);
        }

    }

    public UrlConfig updateUrl(UrlConfig urlConfig) {
        var sql = """
                update public.url
                set
                    domain_id = :domainId,
                    short_id = :shortId,
                    destination = :destination,
                    active = :active,
                    active_from = :activeFrom,
                    active_to = :activeTo,
                    max_visits = :maxVisits,
                    http_status = :httpStatus
                where
                    url_id = :urlId
                """;

        try {
            db.sql(sql)
                    .param("urlId", urlConfig.urlId(), Types.INTEGER)
                    .param("domainId", urlConfig.domainId(), Types.INTEGER)
                    .param("shortId", urlConfig.shortId(), Types.VARCHAR)
                    .param("destination", urlConfig.destination().toString(), Types.VARCHAR)
                    .param("active", urlConfig.active(), Types.BOOLEAN)
                    .param("activeFrom", urlConfig.activeFrom().map(Timestamp::from).orElse(null), Types.TIMESTAMP)
                    .param("activeTo", urlConfig.activeTo().map(Timestamp::from).orElse(null), Types.TIMESTAMP)
                    .param("maxVisits", urlConfig.maxVisits().orElse(null), Types.INTEGER)
                    .param("httpStatus", urlConfig.httpStatus(), Types.INTEGER)
                    .update();
        } catch (DataIntegrityViolationException e) {
            throw checkDataIntegrityViolationException(e);
        }

        return getUrlById(urlConfig.urlId())
                .orElseThrow(() -> new IllegalStateException("Failed to retrieve URL after update"));
    }

    public void deleteUrl(int urlId) {
        db.sql("delete from public.url where url_id = :urlId")
                .param("urlId", urlId, Types.INTEGER)
                .update();
    }

    private static DataIntegrityViolationException checkDataIntegrityViolationException(DataIntegrityViolationException e) {
        if (e.getCause() instanceof PSQLException ple && ple.getServerErrorMessage() != null && "url_safe_chars".equals(ple.getServerErrorMessage().getConstraint())) {
            throw new InvalidCharsException("shortId");
        } else if (e.getCause() instanceof PSQLException ple && ple.getServerErrorMessage() != null && "valid_http_status".equals(ple.getServerErrorMessage().getConstraint())) {
            throw new InvalidHttpStatusException();
        }

        return e;
    }
}
