package materialdesign.retrofitlibrary;


import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;


/**
 * Created by innoeye on 20/4/16.
 */
public interface ResponseCallback {
    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response);
    public void onFailure(Call<ResponseBody> call, Throwable t);
}
