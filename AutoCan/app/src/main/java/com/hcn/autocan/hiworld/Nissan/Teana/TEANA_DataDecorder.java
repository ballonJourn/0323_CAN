package com.hcn.autocan.hiworld.Nissan.Teana;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;

import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.sourceservice.ExtAudioMuxer;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.XBS.haval.XBS_HAVAL_Decoder;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.bnr.nissan.Decoder_BNR_NISSAN;
import com.hcn.autocan.hiworld.Nissan.Nissan_HW_CanData;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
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
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.radio.I_Radio_Item;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.radio.RadioItem;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

/**
 * NSP002_08~12款老天籁低配_ V1.1.3_2020.04.13
 * 需要加原车收音，原车CD
 */
public class TEANA_DataDecorder extends CanDataBaseDecorder {
	private String TAG = "Nissan";

	private int mCurMinute = -1;

	int[][] menu = {
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_air_set, R.string.main_carAir },
			{ R.drawable.can_radio, R.string.main_radio },
			{ R.drawable.can_cd, R.string.main_carcd }, };

	int[][] menuPort = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_eq, R.string.main_careq},
			{R.drawable.can_air_set, R.string.main_carAir},
			{R.drawable.can_info, R.string.main_carinfo},
	};


	private boolean isHandleSwcPress = true;// true 为 swc press false 为panel
											// press

	public static class SendType {
		public final static int Panorama_Indo = 0x82;
	}

	Nissan_HW_CanData mCanbusData = null;

	public static final String ACTION_HCN_SET_PRESTATION = "com.hcn.autocan.set.prestation";
	public static final String KEY_HCN_AUTOCAN_PRESTATION_ITEM = "extra_prestation_item";
	public static final String KEY_HCN_AUTOCAN_SCAN = "extra_scan_status";
	public static final String KEY_HCN_AUTO_TEST_FREQ = "extra_freq";


	//空调
	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;
	int [] VISIBLE_ID= {
			R.id.air_set_auto,
			R.id.air_set_wind_mode,
	};
	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_right_heat,
			R.id.air_set_ac_max,
            R.id.air_set_left_heat,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
	};
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
	private LinearLayout layout_360_ctrl = null;
	public TEANA_DataDecorder(Context context) {
		// TODO Auto-generated constructor stub
		super(context);
		air_obj=new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		//
		mCanbusData = new Nissan_HW_CanData();
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(2, true);

		mRadarOnClick = new ChangAnRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
						layout_360_ctrl.setVisibility(View.GONE);
						layout_360_ctrl = null;
						ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.VISIBLE);
						camera_close = null;
						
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
		initRadio();
		initSetting();
		if (Util.isPort()){
			if (mEqDataInfo == null) {
				mEqDataInfo = new UIEQDataInfo();
				mEqDataInfo.m_bMaxCurrVol = 31;
				mEqDataInfo.m_bMaxBalance = 11;// -5,0,5
				mEqDataInfo.m_bMaxTre = 10;
				mEqDataInfo.m_bMaxBass = 10;
				mEqDataInfo.m_bMaxMid = 10;
//                mEqDataInfo.m_bMaxBoom = 12;
				mEqDataInfo.m_bHaveMute = false;
				mEqDataInfo.m_bHaveReset = false;
				mEqDataInfo.m_bHaveBoom = false;
				mEqDataInfo.m_bHaveSurroundSound = false;
				mEqDataInfo.m_bHaveSpeedOfLinkage = true;

				mEqDataInfo.setOnClickInterface(new EqPageOnClick());
			}
		}

	}
	private UIEQDataInfo mEqDataInfo = null;

	public Object getPageDataInfo() {
		return mEqDataInfo;
	}

	class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
		@Override

		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
				case R.id.camera_close: ;
					handle360Video(false);
					break;
				default:
					break;
			}
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}
	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if (Util.isPort()){
			return menuPort;
		}else {
			return menu;
		}
	}

	private static final int DISMISS_ICON = 2;//LBW
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case DISMISS_ICON:
				Log.i(TAG, "dismiss ctrl icon");
				layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl = null;

				ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				camera_close = null;
				break;
		}
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null){
			return ;
		}
		if(imageID == R.drawable.can_radio){
			canActivity.switchFragment(CanRadioFragment.class.getName());
		}
		if(imageID == R.drawable.can_cd){
			canActivity.switchFragment(CDInfoFragment.class.getName());
		}
		if (imageID == R.drawable.can_air_set) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
		if (Util.isPort()){
			if (imageID == R.drawable.can_eq) {
				canActivity.switchFragment(UIEQFragment.class.getName());
			}
		}else {
			if(imageID == R.drawable.can_eq){
				canActivity.switchFragment(NissanTeanaEQFragment.class.getName());
			}
		}
		if(imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch (pData[1]) {
		case 0x11:
			if ((pData[5] & 0xFF) != 0) {
				handleSWCPress(pData[4] & 0xFF);
			} else {
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;
		case 0x1A:
			readDoorInfo(pData);
			readAngleInfo(pData, size);
			readCarInfo(pData, size);
			break;
		case 0x21:
			readPanelButton(pData, size);
			break;
		case 0x22:
			readPanelKnob(pData, size);
			break;
		case 0x31:
			ReadAirInfo(pData, size);
			break;
		case (byte) 0x84:
			ReadRadioInfo(pData, size);
			break;
		case (byte) 0xA7:
			ReadRadioText(pData);
			break;
		case (byte) 0x86:
			ReadCDCInfo(pData, size);
			break;
		case (byte) 0xA8:
			ReadCDCText(pData);
			break;
		case (byte) 0xA6:
			if (Util.isPort()){
				EqSettingsPort(pData, size);
			}else {
				EqSettings(pData, size);
			}
			break;
		case (byte) 0xF0:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case 0x61:
			ReadSettingInfo(pData, size);
			break;
		case (byte) 0xA9:
			ReadSourceInfo(pData, size);
			break;

		}
		NotifyUI(mCanbusData, 0);

		return false;
	}

	class EqPageOnClick implements UIEQDataInfo.OnClickInterface {

		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[0x04];
			data[0] = (byte) 0x02;
			data[1] = (byte) 0xAD;

			switch (v.getId()) {

				case R.id.btn_treb_add:
					if (mEqDataInfo.m_bTre<10){
						data[2] = 0x06;
						data[3] = 0x01;
					}
					break;
				case R.id.btn_treb_sub:
					if (mEqDataInfo.m_bTre>0){
						data[2] = 0x06;
						data[3] = (byte) 0xff;
					}
					break;
				case R.id.btn_mid_add:
					break;
				case R.id.btn_mid_sub:
					break;
				case R.id.btn_bass_add:
					if (mEqDataInfo.m_bBass<10){
						data[2] = 0x04;
						data[3] = 0x01;
					}
					break;
				case R.id.btn_bass_sub:
					if (mEqDataInfo.m_bBass>0){
						data[2] = 0x04;
						data[3] = (byte) 0xff;
					}

					break;
				case R.id.btn_balance_left:
					if (mEqDataInfo.m_bBal>0){
						data[2] = 0x02;
						data[3] = (byte) 0xff;
					}
					break;
				case R.id.btn_balance_right:
					if (mEqDataInfo.m_bBal<10){
						data[2] = 0x02;
						data[3] = (byte) 0x01;
					}
					break;
				case R.id.btn_balance_up:
					if (mEqDataInfo.m_bFad>0){
						data[2] = 0x03;
						data[3] = (byte) 0x01;
					}

					break;
				case R.id.btn_balance_down:
					if (mEqDataInfo.m_bFad<10){
						data[2] = 0x03;
						data[3] = (byte) 0xff;
					}

					break;
				case R.id.btn_vol_add:
					if (mEqDataInfo.m_bCurrVol<31){
						data[2] = 0x01;
						data[3] = 0x01;
					}
					break;
				case R.id.btn_vol_sub:
					if (mEqDataInfo.m_bCurrVol>0){
						data[2] = 0x01;
						data[3] = (byte) 0xff;
					}

					break;
				case R.id.tv_SurroundSound:
					break;
				case R.id.btn_speed_add:
					if (mEqDataInfo.m_bSpeedOfLinkage<5){
						data[2] = 0x07;
						data[3] = (byte) 0x01;
					}
					break;
				case R.id.btn_speed_sub:
					if (mEqDataInfo.m_bSpeedOfLinkage>0){
						data[2] = 0x07;
						data[3] = (byte) 0xff;
					}
					break;
				default:
					break;
			}
			sendCmdToCan(data, data.length);
			mCanbusData.setRefreshType(CanBaseData.CanEQType);
			NotifyUI(mCanbusData, 0);
		}
	}

	private void ReadSettingInfo(byte[] pData, int size) {
		item6f04.setItemIndex(Util.getData(pData[3],7));
		item6f05.setItemIndex(Util.getData(pData[3],4,6));
		item6f06.setItemIndex(Util.getData(pData[3],1,3));
		item6f07.setItemIndex(Util.getData(pData[3],0));
		item6f08.setItemIndex(Util.getData(pData[4],7));
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[0]);
	}
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	IMenuItem menuSetting = new MenuItem();
	ArrayList<ISettingItem> settingList= new ArrayList<ISettingItem>();
	ISettingItem item6f04 = new SettingItem();
	ISettingItem item6f05 = new SettingItem();
	ISettingItem item6f06 = new SettingItem();
	ISettingItem item6f07 = new SettingItem();
	ISettingItem item6f08 = new SettingItem();
	private void initSetting() {
		String str_6f04[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "046f0400ffff", "046f0401ffff" } };
		item6f04.setItemTitle(getStr(R.string.hw_doorunlock_auto_light));
		item6f04.setItemDialogStr(str_6f04);

		String str_6f05[][] = {  {getStr(R.string.media_mdi_invalid), getStr(R.string.hw_one_level), getStr(
				R.string.hw_two_level)
				, getStr(R.string.hw_three_level), getStr(R.string.hw_four_level)},
				{"", "046F0501FFFF", "046F0502FFFF", "046F0503FFFF", "046F0504FFFF"} };
		item6f05.setItemTitle(getStr(R.string.hw_cq_auto_light));
		item6f05.setItemDialogStr(str_6f05);

		String str_6f06[][] = {{"0 s", "30 s", "45 s", "60 s", "90 s", "120 s", "150 s", "180 s"},
				{"046F0600FFFF", "046F0601FFFF", "046F0602FFFF", "046F0603FFFF",
						"046F0604FFFF", "046F0605FFFF", "046F0606FFFF", "046F0607FFFF"}};
		item6f06.setItemTitle(getStr(R.string.AutoHeadLightsOffDelay));
		item6f06.setItemDialogStr(str_6f06);

		String str_6f07[][] = { {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
				{"046F0700FFFF", "046F0701FFFF"}};
		item6f07.setItemTitle(getStr(R.string.SpeedSensingWiperInterval));
		item6f07.setItemDialogStr(str_6f07);

		String str_6f08[][] = { {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
				{"046F0800FFFF", "046F0801FFFF"}};
		item6f08.setItemTitle(getStr(R.string.hw_smart_unlock));
		item6f08.setItemDialogStr(str_6f08);



		settingList.clear();
		settingList = addToSettingItem(settingList, item6f04);
		settingList = addToSettingItem(settingList, item6f05);
		settingList = addToSettingItem(settingList, item6f06);
		settingList = addToSettingItem(settingList, item6f07);
		settingList = addToSettingItem(settingList, item6f08);


		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);

		allMenu = addToMenu(allMenu, menuSetting);
	}


	int oldKnobValue = 0;
	private void readPanelKnob(byte[] pData, int size) {
		if( (pData[2] & 0xff) == 0x01 ){
			int KnobValue = pData[3]&0xff;
			if (KnobValue - oldKnobValue > 0) {
				goToOffset(KnobValue - oldKnobValue,OpandoraKeyIndex.KEY_VOL_ADD);
			}else {
				goToOffset(oldKnobValue - KnobValue,OpandoraKeyIndex.KEY_VOL_DEC);
			}
			oldKnobValue = KnobValue;
		}
	}

	private void readDoorInfo(byte[] pData){
		mDoorView.mFront = Util.getData(pData[3], 2);
		mDoorView.mRear = Util.getData(pData[3], 3);
		mDoorView.mRearRight = Util.getData(pData[3], 4);
		mDoorView.mRearLeft = Util.getData(pData[3], 5);
		mDoorView.mFrontRight = Util.getData(pData[3], 6);
		mDoorView.mFrontLeft = Util.getData(pData[3], 7);

		int nIsHasOneOpen =
				mDoorView.mFront + mDoorView.mRear
						+ mDoorView.mFrontLeft + mDoorView.mFrontRight
						+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		}else{
			if(Util.getData(pData[2],6) == 1) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		if (Util.getData(pData[2],1) == 1){
			if (Util.getData(pData[4],0) == 1){
				handleRightVideo(true);
			}else {
				handleRightVideo(false);
			}
		}
		if (Util.getData(pData[10],0,7) == 1){
			handle360Video(true);
		}else {
			handle360Video(false);
		}
	}

	private void readAngleInfo(byte[] pData, int size){
		int eps = 0;
		int direction;
		int data = Util.get2byteToInt(pData[8],pData[9]);
		if (Util.getData(pData[8],7) == 1) {
			direction = 1;
			eps = (65536 - data)/10;
		} else {
			direction = -1; //右
			eps = data/10;
		}
		if(eps > 54){
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);

	}
	ArrayList<ICarInfoItem> myCarInfoList =null;
	public ArrayList<ICarInfoItem> getCarInfoList()
	{
		return myCarInfoList;
	}

	ICarInfoItem itemRpm = new CarInfoItem();
	ICarInfoItem itemSpeed = new CarInfoItem();
	private void readCarInfo(byte[] pData, int size) {

		if (myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
		}
		itemSpeed.setTitle(getStr(R.string.HWN_InstantSpeed));
		itemSpeed.setValue(Util.get2byteToInt(pData[5], pData[6]) + "km/h");
		if (!myCarInfoList.contains(itemSpeed)) {
			myCarInfoList.add(itemSpeed);
		}
		itemRpm.setTitle(getStr(R.string.HWN_Rotation));
		itemRpm.setValue(Util.get2byteToInt(pData[11], pData[12]) + "rpm");
		if (!myCarInfoList.contains(itemRpm)) {
			myCarInfoList.add(itemRpm);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);


	}

	private void readPanelButton(byte[] pData, int size){
		if (pData[3] == 0x01) {
			handlePanelPress(pData[2] & 0xFF);
		} else if (pData[3] == 0x00) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}

	}

	public void handlePanelPress(int keycode) {
		if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x0A:
				mCurrentSWCKeyCode = K_1;
				break;
			case 0x0B:
				mCurrentSWCKeyCode = K_2;
				break;
			case 0x0C:
				mCurrentSWCKeyCode = K_3;
				break;
			case 0x0D:
				mCurrentSWCKeyCode = K_4;
				break;
			case 0x0E:
				mCurrentSWCKeyCode = K_5;
				break;
			case 0x0F:
				mCurrentSWCKeyCode = K_6;
				break;
			case 0x1F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x27:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x43:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
				break;
			case 0x56:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x5F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x60:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			default:
				mCurrentSWCKeyCode = 0;
				break;
		}
	}

	private byte lastSourceType = 0x00;


	private void ReadSourceInfo(byte[] pData, int size) {
		mCanbusData.sourceSwitch = Util.getData(pData[2], 7);
		mCanbusData.sourceType = Util.getData(pData[2], 4, 6);
		if (lastSourceType != pData[2]) {
			if (mCanbusData.sourceSwitch == 1) {
				switch (mCanbusData.sourceType) {
				case 1:// radio
					Util.goToFragment(mServiceContext,CanRadioFragment.class.getName());
					break;
				case 2:// cd
					//mICBMManager.request(AppMode.AUX);//LBW
					Util.goToFragment(mServiceContext,CDInfoFragment.class.getName());
					break;
				case 3:// aux
				//	PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
					break;
				default:
					break;
				}
			}
		}
		lastSourceType = pData[2];
	}

	private void ReadCDCText(byte[] pData) {
		String isoString = "";
		try {
			isoString = new String(pData, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		isoString = isoString.substring(2, 17);
		mCanbusData.CDCText = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanCDType);
	}

	private void ReadCDCInfo(byte[] pData, int size) {
		mCanbusData.currentCd = Util.getData(pData[2], 4, 7);
		mCanbusData.CDCTextDispStatus = Util.getData(pData[3], 7);
		mCanbusData.cd1Status = Util.getData(pData[3], 0);
		mCanbusData.cd2Status = Util.getData(pData[3], 1);
		mCanbusData.cd3Status = Util.getData(pData[3], 2);
		mCanbusData.cd4Status = Util.getData(pData[3], 3);
		mCanbusData.cd5Status = Util.getData(pData[3], 4);
		mCanbusData.cd6Status = Util.getData(pData[3], 5);

		mCanbusData.cd1Info = Util.getData(pData[4], 0);
		mCanbusData.cd2Info = Util.getData(pData[4], 1);
		mCanbusData.cd3Info = Util.getData(pData[4], 2);
		mCanbusData.cd4Info = Util.getData(pData[4], 3);
		mCanbusData.cd5Info = Util.getData(pData[4], 4);
		mCanbusData.cd6Info = Util.getData(pData[4], 5);

		mCanbusData.currentNum = pData[5] & 0xFF;
		mCanbusData.Minute = pData[6] & 0xFF;
		mCanbusData.Second = pData[7] & 0xFF;
		mCanbusData.ScanStatus = Util.getData(pData[8], 6, 7);
		mCanbusData.RepeatStatus = Util.getData(pData[8], 4, 5);
		mCanbusData.RandomStatus = Util.getData(pData[8], 2, 3);
		mCanbusData.FloderPlayStatus = Util.getData(pData[8], 0, 1);
		mCanbusData.CDCStatus = pData[9] & 0xFF;
		if (mCanbusData.CDCStatus == 0x02) {
			//mICBMManager.request(AppMode.AUX);//LBW
		}
		mCanbusData.setRefreshType(CanBaseData.CanCDType);
	}

	private void ReadRadioText(byte[] pData) {
		String isoString = "";
		try {
			isoString = new String(pData, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		isoString = isoString.substring(2, 17);
		mCanbusData.RadioTextInfo = isoString;
		if(mCanbusData.txtdisPlay==1){
			mRadioData.getItem_tv_temp().setVisible(true);
			mRadioData.getItem_tv_temp().setText(mCanbusData.RadioTextInfo);
		}else{
			mRadioData.getItem_tv_temp().setVisible(false);
		}
		mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
	}

	private byte[] lastRadioInfo = null;

	private void ReadRadioInfo(byte[] pData, int size) {
		mCanbusData.freqChannel = pData[2] & 0xff;
		String radio_type=dealChannel(mCanbusData.freqChannel);
		mRadioData.getItem_tv_type().setText(radio_type);

		int Frequency = ((pData[4] & 0xFF) << 8) + (pData[3] & 0xFF);
		if(radio_type.contains("FM")){
			float freq =Frequency/ 100.00f;
			mRadioData.getItem_tv_freq().setText(""+freq);
			mRadioData.getItem_tv_unit().setText("MHz");
		}else{
			mRadioData.getItem_tv_freq().setText(""+Frequency);
			mRadioData.getItem_tv_unit().setText("KHz");
		}

		int preStation = pData[5] & 0xff;
		dealPreset(preStation);
		mCanbusData.rdsStatus = Util.getData(pData[7], 7);
		int scaneStatus = Util.getData(pData[7], 6);
		//st 是stereo 立体声
		mCanbusData.stStatus = Util.getData(pData[7], 5);
		//auto p 是自动存台
		mCanbusData.autopStatus = Util.getData(pData[7], 4);
		//文本显示 显示在预留位置上
		mCanbusData.txtdisPlay = Util.getData(pData[7], 3);

		if(mCanbusData.txtdisPlay==1){
			mRadioData.getItem_tv_temp().setVisible(true);
		}else{
			mRadioData.getItem_tv_temp().setVisible(false);
		}
		if(mCanbusData.rdsStatus==1){
			mRadioData.getItem_status_rds().setBackground(R.drawable.btn_status_rds_p);
		}else{
			mRadioData.getItem_status_rds().setBackground(R.drawable.btn_status_rds_n);
		}
		if(scaneStatus==1){
			mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_p);
		}else{
			mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_n);
		}

		if(mCanbusData.stStatus==1){
			mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_p);
		}else{
			mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_n);
		}
		//Auto.P 是自动存台
		if(mCanbusData.autopStatus==1){
			mRadioData.getItem_status_ps().setBackground(R.drawable.btn_status_ps_p);
		}else{
			mRadioData.getItem_status_ps().setBackground(R.drawable.btn_status_ps_n);
		}

		byte[] radioInfo = new byte[9];
		System.arraycopy(pData, 0, radioInfo, 0, 8);
		Log.e(TAG, "equals:"+Arrays.equals(lastRadioInfo, radioInfo));
		if (Arrays.equals(lastRadioInfo, radioInfo)) {
			return;
		}

		if (ExtAudioMuxer.ExtAudioAvailable) {

		} else {
			Intent intent = new Intent(ACTION_HCN_SET_PRESTATION);
			if (preStation != 0 && preStation != mCanbusData.preStation) {
				intent.putExtra(KEY_HCN_AUTOCAN_PRESTATION_ITEM,preStation);
			}

			if (Frequency >= 8750 && Frequency <= 10800
					&& Frequency != mCanbusData.Frequency) {
				intent.putExtra(KEY_HCN_AUTO_TEST_FREQ, Frequency);
			}

			if (scaneStatus == 1 && scaneStatus != mCanbusData.scaneStatus) {
				intent.putExtra(KEY_HCN_AUTOCAN_SCAN, 1);
			}

			Log.e(TAG, "preStation:" + preStation + " Frequency:"+Frequency + " scaneStatus:"+scaneStatus);
			mServiceContext.sendBroadcast(intent);
		}

		lastRadioInfo = radioInfo;
		mCanbusData.Frequency = Frequency;
		mCanbusData.preStation = preStation;
		mCanbusData.scaneStatus = scaneStatus;
		mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
	}

	//radio
	RadioData mRadioData;
	private void initRadio() {
		mRadioData=new RadioData();
		mRadioData.setItem_tv_freq(new RadioItem());
		mRadioData.getItem_tv_freq().setVisible(true);

		mRadioData.setItem_tv_type(new RadioItem());
		mRadioData.getItem_tv_type().setVisible(true);

		mRadioData.setItem_tv_unit(new RadioItem());
		mRadioData.getItem_tv_unit().setVisible(true);

		mRadioData.setNum_preset(12);
		ArrayList<I_Radio_Item> list_pre_item=new ArrayList<I_Radio_Item>();
		for(int index =0;index<mRadioData.getNum_preset();index++){
			I_Radio_Item item=new RadioItem();
			item.setVisible(true);
			list_pre_item.add(item);
		}
		mRadioData.setList_preset_item(list_pre_item);

		mRadioData.setItem_status_rds(new RadioItem());
		mRadioData.getItem_status_rds().setVisible(true);

		mRadioData.setItem_status_scan(new RadioItem());
		mRadioData.getItem_status_scan().setVisible(true);

		mRadioData.setItem_status_stereo(new RadioItem());
		mRadioData.getItem_status_stereo().setVisible(true);

		mRadioData.setItem_status_ps(new RadioItem());
		mRadioData.getItem_status_ps().setVisible(true);

		mRadioData.setItem_tv_temp(new RadioItem());
		mRadioData.getItem_tv_temp().setVisible(true);
	}
	I_Radio_Item item_temp=null;
	private void dealPreset(int preset){
		if(item_temp!=null){
			item_temp.setBackground(R.drawable.btn_preset);
			item_temp.setChecked(false);
		}
		if(preset>0&&preset<=12){
			item_temp=mRadioData.getList_preset_item().get(preset-1);
			item_temp.setText(mRadioData.getItem_tv_freq().getText());
			item_temp.setChecked(true);
			item_temp.setBackground(R.drawable.radio_preset_p);
		}
	}
	public String dealChannel(int channel){
		String radio_type="FM";
		if(channel==0){
			radio_type="FM";
		}else if(channel==1){
			radio_type="AM";
		}else if(channel==2){
			radio_type="FM-1";
		}else if(channel==3){
			radio_type="FM-2";
		}else if(channel==6){
			radio_type="FMAP";
		}else if(channel==7){
			radio_type="AMAP";
		}
		return  radio_type;
	}
	@Override
	public void callBackOnRadioClick(View v) {
		switch(v.getId()){
			case R.id.btn_pre_set_1:
				break;
			case R.id.btn_pre_set_3:
				break;

		}

	}

	@Override
	public void callBackOnRadioTouch(View v, MotionEvent event) {
		super.callBackOnRadioTouch(v, event);
	}

	@Override
	public RadioData getRadioData() {
		return mRadioData;

	}

	//radio end

	//空调信息与控制
	public IAir getAirBean()
	{
		if(air_obj==null)
		{
			air_obj=new AIR();
		}
		return air_obj;
	}
	public CanAirWindowDisp getAirWindow()
	{
		if(mAirView==null)
		{
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
	}
	byte[] lastPdata = null;

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.airPower(Util.getData(pData[2], 6));
		air_obj.autoMode(Util.getData(pData[2], 3));
		air_obj.AC(Util.getData(pData[3], 6));
		if(Util.getData(pData[3], 4)==1){
			air_obj.cycleMode(1);
		}else{
			air_obj.cycleMode(2);//out
		}
		air_obj.dual(Util.getData(pData[3], 2));
		air_obj.rearDisFog(Util.getData(pData[4], 5));
		air_obj.frontDisFog(Util.getData(pData[4],4));

		switch (pData[6] & 0xFF) {
		case 0x00:
		default:
			air_obj.windMode(MyContants.WM_NULL);
			break;
		case 0x03:// 吹脚
			air_obj.windMode(MyContants.WM_DOWN);
			break;
		case 0x05:// 吹身吹脚
			air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
			break;
		case 0x06:// 吹身
			air_obj.windMode(MyContants.WM_PARALLEL);
			break;
		case 0x0C:// 前吹风 和下吹风
			air_obj.windMode(MyContants.WM_UP_DOWN);
			break;
		}
		air_obj.windLevelMax(7);
		if(pData[7]>=0 && pData[7]<=7) {
			air_obj.windLevel(pData[7]);
		}

		if ((pData[8] & 0xff) == 0xFE) {
			air_obj.setLeftTemp("LO");
		} else if ((pData[8] & 0xff) == 0xFF) {
			air_obj.setLeftTemp("HI");
		} else {
			air_obj.setLeftTemp(((pData[8] & 0xff) * 0.5)+"℃");
		}

		if ((pData[9] & 0xff) == 0xFE) {
			air_obj.setRightTemp("LO");
		} else if ((pData[9] & 0xff) == 0xFF) {
			air_obj.setRightTemp("HI");
		} else {
			air_obj.setRightTemp(((pData[9] & 0xff) * 0.5)+"℃");
		}

		byte[] curPdata = new byte[11];
		System.arraycopy(pData, 0, curPdata, 0, 10);
		if (Util.isPort()){
			if (CanApp.air_show
					&& air_obj.getWind_level()>=0
					&& !Arrays.equals(curPdata, lastPdata)) {
				mAirView.Refresh();
			}
		}else {
			if (CanApp.air_show
					&& air_obj.getPowerFlag()== 1
					&& !Arrays.equals(curPdata, lastPdata)) {
				mAirView.Refresh();
			}
		}


		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[1]);
		lastPdata = curPdata;
	}

	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[4];
		cmdByte[0]=(byte) 0x02;
		cmdByte[1]=(byte) 0x3D;
		cmdByte[2]=0x00;
		switch(v.getId()) {
			case R.id.air_set_air_off_on:
				cmdByte[2]=0x01;
				break;
			case R.id.air_set_ac:
				cmdByte[2]=0x02;
				break;
			case R.id.air_set_auto:
				cmdByte[2] = 0x04;
				break;
			case R.id.air_set_fornt_heat:
				cmdByte[2] = 0x05;
				break;
			case R.id.air_set_back_heat:
				cmdByte[2] = 0x06;
				break;
			case R.id.air_set_cycle_btn:
				cmdByte[2] = 0x07;
				break;
			case R.id.air_set_fan_add:
				cmdByte[2] = 0x0B;
				break;
			case R.id.air_set_fan_dec:
				cmdByte[2] = 0x0C;
				break;
			case R.id.air_set_left_t_add:
				cmdByte[2] = 0x0D;
				break;
			case R.id.air_set_left_t_dec:
				cmdByte[2] = 0x0E;
				break;
			case R.id.air_set_right_t_add:
				cmdByte[2] = 0x0F;
				break;
			case R.id.air_set_right_t_dec:
				cmdByte[2] = 0x10;
				break;
			case R.id.air_set_wind_mode:
				cmdByte[2] = 0x15;
				break;
			case R.id.air_set_dual:
				cmdByte[2] = 0x29;
				break;
			//
			case R.id.air_set_right_heat:
				break;
			case R.id.air_set_left_heat:
				break;
			case R.id.air_set_fornt_heat_sp:
				break;
			case R.id.air_set_wind_down:
				break;
			case R.id.air_set_wind_palle:
				break;
			case R.id.air_set_wind_pall_down:
				break;
			case R.id.air_set_ac_max:
				break;
			case R.id.air_set_wind_up_down:
				break;
			case R.id.air_set_left_chair_wind:
				break;
			case R.id.air_set_right_chair_wind:
				break;
			case R.id.air_set_steer:
				break;
			case R.id.air_set_ion:
				break;
			case R.id.air_aqs:
				break;
		}
		if(event.getAction()==MotionEvent.ACTION_UP) {
			cmdByte[3]=0x00;
			sendCmdToCan(cmdByte,cmdByte.length);
		}
		if(event.getAction()==MotionEvent.ACTION_DOWN) {
			cmdByte[3]=0x01;
			sendCmdToCan(cmdByte,cmdByte.length);
		}

		return super.callBackOnTouch(v, event);
	}

	private void EqSettingsPort(byte[] pData, int size) {
		int vol = Util.byteToIntR(pData[2]);
		int balace = pData[3] + 5;
		int fade = pData[4] + 5;
		int bass = pData[5] + 5;
		int treb = pData[7] + 5;

			mEqDataInfo.m_bCurrVol = (byte) vol;

			mEqDataInfo.m_bFad = (byte) (10-fade);
			mEqDataInfo.m_bBal = (byte) balace;

			mEqDataInfo.m_bTre = (byte) treb;
			mEqDataInfo.m_bBass = (byte) bass;

			mEqDataInfo.m_bSpeedOfLinkage = (byte)(Util.getData(pData[8], 0, 2));
			mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting((byte) Util.getData(pData[8], 0, 2));

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[1]);
	}

	private int getEQSting(byte index) {
		int Rid = R.string.space;
		switch (index) {
			case 0:
				Rid = R.string.close;
				break;
			case 1:
				Rid = R.string.minute_oil_1;
				break;
			case 2:
				Rid = R.string.minute_oil_2;
				break;
			case 3:
				Rid = R.string.minute_oil_3;
				break;
			case 4:
				Rid = R.string.minute_oil_4;
				break;
			case 5:
				Rid = R.string.minute_oil_5;
				break;
			default:
				break;
		}
		return Rid;
	}

	private void EqSettings(byte[] pData, int size) {
		int vol = Util.byteToIntR(pData[2]);
		int balace = Util.byteToIntR(pData[3]);
		int fade = Util.byteToIntR(pData[4]);
		int bass = Util.byteToIntR(pData[5]);
		int treb = Util.byteToIntR(pData[7]);
		mCanbusData.beep = Util.getData(pData[8], 7);
		if (mCanbusData.m_bFad != 10 - fade) {
			mCanbusData.m_bFad = (byte) (10 - fade);
		}

		if (mCanbusData.m_bBal != balace) {
			mCanbusData.m_bBal = (byte) (balace);
		}

		if (mCanbusData.m_bBass != bass) {
			mCanbusData.m_bBass = (byte) (bass);
		}

		if (mCanbusData.m_bTre != treb) {
			mCanbusData.m_bTre = (byte) (treb);
		}

		if (mCanbusData.m_bCurrVol != vol) {
			mCanbusData.m_bCurrVol = (byte) vol;
		}

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public void handleSWCLongPress() {
		mSWCKeyIntervalTime = System.currentTimeMillis();
		super.handleSWCLongPress();

		if (mCurrentSWCKeyCode == K_ENTER) {
			Log.e(TAG, "swcenter");
			byte[] data = new byte[4];
			data[0] = (byte) 0x02;
			data[1] = (byte) 0xFD;
			data[2] = 0x01;
			sendCmdToCan(data, data.length);
		} else if (mCurrentSWCKeyCode == K_SOURCE) {
			Log.e(TAG, "CallOffEnter");
			byte[] data = new byte[4];
			data[0] = (byte) 0x02;
			data[1] = (byte) 0xFD;
			data[2] = 0x01;
			sendCmdToCan(data, data.length);
		}
	}

	public void handleSWCPress(int keycode) {

		if (mCurrentSWCKeyCode != 0) {
			return;
		}

		isHandleSwcPress = true;

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();

		switch (keycode) {
		case 0x01:
			mCurrentSWCKeyCode = K_VOLUME_INC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x02:
			mCurrentSWCKeyCode = K_VOLUME_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x08:
			mCurrentSWCKeyCode = K_PREV;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x09:
			mCurrentSWCKeyCode = K_NEXT;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0B:
		case 0x0C:
			mCurrentSWCKeyCode = K_SOURCE;
			break;

		case 0x05:// wc接电话
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_6
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_7) {
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = K_BT;
				} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
					mCurrentSWCKeyCode = K_HANGDOWN;
				} else {
					mCurrentSWCKeyCode = K_ASSISTANT;
				}
			} else {
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = K_BT;
				} else {
					mCurrentSWCKeyCode = K_HANGDOWN;
				}
			}
			break;
		case 0x06:// wc
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = K_HANGDOWN;
			} else {
				mCurrentSWCKeyCode = K_MUTE;
			}
			break;
		case 0x0A:
			mCurrentSWCKeyCode = K_SOURCE;
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_6
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_7) {
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x0D:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_6
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_7) {
				mCurrentSWCKeyCode = K_NEXT;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			} else {
				mCurrentSWCKeyCode = K_PREV;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x0E:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_6
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_7) {
				mCurrentSWCKeyCode = K_PREV;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			} else {
				mCurrentSWCKeyCode = K_NEXT;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x0F:
			mCurrentSWCKeyCode = K_ENTER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x10:
			mCurrentSWCKeyCode = K_BACK;
			break;
		}

	}

	public void handlePanelRelease(int keycode) {

		if (mCurrentSWCKeyCode == 0) {
			return;
		}

		if (isHandleSwcPress) {
			return;
		}

		if (!mbSWCLongPress) {
			PerformSWCKey(mCurrentSWCKeyCode);
		}
		mbSWCLongPress = false;
		mHandler.removeMessages(SWC_LONG_PRESS);

		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;

	}

	public void handleSWCRelease(int keycode) {

		if (mCurrentSWCKeyCode == 0) {
			return;
		}

		if (!isHandleSwcPress) {
			return;
		}

		if (!mbSWCLongPress) {
			PerformSWCKey(mCurrentSWCKeyCode);
		}
		mbSWCLongPress = false;
		mHandler.removeMessages(SWC_LONG_PRESS);

		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;

	}
	public void ModeChangCallBack(int arg0, String arg1) {
	}

	@Override
	public boolean RadioInfo() {
		return false;
	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new Nissan_HW_CanData();
		}
		return mCanbusData;
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

		return false;
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
		// SendData(canBusMediaInfo, 0, 0);
	}

	public void TimeChangCallBack() {
		Time t = new Time();
		t.setToNow();
		if (mCurMinute != t.minute) {
			mCurMinute = t.minute;
			SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
		}
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {

	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		byte[] request = new byte[4];
		request[0] = 0x02;
		request[1] = 0x24;
		request[3] = 0x04;

		switch (CanApp.GetInstance().getCanBusType()) {
		case AutoCanBusType.eCBT_HW_NISSAN_1:
			request[2] = 0x01;
			break;
		case AutoCanBusType.eCBT_HW_NISSAN_2:
			request[2] = (byte) 0xA1;
			break;
		case AutoCanBusType.eCBT_HW_NISSAN_3:
			request[2] = (byte) 0xA2;
			break;
		case AutoCanBusType.eCBT_HW_NISSAN_4:
			request[2] = 0x05;
			break;
		case AutoCanBusType.eCBT_HW_NISSAN_5:
			request[2] = 0x0B;
			break;
		case AutoCanBusType.eCBT_HW_NISSAN_6:
			request[2] = (byte) 0xA3;
			break;
		case AutoCanBusType.eCBT_HW_NISSAN_7:
			request[2] = (byte) 0xA4;
			break;
		case AutoCanBusType.eCBT_HW_NISSAN_TEANA:
			request[2] = 0x0A;
			break;
		case AutoCanBusType.eCBT_HW_NISSAN_TEANA_RIGHT:
			request[2] = 0x0C;
			break;
		default:
			break;
		}

		sendCmdToCan(request, request.length);
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
	}
}
