package com.hcn.autocan.hiworld.Roewe;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.os.RemoteException;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;


import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.CanActivity;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.base.CanDataBaseDecorder.BTinfo2;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import com.hcn.common.*;
import static android.carsource.McuConstant.*;
public class Roewe17ZSDecoder extends CanDataBaseDecorder{

	private Context mContext;
	CanbusData_Roewe mCanbusData = null;
	
	private byte[] curAirData = new byte[14];
	private final String TAG = "HW_ROEWE_17ZS";
	
	int[][] menu = { { R.drawable.can_setting, R.string.main_canset},
			{ R.drawable.can_info, R.string.main_carinfo } };
	
	private boolean isHandleSwcPress = true;
	public static final String ACTION_OPRATE_SCREEN = "ACTION_OPRATE_SCREEN";
	public static final String KEY_VALUE_OPRATE_SCREEN = "KEY_VALUE_OPRATE_SCREEN";
	private int mCurMinute = -1;
	private RadarOnClick mRadarOnClick = null;

	//空调
	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;
	
	public Roewe17ZSDecoder(Context mContext) {
		super(mContext);
		this.mContext = mContext;
		// TODO Auto-generated constructor stub
		mCanbusData = new CanbusData_Roewe();
		air_obj=new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_DATONG_T60){
			air_obj.windLevelMax(8);
		} else {
			air_obj.windLevelMax(6);
		}
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_DATONG_T60_EN){
            mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
			mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
				@Override
				public void OnTouch(View v, MotionEvent event) {
					switch(event.getAction())
					{
						case MotionEvent.ACTION_DOWN:
							layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
							layout_360_ctrl.setVisibility(View.VISIBLE);
							layout_360_ctrl=null;
							ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
							camera_close.setVisibility(View.VISIBLE );
							camera_close=null;
							imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
							imgv.setVisibility(View.GONE);

							Button btn_temp;

							if(mCanbusData.getRev_status()==1) //倒挡时，切视角是 后视角
							{
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
								btn_temp.setVisibility(View.VISIBLE );
								btn_temp.setText(R.string.hw_qic_rear);

								LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(150,60);
								lp.topMargin=100;
								btn_temp.setLayoutParams(lp);

								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
								btn_temp.setVisibility(View.GONE );
							}else  //非倒挡时 是前视角
							{
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
								btn_temp.setVisibility(View.VISIBLE );
								btn_temp.setText(R.string.hw_qic_front);

								LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(150,60);
								lp.topMargin=100;
								btn_temp.setLayoutParams(lp);


								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
								btn_temp.setVisibility(View.GONE );
							}

							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
							btn_temp.setVisibility(View.GONE );

							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
							btn_temp.setText(R.string.hw_qic_vision);

							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
							btn_temp.setText(R.string.hw_qic_left);

							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
							btn_temp.setText(R.string.hw_qic_right);

							btn_temp=null;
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
		}
		
		initSetting();
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		return menu;
	}
	
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		if (imageID == R.drawable.can_setting) {  
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		/*
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetToyota.class.getName());
		}
		if( imageID == R.drawable.can_onstar)
		{ 
			canActivity.switchFragment(GMOnstarFragment_Bnr.class.getName());
		}
		*/
		if( imageID == R.drawable.can_info)
		{ 
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
		/*
		if( imageID == R.drawable.can_tpms)
		{ 
			canActivity.switchFragment(Bnr_GMTPMSFragment.class.getName());
		}
		*/
	}
	
	@Override
	public void RequestData() {
		byte[] requestData=new byte[5];
		requestData[0] = 0x03;
		requestData[1] = 0x6A;
		requestData[2] = (byte) 0x05;
		requestData[3] = (byte) 0x01;
		requestData[4] = (byte) 0x00;
		sendCmdToCan(requestData, requestData.length);
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Roewe();
		}
		return mCanbusData;
	}

	private byte [] rightVArr=null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[1]){
		case 0x11:
			mCanbusData.setRev_status(Util.getData(pData[2], 2, 2));
			if ((pData[5] & 0xff) == 1) {
				handleSWCPress(pData[4] & 0xFF);
			} else {
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			ReadAngleInfo(pData, size);
			break;
		case 0x21:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_DATONG_T60 ||
					CanApp.getCanBusType()  == AutoCanBusType.eCBT_HW_DATONG_T60_EN) {
				if ((pData[3] & 0xff) == 1) {
					handlePanelPress(pData[2] & 0xFF);
				} else {
					handleSWCRelease(mCurrentSWCKeyCode);
				}
			}
			break;
		case 0x22:
			readKnobInfo(pData, size);
			break;
		case 0x12:
			ReadDoorInfo(pData[4], size);
			break;
		case 0x31:
			ReadAirInfo(pData, size);
			break;
		case 0x41:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_ZS){
				ReadRadarInfo(pData, size);
			}
			break;
		case (byte) 0xF0:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case (byte)0x32:
			readSpeedRotation(pData, size);
			break;
		case 0x78:
			readSettingInfo(pData, size);
			break;
		case 0x13:
			ReadCarMsg(pData, size);
			break;
		case (byte) 0xE8:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_DATONG_T60_EN){
				if(!Util.checkDiff(pData,rightVArr,pData[0],2)){
					return false;
				}
				Read360Info(pData,size);
				rightVArr=pData;
			}
			break;
			
		}
		NotifyUI(mCanbusData, 0);
		return false;
	}

	private int preKnobVol = 0;
	private int preKnobSel = 0;
	private void readKnobInfo(byte[] pData, int size){
		if(pData[2] == 0x01){//vol
			int temp = pData[3] - preKnobVol;
			preKnobVol = pData[3];
			if(temp > 0){
				for(int i=0; i<temp; i++)
					PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
			}else if(temp < 0){
				temp = -temp;
				for(int i=0; i<temp; i++)
					PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			}else
				return;
		}
		if(pData[2] == 0x02){//select
			int temp = pData[3] - preKnobSel;
			preKnobSel = pData[3];
			if(temp > 0){
				for(int i=0; i<temp; i++)
					PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CCW);
			}else if(temp < 0){
				temp = -temp;
				for(int i=0; i<temp; i++)
					PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CW);
			}else
				return;
		}
	}
	
	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		if (mCurrentSWCKeyCode != 0) {
			return;
		}
		isHandleSwcPress = true;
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
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x04: 
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP; 
			break;

		case 0x05:// wc接电话
			if(CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_RT_15){
				if ( BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
			}else{
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
			}
			
			break;
		case 0x06:// wc
			if(CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_360){
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				}else if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x09:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x0B:// Source
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0D:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0E:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0F:
			if(CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_550_6_11_13 ||
					CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_550_6_13_15 ){
					//||CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_6_13_18){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			} else {
			    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			}
			break;
		case 0x10:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			break;
		case 0x17:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		
		case 0x18:// fuction:custom
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x40://一键呼叫
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			break;
		

		}
	}

	public void handlePanelPress(int keycode) {
		// TODO Auto-generated method stub
		if (mCurrentSWCKeyCode != 0) {
			return;
		}
		isHandleSwcPress = true;
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x09:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x10:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x20:
		case 0x25:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x2B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x4B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x2D:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x37:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x45:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x46:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		}
	}
	
	@Override
	public void handleSWCRelease(int keycode) {
		// TODO Auto-generated method stub
		Log.e(TAG, "handleSWCRelease");
		if (mCurrentSWCKeyCode == 0) {
			return;
		}

		if (!isHandleSwcPress) {
			return;
		}

		Intent it = null;
		ComponentName cn = null;
		if (!mbSWCLongPress) {
			if (mCurrentSWCKeyCode == 10000) {
				 PerformSWCKey(K_BACKLIGHT);

			} else if (mCurrentSWCKeyCode == 10001) {
				PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
			} else if (mCurrentSWCKeyCode == 10002) {
				Util.startAPP(mServiceContext,"com.hcn.autofilemanager","com.hcn.autofilemanager.LauncherActivity");
			} else if (mCurrentSWCKeyCode == 10003) {
				PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
			} else if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) {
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
		switch (mCurrentSWCKeyCode) {
		case OpandoraKeyIndex.KEY_MUTE:
			PerformSWCKey(OpandoraKeyIndex.KEY_MODE);
			break;
		default:
			break;
		}
		mSWCKeyIntervalTime = System.currentTimeMillis();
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
	
	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_ZS){
			Time t = new Time();
			t.setToNow();
			if (mCurMinute != t.minute) {
				mCurMinute = t.minute;
				SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
			}
		}
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

		byte[] pData = new byte[100];
		int len = 0;

		switch (wParam) {
		case canBusSendTimeSetData:
			pData[0] = 0x0A;
			pData[1] = (byte) 0xCB;
			Time t = new Time();
			t.setToNow();
			pData[3] = (byte) t.hour; // // 0-23
			pData[4] = (byte) t.minute;
			ContentResolver cv = mServiceContext.getContentResolver();
			String strTimeFormat = android.provider.Settings.System.getString(
					cv, android.provider.Settings.System.TIME_12_24);
			if (strTimeFormat != null && strTimeFormat.equals("24")) {
				pData[7] = 0x01;
			} else {
				pData[7] = 0x00;
			}
			len = 11;
			break;
		}
		if (len == 0) {
			return false;
		}
		sendCmdToCan(pData, len);

		return false;
	}
	
	//
	private void ReadAirInfo(byte[] pData, int size) {

		air_obj.airPower(Util.getData(pData[2], 6, 6));
		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[3], 2));
		air_obj.AC(Util.getData(pData[3], 6));
		if( Util.getData(pData[3], 4) == 1){
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}
		air_obj.rearDisFog(Util.getData(pData[4], 5));
		air_obj.frontDisFog(Util.getData(pData[4], 4));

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
		case 0x0C:// 吹前窗吹脚
			air_obj.windMode(MyContants.WM_UP_DOWN);
			break;
		}
		air_obj.windLevel(pData[7] & 0xff);
		if ((pData[8] & 0xff) == 0xFF) {
			//mAirView.mRightTemperature = mAirView.mLeftTemperature = 0xFF;
			air_obj.setLeftTemp("HI");
			air_obj.setRightTemp("HI");
		} else if ((pData[8] & 0xff) == 0xFE) {
			air_obj.setRightTemp("LO");
			air_obj.setLeftTemp("LO");
		} else {
			air_obj.setLeftTemp( (pData[8] & 0xff) * 0.5f + getStr(R.string.Centigrade) );
			air_obj.setRightTemp((pData[8] & 0xff) * 0.5f + getStr(R.string.Centigrade) );
		}

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_DATONG_T60){
			if((pData[13] & 0xFF) == 0x00 || (pData[13] & 0xFF) == 0xFF){
				mCanbusData.outdoortemp = "";
			}else{
				float outerTemp = (float) (((pData[13] & 0xFF) - 0x00) * 0.5 - 40);
				mCanbusData.outdoortemp = outerTemp + " ℃";
			}
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		}

		byte[] currentData = new byte[14];
		System.arraycopy(pData, 0, currentData, 0, 13);
		curAirData = currentData;

		if ((air_obj.getPowerFlag()== 1 || air_obj.getWind_level()>0)
				&& CanApp.air_show ) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}

		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[1]);
	}
	
	private void ReadAngleInfo(byte[] pData, int size) {
		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((pData[8] & 0xFF) << 8) + (pData[9] & 0xFF));
		// short tmpdata = 100;
		Log.e(TAG, "tmpdata:" + tmpdata);
		if (tmpdata > 0) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 0x021C);
		} else {
			direction = 1;
			eps = (int) ((-tmpdata * 54.0) / 0x021C);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}
	
	private int[] doorValues = new int[6]; 
	private void ReadDoorInfo(byte pData, int size) {

		int[] doorInfos = new int[6];
		mDoorView.mFrontLeft = doorInfos[0]= Util.getData(pData, 7, 7);
		mDoorView.mFrontRight =doorInfos[1] = Util.getData(pData, 6, 6);
		mDoorView.mRearLeft = doorInfos[2] = Util.getData(pData, 5, 5);
		mDoorView.mRearRight = doorInfos[3] = Util.getData(pData, 4, 4);
		mDoorView.mRear = doorInfos[4]= Util.getData(pData, 3, 3);
		mDoorView.mFront = doorInfos[5] = Util.getData(pData, 2, 2);

		Log.e(TAG, "mFrontLeft:" + mDoorView.mFrontLeft);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		Log.e(TAG, "nIsHasOneOpen:" + nIsHasOneOpen);
		if (!Arrays.equals(doorValues, doorInfos)) {
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		doorValues = doorInfos;
		
		if(myCarInfoList==null)
		{
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}

		if (CanApp.getCanBusType() != AutoCanBusType.eCBT_HW_DATONG_T60) {
			item_belt_left.setTitle(getStr(R.string.raise_left_belt));
			item_belt_left.setValue(Util.getData(pData, 1)==1?getStr(R.string.belt_ok):getStr(R.string.belt_no));
			if(!myCarInfoList.contains(item_belt_left)) {
				myCarInfoList.add(item_belt_left);
			}

			item_belt_right.setTitle(getStr(R.string.raise_right_belt));
			item_belt_right.setValue(Util.getData(pData, 0)==1?getStr(R.string.belt_ok):getStr(R.string.belt_no));
			if(!myCarInfoList.contains(item_belt_right)) {
				myCarInfoList.add(item_belt_right);
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}
	
	private void ReadRadarInfo(byte[] pData, int size) {
			mRadarVedioView.mRearLeft = 8 - (pData[2] & 0xFF);
			mRadarVedioView.mRearMidLeft = 8 - (pData[3] & 0xFF);
			mRadarVedioView.mRearMidRight = 8 - (pData[4] & 0xFF);
			mRadarVedioView.mRearRight = 8 - (pData[5] & 0xFF);
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshWithoutTimeout();
		}
	}
	
	//设置
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}
	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();
	
	ISettingItem item0 = new SettingItem();
	ISettingItem item1 = new SettingItem();
	ISettingItem item2 = new SettingItem();
	ISettingItem item3 = new SettingItem();
	ISettingItem item4 = new SettingItem();
	ISettingItem item5 = new SettingItem();
	ISettingItem item6 = new SettingItem();
	ISettingItem item7 = new SettingItem(); //钥匙解锁
	ISettingItem item8 = new SettingItem(); //无钥匙解锁
	ISettingItem item9 = new SettingItem(); //车辆上锁反馈
	ISettingItem item10 = new SettingItem(); //360环视车辆起步
	ISettingItem item11 = new SettingItem(); //360环视低速打转向灯

	private void initSetting() {
		item0.setItemTitle(getStr(R.string.rs_cherry_FollowHome));
		String str0[][] = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "047e0d000100", "047e0d000101" } };
		item0.setItemDialogStr(str0);

		item1.setItemTitle(getStr(R.string.MGGS_VehicleFindingIndicator));
		String str1[][] = {
				{ getStr(R.string.hw_gm_light_only), getStr(R.string.hw_gm_light_speaker) },
				{ "047e0d000200", "047e0d000201" } };
		item1.setItemDialogStr(str1);
		
		item2.setItemTitle(getStr(R.string.turn_to_feel));
		String str2[][] = {
				{ getStr(R.string.bnr_ford_normalvolume), getStr(R.string.hw_bk_comfort), getStr(R.string.hw_cq_sport) },
				{ "047e0d000300", "047e0d000301", "047e0d000302" } };
		item2.setItemDialogStr(str2);
		
		item3.setItemTitle(getStr(R.string.RCheryAutoLock));
		String str3[][] = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "047e0d000500", "047e0d000501" } };
		item3.setItemDialogStr(str3);
		
		item4.setItemTitle(getStr(R.string.HWN_AccOffAutoUnlock));
		String str4[][] = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "047e0d000600", "047e0d000601" } };
		item4.setItemDialogStr(str4);
		
		item5.setItemTitle(getStr(R.string.bnr_gz_follow_home));
		String str5[][] = {
				{ getStr(R.string.lighting_time_30s), getStr(R.string.lighting_time_60s), getStr(R.string.lighting_time_90s) },
				{ "047e0d000700", "047e0d000701","047e0d000702"  } };
		item5.setItemDialogStr(str5);
		
		item6.setItemTitle(getStr(R.string.bnr_jp_beep_ctrl));
		String str6[][] = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "047e0d000400", "047e0d000401" } };
		item6.setItemDialogStr(str6);

		item7.setItemTitle(getStr(R.string.key_unlock));
		String str7[][] = {
				{ getStr(R.string.eq_all_passengers), getStr(R.string.eq_driver) },
				{ "047e0d000900", "047e0d000901" } };
		item7.setItemDialogStr(str7);

		item8.setItemTitle(getStr(R.string.car_no_key_unlock));
		String str8[][] = {
				{ getStr(R.string.eq_all_passengers), getStr(R.string.eq_driver) },
				{ "047e0d000A00", "047e0d000A01" } };
		item8.setItemDialogStr(str8);

		item9.setItemTitle(getStr(R.string.car_locked_inform));
		String str9[][] = {
				{ getStr(R.string.car_blow), getStr(R.string.flash_light), getStr(R.string.car_blow_and_lighting)  },
				{ "047e0d000800", "047e0d000801", "047e0d000802" } };
		item9.setItemDialogStr(str9);

		item10.setItemTitle(getStr(R.string.look_around_vehicle_start));
		String str10[][] = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "047e0d000B00", "047e0d000B01" } };
		item10.setItemDialogStr(str10);

		item11.setItemTitle(getStr(R.string.turn_signal_at_low_speed));
		String str11[][] = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "047e0d000C00", "047e0d000C01" } };
		item11.setItemDialogStr(str11);
		
		settingList.clear();
		settingList = addToSettingItem(settingList, item6);
		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}
	
	private void readSettingInfo(byte[] pData, int size){
		settingList.clear();
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ROEWE_ZS){
			settingList = addToSettingItem(settingList, item6);
			if(Util.getData(pData[4], 0) == 1)
				settingList = addToSettingItem(settingList, item0);
			if(Util.getData(pData[4], 1) == 1)
				settingList = addToSettingItem(settingList, item1);
			if(Util.getData(pData[4], 2) == 1)
				settingList = addToSettingItem(settingList, item2);
			if(Util.getData(pData[4], 3) == 1)
				settingList = addToSettingItem(settingList, item3);
			if(Util.getData(pData[4], 4) == 1)
				settingList = addToSettingItem(settingList, item4);
			if(Util.getData(pData[4], 5) == 1)
				settingList = addToSettingItem(settingList, item5);
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_DATONG_T60){
			if(Util.getData(pData[4], 0) == 1)
				settingList = addToSettingItem(settingList, item0);
			if(Util.getData(pData[4], 1) == 1)
				settingList = addToSettingItem(settingList, item1);
			if(Util.getData(pData[4], 3) == 1)
				settingList = addToSettingItem(settingList, item3);
			if(Util.getData(pData[4], 4) == 1)
				settingList = addToSettingItem(settingList, item4);
			if(Util.getData(pData[4], 5) == 1)
				settingList = addToSettingItem(settingList, item5);
			if(Util.getData(pData[4], 6) == 1)
				settingList = addToSettingItem(settingList, item7);
			if(Util.getData(pData[4], 7) == 1)
				settingList = addToSettingItem(settingList, item8);
			if(Util.getData(pData[5], 0) == 1)
				settingList = addToSettingItem(settingList, item9);
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_DATONG_T60_EN){
			if(Util.getData(pData[4], 0) == 1)
				settingList = addToSettingItem(settingList, item0);
			if(Util.getData(pData[4], 1) == 1)
				settingList = addToSettingItem(settingList, item1);
			if(Util.getData(pData[4], 3) == 1)
				settingList = addToSettingItem(settingList, item3);
			if(Util.getData(pData[4], 4) == 1)
				settingList = addToSettingItem(settingList, item4);
			if(Util.getData(pData[4], 5) == 1)
				settingList = addToSettingItem(settingList, item5);
			if(Util.getData(pData[4], 6) == 1)
				settingList = addToSettingItem(settingList, item7);
			if(Util.getData(pData[5], 0) == 1)
				settingList = addToSettingItem(settingList, item9);
			if(Util.getData(pData[5], 1) == 1)
				settingList = addToSettingItem(settingList, item10);
			if(Util.getData(pData[5], 2) == 1)
				settingList = addToSettingItem(settingList, item11);
		}

		item0.setItemIndex(Util.getData(pData[9], 0));
		item1.setItemIndex(Util.getData(pData[9], 1));
		item2.setItemIndex(Util.getData(pData[9], 2, 3));
		item3.setItemIndex(Util.getData(pData[9], 4));
		item4.setItemIndex(Util.getData(pData[9], 5));
		item5.setItemIndex(Util.getData(pData[9], 6, 7));
		item7.setItemIndex(Util.getData(pData[10], 0));
		item8.setItemIndex(Util.getData(pData[10], 1));

		item9.setItemIndex(Util.getData(pData[10], 2, 3));
		item10.setItemIndex(Util.getData(pData[10], 4));
		item11.setItemIndex(Util.getData(pData[10], 5));
		
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	ICarInfoItem item_instant_oil = new CarInfoItem();
	ICarInfoItem item_total_trip = new CarInfoItem();
	private void ReadCarMsg(byte[] pData, int size) {
		if (pData[0] == 0x13) {
			if(myCarInfoList==null){
				myCarInfoList=new ArrayList<ICarInfoItem>();
			}

			item_instant_oil.setTitle(getStr(R.string.djgm_instant_oil));
			item_instant_oil.setValue(Util.get4byteToInt(pData[0], pData[1],pData[2], pData[3]) + "");
			if(!myCarInfoList.contains(item_instant_oil)) {
				myCarInfoList.add(item_instant_oil);
			}

			item_total_trip.setTitle(getStr(R.string.raise_total_trip));
			item_total_trip.setValue(Util.get3byteToInt(pData[4], pData[5],pData[6]) + "");
			if(!myCarInfoList.contains(item_total_trip)) {
				myCarInfoList.add(item_total_trip);
			}
		}
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void Read360Info(byte[] pData, int size) {
		// TODO Auto-generated method stub

		mCanbusData.setStatus_360(pData[5]);

		if(mCanbusData.getStatus_360()==0){
			handle360Video(false);
		}else if(mCanbusData.getStatus_360()==1){
			handle360Video(true);
		}

	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);
		if (iSettingItem.getItemTitle().equals(
				getStr(R.string.bnr_jp_beep_ctrl))) {
			item6.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
	}
	
	//信息
	ArrayList<ICarInfoItem> myCarInfoList =null;
	public ArrayList<ICarInfoItem> getCarInfoList()
	{
		return myCarInfoList;
	}
	ICarInfoItem item_belt_left = new CarInfoItem(); 
	ICarInfoItem item_belt_right = new CarInfoItem(); 
	ICarInfoItem item_speed = new CarInfoItem();
	ICarInfoItem item_rotation = new CarInfoItem();
	
	private void readSpeedRotation(byte[] pData, int size){
		if(myCarInfoList==null){
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}
			
		item_rotation.setTitle(getStr(R.string.rotational_speed));
		item_rotation.setValue(Util.get2byteToInt(pData[4], pData[5]) + "");
		if(!myCarInfoList.contains(item_rotation)) {
		 	myCarInfoList.add(item_rotation); 
		}
		
		item_speed.setTitle(getStr(R.string.instant_speed));
		item_speed.setValue(Util.get2byteToInt(pData[6], pData[7])+"");
		if(!myCarInfoList.contains(item_speed)) {
		 	myCarInfoList.add(item_speed); 
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
		@Override

		public void OnClick(View v, int value, boolean fromUser) {

			byte [] cmdChange =new byte[4];
			cmdChange[0]= 0x02;
			cmdChange[1]=(byte) 0xF2;
			cmdChange[2]=0x10;

			switch (v.getId()) {
				case R.id.camera_change:
				break;
				case R.id.crtl_360_left:
					cmdChange[3]=0x06;
					break;
				case R.id.crtl_360_right:
					cmdChange[3]=0x05;
					break;
				case R.id.crtl_360_vision_set:
					cmdChange[3]=0x09;
					break;
				case R.id.crtl_360_rear:
					cmdChange[3]=0x08;
					break;
				case R.id.crtl_360_front:
					cmdChange[3]=0x07;
					break;
				case R.id.camera_close:
					handle360Video(false);
					break;
				default:
					break;
			}
			sendCmdToCan(cmdChange, cmdChange.length);
			cmdChange=null;
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private static final int DISMISS_ICON=2;
	private static final int SHOW_DIALOG=3;
	private static final int CHANG_BG=1;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch(msg.what)
		{
			case CHANG_BG:

				break;
			case DISMISS_ICON:
				Log.i(TAG, "dismiss ctrl icon");
				layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl=null;

				imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				camera_close=null;
				break;
			case SHOW_DIALOG:

				break;
		}
	}
}
