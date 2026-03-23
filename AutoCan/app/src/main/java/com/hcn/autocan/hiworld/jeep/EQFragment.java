package com.hcn.autocan.hiworld.jeep;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.TextView; 
import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class EQFragment extends BaseFragment implements View.OnClickListener{
    private EqBalanceView mBalanceView=null;
    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mMidSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;
    private EQDataInfo mDataInfo = null;
    private VerticalSeekBar VolSeekBar =null;
    
    private static final String TAG = EQFragment.class.getSimpleName();
    private TextView tv_mute;
    private TextView tv_SurroundSound;
    private Button btn_treb_add, btn_treb_sub, btn_mid_add, btn_mid_sub, btn_bass_add, btn_bass_sub, 
    				btn_balance_left, btn_balance_right, btn_balance_up, btn_balance_down;
    
    private Button btn_vol_add, btn_vol_sub;
    
    private TextView tv_SpeedOfLinkageVlue;
    private Button btn_SpeedOfLinkageAdd, btn_SpeedOfLinkageSub;
    @Override
    protected int setLayoutResouceId() {
        return R.layout.jeep_eq_fragment;
    }

    @Override
    protected void initView() {
        if (CanApp.GetInstance().getCanService()!=null) {
            mDataInfo= (EQDataInfo) CanApp.GetInstance().getCanService().getBaseDecorder().getPageDataInfo();
        }
    	tv_mute = findViewById(R.id.tv_mute);
    	tv_mute.setOnClickListener(this);
    	if (mDataInfo.m_bHaveMute) {
    	    tv_mute.setVisibility(View.VISIBLE);
	}
    	else {
	    tv_mute.setVisibility(View.GONE);
	}
    	
    	tv_SurroundSound = findViewById(R.id.tv_SurroundSound);
    	if (mDataInfo.m_bHaveSurroundSound) {
    	    tv_SurroundSound.setVisibility(View.VISIBLE);
    	    tv_SurroundSound.setOnClickListener(this);
	}
    	else {
    	    tv_SurroundSound.setVisibility(View.GONE);
	}

    	btn_SpeedOfLinkageAdd= (Button)findViewById(R.id.btn_speed_add);
	btn_SpeedOfLinkageSub = (Button)findViewById(R.id.btn_speed_sub);
	tv_SpeedOfLinkageVlue = findViewById(R.id.SpeedOfLinkageVlue);
	
    	if (mDataInfo.m_bHaveSpeedOfLinkage) {
    	    btn_SpeedOfLinkageAdd.setOnClickListener(this);
    	    btn_SpeedOfLinkageAdd.setVisibility(View.VISIBLE);
    	    tv_SpeedOfLinkageVlue.setVisibility(View.VISIBLE);
    	    btn_SpeedOfLinkageSub.setOnClickListener(this);
    	    btn_SpeedOfLinkageSub.setVisibility(View.VISIBLE);
	}
    	else {
    	    btn_SpeedOfLinkageAdd.setVisibility(View.GONE);
    	  tv_SpeedOfLinkageVlue.setVisibility(View.GONE);
    	    btn_SpeedOfLinkageSub.setVisibility(View.GONE);
	}
    	
        mBalanceView=findViewById(R.id.ToyotaBalance);
        mBalanceView.setmBalanceDepth(mDataInfo.m_bMaxBalance);

        mTreSeekBar=findViewById(R.id.TreSeekBar);
        mTreSeekBar.setMax(mDataInfo.m_bMaxTre);
        mTreSeekBar.setEnabled(false);
        mMidSeekBar=findViewById(R.id.MidSeekBar);
        mMidSeekBar.setMax(mDataInfo.m_bMaxMid);
        mMidSeekBar.setEnabled(false);
        mBassSeekBar=findViewById(R.id.BassSeekBar);
        mBassSeekBar.setMax(mDataInfo.m_bMaxBass);
        mBassSeekBar.setEnabled(false);
        ((TextView)findViewById(R.id.eq_scaleMax)).setText(mDataInfo.m_bMaxBass/2+"");
        ((TextView)findViewById(R.id.eq_scaleMid)).setText("0");
        ((TextView)findViewById(R.id.eq_scaleMin)).setText(-1*mDataInfo.m_bMaxBass/2+"");
        
        VolSeekBar = findViewById(R.id.VolSeekBar);
        VolSeekBar.setEnabled(false);
        VolSeekBar.setMax(mDataInfo.m_bMaxCurrVol);
     
        btn_treb_add = findViewById(R.id.btn_treb_add);
        btn_treb_add.setOnClickListener(this);
        btn_treb_sub = findViewById(R.id.btn_treb_sub);
        btn_treb_sub.setOnClickListener(this);
        btn_mid_add = findViewById(R.id.btn_mid_add);
        btn_mid_add.setOnClickListener(this);
        btn_mid_sub = findViewById(R.id.btn_mid_sub);
        btn_mid_sub.setOnClickListener(this);
        btn_bass_add = findViewById(R.id.btn_bass_add);
        btn_bass_add.setOnClickListener(this);
        btn_bass_sub = findViewById(R.id.btn_bass_sub); 
        btn_bass_sub.setOnClickListener(this);
	btn_balance_left = findViewById(R.id.btn_balance_left);
	btn_balance_left.setOnClickListener(this);
	btn_balance_right = findViewById(R.id.btn_balance_right);
	btn_balance_right.setOnClickListener(this);
	btn_balance_up = findViewById(R.id.btn_balance_up);
	btn_balance_up.setOnClickListener(this);
	btn_balance_down = findViewById(R.id.btn_balance_down);
	btn_balance_down.setOnClickListener(this);
		
	btn_vol_add = findViewById(R.id.btn_vol_add);
	btn_vol_add.setOnClickListener(this);
	btn_vol_sub = findViewById(R.id.btn_vol_sub);
	btn_vol_sub.setOnClickListener(this);
	
	((TextView)findViewById(R.id.vol_scale20)).setText("19");
    	((TextView)findViewById(R.id.vol_scale40)).setText(""+mDataInfo.m_bMaxCurrVol);
        ((TextView)findViewById(R.id.vol_scale0)).setText("0");
        
        
        updateEQ();
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    public void updateEQ(){
        if (CanApp.GetInstance().getCanService()!=null) {
            mTreSeekBar.setProgress(mDataInfo.m_bTre);
            mMidSeekBar.setProgress(mDataInfo.m_bMid);
            mBassSeekBar.setProgress(mDataInfo.m_bBass);
            VolSeekBar.setProgress(mDataInfo.m_bCurrVol);
            Drawable tmpDrawable = null;
            if (mDataInfo.m_bMute == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            
            tv_mute.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
        
            mBalanceView.setBalanceLevelStatic(mDataInfo.m_bBal,  mDataInfo.m_bFad);
            if (mDataInfo.m_bSurroundSound == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
         
        	if (mDataInfo.m_bHaveSurroundSound) {
        	    tv_SurroundSound.setVisibility(View.VISIBLE);
        	    tv_SurroundSound.setOnClickListener(this);
        	}
        	else {
        	    tv_SurroundSound.setVisibility(View.GONE);
        	}
        	
        	if (mDataInfo.m_bHaveSpeedOfLinkage) {
        	    btn_SpeedOfLinkageAdd.setOnClickListener(this);
        	    btn_SpeedOfLinkageAdd.setVisibility(View.VISIBLE);
        	    tv_SpeedOfLinkageVlue.setVisibility(View.VISIBLE);
        	    btn_SpeedOfLinkageSub.setOnClickListener(this);
        	    btn_SpeedOfLinkageSub.setVisibility(View.VISIBLE);
        	    ((TextView)findViewById(R.id.SpeedOfLinkage)).setVisibility(View.VISIBLE);
        	}
        	else {
        	    btn_SpeedOfLinkageAdd.setVisibility(View.GONE);
        	    tv_SpeedOfLinkageVlue.setVisibility(View.GONE);
        	    btn_SpeedOfLinkageSub.setVisibility(View.GONE);
        	    ((TextView)findViewById(R.id.SpeedOfLinkage)).setVisibility(View.GONE);
        	}
        	
            tv_SurroundSound.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
            
            if(mDataInfo.title_sourround.length()>0)
            {
            	tv_SurroundSound.setText(mDataInfo.title_sourround);
            	tv_SurroundSound.setGravity(Gravity.CENTER);
            	
            	tv_SurroundSound.setBackground(getResources().getDrawable(R.drawable.kmrsmall_p));
            	tv_SurroundSound.setCompoundDrawablesWithIntrinsicBounds(null, null , null, null);
            } 
           if (tv_SpeedOfLinkageVlue != null) {
        	   tv_SpeedOfLinkageVlue.setText(mDataInfo.m_bSpeedOfLinkageRid);
           }
           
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
            updateEQ();
        }
    }

    @Override
    public void onClick(View v) {
    	Log.e(TAG, "v.id:"+v);
    	if (mDataInfo != null) {
    	    mDataInfo.onClick(v);
	}
    }
}
