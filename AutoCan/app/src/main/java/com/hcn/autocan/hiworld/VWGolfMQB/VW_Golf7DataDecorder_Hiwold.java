package com.hcn.autocan.hiworld.VWGolfMQB;



import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import com.hcn.autocan.SimpleSoft.VWGolfMQB.MixPowerFragment;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.RadarView;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarUpdateAndInit;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanWindowBase;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.VW.ItemOBDData_hiworld;
import com.hcn.autocan.hiworld.VW.OBDSomeInfo;
import com.hcn.autocan.hiworld.VW.VWInfoFragment_hiworld;
import com.hcn.autocan.hiworld.VWGolfMQB.DrivingModeInfo.callBack;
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
import com.hcn.autocan.raise.VW_MQB.ElectricManagementBaseDecoder;
import com.hcn.autocan.raise.VW_MQB.ElectricManagementFragment;
import com.hcn.autocan.raise.VW_MQB.ElectricManagementInfo;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.HCNConstants.SettingsConstant;
import com.hcn.util.LogUtil;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.common.*;


public class VW_Golf7DataDecorder_Hiwold extends ElectricManagementBaseDecoder implements callBack{

	private static final String TAG = "Golf";

	CanbusData_VWGolfMQB_Hiwold mCanbusData = null;
	CanDrivingModeSelect_Hiwold mCanDrivingModeSelect = null;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	DrivingModeInfo mDrivingModeInfo = null;
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private IAir air_obj;
	private IAir air_obj_rear;
	int[][] GolfMenuItemData = {
			{ R.drawable.can_info, R.string.app_name },
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_kmrodb, R.string.main_carinfo },
			{ R.drawable.can_air_set, R.string.main_carAir },
			{ R.drawable.can_power, R.string.main_power_1 },
			{R.drawable.can_control_n, R.string.electric_management},
	};
	int[][] GolfMenuItemData_TPMS = {
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_kmrodb, R.string.main_carinfo },
			{ R.drawable.can_air_set, R.string.main_carAir, },
			{ R.drawable.can_tpms, R.string.str_tpms_title, },
			{ R.drawable.can_power, R.string.main_power_1, },
			{R.drawable.can_control_n, R.string.electric_management},
	};
	Integer[] btnIds = {
			R.id.backcar_button1,
			R.id.backcar_button2,
			R.id.backcar_button3,
			R.id.backcar_button4,
			R.id.backcar_button5,
			R.id.backcar_button6,
			R.id.backcar_button7,
			R.id.backcar_button8,
			R.id.backcar_button9,
			R.id.backcar_button10,
			R.id.backcar_button11,
			R.id.backcar_button12,
			R.id.backcar_button13,
			R.id.backcar_button14,
	};
	BtnItem[] btnLv1Menu = {
			new BtnItem(R.id.backcar_button1, getStr(R.string.str_panorama_setting_camera_model)),
			new BtnItem(R.id.backcar_button2, getStr(R.string.str_panorama_setting_panorama_model)),
	};
	BtnItem[] btnLv2CameraModelMenu = {
			new BtnItem(R.id.backcar_button1,getStr(R.string.str_panorama_setting_wide_angle_view)),
			new BtnItem(R.id.backcar_button2,getStr(R.string.str_panorama_setting_standard_view)),
			new BtnItem(R.id.backcar_button3,getStr(R.string.str_panorama_setting_look_down_view)),
			new BtnItem(R.id.backcar_button4,getStr(R.string.str_panorama_setting_side_view)),
			new BtnItem(R.id.backcar_button15,getStr(R.string.kia_po_back)),
	};
	BtnItem[] btnLv2PanoramaModelMenu = {
			new BtnItem(R.id.backcar_button1,getStr(R.string.str_panorama_setting_panorama_single)),
			new BtnItem(R.id.backcar_button2,getStr(R.string.str_panorama_setting_radar_panorama)),
			new BtnItem(R.id.backcar_button3,getStr(R.string.str_panorama_setting_panorama_front)),
			new BtnItem(R.id.backcar_button4,getStr(R.string.str_panorama_setting_panorama_back)),
			new BtnItem(R.id.backcar_button5,getStr(R.string.str_panorama_setting_panorama_leftright)),
			new BtnItem(R.id.backcar_button6,getStr(R.string.str_panorama_setting_panorama_exit)),
			new BtnItem(R.id.backcar_button7,getStr(R.string.str_panorama_setting_panorama_radar_stop)),
			new BtnItem(R.id.backcar_button15,getStr(R.string.kia_po_back)),
	};
	BtnItem[] btnLv3MenuRadar = {
			new BtnItem(R.id.backcar_button1,getStr(R.string.str_panorama_setting_radar_3d_lookdown)),
			new BtnItem(R.id.backcar_button2,getStr(R.string.str_panorama_setting_radar_3d_look_awry)),
			new BtnItem(R.id.backcar_button3,getStr(R.string.str_panorama_setting_radar_3d_eye_level)),
			new BtnItem(R.id.backcar_button4,getStr(R.string.str_panorama_setting_radar_panorama)),
			new BtnItem(R.id.backcar_button15,getStr(R.string.kia_po_back)),
	};
	BtnItem[] btnLv3MenuFront = {
			new BtnItem(R.id.backcar_button1,getStr(R.string.str_panorama_setting_panorama_single)),
			new BtnItem(R.id.backcar_button2,getStr(R.string.str_panorama_setting_panorama_front_one)),
			new BtnItem(R.id.backcar_button3,getStr(R.string.str_panorama_setting_panorama_front_two)),
			new BtnItem(R.id.backcar_button4,getStr(R.string.str_panorama_setting_panorama_front_three)),
			new BtnItem(R.id.backcar_button15,getStr(R.string.kia_po_back)),
	};
	BtnItem[] btnLv3MenuBack = {
			new BtnItem(R.id.backcar_button1,getStr(R.string.str_panorama_setting_panorama_single)),
			new BtnItem(R.id.backcar_button2,getStr(R.string.str_panorama_setting_panorama_back_one)),
			new BtnItem(R.id.backcar_button3,getStr(R.string.str_panorama_setting_panorama_back_two)),
			new BtnItem(R.id.backcar_button4,getStr(R.string.str_panorama_setting_panorama_back_three)),
			new BtnItem(R.id.backcar_button5,getStr(R.string.str_panorama_setting_panorama_back_four)),
			new BtnItem(R.id.backcar_button15,getStr(R.string.kia_po_back)),
	};
	BtnItem[] btnLv3MenuLeftAndRight = {
			new BtnItem(R.id.backcar_button1,getStr(R.string.str_panorama_setting_panorama_single)),
			new BtnItem(R.id.backcar_button2,getStr(R.string.str_panorama_setting_panorama_left)),
			new BtnItem(R.id.backcar_button3,getStr(R.string.str_panorama_setting_panorama_right)),
			new BtnItem(R.id.backcar_button4,getStr(R.string.str_panorama_setting_panorama_left_right)),
			new BtnItem(R.id.backcar_button15,getStr(R.string.kia_po_back)),
	};

	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_ac_max,
			R.id.air_set_ac,
			R.id.air_set_back_heat,
			R.id.air_set_dual,
			R.id.air_set_dual_rear,
			R.id.air_set_auto
	};
	int [] VISIBLE_ID= {
			R.id.air_set_auto_level,
			R.id.air_set_steer,
			R.id.air_set_dual,
			R.id.air_set_rear_lock,
			R.id.air_set_ac,
			R.id.air_set_ac_max,
			R.id.air_set_back_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_right_chair_wind,
			R.id.air_set_left_chair_wind,
			R.id.air_set_sync,
			R.id.air_set_steer_heat,
			R.id.air_set_rear,
			R.id.air_set_auto_disfog,
			R.id.air_set_cycle_auto,
			R.id.air_set_g_clean
	};

	int [] AIR_INVISIBLE_ID_REAR= {
			R.id.air_set_ac_rear,
			R.id.air_set_dual_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_back_heat_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_dual,
	};
	int [] VISIBLE_ID_REAR= {
			R.id.air_set_left_heat_rear,
			R.id.air_set_right_heat_rear,
			R.id.air_set_wind_mode_rear
	};

	class BtnItem {
		public int id;
		public String name;
		public  BtnItem(int id,String name){
			this.id=id;
			this.name=name;
		}
	}
	public int mRightTemp = 0;
	public int mLeftTemp = 0;
	byte[] pDataRadio = new byte[30];
	byte[] mAirArray = new byte[20];
	byte[] mDataTemp = new byte[20];
	byte[] mDataCarInfo_1 = new byte[20];
	byte[] mDataCarInfo_2 = new byte[20];
	byte[] mDataTPMS = null;
	byte[] mDataDrving = null;

	byte[] mSendRadioInfo = null;
	private VW_GolfRadarUpdateAndInit mvGolfRadarUpdateAndInit = null;
	VWRadarOnClick mRadarOnClick = null;
	private static final int DIALOG_SHOW = 1;
	private static final int DISMISS_ICON = 2;
	private static final int TOAST_MSG = 3;
	private static final int UPDATE_RADAR_UI = 4;
	//private static final int FRESH_ANGLE=5;
	private static final int CHECK_BACKCAR_STATUS = 6;
	private static final int STOP_BACK_CAR = 7;
	private static final int UPDATE_RADAR_MINI_VIEW = 8;
	private static final int REQUEST_REAR_RADA = 9;
	private static final int SHOW_RADAR_TIGUAN = 10;
	private static final int HIDE_RADAR_TIGUAN = 11;
	private static final int START_BACK_CAR = 13;
	private static final int SHOW_LOG = 12;
	private static final int FRONT = 21;
	private static final int BACK = 22;
	private static final int LEFTORRIGHT = 23;

	private int btnlevel =1;
	private static final int BTNMENU_MAIN = 1;
	private static final int BTNMENU_PANORAMA = 2;
	private static final int BTNMENU_CAMERA = 3;
	private static final int BTNMENU_FRONT = 4;
	private static final int BTNMENU_BACK = 5;
	private static final int BTNMENU_LANDR = 6;
	private static final int BTNMENU_RADAR = 7;

	//胎压相关
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();
	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}
	public VW_Golf7DataDecorder_Hiwold(Context mContext) {
		super(mContext);
		// //
		RadarView.setIsRardar_16(true);
		air_obj=new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		air_obj.setInvisibleID_REAR(AIR_INVISIBLE_ID_REAR);
		air_obj.setVisibleID_REAR(VISIBLE_ID_REAR);
		air_obj_rear = new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		ElectricManagementInfo.tv_charge_electricity_visible = 1;
		ElectricManagementInfo.start_time_minute_step = 5;
		ElectricManagementInfo.night_charge_minute_step = 30;
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.setMisRardar_16(true);
		mvGolfRadarUpdateAndInit = new VW_GolfRadarUpdateAndInit();

		mRadarVedioView.setRadarUpdate(mvGolfRadarUpdateAndInit );
		mRadarOnClick = new VWRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mCanbusData = new CanbusData_VWGolfMQB_Hiwold();
		mCanbusData.mObdsomeInfo = new OBDSomeInfo();
		if (mDrivingModeInfo == null) {
			mDrivingModeInfo = new DrivingModeInfo();
			mDrivingModeInfo.SetCallBack(this);
		}
		mCanDrivingModeSelect = new CanDrivingModeSelect_Hiwold(
				R.layout.drive_mode_layout_hiwold, this,mServiceContext);
		if(SystemInfo.getInstance().hasAVM()){
			mRadarVedioView.SetRadarDisplay(2, true);
		}else {
			mRadarVedioView.SetRadarDisplay(0, true);
		}
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {

			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:

						Log.e(TAG, "OnTouch-ACTION_DOWN" + "-" + (mRadarVedioView.getLayout() == null));
						layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
						layout_360_ctrl.setVisibility(View.VISIBLE);
						layout_360_ctrl = null;
						ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.GONE);
						imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
						imgv.setVisibility(View.GONE);
						Log.e(TAG, "OnTouch-ACTION_DOWN2");
						//倒车界面下的按键
						switch (btnlevel){
							case BTNMENU_MAIN:
								setAllBtnGone();
								setBtnItemsVisible(btnLv1Menu,View.VISIBLE);
								break;
							case BTNMENU_CAMERA:
								setAllBtnGone();
								setBtnItemsVisible(btnLv2CameraModelMenu,View.VISIBLE);
								break;
							case BTNMENU_PANORAMA:
								setAllBtnGone();
								setBtnItemsVisible(btnLv2PanoramaModelMenu,View.VISIBLE);
								break;
							case BTNMENU_RADAR:
								setAllBtnGone();
								setBtnItemsVisible(btnLv3MenuRadar,View.VISIBLE);
								break;
							case BTNMENU_FRONT:
								setAllBtnGone();
								setBtnItemsVisible(btnLv3MenuFront,View.VISIBLE);
								break;
							case BTNMENU_BACK:
								setAllBtnGone();
								setBtnItemsVisible(btnLv3MenuBack,View.VISIBLE);
								break;
							case BTNMENU_LANDR:
								setAllBtnGone();
								setBtnItemsVisible(btnLv3MenuLeftAndRight,View.VISIBLE);
								break;
						}
						mHandler.sendEmptyMessage(UPDATE_RADAR_UI);
//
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
		mCanbusData.RefreshType = CanBaseData.CanUINoneType;
		InitSetResetSetting();
		initTpms(mContext);

	}


	private void initTpms(Context mContext) {
		front_left_tpms = new TPMS(mContext);
		front_right_tpms = new TPMS(mContext);
		rear_left_tpms = new TPMS(mContext);
		rear_right_tpms = new TPMS(mContext);
		bk_tpms = new TPMS(mContext);
	}


	ElectricManagementFragment.ElectricManagementCallBack emc =emc = new ElectricManagementFragment.ElectricManagementCallBack() {
		@Override
		public void onCallBackClick(View v) {
			sendCmdToCan(getStartTimeData(), getStartTimeData().length);
		}

		@Override
		public void onCallBackChecked(View v, boolean checked) {
			sendCmdToCan(getStartTimeData(), getStartTimeData().length);
		}
	};
	private byte[] getStartTimeData() {
		byte[] data = new byte[21];
		data[0] = (byte) 0x4E;
		data[1] = (byte) 0X15;
		data[2] = (byte) (ElectricManagementInfo.item1_is_select << 7 |
				ElectricManagementInfo.item2_is_select << 6 |
				ElectricManagementInfo.item3_is_select << 5)
		;
		//ITEM1
		data[3] = (byte) ElectricManagementInfo.item1_start_time_hour;
		data[4] = (byte) ElectricManagementInfo.item1_start_time_minute;
		data[5] = (byte) (ElectricManagementInfo.item1_is_charge << 7 |
				ElectricManagementInfo.item1_is_air_control << 6 |
				ElectricManagementInfo.item1_is_night_charge_select << 5);

		data[6] = (byte) ((ElectricManagementInfo.item1_night_start_time_hour << 7) |
				(ElectricManagementInfo.item1_night_start_time_minute == 0 ? 0 : 1));
		data[7] = (byte) ((ElectricManagementInfo.item1_night_end_time_hour << 7) |
				(ElectricManagementInfo.item1_night_end_time_minute == 0 ? 0 : 1));

		data[8] = (byte) ((ElectricManagementInfo.item1_repeat_mode<<7)
				|((ElectricManagementInfo.item1_repeat_weeks>>1)&0x7F));
		//ITEM2
		data[9] = (byte) ElectricManagementInfo.item2_start_time_hour;
		data[10] = (byte) ElectricManagementInfo.item2_start_time_minute;
		data[11] = (byte) (ElectricManagementInfo.item2_is_charge << 7 |
				ElectricManagementInfo.item2_is_air_control << 6 |
				ElectricManagementInfo.item2_is_night_charge_select << 5);

		data[12] = (byte) ((ElectricManagementInfo.item2_night_start_time_hour << 7) |
				(ElectricManagementInfo.item2_night_start_time_minute == 0 ? 0 : 1));
		data[13] = (byte) ((ElectricManagementInfo.item2_night_end_time_hour << 7) |
				(ElectricManagementInfo.item2_night_end_time_minute == 0 ? 0 : 1));

		data[14] = (byte) ((ElectricManagementInfo.item2_repeat_mode<<7)
				|((ElectricManagementInfo.item2_repeat_weeks>>1)&0x7F));
		//ITEM3
		data[15] = (byte) ElectricManagementInfo.item3_start_time_hour;
		data[16] = (byte) ElectricManagementInfo.item3_start_time_minute;
		data[17] = (byte) (ElectricManagementInfo.item3_is_charge << 7 |
				ElectricManagementInfo.item3_is_air_control << 6 |
				ElectricManagementInfo.item3_is_night_charge_select << 5);

		data[18] = (byte) ((ElectricManagementInfo.item3_night_start_time_hour << 7) |
				(ElectricManagementInfo.item3_night_start_time_minute == 0 ? 0 : 1));
		data[19] = (byte) ((ElectricManagementInfo.item3_night_end_time_hour << 7) |
				(ElectricManagementInfo.item3_night_end_time_minute == 0 ? 0 : 1));

		data[20] = (byte) ((ElectricManagementInfo.item3_repeat_mode<<7)
				|((ElectricManagementInfo.item3_repeat_weeks>>1)&0x7F));

		return data;
	}

	@Override
	public ElectricManagementFragment.ElectricManagementCallBack getElectricManagementCallBack() {
		return emc;
	}

	private void setAllBtnGone() {
		setBtnItemsVisible(btnLv2PanoramaModelMenu,View.GONE);
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		// 请求数据

	}

	@Override
	public boolean ParseData(byte[] pData, int size) {

		// TODO Auto-generated method stub
		switch (pData[1]) {
			case 0x11:
				ReadBaseInfo(pData,size);
				break;
			case 0x12: // //
				BaseCarInfo_1(pData, size);
				break;
			case 0x19: // //
				BaseCarInfo_2(pData, size);
				break;
			case 0x31:
				ReadAirInfo(pData, size);
				break;
			case 0x35:
				ReadAirInfo_2(pData,size);
				break;
			case 0x13:
				ReadCarDrivingInfo_start(pData, size);
				break;
			case 0x14:
				ReadCarDrivingInfo_long(pData, size);
				break;
			case 0x15:
				ReadCarDrivingInfo_Since_Refuelling(pData, size);
				break;
			case 0x16:
				ReadConsumerInfo(pData, size);
				break;
			case 0x1f:
				ReadCarName(pData, size);
				break;
			case 0x1E:
				ReadCarOtherInfo(pData, size);
				break;
			case 0x41:
				ReadRearFrontRadarInfo (pData, size);
				break;
			case 0x42:
				ReadLeftAndRightRadarInfo(pData, size);
				break;
			case 0x45:
				ReadSetParkingAndManoeuvringSetting(pData, size);
				break;
			case 0x46: // //
				ReadSetTyreSetting(pData, size);
				break;
			case 0x47: // //
				ReadSetDriverAssistantSetting(pData,size);
				break;
			case 0x50: // //
				readElectricManagementInfo(pData);
				break;
			case 0x67: // //
				ReadSetLightInfo(pData,size);
				break;
			case 0x68: // //
				ReadSetLightInfo1(pData,size);
				break;
			case 0x69: // //
				ReadSetMirrorsAndWipers(pData, size);
				break;
			case 0x64: // //
				ReadSetOpenAndClose(pData, size);
				break;
			case 0x76: // //
				ReadSetDispaly(pData, size);
				break;
			case (byte) 0x85: // //
				ReadSetESCSystem(pData, size);
				break;
			case (byte) 0x86: // //
				ReadDrivingModeInfo(pData, size);
				break;
			case (byte) 0x87: // //
				ReadDrivingModeInfo2(pData, size);
				break;
			case (byte) 0xC1: // //
				ReadSetUnitInfo(pData, size) ;
				break;
			case (byte) 0x48: // //
				ReadTPMSInfo(pData, size) ;
				break;
			case (byte) 0x74: // //
				ReadWaringInfo(pData, size) ;
				break;
			case (byte) 0x75: // //
				ReadStart_StopInfo(pData, size) ;
				break;
			case (byte) 0x77: // //
				ReadConunmInfo(pData, size) ;
				break;
			case (byte) 0xF0:// //
				updateVersionInfo(mCanbusData,pData, size);
				break;
			case  (byte) 0xE8:
				ReadRearCameraInfo(pData, size);
				break;
			case (byte) 0x49:
				ReadElectricSystem(pData, size);
				break;
			case 0x17:
				read0x17Data(pData, size);
				break;
			case 0x18:
				read0x18Data(pData, size);
				break;
			case (byte)0x88:
				read0x88Data(pData, size);
				break;
			case 0x1A:
				readCarInfo(pData, size);
				break;
			default:
				break;
		}

		return false;
	}

	int instantSpeed = 0;
	int avgSpeed = 0;
	int speedUnit = 0;
	//协议读取的原始档位
	int gearModeSrc=0;
	//转为标准统一的档位
	int gearModeTarget=0;

	private void readCarInfo(byte[] pData, int size) {
		if(pData!=null&pData.length<6){
			return ;
		}
		instantSpeed = Util.get2byteToInt(pData[5], pData[6]);
		instantSpeed = (int) (instantSpeed / 10f);
		Util.dealSpeed(instantSpeed,0,0);

		gearModeSrc = pData[7]&0xff;
		Log.i(TAG, "gearMode " + gearModeSrc);
		switch (gearModeSrc){
			case 0:
				gearModeTarget= SettingsConstant.GEAR_ERR;
				break;
			case 1:
				gearModeTarget=SettingsConstant.GEAR_PARK;
				break;
			case 2:
				gearModeTarget=SettingsConstant.GEAR_NEUTRAL;
				break;
			case 3:
				gearModeTarget=SettingsConstant.GEAR_REVERSE;
				break;
			case 4:
				gearModeTarget=SettingsConstant.GEAR_DRIVE;
				break;
			case 5:
				gearModeTarget=SettingsConstant.GEAR_S;
				break;
			case 6:
				gearModeTarget=SettingsConstant.GEAR_L;
				break;
			case 0x11:
				gearModeTarget=SettingsConstant.GEAR_1;
				break;
			case 0x12:
				gearModeTarget=SettingsConstant.GEAR_2;
				break;
			case 0x13:
				gearModeTarget=SettingsConstant.GEAR_3;
				break;
			case 0x14:
				gearModeTarget=SettingsConstant.GEAR_4;
				break;
			case 0x15:
				gearModeTarget=SettingsConstant.GEAR_5;
				break;
			case 0x16:
				gearModeTarget=SettingsConstant.GEAR_6;
				break;
		}
		Util.DealGearTarget(gearModeTarget);
	}

	private void readElectricManagementInfo(byte[] pData) {
//        Toast.makeText(CanApp.GetInstance().getActivity(),"readElectricInfo" ,Toast.LENGTH_SHORT).show();
		ElectricManagementInfo.item1_is_select = Util.getData(pData[2], 7);
		ElectricManagementInfo.item2_is_select = Util.getData(pData[2], 6);
		ElectricManagementInfo.item3_is_select = Util.getData(pData[2], 5);
		ElectricManagementInfo.item1_update_status = Util.getData(pData[2], 4);
		ElectricManagementInfo.item2_update_status = Util.getData(pData[2], 3);
		ElectricManagementInfo.item3_update_status = Util.getData(pData[2], 2);

		//ITEM1
		ElectricManagementInfo.item1_start_time_hour=pData[3];
		ElectricManagementInfo.item1_start_time_minute=pData[4];
		ElectricManagementInfo.item1_is_charge = Util.getData(pData[5], 7);
		ElectricManagementInfo.item1_is_air_control = Util.getData(pData[5], 6);
		ElectricManagementInfo.item1_is_night_charge_select = Util.getData(pData[5], 5);
		ElectricManagementInfo.item1_night_start_time_hour = Util.getData(pData[6], 1,7);
		ElectricManagementInfo.item1_night_start_time_minute = Util.getData(pData[6], 0) == 1 ? 30 : 0;
		ElectricManagementInfo.item1_night_end_time_hour = Util.getData(pData[7], 1,7);
		ElectricManagementInfo.item1_night_end_time_minute = Util.getData(pData[7], 0) == 1 ? 30 : 0;
		ElectricManagementInfo.item1_repeat_mode = Util.getData(pData[8], 7);
		//ElectricManagementInfo 中是按照 日六五四三二一 即1111110 的二进制表示
		ElectricManagementInfo.item1_repeat_weeks = (byte)(pData[8]<<1);
		//ITEM2
		ElectricManagementInfo.item2_start_time_hour=pData[9];
		ElectricManagementInfo.item2_start_time_minute=pData[10];
		ElectricManagementInfo.item2_is_charge = Util.getData(pData[11], 7);
		ElectricManagementInfo.item2_is_air_control = Util.getData(pData[11], 6);
		ElectricManagementInfo.item2_is_night_charge_select = Util.getData(pData[11], 5);
		ElectricManagementInfo.item2_night_start_time_hour = Util.getData(pData[12], 1,7);
		ElectricManagementInfo.item2_night_start_time_minute = Util.getData(pData[12], 0) == 1 ? 30 : 0;
		ElectricManagementInfo.item2_night_end_time_hour = Util.getData(pData[13], 1,7);
		ElectricManagementInfo.item2_night_end_time_minute = Util.getData(pData[13], 0) == 1 ? 30 : 0;
		ElectricManagementInfo.item2_repeat_mode = Util.getData(pData[14], 7);
		ElectricManagementInfo.item2_repeat_weeks = (byte)(pData[14]<<1);
		//ITEM3
		ElectricManagementInfo.item3_start_time_hour=pData[15];
		ElectricManagementInfo.item3_start_time_minute=pData[16];
		ElectricManagementInfo.item3_is_charge = Util.getData(pData[17], 7);
		ElectricManagementInfo.item3_is_air_control = Util.getData(pData[17], 6);
		ElectricManagementInfo.item3_is_night_charge_select = Util.getData(pData[17], 5);
		ElectricManagementInfo.item3_night_start_time_hour = Util.getData(pData[18], 1,7);
		ElectricManagementInfo.item3_night_start_time_minute = Util.getData(pData[18], 0) == 1 ? 30 : 0;
		ElectricManagementInfo.item3_night_end_time_hour = Util.getData(pData[19], 1,7);
		ElectricManagementInfo.item3_night_end_time_minute = Util.getData(pData[19], 0) == 1 ? 30 : 0;
		ElectricManagementInfo.item3_repeat_mode = Util.getData(pData[20], 7);
		ElectricManagementInfo.item3_repeat_weeks = (byte)(pData[20]<<1);
//
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}
	private void setStartTimeItem(int i, byte[] pData) {
		Log.e(TAG,"pData[6]-"+pData[6]);
		switch (i){
			case 1:
				ElectricManagementInfo.item1_start_time_hour= Util.getData(pData[3], 0,7);
				ElectricManagementInfo.item1_start_time_minute= Util.getData(pData[4], 0,7);
				ElectricManagementInfo.item1_repeat_mode= Util.getData(pData[5], 7);
				ElectricManagementInfo.item1_is_charge= Util.getData(pData[5], 6);
				ElectricManagementInfo.item1_is_air_control= Util.getData(pData[5], 5);
				ElectricManagementInfo.item1_is_night_charge_select= Util.getData(pData[5], 4);
				ElectricManagementInfo.item1_is_night_charge_electric= Util.getData(pData[5], 0,1);
				ElectricManagementInfo.item1_repeat_weeks= pData[6];
				ElectricManagementInfo.item1_night_start_time_hour= Util.getData(pData[7], 0,7);
				ElectricManagementInfo.item1_night_start_time_minute= Util.getData(pData[8], 0,7);
				ElectricManagementInfo.item1_night_end_time_hour= Util.getData(pData[9], 0,7);
				ElectricManagementInfo.item1_night_end_time_minute= Util.getData(pData[10], 0,7);
				ElectricManagementInfo.item1_charge_max= Util.getData(pData[11], 0,7);

				break;
			case 2:
				ElectricManagementInfo.item2_start_time_hour= Util.getData(pData[3], 0,7);
				ElectricManagementInfo.item2_start_time_minute= Util.getData(pData[4], 0,7);
				ElectricManagementInfo.item2_repeat_mode= Util.getData(pData[5], 7);
				ElectricManagementInfo.item2_is_charge= Util.getData(pData[5], 6);
				ElectricManagementInfo.item2_is_air_control= Util.getData(pData[5], 5);
				ElectricManagementInfo.item2_is_night_charge_select= Util.getData(pData[5], 4);
				ElectricManagementInfo.item2_is_night_charge_electric= Util.getData(pData[5], 0,1);
				ElectricManagementInfo.item2_repeat_weeks= pData[6];
				ElectricManagementInfo.item2_night_start_time_hour= Util.getData(pData[7], 0,7);
				ElectricManagementInfo.item2_night_start_time_minute= Util.getData(pData[8], 0,7);
				ElectricManagementInfo.item2_night_end_time_hour= Util.getData(pData[9], 0,7);
				ElectricManagementInfo.item2_night_end_time_minute= Util.getData(pData[10], 0,7);
				ElectricManagementInfo.item2_charge_max= Util.getData(pData[11], 0,7);
				break;
			case 3:
				ElectricManagementInfo.item3_start_time_hour= Util.getData(pData[3], 0,7);
				ElectricManagementInfo.item3_start_time_minute= Util.getData(pData[4], 0,7);
				ElectricManagementInfo.item3_repeat_mode= Util.getData(pData[5], 7);
				ElectricManagementInfo.item3_is_charge= Util.getData(pData[5], 6);
				ElectricManagementInfo.item3_is_air_control= Util.getData(pData[5], 5);
				ElectricManagementInfo.item3_is_night_charge_select= Util.getData(pData[5], 4);
				ElectricManagementInfo.item3_is_night_charge_electric= Util.getData(pData[5], 0,1);
				ElectricManagementInfo.item3_repeat_weeks= pData[6];
				ElectricManagementInfo.item3_night_start_time_hour= Util.getData(pData[7], 0,7);
				ElectricManagementInfo.item3_night_start_time_minute= Util.getData(pData[8], 0,7);
				ElectricManagementInfo.item3_night_end_time_hour= Util.getData(pData[9], 0,7);
				ElectricManagementInfo.item3_night_end_time_minute= Util.getData(pData[10], 0,7);
				ElectricManagementInfo.item3_charge_max= Util.getData(pData[11], 0,7);
				break;
		}
	}
	@Override
	public void HandleCanbusMessage(Message msg) {
		switch (msg.what) {
			case CHECK_BACKCAR_STATUS:
				if (mRadarView == null || mRadarVedioView == null) {
					return;
				}

				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_TIGUAN_L_360) {
					mHandler.removeMessages(CHECK_BACKCAR_STATUS);
					mHandler.sendEmptyMessageDelayed(CHECK_BACKCAR_STATUS, 200);
				}
				break;

			case START_BACK_CAR:
				Log.i(TAG, "tiguan start back car");

				break;
			case STOP_BACK_CAR:
				Log.i(TAG, "stop back car");

				break;
			case UPDATE_RADAR_UI:
				Button btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button13);
				break;
			case UPDATE_RADAR_MINI_VIEW:
				break;
			case TOAST_MSG:
				Toast.makeText(CanApp.GetInstance().getActivity(), BTinfo.mBTCALLUser + "", Toast.LENGTH_SHORT).show();
				break;
			case DIALOG_SHOW:
				break;
			case DISMISS_ICON:
				layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl = null;

				imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				camera_close = null;
				break;
			case REQUEST_REAR_RADA:
				break;
			case SHOW_LOG:
				break;

			case FRONT:
