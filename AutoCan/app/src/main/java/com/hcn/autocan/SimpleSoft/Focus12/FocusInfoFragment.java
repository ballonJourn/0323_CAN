package com.hcn.autocan.SimpleSoft.Focus12;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class FocusInfoFragment extends BaseFragment {
	private TextView mEngineNotHot = null;
	private TextView mAnticipation = null;
	private TextView mSpeed = null;
	private CanbusData_Focus mData_Focus = null;

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mEngineNotHot = findViewById(R.id.EngineNotHot);
		mAnticipation = findViewById(R.id.Anticipation);
		mSpeed = findViewById(R.id.Speed);
		if (mActivity.getCanService() != null) {
			mData_Focus = (CanbusData_Focus) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}
		Update();
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub

	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.focus_info_fragment;
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (type==CanBaseData.CanSetUIType1) {
			Update();
		}
	}
	
	public void Update(){
		if (mData_Focus != null) {
			switch (mData_Focus.mAnticipation) {
			case 0x00:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_0);
				mAnticipation.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			case 0x01:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_1);
				mAnticipation.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			case 0x02:
			case 0x06:
			case 0x07:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_2);
				mAnticipation.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			case 0x03:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_3);
				mAnticipation.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);}
				break;
			case 0x04:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_4);
				mAnticipation.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			case 0x05:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_5);
				mAnticipation.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			default:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_0);
				mAnticipation.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			}
			switch (mData_Focus.mSpeed) {
			case 0x00:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_0);
				mSpeed.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			case 0x01:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_1);
				mSpeed.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			case 0x02:
			case 0x06:
			case 0x07:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_2);
				mSpeed.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			case 0x03:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_3);
				mSpeed.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);}
				break;
			case 0x04:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_4);
				mSpeed.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			case 0x05:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_5);
				mSpeed.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			default:{
				Drawable top = getResources().getDrawable(R.drawable.ford_level_0);
				mSpeed.setCompoundDrawablesWithIntrinsicBounds(null, top , null, null);
			}
				break;
			}
			mEngineNotHot.setText(String.format(getString(R.string.EngineNotHot), mData_Focus.mEngineNotHot));
		}
	}

}
