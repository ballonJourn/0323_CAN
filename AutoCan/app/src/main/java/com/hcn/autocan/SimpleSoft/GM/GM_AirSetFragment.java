package com.hcn.autocan.SimpleSoft.GM;

import java.util.Locale;

import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class GM_AirSetFragment extends BaseFragment implements View.OnClickListener,View.OnTouchListener{
    CanAirWindow mAirData=null;
    CanbusData_GM mRearAirData=null;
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

    //Rear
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


    @Override
    protected int setLayoutResouceId() {
        return R.layout.gm_air_set;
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
        mACBtn.setOnClickListener(this);
        mAutoBtn=findViewById(R.id.air_set_Auto);
        mAutoBtn.setOnClickListener(this);
        mCycleBtn =findViewById(R.id.air_set_ac_cycle);
        mCycleBtn.setOnClickListener(this);
        mAddWindLevel=findViewById(R.id.LevelAdd);
        mAddWindLevel.setOnClickListener(this);
        mAddWindLevel.setOnTouchListener(this);
        mDecWindLevel=findViewById(R.id.LevelDec);
        mDecWindLevel.setOnClickListener(this);
        mDecWindLevel.setOnTouchListener(this);
        mWindLevelProgress=findViewById(R.id.progressBar);
        mHorizontalBtn=findViewById(R.id.air_set_horizontal);
        mHorizontalBtn.setOnClickListener(this);
        mHorizontalDownBtn=findViewById(R.id.air_set_horizontal_down);
        mHorizontalDownBtn.setOnClickListener(this);
        mDownBtn=findViewById(R.id.air_set_down_btn);
        mDownBtn.setOnClickListener(this);
        mUpDownBtn=findViewById(R.id.air_set_up_down);
        mUpDownBtn.setOnClickListener(this);
        mUpBtn =findViewById(R.id.air_set_up);
        mUpBtn.setOnClickListener(this);

        //Rear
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
    }

    @Override
    protected void initData(Bundle arguments) {
        mAirData= (CanApp.GetInstance().getAirWindow());
        if (mAirData != null) {
            mAirData.mCanShowAirWindow = false;
            mAirData.HideMsg();
        }
        if (mActivity.getCanService()!=null){
            mRearAirData=(CanbusData_GM) mActivity.getCanService().getBaseDecorder().getCanbusData();
            Refresh(CanBaseData.OutdoorTempType, 0x00);
            Refresh(CanBaseData.CanAirType, 0x00);
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if (CanBaseData.OutdoorTempType==type){
            UpdateFront();
        }else if (CanBaseData.CanAirType==type){//后区空调
            UpdateRear();
        }else if (CanBaseData.ServiceConnected==type){
            mRearAirData=(CanbusData_GM) mActivity.getCanService().getBaseDecorder().getCanbusData();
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
        if (mAirData.mAC==mAirData.AC_Type_Level1){
            mACBtn.setImageResource(R.drawable.gm_ac_on_n);
        }
        else if (mAirData.mAC==mAirData.AC_Type_Level2){
            mACBtn.setImageResource(R.drawable.gm_ac_on_n);
        }
        else if (mAirData.mAC==mAirData.AC_Type_acauto){
            mACBtn.setImageResource(R.drawable.gm_ac_auto_n);
        }else{
            mACBtn.setImageResource(R.drawable.gm_ac_off_n);
        }
        if (mAirData.mAutoSmall!=0){
            mAutoBtn.setBackgroundResource(R.drawable.gm_btn_p);
        }else{
            mAutoBtn.setBackgroundResource(R.drawable.gm_btn_n);
        }
        if (mAirData.mCycle==0){
            mCycleBtn.setImageResource(R.drawable.raise_cycle_out);
            mCycleBtn.setBackgroundResource(R.drawable.gm_btn_p);
        }else{
            mCycleBtn.setImageResource(R.drawable.raise_cycle_in);
            mCycleBtn.setBackgroundResource(R.drawable.gm_btn_p);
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
                mLeftTempVal.setText(String.format(Locale.ENGLISH,"%.1f ℃",mAirData.mLeftTemperature));
        }

        if (mAirData.mRightTemperature==0x00){
            mRightTempVal.setText("LO");
        }else if (mAirData.mRightTemperature==0xFF){
            mRightTempVal.setText("HI");
        }else if (mAirData.mRightTemperature==-1) {//无效
            mRightTempVal.setText("--");
        }else{
            mRightTempVal.setText(String.format(Locale.ENGLISH,"%.1f ℃",mAirData.mRightTemperature));
        }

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
        }
    }

    public void UpdateRear(){
        if (mRearAirData.mRearTemp==0x00){
            mRearTempVal.setText("LO");
        }else if (mRearAirData.mRearTemp==0x81){
            mRearTempVal.setText("HI");
        }else if (mRearAirData.mRearTemp==0xFF){
            mRearTempVal.setText("--");
        }else{
            mRearTempVal.setText(String.format(Locale.ENGLISH,"%.1f ℃",mRearAirData.mRearTemp*0.5f));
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

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (event.getAction()==MotionEvent.ACTION_DOWN){
            v.setBackgroundResource(R.drawable.gm_btn_p);
        }else if (event.getAction()==MotionEvent.ACTION_UP || event.getAction()==MotionEvent.ACTION_CANCEL){
            v.setBackgroundResource(R.drawable.gm_btn_n);
        }
        return false;
    }

    @Override
    public void onClick(View v) {
        if (v==mLeftAddTemp){
            SendAirCMD(0x04);
        }else if (v==mLeftDecTemp){
            SendAirCMD(0x05);
        }else if (v==mRightAddTemp){
            SendAirCMD(0x14);
        }else if (v==mRightDecTemp){
            SendAirCMD(0x15);
        }else if (v==mACBtn){
            SendAirCMD(0x01);
        }else if (v==mAutoBtn){
            SendAirCMD(0x02);
        }else if (v==mCycleBtn){
            SendAirCMD(0x03);
        }else if (v==mAddWindLevel){
            SendAirCMD(0x06);
        }else if (v==mDecWindLevel){
            SendAirCMD(0x07);
        }else if (v==mHorizontalBtn){
            SendAirCMD(0x08);
        }else if (v==mHorizontalDownBtn){
            SendAirCMD(0x09);
        }else if (v==mDownBtn){
            SendAirCMD(0x0B);
        }else if (v==mUpDownBtn){
            SendAirCMD(0x0A);
        }else if (v== mUpBtn){
            SendAirCMD(0x0C);
        }else if (v== mRearAddTemp){
            SendAirCMD(0x61);
        }else if (v== mRearDecTemp){
            SendAirCMD(0x62);
        }else if (v== mRearAddWindLevel){
            SendAirCMD(0x63);
        }else if (v== mRearDecWindLevel){
            SendAirCMD(0x64);
        }else if (v== mRearDownBtn){
            SendAirCMD(0x67);
        }else if (v== mRearHorizontalBtn){
            SendAirCMD(0x65);
        }else if (v== mRearHorizontalDownBtn){
            SendAirCMD(0x66);
        }else if (v== mRearWindModeAuto){
            SendAirCMD(0x68);
        }
    }

    void SendAirCMD(int cmd){
        byte[] data = new byte[4];
        data[0] = (byte) 0x82;
        data[1] = 0x02;
        data[2] = 0x07;
        data[3] = (byte) cmd;
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
        data[3] = 0x00;//按键抬起
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }
}