//                setFrontBtnVisable(View.VISIBLE);
//                setBackBtnVisable(View.GONE);
//                setLeftRightBtnVisable(View.GONE);
				break;
			case BACK:
//                setFrontBtnVisable(View.GONE);
//                setBackBtnVisable(View.VISIBLE);
//                setLeftRightBtnVisable(View.GONE);
				break;
			case LEFTORRIGHT:
//                setFrontBtnVisable(View.GONE);
//                setBackBtnVisable(View.GONE);
//                setLeftRightBtnVisable(View.VISIBLE);
				break;
		}

	}
	private byte[] mDataWaringInfo = null;
	private void ReadWaringInfo(byte[] pData, int size) {
		if (mDataWaringInfo == null) {
			mDataWaringInfo = new byte[19];
		}
		if (mCanbusData.m_Wariings == null) {
			mCanbusData.m_Wariings = new short[16];
		}
		boolean isChange = ! isSame(mDataWaringInfo,pData);
		mCanbusData.m_TotalWariings = Util.get1byteToShort(pData[2]);
		for (int i = 0; i < 16; i++) {
			mCanbusData.m_Wariings[i] = Util.get1byteToShort(pData[3+i]);
		}

		if (isChange) {
			mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
			NotifyUI(mCanbusData,VW_GOLF_TYPES.RefreshType_REPORTINFO);
		}
	}


	private byte[] mDataCarOtherInfo = null;
	private void ReadCarOtherInfo(byte[] data,int size){
		if (mDataCarOtherInfo == null) {
			mDataCarOtherInfo = new byte[12];
		}
		boolean isChange = ! isSame(mDataCarOtherInfo,data);
		mCanbusData.m_VolDisUnit  = (byte) data[2];
		mCanbusData.m_VolInspecTionDaysUnit = (byte) Util.getData(data[3], 6,7); ////车况检查天数标志
		mCanbusData.m_VolInspecTionDisUnit = (byte) Util.getData(data[3], 4,5); //车况检查距离标志
		mCanbusData.m_ChangeSerDayUnit =  (byte) Util.getData(data[3], 2,3);//机油更换天数标志
		mCanbusData.m_ChangeSerDisUnit = (byte) Util.getData(data[3], 0,1);//机油更换距离标志
		mCanbusData.m_VolInspecTionDays = Util.get2byteToInt(data[4], data[5]);   //// 车况检查天数
		mCanbusData.m_VolInspecDistance  = Util.get2byteToInt(data[6], data[7]) * 100; //车况检查距离
		mCanbusData.m_ChangeSerDay = Util.get2byteToInt(data[8], data[9]);//机油更换天数
		mCanbusData.m_ChangeSerDis = Util.get2byteToInt(data[10], data[11]) * 100;//机油更换距离
		if (isChange) {
			mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
			NotifyUI(mCanbusData,VW_GOLF_TYPES.RefreshType_CarNumOther);
		}
	}

	boolean isSame(byte [] data1 ,byte[] data2){
		boolean issame = true;
		//避免数组越界
		int len=data1.length>data2.length?data2.length:data1.length;
		for (int i = 0; i < len; i++) {
			if (data1[i] != data2[i]) {
				issame = false;
				data1[i] = data2[i];
			}
		}
		return issame;
	}

	private void ReadCarName(byte[] data,int size){
		String isoString = null;
		try {
			isoString = new String(data,"ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			e.printStackTrace();
		}
		isoString = isoString.substring(2, data[0]);
		if (mCanbusData.m_CarNoInfo == null || !mCanbusData.m_CarNoInfo.equals(isoString)) {
			mCanbusData.m_CarNoInfo  = isoString;
			mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
			NotifyUI(mCanbusData,VW_GOLF_TYPES.RefreshType_CarNumOther);
		}

	}

	byte[] mDataDrving2 = null;
	private void ReadDrivingModeInfo2(byte[] data,int size){
		boolean isChange = false;
		if (mDataDrving2 == null) {
			mDataDrving2 = new byte[size];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataDrving2, data);
		}
		if (!isChange) {
			return;
		}
		mDrivingModeInfo.m_bDynamicHeadlightSet_CrossCountry = (byte) Util.getData(data[4], 4,5);
		mDrivingModeInfo.m_bDrivingDeviceSet_CrossCountry = (byte) Util.getData(data[4], 2,3);
		mDrivingModeInfo.m_bACCAdaptiveCruiseSet_CrossCountry = (byte) Util.getData(data[4], 0,1);
		mDrivingModeInfo.m_bAirSet_CrossCountry = (byte) Util.getData(data[5], 7);
		mDrivingModeInfo.m_bSteeringSet_CrossCountry = (byte) Util.getData(data[5], 6);
		mDrivingModeInfo.m_bFourWheelDriveSet_CrossCountry = (byte) Util.getData(data[5], 5);
		mDrivingModeInfo.m_bDownhillAssistSysSet_CrossCountry = (byte) Util.getData(data[5], 4);
		mDrivingModeInfo.m_bRampAssistSet_CrossCountry = (byte) Util.getData(data[5], 3);
		mDrivingModeInfo.m_bParkingAssistSet_CrossCountry = (byte) Util.getData(data[5], 2);

		mDrivingModeInfo.m_bDCCSetHave = (byte) Util.getData(data[6], 7);
		mDrivingModeInfo.m_bDynamicHeadlightSetHave = (byte) Util.getData(data[6], 6);
		mDrivingModeInfo.m_bDrivingDeviceSetHave = (byte) Util.getData(data[6], 5);
		mDrivingModeInfo.m_bACCAdaptiveCruiseSetHave = (byte) Util.getData(data[6], 4);
		mDrivingModeInfo.m_bAirSetHave = (byte) Util.getData(data[6], 3);
		mDrivingModeInfo.m_bSteeringSetHave = (byte) Util.getData(data[6], 2);

		mDrivingModeInfo.m_bDynamicHeadlightSet_CrossCountryHave = (byte) Util.getData(data[7], 7);
		mDrivingModeInfo.m_bDrivingDeviceSet_CrossCountryHave = (byte) Util.getData(data[7], 6);
		mDrivingModeInfo.m_bACCAdaptiveCruiseSet_CrossCountryHave = (byte) Util.getData(data[7], 5);
		mDrivingModeInfo.m_bAirSet_CrossCountryHave = (byte) Util.getData(data[7], 4);
		mDrivingModeInfo.m_bSteeringSet_CrossCountryHave = (byte) Util.getData(data[7], 3);
		mDrivingModeInfo.m_bFourWheelDriveSet_CrossCountryHave = (byte) Util.getData(data[7], 2);
		mDrivingModeInfo.m_bDownhillAssistSysSet_CrossCountryHave = (byte) Util.getData(data[7], 1);
		mDrivingModeInfo.m_bRampAssistSet_CrossCountryHave = (byte) Util.getData(data[7], 0);
		mDrivingModeInfo.m_bParkingAssistSet_CrossCountryHave = (byte) Util.getData(data[8], 7);
		if (mCanDrivingModeSelect.getShow()) {
			mCanDrivingModeSelect.RefreshUpdata();
		}
	}

	private List<Integer> mHaveDrivingModeList = null;

	private byte[] mDataDrivingModeInfo= null;


	private void ReadDrivingModeInfo(byte[] data,int size){
		boolean isChange = false;
		if (mDataDrivingModeInfo == null) {
			mDataDrivingModeInfo = new byte[6];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataDrivingModeInfo, data);
		}
		if (!isChange) {
			return;
		}
		if (mHaveDrivingModeList == null) {
			mHaveDrivingModeList = new ArrayList<Integer>();
		}

		if (mDataDrving == null) {
			mDataDrving = new byte[6];
			mDrivingModeInfo.mIsModeChange = true;
		}
		for (int i = 0; i < mDataDrving.length; i++) {
			if(mDataDrving[i] != data[i]){
				break;
			}
			return;
		}
		if (mDataDrving[2] != data[2]) {
			mDrivingModeInfo.mIsModeChange = true;
		}

		mHaveDrivingModeList.clear();
		mDrivingModeInfo.m_bComfortMode = (byte) Util.getData(data[2], 7);
		if (mDrivingModeInfo.m_bComfortMode == 1) {
			mHaveDrivingModeList.add(DrivingModeInfo.MODE_Comfort);
		}
		mDrivingModeInfo.m_bNormalMode = (byte) Util.getData(data[2], 6);
		if (mDrivingModeInfo.m_bNormalMode == 1) {
			mHaveDrivingModeList.add(DrivingModeInfo.MODE_normal);
		}
		mDrivingModeInfo.m_bSportMode = (byte) Util.getData(data[2], 5);
		if (mDrivingModeInfo.m_bSportMode == 1) {
			mHaveDrivingModeList.add(DrivingModeInfo.MODE_Sport);
		}
		mDrivingModeInfo.m_bEcoMode = (byte) Util.getData(data[2], 4);
		if (mDrivingModeInfo.m_bEcoMode == 1) {
			mHaveDrivingModeList.add(DrivingModeInfo.MODE_Eco);
		}
		mDrivingModeInfo.m_bIndivdualMode = (byte) Util.getData(data[2], 3);
		if (mDrivingModeInfo.m_bIndivdualMode == 1) {
			mHaveDrivingModeList.add(DrivingModeInfo.MODE_Individual);
		}
		mDrivingModeInfo.m_bSnowfieldMode = (byte) Util.getData(data[2], 2);
		if (mDrivingModeInfo.m_bSnowfieldMode == 1) {
			mHaveDrivingModeList.add(DrivingModeInfo.MODE_SnowLand);
		}
		mDrivingModeInfo.m_bCrossCountryMode = (byte) Util.getData(data[2], 1);
		if (mDrivingModeInfo.m_bCrossCountryMode == 1) {
			mHaveDrivingModeList.add(DrivingModeInfo.MODE_CrossCountry);
		}
		mDrivingModeInfo.m_bCrossCountryPersonalization = (byte) Util.getData(data[2], 0);
		if (mDrivingModeInfo.m_bCrossCountryPersonalization == 1) {
			mHaveDrivingModeList.add(DrivingModeInfo.MODE_CrossCountryIndividual);
		}

		if (data[3] == (byte)0x80) {
			mDrivingModeInfo.m_bDriveMode = DrivingModeInfo.MODE_Comfort;
		}
		else if (data[3] == (byte)0x40) {
			mDrivingModeInfo.m_bDriveMode = DrivingModeInfo.MODE_normal;
		}if (data[3] == (byte)0x20) {
			mDrivingModeInfo.m_bDriveMode = DrivingModeInfo.MODE_Sport;
		}
		else if (data[3] == (byte)0x10) {
			mDrivingModeInfo.m_bDriveMode = DrivingModeInfo.MODE_Eco;
		}if (data[3] == (byte)0x08) {
			mDrivingModeInfo.m_bDriveMode = DrivingModeInfo.MODE_Individual;
		}
		else if (data[3] == (byte)0x04) {
			mDrivingModeInfo.m_bDriveMode = DrivingModeInfo.MODE_SnowLand;
		}if (data[3] == (byte)0x02) {
			mDrivingModeInfo.m_bDriveMode = DrivingModeInfo.MODE_CrossCountry;
		}
		else if (data[3] == (byte)0x01) {
			mDrivingModeInfo.m_bDriveMode = DrivingModeInfo.MODE_CrossCountryIndividual;
		}
		mDrivingModeInfo.m_bDCCSet = (byte) Util.getData(data[4], 6, 7);
		mDrivingModeInfo.m_bDynamicHeadlightSet = (byte) Util.getData(data[4], 4, 5);
		//驱动装置
		mDrivingModeInfo.m_bDrivingDeviceSet = (byte) Util.getData(data[4], 2, 3);
		mDrivingModeInfo.m_bACCAdaptiveCruiseSet = (byte) Util.getData(data[4], 0, 1);
		mDrivingModeInfo.m_bAirSet = (byte) Util.getData(data[5], 7);
		mDrivingModeInfo.m_bSteeringSet = (byte) Util.getData(data[5], 6);
		if (mCanDrivingModeSelect.getShow()) {
			mCanDrivingModeSelect.RefreshUpdata();
		}
	}

	//单位设置-距离
	ISettingItem item_Unit_Distance = null;
	//单位设置-速度
	ISettingItem item_Unit_Speed = null;
	//单位设置-温度
	ISettingItem item_Unit_Temperature = null;
	//单位设置-容积
	ISettingItem item_Unit_Volume = null;
	//单位设置-油耗
	ISettingItem item_Unit_Consurmption = null;
	//单位设置-轮胎压力
	ISettingItem item_Unit_Pressure = null;
	//单位设置-耗电量
	ISettingItem item_Unit_Eletric = null;

	ArrayList<ISettingItem> UnitList = null;
	IMenuItem Unitmenu = null;
	private byte[] mDataUnitInfo = null;

	private void ReadSetUnitInfo(byte[] data,int size){
		boolean isChange = false;
		if (mDataUnitInfo == null) {
			mDataUnitInfo = new byte[5];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataUnitInfo, data);
		}
		if (!isChange) {
			return;
		}
		//单位设置-距离里程
		if (item_Unit_Distance == null){
			item_Unit_Distance = new SettingItem();
			Object[][] nObject =
					{{R.string.mile,R.string.km , }
							, {"02CA0102","02CA0101" }};
			item_Unit_Distance.setItemDialogObject(nObject);
			item_Unit_Distance.setItemTitleRid(R.string.UnitDistance);
			item_Unit_Distance.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		item_Unit_Distance.setItemIndex(Util.getData(data[3], 7));



		item_Unit_Distance.setVisible(Util.getData(data[2], 7) == 1);
		if (UnitList == null) {
			UnitList = new ArrayList<ISettingItem>();
		}
		UnitList = addToSettingItem(UnitList, item_Unit_Distance);
		//单位设置-速度

		if (item_Unit_Speed == null){
			item_Unit_Speed = new SettingItem();
			Object[][] nObject =
					{{R.string.mph,R.string.mileHour }
							, {"02CA0202" , "02CA0201" }};
			item_Unit_Speed.setItemDialogObject(nObject);
			item_Unit_Speed.setItemTitleRid(R.string.UnitSpeed);
			item_Unit_Speed.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_Unit_Speed.setItemIndex(Util.getData(data[3], 6));
		item_Unit_Speed.setVisible(Util.getData(data[2], 6) == 1);
		UnitList = addToSettingItem(UnitList, item_Unit_Speed);
		//单位设置-温度
		if (item_Unit_Temperature == null){
			item_Unit_Temperature = new SettingItem();
			Object[][] nObject =
					{{R.string.Fahrenheit,R.string.Centigrade}
							, {"02CA0302","02CA0301"  }};
			item_Unit_Temperature.setItemDialogObject(nObject);
			item_Unit_Temperature.setItemTitleRid(R.string.UnitTemp);
			item_Unit_Temperature.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_Unit_Temperature.setItemIndex(Util.getData(data[3], 5));
		item_Unit_Temperature.setVisible(Util.getData(data[2], 5) == 1);
		UnitList = addToSettingItem(UnitList, item_Unit_Temperature);
		//单位设置-容积
		if (item_Unit_Volume == null){
			item_Unit_Volume = new SettingItem();
			Object[][] nObject =
					{{R.string.L , R.string.galUS,R.string.galUK}
							, {"02CA0401" , "02CA0402","02CA0403" }};
			item_Unit_Volume.setItemDialogObject(nObject);
			item_Unit_Volume.setItemTitleRid(R.string.UnitVolm);
			item_Unit_Volume.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_Unit_Volume.setItemIndex(Util.getData(data[3],3,4));
		item_Unit_Volume.setVisible(Util.getData(data[2], 4) == 1);
		UnitList = addToSettingItem(UnitList, item_Unit_Volume);
		//单位设置-油耗
		if (item_Unit_Consurmption == null){
			item_Unit_Consurmption = new SettingItem();
			Object[][] nObject =
					{{R.string.L100km , R.string.kmL,R.string.mpgUS,R.string.mpgUK}
							, {"02CA0501" , "02CA0502" ,"02CA0503" , "02CA0504" }};
			item_Unit_Consurmption.setItemDialogObject(nObject);
			item_Unit_Consurmption.setItemTitleRid(R.string.UnitConsum);
			item_Unit_Consurmption.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_Unit_Consurmption.setItemIndex(Util.getData(data[3],1,2));
		item_Unit_Consurmption.setVisible(Util.getData(data[2], 3) == 1);
		UnitList = addToSettingItem(UnitList, item_Unit_Consurmption);
		//单位设置-轮胎压力
		if (item_Unit_Pressure == null){
			item_Unit_Pressure = new SettingItem();
			Object[][] nObject =
					{{R.string.kPa , R.string.bar,R.string.psi}
							, {"02CA0601" , "02CA0602" ,"02CA0603"  }};
			item_Unit_Pressure.setItemDialogObject(nObject);
			item_Unit_Pressure.setItemTitleRid(R.string.UnitPress);
			item_Unit_Pressure.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_Unit_Pressure.setItemIndex(Util.getData(data[4],6,7));
		item_Unit_Pressure.setVisible(Util.getData(data[2], 2) == 1);
		UnitList = addToSettingItem(UnitList, item_Unit_Pressure);
		//
		//单位设置-耗电量
		if (item_Unit_Eletric == null){
			item_Unit_Eletric = new SettingItem();
			Object[][] nObject =
					{{R.string.UnitEletric_0, R.string.UnitEletric_1}
							, {"02CA0701" , "02CA0702"}};
			item_Unit_Eletric.setItemDialogObject(nObject);
			item_Unit_Eletric.setItemTitleRid(R.string.UnitEletric);
			item_Unit_Eletric.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_Unit_Eletric.setItemIndex(Util.getData(data[3], 0));
		item_Unit_Eletric.setVisible(Util.getData(data[2], 1) == 1);
		UnitList = addToSettingItem(UnitList, item_Unit_Eletric);
		if (Unitmenu == null) {
			Unitmenu = new MenuItem();
		}
		Unitmenu.setMenuTitle(getStr(R.string.Doblo_Unit));
		Unitmenu.setSettingItem(UnitList);
		allMenu = addToMenu(allMenu, Unitmenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}


	//语言设置
	ISettingItem item_language  = null;
	ArrayList<ISettingItem> languageList = null;
	IMenuItem languagemenu = null;


	private void initSetLanguage(){
		if (item_language == null){
			item_language = new SettingItem();
			Object[][] nObject =
					{{R.string.hw_gm_private_lang_eng , R.string.hw_gm_private_lang_ch}
							, {"029A0101" , "029A0102" }};
			item_language.setItemDialogObject(nObject);


			item_language.setItemTitleRid(R.string.CarLanguage);
			item_language.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_language.setItemIndex(0);

		if (languageList == null) {
			languageList = new ArrayList<ISettingItem>();
		}
		languageList = addToSettingItem(languageList, item_language);

		if (languagemenu == null) {
			languagemenu = new MenuItem();
		}
		languagemenu.setMenuTitle(getStr(R.string.CarLanguage));
		languagemenu.setSettingItem(languageList);
		allMenu = addToMenu(allMenu, languagemenu);
	}


	//ESC运动模式
	ISettingItem item_esc_ESCSystem  = null;
	ArrayList<ISettingItem> escList = null;
	IMenuItem escmenu = null;

	private byte[] mDataESCSystem = null;
	private void ReadSetESCSystem(byte[] data,int size){
		boolean isChange = false;
		if (mDataESCSystem == null) {
			mDataESCSystem = new byte[4];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataESCSystem, data);
		}
		if (!isChange) {
			return;
		}
		if (item_esc_ESCSystem == null){
			item_esc_ESCSystem = new SettingItem();
			if (AutoCanBusType.eCBT_VWGolf_superb_Hiwold == CanApp.getCanBusType()) {
				Object[][] nObject  =
						{{R.string.asroff , R.string.Activation}
								, {"028A0300" , "028A0301" }};
				item_esc_ESCSystem.setItemDialogObject(nObject);
			}
			else {
				Object[][] nObject =
						{{R.string.asroff , R.string.Activation ,R.string.Movement_pattern}
								, {"028A0300" , "028A0301" , "028A0302"}};
				item_esc_ESCSystem.setItemDialogObject(nObject);
			}
			item_esc_ESCSystem.setItemTitleRid(R.string.ESCSystem);
			item_esc_ESCSystem.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_esc_ESCSystem.setItemIndex(Util.getData(data[3], 5,6));
		item_esc_ESCSystem.setVisible(Util.getData(data[2], 5) == 1);
		if (escList == null) {
			escList = new ArrayList<ISettingItem>();
		}
		escList = addToSettingItem(escList, item_esc_ESCSystem);

		if (escmenu == null) {
			escmenu = new MenuItem();
		}
		escmenu.setMenuTitle(getStr(R.string.ESCSystem));
		escmenu.setSettingItem(escList);
		allMenu = addToMenu(allMenu, escmenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	//电动选项信息设置
	ISettingItem item_max_current  = null;
	ISettingItem item_inner_temp = null;
	ISettingItem item_air_battery = null;
	ISettingItem item_battery_line = null;
	ArrayList<ISettingItem> electricList = null;
	IMenuItem electricmenu = null;
	int inner_temp = 0xFE;
	int battery_line = 0;

	private byte[] mElectricSystem = null;
	private void ReadElectricSystem(byte[] data,int size){
		boolean isChange = false;
		if (mElectricSystem == null) {
			mElectricSystem = new byte[11];
			isChange = true;
		}
		else {
			isChange = !isSame(mElectricSystem, data);
		}
		if (!isChange) {
			return;
		}
		//最大电流
		if (item_max_current == null){
			item_max_current = new SettingItem();
			Object[][] nObject =
					{{R.string._5A , R.string._10A, R.string._13A, R.string.max} ,
							{"024D0105" , "024D010A", "024D010D" , "024D01FF" }};
			item_max_current.setItemDialogObject(nObject);

			item_max_current.setItemTitleRid(R.string.max_current);
			item_max_current.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		if(data[3] == 5){
			item_max_current.setItemIndex(0);
		}else if(data[3] == 10){
			item_max_current.setItemIndex(1);
		}else if(data[3] == 13){
			item_max_current.setItemIndex(2);
		}else{
			item_max_current.setItemIndex(3);
		}
		item_max_current.setVisible(Util.getData(data[2], 7) == 1);
		//车内温度
		inner_temp = data[4]&0xFF;
		if (item_inner_temp == null){
			item_inner_temp = new SettingItem();
			item_inner_temp.setItemTitleRid(R.string.innerTemp);
			item_inner_temp.setItemTitle(getStr(R.string.innerTemp));
			item_inner_temp.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		}
		if(inner_temp == 0xFE) {
			item_inner_temp.setShowValue("Low");
		} else if(inner_temp == 0xFF) {
			item_inner_temp.setShowValue("High");
		} else {
			item_inner_temp.setShowValue((inner_temp * 0.5f) + "DegC");
		}
		item_inner_temp.setVisible(Util.getData(data[2], 6) == 1);
		//空调使用徐电池供电
		if (item_air_battery == null){
			item_air_battery = new SettingItem();
			Object[][] nObject =
					{{R.string.HDF1_OFF, R.string.HDF1_ON}
							, {"024D0300" , "024D0301"}};
			item_air_battery.setItemDialogObject(nObject);
			item_air_battery.setItemTitleRid(R.string.air_battery_support);
			item_air_battery.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		item_air_battery.setItemIndex(data[5]);
		item_air_battery.setVisible(Util.getData(data[2], 5) == 1);
		//蓄电池充电下限
		battery_line = data[6];
		if (item_battery_line == null){
			item_battery_line = new SettingItem();
			item_battery_line.setItemTitleRid(R.string.battery_min_line);
			item_battery_line.setItemTitle(getStr(R.string.battery_min_line));
			item_battery_line.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		}
		item_battery_line.setShowValue(battery_line+"0%");
		item_battery_line.setVisible(Util.getData(data[2], 4) == 1);
		//
		if (electricList == null) {
			electricList = new ArrayList<ISettingItem>();
		}
		electricList = addToSettingItem(electricList, item_max_current);
		electricList = addToSettingItem(electricList, item_inner_temp);
		electricList = addToSettingItem(electricList, item_air_battery);
		electricList = addToSettingItem(electricList, item_battery_line);

		if (electricmenu == null) {
			electricmenu = new MenuItem();
		}
		electricmenu.setMenuTitle(getStr(R.string.ElectricSetting));
		electricmenu.setSettingItem(electricList);
		allMenu = addToMenu(allMenu, electricmenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}
	//

	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		byte[] cmdArr = new byte[4];
		cmdArr[0]=0x02;
		cmdArr[1]=0x4D;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.innerTemp))) {
			if(inner_temp >=32 && inner_temp <= 59){
				inner_temp = inner_temp -1;
				if(inner_temp < 32) {
					inner_temp = 0xFE;
				}
				if(inner_temp > 59) {
					inner_temp = 0xFF;
				}
			}
			if(inner_temp == 0xFE) {
				item_inner_temp.setShowValue("Low");
			} else if(inner_temp == 0xFF) {
				item_inner_temp.setShowValue("High");
			} else {
				item_inner_temp.setShowValue((inner_temp * 0.5f) + "DegC");
			}
			cmdArr[2]=0x02;
			cmdArr[3]=(byte)inner_temp;
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.battery_min_line))){
			if(battery_line >0 && battery_line <= 10){
				battery_line -= 1;
			}
			cmdArr[2]=0x04;
			cmdArr[3]=(byte)battery_line;
			item_battery_line.setShowValue(battery_line+"0%");
		}
		sendCmdToCan(cmdArr, cmdArr.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	};

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		byte[] cmdArr = new byte[4];
		cmdArr[0]=0x02;
		cmdArr[1]=0x4D;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.innerTemp))) {
			if(inner_temp >=32 && inner_temp <= 59){
				inner_temp = inner_temp + 1;
				if(inner_temp < 32) {
					inner_temp = 0xFE;
				}
				if(inner_temp > 59) {
					inner_temp = 0xFF;
				}
			}
			if(inner_temp == 0xFE) {
				item_inner_temp.setShowValue("Low");
			} else if(inner_temp == 0xFF) {
				item_inner_temp.setShowValue("High");
			} else {
				item_inner_temp.setShowValue((inner_temp * 0.5f) + "DegC");
			}
			cmdArr[2]=0x02;
			cmdArr[3]=(byte)inner_temp;
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.battery_min_line))){
			if(battery_line >=0 && battery_line < 10){
				battery_line += 1;
			}
			cmdArr[2]=0x04;
			cmdArr[3]=(byte)battery_line;
			item_battery_line.setShowValue(battery_line+"0%");
		}
		sendCmdToCan(cmdArr, cmdArr.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	};


	//当前消耗
	ISettingItem item_dispaly_CurConsumption  = null;
	//平均消耗
	ISettingItem item_dispaly_AveConsumption  = null;
	//舒适性用电器消耗
	ISettingItem item_dispaly_ConvenienceConsumer  = null;
	//经济运行提示
	ISettingItem item_dispaly_EcoTips  = null;
	//行驶时间
	ISettingItem item_dispaly_TravellingTime  = null;
	//行驶里程
	ISettingItem item_dispaly_DistanceTravelled  = null;
	//平均车速
	ISettingItem item_dispaly_AveSpeed  = null;
	//数字式车速显示
	ISettingItem item_dispaly_DigitalSpeedDisplay  = null;
	//车速报警
	ISettingItem item_dispaly_SpeedWarning  = null;
	//机油温度
	ISettingItem item_dispaly_OilTemperature  = null;

	//复位自启动起的行驶数据
	ISettingItem item_dispaly_resetSince  = null;
	//复位累计的行驶数据
	ISettingItem item_dispaly_reseLong  = null;
	ArrayList<ISettingItem> dispalyList = null;
	IMenuItem dispalymenu = null;
	private byte[] mDataDispaly = null;
	private void ReadSetDispaly(byte[] data,int size){

		boolean isChange = false;
		if (mDataDispaly == null) {
			mDataDispaly = new byte[6];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataDispaly, data);
		}
		if (!isChange) {
			return;
		}
		//当前消耗
		if (item_dispaly_CurConsumption == null){
			item_dispaly_CurConsumption = new SettingItem();
			Object[][] nobject =
					{{R.string.close, R.string.open   }
							, {"027B0100" , "027B0101" }};
			item_dispaly_CurConsumption.setItemDialogObject(nobject);
			item_dispaly_CurConsumption.setItemTitleRid(R.string.CurConsum);
			item_dispaly_CurConsumption.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_dispaly_CurConsumption.setItemIndex(Util.getData(data[4], 7));
		item_dispaly_CurConsumption.setVisible(Util.getData(data[2], 7) == 1);
		if (dispalyList == null) {
			dispalyList = new ArrayList<ISettingItem>();
		}
		dispalyList = addToSettingItem(dispalyList, item_dispaly_CurConsumption);
		//平均消耗
		if (item_dispaly_AveConsumption == null){
			item_dispaly_AveConsumption = new SettingItem();
			Object[][] nobject =
					{{R.string.close, R.string.open   }
							, {"027B0200" , "027B0201" }};
			item_dispaly_AveConsumption.setItemDialogObject(nobject);
			item_dispaly_AveConsumption.setItemTitleRid(R.string.AverConsum);
			item_dispaly_AveConsumption.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_dispaly_AveConsumption.setItemIndex(Util.getData(data[4], 6));
		item_dispaly_AveConsumption.setVisible(Util.getData(data[2], 6) == 1);
		dispalyList = addToSettingItem(dispalyList, item_dispaly_AveConsumption);

		//舒适性用电器消耗
		if (item_dispaly_ConvenienceConsumer == null){
			item_dispaly_ConvenienceConsumer = new SettingItem();
			Object[][] nobject =
					{{R.string.close, R.string.open   }
							, {"027B0300" , "027B0301" }};
			item_dispaly_ConvenienceConsumer.setItemDialogObject(nobject);
			item_dispaly_ConvenienceConsumer.setItemTitleRid(R.string.CovenienceConsum);
			item_dispaly_ConvenienceConsumer.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_dispaly_ConvenienceConsumer.setItemIndex(Util.getData(data[4], 5));
		item_dispaly_ConvenienceConsumer.setVisible(Util.getData(data[2], 5) == 1);
		dispalyList = addToSettingItem(dispalyList, item_dispaly_ConvenienceConsumer);
		//经济运行提示
		if (item_dispaly_EcoTips == null){
			item_dispaly_EcoTips = new SettingItem();
			Object[][] nobject =
					{{R.string.close, R.string.open   }
							, {"027B0400" , "027B0401" }};
			item_dispaly_EcoTips.setItemDialogObject(nobject);
			item_dispaly_EcoTips.setItemTitleRid(R.string.EcoTips);
			item_dispaly_EcoTips.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_dispaly_EcoTips.setItemIndex(Util.getData(data[4], 4));
		item_dispaly_EcoTips.setVisible(Util.getData(data[2], 4) == 1);
		dispalyList = addToSettingItem(dispalyList, item_dispaly_EcoTips);
		//行驶时间
		if (item_dispaly_TravellingTime == null){
			item_dispaly_TravellingTime = new SettingItem();
			Object[][] nobject =
					{{R.string.close, R.string.open   }
							, {"027B0500" , "027B0501" }};
			item_dispaly_TravellingTime.setItemDialogObject(nobject);
			item_dispaly_TravellingTime.setItemTitleRid(R.string.TravelTime);
			item_dispaly_TravellingTime.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_dispaly_TravellingTime.setItemIndex(Util.getData(data[4], 3));
		item_dispaly_TravellingTime.setVisible(Util.getData(data[2], 3) == 1);
		dispalyList = addToSettingItem(dispalyList, item_dispaly_TravellingTime);
		//行驶里程
		if (item_dispaly_DistanceTravelled == null){
			item_dispaly_DistanceTravelled = new SettingItem();
			Object[][] nobject =
					{{R.string.close, R.string.open   }
							, {"027B0600" , "027B0601" }};
			item_dispaly_DistanceTravelled.setItemDialogObject(nobject);
			item_dispaly_DistanceTravelled.setItemTitleRid(R.string.Distance);
			item_dispaly_DistanceTravelled.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_dispaly_DistanceTravelled.setItemIndex(Util.getData(data[4], 2));
		item_dispaly_DistanceTravelled.setVisible(Util.getData(data[2], 2) == 1);
		dispalyList = addToSettingItem(dispalyList, item_dispaly_DistanceTravelled);
		//平均车速
		if (item_dispaly_AveSpeed == null){
			item_dispaly_AveSpeed = new SettingItem();
			Object[][] nobject =
					{{R.string.close, R.string.open   }
							, {"027B0700" , "027B0701" }};
			item_dispaly_AveSpeed.setItemDialogObject(nobject);
			item_dispaly_AveSpeed.setItemTitleRid(R.string.AverSpeed);
			item_dispaly_AveSpeed.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_dispaly_AveSpeed.setItemIndex(Util.getData(data[4], 1));
		item_dispaly_AveSpeed.setVisible(Util.getData(data[2], 1) == 1);
		dispalyList = addToSettingItem(dispalyList, item_dispaly_AveSpeed);
		//数字式车速显示
		if (item_dispaly_DigitalSpeedDisplay == null){
			item_dispaly_DigitalSpeedDisplay = new SettingItem();
			Object[][] nobject =
					{{R.string.close, R.string.open   }
							, {"027B0800" , "027B0801" }};
			item_dispaly_DigitalSpeedDisplay.setItemDialogObject(nobject);
			item_dispaly_DigitalSpeedDisplay.setItemTitleRid(R.string.DigSpeedDisPlay);
			item_dispaly_DigitalSpeedDisplay.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_dispaly_DigitalSpeedDisplay.setItemIndex(Util.getData(data[4], 0));
		item_dispaly_DigitalSpeedDisplay.setVisible(Util.getData(data[2], 0) == 1);
		dispalyList = addToSettingItem(dispalyList, item_dispaly_DigitalSpeedDisplay);
		//车速报警

		if (item_dispaly_SpeedWarning == null){
			item_dispaly_SpeedWarning = new SettingItem();
			Object[][] nobject =
					{{R.string.close, R.string.open   }
							, {"027B0900" , "027B0901" }};
			item_dispaly_SpeedWarning.setItemDialogObject(nobject);
			item_dispaly_SpeedWarning.setItemTitleRid(R.string.SpeedWarningDisplay);
			item_dispaly_SpeedWarning.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_dispaly_SpeedWarning.setItemIndex(Util.getData(data[5], 7));
		item_dispaly_SpeedWarning.setVisible(Util.getData(data[3], 7) == 1);
		dispalyList = addToSettingItem(dispalyList, item_dispaly_SpeedWarning);
		//机油温度

		if (item_dispaly_OilTemperature == null){
			item_dispaly_OilTemperature = new SettingItem();
			Object[][] nobject =
					{{R.string.close, R.string.open   }
							, {"027B0A00" , "027B0A01" }};
			item_dispaly_OilTemperature.setItemDialogObject(nobject);
			item_dispaly_OilTemperature.setItemTitleRid(R.string.OilTempeture);
			item_dispaly_OilTemperature.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_dispaly_OilTemperature.setItemIndex(Util.getData(data[5], 6));
		item_dispaly_OilTemperature.setVisible(Util.getData(data[3], 6) == 1);
		dispalyList = addToSettingItem(dispalyList, item_dispaly_OilTemperature);

		//复位自启动起的行驶数据
		if (item_dispaly_resetSince == null){
			item_dispaly_resetSince = new SettingItem();
			Object[][] nobject =
					{{0   }
							, {"027B0B00"}};
			item_dispaly_resetSince.setItemDialogObject(nobject);
			item_dispaly_resetSince.setItemTitleRid(R.string.ResetSincetartdrivingData);
			item_dispaly_resetSince.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		}
		dispalyList = addToSettingItem(dispalyList, item_dispaly_resetSince);
		//复位累计的行驶数据
		if (item_dispaly_reseLong == null){
			item_dispaly_reseLong = new SettingItem();
			Object[][] nobject =
					{{0   }
							, {"027B0C00"}};
			item_dispaly_reseLong.setItemDialogObject(nobject);
			item_dispaly_reseLong.setItemTitleRid(R.string.ResetSinceLongtermdrivingdata);
			item_dispaly_reseLong.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		}
		dispalyList = addToSettingItem(dispalyList, item_dispaly_reseLong);

		if (dispalymenu == null) {
			dispalymenu = new MenuItem();
		}
		dispalymenu.setMenuTitle(getStr(R.string.MultifunctionalDisplay));
		dispalymenu.setSettingItem(dispalyList);
		allMenu = addToMenu(allMenu, dispalymenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	//便捷开启
	ISettingItem item_open_ConvenienceOpen  = null;
	//车门解锁
	ISettingItem item_open_DoorUnlock  = null;
	//自动上锁
	ISettingItem item_open_AutoLock  = null;
	//座椅遥控钥匙记忆匹配
	ISettingItem item_open_SeatKeyMemoryMatching  = null;
	//感应式行李箱盖
	ISettingItem item_open_Inductive = null;
	//门锁控制声音确认
	ISettingItem item_open_door_voice= null;
	//Active(激活)
	ISettingItem item_active = null;
	//接近解锁
	ISettingItem item_unlock_approaching = null;
	ArrayList<ISettingItem> openList = null;
	IMenuItem openmenu = null;

	private byte[] mDataOpenAndClose = null;
	private void ReadSetOpenAndClose(byte[] data,int size){
		//便捷开启
		boolean isChange = false;
		if (mDataOpenAndClose == null) {
			mDataOpenAndClose = new byte[6];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataOpenAndClose, data);
		}
		if (!isChange) {
			return;
		}
		if (item_open_ConvenienceOpen == null){
			item_open_ConvenienceOpen = new SettingItem();
			Object[][] nobject =
					{{R.string.AllWindows , R.string.DriverSideWindow, R.string.close  }
							, {"026F0100" , "026F0101","026F0102"}};
			item_open_ConvenienceOpen.setItemDialogObject(nobject);
			item_open_ConvenienceOpen.setItemTitleRid(R.string.ConvOpen);
			item_open_ConvenienceOpen.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_ConvenienceOpen.setItemIndex(Util.getData(data[4], 6,7));
		item_open_ConvenienceOpen.setVisible(Util.getData(data[2], 7) == 1);
		if (openList == null) {
			openList = new ArrayList<ISettingItem>();
		}
		openList = addToSettingItem(openList, item_open_ConvenienceOpen);

		//车门解锁;
		if (item_open_DoorUnlock == null){
			item_open_DoorUnlock = new SettingItem();
			Object[][] nobject =
					{{R.string.AllDoor , R.string.OneDoor, R.string.VehicleSide  }
							, {"026F0200" , "026F0201","026F0202"}};
			item_open_DoorUnlock.setItemDialogObject(nobject);
			item_open_DoorUnlock.setItemTitleRid(R.string.DoorUnlock);
			item_open_DoorUnlock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_DoorUnlock.setItemIndex(Util.getData(data[5], 6,7));
		item_open_DoorUnlock.setVisible(Util.getData(data[3], 7) == 1);

		openList = addToSettingItem(openList, item_open_DoorUnlock);
		//自动上锁
		if (item_open_AutoLock == null){
			item_open_AutoLock = new SettingItem();
			Object[][] nobject =
					{{R.string.close , R.string.open,   }
							, {"026F0300" , "026F0301"}};
			item_open_AutoLock.setItemDialogObject(nobject);
			item_open_AutoLock.setItemTitleRid(R.string.AutoLock);
			item_open_AutoLock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_AutoLock.setItemIndex(Util.getData(data[5], 5));
		item_open_AutoLock.setVisible(Util.getData(data[3], 6) == 1);

		openList = addToSettingItem(openList, item_open_AutoLock);
		//座椅遥控钥匙记忆匹配
		if (item_open_SeatKeyMemoryMatching == null){
			item_open_SeatKeyMemoryMatching = new SettingItem();
			Object[][] nobject =
					{{R.string.close , R.string.open,   }
							, {"026F0400" , "026F0401"}};
			item_open_SeatKeyMemoryMatching.setItemDialogObject(nobject);
			item_open_SeatKeyMemoryMatching.setItemTitleRid(R.string.SeatKeyMatching);
			item_open_SeatKeyMemoryMatching.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_SeatKeyMemoryMatching.setItemIndex(Util.getData(data[5], 4));
		item_open_SeatKeyMemoryMatching.setVisible(Util.getData(data[3], 5) == 1);

		openList = addToSettingItem(openList, item_open_SeatKeyMemoryMatching);
		//感应式行李箱盖
		if (item_open_Inductive == null){
			item_open_Inductive = new SettingItem();
			Object[][] nobject =
					{{R.string.close , R.string.open,   }
							, {"026F0500" , "026F0501"}};
			item_open_Inductive.setItemDialogObject(nobject);
			item_open_Inductive.setItemTitleRid(R.string.InductiveTrunk);
			item_open_Inductive.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_Inductive.setItemIndex(Util.getData(data[5], 3));
		item_open_Inductive.setVisible(Util.getData(data[3], 4) == 1);

		openList = addToSettingItem(openList, item_open_Inductive);
		//门锁声音确认
		if (item_open_door_voice == null){
			item_open_door_voice = new SettingItem();
			Object[][] nobject =
					{{R.string.close , R.string.open,   }
							, {"026F0600" , "026F0601"}};
			item_open_door_voice.setItemDialogObject(nobject);
			item_open_door_voice.setItemTitleRid(R.string.golf_door_voice);
			item_open_door_voice.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_door_voice.setItemIndex(Util.getData(data[5], 2));
		item_open_door_voice.setVisible(Util.getData(data[3], 3) == 1);
		openList = addToSettingItem(openList, item_open_door_voice);

		//激活
		if (item_active == null){
			item_active = new SettingItem();
			Object[][] nobject =
					{{R.string.close , R.string.open,   }
							, {"026F0700" , "026F0701"}};
			item_active.setItemDialogObject(nobject);
			item_active.setItemTitleRid(R.string.dvr_activated);
			item_active.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_active.setItemIndex(Util.getData(data[4], 5));
		item_active.setVisible(true);
		openList = addToSettingItem(openList, item_active);

		//靠近解锁
		if (item_unlock_approaching == null){
			item_unlock_approaching = new SettingItem();
			Object[][] nobject =
					{{R.string.close , R.string.open,   }
							, {"026F0800" , "026F0801"}};
			item_unlock_approaching.setItemDialogObject(nobject);
			item_unlock_approaching.setItemTitleRid(R.string.str_approach_unlocking);
			item_unlock_approaching.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_unlock_approaching.setItemIndex(Util.getData(data[4], 5));
		item_unlock_approaching.setVisible(Util.getData(data[2], 6) == 1);
		openList = addToSettingItem(openList, item_unlock_approaching);


		if (openmenu == null) {
			openmenu = new MenuItem();
		}
		openmenu.setMenuTitle(getStr(R.string.openAndClose));
		openmenu.setSettingItem(openList);
		allMenu = addToMenu(allMenu, openmenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}
	//同步调节
	ISettingItem item_mirrors_SyncAdjustment  = null;
	//倒车时后视镜下转
	ISettingItem item_mirrors_LowerWhileReversing  = null;
	//驻车时后视镜内折
	ISettingItem item_mirrors_FoldInWhenParked  = null;
	//雨天自动刮水
	ISettingItem item_mirrors_AutoWipingInrain  = null;
	//倒车时后窗玻璃刮水
	ISettingItem item_mirrors_RearWindowWiping= null;
	//雨刮维护位置
	ISettingItem item_wipers_position = null;
	ArrayList<ISettingItem> mirrorsList = null;
	IMenuItem mirrorsmenu = null;

	private byte[] mDataMirrorsAndWipers = null;
	private void ReadSetMirrorsAndWipers(byte[] data,int size){
		boolean isChange = false;
		if (mDataMirrorsAndWipers == null) {
			mDataMirrorsAndWipers = new byte[6];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataMirrorsAndWipers, data);
		}
		if (!isChange) {
			return;
		}
		//同步调节
		if (item_mirrors_SyncAdjustment == null){
			item_mirrors_SyncAdjustment = new SettingItem();
			Object[][] mirrors_SyncAdjustment =
					{{R.string.close , R.string.open }
							, {"026E0100" , "026E0101"}};
			item_mirrors_SyncAdjustment.setItemDialogObject(mirrors_SyncAdjustment);
			item_mirrors_SyncAdjustment.setItemTitleRid(R.string.SynAdjust);
			item_mirrors_SyncAdjustment.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_mirrors_SyncAdjustment.setItemIndex(Util.getData(data[4], 7));
		item_mirrors_SyncAdjustment.setVisible(Util.getData(data[2], 7) == 1);
		if (mirrorsList == null) {
			mirrorsList = new ArrayList<ISettingItem>();
		}
		mirrorsList = addToSettingItem(mirrorsList, item_mirrors_SyncAdjustment);

		//倒车时后视镜下转
		if (item_mirrors_LowerWhileReversing == null){
			item_mirrors_LowerWhileReversing = new SettingItem();
			Object[][] mirrors_SyncAdjustment =
					{{R.string.close , R.string.open }
							, {"026E0200" , "026E0201"}};
			item_mirrors_LowerWhileReversing.setItemDialogObject(mirrors_SyncAdjustment);
			item_mirrors_LowerWhileReversing.setItemTitleRid(R.string.Lowerrever);
			item_mirrors_LowerWhileReversing.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_mirrors_LowerWhileReversing.setItemIndex(Util.getData(data[4], 6));
		item_mirrors_LowerWhileReversing.setVisible(Util.getData(data[2], 6) == 1);
		mirrorsList = addToSettingItem(mirrorsList, item_mirrors_LowerWhileReversing);
		//驻车时后视镜内折
		if (item_mirrors_FoldInWhenParked == null){
			item_mirrors_FoldInWhenParked = new SettingItem();
			Object[][] nObject =
					{{R.string.close , R.string.open }
							, {"026E0300" , "026E0301"}};
			item_mirrors_FoldInWhenParked.setItemDialogObject(nObject);
			item_mirrors_FoldInWhenParked.setItemTitleRid(R.string.Incarrearviewmirrorinsidethefold);
			item_mirrors_FoldInWhenParked.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_mirrors_FoldInWhenParked.setItemIndex(Util.getData(data[4], 5));
		if (AutoCanBusType.eCBT_VWGolf_superb_Hiwold == CanApp.getCanBusType()) {
			item_mirrors_FoldInWhenParked.setVisible(true);
		}
		else {
			item_mirrors_FoldInWhenParked.setVisible(Util.getData(data[2], 5) == 1);
		}

		mirrorsList = addToSettingItem(mirrorsList, item_mirrors_FoldInWhenParked);
		//雨天自动刮水
		if (item_mirrors_AutoWipingInrain == null){
			item_mirrors_AutoWipingInrain = new SettingItem();
			Object[][] nObject =
					{{R.string.close , R.string.open }
							, {"026E0400" , "026E0401"}};
			item_mirrors_AutoWipingInrain.setItemDialogObject(nObject);
			item_mirrors_AutoWipingInrain.setItemTitleRid(R.string.AutoWiping);
			item_mirrors_AutoWipingInrain.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_mirrors_AutoWipingInrain.setItemIndex(Util.getData(data[5], 7));
		item_mirrors_AutoWipingInrain.setVisible(Util.getData(data[3], 7) == 1);
		mirrorsList = addToSettingItem(mirrorsList, item_mirrors_AutoWipingInrain);
		//倒车时后窗玻璃刮水
		if (item_mirrors_RearWindowWiping == null){
			item_mirrors_RearWindowWiping = new SettingItem();
			Object[][] nObject =
					{{R.string.close , R.string.open }
							, {"026E0500" , "026E0501"}};
			item_mirrors_RearWindowWiping.setItemDialogObject(nObject);
			item_mirrors_RearWindowWiping.setItemTitleRid(R.string.RearWindowWip);
			item_mirrors_RearWindowWiping.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_mirrors_RearWindowWiping.setItemIndex(Util.getData(data[5], 6));
		item_mirrors_RearWindowWiping.setVisible(Util.getData(data[3], 6) == 1);
		mirrorsList = addToSettingItem(mirrorsList, item_mirrors_RearWindowWiping);

		if (item_wipers_position == null){
			item_wipers_position = new SettingItem();
			Object[][] nObject =
					{{R.string.close , R.string.open }
							, {"026E0600" , "026E0601"}};
			item_wipers_position.setItemDialogObject(nObject);
			item_wipers_position.setItemTitleRid(R.string.raise_vw_wiper_in_fix);
			item_wipers_position.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_wipers_position.setItemIndex(Util.getData(data[5], 5));
		item_wipers_position.setVisible(Util.getData(data[3], 5) == 1);
		mirrorsList = addToSettingItem(mirrorsList, item_wipers_position);

		if (mirrorsmenu == null) {
			mirrorsmenu = new MenuItem();
		}
		mirrorsmenu.setMenuTitle(getStr(R.string.mirrorsAndWipers));
		mirrorsmenu.setSettingItem(mirrorsList);
		allMenu = addToMenu(allMenu, mirrorsmenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	//动态灯光辅助
	ISettingItem item_light_DynamicLightAssist  = null;
	//动态大灯随动
	ISettingItem item_light_DynamicBendLight = null;
	//打开时间
	ISettingItem item_light_switchON = null;

	//雨天自动行车灯
	ISettingItem item_light_RainAutomaticHeadlightControl= null;
	//弯道转向灯
	ISettingItem item_light_LaneChangeFlash= null;
	//旅行模式
	ISettingItem item_light_TravelMode  = null;

	//日间行车灯
	ISettingItem item_light_DayLight = null;
	//仪表开关照明
	ISettingItem item_light_IstrumentSwitch = null;
	//车门环境照明
	ISettingItem item_light_DoorBackground = null;
	//脚步空间照明
	ISettingItem item_light_Footwell = null;
	//回家照明
	ISettingItem item_light_comingHome = null;
	//离家照明
	ISettingItem item_light_Leaving = null;

	private byte[] mDataLightInfo1 = null;
	private void ReadSetLightInfo1(byte[] data,int size){
		boolean isChange = false;
		if (mDataLightInfo1 == null) {
			mDataLightInfo1 = new byte[11];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataLightInfo1, data);
		}
		if (!isChange) {
			return;
		}
		//动态灯光辅助
		if (item_light_DynamicLightAssist == null){
			item_light_DynamicLightAssist = new SettingItem();
			Object[][] light_DynamicLightAssist =
					{{R.string.close , R.string.open }
							, {"026D0100" , "026D0101"}};
			item_light_DynamicLightAssist.setItemDialogObject(light_DynamicLightAssist);
			item_light_DynamicLightAssist.setItemTitleRid(R.string.Dynamiclightauxiliary);
			item_light_DynamicLightAssist.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_DynamicLightAssist.setItemIndex(Util.getData(data[5], 7));
		item_light_DynamicLightAssist.setVisible(Util.getData(data[2], 7) == 1);
		if (lightList == null) {
			lightList = new ArrayList<ISettingItem>();
		}
		lightList = addToSettingItem(lightList, item_light_DynamicLightAssist);
		//动态大灯随动
		if (item_light_DynamicBendLight == null){
			item_light_DynamicBendLight = new SettingItem();
			Object[][] light_DynamicLightAssist =
					{{R.string.close , R.string.open }
							, {"026D0200" , "026D0201"}};
			item_light_DynamicBendLight.setItemDialogObject(light_DynamicLightAssist);
			item_light_DynamicBendLight.setItemTitleRid(R.string.Dynamicheadlightfollowup);
			item_light_DynamicBendLight.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_DynamicBendLight.setItemIndex(Util.getData(data[5], 6));
		item_light_DynamicBendLight.setVisible(Util.getData(data[2], 6) == 1);
		lightList = addToSettingItem(lightList, item_light_DynamicBendLight);

		//打开时间
		if (item_light_switchON == null){
			item_light_switchON = new SettingItem();
			Object[][] light_switchON =
					{{R.string.Advance , R.string.Timely  , R.string.Delayed}
							, {"026D0300" , "026D0301" , "026D0302"}};
			item_light_switchON.setItemDialogObject(light_switchON);
			item_light_switchON.setItemTitleRid(R.string.LightFuZu);
			item_light_switchON.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_switchON.setItemIndex(Util.getData(data[5], 4, 5));
		item_light_switchON.setVisible(Util.getData(data[2], 5) == 1);
		lightList = addToSettingItem(lightList, item_light_switchON);
		//雨天自动行车灯

		if (item_light_RainAutomaticHeadlightControl == null){
			item_light_RainAutomaticHeadlightControl = new SettingItem();
			Object[][] ight_RainAutomaticHeadlightControl =
					{{R.string.close , R.string.open }
							, {"026D0400" , "026D0401" }};
			item_light_RainAutomaticHeadlightControl.setItemDialogObject(ight_RainAutomaticHeadlightControl);
			item_light_RainAutomaticHeadlightControl.setItemTitleRid(R.string.AutoHeadLight);
			item_light_RainAutomaticHeadlightControl.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_RainAutomaticHeadlightControl.setItemIndex(Util.getData(data[5], 3));
		item_light_RainAutomaticHeadlightControl.setVisible(Util.getData(data[2], 4) == 1);
		lightList = addToSettingItem(lightList, item_light_RainAutomaticHeadlightControl);

		//弯道转向灯
		if (item_light_LaneChangeFlash == null){
			item_light_LaneChangeFlash = new SettingItem();
			Object[][] light_LaneChangeFlash =
					{{R.string.close , R.string.open }
							, {"026D0500" , "026D0501" }};
			item_light_LaneChangeFlash.setItemDialogObject(light_LaneChangeFlash);
			item_light_LaneChangeFlash.setItemTitleRid(R.string.LaneChangeLight);
			item_light_LaneChangeFlash.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_LaneChangeFlash.setItemIndex(Util.getData(data[5], 2));
		item_light_LaneChangeFlash.setVisible(Util.getData(data[2], 3) == 1);
		lightList = addToSettingItem(lightList, item_light_LaneChangeFlash);

		//旅行模式
		if (item_light_TravelMode == null){
			item_light_TravelMode = new SettingItem();
			Object[][] light_TravelMode =
					{{R.string.DrivingOnTheLeft , R.string.DrivingOnTheRight }
							, {"026D0600" , "026D0601" }};
			item_light_TravelMode.setItemDialogObject(light_TravelMode);
			item_light_TravelMode.setItemTitleRid(R.string.TravelMode);
			item_light_TravelMode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_TravelMode.setItemIndex(Util.getData(data[5], 1));
		item_light_TravelMode.setVisible(Util.getData(data[2], 2) == 1);
		lightList = addToSettingItem(lightList, item_light_TravelMode);

		//日间行车灯
		if (item_light_DayLight == null){
			item_light_DayLight = new SettingItem();
			Object[][] light_DayLight =
					{{R.string.close , R.string.open }
							, {"026D1000" , "026D1001" }};
			item_light_DayLight.setItemDialogObject(light_DayLight);
			item_light_DayLight.setItemTitleRid(R.string.DaytimeRunningLight);
			item_light_DayLight.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_DayLight.setItemIndex(Util.getData(data[5], 0));
		item_light_DayLight.setVisible(Util.getData(data[2], 1) == 1);
		lightList = addToSettingItem(lightList, item_light_DayLight);

		//仪表开关照明
		if (item_light_IstrumentSwitch == null){
			item_light_IstrumentSwitch = new SettingItem();
			Object[][] light_IstrumentSwitch =
					{{R.string.golf_Minimum}
							, {"026D07"  }};
			item_light_IstrumentSwitch.setItemDialogObject(light_IstrumentSwitch);
			item_light_IstrumentSwitch.setItemTitleRid(R.string.InstrumentLight);
			item_light_IstrumentSwitch.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_light_IstrumentSwitch.setItemIndexMax(100);
			item_light_IstrumentSwitch.setItemIndexMin(0);
			item_light_IstrumentSwitch.setItemIndexSetup(10);
			item_light_IstrumentSwitch.setUnit("%");
		}
		item_light_IstrumentSwitch.setItemIndex(data[6]);
		item_light_IstrumentSwitch.setVisible(Util.getData(data[3], 7) == 1);
		lightList = addToSettingItem(lightList, item_light_IstrumentSwitch);

		//车门环境照明
		if (item_light_DoorBackground == null){
			item_light_DoorBackground = new SettingItem();
			Object[][] light_DoorBackground =
					{{R.string.golf_Minimum}
							, {"026D08"  }};
			item_light_DoorBackground.setItemDialogObject(light_DoorBackground);
			item_light_DoorBackground.setItemTitleRid(R.string.DoorEnvLight);
			item_light_DoorBackground.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_light_DoorBackground.setItemIndexMax(100);
			item_light_DoorBackground.setItemIndexMin(0);
			item_light_DoorBackground.setItemIndexSetup(10);
			item_light_DoorBackground.setUnit("%");
		}
		item_light_DoorBackground.setItemIndex(data[7]);
		item_light_DoorBackground.setVisible(Util.getData(data[3], 6) == 1);
		lightList = addToSettingItem(lightList, item_light_DoorBackground);

		//脚步空间照明
		if (item_light_Footwell == null){
			item_light_Footwell = new SettingItem();
			Object[][] light_Footwell =
					{{R.string.golf_Minimum}
							, {"026D09"  }};
			item_light_Footwell.setItemDialogObject(light_Footwell);
			item_light_Footwell.setItemTitleRid(R.string.FootEnvLight);
			item_light_Footwell.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_light_Footwell.setItemIndexMax(100);
			item_light_Footwell.setItemIndexMin(0);
			item_light_Footwell.setItemIndexSetup(10);
			item_light_Footwell.setUnit("%");
		}
		item_light_Footwell.setItemIndex(data[8]);
		item_light_Footwell.setVisible(Util.getData(data[3], 5) == 1);
		lightList = addToSettingItem(lightList, item_light_Footwell);

		//回家照明
		if (item_light_comingHome == null){
			item_light_comingHome = new SettingItem();
			Object[][] light_comingHome =
					{{R.string.close}
							, {"026D0A"  }};
			item_light_comingHome.setItemDialogObject(light_comingHome);
			item_light_comingHome.setItemTitleRid(R.string.ComeHomeFun);
			item_light_comingHome.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_light_comingHome.setItemIndexMax(30);
			item_light_comingHome.setItemIndexMin(0);
			item_light_comingHome.setItemIndexSetup(5);
			item_light_comingHome.setUnit("s");
		}
		item_light_comingHome.setItemIndex(data[9]);
		item_light_comingHome.setVisible(Util.getData(data[4], 7) == 1);
		lightList = addToSettingItem(lightList, item_light_comingHome);

		//离家照明
		if (item_light_Leaving == null){
			item_light_Leaving = new SettingItem();
			Object[][] light_Leaving =
					{{R.string.close}
							, {"026D0B"  }};
			item_light_Leaving.setItemDialogObject(light_Leaving);
			item_light_Leaving.setItemTitleRid(R.string.LeaveHomeFun);
			item_light_Leaving.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_light_Leaving.setItemIndexMax(30);
			item_light_Leaving.setItemIndexMin(0);
			item_light_Leaving.setItemIndexSetup(5);
			item_light_Leaving.setUnit("s");
		}
		item_light_Leaving.setItemIndex(data[10]);
		item_light_Leaving.setVisible(Util.getData(data[4], 6) == 1);
		lightList = addToSettingItem(lightList, item_light_Leaving);

		if (lightmenu == null) {
			lightmenu = new MenuItem();
		}
		lightmenu.setMenuTitle(getStr(R.string.golf_Light_info));
		lightmenu.setSettingItem(lightList);
		allMenu = addToMenu(allMenu, lightmenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	//环境照明颜色
	ISettingItem item_light_AmbientLightingColor_3  = null;
	ISettingItem item_light_AmbientLightingColor_10=null;
	ISettingItem item_light_AmbientLightingColor_30=null;
	//车内（车顶）氛围照明
	ISettingItem item_light_InteriorAtmosphereLighting  = null;
	//右前室（前部）调照明
	ISettingItem item_light_FrontAdjustableLighting  = null;
	//全部亮度调节
	ISettingItem item_light_AllBrightnessLevel  = null;
	//大灯照明距离调节
	ISettingItem item_light_HeadlightIlluminationDistanceAdjustment  = null;
	//变道辅助系统调节
	ISettingItem item_light_LaneChangeAuxiliarySystemAdjustment  = null;
	ArrayList<ISettingItem> lightList = null;
	IMenuItem lightmenu = null;

	private byte[] mDataLightInfo = null;
	private void ReadSetLightInfo(byte[] data,int size){
		boolean isChange = false;
		if (mDataLightInfo == null) {
			mDataLightInfo = new byte[11];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataLightInfo, data);
		}
		if (!isChange) {
			return;
		}
		//环境照明颜色 3色
		if (item_light_AmbientLightingColor_3 == null){
			item_light_AmbientLightingColor_3 = new SettingItem();
			Object[][] light_AmbientLightingColor =
					{{R.string.close , R.string.golf_white , R.string.golf_orange, R.string.golf_blue}
							, {"026D0C00", "026D0C01"  , "026D0C02" , "026D0C03"}};
			item_light_AmbientLightingColor_3.setItemDialogObject(light_AmbientLightingColor);
			item_light_AmbientLightingColor_3.setItemTitleRid(R.string.Environment_lighting3);
			item_light_AmbientLightingColor_3.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_MID);
		}
		if(data[4]>=0&&data[4]<=3) {
			item_light_AmbientLightingColor_3.setItemIndex(data[4]);
		}else {
			item_light_AmbientLightingColor_3.setItemIndex(0);
		}
		item_light_AmbientLightingColor_3.setVisible(Util.getData(data[2], 7) == 1);
		if (lightList == null) {
			lightList = new ArrayList<ISettingItem>();
		}
		lightList = addToSettingItem(lightList, item_light_AmbientLightingColor_3);

		//环境照明颜色 10色
		if (item_light_AmbientLightingColor_10 == null){
			item_light_AmbientLightingColor_10 = new SettingItem();
			Object[][] light_AmbientLightingColor =
					{{R.string.close , R.string.golf_1c , R.string.golf_2c, R.string.golf_3c, R.string.golf_4c , R.string.golf_5c, R.string.golf_6c,
							R.string.golf_7c, R.string.golf_8c, R.string.golf_9c, R.string.golf_10c}
							, {"026D0C00", "026D0C04"  , "026D0C05" , "026D0C06" , "026D0C07" , "026D0C08", "026D0C09" , "026D0C0A" , "026D0C0B" , "026D0C0C" ,
							"026D0C0D"
					}};
			item_light_AmbientLightingColor_10.setItemDialogObject(light_AmbientLightingColor);
			item_light_AmbientLightingColor_10.setItemTitleRid(R.string.Environment_lighting10);
			item_light_AmbientLightingColor_10.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_MID);
		}
		if(data[4]==0){
			item_light_AmbientLightingColor_10.setItemIndex(data[4]);
		}else
		if(data[4]>=4&&data[4]<=13) {
			item_light_AmbientLightingColor_10.setItemIndex(data[4]-3);
		}else {
			item_light_AmbientLightingColor_10.setItemIndex(0);
		}
		item_light_AmbientLightingColor_10.setVisible(Util.getData(data[2], 7) == 1);
		if (lightList == null) {
			lightList = new ArrayList<ISettingItem>();
		}
		lightList = addToSettingItem(lightList, item_light_AmbientLightingColor_10);
//环境照明颜色 30色
		if (item_light_AmbientLightingColor_30 == null){
			item_light_AmbientLightingColor_30 = new SettingItem();
			Object[][] light_AmbientLightingColor =
					{{R.string.close , R.string.golf_1c , R.string.golf_2c, R.string.golf_3c, R.string.golf_4c , R.string.golf_5c, R.string.golf_6c,
							R.string.golf_7c, R.string.golf_8c, R.string.golf_9c, R.string.golf_10c,R.string.golf_11c,R.string.golf_12c,R.string.golf_13c,R.string.golf_14c
							,R.string.golf_15c,R.string.golf_16c,R.string.golf_17c,R.string.golf_18c ,R.string.golf_19c,R.string.golf_20c,R.string.golf_21c,R.string.golf_22c
							,R.string.golf_23c,R.string.golf_24c,R.string.golf_25c,R.string.golf_26c ,R.string.golf_27c,R.string.golf_28c,R.string.golf_29c,R.string.golf_30c
					}
							, {"026D0C00","026D0C04","026D0C05","026D0C06" ,"026D0C07","026D0C08","026D0C09" ,
							"026D0C0A","026D0C0B","026D0C0C","026D0C0D","026D0C0E","026D0C0F","026D0C10",
							"026D0C11","026D0C12","026D0C13","026D0C14","026D0C15","026D0C16","026D0C17",
							"026D0C18","026D0C19","026D0C1A","026D0C1B","026D0C1C","026D0C1D","026D0C1E",
							"026D0C1F","026D0C20","026D0C21"
					}};
			item_light_AmbientLightingColor_30.setItemDialogObject(light_AmbientLightingColor);
			item_light_AmbientLightingColor_30.setItemTitleRid(R.string.Environment_lighting30);
			item_light_AmbientLightingColor_30.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_MID);
		}
		if(data[4]==0){
			item_light_AmbientLightingColor_30.setItemIndex(data[4]);
		}else
		if(data[4]>=4&&data[4]<=33) {
			item_light_AmbientLightingColor_30.setItemIndex(data[4]-3);
		}
		item_light_AmbientLightingColor_30.setVisible(Util.getData(data[2], 7) == 1);
		if (lightList == null) {
			lightList = new ArrayList<ISettingItem>();
		}
		lightList = addToSettingItem(lightList, item_light_AmbientLightingColor_30);
		//车内（车顶）氛围照明
		if (item_light_InteriorAtmosphereLighting == null){
			item_light_InteriorAtmosphereLighting = new SettingItem();
			Object[][] light_InteriorAtmosphereLighting =
					{{R.string.golf_Minimum}
							, {"026D0D"}};
			item_light_InteriorAtmosphereLighting.setItemDialogObject(light_InteriorAtmosphereLighting);
			item_light_InteriorAtmosphereLighting.setItemTitleRid(R.string.Peugeot_AtmosphereLight);
			item_light_InteriorAtmosphereLighting.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_light_InteriorAtmosphereLighting.setItemIndexMax(100);
			item_light_InteriorAtmosphereLighting.setItemIndexMin(0);
			item_light_InteriorAtmosphereLighting.setItemIndexSetup(10);
			item_light_InteriorAtmosphereLighting.setUnit("%");
		}
		item_light_InteriorAtmosphereLighting.setItemIndex(data[5]);
		item_light_InteriorAtmosphereLighting.setVisible(Util.getData(data[2], 6) == 1);
		lightList = addToSettingItem(lightList, item_light_InteriorAtmosphereLighting);
		//右前室（前部）调照明
		if (item_light_FrontAdjustableLighting == null){
			item_light_FrontAdjustableLighting = new SettingItem();
			Object[][] light_FrontAdjustableLighting =
					{{R.string.golf_Minimum}
							, {"026D0E"}};
			item_light_FrontAdjustableLighting.setItemDialogObject(light_FrontAdjustableLighting);
			item_light_FrontAdjustableLighting.setItemTitleRid(R.string.golf_Frontlighting);
			item_light_FrontAdjustableLighting.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_light_FrontAdjustableLighting.setItemIndexMax(100);
			item_light_FrontAdjustableLighting.setItemIndexMin(0);
			item_light_FrontAdjustableLighting.setItemIndexSetup(10);
			item_light_FrontAdjustableLighting.setUnit("%");
		}
		item_light_FrontAdjustableLighting.setItemIndex(data[6]);
		item_light_FrontAdjustableLighting.setVisible(Util.getData(data[2], 5) == 1);
		lightList = addToSettingItem(lightList, item_light_FrontAdjustableLighting);

		//全部亮度调节
		if (item_light_AllBrightnessLevel == null){
			item_light_AllBrightnessLevel = new SettingItem();
			Object[][] light_AllBrightnessLevel =
					{{R.string.golf_Minimum}
							, {"026D0F"}};
			item_light_AllBrightnessLevel.setItemDialogObject(light_AllBrightnessLevel);
			item_light_AllBrightnessLevel.setItemTitleRid(R.string.golf_AllLighting);
			item_light_AllBrightnessLevel.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_light_AllBrightnessLevel.setItemIndexMax(100);
			item_light_AllBrightnessLevel.setItemIndexMin(0);
			item_light_AllBrightnessLevel.setItemIndexSetup(10);
			item_light_AllBrightnessLevel.setUnit("%");
		}
		item_light_AllBrightnessLevel.setItemIndex(data[8]);
		item_light_AllBrightnessLevel.setVisible(Util.getData(data[2], 4) == 1);
		lightList = addToSettingItem(lightList, item_light_AllBrightnessLevel);

		//大灯照明距离调节
		if (item_light_HeadlightIlluminationDistanceAdjustment == null){
			item_light_HeadlightIlluminationDistanceAdjustment = new SettingItem();
			Object[][] light_HeadlightIlluminationDistanceAdjustment =
					{{R.string.close , R.string.golf_one , R.string.golf_two , R.string.golf_three , R.string.golf_four, R.string.golf_five , R.string.golf_six}
							, {"026D1100" , "026D1101" , "026D1102" , "026D1103" , "026D1104" , "026D1105" , "026D1106"}};
			item_light_HeadlightIlluminationDistanceAdjustment.setItemDialogObject(light_HeadlightIlluminationDistanceAdjustment);
			item_light_HeadlightIlluminationDistanceAdjustment.setItemTitleRid(R.string.golf_HeadlampIlluminationDistance);
			item_light_HeadlightIlluminationDistanceAdjustment.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_HeadlightIlluminationDistanceAdjustment.setItemIndex(data[3]);
		item_light_HeadlightIlluminationDistanceAdjustment.setVisible(Util.getData(data[2], 3) == 1);
		lightList = addToSettingItem(lightList, item_light_HeadlightIlluminationDistanceAdjustment);

		//变道辅助系统调节
		if (item_light_LaneChangeAuxiliarySystemAdjustment == null){
			item_light_LaneChangeAuxiliarySystemAdjustment = new SettingItem();
			Object[][] light_LaneChangeAuxiliarySystemAdjustment =
					{{R.string.golf_one , R.string.golf_two , R.string.golf_three , R.string.golf_four, R.string.golf_five }
							, { "026D1201" , "026D1202" , "026D1203" , "026D1204" , "026D1205"}};
			item_light_LaneChangeAuxiliarySystemAdjustment.setItemDialogObject(light_LaneChangeAuxiliarySystemAdjustment);
			item_light_LaneChangeAuxiliarySystemAdjustment.setItemTitleRid(R.string.golf_LaneAssistSystemBrightness);
			item_light_LaneChangeAuxiliarySystemAdjustment.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_LaneChangeAuxiliarySystemAdjustment.setItemIndex(data[7] - 1);
		item_light_LaneChangeAuxiliarySystemAdjustment.setVisible(Util.getData(data[2], 2) == 1);
		lightList = addToSettingItem(lightList, item_light_LaneChangeAuxiliarySystemAdjustment);
		if (lightmenu == null) {
			lightmenu = new MenuItem();
		}
		lightmenu.setMenuTitle(getStr(R.string.golf_Light_info));
		lightmenu.setSettingItem(lightList);
		allMenu = addToMenu(allMenu, lightmenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}




	private void ReadTPMSInfo(byte[] pData,int size){

		if(Util.getData(pData[3],7) == 0){
			front_left_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
		}else {
			front_left_tpms.setTyrePressMsg(getStr(R.string.hw_jh_tpms_red));
		}

		if(Util.getData(pData[3],6) == 0){
			front_right_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
		}else {
			front_right_tpms.setTyrePressMsg(getStr(R.string.hw_jh_tpms_red));
		}

		if(Util.getData(pData[3],5) == 0){
			rear_left_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
		}else {
			rear_left_tpms.setTyrePressMsg(getStr(R.string.hw_jh_tpms_red));
		}

		if(Util.getData(pData[3],4) == 0){
			rear_right_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
		}else {
			rear_right_tpms.setTyrePressMsg(getStr(R.string.hw_jh_tpms_red));
		}


		int type = Util.getData(pData[2], 6 , 7);//胎压单位
		if (type == 1) {
			setTPMSInfo(pData,"bar");
		} else if (type == 2) {
			setTPMSInfo(pData,"psi");
		} else if (type == 0) {
			setTPMSInfo(pData,"kpa");
		}

		if (!tpmsList.contains(front_left_tpms)) {
			tpmsList.add(front_left_tpms);
		}
		if (!tpmsList.contains(front_right_tpms)) {
			tpmsList.add(front_right_tpms);
		}
		if (!tpmsList.contains(rear_left_tpms)) {
			tpmsList.add(rear_left_tpms);
		}
		if (!tpmsList.contains(rear_right_tpms)) {
			tpmsList.add(rear_right_tpms);
		}

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, 0);
	}

	private void setTPMSInfo(byte[] pData,String unit) {
		front_left_tpms.setPressureStr(getStr(R.string.actual_value)+":"+String.format("%.1f",Util.get2byteToInt(pData[4], pData[5])*0.1f) + unit);//左前当前值
		front_right_tpms.setPressureStr(getStr(R.string.actual_value)+":"+String.format("%.1f",Util.get2byteToInt(pData[6], pData[7])*0.1f) + unit);//
		rear_left_tpms.setPressureStr(getStr(R.string.actual_value)+":"+String.format("%.1f",Util.get2byteToInt(pData[8], pData[9])*0.1f) + unit);//
		rear_right_tpms.setPressureStr(getStr(R.string.actual_value)+":"+String.format("%.1f",Util.get2byteToInt(pData[10], pData[11])*0.1f) + unit);//
		front_left_tpms.setTempStr(getStr(R.string.reference_value)+":"+String.format("%.1f",Util.get2byteToInt(pData[12], pData[13])*0.1f) + unit);
		front_right_tpms.setTempStr(getStr(R.string.reference_value)+":"+String.format("%.1f",Util.get2byteToInt(pData[14], pData[15])*0.1f) + unit);//
		rear_left_tpms.setTempStr(getStr(R.string.reference_value)+":"+String.format("%.1f",Util.get2byteToInt(pData[16], pData[17])*0.1f) + unit);//
		rear_right_tpms.setTempStr(getStr(R.string.reference_value)+":"+String.format("%.1f",Util.get2byteToInt(pData[18], pData[19])*0.1f) + unit);//
	}


	//自适应巡航--行驶程序
	ISettingItem item_driver_Driving_program  = null;
	//自适应巡航--上次选择的车距
	ISettingItem item_driver_Last_Distance_selected  = null;
	//自适应巡航--车距
	ISettingItem item_driver_Distance  = null;
	//前部辅助系统--激活
	ISettingItem item_driver_FrontAssist = null;
	//前部辅助系统--预警
	ISettingItem item_driver_Advance_Warning  = null;
	//前部辅助系统--显示距离报警
	ISettingItem item_driver_DisPlayDistanceWarn  = null;
	//adaptive lane Guidance 自适应车道导向
	ISettingItem item_driver_adaptiveLaneGuidance  = null;
	//Show in MFD显示MFD
	ISettingItem item_driver_ShowInMFD = null;
	//疲劳驾驶识别系统--激活
	ISettingItem item_driver_AlertSystem  = null;
	//疲劳驾驶识别系统--盲区监控
	ISettingItem item_driver_BlindAreaMonitoring  = null;
	//预防式成员保护系统--激活
	ISettingItem item_driver_ProactiveOccupationprotection  = null;
	//车道保持辅助系统--激活
	ISettingItem item_driver_LaneKeepingAssistSystem  = null;
	ArrayList<ISettingItem> driverList = null;
	IMenuItem drivermenu = null;

	private byte[] mDataDriverAssistantSetting = null;
	//驾驶辅助
	private void ReadSetDriverAssistantSetting(byte[] data,int size){
		boolean isChange = false;
		if (mDataDriverAssistantSetting == null) {
			mDataDriverAssistantSetting = new byte[16];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataDriverAssistantSetting, data);
		}
		if (!isChange) {
			return;
		}
		//自适应巡航-行驶程序
		Object[][] driver_Driving_program =
				{{ R.string.economic  ,  R.string.Standard  ,  R.string.sports }
						, {"024C0901","024C0902","024C0903"}};
		item_driver_Driving_program = initItem(item_driver_Driving_program ,  R.string.AcConSysPro  , driver_Driving_program ,
				MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[2], 7) ,
				Util.getData(data[9],  6 , 7) );
		if (driverList == null) {
			driverList=new ArrayList<ISettingItem>();
		}
		driverList = addToSettingItem(driverList,item_driver_Driving_program);
		//自适应巡航--上次选择的车距
		Object[][] driver_Last_Distance_selected =
				{{ R.string.close  ,  R.string.open  }
						, {"024C0B00"  ,  "024C0B01"} };
		item_driver_Last_Distance_selected =  initItem(item_driver_Last_Distance_selected ,  R.string.AcConSysSelDis  , driver_Last_Distance_selected ,
				MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[2], 6) ,
				Util.getData(data[9],  5));
		driverList = addToSettingItem(driverList,item_driver_Last_Distance_selected);
		//自适应巡航--车距
		Object[][] driver_Distance =
				{{ R.string.Minimum  ,  R.string.Small   ,  R.string.Medium ,  R.string.Big ,  R.string.maximum}
						, {"024C0801", "024C0802" , "024C0803"  , "024C0804"  , "024C0805"} };
		item_driver_Distance = initItem(item_driver_Distance ,  R.string.AcConSysDis  , driver_Distance ,
				MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[2], 6) ,
				Util.getData(data[9],  0 , 4) );
		driverList = addToSettingItem(driverList,item_driver_Distance);

		//前部辅助系统--激活
		Object[][] driver_FrontAssist =
				{{ R.string.close  ,  R.string.open  }
						, {"024C0100"  ,  "024C0101"} };
		item_driver_FrontAssist =  initItem(item_driver_FrontAssist ,  R.string.FontAssSys  , driver_FrontAssist ,
				MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[3], 7) ,
				Util.getData(data[10],  7));
		driverList = addToSettingItem(driverList,item_driver_FrontAssist);
		//前部辅助系统--预警  17款途观L有4项
		if (CanApp.getCanBusType() != AutoCanBusType.eCBT_VWGolf_Tug_Hiwold) {
			Object[][] driver_Advance_Warning =
					{{ R.string.close  ,  R.string.open  }
							, {"024C0200"  ,  "024C0201" } };

			item_driver_Advance_Warning = initItem(item_driver_Advance_Warning ,  R.string.FrontAssWarn  , driver_Advance_Warning ,
					MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[3], 6) ,
					Util.getData(data[10],  6));
			driverList = addToSettingItem(driverList,item_driver_Advance_Warning);
		}
		else {
			Object[][] driver_Advance_Warning =
					{{ R.string.close  ,  R.string.Advance   ,  R.string.Timely  , R.string.Delayed }
							, {"024C0C00" ,  "024C0C01"  , "024C0C02" , "024C0C03"  }};

			item_driver_Advance_Warning =  initItem(item_driver_Advance_Warning ,  R.string.FrontAssWarn  , driver_Advance_Warning ,
					MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[3], 6) ,
					Util.getData(data[10],  3 , 4));
			driverList = addToSettingItem(driverList,item_driver_Advance_Warning);
		}

		//前部辅助系统--显示距离报警
		Object[][] driver_DisPlayDistanceWarn =
				{{ R.string.close  ,  R.string.open   }
						, {"024C0300"  ,  "024C0301"} };
		item_driver_DisPlayDistanceWarn =  initItem(item_driver_DisPlayDistanceWarn ,  R.string.DisplayDistanceAlarm  , driver_DisPlayDistanceWarn ,
				MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[3], 5) ,
				Util.getData(data[10],  5));
		driverList = addToSettingItem(driverList,item_driver_DisPlayDistanceWarn);
		//adaptive lane Guidance 自适应车道导向
		Object[][] driver_adaptiveLaneGuidance =
				{{ R.string.close  ,  R.string.open  }
						, {"024C0400" , "024C0401"} };
		item_driver_adaptiveLaneGuidance =  initItem(item_driver_adaptiveLaneGuidance ,  R.string.Adaptivelaneorientation  , driver_adaptiveLaneGuidance ,
				MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[4], 7) ,
				Util.getData(data[11],  7));
		driverList = addToSettingItem(driverList,item_driver_adaptiveLaneGuidance);
		//Show in MFD显示MFD
		Object[][] driver_ShowInMFD =
				{{ R.string.close  ,  R.string.open  }
						, {"024C0500"  ,  "024C0501"} };
		item_driver_ShowInMFD = initItem(item_driver_ShowInMFD ,  R.string.DisplayMFD  , driver_ShowInMFD ,
				MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[5], 7) ,
				Util.getData(data[12],  7));
		driverList = addToSettingItem(driverList,item_driver_ShowInMFD);
		//疲劳驾驶识别系统--激活
		Object[][] driver_AlertSystem =
				{{ R.string.close  ,  R.string.open  }
						, {"024C0600"  ,  "024C0601"} };
		item_driver_AlertSystem = initItem(item_driver_AlertSystem ,  R.string.DriveAlertSys  , driver_AlertSystem ,
				MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[6], 7) ,
				Util.getData(data[13],  7));
		driverList = addToSettingItem(driverList,item_driver_AlertSystem);
		//疲劳驾驶识别系统--盲区监控
		Object[][] driver_BlindAreaMonitoring =
				{{ R.string.close  ,  R.string.open  }
						, {"024C0D00"  ,  "024C0D01"} };
		item_driver_BlindAreaMonitoring =  initItem(item_driver_BlindAreaMonitoring ,  R.string.BlindAreaMonitoring  , driver_BlindAreaMonitoring ,
				MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[6],3) ,
				Util.getData(data[13],  3));
		driverList = addToSettingItem(driverList,item_driver_BlindAreaMonitoring);
		//预防式成员保护系统--激活
		Object[][] driver_ProactiveOccupationprotection =
				{{ R.string.close  ,  R.string.open  }
						, {"024C0700"  ,  "024C0701"} };
		item_driver_ProactiveOccupationprotection = initItem(item_driver_ProactiveOccupationprotection , R.string.ProactiveOccupationprotection  , driver_ProactiveOccupationprotection ,
				MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[7],7) ,
				Util.getData(data[14] ,  7));
		driverList = addToSettingItem(driverList , item_driver_ProactiveOccupationprotection);
		//车道保持辅助系统--激活
		Object[][] driver_LaneKeepingAssistSystem =
				{{ R.string.close  ,  R.string.open  }
						, {"024C0A00"  ,  "024C0A01"} };
		item_driver_LaneKeepingAssistSystem =  initItem(item_driver_LaneKeepingAssistSystem ,  R.string.LaneAssist  , driver_LaneKeepingAssistSystem ,
				MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[8],7) ,
				Util.getData(data[15] ,  7));
		driverList = addToSettingItem(driverList , item_driver_LaneKeepingAssistSystem);
		if (drivermenu == null) {
			drivermenu = new MenuItem();
		}
		drivermenu.setMenuTitle(getStr(R.string.DriveSys));
		drivermenu.setSettingItem(driverList);
		allMenu = addToMenu(allMenu,drivermenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}



	//轮胎压力监控显示
	ISettingItem item_tyre_pressure  = null;
	//冬季轮胎车速报警
	ISettingItem item_tyre_Winter_speed_alarm  = null;
	//车速报警值
	ISettingItem item_tyre_alarm_value  = null;
	//直接式胎压检测
	ISettingItem item_tyre_pressure_check  = null;
	ArrayList<ISettingItem> tyreList = null;
	IMenuItem tyremenu = null;

	private byte[] mDataTyreSetting = null;
	//轮胎设定信息
	private void ReadSetTyreSetting(byte[] data,int size){
		boolean isChange = false;
		if (mDataTyreSetting == null) {
			mDataTyreSetting = new byte[5];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataTyreSetting, data);
		}
		if (!isChange) {
			return;
		}
		item_tyre_Winter_speed_alarm.setItemIndex(Util.getData(data[3],7));
		item_tyre_pressure_check.setItemIndex(Util.getData(data[3],5,6));
		item_tyre_alarm_value.setItemIndex(Util.get1byteToShort(data[4]));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	//自动激活
	ISettingItem item_parking_ActivateAuto = null;
	//前部音量
	ISettingItem item_parking_FrontVol = null;
	//前部提示音调
	ISettingItem item_parking_FrontTone = null;
	//后部提示音量
	ISettingItem item_parking_RearVol = null;
	//后部提示音调
	ISettingItem item_parking_RearToneVol = null;
	//驶出车位辅助
	ISettingItem item_parking_park	= null;
	//泊车方式
	ISettingItem item_parking_mode = null;
	//雷达声音
	ISettingItem item_parking_RadarVol = null;
	//泊车制动
	ISettingItem item_parking_ParkingBrake = null;
	//Start Stop
	ISettingItem item_Start_Stop = null;
	//OFF ROAD
	ISettingItem item_off_road_Key = null;
	//OFF ROAD
	ISettingItem item_off_road_Pic = null;



	ArrayList<ISettingItem> parkingList = null;
	IMenuItem parkingmenu = null;

	private byte[] mDataParkingAndManoeuvringSetting = null;
	//泊车和驶出辅助
	private void ReadSetParkingAndManoeuvringSetting(byte[] data,int size){
		//自动激活
		boolean isChange = false;
		if (mDataParkingAndManoeuvringSetting == null) {
			mDataParkingAndManoeuvringSetting = new byte[9];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataParkingAndManoeuvringSetting, data);
		}
		if (!isChange) {
			return;
		}

		Object[][] parking_ActivateAuto =
				{{ R.string.hw_gm_close , R.string.hw_gm_open }
						,{"024A0100","024A0101"}};
		item_parking_ActivateAuto = initItem(item_parking_ActivateAuto, R.string.ActiveAuto ,parking_ActivateAuto,
				MyContants.SETTING_ITEM_TYPE_MULTI,Util.getData(data[2], 7),
				Util.getData(data[3], 7));
		if (parkingList == null) {
			parkingList = new ArrayList<ISettingItem>();
		}
		parkingList=addToSettingItem(parkingList, item_parking_ActivateAuto);
		//前部音量
		Object[][] parking_FrontVol =
				{{R.string.space}
						,{"024A02" }};
		item_parking_FrontVol = initItem(item_parking_FrontVol, R.string.FrontVol ,parking_FrontVol,
				MyContants.SETTING_ITEM_TYPE_OTHERS_BIG,Util.getData(data[2], 6),
				data[4]);
		item_parking_FrontVol.setItemIndexMax(9);
		item_parking_FrontVol.setItemIndexMin(1);
		item_parking_FrontVol.setItemIndexSetup(1);
		parkingList=addToSettingItem(parkingList, item_parking_FrontVol);
		//前部提示音调

		Object[][] parking_FrontTone =
				{{R.string.space}
						,{"024A03" }};
		item_parking_FrontTone  = initItem(item_parking_FrontTone, R.string.FrontToneSet ,parking_FrontTone,
				MyContants.SETTING_ITEM_TYPE_OTHERS_BIG,Util.getData(data[2], 5),
				data[5]);
		item_parking_FrontTone.setItemIndexMax(9);
		item_parking_FrontTone.setItemIndexMin(1);
		item_parking_FrontTone.setItemIndexSetup(1);
		parkingList=addToSettingItem(parkingList, item_parking_FrontTone);
		//后部提示音量
		Object[][] parking_RearVol =
				{{R.string.space}
						,{"024A04" }};
		item_parking_RearVol = initItem(item_parking_RearVol, R.string.RearVol,parking_RearVol,
				MyContants.SETTING_ITEM_TYPE_OTHERS_BIG,Util.getData(data[2], 4),
				data[6]);
		item_parking_RearVol.setItemIndexMax(9);
		item_parking_RearVol.setItemIndexMin(1);
		item_parking_RearVol.setItemIndexSetup(1);
		parkingList=addToSettingItem(parkingList, item_parking_RearVol);
		//后部提示音调
		Object[][] parking_RearToneVol =
				{{R.string.space}
						,{"024A05"}};
		item_parking_RearToneVol = initItem(item_parking_RearToneVol,R.string.RearToneSet,parking_RearToneVol,
				MyContants.SETTING_ITEM_TYPE_OTHERS_BIG,Util.getData(data[2],3),
				data[7]);
		item_parking_RearToneVol.setItemIndexMax(9);
		item_parking_RearToneVol.setItemIndexMin(1);
		item_parking_RearToneVol.setItemIndexSetup(1);
		parkingList=addToSettingItem(parkingList, item_parking_RearToneVol);
		//驶出车位辅助
		Object[][] parking_park =
				{{ R.string.hw_gm_close , R.string.hw_gm_open }
						,{"024A0900","024A0901"}};
		item_parking_park =  initItem(item_parking_park, R.string.DriveAid ,parking_park,
				MyContants.SETTING_ITEM_TYPE_MULTI,Util.getData(data[2],2),
				Util.getData(data[3], 6));
		parkingList=addToSettingItem(parkingList, item_parking_park);
		//泊车方式

		boolean packhave = (Util.getData(data[2],1) == 1) && Util.getData(data[8], 6,7) > 0;

		Object[][] parking_mode =
				{{ R.string.reverseStallParking, R.string.roadsideParking }
						,{"024A0701","027A0200"}};
		if (item_parking_mode == null) {
			item_parking_mode = new  SettingItem();
			item_parking_mode.setItemTitleRid(R.string.parkmode);
			item_parking_mode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			item_parking_mode.setItemDialogObject(parking_mode);
		}

		item_parking_mode.setVisible(packhave);
		if( Util.getData(data[8], 6,7) > 0){
			item_parking_mode.setItemIndex(Util.getData(data[8], 6,7) - 1);
		}


		parkingList = addToSettingItem(parkingList, item_parking_mode);
		//泊车制动

		Object[][] parking_ParkingBrake =
				{{R.string.hw_gm_close , R.string.hw_gm_open }
						,{"024A0B00","024A0B01"}};
		item_parking_ParkingBrake = initItem(item_parking_ParkingBrake,R.string.parkingBrake , parking_ParkingBrake,
				MyContants.SETTING_ITEM_TYPE_MULTI,Util.getData(data[3],5),
				Util.getData(data[3], 4));
		parkingList=addToSettingItem(parkingList, item_parking_ParkingBrake);

		//雷达声音
		Object[][] parking_RadarVol =
				{{R.string.hw_gm_close , R.string.hw_gm_open }
						,{"024A0800","024A0801"}};
		item_parking_RadarVol = initItem(item_parking_RadarVol , R.string.CarReadarVol,parking_RadarVol,
				MyContants.SETTING_ITEM_TYPE_MULTI, Util.getData(data[2],0),
				Util.getData(data[8], 5));
		mRadarVedioView.mRadarMute = Util.getData(data[8], 5);
		mRadarVedioView.mRadarMuteHave = Util.getData(data[2],0) == 1;
		if (mRadarVedioView.getShow()&&!SystemInfo.getInstance().hasAVM()) {
			mRadarVedioView.RefreshUpdata();
		}
		parkingList=addToSettingItem(parkingList, item_parking_RadarVol);

		//Strat Stop
		Object[][] obj_startStop =
				{{R.string.hw_gm_close , R.string.hw_gm_open }
						,{"024A0D00","024A0D01"}};
		item_Start_Stop = initItem(item_Start_Stop,R.string.jp_auto_start_stop, obj_startStop,
				MyContants.SETTING_ITEM_TYPE_MULTI,1,
				Util.getData(data[8], 4));
		parkingList=addToSettingItem(parkingList, item_Start_Stop);

		if (parkingmenu == null) {
			parkingmenu = new MenuItem();
		}
		parkingmenu.setMenuTitle(getStr(R.string.parkandmanoeuvring));
		parkingmenu.setSettingItem(parkingList);

		allMenu = addToMenu(allMenu, parkingmenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	//所有设置
	ISettingItem item_all_setting_reset =  null;
	//驾驶员辅助系统
	ISettingItem item_driver_Assustance_reset =  null;
	//驻车和调车
	ISettingItem item_parking_and_Manoeurvring_reset =  null;
	//车灯
	ISettingItem item_Light_reset =  null;
	//后视镜和刮水器
	ISettingItem item_MirrorsAndWipers_reset =  null;
	//打开和关闭
	ISettingItem item_OpenAndClose_reset =  null;
	//多功能显示
	ISettingItem item_MuitifunctionDisplay_reset = null;
	//智能空调
	ISettingItem item_smart_air = null;

	ArrayList<ISettingItem> resetListMenu =  null;
	IMenuItem resetmenuMeter = null;


	@Override
	public String getStr(int str_id) {
		return mServiceContext.getResources().getString(str_id);
	}

	private ISettingItem initItem(ISettingItem settingItem,int itemTitle,Object[][]settings,int dialogtype,int have
			,int curValue){
		if (settingItem == null) {
			settingItem = new  SettingItem();
			settingItem.setItemTitleRid(itemTitle);
			settingItem.setItemType(dialogtype);
			settingItem.setItemDialogObject(settings);
		}

		settingItem.setVisible(have == 1 ? true:false);

		settingItem.setItemIndex(curValue);
		return settingItem;
	}

	private void InitSetResetSetting(){
		//所有设置
		Object[][] all_setting =
				{{R.string.space}
						,{"011A80" }};

		item_all_setting_reset = initItem(item_all_setting_reset, R.string.AllSetting,all_setting,
				MyContants.SETTING_ITEM_TYPE_SINGLE,1,0);

		//驾驶员辅助系统
		Object[][] driver_Assustance_reset =
				{{R.string.space}
						,{"011A40" }};
		item_driver_Assustance_reset = initItem(item_driver_Assustance_reset,R.string.DriverAssistance,driver_Assustance_reset,
				MyContants.SETTING_ITEM_TYPE_SINGLE,1,0);

		//驻车和调车
		Object[][] parking_and_Manoeurvring_reset =
				{{R.string.space}
						,{"011A20" }};
		item_parking_and_Manoeurvring_reset = initItem(item_parking_and_Manoeurvring_reset,R.string.InTheCarAndShunting,parking_and_Manoeurvring_reset,
				MyContants.SETTING_ITEM_TYPE_SINGLE,1,0);
		//车灯
		Object[][] Light_reset =
				{{R.string.space}
						,{"011A10" }};
		item_Light_reset =  initItem(item_Light_reset,R.string.AutomativeLighting,Light_reset,
				MyContants.SETTING_ITEM_TYPE_SINGLE,1,0);
		//后视镜和刮水器
		Object[][] MirrorsAndWipers_reset =
				{{R.string.space}
						,{"011A08" }};
		item_MirrorsAndWipers_reset = initItem(item_MirrorsAndWipers_reset,R.string.MirrWipReversed,MirrorsAndWipers_reset,
				MyContants.SETTING_ITEM_TYPE_SINGLE,1,0);

		//打开和关闭
		Object[][] OpenAndClose_reset =
				{{R.string.space}
						,{"011A04" }};
		item_OpenAndClose_reset = initItem(item_OpenAndClose_reset,R.string.DoorAndWindowSwitch,OpenAndClose_reset,
				MyContants.SETTING_ITEM_TYPE_SINGLE,1,0);
		//多功能显示

		Object[][] MuitifunctionDisplay_reset =
				{{R.string.space}
						,{"011A02" }};
		item_MuitifunctionDisplay_reset = initItem(item_MuitifunctionDisplay_reset,R.string.MultifunctionalDisplay,MuitifunctionDisplay_reset,
				MyContants.SETTING_ITEM_TYPE_SINGLE,1,0);


		String[][] strSmartAir =
				{{getStr(R.string.hw_gm_close),"DefogWindow","WarnMyFeet","CoolMyFeet","WarmHands",
				"FreshAir","RapidCooling"}
						,{"023A2D00","023A2D01","023A2D02","023A2D03",
						"023A2D04","023A2D05","023A2D06",}};
		if(item_smart_air == null){
			item_smart_air = new SettingItem();
		}
		item_smart_air.setItemTitle(getStr(R.string.str_smart_air_conditioner));
		item_smart_air.setItemDialogStr(strSmartAir);



		//轮胎压力监控显示
		Object[][] tyre_pressure =
				{{R.string.space},{"024B0101"}};
		item_tyre_pressure =  initItem(item_tyre_pressure, R.string.golftpmsshow ,tyre_pressure,
				MyContants.SETTING_ITEM_TYPE_SINGLE,1, 0);
		if (tyreList == null) {
			tyreList=new ArrayList<ISettingItem>();
		}
		tyreList = addToSettingItem(tyreList,item_tyre_pressure);
		//冬季轮胎车速报警
		Object[][] tyre_Winter_speed_alarm =
				{{ R.string.hw_gm_close , R.string.hw_gm_open }
						,{"024B0200","024B0201"}};
		item_tyre_Winter_speed_alarm = initItem(item_tyre_Winter_speed_alarm, R.string.SpeedWarning ,tyre_Winter_speed_alarm,
				MyContants.SETTING_ITEM_TYPE_MULTI,1, 0);
		tyreList = addToSettingItem(tyreList,item_tyre_Winter_speed_alarm);
		//车速报警值
		Object[][] tyre_alarm_value =
				{{R.string.space},{"024B03"}};
		item_tyre_alarm_value = initItem(item_tyre_alarm_value, R.string.SpeedWarningData ,tyre_alarm_value,
				MyContants.SETTING_ITEM_TYPE_OTHERS_BIG,1, 0);
		item_tyre_alarm_value.setItemIndexMax(240);
		item_tyre_alarm_value.setItemIndexMin(30);
		item_tyre_alarm_value.setItemIndexSetup(10);
		item_tyre_alarm_value.setUnit("Km/h");
//		tyreList = addToSettingItem(tyreList,item_tyre_alarm_value);
		Object[][] tyre_pressure_check =
				{{ R.string.Standard , R.string.comfortable , R.string.fullLoad }
						,{"024B0400","024B0401","024B0402"}};
		item_tyre_pressure_check = initItem(item_tyre_pressure_check, R.string.directTirePressureTest ,tyre_pressure_check,
				MyContants.SETTING_ITEM_TYPE_MULTI,1, 0);
		tyreList = addToSettingItem(tyreList,item_tyre_pressure_check);
		if (tyremenu == null) {
			tyremenu = new MenuItem();
		}


		tyremenu.setMenuTitle(getStr(R.string.tireSetting));
		tyremenu.setSettingItem(tyreList);
		allMenu = addToMenu(allMenu, tyremenu);

		if (resetListMenu == null) {
			resetListMenu = new ArrayList<ISettingItem>();
		}
		resetListMenu=addToSettingItem(resetListMenu, item_all_setting_reset);
		resetListMenu=addToSettingItem(resetListMenu, item_driver_Assustance_reset);
		resetListMenu=addToSettingItem(resetListMenu, item_parking_and_Manoeurvring_reset);
		resetListMenu=addToSettingItem(resetListMenu, item_Light_reset);
		resetListMenu=addToSettingItem(resetListMenu, item_MirrorsAndWipers_reset);
		resetListMenu=addToSettingItem(resetListMenu, item_OpenAndClose_reset);
		resetListMenu=addToSettingItem(resetListMenu, item_MuitifunctionDisplay_reset);
		resetListMenu=addToSettingItem(resetListMenu, item_smart_air);
		if (resetmenuMeter == null) {
			resetmenuMeter = new MenuItem();
		}

		resetmenuMeter.setMenuTitle(getStr(R.string.Restorefactorysettings));
		resetmenuMeter.setSettingItem(resetListMenu);
		if (allMenu == null) {
			allMenu = new ArrayList<IMenuItem>();
		}
		allMenu=addToMenu(allMenu, resetmenuMeter);

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);

	}
	int mAirmRearLock = -1;
	private byte[] preData = null;
	boolean misFirst = true;
	int cycleMode = 2;
	private int temp_unit = 0;
	private float step = 0.5f;
	private void ReadAirInfo(byte[] pData, int size) {
		if(!Util.checkDiff(pData,preData,size,2)){
			return;
		}
		preData = pData;
		air_obj.airPower(Util.getData(pData[2],6));
		air_obj.ACMax(Util.getData(pData[2],5)==1?2:0);
		air_obj_rear.airPower(Util.getData(pData[2],4));
		air_obj.autoMode(Util.getData(pData[2],3));
		air_obj.Sync(Util.getData(pData[2],2));
		air_obj_rear.autoMode(Util.getData(pData[2],1));
		air_obj.rearDisFog(Util.getData(pData[2],0));
		air_obj.setRearLock(Util.getData(pData[3],7));
		air_obj.AC(Util.getData(pData[3],6));
		// 1 摄氏度 0 华氏度
		temp_unit = Util.getData(pData[3], 5);
		air_obj.cycleMode(Util.getData(pData[3],4)==1?1:2);
		cycleMode = air_obj.getCycleMode();
		air_obj_rear.rightChairHeat(Util.getData(pData[3],2,3));
		air_obj_rear.leftChairHeat(Util.getData(pData[3],0,1));
		air_obj.rightChairWind(Util.getData(pData[4],6,7));
		air_obj.leftChairWind(Util.getData(pData[4],4,5));
		air_obj.rightChairHeat(Util.getData(pData[4],2,3));
		air_obj.leftChairHeat(Util.getData(pData[4],0,1));
		air_obj.setAutoLevel(Util.getData(pData[5],6,7)+1);
		air_obj.setGCleanStatus(Util.getData(pData[5],5));
		air_obj.setHeatSteer(Util.getData(pData[5],4));
		air_obj.steerChairHeat(Util.getData(pData[5],3));
		air_obj.frontDisFog(Util.getData(pData[5],2));
		if (Util.get1byteToShort(pData[6])==0x03) {
			air_obj.windMode(1);
		} else if (Util.get1byteToShort(pData[6])==0x05) {
			air_obj.windMode(3);
		} else if (Util.get1byteToShort(pData[6])==0x06) {
			air_obj.windMode(2);
		} else if (Util.get1byteToShort(pData[6])==0x0B) {
			air_obj.windMode(4);
		} else if (Util.get1byteToShort(pData[6])==0x0C) {
			air_obj.windMode(5);
		} else if (Util.get1byteToShort(pData[6])==0x0D) {
			air_obj.windMode(6);
		} else if (Util.get1byteToShort(pData[6])==0x0E) {
			air_obj.windMode(7);
		} else if (Util.get1byteToShort(pData[6])==0x00) {
			air_obj.windMode(0);
		}
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.get1byteToShort(pData[7]));

		step = 0.5f;
		leftTemp = Util.get1byteToShort(pData[8]);
		if ((pData[8] & 0xFF) == 0xFE) {
			air_obj.setLeftTemp("LOW");
		} else if ((pData[8] & 0xFF) == 0xFF) {
			air_obj.setLeftTemp("HI");
		} else {
			float temp = Util.get1byteToShort(pData[8]) * step;
			if (temp_unit == 0) {
				air_obj.setLeftTemp("" + Math.round(((temp * 9 / 5) + 32)) + "℉");
			} else {
				air_obj.setLeftTemp("" + temp + "℃");
			}
		}
		rightTemp = Util.get1byteToShort(pData[9]);
		if ((pData[9] & 0xFF) == 0xFE) {
			air_obj.setRightTemp("LOW");
		} else if ((pData[9] & 0xFF) == 0xFF) {
			air_obj.setRightTemp("HI");
		} else {
			float temp = Util.get1byteToShort(pData[9]) * step;
			if (temp_unit == 0) {
				air_obj.setRightTemp("" + Math.round(((temp * 9 / 5) + 32)) + "℉");
			} else {
				air_obj.setRightTemp("" + temp + "℃");
			}
		}
		rearTemp = Util.get1byteToShort(pData[12]);
		if ((pData[12] & 0xFF) == 0xFE) {
			air_obj_rear.setRightTemp("LOW");
			air_obj_rear.setLeftTemp("LOW");
		} else if ((pData[12] & 0xFF) == 0xFF) {
			air_obj_rear.setRightTemp("HI");
			air_obj_rear.setLeftTemp("HI");
		} else {
			float temp = Util.get1byteToShort(pData[12]) * step;
			if (temp_unit == 0) {
				air_obj_rear.setRightTemp("" + Math.round(((temp * 9 / 5) + 32)) + "℉");
				air_obj_rear.setLeftTemp("" + Math.round(((temp * 9 / 5) + 32)) + "℉");
			} else {
				air_obj_rear.setRightTemp("" + temp + "℃");
				air_obj_rear.setLeftTemp("" + temp + "℃");
			}
		}
		air_obj_rear.windLevelMax(7);
		air_obj_rear.windLevel(Util.getData(pData[11],4,7));
		//外部温度
		float outTemp = Util.get1byteToShort(pData[13])*0.5f - 40.0f;
		if (temp_unit == 0) {
			mCanbusData.outdoortemp = ((outTemp * 9 / 5) + 32) + mServiceContext.getString(R.string.Fahrenheit);
		}else {
			mCanbusData.outdoortemp = outTemp + mServiceContext.getString(R.string.Centigrade);
		}

		if (Util.getData(pData[11],0,3) == 0x00) {
			air_obj_rear.windMode(0);
		} else if (Util.getData(pData[11],0,3) == 0x03) {
			air_obj_rear.windMode(1);
		} else if (Util.getData(pData[11],0,3) == 0x05) {
			air_obj_rear.windMode(3);
		} else if (Util.getData(pData[11],0,3) == 0x06) {
			air_obj_rear.windMode(2);
		}
		if(Util.isPort()){
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>=0)
					&&CanApp.air_show ) {
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
				mAirView.Refresh();

			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		} else {
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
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

		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[0]);
	}
	private String OutSideTemp(int unit,float temperature){
		String string = "";
		if (unit == 1) {
			string =   String.format("%.1f", temperature)
					+ mServiceContext.getString(R.string.Centigrade);
		}
		else {
			temperature = (float) (temperature*1.8 + 32);
			string =   String.format("%d", (int)temperature)
					+ mServiceContext.getString(R.string.Fahrenheit);
		}
		return string;
	}

	private String LeftRightTemp(int unit,float temperature){
		String string = "";
		if (temperature == 0xFE) {
			string = "Low";
		}
		else if (temperature ==  0xFF) {
			string = "Hi";
		}
		else {
			if (unit == 1) {
				string = String.format(Locale.ENGLISH,"%.1f",temperature/2.0f)
						+ CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
			} else {
				string = (String.format("%d", (int)temperature/2)
						+ CanApp.GetInstance().getApplicationContext().getString(R.string.Fahrenheit));
			}
		}
		return string;
	}

	//空调
	ISettingItem item_air_auto = null;
	//空调净化度
	ISettingItem item_air_Clear_pro = null;
	ArrayList<ISettingItem> airListMenu =  null;
	IMenuItem airmenuMeter = null;

	private byte[] mAirDate2 = null;
	private void ReadAirInfo_2(byte[] pData, int size) {
		air_obj.setAutoLevel(Util.getData(pData[4],6,7)+1);
		air_obj.cycleMode(Util.getData(pData[6],4)==1?3:cycleMode);
		air_obj.autoDisFog(Util.getData(pData[5],1));

		item_smart_air.setItemIndex(Util.getData(pData[6],5,7));

		if(Util.isPort()){
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>=0)
					&&CanApp.air_show ) {
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
				mAirView.Refresh();

			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		} else {
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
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

		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[0]);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);

	}

	private byte[] mDataConsumerInfo = null;
	/*********
	 * 舒适性电器
	 * @param pData
	 * @param size
	 */
	private void ReadConsumerInfo(byte[] pData, int size) {
		boolean isChange = false;
		if (mDataConsumerInfo == null) {
			mDataConsumerInfo = new byte[12];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataConsumerInfo, pData);
		}
		if (pData[2] == 0) {
			mCanbusData.m_ConvConsumerValue = "1/4";
		}
		else if (pData[2] == 1) {
			mCanbusData.m_ConvConsumerValue = "3/8";
		}
		else if (pData[2] == 2) {
			mCanbusData.m_ConvConsumerValue = "1/2";
		}
		else if (pData[2] == 3) {
			mCanbusData.m_ConvConsumerValue = "1";
		}
		else if (pData[2] == 4) {
			mCanbusData.m_ConvConsumerValue = "3/2";
		}
		else if (pData[2] == 5) {
			mCanbusData.m_ConvConsumerValue = "2";
		}
		if (pData[11] == 1) {
			mCanbusData.m_ConvConsumerUnit = "gal/h";
		}
		else {
			mCanbusData.m_ConvConsumerUnit = "l/h";
		}
		mCanbusData.m_ConvConsumer = pData[3];
		if (isChange) {
			mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
			NotifyUI(mCanbusData,VW_GOLF_TYPES.RefreshType_ConunmInfo);
		}

	}
	private byte[] mDataCarDrivingInfo = null;
	private void ReadCarDrivingInfo_start(byte[] pData, int size) {
		boolean isChange = false;
		if (mDataCarDrivingInfo == null) {
			mDataCarDrivingInfo = new byte[11];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataCarDrivingInfo, pData);
		}
		if (Util.get2byteToInt(pData[2], pData[3]) == 0xffff) {
			mCanbusData.m_AvgConsumStart = "--";
		}
		else {
			mCanbusData.m_AvgConsumStart = String.format("%.1f", Util.get2byteToInt(pData[2], pData[3])*0.1) + "L/100KM";
		}
		if (Util.get2byteToInt(pData[4], pData[5]) == 0xffff) {
			mCanbusData.m_RangeXuHang = "--";
		}
		else {
			mCanbusData.m_RangeXuHang = String.format("%d", Util.get2byteToInt(pData[4], pData[5])) + "km";
		}
		mCanbusData.m_DistanceStart = String.format("%.1f", Util.get2byteToInt(pData[6], pData[7])*0.1) + "km";
		mCanbusData.m_AvgSpeedStart = String.format("%d", Util.get1byteToShort(pData[10])) + "km/h";
		int times = Util.get2byteToInt(pData[8], pData[9]);
		mCanbusData.m_TravelTimeStart = times / 60 + ":" + String.format("%02d", times % 60);

		if (isChange) {
			mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
			NotifyUI(mCanbusData,VW_GOLF_TYPES.RefreshType_CarDrivingInfo);
		}

	}

	private byte[] mCarDrivingInfo_long = null;
	private void ReadCarDrivingInfo_long(byte[] pData, int size) {
		boolean isChange = false;
		if (mCarDrivingInfo_long == null) {
			mCarDrivingInfo_long = new byte[11];
			isChange = true;
		}
		else {
			isChange = !isSame(mCarDrivingInfo_long, pData);
		}
		if (Util.get2byteToInt(pData[2], pData[3]) == 0xffff) {
			mCanbusData.m_AvgConsumLong = "--";
		}
		else {
			mCanbusData.m_AvgConsumLong = String.format("%.1f", Util.get2byteToInt(pData[2], pData[3])*0.1) + "L/100KM";
		}
		mCanbusData.m_DistanceLongTerm = String.format("%.1f", Util.get2byteToInt(pData[6], pData[7])*0.1) + "km";
		mCanbusData.m_AvgSpeedLong = String.format("%d", Util.get1byteToShort(pData[10])) + "km/h";

		int times = Util.get2byteToInt(pData[8], pData[9]);
		mCanbusData.m_TravelTimeLong = times / 60 + ":" + String.format("%02d", times % 60);
		if (isChange) {
			mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
			NotifyUI(mCanbusData, VW_GOLF_TYPES.RefreshType_CarDrivingInfo);
		}

	}

	private byte[] mCarDrivingInfo_Since_Refuelling = null;
	private void ReadCarDrivingInfo_Since_Refuelling(byte[] pData, int size) {
		boolean isChange = false;
		if (mCarDrivingInfo_Since_Refuelling == null) {
			mCarDrivingInfo_Since_Refuelling = new byte[11];
			isChange = true;
		}
		else {
			isChange = !isSame(mCarDrivingInfo_Since_Refuelling, pData);
		}
		if (Util.get2byteToInt(pData[2], pData[3]) == 0xffff) {
			mCanbusData.m_AvgConsumReful = "--";
		}
		else {
			mCanbusData.m_AvgConsumReful = String.format("%.1f", Util.get2byteToInt(pData[2], pData[3])*0.1) + "L/100KM";
		}
		mCanbusData.m_DistanceRefuel = String.format("%.1f", Util.get2byteToInt(pData[6], pData[7])*0.1) + "km";
		mCanbusData.m_AvgSpeedReful = String.format("%d", Util.get1byteToShort(pData[10])) + "km/h";
		int times = Util.get2byteToInt(pData[8], pData[9]);
		mCanbusData.m_TravelTimeReful = times / 60 + ":" + String.format("%02d", times % 60);
		if (isChange) {
			mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
			NotifyUI(mCanbusData, VW_GOLF_TYPES.RefreshType_CarDrivingInfo);
		}
	}

	private byte[] mDataBaseCarInfo = null;
	private void BaseCarInfo_2(byte[] pData, int size) {
		boolean isChange = false;
		if (mDataBaseCarInfo == null) {
			mDataBaseCarInfo = new byte[12];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataBaseCarInfo, pData);
		}
		if (Util.get1byteToShort(pData[9]) == 0) {
			mCanbusData.mWaterTemp = "--";
		}
		else {
			mCanbusData.mWaterTemp = String.valueOf(Util.get1byteToShort(pData[9]) - 40) + "℃";
		}

		updateItemOBDData(mCanbusData.mObdsomeInfo.mItemOBDDatas,
				R.string.ODB_Watertemp,R.drawable.odb_watertemp,
				true,mCanbusData.mWaterTemp);

		mCanbusData.mRotationRate = String.valueOf(Util.get2byteToInt(pData[10], pData[11]));
		updateItemOBDData2(mCanbusData.mObdsomeInfo.mItemOBDDatas_2,R.string.ODB_Enginespeed,
				mCanbusData.mRotationRate,"RPM");

		if (pData[8] == 0) {
			mCanbusData.mOilTemp = "--";
		}
		else
		{
			mCanbusData.mOilTemp = String.valueOf(Util.get1byteToShort(pData[8]) - 40) + "℃";
		}

		updateItemOBDData2(mCanbusData.mObdsomeInfo.mItemOBDDatas_2,R.string.OilTempeture,
				mCanbusData.mOilTemp,"℃");
		if (isChange) {
			mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
			NotifyUI(mCanbusData, pData[1]);
		}
	}

	private void BaseCarInfo_1(byte[] pData, int size) {
		boolean iffresh = false;
		if (mDataCarInfo_1[4] != pData[4]) {
			mDataCarInfo_1[4] = pData[4];
			mCanbusData.mObdsomeInfo.mFront = mDoorView.mFront = Util.getData(pData[4], 2);
			mCanbusData.mObdsomeInfo.mRear = mDoorView.mRear = Util.getData(pData[4], 3);
			mCanbusData.mObdsomeInfo.mFrontLeft = mDoorView.mFrontLeft = Util.getData(pData[4], 7);
			mCanbusData.mObdsomeInfo.mFrontRight = mDoorView.mFrontRight = Util.getData(pData[4], 6);
			mCanbusData.mObdsomeInfo.mRearLeft = mDoorView.mRearLeft = Util.getData(pData[4], 5);
			mCanbusData.mObdsomeInfo.mRearRight = mDoorView.mRearRight = Util.getData(pData[4], 4);

			int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
					+ mDoorView.mFrontLeft + mDoorView.mFrontRight
					+ mDoorView.mRearLeft + mDoorView.mRearRight;
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				if (mCanbusData.mObdsomeInfo.mCanShowDoorInfo) {
					mDoorView.RefreshWithoutTimeout();
				} else {
					mDoorView.HideMsg();
				}
			}
			iffresh = true;
			//mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
			//NotifyUI(mCanbusData, pData[1]);
		}

		if (mDataCarInfo_1[5] != pData[5] || mDataCarInfo_1[6] != pData[6]) {
			mCanbusData.mSCurOil = Integer.toString( Util.byteToInt(pData[5])) +
					"."+ Integer.toString( Util.byteToInt(pData[6]));
			mDataCarInfo_1[5] = pData[5] ;
			mDataCarInfo_1[6] = pData[6];
			updateItemOBDData2(mCanbusData.mObdsomeInfo.mItemOBDDatas_2,R.string.InstantConsum,
					mCanbusData.mSCurOil,"L/100KM");
			iffresh = true;
		}
		if (mDataCarInfo_1[7] != pData[7]) {
			mDataCarInfo_1[7] = pData[7];
			mCanbusData.mbOFFROAD = (Util.getData(pData[7], 7) == 1) ? true : false;
			if (item_off_road_Key == null) {
				item_off_road_Key =new SettingItem();

				item_off_road_Key.setItemTitleRid(R.string.OFFROAD_Key);
				Object[][] off_road =
						{{R.string.close,R.string.open}
								,{"024A0A00","024A0A01"}};
				item_off_road_Key.setItemDialogObject(off_road);
				item_off_road_Key.setItemType(MyContants.SETTING_NO_DIALOG);
			}
			item_off_road_Key.setVisible(Util.getData(pData[7], 7) == 1 ? true:false);

			item_off_road_Key.setItemIndex(Util.getData(pData[7], 6));
			if (parkingList == null) {
				parkingList = new ArrayList<ISettingItem>();
			}
			parkingList=addToSettingItem(parkingList, item_off_road_Key);
			if (item_off_road_Pic == null) {
				item_off_road_Pic =new SettingItem();
				item_off_road_Pic.setItemTitleRid(R.string.OFFROAD_PIC);
				Object[][] off_road_pic =
						{{R.string.hw_gm_close,R.string.hw_gm_open}
								,{"024A0A00","024A0A01"}};
				item_off_road_Pic.setItemDialogObject(off_road_pic);
			}

			item_off_road_Pic.setVisible(Util.getData(pData[7], 7) == 1 ? true:false);
			item_off_road_Pic.setItemIndex(Util.getData(pData[7], 5));

			parkingList=addToSettingItem(parkingList, item_off_road_Pic);
			if (parkingmenu == null) {
				parkingmenu = new MenuItem();
				parkingmenu.setMenuTitle(getStr(R.string.parkandmanoeuvring));
			}

			parkingmenu.setSettingItem(parkingList);

			allMenu = addToMenu(allMenu, parkingmenu);

			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData,0);

		}

		if (mDataCarInfo_1[8] != pData[8] || mDataCarInfo_1[9] != pData[9]
				||	mDataCarInfo_1[10] != pData[10] || mDataCarInfo_1[11] != pData[11]) {
			mDataCarInfo_1[8] = pData[8];
			mDataCarInfo_1[9] = pData[9];
			mDataCarInfo_1[10] = pData[10];
			mDataCarInfo_1[11] = pData[11];
			mCanbusData.mbBatteryVNormal = Util.getData(pData[8], 7) == 1 ? false:true;
			mCanbusData.mbResidualOilNormal = Util.getData(pData[8], 6) == 1 ? false:true;
			mCanbusData.mbIsBeltsNormal = Util.getData(pData[8], 5) == 1 ? false:true;
			mCanbusData.mbCleanFluidNormal = Util.getData(pData[8], 4) == 1 ? false:true;

			if (mCanbusData.mbIsBeltsNormal ) {
				mCanbusData.mbIsBelts = R.string.ODB_fasten;
			}
			else {
				mCanbusData.mbIsBelts = R.string.ODB_Notfasten;
			}

			updateItemOBDData(mCanbusData.mObdsomeInfo.mItemOBDDatas,
					R.string.ODB_Belts,R.drawable.odb_belts,
					mCanbusData.mbIsBeltsNormal,mCanbusData.mbIsBelts);

			if (mCanbusData.mbCleanFluidNormal) {
				mCanbusData.mbIsCleanFluid = R.string.ODB_Normal;
			}
			else {
				mCanbusData.mbIsCleanFluid = R.string.ODB_CleaningfluidLow;
			}

			updateItemOBDData(mCanbusData.mObdsomeInfo.mItemOBDDatas,R.string.ODB_Cleaningfluid,
					R.drawable.odb_cleaningfluid,mCanbusData.mbCleanFluidNormal,
					mCanbusData.mbIsCleanFluid);

			mCanbusData.mResidualOil = Util.get1byteToShort(pData[9])+"L";

			updateItemOBDData(mCanbusData.mObdsomeInfo.mItemOBDDatas,
					R.string.ODB_Residualoil,R.drawable.odb_residualoil,
					mCanbusData.mbResidualOilNormal,mCanbusData.mResidualOil);


			mCanbusData.mfBatteryV = Integer.toString( Util.byteToInt(pData[10])) +
					"."+ Integer.toString( Util.byteToInt(pData[11]))
					+ "V";
			updateItemOBDData(mCanbusData.mObdsomeInfo.mItemOBDDatas,
					R.string.ODB_Batteryvoltage,R.drawable.odb_batteryvoltage,
					mCanbusData.mbBatteryVNormal,mCanbusData.mfBatteryV);
			iffresh = true;

		}
		if (iffresh) {
			mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
			NotifyUI(mCanbusData, pData[1]);
		}
	}

	private void ReadBaseInfo(byte[] pData, int size) {
		String mString = "";
		boolean needNotifyUI = false;
		for (int i = 0; i < size; i++) {
			mString = Integer.toHexString(pData[i] & 0xff)+" ";
		}
		LogUtil.i("whj", mString);
		boolean haveradarChange = false;
		if (mDataTemp[0] != pData[2]) {
			mDataTemp[0] = pData[2];
			mCanbusData.mMute = Util.getData(pData[2], 7) == 1 ? true:false;

			haveradarChange = Util.getData(pData[2], 5) == 1 ? true:false;
			if (haveradarChange != mCanbusData.mHaveRadar) {
				mCanbusData.mHaveRadar = haveradarChange;
				haveradarChange = true;
			}

			if (!mCanbusData.mHaveRadar) {
				if (mRadarVedioView.getShow()) {
					mRadarVedioView.HideMsg();
				}
				if (mRadarView.getShow()) {
					mRadarView.HideMsg();
				}
			}
			else {
				if(!SystemInfo.getInstance().hasAVM()){
					if (!mRadarView.getShow() && haveradarChange&&!SystemInfo.getInstance().hasAVM()) {
						mRadarView.RefreshWithoutTimeout();
					}
					if (mbackCarStatus == START) {
						if (!mRadarVedioView.getShow()&&!SystemInfo.getInstance().hasAVM()) {
							mRadarVedioView.RefreshWithoutTimeout();
						}
					}
				}
			}

			if (mCanbusData.misPark != Util.getData(pData[2], 3)) {
				mCanbusData.misPark = (byte) Util.getData(pData[2], 3);
				if (mCanbusData.misPark == 1) {
					mCanbusData.mbBankbrake = R.string.ODB_Isdown;

				} else {
					mCanbusData.mbBankbrake = R.string.ODB_Notdown;
				}
				needNotifyUI = true;
				updateItemOBDData(mCanbusData.mObdsomeInfo.mItemOBDDatas,R.string.ODB_Handbrake,R.drawable.odb_handbrake,
						(mCanbusData.misPark == 0 ? false:true),mCanbusData.mbBankbrake);
			}

			mCanbusData.misRev = Util.getData(pData[2], 2) == 1 ? true:false;
			mCanbusData.mIllState = (byte) Util.getData(pData[2], 1);
			mCanbusData.mAccState = (byte) Util.getData(pData[2], 0);
		}

		//无线充电
		if(mCanbusData.mWirelessCharging != pData[11]){
			mCanbusData.mWirelessCharging = pData[11];
			if(mCanbusData.mWirelessCharging == 0){
				mCanbusData.mbWirelessCharging = R.string.disconnected;
			}else if(mCanbusData.mWirelessCharging == 1){
				mCanbusData.mbWirelessCharging = R.string.idle;
			} else if(mCanbusData.mWirelessCharging == 2){
				mCanbusData.mbWirelessCharging = R.string.mp_charging;
			}
			needNotifyUI = true;
			updateItemOBDData(mCanbusData.mObdsomeInfo.mItemOBDDatas,R.string.wireless_charging,R.drawable.odb_batteryvoltage,
					(mCanbusData.mWirelessCharging == 2 ? true:false),mCanbusData.mbWirelessCharging);
		}

		String speed = String.format("%d",(Util.get1byteToShort(pData[3])));
		int speed_int=Util.get1byteToShort(pData[3]);
		if (!mCanbusData.mCurSpeed.equals(speed) ) {
			mCanbusData.mCurSpeed = speed;
			updateItemOBDData2(mCanbusData.mObdsomeInfo.mItemOBDDatas_2,R.string.ODB_Velocity,
					mCanbusData.mCurSpeed,"KM/h");
			updateSpeed(speed_int);
			//Utility.setSystemProperty(HCNConstants.AVM_SPEED,speed);
			needNotifyUI = true;
		}

		if (mDataTemp[2] != pData[4] || mDataTemp[3] != pData[5]) {
			mDataTemp[2] = pData[4];
			mDataTemp[3] = pData[5];
			if ((pData[5] & 0xFF) != 0) {
				handleSWCPress(pData[4] & 0xFF);
			} else {// 释放按键
				handleSWCRelease(mCurrentSWCKeyCode);
			}
		}

		if (mDataTemp[5] != pData[7]) {
			int brightness = (pData[7] & 0xFF);
			handleCanIlluminPWM(brightness);
			mDataTemp[5] = pData[7];
		}

		if (mDataTemp[6] != pData[8] || mDataTemp[7] != pData[9]) {
			mDataTemp[6] = pData[8];
			mDataTemp[7] = pData[9];
			ReadAngleInfo(pData[8], pData[9]);
		}

		if (needNotifyUI) {
			mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
			NotifyUI(mCanbusData, pData[1]);
		}

	}


	@Override
	public void handleSWCPress(int keycode) {
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = 0;
		mHandler.removeMessages(SWC_LONG_PRESS);
		Log.i("whj_key", "handleSWCPress " + keycode + "  mbSWCLongPress " + mbSWCLongPress);
		mSWCKeyIntervalTime = System.currentTimeMillis();
		switch (keycode) {
			case 0x00:
				break;
			case 0x01:// 音量长按500MS
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				PerformSWCKey(mCurrentSWCKeyCode);
				break;
			case 0x05:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
						BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				PerformSWCKey(mCurrentSWCKeyCode);
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0b:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				PerformSWCKey(OpandoraKeyIndex.KEY_MODE);
				break;
			case 0x0c:
				if (mCanDrivingModeSelect.getShow()) {
					SendData(canBusSendSetData, Util.MakeWord((byte)nextMode(), (byte)0x8B), Util.MakeWord((byte)0, (byte)0x00));
				}
				mCanDrivingModeSelect.RefreshWithoutTimeout();
				break;
			case 0x0D:
				Util.goToFragment(mServiceContext,MixPowerFragment.class.getName());
				break;
			default:
				mCurrentSWCKeyCode = 0;
				break;
		}

	}

	private int nextMode() {
		// TODO Auto-generated method stub

		if (mHaveDrivingModeList != null && mHaveDrivingModeList.size() > 0) {
			for (int i = 0; i < mHaveDrivingModeList.size(); i++) {
				if (mDrivingModeInfo.m_bDriveMode == mHaveDrivingModeList.get(i)) {
					int n = (i+1) % mHaveDrivingModeList.size();
					return mHaveDrivingModeList.get(n);
				}
			}
		}
		return 0;
	}

	@Override
	public void handleSWCRelease(int keycode) {
		Log.i("whj_key", "handleSWCRelease removeMessages SWC_LONG_PRESS" + keycode + "  mbSWCLongPress " + mbSWCLongPress);
		mHandler.removeMessages(SWC_LONG_PRESS);
		mCurrentSWCKeyCode = -1;
		mSWCKeyIntervalTime = 0;
		Log.i("whj_key", "handleSWCRelease keycode" + mCurrentSWCKeyCode + "  mbSWCLongPress " + mbSWCLongPress);

		if (mbSWCLongPress) {
			mbSWCLongPress = false;
			return;
		}
		switch(keycode){
			case OpandoraKeyIndex.KEY_SEEK_UP:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP);
				break;
			case OpandoraKeyIndex.KEY_SEEK_DOWN:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN);
				break;
			case OpandoraKeyIndex.KEY_UICC_SETTINGS:
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_SETTINGS);
				break;
		}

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
			case OpandoraKeyIndex.KEY_SEEK_UP:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,CallbackConstant.KeyStatus.KeyLongPress);
				mHandler.removeMessages(SWC_LONG_PRESS);
				break;
			case OpandoraKeyIndex.KEY_SEEK_DOWN:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,CallbackConstant.KeyStatus.KeyLongPress);
				mHandler.removeMessages(SWC_LONG_PRESS);
				break;
			case OpandoraKeyIndex.KEY_UICC_SETTINGS:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				PerformSWCKey(OpandoraKeyIndex.KEY_MODE);
				mHandler.removeMessages(SWC_LONG_PRESS);
			default:
				mbSWCLongPress = false;
				break;
		}
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	private void ReadAngleInfo(byte pHData,byte pLdata) {
		int eps = 0;

		int direction=0;
		//	String str_eps;
		short data = Util.MakeWordShort(pLdata, pHData);
		if (data < 0) {
			eps = ~data - 1;
			eps = Math.abs(eps);
			direction = 1;
			//		str_eps=""+eps;//360 左为+
		} else {
			direction = -1;
			eps = data;
			//		str_eps="-"+eps; //360 右为-
		}

		if (eps > 540) {
			eps = 540;
		}
		eps = eps*54/540;
		//LogUtil.i("whj", "direction = " + direction+" eps = " + eps);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}


	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		return GolfMenuItemData_TPMS;
	}

	private byte[] mCameraInfoData = null;
	private void ReadRearCameraInfo(byte[] pData, int size) {
		boolean ischang = false;
		if (mCameraInfoData == null) {
			ischang = true;
			mCameraInfoData = new byte[6];
		}
		else {
			ischang = !isSame(mCameraInfoData, pData);
		}
		mCanbusData.mSingleoOrDoublescreen = Util.getData(pData[2], 1);
		mCanbusData.mPanoramicRadarStop = Util.getData(pData[2], 0);
		mCanbusData.mCameraMode = Util.getData(pData[3], 0, 7);
		//发送和接收到的子模式对应的值不一致 需要转化之后才能再SENDCMD时正确发送
		int mPanoramicCameraMode =0;
		switch (Util.getData(pData[7], 0, 7)){
			case 0x11:
				mPanoramicCameraMode=0x10;
				break;
			case 0x12:
				mPanoramicCameraMode=0x11;
				break;
			case 0x13:
				mPanoramicCameraMode=0x12;
				break;
			case 0x14:
				mPanoramicCameraMode=0x13;
				break;
			case 0x21:
				mPanoramicCameraMode=0x14;
				break;
			case 0x22:
				mPanoramicCameraMode=0x15;
				break;
			case 0x23:
				mPanoramicCameraMode=0x16;
				break;
			case 0x24:
				mPanoramicCameraMode=0x17;
				break;
		}
		mCanbusData.mPanoramicCameraMode =mPanoramicCameraMode;
		int mSubMode = 0;
		switch (Util.getData(pData[8], 0, 7)) {
			case 0x00:
				break;
			case 0x01:
				mSubMode = 0x19;
				break;
			case 0x02:
				mSubMode = 0x1A;
				break;
			case 0x03:
				mSubMode = 0x1B;
				break;
			case 0x04:
				mSubMode = 0x1C;
				break;
			case 0x05:
				mSubMode = 0x1D;
				break;
			case 0x06:
				mSubMode = 0x1E;
				break;
			case 0x07:
				mSubMode = 0x1F;
				break;
			case 0x08:
				mSubMode = 0x16;
				break;
			case 0x09:
				mSubMode = 0x17;
				break;
			case 0x0A:
				mSubMode = 0x18;
				break;
		}
		mCanbusData.mPanoramicCameraSubMode = mSubMode;
//        if(mPanoramicCameraMode==0x16||mPanoramicCameraMode==0x17){
//			mCanbusData.mPanoramicCameraSubMode = mPanoramicCameraMode;
//		}
//		Log.e(TAG,"mPanoramicCameraMode"+mCanbusData.mPanoramicCameraMode+
//				" mPanoramicCameraSubMode-"+mCanbusData.mPanoramicCameraSubMode);

		updateBtnUI();
		if (pData[3] == 0) {
			mRadarVedioView.mHaveOrginalCarCamera = 0;

		}
		else {
			mRadarVedioView.mHaveOrginalCarCamera = 1;
			mCanbusData.mViewMode = pData[3];
		}

		mCanbusData.mBrightness = pData[4];//
		mRadarVedioView.mBrightness = pData[4];
		mCanbusData.mChroma = pData[6];//
		mRadarVedioView.mChroma = pData[6];//
		mCanbusData.mContrastRatio = pData[5];//
		mRadarVedioView.mContrastRatio = pData[5];//
		if (ischang) {
			if (mRadarVedioView.getShow()&&!SystemInfo.getInstance().hasAVM()) {
				mRadarVedioView.RefreshUpdata();
			}
		}

	}

	private void updateBtnUI() {
		setHighlight();
		if (btnlevel != BTNMENU_CAMERA && btnlevel != BTNMENU_MAIN&&btnlevel != BTNMENU_RADAR) {
			Button btn_temp;
			btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button1);
			btn_temp.setVisibility(View.VISIBLE);
			if (mCanbusData.mSingleoOrDoublescreen == 0) {
				btn_temp.setText(R.string.str_panorama_setting_panorama_single);
			} else {
				btn_temp.setText(R.string.str_panorama_setting_panorama_double);

			}
			btn_temp.setTextSize(17.0f);
		}
	}

	private byte[] mDataLeftAndRightRadarInfo = null;
	private void ReadLeftAndRightRadarInfo(byte[] pData, int size) {
		boolean isChange = false;
		if (mDataLeftAndRightRadarInfo == null) {
			mDataLeftAndRightRadarInfo = new byte[18];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataLeftAndRightRadarInfo, pData);
		}
		if (!isChange) {
			return;
		}
		mRadarView.mRearLeftWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[9])):0;
		mRadarView.mRearLeftMidWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[8])):0;
		mRadarView.mFrontLeftMidWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[7])):0;
		mRadarView.mFrontLeftWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[6])):0;

		mRadarView.mRearRightMidWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[4])):0;
		mRadarView.mRearRightWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[5])):0;
		mRadarView.mFrontRightWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[2])):0;
		mRadarView.mFrontRightMidWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[3])):0;


		mRadarVedioView.mRearLeftWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[9])):0;
		mRadarVedioView.mRearLeftMidWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[8])):0;
		mRadarVedioView.mFrontLeftMidWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[7])):0;
		mRadarVedioView.mFrontLeftWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[6])):0;

		mRadarVedioView.mRearRightMidWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[4])):0;
		mRadarVedioView.mRearRightWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[5])):0;
		mRadarVedioView.mFrontRightWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[2])):0;
		mRadarVedioView.mFrontRightMidWide = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[3])):0;

		if (mbackCarStatus == START) {
			if (mRadarVedioView.getShow()&&!SystemInfo.getInstance().hasAVM()) {// //更新
				mRadarVedioView.RefreshUpdata();
				mRadarView.RefreshUpdata();
			}
		} else {
			if (mCanbusData.mHaveRadar) {
				if (mRadarView.getShow()) {
					mRadarView.RefreshUpdata();
				}
				else if (!mRadarView.isManualClosed) {
					mRadarView.RefreshWithoutTimeout();
				}
			}
			else {
				if (mRadarView.getShow()) {
					mRadarView.HideMsg();
				}
			}
		}
	}

	private byte[] mDataRearFrontRadarInfo = null;
	private void ReadRearFrontRadarInfo(byte[] pData, int size) {
		boolean isChange = false;
		if (mDataRearFrontRadarInfo == null) {
			mDataRearFrontRadarInfo = new byte[18];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataRearFrontRadarInfo, pData);
		}
		if (!isChange) {
			return;
		}
		mRadarView.mRearLeft = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[2])):0;
		mRadarView.mRearMidLeft = mCanbusData.mHaveRadar?GetRadarLevel_8(Util.get1byteToShort(pData[3])):0;
		mRadarView.mRearMidRight = mCanbusData.mHaveRadar?GetRadarLevel_8(Util.get1byteToShort(pData[4])):0;
		mRadarView.mRearRight = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[5])):0;

		mRadarVedioView.mRearLeft = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[2])):0;
		mRadarVedioView.mRearMidLeft = mCanbusData.mHaveRadar?GetRadarLevel_8(Util.get1byteToShort(pData[3])):0;
		mRadarVedioView.mRearMidRight = mCanbusData.mHaveRadar?GetRadarLevel_8(Util.get1byteToShort(pData[4])):0;
		mRadarVedioView.mRearRight = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[5])):0;
		int frontLeft = Util.get1byteToShort(pData[6]);
		int frontMidleft = Util.get1byteToShort(pData[7]);
		int frontMidRight = Util.get1byteToShort(pData[8]);
		int frontFrontRight = Util.get1byteToShort(pData[9]);

		mRadarView.mFrontLeft = mCanbusData.mHaveRadar?GetRadarLevel_6(frontLeft):0;
		mRadarView.mFrontMidLeft = mCanbusData.mHaveRadar?GetRadarLevel_8(frontMidleft):0;
		mRadarView.mFrontMidRight = mCanbusData.mHaveRadar?GetRadarLevel_8(frontMidRight):0;
		mRadarView.mFrontRight = mCanbusData.mHaveRadar?GetRadarLevel_6(frontFrontRight):0;

		mRadarVedioView.mFrontLeft = mCanbusData.mHaveRadar?GetRadarLevel_6(frontLeft):0;
		mRadarVedioView.mFrontMidLeft = mCanbusData.mHaveRadar?GetRadarLevel_8(frontMidleft):0;
		mRadarVedioView.mFrontMidRight = mCanbusData.mHaveRadar?GetRadarLevel_8(frontMidRight):0;
		mRadarVedioView.mFrontRight = mCanbusData.mHaveRadar?GetRadarLevel_6(frontFrontRight):0;

		if (mbackCarStatus == START) {
			if (mRadarVedioView.getShow()&&!SystemInfo.getInstance().hasAVM()) {// //更新
				mRadarVedioView.RefreshUpdata();
				mRadarView.RefreshUpdata();
			}
		} else {
			if (mCanbusData.mHaveRadar) {
				if (mRadarView.getShow()) {
					mRadarView.RefreshUpdata();
				}
				else if (!mRadarView.isManualClosed) {
					mRadarView.RefreshWithoutTimeout();
				}
			}
			else {
				if (mRadarView.getShow()) {
					mRadarView.HideMsg();
				}
			}
		}
	}



	private int GetRadarLevel_8(int data) {

		int level = 0;
		if (data >= 0xa6) {
			return 0;
		} else if (data >= 0x0 && data <= 0xf) {
			level = 1;
		} else if (data > 0x0f && data <= 0x1E) {
			level = 2;
		} else if (data > 0x1E && data <= 0x2D) {
			level = 3;
		} else if (data > 0x2D && data <= 0x3C) {
			level = 4;
		} else if (data > 0x3C&& data <= 0x4B) {
			level = 5;
		} else if (data > 0x4B && data <= 0x69) {
			level = 6;
		} else if (data > 0x69 && data <= 0x87) {
			level = 7;
		} else if (data > 0x87 && data <= 0xa5) {
			level = 8;
		}
		else {
			return 0;
		}
		return level;
	}

	private int GetRadarLevel_6(int data) {
		int level = 0;
		if (data >= 0xa6) {
			return 0;
		} else if (data >= 0x0 && data <= 0x0f) {
			level = 1;
		} else if (data > 0x0f && data <= 0x2D) {
			level = 2;
		} else if (data > 0x2D && data <= 0x4B) {
			level = 3;
		} else if (data > 0x4B && data <= 0x69) {
			level = 4;
		} else if (data > 0x69 && data <= 0x87) {
			level = 5;
		} else if (data > 0x87 && data <= 0xA5) {
			level = 6;
		}
		else {
			return 0;
		}

		return level;
	}

	private void ReadStart_StopInfo(byte[] pData, int size) {
		boolean change = false;
		if (mCanbusData.m_TotalTips != Util.get1byteToShort(pData[2])) {
			mCanbusData.m_TotalTips = Util.get1byteToShort(pData[2]);
			change = true;
		}

		if (mCanbusData.m_Tip1 != Util.get1byteToShort(pData[3])) {
			mCanbusData.m_Tip1 = Util.get1byteToShort(pData[3]);
			change = true;
		}
		if (mCanbusData.m_Tip2 != Util.get1byteToShort(pData[4])) {
			mCanbusData.m_Tip2 = Util.get1byteToShort(pData[4]);
			change = true;
		}
		if (mCanbusData.m_Tip3 != Util.get1byteToShort(pData[5])) {
			mCanbusData.m_Tip3 = Util.get1byteToShort(pData[5]);
			change = true;
		}
		if (mCanbusData.m_Tip4 != Util.get1byteToShort(pData[6])) {
			mCanbusData.m_Tip4 = Util.get1byteToShort(pData[6]);
			change = true;
		}
		if (mCanbusData.m_Tip5 != Util.get1byteToShort(pData[7])) {
			mCanbusData.m_Tip5 = Util.get1byteToShort(pData[7]);
			change = true;
		}
		if (mCanbusData.m_Tip6 != Util.get1byteToShort(pData[8])) {
			mCanbusData.m_Tip6 = Util.get1byteToShort(pData[8]);
			change = true;
		}
		if (mCanbusData.m_Tip7 != Util.get1byteToShort(pData[9])) {
			mCanbusData.m_Tip7 = Util.get1byteToShort(pData[9]);
			change = true;
		}
		if (change) {
			mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
			NotifyUI(mCanbusData, VW_GOLF_TYPES.RefreshType_START_STOPINFO);
		}
	}

	private byte[] mDataConunminfo = null;
	private void ReadConunmInfo(byte[] pData, int size) {

		boolean isChange = false;
		if (mDataConunminfo == null) {
			mDataConunminfo = new byte[9];
			isChange = true;
		}
		else {
			isChange = !isSame(mDataConunminfo, pData);
		}
		mCanbusData.m_TotalInfo = pData[2];
		mCanbusData.m_ConvInfo1 = Util.get1byteToShort(pData[3]);
		mCanbusData.m_ConvInfo2 = Util.get1byteToShort(pData[4]);
		mCanbusData.m_ConvInfo3 = Util.get1byteToShort(pData[5]);
		mCanbusData.m_ConvInfo4 = Util.get1byteToShort(pData[6]);
		mCanbusData.m_ConvInfo5 = Util.get1byteToShort(pData[7]);
		mCanbusData.m_ConvInfo6 = Util.get1byteToShort(pData[8]);
		mCanbusData.m_ConvInfo7 = Util.get1byteToShort(pData[9]);
		if (isChange) {
			mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
			NotifyUI(mCanbusData, VW_GOLF_TYPES.RefreshType_ConunmInfo);
		}
	}


	byte[] mSendData = new byte[50];
	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {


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

				len = SendSource(mSendData, 30);
				break;

			case canBusMediaInfo:
				if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
					len = SendMedioInfo(mSendData, 50);
				}
				break;
			case canBusSendSetData:

				mSendData[0] = 0x03;
				mSendData[1] = (byte) Util.HiByte((char)lParamH);
				mSendData[2] = (byte) Util.LoByte((char)lParamH);
				mSendData[3] = (byte) Util.HiByte((char)lParamL);
				mSendData[4] = (byte) Util.LoByte((char)lParamL);
				len = 5;
				break;
			case canBusSwitchView:
				mSendData[0] = 0x02;
				mSendData[1] = (byte) 0xf2;
				mSendData[2] = (byte)lParamH;
				mSendData[3] = (byte) lParamL;
				len = 4;
				break;
			case canBusAir_Set: {
				mSendData[0] = 0x02;
				mSendData[1] = 0x3a;
				mSendData[2] = (byte)lParamH;
				mSendData[3] = (byte) lParamL;
				len = 4;
			}
			break;
		}
		if (len == 0) {
			return false;
		}
		sendCmdToCan(mSendData, len);
		return true;
	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_VWGolfMQB_Hiwold();
		}
		return mCanbusData;
	}

	@Override
	public void ModeChangCallBack(int arg0, String arg1) {
		Log.i("whj", "ClientMcuCBMCallback " + arg0);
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
		SendData(canBusSource, arg0, 0);
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub

		if (mSendRadioInfo == null) {
			mSendRadioInfo = new byte[28];
		}

		if (mCurMode != AppMode.TUNER) {
			return false;
		}
		SendCarIconInfo();
		String freq = "";
		if (RadioInfoData.RadioInfo_band < 3) {
			freq = (RadioInfoData.RadioInfo_Freq / 100) + "." + (RadioInfoData.RadioInfo_Freq % 100);
			freq = freq+"MHz";
		}
		else {
			freq = RadioInfoData.RadioInfo_Freq + "";
			freq = freq+"KHz";
		}

		zeroByte(mSendRadioInfo);
		mSendRadioInfo[0] = 0x1A;
		mSendRadioInfo[1] = (byte) 0x91;
		mSendRadioInfo[2] = 0;
		mSendRadioInfo[3] = 0;
		getString(mSendRadioInfo, 4, freq);
		sendCmdToCan(mSendRadioInfo, 28);

		zeroByte(mSendRadioInfo);
		mSendRadioInfo[0] = 0x19;
		mSendRadioInfo[1] = (byte) 0x92;
		mSendRadioInfo[2] = 0;
		getString(mSendRadioInfo, 3, "     ");
		sendCmdToCan(mSendRadioInfo, 27);

		zeroByte(mSendRadioInfo);
		mSendRadioInfo[0] = 0x19;
		mSendRadioInfo[1] = (byte) 0x93;
		mSendRadioInfo[2] = 0;
		getString(mSendRadioInfo, 3, "     ");
		sendCmdToCan(mSendRadioInfo, 27);


		return false;
	}

	private int SendSource(byte[] pData, int len) {

		int len2 = 0;
		if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
			len2 = SendMedioInfo(pData, len);
		} else {
			String showString = "";

			switch (mCurMode) {
				case AppMode.DVD:
					showString = "DVD";
					break;
				case AppMode.NAVI:
					showString = "NAVI";
					break;
				case AppMode.AUX:
					showString = "AUX";
					break;
				case AppMode.FRONT_AUX:
					showString = "FRONT_AUX";
					break;
				case AppMode.BTA2DP: // //
					showString = "BTA2DP";
					break;
				case POWER_OFF:
					pData[2] = 0x00;
					break;
				default:
					showString = "Other";
					break;
			}
			SendCarIconInfo();
			zeroByte(pData);
			pData[0] = 0x1A;
			pData[1] = (byte) 0x91;
			pData[2] = 0;
			pData[3] = 0;
			getString(pData, 4, showString);
			sendCmdToCan(pData, 28);

			zeroByte(pData);
			pData[0] = 0x19;
			pData[1] = (byte) 0x92;
			pData[2] = 0;
			getString(pData, 3, "     ");
			sendCmdToCan(pData, 27);

			zeroByte(pData);
			pData[0] = 0x19;
			pData[1] = (byte) 0x93;
			pData[2] = 0;
			getString(pData, 3, "     ");
			sendCmdToCan(pData, 27);
			len2 = 0;
		}
		return len2;
	}

	public  String mMusicDisplayname = "";
	public  String mMusicArts = "";
	public  String mMusicAlbum = "";
	private int mMusicPlayState = -1;
	private int mMusicCurPlayMode = -1;

	private int SendMedioInfo(byte[] pData, int len) {
		boolean ischange = false;
		if (!mMusicDisplayname.equals(MediaInfo.MediaInfo_mDisplayname)) {
			ischange = true;
			mMusicDisplayname = MediaInfo.MediaInfo_mDisplayname;
		}

		if (!mMusicArts.equals(MediaInfo.MediaInfo_mArts)) {
			ischange = true;
			mMusicArts = MediaInfo.MediaInfo_mArts;
		}

		if (!mMusicAlbum.equals(MediaInfo.MediaInfo_mAlbum)) {
			ischange = true;
			mMusicAlbum = MediaInfo.MediaInfo_mAlbum;
		}

		if (mMusicCurPlayMode != MediaInfo.MediaInfo_CurPlayMode){
			mMusicCurPlayMode = MediaInfo.MediaInfo_CurPlayMode;
			SendCarIconInfo();
		}

		if (!ischange) {
			return 0;
		}
		SendCarIconInfo();
		SendMusicInfo(pData,len,true);
		return 0;
	}

	private synchronized void  SendMusicInfo(byte[] pData, int len,Boolean resetbeginRollString){
		if (resetbeginRollString) {
			mBeginStringIndex = 0;
		}
		else {
			mBeginStringIndex += 1;
			mBeginStringIndex = mBeginStringIndex % 100;
		}
		zeroByte(pData);
		pData[0] = 0x1A;
		pData[1] = (byte) 0x91;
		pData[2] = 0;
		pData[3] = 0;
		String stringDisplaynameString = getStringByteWileShow(mMusicDisplayname,24,mBeginStringIndex);
		getString(pData, 4, stringDisplaynameString);
		if (!resetbeginRollString && getStringByte(mMusicDisplayname).length < 24) {
			//小于8个汉字，不发送
		}
		else {
			sendCmdToCan(pData, 28);
		}


		zeroByte(pData);
		pData[0] = 0x19;
		pData[1] = (byte) 0x92;
		pData[2] = 0;
		String stringMusicArts = getStringByteWileShow(mMusicArts,24,mBeginStringIndex);
		getString(pData, 3, stringMusicArts);
		//sendCmdToCan(pData, 27);
		if (!resetbeginRollString && getStringByte(mMusicArts).length < 24) {

		}
		else {
			sendCmdToCan(pData, 27);
		}
		zeroByte(pData);
		pData[0] = 0x19;
		pData[1] = (byte) 0x93;
		pData[2] = 0;
		String stringMusicAlbum = getStringByteWileShow(mMusicAlbum,24,mBeginStringIndex);
		getString(pData, 3, stringMusicAlbum);
		//sendCmdToCan(pData, 27);
		if (!resetbeginRollString && getStringByte(mMusicAlbum).length < 24) {

		}
		else {
			sendCmdToCan(pData, 27);
		}
	}

	private int mBeginStringIndex = 0;


	byte[] ptimeData = new byte[12];
	int curminute = -1;
	@Override
	public void TimeChangCallBack() {
		if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
			byte[] data = new byte [30];
			SendMusicInfo(data,30,false);
		}

		Time t = new Time();
		t.setToNow(); //
		if (curminute == t.minute) {
			return;
		}
		curminute = t.minute;
		ptimeData[0] = (byte) 0x0a;

		ptimeData[1] = (byte) 0xcb;
		ptimeData[2] = (byte) 0xC0;//bit7 = 1; bit6 = 1;
		ptimeData[3] = (byte) t.hour;
		ptimeData[4] = (byte) t.minute; // // 0-23
		ptimeData[5] = (byte) 0;
		ptimeData[6] = (byte) 0;
		ContentResolver cv = mServiceContext.getContentResolver();
		String strTimeFormat = android.provider.Settings.System.getString(cv,
				android.provider.Settings.System.TIME_12_24);

		if (strTimeFormat == null || strTimeFormat.equals("12")) {
			ptimeData[7] = (byte) 0;
		}
		else
		{
			ptimeData[7] = (byte) 1;
		}
		ptimeData[8] = (byte) (t.year - 2000);
		ptimeData[9] = (byte) (t.month + 1);
		ptimeData[10] = (byte) (t.monthDay);

		ptimeData[11] = 0;
		sendCmdToCan(ptimeData, ptimeData.length);
	}

	private byte[] mSendCarIconInfo = null;

	private void SendCarIconInfo() {
		if (mSendCarIconInfo == null){
			mSendCarIconInfo = new byte[12];
		}
		zeroByte(mSendCarIconInfo);
		mSendCarIconInfo[0] = 0x0a;
		mSendCarIconInfo[1] = (byte) 0xE6;
		if (BTinfo.state  == BTinfo2.BT_CONNECT_CONNECTED) {
			mSendCarIconInfo[2] = 0x40;

		}
		else {
			mSendCarIconInfo[2] = 0;
		}
		mSendCarIconInfo[3]  = (byte) mVol;

		if (BTinfo2.bt_battery == -1) {
			mSendCarIconInfo[4] = (byte) 0;
		}
		else {
			mSendCarIconInfo[4] = (byte) BTinfo2.bt_battery;
		}
		if (BTinfo2.bt_signal == -1) {
			mSendCarIconInfo[5] = (byte) 0;
		}
		else {
			mSendCarIconInfo[5] = (byte) BTinfo2.bt_signal;
		}


		switch (mCurMode) {
			case AppMode.MUSIC:
				mSendCarIconInfo[6] = (byte) 0x8b;
				if (MediaInfo.MediaInfo_CurPlayMode == 2) {
					mSendCarIconInfo[8] = (byte) 0x83;
				} else if (MediaInfo.MediaInfo_CurPlayMode == 1) {
					mSendCarIconInfo[8] = (byte) 0x82;
				} else if (MediaInfo.MediaInfo_CurPlayMode == 0) {
					mSendCarIconInfo[8] = (byte) 0x81;
				}

				break;
			case AppMode.VIDEO:
				mSendCarIconInfo[6] = (byte) 0x8b;
				break;
			case AppMode.TUNER:
				if (RadioInfoData.RadioInfo_band < 3) {
					mSendCarIconInfo[6] = (byte) 0x81;
				}
				else {
					mSendCarIconInfo[6] = (byte) 0x82;
				}
				mSendCarIconInfo[7] = (byte) (0x80 | RadioInfoData.RadioInfo_FreqNum);
				break;
			case AppMode.AUX:
				mSendCarIconInfo[6] = (byte) 0x88;
				break;
			case AppMode.FRONT_AUX:
				mSendCarIconInfo[6] = (byte) 0x88;
				break;
			case AppMode.BTA2DP: // //
				mSendCarIconInfo[6] = (byte) 0x8c;
				break;
			case POWER_OFF:
				mSendCarIconInfo[6] = 0x00;
				break;
			default:
				mSendCarIconInfo[6] = (byte) 0x88;
				break;
		}
		if (mIsMute) {
			mSendCarIconInfo[8] = (byte) 0x84;
		}

		if (BTinfo2.bt_status != BTinfo2.CALL_STATE_FREE) {
			mSendCarIconInfo[8] = (byte) 0x85;
			mSendCarIconInfo[6] = (byte) 0x8d;
		}
		sendCmdToCan(mSendCarIconInfo, 12);
	}
	private byte[] mSendBtNameNum = null;

	@Override
	public void BtInfo(int id) {
		Log.i("TAG", "BtInfo id =" + id);

		switch (id) {
			case BTinfo2.BT_SIGNAL_BATTERY:
			case BTinfo2.BT_STATUS:// Call status
			case BTinfo2.BT_CONNECT:// connect status
				SendCarIconInfo();
				break;
			case BTinfo2.BT_INFO: // phone name
				if (mSendBtNameNum == null) {
					mSendBtNameNum = new byte[27];
				}
				zeroByte(mSendBtNameNum);
				mSendBtNameNum[0] = 0x19;
				mSendBtNameNum[1] = (byte) 0x95;
				mSendBtNameNum[2] = 0;
				if ( BTinfo.mBTCALLUser != null &&  !BTinfo.mBTCALLUser.isEmpty()) {
					getString(mSendBtNameNum, 3, BTinfo.mBTCALLUser);
					sendCmdToCan(mSendBtNameNum, 27);
					zeroByte(mSendBtNameNum);
					mSendBtNameNum[0] = 0x19;
					mSendBtNameNum[1] = (byte) 0x96;
					mSendBtNameNum[2] = 0;
					getString(mSendBtNameNum, 3, BTinfo.mBTCALLNumber);
					sendCmdToCan(mSendBtNameNum, 27);
				}
				else {
					getString(mSendBtNameNum, 3, BTinfo.mBTCALLNumber);
					sendCmdToCan(mSendBtNameNum, 27);
					zeroByte(mSendBtNameNum);
					mSendBtNameNum[0] = 0x19;
					mSendBtNameNum[1] = (byte) 0x96;
					mSendBtNameNum[2] = 0;
					getString(mSendBtNameNum, 3, "   ");
					sendCmdToCan(mSendBtNameNum, 27);
				}

				break;
			default:

				break;
		}

	}

	@Override
	public void beforeBack() {
		mRadarVedioView.firstpark = true;
		LogUtil.i("whj", "beforeBack");
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
	                         int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
	                         String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
		SendData(canBusMediaInfo, 0, 0);
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		SendCarIconInfo();
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	private int updateItemOBDData(ArrayList<ItemOBDData_hiworld> itemOBDData_hiworlds,
	                              int nameRid,int imageRid,boolean signal,Object value){
		int n = 0;
		int index = 0;
		for (index = 0; index < itemOBDData_hiworlds.size(); index++) {
			if (itemOBDData_hiworlds.get(index).mNameRid == nameRid) {
				n = 1;
				break;
			}

		}
		if (n == 1) {
			itemOBDData_hiworlds.get(index).mValue = value;
			itemOBDData_hiworlds.get(index).mSignal = signal;
		}
		else {
			ItemOBDData_hiworld itemOBDData = new ItemOBDData_hiworld(true,
					nameRid,imageRid,signal,value);
			itemOBDData_hiworlds.add(itemOBDData);
		}
		return n;
	}

	private int updateItemOBDData2(ArrayList<ItemOBDData_hiworld> itemOBDData_hiworlds,
	                               int nameRid,Object value,String unit){
		int n = 0;
		int index = 0;
		for (index = 0; index < itemOBDData_hiworlds.size(); index++) {
			if (itemOBDData_hiworlds.get(index).mNameRid == nameRid) {
				n = 1;
				break;
			}

		}
		if (n == 1) {
			itemOBDData_hiworlds.get(index).mValue = value;
			itemOBDData_hiworlds.get(index).mUnitString = unit;
		}
		else {
			ItemOBDData_hiworld itemOBDData = new ItemOBDData_hiworld(true,
					nameRid,value,unit);
			itemOBDData_hiworlds.add(itemOBDData);
		}
		return n;
	}

	@Override
	public void callBackAirInit(IAirSetInterface isAirSetInterface) {
		// TODO Auto-generated method stub
		if (isAirSetInterface == null) {
			return;
		}
		isAirSetInterface.initBelowBtn(true);
//		isAirSetInterface.initAirFenLevel(mCanbusData.mAirOnProfileValid);lwl
		isAirSetInterface.initAirFenLevel(true);  //自动风量模式（等级）按键

		isAirSetInterface.initAirFenLow(true);
		isAirSetInterface.initAirOffOn();
		//isAirSetInterface.initAutoMaxFront(mCanbusData.mAirAutoMaxFront);

		isAirSetInterface.initCycle(true);
		//isAirSetInterface.initAerationDialog(mAirView.mLeftAeration, mAirView.mRightAeration);
		//isAirSetInterface.initHeatDialog(mAirView.mLeftSeat, mAirView.mRightSeat);
		isAirSetInterface.initAirAc();
		isAirSetInterface.initACMax();
		isAirSetInterface.initDualOrSync();
		isAirSetInterface.initRearLockBtn();
		isAirSetInterface.initViewLeftT(true);
		isAirSetInterface.initViewRightT(true);
		isAirSetInterface.initAir_set_steering_wheel_heatingSync(true);
		isAirSetInterface.initWind_7();
		isAirSetInterface.initUpHorizontalDown();
		isAirSetInterface.initUpHorizontalDown();
		isAirSetInterface.initRearBtn();
		isAirSetInterface.initFrontBtn();
		isAirSetInterface.initRearOpen();
		isAirSetInterface.initRearAuto();
		isAirSetInterface.initRearWindSpeed(true);
		isAirSetInterface.initRearTemperature(true);
		isAirSetInterface.initRearBelowRigthBtn(true);

	}
	private IAirSetInterface mIAirSetInterface = null;
	@Override
	public void callBackAirUpdate(IAirSetInterface isAirSetInterface) {
		// TODO Auto-generated method stub
	}



	@Override
	public void callBackOnClick(View v) {
		// TODO Auto-generated method stub
		Log.i("whj", "air callBackOnClick  :" + v.getId());
		if(mAirView == null) {
			return;
		}
		int temp = 0;
		int key = v.getId();
		super.callBackOnClick(v);
	}

	void setImageBtViewSrc(View v,int id){
		((ImageButton)v).setImageResource(id);
	}

	void setImageBtViewBg(View v,int id){
		((ImageButton)v).setBackgroundResource(id);
	}

	void setImageBtViewBg(View v,int action,int value){
		if (action== MotionEvent.ACTION_DOWN) {
			setImageBtViewBg(v,R.drawable.air_btn_p);
		}else if (action == MotionEvent.ACTION_UP) {
			if (value == 0x00) {
				setImageBtViewBg(v,R.drawable.air_btn_n);
			}
			else {
				setImageBtViewBg(v,R.drawable.air_btn_1_n);
			}
		}
	}

	@Override
	public IAir getAirBean() {
		if(air_obj==null) {
			air_obj=new AIR();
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
	public CanAirWindowDisp getAirWindow_rear() {
		if (mAirView_rear == null) {
			mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
					air_obj_rear);
		}
		return mAirView_rear;
	}
	@Override
	public CanAirWindowDisp getAirWindow() {
		if(mAirView==null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
	}

	private int leftTemp, rightTemp, rearTemp;
	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub

		byte[] data = new byte[4];
		data[0] = 0x02;
		data[1] = 0x3A;
		switch(v.getId()) {
			case R.id.air_set_auto_level:
				data[2] = 0x01;
				if(air_obj.getAutoLevel() == 1){
					data[3] = 0x01;
				}else if(air_obj.getAutoLevel() == 2){
					data[3] = 0x02;
				}
				else if(air_obj.getAutoLevel() == 3){
					data[3] = 0x00;
				}
				break;
			case R.id.air_set_wind_up:
				data[2] = 0x1A;
				if(air_obj.getWindMode() == MyContants.WM_UP_DOWN
						|| air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
						|| air_obj.getWindMode() == MyContants.WM_UP
						|| air_obj.getWindMode() == MyContants.WM_UP_PARALLEL){
					data[3] = 0x00;
				}else{
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_palle:
				data[2] = 0x18;
				if(air_obj.getWindMode() == MyContants.WM_UP_PARALLEL
						|| air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
						|| air_obj.getWindMode() == MyContants.WM_PARALLEL
						|| air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN){
					data[3] = 0x00;
				}else{
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_down:
				data[2] = 0x19;
				if(air_obj.getWindMode() == MyContants.WM_UP_DOWN
						|| air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
						|| air_obj.getWindMode() == MyContants.WM_DOWN
						|| air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN){
					data[3] = 0x00;
				}else{
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_air_off_on:
				data[2] = 0x02;
				data[3] = (byte) (1 - air_obj.getPowerFlag());
				break;
			case R.id.air_set_fan_add:
				data[2] = 0x17;
				if(air_obj.getWind_level() < 7) {
					data[3] = (byte) (air_obj.getWind_level() + 1);
				}else{
					return false;
				}
				break;
			case R.id.air_set_fan_dec:
				data[2] = 0x17;
				if(air_obj.getWind_level() > 0) {
					data[3] = (byte) (air_obj.getWind_level() - 1);
				}else{
					return false;
				}
				break;
			case R.id.air_set_left_t_add:
				data[2] = 0x14;
				if(leftTemp >= 32 && leftTemp < 59) {
					data[3] = (byte) (leftTemp + 1);
				}else if(leftTemp == 0xFE){
					data[3] = (byte) 32;
				}else{
					data[3] = (byte) 0xFF;
				}
				break;
			case R.id.air_set_left_t_dec:
				data[2] = 0x14;
				if(leftTemp > 32 && leftTemp <= 59) {
					data[3] = (byte) (leftTemp - 1);
				}else if(leftTemp == 0xFF){
					data[3] = (byte)59;
				}else{
					data[3] = (byte) 0xFE;
				}
				break;
			case R.id.air_set_right_t_add:
				data[2] = 0x15;
				if(rightTemp >= 32 && rightTemp < 59) {
					data[3] = (byte) (rightTemp + 1);
				}else if(rightTemp == 0xFE){
					data[3] = (byte) 32;
				}else{
					data[3] = (byte) 0xFF;
				}
				break;
			case R.id.air_set_right_t_dec:
				data[2] = 0x15;
				if(rightTemp > 32 && rightTemp <= 59) {
					data[3] = (byte) (rightTemp - 1);
				}else if(rightTemp == 0xFF){
					data[3] = (byte)59;
				}else{
					data[3] = (byte) 0xFE;
				}
				break;
			case R.id.air_set_steer:
				data[2] = 0x23;
				data[3] = (byte) (1 - air_obj.getHeatSteer());
				break;
			case R.id.air_set_fornt_heat:
				data[2] = 0x05;
				data[3] = (byte) (1 - air_obj.getFrontDisFog());
				break;
			case R.id.air_set_back_heat:
				data[2] = 0x06;
				data[3] = (byte) (1 - air_obj.getRearDisFog());
				break;
			case R.id.air_set_auto_disfog:
				data[2] = 0x0A;
				if (air_obj.getAutoDisFog()==1) {
					data[3] = 0x00;
				}else {
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_cycle_auto:
				data[2] = 0x0E;
				if (air_obj.getCycleMode()==3) {
					data[3] = 0x00;
				}else {
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_ac:
				data[2] = 0x0F;
				data[3] = (byte) (1 - air_obj.getACFlag());
				break;
			case R.id.air_set_sync:
				data[2] = 0x11;
				data[3] = (byte) (1 - air_obj.getSyncFlag());
				break;
			case R.id.air_set_rear_lock:
				data[2] = 0x12;
				data[3] = (byte) (1 - air_obj.getRearLock());
				break;
			case R.id.air_set_cycle_btn:
				data[2] = 0x13;
				if (air_obj.getCycleMode() == 1) {
					data[3] = 0x00;
				} else if (air_obj.getCycleMode() == 2) {
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_g_clean:
				data[2] = 0x20;
				data[3] = (byte) (1 - air_obj.getGCleanStatus());
				break;
			case R.id.air_set_left_heat:
				data[2] = 0x21;
				if(air_obj.getLeftChairHeat()==0)
				{
					data[3]=0x01;
				}else if(air_obj.getLeftChairHeat()==1)
				{
					data[3]=0x02;
				}else if(air_obj.getLeftChairHeat()==2)
				{
					data[3]=0x03;
				}else if(air_obj.getLeftChairHeat()==3)
				{
					data[3]=0x00;
				}
				break;
			case R.id.air_set_right_heat:
				data[2] = 0x22;
				if(air_obj.getRightChairHeat()==0)
				{
					data[3]=0x01;
				}else if(air_obj.getRightChairHeat()==1)
				{
					data[3]=0x02;
				}else if(air_obj.getRightChairHeat()==2)
				{
					data[3]=0x03;
				}else if(air_obj.getRightChairHeat()==3)
				{
					data[3]=0x00;
				}
				break;
			case R.id.air_set_steer_heat:
				data[2] = 0x24;
				data[3] = (byte) (air_obj.getSteerChairHeat()==0?0x01:0x00);
				break;
			case R.id.air_set_left_chair_wind:
				data[2] = 0x25;
				if(air_obj.getLeftChairWind()==0)
				{
					data[3]=0x01;
				}else if(air_obj.getLeftChairWind()==1)
				{
					data[3]=0x02;
				}else if(air_obj.getLeftChairWind()==2)
				{
					data[3]=0x03;
				}else if(air_obj.getLeftChairWind()==3)
				{
					data[3]=0x00;
				}
				break;
			case R.id.air_set_right_chair_wind:
				data[2] = 0x26;
				if(air_obj.getRightChairWind()==0)
				{
					data[3]=0x01;
				}else if(air_obj.getRightChairWind()==1)
				{
					data[3]=0x02;
				}else if(air_obj.getRightChairWind()==2)
				{
					data[3]=0x03;
				}else if(air_obj.getRightChairWind()==3)
				{
					data[3]=0x00;
				}
				break;
			case R.id.air_set_ac_max:
				data[2] = 0x2E;
				if(air_obj.getACMax()==2){
					data[3]=0x00;
				}else{
					data[3]=0x01;
				}
				break;
			case R.id.air_set_air_off_on_rear:
				data[2] = 0x27;
				data[3] = (byte) (1-air_obj_rear.getPowerFlag());
				break;
			case R.id.air_set_auto_rear:
				data[2] = 0x28;
				data[3] = (byte) (1-air_obj_rear.getAutoMode());
				break;
			case R.id.air_set_fan_add_rear:
				data[2] = 0x29;
				if(air_obj_rear.getWind_level() < 7) {
					data[3] = (byte) (air_obj_rear.getWind_level() + 1);
				}else{
					return false;
				}
				break;
			case R.id.air_set_fan_dec_rear:
				data[2] = 0x29;
				if(air_obj_rear.getWind_level() > 0) {
					data[3] = (byte) (air_obj_rear.getWind_level() - 1);
				}else{
					return false;
				}
				break;
			case R.id.air_set_wind_mode_rear:
				data[2] = 0x2A;
				if (air_obj_rear.getWindMode() == MyContants.WM_NULL) {
					data[3] = 0x01;
				} else if (air_obj_rear.getWindMode() == MyContants.WM_DOWN) {
					data[3] = 0x02;
				} else if (air_obj_rear.getWindMode() == MyContants.WM_PARALLEL) {
					data[3] = 0x03;
				} else if (air_obj_rear.getWindMode() == MyContants.WM_PARALLEL_DOWN) {
					data[3] = 0x00;
				}
				break;
			case R.id.air_set_left_heat_rear:
				data[2] = 0x2B;
				if(air_obj_rear.getLeftChairHeat()==0)
				{
					data[3]=0x01;
				}else if(air_obj_rear.getLeftChairHeat()==1)
				{
					data[3]=0x02;
				}else if(air_obj_rear.getLeftChairHeat()==2)
				{
					data[3]=0x03;
				}else if(air_obj_rear.getLeftChairHeat()==3)
				{
					data[3]=0x00;
				}
				break;
			case R.id.air_set_right_heat_rear:
				data[2] = 0x2C;
				if(air_obj_rear.getRightChairHeat()==0)
				{
					data[3]=0x01;
				}else if(air_obj_rear.getRightChairHeat()==1)
				{
					data[3]=0x02;
				}else if(air_obj_rear.getRightChairHeat()==2)
				{
					data[3]=0x03;
				}else if(air_obj_rear.getRightChairHeat()==3)
				{
					data[3]=0x00;
				}
				break;
			case R.id.air_set_right_t_dec_rear:
			case R.id.air_set_left_t_dec_rear:
				data[2] = 0x16;
				if(rearTemp > 32 && rearTemp <= 59) {
					data[3] = (byte) (rearTemp - 1);
				}else if(rearTemp == 0xFF){
					data[3] = (byte)59;
				}else{
					data[3] = (byte) 0xFE;
				}
				break;
			case R.id.air_set_right_t_add_rear:
			case R.id.air_set_left_t_add_rear:
				data[2] = 0x16;
				if(rearTemp >= 32 && rearTemp < 59) {
					data[3] = (byte) (rearTemp + 1);
				}else if(rearTemp == 0xFE){
					data[3] = (byte) 32;
				}else{
					data[3] = (byte) 0xFF;
				}
				break;
			default:
				break;
		}
		if (event.getAction() == MotionEvent.ACTION_UP) {
			sendCmdToCan(data, data.length);
		}
		return super.callBackOnTouch(v, event);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity,int imageID) {
		if (canActivity == null) {
			return;
		}
		if(imageID == R.drawable.can_info){
			canActivity.switchFragment(VWInfoFragment_hiworld.class.getName());
		}else if(imageID == R.drawable.can_setting){
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}else if(imageID == R.drawable.can_kmrodb){
			canActivity.switchFragment(VWGolfInfoFragment_Hiwold.class.getName());
		}
		else if(imageID == R.drawable.can_air_set){
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		else if(imageID == R.drawable.can_tpms){
			canActivity.switchFragment(TpmsFragment.class.getName());
		}else if(imageID == R.drawable.can_power){
			canActivity.switchFragment(MixPowerFragment.class.getName());
		}
		if (imageID == R.drawable.can_control_n) {
			canActivity
					.switchFragment(ElectricManagementFragment.class
							.getName());
		}
	}

	@Override
	public Object getPageDataInfo() {
		return mDrivingModeInfo;
	}

	@Override
	public void onClickDiving(int id, int value) {
		// TODO Auto-generated method stub
		switch (id) {
			case R.id.line_ResetMode:
				if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual){
					SendData(canBusSendSetData, Util.MakeWord((byte)0x05, (byte)0x8B), Util.MakeWord((byte)0, (byte)0x07));
				}
				else if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x09, (byte)0x8B), Util.MakeWord((byte)0, (byte)0x0A));
				}

				break;
			case R.drawable.drive_mode_comfort:
				SendData(canBusSendSetData, Util.MakeWord((byte)0x01, (byte)0x8B), Util.MakeWord((byte)0, (byte)0x00));
				break;
			case  R.drawable.drive_mode_normal:
				SendData(canBusSendSetData, Util.MakeWord((byte)0x02, (byte)0x8B), Util.MakeWord((byte)0, (byte)0x00));
				break;
			case R.drawable.drive_mode_sport:
				SendData(canBusSendSetData, Util.MakeWord((byte)0x03, (byte)0x8B), Util.MakeWord((byte)0, (byte)0x00));
				break;
			case R.drawable.drive_mode_eco:
				SendData(canBusSendSetData, Util.MakeWord((byte)0x04, (byte)0x8B), Util.MakeWord((byte)0, (byte)0x00));
				break;
			case R.drawable.drive_mode_individual:
				SendData(canBusSendSetData, Util.MakeWord((byte)0x05, (byte)0x8B), Util.MakeWord((byte)0, (byte)0x00));
				break;
			case  R.drawable.drive_mode_snowfield:
				SendData(canBusSendSetData, Util.MakeWord((byte)0x06, (byte)0x8B), Util.MakeWord((byte)0, (byte)0x00));
				break;
			case R.drawable.drive_mode_crosscountry:
				SendData(canBusSendSetData, Util.MakeWord((byte)0x08, (byte)0x8B), Util.MakeWord((byte)0, (byte)0x00));
				break;
			case R.drawable.drive_mode_crosscountryindivdual:
				SendData(canBusSendSetData, Util.MakeWord((byte)0x09, (byte)0x8B), Util.MakeWord((byte)0, (byte)0x00));
				break;
			case R.id.line_DCC:
				if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x05, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x01));
				}
				break;
			case R.id.line_DynamicHeadlight:
				if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x05, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x02));
				}
				else if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x09, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x05));
				}
				break;
			case R.id.line_DrivingDevice:
				if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x05, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x03));
				}
				else if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x09, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x02));
				}
				break;
			case R.id.line_ACC:
				if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x05, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x04));
				}
				else if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x09, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x04));
				}
				break;
			case R.id.line_AirCondition:
				if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x05, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x05));
				}
				else if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x09, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x06));
				}
				break;
			case R.id.line_SteeringWheel:
				if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x05, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x06));
				}
				else if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x09, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x01));
				}
				break;
			case R.id.line_FourwheelDrive:
				if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x09, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x03));
				}
				break;
			case R.id.line_DownhillAssistSystem:
				if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x09, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x07));
				}
				break;
			case R.id.line_RampAssist:
				if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x09, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x08));
				}
				break;
			case R.id.line_ParkingAssist:
				if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
					SendData(canBusSendSetData, Util.MakeWord((byte)0x09, (byte)0x8B), Util.MakeWord((byte)value, (byte)0x09));
				}
				break;
			default:
				break;
		}
	}
	/**
	 * 导航信息变化
	 * */
	//初始化完成
	private static final int BEGIN_InitializationCompleted = 1;

	private static final int End_NAVI = 2;
	//开始导航
	private static final int BEGIN_NAVIGATION = 8;
	private static final int END_NAVIGATION = 9;

	//开始模拟导航
	public static final int BEGIN_SIMULATE_NAVIGATION = 10;
	private static final int PAUSE_SIMULATE_NAVIGATION = 11;
	private static final int END_SIMULATE_NAVIGATION = 12;
	private byte[] mSendNaviInfo = null;
	private byte[] mSendNaviRaodInfo = null;
	private int mNextdistance = 0;
	private int mCurNextdistance = 0;

	@Override
	public void NaviInfoChange(Intent intent){
		if (mSendNaviInfo == null) {
			mSendNaviInfo = new byte[0x15];
		}
		int type = intent.getIntExtra("KEY_TYPE", 0);
		Log.e(TAG, "type:"+type);
		mSendNaviInfo[0] = 0x13;
		mSendNaviInfo[1] = (byte) 0xE4;
		if(type == 10019){
			int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
			if (BEGIN_InitializationCompleted == state){
				mSendNaviInfo[2] = (byte) 0x80;
				mNextdistance = 0;
			}
			else if (End_NAVI == state){
				mSendNaviInfo[2] = (byte) 0x00;
				mNextdistance = 0;
			}
			else if (BEGIN_NAVIGATION == state ||
					BEGIN_SIMULATE_NAVIGATION  == state ||
					PAUSE_SIMULATE_NAVIGATION == state){
				mSendNaviInfo[3] = (byte) 0x80;
				mNextdistance = 0;
			}
			else if (END_NAVIGATION  == state ||
					END_SIMULATE_NAVIGATION  == state) {
				mSendNaviInfo[3] = (byte) 0x00;
				mNextdistance = 0;
			}
			if (mSendNaviInfo[2] == 0 || mSendNaviInfo[3] == 0) {
				for (int i = 4; i < mSendNaviInfo.length; i++) {
					mSendNaviInfo[i] = 0;
				}
				sendCmdToCan(mSendNaviInfo, 21);
			}

		}
		else if (type == 10001) {

			int nextdistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS, 0);
			if (mCurNextdistance < nextdistance) {
				mNextdistance = nextdistance;
			}
			mCurNextdistance = nextdistance;
			mSendNaviInfo[4] = (byte) ((nextdistance*10) >> 24 & 0x000000ff);
			mSendNaviInfo[5] = (byte) ((nextdistance*10) >> 16 & 0x000000ff);
			mSendNaviInfo[6] = (byte) ((nextdistance*10) >> 8 & 0x000000ff);
			mSendNaviInfo[7] =  (byte) ((nextdistance*10) & 0x000000ff);
			if (mNextdistance == 0) {
				mSendNaviInfo[8] = 0 ;
			}
			else {
				mSendNaviInfo[8] =  (byte) (nextdistance * 100 / mNextdistance ) ;
			}

			int nextdistanceTager = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0);
			mSendNaviInfo[9] = (byte) ((nextdistanceTager*10) >> 24 & 0x000000ff);
			mSendNaviInfo[10] = (byte) ((nextdistanceTager*10) >> 16 & 0x000000ff);
			mSendNaviInfo[11] = (byte) ((nextdistanceTager*10) >> 8 & 0x000000ff);
			mSendNaviInfo[12] =  (byte) ((nextdistanceTager*10) & 0x000000ff);
			int cardirection = intent.getIntExtra(GuideInfoExtraKey.CAR_DIRECTION, 0);
			mSendNaviInfo[13] = (byte) getCarDirection(cardirection);
			int times = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_TIME, 0);
			mSendNaviInfo[14] = (byte)( times/3600);

			mSendNaviInfo[15] = (byte)( times/60);
			if (times % 60 > 20) {
				mSendNaviInfo[15] = (byte) ((byte)( times/60)  + 1);
			}
			mSendNaviInfo[16] = (byte)( times/3600);
			mSendNaviInfo[17] = (byte)( times/60);
			if (times % 60 > 20) {
				mSendNaviInfo[17] = (byte) ((byte)( times/60)  + 1);
			}
			int naviDirection = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
			mSendNaviInfo[18] = (byte) getNaviDirection(naviDirection);
			mSendNaviInfo[19] = (byte) getNaviDirection(naviDirection);
			mSendNaviInfo[20] = (byte) getNaviDirection(naviDirection);
			sendCmdToCan(mSendNaviInfo, 21);

			String curnaviRoad = intent.getStringExtra(GuideInfoExtraKey.CUR_ROAD_NAME);
			if (mSendNaviRaodInfo == null) {
				mSendNaviRaodInfo = new byte[0x21];
			}
			else {
				zeroByte(mSendNaviRaodInfo);
			}
			mSendNaviRaodInfo[0] = 0x1f;
			mSendNaviRaodInfo[1] = (byte) 0xE5;
			mSendNaviRaodInfo[2] = 0;
			if (curnaviRoad == null || curnaviRoad.isEmpty()) {

			}
			else {
				getString(mSendNaviRaodInfo,3,curnaviRoad);

			}
			sendCmdToCan(mSendNaviRaodInfo, 0x21);
		}
	}

	void zeroByte(byte[] data){
		for (int i = 0; i < data.length; i++) {
			data[i] = 0;
		}
	}

	void getString(byte[]data,int begin, String string){
		if (string == null || string.isEmpty()) {
			string = "   ";
		}
		byte[] stringByte = getStringByte(string);
		int indexLen = 0;
		if (stringByte.length >= data.length - begin) {
			indexLen = data.length - begin;
		}
		else {
			indexLen = stringByte.length;
		}
		for (int i = 0; i < indexLen; i++) {
			data[begin+i]  = stringByte[i];
		}
	}

	byte[] getStringByte(String string){
		byte[] b = null;
		try {
			b = string.getBytes("UTF-8");
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return b;
	}

	String getStringByteWileShow(String string,int maxlen,int Stringbegin){
		byte[] b = getStringByte(string);
		if (b.length <= maxlen) {
			return string;
		}
		string += "    ";
		Stringbegin = Stringbegin % string.length();
		String stringfront = string.substring(0,Stringbegin);
		String stringRear = string.substring(Stringbegin);
		String stringShow = stringRear + stringfront;
		int len = 0;
		int index = 0;
		for (index = 0; index < stringShow.length(); index++) {
			len += getStringByte(stringShow.substring(index,index+1)).length;
			if (len > maxlen) {
				break;
			}
		}

		stringShow = stringShow.substring(0,index);
		return stringShow;
	}

	private int getNaviDirection(int direction){
		int ndirection = 0;
		if (direction == 1) {
			ndirection = 0;
		}
		else if (direction == 9) {//直行图标
			ndirection = 1;
		}
		else if (direction == 5) {//右前方图标
			ndirection = 2;
		}
		else if (direction == 3) {//右转图标
			ndirection = 3;
		}
		else if (direction == 7) {//右后方图标
			ndirection = 4;
		}
		else if (direction == 8) {//左转掉头图标
			ndirection = 5;
		}
		else if (direction == 6) {//左后方图标
			ndirection = 6;
		}
		else if (direction == 2) {//左转图标
			ndirection = 7;
		}
		else if (direction == 4) {//左前方图标
			ndirection = 8;
		}
		else if (direction == 11) {//进入环岛图标，右侧通行地区的逆时针环岛
			ndirection = 10;
		}
		else if (direction == 17) {//+进入环岛图标，左侧通行地区的顺时针环岛
			ndirection = 11;
		}
		else if (direction == 12) {//+驶出环岛图标，右侧通行地区的逆时针环岛
			ndirection = 12;
		}
		else if (direction == 18) {//驶出环岛图标，左侧通行地区的顺时针环岛
			ndirection = 13;
		}
		else if (direction == 15) {//到达目的地图标
			ndirection = 14;
			mNextdistance = 0;
		}
		else {
			ndirection = 9;//其他
		}
		return ndirection;
	}

	private int getCarDirection(int cardirection){
		if (cardirection >= 23 && cardirection <= 68) {
			return 8;
		}
		else if (cardirection >= 69 && cardirection <= 113) {
			return 1;
		}
		else if (cardirection >= 114 && cardirection <= 158) {
			return 2;
		}
		else if (cardirection >= 159 && cardirection <= 203) {
			return 3;
		}
		else if (cardirection >= 204 && cardirection <= 248) {
			return 4;
		}
		else if (cardirection >= 249 && cardirection <= 303) {
			return 5;
		}
		else if (cardirection >= 304 && cardirection <= 348) {
			return 6;
		}
		else  {
			return 7;
		}
	}
	byte[] sendRardar = new byte[5];
	private ImageButton imgv = null;
	private View layout_360_ctrl = null;
	class VWRadarOnClick implements RadarOnClick{

		@Override
		public void OnClick(View v,int value,boolean fromUser) {
//            setHighlight(v.getId());
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.seekBar_brightness:
					SendData(CanDataBaseDecorder.canBusSwitchView,
							0x0a, 0x1E + value);
					break;
				case R.id.seekBar_chroma:
					SendData(CanDataBaseDecorder.canBusSwitchView,
							0x0c, 0x1E + value);
					break;
				case R.id.seekBar_contrast_ratio:
					SendData(CanDataBaseDecorder.canBusSwitchView,
							0x0b, 0x1E + value);
					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.camera_standard:
					SendData(CanDataBaseDecorder.canBusSwitchView,
							0x02, 0xff);
					break;
				case R.id.camera_border:
					SendData(CanDataBaseDecorder.canBusSwitchView,
							0x09, 0xff);
					break;

				case R.id.backcar_button1:

					switch (btnlevel){
						case BTNMENU_MAIN:
							setBtnItemsVisible(btnLv1Menu,View.GONE);
							setBtnItemsVisible(btnLv2CameraModelMenu,View.VISIBLE);
							btnlevel = BTNMENU_CAMERA;
							updateBtnUI();
							break;
						case BTNMENU_CAMERA:
							SendData(CanDataBaseDecorder.canBusSwitchView,
									0x01, 0xFF);
							break;
						case BTNMENU_PANORAMA:
						case BTNMENU_FRONT:
						case BTNMENU_BACK:
						case BTNMENU_LANDR:
							if (mCanbusData.mSingleoOrDoublescreen == 0) {
								SendData(CanDataBaseDecorder.canBusSwitchView,
										mCanbusData.mPanoramicCameraSubMode, 0x01);
							} else {
								SendData(CanDataBaseDecorder.canBusSwitchView,
										mCanbusData.mPanoramicCameraSubMode, 0x00);
							}
							break;
						case BTNMENU_RADAR:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x11, 0xFF);
							break;
					}

					break;
				case R.id.backcar_button2:

					switch (btnlevel){
						case BTNMENU_MAIN:
							setBtnItemsVisible(btnLv1Menu,View.GONE);
							setBtnItemsVisible(btnLv2PanoramaModelMenu,View.VISIBLE);
							btnlevel = BTNMENU_PANORAMA;
							updateBtnUI();
							break;
						case BTNMENU_CAMERA:
							SendData(CanDataBaseDecorder.canBusSwitchView,
									0x02, 0xFF);
							break;
						case BTNMENU_PANORAMA:
							setBtnItemsVisible(btnLv2PanoramaModelMenu,View.GONE);
							setBtnItemsVisible(btnLv3MenuRadar,View.VISIBLE);
							btnlevel = BTNMENU_RADAR;
							updateBtnUI();
							break;
						case BTNMENU_FRONT:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x19, mCanbusData.mSingleoOrDoublescreen);
							break;
						case BTNMENU_BACK:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x1C, mCanbusData.mSingleoOrDoublescreen);
							break;
						case BTNMENU_LANDR:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x16, mCanbusData.mSingleoOrDoublescreen);
							break;
						case BTNMENU_RADAR:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x12, 0xFF);
							break;
					}
					break;
				case R.id.backcar_button3:
					switch (btnlevel){
						case BTNMENU_MAIN:
							break;
						case BTNMENU_CAMERA:
							SendData(CanDataBaseDecorder.canBusSwitchView,
									0x03, 0xFF);
							break;
						case BTNMENU_PANORAMA:
							setBtnItemsVisible(btnLv2PanoramaModelMenu,View.GONE);
							setBtnItemsVisible(btnLv3MenuFront,View.VISIBLE);
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x14, mCanbusData.mSingleoOrDoublescreen);
							btnlevel = BTNMENU_FRONT;
							break;
						case BTNMENU_FRONT:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x1A, mCanbusData.mSingleoOrDoublescreen);
							break;
						case BTNMENU_BACK:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x1D, mCanbusData.mSingleoOrDoublescreen);
							break;
						case BTNMENU_LANDR:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x17, mCanbusData.mSingleoOrDoublescreen);
							break;
						case BTNMENU_RADAR:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x13, 0xFF);
							break;

					}
