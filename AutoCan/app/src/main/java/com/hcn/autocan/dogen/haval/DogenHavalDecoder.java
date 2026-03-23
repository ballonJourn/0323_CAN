package com.hcn.autocan.dogen.haval;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Message;
import android.text.format.Time;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.cd.CD_Item;
import com.hcn.autocan.ui.cd.CD_Item_Bar;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.autocan.ui.virtual_button.VirtualButtonData;
import com.hcn.autocan.ui.virtual_button.VirtualButtonFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.util.ArrayList;

/**
 * Created by xieyuguang
 * Date: 2020/10/20
 * Description:
 *  文档:道俊协议_哈弗车系_BN v01.05e
 *  车型:哈弗H6、H7、H8、H9
 */
public class DogenHavalDecoder extends CanDataBaseDecorder {

	private CanBaseData mCanbusData;

	ContentResolver mResolver = null;

	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ion,
			//R.id.air_set_wind_mode,
			R.id.air_set_air_lock_rear,
			R.id.air_set_follower,
			R.id.air_set_nanoe,
			R.id.air_set_auto_swing,
			R.id.air_set_steer,
			R.id.air_set_max_front,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_air_off_on,
			R.id.air_set_ac_max,
			R.id.air_set_wind_down,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_up,
	};
	int[] VISIBLE_ID = {
			R.id.air_set_wind_mode,
			R.id.air_set_air_off_on,
			R.id.air_set_ac,
			R.id.air_set_cycle_btn,
			R.id.air_set_cycle_auto,
			R.id.air_set_auto,
			R.id.air_set_dual,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_left_waist,
			R.id.air_set_right_waist,
			R.id.air_set_left_massage,
			R.id.air_set_right_massage,
	};

	int[][] Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_eq, R.string.main_caneq },
			{ R.drawable.can_car_pc, R.string.muti_media_buttons },
			{ R.drawable.can_cd, R.string.main_carcd },
			{ R.drawable.can_info, R.string.main_carinfo },
	};

	public DogenHavalDecoder(Context mContext) {
		super(mContext);
		mCanbusData = getCanbusData();
		mResolver = mContext.getContentResolver();
		//
		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		//
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		//
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		//
		initSetting();
		initVirtualButton();
		initCdData();
		//
		mRadarOnClick = new MyRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
						ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.VISIBLE);
						//指令按键
						Button btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left_right);
						btnTemp.setText(getStr(R.string.normal_mode));
						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_vision_set);
						btnTemp.setText(getStr(R.string.side_mode));
						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.ctrl_360_serven);
						btnTemp.setText(getStr(R.string.verticle_mode));
						btnTemp.setVisibility(View.VISIBLE);
						Button btnFront = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_front);
						btnFront.setText(getStr(R.string.button_up));
						Button btnRear = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_rear);
						btnRear.setText(getStr(R.string.button_down));
						Button btnLeft = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left);
						btnLeft.setText(getStr(R.string.button_left));
						Button btnRight = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_right);
						btnRight.setText(getStr(R.string.button_right));
						if(CanApp.getCanBusType() != AutoCanBusType.eCBT_DJ_HAVAL_H9
						&& CanApp.getCanBusType() != AutoCanBusType.eCBT_DJ_WAY_VV6){
							btnFront.setVisibility(View.GONE);
							btnRear.setVisibility(View.GONE);
							btnLeft.setVisibility(View.GONE);
							btnRight.setVisibility(View.GONE);
						}
						//
						layout_360_ctrl.setVisibility(View.VISIBLE);
						layout_360_ctrl = null;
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
		//
		if (mEqDataInfo == null) {
			mEqDataInfo = new UIEQDataInfo();
			mEqDataInfo.m_bMaxCurrVol = 39;
			//协议有效范围取值0~20,UI设置-10~+10
			mEqDataInfo.m_bMaxBalance = 21;
			mEqDataInfo.m_bMaxTre = 20;
			mEqDataInfo.m_bMinTre = 0;
			mEqDataInfo.m_bMaxBass = 20;
			mEqDataInfo.m_bMinBass = 0;
			mEqDataInfo.m_bMaxMid = 20;
			mEqDataInfo.m_bMinMid = 0;

			mEqDataInfo.m_bHaveSpeedOfLinkage = true;
			mEqDataInfo.m_bHaveSurroundSound = true;
			mEqDataInfo.m_bHaveReset=false;

			mEqDataInfo.m_bHaveMute = false;
			mEqDataInfo.m_bHaveResetAll=false;
			mEqDataInfo.m_bHaveBoom=false;
			mEqDataInfo.m_bHaveOnOffTemp= false;

			mEqDataInfo.title_sourround = getStr(R.string.hw_haval_hr);
			mEqDataInfo.title_SpeedOfLinkgae = R.string.speedLinkageVol;
			mEqDataInfo.setOnClickInterface(new EqPageOnClick());
		}


	}

	@Override
	public int[][] getMainMenuItemData() {
		return Menu;
	}

	@Override
	public void RequestData() {

	}

	@Override
	public CanBaseData getCanbusData() {
		if(mCanbusData == null){
			mCanbusData = new CanBaseData() {
			};
		}
		return mCanbusData;
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch(pData[0]&0xFF){
			case 0x01:
				if(pData[3] == 0x01){
					handleSWCPress(pData[2]&0xFF);
				}else if(pData[3] == 0x00){
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x02:
				readAirInfo(pData);
				break;
			case 0x03:
				readDoorInfo(pData);
				break;
			case 0x04:
				readSettingInfo(pData);
				break;
			case 0x06:
				readAngleInfo(pData);
				break;
			case 0x09:
				readRadarInfo(pData);
				break;
			case 0x0A://背光
				break;
			case 0x10://车辆状态信息
				readCarInfo(pData);
				break;
			case 0x11://车辆坡度信息
				readCarInfo(pData);
				break;
			case 0x13:
				readAirSeat(pData);
				break;
			case 0x1C://源
				readCdInfo(pData);
				break;
			case 0x21://多媒体按键
				if(pData[3] == 0x01){
					knobPress(pData[2]&0xFF);
				}else if(pData[3] == 0x00){
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x31://原车功放
				readEQInfo(pData);
				break;
			case 0x67://转向灯信息
				break;
			case 0x68://转速
			case 0x6A://车速
				readCarInfo(pData);
				break;
			case 0x30:
				updateVersionInfo(mCanbusData,pData, size);
				break;
		}
		return false;
	}

	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0x00) {
			return;//还没有释放按键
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
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x09:
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x10:
			case 0x11:
				Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
				break;
			default:
				break;
		}
	}

	public void knobPress(int keycode) {
		if(mCurrentSWCKeyCode != 0x00) {
			return;//还没有释放按键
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x06://Enter
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x07:
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x0B:
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			default:
				break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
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

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
			int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
			String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

	}

	@Override
	public boolean RadioInfo() {
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {

	}

	@Override
	public void eqBalanceInfoChang() {

	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null){
			return ;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if(imageID == R.drawable.can_cd) {
			canActivity.switchFragment(CanCDFragment.class.getName());
		}
		if(imageID == R.drawable.can_eq) {
			canActivity.switchFragment(UIEQFragment.class.getName());
		}
		if(imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if(imageID == R.drawable.can_car_pc){
			canActivity.switchFragment(VirtualButtonFragment.class.getName());
		}
		if(imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
	}

	//空调相关
	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] data = new  byte[4];
		data[0] = (byte) 0xe0;
		data[1] = 0x02;
		switch(v.getId()){
			case R.id.air_set_air_off_on:
				data[2] = 0x01;
				break;
			case R.id.air_set_left_t_dec:
				data[2] = 0x02;
				break;
			case R.id.air_set_left_t_add:
				data[2] = 0x03;
				break;
			case R.id.air_set_right_t_dec:
				data[2] = 0x04;
				break;
			case R.id.air_set_right_t_add:
				data[2] = 0x05;
				break;
			case R.id.air_set_wind_pall_down:
				data[2] = 0x06;
				break;
			case R.id.air_set_wind_palle:
				data[2] = 0x07;
				break;
			case R.id.air_set_wind_down:
				data[2] = 0x08;
				break;
			case R.id.air_set_fan_dec:
				data[2] = 0x09;
				break;
			case R.id.air_set_fan_add:
				data[2] = 0x0A;
				break;
			case R.id.air_set_wind_up_down:
				data[2] = 0x1A;
				break;
			case R.id.air_set_dual:
				data[2] = 0x10;
				break;
			case R.id.air_set_auto:
				data[2] = 0x15;
				break;
			case R.id.air_set_ac:
				data[2] = 0x17;
				break;
			case R.id.air_set_left_heat:
				data[2] = 0x0B;
				break;
			case R.id.air_set_left_chair_wind:
				data[2] = 0x0C;
				break;
			case R.id.air_set_right_heat:
				data[2] = 0x0D;
				break;
			case R.id.air_set_right_chair_wind:
				data[2] = 0x0E;
				break;
			case R.id.air_set_left_massage:
				data[2] = 0x11;
				break;
			case R.id.air_set_left_waist:
				data[2] = 0x12;
				break;
			case R.id.air_set_right_massage:
				data[2] = 0x13;
				break;
			case R.id.air_set_right_waist:
				data[2] = 0x14;
				break;
			case R.id.air_set_fornt_heat:
				data[2] = 0x30;
				break;
			case R.id.air_set_back_heat:
				data[2] = 0x31;
				break;
			case R.id.air_set_cycle_btn:
				data[2] = 0x19;
				break;
			case R.id.air_set_cycle_auto:
				data[2] = 0x18;
				break;
			case R.id.air_set_wind_mode:
				data[2] = 0x32;
				break;
			default:
				break;
		}
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			data[3] = 0x01;
			sendCmdToCan(data, data.length);
		}
		if (event.getAction() == MotionEvent.ACTION_UP) {
			data[3] = 0x00;
			sendCmdToCan(data, data.length);
		}
		return super.callBackOnTouch(v, event);
	}

	private void readAirInfo(byte[] pData){
		air_obj.airPower(Util.getData(pData[2],7));
		air_obj.AC(Util.getData(pData[2],6));
		if(Util.getData(pData[2],5) == 1){
			air_obj.cycleMode(1);
		}else{
			air_obj.cycleMode(2);
		}
		if(Util.getData(pData[2],4) == 1){
            air_obj.cycleMode(3);//自动模式
        }
		air_obj.autoMode(Util.getData(pData[2],3));
		air_obj.dual(Util.getData(pData[2],2));
		air_obj.frontDisFog(Util.getData(pData[2],1));
		air_obj.rearDisFog(Util.getData(pData[2],0));
		//
		air_obj.windMode(dealWindMode(Util.getData(pData[3],5,7)));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3], 0,4));
		//
		if(pData[4] == 0x00){
			air_obj.setLeftTemp("LO");
		}else if(pData[4] == 0x20){
			air_obj.setLeftTemp("HI");
		}else if(pData[4] > 0x00 && pData[4] < 0x20){
			air_obj.setLeftTemp((pData[4]*0.5f + 16) + "℃");
		}else{
			air_obj.setLeftTemp("--");
		}
		if(pData[5] == 0x00){
			air_obj.setRightTemp("LO");
		}else if(pData[5] == 0x20){
			air_obj.setRightTemp("HI");
		}else if(pData[5] > 0x00 && pData[5] < 0x20){
			air_obj.setRightTemp((pData[5]*0.5f + 16) + "℃");
		}else{
			air_obj.setRightTemp("--");
		}

		mCanbusData.outdoortemp = (Util.getData(pData[7],7)==1?"-":"")
				+ Util.getData(pData[7],0,6)
				+"℃";
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);

		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	private int preDoorData = -1;
	private void readDoorInfo(byte[] pData){
		mDoorView.mFront = Util.getData(pData[2], 2);
		mDoorView.mRear = Util.getData(pData[2], 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7);
		int nIsHasOneOpen =
				mDoorView.mFront + mDoorView.mRear
						+ mDoorView.mFrontLeft + mDoorView.mFrontRight
						+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		}else{
			if(Util.getData(pData[2],2,7) != preDoorData) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		preDoorData = Util.getData(pData[2],2,7);
	}

	//中控设置
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}
	ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
	IMenuItem menuSetting_one =new MenuItem();
	ISettingItem itemHeadLightDelay = new SettingItem();
	ISettingItem itemHomeLightDelay = new SettingItem();
	ISettingItem itemElectricitySaved = new SettingItem();
	ISettingItem itemRainLightSensor = new SettingItem();
	ISettingItem itemFrontLampMode = new SettingItem();
	ISettingItem itemAgainstBurglar = new SettingItem();
	ISettingItem itemParkSetting = new SettingItem();
	ISettingItem itemRearMirror = new SettingItem();
	ISettingItem itemDoorControl = new SettingItem();
	ISettingItem itemSeatMemory = new SettingItem();
	ISettingItem itemLanguage = new SettingItem();
	ISettingItem itemElectricSideStepSystem = new SettingItem();
	ISettingItem itemCarTopMode = new SettingItem();
	ISettingItem itemAllLandformCover = new SettingItem();
	ISettingItem itemFatigueDetection = new SettingItem();
	ISettingItem itemReset = new SettingItem();

	private void initSetting(){
		itemHeadLightDelay.setItemTitle(getStr(R.string.hw_haval_top_light_time));
		String[][] str1_h6h7 = {
				{"3s", "10s", "20s", "30s"},
				{"82020000", "82020001", "82020002", "82020003"}
		};
		String[][] str1_h8h9 = {
				{"10s", "30s", "1min", "3min"},
				{"82020000", "82020001", "82020002", "82020003"}
		};
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_HAVAL_H6_H7
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_WAY_VV6) {
			itemHeadLightDelay.setItemDialogStr(str1_h6h7);
		}else{
			itemHeadLightDelay.setItemDialogStr(str1_h8h9);
		}

		itemHomeLightDelay.setItemTitle(getStr(R.string.hw_haval_follow_home));
		String[][] str2 = {
				{"30s", "1min", "2min", "3min"},
				{"82020100", "82020101", "82020102", "82020103"}
		};
		itemHomeLightDelay.setItemDialogStr(str2);

		itemElectricitySaved.setItemTitle(getStr(R.string.hw_haval_save_time));
		String[][] str3 = {
				{"10min", "20min", "30min"},
				{"82020200", "82020201", "82020202"}
		};
		itemElectricitySaved.setItemDialogStr(str3);

		itemRainLightSensor.setItemTitle(getStr(R.string.hw_haval_run_light));
		String[][] str4 = {
				{getStr(R.string.hw_haval_ou), getStr(R.string.hw_haval_als_rar)},
				{"82020300", "82020301"}
		};
		itemRainLightSensor.setItemDialogStr(str4);

		itemFrontLampMode.setItemTitle(getStr(R.string.RH_FrontLightMode));
		String[][] str5 = {
				{getStr(R.string.hw_haval_mormal_mode), getStr(R.string.hw_haval_temp_mode2)},
				{"82020400", "82020401"}
		};
		itemFrontLampMode.setItemDialogStr(str5);

		itemAgainstBurglar.setItemTitle(getStr(R.string.against_burglar_setting));
		String[][] str6 = {
				{getStr(R.string.hw_gm_close), "10min", "20min", "30min"},
				{"82020500", "82020501", "82020502", "82020503"}
		};
		itemAgainstBurglar.setItemDialogStr(str6);

		itemParkSetting.setItemTitle(getStr(R.string.hw_haval_stop_car));
		String[][] str7 = {
				{getStr(R.string.hw_haval_auto), getStr(R.string.hw_haval_manual)},
				{"82020600", "82020601"}
		};
		itemParkSetting.setItemDialogStr(str7);

		itemRearMirror.setItemTitle(getStr(R.string.rear_mirror_setting));
		String[][] str8 = {
				{getStr(R.string.hw_haval_rear_miroor_auto), getStr(R.string.hw_haval_rear_miroor_manual)},
				{"82020700", "82020701"}
		};
		itemRearMirror.setItemDialogStr(str8);

		itemDoorControl.setItemTitle(getStr(R.string.hw_haval_door_set));
		String[][] str9 = {
				{getStr(R.string.hw_haval_four_door), getStr(R.string.hw_haval_diver_door)},
				{"82020800", "82020801"}
		};
		itemDoorControl.setItemDialogStr(str9);

		itemSeatMemory.setItemTitle(getStr(R.string.seat_memorry_function));
		String[][] strA = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"82020900", "82020901"}
		};
		itemSeatMemory.setItemDialogStr(strA);

		itemLanguage.setItemTitle(getStr(R.string.HDF1_Language));
		String[][] strB = {
				{getStr(R.string.Chinese), getStr(R.string.English)},
				{"82020A00", "82020A01"}
		};
		itemLanguage.setItemDialogStr(strB);

		itemElectricSideStepSystem.setItemTitle(getStr(R.string.hw_haval_rear_elec_sys));
		String[][] strC = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"82020B00", "82020B01"}
		};
		itemElectricSideStepSystem.setItemDialogStr(strC);

		itemCarTopMode.setItemTitle(getStr(R.string.RH_CarTopMode));
		String[][] strD = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"82020C00", "82020C01"}
		};
		itemCarTopMode.setItemDialogStr(strD);

		itemAllLandformCover.setItemTitle(getStr(R.string.all_landform_cover));
		String[][] strE = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"82020D00", "82020D01"}
		};
		itemAllLandformCover.setItemDialogStr(strE);

		itemFatigueDetection.setItemTitle(getStr(R.string.str_fatigue_drive_tips));
		String[][] strF = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"82020E00", "82020E01"}
		};
		itemFatigueDetection.setItemDialogStr(strF);

		itemReset.setItemTitle(getStr(R.string.hw_gm_private_reset));
		String[][] str16 = {
				{""},
				{"8202FF00"}
		};
		itemReset.setItemDialogStr(str16);
		itemReset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		//列表清空
		settingList_one.clear();
		//列表一  车身设置
		settingList_one = addToSettingItem(settingList_one, itemHeadLightDelay);
		settingList_one = addToSettingItem(settingList_one, itemHomeLightDelay);
		settingList_one = addToSettingItem(settingList_one, itemElectricitySaved);
		settingList_one = addToSettingItem(settingList_one, itemRainLightSensor);
		settingList_one = addToSettingItem(settingList_one, itemFrontLampMode);
		settingList_one = addToSettingItem(settingList_one, itemAgainstBurglar);
		settingList_one = addToSettingItem(settingList_one, itemParkSetting);
		settingList_one = addToSettingItem(settingList_one, itemRearMirror);
		settingList_one = addToSettingItem(settingList_one, itemDoorControl);
		settingList_one = addToSettingItem(settingList_one, itemSeatMemory);
