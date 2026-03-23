package com.hcn.autocan.bnr.hyundai;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.common.*;
import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;

public class Sonata8DataDecoder extends CanDataBaseDecorder{
	private String TAG =  "Sonata8DataDecoder";
	public static int SWITCH_TO_AIR_FRAG = 0x2019513;
	
	Context mContext = null;
	private CanBaseData mCanbusData;
	
	private byte[] airArr = null;
	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;
	private FrontRadarWindow mFrontRadarView = null;
	
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ion,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_ac_max,};

	int[] VISIBLE_ID = { 
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_left_heat, 
			R.id.air_set_right_heat,
			R.id.air_set_filter,
			R.id.air_set_wind_mode,
//			R.id.air_set_mode_add,
//			R.id.air_set_mode_sub
			};
	
	int[][] Menu_P = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_eq, R.string.main_caneq },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_air, R.string.main_carAir }, 
			};

	int[][] Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_eq, R.string.main_caneq },
			{ R.drawable.can_info, R.string.main_carinfo },
	};

	SharedPreferencesUtil mSharedPreferencesUtil = null;
	private RadarOnClick mRadarOnClick = null;
	//全景图标高亮相关
	public int  kia_set1= 0;
	public int  kia_set2= 0;
	public int  kia_3f_1 =0;
	public int  kia_3f_2 =0;
	public int  kia_3f_3 =0;
	public int  kia_3f_4 =0;
	public int  kia_3r_1 =0;
	public int  kia_3r_2 =0;
	public int  kia_3r_3 =0;
	public int  kia_3r_4 =0;
	//Kx7 360 menu
	private ImageButton imgv = null;
	private LinearLayout layout_kia_360=null;
	private LinearLayout layout_page1 = null;
	private LinearLayout layout_page2 = null;
	private LinearLayout layout_page3f = null;
	private LinearLayout layout_page3r = null;
	private Button poSetting = null;

	//SWC
	private byte[] carinfoArr = null;
	public Sonata8DataDecoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		this.mContext = mContext;
		
		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);

		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7) {
			layout_kia_360=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_360);
			ScrollView scrollView=(ScrollView)layout_kia_360.getParent();
			scrollView.setVisibility(View.VISIBLE);
			layout_page1 = (LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page1);
			layout_page2 = (LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page2);
			layout_page3f = (LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page3_front);
			layout_page3r = (LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page3_rear);
			poSetting = (Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po_setting);

			mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
				@Override
				public void OnTouch(View v, MotionEvent  event) {
					switch(event.getAction()) {
						case MotionEvent.ACTION_DOWN:
							ImageButton camera_close = (ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
							camera_close.setVisibility(View.VISIBLE );
							camera_close = null;
							layout_kia_360.setVisibility(View.VISIBLE);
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
			mCanbusData = new CanBaseData() {};
		}
		initSetting();
    	if (mEqDataInfo == null) {
    	    mEqDataInfo = new UIEQDataInfo();
		    mEqDataInfo.m_bMaxBalance = 21; //-10~0~+10
		    mEqDataInfo.m_bMaxTre = 20;
		    mEqDataInfo.m_bMaxBass = 20;
		    mEqDataInfo.m_bMaxMid = 20;
		    mEqDataInfo.m_bHaveMute = false;
		    mEqDataInfo.m_bHaveReset=false;
		    mEqDataInfo.m_bHaveBoom=false;
		    mEqDataInfo.m_bHaveSpeedOfLinkage = false;
		    mEqDataInfo.m_bHaveSurroundSound = false;
		    mEqDataInfo.m_bHaveOnOffTemp= true;
		    mEqDataInfo.m_bHaveVol = false;
		    mEqDataInfo.title_onOffTemp = getStr(R.string.bnr_sonata_offon);
    	    mEqDataInfo.setOnClickInterface(new EqPageOnClick());
    	}
	}

	class ChangAnRadarOnClick implements RadarOnClick {
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			Log.d("LWL","OnClick v.getId()="+v.getId());
			byte[] cmd = new byte[4];
			switch (v.getId()) {
				case R.id.camera_change://右视的切影像
					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.camera_close:
					handle360Video(false);
					break;
				//页面切换
				case R.id.kia_po_setting://切入page2，隐藏page1与自身
					layout_page2.setVisibility(View.VISIBLE);
					layout_page1.setVisibility(View.GONE);
					poSetting.setVisibility(View.GONE);
					break;
				case R.id.kia_page2_back://返回page1，显示setting
					layout_page2.setVisibility(View.GONE);
					layout_page1.setVisibility(View.VISIBLE);
					poSetting.setVisibility(View.VISIBLE);
					break;
				case R.id.kia_set3://切入page3f
					layout_page3f.setVisibility(View.VISIBLE);
					layout_page2.setVisibility(View.GONE);
					break;
				case R.id.kia_set4://切入page3r
					layout_page3r.setVisibility(View.VISIBLE);
					layout_page2.setVisibility(View.GONE);
					break;
				case R.id.kia_page3f_back://返回page2
					layout_page3f.setVisibility(View.GONE);
					layout_page2.setVisibility(View.VISIBLE);
					break;
				case R.id.kia_page3r_back://返回page2
					layout_page3r.setVisibility(View.GONE);
					layout_page2.setVisibility(View.VISIBLE);
					break;
				case R.id.kia_set1:
					cmd[0] = (byte)0xE1;
					cmd[1] = 0x02;
					cmd[2] = 0x02;
					cmd[3] = (byte)(1-kia_set1);
					sendCmdToCan(cmd, cmd.length);
					break;
				case R.id.kia_set2:
					cmd[0] = (byte)0xE1;
					cmd[1] = 0x02;
					cmd[2] = 0x03;
					cmd[3] = (byte)(1-kia_set2);
					sendCmdToCan(cmd, cmd.length);
					break;
				case R.id.kia_3f_1:
					cmd[0] = (byte)0xE1;
					cmd[1] = 0x02;
					cmd[2] = 0x04;
					cmd[3] = 0x03;
					sendCmdToCan(cmd, cmd.length);
					break;
				case R.id.kia_3f_2:
					cmd[0] = (byte)0xE1;
					cmd[1] = 0x02;
					cmd[2] = 0x04;
					cmd[3] = 0x00;
					sendCmdToCan(cmd, cmd.length);
					break;
				case R.id.kia_3f_3:
					cmd[0] = (byte)0xE1;
					cmd[1] = 0x02;
					cmd[2] = 0x04;
					cmd[3] = 0x01;
					sendCmdToCan(cmd, cmd.length);
					break;
				case R.id.kia_3f_4:
					cmd[0] = (byte)0xE1;
					cmd[1] = 0x02;
					cmd[2] = 0x04;
					cmd[3] = 0x02;
					sendCmdToCan(cmd, cmd.length);
					break;
				case R.id.kia_3r_1:
					cmd[0] = (byte)0xE1;
					cmd[1] = 0x02;
					cmd[2] = 0x05;
					cmd[3] = 0x03;
					sendCmdToCan(cmd, cmd.length);
					break;
				case R.id.kia_3r_2:
					cmd[0] = (byte)0xE1;
					cmd[1] = 0x02;
					cmd[2] = 0x05;
					cmd[3] = 0x00;
					sendCmdToCan(cmd, cmd.length);
					break;
				case R.id.kia_3r_3:
					cmd[0] = (byte)0xE1;
					cmd[1] = 0x02;
					cmd[2] = 0x05;
					cmd[3] = 0x01;
					sendCmdToCan(cmd, cmd.length);
					break;
				case R.id.kia_3r_4:
					cmd[0] = (byte)0xE1;
					cmd[1] = 0x02;
					cmd[2] = 0x05;
					cmd[3] = 0x02;
					sendCmdToCan(cmd, cmd.length);
					break;
				default:
					break;
			}
			myHandler.removeMessages(DISMISS_ICON);
			myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
			cmd = null;
		}
	}

	private static final int DISMISS_ICON=2;
	private static final int SHOW_DIALOG=3;
	private static final int CHANG_BG=1;
	Handler myHandler =new Handler() {
		public void handleMessage(Message msg) {
			switch(msg.what){
				case CHANG_BG:
					break;
				case DISMISS_ICON:
					Log.i("LWL", "dismiss ctrl icon");
					layout_kia_360.setVisibility(View.GONE);
					imgv = (ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
					imgv.setVisibility(View.GONE);
					ImageButton camera_close = (ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
					camera_close.setVisibility(View.GONE);
					camera_close=null;
					break;
				case SHOW_DIALOG:
					break;
			}
		};
	};

	//泊车设置信息
	private void readParkSetting(byte[] pData, int size){
		kia_set1 = Util.getData(pData[3], 7);
		kia_set2 = Util.getData(pData[3], 6);
		if(Util.getData(pData[3], 2, 3) == 0x00){
			kia_3f_1 = 0;
			kia_3f_2 = 1;
			kia_3f_3 = 0;
			kia_3f_4 = 0;
		}else if(Util.getData(pData[3], 2, 3) == 0x01){
			kia_3f_1 = 0;
			kia_3f_2 = 0;
			kia_3f_3 = 1;
			kia_3f_4 = 0;
		}
		else if(Util.getData(pData[3], 2, 3) == 0x02){
			kia_3f_1 = 0;
			kia_3f_2 = 0;
			kia_3f_3 = 0;
			kia_3f_4 = 1;
		}else if(Util.getData(pData[3], 2, 3) == 0x03){
			kia_3f_1 = 1;
			kia_3f_2 = 0;
			kia_3f_3 = 0;
			kia_3f_4 = 0;
		}

		if(Util.getData(pData[3], 0, 1) == 0x00){
			kia_3r_1 = 0;
			kia_3r_2 = 1;
			kia_3r_3 = 0;
			kia_3r_4 = 0;
		}else if(Util.getData(pData[3], 0, 1) == 0x01){
			kia_3r_1 = 0;
			kia_3r_2 = 0;
			kia_3r_3 = 1;
			kia_3r_4 = 0;
		}
		else if(Util.getData(pData[3], 0, 3) == 0x02){
			kia_3r_1 = 0;
			kia_3r_2 = 0;
			kia_3r_3 = 0;
			kia_3r_4 = 1;
		}else if(Util.getData(pData[3], 0, 3) == 0x03){
			kia_3r_1 = 1;
			kia_3r_2 = 0;
			kia_3r_3 = 0;
			kia_3r_4 = 0;
		}
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshWithoutTimeout();
		}
	}

	public void sendStringCmd(String str) {
		byte [] cmdArr=null;
		cmdArr=ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr,cmdArr.length);
		cmdArr=null;
	}
	
	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		sendStringCmd("810101"); //connect cmd
		sendStringCmd("900127"); //outdoorTemp
		sendStringCmd("900130"); //version
		if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7 == CanApp.getCanBusType()) {
			sendStringCmd("90016B"); //全景状态
		}
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		// acc 上电时，发送时间信息。
		if (AccOn == 1) {
			sendTimeInfo();
		byte[] data = new byte[0x08];	//功放信息
		data[0] = (byte) 0xC7;
		data[1] = (byte) 0x06;
		data[2] = mEqDataInfo.m_bOnOffTemp;
		data[3] = mEqDataInfo.m_bFad;
		data[4] = mEqDataInfo.m_bBal;
		data[5] = mEqDataInfo.m_bTre;
		data[6] = mEqDataInfo.m_bMid;
		data[7] = mEqDataInfo.m_bBass;
		sendCmdToCan(data, data.length);
		Log.d(TAG,"AccOffOnStatus eq=="+ConvertHelper.byte2HexString(data));
		}
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanBaseData() {};
		}
		return mCanbusData;
	}

	public int[][] getMainMenuItemData() {
		if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_SONATA8 == CanApp.getCanBusType()) {
			return Menu_P;
		}
		return Menu;
	}
	
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[0]&0xFF){
		case 0x20:
			//旋钮
			if(pData[2] == 0x3c){
				goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
			}
			else if(pData[2] == 0x3D){
				goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
			}
			else if(pData[2] == 0x3E){//ZOOM+
				goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_DOWN);
			}
			else if(pData[2] == 0x3F){//ZOOM-
				goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_UP);
			}
			else if((pData[2] == (byte)0x8A) || (pData[2] == (byte)0x81)){
				goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
			}
			else if((pData[2] == (byte)0x8B) || (pData[2] == (byte)0x82)){
				goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
			}
			else{
			//按键
			if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
				return false;
			}
			readSWCInfo(pData, size);
			carinfoArr = pData;
			}
			break;
		case 0x21:
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7 == CanApp.getCanBusType()) {
				return false;
			}
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			readAirInfo(pData, size);
			airArr = pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x22:	//索纳塔八只有前雷达
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_SONATA8 == CanApp.getCanBusType()) {
				readRadarInfo(pData, size);
			}else {
				readFRRadarInfo(pData, size);
			}
			break;
		case 0x23:
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_SONATA8 == CanApp.getCanBusType()) {
				return false;
			}
			readFRRadarInfo(pData, size);
			break;
		case 0x24:
			readBasicInfo(pData, size);
			break;
		case 0x26:	//带全景，无轨迹线
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7 == CanApp.getCanBusType()) {
				return false;
			}
			readAngleInfo(pData, size);
			break;
		case 0x27:
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7 == CanApp.getCanBusType()) {
				return false;
			}
			mCanbusData.outdoortemp =
				String.format("%d", pData[2])
				+ mServiceContext.getString(R.string.Centigrade);
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x30:
			readVersionInfo(pData, size);
			break;
		case 0x68:
		case 0x6A:
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_SONATA8 == CanApp.getCanBusType()) {
				readSpeedRotation(pData, size);
			}
			break;
		case 0x6C:
			air_obj.setFilter(pData[2]);	//空气清洁系统信息
			if (CanApp.air_show) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x2A:
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7 == CanApp.getCanBusType()) {
				return false;
			}
			air_obj.leftChairHeat(pData[2]);
			air_obj.rightChairHeat(pData[3]);
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
					&& CanApp.air_show) {
	            mAirView.Refresh();
			} else {
			    if (mAirView.getShow()) {
	                mAirView.HideMsg();
	            }
			}
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x6B:
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7 != CanApp.getCanBusType()) return false;
			if(Util.getData(pData[2],7,7) == 1) {
				handle360Video(true);
			}else {
				handle360Video(false);
			}
			readParkSetting(pData, size);
			ReadSettingInfo(pData, size);
			break;
		}
		return false;
	}

	private void ReadSettingInfo(byte[] pData, int size) {
		item_radar_perspective.setItemIndex(Util.getData(pData[2],0,1));
		initSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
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
		case 0x03://Menu Up
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04://Menu DOWN
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x05:	//lwl,TEL IX45
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x10:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x08://MIC
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x09:	//lwl,DISPLAY K7 显示屏 开关
			mCurrentSWCKeyCode = K_BACKLIGHT;
			break;
		case 0x0A:	//lwl,H K7 小时调整
		case 0x0B:	//lwl,DISPLAY K7 显示屏 开关
			mCurrentSWCKeyCode = K_TIMESETTTING;
			break;
		case 0x0D:	//lwl,CH＋ K5 （预留）
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0E:	//lwl,CH－ K5 （预留）
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0C:	//lwl,
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x0F:	//lwl,POWER K5 （预留）
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x12://语音
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x30:
			mCurrentSWCKeyCode = K_BACKLIGHT;
			break;
		case 0x31:	//MAP(KX5 中配 MEDIA) (面板按钮)
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX5_M == CanApp.getCanBusType()) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			}
			break;
		case 0x32:
			mCurrentSWCKeyCode = K_BACKLIGHT;
			break;
		case 0x33:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x36:
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX5_M == CanApp.getCanBusType()) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			}
			break;
		case 0x37:
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX5_M == CanApp.getCanBusType()) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			}
			break;
		case 0x34:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x35://TUNE(ENTER)
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x38:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
			|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x39:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x3A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x3B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x83://CH+
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x84://CH-
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x85:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x86:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x87:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x88:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x89:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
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
		// TODO Auto-generated method stub
		if (mCurrentSWCKeyCode == 0 || this.press_type != release_type) {
			return;
		}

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
		press_type = -1;
		release_type = -1;
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();

		switch (mCurrentSWCKeyCode) {
			case OpandoraKeyIndex.KEY_BAND:
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE, KEY_LONG_PRESS);
				break;
			default:
				break;
		}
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
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		// TODO Auto-generated method stub
		super.ModeChangCallBack(curMode, arg1);
		if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_SLTL == CanApp.getCanBusType()) return;
		Log.d("LWL","ModeChangCallBack curMode=="+curMode);
		switch (curMode) {
			case AppMode.TUNER:
//				sendStringCmd("C0080101");
				break;
			case AppMode.MUSIC:
				sendStringCmd("C0020810");
			case AppMode.VIDEO:
				sendStringCmd("C0021210");
				break;
			case AppMode.AUX:
				sendStringCmd("C0020730");	//aux
				break;
			case AppMode.IPOD:
				sendStringCmd("C0020612");	//IPOD
				break;
			case AppMode.BTHFP:
				sendStringCmd("C0020540");	//phone[
				break;
//			case AppMode.BTA2DP:
//				sendStringCmd("C0020B11");
//				break;
		}
		if (curMode != AppMode.TUNER
				&& curMode != AppMode.MUSIC
				&& curMode != AppMode.VIDEO
				&& curMode != AppMode.AUX
				&& curMode != AppMode.IPOD
				&& curMode != AppMode.BTHFP
				&& curMode != AppMode.BTA2DP) {
			sendStringCmd("C0080000000000000000");
		}
	}

	@Override
	public boolean RadioInfo(){
		if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_SLTL == CanApp.getCanBusType()) return false;
			byte radioArr[] = new byte[0x0A];
			radioArr[0] = (byte) 0xC0;
			radioArr[1] = 0x08;
			radioArr[2] = 0x01;
			radioArr[3] = 0x01;
			radioArr[4] = 0x00;		//波段
			//RadioInfoData.RadioInfo_Freq=RadioInfoData.RadioInfo_Freq/10;
			Log.i("LWL", "RadioInfoData.RadioInfo_Freq " + RadioInfoData.RadioInfo_Freq);
			if (RadioInfoData.RadioInfo_band < 3) 	{
				radioArr[4] = 0x00;
				radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
				radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
			} else { //am
				radioArr[4] = 0x10;
				radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
				radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
			}
			radioArr[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
			radioArr[8] = 0x00;
			radioArr[9] = 0x00;
			Log.i("LWL", ConvertHelper.byte2HexString(radioArr));
			sendCmdToCan(radioArr, radioArr.length);
			radioArr = null;
			return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		int int_mute = 0;
		if (isMute) {
			int_mute = 1;
		} else {
			int_mute = 0;
		}
		byte volumeArr[] = new byte[3];
		volumeArr[0] = (byte) 0xC4;
		volumeArr[1] = 0x01;
		//售后 20200727 比纳瑞现代 发送的指令幅度要增加。不然原车功放声音小。售后验证ok。
		volumeArr[2] = (byte) (int_mute << 7 | vol*2);
		sendCmdToCan(volumeArr, volumeArr.length);
		volumeArr = null;
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub
		
	}

	/**==============================================================*/
	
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
	
	
	/**==============================================================*/
	
	private void readSWCInfo(byte[] pData, int size){
		// 方控
		release_type = 1;
		if ((pData[3] & 0xff) != 0) {
			press_type = 1;
			handleSWCPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}
	
	private void readAirInfo(byte[] pData, int size){
		air_obj.airPower(Util.getData(pData[2], 7));
		air_obj.AC(Util.getData(pData[2], 6));
		if (Util.getData(pData[2], 5) == 0) {
			air_obj.cycleMode(2);//out
		} else if (Util.getData(pData[2], 5) == 1) {
			air_obj.cycleMode(1);//in
		}
		air_obj.autoMode(Util.getData(pData[2], 3));
		air_obj.dual(Util.getData(pData[2], 2));
		air_obj.frontDisFog(Util.getData(pData[2], 0));
		
		air_obj.windMode(dealWindMode(Util.getData(pData[3], 5,7)));
		air_obj.windLevelMax(8);
		air_obj.windLevel(Util.getData(pData[3], 0, 3));
		
		if ((pData[4] & 0xFF) == 0x00) {
			air_obj.setLeftTemp("LOW");
		} else if ((pData[4] & 0xFF) == 0x1E) {
			air_obj.setLeftTemp("HI");
		} else if (((pData[4] & 0xFF) >= 0x01) && ((pData[4] & 0xFF) <= 0x1D)) {
			float temp = 17 + Util.get1byteToShort(pData[4]) * 0.5f;
			air_obj.setLeftTemp("" + temp + "℃");
		} else {
			air_obj.setLeftTemp("--");
		}
		
		if ((pData[5] & 0xFF) == 0x00) {
			air_obj.setRightTemp("LOW");
		} else if ((pData[5] & 0xFF) == 0x1E) {
			air_obj.setRightTemp("HI");
		} else if (((pData[5] & 0xFF) >= 0x01) && ((pData[5] & 0xFF) <= 0x1D)) {
			float temp = 17 + Util.get1byteToShort(pData[5]) * 0.5f;
			air_obj.setRightTemp("" + temp + "℃");
		} else {
			air_obj.setRightTemp("--");
		}
		
		air_obj.rearDisFog(Util.getData(pData[6], 2));
		
		if(Util.isPort()){
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
					&& CanApp.air_show && Util.getData(pData[3], 4, 4) == 1) {
	            mAirView.Refresh();
			} else {
			    if (mAirView.getShow()) {
	                mAirView.HideMsg();
	            }
			}
		}else{
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
					&& CanApp.air_show && Util.getData(pData[3], 4, 4) == 1) {
	            mAirView.Refresh();
			} else {
			    if (mAirView.getShow()) {
	                mAirView.HideMsg();
	            }
			}
		}
		
		//Climate
		if( Util.getData(pData[6], 6) == 1){//Climate 切换空调菜单  
			dealAirSet();
        }
		
	}
	
	/**
     * 判断某个界面是否在前台
     *
     * @param context   Context
     * @param className 界面的类名
     * @return 是否在前台显示
     */
    @SuppressWarnings("deprecation")
    public static boolean isForeground(Context context, String className) {
        if (context == null || TextUtils.isEmpty(className))
            return false;
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> list = am.getRunningTasks(1);
//        boolean flag=false;
        for (ActivityManager.RunningTaskInfo taskInfo : list) {
            if (taskInfo.topActivity.getShortClassName().contains(className)) { // 说明它已经启动了
//                flag = true;
                return true;
            }
        }
        return false;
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

	private void readFRRadarInfo(byte[] pData, int size) {
		if (pData[0] == 0x22) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 3);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 3);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 3);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5], 3);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 7);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 7);
			mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 7);
			mFrontRadarView.mRearRight = getRadarLevel(pData[5], 7);
		}
		if (pData[0] == 0x23) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 3);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 3);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 3);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 3);
			mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 7);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 7);
			mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 7);
			mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 7);
		}
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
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
		level_temp=8;
	 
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
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData >= 2 && radarData <= 6) {
				level_temp = 6;
			} else if (radarData >= 7 && radarData <= 11) {
				level_temp = 5;
			} else if (radarData >= 12 && radarData <= 16) {
				level_temp = 4;
			} else if (radarData >= 17 && radarData <= 21) {
				level_temp = 3;
			} else if (radarData >= 22 && radarData <= 26) {
				level_temp = 2;
			} else if (radarData >= 27 && radarData <= 0x1F) {
				level_temp = 1;
			}
			break;
		}

		if(radarData>0x1F||radarData<=0) {
			level_temp=8;
		}
		return level_temp;
	}

	
	//Car Info List
		ArrayList<ICarInfoItem> myCarInfoList =null;
		public ArrayList<ICarInfoItem> getCarInfoList()
		{
			return myCarInfoList;
		}
		ICarInfoItem item_reverse = new CarInfoItem();
		ICarInfoItem item_light_info = new CarInfoItem(); 
		ICarInfoItem item_hand_park =new CarInfoItem();
	
	// 车门数据有变化才刷新
	int old_door_data;
	private void readBasicInfo(byte[] pData, int size){
		
		//car door
//		mDoorView.mFront = Util.getData(pData[3], 5);
		mDoorView.mRear = Util.getData(pData[3], 4);
		mDoorView.mRearLeft = Util.getData(pData[3], 2);
		mDoorView.mRearRight = Util.getData(pData[3], 3);
		mDoorView.mFrontLeft = Util.getData(pData[3], 0);
		mDoorView.mFrontRight = Util.getData(pData[3], 1);

		int nIsHasOneOpen = 
//				mDoorView.mFront + 
				mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[3], 0,4))
				mDoorView.RefreshWithoutTimeout();
		}
		old_door_data = Util.getData(pData[3], 0, 4);
		
		//
		if(myCarInfoList==null)
		{
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}
		item_reverse.setTitle(getStr(R.string.bnr_sonata_reverse));
		item_reverse.setValue(Util.getData(pData[2], 0)==1 ?
				getStr(R.string.bnr_sonata_reverse_1) :
				getStr(R.string.bnr_sonata_reverse_0));
		if(!myCarInfoList.contains(item_reverse)) {
		 	myCarInfoList.add(item_reverse); 
		}
		
		item_light_info.setTitle(getStr(R.string.bnr_ford_light_info));
		item_light_info.setValue(Util.getData(pData[2], 2)==1 ? "ON" : "OFF");
		if(!myCarInfoList.contains(item_light_info)) {
		 	myCarInfoList.add(item_light_info); 
		}
		
		item_hand_park.setTitle(getStr(R.string.bnr_ford_hand_park));
		item_hand_park.setValue(Util.getData(pData[2], 1)==1 ? 
					getStr(R.string.bnr_sonata_hand_park_1) :
					getStr(R.string.bnr_sonata_hand_park_0));
		if(!myCarInfoList.contains(item_hand_park)){
			myCarInfoList.add(item_hand_park);
		}
		
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
		
	}
	
	private void readAngleInfo(byte[] pData, int size){
		int eps = 0;
		int direction = 0;

		if(pData[2] == 0){
			direction = -1;
			eps = 0;
		}
		else if (pData[2] < 0) {//负数 -右
			direction = -1;
			eps = - (pData[2]/2);
		} else {
			direction = 1;
			eps = pData[2]/2;
		}
		if(eps > 54)
			eps = 54;
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}
	
	private void readVersionInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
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
		NotifyUI(mCanbusData, pData[1]);
	}
	
	ICarInfoItem item_rotation = new CarInfoItem();
	ICarInfoItem item_speed = new CarInfoItem();
	private void readSpeedRotation(byte[] pData, int size){
		if(myCarInfoList==null)
		{
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}
		
		if(pData[0] == 0x68){
			item_rotation.setTitle(getStr(R.string.bnr_ford_rotation));
			item_rotation.setValue(Util.get2byteToInt(pData[3], pData[2])+" rpm");
			if(!myCarInfoList.contains(item_rotation)){
				myCarInfoList.add(item_rotation);
			}
		}
		
		if(pData[0] == 0x6A){
			item_speed.setTitle(getStr(R.string.bnr_ford_speed));
			item_speed.setValue(Util.get2byteToInt(pData[3], pData[2])+" km/h");
			if(!myCarInfoList.contains(item_speed)){
				myCarInfoList.add(item_speed);
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	//
	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[4];
		cmdByte[0] = (byte) 0xE0;
		cmdByte[1] = (byte) 0x02;
		switch (v.getId()) {
		case R.id.air_set_air_off_on:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x01;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x01;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_t_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x03;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x03;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_t_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x02;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x02;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_right_t_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x05;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x05;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_right_t_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x04;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x04;
				cmdByte[3] = 0x01;
			}
			break;
			//Mode+
		case R.id.air_set_mode_add:
		case R.id.air_set_wind_mode:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x07;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x07;
				cmdByte[3] = 0x01;
			}
			break;
			//MODE-
		case R.id.air_set_mode_sub:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x08;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x08;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fan_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x0A;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x0A;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fan_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x09;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x09;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_dual:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x10;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x10;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fornt_heat:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x13;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x13;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_back_heat:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x14;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x14;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_auto:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x15;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x15;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_ac:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x17;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x17;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_cycle_btn:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x19;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x19;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_heat:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x21;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x21;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_right_heat:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x23;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x23;
				cmdByte[3] = 0x01;
			}
			break;
			//空气清洁系统
		case R.id.air_set_filter:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x25;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x25;
				cmdByte[3] = 0x01;
			}
			break;
		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}
		return super.callBackOnTouch(v, event);
	}
	
	//setting begin
		public ArrayList<IMenuItem> getMenuItemList() {
			return allMenu;
		}
		ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
		ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
		IMenuItem menuSetting = new MenuItem();
		ISettingItem item_rotation_time = new SettingItem();
		ISettingItem item_speed_time = new SettingItem();
		ISettingItem item_language_choice = new SettingItem();