//                    SendData(CanDataBaseDecorder.canBusSwitchView,
//                            0x15, mCanbusData.mSingleoOrDoublescreen);
					break;
				case R.id.backcar_button4:
//                    SendData(CanDataBaseDecorder.canBusSwitchView,
//                            0x16, mCanbusData.mSingleoOrDoublescreen);
					switch (btnlevel){
						case BTNMENU_MAIN:
							break;
						case BTNMENU_CAMERA:
							SendData(CanDataBaseDecorder.canBusSwitchView,
									0x09, 0xFF);
							break;
						case BTNMENU_PANORAMA:
							setBtnItemsVisible(btnLv2PanoramaModelMenu,View.GONE);
							setBtnItemsVisible(btnLv3MenuBack,View.VISIBLE);
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x15, mCanbusData.mSingleoOrDoublescreen);
							btnlevel = BTNMENU_BACK;
							break;
						case BTNMENU_FRONT:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x1B, mCanbusData.mSingleoOrDoublescreen);
							break;
						case BTNMENU_BACK:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x1E, mCanbusData.mSingleoOrDoublescreen);
							break;
						case BTNMENU_LANDR:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x18, mCanbusData.mSingleoOrDoublescreen);
							break;
						case BTNMENU_RADAR:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x10, 0xFF);
							break;

					}

