package com.hcn.autocan.XBS.Nissan;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class XBSNissanCarRadioFragment extends BaseFragment{

    XBSNissanCanData mCanbusData = null;
    
    TextView tvBand, tvCurFreq, tvPreset, tvST, tvRDS, tvState, tvSCANE, tvText1, tvText2 = null;
    LinearLayout layoutText1, layoutText2 = null;
    TextView tvTextRds, tvTextScane = null;
    TextView tvTextState = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.xbs_car_radio;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        tvBand = findViewById(R.id.xbs_radio_band);
        tvCurFreq = findViewById(R.id.xbs_cur_freq);
        tvPreset = findViewById(R.id.xbs_radio_preset);
        tvST = findViewById(R.id.xbs_radio_st);
        tvRDS = findViewById(R.id.xbs_radio_rds);
        tvState = findViewById(R.id.xbs_radio_state);
        tvSCANE = findViewById(R.id.xbs_radio_scane);
        tvText1 = findViewById(R.id.xbs_radio_text1);
        tvText2 = findViewById(R.id.xbs_radio_text2);
        
        tvTextRds = findViewById(R.id.xbs_rds_text);
        tvTextScane = findViewById(R.id.xbs_rds_scane);
        layoutText1 = findViewById(R.id.xbs_ll_text1);
        layoutText2 = findViewById(R.id.xbs_ll_text2);
        
        tvTextState = findViewById(R.id.xbs_textview_radio_state);
        if(tvTextState != null){
            tvTextState.setText(getString(R.string.xbs_radio_AutoP));
        }

        if(mActivity.getCanService() != null){
            mCanbusData = (XBSNissanCanData) CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
        }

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
        if(mCanbusData==null){
            return;
        }
        if(mCanbusData.mBand == 0)
            tvBand.setText("--");
        else if(mCanbusData.mBand == 1)
            tvBand.setText("AM");
        else if(mCanbusData.mBand == 2)
            tvBand.setText("AMAP");
        else if(mCanbusData.mBand == 3)
            tvBand.setText("FM1");
        else if(mCanbusData.mBand == 4)
            tvBand.setText("FM2");
        else if(mCanbusData.mBand == 5)
            tvBand.setText("FMAP");
        
        if(mCanbusData.mCurFreq > 0){
            if(mCanbusData.mBand >=3 && mCanbusData.mBand <=5){
                tvCurFreq.setText( String.format("%.1f", ((double)(mCanbusData.mCurFreq - 1)*0.05d + 87.5d) ) );
            }
            else if(mCanbusData.mBand ==1 || mCanbusData.mBand ==2){
                tvCurFreq.setText( String.format("%d", ((mCanbusData.mCurFreq - 1)*9 + 531) ) );
            }
        }
        
        tvPreset.setText(" "+mCanbusData.mPreset);
        
        if( mCanbusData.mST == 1)
            tvST.setText("ST on");
        else
            tvST.setText("ST off");
        
        if(mCanbusData.mAutoP == 1)
            tvState.setText("Auto.P ON");
        else
            tvState.setText("Auto.P OFF");
        
        if(mCanbusData.mRDS == 1)
            tvRDS.setText("RDS ON");
        else
            tvRDS.setText("RDS OFF");
        
        if(mCanbusData.mSCANE == 1)
            tvSCANE.setText("SCANE ON");
        else
            tvSCANE.setText("SCANE OFF");
            
        
        tvText1.setText(mCanbusData.radioText1);
        tvText2.setText(mCanbusData.radioText2);

        
        
    }
    
}
