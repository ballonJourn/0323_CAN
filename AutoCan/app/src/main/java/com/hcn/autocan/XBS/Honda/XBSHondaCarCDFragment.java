package com.hcn.autocan.XBS.Honda;

import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class XBSHondaCarCDFragment extends BaseFragment{

	XBSHondaYage8CanData mCanbusData = null;
	TextView tvCurDisk, tvCurSong, tvPlayMode, tvWorkState, tvTime, tvVol = null;
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.xbs_car_cd;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		tvVol = findViewById(R.id.xbs_vol);
		tvCurDisk = findViewById(R.id.xbs_disk);
		tvCurSong = findViewById(R.id.xbs_song);
		tvPlayMode = findViewById(R.id.xbs_playmode);
		tvWorkState = findViewById(R.id.xbs_workstate);
		tvTime = findViewById(R.id.xbs_time);

		if(mActivity.getCanService() != null){
			mCanbusData = (XBSHondaYage8CanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
		}

		updateUI();
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub

	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(type == CanBaseData.CanSetUIType1){
			updateUI();
		}
	}

	private void updateUI(){
		if(mCanbusData == null){
			mCanbusData = (XBSHondaYage8CanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		if(mCanbusData == null){
			return;
		}
		if(mCanbusData.mCurDisk == 0xFF)
			tvCurDisk.setText(getString(R.string.xbs_single_cd));
		else
			tvCurDisk.setText(mCanbusData.mCurDisk+"");

		tvCurSong.setText(""+mCanbusData.mCurSong);
		tvPlayMode.setText(getPlayMode(mCanbusData.mPlayMode));
		tvWorkState.setText(getWorkState(mCanbusData.mWorkingState));
		tvTime.setText(mCanbusData.mCurMin+":"+mCanbusData.mCurSecond);
		tvVol.setText(""+mCanbusData.mVol);

	}

	private String getPlayMode(int data){
		String result = "Normal Play";
		switch(data){
			case 1:
				result = "Repeat one track";
				break;
			case 2:
				result = "Repeat all";
				break;
			case 3:
				result = "Random";
				break;
			case 4:
				result = "Scan";
				break;
			case 5:
				result = "D-Scan";
				break;
			case 6:
				result = "Repeat one fld";
				break;
			case 7:
				result = "Random in fld";
				break;
			case 8:
				result = "scan fld";
				break;
		}
		return result;
	}

	private String getWorkState(int data){
		String result = "Playing";
		switch(data){
			case 1:
				result = "No disc";
				break;
			case 2:
				result = "Busy";
				break;
			case 3:
				result = "Load";
				break;
			case 4:
				result = "Read";
				break;
			case 5:
				result = "Eject";
				break;
			case 6:
				result = "Fast forward";
				break;
			case 7:
				result = "Fast backward";
				break;
			case 8:
				result = "Disc error";
				break;
			case 9:
				result = "NO DATA";
				break;
			case 10:
				result = "NO SONG";
				break;
			case 11:
				result = "USB LOAD";
				break;
			case 12:
				result = "UPSUPPORTED";
				break;
		}
		return result;
	}

}
