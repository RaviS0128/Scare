package com.app.sanskaarcare.utils;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Typeface;
import android.media.ExifInterface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.support.design.widget.TextInputLayout;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.AppCompatCheckBox;
import android.support.v7.widget.AppCompatCheckedTextView;
import android.support.v7.widget.AppCompatRadioButton;
import android.support.v7.widget.AppCompatSpinner;
import android.support.v7.widget.AppCompatTextView;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SwitchCompat;
import android.text.Editable;
import android.text.Html;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.activity.LoginActivity;

public class Utils {
    public static String dateFormat = "";
    public static String timeZone = "";
    public static final int OPEN_REQUEST_CODE = 100;
    public static final int REQUEST_CODE_PICK_FILE = 101;
    public static String TimeZoneJson = "[\n" +
            "\t\t{ACTUAL:\"(GMT -12:00) Eniwetok, Kwajalein\",SHOW:\"(GMT -12:00) Eniwetok, Kwajalein\"},\n" +
            "\t\t{ACTUAL:\"(GMT -11:00) Midway Island, Samoa\",SHOW:\"(GMT -11:00) Midway Island, Samoa\"},\n" +
            "\t\t{ACTUAL:\"(GMT -10:00) Hawaii\",SHOW:\"(GMT -10:00) Hawaii\"},\n" +
            "\t\t{ACTUAL:\"(GMT -9:00) Alaska\",SHOW:\"(GMT -9:00) Alaska\"},\n" +
            "\t\t{ACTUAL:\"(GMT -8:00) Pacific Time (US & Canada)\",SHOW:\"(GMT -8:00) Pacific Time (US &amp; Canada)\"},\n" +
            "\t\t{ACTUAL:\"(GMT -7:00) Mountain Time (US & Canada)\",SHOW:\"(GMT -7:00) Mountain Time (US &amp; Canada)\"},\n" +
            "\t\t{ACTUAL:\"(GMT -6:00) Central Time (US & Canada), Mexico City\",SHOW:\"(GMT -6:00) Central Time (US &amp; Canada), Mexico City\"},\n" +
            "\t\t{ACTUAL:\"(GMT -5:00) Eastern Time (US & Canada), Bogota, Lima\",SHOW:\"(GMT -5:00) Eastern Time (US &amp; Canada), Bogota, Lima\"},\n" +
            "\t\t{ACTUAL:\"(GMT -4:00) Atlantic Time (Canada), Caracas, La Paz\",SHOW:\"(GMT -4:00) Atlantic Time (Canada), Caracas, La Paz\"},\n" +
            "\t\t{ACTUAL:\"(GMT -3:30) Newfoundland\",SHOW:\"(GMT -3:30) Newfoundland\"},\n" +
            "\t\t{ACTUAL:\"(GMT -3:00) Brazil, Buenos Aires, Georgetown\",SHOW:\"(GMT -3:00) Brazil, Buenos Aires, Georgetown\"},\n" +
            "\t\t{ACTUAL:\"(GMT -2:00) Mid-Atlantic\",SHOW:\"(GMT -2:00) Mid-Atlantic\"},\n" +
            "\t\t{ACTUAL:\"(GMT -1:00 hour) Azores, Cape Verde Islands\",SHOW:\"(GMT -1:00 hour) Azores, Cape Verde Islands\"},\n" +
            "\t\t{ACTUAL:\"(GMT) Western Europe Time, London, Lisbon, Casablanca\",SHOW:\"(GMT) Western Europe Time, London, Lisbon, Casablanca\"},\n" +
            "\t\t{ACTUAL:\"(GMT +1:00 hour) Brussels, Copenhagen, Madrid, Paris\",SHOW:\"(GMT +1:00 hour) Brussels, Copenhagen, Madrid, Paris\"},\n" +
            "\t\t{ACTUAL:\"(GMT +2:00) Kaliningrad, South Africa\",SHOW:\"(GMT +2:00) Kaliningrad, South Africa\"},\n" +
            "\t\t{ACTUAL:\"(GMT +3:00) Baghdad, Riyadh, Moscow, St. Petersburg\",SHOW:\"(GMT +3:00) Baghdad, Riyadh, Moscow, St. Petersburg\"},\n" +
            "\t\t{ACTUAL:\"(GMT +3:30) Tehran\",SHOW:\"(GMT +3:30) Tehran\"},\n" +
            "\t\t{ACTUAL:\"(GMT +4:00) Abu Dhabi, Muscat, Baku, Tbilisi\",SHOW:\"(GMT +4:00) Abu Dhabi, Muscat, Baku, Tbilisi\"},\n" +
            "\t\t{ACTUAL:\"(GMT +4:30) Kabul\",SHOW:\"(GMT +4:30) Kabul\"},\n" +
            "\t\t{ACTUAL:\"(GMT +5:00) Ekaterinburg, Islamabad, Karachi, Tashkent\",SHOW:\"(GMT +5:00) Ekaterinburg, Islamabad, Karachi, Tashkent\"},\n" +
            "\t\t{ACTUAL:\"(GMT +5:30) Bombay, Calcutta, Madras, New Delhi\",SHOW:\"(GMT +5:30) Bombay, Calcutta, Madras, New Delhi\"},\n" +
            "\t\t{ACTUAL:\"(GMT +5:45) Kathmandu\",SHOW:\"(GMT +5:45) Kathmandu\"},\n" +
            "\t\t{ACTUAL:\"(GMT +6:00) Almaty, Dhaka, Colombo\",SHOW:\"(GMT +6:00) Almaty, Dhaka, Colombo\"},\n" +
            "\t\t{ACTUAL:\"(GMT +7:00) Bangkok, Hanoi, Jakarta\",SHOW:\"(GMT +7:00) Bangkok, Hanoi, Jakarta\"},\n" +
            "\t\t{ACTUAL:\"(GMT +8:00) Beijing, Perth, Singapore, Hong Kong\",SHOW:\"(GMT +8:00) Beijing, Perth, Singapore, Hong Kong\"},\n" +
            "\t\t{ACTUAL:\"(GMT +9:00) Tokyo, Seoul, Osaka, Sapporo, Yakutsk\",SHOW:\"(GMT +9:00) Tokyo, Seoul, Osaka, Sapporo, Yakutsk\"},\n" +
            "\t\t{ACTUAL:\"(GMT +9:30) Adelaide, Darwin\",SHOW:\"(GMT +9:30) Adelaide, Darwin\"},\n" +
            "\t\t{ACTUAL:\"(GMT +10:00) Eastern Australia, Guam, Vladivostok\",SHOW:\"(GMT +10:00) Eastern Australia, Guam, Vladivostok\"},\n" +
            "\t\t{ACTUAL:\"(GMT +11:00) Magadan, Solomon Islands, New Caledonia\",SHOW:\"(GMT +11:00) Magadan, Solomon Islands, New Caledonia\"},\n" +
            "\t\t{ACTUAL:\"(GMT +12:00) Auckland, Wellington, Fiji, Kamchatka\",SHOW:\"(GMT +12:00) Auckland, Wellington, Fiji, Kamchatka\"}\n" +
            "    ]";
    private static String TAG = Utils.class.getSimpleName();

