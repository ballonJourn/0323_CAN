package com.hcn.autocan.hiworld.baic;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class Baic_CarInfoFragment extends BaseFragment implements View.OnClickListener,View.OnTouchListener{

	private TextView LeftLight, RightLight, FlashLight;
	CanbusData_Baic mCanbusData = null;
	@Override
	public boolean onTouch(View arg0, MotionEvent arg1) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void onClick(View arg0) {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.baic_car_info_fragment;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		LeftLight = findViewById(R.id.LeftLight);
		RightLight = findViewById(R.id.RightLight);
		FlashLight = findViewById(R.id.FlashLight);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		Refresh(CanBaseData.CanCarInfo, 0);
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		mCanbusData=(CanbusData_Baic) mActivity.getCanService().getBaseDecorder().getCanbusData();
		if(type == CanBaseData.CanCarInfo){
			int leftId = mCanbusData.LeftLight == 1?R.string.ON:R.string.OFF;
			LeftLight.setText(getString(R.string.left_light) + getString(leftId));
			int rightId = mCanbusData.RightLight == 1?R.string.ON:R.string.OFF;
			RightLight.setText(getString(R.string.right_light) + getString(rightId));
			int flashId = mCanbusData.FlashLight == 1?R.string.ON:R.string.OFF;
			FlashLight.setText(getString(R.string.flash_light_580) + getString(flashId));
		}
	}
	
}
