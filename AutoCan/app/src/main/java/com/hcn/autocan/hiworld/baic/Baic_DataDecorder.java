package com.hcn.autocan.hiworld.baic;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.Honda.HDF1_OIL_Fragment;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.common.*;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class Baic_DataDecorder extends CanDataBaseDecorder {
	private String TAG = "Baic";

	int[][] KiaMenuItemData = { { R.drawable.can_air, R.string.main_carAir} };

	private int mCurMinute = -1;

	CanbusData_Baic mCanbusData = null;
	private int mCurSource = CanDataBaseDecorder.POWER_OFF;

	private byte[] curAirData = new byte[14];
	private float lastOuterTemp = 0.0f;

	private Context mContext;

	private boolean isHandleSwcPress = true;

	//空调
	protected CanAirWindowDisp mAirView;
	private IAir air_obj;

	int[] AIR_INVISIBLE_ID= {
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_mode,
			R.id.air_set_auto,
			R.id.air_set_dual,
			R.id.air_set_ac_max,
			R.id.air_set_wind_up,
	};

	int[] VISIBLE_ID = {
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_down,
	};

	public Baic_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		this.mContext = context;
		mCanbusData = new CanbusData_Baic();
		air_obj = new AIR();
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_18Ev300 ){
			air_obj.setVisibleID(VISIBLE_ID);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		}
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		air_obj.windLevelMax(8);

		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_BJ20) {
			mRadarVedioView.SetRadarDisplay(0, true);
		}
		else {
			mRadarVedioView.SetRadarDisplay(2, true);
		}
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_M50F){
			int[][] MenuItemData = { { R.drawable.can_air, R.string.main_carAir},
					{ R.drawable.can_dvr, R.string.main_dvr}};
			return MenuItemData;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_BJ20){
			int[][] MenuItemData = {{ R.drawable.can_info, R.string.main_carinfo}};
			return MenuItemData;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_18Ev300){
			return KiaMenuItemData;
		} else {
			int[][] MenuItemData = {{ R.drawable.can_dvr, R.string.main_dvr}};
			return MenuItemData;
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

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub 
		switch (pData[1]) {

		case 0x11:
			if ((pData[5] & 0xff) == 1) {
				handleSWCPress(pData[4] & 0xFF);
			} else {
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			ReadAngleInfo(pData, size);
			break;
		case 0x12:
			ReadDoorInfo(pData, size);
			break;
		case 0x21:
			if((pData[3] & 0xFF) == 1){
				handlePanelPress(pData[2] & 0xFF);
			} else {
				handlePanelRelease(mCurrentSWCKeyCode);
			}
			break;
		case 0x22:
			handleKnobKey(pData);
			break;
		case 0x31:
			ReadAirInfo(pData);
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x41:
			ReadRadarInfo(pData, size);
			break;
		case (byte) 0xF0:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case (byte) 0x87:
			ReadSettingInfo(pData);
			break;
		case 0x18:
			ReadCarInfo(pData);
			break;
		case 0x1A:
			read360DoorInfo(pData,size);
			read360AngleInfo(pData,size);
		}
		NotifyUI(mCanbusData, 0);

		return false;
	}

	//车门数据有变化才刷新
	int old_door_data;
	private void read360DoorInfo(byte[] pData, int size){
		if(Util.getData(pData[2],6) == 0){
			return;
		}
		mDoorView.mFrontLeft = Util.getData(pData[3], 7);
		mDoorView.mFrontRight = Util.getData(pData[3], 6);
		mDoorView.mRearLeft = Util.getData(pData[3], 5);
		mDoorView.mRearRight = Util.getData(pData[3], 4);
		mDoorView.mRear = Util.getData(pData[3], 3);
		mDoorView.mFront = Util.getData(pData[3], 2);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;

		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[4], 3, 7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data = Util.getData(pData[4], 3, 7);
	}

	private void read360AngleInfo(byte[] pData, int size){

		if(Util.getData(pData[2],6) == 0){
			return;
		}

		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((pData[8] & 0xFF) << 8) + (pData[9] & 0xFF));
		// short tmpdata = 100;
		if (tmpdata > 0) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 0x021C);
		} else {
			direction = 1;
			eps = (int) ((-tmpdata * 54.0) / 0x021C);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	private void ReadCarInfo(byte[] pData){
		mCanbusData.RightLight = Util.getData(pData[3], 7);
		mCanbusData.LeftLight = Util.getData(pData[3], 6);
		mCanbusData.FlashLight = Util.getData(pData[3], 3);
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
	}
	
	private void ReadSettingInfo(byte[] pData) {

		mCanbusData.itemData[0][2] = Util.getData(pData[2], 7);//(pData[2] & 0xFF);
		mCanbusData.itemData[0][6] = Util.getData(pData[4], 7);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
	}
	
	private void ReadAirInfo(byte[] pData) {

		air_obj.airPower(Util.getData(pData[2], 6));
		air_obj.autoMode(Util.getData(pData[2], 3));
		air_obj.setIon(Util.getData(pData[3], 7));
		air_obj.AC(Util.getData(pData[3], 6));
		if ( Util.getData(pData[3], 4) == 1){
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}
		if ( Util.getData(pData[3], 0) == 1){
			air_obj.cycleMode(3);
		}
		air_obj.rearDisFog(Util.getData(pData[4], 5));
		air_obj.frontDisFog(Util.getData(pData[4], 4));

		switch (pData[6] & 0xFF) {
		case 0x00:
		default:
			air_obj.windMode(MyContants.WM_NULL);
			break;
		case 0x01:
			air_obj.windMode(MyContants.WM_AUTO);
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
		case 0x0B:// 吹前窗
			air_obj.windMode(MyContants.WM_UP);
			break;
		case 0x0C:// 吹前窗吹脚
			air_obj.windMode(MyContants.WM_UP_DOWN);
			break;
		case 0x0D://吹前窗吹身
			air_obj.windMode(MyContants.WM_UP_PARALLEL);
			break;
		case 0x0E://吹前窗吹身吹脚
			air_obj.windMode(MyContants.WM_UP_PARALLEL_DOWN);
			break;
		}
		air_obj.windLevel(pData[7] & 0xff);

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_18Ev300){
			air_obj.setLeftTemp((pData[8] & 0xff)  + "");
		}else {
			if ((pData[8] & 0xff) == 0xFF) {
				air_obj.setLeftTemp("HI");
			} else if ((pData[8] & 0xff) == 0xFE) {
				air_obj.setLeftTemp("LO");
			} else {
				air_obj.setLeftTemp( ((pData[8] & 0xff) * 0.5f) + getStr(R.string.Centigrade));
			}
		}

		if (air_obj.getPowerFlag()== 1 && CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}
	
	private int lastVolKnobValue = 0x00;
	private int lastSelKnobValue = 0x00;
	private void handleKnobKey(byte[] pData){
		if((pData[2]& 0xff) == 1){
			int key = (pData[3] & 0xFF);
			if(key == lastVolKnobValue) {
				return;
			}
			if(key > lastVolKnobValue){
				for(int i=0; i<key-lastVolKnobValue; i++){
					PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
				}
			}else if(key < lastVolKnobValue){
				for(int i=0; i<lastVolKnobValue-key; i++){
					PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
				}
			}
			lastVolKnobValue = key;
		}else if((pData[2]& 0xff) == 2){
			int key = (pData[3] & 0xFF);
			if(key == lastSelKnobValue) {
				return;
			}
			if(key > lastSelKnobValue){
				for(int i=0; i<key-lastSelKnobValue; i++){
					PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN);
				}
			}else if(key < lastSelKnobValue){
				for(int i=0; i<lastSelKnobValue-key; i++){
					PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP);
				}
			}
			lastSelKnobValue = key;
		}
		
	}
	
	public void handlePanelPress(int keycode) {
		if (mCurrentSWCKeyCode != 0) {
			return;
		}
		isHandleSwcPress = false;
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
		case 0x01:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x02:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x03:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			break;
		case 0x09:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x12:
			mCurrentSWCKeyCode =  OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x16:
		    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
		    break;
		case 0x17:
		case 0x19:
		case 0x1B:
		case 0x1C:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x18:
		case 0x1A:
		case 0x1D:
		case 0x1E:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x20:
		    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
		    break;
		case 0x24:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x2B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x3E:
		case 0x4C:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
			|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
		       mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
	         } else {
		       mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
	         }
			break;
		case 0x2C:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x2F:
		    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
		    break;
		case 0x33:
		    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
		    break;
		case 0x45:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x46:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x57:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
			break;
		case 0x58:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
			break;
		case 0x59:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x5A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		}
	}
	
	private int[] doorInfos = null;
	private void ReadDoorInfo(byte[] pData, int size) {

		int[] doorValues = new int[6];
		mDoorView.mFrontLeft = doorValues[0] = Util.getData(pData[4], 7, 7);
		mDoorView.mFrontRight = doorValues[1] = Util.getData(pData[4], 6, 6);
		mDoorView.mRearLeft = doorValues[2] =  Util.getData(pData[4], 5, 5);
		mDoorView.mRearRight = doorValues[3] = Util.getData(pData[4], 4, 4);
		mDoorView.mRear = doorValues[4] =Util.getData(pData[4], 3, 3);
		mDoorView.mFront = doorValues[5] =Util.getData(pData[4], 2, 2); 

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight; 
		if (!Arrays.equals(doorValues, doorInfos)) {
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		doorInfos = doorValues;

	}

	private void ReadRadarInfo(byte[] pData, int size) {

		if ((pData[2] & 0xFF) == 0xFF) {
			mRadarVedioView.mRearLeft = 8;
			mRadarView.mRearLeft = 8;
		} else {
			mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
			mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}

		if ((pData[3] & 0xFF) == 0xFF) {
			mRadarVedioView.mRearMidLeft = 8;
			mRadarView.mRearMidLeft = 8;
		} else {
			mRadarVedioView.mRearMidLeft =GetRadarLevel(Util.byteToInt(pData[3]), 4);
			mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
		}

		if ((pData[4] & 0xFF) == 0xFF) {
			mRadarVedioView.mRearMidRight = 8;
			mRadarView.mRearMidRight = 8;
		} else {
			mRadarVedioView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
			mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
		}

		if ((pData[5] & 0xFF) == 0xFF) {
			mRadarVedioView.mRearRight = 8;
			mRadarView.mRearRight = 8;
		} else {
			mRadarVedioView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
			mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
		}
		
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_18HS_S3L){
		    mRadarVedioView.mFrontLeft = 8;
            mRadarView.mFrontLeft = 8;
            mRadarVedioView.mFrontRight = 8;
            mRadarView.mFrontRight = 8;
		}else{
		    if ((pData[6] & 0xFF) == 0xFF) {
	            mRadarVedioView.mFrontLeft = 8;
	            mRadarView.mFrontLeft = 8;
	        } else {
	            mRadarVedioView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[6]), 4);
	            mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[6]), 4);
	        }
	        if ((pData[9] & 0xFF) == 0xFF) {
	            mRadarVedioView.mFrontRight = 8;
	            mRadarView.mFrontRight = 8;
	        } else {
	            mRadarVedioView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[9]), 4);
	            mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[9]), 4);
	        }
		}

		Message msg = new Message();
		msg.arg1 = (pData[12] & 0xFF);
		mRadarSwitchHandler.sendMessage(msg);
		
		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		} else {
			// mRadarView.Refresh();
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}

	private Handler mRadarSwitchHandler = new Handler(){
		@Override
		public void handleMessage(Message msg) {
			RelativeLayout relLayout=(RelativeLayout)mRadarVedioView.getLayout().findViewById(R.id.radar_right_show_layout);
			if(msg.arg1 == 1){
				relLayout.setVisibility(View.VISIBLE);
			}else {
				relLayout.setVisibility(View.GONE);
			}
			relLayout = null;
		};
	};
	
	private int GetRadarLevel(int data, int length) {

		int level = 0;

		if (length == 2) {
			if (data == 1) {
				level = 7;
			} else if (data == 2) {
				level = 1;
			}
		}else if(length == 4){
			if(data == 1){
				level = 7;
			} else if (data == 2){
				level = 5;
			} else if (data == 3){
				level = 3;
			} else if (data == 4){
				level = 1;
			}
		}

		return level;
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
	public void handleSWCPress(int keycode) {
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
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x06:// wc
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		case 0x08:
		    if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_18HS_S3L){
		        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
		                   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
		        }
		        else{
		            mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
	                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
		        }
		    }else{
		        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
	            mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
		    }
			break;
		case 0x09:
		    if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_18HS_S3L){
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
                           mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
            }else{
    			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
    			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            }
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x0B:
		case 0x0C:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x0D://菜单向上方向键
			break;
		case 0x0E://菜单方向键向下键
			break;
		case 0x0F://ok
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x10://back
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			break;
		case 0x65://全景按键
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

		Intent it = null;
		ComponentName cn = null;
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
	public void handleSWCRelease(int keycode) {
		if (mCurrentSWCKeyCode == 0) {
			return;
		}

		if (!isHandleSwcPress) {
			return;
		}

		Intent it = null;
		ComponentName cn = null;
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

	private void ReadAngleInfo(byte[] pData, int size) {
		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((pData[8] & 0xFF) << 8) + (pData[9] & 0xFF));
		// short tmpdata = 100;
		if (tmpdata > 0) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 0x021C);
		} else {
			direction = 1;
			eps = (int) ((-tmpdata * 54.0) / 0x021C);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Baic();
		}
		return mCanbusData;
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

		byte[] pData = new byte[100];
		int len = 0;

		switch (wParam) {

		case canBusMediaInfo:
			if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
				sendMediaInfo();
			}

			return false;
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

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub 
		SendData(canBusMediaInfo, 0, 0);
	}

	@Override
	public void TimeChangCallBack() {
		Time t = new Time();
		t.setToNow();
		if (mCurMinute != t.minute) {
			mCurMinute = t.minute;
			SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
		}
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {}

	@Override
	public void ModeChangCallBack(int arg0, String arg1) {
		byte[] pData = new byte[15];
		mCurSource = arg0;
		switch (arg0) {
		case AppMode.TUNER:
			RadioInfo();
			return;
		case AppMode.MUSIC:
		case AppMode.VIDEO:
			pData[2] = 0x0d;
			break;
		case AppMode.DVD:
			pData[2] = 0x07;
			break;
		case AppMode.TV:
			pData[2] = 0x08;
			break;
		case AppMode.NAVI:
			pData[2] = 0x09;
			break;
		case AppMode.IPOD:
			pData[2] = 0x0b;
			break;
		case AppMode.AUX:
			pData[2] = 0x0c;
			break;
		
		case AppMode.BTA2DP: 
			pData[2] = 0x17;
			break;
		
		}
		
		pData[0] = 0x0d;
		
		pData[1] = (byte) 0x91;
		
		
		sendCmdToCan(pData, pData.length);
	}
	
	/*@Override
	public void BtInfo(int type) {
		super.BtInfo(type);

		byte[] pData = new byte[50];
		pData[0] = (byte) 0x1B;
		pData[1] = (byte) 0xCD;
		Log.e(TAG, "btStatus :" + BTinfo2.bt_status + "  type:" + type);
		if (type == 3) {
			if (BTinfo.state == 0) {
				pData[2] = (byte) 0x06;
			} else {
				pData[2] = (byte) 0x07;
			}
		}
		if (type == 4 || type == 6) {
			switch (BTinfo2.bt_status) {
			case BTinfo2.CALL_STATE_INCALL:
				pData[2] = 0x04;
				break;
			case BTinfo2.CALL_STATE_RINGING:
				pData[2] = 0x01;
				break;
			case BTinfo2.CALL_STATE_DIALING:
				pData[2] = 0x02;
				break;
			case BTinfo2.CALL_STATE_FREE:
				pData[2] = 0x00;
				break;
			}
		}

		byte[] tempByteArray = null;
		Log.e(TAG, "mBTCALLUser :" + BTinfo.mBTCALLUser + "  mBTCALLNumber:"
				+ BTinfo.mBTCALLNumber);
		try {
			if (!TextUtils.isEmpty(BTinfo.mBTCALLUser)
					&& !"".equals(BTinfo.mBTCALLUser)) {
				Log.e(TAG, "aaa");
				byte[] data = new byte[50];
				data[0] = 0x20;
				data[1] = (byte) 0xC4;
				tempByteArray = new byte[BTinfo.mBTCALLUser.getBytes("utf-8").length];
				tempByteArray = BTinfo.mBTCALLUser.getBytes("utf-8");
				for (int i = 0; i < tempByteArray.length; i++) {
					data[i + 2] = tempByteArray[i];
				}
				sendCmdToCan(data, data.length);
			}
			if (!TextUtils.isEmpty(BTinfo.mBTCALLNumber)
					&& !"".equals(BTinfo.mBTCALLNumber)) {
				Log.e(TAG, "bbb");
				tempByteArray = new byte[BTinfo.mBTCALLNumber.getBytes("utf-8").length];
				Log.e(TAG, "length:" + tempByteArray.length);

				tempByteArray = BTinfo.mBTCALLNumber.getBytes("utf-8");

				for (int i = 0; i < tempByteArray.length; i++) {
					pData[i + 5] = tempByteArray[i];
				}
				sendCmdToCan(pData, pData.length);
			}
			if ((TextUtils.isEmpty(BTinfo.mBTCALLNumber) || ""
					.equals(BTinfo.mBTCALLNumber))
					&& (TextUtils.isEmpty(BTinfo.mBTCALLUser) || ""
							.equals(BTinfo.mBTCALLUser))) {
				Log.e(TAG, "ccc");
				sendCmdToCan(pData, pData.length);
			}
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		Log.e(TAG, "pData[6]:" + pData[6]);
	}*/
	
	@Override
	public boolean RadioInfo() {
		// // TODO Auto-generated method stub
		byte[] pData = new byte[15];
		String sendData = null;
		if(RadioInfoData.RadioInfo_band == 0){
			pData[2] = 0x01;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
			    sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
			    sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 1){
			pData[2] = 0x02;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 2){
			pData[2] = 0x03;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 3){
			pData[2] = 0x04;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
		}else if(RadioInfoData.RadioInfo_band == 4){
			pData[2] = 0x05;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
		}
		pData[0] = 0x0d;
		pData[1] = (byte) 0x91;
		
		for(int i=0; i<sendData.length(); i++){
			pData[i+3] = (byte) sendData.charAt(i);
		}
		
		if (mCurSource == AppMode.TUNER) {
			Log.e(TAG, "send data success");
			sendCmdToCan(pData, pData.length);
		}

		return false;
	}
	
    private void sendMediaInfo(){
		
		byte[] sendData = new byte[15]; 
		
		sendData[0] = 0x0d;
		sendData[1] = (byte) 0x91;
		sendData[2] = 0x0d;
		
		String index = String.format("%03d", MediaInfo.mCurrentIndex);
		String minute = String.format("%02d", MediaInfo.MediaInfo_CurPos / 60);
		String second = String.format("%02d", MediaInfo.MediaInfo_CurPos % 60);
		
		String sendStr = index + " " + minute + second;
		
		for(int k = 0; k < sendStr.length(); k++){
			sendData[k+3] = (byte) sendStr.charAt(k);
		}
		
		if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
			sendCmdToCan(sendData, sendData.length);
		}
		
		
		
		byte[] pData =new byte[100];
		byte[] pData1 = new byte[100];
		byte[] temArray = null;
		int temp = 16;
		int temp1 = 32;
		int i = 0;
		if (MediaInfo.mUpdateType == 0) {
			try {
				Log.e(TAG, "iso:"+MediaInfo.MediaInfo_mTitle.getBytes("UTF-8").length);
				if (MediaInfo.MediaInfo_mTitle.getBytes("UTF-8").length != 0) {
					temArray = new byte[MediaInfo.MediaInfo_mTitle
							.getBytes("UTF-8").length];
					if (temArray != null) {
						temArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8");
					}
					
				} else {
					temArray = new byte[1];
				}

			for (i = 0; i < temArray.length; i++){
				pData[i + 2] = temArray[i];
			}
			pData[0] = (byte)temp;
			pData[1] = (byte) 0xD3;
			
			if(temArray.length > temp1){
				Log.e(TAG, "temp1:"+temp1);
				int length = 0;
				int len = 0;
				for(int y=0; y<MediaInfo.MediaInfo_mTitle.length(); y++){
					String c = MediaInfo.MediaInfo_mTitle.substring(y, y+1);
					byte[] aa = c.getBytes("utf-8");
					length += aa.length;
					if(length <= temp1){
						for(int s = 0; s<aa.length; s++){
							pData1[s +2 + len] = aa[s];
						}
					}
					len += aa.length;
				}
			}else{
				Log.e(TAG, "temArray:"+temArray.length);
				for(int j = 0; j<temArray.length; j++){
					pData1[j+2] = temArray[j];
				}
			}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				temArray = new byte[1];
				temArray[0] = ' ';
				e.printStackTrace();
			}
			
			pData1[0] = (byte) temp1;
			pData1[1] = (byte) 0x92;
			if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
				sendCmdToCan(pData, temp + 2);
				sendCmdToCan(pData1, temp1+2);
			}

		}
	}
	
	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		byte[] pData = new byte[4];
		pData[0] = 0x02;
		pData[1] = 0x24;
		pData[3] = 0x0C;
		switch (CanApp.getCanBusType()) {
		case AutoCanBusType.eCBT_HW_BAIC_HS_S6:
			pData[2] = 0x04;
			break;
		case AutoCanBusType.eCBT_HW_BAIC_16_X35:
			pData[2] = 0x05;
			break;
		case AutoCanBusType.eCBT_HW_BAIC_M50F:
			pData[2] = 0x06;
			break;
		case AutoCanBusType.eCBT_HW_BAIC_18_X35:
			pData[2] = 0x07;
			break;
		case AutoCanBusType.eCBT_HW_BAIC_18HS_S3L:
		    pData[2] = 0x08;
			break;
		case AutoCanBusType.eCBT_HW_BAIC_18Ev300:
			pData[2] = 0x09;
			break;
		}
		sendCmdToCan(pData, pData.length);
		
		//请求数据
		byte[] requestCmd = new byte[5];
		requestCmd[0] = 0x03;
		requestCmd[1] = 0x6A;
		requestCmd[2] = 0x05;
		requestCmd[3] = 0x01;
		requestCmd[4] = 0x41;
		sendCmdToCan(requestCmd, requestCmd.length);
		requestCmd[4] = (byte) 0xF0;
		sendCmdToCan(requestCmd, requestCmd.length);
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub

	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null){
			return ;
		}
		if (imageID == R.drawable.can_dvr) {
			if(CanApp.GetInstance().getCanService()!=null) {
				CanApp.GetInstance().getCanService().getBaseDecorder().handleRightVideo(true);
			}
		}
		if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
	}

	void SendAirCMD(int cmd, int para){
		byte[] data = new byte[4];
		data[0] = (byte) 0x02;
		data[1] = (byte)0x3D;
		data[2] = (byte) cmd;
		data[3] = (byte) para;
		sendCmdToCan(data,data.length);
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		switch (v.getId()){
			case R.id.air_set_air_off_on:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x01,0x01);
				}else {
					SendAirCMD(0x01,0x00);
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x02,0x01);
				}else {
					SendAirCMD(0x02,0x00);
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x05,0x01);
				}else {
					SendAirCMD(0x05,0x00);
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x06,0x01);
				}else {
					SendAirCMD(0x06,0x00);
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x07,0x01);
				}else {
					SendAirCMD(0x07,0x00);
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					if(air_obj.getWind_level() < air_obj.getWindLevMax()){
						SendAirCMD(0x0B,0x01);
					}
				}else {
					SendAirCMD(0x0B,0x00);
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					if(air_obj.getWind_level() > 0){
						SendAirCMD(0x0C,0x01);
					}
				}else {
					SendAirCMD(0x0C,0x00);
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x0D,0x01);
				}else {
					SendAirCMD(0x0D,0x00);
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x0E,0x01);
				}else {
					SendAirCMD(0x0E,0x00);
				}
				break;
			case R.id.air_set_right_t_add:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x0F,0x01);
				}else {
					SendAirCMD(0x0F,0x00);
				}
				break;
			case R.id.air_set_right_t_dec:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x10,0x01);
				}else {
					SendAirCMD(0x10,0x00);
				}
				break;
			case R.id.air_set_wind_palle:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x1A,0x01);
				}else {
					SendAirCMD(0x1A,0x00);
				}
				break;
			case R.id.air_set_wind_pall_down:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x1B,0x01);
				}else {
					SendAirCMD(0x1B,0x00);
				}
				break;
			case R.id.air_set_wind_up_down:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x1C,0x01);
				}else {
					SendAirCMD(0x1C,0x00);
				}
				break;
			case R.id.air_set_wind_down:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					SendAirCMD(0x1D,0x01);
				}else {
					SendAirCMD(0x1D,0x00);
				}
				break;
		}
		return super.callBackOnTouch(v, event);
	}
}
