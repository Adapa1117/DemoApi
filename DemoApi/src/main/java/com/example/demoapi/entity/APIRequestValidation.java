package com.example.demoapi.entity;

import java.util.HashMap;
import java.util.Map;

public class APIRequestValidation {

    private boolean invalid;
    private String message;
    private int status;



    public boolean isInvalid() {
        return invalid;
    }

    public void setInvalid(boolean invalid) {
        this.invalid = invalid;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    // -------- response map used by services --------

    public Map<String, Object> getMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("mssg", message);
        map.put("status", status);
        map.put("content", null);
        return map;
    }
}
