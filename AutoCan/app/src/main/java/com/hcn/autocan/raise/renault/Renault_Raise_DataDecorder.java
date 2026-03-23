package com.hcn.autocan.raise.renault;

import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_HANGDOWN;
import static android.carsource.McuConstant.K_LEFT;
import static android.carsource.McuConstant.K_PLAY_PAUSE;
import static android.carsource.McuConstant.K_RIGHT;

import android.app.Service;
import android.carsource.McuConstant;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Message;
import android.sourceservice.ExtAudioMuxer;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotDataDecorder;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.RadarView;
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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

public class Renault_Raise_DataDecorder extends CanDataBaseDecorder {
	private String TAG = "renault_Raise";
	SharedPreferencesUtil mSharedPreferencesUtil = null;
	private MyRadarOnClick mRadarOnClick = null;
	private ImageButton imgv = null;
	private View layout_360_ctrl = null;
	int[][] MenuItemData = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air_set, R.string.main_carAir, } ,
			{R.drawable.can_tpms, R.string.str_tpms_title, },
			{ R.drawable.can_info, R.string. main_carinfo },};
	int[][] MenuItemData_noTpms = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air_set, R.string.main_carAir, },
			{ R.drawable.can_info, R.string. main_carinfo },
	};
	int[][] Menu_info = {
			{ R.drawable.can_info, R.string. main_carinfo },
			{ R.drawable.can_setting, R.string.main_canset },
	};
	int[][] MenuItemData_0916 = {
			{ R.drawable.can_info, R.string. main_carinfo },
			{ R.drawable.can_setting, R.string.main_canset },
	};

	int[][] MenuItemDataEQ = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air_set, R.string.main_carAir, } ,
			{R.drawable.can_tpms, R.string.str_tpms_title, },
			{ R.drawable.can_info, R.string. main_carinfo },
			{ R.drawable.can_eq, R.string. main_caneq },
	};

	int [] VISIBLE_ID= {
			R.id.air_set_ac,
			R.id.air_set_fast,
			R.id.air_set_nomal,
			R.id.air_set_soft,
			R.id.air_set_cycle_auto,
			R.id.air_set_cycle,
			R.id.air_set_wind_mode,
			R.id.air_set_ac_max
	};

	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_right_heat,
			R.id.air_set_left_heat,
	};

	int [] AIR_VISIBLE_LOW_MANUAL = {
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_mode_sub,
			R.id.air_set_mode_add,
			R.id.air_set_cycle_btn,
	};

	int [] AIR_INVISIBLE_LOW_MANUAL = {
			R.id.air_set_auto,
			R.id.air_set_dual,
			R.id.air_set_wind_up,
			R.id.air_set_wind_down,
			R.id.air_set_wind_palle,
			R.id.air_set_ac_max,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_right_heat,
			R.id.air_set_left_heat,
			R.id.air_set_wind_mode,
	};

	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	private int mCurMinute = -1;
	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;

	CanbusData_Renault mCanbusData = null;
	private int lastMode=0;   //默认FM
	private final String ACTION_VOLUMD_CHANGE_AUTO = "android.intent.action.VolumdChangeAuto";
	private final String AUTO_KEY_VOLUMD_CHANGE_INDEX = "autokey.VolumdChangeIndex";
	Context mContext = null;

	public Renault_Raise_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		this.mContext = context;
		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
		mCanbusData = new CanbusData_Renault();
		air_obj=new AIR();

		if(isLowManualAir()||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Low_manual
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_22KADJAR_L_Manual
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L_Auto
		){
			air_obj.setVisibleID(AIR_VISIBLE_LOW_MANUAL);
			air_obj.setInvisibleID(AIR_INVISIBLE_LOW_MANUAL);
		} else {
			air_obj.setVisibleID(VISIBLE_ID);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		}

		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);

		mDoorView = new CanDoorWindow(R.layout.door_layout);

		// mRadarView = new CanRadarWindow(R.layout.radar_layout); 要在 RadarView.setIsRardar_16(true); 后面进行初始化 不然会报错
		RadarView.setIsRardar_16(true);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.setMisRardar_16(true);
		mRadarVedioView.SetRadarDisplay(0, true);
		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);


		//全景视角控制按钮
		mRadarOnClick = new MyRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN://按下时显示
						layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
						layout_360_ctrl.setVisibility(View.VISIBLE);
						ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.VISIBLE);

						//前景
						Button btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button1);
						btnTemp.setText(getStr(R.string.raz_chAn_cam_front));
						btnTemp.setVisibility(View.VISIBLE);
						//后景
						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button2);
						btnTemp.setText(getStr(R.string.raz_chAn_cam_rear));
						btnTemp.setVisibility(View.VISIBLE);
						//左景
						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button3);
						btnTemp.setText(getStr(R.string.raz_chAn_cam_left));
						btnTemp.setVisibility(View.VISIBLE);
						//右景
						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button4);
						btnTemp.setText(getStr(R.string.raz_chAn_cam_right));
						btnTemp.setVisibility(View.VISIBLE);

