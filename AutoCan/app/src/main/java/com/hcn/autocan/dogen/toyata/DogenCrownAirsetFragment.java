package com.hcn.autocan.dogen.toyata;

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
import com.hcn.base.CanDataBaseDecorder;

public class DogenCrownAirsetFragment extends BaseFragment implements OnTouchListener{

    CanAirWindow mAirData=null;
    private CanDataBaseDecorder myDecoder;
    private ImageButton mLeftAddTemp=null;
    private ImageButton mLeftDecTemp=null;
    private ImageButton mRightAddTemp=null;
    private ImageButton mRightDecTemp=null;
    private TextView mLeftTempVal=null;
    private TextView mRightTempVal=null;
    
    private ImageButton mACBtn=null;
    private ImageButton mAutoBtn=null;
    private ImageButton mCycleBtn =null;
    private ImageButton mDUAL = null;
    private ImageButton mFront = null;
    private ImageButton mRear = null;
    private ImageButton mPower = null;
    
    private ImageView mShowMode = null;
    private Button mMode = null;
    
    private ImageButton mAddWindLevel=null;
    private ImageButton mDecWindLevel=null;
    private ProgressBar mWindLevelProgress=null;
    
   private ImageButton mFulizi = null;
   private ImageButton mSwing = null;
   private ImageButton mFlower = null;
   private ImageButton mFrontHeat = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        myDecoder= CanApp.GetInstance().getCanService().getBaseDecorder();
        return R.layout.dogen_crown_air;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        mAirData= (CanApp.GetInstance().getAirWindow());
        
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

        mACBtn=findViewById(R.id.dj_crown__ac);
        mACBtn.setOnTouchListener(this);
        mAutoBtn=findViewById(R.id.dj_crown_auto);
        mAutoBtn.setOnTouchListener(this);
        mCycleBtn =findViewById(R.id.btn_dj_cycle);
        mCycleBtn.setOnTouchListener(this);
        mPower = findViewById(R.id.dj_crown__offon);
        mPower.setOnTouchListener(this);
        mDUAL = findViewById(R.id.dj_crown__dual);
        mDUAL.setOnTouchListener(this);
        mFront= findViewById(R.id.dj_crown__front);
        mFront.setOnTouchListener(this);
        mRear = findViewById(R.id.dj_crown__rear);
        mRear.setOnTouchListener(this);
        mMode = findViewById(R.id.btn_dj_mode);
        mMode.setOnTouchListener(this);
        
        mAddWindLevel=findViewById(R.id.LevelAdd);
        mAddWindLevel.setOnTouchListener(this);
        mDecWindLevel=findViewById(R.id.LevelDec);
        mDecWindLevel.setOnTouchListener(this);
        mWindLevelProgress=findViewById(R.id.progressBar);
        mShowMode = findViewById(R.id.btn_dj_show_mode);
        
