package com.app.sanskaarcare.model;

/**
 * Created by Aditya Sharma on 13/5/18.
 */

public class Thought {

    private String thoughttxt;
    private String entered_by;
    private String role;

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getThoughttxt() {
        return thoughttxt;
    }

    public void setThoughttxt(String thoughttxt) {
        this.thoughttxt = thoughttxt;
    }

    public String getEntered_by() {
        return entered_by;
    }

    public void setEntered_by(String entered_by) {
        this.entered_by = entered_by;
    }
}
