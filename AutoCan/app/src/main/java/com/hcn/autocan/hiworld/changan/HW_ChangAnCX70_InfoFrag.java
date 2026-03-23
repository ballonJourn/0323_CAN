package com.hcn.autocan.hiworld.changan;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.dogen.BYD.DogenBYDCanData;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class HW_ChangAnCX70_InfoFrag extends BaseFragment{

    HW_CanData_ChangAn mCanbusData = null;
    
    TextView tvSpeed = null;
    TextView tvRotation = null;
    Button btnRightVideo = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.hw_changan_cx70_info;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (HW_CanData_ChangAn) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        
        tvSpeed = findViewById(R.id.tv_speed);
        tvRotation = findViewById(R.id.tv_rotation);
        btnRightVideo = findViewById(R.id.btn_rightvideo);
        btnRightVideo.setOnClickListener(new View.OnClickListener() {
            
            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                if(mCanbusData.mRightVideo == 0){
                    mCanbusData.mRightVideo = 1;
                    btnRightVideo.setText(getString(R.string.HDF1_ON));
                }
                else{
                    mCanbusData.mRightVideo = 0;
                    btnRightVideo.setText(getString(R.string.HDF1_OFF));
                }
            }
        });
        
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (DogenBYDCanData.CanCarInfo==type) {
            if(tvSpeed != null){
                tvSpeed.setText(""+mCanbusData.mSpeed+" km/h");
            }
            if(tvRotation != null){
                tvRotation.setText(""+mCanbusData.mRotation+" r/min");
            }
        }
    }

}
