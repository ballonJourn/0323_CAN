package com.hcn.autocan.SimpleSoft.BWM;

import static android.carsource.McuConstant.K_POWER;
import static android.carsource.McuConstant.K_VOLUME_DEC;
import static android.carsource.McuConstant.K_VOLUME_INC;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.SimpleSoft.VW.CanbusData_VW;
import com.hcn.autocan.SimpleSoft.VW.VWEQFragment;
import com.hcn.autocan.SimpleSoft.VW.VWInfoFragment;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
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
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

/**
 * @author: yuhaifeng
 * @Time: 2022-11-15
 * @Description:  欣朴软件_宝马 E46(BM-SS-01)_串口通信协议_V1.00.001
 */
public class BWMDataDecorder extends CanDataBaseDecorder {

	private static final String TAG = "BWMDataDecorder";

	CanBaseData mCanbusData = null;

	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	private ArrayList<IMenuItem> allMenu=new ArrayList<>();
	int[][] MenuE90={
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string. main_carinfo},
	};

	public BWMDataDecorder(Context mContext) {
		super(mContext);
		// //
		air_obj=new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mCanbusData = getCanbusData();

		initSetting();

	}
	IMenuItem menuItem=new MenuItem();
	ArrayList<ISettingItem> settingList=new ArrayList<>();
	ISettingItem item_language=new SettingItem();
	String[][] str_language={
			{getStr(R.string.bnr_lang_english_uk),getStr(R.string.bnr_lang_english_us),getStr(R.string.French),getStr(R.string.Spanish),getStr(R.string.Italian),getStr(R.string.German)}
			,{"C6030000","C6030001","C6030002","C6030003","C6030004","C6030005"}
	};
	ISettingItem item_dis_unit=new SettingItem();
	String[][] str_dis_unit={
			{getStr(R.string.km),getStr(R.string.luzheng_bmw_distance_unit)},
			{"C6030100","C6030101"}
	};
	ISettingItem item_avg_oil_unit=new SettingItem();
	String[][] str_avg_oil_unit={
			{getStr(R.string.L100km),getStr(R.string.kmL),getStr(R.string.mpgUS),getStr(R.string.mpgUK)},
			{"C6030200","C6030201","C6030202","C6030203"}
	};
	ISettingItem item_temp_unit=new SettingItem();
	String[][] str_temp_unit={
			{getStr(R.string.hw_bk_temp_u_c),getStr(R.string.hw_bk_temp_u_f)},
			{"C6030300","C6030301"}
	};
	ISettingItem item_time_form=new SettingItem();
	String[][] str_time_form={
			{getStr(R.string.b70_mode_12),getStr(R.string.b70_mode_24)},
			{"C6030400","C6030401"}
	};
	public void initSetting(){
		item_language.setItemTitle(getStr(R.string.str_language_settings));
		item_language.setItemDialogStr(str_language);

		item_dis_unit.setItemTitle(getStr(R.string.distance_unit));
		item_dis_unit.setItemDialogStr(str_dis_unit);

		item_avg_oil_unit.setItemTitle(getStr(R.string.luzheng_bmw_oil_unit));
		item_avg_oil_unit.setItemDialogStr(str_avg_oil_unit);

		item_temp_unit.setItemTitle(getStr(R.string.hw_bk_temp_u));
		item_temp_unit.setItemDialogStr(str_temp_unit);

		item_time_form.setItemTitle(getStr(R.string.time));
		item_time_form.setItemDialogStr(str_time_form);

		settingList=addToSettingItem(settingList,item_language);
		settingList=addToSettingItem(settingList,item_dis_unit);
		settingList=addToSettingItem(settingList,item_avg_oil_unit);
		settingList=addToSettingItem(settingList,item_temp_unit);
		settingList=addToSettingItem(settingList,item_time_form);

		menuItem.setMenuTitle(getStr(R.string.str_other_setting));
		menuItem.setSettingItem(settingList);
		allMenu=addToMenu(allMenu,menuItem);
	}
	@Override
	public void RequestData() {
		sendStringCmd("810101");
	}
	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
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
		Log.d("mmm",pData[0]+"");
		switch(pData[0]) {
			case 0x22://后雷达
			case 0x23://前雷达
				readRadarInfo(pData,size);
				break;
			case 0x14://背光亮度
			case 0x24://车身基本信息
				readCarInfo(pData);
				break;
			case 0x25://控制面板模拟按键返回信息
				break;
			case 0x27://车外温度
				readOutDoorTemp(pData);
				break;
			case 0x29://ESp
				ReadAngleInfo(pData,size);
				break;
			case 0x30://版本信息
				readVersionInfo(pData,size);
				break;
			case 0x33://系统配置
				readSysConfig(pData);
				break;
			case 0x38://油耗
				readOilInfo(pData);
				break;
			case 0x39:
				break;
			case 0x20:
				ReadKeyInfo(pData, size);
				break;
			default:
				break;
		}
		return false;
	}

	private void readOutDoorTemp(byte[] pData){
		int value=0;
		if (Util.getData(pData[2],7)==1){
			value=-1;
		}else{
			value=1;
		}
		if (pData[3]==0){//摄氏
			mCanbusData.outdoortemp = (Util.getData(pData[2],0,6)*0.5+value + getStr(R.string.Centigrade));
		}else if (pData[3]==1){//华氏
			mCanbusData.outdoortemp = (Util.getData(pData[2],0,6)*value + getStr(R.string.Fahrenheit));
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData,0);
	}

	private void readVersionInfo(byte[] pData,int size){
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

	public void readSysConfig(byte[] pData){
		item_language.setItemIndex(pData[2]);
		item_temp_unit.setItemIndex(pData[3]);
		item_time_form.setItemIndex(pData[4]);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	private void ReadAngleInfo(byte[] pData, int size) {

		int eps = 0;
		int direction = 0;
		short tmpdata = (short) Util.get2byteToInt(pData[3],pData[2]);

		if (tmpdata > 0) {
			direction = 1;
			eps = (int) ((tmpdata * 54.0) / 540);
		} else {
			direction = -1;
			eps = (int) ((-tmpdata * 54.0) / 540);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}

	ICarInfoItem info_avg_fuel_consumtion=new CarInfoItem();
	ICarInfoItem info_lefttrip=new CarInfoItem();
	ICarInfoItem info_avg_speed=new CarInfoItem();
	public void readOilInfo(byte[] pData){
		String tripUnit=null;
		item_dis_unit.setItemIndex(Util.getData(pData[2],3));
		if (Util.getData(pData[2],3)==0){
			tripUnit="KM";
		}else if (Util.getData(pData[2],3)==1){
			tripUnit="MILE";
		}
		String oilUnit=null;
		item_avg_oil_unit.setItemIndex(Util.getData(pData[2],0,1));
		if (Util.getData(pData[2],0,1)==0x00){
			oilUnit=getStr(R.string.L100km);
		}else if (Util.getData(pData[2],0,1)==0x01){
			oilUnit=getStr(R.string.kmL);
		}else if (Util.getData(pData[2],0,1)==0x10){
			oilUnit=getStr(R.string.mpgUS);
		}else if (Util.getData(pData[2],0,1)==0x11){
			oilUnit=getStr(R.string.mpgUK);
		}
		info_avg_fuel_consumtion.setTitle(getStr(R.string.average_fuel_consumtion));
		if ((pData[3]*256+pData[4])==0xFFFF){
			info_avg_fuel_consumtion.setValue("__");
		}else {
			info_avg_fuel_consumtion.setValue((pData[3]*256+pData[4])*0.1+oilUnit);
		}
		addToCarInfo(info_avg_fuel_consumtion);
		info_lefttrip.setTitle(getStr(R.string.lefttrip));
		if (Util.get2byteToInt(pData[3],pData[4])>=0x000&&Util.get2byteToInt(pData[3],pData[4])<=0xfa0){
			info_lefttrip.setValue(Util.get2byteToInt(pData[3],pData[4])+tripUnit);
		}
		addToCarInfo(info_lefttrip);
		info_avg_speed.setTitle(getStr(R.string.raise_average_speed));
		if ((pData[7]*256+pData[8])*0.1==0xFFFF){
			info_avg_speed.setValue("__");
		}else {
			info_avg_speed.setValue((pData[7]*256+pData[8])*0.1+getStr(R.string.KmH));
		}
		addToCarInfo(info_avg_speed);
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData,0);
	}

	ICarInfoItem info_backLight=new CarInfoItem();
	ICarInfoItem info_reverse=new CarInfoItem();
	ICarInfoItem info_P=new CarInfoItem();
	ICarInfoItem info_light=new CarInfoItem();
	ICarInfoItem info_ACC=new CarInfoItem();

	int door_status=0;

	public void readCarInfo(byte[] pData){
		if (pData[0]==0x14){
			info_backLight.setTitle(getStr(R.string.instrument_backlight_brightness));
			if (pData[2]==0){
				info_backLight.setValue("Min");
			}else if(pData[2]==0x07){
				info_backLight.setValue("Max");
			}else {
				info_backLight.setValue(pData[2]+"");
			}
			addToCarInfo(info_backLight);
		}else if (pData[0]==0x24){
			if (pData[2]!=door_status){
				if (Util.getData(pData[2], 0)==1){
					readDoorInfo(pData);
					door_status=pData[2];
				}
			}else {
				info_reverse.setTitle(getStr(R.string.raise_reverse_state));
				if (Util.getData(pData[3],0)==0){
					info_reverse.setValue(getStr(R.string.raise_reverse_no));
				}else if (Util.getData(pData[3],0)==1){
					info_reverse.setValue(getStr(R.string.raise_reverse));
				}
				addToCarInfo(info_reverse);
				info_P.setTitle(getStr(R.string.raise_parking_state));
				if (Util.getData(pData[3],1)==0){
					info_P.setValue(getStr(R.string.raise_parking));
				}else if (Util.getData(pData[3],1)==1){
					info_P.setValue(getStr(R.string.raise_parking_no));
				}
				addToCarInfo(info_P);
				info_light.setTitle(getStr(R.string.hw_chAn_menu_light));
				if (Util.getData(pData[3],2)==0){
					info_light.setValue(getStr(R.string.OFF));
				}else if (Util.getData(pData[3],2)==1){
					info_light.setValue(getStr(R.string.ON));
				}
				addToCarInfo(info_light);
				info_ACC.setTitle("ACC");
				if (Util.getData(pData[3],3)==0){
					info_ACC.setValue(getStr(R.string.OFF));
				}else if (Util.getData(pData[3],3)==1){
					info_ACC.setValue(getStr(R.string.ON));
				}
				addToCarInfo(info_ACC);
				mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
				NotifyUI(mCanbusData,0);
			}
		}
	}

	// 车门数据有变化才刷新
	int old_door_data;

	private void readDoorInfo(byte[] pData) {
//		mDoorView.mFront = Util.getData(pData[2], 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7);
		mDoorView.mRear = Util.getData(pData[2], 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != pData[2])
				mDoorView.RefreshWithoutTimeout();
		}
		old_door_data = pData[2];
	}


	ArrayList<ICarInfoItem> myCarInfoList=new ArrayList<>();

	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}

	private void addToCarInfo(ICarInfoItem iCarInfoItem){
		if (myCarInfoList!=null){
			if (!myCarInfoList.contains(iCarInfoItem)){
				myCarInfoList.add(iCarInfoItem);
			}
		}
	}

	private void readRadarInfo(byte[] pData, int size) {
		if (pData[0] == 0x22) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 3);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 3);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 3);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5], 3);
		}
		if (pData[0] == 0x23) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 3);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 3);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 3);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 3);
		}
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	// 1: 紅2 黃3 。藍2。
	// 2: 紅2 黃3 。藍1。
	// 3 :紅2 黃3 。
	// 4: 紅2 黃2 。
	// 5: 紅2 黃1 。
	// 6: 紅2
	// 7: 紅1
	// 8: 無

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
				if (radarData == 1) {
					level_temp = 7;
				} else if (radarData == 2 || radarData == 3) {
					level_temp = 6;
				} else if (radarData == 4) {
					level_temp = 5;
				} else if (radarData == 5) {
					level_temp = 4;
				} else if (radarData == 6) {
					level_temp = 3;
				} else if (radarData == 7 || radarData == 8) {
					level_temp = 2;
				} else if (radarData == 9 || radarData == 10) {
					level_temp = 1;
				}
				break;
		}

		return level_temp;
	}

	@Override
	public int[][] getMainMenuItemData() {
		if (AutoCanBusType.eCBT_XP_BMW_E90==CanApp.getCanBusType()){
			return MenuE90;
		}else {
			return null;
		}

	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (canActivity == null){
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if(imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadKeyInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		release_type=1;
		if((pData[3] & 0xff) == 1){
			press_type=1;
			handleSWCPress(pData[2] & 0xFF);
		}else if((pData[3] & 0xff) == 0){
			handleSWCRelease(mCurrentSWCKeyCode);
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
		// TODO Auto-generated method stub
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x05:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			default:
				break;
		}
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		iSettingItem.setItemIndex(which);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	@Override
	public void HandleCanbusMessage(Message msg) {

	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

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
		sendTimeInfo();
	}

	Time time = null;
	int old_minute = -1;
	GregorianCalendar ca = null;
	Calendar calendar = Calendar.getInstance();

	private void sendTimeInfo() {
		ContentResolver cv = null;
		String strTimeFormat = null;
		cv = CanApp.GetInstance().getContentResolver();
		strTimeFormat = android.provider.Settings.System.getString(cv,
				android.provider.Settings.System.TIME_12_24);
		int timeFormat = 0;
		if (strTimeFormat != null && strTimeFormat.equals("24")) {
			timeFormat = 0x00;
		} else {
			timeFormat = 1;
		}
		if (time == null) {
			time = new Time();
			ca = new GregorianCalendar();
		}

		time.setToNow();
		byte[] srcCmd = new byte[9];
		for (int index = 0; index < srcCmd.length; index++) {
			srcCmd[index] = 0x00;
		}
		calendar = Calendar.getInstance();
		srcCmd[0] = (byte) 0xC7;
		srcCmd[1] = (byte) 0x05;
		srcCmd[2] =(byte)((time.hour & 0x7F) | timeFormat << 7);
		srcCmd[3]= (byte) time.minute;
		srcCmd[4] = (byte) calendar.get(Calendar.DATE);
		srcCmd[5] = (byte) (calendar.get(Calendar.MONTH) + 1);
		srcCmd[6] = (byte) (calendar.get(Calendar.YEAR) - 2000);
		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd = null;
		time = null;
	}


}
