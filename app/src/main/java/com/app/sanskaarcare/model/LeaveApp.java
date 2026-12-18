package com.app.sanskaarcare.model;

import java.util.Date;

/**
 * Created by Aditya Sharma on 21/5/18.
 */

public class LeaveApp {

    private int yrid;
    private String reason;
    private String userid;
    private String submitby;
    private Date fromdate;
    private Date todate;
    private String username;


    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public int getYrid() {
        return yrid;
    }

    public void setYrid(int yrid) {
        this.yrid = yrid;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getSubmitby() {
        return submitby;
    }

    public void setSubmitby(String submitby) {
        this.submitby = submitby;
    }

    public Date getFromdate() {
        return fromdate;
    }

    public void setFromdate(Date fromdate) {
        this.fromdate = fromdate;
    }

    public Date getTodate() {
        return todate;
    }

    public void setTodate(Date todate) {
        this.todate = todate;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
