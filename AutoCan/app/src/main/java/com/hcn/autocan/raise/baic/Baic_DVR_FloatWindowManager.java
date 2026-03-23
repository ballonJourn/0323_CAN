package com.hcn.autocan.raise.baic;

import android.content.Context;
import android.graphics.PixelFormat;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;

public class Baic_DVR_FloatWindowManager {

    /**
     * Created by www
     * Date: 2021/10/28
     * Description:
     */

    private Context mContext;
    private WindowManager.LayoutParams params_screen = null;
    private View mFloatView;
    private static Baic_DVR_FloatWindowManager mDvrFloatWindowManager = null;

    private boolean isFloatViewAttach = false;
    private int touchX = 0, touchY = 0;
    private int px = 0, py = 0;

    public static Baic_DVR_FloatWindowManager getInstance() {
        if (mDvrFloatWindowManager == null) {
            mDvrFloatWindowManager = new Baic_DVR_FloatWindowManager();
        }
        return mDvrFloatWindowManager;
    }

    WindowManager mWindowManager;

    private WindowManager getWindowManager() {
        if (mWindowManager == null) {
            mWindowManager = ((WindowManager) mContext.getSystemService("window"));
        }
        return mWindowManager;
    }

    public void init(Context context) {
        if (isFloatViewAttach) {
            return;
        }
        this.mContext = context;
        params_screen = new WindowManager.LayoutParams();
    }

    public void showDvrView() {
        if (isFloatViewAttach) {
            return;
        }
        removeDvrView();
        params_screen.type = WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;
        params_screen.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        params_screen.format = PixelFormat.RGBA_8888;
        params_screen.width = WindowManager.LayoutParams.WRAP_CONTENT;
        params_screen.height = WindowManager.LayoutParams.WRAP_CONTENT;
        params_screen.gravity = Gravity.START | Gravity.TOP;
        if (!isFloatViewAttach) {
            if (mFloatView == null) {
                mFloatView = new DvrFloatView(mContext);
            }
            getWindowManager().addView(mFloatView, params_screen);
            isFloatViewAttach = true;
        }
    }

    public void removeDvrView() {
        if (isFloatViewAttach) {
            if (mFloatView != null) {
                getWindowManager().removeView(mFloatView);
                mFloatView = null;
            }
            isFloatViewAttach = false;
        }
    }


    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources()
                .getString(str_id);
    }


    private class DvrFloatView extends LinearLayout implements View.OnClickListener {

        public DvrFloatView(Context context) {
            super(context);
            LayoutInflater inflater = LayoutInflater.from(context);
            View view = inflater.inflate(R.layout.layout_dvr_baic, this);
            view.findViewById(R.id.btn_exit).setOnClickListener(this);
            view.findViewById(R.id.btn_dvr_video).setOnClickListener(this);
            view.findViewById(R.id.btn_dvr_emergency).setOnClickListener(this);
            view.findViewById(R.id.btn_dvr_taking_pictures).setOnClickListener(this);
            view.findViewById(R.id.btn_dvr_mic_open).setOnClickListener(this);
            view.findViewById(R.id.btn_dvr_mic_close).setOnClickListener(this);

        }

        @Override
        public void onClick(View v) {
            byte[] cmd = new byte[4];
            cmd[0] = (byte) 0x83;
            cmd[1] = (byte) 0x02;
            switch (v.getId()) {
                case R.id.btn_exit:
                    removeDvrView();
                    CanApp.GetInstance().getCanService().getBaseDecorder().handleRightVideo(false);
//                    semdDvrCmd("83020000");
                    cmd[2] = (byte) 0x00;
                    cmd[3] = (byte) 0x00;
                    break;
                case R.id.btn_dvr_video:
//                    semdDvrCmd("83020201");
                    cmd[2] = (byte) 0x02;
                    cmd[3] = (byte) 0x01;
                    break;
                case R.id.btn_dvr_emergency:
//                    semdDvrCmd("83020202");
                    cmd[2] = (byte) 0x02;
                    cmd[3] = (byte) 0x02;
                    break;
                case R.id.btn_dvr_taking_pictures:
//                    semdDvrCmd("0x83020203");
                    cmd[2] = (byte) 0x02;
                    cmd[3] = (byte) 0x03;
                    break;
                case R.id.btn_dvr_mic_open:
//                    semdDvrCmd("83020204");
                    cmd[2] = (byte) 0x02;
                    cmd[3] = (byte) 0x04;
                    break;
                case R.id.btn_dvr_mic_close:
//                    semdDvrCmd("83020205");
                    cmd[2] = (byte) 0x02;
                    cmd[3] = (byte) 0x05;
                    break;

            }
            semdDvrCmd(cmd);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    touchX = (int) e.getRawX();
                    touchY = (int) e.getRawY();
                    px = params_screen.x;
                    py = params_screen.y;
                    break;
                case MotionEvent.ACTION_MOVE:
                    int dx = touchX - (int) e.getRawX();
                    int dy = touchY - (int) e.getRawY();
                    params_screen.x = px + dx;
                    params_screen.y = py + dy;
                    getWindowManager().updateViewLayout(this, params_screen);
                    break;
                case MotionEvent.ACTION_UP:
                default:
                    break;
            }
            return true;
        }
    }

    //    private void semdDvrCmd(String cmd) {
//        CanApp.GetInstance().getCanService().getBaseDecorder().sendStringCmd(cmd);
//    }
    private void semdDvrCmd(byte[] cmd) {
        CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(cmd, 4);
    }

}
