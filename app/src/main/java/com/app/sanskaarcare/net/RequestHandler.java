package com.app.sanskaarcare.net;

import android.util.Log;


import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.HashMap;

import materialdesign.retrofitlibrary.ResponseCallback;
import materialdesign.retrofitlibrary.RetrofitSyncRequestHandler;
import materialdesign.retrofitlibrary.SyncResponse;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class RequestHandler implements RetroConstants {

    private static final String TAG = RequestHandler.class.getSimpleName();
    private static RequestHandler _instance;
    public static String csrfToken = "csrfToken", jSessionId;
    public static String refererValue = UrlConfig.BASE_URL;
    private static RetrofitSyncRequestHandler retrofitRequestHandler;

    private RequestHandler() {

    }

    public void setInstanceToNull() {
        _instance = null;
    }

    public static RequestHandler getInstance() {
        if (_instance == null) {
            _instance = new RequestHandler();
            retrofitRequestHandler = RetrofitSyncRequestHandler.getInstance(UrlConfig.BASE_URL);
        }

        return _instance;
    }

//    public void sendLoginRequest(String url, String userName, String password, String deviceNumber, final Callback callback) {
//        HashMap<String, String> nameValuePairHashmap = new HashMap<>();
//        nameValuePairHashmap.put("userid", userName);
//        nameValuePairHashmap.put("checksum", password);
//        nameValuePairHashmap.put("IMEI", deviceNumber);
//        RetrofitSyncRequestHandler.getInstance(UrlConfig.BASE_URL).sendRetrofitPostForFiledValueAsyncsCall(url, null, null, nameValuePairHashmap, HeaderAssets.getloginHeaders(), new ResponseCallback() {
//            @Override
//            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
//                try {
//                    if (!call.isCanceled()) {
//                        String responseMsg = "";
//                        int statusCode = response.code();
//
//                        if (response.body() != null) {
//                            responseMsg = response.body().string();
//                        }
//
//                        Log.d(TAG, "Login Status Code : " + statusCode);
//                        Log.d(TAG, "Login Response : " + responseMsg);
//
//                        manageCookie(response);
//
//                        if (!isServerResponseCodeValid(statusCode).equalsIgnoreCase(SUCCESS)) {
//                            callback.onResult(SERVICE_UNAVAILABLE, false);
//                        }
//
//                        if (statusCode == 503) {
//                            callback.onResult(SERVICE_UNAVAILABLE, false);
//                            return;
//                        }
//
//                        if (responseMsg.toLowerCase().contains(BAD_CREDENTIALS.toLowerCase())) {
//                            callback.onResult(WRONG_LOGIN_MSG, false);
//                            return;
//                        }
//
//                        if (responseMsg.contains(BLOCKED_DEVICE)) {
//                            callback.onResult(BLOCKED_DEVICE, false);
//                        }
//
//                        if (responseMsg.contains("<!DOCTYPE html>")) {
//                            callback.onResult(WRONG_LOGIN_MSG, false);
//                        }
//
//                        if (statusCode == 200) {
//                            callback.onResult(responseMsg, true);
//                        }
//
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                    callback.onResult(WRONG_LOGIN_MSG, false);
//                } finally {
//                    return;
//                }
//            }
//
//            @Override
//            public void onFailure(Call<ResponseBody> call, Throwable throwable) {
//                Log.d(TAG, "Login onFailure ");
//                Log.e(TAG, "Error : " + throwable.getMessage());
//                Log.e(TAG, "call.isCanceled() : " + call.isCanceled());
//                if (!call.isCanceled()) {
//                    if (throwable instanceof ConnectException) {
//                        callback.onResult(SERVER_DOWN, false);
//                        return;
//                    } else if (throwable instanceof NullPointerException) {
//                        callback.onResult(WRONG_LOGIN_MSG, false);
//                        return;
//                    } else if (throwable instanceof UnknownHostException || throwable instanceof SocketException) {
//                        callback.onResult(NETWORK_ERROR, false);
//                        return;
//                    } else if (throwable instanceof Exception) {
//                        callback.onResult(REQUEST_TIMEOUT, false);
//                        return;
//                    }
//                }
//            }
//        });
//    }

    /*===============================================================================================================================
    ================================================ Sync Calls =================================================================
    ===============================================================================================================================*/


    public SyncMessage sendGetRequest(String url) {
        SyncMessage response = null;
      //  HashMap<String, String> header = HeaderAssets.getGETHeaders();
        SyncResponse syncResponse = retrofitRequestHandler.sendRetrofitGetSyncCall(url, null, null, null);
        if (syncResponse != null) {
            if (syncResponse.isSuccess()) {
                response = handleRetrofitResponse(syncResponse.getResult());
            } else {
                response = handleRetrofitException(syncResponse.getException());
            }

        } else {
            return new SyncMessage(PROBLEM_IN_FETCHING_DATA, false);
        }
        return response;
    }

    public SyncMessage sendPostRequestWithBody(String postRequestUrl, String json) {
        SyncMessage response = null;
        SyncResponse syncResponse = retrofitRequestHandler.sendRetrofitPostSyncCall(postRequestUrl, null, null, json, null);
        if (syncResponse != null) {

            if (syncResponse.isSuccess()) {
                response = handleRetrofitResponse(syncResponse.getResult());
            } else {
                response = handleRetrofitException(syncResponse.getException());
            }

        } else {
            return new SyncMessage(PROBLEM_IN_FETCHING_DATA, false);
        }
        return response;
    }

    public SyncMessage sendUploadFileRequest(final String url, String filePath, String fileDataKey) {
        SyncMessage response = null;
        File file = new File(filePath);
        Log.i(TAG, "UPLOAD filename : " + file.getName());
        SyncResponse syncResponse = retrofitRequestHandler.uploadFileSyncCall(url, null, null, file, fileDataKey, null);

        if (syncResponse != null) {
            if (syncResponse.isSuccess()) {
                response = handleRetrofitResponse(syncResponse.getResult());
            } else {
                response = handleRetrofitException(syncResponse.getException());
            }
        } else {
            return new SyncMessage(PROBLEM_IN_UPLOADING_DATA, false);
        }
        return response;
    }

    public SyncMessage downloadFile(String pathUrl, final String fileName, String targetPath) {
        SyncMessage syncMessage = null;
        SyncResponse syncResponse = retrofitRequestHandler.sendRetrofitGetSyncCall(pathUrl, null, null, null);

        if (syncResponse != null) {
            if (syncResponse.isSuccess()) {

                manageCookie(syncResponse.getResult());
                int statusCode = syncResponse.getResult().code();


                Log.d(TAG, "Get Request Status Code : " + statusCode);

                String serverResponseCodeValue = isServerResponseCodeValid(statusCode);

                if (!serverResponseCodeValue.equalsIgnoreCase(SUCCESS)) {
                    return new SyncMessage(serverResponseCodeValue, false);
                }
                String serverResponsDataValue = isServerResponseDataValid(syncResponse.getResult().body().toString());
                if (!serverResponsDataValue.equalsIgnoreCase(SUCCESS)) {
                    return new SyncMessage(serverResponsDataValue, false);
                }
                try {
                    OutputStream outputStream = null;

                    File filePath = new File(targetPath);
                    if (!filePath.exists()) {
                        filePath.mkdir();
                    }
                    filePath = new File(targetPath + File.separator + fileName);
                    outputStream = new FileOutputStream(filePath);

                    boolean isFileWritten = writeFile(outputStream, syncResponse.getResult().body().byteStream());

                    if (isFileWritten) {
                        Log.e("file written", isFileWritten + ">>" + filePath.getAbsolutePath());
                        syncMessage = new SyncMessage(filePath.getAbsolutePath(), true);
                    }
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                    return new SyncMessage(PROBLEM_IN_FETCHING_DATA, false);
                }
            } else {
                syncMessage = new SyncMessage(handleRetrofitException(syncResponse.getException()).getResult(), false);
            }
        }
        return syncMessage;
    }

   /*===============================================================================================================================
    ================================================ Retrofit Async Calls=================================================================
    ===============================================================================================================================*/

    public Call<ResponseBody> sendGetRequestAsync(String url, final Callback callback) {
        return retrofitRequestHandler.sendRetrofitGetAsyncCall(url, null, null, null, new ResponseCallback() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (!call.isCanceled()) {
                    SyncMessage result = handleRetrofitResponse(response);
                    callback.onResult(result.getResult(), false);
                    return;
                } else {
                    callback.onResult(PROBLEM_IN_FETCHING_DATA, false);
                    return;
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {

                Log.d(TAG, "GetRequest onFailure ");
                Log.e(TAG, "Error : " + throwable.getMessage());
                Log.e(TAG, "call.isCanceled() : " + call.isCanceled());
                if (!call.isCanceled()) {
                    if (throwable instanceof ConnectException) {
                        callback.onResult(SERVER_DOWN, false);
                        return;
                    } else if (throwable instanceof UnknownHostException || throwable instanceof SocketException) {
                        callback.onResult(NETWORK_ERROR, false);
                        return;
                    } else if (throwable instanceof Exception) {
                        callback.onResult(REQUEST_TIMEOUT, false);
                        return;
                    }
                }
            }
        });
    }

    public Call<ResponseBody> sendPostRequestWithBodyAsync(String postRequestUrl, Object json, final Callback callback) {
        return retrofitRequestHandler.sendRetrofitPostAsyncCall(postRequestUrl, null, null, json, null, new ResponseCallback() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (!call.isCanceled()) {
                    SyncMessage result = handleRetrofitResponse(response);
                    callback.onResult(result.getResult(), false);
                    return;
                } else {
                    callback.onResult(PROBLEM_IN_FETCHING_DATA, false);
                    return;
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                Log.d(TAG, "PostBodyRequest onFailure ");
                Log.e(TAG, "Error : " + throwable.getMessage());
                Log.e(TAG, "call.isCanceled() : " + call.isCanceled());
                if (!call.isCanceled()) {
                    if (throwable instanceof ConnectException) {
                        callback.onResult(SERVER_DOWN, false);
                        return;
                    } else if (throwable instanceof UnknownHostException || throwable instanceof SocketException) {
                        callback.onResult(NETWORK_ERROR, false);
                        return;
                    } else if (throwable instanceof Exception) {
                        callback.onResult(REQUEST_TIMEOUT, false);
                        return;
                    }
                }
            }
        });

    }

    public Call<ResponseBody> sendUploadFileRequestAsync(final String url, File file, String fileDataKey, final Callback callback) {
        return retrofitRequestHandler.uploadFileAsyncCall(url, null, null, file, fileDataKey, null, new ResponseCallback() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (!call.isCanceled()) {
                    SyncMessage result = handleRetrofitResponse(response);
                    callback.onResult(result.getResult(), false);
                    return;
                } else {
                    callback.onResult(PROBLEM_IN_UPLOADING_DATA, false);
                    return;
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {

                Log.d(TAG, "GetRequest onFailure ");
                Log.e(TAG, "Error : " + throwable.getMessage());
                Log.e(TAG, "call.isCanceled() : " + call.isCanceled());
                if (!call.isCanceled()) {
                    if (throwable instanceof ConnectException) {
                        callback.onResult(SERVER_DOWN, false);
                        return;
                    } else if (throwable instanceof UnknownHostException || throwable instanceof SocketException) {
                        callback.onResult(NETWORK_ERROR, false);
                        return;
                    } else if (throwable instanceof Exception) {
                        callback.onResult(REQUEST_TIMEOUT, false);
                        return;
                    }
                }
            }
        });

    }

    public Call<ResponseBody> downloadFileAsync(String pathUrl, final String fileName, final Callback callback) {

        return retrofitRequestHandler.sendRetrofitGetAsyncCall(pathUrl, null, null, null, new ResponseCallback() {

            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {

                if (!call.isCanceled()) {
                    manageCookie(response);
                    int statusCode = response.code();
                    Log.d(TAG, "Get Request Status Code : " + statusCode);
                    String serverResponseCodeValue = isServerResponseCodeValid(statusCode);
                    if (!serverResponseCodeValue.equalsIgnoreCase(SUCCESS)) {
                        callback.onResult(serverResponseCodeValue, false);
                        return;
                    }
                    String serverResponsDataValue = isServerResponseDataValid(response.body().toString());
                    if (!serverResponsDataValue.equalsIgnoreCase(SUCCESS)) {
                        callback.onResult(serverResponsDataValue, false);
                        return;
                    }
                    if (response.isSuccessful()) {
                        OutputStream outputStream = null;
                        String targetPath = null;

                        File filePath = new File(targetPath);
                        if (!filePath.exists()) {
                            filePath.mkdir();
                        }
                        filePath = new File(targetPath + File.separator + fileName);
                        try {
                            outputStream = new FileOutputStream(filePath);


                            boolean isFileWritten = writeFile(outputStream, response.body().byteStream());

                            if (isFileWritten) {
                                callback.onResult(filePath.getAbsolutePath(), false);
                                return;
                            } else {
                                callback.onResult(PROBLEM_IN_FETCHING_DATA, false);
                                return;
                            }
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }
                    } else {
                        callback.onResult(PROBLEM_IN_FETCHING_DATA, false);
                        return;
                    }
                    return;
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                Log.d(TAG, "GetRequest onFailure ");
                Log.e(TAG, "Error : " + throwable.getMessage());
                Log.e(TAG, "call.isCanceled() : " + call.isCanceled());
                if (!call.isCanceled()) {
                    if (throwable instanceof ConnectException) {
                        callback.onResult(SERVER_DOWN, false);
                        return;
                    } else if (throwable instanceof UnknownHostException || throwable instanceof SocketException) {
                        callback.onResult(NETWORK_ERROR, false);
                        return;
                    } else if (throwable instanceof Exception) {
                        callback.onResult(REQUEST_TIMEOUT, false);
                        return;
                    }
                }
            }
        });

    }

    /*===============================================================================================================================
    ================================================ Handle Response =================================================================
    ===============================================================================================================================*/


    public String isServerResponseCodeValid(int statusCode) {
        switch (statusCode) {
            case STATUS_OK:
                return SUCCESS;
            case STATUS_NO_CONTENT:
                return PROBLEM_IN_FETCHING_DATA;
            case METHOD_NOT_FOUND:
                return PROBLEM_IN_FETCHING_DATA;
            case STATUS_SERVER_ERROR:
                return PROBLEM_IN_FETCHING_DATA;
            case STATUS_SERVICE_NOT_AVAILABLE:
                return SERVICE_UNAVAILABLE;
        }
        return PROBLEM_IN_FETCHING_DATA;
    }

    private String isServerResponseDataValid(String msg) {
        if (msg.contains(DOCTYPE_HTML) || msg.contains(DOCTYPE_html) || (msg.contains("Login with your Username and Password"))) {
            return SESSION_EXPIRED;
        } else if (msg == null || msg.isEmpty() || msg.contains(ERROR_MSG) || msg.contains(ERROR_CODE)) {
            return PROBLEM_IN_FETCHING_DATA;
        }
        return SUCCESS;
    }

    public boolean writeFile(OutputStream output, InputStream input) {
        try {
            byte[] buffer = new byte[1024];
            int len1 = 0;
            while ((len1 = input.read(buffer)) > 0) {
                output.write(buffer, 0, len1);
            }
            output.close();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }

    private SyncMessage handleRetrofitException(Exception exception) {
        if (exception instanceof ConnectException) {
            return new SyncMessage(SERVER_DOWN, false);
        } else if (exception instanceof SocketTimeoutException) {
            return new SyncMessage(REQUEST_TIMEOUT, false);
        } else if (exception instanceof Exception) {
            return new SyncMessage(PROBLEM_IN_FETCHING_DATA, false);
        }
        return new SyncMessage(PROBLEM_IN_FETCHING_DATA, false);
    }

    private SyncMessage handleRetrofitResponse(Response<ResponseBody> response) {
        try {
            if (response != null) {
                String responseMsg = "";
                manageCookie(response);
                int statusCode = response.code();

                if (response.body() != null) {
                    responseMsg = response.body().string();
                }

                Log.d(TAG, "Get Request Status Code : " + statusCode);
                Log.d(TAG, "Get Request Response : " + responseMsg);

                String serverResponseCodeValue = isServerResponseCodeValid(statusCode);

                if (!serverResponseCodeValue.equalsIgnoreCase(SUCCESS)) {
                    return new SyncMessage(serverResponseCodeValue, false);
                }

                String serverResponsDataValue = isServerResponseDataValid(responseMsg);
                if (!serverResponsDataValue.equalsIgnoreCase(SUCCESS)) {
                    return new SyncMessage(serverResponsDataValue, false);
                }
                return new SyncMessage(responseMsg, true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new SyncMessage(PROBLEM_IN_FETCHING_DATA, false);
        }
        return new SyncMessage(PROBLEM_IN_FETCHING_DATA, false);
    }

    private void manageCookie(Response<ResponseBody> response) {
        if (response != null && response.headers() != null && response.headers().get("Set-Cookie") != null) {
            jSessionId = (response.headers().get("Set-Cookie").toString().
                    substring(response.headers().get("Set-Cookie").toString().indexOf("=") + 1, response.headers().get("Set-Cookie").toString().indexOf(";"))) + ";";
            Log.i(TAG, "Session ID--->" + jSessionId);
        }
    }
}