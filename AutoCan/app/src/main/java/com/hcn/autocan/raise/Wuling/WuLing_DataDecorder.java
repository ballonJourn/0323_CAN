package com.hcn.autocan.raise.Wuling;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import android.content.Context;
import android.os.Message;
import android.provider.Settings;
import android.text.TextUtils;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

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
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import static android.carsource.McuConstant.K_BACKLIGHT;

public class WuLing_DataDecorder extends CanDataBaseDecorder {
	private String TAG = "WuLing_DataDecorder";

	private int mCurMinute = -1;

	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_dual,
			R.id.air_set_fornt_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
	};

	int[] AIR_VISIBLE_ID = {
			R.id.air_set_air_off_on,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_ac_max,
	};

	int[] AIR_INVISIBLE_ID_Auto = {
			R.id.air_set_ac_max,
			R.id.air_set_dual,
			R.id.air_set_fornt_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
	};

	int[] AIR_VISIBLE_ID_Auto = {
			R.id.air_set_air_off_on,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_auto,
	};

	int[] AIR_INVISIBLE_ID_VICTORY = {
			R.id.air_set_dual,
			R.id.air_set_fornt_heat,
			R.id.air_set_auto,
	};

	int[] AIR_VISIBLE_ID_VICTORY = {
			R.id.air_set_air_off_on,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_ion,
			R.id.air_set_ac_max,
	};

	int[] AIR_INVISIBLE_ID_VICTORY_Auto = {
			R.id.air_set_ac_max,
			R.id.air_set_dual,
			R.id.air_set_fornt_heat,
	};

	int[] AIR_VISIBLE_ID_VICTORY_Auto = {
			R.id.air_set_air_off_on,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_ion,
			R.id.air_set_auto,
	};
	public static class SendType {
		public final static int Panorama_Indo = 0x82;
	}

	int[][] Menu = {
			{ R.drawable.can_setting,R.string.main_canset }
	};
	int[][] Menu_Air = {
			{ R.drawable.can_setting,R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
	};

	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	CanbusData_WuLing mCanbusData = null;
	private int mCurSource = CanDataBaseDecorder.POWER_OFF;
	ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();
	public WuLing_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mCanbusData = new CanbusData_WuLing();
		air_obj = new AIR();
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21VICTORY ){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_VICTORY);
			air_obj.setVisibleID(AIR_VISIBLE_ID_VICTORY);
		}else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21VICTORY_Auto ){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_VICTORY_Auto);
			air_obj.setVisibleID(AIR_VISIBLE_ID_VICTORY_Auto);
		}else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21STARS_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22JiaChen_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22XINGCHI_AUTO){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_Auto);
			air_obj.setVisibleID(AIR_VISIBLE_ID_Auto);
		}else {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
			air_obj.setVisibleID(AIR_VISIBLE_ID);
		}
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20MINI_EV){
			mRadarVedioView.SetRadarDisplay(2, true);
		}else{
			mRadarVedioView.SetRadarDisplay(0, true);
		}

		initSetting();

		if(  isAutoAir() ){
			sendStringCmd("83022201");
		}else {
			sendStringCmd("83022202");
		}
	}

	private boolean isAutoAir(){
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22JiaChen_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22XINGCHI_AUTO
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21VICTORY_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21STARS_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3_Auto){
			return  true;
		}
		return false;
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21STARS
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21VICTORY
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21STARS_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21VICTORY_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22JiaChen_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22JiaChen
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22XINGCHI_AUTO
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22XINGCHI) {
			return Menu_Air;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20MINI_EV){
			return null;
		}
		return Menu;
	}

	private byte [] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub
		//20 MINI EV 只有轨迹
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_SGMW_20MINI_EV){
			switch (pData[0]) {
				case 0x7D:
					if(pData[2]==0x08){
						readAngleInfo0x7D(pData);
					}
					break;
			}
			return false;
		}
		// 20 MINI EV END
		switch (pData[0]) {
		case 0x21:
			if ((pData[2] & 0xFF) != 0x21 && (pData[2] & 0xFF) != 0x22
					&& (pData[2] & 0xFF) != 0x24 && (pData[2] & 0xFF) != 0x25) {
				if ((pData[3] & 0xff) == 1) {
					handleSWCPress(pData[2] & 0xFF);
				} else if ((pData[3] & 0xff) == 2) {
					handleSWCContinuePress();
				} else {
					handleSWCRelease(mCurrentSWCKeyCode);
				}
			} else {// 处理旋钮值
				handleKnob(pData);
			}
			break;
		case 0x20:
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			readAirInfo(pData, size);
			airArr = pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x26:
			ReadRearRadarInfo(pData, size);
			break;
		case 0x27:
			ReadFrontRadarInfo(pData, size);
			break;
		case 0x28:
			ReadDoorInfo(pData, size);
			break;
		case 0x30:
			ReadAngleInfo(pData, size);
			break;
		case 0x7F:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case 0x52:
			ReadSettingInfo(pData);
			break;
		case 0x7D:
			readCarInfo(pData, size);
			break;

		}
		NotifyUI(mCanbusData, 0);

		return false;
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		Log.d(TAG,"AccOffOnStatus AccOn="+AccOn+"mCurSource="+mCurSource);
		ModeChangCallBack(mCurSource,"");
		if (AccOn == 1) {
			byte[] requestData = new byte[3];
			requestData[0] = (byte) 0x90;
			requestData[1] = 0x02;
			requestData[2] = 0x24;
			sendCmdToCan(requestData, requestData.length);
		}
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	IMenuItem menuSetting_0x52 = new MenuItem();
	ArrayList<ISettingItem> settingList_0x52 = new ArrayList<ISettingItem>();

	ISettingItem item_0x00 = new SettingItem();
	ISettingItem item_0x01 = new SettingItem();
	ISettingItem item_0x02 = new SettingItem();
	ISettingItem item_0x03 = new SettingItem();
	ISettingItem item_0x04 = new SettingItem();
	ISettingItem item_0x05 = new SettingItem();
	ISettingItem item_0x06 = new SettingItem();
	ISettingItem item_0x07 = new SettingItem();
	ISettingItem item_0x08 = new SettingItem();
	ISettingItem item_0x09 = new SettingItem();
	ISettingItem item_0x0A = new SettingItem();
	ISettingItem item_0x0B = new SettingItem();
	ISettingItem item_0x0C = new SettingItem();
	ISettingItem item_0x0D = new SettingItem();
	ISettingItem item_0x0E = new SettingItem();
	ISettingItem item_0x0F = new SettingItem();
	ISettingItem item_0x10 = new SettingItem();
	ISettingItem item_0x11 = new SettingItem();
	ISettingItem item_0x12 = new SettingItem();
	ISettingItem item_0x13 = new SettingItem();
	ISettingItem item_0x14 = new SettingItem();
	ISettingItem item_0x15 = new SettingItem();

	ISettingItem item_0x16 = new SettingItem();
	ISettingItem item_0x17 = new SettingItem();
	ISettingItem item_0x18 = new SettingItem();
	ISettingItem item_0x19 = new SettingItem();
	ISettingItem item_0x1A = new SettingItem();
	ISettingItem item_0x1B = new SettingItem();
	ISettingItem item_0x1C = new SettingItem();
	ISettingItem item_0x1D = new SettingItem();
	ISettingItem item_0x1E = new SettingItem();
	ISettingItem item_0x1F = new SettingItem();
	ISettingItem item_0x20 = new SettingItem();
	ISettingItem item_0x21 = new SettingItem();

	ISettingItem item_0x22 = new SettingItem();
	private void initSetting() {
		String[][] str_0x00 = { { getStr(R.string.default_all)},
				{ "83020001"}
		};
		item_0x00.setItemTitle(getStr(R.string.hw_chAn_reset));
		item_0x00.setItemDialogStr(str_0x00);
		item_0x00.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		String[][]  str_0x01= { { getStr(R.string.open), getStr(R.string.close) },
				{ "83020101", "83020102" }
		};
		item_0x01.setItemTitle(getStr(R.string.rear_mirror_auto_fold));
		item_0x01.setItemDialogStr(str_0x01);
		String[][]  str_0x02 = { { getStr(R.string.tpms_reset_status)},
				{ "83020201"}
		};
		item_0x02.setItemTitle(getStr(R.string.tyre_monitor));
		item_0x02.setItemDialogStr(str_0x02);
		item_0x02.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		String[][] str_0x03 = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83020301", "83020302" }
		};
		item_0x03.setItemTitle(getStr(R.string.scene_mode_rain_snow));
		item_0x03.setItemDialogStr(str_0x03);
		String[][] str_0x04 = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83020401", "83020402" }
		};
		item_0x04.setItemTitle(getStr(R.string.scene_mode_smoking));
		item_0x04.setItemDialogStr(str_0x04);
		String[][] str_0x05 = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83020501", "83020502" }
		};
		item_0x05.setItemTitle(getStr(R.string.scene_mode_cool));
		item_0x05.setItemDialogStr(str_0x05);
		String[][] str_0x06 = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83020601", "83020602" }
		};
		item_0x06.setItemTitle(getStr(R.string.scene_mode_warm));
		item_0x06.setItemDialogStr(str_0x06);
		String[][] str_0x07 = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83020701", "83020702" }
		};
		item_0x07.setItemTitle(getStr(R.string.window_remote_control));
		item_0x07.setItemDialogStr(str_0x07);
		String[][] str_0x08 = { { getStr(R.string.kmrAutoDoor), getStr(R.string.kmrAutoDoorE) },
				{ "83020801", "83020802" }
		};
		item_0x08.setItemTitle(getStr(R.string.unlock_remote_active_entry));
		item_0x08.setItemDialogStr(str_0x08);
		String[][] str_0x09 = { { getStr(R.string.close),getStr(R.string.kmrAutoDoor), getStr(R.string.kmrAutoDoorE) },
				{ "83020901", "83020902", "83020903" }
		};
		item_0x09.setItemTitle(getStr(R.string.unlock_automatically));
		item_0x09.setItemDialogStr(str_0x09);
		String[][] str_0x0A = { { getStr(R.string.flash_light), getStr(R.string.car_blow_and_lighting) },
				{ "83020A01", "83020A02" }
		};
		item_0x0A.setItemTitle(getStr(R.string.lock_reminder));
		item_0x0A.setItemDialogStr(str_0x0A);
		String[][] str_0x0B = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83020B01", "83020B02" }
		};
		item_0x0B.setItemTitle(getStr(R.string.auto_trip_lock));
		item_0x0B.setItemDialogStr(str_0x0B);
		String[][] str_0x0C = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83020C01", "83020C02" }
		};
		item_0x0C.setItemTitle(getStr(R.string.rs_cherry_TurnLight));
		item_0x0C.setItemDialogStr(str_0x0C);
		String[][] str_0x0D = { { getStr(R.string.DF_10min),getStr(R.string.DF_20min), getStr(R.string.DF_30min) },
				{ "83020D01", "83020D02", "83020D03" }
		};
		item_0x0D.setItemTitle(getStr(R.string.item_inside_light_time));
		item_0x0D.setItemDialogStr(str_0x0D);
		String[][] str_0x0E = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83020E01", "83020E02" }
		};
		item_0x0E.setItemTitle(getStr(R.string.Welcome));
		item_0x0E.setItemDialogStr(str_0x0E);
		String[][] str_0x0F = {{"30s","50s","75s" },
				{ "83020F01", "83020F02", "83020F03" }
		};
		String[][] str_0x0F_stars = {{"15s","30s","60s" },
				{ "83020F01", "83020F02", "83020F03" }
		};
		item_0x0F.setItemTitle(getStr(R.string.rs_hm_follow_home_time));
		if(AutoCanBusType.eCBT_RAISE_SGMW_21STARS == CanApp.getCanBusType()){
			item_0x0F.setItemDialogStr(str_0x0F);
		}else {
			item_0x0F.setItemDialogStr(str_0x0F_stars);
		}
		String[][] str_0x10 = { { getStr(R.string.double_flash), getStr(R.string.double_flashing_whistle) },
				{ "83021001", "83021002" }
		};
		item_0x10.setItemTitle(getStr(R.string.hw_chAn_find_car));
		item_0x10.setItemDialogStr(str_0x10);
		String[][] str_0x11 = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83021101", "83021102" }
		};
		item_0x11.setItemTitle(getStr(R.string.wiper_repair_function));
		item_0x11.setItemDialogStr(str_0x11);
		String[][] str_0x12 = { { "30KM/H","35KM/H","40KM/H","45KM/H","50KM/H","55KM/H"
				,"60KM/H","65KM/H","70KM/H","75KM/H","80KM/H" },
				{ "83021201", "83021202","83021203", "83021204","83021205", "83021206"
				,"83021207", "83021208","83021209", "8302120A","8302120B"}
		};
		item_0x12.setItemTitle(getStr(R.string.adaptive_cruise_speed));
		item_0x12.setItemDialogStr(str_0x12);
		String[][] str_0x13 = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83021301", "83021302" }
		};
		item_0x13.setItemTitle(getStr(R.string.wiper_repair_function));
		item_0x13.setItemDialogStr(str_0x13);
		String[][] str_0x14 = { { getStr(R.string.hw_gm_high), getStr(R.string.hw_gm_mid), getStr(R.string.hw_gm_low) },
				{ "83021401", "83021402", "83021403" }
		};
		item_0x14.setItemTitle(getStr(R.string.anti_collision_warning_sensitivity));
		item_0x14.setItemDialogStr(str_0x14);
		String[][] str_0x15 = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83021501", "83021502" }
		};
		item_0x15.setItemTitle(getStr(R.string.RH_AutoParkingSystem));
		item_0x15.setItemDialogStr(str_0x15);
		String[][] str_0x16 = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83021601", "83021602" }
		};
		item_0x16.setItemTitle(getStr(R.string.remote_control_up_window));
		item_0x16.setItemDialogStr(str_0x16);
		String[][] str_0x17 = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83021701", "83021702" }
		};
		item_0x17.setItemTitle(getStr(R.string.close_windows_automatically));
		item_0x17.setItemDialogStr(str_0x17);
		String[][] str_0x18 = { { getStr(R.string.NormalMode), getStr(R.string.ComfortMode), getStr(R.string.SportMode) },
				{ "83021801", "83021802", "83021803" }
		};
		item_0x18.setItemTitle(getStr(R.string.str_eps_setting_mode));
		item_0x18.setItemDialogStr(str_0x18);
		String[][] str_0x19 = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83021901", "83021902" }
		};
		item_0x19.setItemTitle(getStr(R.string.eco_mode));
		item_0x19.setItemDialogStr(str_0x19);
		String[][] str_0x1A = { { getStr(R.string.close), getStr(R.string.open), getStr(R.string.str_atmosphere_model_auto) },
				{ "83021A01", "83021A02", "83021A03" }
		};
		item_0x1A.setItemTitle(getStr(R.string.main_atmosphere));
		item_0x1A.setItemDialogStr(str_0x1A);
		String[][] str_0x1B = { { getStr(R.string.str_fixed_mode), getStr(R.string.str_random_pattern), getStr(R.string.hw_jh_drive_mode) },
				{ "83021B01", "83021B02", "83021B03" }
		};
		item_0x1B.setItemTitle(getStr(R.string.str_atmosphere_model));
		item_0x1B.setItemDialogStr(str_0x1B);
		item_0x1C.setItemTitle(getStr(R.string.AmbientLightColor));
		item_0x1C.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_0x1C.setShowValue("0");
		item_0x1D.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
		item_0x1D.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_0x1D.setShowValue("0");
		String[][] str_0x1E = { { getStr(R.string.close), getStr(R.string.open) },
				{ "83021E01", "83021E02" }
		};
		item_0x1E.setItemTitle(getStr(R.string.str_ambient_breathing));
		item_0x1E.setItemDialogStr(str_0x1E);
		String[][] str_0x1F = { { getStr(R.string.str_soft_shimmer), getStr(R.string.str_dynamic_colorful),
				getStr(R.string.str_all_random), getStr(R.string.str_preference_random)},
				{ "83021F01", "83021F02", "83021F03", "83021F04" }
		};
		item_0x1F.setItemTitle(getStr(R.string.str_ambient_random_pattern));
		item_0x1F.setItemDialogStr(str_0x1F);
		item_0x20.setItemTitle(getStr(R.string.str_ambient_random_time));
		item_0x20.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_0x20.setShowValue("5");
		String[][] str_0x21 = { { getStr(R.string.close), getStr(R.string.str_cocked),getStr(R.string.open) },
				{ "83022100", "83022164", "830221C8" }
		};
		item_0x21.setItemTitle(getStr(R.string.skylight));
		item_0x21.setItemDialogStr(str_0x21);

		int value = Settings.System.getInt(mServiceContext.getContentResolver(),key_left_right_turn,0);
		item_left_right_turn.setItemDialogStr(left_right_turn);
		item_left_right_turn.setItemIndex(value);
		mLeftRightCheck = value;
		item_left_right_turn.setItemTitle(getStr(R.string.str_left_right_video_check));
		item_left_right_turn.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

		settingList_0x52.clear();
		settingList_0x52 = addToSettingItem(settingList_0x52, item_0x00);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_BJ530) {
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x01);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_19BJ730
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3_Auto
		) {
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x02);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3_Auto) {
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x03);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x04);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x05);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x06);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x07);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x08);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x09);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0A);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0B);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0C);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0D);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0E);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0F);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x10);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x11);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x12);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x13);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x14);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x15);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21STARS
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21STARS_Auto ) {
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x01);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x03);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x04);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x05);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x06);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x07);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x08);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x09);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0A);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0B);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0D);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0F);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x10);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x11);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x16);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x17);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x18);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x19);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x1A);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x1B);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x1C);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x1D);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x1E);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x1F);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x20);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x21);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21VICTORY
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21VICTORY_Auto) {
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x01);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x03);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x04);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x05);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x06);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x07);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x08);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x09);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0A);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0B);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0C);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0D);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0E);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0F);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x10);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x11);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x13);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x14);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x15);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x16);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x17);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x18);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x21);
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22JiaChen_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22JiaChen){
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x01);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x02);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x03);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x04);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x05);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x06);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x07);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x08);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x09);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0A);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0B);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0D);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0E);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0F);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x10);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x11);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x16);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x17);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x18);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x19);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x21);
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22XINGCHI
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22XINGCHI_AUTO){
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x01);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x03);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x04);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x05);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x06);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x07);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x08);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x09);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0A);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0B);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0D);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0E);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x0F);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x10);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x11);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x19);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x21);
			settingList_0x52 = addToSettingItem(settingList_0x52, item_0x22);
		}

		settingList_0x52 = addToSettingItem(settingList_0x52,item_left_right_turn);
		menuSetting_0x52.setMenuTitle(getStr(R.string.original_vehicle_setting));
		menuSetting_0x52.setSettingItem(settingList_0x52);

		allMenu = addToMenu(allMenu, menuSetting_0x52);
	}
	private void ReadSettingInfo(byte[] pData) {
		switch (pData[2]&0xff) {
			case 0x00:
				item_0x00.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x01:
				item_0x01.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x02:
				item_0x02.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x03:
				item_0x03.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x04:
				item_0x04.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x05:
				item_0x05.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x06:
				item_0x06.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x07:
				item_0x07.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x08:
				item_0x08.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x09:
				item_0x09.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x0A:
				item_0x0A.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x0B:
				item_0x0B.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x0C:
				item_0x0C.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x0D:
				item_0x0D.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x0E:
				item_0x0E.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x0F:
				item_0x0F.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x10:
				item_0x10.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x11:
				item_0x11.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x12:
				item_0x12.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x13:
				item_0x13.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x14:
				item_0x14.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x15:
				item_0x15.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x16:
				item_0x16.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x17:
				item_0x17.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x18:
				item_0x18.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x19:
				item_0x19.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x1A:
				item_0x1A.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x1B:
				item_0x1B.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x1C:
				item_0x1C.setShowValue( ((pData[3] & 0xFF) - 1) + "" );
				break;
			case 0x1D:
				item_0x1D.setShowValue( ((pData[3] & 0xFF) - 1) + "" );
				break;
			case 0x1E:
				item_0x1E.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x1F:
				item_0x1F.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			case 0x20:
				item_0x20.setShowValue( ((pData[3] & 0xFF) - 1) + "");
				break;
			case 0x21:
				item_0x21.setItemIndex((pData[3] & 0xFF) - 1);
				break;
			default:
					break;
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[0]);
	}

	private void readAirInfo(byte[] pData, int size){
		air_obj.setIon(Util.getData(pData[2],7));
		air_obj.AC(Util.getData(pData[2],6,6));
		if(Util.getData(pData[2],4,5) == 1) {
			air_obj.cycleMode(1);
		}else if(Util.getData(pData[2],4,5) == 0) {
			air_obj.cycleMode(2);
		}
		air_obj.autoMode(Util.getData(pData[2],3,3));
		air_obj.dual(Util.getData(pData[2],2,2));
		air_obj.rearDisFog(Util.getData(pData[2],1,1));
		if( Util.getData(pData[2],0,0) == 1){
			air_obj.ACMax(2);
		}else {
			air_obj.ACMax(0);
		}
		air_obj.windMode(dealWindMode(pData[3]));
		air_obj.windLevelMax(6);
		air_obj.windLevel(Util.getData(pData[4],0,3));
		if(air_obj.getWind_level() == 0) {
			air_obj.airPower(0);
		}else {
			air_obj.airPower(1);
		}
		air_obj.setLeftTemp(getAirTemp(pData[5]&0xFF));
		air_obj.setRightTemp(getAirTemp(pData[6]&0xFF));

		air_obj.leftChairHeat(Util.getData(pData[4],4,7));
		air_obj.rightChairHeat(Util.getData(pData[4],4,7));

		if ( ((air_obj.getPowerFlag() > 0) || (air_obj.getWind_level()>0))
				&& CanApp.air_show ) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}

	}

	private String getAirTemp(int data) {
		String tTemp = "_._";
		if(data == 0) {
			tTemp = "_._";
		}else if(data == 0xFE) {
			tTemp = "LO";
		}else if(data == 0xFF) {
			tTemp = "HI";
		}else {
				tTemp = data*0.5f + "℃";
		}
		return tTemp;
	}

	private int dealWindMode(int data) {
		switch(data) {
			case 0x00:
				return 0;
			case 0x01:
				return MyContants.WM_PARALLEL;
			case 0x02:
				return MyContants.WM_DOWN;
			case 0x03:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x04:
				return MyContants.WM_UP_DOWN;
			case 0x05:
				return MyContants.WM_UP;

		}
		return 0;
	}

	private void handleKnob(byte[] pData) {
		if ((pData[2] & 0xFF) == 0x21) {
			for (int i = 0; i < (pData[3] & 0xFF); i++) {
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
			}
		} else if ((pData[2] & 0xFF) == 0x22) {
			for (int i = 0; i < (pData[3] & 0xFF); i++) {
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			}
		} else if ((pData[2] & 0xFF) == 0x24) {
			for(int i=0; i<(pData[3] & 0xFF); i++){
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CCW);
			}
		} else if ((pData[2] & 0xFF) == 0x25) {
			for(int i=0; i<(pData[3] & 0xFF); i++){
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CW);
			}
		}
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
			//20250218 售后客户要求添加雷达弹窗
			 mRadarView.Refresh(2500);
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

		if (mbackCarStatus == START) {

			mRadarVedioView.RefreshUpdata();
		} else {
			//20250218 售后客户要求添加雷达弹窗
			 mRadarView.Refresh(2500);
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}

	}

	private int GetRadarLevel(int data, int max) {

		int level = 0;

		if (max == 3) {
			if (data == 0) {
				level = 8;
			} else if (data == 1) {
				level = 7;
			} else if (data == 2) {
				level = 4;
			}
		} else {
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
		short tmpdata = (short) (((pData[3] & 0xFF) << 8) + (pData[2] & 0xFF));
		// short tmpdata = 100; 
		if (tmpdata > 0) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 0x2410);
		} else {
			direction = 1;
			eps = (int) ((-tmpdata * 54.0) / 0x2410);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}

	private void ReadDoorInfo(byte[] pData, int size) {

		mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);
		mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
		mDoorView.mRear = Util.getData(pData[2], 3, 3);
		mDoorView.mFront = Util.getData(pData[2], 2, 2);

		Log.d(TAG, "mFrontLeft:" + mDoorView.mFrontLeft);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		Log.d(TAG, "nIsHasOneOpen:" + nIsHasOneOpen);
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			mDoorView.RefreshWithoutTimeout();
		}
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	public void handlePanelPress(int keycode) {
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
		case 0x01:
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x02:
		case 0x04:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x03:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x05:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		}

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
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x09:
		case 0x0E:
		case 0x29:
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
		case 0x0B:
		case 0x2E:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0C:
		case 0x2F:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0D:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x0F:
			if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			}else if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x20:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x23:	//Sel
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x26:
		case 0x27:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x28:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x2A:	//DISP
			mCurrentSWCKeyCode = K_BACKLIGHT;
			break;
		case 0x2B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
			break;
		case 0x2C:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x2D:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x30:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x31:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x32:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
			break;

			default:
				break;
		}

	}

	@Override
	public void handleSWCRelease(int keycode) {
		Log.d(TAG, "handleSWCRelease");
		if (mCurrentSWCKeyCode == 0) {
			return;
		}
		if (!mbSWCLongPress) {
			if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) {
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			} else {
				PerformSWCKey(mCurrentSWCKeyCode);
			}
		}
		mbSWCLongPress = false;
		mHandler.removeMessages(SWC_LONG_PRESS);

		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	boolean isRing = true;
	@Override
	public void BtInfo(int type) {
		super.BtInfo(type);
			byte[] pData = new byte[50];
			pData[0] = (byte) 0xC0;
			pData[2] = 0x05;
			Log.d(TAG, "BtInfo type :"+type + "  BTinfo.state :"+ BTinfo.state
					+"   BTinfo2.bt_status="+BTinfo2.bt_status);
			if (type == 3 || type == 5) {//无电话连通
				if (BTinfo.state == 0) {		//未接蓝牙：BTinfo.state = 0，type=3
					pData[3] = (byte) 0x80;				//0x80 表示电话未连接（仅断开蓝牙时发）
				} else {						//已接蓝牙，BTinfo.state= 3，type=5
					pData[3] = (byte) 0x81;				//0x81 表示电话已连接（仅连接蓝牙时发）
				}
			}
			if (type == 4 || type == 6 || type == 2) {//电话连接
				switch (BTinfo2.bt_status) {
					case BTinfo2.CALL_STATE_RINGING:
						isRing = true;
						pData[3] = 0x01;					//0x01 表示来电
						break;
					case BTinfo2.CALL_STATE_DIALING:
						isRing = false;
						pData[3] = 0x03;					//0x03 表示去电
						break;
					case BTinfo2.CALL_STATE_INCALL:
						if(isRing) {
							pData[3] = 0x02;				//0x02 表示接通电话（通话中）
						}else {
							pData[3] = 0x04;				//0x04 表示拨通电话（通话中）
						}
						break;
				}
			}
			
			pData[4] = 0x12;
			byte[] tempByteArray = null;
			Log.d(TAG, "mBTCALLUser :"+BTinfo.mBTCALLUser + "  mBTCALLNumber:"+ BTinfo.mBTCALLNumber);
			try {
				if (!TextUtils.isEmpty(BTinfo.mBTCALLUser) && !"".equals(BTinfo.mBTCALLUser)) {
					Log.d(TAG, "aaa");
					pData[5] = 0x01;
					tempByteArray = new byte[BTinfo.mBTCALLUser.getBytes("utf-8").length];
					tempByteArray = BTinfo.mBTCALLUser.getBytes("utf-8");
					pData[6] = (byte) tempByteArray.length;
					for (int i = 0; i < tempByteArray.length; i++) {
						pData[i + 7] = tempByteArray[i];
					}
					pData[1] = (byte) (tempByteArray.length + 7);
					sendCmdToCan(pData, pData.length);
				} 
				if (!TextUtils.isEmpty(BTinfo.mBTCALLNumber) && !"".equals(BTinfo.mBTCALLNumber)) {
					Log.d(TAG, "bbb");
					pData[5] = 0x02;
					tempByteArray = new byte[BTinfo.mBTCALLNumber
							.getBytes("utf-8").length];
					Log.d(TAG, "length:"+tempByteArray.length);
					pData[6] = (byte) tempByteArray.length;
					
					tempByteArray = BTinfo.mBTCALLNumber.getBytes("utf-8");
					
					for (int i = 0; i < tempByteArray.length; i++) {
						pData[i + 7] = tempByteArray[i];
					}
					pData[1] = (byte) (tempByteArray.length + 7);
					sendCmdToCan(pData, pData.length);
				} 
				if((TextUtils.isEmpty(BTinfo.mBTCALLNumber) || "".equals(BTinfo.mBTCALLNumber))
						&& (TextUtils.isEmpty(BTinfo.mBTCALLUser) || "".equals(BTinfo.mBTCALLUser))){
					Log.d(TAG, "ccc");
					pData[5] = 0x00;
					pData[6] = 0;
					pData[1] = 4;
					sendCmdToCan(pData, pData.length);
				}
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
			Log.d(TAG, "pData[6]:"+pData[6]);
			
	}

	private void sendMediaInfo() {
			byte[] sendData = new byte[40];

			sendData[0] = (byte) 0xC0;
			sendData[2] = 0x08;
			sendData[3] = 0x12;
			sendData[4] = 0x02;

			byte[] temArray = null;
			int i = 0;
			if (MediaInfo.mUpdateType == 0) {

				try {
					if (MediaInfo.MediaInfo_mTitle.getBytes("UTF-8").length != 0) {
						temArray = new byte[MediaInfo.MediaInfo_mTitle
								.getBytes("UTF-8").length];
						try {
							if (temArray != null) {
								temArray = MediaInfo.MediaInfo_mTitle
										.getBytes("UTF-8");
							}
						} catch (UnsupportedEncodingException e) {
							// // TODO Auto-generated catch block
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

				int arrayLength = 0;
				if (temArray.length > 25) {
					arrayLength = 25;
				} else {
					arrayLength = temArray.length;
				}
				for (i = 0; i < arrayLength; i++) {
					sendData[i + 6] = temArray[i];
				}

				int length = arrayLength + 4;
				sendData[1] = (byte) length;
				sendData[5] = (byte) temArray.length;
				if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
					sendCmdToCan(sendData, sendData.length);
				}
		}
	}

	@Override
	public void ModeChangCallBack(int arg0, String arg1) {
			byte[] pData = new byte[10];
			mCurSource = arg0;
			switch (arg0) {
			case AppMode.TUNER:
				RadioInfo();
				return;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				sendMediaInfo();
				return;
			case AppMode.DVD:
				break;
			case AppMode.TV:
				break;
			case AppMode.NAVI:
				break;
			case AppMode.IPOD:
				break;
			case AppMode.AUX:
				pData[2] = 0x07;
				break;
			case AppMode.FRONT_AUX:
				break;

			case AppMode.BTA2DP:
				pData[2] = 0x0b;
				break;
			case AppMode.BTHFP:

				break;
			case CanDataBaseDecorder.POWER_OFF:
				break;
			default:
				break;
			}

			pData[0] = (byte) 0xC0;

			pData[1] = (byte) 0x01;

			sendCmdToCan(pData, pData.length);
	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_WuLing();
		}
		return mCanbusData;
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
			sendMediaInfo();
	}

	@Override
	public void TimeChangCallBack() {
		Time t = new Time();
		t.setToNow();
		if (mCurMinute != t.minute) {
			mCurMinute = t.minute;
			SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
		}
		if (t.second % 0x03 == 0) {
			byte[] carTypeData = new byte[4];
			carTypeData[0] = (byte) 0xEE;
			carTypeData[1] = 0x02;
			carTypeData[2] = 0x04;
			carTypeData[3] = 0x00;	//默认
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3_Auto) {
				carTypeData[3] = 0x01;
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21STARS
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21STARS_Auto
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22JiaChen_Auto
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22JiaChen
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22XINGCHI
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_22XINGCHI_AUTO){
				carTypeData[3] = 0x02;
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21VICTORY
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SGMW_21VICTORY_Auto){
				carTypeData[3] = 0x03;
			}
			sendCmdToCan(carTypeData, carTypeData.length);
		}
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		/*switch (wParam) {
		case canBusSendTimeSetData:
			byte[] pData = new byte[5];
			pData[0] = (byte) 0x82;
			pData[1] = (byte) 0x03;
			Time t = new Time();
			t.setToNow();

			pData[2] = (byte) t.hour; // // 0-23
			pData[3] = (byte) t.minute;
			pData[4] = (byte) mCanbusData.m_bLanguage;
			sendCmdToCan(pData, pData.length);

			break;
		}*/
		return super.SendData(wParam, lParamH, lParamL);

	}

	@Override
	public void RequestData() {
		byte[] pData = new byte[3];
		pData[0] = (byte) 0x90;
		pData[1] = 0x02;
		pData[2] = 0x26;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x27;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x28;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x30;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x52;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x7F;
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
	public boolean RadioInfo() {
			byte[] pData = new byte[15];
			if (RadioInfoData.RadioInfo_band == 0) {
				pData[3] = 0x01;

			} else if (RadioInfoData.RadioInfo_band == 1) {
				pData[3] = 0x02;

			} else if (RadioInfoData.RadioInfo_band == 2) {
				pData[3] = 0x03;

			} else if (RadioInfoData.RadioInfo_band == 3) {
				pData[3] = 0x11;

			} else if (RadioInfoData.RadioInfo_band == 4) {
				pData[3] = 0x12;

			}
			pData[0] = (byte) 0xC0;
			pData[1] = (byte) 0x05;
			pData[2] = (byte) 0x01;
			pData[4] = (byte) (RadioInfoData.RadioInfo_Freq & 0xFF);
			pData[5] = (byte) ((RadioInfoData.RadioInfo_Freq >> 8) & 0xFF);
			pData[6] = (byte) RadioInfoData.RadioInfo_FreqNum;

			if (mCurSource == AppMode.TUNER) {
				Log.d(TAG, "send data success");
				sendCmdToCan(pData, pData.length);
			}
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub

	}

	@Override
	public IAir getAirBean() {
		if(air_obj==null) {
			air_obj=new AIR();
		}
		return air_obj;
	}

	@Override
	public CanAirWindowDisp getAirWindow() {
		if(mAirView==null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte[] cmdByte = new byte[4];
		cmdByte[0] = (byte) 0xA8;
		cmdByte[1] = (byte) 0x02;
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				cmdByte[2] = 0x00;
				break;
			case R.id.air_set_ac:
				cmdByte[2] = 0x01;
				break;
			case R.id.air_set_auto:
				cmdByte[2] = 0x02;
				break;
			case R.id.air_set_wind_up:
				cmdByte[2] = 0x06;
				break;
			case R.id.air_set_wind_palle:
				cmdByte[2] = 0x07;
				break;
			case R.id.air_set_wind_pall_down:
				cmdByte[2] = 0x08;
				break;
			case R.id.air_set_wind_down:
				cmdByte[2] = 0x09;
				break;
			case R.id.air_set_wind_up_down:
				cmdByte[2] = 0x0A;
				break;
			case R.id.air_set_fan_add:
				cmdByte[2] = 0x0B;
				break;
			case R.id.air_set_fan_dec:
				cmdByte[2] = 0x0C;
				break;
			case R.id.air_set_left_t_add:
				cmdByte[2] = 0x0D;
				break;
			case R.id.air_set_left_t_dec:
				cmdByte[2] = 0x0E;
				break;
			case R.id.air_set_right_t_add:
				cmdByte[2] = 0x0F;
				break;
			case R.id.air_set_right_t_dec:
				cmdByte[2] = 0x10;
				break;
			case R.id.air_set_cycle_btn:
				cmdByte[2] = 0x15;
				break;
			case R.id.air_set_ac_max:
				cmdByte[2] = 0x16;
				break;
			case R.id.air_set_back_heat:
				cmdByte[2] = 0x17;
				break;
			case R.id.air_set_ion:
				cmdByte[2] = 0x18;
				break;
			case R.id.air_set_left_heat:
			case R.id.air_set_right_heat:
				cmdByte[2] = 0x19;
				break;
			default:
				break;
		}
		if( v.getId() == R.id.air_set_left_heat || v.getId() == R.id.air_set_right_heat ){
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				int level = air_obj.getLeftChairHeat() + 1;
				if( level >= 4){
					cmdByte[3] = 0x00;
				}else {
					cmdByte[3] = (byte) level;
				}
				sendCmdToCan(cmdByte, cmdByte.length);
			}
		}else {
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
				sendCmdToCan(cmdByte, cmdByte.length);
			}else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
				sendCmdToCan(cmdByte, cmdByte.length);
			}
		}

		cmdByte = null;
		return super.callBackOnTouch(v, event);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null) {
			return;
		}
		if(imageID == R.drawable.can_setting){
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}else if(imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
	}

	//左右转向开关 纳智捷车型处理左右视
	private ISettingItem item_left_right_turn = new SettingItem();
	private String key_left_right_turn="wl_left_right_turn";
	private String[][]  left_right_turn=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	private boolean is_left_turn;
	private boolean is_right_turn;
	private int mLeftRightCheck = 0;
	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_left_right_video_check))) {
			item_left_right_turn.setItemIndex(which);
			Settings.System.putInt(mServiceContext.getContentResolver(),key_left_right_turn,which);
			mLeftRightCheck = which;
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}
	private void readCarInfo(byte[] pData, int size){
		switch(pData[2]){
			case 0x01:
				//售后20200727
				//睿志诚_车辆信息_串口通讯协议V3.4.pdf 实现左右转向检测
				//有些车不支持 左右视图 但是又有转向信息，需要增加开关判断
				if(mLeftRightCheck!=1){
					return ;
				}
				//处理 灯光信息里面的左右转向
				if(pData[2]==0x01){
					//左 转向
					if(Util.getData(pData[3],4,4)==1){
						is_left_turn=true;
						handle360Video(true);
					}else {
						is_left_turn=false;
						if(!is_right_turn){
							handle360Video(false);
						}
					}
					//右转向
					if(Util.getData(pData[3],3,3)==1){
						is_right_turn=true;
						handle360Video(true);
					}else {
						is_right_turn=false;
						if(!is_left_turn){
							handle360Video(false);
						}
					}

				}
				break;
		}
	}


	private void readAngleInfo0x7D(byte[] pData){
		int direction;
		int eps = Util.get2byteToInt(pData[4], pData[3]);
		if(Util.getData(pData[4],7) == 0){
			direction = -1;
			eps = eps/10;
		}else{
			direction = 1;
			eps = (65536 - eps)/10;
		}
		if(eps > 54){
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}


	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		super.callBackSetClickLeft(iSettingItem);
		int value = Integer.parseInt(iSettingItem.getShowValue());
		byte[] cmdByte = new byte[4];
		cmdByte[0] = (byte)0x83;
		cmdByte[1] = (byte)0x02;
		cmdByte[2] = (byte)0x00;
		cmdByte[3] = (byte)0x00;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.AmbientLightColor))){
			if(value > 0){
				value --;
			}
			iSettingItem.setShowValue(value + "");
			cmdByte[2] = (byte) 0x1C;
			cmdByte[3] = (byte) value;
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_chAn_atmos_light))){
			if(value > 0){
				value --;
			}
			iSettingItem.setShowValue(value + "");
			cmdByte[2] = (byte) 0x1D;
			cmdByte[3] = (byte) value;
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_ambient_random_time))){
			if(value > 5){
				value --;
			}
			iSettingItem.setShowValue(value + "");
			cmdByte[2] = (byte) 0x20;
			cmdByte[3] = (byte) value;
		}
	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		super.callBackSetClickRight(iSettingItem);
		int value = Integer.parseInt(iSettingItem.getShowValue());
		byte[] cmdByte = new byte[4];
		cmdByte[0] = (byte)0x83;
		cmdByte[1] = (byte)0x02;
		cmdByte[2] = (byte)0x00;
		cmdByte[3] = (byte)0x00;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.AmbientLightColor))){
			if(value < 0xfD){
				value ++;
			}
			iSettingItem.setShowValue(value + "");
			cmdByte[2] = (byte) 0x1C;
			cmdByte[3] = (byte) value;
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_chAn_atmos_light))){
			if(value < 64){
				value ++;
			}
			iSettingItem.setShowValue(value + "");
			cmdByte[2] = (byte) 0x1D;
			cmdByte[3] = (byte) value;
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_ambient_random_time))){
			if(value < 14){
				value ++;
			}
			iSettingItem.setShowValue(value + "");
			cmdByte[2] = (byte) 0x20;
			cmdByte[3] = (byte) value;
		}
	}

	//语音控制 用的是这份协议 睿志诚_车辆信息_串口通讯协议V4.1
	@Override
	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key) {
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
				sendStringCmd("EF037D0101");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
				sendStringCmd("EF037D0100");
				break;
			case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:

				break;
			case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:

				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:

				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:

				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:

				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:

				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:

				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:

				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:

				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:

				break;
			case VoiceCtrlContants.AIR_OPEN_AIR:
				sendStringCmd("EF037D4001");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR:
				sendStringCmd("EF037D4000");
				break;
			case VoiceCtrlContants.AIR_OPEN_AC:
				sendStringCmd("EF037D4101");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AC:
				sendStringCmd("EF037D4100");
				break;
			case VoiceCtrlContants.AIR_FAN_ADD:
				sendStringCmd("EF037D4481");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC:
				sendStringCmd("EF037D4480");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
				sendStringCmd("EF047D450080");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
				sendStringCmd("EF047D450081");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
				sendStringCmd("EF047D450180");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
				sendStringCmd("EF047D450181");
				break;
			case VoiceCtrlContants.AIR_OPEN_AUTO:

				break;
			case VoiceCtrlContants.AIR_CLOSE_AUTO:

				break;
			case VoiceCtrlContants.AIR_INNER_CYCLE:
				sendStringCmd("EF037D4200");
				break;
			case VoiceCtrlContants.AIR_OUT_CYCLE:
				sendStringCmd("EF037D4201");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
				sendStringCmd("EF037D4701");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
				sendStringCmd("EF037D4700");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
				sendStringCmd("EF037D4801");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
				sendStringCmd("EF037D4800");
				break;
			case VoiceCtrlContants.AIR_OPEN_DUAL:

				break;
			case VoiceCtrlContants.AIR_CLOSE_DUAL:

				break;
			case VoiceCtrlContants.AIR_PALL_WIND_MODE:
				sendStringCmd("EF037D4301");
				break;
			case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
				sendStringCmd("EF037D4302");
				break;
			case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
				sendStringCmd("EF037D4303");
				break;
			case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
				sendStringCmd("EF037D4304");
				break;
			case VoiceCtrlContants.AIR_OPEN_WINDOW_ROLLER:
				sendStringCmd("EF037D0301");
				break;
			case VoiceCtrlContants.AIR_CLOSE_WINDOW_ROLLER:
				sendStringCmd("EF037D0300");
				break;
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW_TILT:
				sendStringCmd("EF037D0401");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW_TILT:
				sendStringCmd("EF037D0401");
				break;
			case VoiceCtrlContants.AIR_COLD_MODE:
				sendStringCmd("EF037D4101");
				break;
			case VoiceCtrlContants.AIR_HEAT_MODE:
				sendStringCmd("EF037D4B01");
				break;

		}
	}
}
