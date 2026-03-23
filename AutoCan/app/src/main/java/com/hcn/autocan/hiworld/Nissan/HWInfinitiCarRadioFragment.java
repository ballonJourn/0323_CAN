package com.hcn.autocan.hiworld.Nissan;

import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class HWInfinitiCarRadioFragment extends BaseFragment{

    HW_Nissan_INFINITICanData mCanbusData = null;
    
    TextView  tvBand,tvCurFreq, tvPreset;

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.hw_infiniti_car_radio;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        tvBand = (TextView)findViewById(R.id.hw_infiniti_radio_band);
        tvCurFreq = (TextView)findViewById(R.id.hw_infiniti_cur_freq);
        tvPreset = (TextView)findViewById(R.id.hw_infiniti_radio_preset);
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (HW_Nissan_INFINITICanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        if(mCanbusData != null) {
            updateUI();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if(type == CanBaseData.CanRadioUI){
            if(mActivity.getCanService() != null){
                mCanbusData = (HW_Nissan_INFINITICanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
            }
            updateUI();
        }
    }

    private void updateUI(){
         if(mCanbusData.mBand == 4) {
             tvBand.setText("AM");
         }else if(mCanbusData.mBand == 1) {
             tvBand.setText("FM");
         }else {
             tvBand.setText("--");
         }

         if(mCanbusData.mBand == 1){
             tvCurFreq.setText(String.format("%.1f ",mCanbusData.mCurFreq *0.1f) + "MHZ");
         }else if(mCanbusData.mBand == 4){
             tvCurFreq.setText(mCanbusData.mCurFreq + "KHZ");
         }

        tvPreset.setText(mCanbusData.mPreset + "");
    }

}
