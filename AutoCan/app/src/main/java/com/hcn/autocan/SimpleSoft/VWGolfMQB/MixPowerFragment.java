package com.hcn.autocan.SimpleSoft.VWGolfMQB;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.hiworld.VWGolfMQB.CanbusData_VWGolfMQB_Hiwold;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import java.util.Locale;

public class MixPowerFragment extends BaseFragment implements View.OnClickListener{

	CanbusData_VWGolfMQB_Hiwold mCanbusData = null;
	TextView power_page1, power_page2, power_page3;
	TextView m1PowerUse, m1AvailableTrip, m2PowerUse, m2AvailableTrip, m3PowerUse, m3AvailableTrip;
	View page1, page2, page3;
	TextView mAvailablePower,mPowerStream,mBeenTrip,mCleanTrip,mCleanScale,mCurrentBattery;
	Button emode, mixPower, batteryKeep, batteryCharge, gteMode;
	Drawable highLight;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.layout_mix_power_frag;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if(mActivity.getCanService() != null){
            mCanbusData = (CanbusData_VWGolfMQB_Hiwold) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
		
		highLight = getResources().getDrawable(R.drawable.progress_p);
		highLight.setBounds(0, 0, 100, 5);
		
		power_page1 = findViewById(R.id.power_page1);
		power_page1.setOnClickListener(this);
		power_page2 = findViewById(R.id.power_page2);
		power_page2.setOnClickListener(this);
		power_page3 = findViewById(R.id.power_page3);
		power_page3.setOnClickListener(this);
		//西班牙语适配
		Locale currentLocale = getResources().getConfiguration().locale;
		String language = currentLocale.getLanguage();

		if (language.equals("es")) {
			power_page1.setTextSize(25);
			power_page2.setTextSize(25);
			power_page3.setTextSize(25);
		}
		m1PowerUse = findViewById(R.id.m1PowerUse);
		m1AvailableTrip = findViewById(R.id.m1AvailableTrip);
		m2PowerUse = findViewById(R.id.m2PowerUse);
		m2AvailableTrip = findViewById(R.id.m2AvailableTrip);
		m3PowerUse = findViewById(R.id.m3PowerUse);
		m3AvailableTrip = findViewById(R.id.m3AvailableTrip);
		page1 = findViewById(R.id.page1);
		page2 = findViewById(R.id.page2);
		page3 = findViewById(R.id.page3);
		mAvailablePower = findViewById(R.id.mAvailablePower);
		mPowerStream = findViewById(R.id.mPowerStream);
		mBeenTrip = findViewById(R.id.mBeenTrip);
		mCleanTrip = findViewById(R.id.mCleanTrip);
		mCleanScale = findViewById(R.id.mCleanScale);
		mCurrentBattery = findViewById(R.id.mCurrentBattery);
		
		emode = findViewById(R.id.emode);
		emode.setOnClickListener(this);
		mixPower = findViewById(R.id.mixPower);
		mixPower.setOnClickListener(this);
		batteryKeep = findViewById(R.id.batteryKeep);
		batteryKeep.setOnClickListener(this);
		batteryCharge = findViewById(R.id.batteryCharge);
		batteryCharge.setOnClickListener(this);
		gteMode = findViewById(R.id.gteMode);
		gteMode.setOnClickListener(this);
		
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(type == CanBaseData.CanSetUIType2){
			updateData();
		}
	}

