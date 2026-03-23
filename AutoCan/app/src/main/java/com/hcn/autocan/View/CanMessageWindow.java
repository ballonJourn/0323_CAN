package com.hcn.autocan.View;

import android.os.Handler;
import android.os.Message;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.MyContants;

public class CanMessageWindow extends CanWindowBase {

    private static final String TAG =MyContants.TAG+ "CanDoorWindow->";

    public String strWarning = "";

    public CanMessageWindow(int resource) {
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
        TextView tvWarning = mLayout.findViewById(R.id.tv_warning);
        tvWarning.setText(strWarning);
        ImageView closeIV = mLayout.findViewById(R.id.closeIV);
        closeIV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Hide();
            }
        });
        if (mills == -1){
            mUIHamdle.removeMessages(0x01);
            handler.removeMessages(MessageHide);
            handler.removeMessages(MessageUpdata);
            handler.removeMessages(MessageShowWithoutTimeout);
            handler.removeMessages(MessageShow);
        }else {
            mUIHamdle.removeMessages(0x01);
            handler.removeMessages(MessageHide);
            handler.removeMessages(MessageUpdata);
            handler.removeMessages(MessageShowWithoutTimeout);
            handler.removeMessages(MessageShow);
            mUIHamdle.sendEmptyMessageDelayed(0x01,3000);
        }
    }

    public void setTextSize(float size){
        TextView tvWarning = mLayout.findViewById(R.id.tv_warning);
        tvWarning.setTextSize(size);
    }

    Handler mUIHamdle =new Handler(){
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg.what==0x01) {
                HideMsg();
            }
        }

    };

    int mills = 0;
    @Override
    protected void Show(int Millis) {
        mills = Millis;
        ShowWithoutTimeout();
        if (Millis == 0x00) {
            handler.sendEmptyMessageDelayed(MessageHide, 3000);
        } else if (Millis == -1) {
            handler.removeMessages(MessageHide);
        } else {
            handler.sendEmptyMessageDelayed(MessageHide, Millis);
        }
    }

    public void HideMsg() {
        synchronized (this) {
            isCanReUpdata = false;
            mUIHamdle.removeMessages(0x01);
            handler.removeMessages(MessageUpdata);
            handler.removeMessages(MessageShowWithoutTimeout);
            handler.removeMessages(MessageShow);
            handler.removeMessages(MessageHide);
            handler.sendEmptyMessageDelayed(MessageHide,1500);
        }
    }
}
