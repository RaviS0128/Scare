package materialdesign.retrofitlibrary;


import android.util.Log;

import java.io.File;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.HashMap;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

//import okhttp3.ResponseBody;

//import retrofit.Call;
//import retrofit.Callback;
//import retrofit2.Response;

/**
 * Created by innoeye on 19/4/16.
 * Get instanse of RetrofitRequestHandler in your activity and call Retrofit methods
 */
public class RetrofitSyncRequestHandler {

    private static RetrofitSyncRequestHandler instance = null;
    String TAG = RetrofitSyncRequestHandler.class.getSimpleName();
    private RestClient restClient;


    private RetrofitSyncRequestHandler() {
        restClient = new RestClient();
    }

    public static RetrofitSyncRequestHandler getInstance(String hostUrl) {
        if (instance == null) {
            setHostUrl(hostUrl);
            instance = new RetrofitSyncRequestHandler();
        }
        return instance;
    }


    private static void setHostUrl(String hostUrl) {
        RestClient.hostUrl = hostUrl;
    }

    // config pb, name of url,

    /**
     * concinnate url and query params
     *
     * @param url:         url
     * @param querykeys:   name of query params
     * @param queryValues: values of query params
     * @return: url with query params
     */
    private static String createUrl(String url, String[] querykeys, String[] queryValues) {
        String query2[] = arrangeQuery(querykeys, queryValues);
        return addQuery(url, query2);

    }

    /**
     * @param statement
     * @param value
     * @return
     */
    private static String[] arrangeQuery(String[] statement, String[] value) {
        if (statement != null && value != null && statement.length == value.length) {
            String[] arangement = new String[statement.length];
            for (int i = 0; i < statement.length; i++) {
                arangement[i] = statement[i] + "=" + value[i];

            }
            return arangement;
        }
        return null;
    }

    /**
     * Add query param to url
     *
     * @param url    : url
     * @param query: query params of url
     * @return : url contains query params
     */
    private static String addQuery(String url, String[] query) {
        if (query != null && query.length > 0) {
            url = url + "?" + query[0];
            for (int i = 1; i < query.length; i++) {
                url = url + "&" + query[i];
            }
        }
        return url;
    }



  /*===============================================================================================================================
    ================================================ Sync Calls ===============================================================
    ===============================================================================================================================*/


    /**
     * Handle Post method call
     *
     * @param pathUrl:     remaining url without base url
     * @param queryParam:  name of query params
     * @param queryValues: values of query params
     * @param bodyObject:  body of url
     */

