package com.hcn.autocan.hiworld.kia;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.common.*;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.CanActivity;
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
import com.hcn.util.GuideIcon;
import com.hcn.util.Util;
public class Hyundai_Kia_DataDecorder extends CanDataBaseDecorder {
    private String TAG = "Hyundai_Kia";

	int[][] KiaMenuItemData = {
			{ R.drawable.can_eq, R.string.main_careq },
			{R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_setting, R.string.main_canset},
	};

	int[][] KiaMenuItemData_Carnival = {
			{ R.drawable.can_eq, R.string.main_careq },
			{R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_setting, R.string.main_canset},
			{ R.drawable.can_air, R.string.main_carAir },
			{R.drawable.can_power_n, R.string.main_power},
	};

	int[][] KiaMenuItemData_P = {
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_power_n, R.string.main_power},
	};

	int[][] KiaMenuItemData_SantaFe = {
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_setting, R.string.main_canset},
			{ R.drawable.can_eq, R.string.main_careq },
	};

	int[][] menu_setting_info = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
	};

	private int mCurMinute = -1;

	public static class SendType {
		public final static int Panorama_Indo = 0x82;
	}

	CanbusData_Hyundai_Kia mCanbusData = null;
	private int mCurSource = CanDataBaseDecorder.POWER_OFF;
	private byte[] curAirData = new byte[14];
	private float lastOuterTemp = 0.0f;

	private Context mContext;
	
    private boolean isHandleSwcPress = true;

	private IAir air_obj;
	private IAir air_obj_rear;
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;

	int[] INVISIBLE_ID = {
			R.id.air_set_ac_max,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up,
			R.id.air_set_dual,
			R.id.air_set_back_heat,
	};

	int[] VISIBLE_ID = {
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_sync,
			R.id.air_set_rear,
	};

	int[] INVISIBLE_ID_VERACRUZ = {
			R.id.air_set_ac_max,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up,
			R.id.air_set_back_heat,
			R.id.air_set_dual,
	};

	int[] VISIBLE_ID_VERACRUZ = {
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_sync,
			R.id.air_set_rear,
	};

	int[] INVISIBLE_ID_REAR = {
			R.id.air_set_ac_rear,
			R.id.air_set_ac_max_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_back_heat_rear,
			R.id.air_set_left_heat_rear,
			R.id.air_set_right_heat_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_down_rear,
			R.id.air_set_dual_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_wind_up_down_rear,
	};

	int[] VISIBLE_ID_REAR = {
			R.id.air_set_wind_mode_rear,
			R.id.air_set_air_lock_rear,
			R.id.air_set_air_off_on_rear,
			R.id.air_set_auto_rear,
	};

	private LinearLayout layout_360_ctrl = null;
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
	public Hyundai_Kia_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		this.mContext = context;  
		mCanbusData = new CanbusData_Hyundai_Kia();
		air_obj = new AIR();
		air_obj_rear = new AIR();
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_07_VERACRUZ){
			air_obj.setVisibleID(VISIBLE_ID_VERACRUZ);
			air_obj.setInvisibleID(INVISIBLE_ID_VERACRUZ);
		}else {
			air_obj.setVisibleID(VISIBLE_ID);
			air_obj.setInvisibleID(INVISIBLE_ID);
		}
		air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
		air_obj.setVisibleID_REAR(VISIBLE_ID_REAR);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
		air_obj.windLevelMax(0x08);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_IX35
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_STN8){
			mRadarVedioView.SetRadarDisplay(0, true);
		}else{
		    mRadarVedioView.SetRadarDisplay(0, true);


			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_SANTAFE_OVERSEA
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_H1_STAREX
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_22STARIA
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_19Santafe
			) {
				mRadarOnClick = new MyRadarOnClick();
				mRadarVedioView.setRadarOnClick(mRadarOnClick);
			}

			mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
				@Override
				public void OnTouch(View v, MotionEvent event) {
					switch (event.getAction()) {
						case MotionEvent.ACTION_DOWN:
							init360View();
							sendCoordinate(event);
							break;
						case MotionEvent.ACTION_UP:
							sendCoordinate(event);
							break;
						case MotionEvent.ACTION_MOVE:
							break;
					}
				}
			});
		}
		initSetting();
	}

	private int indexOne = 1;
	private int indexTwo = 0;
	private int indexThree = 0;
	private int indexFour = 0;
	private int indexFive = 0;
	class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.camera_change:
					break;
				case R.id.crtl_360_front://前视_窄视 / 前视
					send360Cmd(1,indexOne);
					break;
				case R.id.crtl_360_rear://前视_广视 / 后视
					send360Cmd(2,indexTwo);
					break;
				case R.id.crtl_360_left://后视_窄视 / 左前
					send360Cmd(3,indexThree);
					break;
				case R.id.crtl_360_right://左视 / 左后
					send360Cmd(4,indexFour);
					break;
				case R.id.crtl_360_left_right://后视_广视 / 右前
					send360Cmd(5,indexFive);
					break;
				case R.id.camera_close:
					handle360Video(false);
					sendStringCmd("8B020600");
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

	private void send360Cmd(int type, int data){
		byte[] cmdData = new byte[4];
		cmdData[0] = 0x02;
		cmdData[1] = (byte)0xF9;
		cmdData[2] = (byte)type;
		if( type == 1 ){
			if(data == 10){
				cmdData[3] = 0x01;
			}else if(data < 10){
				cmdData[3] = (byte) (data + 1);
			}
		}else if( type == 4 || type == 5 ){
			if(data < 4 ){
				cmdData[3] = (byte) (data + 1);
			}else {
				cmdData[3] = 0x00;
			}
		}else {
			cmdData[3] = (byte) (data == 1 ? 0x00 : 0x01);
		}
		sendCmdToCan(cmdData, cmdData.length);
	}

	private ImageButton imgv = null;
	private static final int CHANG_DATA = 1;
	private static final int DISMISS_ICON = 2;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case CHANG_DATA:
				init360View();
				break;
			case DISMISS_ICON:
				Log.i(TAG, "dismiss ctrl icon");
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

	String[] strF901= {
					getStr(R.string.str_forward) + "+" + getStr(R.string.Chery360),
					getStr(R.string.Front),
					getStr(R.string.str_forward) + "+" + getStr(R.string.hw_qic_left),
					getStr(R.string.str_forward) + "+" + getStr(R.string.hw_qic_right),
					getStr(R.string.parkmode),
					getStr(R.string.str_rear) + "+" + getStr(R.string.Chery360),
					getStr(R.string.str_rear),
					getStr(R.string.str_rear) + "+" + getStr(R.string.hw_qic_left),
					getStr(R.string.str_rear) + "+" + getStr(R.string.hw_qic_right),
					getStr(R.string.parkmode),};

	String[] strCloseOpen = {getStr(R.string.Close), getStr(R.string.Open)};

	String[] strF904 = {getStr(R.string.kia_fv_all), getStr(R.string.kia_fv_front),getStr(R.string.kia_fv_front_left),getStr(R.string.kia_fv_front_right)};

	String[] strF905 = {getStr(R.string.kia_fv_all), getStr(R.string.kia_rv_rear), getStr(R.string.kia_rv_rear_left),getStr(R.string.kia_rv_rear_right)};

	private void init360View() {
		layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
		layout_360_ctrl.setVisibility(View.VISIBLE);
		layout_360_ctrl = null;
		ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
		camera_close.setVisibility(View.INVISIBLE);
		Button btn_temp;
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
				R.id.crtl_360_front);
		btn_temp.setVisibility(View.VISIBLE);
		if(indexOne < 1){
			btn_temp.setText(getStr(R.string.panorama_mode) + " " + strF901[indexOne]);
		}else {
			btn_temp.setText(getStr(R.string.panorama_mode) + " " + strF901[indexOne - 1]);
		}
		btn_temp.setTextSize(18.0f);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
				R.id.crtl_360_rear);
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp.setText(getStr(R.string.kia_rear_park_guide) + " " + strCloseOpen[indexTwo]);
		btn_temp.setTextSize(18.0f);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
				R.id.crtl_360_left);
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp.setText(getStr(R.string.kia_park_distance_warn) + " " + strCloseOpen[indexThree]);
		btn_temp.setTextSize(18.0f);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
				R.id.crtl_360_right);
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp.setText(getStr(R.string.kia_front_view_mode)  + " " + strF904[indexFour]);
		btn_temp.setTextSize(18.0f);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
				R.id.crtl_360_left_right);
		btn_temp.setText(getStr(R.string.kia_rear_view_mode)  + " " + strF905[indexFive]);
		btn_temp.setTextSize(18.0f);
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
				R.id.crtl_360_vision_set);
		btn_temp.setVisibility(View.GONE);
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
	public void deal360() {
		sendStringCmd("02F90601");
		handle360Video(true);
	}
	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if(Util.isPort()) {
			if(CanApp.getCanBusType() != AutoCanBusType.eCBT_KIA_HYUNDAI_IX35 &&
					CanApp.getCanBusType() != AutoCanBusType.eCBT_KIA_HYUNDAI_STN8 &&
					CanApp.getCanBusType() != AutoCanBusType.eCBT_KIA_HYUNDAI_STN9 &&
					CanApp.getCanBusType() != AutoCanBusType.eCBT_KIA_HYUNDAI_MT &&
					CanApp.getCanBusType() != AutoCanBusType.eCBT_KIA_HYUNDAI_15IX45GP){
				KiaMenuItemData_P[0][0] = 0;
			}
			if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_07_SantaFe
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_12_Sorento
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_07_VERACRUZ){
				return KiaMenuItemData_SantaFe;
			}else {
				return KiaMenuItemData_P;
			}
		}else {
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_15_20_Carnival||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_21_22_Elantra){
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_21_22_Elantra){
					KiaMenuItemData_Carnival[0][0]=0;
				}
				return KiaMenuItemData_Carnival;
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_SANTAFE_OVERSEA
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_11_13_Veloster
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_18STN9DP
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_18STN9ZP
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_18Sonata_H
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_17_SONATA9
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_17KX7
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_15SONATA_MID
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_15SONATA_HIGH
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_12_15K9
			){
				return KiaMenuItemData_P;
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_22NIRO
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_19Santafe
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_16K5
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_SLT
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_18ZP
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_18_21Lafesta
			){
				return menu_setting_info;
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_18OPTIMA
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_22STARIA
			){
				return KiaMenuItemData_SantaFe;
			}
