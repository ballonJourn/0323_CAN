package com.hcn.autocan.wangyong.all;

import static android.carsource.McuConstant.K_BACK;
import static android.carsource.McuConstant.K_DOWN;
import static android.carsource.McuConstant.K_ENTER;
import static android.carsource.McuConstant.K_LEFT;
import static android.carsource.McuConstant.K_RIGHT;
import static android.carsource.McuConstant.K_UP;
import static com.hcn.common.OpandoraKeyIndex.KEY_UICC_AUX;
import static com.hcn.common.OpandoraKeyIndex.KEY_UICC_HOME;

import android.Configures.HConfig;
import android.content.Context;
import android.os.Message;
import android.provider.Settings;
import android.sourceservice.ExtAudioMuxer;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.Nissan.HW_INFINITI_CD_Fragment;
import com.hcn.autocan.hiworld.Toyota.crown.CDFragment;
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
import com.hcn.autocan.raise.VW_MQB.Decoder_Raise_VW_MQB;
import com.hcn.autocan.raise.jeep.CD_Raise_JeepFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.cd.CD_Item;
import com.hcn.autocan.ui.cd.CD_Item_Bar;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.radio.I_Radio_Item;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.radio.RadioItem;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

/**
 * @author:yuhaifeng
 * @Time:2023/08/01
 * @Describe:WY A20 串口通信协议 (V1.13)
 */
public class WY_AllDataDecorder extends CanDataBaseDecorder {

	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;
	private CanBaseData mCanbusData;
	SharedPreferencesUtil mSharedPreferencesUtil = null;
	private UIEQDataInfo eqDataInfo = null;
	int[][] Menu = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_panorama, R.string.str_cehara_car_interface },
	};

	int[][] MenuAll = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_info, R.string.main_carinfo},
	};

	int[][] MenuOld = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_eq, R.string. main_careq},
			{R.drawable.can_radio, R.string.main_radio},
			{R.drawable.can_cd, R.string.main_carcd},
	};

	public WY_AllDataDecorder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		mCanbusData = getCanbusData();
		air_obj = new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_WY_BENZ_A4_Q5){
			air_obj.setDualZoneWindFlag(1);
		}
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		mRadarView = new CanRadarWindow(R.layout.radar_layout);

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						sendCoordinate(1,event.getX(),event.getY());
						break;
					case MotionEvent.ACTION_MOVE:
						break;
					case MotionEvent.ACTION_UP:
						sendCoordinate(0,event.getX(),event.getY());
						break;
				}
			}
		});
		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
