package com.hcn.autocan.oudi.jac.IEV6;

import java.io.UnsupportedEncodingException;
import java.text.DecimalFormat;
import java.util.Arrays;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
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

public class Jac_IEV6E_DataDecorder extends CanDataBaseDecorder {
	private String TAG = "jac";

	private int mCurMinute = -1;
	CanbusData_IEV6 mCanbusData = null;
	private int[] doorValue = new int[6];
	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;

	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_dual,
			R.id.air_set_ion,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_up,
			R.id.air_set_wind_down
	};

	int [] VISIBLE_ID= {
			R.id.air_set_air_off_on,
			R.id.air_set_auto,
			R.id.air_set_ac,
			R.id.air_set_ac_max,
			R.id.air_set_cycle_btn,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_mode
	};

	public Jac_IEV6E_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mCanbusData = new CanbusData_IEV6();

		air_obj=new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);

	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub

		if(CanApp.getCanBusType() == AutoCanBusType.OD_HANTENG_X5 ||
				CanApp.getCanBusType() == AutoCanBusType.OD_JAC_IEV6E){
			int[][] menuItem = {{R.drawable.can_tpms, R.string.TPMS},
					{R.drawable.can_setting, R.string.main_canset},
					{R.drawable.can_air, R.string.main_carAir},};
			return menuItem;
		} else {
			return null;
		}
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub 
		switch (pData[0]) {

		case 0x20:

			if ((pData[3] & 0xff) == 1) {
				handleSWCPress(pData[2] & 0xFF);
			} else if ((pData[3] & 0xff) == 2) {
				handleSWCContinuePress();
			} else {
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;
		case 0x21:
			if ((pData[3] & 0xff) == 1) {
				handlePanelPress(pData[2] & 0xFF);
			} else if ((pData[3] & 0xff) == 2) {
				handleSWCContinuePress();
			} else {
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;

		case 0x22:
			ReadRearRadarInfo(pData, size);
			break;
		case 0x23:
			ReadFrontRadarInfo(pData, size);
			break;
		case 0x24:
			ReadAirInfo(pData, size);
			break;
		case 0x28:
			ReadDoorInfo(pData, size);
			break;
		case 0x29:
			ReadAngleInfo(pData, size);
			break;
		case 0x36:
			ReadOuterTemp(pData);
			break;
		case 0x38:
			ReadTpmsInfo(pData);
			break;
		case 0x39:
			ReadTpmsAlarm(pData);
			break;
		case 0x41:
			ReadSettingInfo(pData);
			break;
		case 0x7F:// version
			ReadVersionInfo(pData, size);
			break;

		}
		NotifyUI(mCanbusData, 0);

		return false;
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		if (AccOn == 1) {
			byte[] pData = new byte[3];
			pData[0] = (byte) 0x90;
			pData[1] = 0x01;
			pData[2] = 0x22;
			sendCmdToCan(pData, pData.length);
		} else {
			for (int i = 0; i < doorValue.length; i++) {
				doorValue[i] = 0;
			}
		}
	}

	public void handlePanelPress(int keycode) {
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
		
		case 0x01:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x02:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x03:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x04:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x05:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x09:
		case 0x0B:
			mCurrentSWCKeyCode = K_SETUP;
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			break;
		case 0x0C:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x0D:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x0E:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			break;
		
		}
		
	}
	
	private void ReadSettingInfo(byte[] pData) {
		mCanbusData.itemData[0][6] = Util.getData(pData[2], 4, 7);//pData[2] & 0xFF;
		mCanbusData.itemData[1][6] = Util.getData(pData[2], 3);//pData[2] & 0xFF;
		mCanbusData.itemData[2][6] = Util.getData(pData[2], 2);//pData[3] & 0xFF;
		mCanbusData.itemData[3][6] = pData[3] & 0xFF;
		mCanbusData.itemData[4][6] = pData[4] & 0xFF;
		mCanbusData.itemData[5][6] = pData[5] & 0xFF;
		mCanbusData.itemData[6][6] = pData[6] & 0xFF;
		mCanbusData.itemData[7][6] = pData[7] & 0xFF;
		mCanbusData.itemData[8][6] = pData[8] & 0xFF;
		mCanbusData.itemData[9][6] = pData[9] & 0xFF;
		mCanbusData.getSettingList();

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
	}

	private void ReadTpmsAlarm(byte[] pData) {
		mCanbusData.mFLSensor = Util.getData(pData[2], 7);
		mCanbusData.mFLLowPress = Util.getData(pData[2], 6);
		mCanbusData.mFLHighPress = Util.getData(pData[2], 5);
		mCanbusData.mFRSensor = Util.getData(pData[2], 4);
		mCanbusData.mFRLowPress = Util.getData(pData[2], 3);
		mCanbusData.mFRHighPress = Util.getData(pData[2], 2);
		mCanbusData.mRRSensor = Util.getData(pData[3], 7);
		mCanbusData.mRRLowPress = Util.getData(pData[3], 6);
		mCanbusData.mRRHighPress = Util.getData(pData[3], 5);
		mCanbusData.mRLSensor = Util.getData(pData[3], 4);
		mCanbusData.mRLLowPress = Util.getData(pData[3], 3);
		mCanbusData.mRLHighPress = Util.getData(pData[3], 2);
		mCanbusData.mTpmsSystem = Util.getData(pData[3], 0);
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
	}

	private void ReadTpmsInfo(byte[] pData) {
		mCanbusData.mFLTemp = (pData[2] & 0xFF) - 40;
		mCanbusData.mFRTemp = (pData[3] & 0xFF) - 40;
		mCanbusData.mRLTemp = (pData[4] & 0xFF) - 40;
		mCanbusData.mRRTemp = (pData[5] & 0xFF) - 40;
		DecimalFormat df = new DecimalFormat("#.#");
		mCanbusData.mFLPress = Float.parseFloat(df
				.format(((pData[6] & 0xFF) * 1.373)));
		mCanbusData.mFRPress = Float.parseFloat(df
				.format(((pData[7] & 0xFF) * 1.373)));
		mCanbusData.mRLPress = Float.parseFloat(df
				.format(((pData[8] & 0xFF) * 1.373)));
		mCanbusData.mRRPress = Float.parseFloat(df
				.format(((pData[9] & 0xFF) * 1.373)));
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
	}

	private void ReadFrontRadarInfo(byte[] pData, int size) {
		if (pData[2] == 0x00) {
			mRadarVedioView.mFrontLeft = 8;
			mRadarView.mFrontLeft = 8;
		} else {
			mRadarVedioView.mFrontLeft = GetRadarLevel(
					Util.byteToInt(pData[2]), 4);
			mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}

		if (pData[3] == 0x00) {
			mRadarVedioView.mFrontMidLeft = 8;
			mRadarView.mFrontMidLeft = 8;
		} else {
			mRadarVedioView.mFrontMidLeft = GetRadarLevel(
					Util.byteToInt(pData[3]), 4);
			mRadarView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[3]),
					4);
		}

		if (pData[4] == 0x00) {
			mRadarVedioView.mFrontMidRight = 8;
			mRadarView.mFrontMidRight = 8;
		} else {
			mRadarVedioView.mFrontMidRight = GetRadarLevel(
					Util.byteToInt(pData[4]), 4);
			mRadarView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[4]),
					4);
		}

		if (pData[5] == 0x00) {
			mRadarVedioView.mFrontRight = 8;
			mRadarView.mFrontRight = 8;
		} else {
			mRadarVedioView.mFrontRight = GetRadarLevel(
					Util.byteToInt(pData[5]), 4);
			mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
		}

		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}

	private void ReadRearRadarInfo(byte[] pData, int size) {

		if (pData[2] == 0x00) {
			mRadarVedioView.mRearLeft = 8;
			mRadarView.mRearLeft = 8;
		} else {
			mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]),
					4);
			mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}
		if (pData[3] == 0x00) {
			mRadarVedioView.mRearMidLeft = 8;
			mRadarView.mRearMidLeft = 8;
		} else {
			mRadarVedioView.mRearMidLeft = GetRadarLevel(
					Util.byteToInt(pData[3]), 4);
			mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
		}
		if (pData[4] == 0x00) {
			mRadarVedioView.mRearMidRight = 8;
			mRadarView.mRearMidRight = 8;
		} else {
			mRadarVedioView.mRearMidRight = GetRadarLevel(
					Util.byteToInt(pData[4]), 4);
			mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]),
					4);
		}
		if (pData[5] == 0x00) {
			mRadarVedioView.mRearRight = 8;
			mRadarView.mRearRight = 8;
		} else {
			mRadarVedioView.mRearRight = GetRadarLevel(
					Util.byteToInt(pData[5]), 4);
			mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
		}

		/*
		 * Message msg = new Message(); msg.arg1 = Util.getData(pData[6], 7);
		 * mRadarSwitchHandler.sendMessage(msg);
		 */

		if (mbackCarStatus == START) {

			mRadarVedioView.RefreshUpdata();
		} else {
			// mRadarView.Refresh();
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}

	}

	private Handler mRadarSwitchHandler = new Handler() {
		public void handleMessage(Message msg) {
			RelativeLayout relLayout = (RelativeLayout) mRadarVedioView
					.getLayout().findViewById(R.id.radar_right_show_layout);
			if (msg.arg1 == 1) {
				relLayout.setVisibility(View.VISIBLE);
			} else {
				relLayout.setVisibility(View.GONE);
			}
			relLayout = null;
		};
	};

	private int GetRadarLevel(int data, int max) {

		int level = 0;

		if (max == 3) {
			if (data == 1) {
				level = 1;
			} else if (data == 2) {
				level = 4;
			} else if (data == 3) {
				level = 7;
			} else {
				level = 8;
			}
		} else if (max == 4) {
			if (data == 1) {
				level = 7;
			} else if (data == 2) {
				level = 5;
			} else if (data == 3) {
				level = 3;
			} else if (data == 4) {
				level = 1;
			} else {
				level = 8;
			}
		}

		return level;
	}

	/**
	 * @param pData
	 *            -1 表示右 1表示左
	 * */
	private void ReadAngleInfo(byte[] pData, int size) {

		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((pData[2] & 0xFF) << 8) + (pData[3] & 0xFF));
		// short tmpdata = 100;
		Log.e(TAG, "tmpdata:" + tmpdata);
		if (tmpdata < 0) {
			direction = -1;
			eps = (int) (-(tmpdata * 54.0) / 0x15C2);
		} else {
			direction = 1;
			eps = (int) ((tmpdata * 54.0) / 0x15C2);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}

	private void ReadDoorInfo(byte[] pData, int size) {
		int[] doorInfos = new int[6];

		mDoorView.mFrontLeft = doorInfos[0] = Util.getData(pData[2], 6, 6);
		mDoorView.mFrontRight = doorInfos[1] = Util.getData(pData[2], 7, 7);
		mDoorView.mRearLeft = doorInfos[2] = Util.getData(pData[2], 4, 4);
		mDoorView.mRearRight = doorInfos[3] = Util.getData(pData[2], 5, 5);
		mDoorView.mRear = doorInfos[4] = Util.getData(pData[2], 3, 3);
		mDoorView.mFront = doorInfos[5] = Util.getData(pData[2], 2);

		Log.e(TAG, "mFrontLeft:" + mDoorView.mFrontLeft);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		Log.e(TAG, "nIsHasOneOpen:" + nIsHasOneOpen);
		if (!Arrays.equals(doorInfos, doorValue)) {
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		doorValue = doorInfos;
	}

	int  old_outdoor_data=0;
	//判断是否温度等级显示
	boolean is_level=false;
	private void ReadAirInfo(byte[] pData, int size) {

		//温度等级
		if(Util.getData(pData[8],7,7)==1){
			int level=Util.getData(pData[8],0,6);
			if(level==0x01){
				air_obj.setLeftTemp("LOW");
				air_obj.setRightTemp("LOW");
			}else if(level==0x0F){
				air_obj.setLeftTemp("HI");
				air_obj.setRightTemp("HI");
			}else if(level>=1&&level<=0x0E){
				String str_temp = level + getStr(R.string.hw_haval_air_level);
				air_obj.setLeftTemp(str_temp);
				air_obj.setRightTemp(str_temp);
			}
			is_level = true;
		}else {
			is_level=false;
		}
		air_obj.airPower(Util.getData(pData[2],7,7));
		air_obj.AC(Util.getData(pData[2],6,6));

		if(Util.getData(pData[2],5,5)==0){
			air_obj.cycleMode(2);
		}else {
			air_obj.cycleMode(1);
		}
		air_obj.autoMode(Util.getData(pData[2],3,3));
		air_obj.dual(Util.getData(pData[2],2,2));
		air_obj.rearDisFog(Util.getData(pData[2],1,1));
		air_obj.frontDisFog(Util.getData(pData[2],0,0));

		air_obj.windMode(dealWindMode(Util.get1byteToShort(pData[3])));

		if(air_obj.getWind_level()>0) {
			air_obj.airPower(1);
		}else {
			air_obj.airPower(0);
		}

		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.get1byteToShort(pData[4]));
		int unit=1;
		String str_unit="℃";
		/*if(unit==0){
			str_unit="℉";
		}else{
			str_unit="℃";
		}*/
		//非等级显示温度的时候 显示温度值
		Log.i(TAG,"is level ?"+is_level);
		int left_temp_data=Util.getData(pData[5],0,6);
		if(!is_level||Util.getData(pData[5],7,7)==1) {
			if (left_temp_data == 0x24) {
				air_obj.setLeftTemp("LOW");
			} else if (left_temp_data == 0x40) {
				air_obj.setLeftTemp("HI");
			} else if (left_temp_data >= 0x25
					&& left_temp_data <= 0x3F) {
				float temp = (float) (18 + (left_temp_data-0x25+1) * 0.5);
//				if(unit==0){
//					temp=9/5*temp+32;
//				}
				air_obj.setLeftTemp("" + temp + str_unit);
			} else {
				air_obj.setLeftTemp("_._");
			}
			int right_temp_data=Util.getData(pData[6],0,6);
			if (right_temp_data == 0x24) {
				air_obj.setRightTemp("LOW");
			} else if (right_temp_data == 0x40) {
				air_obj.setRightTemp("HI");
			} else if (right_temp_data >= 0x25
					&& right_temp_data <= 0x3F) {
				float temp = (float) (18 + (right_temp_data-0x25+1) * 0.5);
//				if(unit==0){
//					temp=9/5*temp+32;
//				}
				air_obj.setRightTemp("" + temp + str_unit);
			} else {
				air_obj.setRightTemp("_._");
			}

		}
		air_obj.leftChairHeat(Util.getData(pData[7],4,7));
		air_obj.rightChairHeat(Util.getData(pData[7],0,3));

		if (CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	private String dealTemp(byte pData) {
		String str_temp = "";
		if (pData == 0x24) {
			str_temp = "LO";
		} else if (pData == 0x40) {
			str_temp = "HI";
		} else if (pData >= 0x25 && pData <= 0x3F) {
			float f_temp = (pData - 0x25) * 0.5f + 18.5f;
			str_temp = f_temp + " ℃";
		} else {
			str_temp = "_._";
		}

		return str_temp;
	}

	/**
	 * @param data
	 * @return
	 */
	private int dealWindMode(int data) {
		switch (data) {
			case 0x1:
				return MyContants.WM_PARALLEL;
			case 0x02:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x03:
				return MyContants.WM_DOWN;
			case 0x04:
				return MyContants.WM_UP_DOWN;

		}
		return 0;
	}
	private void ReadOuterTemp(byte[] data){
		int tag = Util.getData(data[2], 7);
		if(tag == 0){
			mCanbusData.outdoortemp = Util.getData(data[2], 0, 6) + " ℃";
		}else{
			mCanbusData.outdoortemp = "-"+Util.getData(data[2], 0, 6) + " ℃";
		}
		
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
	}
	
	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	public void handleSWCPress(int keycode) {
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
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x09:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			
			break;
		case 0x0b:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			break;
		case 0x0C:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			break;
		case 0x12:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x80:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			break;
		case 0x81:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
				mCurrentSWCKeyCode = K_SETUP;
			}else{
			    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			}
			break;
		case 0x82:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			}
			break;
		case 0x83:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			}
			break;
		case 0x84:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			}
			break;
		case 0x85:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3 ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			}else{
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
			}
			break;
		case 0x86:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x87:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI
			||CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			}
			break;
		case 0x88:
			mCurrentSWCKeyCode = K_SETUP;
			break;
		case 0x89:
			break;
		case 0x8A:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			}
			break;
		case 0x8B:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
			}else{
				mCurrentSWCKeyCode = K_SETUP;
			}
			break;
		case 0x8C:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			break;
		case 0x8D:
			break;
		case 0x8E:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;

		}

	}

	public void handleSWCRelease(int keycode) {

		Log.e(TAG, "handleSWCRelease");
		if (mCurrentSWCKeyCode == 0) {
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

	private void ReadVersionInfo(byte[] pData, int size) {

		String isoString = "";
		try {
			isoString = new String(pData, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		Log.e(TAG, "length:" + pData.length);
		isoString = isoString.substring(2, size);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);

	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_IEV6();
		}
		return mCanbusData;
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
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		switch (wParam) {
		case canBusSendTimeSetData:
			byte[] pData = new byte[5];
			pData[0] = (byte) 0xC9;
			pData[1] = (byte) 0x03;
			Time t = new Time();
			t.setToNow();
			pData[2] = (byte) t.minute;
			pData[3] = (byte) t.hour; // 0-23
			ContentResolver cv = mServiceContext.getContentResolver();
			String format = Settings.System.getString(cv, android.provider.Settings.System.TIME_12_24);
			if(format==null||format.equals("12")){
				pData[4] = 0;
			}else{
				pData[4] = 1;
			}

			sendCmdToCan(pData, pData.length);

			break;
		}
		return super.SendData(wParam, lParamH, lParamL);

	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
		// SendData(canBusMediaInfo, 0, 0);
		sendMediaInfo();
	}

	private int mCurSource = -1;

	private void sendMediaInfo() {

		byte[] sendData = new byte[17];

		sendData[0] = (byte) 0xC6;
		sendData[1] = 0x0e;
		sendData[2] = 0x02;
		sendData[3] = (byte) (MediaInfo.mCurrentIndex >> 8);
		sendData[4] = (byte) MediaInfo.mCurrentIndex;

		if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
			sendCmdToCan(sendData, sendData.length);
		}
	}
	
	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		super.ModeChangCallBack(curMode, arg1);
		mCurSource = curMode;
		byte[] data = new byte[17];
		data[0] = (byte) 0xC6;
		data[1] = 0x0E;
		switch (curMode) {
		case AppMode.TUNER:
			RadioInfo();
			return;
		case AppMode.MUSIC:
		case AppMode.VIDEO:
			sendMediaInfo();
			return;
		case AppMode.NAVI:
			data[2] = 0x08;
			break;
		case AppMode.IPOD:
			break;
		case AppMode.AUX:
			data[2] = 0x07;
			break;
		
		case AppMode.BTA2DP: 
			data[2] = 0x04;
			break;
		}
		sendCmdToCan(data, data.length);
	}
	
	@Override
	public void RequestData() {
		byte[] pData = new byte[3];
		pData[0] = (byte) 0x90;
		pData[1] = 0x01;
		
		pData[2] = 0x28;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x36;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x23;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x7F;
		sendCmdToCan(pData, pData.length);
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
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		byte[] data = new byte[3];
		data[0] = (byte) 0xC4;
		data[1] = 0x01;
		data[2] = (byte) (vol % 30);
		sendCmdToCan(data, data.length);
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		byte[] data = new byte[17];
		data[0] = (byte) 0xC6;
		data[1] = 0x0E;
		Log.e(TAG, ""+RadioInfoData.RadioInfo_Freq);
		switch (RadioInfoData.RadioInfo_band) {
		case 0:
		case 1:
		case 2:
			data[2] = 0x00;
			data[3] = (byte) (RadioInfoData.RadioInfo_Freq >> 8);
			data[4] = (byte) RadioInfoData.RadioInfo_Freq;
			break;
		
		case 3:
		case 4:
			data[2] = 0x01;
			data[3] = (byte) (RadioInfoData.RadioInfo_Freq << 8);
			data[4] = (byte) RadioInfoData.RadioInfo_Freq;
			break;

		default:
			break;
		}
		sendCmdToCan(data, data.length);
		return false;
	}
	int wind_mode=1;
	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[8];
		cmdByte[0] = (byte) 0xC7;
		cmdByte[1] = 0x06;
		cmdByte[2] = 0x00;
		cmdByte[3] = 0x00;
		cmdByte[4] = 0x00;
		cmdByte[5] = 0x00;
		cmdByte[6] = 0x00;
		cmdByte[7] = 0x00;
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) (0x01 << 7);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					if(wind_mode<=5){
						wind_mode++;
					}else {
						wind_mode=1;
					}
					cmdByte[2] = (byte)(wind_mode<<5);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x01 << 5;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x01 << 4;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x01  ;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x01 << 1;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[4] = 0x01 << 2;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[4] = 0x00;
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[4] = 0x01 << 1;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[4] = 0x00;
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[4] = 0x01;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[4] = 0x00;
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[5] = 0x01 << 1;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[5] = 0x00;
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[5] = 0x01;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[5] = 0x00;
				}
				break;
			case R.id.air_set_ac_max:
//				if (event.getAction() == MotionEvent.ACTION_DOWN) {
//					cmdByte[2] = 0x01;
//				} else if (event.getAction() == MotionEvent.ACTION_UP) {
//					cmdByte[2] = 0x00;
//				}
				break;
			case R.id.air_set_left_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[7] = 0x01;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[7] = 0x00;
				}
				break;
			case R.id.air_set_right_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[7] = 0x01<<1;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[7] = 0x00;
				}
				break;

		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}

		return super.callBackOnTouch(v, event);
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


	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (canActivity == null) {
			return;
		}
		if(imageID == R.drawable.can_setting){
			canActivity.switchFragment(Jac_IEV6_SettingFragment.class.getName());
		}else if(imageID == R.drawable.can_air){
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}else if(imageID == R.drawable.can_tpms){
			canActivity.switchFragment(JacIEV6TPMSFragment.class.getName());
		}
	}
}
