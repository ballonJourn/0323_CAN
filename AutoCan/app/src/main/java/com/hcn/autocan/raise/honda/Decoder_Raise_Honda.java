package com.hcn.autocan.raise.honda;

import static android.carsource.McuConstant.K_AUX_IN;
import static android.carsource.McuConstant.K_BACK;
import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_BAND;
import static android.carsource.McuConstant.K_MUSIC;
import static android.carsource.McuConstant.K_NAVI;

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

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.FrontRadarWindow;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.raise.brilliance.Brilliance_Raise_DataDecorder;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.radio.I_Radio_Item;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.radio.RadioItem;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Objects;

/**
 * 睿志诚 歌诗图才有  0xc2 0xc3 C4  静音 思域才有 CB ID3  17 CRV才有。
 *
 * @author lhr 2018-09-30
 */
public class Decoder_Raise_Honda extends CanDataBaseDecorder {
	private String TAG = MyContants.TAG + "raise honda-->";
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private IAir air_obj;
	private IAir air_obj_rear;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	private RadarOnClick mRadarOnClick = null;
	SharedPreferencesUtil mSharedPreferencesUtil = null;
	int mHaveRightVedio = 0;
	private CanData_Raise_Honda mCanbusData;
	private int parkingStatus = 1;
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up,
			R.id.air_set_back_heat,
			R.id.air_set_fornt_heat,
			R.id.air_set_auto,
			R.id.air_set_dual
	};

	int[] VISIBLE_ID = {
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down
	};

	int[] AIR_INVISIBLE_ID_PORT = {
//			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_wind_up,
	};

	int[] VISIBLE_ID_PORT = {
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_auto,
			R.id.air_set_dual,
			R.id.air_set_back_heat,
			R.id.air_set_fornt_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_rear_switch,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_ac_max,
			R.id.air_set_rear,
			R.id.air_set_air_off_on_rear
	};
	int[] VISIBLE_ID_PORT_AVANCIER = {
			R.id.air_set_auto,
			R.id.air_set_dual,
			R.id.air_set_back_heat,
			R.id.air_set_fornt_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_rear_switch,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_inner_cycle,
			R.id.air_set_out_cycle,
			R.id.air_set_wind_mode_right,
			R.id.air_set_wind_mode_left,
			R.id.air_set_rear,
			R.id.air_set_air_off_on_rear
	};

	int[] AIR_INVISIBLE_ID_PORT_AVANCIER = {
//			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
	};

	int[] INVISIBLE_ID_23Accord = {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up,
			R.id.air_set_back_heat,
			R.id.air_set_fornt_heat,
			R.id.air_set_auto,
			R.id.air_set_dual,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down
	};

	int[] VISIBLE_ID_23Accord = {
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_back_heat,
			R.id.air_set_fornt_heat,
			R.id.air_set_auto,
			R.id.air_set_dual
	};
	int[][] Menu = {
			{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_oil, R.string.main_canoil},
			{R.drawable.can_gps_n, R.string.bnr_jp_cmp_status},
			{R.drawable.can_info, R.string.main_carinfo},
	};

	int[][] Menu_CIVI_17CRV = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_oil, R.string.main_canoil},
			{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_gps_n, R.string.bnr_jp_cmp_status},
			{R.drawable.can_info, R.string.main_carinfo},
	};

	int[][] arrayMenuZrv = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_oil, R.string.main_canoil},
			{R.drawable.can_eq, R.string.main_caneq},
			{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_gps_n, R.string.bnr_jp_cmp_status},
			{R.drawable.can_info, R.string.main_carinfo},
	};

	int[][] Menu_CIVI_17CRV_PORT = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_oil, R.string.main_canoil},
			{R.drawable.can_air, R.string.main_carAir},
	};
	int[][] Menu_CIVI_14CIVI = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_oil, R.string.main_canoil},
	};
	int[][] Menu_10ACCORD = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_oil, R.string.main_canoil},
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_gps_n, R.string.bnr_jp_cmp_status},
	};

	int[][] Menu_EVERUS = {
			//删除理念VE-1的设置项功能,设置项在仪表中可以设置
//			{ R.drawable.can_setting, R.string. main_canset},
			{R.drawable.can_oil, R.string.main_canoil},
			{R.drawable.can_info, R.string.main_carinfo},
	};

	int[][] Menu0914_Odyssey = {
			{R.drawable.can_screen, R.string.origin_screen},
			{R.drawable.can_radio, R.string.main_radio},
			{R.drawable.can_setting, R.string.main_canset},
	};

	int[][] Menu_AVANCIER = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_oil, R.string.main_canoil},
			{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_gps_n, R.string.bnr_jp_cmp_status},
			{R.drawable.can_eq, R.string.main_caneq},
	};

	int[][] Menu_setting_info = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_oil, R.string.main_canoil},
	};

	int[][] Menu_setting_info_EQ = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_eq, R.string.main_caneq},
	};

	int[][] arrayMenu23Accord11 = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_oil, R.string.main_canoil},
			{R.drawable.can_eq, R.string.main_caneq},
			{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_gps_n, R.string.bnr_jp_cmp_status},
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_cabin, R.string.main_carbin},
			{R.drawable.can_screen, R.string.origin_screen},
	};
	@Override
	public int[][] getMainMenuItemData() {
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_16CIVI
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_12_15CRV_H
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22XRV
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CRV
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CIVI
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_17CRV
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_20HY
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21CRV
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21CRV_Hybrid
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21_Breeze
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22_Breeze_Hybrid
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22ZRV_LOW
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23STEPWGN
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22STEPWGN
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2022_Odyssey
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2024_Odyssey
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2022_Elysion
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2016_2018_Pilot_NorthAmerican
		) {
			if (Util.isPort()) {
				return Menu_CIVI_17CRV_PORT;
			} else {
				return Menu_CIVI_17CRV;
			}
		} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23Accord_11) {
			return arrayMenu23Accord11;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22ZRV_HIGH) {
			return arrayMenuZrv;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_AVANCIER
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2017_2020_URV
		) {
			return Menu_AVANCIER;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_14CIVI_NO_AIR_P) {
			return Menu_CIVI_14CIVI;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_10ACCORD
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22_10Accord) {
			return Menu_10ACCORD;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_EVERUS) {
			return Menu_EVERUS;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_Odyssey) {
			return Menu0914_Odyssey;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23EHEV ){
			return Menu_setting_info;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_10ACCORD_OVERSEAS
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21CRV_TOP ){
			return Menu_setting_info_EQ;
		} else if (AutoCanBusType.eCBT_RAISE_HONDA_1619CIVI_L == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_HONDA_1619CIVI_H == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_HONDA_1719CRV_L == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_HONDA_1719CRV_H == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_HONDA_21FIT_L == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_HONDA_21FIT_H == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_HONDA_CIVI_OTHER == CanApp.getCanBusType()
		) {
			Menu[4][0] = 0;
			return Menu;
		}
		return Menu;
	}

	Context mContext = null;

	public Decoder_Raise_Honda(Context mContext) {
		super(mContext);
		this.mContext = mContext;
		air_obj = new AIR();
		air_obj_rear = new AIR();
		if (Util.isPort()) {
			if (AutoCanBusType.eCBT_RAISE_HONDA_AVANCIER==CanApp.getCanBusType()){
				air_obj.setInvisibleID(AIR_INVISIBLE_ID_PORT_AVANCIER);
				air_obj.setVisibleID(VISIBLE_ID_PORT_AVANCIER);
			}else {
				if (AutoCanBusType.eCBT_RAISE_HONDA_AVANCIER!=CanApp.getCanBusType()){
					VISIBLE_ID_PORT[11]=0;
				}
				air_obj.setInvisibleID(AIR_INVISIBLE_ID_PORT);
				air_obj.setVisibleID(VISIBLE_ID_PORT);
			}
		} else {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
			air_obj.setVisibleID(VISIBLE_ID);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23Accord_11){
			air_obj.setInvisibleID(INVISIBLE_ID_23Accord);
			air_obj.setVisibleID(VISIBLE_ID_23Accord);
		}
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		if (mCanbusData == null) {
			mCanbusData = new CanData_Raise_Honda();
		}
		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
		initSetting();
		initLightSetting();

		initEQ();
		initRadio();

		mRadarOnClick = new ChangAnRadarOnClick();

		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(
								R.id.layout_360_ctrl);
						layout_360_ctrl.setVisibility(View.VISIBLE);
						layout_360_ctrl = null;
						ImageButton camera_close =
								(ImageButton) mRadarVedioView.getLayout().findViewById(
										R.id.camera_close);
						camera_close.setVisibility(View.INVISIBLE);
						camera_close = null;
						imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
								R.id.camera_change);
						imgv.setVisibility(View.GONE);
						Button btn_temp;
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
								R.id.crtl_360_rear);
						btn_temp.setVisibility(View.VISIBLE);
						btn_temp.setText(R.string.raise_haval_rear_v);
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
								R.id.crtl_360_front);
						btn_temp.setVisibility(View.VISIBLE);
						btn_temp.setText(R.string.raise_hd_stand_mode);
						LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(150, 60);
						if (Util.getProp("persist.sys.hcnport", "0").equals("1")) {
							lp.topMargin = 200;
						} else {
							lp.topMargin = 100;
						}
						btn_temp.setLayoutParams(lp);
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
								R.id.crtl_360_rear);
						btn_temp.setText(R.string.raise_hd_gj_mode);
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
								R.id.crtl_360_left);
						btn_temp.setText(R.string.raise_hd_fs_mode);
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
								R.id.crtl_360_left_right);
						btn_temp.setText(R.string.raise_hd_all_angle);
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
								R.id.crtl_360_right);
						btn_temp.setVisibility(View.GONE);
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
								R.id.crtl_360_vision_set);
						btn_temp.setVisibility(View.GONE);
						btn_temp = null;
						mHandler.removeMessages(DISMISS_ICON);
						mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);

						sendXYInfo(event);
						break;
					case MotionEvent.ACTION_MOVE:
						break;
					case MotionEvent.ACTION_UP:
						sendXYInfo(event);
						break;
				}
			}
		});
	}

	private void sendXYInfo(MotionEvent event){
		int mX = (int) (event.getX() / Util.getResolutionX() * 1024);
		int mY = (int) (event.getY() / Util.getResolutionY() * 1000);
		//理念 奥德赛 冠道 不发触摸屏坐标
		byte[] data_down = new byte[8];
		data_down[0] = (byte) 0x98;
		data_down[1] = 0x06;
		data_down[2] = 0x01;
		data_down[3] = (byte) (mX / 256);
		data_down[4] = (byte) (mX % 256);
		data_down[5] = (byte) (mY / 256);
		data_down[6] = (byte) (mY % 256);
		data_down[7] = 0x00;// 保留
//						Log.i(TAG, "touch msg " + ConvertHelper.byte2HexString(data_down));//
		//						Hextochar
		sendCmdToCan(data_down, data_down.length);
	}

	@Override
	public void RequestData() {
		sendStringCmd("810101");//start
		sendStringCmd("90022100");
		sendStringCmd("90023000");
		sendStringCmd("90023200");
		sendStringCmd("90023301");
		sendStringCmd("90023302");

	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanData_Raise_Honda();
		}
		return mCanbusData;
	}

	private byte[] carinfoArr = null;
	private byte[] pannelArr = null;
	private byte[] airArr = null;
	private byte[] air_rear_arr = null;
	private byte[] rightVArr = null;
	private int flag_rear = 0;

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch (pData[0]) {
			case 0x14:
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_9ACCORD) {
					ReadLightInfo(pData, size);
				}
				break;
			case 0x16:
				readCarSpeed(pData);
				break;
			case 0x20:
				if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
					return false;
				}
				ReadCarInfo(pData, size);
				carinfoArr = pData;
				break;
			case 0x21:
				if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
					return false;
				}
				//后座空调数据有变化时  显示后座空调信息 否则显示前座空调信息
				if (Util.get3byteToInt(pData[8], pData[9], pData[10]) != flag_rear) {
					Log.i(TAG, "rear air");
					ReadAirInfo_Rear(pData, size);
				} else {
					Log.i(TAG, "front air");
					ReadAirInfo(pData, size);
				}

				if (Util.getData(pData[6], 6, 6) == 1) {
					Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
				}

				flag_rear = Util.get3byteToInt(pData[8], pData[9], pData[10]);
				airArr = pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, 0);
				break;
			case 0x22:
			case 0x23:
				ReadRadarInfo(pData, size);
				break;
			case 0x24:
				ReadDoorInfo(pData, size);
				break;
			case 0x29:
				readAngleInfo(pData[3], pData[2]);
				break;
			case 0x2A:
				readPanelInfo(pData);
				break;
			case 0x33:
				ReadOilInfo(pData, size);
				break;
			case 0x30:
				updateVersionInfo(mCanbusData, pData, size);
				break;
			case 0x31:
				readEQInfo(pData);
				break;
			case 0x32:  //暂时不管
				ReadSettingInfo(pData, size);
				break;
			case 0x35:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23Accord_11){
					readAtmosLampSets(pData, size);
				}
				break;
			case 0X36:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23Accord_11){
					readCabinState(pData, size);
				}
				break;
			case (byte) 0xD1:
				//考虑到左右舵问题。0 表示 右视关。1表示默认。大于1 则不走D1 流程。走左右转向流程。
				int value = (Integer) mSharedPreferencesUtil.get("honda_right_vedio", 0);
				if (value >= 2 || value == 0) {
					return false;
				}

				if (right_v > 100000) {
					right_v = 0;
				}
				if (Util.getData(pData[3], 6, 6) == 1) {
					key_press = true;
					return false;
				} else {
					if (key_press) { //抬起动作
						key_press = false;
						right_v = right_v + 1;
					}
				}

				if (Util.getData(pData[3], 7, 7) == 1 || right_v % 2 == 1) {
					mCanbusData.setRightVideo(1);
				} else {
					mCanbusData.setRightVideo(0);
				}
				ReadRightVideo();
				break;
			case (byte) 0xD2:
				ReadCompassInfo(pData, size);
				break;
			case (byte) 0xD3:
				switchSource(pData, size);
				break;
			case (byte) 0x52:
			case 0x25:
				if (Util.getData(pData[2], 1) == 1) {
					parkingStatus = 1;
				}else {
					parkingStatus = 0;
				}
				ReadCarMsg(pData, size);
				break;
			case 0x03:
			case 0x04://原车收音
				readRadioInfo(pData);
				break;
			case 0x77://原车菜单项
			case 0x78://原车音量
			case 0x79://原车时间
			case 0x7A://原车声道
			case 0x7B://原车媒体状态，
				readCarScreenInfo(pData);
				break;
			case 0x7D:
				try {
					ReadCarMsg7D(pData, size);
				} catch (Exception e) {
					Log.i(TAG, e.getMessage());
				}
				break;
			case 0x41:
				break;
		}
		return false;
	}

	private void readAHDInfo(byte[] pData) {
		if (Util.getData(pData[2],0,7) == 0xf1) {
			if (Util.getData(pData[3],0,7) == 0x01 &&
					Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).equals("com.auto.hcamera.VideoInActivity")){
				PerformSWCKey(K_BACK);

			} else if (Util.getData(pData[3],0,7) == 0x11 &&
					!Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).equals("com.auto.hcamera.VideoInActivity")) {
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
			}
		}else if (Util.getData(pData[2],0,7) == 0xf0){
			item_0xE603.setItemIndex(Util.getData(pData[4],0,7));
			if (Util.getData(pData[5],0,7) == 1) {
				item_0xE605.setItemIndex(0);
			} else if (Util.getData(pData[5],0,7) == 2) {
				item_0xE605.setItemIndex(1);
			}
			if (Util.getData(pData[6],0,7) == 6) {
				item_0xE606.setItemIndex(0);
			} else if (Util.getData(pData[6],0,7) == 7) {
				item_0xE606.setItemIndex(1);
			}
			if (Util.getData(pData[7],7) == 1) {
				item_0xE607.setShowValue("-"+(256-(pData[7]&0xff)));
			}else {
				item_0xE607.setShowValue("+"+(pData[7]&0xff));
			}
			mSharedPreferencesUtil.put("raise_honda_ahd_horizontal", item_0xE607.getShowValue());
			if (Util.getData(pData[8],7) == 1) {
				item_0xE608.setShowValue("-"+(256-(pData[8]&0xff)));
			}else {
				item_0xE608.setShowValue("+"+(pData[8]&0xff));
			}
			mSharedPreferencesUtil.put("raise_honda_ahd_vertical", item_0xE608.getShowValue());
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[0]);

		}
	}


	// 面板按键信息
	private void readPanelInfo(byte[] pData) {
		// 面板旋钮
		if (pData[2] == 0x10) {// vol+
			goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
		} else if (pData[2] == 0x11) {// vol-
			goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
		} else if (pData[2] == 0x12) {// tune+
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SMART_CCW);
		} else if (pData[2] == 0x13) {// tune-
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SMART_CW);
		} else {
			// 面板按键
			if (pData[3] == 0x01) {// 按下
				handlePanelPress(pData[2] & 0xFF);
			} else if (pData[3] == 0x00) {// 释放按键
				handleSWCRelease(mCurrentSWCKeyCode);
			}
		}
	}

	private void handlePanelPress(int keycode) {
		if (mCurrentSWCKeyCode == keycode) {
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = 0;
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
			case 0x07:
			case 0x35:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x08:// set
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x0B:// sel
			case 0x40:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x31:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x32:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
				break;
			case 0x33:
			case 0x34:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x36:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x37:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x38:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
				break;
			case 0x39:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
				break;
			case 0x3A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
				break;
			case 0x3B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
				break;
			case 0x3C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
				break;
			case 0x3D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
				break;
			case 0x3E:
			case 0x41:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x42:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
		}
	}

	private void switchSource(byte[] pData, int size) {
		Intent it = null;
		ComponentName cn = null;
		switch (pData[2] & 0xff) {
			case 0x20:
			case 0x21:
				if (mCurMode != AppMode.TUNER) {
					PerformSWCKey(K_BAND);
				}
				break;
			case 0x22:
				if (mCurMode != AppMode.MUSIC && mCurMode != AppMode.VIDEO) {
					PerformSWCKey(K_MUSIC);
				}
				break;
			case 0x23:
				if (mCurMode != AppMode.BTA2DP) {
					Util.startA2Dp(mContext);
				}
				break;
			case 0x24:
				if (mCurMode != AppMode.AUX) {
					PerformSWCKey(K_AUX_IN);
				}
				break;
			case 0x25://17 CRV AudioApps
				PerformSWCKey(K_NAVI);
				break;
			default:
				break;
		}
	}

	/**
	 * 1、左舵车，为右视。右舵车，为左视
	 *
	 * @param pData
	 * @param size
	 */
	private void ReadCarMsg7D(byte[] pData, int size) {
		switch (pData[2]) {
			case 0x01://灯光
				int value = (Integer) mSharedPreferencesUtil.get("honda_right_vedio", 0);
				if (value < 2) {
					return;
				}
				int light_left = Util.getData(pData[3], 4, 4);
				int light_right = Util.getData(pData[3], 3, 3);
				Log.i(TAG, "light_left " + light_left);
				Log.i(TAG, "light_right " + light_right);
				//右舵车 左转向灯触发左视
				if (light_left == 1 && value == 2) {
					handleRightVideo(true);
					myRightVideHandler.removeMessages(MSG_CHECK_RIGHT_VIDEO);
					return;
				}
				//左舵车 右转向灯触发右视
				if (light_right == 1 && value == 3) {
					handleRightVideo(true);
					myRightVideHandler.removeMessages(MSG_CHECK_RIGHT_VIDEO);
					return;
				}
				myRightVideHandler.removeMessages(MSG_CHECK_RIGHT_VIDEO);
				myRightVideHandler.sendEmptyMessageDelayed(MSG_CHECK_RIGHT_VIDEO, 2000);
				break;

		}
		readAHDInfo(pData);

	}

	/**
	 * 售后20220104 左右转向切左右视闪问题：
	 * 延时两秒，再关闭右视。
	 */
	public static final int MSG_CHECK_RIGHT_VIDEO = 1;
	Handler myRightVideHandler = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			super.handleMessage(msg);
			switch (msg.what) {
				case MSG_CHECK_RIGHT_VIDEO:
					handleRightVideo(false);
					break;
			}
		}
	};

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadLightInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if (pData[3] >= 0 & pData[3] < 3) {
			item_screen.setItemIndex(pData[3]);
		}

		if (pData[4] >= 0 & pData[4] <= 4) {
			item_bg_color.setItemIndex(pData[4]);
		}

		item_accord9_light.setShowValue("" + (pData[5] - 5));
		item_contrast.setShowValue("" + (pData[6] - 5));
		item_saturation.setShowValue("" + (pData[7] - 5));

		initLightSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadOilInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if (pData[2] == 0x03) {//剩余电量
			if (myCarInfoList == null) {
				myCarInfoList = new ArrayList<ICarInfoItem>();
			}
			itemBattery.setTitle(getStr(R.string.item2_available_battery));
			itemBattery.setValue(pData[3] + "%");
			if (!myCarInfoList.contains(itemBattery)) {
				myCarInfoList.add(itemBattery);
			}
			mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
			NotifyUI(mCanbusData, 0);
			return;
		}

		//索引1 车身各种油耗及里程信息
		if (pData[2] == 1) {
			mCanbusData.setInstant_oil(Util.get1byteToShort(pData[3]));
			if (Util.get2byteToInt(pData[4], pData[5]) == 0 ||
					Util.get2byteToInt(pData[4], pData[5]) == 0xffff) {
				mCanbusData.setIntstant_avg_oil(0);
			} else {
				mCanbusData.setIntstant_avg_oil(
						Util.floatCutOne(Util.get2byteToInt(pData[4], pData[5]) * 0.1f));
			}

			if (Util.get2byteToInt(pData[6], pData[7]) == 0
					|| Util.get2byteToInt(pData[6], pData[7]) == 0xffff) {
				mCanbusData.setHistory_avg_oil(0);
			} else {
				mCanbusData.setHistory_avg_oil(
						Util.floatCutOne(Util.get2byteToInt(pData[6], pData[7]) * 0.1f));
			}
			if (Util.get2byteToInt(pData[8], pData[9]) == 0 ||
					Util.get2byteToInt(pData[8], pData[9]) == 0xffff) {
				mCanbusData.setAvg_oil(0);
			} else {
				mCanbusData.setAvg_oil(
						Util.floatCutOne(Util.get2byteToInt(pData[8], pData[9]) * 0.1f));
			}

			if (Util.get3byteToInt(pData[10], pData[11], pData[12]) == 0 ||
					Util.get3byteToInt(pData[10], pData[11], pData[12]) == 0xffffff) {
				mCanbusData.setTrip_A(0);
			} else {
				mCanbusData.setTrip_A(Util.floatCutOne(
						Util.get3byteToInt(pData[10], pData[11], pData[12]) * 0.1f));
			}

			if (Util.get2byteToInt(pData[13], pData[14]) == 0 ||
					Util.get2byteToInt(pData[13], pData[14]) == 0xffff) {
				mCanbusData.setEndurance_dis(0);
			} else {
				mCanbusData.setEndurance_dis(Util.get2byteToInt(pData[13], pData[14]));
			}

			mCanbusData.setUnit_instant(Util.getData(pData[15], 0, 1));
			mCanbusData.setUnit_inst_avg_oil(Util.getData(pData[15], 2, 3));
			mCanbusData.setUnit_avg_oil(Util.getData(pData[15], 4, 5));
			mCanbusData.setUnit_tripA(Util.getData(pData[15], 6, 6));
			mCanbusData.setUnit_endu_dis(Util.getData(pData[15], 7, 7));
			mCanbusData.setRange(Util.get1byteToShort(pData[16]));

		}// 索引2 TRIPA的记录信息
		else if (pData[2] == 2) {
			if (Util.get3byteToInt(pData[3], pData[4], pData[5]) == 0x00 ||
					Util.get3byteToInt(pData[3], pData[4], pData[5]) == 0xffffff) {
				mCanbusData.setTripA_one(0);
			} else {
				mCanbusData.setTripA_one(
						Util.floatCutOne(Util.get3byteToInt(pData[3], pData[4], pData[5]) * 0.1f));
			}
			if (Util.get2byteToInt(pData[6], pData[7]) == 0x00 ||
					Util.get2byteToInt(pData[6], pData[7]) == 0xffff) {
				mCanbusData.setOilA_one(0);
			} else {
				mCanbusData.setOilA_one(
						Util.floatCutOne(Util.get2byteToInt(pData[6], pData[7]) * 0.1f));
			}

			if (Util.get3byteToInt(pData[8], pData[9], pData[10]) == 0x00
					|| Util.get3byteToInt(pData[8], pData[9], pData[10]) == 0xffffff) {
				mCanbusData.setTripA_two(0);
			} else {
				mCanbusData.setTripA_two(
						Util.floatCutOne(Util.get3byteToInt(pData[8], pData[9], pData[10]) * 0.1f));
			}
			if (Util.get2byteToInt(pData[11], pData[12]) == 0 ||
					Util.get2byteToInt(pData[11], pData[12]) == 0xffff) {
				mCanbusData.setOilA_two(0);
			} else {
				mCanbusData.setOilA_two(
						Util.floatCutOne(Util.get2byteToInt(pData[11], pData[12]) * 0.1f));
			}

			if (Util.get3byteToInt(pData[13], pData[14], pData[15]) == 0 ||
					Util.get3byteToInt(pData[13], pData[14], pData[15]) == 0xffffff) {
				mCanbusData.setTripA_three(0);
			} else {
				mCanbusData.setTripA_three(Util.floatCutOne(
						Util.get3byteToInt(pData[13], pData[14], pData[15]) * 0.1f));
			}

			if (Util.get2byteToInt(pData[16], pData[17]) == 0 ||
					Util.get2byteToInt(pData[16], pData[17]) == 0xffff) {
				mCanbusData.setOilA_three(0);
			} else {
				mCanbusData.setOilA_three(
						Util.floatCutOne(Util.get2byteToInt(pData[16], pData[17]) * 0.1f));
			}
			mCanbusData.setUnit_instant(Util.getData(pData[18], 0, 1));
			mCanbusData.setUnit_inst_avg_oil(Util.getData(pData[18], 2, 3));
			mCanbusData.setUnit_avg_oil(Util.getData(pData[18], 4, 5));
			mCanbusData.setUnit_tripA(Util.getData(pData[18], 6, 6));
			mCanbusData.setUnit_endu_dis(Util.getData(pData[18], 7, 7));
			mCanbusData.setRange(Util.get1byteToShort(pData[19]));
		}// 索引3 TripB信息
		else if( pData[2] == 5){

			if (Util.get3byteToInt(pData[3], pData[4], pData[5]) == 0 ||
					Util.get3byteToInt(pData[3], pData[4], pData[5]) == 0xffffff) {
				mCanbusData.setTrip_B(0);
			} else {
				mCanbusData.setTrip_B(Util.floatCutOne(
						Util.get3byteToInt(pData[3], pData[4], pData[5]) * 0.1f));
			}
			if (Util.get2byteToInt(pData[6], pData[7]) == 0 ||
					Util.get2byteToInt(pData[6], pData[7]) == 0xffff) {
				mCanbusData.setAvg_oil(0);
			} else {
				mCanbusData.setAvg_oil(
						Util.floatCutOne(Util.get2byteToInt(pData[6], pData[7]) * 0.1f));
			}
			if (Util.get3byteToInt(pData[8], pData[9], pData[10]) == 0x00 ||
					Util.get3byteToInt(pData[8], pData[9], pData[10]) == 0xffffff) {
				mCanbusData.setTripB_one(0);
			} else {
				mCanbusData.setTripB_one(
						Util.floatCutOne(Util.get3byteToInt(pData[8], pData[9], pData[10]) * 0.1f));
			}

			if (Util.get2byteToInt(pData[11], pData[12]) == 0 ||
					Util.get2byteToInt(pData[11], pData[12]) == 0xffff) {
				mCanbusData.setOilB_one(0);
			} else {
				mCanbusData.setOilB_one(
						Util.floatCutOne(Util.get2byteToInt(pData[11], pData[12]) * 0.1f));
			}

			if (Util.get3byteToInt(pData[13], pData[14], pData[15]) == 0x00 ||
					Util.get3byteToInt(pData[13], pData[14], pData[15]) == 0xffffff) {
				mCanbusData.setTripB_two(0);
			} else {
				mCanbusData.setTripB_two(
						Util.floatCutOne(Util.get3byteToInt(pData[13], pData[14], pData[15]) * 0.1f));
			}

			if (Util.get2byteToInt(pData[16], pData[17]) == 0 ||
					Util.get2byteToInt(pData[16], pData[17]) == 0xffff) {
				mCanbusData.setOilB_two(0);
			} else {
				mCanbusData.setOilB_two(
						Util.floatCutOne(Util.get2byteToInt(pData[16], pData[17]) * 0.1f));
			}

			if (Util.get3byteToInt(pData[18], pData[19], pData[20]) == 0x00 ||
					Util.get3byteToInt(pData[18], pData[19], pData[20]) == 0xffffff) {
				mCanbusData.setTripB_three(0);
			} else {
				mCanbusData.setTripB_three(
						Util.floatCutOne(Util.get3byteToInt(pData[18], pData[19], pData[20]) * 0.1f));
			}


			if (Util.get2byteToInt(pData[21], pData[22]) == 0 ||
					Util.get2byteToInt(pData[21], pData[22]) == 0xffff) {
				mCanbusData.setOilB_three(0);
			} else {
				mCanbusData.setOilB_three(
						Util.floatCutOne(Util.get2byteToInt(pData[21], pData[22]) * 0.1f));
			}

			mCanbusData.setUnit_tripB(Util.getData(pData[23], 6));
			mCanbusData.setUnit_avg_oil(Util.getData(pData[23], 4, 5));
			mCanbusData.setRangeB(Util.get1byteToShort(pData[24]));
			mCanbusData.setUnit_instant(Util.getData(pData[23], 0, 1));
			mCanbusData.setUnit_inst_avg_oil(Util.getData(pData[23], 2, 3));
			mCanbusData.setUnit_endu_dis(Util.getData(pData[23], 7, 7));
		}



		mCanbusData.setRefreshType(CanBaseData.CanOilType);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		if (Util.getData(pData[2], 0, 3) >= 0 & Util.getData(pData[2], 0, 3) <= 10) {
			item_Adjust_outside_temp.setItemIndex(Util.getData(pData[2], 0, 3));
		}

		int flag_a = Util.getData(pData[2], 4, 5);
		if (flag_a >= 0 && flag_a <= 2) {
			item_tripA_reset_timing.setItemIndex(Util.getData(pData[2], 4, 5));
		}
		int flag_b = Util.getData(pData[2], 6, 7);
		if (flag_b >= 0 && flag_b <= 2) {
			item_tripB_reset_timing.setItemIndex(Util.getData(pData[2], 6, 7));
		}

		item_interior_light_dim_time.setItemIndex(Util.getData(pData[3], 0, 1));
		item_headlight_auto_off_time.setItemIndex(Util.getData(pData[3], 2, 3));
		if (Util.getData(pData[3], 4, 6) >= 0 & Util.getData(pData[3], 4, 6) <= 4) {
			item_auto_light_sensity.setItemIndex(Util.getData(pData[3], 4, 6));
		}
