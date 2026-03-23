package com.hcn.autocan.SimpleSoft.GM;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class GMTpmsFragment extends BaseFragment {

    CanbusData_GM mData = null;

    private TextView flpaTextView = null;
    private TextView fltempTextView = null;

    private TextView frpaTextView = null;
    private TextView frtempTextView = null;

    private TextView rlpaTextView = null;
    private TextView rltempTextView = null;

    private TextView rrpaTextView = null;
    private TextView rrtempTextView = null;

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.gm_tpms_fragment;
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub

        Refresh(CanBaseData.CanTPMSType, 0x00);
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        mData =(CanbusData_GM) mActivity.getCanService().getBaseDecorder().getCanbusData();

        flpaTextView = findViewById(R.id.flpa);
        fltempTextView = findViewById(R.id.fltemp);

        frpaTextView = findViewById(R.id.frpa);
        frtempTextView = findViewById(R.id.frtemp);

        rlpaTextView = findViewById(R.id.rlpa);
        rltempTextView = findViewById(R.id.rltemp);

        rrpaTextView = findViewById(R.id.rrpa);
        rrtempTextView = findViewById(R.id.rrtemp);
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        Refresh(CanBaseData.CanTPMSType, 0x00);
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub

        if (CanBaseData.CanTPMSType == type) {
            flpaTextView.setText(String.format("%d %s",mData.m_fl_ppa,getString(R.string.kPa)));
            frpaTextView.setText(String.format("%d %s",mData.m_fr_ppa,getString(R.string.kPa)));
            rlpaTextView.setText(String.format("%d %s",mData.m_rl_ppa,getString(R.string.kPa)));
            rrpaTextView.setText(String.format("%d %s",mData.m_rr_ppa,getString(R.string.kPa)));
            if (mData.m_fl_state==0){
                flpaTextView.setTextColor(Color.WHITE);
                fltempTextView.setTextColor(Color.WHITE);
                fltempTextView.setText(R.string.ODB_Normal);
            }else if (mData.m_fl_state==1){//胎压高
                flpaTextView.setTextColor(Color.RED);
                fltempTextView.setTextColor(Color.RED);
                fltempTextView.setText(R.string.str_tpms_warn_pressure_high);
            }else if (mData.m_fl_state==2){//胎压低
                flpaTextView.setTextColor(Color.RED);
                fltempTextView.setTextColor(Color.RED);
                fltempTextView.setText(R.string.str_tpms_warn_pressure_low);
            }else if (mData.m_fl_state==4){//检查胎压
                flpaTextView.setTextColor(Color.RED);
                fltempTextView.setTextColor(Color.RED);
                fltempTextView.setText(R.string.FordWarning8_6);
            }

            if (mData.m_fr_state==0){
                frpaTextView.setTextColor(Color.WHITE);
                frtempTextView.setTextColor(Color.WHITE);
                frtempTextView.setText(R.string.ODB_Normal);
            }else if (mData.m_fr_state==1){//胎压高
                frpaTextView.setTextColor(Color.RED);
                frtempTextView.setTextColor(Color.RED);
                frtempTextView.setText(R.string.str_tpms_warn_pressure_high);
            }else if (mData.m_fr_state==2){//胎压低
                frpaTextView.setTextColor(Color.RED);
                frtempTextView.setTextColor(Color.RED);
                frtempTextView.setText(R.string.str_tpms_warn_pressure_low);
            }else if (mData.m_fr_state==4){//检查胎压
                frpaTextView.setTextColor(Color.RED);
                frtempTextView.setTextColor(Color.RED);
                frtempTextView.setText(R.string.FordWarning8_6);
            }

            if (mData.m_rl_state==0){
                rlpaTextView.setTextColor(Color.WHITE);
                rltempTextView.setTextColor(Color.WHITE);
                rltempTextView.setText(R.string.ODB_Normal);
            }else if (mData.m_rl_state==1){//胎压高
                rlpaTextView.setTextColor(Color.RED);
                rltempTextView.setTextColor(Color.RED);
                rltempTextView.setText(R.string.str_tpms_warn_pressure_high);
            }else if (mData.m_rl_state==2){//胎压低
                rlpaTextView.setTextColor(Color.RED);
                rltempTextView.setTextColor(Color.RED);
                rltempTextView.setText(R.string.str_tpms_warn_pressure_low);
            }else if (mData.m_rl_state==4){//检查胎压
                rlpaTextView.setTextColor(Color.RED);
                rltempTextView.setTextColor(Color.RED);
                rltempTextView.setText(R.string.FordWarning8_6);
            }

            if (mData.m_rr_state==0){
                rrpaTextView.setTextColor(Color.WHITE);
                rrtempTextView.setTextColor(Color.WHITE);
                rrtempTextView.setText(R.string.ODB_Normal);
            }else if (mData.m_rr_state==1){//胎压高
                rrpaTextView.setTextColor(Color.RED);
                rrtempTextView.setTextColor(Color.RED);
                rrtempTextView.setText(R.string.str_tpms_warn_pressure_high);
            }else if (mData.m_rr_state==2){//胎压低
                rrpaTextView.setTextColor(Color.RED);
                rrtempTextView.setTextColor(Color.RED);
                rrtempTextView.setText(R.string.str_tpms_warn_pressure_low);
            }else if (mData.m_rr_state==4){//检查胎压
                rrpaTextView.setTextColor(Color.RED);
                rrtempTextView.setTextColor(Color.RED);
                rrtempTextView.setText(R.string.FordWarning8_6);
            }
        }
    }

}