	private void updateData(){
		m1PowerUse.setText(mCanbusData.m1PowerUse+"kWh/100km");
		if(mCanbusData.m1AvailableTrip == 0xFFFF)
			m1AvailableTrip.setText("--");
		else
			m1AvailableTrip.setText(mCanbusData.m1AvailableTrip+"km");
		
		m2PowerUse.setText(mCanbusData.m2PowerUse+"kWh/100km");
		if(mCanbusData.m2AvailableTrip == 0xFFFF)
			m2AvailableTrip.setText("--");
		else
			m2AvailableTrip.setText(mCanbusData.m2AvailableTrip+"km");

		m3PowerUse.setText(mCanbusData.m3PowerUse+"kWh/100km");
		if(mCanbusData.m3AvailableTrip == 0xFFFF)
			m3AvailableTrip.setText("--");
		else
			m3AvailableTrip.setText(mCanbusData.m3AvailableTrip+"km");

		if(mCanbusData.mAvailablePower == 0xFFFF)
			mAvailablePower.setText("--");
		else
			mAvailablePower.setText(mCanbusData.mAvailablePower+"km");
		
		if(mCanbusData.mPowerStream == 0)
			mPowerStream.setText("--");
		else if(mCanbusData.mPowerStream == 1)
			mPowerStream.setText(getString(R.string.charge));
		else if(mCanbusData.mPowerStream == 2)
			mPowerStream.setText(getString(R.string.engine_driven));
		else if(mCanbusData.mPowerStream == 3)
			mPowerStream.setText(getString(R.string.engine_recycle));
		else if(mCanbusData.mPowerStream == 4)
			mPowerStream.setText(getString(R.string.electric_motor_stop));
		else if(mCanbusData.mPowerStream == 5)
			mPowerStream.setText(getString(R.string.electric_motor_driven));
		else if(mCanbusData.mPowerStream == 6)
			mPowerStream.setText(getString(R.string.electric_motor_recycle));
		else if(mCanbusData.mPowerStream == 7)
			mPowerStream.setText(getString(R.string.both_driven));
		
		if(mCanbusData.mBeenTrip == 0xFFFF)
			mBeenTrip.setText("--");
		else
			mBeenTrip.setText(mCanbusData.mBeenTrip+"km");
		
		if(mCanbusData.mCleanTrip == 0xFFFF)
			mCleanTrip.setText("--");
		else
			mCleanTrip.setText(mCanbusData.mCleanTrip+"km");
		
		mCleanScale.setText(mCanbusData.mCleanScale+"%");
		mCurrentBattery.setText(mCanbusData.mCurrentBattery+"%");
		
		if(mCanbusData.hasEMODE == 1)
			emode.setVisibility(View.VISIBLE);
		else
			emode.setVisibility(View.GONE);
		
		if(mCanbusData.hasMixPower == 1)
			mixPower.setVisibility(View.VISIBLE);
		else
			mixPower.setVisibility(View.GONE);
		
		if(mCanbusData.hasBatteryKeep == 1)
			batteryKeep.setVisibility(View.VISIBLE);
		else
			batteryKeep.setVisibility(View.GONE);
		
		if(mCanbusData.hasBatteryCharge == 1)
			batteryCharge.setVisibility(View.VISIBLE);
		else
			batteryCharge.setVisibility(View.GONE);
		
		if(mCanbusData.hasGTEMode == 1)
			gteMode.setVisibility(View.VISIBLE);
		else
			gteMode.setVisibility(View.GONE);
		
		if(mCanbusData.mEMODE == 1)
			emode.setBackgroundResource(R.drawable.air_btn_bg_1);
		else
			emode.setBackgroundResource(R.drawable.air_btn_bg);
		
		if(mCanbusData.mMixPower == 1)
			mixPower.setBackgroundResource(R.drawable.air_btn_bg_1);
		else
			mixPower.setBackgroundResource(R.drawable.air_btn_bg);
		
		if(mCanbusData.mBatteryKeep == 1)
			batteryKeep.setBackgroundResource(R.drawable.air_btn_bg_1);
		else
			batteryKeep.setBackgroundResource(R.drawable.air_btn_bg);
		
		if(mCanbusData.mBatteryCharge == 1)
			batteryCharge.setBackgroundResource(R.drawable.air_btn_bg_1);
		else
			batteryCharge.setBackgroundResource(R.drawable.air_btn_bg);
		
		if(mCanbusData.mGTEMode == 1)
			gteMode.setBackgroundResource(R.drawable.air_btn_bg_1);
		else
			gteMode.setBackgroundResource(R.drawable.air_btn_bg);
	}

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		switch(v.getId()){
		case R.id.power_page1:
			power_page1.setCompoundDrawables(null, null, null, highLight);
			power_page2.setCompoundDrawables(null, null, null, null);
			power_page3.setCompoundDrawables(null, null, null, null);
			page1.setVisibility(View.VISIBLE);
			page2.setVisibility(View.GONE);
			page3.setVisibility(View.GONE);
			break;
		case R.id.power_page2:
			power_page1.setCompoundDrawables(null, null, null, null);
			power_page2.setCompoundDrawables(null, null, null, highLight);
			power_page3.setCompoundDrawables(null, null, null, null);
			page1.setVisibility(View.GONE);
			page2.setVisibility(View.VISIBLE);
			page3.setVisibility(View.GONE);
			break;
		case R.id.power_page3:
			power_page1.setCompoundDrawables(null, null, null, null);
			power_page2.setCompoundDrawables(null, null, null, null);
			power_page3.setCompoundDrawables(null, null, null, highLight);
			page1.setVisibility(View.GONE);
			page2.setVisibility(View.GONE);
			page3.setVisibility(View.VISIBLE);
			break;
		case R.id.emode:
			sendDatatoCan(0x20);
			break;
		case R.id.mixPower:
			sendDatatoCan(0x21);
			break;
		case R.id.batteryKeep:
			sendDatatoCan(0x22);
			break;
		case R.id.batteryCharge:
			sendDatatoCan(0x23);
			break;
		case R.id.gteMode:
			break;
		
		}
	}
	
	private void sendDatatoCan(int cmd){
		byte[] data = new byte[5];
		data[0] = 0x03;
		data[1] = (byte) 0x8B;
		data[2] = (byte) cmd;
		data[3] = 0x00;
		data[4] = 0x00;
		if(data != null){
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            data = null;
        }
	}
}
