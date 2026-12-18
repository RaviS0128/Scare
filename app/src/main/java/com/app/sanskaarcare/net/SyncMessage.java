package com.app.sanskaarcare.net;

/**
 * Created by ist on 18/12/16.
 */

public class SyncMessage {
    private boolean isSuccess;
    private String result;

    public SyncMessage(){

    }
    public SyncMessage(String result, boolean isSuccess){
        this.result = result;
        this.isSuccess = isSuccess;
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public void setSuccess(boolean success) {
        isSuccess = success;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }
}
