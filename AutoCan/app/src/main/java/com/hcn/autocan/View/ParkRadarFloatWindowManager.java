package com.hcn.autocan.View;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.HCNConstants;

import java.lang.reflect.Field;

public class ParkRadarFloatWindowManager {

    private static final String TAG = "ParkRadarFloatWindowManager->";

    private static ParkRadarFloatWindowManager windowManagerInstance = null;
    public Context context;
    private LayoutParams params_screen = null;
    private boolean isParkRadarWindowAttached = false;
    View mFloatScreenLayout;
    public ParkRadarFloatView screenparafloat = null;


    public void createFloatScreen(Context context) {
       // showParkRadar();
    }

    public static ParkRadarFloatWindowManager getInstance() {
        if (windowManagerInstance == null) {
            windowManagerInstance = new ParkRadarFloatWindowManager();
        }
        return windowManagerInstance;
    }

    WindowManager mWindowManager;

    private WindowManager getWindowManager() {
        if (mWindowManager == null) {
            mWindowManager = ((WindowManager) context.getSystemService("window"));
        }
        return mWindowManager;
    }

    public void init(Context context) {
        this.context = context;
        params_screen = new LayoutParams();
        if (screenparafloat == null) {
            screenparafloat = new ParkRadarFloatView(context);
        }
    }

    private void showParkRadar() {
        if (isParkRadarWindowAttached) {
            return;
        }
        hideParkRadarFloat();
        params_screen.type = LayoutParams.TYPE_SYSTEM_ERROR;
        params_screen.flags = LayoutParams.FLAG_NOT_FOCUSABLE;
        params_screen.format = PixelFormat.RGBA_8888;
        params_screen.width = LayoutParams.WRAP_CONTENT;
        params_screen.height = LayoutParams.WRAP_CONTENT;
        params_screen.gravity = Gravity.CENTER;
        if (!isParkRadarWindowAttached) {
            if (screenparafloat == null) {
                screenparafloat = new ParkRadarFloatView(context);
            }
            getWindowManager().addView(screenparafloat, params_screen);
            isParkRadarWindowAttached = true;
        }
    }