    public SyncResponse sendRetrofitPostSyncCall(String pathUrl, String[] queryParam,
                                                 String[] queryValues,
                                                 Object bodyObject, HashMap<String, String> header) {
        SyncResponse syncResponse = null;
        AppLog.d(TAG, "Retrofit POST With BODY URL ---> " + pathUrl);
        try {
            String Url = createUrl(pathUrl, queryParam, queryValues);
            restClient.clearHeaders();
            restClient.addHeaders(header);
            Call<ResponseBody> call;
            if ("".equalsIgnoreCase(bodyObject.toString())) {
                call = restClient.getService().post(Url);
            } else {
                call = restClient.getService().post(Url, bodyObject);
            }
            Response<ResponseBody> response = call.execute();
            if (!call.isCanceled()) {
                syncResponse = new SyncResponse(response, true, null);
            }
        } catch (SocketTimeoutException e) {
            AppLog.d(TAG, "sendRetrofitGetSyncCall ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        } catch (ConnectException e) {
            AppLog.d(TAG, "sendRetrofitGetSyncCall ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        } catch (Exception e) {
            AppLog.d(TAG, "sendRetrofitPostWithBody ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        }
        return syncResponse;

    }

    /**
     * Handle Post method call
     *
     * @param pathUrl:     remaining url without base url
     * @param queryParam:  name of query params
     * @param queryValues: values of query params
     * @param bodyObject:  body of url
     */

    //        Don't delete this method it is used in fttx RolloutSurvey
    public SyncResponse sendRetrofitPostSyncCall(String pathUrl, String[] queryParam,
                                                 String[] queryValues,
                                                 String bodyObject, HashMap<String, String> header) {
        SyncResponse syncResponse = null;
        AppLog.d(TAG, "Retrofit POST With BODY URL ---> " + pathUrl);
        try {
            String Url = createUrl(pathUrl, queryParam, queryValues);
            restClient.clearHeaders();
            restClient.addHeaders(header);
            Call<ResponseBody> call;
            if ("".equalsIgnoreCase(bodyObject.toString())) {
                call = restClient.getService().post(Url);
            } else {
                call = restClient.getService().post(Url, RequestBody.create(MediaType.parse("application/json"),bodyObject));
            }
            Response<ResponseBody> response = call.execute();
            if (!call.isCanceled()) {
                syncResponse = new SyncResponse(response, true, null);
            }
        } catch (SocketTimeoutException e) {
            AppLog.d(TAG, "sendRetrofitGetSyncCall ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        } catch (ConnectException e) {
            AppLog.d(TAG, "sendRetrofitGetSyncCall ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        } catch (Exception e) {
            AppLog.d(TAG, "sendRetrofitPostWithBody ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        }
        return syncResponse;

    }

    /**
     * Handle Get method call
     *
     * @param pathUrl:     path url without base url
     * @param queryParam:  name of query params
     * @param queryValues: values of query params
     */

    public SyncResponse sendRetrofitGetSyncCall(String pathUrl, String[] queryParam,
                                                String[] queryValues, HashMap<String, String> header) {
        SyncResponse syncResponse = null;
        AppLog.d(TAG, "Retrofit GET URL ---> " + pathUrl);
        try {
            String Url = createUrl(pathUrl, queryParam, queryValues);
            restClient.clearHeaders();
            restClient.addHeaders(header);

            Call<ResponseBody> call = restClient.getService().get(Url);
            Response<ResponseBody> response = call.execute();
            if (!call.isCanceled()) {
                syncResponse = new SyncResponse(response, true, null);
            }
        } catch (SocketTimeoutException e) {
            AppLog.d(TAG, "sendRetrofitGetSyncCall ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        } catch (ConnectException e) {
            AppLog.d(TAG, "sendRetrofitGetSyncCall ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        } catch (Exception e) {
            AppLog.d(TAG, "sendRetrofitGetSyncCall ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        }
        return syncResponse;
    }


    public SyncResponse uploadFileSyncCall(String pathUrl, String[] queryParam, String[] queryValues,
                                           File file, String fileKey, HashMap<String, String> header) {
        AppLog.d(TAG, "Retrofit UPLOAD URL ---> " + pathUrl);
        SyncResponse syncResponse = null;
        try {

            AppLog.d(TAG, "File name--" + file.getName());
            AppLog.d(TAG, "File Path--" + file.getPath());

            RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), file);
            //  MultipartBody.Part is used to send also the actual file name
            MultipartBody.Part body = MultipartBody.Part.createFormData(fileKey, file.getName(), requestFile);

            String Url = createUrl(pathUrl, queryParam, queryValues);
//            Url = RestClient.hostUrl + Url;
            restClient.clearHeaders();
            restClient.addHeaders(header);
            Call<ResponseBody> call = restClient.getService().uploadFile(Url, "multipart/form-data", body);
            Response<ResponseBody> response = call.execute();
            if (!call.isCanceled()) {
                syncResponse = new SyncResponse(response, true, null);
            }
        } catch (SocketTimeoutException e) {
            AppLog.d(TAG, "sendRetrofitGetSyncCall ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        } catch (ConnectException e) {
            AppLog.d(TAG, "sendRetrofitGetSyncCall ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        } catch (Exception e) {
            AppLog.d(TAG, "sendRetrofitGetSyncCall ---> Exception");
            e.printStackTrace();
            syncResponse = new SyncResponse(null, false, e);
        }
        return syncResponse;
    }


    /*===============================================================================================================================
    ================================================ Retrofit Async Calls=================================================================
    ===============================================================================================================================*/

    public Call<ResponseBody> sendRetrofitPostAsyncCall(String pathUrl, String[] queryParam,
                                                        String[] queryValues, Object bodyObject, HashMap<String, String> header, final ResponseCallback callback) {
        AppLog.d(TAG, "Retrofit POST With BODY URL ---> " + pathUrl);
        try {
            String Url = createUrl(pathUrl, queryParam, queryValues);
            restClient.clearHeaders();
            restClient.addHeaders(header);
            Call<ResponseBody> call = null;
            if ("".equalsIgnoreCase(bodyObject.toString())) {
                call = restClient.getService().post(Url);
            } else {
                call = restClient.getService().post(Url, bodyObject);
            }

            call.enqueue(new Callback<ResponseBody>() {
                             @Override
                             public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                 AppLog.d(TAG, "sendRetrofitPostWithBody ---> onResponse");
                                 AppLog.d(TAG, "URL : " + response.raw().request().url());
                                 AppLog.d(TAG, "Status Code : " + response.code());
                                 AppLog.d(TAG, "Headers  : " + response.headers());
                                 callback.onResponse(call, response);
                             }

                             @Override
                             public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                                 AppLog.d(TAG, "sendRetrofitPostWithBody ---> onFailure");
                                 callback.onFailure(call, throwable);
                             }
                         }
            );

            return call;
        } catch (Exception e) {
            AppLog.d(TAG, "sendRetrofitPostWithBody ---> Exception");
            e.printStackTrace();

            return null;
        }

    }

    public Call<ResponseBody> sendRetrofitGetAsyncCall(String pathUrl, String[] queryParam,
                                                       String[] queryValues, HashMap<String, String> header, final ResponseCallback callback) {
        AppLog.d(TAG, "Retrofit GET URL ---> " + pathUrl);
        try {

            String Url = createUrl(pathUrl, queryParam, queryValues);
            restClient.clearHeaders();

            restClient.addHeaders(header);
            Call<ResponseBody> call = restClient.getService().get(Url);
            call.enqueue(new Callback<ResponseBody>() {
                             @Override
                             public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                 AppLog.d(TAG, "sendRetrofitGet ---> onResponse");
                                 AppLog.d(TAG, "URL : " + response.raw().request().url());
                                 AppLog.d(TAG, "Status Code : " + response.code());
                                 AppLog.d(TAG, "Headers  : " + response.headers());
                                 callback.onResponse(call, response);
                             }

                             @Override
                             public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                                 AppLog.d(TAG, "sendRetrofitGet ---> onResponse");
                                 callback.onFailure(call, throwable);
                             }
                         }
            );

            return call;
        } catch (Exception e) {
            AppLog.d(TAG, "sendRetrofitGet ---> Exception");
            e.printStackTrace();

            return null;
        }
    }

    public Call<ResponseBody> uploadFileAsyncCall(String pathUrl, String[] queryParam, String[] queryValues,
                                                  File file, String fileKey, final HashMap<String, String> header, final ResponseCallback callback) {
        AppLog.d(TAG, "Retrofit UPLOAD URL ---> " + pathUrl);
        try {


            AppLog.d(TAG, "File name--" + file.getName());

            AppLog.d(TAG, "File Path--" + file.getPath());

            RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), file);
            //  MultipartBody.Part is used to send also the actual file name
            MultipartBody.Part body = MultipartBody.Part.createFormData(fileKey, file.getName(), requestFile);

            String Url = createUrl(pathUrl, queryParam, queryValues);
            restClient.clearHeaders();
            restClient.addHeaders(header);

            Call<ResponseBody> call = restClient.getService().uploadFile(Url, "multipart/form-data", body);
            call.enqueue(new Callback<ResponseBody>() {
                             @Override
                             public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                 AppLog.d(TAG, "uploadFile ---> onResponse");
                                 AppLog.d(TAG, "URL : " + response.raw().request().url());
                                 AppLog.d(TAG, "Status Code : " + response.code());
                                 AppLog.d(TAG, "Headers  : " + response.headers());
                                 callback.onResponse(call, response);
                             }

                             @Override
                             public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                                 AppLog.d(TAG, "uploadFile ---> onFailure");
                                 callback.onFailure(call, throwable);
                             }
                         }
            );

            return call;
        } catch (Exception e) {
            AppLog.d(TAG, "uploadFile ---> Exception");
            e.printStackTrace();

            return null;
        }
    }


    public Call<ResponseBody> sendRetrofitPostForFiledValueAsyncsCall(String pathUrl, String[] queryParam, String[] queryValues,
                                                                      HashMap<String, String> fields, HashMap<String, String> header, final ResponseCallback callback) {
        AppLog.d(TAG, "Retrofit POST URL ---> " + pathUrl);
        try {
            String Url = createUrl(pathUrl, queryParam, queryValues);
            restClient.clearHeaders();
            restClient.addHeaders(header);
            Call<ResponseBody> call = restClient.getService().post(Url, fields);
            call.enqueue(new Callback<ResponseBody>() {
                             @Override
                             public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                 AppLog.d(TAG, "sendRetrofitPost ---> onResponse");
                                 AppLog.d(TAG, "URL : " + response.raw().request().url());
                                 AppLog.d(TAG, "Status Code : " + response.code());
                                 AppLog.d(TAG, "Headers  : " + response.headers());
                                 callback.onResponse(call, response);
                             }

                             @Override
                             public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                                 AppLog.d(TAG, "sendRetrofitPost ---> onFailure");
                                 callback.onFailure(call, throwable);
                             }
                         }
            );

            return call;
        } catch (Exception e) {
            AppLog.d(TAG, "sendRetrofitPost ---> Exception");
            e.printStackTrace();

            return null;
        }
    }


}
