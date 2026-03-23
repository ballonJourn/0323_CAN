package com.hcn.autocan.raise.geely;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.hcn.autocan.R;
import com.hcn.autocan.View.VerticalProgress;
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.base.BaseFragment;

public class Raise_GeelyPowerFragment extends BaseFragment{
    private CanBusData_Raise_Geely mData=null;
    private VerticalProgress mBatteryProgress=null;
    private RelativeLayout relativeLayout;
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
        mData=(CanBusData_Raise_Geely) mActivity.getCanService().getBaseDecorder().getCanbusData();
        relativeLayout = findViewById(R.id.relativeLayout1);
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
        if (canID==0x61){

            mUIHamdle.removeMessages(0x01);

            if(mData.mIsCharge == 1){
                mUIHamdle.sendEmptyMessageDelayed(0x01,1000);
            }else {
                mUIHamdle.removeMessages(0x01);
                mBatteryProgress.setProgress(8);
            }

            if(mData.mIsShowBattery == 1){
                mBatteryProgress.setVisibility(View.VISIBLE);
            }else {
                mBatteryProgress.setVisibility(View.GONE);
            }

            if(mData.mCarStatus == 0){
                relativeLayout.setBackgroundResource(R.drawable.toyota_power_null);
            }else if(mData.mCarStatus == 1){
                relativeLayout.setBackgroundResource(R.drawable.toyota_power_engine);
            }else if(mData.mCarStatus == 2){
                relativeLayout.setBackgroundResource(R.drawable.toyota_power_motor);
            }else {
                relativeLayout.setBackgroundResource(R.drawable.toyota_power_engine_motor);
            }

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

    Handler mUIHamdle =new Handler(){
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg.what==0x01) {
                showBatteryInfo();
            }
        }

    };

    private int nBatteryValue = 0;
    public void showBatteryInfo(){
        nBatteryValue += 1;
        mBatteryProgress.setProgress(nBatteryValue);
        if( nBatteryValue >= 8){
            nBatteryValue = 0;
        }
        mUIHamdle.sendEmptyMessageDelayed(0x01,1500);
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if(hidden){
            mUIHamdle.removeMessages(0x01);
        }
    }
}