//			if(CanApp.getCanBusType() != AutoCanBusType.eCBT_KIA_HYUNDAI_IX35 &&
//					CanApp.getCanBusType() != AutoCanBusType.eCBT_KIA_HYUNDAI_STN8 &&
//					CanApp.getCanBusType() != AutoCanBusType.eCBT_KIA_HYUNDAI_STN9 &&
//					CanApp.getCanBusType() != AutoCanBusType.eCBT_KIA_HYUNDAI_MT &&
//					CanApp.getCanBusType() != AutoCanBusType.eCBT_KIA_HYUNDAI_15IX45GP &&
//					CanApp.getCanBusType() != AutoCanBusType.eCBT_HW_KIA_18Sonata_H){
//				return null;
//			}
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_TS){
				KiaMenuItemData[0][0]=0;
			}
			return KiaMenuItemData;
		}
	}

	private byte[] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub 
		switch (pData[1]) {
			case 0x11:
				readCarInfo(pData, size);
				if((pData[5] & 0xff) == 1){
					handleSWCPress(pData[4] & 0xFF);
				}else{
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				readAngleInfo(pData);
				break;
			case 0x31:
				if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
					return false;
				}
				ReadAirInfo(pData, size);
				airArr = pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, 0);
				break;
			case 0x12:
				ReadDoorInfo(pData, size);
				readCarInfo(pData,size);
				break;
			case 0x21:
				if((pData[3] & 0xff) == 1){
					ReadPanelPress(pData[2] & 0xFF);
				}else{
					handlePanelRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x22:
				ReadKnobInfo(pData, size);//
				break;
			case 0x32:
				readCarInfoSpeed(pData,size);
				break;
			case 0x41:
				ReadRadarInfo(pData, size);
				break;
			case (byte) 0xA6:
				EqSettings(pData, size);
				break;
			case 0x26:
				readCarTypeInfo(pData, size);
				break;
			case (byte) 0xF0:
				updateVersionInfo(mCanbusData,pData, size);
				break;
			case 0x72:
				if((pData[4] & 0xff) != 0){
					handleSWCPress(pData[4] & 0xFF);
				}else{
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x73:
				ReadOuterdoorTemp(pData);
				break;
			case 0x61:
				ReadSettingInfo(pData, size);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				break;
			case (byte)0xE9:
				ReadSettingInfo2(pData, size);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				break;
			case 0x16:
			case 0x17:
			case 0x3F:
				readOilInfo(pData,size);
				break;
		default:
			break;
		}
		NotifyUI(mCanbusData, 0);
		return false;
	}

	ICarInfoItem info_motor_consumption=new CarInfoItem();
	ICarInfoItem info_avrageoil=new CarInfoItem();
	ICarInfoItem info_hybrid=new CarInfoItem();
	private void readOilInfo(byte[] pData, int size){
		if (pData[1]==0x3F){
			myCarInfoList.clear();
			addToCarInfo(info_motor_consumption,getStr(R.string.motor_consumption),Util.get2byteToInt(pData[2],pData[3])*0.1+getStr(R.string.xbs_bnbn_unitkw));
			addToCarInfo(info_avrageoil,getStr(R.string.avrageoil),Util.get2byteToInt(pData[4],pData[5])*0.1+getOilUnit(pData[6]));
			info_hybrid.setTitle(getStr(R.string.hybrid));
			if (pData[7]==1){
				info_hybrid.setValue("Idle Mode");
			}else if (pData[7]==2){
				info_hybrid.setValue("Electric Mode	");
			}else if (pData[7]==3){
				info_hybrid.setValue("Hybrid Mode");
			}else if (pData[7]==4){
				info_hybrid.setValue("Engine Mode");
			}else if (pData[7]==5){
				info_hybrid.setValue("Charging");
			}else if (pData[7]==6){
				info_hybrid.setValue("Engine Braking");
			}
			if (pData[7]!=0){
				if (!myCarInfoList.contains(info_hybrid)){
					myCarInfoList.add(info_hybrid);
				}
			}
			mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
			NotifyUI(mCanbusData,0);
			mCanbusData.mBattery = Util.getData(pData[9], 0, 3);
			mCanbusData.mMotorToBattery = Util.getData(pData[8], 2,3);
			mCanbusData.mBatteryToMotor = Util.getData(pData[8], 2,3)-1;
			mCanbusData.mEngineToWheel=Util.getData(pData[8], 6,7);
			mCanbusData.mEngineToMotor = Util.getData(pData[8], 0,1);
			mCanbusData.mWheelToMotor = Util.getData(pData[8], 4,5);
			mCanbusData.mMotorToWheel = Util.getData(pData[8], 4,5)-1;
			mCanbusData.setRefreshType(CanBaseData.CanOilType);
			NotifyUI(mCanbusData, 0x1f);
		}else if (pData[1]==0x16){
			readOilConsumption(pData);
		}else if (pData[1]==0x17){
			readElectricConsumption(pData);
		}
	}


	ICarInfoItem info_current_oil_consum=new CarInfoItem();//当前油耗
	ICarInfoItem info_2p5_min_oil=new CarInfoItem();//2.5min油耗
	ICarInfoItem info_5_min_oil=new CarInfoItem();
	ICarInfoItem info_7p5_min_oil=new CarInfoItem();
	ICarInfoItem info_10_min_oil=new CarInfoItem();
	ICarInfoItem info_12p5_min_oil=new CarInfoItem();
	ICarInfoItem info_15_min_oil=new CarInfoItem();
	ICarInfoItem info_17p5_min_oil=new CarInfoItem();
	ICarInfoItem info_20_min_oil=new CarInfoItem();
	ICarInfoItem info_22p5_min_oil=new CarInfoItem();
	ICarInfoItem info_25_min_oil=new CarInfoItem();
	ICarInfoItem info_27p5_min_oil=new CarInfoItem();
	ICarInfoItem info_30_min_oil=new CarInfoItem();
	ICarInfoItem info_32p5_min_oil=new CarInfoItem();
	ICarInfoItem info_35_min_oil=new CarInfoItem();
	ICarInfoItem info_37p5_min_oil=new CarInfoItem();
	ICarInfoItem info_40_min_oil=new CarInfoItem();
	ICarInfoItem info_42p5_min_oil=new CarInfoItem();
	ICarInfoItem info_45_min_oil=new CarInfoItem();
	ICarInfoItem info_47p5_min_oil=new CarInfoItem();
	String oil_unit=null;
	private void readOilConsumption(byte[] pData){
		myCarInfoList.clear();
		oil_unit=getOilUnit(pData[42]);
		addToCarInfo(info_current_oil_consum,getStr(R.string.str_instant_fuel),Util.get2byteToInt(pData[2],pData[3])*0.1+oil_unit);
		addToCarInfo(info_2p5_min_oil,"2.5min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[4],pData[5])*0.1+oil_unit);
		addToCarInfo(info_5_min_oil,"5min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[6],pData[7])*0.1+oil_unit);
		addToCarInfo(info_7p5_min_oil,"7.5min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[8],pData[9])*0.1+oil_unit);
		addToCarInfo(info_10_min_oil,"10min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[10],pData[11])*0.1+oil_unit);
		addToCarInfo(info_12p5_min_oil,"12.5min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[12],pData[13])*0.1+oil_unit);
		addToCarInfo(info_15_min_oil,"15min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[14],pData[15])*0.1+oil_unit);
		addToCarInfo(info_17p5_min_oil,"17.5min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[16],pData[17])*0.1+oil_unit);
		addToCarInfo(info_20_min_oil,"20min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[18],pData[19])*0.1+oil_unit);
		addToCarInfo(info_22p5_min_oil,"22.5min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[20],pData[21])*0.1+oil_unit);
		addToCarInfo(info_25_min_oil,"25min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[22],pData[23])*0.1+oil_unit);
		addToCarInfo(info_27p5_min_oil,"27.5min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[24],pData[25])*0.1+oil_unit);
		addToCarInfo(info_30_min_oil,"30min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[26],pData[27])*0.1+oil_unit);
		addToCarInfo(info_32p5_min_oil,"32.5min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[28],pData[29])*0.1+oil_unit);
		addToCarInfo(info_35_min_oil,"35min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[30],pData[31])*0.1+oil_unit);
		addToCarInfo(info_37p5_min_oil,"37.5min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[32],pData[33])*0.1+oil_unit);
		addToCarInfo(info_40_min_oil,"40min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[34],pData[35])*0.1+oil_unit);
		addToCarInfo(info_42p5_min_oil,"42.5min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[36],pData[37])*0.1+oil_unit);
		addToCarInfo(info_45_min_oil,"45min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[38],pData[39])*0.1+oil_unit);
		addToCarInfo(info_47p5_min_oil,"47.5min "+getStr(R.string.str_forward)+getStr(R.string.Consumption),Util.get2byteToInt(pData[40],pData[41])*0.1+oil_unit);
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData,0);
	}
	private String getOilUnit(byte pData){
		if (pData==1){
			return getStr(R.string.L100km);
		}else if (pData==2){
			return getStr(R.string.mpgUS);
		}else if (pData==3){
			return getStr(R.string.mpgUK);
		}else if (pData==4){
			return getStr(R.string.kmL);
		}else {
			return getStr(R.string.L100km);
		}
	}
	private void addToCarInfo(ICarInfoItem iCarInfoItem,String title,String value){
		if (myCarInfoList!=null){
			if (title!=null&&value!=null){
				iCarInfoItem.setTitle(title);
				iCarInfoItem.setValue(value);
			}
			if (!myCarInfoList.contains(iCarInfoItem)){
				myCarInfoList.add(iCarInfoItem);
			}
		}
	}
	ICarInfoItem info_current_Ele_consum=new CarInfoItem();//当前电耗
	ICarInfoItem info_2p5_min_Ele=new CarInfoItem();//2.5min
	ICarInfoItem info_5_min_Ele=new CarInfoItem();
	ICarInfoItem info_7p5_min_Ele=new CarInfoItem();
	ICarInfoItem info_10_min_Ele=new CarInfoItem();
	ICarInfoItem info_12p5_min_Ele=new CarInfoItem();
	ICarInfoItem info_15_min_Ele=new CarInfoItem();
	ICarInfoItem info_17p5_min_Ele=new CarInfoItem();
	ICarInfoItem info_20_min_Ele=new CarInfoItem();
	ICarInfoItem info_22p5_min_Ele=new CarInfoItem();
	ICarInfoItem info_25_min_Ele=new CarInfoItem();
	ICarInfoItem info_27p5_min_Ele=new CarInfoItem();
	ICarInfoItem info_30_min_Ele=new CarInfoItem();
	ICarInfoItem info_32p5_min_Ele=new CarInfoItem();
	ICarInfoItem info_35_min_Ele=new CarInfoItem();
	ICarInfoItem info_37p5_min_Ele=new CarInfoItem();
	ICarInfoItem info_40_min_Ele=new CarInfoItem();
	ICarInfoItem info_42p5_min_Ele=new CarInfoItem();
	ICarInfoItem info_45_min_Ele=new CarInfoItem();
	ICarInfoItem info_47p5_min_Ele=new CarInfoItem();
	private void readElectricConsumption(byte[] pData){
		myCarInfoList.clear();
		String ele_unit=getStr(R.string.xbs_bnbn_unitkw);
		addToCarInfo(info_current_Ele_consum,getStr(R.string.current_1)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[2],pData[3])*0.1+ele_unit);
		addToCarInfo(info_2p5_min_Ele,"2.5min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[4],pData[5])*0.1+ele_unit);
		addToCarInfo(info_5_min_Ele,"5min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[6],pData[7])*0.1+ele_unit);
		addToCarInfo(info_7p5_min_Ele,"7.5min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[8],pData[9])*0.1+ele_unit);
		addToCarInfo(info_10_min_Ele,"10min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[10],pData[11])*0.1+ele_unit);
		addToCarInfo(info_12p5_min_Ele,"12.5min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[12],pData[13])*0.1+ele_unit);
		addToCarInfo(info_15_min_Ele,"15min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[14],pData[15])*0.1+ele_unit);
		addToCarInfo(info_17p5_min_Ele,"17.5min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[16],pData[17])*0.1+ele_unit);
		addToCarInfo(info_20_min_Ele,"20min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[18],pData[19])*0.1+ele_unit);
		addToCarInfo(info_22p5_min_Ele,"22.5min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[20],pData[21])*0.1+ele_unit);
		addToCarInfo(info_25_min_Ele,"25min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[22],pData[23])*0.1+ele_unit);
		addToCarInfo(info_27p5_min_Ele,"27.5min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[24],pData[25])*0.1+ele_unit);
		addToCarInfo(info_30_min_Ele,"30min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[26],pData[27])*0.1+ele_unit);
		addToCarInfo(info_32p5_min_Ele,"32.5min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[28],pData[29])*0.1+ele_unit);
		addToCarInfo(info_35_min_Ele,"35min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[30],pData[31])*0.1+ele_unit);
		addToCarInfo(info_37p5_min_Ele,"37.5min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[32],pData[33])*0.1+ele_unit);
		addToCarInfo(info_40_min_Ele,"40min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[34],pData[35])*0.1+ele_unit);
		addToCarInfo(info_42p5_min_Ele,"42.5min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[36],pData[37])*0.1+ele_unit);
		addToCarInfo(info_45_min_Ele,"45min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[38],pData[39])*0.1+ele_unit);
		addToCarInfo(info_47p5_min_Ele,"47.5min "+getStr(R.string.str_forward)+getStr(R.string.hybrid_eletricity),Util.get2byteToInt(pData[40],pData[41])*0.1+ele_unit);
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData,0);
	}

	ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<>();
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}

	ICarInfoItem itemEngineSpeed = new CarInfoItem();
	ICarInfoItem itemInstantSpeed = new CarInfoItem();

	private void readCarInfoSpeed(byte[] pData, int size) {

		if (myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
		}

		itemEngineSpeed.setTitle(getStr(R.string.enginespeed));
		int engineSpeedValue = Util.get2byteToInt(pData[4],pData[5]);
		if(engineSpeedValue == 0xffff){
			itemEngineSpeed.setValue("--");
		}else {
			itemEngineSpeed.setValue(engineSpeedValue + " rmp");
		}
		if(!myCarInfoList.contains(itemEngineSpeed)) {
			myCarInfoList.add(itemEngineSpeed);
		}

		itemInstantSpeed.setTitle(getStr(R.string.hw_cq_speed));
		int instantSpeedValue = Util.get2byteToInt(pData[6],pData[7]);
		if(engineSpeedValue == 0xffff){
			itemInstantSpeed.setValue("--");
		}else {
			itemInstantSpeed.setValue(instantSpeedValue + " km/h");
		}
		if(!myCarInfoList.contains(itemInstantSpeed)) {
			myCarInfoList.add(itemInstantSpeed);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	private void ReadSettingInfo(byte[] pData, int size) {
		item_air_innercycle.setItemIndex(Util.getData(pData[2],7,7));
		item_chair_left.setItemIndex(Util.getData(pData[3],7,7));
		item_chair_right.setItemIndex(Util.getData(pData[3],6,6));
		item_nav_heat.setItemIndex(Util.getData(pData[3],5,5));
		item_chair_heat.setItemIndex(Util.getData(pData[3],4,4));
		item_atmos_light.setItemIndex(Util.getData(pData[4],4,7));
		item_0x06.setItemIndex(Util.getData(pData[2],6));
		item_0x07.setItemIndex(Util.getData(pData[2],5));
		item_auto_defog.setItemIndex(Util.getData(pData[2],4));
		item_0x12.setItemIndex(Util.getData(pData[4],3));
		item_0x13.setItemIndex(Util.getData(pData[6],6,7));
		item_0x14.setItemIndex(Util.getData(pData[6],4,5));
		item_0x15.setItemIndex(Util.getData(pData[6],3));
		item_0x16.setItemIndex(Util.getData(pData[6],2));
		item_0x17.setItemIndex(Util.getData(pData[6],1));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void ReadSettingInfo2(byte[] pData, int size) {
		indexOne = Util.getData(pData[3],0,3);
		indexTwo = Util.getData(pData[3],4,4);
		indexThree = Util.getData(pData[3],5,5);
		indexFour = Util.getData(pData[2],4,5);
		indexFive = Util.getData(pData[2],6,7);

		mHandler.sendEmptyMessage(CHANG_DATA);
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_19Santafe
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_SANTAFE_OVERSEA
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_H1_STAREX
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_22STARIA){
			if(Util.getData(pData[3],6) == 1){
				handle360Video(true);
			}else {
				handle360Video(false);
			}
		}

		initSetting();
	}

	ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>(); 
	ISettingItem item_air_innercycle =new SettingItem(); 
	ISettingItem item_chair_left =new SettingItem(); 
	ISettingItem item_chair_right =new SettingItem(); 
	ISettingItem item_nav_heat =new SettingItem(); 
	ISettingItem item_chair_heat =new SettingItem();
	ISettingItem item_atmos_light = new SettingItem();
	ISettingItem item_atmos_color = new SettingItem();
	ISettingItem item_language = new SettingItem();
	ISettingItem item_0x06 = new SettingItem();
	ISettingItem item_0x07 = new SettingItem();
	ISettingItem item_auto_defog=new SettingItem();
	ISettingItem item_0x12 = new SettingItem();
	ISettingItem item_0x13 = new SettingItem();
	ISettingItem item_0x14 = new SettingItem();
	ISettingItem item_0x15 = new SettingItem();
	ISettingItem item_0x16 = new SettingItem();
	ISettingItem item_0x17 = new SettingItem();
	ISettingItem item_0x18= new SettingItem();
	ISettingItem item_0x19 = new SettingItem();
	IMenuItem menu_air_info =new MenuItem();
	ArrayList<ISettingItem> airList=new ArrayList<ISettingItem>();
	String[][] air_innercycle=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		,{"046F0100FFFF","046F0101FFFF"}};
	String[][] chair_left=
		{{getStr(R.string.hw_gm_unfold),getStr(R.string.hw_gm_fold) }
		,{"046F0200FFFF","046F0201FFFF"}};
	String[][] chair_right=
		{{getStr(R.string.hw_gm_unfold),getStr(R.string.hw_gm_fold) }
		,{"046F0300FFFF","046F0301FFFF"}};
	String[][]nav_heat=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		,{"046F0400FFFF","046F0401FFFF"}};
	String[][] chair_heat=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		,{"046F0500FFFF","046F0501FFFF"}};

	String[][] strLightLevel =
			{{"0","1","2","3","4","5","6","7","8","9","10" }
					,{"046F1000FFFF","046F1001FFFF","046F1002FFFF","046F1003FFFF",
					"046F1004FFFF","046F1005FFFF","046F1006FFFF","046F1007FFFF",
					"046F1008FFFF","046F1009FFFF","046F100AFFFF",}};

	String[][] strLanguage =
			{{getStr(R.string.English),getStr(R.string.HDF1_CN), getStr(R.string.French),
			getStr(R.string.jp_Spanish), getStr(R.string.Portuguese), getStr(R.string.japanese),
			getStr(R.string.jp_Arab),getStr(R.string.korean)}
					,{"029A0101","029A0102","9A0105","029A0107",
					"029A0109","029A010A","029A010F","029A0111",}
	};

	String[][] str0x06 = {
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{"046F0600FFFF","046F0601FFFF"}
	};

	String[][] str0x07 = {
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{"046F0700FFFF","046F0701FFFF"}
	};
	String[][] str_auto_defog = {
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{"046F1900FFFF","046F1901FFFF"}
	};
	String[][] str0x12 = {
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{"046F1200FFFF","046F1201FFFF"}
	};
	String[][] str0x13 = {
			{getStr(R.string.hw_gm_close),getStr(R.string.str_shift_linked_autolocking),getStr(R.string.hw_toyota_auto_lock_by_speed)},
			{"046F1300FFFF","046F1301FFFF","046F1302FFFF"}
	};
	String[][] str0x14 = {
			{getStr(R.string.hw_gm_close),getStr(R.string.E_Auto_To_P),getStr(R.string.honda_UNLOCK_WITH_PARAM2)},
			{"046F1400FFFF","046F1401FFFF","046F1402FFFF"}
	};
	String[][] str0x15 = {
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{"046F1500FFFF","046F1501FFFF"}
	};
	String[][] str0x16 = {
			{getStr(R.string.Fast),getStr(R.string.ODB_Normal)},
			{"046F1600FFFF","046F1601FFFF"}
	};
	String[][] str0x17 = {
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{"046F1700FFFF","046F1701FFFF"}
	};
	String[][] str0x18= {
			{getStr(R.string.hw_bk_no),getStr(R.string.hw_bk_yes)},
			{"046F1800FFFF","046F1801FFFF"}
	};
	String[][] str0x19= {
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{"046F1900FFFF","046F1901FFFF"}
	};

	private void initSetting() {	
		item_air_innercycle.setItemTitle(getStr(R.string.hw_gm_air_inner_cycle ));
		item_air_innercycle.setItemDialogStr(air_innercycle);
		item_air_innercycle.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);//坑死人，记得加，不然不刷UI
		item_chair_left.setItemTitle(getStr(R.string.hw_gm_third_left ));
		item_chair_left.setItemDialogStr(chair_left);
		item_chair_left.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		item_chair_right.setItemTitle(getStr(R.string.hw_gm_third_right ));
		item_chair_right.setItemDialogStr(chair_right);
		item_chair_right.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		item_nav_heat.setItemTitle(getStr(R.string.hw_gm_nav_heat ));
		item_nav_heat.setItemDialogStr(nav_heat);
		item_nav_heat.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		item_chair_heat.setItemTitle(getStr(R.string.hw_gm_chair_heat ));
		item_chair_heat.setItemDialogStr(chair_heat);
		item_chair_heat.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		item_atmos_light.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
		item_atmos_light.setItemDialogStr(strLightLevel);
		item_atmos_color.setItemTitle(getStr(R.string.bnr_ford_atoms_color));
		item_atmos_color.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_atmos_color.setShowValue("0");
		item_language.setItemTitle(getStr(R.string.HDF1_Language));
		item_language.setItemDialogStr(strLanguage);
		item_0x06.setItemTitle(getStr(R.string.air_purification)+"-"+getStr(R.string.activate_with_cleanser));
		item_0x06.setItemDialogStr(str0x06);
		item_0x07.setItemTitle(getStr(R.string.auto_ventilation)+"-"+getStr(R.string.auto_dehumidifier));
		item_0x07.setItemDialogStr(str0x07);
		item_auto_defog.setItemTitle(getStr(R.string.str_auto_defog));
		item_auto_defog.setItemDialogStr(str_auto_defog);
		item_0x12.setItemTitle(getStr(R.string.reduce_ambient_lighting_during_driving));
		item_0x12.setItemDialogStr(str0x12);
		item_0x13.setItemTitle(getStr(R.string.auto_door_lock_mode));
		item_0x13.setItemDialogStr(str0x13);
		item_0x14.setItemTitle(getStr(R.string.auto_unlock));
		item_0x14.setItemDialogStr(str0x14);
		item_0x15.setItemTitle(getStr(R.string.raise_toyota_electric_rear_door));
		item_0x15.setItemDialogStr(str0x15);
		item_0x16.setItemTitle(getStr(R.string.str_power_tailgate_speed));
		item_0x16.setItemDialogStr(str0x16);
		item_0x17.setItemTitle(getStr(R.string.str_smart_tailgate));
		item_0x17.setItemDialogStr(str0x17);
		item_0x18.setItemTitle(getStr(R.string.str_oil_history)+getStr(R.string.clear));
		item_0x18.setItemDialogStr(str0x18);
		item_0x19.setItemTitle(getStr(R.string.str_auto_defog));
		item_0x19.setItemDialogStr(str0x19);
		airList.clear();
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_19Santafe
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_SANTAFE_OVERSEA
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_22NIRO
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_18OPTIMA
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_22STARIA
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_11_13_Veloster
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_18_21Lafesta
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_20NIRO
		){

			airList=addToSettingItem(airList, item_air_innercycle);
			airList=addToSettingItem(airList, item_chair_left);
			airList=addToSettingItem(airList, item_chair_right);
			airList=addToSettingItem(airList, item_nav_heat);
			airList=addToSettingItem(airList, item_chair_heat);

			airList = addToSettingItem(airList, item_atmos_light);
			airList = addToSettingItem(airList, item_atmos_color);

			airList = addToSettingItem(airList, item_0x06);
			airList = addToSettingItem(airList, item_0x07);
			airList = addToSettingItem(airList, item_auto_defog);
			airList=addToSettingItem(airList, item_0x12);
			airList=addToSettingItem(airList, item_0x13);
			airList=addToSettingItem(airList, item_0x14);

			airList = addToSettingItem(airList, item_0x15);
			airList = addToSettingItem(airList, item_0x16);

			airList = addToSettingItem(airList, item_0x17);
			airList = addToSettingItem(airList, item_0x18);
			airList = addToSettingItem(airList, item_0x19);
		}
		airList = addToSettingItem(airList, item_language);


		menu_air_info.setMenuTitle("setting");
		menu_air_info.setSettingItem(airList);
		allMenu = addToMenu(allMenu, menu_air_info);
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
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

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		Log.d(TAG, "OnItemClickCanMenuFragment!!! canActivity="+canActivity);
			if(canActivity==null) {
				return;
			}

		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if (imageID == R.drawable.can_eq) {
			canActivity.switchFragment(Hyundai_KIAEQFragment.class.getName());
		} else if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		} else if( imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}else if (imageID == R.drawable.can_power_n) {
			canActivity.switchFragment(HyundaiPowerFragment.class.getName());
		}
	}
    private void ReadOuterdoorTemp(byte[] pData) {
        int tag = Util.getData(pData[8], 7, 7);
        if (tag == 1) {
            mCanbusData.outdoortemp = (Util.getData(pData[8], 0, 6) - 40) + " ℃";
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
    }

    private void ReadKnobInfo(byte[] pData, int size) {
        switch (pData[2] & 0xFF) {
            case 0x01://音量
                int volAdd = Util.byteToIntR(pData[3]) - mCanbusData.m_bCurrentVolKnob;
                mCanbusData.m_bCurrentVolKnob = (byte) (Util.byteToIntR(pData[3]));
                if (volAdd > 0) {
                    for (int i = 0; i < volAdd; i++) {
					PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
				}
			}else if(volAdd <0){
				for(int i = 0; i < -volAdd ; i++){
					PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
				}
			}
			break;
		case 0x02://选择
			int selected = Util.byteToIntR(pData[3]) - mCanbusData.m_bCurrentSelKnob;
			mCanbusData.m_bCurrentSelKnob = (byte) Util.byteToIntR(pData[3]);
			if(selected > 0){
				for(int i = 0; i < selected; i++){
					PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN);
				}
			}else if(selected <0){
				for(int i = 0; i < -selected ; i++){
					PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP);
				}
			}
			break;
		default:
			break;
		}
	}
	
	private void ReadPanelPress(int keyCode){
		if(mCurrentSWCKeyCode != 0){
			return;
		}
		isHandleSwcPress = false;
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keyCode) {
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
		case 0x16://select
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
			break;
		case 0x20:
		case 0x21:
		case 0x39:
		case 0x64:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x24://media
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x28://phone
		case 0x65:
			if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
			BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
			    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x2B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x2F:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x35://disp
			mCurrentSWCKeyCode = K_BACKLIGHT;
			break;
		case 0x36://setup
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x37:
		case 0x38://track
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			break;
            case 0x47://FM
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x48://AM
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x49://File
                mCurrentSWCKeyCode = 10002;
                break;
            case 0x4A://uvo
                mCurrentSWCKeyCode = K_MUSIC;
                break;
            case 0x4B://FM/AM
                mCurrentSWCKeyCode = K_BAND;
                break;
		case 0x5B://present ^
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
			break;
		case 0x5C://present ˇ
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
			break;
		case 0x5F://SOS
			break;
		case 0x33:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x10:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x2C:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		default:
			break;
		}
	}
	
	private void readCarTypeInfo(byte[] pData, int size){
		mCanbusData.mCarType = pData[3];
	}
	
	private void ReadDoorInfo(byte[] pData, int size) {
		
		mDoorView.mFrontLeft = Util.getData(pData[4], 7, 7);
		mDoorView.mFrontRight = Util.getData(pData[4], 6, 6);
		mDoorView.mRearLeft = Util.getData(pData[4], 5, 5);
		mDoorView.mRearRight = Util.getData(pData[4], 4, 4);
		mDoorView.mRear = Util.getData(pData[4], 3, 3);
		mDoorView.mFront = Util.getData(pData[4], 2, 2);
		
		Log.e(TAG, "mFrontLeft:"+mDoorView.mFrontLeft);
		
		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		Log.e(TAG, "nIsHasOneOpen:"+nIsHasOneOpen);
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			mDoorView.RefreshWithoutTimeout();
		}
	}

	private int savePreRearAirInfo = -1;
	private void ReadAirInfo(byte[] pData, int size) {

		int mDisplayReq = Util.getData(pData[2], 7, 7);
		air_obj.airPower(Util.getData(pData[2], 6, 6));
		air_obj_rear.airPower(Util.getData(pData[2],4));
		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.Sync(Util.getData(pData[2], 2));
		air_obj.AC(Util.getData(pData[2], 0, 1));
		air_obj_rear.LockRear(Util.getData(pData[2],7));
		air_obj.setAirQuality(Util.getData(pData[3], 5));
		air_obj_rear.autoMode(Util.getData(pData[4],7));
		air_obj.frontDisFog(Util.getData(pData[4], 4));
		if( Util.getData(pData[3], 4) == 1){
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}
		if( Util.getData(pData[3],3) == 1){
			air_obj.cycleMode(3);
		}
		air_obj.windMode(dealWindMode(pData[6] & 0xff));
		air_obj.windLevel(pData[7] & 0xff);
		if((pData[8] & 0xff) == 0xFF){
			air_obj.setLeftTemp("High");
		}else if((pData[8] & 0xff) == 0xFE){
			air_obj.setLeftTemp("Low");
		}else{
			air_obj.setLeftTemp( ((pData[8] & 0xff) * 0.5f) + getStr(R.string.Centigrade) );
		}
		
		if((pData[9] & 0xff) == 0xFF){
			air_obj.setRightTemp("High");
		}else if((pData[9] & 0xff) == 0xFE){
			air_obj.setRightTemp("Low");
		}else{
			air_obj.setRightTemp( ((pData[9] & 0xff) * 0.5f) + getStr(R.string.Centigrade));
		}
		
		mCanbusData.m_bOuterTemp = (pData[13] & 0xff) * 0.5f - 40;
		if(mCanbusData.m_bOuterTemp != lastOuterTemp){
			mCanbusData.outdoortemp = mCanbusData.m_bOuterTemp + " ℃";
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			lastOuterTemp = mCanbusData.m_bOuterTemp;
		}

		air_obj_rear.windMode(dealRearWindMode(pData[10] & 0xff));
		air_obj_rear.windLevelMax(8);
		air_obj_rear.windLevel((pData[11] & 0xff));
		if( (pData[12] & 0xff) == 0xFE){
			air_obj_rear.setLeftTemp("LOW");
			air_obj_rear.setRightTemp("LOW");
		}else if( (pData[12] & 0xff) == 0xFF){
			air_obj_rear.setLeftTemp("HIGH");
			air_obj_rear.setRightTemp("HIGH");
		}else {
			air_obj_rear.setLeftTemp( String.format( "%.1f",(pData[12] & 0xff) * 0.5f) + getStr(R.string.Centigrade));
			air_obj_rear.setRightTemp( String.format( "%.1f",(pData[12] & 0xff) * 0.5f) + getStr(R.string.Centigrade));
		}

		if(savePreRearAirInfo == -1) {
			savePreRearAirInfo = (pData[10] & 0xFF) + (pData[11] & 0xFF)
					+ (pData[12] & 0xFF) + Util.getData(pData[4],7);
		}
		if(savePreRearAirInfo != ((pData[10]&0xFF) + (pData[11]&0xFF) + (pData[12]&0xFF)  + Util.getData(pData[4],7) + Util.getData(pData[2],4))
				&& (air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() > 0)
				&& CanApp.air_show){
			savePreRearAirInfo = (pData[10] & 0xFF) + (pData[11] & 0xFF)
					+ (pData[12] & 0xFF) + Util.getData(pData[4],7);
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
			mAirView_rear.Refresh();
		}else {
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
					&& CanApp.air_show) {
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
				mAirView.Refresh();
			}
		}
	}

	private int dealRearWindMode(int data){
		switch (data){
			case 0x01:
				return MyContants.WM_DOWN;
			case 0x02:
				return MyContants.WM_PARALLEL;
			case 0x03:
				return MyContants.WM_PARALLEL_DOWN;
		}
		return MyContants.WM_NULL;
	}

	private int dealWindMode(int data){
		switch (data) {
			case 0x00:
				return MyContants.WM_NULL;
			case 0x01://自动
				return MyContants.WM_AUTO;
			case 0x02://前窗除雾  data4 bit4 已经是前窗除雾功能。这里不处理
				break;
			case 0x03://吹脚
				return MyContants.WM_DOWN;
			case 0x05://吹身吹脚
				return MyContants.WM_PARALLEL_DOWN;
			case 0x06://吹身
				return MyContants.WM_PARALLEL;
			case 0x0B://吹前窗
				return MyContants.WM_UP;
			case 0x0C://吹前窗吹脚
				return MyContants.WM_UP_DOWN;
			case 0x0D://吹前窗吹身
				return MyContants.WM_UP_PARALLEL;
			case 0x0E://吹前窗吹身吹脚
				return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return MyContants.WM_NULL;
	}

	ICarInfoItem item_Gear= new CarInfoItem();
	ICarInfoItem item_drive_mode=new CarInfoItem();
	private void readCarInfo(byte[] pData, int size){
		if (pData[1]==0x11){
			mCanbusData.ParkStatus = (byte) Util.getData(pData[2], 3, 3);
			mCanbusData.ReverseStatus = (byte) Util.getData(pData[2], 2, 2);
			mCanbusData.IlluStatus = (byte) Util.getData(pData[2], 1, 1);
			mCanbusData.AccStatus = (byte) Util.getData(pData[2], 0, 0);
		}else if (pData[1]==0x12){
			item_Gear.setTitle(getStr(R.string.jeep_gearinfo));
			int mGear=pData[3];
			if(mGear == 4){
				item_Gear.setValue(getStr(R.string.od_carinfo_d));
			}else if(mGear == 1){
				item_Gear.setValue(getStr(R.string.od_carinfo_p));
			}else if(mGear == 3){
				item_Gear.setValue(getStr(R.string.od_carinfo_n));
			}else if(mGear ==2){
				item_Gear.setValue(getStr(R.string.od_carinfo_r));
			}else{
				item_Gear.setValue(getStr(R.string.HDF1_INVALUE));
			}
			if (!myCarInfoList.contains(item_Gear)) {
				myCarInfoList.add(item_Gear);
			}
			item_drive_mode.setTitle(getStr(R.string.driver_mode));
			if (pData[5]==0){
				item_drive_mode.setValue(getStr(R.string.invalid));
			}else 	if (pData[5]==1){
				item_drive_mode.setValue(getStr(R.string.Comfort));
			}else 	if (pData[5]==2){
				item_drive_mode.setValue(getStr(R.string.Eco));
			}else 	if (pData[5]==3){
				item_drive_mode.setValue(getStr(R.string.Sport));
			}else 	if (pData[5]==4){
				item_drive_mode.setValue(getStr(R.string.smart));
			}else {
				item_drive_mode.setValue("--");
			}
			if (!myCarInfoList.contains(item_drive_mode)) {
				myCarInfoList.add(item_drive_mode);
			}
			mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
			NotifyUI(mCanbusData,0);
		}
	}
	
	private void EqSettings(byte[] pData, int size){
		int vol = Util.byteToIntR(pData[2]);
		int balace = Util.byteToIntR(pData[3]);
		int fade = Util.byteToIntR(pData[4]);
		int bass = Util.byteToIntR(pData[5]);
		int mid = Util.byteToIntR(pData[6]);
		int treb = Util.byteToIntR(pData[7]);
		int mute = Util.byteToIntR(pData[8]);

		if (mCanbusData.m_bFad != fade) {
			mCanbusData.m_bFad = (byte) (fade);
		}

		if (mCanbusData.m_bBal != balace) {
			mCanbusData.m_bBal = (byte) (balace);
		}

		if (mCanbusData.m_bBass != bass) {
			mCanbusData.m_bBass = (byte) (bass);
		}

		if (mCanbusData.m_bTre != treb) {
			mCanbusData.m_bTre = (byte) (treb);
		}

		if (mCanbusData.m_bMid != mid) {
			mCanbusData.m_bMid = (byte) (mid);
		}
		
		if(mCanbusData.m_bCurrVol != vol){
			mCanbusData.m_bCurrVol = (byte) vol;
		}
		
		if(mCanbusData.m_bMute != mute){
			mCanbusData.m_bMute = (byte) mute;
		}
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
	
		
	}
	
	private void ReadRadarInfo(byte[] pData, int size) {
		
		if(pData[2] == 0x00){
			mRadarVedioView.mRearLeft = 8;
			mRadarView.mRearLeft = 8;
		}else{
			mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]));
			mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]));
		}
		
		if(pData[3] == 0x00){
			mRadarVedioView.mRearMidLeft = 8;
			mRadarView.mRearMidLeft = 8;
		}else{
			mRadarVedioView.mRearMidLeft = GetRadarLevel(Util
					.byteToInt(pData[3]));
			mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]));
		}
		
		if(pData[4] == 0x00){
			mRadarVedioView.mRearMidRight = 8;
			mRadarView.mRearMidRight = 8;
		}else{
			mRadarVedioView.mRearMidRight = GetRadarLevel(Util
					.byteToInt(pData[4]));
			mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]));
		}
		
		if(pData[5] == 0x00){
			mRadarVedioView.mRearRight = 8;
			mRadarView.mRearRight = 8;
		}else{
			mRadarVedioView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]));
			mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]));
		}
		
		if(pData[6] == 0x00){
			mRadarVedioView.mFrontLeft = 8;
			mRadarView.mFrontLeft = 8;
		}else{
			mRadarVedioView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[6]));
			mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[6]));
		}
		
		if(pData[7] == 0x00){
			mRadarVedioView.mFrontMidLeft = 8;
			mRadarView.mFrontMidLeft = 8;
		}else{
			mRadarVedioView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[7]));
			mRadarView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[7]));
		}
		
		if(pData[8] == 0x00){
			mRadarVedioView.mFrontMidRight = 8;
			mRadarView.mFrontMidRight = 8;
		}else{
			mRadarVedioView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[8]));
			mRadarView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[8]));
		}
		
		if(pData[9] == 0x00){
			mRadarVedioView.mFrontRight = 8;
			mRadarView.mFrontRight = 8;
		}else{
			mRadarVedioView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[9]));
			mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[9]));
		}


		mCanbusData.mRadarShowWays = (byte) Util.byteToInt(pData[13]);
		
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
	
	private int GetRadarLevel(int data) {

		int level = 0;

		if (data == 1) {
			level = 7;
		} else if (data == 2) {
			level = 4;
		} else if (data == 3) {
			level = 1;
		}

		
		return level;
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0){
			return;
		}
		isHandleSwcPress = true;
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

		case 0x05://wc接电话
			if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
			BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
			    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x06://wc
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
		case 0x0B://Source
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x20:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x21:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x45://fuction:custom
			if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
					BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x46://fuction:custom
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x47://fuction:custom
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		
		}
		
	}

    public void handlePanelRelease(int keycode) {

        if (mCurrentSWCKeyCode == 0) {
            return;
        }

        if (isHandleSwcPress) {
            return;
        }

        if (!mbSWCLongPress) {
            if (mCurrentSWCKeyCode == 10002) {//LBW
                Util.startFileManager(mServiceContext);
            } else if (mCurrentSWCKeyCode == K_POWER) {
                PerformSWCKey(K_MUTE);
            } else {
                PerformSWCKey(mCurrentSWCKeyCode);
            }
        }
        mbSWCLongPress = false;
        mHandler.removeMessages(SWC_LONG_PRESS);

        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
    }

	@Override
    public void handleSWCRelease(int keycode) {

        if (mCurrentSWCKeyCode == 0) {
            return;
        }

        if (!isHandleSwcPress) {
            return;
        }

        if (!mbSWCLongPress) {
            if (mCurrentSWCKeyCode == K_POWER) {
                PerformSWCKey(K_MUTE);
            } else {
                PerformSWCKey(mCurrentSWCKeyCode);
            }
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
                pData[2] = 0x0d;
                break;
            case AppMode.AUX:
                pData[2] = 0x0c;
                break;
            case AppMode.VIDEO:
                pData[2] = 0x16;
                break;
            case AppMode.BTA2DP:
                pData[2] = 0x15;
                break;
            default:
                pData[2] = 0x00;
                break;
        }

        pData[0] = 0x0d;
        pData[1] = (byte) 0xd2;
        for (int i = 3; i < 15; i++) {
            pData[i] = 0x20;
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
			    sendData = "";
			}else{
			    sendData = " ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			DecimalFormat df = new DecimalFormat("##0.00");
			String freqStr = df.format(freq);
			sendData = sendData + freqStr + "MHZ"+"   ";
		}else if(RadioInfoData.RadioInfo_band == 1){
			pData[2] = 0x02;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = "";
			}else{
				sendData = " ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			DecimalFormat df = new DecimalFormat("##0.00");
			String freqStr = df.format(freq);
			sendData = sendData + freqStr + "MHZ"+"   ";
		}else if(RadioInfoData.RadioInfo_band == 2){
			pData[2] = 0x03;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = "";
			}else{
				sendData = " ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			DecimalFormat df = new DecimalFormat("##0.00");
			String freqStr = df.format(freq);
			sendData = sendData + freqStr + "MHZ"+"   ";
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
			Log.e(TAG, "send data success");
			sendCmdToCan(pData, pData.length);
		}

		return false;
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
		Log.e(TAG, "type:"+type);
		if(type == 10019){
			int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
			Log.e(TAG, "state:"+state);
			if(state == BEGIN_NAVIGATION || state == BEGIN_SIMULATE_NAVIGATION){
				isNavi = true;
			}else if(state == END_NAVIGATION || state == PAUSE_SIMULATE_NAVIGATION || state == END_SIMULATE_NAVIGATION){
				isNavi = false;
			}
		}
		
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_18ZP
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_KIA_SANTAFE_OVERSEA){
			byte[] pData = new byte[0x13+2];
			pData[0] = 0x13;
			pData[1] = (byte) 0xE4;
			if(isNavi){
				pData[2] = (byte) 0x80;
				pData[3] = (byte) 0x80;
				if(type == 10001){
					int routeRemainDis = intent.getIntExtra("SEG_REMAIN_DIS", 0);
					Log.e(TAG, "roadRemainDis:"+routeRemainDis);
					int sendValue = routeRemainDis * 10;
					pData[4] = (byte) (sendValue >> 24);
					pData[5] = (byte) (sendValue >> 16);
					pData[6] = (byte) (sendValue >> 8);
					pData[7] = (byte) (sendValue & 0xff);
					
					int DestiRemainDis = intent.getIntExtra("ROUTE_REMAIN_DIS", 0);
					Log.e(TAG, "DestiRemainDis:"+DestiRemainDis);
					int sendValueDes = DestiRemainDis * 10;
					pData[9] = (byte) (sendValueDes >> 24);
					pData[10] = (byte) (sendValueDes >> 16);
					pData[11] = (byte) (sendValueDes >> 8);
					pData[12] = (byte) (sendValueDes & 0xff);
					pData[13] = 0x00;
					int turn = intent.getIntExtra("ICON", 0);
					switch (turn) {
					case GuideIcon.ICON_GO_STRAIGHT:
						pData[18] = 0x01;
						break;
					case GuideIcon.ICON_RIGHT_FRONT:
						pData[18] = 0x02;
						break;
					case GuideIcon.ICON_TURN_RIGHT:
						pData[18] = 0x03;
						break;
					case GuideIcon.ICON_RIGHT_BEHIND:
						pData[18] = 0x04;
						break;
					case GuideIcon.ICON_LEFT_BEHIND:
						pData[18] = 0x06;
						break;
					case GuideIcon.ICON_TURN_LEFT:
						pData[18] = 0x07;
						break;
					case GuideIcon.ICON_LEFT_FRONT:
						pData[18] = 0x08;
						break;
					case GuideIcon.ICON_REACH_DESTINATION:
						pData[18] = 0x0E;
						break;
					default:
						pData[18] = 0x09;
						break;
					}
					pData[19] = 0x00;
					sendCmdToCan(pData, pData.length);
				}
			}else{
				sendCmdToCan(pData, pData.length);
			}
		}
	}

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_Hyundai_Kia();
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
		int hour=MediaInfo.mHour;
		int second=MediaInfo.mSecond;
		int min=MediaInfo.mMinute;
		int index=MediaInfo.mCurrentIndex;
        String sendStr = String.format(Locale.ENGLISH,"%01d%02d%02d%04d   ",hour,min,second,index);
        for (int k = 0; k < 12; k++) {
            sendData[k + 3] = (byte) sendStr.charAt(k);
        }

        if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
            sendCmdToCan(sendData, sendData.length);
        }

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                             int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                             String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        sendMediaInfo();
    }

	@Override
    public void TimeChangCallBack() {
        Time t = new Time();
        t.setToNow();
        if (mCurMinute != t.minute) {
            mCurMinute = t.minute;
            byte pData[]=new byte[12];
            pData[0] = 0x0A;
            pData[1] = (byte) 0xCB;
            pData[3] = (byte) t.hour; // // 0-23
            pData[4] = (byte) t.minute;
            ContentResolver cv = mServiceContext.getContentResolver();
            String strTimeFormat = android.provider.Settings.System.getString(
                    cv, android.provider.Settings.System.TIME_12_24);
            if (strTimeFormat != null && strTimeFormat.equals("24")) {
                pData[7] = 0x01;

            } else {
                pData[7] = 0x00;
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
		byte[] pData = new byte[4];
		pData[0] = 0x02;
		pData[1] = 0x24;
		pData[3] = 0x09;
		switch (CanApp.getCanBusType()) {
			case AutoCanBusType.eCBT_KIA_HYUNDAI_IX35:
				pData[2] = 0x20;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_IX45:
				pData[2] = 0x21;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_STN8:
				pData[2] = 0x22;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_STN9:
				pData[2] = 0x23;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_MT:
				pData[2] = 0x24;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_TS:
				pData[2] = 0x25;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_LD:
				pData[2] = 0x26;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_16K5:
				pData[2] = 0x27;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_16KX5:
				pData[2] = 0x28;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_SLT:
				pData[2] = 0x29;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_17STN9:
				pData[2] = 0x2A;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_15IX45GP:
				pData[2] = 0x2B;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_17KX7:
				pData[2] = 0x2C;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_18STN9ZP:
				pData[2] = 0x2D;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_18STN9DP:
				pData[2] = 0x2E;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_18OXN:
				pData[2] = 0x2F;
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_18ZP:
				pData[2] = 0x30;
				break;
			case AutoCanBusType.eCBT_HW_KIA_19Santafe:
				pData[2] = 0x31;
				break;
			case AutoCanBusType.eCBT_HW_KIA_KX5_OVERSEA:
				pData[2] = 0x33;
				break;
			case AutoCanBusType.eCBT_HW_KIA_07_SantaFe:
				pData[2] = 0x34;
				break;
			case AutoCanBusType.eCBT_HW_KIA_12_Sorento:
				pData[2] = 0x35;
				break;
			case AutoCanBusType.eCBT_HW_KIA_SANTAFE_OVERSEA:
				pData[2] = 0x37;
				break;
			case AutoCanBusType.eCBT_HW_KIA_07_VERACRUZ:
				pData[2] = 0x36;
				break;
			case AutoCanBusType.eCBT_HW_KIA_22NIRO:
				pData[2] = 0x38;
				break;
			case AutoCanBusType.eCBT_HW_KIA_18Sonata_H:
				pData[2] = 0x39;
				break;
			case AutoCanBusType.eCBT_HW_KIA_H1_STAREX:
				pData[2] = 0x3A;
				break;
			case AutoCanBusType.eCBT_HW_KIA_18OPTIMA:
				pData[2] = 0x3B;
				break;
			case AutoCanBusType.eCBT_HW_KIA_22STARIA:
				pData[2] = 0x3C;
				break;
			case AutoCanBusType.eCBT_HW_KIA_15SONATA_MID:
				pData[2] = 0x3D;
				break;
			case AutoCanBusType.eCBT_HW_KIA_15SONATA_HIGH:
				pData[2] = 0x3E;
				break;
			case AutoCanBusType.eCBT_HW_KIA_11_13_Veloster:
				pData[2] = 0x3F;
				break;
			case AutoCanBusType.eCBT_HW_KIA_15_20_Carnival:
				pData[2] = 0x40;
				break;
			case AutoCanBusType.eCBT_HW_KIA_21_22_Elantra:
				pData[2] = 0x41;
				break;
			case AutoCanBusType.eCBT_HW_KIA_20NIRO:
				pData[2] = 0x42;
				break;
			case AutoCanBusType.eCBT_HW_KIA_12_15K9:
				pData[2] = 0x43;
				break;
			case AutoCanBusType.eCBT_HW_KIA_18_21Lafesta:
				pData[2] = 0x44;
				break;
			case AutoCanBusType.eCBT_HW_KIA_17_SONATA9:
				pData[2] = 0x45;
				break;
			case AutoCanBusType.eCBT_HW_SSANGYONG_11_13Korando:
				pData[2] = (byte) 0x80;
				break;
		}
		sendCmdToCan(pData, pData.length);
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	private void readAngleInfo(byte[] pData){
		int eps = 0;
		int direction = 0;
		eps = Util.get2byteToInt(pData[8], pData[9]);
		if (Util.getData(pData[8], 7) == 0) {//正数右转
			direction = -1;
			eps = eps / 10;
		} else {//负数左转
			direction = 1;
			eps = (65536 - eps)/10;
		}
		if(eps > 54) {
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
    	switch (v.getId()){
			case R.id.air_set_air_off_on:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x01,0x01);
				}else {
					SendAirCMD(0x01,0x00);
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x02,0x01);
				}else {
					SendAirCMD(0x02,0x00);
				}
				break;
			case R.id.air_set_sync:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x03,0x01);
				}else {
					SendAirCMD(0x03,0x00);
				}
				break;
			case R.id.air_set_auto:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x04,0x01);
				}else {
					SendAirCMD(0x04,0x00);
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x05,0x01);
				}else {
					SendAirCMD(0x05,0x00);
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x06,0x01);
				}else {
					SendAirCMD(0x06,0x00);
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x07,0x01);
				}else {
					SendAirCMD(0x07,0x00);
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					if(air_obj.getWind_level() < air_obj.getWindLevMax()){
						SendAirCMD(0x0B,0x01);
					}
				}else {
					SendAirCMD(0x0B,0x00);
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					if(air_obj.getWind_level() > 0){
						SendAirCMD(0x0C,0x01);
					}
				}else {
					SendAirCMD(0x0C,0x00);
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x0D,0x01);
				}else {
					SendAirCMD(0x0D,0x00);
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x0E,0x01);
				}else {
					SendAirCMD(0x0E,0x00);
				}
				break;
			case R.id.air_set_right_t_add:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x0F,0x01);
				}else {
					SendAirCMD(0x0F,0x00);
				}
				break;
			case R.id.air_set_right_t_dec:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x10,0x01);
				}else {
					SendAirCMD(0x10,0x00);
				}
				break;
			case R.id.air_set_wind_palle:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x1A,0x01);
				}else {
					SendAirCMD(0x1A,0x00);
				}
				break;
			case R.id.air_set_wind_pall_down:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x1B,0x01);
				}else {
					SendAirCMD(0x1B,0x00);
				}
				break;
			case R.id.air_set_wind_up_down:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x1C,0x01);
				}else {
					SendAirCMD(0x1C,0x00);
				}
				break;
			case R.id.air_set_wind_down:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x1D,0x01);
				}else {
					SendAirCMD(0x1D,0x00);
				}
				break;
		    case R.id.air_set_left_t_add_rear:
		    case R.id.air_set_right_t_add_rear:
			    if (event.getAction()==MotionEvent.ACTION_DOWN){
				    SendAirCMD(0x20,0x01);
			    }else {
				    SendAirCMD(0x20,0x00);
			    }
				break;
		    case R.id.air_set_left_t_dec_rear:
		    case R.id.air_set_right_t_dec_rear:
			    if (event.getAction()==MotionEvent.ACTION_DOWN){
				    SendAirCMD(0x21,0x01);
			    }else {
				    SendAirCMD(0x21,0x00);
			    }
			    break;
		    case R.id.air_set_air_lock_rear:
			    if (event.getAction()==MotionEvent.ACTION_DOWN){
				    SendAirCMD(0x22,0x01);
			    }else {
				    SendAirCMD(0x22,0x00);
			    }
			    break;
		    case R.id.air_set_fan_add_rear:
			    if (event.getAction()==MotionEvent.ACTION_DOWN){
				    SendAirCMD(0x2A,0x01);
			    }else {
				    SendAirCMD(0x2A,0x00);
			    }
			    break;
		    case R.id.air_set_fan_dec_rear:
			    if (event.getAction()==MotionEvent.ACTION_DOWN){
				    SendAirCMD(0x2B,0x01);
			    }else {
				    SendAirCMD(0x2B,0x00);
			    }
			    break;
		    case R.id.air_set_wind_mode_rear:
			    if (event.getAction()==MotionEvent.ACTION_DOWN){
				    SendAirCMD(0x3E,0x01);
			    }else {
				    SendAirCMD(0x3E,0x00);
			    }
				break;
			case R.id.air_set_air_off_on_rear:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x13,0x01);
				}else {
					SendAirCMD(0x13,0x00);
				}
			    break;
			case R.id.air_set_auto_rear:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x42,0x01);
				}else {
					SendAirCMD(0x42,0x00);
				}

		}
		return super.callBackOnTouch(v, event);
	}

	void SendAirCMD(int cmd, int para){
		byte[] data = new byte[4];
		data[0] = (byte) 0x02;
		data[1] = (byte)0x3D;
		data[2] = (byte) cmd;
		data[3] = (byte) para;
		sendCmdToCan(data,data.length);
	}//

	/**
	 * 如果有差异，则需子类复写实现跳转
	 */
	@Override
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,Fragment_AirSetMondeo.class.getName());
		}
	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		super.callBackSetClickRight(iSettingItem);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_atoms_color))){
			int value = Integer.valueOf(iSettingItem.getShowValue());
			if(value < 72){
				value ++;
				iSettingItem.setShowValue(value + "");
				byte[] cmdData = new byte[6];
				cmdData[0] = 0x04;
				cmdData[1] = (byte)0x6F;
				cmdData[2] = (byte)0x11;
				cmdData[3] = (byte)value;
				cmdData[4] = (byte)0xff;
				cmdData[5] = (byte)0xff;
				sendCmdToCan(cmdData,cmdData.length);

				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData,0);
			}
		}
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Language))){
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData,0);
		}
	}

	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		super.callBackSetClickLeft(iSettingItem);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_atoms_color))){
			int value = Integer.valueOf(iSettingItem.getShowValue());
			if(value > 0){
				value --;
				iSettingItem.setShowValue(value + "");
				byte[] cmdData = new byte[6];
				cmdData[0] = 0x04;
				cmdData[1] = (byte)0x6F;
				cmdData[2] = (byte)0x11;
				cmdData[3] = (byte)value;
				cmdData[4] = (byte)0xff;
				cmdData[5] = (byte)0xff;
				sendCmdToCan(cmdData,cmdData.length);

				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData,0);
			}
		}
	}

	@Override
	public IAir getAirBean_rear(){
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
}
