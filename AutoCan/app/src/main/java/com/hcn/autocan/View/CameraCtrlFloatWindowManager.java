package com.hcn.autocan.View;

import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;
import android.widget.Button;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.util.HCNConstants;

import java.lang.reflect.Field;

public class CameraCtrlFloatWindowManager {

    private static final String TAG = "CameraCtrlFloatWindowManager_";

    private static CameraCtrlFloatWindowManager windowManagerInstance = null;
    public Context context;
    private LayoutParams params_screen = null;
    public CameraFloatViewView CameraFloatView = null;

    private Button btn_camera_ctrl;
    private int touchX = 0, touchY = 0;
    private int px = 0, py = 0;
    private MotionEvent previousUpEvent;
    private MotionEvent currentDownEvent;
    private boolean attached = false;

    public void createFloatWin(Context context) {
        showScreenParaSetView();
    }

    public static CameraCtrlFloatWindowManager getInstance() {
        if (windowManagerInstance == null) {
            windowManagerInstance = new CameraCtrlFloatWindowManager();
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
        if (CameraFloatView == null) {
            CameraFloatView = new CameraFloatViewView(context);
        }
    }

    public void showScreenParaSetView() {
        Log.i(TAG, "show camera ctrl view");
        if (attached) {
            return;
        }
        params_screen.type = LayoutParams.TYPE_SYSTEM_ERROR;
        params_screen.flags = LayoutParams.FLAG_NOT_FOCUSABLE;
        params_screen.format = PixelFormat.RGBA_8888;
        params_screen.width = LayoutParams.WRAP_CONTENT;
        params_screen.height = LayoutParams.WRAP_CONTENT;
        params_screen.gravity = Gravity.RIGHT | Gravity.TOP;

        if (CameraFloatView == null) {
            CameraFloatView = new CameraFloatViewView(context);
        }
        getWindowManager().addView(CameraFloatView, params_screen);
        attached = true;
        myHandler.sendEmptyMessageDelayed(CHANGE_UI,5000);
    }


    public void removeAllFloatWindow() {
        Log.i(TAG, "remove camera ctrl view");
        if (CameraFloatView != null && attached) {
            getWindowManager().removeView(CameraFloatView);
            CameraFloatView = null;
        }
        attached=false;
    }

    public class CameraFloatViewView extends LinearLayout implements View.OnClickListener, View.OnTouchListener {
        public CameraFloatViewView(Context c) {
            super(c);
            LayoutInflater inflater = LayoutInflater.from(c);
            View view = inflater.inflate(R.layout.camera_ctrl_float, this);
            btn_camera_ctrl = (Button) view.findViewById(R.id.btn_camera_ctrl);
            btn_camera_ctrl.setOnClickListener(this);
            btn_camera_ctrl.setOnTouchListener(this);
        }

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            int id = v.getId();
            switch (id) {
                case R.id.btn_camera_ctrl:
                    btn_camera_ctrl.setBackground(CanApp.GetInstance().getApplicationContext().getDrawable(R.drawable.can_camera));
                    CanApp.GetInstance().getApplicationContext().sendBroadcast(new Intent(HCNConstants.ACTION_START_CAMERA));
                    myHandler.sendEmptyMessageDelayed(CHANGE_UI,5000);
                    break;
                default:
                    break;
            }
        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {

            switch (motionEvent.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    btn_camera_ctrl.setBackground(CanApp.GetInstance().getApplicationContext().getDrawable(R.drawable.can_camera));
                    touchX = (int) motionEvent.getRawX();
                    touchY = (int) motionEvent.getRawY() - getStatusBarHeight();
                    px = params_screen.x;
                    py = params_screen.y - getStatusBarHeight();
                    currentDownEvent = MotionEvent.obtain(motionEvent);
                    break;
                case MotionEvent.ACTION_MOVE:
                    int dx = touchX - (int) motionEvent.getRawX();
                    int dy = (int) motionEvent.getRawY() - touchY;
                    params_screen.x = px + dx;
                    params_screen.y = py + dy;
                    getWindowManager().updateViewLayout(this, params_screen);
                    break;
                case MotionEvent.ACTION_UP:
                    previousUpEvent = MotionEvent.obtain(motionEvent);
                    myHandler.sendEmptyMessageDelayed(CHANGE_UI,5000);
                    break;
                default:
                    break;
            }
            return false;
        }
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
    private final int CHANGE_UI=1;
    Handler myHandler=new Handler (){
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch(msg.what){
                case CHANGE_UI:
                    if(btn_camera_ctrl!=null){
                        btn_camera_ctrl.setBackground(CanApp.GetInstance().getApplicationContext().getDrawable(R.drawable.can_camera_hint));
                    }
                    myHandler.removeMessages(CHANGE_UI);
                    break;
            }
        }
    };
}
