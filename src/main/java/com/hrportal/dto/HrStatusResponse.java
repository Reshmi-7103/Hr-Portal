
package com.hrportal.dto;

public class HrStatusResponse {

    private Long id;
    private String name;
    private String email;
    private String status;
    private String message;

    public HrStatusResponse() {
    }

    public HrStatusResponse(Long id, String name, String email,
            String status, String message) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.status = status;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