//                    setFrontBtnVisable(View.GONE);
//                    setBackBtnVisable(View.GONE);
//                    setLeftRightBtnVisable(View.VISIBLE);
					break;
				case R.id.backcar_button5:
					switch (btnlevel){
						case BTNMENU_MAIN:
							break;
						case BTNMENU_CAMERA:

							break;
						case BTNMENU_PANORAMA:
							setBtnItemsVisible(btnLv2PanoramaModelMenu,View.GONE);
							setBtnItemsVisible(btnLv3MenuLeftAndRight,View.VISIBLE);
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x16, mCanbusData.mSingleoOrDoublescreen);
							btnlevel = BTNMENU_LANDR;
							break;
						case BTNMENU_FRONT:
							break;
						case BTNMENU_BACK:
							SendData(CanDataBaseDecorder.canBusSwitchView, 0x1F, mCanbusData.mSingleoOrDoublescreen);
							break;
						case BTNMENU_LANDR:
							break;
					}
					break;
				case R.id.backcar_button6:
					SendData(CanDataBaseDecorder.canBusSwitchView, 0x20, 0xff);
					break;
				case R.id.backcar_button7:
					if (mCanbusData.mPanoramicRadarStop == 0) {
						SendData(CanDataBaseDecorder.canBusSwitchView, 0x0f, 0x01);
					} else if (mCanbusData.mPanoramicRadarStop == 1) {
						SendData(CanDataBaseDecorder.canBusSwitchView, 0x0f, 0x00);
					}
					break;
				case R.id.backcar_button15:

					switch (btnlevel){
						case BTNMENU_MAIN:

//							btnlevel = BTNMENU_PANORAMA;
							break;
						case BTNMENU_CAMERA:
							setBtnItemsVisible(btnLv2CameraModelMenu,View.GONE);
							setBtnItemsVisible(btnLv1Menu,View.VISIBLE);
							btnlevel = BTNMENU_MAIN;
							break;
						case BTNMENU_PANORAMA:
							setBtnItemsVisible(btnLv2PanoramaModelMenu,View.GONE);
							setBtnItemsVisible(btnLv1Menu,View.VISIBLE);
							btnlevel = BTNMENU_MAIN;
							break;
						case BTNMENU_FRONT:

							setBtnItemsVisible(btnLv3MenuFront,View.GONE);
							setBtnItemsVisible(btnLv2PanoramaModelMenu,View.VISIBLE);
							btnlevel = BTNMENU_PANORAMA;
							break;
						case BTNMENU_BACK:

							setBtnItemsVisible(btnLv3MenuBack,View.GONE);
							setBtnItemsVisible(btnLv2PanoramaModelMenu,View.VISIBLE);
							btnlevel = BTNMENU_PANORAMA;
							break;
						case BTNMENU_LANDR:
							setBtnItemsVisible(btnLv3MenuLeftAndRight,View.GONE);
							setBtnItemsVisible(btnLv2PanoramaModelMenu,View.VISIBLE);
							btnlevel = BTNMENU_PANORAMA;
							break;
						case BTNMENU_RADAR:
							setBtnItemsVisible(btnLv3MenuRadar,View.GONE);
							setBtnItemsVisible(btnLv2PanoramaModelMenu,View.VISIBLE);
							btnlevel = BTNMENU_PANORAMA;
							break;
					}
					updateBtnUI();
					break;
				case R.id.camera_elevation:
					SendData(CanDataBaseDecorder.canBusSwitchView,
							0x03, 0xff);
					break;
				case R.id.camera_wide_angle:
					SendData(CanDataBaseDecorder.canBusSwitchView,
							0x01, 0xff);
					break;
				case R.id.mute_switch:

					sendRardar[0] = 0x02;
					sendRardar[1] = 0x4A;
					sendRardar[2] = 0x08;
					if (mRadarVedioView.mRadarMute == 0x00) {

						sendRardar[3] = 1;
						sendCmdToCan(sendRardar, 4);
					} else {
						sendRardar[3] = 0;
						sendCmdToCan(sendRardar, 4);
					}
					break;
				default:
					break;
			}
		}

	};
	private void setHighlight() {
		int highLightIndex =-1;
		int secondHighLightIndex =-1;
		BtnItem[] currentBtns= null;
		switch (btnlevel){
			case BTNMENU_MAIN:
				for (BtnItem btnItem :
						btnLv1Menu) {
					layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
					Button temp = layout_360_ctrl.findViewById(btnItem.id);
					temp.setTextColor(Color.BLACK);
				}
				break;
			case BTNMENU_CAMERA:
				currentBtns=btnLv2CameraModelMenu;
				for (BtnItem btnItem :
						btnLv2CameraModelMenu) {
					layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
					Button temp = layout_360_ctrl.findViewById(btnItem.id);
					temp.setTextColor(Color.BLACK);
				}
				switch (mCanbusData.mCameraMode){
					case 0x00:
						highLightIndex=-1;
						break;
					case 0x01:
						highLightIndex=0;
						break;
					case 0x02:
						highLightIndex=1;
						break;
					case 0x03:
						highLightIndex=2;
						break;
					case 0x09:
						highLightIndex=3;
						break;
				}

				break;
			case BTNMENU_PANORAMA:
				currentBtns=btnLv2PanoramaModelMenu;
				for (BtnItem btnItem :
						btnLv2PanoramaModelMenu) {
					layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
					Button temp = layout_360_ctrl.findViewById(btnItem.id);
					temp.setTextColor(Color.BLACK);
				}
				switch (mCanbusData.mPanoramicCameraMode){
					case 0x00:
						highLightIndex=-1;
						break;
					case 0x10:
					case 0x11:
					case 0x12:
					case 0x13:
						highLightIndex=1;
						break;
					case 0x14:
						highLightIndex=2;
						break;
					case 0x15:
						highLightIndex=3;
						break;
					case 0x16:
					case 0x17:
						highLightIndex=4;
						break;
				}
				break;
			case BTNMENU_FRONT:
				currentBtns=btnLv3MenuFront;
				for (BtnItem btnItem :
						btnLv3MenuFront) {
					layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
					Button temp = layout_360_ctrl.findViewById(btnItem.id);
					temp.setTextColor(Color.BLACK);
				}
				switch (mCanbusData.mPanoramicCameraSubMode){
					case 0x00:
						highLightIndex=-1;
						break;
					case 0x19:
						highLightIndex=1;
						break;
					case 0x1A:
						highLightIndex=2;
						break;
					case 0x1B:
						highLightIndex=3;
						break;

				}
				break;
			case BTNMENU_BACK:
				currentBtns=btnLv3MenuBack;
				for (BtnItem btnItem :
						btnLv3MenuBack) {
					layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
					Button temp = layout_360_ctrl.findViewById(btnItem.id);
					temp.setTextColor(Color.BLACK);
				}
				switch (mCanbusData.mPanoramicCameraSubMode){
					case 0x00:
						highLightIndex=-1;
						break;
					case 0x1C:
						highLightIndex=1;
						break;
					case 0x1D:
						highLightIndex=2;
						break;
					case 0x1E:
						highLightIndex = 3;
						break;
					case 0x1F:
						highLightIndex = 4;
						break;

				}
				break;
			case BTNMENU_LANDR:
				currentBtns=btnLv3MenuLeftAndRight;
				for (BtnItem btnItem :
						btnLv3MenuLeftAndRight) {
					layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
					Button temp = layout_360_ctrl.findViewById(btnItem.id);
					temp.setTextColor(Color.BLACK);
				}
				if(mCanbusData.mPanoramicCameraMode == 0x16){
					highLightIndex = 1;
				}
				if(mCanbusData.mPanoramicCameraMode == 0x17){
					highLightIndex = 2;
				}
				switch (mCanbusData.mPanoramicCameraSubMode){
					case 0x00:
						highLightIndex=-1;
						break;
//					case 0x16:
//						highLightIndex=1;
//						break;
//					case 0x17:
//						highLightIndex=2;
//						break;
					case 0x18:
//						highLightIndex=3;
						secondHighLightIndex = 3;
						Log.e(TAG,"secondHighLightIndex");
						break;

				}
				break;
			case BTNMENU_RADAR:
				currentBtns=btnLv3MenuRadar;
				for (BtnItem btnItem :
						btnLv3MenuRadar) {
					layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
					Button temp = layout_360_ctrl.findViewById(btnItem.id);
					temp.setTextColor(Color.BLACK);
				}
				switch (mCanbusData.mPanoramicCameraMode){
					case 0x00:
						highLightIndex=-1;
						break;
					case 0x11:
						highLightIndex=0;
						break;
					case 0x12:
						highLightIndex=1;
						break;
					case 0x13:
						highLightIndex=2;
						break;
					case 0x10:
						highLightIndex = 3;
						break;

				}
				break;
		}
		if (highLightIndex == -1 || currentBtns == null ) {
			return;
		}
		Log.e(TAG,"highLightIndex:"+highLightIndex+" id:"+ currentBtns[highLightIndex].id
				+" name:"+currentBtns[highLightIndex].name);
		for (BtnItem btnItem :
				currentBtns) {
			layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
			Button temp = layout_360_ctrl.findViewById(btnItem.id);
			Log.e(TAG, "btnItem.id:" + btnItem.id);
			if (btnItem.id == currentBtns[highLightIndex].id) {
				temp.setTextColor(Color.GREEN);
				Log.e(TAG, "btnItem.id----2222:" + btnItem.id);
			} else {
				temp.setTextColor(Color.BLACK);
			}
			if(secondHighLightIndex!=-1){
				if (btnItem.id == currentBtns[secondHighLightIndex].id){
					temp.setTextColor(Color.GREEN);
				}
			}

		}


	}
	public void  setBtnItemsVisible(BtnItem[] btnItems,int visible){
		Log.e(TAG,"setBtnItemsVisible");
		synchronized (this) {
			Button btn_temp;
			for (int i = 0; i < btnItems.length; i++) {
				btn_temp = (Button) mRadarVedioView.getLayout().findViewById(btnItems[i].id);
				btn_temp.setVisibility(visible);
				btn_temp.setText(btnItems[i].name);
				btn_temp.setTextSize(17.0f);
			}

		}
	}
	class VW_GolfRadarUpdateAndInit implements RadarUpdateAndInit{

		@Override
		public void update() {
			// TODO Auto-generated method stub
			if (mRadarVedioView.firstpark &&!SystemInfo.getInstance().hasAVM()) {

				if (mRadarVedioView.mHaveOrginalCarCamera == 1) {
					mRadarVedioView.initDZMTbtn();
					mRadarVedioView.hcnSendEmptyMessageDelayed(CanWindowBase.MessageOthers, 4000);
					mRadarVedioView.camera_showpageId = 0;
					mRadarVedioView.showTonePage(false, true);
					mRadarVedioView.showVideoSetViewPage(true);

				} else {
					mRadarVedioView.showTonePage(false, true);
					mRadarVedioView.showVideoSetViewPage(false);
				}
				mRadarVedioView.firstpark = false;
			}

		}

		@Override
		public void initView() {
			// TODO Auto-generated method stub
			mRadarVedioView.initDZMTbtn();
		}

		@Override
		public void initView(View layout, Context context) {
			// TODO Auto-generated method stub

		}
	};

	@Override
	public void fragmentHidden(String fragmentname ,boolean isHide){
		if (fragmentname.equals(AirSetFragment_Golf_Hiwold.class.getName())) {
			if (isHide) {
				SendData(canBusAir_Set, 0xf0,0x00);//空调设置退出
			}
		}
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	@Override
	public void languageChang(int language){
		byte[] data = new byte[4];
		data[0] = 0x02;
		data[1] = (byte) 0x9A;
		data[2] = 0x01;

		String strLanguage = Locale.getDefault().getLanguage();
		if (strLanguage.compareTo("en") == 0) {
			data[3] = 0x01;
		} else if(strLanguage.compareTo("zh") == 0){
			data[3] = 0x02;
		} else if(strLanguage.compareTo("de") == 0){
			data[3] = 0x03;
		} else if(strLanguage.compareTo("it") == 0){
			data[3] = 0x04;
		} else if(strLanguage.compareTo("fr") == 0){
			data[3] = 0x05;
		} else if(strLanguage.compareTo("sv") == 0){
			data[3] = 0x06;
		} else if(strLanguage.compareTo("es") == 0){
			data[3] = 0x07;
		} else if(strLanguage.compareTo("nl") == 0){
			data[3] = 0x08;
		} else if(strLanguage.compareTo("pt") == 0){
			data[3] = 0x09;
		} else if(strLanguage.compareTo("ja") == 0){
			data[3] = 0x0A;
		} else if(strLanguage.compareTo("nb") == 0){
			data[3] = 0x0B;
		} else if(strLanguage.compareTo("fi") == 0){
			data[3] = 0x0C;
		} else if(strLanguage.compareTo("da") == 0){
			data[3] = 0x0D;
		} else if(strLanguage.compareTo("el") == 0){
			data[3] = 0x0E;
		} else if(strLanguage.compareTo("ar") == 0){
			data[3] = 0x0F;
		} else if(strLanguage.compareTo("tr") == 0){
			data[3] = 0x10;
		} else if(strLanguage.compareTo("pl") == 0){
			data[3] = 0x12;
		} else if(strLanguage.compareTo("cs") == 0){
			data[3] = 0x13;
		} else if(strLanguage.compareTo("hu") == 0){
			data[3] = 0x14;
		} else if(strLanguage.compareTo("ru") == 0){
			data[3] = 0x15;
		} else if(strLanguage.compareTo("ko") == 0){
			data[3] = 0x16;
		}
		sendCmdToCan(data, 4);
	};

	@Override
	public void AccOffOnStatus(int AccOn) {
		//super.AccOffOnStatus(AccOn);
		if (AccOn == 1){
			misFirst = true;
			int id = languageCH;
			String language = Locale.getDefault().getLanguage();
			String country = Locale.getDefault().getCountry();
			if (language.compareTo("zh") == 0) {
				if (country.compareTo("TW") == 0) {
					id = languageTW;
				}
				else {
					id = languageCH;
				}
			}else if(language.toUpperCase().compareTo("PL") == 0){
				id = 0x12;
			}else if(language.toUpperCase().compareTo("CZ") == 0){
				id = 0x13;
			}else if(language.toUpperCase().compareTo("HU") == 0){
				id = 0x14;
			} else if(language.toUpperCase().compareTo("RU") == 0){
				id = 0x15;
			} else if(language.toUpperCase().compareTo("KO") == 0){
				id = 0x16;
			}else if(language.toUpperCase().compareTo("AR") == 0){
				id = 0x17;
			}else if(language.toUpperCase().compareTo("MS") == 0){
				id = 0x18;
			}else if(language.toUpperCase().compareTo("TH") == 0){
				id = 0x19;
			} else {
				id = languageEn;
			}
			languageChang(id);
			if (mFirstIntoRadar) {

			}
			if (mDataCarInfo_1 != null) {
				mDataCarInfo_1[4] = 0;
			}
		}

	}

	@Override
	public ArrayList<ISettingItem> addToSettingItem(ArrayList<ISettingItem> itemList,ISettingItem settingItem )
	{

		for (int i = 0; i < itemList.size(); i++) {
			if (settingItem.getItemTitleRid() == 0) {

				if(itemList.get(i).getItemTitle().equals(settingItem.getItemTitle())){
					//Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
					if (!settingItem.getVisible()) {
						itemList.remove(i);
						return itemList;
					}
					else {
						return itemList;
					}

				}
			}
			else {
				if(itemList.get(i).getItemTitleRid() == settingItem.getItemTitleRid()) {
					//Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
					if (!settingItem.getVisible()) {
						itemList.remove(i);
						return itemList;
					}
					else {
						return itemList;
					}

				}
			}
		}
		if(settingItem.getVisible()==false)
		{
			return itemList;
		}
		else {
			itemList.add(settingItem);
			return itemList;
		}

	}

	@Override
	public void ConnectCanBox(boolean connect) {
		if (connect) {

			// 请求数据
			RequestData();
		} else {

		}
	}

	private void read0x17Data(byte[] pData, int size){

		mCanbusData.m1PowerUse = Util.get2byteToInt(pData[2], pData[3]);
		mCanbusData.m1AvailableTrip = Util.get2byteToInt(pData[4], pData[5]);
		mCanbusData.m2PowerUse = Util.get2byteToInt(pData[6], pData[7]);
		mCanbusData.m2AvailableTrip = Util.get2byteToInt(pData[8], pData[9]);
		mCanbusData.m3PowerUse = Util.get2byteToInt(pData[10], pData[11]);
		mCanbusData.m3AvailableTrip = Util.get2byteToInt(pData[12], pData[13]);

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
		NotifyUI(mCanbusData, 0);
	}

	private void read0x18Data(byte[] pData, int size){

		mCanbusData.mAvailablePower = Util.get2byteToInt(pData[2], pData[3]);
		mCanbusData.mPowerStream = pData[4];
		mCanbusData.mBeenTrip = Util.get2byteToInt(pData[5], pData[6]);
		mCanbusData.mCleanTrip = Util.get2byteToInt(pData[7], pData[8]);
		mCanbusData.mCleanScale = pData[9];
		mCanbusData.mCurrentBattery = pData[10];

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
		NotifyUI(mCanbusData, 0);
	}

	private void read0x88Data(byte[] pData, int size){
		mCanbusData.hasEMODE = Util.getData(pData[2], 7);
		mCanbusData.hasMixPower = Util.getData(pData[2], 6);
		mCanbusData.hasBatteryKeep = Util.getData(pData[2], 5);
		mCanbusData.hasBatteryCharge = Util.getData(pData[2], 4);
		mCanbusData.hasGTEMode = Util.getData(pData[2], 3);

		mCanbusData.mEMODE = Util.getData(pData[3], 7);
		mCanbusData.mMixPower = Util.getData(pData[3], 6);
		mCanbusData.mBatteryKeep = Util.getData(pData[3], 5);
		mCanbusData.mBatteryCharge = Util.getData(pData[3], 4);
		mCanbusData.mGTEMode = Util.getData(pData[3], 3);

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
		NotifyUI(mCanbusData, 0);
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
					AirSetFragment_Golf_Hiwold.class.getName());
		}
	}
}
