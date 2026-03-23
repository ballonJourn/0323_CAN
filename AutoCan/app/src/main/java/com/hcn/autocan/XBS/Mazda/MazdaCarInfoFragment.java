package com.hcn.autocan.XBS.Mazda;

import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class MazdaCarInfoFragment extends BaseFragment {

	private TextView mAvgSpeed = null;
	private TextView mCurConsum = null;
	private TextView mAvgOil = null;
	private TextView mContiMile = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.xbs_car_info;
	}

	@Override
	protected void initView() {
		mAvgSpeed = (TextView) findViewById(R.id.avg_speed);
		mCurConsum = (TextView) findViewById(R.id.cur_consum);
		mAvgOil = (TextView) findViewById(R.id.avg_oil);
		mContiMile = (TextView) findViewById(R.id.conti_mile);
		Update();

	}

	@Override
	protected void initData(Bundle arguments) {

	}

	@Override
	public void Refresh(int type, int canID) {
		Update();
	}

	public void onPause() {
		super.onPause();
	}

	protected void Update() {

		if (mActivity.getCanService() == null) {
			return;
		}
		Mazda_CanbusData mCanbusData = (Mazda_CanbusData) mActivity
				.getCanService().getBaseDecorder().getCanbusData();
		if (mCanbusData.m_fAveSpeed == 0xFF) {
			mAvgSpeed.setText("--");
		} else {
			mAvgSpeed.setText(mCanbusData.m_fAveSpeed + "km/h");
		}

		if (mCanbusData.m_CurrentCousum == 0xFFFF
				|| mCanbusData.m_CurrentCousum == 0xFFFE) {
			mCurConsum.setText("--.--");
		} else {
			String curCousum = String.format("%.1f L/100KM",
					mCanbusData.m_CurrentCousum);
			mCurConsum.setText(curCousum);
		}

		if (mCanbusData.m_fAveCousum == 0xFFFF
				|| mCanbusData.m_fAveCousum == 0xFFFE) {
			mAvgOil.setText("--.--");
		} else {
			String aveCousum = String.format("%.1f L/100KM",
					mCanbusData.m_fAveCousum);
			mAvgOil.setText(aveCousum);
		}

		if (mCanbusData.m_fCruisingRange == 0xFFFF) {
			mContiMile.setText("--");
		} else {
			mContiMile.setText(mCanbusData.m_fCruisingRange + "km");
		}
	}

}
