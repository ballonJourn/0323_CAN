package com.hcn.autocan.raise.hanten;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class HanTenTPMSFragment extends BaseFragment {
	public static boolean DEBUG = true;

	public static final String TAG = "HanTenTPMSFragment";

	private TextView lfState, rfState, lbState, rbState;
	private TextView lfTemp, rfTemp, lbTemp, rbTemp;
	private TextView lfSensor, rfSensor, lbSensor, rbSensor;
	private TextView lfPresure, rfPresure, lbPresure, rbPresure;

	CanbusData_HanTen canbusData_HanTen = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.hiword_hanten_fragment;
	}

	@Override
	protected void initView() {

		lfState = findViewById(R.id.lfstate);
		rfState = findViewById(R.id.rfstate);
		lbState = findViewById(R.id.lbstate);
		rbState = findViewById(R.id.rbstate);

		lfTemp = findViewById(R.id.lftemp);
		rfTemp = findViewById(R.id.rftemp);
		lbTemp = findViewById(R.id.lbtemp);
		rbTemp = findViewById(R.id.rbtemp);

		lfSensor = findViewById(R.id.lfsensor);
		rfSensor = findViewById(R.id.rfsensor);
		lbSensor = findViewById(R.id.lbsensor);
		rbSensor = findViewById(R.id.rbsensor);

		lfPresure = findViewById(R.id.lfpresure);
		rfPresure = findViewById(R.id.rfpresure);
		lbPresure = findViewById(R.id.lbpresure);
		rbPresure = findViewById(R.id.rbpresure);
	}

	@Override
	protected void initData(Bundle arguments) {

		canbusData_HanTen = (CanbusData_HanTen) mActivity.getCanService()
				.getBaseDecorder().getCanbusData();

		refreshView();
	}

	@Override
	public void Refresh(int type, int canID) {
		Log.d(TAG, "Refresh");
		refreshView();

	}

	private void refreshView() {

		if (DEBUG) 
			
			Log.d(TAG, "mTpmsLFState = " + canbusData_HanTen.mTpmsLFState
					+ "mTpmsRFState" + canbusData_HanTen.mTpmsRFState
					+"mTpmsLFSenser" + canbusData_HanTen.mTpmsLFSenser);

		switch (canbusData_HanTen.mTpmsLFState) {
		case 6:
			lfState.setBackgroundColor(Color.RED);
			lfSensor.setText(getString(R.string.ras_hanten_bad_state));
			break;
		case 4:
			lfState.setBackgroundColor(Color.WHITE);
			lfSensor.setText(getString(R.string.ras_hanten_low_state));
			break;
		case 2:
			lfState.setBackgroundColor(Color.GREEN);
			lfSensor.setText(getString(R.string.ras_hanten_high_state));
			break;
		//无效传感器
		case 0x0c:
			lfSensor.setText(getString(R.string.ras_hanten_bad_sensor));
			break;
		//传感器电量低
		case 0x0A:
			lfSensor.setText(getString(R.string.ras_hanten_low_sensor));
			break;
		//传感器丢失
		case 0x08:
			lfSensor.setText(getString(R.string.ras_hanten_lost_sensor));
			break;
		default:
			break;
		}

		switch (canbusData_HanTen.mTpmsRFState) {
		case 6:
			rfState.setBackgroundColor(Color.RED);
			rfSensor.setText(getString(R.string.ras_hanten_bad_state));
			
			break;
		case 4:
			rfState.setBackgroundColor(Color.WHITE);
			rfSensor.setText(getString(R.string.ras_hanten_low_state));
			break;
		case 2:
			rfState.setBackgroundColor(Color.GREEN);
			rfSensor.setText(getString(R.string.ras_hanten_high_state));
			break;
			//无效传感器
		case 0x0c:
			rfSensor.setText(getString(R.string.ras_hanten_bad_sensor));
			break;
		//传感器电量低
		case 0x0A:
			rfSensor.setText(getString(R.string.ras_hanten_low_sensor));
			break;
		//传感器丢失
		case 0x08:
			rfSensor.setText(getString(R.string.ras_hanten_lost_sensor));
			break;
		default:
			break;
		}

		switch (canbusData_HanTen.mTpmsLBState) {
		case 6:
			lbState.setBackgroundColor(Color.RED);
			lbSensor.setText(getString(R.string.ras_hanten_bad_state));
			break;
		case 4:
			lbState.setBackgroundColor(Color.WHITE);
			lbSensor.setText(getString(R.string.ras_hanten_low_state));
			break;
		case 2:
			lbState.setBackgroundColor(Color.GREEN);
			lbSensor.setText(getString(R.string.ras_hanten_high_state));
			break;
		case 0x0c:
			lbSensor.setText(getString(R.string.ras_hanten_bad_sensor));
			break;
		//传感器电量低
		case 0x0A:
			lbSensor.setText(getString(R.string.ras_hanten_low_sensor));
			break;
		//传感器丢失
		case 0x08:
			lbSensor.setText(getString(R.string.ras_hanten_lost_sensor));
			break;
		default:
			break;
		}

		switch (canbusData_HanTen.mTpmsRBState) {
		case 6:
			rbState.setBackgroundColor(Color.RED);
			rbSensor.setText(getString(R.string.ras_hanten_bad_state));
			break;
		case 4:
			rbState.setBackgroundColor(Color.WHITE);
			rbSensor.setText(getString(R.string.ras_hanten_low_state));
			break;
		case 2:
			rbState.setBackgroundColor(Color.GREEN);
			rbSensor.setText(getString(R.string.ras_hanten_high_state));
			break;
		case 0x0c:
			rbSensor.setText(getString(R.string.ras_hanten_bad_sensor));
			break;
		//传感器电量低
		case 0x0A:
			rbSensor.setText(getString(R.string.ras_hanten_low_sensor));
			break;
		//传感器丢失
		case 0x08:
			rbSensor.setText(getString(R.string.ras_hanten_lost_sensor));
			break;
		default:
			break;
		}

		if (canbusData_HanTen.mTpmsLFPres < 20) {
			lfTemp.setText((int) canbusData_HanTen.mTpmsLFPres
					+ getString(R.string.kPa));
		} else {
			lfTemp.setText("--");
		}

		if (canbusData_HanTen.mTpmsRFPres < 20) {
			rfTemp.setText((int) canbusData_HanTen.mTpmsRFPres
					+ getString(R.string.kPa));
		} else {
			rfTemp.setText("--");
		}

		if (canbusData_HanTen.mTpmsLBFPres < 20) {
			lbTemp.setText((int) canbusData_HanTen.mTpmsLBFPres
					+ getString(R.string.kPa));
		} else {
			lbTemp.setText("--");
		}

		if (canbusData_HanTen.mTpmsRBPres < 20) {
			rbTemp.setText((int) canbusData_HanTen.mTpmsRBPres
					+ getString(R.string.kPa));
		} else {
			lbTemp.setText("--");
		}
		lfPresure.setText(canbusData_HanTen.mTpmsLFTmp + "°C");
		rfPresure.setText(canbusData_HanTen.mTpmsRFTmp + "°C");
		lbPresure.setText(canbusData_HanTen.mTpmsLBTmp + "°C");
		rbPresure.setText(canbusData_HanTen.mTpmsRBTmp + "°C");
	}

}
