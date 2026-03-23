package com.hcn.autocan.oudi.jac;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class JacTPMSFragment extends BaseFragment {

	CanbusData_Jac canbusData = null;
	
	private TextView flpaTextView = null;
	private TextView fltempTextView = null;

	private TextView frpaTextView = null;
	private TextView frtempTextView = null;

	private TextView rlpaTextView = null;
	private TextView rltempTextView = null;

	private TextView rrpaTextView = null;
	private TextView rrtempTextView = null;

	private TextView flLowPressAlarm = null;
	private TextView frLowPressAlarm = null;
	private TextView rlLowPressAlarm = null;
	private TextView rrLowPressAlarm = null;
	
	private TextView flHighPressAlarm = null;
	private TextView frHighPressAlarm = null;
	private TextView rlHighPressAlarm = null;
	private TextView rrHighPressAlarm = null;
	
	private TextView flSensorInvalid = null;
	private TextView frSensorInvalid = null;
	private TextView rlSensorInvalid = null;
	private TextView rrSensorInvalid = null;
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.oudi_changan_tpms_fragment;
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub

        Refresh(CanBaseData.CanTPMSType, 0x00);
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
    	canbusData =(CanbusData_Jac) mActivity.getCanService().getBaseDecorder().getCanbusData();

        flpaTextView = findViewById(R.id.flpa);
        fltempTextView = findViewById(R.id.fltemp);

        frpaTextView = findViewById(R.id.frpa);
        frtempTextView = findViewById(R.id.frtemp);

        rlpaTextView = findViewById(R.id.rlpa);
        rltempTextView = findViewById(R.id.rltemp);

        rrpaTextView = findViewById(R.id.rrpa);
        rrtempTextView = findViewById(R.id.rrtemp);
        
        flLowPressAlarm = findViewById(R.id.flLowPress);
        frLowPressAlarm = findViewById(R.id.frLowPress);
        rlLowPressAlarm = findViewById(R.id.rlLowPress);
        rrLowPressAlarm = findViewById(R.id.rrLowPress);
        
        flHighPressAlarm = findViewById(R.id.flHighPress);
        frHighPressAlarm = findViewById(R.id.frHighPress);
        rlHighPressAlarm = findViewById(R.id.rlHighPress);
        rrHighPressAlarm = findViewById(R.id.rrHighPress);
        
        flSensorInvalid = findViewById(R.id.flTempAbnomal);
    	frSensorInvalid = findViewById(R.id.frTempAbnomal);
    	rlSensorInvalid = findViewById(R.id.rlTempAbnomal);
    	rrSensorInvalid = findViewById(R.id.rrTempAbnomal);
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
            flpaTextView.setText(canbusData.mFLPress+getString(R.string.bar));
            frpaTextView.setText(canbusData.mFRPress+getString(R.string.bar));
            rlpaTextView.setText(canbusData.mRLPress+getString(R.string.bar));
            rrpaTextView.setText(canbusData.mRRPress+getString(R.string.bar));
            fltempTextView.setText(canbusData.mFLTemp+getString(R.string.Centigrade));
            frtempTextView.setText(canbusData.mFRTemp+getString(R.string.Centigrade));
            rltempTextView.setText(canbusData.mRLTemp+getString(R.string.Centigrade));
            rrtempTextView.setText(canbusData.mRRTemp+getString(R.string.Centigrade));

            setStatus(canbusData.mFLException, flSensorInvalid);
            setStatus(canbusData.mFRException, frSensorInvalid);
            setStatus(canbusData.mRLException, rlSensorInvalid);
            setStatus(canbusData.mRRException, rrSensorInvalid);
            
        }
    }

    private void setStatus(int status, TextView view){
        view.setTextSize(18);
    	if(status == 0){
    		view.setText(R.string.jac_tpms_system_nomal);
    		view.setTextColor(Color.parseColor("#FFFFFF"));
    		view.setVisibility(View.VISIBLE);
    	}else if(status == 1){
    		view.setText(R.string.jac_tpms_red_warning);
    		view.setTextColor(Color.parseColor("#FF0000"));
    		view.setVisibility(View.VISIBLE);
    	}else if(status == 2){
    		view.setText(R.string.jac_tpms_flash_warning);
    		view.setTextColor(Color.parseColor("#FF0000"));
    		view.setVisibility(View.VISIBLE);
    	}else if(status == 3){
    		view.setText(R.string.jac_tpms_yellow_warning);
    		view.setTextColor(Color.parseColor("#FFFF00"));
    		view.setVisibility(View.VISIBLE);
    	}else{
    		view.setVisibility(View.GONE);
    	}
    }
}