//						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button5);
//						btnTemp.setText("轨迹线");
//						btnTemp.setVisibility(View.VISIBLE);
//
//						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button6);
//						btnTemp.setText("标尺线");
//						btnTemp.setVisibility(View.VISIBLE);
//
//						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button7);
//						btnTemp.setText("中轴线");
//						btnTemp.setVisibility(View.VISIBLE);
//
//						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button8);
//						btnTemp.setText("ZOOM AUTO");
//						btnTemp.setVisibility(View.VISIBLE);

						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button9);
						btnTemp.setText(getStr(R.string.str_left_view));
						btnTemp.setVisibility(View.VISIBLE);

						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button10);
						btnTemp.setText(getStr(R.string.str_front_view));
						btnTemp.setVisibility(View.VISIBLE);

						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button11);
						btnTemp.setText(getStr(R.string.str_right_view));
						btnTemp.setVisibility(View.VISIBLE);

						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.backcar_button12);
						btnTemp.setText(getStr(R.string.str_auto_view_rotat));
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

		ReadCameraSet();
		initInfoItem();
		initSeatMassageSet();
		initHeadupSet();
		initResetSet();
		initOtherSet();
		initEQ();
		initDisplaySet();
		initUserSet();
		initDriveSet();
		initObstacleDetectionSet();
		initAtmosphereLampSet();
		initIonSet();
	}

	class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
		Button button;
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			byte[] cmdArr=new byte[4];
			cmdArr[0]= (byte) 0x83;
			cmdArr[1]= (byte) 0x02;
			cmdArr[2]= (byte) 0x00;
			cmdArr[3]= (byte) 0x00;
			switch (v.getId()) {
				case R.id.backcar_button1:
					cmdArr[2]= (byte) 0xB0;
					cmdArr[3]= (byte) 0x01;
					break;
				case R.id.backcar_button2:
					cmdArr[2]= (byte) 0xB0;
					cmdArr[3]= (byte) 0x02;
					break;
				case R.id.backcar_button3:
					cmdArr[2]= (byte) 0xB0;
					cmdArr[3]= (byte) 0x03;
					break;
				case R.id.backcar_button4:
					cmdArr[2]= (byte) 0xB0;
					cmdArr[3]= (byte) 0x04;
					break;
//				case R.id.backcar_button5:
//					cmdArr[2]= (byte) 0xB3;
//					cmdArr[3]= (byte) 0x01;
//					break;
//				case R.id.backcar_button6:
//					cmdArr[2]= (byte) 0xB4;
//					cmdArr[3]= (byte) 0x01;
//					break;
//				case R.id.backcar_button7:
//					cmdArr[2]= (byte) 0xB5;
//					cmdArr[3]= (byte) 0x01;
//					break;
//				case R.id.backcar_button8:
//					cmdArr[2]= (byte) 0xB6;
//					cmdArr[3]= (byte) 0x01;
//					break;

				case R.id.backcar_button9:
					cmdArr[2]= (byte) 0xB2;
					cmdArr[3]= (byte) 0x01;
					break;
				case R.id.backcar_button10:
					cmdArr[2]= (byte) 0xB2;
					cmdArr[3]= (byte) 0x02;
					break;
				case R.id.backcar_button11:
					cmdArr[2]= (byte) 0xB2;
					cmdArr[3]= (byte) 0x03;
					break;
				case R.id.backcar_button12:
					cmdArr[2]= (byte) 0xB2;
					cmdArr[3]= (byte) 0x04;
					break;
				case R.id.camera_close:
					handle360Video(false);
					break;
			}
			sendCmdToCan(cmdArr,cmdArr.length);
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	//全景界面触摸显示延时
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
				break;
		}
	}

	@Override
	public int[][] getMainMenuItemData() {
		if(AutoCanBusType.eCBT_Rasie_RENAULT_0916 == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_Rasie_RENAULT_21_EXPERSS_LOGAN == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_Rasie_RENAULT_22_DUSTER == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_Rasie_RENAULT_RUSSIA_UAZ == CanApp.getCanBusType() ) {
			return MenuItemData_0916;
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_21_23_VESTA){
			return Menu_info;
		}
		if(AutoCanBusType.eCBT_Raise_RENAULT_15_cb_mid_low == CanApp.getCanBusType()){
			return null;
		}
		if(isMegane4() || isCLIO5()||AutoCanBusType.eCBT_RAISE_NISSAN_24Townstar==CanApp.getCanBusType()){
			return MenuItemDataEQ;
		}
		// TODO Auto-generated method stub
//		if (mITpms == null || (mITpms != null && mITpms.size() == 0)) {
//			return MenuItemData_noTpms;
//		}
		if (isLowType()){
			return MenuItemData_noTpms;
		}
		return MenuItemData;
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch (pData[0]) {
			case 0x20:
				if ((pData[2] & 0xFF) != 0x03 && (pData[2] & 0xFF) != 0x04) {
					if ((pData[3] & 0xff) == 1) {
						handleSWCPress(pData[2] & 0xFF);
					} else if ((pData[3] & 0xff) == 2) {
						if((pData[2]&0xFF)==0x09
								||(pData[2]&0xFF) == 0x0A
								||(pData[2] & 0xff) == 0x06) {
							PerformSWCKey(K_HANGDOWN);
							mCurrentSWCKeyCode =0 ;
							return false;
						}else {
							handleSWCContinuePress();
						}
					} else {
						handleSWCRelease(mCurrentSWCKeyCode);
					}
				} else {
					handleKnob(pData);
				}
				break;
			case 0x21:
				ReadAirInfo(pData, size);
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case 0x22:
				ReadRearRadarInfo(pData, size);
				break;
			case 0x23:
				ReadFrontRadarInfo(pData, size);
				break;
			case 0x24:
				if(AutoCanBusType.eCBT_Rasie_RENAULT_0916 == CanApp.getCanBusType()
						|| AutoCanBusType.eCBT_Rasie_RENAULT_21_EXPERSS_LOGAN == CanApp.getCanBusType()
						|| AutoCanBusType.eCBT_Rasie_RENAULT_22_DUSTER == CanApp.getCanBusType()) {
					return false;
				}
				ReadLeftRadarInfo(pData, size);
				break;
			case 0x25:
				if(AutoCanBusType.eCBT_Rasie_RENAULT_0916 == CanApp.getCanBusType()
						|| AutoCanBusType.eCBT_Rasie_RENAULT_21_EXPERSS_LOGAN == CanApp.getCanBusType()
						|| AutoCanBusType.eCBT_Rasie_RENAULT_22_DUSTER == CanApp.getCanBusType()) {
					return false;
				}
				ReadRightRadarInfo(pData, size);
				break;
			case 0x28:
				if(AutoCanBusType.eCBT_Rasie_RENAULT_0916 == CanApp.getCanBusType()
						|| AutoCanBusType.eCBT_Rasie_RENAULT_21_EXPERSS_LOGAN == CanApp.getCanBusType()
						|| AutoCanBusType.eCBT_Rasie_RENAULT_22_DUSTER == CanApp.getCanBusType()) {
					return false;
				}
				ReadDoorInfo(pData, size);
				break;
			case 0x30:
				ReadAngleInfo(pData, size);
				break;
			case 0x3d:
				centerCtrlPress(pData,size);
				break;
			case 0x3E:
				ReadKnobInfo(pData, size);
				break;
			case 0x40:
				readModeInfo(pData,size);
				break;
			case 0x41:
				readCarTiltInfo(pData,size);
				break;
			case 0x61:
				if(AutoCanBusType.eCBT_Rasie_RENAULT_0916 == CanApp.getCanBusType()
						|| AutoCanBusType.eCBT_Rasie_RENAULT_21_EXPERSS_LOGAN == CanApp.getCanBusType()
						|| AutoCanBusType.eCBT_Rasie_RENAULT_22_DUSTER == CanApp.getCanBusType()) {
					return false;
				}
				ReadTpmsInfo(pData, size);
				break;
			case 0x71:
				ReadDriveSet(pData, size);
				ReadUserSet(pData, size);
				ReadDisplaySet(pData, size);
				ReadObstacleDetectionSet(pData, size);
				ReadAtmosphereLampSet(pData, size);
				ReadIonSet(pData, size);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
				break;
			case 0x72:
				readSeatMassageSet(pData, size);
				readHeadupSet(pData,size);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
				break;
			case 0x73:
				ReadUserSet_3(pData, size);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
				break;
			case 0x74:
				read360Info(pData,size);
				break;
			case (byte) 0x81://
			case (byte) 0x82://
				readCarInfo(pData, size);
				break;
			case (byte) 0x91://
				ReadSOSInfo(pData, size);
				break;
			case 0x7f:// version
				ReadVersionInfo(pData, size);
				break;
			case 0x0A:// volume
//				if(AutoCanBusType.eCBT_Rasie_RENAULT_0916 == CanApp.getCanBusType()
//						|| AutoCanBusType.eCBT_Rasie_RENAULT_21_EXPERSS_LOGAN == CanApp.getCanBusType()
//						|| AutoCanBusType.eCBT_Rasie_RENAULT_22_DUSTER == CanApp.getCanBusType()) {
//					return false;
//				}
				ReadVolumeInfo(pData, size);
				break;
			case 0x10:// CD SOURCE
				readCDSource(pData, size);
				break;
			case 0x7D:
				//09-16款可雷诺使用车辆信息里的车门和转角
				hasDoor = true;
				hasAngle = true;
				readCarInfo_0916(pData, size);
				break;
			case 0x7E:
				readFuction(pData, size);
				break;
			case (byte) 0xA0:
				readPanelClick(pData);
				break;
			case (byte)0x93:
				readEqInfo(pData,size);
				break;
		}
		return false;
	}
	ICarInfoItem item_tilt_forward_backward=new CarInfoItem();//前后倾斜
	ICarInfoItem item_tilt_left_right=new CarInfoItem();//左右倾斜

	private void readCarTiltInfo(byte[]pData,int size){
		if (myCarInfoList_0916==null){
			myCarInfoList_0916=new ArrayList<>();
		}
		item_tilt_forward_backward.setTitle(getStr(R.string.str_tilt_forward_backward));
		if (((Util.getData(pData[2],0,7)-120)/2>30)||(Util.getData(pData[2],0,7)-120)/2<-30){
			item_tilt_forward_backward.setValue("--");
		}else {
			item_tilt_forward_backward.setValue((Util.getData(pData[2],0,7)-120)/2+"°");
		}
		item_tilt_left_right.setTitle(getStr(R.string.str_tilt_left_and_right));
		if (((Util.getData(pData[3],0,7)-120)/2>30)||(Util.getData(pData[3],0,7)-120)/2<-30){
			item_tilt_left_right.setValue("--");
		}else {
			item_tilt_left_right.setValue((Util.getData(pData[3],0,7)-120)/2+"°");
		}
		checkout(1,item_tilt_forward_backward);
		checkout(1,item_tilt_left_right);
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	private void readEqInfo(byte[] pData,int size){
		mEqDataInfo.m_bCurrVol = pData[2];
		mEqDataInfo.m_bBass = (byte) (pData[3] + 9);
		mEqDataInfo.m_bTre = (byte) (pData[4] + 9);
		mEqDataInfo.m_bBal = (byte) (pData[5] + 5);
		mEqDataInfo.m_bFad = (byte) (5 - pData[6]);

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void read360Info(byte[] pData,int size){
		item_trajectory_line.setItemIndex(Util.getData(pData[3],7));
		item_ruler_line.setItemIndex(Util.getData(pData[3],6));
		item_central_axis.setItemIndex(Util.getData(pData[3],5));
		item_zoom_auto.setItemIndex(Util.getData(pData[3],4));
		item_default_view.setItemIndex(Util.getData(pData[3],0,2));
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
		if((pData[2] & 0xff) == 0x00){
			handle360Video(false);
		}else {
			handle360Video(true);
		}
	}

	private void ReadUserSet_3(byte[] data, int size) {
		item_user_AutoRelock.setItemIndex(Util.getData(data[2], 0));
		item_user_HandsFreeKeyFunction.setItemIndex(Util.getData(data[2], 1));
		item_user_UnlockingWalkAwayLocking.setItemIndex(Util.getData(data[2], 2));
		item_user_SilentMode.setItemIndex(Util.getData(data[2], 3));
		item_user_FrontRearLastDripWipe.setItemIndex(Util.getData(data[2], 4));
		item_user_AutomaticFrontWiper.setItemIndex(Util.getData(data[2], 5));
		item_user_AutomaticMirrorsUnfolding.setItemIndex(Util.getData(data[2], 6));
		item_walk_away_closing_sound.setItemIndex(Util.getData(data[2],7));
		item_climate.setItemIndex(Util.getData(data[3],2));
		item_steering.setItemIndex(Util.getData(data[3],0,1));
		item_approach_unlocking.setItemIndex(Util.getData(data[3],3));
		itemAutoAQS.setItemIndex(Util.getData(data[4],3));
		itemTrafficSign.setItemIndex(Util.getData(data[4],2));
		itemLdw.setItemIndex(Util.getData(data[4],0,1) - 1);
		item_my_safety.setItemIndex(Util.getData(data[7], 7));
		item_speed_warning_sound.setItemIndex(Util.getData(data[7], 6));
		item_extreme_Change_Sound.setItemIndex(Util.getData(data[7], 5));
		item_avoid_lane_intersections.setItemIndex(Util.getData(data[7], 4));
		item_virtual_real_intervention.setItemIndex(Util.getData(data[7], 3));
		item_traction_control.setItemIndex(Util.getData(data[7], 2));
		item_Exp_proactive_braking_warning.setItemIndex(Util.getData(data[7], 0,1)-1);
		item_speed_unit.setItemIndex(Util.getData(data[4], 7));
		item_rear_incoming_vehicle_alarm.setItemIndex(Util.getData(data[4], 6));
		item_Lane_dep_vib_intensity.setItemIndex(Util.getData(data[4], 4,5));
		if (Util.getData(data[5],7)==1||Util.getData(data[5],6)==1||Util.getData(data[5],5)==1||Util.getData(data[5],4)==1
				||Util.getData(data[5],3)==1||Util.getData(data[5],2)==1||Util.getData(data[5],1)==1||Util.getData(data[5],0)==1){
			if(Util.isForeground(mServiceContext,"CanActivity")){
				Util.goToFragment(mServiceContext,HW_SettingFragmet.class.getName());
			}
		}
		if (Util.getData(data[6],7)==1||Util.getData(data[6],6)==1||Util.getData(data[6],5)==1||Util.getData(data[6],4)==1
				||Util.getData(data[6],3)==1||Util.getData(data[6],2)==1||Util.getData(data[6],1)==1||Util.getData(data[6],0)==1){
			if(Util.isForeground(mServiceContext,"CanActivity")){
				Util.goToFragment(mServiceContext,HW_SettingFragmet.class.getName());
			}
		}
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadVolumeInfo(byte[] pData, int size) {
		int vol = Util.getData(pData[2], 0, 6);
		if(vol >40) {
			vol = 40;
		}
		if(vol < 0) {
			vol = 0;
		}

		if(Util.getData(pData[2], 7) == 1){
			Intent it = new Intent();
			it.setAction(ACTION_VOLUMD_CHANGE_AUTO);
			it.putExtra(AUTO_KEY_VOLUMD_CHANGE_INDEX, vol);
			mContext.sendBroadcast(it);

		}
	}

	private void readCDSource(byte[] pData, int size) {

		if( Util.getData(pData[2],0,2) == 3) {  //request channel to aux
			if(mCurMode != AppMode.AUX) {
				setLastMode(mCurMode);
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
			}
		}else {   //release aux to old mode
			changeMode();
			PerformSWCKey(OpandoraKeyIndex.KEY_UICC_RETURN);
		}
	}

	private ArrayList<ITpms>mITpms = new ArrayList<ITpms>();
	private void ReadTpmsInfo(byte[] pDate,int size){
		TPMS.setCommontMsg(getTpmsWarnString(pDate[2]));
		if (mITpms.size() == 0) {
			TPMS tpms = new TPMS(mServiceContext);
			tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
			mITpms.add(tpms);
			tpms = new TPMS(mServiceContext);
			tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
			mITpms.add(tpms);
			tpms = new TPMS(mServiceContext);
			tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
			mITpms.add(tpms);
			tpms = new TPMS(mServiceContext);
			tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
			mITpms.add(tpms);
		}

		mITpms.get(MyContants.TYRE_FRONT_LEFT).setPressureStr(getTpmsString(pDate[3]));
		mITpms.get(MyContants.TYRE_FRONT_RIGHT).setPressureStr(getTpmsString(pDate[4]));
		mITpms.get(MyContants.TYRE_REAR_LEFT).setPressureStr(getTpmsString(pDate[5]));
		mITpms.get(MyContants.TYRE_REAR_RIGHT).setPressureStr(getTpmsString(pDate[6]));
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public ArrayList<ITpms> getTpms(){
		return mITpms;
	}
	private String getTpmsString(byte data){
		String string = "--.--";
		if (data == (byte)0xff) {

		}
		else {
			string = String.format("%.1f", Util.get1byteToShort(data) * 0.03f);
		}
		return string;
	}
	private String getTpmsWarnString(int data){
		String string = "";
		switch (data) {
			case 0x00:
				string = "";
				break;
			case 0x01:
				string = mServiceContext.getString(R.string.tpms_warm_commont1);
				break;
			case 0x02:
				string = mServiceContext.getString(R.string.tpms_warm_commont2);
				break;
			case 0x03:
				string = mServiceContext.getString(R.string.tpms_warm_commont3);
				break;
			case 0x04:
				string = mServiceContext.getString(R.string.tpms_warm_commont4);
				break;
			case 0x05:
				string = mServiceContext.getString(R.string.tpms_warm_commont5);
				break;
			case 0x06:
				string = mServiceContext.getString(R.string.tpms_warm_commont6);
				break;
			default:
				break;
		}
		return string;
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		if (AccOn == 1) {
			RequestData();
		} else {
			for (int i = 0; i < doorValue.length; i++) {
				doorValue[i] = 0;
			}
		}
	}

	private void handleKnob(byte[] pData) {
		if ((pData[2] & 0xFF) == 0x03) {
			for (int i = 0; i < (pData[3] & 0xFF); i++) {
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP);
			}
		} else if ((pData[2] & 0xFF) == 0x04) {
			for (int i = 0; i < (pData[3] & 0xFF); i++) {
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN);
			}
		}
	}

	private void ReadRearRadarInfo(byte[] pData, int size) {

		mRadarVedioView.mRearLeft = GetRadarLevel_6(Util.byteToInt(pData[2]));
		mRadarView.mRearLeft = GetRadarLevel_6(Util.byteToInt(pData[2]));
		mRadarVedioView.mRearMidLeft = GetRadarLevel_8(Util.byteToInt(pData[3]));
		mRadarView.mRearMidLeft = GetRadarLevel_8(Util.byteToInt(pData[3]));
		mRadarVedioView.mRearMidRight = GetRadarLevel_8(Util.byteToInt(pData[4]));
		mRadarView.mRearMidRight = GetRadarLevel_8(Util.byteToInt(pData[4]));

		mRadarVedioView.mRearRight = GetRadarLevel_6(Util.byteToInt(pData[5]));
		mRadarView.mRearRight = GetRadarLevel_6(Util.byteToInt(pData[5]));

		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		} else {
			//20250306售后新增 无数据一秒后隐藏
			 mRadarView.Refresh(1000);
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}

	private void ReadFrontRadarInfo(byte[] pData, int size) {

		mRadarVedioView.mFrontLeft = GetRadarLevel_6(Util.byteToInt(pData[2]));
		mRadarView.mFrontLeft = GetRadarLevel_6(Util.byteToInt(pData[2]));
		mRadarVedioView.mFrontMidLeft = GetRadarLevel_8(Util.byteToInt(pData[3]));
		mRadarView.mFrontMidLeft = GetRadarLevel_8(Util.byteToInt(pData[3]));
		mRadarVedioView.mFrontMidRight = GetRadarLevel_8(Util.byteToInt(pData[4]));
		mRadarView.mFrontMidRight = GetRadarLevel_8(Util.byteToInt(pData[4]));

		mRadarVedioView.mFrontRight = GetRadarLevel_6(Util.byteToInt(pData[5]));
		mRadarView.mFrontRight = GetRadarLevel_6(Util.byteToInt(pData[5]));

		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		} else {
			 mRadarView.Refresh(1000);
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}

	private void ReadLeftRadarInfo(byte[] pData, int size) {
		mRadarVedioView.mFrontLeftWide = GetRadarLevel_6(Util.byteToInt(pData[2]));
		mRadarView.mFrontLeftWide = GetRadarLevel_6(Util.byteToInt(pData[2]));
		mRadarVedioView.mFrontLeftMidWide = GetRadarLevel_6(Util.byteToInt(pData[3]));
		mRadarView.mFrontLeftMidWide = GetRadarLevel_6(Util.byteToInt(pData[3]));
		mRadarVedioView.mRearLeftWide = GetRadarLevel_6(Util.byteToInt(pData[5]));
		mRadarView.mRearLeftWide = GetRadarLevel_6(Util.byteToInt(pData[5]));

		mRadarVedioView.mRearLeftMidWide = GetRadarLevel_6(Util.byteToInt(pData[4]));
		mRadarView.mRearLeftMidWide = GetRadarLevel_6(Util.byteToInt(pData[4]));

		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		} else {
			 mRadarView.Refresh(1000);
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}

	private void ReadRightRadarInfo(byte[] pData, int size) {
		mRadarVedioView.mFrontRightWide = GetRadarLevel_6(Util.byteToInt(pData[2]));
		mRadarView.mFrontRightWide = GetRadarLevel_6(Util.byteToInt(pData[2]));
		mRadarVedioView.mFrontRightMidWide = GetRadarLevel_6(Util.byteToInt(pData[3]));
		mRadarView.mFrontRightMidWide = GetRadarLevel_6(Util.byteToInt(pData[3]));
		mRadarVedioView.mRearRightWide = GetRadarLevel_6(Util.byteToInt(pData[5]));
		mRadarView.mRearRightWide = GetRadarLevel_6(Util.byteToInt(pData[5]));
		mRadarVedioView.mRearRightMidWide = GetRadarLevel_6(Util.byteToInt(pData[4]));
		mRadarView.mRearRightMidWide = GetRadarLevel_6(Util.byteToInt(pData[4]));

		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		} else {
			 mRadarView.Refresh(1000);
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}


	int GetRadarLevel_8(int data){
		int level = 0;
		if (data == 0) {
			level  = 0;
		}
		else	if (data == 1) {
			level  = 8;
		}else	if (data == 2) {
			level  = 6;
		}else	if (data == 3) {
			level  = 4;
		}else	if (data == 4) {
			level  = 2;
		}
		return level;
	}

	int GetRadarLevel_6(int data){
		int level = 0;
		if (data == 0) {
			level  = 0;
		}
		else	if (data == 1) {
			level  = 6;
		}else	if (data == 2) {
			level  = 5;
		}else	if (data == 3) {
			level  = 4;
		}else	if (data == 4) {
			level  = 2;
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
		short tmpdata = (short) (((Util.getData(pData[2], 0, 6)) << 8) + (pData[3] & 0xFF));
		// short tmpdata = 100;
		int tag = Util.getData(pData[2], 7, 7);
		if (tag == 1) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 0x1518);
		} else {
			direction = 1;
			eps = (int) ((tmpdata * 54.0) / 0x1518);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}
	byte[] doorValue = new byte[4];
	private void ReadDoorInfo(byte[] pData, int size) {
		byte[] doorInfos = new byte[4];

		mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);
		mDoorView.mRearLeft =  Util.getData(pData[2], 4, 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
		mDoorView.mRear =Util.getData(pData[2], 3, 3);
		mDoorView.mFront =  Util.getData(pData[2], 2);

		Log.e(TAG, "mFrontLeft:" + mDoorView.mFrontLeft);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		Log.e(TAG, "nIsHasOneOpen:" + nIsHasOneOpen);
		System.arraycopy(pData, 0, doorInfos, 0, 3);
		if (!Arrays.equals(doorInfos, doorValue)) {
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		float outTempValue=Util.get1byteToShort(pData[3]) - 40;
		if (outTempValue!=0x00&&outTempValue>=(-39)&&outTempValue<=87){
		mCanbusData.outdoortempValue = Util.get1byteToShort(pData[3]) - 40;
		if (pData[3] == (byte)0xff ) {
			mCanbusData.outdoortemp = "--" + mServiceContext.getString(R.string.Centigrade);
		}
		else if (pData[3] == (byte)0xfe ){
			mCanbusData.outdoortemp = "";
		}
		else{
			mCanbusData.outdoortemp = String.format("%.0f", mCanbusData.outdoortempValue) + mServiceContext.getString(R.string.Centigrade);
		}
		}else {
			mCanbusData.outdoortemp = "";
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[1]);

		doorValue = doorInfos;
	}

	private byte[] lastAirInfo = null;

	private void ReadAirInfo(byte[] pData, int size) {

		air_obj.maxFront(Util.getData(pData[2], 0, 0));
		air_obj.rearDisFog(Util.getData(pData[2], 1));
		air_obj.dual(Util.getData(pData[2], 2));
		air_obj.autoMode(Util.getData(pData[2], 3));
		//mAirView.mAQS = Util.getData(pData[2], 7);
		if (Util.getData(pData[2], 4) == 1) {
			air_obj.cycleMode(1);    //内循环
		} else {
			air_obj.cycleMode(2);    //外循环
		}

		if(Util.getData(pData[2],7) == 1){
			air_obj.cycleMode(3);
		}

		// mAirView.mCycle = Util.getData(pData[2], 2, 2);
		if (CanApp.getCanBusType()==AutoCanBusType.eCBT_Raise_Smart_15_18Smart){//仅⑮车型
			if (Util.getData(pData[2], 6)==0){
				air_obj.AC(1);
			}else if (Util.getData(pData[2], 6)==1){
				air_obj.AC(0);
			}
		}else {
			air_obj.AC(Util.getData(pData[2], 6));
		}
		air_obj.windMode(dealWindMode(Util.getData(pData[3],0,2)));
		air_obj.setNomal(Util.getData(pData[3], 4));
		air_obj.ACMax(Util.getData(pData[3], 3));
		air_obj.setFast(Util.getData(pData[3], 5));
		air_obj.setSoft(Util.getData(pData[3], 6));
		air_obj.setEcon(Util.getData(pData[3], 7));
		air_obj.windLevelMax(8);

		if(Util.getData(pData[4],0,7) < 9) {
			air_obj.windLevel(Util.getData(pData[4],0,7));
			air_obj.SmallAuto(0);
		}else {
			air_obj.SmallAuto(1);
		}


		if(air_obj.getWind_level()>0){
			air_obj.airPower(1);
		}else {
			air_obj.airPower(0);
		}

		if((pData[5]&0xFF) == 0xFE){
			air_obj.setLeftTemp( "LOW");
		}else if((pData[5]&0xFF) == 0xFF){
			air_obj.setLeftTemp( "HI");
		}else{
			float   temp=  (float) (Util.get1byteToShort(pData[5])*0.5f);
			air_obj.setLeftTemp( ""+temp+"℃");
		}

		if(isLowManualAir()||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Low_manual
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_22KADJAR_L_Manual
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L_Auto
		){
			if((pData[5]&0xFF) == 0xFE){
				air_obj.setRightTemp( "LOW");
			}else if((pData[5]&0xFF) == 0xFF){
				air_obj.setRightTemp( "HI");
			}else{
				float   temp=  (float) (Util.get1byteToShort(pData[5])*0.5f);
				air_obj.setRightTemp( ""+temp+"℃");
			}
		}else {
			if((pData[6]&0xFF) == 0xFE){
				air_obj.setRightTemp( "LOW");
			}else if((pData[6]&0xFF) == 0xFF){
				air_obj.setRightTemp( "HI");
			}else{
				float temp=(float) (Util.get1byteToShort(pData[6])*0.5f);
				air_obj.setRightTemp( ""+temp+"℃");
			}
		}

		if(Util.isPort()){
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>=0)
					&&CanApp.air_show) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else{
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>0)
					&&CanApp.air_show) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}
	}
	private String getTemperature(byte data){
		String tp = " ";
		if (data == 0x00) {
			tp = " ";
		} else if (data == (byte)0xFE) {
			tp = "LOW";
		} else if (data == (byte)0xFF) {
			tp = "HI";
		} else {
			if (data >= 32 && data <= 64) {
				tp = String.format("%.1f", data/2.0f)+"℃";
			}

		}
		return tp;
	}
	@Override
	public void handleSWCLongPress() {
//		super.handleSWCLongPress();
		mbSWCLongPress = true;
		switch (mCurrentSWCKeyCode) {
			case OpandoraKeyIndex.KEY_VOL_ADD:
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
				break;
			case OpandoraKeyIndex.KEY_VOL_DEC:
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
				break;
			case OpandoraKeyIndex.KEY_SEEK_UP:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,
						CallbackConstant.KeyStatus.KeyLongPress);
				break;
			case OpandoraKeyIndex.KEY_SEEK_DOWN:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
						CallbackConstant.KeyStatus.KeyLongPress);
				break;
			case OpandoraKeyIndex.KEY_SEEK_STEP_UP:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,
						CallbackConstant.KeyStatus.KeyLongPress);
				break;
			case OpandoraKeyIndex.KEY_SEEK_STEP_DOWN:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
						CallbackConstant.KeyStatus.KeyLongPress);
				break;
			case OpandoraKeyIndex.KEY_POWER:// Power键
				PerformSWCKey(OpandoraKeyIndex.KEY_POWER,
						CallbackConstant.KeyStatus.KeyLongPress);
				break;
			case OpandoraKeyIndex.KEY_CALL_ON:// 长按为挂电话
				PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
				break;
			case OpandoraKeyIndex.KEY_MODE:// 长按切源为进设置
				PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
				break;
			case OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE:
				PerformSWCKey(OpandoraKeyIndex.KEY_MODE);
				break;
			default:
				break;
		}

		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	public void centerCtrlPress(byte[] pData,int size) {

		switch (pData[2] & 0x8f) {
			case 0x01:
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_RETURN);
				break;
			case 0x04:
				if (Util.getData(pData[2], 7) == 1) {
					PerformSWCKey(OpandoraKeyIndex.KEY_NAV);
				} else {
					PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
				}
			case 0x03:
				PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
				break;
			case 0x05:
				PerformSWCKey(K_BACKLIGHT);
				break;
			case 0x06:
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
				break;
			case 0x07:
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_HOME);
				break;
			case 0x08:
				PerformSWCKey(OpandoraKeyIndex.KEY_NAV);
				break;
			case 0x00:
				PerformSWCKey(K_LEFT);
				break;
			case 0x02:
				PerformSWCKey(K_RIGHT);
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
			case 0x06: //实车测试过，无需修改 YHF
				if( AutoCanBusType.eCBT_Rasie_RENAULT_21_EXPERSS_LOGAN == CanApp.getCanBusType() ){
					if ( BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING ) {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					} else if( BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}else {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
					}
				}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_RUSSIA_UAZ){
					if( BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}else {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
					}
				}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_21_23_VESTA){
					mCurrentSWCKeyCode = K_BACKLIGHT;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				}
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09: //实车测试过，无需修改 YHF
				if( AutoCanBusType.eCBT_Rasie_RENAULT_21_EXPERSS_LOGAN == CanApp.getCanBusType() ){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				}else {
					if ( BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
							|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING ) {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					} else if( BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}
				}
				break;
			case 0x0A:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x08:
			case 0x0B:
			case 0x12:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x13:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_21_23_VESTA){
					if ( BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
							|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING ) {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					}else {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
						mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
					}
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x14:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_21_23_VESTA){
					if( BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}else {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
						mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
					}
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
				break;
			case 0x16:
				mCurrentSWCKeyCode = K_PLAY_PAUSE;
				break;
		}

	}

	@Override
	public void handleSWCRelease(int keycode) {
		mHandler.removeMessages(SWC_LONG_PRESS);
		Log.e(TAG, "handleSWCRelease");
		if (mCurrentSWCKeyCode == 0) {
			return;
		}
		if (!mbSWCLongPress) {
			PerformSWCKey(mCurrentSWCKeyCode);
		}
		mbSWCLongPress = false;


		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	private void ReadVersionInfo(byte[] pData, int size) {

		byte[] data = new byte[size];
		for (int i = 0; i < size - 2; i++) {
			data[i] = pData[i + 2];
		}
		String isoString = "";
		try {

			isoString = new String(data, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);

	}

	private void ReadCarInfo(byte[] pData, int size) {
		if (pData[2] == (byte)0xff && pData[3] == (byte)0xff) {
			mCanbusData.mAverageFuelConsumption = -1;
		}
		else {
			mCanbusData.mAverageFuelConsumption = Util.get2byteToInt(pData[2], pData[3])/10;
		}

		if (pData[4] == (byte)0xff && pData[5] == (byte)0xff) {
			mCanbusData.mAverageVelocity = -1;
		}
		else {
			mCanbusData.mAverageVelocity = Util.get2byteToInt(pData[4], pData[5])/10;
		}

		if (pData[6] == (byte)0xff && pData[7] == (byte)0xff && pData[8] == (byte)0x01) {
			mCanbusData.mRunningDistance = -1;
		}
		else {
			mCanbusData.mRunningDistance = Util.get3byteToInt((byte) (pData[8] & 0x01),pData[6], pData[7])/10;
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}
	int sos = -1;
	private void ReadSOSInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		// 非1G机器不支持
		if (sos == pData[2]) {
			return;
		}
		sos = pData[2];
		if (!ExtAudioMuxer.ExtAudioAvailable) {
			return;
		}

		int Mode=mCurMode;

		if(pData[2]==1) {  //request channel to aux

			if(Mode!=AppMode.FRONT_AUX)
			{
				setLastMode(Mode);
			}
			SaveFrontAvinType();
		}else {   //release aux to old mode
			changeMode();
		}
	}
	public void changeMode()
	{
//		if (mICBMManager != null) {  //LBW
//				Log.i(TAG, "request ----");
//				int modeNow=mCurMode;
//				Log.i(TAG, " current mode="+modeNow);
//				Log.i(TAG, "request last mode="+getLastMode());
//			  mICBMManager.request(getLastMode());
//
//		}
	}

	public  int getLastMode() {
		return lastMode;
	}

	public  void setLastMode(int lastMode) {
		this.lastMode = lastMode;
	}
	private void SaveFrontAvinType() {
		//当前模式 不为FRONT_AUX 的时候才请求。如果已经是FRONT_AUX 则不请求 FRONT_AUX。避免多次请求
		int modeNow=mCurMode;
//		if (mICBMManager != null&&modeNow!=AppMode.FRONT_AUX) {  //LBW
//				mICBMManager.request(AppMode.FRONT_AUX);
//		}
	}


	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Renault();
		}
		return mCanbusData;
	}

	private String strName = "";
	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
	                         int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
	                         String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
		sendMediaInfo();

		if(strName.equals(mTitle)){
			return;
		}
		strName = mTitle;
		if (mTitle != null) {
			if (mTitle.length() > 20) {
				mTitle = mTitle.substring(0, mTitle.length()) + "...";
			}
		}
		int length_title = 0;
		try {
			length_title = mTitle.getBytes("Unicode").length;

		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		byte[] title_arr = new byte[length_title + 3];
		for (int index = 0; index < title_arr.length; index++) {
			title_arr[index] = (byte) 0x00;
		}
		title_arr[0] = (byte) 0x70;
		title_arr[1] = (byte) (length_title + 1);
		title_arr[2] = 0x10;
		sendSrcCmdByCharSet(title_arr, mTitle, 3, "Unicode");
		title_arr = null;

		int len_atist = 0;
		if (mArtist != null) {
			if (mArtist.length() > 20) {
				mArtist = mArtist.substring(0, 19) + "...";
			}
		}
		try {
			len_atist = mArtist.getBytes("Unicode").length;

		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		byte[] mArtistArr = new byte[len_atist + 3];
		for (int index = 0; index < mArtistArr.length; index++) {
			mArtistArr[index] = (byte) 0x00;
		}
		mArtistArr[0] = (byte) 0x71;
		mArtistArr[1] = (byte) (len_atist + 1);
		mArtistArr[2] = 0x10;
		sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "Unicode");
		mArtistArr = null;
	}

	@Override
	public void TimeChangCallBack() {
		Time t = new Time();
		t.setToNow();
		if (mCurMinute != t.minute) {
			mCurMinute = t.minute;
			SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
		}
		if (t.second%3==0x00) {//car type
			byte[] data = new byte[5];
			data[0] = (byte) 0xee;
			data[1] = (byte) 0x03;
			data[2] = (byte) 0x10;
			//科雷傲，MEGANE
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_H
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_H
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_DACIA_DUSTER_H
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_18SM6_H
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_18QM6_H
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_20_24XM3_H
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_21_25ARKANA_EV_H
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE_HIGH) {
				data[3] = (byte) 0x02;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_mid
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_M
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_M
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_mid_AUTO
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_DACIA_DUSTER_M
			        || CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE_MID
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_17_18Koleos_mid3
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_18SM6_M
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_18QM6_M
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_20_24XM3_M
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_21_25ARKANA_EV_M
			) {
				data[3] = (byte) 0x01;
			} else if(isLowType()){
				data[3] = 0x00;
			} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_22KADJAR_M){
				data[3] = 0x12;
			} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_KADJAR_L
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_22KADJAR_L_Manual){
				data[3] = 0x10;
			} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_KADJAR_M){
				data[3] = 0x11;
			} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_KADJAR_H){
				data[3] = 0x13;
			}else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Low||CanApp.getCanBusType()==AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Low_Auto||
					CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Low_manual){
				data[3] = 0x20;
			}else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Mid){
				data[3] = 0x21;
			}else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_High){
				data[3] = 0x22;
			}

			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_mid_AUTO){
				data[4] = 0x01;
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_17_18Koleos_mid3){
				data[4] = 0x02;
			}

			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_21_EXPERSS_LOGAN
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_22_DUSTER
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_21_23_VESTA
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_15_cb_high
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_15_cb_mid_low
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_0916
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_Kadjar_LOW
			||CanApp.getCanBusType()==AutoCanBusType.eCBT_Raise_Smart_15_18Smart
			||CanApp.getCanBusType()==AutoCanBusType.eCBT_Raise_RENAULT_TK_CAPYUR
			||CanApp.getCanBusType()==AutoCanBusType.eCBT_Rasie_RENAULT_RUSSIA_UAZ
			||CanApp.getCanBusType()==AutoCanBusType.eCBT_Raise_RENAULT_14_22_Twingo
			){
			}else {
				sendCmdToCan(data, data.length);
			}

			if(itemVoice != null){
				if(itemVoice.getItemIndex() == 0){
					sendStringCmd("DD020000");
				}else if( itemVoice.getItemIndex() == 1 ){
					sendStringCmd("DD020001");
				}else if( itemVoice.getItemIndex() == 2 ){
					sendStringCmd("DD020100");
				}else if( itemVoice.getItemIndex() == 3 ){
					sendStringCmd("DD020101");
				}
			}
		}

		if( Util.isPort()){
			if(t.second%10== 0x00){
				sendStringCmd("90022100");
			}
		}

		sendTimeInfo();

	}
	@Override
	public void timeSet(Time time){
		sendTimeInfo();
	}
	Time time = null;
	int old_minute = -1;
	int old_hour=-1;
	private void sendTimeInfo() {
		ContentResolver cv = null;
		String strTimeFormat = null;
		cv = CanApp.GetInstance().getContentResolver();
		strTimeFormat = android.provider.Settings.System.getString(cv,
				android.provider.Settings.System.TIME_12_24);
		int timeFormat = 0;
		if (strTimeFormat != null && strTimeFormat.equals("24")) {
			timeFormat = 0x01;
		} else {
			timeFormat = 0x00;
		}

		time = new Time();
		time.setToNow();
		if (old_minute == time.minute&&old_hour==time.hour) {
			time = null;
			return;
		}

		byte[] srcCmd = new byte[5];
		srcCmd[0] = (byte) 0xC8;
		srcCmd[1] = (byte) 0x04;
		srcCmd[2] = (byte) time.minute;
		srcCmd[3] = (byte) time.hour;
		srcCmd[4] = (byte) timeFormat;
		old_minute = time.minute;
		old_hour=time.hour;
		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd = null;
		time = null;
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		switch (wParam) {
			case canBusAir_Set:
				byte[] pData = new byte[4];
				pData[0] = (byte) 0xA8;
				pData[1] = (byte) 0x02;

				pData[2] = (byte)lParamH; // // 0-23
				pData[3] = (byte)lParamL; //
				sendCmdToCan(pData, pData.length);
				break;
		}
		return super.SendData(wParam, lParamH, lParamL);

	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		/*byte[] pData = new byte[3];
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
		sendCmdToCan(pData, pData.length);*/
	}

	@Override
	public void RequestData() {
		sendStringCmd("810101"); //connect cmd

		sendStringCmd("83020001");

		byte[] pData = new byte[4];
		pData[0] = (byte) 0x90;
		pData[1] = 0x02;
		pData[2] = 0x21;
		pData[3] = 0x0;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x28;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x61;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x71;
		sendCmdToCan(pData, pData.length);
		pData[2] = (byte) 0x81;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x7f;
		sendCmdToCan(pData, pData.length);

	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	/**
	 * @author yinzhi for just send mediaTitle
	 * */
	private void sendMediaInfo() {

		byte[] sendData = new byte[10];

		sendData[0] = (byte) 0xC0;
		sendData[1] = (byte) 0x08;
		sendData[2] = 0x08;
		sendData[4] = (byte) (MediaInfo.MediaInfo_TotalNum & 0xFF);
		sendData[3] = (byte) ((MediaInfo.MediaInfo_TotalNum >> 8) & 0xFF);
		sendData[6] = (byte) (MediaInfo.mCurrentIndex & 0xFF);
		sendData[5] = (byte) ((MediaInfo.mCurrentIndex >> 8) & 0xFF);

		int second = MediaInfo.MediaInfo_CurPos % 60;
		int minute = MediaInfo.MediaInfo_CurPos / 60;
		int hour = MediaInfo.MediaInfo_CurPos / 3600;

		sendData[7] = (byte) hour;
		sendData[8] = (byte) minute;
		sendData[9] = (byte) second;

		if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
			sendCmdToCan(sendData, sendData.length);
		}
	}

	private void sendA2dpInfo() {

		byte[] sendData = new byte[10];

		sendData[0] = (byte) 0xC0;
		sendData[1] = (byte) 0x08;
		sendData[2] = 0x0b;
		sendData[4] = (byte) 0xFF;
		sendData[3] = (byte) 0xFF;
		sendData[6] = (byte) 0xFF;
		sendData[5] = (byte) 0xFF;

		sendData[7] = (byte) 0xFF;
		sendData[8] = (byte) 0xFF;
		sendData[9] = (byte) 0xFF;

		if (mCurSource == AppMode.BTA2DP) {
			sendCmdToCan(sendData, sendData.length);
		}
	}

	@Override
	public void BtInfo(int type) {
		super.BtInfo(type);
		byte[] pData = new byte[50];
		pData[0] = (byte) 0xC0;
		pData[2] = 0x05;
		Log.e(TAG, "btStatus :" + BTinfo2.bt_status + "  type:" + type);
		if (type == 4 || type == 6) {
			switch (BTinfo2.bt_status) {
				case BTinfo2.CALL_STATE_FREE: {
					pData[1] = 3;
					pData[2] = 0x05;
					pData[3] = 0x00;
					pData[4] = 0x01;
					sendCmdToCan(pData, 5);
				}
				break;
				case BTinfo2.CALL_STATE_DIALING: {
					pData[1] = (byte) (BTinfo.mBTCALLNumber.length() + 3);
					pData[2] = 0x05;
					pData[3] = 0x03;
					pData[4] = 0x01;
					for (int i = 0; i < BTinfo.mBTCALLNumber.length(); i++) {
						pData[i + 5] = (byte) BTinfo.mBTCALLNumber.charAt(i);
					}
					sendCmdToCan(pData, BTinfo.mBTCALLNumber.length() + 5);
				}
				break;
				case BTinfo2.CALL_STATE_INCALL: {
					pData[1] = (byte) (BTinfo.mBTCALLNumber.length() + 3);
					pData[2] = 0x05;
					pData[3] = 0x02;
					pData[4] = 0x01;
					for (int i = 0; i < BTinfo.mBTCALLNumber.length(); i++) {
						pData[i + 5] = (byte) BTinfo.mBTCALLNumber.charAt(i);
					}
					sendCmdToCan(pData, BTinfo.mBTCALLNumber.length() + 5);
				}
				break;
				case BTinfo2.CALL_STATE_RINGING: {
					pData[1] = (byte) (BTinfo.mBTCALLNumber.length() + 3);
					pData[2] = 0x05;
					pData[3] = 0x01;
					pData[4] = 0x01;
					for (int i = 0; i < BTinfo.mBTCALLNumber.length(); i++) {
						pData[i + 5] = (byte) BTinfo.mBTCALLNumber.charAt(i);
					}
					sendCmdToCan(pData, BTinfo.mBTCALLNumber.length() + 5);
				}
				break;
			}

		}

	}

	private int mCurSource = 0;

	@Override
	public void ModeChangCallBack(int arg0, String arg1) {
		mCurSource = arg0;
		byte[] pData = new byte[15];
		pData[0] = (byte) 0xC0;
		pData[1] = (byte) 0x01;
		pData[2] = 0x00;
		switch (arg0) {
			case AppMode.TUNER:
				RadioInfo();
				return;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				pData[2] = 0x08;
				sendCmdToCan(pData, 3);
				sendMediaInfo();
				return;
			case AppMode.TV:
			case AppMode.NAVI:
			case AppMode.IPOD:
			case AppMode.AUX:
				pData[2] = 0x07;
				if(AutoCanBusType.eCBT_Rasie_RENAULT_0916 == CanApp.getCanBusType()
						|| AutoCanBusType.eCBT_Rasie_RENAULT_21_EXPERSS_LOGAN == CanApp.getCanBusType()
						|| AutoCanBusType.eCBT_Rasie_RENAULT_22_DUSTER == CanApp.getCanBusType()) {
					sendStringCmd("8B0101");
				}
				sendCmdToCan(pData, 3);
				break;
			case AppMode.BTA2DP:
				sendA2dpInfo();
				return;
			default:
				pData[0] = (byte) 0xC0;
				pData[1] = (byte) 0x01;
				pData[2] = 0x00;
				sendCmdToCan(pData, 3);
		}
	}


	@Override
	public void sendStringCmd(String str){
		byte [] cmdArr=null;
		cmdArr= ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr,cmdArr.length);
		cmdArr=null;
	}

	@Override
	public boolean RadioInfo() {
		// // TODO Auto-generated method stub

		byte[] pData = new byte[7];
		if (RadioInfoData.RadioInfo_band == 0) {
			pData[3] = 0x01;

		} else if (RadioInfoData.RadioInfo_band == 1) {
			pData[3] = 0x02;

		} else if (RadioInfoData.RadioInfo_band == 2) {
			pData[3] = 0x03;

		} else if (RadioInfoData.RadioInfo_band == 3) {
			pData[3] = 0x10;

		} else if (RadioInfoData.RadioInfo_band == 4) {
			pData[3] = 0x11;

		}
		pData[0] = (byte) 0xC0;
		pData[1] = (byte) 0x05;
		pData[2] = 0x01;
		pData[4] = (byte) (RadioInfoData.RadioInfo_Freq & 0xFF);
		pData[5] = (byte) ((RadioInfoData.RadioInfo_Freq >> 8) & 0xFF);
		pData[6] = (byte) RadioInfoData.RadioInfo_FreqNum;

		if (mCurSource == AppMode.TUNER) {
			Log.e(TAG, "send data success");
			sendCmdToCan(pData, pData.length);
		}


		byte[] radioArr = new byte[35];
		radioArr[0] = (byte) 0x70;
		radioArr[1] = 0x21;

		int value = 0;
		// fm
		if (RadioInfoData.RadioInfo_band < 3) {
			radioArr[2] = 0x01;
			value = RadioInfoData.RadioInfo_Freq / 10;
			radioArr[33] = (byte) (value >> 8 & 0xff);
			radioArr[34] = (byte) (value & 0xff);
		} else { //am
			radioArr[2] = 0x02;
			value = RadioInfoData.RadioInfo_Freq;
			radioArr[33] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
			radioArr[34] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
		}
		float freqValue = 0.0f;
		String strFA = RadioInfoData.RadioInfo_band < 3 ? "FM" : "AM";
		String unit = RadioInfoData.RadioInfo_band < 3 ? "MHz" : "KHz";
		if( RadioInfoData.RadioInfo_band < 3){
			freqValue = value * 0.1f;
		}else {
			freqValue = value ;
		}
		String str = strFA + " " + RadioInfoData.RadioInfo_FreqNum + " " + freqValue + " " + unit;
		try {
			byte[] temArray;
			int len = str.getBytes("UnicodeBigUnmarked").length;
			if (len > 0 && len < 30) {
				temArray = new byte[len];
				try {
					temArray = str.getBytes("UnicodeBigUnmarked");
				} catch (UnsupportedEncodingException e) {
					// // TODO Auto-generated catch block
					e.printStackTrace();
				}
				System.arraycopy(temArray, 0, radioArr, 3, len);
			}
		} catch (Exception e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}

		Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

		//sendCmdToCan(radioArr, radioArr.length);
		radioArr = null;

		return false;
	}

	//驾驶辅助系统  雷达静音
	ISettingItem item_Drive_radar_mute = null;
	// 主动制动
	ISettingItem  item_Drive_Active_braking = null;
	// 智能泊车辅助系统默认设置
	ISettingItem  item_Drive_Intelligent_Parking_Assistance_System = null;
	// 盲区提醒(驾驶辅助系统)
	ISettingItem  item_Drive_Blind_Area_Reminder = null;
	// 侧方停车辅助
	ISettingItem  item_Drive_Lateral_parking_assistance = null;
	// 前方停车辅助
	ISettingItem  item_Drive_Front_parking_assist = null;
	// 后方停车辅助
	ISettingItem  item_Drive_Rear_parking_assist = null;
	// 车道偏离警告
	ISettingItem  item_Drive_ldw = null;
	// 车道偏离警告音量
	ISettingItem  item_Drive_LaneDepartureWarningVolume = null;
	// 车道偏离灵敏度
	ISettingItem  item_Drive_LaneDepartureSensitivity = null;
	// 自动远光灯
	ISettingItem  item_Drive_AutomaticHighBeams = null;
	// 疲劳警告
	ISettingItem  item_Drive_FatigueWarning = null;
	//全感官智能驾驶系统
	ISettingItem item_Drive_AllSenseIntelligentSystem = null;
	//速度报警
	ISettingItem item_Drive_SpeedAlarm = null;
	//远距预警
	ISettingItem item_Drive_EarlyWarnningDistance = null;
	//交通标志识别
	ISettingItem itemTrafficSign = null;
	//车道偏离警告模式
	ISettingItem itemLdw = null;
	//my safety
	ISettingItem item_my_safety=null;
	//超速声音警告
	ISettingItem item_speed_warning_sound=null;
	//极限变化声音
	ISettingItem item_extreme_Change_Sound=null;
	//避免车道交叉口
	ISettingItem item_avoid_lane_intersections=null;
	//虚实干预
	ISettingItem item_virtual_real_intervention=null;
	//牵引控制
	ISettingItem item_traction_control=null;
	//主动制动预警预期
	ISettingItem item_Exp_proactive_braking_warning=null;
	//系统-速度单位
	ISettingItem item_speed_unit=new SettingItem();
	//车道偏离振动强度
	ISettingItem item_Lane_dep_vib_intensity=new SettingItem();
	//后方横向来车报警
	ISettingItem item_rear_incoming_vehicle_alarm=new SettingItem();
	//自动空气循环
	ISettingItem itemAutoAQS = null;

	ArrayList<ISettingItem> oDriveList = null;
	IMenuItem oDrivemenu = null;

	ArrayList<ISettingItem> AtmosphereLampList = null;
	IMenuItem AtmosphereLampmenu = null;
	private void initAtmosphereLampSet(){
		if (AtmosphereLampList == null) {
			AtmosphereLampList = new ArrayList<ISettingItem>();
		}
		// 氛围灯

		if (item_user_AtmosphereLamp == null) {
			item_user_AtmosphereLamp = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83021500", "83021501" } };
			item_user_AtmosphereLamp.setItemDialogObject(nobject);
			item_user_AtmosphereLamp.setItemTitleRid(R.string.AtmosphereLamp);
			item_user_AtmosphereLamp.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		AtmosphereLampList = addToSettingItem(AtmosphereLampList, item_user_AtmosphereLamp);
		// 前部区域
		if (item_user_FrontArea == null) {
			item_user_FrontArea = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83021600", "83021601" } };
			item_user_FrontArea.setItemDialogObject(nobject);
			item_user_FrontArea.setItemTitleRid(R.string.FrontArea);
			item_user_FrontArea.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		AtmosphereLampList = addToSettingItem(AtmosphereLampList, item_user_FrontArea);
		// 后部区域
		if (item_user_PosteriorRegion == null) {
			item_user_PosteriorRegion = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83021700", "83021701" } };
			item_user_PosteriorRegion.setItemDialogObject(nobject);
			item_user_PosteriorRegion.setItemTitleRid(R.string.PosteriorRegion);
			item_user_PosteriorRegion.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		AtmosphereLampList = addToSettingItem(AtmosphereLampList, item_user_PosteriorRegion);
		// 氛围灯颜色
		if (item_user_AmbientLightColor == null) {
			item_user_AmbientLightColor = new SettingItem();
			Object[][] nobject = {{R.string.changan_white, R.string.green,
					R.string.red, R.string.blue,
					R.string.Violet, R.string.orange,
					R.string.raise_hd_color_turquoise, R.string.yellow},
					{"83021800", "83021801", "83021802",
							"83021803", "83021804", "83021805",
							"83021806", "83021807"}};
			item_user_AmbientLightColor.setItemDialogObject(nobject);
			item_user_AmbientLightColor.setItemIndex(2);
			item_user_AmbientLightColor.setItemTitleRid(R.string.AmbientLightColor);
			item_user_AmbientLightColor.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}else{
		}

		AtmosphereLampList = addToSettingItem(AtmosphereLampList, item_user_AmbientLightColor);
		// 氛围灯强度
		if (item_user_AmbientLightIntensity == null) {
			item_user_AmbientLightIntensity = new SettingItem();
			Object[][] nobject = { { R.string.space },
					{ "830219" } };
			item_user_AmbientLightIntensity.setItemDialogObject(nobject);
			item_user_AmbientLightIntensity.setItemTitleRid(R.string.AmbientLightIntensity);
			item_user_AmbientLightIntensity.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_user_AmbientLightIntensity.setItemIndexMax(100);
			item_user_AmbientLightIntensity.setItemIndexMin(0);
			item_user_AmbientLightIntensity.setItemIndexSetup(5);
		}

		AtmosphereLampList = addToSettingItem(AtmosphereLampList, item_user_AmbientLightIntensity);
		//氛围灯_仪表盘区域
		if (item_user_AmbientLightPanelArea == null) {
			item_user_AmbientLightPanelArea = new SettingItem();
			Object[][] nobject = { { R.string.hw_gm_close, R.string.hw_gm_open,},
					{ "83022100", "83022101",} };
			item_user_AmbientLightPanelArea.setItemDialogObject(nobject);
			item_user_AmbientLightPanelArea.setItemTitleRid(R.string.panel_area);
			item_user_AmbientLightPanelArea.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		AtmosphereLampList = addToSettingItem(AtmosphereLampList, item_user_AmbientLightPanelArea);
		//

		if (AtmosphereLampmenu == null) {
			AtmosphereLampmenu = new MenuItem();
		}
		AtmosphereLampmenu.setMenuTitle(getStr(R.string.AtmosphereLamp));
		AtmosphereLampmenu.setSettingItem(AtmosphereLampList);

		allMenu = addToMenu(allMenu, AtmosphereLampmenu);

	}

	private void ReadAtmosphereLampSet(byte[] data, int size) {

		item_user_AtmosphereLamp.setItemIndex(Util.getData(data[9], 5));

		item_user_FrontArea.setItemIndex(Util.getData(data[9], 4));

		item_user_PosteriorRegion.setItemIndex(Util.getData(data[9], 3));

			int value = Util.getData(data[9], 0,2);
			item_user_AmbientLightColor.setItemIndex(value);

		item_user_AmbientLightIntensity.setItemIndex(data[10]);

		item_user_AmbientLightPanelArea.setItemIndex(Util.getData(data[9],7));
	}

	ArrayList<ISettingItem> oObstacleDetectionList = null;
	IMenuItem oObstacleDetectionmenu = null;
	private void initObstacleDetectionSet(){
		// 前方停车辅助
		if (item_Drive_Front_parking_assist == null) {
			item_Drive_Front_parking_assist = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83020100", "83020101" } };
			item_Drive_Front_parking_assist.setItemDialogObject(nobject);
			item_Drive_Front_parking_assist.setItemTitleRid(R.string.Front_parking_assist);
			item_Drive_Front_parking_assist.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}


		if (oObstacleDetectionList == null) {
			oObstacleDetectionList = new ArrayList<ISettingItem>();
		}

		oObstacleDetectionList = addToSettingItem(oObstacleDetectionList, item_Drive_Front_parking_assist);
		// 后方停车辅助
		if (item_Drive_Rear_parking_assist == null) {
			item_Drive_Rear_parking_assist = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83020200", "83020201" } };
			item_Drive_Rear_parking_assist.setItemDialogObject(nobject);
			item_Drive_Rear_parking_assist.setItemTitleRid(R.string.Rear_parking_assist);
			item_Drive_Rear_parking_assist.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		oObstacleDetectionList = addToSettingItem(oObstacleDetectionList, item_Drive_Rear_parking_assist);

		// 侧方停车辅助
		if (item_Drive_Lateral_parking_assistance == null) {
			item_Drive_Lateral_parking_assistance = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83021200", "83021201" } };
			item_Drive_Lateral_parking_assistance.setItemDialogObject(nobject);
			item_Drive_Lateral_parking_assistance.setItemTitleRid(R.string.Lateral_parking_assistance);
			item_Drive_Lateral_parking_assistance.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		oObstacleDetectionList = addToSettingItem(oObstacleDetectionList, item_Drive_Lateral_parking_assistance);

		if (oObstacleDetectionmenu == null) {
			oObstacleDetectionmenu = new MenuItem();
		}
		oObstacleDetectionmenu.setMenuTitle(getStr(R.string.ObstacleDetection));
		oObstacleDetectionmenu.setSettingItem(oObstacleDetectionList);
		allMenu = addToMenu(allMenu, oObstacleDetectionmenu);
	}

	private void ReadObstacleDetectionSet(byte[] data, int size) {

		item_Drive_Front_parking_assist.setItemIndex(Util.getData(data[2], 1));

		item_Drive_Rear_parking_assist.setItemIndex(Util.getData(data[2], 0));

		oObstacleDetectionList = addToSettingItem(oObstacleDetectionList, item_Drive_Rear_parking_assist);

		item_Drive_Lateral_parking_assistance.setItemIndex(Util.getData(data[2], 2));

	}

	private void initDriveSet(){
		//驾驶辅助系统  雷达静音
		if (item_Drive_radar_mute == null) {
			item_Drive_radar_mute = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83022000", "83022001" } };
			item_Drive_radar_mute.setItemDialogObject(nobject);
			item_Drive_radar_mute.setItemTitleRid(R.string.radar_mute);
			item_Drive_radar_mute.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		if (oDriveList == null) {
			oDriveList = new ArrayList<ISettingItem>();
		}
		oDriveList = addToSettingItem(oDriveList, item_Drive_radar_mute);

		// 主动制动
		if (item_Drive_Active_braking == null) {
			item_Drive_Active_braking = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83021d00", "83021d01" } };
			item_Drive_Active_braking.setItemDialogObject(nobject);
			item_Drive_Active_braking.setItemTitleRid(R.string.Active_braking);
			item_Drive_Active_braking.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}


		oDriveList = addToSettingItem(oDriveList, item_Drive_Active_braking);

		// 智能泊车辅助系统默认设置
		if (item_Drive_Intelligent_Parking_Assistance_System == null) {
			item_Drive_Intelligent_Parking_Assistance_System = new SettingItem();
			Object[][] nobject = { {R.string.HWN_Invailue, R.string.Side_parking, R.string.Right_angle_parking, R.string.Oblique_parking },
					{ "0","83021301", "83021302" , "83021303"} };
			item_Drive_Intelligent_Parking_Assistance_System.setItemDialogObject(nobject);
			item_Drive_Intelligent_Parking_Assistance_System.setItemTitleRid(R.string.Intelligent_Parking_Assistance_System);
			item_Drive_Intelligent_Parking_Assistance_System.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		oDriveList = addToSettingItem(oDriveList, item_Drive_Intelligent_Parking_Assistance_System);
		// 盲区提醒(驾驶辅助系统)
		if (item_Drive_Blind_Area_Reminder == null) {
			item_Drive_Blind_Area_Reminder = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83021100", "83021101" } };
			item_Drive_Blind_Area_Reminder.setItemDialogObject(nobject);
			item_Drive_Blind_Area_Reminder.setItemTitleRid(R.string.Blind_Area_Reminder);
			item_Drive_Blind_Area_Reminder.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		oDriveList = addToSettingItem(oDriveList, item_Drive_Blind_Area_Reminder);
			// 车道偏离警告
			if (item_Drive_ldw == null) {
				item_Drive_ldw = new SettingItem();
				Object[][] nobject = { { R.string.close, R.string.open },
						{ "83021A00", "83021A01" } };
				item_Drive_ldw.setItemDialogObject(nobject);
				item_Drive_ldw.setItemTitleRid(R.string.ldw);
				item_Drive_ldw.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}

			oDriveList = addToSettingItem(oDriveList, item_Drive_ldw);

			// 车道偏离警告音量
			if (item_Drive_LaneDepartureWarningVolume == null) {
				item_Drive_LaneDepartureWarningVolume = new SettingItem();
				Object[][] nobject = { { R.string.space },
						{ "83021B"} };
				item_Drive_LaneDepartureWarningVolume.setItemDialogObject(nobject);
				item_Drive_LaneDepartureWarningVolume.setItemTitleRid(R.string.LaneDepartureWarningVolume);
				item_Drive_LaneDepartureWarningVolume.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
				item_Drive_LaneDepartureWarningVolume.setItemIndexMax(5);
				item_Drive_LaneDepartureWarningVolume.setItemIndexMin(1);
				item_Drive_LaneDepartureWarningVolume.setItemIndexSetup(1);
			}


			oDriveList = addToSettingItem(oDriveList, item_Drive_LaneDepartureWarningVolume);
			// 车道偏离灵敏度
			if (item_Drive_LaneDepartureSensitivity == null) {
				item_Drive_LaneDepartureSensitivity = new SettingItem();
				Object[][] nobject = { { R.string.High, R.string.Middle,R.string.Low },
						{ "83021C01", "83021C02" , "83021C03" } };
				item_Drive_LaneDepartureSensitivity.setItemDialogObject(nobject);
				item_Drive_LaneDepartureSensitivity.setItemTitleRid(R.string.LaneDepartureSensitivity);
				item_Drive_LaneDepartureSensitivity.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}


			oDriveList = addToSettingItem(oDriveList, item_Drive_LaneDepartureSensitivity);

			// 自动远光灯
			if (item_Drive_AutomaticHighBeams == null) {
				item_Drive_AutomaticHighBeams = new SettingItem();
				Object[][] nobject = { { R.string.close, R.string.open },
						{ "83021E00", "83021E01" } };
				item_Drive_AutomaticHighBeams.setItemDialogObject(nobject);
				item_Drive_AutomaticHighBeams.setItemTitleRid(R.string.AutomaticHighBeams);
				item_Drive_AutomaticHighBeams.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}


			oDriveList = addToSettingItem(oDriveList, item_Drive_AutomaticHighBeams);

			// 疲劳警告
			if (item_Drive_FatigueWarning == null) {
				item_Drive_FatigueWarning = new SettingItem();
				Object[][] nobject = { { R.string.close, R.string.open },
						{ "83021F00", "83021F01" } };
				item_Drive_FatigueWarning.setItemDialogObject(nobject);
				item_Drive_FatigueWarning.setItemTitleRid(R.string.FatigueWarning);
				item_Drive_FatigueWarning.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}


			oDriveList = addToSettingItem(oDriveList, item_Drive_FatigueWarning);

			// 全感官智能驾驶系统
			if (item_Drive_AllSenseIntelligentSystem == null) {
				item_Drive_AllSenseIntelligentSystem = new SettingItem();
				Object[][] nobject = {
						{ R.string.Renault_Eco, R.string.Perso, R.string.Renault_Sport, R.string.Renault_Comfort_, R.string.Renault_Neutral },
						{ "83022201", "83022202", "83022203", "83022204", "83022205" } };
				item_Drive_AllSenseIntelligentSystem.setItemDialogObject(nobject);
				item_Drive_AllSenseIntelligentSystem.setItemTitleRid(R.string.all_sense_intelligence_driving_system);
				item_Drive_AllSenseIntelligentSystem.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}

			oDriveList = addToSettingItem(oDriveList, item_Drive_AllSenseIntelligentSystem);

			// 速度报警
			if (item_Drive_SpeedAlarm == null) {
				item_Drive_SpeedAlarm = new SettingItem();
				Object[][] nobject = { { R.string.close, R.string.open },
						{ "83022300", "83022301" } };
				item_Drive_SpeedAlarm.setItemDialogObject(nobject);
				item_Drive_SpeedAlarm.setItemTitleRid(R.string.speed_alarm);
				item_Drive_SpeedAlarm.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}

			oDriveList = addToSettingItem(oDriveList, item_Drive_SpeedAlarm);

			// 远距预警
			if (item_Drive_EarlyWarnningDistance == null) {
				item_Drive_EarlyWarnningDistance = new SettingItem();
				Object[][] nobject = { { R.string.close, R.string.open },
						{ "83022400", "83022401" } };
				item_Drive_EarlyWarnningDistance.setItemDialogObject(nobject);
				item_Drive_EarlyWarnningDistance.setItemTitleRid(R.string.early_warning_distance);
				item_Drive_EarlyWarnningDistance.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}

			oDriveList = addToSettingItem(oDriveList, item_Drive_EarlyWarnningDistance);


			if(itemTrafficSign == null){
				itemTrafficSign = new SettingItem();
				Object[][] nobject = { { R.string.close, R.string.open},
						{ "83023000","83023001" } };
				itemTrafficSign.setItemDialogObject(nobject);
				itemTrafficSign.setItemTitleRid(R.string.traffic_sign_assist);
				itemTrafficSign.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}

			oDriveList = addToSettingItem(oDriveList, itemTrafficSign);

			if (item_my_safety==null){
				item_my_safety=new SettingItem();
				String[][] str_my_safety={
						{getStr(R.string.Perso),getStr(R.string.str_all_on)},
						{"83023300","83023301"}
				};
				item_my_safety.setItemDialogStr(str_my_safety);
				item_my_safety.setItemTitle(getStr(R.string.str_my_safety));
				item_my_safety.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

			}

			oDriveList = addToSettingItem(oDriveList, item_my_safety);

			if (item_speed_warning_sound==null){
				item_speed_warning_sound=new SettingItem();
				String[][] str_speed_warn={
						{getStr(R.string.close),getStr( R.string.open)},
						{"83023400","83023401"}
				};
				item_speed_warning_sound.setItemDialogStr(str_speed_warn);
				item_speed_warning_sound.setItemTitle(getStr(R.string.str_speed_warn_sound));
				item_speed_warning_sound.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}


			oDriveList = addToSettingItem(oDriveList, item_speed_warning_sound);

			if (item_extreme_Change_Sound==null){
				item_extreme_Change_Sound=new SettingItem();
				String[][] str_ext_change_sound={
						{getStr(R.string.close),getStr( R.string.open)}
						,{"83023500","83023501"}
				};
				item_extreme_Change_Sound.setItemDialogStr(str_ext_change_sound);
				item_extreme_Change_Sound.setItemTitle(getStr(R.string.str_ext_change_sound));
				item_extreme_Change_Sound.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}

			oDriveList = addToSettingItem(oDriveList, item_extreme_Change_Sound);
			if (item_avoid_lane_intersections==null){
				item_avoid_lane_intersections=new SettingItem();
				String[][] str_avoid_lane_intersections={
						{getStr(R.string.close),getStr( R.string.open)}
						,{"83023600","83023601"}
				};
				item_avoid_lane_intersections.setItemDialogStr(str_avoid_lane_intersections);
				item_avoid_lane_intersections.setItemTitle(getStr(R.string.str_avoid_lane_intersections));
				item_avoid_lane_intersections.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}


			oDriveList = addToSettingItem(oDriveList, item_avoid_lane_intersections);

			if (item_virtual_real_intervention==null){
				item_virtual_real_intervention=new SettingItem();
				String[][] str_virtual_real={
						{getStr(R.string.close),getStr( R.string.open)}
						,{"83023700","83023701"}
				};
				item_virtual_real_intervention.setItemTitle(getStr(R.string.str_virtual_real_intervention));
				item_virtual_real_intervention.setItemDialogStr(str_virtual_real);
				item_virtual_real_intervention.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}


			oDriveList = addToSettingItem(oDriveList, item_virtual_real_intervention);

			if (item_traction_control==null){
				item_traction_control=new SettingItem();
				String[][] str_tract_ctrl={
						{getStr(R.string.close),getStr( R.string.open)}
						,{"83023800","83023801"}
				};
				item_traction_control.setItemTitle(getStr(R.string.str_traction_control));
				item_traction_control.setItemDialogStr(str_tract_ctrl);
				item_traction_control.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}

			oDriveList = addToSettingItem(oDriveList, item_traction_control);
			if (item_Exp_proactive_braking_warning==null){
				item_Exp_proactive_braking_warning=new SettingItem();
				String[][] str_EPBW={
						{getStr(R.string.JeepEarly),getStr( R.string.Standard),getStr(R.string.late)}
						,{"83023901","83023902","83023903"}
				};
				item_Exp_proactive_braking_warning.setItemDialogStr(str_EPBW);
				item_Exp_proactive_braking_warning.setItemTitle(getStr(R.string.str_exp_proactive_brake_warn));
				item_Exp_proactive_braking_warning.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}


			oDriveList = addToSettingItem(oDriveList, item_Exp_proactive_braking_warning);

			item_speed_unit.setItemTitle(getStr(R.string.bnr_jp_speed_unit));
			String[][] str_speed_unit={
					{getStr(R.string.KmH),getStr(R.string.mph)}	,
					{"83023A00","83023A01"}
			};
			item_speed_unit.setItemDialogStr(str_speed_unit);
			item_speed_unit.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

			oDriveList = addToSettingItem(oDriveList, item_speed_unit);
			item_Lane_dep_vib_intensity.setItemTitle(getStr(R.string.str_lane_depar_vib_intensity));
			String[][] str_lane_intensity={
					{getStr(R.string.Low),getStr(R.string.Middle),getStr(R.string.High)}	,
					{"83023B00","83023B01","83023B02"}
			};
			item_Lane_dep_vib_intensity.setItemDialogStr(str_lane_intensity);
			item_Lane_dep_vib_intensity.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

			oDriveList = addToSettingItem(oDriveList, item_Lane_dep_vib_intensity);

			item_rear_incoming_vehicle_alarm.setItemTitle(getStr(R.string.str_rear_incoming_vehicle_alarm));
			String[][] str_rear_veh_alarm={
					{getStr(R.string.close),getStr( R.string.open)}
					,{"83023C00","83023C01"}
			};
			item_rear_incoming_vehicle_alarm.setItemDialogStr(str_rear_veh_alarm);
			item_rear_incoming_vehicle_alarm.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

			oDriveList = addToSettingItem(oDriveList, item_rear_incoming_vehicle_alarm);

		if (oDrivemenu == null) {
			oDrivemenu = new MenuItem();
		}
		oDrivemenu.setMenuTitle(getStr(R.string.DriveSys));
		oDrivemenu.setSettingItem(oDriveList);
		allMenu = addToMenu(allMenu, oDrivemenu);
	}
	private void ReadDriveSet(byte[] data, int size) {

		//驾驶辅助系统  雷达静音

		item_Drive_radar_mute.setItemIndex(Util.getData(data[2], 7));
		item_Drive_radar_mute.setVisible(true);


		item_Drive_Active_braking.setItemIndex(Util.getData(data[2], 6));

		item_Drive_Intelligent_Parking_Assistance_System.setItemIndex(Util.getData(data[2], 4,5));

		item_Drive_Blind_Area_Reminder.setItemIndex(Util.getData(data[2], 3));


			item_Drive_ldw.setItemIndex(Util.getData(data[11], 7));

				item_Drive_LaneDepartureWarningVolume.setItemIndexMax(5);
				item_Drive_LaneDepartureWarningVolume.setItemIndexMin(1);
				item_Drive_LaneDepartureWarningVolume.setItemIndexSetup(1);

			item_Drive_LaneDepartureWarningVolume.setItemIndex(Util.getData(data[11], 4,6));

			int value = Util.getData(data[11], 2,3);
			if(value > 0){
				value--;
			}
			item_Drive_LaneDepartureSensitivity.setItemIndex(value);
			item_Drive_AutomaticHighBeams.setItemIndex(Util.getData(data[11], 1));

			item_Drive_FatigueWarning.setItemIndex(Util.getData(data[11], 0));

			item_Drive_AllSenseIntelligentSystem.setItemIndex(Util.getData(data[3], 5, 7)>0?
					(Util.getData(data[3], 5, 7)-1):0);

			item_Drive_SpeedAlarm.setItemIndex(Util.getData(data[3],4));

			item_Drive_EarlyWarnningDistance.setItemIndex(Util.getData(data[4], 3));
	}

	//空气质量清新循环
	ISettingItem item_user_Air_quality_refreshing_cycle = null;
	// 汽车启动时自动开启
	ISettingItem item_user_Auto_start_when_car_starts = null;
	// 离子发生器
	ISettingItem item_user_Ion_generator = null;
	// 环保指示器
	ISettingItem item_user_EnvironmentalIndicator = null;
	// 倒车时后雨刷开启
	ISettingItem item_user_BackWipersOpenWhenReversing = null;
	// 自动座舱灯
	ISettingItem item_user_AutomaticCockpitLights = null;
	// 外部欢迎灯
	ISettingItem item_user_ExternalWelcomeLamp = null;
	// 驾驶时车门自动上锁
	ISettingItem item_user_DoorLockAutomaticallyWhileDriving = null;
	// 提示器音量
	ISettingItem item_user_PromptingVolume = null;
	//发送Aux切源
	ISettingItem item_user_aux_switch = null;
	// 智能钥匙系统
	ISettingItem item_user_SmartKeySystem = null;
	// 自动重新上锁
	ISettingItem item_user_AutoRelock = null;
	// 免钥匙功能
	ISettingItem item_user_HandsFreeKeyFunction = null;
	// 靠近解锁离开锁定
	ISettingItem item_user_UnlockingWalkAwayLocking = null;
	// 静默模式
	ISettingItem item_user_SilentMode = null;
	// 前/后滴液擦拭
	ISettingItem item_user_FrontRearLastDripWipe = null;
	// 自动前雨刮
	ISettingItem item_user_AutomaticFrontWiper = null;
	// 后视镜自动折叠
	ISettingItem item_user_AutomaticMirrorsUnfolding = null;
	// 离开关门提示音
	ISettingItem item_walk_away_closing_sound = null;
	// climate
	ISettingItem item_climate = null;
	//Steering
	ISettingItem item_steering = null;
	//靠近解锁
	ISettingItem item_approach_unlocking = null;

	// 氛围灯
	ISettingItem item_user_AtmosphereLamp = null;
	// 前部区域
	ISettingItem item_user_FrontArea = null;
	// 后部区域
	ISettingItem item_user_PosteriorRegion = null;
	// 氛围灯颜色
	ISettingItem item_user_AmbientLightColor = null;
	// 氛围灯强度
	ISettingItem item_user_AmbientLightIntensity = null;
	//氛围灯仪表区域
	ISettingItem item_user_AmbientLightPanelArea = null;
	//


	ArrayList<ISettingItem> ouserList = null;
	IMenuItem ousermenu = null;

	ArrayList<ISettingItem> IonList = null;
	IMenuItem Ionmenu = null;
	//离子发生器
	private void initIonSet(){

		// 汽车启动时自动开启
		if (item_user_Auto_start_when_car_starts == null) {
			item_user_Auto_start_when_car_starts = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83020500", "83020501" } };
			item_user_Auto_start_when_car_starts.setItemDialogObject(nobject);
			item_user_Auto_start_when_car_starts.setItemTitleRid(R.string.Auto_start_when_car_starts);
			item_user_Auto_start_when_car_starts.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		if (IonList == null) {
			IonList = new ArrayList<ISettingItem>();
		}
		IonList = addToSettingItem(IonList, item_user_Auto_start_when_car_starts);
		// 离子发生器
		if (item_user_Ion_generator == null) {
			item_user_Ion_generator = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.Positive_ions, R.string.Anion },
					{ "83020400", "83020401", "83020402" } };
			item_user_Ion_generator.setItemDialogObject(nobject);
			item_user_Ion_generator.setItemTitleRid(R.string.Ion_generator);
			item_user_Ion_generator.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		IonList = addToSettingItem(IonList, item_user_Ion_generator);
		if (Ionmenu == null) {
			Ionmenu = new MenuItem();
		}
		Ionmenu.setMenuTitle(getStr(R.string.Ion_generator));
		Ionmenu.setSettingItem(IonList);
		allMenu = addToMenu(allMenu, Ionmenu);
	}
	private void ReadIonSet(byte[] data, int size) {


		item_user_Auto_start_when_car_starts.setItemIndex(Util.getData(data[3], 2));

		item_user_Ion_generator.setItemIndex(Util.getData(data[3], 0,1));
	}

	//相机设置
	ArrayList<ISettingItem> cameraSettingList = null;
	IMenuItem cameraSettingMenu = null;
	//轨迹线
	ISettingItem item_trajectory_line=new SettingItem();
	//标尺线
	ISettingItem item_ruler_line=new SettingItem();
	//中轴线
	ISettingItem item_central_axis=new SettingItem();
	//ZOOM AUTO
	ISettingItem item_zoom_auto=new SettingItem();
	//默认视野
	ISettingItem item_default_view=new SettingItem();
	private void ReadCameraSet(){
		if (cameraSettingList==null){
			cameraSettingList=new ArrayList<ISettingItem>();
		}
		if (cameraSettingMenu==null){
			cameraSettingMenu=new MenuItem();
		}
		String[][] str_tra_line={
				{getStr(R.string.close),getStr(R.string.open)},
				{"8302B300","8302B301"}
		};
		item_trajectory_line.setItemTitle(getStr(R.string.hw_haval_line));
		item_trajectory_line.setItemDialogStr(str_tra_line);
		item_trajectory_line.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

		cameraSettingList=addToSettingItem(cameraSettingList,item_trajectory_line);

		String[][] str_ruler_line={
				{getStr(R.string.close),getStr(R.string.open)},
				{"8302B400","8302B401"}
		};
		item_ruler_line.setItemDialogStr(str_ruler_line);
		item_ruler_line.setItemTitle(getStr(R.string.str_ruler_line));
		item_ruler_line.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

		cameraSettingList=addToSettingItem(cameraSettingList,item_ruler_line);

		String[][] str_central_axis={
				{getStr(R.string.close),getStr(R.string.open)},
				{"8302B500","8302B501"}
		};
		item_central_axis.setItemDialogStr(str_central_axis);
		item_central_axis.setItemTitle(getStr(R.string.str_central_axis));
		item_central_axis.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

		cameraSettingList=addToSettingItem(cameraSettingList,item_central_axis);

		String[][] str_zoom_auto={
				{getStr(R.string.close),getStr(R.string.open)},
				{"8302B600","8302B601"}
		};
		item_zoom_auto.setItemDialogStr(str_zoom_auto);
		item_zoom_auto.setItemTitle(getStr(R.string.str_zoom_auto));
		item_zoom_auto.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

		cameraSettingList=addToSettingItem(cameraSettingList,item_zoom_auto);

		String[][] str_default_view={
				{getStr(R.string.invalid),getStr(R.string.str_left_view),getStr(R.string.str_front_view),getStr(R.string.str_right_view),getStr(R.string.str_auto_view_rotat)},
				{"","","","",""}
		};
		item_default_view.setItemDialogStr(str_default_view);
		item_default_view.setItemTitle(getStr(R.string.str_default_view));
		item_default_view.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		cameraSettingList=addToSettingItem(cameraSettingList,item_default_view);

		cameraSettingMenu.setMenuTitle(getStr(R.string.str_camera_set));
		cameraSettingMenu.setSettingItem(cameraSettingList);
		allMenu=addToMenu(allMenu,cameraSettingMenu);
	}

	private void initUserSet(){
		if (ouserList == null) {
			ouserList = new ArrayList<ISettingItem>();
		}
		//空气质量清新循环
		if (item_user_Air_quality_refreshing_cycle == null) {
			item_user_Air_quality_refreshing_cycle = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83020300", "83020301" } };
			item_user_Air_quality_refreshing_cycle.setItemDialogObject(nobject);
			item_user_Air_quality_refreshing_cycle.setItemTitleRid(R.string.Air_quality_refreshing_cycle);
			item_user_Air_quality_refreshing_cycle.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_Air_quality_refreshing_cycle);

		// 环保指示器
		if (item_user_EnvironmentalIndicator == null) {
			item_user_EnvironmentalIndicator = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83020C00", "83020C01" } };
			item_user_EnvironmentalIndicator.setItemDialogObject(nobject);
			item_user_EnvironmentalIndicator.setItemTitleRid(R.string.EnvironmentalIndicator);
			item_user_EnvironmentalIndicator.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_EnvironmentalIndicator);
		// 倒车时后雨刷开启
		if (item_user_BackWipersOpenWhenReversing == null) {
			item_user_BackWipersOpenWhenReversing = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83020B00", "83020B01" } };
			item_user_BackWipersOpenWhenReversing.setItemDialogObject(nobject);
			item_user_BackWipersOpenWhenReversing.setItemTitleRid(R.string.BackWipersOpenWhenReversing);
			item_user_BackWipersOpenWhenReversing.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_BackWipersOpenWhenReversing);
		// 自动座舱灯
		if (item_user_AutomaticCockpitLights == null) {
			item_user_AutomaticCockpitLights = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83020A00", "83020A01" } };
			item_user_AutomaticCockpitLights.setItemDialogObject(nobject);
			item_user_AutomaticCockpitLights.setItemTitleRid(R.string.AutomaticCockpitLights);
			item_user_AutomaticCockpitLights.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}


		ouserList = addToSettingItem(ouserList, item_user_AutomaticCockpitLights);
		// 外部欢迎灯
		if (item_user_ExternalWelcomeLamp == null) {
			item_user_ExternalWelcomeLamp = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83020900", "83020901" } };
			item_user_ExternalWelcomeLamp.setItemDialogObject(nobject);
			item_user_ExternalWelcomeLamp.setItemTitleRid(R.string.ExternalWelcomeLamp);
			item_user_ExternalWelcomeLamp.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_ExternalWelcomeLamp);
		// 驾驶时车门自动上锁
		if (item_user_DoorLockAutomaticallyWhileDriving == null) {
			item_user_DoorLockAutomaticallyWhileDriving = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83020600", "83020601" } };
			item_user_DoorLockAutomaticallyWhileDriving.setItemDialogObject(nobject);
			item_user_DoorLockAutomaticallyWhileDriving.setItemTitleRid(R.string.DoorLockAutomaticallyWhileDriving);
			item_user_DoorLockAutomaticallyWhileDriving.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_DoorLockAutomaticallyWhileDriving);
		// 提示器音量
		if (item_user_PromptingVolume == null) {
			item_user_PromptingVolume = new SettingItem();
			Object[][] nobject = { { R.string.level1, R.string.level2, R.string.level3  },
					{ "83020701", "83020702" , "83020703"} };
			item_user_PromptingVolume.setItemDialogObject(nobject);
			item_user_PromptingVolume.setItemTitleRid(R.string.PromptingVolume);
			item_user_PromptingVolume.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_PromptingVolume);
		// 智能钥匙系统
			if (item_user_SmartKeySystem == null) {
				item_user_SmartKeySystem = new SettingItem();
				Object[][] nobject = { { R.string.close, R.string.open },
						{ "83021400", "83021401" } };
				item_user_SmartKeySystem.setItemDialogObject(nobject);
				item_user_SmartKeySystem.setItemTitleRid(R.string.SmartKeySystem);
				item_user_SmartKeySystem.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}

			ouserList = addToSettingItem(ouserList, item_user_SmartKeySystem);

		//发送Aux切源信息
		if (item_user_aux_switch == null) {
			item_user_aux_switch = new SettingItem();
			Object[][] nobject = {{R.string.space},
					{"8B0101"}};
			item_user_aux_switch.setItemDialogObject(nobject);
			item_user_aux_switch.setItemTitleRid(R.string.od_car_AUX);
			item_user_aux_switch.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		}
		ouserList = addToSettingItem(ouserList, item_user_aux_switch);

		//自动重新上锁
		if (item_user_AutoRelock == null) {
			item_user_AutoRelock = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open},
					{ "83022500","83022501"} };
			item_user_AutoRelock.setItemDialogObject(nobject);
			item_user_AutoRelock.setItemTitleRid(R.string.auto_relock_new);
			item_user_AutoRelock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_AutoRelock);

		//免钥匙功能
		if (item_user_HandsFreeKeyFunction == null) {
			item_user_HandsFreeKeyFunction = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open},
					{ "83022600","83022601"} };
			item_user_HandsFreeKeyFunction.setItemDialogObject(nobject);
			item_user_HandsFreeKeyFunction.setItemTitleRid(R.string.hands_free_key);
			item_user_HandsFreeKeyFunction.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_HandsFreeKeyFunction);

		//靠近解锁离开锁定
		if (item_user_UnlockingWalkAwayLocking == null) {
			item_user_UnlockingWalkAwayLocking = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open},
					{ "83022700","83022701"} };
			item_user_UnlockingWalkAwayLocking.setItemDialogObject(nobject);
			item_user_UnlockingWalkAwayLocking.setItemTitleRid(R.string.unlocking_walk);
			item_user_UnlockingWalkAwayLocking.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_UnlockingWalkAwayLocking);

		//静默模式
		if (item_user_SilentMode == null) {
			item_user_SilentMode = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open},
					{ "83022800","83022801"} };
			item_user_SilentMode.setItemDialogObject(nobject);
			item_user_SilentMode.setItemTitleRid(R.string.silent_mode);
			item_user_SilentMode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_SilentMode);

		//前/后滴液擦拭
		if (item_user_FrontRearLastDripWipe == null) {
			item_user_FrontRearLastDripWipe = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open},
					{ "83022900","83022901"} };
			item_user_FrontRearLastDripWipe.setItemDialogObject(nobject);
			item_user_FrontRearLastDripWipe.setItemTitleRid(R.string.last_drip_wipe);
			item_user_FrontRearLastDripWipe.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_FrontRearLastDripWipe);

		//自动前雨刮
		if (item_user_AutomaticFrontWiper == null) {
			item_user_AutomaticFrontWiper = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open},
					{ "83022A00","83022A01"} };
			item_user_AutomaticFrontWiper.setItemDialogObject(nobject);
			item_user_AutomaticFrontWiper.setItemTitleRid(R.string.automatic_front_wiper);
			item_user_AutomaticFrontWiper.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_AutomaticFrontWiper);

		//后视镜自动折叠
		if (item_user_AutomaticMirrorsUnfolding == null) {
			item_user_AutomaticMirrorsUnfolding = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open},
					{ "83022B00","83022B01"} };
			item_user_AutomaticMirrorsUnfolding.setItemDialogObject(nobject);
			item_user_AutomaticMirrorsUnfolding.setItemTitleRid(R.string.E_DRIVING_MIRROR_AUTOCLOSE);
			item_user_AutomaticMirrorsUnfolding.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_user_AutomaticMirrorsUnfolding);


		if(item_walk_away_closing_sound == null){
			item_walk_away_closing_sound = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open},
					{ "83022C00","83022C01"} };
			item_walk_away_closing_sound.setItemDialogObject(nobject);
			item_walk_away_closing_sound.setItemTitleRid(R.string.str_walk_away_closing_sound);
			item_walk_away_closing_sound.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_walk_away_closing_sound);

		if(item_climate == null){
			item_climate = new SettingItem();
			Object[][] nobject = { { R.string.str_regular, R.string.Eco},
					{ "83022D00","83022D01"} };
			item_climate.setItemDialogObject(nobject);
			item_climate.setItemTitleRid(R.string.bnr_profile_climate);
			item_climate.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}


		ouserList = addToSettingItem(ouserList, item_climate);

		if(item_steering == null){
			item_steering = new SettingItem();
			Object[][] nobject = { { R.string.str_regular, R.string.Confort,R.string.Sport},
					{ "83022E00","83022E01","83022E02"} };
			item_steering.setItemDialogObject(nobject);
			item_steering.setItemTitleRid(R.string.bnr_profile_stearing);
			item_steering.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}


		ouserList = addToSettingItem(ouserList, item_steering);

		if(item_approach_unlocking == null){
			item_approach_unlocking = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open},
					{ "83022F00","83022F01" } };
			item_approach_unlocking.setItemDialogObject(nobject);
			item_approach_unlocking.setItemTitleRid(R.string.str_approach_unlocking);
			item_approach_unlocking.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, item_approach_unlocking);

		if(itemLdw == null){
			itemLdw = new SettingItem();
			Object[][] nobject = { { R.string.late, R.string.Standard, R.string.JeepEarly},
					{ "83023101","83023102","83023103" } };
			itemLdw.setItemDialogObject(nobject);
			itemLdw.setItemTitleRid(R.string.ldw);
			itemLdw.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, itemLdw);

		if(itemAutoAQS == null){
			itemAutoAQS = new SettingItem();
			Object[][] nobject = { { R.string.close, R.string.open },
					{ "83023200","83023201", } };
			itemAutoAQS.setItemDialogObject(nobject);
			itemAutoAQS.setItemTitleRid(R.string.AutoAQS);
			itemAutoAQS.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		ouserList = addToSettingItem(ouserList, itemAutoAQS);

		//
		if (ousermenu == null) {
			ousermenu = new MenuItem();
		}
		ousermenu.setMenuTitle(getStr(R.string.UserSettings));
		ousermenu.setSettingItem(ouserList);
		allMenu = addToMenu(allMenu, ousermenu);

	}
	private void ReadUserSet(byte[] data, int size) {

		item_user_Air_quality_refreshing_cycle.setItemIndex(Util.getData(data[3], 3));

		item_user_EnvironmentalIndicator.setItemIndex(Util.getData(data[4], 7));

		item_user_BackWipersOpenWhenReversing.setItemIndex(Util.getData(data[4], 6));

		item_user_AutomaticCockpitLights.setItemIndex(Util.getData(data[4], 5));

		item_user_ExternalWelcomeLamp.setItemIndex(Util.getData(data[4],4));

		item_user_DoorLockAutomaticallyWhileDriving.setItemIndex(Util.getData(data[4], 2));

		int value = Util.getData(data[4], 0,1);
		if(value > 0){
			value--;
		}
		item_user_PromptingVolume.setItemIndex(value);
			item_user_SmartKeySystem.setItemIndex(Util.getData(data[9], 6));
	}

	//系统仪表显示样式
	ISettingItem item_Display_SystemInstrumentDisplayStyle = null;
	// 系统仪表显示夜间亮度
	ISettingItem item_Display_SystemInstrumentsDisplayNightBrightness = null;
	// 系统仪表显示颜色
	ISettingItem item_Display_colour = null;
	//系统语言设置（仅Megane高配带）
	ISettingItem item_Display_Language = null;

	ArrayList<ISettingItem> DisplayList = null;
	IMenuItem Displaymenu = null;

	private void initDisplaySet(){

		//系统仪表显示样式
		if (item_Display_SystemInstrumentDisplayStyle == null) {
			item_Display_SystemInstrumentDisplayStyle = new SettingItem();
			Object[][] nobject = { { R.string.Style1, R.string.Style2 , R.string.Style3 , R.string.Style4 },
					{ "83020E01", "83020E02" , "83020E03" , "83020E04" } };
			item_Display_SystemInstrumentDisplayStyle.setItemDialogObject(nobject);
			item_Display_SystemInstrumentDisplayStyle.setItemTitleRid(R.string.SystemInstrumentDisplayStyle);
			item_Display_SystemInstrumentDisplayStyle.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		if (DisplayList == null) {
			DisplayList = new ArrayList<ISettingItem>();
		}
		DisplayList = addToSettingItem(DisplayList, item_Display_SystemInstrumentDisplayStyle);

		// 系统仪表显示夜间亮度
		if (item_Display_SystemInstrumentsDisplayNightBrightness == null) {
			item_Display_SystemInstrumentsDisplayNightBrightness = new SettingItem();
			Object[][] nobject = { { R.string.space },
					{ "83020F" } };
			item_Display_SystemInstrumentsDisplayNightBrightness.setItemDialogObject(nobject);
			item_Display_SystemInstrumentsDisplayNightBrightness.setItemTitleRid(R.string.SystemInstrumentsDisplayNightBrightness);
			item_Display_SystemInstrumentsDisplayNightBrightness.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_Display_SystemInstrumentsDisplayNightBrightness.setItemIndexMax(100);
			item_Display_SystemInstrumentsDisplayNightBrightness.setItemIndexMin(0);
			item_Display_SystemInstrumentsDisplayNightBrightness.setItemIndexSetup(5);
		}
		DisplayList = addToSettingItem(DisplayList, item_Display_SystemInstrumentsDisplayNightBrightness);

		if (item_Display_colour == null) {
			item_Display_colour = new SettingItem();
			Object[][] nobject = { { R.string.changan_white,R.string.green,
					R.string.red, R.string.blue,
					R.string.Violet, R.string.orange,
					R.string.raise_hd_color_turquoise, R.string.yellow},
					{ "83021000","83021001", "83021002" ,
							"83021003" , "83021004" , "83021005",
							"83021006" ,"83021007" ,} };
			item_Display_colour.setItemDialogObject(nobject);
			item_Display_colour.setItemIndex(2);
			item_Display_colour.setItemTitleRid(R.string.SystemInstrumentDisplayColor);
			item_Display_colour.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		DisplayList = addToSettingItem(DisplayList, item_Display_colour);

		//系统语言设置（放在系统仪表显示里）
		if (item_Display_Language == null) {
			item_Display_Language = new SettingItem();
			if ( isMegane4() || isKADJAR() || isCLIO5()
					||AutoCanBusType.eCBT_RAISE_NISSAN_24Townstar==CanApp.getCanBusType()
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE_MID
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE_HIGH
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Low
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Mid
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_High

			) {
				Object[][] nobject = {
						{ R.string.Chinese, R.string.English,
								R.string.bulgarian, R.string.raise_language_arabic,
								R.string.str_lan_persia,R.string.str_albanian,
								R.string.hrvatski, R.string.Czech,
								R.string.danish,R.string.Dutch,
								R.string.bnr_lang_english_uk,R.string.eesti,
								R.string.finnish,R.string.Belgium,
								R.string.French,R.string.German,
								R.string.greek,R.string.israeli,
								R.string.magyar,R.string.India,
								R.string.Iran,R.string.Italian,
								R.string.japanese,R.string.korean,
								R.string.Austra,R.string.Lithuania,
								R.string.Norwegian,R.string.Polish,
								R.string.Brazil,R.string.Portuguese,
								R.string.Romario,R.string.Russian,
								R.string.srpski,R.string.slovak,
								R.string.Slovenia,R.string.Spanish,
								R.string.MaxicoSpanish,R.string.swedish,
								R.string.preservaton,R.string.Turkish,
								R.string.ykpaihcbka,R.string.viet
						},
						{ "83020D00", "83020D01" ,
								"83020D02","83020D03",
								"83020D04","83020D05",
								"83020D06","83020D07",
								"83020D08","83020D09",
								"83020D0A","83020D0B",
								"83020D0C","83020D0D",
								"83020D0E","83020D0F",
								"83020D10","83020D11",
								"83020D12","83020D13",
								"83020D14","83020D15",
								"83020D16","83020D17",
								"83020D18","83020D19",
								"83020D1A","83020D1B",
								"83020D1C","83020D1D",
								"83020D1E","83020D1F",
								"83020D20","83020D21",
								"83020D22","83020D23",
								"83020D24","83020D25",
								"83020D26","83020D27",
								"83020D28","83020D29"} };
				item_Display_Language.setItemDialogObject(nobject);
			}else{
				Object[][] nobject = { { R.string.Chinese, R.string.English, R.string.panel_pop_up},
						{ "83020D00", "83020D01", "83020D81",} };
				item_Display_Language.setItemDialogObject(nobject);
			}
			item_Display_Language.setItemTitleRid(R.string.honda_language);
			item_Display_Language.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		DisplayList = addToSettingItem(DisplayList, item_Display_Language);
		//

		if (Displaymenu == null) {
			Displaymenu = new MenuItem();
		}
		Displaymenu.setMenuTitle(getStr(R.string.SystemInstrumentDisplay));
		Displaymenu.setSettingItem(DisplayList);
		allMenu = addToMenu(allMenu, Displaymenu);
	}
	private void ReadDisplaySet(byte[] data, int size) {

		int value = data[7];
		if (value > 0) {
			value--;
		}
		item_Display_SystemInstrumentDisplayStyle.setItemIndex(value);

		item_Display_SystemInstrumentsDisplayNightBrightness.setItemIndex(data[8]);

			item_Display_colour.setItemIndex(Util.get1byteToShort(data[6]));

		if (isMegane4()
				|| isKADJAR()
				|| isCLIO5()
				||AutoCanBusType.eCBT_RAISE_NISSAN_24Townstar==CanApp.getCanBusType()
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE_MID
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE_HIGH) {
			item_Display_Language.setItemIndex(data[5]);
		}else{
			if(data[5] < 2){
				item_Display_Language.setItemIndex(data[5]);
			}
		}
	}

	//车载电脑信息重置
	ISettingItem item_Reset_OnBoardComputerInformationReset = null;
	// 用户设置项重置
	ISettingItem item_Reset_UserSettingsItemReset = null;
	// 胎压重置
	ISettingItem item_Reset_TirePressureReset = null;
	// 驾驶辅助系统重置
	ISettingItem item_Reset_DrivingAidSystemReset = null;
	// 氛围灯重置
	ISettingItem item_Reset_AtmosphereLampReset = null;
	//座椅按摩重置
	ISettingItem item_Reset_SeatMassage = null;
	//抬头显示重置
	ISettingItem item_Reset_HeadupDisplay = null;
	ISettingItem item_Reset_Power = null;

	//请求车辆信息
	ISettingItem item_0x8300 = null;

	ArrayList<ISettingItem> ResetList = null;
	IMenuItem Resetmenu = null;

	private void initResetSet() {
		//车载电脑信息重置
		if (item_Reset_OnBoardComputerInformationReset == null) {
			item_Reset_OnBoardComputerInformationReset = new SettingItem();
			Object[][] nobject = { { R.string.space },
					{ "83028001"} };
			item_Reset_OnBoardComputerInformationReset.setItemDialogObject(nobject);
			item_Reset_OnBoardComputerInformationReset.setItemTitleRid(R.string.OnBoardComputerInformationReset);
			item_Reset_OnBoardComputerInformationReset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		}
//		item_Reset_OnBoardComputerInformationReset.setVisible(true);

		if (ResetList == null) {
			ResetList = new ArrayList<ISettingItem>();
		}
		ResetList = addToSettingItem(ResetList, item_Reset_OnBoardComputerInformationReset);

		//用户设置项重置
		if (item_Reset_UserSettingsItemReset == null) {
			item_Reset_UserSettingsItemReset = new SettingItem();
			Object[][] nobject = { { R.string.space },
					{ "83028002"} };
			item_Reset_UserSettingsItemReset.setItemDialogObject(nobject);
			item_Reset_UserSettingsItemReset.setItemTitleRid(R.string.UserSettingsItemReset);
			item_Reset_UserSettingsItemReset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		}

		ResetList = addToSettingItem(ResetList, item_Reset_UserSettingsItemReset);
			// 胎压重置
			if (item_Reset_TirePressureReset == null) {
				item_Reset_TirePressureReset = new SettingItem();
				Object[][] nobject = { { R.string.space },
						{ "83028003"} };
				item_Reset_TirePressureReset.setItemDialogObject(nobject);
				item_Reset_TirePressureReset.setItemTitleRid(R.string.TirePressureReset);
				item_Reset_TirePressureReset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
			}
//			item_Reset_TirePressureReset.setVisible(true);
			ResetList = addToSettingItem(ResetList, item_Reset_TirePressureReset);
			// 驾驶辅助系统重置
			if (item_Reset_DrivingAidSystemReset == null) {
				item_Reset_DrivingAidSystemReset = new SettingItem();
				Object[][] nobject = { { R.string.space },
						{ "83028004"} };
				item_Reset_DrivingAidSystemReset.setItemDialogObject(nobject);
				item_Reset_DrivingAidSystemReset.setItemTitleRid(R.string.DrivingAidSystemReset);
				item_Reset_DrivingAidSystemReset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
			}

			ResetList = addToSettingItem(ResetList, item_Reset_DrivingAidSystemReset);
			// 氛围灯重置
			if (item_Reset_AtmosphereLampReset == null) {
				item_Reset_AtmosphereLampReset = new SettingItem();
				Object[][] nobject = { { R.string.space },
						{ "83028005"} };
				item_Reset_AtmosphereLampReset.setItemDialogObject(nobject);
				item_Reset_AtmosphereLampReset.setItemTitleRid(R.string.AtmosphereLampReset);
				item_Reset_AtmosphereLampReset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
			}

			ResetList = addToSettingItem(ResetList, item_Reset_AtmosphereLampReset);

		// 座椅按摩重置
		if (item_Reset_SeatMassage == null) {
			item_Reset_SeatMassage = new SettingItem();
			Object[][] nobject = { { R.string.space },
					{ "83028006"} };
			item_Reset_SeatMassage.setItemDialogObject(nobject);
			item_Reset_SeatMassage.setItemTitleRid(R.string.seat_massage_reset);
			item_Reset_SeatMassage.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		}

		ResetList = addToSettingItem(ResetList, item_Reset_SeatMassage);
		// 抬头显示重置
		if (item_Reset_HeadupDisplay == null) {
			item_Reset_HeadupDisplay = new SettingItem();
			Object[][] nobject = { { R.string.space },
					{ "83028007"} };
			item_Reset_HeadupDisplay.setItemDialogObject(nobject);
			item_Reset_HeadupDisplay.setItemTitleRid(R.string.headup_display_reset);
			item_Reset_HeadupDisplay.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		}

		ResetList = addToSettingItem(ResetList, item_Reset_HeadupDisplay);


		if (item_Reset_Power == null) {
			item_Reset_Power = new SettingItem();
			Object[][] nobject = { { R.string.space },
					{ "83028008"} };
			item_Reset_Power.setItemDialogObject(nobject);
			item_Reset_Power.setItemTitle(getStr(R.string.str_energy_consumption)+getStr(R.string.hw_bk_set_reset));
			item_Reset_Power.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		}

		ResetList = addToSettingItem(ResetList, item_Reset_Power);

		if (item_0x8300 == null) {
			item_0x8300 = new SettingItem();
			Object[][] nobject = { { R.string.str_atmosphere_carinfo },
					{ "83020001"} };
			item_0x8300.setItemDialogObject(nobject);
			item_0x8300.setItemTitle(getStr(R.string.letin_date_requst)+getStr(R.string.str_atmosphere_carinfo));
			item_0x8300.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		}
//		item_0x8300.setVisible(true);
		ResetList = addToSettingItem(ResetList, item_0x8300);

		if (Resetmenu == null) {
			Resetmenu = new MenuItem();
		}
		Resetmenu.setMenuTitle(getStr(R.string.Restorefactorysettings));
		Resetmenu.setSettingItem(ResetList);
		allMenu = addToMenu(allMenu, Resetmenu);
	}

	ISettingItem itemVoice = null;

	ArrayList<ISettingItem> OtherList = null;
	IMenuItem Othermenu = null;
	private void initOtherSet(){

		if (itemVoice == null) {
			itemVoice = new SettingItem();
			Object[][] nobject = { { R.string.str_off_tone,R.string.str_on_tone,
			R.string.str_off_buzzer, R.string.str_on_buzzer, },
					{ "DD020000","DD020001","DD020100","DD020101"} };
			itemVoice.setItemDialogObject(nobject);
			itemVoice.setItemTitle(getStr(R.string.WarningToneMode));
			itemVoice.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

			int value = (Integer) mSharedPreferencesUtil.get("type_raise_voice", 0);
			itemVoice.setItemIndex(value);
		}

		if (OtherList == null) {
			OtherList = new ArrayList<ISettingItem>();
		}
		OtherList = addToSettingItem(OtherList, itemVoice);
		if (Othermenu == null) {
			Othermenu = new MenuItem();
		}
		Othermenu.setMenuTitle(getStr(R.string.str_other_settings));
		Othermenu.setSettingItem(OtherList);
		allMenu = addToMenu(allMenu, Othermenu);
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

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity,imageID);
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		} else if (imageID == R.drawable.can_air_set) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		} else if (imageID == R.drawable.can_tpms) {
			canActivity.switchFragment(TpmsFragment.class.getName());
		}else if(imageID == R.drawable.can_info){
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}else if(imageID == R.drawable.can_eq) {
			canActivity.switchFragment(UIEQFragment.class.getName());
		}
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte[] cmdByte = new byte[4];
		cmdByte[0]=(byte) 0xA8;
		cmdByte[1]=(byte) 0x02;
		switch (v.getId()) {
			case R.id.air_set_onoff:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x00;
					cmdByte[3]=(byte) 0x01;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x00;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x01;
					cmdByte[3]=(byte) 0x01;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x01;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_dual:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x03;
					cmdByte[3]=(byte) 0x01;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x03;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x06;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x06;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_wind_palle:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x07;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x07;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x0D;
					cmdByte[3]=(byte) 0x01;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x0D;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x0E;
					cmdByte[3]=(byte) 0x01;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x0E;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x0C;
					cmdByte[3]=(byte) 0x01;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x0C;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x0B;
					cmdByte[3]=(byte) 0x01;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x0B;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_air_normal:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x1B;
					cmdByte[3]=(byte) 0x01;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x1B;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_right_t_add:
				if( !isLowManualAir()||
						CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Low_manual
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_22KADJAR_L_Manual
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L_Auto ){
					if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[2]=(byte) 0x0F;
						cmdByte[3]=(byte) 0x01;
					}
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[2]=(byte) 0x0F;
						cmdByte[3]=(byte) 0x00;
					}
				}else {
					if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[2]=(byte) 0x0D;
						cmdByte[3]=(byte) 0x01;
					}
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[2]=(byte) 0x0D;
						cmdByte[3]=(byte) 0x00;
					}
				}
				break;
			case R.id.air_set_right_t_dec:
				if( !isLowManualAir() ){
					if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[2]=(byte) 0x10;
						cmdByte[3]=(byte) 0x01;
					}
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[2]=(byte) 0x10;
						cmdByte[3]=(byte) 0x00;
					}
				}else {
					if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[2]=(byte) 0x0E;
						cmdByte[3]=(byte) 0x01;
					}
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[2]=(byte) 0x0E;
						cmdByte[3]=(byte) 0x00;
					}
				}
				break;
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x00;
					cmdByte[3]=(byte) 0x01;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x00;
					cmdByte[3]=(byte) 0x00;
				}
				break;

			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x02;
					cmdByte[3]=(byte) 0x01;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x02;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x17;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x17;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x15;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x15;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_cycle_auto:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x16;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x16;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_wind_up:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x18;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x18;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_wind_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x09;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x09;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_fast:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x1A;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x1A;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_soft:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x19;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x19;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_nomal:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x1B;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x1B;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_mode_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x1C;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x1C;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_mode_sub:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x1D;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x1D;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x1C;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x1C;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			case R.id.air_set_ac_max:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x1E;
					cmdByte[3]=(byte) 0x01;
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x1E;
					cmdByte[3]=(byte) 0x00;
				}
				break;
			default:
				break;
		}
		if(event.getAction()!=MotionEvent.ACTION_MOVE)
		{
			sendCmdToCan(cmdByte,cmdByte.length);
			cmdByte=null;
		}

		return super.callBackOnTouch(v, event);
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	@Override
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
		}
	}

	//行车电脑
	ArrayList<ICarInfoItem> myCarInfoList =null;
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList_0916;
	}

	ICarInfoItem item_oil= new CarInfoItem();
	ICarInfoItem item_speed= new CarInfoItem();
	ICarInfoItem item_trip= new CarInfoItem();
	ICarInfoItem item_0x8201 = new CarInfoItem();
	ICarInfoItem item_0x8202 = new CarInfoItem();
	ICarInfoItem item_0x8203 = new CarInfoItem();
	ICarInfoItem item_0x8204 = new CarInfoItem();
	private int type_oil = 1;
	private int type_speed = 2;
	private int type_distance = 3;
	private void readCarInfo(byte[] pData, int size) {

		if ((pData[0]&0xff) == 0x81){
			if(myCarInfoList_0916==null) {
				myCarInfoList_0916=new ArrayList<ICarInfoItem>();
			}

			float temp_oil= Util.get2byteToInt(pData[2], pData[3])*0.1f;

			String strOilUnit = getUnitString(pData[9] , type_oil);
			String strSpeedUnit = getUnitString(pData[9] , type_speed);
			String strDistanceUnit = getUnitString(pData[9] , type_distance);

			item_oil.setTitle(getStr(R.string.averageoil));
			item_oil.setValue(Util.floatCutOne(temp_oil) + strOilUnit);
			if(temp_oil==0xffff) {
				item_oil.setValue("_._");
			}
			if( !myCarInfoList_0916.contains(item_oil)) {
				myCarInfoList_0916.add(item_oil);
			}

			float temp_speed= Util.get2byteToInt(pData[4], pData[5])*0.1f;
			item_speed.setTitle(getStr(R.string.AverSpeed));
			item_speed.setValue(Util.floatCutOne(temp_speed) + strSpeedUnit );
			if(temp_speed==0xffff) {
				item_speed.setValue("_._");
			}
			if( !myCarInfoList_0916.contains(item_speed)) {
				myCarInfoList_0916.add(item_speed);
			}


			float temp_trip=(Util.getData(pData[8], 0, 0)*256*256+ Util.get2byteToInt(pData[6], pData[7]))*0.1f;
			item_trip.setTitle(getStr(R.string.Distance));
			item_trip.setValue(Util.floatCutOne(temp_trip) + strDistanceUnit);
			if(temp_trip==0x1ffff) {
				item_trip.setValue("_._");
			}
			if( !myCarInfoList_0916.contains(item_trip)) {
				myCarInfoList_0916.add(item_trip);
			}
		}else if ((pData[0]&0xff) == 0x82){
			if(myCarInfoList_0916==null) {
				myCarInfoList_0916=new ArrayList<ICarInfoItem>();
			}
			item_0x8201.setTitle(getStr(R.string.average_electricity_consumption));
			item_0x8201.setValue(String.format(Locale.US,"%.1f", Util.get2byteToInt(pData[2], pData[3]) / 10f)+"kwh/100km");
			if( !myCarInfoList_0916.contains(item_0x8201)) {
				myCarInfoList_0916.add(item_0x8201);
			}
			item_0x8202.setTitle(getStr(R.string.str_total_power_consumption));
			item_0x8202.setValue(String.format(Locale.US,"%.1f", Util.get2byteToInt(pData[4], pData[5]) / 10f)+"kwh");
			if( !myCarInfoList_0916.contains(item_0x8202)) {
				myCarInfoList_0916.add(item_0x8202);
			}
			item_0x8203.setTitle(getStr(R.string.hw_jac_power_cyc));
			item_0x8203.setValue(String.format(Locale.US,"%.1f", Util.get2byteToInt(pData[6], pData[7]) / 10f)+"kwh");
			if( !myCarInfoList_0916.contains(item_0x8203)) {
				myCarInfoList_0916.add(item_0x8203);
			}
			item_0x8204.setTitle(getStr(R.string.AirCondition)+getStr(R.string.instrument_select6));
			item_0x8204.setValue(String.format(Locale.US,"%.1f", Util.get2byteToInt(pData[8], pData[9]) / 10f)+"kwh");
			if( !myCarInfoList_0916.contains(item_0x8204)) {
				myCarInfoList_0916.add(item_0x8204);
			}
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	ICarInfoItem item_Mode= new CarInfoItem();
	private void readModeInfo(byte[] pData, int size) {

		if(myCarInfoList_0916==null) {
			myCarInfoList_0916=new ArrayList<ICarInfoItem>();
		}

		item_Mode.setTitle(getStr(R.string.ngine_drive_mode));
		if(pData[2] == 0x00) {
			item_Mode.setValue("2H MODE");
		}else if(pData[2] == 0x01){
			item_Mode.setValue("4H MODE");
		}else if(pData[2] == 0x02){
			item_Mode.setValue("4L MODE");
		}
		if( !myCarInfoList_0916.contains(item_Mode)) {
			myCarInfoList_0916.add(item_Mode);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	private String getUnitString(byte data, int type){
		if((data & 0xff) == 0xff){
			return  " ";
		}

		if( type == type_oil){
			switch (Util.getData(data, 4,6)){
				case 0:
					return " L/100KM";
				case 1:
					return " KM/L";
				case 2:
					return " MPGUS";
				case 3:
					return " MPGUK";
				case 4:
					return " KWH/100KM";
				case 5:
					return " MPKWH";
				default:
					return " ";
			}
		}else {
			switch (Util.getData(data, 2, 3)) {
				case 0:
					if (type == type_speed) {
						return " KM/H";
					}
					return " KM";
				case 1:
					if (type == type_speed) {
						return " MILES/H";
					}
					return " MILES";
				default:
					return " ";
			}
		}
	}

	/**==============================09-16科雷傲（睿志诚车辆信息0x7d）================================================**/
	private void readCarInfo_0916(byte[] pData, int size){
		Log.d(TAG,"readCarInfo_0916 pData[2]="+pData[2]);
		switch(pData[2]){
			case 0x00:
				readVersionInfo(pData, size);
				break;
			case 0x01:
			case 0x02:
			case 0x03:
			case 0x04:
			case 0x06:
			case 0x07:
			case 0x09:
			case 0x0A:
			case 0x0B:
			case 0x0C:
			case 0x10:
				readInfoListItem(pData, size);
				break;
			case 0x05:
				readDoorInfo(pData, size);
				break;
			case 0x08:
				readAngleInfo(pData, size);
				break;
			case (byte)0xFF:
				break;
		}
	}

	private void readVersionInfo(byte[] pData, int size){
		byte[] data = new byte[size];
		for (int i = 0; i < size - 2; i++) {
			data[i] = pData[i + 2];
		}
		String isoString = "";
		try {
			isoString = new String(data, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		NotifyUI(mCanbusData, 0);
	}

	// 车门数据有变化才刷新
	int old_door_data;
	boolean hasDoor = false;
	private void readDoorInfo(byte[] pData, int size){
		Log.d(TAG,"readDoorInfo pData[2]="+pData[2]);
		//car door
		mDoorView.mFront = Util.getData(pData[3], 2);
		mDoorView.mRear = Util.getData(pData[3], 3);
		mDoorView.mRearLeft = Util.getData(pData[3], 4);
		mDoorView.mRearRight = Util.getData(pData[3], 5);
		mDoorView.mFrontLeft = Util.getData(pData[3], 6);
		mDoorView.mFrontRight = Util.getData(pData[3], 7);

		int nIsHasOneOpen =
				mDoorView.mFront + mDoorView.mRear
						+ mDoorView.mFrontLeft + mDoorView.mFrontRight
						+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0 || !hasDoor) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[3], 2,7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data = Util.getData(pData[3], 0, 4);
	}

	boolean hasAngle = false;
	private void readAngleInfo(byte[] pData, int size){
		if(!hasAngle) {
			return;
		}
		int eps = 0;
		int direction = 0;
		eps = Util.get2byteToInt(pData[4], pData[3]);
		if (Util.getData(pData[4], 7) == 1) {//负数 -左
			direction = 1;
			eps = (65536 - eps);
			eps = eps / 10;
		} else {//右
			direction = -1;
			eps = eps / 10;
		}
		if(eps > 54) {
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}

	ArrayList<ICarInfoItem> myCarInfoList_0916 = null;

	ArrayList<ICarInfoItem> item_lightbub = null;
	int[] lightbub_string = {
			R.string.raise_lightbub1,
			R.string.raise_lightbub2,
			R.string.raise_lightbub3,
			R.string.raise_lightbub4,
			R.string.raise_lightbub5,
			R.string.raise_lightbub6,
			R.string.raise_lightbub7};

	ICarInfoItem item_rain_brush = new CarInfoItem();

	ICarInfoItem item_instant_speed = new CarInfoItem();
	ICarInfoItem item_average_speed = new CarInfoItem();

	ICarInfoItem item_total_trip = new CarInfoItem();
	ICarInfoItem item_available_trip = new CarInfoItem();
	ICarInfoItem item_trip_a = new CarInfoItem();
	ICarInfoItem item_trip_b = new CarInfoItem();

	ICarInfoItem item_clutch_status = new CarInfoItem();
	ICarInfoItem item_brake_status = new CarInfoItem();
	ICarInfoItem item_gear = new CarInfoItem();
	ICarInfoItem item_left_safetybelt = new CarInfoItem();
	ICarInfoItem item_right_safetybelt = new CarInfoItem();
	ICarInfoItem item_acc = new CarInfoItem();
	ICarInfoItem item_light = new CarInfoItem();
	ICarInfoItem item_reverse = new CarInfoItem();
	ICarInfoItem item_handpark = new CarInfoItem();

	ICarInfoItem item_left_front_window = new CarInfoItem();
	ICarInfoItem item_left_front_degree = new CarInfoItem();
	ICarInfoItem item_front_window = new CarInfoItem();
	ICarInfoItem item_front_degree = new CarInfoItem();
	ICarInfoItem item_left_rear_window = new CarInfoItem();
	ICarInfoItem item_left_rear_degree = new CarInfoItem();
	ICarInfoItem item_rear_window = new CarInfoItem();
	ICarInfoItem item_rear_degree = new CarInfoItem();
	ICarInfoItem item_skylight_window = new CarInfoItem();
	ICarInfoItem item_skylight_degree = new CarInfoItem();

	ICarInfoItem item_instant_oil = new CarInfoItem();
	ICarInfoItem item_average_oil = new CarInfoItem();
	ICarInfoItem item_water_temp = new CarInfoItem();
	ICarInfoItem item_env_temp = new CarInfoItem();
	ICarInfoItem item_oil_temp = new CarInfoItem();
	ICarInfoItem item_rotation = new CarInfoItem();
	ICarInfoItem item_volt = new CarInfoItem();
	ICarInfoItem item_pulses_one = new CarInfoItem();		//轮胎一圈的脉冲数
	ICarInfoItem item_pulses_lf = new CarInfoItem();		//左前脉冲数
	ICarInfoItem item_pulses_rf = new CarInfoItem();		//右前脉冲数
	ICarInfoItem item_pulses_lr= new CarInfoItem();		//左后脉冲数
	ICarInfoItem item_pulses_rr = new CarInfoItem();		//右后脉冲数

	private void readInfoListItem(byte[] pData, int size){
		if(myCarInfoList_0916==null) 	{
			myCarInfoList_0916=new ArrayList<ICarInfoItem>();
		}
		if(pData[2] == 0x01){
			if(item_lightbub == null){
				item_lightbub = new ArrayList<>();
				for(int i=0; i<7; i++){
					ICarInfoItem item_temp = new CarInfoItem();
					item_temp.setTitle(getStr(lightbub_string[i]));
					item_temp.setValue(Util.getData(pData[3], i+1)==1 ? "ON" : "OFF");
					item_lightbub.add(item_temp);
				}
			}else{
				for(int i=0; i<7; i++){
					item_lightbub.get(i).setTitle(getStr(lightbub_string[i]));
					item_lightbub.get(i).setValue(Util.getData(pData[3], i+1)==1 ? "ON" : "OFF");
//					checkout(1, item_lightbub.get(i));
				}
			}
		}
		if(pData[2] == 0x02){
			item_rain_brush.setTitle(getStr(R.string.raise_rainbrush));
			if(Util.getData(pData[3], 0, 2) == 0) {
				item_rain_brush.setValue(getStr(R.string.raise_rainbrush_off));
			} else {
				item_rain_brush.setValue(Util.getData(pData[3], 0, 2)
						+ getStr(R.string.raise_rank));
			}
//			checkout(1, item_rain_brush);
		}
		if(pData[2] == 0x03){
			String mUnit = "KM/H";
			item_instant_speed.setTitle(getStr(R.string.raise_instant_speed));
			if(pData[7] == 0x00){
				mUnit = "KM/H";
			}else{
				mUnit = "MPH";
			}
			item_instant_speed.setValue(Util.get2byteToInt(pData[4],pData[3])/100 + mUnit);
			item_average_speed.setTitle(getStr(R.string.raise_average_speed));
			item_average_speed.setValue(Util.get2byteToInt(pData[6],pData[5])/100 + mUnit);
//			checkout(1, item_instant_speed);
//			checkout(1, item_average_speed);
		}
		if(pData[2] == 0x04){
			item_total_trip.setTitle(getStr(R.string.raise_total_trip));
			item_total_trip.setValue(Util.get3byteToInt(pData[5],pData[4],pData[3]) + "KM");
			item_available_trip.setTitle(getStr(R.string.raise_available_trip));
			item_available_trip.setValue(Util.get2byteToInt(pData[7],pData[6]) + "KM");
			item_trip_a.setTitle(getStr(R.string.trip_a));
			item_trip_a.setValue(Util.get3byteToInt(pData[10],pData[9],pData[8]) + "KM");
			item_trip_b.setTitle(getStr(R.string.trip_b));
			item_trip_b.setValue(Util.get3byteToInt(pData[13],pData[12],pData[11]) + "KM");
//			checkout(1, item_total_trip);
//			checkout(1, item_available_trip);
//			checkout(1, item_trip_a);
//			checkout(1, item_trip_b);
		}
		if(pData[2] == 0x06){
			item_clutch_status.setTitle(getStr(R.string.clutch_status));
			item_clutch_status.setValue(Util.getData(pData[3], 7) == 1?
					getStr(R.string.status_down) : getStr(R.string.statu_up));
			item_brake_status.setTitle(getStr(R.string.brake_status));
			item_brake_status.setValue(Util.getData(pData[3], 6) == 1?
					getStr(R.string.status_down) : getStr(R.string.statu_up));

			item_gear.setTitle(getStr(R.string.hw_jh_gear_info));
			String mGear = "D";
			int mGearValue = Util.getData(pData[4], 0,3);
			if(mGearValue == 0){
				mGear = "Invalid";
			}else if(mGearValue == 1){
				mGear = "D";
			}else if(mGearValue == 2){
				mGear = "N";
			}else if(mGearValue == 3){
				mGear = "R";
			}else if(mGearValue == 4){
				mGear = "P";
			}else if(mGearValue == 5){
				mGear = "1";
			}else if(mGearValue == 6){
				mGear = "2";
			}else if(mGearValue == 7){
				mGear = "3";
			}else if(mGearValue == 8){
				mGear = "4";
			}else if(mGearValue == 9){
				mGear = "5";
			}
			item_gear.setValue(mGear);
			item_left_safetybelt.setTitle(getStr(R.string.raise_left_belt));
			item_left_safetybelt.setValue(Util.getData(pData[3], 5) == 1?
					getStr(R.string.belt_ok) : getStr(R.string.belt_no));
			item_right_safetybelt.setTitle(getStr(R.string.raise_right_belt));
			item_right_safetybelt.setValue(Util.getData(pData[3], 4) == 1?
					getStr(R.string.belt_ok) : getStr(R.string.belt_no));
			item_acc.setTitle(getStr(R.string.raise_acc));
			item_acc.setValue(Util.getData(pData[3], 3)==1 ? "ON" : "OFF");
			item_light.setTitle(getStr(R.string.raise_jmc_light));
			item_light.setValue(Util.getData(pData[3], 2)==1 ? "ON" : "OFF");
			item_reverse.setTitle(getStr(R.string.raise_jmc_rev));
			item_reverse.setValue(Util.getData(pData[3], 1)==1 ?
					getStr(R.string.raise_jmc_rev_1): getStr(R.string.raise_jmc_rev_0));
			item_handpark.setTitle(getStr(R.string.raise_handpark));
			item_handpark.setValue(Util.getData(pData[3], 0)==1 ? "ON" : "OFF");

			checkout(1, item_clutch_status);
//			checkout(1, item_brake_status);
//			checkout(1, item_left_safetybelt);
//			checkout(1, item_right_safetybelt);
//			checkout(1, item_acc);
//			checkout(1, item_light);
//			checkout(1, item_reverse);
//			checkout(1, item_handpark);
		}
		if(pData[2] == 0x07){
			String mUnit = "L/100KM";
			if(pData[7] == 0x00){
				mUnit = "L/100KM";
			}else if(pData[7] == 0x01){
				mUnit = "KM/L";
			}else if(pData[7] == 0x02){
				mUnit = "MPG(UK)";
			}else if(pData[7] == 0x03){
				mUnit = "MPG(US)";
			}else if(pData[7] == 0x04){
				mUnit = "l/h";
			}
			item_instant_oil.setTitle(getStr(R.string.raise_instant_oil));
			item_instant_oil.setValue((Util.get2byteToInt(pData[4],pData[3])/10) + mUnit);
			item_average_oil.setTitle(getStr(R.string.raise_average_oil));
			item_average_oil.setValue((Util.get2byteToInt(pData[6],pData[5])/10) + mUnit);
//			checkout(1, item_instant_oil);
//			checkout(1, item_average_oil);
		}
		if(pData[2] == 0x09){
			item_water_temp.setTitle(getStr(R.string.raise_water_temp));
			item_water_temp.setValue((pData[3] - 40) + "℃");
			item_env_temp.setTitle(getStr(R.string.raise_env_temp));
			item_env_temp.setValue((pData[4] - 40) + "℃");
			item_oil_temp.setTitle(getStr(R.string.raise_oil_temp));
			item_oil_temp.setValue((pData[5] - 40) + "℃");
//			checkout(1, item_water_temp);
//			checkout(1, item_env_temp);
//			checkout(1, item_oil_temp);
		}
		if(pData[2] == 0x10){
			item_left_front_window.setTitle(getStr(R.string.left_front_window));
			item_left_front_window.setValue(Util.getData(pData[3], 7) == 1?
					getStr(R.string.ON) : getStr(R.string.OFF));
			item_left_front_degree.setTitle(getStr(R.string.left_front_window)+getStr(R.string.window_degree));
			item_left_front_degree.setValue("" +Util.getData(pData[3], 0,6));

			item_front_window.setTitle(getStr(R.string.right_front_window));
			item_front_window.setValue(Util.getData(pData[4], 7) == 1?
					getStr(R.string.ON) : getStr(R.string.OFF));
			item_front_degree.setTitle(getStr(R.string.right_front_window)+getStr(R.string.window_degree));
			item_front_degree.setValue("" +Util.getData(pData[4], 0,6));

			item_left_rear_window.setTitle(getStr(R.string.left_rear_window));
			item_left_rear_window.setValue(Util.getData(pData[5], 7) == 1?
					getStr(R.string.ON) : getStr(R.string.OFF));
			item_left_rear_degree.setTitle(getStr(R.string.left_rear_window)+getStr(R.string.window_degree));
			item_left_rear_degree.setValue("" +Util.getData(pData[5], 0,6));

			item_rear_window.setTitle(getStr(R.string.right_rear_window));
			item_rear_window.setValue(Util.getData(pData[6], 7) == 1?
					getStr(R.string.ON) : getStr(R.string.OFF));
			item_rear_degree.setTitle(getStr(R.string.right_rear_window)+getStr(R.string.window_degree));
			item_rear_degree.setValue("" +Util.getData(pData[6], 0,6));

			item_skylight_window.setTitle(getStr(R.string.skylight));
			item_skylight_window.setValue(Util.getData(pData[7], 7) == 1?
					getStr(R.string.ON) : getStr(R.string.OFF));
			item_skylight_degree.setTitle(getStr(R.string.skylight)+getStr(R.string.window_degree));
			item_skylight_degree.setValue("" +Util.getData(pData[7], 0,6));

//			checkout(1, item_left_front_window);
			checkout(1, item_left_front_degree);
//			checkout(1, item_left_rear_window);
			checkout(1, item_left_rear_degree);
//			checkout(1, item_front_window);
			checkout(1, item_front_degree);
//			checkout(1, item_rear_window);
			checkout(1, item_rear_degree);
			checkout(1, item_skylight_window);
			checkout(1, item_skylight_degree);
		}
		if(pData[2] == 0x0A){
			item_rotation.setTitle(getStr(R.string.raise_rotaion));
			item_rotation.setValue( (Util.get2byteToInt(pData[4],pData[3])/4) + "rpm");
//			checkout(1, item_rotation);
		}
		if(pData[2] == 0x0B){
			item_volt.setTitle(getStr(R.string.raise_volt));
			item_volt.setValue( (Util.get2byteToInt(pData[4],pData[3])/1000) + "V");
//			checkout(1, item_volt);
		}
		if(pData[2] == 0x0C){
			item_pulses_one.setTitle(getStr(R.string.pulses_per_tire));
			item_pulses_one.setValue( (Util.get2byteToInt(pData[4],pData[3]))+"");
			item_pulses_lf.setTitle(getStr(R.string.pulses_left_front));
			item_pulses_lf.setValue( (Util.get2byteToInt(pData[6],pData[5]))+"");
			item_pulses_rf.setTitle(getStr(R.string.pulses_right_front));
			item_pulses_rf.setValue( (Util.get2byteToInt(pData[8],pData[7]))+"");
			item_pulses_lr.setTitle(getStr(R.string.pulses_left_rear));
			item_pulses_lr.setValue( (Util.get2byteToInt(pData[10],pData[9]))+"");
			item_pulses_rr.setTitle(getStr(R.string.pulses_right_rear));
			item_pulses_rr.setValue( (Util.get2byteToInt(pData[12],pData[11]))+"");
			if(myCarInfoList_0916 == null) {
				myCarInfoList_0916 = new ArrayList<ICarInfoItem>();
			}
			checkout(1, item_pulses_one);
			checkout(1, item_pulses_lf);
			checkout(1, item_pulses_rf);
			checkout(1, item_pulses_lr);
			checkout(1, item_pulses_rr);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	private void readFuction(byte[] pData, int size){
		myCarInfoList_0916 = null;
		myCarInfoList_0916 = new ArrayList<ICarInfoItem>();
		checkout(1, item_pulses_one);
		checkout(1, item_pulses_lf);
		checkout(1, item_pulses_rf);
		checkout(1, item_pulses_lr);
		checkout(1, item_pulses_rr);
		for(int i=0; i<7; i++){
			if(Util.getData(pData[2], i+1) == 1 && item_lightbub.get(i)!=null) {
				if(!myCarInfoList_0916.contains(item_lightbub.get(i))){
					myCarInfoList_0916.add(item_lightbub.get(i));
				}
			}
		}
		checkout(Util.getData(pData[3], 7), item_rain_brush);
		checkout(Util.getData(pData[4], 7), item_instant_speed);
		checkout(Util.getData(pData[4], 6), item_average_speed);
		checkout(Util.getData(pData[5], 7), item_total_trip);
		checkout(Util.getData(pData[5], 6), item_available_trip);
		checkout(Util.getData(pData[5], 5), item_trip_a);
		checkout(Util.getData(pData[5], 4), item_trip_b);
		if(Util.getData(pData[6], 7) == 1) {
			hasDoor = true;
		} else {
			hasDoor = false;
		}
		checkout(Util.getData(pData[7], 7), item_gear);
		checkout(Util.getData(pData[7], 6), item_brake_status);
		checkout(Util.getData(pData[7], 5), item_right_safetybelt);
		checkout(Util.getData(pData[7], 4), item_handpark);
		checkout(Util.getData(pData[7], 3), item_left_safetybelt);
		checkout(Util.getData(pData[7], 2), item_acc);
		checkout(Util.getData(pData[7], 1), item_reverse);
		checkout(Util.getData(pData[7], 0), item_light);
		checkout(Util.getData(pData[8], 7), item_instant_oil);
		checkout(Util.getData(pData[8], 6), item_average_oil);
		if(Util.getData(pData[9], 7) == 1) {
			hasAngle = true;
		} else {
			hasAngle = false;
		}
		checkout(Util.getData(pData[10], 7), item_water_temp);
		checkout(Util.getData(pData[10], 6), item_env_temp);
		checkout(Util.getData(pData[10], 5), item_oil_temp);
		checkout(Util.getData(pData[11], 7), item_rotation);
		checkout(Util.getData(pData[11], 6), item_volt);
		checkout(Util.getData(pData[13], 7), item_left_front_window);
		checkout(Util.getData(pData[13], 6), item_front_window);
		checkout(Util.getData(pData[13], 5), item_left_rear_window);
		checkout(Util.getData(pData[13], 4), item_rear_window);

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0xFF);
	}

	private void checkout(int hasFunc, final ICarInfoItem object){
		if(hasFunc == 1){
			if(!myCarInfoList_0916.contains(object)) {
				myCarInfoList_0916.add(object);
			}
		}
	}

	private void initInfoItem(){
		if(item_lightbub == null){
			item_lightbub = new ArrayList<>();
		}
		for(int i=0; i<7; i++){
			ICarInfoItem item_temp = new CarInfoItem();
			item_temp.setTitle(getStr(lightbub_string[i]));
			item_lightbub.add(item_temp);
		}
		item_rain_brush.setTitle(getStr(R.string.raise_rainbrush));
		item_instant_speed.setTitle(getStr(R.string.raise_instant_speed));
		item_average_speed.setTitle(getStr(R.string.raise_average_speed));
		item_total_trip.setTitle(getStr(R.string.raise_total_trip));
		item_available_trip.setTitle(getStr(R.string.raise_available_trip));
		item_trip_a.setTitle(getStr(R.string.trip_a));
		item_trip_b.setTitle(getStr(R.string.trip_b));
		item_clutch_status.setTitle(getStr(R.string.clutch_status));
		item_brake_status.setTitle(getStr(R.string.brake_status));
		item_gear.setTitle(getStr(R.string.hw_jh_gear_info));
		item_left_safetybelt.setTitle(getStr(R.string.raise_left_belt));
		item_right_safetybelt.setTitle(getStr(R.string.raise_right_belt));
		item_acc.setTitle(getStr(R.string.raise_acc));
		item_light.setTitle(getStr(R.string.raise_jmc_light));
		item_reverse.setTitle(getStr(R.string.raise_jmc_rev));
		item_handpark.setTitle(getStr(R.string.raise_handpark));
		item_instant_oil.setTitle(getStr(R.string.raise_instant_oil));
		item_average_oil.setTitle(getStr(R.string.raise_average_oil));
		item_water_temp.setTitle(getStr(R.string.raise_water_temp));
		item_env_temp.setTitle(getStr(R.string.raise_env_temp));
		item_oil_temp.setTitle(getStr(R.string.raise_oil_temp));
		item_rotation.setTitle(getStr(R.string.raise_rotaion));
		item_volt.setTitle(getStr(R.string.raise_volt));
		item_pulses_one.setTitle(getStr(R.string.pulses_per_tire));
		item_pulses_lf.setTitle(getStr(R.string.pulses_left_front));
		item_pulses_rf.setTitle(getStr(R.string.pulses_right_front));
		item_pulses_lr.setTitle(getStr(R.string.pulses_left_rear));
		item_pulses_rr.setTitle(getStr(R.string.pulses_right_rear));

		item_left_front_window.setTitle(getStr(R.string.left_front_window));
		item_front_window.setTitle(getStr(R.string.right_front_window));
		item_left_rear_window.setTitle(getStr(R.string.left_rear_window));
		item_rear_window.setTitle(getStr(R.string.right_rear_window));
		item_skylight_window.setTitle(getStr(R.string.right_rear_window));
	}

	private void readPanelClick(byte[] pData){
		//按键仅触发一次
		switch (pData[2]){
			case 0x05:
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
				break;
			case 0x06:
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
				break;
			case 0x30:
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_HOME);
				break;
			case 0x40:
				PerformSWCKey(OpandoraKeyIndex.KEY_POWER,1);
				break;
			case (byte)0x60:
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE);
				break;
			case (byte) 0x70:
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_RETURN);
				break;
			case (byte) 0x80:
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_SETTINGS);
				break;
			case (byte) 0x82:
				if(!Util.isForeground(mServiceContext,"Launcher")){
					Util.goToFragment(mServiceContext,HW_SettingFragmet.class.getName());
				}
				break;
			case (byte) 0x83:
				PerformSWCKey(K_BACKLIGHT);
				break;
		}
	}

	//协议7高配增加的两个设置menu
	//座椅按摩
	ArrayList<ISettingItem> SeatMassageList = null;
	IMenuItem SeatMassageMenu = null;
	//座椅按摩开关
	ISettingItem itemSeatMassage = null;
	//模式
	ISettingItem itemSeatMassageMode = null;
	//强度
	ISettingItem itemSeatMassageStrength = null;
	//速度
	ISettingItem itemSeatMassageSpeed = null;
	//右座椅按摩
	ISettingItem itemRightMassage = null;
	//右座椅模式
	ISettingItem itemRightMassageMode = null;
	//右座椅强度
	ISettingItem itemRightMassageStrength = null;
	//右座椅速度
	ISettingItem itemRightMassageSpeed = null;
	//左座椅位置
	ISettingItem itemLeftPosition = null;
	//左座椅自动移动
	ISettingItem itemLeftAutoMove = null;
	//右座椅控制
	ISettingItem itemRightChairCtrl = null;
	//右座椅礼让
	ISettingItem itemCourtesySeat = null;
	//高度调节
	ISettingItem itemHeightAdjustment = null;
	//全景触控 UI
	ISettingItem item_panoramic_touch_UI=null;

	private void readSeatMassageSet(byte[] pData, int size){
		if(pData[2] == (byte)0x90 ) {
			itemSeatMassage.setItemIndex(pData[3]);
		}
		if(pData[2] == (byte)0x91 && pData[3]>0) {
			itemSeatMassageMode.setItemIndex(pData[3]-1);
		}
		if(pData[2] == (byte)0x92 && pData[3]>0) {
			itemSeatMassageStrength.setItemIndex(pData[3] - 1);
		}
		if(pData[2] == (byte)0x93 && pData[3]>0) {
			itemSeatMassageSpeed.setItemIndex(pData[3] - 1);
		}
		if(pData[2] == (byte)0x94) {
			itemRightMassage.setItemIndex(pData[3]);
		}
		if(pData[2] == (byte)0x95 && pData[3]>0 ) {
			itemRightMassageMode.setItemIndex(pData[3] - 1);
		}
		if(pData[2] == (byte)0x96 && pData[3]>0 ) {
			itemRightMassageStrength.setItemIndex(pData[3] - 1);
		}
		if(pData[2] == (byte)0x97 && pData[3]>0 ) {
			itemRightMassageSpeed.setItemIndex(pData[3] - 1);
		}
		if(pData[2] == (byte)0x98 ) {
			itemLeftPosition.setItemIndex(pData[3]);
		}
		if(pData[2] == (byte)0x99) {
			itemLeftAutoMove.setItemIndex(pData[3]);
		}
		if(pData[2] == (byte)0x9A) {
			itemRightChairCtrl.setItemIndex(pData[3]);
		}
		if(pData[2] == (byte)0x9B) {
			itemCourtesySeat.setItemIndex(pData[3]);
		}
	}
	private void initSeatMassageSet() {

		if (SeatMassageList == null) {
			SeatMassageList = new ArrayList<ISettingItem>();
		}
		//座椅按摩
		if (itemSeatMassage == null) {
			itemSeatMassage = new SettingItem();
			Object[][] nobject = { { R.string.hw_gm_close, R.string.hw_gm_open,},
					{ "83029000", "83029001",} };
			itemSeatMassage.setItemDialogObject(nobject);
			itemSeatMassage.setItemTitleRid(R.string.seat_massaget);
			itemSeatMassage.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemSeatMassage);
		//模式
		if (itemSeatMassageMode == null) {
			itemSeatMassageMode = new SettingItem();
			Object[][] nobject = { { R.string.tonic, R.string.relaxing, R.string.lumbar},
					{ "83029101", "83029102","83029103",} };
			itemSeatMassageMode.setItemDialogObject(nobject);
			itemSeatMassageMode.setItemTitleRid(R.string.seat_massage_mode);
			itemSeatMassageMode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemSeatMassageMode);
		//强度
		if (itemSeatMassageStrength == null) {
			itemSeatMassageStrength = new SettingItem();
			Object[][] nobject = {
					{ R.string.raise_nis_level_1, R.string.raise_nis_level_2,
							R.string.raise_nis_level_3,R.string.raise_nis_level_4,
							R.string.raise_nis_level_5},
					{ "83029201", "83029202","83029203","83029204","83029205",} };
			itemSeatMassageStrength.setItemDialogObject(nobject);
			itemSeatMassageStrength.setItemTitleRid(R.string.seat_massage_strength);
			itemSeatMassageStrength.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemSeatMassageStrength);
		//速度
		if (itemSeatMassageSpeed == null) {
			itemSeatMassageSpeed = new SettingItem();
			Object[][] nobject = {
					{ R.string.raise_nis_level_1, R.string.raise_nis_level_2,
							R.string.raise_nis_level_3,R.string.raise_nis_level_4,
							R.string.raise_nis_level_5},
					{ "83029301", "83029302","83029303","83029304","83029305",} };
			itemSeatMassageSpeed.setItemDialogObject(nobject);
			itemSeatMassageSpeed.setItemTitleRid(R.string.seat_massage_speed);
			itemSeatMassageSpeed.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemSeatMassageSpeed);

		if( itemRightMassage == null ){
			itemRightMassage = new SettingItem();
			Object[][] nobject = {
					{  R.string.hw_gm_close, R.string.hw_gm_open,},
					{ "83029400", "83029401",}};
			itemRightMassage.setItemDialogObject(nobject);
			itemRightMassage.setItemTitleRid(R.string.str_passenger_seat_massage);
			itemRightMassage.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemRightMassage);

		if( itemRightMassageMode == null ){
			itemRightMassageMode = new SettingItem();
			Object[][] nobject = {
					{  R.string.tonic, R.string.relaxing, R.string.lumbar },
					{ "83029501", "83029502","83029503",}};
			itemRightMassageMode.setItemDialogObject(nobject);
			itemRightMassageMode.setItemTitleRid(R.string.str_passenger_seat_mode);
			itemRightMassageMode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemRightMassageMode);

		if (itemRightMassageStrength == null) {
			itemRightMassageStrength = new SettingItem();
			Object[][] nobject = {
					{ R.string.raise_nis_level_1, R.string.raise_nis_level_2,
							R.string.raise_nis_level_3,R.string.raise_nis_level_4,
							R.string.raise_nis_level_5},
					{ "83029601", "83029602","83029603","83029604","83029605",} };
			itemRightMassageStrength.setItemDialogObject(nobject);
			itemRightMassageStrength.setItemTitleRid(R.string.str_passenger_seat_intensity);
			itemRightMassageStrength.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemRightMassageStrength);

		if (itemRightMassageSpeed == null) {
			itemRightMassageSpeed = new SettingItem();
			Object[][] nobject = {
					{ R.string.raise_nis_level_1, R.string.raise_nis_level_2,
							R.string.raise_nis_level_3,R.string.raise_nis_level_4,
							R.string.raise_nis_level_5},
					{ "83029701", "83029702","83029703","83029704","83029705",} };
			itemRightMassageSpeed.setItemDialogObject(nobject);
			itemRightMassageSpeed.setItemTitleRid(R.string.str_passenger_seat_speed);
			itemRightMassageSpeed.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemRightMassageSpeed);

		if (itemLeftPosition == null) {
			itemLeftPosition = new SettingItem();
			Object[][] nobject = {
					{ R.string.str_set_default, R.string.Save, R.string.djgm_UseMemaryPosition,},
					{ "83029800", "83029801","83029802",} };
			itemLeftPosition.setItemDialogObject(nobject);
			itemLeftPosition.setItemTitleRid(R.string.str_left_seat_position);
			itemLeftPosition.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemLeftPosition);

		if (itemLeftAutoMove == null) {
			itemLeftAutoMove = new SettingItem();
			Object[][] nobject = {
					{ R.string.hw_gm_close, R.string.hw_gm_open },
					{ "83029900", "83029901",} };
			itemLeftAutoMove.setItemDialogObject(nobject);
			itemLeftAutoMove.setItemTitleRid(R.string.str_left_moves_automatically);
			itemLeftAutoMove.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemLeftAutoMove);

		if (itemRightChairCtrl == null) {
			itemRightChairCtrl = new SettingItem();
			Object[][] nobject = {
					{ R.string.hw_gm_close, R.string.hw_gm_open },
					{ "83029A00", "83029A01",} };
			itemRightChairCtrl.setItemDialogObject(nobject);
			itemRightChairCtrl.setItemTitleRid(R.string.str_right_seat_control);
			itemRightChairCtrl.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemRightChairCtrl);

		if (itemCourtesySeat == null) {
			itemCourtesySeat = new SettingItem();
			Object[][] nobject = {
					{ R.string.hw_gm_close, R.string.hw_gm_open },
					{ "83029B00", "83029B01",} };
			itemCourtesySeat.setItemDialogObject(nobject);
			itemCourtesySeat.setItemTitleRid(R.string.str_courtesy_seat);
			itemCourtesySeat.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		SeatMassageList = addToSettingItem(SeatMassageList, itemCourtesySeat);

		if (SeatMassageMenu == null) {
			SeatMassageMenu = new MenuItem();
		}
		SeatMassageMenu.setMenuTitle(getStr(R.string.seat_massaget));
		SeatMassageMenu.setSettingItem(SeatMassageList);
		allMenu = addToMenu(allMenu, SeatMassageMenu);

	}

	//
	ArrayList<ISettingItem> HeadupList = null;
	IMenuItem HeadupMenu = null;
	ISettingItem itemHeadup = null;
	ISettingItem itemHeadupAutoAdjustBrightness = null;
	ISettingItem itemHeadupBrightnessDayMode = null;
	ISettingItem itemHeadupBrightnessNightMode = null;
	ISettingItem itemHeadupHeight = null;

	private void initHeadupSet(){
		if (HeadupList == null) {
			HeadupList = new ArrayList<ISettingItem>();
		}
		//抬头显示
		if (itemHeadup == null) {
			itemHeadup = new SettingItem();
			Object[][] nobject = { { R.string.hw_gm_close, R.string.hw_gm_open,},
					{ "8302A000", "8302A001",} };
			itemHeadup.setItemDialogObject(nobject);
			itemHeadup.setItemTitleRid(R.string.headup_display);
			itemHeadup.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		HeadupList = addToSettingItem(HeadupList, itemHeadup);
		//自动调节亮度
		if (itemHeadupAutoAdjustBrightness == null) {
			itemHeadupAutoAdjustBrightness = new SettingItem();
			Object[][] nobject = { { R.string.hw_gm_close, R.string.hw_gm_open,},
					{ "8302A100", "8302A101",} };
			itemHeadupAutoAdjustBrightness.setItemDialogObject(nobject);
			itemHeadupAutoAdjustBrightness.setItemTitleRid(R.string.auto_adjust_brightness);
			itemHeadupAutoAdjustBrightness.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		HeadupList = addToSettingItem(HeadupList, itemHeadupAutoAdjustBrightness);
		//亮度-日间模式
		if (itemHeadupBrightnessDayMode == null) {
			itemHeadupBrightnessDayMode = new SettingItem();
			Object[][] nobject = { { R.string.space },
					{ "8302A2" } };
			itemHeadupBrightnessDayMode.setItemDialogObject(nobject);
			itemHeadupBrightnessDayMode.setItemTitleRid(R.string.brightness_day_mode);
			itemHeadupBrightnessDayMode.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			itemHeadupBrightnessDayMode.setItemIndexMax(100);
			itemHeadupBrightnessDayMode.setItemIndexMin(0);
			itemHeadupBrightnessDayMode.setItemIndexSetup(5);
		}

		HeadupList = addToSettingItem(HeadupList, itemHeadupBrightnessDayMode);
		//亮度-夜间模式
		if (itemHeadupBrightnessNightMode == null) {
			itemHeadupBrightnessNightMode = new SettingItem();
			Object[][] nobject = { { R.string.space },
					{ "8302A3" } };
			itemHeadupBrightnessNightMode.setItemDialogObject(nobject);
			itemHeadupBrightnessNightMode.setItemTitleRid(R.string.brightness_night_mode);
			itemHeadupBrightnessNightMode.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			itemHeadupBrightnessNightMode.setItemIndexMax(100);
			itemHeadupBrightnessNightMode.setItemIndexMin(0);
			itemHeadupBrightnessNightMode.setItemIndexSetup(5);
		}

		HeadupList = addToSettingItem(HeadupList, itemHeadupBrightnessNightMode);
		//高度
		if (itemHeadupHeight == null) {
			itemHeadupHeight = new SettingItem();
			Object[][] nobject = { { R.string.space },
					{ "8302A4" } };
			itemHeadupHeight.setItemDialogObject(nobject);
			itemHeadupHeight.setItemTitleRid(R.string.height);
			itemHeadupHeight.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			itemHeadupHeight.setItemIndexMax(50);
			itemHeadupHeight.setItemIndexMin(0);
			itemHeadupHeight.setItemIndexSetup(1);
		}

		HeadupList = addToSettingItem(HeadupList, itemHeadupHeight);

		if(itemHeightAdjustment == null ){
			itemHeightAdjustment = new SettingItem();
			String[][] nobject = {
					{ getStr(R.string.str_adjust_upward), getStr(R.string.str_adjust_down) },
					{ "", "",} };
			itemHeightAdjustment.setItemDialogStr(nobject);
			itemHeightAdjustment.setItemTitle(getStr(R.string.str_heads_up_height_adjustment));
		}

		HeadupList = addToSettingItem(HeadupList, itemHeightAdjustment);
		//全景触控 UI
		if (item_panoramic_touch_UI==null){
			item_panoramic_touch_UI = new SettingItem();
			String[][] str_pt_ui = {
					{ getStr(R.string.camera_out), getStr(R.string.camera_in) },
					{ "", "",} };
			item_panoramic_touch_UI.setItemDialogStr(str_pt_ui);
			item_panoramic_touch_UI.setItemTitle(getStr(R.string.str_panoramic_touch));
		}

		HeadupList = addToSettingItem(HeadupList, item_panoramic_touch_UI);
		//相机设置


		//
		if (HeadupMenu == null) {
			HeadupMenu = new MenuItem();
		}
		HeadupMenu.setMenuTitle(getStr(R.string.headup_display));
		HeadupMenu.setSettingItem(HeadupList);
		allMenu = addToMenu(allMenu, HeadupMenu);
	}

	private void readHeadupSet(byte[] pData, int size){
		if(pData[2] == (byte)0xA0){
			itemHeadup.setItemIndex(pData[3]);
		}
		if(pData[2] == (byte)0xA1){
			itemHeadupAutoAdjustBrightness.setItemIndex(pData[3]);
		}
		if(pData[2] == (byte)0xA2) {
			itemHeadupBrightnessDayMode.setItemIndex(pData[3]);
		}
		if(pData[2] == (byte)0xA3) {
			itemHeadupBrightnessNightMode.setItemIndex(pData[3]);
		}
		if(pData[2] == (byte)0xA4) {
			itemHeadupHeight.setItemIndex(pData[3]);
		}
	}

	// 0x22 面板旋钮
	private byte preKnobValue = 0x00;

	private void ReadKnobInfo(byte[] pData,int size) {
		if(pData[2] != 0x00){
			switch (pData[2]){
				case 0x10:
				case 0x14:
					goToOffset(1, OpandoraKeyIndex.KEY_VOL_ADD);
					break;
				case 0x20:
				case 0x24:
					goToOffset(1, OpandoraKeyIndex.KEY_VOL_DEC);
					break;
				case 0x30:
				case 0x34:
					goToOffset(1, OpandoraKeyIndex.KEY_SEEK_UP);
					break;
				case 0x40:
				case 0x44:
					goToOffset(1, OpandoraKeyIndex.KEY_SEEK_DOWN);
					break;
				default:
					break;
			}
		}else {
			int value = Util.getData(pData[3],2,7);
			if(Util.getData(pData[3],0,1) == 1){
				goToOffset(value, OpandoraKeyIndex.KEY_VOL_ADD);
			}else {
				goToOffset(value, OpandoraKeyIndex.KEY_VOL_DEC);
			}
		}

		preKnobValue = pData[3];
	}

	private boolean isLowType(){ //低配的判断
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_low
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_L_AUTO
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L_AUTO
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_low_AUTO
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_DACIA_DUSTER_M
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_DACIA_DUSTER_H
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_DACIA_DUSTER_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_18SM6_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_18QM6_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_20_24XM3_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_21_25ARKANA_EV_L
		        || CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE){
			return true;
		}
		return false;
	}

	@Override
	public IAir getAirBean() {
		if(air_obj==null)
		{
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

	private int dealWindMode(int data) {
		switch (data) {
			case 0x00:
				return 0;
			case 0x01:
				return MyContants.WM_UP;
			case 0x02:
				return MyContants.WM_PARALLEL;
			case 0x03:
				return MyContants.WM_UP_PARALLEL;
			case 0x04:
				return MyContants.WM_DOWN;
			case 0x05:
				return MyContants.WM_UP_DOWN;
			case 0x06:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x07:
				return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return 0;
	}

	private boolean isLowManualAir(){
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_low
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_L
		){
			return true;
		}
		return false;
	}

	private boolean isLowAutoAir(){
		if ( CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_L_AUTO
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L_AUTO
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_low_AUTO){
			return true;
		}
		return false;
	}

	private boolean isKoleos(){
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_mid
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_16_Kadjar_LOW
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_mid_AUTO
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_low
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_low_AUTO){
			return true;
		}
		return false;
	}

	private boolean isCLIO5(){
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_M
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_H
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_L_AUTO
		){
			return true;
		}
		return false;
	}

	/**
	 * 土耳其 16~18 款 MEGANE4（22 款 KOLEOS）
	 * @return
	 */
	private boolean isMegane4(){
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_M
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_H
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L_AUTO){
			return true;
		}
		return false;
	}

	/**
	 * 土耳其 16~18 款 KADJAR（22 款 KADJAR）
	 * @return
	 */
	private boolean isKADJAR(){
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_KADJAR_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_KADJAR_M
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_KADJAR_H
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_22KADJAR_M){
			return true;
		}
		return false;
	}

	/**
	 * 土耳其 22 款 DACIA_DUSTER（22 款 EXPRESS、俄罗斯 20 款 ARKANA）
	 */
	private boolean isDuster(){
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_DACIA_DUSTER_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_DACIA_DUSTER_M
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_22_DACIA_DUSTER_H
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_22_DUSTER){
			return true;
		}
		return false;
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_heads_up_height_adjustment))){
			if(which == 0){
				sendStringCmd("8302A501");
				sendStringCmd("8302A500");
			}else {
				sendStringCmd("8302A502");
				sendStringCmd("8302A500");
			}
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.WarningToneMode))){
			iSettingItem.setItemIndex(which);
			mSharedPreferencesUtil.put("type_raise_voice", which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
	}

	private UIEQDataInfo mEqDataInfo = null;
	@Override
	public Object getPageDataInfo() {
		return mEqDataInfo;
	}

	private void initEQ(){
		if (mEqDataInfo == null) {
			mEqDataInfo = new UIEQDataInfo();
			//
			mEqDataInfo.m_bMaxBass = 18;
			mEqDataInfo.m_bMaxTre = 18;
			mEqDataInfo.m_bMaxBalance = 11;

			mEqDataInfo.m_bMinTre = 0;
			mEqDataInfo.m_bMinBass = 0;
			mEqDataInfo.m_bMinBalance = 0;


			mEqDataInfo.m_bMaxCurrVol = 40;
			mEqDataInfo.m_bMedCurrVol = 20;

			mEqDataInfo.title_sourround="Bose Centerpoint";
			mEqDataInfo.title_onOffTemp = "Bose AudioPilot";
			mEqDataInfo.m_bHaveOnOffTemp = false;
			mEqDataInfo.m_bHaveSurroundSound = false;
			mEqDataInfo.m_bHaveReset=false;
			mEqDataInfo.m_bHaveBoom=false;//是否有重低音
			mEqDataInfo.m_bHaveMid = false;//没有中音
			mEqDataInfo.m_bHaveSpeedOfLinkage = false;
			mEqDataInfo.m_bHaveALC = false;
			mEqDataInfo.m_bHaveVol = true;
			mEqDataInfo.m_bHaveMute = false;
			mEqDataInfo.setOnClickInterface(new EqPageOnClick());
		}
	}

	class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[0x04];
			data[0] = (byte) 0x83;
			data[1] = (byte) 0x02;
			switch (v.getId()) {
				case R.id.btn_balance_up:
					data[2] = (byte) 0xE5;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_balance_down:
					data[2] = (byte) 0xE5;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_balance_right:
					data[2] = (byte) 0xE4;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_balance_left:
					data[2] = (byte) 0xE4;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_vol_add:
					data[2] = (byte) 0xE1;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_vol_sub:
					data[2] = (byte) 0xE1;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_bass_add:
					data[2] = (byte) 0xE2;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_bass_sub:
					data[2] = (byte) 0xE2;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_treb_add:
					data[2] = (byte) 0xE3;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_treb_sub:
					data[2] = (byte) 0xE3;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					break;
				default:
					break;
			}
		}
	}
	private boolean prama360Video=false;
	@Override
	public void deal360() {
		if (prama360Video==false){
			prama360Video=true;
			sendStringCmd("8302B101");
			handle360Video(prama360Video);
		}else {
			prama360Video=false;
			sendStringCmd("8302B100");
			handle360Video(prama360Video);
		}

	}
}
