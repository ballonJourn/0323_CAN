package com.hcn.autocan.hiworld.Roewe;

import java.util.Locale;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class Roewe_AirSetFragment extends BaseFragment implements View.OnClickListener,View.OnTouchListener{
    CanAirWindow mAirData=null;
    CanbusData_Roewe mRearAirData=null;
    private ImageButton mLeftAddTemp=null;
    private ImageButton mLeftDecTemp=null;
//    private ImageButton mRightAddTemp=null;
//    private ImageButton mRightDecTemp=null;
    private TextView mLeftTempVal=null;
//    private TextView mRightTempVal=null;

    private ImageButton mACBtn=null;
//    private ImageButton mAutoBtn=null;
    private ImageButton mCycleBtn =null;
    private ImageButton mAddWindLevel=null;
    private ImageButton mDecWindLevel=null;
    private ProgressBar mWindLevelProgress=null;
    
    private ImageButton mDownBtn=null;
    private ImageButton mHorizontalBtn=null;
    private ImageButton mHorizontalDownBtn=null;
    private ImageButton mUpDownBtn=null;
    
    private ImageButton mOffOn = null;
//    private ImageButton mSYNC = null;
    private ImageButton mFront1 = null;
    private ImageButton mRear1 = null;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.roewe_air_set;
    }

    @Override
    protected void initView() {
        mLeftAddTemp=findViewById(R.id.TempLeftAdd);
        mLeftAddTemp.setOnTouchListener(this);
        mLeftAddTemp.setOnClickListener(this);
        mLeftDecTemp=findViewById(R.id.TempLeftDec);
        mLeftDecTemp.setOnTouchListener(this);
        mLeftDecTemp.setOnClickListener(this);
        mLeftTempVal=findViewById(R.id.TempLeftValue);
        mLeftTempVal.setOnClickListener(this);
//        mRightTempVal=findViewById(R.id.TempRightValue);
//        mRightTempVal.setOnClickListener(this);

        mACBtn=findViewById(R.id.air_set_ac);
        mACBtn.setOnTouchListener(this);
        mCycleBtn =findViewById(R.id.air_set_ac_cycle);
        mCycleBtn.setOnTouchListener(this);
        mAddWindLevel=findViewById(R.id.LevelAdd);
        mAddWindLevel.setOnClickListener(this);
        mAddWindLevel.setOnTouchListener(this);
        mDecWindLevel=findViewById(R.id.LevelDec);
        mDecWindLevel.setOnClickListener(this);
        mDecWindLevel.setOnTouchListener(this);
        ProgressBar p6 = findViewById(R.id.progressBar6);
        ProgressBar p7 = findViewById(R.id.progressBar7);
        ProgressBar p8 = findViewById(R.id.progressBar8);
        
        
        mHorizontalBtn=findViewById(R.id.air_set_horizontal);
        mHorizontalBtn.setOnTouchListener(this);
        mDownBtn=findViewById(R.id.air_set_down_btn);
        mDownBtn.setOnTouchListener(this);
        mHorizontalDownBtn=findViewById(R.id.air_set_horizontal_down);
        mHorizontalDownBtn.setOnTouchListener(this);
//        mUpBtn =findViewById(R.id.air_set_wind_mode_win);
//        mUpBtn.setOnTouchListener(this);
        
        mUpDownBtn=findViewById(R.id.air_set_up_down);
        mUpDownBtn.setOnTouchListener(this);
        
//        mUpHorizontal = findViewById(R.id.air_set_wind_mode_win_horizontal);
//        mUpHorizontal.setOnTouchListener(this);
        
//        mUpDownHorizontal = findViewById(R.id.air_set_wind_mode_win_horizontal_foot);
//        mUpDownHorizontal.setOnTouchListener(this);
        
        mOffOn = findViewById(R.id.air_set_offon);
        mOffOn.setOnTouchListener(this);
//        mSYNC = findViewById(R.id.air_set_sync);
//        mSYNC.setOnTouchListener(this);
        mFront1 = findViewById(R.id.air_set_Front1);
        mFront1.setOnTouchListener(this);
        mRear1 = findViewById(R.id.air_set_Rear1);
        mRear1.setOnTouchListener(this);

        //mAddWindLevel.setBackgroundResource(R.drawable.air_btn_n);
        //mDecWindLevel.setBackgroundResource(R.drawable.air_btn_n);
        //mCycleBtn.setBackgroundResource(R.drawable.air_btn_n);
        
        if(CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_RX5
				|| CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_6_16_18){
        	mWindLevelProgress = p6;
        	p7.setVisibility(View.GONE);
        	p8.setVisibility(View.GONE);
        	p6.setVisibility(View.VISIBLE);
		}else{
			mWindLevelProgress = p8;
			p7.setVisibility(View.GONE);
        	p8.setVisibility(View.VISIBLE);
        	p6.setVisibility(View.GONE);
		}
        
    }

    @Override
    protected void initData(Bundle arguments) {
        mAirData= (CanApp.GetInstance().getAirWindow());
        if (mAirData != null) {
            mAirData.mCanShowAirWindow = false;
            mAirData.HideMsg();
        }
        if (mActivity.getCanService()!=null){
            mRearAirData=(CanbusData_Roewe) mActivity.getCanService().getBaseDecorder().getCanbusData();
            Refresh(CanBaseData.OutdoorTempType, 0x00);
            Refresh(CanBaseData.CanAirType, 0x00);
        }
    }

    @Override
    public void Refresh(int type, int canID) {
//        if (CanBaseData.OutdoorTempType==type){
            UpdateFront();
            if (CanBaseData.ServiceConnected==type){
            mRearAirData=(CanbusData_Roewe) mActivity.getCanService().getBaseDecorder().getCanbusData();
            Refresh(CanBaseData.OutdoorTempType, 0x00);
            Refresh(CanBaseData.CanAirType, 0x00);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d("LBW"," GM_AirSetFragment onStart");
        mAirData.mCanShowAirWindow = false;
        if (mAirData.getShow()) {
            mAirData.HideMsg();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d("LBW"," GM_AirSetFragment onStop");
        mAirData.mCanShowAirWindow = true;
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        Log.d("LBW"," onHiddenChanged "+hidden);
        if (hidden){
            mAirData.mCanShowAirWindow = true;
        }else{
            mAirData.mCanShowAirWindow = false;
            if (mAirData.getShow()) {
                mAirData.HideMsg();
            }
        }
    }

    public void UpdateFront(){
        if (mAirData.mAC == 0){
            mACBtn.setBackgroundResource(R.drawable.air_btn_n);
        }else{
        	mACBtn.setBackgroundResource(R.drawable.air_btn_p);
        }
        
        
        if (mAirData.mCycle==0){
            mCycleBtn.setImageResource(R.drawable.raise_cycle_out);
            //mCycleBtn.setBackgroundResource(R.drawable.air_btn_n);
        }else{
            mCycleBtn.setImageResource(R.drawable.raise_cycle_in);
           // mCycleBtn.setBackgroundResource(R.drawable.air_btn_n);
        }
        
        if (mAirData.mOpen!=0){
            mOffOn.setBackgroundResource(R.drawable.air_btn_p);
        }else{
            mOffOn.setBackgroundResource(R.drawable.air_btn_n);
        }

        /*if (mAirData.mDual!=0){
            mSYNC.setBackgroundResource(R.drawable.air_btn_p);
        }else{
            mSYNC.setBackgroundResource(R.drawable.air_btn_n);
        }*/
        
        if (mAirData.mMaxFront!=0){
            mFront1.setBackgroundResource(R.drawable.air_btn_p);
        }else{
            mFront1.setBackgroundResource(R.drawable.air_btn_n);
        }
        if (mAirData.mRear!=0){
            mRear1.setBackgroundResource(R.drawable.air_btn_p);
        }else{
            mRear1.setBackgroundResource(R.drawable.air_btn_n);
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

        /*if (mAirData.mRightTemperature==0x00){
            mRightTempVal.setText("LO");
        }else if (mAirData.mRightTemperature==0xFF){
            mRightTempVal.setText("HI");
        }else if (mAirData.mRightTemperature==-1) {//无效
            mRightTempVal.setText("--");
        }else{
            mRightTempVal.setText(String.format(Locale.ENGLISH,"%.1f°",mAirData.mRightTemperature));
        }*/

        if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 0 && mAirData.mUpWind == 0){
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_p);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_n);
        }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
        	mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_n);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_p);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_n);
        }else if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
        	mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_n);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_p);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_n);
        }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 1){
        	mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_n);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mUpDownBtn.setBackgroundResource(R.drawable.air_btn_p);
        }
        
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (event.getAction()==MotionEvent.ACTION_DOWN){

            if(v == mOffOn){
                v.setBackgroundResource(R.drawable.air_btn_p);
                SendAirCMD(0x01, 0x01);
            }else if (v==mACBtn){
                v.setBackgroundResource(R.drawable.air_btn_p);
               SendAirCMD(0x02, 0x01);
            }else if(v == mFront1){
                v.setBackgroundResource(R.drawable.air_btn_p);
                SendAirCMD(0x05, 0x01);
            }else if(v == mRear1){
                v.setBackgroundResource(R.drawable.air_btn_p);
                SendAirCMD(0x06, 0x01);
            }else if (v==mCycleBtn){
                SendAirCMD(0x07,0x01);
            }else if (v==mHorizontalBtn){
                v.setBackgroundResource(R.drawable.air_btn_p);
                SendAirCMD(0x09,0x01);
            }else if (v==mDownBtn){
                v.setBackgroundResource(R.drawable.air_btn_p);
                SendAirCMD(0x0A,0x01);
            }else if (v==mAddWindLevel){
                if(mAirData.mWindSpeed < mAirData.getWindSpeedMax()){
                SendAirCMD(0x0B,0x01);
                }
            }else if (v==mDecWindLevel){
                if(mAirData.mWindSpeed >0){
                SendAirCMD(0x0C,0x01);
                }
            }else if (v==mLeftAddTemp){
                v.setBackgroundResource(R.drawable.air_btn_p);
            	if(mAirData.mLeftTemperature != 0xFF)
                    SendAirCMD(0x0D,0x01);
            }else if (v==mLeftDecTemp){
                v.setBackgroundResource(R.drawable.air_btn_p);
            	if(mAirData.mLeftTemperature != 0x00)
                    SendAirCMD(0x0E,0x01);
            }else if (v==mHorizontalDownBtn){
                v.setBackgroundResource(R.drawable.air_btn_p);
                SendAirCMD(0x1B,0x01);
            }else if (v==mUpDownBtn){
                v.setBackgroundResource(R.drawable.air_btn_p);
                SendAirCMD(0x1C,0x01);
            }
            
        }else if (event.getAction()==MotionEvent.ACTION_UP || event.getAction()==MotionEvent.ACTION_CANCEL){
            
            if(v == mOffOn){
                v.setBackgroundResource(R.drawable.air_btn_n);
                SendAirCMD(0x01, 0x00);
            }else if (v==mACBtn){
                v.setBackgroundResource(R.drawable.air_btn_n);
                SendAirCMD(0x02, 0x00);
            }else if(v == mFront1){
                v.setBackgroundResource(R.drawable.air_btn_n);
                SendAirCMD(0x05, 0x00);
            }else if(v == mRear1){
                v.setBackgroundResource(R.drawable.air_btn_n);
                SendAirCMD(0x06, 0x00);
            }else if (v==mCycleBtn){
                SendAirCMD(0x07,0x00);
            }else if (v==mHorizontalBtn){
                v.setBackgroundResource(R.drawable.air_btn_n);
                SendAirCMD(0x09,0x00);
            }else if (v==mDownBtn){
                v.setBackgroundResource(R.drawable.air_btn_n);
                SendAirCMD(0x0A,0x00);
            }else if (v==mAddWindLevel){
                if(mAirData.mWindSpeed < mAirData.getWindSpeedMax()){
                SendAirCMD(0x0B,0x00);
                }
            }else if (v==mDecWindLevel){
                if(mAirData.mWindSpeed >0){
                SendAirCMD(0x0C,0x00);
                }
            }else if (v==mLeftAddTemp){
            	if(mAirData.mLeftTemperature != 0xFF)
            		SendAirCMD(0x0D,0x00);
            }else if (v==mLeftDecTemp){
            	if(mAirData.mLeftTemperature != 0x00)
                    SendAirCMD(0x0E,0x00);
            }else if (v==mHorizontalDownBtn){
                v.setBackgroundResource(R.drawable.air_btn_n);
                SendAirCMD(0x1B,0x00);
            }else if (v==mUpDownBtn){
                v.setBackgroundResource(R.drawable.air_btn_n);
                SendAirCMD(0x1C,0x00);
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
}
