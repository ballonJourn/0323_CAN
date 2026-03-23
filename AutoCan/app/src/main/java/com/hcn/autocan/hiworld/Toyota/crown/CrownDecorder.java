package com.hcn.autocan.hiworld.Toyota.crown;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.logging.Handler;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.FrontRadarWindow;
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
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.cd.CD_Item;
import com.hcn.autocan.ui.cd.CD_Item_Bar;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.radio.I_Radio_Item;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.radio.RadioItem;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.common.*;

/**
 * 13皇冠 低配 TYP002
 * 售后记录：20200710
 * EQ 音量范围 实车为 0到63 。
 * 目前主机实现方式为：EQ 音量加 只加1 。音量减 只减1 。取消进度条方式。
 *
 * 因为这款车是保留原车主机，所以导航主机音量通过原车主机再输出到4个喇叭发声。
 * 为了考虑方向盘按键能控制原车主机和导航主机，为了确保调节音量不会让两边主机的音量过大或过小出现巨响或者没声音的现象，方向盘的音量按键和旋钮的音量调节统一控制原车原车功放音量。
 * 通过功放音量去调用系统的音量实现音量条显示
 */
public class CrownDecorder extends CanDataBaseDecorder{

	public static final boolean DEBUG = true;
	public static final String TAG = "CrownDecorder";

	private Canbus_Crown mCanbusData;

	private boolean isHandleSwcPress = true;
	private boolean curMute = false;

	private int mCurSource = CanDataBaseDecorder.POWER_OFF;

	private Context mContext;

	private FrontRadarWindow mFrontRadarView = null;

	//空调相关
	private IAir air_obj;
	private IAir air_obj_rear;
	protected CanAirWindowDisp mAirView_rear = null;
	protected CanAirWindowDisp mAirView = null;

