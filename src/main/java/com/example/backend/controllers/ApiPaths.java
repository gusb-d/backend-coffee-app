package com.example.backend.controllers;

public final class ApiPaths {

    public static final String API_V1 = "/api/v1";
    public static final String AUTH = API_V1 + "/auth";
    public static final String EQUIPMENT = API_V1 + "/equipment";
    public static final String CATALOGS = API_V1 + "/catalogs";
    public static final String ADMIN = API_V1 + "/admin";
    public static final String ADMIN_CATALOGS = ADMIN + "/catalogs";

    private ApiPaths() {
    }
}
