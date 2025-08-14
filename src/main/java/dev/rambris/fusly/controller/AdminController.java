package dev.rambris.fusly.controller;

import dev.rambris.fusly.exception.NotFoundException;
import dev.rambris.fusly.model.Domain;
import dev.rambris.fusly.model.UrlConfig;
import dev.rambris.fusly.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
@Slf4j
@RequiredArgsConstructor
public class AdminController {
    private final UrlRepository urlRepository;

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model
                .addAttribute("title", "Admin Dashboard")
                .addAttribute("page", "admin/dashboard")
                .addAttribute("tab", "dashboard");

        return "admin/_layout";
    }

    @GetMapping({"domain"})
    public String listDomains(Model model) {
        model
                .addAttribute("title", "Domains")
                .addAttribute("page", "admin/list-domains")
                .addAttribute("tab", "domain");

        var domains = urlRepository.listDomains();

        model.addAttribute("domains", domains);

        return "admin/_layout";
    }

    @GetMapping({"domain/{domainId:\\d+}"})
    public String editDomain(@PathVariable int domainId, Model model) {
        var domain = urlRepository.getDomainById(domainId)
                .orElseThrow(NotFoundException::new);


        model
                .addAttribute("title", "Edit domain - %s".formatted(domain.name()))
                .addAttribute("page", "admin/edit-domain")
                .addAttribute("tab", "domain");

        model.addAttribute("domain", domain);

        return "admin/_layout";
    }

    @GetMapping({"domain/add"})
    public String addDomain(Model model) {
        model
                .addAttribute("title", "Add domain")
                .addAttribute("page", "admin/add-domain")
                .addAttribute("tab", "domain");

        return "admin/_layout";
    }

    @PostMapping("domain/")
    public String addDomain(@ModelAttribute Domain domain) {
        urlRepository.insertDomain(domain);

        return "redirect:/admin/domain";
    }

    @PostMapping("domain/{domainId:\\d+}")
    public String editDomain(@PathVariable int domainId, @ModelAttribute Domain domain) {
        urlRepository.updateDomain(domain.withDomainId(domainId));

        return "redirect:/admin/domain";
    }

    @GetMapping({"url"})
    public String listUrls(Model model) {
        model
                .addAttribute("title", "URLs")
                .addAttribute("page", "admin/list-urls")
                .addAttribute("tab", "url");

        var urls = urlRepository.listUrls();

        model.addAttribute("urls", urls);

        return "admin/_layout";
    }

    @GetMapping({"url/{urlId:\\d+}"})
    public String editUrl(@PathVariable int urlId, Model model) {
        var url = urlRepository.getUrlById(urlId)
                .orElseThrow(NotFoundException::new);
        model
                .addAttribute("title", "Edit url")
                .addAttribute("page", "admin/edit-url")
                .addAttribute("tab", "url");

        model.addAttribute("url", url);
        model.addAttribute("domains", urlRepository.listDomains());
        model.addAttribute("httpStatuses", List.of(HttpStatus.FOUND, HttpStatus.MOVED_PERMANENTLY));

        return "admin/_layout";
    }

    @PostMapping({"url/{urlId:\\d+}"})
    public String editUrl(@PathVariable int urlId, @ModelAttribute UrlConfig urlConfig) {
        log.info("{}", urlConfig);
        urlRepository.updateUrl(urlConfig.withUrlId(urlId));
        return "redirect:/admin/url";
    }

    @GetMapping({"url/add"})
    public String addUrl(Model model) {
        var shortid = RandomStringUtils.randomAlphanumeric(8);
        model
                .addAttribute("title", "Edit url")
                .addAttribute("page", "admin/add-url")
                .addAttribute("tab", "url")
                .addAttribute("domains", urlRepository.listDomains())
                .addAttribute("httpStatuses", List.of(HttpStatus.FOUND, HttpStatus.MOVED_PERMANENTLY))
                .addAttribute("shortid", shortid);

        return "/admin/add-url";
    }


    @PostMapping({"url/"})
    public String addUrl(@ModelAttribute UrlConfig urlConfig) {
        urlRepository.insertUrl(urlConfig);
        return "redirect:/admin/url";
    }


}