	int[][] CrownMenuItemData = {
			{ R.drawable.radio_n, R.string.main_radio},
			{ R.drawable.can_cd, R.string.main_carcd},
			{ R.drawable.can_eq, R.string.main_careq},
			{ R.drawable.can_air, R.string.main_carAir},
			{ R.drawable.can_setting, R.string. main_canset},
	};

	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_rear,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
	};

	int [] VISIBLE_ID= {
			R.id.air_set_air_off_on,
			R.id.air_set_auto,
			R.id.air_set_front,
			R.id.air_set_windIce,
			R.id.air_set_filter,
			R.id.air_set_wind_mode,
			R.id.air_set_dual,
			R.id.air_set_auto_swing,
			R.id.air_set_follower,
			R.id.air_set_ac,
			R.id.air_set_windIce,
			R.id.air_set_rear,
			R.id.air_set_wind_mode_right,
	};

	int[] INVISIBLE_ID_REAR = {
			R.id.air_set_wind_mode_rear,
			R.id.air_set_back_heat_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_cycle_btn_rear,
			R.id.air_set_left_heat_rear,
			R.id.air_set_right_heat_rear,
			R.id.air_set_ac_rear,
			R.id.air_set_auto_rear,
			R.id.air_set_dual_rear
	};

	public CrownDecorder(Context mContext) {
		super(mContext);

		mContext=mContext;
		air_obj = new AIR();
		air_obj.setVisibleID(VISIBLE_ID);
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		air_obj_rear = new AIR();
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);

		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		mCanbusData = (Canbus_Crown) getCanbusData();
		mCanbusData.RefreshType = CanBaseData.CanUINoneType;
		ConnectCanBox(true);
		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
		InitSetting();
		initRadio();
		initCdData();
	}

	ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();
	IMenuItem menuSetting = new MenuItem();
	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();

	ISettingItem item_src = new SettingItem();
	String[][] str_src = {
			{ getStr(R.string.hw_str_off), getStr(R.string.hw_str_am), getStr(R.string.hw_str_fm1), getStr(R.string.hw_str_fm2)
					, getStr(R.string.hw_str_cdc), getStr(R.string.hw_str_navi)  },
			{ "", "", "", "", "", "" } };
	SharedPreferencesUtil mSharedPreferencesUtil = null;
	private void InitSetting() {

		int value = (Integer) mSharedPreferencesUtil.get("hw_src_flag", 0);
		changeSrc(value);
		item_src.setItemDialogStr(str_src);
		item_src.setItemIndex(value);
		item_src.setItemTitle(getStr(R.string.hw_str_src_change));
		item_src.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

		settingList.clear();
		settingList=addToSettingItem(settingList, item_src);

		menuSetting.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
		menuSetting.setSettingItem(settingList);
		allMenu=addToMenu(allMenu, menuSetting);
	}

	RadioData mRadioData;
	private void initRadio() {
		mRadioData=new RadioData();
		mRadioData.setItem_tv_freq(new RadioItem());
		mRadioData.getItem_tv_freq().setVisible(true);

		mRadioData.setItem_tv_type(new RadioItem());
		mRadioData.getItem_tv_type().setVisible(true);
		mRadioData.getItem_tv_type().setTextSize(30);

		mRadioData.setItem_tv_unit(new RadioItem());
		mRadioData.getItem_tv_unit().setVisible(true);
		mRadioData.getItem_tv_unit().setTextSize(30);

		mRadioData.setNum_preset(6);
		ArrayList<I_Radio_Item> list_pre_item=new ArrayList<I_Radio_Item>();
		for(int index =0;index<mRadioData.getNum_preset();index++){
			I_Radio_Item item=new RadioItem();
			item.setVisible(true);
			list_pre_item.add(item);
		}
		mRadioData.setList_preset_item(list_pre_item);

		mRadioData.setItem_status_rds(new RadioItem());
		mRadioData.getItem_status_rds().setVisible(false);

		mRadioData.setItem_status_scan(new RadioItem());
		mRadioData.getItem_status_scan().setVisible(true);

		mRadioData.setItem_status_stereo(new RadioItem());
		mRadioData.getItem_status_stereo().setVisible(true);

		mRadioData.setItem_status_ps(new RadioItem());
		mRadioData.getItem_status_ps().setVisible(false);

		mRadioData.setItem_tv_temp(new RadioItem());
		mRadioData.getItem_tv_temp().setVisible(false);

		mRadioData.setItem_status_as(new RadioItem());
		mRadioData.getItem_status_as().setVisible(false);
	}

	//CD fragment
	private CD_Data mCD_data;
	private void initCdData(){
		mCD_data=new CD_Data();
		mCD_data.setItem_status(new CD_Item());
		mCD_data.getItem_status().setVisible(true);

		mCD_data.setItem_tv_current_time(new CD_Item());
		mCD_data.getItem_tv_current_time().setVisible(true);

		mCD_data.setItem_tv_total_time(new CD_Item());
		mCD_data.getItem_tv_total_time().setVisible(true);

		mCD_data.setItem_other_msg(new CD_Item());
		mCD_data.getItem_other_msg().setVisible(true);

		mCD_data.setItem_tv_id3_index_msg(new CD_Item());
		mCD_data.getItem_tv_id3_index_msg().setVisible(true);

		mCD_data.setItem_progressbar_time(new CD_Item_Bar());
		mCD_data.getItem_progressbar_time().setVisible(true);

		mCD_data.setItem_btn_play(new CD_Item());
		mCD_data.getItem_btn_play().setVisible(true);
		mCD_data.getItem_btn_play().setText("PLAY");

		mCD_data.setItem_btn_pause(new CD_Item());
		mCD_data.getItem_btn_pause().setVisible(true);
		mCD_data.getItem_btn_pause().setText("PAUSE");

		//DISC RAND
		mCD_data.setItem_btn_repeat(new CD_Item());
		mCD_data.getItem_btn_repeat().setVisible(true);
		mCD_data.getItem_btn_repeat().setText("REPEAT OFF");

		//DISC RADOM
		mCD_data.setItem_btn_random(new CD_Item());
		mCD_data.getItem_btn_random().setVisible(true);
		mCD_data.getItem_btn_random().setText("RANDOM OFF");

		//DISC SCAN
		mCD_data.setItem_btn_temp_three(new CD_Item());
		mCD_data.getItem_btn_temp_three().setVisible(true);
		mCD_data.getItem_btn_temp_three().setText("SCAN OFF");

		//TRACK UP
		mCD_data.setItem_btn_temp_one(new CD_Item());
		mCD_data.getItem_btn_temp_one().setVisible(true);
		mCD_data.getItem_btn_temp_one().setText("DISC UP");

		//TRACK UP
		mCD_data.setItem_btn_temp_two(new CD_Item());
		mCD_data.getItem_btn_temp_two().setVisible(true);
		mCD_data.getItem_btn_temp_two().setText("DISC DOWN");

		mCD_data.setItem_btn_seek_up(new CD_Item());
		mCD_data.getItem_btn_seek_up().setVisible(true);
		mCD_data.getItem_btn_seek_up().setText("SEEK UP");

		mCD_data.setItem_btn_seek_down(new CD_Item());
		mCD_data.getItem_btn_seek_down().setVisible(true);
		mCD_data.getItem_btn_seek_down().setText("SEEK DOWN");
	}

	@Override
	public CD_Data getCdData() {
		return mCD_data;
	}

	private String getDiscState(int data){
		switch (data){
			case 0x00:
				return "Reading TOC";
			case 0x01:
				return "Pause";
			case 0x02:
				return "Playing";
			case 0x03:
				return "Fast";
			case 0x04:
				return "User search";
			case 0x05:
				return "Internal search";
			case 0x06:
				return "Stop";
			case 0x07:
				return "Rom read";
			case 0x08:
				return "Rom search";
			case 0x09:
				return "Retrieving";
			case 0x0A:
				return "Disc changing(User)";
			case 0x0B:
				return "Disc changing(Internal)";
			case 0x0C:
				return "Eject";
			default:
				return "";
		}
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		if(AccOn==1) {
			int value = (Integer) mSharedPreferencesUtil.get("hw_src_flag", 0);
			changeSrc(value);
		}
	}
	private void changeSrc(int index) {
		// TODO Auto-generated method stub
		byte[] pData = new byte[4];
		pData[0]=0x02;
		pData[1]=(byte) 0xf3;
		pData[2]=(byte) 0x01;
		pData[3]=(byte)index;
		sendCmdToCan(pData, pData.length);
	}
	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);
		if (iSettingItem.getItemTitle().equals(
				getStr(R.string.hw_str_src_change))) {
			item_src.setItemIndex(which);
			mSharedPreferencesUtil.put("hw_src_flag", which);
			changeSrc(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new Canbus_Crown();
		}
		return mCanbusData;
	}


	@Override
	public void RequestData() {
		// TODO Auto-generated method stub

	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub

		//	CrownMenuItemData[0][0]=0;
//		 if(Utility.getSystemProperty("persist.sys.radiotype", "0").equals("1")){
//			 CrownMenuItemData[1][0]=0;
//	     }
		return CrownMenuItemData;
	}

	/**
	 * 解析数据
	 */
	String tempData = "";
	String tempAirData = "";
	String sourceInfo="";
	String vehiclsInfo="";

	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch (pData[1]) {
			case (byte) 0x81:
				if (vehiclsInfo.equals(ConvertHelper.byte2HexString(pData))) {
					Log.d(TAG, "data is equal");
					return false;
				}
				vehiclsInfo = ConvertHelper.byte2HexString(pData);
				doVehiclsStatus(pData,size);
			    ReadCarInfo(pData,size);

				break;
			case (byte) 0x82:
				if (tempData.equals(ConvertHelper.byte2HexString(pData))) {
					Log.d(TAG, "data is equal");
					return false;
				}
				tempData = ConvertHelper.byte2HexString(pData);
				ReadAirInfo(pData,size);
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case (byte)0x88:
				if (tempAirData.equals(ConvertHelper.byte2HexString(pData))) {
					Log.d(TAG, "data is equal");
					return false;
				}
				if( Util.getData(pData[2],1) == 0){
					return false;
				}
				tempAirData = ConvertHelper.byte2HexString(pData);
				ReadHVACInfo(pData,size);
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case (byte) 0x83:

                //20250320售后不处理0x83数据
//				if (sourceInfo.equals(ConvertHelper.byte2HexString(pData))) {
//					Log.d(TAG, "data is equal");
//					return false;
//				}
//				sourceInfo = ConvertHelper.byte2HexString(pData);
//				doSourceInfo(pData,size);
//				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
//				NotifyUI(mCanbusData, pData[1]);
//				break;
			case (byte) 0x84:
				doCarRadioInfo(pData,size);
				break;
			case (byte) 0x85:
				doCarRadioPresetInfo(pData,size);
				break;
			case (byte) 0x86:
				doCDInfo(pData,size);
				break;
			case (byte) 0x87:
				doEqInfo(pData,size);
				mCanbusData.setRefreshType(CanBaseData.CanEQType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case (byte) 0xf5:
				doversionInfo(pData,size);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case (byte) 0x22:
				readKnobInfo(pData);
				break;
			case (byte) 0x21:
				release_type=2;
				if((pData[3] & 0xff) == 1){
					panelClick(pData[2] & 0xFF);
					press_type=2;
				}else{
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x41:
				readRadarInfo(pData,size);
				break;
			case (byte) 0x1A:
				ReadDoorInfo(pData, size);
				readAngleInfo(pData[8], pData[9]);
				break;
			default:
				break;
		}
		return false;
	}

	private void readRadarInfo(byte[] pData,int size){
		if(Util.getData(pData[12],0) == 0){
			return;
		}
		mRadarVedioView.mRearLeft = getRadarLevel(pData[2],4);
		mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],4);
		mRadarVedioView.mRearMidRight =getRadarLevel(pData[3],4);
		mRadarVedioView.mRearRight =getRadarLevel(pData[5],4);
		mRadarVedioView.mFrontLeft = getRadarLevel(pData[6],4);
		mRadarVedioView.mFrontMidRight = getRadarLevel(pData[7],4);
		mRadarVedioView.mFrontMidLeft =getRadarLevel(pData[7],4);
		mRadarVedioView.mFrontRight =getRadarLevel(pData[9],4);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
		else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}
	}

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

	// 0x22 面板旋钮
	private byte preKnobValue = 0x00;
	private void readKnobInfo(byte[] pData) {
		int currKnobValue = pData[3] - preKnobValue;
		if (pData[2] == 0x01) {
			if (currKnobValue > 0) {
				goToOffset(currKnobValue, OpandoraKeyIndex.KEY_VOL_ADD);
			} else {
				goToOffset(-currKnobValue, OpandoraKeyIndex.KEY_VOL_DEC);
			}
		} else if (pData[2] == 0x02) {
			if (currKnobValue > 0) {
				goToOffset(currKnobValue, OpandoraKeyIndex.KEY_SEEK_DOWN);
			} else {
				goToOffset(-currKnobValue, OpandoraKeyIndex.KEY_SEEK_UP);
			}
		}
		preKnobValue = pData[3];
	}

	private int old_oytdoortemp = 0;
	private void ReadHVACInfo(byte[] pData, int size){
		if( (pData[3]& 0xff) == 0x00 ){
			air_obj_rear.setLeftTemp("--");
		}else if( (pData[3]& 0xff) == 0x01 ){
			air_obj_rear.setLeftTemp("LO");
		}else if( (pData[3]& 0xff) == 0xff ){
			air_obj_rear.setLeftTemp("HI");
		}else {
			air_obj_rear.setLeftTemp( ((pData[3] & 0xff)*1.0f/2) +  getStr(R.string.Centigrade));
		}

		if( (pData[4]& 0xff) == 0x00 ){
			air_obj_rear.setRightTemp("--");
		}else if( (pData[4]& 0xff) == 0x01 ){
			air_obj_rear.setRightTemp("LO");
		}else if( (pData[4]& 0xff) == 0xff ){
			air_obj_rear.setRightTemp("HI");
		}else {
			air_obj_rear.setRightTemp( ((pData[4] & 0xff)*1.0f/2) +  getStr(R.string.Centigrade));
		}

		air_obj_rear.windLevelMax(5);
		air_obj_rear.windLevel(Util.getData(pData[5],0,3));

		air_obj.setWindModeRight(dealWindMode(Util.getData(pData[5],4,7)));
		int outdoortemp = ((pData[6] & 0xFF) - 80);
		if (outdoortemp != old_oytdoortemp) {
			float value = outdoortemp * 1.0f / 2;
			mCanbusData.outdoortemp = value
					+ mServiceContext.getString(R.string.Centigrade);
			old_door_data = outdoortemp;
		}

		if(Util.isPort()){
			if (( air_obj.getPowerFlag()==1
					||air_obj.getWind_level()>=0)
					&&CanApp.air_show) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else{
			if (( air_obj.getPowerFlag()==1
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
				break;
			case 0x20:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x24:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x2F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x30://BT
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
						BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x39:
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x42:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			default:
				break;
		}
	}

	int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size)
	{
		mDoorView.mFront=Util.getData(pData[3],2,2);
		mDoorView.mFrontLeft=Util.getData(pData[3],7,7);
		mDoorView.mFrontRight=Util.getData(pData[3],6,6);
		mDoorView.mRear=Util.getData(pData[3],3,3);
		mDoorView.mRearLeft=Util.getData(pData[3],5,5);
		mDoorView.mRearRight=Util.getData(pData[3],4,4);
		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0 ) {
			mDoorView.HideMsg();
		} else {
			if(old_door_data!=pData[3]) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data=pData[3];
	}
	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 */
	private void readAngleInfo(byte high, byte low) {
		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((high& 0xFF)<<8) + (low & 0xFF));
		if (tmpdata > 0) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 540);
		} else {
			direction = 1;
			eps = (int) ((-tmpdata * 54.0) / 540);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	private void doversionInfo(byte[] pData, int size){
		String isoString = "";
		try {
			isoString = new String(pData, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		isoString = isoString.substring(2, isoString.length());
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
	}


	private void doEqInfo(byte[] pData, int size){

		Log.d(TAG, ""+(byte) (pData[5]&0xff));

		mCanbusData.m_bBal=(byte) (pData[3]&0xff);
		mCanbusData.m_bCurrVol=(byte) (pData[2]&0xff);
		mCanbusData.m_bMid=(byte) (pData[6]&0xff);
		mCanbusData.m_bBass=(byte) (pData[5]&0xff);
		mCanbusData.m_bTre=(byte) (pData[7]&0xff);
		mCanbusData.m_bFad=(byte) (pData[4]&0xff);


		//13代皇冠低配
		// * 因为这款车是保留原车主机，所以导航主机音量通过原车主机再输出到4个喇叭发声。
		// * 为了考虑方向盘按键能控制原车主机和导航主机，为了确保调节音量不会让两边主机的音量过大或过小出现巨响或者没声音的现象，方向盘的音量按键和旋钮的音量调节统一控制原车原车功放音量。
		// * 通过功放音量去调用系统的音量实现音量条显示
		int index = (int) (((pData[2] & 0xff) / 63.0) * 40);

		AudioManager mAudioManager = (AudioManager) mServiceContext.getSystemService(Context.AUDIO_SERVICE);
		mAudioManager.setStreamVolume(AudioManager.STREAM_MUSIC, index, AudioManager.FLAG_SHOW_UI);

		mServiceContext.sendBroadcast(new Intent(ACTION_VOLUMD_CHANGE_AUTO).putExtra(AUTO_KEY_VOLUMD_CHANGE_INDEX, index));


	}

	private int repeat = 0;
	private int scan = 0;
	private int rand = 0;
	public void doCDInfo(byte[] pData,int size){
		StringBuffer other_msg = new StringBuffer();
		other_msg.append("DISC 1 :" + dealCdInfo(Util.getData(pData[3], 0), Util.getData(pData[4], 0)) + '\n');
		other_msg.append("DISC 2 :" + dealCdInfo(Util.getData(pData[3], 1), Util.getData(pData[4], 1)) + '\n');
		other_msg.append("DISC 3 :" + dealCdInfo(Util.getData(pData[3], 2), Util.getData(pData[4], 2) ) + '\n');
		other_msg.append("DISC 4 :" + dealCdInfo(Util.getData(pData[3], 3), Util.getData(pData[4], 3)) + '\n');
		other_msg.append("DISC 5 :" + dealCdInfo(Util.getData(pData[3], 4), Util.getData(pData[4], 4)) + '\n');
		other_msg.append("DISC 6 :" + dealCdInfo(Util.getData(pData[3], 5), Util.getData(pData[4], 5)) + '\n');
		mCD_data.getItem_other_msg().setText(other_msg.toString());
		mCD_data.getItem_tv_current_time().setText(Util.getData(pData[6],0,7)+":"+Util.getData(pData[7],0,7));
		mCD_data.getItem_tv_id3_index_msg().setText( (pData[5] & 0xff) + "");
		mCD_data.getItem_status().setText(getDiscState(Util.get1byteToShort(pData[9])));

		scan = Util.getData(pData[8],7) + Util.getData(pData[8],6) * 2;
		repeat = Util.getData(pData[8],5) + Util.getData(pData[8],4) * 2;
		rand = Util.getData(pData[8],2)*2 + Util.getData(pData[8],3);

		if(repeat == 0){
			mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_n);
			mCD_data.getItem_btn_repeat().setText("REPEAT OFF");
		}else if(repeat == 1){
			mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
			mCD_data.getItem_btn_repeat().setText("REPEAT ON");
		}else {
			mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
			mCD_data.getItem_btn_repeat().setText("DISC REPEAT");
		}

		if(rand == 0){
			mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_n);
			mCD_data.getItem_btn_random().setText("RANDOM OFF");
		}else if(rand == 1){
			mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
			mCD_data.getItem_btn_random().setText("RANDOM ON");
		} else{
			mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
			mCD_data.getItem_btn_random().setText("DISC RANDOM");
		}

		if(scan == 0){
			mCD_data.getItem_btn_temp_three().setBackground(R.drawable.radio_preset_n);
			mCD_data.getItem_btn_temp_three().setText("Scan OFF");
		}else if(scan == 1){
			mCD_data.getItem_btn_temp_three().setBackground(R.drawable.radio_preset_p);
			mCD_data.getItem_btn_temp_three().setText("Scan ON");
		}else {
			mCD_data.getItem_btn_temp_three().setBackground(R.drawable.radio_preset_p);
			mCD_data.getItem_btn_temp_three().setText("DISC SCAN");
		}
		mCanbusData.setRefreshType(CanBaseData.CanCDType);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public void callBackOnCDClick(View v) {
		super.callBackOnCDClick(v);
		byte[] arrCD = new byte[4];
		arrCD[0] = (byte) 0x02;
		arrCD[1] = (byte) 0xF2;
		switch (v.getId()) {
			case R.id.btn_play:
				arrCD[2] = 0x01;
				break;
			case R.id.btn_pause:
				arrCD[2] = 0x02;
				break;
			case R.id.btn_repeat:
				arrCD[2] = 0x03;
				if(repeat == 0){
					arrCD[3] = 0x01;
				}else if(repeat == 1){
					arrCD[3] = 0x02;
				}else {
					arrCD[3] = 0x00;
				}
				break;
			case R.id.btn_temp_three:
				arrCD[2] = 0x04;
				if(scan == 0){
					arrCD[3] = 0x01;
				}else if(scan == 1){
					arrCD[3] = 0x02;
				}else {
					arrCD[3] = 0x00;
				}
				break;
			case R.id.btn_random:
				arrCD[2] = 0x05;
				if(rand == 0){
					arrCD[3] = 0x01;
				}else if(rand == 1){
					arrCD[3] = 0x02;
				}else {
					arrCD[3] = 0x00;
				}
				break;
			case R.id.btn_seek_up:
				arrCD[2] = 0x07;
				arrCD[3] = 0x01;
				break;
			case R.id.btn_seek_down:
				arrCD[2] = 0x07;
				arrCD[3] = 0x00;
				break;
			case R.id.btn_temp_one:
				arrCD[2] = 0x06;
				arrCD[3] = 0x01;
				break;
			case R.id.btn_temp_two:
				arrCD[2] = 0x06;
				arrCD[3] = 0x00;
				break;
		}
		sendCmdToCan(arrCD,arrCD.length);
	}

	private String dealCdInfo(int data,int cdSatus){
		String str_info="";
		switch(data){
			case 0x00:
				return getStr(R.string.no_disc);
			case 0x01:
				if(cdSatus == 0x01){
					return getStr(R.string.rom_disc);
				}else {
					return getStr(R.string.cd_disc);
				}
		}
		return str_info;
	}

	private void doCarRadioPresetInfo(byte[] pData, int size){

		Log.d(TAG, "doCarRadioPresetInfo");
		int preStation = Util.getData(pData[2],0,2);

		switch(pData[2]&0xFF){
			case 0x01:
				mRadioData.getItem_tv_type().setText("AM");
				mRadioData.getItem_tv_unit().setText("KHz");
				break;
			case 0x02:
				mRadioData.getItem_tv_type().setText("FM1");
				mRadioData.getItem_tv_unit().setText("MHz");
				break;
			case 0x03:
				mRadioData.getItem_tv_type().setText("FM2");
				mRadioData.getItem_tv_unit().setText("MHz");
				break;
		}

		if(pData[2] == 1){
			//AM
			writePresetValue(1, (int) (Util.get2byteToInt(pData[4], pData[3])),0);
			writePresetValue(2, (int) (Util.get2byteToInt(pData[6], pData[5])),0);
			writePresetValue(3, (int) (Util.get2byteToInt(pData[8], pData[7])),0);
			writePresetValue(4, (int) (Util.get2byteToInt(pData[10], pData[9])),0);
			writePresetValue(5, (int) (Util.get2byteToInt(pData[12], pData[11])),0);
			writePresetValue(6, (int) (Util.get2byteToInt(pData[14], pData[13])),0);
		}else{
			//FM
			writePresetValue(1, (int) (Util.get2byteToInt(pData[4], pData[3])* 0.1f),1);
			writePresetValue(2, (int) (Util.get2byteToInt(pData[6], pData[5])* 0.1f),1);
			writePresetValue(3, (int) (Util.get2byteToInt(pData[8], pData[7])* 0.1f),1);
			writePresetValue(4, Util.get2byteToInt((byte) (pData[10]* 0.1f), pData[9]),1);
			writePresetValue(5, Util.get2byteToInt((byte) (pData[12]* 0.1f), pData[11]),1);
			writePresetValue(6, Util.get2byteToInt((byte) (pData[14]* 0.1f), pData[13]),1);
		}

		mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
		NotifyUI(mCanbusData,0);

	}

	private int mScanStauts = 0;
	private void doCarRadioInfo(byte[] pData, int size){
		if(pData[2] == 0x02){
			mRadioData.getItem_tv_type().setText("FM1");
			mRadioData.getItem_tv_freq().setText(String.format("%.1f",Util.get2byteToInt(pData[4],pData[3]) * 0.01f) + "");
		} else if(pData[2] == 0x03){
			mRadioData.getItem_tv_type().setText("FM2");
			mRadioData.getItem_tv_freq().setText(String.format("%.1f",Util.get2byteToInt(pData[4],pData[3]) * 0.01f) + "");
		} else if(pData[2] == 0x01){
			mRadioData.getItem_tv_type().setText("AM");
			mRadioData.getItem_tv_freq().setText( Util.get2byteToInt(pData[4],pData[3]) + "");
		} else if(pData[2] == 0x00){
			mRadioData.getItem_tv_type().setText("FM");
			mRadioData.getItem_tv_freq().setText(String.format("%.1f",Util.get2byteToInt(pData[4],pData[3]) * 0.01f) + "");
		}
		for (int i = 0; i < 6; i++) {
			mRadioData.getList_preset_item().get(i).setChecked(false);
			mRadioData.getList_preset_item().get(i).setBackground(R.drawable.radio_preset_n);
		}
		int selectIndex = pData[5];
		if (selectIndex >= 1 && selectIndex <= 6) {
			mRadioData.getList_preset_item().get(selectIndex - 1).setChecked(true);
			mRadioData.getList_preset_item().get(selectIndex - 1).setBackground(
					R.drawable.radio_preset_p);
		}

		if(Util.getData(pData[6],7) == 1){
			mRadioData.getItem_status_as().setBackground(R.drawable.btn_status_as_p);
		}else {
			mRadioData.getItem_status_as().setBackground(R.drawable.btn_status_as_n);
		}

		int st=Util.getData(pData[6],6);
		if(st==1){
			mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_p);
		}else{
			mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_n);
		}

		if((pData[7] & 0xff) == 0x01){
			mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekup_p);
		}else {
			mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekup_n);
		}
		if((pData[7] & 0xff) == 0x02){
			mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekdown_p);
		}else {
			mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekdown_n);
		}
		if((pData[7] & 0xff) == 0x03){
			mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_ps_p);
		}else {
			mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_ps_n);
		}

		if((pData[7] & 0xff) == 0x04){
			mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekup_p);
		}else {
			mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekup_n);
		}
		if((pData[7] & 0xff) == 0x05){
			mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekdown_p);
		}else {
			mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekdown_n);
		}

		if((pData[7] & 0xff) == 0x06){
			mScanStauts = 1;
			mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_p);
		}else {
			mScanStauts = 0;
			mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_n);
		}

		mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
		NotifyUI(mCanbusData,0);

	}

	android.os.Handler handler=new android.os.Handler(){
		@Override
		public void handleMessage(Message msg) {
			super.handleMessage(msg);
			if(msg.what==100){
				CanActivity mActivity = (CanActivity) CanApp.GetInstance().getActivity();
				mActivity.switchFragment(CanCDFragment.class.getName());
			}
		}
	};


	int old_src=-1;
	private void doSourceInfo(byte[] pData, int size){

		if(Util.getData(pData[2], 7)==1){

			mCanbusData.carSource=Util.getData(pData[2], 0, 3);
			if(mCanbusData.carSource==old_src) {
				return;
			}
			old_src=mCanbusData.carSource;
			Log.d(TAG, "carSource"+mCanbusData.carSource);
			switch (mCanbusData.carSource) {
				case 0:
					if(mServiceContext!=null) {
						mSharedPreferencesUtil.put("hw_src_flag", 2);
						changeSrc(2);
						Util.goToFragment(mServiceContext,
								CanRadioFragment.class.getName());
						//PerformSWCKey(K_BAND);
					}
					break;
				case 1:
//				CanActivity mActivity = (CanActivity) CanApp.GetInstance().getActivity();
//				if (mActivity != null && CanApp.mCurActivityStat != CanApp.stat_onDestroy) {
//					handler.sendEmptyMessage(100);
//				}else{
					Intent it = null;
					ComponentName cn = null;
					it = new Intent(Intent.ACTION_MAIN);
					it.addCategory(Intent.CATEGORY_LAUNCHER);
					it.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_NEW_TASK);
					it.putExtra("ToFragment",CanCDFragment.class.getName());
					cn = new ComponentName("com.hcn.autocan",
							"com.hcn.autocan.activity.CanActivity");
					it.setComponent(cn);
					mServiceContext.startActivity(it);
					//}

					break;
				case 2:
					mSharedPreferencesUtil.put("hw_src_flag", 5);
					changeSrc(5);
					PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
					//PerformSWCKey(OpandoraKeyIndex.KEY_NAV);
					break;
				case 3:
					PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
					break;
				case 4:
					if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
							|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					} else {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}

					PerformSWCKey(mCurrentSWCKeyCode);
					break;
				default:
					break;
			}


			if(mCanbusData.vol!=Util.getData(pData[3], 0, 6)){
				SendMsgToMcu(Util.getData(pData[3], 0, 6));
				mCanbusData.vol=Util.getData(pData[3], 0, 6);
			}

		}

	}


	private final String ACTION_VOLUMD_CHANGE_AUTO = "android.intent.action.VolumdChangeAuto";
	private final String AUTO_KEY_VOLUMD_CHANGE_INDEX = "autokey.VolumdChangeIndex";

	private void SendMsgToMcu(int index) {

		Log.d(TAG, "SendMsgToMcu"+index);
		AudioManager mAudioManager = (AudioManager) mServiceContext.getSystemService(Context.AUDIO_SERVICE);
		mAudioManager.setStreamVolume(AudioManager.STREAM_MUSIC,index,0);

		mServiceContext.sendBroadcast(new Intent(ACTION_VOLUMD_CHANGE_AUTO).putExtra(AUTO_KEY_VOLUMD_CHANGE_INDEX, index));
		/*
		if (null == mSettingManager) {
			mSettingManager = (ISettingManager) SettingManager
					.getInstance();

			if (null != mSettingManager) {
				mSettingManager.init(mContext);
			}

		}

        try {
        	mSettingManager.setMcuVol(index);
		} catch (Exception e) {
			e.printStackTrace();
		}*/

	}

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.airPower(Util.getData(pData[2], 6));

		if(Util.getData(pData[2],4,5)==2){
			air_obj.cycleMode(1);
		}else if(Util.getData(pData[2],4,5)==1){
			air_obj.cycleMode(2);
		}

		if( Util.getData(pData[6],5) == 1){
			air_obj.cycleMode(3);
		}

		air_obj.autoMode(Util.getData(pData[2], 3));
		air_obj.dual(Util.getData(pData[2], 2));
		air_obj.setAutoSwing(Util.getData(pData[2], 1));
		air_obj.AC(Util.getData(pData[6], 2));
		air_obj.setFilter(Util.getData(pData[2], 0));
		air_obj.setWindIce(Util.getData(pData[6],4));
		air_obj.setFollower(Util.getData(pData[6],0));
		air_obj.frontDisFog(Util.getData(pData[6],1));
		air_obj.rearDisFog(Util.getData(pData[6],3));

		if ((pData[3]&0xFF) == 0x00) {
			air_obj.setLeftTemp("_._");
		}else if ((pData[3]&0xFF) == 0x01) {
			air_obj.setLeftTemp("LO");
		} else if ((pData[3]&0xFF) == 0xFF) {
			air_obj.setLeftTemp("HI");
		} else {
			//售后修改，协议没标注温度除以2
			air_obj.setLeftTemp((pData[3] & 0xFF)/ 2.0f + "℃");
		}

		if ((pData[4]&0xFF) == 0x00) {
			air_obj.setRightTemp("_._");
		}else if ((pData[4]&0xFF) == 0x01) {
			air_obj.setRightTemp("LO");
		} else if ((pData[4]&0xFF) == 0xFF) {
			air_obj.setRightTemp("HI");
		} else {
			//售后修改，协议没标注温度除以2
			air_obj.setRightTemp((pData[4] & 0xFF)/ 2.0f + "℃");
		}

		air_obj.rearDisFog(Util.getData(pData[6], 3));
		air_obj.maxFront(Util.getData(pData[6], 1));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[5], 0,3));
		air_obj.windMode(dealWindMode(Util.getData(pData[5], 4,7)));
		if(Util.isPort()){
			if (( air_obj.getPowerFlag()==1
					||air_obj.getWind_level()>=0)
					&&CanApp.air_show) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else{
			if (( air_obj.getPowerFlag()==1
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

	/**
	 * @param data
	 * @return
	 */
	private int dealWindMode(int data) {
		switch (data) {
			case 0x01:
				return MyContants.WM_PARALLEL;
			case 0x02:
				return MyContants.WM_DOWN;
			case 0x03:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x04:
				return MyContants.WM_UP_DOWN;

		}
		return 0;
	}
	private int press_type=-1;
	private int release_type=-1;

	private void ReadCarInfo(byte[] pData, int size) {
		//方控
		release_type=1;
		if((pData[6] & 0xff) != 0){
			press_type=1;
			handleSWCPress(pData[6] & 0xFF);
		}else{
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}
	private void doVehiclsStatus(byte[] pData, int size){

		if(Util.getData(pData[3],7)==1){
			mCanbusData.speed=pData[4]&0xff;
		}

		if(Util.getData(pData[3],6)==1){
			readIllBright(pData[5]&0xff);
		}

		if(Util.getData(pData[3],4)==1){
			//ReadAngleInfo(pData,size);
		}

//		if(pData[6]==0x20){
//
//			dealAirSet();
//		}
	}

	@Override
	public void dealAirSet() {
		{
			if (isAppTopRunning("com.hcn.autocan") && !mAirView.mCanShowAirWindow) {
				CanApp.GetInstance().getActivity().finish();
			} else {
				Util.goToFragment(mServiceContext,
						Fragment_AirSetMondeo.class.getName());
			}
		}
	}

	private void ReadAngleInfo(byte[] pData, int size) {

		int eps = 0;
		int direction;
		int data=Util.getData(pData[7], 0, 6);
		if (Util.getData(pData[7], 7) > 0) {
			direction = -1;
			eps = (int) (data * 54.0) / 0x7f;
		} else {
			direction = 1;
			eps = (int) ((data * 54.0) / 0x7f);
		}

		//direction -1 右转   1左转
		//eps  -54~54


		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}


	private void readIllBright(int brightness) {
		Log.d(TAG, "readIllBright"+brightness);
		if (brightness >= 0 && brightness < 100) {
			handleCanIlluminPWM(brightness);
		}
	}

	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg0) {
		// TODO Auto-generated method stub
		/*
		if(DEBUG)
			Log.d(TAG, "ModeChangCallBack");
		if (mCurSource != arg0) {
			mCurSource = arg0;
		}
		SendData(canBusSource, arg0, 0);*/
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		// TODO Auto-generated method stub
		byte[] candata = new byte[15];
		int len = 0;
		switch (wParam) {
			case canBusSource:
				if (lParamH != AppMode.MUSIC && lParamH != AppMode.VIDEO) {
					MediaInfo.Clear();
				}
				if (lParamH == AppMode.BACKCAR) {
					break;
				} else if (lParamH == AppMode.TUNER) {
					RadioInfo();
					break;
				}
				Log.d(TAG, "SendData");
				SendSource();
				break;
			default:
				break;
		}

		return false;
	}

	private int SendSource() {
		if(DEBUG) {
			Log.d(TAG, "SendSource");
		}
		byte[] pData = new byte[4];
		pData[0]=0x02;
		pData[1]=(byte) 0xf3;
		pData[2]=(byte) 0x01;
		switch (mCurSource) {
			case AppMode.NAVI:
				pData[2] = 0x05;
				break;
			case AppMode.AUX:
				pData[2] = 0x04;
				break;
			case AppMode.FRONT_AUX:
				pData[2] = 0x04;
				break;
			default:
				break;
		}
		sendCmdToCan(pData, pData.length);
		return 0;
	}
	@Override
	public void handleSWCPress(int keycode) {
		if (mCurrentSWCKeyCode != 0
				|| mbSWCLongPress == true ) {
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
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x09://下一曲，菜单右
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x08://上一曲，菜单左
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x20:
				dealAirSet();
				break;
			default:
				mCurrentSWCKeyCode = 0;
				break;
		}
	}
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
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub

	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
							 int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
							 String mTitle, String mAlbum, String mArtist, String mDisplayname,
							 int mHour, int mMinute, int mSecond) {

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
		if(canActivity == null ){
			return;
		}
		if (imageID == R.drawable.radio_n) {
			changeSrc(2);
			mSharedPreferencesUtil.put("hw_src_flag", 2);
			((CanActivity) canActivity)
					.switchFragment(CanRadioFragment.class.getName());
		} else if (imageID == R.drawable.can_cd) {
			((CanActivity) canActivity)
					.switchFragment(CanCDFragment.class.getName());
		}else if (imageID == R.drawable.can_eq) {
			((CanActivity) canActivity)
					.switchFragment(EQFragment.class.getName());
		}else if (imageID == R.drawable.can_air) {
			((CanActivity) canActivity)
					.switchFragment(Fragment_AirSetMondeo.class.getName());
		}else if (imageID == R.drawable.can_setting) {
			((CanActivity) canActivity)
					.switchFragment(HW_SettingFragmet.class
							.getName());
		}
	}

	private I_Radio_Item item_temp = null;
	private void writePresetValue(int position, int value, int type) {
		item_temp = mRadioData.getList_preset_item().get(position - 1);
		if (type == 0) {
			item_temp.setText(value  + "");
		} else {
			float sum = value * 0.1f;
			item_temp.setText(String.format("%.1f",sum) + "");
		}
	}

	@Override
	public RadioData getRadioData() {
		return mRadioData;
	}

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

	private int preKeyPara = -1;
	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte[] cmdByte = new byte[4];
		cmdByte[0] = (byte) 0x02;
		cmdByte[1] = (byte) 0xE0;


		switch (v.getId()) {
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x01;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x02;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_right_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x03;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_right_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x04;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x05;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x06;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x07;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x08;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x09;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_filter:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x0A;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x0B;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_dual:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x0C;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x0D;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x0E;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_auto_swing:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x0F;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_follower:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x10;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x11;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_windIce:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x12;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_left_t_add_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x13;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_left_t_dec_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x14;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_right_t_add_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x15;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_right_t_dec_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x16;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_fan_add_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x17;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_fan_dec_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x18;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_air_off_on_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x19;
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_wind_mode_right:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x1A;
					cmdByte[3] = 0x00;
				}
				break;
		}
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}
		return super.callBackOnTouch(v, event);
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
	public IAir getAirBean_rear(){
		if (air_obj_rear == null) {
			air_obj_rear = new AIR();
		}
		return air_obj_rear;
	}

	private Time time = null;
	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		time = new Time();
		time.setToNow();
		if (time.second % 5 == 0) {
			sendCarType();
		}
	}

	private void sendCarType(){
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_CROWN) {
			sendStringCmd("02240131");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_04LS_H) {
			sendStringCmd("02240431");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_06IS_H) {
			sendStringCmd("02240631");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_06IS_L) {
			sendStringCmd("02240731");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_06LS_H) {
			sendStringCmd("02240831");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_06LS_L) {
			sendStringCmd("02240931");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_06GS_H) {
			sendStringCmd("02240A31");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_06GS_L) {
			sendStringCmd("02240B31");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_02LC100) {
			sendStringCmd("02240C31");
		} else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_Lexus_NX_High) {
			sendStringCmd("02240D31");
		} else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_Lexus_NX_Low||CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_Lexus_NX200) {
			sendStringCmd("02240E31");
		}
	}

	@Override
	public void callBackOnRadioClick(View v) {
		super.callBackOnRadioClick(v);
		byte[] data = new byte[4];
		data[0] = (byte) 0x02;
		data[1] = (byte)0xF1;
		data[2] = 0x00;
		data[3] = 0x00;
		switch (v.getId()){
			case R.id.btn_pre_set_1:
				data[2] = 0x08;
				data[3] = 0x01;
				break;
			case R.id.btn_pre_set_2:
				data[2] = 0x08;
				data[3] = 0x02;
				break;
			case R.id.btn_pre_set_3:
				data[2] = 0x08;
				data[3] = 0x03;
				break;
			case R.id.btn_pre_set_4:
				data[2] = 0x08;
				data[3] = 0x04;
				break;
			case R.id.btn_pre_set_5:
				data[2] = 0x08;
				data[3] = 0x05;
				break;
			case R.id.btn_pre_set_6:
				data[2] = 0x08;
				data[3] = 0x06;
				break;
			case R.id.tv_type:
				if( mRadioData.getItem_tv_type().getText().equals("AM") ){
					data[2] = 0x03;
					data[3] = 0x01;
				}else if( mRadioData.getItem_tv_type().getText().equals("FM1")){
					data[2] = 0x03;
					data[3] = 0x02;
				}else {
					data[2] = 0x03;
					data[3] = 0x00;
				}
				break;
			case R.id.btn_loc:
				data[2] = 0x02;
				data[3] = 0x01;
				break;
			case R.id.btn_save:
				data[2] = 0x04;
				data[3] = 0x01;
				break;
			case R.id.btn_radio_seek_up:
				data[2] = 0x01;
				data[3] = 0x01;
				break;
			case R.id.btn_radio_seek_down:
				data[2] = 0x01;
				data[3] = 0x00;
				break;
			case R.id.btn_scan:
				if(mScanStauts == 0){
					data[2] = 0x05;
					data[3] = 0x01;
				}else {
					data[2] = 0x05;
					data[3] = 0x00;
				}
				break;
		}
		sendCmdToCan(data, data.length);
	}

	@Override
	public void callBackOnRadioLongClick(View v) {
		super.callBackOnRadioLongClick(v);
		byte[] data = new byte[4];
		data[0] = (byte) 0x02;
		data[1] = (byte)0xF1;
		data[2] = 0x00;
		data[3] = 0x00;
		switch (v.getId()){
			case R.id.btn_pre_set_1:
				data[2] = 0x04;
				data[3] = 0x01;
				break;
			case R.id.btn_pre_set_2:
				data[2] = 0x04;
				data[3] = 0x02;
				break;
			case R.id.btn_pre_set_3:
				data[2] = 0x04;
				data[3] = 0x03;
				break;
			case R.id.btn_pre_set_4:
				data[2] = 0x04;
				data[3] = 0x04;
				break;
			case R.id.btn_pre_set_5:
				data[2] = 0x04;
				data[3] = 0x05;
				break;
			case R.id.btn_pre_set_6:
				data[2] = 0x04;
				data[3] = 0x06;
				break;
			case R.id.btn_scan:
				if(mScanStauts == 0){
					data[2] = 0x06;
					data[3] = 0x01;
				}else {
					data[2] = 0x06;
					data[3] = 0x00;
				}
				break;
			case R.id.btn_save:
				data[2] = 0x07;
				data[3] = 0x01;
				break;
		}
		sendCmdToCan(data, data.length);
	}
}
