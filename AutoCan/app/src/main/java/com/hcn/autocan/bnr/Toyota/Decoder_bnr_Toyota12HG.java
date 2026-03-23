package com.hcn.autocan.bnr.Toyota;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

 
  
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
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaEQFragment;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.LogUtil;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.common.*;
import static android.carsource.McuConstant.*;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

/**
 * 
 * 2018-09-30
 */
public class Decoder_bnr_Toyota12HG extends CanDataBaseDecorder {
	private String TAG = MyContants.TAG + "raise Toyota-->";
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private IAir air_obj;
	private FrontRadarWindow mFrontRadarView = null;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	SharedPreferencesUtil mSharedPreferencesUtil = null;
	HandlerThread mHandlerThread = null;
	Handler mloopHandler = null;

	private static final int MS_SEND_CAR = 4;
	private static final int MS_ReqSWC = 5;
	int mCameraX = 0;
	int mCameraY = 0;
	int mCameraUpDown = 0;
	int mHaveRightVedio = 0;
	private CanbusData_Raise_Toyota mCanbusData; 
	
	int[] AIR_INVISIBLE_ID = { R.id.air_set_ion, R.id.air_set_ac_max,
			 R.id.air_set_wind_up,R.id.air_set_wind_palle,
			R.id.air_set_right_heat,R.id.air_set_left_heat,
			R.id.air_set_rear,R.id.air_set_wind_down,
			R.id.air_set_nanoe,R.id.air_set_auto_swing,
			R.id.air_set_steer, R.id.air_set_wind_pall_down,R.id.air_set_max_front,
			R.id.air_set_left_chair_wind,R.id.air_set_right_chair_wind,
			R.id.air_set_wind_up_down,R.id.air_set_wind_auto};
	
	int[] VISIBLE_ID = {
			
			R.id.air_set_cycle_btn,
			R.id.air_set_wind_mode,
			R.id.air_set_air_off_on,R.id.air_set_dual,R.id.air_set_auto,
			R.id.air_set_ac,R.id.air_set_fornt_heat,
			R.id.air_set_back_heat
			
	
	};
	
	
	int[] AIR_INVISIBLE_ID_2 = { R.id.air_set_ion,  R.id.air_set_ac_max,
			R.id.air_set_wind_up,
			R.id.air_set_right_heat,R.id.air_set_left_heat,
			R.id.air_set_rear,
			R.id.air_set_nanoe,R.id.air_set_auto_swing,
			R.id.air_set_steer, 
			R.id.air_set_left_chair_wind,R.id.air_set_right_chair_wind,
			R.id.air_set_wind_mode,R.id.air_set_air_off_on,R.id.air_set_auto,R.id.air_set_fornt_heat,
			R.id.air_set_max_front,R.id.air_set_back_heat,R.id.air_set_wind_auto};
	
	
	int[] VISIBLE_ID_2 = {
			R.id.air_set_cycle_btn,
			R.id.air_set_wind_palle,R.id.air_set_wind_down,
			R.id.air_set_dual,
			R.id.air_set_ac,R.id.air_set_wind_up_down,R.id.air_set_wind_pall_down
	};
	

	int[][] Menu = { 
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_air, R.string.main_carAir} };

	int[][] MenuNoEq = {
			{ R.drawable.can_air, R.string.main_carAir} };

	int[][] Menu12Crown = {
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_cd, R.string.main_carcd},
	};
	
	int[][] Menu12Crown_Low = {
			{ R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_cd, R.string.main_carcd},
	};
	
	public int[][] getMainMenuItemData() {
		if (AutoCanBusType.eCBT_BNR_TOYOTA_23 == CanApp.getCanBusType()
		|| AutoCanBusType.eCBT_BNR_TOYOTA_23_NOCD == CanApp.getCanBusType()) {
			return MenuNoEq;
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_MID
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_HIGH){
			return Menu12Crown;
		}
		if(AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_LOW == CanApp.getCanBusType()){
			return Menu12Crown_Low;
		}
		return Menu;
	}

	public Decoder_bnr_Toyota12HG(Context mContext) {
		super(mContext);
		 
		
		air_obj = new AIR();
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_30
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_31) {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_2);
			air_obj.setVisibleID(VISIBLE_ID_2);
		}
		else {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
			air_obj.setVisibleID(VISIBLE_ID);
		}
		
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
	
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);
	
			
		mHandlerThread = new HandlerThread("quanjian");
		mHandlerThread.start();
		mloopHandler = new Handler(mHandlerThread.getLooper()){

			public void handleMessage(Message msg) {
				
				switch (msg.what) {
				case MS_SEND_CAR:
					SendCarType();
					break;
				case MS_ReqSWC:
					break;
				default:
					break;
				}
			};
		};
		if (mloopHandler != null) {
			mloopHandler.sendEmptyMessageDelayed(MS_SEND_CAR, 3000);
			//mloopHandler.sendEmptyMessageDelayed(MS_ReqSWC, 2000);
		}
		
		mRadarVedioView.SetRadarDisplay(2, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_LOW
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_MID
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_HIGH){
			//横屏12皇冠雷达显示出来
			mRadarVedioView.SetRadarDisplay(0, true);
		}
		
		initSetting();
		
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Raise_Toyota();
			mCanbusData.m_HavePSel = true;
		}
		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
