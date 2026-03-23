package com.hcn.autocan.oudi.honda;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class OudiHondaMediaFrag extends BaseFragment implements OnTouchListener{

    TextView mMediaState, mTunerBand, mTunerPreset, mTunerFreq,
                    cd1, cd2, cd3, cd4, cd5, cd6,
                    mCurrentCD, mCurrentSong, mCurrentTime, mCDState = null;
    
    LinearLayout layoutFM, layoutCD = null;
    
    Button tunerNext, tunerPre, cdNext, cdPre = null;
    
    OudiHondaCanData mCanbusData = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.oudi_honda_media;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (OudiHondaCanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        
        mMediaState = findViewById(R.id.tv_media_state);
        
        mTunerBand = findViewById(R.id.oudi_band);
        mTunerFreq = findViewById(R.id.tv_freq);
        mTunerPreset = findViewById(R.id.tv_preset);
        
        cd1 = findViewById(R.id.cd1);
        cd2 = findViewById(R.id.cd2);
        cd3 = findViewById(R.id.cd3);
        cd4 = findViewById(R.id.cd4);
        cd5 = findViewById(R.id.cd5);
        cd6 = findViewById(R.id.cd6);
        mCurrentCD = findViewById(R.id.tv_currentCD);
        mCurrentSong = findViewById(R.id.tv_currentSong);
        mCurrentTime = findViewById(R.id.tv_current_time);
        mCDState = findViewById(R.id.tv_state);
        
        layoutFM = findViewById(R.id.layout_FM);
        layoutCD = findViewById(R.id.layout_CD);
        
        tunerPre = findViewById(R.id.tuner_Prev);
        tunerPre.setOnTouchListener(this);
        tunerNext = findViewById(R.id.tuner_Next);
        tunerNext.setOnTouchListener(this);
        cdPre = findViewById(R.id.cd_Prev);
        cdPre.setOnTouchListener(this);
        cdNext = findViewById(R.id.cd_Next);
        cdNext.setOnTouchListener(this);
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if(type == CanBaseData.CanSetUIType1){
            updateUI();
        }
    }


    
    
    
    
    private void updateUI(){
        if(mCanbusData.mMediaState == 1){//tuner
            mMediaState.setText(getString(R.string.oudi_tuner));
            layoutCD.setVisibility(View.GONE);
            layoutFM.setVisibility(View.VISIBLE);
        }
        else if(mCanbusData.mMediaState == 2)//cd
        {
            mMediaState.setText("CD");
            layoutCD.setVisibility(View.VISIBLE);
            layoutFM.setVisibility(View.GONE);
        }
        else if(mCanbusData.mMediaState == 0){
            mMediaState.setText(getString(R.string.oudi_off_navi));
            layoutCD.setVisibility(View.GONE);
            layoutFM.setVisibility(View.GONE);
        }
        else if(mCanbusData.mMediaState == 3){
            mMediaState.setText(getString(R.string.oudi__aux_navi));
            layoutCD.setVisibility(View.GONE);
            layoutFM.setVisibility(View.GONE);
        }
        
        if(mCanbusData.mTunerBand == 0)
            mTunerBand.setText("FM1");
        else if(mCanbusData.mTunerBand == 1)
            mTunerBand.setText("FM2");
        else if(mCanbusData.mTunerBand == 3)
            mTunerBand.setText("AM");
        
        mTunerPreset.setText(""+mCanbusData.mPresetNum);
        
        if(mCanbusData.mTunerBand == 3){
            mTunerFreq.setText(mCanbusData.mCurrentFreq+"KHZ");
        }else{
            mTunerFreq.setText( String.format("%.2f", (mCanbusData.mCurrentFreq * 0.01f)) + "MHZ");
        }
        
        cd1.setText(getString(R.string.oudi_disk) + "1: " + ( mCanbusData.mCD1 == 0 ? getString(R.string.oudi_none) :  getString(R.string.oudi_has) ) );
        cd2.setText(getString(R.string.oudi_disk) + "2: " + ( mCanbusData.mCD2 == 0 ? getString(R.string.oudi_none) :  getString(R.string.oudi_has) ) );
        cd3.setText(getString(R.string.oudi_disk) + "3: " + ( mCanbusData.mCD3 == 0 ? getString(R.string.oudi_none) :  getString(R.string.oudi_has) ) );
        cd4.setText(getString(R.string.oudi_disk) + "4: " + ( mCanbusData.mCD4 == 0 ? getString(R.string.oudi_none) :  getString(R.string.oudi_has) ) );
        cd5.setText(getString(R.string.oudi_disk) + "5: " + ( mCanbusData.mCD5 == 0 ? getString(R.string.oudi_none) :  getString(R.string.oudi_has) ) );
        cd6.setText(getString(R.string.oudi_disk) + "6: " + ( mCanbusData.mCD6 == 0 ? getString(R.string.oudi_none) :  getString(R.string.oudi_has) ) );
        
        mCurrentCD.setText(getString(R.string.oudi_current_cd) + mCanbusData.mCurrentCD);
        mCurrentSong.setText(getString(R.string.oudi_current_song) + mCanbusData.mCurrentSong);
        if(mCanbusData.mCDState == 0)
            mCDState.setText(getString(R.string.oudi_current_state) + "LOAD");
        else if(mCanbusData.mCDState == 1)
            mCDState.setText(getString(R.string.oudi_current_state) + "READ");
        else if(mCanbusData.mCDState == 2)
            mCDState.setText(getString(R.string.oudi_current_state) + "EJECT");
        else if(mCanbusData.mCDState == 3)
            mCDState.setText(getString(R.string.oudi_current_state) + "READ");
        else if(mCanbusData.mCDState == 4)
            mCDState.setText(getString(R.string.oudi_current_state) + "CHECK DISC");
        else if(mCanbusData.mCDState == 5)
            mCDState.setText(getString(R.string.oudi_current_state) + "BUSY");
        else if(mCanbusData.mCDState == 6)
            mCDState.setText(getString(R.string.oudi_current_state) + "OK");
        
        mCurrentTime.setText(mCanbusData.mCurrentMin + ":"+mCanbusData.mCurrentSecond);
        
    }

    @Override
    public boolean onTouch(View arg0, MotionEvent event) {
        // TODO Auto-generated method stub
        if(event.getAction()==MotionEvent.ACTION_DOWN){
            switch(arg0.getId()){
                case R.id.tuner_Next:
                    sendCmd(0x01, 0x01);
                    break;
                case R.id.tuner_Prev:
                    sendCmd(0x02, 0x01);
                    break;
                case R.id.cd_Next:
                    sendCmd(0x03, 0x01);
                    break;
                case R.id.cd_Prev:
                    sendCmd(0x04, 0x01);
                    break;
                    
            }
        }else if(event.getAction()==MotionEvent.ACTION_UP || event.getAction()==MotionEvent.ACTION_CANCEL){
            switch(arg0.getId()){
                case R.id.tuner_Next:
                    sendCmd(0x01, 0x00);
                    break;
                case R.id.tuner_Prev:
                    sendCmd(0x02, 0x00);
                    break;
                case R.id.cd_Next:
                    sendCmd(0x03, 0x00);
                    break;
                case R.id.cd_Prev:
                    sendCmd(0x04, 0x00);
                    break;
                    
            }
        }
        return false;
    }
    
    private void sendCmd(int key, int param){
        byte[] data = new byte[4];
        data[0] = (byte) 0x91;
        data[1] = (byte) 0x02;
        data[2] = (byte) key;
        data[3] = (byte) param;
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }

}
