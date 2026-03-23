package com.hcn.autocan.hiworld.Nissan.Teana;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.hiworld.Nissan.Nissan_HW_CanData;
import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class NissanTeanaEQFragment extends BaseFragment implements View.OnClickListener{
    Nissan_HW_CanData mCanbusData = null;
    private EqBalanceView mBalanceView=null;
    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;

    private VerticalSeekBar VolSeekBar =null;
    private TextView Beep = null;
    
    @Override
    protected int setLayoutResouceId() {
        return R.layout.nissan_teana_eq_fragment;
    }

    @Override
    protected void initView() {
        mBalanceView=findViewById(R.id.ToyotaBalance);
        mBalanceView.setmBalanceDepth(11);

        mTreSeekBar=findViewById(R.id.TreSeekBar);
        mTreSeekBar.setMax(10);
        mTreSeekBar.setEnabled(false);
        mBassSeekBar=findViewById(R.id.BassSeekBar);
        mBassSeekBar.setMax(10);
        mBassSeekBar.setEnabled(false);

        VolSeekBar = findViewById(R.id.VolSeekBar);
        VolSeekBar.setMax(49);
        VolSeekBar.setEnabled(false);
        
        Beep=findViewById(R.id.Beep);
        Beep.setOnClickListener(this);
        
       
        ((TextView)findViewById(R.id.eq_scale5)).setText("5");
        ((TextView)findViewById(R.id.eq_scale0)).setText("0");
        ((TextView)findViewById(R.id.eq_scale_negative5)).setText("-5");
        
        ((TextView)findViewById(R.id.vol_scale0)).setText("0");
        ((TextView)findViewById(R.id.vol_scale20)).setText("25");
        ((TextView)findViewById(R.id.vol_scale40)).setText("49");

        if (mActivity.getCanService()!=null) {
            mCanbusData = (Nissan_HW_CanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
//            mBalanceView.setBalanceLevelStatic(mCanbusData.m_bBal, mCanbusData.m_bFad);
            updateEQ();
        }
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    public void updateEQ(){
        if (mActivity.getCanService()!=null) {
            mTreSeekBar.setProgress(mCanbusData.m_bTre);
            mBassSeekBar.setProgress(mCanbusData.m_bBass);
            VolSeekBar.setProgress(mCanbusData.m_bCurrVol);
            Drawable tmpDrawable = null;
            if (mCanbusData.beep == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            Beep.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
            mBalanceView.setBalanceLevelStatic( mCanbusData.m_bBal,  mCanbusData.m_bFad);
            
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if (CanBaseData.CanEQType==type){
            updateEQ();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden){
            mBalanceView.monitorThreadStop();
        }else{
            mBalanceView.setBalanceLevelStatic( mCanbusData.m_bBal,  mCanbusData.m_bFad);
            updateEQ();
        }
    }

    @Override
    public void onClick(View v) {
    	
    }
}
