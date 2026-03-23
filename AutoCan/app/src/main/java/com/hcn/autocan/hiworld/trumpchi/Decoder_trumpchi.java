/**
 *
 */
package com.hcn.autocan.hiworld.trumpchi;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.autocan.oudi.Wuling.ChargeFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.util.Utility;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import com.hcn.common.*;
/**
 * @author lhr
 *2018-09-26
 */
public class Decoder_trumpchi  extends CanDataBaseDecorder{


	private String TAG=MyContants.TAG+"trumpchi-->";
	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	private IAir air_obj_rear;
	private FrontRadarWindow mFrontRadarView = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private  CanData_Trumpchi mCanbusData;
	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_ac_max,
			R.id.air_set_cycle_auto,
	};

	int [] VISIBLE_ID= {
			R.id.air_set_ion,
	};

	int [] AIR_INVISIBLE_ID_GA4 = {
			R.id.air_set_ac_max,
			R.id.air_set_cycle_auto,
			R.id.air_set_dual,
	};

	int[] AIR_INVISIBLE_ID_AION = {
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_ac_max,
	};

	int[] AIR_VISIBLE_ID_AION = {
			R.id.air_set_ion,
	};

	int[] AIR_INVISIBLE_ID_GS8 = {
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_ac_max,
	};

	int[] AIR_VISIBLE_ID_GS8 = {
			R.id.air_set_rear,
			R.id.air_set_ion,
	};

	int[] INVISIBLE_ID_REAR_GS8 = {
			R.id.air_set_back_heat_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_cycle_btn_rear,
			R.id.air_set_left_heat_rear,
			R.id.air_set_right_heat_rear,
			R.id.air_set_ac_rear,
			R.id.air_set_dual_rear,
	};

	private RadarOnClick mRadarOnClick = null;

	int[][] Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_info, R.string. main_carinfo },
	};
	int[][] Menu_GE3 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_info, R.string. main_carinfo },
			{ R.drawable.can_power, R.string. hwt_power },
	};
	int[][] Menu_GS5 = {
//			{ R.drawable.can_setting, R.string.main_canset },
//			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_info, R.string. main_carinfo },
	};

	SharedPreferencesUtil mSharedPreferencesUtil = null;
	/**
	 * @param mContext
	 */
	public Decoder_trumpchi(Context mContext) {
		super(mContext);
		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
		air_obj=new AIR();
		air_obj_rear = new AIR();
		if(AutoCanBusType.eCBT_HW_TRUMPCHI_AION == CanApp.getCanBusType()){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_AION);
			air_obj.setVisibleID(AIR_VISIBLE_ID_AION);
		}else if(AutoCanBusType.eCBT_HW_TRUMPCHI_17GS8 == CanApp.getCanBusType()){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_GS8);
			air_obj.setVisibleID(AIR_VISIBLE_ID_GS8);
			air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR_GS8);
		} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TRUMPCHI_GA4){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_GA4);
			air_obj.setVisibleID(VISIBLE_ID);
		} else {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
			air_obj.setVisibleID(VISIBLE_ID);
		}
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		if (mCanbusData == null) {
			mCanbusData = new CanData_Trumpchi();
		}

		// 带全景车型 不显示雷达。
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GS5_360
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TRUMPCHI_17GS8) {
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GS5_360) {
				mRadarVedioView.SetRadarDisplay(2, true);
			}
			mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
			mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);

			Button btn=null;
			btn=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
			btn.setText(getStr(R.string.hw_cq_cam_front_right));

			btn=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
			btn.setText(getStr(R.string.hw_cq_cam_horizontal_all));

			btn=(Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
			btn.setText(getStr(R.string.hw_cq_cam_vertical_all));
			btn.setVisibility(View.VISIBLE);
			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
				@Override
				public void OnTouch(View v, MotionEvent  event) {
					switch(event.getAction())
					{
						case MotionEvent.ACTION_DOWN:
							layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
							if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GS5_360) {
								layout_360_ctrl.setVisibility(View.VISIBLE);
								layout_360_ctrl=null;
								ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
								camera_close.setVisibility(View.VISIBLE );
								camera_close=null;
								mHandler.removeMessages(DISMISS_ICON);
								mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
							}else {
								layout_360_ctrl.setVisibility(View.GONE);
								layout_360_ctrl=null;
								ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
								camera_close.setVisibility(View.GONE );
								camera_close=null;
							}


							if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TRUMPCHI_17GS8){
								byte[] cmd = new byte[8];
								cmd[0] = (byte) 0x06;
								cmd[1] = (byte) 0x2C;
								cmd[2] = (byte) 0x01;
								int mX = (int) (event.getX() / Util.getResolutionX() * 1024);
								int mY = (int) (event.getY() / Util.getResolutionY() * 1000);
								cmd[3] = (byte) (mX >> 8);
								cmd[4] = (byte) (mX & 0xff);
								cmd[5] = (byte) (mY >> 8);
								cmd[6] = (byte) (mY & 0xff);
								cmd[7] = 0x00;
								sendCmdToCan(cmd, cmd.length);
							}
							break;
						case MotionEvent.ACTION_MOVE:
							break;
						case MotionEvent.ACTION_UP:
							break;
					}
				}
			});
		}
		else
		{
			mRadarVedioView.SetRadarDisplay(0, true);
			mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		}

		InitSetting ();
	}

	private byte [] carinfoArr=null;
	private byte [] pannelArr=null;
	private byte [] airArr=null;
	private byte [] knobArr=null;
	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		byte[] carTypeData =new byte[4];
		carTypeData[0]=0x02;
		carTypeData[1]=0x24;
		carTypeData[2]=0x00;
		carTypeData[3]=0x0E;
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GA6)
		{
			carTypeData[2]=0x01;
		}
		else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GS4)
		{//15-17GS4
			carTypeData[2]=0x02;
		}	else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GS5
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GS5_360)
		{
			carTypeData[2]=0x03;
		}
		else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GS3)
		{
			carTypeData[2]=0x04;
		}
		else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GA4)
		{//GA4 & 18GS4
			carTypeData[2]=0x06;
		}
		else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GE3)
		{//新能源车型
			carTypeData[2]=0x07;
		}
		else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TRUMPCHI_20GS4){
			//20GS4
			carTypeData[2]=0x08;
		}
		else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TRUMPCHI_AION){
			//aian
			carTypeData[2]=0x09;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TRUMPCHI_17GS8){
			carTypeData[2]=0x0A;
		}
		sendCmdToCan(carTypeData,4);
	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanData_Trumpchi();
		}
		return mCanbusData;

	}

	@Override
	public void onChargeFragmentClickListen() {
		super.onChargeFragmentClickListen();
		byte[] data = new byte[12];
		data[0] = (byte) 0x0A;
		data[1] = (byte) 0x6E;
		data[2] = (byte) mCanbusData.mChargingMode;
		data[3] = (byte) mCanbusData.mBeginHour;
		data[4] = (byte) mCanbusData.mBeginMin;
		data[5] = (byte) mCanbusData.mEndHour;
		data[6] = (byte) mCanbusData.mEndMin;
		data[7] = (byte) ( 128*mCanbusData.mCycleMode + 64*mCanbusData.mMonday + 32*mCanbusData.mTuesday
				+ 16*mCanbusData.mWedsday + 8*mCanbusData.mThursday + 4*mCanbusData.mFriday
				+ 2*mCanbusData.mSaturday + mCanbusData.mSunday);
		data[8] = (byte) 0x00;
		data[9] = (byte) 0x00;
		data[10] = (byte) 0x00;
		data[11] = (byte) 0x00;
		sendCmdToCan(data, data.length);
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[1])
		{
			case 0x11:
				if(!Util.checkDiff(pData,carinfoArr,pData[0],2))
				{
					return false;
				}
				ReadCarInfo(pData, size);
				carinfoArr=pData;
				break;
			case 0x12:
				ReadDoorInfo(pData, size);
				break;
			case 0x18:
				ReadRightVideo(pData, size);
				break;
			case 0x22:
				if(!Util.checkDiff(pData,knobArr,pData[0],2)) {
					return false;
				}
				knobArr=pData;
				ReadKnob(pData, size);
				break;
			case 0x31:
				if(!Util.checkDiff(pData,airArr,pData[0],2)) {
					return false;
				}
				ReadAirInfo(pData, size);
				airArr=pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case 0x32:
			case 0x25:
				ReadCarMsg(pData, size);
				break;
			case 0x41:
				ReadRadarInfo(pData, size);
				break;
			case 0x21://面板按键
				if(!Util.checkDiff(pData,pannelArr,pData[0],2)) {
					return false;
				}
				pannelArr=pData;
				release_type=2;
				if((pData[3] & 0xff) == 1){
					panelClick(pData[2] & 0xFF);
					press_type=2;
				}else{
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case (byte) 0x96:
				ReadSettingInfo(pData, size);
				break;
			case (byte) 0xE8:
				Read360Info(pData, size);
				break;
			case (byte) 0xF0:
				updateVersionInfo(mCanbusData,pData, size);
				break;
			case (byte)0x3E:
				readEnergyInfo(pData, size);
				break;
			case (byte)0x67:
				readChargingSetting(pData, size);
				break;
		}
		return false;
	}

	private void ReadRightVideo(byte[] pData, int size){
		if(itemRightVideo != null && itemRightVideo.getItemIndex() == 1){
			if(Util.getData(pData[3],7) == 1){
				handleRightVideo(true);
			}else {
				handleRightVideo(false);
			}
		}
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadCarMsg(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(pData[1]==0x32)
		{
			mCanbusData.setRotation_rate(Util.get2byteToInt(pData[4], pData[5]));
			mCanbusData.setSpeed(Util.get2byteToInt(pData[6], pData[7]));
			Log.i(TAG, "speed "+mCanbusData.getSpeed());
		}

		if(pData[1]==0x25)
		{
			mCanbusData.setLink_status(pData[2]&0xff);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadLightInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		Log.i(TAG, "data "+Util.getData(pData[3],6,6));
//
//		item_right_light.setItemIndex(Util.getData(pData[3],7,7));
//		item_left_light.setItemIndex(Util.getData(pData[3],6,6));
//		item_two_light.setItemIndex(Util.getData(pData[3],3,3));
//		InitSetting();
//		 mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
//		  NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void Read360Info(byte[] pData, int size) {
		// TODO Auto-generated method stub
		mCanbusData.setStatus_360(pData[2]);
		mCanbusData.setMode_360(pData[3]);


		//open 360
		if(mCanbusData.getStatus_360()==1)
		{
			handle360Video(true);
		}else 	if(mCanbusData.getStatus_360()==0)
		{
			handle360Video(false);
		}
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		if(Util.get1byteToShort(pData[2])==2)
		{
			item_language.setItemIndex(1);
		}else if(Util.get1byteToShort(pData[2])==1)
		{
			item_language.setItemIndex(0);
		}

		item_air_auto_status.setItemIndex(Util.getData(pData[3], 7, 7));
		item_air_auto_cycle.setItemIndex(Util.getData(pData[3], 6, 6));

		if(Util.getData(pData[3], 4, 5)<3)
		{
			item_air_comfort.setItemIndex(Util.getData(pData[3], 4, 5));
		}

		item_flz_mode.setItemIndex(Util.getData(pData[3], 3, 3));
		item_left_chair_heat.setItemIndex(Util.getData(pData[4], 7, 7));
		item_right_chair_heat.setItemIndex(Util.getData(pData[4], 6, 6));
		item_chair_welcome.setItemIndex(Util.getData(pData[4], 5, 5));
		item_key_auto_recogn.setItemIndex(Util.getData(pData[4], 4, 4));

		item_speed_set.setItemIndex(Util.get1byteToShort(pData[5]));

		Log.i(TAG, "speed  "+Util.get1byteToShort(pData[5]));

		if(Util.get1byteToShort(pData[6])<3)
		{
			item_meter_volume.setItemIndex(Util.get1byteToShort(pData[6]));
		}

		item_remote_power_time.setItemIndex(Util.get1byteToShort(pData[7]));
		item_remote_start_time.setItemIndex(Util.get1byteToShort(pData[8]));

		if(Util.get1byteToShort(pData[9])<3)
		{
			item_turn_mode.setItemIndex(Util.get1byteToShort(pData[9]));
		}

		item_elec_unlock.setItemIndex(Util.getData(pData[10], 7, 7));
		item_speed_lock.setItemIndex(Util.getData(pData[10], 6, 6));
		item_auto_unlock.setItemIndex(Util.getData(pData[10], 5, 5));
		item_elec_win.setItemIndex(Util.getData(pData[10], 4, 4));
		item_front_wiper.setItemIndex(Util.getData(pData[10], 3, 3));
		item_rear_wiper.setItemIndex(Util.getData(pData[10], 2, 2));
		item_rear_mirror.setItemIndex(Util.getData(pData[10], 1, 1));
		if(Util.getData(pData[11],6,7)<3)
		{
			item_follow_home.setItemIndex(Util.getData(pData[11],6,7));
		}

		item_fog_turn_assist.setItemIndex(Util.getData(pData[11], 5, 5));
		item_day_light.setItemIndex(Util.getData(pData[11], 4, 4));

		if(Util.getData(pData[11],2,3)<3)
		{
			item_auto_light.setItemIndex(Util.getData(pData[11],2,3));
		}

		item_atmos_ctrl.setItemIndex(Util.getData(pData[11], 1, 1));
		item_unlock_voice.setItemIndex(Util.getData(pData[12], 0, 0));

		item_0x1E.setItemIndex(Util.getData(pData[3],2));
		item_0x1F.setItemIndex(Util.getData(pData[3],0,1));
		item_0x20.setItemIndex(Util.getData(pData[11],0));
		item_0x21.setItemIndex(Util.getData(pData[12],6,7));
		item_0x22.setItemIndex(Util.getData(pData[12],4,5));
		item_0x28.setItemIndex(Util.getData(pData[12],3));
		item_0x29.setItemIndex(Util.getData(pData[12],2));
		item_0x23.setItemIndex(Util.getData(pData[13],7));
		item_0x24.setItemIndex(Util.getData(pData[13],6));
		item_0x25.setItemIndex(Util.getData(pData[13],5));
		item_0x26.setItemIndex(Util.getData(pData[13],4));
		item_0x27.setItemIndex(Util.getData(pData[13],0,3));
		InitSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}



	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
	                         int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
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

	/**
	 * @param pData
	 * @param size
	 */
	/**
	 * @param pData
	 * @param size
	 */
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
					goToOffset(old_knob,  K_SCROLL_R);
				}
				else if(pData[3]-old_knob<0){
					old_knob=Math.abs(pData[3]-old_knob);
					goToOffset(old_knob,K_SCROLL_L);
				}
				break;

		}
		old_knob=pData[3];
	}

	@Override
	public void goToOffset(int counter,int keyCode) {
//		Log.i(TAG, "deal offset "+counter);
//		Log.i(TAG, "deal code  "+keyCode);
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
		readAngleInfo(pData[8],pData[9]);
	}
	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		mRadarVedioView.mRearLeft = getRadarLevelFormDis(pData[2]);
		mRadarVedioView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
		mRadarVedioView.mRearMidRight =getRadarLevelFormDis(pData[4]);
		mRadarVedioView.mRearRight =getRadarLevelFormDis(pData[5]);
		mFrontRadarView.mRearLeft = getRadarLevelFormDis(pData[2]);
		mFrontRadarView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
		mFrontRadarView.mRearMidRight =getRadarLevelFormDis(pData[4]);
		mFrontRadarView.mRearRight =getRadarLevelFormDis(pData[5]);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
		else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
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
	private int getRadarLevelFormDis(int data){

		int radarData = 0;
		radarData=data&0xff;

		int level=0;
		if( radarData >0&&radarData<=30 ){
			level = 7;
		} else if( radarData >30&&radarData<=60 ){
			level = 6;
		}else if( radarData >60&&radarData<=90 ){
			level = 5;
		}else if( radarData >90&&radarData<=120 ){
			level = 4;
		}else if( radarData >120&&radarData<=140 ){
			level = 3;
		}else if( radarData >140&&radarData<=160){
			level = 2;
		}else if( radarData >=160&&radarData<=180){
			level = 1;
		}else{
			level = 8;
		}
		return level;
	}


	/**
	 * @param pData
	 * @param size
	 */
	int  old_outdoor_data=0;
	int temp_unit=1;
	int old_rear_air = 0;
	private void ReadAirInfo(byte[] pData, int size) {

		air_obj.airPower(Util.getData(pData[2],6,6));
		if( Util.getData(pData[2],5) == 1){
			air_obj.ACMax(2);
		}else {
			air_obj.ACMax(0);
		}
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.AC(Util.getData(pData[2],0,1));

		air_obj.setIon(Util.getData(pData[3],7,7));
		air_obj.autoMode(Util.getData(pData[3], 3, 3));

		air_obj.frontDisFog(Util.getData(pData[4],4,4));
		air_obj.rearDisFog(Util.getData(pData[4],5,5));

		air_obj.rightChairHeat(Util.getData(pData[4],2,3));
		air_obj.leftChairHeat(Util.getData(pData[4],0,1));

		if(Util.getData(pData[3],4,5)==0) {
			air_obj.cycleMode(1); //内
		}else if(Util.getData(pData[3],4,5)==1) {
			air_obj.cycleMode(2); //外
		}else if(Util.getData(pData[3],4,5)==2) {
			air_obj.cycleMode(3); //Auto
		}

		air_obj.leftChairWind(Util.getData(pData[5],6,7));
		air_obj.rightChairWind(Util.getData(pData[5],4,5));

		air_obj.windMode(dealWindMode( pData[6]));
		air_obj.windLevelMax(7);
		air_obj.windLevel( pData[7] );

		if((pData[8]&0xFF) == 0xFE){
			air_obj.setLeftTemp( "LOW");
		}else if((pData[8]&0xFF) == 0xFF){
			air_obj.setLeftTemp( "HI");
		}else{
			float   temp=  (float) (Util.get1byteToShort(pData[8])*0.5);
			air_obj.setLeftTemp( ""+temp+"℃");
			if(pData[8]==0)
			{
				air_obj.setLeftTemp("_._");
			}
		}

		if((pData[9]&0xFF) == 0xFE) {
			air_obj.setRightTemp( "LOW");
		}else if((pData[9]&0xFF) == 0xFF){
			air_obj.setRightTemp( "HI");
		}else{
			float   temp=  (float) (Util.get1byteToShort(pData[9])*0.5);
			air_obj.setRightTemp( ""+temp+"℃");

			if(pData[9]==0)
			{
				air_obj.setRightTemp("_._");
			}
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TRUMPCHI_17GS8){
			air_obj_rear.airPower(Util.getData(pData[10],6));
			air_obj_rear.autoMode(Util.getData(pData[10],4));
			air_obj_rear.windMode(dealRearWindMode(Util.getData(pData[10],0,3)));
			air_obj_rear.windLevel(pData[11] & 0xff);

			if( (pData[12] & 0xff) == 0xFE){
				air_obj_rear.setLeftTemp("LO");
				air_obj_rear.setRightTemp("LO");
			}else if( (pData[12] & 0xff) == 0xFF){
				air_obj_rear.setLeftTemp("HI");
				air_obj_rear.setRightTemp("HI");
			}else {
				float tempValue = (pData[12] & 0xff) * 0.5f;
				air_obj_rear.setLeftTemp(tempValue + getStr(R.string.Centigrade));
				air_obj_rear.setRightTemp(tempValue + getStr(R.string.Centigrade));
			}
		}
		int rear_info = Util.get3byteToInt(pData[10], pData[11], pData[12]);
		if(old_rear_air != rear_info ){
			if ( Util.getData(pData[10], 5) == 1 && CanApp.air_show) {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
				mAirView_rear.Refresh();
			} else {
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
			}
			old_rear_air = rear_info;
		}else{
			//刷前空调
			if(Util.isPort()){
				if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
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
			}else{//横屏
				if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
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
				//remain
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x05:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x08://上一曲，菜单左
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09://下一曲，菜单右
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0A://
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x67:
				if(!Util.openWeChat(mServiceContext)){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;//无微信助手,打开蓝牙电话
				}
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

	private int dealRearWindMode(int data){
		switch (data){
			case 0x00:
				return MyContants.WM_NULL;
			case 0x01:
				return MyContants.WM_DOWN;
			case 0x02:
				return MyContants.WM_PARALLEL;
			case 0x03:
				return MyContants.WM_PARALLEL_DOWN;
		}
		return MyContants.WM_NULL;
	}

	private int dealWindMode(int data)
	{
		switch(data)
		{
			case 0x00:
				return 0;
			case 0x03:
				return MyContants.WM_DOWN;
			case 0x05:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x06:
				return MyContants.WM_PARALLEL;
			case 0x0B:
				return MyContants.WM_UP;
			case 0x0C:
				return MyContants.WM_UP_DOWN;
			case 0x0D:
				return MyContants.WM_UP_PARALLEL;
			case 0x0E:
				return MyContants.WM_UP_PARALLEL_DOWN;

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
	 * @param dataH
	 */
	private void readAngleInfo(byte dataH,byte dataL) {
		//为了做到兼容，不管带不带360 都显示动态轨迹。客户可以手动隐藏 动态轨迹
		int eps = 0;
		int direction = 0;
		eps =(int) (( (dataH&0xff)*256+Util.get1byteToShort(dataL)) *0.1);

		if(Util.getData(dataH, 7, 7)==1)
		{
			direction = 1;
			eps=-(6000-eps);
			eps=eps/10;
			eps=(55-eps);
		}else
		{
			direction = -1;
			eps=eps/10;
		}

//		Log.i(TAG, "esp "+eps);
//		Log.i(TAG, "direction "+direction);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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

	private String old_radio="";
	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		byte []  srcCmd=new byte[15];
		for(int index=0;index<srcCmd.length;index++)
		{
			srcCmd[index]=0x20;
		}
		srcCmd[0] = 0x0D;
		srcCmd[1] = (byte) 0xD2;
		srcCmd[2] = 0x01; //FM1
		String tail="";
		if(RadioInfoData.RadioInfo_Freq % 100==0)
		{
			tail="00";
		}else
		{
			tail=""+RadioInfoData.RadioInfo_Freq % 100;
		}
		String freq = "";
		if (RadioInfoData.RadioInfo_band < 3) {
			if(RadioInfoData.RadioInfo_Freq / 100<100)
			{
				freq = " "+(RadioInfoData.RadioInfo_Freq / 100) + "." +tail;
			}else
			{
				freq = (RadioInfoData.RadioInfo_Freq / 100) + "." + tail;
			}
			freq = freq+"MHZ";
		}
		else {
			srcCmd[2]=0x04;
			freq = RadioInfoData.RadioInfo_Freq + "";
			freq = freq+"KHZ";
		}

		//	if(!old_radio.equals(freq))
		{
			sendSrcCmd(srcCmd,freq);
		}
		old_radio=freq;
		srcCmd=null;
		freq=null;
		return false;

	}
	public void  sendSrcCmd(byte [] srcCmd,String cmd)
	{

		byte[] tem=null;
		int temp=0;
		int i=0;

		try {
			tem=new byte[cmd.getBytes("ISO-8859-1").length];
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			tem=cmd.getBytes("ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if(tem.length>12) {
			temp = 12;
		} else {
			temp = tem.length;
		}

		for(i=0;i<temp;i++)
		{
			srcCmd[i+3]= tem[i];

		}

		sendCmdToCan(srcCmd, srcCmd.length);
	}
	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		// TODO Auto-generated method stub
		super.ModeChangCallBack(curMode, arg1);

		byte []  srcCmd=new byte[15];
		for(int index=0;index<srcCmd.length;index++)
		{
			srcCmd[index]=0x20;
		}
		srcCmd[0] = 0x0D;
		srcCmd[1] = (byte) 0xD2;
		srcCmd[2] = 0x01; //FM1

		switch (curMode) {
			case AppMode.TUNER:
				//	RadioInfo();
				return;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				srcCmd[2] = 0x0D; //FM1
				sendCmdToCan(srcCmd, srcCmd.length);
				srcCmd=null;
				//pData[2] = 0x0d;
				break;
			case AppMode.DVD:
				//pData[2] = 0x07;
				break;
			case AppMode.TV:
				//	pData[2] = 0x08;
				break;
			case AppMode.NAVI:
				Log.i(TAG, "mode "+curMode);
				srcCmd[2] = 0x09; //FM1
				sendCmdToCan(srcCmd, srcCmd.length);
				srcCmd=null;
				break;
			case AppMode.IPOD:
				//	pData[2] = 0x0b;
				break;
			case AppMode.AUX:
				srcCmd[2] = 0x0C; //FM1
				sendCmdToCan(srcCmd, srcCmd.length);
				srcCmd=null;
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
			case 0x04:
				mCurrentSWCKeyCode = K_BAND;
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
			case 0x11:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x25:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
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

			case 0x2D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x36:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x38:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x39:
				mCurrentSWCKeyCode = K_SCAN;
				break;
			case 0x3F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			default:
				break;
		}
	}

	ISettingItem item_language ;
	ISettingItem item_air_auto_status;
	ISettingItem item_air_auto_cycle;
	ISettingItem item_air_comfort;
	ISettingItem item_left_chair_heat;
	ISettingItem item_right_chair_heat;
	ISettingItem item_speed_set;
	ISettingItem item_meter_volume;
	ISettingItem item_remote_power_time;
	ISettingItem item_remote_start_time;
	ISettingItem item_turn_mode;
	ISettingItem item_elec_unlock;
	ISettingItem item_speed_lock;
	ISettingItem item_auto_unlock;
	ISettingItem item_elec_win;
	ISettingItem item_front_wiper;
	ISettingItem item_rear_wiper;
	ISettingItem item_follow_home;
	ISettingItem item_fog_turn_assist;
	ISettingItem item_day_light;
	ISettingItem item_auto_light;
	ISettingItem item_flz_mode;
	ISettingItem item_chair_welcome;
	ISettingItem item_key_auto_recogn;
	ISettingItem item_rear_mirror;
	ISettingItem item_unlock_voice;
	ISettingItem item_atmos_ctrl;
	ISettingItem item_0x1E;
	ISettingItem item_0x1F;
	ISettingItem item_0x20;
	ISettingItem item_0x21;
	ISettingItem item_0x22;
	ISettingItem item_0x23;
	ISettingItem item_0x24;
	ISettingItem item_0x25;
	ISettingItem item_0x26;
	ISettingItem item_0x27;
	ISettingItem item_0x28;
	ISettingItem item_0x29;
	ISettingItem item_0x2A;

	//add by jeremy
	//energy setting
	ISettingItem item_energy_recycle;

	//		ISettingItem item_left_light ;
//		ISettingItem item_right_light ;
//		ISettingItem item_two_light;
	ArrayList<ISettingItem> settingList ;
	IMenuItem menu ;
	ArrayList<IMenuItem> allMenu=null ;

	String[][] open_close =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"",""}};

	ISettingItem itemRightVideo;
	private void InitSetting()
	{
		if(allMenu==null)
		{
			allMenu=new ArrayList<IMenuItem>();
		}
		if(item_language==null)
		{
			item_language=new SettingItem() ;
			item_air_auto_status=new SettingItem() ;
			item_air_auto_cycle=new SettingItem() ;
			item_air_comfort=new SettingItem() ;
			item_left_chair_heat=new SettingItem() ;
			item_right_chair_heat=new SettingItem() ;
			item_meter_volume=new SettingItem() ;
			item_turn_mode=new SettingItem() ;
			item_elec_unlock=new SettingItem() ;
			item_speed_lock=new SettingItem() ;

			item_auto_unlock=new SettingItem() ;
			item_elec_win=new SettingItem() ;
			item_front_wiper=new SettingItem() ;
			item_rear_wiper=new SettingItem() ;
			item_follow_home=new SettingItem();
			item_fog_turn_assist=new SettingItem();
			item_day_light=new SettingItem();
			item_auto_light=new SettingItem();
			item_flz_mode=new SettingItem();
			item_chair_welcome=new SettingItem();

			item_key_auto_recogn=new SettingItem();
			item_rear_mirror=new SettingItem();
			item_unlock_voice=new SettingItem();
			item_atmos_ctrl=new SettingItem();
//					item_left_light =new SettingItem();
//					item_right_light=new SettingItem() ;
//					item_two_light=new SettingItem();
			item_0x1E = new SettingItem();
			item_0x1F = new SettingItem();
			item_0x20 = new SettingItem();
			item_0x21 = new SettingItem();
			item_0x22 = new SettingItem();
			item_0x23 = new SettingItem();

			item_0x24 = new SettingItem();
			item_0x25 = new SettingItem();
			item_0x26 = new SettingItem();
			item_0x27 = new SettingItem();

			item_0x28 = new SettingItem();
			item_0x29 = new SettingItem();
			item_0x2A = new SettingItem();

			itemRightVideo = new SettingItem();

			item_energy_recycle = new SettingItem();

			settingList=new ArrayList<ISettingItem>();
			menu=new MenuItem();
		}

		/**=================开关类设置项模板======================*/
		item_language.setItemTitle(getStr(R.string.hw_gm_private_language));
		String[][] language =
				{{getStr(R.string.hw_gm_private_lang_ch),getStr(R.string.hw_gm_private_lang_eng)}
						,{"029B0100","029B0101"}};

		item_language.setItemDialogStr(language);
		/**=========================================*/


		item_air_auto_status.setItemTitle(getStr(R.string.hw_cq_air_auto_status));
		String[][] air_auto_status =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B0200","029B0201"}};
		item_air_auto_status.setItemDialogStr(air_auto_status);

		item_air_auto_cycle.setItemTitle(getStr(R.string.hw_cq_air_auto_cycle));
		String[][] air_auto_cycle =
				{{getStr(R.string.hw_cq_manual),getStr(R.string.hw_cq_auto)}
						,{"029B0300","029B0301"}};
		item_air_auto_cycle.setItemDialogStr(air_auto_cycle);

		item_air_comfort.setItemTitle(getStr(R.string.hw_cq_air_comfort));
		String[][] air_comfort =
				{{getStr(R.string.hw_cq_comfort_slow),getStr(R.string.hw_cq_comfort_nomal),getStr(R.string.hw_cq_comfort_quick)}
						,{"029B0400","029B0401","029B0402"}};
		item_air_comfort.setItemDialogStr(air_comfort);

		item_left_chair_heat.setItemTitle(getStr(R.string.hw_cq_left_chair_heat));
		String[][] left_chair_heat =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B0500","029B0501"}};
		item_left_chair_heat.setItemDialogStr(left_chair_heat);

		item_right_chair_heat.setItemTitle(getStr(R.string.hw_cq_right_chair_heat));
		String[][] right_chair_heat =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B0600","029B0601"}};
		item_right_chair_heat.setItemDialogStr(right_chair_heat);


		if(item_speed_set==null) {
			item_speed_set = new SettingItem();
			Object[][] speed_set =
					{{R.string.golf_Minimum}
							, {"029B07"  }};
			item_speed_set.setItemDialogObject(speed_set);
			item_speed_set.setItemTitleRid(R.string.hw_cq_speed_set);
			item_speed_set.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_speed_set.setItemIndexMax(20);
			item_speed_set.setItemIndexMin(0);
			item_speed_set.setItemIndexSetup(1);
			item_speed_set.setUnit("0 km/h");
		}
		item_meter_volume.setItemTitle(getStr(R.string.hw_cq_meter_volume));
		String[][] meter_volume =
				{{getStr(R.string.hw_cq_low),getStr(R.string.hw_cq_mid),getStr(R.string.hw_cq_high)}
						,{"029B0800","029B0801","029B0802"}};
		item_meter_volume.setItemDialogStr(meter_volume);

		/**============加减类设置项模板==========================*/
		if(item_remote_power_time==null)
		{
			item_remote_power_time = new SettingItem();
			Object[][] remote_power_time =
					{{R.string.golf_Minimum}
							, {"029B09"  }};
			item_remote_power_time.setItemDialogObject(remote_power_time);
			item_remote_power_time.setItemTitleRid(R.string.hw_cq_remote_power_time);
			item_remote_power_time.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_remote_power_time.setItemIndexMax(30);
			item_remote_power_time.setItemIndexMin(0);
			item_remote_power_time.setItemIndexSetup(1);
			item_remote_power_time.setUnit(" "+getStr(R.string.hw_time_unit_min));
		}
		/**==========================================*/
		if(item_remote_start_time==null)
		{
			item_remote_start_time = new SettingItem();
			Object[][] remote_start_time =
					{{R.string.golf_Minimum}
							, {"029B0A"  }};
			item_remote_start_time.setItemDialogObject(remote_start_time);
			item_remote_start_time.setItemTitleRid(R.string.hw_cq_remote_start_time);
			item_remote_start_time.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_remote_start_time.setItemIndexMax(30);
			item_remote_start_time.setItemIndexMin(0);
			item_remote_start_time.setItemIndexSetup(1);
			item_remote_start_time.setUnit(" "+getStr(R.string.hw_time_unit_min));
		}
		item_turn_mode.setItemTitle(getStr(R.string.hw_cq_turn_mode));
		String[][] turn_mode =
				{{getStr(R.string.hw_cq_sport),getStr(R.string.hw_cq_standard),getStr(R.string.hw_cq_comfort)}
						,{"029B0B00","029B0B01","029B0B02"}};
		item_turn_mode.setItemDialogStr(turn_mode);

		item_elec_unlock.setItemTitle(getStr(R.string.hw_cq_elec_unlock));
		String[][] elec_unlock =
				{{getStr(R.string.hw_gm_all_door),getStr(R.string.hw_cq_only_left_door)}
						,{"029B0C00","029B0C01"}};
		item_elec_unlock.setItemDialogStr(elec_unlock);

		item_speed_lock.setItemTitle(getStr(R.string.hw_cq_speed_lock));
		String[][] speed_lock =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B0D00","029B0D01"}};
		item_speed_lock.setItemDialogStr(speed_lock);

		item_auto_unlock.setItemTitle(getStr(R.string.hw_cq_auto_unlock));
		String[][] auto_unlock =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B0E00","029B0E01"}};
		item_auto_unlock.setItemDialogStr(auto_unlock);

		item_elec_win.setItemTitle(getStr(R.string.hw_cq_elec_win));
		String[][] elec_win =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B0F00","029B0F01"}};
		item_elec_win.setItemDialogStr(elec_win);

		item_front_wiper.setItemTitle(getStr(R.string.hw_cq_front_wiper));
		String[][] front_wiper =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B1000","029B1001"}};
		item_front_wiper.setItemDialogStr(front_wiper);

		item_rear_wiper.setItemTitle(getStr(R.string.hw_cq_rear_wiper));
		String[][] rear_wiper =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B1100","029B1101"}};
		item_rear_wiper.setItemDialogStr(rear_wiper);

		item_follow_home.setItemTitle(getStr(R.string.hw_cq_follow_home));
		String[][] follow_home =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_cq_only_near_light),getStr(R.string.hw_cq_fog_light)}
						,{"029B1200","029B1201","029B1202"}};
		item_follow_home.setItemDialogStr(follow_home);

		item_fog_turn_assist.setItemTitle(getStr(R.string.hw_cq_fog_turn_assist));
		String[][] fog_turn_assist =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B1300","029B1301"}};
		item_fog_turn_assist.setItemDialogStr(fog_turn_assist);

		item_day_light.setItemTitle(getStr(R.string.hw_cq_day_light));
		String[][] day_light =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B1400","029B1401"}};
		item_day_light.setItemDialogStr(day_light);

		item_auto_light.setItemTitle(getStr(R.string.hw_cq_auto_light));
		String[][] auto_light =
				{{getStr(R.string.hw_cq_low),getStr(R.string.hw_cq_mid),getStr(R.string.hw_cq_high)}
						,{"029B1500","029B1501","029B1502"}};
		item_auto_light.setItemDialogStr(auto_light);

		item_flz_mode.setItemTitle(getStr(R.string.hw_cq_flz_mode));
		String[][] flz_mode =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B1600","029B1601"}};
		item_flz_mode.setItemDialogStr(flz_mode);

		item_chair_welcome.setItemTitle(getStr(R.string.hw_cq_chair_welcome));
		String[][] chair_welcome =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B1700","029B1701"}};
		item_chair_welcome.setItemDialogStr(chair_welcome);

		item_key_auto_recogn.setItemTitle(getStr(R.string.hw_cq_key_auto_recogn));
		String[][] key_auto_recogn =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B1800","029B1801"}};
		item_key_auto_recogn.setItemDialogStr(key_auto_recogn);

		item_rear_mirror.setItemTitle(getStr(R.string.hw_cq_rear_mirror));
		String[][] rear_mirror =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B1900","029B1901"}};
		item_rear_mirror.setItemDialogStr(rear_mirror);

		item_unlock_voice.setItemTitle(getStr(R.string.hw_cq_unlock_voice));
		String[][] unlock_voice =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B1A00","029B1A01"}};
		item_unlock_voice.setItemDialogStr(unlock_voice);

		item_atmos_ctrl.setItemTitle(getStr(R.string.hw_cq_atmos_ctrl));
		String[][] atmos_ctrl =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B1B00","029B1B01"}};
		item_atmos_ctrl.setItemDialogStr(atmos_ctrl);

//					 item_left_light.setItemTitle(getStr(R.string.hw_gm_left_light));
//					 item_left_light.setItemDialogStr(open_close);
//					 item_left_light.setItemType(MyContants.SETTING_NO_DIALOG);
//
//					 item_right_light.setItemTitle(getStr(R.string.hw_gm_right_light));
//					 item_right_light.setItemDialogStr(open_close);
//					 item_right_light.setItemType(MyContants.SETTING_NO_DIALOG);
//
//					 item_two_light.setItemTitle(getStr(R.string.hw_cq_light_two));
//					 item_two_light.setItemDialogStr(open_close);
//					 item_two_light.setItemType(MyContants.SETTING_NO_DIALOG);

		item_energy_recycle.setItemTitle(getStr(R.string.hwt_energy_recycle));
		String[][] energy =
				{{getStr(R.string.hwt_off),getStr(R.string.hwt_low),getStr(R.string.hwt_high)}
						,{"026D0100","026D0101","026D0102"}};

		String[][] energy_aion =
				{{getStr(R.string.hwt_off),getStr(R.string.hwt_low),getStr(R.string.hwt_high),getStr(R.string.carset_mid)}
						,{"026D0100","026D0101","026D0102"}};
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TRUMPCHI_AION){
			item_energy_recycle.setItemDialogStr(energy_aion);
		}else {
			item_energy_recycle.setItemDialogStr(energy);
		}

		String[][] str_0x1E =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B1E00","029B1E01"}};
		item_0x1E.setItemTitle(getStr(R.string.str_air_intelligent));
		item_0x1E.setItemDialogStr(str_0x1E);

		String[][] str_0x1F =
				{{getStr(R.string.hw_bk_level_low),getStr(R.string.hw_bk_level_mid),getStr(R.string.hw_bk_level_high)}
						,{"029B1F00","029B1F01","029B1F02"}};
		item_0x1F.setItemTitle(getStr(R.string.AirAcProfile));
		item_0x1F.setItemDialogStr(str_0x1F);

		String[][] str_0x20 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B2000","029B2001"}};
		item_0x20.setItemTitle(getStr(R.string.Intelligentwelcomelight));
		item_0x20.setItemDialogStr(str_0x20);

		String[][] str_0x21 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_bk_level_low),getStr(R.string.hw_bk_level_mid),getStr(R.string.hw_bk_level_high)}
						,{"029B2100","029B2101","029B2102","029B2103"}};
		item_0x21.setItemTitle(getStr(R.string.energy_recycle));
		item_0x21.setItemDialogStr(str_0x21);

		String[][] str_0x22 =
				{{getStr(R.string.NormalMode),getStr(R.string.SportMode),getStr(R.string.ECOMode)}
						,{"029B2200","029B2201","029B2202"}};
		item_0x22.setItemTitle(getStr(R.string.instrument_mode));
		item_0x22.setItemDialogStr(str_0x22);

		String[][] str_0x23 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B2300","029B2301"}};
		item_0x23.setItemTitle(getStr(R.string.str_L_pedal));
		item_0x23.setItemDialogStr(str_0x23);

		String[][] str_0x24 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B2400","029B2401"}};
		item_0x24.setItemTitle(getStr(R.string.str_CREEP));
		item_0x24.setItemDialogStr(str_0x24);

		String[][] str_0x25 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B2500","029B2501"}};
		item_0x25.setItemTitle(getStr(R.string.str_energy_saving));
		item_0x25.setItemDialogStr(str_0x25);

		String[][] str_0x26 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B2600","029B2601"}};
		item_0x26.setItemTitle(getStr(R.string.str_winter_distance));
		item_0x26.setItemDialogStr(str_0x26);

		String[][] str_0x27 =
				{{getStr(R.string.str_0_h),getStr(R.string.str_1_h),
						getStr(R.string.str_2_h),getStr(R.string.str_3_h),
						getStr(R.string.str_4_h),getStr(R.string.str_5_h),
						getStr(R.string.str_6_h),getStr(R.string.str_7_h),
						getStr(R.string.str_8_h),getStr(R.string.str_9_h),
						getStr(R.string.str_10_h),getStr(R.string.str_11_h),getStr(R.string.str_12_h)}
						,{"029B2700","029B2701","029B2702","029B2703","029B2705","029B2706","029B2707"
						,"029B2708","029B2709","029B270A","029B270B","029B270C"}};
		item_0x27.setItemTitle(getStr(R.string.str_battery_insulation));
		item_0x27.setItemDialogStr(str_0x27);

		String[][] str_0x28 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B2800","029B2801"}};
		item_0x28.setItemTitle(getStr(R.string.ManualmirrorAngle));
		item_0x28.setItemDialogStr(str_0x28);

		String[][] str_0x29 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"029B2900","029B2901"}};
		item_0x29.setItemTitle(getStr(R.string.AutomirrorAngle));
		item_0x29.setItemDialogStr(str_0x29);

		item_0x2A.setItemTitle(getStr(R.string.str_mirror_angle_setting));
		item_0x2A.setItemType(MyContants.SETTING_ITEM_TYPE_CUSTOMIZE);
		item_0x2A.setValueVisible(false);

		String[][] strRightVideo =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"",""}};
		itemRightVideo.setItemTitle(getStr(R.string.HDF1_RightCameraState));
		itemRightVideo.setItemDialogStr(strRightVideo);
		int type = (Integer) mSharedPreferencesUtil.get("hw_trumpchii_right_video", 0);
		itemRightVideo.setItemIndex(type);

		settingList.clear();
		settingList=addToSettingItem(settingList, item_language);
		settingList=addToSettingItem(settingList, item_air_auto_status);
		settingList=addToSettingItem(settingList, item_air_auto_cycle);
		settingList=addToSettingItem(settingList, item_air_comfort);
		settingList=addToSettingItem(settingList, item_left_chair_heat);
		settingList=addToSettingItem(settingList, item_right_chair_heat);
		settingList=addToSettingItem(settingList, item_meter_volume);
		settingList=addToSettingItem(settingList, item_speed_set);
		settingList=addToSettingItem(settingList, item_remote_power_time);
		settingList=addToSettingItem(settingList, item_remote_start_time);

		settingList=addToSettingItem(settingList, item_turn_mode);
		settingList=addToSettingItem(settingList, item_elec_unlock);
		settingList=addToSettingItem(settingList, item_speed_lock);
		settingList=addToSettingItem(settingList, item_auto_unlock);
		settingList=addToSettingItem(settingList, item_elec_win);
		settingList=addToSettingItem(settingList, item_front_wiper);
		settingList=addToSettingItem(settingList, item_rear_wiper);
		settingList=addToSettingItem(settingList, item_follow_home);
		settingList=addToSettingItem(settingList, item_fog_turn_assist);
		settingList=addToSettingItem(settingList, item_day_light);

		settingList=addToSettingItem(settingList, item_auto_light);
		settingList=addToSettingItem(settingList, item_flz_mode);
		settingList=addToSettingItem(settingList, item_chair_welcome);
		settingList=addToSettingItem(settingList, item_key_auto_recogn);
		settingList=addToSettingItem(settingList, item_rear_mirror);
		settingList=addToSettingItem(settingList, item_unlock_voice);
		settingList=addToSettingItem(settingList, item_atmos_ctrl);
		settingList=addToSettingItem(settingList, item_0x1E);
		settingList=addToSettingItem(settingList, item_0x1F);
		settingList=addToSettingItem(settingList, item_0x20);

		settingList=addToSettingItem(settingList, item_0x21);
		settingList=addToSettingItem(settingList, item_0x22);
		settingList=addToSettingItem(settingList, item_0x23);
		settingList=addToSettingItem(settingList, item_0x24);
		settingList=addToSettingItem(settingList, item_0x25);
		settingList=addToSettingItem(settingList, item_0x26);
		settingList=addToSettingItem(settingList, item_0x27);
		settingList=addToSettingItem(settingList, item_0x28);
		settingList=addToSettingItem(settingList, item_0x29);
		settingList=addToSettingItem(settingList, item_0x2A);
		settingList=addToSettingItem(settingList, itemRightVideo);
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GE3){
			settingList = addToSettingItem(settingList, item_energy_recycle);
		}

		menu.setMenuTitle(getStr(R.string.hw_bk_setting_one));
		menu.setSettingItem(settingList);
		allMenu=addToMenu(allMenu, menu);
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList()
	{
		return allMenu;
	}

	@Override
	public ArrayList<ISettingItem> addToSettingItem(ArrayList<ISettingItem> itemList,ISettingItem settingItem ) {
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


	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	class ChangAnRadarOnClick implements RadarOnClick{
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
				case R.id.camera_change:
				{
					byte [] cmdChange =new byte[4];
					cmdChange[0]=(byte) 0x85;
					cmdChange[1]=0x02;
					cmdChange[2]=0x01;
					cmdChange[3]=0x00;
					if(mRadarVedioView.getLayout()!=null)
					{

					}
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange=null;
				}
				break;
				case R.id.crtl_360_front:
				{
					byte [] cmdChange =new byte[4];
					cmdChange[0]=0x02;
					cmdChange[1]=(byte) 0xF2;
					cmdChange[2]=0x07;
					cmdChange[3]=0x01;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange=null;
				}
				break;
				case R.id.crtl_360_rear:
				{
					byte [] cmdChange =new byte[4];
					cmdChange[0]=0x02;
					cmdChange[1]=(byte) 0xF2;
					cmdChange[2]=0x07;
					cmdChange[3]=0x03;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange=null;
				}
				break;
				case R.id.crtl_360_left:
				{
					byte [] cmdChange =new byte[4];
					cmdChange[0]=0x02;
					cmdChange[1]=(byte) 0xF2;
					cmdChange[2]=0x07;
					cmdChange[3]=0x07;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange=null;
				}
				break;
				case R.id.crtl_360_right:
				{
					byte [] cmdChange =new byte[4];
					cmdChange[0]=0x02;
					cmdChange[1]=(byte) 0xF2;
					cmdChange[2]=0x07;
					cmdChange[3]=0x08;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange=null;
				}
				break;
				case R.id.crtl_360_left_right:  //5 front_right
				{
					byte [] cmdChange =new byte[4];
					cmdChange[0]=0x02;
					cmdChange[1]=(byte) 0xF2;
					cmdChange[2]=0x07;
					cmdChange[3]=0x02;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange=null;
				}
				break;
				case R.id.crtl_360_vision_set:  //horizontal
				{
					byte [] cmdChange =new byte[4];
					cmdChange[0]=0x02;
					cmdChange[1]=(byte) 0xF2;
					cmdChange[2]=0x07;
					cmdChange[3]=0x04;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange=null;
				}
				break;
				case R.id.ctrl_360_serven:  //7
					Log.i(TAG, "ctrl_360_serven");
					byte [] cmdChange =new byte[4];
					cmdChange[0]=0x02;
					cmdChange[1]=(byte) 0xF2;
					cmdChange[2]=0x07;
					cmdChange[3]=0x05;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange=null;
					break;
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

	private static final int DISMISS_ICON=2;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch(msg.what)
		{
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
	}

	@Override
	public int[][] getMainMenuItemData() {
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GS5
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GS5_360) {
			return Menu_GS5;
		}
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GE3) {
			return Menu_GE3;
		}
		return Menu;
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[4];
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
			case R.id.air_set_sync:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x03;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x03;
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
					cmdByte[2]=0x0A;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x0A;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_palle:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x09;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x09;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_up:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x08;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x08;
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
			case R.id.air_set_ion:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x19;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=0x19;
					cmdByte[3]=0x01;
				}
				break;

			case R.id.air_set_left_heat:
				cmdByte[0]=(byte) 0x02;
				cmdByte[1]=(byte) 0x3B;

				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x0F;
					if(air_obj.getLeftChairHeat()==0)
					{
						cmdByte[3]=0x01;
					}else   if(air_obj.getLeftChairHeat()==1)
					{
						cmdByte[3]=0x02;
					}else   if(air_obj.getLeftChairHeat()==2)
					{
						cmdByte[3]=0x03;
					}else   if(air_obj.getLeftChairHeat()==3)
					{
						cmdByte[3]=0x00;
					}

				}
				break;
			case R.id.air_set_right_heat:

				cmdByte[0]=(byte) 0x02;
				cmdByte[1]=(byte) 0x3B;

				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[2]=0x10;
					if(air_obj.getRightChairHeat()==0)
					{
						cmdByte[3]=0x01;
					}else   if(air_obj.getRightChairHeat()==1)
					{
						cmdByte[3]=0x02;
					}else   if(air_obj.getRightChairHeat()==2)
					{
						cmdByte[3]=0x03;
					}else   if(air_obj.getRightChairHeat()==3)
					{
						cmdByte[3]=0x00;
					}
				}
				break;
			case R.id.air_set_left_t_add_rear:
			case R.id.air_set_right_t_add_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=0x20;
					cmdByte[3]=0x00;
				}else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=0x20;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_left_t_dec_rear:
			case R.id.air_set_right_t_dec_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=0x21;
					cmdByte[3]=0x00;
				}else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=0x21;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_auto_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=0x28;
					cmdByte[3]=0x00;
				}else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=0x28;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_dual:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=0x29;
					cmdByte[3]=0x00;
				}else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=0x29;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_fan_add_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=0x2A;
					cmdByte[3]=0x00;
				}else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=0x2A;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_fan_dec_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=0x2B;
					cmdByte[3]=0x00;
				}else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=0x2B;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_down_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=0x51;
					cmdByte[3]=0x00;
				}else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=0x51;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_palle_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=0x52;
					cmdByte[3]=0x00;
				}else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=0x52;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_pall_down_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=0x53;
					cmdByte[3]=0x00;
				}else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=0x53;
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_air_off_on_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=0x13;
					cmdByte[3]=0x00;
				}else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=0x13;
					cmdByte[3]=0x01;
				}
				break;
		}
		if(event.getAction()!=MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte,cmdByte.length);
			cmdByte=null;
		}

		return super.callBackOnTouch(v, event);
	}

	//add by jeremy
	private void readEnergyInfo(byte[] pData, int size){

		mCanbusData.mEnergyStream = pData[8]&0xFF;
		mCanbusData.mTotalMileage = ((pData[2]&0xFF) * 256 * 256 + (pData[3]&0xff) * 256 + (pData[4] & 0xff))  * 1.0f  / 10;
		mCanbusData.mRemainingMileage = (pData[5] & 0xff) * 256 + (pData[6] & 0xff);
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void readChargingSetting(byte[] pData, int size){

		mCanbusData.mChargingMode = pData[2]&0xFF;
		mCanbusData.mBeginHour = pData[3]&0xFF;
		mCanbusData.mBeginMin= pData[4]&0xFF;
		mCanbusData.mEndHour = pData[5]&0xFF;
		mCanbusData.mEndMin = pData[6]&0xFF;
		mCanbusData.mCycleMode = Util.getData(pData[7], 7);
		mCanbusData.mMonday = Util.getData(pData[7], 6);
		mCanbusData.mTuesday = Util.getData(pData[7], 5);
		mCanbusData.mWedsday = Util.getData(pData[7], 4);
		mCanbusData.mThursday = Util.getData(pData[7], 3);
		mCanbusData.mFriday= Util.getData(pData[7], 2);
		mCanbusData.mSaturday = Util.getData(pData[7], 1);
		mCanbusData.mSunday = Util.getData(pData[7], 0);

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
		NotifyUI(mCanbusData, pData[1]);
	}


	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hwt_energy_recycle))){
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 1);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_RightCameraState))){
			iSettingItem.setItemIndex(which);
			mSharedPreferencesUtil.put("hw_trumpchii_right_video" , which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 1);
		}
	}

	private int  preMin = -1;
	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		Calendar mCalendar=Calendar.getInstance();
		ContentResolver cv = null;
		String strTimeFormat =  null;
		cv = CanApp.GetInstance().getContentResolver();
		strTimeFormat =  android.provider.Settings.System.getString(cv, android.provider.Settings.System.TIME_12_24);
		if(preMin != mCalendar.get(Calendar.MINUTE)){
			preMin = mCalendar.get(Calendar.MINUTE);
			byte[] data = new byte[12];
			data[0] = (byte) 0x0A;
			data[1] = (byte) 0xCB;
			data[2] = 0x00;

			data[4] = (byte) mCalendar.get(Calendar.MINUTE);
			data[5] = 0x00;
			data[6] = 0x00;
			if(strTimeFormat != null && strTimeFormat.equals("24"))
			{
				data[3] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
				data[7]=0x01;
			}else
			{
				data[3] = (byte) mCalendar.get(Calendar.HOUR);
				data[7]=0x00;
			}
			data[8] = (byte) (mCalendar.get(Calendar.YEAR) - 2000);
			data[9] = (byte) (mCalendar.get(Calendar.MONTH) + 1);
			data[10] = (byte) mCalendar.get(Calendar.DATE);
			data[11] = 0x00;
			sendCmdToCan(data, data.length);
		}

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
					Fragment_AirSetMondeo.class.getName());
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

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		} else if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		} else if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoFragment.class.getName());
		} else if (imageID == R.drawable.can_power) {
			canActivity.switchFragment(ChargeFragment.class.getName());
		}
	}

	@Override
	public void callBackSetCustomize(ISettingItem iSettingItem) {
		super.callBackSetCustomize(iSettingItem);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_mirror_angle_setting))){
			sendStringCmd("029B2A01");
			AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
			builder.setTitle(R.string.time_set);
			builder.setMessage(R.string.str_reversing_rearview_tip);
			builder.setPositiveButton(R.string.OK,
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							sendStringCmd("029B2A02");
							dialog.dismiss();
						}
					});

			builder.setNegativeButton(R.string.Cancel,
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							sendStringCmd("029B2A00");
							dialog.dismiss();
						}
					});
			builder.show();
		}
	}
}
