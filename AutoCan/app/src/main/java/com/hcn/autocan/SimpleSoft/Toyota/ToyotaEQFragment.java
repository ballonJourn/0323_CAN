package com.hcn.autocan.SimpleSoft.Toyota;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class ToyotaEQFragment extends BaseFragment implements EqBalanceView.EqBalanceListener, View.OnClickListener{
    CanbusData_Toyota mCanbusData = null;
    private EqBalanceView mBalanceView=null;
    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mMidSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;

    private TextView mASLText=null;
    private TextView mSurroundText=null;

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
            }
            data[3] = (byte)(mprogress+2);
            if (mActivity.getCanService()!=null) {
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
        }
    };
    @Override
    protected int setLayoutResouceId() {
        return R.layout.toyota_eq_fragment;
    }

    @Override
    protected void initView() {
        mBalanceView=findViewById(R.id.ToyotaBalance);
        mBalanceView.setEqBalanceListener(this);
        mBalanceView.monitorThreadStart();

        mTreSeekBar=findViewById(R.id.TreSeekBar);
        mTreSeekBar.setMax(10);
        mMidSeekBar=findViewById(R.id.MidSeekBar);
        mMidSeekBar.setMax(10);
        mBassSeekBar=findViewById(R.id.BassSeekBar);
        mBassSeekBar.setMax(10);

        mTreSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mMidSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mBassSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);

        mASLText=findViewById(R.id.ASL);
        mSurroundText=findViewById(R.id.Surround);
        mASLText.setOnClickListener(this);
        mSurroundText.setOnClickListener(this);

        ((TextView)findViewById(R.id.eq_scale5)).setText("5");
        ((TextView)findViewById(R.id.eq_scale0)).setText("0");
        ((TextView)findViewById(R.id.eq_scale_negative5)).setText("-5");

        if (mActivity.getCanService()!=null) {
            mCanbusData = (CanbusData_Toyota) mActivity.getCanService().getBaseDecorder().getCanbusData();
            mBalanceView.setBalanceLevel(0x0e - mCanbusData.m_bBal, 0x0e - mCanbusData.m_bFad);
            updateEQ();
        }
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    public void updateEQ(){
        if (mActivity.getCanService()!=null) {
            mTreSeekBar.setProgress(mCanbusData.m_bTre - 2);
            mMidSeekBar.setProgress(mCanbusData.m_bMid - 2);
            mBassSeekBar.setProgress(mCanbusData.m_bBass - 2);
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
            mBalanceView.setBalanceLevel(0x0e - mCanbusData.m_bBal, 0x0e - mCanbusData.m_bFad);
            updateEQ();
        }
    }

    @Override
    public void onMotionBegin() {

    }

    @Override
    public void onMotionChanged(int x, int y, boolean bUpdate) {
        if (bUpdate && mActivity.getCanService()!=null) {
            byte[] data = new byte[0x04];
            data[0] = (byte) 0x84;
            data[1] = 0x02;
            data[2] = 0x02;
            data[3] = (byte)(0x0e-x);
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            data[0] = (byte) 0x84;
            data[1] = 0x02;
            data[2] = 0x01;
            data[3] = (byte)(0x0e-y);
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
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
                data[0] = (byte) 0x84;
                data[1] = 0x02;
                data[2] = 0x03;
                if (mCanbusData.m_bAsl==0x08) {
                    data[3] = 0x01;
                }else if (mCanbusData.m_bAsl==0x01){
                    data[3] = 0x08;
                }
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }else if (v==mSurroundText){
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x84;
                data[1] = 0x02;
                data[2] = 0x09;
                if (mCanbusData.m_bSoundSwitch==0x00) {
                    data[3] = 0x01;
                }else if (mCanbusData.m_bAsl==0x01){
                    data[3] = 0x00;
                }
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
        }
    }
}