    private void hideParkRadarFloat() {
        if (isParkRadarWindowAttached) {
            if (screenparafloat != null) {
                getWindowManager().removeView(screenparafloat);
                screenparafloat = null;
            }
            isParkRadarWindowAttached = false;
        }
    }
	View mLayout;
    public class ParkRadarFloatView extends LinearLayout implements   View.OnClickListener {
        public ParkRadarFloatView(Context c) {
            super(c);
			clearData();
            LayoutInflater inflater = LayoutInflater.from(c);
            mLayout = inflater.inflate(R.layout.radar_layout_mqb_360, this);
            mRadarview = (RadarView) mLayout.findViewById(R.id.radarview1);
        }
        @Override
        public boolean onTouchEvent(MotionEvent e){
            return true;
        }
        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            int id = v.getId();
            switch (id) {

                default:
                    break;
            }
        }
    }

    /**
     * 0 默认
     * 1 关闭
     *
     * @return
     */
    public int getParkRadarFlag() {
        int park_radar_flag = Settings.System.getInt(CanApp.GetInstance()
                .getContentResolver(), CanDataBaseDecorder.PARK_RADAR, CanDataBaseDecorder.default_park_radar_value);
        return park_radar_flag;
    }

    RadarView mRadarview;
    public int mFrontLeft = 8;
    public int mFrontRight = 8;
    public int mFrontMidLeft = 8;
    public int mFrontMidRight = 8;
    public int mFrontLeftWide = 8;
    public int mFrontRightWide = 8;
    public int mFrontLeftMidWide = 8;
    public int mFrontRightMidWide = 8;

    public int mRearLeft = 8;
    public int mRearRight = 8;
    public int mRearMidLeft = 8;
    public int mRearMidRight = 8;
    public int mRearLeftWide = 8;
    public int mRearRightWide = 8;
    public int mRearLeftMidWide = 8;
    public int mRearRightMidWide = 8;

    int mChangLayout = 2;
    boolean mChangFirst = true;
    /**
     * 是否手动关闭雷达界面
     */
    public boolean isManualClosed = false;

    public void clearData() {
        if (RadarView.getIsRardar_16()) {
            mFrontLeft = 0;
            mFrontRight = 0;
            mFrontMidLeft = 0;
            mFrontMidRight = 0;
            mFrontLeftWide = 0;
            mFrontRightWide = 0;
            mFrontLeftMidWide = 0;
            mFrontRightMidWide = 0;

            mRearLeft = 0;
            mRearRight = 0;
            mRearMidLeft = 0;
            mRearMidRight = 0;
            mRearLeftWide = 0;
            mRearRightWide = 0;
            mRearLeftMidWide = 0;
            mRearRightMidWide = 0;
        } else {
            mFrontLeft = 8;
            mFrontRight = 8;
            mFrontMidLeft = 8;
            mFrontMidRight = 8;
            mFrontLeftWide = 8;
            mFrontRightWide = 8;

            mRearLeft = 8;
            mRearRight = 8;
            mRearMidLeft = 8;
            mRearMidRight = 8;
            mRearLeftWide = 8;
            mRearRightWide = 8;
        }
    }



    private void update() {
        //// TODO Auto-generated method stub
        if (getParkRadarFlag() == 1) {
            hideParkRadarFloat();
            return;
        }
        Log.i(TAG, "RadarView Update");

        if (mRadarview != null) {
            if (mChangFirst) {
                mRadarview.setTYPE(mChangLayout);
                mChangFirst = false;
            }
            if (RadarView.getIsRardar_16()) {
                byte[] data = {(byte) mFrontLeftMidWide, (byte) mFrontLeftWide,
                        (byte) mFrontLeft, (byte) mFrontRight,
                        (byte) mFrontRightWide, (byte) mFrontRightMidWide,
                        (byte) mFrontMidLeft, (byte) mFrontMidRight,
                        (byte) mRearRightWide, (byte) mRearRightMidWide,
                        (byte) mRearRight, (byte) mRearLeft,
                        (byte) mRearLeftWide, (byte) mRearLeftMidWide,
                        (byte) mRearMidLeft, (byte) mRearMidRight,
                };
                mRadarview.setRadarData_16(data);
            } else {
                byte[] data = {(byte) mFrontLeftWide, (byte) mFrontLeft, (byte) mFrontMidLeft, (byte) mFrontMidRight, (byte) mFrontRight, (byte) mFrontRightWide,
                        (byte) mRearLeftWide, (byte) mRearLeft, (byte) mRearMidLeft, (byte) mRearMidRight, (byte) mRearRight, (byte) mRearRightWide};
                mRadarview.setRadarData(data);
            }


        }
        ;
    }

    private int statusBarHeight;

    private int getStatusBarHeight() {
        if (statusBarHeight == 0) {
            try {
                Class<?> c = Class.forName("com.android.internal.R$dimen");
                Object o = c.newInstance();
                Field field = c.getField("status_bar_height");
                int x = (Integer) field.get(o);
                statusBarHeight = context.getResources().getDimensionPixelSize(x);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return statusBarHeight;
    }

    public void refreshUpdata(){
        myHandler.sendEmptyMessage(REFRESH_DATA);
    }
    public void hide(){
        myHandler.sendEmptyMessage(HIDE_PARK_RADAR);
    }
    public void show(){
        myHandler.sendEmptyMessage(SHOW_PARK_RADAR);
    }
    private static final int REFRESH_DATA=1;
    private static final int HIDE_PARK_RADAR=2;
    private static final int SHOW_PARK_RADAR=3;
    Handler myHandler = new Handler(){
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what){
                case REFRESH_DATA:
                    update();
                    myHandler.removeMessages(REFRESH_DATA);
                    break;
                case HIDE_PARK_RADAR:
                    hideParkRadarFloat();
                    myHandler.removeMessages(HIDE_PARK_RADAR);
                    break;
                case SHOW_PARK_RADAR:
                    showParkRadar();
                  //  update();
                    myHandler.removeMessages(SHOW_PARK_RADAR);
                    break;
            }
        }
    };
}
