package com.hcn.autocan.hiworld.Roewe;

import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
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
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.oudi.soueast.OD_SoueastDX_Decoder;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.TreeMap;

/**
 * Created by xieyuguang
 * Date: 2020/11/30
 * Description:
 *文档：SAP007_上汽全兼容_V1.0.9_2020.10.10.pdf
 */
public class HW_RoeweMG_Decoder extends CanDataBaseDecorder{

	private CanBaseData mCanBaseData;

	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ion,
			R.id.air_set_wind_mode,
			R.id.air_set_air_lock_rear,
			R.id.air_set_follower,
			R.id.air_set_nanoe,
			R.id.air_set_auto_swing,
			R.id.air_set_ac_max,
			R.id.air_set_rear,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_steer,
			R.id.air_set_max_front,
	};
	int[] VISIBLE_ID = {
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_cycle_btn,
			R.id.air_set_eco,
	};

	int[] AIR_INVISIBLE_ID_MANUAL = {
			R.id.air_set_ion,
			R.id.air_set_wind_mode,
			R.id.air_set_air_lock_rear,
			R.id.air_set_follower,
			R.id.air_set_nanoe,
			R.id.air_set_auto_swing,
			R.id.air_set_ac_max,
			R.id.air_set_rear,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_steer,
			R.id.air_set_max_front,
			R.id.air_set_auto,
	};
	int[] VISIBLE_ID_MANUAL = {
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_cycle_btn,
			R.id.air_set_eco,
	};

	int[][] menu = {
			{ R.drawable.can_setting, R.string.main_canset},
			{ R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_tpms, R.string.TPMS},
	};

	int[][] menu_zs = {
			{ R.drawable.can_setting, R.string.main_canset},
			{ R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_tpms, R.string.TPMS},
	};

	int[][] menu_15_360 = {
			{ R.drawable.can_info, R.string.main_carinfo},
	};

	int[][] menu_MG3 = {
			{ R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_setting, R.string.main_canset},
	};

	SharedPreferencesUtil mSharedPreferencesUtil = null;

	public HW_RoeweMG_Decoder(Context mContext) {
		super(mContext);
		mCanBaseData = getCanbusData();
		//
		air_obj = new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_16RX5_Manual
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20I6_Manual
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20RX5_Manual){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_MANUAL);
			air_obj.setVisibleID(VISIBLE_ID_MANUAL);
		}else {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
			air_obj.setVisibleID(VISIBLE_ID);
		}
		//
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		//
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		//
		initTpmsView(mContext);

		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
		//
		initSetting();
		//
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20I5
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20HS){
			//全景视角控制按钮
			mRadarOnClick = new MyRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
			mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
				@Override
				public void OnTouch(View v, MotionEvent event) {
					switch (event.getAction()) {
						case MotionEvent.ACTION_DOWN://按下时显示
							layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
							layout_360_ctrl.setVisibility(View.VISIBLE);
							ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
							camera_close.setVisibility(View.VISIBLE);

							//前景
							Button btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_front);
							btnTemp.setVisibility(View.VISIBLE);
							//后景
							btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_rear);
							btnTemp.setVisibility(View.VISIBLE);
							//左景
							btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left);
							btnTemp.setVisibility(View.VISIBLE);
							//右景
							btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_right);
							btnTemp.setVisibility(View.VISIBLE);
							//右前
							btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left_right);
							btnTemp.setVisibility(View.VISIBLE);
							btnTemp.setText(R.string.right_front_view);
							//左后
							btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_vision_set);
							btnTemp.setVisibility(View.VISIBLE);
							btnTemp.setText(R.string.left_rear_view);
							//左前
							btnTemp = (Button) layout_360_ctrl.findViewById(R.id.ctrl_360_serven);
							btnTemp.setVisibility(View.VISIBLE);
							btnTemp.setText(R.string.left_front_view);
							//右后
							btnTemp = (Button) layout_360_ctrl.findViewById(R.id.ctrl_360_eight);
							btnTemp.setVisibility(View.VISIBLE);
							btnTemp.setText(getStr(R.string.right_rear_view));

							btnTemp = (Button) layout_360_ctrl.findViewById(R.id.quanjing_standard);
							btnTemp.setVisibility(View.VISIBLE);

							btnTemp = (Button) layout_360_ctrl.findViewById(R.id.quanjing_autoview);
							btnTemp.setVisibility(View.VISIBLE);


							break;
						case MotionEvent.ACTION_MOVE:
							break;
						case MotionEvent.ACTION_UP://抬起时才延时隐藏
							mHandler.removeMessages(DISMISS_ICON);
							mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
							break;
					}
				}
			});
		}
	}

	@Override
	public int[][] getMainMenuItemData() {
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_15_360){
			return menu_15_360;
		}else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_17ZS
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_16RX5
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_16RX5_Manual
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_22_MULAN){
			return menu_zs;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_MG_20MG3){
			return menu_MG3;
		}
		return menu;
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null){
			return;
		}
		if (imageID == R.drawable.can_air) {
			((CanActivity) canActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if(imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
		if(imageID == R.drawable.can_tpms){
			TpmsFragment.hasBK = false;
			canActivity.switchFragment(TpmsFragment.class.getName());
		}
		if(imageID == R.drawable.can_panorama) {
			handle360Video(true);
		}
	}

	@Override
	public void RequestData() {

	}

	@Override
	public CanBaseData getCanbusData() {
		if(mCanBaseData == null){
			mCanBaseData = new CanBaseData() {};
		}
		return mCanBaseData;
	}

	private byte[] cacheAir = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch (pData[1]&0xff){
			case 0x11:
				readCarBasicInfo(pData);
				break;
			case 0x12:
				isHaveDoor = true;
				readDoorInfo(pData);
				break;
			case (byte)0x1A:
				read360Info(pData, size);
				break;
			case 0x21:
				readPanelButton(pData);
				break;
			case 0x22:
				readPanelKnob(pData);
				break;
			case 0x31:
				if(Util.checkDiff(pData, cacheAir,pData[0],2)) {
					//数据有变化
					readAirInfo(pData);
				}
				cacheAir = pData;
				break;
			case 0x32://车速转速电池电压
				readCarInfo(pData);
				break;
			case 0x34://油耗里程
			case 0x17:
				readCarInfo(pData);
				break;
			case 0x35://空调设置
				readSettingAir(pData);
				break;
			case 0x14:
			case 0x15:
			case 0x3F:
				//Ei6先不加
				//油电混电信息
				break;
			case 0x41:
				readRadarInfo(pData);
				break;
			case 0x48://胎压
				readTPMS(pData);
				break;
			case 0x66://中控设置
				readSetting0x66(pData);
				break;
			case 0x67:
				readSetting0x67(pData,size);
				break;
			case 0xE8://原车屏设置
				readScreenSet(pData);
				break;
			case 0xF0:
				updateVersionInfo(mCanBaseData, pData, size);
				break;
			default:
				break;
		}
		return false;
	}

	private boolean isHaveDoor = false;
	private boolean isHaveAngle = false;
	private void read360Info(byte[] pData, int size){
		if( !isHaveDoor ){
			if(Util.getData(pData[2],6) == 1) {
				readCarDoor(pData, size);
			}
		}

		if( !isHaveAngle ){
			if(Util.getData(pData[2],4) == 1) {
				read360Angle(pData, size);
			}
		}

		if( (pData[10] & 0xff) == 1){
			handle360Video(true);
		}else {
			handle360Video(false);
		}
	}

	private void readCarDoor(byte[] pData, int size){

		mDoorView.mFrontLeft = Util.getData(pData[3], 7, 7);
		mDoorView.mFrontRight = Util.getData(pData[3], 6, 6);
		mDoorView.mRearLeft = Util.getData(pData[3], 5, 5);
		mDoorView.mRearRight = Util.getData(pData[3], 4, 4);
		mDoorView.mRear = Util.getData(pData[3], 3, 3);
		mDoorView.mFront = Util.getData(pData[3], 2,2);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			mDoorView.RefreshWithoutTimeout();
		}

	}

	private void read360Angle(byte[] pData, int size) {
		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((pData[8] & 0xFF) << 8) + (pData[9] & 0xFF));
		// short tmpdata = 100;
		if (tmpdata > 0) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 0x021C);
		} else {
			direction = 1;
			eps = (int) ((-tmpdata * 54.0) / 0x021C);
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	private void readCarBasicInfo(byte[] pData) {
		if(pData[5] == 0x01){
			handleSWCPress(pData[4]&0xFF);
		}else if(pData[5] == 0x00){
			handleSWCRelease(mCurrentSWCKeyCode);
		}
		//
		int eps;
		int direction;
		eps = Util.get2byteToInt(pData[8], pData[9]);
		if (Util.getData(pData[8], 7) == 1) {//右转
			direction = -1;
			eps = 65536 - eps;
		} else {//左转
			direction = 1;
		}
		eps/=10;
		if(eps > 54) {//防止错误数据过大
			eps = 54;
		}

		if(eps != 0){
			isHaveAngle = true;
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}
	private boolean is360 = false;
	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0x00) {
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x05:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x18://客户自定义
				if(itemDiyBtn != null){
					if(itemDiyBtn.getItemIndex() == 0){
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
					}else if(itemDiyBtn.getItemIndex() == 1){
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
					}else if(itemDiyBtn.getItemIndex() == 2){
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
					}else if(itemDiyBtn.getItemIndex() == 3){
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
					}else if(itemDiyBtn.getItemIndex() == 4){
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
					}
				}
				break;
			case 0x40://一键呼叫
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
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
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
			int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
			String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

	}

	@Override
	public boolean RadioInfo() {
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {

	}

	@Override
	public void eqBalanceInfoChang() {

	}

	@Override
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
		String strTimeFormat = android.provider.Settings.System.getString(mServiceContext.getContentResolver(),android.provider.Settings.System.TIME_12_24);
		Calendar mCalendar = Calendar.getInstance();
		int year = mCalendar.get(Calendar.YEAR) - 2000;
		int month = mCalendar.get(Calendar.MONTH)+1;
		int day = mCalendar.get(Calendar.DAY_OF_MONTH);
		int hour = mCalendar.get(Calendar.HOUR_OF_DAY);
		if(strTimeFormat != null && strTimeFormat.equals("12")) {
			if (hour > 12) {
				hour %= 12;
			}
		}
		int minute = mCalendar.get(Calendar.MINUTE);
		byte[] data = new byte[12];
		data[0] = 0x0A;
		data[1] = (byte) 0xCB;
		data[3] = (byte) hour;
		data[4] = (byte) minute;
		if(strTimeFormat != null && strTimeFormat.equals("12")) {
			data[7] = 0;
		}else{
			data[7] = 1;
		}
		data[8] = (byte) year;
		data[9] = (byte) month;
		data[10] = (byte) day;
		if(mCalendar.get(Calendar.SECOND)%59 == 0){
			//一分钟发一次时间设定
			sendCmdToCan(data,data.length);
		}
		if(mCalendar.get(Calendar.SECOND)%30 == 0){
			//30秒发一次车型设置
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20I5){
				sendStringCmd("0224100D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20ZS){
				sendStringCmd("0224110D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20RX5){
				sendStringCmd("0224120D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20I6){
				sendStringCmd("0224130D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20RX3){
				sendStringCmd("0224140D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20MG6){
				sendStringCmd("0224150D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20HS){
				sendStringCmd("0224160D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_19ZS){
				sendStringCmd("0224170D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_15_360){
				sendStringCmd("02241A0D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_16RX5
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_16RX5_Manual){
				sendStringCmd("02241B0D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_15REATEN){
				sendStringCmd("02241C0D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_17REATEN){
				sendStringCmd("02241D0D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_17ZS){
				sendStringCmd("02241E0D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_22_MULAN||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_MG_22MG4){
				sendStringCmd("02241F0D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_MG_20MG3){
				sendStringCmd("0224200D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_MG_21MG5){
				sendStringCmd("0224210D");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_DATONG_19T60){
				sendStringCmd("0224220D");
			}
		}
	}

	private int preDoorData = -1;
	private void readDoorInfo(byte[] pData){
		mDoorView.mFront = Util.getData(pData[4], 2);
		mDoorView.mRear = Util.getData(pData[4], 3);
		mDoorView.mRearLeft = Util.getData(pData[4], 5);
		mDoorView.mRearRight = Util.getData(pData[4], 4);
		mDoorView.mFrontLeft = Util.getData(pData[4], 7);
		mDoorView.mFrontRight = Util.getData(pData[4], 6);
		int nIsHasOneOpen =
				mDoorView.mFront + mDoorView.mRear
						+ mDoorView.mFrontLeft + mDoorView.mFrontRight
						+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		}else{
			if(Util.getData(pData[4],2,7) != preDoorData) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		preDoorData = Util.getData(pData[4],2,7);
	}

	private void readPanelButton(byte[] pData){
		if(pData[3] == 0x01){
			handlePanelPress(pData[2]&0xFF);
		}else if(pData[3] == 0x00){
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	private void handlePanelPress(int keycode) {
		if(mCurrentSWCKeyCode != 0x00) {
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
			case 0x01:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x1F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x20:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x2B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x2C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x2D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x2F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x37:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x45:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x46:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x61:
				Util.goToFragment(mServiceContext,Fragment_AirSetMondeo.class.getName());
				break;
		}
	}


	private int preKnobValue = 0;
	private void readPanelKnob(byte[] pData){
		if(pData[2] == 0x01){
			int index = (pData[3]&0xFF) - preKnobValue;
			preKnobValue = pData[3]&0xFF;
			if(Math.abs(index)> 40){
				return;
			}
			if(index >0 ){
				goToOffset(index, OpandoraKeyIndex.KEY_VOL_ADD);
			}
			if(index <0){
				goToOffset(-index, OpandoraKeyIndex.KEY_VOL_DEC);
			}
		}
	}

	//空调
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

	private void readAirInfo(byte[] pData){
		air_obj.airPower(Util.getData(pData[2],6));
		air_obj.autoMode(Util.getData(pData[2],3));
		air_obj.dual(Util.getData(pData[2],2));
		air_obj.AC(Util.getData(pData[3],6));
		if(Util.getData(pData[3],4,5) == 1){
			air_obj.cycleMode(1);//in
		}else if(Util.getData(pData[3],4,5) == 2){
			air_obj.cycleMode(3);//auto
		}else{
			air_obj.cycleMode(2);//out
		}
		air_obj.setEcon(Util.getData(pData[3],1));
		air_obj.rearDisFog(Util.getData(pData[4],5));
		air_obj.frontDisFog(Util.getData(pData[4],4));
		air_obj.rightChairHeat(Util.getData(pData[4],2, 3));
		air_obj.leftChairHeat(Util.getData(pData[4],0, 1));
		air_obj.windMode(dealWindMode(pData[6] & 0xff));

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_22_MULAN){
			air_obj.windLevelMax(11);
			if(pData[7] == 15){
				air_obj.windLevel(11);
				air_obj.SmallAuto(1);
			}else {
				air_obj.windLevel(pData[7]&0xff);
				air_obj.SmallAuto(0);
			}
		}else {
			air_obj.windLevelMax(8);
			if(pData[7] == 15){
				air_obj.windLevel(8);
				air_obj.SmallAuto(1);
			}else {
				air_obj.windLevel(pData[7]&0xff);
				air_obj.SmallAuto(0);
			}
		}

		if(pData[8] == (byte)0xFF){
			air_obj.setLeftTemp( "HI");
		}else if(pData[8] == (byte)0xFE){
			air_obj.setLeftTemp( "LO");
		}else {
			air_obj.setLeftTemp( (pData[8]*0.5f) + "℃");
		}

		if(pData[9] == (byte)0xFF){
			air_obj.setRightTemp( "HI");
		}else if(pData[9] == (byte)0xFE){
			air_obj.setRightTemp( "LO");
		}else {
			air_obj.setRightTemp( (pData[9]*0.5f) + "℃");
		}

		mCanBaseData.outdoortemp = ( (pData[13] & 0xff) * 0.5f - 40.0f) + "℃";

		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		mCanBaseData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanBaseData, 0);
	}

	private int dealWindMode(int data){
		switch (data){
			case 0x01:
				return MyContants.WM_AUTO;
			case 0x02:
				return MyContants.WM_UP;
			case 0x03:
				return MyContants.WM_DOWN;
			case 0x05:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x06:
				return MyContants.WM_PARALLEL;
			case 0x0C:
				return MyContants.WM_UP_DOWN;
			case 0x0D:
				return MyContants.WM_UP_PARALLEL;
			case 0x0E:
				return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return MyContants.WM_NULL;
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] data = new byte[4];
		data[0] = 0x02;
		data[1] = 0x3D;
		switch(v.getId()){
			case R.id.air_set_air_off_on:
				data[2] = 0x01;
				break;
			case R.id.air_set_ac:
				data[2] = 0x02;
				break;
			case R.id.air_set_dual:
				data[2] = 0x03;
				break;
			case R.id.air_set_auto:
				data[2] = 0x04;
				break;
			case R.id.air_set_fornt_heat:
				data[2] = 0x05;
				break;
			case R.id.air_set_back_heat:
				data[2] = 0x06;
				break;
			case R.id.air_set_cycle_btn:
				data[2] = 0x07;
				break;
			case R.id.air_set_wind_up:
				data[2] = 0x08;
				break;
			case R.id.air_set_wind_palle:
				data[2] = 0x09;
				break;
			case R.id.air_set_wind_down:
				data[2] = 0x0A;
				break;
			case R.id.air_set_fan_add:
				data[2] = 0x0B;
				break;
			case R.id.air_set_fan_dec:
				data[2] = 0x0C;
				break;
			case R.id.air_set_left_t_add:
				data[2] = 0x0D;
				break;
			case R.id.air_set_left_t_dec:
				data[2] = 0x0E;
				break;
			case R.id.air_set_right_t_add:
				data[2] = 0x0F;
				break;
			case R.id.air_set_right_t_dec:
				data[2] = 0x10;
				break;
			case R.id.air_set_left_heat:
				data[2] = 0x11;
				break;
			case R.id.air_set_right_heat:
				data[2] = 0x12;
				break;
			case R.id.air_set_wind_pall_down:
				data[2] = 0x1B;
				break;
			case R.id.air_set_wind_up_down:
				data[2] = 0x1C;
				break;
			case R.id.air_set_eco:
				data[2] = 0x28;
				break;
		}
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			data[3] = 0x01;
			sendCmdToCan(data, data.length);
		}
		if (event.getAction() == MotionEvent.ACTION_UP) {
			data[3] = 0x00;
			sendCmdToCan(data, data.length);
		}
		return super.callBackOnTouch(v, event);
	}

	//
	private void readRadarInfo(byte[] pData){
		mRadarVedioView.mRearLeft = getRadarLevel(pData[2]&0xFF);
		mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]&0xFF);
		mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]&0xFF);
		mRadarVedioView.mRearRight = getRadarLevel(pData[5]&0xFF);
		mRadarVedioView.mFrontLeft = getRadarLevel(pData[6]&0xFF);
		mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[7]&0xFF);
		mRadarVedioView.mFrontMidRight = getRadarLevel(pData[8]&0xFF);
		mRadarVedioView.mFrontRight = getRadarLevel(pData[9]&0xFF);
		if (mRadarVedioView.getShow() && pData[12] == 0x01) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	private int getRadarLevel(int data){
		int result = 8;
		if(data == 0){
			result = 8;
		} else if(data <= 2){
			result = 7;
		}else if(data <= 4){
			result = 6;
		}else if(data <= 6){
			result = 5;
		}else if(data <= 8){
			result = 4;
		}else if(data <= 10){
			result = 3;
		}else if(data <= 12){
			result = 2;
		}else if(data <= 15){
			result = 1;
		}
		return result;
	}

	//车辆行驶油耗信息
	ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<ICarInfoItem>();
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}
	ICarInfoItem itemEngineRotation = new CarInfoItem();
	ICarInfoItem itemEngineSpeed = new CarInfoItem();
	ICarInfoItem itemBatteryVolt = new CarInfoItem();
	//
	ICarInfoItem itemTotalTrip = new CarInfoItem();
	ICarInfoItem item250AvgOil = new CarInfoItem();
	ICarInfoItem itemOilTrip = new CarInfoItem();
	ICarInfoItem item250AvgElectric = new CarInfoItem();
	ICarInfoItem itemElectricTrip = new CarInfoItem();
	ICarInfoItem itemRemainingTrip = new CarInfoItem();

	ICarInfoItem itemTotalEleTrip = new CarInfoItem();
	ICarInfoItem itemAvailableTrip = new CarInfoItem();
	ICarInfoItem itemAvailableBattery = new CarInfoItem();
	ICarInfoItem itemAverageConsumption = new CarInfoItem();
	ICarInfoItem itemAirAccessoriesStart = new CarInfoItem();
	ICarInfoItem itemProwerCycle = new CarInfoItem();
	ICarInfoItem itemDriverConsumption = new CarInfoItem();
	ICarInfoItem itemTotalConsumption = new CarInfoItem();
	ICarInfoItem itemAirAccessoriesLast= new CarInfoItem();
	ICarInfoItem itemDriveLast = new CarInfoItem();
	ICarInfoItem itemTotalLast = new CarInfoItem();
	ICarInfoItem itemDischargePower = new CarInfoItem();

	private void readCarInfo(byte[] pData){
		if(pData[1] == 0x32){
			itemEngineRotation.setTitle(getStr(R.string.hw_cq_rotation));
			itemEngineRotation.setValue(Util.get2byteToInt(pData[4], pData[5])+getStr(R.string.round));
			if(!myCarInfoList.contains(itemEngineRotation)){
				myCarInfoList.add(itemEngineRotation);
			}

			itemEngineSpeed.setTitle(getStr(R.string.hw_cq_speed));
			itemEngineSpeed.setValue(Util.get2byteToInt(pData[6], pData[7])+"km/h");
			if(!myCarInfoList.contains(itemEngineSpeed)){
				myCarInfoList.add(itemEngineSpeed);
			}

			itemBatteryVolt.setTitle(getStr(R.string.hw_haval_volt));
			itemBatteryVolt.setValue(((pData[8]&0xFF)/10.0f + 3) +"V");
			if(!myCarInfoList.contains(itemBatteryVolt)){
				myCarInfoList.add(itemBatteryVolt);
			}
		}
		if(pData[1] == 0x34){
			itemTotalTrip.setTitle(getStr(R.string.raise_total_trip));
			itemTotalTrip.setValue(Util.get3byteToInt(pData[6],pData[7],pData[8])/10.0f +" km");
			if(!myCarInfoList.contains(itemTotalTrip)){
				myCarInfoList.add(itemTotalTrip);
			}

			item250AvgOil.setTitle(getStr(R.string.average_fuel_consumption));
			item250AvgOil.setValue(Util.get2byteToInt(pData[9], pData[10])/10.0f +" L/100km");
			if(!myCarInfoList.contains(item250AvgOil)){
				myCarInfoList.add(item250AvgOil);
			}

			itemOilTrip.setTitle(getStr(R.string.oil_life));
			itemOilTrip.setValue(Util.get2byteToInt(pData[12], pData[13]) +" km");
			if(!myCarInfoList.contains(itemOilTrip)){
				myCarInfoList.add(itemOilTrip);
			}

			item250AvgElectric.setTitle(getStr(R.string.average_power_consumption));
			item250AvgElectric.setValue(Util.get2byteToInt(pData[14], pData[15])/10.0f +" kWh/100km");
			if(!myCarInfoList.contains(item250AvgElectric)){
				myCarInfoList.add(item250AvgElectric);
			}

			itemElectricTrip.setTitle(getStr(R.string.electric_endurance));
			itemElectricTrip.setValue(Util.get2byteToInt(pData[17], pData[18]) +" km");
			if(!myCarInfoList.contains(itemElectricTrip)){
				myCarInfoList.add(itemElectricTrip);
			}

			itemRemainingTrip.setTitle(getStr(R.string.raise_available_trip));
			itemRemainingTrip.setValue(Util.get2byteToInt(pData[22], pData[23]) +" km");
			if(!myCarInfoList.contains(itemRemainingTrip)){
				myCarInfoList.add(itemRemainingTrip);
			}
		}
		if(pData[1] == 0x17){
			itemTotalEleTrip.setTitle(getStr(R.string.hw_jac_sum_mile));
			itemTotalEleTrip.setValue(Util.get3byteToInt(pData[2],pData[3],pData[4])/10.0f +" km");
			if(!myCarInfoList.contains(itemTotalEleTrip)){
				myCarInfoList.add(itemTotalEleTrip);
			}

			itemAvailableTrip.setTitle(getStr(R.string.lefttrip));
			itemAvailableTrip.setValue(Util.get2byteToInt(pData[5],pData[6])/10.0f +" km");
			if(!myCarInfoList.contains(itemAvailableTrip)){
				myCarInfoList.add(itemAvailableTrip);
			}

			itemAvailableTrip.setTitle(getStr(R.string.lefttrip));
			itemAvailableTrip.setValue(Util.get2byteToInt(pData[5],pData[6])/10.0f + getStr(R.string.km));
			if(!myCarInfoList.contains(itemAvailableTrip)){
				myCarInfoList.add(itemAvailableTrip);
			}

			itemAvailableBattery.setTitle(getStr(R.string.item2_available_battery));
			itemAvailableBattery.setValue( (pData[7] & 0xff) + getStr(R.string.xbs_bnbn_unit_bfb));
			if(!myCarInfoList.contains(itemAvailableBattery)){
				myCarInfoList.add(itemAvailableBattery);
			}

			itemAverageConsumption.setTitle(getStr(R.string.average_electricity_consumption));
			itemAverageConsumption.setValue( Util.get2byteToInt(pData[9],pData[10])/10.0f+ getStr(R.string.UnitEletric_0));
			if(!myCarInfoList.contains(itemAverageConsumption)){
				myCarInfoList.add(itemAverageConsumption);
			}

			itemAirAccessoriesStart.setTitle(getStr(R.string.str_power_air_accessories_start));
			itemAirAccessoriesStart.setValue( Util.get2byteToInt(pData[11],pData[12])/10.0f+ "KW");
			if(!myCarInfoList.contains(itemAverageConsumption)){
				myCarInfoList.add(itemAverageConsumption);
			}

			itemDriverConsumption.setTitle(getStr(R.string.str_driving_power_consumption));
			itemDriverConsumption.setValue(Util.get2byteToInt(pData[13],pData[14])/10.0f + "KW");
			if(!myCarInfoList.contains(itemDriverConsumption)){
				myCarInfoList.add(itemDriverConsumption);
			}

			itemProwerCycle.setTitle(getStr(R.string.hw_jac_power_cyc));
			itemProwerCycle.setValue(Util.get2byteToInt(pData[15],pData[16])/10.0f + "KW");
			if(!myCarInfoList.contains(itemProwerCycle)){
				myCarInfoList.add(itemProwerCycle);
			}

			itemTotalConsumption.setTitle(getStr(R.string.str_total_power_consumption));
			itemTotalConsumption.setValue(Util.get2byteToInt(pData[17],pData[18]) / 10.0f + "KW" );
			if(!myCarInfoList.contains(itemTotalConsumption)){
				myCarInfoList.add(itemTotalConsumption);
			}

			itemAirAccessoriesLast.setTitle(getStr(R.string.str_power_air_accessories_last));
			itemAirAccessoriesLast.setValue(Util.get2byteToInt(pData[20],pData[21]) / 10.0f + "KW" );
			if(!myCarInfoList.contains(itemAirAccessoriesLast)){
				myCarInfoList.add(itemAirAccessoriesLast);
			}

			itemDriveLast.setTitle(getStr(R.string.str_drive_consumption_last));
			itemDriveLast.setValue(Util.get2byteToInt(pData[22],pData[23]) / 10.0f + "KW" );
			if(!myCarInfoList.contains(itemDriveLast)){
				myCarInfoList.add(itemDriveLast);
			}

			itemTotalLast.setTitle(getStr(R.string.str_total_consumption_last));
			itemTotalLast.setValue(Util.get2byteToInt(pData[24],pData[25]) / 10.0f + "KW" );
			if(!myCarInfoList.contains(itemTotalLast)){
				myCarInfoList.add(itemTotalLast);
			}

			itemDischargePower.setTitle(getStr(R.string.str_charge_discharge_power));
			itemDischargePower.setValue(Util.get2byteToInt(pData[26],pData[27]) / 10.0f + "KW" );
			if(!myCarInfoList.contains(itemDischargePower)){
				myCarInfoList.add(itemDischargePower);
			}
		}

		mCanBaseData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanBaseData, pData[1]);
	}

	//胎压
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();
	@Override
	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}

	private void initTpmsView(Context mContext){
		front_left_tpms=new TPMS(mContext);
		front_right_tpms=new TPMS(mContext);
		rear_left_tpms=new TPMS(mContext);
		rear_right_tpms=new TPMS(mContext);
		bk_tpms=new TPMS(mContext);

		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);

		tpmsList.add(front_left_tpms);
		tpmsList.add(front_right_tpms);
		tpmsList.add(rear_left_tpms);
		tpmsList.add(rear_right_tpms);
		tpmsList.add(bk_tpms);
	}

	private void readTPMS(byte[] pData){
		//胎压值
		if(pData[4] == (byte)0xFF) {
			front_left_tpms.setPressureStr("--");
		}else {
			front_left_tpms.setPressureStr(
					String.format("%.1f", (0.1f * (pData[4] & 0xFF))) + "Bar");
		}
		if(pData[5] == (byte)0xFF) {
			front_right_tpms.setPressureStr("--");
		}else {
			front_right_tpms.setPressureStr(
					String.format("%.1f", (0.1f * (pData[5] & 0xFF))) + "Bar");
		}
		if(pData[6] == (byte)0xFF) {
			rear_left_tpms.setPressureStr("--");
		}else {
			rear_left_tpms.setPressureStr(
					String.format("%.1f", (0.1f * (pData[6] & 0xFF))) + "Bar");
		}
		if(pData[7] == (byte)0xFF) {
			rear_right_tpms.setPressureStr("--");
		}else {
			rear_right_tpms.setPressureStr(
					String.format("%.1f", (0.1f * (pData[7] & 0xFF))) + "Bar");
		}
		//轮胎内温度
		if(pData[9] == (byte)0xFF ){
			front_left_tpms.setTempStr("--");
		}else {
			front_left_tpms.setTempStr(((pData[9] & 0xFF) - 60) + "℃");
		}
		if(pData[10] == (byte)0xFF ){
			front_right_tpms.setTempStr("--");
		}else {
			front_right_tpms.setTempStr(((pData[10] & 0xFF) - 60) + "℃");
		}
		if(pData[11] == (byte)0xFF ){
			rear_left_tpms.setTempStr("--");
		}else {
			rear_left_tpms.setTempStr(((pData[11] & 0xFF) - 60) + "℃");
		}
		if(pData[12] == (byte)0xFF ){
			rear_right_tpms.setTempStr("--");
		}else {
			rear_right_tpms.setTempStr(((pData[12] & 0xFF) - 60) + "℃");
		}

		mCanBaseData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanBaseData, MyContants.TYRE_BK);
	}

	//中控设置
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}
	ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
	ArrayList<ISettingItem> settingList_two=new ArrayList<ISettingItem>();
	ArrayList<ISettingItem> settingList_three=new ArrayList<ISettingItem>();
	ArrayList<ISettingItem> settingList_four=new ArrayList<ISettingItem>();
	IMenuItem menuSetting_one =new MenuItem();
	IMenuItem menuSetting_two =new MenuItem();
	IMenuItem menuSetting_three =new MenuItem();
	IMenuItem menuSetting_four = new MenuItem();

	//0x31 - 0x3A
	ISettingItem airAutoModeWind = new SettingItem();
	ISettingItem airDualTempSet = new SettingItem();
	ISettingItem airFrontAutoDisfog = new SettingItem();
	ISettingItem airRearDisfog = new SettingItem();
	ISettingItem airEco = new SettingItem();

	//0x66 - 0x6F
	ISettingItem itemTurningFeel = new SettingItem();
	ISettingItem itemRadarWarmSound = new SettingItem();
	ISettingItem itemOffAutoUnlock = new SettingItem();
	ISettingItem itemGreetingLamp = new SettingItem();
	ISettingItem itemGreetingTime = new SettingItem();
	ISettingItem itemRemoteUnlockMode = new SettingItem();
	ISettingItem itemCarWindowCtrl = new SettingItem();
	ISettingItem itemRainBrushCtrl = new SettingItem();
	ISettingItem itemDoorLockCtrl = new SettingItem();
	ISettingItem itemPanelBrightness = new SettingItem();
	ISettingItem itemIntelligentNearCarUnlock = new SettingItem();
	ISettingItem itemHomeReverseLight = new SettingItem();
	ISettingItem itemHomeDippedLight = new SettingItem();
	ISettingItem itemHomeFogLight = new SettingItem();
	ISettingItem itemSeekCarReverseLight = new SettingItem();
	ISettingItem itemSeekCarDippedLight = new SettingItem();
	ISettingItem itemSeekCarFogLight = new SettingItem();
	ISettingItem itemHomeLightTime = new SettingItem();
	ISettingItem itemSeekCarTime = new SettingItem();
	ISettingItem itemFindingIndicator = new SettingItem();
	ISettingItem itemAccompanyHome = new SettingItem();
	ISettingItem itemSeekCarIndicator = new SettingItem();
	ISettingItem itemRearMirrorFold = new SettingItem();
	ISettingItem itemRunningAutoLock = new SettingItem();
	ISettingItem itemCarStabilityCtrl = new SettingItem();
	ISettingItem itemEcoDriving = new SettingItem();
	ISettingItem itemBatteryManagement = new SettingItem();
	ISettingItem itemWarningPedestrian = new SettingItem();
	ISettingItem itemTrunkOpen = new SettingItem();
	ISettingItem itemPedestrianAutoBrake = new SettingItem();
	ISettingItem itemDrivingMode = new SettingItem();
	ISettingItem itemDrivingModePower = new SettingItem();
	ISettingItem itemDrivingModeTurn = new SettingItem();
	ISettingItem itemDrivingModeAir = new SettingItem();
	ISettingItem itemSpeedAssist = new SettingItem();
	ISettingItem itemSpeedAssistMode = new SettingItem();
	ISettingItem itemLaneDepartWarn = new SettingItem();
	ISettingItem itemLaneDepartSense = new SettingItem();
	ISettingItem itemWarningSound = new SettingItem();
	ISettingItem itemShakingWarn = new SettingItem();
	ISettingItem itemLaneKeepSystem = new SettingItem();
	ISettingItem itemLaneKeepMode = new SettingItem();
	ISettingItem itemLaneWarnSense = new SettingItem();
	ISettingItem itemTrafficJam = new SettingItem();
	ISettingItem itemFrontCrashSys = new SettingItem();
	ISettingItem itemFrontCrashMode = new SettingItem();
	ISettingItem itemFrontCrashSense = new SettingItem();
	ISettingItem itemBlindArea = new SettingItem();
	ISettingItem itemChangeLane = new SettingItem();
	ISettingItem itemRearDriving = new SettingItem();
	ISettingItem itemRearTraffic = new SettingItem();
	ISettingItem itemLimitSpeed = new SettingItem();
	ISettingItem itemLimitSpeedValue = new SettingItem();
	ISettingItem itemFoglight = new SettingItem();
	ISettingItem itemSavingMode = new SettingItem();
	ISettingItem itemPowerCycle = new SettingItem();
	ISettingItem itemDiringMode = new SettingItem();
	ISettingItem itemResetTpms = new SettingItem();
	ISettingItem itemFactoryRestore = new SettingItem();
	ISettingItem itemLanguage = new SettingItem();
	ISettingItem item_6F7C=new SettingItem();
	ISettingItem item_6F7D=new SettingItem();
	ISettingItem item_6F7E=new SettingItem();


	//0xE8 - 0xF2 全景开关和视角控制放在全景屏上
	ISettingItem screen360Start = new SettingItem();
	ISettingItem screen360TurnLight = new SettingItem();
	ISettingItem screen360Mode = new SettingItem();
	ISettingItem screenAssistLine = new SettingItem();

	ISettingItem itemLimitValue = new SettingItem();
	ISettingItem item_6E05 = new SettingItem();
	ISettingItem item_6E07 = new SettingItem();
	ISettingItem item_6E0C = new SettingItem();
	ISettingItem item_6E0D = new SettingItem();
	ISettingItem item_6E0E = new SettingItem();
	ISettingItem itemDiyBtn = new SettingItem();

	//仪表亮度
	private int valuePanelBrightness = 0;//0-10
	//后备箱开启程度
	private int valueTrunkOpen = 0x33;//0x33-0x7F
	//限速报警值
	private int valueLimitSpeed = 30;//30-240 步进5

	private void initSetting(){
		initAirSet();
		initCarSet();
		initScreenSet();
		initChargeSet();

		//列表清空
		settingList_one.clear();
		settingList_two.clear();
		settingList_three.clear();
		settingList_four.clear();
		//
		if( isReatem() ){
			settingList_one=addToSettingItem(settingList_one, airAutoModeWind);
			settingList_one=addToSettingItem(settingList_one, airDualTempSet);
			settingList_one=addToSettingItem(settingList_one, airRearDisfog);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_22_MULAN){
			settingList_one=addToSettingItem(settingList_one, airAutoModeWind);
			settingList_one=addToSettingItem(settingList_one, airRearDisfog);
			settingList_one=addToSettingItem(settingList_one, airEco);
		} else {
			settingList_one=addToSettingItem(settingList_one, airAutoModeWind);
			settingList_one=addToSettingItem(settingList_one, airDualTempSet);
			settingList_one=addToSettingItem(settingList_one, airRearDisfog);
			settingList_one=addToSettingItem(settingList_one, airFrontAutoDisfog);
		}
		//
		addItemByCarType();
		if( hasLanguageSetting() ){
			settingList_two=addToSettingItem(settingList_two, itemLanguage);
		}
		//
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20ZS
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_19ZS
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20HS) {
			settingList_three = addToSettingItem(settingList_three, screen360Start);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20ZS
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_19ZS
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20HS
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20I5) {
			settingList_three = addToSettingItem(settingList_three, screen360TurnLight);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20I5
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20HS){
			settingList_three = addToSettingItem(settingList_three, screen360Mode);
			settingList_three = addToSettingItem(settingList_three, screenAssistLine);
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_22_MULAN){
			settingList_four = addToSettingItem(settingList_four, itemLimitValue);
			settingList_four = addToSettingItem(settingList_four, item_6E05);
			settingList_four = addToSettingItem(settingList_four, item_6E07);
			settingList_four = addToSettingItem(settingList_four, item_6E0C);
			settingList_four = addToSettingItem(settingList_four, item_6E0D);
			settingList_four = addToSettingItem(settingList_four, item_6E0E);
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_MG_20MG3){
			settingList_one.clear();
			settingList_two.clear();
			settingList_three.clear();
			settingList_four.clear();
		}

		settingList_two = addToSettingItem(settingList_two, itemDiyBtn);

		//列表命名加入menu
		menuSetting_one.setMenuTitle(getStr(R.string.hw_gm_air_sys_set));
		menuSetting_one.setSettingItem(settingList_one);
		menuSetting_two.setMenuTitle(getStr(R.string.original_vehicle_setting));
		menuSetting_two.setSettingItem(settingList_two);
		menuSetting_three.setMenuTitle(getStr(R.string.screen_setting));
		menuSetting_three.setSettingItem(settingList_three);
		menuSetting_four.setMenuTitle(getStr(R.string.hw_jh_str_charge_set));
		menuSetting_four.setSettingItem(settingList_four);

		//所有menu汇总
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20I5
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20RX3
			|| isReatem()) {
			allMenu = addToMenu(allMenu, menuSetting_one);
		}

		allMenu=addToMenu(allMenu, menuSetting_two);
		allMenu=addToMenu(allMenu, menuSetting_three);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_22_MULAN ) {
			allMenu = addToMenu(allMenu, menuSetting_four);
		}
	}

	private void initAirSet(){
		airAutoModeWind.setItemTitle(getStr(R.string.hw_gm_auto_wind_mode));
		String[][] strAir1 = {
				{getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
				{"023A0100","023A0101","023A0102"},
		};
		airAutoModeWind.setItemDialogStr(strAir1);
		//
		airDualTempSet.setItemTitle(getStr(R.string.zone_temp_setting));
		String[][] strAir4 = {
				{getStr(R.string.default_single_reqion), getStr(R.string.default_two_reqion), getStr(R.string.last_setting)},
				{"023A0400","023A0401","023A0402"},
		};
		airDualTempSet.setItemDialogStr(strAir4);
		//
		airFrontAutoDisfog.setItemTitle(getStr(R.string.djgm_FrontAuto));
		String[][] strAirA = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"023A0A00","023A0A01"},
		};
		airFrontAutoDisfog.setItemDialogStr(strAirA);
		//
		airRearDisfog.setItemTitle(getStr(R.string.rear_window_fog_removal_linkage));
		String[][] strAir10 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"023A1000","023A1001"},
		};
		airRearDisfog.setItemDialogStr(strAir10);

		airEco.setItemTitle(getStr(R.string.str_follow_eco));
		String[][] strEco = {
				{getStr(R.string.close),getStr(R.string.open)},
				{"023A1500","023A1501"}
		};
		airEco.setItemDialogStr(strEco);
	}

	private void initCarSet() {
		itemTurningFeel.setItemTitle(getStr(R.string.turn_to_feel));
		String[][] str03 = {
				{getStr(R.string.nomal), getStr(R.string.hw_bk_comfort), getStr(R.string.exercise)},
				{"046F03000000", "046F03010000", "046F03020000"}
		};
		itemTurningFeel.setItemDialogStr(str03);

		itemRadarWarmSound.setItemTitle(getStr(R.string.radar_alarm_sound));
		String[][] str04 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F04000000", "046F04010000"}
		};
		itemRadarWarmSound.setItemDialogStr(str04);

		itemOffAutoUnlock.setItemTitle(getStr(R.string.auto_fire_extinguishing));
		String[][] str06 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F06000000", "046F06010000"}
		};
		itemOffAutoUnlock.setItemDialogStr(str06);

		itemGreetingLamp.setItemTitle(getStr(R.string.bnr_jp_welcome_light));
		String[][] str08 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F08000000", "046F08010000"}
		};
		itemGreetingLamp.setItemDialogStr(str08);

		itemGreetingTime.setItemTitle(getStr(R.string.welcome_guest_light_keep_time));
		String[][] str09 = {
				{"30S", "60S", "90S"},
				{"046F09000000", "046F09010000", "046F09020000"}
		};
		itemGreetingTime.setItemDialogStr(str09);

		itemRemoteUnlockMode.setItemTitle(getStr(R.string.remote_control_unlock_setting));
		String[][] str12 = {
				{getStr(R.string.raise_only_driver_door), getStr(R.string.raise_all_doors)},
				{"046F12000000", "046F12010000"}
		};
		itemRemoteUnlockMode.setItemDialogStr(str12);

		itemCarWindowCtrl.setItemTitle(getStr(R.string.str_window_locking));
		String[][] str13 = {
				{getStr(R.string.kmrODB_unlock), getStr(R.string.kmrODB_lock)},
				{"046F13000000", "046F13010000"}
		};
		itemCarWindowCtrl.setItemDialogStr(str13);

		itemDiyBtn.setItemTitle(getStr(R.string.str_custom_buttons));
		String[][] strDiyBtn = {
				{ "RADIO", "MUSIC", "AUX", "PLAY/PAUSE", "MENU"},
				{"", "", "", "", ""}
		};
		itemDiyBtn.setItemDialogStr(strDiyBtn);
		int btnType =  (Integer) mSharedPreferencesUtil.get("raise_custom_btn", 0);
		itemDiyBtn.setItemIndex(btnType);
		//0x14,0x16,0x17

