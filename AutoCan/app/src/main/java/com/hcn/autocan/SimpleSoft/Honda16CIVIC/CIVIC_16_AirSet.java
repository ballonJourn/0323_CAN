package com.hcn.autocan.SimpleSoft.Honda16CIVIC;

import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.ImageButton;
import android.widget.ProgressBar;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanWindowBase;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;

public class CIVIC_16_AirSet extends CanWindowBase implements OnTouchListener {
	HONDADataDecorder mDataDecorder = null;
	CanAirWindow mAirWindow = null;
	ImageButton mBtnAddWindLevel = null;
	ProgressBar mWindLevelProgress = null;
	ImageButton mBtnDecWindLevel = null;

	ImageButton mBtnToHead = null;
	ImageButton mBtnToFoot = null;
	ImageButton mBtnHeadFoot = null;
	ImageButton mBtnWindowFoot = null;

	ImageButton mBtnAC = null;

	public CIVIC_16_AirSet(HONDADataDecorder dataDecorder, int resource) {
		super();
		mDataDecorder = dataDecorder;
		mAirWindow = (CanApp.GetInstance().getAirWindow());
		SetLayout(resource, Gravity.CENTER);
		initView();
	}

	void initView() {
		mBtnDecWindLevel = (ImageButton) mLayout
				.findViewById(R.id.air_set_fan_dec_7);
		mBtnDecWindLevel.setOnTouchListener(this);
		mWindLevelProgress = (ProgressBar) mLayout
				.findViewById(R.id.air_set_progressBar_7);

		mBtnAddWindLevel = (ImageButton) mLayout
				.findViewById(R.id.air_set_fan_add_7);
		mBtnAddWindLevel.setOnTouchListener(this);

		mBtnToHead = (ImageButton) mLayout.findViewById(R.id.tohead);
		mBtnToHead.setOnTouchListener(this);
		mBtnToFoot = (ImageButton) mLayout.findViewById(R.id.tofoot);
		mBtnToFoot.setOnTouchListener(this);
		mBtnHeadFoot = (ImageButton) mLayout.findViewById(R.id.toheadfoot);
		mBtnHeadFoot.setOnTouchListener(this);
		mBtnWindowFoot = (ImageButton) mLayout.findViewById(R.id.towindowfoot);
		mBtnWindowFoot.setOnTouchListener(this);

		mBtnAC = (ImageButton) mLayout.findViewById(R.id.air_set_ac);
		mBtnAC.setOnTouchListener(this);

	}

	void setImageBtViewSrc(View v, int id) {
		((ImageButton) v).setImageResource(id);
	}

	void setImageBtViewBg(View v, int id) {
		((ImageButton) v).setBackgroundResource(id);
	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		if (mAirWindow == null)
			return false;
		int key = v.getId();
		switch (key) {

		case R.id.air_set_fan_dec_7:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewSrc(v, R.drawable.air_fan_dec_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewSrc(v, R.drawable.air_fan_dec_n);
				if (mAirWindow.mWindSpeed > 1) {
					SendAirData(0xAD, mAirWindow.mWindSpeed - 1);
				}
			}
			break;
		case R.id.air_set_fan_add_7:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewSrc(v, R.drawable.air_fan_add_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewSrc(v, R.drawable.air_fan_add_n);
				if (mAirWindow.mWindSpeed < 7) {
					SendAirData(0xAD, mAirWindow.mWindSpeed + 1);
				}
			}
			break;

		case R.id.tohead:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {

				if (mAirWindow.mParallelWind == 0x01
						&& mAirWindow.mDownWind != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_p);

				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_p);
				}
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {

				if (mAirWindow.mParallelWind == 0x01
						&& mAirWindow.mDownWind != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
				SendAirData(0xAC, 0x03);
			}
			break;
		case R.id.tofoot:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				if (mAirWindow.mDownWind == 0x01
						&& !(mAirWindow.mUpWind == 0x01 || mAirWindow.mParallelWind == 0x01)) {
					setImageBtViewBg(v, R.drawable.air_btn_p);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_p);
				}
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {

				if (mAirWindow.mDownWind == 0x01
						&& !(mAirWindow.mUpWind == 0x01 || mAirWindow.mParallelWind == 0x01)) {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);

				}
				SendAirData(0xAC, 0x05);
			}
			break;
		case R.id.towindowfoot:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {

				if (mAirWindow.mUpWind == 0x01 && mAirWindow.mDownWind == 1) {
					setImageBtViewBg(v, R.drawable.air_btn_p);

				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_p);
				}
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {

				if (mAirWindow.mUpWind == 0x01 && mAirWindow.mDownWind == 1) {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);

				}
				SendAirData(0xAC, 0x06);
			}
			break;
		case R.id.toheadfoot:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {

				if (mAirWindow.mParallelWind == 0x01
						&& mAirWindow.mDownWind == 1) {
					setImageBtViewBg(v, R.drawable.air_btn_p);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_p);
				}
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {

				if (mAirWindow.mParallelWind == 0x01
						&& mAirWindow.mDownWind == 1) {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);

				}
				SendAirData(0xAC, 0x04);
			}
			break;

		case R.id.air_set_ac:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {

				if (mAirWindow.mAC == 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_p);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_p);
				}
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {

				if (mAirWindow.mAC == 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
				if (mAirWindow.mAC == 0x01) {
					SendAirData(0xAC, 0x02);
				} else {
					SendAirData(0xAC, 0x01);
				}
			}
			break;

		default:
			break;
		}
		return false;
	}

	@Override
	protected void Update() {
		// TODO Auto-generated method stub
		if (mAirWindow == null)
			return;

		mWindLevelProgress.setMax(7);
		mWindLevelProgress.setProgress(mAirWindow.mWindSpeed);

		// 吹风模式
		if (mAirWindow.mParallelWind == 0x01 && mAirWindow.mDownWind != 0x01) {
			setImageBtViewBg(mBtnToHead, R.drawable.air_btn_1_n);
		} else {
			setImageBtViewBg(mBtnToHead, R.drawable.air_btn_n);
		}
		if (mAirWindow.mDownWind == 0x01
				&& !(mAirWindow.mUpWind == 0x01 || mAirWindow.mParallelWind == 0x01)) {
			setImageBtViewBg(mBtnToFoot, R.drawable.air_btn_1_n);
		} else {
			setImageBtViewBg(mBtnToFoot, R.drawable.air_btn_n);
		}
		if (mAirWindow.mUpWind == 0x01 && mAirWindow.mDownWind == 0x01) {
			setImageBtViewBg(mBtnWindowFoot, R.drawable.air_btn_1_n);
		} else {
			setImageBtViewBg(mBtnWindowFoot, R.drawable.air_btn_n);
		}
		if (mAirWindow.mParallelWind == 0x01 && mAirWindow.mDownWind == 0x01) {
			setImageBtViewBg(mBtnHeadFoot, R.drawable.air_btn_1_n);
		} else {
			setImageBtViewBg(mBtnHeadFoot, R.drawable.air_btn_n);
		}

		if (mAirWindow.mAC != 1) {
			setImageBtViewBg(mBtnAC, R.drawable.air_btn_n);
		} else {
			setImageBtViewBg(mBtnAC, R.drawable.air_btn_1_n);
		}
	}

	void SendAirData(int cmd, int param) {
		byte[] data = new byte[4];
		data[0] = (byte) 0xC6;
		data[1] = 0x02;
		data[2] = (byte) cmd;
		data[3] = (byte) param;
		if (mDataDecorder != null) {
			mDataDecorder.sendCmdToCan(data, data.length);
		}
	}
}
