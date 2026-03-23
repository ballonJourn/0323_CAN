package com.hcn.autocan.dogen.honda;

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
import com.hcn.autocan.hiworld.Honda.CanbusData_HDF1;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class Daojun7YageAirFragment extends BaseFragment implements OnTouchListener{

CanAirWindow mAirData=null;
    
    private ImageButton mLeftAddTemp=null;
    private ImageButton mLeftDecTemp=null;
    private ImageButton mRightAddTemp=null;
    private ImageButton mRightDecTemp=null;
    private TextView mLeftTempVal=null;
    private TextView mRightTempVal=null;
    
    private ImageButton mACBtn=null;
    private ImageButton mACMaxBtn=null;
    private ImageButton mAutoBtn=null;
    private ImageButton mCycleBtn =null;
    private ImageButton mDUAL = null;
    private ImageButton mFront = null;
    private ImageButton mRear = null;
    
    private ImageButton mOFF = null;
    private Button mMode = null;
    
    private ImageButton mAddWindLevel=null;
    private ImageButton mDecWindLevel=null;
    private ProgressBar mWindLevelProgress=null;
    
    ImageView mShowMode = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.daojun_yage7_air;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        mLeftAddTemp=findViewById(R.id.TempLeftAdd);
        mLeftAddTemp.setOnTouchListener(this);
        mLeftDecTemp=findViewById(R.id.TempLeftDec);
        mLeftDecTemp.setOnTouchListener(this);
        mRightAddTemp=findViewById(R.id.TempRightAdd);
        mRightAddTemp.setOnTouchListener(this);
        mRightDecTemp=findViewById(R.id.TempRightDec);
        mRightDecTemp.setOnTouchListener(this);
        mLeftTempVal=findViewById(R.id.TempLeftValue);
        mRightTempVal=findViewById(R.id.TempRightValue);

        mACBtn=findViewById(R.id.btn_dj_ac);
        mACBtn.setOnTouchListener(this);
        mACMaxBtn=findViewById(R.id.air_set_ac_max);
        mACMaxBtn.setOnTouchListener(this);
        mAutoBtn=findViewById(R.id.btn_dj_auto);
        mAutoBtn.setOnTouchListener(this);
        mCycleBtn =findViewById(R.id.btn_dj_cycle);
        mCycleBtn.setOnTouchListener(this);
        mOFF = findViewById(R.id.btn_dj_off);
        mOFF.setOnTouchListener(this);
        mDUAL = findViewById(R.id.btn_dj_dual);
        mDUAL.setOnTouchListener(this);
        mFront= findViewById(R.id.btn_dj_front);
        mFront.setOnTouchListener(this);
        mRear = findViewById(R.id.btn_dj_rear);
        mRear.setOnTouchListener(this);
        mMode = findViewById(R.id.btn_dj_mode);
        mMode.setOnTouchListener(this);
        
        mAddWindLevel=findViewById(R.id.LevelAdd);
        mAddWindLevel.setOnTouchListener(this);
        mDecWindLevel=findViewById(R.id.LevelDec);
        mDecWindLevel.setOnTouchListener(this);
        mWindLevelProgress=findViewById(R.id.progressBar);
        
        mShowMode = findViewById(R.id.btn_dj_show_mode);
        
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
                mWindLevelProgress.setMax(mAirData.getWindSpeedMax());
                mWindLevelProgress.setProgress(mAirData.mWindSpeed);
                mLeftTempVal.setText(mAirData.mLeftTemperatureStr);
                mRightTempVal.setText(mAirData.mRightTemperatureStr);
                
                if (mAirData.mAutoMode!=0){
                    mAutoBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
                }else{
                    mAutoBtn.setBackgroundResource(R.drawable.air_btn_bg);
                }
                if (mAirData.mDual!=0){
                    mDUAL.setBackgroundResource(R.drawable.air_btn_bg_select);
                }else{
                    mDUAL.setBackgroundResource(R.drawable.air_btn_bg);
                }
                if (mAirData.mCycle==0){
                    mCycleBtn.setImageResource(R.drawable.raise_cycle_out);
                }else{
                    mCycleBtn.setImageResource(R.drawable.raise_cycle_in);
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
                    mACBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
                }
                /*
                else if (mAirData.mAC==mAirData.AC_Type_Level2){
                    mACBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
                }
                else if (mAirData.mAC==mAirData.AC_Type_acauto){
                    mACBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
                }*/else{
                    mACBtn.setBackgroundResource(R.drawable.air_btn_bg);
                }

                if (mAirData.mACMax==1){
                    mACMaxBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
                }else{
                    mACMaxBtn.setBackgroundResource(R.drawable.air_btn_bg);
                }
                
                if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 0 && mAirData.mUpWind == 0){
                    mShowMode.setImageResource(R.drawable.raise_wind_horizontal);
                }else if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
                    mShowMode.setImageResource(R.drawable.raise_wind_horizontal_down);
                }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
                    mShowMode.setImageResource(R.drawable.raise_wind_down);
                }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 1){
                    mShowMode.setImageResource(R.drawable.raise_wind_up_down);
                }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 0 && mAirData.mUpWind == 1){
                    mShowMode.setImageResource(R.drawable.raise_wind_up);
                }else{
                    mShowMode.setImageResource(R.drawable.raise_wind_null);
                }
                
                
        }
    }

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        // TODO Auto-generated method stub
        if (event.getAction()==MotionEvent.ACTION_DOWN){
            switch(view.getId()){
                case R.id.btn_dj_auto:
                    handleKey((byte)0x01, (byte)0x01);
                    break;
                case R.id.btn_dj_dual:
                    handleKey((byte)0x02, (byte)0x01);
                    break;
                case R.id.btn_dj_cycle:
                    handleKey((byte)0x03, (byte)0x01);
                    break;
                case R.id.btn_dj_rear:
                    handleKey((byte)0x05, (byte)0x01);
                    break;
                case R.id.LevelAdd:
                    handleKey((byte)0x06, (byte)0x01);
                    break;
                case R.id.LevelDec:
                    handleKey((byte)0x07, (byte)0x01);
                    break;
                case R.id.btn_dj_ac:
                    handleKey((byte)0x08, (byte)0x01);
                    break;
                case R.id.air_set_ac_max:
                    handleKey((byte)0x10, (byte)0x01);
                    break;
                case R.id.btn_dj_off:
                    handleKey((byte)0x09, (byte)0x01);
                    break;
                case R.id.btn_dj_mode:
                    handleKey((byte)0x0B, (byte)0x01);
                    break;
                case R.id.TempLeftAdd:
                    handleKey((byte)0x0C, (byte)0x01);
                    break;
                case R.id.TempLeftDec:
                    handleKey((byte)0x0D, (byte)0x01);
                    break;
                case R.id.TempRightAdd:
                    handleKey((byte)0x0E, (byte)0x01);
                    break;
                case R.id.TempRightDec:
                    handleKey((byte)0x0F, (byte)0x01);
                    break;
                case R.id.btn_dj_front:
                    handleKey((byte)0x23, (byte)0x01);
                    break;
                default:
                    break;
            }
        }else if (event.getAction()==MotionEvent.ACTION_UP || event.getAction()==MotionEvent.ACTION_CANCEL){
            switch(view.getId()){
                case R.id.btn_dj_auto:
                    handleKey((byte)0x01, (byte)0x00);
                    break;
                case R.id.btn_dj_dual:
                    handleKey((byte)0x02, (byte)0x00);
                    break;
                case R.id.btn_dj_cycle:
                    handleKey((byte)0x03, (byte)0x00);
                    break;
                case R.id.btn_dj_rear:
                    handleKey((byte)0x05, (byte)0x00);
                    break;
                case R.id.LevelAdd:
                    handleKey((byte)0x06, (byte)0x00);
                    break;
                case R.id.LevelDec:
                    handleKey((byte)0x07, (byte)0x00);
                    break;
                case R.id.btn_dj_ac:
                    handleKey((byte)0x08, (byte)0x00);
                    break;
                case R.id.air_set_ac_max:
                    handleKey((byte)0x10, (byte)0x00);
                    break;
                case R.id.btn_dj_off:
                    handleKey((byte)0x09, (byte)0x00);
                    break;
                case R.id.btn_dj_mode:
                    handleKey((byte)0x0B, (byte)0x00);
                    break;
                case R.id.TempLeftAdd:
                    handleKey((byte)0x0C, (byte)0x00);
                    break;
                case R.id.TempLeftDec:
                    handleKey((byte)0x0D, (byte)0x00);
                    break;
                case R.id.TempRightAdd:
                    handleKey((byte)0x0E, (byte)0x00);
                    break;
                case R.id.TempRightDec:
                    handleKey((byte)0x0F, (byte)0x00);
                    break;
                case R.id.btn_dj_front:
                    handleKey((byte)0x23, (byte)0x00);
                    break;
                default:
                    break;
            }
        }
        
        return false;
    }

    
    private void handleKey( byte keyCode, byte status){
        byte[] data = new byte[4];
        data[0] = (byte) 0x71;
        data[1] = (byte) 0x02;
        data[2] = keyCode;
        data[3] = status;
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }
    
}
