package com.hcn.autocan.oudi.landwind;

import java.io.UnsupportedEncodingException;
import java.text.DecimalFormat;
import java.util.Arrays;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ToggleButton;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.raise.baic.BAIC_RaiseEC5Decoder;
import com.hcn.common.*;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class Landwind_DataDecorder extends CanDataBaseDecorder implements
		 OnCheckedChangeListener {
	private String TAG = "LandWind";
	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;

	int[][] MenuItemData = { { R.drawable.can_eq, R.string.main_careq } };

	int[] VISIBLE_ID = {
			R.id.air_set_ac,
			R.id.air_set_cycle_btn,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_palle,
			R.id.air_set_back_heat,
	};

	int[] INVISIBLE_ID = {
			R.id.air_set_wind_mode,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_ac_max,
			R.id.air_set_dual,
			R.id.air_set_wind_up,
			R.id.air_set_fornt_heat,
	};

	private int mCurMinute = -1;
	CanbusData_Landwind mCanbusData = null;
	private int[] doorValue = new int[6];
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
	public Landwind_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mCanbusData = new CanbusData_Landwind();
		air_obj = new AIR();
		air_obj.setVisibleID(VISIBLE_ID);
		air_obj.setInvisibleID(INVISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mRadarOnClick = new  MyRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
						layout_360_ctrl.setVisibility(View.VISIBLE);
						ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.GONE );
						imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
						imgv.setVisibility(View.GONE);

						mHandler.removeMessages(CHANG);
						mHandler.sendEmptyMessage(CHANG);
						//
						mHandler.removeMessages(DISMISS_ICON);
						mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
						break;
					case MotionEvent.ACTION_UP:
						break;
					case MotionEvent.ACTION_MOVE:
						break;
				}
			}
		});
	}

	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub

		if(CanApp.getCanBusType() == AutoCanBusType.OD_LANDWIND_X7){
			int[][] menuItem = {{R.drawable.can_tpms, R.string.TPMS},
					{R.drawable.can_setting, R.string.main_canset}};
			return menuItem;
		}else if(CanApp.getCanBusType() == AutoCanBusType.OD_LANDWIND_XIAOYAO){
			int[][] menuItem = {{R.drawable.can_tpms, R.string.TPMS},
					{R.drawable.can_setting, R.string.main_canset},
					{R.drawable.can_air, R.string.main_carAir}};
			return menuItem;
		}
		return null;
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub 
		switch (pData[0]) {

		case 0x20:

			if ((pData[3] & 0xff) == 1) {
				handleSWCPress(pData[2] & 0xFF);
			} else if ((pData[3] & 0xff) == 2) {
				handleSWCContinuePress();
			} else {
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;
		case 0x22:
			ReadRearRadarInfo(pData, size);
			break;
		case 0x23:
			ReadFrontRadarInfo(pData, size);
			break;
		case 0x24:
			ReadAirInfo(pData, size);
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x28:
			ReadDoorInfo(pData, size);
			break;
		case 0x29:
			ReadAngleInfo(pData, size);
			break;
		case 0x38:
			ReadTpmsInfo(pData);
			break;
		case 0x39:
			ReadTpmsAlarm(pData);
			break;
		case 0x41:
			ReadSettingInfo(pData);
			break;
		case 0x7F:// version
			ReadVersionInfo(pData, size);
			break;
		}
		NotifyUI(mCanbusData, 0);

		return false;
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		if (AccOn == 1) {
			byte[] pData = new byte[3];
			pData[0] = (byte) 0x90;
			pData[1] = 0x01;
			pData[2] = 0x22;
			sendCmdToCan(pData, pData.length);
		} else {
			for (int i = 0; i < doorValue.length; i++) {
				doorValue[i] = 0;
			}
		}
	}


	public void initRadarBtnsVisibility(){
		Log.e(TAG, "dimension:"+mCanbusData.dimension);
		//0 是3D 。1 是2D。
		if(mCanbusData.dimension == 0){

		}else{

		}

		mHandler.sendEmptyMessage(CHANG);
	}
	
	private void ReadSettingInfo(byte[] pData) {
		mCanbusData.itemData[0][6] = Util.getData(pData[2], 7);
		mCanbusData.itemData[1][6] = Util.getData(pData[2], 6);
		mCanbusData.itemData[2][6] = Util.getData(pData[2], 5);
		mCanbusData.itemData[3][6] = Util.getData(pData[2], 4);
		mCanbusData.itemData[4][6] = Util.getData(pData[2], 3);
		mCanbusData.itemData[5][6] = Util.getData(pData[2], 2);
		mCanbusData.itemData[6][6] = (pData[3] & 0xFF);
		mCanbusData.getSettingList();

		mCanbusData.dimension = (pData[4] & 0xff);
		mCanbusData.vision = (pData[5] & 0xff);
		initRadarBtnsVisibility();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
	}

	private void ReadTpmsAlarm(byte[] pData) {
		mCanbusData.mFLSensor = Util.getData(pData[2], 7);
		mCanbusData.mFLLowPress = Util.getData(pData[2], 6);
		mCanbusData.mFLHighPress = Util.getData(pData[2], 5);
		mCanbusData.mFRSensor = Util.getData(pData[2], 4);
		mCanbusData.mFRLowPress = Util.getData(pData[2], 3);
		mCanbusData.mFRHighPress = Util.getData(pData[2], 2);
		mCanbusData.mRRSensor = Util.getData(pData[3], 7);
		mCanbusData.mRRLowPress = Util.getData(pData[3], 6);
		mCanbusData.mRRHighPress = Util.getData(pData[3], 5);
		mCanbusData.mRLSensor = Util.getData(pData[3], 4);
		mCanbusData.mRLLowPress = Util.getData(pData[3], 3);
		mCanbusData.mRLHighPress = Util.getData(pData[3], 2);
		mCanbusData.mTpmsSystem = Util.getData(pData[3], 0);
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
	}

	private void ReadTpmsInfo(byte[] pData) {
		mCanbusData.mFLTemp = (pData[2] & 0xFF) - 40;
		mCanbusData.mFRTemp = (pData[3] & 0xFF) - 40;
		mCanbusData.mRLTemp = (pData[4] & 0xFF) - 40;
		mCanbusData.mRRTemp = (pData[5] & 0xFF) - 40;
		DecimalFormat df = new DecimalFormat("#.#");
		mCanbusData.mFLPress = Float.parseFloat(df
				.format(((pData[6] & 0xFF) * 1.373)));
		mCanbusData.mFRPress = Float.parseFloat(df
				.format(((pData[7] & 0xFF) * 1.373)));
		mCanbusData.mRLPress = Float.parseFloat(df
				.format(((pData[8] & 0xFF) * 1.373)));
		mCanbusData.mRRPress = Float.parseFloat(df
				.format(((pData[9] & 0xFF) * 1.373)));
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
	}

	private void ReadFrontRadarInfo(byte[] pData, int size) {
		if (pData[2] == 0x00) {
			mRadarVedioView.mFrontLeft = 8;
			mRadarView.mFrontLeft = 8;
		} else {
			mRadarVedioView.mFrontLeft = GetRadarLevel(
					Util.byteToInt(pData[2]), 4);
			mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}

		if (pData[3] == 0x00) {
			mRadarVedioView.mFrontMidLeft = 8;
			mRadarView.mFrontMidLeft = 8;
		} else {
			mRadarVedioView.mFrontMidLeft = GetRadarLevel(
					Util.byteToInt(pData[3]), 4);
			mRadarView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[3]),
					4);
		}

		if (pData[4] == 0x00) {
			mRadarVedioView.mFrontMidRight = 8;
			mRadarView.mFrontMidRight = 8;
		} else {
			mRadarVedioView.mFrontMidRight = GetRadarLevel(
					Util.byteToInt(pData[4]), 4);
			mRadarView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[4]),
					4);
		}

		if (pData[5] == 0x00) {
			mRadarVedioView.mFrontRight = 8;
			mRadarView.mFrontRight = 8;
		} else {
			mRadarVedioView.mFrontRight = GetRadarLevel(
					Util.byteToInt(pData[5]), 4);
			mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
		}

		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}

	private void ReadRearRadarInfo(byte[] pData, int size) {

		if (pData[2] == 0x00) {
			mRadarVedioView.mRearLeft = 8;
			mRadarView.mRearLeft = 8;
		} else {
			mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]),
					4);
			mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}
		if (pData[3] == 0x00) {
			mRadarVedioView.mRearMidLeft = 8;
			mRadarView.mRearMidLeft = 8;
		} else {
			mRadarVedioView.mRearMidLeft = GetRadarLevel(
					Util.byteToInt(pData[3]), 4);
			mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
		}
		if (pData[4] == 0x00) {
			mRadarVedioView.mRearMidRight = 8;
			mRadarView.mRearMidRight = 8;
		} else {
			mRadarVedioView.mRearMidRight = GetRadarLevel(
					Util.byteToInt(pData[4]), 4);
			mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]),
					4);
		}
		if (pData[5] == 0x00) {
			mRadarVedioView.mRearRight = 8;
			mRadarView.mRearRight = 8;
		} else {
			mRadarVedioView.mRearRight = GetRadarLevel(
					Util.byteToInt(pData[5]), 4);
			mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
		}

		/*
		 * Message msg = new Message(); msg.arg1 = Util.getData(pData[6], 7);
		 * mRadarSwitchHandler.sendMessage(msg);
		 */

		if (mbackCarStatus == START) {

			mRadarVedioView.RefreshUpdata();
		} else {
			// mRadarView.Refresh();
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}

	}

	private Handler mRadarSwitchHandler = new Handler() {
		public void handleMessage(Message msg) {
			RelativeLayout relLayout = (RelativeLayout) mRadarVedioView
					.getLayout().findViewById(R.id.radar_right_show_layout);
			if (msg.arg1 == 1) {
				relLayout.setVisibility(View.VISIBLE);
			} else {
				relLayout.setVisibility(View.GONE);
			}
			relLayout = null;
		};
	};

	private int GetRadarLevel(int data, int max) {

		int level = 0;

		if (max == 3) {
			if (data == 1) {
				level = 1;
			} else if (data == 2) {
				level = 4;
			} else if (data == 3) {
				level = 7;
			} else {
				level = 8;
			}
		} else if (max == 4) {
			if (data == 1) {
				level = 7;
			} else if (data == 2) {
				level = 5;
			} else if (data == 3) {
				level = 3;
			} else if (data == 4) {
				level = 1;
			} else {
				level = 8;
			}
		}

		return level;
	}

	/**
	 * @param pData
	 *            -1 表示右 1表示左
	 * */
	private void ReadAngleInfo(byte[] pData, int size) {

		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((pData[2] & 0xFF) << 8) + (pData[3] & 0xFF));
		// short tmpdata = 100;
		Log.e(TAG, "tmpdata:" + tmpdata);
		int tag = Util.getData(pData[2], 7, 7);
		if (tmpdata < 0) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 0x15C2);
		} else {
			direction = 1;
			eps = (int) ((tmpdata * 54.0) / 0x15C2);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}

	private void ReadDoorInfo(byte[] pData, int size) {
		int[] doorInfos = new int[6];

		mDoorView.mFrontLeft = doorInfos[0] = Util.getData(pData[2], 6, 6);
		mDoorView.mFrontRight = doorInfos[1] = Util.getData(pData[2], 7, 7);
		mDoorView.mRearLeft = doorInfos[2] = Util.getData(pData[2], 4, 4);
		mDoorView.mRearRight = doorInfos[3] = Util.getData(pData[2], 5, 5);
		mDoorView.mRear = doorInfos[4] = Util.getData(pData[2], 3, 3);
		mDoorView.mFront = doorInfos[5] = Util.getData(pData[2], 2);

		Log.e(TAG, "mFrontLeft:" + mDoorView.mFrontLeft);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		Log.e(TAG, "nIsHasOneOpen:" + nIsHasOneOpen);
		if (!Arrays.equals(doorInfos, doorValue)) {
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		doorValue = doorInfos;
	}

	private byte[] lastAirInfo = null;

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.windLevelMax(8);
		air_obj.airPower(Util.getData(pData[2], 7));
		air_obj.AC(Util.getData(pData[2], 6));
		if(Util.getData(pData[2], 5, 5) == 1){
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}
		air_obj.autoMode(Util.getData(pData[2], 3));
		//air_obj.Sync(Util.getData(pData[2], 2));
		air_obj.rearDisFog(Util.getData(pData[2], 1));
		air_obj.frontDisFog(Util.getData(pData[2], 0));

		switch (pData[3] & 0xFF) {
		case 0x01:// 平行吹风
			air_obj.windMode(MyContants.WM_PARALLEL);
			break;
		case 0x02:// 平行 和 下吹风
			air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
			break;
		case 0x03:// 下吹风
			air_obj.windMode(MyContants.WM_DOWN);
			break;
		case 0x04:// 前吹风 和下吹风
			air_obj.windMode(MyContants.WM_UP_DOWN);
			break;
		case 0x05:// 前吹风
			air_obj.windMode(MyContants.WM_UP);
			break;

		}
		air_obj.windLevel(pData[4] & 0xFF);
		if (0x00 <= Util.getData(pData[5], 0, 6)
				&& Util.getData(pData[5], 0, 6) <= 0x24) {
			air_obj.setLeftTemp("LO");
		} else if (0x40 <= Util.getData(pData[5], 0, 6)) {
			air_obj.setLeftTemp("HI");
		} else {
			float LeftTemp = (float) (((Util.getData(pData[5], 0, 6)) - 0x24) * 0.5 + 18);
			air_obj.setLeftTemp(LeftTemp + getStr(R.string.Centigrade));
		}

		if (0x00 <= Util.getData(pData[6], 0, 6)
				&& Util.getData(pData[6], 0, 6) <= 0x24) {
			air_obj.setRightTemp("LO");
		} else if (0x40 <= Util.getData(pData[6], 0, 6)) {
			air_obj.setRightTemp("HI");
		} else {
			float LeftTemp = (float) (((Util.getData(pData[6], 0, 6)) - 0x24) * 0.5 + 18);
			air_obj.setRightTemp(LeftTemp + getStr(R.string.Centigrade));
		}

		byte[] airInfoData = new byte[7];
		System.arraycopy(pData, 0, airInfoData, 0, 6);

		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		lastAirInfo = airInfoData;
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	public void handleSWCPress(int keycode) {
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
		case 0x01:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x02:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x03:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x05:
			if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE
					||  BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x09:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x0A:
			if (CanApp.getCanBusType() == AutoCanBusType.OD_LANDWIND_X7) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x0B:
			if (CanApp.getCanBusType() == AutoCanBusType.OD_LANDWIND_XIAOYAO) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			}
			break;

		}

	}

	public void handleSWCRelease(int keycode) {

		Log.e(TAG, "handleSWCRelease");
		if (mCurrentSWCKeyCode == 0) {
			return;
		}
		if (!mbSWCLongPress) {
			PerformSWCKey(mCurrentSWCKeyCode);
		}
		mbSWCLongPress = false;
		mHandler.removeMessages(SWC_LONG_PRESS);

		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	private void ReadVersionInfo(byte[] pData, int size) {

		String isoString = "";
		try {
			isoString = new String(pData, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}

		isoString = isoString.substring(2, size);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);

	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Landwind();
		}
		return mCanbusData;
	}

	public void TimeChangCallBack() {
		Time t = new Time();
		t.setToNow();
		if (mCurMinute != t.minute) {
			mCurMinute = t.minute;
			SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
		}
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		switch (wParam) {
		case canBusSendTimeSetData:
			byte[] pData = new byte[5];
			pData[0] = (byte) 0xC9;
			pData[1] = (byte) 0x03;
			Time t = new Time();
			t.setToNow();
			pData[2] = (byte) t.minute;
			pData[3] = (byte) t.hour; // 0-23
			ContentResolver cv = mServiceContext.getContentResolver();
			String strTimeFormat = android.provider.Settings.System.getString(
					cv, android.provider.Settings.System.TIME_12_24);
			if (strTimeFormat != null && strTimeFormat.equals("24")) {
				pData[4] = 0x01;
			} else {
				pData[4] = 0x00;
			}

			sendCmdToCan(pData, pData.length);

			break;
		}
		return super.SendData(wParam, lParamH, lParamL);

	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
		// SendData(canBusMediaInfo, 0, 0);
		// sendMediaInfo();
	}

	@Override
	public void RequestData() {
		byte[] pData = new byte[3];
		pData[0] = (byte) 0x90;
		pData[1] = 0x01;
		pData[2] = 0x21;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x27;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x28;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x29;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x30;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x68;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x6A;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x06;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x07;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x08;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x09;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x0A;
		sendCmdToCan(pData, pData.length);
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		return false;
	}

private ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.crtl_360_front:
					if(mCanbusData.dimension==1) {
						sendStringCmd("C8029A01");
					}else{
						sendStringCmd("C8029B01");
					}
					break;
				case R.id.crtl_360_rear:
					sendStringCmd("C8029B06");
					break;
				case R.id.crtl_360_left://left /front left
					if(mCanbusData.dimension==1) {
						sendStringCmd("C8029A02");
					}else {
						sendStringCmd("C8029B02");
					}
					break;
				case R.id.crtl_360_right://right / front right
					if(mCanbusData.dimension==1) {
						sendStringCmd("C8029A03");
					}else {
						sendStringCmd("C8029B03");
					}
					break;
				case R.id.crtl_360_left_right://rear left
					sendStringCmd("C8029B04");
					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.camera_close:
					handle360Video(false);
					sendStringCmd("8A020100");
					break;
				case R.id.crtl_360_vision_set: //rear right
					sendStringCmd("C8029B05");
					break;
				case R.id.ctrl_360_serven: //2D 3D切换开关
					if(mCanbusData.dimension == 1){ //2D
						sendStringCmd("C8029900"); //2D -> 3D
					}else{
						sendStringCmd("C8029901"); //3D -> 2D
					}
					break;
				case R.id.ctrl_360_eight: //全景
					if(mCanbusData.dimension == 1){
						sendStringCmd("C8029A00");
					}else{
						sendStringCmd("C8029B00");
					}
					break;
				case R.id.camera_change:
					break;
				default:
					break;
			}
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private static final int DISMISS_ICON=2;
	private static final int CHANG=3;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch(msg.what) {
			case DISMISS_ICON:
				layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl=null;
				imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				break;
			case CHANG:
				change360UI();
				break;
		}
	}
	public void change360UI(){
		Button btn_temp;
		if(mCanbusData.dimension==1){ //2D 只有前 左 右 全景  2D/3D  控制
			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(getStr(R.string.raz_chAn_cam_front));

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
			btn_temp.setVisibility(View.GONE);

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(getStr(R.string.raz_chAn_cam_left));

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(getStr(R.string.raz_chAn_cam_right));

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
			btn_temp.setVisibility(View.GONE);

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
			btn_temp.setVisibility(View.GONE);

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(R.string.landwind_3d);

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_eight);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(R.string.panorama);


		}else {
			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(getStr(R.string.raz_chAn_cam_front));

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(getStr(R.string.raz_chAn_cam_rear));

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(getStr(R.string.front_left_video));

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(getStr(R.string.front_right_video));

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(getStr(R.string.rear_left_video));

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(getStr(R.string.rear_right_video));

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(R.string.landwind_2d);

			btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_eight);
			btn_temp.setVisibility(View.VISIBLE);
			btn_temp.setText(R.string.panorama);

		}
	}
	@Override
	public void onCheckedChanged(CompoundButton v, boolean b) {
		// TODO Auto-generated method stub
		v.setBackgroundResource(b ? R.drawable.kmrsmall_p : R.drawable.kmrsmall_n);
	}

	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		switch(v.getId())
		{
			case R.id.air_set_air_off_on:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					SendAirCMD(0, 0, 0, 0);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					SendAirCMD(1<<7, 0x00, 0x00, 0x00);
				}
				break;
			case R.id.air_set_auto:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					SendAirCMD(0, 0, 0, 0);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					SendAirCMD(1<<5, 0x00, 0x00, 0x00);
				}
				break;
			case R.id.air_set_cycle_btn:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					SendAirCMD(0x00, 0x00, 0x00, 0x00);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					if(air_obj.getCycleMode() == 1){
						SendAirCMD(1<<3, 0x00, 0x00, 0x00);
					}else {
						SendAirCMD(1<<2, 0x00, 0x00, 0x00);
					}
				}
				break;
			case R.id.air_set_ac:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					SendAirCMD(0x00, 0x00, 0x00, 0x00);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					SendAirCMD(1<<1, 0x00, 0x00, 0x00);
				}
				break;
			case R.id.air_set_fan_add:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					SendAirCMD(0x00, 0x00, 0x00, 0x00);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					if( air_obj.getWind_level() < air_obj.getWindLevMax() ){
						SendAirCMD(0x00, (air_obj.getWind_level() + 1) << 4, 0x00, 0x00);
					}
				}
				break;
			case R.id.air_set_fan_dec:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					SendAirCMD(0x00, 0x00, 0x00, 0x00);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					if(air_obj.getWind_level() >0){
						SendAirCMD(0x00, (air_obj.getWind_level() - 1) << 4, 0x00, 0x00);
					}
				}
				break;
			case R.id.air_set_back_heat:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					SendAirCMD(0x00, 0x00, 0x00, 0x00);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					SendAirCMD(0x00, 1<<2, 0x00, 0x00);
				}
				break;
			case R.id.air_set_wind_palle:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					SendAirCMD(0x00, 0x00, 0x00, 0x00);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					SendAirCMD(0x00, 0x00, 1<<5, 0x00);
				}
				break;
			case R.id.air_set_wind_pall_down:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					SendAirCMD(0x00, 0x00, 0x00, 0x00);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x00, 0x00, 2<<5, 0x00);
				}
				break;
			case R.id.air_set_wind_down:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					SendAirCMD(0x00, 0x00, 0x00, 0x00);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x00, 0x00, 3<<5, 0x00);
				}
				break;
			case R.id.air_set_wind_up_down:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					SendAirCMD(0x00, 0x00, 0x00, 0x00);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x00, 0x00, 4<<5, 0x00);
				}
				break;
			case R.id.air_set_left_t_add:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					SendAirCMD(0x00, 0x00, 0x00, 0x00);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x00, 0x00, 0x00, 1<<1);
				}
				break;
			case R.id.air_set_left_t_dec:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					SendAirCMD(0x00, 0x00, 0x00, 0x00);
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x00, 0x00, 0x00, 1);
				}
				break;
		}
		return super.callBackOnTouch(v, event);
	}

	void SendAirCMD(int data0, int data1, int data2, int data3){
		byte[] data = new byte[7];
		data[0] = (byte) 0xC7;
		data[1] = (byte) 0x06;
		data[2] = (byte) data0;
		data[3] = (byte) data1;
		data[4] = (byte) data2;
		data[5] = (byte) data3;
		sendCmdToCan(data,data.length);
	}

}
