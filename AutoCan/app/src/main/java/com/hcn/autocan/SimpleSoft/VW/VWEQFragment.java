package com.hcn.autocan.SimpleSoft.VW;

import android.os.Bundle;
import android.widget.SeekBar;
import android.widget.TextView;

import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class VWEQFragment extends BaseFragment implements EqBalanceView.EqBalanceListener{
    CanbusData_VW mCanbusData = null;
    private EqBalanceView mBalanceView=null;
    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mMidSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;

    private SeekBar mVolSeekBar=null;
    private SeekBar mASLSeekBar=null;

    private TextView mASLText=null;
    private TextView mCurVolText=null;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.vw_eq_fragment;
    }

    @Override
    protected void initView() {
        mBalanceView=findViewById(R.id.ToyotaBalance);
        mBalanceView.setmBalanceDepth(0x13);
        mBalanceView.setEqBalanceListener(this);
        mBalanceView.monitorThreadStart();

        mTreSeekBar=findViewById(R.id.TreSeekBar);
        mTreSeekBar.setMax(18);
        mMidSeekBar=findViewById(R.id.MidSeekBar);
        mMidSeekBar.setMax(18);
        mBassSeekBar=findViewById(R.id.BassSeekBar);
        mBassSeekBar.setMax(18);

        mTreSeekBar.setOnSeekBarChangeListener(mVerticalSeekBarChangeListener);
        mMidSeekBar.setOnSeekBarChangeListener(mVerticalSeekBarChangeListener);
        mBassSeekBar.setOnSeekBarChangeListener(mVerticalSeekBarChangeListener);

        mVolSeekBar=findViewById(R.id.VolSeekBar);
        mVolSeekBar.setMax(30);
        mVolSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mASLSeekBar=findViewById(R.id.ASLSeekBar);
        mASLSeekBar.setMax(7);
        mASLSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);

        mASLText=findViewById(R.id.ASLText);
        mCurVolText=findViewById(R.id.CurVolText);

        ((TextView)findViewById(R.id.eq_scale5)).setText("9");
        ((TextView)findViewById(R.id.eq_scale0)).setText("0");
        ((TextView)findViewById(R.id.eq_scale_negative5)).setText("-9");

        if (mActivity.getCanService()!=null) {
            mCanbusData = (CanbusData_VW) mActivity.getCanService().getBaseDecorder().getCanbusData();
            mBalanceView.setBalanceLevel(mCanbusData.m_bBal+0x09, mCanbusData.m_bFad+0x09);
            updateEQ();
        }
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    public void updateEQ(){
        if (mActivity.getCanService()!=null) {
            mTreSeekBar.setProgress(mCanbusData.m_bTre + 9);
            mMidSeekBar.setProgress(mCanbusData.m_bMid + 9);
            mBassSeekBar.setProgress(mCanbusData.m_bBass + 9);

            mVolSeekBar.setProgress(mCanbusData.m_bCurVol);
            mASLSeekBar.setProgress(mCanbusData.m_bASL);
            mASLText.setText(String.valueOf(mCanbusData.m_bASL));
            mCurVolText.setText(String.valueOf(mCanbusData.m_bCurVol));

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
            mBalanceView.setBalanceLevel(mCanbusData.m_bBal+0x09, mCanbusData.m_bFad+0x09);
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
            data[0] = (byte) 0xA0;
            data[1] = 0x02;
            data[2] = 0x01;
            data[3] = (byte)(x-0x09);
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            data[0] = (byte) 0xA0;
            data[1] = 0x02;
            data[2] = 0x02;
            data[3] = (byte)(y-0x09);
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }

    @Override
    public void onMotionFinished() {
    }

    @Override
    public void onSetBalanceValue(Object object, boolean bUpdate) {
    }

    private VerticalSeekBar.OnSeekBarChangeListener mVerticalSeekBarChangeListener= new VerticalSeekBar.OnSeekBarChangeListener(){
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
            data[0] = (byte) 0xA0;
            data[1] = 0x02;
            if (seekBar==mTreSeekBar){
                data[2] = 0x04;
            }else if (seekBar==mMidSeekBar){
                    data[2] = 0x05;
            }else if (seekBar==mBassSeekBar){
                data[2] = 0x03;
            }
            data[3] = (byte)(mprogress-9);
            if (mActivity.getCanService()!=null) {
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
        }
    };

    private SeekBar.OnSeekBarChangeListener mSeekBarChangeListener=new SeekBar.OnSeekBarChangeListener() {
        int mprogress=0;
        @Override
        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            if (fromUser) {
                mprogress = progress;
            }
        }

        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {

        }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {
            byte[] data = new byte[0x04];
            data[0] = (byte) 0xA0;
            data[1] = 0x02;
            if (seekBar==mVolSeekBar){
                data[2] = 0x00;
            }else if (seekBar==mASLSeekBar){
                data[2] = 0x06;
            }
            data[3] = (byte)(mprogress);
            if (mActivity.getCanService()!=null) {
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
        }
    };
}
