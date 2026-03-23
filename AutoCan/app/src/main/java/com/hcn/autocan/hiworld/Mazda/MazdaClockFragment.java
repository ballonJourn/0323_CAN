package com.hcn.autocan.hiworld.Mazda;

import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.widget.Button;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class MazdaClockFragment extends BaseFragment implements
		OnClickListener, OnTouchListener {

	private Button btnSet;
	private Button btnClock;
	private Button btnHour;
	private Button btnMin;
	private Button btnZero;

	public static final int MIN = 1001;
	public static final int HOUR = 1002;
	public static final int ZERO = 1003;

	Handler mHandler = new Handler() {
		public void handleMessage(android.os.Message msg) {
			switch (msg.what) {
			case MIN:
				byte [] paramM={0x0D,(byte)0x91,(byte)0x83};
				CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(paramM,paramM.length);
				break;
			case HOUR:
				byte [] paramH={0x0D,(byte)0x91,(byte)0x84};
				CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(paramH,paramH.length);
				break;
			case ZERO:
				byte [] paramZ={0x0D,(byte)0x91,(byte)0x85};
				CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(paramZ,paramZ.length);
				break;
			default:
				break;
			}
		};

	};

	@Override
	protected int setLayoutResouceId() {
		return R.layout.hiworld_mazda_clock;
	}

	@Override
	protected void initView() {

		btnSet = findViewById(R.id.set);
		btnSet.setOnTouchListener(this);
		btnClock = findViewById(R.id.clock);
		btnClock.setOnTouchListener(this);
		btnHour = findViewById(R.id.hour);
		btnHour.setOnTouchListener(this);
		btnMin = findViewById(R.id.min);
		btnMin.setOnTouchListener(this);
		btnZero = findViewById(R.id.zero);
		btnZero.setOnTouchListener(this);

	}

	@Override
	protected void initData(Bundle arguments) {

	}

	@Override
	public void Refresh(int type, int canID) {

	}

	@Override
	public void onClick(View v) {

	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		if (mActivity.getCanService() != null) {
			int action = event.getAction();
			if (action == MotionEvent.ACTION_DOWN) {
				if (v == btnSet) {
					byte [] param={0x0D,(byte)0x91,(byte)0x81};
					CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(param,param.length);
				} else if (v == btnClock) {
					byte [] param={0x0D,(byte)0x91,(byte)0x82};
					CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(param,param.length);
				} else if (v == btnHour) {
					mHandler.sendEmptyMessageDelayed(HOUR, 1000);
				} else if (v == btnMin) {
					mHandler.sendEmptyMessageDelayed(MIN, 1000);
				} else if (v == btnZero) {
					mHandler.sendEmptyMessageDelayed(ZERO, 1000);
				}
			} else if (action == MotionEvent.ACTION_UP) {
				if (v == btnHour) {
					mHandler.removeMessages(HOUR);
				} else if (v == btnMin) {
					mHandler.removeMessages(MIN);
				} else if (v == btnZero) {
					mHandler.removeMessages(ZERO);
				}
			}

		}
		return false;
	}
}
