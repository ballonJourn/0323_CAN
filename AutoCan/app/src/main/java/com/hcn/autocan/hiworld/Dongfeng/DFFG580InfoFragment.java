package com.hcn.autocan.hiworld.Dongfeng;

import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class DFFG580InfoFragment extends BaseFragment{

    CanbusDataFG580 mCanbusData = null;
    
    TextView mLeftlight = null;
    TextView mRightLight = null;
    TextView mFlashLight = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.dffg580_carinfo;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (CanbusDataFG580) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        mLeftlight = findViewById(R.id.tv_leftlight);
        mRightLight = findViewById(R.id.tv_rightlight);
        mFlashLight = findViewById(R.id.tv_flashlight);
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanCarInfo==type) {
            update();
        }
    }

    private void update(){
        if(mLeftlight != null){
            if(mCanbusData.mLeftLight == 0)
                mLeftlight.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.OFF));
            else 
                mLeftlight.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.ON));
        }
        if(mRightLight != null){
            if(mCanbusData.mRightLight == 0)
                mRightLight.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.OFF));
            else
                mRightLight.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.ON)); 
        }
        if(mFlashLight != null){
            if(mCanbusData.mFlashLight == 0)
                mFlashLight.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.OFF));
            else
                mFlashLight.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.ON)); 
        }
    }
    
}
