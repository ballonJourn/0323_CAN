package com.hcn.autocan.raise.Mazda;


import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.Button;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanDataBaseDecorder;

public class MazdaTimeSetFragment extends BaseFragment implements OnTouchListener{
	public static boolean DEBUG = true;

	public static final String TAG = "HanTenTPMSFragment";
	private Button mMinBtn = null;
	private Button mHourBtn = null;
	private Button mClockBtn = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.time_set;
	}

	@Override
	protected void initView() {
		mMinBtn = (Button)findViewById(R.id.time_clear_min);
		if (mMinBtn != null) {
			mMinBtn.setOnTouchListener(this);
		}
		
		mHourBtn = (Button)findViewById(R.id.time_set);
		if (mHourBtn != null) {
			mHourBtn.setOnTouchListener(this);
		}
		
		
		mClockBtn = (Button)findViewById(R.id.time_clock);
		if (mClockBtn != null) {
			mClockBtn.setOnTouchListener(this);
		}
		if (mMinBtn != null) {
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_XC) {
				mMinBtn.setVisibility(View.GONE);
			}
		}
		

		if (mHourBtn != null) { 
			mHourBtn.setVisibility(View.VISIBLE);
			mHourBtn.setText("Hour"); 
		} 
		if (mClockBtn != null) { 
			mClockBtn.setVisibility(View.VISIBLE);
			mClockBtn.setText("Clock");
		} 
		if (mMinBtn != null) {  
			mMinBtn.setVisibility(View.VISIBLE); 
			mMinBtn.setText("Min"); 
		}
		
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_XC) {
			if (mHourBtn != null) { 
				mHourBtn.setVisibility(View.VISIBLE);
				mHourBtn.setText("SET"); 
			} 
			if (mClockBtn != null) { 
				mClockBtn.setVisibility(View.VISIBLE);
				mClockBtn.setText("Clock"); 
			} 
			if (mMinBtn != null) { 
				mMinBtn.setVisibility(View.GONE); 
			}
		} 
	}

	@Override
	protected void initData(Bundle arguments) {


	}

	@Override
	public void Refresh(int type, int canID) {
		Log.d(TAG, "Refresh");


	}


	@Override
	public boolean onTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		CanDataBaseDecorder dataBaseDecorder = null;
		 if(mActivity.getCanService()!=null)
		 {
			 dataBaseDecorder = mActivity.getCanService().getBaseDecorder();
		 }
		 if (dataBaseDecorder == null) {
			return false;
		}
		
		switch (v.getId()) {
		case R.id.time_clear_min:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendTimeSetData, 3, 1);
			}
			else if (event.getAction() == MotionEvent.ACTION_UP) {
				dataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendTimeSetData, 3, 0);
			}
			break;
		case R.id.time_set:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendTimeSetData, 1, 1);
			}
			else if (event.getAction() == MotionEvent.ACTION_UP) {
				dataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendTimeSetData, 1, 0);
			}
			break;
		case R.id.time_clock:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendTimeSetData, 2, 1);
			}
			else if (event.getAction() == MotionEvent.ACTION_UP) {
				dataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendTimeSetData, 2, 0);
			}
			break;
		default:
			break;
		}
		return false;
	}


}
