package com.hcn.autocan.hiworld.Nissan;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import java.io.UnsupportedEncodingException;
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
import android.widget.ImageButton;
import java.util.Locale;

import com.hcn.common.*;
import com.hcn.util.VoiceCtrlContants;

import static android.carsource.McuConstant.*;
import java.math.BigDecimal;
import java.util.ArrayList;
/**
 * MODIFY:WWW
 * DATE:20220107
 * 协议版本:NSP001_日产全兼容_V2.17_2021.12.20.pdf
 * 实现/新增功能:
 * 0.新增车型:[NISSAN_W18]21款天籁/21款奇骏(两款车型功能一致)
 * 1.空调新增方向盘加热(代码已经加上,但是注释掉)
 * 2.
 * * ===============================================
 * 未实现功能:
 * 0.泊车辅助
 * 1.DVR
 * 2.空调新增方向盘加热:只有下发指令,没有对应的控制指令,因此没实现(代码已经加上,但是注释掉了)
 * */
public class Nissan_HW_XTrailDataDecorder extends CanDataBaseDecorder {
	private String TAG = "Nissan";
	private static final String AutoCan_BT_MSG_KEY_PAGE = "com.hcn.auto.BT_MSG_KEY_PAGE";
	private static final String AutoCan_BT_MSG_KEY_Mute = "com.hcn.auto.BT_MSG_KEY_Mute";
	private static final String AutoCan_BT_MSG_KEY_Switch = "com.hcn.auto.BT_MSG_KEY_Switch";

	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

	private int mFailTimes = 3;
	private int mCurMinute = -1;

	private boolean isHandleSwcPress = true;//true 为 swc press  false 为panel press
	private boolean isHaveDoor = false;
	private boolean isHaveAngle = false;

	private int lastKnobValue = 0x00;
	public static class SendType {
		public final static int Panorama_Indo = 0x82;
	}

