package com.app.sanskaarcare.shared_preferences;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Created by Aditya on 04-sep-16.
 */
public class ScarePrefrences {

    public static final String PREFRENCE_NAME = "SCARE_PREFERENCE";

    public static void setPref(Context c, String pref, String val) {
        SharedPreferences.Editor e = c.getSharedPreferences(PREFRENCE_NAME, Context.MODE_PRIVATE).edit();
        e.putString(pref, val);
        e.commit();
    }

    public static String getPref(Context c, String pref, String val) {
        return c.getSharedPreferences(PREFRENCE_NAME, Context.MODE_PRIVATE).getString(pref, val);
    }

    public static void setPref(Context c, String pref, Integer val) {
        SharedPreferences.Editor e = c.getSharedPreferences(PREFRENCE_NAME, Context.MODE_PRIVATE).edit();
        e.putInt(pref, val);
        e.commit();
    }

    public static Integer getPref(Context c, String pref, Integer val) {
        return c.getSharedPreferences(PREFRENCE_NAME, Context.MODE_PRIVATE).getInt(pref, val);
    }

    public static void setPref(Context c, String pref, Boolean val) {
        SharedPreferences.Editor e = c.getSharedPreferences(PREFRENCE_NAME, Context.MODE_PRIVATE).edit();
        e.putBoolean(pref, val);
        e.commit();
    }

    public static boolean getPref(Context c, String pref, Boolean val) {
        return c.getSharedPreferences(PREFRENCE_NAME, Context.MODE_PRIVATE).getBoolean(pref, val);
    }

    public static void deletePrefs(Context c) {
        c.getSharedPreferences(PREFRENCE_NAME, Context.MODE_PRIVATE).edit().clear().commit();
    }
    public static void deleteKey(Context activity,String key){
        SharedPreferences prefs = activity.getSharedPreferences(PREFRENCE_NAME,
                Context.MODE_PRIVATE);
        prefs.edit().remove(key).commit();
    }


}
