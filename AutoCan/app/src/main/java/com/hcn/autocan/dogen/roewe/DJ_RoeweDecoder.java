package com.hcn.autocan.dogen.roewe;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ScrollView;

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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * Created by xieyuguang
 * Date: 2020/10/26
 * Description:
 * 道骏协议_荣威_i5  v00.07.pdf
 */
public class DJ_RoeweDecoder extends CanDataBaseDecorder {

	private CanBaseData mCanBaseData;

	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;

	int[][] menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
	};

	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ion,
			R.id.air_set_wind_up,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_mode,
			R.id.air_set_air_lock_rear,
			R.id.air_set_follower,
			R.id.air_set_nanoe,
			R.id.air_set_auto_swing,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_steer,
			R.id.air_set_max_front,
			R.id.air_set_fornt_heat,
			R.id.air_set_dual,
			R.id.air_set_auto,
			R.id.air_set_ac_max,
	};
	int[] VISIBLE_ID = {
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_back_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
	};

	public DJ_RoeweDecoder(Context mContext) {
		super(mContext);
		mCanBaseData = getCanbusData();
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
		//
		mRadarOnClick = new MyRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl = (ScrollView) mRadarVedioView.getLayout()
								.findViewById(R.id.layout_backcar_button);
						layout_360_ctrl.setVisibility(View.VISIBLE);
						layout_360_ctrl = null;
						ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout()
										.findViewById(R.id.camera_close);
						camera_close.setVisibility(View.VISIBLE);
						imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
						imgv.setVisibility(View.GONE);
						//根据设置里的2D/3D模式，显示对应的按钮
						Button btn_temp;
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button1);
						btn_temp.setVisibility(View.VISIBLE);
						if(_360Mode == 0) {
							btn_temp.setText(R.string.front_view_narrow);
						}else{
							btn_temp.setText(R.string.str_baic_front);
						}
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button2);
						btn_temp.setVisibility(View.VISIBLE);
						if(_360Mode == 0) {
							btn_temp.setText(R.string.front_view_wide);
						}else{
							btn_temp.setText(R.string.str_baic_rear);
						}
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button3);
						btn_temp.setVisibility(View.VISIBLE);
						if(_360Mode == 0) {
							btn_temp.setText(R.string.rear_view_narrow);
						}else{
							btn_temp.setText(R.string.left_front);
						}
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button4);
						btn_temp.setVisibility(View.VISIBLE);
						if(_360Mode == 0) {
							btn_temp.setText(R.string.rear_view_narrow);
						}else{
							btn_temp.setText(R.string.right_front);
						}
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button5);
						btn_temp.setVisibility(View.VISIBLE);
						if(_360Mode == 0) {
							btn_temp.setText(R.string.str_baic_left);
						}else{
							btn_temp.setText(R.string.left_rear);
						}
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button6);
						btn_temp.setVisibility(View.VISIBLE);
						if(_360Mode == 0) {
							btn_temp.setText(R.string.str_baic_right);
						}else{
							btn_temp.setText(R.string.right_rear);
						}
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button7);
						if(_360Mode == 0) {
							btn_temp.setVisibility(View.GONE);
						}else{
							btn_temp.setVisibility(View.VISIBLE);
							btn_temp.setText(R.string.str_baic_left);
						}
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button8);
						if(_360Mode == 0) {
							btn_temp.setVisibility(View.GONE);
						}else{
							btn_temp.setVisibility(View.VISIBLE);
							btn_temp.setText(R.string.str_baic_right);
						}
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

	@Override
	public void RequestData() {

	}

	@Override
	public CanBaseData getCanbusData() {
		if(mCanBaseData == null){
			mCanBaseData = new CanBaseData() {
			};
		}
		return mCanBaseData;
	}

	@Override
	public int[][] getMainMenuItemData() {
		return menu;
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
		if(imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if(imageID == R.drawable.can_panorama){
			handle360Video(true);
			sendStringCmd("8B020601");
		}
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch (pData[0]){
			case 0x01:
				if(pData[3] == 0x01){
					handleSWCPress(pData[2]&0xff);
				}else if(pData[3] == 0x00){
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x03:
				readAirInfo(pData);
				break;
			case 0x06:
				readSettingInfo(pData);
				break;
			case 0x16://车速转速
				break;
			case 0x22:
				readRadarInfo(pData);
				break;
			case 0x30:
				updateVersionInfo(mCanBaseData, pData, size);
				break;
			case 0x24:
				readDoorInfo(pData);
				readTurnSignal(pData);
				break;
			case 0x26:
				readAngleInfo(pData);
				break;
			case 0x27:
				readMediaButton(pData);
				break;
		}
		return false;
	}
	private boolean trigger_turn;
	private void readTurnSignal(byte[] pData) {
		int value_auto_turn=Settings.System.getInt(mServiceContext.getContentResolver(),key_dj_roewe_turn,0);
		if(value_auto_turn==0){
			return;
		}
		int light_value=Util.getData(pData[3],4,5);
		if(light_value==0){
			//close
			if(trigger_turn){
				sendStringCmd("8B020600");
				handle360Video(false);
				trigger_turn=false;
			}
		}else if(light_value==1){
			//left
			trigger_turn=true;
			handle360Video(true);
			if(_360Mode==0){
				sendStringCmd("8B020305");
			}else if(_360Mode==1){
				sendStringCmd("8B020407");
			}
			//myHandler.removeMessages(DEAL_TURN_SIGNAL);
			//myHandler.sendEmptyMessageDelayed(DEAL_TURN_SIGNAL,2000);
		}else if(light_value==2){
			//right
			trigger_turn=true;
			handle360Video(true);
			if(_360Mode==0){
				sendStringCmd("8B020306");
			}else if(_360Mode==1){
				sendStringCmd("8B020408");
			}
			//myHandler.removeMessages(DEAL_TURN_SIGNAL);
			//myHandler.sendEmptyMessageDelayed(DEAL_TURN_SIGNAL,2000);
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0x00)
			return;//还没有释放按键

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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x24:
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x25:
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
	public void HandleCanbusMessage(Message msg) {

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
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_Roewe_i5){
			air_obj.windLevelMax(6);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_Roewe_Ei5){
			air_obj.windLevelMax(8);
		}
		air_obj.windLevel(Util.getData(pData[2],0,3));
		air_obj.rearDisFog(Util.getData(pData[2],4));
		if(Util.getData(pData[2],5) == 1){
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}
		air_obj.AC(Util.getData(pData[2],6));
		air_obj.airPower(Util.getData(pData[2],7));
		//
		switch(Util.getData(pData[3], 0, 3)){
			case 3:
				air_obj.windMode(MyContants.WM_DOWN);
				break;
			case 4:
				air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
				break;
			case 5:
				air_obj.windMode(MyContants.WM_PARALLEL);
				break;
			case 7:
				air_obj.windMode(MyContants.WM_UP);
				break;
			case 8:
				air_obj.windMode(MyContants.WM_UP_DOWN);
				break;
			default:
				air_obj.windMode(MyContants.WM_NULL);
				break;
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_Roewe_i5){
			air_obj.setLeftTemp(pData[4]+"");
			air_obj.setRightTemp(pData[4]+"");
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_Roewe_Ei5){
			if(pData[4] == 0x01){
				air_obj.setLeftTemp("LO");
				air_obj.setRightTemp("LO");
			}else if(pData[4] == 0x0F){
				air_obj.setLeftTemp("HI");
				air_obj.setRightTemp("HI");
			}else if(pData[4]>=0x02 && pData[4]<=0x0E){
				air_obj.setLeftTemp( (14+pData[4]) +"℃");
				air_obj.setRightTemp( (14+pData[4]) +"℃");
			}else{
				air_obj.setLeftTemp("--");
				air_obj.setRightTemp("--");
			}
		}
		air_obj.rightChairHeat(Util.getData(pData[6],0,3));
		air_obj.leftChairHeat(Util.getData(pData[6],4,7));

		air_obj.SmallAuto(Util.getData(pData[8], 0));
		air_obj.autoMode(Util.getData(pData[8], 2));

		mCanBaseData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanBaseData, 0);

		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] data = new  byte[4];
		data[0] = (byte) 0x71;
		data[1] = 0x02;
		switch(v.getId()){
			case R.id.air_set_cycle_btn:
				data[2] = 0x03;
				break;
			case R.id.air_set_back_heat:
				data[2] = 0x05;
				break;
			case R.id.air_set_fan_add:
				data[2] = 0x06;
				break;
			case R.id.air_set_fan_dec:
				data[2] = 0x07;
				break;
			case R.id.air_set_ac:
				data[2] = 0x08;
				break;
			case R.id.air_set_air_off_on:
				data[2] = 0x0A;
				break;
			case R.id.air_set_left_t_add:
			case R.id.air_set_right_t_add:
				data[2] = 0x0C;
				break;
			case R.id.air_set_left_t_dec:
			case R.id.air_set_right_t_dec:
				data[2] = 0x0D;
				break;
			case R.id.air_set_wind_pall_down:
				data[2] = 0x12;
				break;
			case R.id.air_set_wind_up_down:
				data[2] = 0x13;
				break;
			case R.id.air_set_wind_up:
				data[2] = 0x21;
				break;
			case R.id.air_set_wind_palle:
				data[2] = 0x22;
				break;
			case R.id.air_set_wind_down:
				data[2] = 0x23;
				break;
			case R.id.air_set_left_heat:
				data[2] = 0x24;
				break;
			case R.id.air_set_right_heat:
				data[2] = 0x25;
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

	private void readRadarInfo(byte[] pData){
		mRadarVedioView.mRearLeft = 8-pData[2];
		mRadarVedioView.mRearMidLeft = 8-pData[3];
		mRadarVedioView.mRearMidRight = 8-pData[4];
		mRadarVedioView.mRearRight = 8-pData[5];
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	private int preDoorData = -1;
	private void readDoorInfo(byte[] pData){
		mDoorView.mRear = Util.getData(pData[2], 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7);
		int nIsHasOneOpen =
				mDoorView.mRear
						+ mDoorView.mFrontLeft + mDoorView.mFrontRight
						+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		}else{
			if(Util.getData(pData[2],3,7) != preDoorData) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		preDoorData = Util.getData(pData[2],3,7);
	}

	/**
	 * 由模拟器得
	 * 25088左 -  32768 -   40192右
	 * @param pData
	 */
	private void readAngleInfo(byte[] pData){
		int eps = Util.get2byteToInt(pData[3], pData[2]);
		int direction;
		if (eps > 32868) {//右转
			eps = eps - 32768;
			direction = -1;
		} else {//左转
			eps = 32768 - eps;
			direction = 1;
		}
		eps/=142;
		if(eps > 54) {//防止错误数据过大
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}

	private void readMediaButton(byte[] pData){
		if(pData[2] == 0x01){//旋钮VOL+
			goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
		} else if(pData[2] == 0x02){//旋钮VOL-
			goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
		}else{//非旋钮
			if(pData[3] == 0x01){
				if(mCurrentSWCKeyCode != 0x00)
					return;//还没有释放按键
				mbSWCLongPress = false;
				mSWCKeyIntervalTime = System.currentTimeMillis();
				mHandler.removeMessages(SWC_LONG_PRESS);
				switch (pData[2]&0xFF) {
					case 0x05:
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
						mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
						break;
				}
			}else if(pData[3] == 0x00){
				handleSWCRelease(mCurrentSWCKeyCode);
			}
		}
	}

	//设置项
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}
	ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
	IMenuItem menuSetting_one =new MenuItem();

	ISettingItem itemCarStabilityControl = new SettingItem();
	ISettingItem itemStableControlMode= new SettingItem();
	ISettingItem itemEcoDriving = new SettingItem();
	ISettingItem itemAccompanyHome = new SettingItem();
	ISettingItem itemSeekCarIndicator = new SettingItem();
	ISettingItem itemSteerFeeling = new SettingItem();
	ISettingItem itemTimeFormat = new SettingItem();
	//
	private int _360Mode = 0;//全景界面根据2D/3D模式显示按键
	ISettingItem itemTurningAuto360 = new SettingItem();
	ISettingItem item360Mode = new SettingItem();
	ISettingItem itemBackcarSupportLine = new SettingItem();

	private void initSetting(){

		itemCarStabilityControl.setItemTitle(getStr(R.string.MGGS_Body_Stability_Control));
		String[][] str1 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020100", "83020101"},
		};
		itemCarStabilityControl.setItemDialogStr(str1);

		itemStableControlMode.setItemTitle(getStr(R.string.stable_control_mode));
		String[][] str2 = {
				{getStr(R.string.Standard), getStr(R.string.Sport)},
				{"83020200", "83020201"}
		};
		itemStableControlMode.setItemDialogStr(str2);

		itemEcoDriving.setItemTitle(getStr(R.string.eco_driving));
		String[][] str3 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020300", "83020301"},
		};
		itemEcoDriving.setItemDialogStr(str3);

		itemAccompanyHome.setItemTitle(getStr(R.string.rs_cherry_FollowHome));
		String[][] str4 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020400", "83020401"},
		};
		itemAccompanyHome.setItemDialogStr(str4);

		itemSeekCarIndicator.setItemTitle(getStr(R.string.MGGS_VehicleFindingIndicator));
		String[][] str5 = {
				{getStr(R.string.only_light), getStr(R.string.light_and_horn)},
				{"83020500", "83020501"},
		};
		itemSeekCarIndicator.setItemDialogStr(str5);

		itemSteerFeeling.setItemTitle(getStr(R.string.steer_turning_feeling));
		String[][] str6 = {
				{getStr(R.string.lightness), getStr(R.string.Standard), getStr(R.string.calm)},
				{"83020600", "83020601", "83020603"},
		};
		itemSteerFeeling.setItemDialogStr(str6);

		itemTimeFormat.setItemTitle(getStr(R.string.time_format));
		String[][] str7 = {
				{getStr(R.string.b70_mode_12), getStr(R.string.b70_mode_24)},
				{"83020700", "83020701"},
		};
		itemTimeFormat.setItemDialogStr(str7);

		//360全景控制
		itemTurningAuto360.setItemTitle(getStr(R.string.auto360_turninglight));
		String[][] str8 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"8B020100", "8B020101"},
		};
		itemTurningAuto360.setItemDialogStr(str8);
		int value_auto_turn=Settings.System.getInt(mServiceContext.getContentResolver(),key_dj_roewe_turn,0);
		itemTurningAuto360.setItemIndex(value_auto_turn);
		item360Mode.setItemTitle(getStr(R.string.mode_360));
		String[][] str9 = {
				{"2D", "3D"},
				{"8B020200", "8B020201"},
		};
		item360Mode.setItemDialogStr(str9);

		itemBackcarSupportLine.setItemTitle(getStr(R.string.backcar_line));
		String[][] strA = {
				{getStr(R.string.hw_gm_close), getStr(R.string.RCheryStatic),
					getStr(R.string.dynamic), getStr(R.string.RCheryStatic_Dynamic),},
				{"8B020500", "8B020501", "8B020502", "8B020503"},
		};
		itemBackcarSupportLine.setItemDialogStr(strA);

		settingList_one.clear();
		settingList_one = addToSettingItem(settingList_one, itemCarStabilityControl);
		settingList_one = addToSettingItem(settingList_one, itemStableControlMode);
		settingList_one = addToSettingItem(settingList_one, itemEcoDriving);
		settingList_one = addToSettingItem(settingList_one, itemAccompanyHome);
		settingList_one = addToSettingItem(settingList_one, itemSeekCarIndicator);
		settingList_one = addToSettingItem(settingList_one, itemSteerFeeling);
		settingList_one = addToSettingItem(settingList_one, itemTimeFormat);
		//
		settingList_one = addToSettingItem(settingList_one, itemTurningAuto360);
		settingList_one = addToSettingItem(settingList_one, item360Mode);
		settingList_one = addToSettingItem(settingList_one, itemBackcarSupportLine);

		menuSetting_one.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
		menuSetting_one.setSettingItem(settingList_one);
		allMenu = addToMenu(allMenu, menuSetting_one);
	}

	private String key_dj_roewe_turn="key_dj_roewe_turn";
	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.auto360_turninglight))){
			itemTurningAuto360.setItemIndex(which);
			Settings.System.putInt(mServiceContext.getContentResolver(),key_dj_roewe_turn,which);
			mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanBaseData, 0);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.mode_360))){
			_360Mode = which;
			item360Mode.setItemIndex(which);
			mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanBaseData, 0);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.backcar_line))){
			itemBackcarSupportLine.setItemIndex(which);
			mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanBaseData, 0);
		}
	}

	private void readSettingInfo(byte[] pData){
		itemCarStabilityControl.setItemIndex(Util.getData(pData[2],0));
		itemStableControlMode.setItemIndex(Util.getData(pData[2],1));
		itemEcoDriving.setItemIndex(Util.getData(pData[2],2));
		itemAccompanyHome.setItemIndex(Util.getData(pData[2],3));
		itemSeekCarIndicator.setItemIndex(Util.getData(pData[2],4));
		itemSteerFeeling.setItemIndex(Util.getData(pData[2],5,7));
		itemTimeFormat.setItemIndex(Util.getData(pData[3],0));
		mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanBaseData, 0);
	}

	//语音控制
	@Override
	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key){
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
				sendStringCmd("8A020301");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
				sendStringCmd("8A020300");
				break;
			case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS://吸烟模式
				sendStringCmd("8A020201");
				break;
			case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
				sendStringCmd("8A020200");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
				sendStringCmd("8A020101");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
				sendStringCmd("8A020100");
				break;
		}
	}

	@Override
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
		Calendar mCalendar = Calendar.getInstance();
		int year = mCalendar.get(Calendar.YEAR) - 2000;
		int month = mCalendar.get(Calendar.MONTH)+1;
		int day = mCalendar.get(Calendar.DAY_OF_MONTH);
		int hour = mCalendar.get(Calendar.HOUR_OF_DAY);
		int minute = mCalendar.get(Calendar.MINUTE);
		byte[] data = new byte[10];
		data[0] = (byte) 0x84;
		data[1] = 0x08;
		data[2] = (byte) year;
		data[3] = (byte) month;
		data[4] = (byte) day;
		data[5] = (byte) hour;
		data[6] = (byte) minute;
		if(mCalendar.get(Calendar.SECOND) % 10 ==0) {
			sendCmdToCan(data, data.length);
		}
	}

	//360界面
	//全景与触摸坐标
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

	//全景响应
	private ImageButton imgv=null;
	private ScrollView layout_360_ctrl=null;
	class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.camera_change:
					break;
				case R.id.backcar_button1://前视_窄视 / 前视
					if(_360Mode == 0){
						sendStringCmd("8B020301");
					}else {
						sendStringCmd("8B020401");
					}
					break;
				case R.id.backcar_button2://前视_广视 / 后视
					if(_360Mode == 0){
						sendStringCmd("8B020302");
					}else {
						sendStringCmd("8B020402");
					}
					break;
				case R.id.backcar_button3://后视_窄视 / 左前
					if(_360Mode == 0){
						sendStringCmd("8B020303");
					}else {
						sendStringCmd("8B020403");
					}
					break;
				case R.id.backcar_button4://后视_广视 / 右前
					if(_360Mode == 0){
						sendStringCmd("8B020304");
					}else {
						sendStringCmd("8B020404");
					}
					break;
				case R.id.backcar_button5://左视 / 左后
					if(_360Mode == 0){
						sendStringCmd("8B020305");
					}else {
						sendStringCmd("8B020405");
					}
					break;
				case R.id.backcar_button6://右视 / 右后
					if(_360Mode == 0){
						sendStringCmd("8B020306");
					}else {
						sendStringCmd("8B020406");
					}
					break;
				case R.id.backcar_button7:// -- / 左视
					if(_360Mode == 1){
						sendStringCmd("8B020407");
					}
					break;
				case R.id.backcar_button8:// -- / 右视
					if(_360Mode == 1){
						sendStringCmd("8B020408");
					}
					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.camera_close:
					handle360Video(false);
					sendStringCmd("8B020600");
					break;
				case R.id.mute_switch:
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
	private static final int TOAST_MSG=3;
	private static final int DEAL_TURN_SIGNAL=4;
	@SuppressLint("HandlerLeak")
	Handler myHandler = new Handler() {
		public void handleMessage(Message msg) {
			switch(msg.what){
				case TOAST_MSG:
					break;
				case DIALOG_SHOW:
					break;
				case DISMISS_ICON:
					layout_360_ctrl=(ScrollView) mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
					layout_360_ctrl.setVisibility(View.GONE);
					layout_360_ctrl=null;
					imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
					imgv.setVisibility(View.GONE);
					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
					camera_close.setVisibility(View.GONE);
					break;
				case DEAL_TURN_SIGNAL:
					trigger_turn=false;
					handle360Video(false);
					myHandler.removeMessages(DEAL_TURN_SIGNAL);
					sendStringCmd("8B020600");
					break;
			}
		}
	};

	@Override
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
	}
}