//		Object obj18[][] = {{R.string.space}, {"046F18"}};
//		itemPanelBrightness.setItemDialogObject(obj18);
//		itemPanelBrightness.setItemTitleRid(R.string.MGGS_Instrument_brightness);
//		itemPanelBrightness.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
//		itemPanelBrightness.setItemIndexMax(10);
//		itemPanelBrightness.setItemIndexMin(0);
//		itemPanelBrightness.setItemIndexSetup(1);
		Object[][] object = {{R.string.space}, {"0000"}};
		itemPanelBrightness.setItemDialogObject(object);
		itemPanelBrightness.setItemTitleRid(R.string.MGGS_Instrument_brightness);
		itemPanelBrightness.setItemTitle(getStr(R.string.MGGS_Instrument_brightness));
		itemPanelBrightness.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemPanelBrightness.setShowValue(valuePanelBrightness+"");

		itemIntelligentNearCarUnlock.setItemTitle(
				getStr(R.string.MGGS_IntelligentNearVehicleUnlock));
		String[][] str20 = {
				{getStr(R.string.raise_only_driver_door), getStr(R.string.raise_all_doors)},
				{"046F20000000", "046F20010000"}
		};
		itemIntelligentNearCarUnlock.setItemDialogStr(str20);

		itemHomeReverseLight.setItemTitle(getStr(R.string.company_home_reverse_light));
		String[][] str23 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F23000000", "046F23010000"}
		};
		itemHomeReverseLight.setItemDialogStr(str23);
		itemHomeDippedLight.setItemTitle(getStr(R.string.company_home_dipped_light));
		String[][] str24 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F24000000", "046F24010000"}
		};
		itemHomeDippedLight.setItemDialogStr(str24);
		itemHomeFogLight.setItemTitle(getStr(R.string.company_home_fog_light));
		String[][] str25 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F25000000", "046F25010000"}
		};
		itemHomeFogLight.setItemDialogStr(str25);

		itemSeekCarReverseLight.setItemTitle(getStr(R.string.find_car_reverse_light));
		String[][] str26 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F26000000", "046F26010000"}
		};
		itemSeekCarReverseLight.setItemDialogStr(str26);
		itemSeekCarDippedLight.setItemTitle(getStr(R.string.find_car_dipped_light));
		String[][] str27 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F27000000", "046F27010000"}
		};
		itemSeekCarDippedLight.setItemDialogStr(str27);
		itemSeekCarFogLight.setItemTitle(getStr(R.string.find_car_fog_light));
		String[][] str28 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F28000000", "046F28010000"}
		};
		itemSeekCarFogLight.setItemDialogStr(str28);

		itemHomeLightTime.setItemTitle(getStr(R.string.company_home_last_time));
		String[][] str29 = {
				{getStr(R.string.thirty_second), getStr(R.string.one_minute),
						getStr(R.string.one_min_30_second), getStr(R.string.two_min),
						getStr(R.string.two_min_30_second), getStr(R.string.three_min),
						getStr(R.string.three_min_30_second), getStr(R.string.four_min),
						getStr(R.string.four_min_30_second), getStr(R.string.five_min),},
				{"046F29000000", "046F29010000","046F29020000", "046F29030000","046F29040000",
				"046F29050000", "046F29060000","046F29070000", "046F29080000","046F29090000"}
		};
		itemHomeLightTime.setItemDialogStr(str29);

		itemSeekCarTime.setItemTitle(getStr(R.string.company_home_last_time));
		String[][] str2A = {
				{getStr(R.string.thirty_second), getStr(R.string.one_minute),
						getStr(R.string.one_min_30_second), getStr(R.string.two_min),
						getStr(R.string.two_min_30_second), getStr(R.string.three_min),
						getStr(R.string.three_min_30_second), getStr(R.string.four_min),
						getStr(R.string.four_min_30_second), getStr(R.string.five_min),},
				{"046F2A000000", "046F2A010000","046F2A020000", "046F2A030000","046F2A040000",
				"046F2A050000", "046F2A060000","046F2A070000", "046F2A080000","046F2A090000"}
		};
		itemSeekCarTime.setItemDialogStr(str2A);

		itemFindingIndicator.setItemTitle(getStr(R.string.MGGS_VehicleFindingIndicator));
		String[][] str39 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F39000000", "046F39010000"}
		};
		itemFindingIndicator.setItemDialogStr(str39);

		itemAccompanyHome.setItemTitle(getStr(R.string.rs_cherry_FollowHome));
		String[][] str3A = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F3A000000", "046F3A010000"}
		};
		itemAccompanyHome.setItemDialogStr(str3A);

		itemSeekCarIndicator.setItemTitle(getStr(R.string.find_car_status));
		String[][] str3B = {
				{getStr(R.string.GMOnlyLight), getStr(R.string.GMLightOrHorn)},
				{"046F3B000000", "046F3B010000"}
		};
		itemSeekCarIndicator.setItemDialogStr(str3B);

		itemRearMirrorFold.setItemTitle(getStr(R.string.hw_haval_mirror));
		String[][] str3C = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F3C000000", "046F3C010000"}
		};
		itemRearMirrorFold.setItemDialogStr(str3C);

		itemRunningAutoLock.setItemTitle(getStr(R.string.auto_trip_lock));
		String[][] str3D = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F3D000000", "046F3D010000"}
		};
		itemRunningAutoLock.setItemDialogStr(str3D);

		itemCarStabilityCtrl.setItemTitle(getStr(R.string.MGGS_Body_Stability_Control));
		String[][] str41 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F41000000", "046F41010000"}
		};
		itemCarStabilityCtrl.setItemDialogStr(str41);

		itemEcoDriving.setItemTitle(getStr(R.string.bnr_roewe_eclo_driver));
		String[][] str42 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F42000000", "046F42010000"}
		};
		itemEcoDriving.setItemDialogStr(str42);

		itemBatteryManagement.setItemTitle(getStr(R.string.battery_management));
		String[][] str43 = {
				{getStr(R.string.smart_mode), getStr(R.string.battery_save), getStr(R.string.force_charging)},
				{"046F43000000", "046F43010000", "046F43020000"}
		};
		itemBatteryManagement.setItemDialogStr(str43);

		itemWarningPedestrian.setItemTitle(getStr(R.string.MGGS_Warning_pedestrian_cues));
		String[][] str44 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F44000000", "046F44010000"}
		};
		itemWarningPedestrian.setItemDialogStr(str44);

