package com.hcn.autocan.SimpleSoft.Nissan;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import android.annotation.SuppressLint;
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
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.HCY.BYD.BYD_PM25_Fragment;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import static android.carsource.McuConstant.*;
/**
 * @Author: yuhaifeng
 * @TIME: 2022-11-28
 * @DESCRIBE: 欣朴软件_日产系列(NSSS02B040507)_串口通信协议_V1.13.003
 */
public class Nissan_XP_XTrailDataDecorder extends CanDataBaseDecorder {
	private String TAG = "Nissan";
	private static final String AutoCan_BT_MSG_KEY_PAGE = "com.hcn.auto.BT_MSG_KEY_PAGE";
	private static final String AutoCan_BT_MSG_KEY_Mute = "com.hcn.auto.BT_MSG_KEY_Mute";
	private static final String AutoCan_BT_MSG_KEY_Switch = "com.hcn.auto.BT_MSG_KEY_Switch";

	private final String ACTION_HCN_AUTOSOURCE_APPMODE = "com.hcn.autosource.AppMode";
	private final String EXTRA_APPMODE = "APPMODE";

	private int mFailTimes = 3;
	private int mCurMinute = -1;

	public static class SendType {
		public final static int Panorama_Indo = 0x82;
	}

	int[][] Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
	};

	Nissan_XP_CanData mCanbusData = null;
	private int mCurSource = CanDataBaseDecorder.POWER_OFF;
	SharedPreferencesUtil mSharedPreferencesUtil = null;
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

	private IAir air_obj;
	private CanAirWindowDisp mAirView;
	int[] INVISIBLE_ID = {R.id.air_set_left_heat, R.id.air_set_right_heat,
			R.id.air_set_wind_palle, R.id.air_set_wind_up, R.id.air_set_wind_down,
			R.id.air_set_ac_max,};
	int[] VISIBLE_ID = {R.id.air_set_wind_mode,R.id.air_set_front_glass};

	public Nissan_XP_XTrailDataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mCanbusData = new Nissan_XP_CanData();

		mRadarOnClick = new ChangAnRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()){
					case MotionEvent.ACTION_DOWN:
						init360View();
						break;
				}
			}
		});

		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
		air_obj = new AIR();
		air_obj.setVisibleID(VISIBLE_ID);
		air_obj.setInvisibleID(INVISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

		initSetting();
	}

	@Override
	public int[][] getMainMenuItemData() {
		return Menu;
	}

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	ISettingItem item_8331 = new SettingItem();
	String[][] str_8331 = {
			{ getStr(R.string.HDF1_CN), getStr(R.string.English),getStr(R.string.German),
			getStr(R.string.French),getStr(R.string.Spanish),getStr(R.string.Italian),
			getStr(R.string.Dutch),getStr(R.string.Portuguese),getStr(R.string.Turkish),
			getStr(R.string.Russian),getStr(R.string.ykpaihcbka),getStr(R.string.danish),
			getStr(R.string.Swedish),getStr(R.string.finnish),getStr(R.string.Norwegian),
			getStr(R.string.str_lan_persia),getStr(R.string.slovak),getStr(R.string.Czech),
			getStr(R.string.magyar),getStr(R.string.greek),getStr(R.string.korean),
			getStr(R.string.japanese),getStr(R.string.ChineseTW)},
			{ "83023100", "83023101","83023102","83023103",
			"83023104", "83023105","83023106","83023107",
			"83023108", "83023109","8302310A","8302310B",
			"8302310C", "8302310D","8302310E","8302310F",
			"83023110", "83023111","83023112","83023113",
			"83023114", "83023115","83023116"}
	};

	ISettingItem tempUnit = new SettingItem();
	String[][] strTempUnit = {
			{getStr(R.string.Centigrade),getStr(R.string.Fahrenheit)},
			{"",""}
	};
	private void initSetting() {

		item_8331.setItemTitle(getStr(R.string.HDF1_Language));
		item_8331.setItemDialogStr(str_8331);
		tempUnit.setItemTitle(getStr(R.string.Peugeot_TempUnit));
		tempUnit.setItemDialogStr(strTempUnit);
		int value = (Integer) mSharedPreferencesUtil.get("xp_unit_flag", 0);
		tempUnit.setItemIndex(value);

		settingList.clear();
		settingList = addToSettingItem(settingList, item_8331);
		settingList = addToSettingItem(settingList, tempUnit);

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	private byte[] airArr;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub
		Log.i("TAG", pData[0] + " " + pData[1] + " " + pData[2] + " "
				+ pData[3]);
		switch (pData[0]) {
		case 0x01:
		case 0x20:
			if (pData[3] == 0x01) {
				handleSWCPress(pData[2] & 0xFF);
			}else if (pData[3] == 0x02) {// 连续按键有效
				handleSWCContinuePress();
			}else {// 释放按键
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;
		case 0x21:
			if(!Util.checkDiff(pData,airArr,pData[0],2))
			{
				return false;
			}
			readAirInfo(pData, size);
			airArr = pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x02:
		case 0x02f:
			HandleKeyCMD(pData[2]);
			break;
		case 0x30:
		case 0x7f:
			ReadVersionInfo(pData, size);
			break;
		case (byte) 0xd0:
		case 0x5f:
			SetTimeSucessInfo(pData, size);
			break;
		//欣朴前后雷达
		case 0x22:
		case 0x23:
			readRadarInfo(pData);
			break;
		case 0x28:
			readDoorInfo(pData);
			break;
		case 0x29:
			readAngleInfo(pData);
			break;
		case (byte) 0x94:
			//自动泊车，预留
			break;
		case (byte) 0x95:
			//ERA-GLONASS工作时主机需要静音
			break;
		default:
			break;
		}
		NotifyUI(mCanbusData, 0);

		return false;
	}

	private boolean isF = false;
	private void readAirInfo(byte[] pData,int size){
		isF = tempUnit.getItemIndex() == 1;
		air_obj.airPower(Util.getData(pData[2],7));
		air_obj.AC(Util.getData(pData[2],6));
		if(Util.getData(pData[2],5) == 1){
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}
		air_obj.autoMode(Util.getData(pData[2],3));
		air_obj.dual(Util.getData(pData[2],2));
		air_obj.windMode(dealWindMode(Util.getData(pData[3],5,7)));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3],0,3));

		if( (pData[4] & 0xff) == 0x00){
			air_obj.setLeftTemp("LO");
		}else if( (pData[4] & 0xff) == 0xff ){
			air_obj.setLeftTemp("HI");
		}else {
			if( !isF ) {
				air_obj.setLeftTemp( (pData[4] & 0xff) * 0.5f + getStr(R.string.Centigrade));
			}else {
				air_obj.setLeftTemp( (pData[4] & 0xff)  + getStr(R.string.Fahrenheit));
			}
		}

		if( (pData[5] & 0xff) == 0x00){
			air_obj.setRightTemp("LO");
		}else if( (pData[5] & 0xff) == 0xff ){
			air_obj.setRightTemp("HI");
		}else {
			if( !isF ) {
				air_obj.setRightTemp( (pData[5] & 0xff) * 0.5f + getStr(R.string.Centigrade));
			}else {
				air_obj.setRightTemp( (pData[5] & 0xff)  + getStr(R.string.Fahrenheit));
			}
		}

		air_obj.frontDisFog(Util.getData(pData[6],7));
		air_obj.rearDisFog(Util.getData(pData[6],6));
		air_obj.GlassFrontGlass(Util.getData(pData[6],5));
		if (((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show)) {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[0]);
	}

	private int dealWindMode(int data){
		switch (data){
			case 0x01:
				return MyContants.WM_DOWN;
			case 0x02:
				return MyContants.WM_PARALLEL;
			case 0x03:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x04:
				return MyContants.WM_UP;
			case 0x05:
				return MyContants.WM_UP_DOWN;
			case 0x06:
				return MyContants.WM_UP_PARALLEL;
			case 0x07:
				return MyContants.WM_UP_PARALLEL_DOWN;
			default:
				return MyContants.WM_NULL;
		}
	}

	@Override
	public IAir getAirBean() {
		if(air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj ;
	}

	@Override
	public CanAirWindowDisp getAirWindow() {
		if(mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0){
			//按键尚未释放，当前键值不为0
			return;
		}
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
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x09:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x15:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE ;
            mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x87:// Power键
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
		if (mbSWCLongPress) {
			mbSWCLongPress = false;
			mHandler.removeMessages(SWC_LONG_PRESS);
			mCurrentSWCKeyCode = 0;
			mSWCKeyIntervalTime = 0;
			return;
		}
		mHandler.removeMessages(SWC_LONG_PRESS);
		if(keycode == OpandoraKeyIndex.KEY_POWER) {
			keycode = OpandoraKeyIndex.KEY_MUTE;
		}
		if (keycode != 0x00 ) {
			PerformSWCKey(keycode);
		}
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	@Override
	public void handleSWCLongPress() {
		mbSWCLongPress = true;
		switch (mCurrentSWCKeyCode) {
			case OpandoraKeyIndex.KEY_VOL_ADD:
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
				break;
			case OpandoraKeyIndex.KEY_VOL_DEC:
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
				break;
			case OpandoraKeyIndex.KEY_POWER:// Power键
				PerformSWCKey(OpandoraKeyIndex.KEY_POWER, CallbackConstant.KeyStatus.KeyLongPress);
				break;
			case OpandoraKeyIndex.KEY_CALL_ON:// 长按为挂电话
				PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
				break;
			case OpandoraKeyIndex.KEY_MODE:// 长按切源为进设置
				PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
				break;
			case OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE:
			case OpandoraKeyIndex.KEY_CALL_OFF:
				sendStringCmd("c6020201");
				break;
			default:
				break;
		}
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	private void HandleKeyCMD(byte data) {
		Intent it = null;
		ComponentName cn = null;
		switch (data) {
		case 0x01:
		case 0x02:
		case 0x03:
		case 0x09:
			PerformSWCKey(K_BAND);
			break;
		case 0x04://CD
            PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
			break;
		case 0x05:
		case 0x06:
		case 0x0A:
			PerformSWCKey(K_MUSIC);
			break;
		case (byte) 0x07: {
//			Intent intent = new Intent(ACTION_HCN_AUTOSOURCE_APPMODE);
//			intent.putExtra(EXTRA_APPMODE, AppMode.BTA2DP);
//			mServiceContext.sendBroadcast(intent);
			PerformSWCKey(OpandoraKeyIndex.KEY_UICC_A2DP);
		}
			break;
		case (byte) 0x08:
			PerformSWCKey(K_AUX_IN);
			break;
		case 0x0B:// xp XM
			break;
		case 0x0C:// xp XM2
			break;
		case 0x0D:// xp SXM
			break;
		case 0x0E:// xp TV2
			break;
		case 0x0F:// xp rear media
			break;
		case 0x10:// xp apps
			PerformSWCKey(K_NAVI);
			break;
		case 0x11:
			PerformSWCKey(K_BT);
			break;
		case 0x12:
			PerformSWCKey(K_HANGDOWN);
			break;
		case 0x50:// mute
			Intent it1 = new Intent(AutoCan_BT_MSG_KEY_Mute);
			if (null != mServiceContext) {
				mServiceContext.sendBroadcast(it1);
			}
			break;
		case 0x51:// dial panel
			Intent it3 = new Intent(AutoCan_BT_MSG_KEY_PAGE);
			if (null != mServiceContext) {
				mServiceContext.sendBroadcast(it3);
			}
			break;
		case 0x52:// audio
			Intent it2 = new Intent(AutoCan_BT_MSG_KEY_Switch);
			if (null != mServiceContext) {
				mServiceContext.sendBroadcast(it2);
			}
			break;
		default:
			break;
		}
	}

	private void ReadVersionInfo(byte[] pData, int size) {

		String isoString = "";
		try {
			isoString = new String(pData, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		isoString = isoString.substring(2, 17);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);

	}

	private void SetTimeSucessInfo(byte[] pData, int size) {
		if (pData[2] == 1) {
			if (pData[3] == 1) {
				if (mFailTimes > 0) {
					SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
					mFailTimes--;
				}
			} else {
				mFailTimes = 3;
			}

		}
	}

	@Override
	public void ModeChangCallBack(int arg0, String arg1) {
		switch (arg0) {
		case AppMode.TUNER:

			break;
		case AppMode.MUSIC:

			break;
		case AppMode.VIDEO:

			break;
		case AppMode.DVD:

			break;
		case AppMode.NAVI:

			break;
		case AppMode.AUX:

			break;
		case AppMode.FRONT_AUX:

			break;
		case AppMode.TV:

			break;
		case AppMode.BACKCAR:

			break;
		case AppMode.BTHFP:

			break;
		case AppMode.BTA2DP:

			break;
		case AppMode.IPOD:

			break;
		case POWER_OFF:

		default:
			break;
		}
		mCurSource = arg0;
		SendData(canBusSource, arg0, 0);
	}

	// //���������Ϣ
	@Override
	public boolean RadioInfo() {
		// // TODO Auto-generated method stub
		byte[] pData = new byte[30];
		pData[0] = (byte) 0xc0;
		pData[1] = 0x08;
		pData[2] = 0x01;
		pData[3] = 0x01;
		if (RadioInfoData.RadioInfo_band < 3) {
			pData[4] = (byte) ((byte) RadioInfoData.RadioInfo_band + 1);
		} else {
			pData[4] = (byte) (RadioInfoData.RadioInfo_band - 3 + 0x10);
		}
		pData[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
		pData[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
		if (((RadioInfoData.RadioInfo_FreqNum) % 6) != 0) {
			pData[7] = (byte) ((RadioInfoData.RadioInfo_FreqNum) % 6);
		} else {
			if (RadioInfoData.RadioInfo_FreqNum > 0) {
				pData[7] = (byte) 6;
			} else {
				pData[7] = (byte) 0;
			}

		}

		pData[8] = 0;
		pData[9] = 0;
		if (mCurSource == AppMode.TUNER) {
			sendCmdToCan(pData, 10);
		}

		return false;
	}

	private int SendSource(byte[] pData, int len) {
		int len2 = 0;
		if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
			len2 = SendMedioInfo(pData, len);
		} else {
			pData[0] = (byte) 0xc0;
			pData[1] = 0x08;
			switch (mCurSource) {
			case AppMode.DVD:
				pData[2] = 0x02;
				pData[3] = 0;
				break;
			case AppMode.NAVI:
				pData[2] = 0x04;
				pData[3] = 0;
				break;
			case AppMode.AUX:
				pData[2] = 0x07;
				pData[3] = 0;
				break;
			case AppMode.FRONT_AUX:
				pData[2] = 0x07;
				pData[3] = 0;
				break;
			case AppMode.TV:
				pData[2] = 0x03;
				pData[3] = 0;
				break;
			case AppMode.BTA2DP: // //�������ֺ������绰��һ��
				pData[2] = 0x0b;
				pData[3] = 0;
				break;
			case AppMode.BTHFP:

				pData[2] = 0x05;
				pData[3] = 0;
				break;
			case AppMode.IPOD:
				pData[2] = 0x06;
				pData[3] = 0;
				break;
			case CanDataBaseDecorder.POWER_OFF:
				pData[2] = 0x00;
				break;
			default:
				pData[2] = 0x0c;
				break;
			}

			pData[4] = 0;
			pData[5] = 0;
			pData[6] = 0;
			pData[7] = 0;
			pData[8] = 0;
			pData[9] = 0;
			len2 = 10;
		}
		return len2;
	}

	private int SendMedioInfo(byte[] pData, int len) {
		byte[] temArray = null;
		int temp = 0;
		int i = 0;

		pData[0] = (byte) 0xc0;
		pData[1] = 0x08;
		pData[2] = 0x08;
		pData[3] = (byte) 0x11;
		pData[4] = 0x01;
		pData[5] = 0x00;
		pData[6] = (byte) (MediaInfo.mCurrentIndex & 0xff);
		pData[7] = (byte) (MediaInfo.mCurrentIndex >> 8 & 0xff);
		pData[8] = (byte) (MediaInfo.MediaInfo_CurPos / 60);
		pData[9] = (byte) (MediaInfo.MediaInfo_CurPos % 60);
		len = 10;
		if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
			sendCmdToCan(pData, len);
		}

		if (MediaInfo.mUpdateType == 0) {
			pData[0] = (byte) 0x70;
			pData[2] = (byte) 0x10;
			try {
				if (MediaInfo.MediaInfo_mTitle.getBytes("UTF-16LE").length != 0) {
					temArray = new byte[MediaInfo.MediaInfo_mTitle
							.getBytes("UTF-16LE").length];
					try {
						if (temArray != null) {
							temArray = MediaInfo.MediaInfo_mTitle
									.getBytes("UTF-16LE");
						}
					} catch (UnsupportedEncodingException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				} else {
					temArray = new byte[1];
				}

			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				temArray = new byte[1];
				temArray[0] = ' ';
				e.printStackTrace();
			}

			if (temArray.length > 90) {
				temp = 90;
			} else {
				temp = temArray.length;
			}
			for (i = 0; i < temp; i++) {
				pData[i + 3] = temArray[i];
			}
			pData[1] = (byte) (temp + 1);
			if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
				sendCmdToCan(pData, temp + 3);
			}

			for (int j2 = 0; j2 < temp + 1; j2++) {
				pData[j2] = 0;
			}
			pData[0] = (byte) 0x71;
			pData[2] = 0x10;
			try {
				if (MediaInfo.MediaInfo_mArts.getBytes("UTF-16LE").length != 0) {
					temArray = new byte[MediaInfo.MediaInfo_mArts
							.getBytes("UTF-16LE").length];
					try {
						temArray = MediaInfo.MediaInfo_mArts
								.getBytes("UTF-16LE");
					} catch (UnsupportedEncodingException e) {
						// // TODO Auto-generated catch block
						e.printStackTrace();
					}
				} else {
					temArray = new byte[1];
				}

			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
				temArray = new byte[1];
				temArray[0] = ' ';
			}

			if (temArray.length > 90) {
				temp = 90;
			} else {
				temp = temArray.length;
			}
			for (i = 0; i < temp; i++) {
				pData[i + 3] = temArray[i];
			}
			pData[1] = (byte) (temp + 1);
			if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
				sendCmdToCan(pData, temp + 3);
			}

		}
		return 0;
	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new Nissan_XP_CanData();
		}
		return mCanbusData;
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

		byte[] pData = new byte[100];
		int len = 0;

		switch (wParam) {
		case canBusSource:
			if (lParamH != AppMode.MUSIC && lParamH != AppMode.VIDEO) {
				MediaInfo.Clear();
			}
			if (lParamH == AppMode.BACKCAR) {
				len = 0;
				break;
			} else if (lParamH == AppMode.TUNER) {
				RadioInfo();
				break;
			}

			len = SendSource(pData, 30);
			break;

		case canBusMediaInfo:
			if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
				len = SendMedioInfo(pData, 100);
			}

			break;
		case canBusSendTimeSetData:
			pData[0] = (byte) 0xC6;
			pData[1] = 0x04;

			Time t = new Time();
			t.setToNow();
			pData[2] = 0x01;
			pData[3] = (byte) t.hour; // // 0-23
			pData[4] = (byte) t.minute;
			ContentResolver cv = mServiceContext.getContentResolver();
			String strTimeFormat = Settings.System.getString(
					cv, Settings.System.TIME_12_24);

			if (strTimeFormat == null || strTimeFormat.equals("12")) {

				if (t.hour < 12) {
					pData[5] = 0x1 << 6;
					if (t.hour == 0) {
						pData[3] = (byte) (t.hour + 12);
					} else {
						pData[3] = (byte) t.hour;
					}
				} else {
					pData[5] = (byte) (0x3 << 6);
					if (t.hour == 12) {
						pData[3] = (byte) t.hour;
					} else {
						pData[3] = (byte) (t.hour - 12);
					}
				}
			} else {
				pData[5] = 0;
			}

			len = 6;
			break;
		case canBusSwitchView:
			pData[0] = (byte) 0x82;
			pData[1] = 0x01;
			pData[2] = (byte) 0x01;
			len = 3;
			break;
		case canBusSomeDataRequest:
			pData[0] = (byte) 0x81;
			pData[1] = 0x01;
			pData[2] = (byte) 0x01;
			len = 3;
			break;
		case SendType.Panorama_Indo:
			pData[0] = (byte) 0x82;
			pData[1] = 0x01;
			pData[2] = (byte) lParamH;
			len = 3;
			break;
		case 0xFF:
			pData[0] = (byte) 0xFF;
			pData[1] = 0x01;
			pData[2] = (byte) 0x7F;
			len = 3;
			break;
		}
		if (len == 0) {
			return false;
		}
		sendCmdToCan(pData, len);

		return false;
	}

	public void sendCallStatus() {
		byte[] pData = new byte[40];
		pData[0] = (byte) 0xC5;
		if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
				|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
			pData[2] = 0x01;
		} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
			pData[2] = 0x02;
		} else {
			pData[2] = 0x00;
		}

		pData[3] = 0x10;
		String tempString = null;
		if (BTinfo.mBTCALLUser != null && BTinfo.mBTCALLUser.length() > 0) {
			tempString = BTinfo.mBTCALLUser;
		} else if (BTinfo.mBTCALLNumber != null
				&& BTinfo.mBTCALLNumber.length() > 0) {
			tempString = BTinfo.mBTCALLNumber;
		}
		//如果没在通话中 则清空掉电话号码
		Log.i(TAG,"send call status "+BTinfo2.bt_status);
		if(tempString==null||tempString.length()==0){
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
				Log.i(TAG," call status "+BTinfo2.CALL_STATE_FREE);
				byte temArray_clear[]=new byte[35];
				ModeChangCallBack(mCurMode, "");// 通话结束刷新模式
				for (int i = 0; i < temArray_clear.length; i++) {
					temArray_clear[i] = 0x20;
				}
				System.arraycopy(temArray_clear, 0, pData, 4, temArray_clear.length);
				pData[3] = 0x01;
				pData[1] = (byte) (temArray_clear.length + 2);
				sendCmdToCan(pData, pData[1] + 2);
			}
			return;
		}
		try {
			byte temArray[];
			int len = tempString.getBytes("UTF-16BE").length;
			if (len > 0 && len < 35) {
				temArray = new byte[len];
				try {
					temArray = tempString.getBytes("UTF-16BE");
				} catch (UnsupportedEncodingException e) {
					// // TODO Auto-generated catch block
					e.printStackTrace();
				}
				System.arraycopy(temArray, 0, pData, 4, len);
				pData[1] = (byte) (len + 2);
				sendCmdToCan(pData, pData[1] + 2);
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					ModeChangCallBack(mCurMode, "");// 通话结束刷新模式
				}
			}

		} catch (Exception e) {
			// // TODO Auto-generated catch block
			Log.i(TAG,""+e.getMessage());
		}
	}

	@Override
	public void BtInfo(int id) {
		// // TODO Auto-generated method stub

		switch (id) {
		case 0x01:// mic status
			break;
		case 0x02:// audio status
			break;
		case 0x04:// Call status
			sendCallStatus();
			break;
		case 0x03:// connect status

			break;
		case 0x05:// phone name

			break;
		case 0x06:// number and name
			sendCallStatus();
			break;
		default:

			break;
		}
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
		SendData(canBusMediaInfo, 0, 0);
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
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		byte[] pData = new byte[3];
		pData[0] = (byte) 0xc4;
		pData[1] = 0x01;
		pData[2] = (byte) vol;
		if (isMute) {
			pData[2] = (byte) (pData[2] | 0x80);
		}
		sendCmdToCan(pData, pData.length);
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub

	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub

	}

	private void readRadarInfo(byte[] pData){
		if (pData[0] == 0x22) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
		}
		if (pData[0] == 0x23) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
		}
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	private int getRadarLevel(int data){
		int level_temp = 8;
		if (data == 1) {
			level_temp = 1;
		} else if (data == 2) {
			level_temp = 3;
		} else if (data == 3) {
			level_temp = 5;
		} else if (data == 4) {
			level_temp = 7;
		}
		return level_temp;
	}

	int old_door_data;
	private void readDoorInfo(byte[] pData){
		mDoorView.mFront = Util.getData(pData[2], 2);
		mDoorView.mRear = Util.getData(pData[2], 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7);

		int nIsHasOneOpen =
				mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[2], 2, 7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data = Util.getData(pData[2], 2, 7);
	}

	private void readAngleInfo(byte[] pData){
		int eps = 0;
		int direction = 0;
		eps = Util.get2byteToInt((byte) (pData[2]&0x7F), pData[3]);
		if (Util.getData(pData[2], 7) == 1) {
			direction = -1;
		} else {
			direction = 1;
		}
		eps/=10;
		if(eps > 54) {
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021001");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021000");
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021101");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021100");
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021301");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021300");
				}
				break;
			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021401");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021400");
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021501");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021500");
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021601");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021600");
				}
				break;
			case R.id.air_set_dual:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021701");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021700");
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021901");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021900");
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021C01");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021C00");
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021D01");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021D00");
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021E01");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021E00");
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82021F01");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82021F00");
				}
				break;
			case R.id.air_set_right_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82022001");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82022000");
				}
				break;
			case R.id.air_set_right_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82022101");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82022101");
				}
				break;
			case R.id.air_set_front_glass:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("82022501");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("82022501");
				}
				break;
		}
		return super.callBackOnTouch(v, event);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);
		if (iSettingItem.getItemTitle().equals(getStr(R.string.Peugeot_TempUnit))) {
			tempUnit.setItemIndex(which);
			mSharedPreferencesUtil.put("xp_unit_flag", which);
		}else if( iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Language))){
			item_8331.setItemIndex(which);
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		if(canActivity == null) {
			return;
		}
		if(imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}else if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
	}

	private LinearLayout layout_360_ctrl = null;
	private void init360View() {
		layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
		layout_360_ctrl.setVisibility(View.VISIBLE);
		layout_360_ctrl=null;
		ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
		camera_close.setVisibility(View.VISIBLE);

		Button btn_temp;
		btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp.setText(R.string.raise_baic_v_change);
		btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
		btn_temp.setVisibility(View.GONE);
		btn_temp.setText(R.string.str_baic_rear);
		btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
		btn_temp.setVisibility(View.GONE);
		btn_temp.setText(R.string.str_baic_left);
		btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
		btn_temp.setVisibility(View.GONE);
		btn_temp.setText(R.string.str_baic_right);
		btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
		btn_temp.setVisibility(View.GONE);
		btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
		btn_temp.setVisibility(View.GONE);
		btn_temp = null;

		myHandler.removeMessages(DISMISS_ICON);
		myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
	}

	class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
				case R.id.camera_close:
				case R.id.crtl_360_front:
					sendStringCmd("c6020201");
					break;
				case R.id.btn_hide_right_radar:
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				default:
					break;
			}
		}
	}

	private static final int DISMISS_ICON=2;
	private static final int SHOW_DIALOG=3;
	private static final int CHANG_BG=1;
	private static final int MUTE_STATE=4;
	@SuppressLint("HandlerLeak")
	private Handler myHandler =new Handler(){

		public void handleMessage(Message msg) {

			switch(msg.what){
				case DISMISS_ICON:
					layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
					layout_360_ctrl.setVisibility(View.GONE);
					layout_360_ctrl=null;

					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
					camera_close.setVisibility(View.GONE);

					camera_close=null;
					break;
			}
		};
	};

	@Override
	public void deal360() {
        sendStringCmd("c6020201");
	}
}