        mFulizi = findViewById(R.id.dj_crown_fulizi);
        mFulizi.setOnTouchListener(this);
        mSwing = findViewById(R.id.dj_crown_swing);
        mSwing.setOnTouchListener(this);
        mFlower = findViewById(R.id.dj_crown_flower);
        mFlower.setOnTouchListener(this);
        mFrontHeat = findViewById(R.id.dj_crown_front_heat);
        mFrontHeat.setOnTouchListener(this);
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if(hidden){
            myDecoder.setAirSetShow(false);
        }else{
            myDecoder.setAirSetShow(true);
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if(type == DogenToyataCrownCandata.CanAirType){
            mWindLevelProgress.setMax(mAirData.getWindSpeedMax());
            mWindLevelProgress.setProgress(mAirData.mWindSpeed);
            mLeftTempVal.setText(mAirData.mLeftTemperatureStr);
            mRightTempVal.setText(mAirData.mRightTemperatureStr);
            
            if(mAirData.mOpen != 0){
                mPower.setBackgroundResource(R.drawable.air_btn_bg_select);
            }else{
                mPower.setBackgroundResource(R.drawable.air_btn_bg);
            }
            if (mAirData.mAutoMode!=0){
                mAutoBtn.setBackgroundResource(R.drawable.air_btn_bg_select);
            }else{
                mAutoBtn.setBackgroundResource(R.drawable.air_btn_bg);
            }
            if (mAirData.mSync!=0){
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
            
            if (mAirData.mFront_RZC != 0){
                mFrontHeat.setBackgroundResource(R.drawable.air_btn_bg_select);
            }else{
                mFrontHeat.setBackgroundResource(R.drawable.air_btn_bg);
            }
            if (mAirData.mClean != 0){
                mFulizi.setBackgroundResource(R.drawable.air_btn_bg_select);
            }else{
                mFulizi.setBackgroundResource(R.drawable.air_btn_bg);
            }
            if (mAirData.mSwing != 0){
                mSwing.setBackgroundResource(R.drawable.air_btn_bg_select);
            }else{
                mSwing.setBackgroundResource(R.drawable.air_btn_bg);
            }
            if (mAirData.mFlowerClean != 0){
                mFlower.setBackgroundResource(R.drawable.air_btn_bg_select);
            }else{
                mFlower.setBackgroundResource(R.drawable.air_btn_bg);
            }
            
            if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 0 && mAirData.mUpWind == 1){
                mShowMode.setImageResource(R.drawable.raise_wind_up);
            }
            else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
                mShowMode.setImageResource(R.drawable.raise_wind_down);
            }
            else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 1){
                mShowMode.setImageResource(R.drawable.raise_wind_up_down);
            }
            else if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 0 && mAirData.mUpWind == 0){
                mShowMode.setImageResource(R.drawable.raise_wind_horizontal);
            }
            else if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 0 && mAirData.mUpWind == 1){
                mShowMode.setImageResource(R.drawable.raise_wind_up_horizontal);
            }
            else if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
                mShowMode.setImageResource(R.drawable.raise_wind_horizontal_down);
            }
            else if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 1 && mAirData.mUpWind == 1){
                mShowMode.setImageResource(R.drawable.raise_wind_up_all);
            }
            else{
                mShowMode.setImageResource(R.drawable.raise_wind_null);
            }
            
        }
        
    }
    
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        // TODO Auto-generated method stub
        if (event.getAction()==MotionEvent.ACTION_DOWN){
            switch(view.getId()){
                case R.id.dj_crown_auto:
                    handleKey((byte)0x01, (byte)0x01);
                    break;
                case R.id.dj_crown__dual:
                    handleKey((byte)0x02, (byte)0x01);
                    break;
                case R.id.btn_dj_cycle:
                    handleKey((byte)0x03, (byte)0x01);
                    break;
                case R.id.dj_crown__front:
                    handleKey((byte)0x04, (byte)0x01);
                    break;
                case R.id.dj_crown__rear:
                    handleKey((byte)0x05, (byte)0x01);
                    break;
                case R.id.LevelAdd:
                    handleKey((byte)0x06, (byte)0x01);
                    break;
                case R.id.LevelDec:
                    handleKey((byte)0x07, (byte)0x01);
                    break;
                case R.id.dj_crown__ac:
                    handleKey((byte)0x08, (byte)0x01);
                    break;
                case R.id.btn_dj_mode:
                    handleKey((byte)0x09, (byte)0x01);
                    break;
                case R.id.dj_crown__offon:
                    handleKey((byte)0x0A, (byte)0x01);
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
                case R.id.dj_crown_flower:
                    handleKey((byte)0x26, (byte)0x01);
                    break;
                case R.id.dj_crown_fulizi:
                    handleKey((byte)0x27, (byte)0x01);
                    break;
                case R.id.dj_crown_swing:
                    handleKey((byte)0x28, (byte)0x01);
                    break;
                case R.id.dj_crown_front_heat:
                    handleKey((byte)0x29, (byte)0x01);
                    break;
                default:
                    break;
                
            }
        }else if (event.getAction()==MotionEvent.ACTION_UP || event.getAction()==MotionEvent.ACTION_CANCEL){
            switch(view.getId()){
                case R.id.dj_crown_auto:
                    handleKey((byte)0x01, (byte)0x00);
                    break;
                case R.id.dj_crown__dual:
                    handleKey((byte)0x02, (byte)0x00);
                    break;
                case R.id.btn_dj_cycle:
                    handleKey((byte)0x03, (byte)0x00);
                    break;
                case R.id.dj_crown__front:
                    handleKey((byte)0x04, (byte)0x00);
                    break;
                case R.id.dj_crown__rear:
                    handleKey((byte)0x05, (byte)0x00);
                    break;
                case R.id.LevelAdd:
                    handleKey((byte)0x06, (byte)0x00);
                    break;
                case R.id.LevelDec:
                    handleKey((byte)0x07, (byte)0x00);
                    break;
                case R.id.dj_crown__ac:
                    handleKey((byte)0x08, (byte)0x00);
                    break;
                case R.id.btn_dj_mode:
                    handleKey((byte)0x09, (byte)0x00);
                    break;
                case R.id.dj_crown__offon:
                    handleKey((byte)0x0A, (byte)0x00);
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
                case R.id.dj_crown_flower:
                    handleKey((byte)0x26, (byte)0x00);
                    break;
                case R.id.dj_crown_fulizi:
                    handleKey((byte)0x27, (byte)0x00);
                    break;
                case R.id.dj_crown_swing:
                    handleKey((byte)0x28, (byte)0x00);
                    break;
                case R.id.dj_crown_front_heat:
                    handleKey((byte)0x29, (byte)0x00);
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