//		item_0x01.setItemIndex(Util.getData(pData[3], 7, 7));

		if (Util.getData(pData[4], 0, 1) >= 0 & Util.getData(pData[4], 0, 1) <= 2) {
			item_door_auto_lock.setItemIndex(Util.getData(pData[4], 0, 1));
		}
		item_door_auto_unlock.setItemIndex(Util.getData(pData[4], 2, 3));
		item_security_relock_timer.setItemIndex(Util.getData(pData[4], 4, 5));
		item_key_remote_unlock.setItemIndex(Util.getData(pData[4], 6, 6));
		item_keyless_lock_answer_back.setItemIndex(Util.getData(pData[4], 7, 7));
		if (Util.getData(pData[5], 0, 2) >= 0 & Util.getData(pData[5], 0, 2) <= 4) {
			item_auto_interior_sensitivity.setItemIndex(Util.getData(pData[5], 0, 2));
		}
		item_remote_reboot_start_stop.setItemIndex(Util.getData(pData[5], 5, 5));
		item_door_unlock_mode.setItemIndex(Util.getData(pData[5], 4, 4));
		item_keyless_access_lightflash.setItemIndex(Util.getData(pData[5], 3, 3));
		item_keyless_access_beep.setItemIndex(Util.getData(pData[5], 6, 6));
		if (Util.getData(pData[6], 6, 7) >= 0 & Util.getData(pData[6], 6, 7) <= 2) {
			item_adjust_alarm_volume.setItemIndex(Util.getData(pData[6], 6, 7));
		}
		item_save_mode_bg_light.setItemIndex(Util.getData(pData[6], 5, 5));
		item_new_msg.setItemIndex(Util.getData(pData[6], 4, 4));
		item_speed_unit.setItemIndex(Util.getData(pData[6], 3, 3));
		item_tachometer.setItemIndex(Util.getData(pData[6], 2, 2));
		item_walk_away_auto_lock.setItemIndex(Util.getData(pData[6], 1, 1));
		item_auto_headlight_wiper.setItemIndex(Util.getData(pData[6], 0, 0));

		item_voice_alarm_volume.setItemIndex(Util.getData(pData[7], 7, 7));
		item_power_save_mode_boot_stop.setItemIndex(Util.getData(pData[7], 6, 6));
		item_front_car_tips_sound.setItemIndex(Util.getData(pData[7], 5, 5));
		item_stop_lkas_sound.setItemIndex(Util.getData(pData[7], 4, 4));
		item_front_warning_distance.setItemIndex(Util.getData(pData[7], 2, 3));

		if (AutoCanBusType.eCBT_RAISE_HONDA_10ACCORD == CanApp.getCanBusType()
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22_10Accord
				|| AutoCanBusType.eCBT_RAISE_HONDA_20HY == CanApp.getCanBusType()
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21_Breeze
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22_Breeze_Hybrid) {
			item_lane_departure_warning_sys.setItemIndex(Util.getData(pData[7], 0, 1));
		} else {
			if (Util.getData(pData[7], 0, 1) >= 0 & Util.getData(pData[7], 0, 1) <= 2) {
				item_lane_departure_warning_sys.setItemIndex(Util.getData(pData[7], 0, 1));
			}
		}

		item_speed_meter.setItemIndex(Util.getData(pData[8], 7, 7));
		if (Util.getData(pData[8], 5, 6) >= 0 & Util.getData(pData[8], 5, 6) <= 2) {
			item_driver_attention.setItemIndex(Util.getData(pData[8], 5, 6));
		}
		item_elec_door_remote_open.setItemIndex(Util.getData(pData[8], 4, 4));
		item_elec_door_remote_manual.setItemIndex(Util.getData(pData[8], 3, 3));
		item_traffic_icon.setItemIndex(Util.getData(pData[8], 2, 2));
		item_look_up_warn.setItemIndex(Util.getData(pData[8], 1, 1));
		item_mem_poi.setItemIndex(Util.getData(pData[8], 0, 0));

		item_elec_safe_sport_m.setItemIndex(Util.getData(pData[9], 7, 7));
		item_park_v_park_static_line.setItemIndex(Util.getData(pData[9], 6, 6));
		item_park_v_park_dynamic_line.setItemIndex(Util.getData(pData[9], 5, 5));
		item_show_cam_when_bk.setItemIndex(Util.getData(pData[9], 4, 4));
		item_bk_lot_width.setItemIndex(Util.getData(pData[9], 3, 3));
		item_rear_tips_sys.setItemIndex(Util.getData(pData[9], 2, 2));
		item_rear_media_sys.setItemIndex(Util.getData(pData[9], 1, 1));
		item_back_c_voice.setItemIndex(Util.getData(pData[9], 0, 0));
		if (size >= 0x0B) {//长度可变
			item_open_lid.setItemIndex(Util.getData(pData[10], 7, 7));
			item_seat_move.setItemIndex(Util.getData(pData[10], 6));
			item_0xC64A.setItemIndex(Util.getData(pData[10], 5));
			item_0xC63B.setItemIndex(Util.getData(pData[10], 3));
			item_0xC63C.setItemIndex(Util.getData(pData[10], 0,1));

			item_0x35.setItemIndex(Util.getData(pData[11], 6, 7));
			item_0x36.setItemIndex(Util.getData(pData[11], 4, 5));
			item_0x37.setItemIndex(Util.getData(pData[11], 3, 3));
			item_0x38.setItemIndex(Util.getData(pData[11], 2, 2));
			item_0x39.setItemIndex(Util.getData(pData[11], 1, 1));
			item_0x3A.setItemIndex(Util.getData(pData[11], 0, 0));
			item_0x46.setItemIndex(Util.getData(pData[12], 7));
			item_0x47.setItemIndex(Util.getData(pData[12], 6));
			item_0x48.setItemIndex(Util.getData(pData[12], 5));
			item_0xC649.setItemIndex(Util.getData(pData[12], 5));
			item_0xC651.setItemIndex(Util.getData(pData[12],3));

			item_0xC63D.setItemIndex(Util.getData(pData[12],0,1));
		}

		if(size >= 0x0C){
			item_0xC64F.setItemIndex(Util.getData(pData[13],5,7));
			item_0xC64D.setItemIndex(Util.getData(pData[13],4));
			item_0xC64E.setItemIndex(Util.getData(pData[13],3));
			item_0xC652.setItemIndex(Util.getData(pData[14],6,7));
			item_0xC656.setItemIndex(Util.getData(pData[14],4,5));
			item_lock_protect.setItemIndex(Util.getData(pData[14], 3));
		}
		item_0xC653.setItemIndex(Util.getData(pData[13],0));

		initSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void readAtmosLampSets(byte[] pData, int size){
		if (Util.getData(pData[2], 0, 3) >= 1 && Util.getData(pData[2], 0, 3) <= 2) {
			item_0xC8_01.setItemIndex(Util.getData(pData[2], 0, 3) -1);
		}
		if (Util.byteToInt(pData[3]) >= 1 && Util.byteToInt(pData[3]) <= 10) {
			item_0xC8_02.setItemIndex(Util.byteToInt(pData[3]) -1);
		}
		if (Util.byteToInt(pData[4]) >= 1 && Util.byteToInt(pData[4]) <= 10) {
			item_0xC8_03.setItemIndex(Util.byteToInt(pData[4]) -1);
		}
		item_0xC8_10.setItemIndex(Util.getData(pData[5], 7));
		item_0xC8_11.setItemIndex(Util.getData(pData[5], 6));
		item_0xC8_12.setItemIndex(Util.getData(pData[5], 5));
		item_0xC8_13.setItemIndex(Util.getData(pData[5], 4));
		item_0xC8_14.setItemIndex(Util.getData(pData[5], 3));
		item_0xC8_15.setItemIndex(Util.getData(pData[5], 2));
		item_0xC8_16.setItemIndex(Util.getData(pData[5], 1));
		if (Util.byteToInt(pData[6]) >= 1 && Util.byteToInt(pData[6]) <= 10) {
			item_0xC8_30.setItemIndex(Util.byteToInt(pData[6]) -1);
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void readCabinState(byte[] pData, int size){
		mCanbusData.showCabinClock = Util.getData(pData[2], 7);
		mCanbusData.showCabinAutoRecommend = Util.getData(pData[2], 6);
		mCanbusData.showCabinAirOffOn= Util.getData(pData[2], 5);
		mCanbusData.showCabinCarInnerChose = Util.getData(pData[2], 4);
		mCanbusData.showCabinAdd = Util.getData(pData[2], 3);
		mCanbusData.showCabinAutoCool = Util.getData(pData[2], 2);
		mCanbusData.showCabinAutoHeat = Util.getData(pData[2], 1);
		mCanbusData.showCabinFastCool = Util.getData(pData[2], 0);
		mCanbusData.showCabinFastDefrost = Util.getData(pData[3], 7);
		mCanbusData.showCabinChose1 = Util.getData(pData[3], 6);
		mCanbusData.showCabinChose2 = Util.getData(pData[3], 5);
		mCanbusData.showCabinChose3 = Util.getData(pData[3], 4);

		mCanbusData.selectCabinClock = 0;
		mCanbusData.selectCabinAutoRecommend = 0;
		mCanbusData.selectCabinAirOffOn = 0;
		mCanbusData.selectCabinCarInnerChose = 0;
		mCanbusData.selectCabinAdd = 0;
		mCanbusData.selectCabinAutoCool = 0;
		mCanbusData.selectCabinAutoHeat = 0;
		mCanbusData.selectCabinFastCool= 0;
		mCanbusData.selectCabinFastDefrost = 0;
		mCanbusData.selectCabinChose1 = 0;
		mCanbusData.selectCabinChose2 = 0;
		mCanbusData.selectCabinChose3 = 0;
		switch (pData[4]){
			case 0x01:
				mCanbusData.selectCabinClock = 1;
				break;
			case 0x02:
				mCanbusData.selectCabinAutoRecommend = 1;
				break;
			case 0x03:
				mCanbusData.selectCabinAirOffOn = 1;
				break;
			case 0x04:
				mCanbusData.selectCabinCarInnerChose = 1;
				break;
			case 0x05:
				mCanbusData.selectCabinAdd = 1;
				break;
			case 0x06:
				mCanbusData.selectCabinAutoCool = 1;
				break;
			case 0x07:
				mCanbusData.selectCabinAutoHeat = 1;
				break;
			case 0x08:
				mCanbusData.selectCabinFastCool = 1;
				break;
			case 0x09:
				mCanbusData.selectCabinFastDefrost = 1;
				break;
			case 0x0A:
				mCanbusData.selectCabinChose1 = 1;
				break;
			case 0x0B:
				mCanbusData.selectCabinChose2 = 1;
				break;
			case 0x0C:
				mCanbusData.selectCabinChose3 = 1;
				break;
		}
		if(Util.getData(pData[5], 7) == 1){
			Util.goToFragment(mContext, RaiseCabinFragment.class.getName());
		}
		mCanbusData.setRefreshType(CanBaseData.CanCabin);
		NotifyUI(mCanbusData, 0);
	}
	@Override
	public void goToOffset(int counter, int keyCode) {
		for (int i = 0; i < counter; i++) {
			PerformSWCKey(keyCode);
		}
	}

	//车门数据有变化才刷新
	int old_door_data;

	private void ReadDoorInfo(byte[] pData, int size) {
		mDoorView.mFront = Util.getData(pData[2], 2, 2);
		mDoorView.mRear = Util.getData(pData[2], 3, 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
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
		item_0x71.setItemIndex(Util.getData(pData[3],5));
		mSharedPreferencesUtil.put("left_right_rudder",item_0x71.getItemIndex());
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void ReadCarInfo(byte[] pData, int size) {
		//方控
		release_type = 1;
		if ((pData[3] & 0xff) == 1) {
			press_type = 1;
			handleSWCPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		if (pData[0] == 0x22) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 4);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 4);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 4);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5], 4);
			mRadarView.mRearLeft = getRadarLevel(pData[2], 4);
			mRadarView.mRearMidLeft = getRadarLevel(pData[3], 4);
			mRadarView.mRearMidRight = getRadarLevel(pData[4], 4);
			mRadarView.mRearRight = getRadarLevel(pData[5], 4);
		}
		if (pData[0] == 0x23) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 4);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 4);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 4);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 4);
			mRadarView.mFrontLeft = getRadarLevel(pData[2], 4);
			mRadarView.mFrontMidLeft = getRadarLevel(pData[3], 4);
			mRadarView.mFrontMidRight = getRadarLevel(pData[4], 4);
			mRadarView.mFrontRight = getRadarLevel(pData[5], 4);
		}

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if ( parkingStatus == 1) {
				mRadarView.Refresh();
			}
		}
	}

	//1:  紅2 黃3 。藍2。
	//2:  紅2 黃3 。藍1。
	//3  :紅2 黃3 。
	//4:  紅2 黃2 。
	//5:  紅2  黃1 。
	//6:  紅2
	//7:  紅1
	//8:  無

	private int getRadarLevel(int data, int level) {
		int radarData = 0;
		radarData = data & 0xff;
		int level_temp = 0;

		if (radarData == 0) {
			level_temp = 8;
		}
		switch (level) {
			case 4:
				if (radarData == 1) {
					level_temp = 7;
				} else if (radarData == 2) {
					level_temp = 5;
				} else if (radarData == 3) {
					level_temp = 3;
				} else if (radarData == 4) {
					level_temp = 1;
				}

				break;
			case 5:
				if (radarData == 1) {
					level_temp = 7;
				} else if (radarData == 2) {
					level_temp = 5;
				} else if (radarData == 3) {
					level_temp = 3;
				} else if (radarData == 4) {
					level_temp = 2;
				} else if (radarData == 5) {
					level_temp = 1;
				}
				break;
			case 3:
				if (radarData == 1) {
					level_temp = 7;
				} else if (radarData == 2) {
					level_temp = 4;
				} else if (radarData == 3) {
					level_temp = 1;
				}
				break;
			case 7:
				Log.i(TAG, "radar data" + radarData);
				if (radarData < 8) {
					level_temp = 8 - radarData;
				}
				Log.i(TAG, "level temp " + level_temp);
				break;
		}

		return level_temp;
	}


	/**
	 * @param pData
	 * @param size
	 */
	int old_outdoor_data = 0;
	int temp_unit = 0;
	float step = 0.5f;

	private void ReadAirInfo(byte[] pData, int size) {
		if (AutoCanBusType.eCBT_RAISE_HONDA_AVANCIER==CanApp.getCanBusType()||AutoCanBusType.eCBT_RAISE_HONDA_2017_2020_URV==CanApp.getCanBusType()){
			air_obj.setWindModeRight(dealWindMode(Util.getData(pData[7], 0, 2)));
		}
		air_obj.airPower(Util.getData(pData[2], 7, 7));
		//		air_obj.ACMax(Util.getData(pData[2],5,5));
		air_obj.AC(Util.getData(pData[2], 6, 6));
		air_obj.Sync(Util.getData(pData[2], 4, 4));
		if (Util.getData(pData[2], 5, 5) == 0) {
			air_obj.cycleMode(2);
		} else if (Util.getData(pData[2], 5, 5) == 1) {
			air_obj.cycleMode(1);
		}
		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
		air_obj.frontDisFog(Util.getData(pData[6], 7, 7));
		air_obj.rear(Util.getData(pData[6], 2));
		air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
		if (Util.getData(pData[7],6)==1){
			air_obj.ACMax(2);
		}else {
			air_obj.ACMax(0);
		}

		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3], 0, 3));
		if (temp_unit!=Util.getData(pData[6], 0, 0)){
			temp_unit = Util.getData(pData[6], 0, 0); //0 摄氏度 1 华氏度
			item_0x54.setItemIndex(temp_unit);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}

		//保留内容
