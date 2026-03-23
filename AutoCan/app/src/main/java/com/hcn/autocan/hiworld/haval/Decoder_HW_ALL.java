package com.hcn.autocan.hiworld.haval;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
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
import com.hcn.autocan.hiworld.jeep.EQDataInfo;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.HCNConstants;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.util.Utility;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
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
import android.widget.RelativeLayout;
import com.hcn.common.*;
import com.hcn.util.VoiceCtrlContants;

/**
 * @author lhr
 *2018-09-30
 * CCP002  威驰全兼容协议
 * 13~16H6，
 * 18M6,
 * 14~19H6运动版，
 * 17~20H6，
 * 19H6 Coupe,
 * 19款F7,
 * 长城风骏7,
 * 长城炮
 * 金刚炮
 */
public class Decoder_HW_ALL extends CanDataBaseDecorder{
	private String TAG=MyContants.TAG+"haval H6-->";
	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	//private FrontRadarWindow mRadarView = null;
	ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();
	private RadarOnClick mRadarOnClick = null;

	private  CanData_Haval mCanbusData;
	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_wind_up,
	};

	int [] VISIBLE_ID= {
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
	};


	int [] AIR_INVISIBLE_ID_JOLION = {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_wind_up,
	};

	int [] VISIBLE_ID_JOLION = {
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_ion,
	};

	int[][] menu_setting_info = {
			{ R.drawable.can_setting, R.string. main_canset},
			{ R.drawable.can_info, R.string. main_carinfo },
	};
	int[][] menu_setting_info_eq = {
			{ R.drawable.can_setting, R.string. main_canset},
			{ R.drawable.can_info, R.string. main_carinfo },
			{ R.drawable.can_eq, R.string. main_caneq },
	};
	int[][] menu_set_info_air_360 = {
			{ R.drawable.can_setting, R.string. main_canset},
			{ R.drawable.can_info, R.string. main_carinfo },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_panorama, R.string.panoram},
	};
	int[][] menu_set_info_360 = {
			{ R.drawable.can_setting, R.string. main_canset},
			{ R.drawable.can_info, R.string. main_carinfo },
			{ R.drawable.can_panorama, R.string.panoram},
	};
	int[][] menu_air_info = {
			{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_info, R.string.main_carinfo},
	};

	int[][] menu_air_info_setting = {
			{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_setting, R.string. main_canset},
	};

	@Override
	public int[][] getMainMenuItemData() {
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_16){
			return menu_set;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_18_SPORT
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18_M6){
			return menu_setting_info;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_19_CP
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_19_F7
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_19_F7_NO_SEAT
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_CCP002_20H6
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GREAT_WALL_KingKongCannon
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_19F7X){
			return menu_set_info_air_360;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_FENGJUN7){
			return menu_air_info;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_H2) {
			return menu_air_info_setting;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_17_18H6_Coupe){
			return menu_set_info_360;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_15_16H6_Coupe){
			return menu_setting_info_eq;
		}
		return menu_set_air_info;
	}

	public Decoder_HW_ALL(Context mContext) {
		super(mContext);
		air_obj=new AIR();

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_JOLION);
			air_obj.setVisibleID(VISIBLE_ID_JOLION);
		}else {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
			air_obj.setVisibleID(VISIBLE_ID);
		}
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
		//全景360
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_19_CP
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_19_F7
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_19_F7_NO_SEAT
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_17_18H6_Coupe
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_20H6
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_H2S
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_H4
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_GREAT_WALL_KingKongCannon
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_19F7X){
			mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION) {
				mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right).setVisibility(View.VISIBLE);
                Button tempBtn = mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
				tempBtn.setTextSize(18.0f);
				tempBtn.setText(getStr(R.string.str_modified_video_switch));
				mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set).setVisibility(View.VISIBLE);
				Button tempVersion = mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
				tempVersion.setTextSize(20.0f);
				tempVersion.setText(getStr(R.string.str_modified_video_reset));
			}else {
				mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right).setVisibility(View.GONE);
				mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set).setVisibility(View.GONE);
			}
			/*
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
			*/
			imgv= (ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
			imgv.setImageResource(R.drawable.cam_no_line);

			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {

				@Override
				public void OnTouch(View v, MotionEvent  event) {
					switch(event.getAction())
					{
						case MotionEvent.ACTION_DOWN:
							layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
							layout_360_ctrl.setVisibility(View.VISIBLE);
							layout_360_ctrl=null;
							imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
							imgv.setVisibility(View.VISIBLE);
							ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
							camera_close.setVisibility(View.VISIBLE);
							camera_close=null;
							myHandler.removeMessages(DISMISS_ICON);
							myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
							break;
						case MotionEvent.ACTION_MOVE:

							break;
						case MotionEvent.ACTION_UP:

							break;
					}

				}
			});

		}

		if (mCanbusData == null) {
			mCanbusData = new CanData_Haval();
		}
		if(CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_HAVAL_FENGJUN7) {
			initSetting();
		}
		if (mEqDataInfo == null) {
			mEqDataInfo = new EQDataInfo();
			mEqDataInfo.m_bMaxCurrVol = 39;
			mEqDataInfo.m_bMaxBalance = 21;
			mEqDataInfo.m_bMaxTre = 20;
			mEqDataInfo.m_bMaxBass = 20;
			mEqDataInfo.m_bMaxMid = 20;
			mEqDataInfo.m_bHaveMute = false;
			mEqDataInfo.m_bHaveSpeedOfLinkage = true;
			mEqDataInfo.m_bHaveSurroundSound = true;
			mEqDataInfo.title_sourround=getStr(R.string.hw_haval_hr);
			mEqDataInfo.setOnClickInterface(new EqPageOnClick());
		}
		initSetting();

		//发送车型
		mHandler.postDelayed(
				new Runnable() {
					@Override
					public void run() {
						sendCarType();
					}
				}
				, 2000);
	}

	private void sendCarType() {
		byte[] cmd = new byte[4];
		cmd[0] = 0x02;
		cmd[1] = 0x24;
		cmd[3] = 0x11;
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_19_CP){
			cmd[2] = 0x08;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_16
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18_M6
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_18_SPORT){
			cmd[2] = 0x02;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_17
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_20H6
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_CCP002_H2S
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_CCP002_H4){
			cmd[2] = 0x05;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_19_F7){
			cmd[2] = 0x09;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_FENGJUN7){
			cmd[2] = 0x0A;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_15_16H6_Coupe){
			cmd[2] = 0x03;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_17_18H6_Coupe){
			cmd[2] = 0x07;
		} else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_H2){
			cmd[2] = 0x01;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_19_F7_NO_SEAT){
			cmd[2] = 0x0B;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GREAT_WALL_CANNON){
			cmd[2] = 0x0C;
		} else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_GREAT_WALL_KingKongCannon){
			cmd[2] = 0x0D;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_H6_KEEP ){
			cmd[2] = 0x0E;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION ){
			cmd[2] = 0x0F;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_19F7X){
			cmd[2] = 0x10;
		} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_23_24Great_Wall_Cannon){
			cmd[2] = 0x11;
		} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21_24M6Plus){
			cmd[2] = 0x12;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION_VideoBox_Keep){
			cmd[2] = 0x40;
		}else {
			return;
		}
		sendCmdToCan(cmd, cmd.length);
	}

	@Override
	public void RequestData() {

	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanData_Haval();
		}
		return mCanbusData;
	}

	private byte [] carinfoArr=null;
	private byte [] pannelArr=null;
	private byte [] airArr=null;
	private byte [] knobArr=null;
	private byte [] rightVArr=null;
	private byte [] eqArr=null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[1])
		{
			case (byte) 0xA6:
				if(!Util.checkDiff(pData,eqArr,pData[0],2))
				{
					return false;
				}
				ReadEqInfo(pData,size);
				eqArr=pData;
				break;
			case 0x11:
				if(!Util.checkDiff(pData,carinfoArr,pData[0],2))
				{
					return false;
				}
				ReadCarInfo(pData,size);
				carinfoArr=pData;
				break;
			case 0x12:
				ReadDoorInfo(pData, size);
				break;
			case 0x21:
				if(!Util.checkDiff(pData,pannelArr,pData[0],2))
				{
					return false;
				}
				pannelArr=pData;
				release_type=2;
				if((pData[3] & 0xff) == 1){
					panelClick(pData[2] & 0xFF);
					press_type=2;
				}else if((pData[3] & 0xff) == 0){
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x22:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_FENGJUN7) {
					return false;
				}

				if(!Util.checkDiff(pData,knobArr,pData[0],2))
				{
					return false;
				}
				knobArr=pData;
				ReadKnob(pData, size);
				break;
			case 0x31:
				if(!Util.checkDiff(pData,airArr,pData[0],2))
				{
					return false;
				}
				ReadAirInfo(pData, size);
				airArr=pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				if(Util.getData(pData[5],7,7) == 1){ //新增空调弹出或者释放
					Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
				}
				break;
			case 0x32:
				ReadCarMsg(pData, size);
				break;
			case 0x41:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_FENGJUN7){
					return false;
				}
				ReadRadarInfo(pData, size);
				break;
			case (byte) 0xF0:
				updateVersionInfo(mCanbusData,pData, size);
				break;
			case (byte) 0xE8:
				readCameraState(pData, size);
				if(!Util.checkDiff(pData,rightVArr,pData[0],2))
				{
					return false;
				}
				//取消机型校验，统一由 右视标志位处理
				ReadRightVideo(pData, size);
				rightVArr=pData;

				//协议备注 ：20款H6 才有 以下设置项
				Read360SettingInfo(pData, size);
				break;
			case 0x67:
			case 0x68:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_FENGJUN7) {
					return false;
				}
				ReadSettingInfo(pData,size);
				break;
			case (byte) 0xAD:
				break;
		}

		return false;
	}

	private void Read360SettingInfo(byte[] pData, int size) {
		if(Util.getData(pData[2],0,1)>=0&&Util.getData(pData[2],0,1)<=2) {
			item_avm_auto_active.setItemIndex(Util.getData(pData[2], 0, 1));
		}
		item_radar_show.setItemIndex(Util.getData(pData[2],4,4));
		if(Util.getData(pData[2],2,3)>=0&&Util.getData(pData[2],2,3)<=2) {
			item_car_membrance_color.setItemIndex(Util.getData(pData[2],2,3));
		}
		item_avm_work_mode.setItemIndex(Util.getData(pData[2],5,5));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(pData[1]==0x67)
		{
			item_6C03.setItemIndex(Util.getData(pData[2],6,7) - 1);
			item_6C04.setItemIndex(Util.getData(pData[2],5));
			item_sport_mode.setItemIndex(Util.getData(pData[2],0,1));
			if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GREAT_WALL_KingKongCannon
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION){
				item_follow_home.setItemIndex(Util.getData(pData[3], 5, 7));
			}else {
				item_follow_home.setItemIndex(Util.getData(pData[3], 5, 7)-1);
			}
			if(Util.getData(pData[3], 2, 4)<=5&Util.getData(pData[3], 2, 4)>0)
			{
				item_top_light_time.setItemIndex(Util.getData(pData[3], 2, 4)-1);
			}

			if(Util.getData(pData[3], 0, 1)<=4&Util.getData(pData[3], 0, 1)>0)
			{
				item_save_time.setItemIndex(Util.getData(pData[3], 0, 1)-1);
			}
		}

		if(pData[1]==0x68)
		{
			item_las_emergencyLane_hold.setItemIndex(Util.getData(pData[2], 7, 7));
			item_las_center_hold.setItemIndex(Util.getData(pData[2], 6, 6));
			item_las_load_keeping.setItemIndex(Util.getData(pData[2], 5, 5));
			item_lane_offset_warn.setItemIndex(Util.getData(pData[2], 4, 4));
			item_traffic_msg.setItemIndex(Util.getData(pData[2], 3, 3));
			item_fatigue_drive_tips.setItemIndex(Util.getData(pData[2], 2, 2));
			item_mirror.setItemIndex(Util.getData(pData[2], 1, 1));
			item_smart_start.setItemIndex(Util.getData(pData[2], 0, 0));
			item_save_collition_assist.setItemIndex(Util.getData(pData[3], 7, 7));
			item_padestrian_assist.setItemIndex(Util.getData(pData[3], 6, 6));
			item_system_reverse_side.setItemIndex(Util.getData(pData[3], 0, 0));

			if(Util.getData(pData[3], 4, 5)>=0&&Util.getData(pData[3], 4, 5)<=2) {
				item_warn_sensity.setItemIndex(Util.getData(pData[3], 4, 5));
			}
			item_merge_line_assist.setItemIndex(Util.getData(pData[3], 3, 3));
			item_backcar_side_assist.setItemIndex(Util.getData(pData[3], 2, 2));
			item_open_door_warn.setItemIndex(Util.getData(pData[3], 1, 1));
			//仪表颜色？
			if(Util.getData(pData[4], 0, 1)>=0&&Util.getData(pData[4], 0, 1)<=2) {
				item_meter_color.setItemIndex(Util.getData(pData[4], 0, 1));
			}
			item_meter_brightness.setItemIndex(Util.getData(pData[4], 4, 7));
			item_emergency_brake_switch.setItemIndex(Util.getData(pData[5], 5, 5));
			item_swap_radar.setItemIndex(Util.getData(pData[6], 7, 7));

			item_6D1F.setItemIndex(Util.getData(pData[4],2));
			item_6D20.setItemIndex(Util.getData(pData[6],6));
			item_6D21.setItemIndex(Util.getData(pData[7],5,7));
			item_6D23.setItemIndex(Util.getData(pData[7],4));
			item_6D24.setItemIndex(Util.getData(pData[7],3));
			item_6D25.setItemIndex(Util.getData(pData[7],2));
			item_6D22.setItemIndex(Util.getData(pData[7],0,1));
			//雨量光感
			item_rain_light.setItemIndex(Util.getData(pData[5], 1, 1));
			item_pull_car.setItemIndex(Util.getData(pData[5], 0, 0));

			item_system_collision_warning.setItemIndex(Util.getData(pData[5], 4, 4));
			item_las_warning_sensitivity.setItemIndex(Util.getData(pData[5], 2, 3));

			item_6D1C.setItemIndex(Util.getData(pData[6],0, 2));
			item_6D1D.setItemIndex(Util.getData(pData[6],3));
			item_6D1E.setItemIndex(Util.getData(pData[6],4,5) - 1);
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadCarMsg(byte[] pData, int size) {
		// TODO Auto-generated method stub
		float volt=Util.floatCutOne(Util.get1byteToShort(pData[8])*0.1f);
		mCanbusData.setVolt(volt);

		float liquid_temp=Util.floatCutOne(Util.get1byteToShort(pData[11])-40);
		mCanbusData.setLiquid_temp(liquid_temp);

		float gear_temp=Util.floatCutOne(Util.get1byteToShort(pData[14]));
		mCanbusData.setGear_temp(gear_temp);

		float rotation=Util.floatCutOne(Util.get2byteToInt(pData[4], pData[5]));
		mCanbusData.setRotation(rotation);

		float speed=Util.floatCutOne(Util.get2byteToInt(pData[6], pData[7]));
		mCanbusData.setSpeed(speed);


		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void Read360Info(byte[] pData, int size) {
		// TODO Auto-generated method stub

		mCanbusData.setSet_360(pData[4]);

		if(mCanbusData.getStatus_360()==0)
		{
			handle360Video(false);
		}else if(mCanbusData.getStatus_360()==1)
		{
			handle360Video(true);
		}

	}

	int old_knob=0;
	private void ReadKnob(byte[] pData, int size) {
		// TODO Auto-generated method stub

		switch(pData[2])
		{
			case 1:
				if(pData[3]-old_knob>0)
				{
					old_knob=Math.abs(pData[3]-old_knob);
					goToOffset(old_knob,  OpandoraKeyIndex.KEY_VOL_ADD);
				} else if(pData[3]-old_knob<0)
				{
					old_knob=Math.abs(pData[3]-old_knob);
					goToOffset(old_knob ,  OpandoraKeyIndex.KEY_VOL_DEC);
				}

				break;
			case 2:
			case 3:
			case 4:
			case 5:
				//正旋
				if(pData[3]-old_knob>0){
					old_knob=Math.abs(pData[3]-old_knob);
					goToOffset(old_knob,  OpandoraKeyIndex.KEY_SMART_CCW);
				}
				else if(pData[3]-old_knob<0) {
					old_knob=Math.abs(pData[3]-old_knob);
					goToOffset(old_knob,  OpandoraKeyIndex.KEY_SMART_CW);
				}
				break;

		}
		old_knob=pData[3];
	}
	private void panelClick(int keyCode ) {
		// TODO Auto-generated method stu
		if(mCurrentSWCKeyCode != 0
				||mbSWCLongPress==true){
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch(keyCode){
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
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x17:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x18:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x19:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x1A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x20:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x24:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x28:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x2A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x2C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x2F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x33:
				mCurrentSWCKeyCode=K_BAND;
				break;
			case 0x34:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x35:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x37:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x39:
				mCurrentSWCKeyCode = K_BACKLIGHT;//off screen
				break;
			case 0x40:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x41:
				//协议自定义按键 定义为 设置
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
				break;
			case 0x42:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x61:
				//原车设置  2021-11-01
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			default:
				break;
		}
	}
	@Override
	public void goToOffset(int counter,int keyCode)
	{
		for(int i=0;i<counter;i++)
		{
			PerformSWCKey(keyCode);
		}
	}
	//车门数据有变化才刷新
	int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size)
	{
		mDoorView.mFront=Util.getData(pData[4],2,2);
		mDoorView.mFrontLeft=Util.getData(pData[4],7,7);
		mDoorView.mFrontRight=Util.getData(pData[4],6,6);
		mDoorView.mRear=Util.getData(pData[4],3,3);
		mDoorView.mRearLeft=Util.getData(pData[4],5,5);
		mDoorView.mRearRight=Util.getData(pData[4],4,4);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0 ) {
			mDoorView.HideMsg();
		} else {
			if(old_door_data!=Util.getData(pData[4], 2, 7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data=Util.getData(pData[4], 2, 7);
	}

	private void ReadCarInfo(byte[] pData, int size) {
		//方控
		release_type=1;
		if((pData[5] & 0xff) == 1){
			press_type=1;
			handleSWCPress(pData[4] & 0xFF);
		}else{
			handleSWCRelease(mCurrentSWCKeyCode);
		}

		//为了做到兼容，不管带不带360 都显示动态轨迹。客户可以手动隐藏 动态轨迹
		readAngleInfo(pData[8], pData[9]);
	}
	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_17
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_20H6
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_19_CP
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_H2S
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_H4
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_KEEP)
		{
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2],4);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],4);
			mRadarVedioView.mRearMidRight =getRadarLevel(pData[4],4);
			mRadarVedioView.mRearRight =getRadarLevel(pData[5],4);
			mRadarView.mRearLeft = getRadarLevel(pData[2],4);
			mRadarView.mRearMidLeft = getRadarLevel(pData[3],4);
			mRadarView.mRearMidRight =getRadarLevel(pData[4],4);
			mRadarView.mRearRight =getRadarLevel(pData[5],4);

			mRadarVedioView.mFrontLeft = getRadarLevel(pData[6],4);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[7],4);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[8],4);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[9],4);
			mRadarView.mFrontLeft = getRadarLevel(pData[6],4);
			mRadarView.mFrontMidLeft = getRadarLevel(pData[7],4);
			mRadarView.mFrontMidRight =getRadarLevel(pData[8],4);
			mRadarView.mFrontRight = getRadarLevel(pData[9],4);

		}else {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2],3);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],7);
			mRadarVedioView.mRearMidRight =getRadarLevel(pData[4],7);
			mRadarVedioView.mRearRight =getRadarLevel(pData[5],3);
			mRadarView.mRearLeft = getRadarLevel(pData[2],3);
			mRadarView.mRearMidLeft = getRadarLevel(pData[3],7);
			mRadarView.mRearMidRight =getRadarLevel(pData[4],7);
			mRadarView.mRearRight =getRadarLevel(pData[5],3);

			mRadarVedioView.mFrontLeft = getRadarLevel(pData[6],3);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[7],5);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[8],5);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[9],3);
			mRadarView.mFrontLeft = getRadarLevel(pData[6],3);
			mRadarView.mFrontMidLeft = getRadarLevel(pData[7],5);
			mRadarView.mFrontMidRight =getRadarLevel(pData[8],5);
			mRadarView.mFrontRight = getRadarLevel(pData[5],9);
		}

		if(pData[12]==1)
		{
			mCanbusData.setShow_radar(1);
			if(!mRadarView.getShow()){
				mRadarView.RefreshWithoutTimeout();
			}
		}else {
			mCanbusData.setShow_radar(0);
			if(mRadarView.getShow()){
				mRadarView.HideMsg();
			}
		}
		// 16 H 6 才有雷达开关。
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_16
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_19_CP
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_19_F7
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_19_F7_NO_SEAT
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_GREAT_WALL_CANNON
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_GREAT_WALL_KingKongCannon
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_19F7X)
		{
			radar_Handler.sendEmptyMessage(SHOW_RADAR);
		}

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
		else {
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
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

	private int getRadarLevel(int data,int level){
		int radarData = 0;
		radarData=data&0xff;
		int level_temp=0;

		if(radarData==0)
		{
			level_temp=8;
		}
		switch(level)
		{
			case 4:
				if(radarData==1)
				{
					level_temp=7;
				}else if(radarData==2)
				{
					level_temp=5;
				}else if(radarData==3)
				{
					level_temp=3;
				}else if(radarData==4)
				{
					level_temp=1;
				}

				break;
			case 5:
				if(radarData==1)
				{
					level_temp=7;
				}else if(radarData==2)
				{
					level_temp=5;
				}else if(radarData==3)
				{
					level_temp=3;
				}else if(radarData==4)
				{
					level_temp=2;
				} else if(radarData==5)
				{
					level_temp=1;
				}
				break;
			case 3:
				if(radarData==1)
				{
					level_temp=7;
				}else if(radarData==2)
				{
					level_temp=4;
				}else if(radarData==3)
				{
					level_temp=1;
				}
				break;
			case 7:
				Log.i(TAG, "radar data"+radarData);
				if(radarData<8)
				{
					level_temp=8-radarData;
				}
				Log.i(TAG, "level temp "+level_temp);
				break;
		}

		return level_temp;
	}

	/**
	 * @param pData
	 * @param size
	 */
	int  old_outdoor_data=0;
	int temp_unit=1;
	private void ReadAirInfo(byte[] pData, int size) {

		air_obj.airPower(Util.getData(pData[2],6,6));
//		air_obj.ACMax(Util.getData(pData[2],5,5));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.AC(Util.getData(pData[2],0,1));

		air_obj.autoMode(Util.getData(pData[3], 3, 3));
		if(Util.getData(pData[3],4,4)==0) {
			air_obj.cycleMode(1);
		}else if(Util.getData(pData[3],4,4)==1) {
			air_obj.cycleMode(2);
		}

		air_obj.frontDisFog(Util.getData(pData[4],4,4));
		air_obj.rearDisFog(Util.getData(pData[4],5,5));

		air_obj.rightChairHeat(Util.getData(pData[4],2,3));
		air_obj.leftChairHeat(Util.getData(pData[4],0,1));
		air_obj.rightChairWind(Util.getData(pData[5],2,3));
		air_obj.leftChairWind(Util.getData(pData[5],0,1));

		air_obj.windMode(dealWindMode( pData[6]));
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_17
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_20H6
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_H6_KEEP )
		{
			air_obj.windLevelMax(7);
		}else
		{
			air_obj.windLevelMax(8);
		}

		air_obj.windLevel( pData[7] );


		if((pData[8]&0xFF) == 0xFE){
			air_obj.setLeftTemp( "LOW");
		}else if((pData[8]&0xFF) == 0xFF){
			air_obj.setLeftTemp( "HI");
		}else{
			float   temp=  (float) (Util.get1byteToShort(pData[8])*0.5f);
			air_obj.setLeftTemp( ""+temp+"℃");
		}

		if((pData[9]&0xFF) == 0xFE) {
			air_obj.setRightTemp( "LOW");
		}else if((pData[9]&0xFF) == 0xFF){
			air_obj.setRightTemp( "HI");
		}else{
			float   temp=  (float) (Util.get1byteToShort(pData[9])*0.5f);
			air_obj.setRightTemp( ""+temp+"℃");
		}

		int outdoorTemp=(int) (Util.get1byteToShort(pData[13])*0.5-40);
		int outdoorData=Util.get1byteToShort(pData[13]);
		if(outdoorData!=old_outdoor_data)
		{
			mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
					+ mServiceContext.getString(R.string.Centigrade);
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			old_outdoor_data=outdoorData;
			return;
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION) {
			item_air_comfort.setItemIndex(Util.getData(pData[3], 1, 2));
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
		}
		air_obj.setIon(Util.getData(pData[3],0));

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
	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0
				||mbSWCLongPress==true){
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
				//复合键 普通模式 则语音。来电则接听
				if( BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}
				break;
			case 0x06:
				//复合键 来电则接听。普通模式则挂断
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x09://下一曲，菜单右
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x08://上一曲，菜单左
			case 0x0E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0C:
			case 0x2C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			default:
				mCurrentSWCKeyCode = 0;
				break;
		}

	}

	/**
	 * 按下的方控和释放的方控类型 不一致 则return。
	 * 1:为 方控。
	 * 2:为 面板。
	 */
	private int press_type=-1;
	private int release_type=-1;

	@Override
	public void handleSWCRelease(int keycode) {

		if(mCurrentSWCKeyCode == 0
				||this.press_type!=release_type){
			return;
		}

		if(!mbSWCLongPress){
			if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER){
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			}else{
				PerformSWCKey(mCurrentSWCKeyCode);
			}
		}
		mbSWCLongPress = false;
		mHandler.removeMessages(SWC_LONG_PRESS);
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
		press_type=-1;
		release_type=-1;
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	private int dealWindMode(int data)
	{
		switch(data)
		{
			case 0x00:
				return 0;
			case 0x01:
				return MyContants.WM_PARALLEL;
			case 0x02:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x03:
				return MyContants.WM_DOWN;
			case 0x04:
				return MyContants.WM_UP_DOWN;
		}
		return 0;
	}
	@Override
	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
	}

	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 * 右视不显示轨迹
	 * @param dataH,dataL
	 */
	private void readAngleInfo(byte dataH,byte dataL) {

		if(mCanbusData.getRightVideo()==1)
		{
			CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
			return ;
		}

		int eps = 0;
		int direction = 0;
		eps =(int) (( (dataH&0xff)*256+Util.get1byteToShort(dataL)) );

		if(Util.getData(dataH, 7, 7)==1)
		{
			direction = 1;
			eps=(65535-eps);
			eps=eps/100;
		}else
		{
			direction = -1;
			eps=eps/100;
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	@Override
	public IAir getAirBean()
	{
		if(air_obj==null)
		{
			air_obj=new AIR();
		}
		return air_obj;
	}

	@Override
	public CanAirWindowDisp getAirWindow()
	{
		if(mAirView==null)
		{
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub

	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub

	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte[] cmdByte = new byte[4];
		cmdByte[0]=(byte) 0x02;
		cmdByte[1]=(byte) 0x3D;
		cmdByte[2]=0x00;
		cmdByte[3]=0x00;
		switch(v.getId())
		{
			case R.id.air_set_air_off_on:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x01;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x01;
					cmdByte[3]=0x01;
				}

				break;

			case R.id.air_set_ac:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x02;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x02;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_auto:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x04;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x04;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_dual:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x29;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x29;
					cmdByte[3]=0x01;
				}
				break;

			case R.id.air_set_fornt_heat:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x05;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x05;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_back_heat:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x06;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x06;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_cycle_btn:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x07;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x07;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_down:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x1D;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x1D;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_palle:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x1A;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x1A;
					cmdByte[3]=0x01;
				}
				break;

			case R.id.air_set_fan_add:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x0B;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x0B;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_fan_dec:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x0C;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x0C;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_left_t_add:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x0D;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x0D;
					cmdByte[3]=0x01;
				}
				break;

			case R.id.air_set_left_t_dec:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x0E;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x0E;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_right_t_add:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x0F;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x0F;
					cmdByte[3]=0x01;
				}
				break;

			case R.id.air_set_right_t_dec:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x10;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x10;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_pall_down:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x1B;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x1B;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_up_down:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x1C;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x1C;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_left_heat: //2021-11-01
			case R.id.air_set_left_heat_rear:
				if(event.getAction() == MotionEvent.ACTION_UP){
					cmdByte[2] = 0x11;
					cmdByte[3] = 0x00;
				}else if(event.getAction() == MotionEvent.ACTION_DOWN){
					cmdByte[2] = 0x11;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_heat:
			case R.id.air_set_right_heat_rear:
				if(event.getAction() == MotionEvent.ACTION_UP){
					cmdByte[2] = 0x12;
					cmdByte[3] = 0x00;
				}else if(event.getAction() == MotionEvent.ACTION_DOWN){
					cmdByte[2] = 0x12;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_left_chair_wind:
			case R.id.air_set_left_chair_wind_rear:
				if(event.getAction() == MotionEvent.ACTION_UP){
					cmdByte[2] = 0x17;
					cmdByte[3] = 0x00;
				}else if(event.getAction() == MotionEvent.ACTION_DOWN){
					cmdByte[2] = 0x17;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_chair_wind:
			case R.id.air_set_right_chair_wind_rear:
				if(event.getAction() == MotionEvent.ACTION_UP){
					cmdByte[2] = 0x18;
					cmdByte[3] = 0x00;
				}else if(event.getAction() == MotionEvent.ACTION_DOWN){
					cmdByte[2] = 0x18;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_ion:
				if(event.getAction() == MotionEvent.ACTION_UP){
					cmdByte[2] = 0x4E;
					cmdByte[3] = 0x00;
				}else if(event.getAction() == MotionEvent.ACTION_DOWN){
					cmdByte[2] = 0x4E;
					cmdByte[3] = 0x01;
				}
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
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		//acc 上电时，发送时间信息。
		if(AccOn==1)
		{
			sendTimeInfo();
			sendCarType();
		}
	}
	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		sendTimeInfo();
		time = new Time();
		time.setToNow();
		if(time.second % 5 == 0){
			sendCarType();
		}

	}

	Calendar calendar = null;
	Time time = null;
	int old_minute=-1;
	private void sendTimeInfo()
	{
		ContentResolver cv = null;
		String strTimeFormat =  null;
		time = new Time();
		time.setToNow();
		if(old_minute==time.minute)
		{
			calendar=null;
			time=null;
			return;
		}
		calendar = Calendar.getInstance();
		cv = CanApp.GetInstance().getContentResolver();
		strTimeFormat =  android.provider.Settings.System.getString(cv,
				android.provider.Settings.System.TIME_12_24);

		byte []srcCmd=new byte[12];
		for(int index=0;index<srcCmd.length;index++)
		{
			srcCmd[index]=0x00;
		}
		srcCmd[0] = 0x0A;
		srcCmd[1] = (byte) 0xCB;
		srcCmd[3]=(byte) time.hour;
		srcCmd[4]=(byte) time.minute;
		if(strTimeFormat != null && strTimeFormat.equals("24"))
		{
			srcCmd[7]=0x01;
		}else
		{
			srcCmd[7]=0x00;
		}
		if(calendar.get(Calendar.YEAR)-2000>0)
		{
			srcCmd[8]=(byte) (calendar.get(Calendar.YEAR)-2000);
		}
		srcCmd[9]=(byte) (calendar.get(Calendar.MONTH)+1);
		srcCmd[10]=(byte) calendar.get(Calendar.DATE);

		old_minute=time.minute;
		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd=null;
		calendar=null;
		strTimeFormat=null;
		time=null;
		cv=null;
	}

	private final static int SHOW_RADAR=1;
	RelativeLayout relLayout=null;

	Handler radar_Handler=new Handler()
	{
		@Override
		public void handleMessage(Message msg) {
			// TODO Auto-generated method stub
			super.handleMessage(msg);
			switch(msg.what)
			{
				case SHOW_RADAR:
					relLayout=(RelativeLayout)mRadarVedioView.getLayout().findViewById(R.id.radar_right_show_layout);
					if(mCanbusData.getShow_radar()==1)
					{
						relLayout.setVisibility(View.VISIBLE);
					}else
					{
						relLayout.setVisibility(View.GONE);
					}
					relLayout=null;
					break;
			}
		}
	};

	ISettingItem item_6C03 = new SettingItem();
	ISettingItem item_6C04 = new SettingItem();
	//伴我回家
	ISettingItem item_follow_home =new SettingItem();
	//顶灯延时时间设定
	ISettingItem item_top_light_time =new SettingItem();
	//节电设置
	ISettingItem item_save_time =new SettingItem();
	//运动模式
	ISettingItem item_sport_mode = new SettingItem();

	// 顺序与 0x6D 指令处对应
	//后视镜折叠
	ISettingItem item_mirror =new SettingItem();
	//智能启停
	ISettingItem item_smart_start =new SettingItem();
	// 疲劳驾驶提醒
	ISettingItem item_fatigue_drive_tips=new SettingItem();
	// 碰撞安全辅助
	ISettingItem item_save_collition_assist=new SettingItem();
	//行人安全辅助
	ISettingItem item_padestrian_assist=new SettingItem();
	// 预警灵敏度
	ISettingItem item_warn_sensity=new SettingItem();
	// 车道偏移预警
	ISettingItem item_lane_offset_warn=new SettingItem();
	// 交通标志信息
	ISettingItem item_traffic_msg=new SettingItem();
	// 并线辅助
	ISettingItem item_merge_line_assist=new SettingItem();
	//倒车侧向辅助
	ISettingItem item_backcar_side_assist=new SettingItem();
	// 开门预警
	ISettingItem item_open_door_warn=new SettingItem();
	//仪表颜色
	ISettingItem item_meter_color=new SettingItem();
	//仪表亮度
	ISettingItem item_meter_brightness=new SettingItem();
	//紧急制动开关
	ISettingItem item_emergency_brake_switch=new SettingItem();
	//雷达左右调换
	ISettingItem item_swap_radar=new SettingItem();
	//雨量光感
	ISettingItem item_rain_light=new SettingItem();
	//拖车
	ISettingItem item_pull_car =new SettingItem();
	//语言
	ISettingItem item_language =new SettingItem();

	//道路标定 点击后弹对话框，确定后进入全景 界面
	ISettingItem item_road_fix=new SettingItem();
	//avm 自动激活
	ISettingItem item_avm_auto_active=new SettingItem();
	//雷达显示
	ISettingItem item_radar_show = new SettingItem();
	//车膜颜色
	ISettingItem item_car_membrance_color=new SettingItem();
	//avm 工作模式
	ISettingItem item_avm_work_mode=new SettingItem();

	//车道辅助系统-紧急车道保持
	ISettingItem item_las_emergencyLane_hold = new SettingItem();
	//车道辅助系统-车道居中保持
	ISettingItem item_las_center_hold = new SettingItem();
	//车道辅助系统-预警灵敏度
	ISettingItem item_las_warning_sensitivity = new SettingItem();
	//车道辅助系统-车道保持辅助
	ISettingItem item_las_load_keeping = new SettingItem();
	//侧后辅助系统-倒车侧向制动
	ISettingItem item_system_reverse_side = new SettingItem();
	//测试辅助系统-后碰撞预警
	ISettingItem item_system_collision_warning = new SettingItem();
	//360全景车模颜色
	ISettingItem item_360view_car_color = new SettingItem();
	//空调舒适性调节
	ISettingItem item_air_comfort = new SettingItem();

	ISettingItem item_6D1C = new SettingItem();
	ISettingItem item_6D1D = new SettingItem();
	ISettingItem item_6D1E = new SettingItem();
	ISettingItem item_6D1F = new SettingItem();
	ISettingItem item_6D20 = new SettingItem();
	ISettingItem item_6D21 = new SettingItem();
	ISettingItem item_6D22 = new SettingItem();
	ISettingItem item_6D23 = new SettingItem();
	ISettingItem item_6D24 = new SettingItem();
	ISettingItem item_6D25 = new SettingItem();
	//右视开关
	SharedPreferencesUtil mSharedPreferencesUtil = null;
	int mHaveRightVedio = 0;
	ISettingItem item_right_v=new SettingItem();
	String[][] right_vedio =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};


	ArrayList<ISettingItem> settingList=new ArrayList<ISettingItem>();
	IMenuItem menuSetting =new MenuItem();

	String[][] str_6C03 =
			{{getStr(R.string.car_blow_and_lighting),getStr(R.string.car_blow), getStr(R.string.flash_light),}
					,{"026C0301","026C0302" ,"026C0303"}};

	String[][] str_6C04 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026C0400","026C0401"}};

	String[][] follow_home_2 =
			{{"0 "+getStr(R.string.hw_time_unit_sec),"30 "+getStr(R.string.hw_time_unit_sec),"1 "+getStr(R.string.hw_time_unit_min)
					,"2 "+getStr(R.string.hw_time_unit_min),"3 "+getStr(R.string.hw_time_unit_min),"90 "+getStr(R.string.hw_time_unit_min)}
					,{"026C0600","026C0601","026C0602" ,"026C0603","026C0604","026C0605"}};

	String[][] save_time_2 =
			{{"2 "+getStr(R.string.hw_time_unit_min),"5 "+getStr(R.string.hw_time_unit_min)
					,"8 "+getStr(R.string.hw_time_unit_min)  }
					,{"026C0701","026C0702" ,"026C0703"  }};



	String[][] top_light_time =
			{{"3 "+getStr(R.string.hw_time_unit_sec),"10 "+getStr(R.string.hw_time_unit_sec)
					,"20 "+getStr(R.string.hw_time_unit_sec),"30 "+getStr(R.string.hw_time_unit_sec) }
					,{"026C0501","026C0502" ,"026C0503","026C0504"  }};

	String[][] follow_home =
			{{"30 "+getStr(R.string.hw_time_unit_sec),"1 "+getStr(R.string.hw_time_unit_min)
					,"2 "+getStr(R.string.hw_time_unit_min),"3 "+getStr(R.string.hw_time_unit_min) }
					,{"026C0601","026C0602" ,"026C0603","026C0604"  }};
	String[][] save_time =
			{{"10"+getStr(R.string.hw_time_unit_min),"20"+getStr(R.string.hw_time_unit_min)
					,"30"+getStr(R.string.hw_time_unit_min)  }
					,{"026C0701","026C0702" ,"026C0703"  }};

	String[][] strSportMode =
			{{getStr(R.string.hw_gm_close),getStr(R.string.str_turn_flashing) + "+" + getStr(R.string.hw_gm_light)
					, getStr(R.string.str_turn_flashing)}
					,{"026C0800","026C0801" ,"026C0802"  }};

	String[][] mirror =
			{{getStr(R.string.Manual),getStr(R.string.Auto)  }
					,{"046D0000FFFF","046D0001FFFF" }};

	String[][] smart_start =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"046D0100FFFF","046D0101FFFF" }};


	String[][] pull_car =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"046D1300FFFF","046D1301FFFF" }};

	String[][] language =
			{{getStr(R.string.hw_gm_private_lang_ch),getStr(R.string.hw_gm_private_lang_eng)  }
					,{"029A0102","029A0101" }};
	String[][] fatigue_drive_tips =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D0800FFFF", "046D0801FFFF"}};
	String[][] save_collition_assist =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D0900FFFF", "046D0901FFFF"}};
	String[][] padestrian_assist =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D0A00FFFF", "046D0A01FFFF"}};
	String[][] warn_sensity =
			{{getStr(R.string.hw_gm_low), getStr(R.string.HDF1_standard), getStr(R.string.hw_gm_high)}
					, {"046D0B00FFFF", "046D0B01FFFF", "046D0B02FFFF"}};
	String[][] lane_offset_warn =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D0C00FFFF", "046D0C01FFFF"}};
	String[][] traffic_msg =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D0D00FFFF", "046D0D01FFFF"}};
	String[][] merge_line_assist =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D0E00FFFF", "046D0E01FFFF"}};
	String[][] open_door_warn =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D1000FFFF", "046D1001FFFF"}};
	String[][] meter_color =
			{{getStr(R.string.changan_blue), getStr(R.string.changan_red), getStr(R.string.golden)}
					, {"046D1100FFFF","046D1101FFFF","046D1102FFFF"}};
	String[][] rain_light =
			{{getStr(R.string.hw_haval_rain_europ),getStr(R.string.hw_haval_rain_asia)}
					,{"046D1200FFFF","046D1201FFFF" }};
	String[][] backcar_side_assist =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D0F00FFFF", "046D0F01FFFF"}};

	String[][] avm_auto_active =
			{{getStr(R.string.hw_gm_close),getStr(R.string.str_low_speed),getStr(R.string.str_mid_low_speed)}
					,{"02FD0500","02FD0501","02FD0502" }};
	String[][] emergency_brake_switch={
			{
				getStr(R.string.switch_off), getStr(R.string.switch_on)
			},{"046D2600FFFF","046D2601FFFF"
	}
	};
	String[][] str_swap_radar={
			{
					getStr(R.string.switch_off), getStr(R.string.switch_on)
			},{"046D2800FFFF","046D2801FFFF"
	}
	};

	String[][] radar_show =
			{{getStr(R.string.hw_gm_close),getStr(R.string.landwind_2d)}
					,{"02FD0700","02FD0701" }};
	String[][] car_membrance_color =
			{{getStr(R.string.str_silver),getStr(R.string.red),getStr(R.string.str_gray)}
					,{"02FD0600","02FD0601","02FD0602" }};

	String[][] avm_work_mode =
			{{getStr(R.string.landwind_2d),getStr(R.string.landwind_3d)}
					,{"02FD0800","02FD0801" }};

	String[][] avm_road_fix =
			{{getStr(R.string.space),getStr(R.string.space)}
					,{"","" }};

	String[][] item_las_emergencyLane_hold_tips =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D1600FFFF", "046D1601FFFF"}};

	String[][] item_las_center_hold_tips =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D1700FFFF", "046D1701FFFF"}};

	String[][] item_las_warning_sensitivity_tips =
			{{getStr(R.string.Low), getStr(R.string.hw_cq_standard), getStr(R.string.High)}
					, {"046D1900FFFF", "046D1901FFFF","046D1902FFFF"}};

	String[][] item_las_load_keeping_tips =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D1800FFFF", "046D1801FFFF"}};

	String[][] item_system_reverse_side_tips =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D1A00FFFF", "046D1A01FFFF"}};

	String[][] item_system_collision_warning_tips =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"046D1B00FFFF", "046D1B01FFFF"}};

	String[][] strAirComfort =
			{{getStr(R.string.relaxing), getStr(R.string.Standard),getStr(R.string.tonic)}
					, {"023D4F00", "023D4F01", "023D4F02"}};

	String[][] str_6D1C =
			{{getStr(R.string.hw_gm_close), "8 " + getStr(R.string.bnr_jp_unit_kmh),"15 " + getStr(R.string.bnr_jp_unit_kmh)}
					, {"046D1C00FFFF", "046D1C01FFFF", "046D1C02FFFF"}};

	String[][] str_6D1D =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
					, {"046D1D00FFFF", "046D1D01FFFF"}};

	String[][] str_6D1E =
			{{getStr(R.string.short0),getStr(R.string.hw_gm_open),getStr(R.string.long0)}
					, {"046D1E01FFFF", "046D1E02FFFF", "046D1E03FFFF"}};

	String[][] str_6D1F =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
					, {"046D1F00FFFF", "046D1F01FFFF",}};

	String[][] str_6D20 =
			{{getStr(R.string.hw_haval_four_door),getStr(R.string.hw_haval_diver_door),}
					, {"046D2000FFFF", "046D2001FFFF",}};

	String[][] str_6D21 =
			{{getStr(R.string.jp_Norm),getStr(R.string.Eco),getStr(R.string.sports),getStr(R.string.snaow)}
					, {"046D2100FFFF", "046D2101FFFF","046D2102FFFF", "046D2103FFFF",}};

	String[][] str_6D22 =
			{{getStr(R.string.portable),getStr(R.string.hw_cq_comfort),getStr(R.string.hw_cq_sport),}
					, {"046D2200FFFF", "046D2201FFFF","046D2202FFFF"}};

	String[][] str_6D23 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
					, {"046D2300FFFF", "046D2301FFFF",}};

	String[][] str_6D24 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
					, {"046D2400FFFF", "046D2401FFFF",}};

	String[][] str_6D25 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
					, {"046D2500FFFF", "046D2501FFFF",}};
	private void initSetting() {

		item_6C03.setItemTitle(getStr(R.string.seek_mode));
		item_6C03.setItemDialogStr(str_6C03);

		item_6C04.setItemTitle(getStr(R.string.hw_bk_welcome));
		item_6C04.setItemDialogStr(str_6C04);

		item_follow_home.setItemTitle(getStr(R.string.hw_haval_follow_home));
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GREAT_WALL_KingKongCannon
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION){
			item_follow_home.setItemDialogStr(follow_home_2);
		}else {
			item_follow_home.setItemDialogStr(follow_home);
		}

		item_top_light_time.setItemTitle(getStr(R.string.hw_haval_top_light_time));
		item_top_light_time.setItemDialogStr(top_light_time);

		item_save_time.setItemTitle(getStr(R.string.hw_haval_save_time));
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GREAT_WALL_KingKongCannon
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION){
			item_save_time.setItemDialogStr( save_time_2 );
		}else {
			item_save_time.setItemDialogStr( save_time);
		}

		item_mirror.setItemTitle(getStr(R.string.hw_haval_mirror));
		item_mirror.setItemDialogStr( mirror);

		item_smart_start.setItemTitle(getStr(R.string.hw_haval_smart_start));
		item_smart_start.setItemDialogStr( smart_start);

		item_rain_light.setItemTitle(getStr(R.string.hw_haval_rain_light));
		item_rain_light.setItemDialogStr( rain_light);

		item_pull_car.setItemTitle(getStr(R.string.hw_haval_pull_car));
		item_pull_car.setItemDialogStr( pull_car);

		item_language. setItemTitle(getStr(R.string.hw_gm_private_language));
		item_language.setItemDialogStr( language);

		item_sport_mode.setItemTitle(getStr(R.string.hw_gm_sport_mode_set));
		item_sport_mode.setItemDialogStr(strSportMode);

		//默认是不显示。只要17-18酷派有
		item_language.setVisible(false);

		item_save_collition_assist.setItemTitle(getStr(R.string.str_forward_assist_system)+"-"+getStr(R.string.str_save_collition_assist));
		item_save_collition_assist.setItemDialogStr(save_collition_assist);

		item_padestrian_assist.setItemTitle(getStr(R.string.str_forward_assist_system)+"-"+getStr(R.string.str_padestrian_assist));
		item_padestrian_assist.setItemDialogStr(padestrian_assist);

		item_warn_sensity.setItemTitle(getStr(R.string.str_forward_assist_system)+"-"+getStr(R.string.str_warn_sensity));
		item_warn_sensity.setItemDialogStr(warn_sensity);

		item_lane_offset_warn.setItemTitle(getStr(R.string.str_lane_assist_system)+"-"+getStr(R.string.lane_depatrue_warning));
		item_lane_offset_warn.setItemDialogStr(lane_offset_warn);

		item_traffic_msg.setItemTitle(getStr(R.string.str_lane_assist_system)+"-"+getStr(R.string.str_traffic_msg));
		item_traffic_msg.setItemDialogStr(traffic_msg);

		item_merge_line_assist.setItemTitle(getStr(R.string.str_side_rear_assist_system)+"-"+getStr(R.string.str_merge_line_assist));
		item_merge_line_assist.setItemDialogStr(merge_line_assist);

		item_backcar_side_assist.setItemTitle(getStr(R.string.str_side_rear_assist_system)+"-"+getStr(R.string.str_backcar_side_assist));
		item_backcar_side_assist.setItemDialogStr(backcar_side_assist);

		item_open_door_warn.setItemTitle(getStr(R.string.str_side_rear_assist_system)+"-"+getStr(R.string.str_open_door_warn));
		item_open_door_warn.setItemDialogStr(open_door_warn);

		item_fatigue_drive_tips.setItemTitle(getStr(R.string.str_fatigue_drive_tips));
		item_fatigue_drive_tips.setItemDialogStr(fatigue_drive_tips);

		item_meter_color.setItemTitle(getStr(R.string.SystemInstrumentDisplayColor));
		item_meter_color.setItemDialogStr(meter_color);
		item_meter_brightness.setItemTitleRid(R.string.SystemInstrumentDisplayBright);
		item_meter_brightness.setItemTitle(getStr(R.string.SystemInstrumentDisplayBright));
		item_meter_brightness.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_meter_brightness.setShowValue("0");

		item_swap_radar.setItemTitle(getStr(R.string.SwapRadarLeftAndRight));
		item_swap_radar.setItemDialogStr(str_swap_radar);

		item_emergency_brake_switch.setItemTitle(getStr(R.string.EmergencyBrakeSwitch));
		item_emergency_brake_switch.setItemDialogStr(emergency_brake_switch);

		item_avm_auto_active.setItemTitle(getStr(R.string.str_avm_auto_active));
		item_avm_auto_active.setItemDialogStr(avm_auto_active);

		item_radar_show.setItemTitle(getStr(R.string.hw_rada_show));
		item_radar_show.setItemDialogStr(radar_show);

		item_car_membrance_color.setItemTitle(getStr(R.string.str_car_membrance_color));
		item_car_membrance_color.setItemDialogStr(car_membrance_color);

		item_avm_work_mode.setItemTitle(getStr(R.string.str_avm_work_mode));
		item_avm_work_mode.setItemDialogStr(avm_work_mode);

		item_road_fix.setItemTitle(getStr(R.string.str_road_fix));
		item_road_fix.setItemType(MyContants.SETTING_NO_DIALOG);
		item_road_fix.setItemDialogStr(avm_road_fix);

		//CCP002.
		item_las_emergencyLane_hold.setItemTitle(getStr(R.string.str_hw_emergency_hold));
		item_las_emergencyLane_hold.setItemDialogStr(item_las_emergencyLane_hold_tips);

		item_las_center_hold.setItemTitle(getStr(R.string.str_hw_keeping_center));
		item_las_center_hold.setItemDialogStr(item_las_center_hold_tips);

		item_las_warning_sensitivity.setItemTitle(getStr(R.string.str_hw_warning_sensitivity));
		item_las_warning_sensitivity.setItemDialogStr(item_las_warning_sensitivity_tips);

		item_las_load_keeping.setItemTitle(getStr(R.string.str_hw_keeping_assist));
		item_las_load_keeping.setItemDialogStr(item_las_load_keeping_tips);

		item_system_reverse_side.setItemTitle(getStr(R.string.str_hw_rever_side_brake));
		item_system_reverse_side.setItemDialogStr(item_system_reverse_side_tips);

		item_system_collision_warning.setItemTitle(getStr(R.string.str_hw_collision_warning));
		item_system_collision_warning.setItemDialogStr(item_system_collision_warning_tips);

		item_air_comfort.setItemTitle(getStr(R.string.str_air_comfort_settings));
		item_air_comfort.setItemDialogStr(strAirComfort);

		item_6D1C.setItemTitle(getStr(R.string.speed_lock));
		item_6D1C.setItemDialogStr(str_6D1C);

		item_6D1D.setItemTitle(getStr(R.string.off_unlock));
		item_6D1D.setItemDialogStr(str_6D1D);

		item_6D1E.setItemTitle(getStr(R.string.dront_brush_period));
		item_6D1E.setItemDialogStr(str_6D1E);

		item_6D1F.setItemTitle(getStr(R.string.str_color_instrument_mode));
		item_6D1F.setItemDialogStr(str_6D1F);

		item_6D20.setItemTitle(getStr(R.string.unlock_mode_title));
		item_6D20.setItemDialogStr(str_6D20);

		item_6D21.setItemTitle(getStr(R.string.hw_bk_drive_mode));
		item_6D21.setItemDialogStr(str_6D21);

		item_6D22.setItemTitle(getStr(R.string.TurnMode));
		item_6D22.setItemDialogStr(str_6D22);

		item_6D23.setItemTitle(getStr(R.string.str_facial_expression_recognition));
		item_6D23.setItemDialogStr(str_6D23);

		item_6D24.setItemTitle(getStr(R.string.str_facial_distraction_monitoring));
		item_6D24.setItemDialogStr(str_6D24);

		item_6D25.setItemTitle(getStr(R.string.str_facial_fatigue_monitoring));
		item_6D25.setItemDialogStr(str_6D25);

		int value = (Integer)mSharedPreferencesUtil.get("hw_haval_right_vedio", 0);
		item_right_v.setItemDialogStr(right_vedio);
		item_right_v.setItemIndex(value);
		mHaveRightVedio = value;
		item_right_v.setItemTitle(getStr(R.string.honda_right_video));
		item_right_v.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);


		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_15_16H6_Coupe
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_17_18H6_Coupe){
			item_language.setVisible(true);
		}


		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_20H6){
			item_avm_auto_active.setVisible(true);
			item_radar_show.setVisible(true);
			item_car_membrance_color.setVisible(true);
			item_avm_work_mode.setVisible(true);
			item_road_fix.setVisible(true);
		}else {
			item_avm_auto_active.setVisible(false);
			item_radar_show.setVisible(false);
			item_car_membrance_color.setVisible(false);
			item_avm_work_mode.setVisible(false);
			item_road_fix.setVisible(false);
		}

		settingList.clear();
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_CCP002_H2){
			settingList=addToSettingItem(settingList, item_right_v);
		}else {
			settingList = addToSettingItem(settingList, item_6C03);
			settingList = addToSettingItem(settingList, item_6C04);
			settingList = addToSettingItem(settingList, item_follow_home);
			settingList = addToSettingItem(settingList, item_top_light_time);
			settingList = addToSettingItem(settingList, item_save_time);

			settingList = addToSettingItem(settingList, item_mirror);
			settingList = addToSettingItem(settingList, item_smart_start);
			settingList = addToSettingItem(settingList, item_fatigue_drive_tips);
			settingList = addToSettingItem(settingList, item_save_collition_assist);
			settingList = addToSettingItem(settingList, item_padestrian_assist);
			settingList = addToSettingItem(settingList, item_warn_sensity);
			settingList = addToSettingItem(settingList, item_lane_offset_warn);
			settingList = addToSettingItem(settingList, item_traffic_msg);
			settingList = addToSettingItem(settingList, item_merge_line_assist);
			settingList = addToSettingItem(settingList, item_backcar_side_assist);
			settingList = addToSettingItem(settingList, item_open_door_warn);
			settingList = addToSettingItem(settingList, item_meter_color);
			settingList=addToSettingItem(settingList, item_meter_brightness);
			settingList=addToSettingItem(settingList, item_emergency_brake_switch);
			settingList=addToSettingItem(settingList, item_swap_radar);

			settingList = addToSettingItem(settingList, item_rain_light);
			settingList = addToSettingItem(settingList, item_pull_car);
			settingList = addToSettingItem(settingList, item_road_fix);

			settingList = addToSettingItem(settingList, item_avm_auto_active);
			settingList = addToSettingItem(settingList, item_radar_show);
			settingList = addToSettingItem(settingList, item_car_membrance_color);
			settingList = addToSettingItem(settingList, item_avm_work_mode);

			settingList = addToSettingItem(settingList, item_language);
			settingList = addToSettingItem(settingList, item_right_v);

			settingList = addToSettingItem(settingList, item_las_emergencyLane_hold);
			settingList = addToSettingItem(settingList, item_las_center_hold);
			settingList = addToSettingItem(settingList, item_las_warning_sensitivity);
			settingList = addToSettingItem(settingList, item_las_load_keeping);
			settingList = addToSettingItem(settingList, item_system_reverse_side);
			settingList = addToSettingItem(settingList, item_system_collision_warning);
			settingList = addToSettingItem(settingList, item_sport_mode);

			settingList = addToSettingItem(settingList, item_6D1C);
			settingList = addToSettingItem(settingList, item_6D1D);
			settingList = addToSettingItem(settingList, item_6D1E);
			settingList = addToSettingItem(settingList, item_6D1F);
			settingList = addToSettingItem(settingList, item_6D20);
			settingList = addToSettingItem(settingList, item_6D21);
			settingList = addToSettingItem(settingList, item_6D22);
			settingList = addToSettingItem(settingList, item_6D23);
			settingList = addToSettingItem(settingList, item_6D24);
			settingList = addToSettingItem(settingList, item_6D25);
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HAVAL_21JOLION){
			settingList = addToSettingItem(settingList, item_air_comfort);
		}

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);

		allMenu=addToMenu(allMenu, menuSetting);
	}
	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_gm_private_language)))
		{
			item_language.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 1);
		} else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_road_fix))){
			dialog();
		}else 	if (iSettingItem.getItemTitle().equals(getStr(R.string.honda_right_video))) {
			item_right_v.setItemIndex(which);
			mSharedPreferencesUtil.put("hw_haval_right_vedio", which);
			mHaveRightVedio = which;
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, CanBaseData.CanSetUIType1);


	}
	@Override
	public ArrayList<IMenuItem> getMenuItemList()
	{
		return allMenu;
	}

	private void ReadRightVideo(byte[] pData, int size) {
		//不支持右视则返回
		if(mHaveRightVedio==0){
			return;
		}
		// TODO Auto-generated method stub
		mCanbusData.setRightVideo(pData[4]);
		Log.i(TAG, "right video "+mCanbusData.getRightVideo());

		if(mCanbusData.getRightVideo()==1) //打开右视
		{
			handleRightVideo(true);
		}

		if(mCanbusData.getRightVideo()==0)
		{
			handleRightVideo(false);
		}
	}

	//360全景
	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	class ChangAnRadarOnClick implements RadarOnClick{

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub

			switch (v.getId()) {
				case R.id.camera_change:
					byte [] cmdChange =new byte[4];
					cmdChange[0]=0x02;
					cmdChange[1]=(byte)0xFD;
					cmdChange[2]=0x04;
					cmdChange[3]=0x01;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange=null;
					break;
				case R.id.crtl_360_front:
					byte [] cmd1 =new byte[4];
					cmd1[0]=0x02;
					cmd1[1]=(byte)0xFD;
					cmd1[2]=0x03;
					cmd1[3]=0x04;
					sendCmdToCan(cmd1, cmd1.length);
					cmdChange=null;
					break;
				case R.id.crtl_360_rear:
					byte [] cmd2 =new byte[4];
					cmd2[0]=0x02;
					cmd2[1]=(byte)0xFD;
					cmd2[2]=0x03;
					cmd2[3]=0x05;
					sendCmdToCan(cmd2, cmd2.length);
					cmdChange=null;
					break;
				case R.id.crtl_360_left:
					byte [] cmd3 =new byte[4];
					cmd3[0]=0x02;
					cmd3[1]=(byte)0xFD;
					cmd3[2]=0x03;
					cmd3[3]=0x06;
					sendCmdToCan(cmd3, cmd3.length);
					cmdChange=null;
					break;
				case R.id.crtl_360_right:
					byte [] cmd4 =new byte[4];
					cmd4[0]=0x02;
					cmd4[1]=(byte)0xFD;
					cmd4[2]=0x03;
					cmd4[3]=0x07;
					sendCmdToCan(cmd4, cmd4.length);
					cmdChange=null;
					break;
				case R.id.crtl_360_left_right:
					sendStringCmd("02FD0901");
					sendStringCmd("02FD0900");
					break;
				case R.id.crtl_360_vision_set:
					sendStringCmd("02FD0A01");
					sendStringCmd("02FD0A00");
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
			myHandler.removeMessages(DISMISS_ICON);
			myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private static final  int DIALOG_SHOW=1;
	private static final int DISMISS_ICON=2;
	Handler myHandler =new Handler()
	{
		@Override
		public void handleMessage(Message msg) {
			switch(msg.what)
			{
				case DIALOG_SHOW:
					break;
				case DISMISS_ICON:
					layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
					layout_360_ctrl.setVisibility(View.GONE);
					layout_360_ctrl=null;

					imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
					imgv.setVisibility(View.GONE);
					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
					camera_close.setVisibility(View.GONE);
					camera_close=null;
					break;
			}
		};
	};

	private void readCameraState(byte[] pData, int size){
		//15-16 coupe 不带360
		//H2 不带360
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_15_16H6_Coupe
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_H2){
			return;
		}

		if(pData[5] == 0x01){
			handle360Video(true);
		}else if((pData[4]+pData[5]+pData[6]+pData[7]+pData[8]) == 0x00 ){
			handle360Video(false);
		}else if(pData[5]==0){
			handle360Video(false);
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
		}else if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}else if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoFragment_haval.class.getName());
		}else if (imageID == R.drawable.can_panorama) {	/*
						 byte [] cmdChange =new byte[4];
						 cmdChange[0]=0x02;
						 cmdChange[1]=(byte) 0xF2;
						 cmdChange[2]=0x06;
						 cmdChange[3]=0x01;
						 CanApp.GetInstance().GetCanbusManager().sendCmd(cmdChange, cmdChange.length);
						 */

			handle360Video(true);
		}else if(imageID == R.drawable.can_eq){
			canActivity.switchFragment(com.hcn.autocan.hiworld.jeep.EQFragment.class.getName());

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
	//19款F7带双向显示
	@Override
	public void ModeChangCallBack(int curMode, String packageName) {
		super.ModeChangCallBack(curMode, packageName);

		byte[] data = new byte[15];
		data[0] = 0x0D;
		data[1] = (byte) 0x91;
		switch (curMode){
			case CanDataBaseDecorder.POWER_OFF:
				data[2] = 0x00;
				break;
			case AppMode.TUNER:
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				//在回调处理
				return;
			case AppMode.DVD:
				data[2] = 0x07;
				break;
			case AppMode.TV:
				data[2] = 0x08;
				break;
			case AppMode.NAVI:
				data[2] = 0x09;
				break;
			case AppMode.BTA2DP:
				data[2] = 0x17;
				break;
			default:
				return;
		}
		sendCmdToCan(data, data.length);
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		byte[] data = new byte[15];
		data[0] = 0x0D;
		data[1] = (byte) 0x91;
		//选择模式FM1,2,3，AM1，2
		if(RadioInfoData.RadioInfo_band == 0x00){
			data[2] = 0x01;
		}else if(RadioInfoData.RadioInfo_band == 0x01){
			data[2] = 0x02;
		}else if(RadioInfoData.RadioInfo_band == 0x02){
			data[2] = 0x03;
		}else if(RadioInfoData.RadioInfo_band == 0x03){
			data[2] = 0x04;
		}else if(RadioInfoData.RadioInfo_band == 0x04){
			data[2] = 0x05;
		}
		//以下进行ASCII 编码
		//预设频道号
		data[3] = (byte) ('0'+ (RadioInfoData.RadioInfo_FreqNum/10));
		data[4] = (byte) ('0' + (RadioInfoData.RadioInfo_FreqNum%10));
		//当前频点
		if(RadioInfoData.RadioInfo_band < 3){
			//FM解析
			if(RadioInfoData.RadioInfo_Freq / 10000 == 1){
				data[10] = '1';
			}
			data[11] =(byte) ('0'+ ((RadioInfoData.RadioInfo_Freq%10000)/1000));
			data[12] =(byte) ('0'+ ((RadioInfoData.RadioInfo_Freq%1000)/100));
			data[13] = '.';
			data[14] = (byte) ('0'+ ((RadioInfoData.RadioInfo_Freq%100)/10));

		}else{
			//AM
			data[12] =(byte) ('0'+ ((RadioInfoData.RadioInfo_Freq%1000)/100));
			data[13] = (byte) ('0'+ ((RadioInfoData.RadioInfo_Freq%100)/10));
			data[14] = (byte) ('0'+ (RadioInfoData.RadioInfo_Freq%10));
		}
		sendCmdToCan(data, data.length);
		return false;
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
	                         int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
		//源信息+当前曲目号
		byte[] data = new byte[15];
		data[0] = 0x0D;
		data[1] = (byte) 0x91;
		data[2] = 0x0D;//USB
		data[3] = (byte) ('0'+ ((mCurrentIndex%1000)/100));
		data[4] = (byte) ('0'+ ((mCurrentIndex%100)/10));
		data[5] = (byte) ('0'+ (mCurrentIndex%10));
		//播放进度和总时长换成秒，暂不处理
		if(mSecond%5 == 0) {
			sendCmdToCan(data, data.length);
		}
		//歌曲名
		byte[] songID3 = new byte[0x22];
		songID3[0] = 0x20;
		songID3[1] = (byte) 0x92;
		try {
			byte[] song = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8");
			if(song.length >0 && song.length < 30){
				for(int i=0; i< song.length; i++){
					songID3[2 + i] = song[i];
				}
			}else if(song.length >= 30){
				for(int i=0; i< 30; i++){
					songID3[2 + i] = song[i];
				}
			}
			if(mSecond%2 == 0) {
				sendCmdToCan(songID3, songID3.length);
			}
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		//歌手名
		byte[] artistID3 = new byte[0x22];
		artistID3[0] = 0x20;
		artistID3[1] = (byte) 0x94;
		try {
			byte[] artist = MediaInfo.MediaInfo_mArts.getBytes("UTF-8");
			if(artist.length >0 && artist.length < 30){
				for(int i=0; i< artist.length; i++){
					artistID3[2 + i] = artist[i];
				}
			}else if(artist.length >= 30){
				for(int i=0; i< 30; i++){
					artistID3[2 + i] = artist[i];
				}
			}
			if(mSecond%3 == 0) {
				sendCmdToCan(artistID3, artistID3.length);
			}
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void BtInfo(int type) {
		super.BtInfo(type);
		//电话联系人
		byte[] data = new byte[0x22];
		data[0] = 0x20;
		data[1] = (byte) 0xC4;
		try {
			byte[] number = BTinfo.mBTCALLNumber.getBytes("UTF-8");
			if(number.length >0 && number.length < 12){
				for(int i =0; i<number.length;i++){
					data[2+i] = number[i];
				}
			}else if(number.length >= 12){
				for(int i =0; i<12;i++){
					data[2+i] = number[i];
				}
			}
			byte[] name = BTinfo.mBTCALLUser.getBytes("UTF-8");
			if(name.length >0 && name.length < 19){
				for(int i =0; i<name.length;i++){
					data[15+i] = name[i];
				}
			}else if(name.length >= 19){
				for(int i =0; i<19;i++){
					data[15+i] = name[i];
				}
			}
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		sendCmdToCan(data, data.length);
		//通话信息
		byte[] info = new byte[0x1D];
		info[0] = 0x1B;
		info[1] = (byte) 0xCD;
		switch(BTinfo2.bt_status){
			case BTinfo2.CALL_STATE_FREE:
				info[2] = 0x00;
				if(mInCallThread != null){
					isInCall = false;
					mInCallTime = 0;
					mInCallThread = null;
				}
				break;
			case BTinfo2.CALL_STATE_RINGING:
				info[2] = 0x01;
				break;
			case BTinfo2.CALL_STATE_DIALING:
				info[2] = 0x02;
				break;
			case BTinfo2.CALL_STATE_INCALL:
				if(mInCallThread == null){
					mInCallThread = new InCallTimeThread();
					isInCall = true;
					mInCallThread.start();
				}
				return;
			default:
				info[2] = 0x00;
				break;
		}
		//不支持获取蓝牙设备名
		data[3] = 0x00;
		data[4] = 0x00;
		sendCmdToCan(info,info.length);
	}

	Thread mInCallThread = null;
	long mInCallTime = 0;
	boolean isInCall = false;
	private class InCallTimeThread extends Thread{
		@Override
		public void run() {
			// TODO Auto-generated method stub
			super.run();
			while(isInCall){
				byte[] data = new byte[0x1D];
				data[0] = (byte) 0x1B;
				data[1] = (byte) 0xCD;
				data[2] = 0x04;
				data[3] = (byte) (mInCallTime>>8);
				data[4] = (byte) mInCallTime;
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				sendCmdToCan(data, data.length);
				mInCallTime ++;
			}
			mInCallTime = 0;
			byte[] data = new byte[0x1D];
			data[0] = (byte) 0x1B;
			data[1] = (byte) 0xCD;
			data[2] = 0x00;
			data[3] = 0x00;
			data[4] = 0x00;
			sendCmdToCan(data, data.length);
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
	//高德地图信息透出：https://lbs.amap.com/api/amapauto/guide/auto_naviinfo_protocal
	@Override
	public void NaviInfoChange(Intent intent) {
		super.NaviInfoChange(intent);
		int type = intent.getIntExtra("KEY_TYPE", 0);
		if(type == 10019){
			int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
			Log.e(TAG, "state:"+state);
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
		//路径剩余距离
		int remainDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0);
		//车辆指南针方向，正北顺时针转角度数，自己算方向
		int direction = intent.getIntExtra(GuideInfoExtraKey.CAR_DIRECTION, 0);
		//转向图标编号
		int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
		//预测到目的地的实际时间（总行驶时间）(秒)
		int totalSecond = intent.getIntExtra(GuideInfoExtraKey.ROUTE_ALL_TIME, 0);
		int totalMin = (totalSecond/60)%60;
		int totalHour = totalSecond/60/60;
		//到达目的地还要行驶的时间(秒)
		int remainSecond = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_TIME, 0);
		int remainMin = (remainSecond/60)%60;
		int remainHour = remainSecond/60/60;

		byte[] data = new byte[21];
		data[0] = 19;
		data[1] = (byte) 0xE4;
		if(isNavi){
			data[2] = (byte) 0x80;
		}else{
			data[2] = 0x00;
		}
		data[3] = (byte) 0x80;
		data[4] = (byte) ((nextPotDistance*10) >> 24);
		data[5] = (byte) ((nextPotDistance*10) >> 16);
		data[6] = (byte) ((nextPotDistance*10) >> 8);
		data[7] = (byte) (nextPotDistance*10);
		data[8] = 0x00;
		data[9] = (byte) ((remainDistance*10) >> 24);
		data[10] = (byte) ((remainDistance*10) >> 16);
		data[11] = (byte) ((remainDistance*10) >> 8);
		data[12] = (byte) (remainDistance*10);
		data[13] = getDirection(direction);
		data[14] = (byte) totalHour;
		data[15] = (byte) totalMin;
		data[16] = (byte) remainMin;
		data[17] = (byte) remainHour;
		data[18] = getIcon(naviIcon);
		sendCmdToCan(data, data.length);
	}

	private byte getDirection(int direction){
		byte result = 0x00;
		//根据正北顺时针角度划分方位
		if((direction>=0 && direction <30) || direction>=300 ){
			result = 0x07;//北
		}else if(direction>=30 && direction <60){
			result = 0x08;//东北
		}else if(direction>=60 && direction <120){
			result = 0x01;//东
		}else if(direction>=120 && direction <150){
			result = 0x02;// 东南
		}else if(direction>=150 && direction <210){
			result = 0x03;// 南
		}else if(direction>=210 && direction <240){
			result = 0x04;// 西南
		}else if(direction>=240 && direction <300){
			result = 0x05;// 西
		}else if(direction>=300 && direction <330){
			result = 0x06;// 西北
		}
		return result;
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

	private EQDataInfo mEqDataInfo = null;

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadEqInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		mEqDataInfo.m_bCurrVol = (byte) (pData[2]);
		mEqDataInfo.m_bBal = (byte) (pData[3] );
		mEqDataInfo.m_bFad = (byte) (pData[4] );
		mEqDataInfo.m_bBass = (byte) (pData[5] );
		mEqDataInfo.m_bMid = (byte) (pData[6] );
		mEqDataInfo.m_bTre = (byte) (pData[7] );
		mEqDataInfo.m_bSpeedOfLinkage = (byte) Util.getData(pData[8], 2,3);
		mEqDataInfo.m_bSurroundSound = (byte) Util.getData(pData[8], 0,1);
		mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);

		if(mEqDataInfo.m_bSurroundSound==0)
		{
			mEqDataInfo.title_sourround=getStr(R.string.hw_haval_hr);
		}else
		{
			mEqDataInfo.title_sourround=getStr(R.string.hw_haval_lt);
		}
		Log.i(TAG, "m_bBal "+mEqDataInfo.m_bBal);
		Log.i(TAG, "m_bFad "+mEqDataInfo.m_bFad);
		Log.i(TAG, "bass "+mEqDataInfo.m_bBass);
		Log.i(TAG, "m_bMid "+mEqDataInfo.m_bMid);
		Log.i(TAG, "m_bTre "+mEqDataInfo.m_bTre);
		Log.i(TAG, "m_bCurrVol "+mEqDataInfo.m_bCurrVol);
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[1]);

	}
	private int getEQSting(byte index){
		int Rid = R.string.space;
		switch (index) {
			case 0:
				Rid = R.string.close;
				break;
			case 1:
				Rid = R.string.jeep_One;
				break;
			case 2:
				Rid = R.string.jeep_Two;
				break;
			case 3:
				Rid = R.string.jeep_Three;
				break;
			default:
				break;
		}
		return Rid;
	}

	@Override
	public Object getPageDataInfo() {
		return mEqDataInfo;
	}

	class EqPageOnClick implements EQDataInfo.OnClickInterface {

		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[0x04];
			data[0] = (byte) 0x02;
			data[1] = (byte) 0xAD;

			switch (v.getId()) {
				case R.id.btn_treb_add:
					if (mEqDataInfo.m_bTre >= 0x14) {
						data[3] = (byte) 0x14;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bTre+1);
					}
					data[2] = 0x06;

					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_treb_sub:
					if (mEqDataInfo.m_bTre <= 0) {
						data[3] = 0;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bTre - 1);
					}
					data[2] = 0x06;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_mid_add:
					if (mEqDataInfo.m_bMid >= 0x14) {
						data[3] = 0x14;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bMid  + 1);
					}
					data[2] = 0x05;

					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_mid_sub:
					if (mEqDataInfo.m_bMid <= 0) {
						data[3] = (byte) 0;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bMid- 1);
					}
					data[2] = 0x05;

					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_bass_add:
					if (mEqDataInfo.m_bBass >= 0x14) {
						data[3] = (byte) 0x14;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bBass  + 1);
					}
					data[2] = 0x04;

					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_bass_sub:
					if (mEqDataInfo.m_bBass <= 0) {
						data[3] = (byte) 0;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bBass - 1);
					}
					data[2] = 0x04;

					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_balance_left:
					if (mEqDataInfo.m_bBal <= 0) {
						data[3] = (byte)0;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bBal - 1);
					}
					data[2] = 0x02;

					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_balance_up:
					if (mEqDataInfo.m_bFad <= 0) {
						data[3] = (byte) 0;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bFad  - 1);
					}
					data[2] = 0x03;

					sendCmdToCan(data, data.length);

					break;
				case R.id.btn_balance_right:
					if (mEqDataInfo.m_bBal >= 0x14) {
						data[3] = (byte) 0x14;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bBal   + 1);
					}
					data[2] = 0x02;

					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_balance_down:
					if (mEqDataInfo.m_bFad >= 0x14) {
						data[3] = (byte) 0x14;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bFad  + 1);
					}
					data[2] = 0x03;

					sendCmdToCan(data, data.length);
					break;

				case R.id.btn_vol_add:
					data[2] = 0x01;
					data[3] = 0x01;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_vol_sub:
					data[2] = 0x01;
					data[3] = (byte) 0xFF;
					sendCmdToCan(data, data.length);
					break;
				case R.id.tv_SurroundSound:
					data[2] = 0x08;
					data[3] = (byte) ((mEqDataInfo.m_bSurroundSound + 1) % 2);
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_speed_add:
					data[2] = 0x07;
					if (mEqDataInfo.m_bSpeedOfLinkage >= 3) {
						data[3] = 3;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
					}
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_speed_sub:
					data[2] = 0x07;
					if (mEqDataInfo.m_bSpeedOfLinkage <= 0) {
						data[3] = 0;
					}
					else {
						data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage - 1);
					}
					sendCmdToCan(data, data.length);
					break;
				default:
					break;
			}
		}
	}
	private void dialog() {
		AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());

		builder.setPositiveButton(R.string.str_to_road_fix, new DialogInterface.OnClickListener() {

			@Override
			public void onClick(DialogInterface dialog, int which) {
				// TODO Auto-generated method stub
				byte [] cmdArr=new byte[6];
				cmdArr[0]=0x04;
				cmdArr[1]=0x6D;
				cmdArr[2]=0x14;
				cmdArr[3]=0x01;
				cmdArr[4]=(byte)0xFF;
				cmdArr[5]=(byte)0xFF;

				sendCmdToCan(cmdArr,cmdArr.length);
				dialog.dismiss();
				handle360Video(true);
			}
		});
		builder.setNegativeButton(R.string.hw_bk_cancle, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialogInterface, int i) {
				dialogInterface.dismiss();
			}
		});
		builder.setMessage(R.string.str_road_fix_msg);
		builder.setTitle(R.string.str_road_fix);
		builder.show();
	}


	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickLeft(iSettingItem);
		byte[] cmdArr=new byte[6];
		cmdArr[0]=0x04;
		cmdArr[1]=0x6D;
		cmdArr[2]=0x00;
		cmdArr[3]=0x00;
		cmdArr[4]= (byte) 0xFF;
		cmdArr[5]= (byte) 0xFF;
		int bright_value=0;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.SystemInstrumentDisplayBright))) {
			bright_value = Integer.parseInt(item_meter_brightness.getShowValue());
			if (bright_value>0){
				bright_value=bright_value-1;
			}
			item_meter_brightness.setShowValue("" + bright_value);
			cmdArr[2]=0x27;
			cmdArr[3]=(byte) bright_value;
		}
		sendCmdToCan(cmdArr,cmdArr.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, CanBaseData.CanSetUIType1);
	}
	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickLeft(iSettingItem);
		byte[] cmdArr=new byte[6];
		cmdArr[0]=0x04;
		cmdArr[1]=0x6D;
		cmdArr[2]=0x00;
		cmdArr[3]=0x00;
		cmdArr[4]= (byte) 0xFF;
		cmdArr[5]= (byte) 0xFF;
		int bright_value=0;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.SystemInstrumentDisplayBright))) {
			bright_value = Integer.parseInt(item_meter_brightness.getShowValue());
			if (bright_value<10){
				bright_value=bright_value+1;
			}
			item_meter_brightness.setShowValue("" + bright_value);
			cmdArr[2]=0x27;
			cmdArr[3]=(byte) bright_value;
		}
		sendCmdToCan(cmdArr,cmdArr.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, CanBaseData.CanSetUIType1);
	}

	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key){
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
				sendStringCmd("046d1501ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
				sendStringCmd("046d1500ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
				sendStringCmd("046d0601ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
				sendStringCmd("046d0600ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
				sendStringCmd("046d0301ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
				sendStringCmd("046d0300ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
				sendStringCmd("046d0201ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
				sendStringCmd("046d0200ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
				sendStringCmd("046d0501ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
				sendStringCmd("046d0500ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
				sendStringCmd("046d0401ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
				sendStringCmd("046d0400ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_AIR:
				if(mServiceContext != null) {
					dealAirSet();
				}
				if(air_obj.getPowerFlag() != 1){
					sendStringCmd("023d0101");
					sendStringCmd("023d0100");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR:
				if(air_obj.getPowerFlag() != 0){
					sendStringCmd("023d0101");
					sendStringCmd("023d0100");
				}
				break;
			case VoiceCtrlContants.AIR_OPEN_AC:
				if(air_obj.getACFlag() != 1) {
					sendStringCmd("023d0201");
					sendStringCmd("023d0200");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_AC:
				if(air_obj.getACFlag() != 0) {
					sendStringCmd("023d0201");
					sendStringCmd("023d0200");
				}
				break;
			case VoiceCtrlContants.AIR_FAN_ADD:
				sendStringCmd("023d0b01");
				sendStringCmd("023d0b00");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC:
				sendStringCmd("023d0c01");
				sendStringCmd("023d0c00");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
				sendStringCmd("023d0d01");
				sendStringCmd("023d0d00");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
				sendStringCmd("023d0e01");
				sendStringCmd("023d0e00");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
				sendStringCmd("023d0f01");
				sendStringCmd("023d0f00");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
				sendStringCmd("023d1001");
				sendStringCmd("023d1000");
				break;
			case VoiceCtrlContants.AIR_OPEN_AUTO:
				if(air_obj.getAutoMode() != 1) {
					sendStringCmd("023d0401");
					sendStringCmd("023d0400");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_AUTO:
				if(air_obj.getAutoMode() != 0) {
					sendStringCmd("023d0401");
					sendStringCmd("023d0400");
				}
				break;
			case VoiceCtrlContants.AIR_INNER_CYCLE:
				if(air_obj.getCycleMode() != 1) {
					sendStringCmd("023d0701");
					sendStringCmd("023d0700");
				}
				break;
			case VoiceCtrlContants.AIR_OUT_CYCLE:
				if(air_obj.getCycleMode() != 2) {
					sendStringCmd("023d0701");
					sendStringCmd("023d0700");
				}
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
				if(air_obj.getFrontDisFog() != 1) {
					sendStringCmd("023d0501");
					sendStringCmd("023d0500");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
				if(air_obj.getFrontDisFog() != 0) {
					sendStringCmd("023d0501");
					sendStringCmd("023d0500");
				}
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
				if(air_obj.getRearDisFog() != 1) {
					sendStringCmd("023d0601");
					sendStringCmd("023d0600");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
				if(air_obj.getRearDisFog() != 0) {
					sendStringCmd("023d0601");
					sendStringCmd("023d0600");
				}
				break;
			case VoiceCtrlContants.AIR_OPEN_DUAL:
				if(air_obj.getDual() != 1) {
					sendStringCmd("023d2901");
					sendStringCmd("023d2900");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_DUAL:
				if(air_obj.getDual() != 0) {
					sendStringCmd("023d2901");
					sendStringCmd("023d2900");
				}
				break;
			case VoiceCtrlContants.AIR_WIND_MODE:
				sendStringCmd("023d1501");
				sendStringCmd("023d1500");
				break;
			case VoiceCtrlContants.AIR_PALL_WIND_MODE:
				sendStringCmd("023d1a01");
				sendStringCmd("023d1a00");
				break;
			case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
				sendStringCmd("023d1b01");
				sendStringCmd("023d1b00");
				break;
			case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
				sendStringCmd("023d1d01");
				sendStringCmd("023d1d00");
				break;
			case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
				sendStringCmd("023d1c01");
				sendStringCmd("023d1c00");
				break;

		}
	}
}