//		settingList_one = addToSettingItem(settingList_one, itemLanguage);
//		settingList_one = addToSettingItem(settingList_one, itemElectricSideStepSystem);
//		settingList_one = addToSettingItem(settingList_one, itemCarTopMode);
//		settingList_one = addToSettingItem(settingList_one, itemAllLandformCover);
		settingList_one = addToSettingItem(settingList_one, itemFatigueDetection);
		settingList_one = addToSettingItem(settingList_one, itemReset);

		menuSetting_one.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
		menuSetting_one.setSettingItem(settingList_one);
		//所有menu汇总
		allMenu = addToMenu(allMenu, menuSetting_one);
	}

	private void readSettingInfo(byte[] pData){
		itemHeadLightDelay.setItemIndex(pData[2]);
		itemHomeLightDelay.setItemIndex(pData[3]);
		itemElectricitySaved.setItemIndex(pData[4]);
		itemRainLightSensor.setItemIndex(Util.getData(pData[5],0));
		itemFrontLampMode.setItemIndex(Util.getData(pData[5],1));
		itemAgainstBurglar.setItemIndex(Util.getData(pData[6],0,1));
		itemParkSetting.setItemIndex(Util.getData(pData[6],2));
		itemRearMirror.setItemIndex(Util.getData(pData[6],3));
		itemDoorControl.setItemIndex(Util.getData(pData[6],4));
		itemSeatMemory.setItemIndex(Util.getData(pData[6],5));

		itemLanguage.setItemIndex(Util.getData(pData[6],6));
		itemElectricSideStepSystem.setItemIndex(Util.getData(pData[7],0));
		itemCarTopMode.setItemIndex(Util.getData(pData[7],1));
		itemAllLandformCover.setItemIndex(Util.getData(pData[7],2));
		itemFatigueDetection.setItemIndex(Util.getData(pData[7],3));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void readAngleInfo(byte[] pData){
		int eps;
		int direction;
		eps = Util.get2byteToInt((byte) (pData[3]&0x7f), pData[2]);
		if (Util.getData(pData[3], 7) == 1) {//右转
			direction = -1;
		} else {//左转
			direction = 1;
		}
		eps/=27;
		if(eps > 54) {//防止错误数据过大
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}

	private void readRadarInfo(byte[] pData){
		mRadarVedioView.mFrontLeft = getRadarLevel(pData[3]);
		mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[4]);
		mRadarVedioView.mFrontMidRight = getRadarLevel(pData[5]);
		mRadarVedioView.mFrontRight = getRadarLevel(pData[6]);
		mRadarVedioView.mRearLeft = getRadarLevel(pData[7]);
		mRadarVedioView.mRearMidLeft = getRadarLevel(pData[8]);
		mRadarVedioView.mRearMidRight = getRadarLevel(pData[9]);
		mRadarVedioView.mRearRight = getRadarLevel(pData[10]);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	private int getRadarLevel(int data){
		switch(data){
			case 0x01:
			case 0x02:
				return 7;
			case 0x03:
			case 0x04:
				return 6;
			case 0x05:
			case 0x06:
				return 5;
			case 0x07:
			case 0x08:
				return 4;
			case 0x09:
			case 0x0A:
				return 3;
			case 0x0B:
			case 0x0C:
				return 2;
			case 0x0D:
			case 0x0E:
				return 1;
			default:
				return 8;
		}
	}

	private void readAirSeat(byte[] pData){
		air_obj.leftChairHeat(Util.getData(pData[2],0,3));
		air_obj.leftChairWind(Util.getData(pData[2],4,7));
		air_obj.leftMassage(Util.getData(pData[3],0,3));
		air_obj.leftWaist(Util.getData(pData[3],4,7));
		air_obj.rightChairHeat(Util.getData(pData[4],0,3));
		air_obj.rightChairWind(Util.getData(pData[4],4,7));
		air_obj.rightMassage(Util.getData(pData[5],0,3));
		air_obj.rightWaist(Util.getData(pData[5],4,7));

		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show){
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	//360相关
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;
	//全景界面点击事件响应
	class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.crtl_360_front:
					if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_WAY_VV6){
						sendStringCmd("8B020100");
					}else {
						sendStringCmd("850110");
					}
					break;
				case R.id.crtl_360_rear:
					if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_WAY_VV6){
						sendStringCmd("8B020101");
					}else {
						sendStringCmd("850111");
					}
					break;
				case R.id.crtl_360_left:
					if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_WAY_VV6){
						sendStringCmd("8B020102");
					}else {
						sendStringCmd("850112");
					}
					break;
				case R.id.crtl_360_right:
					if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_WAY_VV6){
						sendStringCmd("8B020103");
					}else {
						sendStringCmd("850113");
					}
					break;
				case R.id.crtl_360_left_right://普通
					sendStringCmd("850100");
					break;
				case R.id.camera_change:
					break;
				case R.id.crtl_360_vision_set://侧方
					sendStringCmd("850101");
					break;
				case R.id.ctrl_360_serven://垂直
					sendStringCmd("850102");
					break;
				case R.id.quanjing_autoview:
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


	/**
	 * 功放相关
	 */
	private UIEQDataInfo mEqDataInfo = null;
	public Object getPageDataInfo() {
		return mEqDataInfo;
	}

	class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[4];
			data[0] = (byte) 0x84;
			data[1] = (byte) 0x02;
			switch (v.getId()) {
				case R.id.tv_mute:
					break;
				case R.id.btn_vol_add:
					if(mEqDataInfo.m_bCurrVol < 39) {
						mEqDataInfo.m_bCurrVol=(byte) (mEqDataInfo.m_bCurrVol+1);
					}
					data[2] = 0x08;
					data[3] = mEqDataInfo.m_bCurrVol;
					break;
				case R.id.btn_vol_sub:
					if(mEqDataInfo.m_bCurrVol > 0) {
						mEqDataInfo.m_bCurrVol=(byte) (mEqDataInfo.m_bCurrVol-1);
					}
					if(mEqDataInfo.m_bCurrVol<0) {
						mEqDataInfo.m_bCurrVol=0;
					}
					data[2] = 0x08;
					data[3] = mEqDataInfo.m_bCurrVol;
					break;
				case R.id.btn_balance_left:
					if(mEqDataInfo.m_bBal > 0) {
						mEqDataInfo.m_bBal--;
					}
					data[2] = 0x02;
					data[3] = mEqDataInfo.m_bBal;
					break;
				case R.id.btn_balance_right:
					if(mEqDataInfo.m_bBal < 20) {
						mEqDataInfo.m_bBal++;
					}
					data[2] = 0x02;
					data[3] = mEqDataInfo.m_bBal;
					break;
				case R.id.btn_balance_down:
					if(mEqDataInfo.m_bFad < 20) {
						mEqDataInfo.m_bFad++;
					}
					data[2] = 0x01;
					data[3] = mEqDataInfo.m_bFad;
					break;
				case R.id.btn_balance_up:
					if(mEqDataInfo.m_bFad > 0) {
						mEqDataInfo.m_bFad--;
					}
					data[2] = 0x01;
					data[3] = mEqDataInfo.m_bFad;
					break;
				case R.id.btn_bass_add:
					if(mEqDataInfo.m_bBass < 20) {
						mEqDataInfo.m_bBass++;
					}
					data[2] = 0x05;
					data[3] = mEqDataInfo.m_bBass;
					break;
				case R.id.btn_bass_sub:
					if(mEqDataInfo.m_bBass > 0) {
						mEqDataInfo.m_bBass--;
					}
					data[2] = 0x05;
					data[3] = mEqDataInfo.m_bBass;
					break;
				case R.id.btn_mid_add:
					if(mEqDataInfo.m_bMid < 20) {
						mEqDataInfo.m_bMid++;
					}
					data[2] = 0x04;
					data[3] = mEqDataInfo.m_bMid;
					break;
				case R.id.btn_mid_sub:
					if(mEqDataInfo.m_bMid > 0) {
						mEqDataInfo.m_bMid--;
					}
					data[2] = 0x04;
					data[3] = mEqDataInfo.m_bMid;
					break;
				case R.id.btn_treb_add:
					if(mEqDataInfo.m_bTre < 20) {
						mEqDataInfo.m_bTre++;
					}
					data[2] = 0x03;
					data[3] = mEqDataInfo.m_bMid;
					break;
				case R.id.btn_treb_sub:
					if(mEqDataInfo.m_bTre > 0) {
						mEqDataInfo.m_bTre--;
					}
					data[2] = 0x03;
					data[3] = mEqDataInfo.m_bMid;
					break;
				case R.id.btn_reset_all:
					break;
				case R.id.btn_reset_eq:
					data[2] = (byte) 0xFF;
					data[3] = 0x00;
					break;
				case R.id.tv_SurroundSound:
					if(mEqDataInfo.m_bSurroundSound==0) {
						mEqDataInfo.m_bSurroundSound=1;
					}else {
						mEqDataInfo.m_bSurroundSound=0;
					}
					data[2] = 0x07;
					data[3] = mEqDataInfo.m_bSurroundSound;
					break;
				case R.id.btn_speed_add:
					if (mEqDataInfo.m_bSpeedOfLinkage <3) {
						mEqDataInfo.m_bSpeedOfLinkage++;
					}
					data[2] = 0x06;
					data[3] = mEqDataInfo.m_bSpeedOfLinkage;
					break;
				case R.id.btn_speed_sub:
					if (mEqDataInfo.m_bSpeedOfLinkage > 0) {
						mEqDataInfo.m_bSpeedOfLinkage--;
					}
					data[2] = 0x06;
					data[3] = mEqDataInfo.m_bSpeedOfLinkage;
					break;
				default:
					break;
			}
			sendCmdToCan(data, data.length);
			if(mEqDataInfo.m_bSpeedOfLinkage == 0){
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_gm_close;
			}else if(mEqDataInfo.m_bSpeedOfLinkage == 1){
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Low;
			} else if(mEqDataInfo.m_bSpeedOfLinkage == 2){
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Middle;
			}else if(mEqDataInfo.m_bSpeedOfLinkage == 3){
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.High;
			}
			mCanbusData.setRefreshType(CanBaseData.CanEQType);
			NotifyUI(mCanbusData, 1);
		}
	}

	private void readEQInfo(byte[] pData){
		mEqDataInfo.m_bCurrVol = (byte) (pData[2]&0xFF);
		mEqDataInfo.m_bBass = pData[3];
		mEqDataInfo.m_bMid = pData[4];
		mEqDataInfo.m_bTre = pData[5];
		mEqDataInfo.m_bSpeedOfLinkage = pData[6];
		mEqDataInfo.m_bSurroundSound = pData[7];
		mEqDataInfo.m_bFad = pData[8];
		mEqDataInfo.m_bBal = pData[9];

		if(mEqDataInfo.m_bSpeedOfLinkage == 0){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_gm_close;
		}else if(mEqDataInfo.m_bSpeedOfLinkage == 1){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Low;
		} else if(mEqDataInfo.m_bSpeedOfLinkage == 2){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Middle;
		}else if(mEqDataInfo.m_bSpeedOfLinkage == 3){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.High;
		}
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, 0);
	}

	//多媒体按键
	private VirtualButtonData mVBData;
	private void initVirtualButton(){
		mVBData = new VirtualButtonData();
		mVBData.buttonText = new ArrayList<>();
		mVBData.buttonText.add("POWER");
		mVBData.buttonText.add("VOL SCROLL+");
		mVBData.buttonText.add("VOL SCROLL-");
		mVBData.buttonText.add("DISC");
		mVBData.buttonText.add("TUNE TRACK+");
		mVBData.buttonText.add("TUNE TRACK-");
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
				data[2] = 0x07;
				break;
			case R.id.button5:
				data[2] = 0x08;
				break;
			case R.id.button6:
				data[2] = 0x09;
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


	//原车CD相关
	private CD_Data mCD_data;
	@Override
	public CD_Data getCdData() {
		return mCD_data;
	}

	private int soundState = 0;

	private void initCdData(){
		mCD_data=new CD_Data();
		mCD_data.setItem_status(new CD_Item());
		mCD_data.getItem_status().setVisible(true);

		mCD_data.setItem_tv_current_time(new CD_Item());
		mCD_data.getItem_tv_current_time().setVisible(true);

		mCD_data.setItem_tv_total_time(new CD_Item());
		mCD_data.getItem_tv_total_time().setVisible(true);

		mCD_data.setItem_progressbar_time(new CD_Item_Bar());
		mCD_data.getItem_progressbar_time().setVisible(true);

		mCD_data.setItem_other_msg(new CD_Item());
		mCD_data.getItem_other_msg().setVisible(true);

		mCD_data.setItem_tv_id3_index_msg(new CD_Item());
		mCD_data.getItem_tv_id3_index_msg().setVisible(true);

		mCD_data.setItem_btn_play(new CD_Item());
		mCD_data.getItem_btn_play().setVisible(true);
		mCD_data.setItem_btn_pause(new CD_Item());
		mCD_data.getItem_btn_pause().setVisible(true);
		//顺序播放
		mCD_data.setItem_btn_pre(new CD_Item());
		mCD_data.getItem_btn_pre().setVisible(true);
		mCD_data.getItem_btn_pre().setText(getStr(R.string.random_1));
		//循环播放
		mCD_data.setItem_btn_next(new CD_Item());
		mCD_data.getItem_btn_next().setVisible(true);
		mCD_data.getItem_btn_next().setText(getStr(R.string.cycle_play));
		//随机播放
		mCD_data.setItem_btn_seek_down(new CD_Item());
		mCD_data.getItem_btn_seek_down().setVisible(true);
		mCD_data.getItem_btn_seek_down().setText(getStr(R.string.bnr_hd_cd_random));

		mCD_data.setItem_btn_seek_up(new CD_Item());
		mCD_data.getItem_btn_seek_up().setVisible(true);
		mCD_data.getItem_btn_seek_up().setText("SOUND");
	}

	@Override
	public void callBackOnCDClick(View v) {
		super.callBackOnCDClick(v);
		byte[] data = new byte[4];
		data[0] = (byte) 0x8A;
		data[1] = 0x02;
		switch (v.getId()){
			case R.id.btn_play:
				data[2] = 0x11;
				data[3] = 0x01;
				sendCmdToCan(data, data.length);
				data[3] = 0x00;
				break;
			case R.id.btn_pause:
				data[2] = 0x10;
				data[3] = 0x01;
				sendCmdToCan(data, data.length);
				data[3] = 0x00;
				break;
			case R.id.btn_pre://此处用作顺序
				data[2] = 0x02;
				data[3] = 0x00;
				break;
			case R.id.btn_next://循环
				data[2] = 0x02;
				data[3] = 0x01;
				break;
			case R.id.btn_seek_down://随机
				data[2] = 0x02;
				data[3] = 0x02;
				break;
			case R.id.btn_seek_up://SOUND
				if(soundState == 0){
					soundState = 1;
				}else{
					soundState = 0;
				}
				data[2] = 0x01;
				data[3] = (byte) soundState;
				break;
		}
		sendCmdToCan(data, data.length);
	}

	private void readCdInfo(byte[] pData){
		if(pData[2] != 0x02){//DISC(CD DVD)
			return;
		}
		String discState = "";
		if(Util.getData(pData[7],0,1) == 0){
			discState = getStr(R.string.random_1);
		}else if(Util.getData(pData[7],0,1) == 1){
			discState = getStr(R.string.repeat_play);
		}else if(Util.getData(pData[7],0,1) == 2){
			discState = getStr(R.string.bnr_hd_cd_random);
		}
		if(Util.getData(pData[7],2) == 1){
			discState += "  Mute";
		}
		if(Util.getData(pData[7],2) == 1){
			discState += "  Play";
		}else{
			discState += "  Pause";
		}
		mCD_data.getItem_status().setText(discState);

		int curMin = pData[8]&0xFF;
		int curSec = pData[9]&0xFF;
		mCD_data.getItem_tv_current_time().setText(curMin+ ":" + curSec);
		mCD_data.getItem_tv_total_time().setText("--:--");
		mCD_data.getItem_tv_id3_index_msg().setText(
				getStr(R.string.oudi_current_song)
				+(pData[5]&0xFF));
		mCanbusData.setRefreshType(CanBaseData.CanCDType);
		NotifyUI(mCanbusData,0);
	}

	//车辆信息
	ArrayList<ICarInfoItem> myCarInfoList =null;
	public ArrayList<ICarInfoItem> getCarInfoList()
	{
		return myCarInfoList;
	}
	ICarInfoItem itemAtmosphericPressure = new CarInfoItem();
	ICarInfoItem itemEngineCoolantTemperature = new CarInfoItem();
	ICarInfoItem itemTransmissionTemperature = new CarInfoItem();
	ICarInfoItem itemBatteryVolt = new CarInfoItem();
	ICarInfoItem itemDragCar = new CarInfoItem();
	ICarInfoItem itemLeftRightAngle = new CarInfoItem();
	ICarInfoItem itemSwcAngle = new CarInfoItem();
	ICarInfoItem itemUpDownAngle = new CarInfoItem();
	ICarInfoItem itemRotation = new CarInfoItem();
	ICarInfoItem itemSpeed = new CarInfoItem();

	private void readCarInfo(byte[] pData){
		if(myCarInfoList==null) {
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}
		if(pData[0] == 0x10){
			itemAtmosphericPressure.setTitle(getStr(R.string.atmosphere_pressure));
			itemAtmosphericPressure.setValue(Util.get2byteToInt(pData[2],pData[3])+"hPA");
			if(!myCarInfoList.contains(itemAtmosphericPressure)){
				myCarInfoList.add(itemAtmosphericPressure);
			}
			itemEngineCoolantTemperature.setTitle(getStr(R.string.bnr_zotye_water_temperature));
			itemEngineCoolantTemperature.setValue((pData[4]&0xFF)+"℃");
			if(!myCarInfoList.contains(itemEngineCoolantTemperature)){
				myCarInfoList.add(itemEngineCoolantTemperature);
			}
			itemTransmissionTemperature.setTitle(getStr(R.string.hw_haval_gear_temp));
			itemTransmissionTemperature.setValue((pData[5]&0xFF) +"℃");
			if(!myCarInfoList.contains(itemTransmissionTemperature)){
				myCarInfoList.add(itemTransmissionTemperature);
			}
			itemBatteryVolt.setTitle(getStr(R.string.battery_volt));
			itemBatteryVolt.setValue((pData[6]&0xFF)/10.0f +"V");
			if(!myCarInfoList.contains(itemBatteryVolt)){
				myCarInfoList.add(itemBatteryVolt);
			}
			itemDragCar.setTitle(getStr(R.string.hw_haval_pull_car));
			if(pData[8] == 0x00) {
				itemDragCar.setValue(getStr(R.string.RH_UnHang));
			}else{
				itemDragCar.setValue(getStr(R.string.RH_Hanging));
			}
			if(!myCarInfoList.contains(itemDragCar)){
				myCarInfoList.add(itemDragCar);
			}
		}
		if(pData[0] == 0x11){
			itemLeftRightAngle.setTitle(getStr(R.string.left_right_angle));
			if(Util.getData(pData[2],7) == 0) {
				itemLeftRightAngle.setValue(getStr(R.string.hw_haval_angle_left)
				+Util.getData(pData[2],0,6));
			}else{
				itemLeftRightAngle.setValue(getStr(R.string.hw_haval_angle_right)
						+Util.getData(pData[2],0,6));
			}
			if(!myCarInfoList.contains(itemLeftRightAngle)){
				myCarInfoList.add(itemLeftRightAngle);
			}
			itemSwcAngle.setTitle(getStr(R.string.HWN_SWA));
			if(Util.getData(pData[3],7) == 0) {
				itemSwcAngle.setValue(getStr(R.string.left_turn)
						+Util.getData(pData[3],0,6));
			}else{
				itemSwcAngle.setValue(getStr(R.string.right_turn)
						+Util.getData(pData[3],0,6));
			}
			if(!myCarInfoList.contains(itemSwcAngle)){
				myCarInfoList.add(itemSwcAngle);
			}
			itemUpDownAngle.setTitle(getStr(R.string.up_down_angle));
			if(Util.getData(pData[4],7) == 0) {
				itemUpDownAngle.setValue(getStr(R.string.up_tilt)
						+Util.getData(pData[4],0,6));
			}else{
				itemUpDownAngle.setValue(getStr(R.string.down_tilt)
						+Util.getData(pData[4],0,6));
			}
			if(!myCarInfoList.contains(itemUpDownAngle)){
				myCarInfoList.add(itemUpDownAngle);
			}
		}
		if(pData[0] == 0x68){
			itemRotation.setTitle(getStr(R.string.bnr_ford_rotation));
			itemRotation.setValue(Util.get2byteToInt(pData[3],pData[2])+"rpm");
			if(!myCarInfoList.contains(itemRotation)){
				myCarInfoList.add(itemRotation);
			}
		}
		if(pData[0] == 0x6A){
			itemSpeed.setTitle(getStr(R.string.bnr_ford_speed));
			itemSpeed.setValue(Util.get2byteToInt(pData[3],pData[2])+"km/h");
			if(!myCarInfoList.contains(itemSpeed)){
				myCarInfoList.add(itemSpeed);
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();

		sendTimeInfo();
	}

	Time time = null;
	int old_minute = -1;

	private void sendTimeInfo() {
		time = new Time();
		time.setToNow();
		if (old_minute == time.minute) {
			time = null;
			return;
		}
		old_minute = time.minute;
		byte[] srcCmd = new byte[7];
		for (int index = 0; index < srcCmd.length; index++) {
			srcCmd[index] = 0x00;
		}
		srcCmd[0] = (byte) 0xE1;
		srcCmd[1] = (byte) 0x05;

		String timeFormat = android.provider.Settings.System.getString(
				mResolver, android.provider.Settings.System.TIME_12_24);
		if(timeFormat == null || timeFormat.equals("12")){
			srcCmd[2] = (byte) ((byte)0x80 | time.hour);
		} else {
			srcCmd[2] = (byte)((byte)0x00 | time.hour);
		}
		srcCmd[3] = (byte) time.minute;
		srcCmd[4] = (byte) (time.year - 2000);
		srcCmd[5] = (byte) (time.month + 1);
		srcCmd[6] = (byte) time.monthDay;
 		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd = null;
		time = null;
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
}
