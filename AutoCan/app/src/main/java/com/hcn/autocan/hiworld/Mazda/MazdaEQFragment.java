package com.hcn.autocan.hiworld.Mazda;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class MazdaEQFragment extends BaseFragment implements EqBalanceView.EqBalanceListener, View.OnClickListener{
    
	public static  final String TAG= "MazdaEQFragment";
	CanbusData_Mazda mCanbusData = null;
    private EqBalanceView mBalanceView=null;
    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mMidSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;
    private VerticalSeekBar mVolSeekBar=null;
    
    private Button buttonPlus;
    private Button buttonMin;
    
    private Button buttonUp;
    private Button buttonDown;
    private Button buttonLeft;
    private Button buttonRight;

    private TextView mASLText=null;
    private TextView mSurroundText=null;
    private int volProgress=0;

    private VerticalSeekBar.OnSeekBarChangeListener mSeekBarChangeListener= new VerticalSeekBar.OnSeekBarChangeListener(){
        int mprogress=0;
        @Override
        public void onProgressChanged(VerticalSeekBar seekBar, int progress, boolean fromUser) {
            if (fromUser) {
                mprogress = progress;
            }
        }

        @Override
        public void onStartTrackingTouch(VerticalSeekBar seekBar) {
        }

        @Override
        public void onStopTrackingTouch(VerticalSeekBar seekBar) {
            byte[] data = new byte[0x04];
            data[0] = 0x02;
            data[1] = (byte) 0xAD;
            if (seekBar==mTreSeekBar){
                data[2] = 0x06;
                data[3] = (byte)(mprogress+10);
            }else if (seekBar==mMidSeekBar){
                data[2] = 0x05;
                data[3] = (byte)(mprogress+10);
            }else if (seekBar==mBassSeekBar){
                data[2] = 0x04;
                data[3] = (byte)(mprogress+10);
            }else if(seekBar==mVolSeekBar){
            	data[2] = 0x01;
            	data[3] = (byte)(mprogress);
            }
            Log.d(TAG, "progress"+mprogress);
           
            if (CanApp.GetInstance().getCanService()!=null) {
                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
        }
    };
    @Override
    protected int setLayoutResouceId() {
        return R.layout.hiworld_mazda_eq_fragment;
    }

    @Override
    protected void initView() {
    	
    	buttonPlus=findViewById(R.id.vol_plus);
    	buttonPlus.setOnClickListener(this);
    	buttonMin=findViewById(R.id.vol_min);
    	buttonMin.setOnClickListener(this);
    	
    	buttonLeft=findViewById(R.id.balance_left);
    	buttonLeft.setOnClickListener(this);
    	buttonRight=findViewById(R.id.balance_right);
    	buttonRight.setOnClickListener(this);
    	buttonUp=findViewById(R.id.balance_up);
    	buttonUp.setOnClickListener(this);
    	buttonDown=findViewById(R.id.balance_down);
    	buttonDown.setOnClickListener(this);
    	
    	
        mBalanceView=findViewById(R.id.ToyotaBalance);
        mBalanceView.setEqBalanceListener(this);
        mBalanceView.monitorThreadStart();
        mBalanceView.setEnabled(false);
        mBalanceView.setmBalanceDepth(17);

        mTreSeekBar=findViewById(R.id.TreSeekBar);
        mTreSeekBar.setMax(12);
        mMidSeekBar=findViewById(R.id.MidSeekBar);
        mMidSeekBar.setMax(12);
        mBassSeekBar=findViewById(R.id.BassSeekBar);
        mBassSeekBar.setMax(12);
        mVolSeekBar = findViewById(R.id.VolSeekBar);
        mVolSeekBar.setMax(63);

        mTreSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mMidSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mBassSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mVolSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
       // mVolSeekBar.setEnabled(false);

        mASLText=findViewById(R.id.ASL);
        mSurroundText=findViewById(R.id.Surround);
        mASLText.setOnClickListener(this);
        mSurroundText.setOnClickListener(this);

        ((TextView)findViewById(R.id.eq_scale5)).setText("6");
        ((TextView)findViewById(R.id.eq_scale0)).setText("0");
        ((TextView)findViewById(R.id.eq_scale_negative5)).setText("-6");
        ((TextView)findViewById(R.id.vol_scale_0)).setText("0");
        ((TextView)findViewById(R.id.vol_scale_32)).setText("32");
        ((TextView)findViewById(R.id.vol_scale63)).setText("63");

        if (CanApp.GetInstance().getCanService()!=null) {
        
            mCanbusData = (CanbusData_Mazda)CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
            mBalanceView.setBalanceLevel(8, 8);
            updateEQ();
        }
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    public void updateEQ(){
        if (mActivity.getCanService()!=null) {
        	
            mTreSeekBar.setProgress(mCanbusData.m_bTre-10);
            mMidSeekBar.setProgress(mCanbusData.m_bMid-10);
            mBassSeekBar.setProgress(mCanbusData.m_bBass-10);
            mVolSeekBar.setProgress(mCanbusData.m_bCurrVol);
            volProgress=mCanbusData.m_bCurrVol;
            Drawable tmpDrawable = null;
            if (mCanbusData.m_bAsl == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            mASLText.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
            if (mCanbusData.m_bSoundSwitch == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            mSurroundText.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
            Log.d(TAG,  mCanbusData.m_bBal+">>>>>"+mCanbusData.m_bFad);
            mBalanceView.setBalanceLevelStatic( mCanbusData.m_bBal-8,  mCanbusData.m_bFad-8);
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
            mBalanceView.monitorThreadStart();
            mBalanceView.setBalanceLevel(8, 8);
            updateEQ();
        }
    }

    @Override
    public void onMotionBegin() {

    }

    @Override
    public void onMotionChanged(int x, int y, boolean bUpdate) {
        if (bUpdate && CanApp.GetInstance().getCanService()!=null) {
            byte[] data = new byte[0x04];
            data[0] = 0x02;
            data[1] = (byte) 0xAD;
            data[2] = 0x02;
            data[3] = (byte)x;
            CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            data[0] = 0x02;
            data[1] = (byte) 0xAD;
            data[2] = 0x03;
            data[3] = (byte)y;
            CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }

    @Override
    public void onMotionFinished() {
    }

    @Override
    public void onSetBalanceValue(Object object, boolean bUpdate) {
    }

    @Override
    public void onClick(View v) {
        if (mActivity.getCanService()!=null) {
            if (v==mASLText){
                byte[] data = new byte[0x04];
                data[0] = 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x07;
                if (mCanbusData.m_bAsl==0x00) {
                    data[3] = 0x01;
                }else if (mCanbusData.m_bAsl==0x01){
                    data[3] = 0x00;
                }
                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }else if (v==mSurroundText){
                byte[] data = new byte[0x04];
                data[0] = 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x08;
                if (mCanbusData.m_bSoundSwitch==0x00) {
                    data[3] = 0x01;
                }else if (mCanbusData.m_bAsl==0x01){
                    data[3] = 0x00;
                }
                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }else if(v==buttonUp){
            	 if(mCanbusData.m_bFad==8){
						return;
				 }
            	 byte[] data = new byte[0x04];
                 data[0] = 0x02;
                 data[1] = (byte) 0xAD;
                 data[2] = 0x03;
                 data[3] = (byte) (mCanbusData.m_bFad - 1);
                 Log.d(TAG,"buttonUp"+( mCanbusData.m_bFad - 1));
                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }else if(v==buttonRight){
            	 if(mCanbusData.m_bBal==24){
						return;
				 }
            	 byte[] data = new byte[0x04];
                 data[0] = 0x02;
                 data[1] = (byte) 0xAD;
                 data[2] = 0x02;
                 data[3] = (byte) (mCanbusData.m_bBal +1);
                 Log.d(TAG,"buttonRight"+(mCanbusData.m_bBal+1));
                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}else if(v==buttonLeft){
				 if(mCanbusData.m_bBal==8){
						return;
				 }
				 byte[] data = new byte[0x04];
                 data[0] = 0x02;
                 data[1] = (byte) 0xAD;
                 data[2] = 0x02;
                 data[3] = (byte) (mCanbusData.m_bBal -1);
                 Log.d(TAG,"buttonLeft"+( mCanbusData.m_bBal- 1));
                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}else if(v==buttonDown){
				 if(mCanbusData.m_bFad==24){
					return;
				 }
				 byte[] data = new byte[0x04];
                 data[0] = 0x02;
                 data[1] = (byte) 0xAD;
                 data[2] = 0x03;
                 data[3] = (byte)  (mCanbusData.m_bFad + 1);
                 Log.d(TAG,"buttonDown"+( mCanbusData.m_bFad + 1));
                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
        }
    }
}
