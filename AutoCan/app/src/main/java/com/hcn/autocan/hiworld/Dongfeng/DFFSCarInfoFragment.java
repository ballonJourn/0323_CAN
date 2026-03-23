package com.hcn.autocan.hiworld.Dongfeng;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class DFFSCarInfoFragment extends BaseFragment implements OnClickListener{

    CanbusDataDFFS mCanbusData = null;
    
    Button mCamera = null;
    TextView mLeftlight = null;
    TextView mRightLight = null;
    TextView mRotationalSpeed = null;
    TextView mInstantSpeed = null;
    TextView mSafeBelt = null;
    TextView mTotalTrip, mLeftOil, mLeftTrip = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.dffs_car_ifo;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (CanbusDataDFFS) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        
        mCamera = findViewById(R.id.camera);
        if(mCamera != null)
            mCamera.setOnClickListener(this);
        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_DF_FS_AX7_HIGH_360){
            mCamera.setVisibility(View.VISIBLE);
        }else mCamera.setVisibility(View.GONE);
        
        mLeftlight = findViewById(R.id.tv_leftlight);
        mRightLight = findViewById(R.id.tv_rightlight);
        mRotationalSpeed = findViewById(R.id.tv_rotational_speed);
        mInstantSpeed = findViewById(R.id.tv_instance_speed);
        mSafeBelt = findViewById(R.id.tv_safety_belt);
        mTotalTrip = findViewById(R.id.tv_total_trip);
        mLeftOil = findViewById(R.id.tv_left_oil);
        mLeftTrip = findViewById(R.id.tv_left_trip);
        update();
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

    @Override
    public void onClick(View v) {
        if(v.getId() == R.id.camera){
            byte[] data = new byte[4];
            data[0] = (byte) 0x02;
            data[1] = (byte) 0xFD;
            data[2] = (byte) 0x01;
            data[3] = (byte) 0xFF;
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
        
    }

    
    private void update(){
        if(mSafeBelt != null){
            if(mCanbusData.mSafetyBelt == 0)
                mSafeBelt.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.belt_no));
            else 
                mSafeBelt.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.belt_ok));
        }
        
        if(mRotationalSpeed != null){
            mRotationalSpeed.setText(""+mCanbusData.mRotationalSpeed);
        }
        if(mInstantSpeed != null){
            mInstantSpeed.setText(""+mCanbusData.mInstantSpeed);
        }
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

        if(mTotalTrip != null){
            mTotalTrip.setText(String.format("%.1f",(mCanbusData.mTotalTrip*0.1f)) + "km");
        }
        if(mLeftOil != null){
            mLeftOil.setText(mCanbusData.mLeftOil + "%");
        }
        if(mLeftTrip != null){
            mLeftTrip.setText(mCanbusData.mLeftTrip + "km");
        }
    }
    
    
}
