package com.hcn.autocan.bnr.zotye;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class BnrPEPSInfoFragment extends BaseFragment implements
		OnClickListener {
	private BnrZotyeCanData mCanbusData = null;
	private TextView mPepsInfo;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.zotye_peps_layout;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mCanbusData = (BnrZotyeCanData) mActivity.getCanService()
				.getBaseDecorder().getCanbusData();
		mPepsInfo = (TextView) findViewById(R.id.peps_info);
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
		if (3 == mCanbusData.ICUAlarm) {
			mPepsInfo.setText(getResources().getString(
					R.string.no_key_detected));
		} else if (4 == mCanbusData.ICUAlarm) {
			mPepsInfo.setText(getResources().getString(
					R.string.no_key_detected));
		} else if (5 == mCanbusData.ICUAlarm) {
			mPepsInfo.setText(getResources().getString(
					R.string.hw_ford_key_power_low));
		} else if (1 == mCanbusData.ICUInd) {
			mPepsInfo.setText(getResources().getString(
					R.string.press_the_start_button_at_the_end_of_the_key));
		} else if (2 == mCanbusData.ICUInd) {
			mPepsInfo.setText(getResources().getString(
					R.string.change_to_N_or_P_gear_to_start));
		} else if (3 == mCanbusData.ICUInd) {
			mPepsInfo.setText(getResources().getString(
					R.string.clutch_and_press_start_button));
		} else if (4 == mCanbusData.ICUInd) {
			mPepsInfo.setText(getResources().getString(
					R.string.brake_and_press_start_button));
		} else if (5 == mCanbusData.ICUInd) {
			mPepsInfo.setText(getResources().getString(
					R.string.change_to_P_gear_press_start_button));
		} else if (6 == mCanbusData.ICUInd) {
			mPepsInfo.setText(getResources().getString(
					R.string.press_start_button_change_to_N_gear_to_start));
		} else if (7 == mCanbusData.ICUInd) {
			mPepsInfo.setText(getResources().getString(
					R.string.press_start_button_to_start));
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
		if (CanBaseData.CanWanrType == type) {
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
