package com.hcn.autocan.dogen.gm;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class DogenGMInfoFrag extends BaseFragment{

    DogenGMCanData mCanbusData = null;
    
    TextView m0BSpeed, m65Speed, m65Rotation, mBatteryVolt, mRotation, mOuttemp, mInstantOil,
                    mTotalTrip, mParkInfo, mLeftLight, mRightLight, mWindowLF, mWindowRF, mWindowLR, mWindowRR,
                    mCompassArea, mCompassState, mCompassAngle, mElectricDoor = null;
    LinearLayout llElectric = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.dogen_gm_info;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (DogenGMCanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        m0BSpeed = findViewById(R.id.tv_0bspeed);
        m65Speed = findViewById(R.id.tv_65speed);
        m65Rotation = findViewById(R.id.tv_65rotation);
        mBatteryVolt = findViewById(R.id.tv_battery_volt);
        mRotation = findViewById(R.id.tv_rotation);
        mOuttemp = findViewById(R.id.tv_outtemp);
        mInstantOil = findViewById(R.id.tv_instant_oil);
        mTotalTrip = findViewById(R.id.tv_total_trip);
        mParkInfo = findViewById(R.id.tv_parkinfo);
        mLeftLight = findViewById(R.id.tv_leftlight);
        mRightLight = findViewById(R.id.tv_rightlight);
        mWindowLF = findViewById(R.id.tv_window_lf);
        mWindowRF = findViewById(R.id.tv_window_rf);
        mWindowLR = findViewById(R.id.tv_window_lr);
        mWindowRR  = findViewById(R.id.tv_window_rr);
        mCompassArea  = findViewById(R.id.tv_compass_area);
        mCompassState  = findViewById(R.id.tv_compass_state);
        mCompassAngle  = findViewById(R.id.tv_compass_angle);
        
        mElectricDoor = findViewById(R.id.tv_eletric_door);
        llElectric = findViewById(R.id.ll_eletric_door);
        if(llElectric != null){
            if(mCanbusData.hasElectricDoor == 1)
                llElectric.setVisibility(View.VISIBLE);
            else 
                llElectric.setVisibility(View.GONE);
        }
        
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
        
        if(mCanbusData.hasElectricDoor == 1)
            llElectric.setVisibility(View.VISIBLE);
        else 
            llElectric.setVisibility(View.GONE);
        
        if(mCanbusData.mElectricDoor == 0)
            mElectricDoor.setText(getString(R.string.dj_outside));
        else 
            mElectricDoor.setText(getString(R.string.dj_inside));
        
        m0BSpeed.setText(""+mCanbusData.m0BSpeed);
        m65Speed.setText(""+ mCanbusData.m65Speed);
        m65Rotation.setText(""+mCanbusData.m65Rotation);
        mBatteryVolt.setText(""+mCanbusData.mBateryVolt);
        mRotation.setText(""+mCanbusData.mRotation);
        mOuttemp.setText(""+mCanbusData.mOutdoorTemp);
        mInstantOil.setText(""+mCanbusData.mInstantOil);
        mTotalTrip.setText(""+mCanbusData.mTotalTrip);
        mParkInfo.setText(""+mCanbusData.mParkInfo);
        
        mLeftLight.setText(makeResult(mCanbusData.mLeftLight));
        
        mRightLight.setText(makeResult(mCanbusData.mRightLight));
        
        mWindowLF.setText(makeResult(mCanbusData.mWindowLeftFront));
        
        mWindowRF.setText(makeResult(mCanbusData.mWindowRightFront));
        
        mWindowLR.setText(makeResult(mCanbusData.mWindowLeftRear));
        
        mWindowRR.setText(makeResult(mCanbusData.mWindowRightRear));
        
        mCompassArea.setText(""+mCanbusData.mArea);
        if(mCanbusData.mState == 0){
            mCompassState.setText(R.string.djgm_compass_idle);
        }
        else{
            mCompassState.setText(R.string.djgm_compass_checkingh);
        }
        mCompassAngle.setText(""+mCanbusData.mNeedleAngle);
    }
    
    private String makeResult (int data){
        String result = "OFF";
        if(data == 1) result = "ON";
                return result;
    }
    
}