//		if (Util.getData(pData[5], 7, 7) == 1) {
//			step = 1.0f;
//		} else {
//			step = 0.5f;
//		}

		if ((pData[4] & 0xFF) == 0x00) {
			air_obj.setLeftTemp("LOW");
		} else if ((pData[4] & 0xFF) == 0xFF) {
			air_obj.setLeftTemp("HI");
		} else {
			float temp = Util.get1byteToShort(pData[4]) * step;
			if (temp_unit == 1) {
				air_obj.setLeftTemp("" + temp*2 + "℉");
			} else {
				air_obj.setLeftTemp("" + temp + "℃");
			}
		}
		//售后20200717 外面有盒子的空调长度是0x09 的。需增加适配。否则越界异常。
		if (pData[1] >= 0x0A) {
			air_obj.leftChairWind(Util.getData(pData[11], 6, 7));
			air_obj.leftChairHeat(Util.getData(pData[11], 4, 5));
			air_obj.rightChairWind(Util.getData(pData[11], 2, 3));
			air_obj.rightChairHeat(Util.getData(pData[11], 0, 1));
		}

		if ((pData[5] & 0xFF) == 0x00) {
			air_obj.setRightTemp("LOW");
		} else if ((pData[5] & 0xFF) == 0xFF) {
			air_obj.setRightTemp("HI");
		} else {
			float temp = Util.get1byteToShort(pData[5]) * step;
			if (temp_unit == 1) {
				air_obj.setRightTemp("" + temp*2 + "℉");
			} else {
				air_obj.setRightTemp("" + temp + "℃");
			}
		}


		if ((air_obj.getPowerFlag() == 1
				|| air_obj.getWind_level() > 0)
				&& CanApp.air_show) {
			if (mAirView_rear.getShow()) {
				mAirView_rear.HideMsg();
			}
			mAirView.Refresh();

		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	private void ReadAirInfo_Rear(byte[] pData, int size) {
		air_obj_rear.airPower(Util.getData(pData[2], 7, 7));
		air_obj_rear.autoMode(Util.getData(pData[10], 7, 7));
		air_obj_rear.windMode(dealWindMode(Util.getData(pData[9], 5, 7)));
		air_obj_rear.windLevelMax(7);
		air_obj_rear.windLevel(Util.getData(pData[9], 0, 3));
		temp_unit = Util.getData(pData[6], 0, 0); //0 摄氏度 1 华氏度
//		if (Util.getData(pData[5], 7, 7) == 1) {
//			step = 1.0f;
//		} else {
//			step = 0.5f;
//		}

		if ((pData[8] & 0xFF) == 0x00) {
			air_obj_rear.setLeftTemp("LOW");
		} else if ((pData[8] & 0xFF) == 0xFF) {
			air_obj_rear.setLeftTemp("HI");
		} else {
			float temp = Util.get1byteToShort(pData[8]) * step;
			if (temp_unit == 1) {
				air_obj_rear.setLeftTemp("" + temp*2 + "℉");
			} else {
				air_obj_rear.setLeftTemp("" + temp + "℃");
			}
		}
		air_obj_rear.setRightTemp("REAR");

		if ((air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() > 0)
				&& CanApp.air_show) {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
			mAirView_rear.Refresh();
		} else {
			if (mAirView_rear.getShow()) {
				mAirView_rear.HideMsg();
			}
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		if (mCurrentSWCKeyCode != 0
				|| mbSWCLongPress == true) {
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x09:
			case 0x37:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
						BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x0A:
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				}
				break;
			case 0x17:
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_15FF_16LP||AutoCanBusType.eCBT_RAISE_HONDA_21_22Fit==CanApp.getCanBusType()) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				}
				break;
			case 0x18:
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x29:
				if (mCanbusData.getRightVideo() == 0) {
					mCanbusData.setRightVideo(1);
				} else {
					mCanbusData.setRightVideo(0);
				}
				ReadRightVideo();
				break;
			case 0x30:

				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x31:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x32:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;// K_BACK;
				break;
			case 0x33:
			case 0x34:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;// K_BAND;
				break;
			case 0x35:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x36:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x38:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
				break;
			case 0x39:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
				break;
			case 0x3A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
				break;
			case 0x3B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
				break;
			case 0x3C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
				break;
			case 0x3D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
				break;
			case 0x3E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x3F:
				break;
			case 0x40:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x41:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x42:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x13:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x14:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x81:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x82:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x86:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x20:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x21:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x22:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x23:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x24:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x25:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x26:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
				break;
			case 0x27:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
				break;
			case 0x28:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			default:
				mCurrentSWCKeyCode = 0;
				break;
		}

	}

	/**
	 * 按下的方控和释放的方控类型 不一致 则return。 1:为 方控。 2:为 面板。
	 */
	private int press_type = -1;
	private int release_type = -1;

	@Override
	public void handleSWCRelease(int keycode) {

		if (mCurrentSWCKeyCode == 0
				|| this.press_type != release_type) {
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
		press_type = -1;
		release_type = -1;
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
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

	@Override
	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
	}

	/**
	 * 0到54 范围 -1 右 1 左 右视不显示轨迹
	 */
	private void readAngleInfo(byte dataH, byte dataL) {

		if (mCanbusData.getRightVideo() == 1) {
			CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
			return;
		}

		int eps = 0;
		int direction = 0;
		eps = (int) (((dataH & 0xff) * 256 + Util.get1byteToShort(dataL)));

		if (Util.getData(dataH, 7, 7) == 1) {
			direction = 1;
			eps = (65535 - eps);
			eps = eps / 100;
		} else {
			direction = -1;
			eps = eps / 100;
		}
		eps = (int) ((eps / 46f) * 54);
//		Log.i(TAG, "esp "+eps);
//		Log.i(TAG, "direction "+direction);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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
	public IAir getAirBean_rear() {
		if (air_obj_rear == null) {
			air_obj_rear = new AIR();
		}
		return air_obj_rear;
	}

	@Override
	public CanAirWindowDisp getAirWindow_rear() {
		if (mAirView_rear == null) {
			mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
		}
		return mAirView_rear;
	}


	String oldTitle = "";
	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
	                         int mTotleIndex,
	                         int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist,
	                         String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_Odyssey) {
			return;
		}
		byte[] mediaArr = new byte[0x08];
		mediaArr[0] = (byte) 0xC3;
		mediaArr[1] = (byte) 0x06;
		if (mTotleIndex >= 99) {
			mTotleIndex = 99;
		}
		mediaArr[2] = (byte) mTotleIndex;
		mediaArr[3] = (byte) mProgress;
		mediaArr[4] = (byte) (mCurrentIndex / 256);
		mediaArr[5] = (byte) (mCurrentIndex % 256);
		mediaArr[6] = (byte) mMinute;
		mediaArr[7] = (byte) mSecond;
		sendCmdToCan(mediaArr, mediaArr.length);
		mediaArr = null;

		byte[] title_arr = new byte[0x23];
		for (int index = 0; index < title_arr.length; index++) {
			title_arr[index] = (byte) 0x00;
		}
		title_arr[0] = (byte) 0xCB;
		title_arr[1] = (byte) 0x21;
		title_arr[2] = 0x02;

		if (!Objects.equals(oldTitle, mTitle)){
			if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_12_15CRV_H ) {
				sendSrcCmdByCharSet(title_arr, mTitle, 3, "UTF-16LE");
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CIVI
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2024_Odyssey
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22XRV
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2022_Odyssey
			) {
				sendSrcCmdByCharSet(title_arr, mTitle, 3, "GB2312");
			} else {
				sendSrcCmdByCharSet(title_arr, mTitle, 3, "UTF-8");
			}

			title_arr = null;

			byte[] mAlbumArr = new byte[0x23];
			for (int index = 0; index < mAlbumArr.length; index++) {
				mAlbumArr[index] = (byte) 0x00;
			}
			mAlbumArr[0] = (byte) 0xCB;
			mAlbumArr[1] = (byte) 0x21;
			mAlbumArr[2] = 0x03;
			if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_12_15CRV_H ) {
				sendSrcCmdByCharSet(mAlbumArr, mAlbum, 3, "UTF-16LE");
			}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CIVI
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2024_Odyssey
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22XRV
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2022_Odyssey) {
				sendSrcCmdByCharSet(mAlbumArr, mAlbum, 3, "GB2312");
			} else {
				sendSrcCmdByCharSet(mAlbumArr, mAlbum, 3, "UTF-8");
			}

			mAlbumArr = null;

			byte[] mArtistArr = new byte[0x23];
			for (int index = 0; index < mArtistArr.length; index++) {
				mArtistArr[index] = (byte) 0x00;
			}
			mArtistArr[0] = (byte) 0xCB;
			mArtistArr[1] = (byte) 0x21;
			mArtistArr[2] = 0x04;
			if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_12_15CRV_H ) {
				sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "UTF-16LE");
			}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CIVI
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2024_Odyssey
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22XRV
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2022_Odyssey ) {
				sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "GB2312");
			} else {
				sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "UTF-8");
			}

			mArtistArr = null;
			oldTitle = mTitle;
		}

	}

	Thread mInCallThread = null;
	long mInCallTime = 0;
	boolean isInCall = false;

	private class InCallTimeThread extends Thread {
		@Override
		public void run() {
			// TODO Auto-generated method stub
			super.run();
			while (isInCall) {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				mInCallTime++;
				sendBtCmd(mInCallTime + "", 7);
			}
			mInCallTime = 0;
			mInCallThread = null;
			sendBtCmd(mInCallTime + "", 7);
		}
	}

	@Override
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
		super.BtInfo(type);
		String btNum = "";
		String btName = "";

		switch (type) {
			case BTinfo2.BT_INFO:// Call status
				if (BTinfo.mBTCALLUser != null) {
					btName = BTinfo.mBTCALLUser;
				}
				if (BTinfo.mBTCALLNumber != null) {
					btNum = BTinfo.mBTCALLNumber;
				}

				byte[] btinfo_arr = new byte[0x23];
				for (int index = 0; index < btinfo_arr.length; index++) {
					btinfo_arr[index] = 0x46;  //ASSIIC F
				}
				btinfo_arr[0] = (byte) 0xCB;
				btinfo_arr[1] = (byte) 0x21;
				btinfo_arr[2] = (byte) 0x01;
				Log.i(TAG, "bt number " + BTinfo.mBTCALLNumber);
				if (btNum.length() > 1) {
					sendStringCmd("C0020B40");
				}
				btNum = btNum.replace(" ", "");
				sendSrcCmd(btinfo_arr, btNum, 3);
				btinfo_arr = null;

				Log.i(TAG, "bt name " + BTinfo.mBTCALLUser);
				sendBtCmd(btName, 6);

				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					isInCall = false;
				} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
					if (mInCallThread == null) {
						isInCall = true;
						mInCallThread = new Decoder_Raise_Honda.InCallTimeThread();
						mInCallThread.start();
					}
				}
				break;
		}
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CIVI
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22XRV) {
			byte[] phoneStatusCmd = new byte[8];
			phoneStatusCmd[0] = (byte) 0xC3;
			phoneStatusCmd[1] = (byte) 0x08;
			phoneStatusCmd[2] = (byte) 0x40;
//            phoneCmd[3] = (byte)0x00;
			phoneStatusCmd[4] = (byte) 0x00;
			phoneStatusCmd[5] = (byte) 0x00;
			phoneStatusCmd[6] = (byte) 0x00;
			phoneStatusCmd[7] = (byte) 0x00;
			switch (type) {
				case BTinfo2.CALL_STATE_DIALING:
					phoneStatusCmd[3] = (byte) 0x02;
					break;
				case BTinfo2.CALL_STATE_RINGING:
					phoneStatusCmd[3] = (byte) 0x01;
					break;
				case BTinfo2.CALL_STATE_INCALL:
					phoneStatusCmd[3] = (byte) 0x03;
					break;
				case BTinfo2.CALL_STATE_FREE:
					phoneStatusCmd[3] = (byte) 0x04;
					break;
			}
			sendCmdToCan(phoneStatusCmd, phoneStatusCmd.length);
		}

	}

	private void sendBtCmd(String sValue, int type) {
		byte[] btinfo = new byte[0x23];
		for (int index = 0; index < btinfo.length; index++) {
			btinfo[index] = 0x00;  //ASSIIC F
		}
		btinfo[0] = (byte) 0xCB;
		btinfo[1] = (byte) 0x21;

		if (type == 6) {
			btinfo[2] = (byte) 0x06;
		} else if (type == 7) {
			btinfo[2] = (byte) 0x07;
			btinfo[3] = (byte) (Integer.valueOf(sValue) / 3600);
			btinfo[4] = (byte) ((Integer.valueOf(sValue) % 3600) / 60);
			btinfo[5] = (byte) ((Integer.valueOf(sValue) % 3600) % 60);
		}

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CIVI
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22XRV) {
			if (type == 7) {
				sendCmdToCan(btinfo, btinfo.length);
			} else {
				sendSrcCmdByCharSet(btinfo, sValue, 3, "GB2312");
			}
		} else {
			sendSrcCmdByCharSet(btinfo, sValue, 3, "UTF-8");
		}
	}


	public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {

		byte[] tem = null;
		int temp = 0;
		int i = 0;
		Log.i(TAG, "cmd str " + cmd);

		try {
			tem = new byte[cmd.getBytes("ISO-8859-1").length];
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			tem = cmd.getBytes("ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (tem.length > srcCmd.length - offset) {
			temp = srcCmd.length - offset;
		} else {
			temp = tem.length;
		}

		for (i = 0; i < temp; i++) {
			srcCmd[i + offset] = tem[i];

		}

		sendCmdToCan(srcCmd, srcCmd.length);
	}

	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		// TODO Auto-generated method stub
		super.ModeChangCallBack(curMode, arg1);

		switch (curMode) {
			case AppMode.TUNER:
				sendStringCmd("820101");
				sendStringCmd("E6020100");
				sendStringCmd("C0020101");
				break;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				sendStringCmd("820104");
				sendStringCmd("E6020100");
				sendStringCmd("C0020813");
				break;
			case AppMode.AUX:
				sendStringCmd("820103");
				sendStringCmd("E6020101");
				sendStringCmd("C0020730");
				break;
			case AppMode.BTA2DP:
				sendStringCmd("E6020100");
				sendStringCmd("820106");
				sendStringCmd("C0020B40");
				break;
			default:
				sendStringCmd("E6020100");
				break;
		}
		if (curMode != AppMode.TUNER
				&& curMode != AppMode.MUSIC
				&& curMode != AppMode.VIDEO
				&& curMode != AppMode.AUX
				&& curMode != AppMode.BTA2DP) {
			sendStringCmd("C0020000");
		}
	}

	@Override
	public boolean RadioInfo() {
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_Odyssey) {
			return false;
		}
		byte[] radioArr = new byte[0x06];
		radioArr[0] = (byte) 0xC2;
		radioArr[1] = 0x04;
		//RadioInfoData.RadioInfo_Freq=RadioInfoData.RadioInfo_Freq/10;
		Log.i(TAG, "RadioInfoData.RadioInfo_Freq " + RadioInfoData.RadioInfo_Freq);

		if (RadioInfoData.RadioInfo_band < 3) //fm
		{
			radioArr[2] = 0x00;
			radioArr[4] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
			radioArr[3] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
		} else { //am
			radioArr[2] = 0x10;
			radioArr[4] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
			radioArr[3] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
		}

		radioArr[5] = (byte) RadioInfoData.RadioInfo_FreqNum;

		Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

		sendCmdToCan(radioArr, radioArr.length);
		radioArr = null;
//
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		int int_mute = 0;
		if (isMute) {
			int_mute = 1;
		} else {
			int_mute = 0;
		}
		byte[] volumeArr = new byte[3];
		volumeArr[0] = (byte) 0xC4;
		volumeArr[1] = 0x01;
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_16CIVI
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22XRV
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CIVI
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_14CIVI_NO_AIR_P
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_1619CIVI_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_1619CIVI_H
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_AVANCIER
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22STEPWGN
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23STEPWGN
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_12_15CRV_H) {
			volumeArr[2] = (byte) (int_mute << 7 | vol);
		} else {
			volumeArr[2] = (byte) (vol);
			if (int_mute == 1) {
				volumeArr[2] = 0;
			}
		}

		sendCmdToCan(volumeArr, volumeArr.length);
		volumeArr = null;
	}

	@Override
	public void dealAirSet() {
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_14CIVI_NO_AIR_P) {
			super.dealAirSet();
		} else if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
		}
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		if (Util.isPort() || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23Accord_11) {
			return dealPortAir(v, event);
		}

		byte[] cmdByte = new byte[4];
		cmdByte[0] = (byte) 0xC6;
		cmdByte[1] = (byte) 0x02;
		cmdByte[2] = 0x00;
		cmdByte[3] = 0x00;
		switch (v.getId()) {
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0xAC;
					if (air_obj.getACFlag() == 1) {
						cmdByte[3] = 0x02;
					} else {
						cmdByte[3] = 0x01;
					}
				}
				break;
			case R.id.air_set_wind_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0xAC;
					cmdByte[3] = 0x05;
				}
				break;
			case R.id.air_set_wind_palle:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0xAC;
					cmdByte[3] = 0x03;
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					if (air_obj.getWind_level() < 7) {
						cmdByte[2] = (byte) 0xAD;
						cmdByte[3] = (byte) (air_obj.getWind_level() + 1);
					}
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					if (air_obj.getWind_level() > 0) {
						cmdByte[2] = (byte) 0xAD;
						cmdByte[3] = (byte) (air_obj.getWind_level() - 1);
					}
				}
				break;
			case R.id.air_set_wind_pall_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0xAC;
					cmdByte[3] = 0x04;
				}
				break;
			case R.id.air_set_wind_up_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0xAC;
					cmdByte[3] = 0x06;
				}
				break;
		}
//		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23Accord_11) {
//			switch (v.getId()) {
//				case R.id.air_set_air_off_on:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x11;
//					}
//					break;
//				case R.id.air_set_left_t_add:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x13;
//					}
//					break;
//				case R.id.air_set_left_t_dec:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x12;
//					}
//					break;
//				case R.id.air_set_right_t_dec:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x14;
//					}
//					break;
//				case R.id.air_set_right_t_add:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x15;
//					}
//					break;
//				case R.id.air_set_fan_dec:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x19;
//					}
//					break;
//				case R.id.air_set_fan_add:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x1A;
//					}
//					break;
//				case R.id.air_set_left_heat:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x1B;
//					}
//					break;
//				case R.id.air_set_left_chair_wind:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x1C;
//					}
//					break;
//				case R.id.air_set_right_heat:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x1D;
//					}
//					break;
//				case R.id.air_set_right_chair_wind:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x1E;
//					}
//					break;
//				case R.id.air_set_dual:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x20;
//					}
//					break;
//				case R.id.air_set_fornt_heat:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x23;
//					}
//					break;
//				case R.id.air_set_back_heat:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x24;
//					}
//					break;
//				case R.id.air_set_auto:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x25;
//					}
//					break;
//				case R.id.air_set_ac:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x27;
//					}
//					break;
//				case R.id.air_set_cycle_btn:
//					if (event.getAction() == MotionEvent.ACTION_DOWN) {
//						cmdByte[2] = (byte) 0xAC;
//						cmdByte[3] = (byte) 0x29;
//					}
//					break;
//			}
//			if (event.getAction() == MotionEvent.ACTION_UP) {
//				cmdByte[2] = (byte) 0xAC;
//				cmdByte[3] = (byte) 0x00;
//			}
//		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}
		return super.callBackOnTouch(v, event);
	}

	public boolean dealPortAir(View v, MotionEvent event) {

		byte[] cmdByte = new byte[4];
		cmdByte[0] = (byte) 0xE0;
		cmdByte[1] = (byte) 0x02;
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				cmdByte[2] = 0x01;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_ac:
				cmdByte[2] = 0x17;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_auto:
				cmdByte[2] = 0x15;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_dual:
				cmdByte[2] = 0x10;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_cycle_btn:
				cmdByte[2] = 0x19;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_ac_max:
				cmdByte[2] = 0x18;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_down:
				cmdByte[2] = 0x08;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_palle:
				cmdByte[2] = 0x07;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_fan_add:
				cmdByte[2] = 0x0A;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_fan_dec:
				cmdByte[2] = 0x09;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_left_t_add:
				cmdByte[2] = 0x03;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_left_t_dec:
				cmdByte[2] = 0x02;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_t_add:
				cmdByte[2] = 0x05;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_t_dec:
				cmdByte[2] = 0x04;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_pall_down:
				cmdByte[2] = 0x21;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_up_down:
				cmdByte[2] = 0x20;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_back_heat:
				cmdByte[2] = 0x14;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_fornt_heat:
				cmdByte[2] = 0x13;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;

			case R.id.air_set_left_heat:
				cmdByte[2] = 0x0B;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_left_chair_wind:
				cmdByte[2] = 0x0C;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_heat:
				cmdByte[2] = 0x0D;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_inner_cycle:
				cmdByte[2] = 0x22;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_out_cycle:
				cmdByte[2] = 0x23;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_chair_wind:
				cmdByte[2] = 0x0E;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_mode_left:
				cmdByte[2] = 0x24;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_mode_right:
				cmdByte[2] = 0x25;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_air_off_on_rear:
			case R.id.air_set_rear_switch:
				cmdByte[2] = 0x2A;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;

		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}

		return super.callBackOnTouch(v, event);
	}

	private boolean isAccOff = false;
	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
