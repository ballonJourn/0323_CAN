package com.hcn.autocan;

import android.Configures.HConfig;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextPaint;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.hcn.auto.theme.utils.ThemeUtils;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.View.CanFloatWindow;
import com.hcn.autocan.service.CanService;
import com.hcn.util.CrashHandler;
import com.hcn.util.HCNConstants;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.autocan.tc.AutoCanBusType;

import java.io.File;

public class CanApp extends Application {
    public final static String TAG = "CanApp";

    private static CanApp gInst = null;

    public static boolean air_show = true;
    public static boolean log_flag = false;

    private SharedPreferencesUtil gSharedPreference = null;

    private CanFloatWindow gFloatWindow = null;

    private CanActivity mActivity = null;
    private CanService mCanService = null;

    public void setCanService(CanService service) {
        mCanService = service;
    }

    public CanService getCanService() {
        return mCanService;
    }

    private CanAirWindow mCanAirWindow = null;

    public static int mCanModel = AutoCanBusType.eCBT_NONE;
    private int CarCompany = 0;
    private ContentObserver mContentObserver = null;
    public Drawable mDrawableBack = null;

    public static final int stat_oncreat = 1;
    public static final int stat_onstart = 2;
    public static final int stat_onResume = 3;
    public static final int stat_onPause = 4;
    public static final int stat_onStop = 5;
    public static final int stat_onDestroy = 6;
    public static int mCurActivityStat = stat_onDestroy;

    public static CanApp GetInstance() {
        return (gInst);
    }

