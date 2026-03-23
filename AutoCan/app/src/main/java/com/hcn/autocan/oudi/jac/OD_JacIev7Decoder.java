package com.hcn.autocan.oudi.jac;

import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_BT;
import static android.carsource.McuConstant.K_NEXT;
import static android.carsource.McuConstant.K_POWER;
import static android.carsource.McuConstant.K_PREV;
import static android.carsource.McuConstant.K_SETUP;
import static android.carsource.McuConstant.K_SOURCE;
import static android.carsource.McuConstant.K_STEP_BACKWARD;
import static android.carsource.McuConstant.K_STEP_FORWARD;
import static android.carsource.McuConstant.K_VOLUME_DEC;
import static android.carsource.McuConstant.K_VOLUME_INC;

import android.content.Context;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;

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
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * Created by xieyuguang
 * Date: 2021/3/9
 * Description:
 * 文档:欧迪江淮新能源IEV7串口通讯协议20210307V1.pdf
 */
public class OD_JacIev7Decoder extends CanDataBaseDecorder {

	private CanbusData_Jac mCanBaseData;
	private Context mContext;

	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ion,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_steer,
			R.id.air_set_rear,
			R.id.air_set_air_lock_rear,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_max_front,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_ac_max,
	};

	int[] VISIBLE_ID = {
			R.id.air_set_air_off_on,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_auto,
			R.id.air_set_ac,
			R.id.air_set_cycle_btn,
			R.id.air_set_wind_mode,
			R.id.air_set_heat,
	};

	int[][] Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_power, R.string.new_energy },
			{ R.drawable.can_panorama, R.string.panorama },
	};

	public OD_JacIev7Decoder(Context mContext) {
		super(mContext);
		this.mContext = mContext;
		mCanBaseData = (CanbusData_Jac)getCanbusData();
		//
		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		//
		mDoorView = new CanDoorWindow(R.layout.door_layout);
//		mRadarView = new CanRadarWindow(R.layout.radar_layout);行车雷达先不做
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		//
		mRadarOnClick = new MyRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						sendXY2Can(event.getX(), event.getY(), (byte)0x01);
						mHandler.removeMessages(SHOW_ICON);
						mHandler.sendEmptyMessage(SHOW_ICON);
						break;
					case MotionEvent.ACTION_MOVE:
						break;
					case MotionEvent.ACTION_UP:
						sendXY2Can(event.getX(), event.getY(), (byte)0x00);
						mHandler.removeMessages(DISMISS_ICON);
						mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 3000);
						break;
				}
			}
		});
		//
		initTpmsView(mContext);
		initSetting();
	}

	@Override
	public void RequestData() {

	}

	@Override
	public CanBaseData getCanbusData() {
		if(mCanBaseData == null){
			mCanBaseData = new CanbusData_Jac();
		}
		return mCanBaseData;
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch (pData[0]&0xFF){
			case 0x11:
				readAirInfo(pData);
				break;
			case 0x21:
				if((pData[3] & 0xff) == 1){
					handleSWCPress(pData[2] & 0xFF);
				}else if((pData[3] & 0xff) == 2){
					handleSWCContinuePress();
				}else{
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x22:
			case 0x23:
				readRadarInfo(pData);
				break;
			case 0x28:
				readDoorInfo(pData);
				break;
			case 0x30:
				readAngleInfo(pData);
				break;
			case 0x38:
			case 0x39:
				readTpmsInfo(pData);
				break;
			case 0x40:
				readSettingInfo(pData);
				break;
			case 0x41:
				readCarTypeInfo(pData);
				break;
			case 0x42:
				readNewEnergyInfo(pData);
				break;
			case 0x7F:
				updateVersionInfo(mCanBaseData, pData, size);
				break;
		}
		return false;
	}

	@Override
	public int[][] getMainMenuItemData() {
		return Menu;
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if (imageID == R.drawable.can_power) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
		if (imageID == R.drawable.can_tpms) {
			canActivity.switchFragment(TpmsFragment.class.getName());
		}
		if(imageID == R.drawable.can_panorama) {
			handle360Video(true);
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
			case 0x87:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0B:
			case 0x85:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0C:
			case 0x8A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x12:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x80:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x81:
			case 0x8B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x82:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x83:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x84:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x86:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x88:
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x89:
			case 0x8C:
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}else{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}
				break;
			case 0x8D://CAR
				initSetting();
				Util.goToFragment(mContext, HW_SettingFragmet.class.getName());
				break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
		if(mCurrentSWCKeyCode == 0){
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
	}

	@Override
	public void handleSWCLongPress() {
		mbSWCLongPress = true;
		switch (mCurrentSWCKeyCode) {
			case K_VOLUME_INC:
				PerformSWCKey(K_VOLUME_INC);
				break;
			case K_VOLUME_DEC:
				PerformSWCKey(K_VOLUME_DEC);
				break;
			case K_PREV:
				PerformSWCKey(K_PREV, KEY_LONG_PRESS);
				break;
			case K_NEXT:
				PerformSWCKey(K_NEXT, KEY_LONG_PRESS);
				break;
			case K_STEP_BACKWARD:
				PerformSWCKey(K_PREV);
				break;
			case K_STEP_FORWARD:
				PerformSWCKey(K_NEXT);
				break;
			case K_POWER:
				PerformSWCKey(K_POWER, KEY_LONG_PRESS);
				break;
			case K_BT://OpandoraKeyIndex.KEY_CALL_ON
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP);
				break;
			case OpandoraKeyIndex.KEY_CALL_OFF:
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
				break;
			case K_SOURCE://长按切源为进设置
				PerformSWCKey(K_SETUP);
				break;
			default:
				break;
		}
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
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
		Calendar mCalendar = Calendar.getInstance();
		int year = mCalendar.get(Calendar.YEAR);
		int month = mCalendar.get(Calendar.MONTH) + 1;
		int day = mCalendar.get(Calendar.DAY_OF_MONTH);
		int hour = mCalendar.get(Calendar.HOUR_OF_DAY);
		int minute = mCalendar.get(Calendar.MINUTE);
		byte[] data = new byte[8];
		data[0] = (byte) 0x82;
		data[1] = 0x06;
		data[2] = (byte) year;
		data[3] = (byte) (((year>>8)&0x0F)&(month<<4));
		data[4] = (byte) day;
		data[5] = (byte) hour;
		data[6] = (byte) minute;
		if(mCalendar.get(Calendar.SECOND) == 0){
			sendCmdToCan(data,data.length);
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

	private void readAirInfo(byte[] pData){
		air_obj.setHeat(Util.getData(pData[2],7));
		air_obj.AC(Util.getData(pData[2],6));
		if(Util.getData(pData[2],4,5) == 0){
			air_obj.cycleMode(2);
		}else{
			air_obj.cycleMode(1);
		}
		air_obj.autoMode(Util.getData(pData[2],3));
		air_obj.dual(Util.getData(pData[2],2));
		air_obj.rearDisFog(Util.getData(pData[2],1));
		air_obj.frontDisFog(Util.getData(pData[2],0));

		switch (pData[3]){
			case 0x01:
				air_obj.windMode(MyContants.WM_PARALLEL);
				break;
			case 0x02:
				air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
				break;
			case 0x03:
				air_obj.windMode(MyContants.WM_DOWN);
				break;
			case 0x04:
				air_obj.windMode(MyContants.WM_UP_DOWN);
				break;
			case 0x05:
				air_obj.windMode(MyContants.WM_UP);
				break;
		}

		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[4]&0xFF);

		if(pData[5] == 0){
			air_obj.setLeftTemp("LO");
		}else if(pData[5] == 30){
			air_obj.setLeftTemp("HI");
		}else if(pData[5]>0 && pData[5]<30){
			air_obj.setLeftTemp((0.5*pData[5] + 17) + "℃");
		}else{
			air_obj.setLeftTemp("--");
		}

		if(pData[6] == 0){
			air_obj.setRightTemp("LO");
		}else if(pData[6] == 30){
			air_obj.setRightTemp("HI");
		}else if(pData[6]>0 && pData[6]<30){
			air_obj.setRightTemp((0.5*pData[6] + 17) + "℃");
		}else{
			air_obj.setRightTemp("--");
		}

		if(pData[7] == (byte)0xFF){
			mCanBaseData.outdoortemp = "--℃";
		}else if(pData[7] == (byte)0xFE){
			mCanBaseData.outdoortemp = "";
		}else{
			mCanBaseData.outdoortemp = ((pData[7]&0xFF)-40) +"℃";
		}

		air_obj.leftChairHeat(Util.getData(pData[8],4,7));
		air_obj.rightChairHeat(Util.getData(pData[8],0,3));
		air_obj.leftChairWind(Util.getData(pData[9],4,7));
		air_obj.rightChairWind(Util.getData(pData[9],0,3));

		if (CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		mCanBaseData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanBaseData, 0);
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] data = new  byte[4];
		data[0] = (byte) 0xA9;
		data[1] = 0x02;
		switch(v.getId()){
			case R.id.air_set_air_off_on:
				data[2] = 0x00;
				data[3] = 0x01;
				break;
			case R.id.air_set_fan_add:
				data[2] = 0x01;
				data[3] = 0x01;
				break;
			case R.id.air_set_fan_dec:
				data[2] = 0x01;
				data[3] = 0x02;
				break;
			case R.id.air_set_left_t_add:
			case R.id.air_set_right_t_add:
				data[2] = 0x02;
				data[3] = 0x01;
				break;
			case R.id.air_set_left_t_dec:
			case R.id.air_set_right_t_dec:
				data[2] = 0x02;
				data[3] = 0x02;
				break;
			case R.id.air_set_wind_mode://模式
				data[2] = 0x03;
				data[3] = 0x01;
				break;
			case R.id.air_set_ac:
				data[2] = 0x04;
				data[3] = (byte) (air_obj.getACFlag()+1);
				break;
			case R.id.air_set_cycle_btn:
				data[2] = 0x05;
				data[3] = (byte) air_obj.getCycleMode();
				break;
			case R.id.air_set_back_heat:
				data[2] = 0x06;
				data[3] = (byte) (air_obj.getRearDisFog()+1);
				break;
			case R.id.air_set_fornt_heat:
				data[2] = 0x07;
				data[3] = (byte) (air_obj.getFrontDisFog()+1);
				break;
//			case R.id.air_set_wind_mode:
				//具体吹风模式
//				break;
			case R.id.air_set_auto:
				data[2] = 0x09;
				data[3] = (byte) (air_obj.getAutoMode()+1);
				break;
			case R.id.air_set_heat:
				data[2] = 0x0A;
				data[3] = (byte) (air_obj.getHeat()+1);
				break;
		}
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			sendCmdToCan(data, data.length);
		}
		if (event.getAction() == MotionEvent.ACTION_UP) {
			data[3] = 0x00;
			sendCmdToCan(data, data.length);
		}
		return super.callBackOnTouch(v, event);
	}


	//360相关
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

	private static final int VIEW_UPDATE = 1;
	private static final int DISMISS_ICON = 2;
	private static final int SHOW_ICON = 3;

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case VIEW_UPDATE:
				break;
			case DISMISS_ICON:
				mRadarVedioView.getLayout().findViewById(R.id.camera_close).setVisibility(View.GONE);
				break;
			case SHOW_ICON:
				mRadarVedioView.getLayout().findViewById(R.id.camera_close).setVisibility(View.VISIBLE);
				break;
		}
	}

	private class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.camera_close:
					handle360Video(false);
					break;
				case R.id.btn_hide_right_radar:
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				default:
					break;
			}
		}
	}

	private void sendXY2Can(float x, float y, byte status){
		int X = (int) x;//1024
		int Y = (int)(x/600*1000);
		byte[] data = new byte[8];
		data[0] = (byte) 0xA8;
		data[1] = 0x06;
		data[2] = status;
		data[3] = (byte) (X>>8);
		data[4] = (byte) X;
		data[5] = (byte) (Y>>8);
		data[6] = (byte) Y;
		sendCmdToCan(data, data.length);
	}

	//每5秒收到一次,是否显示360图标
	private void readCarTypeInfo(byte[] pData){
		int preState = Menu[4][0];
		if(pData[2] == 0x00){
			Menu[4][0] = 0x00;
		}else{
			Menu[4][0] = R.drawable.can_panorama;
		}
		if(preState != Menu[4][0]) {
			mCanBaseData.setRefreshType(CanBaseData.CanRefreshMainIcon);
			NotifyUI(mCanBaseData, 0);
			item_0x11.setItemIndex(pData[2]);
			mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanBaseData, 0);
		}
	}

	private void readRadarInfo(byte[] pData){
		if(pData[0] == 0x22){
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
		}
		if(pData[0] == 0x23){
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
		}

		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	private int getRadarLevel(byte data){
		switch (data){
			default:
				return 8;
			case 0x01:
			case 0x02:
			case 0x03:
			case 0x04:
				return data*2-1;
		}
	}

	private int preCarDoor = 0;
	private void readDoorInfo(byte[] pData){
		if (Util.getData(pData[2], 2, 7) != preCarDoor) {
			mDoorView.mFrontLeft = Util.getData(pData[2], 6);
			mDoorView.mFrontRight = Util.getData(pData[2], 7);
			mDoorView.mRearLeft = Util.getData(pData[2], 4);
			mDoorView.mRearRight = Util.getData(pData[2], 5);
			mDoorView.mRear = Util.getData(pData[2], 3);
			mDoorView.mFront = Util.getData(pData[2], 2);
			preCarDoor = Util.getData(pData[2], 2,7);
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

	//0~0x2EE0 映射 0~54
	private void readAngleInfo(byte[] pData){
		int eps;
		int direction;
		eps = Util.get2byteToInt((byte) (pData[2]&0x7F), pData[3]);
		eps /= 222;
		if (Util.getData(pData[2],7) == 0){
			direction = 1; //左
		} else {
			direction = -1;//右
		}
		if(eps > 54){
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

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

	private void initTpmsView(Context mContext){
		TpmsFragment.hasBK = false;

		front_left_tpms=new TPMS(mContext);
		front_right_tpms=new TPMS(mContext);
		rear_left_tpms=new TPMS(mContext);
		rear_right_tpms=new TPMS(mContext);
		bk_tpms=new TPMS(mContext);

		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);

		tpmsList.add(front_left_tpms);
		tpmsList.add(front_right_tpms);
		tpmsList.add(rear_left_tpms);
		tpmsList.add(rear_right_tpms);
		tpmsList.add(bk_tpms);
	}

	private void readTpmsInfo(byte[] pData){
		if(pData[0] == 0x38) {
			front_left_tpms.setTempStr(((pData[2] & 0xFF) - 40) + "℃");
			front_right_tpms.setTempStr(((pData[3] & 0xFF) - 40) + "℃");
			rear_left_tpms.setTempStr(((pData[4] & 0xFF) - 40) + "℃");
			rear_right_tpms.setTempStr(((pData[5] & 0xFF) - 40) + "℃");
			if ((pData[6] & 0xFF) == 0xFF) {
				front_left_tpms.setPressureStr("--");
			}else {
				front_left_tpms.setPressureStr(String.format("%.1f", (0.02745f * (pData[6] & 0xFF)))+"Bar");
			}
			if ((pData[7] & 0xFF) == 0xFF) {
				front_right_tpms.setPressureStr("--");
			}else {
				front_right_tpms.setPressureStr(String.format("%.1f", (0.02745f * (pData[7] & 0xFF)))+"Bar");
			}
			if ((pData[8] & 0xFF) == 0xFF) {
				rear_left_tpms.setPressureStr("--");
			}else {
				rear_left_tpms.setPressureStr(String.format("%.1f", (0.02745f * (pData[8] & 0xFF)))+"Bar");
			}
			if ((pData[9] & 0xFF) == 0xFF) {
				rear_right_tpms.setPressureStr("--");
			}else {
				rear_right_tpms.setPressureStr(String.format("%.1f", (0.02745f * (pData[9] & 0xFF)))+"Bar");
			}
		}
		if(pData[0] == 0x39){
			front_left_tpms.setTyrePressMsg(getTpmsWarn(pData[2]));
			front_right_tpms.setTyrePressMsg(getTpmsWarn(pData[3]));
			rear_left_tpms.setTyrePressMsg(getTpmsWarn(pData[4]));
			rear_right_tpms.setTyrePressMsg(getTpmsWarn(pData[5]));
		}
		mCanBaseData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanBaseData, MyContants.TYRE_BK);
	}

	private String getTpmsWarn(byte data){
		switch (data){
			case 0x00:
				return getStr(R.string.str_tpms_warn_ok);
			case 0x01:
				return getStr(R.string.str_tpms_warn_red);
			case 0x02:
				return getStr(R.string.str_tpms_warn_red_leak_quick);
			case 0x03:
				return  getStr(R.string.str_tpms_warn_yellow);
			default:
				return "";
		}
	}


	//中控设置相关
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}
	ArrayList<ISettingItem> settingList=new ArrayList<ISettingItem>();
	IMenuItem menuSetting =new MenuItem();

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
	ISettingItem item_0x0C = new SettingItem();
	ISettingItem item_0x0D = new SettingItem();
	ISettingItem item_0x0E = new SettingItem();
	ISettingItem item_0x0F = new SettingItem();
	ISettingItem item_0x10 = new SettingItem();
	ISettingItem item_0x11 = new SettingItem();//车型设置
	//整车背光亮度,只有信息没有命令

	private void initSetting(){
		String str_0x01[][] = {
				{ getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High) },
				{ "A7020100", "A7020101", "A7020102" } };
		item_0x01.setItemTitle(getStr(R.string.jac_setting_volume));
		item_0x01.setItemDialogStr(str_0x01);
		String str_0x02[][] = {
				{ getStr(R.string.jac_zero_second), getStr(R.string.thirty_second), getStr(R.string.SixtySecond)
						, getStr(R.string.time90s), getStr(R.string.OneTwenty)},
				{ "A7020200", "A7020201", "A7020202", "A7020203", "A7020204" } };
		item_0x02.setItemTitle(getStr(R.string.jac_light_outside_delay_time));
		item_0x02.setItemDialogStr(str_0x02);
		String str_0x03[][] = {
				{ getStr(R.string.jac_zero_second), getStr(R.string.jac_fifteen_second), getStr(R.string.thirty_second)
						, getStr(R.string.jac_fortyfive_second), getStr(R.string.SixtySecond)},
				{ "A7020300", "A7020301", "A7020302", "A7020303", "A7020304" } };
		item_0x03.setItemTitle(getStr(R.string.jac_light_inside_delay_time));
		item_0x03.setItemDialogStr(str_0x03);
		String str_0x04[][] = {
				{ getStr(R.string.Close), getStr(R.string.jac_15km_lock), getStr(R.string.jac_40km_lock) },
				{ "A7020400", "A7020401", "A7020402" } };
		item_0x04.setItemTitle(getStr(R.string.jac_autospeed_lock));
		item_0x04.setItemDialogStr(str_0x04);
		String str_0x05[][] = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020500", "A7020501"} };
		item_0x05.setItemTitle(getStr(R.string.jac_fortify_voice));
		item_0x05.setItemDialogStr(str_0x05);
		String str_0x06[][] = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020600", "A7020601"} };
		item_0x06.setItemTitle(getStr(R.string.jac_locate_light));
		item_0x06.setItemDialogStr(str_0x06);
		String str_0x07[][] = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020700", "A7020701"} };
		item_0x07.setItemTitle(getStr(R.string.jac_turn_assitant_light));
		item_0x07.setItemDialogStr(str_0x07);
		String str_0x08[][] = {
				{ "15km/h", "30km/h"},
				{ "A7020800", "A7020801"} };
		item_0x08.setItemTitle(getStr(R.string.jac_panorama_exit_speed));
		item_0x08.setItemDialogStr(str_0x08);
		String str_0x09[][] = {
				{ getStr(R.string.Low), getStr(R.string.common), getStr(R.string.High) },
				{ "A7020900", "A7020901", "A7020902" } };
		item_0x09.setItemTitle(getStr(R.string.jac_0x09));
		item_0x09.setItemDialogStr(str_0x09);
		String str_0x0A[][] = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020A00", "A7020A01"} };
		item_0x0A.setItemTitle(getStr(R.string.hw_jh_auto_win));
		item_0x0A.setItemDialogStr(str_0x0A);
		String str_0x0C[][] = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020C00", "A7020C01"} };
		item_0x0C.setItemTitle(getStr(R.string.hw_jh_elec_mirror));
		item_0x0C.setItemDialogStr(str_0x0C);
		String str_0x0D[][] = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020D00", "A7020D01"} };
		item_0x0D.setItemTitle(getStr(R.string.jac_0x0D));
		item_0x0D.setItemDialogStr(str_0x0D);
		String str_0x0E[][] = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020E00", "A7020E01"} };
		item_0x0E.setItemTitle(getStr(R.string.jac_0x0E));
		item_0x0E.setItemDialogStr(str_0x0E);
		String str_0x0F[][] = {
				{"1", "2","3","4","5"},
				{ "A7020F01", "A7020F02","A7020F03", "A7020F04","A7020F05"} };
		item_0x0F.setItemTitle(getStr(R.string.jac_0x0F));
		item_0x0F.setItemDialogStr(str_0x0F);
		String str_0x10[][] = {
				{"1", "2","3","4","5"},
				{ "A7021001", "A7021002","A7021003", "A7021004","A7021005"} };
		item_0x10.setItemTitle(getStr(R.string.jac_0x10));
		item_0x10.setItemDialogStr(str_0x10);

		String str_0x11[][] = {
				{getStr(R.string.jac_iev7_without_360),
				getStr(R.string.jac_iev7_with_360)},
				{"A7021100","A7021101"}
		};
		item_0x11.setItemTitle(getStr(R.string.car_type_setts));
		item_0x11.setItemDialogStr(str_0x11);
		item_0x11.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

		//列表清空
		settingList.clear();
		//列表填充
		settingList = addToSettingItem(settingList, item_0x01);
		settingList = addToSettingItem(settingList, item_0x02);
		settingList = addToSettingItem(settingList, item_0x03);
		settingList = addToSettingItem(settingList, item_0x04);
		settingList = addToSettingItem(settingList, item_0x05);
		settingList = addToSettingItem(settingList, item_0x06);
		settingList = addToSettingItem(settingList, item_0x07);
		settingList = addToSettingItem(settingList, item_0x08);
		settingList = addToSettingItem(settingList, item_0x09);
		settingList = addToSettingItem(settingList, item_0x0A);
		settingList = addToSettingItem(settingList, item_0x0C);
		settingList = addToSettingItem(settingList, item_0x0D);
		settingList = addToSettingItem(settingList, item_0x0E);
		settingList = addToSettingItem(settingList, item_0x0F);
		settingList = addToSettingItem(settingList, item_0x10);
		settingList = addToSettingItem(settingList, item_0x11);
		//
		menuSetting.setMenuTitle(getStr(R.string.setting));
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.car_type_setts))){
			iSettingItem.setItemIndex(which);
			mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanBaseData, 0);
		}
	}

	private void readSettingInfo(byte[] pData){
		item_0x01.setItemIndex(pData[2]&0xff);
		item_0x02.setItemIndex(pData[3]&0xff);
		item_0x03.setItemIndex(pData[4]&0xff);
		item_0x04.setItemIndex(pData[5]&0xff);
		item_0x05.setItemIndex(pData[6]&0xff);
		item_0x06.setItemIndex(pData[7]&0xff);
		item_0x07.setItemIndex(pData[8]&0xff);
		item_0x08.setItemIndex(pData[9]&0xff);
		item_0x09.setItemIndex(pData[10]&0xff);
		item_0x0A.setItemIndex(pData[11]&0xff);
		item_0x0C.setItemIndex(pData[13]&0xff);
		item_0x0D.setItemIndex(pData[14]&0xff);
		item_0x0E.setItemIndex(pData[15]&0xff);
		item_0x0F.setItemIndex((pData[16]&0xff)-1);
		item_0x10.setItemIndex((pData[17]&0xff)-1);

//		initSetting();
		mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanBaseData, 0);
	}



	//新能源界面
	private void readNewEnergyInfo(byte[] pData){

	}

}