//		Object obj45[][] = {{R.string.space}, {"046F45"}};
//		itemTrunkOpen.setItemDialogObject(obj45);
//		itemTrunkOpen.setItemTitleRid(R.string.RCheryTrunkOpenLevel);
//		itemTrunkOpen.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
//		itemTrunkOpen.setItemIndexMax(0x7F);
//		itemTrunkOpen.setItemIndexMin(0x33);
//		itemTrunkOpen.setItemIndexSetup(1);
		itemTrunkOpen.setItemDialogObject(object);
		itemTrunkOpen.setItemTitleRid(R.string.RCheryTrunkOpenLevel);
		itemTrunkOpen.setItemTitle(getStr(R.string.RCheryTrunkOpenLevel));
		itemTrunkOpen.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemTrunkOpen.setShowValue(valueTrunkOpen+"");

		itemPedestrianAutoBrake.setItemTitle(getStr(R.string.RH_AutoParkingSystem));
		String[][] str46 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F46000000", "046F46010000"}
		};
		itemPedestrianAutoBrake.setItemDialogStr(str46);

		itemDrivingMode.setItemTitle(getStr(R.string.bnr_profile_infor));
		String[][] str51 = {
				{getStr(R.string.Eco), getStr(R.string.Standard),
					getStr(R.string.Sport),getStr(R.string.jeep_custom)},
				{"046F51000000", "046F51010000", "046F51020000", "046F51030000"}
		};
		itemDrivingMode.setItemDialogStr(str51);

		itemDrivingModePower.setItemTitle(getStr(R.string.power_res));
		String[][] str52 = {
				{getStr(R.string.Eco), getStr(R.string.Standard),
						getStr(R.string.Sport)},
				{"046F52000000", "046F52010000", "046F52020000"}
		};
		itemDrivingModePower.setItemDialogStr(str52);

		itemDrivingModeTurn.setItemTitle(getStr(R.string.air_trun_feel));
		String[][] str53 = {
				{getStr(R.string.lightness), getStr(R.string.Standard),
						getStr(R.string.calm)},
				{"046F53000000", "046F53010000", "046F53020000"}
		};
		itemDrivingModeTurn.setItemDialogStr(str53);

		itemDrivingModeAir.setItemTitle(getStr(R.string.air_comfor));
		String[][] str54 = {
				{getStr(R.string.Eco), getStr(R.string.Standard)},
				{"046F54000000", "046F54010000"}
		};
		itemDrivingModeAir.setItemDialogStr(str54);

		itemSpeedAssist.setItemTitle(getStr(R.string.car_speed_support));
		String[][] str61 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F61000000", "046F61010000"}
		};
		itemSpeedAssist.setItemDialogStr(str61);

		itemSpeedAssistMode.setItemTitle(getStr(R.string.car_speed_support_mode));
		String[][] str62 = {
				{getStr(R.string.manual_speed_limit), getStr(R.string.CherySpeedAlarm),
					getStr(R.string.intelegent_speed_limit)},
				{"046F62000000", "046F62010000", "046F62020000"}
		};
		itemSpeedAssistMode.setItemDialogStr(str62);

		itemLaneDepartWarn.setItemTitle(getStr(R.string.ldw));
		String[][] str63 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F63000000", "046F63010000"}
		};
		itemLaneDepartWarn.setItemDialogStr(str63);

		itemLaneDepartSense.setItemTitle(getStr(R.string.LaneDepartureSensitivity));
		String[][] str64 = {
				{getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
				{"046F64000000", "046F64010000", "046F64020000"}
		};
		itemLaneDepartSense.setItemDialogStr(str64);

		itemWarningSound.setItemTitle(getStr(R.string.hw_gm_warn_sound));
		String[][] str65 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F65000000", "046F65010000"}
		};
		itemWarningSound.setItemDialogStr(str65);

		itemShakingWarn.setItemTitle(getStr(R.string.vibration_remind));
		String[][] str66 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F66000000", "046F66010000"}
		};
		itemShakingWarn.setItemDialogStr(str66);

		itemLaneKeepSystem.setItemTitle(getStr(R.string.hw_bk_road_keep_assist));
		String[][] str67 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F67000000", "046F67010000"}
		};
		itemLaneKeepSystem.setItemDialogStr(str67);

		itemLaneKeepMode.setItemTitle(getStr(R.string.lane_keep_support_mode));
		String[][] str68 = {
				{getStr(R.string.super_high_alarm_1),
				getStr(R.string.alarm_lane_hold),
				getStr(R.string.alarm_lane_departure_assistance)},
				{"046F68000000", "046F68010000", "046F68020000"}
		};
		itemLaneKeepMode.setItemDialogStr(str68);

		itemLaneWarnSense.setItemTitle(getStr(R.string.alarm_sensitivity));
		String[][] str69 = {
				{getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
				{"046F69000000", "046F69010000", "046F69020000"}
		};
		itemLaneWarnSense.setItemDialogStr(str69);

		itemTrafficJam.setItemTitle(getStr(R.string.traffic_congestion_assistance_system));
		String[][] str6A = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F6A000000", "046F6A010000"}
		};
		itemTrafficJam.setItemDialogStr(str6A);

		itemFrontCrashSys.setItemTitle(getStr(R.string.front_crash_support_system));
		String[][] str6B = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F6B000000", "046F6B010000"}
		};
		itemFrontCrashSys.setItemDialogStr(str6B);

		itemFrontCrashMode.setItemTitle(getStr(R.string.front_support_mode));
		String[][] str6C = {
				{getStr(R.string.super_high_alarm_1), getStr(R.string.warning_auto_brake)},
				{"046F6C000000", "046F6C010000"}
		};
		itemFrontCrashMode.setItemDialogStr(str6C);

		itemFrontCrashSense.setItemTitle(getStr(R.string.front_warning_sensibility));
		String[][] str6D = {
				{getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
				{"046F6D000000", "046F6D010000", "046F6D020000"}
		};
		itemFrontCrashSense.setItemDialogStr(str6D);

		itemBlindArea.setItemTitle(getStr(R.string.RCheryVlindAreaDetect));
		String[][] str6E = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F6E000000", "046F6E010000"}
		};
		itemBlindArea.setItemDialogStr(str6E);

		itemChangeLane.setItemTitle(getStr(R.string.GolfReportHiwold157));
		String[][] str6F = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F6F000000", "046F6F010000"}
		};
		itemChangeLane.setItemDialogStr(str6F);

		itemRearDriving.setItemTitle(getStr(R.string.rear_steering_assist_system));
		String[][] str70 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F70000000", "046F70010000"}
		};
		itemRearDriving.setItemDialogStr(str70);

		itemRearTraffic.setItemTitle(getStr(R.string.rear_traffic_warning));
		String[][] str71 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F71000000", "046F71010000"}
		};
		itemRearTraffic.setItemDialogStr(str71);

		itemLimitSpeed.setItemTitle(getStr(R.string.limit_speed_switch));
		String[][] str72 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F72000000", "046F72010000"}
		};
		itemLimitSpeed.setItemDialogStr(str72);

