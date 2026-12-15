package com.inventory.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configurable demo admin properties bound from {@code application.properties}.
 *
 * <p>Admin credentials must be provided through external configuration rather
 * than stored in the repository.</p>
 */
@ConfigurationProperties(prefix = "app.admin")
public class AppAuthProperties {

    private String username = "admin";
    private String password;
    private String fullName = "System Administrator";

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
