package com.hcn.autocan.bnr.zotye;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class BnrCarInfoFragment extends BaseFragment implements
		OnClickListener {
	private BnrZotyeCanData mCanbusData = null;
	private TextView mDriver_belt;
	private TextView mPassenger_belt;
	private TextView mTemperature;
	private TextView mBattery;
	private TextView mEsp;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.zotye_info_layout;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mCanbusData = (BnrZotyeCanData) mActivity.getCanService()
				.getBaseDecorder().getCanbusData();
		mTemperature = (TextView)findViewById(R.id.temperature);
		mDriver_belt = (TextView)findViewById(R.id.driver_belt);
		mPassenger_belt = (TextView)findViewById(R.id.passenger_belt);
		mBattery = (TextView)findViewById(R.id.battery);
		mEsp = (TextView)findViewById(R.id.esp);

	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		// ShowPage();
		UpdatePage();
	}

	protected void SetViewTextByID(int id, String textsource) {
		TextView view = findViewById(id);
		if (view != null) {
			view.setText(textsource);
		}
	}

	public void UpdatePage() {
		if (mCanbusData.driver_belt == 1) {
			mDriver_belt.setText(getResources().getString(R.string.belt_no));
			mDriver_belt.setTextColor(getResources().getColor(R.color.red));
		} else {
			mDriver_belt.setText(getResources().getString(R.string.belt_ok));
			mDriver_belt.setTextColor(getResources().getColor(R.color.white));
		}
		if (mCanbusData.passenger_belt == 1) {
			mPassenger_belt.setText(getResources().getString(R.string.belt_no));
			mPassenger_belt.setTextColor(getResources().getColor(R.color.red));
		} else {
			mPassenger_belt.setText(getResources().getString(R.string.belt_ok));
			mPassenger_belt
					.setTextColor(getResources().getColor(R.color.white));
		}
		
		if(mCanbusData.temperature == 1){
			mTemperature.setText(getResources().getString(R.string.hw_gm_warn));
			mTemperature.setTextColor(getResources().getColor(R.color.red));
		}else{
			mTemperature.setText(getResources().getString(R.string.bnr_jp_nomal));
			mTemperature.setTextColor(getResources().getColor(R.color.white));
		}
		
		if(mCanbusData.battery == 1){
			mBattery.setText(getResources().getString(R.string.hw_gm_warn));
			mBattery.setTextColor(getResources().getColor(R.color.red));
		}else{
			mBattery.setText(getResources().getString(R.string.bnr_jp_nomal));
			mBattery.setTextColor(getResources().getColor(R.color.white));
		}
		
		if(mCanbusData.esp == 1){
			mEsp.setText(getResources().getString(R.string.hw_mzd_conset_on));
			mEsp.setTextColor(getResources().getColor(R.color.white));
		}else{
			mEsp.setText(getResources().getString(R.string.hw_mzd_conset_off));
			mEsp.setTextColor(getResources().getColor(R.color.white));
		}
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {

		} else {
			UpdatePage();
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanCarInfo == type) {
			UpdatePage();
		}
	}

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		switch (v.getId()) {

		}
	}
}
