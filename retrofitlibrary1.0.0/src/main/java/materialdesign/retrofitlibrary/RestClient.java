package materialdesign.retrofitlibrary;


import com.google.gson.Gson;

import java.io.IOException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.FieldMap;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Url;


public class RestClient {

    public static String hostUrl = "";
    private static Map<String, String> headers = new ConcurrentHashMap<>();
    private HttpBinService service;

    public void clearMemory() {
        headers = null;
        hostUrl = null;
    }

    /**
     * Create Retrofit object
     */
    public RestClient() {
        try {
            HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor(new HttpLoggingInterceptor.Logger() {
                @Override
                public void log(String message) {
                    AppLog.e("Http req", message);
                }
            });


            // Create a trust manager that does not validate certificate chains
            final TrustManager[] trustAllCerts = new TrustManager[]{new X509TrustManager() {
                @Override
                public void checkClientTrusted(
                        X509Certificate[] chain,
                        String authType) throws CertificateException {
                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            }};

            // Install the all-trusting trust manager
            final SSLContext sslContext = SSLContext.getInstance("TLSv1");
            sslContext.init(null, trustAllCerts, new java.security.SecureRandom());

            // Create an ssl socket factory with our all-trusting manager


            int SOCKET_TIME_OUT_AVG = 2 * 60;
            int CONNECTION_TIME_OUT = 1 * 60;
            OkHttpClient okClient = new OkHttpClient.Builder().readTimeout(SOCKET_TIME_OUT_AVG
                    , TimeUnit.SECONDS).
                    connectTimeout(CONNECTION_TIME_OUT, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true)
                    .sslSocketFactory(sslContext.getSocketFactory()).hostnameVerifier(new HostnameVerifier() {
                        @Override
                        public boolean verify(String hostname, SSLSession session) {
                            return true;
                        }
                    }).addInterceptor(new okhttp3.Interceptor() {
                        @Override
                        public okhttp3.Response intercept(Chain chain) throws IOException {
                            okhttp3.Request.Builder builder = chain.request().newBuilder();
                            // adding header to Url
                            Iterator<Map.Entry<String, String>> iterator = headers.entrySet().iterator();
                            while (iterator.hasNext()){
                                Map.Entry<String, String> next = iterator.next();
                                builder.addHeader(next.getKey(), next.getValue());
                            }
                            return chain.proceed(builder.build());
                        }
                    })
                    .build();

            Retrofit client = new Retrofit.Builder()
                    .baseUrl(hostUrl)
                    .client(okClient)
                    .addConverterFactory(GsonConverterFactory.create(new Gson()))
                    .build();
            service = client.create(HttpBinService.class);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * Get the API service to execute calls with
     */

    public HttpBinService getService() {
        return service;
    }

    /**
     * Interface to handle  http methods
     */
    public interface HttpBinService {
        @FormUrlEncoded
        @POST
        Call<ResponseBody> post(@Url String url, @FieldMap Map<String, String> map);

//        Don't delete this method it is used in fttx RolloutSurvey
        @POST
        Call<ResponseBody> post(@Url String url, @Body RequestBody object);

        @POST
        Call<ResponseBody> post(@Url String url, @Body Object object);

        @POST
        Call<ResponseBody> post(@Url String url);

        @GET
        Call<ResponseBody> get(@Url String url);

        @Multipart
        @Headers({"charset:UTF-8" ,"boundary:\"--abc--\""})
        @POST()
        Call<ResponseBody> uploadFile(@Url String url, @Header("Content-Type") String header, @Part MultipartBody.Part file);

        @Multipart
        @Headers({"charset:UTF-8", "Content-Type:multipart/form-data;\"boundary:\"--abc--\""})
        @POST()
        Call<ResponseBody> uploadFileAsMultipartBoundary(@Url String url, @Part MultipartBody.Part file);


    }

    /**
     * Add multiple headers
     */
    public void addHeaders(Map<String, String> headers) {
        if (headers != null && headers.size() > 0) {
            this.headers.putAll(headers);
        }
    }

    /**
     * Remove all headers
     */
    public void clearHeaders() {
        headers.clear();
    }

}
