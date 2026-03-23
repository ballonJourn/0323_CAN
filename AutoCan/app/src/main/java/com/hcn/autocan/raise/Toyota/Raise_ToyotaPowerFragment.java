package com.hcn.autocan.raise.Toyota;

import android.os.Bundle;
import android.widget.ImageView;

import com.hcn.autocan.View.VerticalProgress;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class Raise_ToyotaPowerFragment extends BaseFragment{
    private CanbusData_Raise_Toyota mData=null;
    private VerticalProgress mBatteryProgress=null;
    private ImageView mWheel_Engine=null;
    private ImageView mEngine_To_Motor=null;
    private ImageView mWheel_Motor=null;
    private ImageView mMotor_to_battery=null;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.toyota_power_fragment;
    }

    @Override
    protected void initView() {
        mData=(CanbusData_Raise_Toyota) mActivity.getCanService().getBaseDecorder().getCanbusData();
        mBatteryProgress=findViewById(R.id.batteryProgress);
        mWheel_Engine=findViewById(R.id.wheel_engine);
        mEngine_To_Motor=findViewById(R.id.engine_to_motor);
        mWheel_Motor=findViewById(R.id.wheel_motor);
        mMotor_to_battery=findViewById(R.id.motor_to_battery);
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if (canID==0x1F){
            mBatteryProgress.setProgress(mData.mBattery);
            if (mData.mMotorToBattery==0x01){
                mMotor_to_battery.setImageResource(R.drawable.toyota_motor_to_battery_green);
            }else if (mData.mBatteryToMotor==0x01){
                mMotor_to_battery.setImageResource(R.drawable.toyota_battery_to_motor_green);
            }
            else{
                mMotor_to_battery.setImageResource(R.drawable.toyota_motor_battery_n);
            }
            if (mData.mMotorToWheel==0x01){
                mWheel_Motor.setImageResource(R.drawable.toyota_motor_to_wheel_green);
            }else if (mData.mWheelToMotor==0x01){
                mWheel_Motor.setImageResource(R.drawable.toyota_wheel_to_motor_green);
            }else {
                mWheel_Motor.setImageResource(R.drawable.toyota_motor_wheel_n);
            }
            if (mData.mEngineToMotor==0x01){
                mEngine_To_Motor.setImageResource(R.drawable.toyota_engine_motor_red);
            }else{
                mEngine_To_Motor.setImageResource(R.drawable.toyota_engine_motor_n);
            }
            if (mData.mEngineToWheel==0x01){
                mWheel_Engine.setImageResource(R.drawable.toyota_wheel_red);
            }else {
                mWheel_Engine.setImageResource(R.drawable.toyota_wheel_n);
            }
        }
    }
}