//		Object obj73[][] = {{R.string.space}, {"046F73"}};
		itemLimitSpeedValue.setItemDialogObject(object);
		itemLimitSpeedValue.setItemTitleRid(R.string.limit_speed_index);
		itemLimitSpeedValue.setItemTitle(getStr(R.string.limit_speed_index));
		itemLimitSpeedValue.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemLimitSpeedValue.setShowValue(valueLimitSpeed+"");

		itemFoglight.setItemTitle(getStr(R.string.foglight));
		String[][] str75 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F75000000", "046F75010000"}
		};
		itemFoglight.setItemDialogStr(str75);

		itemSavingMode.setItemTitle(getStr(R.string.power_saving_mode));
		String[][] str77 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"046F77000000", "046F77010000"}
		};
		itemSavingMode.setItemDialogStr(str77);

		itemPowerCycle.setItemTitle(getStr(R.string.hw_jac_power_cyc));
		String[][] str78 = {
				{getStr(R.string.Mild), getStr(R.string.Moderate),getStr(R.string.strength),getStr(R.string.custom)},
				{"046F78000000", "046F78010000", "046F78020000", "046F78030000",}
		};
		itemPowerCycle.setItemDialogStr(str78);

		itemDiringMode.setItemTitle(getStr(R.string.driver_mode));
		String[][] str7B = {
				{getStr(R.string.Eco), getStr(R.string.Standard), getStr(R.string.sports), getStr(R.string.custom),getStr(R.string.snaow)},
				{"046F7B000000", "046F7B010000", "046F7B020000", "046F7B030000", "046F7B040000",}
		};
		itemDiringMode.setItemDialogStr(str7B);

		itemResetTpms.setItemTitle(getStr(R.string.tpms_reset_status));
		String[][] strA9 = {
				{getStr(R.string.cancel), getStr(R.string.reset_f)},
				{"046FA9000000", "046FA9010000"}
		};
		itemResetTpms.setItemDialogStr(strA9);

		itemFactoryRestore.setItemTitle(getStr(R.string.factory_reset));
		String[][] strAA = {
				{getStr(R.string.Cancel), getStr(R.string.OK)},
				{"046FAA000000", "046FAA010000"}
		};
		itemFactoryRestore.setItemDialogStr(strAA);

		item_6F7C.setItemTitle(getStr(R.string.str_li_sao_unlock_mode));
		String[][] str6F7C={
				{getStr(R.string.str_zhu_xi), getStr(R.string.str_yun_xi),getStr(R.string.str_teng_xi), getStr(R.string.str_yuan_xi)},
				{"046F7C000000", "046F7C010000","046F7C020000", "046F7C030000"}
		};
		item_6F7C.setItemDialogStr(str6F7C);

		item_6F7D.setItemTitle(getStr(R.string.str_li_sao_lock_mode));
		String[][] str6F7D={
				{getStr(R.string.str_zhu_xi), getStr(R.string.str_yun_xi),getStr(R.string.str_teng_xi), getStr(R.string.str_yuan_xi)},
				{"046F7D000000", "046F7D010000","046F7D020000", "046F7D030000"}
		};
		item_6F7D.setItemDialogStr(str6F7D);

		item_6F7E.setItemTitle(getStr(R.string.str_vehicle_lock_unlock_feedback));
		String[][] str6F7E={
				{getStr(R.string.OFF), getStr(R.string.car_blow_and_lighting),getStr(R.string.flash_light), getStr(R.string.car_blow)},
				{"046F7E000000", "046F7E010000","046F7E020000", "046F7E030000"}
		};
		item_6F7E.setItemDialogStr(str6F7E);

		itemLanguage.setItemTitle(getStr(R.string.HDF1_Language));
		String[][] strLanguage = {
			{getStr(R.string.English), getStr(R.string.Chinese)},
			{"029A0101", "029A0102"}
		};
		itemLanguage.setItemDialogStr(strLanguage);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Language))){
			itemLanguage.setItemIndex(which);
			mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanBaseData, 0);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_baic_front))){
			iSettingItem.setItemIndex(which);
			mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanBaseData, 0);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_360_side))){
			iSettingItem.setItemIndex(which);
			mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanBaseData, 0);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_baic_rear))){
			iSettingItem.setItemIndex(which);
			mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanBaseData, 0);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_custom_buttons))){
			iSettingItem.setItemIndex(which);
			mSharedPreferencesUtil.put("raise_custom_btn",which);
			mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanBaseData, 0);
		}
	}

	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		super.callBackSetClickLeft(iSettingItem);
		byte[] data = new byte[6];
		data[0] = 0x04;
		data[1] = 0x6F;
		data[4] = 0x00;
		data[5] = 0x00;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.MGGS_Instrument_brightness))){
			if(valuePanelBrightness > 0) {
				valuePanelBrightness--;
				itemPanelBrightness.setShowValue(valuePanelBrightness+"");
				data[2] = 0x18;
				data[3] = (byte) valuePanelBrightness;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.RCheryTrunkOpenLevel))){
			if(valueTrunkOpen > 0x33) {
				valueTrunkOpen--;
				itemTrunkOpen.setShowValue(valueTrunkOpen+"");
				data[2] = 0x45;
				data[3] = (byte) valueTrunkOpen;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.limit_speed_index))){
			if(valueLimitSpeed > 30) {
				valueLimitSpeed-=5;
				itemLimitSpeedValue.setShowValue(valueLimitSpeed+"");
				data[2] = 0x73;
				data[3] = (byte) valueLimitSpeed;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hwt_begin_hour))){
			int value = Integer.parseInt(iSettingItem.getShowValue());
			if(value > 0){
				value--;
				data[1] = 0x6E;
				data[2] = 0x08;
				data[3] = (byte) value;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hwt_begin_min))){
			int value = Integer.parseInt(iSettingItem.getShowValue());
			if(value > 0){
				value--;
				data[1] = 0x6E;
				data[2] = 0x09;
				data[3] = (byte) value;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hwt_end_hour))){
			int value = Integer.parseInt(iSettingItem.getShowValue());
			if(value > 0){
				value--;
				data[1] = 0x6E;
				data[2] = 0x0A;
				data[3] = (byte) value;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hwt_end_min))){
			int value = Integer.parseInt(iSettingItem.getShowValue());
			if(value > 0){
				value--;
				data[1] = 0x6E;
				data[2] = 0x0B;
				data[3] = (byte) value;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_charging_target_quantity))){
			int value = Integer.parseInt(iSettingItem.getShowValue());
			if(value > 30){
				value -= 10;
				iSettingItem.setShowValue(value + "");
				data[1] = 0x6E;
				data[2] = 0x0C;
				data[3] = (byte) value;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_discharge_cut_off_quantity))){
			int value = Integer.parseInt(iSettingItem.getShowValue());
			if(value > 20){
				value -= 10;
				iSettingItem.setShowValue(value + "");
				data[1] = 0x6E;
				data[2] = 0x0D;
				data[3] = (byte) value;
				sendCmdToCan(data, data.length);
			}
		}
		mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanBaseData, 0);
	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		super.callBackSetClickRight(iSettingItem);
		byte[] data = new byte[6];
		data[0] = 0x04;
		data[1] = 0x6F;
		data[4] = 0x00;
		data[5] = 0x00;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.MGGS_Instrument_brightness))){
			if(valuePanelBrightness < 10) {
				valuePanelBrightness++;
				itemPanelBrightness.setShowValue(valuePanelBrightness+"");
				data[2] = 0x18;
				data[3] = (byte) valuePanelBrightness;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.RCheryTrunkOpenLevel))){
			if(valueTrunkOpen < 0x7F) {
				valueTrunkOpen++;
				itemTrunkOpen.setShowValue(valueTrunkOpen+"");
				data[2] = 0x45;
				data[3] = (byte) valueTrunkOpen;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.limit_speed_index))){
			if(valueLimitSpeed < 240) {
				valueLimitSpeed+=5;
				itemLimitSpeedValue.setShowValue(valueLimitSpeed+"");
				data[2] = 0x73;
				data[3] = (byte) valueLimitSpeed;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hwt_end_min))){
			int value = Integer.parseInt(iSettingItem.getShowValue());
			if(value < 60 ){
				value++;
				iSettingItem.setShowValue(value + "");
				data[1] = 0x6E;
				data[2] = 0x0B;
				data[3] = (byte) value;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_charging_target_quantity))){
			int value = Integer.parseInt(iSettingItem.getShowValue());
			if(value < 100){
				value+=10;
				iSettingItem.setShowValue(value + "");
				data[1] = 0x6E;
				data[2] = 0x0C;
				data[3] = (byte) value;
				sendCmdToCan(data, data.length);
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_discharge_cut_off_quantity))){
			int value = Integer.parseInt(iSettingItem.getShowValue());
			if(value < 100){
				value+=10;
				iSettingItem.setShowValue(value + "");
				data[1] = 0x6E;
				data[2] = 0x0D;
				data[3] = (byte) value;
				sendCmdToCan(data, data.length);
			}
		}
		mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanBaseData, 0);
	}

	private void initScreenSet(){
		screen360Start.setItemTitle(getStr(R.string.look_around_vehicle_start));
		String[][] scr1 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"02F20B00","02F20B01"},
		};
		screen360Start.setItemDialogStr(scr1);

		screen360TurnLight.setItemTitle(getStr(R.string.turn_signal_at_low_speed));
		String[][] scr2 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"02F20C00","02F20C01"},
		};
		screen360TurnLight.setItemDialogStr(scr2);

		screen360Mode.setItemTitle(getStr(R.string.panorama_mode));
		String[][] scr3 = {
				{"2D", "3D"},
				{"02F21100","02F21101"},
		};
		screen360Mode.setItemDialogStr(scr3);

		screenAssistLine.setItemTitle(getStr(R.string.RCheryVehicleSupportLine));
		String[][] scr4 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.CheryStaticState),
					getStr(R.string.dynamic), getStr(R.string.CheryStaticDynamic)},
				{"02F21200","02F21201","02F21202","02F21203"},
		};
		screenAssistLine.setItemDialogStr(scr4);
	}

	private void initChargeSet(){

		itemLimitValue.setItemTitle(getStr(R.string.str_slow_charge_limit));
		String[][] strSlowCharge = {
				{ "6A","8A","16A", getStr(R.string.max) },
				{"046E040000","046E040100","046E040200","046E040300" },
		};
		itemLimitValue.setItemDialogStr(strSlowCharge);

		item_6E05.setItemTitle(getStr(R.string.str_intelligent_prower_battery));
		String[][] str05 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{"046E050000","046E050100",},
		};
		item_6E05.setItemDialogStr(str05);

		item_6E07.setItemTitle(getStr(R.string.str_immediate_discharge));
		String[][] str07 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{"046E070000","046E070100",},
		};
		item_6E07.setItemDialogStr(str07);

		item_6E0C.setItemTitle(getStr(R.string.str_charging_target_quantity));
		item_6E0C.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_6E0C.setShowValue("30");

		item_6E0D.setItemTitle(getStr(R.string.str_discharge_cut_off_quantity));
		item_6E0D.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_6E0D.setShowValue("20");

		item_6E0E.setItemTitle(getStr(R.string.str_electronic_gun_lock));
		String[][] str0E = {
				{getStr(R.string.kmrODB_unlock), getStr(R.string.kmrODB_lock) },
				{"046E0E0000","046E0E0100",},
		};
		item_6E0E.setItemDialogStr(str0E);
	}

	private void readSettingAir(byte[] pData){
		airAutoModeWind.setItemIndex(Util.getData(pData[4], 6,7));
		airDualTempSet.setItemIndex(Util.getData(pData[4], 0,1));
		airFrontAutoDisfog.setItemIndex(Util.getData(pData[5], 1));
		airRearDisfog.setItemIndex(Util.getData(pData[6], 3));
		airEco.setItemIndex(Util.getData(pData[6],2));
		mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanBaseData, 0);
	}

	private void readSetting0x66(byte[] pData){

		itemCarWindowCtrl.setItemIndex(Util.getData(pData[2],6));
		itemSavingMode.setItemIndex(Util.getData(pData[3],5));
		itemDrivingMode.setItemIndex(Util.getData(pData[3],2,4));
		itemFindingIndicator.setItemIndex(Util.getData(pData[4],0));
		itemFoglight.setItemIndex(Util.getData(pData[5],6));
		itemPowerCycle.setItemIndex(Util.getData(pData[8],2,3));

		itemIntelligentNearCarUnlock.setItemIndex(Util.getData(pData[4],7));
		itemRemoteUnlockMode.setItemIndex(Util.getData(pData[4],6));
		itemAccompanyHome.setItemIndex(Util.getData(pData[4], 5));
		itemSeekCarIndicator.setItemIndex(Util.getData(pData[4],4));
		itemResetTpms.setItemIndex( 1 - Util.getData(pData[4],3));
		itemRearMirrorFold.setItemIndex(Util.getData(pData[4],2));
		itemRunningAutoLock.setItemIndex(Util.getData(pData[4],1));

		itemOffAutoUnlock.setItemIndex(Util.getData(pData[5],5));
		itemGreetingLamp.setItemIndex(Util.getData(pData[5],4));
		itemTurningFeel.setItemIndex(Util.getData(pData[5],2,3));
		itemGreetingTime.setItemIndex(Util.getData(pData[5],0,1));

		itemCarStabilityCtrl.setItemIndex(Util.getData(pData[6],7));
		itemEcoDriving.setItemIndex(Util.getData(pData[6],6));
		itemHomeReverseLight.setItemIndex(Util.getData(pData[6],5));
		itemHomeDippedLight.setItemIndex(Util.getData(pData[6],4));
		itemHomeFogLight.setItemIndex(Util.getData(pData[6],3));
		itemSeekCarReverseLight.setItemIndex(Util.getData(pData[6],2));
		itemSeekCarDippedLight.setItemIndex(Util.getData(pData[6],1));
		itemSeekCarFogLight.setItemIndex(Util.getData(pData[6],0));

		itemHomeLightTime.setItemIndex(Util.getData(pData[7],4, 7));
		itemSeekCarTime.setItemIndex(Util.getData(pData[7],0, 3));

		itemPedestrianAutoBrake.setItemIndex(Util.getData(pData[8],5));
		itemRadarWarmSound.setItemIndex(Util.getData(pData[8],4));
		//制动能量回收 弹窗??
		itemBatteryManagement.setItemIndex(Util.getData(pData[8],0,1));

		itemDrivingMode.setItemIndex(Util.getData(pData[9], 6,7));
		itemDrivingModePower.setItemIndex(Util.getData(pData[9], 4,5));
		itemDrivingModeTurn.setItemIndex(Util.getData(pData[9], 2,3));
		itemDrivingModeAir.setItemIndex(Util.getData(pData[9], 0,1));

		itemWarningPedestrian.setItemIndex(Util.getData(pData[10], 7));
		itemWarningSound.setItemIndex(Util.getData(pData[10], 6));
		itemSpeedAssistMode.setItemIndex(Util.getData(pData[10], 4, 5));
		itemSpeedAssist.setItemIndex(Util.getData(pData[10], 3));
		itemLaneDepartWarn.setItemIndex(Util.getData(pData[10], 2));
		itemLaneDepartSense.setItemIndex(Util.getData(pData[10], 0,1));

		itemShakingWarn.setItemIndex(Util.getData(pData[11], 7));
		itemLaneKeepSystem.setItemIndex(Util.getData(pData[11], 6));
		itemLaneKeepMode.setItemIndex(Util.getData(pData[11], 4,5));
		itemLaneWarnSense.setItemIndex(Util.getData(pData[11], 2,3));
		itemFrontCrashSense.setItemIndex(Util.getData(pData[11], 0,1));

		itemFrontCrashMode.setItemIndex(Util.getData(pData[12], 7));
		itemFrontCrashSys.setItemIndex(Util.getData(pData[12], 6));
		itemTrafficJam.setItemIndex(Util.getData(pData[12], 5));
		itemBlindArea.setItemIndex(Util.getData(pData[12], 4));
		itemChangeLane.setItemIndex(Util.getData(pData[12], 3));
		itemRearDriving.setItemIndex(Util.getData(pData[12], 2));
		itemRearTraffic.setItemIndex(Util.getData(pData[12], 1));
		itemLimitSpeed.setItemIndex(Util.getData(pData[12], 0));

		valueLimitSpeed = Util.getData(pData[13], 0, 7);
		itemLimitSpeedValue.setShowValue(valueLimitSpeed+"");

		//PM2.5颜色指示
		valuePanelBrightness = Util.getData(pData[15],0,7);
		itemPanelBrightness.setShowValue(valuePanelBrightness+"");

		valueTrunkOpen = Util.getData(pData[16], 0,7);
		itemTrunkOpen.setShowValue(""+valueTrunkOpen);

		mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanBaseData, 0);
	}

	private void readSetting0x67(byte[] pData,int size){
		itemLimitValue.setItemIndex(Util.getData(pData[2],3,4));
		item_6E05.setItemIndex(Util.getData(pData[2],2));
		item_6E07.setItemIndex(Util.getData(pData[2],0));
		item_6E0E.setItemIndex(Util.getData(pData[7],7));
		mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanBaseData, 0);
	}

	private void readScreenSet(byte[] pData){
		screen360Start.setItemIndex(Util.getData(pData[2], 4));
		screen360Mode.setItemIndex(Util.getData(pData[2], 3));
		screen360TurnLight.setItemIndex(Util.getData(pData[2], 5));
		screenAssistLine.setItemIndex(Util.getData(pData[2], 6,7));
		mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanBaseData, 0);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20I5
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20HS
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_22_MULAN ) {
			if (pData[5] == 0x01) {
				handle360Video(true);
			}
			if (pData[5] == 0x00) {
				handle360Video(false);
			}
		}
	}

	private void addItemByCarType(){
		settingList_two=addToSettingItem(settingList_two, itemAccompanyHome);
		//
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20I5){
			settingList_two=addToSettingItem(settingList_two, itemGreetingLamp);
			settingList_two=addToSettingItem(settingList_two, itemGreetingTime);
			settingList_two=addToSettingItem(settingList_two, itemSeekCarIndicator);
			settingList_two=addToSettingItem(settingList_two, itemTurningFeel);
			settingList_two=addToSettingItem(settingList_two, itemRunningAutoLock);
			//钥匙解锁 缺少设置,仅使能出现
			//无钥匙解锁
			settingList_two=addToSettingItem(settingList_two, itemCarStabilityCtrl);
			settingList_two=addToSettingItem(settingList_two, itemEcoDriving);
			settingList_two=addToSettingItem(settingList_two, itemSpeedAssist);
			settingList_two=addToSettingItem(settingList_two, itemSpeedAssistMode);
			settingList_two=addToSettingItem(settingList_two, itemLaneDepartWarn);
			settingList_two=addToSettingItem(settingList_two, itemLaneDepartSense);
			settingList_two=addToSettingItem(settingList_two, itemWarningSound);
			settingList_two=addToSettingItem(settingList_two, itemFrontCrashSys);
			settingList_two=addToSettingItem(settingList_two, itemFrontCrashMode);
			settingList_two=addToSettingItem(settingList_two, itemFrontCrashSense);
			//车窗控制
			//雨刮控制
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20ZS
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_19ZS){
			settingList_two=addToSettingItem(settingList_two, itemGreetingLamp);
			settingList_two=addToSettingItem(settingList_two, itemGreetingTime);
			settingList_two=addToSettingItem(settingList_two, itemSeekCarIndicator);
			settingList_two=addToSettingItem(settingList_two, itemTurningFeel);
			settingList_two=addToSettingItem(settingList_two, itemRunningAutoLock);
			settingList_two=addToSettingItem(settingList_two, itemOffAutoUnlock);
			settingList_two=addToSettingItem(settingList_two, itemHomeReverseLight);
			settingList_two=addToSettingItem(settingList_two, itemHomeDippedLight);
			settingList_two=addToSettingItem(settingList_two, itemHomeFogLight);
			settingList_two=addToSettingItem(settingList_two, itemSeekCarReverseLight);
			settingList_two=addToSettingItem(settingList_two, itemSeekCarDippedLight);
			settingList_two=addToSettingItem(settingList_two, itemSeekCarFogLight);
			settingList_two=addToSettingItem(settingList_two, itemHomeLightTime);
			settingList_two=addToSettingItem(settingList_two, itemSeekCarTime);
			settingList_two=addToSettingItem(settingList_two, itemSpeedAssist);
			settingList_two=addToSettingItem(settingList_two, itemSpeedAssistMode);
			settingList_two=addToSettingItem(settingList_two, itemWarningSound);
			settingList_two=addToSettingItem(settingList_two, itemShakingWarn);
			settingList_two=addToSettingItem(settingList_two, itemWarningSound);
			settingList_two=addToSettingItem(settingList_two, itemLaneKeepSystem);
			settingList_two=addToSettingItem(settingList_two, itemLaneKeepMode);
			settingList_two=addToSettingItem(settingList_two, itemLaneWarnSense);
			settingList_two=addToSettingItem(settingList_two, itemTrafficJam);
			settingList_two=addToSettingItem(settingList_two, itemFrontCrashSys);
			settingList_two=addToSettingItem(settingList_two, itemFrontCrashMode);
			settingList_two=addToSettingItem(settingList_two, itemFrontCrashSense);
			settingList_two=addToSettingItem(settingList_two, itemBlindArea);
			settingList_two=addToSettingItem(settingList_two, itemChangeLane);
			settingList_two=addToSettingItem(settingList_two, itemRearDriving);
			settingList_two=addToSettingItem(settingList_two, itemRearTraffic);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20RX5
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20RX5_Manual){
			settingList_two=addToSettingItem(settingList_two, itemSeekCarIndicator);
			settingList_two=addToSettingItem(settingList_two, itemHomeLightTime);
			settingList_two=addToSettingItem(settingList_two, itemResetTpms);
			settingList_two=addToSettingItem(settingList_two, itemFactoryRestore);
			settingList_two=addToSettingItem(settingList_two, itemBatteryManagement);
			settingList_two=addToSettingItem(settingList_two, itemTrunkOpen);
			settingList_two=addToSettingItem(settingList_two, itemPedestrianAutoBrake);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20I6
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_Ei6
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20I6_Manual){
			settingList_two=addToSettingItem(settingList_two, itemSeekCarIndicator);
			settingList_two=addToSettingItem(settingList_two, itemHomeLightTime);
			settingList_two=addToSettingItem(settingList_two, itemResetTpms);
			settingList_two=addToSettingItem(settingList_two, itemEcoDriving);
			settingList_two=addToSettingItem(settingList_two, itemWarningPedestrian);
			//PM2.5
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20RX3){
			settingList_two=addToSettingItem(settingList_two, itemTurningFeel);
			settingList_two=addToSettingItem(settingList_two, itemHomeLightTime);
			settingList_two=addToSettingItem(settingList_two, itemResetTpms);
			settingList_two=addToSettingItem(settingList_two, itemFactoryRestore);
			//PM2.5
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20MG6){
			settingList_two=addToSettingItem(settingList_two, itemGreetingLamp);
			settingList_two=addToSettingItem(settingList_two, itemGreetingTime);
			settingList_two=addToSettingItem(settingList_two, itemSeekCarIndicator);
			settingList_two=addToSettingItem(settingList_two, itemRunningAutoLock);
			settingList_two=addToSettingItem(settingList_two, itemOffAutoUnlock);
			settingList_two=addToSettingItem(settingList_two, itemHomeLightTime);
			settingList_two=addToSettingItem(settingList_two, itemLimitSpeed);
			settingList_two=addToSettingItem(settingList_two, itemLimitSpeedValue);
			settingList_two=addToSettingItem(settingList_two, itemDrivingMode);
			settingList_two=addToSettingItem(settingList_two, itemPanelBrightness);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_20HS){
			settingList_two=addToSettingItem(settingList_two, itemRearMirrorFold);
			settingList_two=addToSettingItem(settingList_two, itemHomeLightTime);
			settingList_two=addToSettingItem(settingList_two, itemCarStabilityCtrl);
		}
		if( isReatem() ){
			settingList_two=addToSettingItem(settingList_two, itemSeekCarIndicator);
			settingList_two=addToSettingItem(settingList_two, itemRearMirrorFold);
			settingList_two=addToSettingItem(settingList_two, itemRunningAutoLock);
			settingList_two=addToSettingItem(settingList_two, itemOffAutoUnlock);
			settingList_two=addToSettingItem(settingList_two, itemRemoteUnlockMode);
			settingList_two=addToSettingItem(settingList_two, itemIntelligentNearCarUnlock);
			settingList_two=addToSettingItem(settingList_two, itemHomeReverseLight);
			settingList_two=addToSettingItem(settingList_two, itemHomeDippedLight);
			settingList_two=addToSettingItem(settingList_two, itemHomeFogLight);
			settingList_two=addToSettingItem(settingList_two, itemSeekCarReverseLight);
			settingList_two=addToSettingItem(settingList_two, itemSeekCarDippedLight);
			settingList_two=addToSettingItem(settingList_two, itemSeekCarFogLight);
			settingList_two=addToSettingItem(settingList_two, itemHomeLightTime);
			settingList_two=addToSettingItem(settingList_two, itemFactoryRestore);
		}
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_17ZS ){
			settingList_two=addToSettingItem(settingList_two, itemSeekCarIndicator);
			settingList_two=addToSettingItem(settingList_two, itemTurningFeel);
			settingList_two=addToSettingItem(settingList_two, itemRearMirrorFold);
			settingList_two=addToSettingItem(settingList_two, itemRunningAutoLock);
			settingList_two=addToSettingItem(settingList_two, itemOffAutoUnlock);
			settingList_two=addToSettingItem(settingList_two, itemHomeLightTime);
			settingList_two=addToSettingItem(settingList_two, itemFactoryRestore);
			settingList_two=addToSettingItem(settingList_two, itemRadarWarmSound);
		}
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_16RX5
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_16RX5_Manual){
			settingList_two=addToSettingItem(settingList_two, itemSeekCarIndicator);
			settingList_two=addToSettingItem(settingList_two, itemRearMirrorFold);
			settingList_two=addToSettingItem(settingList_two, itemRunningAutoLock);
			settingList_two=addToSettingItem(settingList_two, itemRemoteUnlockMode);
			settingList_two=addToSettingItem(settingList_two, itemIntelligentNearCarUnlock);
			settingList_two=addToSettingItem(settingList_two, itemResetTpms);
			settingList_two=addToSettingItem(settingList_two, itemFactoryRestore);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_22_MULAN){
			settingList_two = addToSettingItem(settingList_two, itemGreetingLamp);
			settingList_two = addToSettingItem(settingList_two, itemSeekCarIndicator);
			settingList_two = addToSettingItem(settingList_two, itemRearMirrorFold);
			settingList_two = addToSettingItem(settingList_two, itemRemoteUnlockMode);
			settingList_two = addToSettingItem(settingList_two, itemCarWindowCtrl);
			settingList_two = addToSettingItem(settingList_two, itemIntelligentNearCarUnlock);
			settingList_two = addToSettingItem(settingList_two, itemCarStabilityCtrl);
			settingList_two = addToSettingItem(settingList_two, itemLaneDepartWarn);
			settingList_two = addToSettingItem(settingList_two, itemDiringMode);
			settingList_two = addToSettingItem(settingList_two, itemFoglight);
			settingList_two = addToSettingItem(settingList_two, itemSavingMode);
			settingList_two = addToSettingItem(settingList_two, itemPowerCycle);
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_DATONG_19T60){
			settingList_two = addToSettingItem(settingList_two, itemSeekCarIndicator);
			settingList_two=addToSettingItem(settingList_two, itemRunningAutoLock);
			settingList_two=addToSettingItem(settingList_two, itemOffAutoUnlock);
			settingList_two = addToSettingItem(settingList_two, itemRemoteUnlockMode);
			settingList_two = addToSettingItem(settingList_two, itemCarWindowCtrl);
			settingList_two = addToSettingItem(settingList_two, itemIntelligentNearCarUnlock);
			settingList_two = addToSettingItem(settingList_two, itemCarStabilityCtrl);
			settingList_two = addToSettingItem(settingList_two, itemLaneDepartWarn);
			settingList_two = addToSettingItem(settingList_two, itemDiringMode);
			settingList_two = addToSettingItem(settingList_two, itemFoglight);
			settingList_two = addToSettingItem(settingList_two, itemSavingMode);
			settingList_two = addToSettingItem(settingList_two, itemPowerCycle);
			settingList_two = addToSettingItem(settingList_two, itemLimitSpeed);
			settingList_two = addToSettingItem(settingList_two, itemLimitSpeedValue);
			settingList_two = addToSettingItem(settingList_two, item_6F7C);
			settingList_two = addToSettingItem(settingList_two, item_6F7D);
			settingList_two = addToSettingItem(settingList_two, item_6F7E);
		}

	}


	//开始导航
	private static final int BEGIN_NAVIGATION = 8;
	private static final int END_NAVIGATION = 9;
	//开始模拟导航
	public static final int BEGIN_SIMULATE_NAVIGATION = 10;
	private static final int PAUSE_SIMULATE_NAVIGATION = 11;
	private static final int END_SIMULATE_NAVIGATION = 12;
	private boolean isNavi = false;

	@Override
	public void NaviInfoChange(Intent intent) {
		super.NaviInfoChange(intent);
		int type = intent.getIntExtra("KEY_TYPE", 0);
		if(type == 10019){
			int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
			if(state == BEGIN_NAVIGATION || state == BEGIN_SIMULATE_NAVIGATION){
				isNavi = true;
			}else if(state == END_NAVIGATION || state == PAUSE_SIMULATE_NAVIGATION || state == END_SIMULATE_NAVIGATION){
				isNavi = false;
			}
		}
		if(type != 10001){//引导信息
			return;
		}
		//当前导航路段剩余距离（到一个点的距离）
		int nextPotDistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS,0);
		//转向图标编号
		int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
		byte[] data = new byte[21];
		data[0] = 0x13;
		data[1] = (byte) 0xE4;
		if(isNavi){
			data[2] = (byte) 0x80;
		}else{
			data[2] = 0x00;
		}
		if(nextPotDistance <= 1000) {
			data[6] = (byte) ((nextPotDistance) >> 8);
			data[7] = (byte) (nextPotDistance);
			data[19] = 0x00;//精度1米
		}else{
			data[6] = (byte) ((nextPotDistance*10) >> 8);
			data[7] = (byte) (nextPotDistance*10);
			data[19] = 0x01;//精度0.1千米
		}
		data[18] = getIcon(naviIcon);
		sendCmdToCan(data, data.length);
	}

	private byte getIcon(int icon){
		byte rIcon = 0;
		if (icon == 9) {//直行图标
			rIcon = 1;
		}
		else if (icon == 5) {//右前方图标
			rIcon = 2;
		}
		else if (icon == 3) {//右转图标
			rIcon = 3;
		}
		else if (icon == 7) {//右后方图标
			rIcon = 4;
		}
		//后转？,找不到该图标
		else if (icon == 8) {//左转掉头图标
		}
		else if (icon == 6) {//左后方图标
			rIcon = 6;
		}
		else if (icon == 2) {//左转图标
			rIcon = 7;
		}
		else if (icon == 7) {//左前方图标
			rIcon = 8;
		}else if (icon == 11) {//进入环岛图标，右侧通行地区的逆时针环岛
		}
		else if (icon == 17) {//+进入环岛图标，左侧通行地区的顺时针环岛
		}
		else if (icon == 15) {//目的
			rIcon = 0x0E;
		}
		return rIcon;
	}

	//360相关
	private MyRadarOnClick mRadarOnClick = null;
	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;

	class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
		Button button;
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.crtl_360_front:
					sendStringCmd("02F21007");
					break;
				case R.id.crtl_360_rear:
					sendStringCmd("02F21008");
					break;
				case R.id.crtl_360_left:
					sendStringCmd("02F21006");
					break;
				case R.id.crtl_360_right:
					sendStringCmd("02F21005");
					break;
				case R.id.crtl_360_left_right://右前
					sendStringCmd("02F2100A");
					break;
				case R.id.crtl_360_vision_set://左后
					sendStringCmd("02F2100B");
					break;
				case R.id.ctrl_360_serven://左前
					sendStringCmd("02F2100C");
					break;
				case R.id.ctrl_360_eight://右后
					sendStringCmd("02F2100D");
					break;
				case R.id.camera_close://退出全景
					sendStringCmd("02F20F00");
					handle360Video(false);
					break;
				case R.id.camera_change:
					break;
				case R.id.quanjing_autoview://低速打转向灯
					 button=( Button)mRadarVedioView.getLayout().findViewById(R.id.quanjing_autoview);
					if(screen360TurnLight.getItemIndex()==0) {
						System.out.println(screen360TurnLight.getItemIndex()+"test");
						button.setText(R.string.open);
						sendStringCmd("02F20C01");
					}else if(screen360TurnLight.getItemIndex()==1){
						System.out.println(screen360TurnLight.getItemIndex()+"test");
						button.setText(R.string.close);
						sendStringCmd("02F20C00");
					}
					break;
				case R.id.quanjing_standard://车辅线
					 button=( Button)mRadarVedioView.getLayout().findViewById(R.id.quanjing_standard);
					if(screenAssistLine.getItemIndex()==0) {
						System.out.println(screenAssistLine.getItemIndex()+"test");
						button.setText(R.string.CheryStaticState);
						sendStringCmd("02F21201");
					}else if(screenAssistLine.getItemIndex()==1){
						System.out.println(screenAssistLine.getItemIndex()+"test");
						button.setText(R.string.dynamic);
						sendStringCmd("02F21202");
					}else if(screenAssistLine.getItemIndex()==2){
						System.out.println(screenAssistLine.getItemIndex()+"test");
						button.setText(R.string.CheryStaticDynamic);
						sendStringCmd("02F21203");
					}else {
						System.out.println(screenAssistLine.getItemIndex()+"test");
						button.setText(R.string.close);
						sendStringCmd("02F21200");
					}
					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				default:
					break;
			}
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private static final int DIALOG_SHOW = 1;
	private static final int DISMISS_ICON = 2;
	private static final int ALTER_360TURNLIGHT = 3;//i5360环视低速打向灯
	private static final int ALTER_360MODE = 4;//i5全景模式
	private static final int ALTER_ASSISTLINE = 5;//i5车辅线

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
				camera_close = null;
				break;
			case ALTER_ASSISTLINE:
//				Button button=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_assist_line);
//				if(screenAssistLine.getItemIndex()==0) {
//					button.setText(R.string.CheryStaticState);
//				}else if(screenAssistLine.getItemIndex()==1){
//					button.setText(R.string.dynamic);
//				}else if(screenAssistLine.getItemIndex()==2){
//					button.setText(R.string.CheryStaticDynamic);
//				}else {
//					button.setText(R.string.close);
//				}
//				break;
		}
	}

	/**
	 * 判断是否锐腾
	 * @return
	 */
	private boolean isReatem(){
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_15REATEN
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_17REATEN){
			return true;
		}
		return false;
	}

	private boolean hasLanguageSetting(){
		if ( isReatem()
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_15_360
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_16RX5
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_16RX5_Manual
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_MG_17ZS){
			return false;
		}
		return true;
	}

	@Override
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
	}
}