//		super.AccOffOnStatus(AccOn);
		//acc 上电时，发送时间信息。
		//售后问题 机器acc off 后协议盒依然发数据给主机 导致串口异常 机器无法启动
		//在acc off是关闭串口 acc on时重新打开串口

		if (AccOn == 1) {
			CanApp.GetInstance().getCanService().openSerialPort();
			isAccOff = false;
			right_v = 0;
			sendTimeInfo();
			//acc 上电发送一次驾驶员位置信息
			Integer leftRightRudder = (Integer) mSharedPreferencesUtil.get("left_right_rudder", 0);
			if (leftRightRudder == 0) {
				sendStringCmd("C6027100");
			} else if (leftRightRudder == 1) {
				sendStringCmd("C6027101");
			}
		}else {
			CanApp.GetInstance().getCanService().getmSerialPort().close();
			isAccOff = true;
		}
	}

	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		if (isAccOff) {
			return;
		}
		sendTimeInfo();
		if (Util.isPort()) {
			updateCarType();
		}

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21CRV) {
			sendStringCmd("E20180");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21_Breeze) {
			sendStringCmd("E20181");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_15_Odyssey_H) {
			sendStringCmd("E20190");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21CRV_Hybrid) {
			sendStringCmd("E20182");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22_Breeze_Hybrid) {
			sendStringCmd("E20183");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CIVI) {
			sendStringCmd("E20184");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_15FF_16LP||AutoCanBusType.eCBT_RAISE_HONDA_21_22Fit==CanApp.getCanBusType()) {
			sendStringCmd("E20185");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_Odyssey) {
			sendStringCmd("E20186");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22ZRV_HIGH
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22ZRV_LOW) {
			sendStringCmd("E20187");
		}else if ( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CRV || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21CRV_TOP ){
			sendStringCmd("E20189");
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23STEPWGN) {
			sendStringCmd("E201B0");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2022_Odyssey) {
			sendStringCmd("E20186");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2024_Odyssey) {
			sendStringCmd("E2018A");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2022_Elysion) {
			sendStringCmd("E20188");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2016_2018_Pilot_NorthAmerican) {
			sendStringCmd("E20191");
		}

		if (Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).equals("com.auto.hcamera.VideoInActivity")){
			sendStringCmd("EF037DF101");
		}else {
			sendStringCmd("EF037DF10F");
		}
	}

	public byte getCatType(){
		byte carData = 0x00;
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21CRV) {
			carData = (byte) 0x80;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21_Breeze) {
			carData = (byte) 0x81;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_15_Odyssey_H) {
			carData = (byte) 0x90;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21CRV_Hybrid) {
			carData = (byte) 0x82;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22_Breeze_Hybrid) {
			carData = (byte) 0x83;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CIVI) {
			carData = (byte) 0x84;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_15FF_16LP||AutoCanBusType.eCBT_RAISE_HONDA_21_22Fit==CanApp.getCanBusType()) {
			carData = (byte) 0x85;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_Odyssey) {
			carData = (byte) 0x86;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22ZRV_HIGH
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22ZRV_LOW) {
			carData = (byte) 0x87;
		}else if ( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22CRV || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21CRV_TOP ){
			carData = (byte) 0x89;
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23STEPWGN) {
			carData = (byte) 0xB0;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2022_Odyssey) {
			carData = (byte) 0x86;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2024_Odyssey) {
			carData = (byte) 0x8A;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2022_Elysion) {
			carData = (byte) 0x88;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2016_2018_Pilot_NorthAmerican) {
			carData = (byte) 0x91;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_1619CIVI_L){
			carData = (byte) 0x01;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_1619CIVI_H){
			carData = (byte) 0x02;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_1719CRV_L){
			carData = (byte) 0x03;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_1719CRV_H){
			carData = (byte) 0x04;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21FIT_L){
			carData = (byte) 0x05;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21FIT_H){
			carData = (byte) 0x06;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_06_11CIVI_L){
			carData = (byte) 0x07;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_06_11CIVI_H){
			carData = (byte) 0x08;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_08TypeR_L){
			carData = (byte) 0x09;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_08TypeR_H){
			carData = (byte) 0x0A;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_03_07ACCORD_L){
			carData = (byte) 0x0B;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_03_07ACCORD_H){
			carData = (byte) 0x0C;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_AVANCIER){
			carData = (byte) 0x10;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_2017_2020_URV){
			carData = (byte) 0x11;
		}else {
			carData = (byte) 0x01;
		}
		return carData;
	}

	Time time = null;
	int old_minute = -1;

	private void sendTimeInfo() {
		ContentResolver cv = null;
		String strTimeFormat = null;
		cv = CanApp.GetInstance().getContentResolver();
		strTimeFormat = Settings.System.getString(cv,
				Settings.System.TIME_12_24);
		int timeFormat = 0;
		if (strTimeFormat != null && strTimeFormat.equals("24")) {
			timeFormat = 0x00;
		} else {
			timeFormat = 1;
		}
		time = new Time();
		time.setToNow();
		byte[] srcCmd = new byte[6];
		for (int index = 0; index < srcCmd.length; index++) {
			srcCmd[index] = 0x00;
		}
		srcCmd[0] = (byte) 0xC6;
		srcCmd[1] = (byte) 0x04;
		srcCmd[2] = (byte) 0x50;
		if (timeFormat == 1){
			srcCmd[3] = (byte) (0x80| (byte) time.hour);
		}else {
			srcCmd[3] = (byte) time.hour;
		}
		srcCmd[4] = (byte) time.minute;
		srcCmd[5] = (byte) time.second;
		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd = null;
		time = null;
	}


	//调节外部气温
	ISettingItem item_Adjust_outside_temp = new SettingItem();
	//燃油消耗量显示时的背景照明,9代雅阁特有
	ISettingItem item_0x01 = new SettingItem();
	//里程A
	ISettingItem item_tripA_reset_timing = new SettingItem();
	//里程B
	ISettingItem item_tripB_reset_timing = new SettingItem();
	//车内灯光减光时间
	ISettingItem item_interior_light_dim_time = new SettingItem();
	//前大灯自动熄灭时间
	ISettingItem item_headlight_auto_off_time = new SettingItem();
	//自动点灯灵敏度[16思域/17CRV/10代雅阁] #
	ISettingItem item_auto_light_sensity = new SettingItem();
	//车内自动上锁联动
	ISettingItem item_door_auto_lock = new SettingItem();
	//车内自动解锁联动
	ISettingItem item_door_auto_unlock = new SettingItem();
	//钥匙遥控解锁模式
	ISettingItem item_key_remote_unlock = new SettingItem();
	//遥控落锁提示
	ISettingItem item_keyless_lock_answer_back = new SettingItem();
	//自动重锁时间
	ISettingItem item_security_relock_timer = new SettingItem();
	//语音报警系统音量[9代雅阁中高配] beep_sys_volume
	ISettingItem item_beep_sys_volume = new SettingItem();
	//锁车保护
	ISettingItem item_lock_protect=new SettingItem();
	//遥控门锁蜂鸣提示
	ISettingItem item_keyless_access_beep = new SettingItem();
	//车辆保养信息重置
	ISettingItem item_reset_maintenan = new SettingItem();
	//恢复出厂
	ISettingItem item_default_all = new SettingItem();
	//TPMS 校正
	ISettingItem item_deflation_warning_sys = new SettingItem();
	//调整报警音量
	ISettingItem item_adjust_alarm_volume = new SettingItem();
	//节能模式背景照明
	ISettingItem item_save_mode_bg_light = new SettingItem();
	//消息提醒 [16思域/17CRV] hd_new_msg
	ISettingItem item_new_msg = new SettingItem();
	//速度里程单位
	ISettingItem item_speed_unit = new SettingItem();
	//转速计显示[16思域/17CRV/10代雅阁/19凌派]
	ISettingItem item_tachometer = new SettingItem();
	//离开锁止个性设定[16思域/17CRV/10代雅阁]walk_away_auto_lock
	ISettingItem item_walk_away_auto_lock = new SettingItem();
	//遥控启动系统开启关闭 remote_reboot_start_stop
	ISettingItem item_remote_reboot_start_stop = new SettingItem();
	//车门解锁模式 hd_door_unlock_mode
	ISettingItem item_door_unlock_mode = new SettingItem();
	//遥控门锁车边灯提示 hd_keyless_access_lightflash
	ISettingItem item_keyless_access_lightflash = new SettingItem();
	//自动车内照明灵敏度 auto_interior_sensitivity
	ISettingItem item_auto_interior_sensitivity = new SettingItem();
	//雨刷和自动大灯联动个性化设定 auto_headlight_wiper
	ISettingItem item_auto_headlight_wiper = new SettingItem();
	//发动机节能自动启停显示
	ISettingItem item_power_save_mode_boot_stop = new SettingItem();
	//语音报警系统音量
	ISettingItem item_voice_alarm_volume = new SettingItem();
	//设定前方危险警告距离
	ISettingItem item_front_warning_distance = new SettingItem();
	//前探提示音
	ISettingItem item_front_car_tips_sound = new SettingItem();
	//暂停LKAS提示音
	ISettingItem item_stop_lkas_sound = new SettingItem();
	//车道偏离辅修系统设定
	ISettingItem item_lane_departure_warning_sys = new SettingItem();
	//转速表设置
	ISettingItem item_speed_meter = new SettingItem();
	//驾驶员注意力检测器 hd_driver_attention
	ISettingItem item_driver_attention = new SettingItem();
	//遥控开启条件设定 elec_door_remote_open
	ISettingItem item_elec_door_remote_open = new SettingItem();
	//使用外手柄电动打开 hd_elec_door_remote_manual
	ISettingItem item_elec_door_remote_manual = new SettingItem();
	//交通标志识别(17CRV中高配/9代,10代雅阁/19凌派/19英斯派)
	ISettingItem item_traffic_icon = new SettingItem();
	//抬头警告[17CRV 高配]  look_up_warn
	ISettingItem item_look_up_warn = new SettingItem();
	//记忆位置联动[17CRV 高配] mem_poi
	ISettingItem item_mem_poi = new SettingItem();
	//电子预警式安全带运动模式[17CRV 高配] elec_safe_sport_m
	ISettingItem item_elec_safe_sport_m = new SettingItem();
	//静态引导线[17CRV 高配/10代雅阁]  bnr_jp_park_v_park_static_line
	ISettingItem item_park_v_park_static_line = new SettingItem();
	//动态引导线[17CRV 高配/10代雅阁]  bnr_jp_park_v_park_dynamic_line
	ISettingItem item_park_v_park_dynamic_line = new SettingItem();
	//在倒车后显示摄像头[17CRV 高配/10代雅阁]   show_cam_when_bk
	ISettingItem item_show_cam_when_bk = new SettingItem();
	//倒车入库的车位宽度   bk_lot_width
	ISettingItem item_bk_lot_width = new SettingItem();
	//后视动态提醒系统 rear_tips_sys
	ISettingItem item_rear_tips_sys = new SettingItem();
	//全景影像系统恢复 reset_360
	ISettingItem item_reset_360 = new SettingItem();
	//后排娱乐多功能系统 rear_media_sys
	ISettingItem item_rear_media_sys = new SettingItem();
	//语音切换
	ISettingItem item_launguage_mode = new SettingItem();
	//删除trip A/B 历史记录
	ISettingItem item_delete_trip_history=new SettingItem();
	//倒挡提示音
	ISettingItem item_back_c_voice = new SettingItem();
	//右视开关
	ISettingItem item_right_vedio = new SettingItem();
	//判断 右视走D1 协议 还是0x7D 协议左右转向灯切换左右视
	ISettingItem item_protocal_D1 = new SettingItem();

	//自动开启行李箱盖(英斯派)
	ISettingItem item_open_lid = new SettingItem();
	//上下车时座椅位置移动(英斯派)
	ISettingItem item_seat_move = new SettingItem();
	//直线驾驶辅助设置
	ISettingItem item_0xC649 = new SettingItem();
	//后排座椅提醒
	ISettingItem item_0xC64A = new SettingItem();
	//油耗单位
	ISettingItem item_0xC63D = new SettingItem();
	//落锁预设置
	ISettingItem item_0xC64B = new SettingItem();
	//自动远光灯
	ISettingItem item_0xC64C = new SettingItem();
	//交通标志识别系统显示设置
	ISettingItem item_0xC64D = new SettingItem();
	//交通标志识别系统限速警告
	ISettingItem item_0xC64E = new SettingItem();
	//限速警告临界值设置
	ISettingItem item_0xC64F = new SettingItem();
	//遥控车窗控制
	ISettingItem item_0xC651 = new SettingItem();
	//盲区监测
	ISettingItem item_0xC652 = new SettingItem();
	//预测性辅助节能
	ISettingItem item_0xC653 = new SettingItem();
 	//语言设置
	ISettingItem item_0xC655 = new SettingItem();
	//指南针方向
	ISettingItem item_0xC65A = new SettingItem();
	//限速警告临界值设置
	ISettingItem item_0xC656=new SettingItem();

	//行驶中默认的摄像头模式
	ISettingItem item_0x35 = new SettingItem();
	//摄像机启动后的倒车画面
	ISettingItem item_0x36 = new SettingItem();
	//低速时摄像头自动显示
	ISettingItem item_0x37 = new SettingItem();
	//预设停车模式设定
	ISettingItem item_0x38 = new SettingItem();
	//返回停车模式设定
	ISettingItem item_0x39 = new SettingItem();
	//十字路口监视器
	ISettingItem item_0x3A = new SettingItem();
	//倒车视频模式设置
	ISettingItem item_0x40 = new SettingItem();
	//后备箱盖感应开闭功能
	ISettingItem item_0x46 = new SettingItem();
	//自动翻折车门后视镜
	ISettingItem item_0x47 = new SettingItem();
	//转折点导向标示
	ISettingItem item_0x48 = new SettingItem();


	//倒车动态设置
	ISettingItem item_0x60 = new SettingItem();
	//播放导航声音提示（车型5）
	ISettingItem item_0x9D = new SettingItem();
	//BSM参考线设置
	ISettingItem item_0x70 = new SettingItem();
	ISettingItem item_0x71 = new SettingItem();
	ISettingItem item_0x54 = new SettingItem();

	//倒车雷达后传感器开关
	ISettingItem item_0xC63B = new SettingItem();
	//前车起步提醒系统
	ISettingItem item_0xC63C = new SettingItem();

	////原车相关
	ISettingItem item_0xF0 = new SettingItem();
	ISettingItem item_0xF1 = new SettingItem();
	ISettingItem item_0xF2 = new SettingItem();
	ISettingItem item_0xF3 = new SettingItem();
	ISettingItem item_0xF4 = new SettingItem();
	ISettingItem item_0xF5 = new SettingItem();
	ISettingItem item_0xF6 = new SettingItem();
	ISettingItem item_0xF7 = new SettingItem();
	ISettingItem item_0xF8 = new SettingItem();
	ISettingItem item_0xF9 = new SettingItem();
	ISettingItem item_0xE0 = new SettingItem();
	ISettingItem item_0xE1 = new SettingItem();
	ISettingItem item_0xE2 = new SettingItem();
	ISettingItem item_0xE3 = new SettingItem();
	ISettingItem item_0xE4 = new SettingItem();
	ISettingItem item_0xE5 = new SettingItem();
	ISettingItem item_0xE6 = new SettingItem();


    //0x7d 数据在 睿志诚_车辆信息_串口通讯协议 文档
	ISettingItem item_0xE603 = new SettingItem();
	ISettingItem item_0xE605 = new SettingItem();
	ISettingItem item_0xE606 = new SettingItem();
	ISettingItem item_0xE607 = new SettingItem();
	ISettingItem item_0xE608 = new SettingItem();


	ArrayList<ISettingItem> settingList_mile_light = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_mile_light = new MenuItem();

	ArrayList<ISettingItem> settingList_lock_set = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_lock_set = new MenuItem();

	ArrayList<ISettingItem> settingList_car_assist = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_car_assist = new MenuItem();

	ArrayList<ISettingItem> settingList_360_set = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_360_set = new MenuItem();

	ArrayList<ISettingItem> settingList_360_set2 = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_360_set2 = new MenuItem();

	ArrayList<ISettingItem> settingList_re_set = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_re_set = new MenuItem();

	ArrayList<ISettingItem> settingList_car_relate = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_car_relate = new MenuItem();

	ArrayList<ISettingItem> settingList_traffic_signs = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_traffic_signs = new MenuItem();

	String[][] Adjust_outside_temp =
			{{"-5","-4","-3", "-2", "-1", "0", "1", "2", "3","4","5"}
					, {"C6020000", "C6020001", "C6020002", "C6020003"
					, "C6020004", "C6020005", "C6020006", "C6020007", "C6020008", "C6020009", "C602000A"}};
	String[][] str_0x01 =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6020100", "C6020101"}};
	String[][] tripA_reset_timing =
			{{getStr(R.string.raise_hd_refuel), getStr(R.string.raise_hd_ignite_off)
					, getStr(R.string.raise_hd_manually)}
					, {"C6020200", "C6020201", "C6020202"}};

	String[][] tripB_reset_timing =
			{{getStr(R.string.raise_hd_refuel), getStr(R.string.raise_hd_ignite_off)
					, getStr(R.string.raise_hd_manually)}
					, {"C6020300", "C6020301", "C6020302"}};

	String[][] tripA_reset_timing_everus =
			{{getStr(R.string.link_to_charging), getStr(R.string.raise_hd_ignite_off)
					, getStr(R.string.raise_hd_manually)}
					, {"C6020200", "C6020201", "C6020202"}};

	String[][] tripB_reset_timing_everus =
			{{getStr(R.string.link_to_charging), getStr(R.string.raise_hd_ignite_off)
					, getStr(R.string.raise_hd_manually)}
					, {"C6020300", "C6020301", "C6020302"}};

	String[][] interior_light_dim_time =
			{{"15" + getStr(R.string.hw_time_unit_sec), "30" + getStr(R.string.hw_time_unit_sec)
					, "60" + getStr(R.string.hw_time_unit_sec)}
					, {"C6020400", "C6020401", "C6020402"}};

	String[][] headlight_auto_off_time = {{getStr(R.string.jac_zero_second), "15" + getStr(
			R.string.hw_time_unit_sec), "30" + getStr(R.string.hw_time_unit_sec)
			, "60" + getStr(R.string.hw_time_unit_sec)}
			, {"C6020500", "C6020501", "C6020502", "C6020503"}};

	String[][] auto_light_sensity = {{getStr(R.string.raise_hd_lower), getStr(
			R.string.raise_hd_low), getStr(R.string.raise_hd_mid),
			getStr(R.string.raise_hd_high), getStr(R.string.raise_hd_higher)}
			, {"C6020600", "C6020601", "C6020602", "C6020603", "C6020604"}};

	String[][] door_auto_lock =
			{{getStr(R.string.raise_hd_veh_speed), getStr(R.string.str_shift_from_p), getStr(
					R.string.hw_gm_close)}
					, {"C6020700", "C6020701", "C6020702"}};

	String[][] door_auto_unlock =
			{{getStr(R.string.str_all_doors_driver_open), getStr(R.string.str_all_doors_shifted_park),
					getStr(R.string.str_all_doors_ignition_switched_off), getStr(R.string.hw_gm_close)}
					, {"C6020800", "C6020801", "C6020802", "C6020803"}};

	String[][] key_remote_unlock =
			{{getStr(R.string.hw_gm_driver_door), getStr(R.string.hw_gm_all_door)}
					, {"C6020900", "C6020901"}};

	String[][] keyless_lock_answer_back =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6020A00", "C6020A01"}};

	String[][] security_relock_timer = {{"30" + getStr(R.string.hw_time_unit_sec), "60" + getStr(
			R.string.hw_time_unit_sec)
			, "90" + getStr(R.string.hw_time_unit_sec)}
			, {"C6020B00", "C6020B01", "C6020B02"}};

	String[][] beep_sys_volume =
			{{getStr(R.string.raise_hd_low), getStr(R.string.raise_hd_high)}
					, {"C6020C00", "C6020C01"}};

	String[][] lock_protect =
			{{getStr(R.string.OFF), getStr(R.string.ON)}
					, {"C6025700", "C6025701"}};

	String[][] keyless_access_beep =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6020D00", "C6020D01"}};

	String[][] reset_maintenan =
			{{""}
					, {"C6020E00"}};

	String[][] default_all =
			{{""}
					, {"C6020F00"}};

	String[][] deflation_warning_sys =
			{{""}
					, {"C6021100"}};

	String[][] adjust_alarm_volume =
			{{getStr(R.string.hw_gm_high), getStr(R.string.hw_gm_mid), getStr(R.string.hw_gm_low)}
					, {"C6021200", "C6021201", "C6021202"}};

	String[][] save_mode_bg_light =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6021300", "C6021301"}};

	String[][] new_msg =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6021400", "C6021401"}};

	String[][] speed_unit =
			{{"km/h", "mph"}
					, {"C6021500", "C6021501"}};

	String[][] tachometer =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6021600", "C6021601"}};

	String[][] walk_away_auto_lock =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6021700", "C6021701"}};

	String[][] remote_reboot_start_stop =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6021800", "C6021801"}};

	String[][] door_unlock_mode =
			{{getStr(R.string.hw_gm_all_door), getStr(R.string.hw_gm_driver_door)}
					, {"C6021900", "C6021901"}};

	String[][] keyless_access_lightflash =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6021A00", "C6021A01"}};

	String[][] auto_interior_sensitivity = {{getStr(R.string.raise_hd_lower), getStr(
			R.string.raise_hd_low), getStr(R.string.raise_hd_mid),
			getStr(R.string.raise_hd_high), getStr(R.string.raise_hd_higher)}
			, {"C6021B00", "C6021B01", "C6021B02", "C6021B03", "C6021B04"}};

	String[][] auto_headlight_wiper =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6021C00", "C6021C01"}};

	String[][] power_save_mode_boot_stop =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6021D00", "C6021D01"}};

	String[][] voice_alarm_volume =
			{{getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_high)}
					, {"C6021E00", "C6021E01"}};

	String[][] front_warning_distance =
			{{getStr(R.string.raise_hd_far), getStr(R.string.hw_gm_mid), getStr(
					R.string.raise_hd_near)}
					, {"C6021F00", "C6021F01", "C6021F02"}};

	String[][] front_car_tips_sound =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6022000", "C6022001"}};
	String[][] stop_lkas_sound =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6022100", "C6022101"}};
	//10代雅阁高配 标准  延迟 仅警告  提前 四个选项。

	String[][] lane_departure_warning_sys_10Accord =
			{{getStr(R.string.raise_hd_standard), getStr(R.string.raise_hd_delay), getStr(
					R.string.raise_hd_warning)
					, getStr(R.string.raise_hd_advance)}
					, {"C6022200", "C6022201", "C6022202", "C6022203"}};
	//20皓影 标准  宽阔 仅警告  狭小 四个选项。
	String[][] lane_departure_warning_sys_20hy =
			{{getStr(R.string.raise_hd_standard), getStr(R.string.wid), getStr(
					R.string.raise_hd_warning)
					, getStr(R.string.narrow)}
					, {"C6022200", "C6022201", "C6022202", "C6022203"}};

	String[][] lane_departure_warning_sys =
			{{getStr(R.string.hw_gm_mid), getStr(R.string.raise_hd_wide), getStr(
					R.string.raise_hd_warning)}
					, {"C6022200", "C6022201", "C6022202"}};

	String[][] speed_meter =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6022300", "C6022301"}};

	String[][] driver_attention =
			{{getStr(R.string.hw_gm_close), getStr(R.string.raise_hd_attention_vision_warn)
					, getStr(R.string.raise_hd_attention_touch_vision_warn)}
					, {"C6022400", "C6022401", "C6022402"}};

	String[][] elec_door_remote_open =
			{{getStr(R.string.raise_hd_elec_door_all), getStr(R.string.raise_hd_elec_door_unlock)}
					, {"C6022500", "C6022501"}};

	String[][] traffic_icon =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6022700", "C6022701"}};

	String[][] look_up_warn =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6022800", "C6022801"}};

	String[][] mem_poi =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6022900", "C6022901"}};

	String[][] elec_safe_sport_m =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6022A00", "C6022A01"}};

	String[][] park_v_park_static_line =
			{{getStr(R.string.raise_hd_nodisp), getStr(R.string.raise_hd_disp)}
					, {"C6022B00", "C6022B01"}};

	String[][] park_v_park_dynamic_line =
			{{getStr(R.string.raise_hd_nodisp), getStr(R.string.raise_hd_disp)}
					, {"C6022C00", "C6022C01"}};

	String[][] show_cam_when_bk =
			{{getStr(R.string.raise_hd_nodisp), getStr(R.string.raise_hd_disp)}
					, {"C6022D00", "C6022D01"}};

	String[][] bk_lot_width =
			{{getStr(R.string.raise_hd_zai), getStr(R.string.raise_hd_kuan)}
					, {"C6022E00", "C6022E01"}};

	String[][] rear_tips_sys =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6022F00", "C6022F01"}};

	String[][] reset_360 =
			{{""}
					, {"C6023000"}};

	String[][] rear_media_sys =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6023100", "C6023101"}};

	String[][] back_c_voice =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6023200", "C6023201"}};

	String[][] open_lid =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6023300", "C6023301"}};

	String[][] seat_move =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6023400", "C6023401"}};

	String[][] seat_0xC649 =
			{{getStr(R.string.str_activated_during_control), getStr(R.string.str_automatic_specified_speed_range)}
					, {"C6024900", "C6024901"}};

	String[][] seat_0xC64A =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6024A00", "C6024A01"}};

	String[][] seat_0xC655 =
			{{getStr(R.string.HDF1_CN), getStr(R.string.HDF1_EN), getStr(R.string.ChineseTW),
					getStr(R.string.tailand), getStr(R.string.Malaysian), getStr(R.string.Indonesian),
					getStr(R.string.korean), getStr(R.string.German), getStr(R.string.Italian),
					getStr(R.string.French), getStr(R.string.Spanish), getStr(R.string.Dutch),
					getStr(R.string.Swedish), getStr(R.string.Norwegian), getStr(R.string.danish),
					getStr(R.string.Portuguese), getStr(R.string.greek), getStr(R.string.Polish),
					getStr(R.string.Turkish), getStr(R.string.str_russian), getStr(R.string.Czech),
					getStr(R.string.magyar), getStr(R.string.romanian), getStr(R.string.Slovenia),
					getStr(R.string.raise_language_arabic), getStr(R.string.bulgarian), getStr(R.string.str_lan_hebrew),
					getStr(R.string.Latvian), getStr(R.string.Lithuanian), getStr(R.string.Serbian),
					getStr(R.string.hrvatski), getStr(R.string.slovak), getStr(R.string.finnish)}
					, {"C6025500", "C6025501", "C6025502", "C6025503",
					"C6025504", "C6025505", "C6025506",
					"C6025507", "C6025508", "C6025509",
					"C602550A", "C602550B", "C602550C",
					"C602550D", "C602550E", "C602550F",
					"C6025510", "C6025511", "C6025512",
					"C6025513", "C6025514", "C6025515",
					"C6025516", "C6025517", "C6025518",
					"C6025519", "C602551A", "C602551B",
					"C602551C", "C602551D", "C602551E",
					"C602551F", "C6025520",}};

	String[][] seat_0xC65A =
			{{getStr(R.string.str_north), getStr(R.string.str_northeast_north),
					getStr(R.string.str_northeast), getStr(R.string.str_east_northeast),
					getStr(R.string.str_east), getStr(R.string.str_southeast_east),
					getStr(R.string.str_southeast), getStr(R.string.str_southeast_south),
					getStr(R.string.str_south), getStr(R.string.str_south_southwest),
					getStr(R.string.str_southwest), getStr(R.string.str_west_southwest),
					getStr(R.string.str_west), getStr(R.string.str_northwest_west),
					getStr(R.string.str_northwest), getStr(R.string.str_north_northwest)}
					, {"C6025A00", "C6025A01", "C6025A02", "C6025A03",
					"C6025A04", "C6025A05", "C6025A06", "C6025A07",
					"C6025A08", "C6025A09", "C6025A0A", "C6025A0B",
					"C6025A0C", "C6025A0D", "C6025A0E", "C6025A0F"}};

	String[][] str_0x35 =
			{{getStr(R.string.forward_screen_panorama), getStr(R.string.previous_screen)
					, getStr(R.string.forward_screen_only), getStr(R.string.left_right_screens)}
					, {"C6023500", "C6023501", "C6023502", "C6023503"}};
	String[][] str_0x36 =
			{{getStr(R.string.backward_screen_panorama), getStr(R.string.previous_screen)
					, getStr(R.string.backward_screen_wide_angle), getStr(
					R.string.backward_screen_standard)}
					, {"C6023600", "C6023601", "C6023602", "C6023603"}};
	String[][] str_0x37 =
			{{getStr(R.string.HDF1_Hide), getStr(R.string.HDF1_Show)}
					, {"C6023700", "C6023701"}};
	String[][] str_0x38 =
			{{getStr(R.string.HDF1_BackStop), getStr(R.string.HDF1_ParallelStop)}
					, {"C6023800", "C6023801"}};
	String[][] str_0x39 =
			{{getStr(R.string.narrow_area_mode), getStr(R.string.wide_area_mode)}
					, {"C6023900", "C6023901"}};
	String[][] str_0x3A =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6023A00", "C6023A01"}};
	String[][] str_0x40 =
			{{getStr(R.string.Standard), getStr(R.string.screen_gj), getStr(R.string.screen_fj),
					getStr(R.string.screen_qgj)}
					, {"C6024000", "C6024001", "C6024002", "C6024003"}};
	String[][] str_0x46 =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6024600", "C6024601"}};
	String[][] str_0x47 =
			{{getStr(R.string.manul_only), getStr(R.string.hw_haval_rear_miroor_auto)}
					, {"C6024700", "C6024701"}};
	String[][] str_0x48 =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6024800", "C6024801"}};

	String[][] str_0x4B =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6024B00", "C6024B01"}};

	String[][] str_0x4C =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6024C00", "C6024C01"}};

	String[][] str_0x4D =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6024D00", "C6024D01"}};

	String[][] str_0x4E =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6024E00", "C6024E01"}};

	String[][] str_0x4F =
			{{ "+0km/h", "+5km/h", "+10km/h","+15km/h"}
					, {"C6024F00", "C6024F01","C6024F02", "C6024F03"}};

	String[][] str_0x51 =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6025100", "C6025101"}};

	String[][] str_0x52 =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6025200", "C6025201"}};

	String[][] str_0x56 =
			{{"+0"+getStr(R.string.mph), "+3"+getStr(R.string.mph),"+5"+getStr(R.string.mph),"+10"+getStr(R.string.mph)}
					, {"C6025600", "C6025601", "C6025602", "C6025603"}};

	String[][] str_0x60 =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6026000", "C6026001"}};

	String[][] str_0x9D =
			{{getStr(R.string.no_sound), getStr(R.string.play_sound)}
					, {"9D0100", "9D0101"}};
	String[][] str_0x70 =
			{{getStr(R.string.hw_gm_no), getStr(R.string.hw_gm_has)}
					, {"C6027000", "C6027001"}};
	String[][] str_0x71 =
			{{getStr(R.string.GMLeftHand), getStr(R.string.GMRightHand)}
					, {"C6027100", "C6027101"}};
	String[][] str_0x54 =
			{{getStr(R.string.Centigrade), getStr(R.string.Fahrenheit)}
					, {"C6025401", "C6025402"}};
	String[][] str_0xC63B =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6023B00", "C6023B01"}};

	String[][] str_0xC63C =
			{{getStr(R.string.hw_gm_close), getStr(R.string.Advance),getStr(R.string.hw_cq_comfort_nomal)}
					, {"C6023C00", "C6023C01", "C6023C02"}};

	String[][] str_0xC63D =
			{{"L/100km", "km/L",}
					, {"C6023D00", "C6023D01",}};

	String[][] str_0xF0 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602F000", "C602F001"}};
	String[][] str_0xF1 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602F100", "C602F101"}};
	String[][] str_0xF2 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602F200", "C602F201"}};
	String[][] str_0xF3 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602F300", "C602F301"}};
	String[][] str_0xF4 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602F400", "C602F401"}};
	String[][] str_0xF5 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602F500", "C602F501"}};
	String[][] str_0xF6 =
			{{""}, {"C602F600"}};
	String[][] str_0xF7 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602F700", "C602F701"}};
	String[][] str_0xF8 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602F800", "C602F801"}};
	String[][] str_0xF9 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602F900", "C602F901"}};

	String[][] str_0xE0 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602E000", "C602E001"}};
	String[][] str_0xE1 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602E100", "C602E101"}};
	String[][] str_0xE2 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602E200", "C602E201"}};
	String[][] str_0xE3 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602E300", "C602E301"}};
	String[][] str_0xE4 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602E400", "C602E401"}};
	String[][] str_0xE5 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602E500", "C602E501"}};
	String[][] str_0xE6 =
			{{getStr(R.string.delete), getStr(R.string.add_more)}
					, {"C602E600", "C602E601"}};

	String[][] launguage_mode =
			{{getStr(R.string.raise_hd_ch), getStr(R.string.raise_hd_eng), getStr(
					R.string.ChineseTW), getStr(R.string.tailand),
					getStr(R.string.Malaysian), getStr(R.string.Indonesian), getStr(
					R.string.korean), getStr(R.string.German),
					getStr(R.string.Italian), getStr(R.string.French), getStr(R.string.Spanish),
					getStr(R.string.Dutch),
					getStr(R.string.Swedish), getStr(R.string.Norwegian), getStr(R.string.danish),
					getStr(R.string.Portuguese),
					getStr(R.string.greek), getStr(R.string.Polish), getStr(R.string.Turkish),
					getStr(R.string.Russian),
					getStr(R.string.Czech), getStr(R.string.magyar), getStr(R.string.romanian),
					getStr(R.string.Slovenian),
					getStr(R.string.raise_language_arabic), getStr(R.string.bulgarian), getStr(
					R.string.str_lan_hebrew), getStr(R.string.Latvian),
					getStr(R.string.Lithuanian), getStr(R.string.Serbian), getStr(
					R.string.hrvatski), getStr(R.string.slovak)
			}
					, {"C6025500", "C6025501", "C6025502", "C6025503", "C6025504", "C6025505",
					"C6025506", "C6025507", "C6025508", "C6025509"
					, "C602550A", "C602550B", "C602550C", "C602550D", "C602550E", "C602550F",
					"C6025510", "C6025511", "C6025512", "C6025513"
					, "C6025514", "C6025515", "C6025516", "C6025517", "C6025518", "C6025519",
					"C602551A", "C602551B", "C602551C", "C602551D"
					, "C602551E", "C602551F"
			}};

	String[][] right_vedio =
			{{getStr(R.string.hw_gm_close), getStr(R.string.str_set_default), getStr(
					R.string.t70_avm_leftturnin)
					, getStr(R.string.t70_avm_rightturnin)}
					, {"", "", "", ""}};

	String[][] elec_door_remote_manual =
			{{ getStr(R.string.raise_hd_elec_open)+"/"+getStr(R.string.raise_hd_manually),getStr(R.string.raise_hd_elec_manual)}
					, {"C6022600", "C6022601"}};

	String[][] str_0x53 =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"C6025300", "C6025301"}};

	private void initSetting() {
		item_Adjust_outside_temp.setItemTitle(getStr(R.string.raise_hd_Adjust_outside_temp));
		item_Adjust_outside_temp.setItemDialogStr(Adjust_outside_temp);

		item_0x01.setItemTitle(getStr(R.string.HDF1_FuelEfficiencyBacklight));
		item_0x01.setItemDialogStr(str_0x01);

		item_tripA_reset_timing.setItemTitle(getStr(R.string.raise_hd_tripA_reset_timing));
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_EVERUS) {
			item_tripA_reset_timing.setItemDialogStr(tripA_reset_timing_everus);
		} else {
			item_tripA_reset_timing.setItemDialogStr(tripA_reset_timing);
		}

		item_tripB_reset_timing.setItemTitle(getStr(R.string.raise_hd_tripB_reset_timing));
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_EVERUS) {
			item_tripB_reset_timing.setItemDialogStr(tripB_reset_timing_everus);
		} else {
			item_tripB_reset_timing.setItemDialogStr(tripB_reset_timing);
		}

		item_interior_light_dim_time.setItemTitle(
				getStr(R.string.raise_hd_interior_light_dim_time));
		item_interior_light_dim_time.setItemDialogStr(interior_light_dim_time);

		item_headlight_auto_off_time.setItemTitle(
				getStr(R.string.raise_hd_headlight_auto_off_time));
		item_headlight_auto_off_time.setItemDialogStr(headlight_auto_off_time);

		item_auto_light_sensity.setItemTitle(getStr(R.string.raise_hd_auto_light_sensity));
		item_auto_light_sensity.setItemDialogStr(auto_light_sensity);

		item_door_auto_lock.setItemTitle(getStr(R.string.raise_hd_door_auto_lock));
		item_door_auto_lock.setItemDialogStr(door_auto_lock);

		item_door_auto_unlock.setItemTitle(getStr(R.string.raise_hd_auto_door_unlock));
		item_door_auto_unlock.setItemDialogStr(door_auto_unlock);


		item_key_remote_unlock.setItemTitle(getStr(R.string.raise_hd_key_remote_unlock));
		item_key_remote_unlock.setItemDialogStr(key_remote_unlock);

		item_keyless_lock_answer_back.setItemTitle(
				getStr(R.string.raise_hd_keyless_lock_answer_back));
		item_keyless_lock_answer_back.setItemDialogStr(keyless_lock_answer_back);

		item_security_relock_timer.setItemTitle(getStr(R.string.raise_hd_security_relock_timer));
		item_security_relock_timer.setItemDialogStr(security_relock_timer);

		item_keyless_access_beep.setItemTitle(getStr(R.string.raise_hd_keyless_access_beep));
		item_keyless_access_beep.setItemDialogStr(keyless_access_beep);

		item_beep_sys_volume.setItemTitle(getStr(R.string.raise_hd_beep_sys_volume));
		item_beep_sys_volume.setItemDialogStr(beep_sys_volume);

		item_lock_protect.setItemTitle(getStr(R.string.str_lock_protect));
		item_lock_protect.setItemDialogStr(lock_protect);

		item_reset_maintenan.setItemTitle(getStr(R.string.raise_hd_reset_maintenan));
		item_reset_maintenan.setItemDialogStr(reset_maintenan);
		item_reset_maintenan.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		item_default_all.setItemTitle(getStr(R.string.raise_hd_default_all));
		item_default_all.setItemDialogStr(default_all);
		item_default_all.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		item_deflation_warning_sys.setItemTitle(getStr(R.string.raise_hd_deflation_warning_sys));
		item_deflation_warning_sys.setItemDialogStr(deflation_warning_sys);
		item_deflation_warning_sys.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		item_adjust_alarm_volume.setItemTitle(getStr(R.string.raise_hd_adjust_alarm_volume));
		item_adjust_alarm_volume.setItemDialogStr(adjust_alarm_volume);

		item_save_mode_bg_light.setItemTitle(getStr(R.string.raise_hd_save_mode_bg_light));
		item_save_mode_bg_light.setItemDialogStr(save_mode_bg_light);

		item_new_msg.setItemTitle(getStr(R.string.raise_hd_new_msg));
		item_new_msg.setItemDialogStr(new_msg);


		item_speed_unit.setItemTitle(getStr(R.string.raise_hd_speed_unit));
		item_speed_unit.setItemDialogStr(speed_unit);

		item_tachometer.setItemTitle(getStr(R.string.raise_hd_tachometer));
		item_tachometer.setItemDialogStr(tachometer);

		item_walk_away_auto_lock.setItemTitle(getStr(R.string.raise_hd_walk_away_auto_lock));
		item_walk_away_auto_lock.setItemDialogStr(walk_away_auto_lock);

		item_remote_reboot_start_stop.setItemTitle(
				getStr(R.string.raise_hd_remote_reboot_start_stop));
		item_remote_reboot_start_stop.setItemDialogStr(remote_reboot_start_stop);

		item_door_unlock_mode.setItemTitle(getStr(R.string.raise_hd_door_unlock_mode));
		item_door_unlock_mode.setItemDialogStr(door_unlock_mode);

		item_keyless_access_lightflash.setItemTitle(
				getStr(R.string.raise_hd_keyless_access_lightflash));
		item_keyless_access_lightflash.setItemDialogStr(keyless_access_lightflash);

		item_auto_interior_sensitivity.setItemTitle(
				getStr(R.string.raise_hd_auto_interior_sensitivity));
		item_auto_interior_sensitivity.setItemDialogStr(auto_interior_sensitivity);

		item_auto_headlight_wiper.setItemTitle(getStr(R.string.raise_hd_auto_headlight_wiper));
		item_auto_headlight_wiper.setItemDialogStr(auto_headlight_wiper);

		item_power_save_mode_boot_stop.setItemTitle(
				getStr(R.string.raise_hd_power_save_mode_boot_stop));
		item_power_save_mode_boot_stop.setItemDialogStr(power_save_mode_boot_stop);

		item_voice_alarm_volume.setItemTitle(getStr(R.string.raise_hd_voice_alarm_volume));
		item_voice_alarm_volume.setItemDialogStr(voice_alarm_volume);

		item_front_warning_distance.setItemTitle(getStr(R.string.raise_hd_front_warning_distance));
		item_front_warning_distance.setItemDialogStr(front_warning_distance);

		item_front_car_tips_sound.setItemTitle(getStr(R.string.raise_hd_acc_front_car_tips_sound));
		item_front_car_tips_sound.setItemDialogStr(front_car_tips_sound);

		item_stop_lkas_sound.setItemTitle(getStr(R.string.raise_hd_stop_lkas_sound));
		item_stop_lkas_sound.setItemDialogStr(stop_lkas_sound);

		if (AutoCanBusType.eCBT_RAISE_HONDA_10ACCORD == CanApp.getCanBusType()
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22_10Accord) {
			item_lane_departure_warning_sys.setItemTitle(
					getStr(R.string.raise_hd_lane_departure_warning_sys));
			item_lane_departure_warning_sys.setItemDialogStr(lane_departure_warning_sys_10Accord);
		} else if (AutoCanBusType.eCBT_RAISE_HONDA_20HY == CanApp.getCanBusType()
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_21_Breeze
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_22_Breeze_Hybrid) {
			item_lane_departure_warning_sys.setItemTitle(
					getStr(R.string.raise_hd_lane_departure_warning_sys));
			item_lane_departure_warning_sys.setItemDialogStr(lane_departure_warning_sys_20hy);
		} else {
			item_lane_departure_warning_sys.setItemTitle(
					getStr(R.string.raise_hd_lane_departure_warning_sys));
			item_lane_departure_warning_sys.setItemDialogStr(lane_departure_warning_sys);
		}

		item_speed_meter.setItemTitle(getStr(R.string.raise_hd_speed_meter));
		item_speed_meter.setItemDialogStr(speed_meter);

		item_driver_attention.setItemTitle(getStr(R.string.raise_hd_driver_attention));
		item_driver_attention.setItemDialogStr(driver_attention);

		item_elec_door_remote_open.setItemTitle(getStr(R.string.raise_hd_elec_door_remote_open));
		item_elec_door_remote_open.setItemDialogStr(elec_door_remote_open);

		item_elec_door_remote_manual.setItemTitle(
				getStr(R.string.raise_hd_elec_door_remote_manual));
		item_elec_door_remote_manual.setItemDialogStr(elec_door_remote_manual);

		item_traffic_icon.setItemTitle(getStr(R.string.raise_hd_traffic_icon));
		item_traffic_icon.setItemDialogStr(traffic_icon);

		item_look_up_warn.setItemTitle(getStr(R.string.raise_hd_look_up_warn));
		item_look_up_warn.setItemDialogStr(look_up_warn);

		item_mem_poi.setItemTitle(getStr(R.string.raise_hd_mem_poi));
		item_mem_poi.setItemDialogStr(mem_poi);

		item_elec_safe_sport_m.setItemTitle(getStr(R.string.raise_hd_elec_safe_sport_m));
		item_elec_safe_sport_m.setItemDialogStr(elec_safe_sport_m);

		item_park_v_park_static_line.setItemTitle(getStr(R.string.bnr_jp_park_v_park_static_line));
		item_park_v_park_static_line.setItemDialogStr(park_v_park_static_line);

		item_park_v_park_dynamic_line.setItemTitle(
				getStr(R.string.bnr_jp_park_v_park_dynamic_line));
		item_park_v_park_dynamic_line.setItemDialogStr(park_v_park_dynamic_line);

		item_show_cam_when_bk.setItemTitle(getStr(R.string.raise_hd_show_cam_when_bk));
		item_show_cam_when_bk.setItemDialogStr(show_cam_when_bk);

		item_bk_lot_width.setItemTitle(getStr(R.string.raise_hd_bk_lot_width));
		item_bk_lot_width.setItemDialogStr(bk_lot_width);

		item_rear_tips_sys.setItemTitle(getStr(R.string.raise_hd_rear_tips_sys));
		item_rear_tips_sys.setItemDialogStr(rear_tips_sys);

		item_reset_360.setItemTitle(getStr(R.string.raise_hd_reset_360));
		item_reset_360.setItemDialogStr(reset_360);
		item_reset_360.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		item_rear_media_sys.setItemTitle(getStr(R.string.raise_hd_rear_media_sys));
		item_rear_media_sys.setItemDialogStr(rear_media_sys);

		item_back_c_voice.setItemTitle(getStr(R.string.raise_hd_backcar_v));
		item_back_c_voice.setItemDialogStr(back_c_voice);

		item_open_lid.setItemTitle(getStr(R.string.raise_hd_open_lid));
		item_open_lid.setItemDialogStr(open_lid);

		item_seat_move.setItemTitle(getStr(R.string.raise_hd_seat_move));
		item_seat_move.setItemDialogStr(seat_move);

		item_0xC649.setItemTitle(getStr(R.string.str_straight_line_driving));
		item_0xC649.setItemDialogStr(seat_0xC649);

		item_0xC64A.setItemTitle(getStr(R.string.str_rear_seat_warning));
		item_0xC64A.setItemDialogStr(seat_0xC64A);

		item_0xC63D.setItemTitle(getStr(R.string.bnr_gz_unit_oil));
		item_0xC63D.setItemDialogStr(str_0xC63D);

		item_0xC64B.setItemTitle(getStr(R.string.str_lock_pre_set));
		item_0xC64B.setItemDialogStr(str_0x4B);

		item_0xC651.setItemTitle(getStr(R.string.hw_gm_tele_win_ctrl));
		item_0xC651.setItemDialogStr(str_0x51);

		item_0xC64C.setItemTitle(getStr(R.string.AutomaticHighBeams));
		item_0xC64C.setItemDialogStr(str_0x4C);

		item_0xC64D.setItemTitle(getStr(R.string.str_traffic_sign_display));
		item_0xC64D.setItemDialogStr(str_0x4D);

		item_0xC64E.setItemTitle(getStr(R.string.str_traffic_sign_limit));
		item_0xC64E.setItemDialogStr(str_0x4E);

		item_0xC64F.setItemTitle(getStr(R.string.str_limit_warning_threshold));
		item_0xC64F.setItemDialogStr(str_0x4F);

		item_0xC652.setItemTitle(getStr(R.string.RCheryVlindAreaDetect));
		item_0xC652.setItemDialogStr(str_0x52);

		item_0xC656.setItemTitle(getStr(R.string.str_limit_warning_threshold));
		item_0xC656.setItemDialogStr(str_0x56);

		item_0xC653.setItemTitle(getStr(R.string.str_auxiliary_energy_saving));
		item_0xC653.setItemDialogStr(str_0x53);

		item_0xC655.setItemTitle(getStr(R.string.HDF1_Language));
		item_0xC655.setItemDialogStr(seat_0xC655);

		item_0xC65A.setItemTitle(getStr(R.string.str_compass_direction));
		item_0xC65A.setItemDialogStr(seat_0xC65A);

		item_0x35.setItemTitle(getStr(R.string.HDF1_CameraStateWhenDriving));
		item_0x35.setItemDialogStr(str_0x35);
		item_0x36.setItemTitle(getStr(R.string.HDF1_BackcarViewCameraOn));
		item_0x36.setItemDialogStr(str_0x36);
		item_0x37.setItemTitle(getStr(R.string.HDF1_CameraShowSpeedLow));
		item_0x37.setItemDialogStr(str_0x37);
		item_0x38.setItemTitle(getStr(R.string.HDF1_PreParkMode));
		item_0x38.setItemDialogStr(str_0x38);
		item_0x39.setItemTitle(getStr(R.string.return_parking_setting));
		item_0x39.setItemDialogStr(str_0x39);
		item_0x3A.setItemTitle(getStr(R.string.HDF1_CrossListener));
		item_0x3A.setItemDialogStr(str_0x3A);
		item_0x40.setItemTitle(getStr(R.string.bnr_reverse_set));
		item_0x40.setItemDialogStr(str_0x40);
		item_0x46.setItemTitle(getStr(R.string.trunk_sense_open_function));
		item_0x46.setItemDialogStr(str_0x46);
		item_0x47.setItemTitle(getStr(R.string.auto_fold_door_rear_mirror));
		item_0x47.setItemDialogStr(str_0x47);
		item_0x48.setItemTitle(getStr(R.string.turning_point_sign));
		item_0x48.setItemDialogStr(str_0x48);
		item_0x60.setItemTitle(getStr(R.string.backcar_dynamic_set));
		item_0x60.setItemDialogStr(str_0x60);
		item_0x9D.setItemTitle(getStr(R.string.navigation_sound_prompt));
		item_0x9D.setItemDialogStr(str_0x9D);
		item_0x70.setItemTitle(getStr(R.string.BSM_guide_line));
		item_0x70.setItemDialogStr(str_0x70);
		item_0x71.setItemTitle(getStr(R.string.str_main_position));
		item_0x71.setItemDialogStr(str_0x71);
		item_0x71.setItemIndex((Integer) mSharedPreferencesUtil.get("left_right_rudder", 0));
		item_0x54.setItemTitle(getStr(R.string.ras_hanten_temp));
		item_0x54.setItemDialogStr(str_0x54);

		item_0xC63B.setItemTitle(getStr(R.string.backcar_radar_rear_sensor));
		item_0xC63B.setItemDialogStr(str_0xC63B);
		item_0xC63C.setItemTitle(getStr(R.string.str_vehicle_front_system));
		item_0xC63C.setItemDialogStr(str_0xC63C);

		item_0xF0.setItemTitle(getStr(R.string.honda_icon_1));
		item_0xF0.setItemDialogStr(str_0xF0);
		item_0xF1.setItemTitle(getStr(R.string.honda_icon_2));
		item_0xF1.setItemDialogStr(str_0xF1);
		item_0xF2.setItemTitle(getStr(R.string.honda_icon_3));
		item_0xF2.setItemDialogStr(str_0xF2);
		item_0xF3.setItemTitle(getStr(R.string.honda_icon_4));
		item_0xF3.setItemDialogStr(str_0xF3);
		item_0xF4.setItemTitle(getStr(R.string.honda_icon_5));
		item_0xF4.setItemDialogStr(str_0xF4);
		item_0xF5.setItemTitle(getStr(R.string.honda_icon_6));
		item_0xF5.setItemDialogStr(str_0xF5);
		item_0xF6.setItemTitle(getStr(R.string.honda_icon_7));
		item_0xF6.setItemDialogStr(str_0xF6);
		item_0xF6.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		item_0xF7.setItemTitle(getStr(R.string.SMS_Email));
		item_0xF7.setItemDialogStr(str_0xF7);
		item_0xF8.setItemTitle(getStr(R.string.navi_icon));
		item_0xF8.setItemDialogStr(str_0xF8);
		item_0xF9.setItemTitle(getStr(R.string.str_driving_support_icon));
		item_0xF9.setItemDialogStr(str_0xF9);

		item_launguage_mode.setItemTitle(getStr(R.string.raise_hd_launguage_mode));
		item_launguage_mode.setItemDialogStr(launguage_mode);

		item_delete_trip_history.setItemTitle(getStr(R.string.delete)+"tripA/B-"+getStr(R.string.str_historical_record));
		String[][] str_delete_trip={
				{getStr(R.string.delete)+"tripA",getStr(R.string.delete)+"tripB"},
				{"C6026201","C6026202"}
		};
		item_delete_trip_history.setItemDialogStr(str_delete_trip);
		//0 关。1 默认。 2 右舵车，左转向灯触发。  3 左舵车，右转向灯触发。
		int value = (Integer) mSharedPreferencesUtil.get("honda_right_vedio", 0);
		item_right_vedio.setItemDialogStr(right_vedio);
		item_right_vedio.setItemIndex(value);
		mHaveRightVedio = value;
		item_right_vedio.setItemTitle(getStr(R.string.honda_right_video));
		item_right_vedio.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

		item_0xE603.setItemTitle(getStr(R.string.str_screen_size_set));
		String[][] str_0xC603 = {
				{getStr(R.string.str_set_default),"1","2","3","4","5"},
				{"", "", "", "", "", "", }
		};
		item_0xE603.setItemDialogStr(str_0xC603);

		item_0xE605.setItemTitle(getStr(R.string.str_ahd_mode_setting));
		String[][] str_0xC605 = {
				{getStr(R.string.str_center_display),getStr(R.string.str_full_screen_display)},
				{"", ""}
		};
		item_0xE605.setItemDialogStr(str_0xC605);

		item_0xE606.setItemTitle(getStr(R.string.str_ahd_resolution_setting));
		String[][] str_0xC606 = {
				{"1280x720@30HZ","1280x720@25HZ"},
				{"", ""}
		};
		item_0xE606.setItemDialogStr(str_0xC606);

		item_0xE607.setItemTitle(getStr(R.string.str_ahd_horizontal_value));
		item_0xE607.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		String str07 = (String) mSharedPreferencesUtil.get("raise_honda_ahd_horizontal", "+0");
		item_0xE607.setShowValue(str07);

		item_0xE608.setItemTitle(getStr(R.string.str_ahd_vertical_value));
		item_0xE608.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		String str08 = (String) mSharedPreferencesUtil.get("raise_honda_ahd_vertical", "+0");
		item_0xE608.setShowValue(str08);

			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_Adjust_outside_temp);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_tripA_reset_timing);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_tripB_reset_timing);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_interior_light_dim_time);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_headlight_auto_off_time);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_auto_light_sensity);

			settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_auto_lock);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_auto_unlock);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_key_remote_unlock);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_keyless_lock_answer_back);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_security_relock_timer);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_keyless_access_beep);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_lock_protect);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_adjust_alarm_volume);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_save_mode_bg_light);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_new_msg);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_speed_unit);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_tachometer);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_walk_away_auto_lock);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_remote_reboot_start_stop);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_unlock_mode);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_keyless_access_lightflash);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_auto_interior_sensitivity);
		settingList_lock_set = addToSettingItem(settingList_lock_set,
				item_0xC651);
			settingList_re_set = addToSettingItem(settingList_re_set, item_reset_maintenan);
			settingList_re_set = addToSettingItem(settingList_re_set, item_default_all);
			settingList_re_set = addToSettingItem(settingList_re_set, item_deflation_warning_sys);

			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_auto_headlight_wiper);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_power_save_mode_boot_stop);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_voice_alarm_volume);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_front_warning_distance);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_front_car_tips_sound);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_stop_lkas_sound);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_lane_departure_warning_sys);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_speed_meter);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_driver_attention);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_elec_door_remote_open);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_elec_door_remote_manual);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x40);
