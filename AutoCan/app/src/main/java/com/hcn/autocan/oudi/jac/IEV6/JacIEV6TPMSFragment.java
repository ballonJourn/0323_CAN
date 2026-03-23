package com.hcn.autocan.oudi.jac.IEV6;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class JacIEV6TPMSFragment extends BaseFragment {

	CanbusData_IEV6 canbusData = null;
	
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
    	canbusData =(CanbusData_IEV6) mActivity.getCanService().getBaseDecorder().getCanbusData();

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
            flpaTextView.setText(canbusData.mFLPress+getString(R.string.kPa));
            frpaTextView.setText(canbusData.mFRPress+getString(R.string.kPa));
            rlpaTextView.setText(canbusData.mRLPress+getString(R.string.kPa));
            rrpaTextView.setText(canbusData.mRRPress+getString(R.string.kPa));
            fltempTextView.setText(canbusData.mFLTemp+getString(R.string.Centigrade));
            frtempTextView.setText(canbusData.mFRTemp+getString(R.string.Centigrade));
            rltempTextView.setText(canbusData.mRLTemp+getString(R.string.Centigrade));
            rrtempTextView.setText(canbusData.mRRTemp+getString(R.string.Centigrade));

            setStatus(canbusData.mFLSensor, R.string.sensor_work_status_invalid, flSensorInvalid);
            setStatus(canbusData.mFRSensor, R.string.sensor_work_status_invalid, frSensorInvalid);
            setStatus(canbusData.mRLSensor, R.string.sensor_work_status_invalid, rlSensorInvalid);
            setStatus(canbusData.mRRSensor, R.string.sensor_work_status_invalid, rrSensorInvalid);
            
            setStatus(canbusData.mFLLowPress, R.string.LowerPressAlarm, flLowPressAlarm);
            setStatus(canbusData.mFRLowPress, R.string.LowerPressAlarm, frLowPressAlarm);
            setStatus(canbusData.mRLLowPress, R.string.LowerPressAlarm, rlLowPressAlarm);
            setStatus(canbusData.mRRLowPress, R.string.LowerPressAlarm, rrLowPressAlarm);
            
            setStatus(canbusData.mFLHighPress, R.string.HighPressAlarm, flHighPressAlarm);
            setStatus(canbusData.mFRHighPress, R.string.HighPressAlarm, frHighPressAlarm);
            setStatus(canbusData.mRLHighPress, R.string.HighPressAlarm, rlHighPressAlarm);
            setStatus(canbusData.mRRHighPress, R.string.HighPressAlarm, rrHighPressAlarm);
            
            setNomalData(flSensorInvalid, canbusData.mFLHighPress, canbusData.mFLLowPress, canbusData.mFLSensor);
            setNomalData(frSensorInvalid, canbusData.mFRHighPress, canbusData.mFRLowPress, canbusData.mFRSensor);
            setNomalData(rlSensorInvalid, canbusData.mRLHighPress, canbusData.mRLLowPress, canbusData.mRLSensor);
            setNomalData(rrSensorInvalid, canbusData.mRRHighPress, canbusData.mRRLowPress, canbusData.mRRSensor);
        }
    }

    private void setNomalData(TextView view, int highPress, int lowPress, int sensor){
    	if((highPress + lowPress + sensor) == 0){
    		view.setText(R.string.jac_tpms_nomal);
    		view.setTextColor(Color.parseColor("#FFFFFF"));
    		view.setVisibility(View.VISIBLE);
    	}
    }
    private void setStatus(int status, int stringId, TextView view){
    	if(status == 1){
    		view.setText(stringId);
    		view.setVisibility(View.VISIBLE);
    	}else{
    		view.setVisibility(View.GONE);
    	}
    }
}
