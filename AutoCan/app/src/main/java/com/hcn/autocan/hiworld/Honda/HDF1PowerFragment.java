package com.hcn.autocan.hiworld.Honda;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import com.hcn.autocan.R;
import com.hcn.autocan.View.VerticalProgress;
import com.hcn.autocan.hiworld.Toyota.CanbusData_Toyota;
import com.hcn.base.BaseFragment;

public class HDF1PowerFragment extends BaseFragment{
    private CanbusData_HDF1 mData=null;
    private VerticalProgress mBatteryProgress=null;
    private ImageView mWheel_Engine=null;
    private ImageView mEngine_To_Motor=null;
    private ImageView mWheel_Motor=null;
    private ImageView mMotor_to_battery=null;

    private ImageView motor_to_battery_green = null;
    private ImageView wheel_to_battery_green1 = null;
    private ImageView wheel_to_battery_green = null;
    private ImageView battery_to_motor_red = null;
    private ImageView back_wheel_red = null;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.toyota_power_fragment;
    }

    @Override
    protected void initView() {
        mData= (CanbusData_HDF1) mActivity.getCanService().getBaseDecorder().getCanbusData();
        mBatteryProgress=findViewById(R.id.batteryProgress);
        mWheel_Engine=findViewById(R.id.wheel_engine);
        mEngine_To_Motor=findViewById(R.id.engine_to_motor);
        mWheel_Motor=findViewById(R.id.wheel_motor);
        mMotor_to_battery=findViewById(R.id.motor_to_battery);
        motor_to_battery_green=findViewById(R.id.motor_to_battery_green);
        wheel_to_battery_green1=findViewById(R.id.wheel_to_battery_green1);
        wheel_to_battery_green=findViewById(R.id.wheel_to_battery_green);
        battery_to_motor_red=findViewById(R.id.battery_to_motor_red);
        back_wheel_red=findViewById(R.id.back_wheel_red);
    }

    @Override
    protected void initData(Bundle arguments) {

    }
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            Refresh(0,0x1f);
        }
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
            if (mData.mBatteryToMotorWheel == 0x01){
                battery_to_motor_red.setVisibility(View.VISIBLE);
                back_wheel_red.setVisibility(View.VISIBLE);
                motor_to_battery_green.setVisibility(View.GONE);
                wheel_to_battery_green1.setVisibility(View.GONE);
                wheel_to_battery_green.setVisibility(View.GONE);
            }else {
                battery_to_motor_red.setVisibility(View.GONE);
                back_wheel_red.setVisibility(View.GONE);
            }

            if (mData.mMotorWheelToBattery == 0x01){
                motor_to_battery_green.setVisibility(View.VISIBLE);
                wheel_to_battery_green1.setVisibility(View.VISIBLE);
                wheel_to_battery_green.setVisibility(View.VISIBLE);
                battery_to_motor_red.setVisibility(View.GONE);
                back_wheel_red.setVisibility(View.GONE);
            }else {
                motor_to_battery_green.setVisibility(View.GONE);
                wheel_to_battery_green1.setVisibility(View.GONE);
                wheel_to_battery_green.setVisibility(View.GONE);
            }
        }
    }
}
