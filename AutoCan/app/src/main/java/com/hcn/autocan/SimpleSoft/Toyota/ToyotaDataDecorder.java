package com.hcn.autocan.SimpleSoft.Toyota;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import android.content.Context;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanAirWindow;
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
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

//20200430补：欣朴软件_丰田系列（TY-SS-02&04&05&06&07）_串口通信协议_V1.30.001
public class ToyotaDataDecorder extends CanDataBaseDecorder {

	private final String TAG = "Toyota";

	CanbusData_Toyota mCanbusData = null;
	int[][] ToyotaMenuItemData = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_power_n, R.string.main_power },
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_kmrodb, R.string.main_carinfo },
			{R.drawable.can_air, R.string.main_carAir},};

	int[][] FullMenu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_power_n, R.string.main_power },
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_kmrodb, R.string.main_carinfo },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{R.drawable.can_air, R.string.main_carAir},
	};
	int[] AIR_VISIBLE={
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
//			R.id.air_set_wind_auto,
			R.id.air_set_eco,
			R.id.air_set_rear,
			R.id.air_set_wind_mode_rear,
	};

	int[] AIR_INVISIBLE={
			R.id.air_set_ac_max,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_dual_rear,
			R.id.air_set_ac_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_back_heat_rear
	};

	private boolean curMute = false;
	ARadarOnClick mRadarOnClick = null;

	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private IAir air_obj;
	private IAir air_obj_rear;
	public ToyotaDataDecorder(Context mContext) {
		super(mContext);
		air_obj=new AIR();
		air_obj_rear = new AIR();
		air_obj.setVisibleID(AIR_VISIBLE);
		air_obj.setInvisibleID(AIR_INVISIBLE);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
				air_obj_rear);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, true);
		if(AutoCanBusType.eCBT_XP_TOYOTA == CanApp.getCanBusType()) {
			mRadarOnClick = new ARadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
			mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {

				@Override
				public void OnTouch(View v, MotionEvent event) {
					switch (event.getAction()) {
						case MotionEvent.ACTION_DOWN:
							layout_360_ctrl =
									(LinearLayout) mRadarVedioView.getLayout().findViewById(
											R.id.layout_360_ctrl);
							layout_360_ctrl.setVisibility(View.GONE);
							layout_360_ctrl = null;
							imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
									R.id.camera_change);
							imgv.setVisibility(View.GONE);
							ImageButton camera_close =
									(ImageButton) mRadarVedioView.getLayout().findViewById(
											R.id.camera_close);
							camera_close.setVisibility(View.VISIBLE);
							int p_x=(int)event.getX();
							int p_y=(int)event.getY();
							p_y=(int)(p_y*2.13f);

							byte cmdArr[] = new byte[7];
							cmdArr[0]=(byte)0x85;
							cmdArr[1]=0x05;

							cmdArr[2]=(byte)((p_x>>8)&0xff);
							cmdArr[3]=(byte)(p_x&0xff);

							cmdArr[4]=(byte)((p_y>>8)&0xff);
							cmdArr[5]=(byte)(p_y&0xff);

							sendCmdToCan(cmdArr,cmdArr.length);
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
		mCanbusData = (CanbusData_Toyota) getCanbusData();
		mCanbusData.RefreshType = CanBaseData.CanUINoneType;
		ConnectCanBox(true);

		initSetting();
	}

	//设置
	ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();
	ArrayList<ISettingItem> settingList=new ArrayList<ISettingItem>();
	IMenuItem menuSetting =new MenuItem();
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	private ISettingItem item8300 = new SettingItem();
	private ISettingItem item8301 = new SettingItem();
	private ISettingItem item8302 = new SettingItem();
	private ISettingItem item8303 = new SettingItem();
	private ISettingItem item8304 = new SettingItem();
	private ISettingItem item8305 = new SettingItem();
	private ISettingItem item8306 = new SettingItem();
	private ISettingItem item8307 = new SettingItem();
	private ISettingItem item830C = new SettingItem();
	private ISettingItem item830D = new SettingItem();
	private ISettingItem item830E = new SettingItem();
	private ISettingItem item830F = new SettingItem();
	private ISettingItem item8310 = new SettingItem();
	private ISettingItem item8311 = new SettingItem();
	private ISettingItem item8312 = new SettingItem();
	private ISettingItem item8313 = new SettingItem();
	private ISettingItem item8314 = new SettingItem();
	private ISettingItem item8315 = new SettingItem();
	private ISettingItem item8316 = new SettingItem();
	private ISettingItem item8317 = new SettingItem();
	private ISettingItem item8318 = new SettingItem();
	private ISettingItem item8319 = new SettingItem();
	private ISettingItem item831A = new SettingItem();
	private ISettingItem item831B = new SettingItem();
	private ISettingItem item8322 = new SettingItem();
	private ISettingItem item8323 = new SettingItem();
	private ISettingItem item8324 = new SettingItem();
	private ISettingItem item8325 = new SettingItem();
	private ISettingItem item8326 = new SettingItem();
	private ISettingItem item8327 = new SettingItem();
	private ISettingItem item8328 = new SettingItem();
	private ISettingItem item832B = new SettingItem();
	private ISettingItem item832C = new SettingItem();

	private void initSetting(){
		item8300.setItemTitle(getStr(R.string.E_Auto_Speed));
		String[][] str8300 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020000", "83020001"}
		};
		item8300.setItemDialogStr(str8300);

		item8301.setItemTitle(getStr(R.string.E_Auto_From_P));
		String[][] str8301 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020100", "83020101"}
		};
		item8301.setItemDialogStr(str8301);

		item8302.setItemTitle(getStr(R.string.E_Auto_To_P));
		String[][] str8302 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020200", "83020201"}
		};
		item8302.setItemDialogStr(str8302);

		item8303.setItemTitle(getStr(R.string.E_Remote_2_Press_Unlock));
		String[][] str8303 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020300", "83020301"}
		};
		item8303.setItemDialogStr(str8303);

		item8304.setItemTitle(getStr(R.string.E_Auto_Daytime_Lights));
		String[][] str8304 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020400", "83020401"}
		};
		item8304.setItemDialogStr(str8304);

		item8305.setItemTitle(getStr(R.string.E_Lock_Unlock_Feedback_By_l));
		String[][] str8305 ={
				{"0", "1", "2", "3", "4", "5", "6", "7"},
				{"83020500", "83020501","83020502", "83020503",
						"83020504", "83020505","83020506", "83020507",}
		};
		item8305.setItemDialogStr(str8305);

		item8306.setItemTitle(getStr(R.string.E_HeadLamps_on));
		String[][] str8306 ={
				{"0","1","2","3","4"},
				{"83020600", "83020601","83020602","83020603","83020604"}
		};
		item8306.setItemDialogStr(str8306);

		item8307.setItemTitle(getStr(R.string.E_HeadLamps_Auto_off));
		String[][] str8307 ={
				{getStr(R.string.close), "30s", "60s", "90s"},
				{"83020700", "83020701","83020702","83020703"}
		};
		item8307.setItemDialogStr(str8307);

		item830C.setItemTitle(getStr(R.string.E_Light_Open_Close_Time));
		String[][] str830C ={
				{getStr(R.string.close), getStr(R.string.Peugeot_7seconds),
						getStr(R.string.Peugeot_15seconds), getStr(R.string.Peugeot_30seconds)},
				{"83020C00", "83020C01","83020C02","83020C03"}
		};
		item830C.setItemDialogStr(str830C);

		item830D.setItemTitle(getStr(R.string.E_Key_2_Press_Unlock));
		String[][] str830D ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020D00", "83020D01"}
		};
		item830D.setItemDialogStr(str830D);

		item830E.setItemTitle(getStr(R.string.E_Open_Door_main));
		String[][] str830E ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020E00", "83020E01"}
		};
		item830E.setItemDialogStr(str830E);

		item830F.setItemTitle(getStr(R.string.E_Open_Door_Auto));
		String[][] str830F ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020F00", "83020F01"}
		};
		item830F.setItemDialogStr(str830F);

		item8310.setItemTitle(getStr(R.string.E_Lock_And_One_Start));
		String[][] str8310 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83021000", "83021001"}
		};
		item8310.setItemDialogStr(str8310);

		item8311.setItemTitle(getStr(R.string.hw_toyota_Lock_Emergency_Lights_On));
		String[][] str8311 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83021100", "83021101"}
		};
		item8311.setItemDialogStr(str8311);

		item8312.setItemTitle(getStr(R.string.E_Air_Auto));
		String[][] str8312 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83021200", "83021201"}
		};
		item8312.setItemDialogStr(str8312);

		item8313.setItemTitle(getStr(R.string.str_air_switching_auto));
		String[][] str8313 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83021300", "83021301"}
		};
		item8313.setItemDialogStr(str8313);

		item8314.setItemTitle(getStr(R.string.E_AutoRelock));
		String[][] str8314 ={
				{getStr(R.string.OFF), getStr(R.string.Peugeot_30seconds), getStr(R.string.GM1Min), getStr(R.string.GM2Min)},
				{"83021400", "83021401","83021402", "83021403"}
		};
		item8314.setItemDialogStr(str8314);

		item8315.setItemTitle(getStr(R.string.ParkAssistVol));
		String[][] str8315 ={
				{ "1","2","3","4","5"},
				{"83021501", "83021502","83021503", "83021504", "83021505"}
		};
		item8315.setItemDialogStr(str8315);

		item8316.setItemTitle(getStr(R.string.ParkAssistSwitch));
		String[][] str8316 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83021600", "83021601",}
		};
		item8316.setItemDialogStr(str8316);

		item8317.setItemTitle(getStr(R.string.RadarDistance));
		String[][] str8317 ={
				{getStr(R.string.near), getStr(R.string.far)},
				{"83021700", "83021701",}
		};
		item8317.setItemDialogStr(str8317);

		item8318.setItemTitle(getStr(R.string.DisplayColor));
		String[][] str8318 ={
				{getStr(R.string.ClearBlue), getStr(R.string.ClearTurquoise),
					getStr(R.string.DeepOrange),getStr(R.string.RadiantOrange)},
				{"83021800", "83021801", "83021802", "83021803"}
		};
		item8318.setItemDialogStr(str8318);

		item8319.setItemTitle(getStr(R.string.Peugeot_OilUnit));
		String[][] str8319 ={
				{ getStr(R.string.kmL), getStr(R.string.L100km), getStr(R.string.mpgUS), getStr(R.string.mpgUK)},
				{"83021900", "83021901","83021902", "83021903",}
		};
		item8319.setItemDialogStr(str8319);

		item831A.setItemTitle(getStr(R.string.ParkAssistSwitch));
		String[][] str831A ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83021A00", "83021A01",}
		};
		item831A.setItemDialogStr(str831A);

		item831B.setItemTitle(getStr(R.string.str_front_radar_sensitivity));
		String[][] str831B ={
				{getStr(R.string.near), getStr(R.string.far)},
				{"83021A00", "83021A01",}
		};
		item831B.setItemDialogStr(str831B);

		item8322.setItemTitle(getStr(R.string.E_ReverseAngleSwitching));
		String[][] str8322 ={
				{  getStr(R.string.kmrRevesinglin2), getStr(R.string.kmrRevesinglin1), getStr(R.string.kmrRevesinglin3)},
				{"83022200", "83022201", "83022202"}
		};
		item8322.setItemDialogStr(str8322);

		item8323.setItemTitle(getStr(R.string.E_AUTOTrunk));
		String[][] str8323 ={
				{ getStr(R.string.minute_oil_1), getStr(R.string.minute_oil_2), getStr(R.string.minute_oil_3), getStr(R.string.minute_oil_4), getStr(R.string.minute_oil_5)},
				{"83022300", "83022301", "83022302", "83022303", "83022304"}
		};
		item8323.setItemDialogStr(str8323);

		item8324.setItemTitle(getStr(R.string.str_language_settings));
		String[][] str8324 ={
				{ getStr(R.string.HDF1_CN), getStr(R.string.HDF1_EN),getStr(R.string.america), getStr(R.string.hw_gm_private_lang_sp),
						getStr(R.string.hw_gm_private_lang_fr), getStr(R.string.hw_gm_private_lang_ger),
						getStr(R.string.hw_gm_private_lang_tur),getStr(R.string.england),getStr(R.string.str_russian)},
				{"83022400", "83022401", "83022402","83022403", "83022304", "83022306","83022307","83022308","83022309",}
		};
		item8324.setItemDialogStr(str8324);

		item8325.setItemTitle(getStr(R.string.WirelessLockWhenDoorOpened));
		String[][] str8325 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83022500", "83022501",}
		};
		item8325.setItemDialogStr(str8325);

		item8326.setItemTitle(getStr(R.string.honda_AUTO_DOOR_LOCK_WITH));
		String[][] str8326 ={
				{ getStr(R.string.hw_gm_close), getStr(R.string.honda_LOCK_WITH_PARAM1), getStr(R.string.honda_LOCK_WITH_PARAM0)},
				{"83022600", "83022601", "83022602"}
		};
		item8326.setItemDialogStr(str8326);

		item8327.setItemTitle(getStr(R.string.GMAutoUnlock));
		String[][] str8327 ={
				{  getStr(R.string.hw_gm_close), getStr(R.string.honda_UNLOCK_WITH_PARAM0),getStr(R.string.honda_UNLOCK_WITH_PARAM1)},
				{"83022700", "83022701", "83022702"}
		};
		item8327.setItemDialogStr(str8327);

		item8328.setItemTitle(getStr(R.string.ConvenienceService));
		String[][] str8328 ={
				{getStr(R.string.hw_gm_close), getStr(R.string.OnWhileStopped), getStr(R.string.hw_gm_open)},
				{"83022700", "83022801", "83022802",}
		};
		item8328.setItemDialogStr(str8328);

		item832B.setItemTitle(getStr(R.string.str_driver_seat_easy_exit));
		String[][] str832B ={
				{getStr(R.string.hw_gm_close), getStr(R.string.str_partial), getStr(R.string.Jeep_All)},
				{"83022B00", "83022B01", "83022B02",}
		};
		item832B.setItemDialogStr(str832B);

		item832C.setItemTitle(getStr(R.string.str_sensitivity_automatic_air));
		String[][] str832C ={
				{"0", "1", "2", "3", "4", "5", "6", "7"},
				{"83022C00", "83022C01", "83022C02", "83022C03",
						"83022C04", "83022C05", "83022C06", "83022C07",}
		};
		item832C.setItemDialogStr(str832C);

		settingList.clear();
		settingList = addToSettingItem(settingList, item8300);
		settingList = addToSettingItem(settingList, item8301);
		settingList = addToSettingItem(settingList, item8302);
		settingList = addToSettingItem(settingList, item8303);
		settingList = addToSettingItem(settingList, item8304);
		settingList = addToSettingItem(settingList, item8305);
		settingList = addToSettingItem(settingList, item8306);
		settingList = addToSettingItem(settingList, item8307);
		settingList = addToSettingItem(settingList, item830C);
		settingList = addToSettingItem(settingList, item830D);
		settingList = addToSettingItem(settingList, item830E);
		settingList = addToSettingItem(settingList, item830F);
		settingList = addToSettingItem(settingList, item8310);
		settingList = addToSettingItem(settingList, item8311);
		settingList = addToSettingItem(settingList, item8312);
		settingList = addToSettingItem(settingList, item8313);
		settingList = addToSettingItem(settingList, item8314);
		settingList = addToSettingItem(settingList, item8315);
		settingList = addToSettingItem(settingList, item8316);
		settingList = addToSettingItem(settingList, item8317);
		settingList = addToSettingItem(settingList, item8318);
		settingList = addToSettingItem(settingList, item8319);
		settingList = addToSettingItem(settingList, item831A);
		settingList = addToSettingItem(settingList, item831B);
		settingList = addToSettingItem(settingList, item8322);
		settingList = addToSettingItem(settingList, item8323);
		settingList = addToSettingItem(settingList, item8324);
		settingList = addToSettingItem(settingList, item8325);
		settingList = addToSettingItem(settingList, item8326);
		settingList = addToSettingItem(settingList, item8327);
		settingList = addToSettingItem(settingList, item8328);
		settingList = addToSettingItem(settingList, item832B);
		settingList = addToSettingItem(settingList, item832C);

		menuSetting.setMenuTitle("Setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(item8319.getItemTitle())){
			iSettingItem.setItemIndex(which);
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private byte[] airArr = null;
	private byte[] setArr = null;
	private byte[] setArrAdapter = null;
	private byte[] carArr1 = null;
	private byte[] carArr2 = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub
		Log.i("Toyota RecvData", pData[0] + " " + pData[1] + " " + pData[2]
				+ " " + pData[3]);
		switch (pData[0]) {
		case 0x1A:
			if (!Util.checkDiff(pData, setArrAdapter, pData[1], 2)) {
				return false;
			}
			ReadSettingAdapterInfo(pData, size);
			setArrAdapter = pData;
			break;
		case 0x1E:
			ReadRadarRearInfo(pData, size);
			break;
		case 0x1D:
			ReadRadarFrontInfo(pData, size);
			break;
		case 0x1F:
			ReadPowerInfo(pData, size);
			break;
		case 0x20:
			if (pData[3] == 0x01) {
				if (pData[2]==0x57){
					goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
				}else if (pData[2]==0x58){
					goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
				}else if (pData[2]==0x59){
					goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_UP);
				}else if (pData[2]==0x5A){
					goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_DOWN);
				}
				handleSWCPress(pData[2] & 0xFF);
			} else if (pData[3] == 0x02) {// 连续按键有效
				if ((mCurrentSWCKeyCode == K_VOLUME_INC || mCurrentSWCKeyCode == K_VOLUME_DEC)
						&& mSWCKeyIntervalTime != 0
						&& System.currentTimeMillis() - mSWCKeyIntervalTime > 1000) {
					Log.d(TAG, "Continue key fail !!!");
					mSWCKeyIntervalTime = 0;
				} else {
					mSWCKeyIntervalTime = System.currentTimeMillis();
				}
			} else {// 释放按键
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;
        case 0x2F:
            readSourceInfo(pData);
            break;
		case 0x21:
			ReadOilInfo(pData, size);
			break;
		case 0x22:
			ReadOilInfo(pData, size);
			break;
		case 0x23:
			ReadOilInfo(pData, size);
			break;
		case 0x24:
			ReadDoorInfo(pData, size);
			break;
		case (byte) 0x25:
			ReadTPMSInfo(pData, size);
			break;
		case 0x26:
			if (!Util.checkDiff(pData, setArr, pData[1], 2)) {
				return false;
			}
			ReadSettingInfo(pData, size);
			setArr = pData;
			break;
		case 0x27:
			ReadOilInfo(pData, size);
			break;
		case 0x28:
			if(!Util.checkDiff(pData,airArr,pData[1],2)) {
				return false;
			}
			ReadAirInfo(pData, size);
			airArr = pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData,0);
			break;
		case 0x29://REIS No FPG
			 ReadAngleInfo(pData, size);
			break;
		case 0x30:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case (byte) 0x31:
			ReadEQValueInfo(pData, size);
			break;
		case (byte) 0x32:
			ReadEQCTRLInfo(pData, size);
			break;
		case 0x41:// XP
			if (pData[2] == 0x01) {// 车身状态信息
				ReadCarStateInfo(pData, size);
			} else if (pData[2] == 0x02) {// 车速里程信息
				ReadCarDriveInfo(pData, size);
			} else if (pData[2] == 0x03) {// 转速和室外温度
				// 发送机转速
				mCanbusData.dwEngineSpeed = (short) (((Util
						.get1byteToShort(pData[3])) << 8) | (Util
						.get1byteToShort(pData[4])));
				// 室外温度
				mCanbusData.bOutdoorTemp = pData[9];
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			}
			break;
		case (byte) 0xfd:// XBS
			//判断差异 避免一直刷新
			if (!Util.checkDiff(pData, carArr1, pData[1], 2)) {
				return false;
			}
			ReadCarStateInfo(pData, size);
			carArr1 = pData;
			break;
		case (byte) 0xfe:// XBS
			if (!Util.checkDiff(pData, carArr2, pData[1], 2)) {
				return false;
			}
			ReadCarDriveInfo(pData, size);
			carArr2 = pData;
			break;
		default:
			break;
		}
		NotifyUI(mCanbusData, pData[0]);
		return false;
	}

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
				camera_close = null;
				break;
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = 0;
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch (keycode) {
		case 0x01:// 音量长按500MS
		case 0x81:
			mCurrentSWCKeyCode = K_VOLUME_INC;
			PerformSWCKey(K_VOLUME_INC);
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
			break;
		case 0x02:
		case 0x82:
			mCurrentSWCKeyCode = K_VOLUME_DEC;
			PerformSWCKey(K_VOLUME_DEC);
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
			break;
		case 0x04://<
		case 0x83:
			mCurrentSWCKeyCode = K_PREV;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x03://>
		case 0x84:
			mCurrentSWCKeyCode = K_NEXT;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x05:
			mCurrentSWCKeyCode = K_BT;
			break;
		case 0x06:
			mCurrentSWCKeyCode = K_MUTE;
			break;
		case 0x07:
		case 0x88:
			mCurrentSWCKeyCode = K_SOURCE;
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x09:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			break;
		case 0x0a:
			mCurrentSWCKeyCode = K_HANGDOWN;
			break;
		case 0x13://上
		case 0x85:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x14://下
		case 0x86:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x15:
			mCurrentSWCKeyCode = K_BACK;
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x87:
			mCurrentSWCKeyCode = K_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x50:
			mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x51:
			mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x52:
			mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x53:
			mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MUTE;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x54:
			mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_PAUSE;
			break;
		case 0x55:
			mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_CALL_ON;
			break;
		case 0x56:
			mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
		// TODO Auto-generated method stub
		if (mbSWCLongPress) {
			mbSWCLongPress = false;
			mHandler.removeMessages(SWC_LONG_PRESS);
			return;
		}
		mHandler.removeMessages(SWC_LONG_PRESS);

		if (keycode == K_ENTER) {// Enter键模拟原车DISP
			byte[] data = new byte[0x04];
			data[0] = (byte) 0xC6;
			data[1] = 0x02;
			data[2] = 0x02;
			data[3] = 0x01;
			sendCmdToCan(data, data.length);
		} else if (keycode != 0x00 && keycode != K_POWER// Power只处理长按
				&& keycode != K_VOLUME_INC// Vol只处理按下和长按
				&& keycode != K_VOLUME_DEC) {
			PerformSWCKey(keycode);
		}

		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if (AutoCanBusType.eCBT_Prado!=CanApp.getCanBusType()){
			ToyotaMenuItemData[4][0]=0;//不带功放的隐藏图标
		}
		if(AutoCanBusType.eCBT_XP_TOYOTA == CanApp.getCanBusType()){
			return FullMenu;
		}
		return ToyotaMenuItemData;
	}

	private int rearAirData = -1;
	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.airPower(Util.getData(pData[2], 7));
		air_obj.AC(Util.getData(pData[2], 6));
		if( Util.getData(pData[2], 5) == 1){
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}
		air_obj.BigAuto(Util.getData(pData[2], 4));
		air_obj.SmallAuto(Util.getData(pData[2], 3));
		air_obj.dual(Util.getData(pData[2], 2));
		air_obj.rearDisFog(Util.getData(pData[2], 1));

		//mAirView.mFlowerClean = Util.getData(pData[2],0);
		air_obj.windMode(dealWindMode(Util.getData(pData[3],5,7)));
		int mDisplayReq = Util.getData(pData[3], 4);
		air_obj.windLevel(Util.getData(pData[3], 0, 3));

		int mLeftTemperature = pData[4] & 0xFF;
		int mRightTemperature = pData[5] & 0xFF;

		int mUnit = Util.getData(pData[6], 0);

		air_obj.rearDisFog(Util.getData(pData[6], 6));
		air_obj.frontDisFog(Util.getData(pData[6], 7));
		air_obj.leftChairHeat(Util.getData(pData[7], 0, 1));
		air_obj.rightChairHeat(Util.getData(pData[7], 2, 3));
		air_obj.leftChairWind(Util.getData(pData[7],4,5));
		air_obj.rightChairWind(Util.getData(pData[7],6,7));
		//mAirView.mLeftAeration = ;
		//mAirView.mRightAeration = Util.getData(pData[7],6,7);
		if ( mUnit == 0x00) {
			if (mLeftTemperature == 0x00) {
				air_obj.setLeftTemp("LO");
			} else if (mLeftTemperature == 0x1F) {
				air_obj.setLeftTemp("HI");
			} else if (mLeftTemperature == 0x20) {
				air_obj.setLeftTemp("16" + getStr(R.string.Centigrade));
			} else if (mLeftTemperature == 0x21) {
				air_obj.setLeftTemp("16.5" + getStr(R.string.Centigrade));
			} else if (mLeftTemperature == 0x22) {
				air_obj.setLeftTemp("17" + getStr(R.string.Centigrade));
			} else if (mLeftTemperature == 0x23) {
				air_obj.setLeftTemp("17.5" + getStr(R.string.Centigrade));
			}else if (mLeftTemperature == 0x24) {
				air_obj.setLeftTemp("15" + getStr(R.string.Centigrade));
			}else if (mLeftTemperature == 0x25) {
				air_obj.setLeftTemp("15.5" + getStr(R.string.Centigrade));
			} else if(mLeftTemperature>=0x01 && mLeftTemperature<=0x1D){
				air_obj.setLeftTemp((17.5f + mLeftTemperature * 0.5f) + getStr(R.string.Centigrade));
			}else{
				air_obj.setLeftTemp("--");
			}

			if (mRightTemperature == 0x00) {
				air_obj.setRightTemp("LO");
			} else if (mRightTemperature == 0x1F) {
				air_obj.setRightTemp("HI");
			} else if (mRightTemperature == 0x20) {
				air_obj.setRightTemp( "16" + getStr(R.string.Centigrade));
			} else if (mRightTemperature == 0x21) {
				air_obj.setRightTemp( "16.5" + getStr(R.string.Centigrade));
			} else if (mRightTemperature == 0x22) {
				air_obj.setRightTemp( "17" + getStr(R.string.Centigrade));
			} else if (mRightTemperature == 0x23) {
				air_obj.setRightTemp( "17.5" + getStr(R.string.Centigrade));
			}else if (mRightTemperature == 0x24) {
				air_obj.setRightTemp( "15" + getStr(R.string.Centigrade));
			}else if (mRightTemperature == 0x25) {
				air_obj.setRightTemp( "15.5" + getStr(R.string.Centigrade));
			} else if(mRightTemperature>=0x01 && mRightTemperature<=0x1D){
				air_obj.setRightTemp( (17.5f + mRightTemperature * 0.5f) + getStr(R.string.Centigrade));
			}else{
				air_obj.setRightTemp("--");
			}
		}else {
			air_obj.setRightTemp(mRightTemperature+getStr(R.string.Fahrenheit));
			air_obj.setLeftTemp(mLeftTemperature+getStr(R.string.Fahrenheit));
		}

		if (rearAirData!=Util.get2byteToInt(pData[8],pData[9])){
			int rearLeftTemp=pData[8];
			if (rearLeftTemp == 0x00) {
				air_obj_rear.setLeftTemp("LO");
			} else if (rearLeftTemp == 0x1F) {
				air_obj_rear.setLeftTemp("HI");
			} else if (rearLeftTemp == 0x20) {
				air_obj_rear.setLeftTemp( "16" + getStr(R.string.Centigrade));
			} else if (rearLeftTemp == 0x21) {
				air_obj_rear.setLeftTemp( "16.5" + getStr(R.string.Centigrade));
			} else if (rearLeftTemp == 0x22) {
				air_obj_rear.setLeftTemp( "17" + getStr(R.string.Centigrade));
			} else if (rearLeftTemp == 0x23) {
				air_obj_rear.setLeftTemp( "17.5" + getStr(R.string.Centigrade));
			}else if (rearLeftTemp == 0x24) {
				air_obj_rear.setLeftTemp( "15" + getStr(R.string.Centigrade));
			}else if (rearLeftTemp == 0x25) {
				air_obj_rear.setLeftTemp( "15.5" + getStr(R.string.Centigrade));
			} else if(rearLeftTemp>=0x01 && rearLeftTemp<=0x1D){
				air_obj_rear.setLeftTemp( (17.5f + rearLeftTemp * 0.5f) + getStr(R.string.Centigrade));
			}else{
				air_obj_rear.setLeftTemp("--");
			}

			air_obj_rear.airPower(Util.getData(pData[9],7));
			if (Util.getData(pData[9],5,6)==0x03){
				air_obj_rear.windMode(MyContants.WM_PARALLEL_DOWN);
			}else if (Util.getData(pData[9],6)==0x01){
				air_obj_rear.windMode(MyContants.WM_PARALLEL);
			}else if (Util.getData(pData[9],5)==0x01){
				air_obj_rear.windMode(MyContants.WM_DOWN);
			} else {
				air_obj_rear.windMode(MyContants.WM_NULL);
			}
			air_obj_rear.BigAuto(Util.getData(pData[9],4));
			air_obj_rear.windLevelMax(7);
			air_obj_rear.windLevel(Util.getData(pData[9],0,3));

		}


		if(Util.isPort()){
			if (( air_obj.getPowerFlag()==1
					||air_obj.getWind_level()>=0)||(air_obj_rear.getPowerFlag()==1||air_obj_rear.getWind_level()>=0)
					&&CanApp.air_show) {
				if (rearAirData!=Util.get2byteToInt(pData[8],pData[9])){
					if (mAirView.getShow()) {
						mAirView.HideMsg();
					}
					mAirView_rear.Refresh();
					rearAirData=Util.get2byteToInt(pData[8],pData[9]);
				}else {
					if (mAirView_rear.getShow()){
						mAirView_rear.HideMsg();
					}
					mAirView.Refresh();
				}

			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
				if (mAirView_rear.getShow()){
					mAirView_rear.HideMsg();
				}
			}
		}else{
			if ( (Util.getData(pData[6],2) == 1||Util.getData(pData[3],4) == 1)
					&&CanApp.air_show ) {
				if (rearAirData!=Util.get2byteToInt(pData[8],pData[9])){
					if (mAirView.getShow()) {
						mAirView.HideMsg();
					}
					mAirView_rear.Refresh();
					rearAirData=Util.get2byteToInt(pData[8],pData[9]);
				}else {
					if (mAirView_rear.getShow()){
						mAirView_rear.HideMsg();
					}
					mAirView.Refresh();
				}
			}

		}

		/*mAirView.mOpen_rear = Util.getData(pData[9],7);
		mAirView.mParallelWind_Rear = Util.getData(pData[9],6);
		mAirView.mDownWind_Rear = Util.getData(pData[9],5);
		mAirView.mAuto_rear = Util.getData(pData[9],4);
		mAirView.mRearWindSpeed = Util.getData(pData[9],0,3);
		if (mAirView.mDisplayReq == 0x01) {
			if((Util.getData(pData[9],0,7) != rearAirData) && (rearAirData != -1)){
				mAirView.mIsRearAir = true;
			} else {
				mAirView.mIsRearAir = false;
			}
			mAirView.Refresh();
		}
		rearAirData = Util.getData(pData[9],0,7);*/
	}

	private int dealWindMode(int data) {
		switch (data) {
			case 0x00:
				return 0;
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
		}
		return 0;
	}

	private void ReadDoorInfo(byte[] pData, int size) {

		boolean isDataChange=false;
		mCanbusData.m_bIG = (byte) Util.getData(pData[3], 1, 1);
		mDoorView.mLouver = Util.getData(pData[3], 5, 6);

		if (mDoorView.mFront !=Util.getData(pData[3], 7, 7)){
			mDoorView.mFront = Util.getData(pData[3], 7, 7);
			isDataChange=true;
		}
		if (mDoorView.mRear != Util.getData(pData[2], 3, 3)){
			mDoorView.mRear = Util.getData(pData[2], 3, 3);
			isDataChange=true;
		}
		if (mDoorView.mFrontLeft != Util.getData(pData[2], 6, 6)){
			mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
			isDataChange=true;
		}
		if (mDoorView.mFrontRight != Util.getData(pData[2], 7, 7)){
			mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);
			isDataChange=true;
		}
		if (mDoorView.mRearLeft != Util.getData(pData[2], 4, 4)){
			mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
			isDataChange=true;
		}
		if (mDoorView.mRearRight != Util.getData(pData[2], 5, 5)){
			mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
			isDataChange=true;
		}

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else if(isDataChange && nIsHasOneOpen>0){
			mDoorView.RefreshWithoutTimeout();
		}
	}

	private int GetRadarLevel(int data) {
		int radarData = 8;
		if (data == 1) {
			radarData = 7;
		} else if (data == 2) {
			radarData = 5;
		} else if (data == 3) {
			radarData = 3;
		} else if (data == 4) {
			radarData = 1;
		} else if (data == 0) {
			radarData = 8;
		} else {
			radarData = 8;
		}
		return radarData;
	}

	private void ReadSettingAdapterInfo(byte[] pData, int size){
		item8300.setVisible(Util.getData(pData[2],0) == 1);
		item8301.setVisible(Util.getData(pData[2],1) == 1);
		item8302.setVisible(Util.getData(pData[2],2) == 1);
		item830E.setVisible(Util.getData(pData[2],3) == 1);
		item830D.setVisible(Util.getData(pData[2],4) == 1);
		item8303.setVisible(Util.getData(pData[2],5) == 1);
		item8311.setVisible(Util.getData(pData[2],6) == 1);
		item830C.setVisible(Util.getData(pData[2],7) == 1);

		item8307.setVisible(Util.getData(pData[3],0) == 1);
		item8306.setVisible(Util.getData(pData[3],1) == 1);
		item830F.setVisible(Util.getData(pData[3],2) == 1);
		item8310.setVisible(Util.getData(pData[3],3) == 1);
		item8312.setVisible(Util.getData(pData[3],4) == 1);
		item8313.setVisible(Util.getData(pData[3],5) == 1);
		initSetting();
	}

	private void ReadRadarFrontInfo(byte[] pData, int size) {

		mRadarView.mFrontLeft = GetRadarLevel(pData[2]);
		mRadarView.mFrontMidLeft = GetRadarLevel(pData[3]);
		mRadarView.mFrontMidRight = GetRadarLevel(pData[4]);
		mRadarView.mFrontRight = GetRadarLevel(pData[5]);
		mRadarVedioView.mFrontLeft = GetRadarLevel(pData[2]);
		mRadarVedioView.mFrontMidLeft = GetRadarLevel(pData[3]);
		mRadarVedioView.mFrontMidRight = GetRadarLevel(pData[4]);
		mRadarVedioView.mFrontRight = GetRadarLevel(pData[5]);

		if (mbackCarStatus == START) {
			if (mRadarVedioView.getShow()) {
				mRadarVedioView.RefreshUpdata();
			}
		} else {
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}

	private void ReadRadarRearInfo(byte[] pData, int size) {

		mRadarView.mRearLeft = GetRadarLevel(pData[2]);
		mRadarView.mRearMidLeft = GetRadarLevel(pData[3]);
		mRadarView.mRearMidRight = GetRadarLevel(pData[4]);
		mRadarView.mRearRight = GetRadarLevel(pData[5]);
		mRadarVedioView.mRearLeft = GetRadarLevel(pData[2]);
		mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[3]);
		mRadarVedioView.mRearMidRight = GetRadarLevel(pData[4]);
		mRadarVedioView.mRearRight = GetRadarLevel(pData[5]);

		if (mbackCarStatus == START) {
			if (mRadarVedioView.getShow()) {
				mRadarVedioView.RefreshUpdata();
			}
		} else {
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}

		item8316.setItemIndex(Util.getData(pData[6], 7));
		item8317.setItemIndex(Util.getData(pData[6], 6));
		item831B.setItemIndex(Util.getData(pData[6], 3));
		item8315.setItemIndex(Util.getData(pData[6], 0,2) - 1);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
	}

	private void ReadPowerInfo(byte[] pData, int size){
		if (Util.getData(pData[2],7)==0x01){//是否为油电混合
			ToyotaMenuItemData[3][0]=R.drawable.can_power_n;
		}else{
			ToyotaMenuItemData[3][0]=0;
		}
		mCanbusData.mBattery=Util.getData(pData[2],0,3);
		mCanbusData.mMotorToBattery=Util.getData(pData[3],0);
		mCanbusData.mMotorToWheel=Util.getData(pData[3],1);
		mCanbusData.mEngineToMotor=Util.getData(pData[3],2);
		mCanbusData.mEngineToWheel=Util.getData(pData[3],3);
		mCanbusData.mBatteryToMotor=Util.getData(pData[3],4);
		mCanbusData.mWheelToMotor=Util.getData(pData[3],5);
	}

	private void ReadSettingInfo(byte[] pData, int size) {
		item8304.setItemIndex(Util.getData(pData[2],7));
		item8306.setItemIndex(Util.getData(pData[2],4,6));
		item830C.setItemIndex(Util.getData(pData[2],2,3));
		item8307.setItemIndex(Util.getData(pData[2],0,1));

		item8300.setItemIndex(Util.getData(pData[3],7));
		item8301.setItemIndex(Util.getData(pData[3],6));
		item8302.setItemIndex(Util.getData(pData[3],5));
		item8303.setItemIndex(Util.getData(pData[3],4));
		item8305.setItemIndex(Util.getData(pData[3],0,2));

		item830D.setItemIndex(Util.getData(pData[4],7));
		item830E.setItemIndex(Util.getData(pData[4],6));
		item830F.setItemIndex(Util.getData(pData[4],5));
		item8310.setItemIndex(Util.getData(pData[4],4));
		item8311.setItemIndex(Util.getData(pData[4],3));
		item8323.setItemIndex(Util.getData(pData[4],0,2));

		item8312.setItemIndex(Util.getData(pData[5],7));
		item8313.setItemIndex(Util.getData(pData[5],6));
		item8318.setItemIndex(Util.getData(pData[5],4,5));
		item8322.setItemIndex(Util.getData(pData[5],2,3));
		item8314.setItemIndex(Util.getData(pData[5],0,1));

		item8328.setItemIndex(Util.getData(pData[6],5,6));
		item8325.setItemIndex(Util.getData(pData[6],4));
		item8327.setItemIndex(Util.getData(pData[6],2,3));
		item8326.setItemIndex(Util.getData(pData[6],0,1));

		item832B.setItemIndex(Util.getData(pData[7],4,5));
		if(Util.getData(pData[7],4,5) <= 4){
			item8324.setItemIndex(Util.getData(pData[7],4,5));
		}else {
			item8324.setItemIndex(Util.getData(pData[7],4,5) - 1);
		}

		if( (pData[1] & 0xff) >= 7 ){
			item832C.setItemIndex(Util.getData(pData[8],0,2));
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void ReadOilInfo(byte[] pData, int size) {
		float dIndex;
		switch (pData[0]) {

		case 0x21: {
			mCanbusData.m_fAveSpeed= (Util.get1byteToShort(pData[2]) * 256 + Util
					.get1byteToShort(pData[3])) * 0.1f;
			mCanbusData.m_ElapsedTime = Util.get1byteToShort(pData[4]) * 256
					+ Util.get1byteToShort(pData[5]);

			mCanbusData.m_CruisingRange = Util.get1byteToShort(pData[6]) * 256
					+ Util.get1byteToShort(pData[7]);

			mCanbusData.m_unitType = pData[8];
		}
			break;
		case 0x22: {
			mCanbusData.m_n15Unit = pData[2];
			mCanbusData.m_CurrentCousum = (Util.get1byteToShort(pData[3]) * 256 + Util
					.get1byteToShort(pData[4])) * 0.1f;

		}
			break;
		case 0x23: {
			mCanbusData.m_unit = pData[2];
			mCanbusData.m_fCurOil = GetTheOil2(
					Util.get1byteToShort(pData[3]),
					Util.get1byteToShort(pData[4]), (byte) 5);
			mCanbusData.m_fTrip1Oil = GetTheOil2(
					Util.get1byteToShort(pData[5]),
					Util.get1byteToShort(pData[6]), (byte) 0);
			mCanbusData.m_fTrip2Oil = GetTheOil2(
					Util.get1byteToShort(pData[7]),
					Util.get1byteToShort(pData[8]), (byte) 1);
			mCanbusData.m_fTrip3Oil = GetTheOil2(
					Util.get1byteToShort(pData[9]),
					Util.get1byteToShort(pData[10]), (byte) 2);
			mCanbusData.m_fTrip4Oil = GetTheOil2(
					Util.get1byteToShort(pData[11]),
					Util.get1byteToShort(pData[12]), (byte) 3);
			mCanbusData.m_fTrip5Oil = GetTheOil2(
					Util.get1byteToShort(pData[13]),
					Util.get1byteToShort(pData[14]), (byte) 4);
		}
			break;
		case 0x27: {
			mCanbusData.m_n15Unit = pData[2];
			mCanbusData.m_fOilMinute15 = GetTheOil(
					Util.get1byteToShort(pData[3]),
					Util.get1byteToShort(pData[4]));
			mCanbusData.m_fOilMinute14 = GetTheOil(
					Util.get1byteToShort(pData[5]),
					Util.get1byteToShort(pData[6]));
			mCanbusData.m_fOilMinute13 = GetTheOil(
					Util.get1byteToShort(pData[7]),
					Util.get1byteToShort(pData[8]));
			mCanbusData.m_fOilMinute12 = GetTheOil(
					Util.get1byteToShort(pData[9]),
					Util.get1byteToShort(pData[10]));
			mCanbusData.m_fOilMinute11 = GetTheOil(
					Util.get1byteToShort(pData[11]),
					Util.get1byteToShort(pData[12]));
			mCanbusData.m_fOilMinute10 = GetTheOil(
					Util.get1byteToShort(pData[13]),
					Util.get1byteToShort(pData[14]));
			mCanbusData.m_fOilMinute9 = GetTheOil(
					Util.get1byteToShort(pData[15]),
					Util.get1byteToShort(pData[16]));
			mCanbusData.m_fOilMinute8 = GetTheOil(
					Util.get1byteToShort(pData[17]),
					Util.get1byteToShort(pData[18]));
			mCanbusData.m_fOilMinute7 = GetTheOil(
					Util.get1byteToShort(pData[19]),
					Util.get1byteToShort(pData[20]));
			mCanbusData.m_fOilMinute6 = GetTheOil(
					Util.get1byteToShort(pData[21]),
					Util.get1byteToShort(pData[22]));
			mCanbusData.m_fOilMinute5 = GetTheOil(
					Util.get1byteToShort(pData[23]),
					Util.get1byteToShort(pData[24]));
			mCanbusData.m_fOilMinute4 = GetTheOil(
					Util.get1byteToShort(pData[25]),
					Util.get1byteToShort(pData[26]));
			mCanbusData.m_fOilMinute3 = GetTheOil(
					Util.get1byteToShort(pData[27]),
					Util.get1byteToShort(pData[28]));
			mCanbusData.m_fOilMinute2 = GetTheOil(
					Util.get1byteToShort(pData[29]),
					Util.get1byteToShort(pData[30]));
			mCanbusData.m_fOilMinute1 = GetTheOil(
					Util.get1byteToShort(pData[31]),
					Util.get1byteToShort(pData[32]));
		}
			break;
		}

		mCanbusData.setRefreshType(CanBaseData.CanOilType);
	}

	private void ReadCarStateInfo(byte[] pData, int size) {
		{
			// 驾驶位安全带
			mCanbusData.bSafetyBeltState = (byte) Util.getData(pData[2], 0);
			// 手刹
			mCanbusData.bHandBrake = (byte) Util.getData(pData[4], 4);
			// 脚刹
			// mCanbusData.bBrakePedal = (byte) Util.getData(pData[2], 2, 2);
			// 油门
			// mCanbusData.bOilPedal = (byte) Util.getData(pData[2], 1, 1);
			// 钥匙远近
			// mCanbusData.bKeyLeftState = (byte) Util.getData(pData[2], 0, 0);

			mCanbusData.bLeftFrontLock = (byte) Util.getData(pData[8], 0);
			mCanbusData.bRightFrontLock = (byte) Util.getData(pData[8], 1);
			// 左右后门锁状态，无法区分，同时开关
			mCanbusData.bRightBackLock = mCanbusData.bLeftBackLock = (byte) Util
					.getData(pData[8], 2, 3);
			// 驾驶侧车窗升降状态
			// mCanbusData.bDriveCarWindow = (byte) Util.getData(pData[3], 3);
			// 远光灯
			mCanbusData.bHighBeam = (byte) Util.getData(pData[6], 6);
			// 近光灯
			mCanbusData.bDippedHeadlight = (byte) Util.getData(pData[6], 7);
			//示宽灯
			mCanbusData.bWidthLamp = (byte) Util.getData(pData[6], 5);
			// 前雾灯
			mCanbusData.bFrontfoglamp = (byte) Util.getData(pData[7], 1);
			// 后雾灯
			mCanbusData.bRearfoglamp = (byte) Util.getData(pData[7], 2);
			// 左转向灯
			mCanbusData.bLeftSteeringlamp = (byte) Util.getData(pData[7], 4);
			// 右转向灯
			mCanbusData.bRightSteeringlamp = (byte) Util.getData(pData[7], 5);
			//倒车灯
			mCanbusData.bBackcarLamp = (byte) Util.getData(pData[7], 7);
			//刹车灯
			mCanbusData.bBrakeLamp = (byte) Util.getData(pData[7], 6);
			//警示灯
			mCanbusData.bWarningLamp = (byte) Util.getData(pData[7], 3);
		}
		mCanbusData.setRefreshType(CanBaseData.OdbInfoType);

	}

	private void ReadCarDriveInfo(byte[] pData, int size) {
		{
			// 总里程
			if (mCanbusData.dwTotalMileage != (int) (((Util
					.get1byteToShort(pData[3])) << 16)
					| (Util.get1byteToShort(pData[4]) << 8) | (Util
						.get1byteToShort(pData[5])))) {
				mCanbusData.dwTotalMileage = (int) (((Util
						.get1byteToShort(pData[3])) << 16)
						| (Util.get1byteToShort(pData[4]) << 8) | (Util
						.get1byteToShort(pData[5])));
			}
			//续航里程
			mCanbusData.bAvailableTrip = Util.get2byteToInt(pData[6],pData[7]);
			// TRIP A
			if (mCanbusData.dwTrip_A != (float) (((Util
					.get1byteToShort(pData[8])) << 16)
					| (Util.get1byteToShort(pData[9]) << 8) | (Util
						.get1byteToShort(pData[10])))) {
				mCanbusData.dwTrip_A = (float) (((Util
						.get1byteToShort(pData[8])) << 16)
						| (Util.get1byteToShort(pData[9]) << 8) | (Util
						.get1byteToShort(pData[10])));
			}
			// TRIP B
			if (mCanbusData.dwTrip_B != (float) (((Util
					.get1byteToShort(pData[11])) << 16)
					| (Util.get1byteToShort(pData[12]) << 8) | (Util
						.get1byteToShort(pData[13])))) {
				mCanbusData.dwTrip_B = (float) (((Util
						.get1byteToShort(pData[11])) << 16)
						| (Util.get1byteToShort(pData[12]) << 8) | (Util
						.get1byteToShort(pData[13])));
			}
			// 瞬时速度
			if (mCanbusData.dwMomentSpeed != (short) (((Util
					.get1byteToShort(pData[14])) << 8) | (Util
					.get1byteToShort(pData[15])))) {
				mCanbusData.dwMomentSpeed = (short) (((Util
						.get1byteToShort(pData[14])) << 8) | (Util
						.get1byteToShort(pData[15])));
			}
			//平均速度
			mCanbusData.bAvgSpeed = Util.get2byteToInt(pData[16], pData[17])*0.1f;

		}
		mCanbusData.setRefreshType(CanBaseData.OdbInfoType);

	}


	private void ReadAngleInfo(byte[] pData, int size) {
		if (mCanbusData.m_bHaveAVM==0x01) {//有全景不显示雷达
			return;
		}
		int eps = 0;
		int direction;
		int data;
		data=(pData[2]&0xff)|((pData[3]&0x07)<<8);
		Log.i(TAG,"data start "+data);

		int bUnit = Util.getData(pData[3],3);
		if (bUnit==1) {
			data=data-2038;
			data=-data;
			direction = -1;
		} else {
			direction = 1;
		}
		eps = data/7;
		if(eps>=54){
			eps=54;
		}
		if(eps<=0){
			eps=0;
		}
		//eps = (char) (data/7);
	 
		Log.i(TAG,"eps "+eps);
	 
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char)eps);
	}

	private void ReadEQCTRLInfo(byte[] pData, int size) {
		mCanbusData.m_bRearPANode = (byte) Util.getData(pData[2], 1);
		mCanbusData.m_bHaveAVM= (byte)Util.getData(pData[2], 2);//有无全景
		mCanbusData.m_bInAVM= (byte) Util.getData(pData[2], 3);//是否切入全景
		mCanbusData.m_bPAPower = (byte) Util.getData(pData[2], 6);
		mCanbusData.m_bMute = (byte) Util.getData(pData[2], 7, 7);
		if (Util.getData(pData[2],7)==0x01){
			ToyotaMenuItemData[4][0]=R.drawable.can_eq;
		}else{
			ToyotaMenuItemData[4][0]=0;
		}

		if (mCanbusData.m_bHaveAVM==0x01){//有全景不显示雷达
			if (mRadarVedioView!=null)
				mRadarVedioView.SetRadarDisplay(2, false);
		}else{
			if (mRadarVedioView!=null)
				mRadarVedioView.SetRadarDisplay(0, true);
		}


	}

	private void ReadEQValueInfo(byte[] pData, int size) {
		if (mCanbusData.m_bFad != (byte) Util.getData(pData[2], 4, 7)) {
			mCanbusData.m_bFad = (byte) Util.getData(pData[2], 4, 7);
		}

		if (mCanbusData.m_bBal != (byte) Util.getData(pData[2], 0, 3)) {
			mCanbusData.m_bBal = (byte) Util.getData(pData[2], 0, 3);
		}

		if (mCanbusData.m_bBass != (byte) Util.getData(pData[3], 4, 7)) {
			mCanbusData.m_bBass = (byte) Util.getData(pData[3], 4, 7);
		}

		if (mCanbusData.m_bTre != (byte) Util.getData(pData[3], 0, 3)) {
			mCanbusData.m_bTre = (byte) Util.getData(pData[3], 0, 3);
		}

		if (mCanbusData.m_bMid != (byte) Util.getData(pData[4], 4, 7)) {
			mCanbusData.m_bMid = (byte) Util.getData(pData[4], 4, 7);
		}

		if (mCanbusData.m_bAsl != (byte) Util.getData(pData[4], 0, 3)) {
			mCanbusData.m_bAsl = (byte) Util.getData(pData[4], 0, 3);
		}

		if (mCanbusData.m_bCurrVol != pData[5]) {
			mCanbusData.m_bCurrVol = pData[5];
		}

		if (mCanbusData.m_bSoundSwitch != (byte) Util.getData(pData[6], 0,
				0)) {
			mCanbusData.m_bSoundSwitch = (byte) Util
					.getData(pData[6], 0, 0);
		}

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
	}

	private void ReadTPMSInfo(byte[] pData, int size) {
		mCanbusData.m_unit_ppa = (byte) Util.getData(pData[2], 0, 1);
		mCanbusData.m_display_mode = (byte) Util.getData(pData[2], 2, 2);
		mCanbusData.m_have_spare_tire = (byte) Util.getData(pData[2], 5, 5);
		mCanbusData.m_warn_flag = (byte) Util.getData(pData[2], 6, 6);
		mCanbusData.m_have_tpms = (byte) Util.getData(pData[2], 7, 7);

		mCanbusData.m_fl_ppa = (float) (Util.get1byteToShort(pData[3]));
		mCanbusData.m_fr_ppa = (float) (Util.get1byteToShort(pData[4]));
		mCanbusData.m_rl_ppa = (float) (Util.get1byteToShort(pData[5]));
		mCanbusData.m_rr_ppa = (float) (Util.get1byteToShort(pData[6]));
		mCanbusData.m_sp_ppa = (float) (Util.get1byteToShort(pData[7]));
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, pData[0]);
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Toyota();
		}
		return mCanbusData;
	}

	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		// TODO Auto-generated method stub
		byte[] candata = new byte[64];
		int len = 0;
		switch (wParam) {
		case 0: 
			candata[0] = (byte) 0x83;
			candata[1] = 0x02;
			candata[3] = (byte) lParamL;
			len = 0x04;
			break;
		case 1:
			candata[0] = (byte) 0x90;
			candata[1] = 0x01;
			candata[2] = (byte) lParamL;
			len = 0x03;
			break;
		case 2://
			candata[0] = (byte) 0x81;
			candata[1] = 0x01;
			candata[2] = 0x01;
			len = 0x03;
			break;

		case 3:// xcj--RAV4-- --UPDATE_AUTO_BACKCAR_STATUS when BACKCAR stop
				// CanProtocol.ClientAutoEventCallback
			candata[0] = (byte) 0x83;
			candata[1] = (byte) 0x02;
			candata[2] = (byte) 0x17;
			candata[3] = (byte) 0x00;
			len = 0x04;
			break;

		case 4:// xcj--RAV4--
			candata[0] = (byte) 0x83;
			candata[1] = (byte) 0x02;
			candata[2] = (byte) 0x18;
			candata[3] = (byte) 0x01;
			len = 0x04;
			break;

		case 5:// xcj--RAV4--
			candata[0] = (byte) 0x83;
			candata[1] = (byte) 0x02;
			candata[2] = (byte) 0x18;
			candata[3] = (byte) 0x02;
			len = 0x04;
			break;

		case 6:// xcj--RAV4--
			candata[0] = (byte) 0x83;
			candata[1] = (byte) 0x02;
			candata[2] = (byte) 0x18;
			candata[3] = (byte) 0x03;
			len = 0x04;
			break;

		case 7:// xcj--RAV4--
			candata[0] = (byte) 0x83;
			candata[1] = (byte) 0x02;
			candata[2] = (byte) 0x18;
			candata[3] = (byte) 0x04;
			len = 0x04;
			break;

		case 8:// xcj--RAV4--
			candata[0] = (byte) 0x83;
			candata[1] = (byte) 0x02;
			candata[2] = (byte) 0x18;
			candata[3] = (byte) 0x05;
			len = 0x04;
			break;

		case 9:// xcj--RAV4--
			candata[0] = (byte) 0x83;
			candata[1] = (byte) 0x02;
			candata[2] = (byte) 0x18;
			candata[3] = (byte) 0x06;
			len = 0x04;
			break;
		case 0x84:
			candata[0] = (byte) wParam;
			candata[1] = (byte) 0x02;
			candata[2] = (byte) lParamH;
			candata[3] = (byte) lParamL;
			len = 0x04;
			break;
		case 0xC4:
			candata[0] = (byte) 0xC4;
			candata[1] = 0x01;
			candata[2] = (byte) (0x80*lParamH + lParamL);
			len = 0x03;
			break;
		default:
			break;
		}

		sendCmdToCan(candata, len);
		return false;
	}

	public float GetTheOil2(short data, short data2, short oilindex) {
		mCanbusData.isHave[oilindex] = 1;
		if (data2 == 0xff && data == 0xff) {
			mCanbusData.isHave[oilindex] = 0;
			return 0;
		}
		return (data * 256 + data2) * 0.1f;
	}

	public float GetTheOil(short data, short data2) {
		if (data2 == 0xff && data == 0xff) {
			return 0xffff * 0.1f;
		}
		return (data * 256 + data2) * 0.1f;
	}

	@Override
	public boolean RadioInfo() {
		// // TODO Auto-generated method stub
		byte[] data = new byte[10];
		data[0] = (byte) 0xC0;
		data[1] = 0x08;
		data[2] = 0x01;
		data[3] = 0x01;
		if (RadioInfoData.RadioInfo_band <= 2) {
			data[4] = 0x00;
			data[5] = (byte) (RadioInfoData.RadioInfo_Freq);
			data[6] = (byte) ((RadioInfoData.RadioInfo_Freq)>>8);
		}else{
			data[4] = 0x10;
			data[5] = (byte) RadioInfoData.RadioInfo_Freq;
			data[6] = (byte) (RadioInfoData.RadioInfo_Freq>>8);
		}
		data[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
		sendCmdToCan(data, data.length);
		return false;
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
		byte[] data = new byte[10];
		data[0] = (byte) 0xC0;
		data[1] = 0x08;
		data[2] = 0x08;
		data[3] = 0x13;
		data[4] = (byte) mCurrentIndex;
		data[5] = (byte) (mCurrentIndex>>8);
		sendCmdToCan(data, data.length);
		//
		String format = "UTF-16LE";
		byte[] ID3data = new byte[34];
		ID3data[0] = (byte) 0xC8;
		ID3data[1] = (byte) 32;
		ID3data[2] = (byte) 0x10;
		ID3data[3] = 0x03;//标题
		if (MediaInfo.MediaInfo_mTitle.length() > 0) {
			try {
				int len = MediaInfo.MediaInfo_mTitle.getBytes(format).length;
				byte[] TitleArray = new byte[len];
				if (TitleArray != null) {
					TitleArray = MediaInfo.MediaInfo_mTitle.getBytes(format);
					if (TitleArray.length > 30) {
						System.arraycopy(TitleArray, 0, ID3data, 4, 30);
					} else {
						System.arraycopy(TitleArray, 0, ID3data, 4,TitleArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
			sendCmdToCan(ID3data, ID3data.length);
		}
		ID3data[3] = 0x04;//唱片
		if (MediaInfo.MediaInfo_mAlbum.length() > 0) {
			try {
				int len = MediaInfo.MediaInfo_mAlbum.getBytes(format).length;
				byte[] TitleArray = new byte[len];
				if (TitleArray != null) {
					TitleArray = MediaInfo.MediaInfo_mAlbum.getBytes(format);
					if (TitleArray.length > 30) {
						System.arraycopy(TitleArray, 0, ID3data, 4, 30);
					} else {
						System.arraycopy(TitleArray, 0, ID3data, 4,TitleArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
			sendCmdToCan(ID3data, ID3data.length);
		}
		ID3data[3] = 0x05;//艺术家
		if (MediaInfo.MediaInfo_mArts.length() > 0) {
			try {
				int len = MediaInfo.MediaInfo_mArts.getBytes(format).length;
				byte[] TitleArray = new byte[len];
				if (TitleArray != null) {
					TitleArray = MediaInfo.MediaInfo_mArts.getBytes(format);
					if (TitleArray.length > 30) {
						System.arraycopy(TitleArray, 0, ID3data, 4, 30);
					} else {
						System.arraycopy(TitleArray, 0, ID3data, 4,TitleArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
			sendCmdToCan(ID3data, ID3data.length);
		}
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
//		if (curMute != isMute) {
			curMute = isMute;
			if (curMute) {
				SendData(0xC4, 1, vol);
//				SendData(0x84, 0x0a, 1);
			} else {
				SendData(0xC4, 0, vol);
//				SendData(0x84, 0x0a, 0);
			}
//		}
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		{
			byte[] request_data={(byte) 0x90,0x02,0x1F,0x00};
			//请求油电混合
			sendCmdToCan(request_data, request_data.length);
			request_data[2]=0x1E;
			//请求设置
			sendCmdToCan(request_data, request_data.length);
			request_data[2]=0x1A;
			//请求中控自适应
			sendCmdToCan(request_data, request_data.length);
		}
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub
		
	}

	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;
	class ARadarOnClick implements CanRadarVedioWindow.RadarOnClick {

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
					handle360Video(false);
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

	private void readSourceInfo(byte[] pData){
	    switch(pData[2]){
            case 0x01:
            case 0x02:
                break;
            case 0x03:
                break;
            case 0x04:
                PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
                break;
        }
	}

	@Override
	public void ModeChangCallBack(int curMode, String packageName) {
		super.ModeChangCallBack(curMode, packageName);
		byte[] data = new byte[10];
		data[0] = (byte) 0xC0;
		data[1] = 0x08;
		switch (curMode){
			case CanDataBaseDecorder.POWER_OFF:
				data[2] = 0x00;
			break;
			case AppMode.TUNER:
				RadioInfo();
				return;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				//USBMusicInfo
				data[2] = 0x08;
				break;
			case AppMode.DVD:
				data[2] = 0x02;
				break;
			case AppMode.BTA2DP:
				data[2] = 0x0b;
				break;
			case AppMode.BTHFP:
				data[2] = 0x05;
				break;
			case AppMode.IPOD:
				data[2] = 0x06;
				break;
			case AppMode.AUX:
				data[2] = 0x07;
				break;
		}
		data[3] = 0x00;
		sendCmdToCan(data, data.length);
	}

	@Override
	public void BtInfo(int type) {
		super.BtInfo(type);
		byte[] data = new byte[10];
		data[0] = (byte) 0xC0;
		data[1] = 0x08;
		data[2] = 0x05;
		data[3] = 0x40;
		switch (BTinfo2.bt_status) {
			case BTinfo2.CALL_STATE_FREE:
				data[4] = 0x04;
				break;
			case BTinfo2.CALL_STATE_RINGING:
				data[4] = 0x01;
				break;
			case BTinfo2.CALL_STATE_DIALING:
				data[4] = 0x03;
				break;
			case BTinfo2.CALL_STATE_INCALL:
				data[4] = 0x02;
				break;
			default:
				data[4] = 0x00;
				break;
		}
		sendCmdToCan(data, data.length);
		//
		if (type == 6) {//0x06:号码和联系人姓名

		}
		String format = "UTF-16LE";
		byte[] ID3data = new byte[34];
		ID3data[0] = (byte) 0xC8;
		ID3data[1] = (byte) 32;
		ID3data[2] = (byte) 0x10;
		ID3data[3] = 0x01;//
		if (BTinfo.mBTCALLNumber.length() > 0) {
			try {
				int len = BTinfo.mBTCALLNumber.getBytes(format).length;
				byte[] TitleArray = new byte[len];
				if (TitleArray != null) {
					TitleArray = BTinfo.mBTCALLNumber.getBytes(format);
					if (TitleArray.length > 30) {
						System.arraycopy(TitleArray, 0, ID3data, 4, 30);
					} else {
						System.arraycopy(TitleArray, 0, ID3data, 4, TitleArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
			sendCmdToCan(ID3data, ID3data.length);
			//
			ID3data[3] = 0x02;
			if (BTinfo.mBTCALLUser.length() > 0) {
				try {
					int len = BTinfo.mBTCALLUser.getBytes(format).length;
					byte[] TitleArray = new byte[len];
					if (TitleArray != null) {
						TitleArray = BTinfo.mBTCALLUser.getBytes(format);
						if (TitleArray.length > 30) {
							System.arraycopy(TitleArray, 0, ID3data, 4, 30);
						} else {
							System.arraycopy(TitleArray, 0, ID3data, 4, TitleArray.length);
						}
					}
				} catch (UnsupportedEncodingException e) {
					// // TODO Auto-generated catch block
					e.printStackTrace();
				}
				sendCmdToCan(ID3data, ID3data.length);
			}
		}
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);

		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		} else if (imageID == R.drawable.can_kmrodb) {
			canActivity.switchFragment(ToyotaOdbInfoFragment.class.getName());
		} else if (imageID == R.drawable.can_oil) {
			canActivity.switchFragment(ToyotaOilFragment.class.getName());
		} else if (imageID == R.drawable.can_tpms) {
			canActivity.switchFragment(ToyotaTPMSFragment.class.getName());
		} else if (imageID == R.drawable.can_eq) {
			canActivity.switchFragment(ToyotaEQFragment.class.getName());
		} else if (imageID == R.drawable.can_power_n) {
			canActivity.switchFragment(ToyotaPowerFragment.class.getName());
		} else if (imageID == R.drawable.can_panorama) {
			canActivity.getCanService().getBaseDecorder().handle360Video(true);
		}else  if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
	}

	@Override
	public IAir getAirBean_rear() {
		if (air_obj_rear == null) {
			air_obj_rear = new AIR();
		}
		return air_obj_rear;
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

	Time time;
	@Override
	public void TimeChangCallBack() {
		time = new Time();
		time.setToNow();
		if(time.second % 5 == 0){
			sendCarType();
		}
	}

	private void sendCarType(){
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_TOYOTA_12CAMRY){
			sendStringCmd("CB0100");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_15KMR){
			sendStringCmd("CB0101");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_TOYOTA_18CAMRY){
			sendStringCmd("CB0102");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_TOYOTA_15HIGHLANDER_MANUAL){
			sendStringCmd("CB0103");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_TOYOTA_15HIGHLANDER_AUTO){
			sendStringCmd("CB0104");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_TOYOTA_14TUNDRA_MANUAL){
			sendStringCmd("CB0105");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_TOYOTA_14TUNDRA_AUTO){
			sendStringCmd("CB0106");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Prado){
			sendStringCmd("CB0107");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_TOYOTA_16TACOMA_AUTO){
			sendStringCmd("CB0108");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_TOYOTA_16TACOMA_MANUAL){
			sendStringCmd("CB0109");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_TOYOTA_23_Fortuner_Auto){
			sendStringCmd("CB010A");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_TOYOTA_23_Fortuner_Manual){
			sendStringCmd("CB010B");
		}
	}


	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] data = new byte[4];
		data[0] = (byte)0x82;
		data[1] = 0x02;
		switch (v.getId()) {
			case R.id.air_set_auto:
				data[2] = 0x15;
				break;
			case R.id.air_set_dual:
				 data[2] = 0x10;
				break;
			case R.id.air_set_cycle_btn:
				data[2] = 0x19;
				break;
			case R.id.air_set_back_heat:
				data[2] = 0x14;
				break;
			case R.id.air_set_fornt_heat:
				data[2] = 0x13;
				break;
			case R.id.air_set_fan_add:
				data[2] = 0x0A;
				break;
			case R.id.air_set_fan_dec:
				data[2] = 0x09;
				break;
			case R.id.air_set_ac:
				data[2] = 0x17;
				break;
			case R.id.air_set_wind_mode:
				data[2] = 0x09;
				break;
			case R.id.air_set_air_off_on:
				data[2] = 0x01;
				break;
			case R.id.air_set_left_t_add:
				data[2] = 0x03;
				break;
			case R.id.air_set_left_t_dec:
				data[2] = 0x02;
				break;
			case R.id.air_set_right_t_add:
				data[2] = 0x05;
				break;
			case R.id.air_set_right_t_dec:
				data[2] = 0x04;
				break;
			case R.id.air_set_mode_add:
				data[2]=0x08;
				break;
			case R.id.air_set_mode_sub:
				data[2]=0x07;
				break;
			case R.id.air_set_left_heat:
				data[2]=0x0B;
				break;
			case R.id.air_set_left_chair_wind:
				data[2]=0x0C;
				break;
			case R.id.air_set_right_heat:
				data[2]=0x0D;
				break;
			case R.id.air_set_right_chair_wind:
				data[2]=0x0E;
				break;
			case R.id.air_set_wind_auto:
				data[2]=0x20;
				break;
			case R.id.air_set_eco:
				data[2]=0x21;
				break;
			case R.id.air_set_left_t_dec_rear:
				data[2]=0x26;
				break;
			case R.id.air_set_left_t_add_rear:
				data[2]=0x27;
				break;
			case R.id.air_set_fan_dec_rear:
				data[2]=0x28;
				break;
			case R.id.air_set_fan_add_rear:
				data[2]=0x29;
				break;
			case R.id.air_set_rear:
				data[2]=0x2A;
				break;
			case R.id.air_set_wind_mode_rear:
				data[2]=0x2B;
				break;
			case R.id.air_set_air_off_on_rear:
				data[2]=0x2C;
				break;
			case R.id.air_set_auto_rear:
				data[2]=0x2D;
				break;
		}
		if (event.getAction() == MotionEvent.ACTION_UP) {
			data[3] = 0x00;
			sendCmdToCan(data,data.length);
		}
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			data[3] = 0x01;
			sendCmdToCan(data,data.length);
		}
		return super.callBackOnTouch(v, event);
	}
}
