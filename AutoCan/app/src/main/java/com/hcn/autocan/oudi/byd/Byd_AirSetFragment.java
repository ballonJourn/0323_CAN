package com.hcn.autocan.oudi.byd;

import java.util.Locale;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class Byd_AirSetFragment extends BaseFragment implements View.OnClickListener,View.OnTouchListener{
    CanAirWindow mAirData=null;
    CanbusData_Byd mRearAirData=null;
    
    private ImageButton mHorizontalBtn=null;
    private ImageButton mHorizontalDownBtn=null;
    private ImageButton mDownBtn=null;
    private ImageButton mUpDownBtn=null;
    
    private ImageButton mOffOn = null;
//    private ImageButton mAirSetMode = null;
    private ImageButton mAutoBtn=null;
    private ImageButton mFront1 = null;
    private ImageButton mCycleBtn =null;
    private ImageButton mACBtn=null;
    private ImageButton mRear = null;
    private ImageButton mAddWindLevel=null;
    private ImageButton mDecWindLevel=null;
    private ImageButton mLeftAddTemp=null;
    private ImageButton mLeftDecTemp=null;
    private TextView mLeftTempVal=null;
    private ProgressBar mWindLevelProgress=null;

    private TextView mRightTempVal = null;
    private ImageButton mRightAddTemp = null;
    private ImageButton mRightDecTemp = null;
    private ImageButton mDual = null;

    private Button Refrigeration;
    @Override
    protected int setLayoutResouceId() {
        return R.layout.oudi_byd_air_layout;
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
//        mHorizontalBtn.setOnTouchListener(this);
        mHorizontalDownBtn=findViewById(R.id.air_set_horizontal_down);
//        mHorizontalDownBtn.setOnTouchListener(this);
        mDownBtn=findViewById(R.id.air_set_down_btn);
//        mDownBtn.setOnTouchListener(this);
        mUpDownBtn=findViewById(R.id.air_set_up_down);
//        mUpDownBtn.setOnTouchListener(this);
//        mUpBtn =findViewById(R.id.air_set_up);
//        mUpBtn.setOnTouchListener(this);
        
        mOffOn = findViewById(R.id.air_set_onoff);
        mOffOn.setOnTouchListener(this);
        mFront1 = findViewById(R.id.air_set_front);
        mFront1.setOnTouchListener(this);
        mRear = findViewById(R.id.air_set_rear);
        mRear.setOnTouchListener(this);
        
        mRightTempVal = findViewById(R.id.TempRightValue);
        mRightAddTemp = findViewById(R.id.TempRightAdd);
        mRightAddTemp.setOnTouchListener(this);
        mRightAddTemp.setOnClickListener(this);
        mRightDecTemp = findViewById(R.id.TempRightDec);
        mRightDecTemp.setOnTouchListener(this);
        mRightDecTemp.setOnClickListener(this);
        
        Refrigeration = findViewById(R.id.air_set_refrigeration);
        Refrigeration.setOnTouchListener(this);
        
        mDual = findViewById(R.id.air_set_dual);
        mDual.setOnTouchListener(this);

    }

    @Override
    protected void initData(Bundle arguments) {
        mAirData= (CanApp.GetInstance().getAirWindow());
        if (mAirData != null) {
            mAirData.mCanShowAirWindow = false;
            mAirData.HideMsg();
        }
        if (mActivity.getCanService()!=null){
            mRearAirData=(CanbusData_Byd) CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
            Refresh(CanBaseData.OutdoorTempType, 0x00);
            Refresh(CanBaseData.CanAirType, 0x00);
        }
    }

    @Override
	public void Refresh(int type, int canID) {
		// if (CanBaseData.OutdoorTempType==type){
		UpdateFront();
		if (CanBaseData.ServiceConnected == type) {
			mRearAirData = (CanbusData_Byd) CanApp.GetInstance().getCanService()
					.getBaseDecorder().getCanbusData();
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

    @Override
    public void onResume() {
    	// TODO Auto-generated method stub
    	super.onResume();
    	mAirData.mCanShowAirWindow = false;
    }
    
    public void UpdateFront(){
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
            mDual.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
        	mDual.setBackgroundResource(R.drawable.air_btn_bg);
        }
        
        if (mAirData.mMaxFront!=0){
            mFront1.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
            mFront1.setBackgroundResource(R.drawable.air_btn_bg);
        }
        
        if(mAirData.mRear != 0){
        	mRear.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
        	mRear.setBackgroundResource(R.drawable.air_btn_bg);
        }
        
        mWindLevelProgress.setMax(mAirData.getWindSpeedMax());
        mWindLevelProgress.setProgress(mAirData.mWindSpeed);
        if (mAirData.mLeftTemperature==0x00){
            mLeftTempVal.setText("LO");
        }else if (mAirData.mLeftTemperature==0x1F){
            mLeftTempVal.setText("HI");
        }else if (mAirData.mLeftTemperature==-1) {//无效
            mLeftTempVal.setText("--");
        }else{
            mLeftTempVal.setText(String.format(Locale.ENGLISH,"%.1f°",mAirData.mLeftTemperature));
        }
        
        if (mAirData.mRightTemperature==0x00){
            mRightTempVal.setText("LO");
        }else if (mAirData.mRightTemperature==0x1F){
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
        
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (event.getAction()==MotionEvent.ACTION_DOWN){
            
            if(v == mOffOn){
            	SendAirCMD(0x01, 1);
            }else if (v==mLeftDecTemp){
            	
            	SendAirCMD(0x02,1);
            }else if (v==mLeftAddTemp){
            	
            	SendAirCMD(0x03, 1);
            }else if(v==mRightDecTemp){
            	SendAirCMD(0x04, 1);
            }else if(v==mRightAddTemp){
            	SendAirCMD(0x05, 1);
            }else if (v==mDecWindLevel){
                if(mAirData.mWindSpeed >0){
                	SendAirCMD(0x09, 1);
                }
            }else if (v==mAddWindLevel){
                if(mAirData.mWindSpeed < mAirData.getWindSpeedMax()){
                	SendAirCMD(0x0A, 1);
                }
            }else if(v==mDual){
            	SendAirCMD(0x10, 1);
            }else if(v == mFront1){
            	SendAirCMD(0x13, 1);
            }else if(v == mRear){
            	SendAirCMD(0x14, 1);
            }else if (v==mAutoBtn){
            	SendAirCMD(0x15, 1);
            }else if(v==Refrigeration){
            	SendAirCMD(0x16, 1);
            }else if (v==mACBtn){
            	SendAirCMD(0x17, 1);
            }else if (v==mCycleBtn){
            	SendAirCMD(0x19, 1);
            }
            
        }else if (event.getAction()==MotionEvent.ACTION_UP || event.getAction()==MotionEvent.ACTION_CANCEL){
        	if(v == mOffOn){
            	SendAirCMD(0x01, 0);
            }else if (v==mLeftDecTemp){
            	
            	SendAirCMD(0x02,0);
            }else if (v==mLeftAddTemp){
            	
            	SendAirCMD(0x03, 0);
            }else if(v==mRightDecTemp){
            	SendAirCMD(0x04, 0);
            }else if(v==mRightAddTemp){
            	SendAirCMD(0x05, 0);
            }else if (v==mDecWindLevel){
                if(mAirData.mWindSpeed >0){
                	SendAirCMD(0x09, 0);
                }
            }else if (v==mAddWindLevel){
                if(mAirData.mWindSpeed < mAirData.getWindSpeedMax()){
                	SendAirCMD(0x0A, 0);
                }
            }else if(v==mDual){
            	SendAirCMD(0x10, 0);
            }else if(v == mFront1){
            	SendAirCMD(0x13, 0);
            }else if(v == mRear){
            	SendAirCMD(0x14, 0);
            }else if (v==mAutoBtn){
            	SendAirCMD(0x15, 0);
            }else if(v==Refrigeration){
            	SendAirCMD(0x16, 0);
            }else if (v==mACBtn){
            	SendAirCMD(0x17, 0);
            }else if (v==mCycleBtn){
            	SendAirCMD(0x19, 0);
            }
        	
        }
        return false;
    }

    @Override
    public void onClick(View v) {
       
    }

    void SendAirCMD(int data0, int data1){
        byte[] data = new byte[4];
        data[0] = (byte) 0xe0;
        data[1] = (byte) 0x02;
        data[2] = (byte) data0;
        data[3] = (byte) data1;
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }//
}