//			settingList_car_assist = addToSettingItem(settingList_car_assist, item_launguage_mode);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x60);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x70);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x71);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x54);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF0);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF1);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF2);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF3);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF4);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF5);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF6);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF7);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF8);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF9);
				item_0xE0.setItemTitle(getStr(R.string.raise_auto_cool)+getStr(R.string.raise_icon));
				item_0xE0.setItemDialogStr(str_0xE0);
				item_0xE1.setItemTitle(getStr(R.string.raise_auto_heat)+getStr(R.string.raise_icon));
				item_0xE1.setItemDialogStr(str_0xE1);
				item_0xE2.setItemTitle(getStr(R.string.fast_cool_down)+getStr(R.string.raise_icon));
				item_0xE2.setItemDialogStr(str_0xE2);
				item_0xE3.setItemTitle(getStr(R.string.raise_fast_defrost)+getStr(R.string.raise_icon));
				item_0xE3.setItemDialogStr(str_0xE3);
				item_0xE4.setItemTitle(getStr(R.string.UserSettings)+"1"+getStr(R.string.raise_icon));
				item_0xE4.setItemDialogStr(str_0xE4);
				item_0xE5.setItemTitle(getStr(R.string.UserSettings)+"2"+getStr(R.string.raise_icon));
				item_0xE5.setItemDialogStr(str_0xE5);
				item_0xE6.setItemTitle(getStr(R.string.UserSettings)+"3"+getStr(R.string.raise_icon));
				item_0xE6.setItemDialogStr(str_0xE6);
				settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE0);
				settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE1);
				settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE2);
				settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE3);
				settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE4);
				settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE5);
				settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE6);

			menuSetting_mile_light.setMenuTitle(getStr(R.string.raise_mile_light));
			menuSetting_mile_light.setSettingItem(settingList_mile_light);
			menuSetting_lock_set.setMenuTitle(getStr(R.string.raise_lock_set));
			menuSetting_lock_set.setSettingItem(settingList_lock_set);
			menuSetting_re_set.setMenuTitle(getStr(R.string.raise_re_set));
			menuSetting_re_set.setSettingItem(settingList_re_set);
			menuSetting_car_assist.setMenuTitle(getStr(R.string.raise_hd_car_assist));
			menuSetting_car_assist.setSettingItem(settingList_car_assist);
			menuSetting_car_relate.setMenuTitle(getStr(R.string.cd_original_car));
			menuSetting_car_relate.setSettingItem(settingList_car_relate);
			allMenu = addToMenu(allMenu, menuSetting_mile_light);
			allMenu = addToMenu(allMenu, menuSetting_lock_set);
			allMenu = addToMenu(allMenu, menuSetting_re_set);
			allMenu = addToMenu(allMenu, menuSetting_car_assist);
			allMenu = addToMenu(allMenu, menuSetting_car_relate);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x9D);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x71);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x54);
			menuSetting_car_assist.setMenuTitle(getStr(R.string.raise_hd_car_assist));
			menuSetting_car_assist.setSettingItem(settingList_car_assist);
			allMenu = addToMenu(allMenu, menuSetting_car_assist);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_Adjust_outside_temp);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_tripA_reset_timing);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_tripB_reset_timing);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_interior_light_dim_time);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_headlight_auto_off_time);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_auto_light_sensity);

			settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_auto_lock);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_auto_unlock);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_key_remote_unlock);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_keyless_lock_answer_back);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_security_relock_timer);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_keyless_access_beep);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_lock_protect);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_adjust_alarm_volume);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_save_mode_bg_light);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_new_msg);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_speed_unit);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_tachometer);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_walk_away_auto_lock);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_remote_reboot_start_stop);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_unlock_mode);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_keyless_access_lightflash);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_auto_interior_sensitivity);

			settingList_re_set = addToSettingItem(settingList_re_set, item_reset_maintenan);
			settingList_re_set = addToSettingItem(settingList_re_set, item_default_all);
			settingList_re_set = addToSettingItem(settingList_re_set, item_deflation_warning_sys);

			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_auto_headlight_wiper);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_power_save_mode_boot_stop);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_voice_alarm_volume);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_front_warning_distance);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_front_car_tips_sound);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_stop_lkas_sound);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_lane_departure_warning_sys);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_speed_meter);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_driver_attention);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_elec_door_remote_open);
			settingList_car_assist = addToSettingItem(settingList_car_assist,
					item_elec_door_remote_manual);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x40);
				settingList_car_assist = addToSettingItem(settingList_car_assist,
						item_traffic_icon);
				settingList_car_assist = addToSettingItem(settingList_car_assist,
						item_look_up_warn);
				settingList_car_assist = addToSettingItem(settingList_car_assist, item_mem_poi);
