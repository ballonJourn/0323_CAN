package com.hcn.autocan.SimpleSoft.KIA;

import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.SharedPreferencesUtil;

public class KiaEQFragment extends BaseFragment implements EqBalanceView.EqBalanceListener {
    KiaCanbusData mKiaData = null;
    SharedPreferencesUtil sp = null;
    private EqBalanceView mBalanceView = null;
    private VerticalSeekBar mTreSeekBar = null;
    private VerticalSeekBar mMidSeekBar = null;
    private VerticalSeekBar mBassSeekBar = null;
    private VerticalSeekBar.OnSeekBarChangeListener mSeekBarChangeListener = new VerticalSeekBar.OnSeekBarChangeListener() {
        @Override
        public void onProgressChanged(VerticalSeekBar seekBar, int progress, boolean fromUser) {
            if (fromUser) {
                if (seekBar == mTreSeekBar) {
                    mKiaData.m_bTre = (byte) progress;
                } else if (seekBar == mMidSeekBar) {
                    mKiaData.m_bMid = (byte) progress;
                } else if (seekBar == mBassSeekBar) {
                    mKiaData.m_bBass = (byte) progress;
                }
            }
        }

        @Override
        public void onStartTrackingTouch(VerticalSeekBar seekBar) {
        }

        @Override
        public void onStopTrackingTouch(VerticalSeekBar seekBar) {
            if (mActivity.getCanService() != null) {
            }
        }
    };

    @Override
    protected int setLayoutResouceId() {
        return R.layout.kia_eq_fragment;
    }

    @Override
    protected void initView() {
        mBalanceView = findViewById(R.id.ToyotaBalance);
        mBalanceView.setEqBalanceListener(this);
        mBalanceView.setmBalanceDepth(21);
        mBalanceView.monitorThreadStart();

        mTreSeekBar = findViewById(R.id.TreSeekBar);
        mTreSeekBar.setMax(0x14);
        mMidSeekBar = findViewById(R.id.MidSeekBar);
        mMidSeekBar.setMax(0x14);
        mBassSeekBar = findViewById(R.id.BassSeekBar);
        mBassSeekBar.setMax(0x14);

        mTreSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mMidSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mBassSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);

        ((TextView) findViewById(R.id.eq_scale5)).setText("10");
        ((TextView) findViewById(R.id.eq_scale0)).setText("0");
        ((TextView) findViewById(R.id.eq_scale_negative5)).setText("-10");

        if (mActivity.getCanService() != null) {
            mKiaData = (KiaCanbusData) mActivity.getCanService().getBaseDecorder().getCanbusData();
            mBalanceView.setBalanceLevel(mKiaData.m_bBal, mKiaData.m_bFad);
            sp = ((Kia_SorentoDataDecorder) mActivity.getCanService().getBaseDecorder()).sp;
            updateEQ();
        }
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    public void updateEQ() {
        if (mActivity.getCanService() != null) {
            mTreSeekBar.setProgress(mKiaData.m_bTre);
            mMidSeekBar.setProgress(mKiaData.m_bMid);
            mBassSeekBar.setProgress(mKiaData.m_bBass);
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if (CanBaseData.CanEQType == type) {
            updateEQ();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden) {
            mBalanceView.monitorThreadStop();
        } else {
            mBalanceView.monitorThreadStart();
            mBalanceView.setBalanceLevel(0x14 - mKiaData.m_bBal, 0x14 - mKiaData.m_bFad);
            updateEQ();
        }
    }

    @Override
    public void onMotionBegin() {

    }

    @Override
    public void onMotionChanged(int x, int y, boolean bUpdate) {
        if (bUpdate && mActivity.getCanService() != null) {
            mKiaData.m_bBal = (byte) (0x14 - x);
            mKiaData.m_bFad = (byte) (0x14 - y);
        }
    }

    @Override
    public void onMotionFinished() {
        if (sp != null) {
            sp.put(mKiaData.KEY_BAL, mKiaData.m_bBal);
            sp.put(mKiaData.KEY_FAD, mKiaData.m_bFad);
        }
    }

    @Override
    public void onSetBalanceValue(Object object, boolean bUpdate) {
    }
}
