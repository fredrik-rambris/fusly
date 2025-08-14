package dev.rambris.fusly.config;

import dev.rambris.fusly.model.AdminNavBarItem;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;
import java.util.Optional;

@Component
public class AdminInterceptor implements WebMvcConfigurer, HandlerInterceptor {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        return HandlerInterceptor.super.preHandle(request, response, handler);
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        Optional.ofNullable(modelAndView)
                .ifPresent(model -> model.addObject("navBarItems", List.of(
                        new AdminNavBarItem("dashboard", "Dashboard", "/admin/"),
                        new AdminNavBarItem("url", "URLs", "/admin/url"),
                        new AdminNavBarItem("domain", "Domains", "/admin/domain")
                )));
    }
}