//			settingList_car_assist = addToSettingItem(settingList_car_assist, item_launguage_mode);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x60);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x70);

				settingList_360_set = addToSettingItem(settingList_360_set, item_elec_safe_sport_m);
				settingList_360_set = addToSettingItem(settingList_360_set,
						item_park_v_park_static_line);
				settingList_360_set = addToSettingItem(settingList_360_set,
						item_park_v_park_dynamic_line);
				settingList_360_set = addToSettingItem(settingList_360_set, item_show_cam_when_bk);
				settingList_360_set = addToSettingItem(settingList_360_set, item_bk_lot_width);
				settingList_360_set = addToSettingItem(settingList_360_set, item_rear_tips_sys);
				settingList_360_set = addToSettingItem(settingList_360_set, item_reset_360);
				settingList_360_set = addToSettingItem(settingList_360_set, item_rear_media_sys);
				settingList_360_set = addToSettingItem(settingList_360_set, item_back_c_voice);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF0);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF1);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF2);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF3);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF4);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF5);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF6);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF7);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF8);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF9);
			menuSetting_mile_light.setMenuTitle(getStr(R.string.raise_mile_light));
			menuSetting_mile_light.setSettingItem(settingList_mile_light);
			menuSetting_lock_set.setMenuTitle(getStr(R.string.raise_lock_set));
			menuSetting_lock_set.setSettingItem(settingList_lock_set);
			menuSetting_re_set.setMenuTitle(getStr(R.string.raise_re_set));
			menuSetting_re_set.setSettingItem(settingList_re_set);
			menuSetting_car_assist.setMenuTitle(getStr(R.string.raise_hd_car_assist));
			menuSetting_car_assist.setSettingItem(settingList_car_assist);
			menuSetting_360_set.setMenuTitle(getStr(R.string.raise_360_set));
			menuSetting_360_set.setSettingItem(settingList_360_set);
			menuSetting_car_relate.setMenuTitle(getStr(R.string.cd_original_car));
			menuSetting_car_relate.setSettingItem(settingList_car_relate);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x71);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x54);
			allMenu = addToMenu(allMenu, menuSetting_mile_light);
			allMenu = addToMenu(allMenu, menuSetting_lock_set);
			allMenu = addToMenu(allMenu, menuSetting_re_set);
			allMenu = addToMenu(allMenu, menuSetting_car_assist);
				allMenu = addToMenu(allMenu, menuSetting_360_set);
			allMenu = addToMenu(allMenu, menuSetting_car_relate);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_auto_lock);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_auto_unlock);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_key_remote_unlock);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_speed_unit);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_unlock_mode);

			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x40);
//			settingList_car_assist = addToSettingItem(settingList_car_assist, item_launguage_mode);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x60);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x70);

			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF0);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF1);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF2);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF3);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF4);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF5);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF6);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF7);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF8);
			settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF9);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x71);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x54);

			menuSetting_lock_set.setMenuTitle(getStr(R.string.raise_lock_set));
			menuSetting_lock_set.setSettingItem(settingList_lock_set);
			menuSetting_car_assist.setMenuTitle(getStr(R.string.raise_hd_car_assist));
			menuSetting_car_assist.setSettingItem(settingList_car_assist);
			menuSetting_car_relate.setMenuTitle(getStr(R.string.cd_original_car));
			menuSetting_car_relate.setSettingItem(settingList_car_relate);
			allMenu = addToMenu(allMenu, menuSetting_lock_set);
			allMenu = addToMenu(allMenu, menuSetting_car_assist);
			allMenu = addToMenu(allMenu, menuSetting_car_relate);

			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_Adjust_outside_temp);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_tripA_reset_timing);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_tripB_reset_timing);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_interior_light_dim_time);
			settingList_mile_light = addToSettingItem(settingList_mile_light,
					item_headlight_auto_off_time);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_keyless_lock_answer_back);
			settingList_lock_set = addToSettingItem(settingList_lock_set,
					item_security_relock_timer);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_keyless_access_beep);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_lock_protect);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_adjust_alarm_volume);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_0x48);
//			settingList_car_assist = addToSettingItem(settingList_car_assist, item_launguage_mode);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x40);
			settingList_360_set = addToSettingItem(settingList_360_set, item_back_c_voice);
			settingList_re_set = addToSettingItem(settingList_re_set, item_deflation_warning_sys);
			//
			menuSetting_mile_light.setMenuTitle(getStr(R.string.raise_mile_light));
			menuSetting_mile_light.setSettingItem(settingList_mile_light);
			menuSetting_lock_set.setMenuTitle(getStr(R.string.raise_lock_set));
			menuSetting_lock_set.setSettingItem(settingList_lock_set);
			menuSetting_car_assist.setMenuTitle(getStr(R.string.raise_hd_car_assist));
			menuSetting_car_assist.setSettingItem(settingList_car_assist);
			menuSetting_360_set.setMenuTitle(getStr(R.string.raise_360_set));
			menuSetting_360_set.setSettingItem(settingList_360_set);
			menuSetting_re_set.setMenuTitle(getStr(R.string.raise_re_set));
			menuSetting_re_set.setSettingItem(settingList_re_set);
			menuSetting_car_relate.setMenuTitle(getStr(R.string.cd_original_car));
			menuSetting_car_relate.setSettingItem(settingList_car_relate);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x71);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x54);
			allMenu = addToMenu(allMenu, menuSetting_mile_light);
			allMenu = addToMenu(allMenu, menuSetting_lock_set);
			allMenu = addToMenu(allMenu, menuSetting_car_assist);
			allMenu = addToMenu(allMenu, menuSetting_360_set);
			allMenu = addToMenu(allMenu, menuSetting_re_set);

			settingList_mile_light = addToSettingItem(settingList_mile_light, item_0x01);

		settingList_mile_light = addToSettingItem(settingList_mile_light, item_tripA_reset_timing);
		settingList_mile_light = addToSettingItem(settingList_mile_light, item_tripB_reset_timing);
		settingList_mile_light = addToSettingItem(settingList_mile_light,
				item_interior_light_dim_time);
		settingList_mile_light = addToSettingItem(settingList_mile_light,
				item_headlight_auto_off_time);
		settingList_mile_light = addToSettingItem(settingList_mile_light, item_auto_light_sensity);
		//=================================================
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_auto_lock);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_auto_unlock);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_key_remote_unlock);
		settingList_lock_set = addToSettingItem(settingList_lock_set,
				item_keyless_lock_answer_back);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_security_relock_timer);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_beep_sys_volume); //9代雅阁中配
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_lock_protect);

			settingList_lock_set = addToSettingItem(settingList_lock_set, item_0x48);

		settingList_lock_set = addToSettingItem(settingList_lock_set, item_keyless_access_beep);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_lock_protect);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_adjust_alarm_volume);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_save_mode_bg_light);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_new_msg);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_speed_unit);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_tachometer);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_walk_away_auto_lock);
		settingList_lock_set = addToSettingItem(settingList_lock_set,
				item_remote_reboot_start_stop);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_door_unlock_mode);
		settingList_lock_set = addToSettingItem(settingList_lock_set,
				item_keyless_access_lightflash);
		settingList_lock_set = addToSettingItem(settingList_lock_set,
				item_auto_interior_sensitivity);
