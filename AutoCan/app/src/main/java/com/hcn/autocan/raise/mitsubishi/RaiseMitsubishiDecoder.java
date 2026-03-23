package com.hcn.autocan.raise.mitsubishi;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
 import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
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
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import com.hcn.common.*;

public class RaiseMitsubishiDecoder extends CanDataBaseDecorder{

	private RaiseMitsubishiCanbusData mCanbusData;
	
	//空调
	private byte[] airArr = null;
	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ion,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up,
			R.id.air_set_wind_down,
			R.id.air_set_wind_palle,
			R.id.air_set_max_front,
			R.id.air_set_ac_max,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
	};

	int[] VISIBLE_ID = {
			R.id.air_set_rear_switch,
			R.id.air_set_mode_sub,
			R.id.air_set_mode_add,
			R.id.air_set_wind_mode,
			R.id.air_set_rest

	};
	
	//
	private RadarOnClick mRadarOnClick = null;
	
	int[][] Menu = { 
//			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_eq, R.string.main_caneq },
			{ R.drawable.can_air, R.string. main_carAir },
//			{ R.drawable.can_info, R.string.main_carinfo },
//			{ R.drawable.can_air, R.string.main_carAir }, 
			};
	int[][] Menu_360 = { 
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_eq, R.string.main_caneq },
			};

	int[][] Menu_all = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_eq, R.string.main_caneq },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{ R.drawable.can_air, R.string. main_carAir },

	};

	int[][] Menu_all_Air = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_eq, R.string.main_caneq },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{ R.drawable.can_air, R.string. main_carAir },
	};

	int[][] Menu_20PajeroVigorous = {
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_eq, R.string.main_caneq },
	};

	int[][] Menu_setting_info = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_eq, R.string.main_caneq },
	};
	
	public RaiseMitsubishiDecoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		
		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		//全景切换触控
		if(CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_MITSUBISHI_18PJL){
			mRadarOnClick = new ChangAnRadarOnClick();
    	    
    	    mRadarVedioView.SetRadarDisplay(1, true);
   			mRadarVedioView.setRadarOnClick(mRadarOnClick);
   			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
   	            @Override
   	            public void OnTouch(View v, MotionEvent  event) {
   	            	switch(event.getAction())
   	            	{
   	            	case MotionEvent.ACTION_DOWN:
   	            		layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
   	            		layout_360_ctrl.setVisibility(View.GONE);
   	 					layout_360_ctrl=null;
   	 					imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
   	 					imgv.setImageResource(R.drawable.panoram_r_all_rear_big_n);
   	 					if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_SPORT) {
							imgv.setVisibility(View.GONE);
						}else {
							imgv.setVisibility(View.VISIBLE);
						}
   	 					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
   	 					camera_close.setVisibility(View.VISIBLE);
   	 					camera_close=null;
   	            		myHandler.removeMessages(DISMISS_ICON);
   	            		myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
						sendXYInfo(event);
   	            		break;
   	            	case MotionEvent.ACTION_MOVE:
   	            		
   	            		break;
   	         	case MotionEvent.ACTION_UP:
					byte[] data_up = new byte[8];
					data_up[0] = (byte) 0xE3;
					data_up[1] = 0x05;
					data_up[2] = 0x00;
					data_up[3] = Util.HiByte((char) ((800/1024)*event.getX()));
					data_up[4] = Util.LoByte((char) ((800/1024)*event.getX()));
					data_up[5] = Util.HiByte((char) ((480/1024)*event.getY()));
					data_up[6] = Util.LoByte((char) ((480/1024)*event.getY()));
					data_up[7] = 0x00;// 保留
					sendCmdToCan(data_up, data_up.length);
	            	break;
   	            	}
   	            
   	            }
   	        });
		}

		if (mCanbusData == null) {
			mCanbusData = new RaiseMitsubishiCanbusData();
		}
		initSetting();
		initInfoItem();
	}

	private void sendXYInfo(MotionEvent event){
		int mX = (int) (event.getX() / Util.getResolutionX() * 1024);
		int mY = (int) (event.getY() / Util.getResolutionY() * 1000);
		byte[] data_down = new byte[8];
		data_down[0] = (byte) 0x98;
		data_down[1] = 0x06;
		data_down[2] = 0x01;
		data_down[3] = (byte) (mX / 256);
		data_down[4] = (byte) (mX % 256);
		data_down[5] = (byte) (mY / 256);
		data_down[6] = (byte) (mY % 256);
		data_down[7] = 0x00;// 保留
		sendCmdToCan(data_down, data_down.length);
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		
	}

	public int[][] getMainMenuItemData() {
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_18PJL) {
			return Menu;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_19YG_TW){
			return Menu_all;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_SPORT){
			Menu_all[0][0] = 0;
			Menu_all[1][0] = 0;
			Menu_all[3][0] = 0;
			return Menu_all;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_JC){
			return Menu_20PajeroVigorous;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_22PJL_IMPORT){
			return Menu_all_Air;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_08Lancer
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_2023_Eclipse_Cross_PHEV){
			return Menu_setting_info;
		} else {
			return Menu_360;
		}
	}
	
	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new RaiseMitsubishiCanbusData();
		}
		return mCanbusData;
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[0]){
		case 0x20:
			readSWCInfo(pData, size);
			break;
		case 0x21:
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			airArr = pData;
			readAirInfo(pData, size);
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x22:
			readRearRadar(pData, size);
			break;
		case 0x23:
			readFrontRadar(pData, size);
			break;
		case 0x17:
			readEqInfo(pData, size);
			break;
		case 0x7F:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case 0x40:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_SPORT
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_JC) {
				return false;
			}
			readCarInfo(pData);
			break;
		case 0x41:
			readOilInfo(pData);
			break;
		case 0x50:
			readSettingInfo(pData);
			break;
		case 0x25:
			readTouchBoard(pData);
			break;
		case 0x26:
			readOutSideTempInfo(pData,size);
			break;
		case 0x7D:
			readCarInfo(pData, size);
			break;
		case 0x7E:
			readFuction(pData, size);
			break;
		default:
			break;
		}
		return false;
	}

	private void readOutSideTempInfo(byte[] pData, int size){

		if(Util.get2byteToInt(pData[3],pData[4]) == 0xffff){
			return;
		}

		String string = "";
		float temperature = Util.get2byteToInt(pData[3],pData[4]) * 0.1f - 40.0f;
		if (Util.getData(pData[2], 0) == 1) {
			temperature = (float) (temperature * 1.8 + 32);
			string = String.format("%d", (int) temperature)
					+ mServiceContext.getString(R.string.Fahrenheit);
		} else {
			string = String.format("%.1f", temperature)
					+ mServiceContext.getString(R.string.Centigrade);
		}
		mCanbusData.outdoortemp = string;
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData,0);
	}

	ICarInfoItem itemTime = new CarInfoItem();
	ICarInfoItem itemAutoSpeed = new CarInfoItem();
	ICarInfoItem itemManualSpeed = new CarInfoItem();
	private void readOilInfo(byte[] pData) {

		if(myCarInfoList==null) {
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}

		itemTime.setTitle(getStr(R.string.drivingtime));
		itemTime.setValue(Util.get4byteToInt(pData[2],pData[3],pData[4],pData[5]) + " s");
		if(!myCarInfoList.contains(itemTime)) {
			myCarInfoList.add(itemTime);
		}

		itemAutoSpeed.setTitle(getStr(R.string.auto_reset_mode) + "-" + getStr(R.string.avgspeed));
		if(Util.get2byteToInt(pData[6],pData[7]) == 0xffff){
			itemAutoSpeed.setValue("--");
		}else {
			itemAutoSpeed.setValue(Util.get2byteToInt(pData[6],pData[7]) + " km/h");
		}
		if(!myCarInfoList.contains(itemAutoSpeed)) {
			myCarInfoList.add(itemAutoSpeed);
		}

		itemManualSpeed.setTitle(getStr(R.string.hand_reset_mode) + "-" + getStr(R.string.avgspeed));
		if(Util.get2byteToInt(pData[8],pData[9]) == 0xffff){
			itemManualSpeed.setValue("--");
		}else {
			itemManualSpeed.setValue(Util.get2byteToInt(pData[8],pData[9]) + " km/h");
		}
		if(!myCarInfoList.contains(itemManualSpeed)) {
			myCarInfoList.add(itemManualSpeed);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	//
	private void readSWCInfo(byte[] pData, int size){
		//旋钮
		if(pData[2] == (byte)0x82){
			performKnob(OpandoraKeyIndex.KEY_VOL_ADD, pData[3]&0xFF);
		}
		if(pData[2] == (byte)0x83){
			performKnob(OpandoraKeyIndex.KEY_VOL_DEC, pData[3]&0xFF);
		}
		if(pData[2] == (byte)0x85){//+
			performKnob(OpandoraKeyIndex.KEY_SMART_CCW, pData[3]&0xFF);
		}
		if(pData[2] == (byte)0x86){//-
			performKnob(OpandoraKeyIndex.KEY_SMART_CW, pData[3]&0xFF);
		}else{//按键
			if(pData[3] == 0x00){
	            handleSWCRelease(mCurrentSWCKeyCode);
	            prekeycode = 0x00;
	        }else{
	            handleSWCPress(pData[2] & 0xFF);
	        }
		}
	}
	
	private void performKnob(int keycode, int times){
		for(int i= 0; i<times; i++)
			PerformSWCKey(keycode);
	}
	
	private int prekeycode = 0x00;
	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		if(keycode == prekeycode) return;//SWC 没有release
        prekeycode = keycode;
    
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
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x06:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x07:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
            	break;
            case 0x08:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
            	break;
            case 0x09:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
            	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x0A:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
            	break;
            case 0x12:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
            	break;
            case 0x15:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
            	break;
            case 0x16:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
            	break;
            case 0x81:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
            	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x84://sel
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
            	break;
            case 0x87:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
            	break;
            case 0x88:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
            	break;
            case 0x89:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
            	break;
            case 0x8A:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
            	break;
            case 0x8B:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
            	break;
            case 0x8C:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
            	break;
            case 0x8D://INFO
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
            	break;
            case 0x8E://disp 关屏 
            	mCurrentSWCKeyCode =  K_BACKLIGHT;
            	break;
            case 0x8F://APP
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
            	break;
        }
	}

	@Override
	public void handleSWCRelease(int keycode) {
		// TODO Auto-generated method stub
		if (mbSWCLongPress) {
            mbSWCLongPress = false;
            mHandler.removeMessages(SWC_LONG_PRESS);
            mCurrentSWCKeyCode = 0;
            mSWCKeyIntervalTime = 0;
            return;
        }
        mHandler.removeMessages(SWC_LONG_PRESS);
        if(keycode == OpandoraKeyIndex.KEY_POWER) 
            keycode = OpandoraKeyIndex.KEY_MUTE;
        if (keycode != 0x00 ) {
            PerformSWCKey(keycode);
        }
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
	}

	@Override
    public void handleSWCLongPress() {
        // TODO Auto-generated method stub
        mSWCKeyIntervalTime = System.currentTimeMillis();
        super.handleSWCLongPress();
    }
	
	
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		
	}


	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub
		
	}

	//空调回调与解析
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
	
	private void readAirInfo(byte[] pData, int size){
		//
		air_obj.AC(Util.getData(pData[2], 7));
		air_obj.autoMode(Util.getData(pData[2], 6));
		air_obj.dual(Util.getData(pData[2], 5));
		if (1 == Util.getData(pData[2], 4)) {
			air_obj.ACMax(2);
		} else {
			air_obj.ACMax(0);
		}
		air_obj.rearDisFog(Util.getData(pData[2], 3));
		air_obj.maxFront(Util.getData(pData[2], 2));
		if (Util.getData(pData[2], 0, 1) == 2) {
			air_obj.cycleMode(1);
		}else if (Util.getData(pData[2], 0, 1) == 1) {
			air_obj.cycleMode(2);
		}

		air_obj.rear(Util.getData(pData[3],7));
		air_obj.setRest(Util.getData(pData[3],6));
		air_obj.windMode(dealWindMode(Util.getData(pData[3], 0, 3)));
		air_obj.windLevelMax(8);
		air_obj.windLevel(Util.getData(pData[4], 0, 3));
		if(air_obj.getWind_level() > 0) {
			air_obj.airPower(1);
		}else {
			air_obj.airPower(0);
		}

		if ((pData[5] & 0xFF) == 0x00) {
			air_obj.setLeftTemp("LO");
		} else if ((pData[5] & 0xFF) == 0xFF) {
			air_obj.setLeftTemp("HI");
		} else {
			if ((pData[5]&0xff)>=0x64){
				air_obj.setLeftTemp(((pData[5]&0xff)*0.5f)+ getStr(R.string.Fahrenheit));
			}else {
				air_obj.setLeftTemp(((pData[5]&0xff)*0.5f)+ getStr(R.string.Centigrade));
			}
		}
		//
		if ((pData[6] & 0xFF) == 0x00) {
			air_obj.setRightTemp("LO");
		} else if ((pData[6] & 0xFF) == 0xFF) {
			air_obj.setRightTemp("HI");
		}else {
			if ((pData[6]&0xff)>=0x64){
				air_obj.setRightTemp(((pData[6]&0xff)*0.5f) + getStr(R.string.Fahrenheit));
			}else {
				air_obj.setRightTemp(((pData[6]&0xff)*0.5f) + getStr(R.string.Centigrade));
			}
		}

		if (CanApp.air_show && air_obj.getWind_level()>0) {
			mAirView.Refresh();
		} else  {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}
	
	
	private int dealWindMode(int data) {
		switch (data) {
		case 0x00:
			return MyContants.WM_PARALLEL;
		case 0x01:
			return MyContants.WM_PARALLEL_DOWN;
		case 0x02:
			return MyContants.WM_DOWN;
		case 0x03:
			return MyContants.WM_UP_DOWN;
		case 0x04:
			return MyContants.WM_UP;
		case 0x05:
			return MyContants.WM_NULL;
		case 0x06:
			return MyContants.WM_NULL;
		case 0x07:
			return MyContants.WM_NULL;
		}
		return 0;
	}
	
	private void readRearRadar(byte[] pData, int size){
		mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
		mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
		mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
		mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}
	
	private void readFrontRadar(byte[] pData, int size){
		mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
		mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
		mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
		mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}
	
	private int getRadarLevel(int data) {
		int level_temp=8;
			if (data == 1) {
				level_temp = 1;
			} else if (data == 2) {
				level_temp = 3;
			} else if (data == 3) {
				level_temp = 5;
			} else if (data == 4) {
				level_temp = 7;
			}
		return level_temp;
	}

	private void readEqInfo(byte[] pData, int size){
		
		mCanbusData.mFad = pData[2];
		mCanbusData.mBal = pData[3];
		mCanbusData.equailizer = pData[4];
		mCanbusData.mBass = pData[5]-2;
		mCanbusData.mTre = pData[6]-2;
		mCanbusData.mMid = pData[7]-2;
		mCanbusData.mPunch = pData[8]-2;
		mCanbusData.mVol = pData[9];
		mCanbusData.surroundType = pData[10];
		mCanbusData.listeningPosition = pData[11];
		mCanbusData.premidiaHd = pData[12];
		mCanbusData.scv = pData[13];
		mCanbusData.dolbyVolume = pData[14];
		mCanbusData.state = pData[15];
		
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, 0);
	}
	
	
	//360 
	private static final  int DIALOG_SHOW=1;
	private static final int DISMISS_ICON=2;
	Handler myHandler =new Handler()
	{
		public void handleMessage(Message msg) {
			
			switch(msg.what)
			{
			case DIALOG_SHOW:
				break;
			case DISMISS_ICON:
				layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl=null;
				
				 imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
	 				imgv.setVisibility(View.GONE);
	 				ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
	 				camera_close.setVisibility(View.GONE);
	 				camera_close=null;
				break;
			}
		};
	};
	
	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	class ChangAnRadarOnClick implements RadarOnClick{
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
			case R.id.camera_change:
				byte[] data = new byte[3];
				data[0] = (byte) 0xC7;
				data[1] = 0x01;
				data[2] = 0x01;
				sendCmdToCan(data, data.length);
				break;
			case R.id.camera_close:
				handle360Video(false);  
				break;
			case R.id.btn_hide_right_radar:
                mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                break;
            case R.id.btn_show_right_radar:
                mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                break;   
			default:
				break;
			}
			myHandler.removeMessages(DISMISS_ICON);
       		myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	//车辆信息
	ArrayList<ICarInfoItem> myCarInfoList =null;
	public ArrayList<ICarInfoItem> getCarInfoList()
	{
		return myCarInfoList;
	}
	ICarInfoItem oilUnit = new CarInfoItem();
	ICarInfoItem oilLeftTrip = new CarInfoItem();
	ICarInfoItem oilInstant = new CarInfoItem();
	ICarInfoItem oilAutoReset = new CarInfoItem();
	ICarInfoItem oilHandReset = new CarInfoItem();
	//
	private String unit = "km/L";
	private void readCarInfo(byte[] pData){
		if(myCarInfoList==null)
		{
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}
		switch (pData[2]){
			case 0x00:
				unit = "km/L";
				break;
			case 0x01:
				unit = "L/100km";
				break;
			case 0x02:
				unit = "mpg(US)";
				break;
			case 0x03:
				unit = "mpg(UK)";
				break;
		}
		oilUnit.setTitle(getStr(R.string.bnr_gz_unit_oil));
		oilUnit.setValue(unit);
		if(!myCarInfoList.contains(oilUnit)) {
			myCarInfoList.add(oilUnit);
		}
		//
		oilLeftTrip.setTitle(getStr(R.string.RangeXuHang));
		if(Util.get2byteToInt(pData[3],pData[4]) == 0xffff){
			oilLeftTrip.setValue("--");
		}else {
			String tripUnit=getStr(R.string.km);
			if ((pData[2]&0xff)<0x02){
				tripUnit=getStr(R.string.mile);
			}
			oilLeftTrip.setValue(Util.get2byteToInt(pData[3], pData[4]) + tripUnit);
		}
		if(!myCarInfoList.contains(oilLeftTrip)) {
			myCarInfoList.add(oilLeftTrip);
		}
		//
		oilInstant.setTitle(getStr(R.string.InstantConsum));
		if(Util.get2byteToInt(pData[5],pData[6]) == 0xffff){
			oilInstant.setValue("--");
		}else {
			oilInstant.setValue((Util.get2byteToInt(pData[5], pData[6]) / 10.0f) + unit);
		}
		if(!myCarInfoList.contains(oilInstant)) {
			myCarInfoList.add(oilInstant);
		}
		//
		oilAutoReset.setTitle(getStr(R.string.auto_reset_mode)+getStr(R.string.AverConsum));
		if(Util.get2byteToInt(pData[7],pData[8]) == 0xffff){
			oilAutoReset.setValue("--");
		}else {
			oilAutoReset.setValue((Util.get2byteToInt(pData[7], pData[8]) / 10.0f) + unit);
		}
		if(!myCarInfoList.contains(oilAutoReset)) {
			myCarInfoList.add(oilAutoReset);
		}
		//
		oilHandReset.setTitle(getStr(R.string.hand_reset_mode)+getStr(R.string.AverConsum));
		if(Util.get2byteToInt(pData[9],pData[10]) == 0xffff){
			oilHandReset.setValue("--");
		}else {
			oilHandReset.setValue((Util.get2byteToInt(pData[9], pData[10]) / 10.0f) + unit);
		}
		if(!myCarInfoList.contains(oilHandReset)) {
			myCarInfoList.add(oilHandReset);
		}
		//
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	//设置项(仅海外，直接使用英文字符串)
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();

	ISettingItem itemTouchSensitivity = new SettingItem();
	String strTouchSensitivity[][] =
			{	{"High", "Medium", "Low"},
					{"83020001", "83020002", "83020003"}
			};
	ISettingItem itemTumSignalLightsAnswerback = new SettingItem();
	String strTumSignalLightsAnswerback[][] =
			{	{"Lock:Once/Unlock:Twice", "Lock:Once/Unlock:Off", "Lock:Off/Unlock:Twice",
				"Lock: Twice /Unlock: Once", "Lock: Off /Unlock: Once", "Lock: Twice /Unlock: Off",
				"Off"},
				{"83020180", "83020190", "830201A0",
					"830201B0", "830201C0", "830201D0",
					"830201E0"}
			};
	ISettingItem itemPowerWindowAndWingMirrorOperation = new SettingItem();
	String strPowerWindowAndWingMirrorOperation[][] =
			{	{"Off", "Power Window,Door Mirror:Open & Close",
					"Power Window:Close Door Mirror:Open & Close","Wing mirror:Fold out&Fold in"},
					{"83020280", "83020290","830202B0","830202C0"}
			};
	ISettingItem itemReunlockTimingAfterLocking = new SettingItem();
	String strReunlockTimingAfterLocking[][] =
			{	{"Off", "3seconds", "5seconds"},
					{"83020380", "83020390", "830203A0"}
			};
	ISettingItem itemWindshieldWipersIntermittentOperation = new SettingItem();
	String strWindshieldWipersIntermittentOperation[][] =
			{	{"4second", "Variable","Variable(by vehicle speed)","Variable(rain sensing)"},
				{"83020480", "83020490", "830204A0", "830204B0"}
			};
	ISettingItem itemWipersLinekd2Washer = new SettingItem();
	String strWipersLinekd2Washer[][] =
			{	{"Off", "On", "On(with Delayed Finishing Wipe)"},
				{"83020580", "83020590", "830205A0"}
			};
	ISettingItem itemAutoWashFunctionByOneTouchOfWasherLever = new SettingItem();
	String strAutoWashFunctionByOneTouchOfWasherLever[][] =
			{	{"Off", "On"},
				{"83020680", "83020690"}
			};
	ISettingItem itemRearWiperIntermittentInterval = new SettingItem();
	String strRearWiperIntermittentInterval[][] =
			{	{"0 seconds", "4 seconds", "8 seconds", "16 seconds"},
					{"83020780", "83020790", "830207A0", "830207B0"}
			};
	ISettingItem itemRearWiperActivatedWhenReverse = new SettingItem();
	String strRearWiperActivatedWhenReverse[][] =
			{	{"Rear Wiper switch ON", "Front/ Rear Wiper switch ON"},
					{"83020880", "83020890"}
			};
	ISettingItem itemHeadlightAutoOff = new SettingItem();
	String strHeadlightAutoOff[][] =
			{	{"Off", "TaiL Lamp/Head Lamp：Cutout always",
					"On", "TaiL Lamp:Cutout once Head Lamp：Cutout always"},
					{"83020980", "83020990", "830209A0", "830209C0"}
			};
	ISettingItem itemHeadlightTimeOut = new SettingItem();
	String strHeadlightTimeOut[][] =
			{	{"Off", "15seconds", "30seconds", "1minute","3 minute"},
					{"83020A80", "83020A90","83020AA0", "83020AB0","83020AC0"}
			};
	ISettingItem itemExteriorLightsOnWithRemoteUnlock = new SettingItem();
	String strExteriorLightsOnWithRemoteUnlock[][] =
			{	{"Off", "Front position Lamp ON", "Head lights ON"},
					{"83020B80", "83020B90", "83020BA0"}
			};
	ISettingItem itemInteriorLightTimeout = new SettingItem();
	String strInteriorLightTimeout[][] =
			{	{"Never", "3minute", "30 minute", "60 minute"},
					{"83020C80", "83020C90", "83020CA0", "83020CB0"}
			};
	ISettingItem itemInteriorLightTimeoutAfterDoorIsCloce = new SettingItem();
	String strInteriorLightTimeoutAfterDoorIsCloce[][] =
			{	{"0 seconds", "7.5 seconds", "15 seconds", "30 seconds", "1 minute"
					, "2 minute", "3 minute"},
				{"83020D80", "83020D90", "83020DA0", "83020DB0", "83020DC0"
					, "83020DD0", "83020DE0"}
			};
	ISettingItem itemOperationCondition = new SettingItem();
	String strOperationCondition[][] =
			{	{"ignition switch ON or Accessory", "ignition switch ON"},
					{"83020E80", "83020E90"}
			};
	ISettingItem itemOneTouchFor3Flashes = new SettingItem();
	String strOneTouchFor3Flashes[][] =
			{	{"Off", "On"},
					{"83020F80", "83020F90"}
			};
	ISettingItem itemOperationTimeForTheLever = new SettingItem();
	String strOperationTimeForTheLever[][] =
			{	{"Short", "Long"},
					{"83021080", "83021090"}
			};
	ISettingItem itemTimingOfAutoRelock = new SettingItem();
	String strTimingOfAutoRelock[][] =
			{	{"30seconds", "1minute", "2minute", "3minute"},
					{"83021180", "83021190", "830211A0", "830211B0"}
			};
	ISettingItem itemDoorsToBeUnlocked = new SettingItem();
	String strDoorsToBeUnlocked[][] =
			{	{"ALL doors", "Driver door only"},
					{"83021280", "83021290"}
			};
	ISettingItem itemAutomaticDoorUnlock = new SettingItem();
	String strAutomaticDoorUnlock[][] =
			{	{"Off", "Connects to gearlever in position","Connects to ignition switch OFF(LOCK) position","Connects to ignition switch OFF(LOCK) position"},
				{"83021380", "83021390", "830213A0", "830213B0"}
			};
	ISettingItem itemRecirculationAutomaticControl = new SettingItem();
	String strRecirculationAutomaticControl[][] =
			{	{"Manual", "Automatic"},
				{"83021480", "83021490"}
			};
	ISettingItem itemAirConditonerAutomaticControl = new SettingItem();
	String strAirConditonerAutomaticControl[][] =
			{	{"Manual", "Automatic"},
					{"83021580", "83021590"}
			};
	ISettingItem itemEcoMode = new SettingItem();
	String strEcoMode[][] =
			{	{"Eco", "Comfort"},
					{"83021680", "83021690"}
			};
	ISettingItem itemFootWindshield = new SettingItem();
	String strFootWindshield[][] =
			{	{"Normal", "More Airflow to Foot", "More Airflow to Windshield"},
					{"83021780", "83021790", "830217A0"}
			};
	ISettingItem itemFaceFoot = new SettingItem();
	String strFaceFoot[][] =
			{	{"Normal", "More Airflow to Face", "More Airflow to Foot"},
					{"83021880", "83021890", "830218A0"}
			};
	ISettingItem itemAutomaticRearDefrost = new SettingItem();
	String strAutomaticRearDefrost[][] =
			{	{"Off", "On"},
					{"83021980", "83021990"}
			};
	ISettingItem itemAutoFoldWingWirrors = new SettingItem();
	String strAutoFoldWingWirrors[][] =
			{	{"None", "Fold out(by vehicle speed)",
				"Fold In/Out by ignition switch ON/OFF(LOCK) and driver door Open/Closed",
				"Fold In/Out by Keyless Entry(Keyless Operation)Unlock/Lock"},
					{"83021A80", "83021A90", "83021AA0", "83021AB0"}
			};
	ISettingItem itemAccessoryPowerTimeout = new SettingItem();
	String strAccessoryPowerTimeout[][] =
			{	{"Never", "30 minute", "60 minute"},
				{"83021B80", "83021B90", "83021BA0"}
			};
	ISettingItem itemAvgOilResetMode = new SettingItem();
	String strAvgOilResetMode[][] =
			{	{"Manual", "Automatic"},
					{"83021C01", "83021C02"}
			};
	ISettingItem itemAutoAvgOilReset = new SettingItem();
	String strAutoAvgOilReset[][] =
			{	{"No", "Yes"},
					{"83021D00", "83021D01"}
			};
	ISettingItem itemManualAvgOilReset = new SettingItem();
	String strManualAvgOilReset[][] =
			{	{"No", "Yes"},
					{"83021E00", "83021E01"}
			};
	ISettingItem itemAllReset = new SettingItem();
	String strAllReset[][] =
			{	{"No", "Yes"},
					{"83021F00", "83021F01"}
			};

	//空调升级
	ISettingItem itemAirUpgrade =  new SettingItem();
	String[][] str_air_upgrade = {
			{getStr(R.string.start),getStr(R.string.finish)},
			{"CF02FF00","CF02FF01"}
	};

	ISettingItem item_0x8330 = new SettingItem();
	String[][] str_0x8330 = {
			{getStr(R.string.OFF),"1 min","3 min","5 min","10 min"},
			{"83023080","83023090","830230A0","830230B0","830230C0"}
	};
	ISettingItem item_0x8331 = new SettingItem();
	String[][] str_0x8331 = {
			{getStr(R.string.japanese),getStr(R.string.English),getStr(R.string.French),
					getStr(R.string.Spanish),getStr(R.string.German),getStr(R.string.Portuguese),
					getStr(R.string.Dutch),getStr(R.string.Italian),getStr(R.string.Swedish),
					"Dansk",getStr(R.string.Russian),getStr(R.string.Chinese),getStr(R.string.raise_language_arabic),
					getStr(R.string.Turkish),getStr(R.string.polski)},
			{"83023101","83023102","83023103","83023104","83023105","83023106","83023107","83023108",
					"83023109","8302310A","8302310B","8302310C","8302310D","8302310E","8302310F"
			}
	};

	ISettingItem item_tempUnit=new SettingItem();
	String[][] str_0x8320={
			{getStr(R.string.Centigrade),getStr(R.string.Fahrenheit)},
			{"83022001","83022002"}
	};

	ISettingItem item_speedUnit=new SettingItem();
	String[][] str_8321={
			{getStr(R.string.kmL),getStr(R.string.L100km),getStr(R.string.mpgUS),getStr(R.string.mpgUK)},
			{"83022101","83022102","83022103","83022104"}
	};

	ISettingItem item_horn_answerback=new SettingItem();//Horn Answerback Sounds at Keyless Entry Lock
	String[][] str_0x8322={
			{getStr(R.string.OFF),"One Button Push","One Button Push at Daytime","Two Button Pushes"},
			{"83022280","83022290","830222A0","830222B0"}
	};

	ISettingItem item_Horn_Answerback_Sounds=new SettingItem();//Duration of Horn Answerback Sounds
	String[][] str_0x8323={
			{getStr(R.string.short0),getStr(R.string.long0)},
			{"83022380","83022390"}
	};

	ISettingItem item_entry_engine_start=new SettingItem();//:Door Entry and Engine Start Function
	String[][] str_8324={
			{"Both Function On","Door Entry Function On","Engine Start Function On","Both Function Off"},
			{"83022480","83022490","830224A0","830224B0"}
	};

	ISettingItem item_answerback_beep_sound=new SettingItem();//Keyless Operation Answerback Beep Sounds
	String[][] str_8325={
			{getStr(R.string.OFF),"Sound at Keyless Operation","Sound at Keyless Entry","Sound at both Keyless Entry and Keyless Operation"},
			{"83022580","83022590","830225A0","830225B0"}
	};

	ISettingItem item_sensitivity_auto_light=new SettingItem();//Sensitivity for Auto Light
	String[][] str_8326={
			{"Early","Somewhat Early","Normal","Somewhat Late","Late"},
			{"83022680","83022690","830226A0","830226B0","830226C0"}
	};

	ISettingItem item_theft_alarm=new SettingItem();//Theft Alarm
	String[][] str_8327={
			{"off","on"},
			{"83022780","83022790"}
	};

	ISettingItem item_duration_pre=new SettingItem();//Duration of Pre-Alarm
	String[][] str_8328={
			{"10 s","6 s"},
			{"83022880","83022890"}
	};

	ISettingItem item_panic_alarm=new SettingItem();//Panic Alarm
	String[][] str_8329={
			{"Off","On"},
			{"83022980","83022990"}
	};

	ISettingItem item_time_function_lgnition_off=new SettingItem();//Time Function after lgnition Switch Off
	String[][] str_832A={
			{"0 s","30 s","3 min","10 min"},
			{"83022A80","83022A90","83022AA0","83022AB0"}
	};

	ISettingItem item_open_lgnition_off=new SettingItem();//Open Operation after lgnition Switch Off
	String[][] str_832B={
			{"Off","On"},
			{"83022B80","83022B90"}
	};

	ISettingItem item_power_win_pos_prohibited=new SettingItem();//Power Window Position Prohibited by Lock-switch
	String[][] str_832C={
			{"Except Driver Door","All Doors"},
			{"83022C80","83022C90"}
	};

	ISettingItem item_auto_lock=new SettingItem();//Automatic Locking at Vehicle Speed
	String[][] str_832D={
			{"Off","On"},
			{"83022D80","83022D90"}
	};

	ISettingItem item_auto_lock_D=new SettingItem();//Automatic Locking at Selector Lever "D" Position
	String[][] str_832E={
			{"Off","On"},
			{"83022E80","83022E90"}
	};

	ISettingItem item_horn_answerback_sounds_R=new SettingItem();//Horn Answerback Sounds at Remote Engine Start
	String[][] str_832F={
			{"Off","On"},
			{"83022F80","83022F90"}
	};

	private void initSetting() {
		itemTouchSensitivity.setItemTitle("Touch Sensitivity");
		itemTouchSensitivity.setItemDialogStr(strTouchSensitivity);
		itemTumSignalLightsAnswerback.setItemTitle("Turn Signal Lights Answerback");
		itemTumSignalLightsAnswerback.setItemDialogStr(strTumSignalLightsAnswerback);
		itemPowerWindowAndWingMirrorOperation.setItemTitle("Power Window and Wing Mirror Operation");
		itemPowerWindowAndWingMirrorOperation.setItemDialogStr(strPowerWindowAndWingMirrorOperation);
		itemReunlockTimingAfterLocking.setItemTitle("Re-unlock timing after locking");
		itemReunlockTimingAfterLocking.setItemDialogStr(strReunlockTimingAfterLocking);
		itemWindshieldWipersIntermittentOperation.setItemTitle("Windshield Wipers Intermittent Operation");
		itemWindshieldWipersIntermittentOperation.setItemDialogStr(strWindshieldWipersIntermittentOperation);
		itemWipersLinekd2Washer.setItemTitle("Wipers Linked to Washer");
		itemWipersLinekd2Washer.setItemDialogStr(strWipersLinekd2Washer);
		itemAutoWashFunctionByOneTouchOfWasherLever.setItemTitle("Auto Wash Function by One Touch of Washer Lever");
		itemAutoWashFunctionByOneTouchOfWasherLever.setItemDialogStr(strAutoWashFunctionByOneTouchOfWasherLever);
		itemRearWiperIntermittentInterval.setItemTitle("Rear Wiper Intermittent Interval");
		itemRearWiperIntermittentInterval.setItemDialogStr(strRearWiperIntermittentInterval);
		itemRearWiperActivatedWhenReverse.setItemTitle("Rear Wiper Activated when in R(Reverse)");
		itemRearWiperActivatedWhenReverse.setItemDialogStr(strRearWiperActivatedWhenReverse);
		itemHeadlightAutoOff.setItemTitle("Headlight Auto-off");
		itemHeadlightAutoOff.setItemDialogStr(strHeadlightAutoOff);
		itemHeadlightTimeOut.setItemTitle("Headlight timeout when Exiting vehicle");
		itemHeadlightTimeOut.setItemDialogStr(strHeadlightTimeOut);
		itemExteriorLightsOnWithRemoteUnlock.setItemTitle("Exterior Lights ON witch Remote Unlock");
		itemExteriorLightsOnWithRemoteUnlock.setItemDialogStr(strExteriorLightsOnWithRemoteUnlock);
		itemInteriorLightTimeout.setItemTitle("Interior Light Timeout");
		itemInteriorLightTimeout.setItemDialogStr(strInteriorLightTimeout);
		itemInteriorLightTimeoutAfterDoorIsCloce.setItemTitle("Interior Light Timeout after Door is Close");
		itemInteriorLightTimeoutAfterDoorIsCloce.setItemDialogStr(strInteriorLightTimeoutAfterDoorIsCloce);
		itemOperationCondition.setItemTitle("Operation conditions (ignition switch position)");
		itemOperationCondition.setItemDialogStr(strOperationCondition);
		itemOneTouchFor3Flashes.setItemTitle("One touch for 3 flashes(for lane changes etc)");
		itemOneTouchFor3Flashes.setItemDialogStr(strOneTouchFor3Flashes);
		itemOperationTimeForTheLever.setItemTitle("Operation time for the lever to trigger 3 flashes");
		itemOperationTimeForTheLever.setItemDialogStr(strOperationTimeForTheLever);
		itemTimingOfAutoRelock.setItemTitle("Timing of auto relock");
		itemTimingOfAutoRelock.setItemDialogStr(strTimingOfAutoRelock);
		itemDoorsToBeUnlocked.setItemTitle("Doors to be unlocked");
		itemDoorsToBeUnlocked.setItemDialogStr(strDoorsToBeUnlocked);
		itemAutomaticDoorUnlock.setItemTitle("Automatic Door Unlock");
		itemAutomaticDoorUnlock.setItemDialogStr(strAutomaticDoorUnlock);
		itemRecirculationAutomaticControl.setItemTitle("Recirculation automatic control");
		itemRecirculationAutomaticControl.setItemDialogStr(strRecirculationAutomaticControl);
		itemAirConditonerAutomaticControl.setItemTitle("Air Conditioner automatic control");
		itemAirConditonerAutomaticControl.setItemDialogStr(strAirConditonerAutomaticControl);
		itemEcoMode.setItemTitle("Eco Mode");
		itemEcoMode.setItemDialogStr(strEcoMode);
		itemFootWindshield.setItemTitle("Foot/Windshield Airflow Ratio");
		itemFootWindshield.setItemDialogStr(strFootWindshield);
		itemFaceFoot.setItemTitle("Face/Foot Airflow Ratio");
		itemFaceFoot.setItemDialogStr(strFaceFoot);
		itemAutomaticRearDefrost.setItemTitle("Automatic Rear Defrost at Engine Start");
		itemAutomaticRearDefrost.setItemDialogStr(strAutomaticRearDefrost);
		itemAutoFoldWingWirrors.setItemTitle("Auto Fold Wing Mirrors");
		itemAutoFoldWingWirrors.setItemDialogStr(strAutoFoldWingWirrors);
		itemAccessoryPowerTimeout.setItemTitle("Accessory Power Timeout(ignition switch:ACC only)");
		itemAccessoryPowerTimeout.setItemDialogStr(strAccessoryPowerTimeout);
		itemAvgOilResetMode.setItemTitle("Average Oil Reset Mode");
		itemAvgOilResetMode.setItemDialogStr(strAvgOilResetMode);
		itemAutoAvgOilReset.setItemTitle("Automatic Average Oil Reset");
		itemAutoAvgOilReset.setItemDialogStr(strAutoAvgOilReset);
		itemManualAvgOilReset.setItemTitle("Mannual Average Oil Reset");
		itemManualAvgOilReset.setItemDialogStr(strManualAvgOilReset);
		itemAllReset.setItemTitle("All Reset");
		itemAllReset.setItemDialogStr(strAllReset);
		itemAirUpgrade.setItemTitle(getStr(R.string.air_condition_upgrade));
		itemAirUpgrade.setItemDialogStr(str_air_upgrade);
		item_0x8330.setItemTitle("Charging Lid Light Auto cut-out");
		item_0x8330.setItemDialogStr(str_0x8330);
		item_0x8331.setItemTitle(getStr(R.string.CarLanguage));
		item_0x8331.setItemDialogStr(str_0x8331);

		item_tempUnit.setItemTitle(getStr(R.string.hw_bk_temp_u));
		item_tempUnit.setItemDialogStr(str_0x8320);

		item_speedUnit.setItemTitle(getStr(R.string.bnr_jp_speed_unit));
		item_speedUnit.setItemDialogStr(str_8321);

		item_horn_answerback.setItemTitle("Horn Answerback Sounds at Keyless Entry Lock");
		item_horn_answerback.setItemDialogStr(str_0x8322);

		item_Horn_Answerback_Sounds.setItemTitle("Duration of Horn Answerback Sounds");
		item_Horn_Answerback_Sounds.setItemDialogStr(str_0x8323);

		item_entry_engine_start.setItemTitle("Door Entry and Engine Start Function");
		item_entry_engine_start.setItemDialogStr(str_8324);

		item_answerback_beep_sound.setItemTitle("Keyless Operation Answerback Beep Sounds");
		item_answerback_beep_sound.setItemDialogStr(str_8325);


		item_sensitivity_auto_light.setItemTitle("Sensitivity for Auto Light");
		item_sensitivity_auto_light.setItemDialogStr(str_8326);

		item_theft_alarm.setItemTitle("Theft Alarm");
		item_theft_alarm.setItemDialogStr(str_8327);

		item_duration_pre.setItemTitle("Duration of Pre-Alarm");
		item_duration_pre.setItemDialogStr(str_8328);

		item_panic_alarm.setItemTitle("Panic Alarm");
		item_panic_alarm.setItemDialogStr(str_8329);

		item_time_function_lgnition_off.setItemTitle("Time Function after lgnition Switch Off");
		item_time_function_lgnition_off.setItemDialogStr(str_832A);

		item_open_lgnition_off.setItemTitle("Open Operation after lgnition Switch Off");
		item_open_lgnition_off.setItemDialogStr(str_832B);

		item_power_win_pos_prohibited.setItemTitle("Power Window Position Prohibited by Lock-switch");
		item_power_win_pos_prohibited.setItemDialogStr(str_832C);

		item_auto_lock.setItemTitle("Automatic Locking at Vehicle Speed");
		item_auto_lock.setItemDialogStr(str_832D);

		item_auto_lock_D.setItemTitle("Automatic Locking at Selector Lever D Position");
		item_auto_lock_D.setItemDialogStr(str_832E);

		item_horn_answerback_sounds_R.setItemTitle("Horn Answerback Sounds at Remote Engine Start");
		item_horn_answerback_sounds_R.setItemDialogStr(str_832F);

		settingList.clear();
		settingList = addToSettingItem(settingList, itemTouchSensitivity);
		settingList = addToSettingItem(settingList, itemTumSignalLightsAnswerback);//
		settingList = addToSettingItem(settingList, itemPowerWindowAndWingMirrorOperation);
		settingList = addToSettingItem(settingList, itemReunlockTimingAfterLocking);
		settingList = addToSettingItem(settingList, itemWindshieldWipersIntermittentOperation);
		settingList = addToSettingItem(settingList, itemWipersLinekd2Washer);
		settingList = addToSettingItem(settingList, itemAutoWashFunctionByOneTouchOfWasherLever);
		settingList = addToSettingItem(settingList, itemRearWiperIntermittentInterval);
		settingList = addToSettingItem(settingList, itemRearWiperActivatedWhenReverse);
		settingList = addToSettingItem(settingList, itemHeadlightAutoOff);
		settingList = addToSettingItem(settingList, itemHeadlightTimeOut);
		settingList = addToSettingItem(settingList, itemExteriorLightsOnWithRemoteUnlock);
		settingList = addToSettingItem(settingList, itemInteriorLightTimeout);
		settingList = addToSettingItem(settingList, itemInteriorLightTimeoutAfterDoorIsCloce);
		settingList = addToSettingItem(settingList, itemOperationCondition);
		settingList = addToSettingItem(settingList, itemOneTouchFor3Flashes);
		settingList = addToSettingItem(settingList, itemOperationTimeForTheLever);
		settingList = addToSettingItem(settingList, itemTimingOfAutoRelock);
		settingList = addToSettingItem(settingList, itemDoorsToBeUnlocked);
		settingList = addToSettingItem(settingList, itemAutomaticDoorUnlock);
		settingList = addToSettingItem(settingList, itemRecirculationAutomaticControl);
		settingList = addToSettingItem(settingList, itemAirConditonerAutomaticControl);
		settingList = addToSettingItem(settingList, itemEcoMode);
		settingList = addToSettingItem(settingList, itemFootWindshield);
		settingList = addToSettingItem(settingList, itemFaceFoot);
		settingList = addToSettingItem(settingList, itemAutomaticRearDefrost);
		settingList = addToSettingItem(settingList, itemAutoFoldWingWirrors);
		settingList = addToSettingItem(settingList, itemAccessoryPowerTimeout);
		settingList = addToSettingItem(settingList, itemAvgOilResetMode);
		settingList = addToSettingItem(settingList, itemAutoAvgOilReset);
		settingList = addToSettingItem(settingList, itemManualAvgOilReset);
		settingList = addToSettingItem(settingList, itemAllReset);
		settingList = addToSettingItem(settingList, itemAirUpgrade);
		settingList = addToSettingItem(settingList, item_0x8330);
		settingList = addToSettingItem(settingList, item_0x8331);
		settingList = addToSettingItem(settingList, item_tempUnit);
		settingList = addToSettingItem(settingList, item_horn_answerback);
		settingList = addToSettingItem(settingList, item_Horn_Answerback_Sounds);
		settingList = addToSettingItem(settingList, item_entry_engine_start);
		settingList = addToSettingItem(settingList, item_answerback_beep_sound);
		settingList = addToSettingItem(settingList, item_sensitivity_auto_light);
		settingList = addToSettingItem(settingList, item_theft_alarm);
		settingList = addToSettingItem(settingList, item_duration_pre);
		settingList = addToSettingItem(settingList, item_panic_alarm);
		settingList = addToSettingItem(settingList, item_time_function_lgnition_off);
		settingList = addToSettingItem(settingList, item_open_lgnition_off);
		settingList = addToSettingItem(settingList, item_power_win_pos_prohibited);
		settingList = addToSettingItem(settingList, item_auto_lock);
		settingList = addToSettingItem(settingList, item_auto_lock_D);
		settingList = addToSettingItem(settingList, item_horn_answerback_sounds_R);


		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	private void readSettingInfo(byte[] pData){
		switch(pData[2]) {
			case 0x00:
				itemTouchSensitivity.setItemIndex(pData[3]-1);
				break;
			case 0x01:
				itemTumSignalLightsAnswerback.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x02:
				if(pData[3] == (byte) 0x80) {
					itemPowerWindowAndWingMirrorOperation.setItemIndex(0);
				}else if(pData[3] == (byte) 0x90) {
					itemPowerWindowAndWingMirrorOperation.setItemIndex(1);
				}else if(pData[3] == (byte) 0xB0) {
					itemPowerWindowAndWingMirrorOperation.setItemIndex(2);
				}else {
					itemPowerWindowAndWingMirrorOperation.setItemIndex(3);
				}
				break;
			case 0x03:
				itemReunlockTimingAfterLocking.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x04:
				itemWindshieldWipersIntermittentOperation.setItemIndex(
						Util.getData(pData[3], 4, 6));
				break;
			case 0x05:
				itemWipersLinekd2Washer.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x06:
				itemAutoWashFunctionByOneTouchOfWasherLever.setItemIndex(
						Util.getData(pData[3], 4, 6));
				break;
			case 0x07:
				itemRearWiperIntermittentInterval.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x08:
				itemRearWiperActivatedWhenReverse.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x09:
				if(pData[3] == (byte) 0x80) {
					itemHeadlightAutoOff.setItemIndex(0);
				}else if(pData[3] == (byte) 0x90) {
					itemHeadlightAutoOff.setItemIndex(1);
				}else if(pData[3] == (byte) 0xA0) {
					itemHeadlightAutoOff.setItemIndex(2);
				}else {
					itemHeadlightAutoOff.setItemIndex(3);
				}
				break;
			case 0x0A:
				itemHeadlightTimeOut.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x0B:
				itemExteriorLightsOnWithRemoteUnlock.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x0C:
				itemInteriorLightTimeout.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x0D:
				itemInteriorLightTimeoutAfterDoorIsCloce.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x0E:
				itemOperationCondition.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x0F:
				itemOneTouchFor3Flashes.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x10:
				itemOperationTimeForTheLever.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x11:
				itemTimingOfAutoRelock.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x12:
				itemDoorsToBeUnlocked.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x13:
				itemAutomaticDoorUnlock.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x14:
				itemRecirculationAutomaticControl.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x15:
				itemAirConditonerAutomaticControl.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x16:
				itemEcoMode.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x17:
				itemFootWindshield.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x18:
				itemFaceFoot.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x19:
				itemAutomaticRearDefrost.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x1A:
				itemAutoFoldWingWirrors.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x1B:
				itemAccessoryPowerTimeout.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x1C:
				itemAvgOilResetMode.setItemIndex(pData[3] - 1);
				break;
			case 0x1D:
				itemAutoAvgOilReset.setItemIndex(pData[3]);
				break;
			case 0x1E:
				itemManualAvgOilReset.setItemIndex(pData[3]);
				break;
			case 0x1F:
				itemAllReset.setItemIndex(pData[3]);
				break;
			case 0x30:
				item_0x8330.setItemIndex(Util.getData(pData[3],4,7)-8);
				break;
			case 0x31:
				item_0x8331.setItemIndex((pData[3]&0xff)-1);
				break;
			case 0x20:
				item_tempUnit.setItemIndex((pData[3]&0xff)-1);
				break;
			case 0x21:
				item_speedUnit.setItemIndex((pData[3]&0xff)-1);
				break;
			case 0x22:
				item_horn_answerback.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x23:
				item_Horn_Answerback_Sounds.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x24:
				item_entry_engine_start.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x25:
				item_answerback_beep_sound.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x26:
				item_sensitivity_auto_light.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x27:
				item_theft_alarm.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x28:
				item_duration_pre.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x29:
				item_panic_alarm.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x2A:
				item_time_function_lgnition_off.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x2B:
				item_open_lgnition_off.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x2C:
				item_power_win_pos_prohibited.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x2D:
				item_auto_lock.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x2E:
				item_auto_lock_D.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
			case 0x2F:
				item_horn_answerback_sounds_R.setItemIndex(Util.getData(pData[3], 4, 6));
				break;
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals("Automatic Average Oil Reset")){
			itemAutoAvgOilReset.setItemIndex(which);
		}
		if(iSettingItem.getItemTitle().equals("Mannual Average Oil Reset")){
			itemManualAvgOilReset.setItemIndex(which);
		}
		if(iSettingItem.getItemTitle().equals("All Reset")){
			itemAllReset.setItemIndex(which);
		}
		if (iSettingItem.getItemTitle().equals(getStr(R.string.air_condition_upgrade))){
			iSettingItem.setItemIndex(which);
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void readTouchBoard(byte[] pData){
		switch(pData[6]&0xFF){
			case 0x02://长按
				PerformSWCKey(OpandoraKeyIndex.KEY_MODE);
				break;
			case 0x03://轻触
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE);
				break;
			case 0x09://一根手指从左往右滑
			case 0x40://
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN);
				break;
			case 0x11://一根手指从右往左滑
			case 0x80:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP);
				break;
		}
	}


	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		if (canActivity == null) {
			return;
		}
		if(imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class
					.getName());
		}if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if (imageID == R.drawable.can_eq) {
			canActivity.switchFragment(RaiseMitsubishiEQFragment.class.getName());
		}
		if (imageID == R.drawable.can_panorama) {
			byte[] cmdChange = new byte[3];
			cmdChange[0] = (byte) 0xC7;
			cmdChange[1] = 0x01;
			cmdChange[2] = 0x01;
			sendCmdToCan(cmdChange, cmdChange.length);
			canActivity.getCanService().getBaseDecorder().handle360Video(true);
		}
		if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
	}

	/**=====================附件协议3.2=========================================================**/

	private void readCarInfo(byte[] pData, int size){
		switch(pData[2]){
			case 0x00:
				readVersionInfo2(pData, size);
				break;
			case 0x01:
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

	private void readVersionInfo2(byte[] pData, int size){
		byte[] data = new byte[size];
		for (int i = 0; i < size - 2; i++) {
			data[i] = pData[i + 2];
		}
		String isoString = "";
		try {
			isoString = new String(data, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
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
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[3], 2,7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data = Util.getData(pData[3], 2, 7);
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

//	ArrayList<ICarInfoItem> myCarInfoList = null;
//	public ArrayList<ICarInfoItem> getCarInfoList()
//	{
//		return myCarInfoList;
//	}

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
		if(myCarInfoList==null) {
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
			if(Util.getData(pData[3], 0, 2) == 0) {
				item_rain_brush.setValue(getStr(R.string.raise_rainbrush_off));
			}else {
				item_rain_brush.setValue(Util.getData(pData[3], 0, 2)
						+ getStr(R.string.raise_rank));
			}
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
//		myCarInfoList = null;
//		myCarInfoList=new ArrayList<ICarInfoItem>();
		if(myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
		}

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

		checkout(Util.getData(pData[7], 5), item_right_safetybelt);
		checkout(Util.getData(pData[7], 4), item_handpark);
		checkout(Util.getData(pData[7], 3), item_left_safetybelt);
		checkout(Util.getData(pData[7], 2), item_acc);
		checkout(Util.getData(pData[7], 1), item_reverse);
		checkout(Util.getData(pData[7], 0), item_light);
		checkout(Util.getData(pData[8], 7), item_instant_oil);
		checkout(Util.getData(pData[8], 6), item_average_oil);

		if(Util.getData(pData[9], 7) == 1) {
			hasAngle = true;
		} else {
			hasAngle = false;
		}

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

	@Override
	public void ModeChangCallBack(int curMode, String packageName) {
		super.ModeChangCallBack(curMode, packageName);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_JC){
			byte[] data = new byte[4];
			data[0] = (byte) 0xC0;
			data[1] = 0x02;
			switch(curMode){
				case AppMode.TUNER:
					RadioInfo();
					return;
				case AppMode.MUSIC:
				case AppMode.VIDEO:
					//USBMusicInfo()
					return;
				case AppMode.BTHFP:
					//BtInfo()
					return;
				case AppMode.AUX:
					data[2] = 0x07;
					break;
				case POWER_OFF:
					default:
					data[2] = 0x00;
					break;
			}
			sendCmdToCan(data,data.length);
		}
	}

	@Override
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
//		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_JC){
			Calendar mCalendar = Calendar.getInstance();
			if(mCalendar.get(Calendar.SECOND)%10 == 0) {
				byte[] data =  new byte[4];
				data[0] = (byte) 0xC8;
				data[1] = 0x02;
				data[2] = (byte) mCalendar.get(Calendar.MINUTE);
				data[3] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
				sendCmdToCan(data, data.length);
			}
//		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_08Lancer){
			sendStringCmd("EE026001");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_19OLD){
			sendStringCmd("EE026002");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_19OLD_SingleHVAC){
			sendStringCmd("EE026003");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_22PJL_IMPORT){
			sendStringCmd("EE026004");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_22PJL_IMPORT_SingleHVAC){
			sendStringCmd("EE026005");
		} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20Outlander_Dual){
			sendStringCmd("EE026006");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20Outlander_Single){
			sendStringCmd("EE026007");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_2024XPander){
			sendStringCmd("EE026008");
		}else {
			sendStringCmd("EE026000");
		}
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
//		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_JC){
			String className = "UTF-16BE";
			byte[] ID3data = new byte[34];
			ID3data[0] = (byte) 0xC0;
			ID3data[1] = (byte) 32;
			ID3data[2] = 0x08;
			ID3data[3] = 0x10;
			//歌曲名
			ID3data[4] = 0x01;
			ID3data[5] = 28;
			if (MediaInfo.MediaInfo_mTitle.length() > 0) {
				try {
					int len = MediaInfo.MediaInfo_mTitle.getBytes(className).length;
					byte[] TitleArray = new byte[len];
					TitleArray = MediaInfo.MediaInfo_mTitle.getBytes(className);
					if (TitleArray.length > 28) {
						System.arraycopy(TitleArray, 0, ID3data, 6, 28);
					} else {
						System.arraycopy(TitleArray, 0, ID3data, 6,TitleArray.length);
					}
				} catch (UnsupportedEncodingException e) {
					// // TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			sendCmdToCan(ID3data,ID3data.length);
			//演唱者
			ID3data[4] = 0x02;
			ID3data[5] = 28;
			for(int i=6; i<34; i++){
				ID3data[i] = 0;
			}
			if (MediaInfo.MediaInfo_mArts.length() > 0) {
				try {
					int len = MediaInfo.MediaInfo_mArts.getBytes(className).length;
					byte[] TitleArray = new byte[len];
					TitleArray = MediaInfo.MediaInfo_mArts.getBytes(className);
					if (TitleArray.length > 28) {
						System.arraycopy(TitleArray, 0, ID3data, 6, 28);
					} else {
						System.arraycopy(TitleArray, 0, ID3data, 6,TitleArray.length);
					}
				} catch (UnsupportedEncodingException e) {
					// // TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			sendCmdDelay400ms(ID3data);

//		}
	}

	private void sendCmdDelay400ms(byte[] ID3data){
		final byte[] data = ID3data;
		mHandler.postDelayed(new Runnable() {
			@Override
			public void run() {
				sendCmdToCan(data,data.length);
			}
		},400);
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
//		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_JC){
			byte[] data = new byte[7];
			data[0] = (byte) 0xC0;
			data[1] = 0x05;
			data[2] = 0x01;
			if (RadioInfoData.RadioInfo_band == 0) {//FM1
				data[3] = 0x01;
			}else if (RadioInfoData.RadioInfo_band == 1) {//FM2
				data[3] = 0x02;
			}else if (RadioInfoData.RadioInfo_band == 2) {//FM3
				data[3] = 0x03;
			}else if (RadioInfoData.RadioInfo_band == 3) {//AM1
				data[3] = 0x11;
			}else if (RadioInfoData.RadioInfo_band == 4) {//AM2
				data[3] = 0x12;
			}
			data[4] = (byte) (RadioInfoData.RadioInfo_Freq&0xFF);
			data[5] = (byte) (RadioInfoData.RadioInfo_Freq>>8);
			data[6] = (byte) RadioInfoData.RadioInfo_FreqNum;
			sendCmdToCan(data, data.length);
//		}
		return false;
	}

	@Override
	public void BtInfo(int type) {
		super.BtInfo(type);
//		if(type == BTinfo2.BT_INFO
//				&& CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_JC) {
			byte[] data = new byte[27];
			data[0] = (byte) 0xC0;
			data[1] = 25;
			data[2] = 0x05;
			if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE){
				data[3] = 0x00;
			}else if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
				data[3] = 0x01;
			}else if(BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
				data[3] = 0x02;
			}else if(BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING){
				data[3] = 0x03;
			}//0x04
			data[4] = 0x10;
			//电话姓名
			data[5] = 0x01;
			try{
				byte[] name = BTinfo.mBTCALLUser.getBytes("UTF-16BE");
				data[6] = (byte) name.length;
				if(name.length >= 20) {
					for (int i = 0; i < 20; i++) {
						data[7+i] = name[i];
					}
				}else if(name.length > 0){
					for (int i = 0; i < name.length; i++) {
						data[7+i] = name[i];
					}
				}
			}catch (Exception e){
				e.printStackTrace();
			}
			sendCmdToCan(data,data.length);
			//电话号码
			data[5] = 0x02;
			for(int i=6; i<27; i++){
				data[i] = 0;
			}
			try{
				byte[] number = BTinfo.mBTCALLNumber.getBytes("UTF-16BE");
				data[6] = (byte) number.length;
				if(number.length >= 20) {
					for (int i = 0; i < 20; i++) {
						data[7+i] = number[i];
					}
				}else if(number.length > 0){
					for (int i = 0; i < number.length; i++) {
						data[7+i] = number[i];
					}
				}
			}catch (Exception e){
				e.printStackTrace();
			}
			sendCmdDelay400ms(data);
//		}
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020001");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8020000");
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020101");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8020100");
				}
				break;
			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020201");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8020200");
				}
				break;
			case R.id.air_set_dual:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020301");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8020300");
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020601");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8020600");
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020B01");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8020B00");
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020C01");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8020C00");
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020D01");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8020D00");
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020E01");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8020E00");
				}
				break;
			case R.id.air_set_right_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020F01");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8020F00");
				}
				break;
			case R.id.air_set_right_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8021001");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8021000");
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8021101");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8021100");
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8021501");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8021500");
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8021701");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8021700");
				}
				break;
			case R.id.air_set_mode_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8021C01");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8021C00");
				}
				break;
			case R.id.air_set_mode_sub:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8021D01");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8021D00");
				}
				break;
			case R.id.air_set_rear_switch:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8022001");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A8022000");
				}
				break;
			case R.id.air_set_rest:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A802FF01");
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("A802FF00");
				}
				break;

			default:
				break;
		}
		return super.callBackOnTouch(v, event);
	}


	@Override
	public void deal360() {
		super.deal360();
		handle360Video(true);
	}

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