//		/** 禅道需求号：13038*/
//		Settings.System.putInt(CanApp.GetInstance().getContentResolver(),  HConfig.aux_audio_status, -1);
		initSetting();
		initRadio();
		initEQ();
		initCdData();
	}

	//发送坐标给盒子
	private void sendCoordinate(int type,float PointX, float PointY){
		byte[] data = new byte[15];
		data[0] = 0x0C;
		data[1] = (byte)0xB0;
		int screenX = Util.getResolutionX();
		int screenY = Util.getResolutionY();
		data[2] = (byte) (screenX / 256);
		data[3] = (byte) (screenX % 256);
		data[4] = (byte) (screenY / 256);
		data[5] = (byte) (screenY % 256);
		data[6] = (byte) type;
		data[7] = (byte) (PointX / 256);
		data[8] = (byte) (PointX % 256);
		data[9] = (byte) (PointY / 256);
		data[10] = (byte) (PointY % 256);
		sendCmdToCan(data,data.length);
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		sendStringCmd("019012");
		sendStringCmd("019016");
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_WY_BENZ_A4_Q5){
			sendStringCmd("019024");
		}else {
			sendStringCmd("019025");
		}
		sendStringCmd("019030");
		int PX = (Integer) mSharedPreferencesUtil.get("WY_PX",0);
		byte[] data = new byte[3];
		data[0] = 0x01;
		data[1] = (byte) 0x87;
		data[2] = (byte) PX;
		sendCmdToCan(data,data.length);

	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		if (AccOn == 1 ){//acc上电
			int PX = (Integer) mSharedPreferencesUtil.get("WY_PX",0);
			byte[] data = new byte[3];
			data[0] = 0x01;
			data[1] = (byte) 0x87;
			data[2] = (byte) PX;
			sendCmdToCan(data,data.length);
		}
	}

	@Override
	public int[][] getMainMenuItemData() {
		if (AutoCanBusType.eCBT_WY_BENZ_A4_Q5 == CanApp.getCanBusType()){
			return Menu;
		}else if (AutoCanBusType.eCBT_WY_LEXUS_Old == CanApp.getCanBusType()){
			return MenuOld;
		} else {
			return MenuAll;
		}
	}


	private byte[] airAudiArr = null;

	private byte[] array0x61 = null;
	private byte[] array0x62 = null;
	private byte[] airArr = null;

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		byte bType = pData[1];
		switch (bType) {
			case 0x12:
				readDoorInfo(pData,size);
				readOutTemp(pData,size);
				 readCarMsg(pData,size);
				break;
			case 0x16:
				readCarMsg(pData,size);
				break;
			case 0x22:
				//原车界面（在AUX界面时）屏蔽方控
				if ((pData[2] & 0xFF) == 0x20 || !Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase().contains("com.auto.hcamera.videoinactivity")) {
					readCarInfo(pData,size);
				}
				break;
			case 0x24:
				if (!Util.checkDiff(pData, airAudiArr, pData[1], 2)) {
					return false;
				}
				readAudiAirInfo(pData, size);
				airAudiArr = pData;
				break;
			case 0x25:
				if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
					return false;
				}
				readAirInfo(pData,size);
				airArr = pData;
				break;
			case 0x30:
				readVersionInfo(pData,size);
				break;
			case 0x47:
			case 0x54:
				readSettingInfo(pData,size);
				break;
			case 0x61:
				readRadarInfo(pData,size);
				readAngleInfo(pData,size);
				onWangYongBBAReverseCar(pData);
				break;
			case 0x62:
				if (!Util.checkDiff(pData, array0x62, pData[1], 2)) {
					return false;
				}
				readAuxType(pData);
				array0x62 = pData;
				break;
			case 0x52:
				readDisplay(pData,size);
			default:
				break;
		}
		return false;
	}

	private void readDisplay(byte[] pData,int size){
		if (Util.getData(pData[2],4,7)==0x01){
			readRadioInfo(pData,size);
		}else if (Util.getData(pData[2],4,7)==0x02){
			readCDInfo(pData,size);
		}
		if (Util.getData(pData[2],0,3)==0x03){
			readEQInfo(pData,size);
		}else if (Util.getData(pData[2],0,3)==0x01){
			eqDataInfo.m_bCurrVol=pData[10];
			mCanbusData.setRefreshType(CanBaseData.CanEQType);
			NotifyUI(mCanbusData, 0);
		}
	}

	private void readEQInfo(byte[] pData, int size){
		Log.d("mmm",pData[11]+","+pData[12]+","+pData[13]+","+pData[14]+","+pData[15]);
		if (pData[10]==0x01){
			eqDataInfo.m_bBass= (byte) (pData[11]-11);
		}else if (pData[10]==0x02){
			eqDataInfo.m_bMid = (byte) (pData[12]-11);
		}else if (pData[10]==0x03){
			eqDataInfo.m_bTre = (byte) (pData[13]-11);
		}else if (pData[10]==0x04){
			eqDataInfo.m_bFad =pData[14];
		}else if (pData[10]==0x05){
			eqDataInfo.m_bBal = pData[15];
		}else if (pData[10]==0x06){
			eqDataInfo.m_bAsl=pData[16];
		}
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, 0);
	}

	private void readRadioInfo(byte[] pData, int size) {
		float Frequency=0;
		if (pData[3]==0x01){
			mRadioData.getItem_tv_type().setText("FM1");
			Frequency = (float) (Util.get2byteToInt(pData[11], pData[12])/ 100.0f);
			mRadioData.getItem_tv_freq().setText(Frequency+"");
			mRadioData.getItem_tv_unit().setText("MHz");
		}else if (pData[3]==0x02){
			mRadioData.getItem_tv_type().setText("FM2");
			Frequency = (float) (Util.get2byteToInt(pData[11], pData[12])/ 100.0f);
			mRadioData.getItem_tv_freq().setText(Frequency+"");
			mRadioData.getItem_tv_unit().setText("MHz");
		}else if (pData[3]==0x10){
			mRadioData.getItem_tv_type().setText("AM");
			Frequency = (int) (Util.get2byteToInt(pData[11], pData[12]));
			mRadioData.getItem_tv_freq().setText(Integer.toString((int) Frequency));
			mRadioData.getItem_tv_unit().setText("KHz");
		}
		mRadioData.setNum_preset(pData[10]);
		ArrayList<I_Radio_Item> list_pre_item = new ArrayList<I_Radio_Item>();
		for (int index = 0; index < mRadioData.getNum_preset(); index++) {
			I_Radio_Item item = new RadioItem();
			if (mRadioData.getItem_tv_type().getText().equals("AM")){
				item.setText(Integer.toString((int) Frequency));
			}else {
				item.setText((Frequency)+"");
			}
			item.setVisible(true);
			list_pre_item.add(item);
		}
		mRadioData.setList_preset_item(list_pre_item);

		mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public RadioData getRadioData() {
		return mRadioData;
	}

	RadioData mRadioData;

	private void initRadio() {
		mRadioData = new RadioData();
		mRadioData.setItem_tv_freq(new RadioItem());
		mRadioData.getItem_tv_freq().setVisible(true);

		mRadioData.setItem_tv_type(new RadioItem());
		mRadioData.getItem_tv_type().setVisible(true);
		mRadioData.getItem_tv_type().setTextSize(30);

		mRadioData.setItem_tv_unit(new RadioItem());
		mRadioData.getItem_tv_unit().setVisible(true);
		mRadioData.getItem_tv_unit().setTextSize(30);

		mRadioData.setNum_preset(6);
		ArrayList<I_Radio_Item> list_pre_item = new ArrayList<I_Radio_Item>();
		for (int index = 0; index < mRadioData.getNum_preset(); index++) {
			I_Radio_Item item = new RadioItem();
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
	}
	public void initEQ(){
		eqDataInfo = new UIEQDataInfo();
		eqDataInfo.m_bHaveSurroundSound = false;
		eqDataInfo.m_bHaveReset = false;
		eqDataInfo.m_bMaxCurrVol = 64;
		eqDataInfo.m_bMaxTre = 10;
		eqDataInfo.m_bMaxMid = 10;
		eqDataInfo.m_bMaxBass = 10;
		eqDataInfo.m_bMaxBalance = 19;//前后，左右
		eqDataInfo.m_bMedCurrVol = 15;
	}
	@Override
	public Object getPageDataInfo() {
		// TODO Auto-generated method stub
		if(eqDataInfo == null) {
			eqDataInfo = new UIEQDataInfo();
		}
		return eqDataInfo;
	}
	//原车CD相关
	private CD_Data mCD_data;
	@Override
	public CD_Data getCdData() {
		return mCD_data;
	}

	public void readCDInfo(byte[] pData,int size){
		mCD_data.getItem_status().setText("disc"+pData[10]);
		mCD_data.getItem_tv_id3_index_msg().setText(Integer.toString(pData[12]));
		mCD_data.getItem_tv_current_time().setText(Integer.toString(pData[14]) +":" +Integer.toString(pData[15]));
		mCanbusData.setRefreshType(CanBaseData.CanCDType);
		NotifyUI(mCanbusData, 0);
	}

	private void initCdData(){
		mCD_data=new CD_Data();
		mCD_data.setItem_status(new CD_Item());
		mCD_data.getItem_status().setVisible(true);

		mCD_data.setItem_tv_current_time(new CD_Item());
		mCD_data.getItem_tv_current_time().setVisible(true);

		mCD_data.setItem_tv_total_time(new CD_Item());
		mCD_data.getItem_tv_total_time().setVisible(false);

		mCD_data.setItem_progressbar_time(new CD_Item_Bar());
		mCD_data.getItem_progressbar_time().setVisible(true);

		mCD_data.setItem_other_msg(new CD_Item());
		mCD_data.getItem_other_msg().setVisible(true);

		mCD_data.setItem_tv_id3_index_msg(new CD_Item());
		mCD_data.getItem_tv_id3_index_msg().setVisible(true);
	}


	private void readAuxType(byte[] pData) {
		if (Util.getData(pData[2],0,7) == 1){
			handleRightVideo(true);
		}else {
			handleRightVideo(false);
		}
	}

	private void readSettingInfo(byte[] pData,int size){
		if((pData[1] & 0xff) == 0x54) {
			itemEmergencyPark.setItemIndex(pData[3] & 0xff);
			itemLaneDepartureWarning.setItemIndex(pData[4] & 0xff);
			itemBodySystem.setItemIndex(pData[6] & 0xff);
			itemPowerCyc.setShowValue((pData[5] & 0xff) + "");
		}else if((pData[1] & 0xff) == 0x47){
			itemCarResolution.setItemIndex( pData[2] & 0xff);
			mSharedPreferencesUtil.put("WY_PX", pData[2] & 0xff);
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();

	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	ISettingItem itemEmergencyPark = new SettingItem();
	ISettingItem itemLaneDepartureWarning = new SettingItem();
	ISettingItem itemPowerCyc = new SettingItem();
	ISettingItem itemBodySystem = new SettingItem();
	ISettingItem itemCarResolution = new SettingItem();
	ISettingItem itemActivadAux = new SettingItem();

	ISettingItem itemSwitchAuxIN = new SettingItem();

	ISettingItem itemRadarWindow = new SettingItem();

	private int nEmergencyParkValue = 0;
	private int nLaneWarningValue = 0;
	private int nPowerCycValue = 0;
	private int nBodySystemValue = 0;
	private void initSetting(){

		itemEmergencyPark.setItemTitle(getStr(R.string.wy_emergency_braking_system));
		String[][] strEmergencyPark = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"", ""}};
		itemEmergencyPark.setItemDialogStr(strEmergencyPark);

		itemLaneDepartureWarning.setItemTitle(getStr(R.string.wy_lane_departure_system));
		String[][] strLaneDeparture = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"", ""}};
		itemLaneDepartureWarning.setItemDialogStr(strLaneDeparture);

		itemPowerCyc.setItemTitle(getStr(R.string.str_energy_recovery));
		itemPowerCyc.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemPowerCyc.setShowValue("50");

		itemBodySystem.setItemTitle(getStr(R.string.wy_electronic_stabilization_system));
		String[][] strBodySystem = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"", ""}};
		itemBodySystem.setItemDialogStr(strBodySystem);

		itemCarResolution.setItemTitle(getStr(R.string.wy_original_car_resolution));
		String[][] strCarResolution = {
				{"1","2","3","4","5","6","7","8",
						"9","10","11","12","13","14","15","16"},
				{"018700", "018701","018702","018703","018704","018705","018706",
						"018707", "018708","018709","01870A","01870B","01870C","01870D",
						"01870E", "01870F",}};
		itemCarResolution.setItemDialogStr(strCarResolution);
		int PX = (Integer) mSharedPreferencesUtil.get("WY_PX",0);
		itemCarResolution.setItemIndex(PX);

		itemActivadAux.setItemTitle(getStr(R.string.activad) + " AUX");
		String[][] strActivadAux = {
				{getStr(R.string.activad),},
				{"018901", }};
		itemActivadAux.setItemDialogStr(strActivadAux);

		itemSwitchAuxIN.setItemTitle(getStr(R.string.switch_auxin));
		String[][] strItemSwitchAuxIN = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"", ""}};
		itemSwitchAuxIN.setItemDialogStr(strItemSwitchAuxIN);
		int aux_audio_status=Settings.System.getInt(CanApp.GetInstance().getContentResolver(),  HConfig.aux_audio_status, ExtAudioMuxer.ExtAudioAvailable ? 1 : 0);
		/** 禅道需求号：13038*/
		int AUXIN = (Integer) mSharedPreferencesUtil.get("WY_AUXIN",0);
		if (AUXIN == 0){
			itemSwitchAuxIN.setItemIndex(0);
			//设置为-1,不当成源 ModeChangCallBack 可能会失效
			Settings.System.putInt(CanApp.GetInstance().getContentResolver(),  HConfig.aux_audio_status, -1);
		}else {
			itemSwitchAuxIN.setItemIndex(1);
			Settings.System.putInt(CanApp.GetInstance().getContentResolver(),  HConfig.aux_audio_status, ExtAudioMuxer.ExtAudioAvailable ? 1 : 0);
		}

		itemRadarWindow.setItemTitle(getStr(R.string.ParkAssistSwitch));
		String[][] strRadarWindow = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"", ""}};
		itemRadarWindow.setItemDialogStr(strRadarWindow);
		int radarWindow = (Integer) mSharedPreferencesUtil.get("WY_RADARWINDOW",0);
		itemRadarWindow.setItemIndex(radarWindow);




		settingList.clear();
		settingList = addToSettingItem(settingList, itemEmergencyPark);
		settingList = addToSettingItem(settingList, itemLaneDepartureWarning);
		settingList = addToSettingItem(settingList, itemPowerCyc);
		settingList = addToSettingItem(settingList, itemBodySystem);
		settingList = addToSettingItem(settingList, itemCarResolution);
		settingList = addToSettingItem(settingList, itemActivadAux);
		settingList = addToSettingItem(settingList, itemSwitchAuxIN);
		settingList = addToSettingItem(settingList, itemRadarWindow);


		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.wy_emergency_braking_system))){
			nEmergencyParkValue = which;
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.wy_lane_departure_system))){
			nLaneWarningValue = which;
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.wy_electronic_stabilization_system))){
			nBodySystemValue = which;
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.switch_auxin))){
			if (which == 0){
				Settings.System.putInt(CanApp.GetInstance().getContentResolver(),  HConfig.aux_audio_status, -1);
				mSharedPreferencesUtil.put("WY_AUXIN", 0);
			}else {
				Settings.System.putInt(CanApp.GetInstance().getContentResolver(),  HConfig.aux_audio_status, ExtAudioMuxer.ExtAudioAvailable ? 1 : 0);
				mSharedPreferencesUtil.put("WY_AUXIN", 1);
			}
			iSettingItem.setItemIndex(which);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.ParkAssistSwitch))) {
			iSettingItem.setItemIndex(which);
			mSharedPreferencesUtil.put("WY_RADARWINDOW", which);
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
		sendSettingData();
	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		super.callBackSetClickRight(iSettingItem);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_jac_power_cyc))){
			int value = Integer.parseInt(iSettingItem.getShowValue());
			if(value < 100){
				value += 1;
				nPowerCycValue = value;
				iSettingItem.setShowValue(value + "");
				sendSettingData();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		super.callBackSetClickLeft(iSettingItem);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_jac_power_cyc))){
			int value = Integer.parseInt(iSettingItem.getShowValue());
			if(value > 0){
				value --;
				nPowerCycValue = value;
				iSettingItem.setShowValue(value + "");
				sendSettingData();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void sendSettingData(){
		byte[] data = new byte[8];
		data[0] = 0x06;
		data[1] = (byte) 0x94;
		data[2] = (byte) 0xF0;
		data[3] = (byte) nEmergencyParkValue;
		data[4] = (byte) nLaneWarningValue;
		data[5] = (byte) nPowerCycValue;
		data[6] = (byte) nBodySystemValue;
		data[7] = 0x00;
		sendCmdToCan(data, data.length);
	}

	private void readRadarInfo(byte[] pData, int size){
		mRadarView.mFrontLeft = getRadarLevel(Util.byteToInt(pData[4]));
		mRadarView.mFrontMidLeft = getRadarLevel(Util.byteToInt(pData[5]));
		mRadarView.mFrontMidRight = getRadarLevel(Util.byteToInt(pData[6]));
		mRadarView.mFrontRight = getRadarLevel(Util.byteToInt(pData[7]));

		mRadarVedioView.mFrontLeft = getRadarLevel(Util.byteToInt(pData[4]));
		mRadarVedioView.mFrontMidLeft = getRadarLevel(Util.byteToInt(pData[5]));
		mRadarVedioView.mFrontMidRight = getRadarLevel(Util.byteToInt(pData[6]));
		mRadarVedioView.mFrontRight = getRadarLevel(Util.byteToInt(pData[7]));

		mRadarView.mRearLeft = getRadarLevel(Util.byteToInt(pData[8]));
		mRadarView.mRearMidLeft = getRadarLevel(Util.byteToInt(pData[9]));
		mRadarView.mRearMidRight = getRadarLevel(Util.byteToInt(pData[10]));
		mRadarView.mRearRight = getRadarLevel(Util.byteToInt(pData[11]));

		mRadarVedioView.mRearLeft = getRadarLevel(Util.byteToInt(pData[8]));
		mRadarVedioView.mRearMidLeft = getRadarLevel(Util.byteToInt(pData[9]));
		mRadarVedioView.mRearMidRight = getRadarLevel(Util.byteToInt(pData[10]));
		mRadarVedioView.mRearRight = getRadarLevel(Util.byteToInt(pData[11]));

		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		} else {
			int radarWindow = (Integer) mSharedPreferencesUtil.get("WY_RADARWINDOW",0);
			if (radarWindow == 1){
				mRadarView.Refresh(3000);
			}
		}
	}

	private int getRadarLevel(int data) {
		int radarLevel = 8;
		if (data >= 0x00 && data <= 0x02) {
			radarLevel = 0x07;
		} else if (data >= 0x03 && data <= 0x04) {
			radarLevel = 0x04;
		} else if (data >= 0x05 && data <= 0x06) {
			radarLevel = 0x03;
		} else if (data >= 0x07 && data <= 0x08) {
			radarLevel = 0x02;
		} else if (data >= 0x08 && data <= 0x0A) {
			radarLevel = 0x01;
		}
		return radarLevel;
	}

	private void readAngleInfo(byte[] pData, int size){
		int eps = 0;
		int direction = 0;
		eps = Util.getData(pData[12],0,6) * 256 + (pData[13] & 0xff);
		if(Util.getData(pData[12], 7) == 1){
			direction = -1;//right
			eps = eps / 14;

		}else{
			direction = 1;//left
			eps = eps / 14;
		}
		if(eps > 54) {
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	boolean isF = false;
	private void readAudiAirInfo(byte[] pData,int size){
		isF = Util.getData(pData[2], 3) == 1;
		air_obj.airPower(Util.getData(pData[2],2));
		if( (pData[3] & 0xff) == 0x00 ){
			air_obj.setLeftTemp("LO");
		}else if( (pData[3] & 0xff) == 0xFF ){
			air_obj.setLeftTemp("HI");
		}else {
			if(isF){
				air_obj.setLeftTemp( (pData[3] & 0xff) + getStr(R.string.Fahrenheit));
			}else {
				air_obj.setLeftTemp( (String.format("%.1f",(pData[3] & 0xff) * 0.5f) + getStr(R.string.Centigrade)));
			}
		}

		if( (pData[4] & 0xff) == 0x00 ){
			air_obj.setRightTemp("LO");
		}else if( (pData[4] & 0xff) == 0xFF ){
			air_obj.setRightTemp("HI");
		}else {
			if(isF){
				air_obj.setRightTemp( (pData[4] & 0xff) + getStr(R.string.Fahrenheit));
			}else {
				air_obj.setRightTemp( (String.format("%.1f",(pData[4] & 0xff) * 0.5f) + getStr(R.string.Centigrade)));
			}
		}
		if(Util.getData(pData[5],7) == 1){
			air_obj.windMode(MyContants.WM_AUTO);
		}else {
			air_obj.windMode(dealWindMode(Util.getData(pData[5], 4, 6)));
		}

		if(Util.getData(pData[10],7) == 1){
			air_obj.setWindModeRight(MyContants.WM_AUTO);
		}else {
			air_obj.setWindModeRight(dealWindMode(Util.getData(pData[10], 4, 6)));
		}
		air_obj.rightWindSpeed(Util.getData(pData[11],0,3));
		air_obj.windLevel(Util.getData(pData[6],0,3));
		if(Util.getData(pData[7],7) == 0){
			air_obj.cycleMode(2);
		}else {
			air_obj.cycleMode(1);
		}
		air_obj.leftChairHeat(Util.getData(pData[8],4,5));
		air_obj.rightChairHeat(Util.getData(pData[8],0,1));
		//air_obj.leftChairWind(Util.getData(pData[9],4,5));
		//air_obj.rightChairWind(Util.getData(pData[9],4,5));
		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0
				|| air_obj.getRightWindSpeed() >= 0)
				&& CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	private void readAirInfo(byte[] pData,int size){
		air_obj.airPower(Util.getData(pData[2],7));
		air_obj.AC(Util.getData(pData[2],6));
		if(Util.getData(pData[2],4,5) == 0){
			air_obj.cycleMode(2);
		}else if(Util.getData(pData[2],4,5) == 1){
			air_obj.cycleMode(1);
		}
		air_obj.frontDisFog(Util.getData(pData[2],1));
		air_obj.rearDisFog(Util.getData(pData[2],0));
		air_obj.maxFront(Util.getData(pData[3],7));

		if ( Util.getData(pData[8],6) == 1) {
			air_obj.BigAuto(1);
		} else {
			air_obj.windMode(dealWindMode(Util.getData(pData[4],5,7)));
			air_obj.BigAuto(0);
		}

		air_obj.windLevel(Util.getData(pData[4],0,3) / 2);

		if( (pData[5] & 0xff) == 0x00){
			air_obj.setLeftTemp("LO");
		}else if( (pData[5] & 0xff) == 0x80){
			air_obj.setLeftTemp("HI");
		}else {
			if( (pData[5] & 0xff) >= 0x20 && (pData[5] & 0xff) <= 0x40){
				air_obj.setLeftTemp( String.format("%.1f",(pData[5] & 0xff) * 0.5f) + getStr(R.string.Centigrade) );
			}else {
				air_obj.setLeftTemp("--");
			}
		}

		if( (pData[6] & 0xff) == 0x00){
			air_obj.setRightTemp("LO");
		}else if( (pData[6] & 0xff) == 0x80){
			air_obj.setRightTemp("HI");
		}else {
			if( (pData[6] & 0xff) >= 0x20 && (pData[6] & 0xff) <= 0x40){
				air_obj.setRightTemp( String.format("%.1f",(pData[6] & 0xff) * 0.5f) + getStr(R.string.Centigrade) );
			}else {
				air_obj.setRightTemp("--");
			}
		}

		if((pData[9] & 0xff) == 0x78){
			air_obj.setWindModeRight(dealWindMode(Util.getData(pData[10],5,7)));
		}

		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
				&& CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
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

	private int dealWindMode(int value){
		switch (value){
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
		return MyContants.WM_NULL;
	}

	private void readCarInfo(byte[] pData, int size) {
		if (((pData[2]&0xff) == 0x81) || ((pData[2]&0xff) == 0x82)
				|| ((pData[2]&0xff) == 0x91)|| ((pData[2]&0xff) == 0x92)) {
			switch (pData[2] & 0xff) {
				case 0x81:
					goToOffset((pData[3]& 0xff), K_RIGHT);
					break;
				case 0x82:
					goToOffset((pData[3] & 0xff), K_LEFT);
					break;
				case 0x91:
					goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
					break;
				case 0x92:
					goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
					break;
			}
			return;
		}

		if ((pData[3] & 0xff) != 0) {
			handleSWCPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	private void readVersionInfo(byte[] pData, int size){
		String isoString = "";
		try {
			isoString = new String(pData, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		isoString = isoString.substring(2, size);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		NotifyUI(mCanbusData, pData[1]);
	}

	ArrayList<ICarInfoItem> myCarInfoList = null;
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}

	ICarInfoItem itemCarSpeed = new CarInfoItem();
	ICarInfoItem itemRotatingSpeed = new CarInfoItem();

	ICarInfoItem itemOilValue = new CarInfoItem();
	ICarInfoItem itemDriverBelt = new CarInfoItem();
	ICarInfoItem itemPassengerBelt = new CarInfoItem();
	ICarInfoItem itemLight = new CarInfoItem();
	ICarInfoItem itemDoor = new CarInfoItem();
	ICarInfoItem itemBrake = new CarInfoItem();
	private void readCarMsg(byte[] pData,int size){
		if(myCarInfoList == null){
			myCarInfoList = new ArrayList<ICarInfoItem>();
		}

		if( (pData[1] & 0xff) == 0x12){
			itemDoor.setTitle(getStr(R.string.raise_Central_door_lock));
			if(pData[4] == 0x00){
				itemDoor.setValue(getStr(R.string.hw_benz_lock0));
			}else if(pData[4] == 0x01){
				itemDoor.setValue(getStr(R.string.hw_benz_lock1));
			}
			if(!myCarInfoList.contains(itemDoor)){
				myCarInfoList.add(itemDoor);
			}

			itemBrake.setTitle(getStr(R.string.car_handlebrake));
			if(pData[5] == 0x00){
				itemBrake.setValue(getStr(R.string.car_handlebrake) + " OFF");
			}else if(pData[5] == 0x01){
				itemBrake.setValue(getStr(R.string.car_handlebrake) + " ON");
			}
			if(!myCarInfoList.contains(itemBrake)){
				myCarInfoList.add(itemBrake);
			}

			itemDriverBelt.setTitle(getStr(R.string.rsw_driver_seat_belt));
			if( Util.getData(pData[8],6,7) == 0x00){
				itemDriverBelt.setValue(getStr(R.string.belt_no));
			}else if(Util.getData(pData[8],6,7) == 0x01){
				itemDriverBelt.setValue(getStr(R.string.belt_ok));
			}
			if(!myCarInfoList.contains(itemDriverBelt)){
				myCarInfoList.add(itemDriverBelt);
			}

			itemPassengerBelt.setTitle(getStr(R.string.CheryPassengerBelt));
			if( Util.getData(pData[8],4,5) == 0x00){
				itemPassengerBelt.setValue(getStr(R.string.belt_no));
			}else if(Util.getData(pData[8],4,5) == 0x01){
				itemPassengerBelt.setValue(getStr(R.string.belt_ok));
			}
			if(!myCarInfoList.contains(itemPassengerBelt)){
				myCarInfoList.add(itemPassengerBelt);
			}

			itemLight.setTitle(getStr(R.string.rsw_small_lights));
			if(pData[10] == 0x00){
				itemLight.setValue(getStr(R.string.hw_gm_close));
				//售后屏蔽
//				Util.saveScreenBrightness(200);
			}else if(pData[10] == 0x01){
				itemLight.setValue(getStr(R.string.hw_gm_open));
//				Util.saveScreenBrightness(50);
			}
			if(!myCarInfoList.contains(itemLight)){
				myCarInfoList.add(itemLight);
			}

			itemOilValue.setTitle(getStr(R.string.hw_chAn_re_oil));
			if( (pData[7] & 0xff) >= 0x00 && (pData[7] & 0xff) <= 127 ){
				itemOilValue.setValue( (pData[7] & 0xff) + " ");
			}else {
				itemOilValue.setValue("--");
			}
			if(!myCarInfoList.contains(itemOilValue)){
				myCarInfoList.add(itemOilValue);
			}
		}else if((pData[1] & 0xff) == 0x16) {
			int carSpeedValue = Util.get2byteToInt(pData[2], pData[3]);
			itemCarSpeed.setTitle(getStr(R.string.UnitSpeed));
			if (carSpeedValue >= 0 && carSpeedValue <= 400) {
				itemCarSpeed.setValue(carSpeedValue + " km/h");
			} else {
				itemCarSpeed.setValue("--");
			}
			if(!myCarInfoList.contains(itemCarSpeed)){
				myCarInfoList.add(itemCarSpeed);
			}

			int rotatingSpeedValue = Util.get2byteToInt(pData[4], pData[5]);
			itemRotatingSpeed.setTitle(getStr(R.string.raise_rotaion));
			if (carSpeedValue >= 0 && carSpeedValue <= 10000) {
				itemRotatingSpeed.setValue(rotatingSpeedValue + " rpm");
			} else {
				itemRotatingSpeed.setValue("--");
			}
			if(!myCarInfoList.contains(itemRotatingSpeed)){
				myCarInfoList.add(itemRotatingSpeed);
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	int old_door_data;
	private void readDoorInfo(byte[] pData, int size) {

		mDoorView.mFrontLeft = Util.getData(pData[6], 7);
		mDoorView.mFrontRight = Util.getData(pData[6], 6);
		mDoorView.mRearLeft = Util.getData(pData[6], 5);
		mDoorView.mRearRight = Util.getData(pData[6], 4);
		mDoorView.mRear = Util.getData(pData[6], 3);

		int nIsHasOneOpen =  + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;

		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[6], 3, 7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data = Util.getData(pData[6], 3, 7);
	}


	private void readOutTemp(byte[] pData, int size){

		if( (pData[9] & 0xff) == 0xff){
			return;
		}

		if(isF){
			mCanbusData.outdoortemp = (pData[9] & 0xff) + getStr(R.string.Fahrenheit);
		}else {
			if (Util.getData(pData[9], 7) == 0) {
				mCanbusData.outdoortemp = Util.getData(pData[9], 0, 6) * 0.5f + getStr(R.string.Centigrade);
			} else {
				mCanbusData.outdoortemp = "-" + Util.getData(pData[9], 0, 6) * 0.5f + getStr(R.string.Centigrade);
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[1]);
	}

	private long nStartHomeTime = 0L;
	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		if(mCurrentSWCKeyCode != 0x00) {
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch (keycode) {
			case 0x01:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x10:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x11:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x12:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x13:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x14:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x15:
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x18:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x19:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x20:
				nStartHomeTime = System.currentTimeMillis();
				mCurrentSWCKeyCode = KEY_UICC_HOME;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x21:
				mCurrentSWCKeyCode = K_UP;
				break;
			case 0x22:
				mCurrentSWCKeyCode = K_DOWN;
				break;
			case 0x23:
				mCurrentSWCKeyCode = K_LEFT;
				break;
			case 0x24:
				mCurrentSWCKeyCode = K_RIGHT;
				break;
			case 0x25:
				mCurrentSWCKeyCode = K_ENTER;
				break;
			case 0x26:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
				break;
			case 0x27:
				mCurrentSWCKeyCode = K_BACK;
				break;
			default:
				mCurrentSWCKeyCode = 0;
				break;
		}

	}

	@Override
	public void handleSWCRelease(int keycode) {
		if (!mbSWCLongPress) {
			//当前界面在AUX时屏蔽 KEY_UICC_HOME 的短按
			if (keycode == KEY_UICC_HOME && Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase().contains("com.auto.hcamera.videoinactivity")) {
				if (System.currentTimeMillis() - nStartHomeTime < 1200) {
					mHandler.removeMessages(SWC_LONG_PRESS);
					return;
				}
			}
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
		if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_MODE &&
				CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GEELY_2018_BOYUE) {
			PerformSWCKey(OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP);
		}
		mSWCKeyIntervalTime = System.currentTimeMillis();

		switch (mCurrentSWCKeyCode) {
			case KEY_UICC_HOME:
				if (Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase().contains("com.auto.hcamera.videoinactivity")) {
					PerformSWCKey(KEY_UICC_HOME);
					sendStringCmd("02920000");
				} else {
					PerformSWCKey(KEY_UICC_AUX);
					sendStringCmd("02920100");
				}
				break;
		}
	}

	@Override
	public CanBaseData getCanbusData() {
		if(mCanbusData == null){
			mCanbusData = new CanBaseData() {};
		}
		return mCanbusData;
	}

	@Override
	public void ModeChangCallBack(int arg0, String arg1) {
		//Aux原车音频和主机音频切换
		switch (arg0) {
			case AppMode.AUX:
				//isAUXKEY不确定是否有问题
//                if (!isAUXKEY) {
				//切换原车AUX媒体指令
				sendStringCmd("02920100");
//                    isAUXKEY = true;
//                }
				break;
			default:
				//退出原车AUX媒体指令
				sendStringCmd("02920000");
				break;
		}

	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class
					.getName());
		}else if( imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class
					.getName());
		}else if( imageID == R.drawable.can_panorama) {
			handleRightVideo(true);
		}else if (imageID == R.drawable.can_eq){
			canActivity
					.switchFragment(UIEQFragment.class
							.getName());
		}else if (imageID == R.drawable.can_radio){
			canActivity.switchFragment(CanRadioFragment.class.getName());
		}else if (imageID == R.drawable.can_cd) {
			canActivity.switchFragment(CanCDFragment.class.getName());
		}
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
	}

	@Override
	public void eqBalanceInfoChang() {

	}

	@Override
	public boolean RadioInfo() {
		return false;
	}

	@Override
	public void HandleCanbusMessage(Message msg) {
	}
	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
	                         int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
	                         String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
	}



	String lastActivityName = "null";
	@Override
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
		if (!Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase().equals(lastActivityName)) {
			//		当前界面为AUX时（原车界面）发送指令进入原车界面
			if (Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase().contains("com.auto.hcamera.videoinactivity")) {
				sendStringCmd("02920100");
				lastActivityName = Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase();
			} else if (!Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase().contains("com.auto.hcamera.videoinactivity")) {
				//非原车界面
				sendStringCmd("02920000");
				lastActivityName = Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase();
			}
		}
	}

	private int carBackStatus = 0;
	public void onWangYongBBAReverseCar(byte[] pData) {
		//系统设置里的倒车控制为关时屏蔽主机倒车，当车状态为倒车时进入AUX原车倒车（倒车控制为开，进入主机倒车界面）
		String srtSupport = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcnhw/car_revs_support");
		if( (pData[2] & 0xff) == carBackStatus) {
			return ;
		}
		carBackStatus = (pData[2] & 0xff);
		if ("1".equals(srtSupport)) {
			if (Util.getData(pData[2], 0,7) == 1) {
				handleRightVideo(true);
			} else {
				handleRightVideo(false);
			}
		}
	}
}