	int[][] Nissan_P = {
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_setting, R.string.main_canset }
	};
	int[][] MenuAir = {
			{ R.drawable.can_air, R.string. main_carAir },
	};
	protected CanAirWindowDisp mAirViewPort = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private IAir air_obj;
	private IAir air_obj_rear;
	int[] AIR_INVISIBLE_ID_13XTL_18TD = {
			R.id.air_set_wind_up,
			R.id.air_set_rear,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_down,
			R.id.air_set_rear_lock,//后空调锁？
			R.id.air_set_wind_mode_right,
			R.id.air_set_ac_max,
			R.id.air_set_sync,
			R.id.air_manual,
			R.id.air_set_filter,
	};
	int[] AIR_VISIBLE_ID_13XTL_18TD = {
			R.id.air_set_air_off_on,
			R.id.air_set_ac,
			R.id.air_set_auto,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_cycle_btn,
			R.id.air_set_dual,
			R.id.air_set_wind_mode,
	};

	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_wind_up,
	};
	int[] VISIBLE_ID = {
//			R.id.air_clean,
			R.id.air_set_rear,
			R.id.air_set_air_off_on,
			R.id.air_set_ac,
			R.id.air_set_auto,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_cycle_btn,
//			R.id.air_set_steer,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_down,
			R.id.air_set_rear_lock,//后空调锁？
			R.id.air_set_wind_mode_right,
			R.id.air_set_dual,
			R.id.air_set_wind_mode,
			R.id.air_set_ac_max,
			R.id.air_set_sync,
			R.id.air_manual,
			R.id.air_set_filter,
	};
	int[] INVISIBLE_ID_REAR = {
//	        R.id.air_set_air_off_on_rear,
			R.id.air_set_dual_rear,
			R.id.air_set_auto_rear,
			R.id.air_set_ac_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_back_heat_rear,
	};

	Nissan_HW_CanData mCanbusData = null;
	private int mCurSource = CanDataBaseDecorder.POWER_OFF;

	public Nissan_HW_XTrailDataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mCanbusData = new Nissan_HW_CanData();
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		//
		if(AutoCanBusType.eCBT_HW_NISSAN_19QIJUN == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_HW_NISSAN_20NAWALA==CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_HW_NISSAN_21_TEANA_QIJUN==CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_HW_NISSAN_19TEANA == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_HW_NISSAN_21_QASHIQAI == CanApp.getCanBusType()){
			mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
			mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
				@Override
				public void OnTouch(View v, MotionEvent event) {
					switch(event.getAction())
					{
						case MotionEvent.ACTION_DOWN:
							imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
							imgv.setVisibility(View.VISIBLE);
							myHandler.removeMessages(DISMISS_ICON);
							myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
							sendCoordinate(event);
							break;
						case MotionEvent.ACTION_MOVE:

							break;
						case MotionEvent.ACTION_UP:
							sendCoordinate(event);
							break;
					}

				}
			});
		}
		//
		air_obj = new AIR();
		air_obj_rear = new AIR();
		if(Util.isPort() ||  CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_20NAWALA
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_21_TEANA_QIJUN
				|| AutoCanBusType.eCBT_HW_NISSAN_21_QASHIQAI==CanApp.getCanBusType()) {
			if(AutoCanBusType.eCBT_HW_NISSAN_1==CanApp.getCanBusType()
					|| AutoCanBusType.eCBT_HW_NISSAN_20NAWALA==CanApp.getCanBusType()
					|| AutoCanBusType.eCBT_HW_NISSAN_21_TEANA_QIJUN==CanApp.getCanBusType()
					|| AutoCanBusType.eCBT_HW_NISSAN_TUDA==CanApp.getCanBusType()
					|| AutoCanBusType.eCBT_HW_NISSAN_21_QASHIQAI == CanApp.getCanBusType()) {
				air_obj.setVisibleID(AIR_VISIBLE_ID_13XTL_18TD);
				air_obj.setInvisibleID(AIR_INVISIBLE_ID_13XTL_18TD);
			}else {
				air_obj.setVisibleID(VISIBLE_ID);
				air_obj.setInvisibleID(AIR_INVISIBLE_ID);
				air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
			}
		}
		mAirViewPort = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
		initSetting() ;
	}

	private void sendCoordinate(MotionEvent event){
		int mX = (int) (event.getX() / Util.getResolutionX() * 1024);
		int mY = (int) (event.getY() / Util.getResolutionY() * 1000);
		byte[] data = new byte[8];
		data[0] = (byte) 0x06;
		data[1] = 0x2C;
		if(event.getAction() == MotionEvent.ACTION_DOWN) {
			data[2] = 0x01;
		}else {
			data[2] = 0x00;
		}
		data[3] = (byte) (mX / 256);
		data[4] = (byte) (mX % 256);
		data[5] = (byte) (mY / 256);
		data[6] = (byte) (mY % 256);
		data[7] = 0x00;
		sendCmdToCan(data, data.length);
	}

	@Override
	public int[][] getMainMenuItemData() {
		if(Util.isPort()
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_20NAWALA) {
			return Nissan_P;
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_21XUANYI){
			return MenuAir;
		}
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_21_QASHIQAI){
			return Nissan_P;
		}
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_23_QASHIQAI){
			return Nissan_P;
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_5){
			int[][] NissanMenuItemData = {{ R.drawable.can_eq, R.string.main_careq }
					,{ R.drawable.can_setting, R.string.main_canset }};
			return NissanMenuItemData;
		}else {

			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_05_08MRANO|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_SAMSUNG_SM7) {
				return null;
			}else {
				int[][] NissanMenuItemData = {
						{ R.drawable.can_setting, R.string.main_canset }};
				return NissanMenuItemData;
			}
		}
	}

	private byte[] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch (pData[1]) {
			case 0x72:
				if((pData[4] & 0xFF) != 0){
					handleSWCPress(pData[4] & 0xFF);
				}else{
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				isHaveAngle = true;
				ReadAngleInfo(pData, size);
				break;
			case (byte) 0xA6:
				EqSettings(pData, size);
				break;
			case 0x41:
				ReadRadarInfo(pData, size);
				break;
			case 0x74:
				if((pData[2] & 0xff) != 0){
					handlePanelKey(pData[2] & 0xff);
				}else{
					handlePanelRelease(mCurrentSWCKeyCode);
				}
				handleKnobKey(pData[3] & 0xff);
				break;
			case (byte) 0x9A:
				ReadLanguageInfo(pData, size);
				break;
			case (byte) 0xE0:
				if(AutoCanBusType.eCBT_HW_NISSAN_20NAWALA == CanApp.getCanBusType()) {
					return  false;
				}
				if(Util.isPort()) {
					switchSource(pData[2] & 0xff);
					NotifyUI(mCanbusData, 0);
					return false;
				}
				if(CanApp.getCanBusType() != AutoCanBusType.eCBT_HW_NISSAN_19QIJUN) {
					switchSource(pData[2] & 0xff);
					NotifyUI(mCanbusData, 0);
					return false;
				}
				break;
			case (byte) 0xF0:
				updateVersionInfo(mCanbusData,pData, size);
				break;
			case (byte) 0xF2:
				readCameraStatus(pData[2] & 0xff);
				break;
			case 0x12:
				isHaveDoor = true;
				readCarDetailInfo(pData, size);
				break;
			case 0x31:
				if(AutoCanBusType.eCBT_HW_NISSAN_19TEANA == CanApp.getCanBusType()
						|| AutoCanBusType.eCBT_HW_NISSAN_20XUANYI == CanApp.getCanBusType()){
					//不带空调
					return false;
				}
//			ReadAirInfo(pData, size);
				if (!Util.checkDiff(pData, airArr, pData[0], 2)) {
					return false;
				}
				ReadAirInfoPort(pData, size);
				airArr = pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				break;
			case (byte)0x1A:
				read360Info(pData, size);
				break;
			default:
				break;
		}
		NotifyUI(mCanbusData, 0);
		return false;
	}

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

	int old_front_data = 0;
	int old_rear_data = 0;
	int old_rear_data2 = 0;
	//	int old_outdoor_data = 0;
	float old_outdoor_data = 0;
	float step = 0.5f;
	private void ReadAirInfoPort(byte[] pData, int size) {//手动？自动除雾？
		Log.d("LWL", "ReadAirInfoPort!!");
		air_obj.airPower(Util.getData(pData[2],6,6));
		if(Util.getData(pData[2],5,5)==1) {
			air_obj.ACMax(2);
		}else {
			air_obj.ACMax(0);
		}
//		air_obj.ACMax(Util.getData(pData[2],5,5));
		air_obj.rear(Util.getData(pData[2],4,4));
		air_obj_rear.airPower(Util.getData(pData[2],4,4));//后左空调开关？
		air_obj.autoMode(Util.getData(pData[2],3,3));
		air_obj.Sync(Util.getData(pData[2],2,2));
		air_obj.LockRear(Util.getData(pData[3],7,7));
		air_obj.setRearLock(Util.getData(pData[3],7,7));
		air_obj.AC(Util.getData(pData[3],6,6));
		air_obj.setAirQuality(Util.getData(pData[3],5,5));//空气质量？？？
		if (Util.getData(pData[3],4,4) == 0) {
			air_obj.cycleMode(2);
		} else if (Util.getData(pData[3],4,4) == 1) {
			air_obj.cycleMode(1);
		}
		if(Util.getData(pData[3],3,3) == 1) {
			air_obj.cycleMode(3);
		}
		air_obj.dual(Util.getData(pData[3],2,2));
		////////////手动////////////////
		air_obj.setManual(Util.getData(pData[3],1,1));
		air_obj.setFilter(Util.getData(pData[3],0,0));//空气净化！！！！！
		//air_obj.steerChairHeat(Util.getData(pData[4],1));//方向盘加热
		air_obj.autoDisFog(Util.getData(pData[4],6,6));//自动除雾？？？？？叫UI设计

		air_obj.rearDisFog(Util.getData(pData[4],5,5));
		air_obj.frontDisFog(Util.getData(pData[4],4,4));//前窗除雾==前除霜
		air_obj.rightChairHeat(Util.getData(pData[4],2,3));
		air_obj.leftChairHeat(Util.getData(pData[4],0,1));
		air_obj.rightChairWind(Util.getData(pData[5],6,7));
		air_obj.leftChairWind(Util.getData(pData[5],4,5));
		air_obj.windMode(dealWindMode(Util.getData(pData[6],0,3)));	//时好时坏？？？
		air_obj.setWindModeRight(dealWindMode(Util.getData(pData[6],4,7)));//未调
		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[7]);
		if ((pData[8]&0xFF) == 0xFE) {	//温度不行
			air_obj.setLeftTemp("LOW");
		} else if((pData[8]&0xFF) == 0xFF) {
			air_obj.setLeftTemp("HI");
		} else {
			air_obj.setLeftTemp(pData[8]*0.5f+"℃");
		}
		if ((pData[9]&0xFF) == 0xFE) {
			air_obj.setRightTemp("LOW");
		} else if ((pData[9]&0xFF) == 0xFF) {
			air_obj.setRightTemp("HI");
		} else {
			air_obj.setRightTemp(pData[9]*0.5f+"℃");
		}

		air_obj_rear.windMode(dealWindModeRear(pData[10]));
		air_obj_rear.windLevelMax(8);
		air_obj_rear.windLevel(pData[11]);
		if ((pData[12]&0xFF) == 0xFE) {
			air_obj_rear.setLeftTemp("LOW");
		} else if ((pData[12]&0xFF) == 0xFF) {
			air_obj_rear.setLeftTemp("HI");
		} else {
			air_obj_rear.setLeftTemp(pData[12]*0.5f+"℃");
		}
		air_obj_rear.setRightTemp("REAR");
		int rearAirData = Util.get3byteToInt(pData[10],pData[11], pData[12]);
		if(Util.isPort() && Util.getAirNavigationbarData() == 1){
			if((rearAirData!=old_rear_data2) &&
					(air_obj_rear.getPowerFlag()==1||air_obj_rear.getWind_level()>0)){
				old_rear_data2 = rearAirData;
				Util.sendAirInfo(air_obj_rear.getFollower(),air_obj_rear.getRest(),air_obj_rear.getManual(), air_obj_rear.getAutoDisFog(),
						air_obj_rear.getBigAutoFlag(), air_obj_rear.getSmallAutoFlag(), air_obj_rear.getWind_level()
						,air_obj_rear.getWindLevMax(),air_obj_rear.getWindMode(),air_obj_rear.getWindModeRight(),air_obj_rear.getLeftTempNum(),
						air_obj_rear.getRightTempNum(),air_obj_rear.getCycleMode(),air_obj_rear.getFrontDisFog(),air_obj_rear.getRearDisFog()
						,air_obj_rear.getLeftChairHeat(),air_obj_rear.getRightChairHeat(),air_obj_rear.getSteerChairHeat(),air_obj_rear.getLeftChairWind()
						,air_obj_rear.getRightChairWind(),air_obj_rear.getLeftWaist(),air_obj_rear.getRightWaist(),air_obj_rear.getLeftMassage(),air_obj_rear.getRightMassage()
						,air_obj_rear.getDual(),air_obj.getFlow(),air_obj_rear.getIon(),air_obj_rear.getZone(),air_obj_rear.getHeatSteer(),air_obj_rear.getSyncFlag(),air_obj_rear.getSoft(),air_obj_rear.getNomal()
						,air_obj_rear.getFast(),air_obj_rear.getTemp(),air_obj_rear.getACMax(),air_obj_rear.getACFlag(),air_obj_rear.getAutoMode(),air_obj_rear.getEcon()
						,air_obj_rear.getLOWFlag(),air_obj_rear.getHIFlag(),air_obj_rear.getGlassFrontFlag(),air_obj_rear.getMirrorBackFlag(),air_obj_rear.getAirQuality()
						,air_obj_rear.getRear(),air_obj_rear.getMaxFront(),air_obj_rear.getAutoLevel(),air_obj_rear.getWindIntensity(),air_obj_rear.getLockRear(),air_obj_rear.getNanoe()
						,air_obj_rear.getAutoSwing(),air_obj_rear.getFilter(),air_obj_rear.getPTC(),air_obj_rear.getHeat(),air_obj.getManualStatus(),air_obj.getRightAuto(),air_obj.getMono(),air_obj.getGCleanStatus()
						,air_obj.getDualZoneWindFlag(),air_obj.getRightWindSpeed(), air_obj.getForest(), air_obj.getAutoPostDefrost(),air_obj.getFreshAir()
						,air_obj.getWarmHands(), air_obj.getCoolFeet(), air_obj.getWarmFeet(), air_obj.getDefogWindow(), air_obj.getRapidCooling(),air_obj.getWarmMode(),air_obj.getCoolMode(),air_obj.getSmokeMode(),air_obj.getRainMode(),air_obj.getFrontSeatBlower());
			}else{
				Util.sendAirInfo(air_obj.getFollower(),air_obj.getRest(),air_obj.getManual(), air_obj.getAutoDisFog(),
						air_obj.getBigAutoFlag(), air_obj.getSmallAutoFlag(), air_obj.getWind_level()
						,air_obj.getWindLevMax(),air_obj.getWindMode(),air_obj.getWindModeRight(),air_obj.getLeftTempNum(),
						air_obj.getRightTempNum(),air_obj.getCycleMode(),air_obj.getFrontDisFog(),air_obj.getRearDisFog()
						,air_obj.getLeftChairHeat(),air_obj.getRightChairHeat(),air_obj.getSteerChairHeat(),air_obj.getLeftChairWind()
						,air_obj.getRightChairWind(),air_obj.getLeftWaist(),air_obj.getRightWaist(),air_obj.getLeftMassage(),air_obj.getRightMassage()
						,air_obj.getDual(),air_obj.getFlow(),air_obj.getIon(),air_obj.getZone(),air_obj.getHeatSteer(),air_obj.getSyncFlag(),air_obj.getSoft(),air_obj.getNomal()
						,air_obj.getFast(),air_obj.getTemp(),air_obj.getACMax(),air_obj.getACFlag(),air_obj.getAutoMode(),air_obj.getEcon()
						,air_obj_rear.getLOWFlag(),air_obj_rear.getHIFlag(),air_obj_rear.getGlassFrontFlag(),air_obj_rear.getMirrorBackFlag(),air_obj.getAirQuality()
						,air_obj.getRear(),air_obj.getMaxFront(),air_obj.getAutoLevel(),air_obj.getWindIntensity(),air_obj.getLockRear(),air_obj.getNanoe()
						,air_obj.getAutoSwing(),air_obj.getFilter(),air_obj.getPTC(),air_obj.getHeat(),air_obj.getManualStatus(),air_obj.getRightAuto(),air_obj.getMono(),air_obj.getGCleanStatus()
						,air_obj.getDualZoneWindFlag(),air_obj.getRightWindSpeed(), air_obj.getForest(), air_obj.getAutoPostDefrost(),air_obj.getFreshAir()
						,air_obj.getWarmHands(), air_obj.getCoolFeet(), air_obj.getWarmFeet(), air_obj.getDefogWindow(), air_obj.getRapidCooling(),air_obj.getWarmMode(),air_obj.getCoolMode(),air_obj.getSmokeMode(),air_obj.getRainMode(),air_obj.getFrontSeatBlower());
			}
		}

		float outdoorData = Util.get1byteToShort(pData[13]) * step - 40;
		if (outdoorData != old_outdoor_data) {
			mCanbusData.outdoortemp = getOutsideTemp(pData[13]);
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[0]);
			old_outdoor_data = outdoorData;
			return;
		}

		if(Util.getData(pData[2], 7, 7) == 0 && Util.isPort()) {	//空调菜单隐藏----------->均不显示
			//横屏pData[2]第7位无用
			mAirViewPort.HideMsg();
			mAirView_rear.HideMsg();
		}else {
			if(CanApp.air_show && (rearAirData!=old_rear_data) &&
					(air_obj_rear.getPowerFlag()==1||air_obj_rear.getWind_level()>0)) {
				//后空调数据有变化&后空调打开---->显示后空调
				if (mAirViewPort.getShow()) {
					mAirViewPort.HideMsg();
				}
				mAirView_rear.mIsRearUpdate = true;
				mAirView_rear.Refresh();
				old_rear_data = rearAirData;
			}else if(CanApp.air_show && (air_obj.getPowerFlag()==1||air_obj.getWind_level()>0)){
				//前空调打开---->显示前空调,air_show控制显示时机
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
				mAirViewPort.mIsRearUpdate = false;
				mAirViewPort.Refresh();
			}else {
				mAirViewPort.HideMsg();
				mAirView_rear.HideMsg();
			}
		}
	}



	private void readCarDetailInfo(byte[] pData, int size){

		mDoorView.mRear = Util.getData(pData[4], 3, 3);
		mDoorView.mFrontLeft = Util.getData(pData[4], 7, 7);
		mDoorView.mFrontRight = Util.getData(pData[4], 6, 6);
		mDoorView.mRearLeft = Util.getData(pData[4], 5, 5);
		mDoorView.mRearRight = Util.getData(pData[4], 4, 4);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			mDoorView.RefreshWithoutTimeout();
		}

	}

	private void readCameraStatus(int status){
		if(status == 0x01){
			mCanbusData.itemData[mCanbusData.Camera][6] = 2;
		}else{
			mCanbusData.itemData[mCanbusData.Camera][6] = 0;
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
	}

	private void switchSource(int source){
		Intent it = null;
		ComponentName cn = null;
		switch (source) {
			case 0x20:
			case 0x21:
			case 0x22:
				if (mCurSource != AppMode.TUNER) {
					PerformSWCKey(K_BAND);
				}
				break;
			case 0x24:
			case 0x27:
				if (mCurSource != AppMode.MUSIC && mCurSource != AppMode.VIDEO) {
					PerformSWCKey(K_MUSIC);
				}
				break;
			case 0x25:
				if (mCurSource != AppMode.BTA2DP) {
					Util.startA2Dp(mServiceContext);
				}
				break;
			case 0x26:
				if (mCurSource != AppMode.AUX) {
					PerformSWCKey(K_AUX_IN);
				}
				break;
			default:
				break;
		}
	}

	private void ReadLanguageInfo(byte[] pData, int size) {
		if (pData[2] >= 0x02) {
			mCanbusData.itemData[mCanbusData.Language][6] = (pData[2] & 0xFF) - 2;
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[0]);
		}
	}

	private void handleKnobKey(int key){
		if(key == lastKnobValue) {
			return;
		}
		if(key > lastKnobValue){
			for(int i=0; i<key-lastKnobValue; i++){
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CCW);
			}
		}else if(key < lastKnobValue){
			for(int i=0; i<lastKnobValue-key; i++){
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CW);
			}
		}
		lastKnobValue = key;
	}

	private void handlePanelKey(int key){

		if(mCurrentSWCKeyCode != 0){
			return;
		}

		isHandleSwcPress = false;
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();

		switch (key) {
			case 0x01:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_UP;
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_DOWN;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
				break;
			case 0x0B:
//			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x0c:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;

			default:
				break;
		}
	}

	private void EqSettings(byte[] pData, int size){
		int vol = Util.byteToIntR(pData[2]);
		int balace = Util.byteToIntR(pData[3]);
		int fade = Util.byteToIntR(pData[4]);
		int bass = Util.byteToIntR(pData[5]);
		int mid = Util.byteToIntR(pData[6]);
		int treb = Util.byteToIntR(pData[7]);
		int surround = Util.byteToIntR(pData[9]);

		int carSpeedVol = Util.getData(pData[8], 0, 2);
		int boseCenterPoint = Util.getData(pData[8], 3, 3);
		int driverSound = Util.getData(pData[8], 4, 4);

		if (mCanbusData.m_bDriverSound != driverSound){
			mCanbusData.m_bDriverSound = (byte) driverSound;
		}

		if(mCanbusData.m_bBoseCenterPoint != boseCenterPoint){
			mCanbusData.m_bBoseCenterPoint = (byte) boseCenterPoint;
		}

		if(mCanbusData.m_bCarSpeedVol != carSpeedVol){
			mCanbusData.m_bCarSpeedVol = (byte) carSpeedVol;
		}

		if (mCanbusData.m_bFad != fade+5) {
			mCanbusData.m_bFad = (byte) (fade+5);
		}

		if (mCanbusData.m_bBal != balace+5) {
			mCanbusData.m_bBal = (byte) (balace+5);
		}

		if (mCanbusData.m_bBass != bass + 5) {
			mCanbusData.m_bBass = (byte) (bass + 5);
		}

		if (mCanbusData.m_bTre != treb + 5) {
			mCanbusData.m_bTre = (byte) (treb + 5);
		}

		if (mCanbusData.m_bMid != mid + 5) {
			mCanbusData.m_bMid = (byte) (mid + 5);
		}

		if(mCanbusData.m_bSurround != surround+5){
			mCanbusData.m_bSurround = (byte) (surround + 5);
		}

		if(mCanbusData.m_bCurrVol != vol){
			mCanbusData.m_bCurrVol = (byte) vol;
		}

		/*if (mCanbusData.m_bAsl != (byte) Util.getData(pData[4], 0, 3)) {
			mCanbusData.m_bAsl = (byte) Util.getData(pData[4], 0, 3);
		}

		if (mCanbusData.m_bCurrVol != pData[5]) {
			mCanbusData.m_bCurrVol = pData[5];
		}

		if (mCanbusData.m_bSoundSwitch != (byte) Util.getData(pData[6], 0,
				0)) {
			mCanbusData.m_bSoundSwitch = (byte) Util
					.getData(pData[6], 0, 0);
		}*/

		mCanbusData.setRefreshType(CanBaseData.CanEQType);


	}

	private void ReadRadarInfo(byte[] pData, int size) {
		// // mRadarView.mRearLeft = GetRadarLevel(pData[2]);
		// // mRadarView.mRearMidLeft = GetRadarLevel(pData[3]);
		// // mRadarView.mRearMidRight = GetRadarLevel(pData[4]);
		// // mRadarView.mRearRight = GetRadarLevel(pData[5]);
		/*if (size < 8) {
			return;
		}*/

		if((pData[2] & 0xFF) == 0xff){
			mRadarVedioView.mRearLeft = 8;
			mRadarView.mRearLeft = 8;
		}else{
			mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 3);
			mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 3);
		}

		if((pData[3] & 0xFF) == 0xff){
			mRadarVedioView.mRearMidLeft = 8;
			mRadarView.mRearMidLeft = 8;
		}else{
			mRadarVedioView.mRearMidLeft = GetRadarLevel(Util
					.byteToInt(pData[3]), 4);
			mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
		}

		if((pData[4] & 0xFF) == 0xff){
			mRadarVedioView.mRearMidRight = 8;
			mRadarView.mRearMidRight = 8;
		}else{
			mRadarVedioView.mRearMidRight = GetRadarLevel(Util
					.byteToInt(pData[4]) ,4);
			mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
		}

		if((pData[5] & 0xFF) == 0xff){
			mRadarVedioView.mRearRight = 8;
			mRadarView.mRearRight = 8;
		}else{
			mRadarVedioView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 3);
			mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 3);
		}

		if((pData[6] & 0xFF) == 0xff){
			mRadarVedioView.mFrontLeft = 8;
			mRadarView.mFrontLeft = 8;
		}else{
			mRadarVedioView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[6]), 3);
			mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[6]), 3);
		}

		if((pData[7] & 0xFF) == 0xff){
			mRadarVedioView.mFrontMidLeft = 8;
			mRadarView.mFrontMidLeft = 8;
		}else{
			mRadarVedioView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[7]), 4);
			mRadarView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[7]),4);
		}

		if((pData[8] & 0xFF) == 0xff){
			mRadarVedioView.mFrontMidRight = 8;
			mRadarView.mFrontMidRight = 8;
		}else{
			mRadarVedioView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[8]), 4);
			mRadarView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[8]), 4);
		}

		if((pData[9] & 0xFF) == 0xff){
			mRadarVedioView.mFrontRight = 8;
			mRadarView.mFrontRight = 8;
		}else{
			mRadarVedioView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[9]), 3);
			mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[9]), 3);
		}


		if (mbackCarStatus == START) {

			mRadarVedioView.RefreshUpdata();
		} else {
			// mRadarView.Refresh();
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
		// // else {
		// // mRadarView.Refresh();
		// // }

		// //mRadarVedioView.RefreshWithoutTimeout();
		// //mRadarVedioView.Refresh();
	}

	private int GetRadarLevel(int data, int max) {

		int level = 8;

		if(max == 3){
			if(data == 1){
				level = 1;
			}else if(data == 2){
				level = 4;
			}else if(data == 3){
				level = 7;
			}
		}else if(max == 4){
			if(data == 1){
				level = 1;
			}else if(data == 2){
				level = 3;
			}else if(data == 3){
				level = 5;
			}else if(data == 4){
				level = 7;
			}
		}

		/*int temp = 0x08 - level;
		if (temp < 0) {
			return 0;
		}*/
		return level;
	}

	@Override
	public void handleSWCLongPress() {
		mSWCKeyIntervalTime = System.currentTimeMillis();
		super.handleSWCLongPress();

		if(Util.isPort()) {
			switch (mCurrentSWCKeyCode) {
				case OpandoraKeyIndex.KEY_MODE://
					PerformSWCKey(OpandoraKeyIndex.KEY_MENU,
							CallbackConstant.KeyStatus.KeyLongPress);
					break;
			}
		}
		if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE){
			Log.e(TAG, "swcenter");
			//摄像头开关命令
			byte[] data=new byte[4];
			data[0]=(byte) 0x02;
			data[1]=(byte) 0xFD;
			data[2]=0x01;
			data[3]=0x00;
			sendCmdToCan(data, data.length);
		}else if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_MODE){
			Log.e(TAG, "CallOffEnter");
			//摄像头开关命令
			byte[] data=new byte[4];
			data[0]=(byte) 0x02;
			data[1]=(byte) 0xFD;
			data[2]=0x01;
			data[3]=0x00;
			sendCmdToCan(data, data.length);
		}else if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_CALL_OFF){
			Log.e(TAG, "CallOffEnter");
			//摄像头开关命令
			byte[] data=new byte[4];
			data[0]=(byte) 0x02;
			data[1]=(byte) 0xFD;
			data[2]=0x01;
			data[3]=0x00;
			sendCmdToCan(data, data.length);
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0){
			return;
		}
		isHandleSwcPress = true;
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();

		switch (keycode) {
			case 0x01:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x05://wc接电话	//竖屏：接电话
				if(Util.isPort()) {
					if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
							BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					}else  {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}
					return;
				}
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_6
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_7
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_21_TEANA_QIJUN
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_19QIJUN ) {
					//接听，挂断，语音复用
					if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
							|| BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					} else {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
					}
				}
				else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_19TEANA
						|| AutoCanBusType.eCBT_HW_NISSAN_20NAWALA == CanApp.getCanBusType()
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_20XUANYI){
					//仅语音
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}
				else {
					//接听和挂断
					if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
							|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					} else {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}
				}
				break;
			case 0x06://wc		//竖屏：挂电话
				if(Util.isPort()) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					return;
				}
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_19TEANA
						|| AutoCanBusType.eCBT_HW_NISSAN_20NAWALA == CanApp.getCanBusType()
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_20XUANYI
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_05_08MRANO
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_SAMSUNG_SM7){
					if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
							|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					} else {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}
				}else {

					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);

