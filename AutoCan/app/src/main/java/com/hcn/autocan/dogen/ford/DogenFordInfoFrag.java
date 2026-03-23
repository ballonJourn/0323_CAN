package com.hcn.autocan.dogen.ford;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R; 
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class DogenFordInfoFrag extends BaseFragment implements OnClickListener{

    DogenFordCanData mCanbusData = null;
    
    Button btnOnce, btn3Times, btnKilo, btnMile, btnWarn, btnInfo, btnEnlight = null;
    TextView tvRotation = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.dogen_ford_yihu_info;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (DogenFordCanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        btnOnce = findViewById(R.id.btn_once);
        btnOnce.setOnClickListener(this);
        btn3Times = findViewById(R.id.btn_3times);
        btn3Times.setOnClickListener(this);
        btnKilo = findViewById(R.id.btn_kilo);
        btnKilo.setOnClickListener(this);
        btnMile = findViewById(R.id.btn_mile);
        btnMile.setOnClickListener(this);
        btnWarn = findViewById(R.id.btn_warn);
        btnWarn.setOnClickListener(this);
        btnInfo = findViewById(R.id.btn_info);
        btnInfo.setOnClickListener(this);
        btnEnlight = findViewById(R.id.btn_enlight);
        btnEnlight.setOnClickListener(this);
        
        tvRotation = findViewById(R.id.tv_rotation);
        
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if(type == CanBaseData.CanCarInfo){
            updateUI();
        }
    }

    private void updateUI(){
        
        tvRotation.setText(""+mCanbusData.mRotation);
        
        if(mCanbusData.mDirectionLighht == 0){
            btnOnce.setBackgroundResource(R.drawable.kmrsmall_p);
            btn3Times.setBackgroundResource(R.drawable.kmrsmall_n);
        }
        else{
            btnOnce.setBackgroundResource(R.drawable.kmrsmall_n);
            btn3Times.setBackgroundResource(R.drawable.kmrsmall_p);
        }
        
        if(mCanbusData.mTripA == 0){
            btnKilo.setBackgroundResource(R.drawable.kmrsmall_p);
            btnMile.setBackgroundResource(R.drawable.kmrsmall_n);
        }
        else{
            btnKilo.setBackgroundResource(R.drawable.kmrsmall_n);
            btnMile.setBackgroundResource(R.drawable.kmrsmall_p);
        }
        
        if(mCanbusData.mWarningHint == 0)
            btnWarn.setBackgroundResource(R.drawable.air_btn_bg);
        else
            btnWarn.setBackgroundResource(R.drawable.air_btn_bg_select);
            
        if(mCanbusData.mInfoHint == 0)
            btnInfo.setBackgroundResource(R.drawable.air_btn_bg);
        else
            btnInfo.setBackgroundResource(R.drawable.air_btn_bg_select);
        
        if(mCanbusData.mEnLight == 0)
            btnEnlight.setBackgroundResource(R.drawable.air_btn_bg);
        else
            btnEnlight.setBackgroundResource(R.drawable.air_btn_bg_select);
        
    }

    @Override
    public void onClick(View arg0) {
        // TODO Auto-generated method stub
        switch(arg0.getId()){
            case R.id.btn_once:
                mCanbusData.mDirectionLighht = 0;
                break;
            case R.id.btn_3times:
                mCanbusData.mDirectionLighht = 1;
                break;
            case R.id.btn_kilo:
                mCanbusData.mTripA = 0;
                break;
            case R.id.btn_mile:
                mCanbusData.mTripA = 1;
                break;
            case R.id.btn_warn:
                if(mCanbusData.mWarningHint == 0)
                    mCanbusData.mWarningHint = 1;
                else
                    mCanbusData.mWarningHint = 0;
                break;
            case R.id.btn_info:
                if(mCanbusData.mInfoHint == 0)
                    mCanbusData.mInfoHint = 1;
                else
                    mCanbusData.mInfoHint = 0;
                break;
            case R.id.btn_enlight:
                if(mCanbusData.mEnLight == 0)
                    mCanbusData.mEnLight = 1;
                else
                    mCanbusData.mEnLight = 0;
                break;
        }
        updateUI();
        sendCmd();
        
    }
    
    private void sendCmd(){
        byte[] data = new byte[3];
        data[0] = (byte) 0x83;
        data[1] = (byte) 0x01;
        data[2] = (byte) ( 128*mCanbusData.mTripA + 64*mCanbusData.mDirectionLighht + 32*mCanbusData.mWarningHint
                + 16*mCanbusData.mInfoHint + 8*mCanbusData.mEnLight);
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }
    
}
