package com.hcn.autocan.hiworld.Toyota.crown;

import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import java.util.Locale;

public class AirFragment extends BaseFragment implements
		 View.OnTouchListener {

	private final String TAG = "ToyotaAirSetFragment";
	CanAirWindow mAirData = null;
	Canbus_Crown mRearAirData = null;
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

	private ImageButton mLeftSeat = null;
	private ImageButton mRightSeat = null;
	
	
	private Button mMode;
	private ImageButton mSwing;
	private ImageButton mClean;
	private ImageButton mFlower;
	private ImageButton mWindIce;
	private ImageButton mFront;
	private ImageButton mRear;
	
	public static boolean isAirExists =false;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.hiword_crown_air_layout;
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
		mLeftAddTemp = findViewById(R.id.TempLeftAdd);
		mLeftDecTemp = findViewById(R.id.TempLeftDec);
		mRightAddTemp = findViewById(R.id.TempRightAdd);
		mRightDecTemp = findViewById(R.id.TempRightDec);
		mLeftTempVal = findViewById(R.id.TempLeftValue);
		mRightTempVal = findViewById(R.id.TempRightValue);
		mACBtn = findViewById(R.id.air_set_ac);
		mAutoBtn = findViewById(R.id.air_set_Auto);
		mCycleBtn = findViewById(R.id.air_set_ac_cycle);
		mDualBtn = findViewById(R.id.air_set_dual);
		mAddWindLevel = findViewById(R.id.LevelAdd);
		mDecWindLevel = findViewById(R.id.LevelDec);
		mWindLevelProgress = findViewById(R.id.progressBar);
		mHorizontalBtn = findViewById(R.id.air_set_horizontal);
		mHorizontalDownBtn = findViewById(R.id.air_set_horizontal_down);
		mDownBtn = findViewById(R.id.air_set_down_btn);
		mWindowDown = findViewById(R.id.rear_wind_mode_auto);
		mLeftSeat = findViewById(R.id.left_seat);
		mRightSeat = findViewById(R.id.right_seat);
		
		mMode=findViewById(R.id.air_set_mode);
		mFront=findViewById(R.id.air_set_front);
		mRear=findViewById(R.id.air_set_rear);
		mSwing=findViewById(R.id.air_set_swing);
		mClean=findViewById(R.id.air_clean);
		mWindIce=findViewById(R.id.air_wind_ice);
		mFlower=findViewById(R.id.air_follower);
	}

	@Override
	protected void setListener() {

		super.setListener();
		mMode.setOnTouchListener(this);
		mFlower.setOnTouchListener(this);
		mFront.setOnTouchListener(this);
		mRear.setOnTouchListener(this);
		mSwing.setOnTouchListener(this);
		mClean.setOnTouchListener(this);
		mWindIce.setOnTouchListener(this);
		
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
		mHorizontalBtn.setOnTouchListener(this);
		mHorizontalDownBtn.setOnTouchListener(this);
		mDownBtn.setOnTouchListener(this);
		mWindowDown.setOnTouchListener(this);
		mLeftSeat.setOnTouchListener(this);
		mRightSeat.setOnTouchListener(this);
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
		if (CanApp.GetInstance().getCanService() != null) {
			mRearAirData = (Canbus_Crown) CanApp.GetInstance().getCanService()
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
			mRearAirData = (Canbus_Crown) CanApp.GetInstance().getCanService()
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
		
		if(mAirData.mFlowerClean==0){
			mFlower.setBackgroundResource(R.drawable.air_btn_bg);
		} else {
			mFlower.setBackgroundResource(R.drawable.air_btn_bg_1);
		}
		
		if(mAirData.mWindIce==0){
			mWindIce.setBackgroundResource(R.drawable.air_btn_bg);
		} else {
			mWindIce.setBackgroundResource(R.drawable.air_btn_bg_1);
		}
		
		if(mAirData.mClean==0){
			mClean.setBackgroundResource(R.drawable.air_btn_bg);
		} else {
			mClean.setBackgroundResource(R.drawable.air_btn_bg_1);
		}
		
		if(mAirData.mSwing==0){
			mSwing.setBackgroundResource(R.drawable.air_btn_bg);
		} else {
			mSwing.setBackgroundResource(R.drawable.air_btn_bg_1);
		}
		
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
		
		switch (mRearAirData.windMode) {
		case 1:
			mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
			mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
			mWindowDown.setBackgroundResource(R.drawable.air_btn_bg);
			mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
			break;
		case 2:
			mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
			mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
			mWindowDown.setBackgroundResource(R.drawable.air_btn_bg);
			mDownBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
			break;
		case 3:
			mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
			mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
			mWindowDown.setBackgroundResource(R.drawable.air_btn_bg);
			mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
			break;
		case 4:
			mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
			mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
			mWindowDown.setBackgroundResource(R.drawable.air_btn_bg_1);
			mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
			break;
		default:
			break;
		}

	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			if (v == mLeftAddTemp) {
				SendAirCMD(0x01);
			} else if (v == mLeftDecTemp) {
				SendAirCMD(0x02);
			} else if (v == mRightAddTemp) {
				SendAirCMD(0x03);
			} else if (v == mRightDecTemp) {
				SendAirCMD(0x04);
			} else if (v == mACBtn) {
				SendAirCMD(0x11);
			} else if (v == mAutoBtn) {
				SendAirCMD(0x06);
			} else if (v == mCycleBtn) {
				SendAirCMD(0x07);
			} else if (v == mRear) {
				SendAirCMD(0x09);
			} else if (v == mDualBtn) {
				SendAirCMD(0x0C);
			} else if (v == mAddWindLevel) {
				SendAirCMD(0x0D);
			} else if (v == mDecWindLevel) {
				SendAirCMD(0x0E);
			}  else if (v == mAirOnOff) {
				SendAirCMD(0x05);
			}else if (v == mMode) {
				SendAirCMD(0x0B);
			} else if (v == mSwing) {
				SendAirCMD(0x0F);
			}  else if (v == mClean) {
				SendAirCMD(0x0A);
			}else if(v == mFlower){
				SendAirCMD(0x10);
			}else if(v == mWindIce){
				SendAirCMD(0x12);
			} else if (v == mFront) {
				SendAirCMD(0x08);
			}

		} else if (event.getAction() == MotionEvent.ACTION_UP
				|| event.getAction() == MotionEvent.ACTION_CANCEL) {
			
		}
		return false;
	}

	

	void SendAirCMD(int para) {
		byte[] data = new byte[4];
		data[0] = (byte) 0x02;
		data[1] = (byte) 0xE0;
		data[2] = (byte) para;
		if (CanApp.GetInstance().getCanService() != null) {
			CanApp.GetInstance().getCanService().getBaseDecorder()
					.sendCmdToCan(data, data.length);
		}
	}
}
