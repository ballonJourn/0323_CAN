package com.hcn.autocan.XBS.Honda;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class XBSHondaCarRadioFragment extends BaseFragment{

    XBSHondaYage8CanData mCanbusData = null;
    
    TextView tvBand, tvFreq, tvPreset, tvST, tvRDS, tvState, tvSCANE, tvText1, tvText2 = null;
    LinearLayout layoutText1, layoutText2 = null;
    TextView tvTextRds, tvTextScane = null;
    
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.xbs_car_radio;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub

        tvBand = findViewById(R.id.xbs_radio_band);
        tvFreq = findViewById(R.id.xbs_cur_freq);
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
        
        tvTextRds.setVisibility(View.GONE);
        tvTextScane.setVisibility(View.GONE);
        layoutText1.setVisibility(View.GONE);
        layoutText2.setVisibility(View.GONE);
        
        updateUI();
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (XBSHondaYage8CanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if(type == CanBaseData.CanSetUIType1){
            updateUI();
        }
    }

    private void updateUI(){
        if(mCanbusData == null){
            if(mActivity.getCanService() != null){
                mCanbusData = (XBSHondaYage8CanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
            }
            return;
        }
        if(mCanbusData.mBand == 0)
            tvBand.setText("FM");
        else if(mCanbusData.mBand == 1)
            tvBand.setText("FM 1");
        else if(mCanbusData.mBand == 2)
            tvBand.setText("FM 2");
        else if(mCanbusData.mBand == 3)
            tvBand.setText("AM");
        else if(mCanbusData.mBand == 4)
            tvBand.setText("LM");
        else if(mCanbusData.mBand == 5)
            tvBand.setText("MW");
        else
            tvBand.setText("");
        
        if(mCanbusData.mCurFreq > 0){
            if(mCanbusData.mBand >=0 && mCanbusData.mBand <=2){
                tvFreq.setText( String.format("%.1f", (double)((mCanbusData.mCurFreq - 1)*0.05d + 87.50d) ) );
            }
            else if(mCanbusData.mBand ==3 || mCanbusData.mBand ==5){
                tvFreq.setText( String.format("%d", ((mCanbusData.mCurFreq - 1)*9 + 531) ) );
            }
            else if(mCanbusData.mBand ==4){
                tvFreq.setText( String.format("%d", ((mCanbusData.mCurFreq - 1)*3 + 153) ) );
            }
        }
        
        tvPreset.setText(" "+mCanbusData.mPreset);
        
        if( mCanbusData.mStateST == 1)
            tvST.setText("ST on");
        else
            tvST.setText("ST off");
        
        if(mCanbusData.mStateHint == 1)
            tvState.setText(getString(R.string.xbs_raido_nomal_state));
        else if(mCanbusData.mStateHint == 2)
            tvState.setText("TUNE + ");
        else if(mCanbusData.mStateHint == 3)
            tvState.setText("TUNE - ");
        else if(mCanbusData.mStateHint == 4)
            tvState.setText("SEEK + ");
        else if(mCanbusData.mStateHint == 5)
            tvState.setText("SEEK - ");
        else if(mCanbusData.mStateHint == 6)
            tvState.setText("SCAN");
        else if(mCanbusData.mStateHint == 7)
            tvState.setText("SEL");
        
    }
    
}
