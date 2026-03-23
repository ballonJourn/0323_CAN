package com.hcn.autocan.raise.besturn;

import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.LogUtil;

public class Besturn_AirFragment extends BaseFragment implements
		View.OnTouchListener {
	private static final String TAG = "AutoCan_Besturn_AirFragment";
	CanbusDataBesturn18SYR9_CX65 mAirData = null;
	private TextView mAir_set_left_t_show = null;
	private ImageButton mAir_set_left_t_add = null;
	private ImageButton mAir_set_left_t_dec = null;

	private ImageButton mAir_set_right_t_add = null;
	private TextView mAir_set_right_t_show = null;
	private ImageButton mAir_set_right_t_dec = null;

	private ImageButton mAir_set_fan_dec = null;
	private ImageView mAir_set_fan_view = null;
	private ImageButton mAir_set_fan_add = null;

	private ImageButton mAir_set_ac = null;
	private ImageButton mAir_set_auto = null;
	private ImageButton mAir_set_cycle_btn = null;
	private ImageButton mAir_set_wind_mode = null;

	private ImageButton mAir_set_wind_up = null;
	private ImageButton mAir_set_back_heat = null;
	private ImageButton mAir_set_Air_off_on = null;
	public static boolean isAirExists = false;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.air_set_besturn;
	}

	@Override
	public void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		isAirExists = true;
	}

	@Override
	public void onDestroy() {
		// TODO Auto-generated method stub
		super.onDestroy();
	}

	@Override
	protected void initView() {

		mAir_set_left_t_add = findViewById(R.id.air_set_left_t_add);
		mAir_set_left_t_dec = findViewById(R.id.air_set_left_t_dec);
		mAir_set_right_t_add = findViewById(R.id.air_set_right_t_add);
		mAir_set_right_t_dec = findViewById(R.id.air_set_right_t_dec);
		mAir_set_left_t_show = findViewById(R.id.air_set_left_t_show);
		mAir_set_right_t_show = findViewById(R.id.air_set_right_t_show);
		mAir_set_fan_dec = findViewById(R.id.air_set_fan_dec);
		mAir_set_fan_view = findViewById(R.id.air_set_fan_view);
		mAir_set_fan_add = findViewById(R.id.air_set_fan_add);
		mAir_set_ac = findViewById(R.id.air_set_ac);
		mAir_set_auto = findViewById(R.id.air_set_auto);
		mAir_set_cycle_btn = findViewById(R.id.air_set_cycle_btn);
		mAir_set_wind_mode = findViewById(R.id.air_set_wind_mode);
		mAir_set_wind_up = findViewById(R.id.air_set_wind_up);
		mAir_set_back_heat = findViewById(R.id.air_set_back_heat);
		mAir_set_Air_off_on = findViewById(R.id.air_set_air_off_on);
		LogUtil.i(TAG, "initView");
	}

	@Override
	protected void setListener() {

		super.setListener();
		mAir_set_left_t_add.setOnTouchListener(this);
		mAir_set_left_t_dec.setOnTouchListener(this);
		mAir_set_right_t_add.setOnTouchListener(this);
		mAir_set_right_t_dec.setOnTouchListener(this);
		mAir_set_fan_dec.setOnTouchListener(this);
		mAir_set_fan_add.setOnTouchListener(this);
		mAir_set_wind_mode.setOnTouchListener(this);

		mAir_set_wind_up.setOnTouchListener(this);
		mAir_set_back_heat.setOnTouchListener(this);
		mAir_set_ac.setOnTouchListener(this);
		mAir_set_auto.setOnTouchListener(this);
		mAir_set_cycle_btn.setOnTouchListener(this);
		mAir_set_Air_off_on.setOnTouchListener(this);
	}

	@Override
	public void setArguments(Bundle args) {
		// TODO Auto-generated method stub
		super.setArguments(args);
	}

	@Override
	protected void initData(Bundle arguments) {
		if (mActivity.getCanService() != null) {
			mAirData = (CanbusDataBesturn18SYR9_CX65) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
			Refresh(CanBaseData.OutdoorTempType, 0x00);
			Refresh(CanBaseData.CanAirType, 0x00);
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		if (mAirData == null)
			return;
		UpdateFront();
		if (CanBaseData.ServiceConnected == type) {
			mAirData = (CanbusDataBesturn18SYR9_CX65) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
			Refresh(CanBaseData.OutdoorTempType, 0x00);
			Refresh(CanBaseData.CanAirType, 0x00);
		}
	}

	@Override
	public void onStart() {
		super.onStart();
	}

	@Override
	public void onStop() {
		super.onStop();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		Log.d("LBW", " onHiddenChanged " + hidden);
	}

	public void UpdateFront() {
		mAir_set_left_t_show.setText(mAirData.getLeftTempNum());
		mAir_set_right_t_show.setText(mAirData.getRightTempNum());
		mAir_set_fan_view.setImageResource(getWindSrcId(mAirData
				.getWind_level()));
		UpdateDirection(mAirData.getWindMode());
		if (mAirData.getACFlag() == 0) {
			mAir_set_ac.setBackgroundResource(R.drawable.air_btn_n);
		} else {
			mAir_set_ac.setBackgroundResource(R.drawable.air_btn_1_n);
		}

		if (mAirData.getCycleMode() == 2) {
			mAir_set_cycle_btn.setImageResource(R.drawable.raise_cycle_out);
		} else if (mAirData.getCycleMode() == 1) {
			mAir_set_cycle_btn.setImageResource(R.drawable.raise_cycle_in);
		} else if (mAirData.getCycleMode() == 3) {
			mAir_set_cycle_btn.setImageResource(R.drawable.cycle_in_auto_gm);
		}

		if (mAirData.getCycleMode() != 3) {
			mAir_set_auto.setBackgroundResource(R.drawable.air_btn_n);
		} else {
			mAir_set_auto.setBackgroundResource(R.drawable.air_btn_1_n);
		}

		if (mAirData.getAutoMode() == 0) {
			mAir_set_auto.setBackgroundResource(R.drawable.air_btn_n);
		} else {
			mAir_set_auto.setBackgroundResource(R.drawable.air_btn_1_n);
		}

		if (mAirData.getWindMode() == MyContants.WM_UP
				|| mAirData.getWindMode() == MyContants.WM_UP_DOWN
				|| mAirData.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
				|| mAirData.getWindMode() == MyContants.WM_UP_PARALLEL) {
			mAir_set_wind_up.setBackgroundResource(R.drawable.air_btn_1_n);
		} else {
			mAir_set_wind_up.setBackgroundResource(R.drawable.air_btn_n);
		}

		if (mAirData.getRearDisFog() == 0) {
			mAir_set_back_heat.setBackgroundResource(R.drawable.air_btn_n);
		} else {
			mAir_set_back_heat.setBackgroundResource(R.drawable.air_btn_1_n);
		}
		
		if (mAirData.getmAirOffON() == 0) {
			mAir_set_Air_off_on.setBackgroundResource(R.drawable.air_btn_n);
		}
		else {
			mAir_set_Air_off_on.setBackgroundResource(R.drawable.air_btn_1_n);
		}
	}

	private void UpdateDirection(int nShow) {
		int nResID = 0;
		switch (nShow) {
		case MyContants.WM_NULL:
			nResID = R.drawable.raise_wind_null;
			break;
		case MyContants.WM_DOWN:
			nResID = R.drawable.raise_wind_down;
			break;
		case MyContants.WM_PARALLEL:
			nResID = R.drawable.raise_wind_horizontal;
			break;
		case MyContants.WM_PARALLEL_DOWN:
			nResID = R.drawable.raise_wind_horizontal_down;
			break;
		case MyContants.WM_UP:
			nResID = R.drawable.raise_wind_up;
			break;
		case MyContants.WM_UP_DOWN:
			nResID = R.drawable.raise_wind_up_down;
			break;
		case MyContants.WM_UP_PARALLEL:
			nResID = R.drawable.raise_wind_up_horizontal;
			break;
		case MyContants.WM_UP_PARALLEL_DOWN:
			nResID = R.drawable.raise_wind_up_all;
			break;

		default:
			break;
		}
		mAir_set_wind_mode.setImageResource(nResID);

	}

	private int getWindSrcId(int index) {
		int id = R.drawable.air_fan_0;
		;
		switch (index) {
		case 0:
			id = R.drawable.air_fan_0;
			break;
		case 1:
			id = R.drawable.air_fan_1;
			break;
		case 2:
			id = R.drawable.air_fan_2;
			break;
		case 3:
			id = R.drawable.air_fan_3;
			break;
		case 4:
			id = R.drawable.air_fan_4;
			break;
		case 5:
			id = R.drawable.air_fan_5;
			break;
		case 6:
			id = R.drawable.air_fan_6;
			break;
		case 7:
			id = R.drawable.air_fan_7;
			break;
		case 8:
			id = R.drawable.air_fan_8;
			break;

		default:
			break;
		}
		return id;
	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			if (v == mAir_set_left_t_add) {
				SendAirCMD(0x0D, 0x01);
			} else if (v == mAir_set_left_t_dec) {
				SendAirCMD(0x0E, 0x01);
			} else if (v == mAir_set_right_t_add) {
			} else if (v == mAir_set_right_t_dec) {
			} else if (v == mAir_set_fan_dec) {
				SendAirCMD(0x0C, 0x01);
			} else if (v == mAir_set_fan_add) {
				SendAirCMD(0x0B, 0x01);
			} else if (v == mAir_set_ac) {
				SendAirCMD(0x01, 0x01);
			} else if (v == mAir_set_auto) {
				SendAirCMD(0x02, 0x01);
			} else if (v == mAir_set_cycle_btn) {
				SendAirCMD(0x15, 0x01);
			} else if (v == mAir_set_wind_mode) {
				SendAirCMD(0x11, 0x01);
			} else if (v == mAir_set_wind_up) {
				SendAirCMD(0x06, 0x01);
			} else if (v == mAir_set_back_heat) {
				SendAirCMD(0x17, 0x01);
			} else if (v == mAir_set_Air_off_on) {
				SendAirCMD(0x00, 0x01);
			}
		} else if (event.getAction() == MotionEvent.ACTION_UP
				|| event.getAction() == MotionEvent.ACTION_CANCEL) {
			if (v == mAir_set_left_t_add) {
				SendAirCMD(0x0D, 0x00);
			} else if (v == mAir_set_left_t_dec) {
				SendAirCMD(0x0E, 0x00);
			} else if (v == mAir_set_right_t_add) {
			} else if (v == mAir_set_right_t_dec) {
			} else if (v == mAir_set_fan_dec) {
				SendAirCMD(0x0C, 0x00);
			} else if (v == mAir_set_fan_add) {
				SendAirCMD(0x0B, 0x00);
			} else if (v == mAir_set_ac) {
				SendAirCMD(0x01, 0x00);
			} else if (v == mAir_set_auto) {
				SendAirCMD(0x02, 0x00);
			} else if (v == mAir_set_cycle_btn) {
				SendAirCMD(0x15, 0x00);
			} else if (v == mAir_set_wind_mode) {
				SendAirCMD(0x11, 0x00);
			} else if (v == mAir_set_wind_up) {
				SendAirCMD(0x06, 0x00);
			} else if (v == mAir_set_back_heat) {
				SendAirCMD(0x17, 0x00);
			} else if (v == mAir_set_Air_off_on) {
				SendAirCMD(0x00, 0x00);
			}

		}
		return false;
	}

	void SendAirCMD(int para, int cmd) {
		byte cmdByte[] = new byte[4];
		cmdByte[0] = (byte) 0xA8;
		cmdByte[1] = (byte) 0x02;
		cmdByte[2] = (byte) para;
		cmdByte[3] = (byte) cmd;
		if (mActivity.getCanService() != null) {
			mActivity.getCanService().getBaseDecorder()
					.sendCmdToCan(cmdByte, cmdByte.length);
		}
	}
}
