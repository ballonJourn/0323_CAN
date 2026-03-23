package com.hcn.autocan.XBS.Honda;

import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.Util;

public class XBSHondaYage8OilFragment extends BaseFragment{

    TextView tv1, tv2, tv3, tv4, tv5, tv6, tv7 =null;
    XBSHondaYage8CanData mCanbusData = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.oil_layout_xbs_yage8;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        tv1 = findViewById(R.id.xbs_instant_oil);
        tv2 = findViewById(R.id.xbs_tripA);
        tv3 = findViewById(R.id.xbs_tripB);
        tv4 = findViewById(R.id.xbs_driving_time);
        tv5 = findViewById(R.id.xbs_average_speed);
        tv6 = findViewById(R.id.xbs_remain_oil);
        tv7 = findViewById(R.id.xbs_total_trip);
        if(mActivity.getCanService() != null){
            mCanbusData = (XBSHondaYage8CanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        updateUI();
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if(CanBaseData.CanSetUIType1 == type){
            updateUI();
        }
    }

    private void updateUI(){
        //String.format("%.1f", (Util.get2byteToInt(pData[4], pData[3])/10)) + "L/100km"
        tv1.setText(mCanbusData.mInstantOil + "L/100km");
        
        if(mCanbusData.mTripA == 65535)
            tv2.setText("----L/100km");
        else
            tv2.setText( (mCanbusData.mTripA/10.0f)  + "L/100km");
        
        if(mCanbusData.mTripB == 65535)
            tv3.setText("----L/100km");
        else
            tv3.setText((mCanbusData.mTripB/10.0f)+"L/100km");
        
        tv4.setText(mCanbusData.mDrivingTimeHour+":"+mCanbusData.mDrivingTimeMinte);
        
        if(mCanbusData.mAverageSpeed == 0xFF)
            tv5.setText("--km/h");
        else
            tv5.setText(mCanbusData.mAverageSpeed+"km/h");
        
        if( mCanbusData.mRemainingDistance == 0xFFFF)
            tv6.setText("----km");
        else
            tv6.setText(mCanbusData.mRemainingDistance+"km");
        
            tv7.setText(mCanbusData.mTotalTrip+"km");
    }
    
}
