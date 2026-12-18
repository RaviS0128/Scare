package com.app.sanskaarcare.net;

/**
 * Created by ist on 16/12/16.
 */

public interface RetroConstants {

    String SUCCESS = "success";
    String SUCCESS_BLANK = "success handling";
    String UPLOAD_SUCCESS = "Data Synced Successfully";
    String SERVICE_UNAVAILABLE = "Service Temporarily Unavailable";
    String BAD_CREDENTIALS = "Bad credentials";
    String WRONG_LOGIN_MSG = "Please enter a valid username or password";
    String BLOCKED_DEVICE = "Logged In device is blocked";
    String SESSION_EXPIRED = "Session Expired, Please login again!";

    String SERVER_DOWN = "Server is Down, Please try later";
    String NETWORK_ERROR = "Network error, Please try again";
    String REQUEST_TIMEOUT = "Request Timed out, Please try again";

    String PROBLEM_IN_FETCHING_DATA = "There is some problem in fetching data";
    String PROBLEM_IN_UPLOADING_DATA = "There is some problem in uploading data";
    String SOMETHING_WENT_WRONG = "Something went wrong";
    String FILE_NOT_FOUND = "File Not Found";


    /*HTTP Resonse codes*/
    int STATUS_OK = 200;
    int STATUS_NO_CONTENT = 204;
    int METHOD_NOT_FOUND = 404;
    int STATUS_SERVER_ERROR = 500;
    int STATUS_SERVICE_NOT_AVAILABLE = 503;
    int STATUS_UNAUTHORIZED = 401;
    int INVALID_RESPONSE = -1;
    int VALID_RESPONSE = 1;
    int ZERO = 0;

    String LOGIN_HTML = "This is login.jsp";
    String DOCTYPE_HTML = "<!DOCTYPE HTML>";
    String DOCTYPE_html = "<!DOCTYPE html>";
    String ERROR_MSG = "errorMsg";
    String ERROR_CODE = "errorCode";
    String ERROR_EXCEP = "excpmesg";
    String ERROR_DASH_404_STATUS_CODE = "Error-404 Status Code";

}
