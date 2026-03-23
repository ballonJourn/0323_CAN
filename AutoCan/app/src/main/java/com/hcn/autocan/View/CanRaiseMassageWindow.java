package com.hcn.autocan.View;

import android.graphics.Color;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.MyContants;

import org.w3c.dom.Text;

public class CanRaiseMassageWindow extends CanWindowBase {

    private static final String TAG =MyContants.TAG+ "CanRaiseMassageWindow->";

    private RaiseMassageCallBack mCallBack = null;
    private CheckBox cbCatPow,cbWave, cbStretch, cbLumbar, cbShoulders;
    private Button btnOff, btnLow, btnMiddle, btnHigh;
    private ImageView ivClose;
    public int type = 0;
    private TextView tvTitle;

    public CanRaiseMassageWindow(int resource, RaiseMassageCallBack callBack) {
        super();
        SetLayout(resource, Gravity.CENTER);

        mCallBack = callBack;
        cbCatPow = (CheckBox) mLayout.findViewById(R.id.cbk_cat_paw);
        cbWave = (CheckBox) mLayout.findViewById(R.id.cbk_wave);
        cbStretch = (CheckBox) mLayout.findViewById(R.id.cbk_stretch);
        cbLumbar = (CheckBox) mLayout.findViewById(R.id.cbk_lumbar);
        cbShoulders = (CheckBox) mLayout.findViewById(R.id.cbk_shoulders);

        btnOff = (Button) mLayout.findViewById(R.id.btn_off);
        btnLow = (Button) mLayout.findViewById(R.id.btn_low);
        btnMiddle = (Button) mLayout.findViewById(R.id.btn_middle);
        btnHigh = (Button) mLayout.findViewById(R.id.btn_high);

        ivClose=(ImageView)mLayout.findViewById(R.id.iv_close);
        ivClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HideMsg();
            }
        });

        cbCatPow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallBack.checkboxStatus(type,0);
            }
        });

        cbWave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallBack.checkboxStatus(type,1);
            }
        });

        cbStretch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallBack.checkboxStatus(type,2);
            }
        });

        cbLumbar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallBack.checkboxStatus(type,3);
            }
        });

        cbShoulders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallBack.checkboxStatus(type,4);
            }
        });

        btnOff.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallBack.btnStatus(type,0);
            }
        });

        btnLow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallBack.btnStatus(type,1);
            }
        });

        btnMiddle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallBack.btnStatus(type,2);
            }
        });

        btnHigh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallBack.btnStatus(type,3);
            }
        });
    }

    @Override
    protected void Update() {
        //// TODO Auto-generated method stub

        tvTitle = (TextView) mLayout.findViewById(R.id.tv_side_chair);
        if( type == 0 ){
            tvTitle.setText(R.string.str_driver_massage);
        }else {
            tvTitle.setText(R.string.str_passenger_massage);
        }
    }

    public void HideMsg() {
        synchronized (this) {
            isCanReUpdata = false;
            handler.removeMessages(MessageUpdata);
            handler.removeMessages(MessageShowWithoutTimeout);
            handler.removeMessages(MessageShow);
            handler.sendEmptyMessageDelayed(MessageHide,500);
        }
    }

    public void setBtnStatus(int value){
        btnOff.setTextColor(Color.BLACK);
        btnLow.setTextColor(Color.BLACK);
        btnMiddle.setTextColor(Color.BLACK);
        btnHigh.setTextColor(Color.BLACK);

        if(value == 0){
            btnOff.setTextColor(Color.BLUE);
        }else if(value == 1){
            btnLow.setTextColor(Color.BLUE);
        }else if(value == 2){
            btnMiddle.setTextColor(Color.BLUE);
        }else if(value == 3){
            btnHigh.setTextColor(Color.BLUE);
        }
    }

    public void setCheckBoxStatus(int value){
        cbCatPow.setChecked(false);
        cbWave.setChecked(false);
        cbStretch.setChecked(false);
        cbLumbar.setChecked(false);
        cbShoulders.setChecked(false);

        if(value == 0){
            cbCatPow.setChecked(true);
        }else if(value == 1){
            cbWave.setChecked(true);
        }else if(value == 2){
            cbStretch.setChecked(true);
        }else if(value == 3){
            cbLumbar.setChecked(true);
        }else if(value == 4){
            cbShoulders.setChecked(true);
        }
    }

    public interface RaiseMassageCallBack {
        void checkboxStatus(int type,int value);
        void btnStatus(int type,int value);
    }
}