//		new Thread(myRunnable).start();
		
	}

	@Override
	public void RequestData() {
		sendStringCmd("810101"); // connect cmd
		sendStringCmd("90023000");
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Raise_Toyota();
		}
		return mCanbusData;
	}

	private byte[] carinfoswc = null;
	private byte[] rocker = null;
	private byte[] airArr = null;
	
	public byte[] CutArrayHead(byte [] pData,int size )
	{
		byte tempData[]=new byte[size-1];
		 for(int i=1;i<size-1;i++) {
			 tempData[i-1]=pData[i];
		 }
		return tempData;
		
	}
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
//		Util.printfByteBuff(TAG, pData, size);
		
//		pData = CutArrayHead(pData,size);
		size = pData.length;
		switch (pData[0]) {
		case 0x1D:
		case 0x1E:
			ReadRadarInfo(pData, size);
			break;
		case 0x20:
			if (!Util.checkDiff(pData, carinfoswc, pData[1], 2)) {
				return false;
			}
			ReadSWCInfo(pData, size);
			carinfoswc = pData;
			break;
		case 0x24:
			ReadDoorInfo(pData, size);
			break;
		case 0x28:
//			Util.printfByteBuff(TAG, pData, size);
//			if (airArr != null) {
//				Util.printfByteBuff(TAG, airArr, size);
//			}
			
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			ReadAirInfo(pData, size);
			airArr = pData;
			mCanbusData.setRefreshType(CanBaseData.CanAirType);
			NotifyUI(mCanbusData, pData[0]);
			break;
		case 0x29:
			ReadAngleInfo(pData, size);
			break;
		case (byte) 0x30:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case (byte) 0x31:
			ReadEQValueInfo(pData, size);
			break;
		case (byte) 0x32:
			ReadEQCTRLInfo(pData, size);
			break;
		case (byte) 0x64:
			if( pData[3] == 0x01 ){
				ReadSWCInfo2(pData, size);
			}else {
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;
		case 0x60:
			readSystemModeInfo(pData, size);
			break;
		case 0x61:
		case 0x62:
			readCDInfo(pData, size);
			break;
		case 0x65:
			//雷克萨斯RX摇杆
			if (!Util.checkDiff(pData, rocker, pData[1], 2)) {
				return false;
			}
			ReadRockerInfo(pData, size);
			rocker = pData;
			break;
		
		
		}
		return false;
	}

	private void ReadEQValueInfo(byte[] pData, int size) {
		if (mCanbusData.m_bFad != (byte) Util.getData(pData[2], 4, 7)) {
			mCanbusData.m_bFad = (byte) Util.getData(pData[2], 4, 7);
		}

		if (mCanbusData.m_bBal != (byte) Util.getData(pData[2], 0, 3)) {
			mCanbusData.m_bBal = (byte) Util.getData(pData[2], 0, 3);
		}

		if (mCanbusData.m_bBass != (byte) Util.getData(pData[3], 4, 7)) {
			mCanbusData.m_bBass = (byte) Util.getData(pData[3], 4, 7);
		}

		if (mCanbusData.m_bTre != (byte) Util.getData(pData[3], 0, 3)) {
			mCanbusData.m_bTre = (byte) Util.getData(pData[3], 0, 3);
		}

		if (mCanbusData.m_bMid != (byte) Util.getData(pData[4], 4, 7)) {
			mCanbusData.m_bMid = (byte) Util.getData(pData[4], 4, 7);
		}

		if (mCanbusData.m_bAsl != (byte) Util.getData(pData[4], 0, 3)) {
			mCanbusData.m_bAsl = (byte) Util.getData(pData[4], 0, 3);
		}

		if (mCanbusData.m_bCurrVol != pData[5]) {
			mCanbusData.m_bCurrVol = pData[5];
		}
		if (mCanbusData.m_bPSel != (byte) Util.getData(pData[6], 4,5)) {
			mCanbusData.m_bPSel = (byte) Util.getData(pData[6], 4,5);
		}
		
//		if (mCanbusData.m_bSoundSwitch != (byte) Util.getData(pData[6], 0, 0)) {
//			mCanbusData.m_bSoundSwitch = (byte) Util.getData(pData[6], 0, 0);
//		}

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[0]);
	}

	public void goToOffset(int counter, int keyCode) {
		for (int i = 0; i < counter; i++) {
			PerformSWCKey(keyCode);
		}
	}

	// 车门数据有变化才刷新
	int old_door_data;

	private void ReadDoorInfo(byte[] pData, int size) {
		mCanbusData.m_bIG = (byte) Util.getData(pData[3], 1, 1);
		mDoorView.mRear = Util.getData(pData[2], 3, 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[2], 2, 7))
				mDoorView.RefreshWithoutTimeout();
		}
		old_door_data = Util.getData(pData[2], 2, 7);
	}

	private void ReadRockerInfo(byte[] pData, int size) {
		// 摇杆
		release_type = 1;
		if ((pData[3] & 0xff) == 1) {
			press_type = 1;
			handleRockerPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}
	
	private void handleRockerPress(int keycode){
		if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch (keycode) {
		case 0x01://上
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x02://右上
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x03://右
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04://右下
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x05://下
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x06://左下
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x07://左
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x08://左上
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x10://顺时针
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x11://逆时针
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
			//
		case 0x12:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x13:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x14:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x15:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
		}
	}
	
	private void ReadSWCInfo(byte[] pData, int size) {
		// 方控
		release_type = 1;
		if ((pData[3] & 0xff) == 1) {
			
			press_type = 1;
			handleSWCPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}
	
	private void ReadSWCInfo2(byte[] pData, int size) {
		// 方控
		if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
			return;
		}
		release_type = 1;
		if ((pData[3] & 0xff) == 1) {
			mbSWCLongPress = false;
			mSWCKeyIntervalTime = System.currentTimeMillis();
			mHandler.removeMessages(SWC_LONG_PRESS);
			press_type = 1;
			switch (pData[2] & 0xFF) {
			case 1:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				//PerformSWCKey(mCurrentSWCKeyCode);
				break;
			case 4:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_23_NOCD){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				}
				//PerformSWCKey(mCurrentSWCKeyCode);
				break;
			case 5:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				//PerformSWCKey(mCurrentSWCKeyCode);
				break;
			case 6:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				//PerformSWCKey(mCurrentSWCKeyCode);
				break;
			case 0x10:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x11:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x12:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x13:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x14:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
				//PerformSWCKey(mCurrentSWCKeyCode);
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x20:
				if (mCanbusData.m_bPAPower == 1) {
					gotoEq();
				}
				else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
					//PerformSWCKey(mCurrentSWCKeyCode);
				}
				
				break;
			default:
				break;
			}
			
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	private void gotoEq() {
		if (isAppTopRunning("com.hcn.autocan")) {
			if (CanApp.GetInstance().getActivity() != null) {
				((CanActivity) CanApp.GetInstance().getActivity())
				.switchFragment(Raise_ToyotaEQFragment.class
						.getName());
			}
			
		} else {
			Util.goToFragment(mServiceContext,
					Raise_ToyotaEQFragment.class.getName());
		}
	}
	
	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		if (pData[0] == 0x1E) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 5);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 5);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 5);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5], 5);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 5);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 5);
			mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 5);
			mFrontRadarView.mRearRight = getRadarLevel(pData[5], 5);

			if (Util.getData(pData[6], 7, 7) == 0) {
				mRadarVedioView.SetRadarDisplay(2, true);
			}
			else {
				if (AutoCanBusType.eCBT_BNR_TOYOTA_20 == CanApp.getCanBusType()
						|| mCanbusData.m_bHaveAVM == 1) {
					mRadarVedioView.SetRadarDisplay(2, true);
					
				}
				else {
					mRadarVedioView.SetRadarDisplay(0, true);
				}
				
			}
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[0]);
		}
		if (pData[0] == 0x1D) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 5);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 5);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 5);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 5);
			mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 5);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 5);
			mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 5);
			mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 5);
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
				level_temp = 1;
			} else if (radarData == 0) {
				level_temp = 8;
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
			} else if (radarData >= 27 && radarData <= 31) {
				level_temp = 1;
			}
			break;
		}

		return level_temp;
	}


	/**
	 * @param pData
	 * @param size
	 */
	float old_outdoor_data = 0;
	int temp_unit = 0;
	float step = 0.5f;

	private void ReadAirInfo(byte[] pData, int size) {
		LogUtil.i(TAG, "ReadAirInfo");
		air_obj.airPower(Util.getData(pData[2], 7, 7));
		// air_obj.ACMax(Util.getData(pData[2],5,5));
		air_obj.AC(Util.getData(pData[2], 6, 6));
		// air_obj.Sync(Util.getData(pData[2], 4, 4));

		if (Util.getData(pData[2], 5, 5) == 0) {
			air_obj.cycleMode(2);
		} else if (Util.getData(pData[2], 5, 5) == 1) {
			air_obj.cycleMode(1);
		}
	
		//air_obj.setNanoe(Util.getData(pData[2], 4, 4));
		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.frontDisFog(Util.getData(pData[2], 1, 1));
		//air_obj.frontDisFog(Util.getData(pData[2],0));
	
		air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
		
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3], 0, 3));
		temp_unit = Util.getData(pData[6], 0, 0); // 0 摄氏度 1 华氏度

	
		air_obj.setLeftTemp(getTemp(pData[4]));
		air_obj.setRightTemp(getTemp(pData[5]));
		
		//air_obj.SmallAuto(Util.getData(pData[6], 7));
		air_obj.rearDisFog(Util.getData(pData[6], 6));
		//air_obj.setAutoSwing(Util.getData(pData[6], 5));
		//air_obj.setEcon(Util.getData(pData[6], 4, 4));
		if (Util.getData(pData[6], 5) == 1) {
			air_obj.cycleMode(3);
		}
		
		
		
	
		float outdoorData = Util.get1byteToShort(pData[7]) * step - 40;

		if (outdoorData != old_outdoor_data) {
			mCanbusData.outdoortemp = getOutsideTemp(pData[7]);
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[0]);
			old_outdoor_data = outdoorData;
			return;
		}
		if(Util.isPort()){
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
					&& CanApp.air_show) {
		
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else{
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
					&& CanApp.air_show) {
		
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}
	}

	private String getTemp(byte data){
		String tmpString = " ";
		if (temp_unit == 0) {
			if ((data & 0xFF) == 0x00) {
				tmpString = "LOW";
			} else if ((data & 0xFF) == 0x1F) {
				tmpString = "HI";
			} else {
				float Temp = 0;
				if (Util.get1byteToShort(data) >= 0x21 &&
						Util.get1byteToShort(data) <= 0x26) {
					Temp = Util.get1byteToShort(data) * 0.5f - 1.5f;
					tmpString = String.format("%.1f", Temp) + "℃";
				} else if(Util.get1byteToShort(data) >= 0x01 && Util.get1byteToShort(data) <= 0x1D){
					Temp = (float) (17.5 + Util.get1byteToShort(data)
							* 0.5f);
					tmpString = String.format("%.1f", Temp) + "℃";
				}
				
			}
		}
		else {
			int Temp = 0;
			if ((data & 0xFF) == 0x00) {
				tmpString = "LOW";
			} else if ((data & 0xFF) == 0x1F) {
				tmpString = "HI";
			} else {
				if (Util.get1byteToShort(data) >= 0x21 &&
						Util.get1byteToShort(data) <= 0x26) {
					Temp = Util.get1byteToShort(data) + 23;
					tmpString = String.format("%d", Temp) + mServiceContext.getString(R.string.Fahrenheit);
				} else if(Util.get1byteToShort(data) >= 0x01 && Util.get1byteToShort(data) <= 0x1D){
					Temp = (Util.get1byteToShort(data) + 64);
					tmpString = String.format("%d", Temp) + mServiceContext.getString(R.string.Fahrenheit);
				}
			}
			
		}
		return tmpString;
	}
	
	private String getOutsideTemp(byte data){
		String tmpString = " ";
		
		float Temp = 0;
		if (Util.get1byteToShort(data) >= 0x0 &&
				Util.get1byteToShort(data) <= 0xB4) {
			Temp = Util.get1byteToShort(data) * 0.5f - 40f;
		}
		if (temp_unit == 0) {
			tmpString = String.format("%.1f", Temp) + mServiceContext.getString(R.string.Centigrade);
		}
		else {
			tmpString = String.format("%.1f", ((Temp*1.8f) + 32f)) + mServiceContext.getString(R.string.Fahrenheit);
		}
		
		return tmpString;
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
		case 0x81:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x02:
		case 0x82:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x03:
		case 0x84:
		case 0x14:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04:
		case 0x83:
		case 0x13:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x07:
		case 0x88:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x09:
			if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
		 		BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
			} 
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
//		case 0x0B:
//			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
//			break;
		case 0x86:// 上
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
			break;
		case 0x85:// 下
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
			break;
		case 0x15:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x87: // power 短按是静音 长按是power。
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
	
	

	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources()
				.getString(str_id);
	}

	/**
	 * 0到54 范围 -1 右 1 左 右视不显示轨迹
	 * 
	 * @param pData
	 */
	private void ReadAngleInfo(byte[] pData, int size) {
		if (mCanbusData.m_bHaveAVM == 0x01) {// 有全景不显示雷达
			CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char)0);
			return;
		}
		char eps = 0;
		int direction;
		int data;
		data = Util.get2byteToInt(pData[3], pData[2]);
		if (pData[3] > 5) {
			direction = -1;// right
			data = 0xFFF - Util.get2byteToInt(pData[3], pData[2]);
		} else {
			direction = 1; // left
		}
		if (data >= 380) {
			data = 380;
		}
		eps = (char) (data / 7);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, eps);
	}


	private void ReadEQCTRLInfo(byte[] pData, int size) {
		mCanbusData.m_bRearPANode = (byte) Util.getData(pData[2], 1);
		mCanbusData.m_bHaveAVM = (byte) Util.getData(pData[2], 2);// 有无全景
		mCanbusData.m_bInAVM = (byte) Util.getData(pData[2], 3);// 是否切入全景

		if(mCanbusData.m_bHaveAVM == 1){
			if(mCanbusData.m_bInAVM==1)
			{
				   
			handle360Video(true);
			}else
			{
			handle360Video(false);
			}
		}
		mCanbusData.m_bPAPower = (byte) Util.getData(pData[2], 6);
		if (Util.getData(pData[2], 6) == 0x01) {
			Menu[0][0] = R.drawable.can_eq;
		} else {
			Menu[0][0] = 0;
		}
		if (mCanbusData.m_bMute != (byte) Util.getData(pData[2], 7, 7)) {
			mCanbusData.m_bMute = (byte) Util.getData(pData[2], 7, 7);
			mCanbusData.setRefreshType(CanBaseData.CanEQType);
			NotifyUI(mCanbusData, pData[0]);
		}

		if (mCanbusData.m_bHaveAVM == 0x01) {// 有全景不显示雷达
			if (mRadarVedioView != null)
				mRadarVedioView.SetRadarDisplay(2, true);
		} else {
			if (mRadarVedioView != null)
				mRadarVedioView.SetRadarDisplay(0, true);
		}

	}

	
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
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
	
	}

	

	/**
	 * 
	 * @param srcCmd
	 *            所有数据
	 * @param cmd
	 *            真实数据字符串
	 * @param offset
	 */
	public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd,
			int offset, String charSet) {
		try {
			if (cmd.length() == 0 || cmd == null || srcCmd == null) {
				return;
			}
			byte[] tem = null;
			int temp = 0;
			int i = 0;
		 
			try {
				tem = new byte[cmd.getBytes(charSet).length];
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				tem = cmd.getBytes(charSet);
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
			if (tem.length > srcCmd.length - offset)
				temp = srcCmd.length - offset;
			else
				temp = tem.length;

			for (i = 0; i < temp; i++) {
				srcCmd[i + offset] = tem[i];

			}
			sendCmdToCan(srcCmd, srcCmd.length);
		} catch (Exception e) {
			// TODO: handle exception
			Log.i(TAG, e.getMessage());
		}
	}

	public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {

		byte[] tem = null;
		int temp = 0;
		int i = 0;
	 

		try {
			tem = new byte[cmd.getBytes("ISO-8859-1").length];
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			tem = cmd.getBytes("ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (tem.length > srcCmd.length - offset)
			temp = srcCmd.length - offset;
		else
			temp = tem.length;

		for (i = 0; i < temp; i++) {
			srcCmd[i + offset] = tem[i];

		}

		sendCmdToCan(srcCmd, srcCmd.length);
	}

	/**
	 * 
	 * @param srcCmd
	 *            所有数据
	 * @param cmd
	 *            真实数据字符串
	 * @param offset
	 */
	public void sendSrcCmdUTF8(byte[] srcCmd, String cmd, int offset) {

		byte[] tem = null;
		int temp = 0;
		int i = 0; 
		try {
			tem = new byte[cmd.getBytes("UTF-8").length];
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			tem = cmd.getBytes("UTF-8");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (tem.length > srcCmd.length - offset)
			temp = srcCmd.length - offset;
		else
			temp = tem.length;

		for (i = 0; i < temp; i++) {
			srcCmd[i + offset] = tem[i];

		}

		sendCmdToCan(srcCmd, srcCmd.length);
	}

	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		// TODO Auto-generated method stub
		super.ModeChangCallBack(curMode, arg1);
	}

	@Override
	public boolean RadioInfo() {
		return false;
	}

	private boolean curMute = false;

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		if (curMute != isMute) {
			curMute = isMute;
			if (curMute) {
				SendData(0x84, 0x0a, 1);
			} else {
				SendData(0x84, 0x0a, 0);
			}
		}
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub

		if (Util.isPort()
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_LOW
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_MID
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_HIGH
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_26
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_27
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_28
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_29
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_32
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_33) {
			return dealPortAir(v, event);
		}
		byte dataAir[] = new byte[7];
		dataAir[0] = (byte) 0xC7;
		dataAir[1] = (byte) 0x05;
		switch (v.getId()) {
		case R.id.air_set_air_off_on:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[2] = (byte) (dataAir[2] | 0x80);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[2] = (byte) (dataAir[2] & 0x7F);
			}
			break;

		case R.id.air_set_ac:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[2] = (byte) (dataAir[2] & 0xFD);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[2] = (byte) (dataAir[2] | 0x02);
			}
			break;

		case R.id.air_set_auto:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[2] = (byte) (dataAir[2] & 0xDF);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[2] = (byte) (dataAir[2] | 0x20);
			}
			break;
		case R.id.air_set_mode:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[2] = (byte) (dataAir[2] & 0xBF);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[2] = (byte) (dataAir[2] | 0x40);
			}
			break;
		case R.id.air_set_dual:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[3] = (byte) (dataAir[3] & 0xF7);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[3] = (byte) (dataAir[3] | 0x08);
			}
			break;

		case R.id.air_set_fornt_heat:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[2] = (byte) (dataAir[2] & 0xEF);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[2] = (byte) (dataAir[2] | 0x10);
			}
			break;
		case R.id.air_set_back_heat:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[3] = (byte) (dataAir[3] & 0xFB);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[3] = (byte) (dataAir[3] | 0x04);
			}
			break;
		case R.id.air_set_cycle_btn:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[4] = (byte) (dataAir[4] & 0xFE);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[4] = (byte) (dataAir[4] | 0x01);
			}
			break;

		case R.id.air_set_fan_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[3] = (byte) (dataAir[3] & 0x0D);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[3] = (byte) (dataAir[3] | 0x02);
			}
			break;
		case R.id.air_set_fan_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[3] = (byte) (dataAir[3] & 0xFE);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[3] = (byte) (dataAir[3] | 0x01);
			}
			break;
		case R.id.air_set_left_t_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[5] = (byte) (dataAir[5] & 0x0D);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[5] = (byte) (dataAir[5] | 0x02);
			}
			break;
		case R.id.air_set_left_t_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[5] = (byte) (dataAir[5] & 0xFE);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[5] = (byte) (dataAir[5] | 0x01);
			}
			break;
		case R.id.air_set_right_t_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[6] = (byte) (dataAir[6] & 0xFD);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[6] = (byte) (dataAir[6] | 0x02);
			}
			break;
		case R.id.air_set_right_t_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[6] = (byte) (dataAir[6] & 0xFE);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[6] = (byte) (dataAir[6] | 0x01);
			}
			break;
			
		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(dataAir, dataAir.length);
			dataAir = null;
		}

		return super.callBackOnTouch(v, event);
	}

	public boolean dealPortAir(View v, MotionEvent event) { 
		byte cmdByte[] = new byte[4];
		cmdByte[0] = (byte) 0xE0;
		cmdByte[1] = (byte) 0x02;
		switch (v.getId()) {
		case R.id.air_set_air_off_on:
			cmdByte[2] = 0x01;
			break;
		case R.id.air_set_ac:
			cmdByte[2] = 0x17;
			break;
		case R.id.air_set_auto:
			cmdByte[2] = 0x15;
			break;
		case R.id.air_set_dual:
			cmdByte[2] = 0x10;
			break;
		case R.id.air_set_left_heat:
			cmdByte[2] = 0x0B;
			break;
		case R.id.air_set_right_heat:
			cmdByte[2] = 0x0D;
			break;
		case R.id.air_set_fornt_heat:
			cmdByte[2] = 0x12;
			break;
		case R.id.air_set_back_heat:
			cmdByte[2] = 0x14;
			break;

		case R.id.air_set_cycle_btn:
			cmdByte[2] = 0x19;
			break;
		case R.id.air_set_fan_add:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_30
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_31) {
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x38;
					cmdByte[3] = (byte) (air_obj.getWind_level() + 1);
					sendCmdToCan(cmdByte, cmdByte.length);
					return super.callBackOnTouch(v, event);
				}
				
			}
			else {
				cmdByte[2] = 0x0A;
			}
			
			break;
		case R.id.air_set_fan_dec:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_30
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_31) {
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x38;
					if (air_obj.getWind_level() <= 1) {
						cmdByte[3] = (byte) (0);
					}
					else {
						cmdByte[3] = (byte) (air_obj.getWind_level() - 1);
					}
					
					sendCmdToCan(cmdByte, cmdByte.length);
					return super.callBackOnTouch(v, event);
				}
				
			}
			else {
				cmdByte[2] = 0x09;
			}
			
			break;
		case R.id.air_set_left_t_add:
			cmdByte[2] = 0x03;
			break;
		case R.id.air_set_left_t_dec:
			cmdByte[2] = 0x02;
			break;
		case R.id.air_set_right_t_add:
			cmdByte[2] = 0x05;
			break;
		case R.id.air_set_right_t_dec:
			cmdByte[2] = 0x04;
			break;
		case R.id.air_set_left_chair_wind:
			cmdByte[2] = 0x0c;
			break;
		case R.id.air_set_right_chair_wind:
			cmdByte[2] = 0x0e;
			break;
		case R.id.air_set_max_front:
			cmdByte[2] = 0x12;
			break;
		case R.id.air_set_wind_auto:
			cmdByte[2] = 0x28;
			break;
		case R.id.air_set_nanoe:
			cmdByte[2] = 0x11;
			break;
		case R.id.air_set_wind_up_down:
			cmdByte[2] = 0x21;
			break;
		case R.id.air_set_wind_pall_down:
			cmdByte[2] = 0x20;
			break;
		case R.id.air_set_wind_palle:
			cmdByte[2] = 0x07;
			break;
		case R.id.air_set_wind_down:
			cmdByte[2] = 0x08;
			break;
		case R.id.air_set_auto_swing:
			cmdByte[2] = 0x1A;
			break;
		case R.id.air_set_wind_mode:
			cmdByte[2] = 0x24;
			break;
		}
		
		if (event.getAction() == MotionEvent.ACTION_UP) {
			cmdByte[3] = 0x00;
		} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
			cmdByte[3] = 0x01;
		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}

		return super.callBackOnTouch(v, event);
	}
	
	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		// acc 上电时，发送时间信息。
		if (AccOn == 1) {
//		 	
		}
	}

	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		// sendTimeInfo();
	}

	
	private void SendCarType(){
		if (Util.isPort()) {
			if (AutoCanBusType.eCBT_BNR_TOYOTA_23 == CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_BNR_TOYOTA_23_NOCD == CanApp.getCanBusType()) {
				sendStringCmd("E20124");
			} else if (AutoCanBusType.eCBT_BNR_TOYOTA_24 == CanApp.getCanBusType()) {
				sendStringCmd("E20125");
			}  else if (AutoCanBusType.eCBT_BNR_TOYOTA_25 == CanApp.getCanBusType()) {
				sendStringCmd("E20126");
			} else if (AutoCanBusType.eCBT_BNR_TOYOTA_30 == CanApp
					.getCanBusType()) {
				sendStringCmd("E20140");
			} else if (AutoCanBusType.eCBT_BNR_TOYOTA_31 == CanApp
					.getCanBusType()) {
				sendStringCmd("E20141");
			} 
			if (mloopHandler != null) {
				mloopHandler.removeMessages(MS_SEND_CAR);
				mloopHandler.sendEmptyMessageDelayed(MS_SEND_CAR, 3000);
			}
			return;
		}
		
		//雷克萨斯 横竖屏相同
		if (AutoCanBusType.eCBT_BNR_TOYOTA_26 == CanApp
				.getCanBusType()) {
			sendStringCmd("E20120");
		} else if (AutoCanBusType.eCBT_BNR_TOYOTA_27 == CanApp
				.getCanBusType()) {
			sendStringCmd("E20121");
		} else if (AutoCanBusType.eCBT_BNR_TOYOTA_28 == CanApp
				.getCanBusType()) {
			sendStringCmd("E20130");
		} else if (AutoCanBusType.eCBT_BNR_TOYOTA_29 == CanApp
				.getCanBusType()) {
			sendStringCmd("E20131");
		}else if (AutoCanBusType.eCBT_BNR_TOYOTA_32 == CanApp
				.getCanBusType()) {
			sendStringCmd("E20150");
		} else if (AutoCanBusType.eCBT_BNR_TOYOTA_33 == CanApp
				.getCanBusType()) {
			sendStringCmd("E20151");
		}
		//
		if (AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_LOW == CanApp.getCanBusType()) {
			sendStringCmd("E20124");
		} else if (AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_MID == CanApp.getCanBusType()) {
			sendStringCmd("E20125");
		}  else if (AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_HIGH == CanApp.getCanBusType()) {
			sendStringCmd("E20126");
		} 
		if (mloopHandler != null) {
			mloopHandler.removeMessages(MS_SEND_CAR);
			mloopHandler.sendEmptyMessageDelayed(MS_SEND_CAR, 3000);
		}
	}
	
	byte carTypeData[];
	public Runnable myRunnable = new Runnable() {
		@Override
		public void run() {
			try {
				Thread.sleep(200);
				sendStringCmd("810101"); // connect cmd
				Thread.sleep(200);
				sendStringCmd("90023000");
				
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	};

	public void sendStringCmd(String str) {
		byte[] cmdArr = null;
		cmdArr = ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
	}
	/**
	 * 如果有差异，则需子类复写实现跳转
	 */
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
	}
	
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_eq) {
			((CanActivity) canActivity)
			.switchFragment(Raise_ToyotaEQFragment.class
					.getName());
		}else if (imageID == R.drawable.can_air) {
			((CanActivity) canActivity)
			.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		//
		else if (imageID == R.drawable.can_setting) {
			((CanActivity) canActivity)
			.switchFragment(HW_SettingFragmet.class.getName());
		}
		else if (imageID == R.drawable.can_cd) {
			((CanActivity) canActivity)
			.switchFragment(FragmentCD_BNR_12CROWN.class.getName());
		}
	}
	
	Fragment_AirSetToyota mFragment_AirSetMondeo = null;
	public void OnShowFragment(BaseFragment fragment) {
		if (fragment instanceof Fragment_AirSetToyota) {
			mFragment_AirSetMondeo = (Fragment_AirSetToyota) fragment;
		}
	}
	
 

	
	//setting
		public ArrayList<IMenuItem> getMenuItemList() {
			return allMenu;
		}
		
		ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
		IMenuItem menuSetting = new MenuItem();
		
		ISettingItem item_system_mode = new SettingItem();
		
		private void initSetting() {
			item_system_mode.setItemTitle(getStr(R.string.setting_system_mode));
			String str_system_mode[][] = {
					{ getStr(R.string.post_installed_host), getStr(R.string.original_host) },
					{ "E30100", "E30101" } };
			item_system_mode.setItemDialogStr(str_system_mode);
			
			settingList.clear();

			settingList = addToSettingItem(settingList, item_system_mode);
			
			menuSetting.setMenuTitle("setting");
			menuSetting.setSettingItem(settingList);
			allMenu = addToMenu(allMenu, menuSetting);
		}
		
		private void readSystemModeInfo(byte[] pData, int size){
			
			item_system_mode.setItemIndex(pData[2]);
			
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
		}
		
		private void readCDInfo(byte[] pData, int size){
			
			if(pData[0] == 0x61){
				mCanbusData.disk1Status = Util.getData(pData[2], 0);
				mCanbusData.disk2Status = Util.getData(pData[2], 1);
				mCanbusData.disk3Status = Util.getData(pData[2], 2);
				mCanbusData.disk4Status = Util.getData(pData[2], 3);
				mCanbusData.disk5Status = Util.getData(pData[2], 4);
				mCanbusData.disk6Status = Util.getData(pData[2], 5);
				//
				mCanbusData.diskState = Util.getData(pData[3], 4, 7);
				mCanbusData.errStatus = Util.getData(pData[3], 0, 3);
				mCanbusData.currentDisk = Util.getData(pData[4], 0, 3);
			}
			
			if(pData[0] == 0x62){
				if(pData[2] > 0x00 && pData[2] <=0x03){
				//	mICBMManager.request(AppMode.AUX);
				}
				
				if(pData[2] == 0x02){
					mCanbusData.currentDisk = Util.getData(pData[4], 0, 3);
					mCanbusData.repeatState = Util.getData(pData[5], 4, 7);
					mCanbusData.randomState = Util.getData(pData[5], 0,3);
					mCanbusData.totalSong = Util.get2byteToInt(pData[7], pData[6]);
					mCanbusData.currentSong = Util.get2byteToInt(pData[9], pData[8]);
					mCanbusData.currentTimeH = pData[13]&0xFF;
					mCanbusData.currentTimeM = pData[14]&0xFF;
					mCanbusData.currentTimeS = pData[15]&0xFF;
				}

			}
			
			mCanbusData.setRefreshType(CanBaseData.CanCDType);
			NotifyUI(mCanbusData, pData[1]);
		}
}
