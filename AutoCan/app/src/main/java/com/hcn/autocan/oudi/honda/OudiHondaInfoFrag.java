package com.hcn.autocan.oudi.honda;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class OudiHondaInfoFrag extends BaseFragment implements OnClickListener{

    TextView tvVolume, tvTime = null;
    Button btnDVD, btnAUX = null;
    LinearLayout llVolume = null;
    
    OudiHondaCanData mCanbusData = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.oudi_honda_info;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (OudiHondaCanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        
        llVolume = findViewById(R.id.ll_volume);
        
        tvVolume = findViewById(R.id.tv_volume);
        tvTime = findViewById(R.id.tv_time);
        btnDVD = findViewById(R.id.btn_dvd);
        btnAUX = findViewById(R.id.btn_aux);
        btnDVD.setOnClickListener(this);
        btnAUX.setOnClickListener(this);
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
        if(mCanbusData.mSound == 0) {
            btnDVD.setBackgroundResource(R.drawable.kmrsmall_p);
            btnAUX.setBackgroundResource(R.drawable.kmrsmall_n);
        }
        else{
            btnDVD.setBackgroundResource(R.drawable.kmrsmall_n);
            btnAUX.setBackgroundResource(R.drawable.kmrsmall_p);
        }
        if(mCanbusData.mVolumeFlag == 0)
            llVolume.setVisibility(View.GONE);
        else 
            llVolume.setVisibility(View.VISIBLE);
            
        tvVolume.setText(mCanbusData.mVolume+"");
        
        if(mCanbusData.mTimeType == 0){
            tvTime.setText(mCanbusData.mHour + ":"+ mCanbusData.mMinute);
        }
        else{
            if(mCanbusData.mMorning == 0){
                tvTime.setText(mCanbusData.mHour + ":"+ mCanbusData.mMinute+" AM");
            }
            else{
                tvTime.setText(mCanbusData.mHour + ":"+ mCanbusData.mMinute+" PM");
            }
         }
        
        
    }
    
    
    
    @Override
    public void onClick(View arg0) {
        // TODO Auto-generated method stub
        switch(arg0.getId()){
            case R.id.btn_dvd:
                sendCmd(0);
                mCanbusData.mSound = 0;
                break;
            case R.id.btn_aux:
                sendCmd(1);
                mCanbusData.mSound = 1;
                break;
        }
        updateUI();
    }

    
    private void sendCmd(int b3){
        byte[] data = new byte[3];
        data[0] = (byte) 0xef;
        data[1] = (byte) 0x01;
        data[2] = (byte) b3;
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }
    
}
