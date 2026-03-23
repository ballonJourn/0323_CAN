package com.hcn.autocan.hiworld.Honda;

import java.util.Locale;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class HDF1_AirSetFragment extends BaseFragment implements View.OnClickListener,View.OnTouchListener{
    CanAirWindow mAirData=null;
    CanbusData_HDF1 mRearAirData=null;
    private ImageButton mLeftAddTemp=null;
    private ImageButton mLeftDecTemp=null;
    private ImageButton mRightAddTemp=null;
    private ImageButton mRightDecTemp=null;
    private TextView mLeftTempVal=null;
    private TextView mRightTempVal=null;

    private ImageButton mACBtn=null;
    private ImageButton mAutoBtn=null;
    private ImageButton mCycleBtn =null;
    private ImageButton mAddWindLevel=null;
    private ImageButton mDecWindLevel=null;
    private ProgressBar mWindLevelProgress=null;
    private ImageButton mHorizontalBtn=null;
    private ImageButton mHorizontalDownBtn=null;
    private ImageButton mDownBtn=null;
    private ImageButton mUpDownBtn=null;
    private ImageButton mUpBtn =null;
    private ImageButton mOffOn = null;
    private ImageButton mSYNC = null;
    private ImageButton mFront1 = null;
    private ImageButton mRear1 = null;
    private ImageButton mHeatLeft = null;
    private ImageButton mHeatRight = null;
    private ImageButton mWindModeLeft = null;
    private ImageButton mWindModeRight = null;

    /* no Rear
    private LinearLayout mRearLayout=null;
    private TextView mRearTitle=null;
    private ImageButton mRearAddTemp=null;
    private ImageButton mRearDecTemp=null;
    private TextView mRearTempVal=null;

    private ImageButton mRearWindModeAuto=null;
    private ImageButton mRearDownBtn=null;
    private ImageButton mRearHorizontalBtn=null;
    private ImageButton mRearHorizontalDownBtn=null;
    private ImageButton mRearAddWindLevel=null;
    private ImageButton mRearDecWindLevel=null;
    private ProgressBar mRearWindLevelProgress=null;
    */

    @Override
    protected int setLayoutResouceId() {
        return R.layout.hdf1_airset_layout;
    }

    @Override
    protected void initView() {
        mLeftAddTemp=findViewById(R.id.TempLeftAdd);
        mLeftAddTemp.setOnTouchListener(this);
        mLeftAddTemp.setOnClickListener(this);
        mLeftDecTemp=findViewById(R.id.TempLeftDec);
        mLeftDecTemp.setOnTouchListener(this);
        mLeftDecTemp.setOnClickListener(this);
        mRightAddTemp=findViewById(R.id.TempRightAdd);
        mRightAddTemp.setOnTouchListener(this);
        mRightAddTemp.setOnClickListener(this);
        mRightDecTemp=findViewById(R.id.TempRightDec);
        mRightDecTemp.setOnTouchListener(this);
        mRightDecTemp.setOnClickListener(this);
        mLeftTempVal=findViewById(R.id.TempLeftValue);
        mLeftTempVal.setOnClickListener(this);
        mRightTempVal=findViewById(R.id.TempRightValue);
        mRightTempVal.setOnClickListener(this);

        mACBtn=findViewById(R.id.air_set_ac);
        mACBtn.setOnTouchListener(this);
        mAutoBtn=findViewById(R.id.air_set_Auto);
        mAutoBtn.setOnTouchListener(this);
        mCycleBtn =findViewById(R.id.air_set_ac_cycle);
        mCycleBtn.setOnTouchListener(this);
        mAddWindLevel=findViewById(R.id.LevelAdd);
        mAddWindLevel.setOnClickListener(this);
        mAddWindLevel.setOnTouchListener(this);
        mDecWindLevel=findViewById(R.id.LevelDec);
        mDecWindLevel.setOnClickListener(this);
        mDecWindLevel.setOnTouchListener(this);
        mWindLevelProgress=findViewById(R.id.progressBar);
        mHorizontalBtn=findViewById(R.id.air_set_horizontal);
        mHorizontalBtn.setOnTouchListener(this);
        mHorizontalDownBtn=findViewById(R.id.air_set_horizontal_down);
        mHorizontalDownBtn.setOnTouchListener(this);
        mDownBtn=findViewById(R.id.air_set_down_btn);
        mDownBtn.setOnTouchListener(this);
        mUpDownBtn=findViewById(R.id.air_set_up_down);
        mUpDownBtn.setOnTouchListener(this);
        mWindModeLeft=findViewById(R.id.wind_mode_left);
        mWindModeLeft.setOnTouchListener(this);
        mWindModeRight=findViewById(R.id.wind_mode_right);
        mWindModeRight.setOnTouchListener(this);
//        mUpBtn =findViewById(R.id.air_set_up);
//        mUpBtn.setOnTouchListener(this);
        
        mOffOn = findViewById(R.id.air_set_offon);
        mOffOn.setOnTouchListener(this);
        mSYNC = findViewById(R.id.air_set_sync);
        mSYNC.setOnTouchListener(this);
        mFront1 = findViewById(R.id.air_set_Front1);
        mFront1.setOnTouchListener(this);
        mRear1 = findViewById(R.id.air_set_Rear1);
        mRear1.setOnTouchListener(this);
        mHeatLeft = findViewById(R.id.air_set_leftseat);
        mHeatLeft.setOnTouchListener(this);
        mHeatRight = findViewById(R.id.air_set_rightseat);
        mHeatRight.setOnTouchListener(this);

        /*Rear
        mRearLayout=findViewById(R.id.RearLayout);
        if (CanApp.getCanBusType()== AutoCanBusType.eCBT_GM_17GL8){
            mRearLayout.setVisibility(View.VISIBLE);
        }

        mRearTitle=findViewById(R.id.RearTitle);
        mRearTitle.setText("Rear");

        mRearAddTemp=findViewById(R.id.TempRearAdd);
        mRearDecTemp=findViewById(R.id.TempRearDec);
        mRearTempVal=findViewById(R.id.TempRearValue);

        mRearAddTemp.setOnClickListener(this);
        mRearAddTemp.setOnTouchListener(this);
        mRearDecTemp.setOnClickListener(this);
        mRearDecTemp.setOnTouchListener(this);

        mRearWindModeAuto=findViewById(R.id.rear_wind_mode_auto);
        mRearDownBtn=findViewById(R.id.rear_down_btn);
        mRearHorizontalBtn=findViewById(R.id.rear_horizontal_btn);
        mRearHorizontalDownBtn=findViewById(R.id.rear_horizontal_down_btn);

        mRearWindModeAuto.setOnClickListener(this);
        mRearDownBtn.setOnClickListener(this);
        mRearHorizontalBtn.setOnClickListener(this);
        mRearHorizontalDownBtn.setOnClickListener(this);

        mRearAddWindLevel=findViewById(R.id.RearLevelAdd);
        mRearDecWindLevel=findViewById(R.id.RearLevelDec);
        mRearWindLevelProgress=findViewById(R.id.RearprogressBar);

        mRearAddWindLevel.setOnClickListener(this);
        mRearDecWindLevel.setOnClickListener(this);
        */
    }

    @Override
    protected void initData(Bundle arguments) {
        mAirData= (CanApp.GetInstance().getAirWindow());
        /*
        if (mAirData != null) {
            mAirData.mCanShowAirWindow = false;
            mAirData.HideMsg();
        }*/
        if (mActivity.getCanService()!=null){
            mRearAirData=(CanbusData_HDF1) mActivity.getCanService().getBaseDecorder().getCanbusData();
            Refresh(CanBaseData.OutdoorTempType, 0x00);
            Refresh(CanBaseData.CanAirType, 0x00);
        }
    }

    @Override
    public void Refresh(int type, int canID) {
//        if (CanBaseData.OutdoorTempType==type){
            if(mAirData == null) return;
            UpdateFront();
            if (CanBaseData.ServiceConnected==type){
            mRearAirData=(CanbusData_HDF1) mActivity.getCanService().getBaseDecorder().getCanbusData();
            Refresh(CanBaseData.OutdoorTempType, 0x00);
            Refresh(CanBaseData.CanAirType, 0x00);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
//        Log.d("LBW"," GM_AirSetFragment onStart");
//        mAirData.mCanShowAirWindow = false;
//        if (mAirData.getShow()) {
//            mAirData.HideMsg();
//        }
    }

    @Override
    public void onStop() {
        super.onStop();
//        Log.d("LBW"," GM_AirSetFragment onStop");
//        mAirData.mCanShowAirWindow = true;
    }


    public void UpdateFront(){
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
        
        if (mAirData.mMaxFront!=0){
            mFront1.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
            mFront1.setBackgroundResource(R.drawable.air_btn_bg);
        }
        if (mAirData.mRear!=0){
            mRear1.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
            mRear1.setBackgroundResource(R.drawable.air_btn_bg);
        }
        
        if (mAirData.mLeftSeat==1){
            mHeatLeft.setImageResource(R.drawable.raise_vvv_heat_left1);
        }
        else if (mAirData.mLeftSeat==2){
            mHeatLeft.setImageResource(R.drawable.raise_vvv_heat_left2);
        }
        else if (mAirData.mLeftSeat==3){
            mHeatLeft.setImageResource(R.drawable.raise_vvv_heat_left3);
        }else{
            mHeatLeft.setImageResource(R.drawable.raise_vvv_heat_left0);
        }

        if (mAirData.mRightSeat==1){
            mHeatRight.setImageResource(R.drawable.raise_vvv_heat_right1);
        }
        else if (mAirData.mRightSeat==2){
            mHeatRight.setImageResource(R.drawable.raise_vvv_heat_right2);
        }
        else if (mAirData.mRightSeat==3){
            mHeatRight.setImageResource(R.drawable.raise_vvv_heat_right3);
        }else{
            mHeatRight.setImageResource(R.drawable.raise_vvv_heat_right0);
        }
        
        mWindLevelProgress.setMax(mAirData.getWindSpeedMax());
        mWindLevelProgress.setProgress(mAirData.mWindSpeed);
        if (mAirData.mLeftTemperature==0x00){
            mLeftTempVal.setText("LO");
        }else if (mAirData.mLeftTemperature==0xFF){
            mLeftTempVal.setText("HI");
        }else if (mAirData.mLeftTemperature==-1) {//无效
            mLeftTempVal.setText("--");
        }else{
                mLeftTempVal.setText(String.format(Locale.ENGLISH,"%.1f°",mAirData.mLeftTemperature));
        }

        if (mAirData.mRightTemperature==0x00){
            mRightTempVal.setText("LO");
        }else if (mAirData.mRightTemperature==0xFF){
            mRightTempVal.setText("HI");
        }else if (mAirData.mRightTemperature==-1) {//无效
            mRightTempVal.setText("--");
        }else{
            mRightTempVal.setText(String.format(Locale.ENGLISH,"%.1f°",mAirData.mRightTemperature));
        }

        if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 0 && mAirData.mUpWind == 0){
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
//            mUpBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
//            mUpBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }else if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
//            mUpBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 1){
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
//            mUpBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }
        
        updateLeftWindMode(mAirData.mUpWind << 2 | mAirData.mParallelWind << 1 | mAirData.mDownWind);
        updateRightWindMode(mAirData.mUpWindRight << 2 | mAirData.mParallelWindRight << 1 | mAirData.mDownWindRight);
        
        
        /*
        switch (mAirData.mDownWind){
            case 0x01://向下
                mHorizontalBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mHorizontalDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mDownBtn.setBackgroundResource(R.drawable.gm_btn_p);
                mUpBtn.setBackgroundResource(R.drawable.gm_btn_n);
                break;
            case 0x02://平行
                mHorizontalBtn.setBackgroundResource(R.drawable.gm_btn_p);
                mHorizontalDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpBtn.setBackgroundResource(R.drawable.gm_btn_n);
                break;
            case 0x03://向下平行
                mHorizontalBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mHorizontalDownBtn.setBackgroundResource(R.drawable.gm_btn_p);
                mUpDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpBtn.setBackgroundResource(R.drawable.gm_btn_n);
                break;
            case 0x04://向上
                mHorizontalBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mHorizontalDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpBtn.setBackgroundResource(R.drawable.gm_btn_p);
                break;
            case 0x06://平行向上
            case 0x07://向上向下平行
                mHorizontalBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mHorizontalDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpBtn.setBackgroundResource(R.drawable.gm_btn_n);
                break;
            case 0x05://向上向下
                mHorizontalBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mHorizontalDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpDownBtn.setBackgroundResource(R.drawable.gm_btn_p);
                mDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpBtn.setBackgroundResource(R.drawable.gm_btn_n);
                break;
            case 0x08://吹前挡风玻璃
                break;
            case 0x0f://自动
                mHorizontalBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mHorizontalDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
                mUpBtn.setBackgroundResource(R.drawable.gm_btn_n);
                break;
        }*/
    }
/*
    public void UpdateRear(){
        if (mRearAirData.mRearTemp==0x00){
            mRearTempVal.setText("LO");
        }else if (mRearAirData.mRearTemp==0x81){
            mRearTempVal.setText("HI");
        }else if (mRearAirData.mRearTemp==0xFF){
            mRearTempVal.setText("--");
        }else{
            mRearTempVal.setText(String.format(Locale.ENGLISH,"%.1f°",mRearAirData.mRearTemp*0.5f));
        }
        mRearWindLevelProgress.setMax(0x06);
        if (mRearAirData.mRearWindLevel==15) {//自动
            mRearWindLevelProgress.setProgress(0x00);
        }else{
            mRearWindLevelProgress.setProgress(mRearAirData.mRearWindLevel);
        }
        if (mRearAirData.mRearWindMode<=0x01){//自动
            mRearWindModeAuto.setBackgroundResource(R.drawable.gm_btn_p);
            mRearDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
            mRearHorizontalBtn.setBackgroundResource(R.drawable.gm_btn_n);
            mRearHorizontalDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
        }else if (mRearAirData.mRearWindMode==0x02){//平行
            mRearWindModeAuto.setBackgroundResource(R.drawable.gm_btn_n);
            mRearDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
            mRearHorizontalBtn.setBackgroundResource(R.drawable.gm_btn_p);
            mRearHorizontalDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
        }else if (mRearAirData.mRearWindMode==0x03){//平行向下
            mRearWindModeAuto.setBackgroundResource(R.drawable.gm_btn_n);
            mRearDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
            mRearHorizontalBtn.setBackgroundResource(R.drawable.gm_btn_n);
            mRearHorizontalDownBtn.setBackgroundResource(R.drawable.gm_btn_p);
        }else if (mRearAirData.mRearWindMode==0x04){//向下
            mRearWindModeAuto.setBackgroundResource(R.drawable.gm_btn_n);
            mRearDownBtn.setBackgroundResource(R.drawable.gm_btn_p);
            mRearHorizontalBtn.setBackgroundResource(R.drawable.gm_btn_n);
            mRearHorizontalDownBtn.setBackgroundResource(R.drawable.gm_btn_n);
        }
    }
*/
    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if(mAirData == null) return false;
        
        if (event.getAction()==MotionEvent.ACTION_DOWN){
            if (v==mLeftAddTemp){
                SendAirCMD(0x0D,0x01);
            }else if (v==mLeftDecTemp){
                SendAirCMD(0x0E,0x01);
            }else if (v==mRightAddTemp){
                SendAirCMD(0x0F, 0x01);
            }else if (v==mRightDecTemp){
                SendAirCMD(0x10, 0x01);
            }else if (v==mACBtn){
                if (mAirData.mAC==mAirData.AC_Type_Level1
                        ||mAirData.mAC==mAirData.AC_Type_Level2
                        ||mAirData.mAC==mAirData.AC_Type_acauto){
                    SendAirCMD(0x02, 0x00);
                }else{
                    SendAirCMD(0x02, 0x01);
                }
            }else if (v==mAutoBtn){
                SendAirCMD(0x04,0x01);
            }else if (v==mCycleBtn){
                SendAirCMD(0x07,0x01);
            }else if (v==mAddWindLevel){
                if(mAirData.mWindSpeed < mAirData.getWindSpeedMax()){
                SendAirCMD(0x19,mAirData.mWindSpeed+1);
                }
            }else if (v==mDecWindLevel){
                if(mAirData.mWindSpeed >0){
                SendAirCMD(0x19,mAirData.mWindSpeed-1);
                }
            }else if (v==mHorizontalBtn){
                SendAirCMD(0x09,0x01);
            }else if (v==mHorizontalDownBtn){
                SendAirCMD(0x18,0x01);
            }else if (v==mDownBtn){
                SendAirCMD(0x0A,0x01);
            }else if (v==mUpDownBtn){
                SendAirCMD(0x17,0x01);
            }else if (v== mUpBtn){
//                SendAirCMD(0x0C);
            }
            else if(v == mOffOn){
                SendAirCMD(0x01, 0x01);
            }else if(v == mSYNC){
                SendAirCMD(0x03, 0x01);
            }else if(v == mFront1){
                SendAirCMD(0x05, 0x01);
            }else if(v == mRear1){
                SendAirCMD(0x06, 0x01);
            }else if(v == mHeatLeft){
                SendAirCMD(0x11, 0x01);
            }else if(v == mHeatRight){
                SendAirCMD(0x12, 0x01);
            }
            else if(v == mWindModeLeft){
                SendAirCMD(0x15, 0x01);
            }
            else if(v == mWindModeRight){
                SendAirCMD(0x24, 0x01);
            }
            
        }else if (event.getAction()==MotionEvent.ACTION_UP || event.getAction()==MotionEvent.ACTION_CANCEL){
            if (v==mLeftAddTemp){
                SendAirCMD(0x0D,0x00);
            }else if (v==mLeftDecTemp){
                SendAirCMD(0x0E,0x00);
            }else if (v==mRightAddTemp){
                SendAirCMD(0x0F, 0x00);
            }else if (v==mRightDecTemp){
                SendAirCMD(0x10, 0x00);
            }else if (v==mACBtn){
                /*
                if (mAirData.mAC==mAirData.AC_Type_Level1
                        ||mAirData.mAC==mAirData.AC_Type_Level2
                        ||mAirData.mAC==mAirData.AC_Type_acauto){
                    SendAirCMD(0x02, 0x00);
                }else{
                    SendAirCMD(0x02, 0x01);
                }
                */
            }else if (v==mAutoBtn){
                SendAirCMD(0x04,0x00);
            }else if (v==mCycleBtn){
                SendAirCMD(0x07,0x00);
            }/*else if (v==mAddWindLevel){
                if(mAirData.mWindSpeed < mAirData.getWindSpeedMax()){
                SendAirCMD(0x19,mAirData.mWindSpeed+1);
                }
            }else if (v==mDecWindLevel){
                if(mAirData.mWindSpeed >0){
                SendAirCMD(0x19,mAirData.mWindSpeed-1);
                }
            }*/else if (v==mHorizontalBtn){
                SendAirCMD(0x09,0x00);
            }else if (v==mHorizontalDownBtn){
                SendAirCMD(0x18,0x00);
            }else if (v==mDownBtn){
                SendAirCMD(0x0A,0x00);
            }else if (v==mUpDownBtn){
                SendAirCMD(0x17,0x00);
            }else if (v== mUpBtn){
//                SendAirCMD(0x0C);
            }
            else if(v == mOffOn){
                SendAirCMD(0x01, 0x00);
            }else if(v == mSYNC){
                SendAirCMD(0x03, 0x00);
            }else if(v == mFront1){
                SendAirCMD(0x05, 0x00);
            }else if(v == mRear1){
                SendAirCMD(0x06, 0x00);
            }else if(v == mHeatLeft){
                SendAirCMD(0x11, 0x00);
            }else if(v == mHeatRight){
                SendAirCMD(0x12, 0x00);
            }
            else if(v == mWindModeLeft){
                SendAirCMD(0x15, 0x00);
            }
            else if(v == mWindModeRight){
                SendAirCMD(0x24, 0x00);
            }
        }
        return false;
    }

    @Override
    public void onClick(View v) {
       
    }

    void SendAirCMD(int cmd, int para){
        byte[] data = new byte[4];
        data[0] = (byte) 0x02;
        data[1] = (byte)0x3D;
        data[2] = (byte) cmd;
        data[3] = (byte) para;
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }//
    
    private void updateLeftWindMode(int nShow){
        int nResID = R.drawable.raise_wind_null;
        switch (nShow) {
        case 0:
            nResID = R.drawable.raise_wind_null;
            break;
        case 1:
            nResID = R.drawable.raise_wind_down;
            break;
        case 2:
            nResID = R.drawable.raise_wind_horizontal;
            break;
        case 3:
            nResID = R.drawable.raise_wind_horizontal_down;
            break;
        case 4:
            nResID = R.drawable.raise_wind_up;
            break;
        case 5:
            nResID = R.drawable.raise_wind_up_down;
            break;
        case 6:
            nResID = R.drawable.raise_wind_up_horizontal;
            break;
        case 7:
            nResID = R.drawable.raise_wind_up_all;
            break;
        case 8:
            nResID = R.drawable.raise_vvv_fornt1;//前窗
            break;
        case 0xf:
            nResID = R.drawable.raise_wind_auto;
            break;
        default:
            break;
        }
            mWindModeLeft.setImageResource(nResID);

    }//end
    
    private void updateRightWindMode(int nShow){
        int nResID = R.drawable.raise_wind_right_null;
        switch (nShow) {
        case 0:
            nResID = R.drawable.raise_wind_right_null;
            break;
        case 1:
            nResID = R.drawable.raise_wind_right_down;
            break;
        case 2:
            nResID = R.drawable.raise_wind_right_horizontal;
            break;
        case 3:
            nResID = R.drawable.raise_wind_horizontal_right_down;
            break;
        case 4:
            nResID = R.drawable.raise_wind_right_up;
            break;
        case 5:
            nResID = R.drawable.raise_wind_up_right_down;
            break;
        case 6:
            nResID = R.drawable.raise_wind_up_right_horizontal;
            break;
        case 7:
            nResID = R.drawable.raise_wind_up_right_all;
            break;
        case 8:
            nResID = R.drawable.raise_vvv_fornt1;//前窗
            break;
        case 0xf:
            nResID = R.drawable.raise_wind_right_auto;
            break;
        default:
            break;
        }
        mWindModeRight.setImageResource(nResID);
    }//end
    
}