    public static boolean isNetworkAvailable(Context context) {

        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();

        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    public static void hideSoftKeyboard(Activity activity) {
        if (activity.getCurrentFocus() == null) {
            return;
        }

        InputMethodManager inputMethodManager = (InputMethodManager) activity
                .getSystemService(Activity.INPUT_METHOD_SERVICE);
        inputMethodManager.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);

    }

    public static void hideSoftKeyboard(View focusedView, Context mContext) {
        if (focusedView != null) {
            InputMethodManager inputMethodManager = (InputMethodManager) mContext.getSystemService(Context.INPUT_METHOD_SERVICE);
            inputMethodManager.hideSoftInputFromWindow(focusedView.getWindowToken(), 0);
        }
    }


    public static void editTextValidationListener(final EditText selectedText, final TextInputLayout textInputLayout) {

        selectedText.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int arg1, int arg2, int arg3) {

            }

            @Override
            public void beforeTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) {
            }

            @Override
            public void afterTextChanged(Editable arg0) {
                if (!selectedText.getText().toString().trim().equals("")) {
                    selectedText.setError(null);
                    textInputLayout.setError(null);
                }
            }
        });
    }

    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        if (reqWidth == 0 && reqHeight == 0) {
            return 1;
        }
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;
        if (height > reqHeight || width > reqWidth) {
            final int heightRatio = Math.round((float) height / (float) reqHeight);
            final int widthRatio = Math.round((float) width / (float) reqWidth);
            inSampleSize = heightRatio < widthRatio ? heightRatio : widthRatio;
        }
        return inSampleSize;
    }

    /**
     * Description - register listeners that can be notified of global changes
     * in the view tree.
     */
    @SuppressWarnings("deprecation")
    @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
    public static void removeOnGlobalLayoutListener(View viewWithGlobalLayoutListener,
                                                    ViewTreeObserver.OnGlobalLayoutListener onGlobalLayoutListener) {
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN) {
                viewWithGlobalLayoutListener.getViewTreeObserver().removeGlobalOnLayoutListener(onGlobalLayoutListener);
            } else {
                viewWithGlobalLayoutListener.getViewTreeObserver().removeOnGlobalLayoutListener(onGlobalLayoutListener);
            }
        } catch (Exception e) {
            //Log.e("IssueList", "Exception in removeOnGlobalLayoutListener");
        }
    }


    public static int getToolbarHeight(Context context) {
        final TypedArray styledAttributes = context.getTheme().obtainStyledAttributes(
                new int[]{R.attr.actionBarSize});
        int toolbarHeight = (int) styledAttributes.getDimension(0, 0);
        styledAttributes.recycle();

        return toolbarHeight;
    }

    public static Spanned getHtml(String inputData) {
        Spanned data = Html.fromHtml("");
        if (inputData != null)
            data = Html.fromHtml(inputData);
        return data;
    }

    public static Bitmap getBitmapFromFile(String filePath) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(filePath, options);

        // options.inSampleSize = 4;
        options.inSampleSize = calculateInSampleSize(options, 400, 400);

        options.inJustDecodeBounds = false;
        Bitmap bitmap = BitmapFactory.decodeFile(filePath, options);

        ExifInterface ei = null;
        try {
            ei = new ExifInterface(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
        int orientation = ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);

        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                bitmap = rotateImage(bitmap);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                // bitmap = rotateImage(bitmap, 180);
                bitmap = rotateImage(bitmap);
                break;
        }

        return bitmap;
    }

    private static Bitmap rotateImage(Bitmap pBitmap) {
        Matrix matrix = new Matrix();
        matrix.postRotate(90);
        return Bitmap.createBitmap(pBitmap, 0, 0, pBitmap.getWidth(), pBitmap.getHeight(), matrix, true);
    }

    public static String convertMilliToDateForAdapter(long milli) {
        String formatted = "";
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.clear();
            calendar.setTimeInMillis(milli);
            SimpleDateFormat format1 = new SimpleDateFormat("dd-MMM-yyyy | HH:mm");
            TimeZone timeZone = TimeZone.getDefault();

            format1.setTimeZone(TimeZone.getDefault());
            formatted = format1.format(calendar.getTime());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return formatted;
    }

    public static String checkNull(String item) {
        if (item == null || item.equalsIgnoreCase("null") || item.equalsIgnoreCase("")) {
            return "--";
        }
        return Html.fromHtml(item).toString();
    }

    public static String checkNullDash(String item) {
        if (item == null || item.equalsIgnoreCase("null")) {
            return "-";
        }
        return item;
    }

    public static Integer checkNullInteger(Integer item) {
        if (item == null) {
            return 0;
        }
        return item;
    }

    public static String formatCapitalStirng(String item) {
        return item.replaceAll("(\\p{Ll})(\\p{Lu})", "$1 $2");
    }

    public static String getDataColumn(Context context, Uri uri, String selection, String[] selectionArgs) {

        Cursor cursor = null;
        final String column = "_data";
        final String[] projection = {column};

        try {
            cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs, null);
            if (cursor != null && cursor.moveToFirst()) {
                final int column_index = cursor.getColumnIndexOrThrow(column);
                return cursor.getString(column_index);
            }
        } finally {
            if (cursor != null)
                cursor.close();
        }
        return null;
    }

    public static void copy(File src, File dst) throws IOException {
        InputStream in = new FileInputStream(src);
        OutputStream out = new FileOutputStream(dst);

        // Transfer bytes from in to out
        byte[] buf = new byte[1024];
        int len;
        while ((len = in.read(buf)) > 0) {
            out.write(buf, 0, len);
        }
        in.close();
        out.close();
    }


    public static String capitalizeFirstLetterInString(String stringToChange) {
        if (stringToChange != null && !stringToChange.trim().isEmpty()) {
            String words[] = stringToChange.trim().split(" ");
            StringBuilder changedString = new StringBuilder();
            for (String wordTemp : words) {
                wordTemp = wordTemp.trim();
                if (wordTemp.length() > 1) {
                    changedString.append(" ").append(wordTemp.substring(0, 1).toUpperCase()).append(wordTemp.substring(1).toLowerCase());
                } else if (wordTemp.length() > 0) {
                    changedString.append(" ").append((wordTemp.substring(0, 1).toUpperCase()));
                }
            }
            return changedString.toString().trim();
        }

        return "";
    }

    public static void enableAllView(ViewGroup view, boolean state) {
        for (int i = 0; i < view.getChildCount(); i++) {
            View childAt = view.getChildAt(i);
            if (childAt instanceof ViewGroup) {
                enableAllView((ViewGroup) childAt, state);
            } else {
                if (childAt instanceof EditText) {
                    EditText child = (EditText) childAt;
                    child.setEnabled(state);
                    child.setClickable(state);
                } else if (childAt instanceof AppCompatCheckedTextView) {
                    AppCompatCheckedTextView child = (AppCompatCheckedTextView) childAt;
                    child.setEnabled(state);
                    child.setClickable(state);
                } else if (childAt instanceof ImageView) {
                    ImageView child = (ImageView) childAt;
                    child.setVisibility(state ? View.VISIBLE : View.GONE);

                } else if (childAt instanceof AppCompatCheckBox) {
                    AppCompatCheckBox child = (AppCompatCheckBox) childAt;
                    child.setEnabled(state);
                    child.setClickable(state);
                } else if (childAt instanceof AppCompatRadioButton) {
                    AppCompatRadioButton child = (AppCompatRadioButton) childAt;
                    child.setEnabled(state);
                    child.setClickable(state);
                } else if (childAt instanceof AppCompatTextView) {
                    AppCompatTextView child = (AppCompatTextView) childAt;
                    child.setEnabled(state);
                    child.setClickable(state);
                } else if (childAt instanceof SwitchCompat) {
                    SwitchCompat child = (SwitchCompat) childAt;
                    child.setClickable(state);
                } else if (childAt instanceof AppCompatSpinner) {
                    AppCompatSpinner child = (AppCompatSpinner) childAt;
                    child.setEnabled(state);
                    child.setClickable(state);
                } else {
//                    if (childAt instanceof RadioButton) {
//                        RadioButton child = (RadioButton) childAt;
//                        child.setEnabled(state);
//                    } else {
                    if (childAt instanceof RecyclerView) {
                        RecyclerView child = (RecyclerView) childAt;
                        child.setEnabled(state);
                        child.setClickable(state);
                    }
//                    }
                }
            }
        }
    }

    public static String encodeFileToBase64Binary(String filePath) {
        String encodedfile = null;
        try {
            File file = new File(filePath);
            FileInputStream fileInputStreamReader = new FileInputStream(file);
            byte[] bytes = new byte[(int) file.length()];
            fileInputStreamReader.read(bytes);
            encodedfile = Base64.encodeToString(bytes, Base64.DEFAULT).toString();
            Log.e("encodeFToBase64Binary", encodedfile);
        } catch (FileNotFoundException e) {
            // TODO Auto-generated catch <span id="IL_AD6" class="IL_AD">block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return encodedfile;
    }

    public static String loadBase64FromURL(String url) {
        try {
            URL url1 = new URL(url);
            Bitmap image = BitmapFactory.decodeStream(url1.openConnection().getInputStream());
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            image.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream .toByteArray();
            String encoded = Base64.encodeToString(byteArray, Base64.DEFAULT);
            return encoded;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void setTextWatcherOnView(ViewGroup view) {
        EditText child;
        TextInputLayout textInput;
        for (int i = 0; i < view.getChildCount(); i++) {
            if ((view.getChildAt(i) instanceof EditText) && !(view.getChildAt(i) instanceof LinearLayout) && !(view.getChildAt(i) instanceof RecyclerView) && (view.getChildAt(i).getVisibility() == View.VISIBLE)) {
                child = (EditText) view.getChildAt(i);
                textInput = (TextInputLayout) view;
                final TextInputLayout finalTextInput = textInput;
                child.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        finalTextInput.setError(null);
                    }
                });
            } else if (view.getChildAt(i) instanceof ViewGroup)
                setTextWatcherOnView((ViewGroup) view.getChildAt(i));
        }
    }

    private static void removeErrorMessage(EditText editText, final AppCompatTextView textInputLayout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                textInputLayout.setText("");
                textInputLayout.setError(null);
            }
        });
    }

    public static String toProperCase(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }


    public static double checkToNullDouble(String item) {
        double value;
        try {
            value = Double.parseDouble(item);
        } catch (Exception e) {
            return 0.0;
        }
        return value;
    }

    public static Typeface setTypeFace(Context context) {
        return Typeface.createFromAsset(context.getAssets(), "fontawesome-webfont.ttf");
    }

    public static void compressImage(InputStream is, Bitmap bm, FileOutputStream fos) {
        try {
            double currentImageSize = is.available();
            //System.out.println("targent size:  " + targetImageFileSize + "  current image size: " + currentImageSize);
            double targetImageFileSize = 409600;
            if (currentImageSize > targetImageFileSize && currentImageSize <= 3145728) {
                bm.compress(Bitmap.CompressFormat.JPEG, 40, fos);
            } else if (currentImageSize > 3145728 && currentImageSize <= 5242880) {
                bm.compress(Bitmap.CompressFormat.JPEG, 30, fos);
            } else if (currentImageSize > 5242880 && currentImageSize <= 10485760) {
                bm.compress(Bitmap.CompressFormat.JPEG, 20, fos);
            } else if (currentImageSize < targetImageFileSize) {
                bm.compress(Bitmap.CompressFormat.JPEG, 60, fos);
            }
            fos.close();
            bm.recycle();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String checkSpinnerValue(String item) {
        if ("-Please Select-".equalsIgnoreCase(item) || item == null || "null".equalsIgnoreCase(item)) {
            item = "";
        }
        return item;
    }

//    public static int getIndex(MaterialSpinner mSpinner, String myString) {
//        int index = 0;
//        try {
//            for (int i = 0; i < mSpinner.getCount(); i++) {
//                if (mSpinner.getItemAtPosition(i).equals(myString)) {
//                    index = i;
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return index;
//    }

//    public static String getUniqueID(Context context) {
//        String myAndroidDeviceId = "";
//        TelephonyManager mTelephony = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
//        if (mTelephony.getDeviceId() != null) {
//            myAndroidDeviceId = mTelephony.getDeviceId();
//        } else {
//            myAndroidDeviceId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
//        }
//        //Log.e("Imei Number >>>>", myAndroidDeviceId);
//        return myAndroidDeviceId;
//    }

    public static String getFileNameFromDownloadPath(String url) {
        int lastIndex = Html.fromHtml(url).toString().lastIndexOf("/");
        return url.substring(lastIndex + 1);
    }

    public static String readFileAsString(String filePath) throws IOException {
        StringBuilder fileData = new StringBuilder();
        BufferedReader reader = new BufferedReader(
                new FileReader(filePath));
        char[] buf = new char[1024];
        int numRead = 0;
        while ((numRead = reader.read(buf)) != -1) {
            String readData = String.valueOf(buf, 0, numRead);
            fileData.append(readData);
        }
        reader.close();
        return fileData.toString();
    }

    public static String encodeTobase64(Bitmap image) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        image.compress(Bitmap.CompressFormat.PNG, 90, baos);
        byte[] b = baos.toByteArray();
        return Base64.encodeToString(b, Base64.DEFAULT);
    }

    public static Date getStringToDate(String startDateString) {
        DateFormat df = new SimpleDateFormat("dd-MMM-yy");
        Date startDate = null;
        try {
            startDate = df.parse(startDateString);
            String newDateString = df.format(startDate);
            //System.out.println(newDateString);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return startDate;
    }

    public static boolean mobileNumericValidation(EditText numericText) {
//		Pattern mobNO = Pattern.compile("[^0123456][0-9]{9}");
//		Matcher matcher = mobNO.matcher(numericText.getText().toString());
        if (numericText.getText().toString().trim().length() == 10) {
            return true;
        } else if (!"".equalsIgnoreCase(numericText.getText().toString().trim())) {
            numericText.setFocusableInTouchMode(true);
            numericText.requestFocus();
            return false;
        }
        return true;
    }

    public static long getStartOfDay(Date date) {
        Calendar calendar = Calendar.getInstance(Locale.getDefault());
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    public static void logout(Context context) {
        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
        ((Activity) context).finish();
    }

    public static String sendPost(String url) throws Exception {
       // String url = "https://selfsolve.apple.com/wcResults.do";
        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestProperty("Content-Tye","application/x-www-form-urlencoded; charset=UTF-8");
        //add reuqest header
        con.setRequestMethod("POST");
        //con.setRequestProperty("User-Agent", USER_AGENT);
       // con.setRequestProperty("Accept-Language", "en-US,en;q=0.5");
        String urlParameters = "sn=C02G8416DRJM&cn=&locale=&caller=&num=12345";
        // Send post request
        con.setDoOutput(true);
//        DataOutputStream wr = new DataOutputStream(con.getOutputStream());
//        wr.writeBytes(urlParameters);
//        wr.flush();
//        wr.close();
        con.connect();
        int responseCode = con.getResponseCode();
        System.out.println("\nSending 'POST' request to URL : " + url);
        System.out.println("Post parameters : " + urlParameters);
        System.out.println("Response Code : " + responseCode);

        BufferedReader in = new BufferedReader(
                new InputStreamReader(con.getInputStream()));
        String inputLine;
        StringBuffer response = new StringBuffer();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        //print result
        System.out.println(response.toString());

        return response.toString();

    }


    public static void hideKeyBoard(Context context) {
        View view = ((Activity) context).getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }


    public static void showNetworkToast(Context context) {
        Toast.makeText(context, "Please connect to internet", Toast.LENGTH_LONG).show();
    }

    public static void showToast(Context context, String msg) {
        Toast.makeText(context, msg + "", Toast.LENGTH_LONG).show();
    }

    public static int getDeviceWidth(Context context) {
        try {
            DisplayMetrics metrics = context.getResources().getDisplayMetrics();
            return metrics.widthPixels;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 480;
    }

    public static void openFile(Context context, File url) throws IOException {
        // Create URI
        File file = url;
//        Uri uri = FileProvider.getUriForFile(context,
//                BuildConfig.APPLICATION_ID + ".provider",
//                url);

        Uri uri = Uri.fromFile(file);

        Intent intent = new Intent(Intent.ACTION_VIEW);
        // Check what kind of file you are trying to open, by comparing the url with extensions.
        // When the if condition is matched, plugin sets the correct intent (mime) type,
        // so Android knew what application to use to open the file
        if (url.toString().contains(".doc") || url.toString().contains(".docx")) {
            // Word document
            intent.setDataAndType(uri, "application/msword");
        } else if (url.toString().contains(".pdf")) {
            // PDF file
            intent.setDataAndType(uri, "application/pdf");
        } else if (url.toString().contains(".ppt") || url.toString().contains(".pptx")) {
            // Powerpoint file
            intent.setDataAndType(uri, "application/vnd.ms-powerpoint");
        } else if (url.toString().contains(".xls") || url.toString().contains(".xlsx") || url.toString().contains(".csv")) {
            // Excel file
            intent.setDataAndType(uri, "application/vnd.ms-excel");
        } else if (url.toString().contains(".zip") || url.toString().contains(".rar")) {
            // WAV audio file
            intent.setDataAndType(uri, "application/x-wav");
        } else if (url.toString().contains(".rtf")) {
            // RTF file
            intent.setDataAndType(uri, "application/rtf");
        } else if (url.toString().contains(".wav") || url.toString().contains(".mp3")) {
            // WAV audio file
            intent.setDataAndType(uri, "audio/x-wav");
        } else if (url.toString().contains(".gif")) {
            // GIF file
            intent.setDataAndType(uri, "image/gif");
        } else if (url.toString().contains(".jpg") || url.toString().contains(".jpeg") || url.toString().contains(".png")) {
            // JPG file
            intent.setDataAndType(uri, "image/jpeg");
        } else if (url.toString().contains(".txt") || url.toString().contains(".log")) {
            // Text file
            intent.setDataAndType(uri, "text/plain");
        } else if (url.toString().contains(".3gp") || url.toString().contains(".mpg") || url.toString().contains(".mpeg") || url.toString().contains(".mpe") || url.toString().contains(".mp4") || url.toString().contains(".avi")) {
            // Video files
            intent.setDataAndType(uri, "video/*");
        } else if (url.toString().contains(".html") || url.toString().contains(".htm")) {
            // Video files
            intent.setDataAndType(uri, "text/html");
        } else if (url.toString().contains(".gz")) {
            // Video files
            intent.setDataAndType(uri, "application/x-compressed");
        } else if (url.toString().contains(".vsd") || url.toString().contains(".vsdx")) {
            // Video files
            intent.setDataAndType(uri, "application/x-visio");
        } else if (url.toString().contains(".tar")) {
            // Video files
            intent.setDataAndType(uri, "application/x-tar");
        } else if (url.toString().contains(".pps")) {
            // Video files
            intent.setDataAndType(uri, "application/mspowerpoint");
        } else if (url.toString().contains(".ico")) {
            // Video files
            intent.setDataAndType(uri, "image/x-icon");
        } else if (url.toString().contains(".svg")) {
            // Video filesimage/svg+xml
            intent.setDataAndType(uri, "image/svg+xml");
        } else if (url.toString().contains(".odt")) {
            // Video filesimage/svg+xml
            intent.setDataAndType(uri, "application/vnd.oasis.opendocument.text");
        } else if (url.toString().contains(".odp")) {
            // Video filesimage/svg+xml
            intent.setDataAndType(uri, "application/vnd.oasis.opendocument.presentation");
        } else if (url.toString().contains(".ods")) {
            // Video filesimage/svg+xml
            intent.setDataAndType(uri, "application/vnd.oasis.opendocument.spreadsheet");
        } else if (url.toString().contains(".bmp")) {
            // Video filesimage/svg+xml
            intent.setDataAndType(uri, "image/bmp");
        } else if (url.toString().contains(".psd")) {
            // Video filesimage/svg+xml
            intent.setDataAndType(uri, "application/octet-stream");
        }  /*else {
            //if you want you can also define the intent type for any other file

            //additionally use else clause below, to manage other unknown extensions
            //in this case, Android will show all applications installed on the device
            //so you can choose which application to use
            intent.setDataAndType(uri, "/*");
    }*/

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

    }

    public static void selectFile(Context mContext) {
        if (Build.VERSION.SDK_INT >= 19) {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_DEFAULT);
            intent.setType("*/*");
            ((Activity) mContext).startActivityForResult(intent, OPEN_REQUEST_CODE);
        } else {
//            Intent fileExploreIntent = new Intent(
//                    FileBrowserActivity.INTENT_ACTION_SELECT_FILE, null, mContext,
//                    FileBrowserActivity.class);
//            fileExploreIntent.setType("*/*");
//            ((Activity) mContext).startActivityForResult(fileExploreIntent, REQUEST_CODE_PICK_FILE);
        }
    }

    public static void noDataView(boolean visible, View parent, RecyclerView recyclerView) {
//        ViewGroup view = (ViewGroup) parent.findViewById(R.id.noDataLayout);
//        if (visible) {
//            view.setVisibility(View.VISIBLE);
//            recyclerView.setVisibility(View.GONE);
//        } else {
//            view.setVisibility(View.GONE);
//            recyclerView.setVisibility(View.VISIBLE);
//        }
    }

    public static void removeErrorMsg(final EditText edt, final TextInputLayout txt) {
        edt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.length() > 0) {
                    txt.setError(null);
                }
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.length() > 0) {
                    txt.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    public static void setRecyclerViewLayoutManager(Context context, int type, RecyclerView mRecyclerView) {
        int scrollPosition = 0;
        // If a layout manager has already been set, get current scroll position.
        if (mRecyclerView.getLayoutManager() != null) {
            scrollPosition = ((LinearLayoutManager) mRecyclerView.getLayoutManager())
                    .findFirstCompletelyVisibleItemPosition();
        }
        RecyclerView.LayoutManager layoutManagerType = null;
        switch (type) {
            case 0:
                layoutManagerType = new GridLayoutManager(context, 2);
                break;
            case 1:
                layoutManagerType = new LinearLayoutManager(context);
                break;
            default:
                layoutManagerType = new LinearLayoutManager(context);
        }

        mRecyclerView.setLayoutManager(layoutManagerType);
        mRecyclerView.scrollToPosition(scrollPosition);
    }

    public static void changeLangauge(String langName, Context ctx) {
        Locale locale;
        if (langName.equals("es")) {
            locale = new Locale("es");
            Locale.setDefault(locale);
        } else if (langName.equals("fr")) {
            locale = new Locale("fr");
            Locale.setDefault(locale);
        } else {
            locale = new Locale("en");
            Locale.setDefault(locale);
        }
        Resources resources = ctx.getResources();
        Configuration configuration = resources.getConfiguration();
        DisplayMetrics displayMetrics = resources.getDisplayMetrics();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLocale(locale);
        } else {
            configuration.locale = locale;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ctx.getApplicationContext().createConfigurationContext(configuration);
        } else {
            resources.updateConfiguration(configuration, displayMetrics);
        }
    }

    public static boolean checkDatesEqual(Date date1, Date date2) {
        Calendar calendar1 = Calendar.getInstance();
        Calendar calendar2 = Calendar.getInstance();

        calendar1.setTime(date1);
        calendar1.set(Calendar.HOUR_OF_DAY, 0);
        calendar1.set(Calendar.MINUTE, 0);
        calendar1.set(Calendar.SECOND, 0);
        calendar1.set(Calendar.MILLISECOND, 0);

        calendar2.setTime(date2);
        calendar2.set(Calendar.HOUR_OF_DAY, 0);
        calendar2.set(Calendar.MINUTE, 0);
        calendar2.set(Calendar.SECOND, 0);
        calendar2.set(Calendar.MILLISECOND, 0);

        calendar1.after(calendar2);
        calendar1.before(calendar2);
        int value = calendar1.compareTo(calendar2);
        return value == 0 ? true : false;
    }

    public static Bitmap base64ToBitmap(String imageStr) {
        byte[] decodedString = Base64.decode(imageStr, Base64.DEFAULT);
        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        return decodedByte;
    }

    public static String toTitleCase(String str) {

        if (str == null) {
            return null;
        }

        boolean space = true;
        StringBuilder builder = new StringBuilder(str);
        final int len = builder.length();

        for (int i = 0; i < len; ++i) {
            char c = builder.charAt(i);
            if (space) {
                if (!Character.isWhitespace(c)) {
                    // Convert to title case and switch out of whitespace mode.
                    builder.setCharAt(i, Character.toTitleCase(c));
                    space = false;
                }
            } else if (Character.isWhitespace(c)) {
                space = true;
            } else {
                builder.setCharAt(i, Character.toLowerCase(c));
            }
        }

        return builder.toString();
    }



    public static boolean isDateInCurrentWeek(Date date) {
        Calendar currentCalendar = Calendar.getInstance();
        int week = currentCalendar.get(Calendar.WEEK_OF_MONTH);
        int year = currentCalendar.get(Calendar.YEAR);
        Calendar targetCalendar = Calendar.getInstance();
        targetCalendar.setTime(date);
        int targetWeek = targetCalendar.get(Calendar.WEEK_OF_MONTH);
        int targetYear = targetCalendar.get(Calendar.YEAR);
        return week == targetWeek && year == targetYear;
    }

    public static String getColoredString(String subString, String orgStr, TextView msgTv) {
        SpannableStringBuilder builder = new SpannableStringBuilder();
        SpannableString redSpannable = new SpannableString(subString);
        redSpannable.setSpan(new ForegroundColorSpan(Color.RED), 0, subString.length(), 0);
        builder.append(redSpannable);
        String newStr = orgStr.replace(subString, builder.toString());
        builder.clear();
        builder.append(newStr);
        msgTv.setText(builder, TextView.BufferType.SPANNABLE);
        return builder.toString();
    }

    public static int geWeekByDate(Date date) {
        Calendar targetCalendar = Calendar.getInstance();
        targetCalendar.setTime(date);
        int targetWeek = targetCalendar.get(Calendar.WEEK_OF_MONTH);
        return targetWeek;
    }

    public String capitalizeFirstLetter(String original) {
        if (original == null || original.length() == 0) {
            return original;
        }
        return original.substring(0, 1).toUpperCase() + original.substring(1);
    }

    public interface DialogActionListener {
        void onDialogAcceptListener(Object object);

        void onDialogCancelListener(Object object);
    }

    public static String get12HourTime(String _24HourTime) {
        try {
            SimpleDateFormat _24HourSDF = new SimpleDateFormat("HH:mm");
            SimpleDateFormat _12HourSDF = new SimpleDateFormat("hh:mm a");
            Date _24HourDt = _24HourSDF.parse(_24HourTime);
            return _12HourSDF.format(_24HourDt);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String formatToYesterdayOrToday(long dateinMillis) throws ParseException {
        String date = "";
        Calendar calendar1 = Calendar.getInstance();
        calendar1.clear();
        calendar1.setTimeInMillis(dateinMillis);
        SimpleDateFormat format1 = new SimpleDateFormat("EEE hh:mma MMM d, yyyy");
        format1.setTimeZone(TimeZone.getDefault());
        date = format1.format(calendar1.getTime());

        SimpleDateFormat sdf = new SimpleDateFormat("EEE hh:mma MMM d, yyyy");
        sdf.setTimeZone(TimeZone.getDefault());
        Date dateTime = sdf.parse(date);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(dateTime);
        Calendar today = Calendar.getInstance();
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DATE, -1);
        DateFormat timeFormatter = new SimpleDateFormat("hh:mma");
        timeFormatter.setTimeZone(TimeZone.getDefault());
        if (calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) && calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)) {
            return "Today";// + timeFormatter.format(dateTime);
        } else if (calendar.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) && calendar.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)) {
            return "Yesterday";// + timeFormatter.format(dateTime);
        } else {
            SimpleDateFormat format2 = new SimpleDateFormat("dd-MMM-yyyy");
            format2.setTimeZone(TimeZone.getDefault());
            String formatted = format2.format(calendar.getTime());
            return formatted;
        }
    }

    public static String convertLongToStringDate(Long date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getDefault());
        return sdf.format(date);
    }

    public static String longToStringDateNoTime(Long date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getDefault());
        return sdf.format(date);
    }

    public static String longToStringDate(long dateToLong) {
        Date date = new Date(dateToLong);
        SimpleDateFormat df = new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.getDefault());
        df.setTimeZone(TimeZone.getDefault());
        return df.format(date);
    }

    @SuppressLint("SimpleDateFormat")
    public static String longToString(long dateToLong) {
        Date date = new Date(dateToLong);
        SimpleDateFormat df2 = new SimpleDateFormat("dd-MMM-yyyy hh:mm a", Locale.getDefault());
        df2.setTimeZone(TimeZone.getDefault());
        return df2.format(date);
    }

    @SuppressLint("SimpleDateFormat")
    public static String longToDate(long dateToLong) {
        Date date = new Date(dateToLong);
        SimpleDateFormat df2 = new SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault());
        df2.setTimeZone(TimeZone.getDefault());
        return df2.format(date);
    }

    public static String longToDateOnlyDayMonth(long dateToLong) {
        Date date = new Date(dateToLong);
        SimpleDateFormat df2 = new SimpleDateFormat("dd MMM", Locale.getDefault());
        df2.setTimeZone(TimeZone.getDefault());
        return df2.format(date);
    }

    public static long getDateInMiliseconds(String date) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yyyy");
        Date d = null;
        long milliseconds = 0;

        try {
            d = formatter.parse(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        if (d != null) {
            milliseconds = d.getTime();
        }

        return milliseconds;

    }

    public static String getDateInString(String dateStr) {

        SimpleDateFormat curFormater = new SimpleDateFormat("dd-MM-yyyy");
        Date dateObj = null;
        try {
            dateObj = curFormater.parse(dateStr);
        } catch (ParseException e) {
            e.printStackTrace();
            return "";
        }
        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
        return df.format(dateObj);
    }

    public static String getFormattedDate(String dateStr) {

        SimpleDateFormat curFormater = new SimpleDateFormat("dd-MMM-yyyy");
        Date dateObj = null;
        try {
            dateObj = curFormater.parse(dateStr);
        } catch (ParseException e) {
            e.printStackTrace();
            return "";
        }
        SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy");
        return df.format(dateObj);
    }

    public static void showDailog(Context context,String msg) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.MyAlertDialogStyle);
        builder.setTitle("Detail View");
        builder.setMessage(Html.fromHtml(msg+""));
        builder.setPositiveButton("OK", null);
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

}
