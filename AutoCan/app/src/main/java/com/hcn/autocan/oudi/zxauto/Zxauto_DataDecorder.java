package com.hcn.autocan.oudi.zxauto;

import static android.carsource.McuConstant.K_SETUP;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.dogen.haval.DogenHavalDecoder;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.oudi.jac.IEV6.CanbusData_IEV6;
import com.hcn.autocan.oudi.jac.IEV6.JacIEV6TPMSFragment;
import com.hcn.autocan.oudi.jac.IEV6.Jac_IEV6_SettingFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;

public class Zxauto_DataDecorder extends CanDataBaseDecorder {
	private String TAG = "jac";

	private int mCurMinute = -1;
	CanbusData_IEV6 mCanbusData = null;
	private int[] doorValue = new int[6];
	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;

	int[][] MenuItemData = {
			{R.drawable.can_tpms, R.string.str_tpms_title,},
	};

	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_dual,
			R.id.air_set_ion,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_up,
			R.id.air_set_wind_down
	};

	int [] VISIBLE_ID= {
			R.id.air_set_air_off_on,
			R.id.air_set_auto,
			R.id.air_set_ac,
			R.id.air_set_ac_max,
			R.id.air_set_cycle_btn,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_mode
	};

	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();

	public Zxauto_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mCanbusData = new CanbusData_IEV6();

		air_obj=new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);

		front_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		front_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		bk_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());

		mRadarOnClick = new MyRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
						ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.VISIBLE);
						//指令按键
						Button btnFront = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_front);
						btnFront.setText(getStr(R.string.button_up));
						Button btnRear = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_rear);
						btnRear.setText(getStr(R.string.button_down));
						Button btnLeft = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left);
						btnLeft.setText(getStr(R.string.button_left));
						Button btnRight = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_right);
						btnRight.setText(getStr(R.string.button_right));

						Button btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left_right);
						btnTemp.setVisibility(View.GONE);
						Button btnSet = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_vision_set);
						btnSet.setVisibility(View.GONE);
						//
						layout_360_ctrl.setVisibility(View.VISIBLE);
						layout_360_ctrl = null;
						mHandler.removeMessages(DISMISS_ICON);
						mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
						break;
					case MotionEvent.ACTION_MOVE:
						break;
					case MotionEvent.ACTION_UP:
						break;
				}
			}
		});
	}

	@Override
	public int[][] getMainMenuItemData() {
		return MenuItemData;
	}

	//全景界面触摸显示延时
	private static final int DIALOG_SHOW = 1;
	private static final int DISMISS_ICON = 2;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case DIALOG_SHOW:
				break;
			case DISMISS_ICON:
				layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl = null;
				imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				break;
		}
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
		case 0x28:
			ReadDoorInfo(pData, size);
			break;
		case 0x29:
			ReadAngleInfo(pData, size);
			break;
		case 0x38:
			readTpmsInfo(pData);
			break;
		case 0x39:
			readTpmsAlarm(pData);
			break;
		case 0x30:// version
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

	@Override
	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}

	String strFLWarning = "";
	String strFRWarning = "";
	String strRLWarning = "";
	String strRRWarning = "";
	private void readTpmsAlarm(byte[] pData) {
		strFLWarning = getTmpsInfo(Util.getData(pData[2],5,7));
		strFRWarning = getTmpsInfo(Util.getData(pData[2],2,4));
		strRLWarning = getTmpsInfo(Util.getData(pData[3],5,7));
		strRRWarning = getTmpsInfo(Util.getData(pData[3],2,4));

		front_left_tpms.setTyrePressMsg(strFLWarning);
		front_right_tpms.setTyrePressMsg(strFRWarning);
		rear_left_tpms.setTyrePressMsg(strRLWarning);
		rear_right_tpms.setTyrePressMsg(strRRWarning);

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}

	private String getTmpsInfo(int data){
		String strWarning = "";
		switch (data){
			case 0x00:
				break;
			case 0x01:
				strWarning = getStr(R.string.HIGH_PRESSURE_WARNING);
				break;
			case 0x02:
				strWarning = getStr(R.string.LOW_PRESSURE_WARNING);
				break;
			case 0x03:
				strWarning = getStr(R.string.LOW_PRESSURE_WARNING) + " " + getStr(R.string.HIGH_PRESSURE_WARNING);
				break;
			case 0x04:
				strWarning = getStr(R.string.rs_gl_tpms_senor_err);
				break;
			case 0x05:
				strWarning = getStr(R.string.rs_gl_tpms_senor_err) + " " + getStr(R.string.HIGH_PRESSURE_WARNING);
				break;
			case 0x06:
				strWarning = getStr(R.string.rs_gl_tpms_senor_err) + " " + getStr(R.string.LOW_PRESSURE_WARNING);
				break;
			case 0x07:
				strWarning = getStr(R.string.rs_gl_tpms_senor_err) + " " + getStr(R.string.LOW_PRESSURE_WARNING)
						+ " " + getStr(R.string.HIGH_PRESSURE_WARNING);
				break;
		}
		return strWarning;
	}

	String flPress = "";
	String frPress = "";
	String rlPress = "";
	String rrPress = "";
	String flTemp = "";
	String frTemp = "";
	String rlTemp = "";
	String rrTemp = "";
	private void readTpmsInfo(byte[] pData){

		flTemp = (pData[2] & 0xff) - 40 + "℃";
		frTemp = (pData[3] & 0xff) - 40 + "℃";
		rlTemp = (pData[4] & 0xff) - 40 + "℃";
		rrTemp = (pData[5] & 0xff) - 40 + "℃";

		flPress = String.format("%.1f",(pData[6] & 0xff) * 1.373f) + " kPa";
		frPress = String.format("%.1f",(pData[7] & 0xff) * 1.373f) + " kPa";
		rlPress = String.format("%.1f",(pData[8] & 0xff) * 1.373f) + " kPa";
		rrPress = String.format("%.1f",(pData[9] & 0xff) * 1.373f) + " kPa";

		tpmsList.clear();
		//前左
		front_left_tpms.setTempStr(flTemp);
		front_left_tpms.setPressureStr(flPress);
		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		front_left_tpms.setTyrePressMsg(strFLWarning);
		tpmsList.add(front_left_tpms);
		//前右
		front_right_tpms.setTempStr(frTemp);
		front_right_tpms.setPressureStr(frPress);
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		front_right_tpms.setTyrePressMsg(strFRWarning);
		tpmsList.add(front_right_tpms);
		//后左
		rear_left_tpms.setTempStr(rlTemp);
		rear_left_tpms.setPressureStr(rlPress);
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		rear_left_tpms.setTyrePressMsg(strRLWarning);
		tpmsList.add(rear_left_tpms);
		//后右
		rear_right_tpms.setTempStr(rrTemp);
		rear_right_tpms.setPressureStr(rrPress);
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		rear_right_tpms.setTyrePressMsg(strRRWarning);
		tpmsList.add(rear_right_tpms);
		//备胎
		bk_tpms.setPressureStr("");
		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
		bk_tpms.setTyrePressMsg("");
		tpmsList.add(bk_tpms);
		//刷新
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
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
		@Override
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
		if (tmpdata < 0) {
			direction = -1;
			eps = (int) (-(tmpdata * 54.0) / 0x15C2);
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
	
	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	@Override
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
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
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
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		}

	}

	@Override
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
		Log.e(TAG, "length:" + pData.length);
		isoString = isoString.substring(2, size);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);

	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_IEV6();
		}
		return mCanbusData;
	}

	@Override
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
			String format = Settings.System.getString(cv, Settings.System.TIME_12_24);
			if(format==null||format.equals("12")){
				pData[4] = 0;
			}else{
				pData[4] = 1;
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
		sendMediaInfo();
	}

	private int mCurSource = -1;

	private void sendMediaInfo() {

		byte[] sendData = new byte[17];

		sendData[0] = (byte) 0xC6;
		sendData[1] = 0x0e;
		sendData[2] = 0x02;
		sendData[3] = (byte) (MediaInfo.mCurrentIndex >> 8);
		sendData[4] = (byte) MediaInfo.mCurrentIndex;

		if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
			sendCmdToCan(sendData, sendData.length);
		}
	}
	
	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		super.ModeChangCallBack(curMode, arg1);
		mCurSource = curMode;
		byte[] data = new byte[17];
		data[0] = (byte) 0xC6;
		data[1] = 0x0E;
		switch (curMode) {
		case AppMode.TUNER:
			RadioInfo();
			return;
		case AppMode.MUSIC:
		case AppMode.VIDEO:
			sendMediaInfo();
			return;
		case AppMode.NAVI:
			data[2] = 0x08;
			break;
		case AppMode.IPOD:
			break;
		case AppMode.AUX:
			data[2] = 0x07;
			break;
		
		case AppMode.BTA2DP: 
			data[2] = 0x04;
			break;
		}
		sendCmdToCan(data, data.length);
	}
	
	@Override
	public void RequestData() {
		byte[] pData = new byte[3];
		pData[0] = (byte) 0x90;
		pData[1] = 0x01;
		
		pData[2] = 0x28;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x36;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x23;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x7F;
		sendCmdToCan(pData, pData.length);
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		byte[] data = new byte[3];
		data[0] = (byte) 0xC4;
		data[1] = 0x01;
		data[2] = (byte) (vol % 30);
		sendCmdToCan(data, data.length);
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		byte[] data = new byte[17];
		data[0] = (byte) 0xC6;
		data[1] = 0x0E;
		Log.e(TAG, ""+RadioInfoData.RadioInfo_Freq);
		switch (RadioInfoData.RadioInfo_band) {
		case 0:
		case 1:
		case 2:
			data[2] = 0x00;
			data[3] = (byte) (RadioInfoData.RadioInfo_Freq >> 8);
			data[4] = (byte) RadioInfoData.RadioInfo_Freq;
			break;
		
		case 3:
		case 4:
			data[2] = 0x01;
			data[3] = (byte) (RadioInfoData.RadioInfo_Freq << 8);
			data[4] = (byte) RadioInfoData.RadioInfo_Freq;
			break;

		default:
			break;
		}
		sendCmdToCan(data, data.length);
		return false;
	}

	@Override
	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	@Override
	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	/**
	 * 如果有差异，则需子类复写实现跳转
	 */
	@Override
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
	}


	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (canActivity == null) {
			return;
		}
		if(imageID == R.drawable.can_tpms){
			canActivity.switchFragment(TpmsFragment.class.getName());
		}
	}

	//360相关
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;
	//全景界面点击事件响应
	class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.crtl_360_front:
					sendStringCmd("A70101");
					break;
				case R.id.crtl_360_rear:
					sendStringCmd("A70102");
					break;
				case R.id.crtl_360_left:
					sendStringCmd("A70103");
					break;
				case R.id.crtl_360_right:
					sendStringCmd("A70104");
					break;
				default:
					break;
			}
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}
}
