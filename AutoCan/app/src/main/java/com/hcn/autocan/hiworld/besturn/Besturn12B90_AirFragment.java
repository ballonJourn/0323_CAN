package com.hcn.autocan.hiworld.besturn;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.hiworld.Honda.CanbusData_HDF1;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class Besturn12B90_AirFragment extends BaseFragment implements OnClickListener{

    CanAirWindow mAirData=null;
    
    private ImageButton mLeftAddTemp=null;
    private ImageButton mLeftDecTemp=null;
    private ImageButton mRightAddTemp=null;
    private ImageButton mRightDecTemp=null;
    private TextView mLeftTempVal=null;
    private TextView mRightTempVal=null;
    
    private ImageButton mOffOn = null;
    private ImageButton mACBtn=null;
    private ImageButton mAutoBtn=null;
    private ImageButton mCycleBtn =null;
    private ImageButton mSYNC = null;
    private ImageButton mRear1 = null;
    
    private ImageButton mAddWindLevel=null;
    private ImageButton mDecWindLevel=null;
    private ProgressBar mWindLevelProgress=null;
    
    private ImageButton mHorizontalBtn=null;//吹头
    private ImageButton mHorizontalDownBtn=null;//吹头吹脚
    private ImageButton mDownBtn=null;//吹脚
    private ImageButton mUpDownBtn=null;//吹窗吹脚
    private ImageButton mUpBtn =null;//吹窗
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.besturn_12b90_air_layout;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        mLeftAddTemp=findViewById(R.id.TempLeftAdd);
        mLeftAddTemp.setOnClickListener(this);
        mLeftDecTemp=findViewById(R.id.TempLeftDec);
        mLeftDecTemp.setOnClickListener(this);
        mRightAddTemp=findViewById(R.id.TempRightAdd);
        mRightAddTemp.setOnClickListener(this);
        mRightDecTemp=findViewById(R.id.TempRightDec);
        mRightDecTemp.setOnClickListener(this);
        mLeftTempVal=findViewById(R.id.TempLeftValue);
        mRightTempVal=findViewById(R.id.TempRightValue);

        mACBtn=findViewById(R.id.air_set_ac);
        mACBtn.setOnClickListener(this);
        mAutoBtn=findViewById(R.id.air_set_Auto);
        mAutoBtn.setOnClickListener(this);
        mCycleBtn =findViewById(R.id.air_set_ac_cycle);
        mCycleBtn.setOnClickListener(this);
        mOffOn = findViewById(R.id.air_set_offon);
        mOffOn.setOnClickListener(this);
        mSYNC = findViewById(R.id.air_set_sync);
        mSYNC.setOnClickListener(this);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BESTURN_14B70){
            mSYNC.setVisibility(View.GONE);
        }
        mRear1 = findViewById(R.id.air_set_Rear1);
        mRear1.setOnClickListener(this);
        
        mAddWindLevel=findViewById(R.id.LevelAdd);
        mAddWindLevel.setOnClickListener(this);
        mDecWindLevel=findViewById(R.id.LevelDec);
        mDecWindLevel.setOnClickListener(this);
        mWindLevelProgress=findViewById(R.id.progressBar);
        
        mHorizontalBtn=findViewById(R.id.air_set_horizontal);
        mHorizontalBtn.setOnClickListener(this);
        mHorizontalDownBtn=findViewById(R.id.air_set_horizontal_down);
        mHorizontalDownBtn.setOnClickListener(this);
        mDownBtn=findViewById(R.id.air_set_down_btn);
        mDownBtn.setOnClickListener(this);
        mUpDownBtn=findViewById(R.id.air_set_up_down);
        mUpDownBtn.setOnClickListener(this);
        mUpBtn =findViewById(R.id.air_set_wind_mode_win);
        mUpBtn.setOnClickListener(this);
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        mAirData= (CanApp.GetInstance().getAirWindow());
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanbusData_HDF1.CanSetUIType1 == type) {
            update();
        }
    }

    @Override
    public void onClick(View view) {
        // TODO Auto-generated method stub
        byte[] data = new byte[4];
        data[0] = (byte) 0x02;
        data[1] = (byte) 0xD3;
        switch(view.getId()){
            case R.id.TempLeftAdd:
                data[2] = (byte) 0x02;
                break;
            case R.id.TempLeftDec:
                data[2] = (byte) 0x03;
                break;
            case R.id.TempRightAdd:
                data[2] = (byte) 0x0B;
                break;
            case R.id.TempRightDec:
                data[2] = (byte) 0x0C;
                break;
            case R.id.air_set_ac:
                data[2] = (byte) 0x0E;
                break;
            case R.id.air_set_Auto:
                data[2] = (byte) 0x0D;
                break;
            case R.id.air_set_ac_cycle:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BESTURN_14B70){
                    if(mAirData.mCycle == 0) data[2] = (byte) 0x06;
                    else data[2] = (byte) 0x12;
                }
                else data[2] = (byte) 0x06;
                break;
            case R.id.air_set_offon:
                data[2] = (byte) 0x07;
                break;
            case R.id.air_set_sync:
                data[2] = (byte) 0x0F;
                break;
            case R.id.air_set_Rear1:
                data[2] = (byte) 0x10;
                break;
            case R.id.LevelAdd:
                data[2] = (byte) 0x04;
                break;
            case R.id.LevelDec:
                data[2] = (byte) 0x05;
                break;
            case R.id.air_set_horizontal:
                data[2] = (byte) 0x09;
                break;
            case R.id.air_set_horizontal_down:
                data[2] = (byte) 0x11;
                break;
            case R.id.air_set_down_btn:
                data[2] = (byte) 0x08;
                break;
            case R.id.air_set_up_down:
                data[2] = (byte) 0x0A;
                break;
            case R.id.air_set_wind_mode_win:
                data[2] = (byte) 0x01;
                break;
            default:
                data[2] = (byte) 0x00;
                    break;
        }
                data[3] = (byte) 0xFF;
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }

    private void update(){
        
        if(mAirData == null) return;
        
        if (mAirData.mAC==mAirData.AC_Type_Level1){
            mACBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
        }
        else if (mAirData.mAC==mAirData.AC_Type_Level2){
            mACBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
        }
        else if (mAirData.mAC==mAirData.AC_Type_acauto){
            mACBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
            mACBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }
        if (mAirData.mAutoMode!=0){
            mAutoBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
            mAutoBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }
        if (mAirData.mCycle==0){
            mCycleBtn.setImageResource(R.drawable.raise_cycle_out);
        }else{
            mCycleBtn.setImageResource(R.drawable.raise_cycle_in);
        }
        
        if (mAirData.mOpen!=0){
            mOffOn.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
            mOffOn.setBackgroundResource(R.drawable.air_btn_bg);
        }

        if (mAirData.mDual!=0){
            mSYNC.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
            mSYNC.setBackgroundResource(R.drawable.air_btn_bg);
        }

        if (mAirData.mRear!=0){
            mRear1.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
            mRear1.setBackgroundResource(R.drawable.air_btn_bg);
        }
        
        mWindLevelProgress.setMax(mAirData.getWindSpeedMax());
        mWindLevelProgress.setProgress(mAirData.mWindSpeed);

        
            mLeftTempVal.setText(mAirData.mLeftTemperatureStr);
            mRightTempVal.setText(mAirData.mRightTemperatureStr);


        if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 0 && mAirData.mUpWind == 0){// 吹头
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){//吹脚
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
            mUpBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }else if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){//吹头吹脚
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 1){//吹窗吹脚
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 0 && mAirData.mUpWind == 1){
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
        }
        else{
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }
        
        
    }
    
}