////////KX7全景设置项/////////////
		ISettingItem item_radar_perspective = new SettingItem();

		private void initSetting() {
			item_rotation_time.setItemTitle(getStr(R.string.bnr_ford_rotation_time));
			String str_rotation_time[][] = {
					{"OFF","100ms","500ms","1s"},
					{"890100", "890101","890105","89010A"}
			};
			item_rotation_time.setItemDialogStr(str_rotation_time);
			
			item_speed_time.setItemTitle(getStr(R.string.bnr_ford_speed_time));
			String str_speed_time[][] = {
					{"OFF","100ms","500ms","1s"},
					{"8A0100", "8A0101","8A0105","8A010A"}
			};
			item_speed_time.setItemDialogStr(str_speed_time);

			item_language_choice.setItemTitle(getStr(R.string.CarLanguage));
			String str_language_choice[][] = {
					{getStr(R.string.hw_gm_private_lang_ch),
							getStr(R.string.hw_gm_private_lang_eng),getStr(R.string.bnr_lang_korean)},
					{"C6080201000000000000", "C6080202000000000000","C6080203000000000000"}
			};
			item_language_choice.setItemDialogStr(str_language_choice);

			item_radar_perspective.setItemTitle(getStr(R.string.bnr_radar_perspective));
			String str_radar_perspective[][] = {
					{getStr(R.string.bnr_radar_perspective_1),getStr(R.string.bnr_radar_perspective_2),
							getStr(R.string.bnr_radar_perspective_3),getStr(R.string.bnr_radar_perspective_4)},
					{"E1020100", "E1020101","E1020102","E1020103"}
			};
			item_radar_perspective.setItemDialogStr(str_radar_perspective);

			settingList.clear();

			settingList = addToSettingItem(settingList, item_rotation_time);
			settingList = addToSettingItem(settingList, item_speed_time);
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_SONATA8 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7 != CanApp.getCanBusType()) {
				settingList = addToSettingItem(settingList, item_language_choice);
			}
			if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7 == CanApp.getCanBusType()) {
				settingList = addToSettingItem(settingList, item_radar_perspective);
			}
			
			menuSetting.setMenuTitle("setting");
			menuSetting.setSettingItem(settingList);

			allMenu = addToMenu(allMenu, menuSetting);
		}

	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources()
				.getString(str_id);
	}

	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		if(AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7 == CanApp.getCanBusType()	//这两款车不支持时间设置
			|| AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_SONATA8 == CanApp.getCanBusType()) return;
		sendTimeInfo();
	}

	Time time = null;
	int old_minute = -1;
	GregorianCalendar ca = null;
	private void sendTimeInfo() {
		ContentResolver cv = null;
		String strTimeFormat = null;
		cv = CanApp.GetInstance().getContentResolver();
		strTimeFormat = android.provider.Settings.System.getString(cv,
				android.provider.Settings.System.TIME_12_24);

		int timeFormat = 0;
		if (strTimeFormat != null && strTimeFormat.equals("24")) {	//必须判空，防止空指针报错
				timeFormat = 0x00;  //24H
            }else {
                timeFormat = 1;     //12H
            }
        time = new Time();
		time.setToNow();
		ca = new GregorianCalendar();
		if(old_minute == time.minute) {
			time = null;
			ca = null;
			return;
		}
		byte []srcCmd=new byte[10];
		for(int index=0;index<srcCmd.length;index++) {
			srcCmd[index]=0x00;
		}
		srcCmd[0] = (byte) 0xC6;
		srcCmd[1] = (byte) 0x08;
		srcCmd[2] = (byte) 0x01;
        srcCmd[3] = (byte) 0xFF;
        srcCmd[4] = (byte) 0xFF;
        srcCmd[5] = (byte) 0xFF;
        srcCmd[6]=(byte) ((timeFormat << 7) | time.hour&0x7F);//去除最高位，符号位
		srcCmd[7]=(byte) time.minute;
        srcCmd[8]=(byte) time.second;
        if(timeFormat == 0) { 		//24H
        	srcCmd[9] = (byte) 0xFF;	//禁用AM,PM
        }else { //12 am /pm d
        	// Log.d(TAG,"ca.get(GregorianCalendar.AM_PM)=="+ca.get(GregorianCalendar.AM_PM));
			Log.d(TAG,"time.hour=="+time.hour);
			if(ca.get(GregorianCalendar.AM_PM) == 0  ) { //am
				srcCmd[9] = 1<<6 ;  //am
			}else {
				srcCmd[9] = (byte) (1<<6|1<<7)  ;   //pm
			}
        }
        old_minute = time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        Log.d(TAG,"sendCmdToCan=="+ConvertHelper.byte2HexString(srcCmd));
        srcCmd=null;
        time=null;
    }

		@Override
		public void callBackSetClick(ISettingItem iSettingItem, int which) {
			// TODO Auto-generated method stub
			super.callBackSetClick(iSettingItem, which);
			if (iSettingItem.getItemTitle().equals(
					getStr(R.string.bnr_ford_rotation_time))) {
				item_rotation_time.setItemIndex(which);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
			}else if (iSettingItem.getItemTitle().equals(
					getStr(R.string.bnr_ford_speed_time))) {
				item_speed_time.setItemIndex(which);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
			}else if (iSettingItem.getItemTitle().equals(
					getStr(R.string.CarLanguage))) {
				item_language_choice.setItemIndex(which);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
			}

		}
		
	private UIEQDataInfo mEqDataInfo = null;
	public Object getPageDataInfo() {
		return mEqDataInfo;
	}
	
	class EqPageOnClick implements OnClickInterface{

		@Override
		public void onClick(View v) {
		    // TODO Auto-generated method stub
		    byte[] data = new byte[0x08];
		    data[0] = (byte) 0xC7;
		    data[1] = (byte) 0x06; 
		    data[2] = (byte) 0x01;
		    data[3] = mEqDataInfo.m_bFad;
		    data[4] = mEqDataInfo.m_bBal;
		    data[5] = mEqDataInfo.m_bTre;
		    data[6] = mEqDataInfo.m_bMid;
		    data[7] = mEqDataInfo.m_bBass;
		    switch (v.getId()) {
		    case R.id.btn_reset_eq:  
				break;
		    case R.id.btn_treb_add: 
			if (mEqDataInfo.m_bTre < 20 && mEqDataInfo.m_bTre >= 0) {
				  data[5] = (byte) (mEqDataInfo.m_bTre += 1);
			} 
			break;
		    case R.id.btn_treb_sub: 
		    	if (mEqDataInfo.m_bTre <= 20 && mEqDataInfo.m_bTre > 0) {
		    		data[5] = (byte) (mEqDataInfo.m_bTre -= 1);
				} 
			break;
		    case R.id.btn_mid_add:  
			if (mEqDataInfo.m_bMid < 20 && mEqDataInfo.m_bMid >= 0) {
					data[6] = (byte) (mEqDataInfo.m_bMid += 1);
			} 
			break;
		    case R.id.btn_mid_sub: 
		    	if (mEqDataInfo.m_bMid <= 20 && mEqDataInfo.m_bMid > 0) {
		    		data[6] = (byte) (mEqDataInfo.m_bMid -= 1);
				} 
			break;
		    case R.id.btn_bass_add: 
		    	if (mEqDataInfo.m_bBass < 20 && mEqDataInfo.m_bBass >= 0) {
		    		data[7] = (byte) (mEqDataInfo.m_bBass += 1);
				} 
			break;
		    case R.id.btn_bass_sub: 
		    	if (mEqDataInfo.m_bBass <= 20 && mEqDataInfo.m_bBass > 0) {
		    		data[7] = (byte) (mEqDataInfo.m_bBass -= 1);
				} 
			break;
		    case R.id.btn_balance_left: 
		    	if (mEqDataInfo.m_bBal <= 20 &&mEqDataInfo.m_bBal >0) {
		    		data[4] = (byte) (mEqDataInfo.m_bBal -= 1);
				} 
			break;
		    case R.id.btn_balance_right: 
		    	if (mEqDataInfo.m_bBal < 20 &&mEqDataInfo.m_bBal >=0) {
		    		data[4] = (byte) (mEqDataInfo.m_bBal += 1);
				} 
			break;
		    case R.id.btn_balance_up:  
		    	if (mEqDataInfo.m_bFad <=20 &&mEqDataInfo.m_bFad > 0) {
		    		data[3] = (byte) (mEqDataInfo.m_bFad -= 1);
				} 
			break; 
		    case R.id.btn_balance_down: 
		    	if (mEqDataInfo.m_bFad <20 &&mEqDataInfo.m_bFad >= 0) {
		    		data[3] = (byte) (mEqDataInfo.m_bFad += 1);
				} 
			break;

		    case R.id.btn_vol_add: 
		    	break;
		    case R.id.btn_vol_sub:  
		    	break;
		    case R.id.tv_SurroundSound:
		    	break;
		    case R.id.tv_on_off_temp:
		    	if(mEqDataInfo.m_bOnOffTemp==0) {
					data[2] = 0x00;
					mEqDataInfo.m_bOnOffTemp=1;
		    	}else {
		    		data[2] = 0x01;
		    		mEqDataInfo.m_bOnOffTemp=0;
		    	}
		  		break;
		    case R.id.btn_speed_add:

		    	break;
		    case R.id.btn_speed_sub:
		    	break;
		    default:
		    	break;
		    }
		    sendCmdToCan(data, data.length);
		    mCanbusData.setRefreshType(CanBaseData.CanEQType);
			NotifyUI(mCanbusData, 0);
		}
 }

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (canActivity == null) return;
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}else if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}else if( imageID == R.drawable.can_info){
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}else if( imageID == R.drawable.can_eq) {
			canActivity.switchFragment(UIEQFragment.class.getName());
		}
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
