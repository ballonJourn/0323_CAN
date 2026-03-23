package com.hcn.autocan.SimpleSoft.FIAT15Doblo;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class FIAT_15Doblo_Oil_Fragment extends BaseFragment {
	private TextView mTvCurrentOilValue = null;
	private TextView mTvCurrentDistanceValue = null;

	private TextView mTvTripAOilValue = null;
	private TextView mTvTripADistanceValue = null;
	private TextView mTvTripASpeedValue = null;
	private TextView mTvTripATimeValue = null;

	private LinearLayout mLayoutTripB=null;
	private ImageView mDivider2=null;
	private TextView mTvTripBOilValue = null;
	private TextView mTvTripBDistanceValue = null;
	private TextView mTvTripBSpeedValue = null;
	private TextView mTvTripBTimeValue = null;
	CanbusData_15Doblo mCanbusData=null;
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.doblo15oil;
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanOilType==type) {
			RefreshAll();
		}
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mCanbusData = (CanbusData_15Doblo) (mActivity
				.getCanService().getBaseDecorder().getCanbusData());
		mTvCurrentOilValue = findViewById(R.id.currentOilValue);
		mTvCurrentDistanceValue = findViewById(R.id.currentDistanceValue);

		mTvTripAOilValue = findViewById(R.id.TripAOilValue);
		mTvTripADistanceValue = findViewById(R.id.TripADistanceValue);
		mTvTripASpeedValue = findViewById(R.id.TripASpeedValue);
		mTvTripATimeValue = findViewById(R.id.TripATimeValue);

		mLayoutTripB=findViewById(R.id.TripBData);
		mDivider2=findViewById(R.id.divider2);
		mTvTripBOilValue = findViewById(R.id.TripBOilValue);
		mTvTripBDistanceValue = findViewById(R.id.TripBDistanceValue);
		mTvTripBSpeedValue = findViewById(R.id.TripBSpeedValue);
		mTvTripBTimeValue = findViewById(R.id.TripBTimeValue);
		mCanbusData.mShowOilPage=true;
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		RefreshAll();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {
			mCanbusData.mShowOilPage=false;
		}else{
			mCanbusData.mShowOilPage=true;
			RefreshAll();
		}
	}

	public void RefreshAll() {
		
		StringBuilder string = null;
		
		//响应设置DisplayTripB
		if (mCanbusData.itemData[CanbusData_15Doblo.DisplayTripB][6]==0x01) {
			mLayoutTripB.setVisibility(View.VISIBLE);
			mDivider2.setVisibility(View.VISIBLE);
		}else{
			mLayoutTripB.setVisibility(View.GONE);
			mDivider2.setVisibility(View.GONE);
		}
		
		if (mCanbusData.mCurrentOil == -1) {
			mTvCurrentOilValue.setText("--");
		} else {
			string = new StringBuilder(String.format("%02.02f",
					mCanbusData.mCurrentOil));
			string.append(mCanbusData.mUnitValue == 0x01 ? " L/100KM"
					: " L/100MP");
			mTvCurrentOilValue.setText(string.toString());
		}

		if (mCanbusData.mCanDriverDistance == -1) {
			mTvCurrentDistanceValue.setText("--");
		} else {
			string = new StringBuilder(String.format("%d",
					mCanbusData.mCanDriverDistance));
			string.append(mCanbusData.mUnitValue == 0x01 ? " KM" : " MP");
			mTvCurrentDistanceValue.setText(string.toString());
		}
		// TripA
		if (mCanbusData.mTripAOil == -1) {
			mTvTripAOilValue.setText("--");
		} else {
			string = new StringBuilder(String.format("%02.02f",
					mCanbusData.mTripAOil));
			string.append(mCanbusData.mUnitValue == 0x01 ? " L/100KM"
					: " L/100MP");
			mTvTripAOilValue.setText(string.toString());
		}

		if (mCanbusData.mTripASpeed == -1) {
			mTvTripASpeedValue.setText("--");
		} else {
			string = new StringBuilder(String.format("%d",
					mCanbusData.mTripASpeed));
			string.append(mCanbusData.mUnitValue == 0x01 ? " KM/H" : " MP/H");
			mTvTripASpeedValue.setText(string.toString());
		}

		if (mCanbusData.mTripADistance == -1) {
			mTvTripADistanceValue.setText("--");
		} else {
			string = new StringBuilder(String.format("%.1f",
					mCanbusData.mTripADistance));
			string.append(mCanbusData.mUnitValue == 0x01 ? " KM" : " MP");
			mTvTripADistanceValue.setText(string.toString());
		}

		if (mCanbusData.mTripATime == -1) {
			mTvTripATimeValue.setText("--:--");
		} else {
			string = new StringBuilder(String.format("%02dH:%02dM",
					mCanbusData.mTripATime / 60, mCanbusData.mTripATime % 60));
			mTvTripATimeValue.setText(string.toString());
		}

		// TripB
		if (mCanbusData.mTripBOil == -1) {
			mTvTripBOilValue.setText("--");
		} else {
			string = new StringBuilder(String.format("%02.02f",
					mCanbusData.mTripBOil));
			string.append(mCanbusData.mUnitValue == 0x01 ? " L/100KM"
					: " L/100MP");
			mTvTripBOilValue.setText(string.toString());
		}

		if (mCanbusData.mTripBSpeed == -1) {
			mTvTripBSpeedValue.setText("--");
		} else {
			string = new StringBuilder(String.format("%d",
					mCanbusData.mTripBSpeed));
			string.append(mCanbusData.mUnitValue == 0x01 ? " KM/H" : " MP/H");
			mTvTripBSpeedValue.setText(string.toString());
		}

		if (mCanbusData.mTripBDistance == -1) {
			mTvTripBDistanceValue.setText("--");
		} else {
			string = new StringBuilder(String.format("%.1f",
					mCanbusData.mTripBDistance));
			string.append(mCanbusData.mUnitValue == 0x01 ? " KM" : " MP");
			mTvTripBDistanceValue.setText(string.toString());
		}

		if (mCanbusData.mTripBTime == -1) {
			mTvTripBTimeValue.setText("--:--");
		} else {
			string = new StringBuilder(String.format("%02dH:%02dM",
					mCanbusData.mTripBTime / 60, mCanbusData.mTripBTime % 60));
			mTvTripBTimeValue.setText(string.toString());
		}
	}
}
