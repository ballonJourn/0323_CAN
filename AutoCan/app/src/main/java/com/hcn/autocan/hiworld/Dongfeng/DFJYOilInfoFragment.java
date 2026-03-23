package com.hcn.autocan.hiworld.Dongfeng;

import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class DFJYOilInfoFragment extends BaseFragment{

    CanbusDataDFJY mCanbusData = null;
    TextView tv_total_oil = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.layout_dfjy_oli;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (CanbusDataDFJY) CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
        }
        tv_total_oil = findViewById(R.id.total_oil);
        update();
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanOilType==type) {
            update();
        }
    }

    private void update(){
        if(tv_total_oil != null){
            tv_total_oil.setText( String.format("%.1f", (mCanbusData.mTotalDistance*0.1f)) +" km");
        }
    }
    
}
