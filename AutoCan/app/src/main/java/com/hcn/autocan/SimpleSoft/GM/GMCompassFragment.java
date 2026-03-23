package com.hcn.autocan.SimpleSoft.GM;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class GMCompassFragment extends BaseFragment{
	private LinearLayout mAreaLayout=null;
	private LinearLayout mCalibrationLayout=null;
	private LinearLayout mCalibrate_state=null;
	private TextView mAreaTextView=null;
	private TextView mAngleTextView=null;
	CanbusData_GM mCanbusData =null;
	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mAreaLayout=findViewById(R.id.area_layout);
		mCalibrationLayout=findViewById(R.id.calibration);
		mCalibrate_state=findViewById(R.id.calibrate_state);
		mAreaTextView=findViewById(R.id.area);
		mAngleTextView=findViewById(R.id.angle);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mCanbusData=(CanbusData_GM)mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		if (mCanbusData!=null) {
			Refresh(0x00, 0xD2);
		}
	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.civic12compass;//使用12思域layout
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (canID==0xD2) {//指南针
			mAreaTextView.setText(String.format("[%s %d]", mActivity.getResources().getString(R.string.Area),mCanbusData.mCompassArea));
			mAngleTextView.setText(String.format("%d°", (int)mCanbusData.mCompassAngle));
			if (mCanbusData.mCompassState==0x00) {
				mCalibrate_state.setVisibility(View.GONE);
			}else {
				mCalibrate_state.setVisibility(View.VISIBLE);
			}
		}
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {
			
		}else {
			if (mCanbusData!=null) {
				Refresh(0x00, 0xD2);
			}
		}
	}
}