//			settingList_lock_set=addToSettingItem(settingList_lock_set, item_open_lid);
			settingList_lock_set=addToSettingItem(settingList_lock_set, item_seat_move);


			settingList_lock_set = addToSettingItem(settingList_lock_set, item_0xC649);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_0xC64A);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_0xC63D);
			settingList_lock_set = addToSettingItem(settingList_lock_set, item_0xC65A);

		settingList_lock_set = addToSettingItem(settingList_lock_set, item_0xC655);

			settingList_lock_set = addToSettingItem(settingList_lock_set, item_0xC653);

			settingList_lock_set = addToSettingItem(settingList_lock_set, item_0x46);

		settingList_lock_set = addToSettingItem(settingList_lock_set, item_0x47);
		settingList_lock_set = addToSettingItem(settingList_lock_set, item_open_lid);
		settingList_car_assist = addToSettingItem(settingList_car_assist,
				item_auto_headlight_wiper);
		settingList_car_assist = addToSettingItem(settingList_car_assist,
				item_power_save_mode_boot_stop);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_voice_alarm_volume);
		settingList_car_assist = addToSettingItem(settingList_car_assist,
				item_front_warning_distance);
		settingList_car_assist = addToSettingItem(settingList_car_assist,
				item_front_car_tips_sound);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_stop_lkas_sound);
		settingList_car_assist = addToSettingItem(settingList_car_assist,
				item_lane_departure_warning_sys);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_speed_meter);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_driver_attention);
		settingList_car_assist = addToSettingItem(settingList_car_assist,
				item_elec_door_remote_open);
		settingList_car_assist = addToSettingItem(settingList_car_assist,
				item_elec_door_remote_manual);
		settingList_car_assist = addToSettingItem(settingList_car_assist,
				item_0x46);
		settingList_car_assist = addToSettingItem(settingList_car_assist,
				item_look_up_warn);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0xC63B);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_0xC63C);

			settingList_car_assist = addToSettingItem(settingList_car_assist, item_traffic_icon);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_look_up_warn);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_mem_poi);
			settingList_car_assist = addToSettingItem(settingList_car_assist, item_traffic_icon);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_launguage_mode);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_delete_trip_history);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_right_vedio);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x60);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x70);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x71);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_0x54);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_0xC63B);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_0xC63C);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_0xC64C);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_mem_poi);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_elec_safe_sport_m);
		settingList_car_assist = addToSettingItem(settingList_car_assist, item_0xC656);

		//======================================================

			settingList_360_set = addToSettingItem(settingList_360_set, item_elec_safe_sport_m);
			settingList_360_set = addToSettingItem(settingList_360_set,
					item_park_v_park_static_line);
			settingList_360_set = addToSettingItem(settingList_360_set,
					item_park_v_park_dynamic_line);
			settingList_360_set = addToSettingItem(settingList_360_set, item_show_cam_when_bk);
			settingList_360_set = addToSettingItem(settingList_360_set, item_bk_lot_width);
			settingList_360_set = addToSettingItem(settingList_360_set, item_rear_tips_sys);
			settingList_360_set = addToSettingItem(settingList_360_set, item_reset_360);
			settingList_360_set = addToSettingItem(settingList_360_set, item_rear_media_sys);
			settingList_360_set = addToSettingItem(settingList_360_set, item_back_c_voice);
			settingList_360_set = addToSettingItem(settingList_360_set, item_0x35);
			settingList_360_set = addToSettingItem(settingList_360_set, item_0x36);
			settingList_360_set = addToSettingItem(settingList_360_set, item_0x37);
			settingList_360_set = addToSettingItem(settingList_360_set, item_0x38);
			settingList_360_set = addToSettingItem(settingList_360_set, item_0x39);
			settingList_360_set = addToSettingItem(settingList_360_set, item_0x3A);
		//========================================================
		settingList_re_set = addToSettingItem(settingList_re_set, item_reset_maintenan);
		settingList_re_set = addToSettingItem(settingList_re_set, item_default_all);
		settingList_re_set = addToSettingItem(settingList_re_set, item_deflation_warning_sys);
		//========================================================

		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF0);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF1);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF2);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF3);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF4);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF5);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF6);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF7);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF8);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xF9);
		item_0xE0.setItemTitle(getStr(R.string.raise_auto_cool)+getStr(R.string.raise_icon));
		item_0xE0.setItemDialogStr(str_0xE0);
		item_0xE1.setItemTitle(getStr(R.string.raise_auto_heat)+getStr(R.string.raise_icon));
		item_0xE1.setItemDialogStr(str_0xE1);
		item_0xE2.setItemTitle(getStr(R.string.fast_cool_down)+getStr(R.string.raise_icon));
		item_0xE2.setItemDialogStr(str_0xE2);
		item_0xE3.setItemTitle(getStr(R.string.raise_fast_defrost)+getStr(R.string.raise_icon));
		item_0xE3.setItemDialogStr(str_0xE3);
		item_0xE4.setItemTitle(getStr(R.string.UserSettings)+"1"+getStr(R.string.raise_icon));
		item_0xE4.setItemDialogStr(str_0xE4);
		item_0xE5.setItemTitle(getStr(R.string.UserSettings)+"2"+getStr(R.string.raise_icon));
		item_0xE5.setItemDialogStr(str_0xE5);
		item_0xE6.setItemTitle(getStr(R.string.UserSettings)+"3"+getStr(R.string.raise_icon));
		item_0xE6.setItemDialogStr(str_0xE6);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE0);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE1);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE2);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE3);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE4);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE5);
		settingList_car_relate = addToSettingItem(settingList_car_relate, item_0xE6);

			settingList_lock_set = addToSettingItem(settingList_lock_set, item_0xC64B);

		settingList_360_set2 = addToSettingItem(settingList_360_set2, item_0xE603);
		settingList_360_set2 = addToSettingItem(settingList_360_set2, item_0xE605);
		settingList_360_set2 = addToSettingItem(settingList_360_set2, item_0xE606);
		settingList_360_set2 = addToSettingItem(settingList_360_set2, item_0xE607);
		settingList_360_set2 = addToSettingItem(settingList_360_set2, item_0xE608);

		menuSetting_mile_light.setMenuTitle(getStr(R.string.raise_mile_light));
		menuSetting_mile_light.setSettingItem(settingList_mile_light);

		menuSetting_lock_set.setMenuTitle(getStr(R.string.raise_lock_set));
		menuSetting_lock_set.setSettingItem(settingList_lock_set);

		menuSetting_car_assist.setMenuTitle(getStr(R.string.raise_hd_car_assist));
		menuSetting_car_assist.setSettingItem(settingList_car_assist);

		menuSetting_360_set.setMenuTitle(getStr(R.string.raise_360_set));
		menuSetting_360_set.setSettingItem(settingList_360_set);

		menuSetting_360_set2.setMenuTitle("AHD"+getStr(R.string.time_set));
		menuSetting_360_set2.setSettingItem(settingList_360_set2);

		menuSetting_re_set.setMenuTitle(getStr(R.string.raise_re_set));
		menuSetting_re_set.setSettingItem(settingList_re_set);

		menuSetting_car_relate.setMenuTitle(getStr(R.string.cd_original_car));
		menuSetting_car_relate.setSettingItem(settingList_car_relate);

		allMenu = addToMenu(allMenu, menuSetting_mile_light);
		allMenu = addToMenu(allMenu, menuSetting_lock_set);
		allMenu = addToMenu(allMenu, menuSetting_car_assist);
			allMenu = addToMenu(allMenu, menuSetting_360_set);

		allMenu = addToMenu(allMenu, menuSetting_re_set);
		allMenu = addToMenu(allMenu, menuSetting_car_relate);
		allMenu = addToMenu(allMenu, menuSetting_360_set2);

			settingList_traffic_signs = addToSettingItem(settingList_traffic_signs, item_0xC64F);
			settingList_traffic_signs = addToSettingItem(settingList_traffic_signs, item_0xC64D);
			settingList_traffic_signs = addToSettingItem(settingList_traffic_signs, item_0xC64E);
			settingList_traffic_signs = addToSettingItem(settingList_traffic_signs, item_0xC652);
			menuSetting_traffic_signs.setMenuTitle(getStr(R.string.HDF1_TransportTagRegonizeSystem));
			menuSetting_traffic_signs.setSettingItem(settingList_traffic_signs);
			allMenu = addToMenu(allMenu, menuSetting_traffic_signs);
	}

	ArrayList<ISettingItem> settingLightList = new ArrayList<ISettingItem>();
	IMenuItem menuLightSetting = new MenuItem();

	ISettingItem item_accord9_light;
	ISettingItem item_contrast = new SettingItem();
	ISettingItem item_saturation = new SettingItem();
	ISettingItem item_screen = new SettingItem();
	ISettingItem item_bg_color = new SettingItem();
	Object[][] light_obj =
			{{R.string.golf_Minimum}
					, {"000000"}};

	String[][] screen_mode =
			{{getStr(R.string.raise_hd_backlight_mode_close)
					, getStr(R.string.raise_hd_backlight_mode_day)
					, getStr(R.string.raise_hd_backlight_mode_night)}
					, {"C6024200", "C6024201", "C6024202"}};

	String[][] bg_color =
			{{getStr(R.string.raise_hd_color_blue), getStr(R.string.raise_hd_color_amber)
					, getStr(R.string.raise_hd_color_red), getStr(R.string.raise_hd_color_green)
					, getStr(R.string.raise_hd_color_violet)}
					, {"C6024100", "C6024101", "C6024102", "C6024103", "C6024104"}};

	//23款雅阁-氛围灯设置
	ArrayList<ISettingItem> settingAtmosList = new ArrayList<ISettingItem>();
	IMenuItem menuAtmosSetting = new MenuItem();

	ISettingItem item_0xC8_01 = new SettingItem();
	ISettingItem item_0xC8_02 = new SettingItem();
	ISettingItem item_0xC8_03 = new SettingItem();
	ISettingItem item_0xC8_10 = new SettingItem();
	ISettingItem item_0xC8_11 = new SettingItem();
	ISettingItem item_0xC8_12 = new SettingItem();
	ISettingItem item_0xC8_13 = new SettingItem();
	ISettingItem item_0xC8_14 = new SettingItem();
	ISettingItem item_0xC8_15 = new SettingItem();
	ISettingItem item_0xC8_16 = new SettingItem();
	ISettingItem item_0xC8_30 = new SettingItem();

	String[][] str_0xC8_01 = {
			{getStr(R.string.raise_atmos_type_recommend_color), getStr(R.string.raise_atmos_type_theme_color)},
			{"C8020101", "C8020102"}
	};
	String[][] str_0xC8_02 = {
			{   getStr(R.string.raise_nis_level_1),
				getStr(R.string.raise_nis_level_2),
				getStr(R.string.raise_nis_level_3),
				getStr(R.string.raise_nis_level_4),
				getStr(R.string.raise_nis_level_5),
				getStr(R.string.raise_nis_level_6),
				getStr(R.string.raise_nis_level_7),
				getStr(R.string.raise_nis_level_8),
				getStr(R.string.raise_nis_level_9),
				getStr(R.string.raise_nis_level_10)
			},
			{"C8020201", "C8020202", "C8020203", "C8020204", "C8020205",
				"C8020206", "C8020207", "C8020208", "C8020209", "C802020A"}
	};
	String[][] str_0xC8_03 = {
			{   getStr(R.string.raise_nis_level_1),
					getStr(R.string.raise_nis_level_2),
					getStr(R.string.raise_nis_level_3),
					getStr(R.string.raise_nis_level_4),
					getStr(R.string.raise_nis_level_5),
					getStr(R.string.raise_nis_level_6),
					getStr(R.string.raise_nis_level_7),
					getStr(R.string.raise_nis_level_8),
					getStr(R.string.raise_nis_level_9),
					getStr(R.string.raise_nis_level_10)
			},
			{"C8020301", "C8020302", "C8020303", "C8020304", "C8020305",
					"C8020306", "C8020307", "C8020308", "C8020309", "C802030A"}
	};
	String[][] str_0xC8_10 = {
			{getStr(R.string.raise_recommend_color_cancel), getStr(R.string.raise_recommend_color_checked)},
			{"C8021001", "C8021002"}
	};
	String[][] str_0xC8_11 = {
			{getStr(R.string.raise_recommend_color_cancel), getStr(R.string.raise_recommend_color_checked)},
			{"C8021101", "C8021102"}
	};
	String[][] str_0xC8_12 = {
			{getStr(R.string.raise_recommend_color_cancel), getStr(R.string.raise_recommend_color_checked)},
			{"C8021201", "C8021202"}
	};
	String[][] str_0xC8_13 = {
			{getStr(R.string.raise_recommend_color_cancel), getStr(R.string.raise_recommend_color_checked)},
			{"C8021301", "C8021302"}
	};
	String[][] str_0xC8_14 = {
			{getStr(R.string.raise_recommend_color_cancel), getStr(R.string.raise_recommend_color_checked)},
			{"C8021401", "C8021402"}
	};
	String[][] str_0xC8_15 = {
			{getStr(R.string.raise_recommend_color_cancel), getStr(R.string.raise_recommend_color_checked)},
			{"C8021501", "C8021502"}
	};
	String[][] str_0xC8_16 = {
			{getStr(R.string.raise_recommend_color_cancel), getStr(R.string.raise_recommend_color_checked)},
			{"C8021601", "C8021602"}
	};
	String[][] str_0xC8_30 = {
			{   getStr(R.string.raise_theme_color_red),
					getStr(R.string.raise_theme_color_orange),
					getStr(R.string.raise_theme_color_yellow),
					getStr(R.string.raise_theme_color_green),
					getStr(R.string.raise_theme_color_cyan),
					getStr(R.string.raise_theme_color_blue),
					getStr(R.string.raise_theme_color_purple),
					getStr(R.string.raise_theme_color_white),
					getStr(R.string.raise_theme_color_pure),
					getStr(R.string.raise_theme_color_moon),
			},
			{"C8023001", "C8023002", "C8023003", "C8023004",
				"C8023005","C8023006", "C8023007", "C8023008",
				"C8023009", "C802300A"}
	};

	private void initLightSetting() {
		//
		if (item_accord9_light == null) {
			item_accord9_light = new SettingItem();

			item_accord9_light.setItemDialogObject(light_obj);
			item_accord9_light.setItemTitleRid(R.string.raise_hd_backlight_brightness);
			item_accord9_light.setItemTitle(getStr(R.string.raise_hd_backlight_brightness));
			item_accord9_light.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
			item_accord9_light.setShowValue("0");

			item_contrast.setItemDialogObject(light_obj);
			item_contrast.setItemTitleRid(R.string.raise_hd_backlight_contrast);
			item_contrast.setItemTitle(getStr(R.string.raise_hd_backlight_contrast));
			item_contrast.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
			item_contrast.setShowValue("0");

			item_saturation.setItemDialogObject(light_obj);
			item_saturation.setItemTitleRid(R.string.raise_hd_backlight_saturation);
			item_saturation.setItemTitle(getStr(R.string.raise_hd_backlight_saturation));
			item_saturation.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
			item_saturation.setShowValue("0");
		}
		item_screen.setItemTitle(getStr(R.string.raise_hd_backlight_mode));
		item_screen.setItemDialogStr(screen_mode);

		item_bg_color.setItemTitle(getStr(R.string.raise_hd_bg_color));
		item_bg_color.setItemDialogStr(bg_color);

		settingLightList.clear();

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_9ACCORD) {
			settingLightList = addToSettingItem(settingLightList, item_accord9_light);
			settingLightList = addToSettingItem(settingLightList, item_contrast);
			settingLightList = addToSettingItem(settingLightList, item_saturation);
			settingLightList = addToSettingItem(settingLightList, item_screen);
			settingLightList = addToSettingItem(settingLightList, item_bg_color);

			menuLightSetting.setMenuTitle(getStr(R.string.raise_hd_light_set));
			menuLightSetting.setSettingItem(settingLightList);

			allMenu = addToMenu(allMenu, menuLightSetting);
		}

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HONDA_23Accord_11) {
			//23款雅阁-氛围灯设置
			item_0xC8_01.setItemTitle(getStr(R.string.raise_atmos_type));
			item_0xC8_01.setItemDialogStr(str_0xC8_01);

			item_0xC8_02.setItemTitle(getStr(R.string.raise_atmoslamp_brightness));
			item_0xC8_02.setItemDialogStr(str_0xC8_02);

			item_0xC8_03.setItemTitle(getStr(R.string.raise_lamp_brightness));
			item_0xC8_03.setItemDialogStr(str_0xC8_03);

			item_0xC8_10.setItemTitle(getStr(R.string.raise_recommend_color_red));
			item_0xC8_10.setItemDialogStr(str_0xC8_10);
			item_0xC8_11.setItemTitle(getStr(R.string.raise_recommend_color_orange));
			item_0xC8_11.setItemDialogStr(str_0xC8_11);
			item_0xC8_12.setItemTitle(getStr(R.string.raise_recommend_color_yellow));
			item_0xC8_12.setItemDialogStr(str_0xC8_12);
			item_0xC8_13.setItemTitle(getStr(R.string.raise_recommend_color_green));
			item_0xC8_13.setItemDialogStr(str_0xC8_13);
			item_0xC8_14.setItemTitle(getStr(R.string.raise_recommend_color_cyan));
			item_0xC8_14.setItemDialogStr(str_0xC8_14);
			item_0xC8_15.setItemTitle(getStr(R.string.raise_recommend_color_blue));
			item_0xC8_15.setItemDialogStr(str_0xC8_15);
			item_0xC8_16.setItemTitle(getStr(R.string.raise_recommend_color_purple));
			item_0xC8_16.setItemDialogStr(str_0xC8_16);

			item_0xC8_30.setItemTitle(getStr(R.string.raise_atmos_type_theme_color));
			item_0xC8_30.setItemDialogStr(str_0xC8_30);

			settingAtmosList = addToSettingItem(settingAtmosList, item_0xC8_01);
			settingAtmosList = addToSettingItem(settingAtmosList, item_0xC8_02);
			settingAtmosList = addToSettingItem(settingAtmosList, item_0xC8_03);
			settingAtmosList = addToSettingItem(settingAtmosList, item_0xC8_10);
			settingAtmosList = addToSettingItem(settingAtmosList, item_0xC8_11);
			settingAtmosList = addToSettingItem(settingAtmosList, item_0xC8_12);
			settingAtmosList = addToSettingItem(settingAtmosList, item_0xC8_13);
			settingAtmosList = addToSettingItem(settingAtmosList, item_0xC8_14);
			settingAtmosList = addToSettingItem(settingAtmosList, item_0xC8_15);
			settingAtmosList = addToSettingItem(settingAtmosList, item_0xC8_16);
			settingAtmosList = addToSettingItem(settingAtmosList, item_0xC8_30);

            menuAtmosSetting.setMenuTitle(getStr(R.string.main_atmosphere));
			menuAtmosSetting.setSettingItem(settingAtmosList);

			allMenu = addToMenu(allMenu, menuAtmosSetting);
		}
	}


	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickLeft(iSettingItem);
		Log.i(TAG, "title " + iSettingItem.getItemTitle());
		int showValue = 0;
		byte[] cmdArr = new byte[4];
		cmdArr[0] = (byte) 0xC6;
		cmdArr[1] = 0x02;
		cmdArr[2] = 0x00;
		cmdArr[3] = 0x00;
		if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_backlight_brightness))) {
			Log.i(TAG, "light");
			showValue = Integer.parseInt(item_accord9_light.getShowValue());
			showValue = showValue - 1;
			if (showValue <= -5) {
				showValue = -5;
			}
			cmdArr[2] = 0x43;
			cmdArr[3] = (byte) (showValue + 5);
			item_accord9_light.setShowValue("" + showValue);
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.raise_hd_backlight_contrast))) {
			Log.i(TAG, "contrast");
			showValue = Integer.parseInt(item_contrast.getShowValue());
			showValue = showValue - 1;
			if (showValue <= -5) {
				showValue = -5;
			}
			cmdArr[2] = 0x44;
			cmdArr[3] = (byte) (showValue + 5);

			item_contrast.setShowValue("" + showValue);
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.raise_hd_backlight_saturation))) {
			Log.i(TAG, "item_saturation");
			showValue = Integer.parseInt(item_saturation.getShowValue());
			showValue = showValue - 1;
			if (showValue <= -5) {
				showValue = -5;
			}
			cmdArr[2] = 0x45;
			cmdArr[3] = (byte) (showValue + 5);

			item_saturation.setShowValue("" + showValue);
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_horizontal_value))) {
			sendAHDdata(1,0);
			sendAHDdata(0,0);
			showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue > -127) {
				showValue = showValue - 1;
				if (showValue >= 0) {
					iSettingItem.setShowValue("+" + showValue);
				} else {
					iSettingItem.setShowValue("" + showValue);
				}
			}
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_vertical_value))) {
			sendAHDdata(0,1);
			sendAHDdata(0,0);
			showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue > -127) {
				showValue = showValue - 1;
				if (showValue >= 0) {
					iSettingItem.setShowValue("+" + showValue);
				} else {
					iSettingItem.setShowValue("" + showValue);
				}
			}
		}
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}


	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickRight(iSettingItem);
		int showValue = 0;
		byte[] cmdArr = new byte[4];
		cmdArr[0] = (byte) 0xC6;
		cmdArr[1] = 0x02;
		cmdArr[2] = 0x00;
		cmdArr[3] = 0x00;
		if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_backlight_brightness))) {
			showValue = Integer.parseInt(item_accord9_light.getShowValue());
			showValue = showValue + 1;
			if (showValue >= 5) {
				showValue = 5;
			}
			cmdArr[2] = 0x43;
			cmdArr[3] = (byte) (showValue + 5);

			item_accord9_light.setShowValue("" + (showValue));
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.raise_hd_backlight_contrast))) {
			showValue = Integer.parseInt(item_contrast.getShowValue());
			showValue = showValue + 1;
			if (showValue >= 5) {
				showValue = 5;
			}
			cmdArr[2] = 0x44;
			cmdArr[3] = (byte) (showValue + 5);

			item_contrast.setShowValue("" + (showValue));
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.raise_hd_backlight_saturation))) {
			showValue = Integer.parseInt(item_saturation.getShowValue());
			showValue = showValue + 1;
			if (showValue >= 5) {
				showValue = 5;
			}
			cmdArr[2] = 0x45;
			cmdArr[3] = (byte) (showValue + 5);
			item_saturation.setShowValue("" + (showValue));
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_horizontal_value))) {
			sendAHDdata(2,0);
			sendAHDdata(0,0);
			showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue<127){
				showValue = showValue + 1;
				if (showValue>=0){
					iSettingItem.setShowValue("+"+showValue);
				}else {
					iSettingItem.setShowValue(""+showValue);
				}
			}
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_vertical_value))) {
			sendAHDdata(0,2);
			sendAHDdata(0,0);
			showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue<127){
				showValue = showValue + 1;
				if (showValue>=0){
					iSettingItem.setShowValue("+"+showValue);
				}else {
					iSettingItem.setShowValue(""+showValue);
				}
			}
		}
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}


	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);
		if (iSettingItem.getItemTitle().equals(getStr(R.string.delete)+"tripA/B-"+getStr(R.string.str_historical_record))){
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_compass_direction))){
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
		if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_launguage_mode))) {
			item_launguage_mode.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
		if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_reverse_set))) {
			item_0x40.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.honda_right_video))) {
			item_right_vedio.setItemIndex(which);
			mSharedPreferencesUtil.put("honda_right_vedio", which);
			mHaveRightVedio = which;
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_beep_sys_volume))) {
			item_beep_sys_volume.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.backcar_dynamic_set))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.BSM_guide_line))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.honda_icon_1))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.honda_icon_2))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.honda_icon_3))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.honda_icon_4))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.honda_icon_5))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.honda_icon_6))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.SMS_Email))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.navi_icon))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.str_driving_support_icon))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.navigation_sound_prompt))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.raise_auto_cool)+getStr(R.string.raise_icon))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.raise_auto_heat)+getStr(R.string.raise_icon))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.fast_cool_down)+getStr(R.string.raise_icon))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.raise_fast_defrost)+getStr(R.string.raise_icon))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.UserSettings)+"1"+getStr(R.string.raise_icon))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.UserSettings)+"2"+getStr(R.string.raise_icon))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.UserSettings)+"3"+getStr(R.string.raise_icon))
		)
		 {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_screen_size_set))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			sendAHDdata(0,0);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_mode_setting))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			sendAHDdata(0,0);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_resolution_setting))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			sendAHDdata(0,0);
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_door_unlock_mode))){
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Language))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		} else {
			mCanbusData.setRefreshType(CanBaseData.CanCabin);
			NotifyUI(mCanbusData, 0);
		}
	}

	/**
	 * 发送AHD数据
	 * @param data1 AHD 水平缩放调整 0 释放 1 缩小 2 放大
	 * @param data2 AHD 垂直缩放调整 0 释放 1 缩小 2 放大
	 */
	private void sendAHDdata(int data1, int data2) {
		byte[] AHDdata = new byte[10];
		AHDdata[0] = (byte) 0xef;
		AHDdata[1] = (byte) 0x08;
		AHDdata[2] = (byte) 0x7d;
		AHDdata[3] = (byte) 0xf0;
		AHDdata[4] = (byte) getCatType();
		AHDdata[5] = (byte) item_0xE603.getItemIndex();
		AHDdata[6] = (byte) (item_0xE605.getItemIndex()+1);
		AHDdata[7] = (byte) (item_0xE606.getItemIndex()+6);
		AHDdata[8] = (byte) data1;
		AHDdata[9] = (byte) data2;
		sendCmdToCan(AHDdata,AHDdata.length);
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	/**
	 * 打开右视：不显示雷达，不显示轨迹。 倒车状态下 则把信号切到AUX。 非倒车状态下，先打开倒车APP，然后切AUX。
	 * <p>
	 * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。 倒车状态下，将信号切到 倒车信号。 非倒车情况下。如果进入过右视，则退出倒车APP。如果没进入过，则不操作。
	 *
	 * @param pData
	 * @param size
	 */
	boolean key_press = false;
	boolean key_release = false;
	int right_v = 0;

	private void ReadRightVideo() {
		Log.i(TAG, "right video " + mCanbusData.getRightVideo());

		if (mCanbusData.getRightVideo() == 0) {//右視开关关闭
			handleRightVideo(false);
		} else {
			handleRightVideo(true);
		}

	}

	private void ReadCompassInfo(byte[] pData, int size) {
		mCanbusData.mCompassState = (short) Util.getData(pData[2], 7);
		mCanbusData.mCompassArea = (short) Util.getData(pData[2], 0, 3);
		mCanbusData.mCompassAngle = (float) ((pData[3] & 0xFF) * 1.5);
		NotifyUI(mCanbusData, (pData[0] & 0xFF));
	}

	@Override
	public void sendStringCmd(String str) {
		byte[] cmdArr = null;
		cmdArr = ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
	}

	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;

	class ChangAnRadarOnClick implements RadarOnClick {
		@Override

		public void OnClick(View v, int value, boolean fromUser) {
			byte[] cmdArr = new byte[0x04];
			for (int i = 0; i < cmdArr.length; i++) {
				cmdArr[i] = 0x00;
			}
			cmdArr[0] = (byte) 0xC6;
			cmdArr[1] = 0x02;
			cmdArr[2] = 0x40;
			cmdArr[3] = 0x00;
			switch (v.getId()) {
				case R.id.camera_change:

					break;
				case R.id.crtl_360_front:    // 标准模式
					cmdArr[3] = 0x00;
					sendCmdToCan(cmdArr, cmdArr.length);
					break;
				case R.id.crtl_360_rear://广角模式
					cmdArr[3] = 0x01;
					sendCmdToCan(cmdArr, cmdArr.length);
					break;
				case R.id.crtl_360_left: //俯角模式
					cmdArr[3] = 0x02;
					sendCmdToCan(cmdArr, cmdArr.length);
					break;
				case R.id.crtl_360_left_right:
					cmdArr[3] = 0x03;
					sendCmdToCan(cmdArr, cmdArr.length);
					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
//					case R.id.crtl_360_right:
//						sendStringCmd("83020A04");
//						break;
//					case R.id.crtl_360_vision_set:
//						sendStringCmd("83020A05");
//						break;

				case R.id.camera_close:
					handle360Video(false);

					break;
				default:
					break;
			}

			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private static final int DISMISS_ICON = 2;
	private static final int SHOW_DIALOG = 3;
	private static final int CHANG_BG = 1;

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case DISMISS_ICON:
				Log.i(TAG, "dismiss ctrl icon");
				layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(
						R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl = null;

				imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(
						R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				camera_close = null;
				break;
		}
	}

	ArrayList<ICarInfoItem> myCarInfoList = null;

	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}

	ICarInfoItem item_temp_batty = new CarInfoItem();
	ICarInfoItem item_temp_wheel = new CarInfoItem();
	ICarInfoItem item_batty_wheel = new CarInfoItem();
	ICarInfoItem item_wheel_batty = new CarInfoItem();
	ICarInfoItem item_batty_level = new CarInfoItem();

	ICarInfoItem info_front_radar = new CarInfoItem();
	ICarInfoItem info_rear_radar = new CarInfoItem();
	ICarInfoItem info_parking_system_status = new CarInfoItem();
	ICarInfoItem info_radar_audible_state = new CarInfoItem();
	ICarInfoItem info_reverse_warn_indication=new CarInfoItem();
	ICarInfoItem itemBattery = new CarInfoItem();
	ICarInfoItem itemCarSpeed = new CarInfoItem();

	private void ReadCarMsg(byte[] pData, int size) {
		if (myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
		}

		if (pData[0] == 0x52) {

			item_temp_batty = new CarInfoItem();
			//读取功率流信息
			item_temp_batty.setTitle(getStr(R.string.raise_accord_engine_battery));
			if (Util.getData(pData[2], 7) == 1) {
				item_temp_batty.setValue(getStr(R.string.HDF1_ON));
			} else {
				item_temp_batty.setValue(getStr(R.string.HDF1_OFF));
			}
			if( !myCarInfoList.contains(item_temp_batty )) {
				myCarInfoList.add(item_temp_batty);
			}

			item_temp_wheel = new CarInfoItem();
			item_temp_wheel.setTitle(getStr(R.string.raise_accord_engine_wheel));
			if (Util.getData(pData[2], 6) == 1) {
				item_temp_wheel.setValue(getStr(R.string.HDF1_ON));
			} else {
				item_temp_wheel.setValue(getStr(R.string.HDF1_OFF));
			}
			if( !myCarInfoList.contains(item_temp_wheel )) {
				myCarInfoList.add(item_temp_wheel);
			}

			item_batty_wheel = new CarInfoItem();
			item_batty_wheel.setTitle(getStr(R.string.raise_accord_battery_wheel));
			if (Util.getData(pData[2], 5) == 1) {
				item_batty_wheel.setValue(getStr(R.string.HDF1_ON));
			} else {
				item_batty_wheel.setValue(getStr(R.string.HDF1_OFF));
			}
			if( !myCarInfoList.contains(item_batty_wheel )) {
				myCarInfoList.add(item_batty_wheel);
			}

			item_wheel_batty = new CarInfoItem();
			item_wheel_batty.setTitle(getStr(R.string.raise_accord_wheel_battery));
			if (Util.getData(pData[2], 4) == 1) {
				item_wheel_batty.setValue(getStr(R.string.HDF1_ON));
			} else {
				item_wheel_batty.setValue(getStr(R.string.HDF1_OFF));
			}
			if( !myCarInfoList.contains(item_wheel_batty )) {
				myCarInfoList.add(item_wheel_batty);
			}

			item_batty_level.setTitle(getStr(R.string.bnr_ht_battyer));
			int battyValue = Util.getData(pData[3], 0,3);
			if ( battyValue >= 1 && battyValue <= 10 ) {
				item_batty_level.setValue( battyValue * 10 + getStr(R.string.xbs_bnbn_unit_bfb));
			} else {
				item_batty_level.setValue("--");
			}
			if( !myCarInfoList.contains(item_batty_level )) {
				myCarInfoList.add(item_batty_level);
			}
		} else if (pData[0] == 0x25) {
			info_front_radar.setTitle(getStr(R.string.front_radar_work_state));
			info_front_radar.setValue(Util.getData(pData[2], 2) == 1 ? getStr(R.string.hw_gm_open)
					: getStr(R.string.hw_gm_close));
			if (!myCarInfoList.contains(info_front_radar)) {
				myCarInfoList.add(info_front_radar);
			}

			info_rear_radar.setTitle(getStr(R.string.rear_radar_work_state));
			info_rear_radar.setValue(Util.getData(pData[2], 3) == 1 ? getStr(R.string.hw_gm_open)
					: getStr(R.string.hw_gm_close));
			if (!myCarInfoList.contains(info_rear_radar)) {
				myCarInfoList.add(info_rear_radar);
			}

			info_parking_system_status.setTitle(getStr(R.string.raise_parking_support));
			info_parking_system_status.setValue(
					Util.getData(pData[2], 1) == 1 ? getStr(R.string.hw_gm_open)
							: getStr(R.string.hw_gm_close));
			if (!myCarInfoList.contains(info_parking_system_status)) {
				myCarInfoList.add(info_parking_system_status);
			}

			info_radar_audible_state.setTitle(getStr(R.string.raise_radar_voice));
			info_radar_audible_state.setValue(
					Util.getData(pData[2], 0) == 1 ? getStr(R.string.raise_radar_voice_1)
							: getStr(R.string.raise_radar_voice_0));
			if (!myCarInfoList.contains(info_radar_audible_state)) {
				myCarInfoList.add(info_radar_audible_state);
			}
			info_reverse_warn_indication.setTitle(getStr(R.string.str_reverse_warn_indication));
			if (Util.getData(pData[3],6,7)==1){
				info_reverse_warn_indication.setValue(getStr(R.string.str_car_coming_left));
			}else if (Util.getData(pData[3],6,7)==2){
				info_reverse_warn_indication.setValue(getStr(R.string.str_car_coming_right));
			}
			if (!myCarInfoList.contains(info_reverse_warn_indication)) {
				myCarInfoList.add(info_reverse_warn_indication);
			}
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param srcCmd 所有数据
	 * @param cmd    真实数据字符串
	 * @param offset
	 */
	@Override
	public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd, int offset,
	                                             String charSet) {
		try {
			if (cmd.length() == 0 || cmd == null || srcCmd == null) {
				return;
			}
			byte[] tem = null;
			int temp = 0;
			int i = 0;
			//Log.i(TAG, "cmd str "+cmd);
			try {
				tem = new byte[cmd.getBytes(charSet).length];
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				tem = cmd.getBytes(charSet);
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			if (tem.length > srcCmd.length - offset) {
				temp = srcCmd.length - offset;
			} else {
				temp = tem.length;
			}

			for (i = 0; i < temp; i++) {
				srcCmd[i + offset] = tem[i];

			}
			sendCmdToCan(srcCmd, srcCmd.length);
		} catch (Exception e) {
			// TODO: handle exception
			Log.i(TAG, e.getMessage());
		}

	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class
					.getName());
		}
		if (imageID == R.drawable.can_oil) {
			canActivity.switchFragment(OilFragment_R_Honda.class
					.getName());
		}
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class
					.getName());
		}
		if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class
					.getName());
		}
		if (imageID == R.drawable.can_gps_n) {
			canActivity.switchFragment(RAISE_Honda_CompassFragment.class
					.getName());
		}
		if (imageID == R.drawable.can_radio) {
			canActivity.switchFragment(CanRadioFragment.class.getName());
		}
		if (imageID == R.drawable.can_screen) {
			canActivity.switchFragment(RaiseHondaScreenInfoFragment.class.getName());
		}
		if (imageID == R.drawable.can_eq) {
			canActivity.switchFragment(UIEQFragment.class.getName());
		}
		if (imageID == R.drawable.can_cabin) {
			canActivity.switchFragment(RaiseCabinFragment.class.getName());
		}
	}

	private void readCarSpeed(byte[] pData) {
		if (myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
		}
		itemCarSpeed.setTitle(getStr(R.string.HWN_InstantSpeed));
		itemCarSpeed.setValue(Util.get2byteToInt(pData[3], pData[2]) + "km/h");
		if (!myCarInfoList.contains(itemCarSpeed)) {
			myCarInfoList.add(itemCarSpeed);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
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
		if (type == 10019) {
			int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
			if (state == BEGIN_NAVIGATION || state == BEGIN_SIMULATE_NAVIGATION) {
				isNavi = true;
			} else if (state == END_NAVIGATION || state == PAUSE_SIMULATE_NAVIGATION
					|| state == END_SIMULATE_NAVIGATION) {
				sendStringCmd("9C080000000000000000");
				isNavi = false;
				return;
			}
		}
		if (type != 10001) {//引导信息
			return;
		}
		//当前导航路段剩余距离（到一个点的距离）
		int nextPotDistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS, 0);
		//转向图标编号
		int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
		byte[] data = new byte[10];
		data[0] = (byte) 0x9C;
		data[1] = 0x08;
		data[2] = getIcon(naviIcon);
		data[3] = 0x00;//没有导航进度百分比
		if (nextPotDistance < 1000) {
			data[4] = (byte) ((nextPotDistance * 10) >> 8);
			data[5] = (byte) (nextPotDistance * 10);
			data[6] = 0x00;
		} else {
			nextPotDistance /= 100;
			data[4] = (byte) ((nextPotDistance) >> 8);
			data[5] = (byte) (nextPotDistance);
			data[6] = 0x01;
		}
		sendCmdToCan(data, data.length);
	}

	private byte getIcon(int icon) {
		byte rIcon = 0;
		if (icon == 9) {//直行图标
			rIcon = 1;
		} else if (icon == 4) {//左前方图标
			rIcon = 2;
		} else if (icon == 2) {//左转图标
			rIcon = 3;
		} else if (icon == 6) {//左后方图标
			rIcon = 4;
		} else if (icon == 8) {//左转掉头图标
			rIcon = 5;
		} else if (icon == 7) {//右后方图标
			rIcon = 6;
		} else if (icon == 3) {//右转图标
			rIcon = 7;
		} else if (icon == 5) {//右前方图标
			rIcon = 8;
		}
		//进入环岛行驶缺失
		else if (icon == 11) {//进入环岛图标，右侧通行地区的逆时针环岛
		} else if (icon == 17) {//+进入环岛图标，左侧通行地区的顺时针环岛
		}
		return rIcon;
	}

	//原车收音
	RadioData mRadioData;

	@Override
	public RadioData getRadioData() {
		return mRadioData;

	}

	private void initRadio() {
		mRadioData = new RadioData();
		//频点显示
		mRadioData.setItem_tv_freq(new RadioItem());
		mRadioData.getItem_tv_freq().setVisible(true);
		//波段显示
		mRadioData.setItem_tv_type(new RadioItem());
		mRadioData.getItem_tv_type().setVisible(true);
		//单位显示
		mRadioData.setItem_tv_unit(new RadioItem());
		mRadioData.getItem_tv_unit().setVisible(true);
		//预存台 设置12个并显示
		mRadioData.setNum_preset(12);
		ArrayList<I_Radio_Item> list_pre_item = new ArrayList<I_Radio_Item>();
		for (int index = 0; index < mRadioData.getNum_preset(); index++) {
			I_Radio_Item item = new RadioItem();
			item.setVisible(true);
			list_pre_item.add(item);
		}
		mRadioData.setList_preset_item(list_pre_item);
		//临时文本显示
		mRadioData.setItem_tv_temp(new RadioItem());
		mRadioData.getItem_tv_temp().setVisible(true);
	}

	private void readRadioInfo(byte[] pData) {
		if (pData[0] == 0x03) {
			int value = Util.get2byteToInt(pData[3], pData[4]);
			if (Util.getData(pData[2], 7) == 0) {
				mRadioData.getItem_tv_type().setText("FM");
				mRadioData.getItem_tv_freq().setText((value / 10.0f) + "");
				mRadioData.getItem_tv_unit().setText("MHz");
			} else {
				mRadioData.getItem_tv_type().setText("AM");
				mRadioData.getItem_tv_freq().setText(value + "");
				mRadioData.getItem_tv_unit().setText("KHz");
			}
			String state = "";
			if (Util.getData(pData[2], 6) == 1) {
				state += " ST ";
			}
			if (Util.getData(pData[2], 5) == 1) {
				state += " SCAN ";
			}
			//Util.getData(pData[2],4) 存储列表更新
			mRadioData.getItem_tv_temp().setText(state);
			//清空preset高亮
			for (int i = 0; i < 12; i++) {
				mRadioData.getList_preset_item().get(i).setChecked(false);
				mRadioData.getList_preset_item().get(i).setBackground(R.drawable.radio_preset_n);
			}
			int selectIndex = Util.getData(pData[2], 0, 3);
			if (selectIndex >= 1 && selectIndex <= 12) {
				mRadioData.getList_preset_item().get(selectIndex - 1).setChecked(true);
				mRadioData.getList_preset_item().get(selectIndex - 1).setBackground(
						R.drawable.radio_preset_p);
			}
		}
		if (pData[0] == 0x04) {
			if (Util.getData(pData[2], 7) == 0) {
				for (int i = 6; i < 12; i++) {
					mRadioData.getList_preset_item().get(i).setVisible(true);
				}
				for (int j = 0; j < 12; j++) {
					int value = Util.get2byteToInt(pData[2 * j + 3], pData[2 * j + 4]);
					mRadioData.getList_preset_item().get(j).setText((value / 10.0f) + "MHz");
				}
			} else {
				for (int i = 6; i < 12; i++) {
					mRadioData.getList_preset_item().get(i).setVisible(false);
				}
				for (int j = 0; j < 6; j++) {
					int value = Util.get2byteToInt(pData[2 * j + 3], pData[2 * j + 4]);
					mRadioData.getList_preset_item().get(j).setText(value + "kHz");
				}
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
		NotifyUI(mCanbusData, 0);
	}

	//原车屏显示信息
	private void readCarScreenInfo(byte[] pData) {
		if (pData[0] == 0x77) {
			if (pData[2] == 0) {
				mCanbusData.strTitle = getText(pData, pData[3]);
			}
			if (pData[2] == 1) {
				mCanbusData.strMenuLine1 = getText(pData, pData[3]);
				mCanbusData.attrLine1 = pData[4];
			}
			if (pData[2] == 2) {
				mCanbusData.strMenuLine2 = getText(pData, pData[3]);
				mCanbusData.attrLine2 = pData[4];
			}
			if (pData[2] == 3) {
				mCanbusData.strMenuLine3 = getText(pData, pData[3]);
				mCanbusData.attrLine3 = pData[4];
			}
		}
		if (pData[0] == 0x78) {
			if (pData[2] == 0x00) {
				mCanbusData.carVolume = 0;
			} else {
				mCanbusData.carVolume = pData[3];
			}
		}
		if (pData[0] == 0x79) {
			String time = "";
			if (Util.getData(pData[2], 0) == 0) {//24
				mCanbusData.carTime = pData[3] + ":" + pData[4];
			} else {
				if (Util.getData(pData[2], 1) == 0) {
					mCanbusData.carTime = pData[3] + ":" + pData[4] + "  AM";
				} else {
					mCanbusData.carTime = pData[3] + ":" + pData[4] + "  PM";
				}
			}
		}
		if (pData[0] == 0x7A) {
			mCanbusData.carSoundChannel = pData[2];
		}
		if (pData[0] == 0x7B) {
			mCanbusData.carSource = pData[2];
			if (mCanbusData.carSource == 0x06) {
				mCanbusData.usbSourceFolderNum = pData[3] & 0xFF;
				mCanbusData.usbSourceTrackNum = pData[4] & 0xFF;
				mCanbusData.usbSourceState = pData[5] & 0xFF;
				mCanbusData.usbSourceMinute = pData[7] & 0xFF;
				mCanbusData.usbSourceSecond = pData[8] & 0xFF;
				mCanbusData.usbDiskState = pData[9] & 0xFF;
			} else {
				mCanbusData.cdSourceDiskNum = pData[3] & 0xFF;
				mCanbusData.cdSourceTrackNum = pData[4] & 0xFF;
				mCanbusData.cdSourceState = pData[5] & 0xFF;
				mCanbusData.cdSourceDiskState = pData[6];
				mCanbusData.cdSourceMinute = pData[7] & 0xFF;
				mCanbusData.cdSourceSecond = pData[8] & 0xFF;
				mCanbusData.cdDiskState = pData[9] & 0xFF;
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
		NotifyUI(mCanbusData, 0);
	}

	/**
	 * @param pData 字节数组
	 * @param code  编码 0-ASCII码  1-Unicode码(高位在前),2-GB2312编码(国标)
	 * @return
	 */
	private String getText(byte[] pData, int code) {
		int size = pData[1] & 0xFF;
		if (size <= 3) {
			return "--";
		}
		byte[] data = new byte[size - 3];
		for (int i = 0; i < size - 3; i++) {
			data[i] = pData[i + 5];
		}
		String result = "";
		try {
			if (code == 0) {
				result = new String(data, "ISO-8859-1");
			} else if (code == 1) {
				result = new String(data, "UTF-16LE");
			} else if (code == 2) {
				result = new String(data, "GB2312");
			}
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			Log.i(TAG, "decode data err " + e.getMessage());
			e.printStackTrace();
		}
		return result;
	}

	//功放相关
	private UIEQDataInfo mEqDataInfo = null;

	@Override
	public Object getPageDataInfo() {
		return mEqDataInfo;
	}

	private void initEQ() {
		mEqDataInfo = new UIEQDataInfo();
		mEqDataInfo.m_bMaxCurrVol = 40;
		//协议有效范围取值-9~+9,UI设置0-19
		mEqDataInfo.m_bMaxBalance = 19;
		mEqDataInfo.m_bMaxTre = 12;
		mEqDataInfo.m_bMinTre = 0;
		mEqDataInfo.m_bMaxBass = 12;
		mEqDataInfo.m_bMinBass = 0;
		mEqDataInfo.m_bMaxMid = 12;
		mEqDataInfo.m_bMinMid = 0;
		mEqDataInfo.m_bMaxBoom = 12;
		mEqDataInfo.m_bMinBoom = 0;

		mEqDataInfo.m_bHaveMute = true;
		mEqDataInfo.m_bHaveReset = true;
		mEqDataInfo.m_bHaveResetAll = false;
		mEqDataInfo.m_bHaveSpeedOfLinkage = true;
		mEqDataInfo.m_bHaveSurroundSound = false;
		mEqDataInfo.m_bHaveBoom = true;//有重低音 滑条
		mEqDataInfo.m_bHaveOnOffTemp = false;

		mEqDataInfo.title_Mute = "DTS" + getStr(R.string.str_key_eq);
		mEqDataInfo.title_SpeedOfLinkgae = R.string.speedLinkageVol;
		mEqDataInfo.setOnClickInterface(new EqPageOnClick());
	}

	class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[4];
			data[0] = (byte) 0x84;
			data[1] = 0x02;
			switch (v.getId()) {
				case R.id.tv_mute://DST音效按键
					data[2] = 0x08;
					if (mEqDataInfo.m_bMute == 0) {
						data[3] = mEqDataInfo.m_bMute = 1;
					} else {
						data[3] = mEqDataInfo.m_bMute = 0;
					}
					break;
				case R.id.btn_balance_left:
					data[2] = 0x02;
					if (mEqDataInfo.m_bBal > 0x00) {
						mEqDataInfo.m_bBal--;
					}
					data[3] = mEqDataInfo.m_bBal;
					break;
				case R.id.btn_balance_right:
					data[2] = 0x02;
					if (mEqDataInfo.m_bBal < 18) {
						mEqDataInfo.m_bBal++;
					}
					data[3] = mEqDataInfo.m_bBal;
					break;
				case R.id.btn_balance_down:
					data[2] = 0x01;
					if (mEqDataInfo.m_bFad < 18) {
						mEqDataInfo.m_bFad++;
					}
					data[3] = mEqDataInfo.m_bFad;
					break;
				case R.id.btn_balance_up:
					data[2] = 0x01;
					if (mEqDataInfo.m_bFad > 0) {
						mEqDataInfo.m_bFad--;
					}
					data[3] = mEqDataInfo.m_bFad;
					break;
				case R.id.btn_bass_add:
					data[2] = 0x05;
					if (mEqDataInfo.m_bBass < 12) {
						mEqDataInfo.m_bBass++;
					}
					data[3] = mEqDataInfo.m_bBass;
					break;
				case R.id.btn_bass_sub:
					data[2] = 0x05;
					if (mEqDataInfo.m_bBass > 0) {
						mEqDataInfo.m_bBass--;
					}
					data[3] = mEqDataInfo.m_bBass;
					break;
				case R.id.btn_mid_add:
					data[2] = 0x04;
					if (mEqDataInfo.m_bMid < 12) {
						mEqDataInfo.m_bMid++;
					}
					data[3] = mEqDataInfo.m_bMid;
					break;
				case R.id.btn_mid_sub:
					data[2] = 0x04;
					if (mEqDataInfo.m_bMid > 0) {
						mEqDataInfo.m_bMid--;
					}
					data[3] = mEqDataInfo.m_bMid;
					break;
				case R.id.btn_treb_add:
					data[2] = 0x03;
					if (mEqDataInfo.m_bTre < 12) {
						mEqDataInfo.m_bTre++;
					}
					data[3] = mEqDataInfo.m_bTre;
					break;
				case R.id.btn_treb_sub:
					data[2] = 0x03;
					if (mEqDataInfo.m_bTre > 0) {
						mEqDataInfo.m_bTre--;
					}
					data[3] = mEqDataInfo.m_bTre;
					break;
				case R.id.btn_boom_add:
					data[2] = 0x06;
					if (mEqDataInfo.m_bBoom < 12) {
						mEqDataInfo.m_bBoom++;
					}
					data[3] = mEqDataInfo.m_bBoom;
					break;
				case R.id.btn_boom_sub:
					data[2] = 0x06;
					if (mEqDataInfo.m_bBoom > 0) {
						mEqDataInfo.m_bBoom--;
					}
					data[3] = mEqDataInfo.m_bBoom;
					break;
				case R.id.btn_vol_add:
					data[2] = 0x09;
					if (mEqDataInfo.m_bCurrVol < 40) {
						mEqDataInfo.m_bCurrVol = (byte) (mEqDataInfo.m_bCurrVol + 1);
					}
					data[3] = mEqDataInfo.m_bCurrVol;
					break;
				case R.id.btn_vol_sub:
					data[2] = 0x09;
					if (mEqDataInfo.m_bCurrVol > 0) {
						mEqDataInfo.m_bCurrVol = (byte) (mEqDataInfo.m_bCurrVol - 1);
					}
					if (mEqDataInfo.m_bCurrVol <= 0) {
						mEqDataInfo.m_bCurrVol = 0;
					}
					data[3] = mEqDataInfo.m_bCurrVol;
					break;
				case R.id.btn_reset_eq:
					data[2] = 0x0A;
					data[3] = 0x00;
					break;
				case R.id.btn_speed_add:
					if (mEqDataInfo.m_bSpeedOfLinkage < 3) {
						mEqDataInfo.m_bSpeedOfLinkage++;
					}
					data[2] = 0x07;
					data[3] = mEqDataInfo.m_bSpeedOfLinkage;
					break;
				case R.id.btn_speed_sub:
					if (mEqDataInfo.m_bSpeedOfLinkage > 0) {
						mEqDataInfo.m_bSpeedOfLinkage--;
					}
					data[2] = 0x07;
					data[3] = mEqDataInfo.m_bSpeedOfLinkage;
					break;
				default:
					break;
			}
			sendCmdToCan(data, data.length);
			//
			if (mEqDataInfo.m_bSpeedOfLinkage == 0) {
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_gm_close;
			} else if (mEqDataInfo.m_bSpeedOfLinkage == 1) {
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Low;
			} else if (mEqDataInfo.m_bSpeedOfLinkage == 2) {
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Middle;
			} else if (mEqDataInfo.m_bSpeedOfLinkage == 3) {
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.High;
			}
			mCanbusData.setRefreshType(CanBaseData.CanEQType);
			NotifyUI(mCanbusData, 1);
		}
	}

	private void readEQInfo(byte[] pData) {
		mEqDataInfo.m_bCurrVol = pData[2];
		mEqDataInfo.m_bFad = pData[3];
		mEqDataInfo.m_bBal = pData[4];
		mEqDataInfo.m_bTre = pData[5];
		mEqDataInfo.m_bMid = pData[6];
		mEqDataInfo.m_bBass = pData[7];
		mEqDataInfo.m_bBoom = pData[8];
		mEqDataInfo.m_bSpeedOfLinkage = pData[9];
		mEqDataInfo.m_bMute = pData[10];
		//
		if (mEqDataInfo.m_bSpeedOfLinkage == 0) {
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_gm_close;
		} else if (mEqDataInfo.m_bSpeedOfLinkage == 1) {
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Low;
		} else if (mEqDataInfo.m_bSpeedOfLinkage == 2) {
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Middle;
		} else if (mEqDataInfo.m_bSpeedOfLinkage == 3) {
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.High;
		}
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, 0);
	}

	private void updateCarType() {
		switch (CanApp.getCanBusType()) {
			case AutoCanBusType.eCBT_RAISE_HONDA_1619CIVI_L:
				sendStringCmd("E20101");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_1619CIVI_H:
				sendStringCmd("E20102");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_1719CRV_L:
				sendStringCmd("E20103");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_1719CRV_H:
				sendStringCmd("E20104");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_21FIT_L:
				sendStringCmd("E20105");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_21FIT_H:
				sendStringCmd("E20106");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_06_11CIVI_L:
				sendStringCmd("E20107");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_06_11CIVI_H:
				sendStringCmd("E20108");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_08TypeR_L:
				sendStringCmd("E20109");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_08TypeR_H:
				sendStringCmd("E2010A");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_03_07ACCORD_L:
				sendStringCmd("E2010B");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_03_07ACCORD_H:
				sendStringCmd("E2010C");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_AVANCIER:
				sendStringCmd("E20110");
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_2017_2020_URV:
				sendStringCmd("E20111");
				break;
			default:
				break;
		}
	}

	//语音控制
	@Override
	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key){
			case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
				sendStringCmd("87020101");
				break;
			case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
				sendStringCmd("87020100");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
				sendStringCmd("87020301");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
				sendStringCmd("87020300");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
				sendStringCmd("87020201");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
				sendStringCmd("87020200");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
				sendStringCmd("87020501");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
				sendStringCmd("87020500");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
				sendStringCmd("87020401");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
				sendStringCmd("87020400");
				break;
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
				sendStringCmd("87020601");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
				sendStringCmd("87020600");
				break;
			case VoiceCtrlContants.AIR_OPEN_AIR:
				sendStringCmd("87020701");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR:
				sendStringCmd("87020700");
				break;
			case VoiceCtrlContants.AIR_OPEN_AC:
				sendStringCmd("87020801");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AC:
				sendStringCmd("87020800");
				break;
			case VoiceCtrlContants.AIR_FAN_ADD:
				sendStringCmd("87020901");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC:
				sendStringCmd("87020900");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
				sendStringCmd("87020B01");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
				sendStringCmd("87020B00");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
				sendStringCmd("87020D01");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
				sendStringCmd("87020D00");
				break;
			case VoiceCtrlContants.AIR_OPEN_AUTO:
				sendStringCmd("87020F01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AUTO:
				sendStringCmd("87020F00");
				break;
			case VoiceCtrlContants.AIR_INNER_CYCLE:
				sendStringCmd("87021000");
				break;
			case VoiceCtrlContants.AIR_OUT_CYCLE:
				sendStringCmd("87021001");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
				sendStringCmd("87021101");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
				sendStringCmd("87021100");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
				sendStringCmd("87021201");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
				sendStringCmd("87021200");
				break;
			case VoiceCtrlContants.AIR_OPEN_DUAL:
				sendStringCmd("87021301");
				break;
			case VoiceCtrlContants.AIR_CLOSE_DUAL:
				sendStringCmd("87021300");
				break;
			case VoiceCtrlContants.AIR_PALL_WIND_MODE:
				sendStringCmd("87021400");
				break;
			case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
				sendStringCmd("87021401");
				break;
			case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
				sendStringCmd("87021402");
				break;
			case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
				sendStringCmd("87021403");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR_REAR:
				sendStringCmd("87021500");
				break;
			case VoiceCtrlContants.AIR_OPEN_AIR_REAR:
				sendStringCmd("87021501");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC_REAR:
				sendStringCmd("87021600");
				break;
			case VoiceCtrlContants.AIR_FAN_ADD_REAR:
				sendStringCmd("87021601");
				break;
			case VoiceCtrlContants.AIR_TEMP_DEC_REAR:
				sendStringCmd("87021800");
				break;
			case VoiceCtrlContants.AIR_TEMP_ADD_REAR:
				sendStringCmd("87021801");
				break;

		}
	}

	int selectRadioItem = 1;
	@Override
	public void callBackOnRadioClick(View v) {
		super.callBackOnRadioClick(v);
		byte[] data = new byte[4];
		data[0] = (byte) 0x83;
		data[1] = (byte)0x02;
		data[2] = 0x00;
		data[3] = 0x00;
		switch (v.getId()){
			case R.id.btn_type:
				if (mRadioData.getItem_tv_type().getText()!=null){
					if( mRadioData.getItem_tv_type().getText().equals("AM") ){
						data[2] = 0x01;
						data[3] = 0x01;
					}else if( mRadioData.getItem_tv_type().getText().equals("FM")){
						data[2] = 0x01;
						data[3] = 0x02;
					}
				}else {
					data[2] = 0x01;
					data[3] = 0x01;
				}

				break;
			case R.id.btn_save:
				data[2] = (byte) 0x07;
				data[3] = (byte) selectRadioItem;
				break;
			case R.id.btn_radio_seek_down:
				data[2] = (byte) 0x05;
				data[3] = 0x00;
				break;
			case R.id.btn_radio_seek_up:
				data[2] = (byte) 0x04;
				data[3] = 0x00;
				break;
			case R.id.btn_scan:
				data[2] = 0x0A;
				data[3] = 0x00;
				break;
		}
		sendCmdToCan(data, data.length);
	}


}
