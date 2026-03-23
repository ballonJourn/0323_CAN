package com.hcn.autocan.raise.Toyota;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class Raise_ToyotaEQFragment extends BaseFragment implements EqBalanceView.EqBalanceListener, View.OnClickListener{
	private static final String TAG = "Raise_ToyotaEQFragment";
    CanbusData_Raise_Toyota mCanbusData = null;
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
    private TextView mMute=null;
    private TextView mAux=null;
    private int volProgress=0;
    private TextView eq_power;
    private TextView eq_aux;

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
            data[0] = (byte) 0x84;
            data[1] = 0x02;
            if (seekBar==mTreSeekBar){
                data[2] = 0x05;
            }else if (seekBar==mMidSeekBar){
                data[2] = 0x06;
            }else if (seekBar==mBassSeekBar){
                data[2] = 0x04;
            }else if(seekBar==mVolSeekBar){
            	data[2] = 0x07;
            }
            Log.d(TAG, "progress"+mprogress);
            data[3] = (byte)(mprogress+2);
            if (mActivity.getCanService()!=null) {
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
        }
    };
    @Override
    protected int setLayoutResouceId() {
        return R.layout.raise_toyota_eq_fragment;
    }

    @Override
    protected void initView() {
    	buttonPlus=findViewById(R.id.vol_plus);
    	buttonPlus.setOnClickListener(this);
    	buttonMin=findViewById(R.id.vol_min);
    	buttonMin.setOnClickListener(this);

        eq_power=findViewById(R.id.eq_power);
        if(eq_power!=null){
            eq_power.setOnClickListener(this);
        }
        eq_aux=findViewById(R.id.eq_right_aux);
        if(eq_aux!=null){
            eq_aux.setOnClickListener(this);
        }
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

        mTreSeekBar=findViewById(R.id.TreSeekBar);
        mTreSeekBar.setMax(10);
        mMidSeekBar=findViewById(R.id.MidSeekBar);
        mMidSeekBar.setMax(10);
        mBassSeekBar=findViewById(R.id.BassSeekBar);
        mBassSeekBar.setMax(10);
        mVolSeekBar = findViewById(R.id.VolSeekBar);
        mVolSeekBar.setMax(63);

        mTreSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mMidSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mBassSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mVolSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mVolSeekBar.setEnabled(false);

        mASLText=findViewById(R.id.ASL);
        mSurroundText=findViewById(R.id.Surround);
        mMute = findViewById(R.id.mute);
        mASLText.setOnClickListener(this);
        mSurroundText.setOnClickListener(this);
        mMute.setOnClickListener(this);

        ((TextView)findViewById(R.id.eq_scale5)).setText("5");
        ((TextView)findViewById(R.id.eq_scale0)).setText("0");
        ((TextView)findViewById(R.id.eq_scale_negative5)).setText("-5");
        ((TextView)findViewById(R.id.vol_scale_0)).setText("0");
        ((TextView)findViewById(R.id.vol_scale_32)).setText("32");
        ((TextView)findViewById(R.id.vol_scale63)).setText("63");

        mCanbusData = (CanbusData_Raise_Toyota) CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
        mBalanceView.setBalanceLevel(0x0e - mCanbusData.m_bBal, 0x0e - mCanbusData.m_bFad);
        updateEQ();

    }

    @Override
    protected void initData(Bundle arguments) {

    }

    public void updateEQ(){
        if (mCanbusData!=null) {
            mTreSeekBar.setProgress(mCanbusData.m_bTre - 2);
            mMidSeekBar.setProgress(mCanbusData.m_bMid - 2);
            mBassSeekBar.setProgress(mCanbusData.m_bBass - 2);
            mVolSeekBar.setProgress(mCanbusData.m_bCurrVol);
            volProgress=mCanbusData.m_bCurrVol;
            Drawable tmpDrawable = null;
            if (mCanbusData.m_bAsl == 0x08){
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
            
            if (mCanbusData.m_bMute == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            mMute.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);

            if (mCanbusData.m_bPAPower == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            eq_power.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);

            if (mCanbusData.m_bAux == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            eq_aux.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
            mMute.setVisibility(mCanbusData.muteViewVisable);
            eq_aux.setVisibility(mCanbusData.rightAuxVisable);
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
            mBalanceView.monitorThreadStart();
            mBalanceView.setBalanceLevel(mCanbusData.m_bBal, mCanbusData.m_bFad);
            updateEQ();
        }
    }

    @Override
    public void onMotionBegin() {

    }

    @Override
    public void onMotionChanged(int x, int y, boolean bUpdate) {
//        if (bUpdate && mActivity.getCanService()!=null) {
//            byte[] data = new byte[0x04];
//            data[0] = (byte) 0x84;
//            data[1] = 0x02;
//            data[2] = 0x02;
//            data[3] = (byte)(0x0e-x);
//            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
//            data[0] = (byte) 0x84;
//            data[1] = 0x02;
//            data[2] = 0x01;
//            data[3] = (byte)(0x0e-y);
//            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
//        }
    }

    @Override
    public void onMotionFinished() {
    }

    @Override
    public void onSetBalanceValue(Object object, boolean bUpdate) {
    }

    int power_flag;
    @Override
    public void onClick(View v) {
        if (mActivity.getCanService()!=null) {
            if (v==mASLText){
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x84;
                data[1] = 0x02;
                data[2] = 0x03;
                if (mCanbusData.m_bAsl==0x08) {
                    data[3] = 0x01;
                }else{
                    data[3] = 0x08;
                }
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }else if (v==mSurroundText){
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x84;
                data[1] = 0x02;
                data[2] = 0x09;
                if (mCanbusData.m_bSoundSwitch==0x00) {
                	mCanbusData.m_bSoundSwitch = 0x01;
                    data[3] = 0x01;
                }else if (mCanbusData.m_bSoundSwitch==0x01){
                    data[3] = 0x00;
                    mCanbusData.m_bSoundSwitch = 0x00;
                }
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                updateEQ();
            }else if (v==mMute){
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x84;
                data[1] = 0x02;
                data[2] = 0x0A;
                if (mCanbusData.m_bMute==0x00) {
                    data[3] = 0x01;
                }else if (mCanbusData.m_bMute==0x01){
                    data[3] = 0x00;
                }
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }else if(v==buttonMin){
                if (mVolSeekBar.getProgress()>0){
                    byte[] data = new byte[0x04];
                    data[0] = (byte) 0x84;
                    data[1] = 0x02;
                    data[2] = 0x07;
                    data[3] = (byte) (mVolSeekBar.getProgress()-1);
                    Log.d(TAG, "");
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }else if(v==buttonPlus){
                if (mVolSeekBar.getProgress()<63){
                    byte[] data = new byte[0x04];
                    data[0] = (byte) 0x84;
                    data[1] = 0x02;
                    data[2] = 0x07;
                    data[3] = (byte) (mVolSeekBar.getProgress()+1);;
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }else if(v==buttonUp){
            	 if(mCanbusData.m_bFad==0){
						return;
				 }
            	 byte[] data = new byte[0x04];
            	 data[0] = (byte) 0x84;
                 data[1] = 0x02;
                 data[2] = 0x01;
                 data[3] = (byte) (mCanbusData.m_bFad - 1);
                 Log.d(TAG,"buttonUp"+( mCanbusData.m_bFad - 1));
                 mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }else if(v==buttonRight){
            	 if(mCanbusData.m_bBal==14){
						return;
				 }
            	 byte[] data = new byte[0x04];
            	 data[0] = (byte) 0x84;
                 data[1] = 0x02;
                 data[2] = 0x02;
                 data[3] = (byte) (mCanbusData.m_bBal +1);
                 Log.d(TAG,"buttonRight"+(mCanbusData.m_bBal+1));
                 mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}else if(v==buttonLeft){
				 if(mCanbusData.m_bBal==0){
						return;
				 }
				 byte[] data = new byte[0x04];
				 data[0] = (byte) 0x84;
	                data[1] = 0x02;
                 data[2] = 0x02;
                 data[3] = (byte) (mCanbusData.m_bBal -1);
                 Log.d(TAG,"buttonLeft"+( mCanbusData.m_bBal- 1));
                 mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}else if(v==buttonDown){
				 if(mCanbusData.m_bFad==14){
					return;
				 }
				 byte[] data = new byte[0x04];
				 data[0] = (byte) 0x84;
	             data[1] = 0x02;
                 data[2] = 0x01;
                 data[3] = (byte)  (mCanbusData.m_bFad + 1);
                 Log.d(TAG,"buttonDown"+( mCanbusData.m_bFad + 1));
                 mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}else if(v==eq_power){
                Drawable tmpDrawable = null;
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x84;
                data[1] = 0x02;
                data[2] = 0x08;
			    if(power_flag==0){
                    data[3] = 0x01;
                    power_flag=1;
                    tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
                }else if(power_flag==1){
                    data[3] = 0x00;
                    power_flag=0;
                    tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
                }
                eq_power.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
        }
    }
      

}