    // sos tip window
    AudioManager mAudioManager = null;
    WindowManager mWindowManager = null;
    private RelativeLayout mSosView = null;
    private TextView tvSOS = null;
    private TextView tvSOSInfo = null;
    private TextView tvSOSTest = null;
    private WindowManager.LayoutParams mSoslayoutParams = null;
    private boolean isAddSOSView = false;
    private boolean isSOSTest = false;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "CanApp onCreate");
        gInst = this;
        ThemeUtils.init(this);
        CrashHandler.getInstance().init(this);
        gSharedPreference = new SharedPreferencesUtil(getApplicationContext());
        gFloatWindow = new CanFloatWindow();
        String value = Settings.System.getString(getContentResolver(), HConfig.can_type_settings);
        if (value == null) {
            CarCompany = 0x00;
        } else {
            String[] array = value.split(":");
            CarCompany = Integer.valueOf(array[0]);
        }
        mCanModel = Settings.System.getInt(getContentResolver(), HConfig.car_model_settings, 0x00);
        mContentObserver = new ContentObserver(new Handler()) {
            @Override
            public void onChange(boolean selfChange, Uri uri) {
                super.onChange(selfChange, uri);
                Log.d(TAG, "selfChange=" + selfChange + "uri=" + uri);
                String value = Settings.System.getString(getContentResolver(), HConfig.can_type_settings);
                if (value == null) {
                    CarCompany = 0x00;
                } else {
                    String[] array = value.split(":");
                    CarCompany = Integer.valueOf(array[0]);
                }
                mCanModel = Settings.System.getInt(getContentResolver(), HConfig.car_model_settings, 0x00);
            }
        };
        getContentResolver().registerContentObserver(Settings.System.getUriFor(HConfig.can_type_settings), true, mContentObserver);
        getContentResolver().registerContentObserver(Settings.System.getUriFor(HConfig.car_model_settings), true, mContentObserver);
        Intent intent = new Intent(this, CanService.class);
        Util.startServiceDependOnSDK(intent);
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        Log.d(TAG, "onTerminate");
        getContentResolver().unregisterContentObserver(mContentObserver);
    }

    public SharedPreferencesUtil GetSharedPreference() {
        return gSharedPreference;
    }

    public void setAirWindow(CanAirWindow airWindow) {
        mCanAirWindow = airWindow;
    }

    public CanAirWindow getAirWindow() {
        return mCanAirWindow;
    }

    public void setActivity(Activity activity) {
        mActivity = (CanActivity) activity;
    }

    public Activity getActivity() {
        return mActivity;
    }

    public CanFloatWindow GetCanFloatWindow() {
        return gFloatWindow;
    }

    public static int getCanBusType() {
        return mCanModel;
    }

    public static void setCanModel(int mCanModel) {
        CanApp.mCanModel = mCanModel;
    }

    public void setCarCompany(int carCompany) {
        CarCompany = carCompany;
    }

    public int getCarCompany() {
        return CarCompany;
    }

    private int haveCAN() {
        return mCanModel;
    }

    Handler logHandler = null;

    public void setHanlder(Handler logHandler) {
        this.logHandler = logHandler;
    }

    public Handler getLogHandler() {

        return this.logHandler;
    }

    public void initSosTipLayout() {
        if (null == mWindowManager) {
            mWindowManager = (WindowManager) getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
            mAudioManager=(AudioManager)getSystemService(Context.AUDIO_SERVICE);
        }

        if (null == mSoslayoutParams) {
            mSoslayoutParams = new WindowManager.LayoutParams(WindowManager.LayoutParams.TYPE_PHONE);
            mSoslayoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM
                    | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    |WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        }

        if (null == mSosView) {
            mSosView = new RelativeLayout(this);
            mSosView.setBackgroundResource(R.drawable.sos_bg);
            tvSOS = new TextView(this);
            tvSOS.setGravity(Gravity.CENTER);
            tvSOS.setTextSize(100);
            tvSOS.setText("SOS");
            tvSOS.setTextColor(Color.RED);
            TextPaint paint = tvSOS.getPaint();
            paint.setFakeBoldText(true);
            RelativeLayout.LayoutParams textSOSParam =
                    new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT,
                            RelativeLayout.LayoutParams.WRAP_CONTENT);
            textSOSParam.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            textSOSParam.bottomMargin = 90;
            mSosView.addView(tvSOS, textSOSParam);

            RelativeLayout.LayoutParams textInfoParam =
                    new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT,
                            RelativeLayout.LayoutParams.WRAP_CONTENT);
            textInfoParam.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            textInfoParam.bottomMargin = 20;
            tvSOSInfo = new TextView(this);
            tvSOSInfo.setGravity(Gravity.CENTER);
            tvSOSInfo.setTextSize(40);
            tvSOSInfo.setText("Звонок в экстренную службу...");
            mSosView.addView(tvSOSInfo, textInfoParam);
            //--------------------------------------------------------
            RelativeLayout.LayoutParams textSOSTestParam = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
            textSOSTestParam.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            textSOSTestParam.bottomMargin = 90;

            tvSOSTest = new TextView(this);
            paint = tvSOSTest.getPaint();
            paint.setFakeBoldText(true);
            tvSOSTest.setGravity(Gravity.CENTER);
            tvSOSTest.setTextSize(100);
            tvSOSTest.setText("SOS TEST");
            mSosView.addView(tvSOSTest, textSOSTestParam);
        }
    }

    public void showSosTelMute(int param) {
        Log.v(TAG, "showSosTelMute");
        if (!"AUDIOSISTEMI".equalsIgnoreCase(Util.getProp("persist.sys.customer",""))){
            return;
        }
        if (mWindowManager == null) {
            initSosTipLayout();
        }
        if (null != mWindowManager) {
            mAudioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0);
            mAudioManager.adjustStreamVolume(AudioManager.STREAM_RING, AudioManager.ADJUST_MUTE, 0);
            mAudioManager.adjustStreamVolume(AudioManager.STREAM_SYSTEM, AudioManager.ADJUST_MUTE, 0);
            mAudioManager.adjustStreamVolume(AudioManager.STREAM_VOICE_CALL, AudioManager.ADJUST_MUTE, 0);
            if (param == 0x02) {
                tvSOS.setVisibility(View.INVISIBLE);
                tvSOSInfo.setVisibility(View.INVISIBLE);
                tvSOSTest.setVisibility(View.VISIBLE);
            } else {
                tvSOS.setVisibility(View.VISIBLE);
                tvSOSInfo.setVisibility(View.VISIBLE);
                tvSOSTest.setVisibility(View.INVISIBLE);
            }
            try {
                if (!isAddSOSView) {
                    mWindowManager.addView(mSosView, mSoslayoutParams);
                    isAddSOSView = true;
                } else {
                    mWindowManager.updateViewLayout(mSosView, mSoslayoutParams);
                }
            } catch (IllegalStateException e) {
                // TODO: handle exception
            }
        }
    }

    public void hideSosTelMute() {
        Log.v(TAG, "hideSosTelMute");
        if (!"AUDIOSISTEMI".equalsIgnoreCase(Util.getProp("persist.sys.customer",""))){
            return;
        }
        if (null != mWindowManager) {
            mAudioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE,0);
            mAudioManager.adjustStreamVolume(AudioManager.STREAM_RING, AudioManager.ADJUST_UNMUTE, 0);
            mAudioManager.adjustStreamVolume(AudioManager.STREAM_SYSTEM, AudioManager.ADJUST_UNMUTE, 0);
            mAudioManager.adjustStreamVolume(AudioManager.STREAM_VOICE_CALL, AudioManager.ADJUST_UNMUTE, 0);
            try {
                if (isAddSOSView) {
                    if (null != mSosView) {
                        mWindowManager.removeView(mSosView);
                    }
                    isAddSOSView = false;
                }
            } catch (IllegalStateException e) {
                // TODO: handle exception
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        //是旋转屏才执行重启服务，根据motor 节点判断是否是旋转屏
        File f = new File("dev/motor");
        Boolean rotate_screen=f.exists();
        Log.i(TAG,"rotate_screen "+rotate_screen);
        if(!rotate_screen){
            return;
        }

        int orientation = newConfig.orientation;
        if (orientation == Configuration.ORIENTATION_PORTRAIT) {
            //竖屏操作
            Log.i(TAG,"ORIENTATION_PORTRAIT");
            Util.resetCan(this);
        } else if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            //横屏操作
            Log.i(TAG,"ORIENTATION_LANDSCAPE");
            Util.resetCan(this);
        }
    }
}
