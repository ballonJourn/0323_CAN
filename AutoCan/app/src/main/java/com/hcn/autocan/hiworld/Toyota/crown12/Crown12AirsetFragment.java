package com.hcn.autocan.hiworld.Toyota.crown12;

import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import java.util.Locale;

public class Crown12AirsetFragment extends BaseFragment implements
		 View.OnTouchListener {

	private final String TAG = "ToyotaAirSetFragment";
	CanAirWindow mAirData = null;
	CanbusData_Crown12 mRearAirData = null;
	private ImageButton mLeftAddTemp = null;
	private ImageButton mLeftDecTemp = null;
	private ImageButton mRightAddTemp = null;
	private ImageButton mRightDecTemp = null;
	private TextView mLeftTempVal = null;
	private TextView mRightTempVal = null;

	private ImageButton mAirOnOff = null;
	private ImageButton mACBtn = null;
	private ImageButton mAutoBtn = null;
	private ImageButton mCycleBtn = null;
	private ImageButton mDualBtn = null;
	private ImageButton mAddWindLevel = null;
	private ImageButton mDecWindLevel = null;
	private ProgressBar mWindLevelProgress = null;

	private ImageButton mHorizontalBtn = null;
	private ImageButton mHorizontalDownBtn = null;
	private ImageButton mDownBtn = null;
	private ImageButton mWindowDown = null;

	private ImageButton mModePos;
	private Button mModeRev;
	private ImageButton mFront;
	private ImageButton mRear;
	
	public static boolean isAirExists =false;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.crown12_air_layout;
	}
	
	@Override
	public void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		isAirExists=true;
	}
	
	@Override
	public void onDestroy() {
		// TODO Auto-generated method stub
		super.onDestroy();
	}

	@Override
	protected void initView() {
		
		mAirOnOff = findViewById(R.id.air_set_onoff);
		mACBtn = findViewById(R.id.air_set_ac);
		mAutoBtn = findViewById(R.id.air_set_Auto);
		mFront=findViewById(R.id.air_set_front);
		mRear=findViewById(R.id.air_set_rear);
		mCycleBtn = findViewById(R.id.air_set_ac_cycle);
		mAddWindLevel = findViewById(R.id.LevelAdd);
		mDecWindLevel = findViewById(R.id.LevelDec);
		
		mLeftAddTemp = findViewById(R.id.TempLeftAdd);
		mLeftDecTemp = findViewById(R.id.TempLeftDec);
		mRightAddTemp = findViewById(R.id.TempRightAdd);
		mRightDecTemp = findViewById(R.id.TempRightDec);
		mLeftTempVal = findViewById(R.id.TempLeftValue);
		mRightTempVal = findViewById(R.id.TempRightValue);
		
		
		mDualBtn = findViewById(R.id.air_set_dual);
		
		mWindLevelProgress = findViewById(R.id.progressBar);
		mHorizontalBtn = findViewById(R.id.air_set_horizontal);
		mHorizontalDownBtn = findViewById(R.id.air_set_horizontal_down);
		mDownBtn = findViewById(R.id.air_set_down_btn);
		mWindowDown = findViewById(R.id.rear_wind_mode_auto);
		
		mModePos=findViewById(R.id.air_set_mode_pos_order);
		mModeRev=findViewById(R.id.air_set_mode_rev_order);
		
	}

	@Override
	protected void setListener() {
		super.setListener();
		mModePos.setOnTouchListener(this);
		mModeRev.setOnTouchListener(this);
		mFront.setOnTouchListener(this);
		mRear.setOnTouchListener(this);
		
		mAirOnOff.setOnTouchListener(this);
		mLeftAddTemp.setOnTouchListener(this);
		mLeftDecTemp.setOnTouchListener(this);
		mRightAddTemp.setOnTouchListener(this);
		mRightDecTemp.setOnTouchListener(this);
		mACBtn.setOnTouchListener(this);
		mAutoBtn.setOnTouchListener(this);
		mCycleBtn.setOnTouchListener(this);
		mDualBtn.setOnTouchListener(this);
		mAddWindLevel.setOnTouchListener(this);
		mDecWindLevel.setOnTouchListener(this);
	}

	@Override
	public void setArguments(Bundle args) {
		// TODO Auto-generated method stub
		super.setArguments(args);
	}

	@Override
	protected void initData(Bundle arguments) {
		mAirData = (CanApp.GetInstance().getAirWindow());
		if (mAirData != null) {
			mAirData.mCanShowAirWindow = false;
			mAirData.HideMsg();
		}
		if (mActivity.getCanService() != null) {
			mRearAirData = (CanbusData_Crown12) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
			Refresh(CanBaseData.OutdoorTempType, 0x00);
			Refresh(CanBaseData.CanAirType, 0x00);
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		
		if(mRearAirData==null) return;
		UpdateFront();
		if (CanBaseData.ServiceConnected == type) {
			mRearAirData = (CanbusData_Crown12) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
			Refresh(CanBaseData.OutdoorTempType, 0x00);
			Refresh(CanBaseData.CanAirType, 0x00);
		}
	}

	@Override
	public void onStart() {
		super.onStart();
		mAirData.mCanShowAirWindow = false;
		if (mAirData.getShow()) {
			mAirData.HideMsg();
		}
	}

	@Override
	public void onStop() {
		super.onStop();
		mAirData.mCanShowAirWindow = true;
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		Log.d("LBW", " onHiddenChanged " + hidden);
		if (hidden) {
			mAirData.mCanShowAirWindow = true;
		} else {
			mAirData.mCanShowAirWindow = false;
			if (mAirData.getShow()) {
				mAirData.HideMsg();
			}
		}
	}
	

	public void UpdateFront() {

		Log.d(TAG, "UpdateFront AC=" + mAirData.mAC + " AutoSmall="
				+ mAirData.mAutoSmall + " mCycle" + mAirData.mCycle
				+ " WindSpeedMax=" + mAirData.getWindSpeedMax()
				+ "LeftTemperature" + mAirData.mLeftTemperature
				+ "mRightTempVal" + mAirData.mRightTemperature + " mDownWind"
				+ mAirData.mDownWind);
		
		if(mAirData.mRear==0){
			mRear.setBackgroundResource(R.drawable.air_btn_bg);
		} else {
			mRear.setBackgroundResource(R.drawable.air_btn_bg_1);
		}

		if(mAirData.mMaxFront==0){
			mFront.setBackgroundResource(R.drawable.air_btn_bg);
		} else {
			mFront.setBackgroundResource(R.drawable.air_btn_bg_1);
		}
		if (mAirData.mOpen == 0) {
			mAirOnOff.setImageResource(R.drawable.air_off);
			mAirOnOff.setBackgroundResource(R.drawable.air_btn_bg);
		} else {
			mAirOnOff.setImageResource(R.drawable.air_on);
			mAirOnOff.setBackgroundResource(R.drawable.air_btn_bg_1);
		}

		if (mAirData.mAC == 0) {
			mACBtn.setBackgroundResource(R.drawable.air_btn_bg);
		} else {
			mACBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
		}


		if (mAirData.mAutoMode == 0) {
			mAutoBtn.setBackgroundResource(R.drawable.air_btn_bg);
		} else {
			mAutoBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
		}

		if (mAirData.mCycle == 0) {
			mCycleBtn.setImageResource(R.drawable.raise_cycle_out);
		} else {
			mCycleBtn.setImageResource(R.drawable.raise_cycle_in);
		}

		if (mAirData.mDual == 0) {
			mDualBtn.setBackgroundResource(R.drawable.air_btn_bg);
		} else {
			mDualBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
		}

		mWindLevelProgress.setMax(mAirData.getWindSpeedMax());
		mWindLevelProgress.setProgress(mAirData.mWindSpeed);

		if (mAirData.mLeftTemperature == 0x01) {
			mLeftTempVal.setText("LO");
		} else if (mAirData.mLeftTemperature == 0xFF) {
			mLeftTempVal.setText("HI");
		} else if (mAirData.mLeftTemperature == 0x00) {// 
			mLeftTempVal.setText("--");
		} else {
			mLeftTempVal.setText(String.format(Locale.ENGLISH, "%.1f°",
					mAirData.mLeftTemperature));
		}

		if (mAirData.mRightTemperature == 0x01) {
			mRightTempVal.setText("LO");
		} else if (mAirData.mRightTemperature == 0xFF) {
			mRightTempVal.setText("HI");
		} else if (mAirData.mRightTemperature == 0x00) {// 
			mRightTempVal.setText("--");
		} else {
			mRightTempVal.setText(String.format(Locale.ENGLISH, "%.1f°",
					mAirData.mRightTemperature));
		}
		
		if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 0 && mAirData.mUpWind == 0){
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_p);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mWindowDown.setBackgroundResource(R.drawable.air_btn_n);
        }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
        	mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_n);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_p);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mWindowDown.setBackgroundResource(R.drawable.air_btn_n);
        }else if(mAirData.mParallelWind == 1 && mAirData.mDownWind == 1 && mAirData.mUpWind == 0){
        	mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_n);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_p);
            mWindowDown.setBackgroundResource(R.drawable.air_btn_n);
        }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 1 && mAirData.mUpWind == 1){
        	mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_n);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mWindowDown.setBackgroundResource(R.drawable.air_btn_p);
        }else if(mAirData.mParallelWind == 0 && mAirData.mDownWind == 0 && mAirData.mUpWind == 0){
        	mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_n);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_n);
            mWindowDown.setBackgroundResource(R.drawable.air_btn_n);
        }

	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			if (v == mAirOnOff) {
				SendAirCMD(0x01, 0x01);
			} else if (v == mACBtn) {
				SendAirCMD(0x02, 1);
			} else if (v == mAutoBtn) {
				SendAirCMD(0x04, 1);
			} else if (v == mFront) {
				SendAirCMD(0x05, 1);
			} else if (v == mRear) {
				SendAirCMD(0x06, 1);
			} else if (v == mCycleBtn) {
				SendAirCMD(0x07, 1);
			} else if (v == mAddWindLevel) {
				SendAirCMD(0x0B, 1);
			} else if (v == mDecWindLevel) {
				SendAirCMD(0x0C, 1);
			}else if (v == mLeftAddTemp) {
				SendAirCMD(0x0D, 1);
			} else if (v == mLeftDecTemp) {
				SendAirCMD(0x0E, 1);
			} else if (v == mRightAddTemp) {
				SendAirCMD(0x0F, 1);
			} else if (v == mRightDecTemp) {
				SendAirCMD(0x10, 1);
			} else if (v == mModePos) {
				SendAirCMD(0x15, 1);
			} else if (v == mModeRev) {
				SendAirCMD(0x16, 1);
			} else if (v == mDualBtn) {
				SendAirCMD(0x29, 1);
			}

		} else if (event.getAction() == MotionEvent.ACTION_UP
				|| event.getAction() == MotionEvent.ACTION_CANCEL) {

			if (v == mAirOnOff) {
				SendAirCMD(0x01, 0);
			} else if (v == mACBtn) {
				SendAirCMD(0x02, 0);
			} else if (v == mAutoBtn) {
				SendAirCMD(0x04, 0);
			} else if (v == mFront) {
				SendAirCMD(0x05, 0);
			} else if (v == mRear) {
				SendAirCMD(0x06, 0);
			} else if (v == mCycleBtn) {
				SendAirCMD(0x07, 0);
			} else if (v == mAddWindLevel) {
				SendAirCMD(0x0B, 0);
			} else if (v == mDecWindLevel) {
				SendAirCMD(0x0C, 0);
			}else if (v == mLeftAddTemp) {
				SendAirCMD(0x0D, 0);
			} else if (v == mLeftDecTemp) {
				SendAirCMD(0x0E, 0);
			} else if (v == mRightAddTemp) {
				SendAirCMD(0x0F, 0);
			} else if (v == mRightDecTemp) {
				SendAirCMD(0x10, 0);
			} else if (v == mModePos) {
				SendAirCMD(0x15, 0);
			} else if (v == mModeRev) {
				SendAirCMD(0x16, 0);
			} else if (v == mDualBtn) {
				SendAirCMD(0x29, 0);
			}

		}
		return false;
	}

	

	void SendAirCMD(int cmd, int param) {
		byte[] data = new byte[4];
		data[0] = (byte) 0x02;
		data[1] = (byte) 0x3D;
		data[2] = (byte) cmd;
		data[3] = (byte) param;
		if (mActivity.getCanService() != null) {
			mActivity.getCanService().getBaseDecorder()
					.sendCmdToCan(data, data.length);
		}
	}
}
