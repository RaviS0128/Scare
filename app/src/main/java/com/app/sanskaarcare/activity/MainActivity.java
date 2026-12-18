package com.app.sanskaarcare.activity;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.StrictMode;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBar;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ExpandableListAdapter;
import android.widget.ExpandableListView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import com.roomorama.caldroid.CaldroidFragment;

import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.CustomExpandableListAdapter;
import com.app.sanskaarcare.fragments.ActivityFragment;
import com.app.sanskaarcare.fragments.AddAttendanceFragment;
import com.app.sanskaarcare.fragments.AddMarkFragment;
import com.app.sanskaarcare.fragments.AllNoticeFragment;
import com.app.sanskaarcare.fragments.AllQuestionFragment;
import com.app.sanskaarcare.fragments.AskQuestionFragment;
import com.app.sanskaarcare.fragments.AssignmentFragment;
import com.app.sanskaarcare.fragments.AttendanceFragment;
import com.app.sanskaarcare.fragments.BusRouteFragment;
import com.app.sanskaarcare.fragments.CircularFragment;
import com.app.sanskaarcare.fragments.ClassTestsFragment;
import com.app.sanskaarcare.fragments.InboxFragment;
import com.app.sanskaarcare.fragments.LeaveApplication;
import com.app.sanskaarcare.fragments.OutBoxFragment;
import com.app.sanskaarcare.fragments.ProfileFragment;
import com.app.sanskaarcare.fragments.SendMsgFragment;
import com.app.sanskaarcare.fragments.SendSMSFragment;
import com.app.sanskaarcare.fragments.StudentProfileFragment;
import com.app.sanskaarcare.fragments.StudentTimeTableFragment;
import com.app.sanskaarcare.fragments.SyllabusFragment;
import com.app.sanskaarcare.fragments.TeacherDiaryFragment;
import com.app.sanskaarcare.fragments.ThoughtFragment;
import com.app.sanskaarcare.fragments.TimeTableFragment;
import com.app.sanskaarcare.fragments.WelcomeParent;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.ExpandableListDataSource;
import com.app.sanskaarcare.utils.Utils;

public class MainActivity extends AppCompatActivity {

    //Toolbar toolbar;
    private DrawerLayout mDrawerLayout;
   // private ActionBarDrawerToggle mDrawerToggle;
    private ActionBarDrawerToggle mDrawerToggle;
    private String[] items;

    private ExpandableListView mExpandableListView;
    private ExpandableListAdapter mExpandableListAdapter;
    private List<String> mExpandableListTitle;

    private Map<String, List<String>> mExpandableListData;
    private Toolbar toolbar;
    private User user;
    private ProgressDialog progressDialog;

    @Nullable
    @Override
    public ActionBar getSupportActionBar() {
        return super.getSupportActionBar();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        progressDialog = new ProgressDialog(this, R.style.MyAlertDialogStyle);
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false);
        mDrawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
//        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
//
//        StrictMode.setThreadPolicy(policy);
//        new Instabug.Builder(getApplication(), "70758211d8798651458aa063d1a1753b")
//                .setInvocationEvents(InstabugInvocationEvent.SHAKE, InstabugInvocationEvent.SCREENSHOT)
//                .build();
        //mActivityTitle = getTitle().toString();
        //checkAndRequestPermissions();
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setTitleTextColor(Color.WHITE);
        // toolbar.setNavigationIcon(R.drawable.menubar);
        Drawable drawable = ContextCompat.getDrawable(getApplicationContext(),
                R.drawable.menu_more);
        toolbar.setOverflowIcon(drawable);
        setSupportActionBar(toolbar);

        mExpandableListView = (ExpandableListView) findViewById(R.id.navList);

        initItems();

        LayoutInflater inflater = getLayoutInflater();

        String userObj = ScarePrefrences.getPref(this, "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        mExpandableListData = ExpandableListDataSource.getData(this, user);
        mExpandableListTitle = new ArrayList(mExpandableListData.keySet());

        addDrawerItems();
        setupDrawer();

        String notifyType=ScarePrefrences.getPref(this,"noti_type","");
        if(!notifyType.equalsIgnoreCase("")){
            redirectToScreen(notifyType);
            ScarePrefrences.deleteKey(this,"noti_type");
        }else {
            if (savedInstanceState == null) {
                selectFirstItemAsDefault();
            }
        }
    }

