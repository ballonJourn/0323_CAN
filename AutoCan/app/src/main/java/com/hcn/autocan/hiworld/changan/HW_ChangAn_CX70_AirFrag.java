package com.hcn.autocan.hiworld.changan;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class HW_ChangAn_CX70_AirFrag extends BaseFragment implements OnTouchListener{

    CanAirWindow mAirData=null;
    
    private ImageButton mAddWindLevel=null;
    private ImageButton mDecWindLevel=null;
    private ProgressBar mWindLevelProgress=null;
    
    private ImageButton mTempAdd = null;
    private ImageButton mTempDec = null;
    private TextView mTempShow = null;
    
    private ImageButton mCycle = null;
    private ImageButton mPower = null;
    private Button mBtnMode = null;
    private ImageView mModeShow = null;
    private ImageButton mAc = null;
    private ImageButton mFront = null;
    private ImageButton mRear = null;
            
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.hw_changan_cx70_air;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        
        mAddWindLevel=findViewById(R.id.LevelAdd);
        mAddWindLevel.setOnTouchListener(this);
        mDecWindLevel=findViewById(R.id.LevelDec);
        mDecWindLevel.setOnTouchListener(this);
        mWindLevelProgress=findViewById(R.id.progressBar);
        
        mTempAdd = findViewById(R.id.cx70_temp_add);
        mTempAdd.setOnTouchListener(this);
        mTempDec = findViewById(R.id.cx70_temp_dec);
        mTempDec.setOnTouchListener(this);
        mTempShow = findViewById(R.id.cx70_temp_show);
        mCycle = findViewById(R.id.cx70_cycle);
        mCycle.setOnTouchListener(this);
        mPower = findViewById(R.id.cx70_power);
        mPower.setOnTouchListener(this);
        mBtnMode = findViewById(R.id.cx70_mode);
        mBtnMode.setOnTouchListener(this);
        mModeShow = findViewById(R.id.cx70_mode_show);
        mAc = findViewById(R.id.cx70_ac);
        mAc.setOnTouchListener(this);
        mFront = findViewById(R.id.cx70_front);
        mFront.setOnTouchListener(this);
        mRear = findViewById(R.id.cx70_rear);
        mRear.setOnTouchListener(this);
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        mAirData= (CanApp.GetInstance().getAirWindow());
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if(type == CanBaseData.CanAirType){
            mWindLevelProgress.setMax(mAirData.getWindSpeedMax());
            mWindLevelProgress.setProgress(mAirData.mWindSpeed);
            
            mTempShow.setText(mAirData.mLeftTemperatureStr);
            
            if (mAirData.mOpen !=0 ){
                mPower.setBackgroundResource(R.drawable.air_btn_bg_select);
            }else{
                mPower.setBackgroundResource(R.drawable.air_btn_bg);
            }
            if (mAirData.mCycle==0){
                mCycle.setImageResource(R.drawable.raise_cycle_out);
            }else{
                mCycle.setImageResource(R.drawable.raise_cycle_in);
            }
            if (mAirData.mRear!=0){
                mRear.setBackgroundResource(R.drawable.air_btn_bg_select);
            }else{
                mRear.setBackgroundResource(R.drawable.air_btn_bg);
            }
            if (mAirData.mMaxFront!=0){
                mFront.setBackgroundResource(R.drawable.air_btn_bg_select);
            }else{
                mFront.setBackgroundResource(R.drawable.air_btn_bg);
            }
            if (mAirData.mAC==mAirData.AC_Type_Level1){
                mAc.setBackgroundResource(R.drawable.air_btn_bg_select);
            }
            /*
            else if (mAirData.mAC==mAirData.AC_Type_Level2){
                mACBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
            }
            else if (mAirData.mAC==mAirData.AC_Type_acauto){
                mACBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
            }*/else{
                mAc.setBackgroundResource(R.drawable.air_btn_bg);
            }
            
            if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 0 && mAirData.mUpWind == 0){
                mModeShow.setImageResource(R.drawable.raise_wind_horizontal);
            }else if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
                mModeShow.setImageResource(R.drawable.raise_wind_horizontal_down);
            }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
                mModeShow.setImageResource(R.drawable.raise_wind_down);
            }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 1){
                mModeShow.setImageResource(R.drawable.raise_wind_up_down);
            }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 0 && mAirData.mUpWind == 1){
                mModeShow.setImageResource(R.drawable.raise_wind_up);
            }else{
                mModeShow.setImageResource(R.drawable.raise_wind_null);
            }
            
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        // TODO Auto-generated method stub
        if (event.getAction()==MotionEvent.ACTION_DOWN){
            switch(view.getId()){
                case R.id.cx70_power:
                    sendCmd(0x01, 0x01);
                    break;
                case R.id.cx70_ac:
                    sendCmd(0x02, 0x01);
                    break;
                case R.id.cx70_front:
                    sendCmd(0x05, 0x01);
                    break;
                case R.id.cx70_rear:
                    sendCmd(0x06, 0x01);
                    break;
                case R.id.cx70_cycle:
                    sendCmd(0x07, 0x01);
                    break;
                case R.id.LevelAdd:
                    sendCmd(0x0B, 0x01);
                    break;
                case R.id.LevelDec:
                    sendCmd(0x0C, 0x01);
                    break;
                case R.id.cx70_temp_add:
                    sendCmd(0x0F, 0x01);
                    break;
                case R.id.cx70_temp_dec:
                    sendCmd(0x10, 0x01);
                    break;
                case R.id.cx70_mode:
                    sendCmd(0x15, 0x01);
                    break;
                default:
                    break;
            }
        }else if (event.getAction()==MotionEvent.ACTION_UP || event.getAction()==MotionEvent.ACTION_CANCEL){
            switch(view.getId()){
                case R.id.cx70_power:
                    sendCmd(0x01, 0x00);
                    break;
                case R.id.cx70_ac:
                    sendCmd(0x02, 0x00);
                    break;
                case R.id.cx70_front:
                    sendCmd(0x05, 0x00);
                    break;
                case R.id.cx70_rear:
                    sendCmd(0x06, 0x00);
                    break;
                case R.id.cx70_cycle:
                    sendCmd(0x07, 0x00);
                    break;
                case R.id.LevelAdd:
                    sendCmd(0x0B, 0x00);
                    break;
                case R.id.LevelDec:
                    sendCmd(0x0C, 0x00);
                    break;
                case R.id.cx70_temp_add:
                    sendCmd(0x0F, 0x00);
                    break;
                case R.id.cx70_temp_dec:
                    sendCmd(0x10, 0x00);
                    break;
                case R.id.cx70_mode:
                    sendCmd(0x15, 0x00);
                    break;
                default:
                    break;
                }
            }
        return false;
    }

    private void sendCmd(int cmd, int param){
        byte[] data = new byte[4];
        data[0] = (byte) 0x02;
        data[1]=  (byte) 0x3D;
        data[2] = (byte) cmd;
        data[3] = (byte) param;
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }
    
}
