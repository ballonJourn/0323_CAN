package com.hcn.autocan.View;

import android.Configures.HConfig;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.HCNConstants;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.Utility;

public class CanTurnSingalWindow extends CanWindowBase {

    private static final String TAG =MyContants.TAG+ "CanDoorWindow->";

    //// Data0
    public int mLeftSignal = 0;
    public int mRightSignal = 0;

    public CanTurnSingalWindow(int resource) {
        super();
        SetLayout(resource, Gravity.CENTER);
    }

    @Override
    protected void Update() {
        //// TODO Auto-generated method stub
        showSignal();
    }

    private void showSignal(){
        mUIHamdle.removeMessages(0x01);
        ImageView ivLeftTurn = mLayout.findViewById(R.id.iv_turnLeft);
        ImageView ivRightTurn = mLayout.findViewById(R.id.iv_turnRight);

        if(mLeftSignal == 0){
            ivLeftTurn.setImageResource(R.drawable.turn_left_n);
        }else {
            if( nFlashFlag ) {
                ivLeftTurn.setImageResource(R.drawable.turn_left_f);
            }else {
                ivLeftTurn.setImageResource(R.drawable.turn_left_n);
            }
        }

        if(mRightSignal == 0){
            ivRightTurn.setImageResource(R.drawable.turn_right_n);
        }else {
            if( nFlashFlag ){
                ivRightTurn.setImageResource(R.drawable.turn_right_f);
            }else {
                ivRightTurn.setImageResource(R.drawable.turn_right_n);
            }
        }

        if( mLeftSignal == 1 || mRightSignal == 1){
            nFlashFlag = !nFlashFlag;
        }
        mUIHamdle.sendEmptyMessageDelayed(0x01,300);
    }

    private boolean nFlashFlag = true;
    Handler mUIHamdle =new Handler(){
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg.what==0x01) {
                showSignal();
            }
        }

    };

    public void HideMsg() {
        synchronized (this) {
            isCanReUpdata = false;
            mUIHamdle.removeMessages(0x01);
            handler.removeMessages(MessageUpdata);
            handler.removeMessages(MessageShowWithoutTimeout);
            handler.removeMessages(MessageShow);
            handler.sendEmptyMessageDelayed(MessageHide,1500);
        }
    }
}
