package com.hcn.autocan.hiworld.Mazda;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.hcn.autocan.View.VerticalProgress;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

public class MazdaAxelaOilFragment extends BaseFragment implements OnClickListener{

    CanbusData_Mazda mCanbusData = null;
    
    Button gotoTab2 = null;
    Button gotoTab1 = null;
    Button btn_reset =null;
    TextView mCurrentOil = null;
    TextView mThisTime = null;
    TextView mIELOOP = null;
    TextView mTrip1, mTrip2, mTrip3, mTrip4, mTrip5 = null;
    VerticalProgress oilprogress1, oilprogress2, oilprogress3, oilprogress4, oilprogress5, oilprogress6, oilprogress7, oilprogress8, oilprogress9, oilprogress10,
    oilprogress20, oilprogress30, oilprogress40, oilprogress50, oilprogress60;
    LinearLayout layout1 = null;
    FrameLayout layout2 = null;
    private CanDataBaseDecorder myDecoder;
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.mazda_axela_oil_frag;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if (mActivity.getCanService() != null) {
            mCanbusData  = (CanbusData_Mazda) mActivity.getCanService()
                    .getBaseDecorder().getCanbusData();
        }
        myDecoder= mActivity.getCanService().getBaseDecorder();
        layout1 = findViewById(R.id.axela_oil_info1);
        layout2 = findViewById(R.id.axela_oil_info2);
        btn_reset =findViewById(R.id.btn_reset);
        gotoTab2 = findViewById(R.id.goto_tab2);
        gotoTab2.setOnClickListener(this);
        gotoTab1 = findViewById(R.id.goto_tab1);
        gotoTab1.setOnClickListener(this);
        mCurrentOil = findViewById(R.id.hw_mazda_current_trip);
        mThisTime = findViewById(R.id.hw_mazda_thistime);
        mIELOOP = findViewById(R.id.hw_mazda_ieloop);
        mTrip1 = findViewById(R.id.hw_mazda_trip1);
        mTrip2 = findViewById(R.id.hw_mazda_trip2);
        mTrip3 = findViewById(R.id.hw_mazda_trip3);
        mTrip4 = findViewById(R.id.hw_mazda_trip4);
        mTrip5 = findViewById(R.id.hw_mazda_trip5);
        
        oilprogress1 = findViewById(R.id.oilprogress1);
        oilprogress2 = findViewById(R.id.oilprogress2);
        oilprogress3 = findViewById(R.id.oilprogress3);
        oilprogress4 = findViewById(R.id.oilprogress4);
        oilprogress5 = findViewById(R.id.oilprogress5);
        oilprogress6 = findViewById(R.id.oilprogress6);
        oilprogress7 = findViewById(R.id.oilprogress7);
        oilprogress8 = findViewById(R.id.oilprogress8);
        oilprogress9 = findViewById(R.id.oilprogress9);
        oilprogress10 = findViewById(R.id.oilprogress10);
        oilprogress20 = findViewById(R.id.oilprogress20);
        oilprogress30 = findViewById(R.id.oilprogress30);
        oilprogress40 = findViewById(R.id.oilprogress40);
        oilprogress50 = findViewById(R.id.oilprogress50);
        oilprogress60 = findViewById(R.id.oilprogress60);

        btn_reset.setOnClickListener(this);
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        updateUI();
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanOilType == type) {
            updateUI();
        }
    }

    @Override
    public void onClick(View button) {
        // TODO Auto-generated method stub
        if(button.getId() == R.id.goto_tab1){
            layout1.setVisibility(View.GONE);
            layout2.setVisibility(View.VISIBLE);
            gotoTab1.setBackgroundResource(R.drawable.kmrlong_p);
            gotoTab2.setBackgroundResource(R.drawable.kmrlong_n);
        }
        else if(button.getId() == R.id.goto_tab2){
            layout1.setVisibility(View.VISIBLE);
            layout2.setVisibility(View.GONE);
            gotoTab1.setBackgroundResource(R.drawable.kmrlong_n);
            gotoTab2.setBackgroundResource(R.drawable.kmrlong_p);
        }else if(button.getId() == R.id.btn_reset){
            byte [] cmdArr=new byte[6];
            cmdArr[0]=0x04;
            cmdArr[1]=0x7E;
            cmdArr[2]=0x0A;
            cmdArr[3]=0x00;
            cmdArr[4]=0x1A;
            cmdArr[5]=0x01;
            myDecoder.sendCmdToCan(cmdArr,cmdArr.length);
        }
    }

    private void updateUI(){
        mCurrentOil.setText(String.format("%.1f", (mCanbusData.mCurrentOil/10.0f) )+" L/100KM");
        mThisTime.setText(String.format("%.1f", (mCanbusData.mThisTime/10.0f) )+" L/100KM");
        mIELOOP.setText(String.format("%.1f", (mCanbusData.mIELOOP/10.0f) )+" L/100KM");
        mTrip1.setText(String.format("%.1f", (mCanbusData.mTrip1/10.0f) )+" L/100KM");
        mTrip2.setText(String.format("%.1f", (mCanbusData.mTrip2/10.0f) )+" L/100KM");
        mTrip3.setText(String.format("%.1f", (mCanbusData.mTrip3/10.0f) )+" L/100KM");
        mTrip4.setText(String.format("%.1f", (mCanbusData.mTrip4/10.0f) )+" L/100KM");
        mTrip5.setText(String.format("%.1f", (mCanbusData.mTrip5/10.0f) )+" L/100KM");
        
        oilprogress1.setProgress(mCanbusData.mOilMin1);
        oilprogress2.setProgress(mCanbusData.mOilMin2);
        oilprogress3.setProgress(mCanbusData.mOilMin3);
        oilprogress4.setProgress(mCanbusData.mOilMin4);
        oilprogress5.setProgress(mCanbusData.mOilMin5);
        oilprogress6.setProgress(mCanbusData.mOilMin6);
        oilprogress7.setProgress(mCanbusData.mOilMin7);
        oilprogress8.setProgress(mCanbusData.mOilMin8);
        oilprogress9.setProgress(mCanbusData.mOilMin9);
        oilprogress10.setProgress(mCanbusData.mOilMin10);
        oilprogress20.setProgress(mCanbusData.mOilMin20);
        oilprogress30.setProgress(mCanbusData.mOilMin30);
        oilprogress40.setProgress(mCanbusData.mOilMin40);
        oilprogress50.setProgress(mCanbusData.mOilMin50);
        oilprogress60.setProgress(mCanbusData.mOilMin60);
        
    }
    
    
}
