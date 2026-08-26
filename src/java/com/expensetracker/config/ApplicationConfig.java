package com.expensetracker.config;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * ApplicationConfig - JAX-RS application entry point.
 * Maps all REST endpoints under /api/*
 */
@ApplicationPath("api")
public class ApplicationConfig extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> resources = new HashSet<>();
        resources.add(com.expensetracker.resource.ExpenseResource.class);
        resources.add(com.expensetracker.resource.DashboardResource.class);
        resources.add(com.expensetracker.resource.ReportResource.class);
        resources.add(com.expensetracker.resource.InsightResource.class);
        resources.add(com.expensetracker.resource.CategoryResource.class);
        resources.add(com.expensetracker.config.CorsFilter.class);
        resources.add(com.expensetracker.config.JacksonObjectMapperProvider.class);
        return resources;
    }

    @Override
    public Map<String, Object> getProperties() {
        Map<String, Object> props = new HashMap<>();
        // Disable MOXy JSON provider so Jackson takes over
        props.put("jersey.config.server.disableMoxyJson", true);
        return props;
    }
}
