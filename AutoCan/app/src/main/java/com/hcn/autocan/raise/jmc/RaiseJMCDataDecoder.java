package com.hcn.autocan.raise.jmc;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import android.content.Context;
import android.os.Message;
import android.provider.Settings;
import android.util.Log;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.besturn.Besturn16B50Decoder;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;
import com.hcn.util.Utility;

public class RaiseJMCDataDecoder extends CanDataBaseDecorder{

	CanBaseData mCanbusData = null;
	
	int[][] Menu = { 
			{ R.drawable.can_setting, R.string.main_canset },
//			{ R.drawable.can_eq, R.string.main_caneq },
			{ R.drawable.can_info, R.string.main_carinfo },
//			{ R.drawable.can_air, R.string.main_carAir }, 
			};
	
	public RaiseJMCDataDecoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
	
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(2, true);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		mCanbusData = getCanbusData();
		initInfoItem();
		initSetting();
	
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		
	}

	public int[][] getMainMenuItemData() {
		return Menu;
	}
	
	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if(mCanbusData == null)
			mCanbusData = new CanBaseData() {};
		return mCanbusData;
	}
	private byte[] key_info = null;
	private byte[] arr7dData = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[0]&0xFF){
		case 0x7D:
			if (!Util.checkDiff(pData, arr7dData, pData[1], 2)) {
				return false;
			}
			readCarInfo(pData, size);
			arr7dData = pData;
			break;
		case 0x7E:
			readFuction(pData, size);
			break;
		case 0x20:
			if (!Util.checkDiff(pData, key_info, pData[1], 2)) {
				return false;
			}
			ReadKeyInfo(pData, size);
			key_info = pData;
			break;
		}
		return false;
	}


	private void ReadKeyInfo(byte[] pData, int size) {
		// 方控
		release_type = 1;
		if ((pData[3] & 0xff) == 1) {
			press_type = 1;
			handleSWCPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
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
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x07:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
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

		if (mCurrentSWCKeyCode == 0 || this.press_type != release_type) {
			return;
		}
		if (!mbSWCLongPress) {
			if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) {
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			}else if(!Utility.getSystemProperty("persist.sys.havevoice", "0").equals("1") && mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP){
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			}else {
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
				PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
				break;
			case Besturn16B50Decoder.SHORT_PRESS_RPT:// 长按RPT进导航
				PerformSWCKey(OpandoraKeyIndex.KEY_NAV);
				break;
			case OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP://语音长按接电话
				PerformSWCKey(OpandoraKeyIndex.KEY_CALL_ON);
				break;
			default:
				break;
		}
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub
		
	}
	
	
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		if (canActivity == null) {
			return;
		} 
		if(imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class
					.getName());
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
	}

	private void readCarInfo(byte[] pData, int size){
		switch(pData[2]){
			case 0x00:
				readVersionInfo(pData, size);
				break;
			case 0x01:
				//售后20200727
				//睿志诚_车辆信息_串口通讯协议V3.4.pdf 实现左右转向检测
				//有些车不支持 左右视图 但是又有转向信息，需要增加开关判断
				if(Settings.System.getInt(mServiceContext.getContentResolver(),key_left_right_turn,0)!=1){
					return ;
				}
				//处理 灯光信息里面的左右转向
				if(pData[2]==0x01){
					//左 转向
					if(Util.getData(pData[3],4,4)==1
					|| Util.getData(pData[3],3,3)==1){
						handle360Video(true);
					}else {
						handle360Video(false);
					}
				}
				break;
			case 0x02:
			case 0x03:
			case 0x04:
			case 0x06:
			case 0x07:
			case 0x09:
			case 0x0A:
			case 0x0B:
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
			// // TODO Auto-generated catch block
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
			if (old_door_data != Util.getData(pData[3], 2,7))
				mDoorView.RefreshWithoutTimeout();
		}
		old_door_data = Util.getData(pData[3], 0, 4);
	}
	
	boolean hasAngle = false;
	private void readAngleInfo(byte[] pData, int size){
		
		if(!hasAngle) return;
		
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
		if(eps > 54)
			eps = 54;
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}
	
	
	ArrayList<ICarInfoItem> myCarInfoList = null;
	public ArrayList<ICarInfoItem> getCarInfoList()
	{
		return myCarInfoList;
	}
	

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
	
	ICarInfoItem item_left_safetybelt = new CarInfoItem();
	ICarInfoItem item_right_safetybelt = new CarInfoItem();
	ICarInfoItem item_acc = new CarInfoItem();
	ICarInfoItem item_light = new CarInfoItem();
	ICarInfoItem item_reverse = new CarInfoItem();
	ICarInfoItem item_handpark = new CarInfoItem();
	
	ICarInfoItem item_instant_oil = new CarInfoItem();
	ICarInfoItem item_average_oil = new CarInfoItem();
	ICarInfoItem item_water_temp = new CarInfoItem();
	ICarInfoItem item_env_temp = new CarInfoItem();
	ICarInfoItem item_oil_temp = new CarInfoItem();
	ICarInfoItem item_rotation = new CarInfoItem();
	ICarInfoItem item_volt = new CarInfoItem();
	
	private void readInfoListItem(byte[] pData, int size){
		
		if(myCarInfoList==null)
		{
			myCarInfoList=new ArrayList<ICarInfoItem>();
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
				}
			}
			
		}
		
		if(pData[2] == 0x02){
			item_rain_brush.setTitle(getStr(R.string.raise_rainbrush));
			if(Util.getData(pData[3], 0, 2) == 0)
				item_rain_brush.setValue(getStr(R.string.raise_rainbrush_off));
			else
				item_rain_brush.setValue(Util.getData(pData[3], 0, 2)
					+getStr(R.string.raise_rank));
		}
		
		if(pData[2] == 0x03){
			item_instant_speed.setTitle(getStr(R.string.raise_instant_speed));
			item_instant_speed.setValue(Util.get2byteToInt(pData[4],pData[3]) + "KM/H");
			item_average_speed.setTitle(getStr(R.string.raise_average_speed));
			item_average_speed.setValue(Util.get2byteToInt(pData[6],pData[5]) + "KM/H");
		}
		
		if(pData[2] == 0x04){
			item_total_trip.setTitle(getStr(R.string.raise_total_trip));
			item_total_trip.setValue(Util.get3byteToInt(pData[5],pData[4],pData[3]) + "KM");
			item_available_trip.setTitle(getStr(R.string.raise_available_trip));
			item_available_trip.setValue(Util.get2byteToInt(pData[7],pData[6]) + "KM");
		}
		
		if(pData[2] == 0x06){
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
		}
		
		if(pData[2] == 0x07){
			item_instant_oil.setTitle(getStr(R.string.raise_instant_oil));
			item_instant_oil.setValue((Util.get2byteToInt(pData[4],pData[3])/10) + "L/100Km");
			item_average_oil.setTitle(getStr(R.string.raise_average_oil));
			item_average_oil.setValue((Util.get2byteToInt(pData[6],pData[5])/10) + "L/100Km");
		}
		
		if(pData[2] == 0x09){
			item_water_temp.setTitle(getStr(R.string.raise_water_temp));
			item_water_temp.setValue((pData[3] - 40) + "℃");
			item_env_temp.setTitle(getStr(R.string.raise_env_temp));
			item_env_temp.setValue((pData[4] - 40) + "℃");
			item_oil_temp.setTitle(getStr(R.string.raise_oil_temp));
			item_oil_temp.setValue((pData[5] - 40) + "℃");
		}
		
		if(pData[2] == 0x0A){
			item_rotation.setTitle(getStr(R.string.raise_rotaion));
			item_rotation.setValue( (Util.get2byteToInt(pData[4],pData[3])/4) + "rpm");
		}
		
		if(pData[2] == 0x0B){
			item_volt.setTitle(getStr(R.string.raise_volt));
			item_volt.setValue( (Util.get2byteToInt(pData[4],pData[3])/1000) + "V");
		}
		
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}
	
	private void readFuction(byte[] pData, int size){
		
		myCarInfoList = null;
		myCarInfoList=new ArrayList<ICarInfoItem>();

		
		for(int i=0; i<7; i++){
			if(Util.getData(pData[2], i+1) == 1 && item_lightbub.get(i)!=null) {
				if(!myCarInfoList.contains(item_lightbub.get(i))){
					myCarInfoList.add(item_lightbub.get(i));
				}
			}
		}
		
		checkout(Util.getData(pData[3], 7), item_rain_brush);
		checkout(Util.getData(pData[4], 7), item_instant_speed);
		checkout(Util.getData(pData[4], 6), item_average_speed);
		checkout(Util.getData(pData[5], 7), item_total_trip);
		checkout(Util.getData(pData[5], 6), item_available_trip);
		
		if(Util.getData(pData[6], 7) == 1)
			hasDoor = true;
		else 
			hasDoor = false;
		
		checkout(Util.getData(pData[7], 5), item_right_safetybelt);
		checkout(Util.getData(pData[7], 4), item_handpark);
		checkout(Util.getData(pData[7], 3), item_left_safetybelt);
		checkout(Util.getData(pData[7], 2), item_acc);
		checkout(Util.getData(pData[7], 1), item_reverse);
		checkout(Util.getData(pData[7], 0), item_light);
		checkout(Util.getData(pData[8], 7), item_instant_oil);
		checkout(Util.getData(pData[8], 6), item_average_oil);
		
		if(Util.getData(pData[9], 7) == 1)
			hasAngle = true;
		else 
			hasAngle = false;
		
		checkout(Util.getData(pData[10], 7), item_water_temp);
		checkout(Util.getData(pData[10], 6), item_env_temp);
		checkout(Util.getData(pData[10], 5), item_oil_temp);
		checkout(Util.getData(pData[11], 7), item_rotation);
		checkout(Util.getData(pData[11], 6), item_volt);
		
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0xFF);
	}
	
	private void checkout(int hasFunc, final ICarInfoItem object){
		if(hasFunc == 1){
			if(!myCarInfoList.contains(object)) {
			 	myCarInfoList.add(object);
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

	}

	//设置
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}
	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();

	//车侧安全影像辅助系统
	ISettingItem item0x01 = new SettingItem();
	//HUD上升时，仪表仍显示时速
	ISettingItem item0x02 = new SettingItem();

	//左右转向开关 纳智捷车型处理左右视
	private ISettingItem item_left_right_turn = new SettingItem();
	private String key_left_right_turn="nzj_left_right_turn";
	private String  left_right_turn[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	private int mLeftRightCheck = 0;

	private void initSetting(){
		item0x01.setItemTitle(getStr(R.string.NazhijieCarSideSafeVideoSystem));
		String str1[][] = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "83020100", "83020101" } };
		item0x01.setItemDialogStr(str1);
		item0x02.setItemTitle(getStr(R.string.panel_show_speed_when_hud_raising));
		String str2[][] = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "83020200", "83020201" } };
		item0x02.setItemDialogStr(str2);

		int value = Settings.System.getInt(mServiceContext.getContentResolver(),key_left_right_turn,0);
		item_left_right_turn.setItemDialogStr(left_right_turn);
		item_left_right_turn.setItemIndex(value);
		mLeftRightCheck = value;
		item_left_right_turn.setItemTitle(getStr(R.string.str_left_right_video_check));
		item_left_right_turn.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

		settingList.clear();
		settingList = addToSettingItem(settingList, item0x01);
		settingList = addToSettingItem(settingList, item0x02);

		if(CanApp.getCanBusType()== AutoCanBusType.eCBT_RAISE_NAZHIJIE_U6){
			settingList = addToSettingItem(settingList, item_left_right_turn);
		}
		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(
				getStr(R.string.NazhijieCarSideSafeVideoSystem))){
			item0x01.setItemIndex(which);
		}
		if(iSettingItem.getItemTitle().equals(
				getStr(R.string.panel_show_speed_when_hud_raising))){
			item0x02.setItemIndex(which);
		}
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_left_right_video_check))) {
			item_left_right_turn.setItemIndex(which);
			Settings.System.putInt(mServiceContext.getContentResolver(),key_left_right_turn,which);
			mLeftRightCheck = which;
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}
}