//		        if(BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING ||
//	                    BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL||
//	                    BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
//	                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
//
//	            }else{
//	                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
//	            }
				}
				break;
			case 0x0A:	//竖屏：Menu/Source
				if(Util.isPort()) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
					return;
				}
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_6 || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_7
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_19TEANA){
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x0D:	//竖屏：UP
				if(Util.isPort()) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
					return;
				}
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_6 || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_7
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_19TEANA
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_19QIJUN
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_21_TEANA_QIJUN
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_20XUANYI){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x0E:	//竖屏：DOWN
				if(Util.isPort()) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
					return;
				}
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_6 || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_7
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_19TEANA
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_19QIJUN
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_21_TEANA_QIJUN
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_20XUANYI
				){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x0F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x10:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				break;
		}

	}

	public void handlePanelRelease(int keycode) {

		if(mCurrentSWCKeyCode == 0){
			return;
		}

		if(isHandleSwcPress){
			return;
		}

		if(!mbSWCLongPress){
			PerformSWCKey(mCurrentSWCKeyCode);
		}
		mbSWCLongPress = false;
		mHandler.removeMessages(SWC_LONG_PRESS);

		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;

	}

	@Override
	public void handleSWCRelease(int keycode) {

		if(mCurrentSWCKeyCode == 0){
			return;
		}

		if(!isHandleSwcPress){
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

	@Override
	public void ModeChangCallBack(int arg0, String arg1) {
		byte[] pData = new byte[15];
		mCurSource = arg0;
		switch (arg0) {
			case AppMode.TUNER:
				RadioInfo();
				return;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				pData[2] = 0x0d;
				break;
			case AppMode.DVD:
				pData[2] = 0x07;
				break;
			case AppMode.TV:
				pData[2] = 0x08;
				break;
			case AppMode.NAVI:
				pData[2] = 0x09;
				break;
			case AppMode.IPOD:
				pData[2] = 0x0b;
				break;
			case AppMode.AUX:
				pData[2] = 0x0c;
				break;
			case AppMode.FRONT_AUX:

				break;

			case AppMode.BTA2DP:

				break;
			case AppMode.BTHFP:

				break;
			case CanDataBaseDecorder.POWER_OFF:
				break;
			default:
				break;
		}

		pData[0] = 0x0d;

		pData[1] = (byte) 0xd2;
		for(int i=3; i<15; i++){
			pData[i] = 0;
		}

		sendCmdToCan(pData, pData.length);
	}

	@Override
	public boolean RadioInfo() {
		// // TODO Auto-generated method stub
		byte[] pData = new byte[15];
		String sendData = null;
		if(RadioInfoData.RadioInfo_band == 0){
			pData[2] = 0x01;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 1){
			pData[2] = 0x02;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 2){
			pData[2] = 0x03;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 3){
			pData[2] = 0x04;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
		}else if(RadioInfoData.RadioInfo_band == 4){
			pData[2] = 0x05;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
		}



		pData[0] = 0x0d;
		pData[1] = (byte) 0xD2;

		for(int i=0; i<sendData.length(); i++){
			pData[i+3] = (byte) sendData.charAt(i);
		}

		if (mCurSource == AppMode.TUNER) {
			sendCmdToCan(pData, pData.length);
		}

		return false;
	}

	private void ReadAngleInfo(byte[] pData, int size) {

		mCanbusData.m_bPanoramaInfo = (byte) Util.getData(pData[2], 7, 7);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);

		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((pData[6] & 0xFF)<<8) + (pData[7] & 0xFF));
//		short tmpdata = 100;
		Log.e(TAG, "tmpdata:"+tmpdata);
		if (tmpdata > 0) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 0x01f4);
		} else {
			direction = 1;
			eps = (int) ((-tmpdata * 54.0) / 0x01f4);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new Nissan_HW_CanData();
		}
		return mCanbusData;
	}

	/**
	 * @author yinzhi
	 * for just send mediaTitle
	 */
	private void sendMediaInfo() {

		byte[] sendData = new byte[15];

		sendData[0] = 0x0d;
		sendData[1] = (byte) 0xD2;
		sendData[2] = 0x0d;

		if (MediaInfo.mCurrentIndex>999){
			MediaInfo.mCurrentIndex=999;
		}

		String sendStr = String.format(Locale.ENGLISH,"%03d %02d%02d", MediaInfo.mCurrentIndex,MediaInfo.mMinute,MediaInfo.mSecond);

		for (int k = 0; k < sendStr.length(); k++) {
			sendData[k + 3] = (byte) sendStr.charAt(k);
		}

		if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
			sendCmdToCan(sendData, sendData.length);
		}

		byte[] TitleData = new byte[18];
		byte[] TitleData1 = new byte[34];
		byte[] temArray = null;

		try {
			temArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-16BE");
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			temArray=new byte[1];
		}

		int len=temArray.length>0x10 ? 0x10:temArray.length;
		TitleData[0]=0x10;
		TitleData[1]=(byte) 0xD3;
		System.arraycopy(temArray,0,TitleData,2,len);

		len=temArray.length>0x20 ? 0x20:temArray.length;
		TitleData1[0]=0x20;
		TitleData1[1]=(byte) 0xD4;
		System.arraycopy(temArray,0,TitleData1,2,len);

		if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
			sendCmdToCan(TitleData, TitleData.length);
			sendCmdToCan(TitleData1, TitleData1.length);
		}
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
	                         int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
	                         String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
		if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
			sendMediaInfo();
		}
	}

	@Override
	public void TimeChangCallBack() {
		Time t = new Time();
		t.setToNow();
		if (mCurMinute != t.minute) {
			mCurMinute = t.minute;
			byte[] pData=new byte[12];
			pData[0] = 0x0A;
			pData[1] = (byte) 0xCB;

			pData[2] = (byte) t.year;
			pData[3] = (byte) t.month;
			pData[4] = (byte) t.monthDay;
			pData[5] = (byte) t.hour; // 0-23
			pData[6] = (byte) t.minute;
			ContentResolver cv = mServiceContext.getContentResolver();
			String strTimeFormat = android.provider.Settings.System.getString(
					cv, android.provider.Settings.System.TIME_12_24);

			if (strTimeFormat != null && strTimeFormat.equals("24")) {
				pData[7] = 0x01;
			}else{
				if (t.hour==0x00) {
					pData[5] = 12;
				}
			}
			if (t.hour > 11) {
				pData[8] = 0x01;
			} else {
				pData[8] = 0x00;
			}
			sendCmdToCan(pData,pData.length);
		}
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		byte[] pData = new byte[3];
		if (CanApp.GetInstance().getCarCompany() == AutoCanBusType.XP) {
			pData[0] = (byte) 0xc4;
		} else {
			pData[0] = (byte) 0x85;
		}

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
		byte[] request = new byte[4];
		request[0] = 0x02;
		request[1] = 0x24;
		request[3] = 0x04;

		switch (CanApp.getCanBusType()) {
			case AutoCanBusType.eCBT_HW_NISSAN_1:
				request[2] = 0x01;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_2:
				request[2] = (byte) 0xA1;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_3:
				request[2] = (byte) 0xA2;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_4:
				request[2] = 0x05;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_5:
				request[2] = 0x0B;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_6:
				request[2] = (byte) 0xA3;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_TUDA:
				request[2] = (byte) 0xA5;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_7:
				request[2] = (byte) 0xA4;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_19TEANA:
				request[2] = (byte) 0x12;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_20XUANYI:
				request[2] = (byte) 0x13;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_21_TEANA_QIJUN:
				request[2] = (byte) 0x14;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_NODATA:
				request[2] = (byte) 0x00;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_19QIJUN:
				request[2] = (byte) 0xA6;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_20NAWALA:
				request[2] = (byte) 0xA7;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_21_QASHIQAI:
				request[2] = (byte) 0x15;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_05_08MRANO:
				request[2] = (byte) 0x16;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_23_QASHIQAI:
				request[2] = (byte) 0x18;
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_23_Serena:
				request[2] = (byte) 0x19;
				break;
			case AutoCanBusType.eCBT_HW_SAMSUNG_SM7:
				request[2] = (byte) 0x40;
				break;
			default:
				break;
		}

		sendCmdToCan(request, request.length);
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub

	}

	ISettingItem item_Language=null;

	ArrayList<ISettingItem> settingList=null;

	IMenuItem menuSetting =null;
	String[][] str_language = {
			{ getStr(R.string.hw_gm_private_lang_ch), getStr(R.string.hw_gm_private_lang_eng) },
			{ "029A0102", "029A0101" } };

	ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();
	private void initSetting() {
		if(item_Language==null) {
			item_Language=new SettingItem();

			settingList=new ArrayList<ISettingItem>();
			menuSetting =new MenuItem();
		}
		item_Language.setItemTitle(getStr(R.string.hw_gm_private_language));
		item_Language.setItemDialogStr(str_language);
		//item_Language.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		settingList.clear();
		settingList=addToSettingItem(settingList, item_Language);


		menuSetting.setMenuTitle(getStr(R.string.raise_hd_set_one));
		menuSetting.setSettingItem(settingList);
		allMenu=addToMenu(allMenu, menuSetting);
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_gm_private_language)))
		{
			item_Language.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
	}

	////////////////////竖屏增加////////////////////
	private int dealWindMode(int data) {
		switch (data) {
			case 0x00:
				return 0;
			case 0x01:
				return MyContants.WM_AUTO;//自动
			case 0x02:
				return MyContants.WM_MAX_FRONT;//前窗除雾？？？需要添加,图片已有
			case 0x03:
				return MyContants.WM_DOWN;//脚
			case 0x05:
				return MyContants.WM_PARALLEL_DOWN;//身+脚
			case 0x06:
				return MyContants.WM_PARALLEL;//身
			case 0x0B:
				return MyContants.WM_UP;//前窗
			case 0x0C:
				return MyContants.WM_UP_DOWN;//前窗+脚
			case 0x0D:
				return MyContants.WM_UP_PARALLEL;//前窗+身
			case 0x0E:
				return MyContants.WM_UP_PARALLEL_DOWN;//前窗+身+脚
		}
		return 0;
	}
	private int dealWindModeRear(int data) {
		switch (data) {
			case 0x00:
				return 0;
			case 0x01:
				return MyContants.WM_DOWN;
			case 0x02:
				return MyContants.WM_PARALLEL;
			case 0x03:
				return MyContants.WM_PARALLEL_DOWN;
		}
		return 0;
	}

	int temp_unit = 0;
	private String getOutsideTemp(byte data){
		String tmpString = " ";
		float Temp = 0;
		if (Util.get1byteToShort(data) >= 0x0 &&
				Util.get1byteToShort(data) <= 0xB4) {
			Temp = Util.get1byteToShort(data) * 0.5f - 40f;
		}
		if (temp_unit == 0) {
			tmpString = String.format("%.1f", Temp) + mServiceContext.getString(R.string.Centigrade);
		} else {
			tmpString = String.format("%.1f", ((Temp*1.8f) + 32f)) + mServiceContext.getString(R.string.Fahrenheit);
		}
		return tmpString;
	}

	/**=========================================================*/
	@Override
	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	@Override
	public IAir getAirBean_rear(){
		if (air_obj_rear == null) {
			air_obj_rear = new AIR();
		}
		return air_obj_rear;
	}

	@Override
	public CanAirWindowDisp getAirWindow() {
		if (mAirViewPort == null) {
			mAirViewPort = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirViewPort;
	}

	@Override
	public CanAirWindowDisp getAirWindow_rear() {
		if (mAirView_rear == null) {
			mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
					air_obj_rear);
		}
		return mAirView_rear;
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if((canActivity==null)) {
			return;
		}
		if(imageID == R.drawable.can_eq){
			((CanActivity)canActivity).switchFragment(Nissan_HW_EQFragment.class.getName());
		}else if(imageID == R.drawable.can_setting){
			((CanActivity)canActivity).switchFragment(HW_SettingFragmet.class.getName());
		}else if(imageID == R.drawable.can_air){
			((CanActivity)canActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
		}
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

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		Log.d(TAG, "callBackOnTouch!!!");
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0100");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0101");
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0200");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0201");
				}
				break;
			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0400");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0401");
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0500");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0501");
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0600");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0601");
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0700");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0701");
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0B00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0B01");
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0C00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0C01");
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0D00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0D01");
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0E00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0E01");
				}
				break;
			case R.id.air_set_right_t_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0F00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0F01");
				}
				break;
			case R.id.air_set_right_t_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1000");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1001");
				}
				break;
			case R.id.air_set_left_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1100");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1101");
				}
				break;
			case R.id.air_set_right_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1200");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1201");
				}
				break;
			case R.id.air_set_mode_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1500");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1501");
				}
				break;
			case R.id.air_set_mode_sub:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1600");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1601");
				}
				break;
			case R.id.air_set_left_chair_wind:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1700");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1701");
				}
				break;
			case R.id.air_set_right_chair_wind:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1800");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1801");
				}
				break;
			case R.id.air_set_clean_air:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1900");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1901");
				}
				break;
			case R.id.air_set_wind_palle:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1A00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1A01");
				}
				break;
			case R.id.air_set_wind_pall_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1B00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1B01");
				}
				break;
			case R.id.air_set_wind_up_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1C00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1C01");
				}
				break;
			case R.id.air_set_wind_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1D00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1D01");
				}
				break;
			case R.id.air_set_ac_max:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1E00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1E01");
				}
				break;
			case R.id.air_set_rear_lock:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D2200");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D2201");
				}
				break;
			case R.id.air_set_wind_mode_right:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D2400");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D2401");
				}
				break;
			case R.id.air_set_dual:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D2900");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D2901");
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1500");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1501");
				}
				break;

			case R.id.air_set_left_t_add_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D2000");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D2001");
				}
				break;
			case R.id.air_set_left_t_dec_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D2100");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D2101");
				}
				break;
			case R.id.air_set_sync:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0300");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0301");
				}
				break;
			case R.id.air_manual:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D2300");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D2301");
				}
				break;
			case R.id.air_set_filter:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1900");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1901");
				}
				break;
			case R.id.air_set_air_off_on_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1300");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1301");
				}
				break;
			case R.id.air_set_steer:
				if (event.getAction() == MotionEvent.ACTION_UP) {
//					sendStringCmd("023D1300");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
//					sendStringCmd("023D1301");
				}
				break;
		}
		return super.callBackOnTouch(v, event);
	}

	@Override
	public void sendStringCmd(String str) {
		byte [] cmdArr=null;
		cmdArr=ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr,cmdArr.length);
		cmdArr=null;
	}

	private ImageButton imgv=null;
	class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub


			switch (v.getId()) {
				case R.id.camera_change:
					break;
				case R.id.crtl_360_front:
					break;
				case R.id.crtl_360_rear:
					break;
				case R.id.crtl_360_left:
					break;
				case R.id.crtl_360_right:
					break;
				case R.id.crtl_360_left_right:
					break;
				case R.id.crtl_360_vision_set:
					break;
				case R.id.camera_close:
				{
					//摄像头返回命令
					byte [] cmdChange =new byte[4];
					cmdChange[0]=(byte) 0x02;
					cmdChange[1]=(byte) 0xFD;
					cmdChange[2]=0x02;
					cmdChange[3]=0x00;
					sendCmdToCan(cmdChange, cmdChange.length);
					//
					//主机再退出一遍
					handle360Video(false);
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
			myHandler.removeMessages(DISMISS_ICON);
			myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private static final  int DIALOG_SHOW=1;
	private static final int DISMISS_ICON=2;
	@SuppressLint("HandlerLeak")
	private Handler myHandler =new Handler() {
		@Override
		public void handleMessage(Message msg) {
			switch(msg.what) {
				case DIALOG_SHOW:
					break;
				case DISMISS_ICON:
					imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
					imgv.setVisibility(View.GONE);
					break;
			}
		};
	};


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
		int nextPotDistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS,0)*10;
		byte unit = 0x00;
		if(nextPotDistance > 10000){
			nextPotDistance /= 1000;
			unit = 0x01;
		}
		//转向图标编号
		int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
		//下一个道路名
		String strNextRoad = intent.getStringExtra(GuideInfoExtraKey.NEXT_ROAD_NAME);
		//当前道路名
		String strCurRoad = intent.getStringExtra(GuideInfoExtraKey.CUR_ROAD_NAME);

		//导航信息
		byte[] data = new byte[21];
		data[0] = 0x13;
		data[1] = (byte) 0xE4;
		data[2] = (byte) 0x80;
		data[3] = (byte) 0x80;
		data[4] = (byte) (nextPotDistance >> 24);
		data[5] = (byte) (nextPotDistance >> 16);
		data[6] = (byte) (nextPotDistance >> 8);
		data[7] = (byte) nextPotDistance;
		data[18] = getIconData(naviIcon);
		data[19] = (byte) (unit<<4);
		sendCmdToCan(data, data.length);
		//导航下一个目的地名称
		byte[] data1 = new byte[33];
		data1[0] = 0x1F;
		data1[1] = (byte) 0xE5;
		try{
			byte[] strData = strNextRoad.getBytes("UTF-8");
			if (strData.length > 31) {
				System.arraycopy(strData, 0, data1, 2, 31);
			} else {
				System.arraycopy(strData, 0, data1, 2, strData.length);
			}
			sendCmdToCan(data1, data1.length);
		}catch (Exception e){
			e.printStackTrace();
		}
		//导航当前道路名称
		byte[] data2 = new byte[33];
		data2[0] = 0x1F;
		data2[1] = (byte) 0xE6;
		try{
			byte[] strData = strCurRoad.getBytes("UTF-8");
			if (strData.length > 31) {
				System.arraycopy(strData, 0, data2, 2, 31);
			} else {
				System.arraycopy(strData, 0, data2, 2, strData.length);
			}
			sendCmdToCan(data2, data2.length);
		}catch (Exception e){
			e.printStackTrace();
		}
	}

	private byte getIconData(int naviIcon){
		byte result = 0x00;
		switch (naviIcon){
			case GuideInfoExtraKey.ICON_GO_STRAIGHT_LINE://直行
				result = 0x01;
				break;
			case GuideInfoExtraKey.ICON_RIGHT_FRONT://右前方
				result = 0x02;
				break;
			case GuideInfoExtraKey.ICON_TURN_RIGHT://右转
				result = 0x03;
				break;
			case GuideInfoExtraKey.ICON_RIGHT_REAR://右后方
				result = 0x04;
				break;
			//后转 0x05
			case GuideInfoExtraKey.ICON_LEFT_REAR://左后方
				result = 0x06;
				break;
			case GuideInfoExtraKey.ICON_TURN_LEFT://左转
				result = 0x07;
				break;
			case GuideInfoExtraKey.ICON_LEFT_FRONT://左前方
				result = 0x08;
				break;
			case GuideInfoExtraKey.ICON_LEFT_TURN_AROUNT://左转掉头
				result = 0x0A;
				break;
			case GuideInfoExtraKey.ICON_TURN_AROUND_RIGHT://右转掉头
				result = 0x0B;
				break;
			case GuideInfoExtraKey.ICON_DESTINATION://目的地
				result = 0x0E;
				break;
		}
		return result;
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

	@Override
	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key){
			case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
				sendStringCmd("046F4501");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
				sendStringCmd("046F4500");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
				sendStringCmd("046F4601");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
				sendStringCmd("046F4600");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
				sendStringCmd("046F4701");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
				sendStringCmd("046F4700");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
				sendStringCmd("046F4801");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
				sendStringCmd("046F4800");
				break;
			case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
				sendStringCmd("046F4901");
				break;
			case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
				sendStringCmd("046F4900");
				break;
			case VoiceCtrlContants.AIR_OPEN_WINDOW_ROLLER:
				sendStringCmd("046F4A01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_WINDOW_ROLLER:
				sendStringCmd("046F4A00");
				break;
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
				sendStringCmd("046F4B01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
				sendStringCmd("046F4B00");
				break;
			default:
				break;
		}
	}
}
