package com.hcn.autocan.oudi.roewe;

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
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class MG_AirSetFragment extends BaseFragment implements View.OnClickListener,View.OnTouchListener{
    CanAirWindow mAirData=null;
    CanbusData_MG mRearAirData=null;
    private ImageButton mLeftAddTemp=null;
    private ImageButton mLeftDecTemp=null;
    private TextView mLeftTempVal=null;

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
    private ImageButton mOffOn = null;
    private ImageButton mFront1 = null;
    private ImageButton mRear1 = null;

    private ImageButton mWindMode = null;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.oudi_roewe_airset_layout;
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
        findViewById(R.id.progressBar).setVisibility(View.GONE);
        mWindLevelProgress=findViewById(R.id.progressBar8);
        mWindLevelProgress.setVisibility(View.VISIBLE);
        mHorizontalBtn=findViewById(R.id.air_set_horizontal);
        mHorizontalBtn.setOnTouchListener(this);
        mHorizontalDownBtn=findViewById(R.id.air_set_horizontal_down);
        mHorizontalDownBtn.setOnTouchListener(this);
        mDownBtn=findViewById(R.id.air_set_down_btn);
        mDownBtn.setOnTouchListener(this);
        mUpDownBtn=findViewById(R.id.air_set_up_down);
        mUpDownBtn.setOnTouchListener(this);
//        mUpBtn =findViewById(R.id.air_set_up);
//        mUpBtn.setOnTouchListener(this);
        
        mWindMode = findViewById(R.id.air_set_wind_mode);
        mWindMode.setOnTouchListener(this);
        
        mOffOn = findViewById(R.id.air_set_offon);
        mOffOn.setOnTouchListener(this);
        mFront1 = findViewById(R.id.air_set_Front1);
        mFront1.setOnTouchListener(this);
        
       // mRear1 = findViewById(R.id.air_set_Rear1);
        //mRear1.setOnClickListener(this);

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
        if (mAirData != null) {
            mAirData.mCanShowAirWindow = false;
            mAirData.HideMsg();
        }
        if (mActivity.getCanService()!=null){
            mRearAirData=(CanbusData_MG) mActivity.getCanService().getBaseDecorder().getCanbusData();
            Refresh(CanBaseData.OutdoorTempType, 0x00);
            Refresh(CanBaseData.CanAirType, 0x00);
        }
    }

    @Override
    public void Refresh(int type, int canID) {
//        if (CanBaseData.OutdoorTempType==type){
            UpdateFront();
            if (CanBaseData.ServiceConnected==type){
            mRearAirData=(CanbusData_MG) mActivity.getCanService().getBaseDecorder().getCanbusData();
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
        
        if (mAirData.mMaxFront!=0){
            mFront1.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
            mFront1.setBackgroundResource(R.drawable.air_btn_bg);
        }
        /*
        if (mAirData.mRear!=0){
        	mRear1.setBackgroundResource(R.drawable.air_btn_bg_select);
        }else{
        	mRear1.setBackgroundResource(R.drawable.air_btn_bg);
        }
        */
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
            if (v==mLeftAddTemp){
            	
            	SendAirCMD(1, 1);
            }else if (v==mLeftDecTemp){
            	
            	SendAirCMD(1,2);
            }else if (v==mACBtn){
            	SendAirCMD(8, 1);
            }else if (v==mAutoBtn){
            	SendAirCMD(9, 1);
            }else if (v==mCycleBtn){
            	SendAirCMD(3,1);
            }else if (v==mAddWindLevel){
                if(mAirData.mWindSpeed < mAirData.getWindSpeedMax()){
                	SendAirCMD(4,1);
                }
            }else if (v==mDecWindLevel){
                if(mAirData.mWindSpeed >0){
                	SendAirCMD(4,2);
                }
            /*}else if (v==mHorizontalBtn){
                SendAirCMD(0x00, 0x00, 1<<5, 0x00);
            }else if (v==mHorizontalDownBtn){
            	SendAirCMD(0x00, 0x00, 2<<5, 0x00);
            }else if (v==mDownBtn){
            	SendAirCMD(0x00, 0x00, 3<<5, 0x00);
            }else if (v==mUpDownBtn){
            	SendAirCMD(0x00, 0x00, 4<<5, 0x00);*/
            }else if(v == mWindMode){
            	SendAirCMD(2, 1);
            }
            else if(v == mOffOn){
            	SendAirCMD(5, 1);
            }else if(v == mFront1){
            	SendAirCMD(6, 1);
            }else if(v == mRear1){
            //	SendAirCMD(7, 1);
            }
            
        }else if (event.getAction()==MotionEvent.ACTION_UP || event.getAction()==MotionEvent.ACTION_CANCEL){
        	if(v != mAddWindLevel && v != mDecWindLevel && v != mLeftAddTemp && v != mLeftDecTemp){
        		SendAirCMD(0, 0);
        	}
        	
        }
        return false;
    }

    @Override
    public void onClick(View v) {
       
    }

    void SendAirCMD(int data0, int data1){
        byte[] data = new byte[7];
        data[0] = (byte) 0x8A;
        data[1] = (byte) 0x02;
        data[2] = (byte) data0;
        data[3] = (byte) data1;
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }//
}
