package com.hcn.autocan.oudi.roewe;

import java.io.UnsupportedEncodingException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;
import static android.carsource.McuConstant.*;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.common.*;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class MG_DataDecorder extends CanDataBaseDecorder {
	private String TAG = "jac";

	int[][] MenuItemData = { { R.drawable.can_eq, R.string.main_careq } };

	private int mCurMinute = -1;
	CanbusData_MG mCanbusData = null;
	private int[] doorValue = new int[6];

	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;

	int[] VISIBLE_ID = {
			R.id.air_set_auto,
			R.id.air_set_ac,
			R.id.air_set_fornt_heat,
			R.id.air_set_wind_mode,
	};

	int[] INVISIBLE_ID = {
			R.id.air_set_back_heat,
			R.id.air_set_dual,
			R.id.air_set_wind_up,
			R.id.air_set_wind_down,
			R.id.air_set_wind_palle,
			R.id.air_set_ac_max,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
	};

	public MG_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mCanbusData = new CanbusData_MG();
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);

		air_obj = new AIR();
		air_obj.setVisibleID(VISIBLE_ID);
		air_obj.setInvisibleID(INVISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

		initSetting();
	}

	ISettingItem item_0301 = new SettingItem();
	ISettingItem item_0302 = new SettingItem();
	ISettingItem item_0303 = new SettingItem();
	ISettingItem item_0501 = new SettingItem();
	ISettingItem item_0502 = new SettingItem();
	ISettingItem item_0503 = new SettingItem();

	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	IMenuItem menuSetting = new MenuItem();
	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();

	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}


	private void initSetting(){
		String str1[][] = {
				{ getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{ "C603030100", "C603030101" } };
		item_0301.setItemTitle(getStr(R.string.company_home_status));
		item_0301.setItemDialogStr(str1);

		String str2[][] = {
				{ getStr(R.string.only_light),getStr(R.string.light_and_horn)},
				{ "C603030200", "C603030201" } };
		item_0302.setItemTitle(getStr(R.string.find_car_status));
		item_0302.setItemDialogStr(str2);

		String str3[][] = {
				{ getStr(R.string.nomal),getStr(R.string.comfortable),getStr(R.string.exercise)},
				{ "C603030300", "C603030301", "C603030302" } };
		item_0303.setItemTitle(getStr(R.string.turn_to_feel));
		item_0303.setItemDialogStr(str3);

		String str4[][] = {
				{ getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{ "C603050100", "C603050101" } };
		item_0501.setItemTitle(getStr(R.string.rear_window_fog_removal_linkage));
		item_0501.setItemDialogStr(str4);

		String str5[][] = {
				{ getStr(R.string.Low),getStr(R.string.Middle),getStr(R.string.High)},
				{ "C603050200", "C603050201", "C603050202" } };
		item_0502.setItemTitle(getStr(R.string.auto_mode_wind));
		item_0502.setItemDialogStr(str5);

		String str6[][] = {
				{ getStr(R.string.default_single_reqion),getStr(R.string.default_two_reqion),getStr(R.string.last_setting)},
				{ "C603050300", "C603050301", "C603050302" } };
		item_0503.setItemTitle(getStr(R.string.zone_temp_setting));
		item_0503.setItemDialogStr(str6);

		settingList.clear();
		settingList = addToSettingItem(settingList,item_0301);
		settingList = addToSettingItem(settingList,item_0302);
		settingList = addToSettingItem(settingList,item_0303);
		settingList = addToSettingItem(settingList,item_0501);
		settingList = addToSettingItem(settingList,item_0502);
		settingList = addToSettingItem(settingList,item_0503);

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);

		allMenu = addToMenu(allMenu, menuSetting);
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub

		int[][] menuItem = { { R.drawable.can_air, R.string.main_carAir },
				{ R.drawable.can_setting, R.string.main_canset } };
		return menuItem;

	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub
		switch (pData[0]) {

		case 0x21:
			ReadAirInfo(pData, size);
			break;
		case 0x20:
			if ((pData[2] & 0xFF) == 0x81 || (pData[2] & 0xFF) == 0x82) {
				handleKnob(pData);
			} else {
				if ((pData[3] & 0xff) == 1) {
					handleSWCPress(pData[2] & 0xFF);
				} else if ((pData[3] & 0xff) == 2) {
					handleSWCContinuePress();
				} else {
					handleSWCRelease(mCurrentSWCKeyCode);
				}
			}
			break;

		case 0x22:
			ReadRearRadarInfo(pData, size);
			break;
		case 0x23:
			ReadFrontRadarInfo(pData, size);
			break;
		case 0x24:
			ReadDoorInfo(pData, size);
			break;
		case 0x27:
			ReadOuterTemp(pData);
			break;
		case 0x29:
			ReadAngleInfo(pData, size);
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

	private void handleKnob(byte[] pData){
		if((pData[2] & 0xFF) == 0x81){
			for(int i=0; i<(pData[3] & 0xFF); i++){
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
			}
		}else if((pData[2] & 0xFF) == 0x82){
			for(int i=0; i<(pData[3] & 0xFF); i++){
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			}
		}
	}

	private void ReadOuterTemp(byte[] pData){
		int i = Util.getData(pData[2], 7);
		if(i == 0){
			mCanbusData.outdoortemp = Util.getData(pData[2], 0, 6) + " ℃";
		}else{
			mCanbusData.outdoortemp = "-"+Util.getData(pData[2], 0, 6) + " ℃";
		}

		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
	}

	private void ReadSettingInfo(byte[] pData) {
		item_0301.setItemIndex(Util.getData(pData[2], 7));
		item_0302.setItemIndex(Util.getData(pData[2], 6));
		item_0303.setItemIndex(Util.getData(pData[2], 4, 5));
		item_0501.setItemIndex(Util.getData(pData[3], 7));
		item_0502.setItemIndex(Util.getData(pData[3], 5, 6));
		item_0503.setItemIndex(Util.getData(pData[3], 3, 4));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[0]);
	}

	private void ReadTpmsAlarm(byte[] pData) {
		mCanbusData.mFLException = pData[2] & 0xFF;
		mCanbusData.mFRException = pData[3] & 0xFF;
		mCanbusData.mRLException = pData[4] & 0xFF;
		mCanbusData.mRRException = pData[5] & 0xFF;

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
	}

	private void ReadTpmsInfo(byte[] pData) {
		mCanbusData.mFLTemp = (pData[2] & 0xFF) - 40;
		mCanbusData.mFRTemp = (pData[3] & 0xFF) - 40;
		mCanbusData.mRLTemp = (pData[4] & 0xFF) - 40;
		mCanbusData.mRRTemp = (pData[5] & 0xFF) - 40;
		DecimalFormat df = new DecimalFormat("#.#");
		mCanbusData.mFLPress = Float.parseFloat(df
				.format(((pData[6] & 0xFF) * 0.02745)));
		mCanbusData.mFRPress = Float.parseFloat(df
				.format(((pData[7] & 0xFF) * 0.02745)));
		mCanbusData.mRLPress = Float.parseFloat(df
				.format(((pData[8] & 0xFF) * 0.02745)));
		mCanbusData.mRRPress = Float.parseFloat(df
				.format(((pData[9] & 0xFF) * 0.02745)));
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
			mRadarVedioView.mRearLeft = 8 - (pData[2] & 0xFF);//GetRadarLevel(Util.byteToInt(pData[2]),4);
			mRadarView.mRearLeft = 8 - (pData[2] & 0xFF);//GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}
		if (pData[3] == 0x00) {
			mRadarVedioView.mRearMidLeft = 8;
			mRadarView.mRearMidLeft = 8;
		} else {
			mRadarVedioView.mRearMidLeft = 8 - (pData[3] & 0xFF);//GetRadarLevel(Util.byteToInt(pData[3]), 4);
			mRadarView.mRearMidLeft = 8 - (pData[3] & 0xFF);//GetRadarLevel(Util.byteToInt(pData[3]), 4);
		}
		if (pData[4] == 0x00) {
			mRadarVedioView.mRearMidRight = 8;
			mRadarView.mRearMidRight = 8;
		} else {
			mRadarVedioView.mRearMidRight = 8 - (pData[4] & 0xFF);//GetRadarLevel(Util.byteToInt(pData[4]), 4);
			mRadarView.mRearMidRight = 8 - (pData[4] & 0xFF);//GetRadarLevel(Util.byteToInt(pData[4]),4);
		}
		if (pData[5] == 0x00) {
			mRadarVedioView.mRearRight = 8;
			mRadarView.mRearRight = 8;
		} else {
			mRadarVedioView.mRearRight = 8 - (pData[5] & 0xFF);//GetRadarLevel(Util.byteToInt(pData[5]), 4);
			mRadarView.mRearRight = 8 - (pData[5] & 0xFF);//GetRadarLevel(Util.byteToInt(pData[5]), 4);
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

		short mid = 0x7FBC;
		if (0x7FBC - tmpdata > 0) {
			direction = -1;
			eps = (int) (((0x7FBC - tmpdata) * 54.0) / (0x7FBC - 0x6126));
		} else {
			direction = 1;
			eps = (int) ((-(0x7FBC - tmpdata) * 54.0) / (0x7FBC - 0x6126));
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
		if( Util.getData(pData[2], 5) == 1){
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}
		air_obj.autoMode(Util.getData(pData[2], 4));
		air_obj.dual(Util.getData(pData[2], 3));

		switch (Util.getData(pData[3], 4, 7)) {
		case 0x00:// 平行吹风
			air_obj.windMode(MyContants.WM_PARALLEL);
			break;
		case 0x01:// 平行 和 下吹风
			air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
			break;
		case 0x02:// 下吹风
			air_obj.windMode(MyContants.WM_DOWN);
			break;
		case 0x03:// 前吹风 和下吹风
			air_obj.windMode(MyContants.WM_UP_DOWN);
			break;
		case 0x04:// 前吹风
			air_obj.windMode(MyContants.WM_UP);
			break;
		case 0x0F:
			air_obj.windMode(MyContants.WM_AUTO);
			break;

		}
		air_obj.windLevel(Util.getData(pData[3], 0, 3));

		if ((pData[4] & 0xFF) == 0x00) {
			air_obj.setLeftTemp("LO");
		} else if ((pData[4] & 0xFF) == 0x0F) {
			air_obj.setLeftTemp("HI");
		} else if ((pData[4] & 0xFF) == 0x10){
			air_obj.setLeftTemp("16" + getStr(R.string.Centigrade));
		}else {
			air_obj.setLeftTemp((float) (((pData[4] & 0xFF) - 1) + 17f) + getStr(R.string.Centigrade));
		}

		air_obj.frontDisFog(Util.getData(pData[5], 7));
		air_obj.rearDisFog(Util.getData(pData[5], 6));

		if ((pData[6] & 0xFF) == 0x00) {
			air_obj.setRightTemp("LO");
		} else if ((pData[6] & 0xFF) == 0x0F) {
			air_obj.setRightTemp("HI");
		} else if ((pData[6] & 0xFF) == 0x10){
			air_obj.setRightTemp("16" + getStr(R.string.Centigrade));
		}else {
			air_obj.setRightTemp((float) (((pData[6] & 0xFF) - 1) + 17f) + getStr(R.string.Centigrade));
		}

		byte[] airInfoData = new byte[8];
		System.arraycopy(pData, 0, airInfoData, 0, 7);
		lastAirInfo = airInfoData;

		if(Util.isPort()){
			if (( air_obj.getPowerFlag()==1
					||air_obj.getWind_level()>=0)
					&&CanApp.air_show) {

				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}

				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else{
			if (( air_obj.getPowerFlag()==1
					||air_obj.getWind_level()>0)
					&&CanApp.air_show) {

				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}

				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}

		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[1]);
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
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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

		case 0x10:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x11:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x12:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			break;
		case 0x13:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x1F://*
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x20://left knob
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
			break;
		case 0x21://right knob
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
			break;
		case 0x32:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x80:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
		Log.e(TAG, "length:" + pData.length);
		isoString = isoString.substring(2, size);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);

	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_MG();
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
			byte[] pData = new byte[7];
			pData[0] = (byte) 0xA6;
			pData[1] = (byte) 0x05;
			Time t = new Time();
			t.setToNow();
			pData[2] = (byte) ( t.year - 2000);
			pData[3] = (byte) (t.month + 1);
			pData[4] = (byte) t.monthDay;

			ContentResolver cv = mServiceContext.getContentResolver();
			String format = Settings.System.getString(cv, android.provider.Settings.System.TIME_12_24);
			int i = 0;
			if(format==null||format.equals("12")){
				i = 1;
			}else{
				i = 0;
			}
			Log.e(TAG, "t.hour:"+t.hour);
			pData[5] = (byte) (t.hour + (i<<7)); // 0-23
			Log.e(TAG, "data:"+(i << 6 + t.hour));
			Log.e(TAG, "pData[5]:"+pData[5]);
			pData[6] = (byte) t.minute;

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
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub

	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		byte[] data = new byte[3];
		data[0] = (byte) 0xC4;
		data[1] = 0x01;
		data[2] = (byte) vol;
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

	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		switch (v.getId()){
			case R.id.air_set_left_t_add:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(1, 1);
				}else {
					SendAirCMD(0, 0);
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(1, 2);
				}else {
					SendAirCMD(0, 0);
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(8, 1);
				}else {
					SendAirCMD(0, 0);
				}
				break;
			case R.id.air_set_auto:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(9, 1);
				}else {
					SendAirCMD(0, 0);
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(3, 1);
				}else {
					SendAirCMD(0, 0);
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					if(air_obj.getWind_level() < air_obj.getWindLevMax()){
						SendAirCMD(4,1);
					}
				}else {
					SendAirCMD(0, 0);
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					if(air_obj.getWind_level() >0){
						SendAirCMD(4,2);
					}
				}else {
					SendAirCMD(0, 0);
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(2, 1);
				}else {
					SendAirCMD(0, 0);
				}
				break;
			case R.id.air_set_air_off_on:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(5, 1);
				}else {
					SendAirCMD(0, 0);
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(6, 1);
				}else {
					SendAirCMD(0, 0);
				}
				break;
		}
		return super.callBackOnTouch(v, event);
	}

	void SendAirCMD(int data0, int data1){
		byte[] data = new byte[7];
		data[0] = (byte) 0x8A;
		data[1] = (byte) 0x02;
		data[2] = (byte) data0;
		data[3] = (byte) data1;
		sendCmdToCan(data,data.length);
	}//

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null){
			return ;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		} else if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
	}
}
