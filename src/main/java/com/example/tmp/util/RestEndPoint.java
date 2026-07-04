package com.example.tmp.util;

public class RestEndPoint {
    private RestEndPoint() {}

    public static final String BASE_ENDPOINT = "/api/v1";

    // Auth
    public static final String AUTH_BASE = BASE_ENDPOINT + "/auth";
    public static final String LOGIN = "/login";
    public static final String LOGOUT = "/logout";

    // User
    public static final String USER_BASE = BASE_ENDPOINT + "/users";
    public static final String USER_BY_ID = "/{id}";
    public static final String AVATAR = "/avatar";

    // Document
    public static final String DOCUMENT_BASE = BASE_ENDPOINT + "/documents";
    public static final String DOCUMENT_BY_ID = "/{id}";
    // Document reporting
    public static final String DOCUMENT_REPORTING = DOCUMENT_BASE + "/reporting";
    public static final String COUNT_BY_STATUS = "/count-by-status";

}
