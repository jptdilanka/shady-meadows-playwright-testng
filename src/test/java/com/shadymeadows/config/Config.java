package com.shadymeadows.config;

/**
 * Central place for settings. Every value can be overridden from the command line, e.g.
 *   mvn test -Dheadless=false -Dbrowser=firefox -DslowMo=300
 */
public final class Config {

    private Config() {}

    public static final String BASE_URL = System.getProperty("baseUrl", "https://automationintesting.online");
    public static final String BROWSER = System.getProperty("browser", "chrome").toLowerCase();
    public static final boolean HEADLESS = Boolean.parseBoolean(System.getProperty("headless", "true"));
    public static final int SLOW_MO = Integer.getInteger("slowMo", 0);
    public static final double TIMEOUT_MS = 15_000;

    // Default demo credentials published by the site's author
    public static final String ADMIN_USER = System.getProperty("adminUser", "admin");
    public static final String ADMIN_PASSWORD = System.getProperty("adminPassword", "password");
}
