package com.hcn.autocan.dogen.gm;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

import android.content.Context;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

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
import com.hcn.autocan.raise.Dongfeng.Decoder_X5_R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.virtual_button.VirtualButtonData;
import com.hcn.autocan.ui.virtual_button.VirtualButtonFragment;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class DogenGMDataDecoder extends CanDataBaseDecorder {
	String TAG = "DogenGMDataDecoder";

	DogenGMCanData mCanbusData = null;
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

	ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<ICarInfoItem>();

	int[][] mMenuItemData = {
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_air_set, R.string.main_carAir},
			{R.drawable.can_tpms, R.string.TPMS},
			{R.drawable.can_onstar, R.string.main_onstar},
	};

	int[][] mMenuItemData_noOnStar = {
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_air_set, R.string.main_carAir},
			{R.drawable.can_tpms, R.string.TPMS},
	};

	int[][] mMenuItemData_noOnStar_XTS = {
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_air_set, R.string.main_carAir},
			{R.drawable.can_dvr, R.string.main_dvr },
			{ R.drawable.can_car_pc, R.string.muti_media_buttons },
	};

	int[][] mMenuItemData_ATS = {
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_air_set, R.string.main_carAir},
			{R.drawable.can_dvr, R.string.main_dvr },
			{ R.drawable.can_car_pc, R.string.muti_media_buttons },
	};

	private int mRadarOpen = 1;

	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ac_max,
	};
	int[] AIR_VISIBLE_ID = {
			R.id.air_set_wind_mode,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_mode_add,
			R.id.air_set_mode_sub,
	};

	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();

	public DogenGMDataDecoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(AIR_VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, true);

		mCanbusData = new DogenGMCanData();

		front_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		front_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		bk_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());

		initSetting();
		initVirtualButton();

		mRadarOnClick = new RadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				byte[] pointData=new byte[7];
				pointData[0]=(byte)0x76;
				pointData[1]=0x05;
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout360Ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
						layout360Ctrl.setVisibility(View.GONE);
						layout360Ctrl = null;
						ImageButton ImageCameraClose = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						ImageCameraClose.setVisibility(View.VISIBLE);
						ImageCameraClose = null;
						imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
						imgv.setVisibility(View.GONE);
						mHandler.removeMessages(DISMISS_ICON);
						mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
						if (Util.isPort()){
							if (event.getY()>=230&&event.getY()<=690){
								pointData[2]=0x01;
								int mDownX = (int) (((event.getX() / Util.getResolutionX()) * 1024));
								int mDownY = (int) (((event.getY()-230) / 440) * 1024);
								pointData[3]=(byte)(mDownX&0xff);//x low
								pointData[4]=(byte)(mDownX>>8);  //x high
								pointData[5]=(byte)(mDownY&0xff);//x low;
								pointData[6]=(byte)(mDownY>>8);  //y high
								sendCmdToCan(pointData,pointData.length);
							}
						}else {
							pointData[2]=0x01;
							int mDownX = (int) (((event.getX() / Util.getResolutionX()) * 1024));
							int mDownY = (int) (((event.getY() / Util.getResolutionY()) * 1024));
							pointData[3]=(byte)(mDownX&0xff);//x low
							pointData[4]=(byte)(mDownX>>8);  //x high
							pointData[5]=(byte)(mDownY&0xff);//x low;
							pointData[6]=(byte)(mDownY>>8);  //y high
							sendCmdToCan(pointData,pointData.length);
						}
						break;
					case MotionEvent.ACTION_MOVE:
						break;
					case MotionEvent.ACTION_UP:
						if (Util.isPort()){
							if (event.getY()>=230&&event.getY()<=690) {
								pointData[2] = 0x00;
								int mDownX = (int) (((event.getX() / Util.getResolutionX()) * 1024));
								int mDownY = (int) (((event.getY() - 230) / 440) * 1024);
								pointData[3] = (byte) (mDownX & 0xff);//x low
								pointData[4] = (byte) (mDownX >> 8);  //x high
								pointData[5] = (byte) (mDownY & 0xff);//x low;
								pointData[6] = (byte) (mDownY >> 8);  //y high
								sendCmdToCan(pointData, pointData.length);
							}
						}else {
							pointData[2]=0x00;
							int mDownX = (int) (((event.getX() / Util.getResolutionX()) * 1024));
							int mDownY = (int) (((event.getY() / Util.getResolutionY()) * 1024));
							pointData[3]=(byte)(mDownX&0xff);//x low
							pointData[4]=(byte)(mDownX>>8);  //x high
							pointData[5]=(byte)(mDownY&0xff);//x low;
							pointData[6]=(byte)(mDownY>>8);  //y high
							sendCmdToCan(pointData,pointData.length);
						}


						break;
				}
			}
		});
	}

	//多媒体按键
	private VirtualButtonData mVBData;
	private void initVirtualButton(){
		mVBData = new VirtualButtonData();
		mVBData.buttonText = new ArrayList<>();
		mVBData.buttonText.add("POWER");
		mVBData.buttonText.add("PREV");
		mVBData.buttonText.add("NEXT");
		mVBData.buttonText.add("BACK");
		mVBData.buttonText.add("RADIO");
		mVBData.buttonText.add("ENTER");
		mVBData.buttonText.add("FAV");
		mVBData.buttonText.add("VOL+");
		mVBData.buttonText.add("VOL—");
		mVBData.buttonText.add("SEL+");
		mVBData.buttonText.add("SEL-");
		mVBData.buttonText.add("PHONE");
		mVBData.buttonText.add("HOME");
		mVBData.buttonText.add("MEDIA");
		mVBData.hasButton = new ArrayList<>();
		for(int i=0; i<mVBData.buttonText.size(); i++){
			mVBData.hasButton.add(true);
		}
	}

	@Override
	public VirtualButtonData getVirtualButtonData() {
		return mVBData;
	}

	@Override
	public void onTouchVirtualButton(View v, MotionEvent event) {
		super.onTouchVirtualButton(v, event);
		byte[] data = new byte[4];
		data[0] = (byte) 0x74;
		data[1] = 0x02;
		switch (v.getId()){
			case R.id.button1:
				data[2] = 0x01;
				break;
			case R.id.button2:
				data[2] = 0x02;
				break;
			case R.id.button3:
				data[2] = 0x03;
				break;
			case R.id.button4:
				data[2] = 0x06;
				break;
			case R.id.button5:
				data[2] = 0x07;
				break;
			case R.id.button6:
				data[2] = 0x08;
				break;
			case R.id.button7:
				data[2] = 0x014;
				break;
			case R.id.button8:
				data[2] = 0x17;
				break;
			case R.id.button9:
				data[2] = 0x18;
				break;
			case R.id.buttonA:
				data[2] = 0x19;
				break;
			case R.id.buttonB:
				data[2] = 0x1A;
				break;
			case R.id.buttonC:
				data[2] = 0x1B;
				break;
			case R.id.buttonD:
				data[2] = 0x50;
				break;
			case R.id.buttonE:
				data[2] = 0x61;
				break;
			default:
				return;
		}
		if (event.getAction() == MotionEvent.ACTION_UP) {
			data[3] = 0x00;
			sendCmdToCan(data, data.length);
		} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
			data[3] = 0x01;
			sendCmdToCan(data, data.length);
		}
	}

	//设置
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();

	ISettingItem item_8200 = new SettingItem();
	String[][] str_8200 = {
			{ getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_mid), getStr(R.string.hw_gm_high)},
			{ "82020000", "82020001", "82020002", } };

	ISettingItem item_8201 = new SettingItem();
	String[][] str_8201 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.hw_gm_low_sensibility), getStr(R.string.hw_gm_high_sensibility)},
			{ "82020100", "82020101", "82020102", } };

	ISettingItem item_8202 = new SettingItem();
	String[][] str_8202 = {
			{ getStr(R.string.djgm_AllSetingSame), getStr(R.string.djgm_SeperateSet), getStr(R.string.djgm_SetAsLastTime)},
			{ "82020200", "82020201", "82020202"} };

	ISettingItem item_8203 = new SettingItem();
	String[][] str_8203 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "82020300", "82020301"} };

	ISettingItem item_8204 = new SettingItem();
	String[][] str_8204 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "82020400", "82020401"} };

	ISettingItem item_8205 = new SettingItem();
	String[][] str_8205 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "82020500", "82020501"} };

	ISettingItem item_8206 = new SettingItem();
	String[][] str_8206 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON),getStr(R.string.djgm_SetAsLastTime)},
			{ "82020600", "82020601", "82020602"} };

	ISettingItem item_8300 = new SettingItem();
	String[][] str_8300 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83020000", "83020001"} };

	ISettingItem item_8301 = new SettingItem();
	String[][] str_8301 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.djgm_30sec), getStr(R.string.djgm_1min), getStr(R.string.djgm_2min)},
			{ "83020100", "83020101","83020102","83020103",} };

	ISettingItem item_8302 = new SettingItem();
	String[][] str_8302 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83020200", "83020201",} };

	ISettingItem item_8303 = new SettingItem();
	String[][] str_8303 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83020300", "83020301",} };

	ISettingItem item_8304 = new SettingItem();
	String[][] str_8304 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.djgm_FrontLeftDoor), getStr(R.string.djgm_AllDoor)},
			{ "83020400", "83020401", "83020402"} };

	ISettingItem item_8305 = new SettingItem();
	String[][] str_8305 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83020500", "83020501"} };

	ISettingItem item_8306 = new SettingItem();
	String[][] str_8306 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83020600", "83020601"} };

	ISettingItem item_8307 = new SettingItem();
	String[][] str_8307 = {
			{ getStr(R.string.hw_gm_light_only), getStr(R.string.hw_gm_light_speaker),getStr(R.string.hw_gm_speaker_only), getStr(R.string.HDF1_OFF)},
			{ "83020700", "83020701","83020702", "83020703"} };

	ISettingItem item_8308 = new SettingItem();
	String[][] str_8308 = {
			{ getStr(R.string.djgm_FrontLeftDoor), getStr(R.string.djgm_AllDoor)},
			{ "83020800", "83020801"} };

	ISettingItem item_8309 = new SettingItem();
	String[][] str_8309 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83020900", "83020901"} };

	ISettingItem item_830B = new SettingItem();
	String[][] str_830B = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83020B00", "83020B01"} };

	ISettingItem item_830C = new SettingItem();
	String[][] str_830C = {
			{ getStr(R.string.djgm_AllDoor), getStr(R.string.djgm_FrontLeftDoor)},
			{ "83020C00", "83020C01"} };

	ISettingItem item_830D = new SettingItem();
	String[][] str_830D = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83020D00", "83020D01"} };

	ISettingItem item_830E = new SettingItem();
	String[][] str_830E = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83020E00", "83020E01"} };

	ISettingItem item_830F = new SettingItem();
	String[][] str_830F = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83020F00", "83020F01"} };

	ISettingItem item_8310 = new SettingItem();
	String[][] str_8310 = {
			{ getStr(R.string.djgm_Left_HandTraffic), getStr(R.string.djgm_Right_HandTraffic)},
			{ "83021000", "83021001"} };

	ISettingItem item_8311 = new SettingItem();
	String[][] str_8311 = {
			{ getStr(R.string.djgm_CornerAndBendLighting), getStr(R.string.djgm_IntelligentLightDistribution)},
			{ "83021100", "83021101"} };

	ISettingItem item_8312 = new SettingItem();
	String[][] str_8312 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83021200", "83021201"} };

	ISettingItem item_8313 = new SettingItem();
	String[][] str_8313 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83021300", "83021301"} };

	ISettingItem item_8314 = new SettingItem();
	String[][] str_8314 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83021400", "83021401"} };

	ISettingItem item_8315 = new SettingItem();
	String[][] str_8315 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83021500", "83021501"} };

	ISettingItem item_8316 = new SettingItem();
	String[][] str_8316 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83021600", "83021601"} };

	ISettingItem item_8317 = new SettingItem();
	String[][] str_8317 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON), getStr(R.string.djgm_speaker_start)},
			{ "83021700", "83021701", "83021702"} };

	ISettingItem item_8318 = new SettingItem();
	String[][] str_8318 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83021800", "83021801"} };

	ISettingItem item_8377 = new SettingItem();
	String[][] str_8377 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "83027700", "83027701"} };

	ISettingItem item_8380 = new SettingItem();
	String[][] str_8380 = {
			{ getStr(R.string.HDF1_OFF) },
			{ "83028001"} };

	ISettingItem item_8400 = new SettingItem();
	String[][] str_8400 = {
			{ getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
			{ "840100", "840101"} };

	ISettingItem item_8700 = new SettingItem();
	String[][] str_8700 = {
			{ getStr(R.string.djgm_CNA), getStr(R.string.djgm_EN)},
			{ "870100", "870101"} };

	ISettingItem item_8800 = new SettingItem();
	String[][] str_8800 = {
			{ getStr(R.string.djgm_Alarm0), "1","2","3","4","5",getStr(R.string.djgm_Alarm6),"7","8","9","10","11",getStr(R.string.djgm_AlarmC),"13","14",getStr(R.string.djgm_AlarmF)},
			{ "880100", "880101", "880102", "880103","880104",
					"880105", "880106", "880107", "880108","880109",
					"88010A", "88010B", "88010C", "88010D","88010E","88010F"} };
	private void initSetting(){
		item_8200.setItemTitle(getStr(R.string.djgm_AutoModeWindSetting));
		item_8200.setItemDialogStr(str_8200);

		item_8201.setItemTitle(getStr(R.string.djgm_AirQualitySensor));
		item_8201.setItemDialogStr(str_8201);

		item_8202.setItemTitle(getStr(R.string.djgm_AirDistrictTemp));
		item_8202.setItemDialogStr(str_8202);

		item_8203.setItemTitle(getStr(R.string.djgm_RearAuto));
		item_8203.setItemDialogStr(str_8203);

		item_8204.setItemTitle(getStr(R.string.djgm_FrontAuto));
		item_8204.setItemDialogStr(str_8204);

		item_8205.setItemTitle(getStr(R.string.djgm_RemoteAutoHeat));
		item_8205.setItemDialogStr(str_8205);

		item_8206.setItemTitle(getStr(R.string.djgm_AirConditionMode));
		item_8206.setItemDialogStr(str_8206);

		item_8300.setItemTitle(getStr(R.string.djgm_SeekCarLight));
		item_8300.setItemDialogStr(str_8300);

		item_8301.setItemTitle(getStr(R.string.djgm_LockILLDelay));
		item_8301.setItemDialogStr(str_8301);

		item_8302.setItemTitle(getStr(R.string.djgm_AvoidDoorOpenAutoLock));
		item_8302.setItemDialogStr(str_8302);

		item_8303.setItemTitle(getStr(R.string.djgm_StartAutoLock));
		item_8303.setItemDialogStr(str_8303);

		item_8304.setItemTitle(getStr(R.string.djgm_ParkAutoLock));
		item_8304.setItemDialogStr(str_8304);

		item_8305.setItemTitle(getStr(R.string.djgm_DelayLock));
		item_8305.setItemDialogStr(str_8305);

		item_8306.setItemTitle(getStr(R.string.djgm_RemoteUnlockLightFeedback));
		item_8306.setItemDialogStr(str_8306);

		item_8307.setItemTitle(getStr(R.string.djgm_RemoteLockFeedback));
		item_8307.setItemDialogStr(str_8307);

		item_8308.setItemTitle(getStr(R.string.djgm_RemoteDoorUnlock));
		item_8308.setItemDialogStr(str_8308);

		item_8309.setItemTitle(getStr(R.string.djgm_ReverseRainbrushAuto));
		item_8309.setItemDialogStr(str_8309);

		item_830B.setItemTitle(getStr(R.string.djgm_RemoteStartCar));
		item_830B.setItemDialogStr(str_830B);

		item_830C.setItemTitle(getStr(R.string.djgm_NearbyAutoRelock));
		item_830C.setItemDialogStr(str_830C);

		item_830D.setItemTitle(getStr(R.string.djgm_ForgotKeyRemind));
		item_830D.setItemDialogStr(str_830D);

		item_830E.setItemTitle(getStr(R.string.djgm_DriverPersonalSetting));
		item_830E.setItemDialogStr(str_830E);

		item_830F.setItemTitle(getStr(R.string.djgm_RecontrolUnlokedDoor));
		item_830F.setItemDialogStr(str_830F);

		item_8310.setItemTitle(getStr(R.string.djgm_LeftOrRightHandTraffic));
		item_8310.setItemDialogStr(str_8310);

		item_8311.setItemTitle(getStr(R.string.djgm_AdaptiveForwardLighting));
		item_8311.setItemDialogStr(str_8311);

		item_8312.setItemTitle(getStr(R.string.djgm_AutoFodingMirror));
		item_8312.setItemDialogStr(str_8312);

		item_8313.setItemTitle(getStr(R.string.djgm_ReverseRearMirrorAuto));
		item_8313.setItemDialogStr(str_8313);

		item_8314.setItemTitle(getStr(R.string.djgm_DriverEasyLeft));
		item_8314.setItemDialogStr(str_8314);

		item_8315.setItemTitle(getStr(R.string.djgm_AutoMemoryRecall));
		item_8315.setItemDialogStr(str_8315);

		item_8316.setItemTitle(getStr(R.string.djgm_SideBlindAlarm));
		item_8316.setItemDialogStr(str_8316);

		item_8317.setItemTitle(getStr(R.string.djgm_LeaveAutoLock));
		item_8317.setItemDialogStr(str_8317);

		item_8318.setItemTitle(getStr(R.string.djgm_AutoRainBrush));
		item_8318.setItemDialogStr(str_8318);

		item_8377.setItemTitle(getStr(R.string.djgm_AutoWindow_ATS));
		item_8377.setItemDialogStr(str_8377);

		item_8380.setItemTitle(getStr(R.string.HDF1_FractoryReset));
		item_8380.setItemDialogStr(str_8380);

		item_8400.setItemTitle(getStr(R.string.djgm_RadarSwitch));
		item_8400.setItemDialogStr(str_8400);

		item_8700.setItemTitle(getStr(R.string.djgm_Language));
		item_8700.setItemDialogStr(str_8700);

		item_8800.setItemTitle(getStr(R.string.djgm_AlarmVolume));
		item_8800.setItemDialogStr(str_8800);

		settingList.clear();
		settingList = addToSettingItem(settingList, item_8200);
		settingList = addToSettingItem(settingList, item_8201);
		settingList = addToSettingItem(settingList, item_8202);
		settingList = addToSettingItem(settingList, item_8203);
		settingList = addToSettingItem(settingList, item_8204);
		settingList = addToSettingItem(settingList, item_8205);
		settingList = addToSettingItem(settingList, item_8206);
		settingList = addToSettingItem(settingList, item_8300);
		settingList = addToSettingItem(settingList, item_8301);
		settingList = addToSettingItem(settingList, item_8302);
		settingList = addToSettingItem(settingList, item_8303);
		settingList = addToSettingItem(settingList, item_8304);
		settingList = addToSettingItem(settingList, item_8305);
		settingList = addToSettingItem(settingList, item_8306);
		settingList = addToSettingItem(settingList, item_8307);
		settingList = addToSettingItem(settingList, item_8308);
		settingList = addToSettingItem(settingList, item_8309);
		settingList = addToSettingItem(settingList, item_830B);
		settingList = addToSettingItem(settingList, item_830C);
		settingList = addToSettingItem(settingList, item_830D);
		settingList = addToSettingItem(settingList, item_830E);
		settingList = addToSettingItem(settingList, item_830F);
		settingList = addToSettingItem(settingList, item_8310);
		settingList = addToSettingItem(settingList, item_8311);
		settingList = addToSettingItem(settingList, item_8312);
		settingList = addToSettingItem(settingList, item_8313);
		settingList = addToSettingItem(settingList, item_8314);
		settingList = addToSettingItem(settingList, item_8315);
		settingList = addToSettingItem(settingList, item_8316);
		settingList = addToSettingItem(settingList, item_8317);
		settingList = addToSettingItem(settingList, item_8318);
		settingList = addToSettingItem(settingList, item_8377);
		settingList = addToSettingItem(settingList, item_8380);
		settingList = addToSettingItem(settingList, item_8400);
		settingList = addToSettingItem(settingList, item_8700);
		settingList = addToSettingItem(settingList, item_8800);
		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	private ImageButton imgv = null;
	private LinearLayout layout360Ctrl = null;
	private static final int DISMISS_ICON = 2;
	private boolean is_dvr=false;
	class RadarOnClick implements CanRadarVedioWindow.RadarOnClick {
		@Override

		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.camera_close:
					handleRightVideo(false);
					mRadarVedioView.SetRadarDisplay(0, true);
					showRadarPage(0);
					is_dvr=false;
					break;
				default:
					break;
			}
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType()== AutoCanBusType.eCBT_DJ_GM_6COM1_XTS_SRX){
			sendStringCmd("72090101160203FBFBA7F7");
		}else if(CanApp.getCanBusType()== AutoCanBusType.eCBT_DJ_GM_6COM1_ATS){
			sendStringCmd("72090101120203FBFBB7F7");
		}
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new DogenGMCanData();
		}
		return mCanbusData;
	}

	@Override
	public int[][] getMainMenuItemData() {
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_GM_6COM1_XTS_SRX){
			return mMenuItemData_noOnStar_XTS;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_GM_6COM1_ATS){
			return mMenuItemData_ATS;
		}
		return mMenuItemData_noOnStar;
	}

	private byte[] airArr = null;

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch (pData[0] & 0xFF) {//2E去掉
			case 0x01://SWC KEY
				readSWCKeyInfo(pData, size);
				break;
			case 0x02://Panel
				clickPanelButton(pData, size);
				break;
			case 0x1C:
				clickPanelButton_Rear(pData, size);
				break;
			case 0x03://Air
				if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
					return false;
				}
				airArr = pData;
				ReadAirInfo(pData, size);
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case 0x04://Little Light
				break;
			case 0x05:
				readAirControlInfo(pData, size);
				break;
			case 0x06:
				readCarSettintInfo(pData, size);
				break;
			case 0x07:
				break;
			case 0x08://电话
				readOnStarTel(pData, size);
				break;
			case 0x09://OnStar State
				readOnStarState(pData, size);
				break;
			case 0x0A:
				readCarSetting2(pData, size);
				break;
			case 0x0B:
				read0BSpeedInfo(pData, size);
				break;
			case 0x0C://Language State
				break;
			case 0x0D://警示音 音量
				readVoiceInfo(pData, size);
				break;
			case 0x22:
				readRearRadarInfo(pData, size);
				break;
			case 0x23:
				readFrontRadarInfo(pData, size);
				break;
			case 0x30:
				updateVersionInfo(mCanbusData, pData, size);
				break;
			case 0x24:
				readDoorInfo(pData, size);
				break;
			case 0x26:
				readAngleInf(pData, size);
				break;
			case 0x31:
				readCarInfo1(pData, size);
				break;
			case 0x32:
				readCarInfo2(pData, size);
				break;
			case 0x33:
				ReadTpmsInfo(pData, size);
				ReadTpmsWarnInfo(pData, size);
				break;
			case 0x1A:
				readHasSetting(pData, size);
				break;
			case 0xD2:
				readNeedleInfo(pData, size);
				break;
			case 0x65:
				readSpeedRotation(pData, size);
				break;
			case 0x68:
				read0x68Info(pData,size);
				break;
			case 0x7A:
				readCarInfo3(pData, size);
				break;

		}
		return false;
	}

	private ICarInfoItem itemAverageSpeed = new CarInfoItem();
	private ICarInfoItem itemEnduranceMileage = new CarInfoItem();
	private ICarInfoItem itemAverageOil = new CarInfoItem();
	private ICarInfoItem itemTime = new CarInfoItem();
	private ICarInfoItem item0x68TotalTrip = new CarInfoItem();
	private void read0x68Info(byte[] pData, int size){
		itemAverageSpeed.setTitle("68_" + getStr(R.string.str_avs));
		itemAverageSpeed.setValue( (pData[2] & 0xff) + "km/h");
		if(!myCarInfoList.contains(itemAverageSpeed)){
			myCarInfoList.add(itemAverageSpeed);
		}

		itemEnduranceMileage.setTitle( getStr(R.string.Peugeot_OilMiel) );
		if(Util.get2byteToInt(pData[3],pData[4]) == 0) {
			itemEnduranceMileage.setValue("----");
		}else {
			itemEnduranceMileage.setValue(Util.get2byteToInt(pData[3],pData[4]) + "km");
		}
		if(!myCarInfoList.contains(itemEnduranceMileage)){
			myCarInfoList.add(itemEnduranceMileage);
		}

		itemAverageOil.setTitle( "68_" + getStr(R.string.raise_average_oil));
		itemAverageOil.setValue( (pData[5] & 0xff) / 10.0f + " L/100KM");
		if(!myCarInfoList.contains(itemAverageSpeed)){
			myCarInfoList.add(itemAverageSpeed);
		}

		itemTime.setTitle(getStr(R.string.drivingtime));
		int hour = (pData[6] & 0xff);
		int min = (pData[7] & 0xff);
		itemTime.setValue( String.format("%02d", hour) + ":" + String.format("%02d", min));
		if(!myCarInfoList.contains(itemTime)){
			myCarInfoList.add(itemTime);
		}

		item0x68TotalTrip.setTitle("68" + getStr(R.string.raise_drive_trip));
		if(Util.get2byteToInt(pData[8],pData[9]) == 0){
			item0x68TotalTrip.setValue("----");
		}else {
			item0x68TotalTrip.setValue(Util.get2byteToInt(pData[8],pData[9]) + "KM");
		}
		if (!myCarInfoList.contains(item0x68TotalTrip)) {
			myCarInfoList.add(item0x68TotalTrip);
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	private int prekeycode = 0x00;

	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		if (keycode == prekeycode) {
			return;//SWC 没有release
		}
		prekeycode = keycode;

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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x06:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}
				break;
			case 0x07:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				}
				break;
			case 0x22:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x21://trip
			case 0x23:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			default:
				break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
		// TODO Auto-generated method stub
		if (mbSWCLongPress) {
			mbSWCLongPress = false;
			mHandler.removeMessages(SWC_LONG_PRESS);
			mCurrentSWCKeyCode = 0;
			mSWCKeyIntervalTime = 0;
			return;
		}
		mHandler.removeMessages(SWC_LONG_PRESS);
		if (keycode == OpandoraKeyIndex.KEY_POWER) {
			keycode = OpandoraKeyIndex.KEY_MUTE;
		}
		if (keycode != 0x00) {
			PerformSWCKey(keycode);
		}
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	@Override
	public void handleSWCLongPress() {
		// TODO Auto-generated method stub
		mSWCKeyIntervalTime = System.currentTimeMillis();
		super.handleSWCLongPress();
	}


	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub

	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
	                         int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
	                         String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub

	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	private void readSWCKeyInfo(byte[] pData, int size) {
		if (pData[3] == 0x01) {
			handleSWCPress(pData[2] & 0xFF);
		} else if (pData[3] == 0x00) {
			handleSWCRelease(mCurrentSWCKeyCode);
			prekeycode = 0x00;
		}
	}

	private void readVoiceInfo(byte[] pData, int size ){
		item_8800.setItemIndex(pData[2] & 0xff);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void clickPanelButton(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if (pData[3] == 0x01) {
			//if( ) {
			//    panelLowClick(pData[2] & 0xFF);
			//}else {
			panelClick(pData[2] & 0xFF);
			//}
		} else if (pData[3] == 0x00) {
			handleSWCRelease(mCurrentSWCKeyCode);
			prePanel = 0x00;
		}
	}

	private int prePanel = 0;

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if( iSettingItem.getItemTitle().equals(getStr(R.string.djgm_Language))){
			iSettingItem.setItemIndex(which);
		}else if( iSettingItem.getItemTitle().equals(getStr(R.string.djgm_RadarSwitch))){
			iSettingItem.setItemIndex(which);
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void panelLowClick(int panelkey) {
		if (prePanel == panelkey){
			return;//SWC 没有release
		}
		prePanel = panelkey;

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (panelkey) {
			case 0x01:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
				break;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x05://TONE
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
				break;
			case 0x10://AS/12
				break;
			case 0x11:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x12://INFO
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x13://TIME/CLOCK
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
				break;
			case 0x14:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x17://knob vol+
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x18://knob vol-
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x19://seL +
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x1A://SEL -
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x1B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x40:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x36:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			default:
				mCurrentSWCKeyCode = 0x00;
				break;
		}
	}

	private void panelClick(int panelkey) {
		if (prePanel == panelkey){
			return;//SWC 没有release
		}
		prePanel = panelkey;

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (panelkey) {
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
			case 0x04://CONFIG
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x05://TONE
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                /*
                if (SystemProperties.get("persist.sys.havevoice", "0").equals("1")){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                }else
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                    */
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x08://CD
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
				break;
			case 0x0E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
				break;
			case 0x0F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
				break;
			case 0x10://LOAD
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x11:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x12://INFO
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x13://TIME/CLOCK
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
				break;
			case 0x14://FAV
				Util.startFileManager(mServiceContext);
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x17://knob vol+
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x18://knob vol-
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x19://seL +
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x1A://SEL -
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x1B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x1C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x1D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x40:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x34://tune +
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				break;
			case 0x35://tune -
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				break;
			case 0x50:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x51:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x52:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x53:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x54://MEDIA
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;

			default:
				mCurrentSWCKeyCode = 0x00;
				break;
		}
	}

	private void clickPanelButton_Rear(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if (pData[3] == 0x01) {
			panelClick_Rear(pData[2] & 0xFF);
		} else if (pData[3] == 0x00) {
			handleSWCRelease(mCurrentSWCKeyCode);
			prePanel_Rear = 0x00;
		}
	}

	private int prePanel_Rear = 0;

	private void panelClick_Rear(int panelkey) {
		if (prePanel_Rear == panelkey) {
			return;//SWC 没有release
		}
		prePanel_Rear = panelkey;

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (panelkey) {
			case 0x01:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x03:
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;

			default:
				mCurrentSWCKeyCode = 0x00;
				break;
		}
	}

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.windLevelMax(8);
		air_obj.windLevel(Util.getData(pData[2], 0, 2));
		if (Util.getData(pData[3], 4, 4) == 1) {
			air_obj.windLevel(8);
		}
		if (Util.getData(pData[2], 3, 3) == 1) {
			air_obj.cycleMode(3);
		} else {
			if (Util.getData(pData[2], 5, 5) == 1) {
				air_obj.cycleMode(1);
			} else {
				air_obj.cycleMode(2);
			}
		}
		air_obj.rearDisFog(Util.getData(pData[2], 4, 4));
		air_obj.AC(Util.getData(pData[2], 6, 6));
		air_obj.airPower(Util.getData(pData[2], 7, 7));
		air_obj.windMode(dealWindMode(Util.getData(pData[3], 0, 3)));
		if (Util.getData(pData[3], 0, 3) == 2) {
			air_obj.frontDisFog(1);
		} else {
			air_obj.frontDisFog(0);
		}
		air_obj.setZone(Util.getData(pData[3], 5, 5));
		air_obj.setEcon(Util.getData(pData[3], 6, 6));
		air_obj.setLeftTemp(dealAirTemp(pData[4] & 0xFF));
		air_obj.setRightTemp(dealAirTemp(pData[5] & 0xFF));
		if (Util.getData(pData[6], 0, 3) <= 3) {
			air_obj.rightChairHeat(Util.getData(pData[6], 0, 3));
			air_obj.rightChairWind(0);
		} else {
			air_obj.rightChairHeat(0);
			air_obj.rightChairWind(dealChairWind(Util.getData(pData[6], 0, 3)));
		}
		if (Util.getData(pData[6], 4, 7) <= 3) {
			air_obj.leftChairHeat(Util.getData(pData[6], 4, 7));
			air_obj.leftChairWind(0);
		} else {
			air_obj.leftChairHeat(0);
			air_obj.leftChairWind(dealChairWind(Util.getData(pData[6], 4, 7)));
		}

		air_obj.SmallAuto(Util.getData(pData[8], 0, 0));
		air_obj.autoMode(Util.getData(pData[8], 2, 2));

		mCanbusData.outdoortemp = pData[7] + " ℃";

		if ((air_obj.getPowerFlag() > 0 || air_obj.getWind_level() >= 0)
				&& CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	private int dealChairWind(int data) {
		int tLevel = 0;
		if (data == 13) {
			tLevel = 3;
		} else if (data == 14) {
			tLevel = 2;
		} else if (data == 15) {
			tLevel = 1;
		}
		return tLevel;
	}

	private String dealAirTemp(int data) {
		String strTemp = "_._";
		if (data == 0x00) {
			strTemp = "LO";
		} else if (data == 0x1E) {
			strTemp = "HI";
		} else if (data == 0x1D) {
			strTemp = 16 + getStr(R.string.Centigrade);
		} else if (data == 0x1F) {
			strTemp = 16.5f + getStr(R.string.Centigrade);
		} else if (data == 0x20) {
			strTemp = 15 + getStr(R.string.Centigrade);
		} else if (data == 0x21) {
			strTemp = 15.5f + getStr(R.string.Centigrade);
		} else if (data == 0x22) {
			strTemp = 31 + getStr(R.string.Centigrade);
		} else if (data == 0x23) {
			strTemp = 31.5f + getStr(R.string.Centigrade);
		} else if (data == 0x24) {
			strTemp = 32 + getStr(R.string.Centigrade);
		} else if (data >= 0x01 && data <= 0x1C) {
			strTemp = (17 + (data - 1) * 0.5f) + getStr(R.string.Centigrade);
		}
		return strTemp;
	}

	private int dealWindMode(int data) {
		switch (data) {
			case 0x01:
				return MyContants.WM_AUTO;
			case 0x02:
//                return MyContants.WM_UP;
			case 0x3:
				return MyContants.WM_DOWN;
			case 0x04:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x05:
				return MyContants.WM_PARALLEL;
			case 0x06:
				return MyContants.WM_UP_PARALLEL;
			case 0x07:
				return MyContants.WM_UP;
			case 0x08:
				return MyContants.WM_UP_DOWN;
			case 0x09:
				return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return 0;
	}

	private void readHasSetting(byte[] pData, int size) {

		if (pData[2] == 0x00) {
			item_8200.setVisible(Util.getData(pData[3], 0) == 1);
			item_8201.setVisible(Util.getData(pData[3], 1) == 1);
			item_8206.setVisible(Util.getData(pData[3], 2) == 1);
			item_8204.setVisible(Util.getData(pData[3], 3) == 1);
			item_8203.setVisible(Util.getData(pData[3], 4) == 1);
			item_8202.setVisible(Util.getData(pData[3], 5) == 1);
			item_8205.setVisible(Util.getData(pData[3], 6) == 1);
		}
		if (pData[2] == 0x01) {
			item_8316.setVisible(Util.getData(pData[3], 1) == 1);
		}
		if (pData[2] == 0x02) {
			item_8309.setVisible(Util.getData(pData[3], 0) == 1);
			item_830E.setVisible(Util.getData(pData[3], 1) == 1);
			item_8314.setVisible(Util.getData(pData[3], 3) == 1);
			item_8313.setVisible(Util.getData(pData[3], 4) == 1);
			item_8312.setVisible(Util.getData(pData[3], 5) == 1);
			item_8318.setVisible(Util.getData(pData[3], 6) == 1);
		}
		if (pData[2] == 0x03) {
			item_8300.setVisible(Util.getData(pData[3], 0) == 1);
			item_8301.setVisible(Util.getData(pData[3], 1) == 1);
		}
		if (pData[2] == 0x04) {
			item_8302.setVisible(Util.getData(pData[3], 0) == 1);
			item_8304.setVisible(Util.getData(pData[3], 1) == 1);
			item_8303.setVisible(Util.getData(pData[3], 2) == 1);
			item_8305.setVisible(Util.getData(pData[3], 3) == 1);
		}
		if (pData[2] == 0x05) {
			item_8306.setVisible(Util.getData(pData[3], 0) == 1);
			item_8307.setVisible(Util.getData(pData[3], 1) == 1);
			item_8308.setVisible(Util.getData(pData[3], 2) == 1);
			item_830F.setVisible(Util.getData(pData[3], 3) == 1);
			item_830C.setVisible(Util.getData(pData[3],4) == 1);
			item_830D.setVisible(Util.getData(pData[3],5) == 1);
			item_8317.setVisible(Util.getData(pData[3],6) == 1);
		}
		initSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void readAirControlInfo(byte[] pData, int size) {

		item_8204.setItemIndex(Util.getData(pData[2], 0));
		item_8203.setItemIndex(Util.getData(pData[2], 1));
		item_8202.setItemIndex(Util.getData(pData[2], 2, 3));
		item_8201.setItemIndex(Util.getData(pData[2], 4, 5));
		item_8200.setItemIndex(Util.getData(pData[2], 6, 7));
		item_8206.setItemIndex(Util.getData(pData[3], 0, 1));
		item_8205.setItemIndex(Util.getData(pData[3], 3));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void readCarSettintInfo(byte[] pData, int size) {
		item_8305.setItemIndex(Util.getData(pData[2], 0));
		item_8304.setItemIndex(Util.getData(pData[2], 1, 2));
		item_8303.setItemIndex(Util.getData(pData[2], 3));
		item_8302.setItemIndex(Util.getData(pData[2], 4));
		item_8301.setItemIndex(Util.getData(pData[2], 5, 6));
		item_8300.setItemIndex(Util.getData(pData[2], 7));
		item_8309.setItemIndex(Util.getData(pData[3], 3));
		item_8308.setItemIndex(Util.getData(pData[3], 4));
		item_8307.setItemIndex(Util.getData(pData[3], 5,6));
		item_8306.setItemIndex(Util.getData(pData[3], 7));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void readCarSetting2(byte[] pData, int size) {

		item_8317.setItemIndex(Util.getData(pData[2], 0, 1));
		item_8316.setItemIndex(Util.getData(pData[2], 2));
		item_8318.setItemIndex(Util.getData(pData[2], 3));
		item_830F.setItemIndex(Util.getData(pData[2], 4));
		item_830E.setItemIndex(Util.getData(pData[2], 5));
		item_830D.setItemIndex(Util.getData(pData[2], 6));
		item_830C.setItemIndex(Util.getData(pData[2], 7));

		item_8315.setItemIndex(Util.getData(pData[3], 2));
		item_8314.setItemIndex(Util.getData(pData[3], 3));
		item_8313.setItemIndex(Util.getData(pData[3], 4));
		item_8312.setItemIndex(Util.getData(pData[3], 5));
		item_8311.setItemIndex(Util.getData(pData[3], 6));
		item_8310.setItemIndex(Util.getData(pData[3], 7));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	ICarInfoItem itemOBSpeedInfo = new CarInfoItem();
	private void read0BSpeedInfo(byte[] pData, int size) {
		itemOBSpeedInfo.setTitle(getStr(R.string.djgm_0bspeed));
		itemOBSpeedInfo.setValue( (Util.get2byteToInt(pData[2],pData[3]) / 16) + " km/h");
		if(!myCarInfoList.contains(itemOBSpeedInfo)){
			myCarInfoList.add(itemOBSpeedInfo);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	private void readRearRadarInfo(byte[] pData, int size) {

		if (mRadarOpen == 0) {
			mRadarVedioView.mRearLeft = 8;
			mRadarVedioView.mRearMidLeft = 8;
			mRadarVedioView.mRearMidRight = 8;
			mRadarVedioView.mRearRight = 8;
		} else {
			mRadarVedioView.mRearLeft = calRadarBar(pData[2] & 0xff);
			if (mRadarVedioView.mRearLeft < 0 || mRadarVedioView.mRearLeft > 8) {
				mRadarVedioView.mRearLeft = 8;
			}
			mRadarVedioView.mRearMidLeft = calRadarBar(pData[3] & 0xff);
			if (mRadarVedioView.mRearMidLeft < 0 || mRadarVedioView.mRearMidLeft > 8) {
				mRadarVedioView.mRearMidLeft = 8;
			}
			mRadarVedioView.mRearMidRight = calRadarBar(pData[4] & 0xff);
			if (mRadarVedioView.mRearMidRight < 0 || mRadarVedioView.mRearMidRight > 8) {
				mRadarVedioView.mRearMidRight = 8;
			}
			mRadarVedioView.mRearRight = calRadarBar(pData[5] & 0xff);
			if (mRadarVedioView.mRearRight < 0 || mRadarVedioView.mRearRight > 8) {
				mRadarVedioView.mRearRight = 8;
			}
		}
		mRadarVedioView.mRearLeft_backup = mRadarVedioView.mRearLeft;
		mRadarVedioView.mRearMidLeft_backup = mRadarVedioView.mRearMidLeft;
		mRadarVedioView.mRearMidRight_backup = mRadarVedioView.mRearMidRight;
		mRadarVedioView.mRearRight_backup = mRadarVedioView.mRearRight;

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshWithoutTimeout();
		}
	}

	private void readFrontRadarInfo(byte[] pData, int size) {

		if (mRadarOpen == 0) {
			mRadarVedioView.mFrontLeft = 8;
			mRadarVedioView.mFrontMidLeft = 8;
			mRadarVedioView.mFrontMidRight = 8;
			mRadarVedioView.mFrontRight = 8;
		} else {
			mRadarVedioView.mFrontLeft = calRadarBar(pData[2] & 0xff);
			if (mRadarVedioView.mFrontLeft < 0 || mRadarVedioView.mFrontLeft > 8) {
				mRadarVedioView.mFrontLeft = 8;
			}
			mRadarVedioView.mFrontMidLeft = calRadarBar(pData[3] & 0xff);
			if (mRadarVedioView.mFrontMidLeft < 0 || mRadarVedioView.mFrontMidLeft > 8) {
				mRadarVedioView.mFrontMidLeft = 8;
			}
			mRadarVedioView.mFrontMidRight = calRadarBar(pData[4] & 0xff);
			if (mRadarVedioView.mFrontMidRight < 0 || mRadarVedioView.mFrontMidRight > 8) {
				mRadarVedioView.mFrontMidRight = 8;
			}
			mRadarVedioView.mFrontRight = calRadarBar(pData[5] & 0xff);
			if (mRadarVedioView.mFrontRight < 0 || mRadarVedioView.mFrontRight > 8) {
				mRadarVedioView.mFrontRight = 8;
			}
		}
		mRadarVedioView.mFrontLeft_backup = mRadarVedioView.mFrontLeft;
		mRadarVedioView.mFrontMidLeft_backup = mRadarVedioView.mFrontMidLeft;
		mRadarVedioView.mFrontMidRight_backup = mRadarVedioView.mFrontMidRight;
		mRadarVedioView.mRearRight_backup = mRadarVedioView.mFrontRight;

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshWithoutTimeout();
		}
	}

	private int calRadarBar(int data) {
		int result = 8;
		switch (data) {
			case 1:
				result = 7;
				break;
			case 2:
				result = 6;
				break;
			case 3:
				result = 5;
				break;
			case 4:
				result = 4;
				break;
			case 5:
				result = 3;
				break;
			case 6:
				result = 2;
				break;
			case 7:
				result = 1;
				break;
			default:
				result = 8;
		}
		return result;
	}


	private int mPreCarDoor = -1;

	private void readDoorInfo(byte[] pData, int size) {

		/*
		mCanbusData.hasElectricDoor = Util.getData(pData[2], 2);
		mCanbusData.mElectricDoor = Util.getData(pData[2], 1);
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
		*/

		if (mPreCarDoor != (Util.getData(pData[2], 3, 7) + Util.getData(pData[3], 7))) {
			mPreCarDoor = (Util.getData(pData[2], 3, 7) + Util.getData(pData[3], 7));
			//门状态
			mDoorView.mFront = Util.getData(pData[3], 7);
			mDoorView.mRear = Util.getData(pData[2], 3);
			mDoorView.mFrontLeft = Util.getData(pData[2], 6);
			mDoorView.mFrontRight = Util.getData(pData[2], 7);
			mDoorView.mRearLeft = Util.getData(pData[2], 4);
			mDoorView.mRearRight = Util.getData(pData[2], 5);

			int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
					+ mDoorView.mFrontLeft + mDoorView.mFrontRight
					+ mDoorView.mRearLeft + mDoorView.mRearRight;
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				mDoorView.RefreshWithoutTimeout();
			}
		}
	}

	private void readAngleInf(byte[] pData, int size) {
		char eps = (char) 0;
		int direction;
		int tmpdata = 0;
		if (Util.getData(pData[3], 7) == 1) {
			direction = -1;//right
			tmpdata = 65536 - Util.get2byteToInt(pData[3], pData[2]);
		} else {
			direction = 1;//left
			tmpdata = Util.get2byteToInt(pData[3], pData[2]);
		}

		eps = (char) (tmpdata / 144);
		if (eps > 54) {
			eps = 54;
		}
		if (CanRadarVedioWindow.getInst() != null) {
			Log.e("XYG", "angle direction is " + direction + "  eps is " + (float) eps);
			CanRadarVedioWindow.getInst().UpdateBackCarView(direction, eps);
		}
	}

	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}

	ICarInfoItem itemBateryVolt = new CarInfoItem();
	ICarInfoItem itemWindowLeftRear = new CarInfoItem();
	ICarInfoItem itemWindowRightRear = new CarInfoItem();
	ICarInfoItem itemWindowLeftFront = new CarInfoItem();
	ICarInfoItem itemWindowRightFront = new CarInfoItem();
	ICarInfoItem itemLeftLight = new CarInfoItem();
	ICarInfoItem itemRightLight = new CarInfoItem();
	ICarInfoItem itemTotalTrip = new CarInfoItem();
	private int old_outdoor_data = 0;
	private void readCarInfo1(byte[] pData, int size) {

		itemBateryVolt.setTitle(getStr(R.string.djgm_battery_volt));
		itemBateryVolt.setValue( (pData[3] & 0xFF) / 10.0f + "V");
		if(!myCarInfoList.contains(itemBateryVolt)){
			myCarInfoList.add(itemBateryVolt);
		}

		itemWindowLeftRear.setTitle(getStr(R.string.djgm_window_lr));
		itemWindowLeftRear.setValue( makeResult(Util.getData(pData[2], 4)));
		if(!myCarInfoList.contains(itemWindowLeftRear)){
			myCarInfoList.add(itemWindowLeftRear);
		}

		itemWindowRightRear.setTitle(getStr(R.string.djgm_window_rr));
		itemWindowRightRear.setValue( makeResult(Util.getData(pData[2], 5)));
		if(!myCarInfoList.contains(itemWindowRightRear)){
			myCarInfoList.add(itemWindowRightRear);
		}

		itemWindowLeftFront.setTitle(getStr(R.string.djgm_window_lf));
		itemWindowLeftFront.setValue( makeResult(Util.getData(pData[2], 6)));
		if(!myCarInfoList.contains(itemWindowLeftFront)){
			myCarInfoList.add(itemWindowLeftFront);
		}

		itemWindowRightFront.setTitle(getStr(R.string.djgm_window_rf));
		itemWindowRightFront.setValue( makeResult(Util.getData(pData[2], 7)));
		if(!myCarInfoList.contains(itemWindowRightFront)){
			myCarInfoList.add(itemWindowRightFront);
		}

		byte data0 = pData[4];
		if (data0 != old_outdoor_data) {
			int outdoorData = data0 & 0xFF;
			if (Util.getData(pData[4], 7) == 1) {
				mCanbusData.outdoortemp = "-" +  ( 256 - (pData[4] & 0xff) )
						+ CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
			} else {
				mCanbusData.outdoortemp = Util.getData(pData[4], 0, 6)
						+ CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
			}
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			old_outdoor_data = data0;
		}

		itemRightLight.setTitle(getStr(R.string.right_light));
		itemRightLight.setValue(makeResult(Util.getData(pData[5], 6)));
		if(!myCarInfoList.contains(itemRightLight)){
			myCarInfoList.add(itemRightLight);
		}

		itemLeftLight.setTitle(getStr(R.string.right_light));
		itemLeftLight.setValue(makeResult(Util.getData(pData[5], 7)));
		if(!myCarInfoList.contains(itemLeftLight)){
			myCarInfoList.add(itemLeftLight);
		}

		itemTotalTrip.setTitle(getStr(R.string.djgm_total_trip));
		itemTotalTrip.setValue(Util.get4byteToInt(pData[6], pData[7], pData[8], pData[9]) + " km");
		if(!myCarInfoList.contains(itemTotalTrip)){
			myCarInfoList.add(itemTotalTrip);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	private String makeResult (int data){
		String result = "OFF";
		if(data == 1) result = "ON";
		return result;
	}

	ICarInfoItem itemRotation = new CarInfoItem();
	ICarInfoItem itemInstantOil = new CarInfoItem();
	ICarInfoItem itemParkInfo = new CarInfoItem();
	private void readCarInfo2(byte[] pData, int size) {

		itemRotation.setTitle(getStr(R.string.djgm_rotation));
		itemRotation.setValue(Util.get2byteToInt(pData[2], pData[3]) + "");
		if(!myCarInfoList.contains(itemRotation)){
			myCarInfoList.add(itemRotation);
		}

		itemInstantOil.setTitle(getStr(R.string.djgm_instant_oil));
		itemInstantOil.setValue(String.format("%.1f",Util.get2byteToInt(pData[4], pData[5])/10f));
		if(!myCarInfoList.contains(itemInstantOil)){
			myCarInfoList.add(itemInstantOil);
		}

		itemParkInfo.setTitle(getStr(R.string.djgm_park_info));
		itemParkInfo.setValue( (pData[6] & 0xFF) + "%");
		if(!myCarInfoList.contains(itemParkInfo)){
			myCarInfoList.add(itemParkInfo);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	private void ReadTpmsInfo(byte[] pData, int size) {
		tpmsList.clear();
		front_left_tpms.setPressureStr(Util.get2byteToInt(pData[2], pData[3]) + "");
		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		tpmsList.add(front_left_tpms);
		front_right_tpms.setPressureStr(Util.get2byteToInt(pData[4], pData[5]) + "");
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		tpmsList.add(front_right_tpms);
		rear_left_tpms.setPressureStr(Util.get2byteToInt(pData[6], pData[7]) + "");
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		tpmsList.add(rear_left_tpms);
		rear_right_tpms.setPressureStr(Util.get2byteToInt(pData[8], pData[9]) + "");
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		tpmsList.add(rear_right_tpms);

		bk_tpms.setPressureStr("_._");
		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
		tpmsList.add(bk_tpms);

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadTpmsWarnInfo(byte[] pData, int size) {
		if (tpmsList.size() < 5) {
			return;
		}
		try {
			dealTpmsWarn(pData[12], MyContants.TYRE_FRONT_LEFT);
			dealTpmsWarn(pData[13], MyContants.TYRE_FRONT_RIGHT);
			dealTpmsWarn(pData[14], MyContants.TYRE_REAR_LEFT);
			dealTpmsWarn(pData[15], MyContants.TYRE_REAR_RIGHT);
		} catch (Exception e) {
			Log.i(TAG, "ReadTpmsWarnInfo tpms err " + e.getMessage());
		}
	}

	private void dealTpmsWarn(byte warn, int index) {
		String msg = "";
		if (Util.getData(warn, 0, 0) == 0x01) {
			msg = msg + getStr(R.string.djgm_warn_high) + '\n';
		}
		if (Util.getData(warn, 1, 1) == 0x01) {
			msg = msg + getStr(R.string.djgm_warn_low) + '\n';
		}
		if (Util.getData(warn, 2, 2) == 0x01) {
			msg = msg + getStr(R.string.djgm_warn_check) + '\n';
		}
		tpmsList.get(index).setTyrePressMsg(msg);
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}

	@Override
	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}

	private void readTPMS(byte[] pData, int size) {
		mCanbusData.mTPMS_LF = Util.get2byteToInt(pData[2], pData[3]);
		mCanbusData.mTPMS_RF = Util.get2byteToInt(pData[4], pData[5]);
		mCanbusData.mTPMS_LR = Util.get2byteToInt(pData[6], pData[7]);
		mCanbusData.mTPMS_RR = Util.get2byteToInt(pData[8], pData[9]);

		mCanbusData.mWarnLF_high = Util.getData(pData[12], 0);
		mCanbusData.mWarnLF_low = Util.getData(pData[12], 1);
		mCanbusData.mWarnLF_check = Util.getData(pData[12], 2);

		mCanbusData.mWarnRF_high = Util.getData(pData[13], 0);
		mCanbusData.mWarnRF_low = Util.getData(pData[13], 1);
		mCanbusData.mWarnRF_check = Util.getData(pData[13], 2);

		mCanbusData.mWarnLR_high = Util.getData(pData[14], 0);
		mCanbusData.mWarnLR_low = Util.getData(pData[14], 1);
		mCanbusData.mWarnLR_check = Util.getData(pData[14], 2);

		mCanbusData.mWarnRR_high = Util.getData(pData[15], 0);
		mCanbusData.mWarnRR_low = Util.getData(pData[15], 1);
		mCanbusData.mWarnRR_check = Util.getData(pData[15], 2);

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, 0);
	}

	ICarInfoItem itemArea = new CarInfoItem();
	ICarInfoItem itemState = new CarInfoItem();
	ICarInfoItem itemNeedleAngle = new CarInfoItem();
	private void readNeedleInfo(byte[] pData, int size) {

		itemArea.setTitle(getStr(R.string.djgm_compass_area));
		itemArea.setValue("" + Util.getData(pData[2], 0, 3));
		if(!myCarInfoList.contains(itemArea)){
			myCarInfoList.add(itemArea);
		}

		itemState.setTitle(getStr(R.string.djgm_compass_state));
		if(Util.getData(pData[2], 7) == 1) {
			itemState.setValue(getStr(R.string.djgm_compass_idle));
		}else {
			itemState.setValue(getStr(R.string.djgm_compass_checkingh));
		}
		if(!myCarInfoList.contains(itemState)){
			myCarInfoList.add(itemState);
		}

		mCanbusData.mNeedleAngle = (pData[3] * 3) / 2;
		itemNeedleAngle.setTitle(getStr(R.string.djgm_compass_angle));
		itemNeedleAngle.setValue("" + mCanbusData.mNeedleAngle);
		if(!myCarInfoList.contains(itemNeedleAngle)){
			myCarInfoList.add(itemNeedleAngle);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	ICarInfoItem item65Speed = new CarInfoItem();
	ICarInfoItem item65Rotation = new CarInfoItem();
	private void readSpeedRotation(byte[] pData, int size) {
		mCanbusData.m65Rotation = Util.get2byteToInt(pData[2], pData[3]);
		item65Rotation.setTitle(getStr(R.string.djgm_65rotation));
		item65Rotation.setValue(mCanbusData.m65Rotation + "");
		if( !myCarInfoList.contains(item65Rotation)){
			myCarInfoList.add(item65Rotation);
		}

		item65Speed.setTitle(getStr(R.string.djgm_65speed));
		item65Speed.setValue( Util.get2byteToInt(pData[4], pData[5]) + "");
		if( !myCarInfoList.contains(item65Speed)){
			myCarInfoList.add(item65Speed);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	private void readCarInfo3(byte[] pData, int size) {
		if ((pData[2] & 0xFF) == 0x77) {
			item_8377.setItemIndex(pData[3] & 0xff);
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private int isStop = 0;

	private void readOnStarTel(byte[] pData, int size) {
		mCanbusData.mOnStarTelNum = "";
		isStop = 0;
		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[2], 4, 7));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}
		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[2], 0, 3));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}

		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[3], 4, 7));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}
		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[3], 0, 3));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}

		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[4], 4, 7));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}
		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[4], 0, 3));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}

		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[5], 4, 7));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}
		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[5], 0, 3));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}

		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[6], 4, 7));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}
		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[6], 0, 3));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}

		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[7], 4, 7));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}
		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[7], 0, 3));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}

		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[8], 4, 7));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}
		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[8], 0, 3));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}

		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[9], 4, 7));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}
		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[9], 0, 3));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}

		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[10], 4, 7));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}
		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[10], 0, 3));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}

		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[11], 4, 7));
		if (isStop == 1) {
			mCanbusData.setRefreshType(CanBaseData.CanOnStar);
			NotifyUI(mCanbusData, 0);
			return;
		}
		mCanbusData.mOnStarTelNum += getTelNum(Util.getData(pData[11], 0, 3));
		mCanbusData.setRefreshType(CanBaseData.CanOnStar);
		NotifyUI(mCanbusData, 0);

	}

	private String getTelNum(int data) {
		String result = "";
		if (data == 15) {
			isStop = 1;
		} else if (data == 11) {
			result += "#";
		} else if (data == 10) {
			result += "*";
		} else {
			result += data;
		}

		return result;
	}


	private void readOnStarState(byte[] pData, int size) {
		mCanbusData.mOnStarState = pData[2] & 0xFF;

		mCanbusData.setRefreshType(CanBaseData.CanOnStar);
		NotifyUI(mCanbusData, 0);
	}

	final byte[] mBackData = {(byte) 0x90, (byte) 0x01, (byte) 0x26};
	Timer timer = null;

	@Override
	public void beforeBack() {
		// TODO Auto-generated method stub
		super.beforeBack();
		mHandler.post(new Runnable() {

			@Override
			public void run() {
				// TODO Auto-generated method stub
				timer = new Timer();
				timer.schedule(new TimerTask() {
					@Override
					public void run() {
						sendCmdToCan(mBackData, mBackData.length);
					}
				}, 0, 200);
			}
		});

	}

	@Override
	public void afterBack() {
		// TODO Auto-generated method stub
		super.afterBack();
		mHandler.post(new Runnable() {

			@Override
			public void run() {
				// TODO Auto-generated method stub
				if (timer != null) {
					timer.cancel();
					timer = null;
				}
			}
		});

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

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		switch (v.getId()) {
			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020101");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020100");
				}
				break;
			case R.id.air_set_dual:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020201");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020200");
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020301");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020300");
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020401");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020400");
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020501");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020500");
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020601");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020600");
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020701");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020700");
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020801");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020800");
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020901");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020900");
				}
				break;
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020A01");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020A00");
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020C01");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020C00");
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020D01");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020D00");
				}
				break;
			case R.id.air_set_right_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020E01");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020E00");
				}
				break;
			case R.id.air_set_right_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71020F01");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71020F00");
				}
				break;
			case R.id.air_set_mode_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71021001");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71021000");
				}
				break;
			case R.id.air_set_mode_sub:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71021101");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71021100");
				}
				break;
			case R.id.air_set_wind_pall_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71021201");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71021200");
				}
				break;
			case R.id.air_set_wind_up_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71021301");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71021300");
				}
				break;
			case R.id.air_set_wind_up:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71022101");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71022100");
				}
				break;
			case R.id.air_set_wind_palle:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71022201");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71022200");
				}
				break;
			case R.id.air_set_wind_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71022301");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71022300");
				}
				break;
			case R.id.air_set_left_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71022401");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71022400");
				}
				break;
			case R.id.air_set_right_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71022501");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71022500");
				}
				break;
			case R.id.air_set_left_chair_wind:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71022601");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71022600");
				}
				break;
			case R.id.air_set_right_chair_wind:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("71022701");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("71022700");
				}
				break;

		}

		return super.callBackOnTouch(v, event);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		} else if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		} else if (imageID == R.drawable.can_tpms) {
			canActivity.switchFragment(TpmsFragment.class.getName());
		} else if (imageID == R.drawable.can_air_set) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		} else if (imageID == R.drawable.can_onstar) {
			canActivity.switchFragment(DogenGMOnStarFrag.class.getName());
		} else if( imageID == R.drawable.can_dvr){
			mRadarVedioView.SetRadarDisplay(2, true);
			handleRightVideo(true);
			showRadarPage(1);
			is_dvr=true;
		} else if(imageID == R.drawable.can_car_pc){
			canActivity.switchFragment(VirtualButtonFragment.class.getName());
		}
	}

	@Override
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
		}
	}
}
