package com.app.sanskaarcare.fragments;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.DefaultItemAnimator;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.CircularAdapter;
import com.app.sanskaarcare.model.BusRoute;
import com.app.sanskaarcare.model.Circular;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class BusRouteFragment extends Fragment {

    private Context context;
    private TextView txtRouteInchargeMobile, txtRouteInchargeName, txtDriverMobile, txtDriverName, txtBusRoute, txtBusTiming,
            txtBusRouteNo, txtArivalTime, txtBusStopName, txtBusStopNo;
    private BusRoute busRoute;

    private User user;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bus_route_screen, null);
        context = getActivity();

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        initView(view);
        if (Utils.isNetworkAvailable(getActivity())) {
            getData();
        }else{
            Utils.showNetworkToast(getActivity());
        }

        return view;
    }

    public void initView(View view){

        txtRouteInchargeMobile = (TextView) view.findViewById(R.id.txtRouteInchargeMobile);
        txtRouteInchargeName = (TextView) view.findViewById(R.id.txtRouteInchargeName);
        txtDriverMobile = (TextView) view.findViewById(R.id.txtDriverMobile);
        txtDriverName = (TextView) view.findViewById(R.id.txtDriverName);
        txtBusRoute = (TextView) view.findViewById(R.id.txtBusRoute);
        txtBusTiming = (TextView) view.findViewById(R.id.txtBusTiming);
        txtBusRouteNo = (TextView) view.findViewById(R.id.txtBusRouteNo);
        txtArivalTime = (TextView) view.findViewById(R.id.txtArivalTime);
        txtBusStopName = (TextView) view.findViewById(R.id.txtBusStopName);
        txtBusStopNo = (TextView) view.findViewById(R.id.txtBusStopNo);
    }

    public void setData(){

        txtRouteInchargeMobile.setText(busRoute.getRouteinchargemob());
        txtRouteInchargeName.setText(busRoute.getRouteinchargename());
        txtDriverMobile.setText(busRoute.getDriverconactno());
        txtDriverName.setText(busRoute.getDrivername());
        txtBusRoute.setText(busRoute.getRoutedescription());
        txtArivalTime.setText(busRoute.getArrivaltimemorning()+"/"+busRoute.getArrivaltimeafternoon());
        txtBusRouteNo.setText(busRoute.getBusrouteno()+"");
        txtBusStopName.setText(busRoute.getBusstopname());
        txtBusStopNo.setText(busRoute.getBusstopno());
        txtBusTiming.setText(busRoute.getMorningbustiming()+"/"+busRoute.getAfternoonbustiming());

    }

    public void getData() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(context, R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                BusRouteJson busRouteJson = new BusRouteJson();
                busRouteJson.setUserid(user.getUserid());
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.BUS_ROUTE, new Gson().toJson(busRouteJson));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);
                    Gson gson = new Gson();
                    Type type = new TypeToken<BusRoute>() {
                    }.getType();

                    if(obj.optJSONArray("responseData")==null&&obj.optString("responseCode").equalsIgnoreCase("100")){
                        pDialog.dismiss();
                        Utils.showToast(getActivity(),"No data available");
                    }else{
                        String json = obj.getJSONArray("responseData").get(0).toString();
                        busRoute = gson.fromJson(json, type);
                        System.out.println(busRoute.toString());
                        setData();
                        pDialog.dismiss();
                    }



                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

}

class BusRouteJson {

    private String userid;

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }
}