    private void redirectToScreen(String notifyType) {
        Fragment fragment=null;
        switch (notifyType){
            case "circular":
                removeFragment();
                getSupportActionBar().setTitle("Circular");
                fragment = new CircularFragment();
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.container, fragment)
                        .commit();
                break;
            case "assignment":
                removeFragment();
                getSupportActionBar().setTitle("Assignments");
                fragment = new AssignmentFragment();
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.container, fragment)
                        .commit();
                break;
            case "myquestion":
                removeFragment();
                getSupportActionBar().setTitle("My Questions");
                fragment = new AllQuestionFragment();
                Bundle bundle = new Bundle();
                bundle.putString("queKey", "myQuestion");
                fragment.setArguments(bundle);
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.container, fragment)
                        .commit();
                break;
            case "classtest":
                getSupportActionBar().setTitle("Test/Exam Result");
                removeFragment();
                fragment = new ClassTestsFragment();
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.container, fragment)
                        .commit();
                break;
            case "attendance":
                removeFragment();
                getSupportActionBar().setTitle("Online Attendance");
                fragment = new AddAttendanceFragment();
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.container, fragment)
                        .commit();
                break;
            case "inbox":
                getSupportActionBar().setTitle("My Inbox");
                removeFragment();
                fragment = new InboxFragment();
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.container, fragment)
                        .commit();
                break;
        }

    }


    private void selectFirstItemAsDefault() {
        Fragment fragment = new WelcomeParent();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, fragment, "2")
                .commit();
        getSupportActionBar().setTitle("Dashboard");

    }

    public void showDialog(String msg, final boolean exit) {
        //final ViewGroup dialogView = (ViewGroup) LayoutInflater.from(getActivity()).inflate(R.layout.add_thoughts, null);
        final AlertDialog alertDialog = new AlertDialog.Builder(this, R.style.AppCompatAlertDialogStyle)
                .setMessage(msg).setCancelable(false)
                .setPositiveButton("Yes", null)
                .setNegativeButton("No", null)
                .create();

        alertDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button b = alertDialog.getButton(AlertDialog.BUTTON_POSITIVE);
                b.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        alertDialog.dismiss();
                        if (!exit) {
                            if(Utils.isNetworkAvailable(MainActivity.this))
                            new UserLogoutTask().execute();
                            else{
                                Utils.showNetworkToast(MainActivity.this);
                            }
                        } else {
                            finish();
                        }
                    }
                });

                Button n = alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE);
                n.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        alertDialog.dismiss();
                    }
                });
            }
        });

        alertDialog.show();
    }

    private void initItems() {
        items = getResources().getStringArray(R.array.Header_menu);
    }

    private void addDrawerItems() {
        mExpandableListAdapter = new CustomExpandableListAdapter(this, mExpandableListTitle, mExpandableListData, user);
        mExpandableListView.setAdapter(mExpandableListAdapter);
        mExpandableListView.setOnGroupExpandListener(new ExpandableListView.OnGroupExpandListener() {
            @Override
            public void onGroupExpand(int groupPosition) {
//                String name = items[groupPosition];
                String name =mExpandableListTitle.get(groupPosition).toString();
                Log.e("group", name + ""+groupPosition);
                if (name.equalsIgnoreCase("LEAVE APPLICATION")) {
                    if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                        mDrawerLayout.closeDrawer(Gravity.LEFT);
                    }
                    getSupportActionBar().setTitle(mExpandableListTitle.get(groupPosition).toString());
                    removeFragment();
                    Fragment fragment = new LeaveApplication();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.container, fragment)
                            .commit();
                } else if (name.equalsIgnoreCase("DASHBOARD")) {
                    if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                        mDrawerLayout.closeDrawer(Gravity.LEFT);
                    }
                    getSupportActionBar().setTitle(mExpandableListTitle.get(groupPosition).toString());
                    removeFragment();
                    Fragment fragment = new WelcomeParent();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.container, fragment)
                            .commit();
                } else if (name.equalsIgnoreCase("CLASS TESTS")) {
                    if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                        mDrawerLayout.closeDrawer(Gravity.LEFT);
                    }
                    getSupportActionBar().setTitle("Test/Exam Result");
                    removeFragment();
                    Fragment fragment = new ClassTestsFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.container, fragment)
                            .commit();
                } else if (name.equalsIgnoreCase("BUS ROUTE")) {
                    if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                        mDrawerLayout.closeDrawer(Gravity.LEFT);
                    }
                    removeFragment();
                    getSupportActionBar().setTitle("Bus Route");
                    Fragment fragment = new BusRouteFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.container, fragment)
                            .commit();
                }else if (name.equalsIgnoreCase("ALL NOTICES")) {
                    if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                        mDrawerLayout.closeDrawer(Gravity.LEFT);
                    }
                    removeFragment();
                    getSupportActionBar().setTitle("All Notices");
                    Fragment fragment = new AllNoticeFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.container, fragment)
                            .commit();
                }else if (name.equalsIgnoreCase("ADD MARK")) {
                    if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                        mDrawerLayout.closeDrawer(Gravity.LEFT);
                    }
                    removeFragment();
                    getSupportActionBar().setTitle("Add Mark");
                    Fragment fragment = new AddMarkFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.container, fragment)
                            .commit();
                }else if (name.equalsIgnoreCase("ADD ATTENDANCE")) {
                    if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                        mDrawerLayout.closeDrawer(Gravity.LEFT);
                    }
                    removeFragment();
                    getSupportActionBar().setTitle("Online Attendance");
                    Fragment fragment = new AddAttendanceFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.container, fragment)
                            .commit();
                }else if (name.equalsIgnoreCase("TEACHER DIARY")) {
                    if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                        mDrawerLayout.closeDrawer(Gravity.LEFT);
                    }
                    removeFragment();
                    getSupportActionBar().setTitle("Teacher Diary");
                    Fragment fragment = new TeacherDiaryFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.container, fragment)
                            .commit();
                }else if (name.equalsIgnoreCase("ATTENDANCE")) {
                    if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                        mDrawerLayout.closeDrawer(Gravity.LEFT);
                    }
                    removeFragment();
                    getSupportActionBar().setTitle("My Attendance");
                    Fragment fragment = new AttendanceFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.container, fragment)
                            .commit();
                }else if (name.equalsIgnoreCase("TIME TABLE")) {
                    if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                        mDrawerLayout.closeDrawer(Gravity.LEFT);
                    }
                    removeFragment();
                    getSupportActionBar().setTitle("TimeTable");
                    if(user.getRolename().equalsIgnoreCase("Teacher")){
                        Fragment fragment = new TimeTableFragment();
                        getSupportFragmentManager().beginTransaction()
                                .replace(R.id.container, fragment)
                                .commit();
                    }else{
                        Fragment fragment = new StudentTimeTableFragment();
                        getSupportFragmentManager().beginTransaction()
                                .replace(R.id.container, fragment)
                                .commit();
                    }

                }

            }
        });

        mExpandableListView.setOnGroupCollapseListener(new ExpandableListView.OnGroupCollapseListener() {
            @Override
            public void onGroupCollapse(int groupPosition) {
                // getSupportActionBar().setTitle("");

            }
        });

        mExpandableListView.setOnGroupClickListener(new ExpandableListView.OnGroupClickListener() {
            @Override
            public boolean onGroupClick(ExpandableListView expandableListView, View view, int i, long l) {
                return false;
            }
        });

        mExpandableListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {
            @Override
            public boolean onChildClick(ExpandableListView parent, View v,
                                        int groupPosition, int childPosition, long id) {
                String selectedItem = ((List) (mExpandableListData.get(mExpandableListTitle.get(groupPosition))))
                        .get(childPosition).toString();
                getSupportActionBar().setTitle(selectedItem);

                if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                    mDrawerLayout.closeDrawer(Gravity.LEFT);
                }
//                mExpandableListAdapter.setBackGround(child, group);
                changeFragment(selectedItem);
//                childPosition = child;
//                groupPosition = group;
                mDrawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
                return false;
            }
        });
    }

    private void setupDrawer() {
        //Drawable drawable = ResourcesCompat.getDrawable(getResources(), R.drawable.menubar, this.getTheme());
        getSupportActionBar().setHomeAsUpIndicator(R.drawable.menubar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        mDrawerToggle = new ActionBarDrawerToggle(this, mDrawerLayout,toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close) {

            /** Called when a drawer has settled in a completely open state. */
            public void onDrawerOpened(View drawerView) {
                super.onDrawerOpened(drawerView);
                //    getSupportActionBar().setTitle(R.string.film_genres);
                invalidateOptionsMenu(); // creates call to onPrepareOptionsMenu()
            }

            /** Called when a drawer has settled in a completely closed state. */
            public void onDrawerClosed(View view) {
                super.onDrawerClosed(view);
                // getSupportActionBar().setTitle(mActivityTitle);
                invalidateOptionsMenu(); // creates call to onPrepareOptionsMenu()
            }
        };

        mDrawerToggle.setDrawerIndicatorEnabled(false);

        mDrawerToggle.setToolbarNavigationClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mDrawerLayout.isDrawerVisible(GravityCompat.START)) {
                    mDrawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    mDrawerLayout.openDrawer(GravityCompat.START);
                }
            }
        });

        mDrawerLayout.setDrawerListener(mDrawerToggle);
    }


    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        // Sync the toggle state after onRestoreInstanceState has occurred.
        mDrawerToggle.syncState();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        mDrawerToggle.onConfigurationChanged(newConfig);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();
        // Activate the navigation drawer toggle
        if (mDrawerToggle.onOptionsItemSelected(item)) {
            return true;
        }

        if (item.getItemId() == R.id.logout) {

            showDialog("Do you want to logout?", false);

        } else if (item.getItemId() == R.id.inbox) {

            getSupportActionBar().setTitle("My Inbox");
            removeFragment();
            Fragment fragment = new InboxFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();

        }
        else if (item.getItemId() == R.id.profile) {

            if(user.getRolename().equalsIgnoreCase("Teacher")) {
                getSupportActionBar().setTitle("Profile");
                removeFragment();
                Fragment fragment = new ProfileFragment();
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.container, fragment)
                        .commit();
            }else{
                getSupportActionBar().setTitle("Profile");
                removeFragment();
                Fragment fragment = new StudentProfileFragment();
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.container, fragment)
                        .commit();
            }

        }else if (item.getItemId() == R.id.changePwd) {
            Intent mainIntent = new Intent(MainActivity.this, ForgotPassword.class);
            startActivity(mainIntent);
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
//        if(getSupportFragmentManager().getBackStackEntryCount()>1){
//            getSupportFragmentManager().popBackStack();
//        }else{
            showDialog("Do you want to exit?", true);
     //   }
    }

    public void changeFragment(String item) {
        String queKey = null;
        Fragment fragment = null;
        mDrawerLayout.closeDrawers();
        mDrawerToggle.setDrawerIndicatorEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        if (item.contains(getString(R.string.activity))) {
            removeFragment();
            fragment = new ActivityFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        } else if (item.contains(getString(R.string.circular))) {
            removeFragment();
            fragment = new CircularFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();

        } else if (item.contains(getString(R.string.thought))) {
            removeFragment();
            fragment = new ThoughtFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        } else if (item.contains(getString(R.string.assignment))) {
            removeFragment();
            fragment = new AssignmentFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        } else if (item.contains(getString(R.string.outbox))) {
            removeFragment();
            fragment = new OutBoxFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        } else if (item.contains(getString(R.string.inbox))) {
            removeFragment();
            fragment = new InboxFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        } else if (item.contains(getString(R.string.seeAllQue))) {
            removeFragment();
            queKey = "allQuestion";
            fragment = new AllQuestionFragment();
            Bundle bundle = new Bundle();
            bundle.putString("queKey", queKey);
            fragment.setArguments(bundle);
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        } else if (item.contains(getString(R.string.myQues))) {
            removeFragment();
            queKey = "myQuestion";
            fragment = new AllQuestionFragment();
            Bundle bundle = new Bundle();
            bundle.putString("queKey", queKey);
            fragment.setArguments(bundle);
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        } else if (item.contains(getString(R.string.askQue))) {
            removeFragment();
            fragment = new AskQuestionFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        } else if (item.contains(getString(R.string.syllabus))) {
            removeFragment();
            fragment = new SyllabusFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        }else if (item.contains(getString(R.string.sendmsg))) {
            removeFragment();
            fragment = new SendMsgFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        }else if (item.contains(getString(R.string.sendsms))) {
            removeFragment();
            fragment = new SendSMSFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        }
    }

    public void removeFragment() {
        for (int i = 1; i <= 11; i++) {
            Fragment fragment1 = getSupportFragmentManager().findFragmentByTag("" + i);
            if (fragment1 != null) {
                getSupportFragmentManager().beginTransaction().remove(fragment1).commit();
            }
        }
    }


    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

    }

    public class UserLogoutTask extends AsyncTask<Void, Void, SyncMessage> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            if (progressDialog != null)
                progressDialog.show();
        }

        @Override
        protected SyncMessage doInBackground(Void... params) {
            // TODO: attempt authentication against a network service.
            User user1 = new User();
            user1.setUsername(user.getUsername());
            user1.setDevicetoken(ScarePrefrences.getPref(MainActivity.this,"regId",""));
            user1.setRole(user.getRolename());
            Log.e("user object login",new Gson().toJson(user1));
            SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.LOGOUT_URL, new Gson().toJson(user1));
            // TODO: register the new account here.
            return syncMessage;
        }

        @Override
        protected void onPostExecute(final SyncMessage syncMessage) {

            if (progressDialog != null)
                progressDialog.dismiss();

            Log.e("response logout", syncMessage.getResult());
            if (syncMessage.isSuccess()) {
                try {
                    JSONObject obj = new JSONObject(syncMessage.getResult());
                    if (obj.optString("responseCode").equalsIgnoreCase("100")) {
                        Utils.showToast(MainActivity.this,"Invalid username or role");
                    } else{
                        Utils.showToast(MainActivity.this, "Logged out successfully");
                        ScarePrefrences.deleteKey(MainActivity.this,"user_obj");
                       // ScarePrefrences.deleteKey(MainActivity.this,"noti_type");
                        Intent mainIntent = new Intent(MainActivity.this, LoginActivity.class);
                        startActivity(mainIntent);
                        finish();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                Utils.showToast(MainActivity.this, syncMessage.getResult());
            }

        }

        @Override
        protected void onCancelled() {
            if (progressDialog != null)
                progressDialog.dismiss();
        }
    }
}
