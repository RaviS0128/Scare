package com.app.sanskaarcare.model;

public class NewsNotice {

    private String news_id;
    private String nheading;
    private String nallnotice;
    private String updatedate;
    private String noticetype;
    private String action;

    public String getNews_id() {
        return news_id;
    }

    public void setNews_id(String news_id) {
        this.news_id = news_id;
    }

    public String getNheading() {
        return nheading;
    }

    public void setNheading(String nheading) {
        this.nheading = nheading;
    }

    public String getNallnotice() {
        return nallnotice;
    }

    public void setNallnotice(String nallnotice) {
        this.nallnotice = nallnotice;
    }

    public String getUpdatedate() {
        return updatedate;
    }

    public void setUpdatedate(String updatedate) {
        this.updatedate = updatedate;
    }

    public String getNoticetype() {
        return noticetype;
    }

    public void setNoticetype(String noticetype) {
        this.noticetype = noticetype;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
}
