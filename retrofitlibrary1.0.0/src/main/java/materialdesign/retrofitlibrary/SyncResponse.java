package materialdesign.retrofitlibrary;

import okhttp3.ResponseBody;
import retrofit2.Response;

/**
 * Created by ist on 18/12/16.
 */

public class SyncResponse {
    private boolean isSuccess;
    private Exception exception;
    private Response<ResponseBody> result;

    public SyncResponse(){

    }
    public SyncResponse(Response<ResponseBody> response, boolean isSuccess,Exception exception){
        this.result = response;
        this.isSuccess = isSuccess;
        this.exception = exception;
    }

    public Exception getException() {
        return exception;
    }

    public void setException(Exception exception) {
        this.exception = exception;
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public void setSuccess(boolean success) {
        isSuccess = success;
    }

    public Response<ResponseBody> getResult() {
        return result;
    }

    public void setResult(Response<ResponseBody> result) {
        this.result = result;
    }
}
