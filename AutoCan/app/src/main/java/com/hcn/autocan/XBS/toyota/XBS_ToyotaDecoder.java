package com.hcn.autocan.XBS.toyota;

import android.content.Context;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaEQFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaOilFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaPowerFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaTPMSFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

/**
 * Created by xieyuguang
 * Date: 2020/12/8
 * Description:
 * 鑫巴斯 丰田六合一
 * 文档:鑫巴斯丰田系列串口通信协议V1.14.2.pdf
 */
public class XBS_ToyotaDecoder extends CanDataBaseDecorder {

	private CanbusData_Raise_Toyota mCanbusData;

	int[][] menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_power_n, R.string.main_power },
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_air, R.string.main_carAir },
//			{ R.drawable.can_cd, R.string.main_carcd },
//			{ R.drawable.can_screen, R.string.can_screen },
//			{ R.drawable.can_info, R.string.main_carinfo },
	};

	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj_rear;
	protected CanAirWindowDisp mAirView_rear = null;
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ion,
			R.id.air_set_ac_max,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_steer,
			R.id.air_set_fornt_heat,
	};

	int[] VISIBLE_ID = {
			R.id.air_set_back_heat,
			R.id.air_set_wind_up,
			R.id.air_set_wind_down,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_max_front,
			R.id.air_set_mode_sub,
			R.id.air_set_mode_add,
			R.id.air_set_wind_mode,
			R.id.air_set_follower,
			// R.id.air_set_left_chair_wind,
			// R.id.air_set_right_chair_wind,
	};

	public XBS_ToyotaDecoder(Context mContext) {
		super(mContext);
		mCanbusData = (CanbusData_Raise_Toyota) getCanbusData();
		//
		air_obj = new AIR();
		air_obj_rear = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
		//
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		//
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, true);
		//
		initSetting();

	}

	@Override
	public void RequestData() {

	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Raise_Toyota();
		}
		return mCanbusData;
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch(pData[0]&0xFF){
			case 0x20:
				if(pData[3] == 0x01){
					handleSWCPress(pData[2]&0xFF);
				}else if(pData[3] == 0x00){
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x21://车速
			case 0x22://油耗
			case 0x23:
			case 0x27:
				readOilInfo(pData, size);
				break;
			case 0x24:
				readDoorInfo(pData);
				break;
			case 0x25:
				readTPMSInfo(pData, size);
				break;
			case 0x26:
				readSettingInfo(pData);
				break;
			case 0x28:
				readAirInfo(pData);
				break;
			case 0x29:
				readAngleInfo(pData, size);
				break;
			case 0x1F:
				readPowerInfo(pData, size);
				break;
			case 0x1A://中控使能位
				readSettingAvailable(pData);
				break;
			case 0x30:
				updateVersionInfo(mCanbusData, pData, size);
				break;
			case 0x31:
				readEQValueInfo(pData, size);
				break;
			case 0x32:
				readEQCTRLInfo(pData, size);
				break;
			case 0x50:
				readSettingInfo2(pData);
				break;
			case 0xFD:
				//车身状态
				break;
			case 0xFE:
				//驾驶信息
				break;
			case 0xFC:
				//是否带CAN
				break;
			case 0x1D:
			case 0x1E:
				readRadarInfo(pData, size);
				break;
			case 0x3A:
				readAirRear(pData);
				break;
			case 0x3B:
				//外挂全景360
				break;
		}
		return false;
	}

	@Override
	public int[][] getMainMenuItemData() {
		return menu;
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null){
			return;
		}
		if (imageID == R.drawable.can_setting) {
			((CanActivity) canActivity).switchFragment(HW_SettingFragmet.class.getName());
		}
		if (imageID == R.drawable.can_oil) {
			((CanActivity) canActivity).switchFragment(Raise_ToyotaOilFragment.class.getName());
		}
		if (imageID == R.drawable.can_tpms) {
			((CanActivity) canActivity).switchFragment(Raise_ToyotaTPMSFragment.class.getName());
		}
		if(imageID==R.drawable.can_power_n){
			((CanActivity) canActivity).switchFragment(Raise_ToyotaPowerFragment.class.getName());
		}
		if (imageID == R.drawable.can_eq) {
			((CanActivity) canActivity).switchFragment(Raise_ToyotaEQFragment.class.getName());
		}
		if (imageID == R.drawable.can_air) {
			((CanActivity) canActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if( imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0x00)
			return;//还没有释放按键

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
			case 0x14:
			case 0x85:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
			case 0x13:
			case 0x86:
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x20:
			case 0x21:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x22:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x23:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_A2DP;
				break;
			case 0x24:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x25://Mircast/手机投影
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x83:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
				break;
			case 0x84:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
				break;
			case 0x87:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS,1200);
				break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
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
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	@Override
	public void HandleCanbusMessage(Message msg) {

	}

	@Override
	public void ModeChangCallBack(int curMode, String packageName) {
		super.ModeChangCallBack(curMode, packageName);
		byte[] data = new byte[10];
		data[0] = (byte) 0x82;
		data[1] = 0x08;
		switch(curMode){
			case CanDataBaseDecorder.POWER_OFF:
				data[2] = 0x00;
				break;
			case AppMode.TUNER:
				RadioInfo();
				return;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				//USBInfo处理
				return;
			case AppMode.AUX:
				data[2] = 0x07;
				break;
			case AppMode.BTA2DP:
				data[2] = 0x0B;
				break;
			default:
				return;
		}
		sendCmdToCan(data, data.length);
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
			int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
			String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
		byte[] data = new byte[10];
		data[0] = (byte) 0x82;
		data[1] = 0x08;
		data[2] = 0x08;
		data[3] = 0x02;
		data[4] = (byte) mCurrentIndex;
		data[5] = (byte) (mCurrentIndex>>8);
		data[6] = (byte) mTotleIndex;
		data[7] = (byte) (mTotleIndex>>8);
		data[8] = (byte) mMinute;
		data[9] = (byte) mSecond;
		sendCmdToCan(data, data.length);
		//
		byte[] id3 = new byte[28];
		id3[0] = (byte) 0x87;
		id3[1] = 26;
		id3[2] = 0x01;
		id3[3] = 0x03;
		try {
			byte[] temp = mTitle.getBytes("UTF-16LE");
			if(temp.length > 24){
				System.arraycopy(temp,0,id3,4,24);
			}else{
				System.arraycopy(temp,0,id3,4,temp.length);
			}
			sendCmdToCan(id3, id3.length);
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		try {
			id3[2] = 0x02;
			for(int i=4; i<28; i++){
				id3[i] = 0x00;
			}
			byte[] temp = mArtist.getBytes("UTF-16LE");
			if(temp.length > 24){
				System.arraycopy(temp,0,id3,4,24);
			}else{
				System.arraycopy(temp,0,id3,4,temp.length);
			}
			sendCmdToCan(id3, id3.length);
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		try {
			id3[2] = 0x03;
			for(int i=4; i<28; i++){
				id3[i] = 0x00;
			}
			byte[] temp = mAlbum.getBytes("UTF-16LE");
			if(temp.length > 24){
				System.arraycopy(temp,0,id3,4,24);
			}else{
				System.arraycopy(temp,0,id3,4,temp.length);
			}
			sendCmdToCan(id3, id3.length);
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}

	}

	@Override
	public boolean RadioInfo() {
		byte[] data = new byte[10];
		data[0] = (byte) 0x82;
		data[1] = 0x08;
		data[2] = 0x01;
		data[3] = 0x01;
		if(RadioInfoData.RadioInfo_band == 0){
			data[4] = 0x01;
		}else if(RadioInfoData.RadioInfo_band == 1){
			data[4] = 0x02;
		}else if(RadioInfoData.RadioInfo_band == 2){
			data[4] = 0x03;
		}else if(RadioInfoData.RadioInfo_band == 3){
			data[4] = 0x11;
		}else if(RadioInfoData.RadioInfo_band == 4){
			data[4] = 0x12;
		}
		data[5] = (byte) RadioInfoData.RadioInfo_Freq;
		data[6] = (byte) (RadioInfoData.RadioInfo_Freq>>8);
		data[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
		sendCmdToCan(data, data.length);
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {

	}

	@Override
	public void eqBalanceInfoChang() {

	}

	@Override
	public void BtInfo(int type) {
		super.BtInfo(type);
		byte[] data = new byte[10];
		data[0] = (byte) 0x82;
		data[1] = 0x08;
		data[2] = 0x05;
		data[3] = 0x03;
		switch (type) {
			case 0x01:// mic status
				return;
			case 0x02:// audio status
				return;
			case 0x04:// Call status
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					data[4] = 0x02;
				}
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING){
					data[4] = 0x03;
				}
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
					data[4] = 0x05;
				}else{
					data[4] = 0x01;
				}
				break;
			case 0x03:// connect status
				if (BTinfo.state == BTinfo2.BT_CONNECT_CONNECTED) {
					data[4] = 0x01;
				}
				else if (BTinfo.state == BTinfo2.BT_CONNECT_DISCONNECT) {
					data[4] = 0x00;
				}
				else{
					return;
				}
				break;
			case 0x06: // number and name
				String text = BTinfo.mBTCALLUser;
				if (BTinfo.mBTCALLUser == null || BTinfo.mBTCALLUser.equals("")) {
					text = BTinfo.mBTCALLNumber;
				}
				byte[] ID3_candata = new byte[34];
				ID3_candata[0] = (byte) 0x89;
				ID3_candata[1] = 0x20;//32
				ID3_candata[2] = 0x04;
				ID3_candata[3] = 0x03;
				try {
					byte[] temp = text.getBytes("UTF-16LE");
					if(temp.length > 30) {
						System.arraycopy(temp, 0, ID3_candata, 4, 30);
					}else{
						System.arraycopy(temp, 0, ID3_candata, 4, temp.length);
					}
				} catch (UnsupportedEncodingException e1) {
					// // TODO Auto-generated catch block
					e1.printStackTrace();
				}
				sendCmdToCan(ID3_candata, ID3_candata.length);
				return;
			default:
				return;
		}
		sendCmdToCan(data, data.length);
	}

	//
	private void readOilInfo(byte[] pData, int size) {
		int i = 0;
		double dIndex;
		switch (pData[0]) {
			case 0x21: {
				dIndex = (Util.get1byteToShort(pData[2]) * 256 + Util
						.get1byteToShort(pData[3])) * 0.1;
				if (mCanbusData.m_fAveSpeed != dIndex) {
					i++;
					mCanbusData.m_fAveSpeed = dIndex;
				}
				dIndex = Util.get1byteToShort(pData[4]) * 256
						+ Util.get1byteToShort(pData[5]);
				if (mCanbusData.m_fElapsedTime != dIndex) {
					i++;
					mCanbusData.m_fElapsedTime = dIndex;
				}
				dIndex = Util.get1byteToShort(pData[6]) * 256
						+ Util.get1byteToShort(pData[7]);
				if (mCanbusData.m_fCruisingRange != dIndex) {
					i++;
					mCanbusData.m_fCruisingRange = dIndex;
				}
				dIndex = pData[8];
				if (mCanbusData.m_unitType != dIndex) {
					i++;
					mCanbusData.m_unitType = (byte) dIndex;
				}
			}
			break;
			case 0x22: {
				dIndex = pData[2];
				if (mCanbusData.m_n15Unit != dIndex) {
					i++;
					mCanbusData.m_n15Unit = (byte) dIndex;
				}

				dIndex = (Util.get1byteToShort(pData[3]) * 256 + Util
						.get1byteToShort(pData[4])) * 0.1;
				if (mCanbusData.m_CurrentCousum != dIndex) {
					i++;
					mCanbusData.m_CurrentCousum = dIndex;
				}
			}
			break;
			case 0x23: {
				dIndex = pData[2];
				if (mCanbusData.m_unit != dIndex) {
					i++;
					mCanbusData.m_unit = (byte) dIndex;
					mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
					NotifyUI(mCanbusData, pData[0]);
				}
				if (mCanbusData.m_fCurOil != GetTheOil2(
						Util.get1byteToShort(pData[3]),
						Util.get1byteToShort(pData[4]), (byte) 5)) {
					i++;
					mCanbusData.m_fCurOil = GetTheOil2(
							Util.get1byteToShort(pData[3]),
							Util.get1byteToShort(pData[4]), (byte) 5);
				}

				if (mCanbusData.m_fTrip1Oil != GetTheOil2(
						Util.get1byteToShort(pData[5]),
						Util.get1byteToShort(pData[6]), (byte) 0)) {
					i++;
					mCanbusData.m_fTrip1Oil = GetTheOil2(
							Util.get1byteToShort(pData[5]),
							Util.get1byteToShort(pData[6]), (byte) 0);
				}

				if (mCanbusData.m_fTrip2Oil != GetTheOil2(
						Util.get1byteToShort(pData[7]),
						Util.get1byteToShort(pData[8]), (byte) 1)) {
					i++;
					mCanbusData.m_fTrip2Oil = GetTheOil2(
							Util.get1byteToShort(pData[7]),
							Util.get1byteToShort(pData[8]), (byte) 1);
				}
				if (mCanbusData.m_fTrip3Oil != GetTheOil2(
						Util.get1byteToShort(pData[9]),
						Util.get1byteToShort(pData[10]), (byte) 2)) {
					i++;
					mCanbusData.m_fTrip3Oil = GetTheOil2(
							Util.get1byteToShort(pData[9]),
							Util.get1byteToShort(pData[10]), (byte) 2);
				}

				if (mCanbusData.m_fTrip4Oil != GetTheOil2(
						Util.get1byteToShort(pData[11]),
						Util.get1byteToShort(pData[12]), (byte) 3)) {
					i++;
					mCanbusData.m_fTrip4Oil = GetTheOil2(
							Util.get1byteToShort(pData[11]),
							Util.get1byteToShort(pData[12]), (byte) 3);
				}

				if (mCanbusData.m_fTrip5Oil != GetTheOil2(
						Util.get1byteToShort(pData[13]),
						Util.get1byteToShort(pData[14]), (byte) 4)) {
					i++;
					mCanbusData.m_fTrip5Oil = GetTheOil2(
							Util.get1byteToShort(pData[13]),
							Util.get1byteToShort(pData[14]), (byte) 4);
				}
			}
			break;
			case 0x27: {
				dIndex = pData[2];
				if (mCanbusData.m_n15Unit != dIndex) {
					i++;
					mCanbusData.m_n15Unit = (byte) dIndex;
				}

				if (mCanbusData.m_fOilMinute15 != GetTheOil(
						Util.get1byteToShort(pData[3]),
						Util.get1byteToShort(pData[4]))) {
					i++;
					mCanbusData.m_fOilMinute15 = GetTheOil(
							Util.get1byteToShort(pData[3]),
							Util.get1byteToShort(pData[4]));
				}
				if (mCanbusData.m_fOilMinute14 != GetTheOil(
						Util.get1byteToShort(pData[5]),
						Util.get1byteToShort(pData[6]))) {
					i++;
					mCanbusData.m_fOilMinute14 = GetTheOil(
							Util.get1byteToShort(pData[5]),
							Util.get1byteToShort(pData[6]));
				}

				if (mCanbusData.m_fOilMinute13 != GetTheOil(
						Util.get1byteToShort(pData[7]),
						Util.get1byteToShort(pData[8]))) {
					i++;
					mCanbusData.m_fOilMinute13 = GetTheOil(
							Util.get1byteToShort(pData[7]),
							Util.get1byteToShort(pData[8]));
				}

				if (mCanbusData.m_fOilMinute12 != GetTheOil(
						Util.get1byteToShort(pData[9]),
						Util.get1byteToShort(pData[10]))) {
					i++;
					mCanbusData.m_fOilMinute12 = GetTheOil(
							Util.get1byteToShort(pData[9]),
							Util.get1byteToShort(pData[10]));
				}
				if (mCanbusData.m_fOilMinute11 != GetTheOil(
						Util.get1byteToShort(pData[11]),
						Util.get1byteToShort(pData[12]))) {
					i++;
					mCanbusData.m_fOilMinute11 = GetTheOil(
							Util.get1byteToShort(pData[11]),
							Util.get1byteToShort(pData[12]));
				}
				if (mCanbusData.m_fOilMinute10 != GetTheOil(
						Util.get1byteToShort(pData[13]),
						Util.get1byteToShort(pData[14]))) {
					i++;
					mCanbusData.m_fOilMinute10 = GetTheOil(
							Util.get1byteToShort(pData[13]),
							Util.get1byteToShort(pData[14]));
				}
				if (mCanbusData.m_fOilMinute9 != GetTheOil(
						Util.get1byteToShort(pData[15]),
						Util.get1byteToShort(pData[16]))) {
					i++;
					mCanbusData.m_fOilMinute9 = GetTheOil(
							Util.get1byteToShort(pData[15]),
							Util.get1byteToShort(pData[16]));
				}
				if (mCanbusData.m_fOilMinute8 != GetTheOil(
						Util.get1byteToShort(pData[17]),
						Util.get1byteToShort(pData[18]))) {
					i++;
					mCanbusData.m_fOilMinute8 = GetTheOil(
							Util.get1byteToShort(pData[17]),
							Util.get1byteToShort(pData[18]));
				}
				if (mCanbusData.m_fOilMinute7 != GetTheOil(
						Util.get1byteToShort(pData[19]),
						Util.get1byteToShort(pData[20]))) {
					i++;
					mCanbusData.m_fOilMinute7 = GetTheOil(
							Util.get1byteToShort(pData[19]),
							Util.get1byteToShort(pData[20]));
				}
				if (mCanbusData.m_fOilMinute6 != GetTheOil(
						Util.get1byteToShort(pData[21]),
						Util.get1byteToShort(pData[22]))) {
					i++;
					mCanbusData.m_fOilMinute6 = GetTheOil(
							Util.get1byteToShort(pData[21]),
							Util.get1byteToShort(pData[22]));
				}
				if (mCanbusData.m_fOilMinute5 != GetTheOil(
						Util.get1byteToShort(pData[23]),
						Util.get1byteToShort(pData[24]))) {
					i++;
					mCanbusData.m_fOilMinute5 = GetTheOil(
							Util.get1byteToShort(pData[23]),
							Util.get1byteToShort(pData[24]));
				}
				if (mCanbusData.m_fOilMinute4 != GetTheOil(
						Util.get1byteToShort(pData[25]),
						Util.get1byteToShort(pData[26]))) {
					i++;
					mCanbusData.m_fOilMinute4 = GetTheOil(
							Util.get1byteToShort(pData[25]),
							Util.get1byteToShort(pData[26]));
				}

				if (mCanbusData.m_fOilMinute3 != GetTheOil(
						Util.get1byteToShort(pData[27]),
						Util.get1byteToShort(pData[28]))) {
					i++;
					mCanbusData.m_fOilMinute3 = GetTheOil(
							Util.get1byteToShort(pData[27]),
							Util.get1byteToShort(pData[28]));
				}

				if (mCanbusData.m_fOilMinute2 != GetTheOil(
						Util.get1byteToShort(pData[29]),
						Util.get1byteToShort(pData[30]))) {
					i++;
					mCanbusData.m_fOilMinute2 = GetTheOil(
							Util.get1byteToShort(pData[29]),
							Util.get1byteToShort(pData[30]));
				}

				if (mCanbusData.m_fOilMinute1 != GetTheOil(
						Util.get1byteToShort(pData[31]),
						Util.get1byteToShort(pData[32]))) {
					i++;
					mCanbusData.m_fOilMinute1 = GetTheOil(
							Util.get1byteToShort(pData[31]),
							Util.get1byteToShort(pData[32]));
				}
			}
			break;
		}
		if (i > 0) {
			mCanbusData.setRefreshType(CanBaseData.CanOilType);
			NotifyUI(mCanbusData, pData[0]);
		}
	}

	public float GetTheOil2(short data, short data2, short oilindex) {
		mCanbusData.isHave[oilindex] = 1;
		if (data2 == 0xff && data == 0xff) {
			mCanbusData.isHave[oilindex] = 0;
			return 0;
		}
		return (data * 256 + data2) * 0.1f;
	}

	public float GetTheOil(short data, short data2) {
		if (data2 == 0xff && data == 0xff) {
			return 0xffff * 0.1f;
		}
		return (data * 256 + data2) * 0.1f;
	}

	//
	private int preDoorData = -1;
	private void readDoorInfo(byte[] pData){
		mDoorView.mFront = Util.getData(pData[2], 2);
		mDoorView.mRear = Util.getData(pData[2], 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7);
		int nIsHasOneOpen =
				mDoorView.mFront + mDoorView.mRear
						+ mDoorView.mFrontLeft + mDoorView.mFrontRight
						+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		}else{
			if(Util.getData(pData[2],2,7) != preDoorData) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		preDoorData = Util.getData(pData[2],2,7);
	}

	private void readTPMSInfo(byte[] pData, int size) {
		mCanbusData.m_unit_ppa = (byte) Util.getData(pData[2], 0, 1);
		mCanbusData.m_display_mode = (byte) Util.getData(pData[2], 2, 2);
		mCanbusData.m_sp_show = (byte) Util.getData(pData[2], 5, 5);
		mCanbusData.m_warn_flag = (byte) Util.getData(pData[2], 6, 6);
		mCanbusData.m_tpms_have = (byte) Util.getData(pData[2], 7, 7);

		mCanbusData.m_fl_ppa = (int) (Util.get1byteToShort(pData[3]));
		mCanbusData.m_fr_ppa = (int) (Util.get1byteToShort(pData[4]));
		mCanbusData.m_rl_ppa = (int) (Util.get1byteToShort(pData[5]));
		mCanbusData.m_rr_ppa = (int) (Util.get1byteToShort(pData[6]));
		mCanbusData.m_sp_ppa = (int) (Util.get1byteToShort(pData[7]));

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, 0);
	}

	private void readAngleInfo(byte[] pData, int size) {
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

	private void readPowerInfo(byte[] pData, int size) {
		if (Util.getData(pData[2], 7) == 0x01) {// 是否为油电混合
			menu[3][0] = R.drawable.can_power_n;
		} else {
			menu[3][0] = 0;
		}
		mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
		NotifyUI(mCanbusData, pData[0]);
		mCanbusData.mBattery = Util.getData(pData[2], 0, 2)+1;
		mCanbusData.mMotorToBattery = Util.getData(pData[3], 0);
		mCanbusData.mMotorToWheel = Util.getData(pData[3], 1);
		mCanbusData.mEngineToMotor = Util.getData(pData[3], 2);
		mCanbusData.mEngineToWheel = Util.getData(pData[3], 3);
		mCanbusData.mBatteryToMotor = Util.getData(pData[3], 4);
		mCanbusData.mWheelToMotor = Util.getData(pData[3], 5);
		NotifyUI(mCanbusData, pData[0]);
	}

	private void readRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		if (pData[0] == 0x1E) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 5);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 5);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 5);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5], 5);

			if (Util.getData(pData[6], 0, 2) >= 1
					&& Util.getData(pData[6], 0, 2) <= 5) {
				item_RadarVolume.setItemIndex(Util.getData(pData[6], 0, 2) - 1);
			}
			item_RadarDisplay.setItemIndex(Util.getData(pData[6], 7));
			item_RadarDistance.setItemIndex(Util.getData(pData[6], 3));
			item_RadarFrontDistance.setItemIndex(Util.getData(pData[6],4));

			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[0]);
		}
		if (pData[0] == 0x1D) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 5);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 5);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 5);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 5);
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

	private void readEQCTRLInfo(byte[] pData, int size) {
		mCanbusData.m_bRearPANode = (byte) Util.getData(pData[2], 1);
		mCanbusData.m_bHaveAVM = (byte) Util.getData(pData[2], 2);// 有无全景
		mCanbusData.m_bInAVM = (byte) Util.getData(pData[2], 3);// 是否切入全景

		mCanbusData.m_bPAPower = (byte) Util.getData(pData[2], 6);
//		if (Util.getData(pData[2], 7) == 0x01) {
//			menu[4][0] = R.drawable.can_eq;
//		} else {
//			menu[4][0] = 0;
//		}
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

	private void readEQValueInfo(byte[] pData, int size) {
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

		if (mCanbusData.m_bSoundSwitch != (byte) Util.getData(pData[6], 0, 0)) {
			mCanbusData.m_bSoundSwitch = (byte) Util.getData(pData[6], 0, 0);
		}

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[0]);
	}

	//空调相关
	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	public IAir getAirBean_rear(){
		if (air_obj_rear == null) {
			air_obj_rear = new AIR();
		}
		return air_obj_rear;
	}

	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	public CanAirWindowDisp getAirWindow_rear() {
		if (mAirView_rear == null) {
			mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
					air_obj_rear);
		}
		return mAirView_rear;
	}

	private void readAirInfo(byte[] pData){
		air_obj.airPower(Util.getData(pData[2],7));
		air_obj.AC(Util.getData(pData[2],6));
		if(Util.getData(pData[2],5) == 1) {
			air_obj.cycleMode(1);
		}else{
			air_obj.cycleMode(2);
		}
		air_obj.autoMode(Util.getData(pData[2],3));
		air_obj.dual(Util.getData(pData[2],2));
		air_obj.maxFront(Util.getData(pData[2],1));
		air_obj.rearDisFog(Util.getData(pData[2],0));

		air_obj.windMode(Util.getData(pData[3],5,7));
		air_obj.windLevel(Util.getData(pData[3],0,3));

		if(pData[4] == 0x00){
			air_obj.setLeftTemp("LO");
		}else if(pData[4] == 0x1F){
			air_obj.setLeftTemp("HI");
		}else if(pData[4] == 0x20){
			air_obj.setLeftTemp("16.0℃");
		}else if(pData[4] == 0x21){
			air_obj.setLeftTemp("16.5℃");
		}else if(pData[4] == 0x22){
			air_obj.setLeftTemp("17.0℃");
		}else if(pData[4] == 0x23){
			air_obj.setLeftTemp("17.5℃");
		}else if(pData[4] >= 0x01 && pData[4] <= 0x1D){
			air_obj.setLeftTemp((pData[4]*0.5f + 17.5f)+"℃");
		}else{
			air_obj.setLeftTemp("--");
		}

		if(pData[5] == 0x00){
			air_obj.setRightTemp("LO");
		}else if(pData[5] == 0x1F){
			air_obj.setRightTemp("HI");
		}else if(pData[5] == 0x20){
			air_obj.setRightTemp("16.0℃");
		}else if(pData[5] == 0x21){
			air_obj.setRightTemp("16.5℃");
		}else if(pData[5] == 0x22){
			air_obj.setRightTemp("17.0℃");
		}else if(pData[5] == 0x23){
			air_obj.setRightTemp("17.5℃");
		}else if(pData[5] >= 0x01 && pData[5] <= 0x1D){
			air_obj.setRightTemp((pData[5]*0.5f + 17.5f)+"℃");
		}else{
			air_obj.setRightTemp("--");
		}

		air_obj.setFollower(Util.getData(pData[6],7));
		air_obj.leftChairHeat(Util.getData(pData[6],2,3));
		air_obj.rightChairHeat(Util.getData(pData[6],0,1));

		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
			if (mAirView_rear.getShow()) {
				mAirView_rear.HideMsg();
			}
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
	}

	private void readAirRear(byte[] pData){
		air_obj_rear.airPower(Util.getData(pData[2],7));
		air_obj_rear.autoMode(Util.getData(pData[2],3));
		air_obj_rear.windMode(Util.getData(pData[3],5,7));
		air_obj_rear.windLevel(Util.getData(pData[3],0,3));
		if(pData[5] == 0x00){
			air_obj_rear.setLeftTemp("LO");
		}else if(pData[5] == 0x1F){
			air_obj_rear.setLeftTemp("HI");
		}else if(pData[5] == 0x20){
			air_obj_rear.setLeftTemp("16.0℃");
		}else if(pData[5] == 0x21){
			air_obj_rear.setLeftTemp("16.5℃");
		}else if(pData[5] == 0x22){
			air_obj_rear.setLeftTemp("17.0℃");
		}else if(pData[5] == 0x23){
			air_obj_rear.setLeftTemp("17.5℃");
		}else if(pData[5] >= 0x01 && pData[5] <= 0x1D){
			air_obj_rear.setLeftTemp((pData[5]*0.5f + 17.5f)+"℃");
		}else{
			air_obj_rear.setLeftTemp("--");
		}
		air_obj_rear.setRightTemp("Rear");

		if (CanApp.air_show && air_obj_rear.getPowerFlag() == 1) {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
			mAirView_rear.Refresh();
		} else {
			if (mAirView_rear.getShow()) {
				mAirView_rear.HideMsg();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] data = new byte[4];
		data[0] = (byte) 0x8B;
		data[1] = 0x02;
		switch (v.getId()) {
			case R.id.air_set_fan_add:
				data[2] = 0x01;
				break;
			case R.id.air_set_fan_dec:
				data[2] = 0x02;
				break;
			case R.id.air_set_ac:
				data[2] = 0x03;
				break;
			case R.id.air_set_cycle_btn:
				data[2] = 0x04;
				break;
			case R.id.air_set_wind_palle:
				data[2] = 0x05;
				break;
			case R.id.air_set_wind_down:
				data[2] = 0x06;
				break;
			case R.id.air_set_wind_up_down:
				data[2] = 0x07;
				break;
			case R.id.air_set_wind_pall_down:
				data[2] = 0x08;
				break;
			case R.id.air_set_max_front:
				data[2] = 0x09;
				break;
			case R.id.air_set_back_heat:
				data[2] = 0x0A;
				break;
			case R.id.air_set_auto:
				data[2] = 0x0B;
				break;
			case R.id.air_set_left_t_add:
				data[2] = 0x0C;
				break;
			case R.id.air_set_left_t_dec:
				data[2] = 0x0D;
				break;
			case R.id.air_set_right_t_add:
				data[2] = 0x0E;
				break;
			case R.id.air_set_right_t_dec:
				data[2] = 0x0F;
				break;
			case R.id.air_set_air_off_on:
				data[2] = 0x13;
				break;
				//
			case R.id.air_set_mode_sub:
				data[2] = 0x15;
				break;
			case R.id.air_set_mode_add:
				data[2] = 0x16;
				break;
			case R.id.air_set_dual:
				data[2] = 0x17;
				break;
				//
			case R.id.air_set_follower:
				data[2] = 0x19;
				break;
				//
		}
		if (event.getAction() == MotionEvent.ACTION_UP) {
			data[3] = 0x00;
			sendCmdToCan(data, data.length);
		} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
			data[3] = 0x01;
			sendCmdToCan(data, data.length);
		}
		return super.callBackOnTouch(v, event);
	}

	//设置相关
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}
	//中控设置
	ISettingItem item_Auto_Lock_By_Speed = new SettingItem();
	ISettingItem item_Auto_Lock_By_Shift_FromP = new SettingItem();
	ISettingItem item_Auto_Unlock_By_Shift_ToP = new SettingItem();
	ISettingItem item_Remote_2Press_Unlock = new SettingItem();
	ISettingItem item_DayTime_Running_light = new SettingItem();
	ISettingItem item_Lock_Unlock_Feedback_Tone = new SettingItem();
	ISettingItem item_HeadLamps_On_Sensitivity = new SettingItem();
	ISettingItem item_HeadLamps_Auto_Off_Timer = new SettingItem();
	ISettingItem item_Inside_Light_Off_Time = new SettingItem();
	ISettingItem item_Exterior_Light_Off_Time = new SettingItem();
	ISettingItem item_Key_2Press_Unlock = new SettingItem();
	ISettingItem item_Driver_Side_Door_Open_Unlock = new SettingItem();
	ISettingItem item_Smart_Door_Unlock = new SettingItem();
	ISettingItem item_SmartLock_OneKeyStart = new SettingItem();
	ISettingItem item_Lock_Unlock_Light_Feedback = new SettingItem();
	ISettingItem item_AirWithAutoKey = new SettingItem();
	ISettingItem item_RecycleWithAutoKey = new SettingItem();
	ISettingItem item_ElectricityDoor = new SettingItem();
	ISettingItem item_ReverseCameraLeadingLine = new SettingItem();   //倒车摄像头引导线切换
	ISettingItem item_Convenient_Service = new SettingItem();
	ISettingItem item_ExitCarSteerAdjust = new SettingItem();  //下车时转向柱移动量调节
	//雷达设置
	ISettingItem item_RadarVolume = new SettingItem();
	ISettingItem item_RadarDisplay = new SettingItem();
	ISettingItem item_RadarDistance = new SettingItem();
	ISettingItem item_RadarFrontDistance = new SettingItem();

	private void initSetting(){
		setTitileDialog();
		//
		settingList.clear();
		settingList = addToSettingItem(settingList, item_Auto_Lock_By_Speed);
		settingList = addToSettingItem(settingList, item_Auto_Lock_By_Shift_FromP);
		settingList = addToSettingItem(settingList, item_Auto_Unlock_By_Shift_ToP);
		settingList = addToSettingItem(settingList, item_Remote_2Press_Unlock);
		settingList = addToSettingItem(settingList, item_DayTime_Running_light);
		settingList = addToSettingItem(settingList, item_Lock_Unlock_Feedback_Tone);
		settingList = addToSettingItem(settingList, item_HeadLamps_On_Sensitivity);
		settingList = addToSettingItem(settingList, item_HeadLamps_Auto_Off_Timer);
		settingList = addToSettingItem(settingList, item_Inside_Light_Off_Time);
		settingList = addToSettingItem(settingList, item_Exterior_Light_Off_Time);
		settingList = addToSettingItem(settingList, item_Key_2Press_Unlock);
		settingList = addToSettingItem(settingList, item_Driver_Side_Door_Open_Unlock);
		settingList = addToSettingItem(settingList, item_Smart_Door_Unlock);
		settingList = addToSettingItem(settingList, item_SmartLock_OneKeyStart);
		settingList = addToSettingItem(settingList, item_Lock_Unlock_Light_Feedback);
		settingList = addToSettingItem(settingList, item_AirWithAutoKey);
		settingList = addToSettingItem(settingList, item_RecycleWithAutoKey);
		settingList = addToSettingItem(settingList, item_ElectricityDoor);
		settingList = addToSettingItem(settingList, item_ReverseCameraLeadingLine);
		settingList = addToSettingItem(settingList, item_Convenient_Service);
		settingList = addToSettingItem(settingList, item_ExitCarSteerAdjust);
		//
		settingList = addToSettingItem(settingList, item_RadarVolume);
		settingList = addToSettingItem(settingList, item_RadarDisplay);
		settingList = addToSettingItem(settingList, item_RadarDistance);
		settingList = addToSettingItem(settingList, item_RadarFrontDistance);

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);

		allMenu = addToMenu(allMenu, menuSetting);
	}

	private void setTitileDialog(){
		item_Auto_Lock_By_Speed.setItemTitle(getStr(R.string.E_Auto_Speed));
		String str_sport[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020000", "83020001" } };
		item_Auto_Lock_By_Speed.setItemDialogStr(str_sport);

		item_Auto_Lock_By_Shift_FromP
				.setItemTitle(getStr(R.string.E_Auto_From_P));
		String str_light[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020100", "83020101" } };
		item_Auto_Lock_By_Shift_FromP.setItemDialogStr(str_light);

		item_Auto_Unlock_By_Shift_ToP
				.setItemTitle(getStr(R.string.E_Auto_To_P));
		String ford_msg[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020200", "83020201" } };
		item_Auto_Unlock_By_Shift_ToP.setItemDialogStr(ford_msg);

		item_Remote_2Press_Unlock
				.setItemTitle(getStr(R.string.E_Remote_2_Press_Unlock));
		String warn[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020300", "83020301" } };
		item_Remote_2Press_Unlock.setItemDialogStr(warn);

		item_DayTime_Running_light
				.setItemTitle(getStr(R.string.daytime_driving_light));
		String str_parkingaid[][] = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020400", "83020401" } };
		item_DayTime_Running_light.setItemDialogStr(str_parkingaid);

		item_Lock_Unlock_Feedback_Tone
				.setItemTitle(getStr(R.string.E_Lock_Unlock_Feedback_By_l));
		String str_video_zoom[][] = {
				{ getStr(R.string.zero), getStr(R.string.minute_oil_1),
						getStr(R.string.minute_oil_2),
						getStr(R.string.minute_oil_3),
						getStr(R.string.minute_oil_4),
						getStr(R.string.minute_oil_5),
						getStr(R.string.minute_oil_6) },
				{ "83020500", "83020501", "83020502", "83020503", "83020504",
						"83020505", "83020506" } };
		item_Lock_Unlock_Feedback_Tone.setItemDialogStr(str_video_zoom);

		item_HeadLamps_On_Sensitivity
				.setItemTitle(getStr(R.string.headlamps_on_sensitivity));
		String str_mirror_keep[][] = {
				{ getStr(R.string.zero), getStr(R.string.minute_oil_1),
						getStr(R.string.minute_oil_2),
						getStr(R.string.minute_oil_3),
						getStr(R.string.minute_oil_4), },
				{ "83020600", "83020601", "83020602", "83020603", "83020604" } };
		item_HeadLamps_On_Sensitivity.setItemDialogStr(str_mirror_keep);

		item_HeadLamps_Auto_Off_Timer
				.setItemTitle(getStr(R.string.E_HeadLamps_Auto_off));
		String headLamps_Auto_Off_Timer[][] = {
				{ getStr(R.string.OFF), getStr(R.string.Peugeot_30seconds),
						getStr(R.string.Peugeot_60seconds),
						getStr(R.string.time90s), },
				{ "83020700", "83020701", "83020702", "83020703" } };
		item_HeadLamps_Auto_Off_Timer
				.setItemDialogStr(headLamps_Auto_Off_Timer);

		item_Inside_Light_Off_Time
				.setItemTitle(getStr(R.string.E_Light_Open_Close_Time));
		String mile_unit[][] = {
				{ getStr(R.string.OFF), getStr(R.string.Peugeot_7seconds),
						getStr(R.string.Peugeot_15seconds),
						getStr(R.string.Peugeot_30seconds) },
				{ "83020C00", "83020C01", "83020C02", "83020C03", } };
		item_Inside_Light_Off_Time.setItemDialogStr(mile_unit);

		item_Exterior_Light_Off_Time
				.setItemTitle(getStr(R.string.hw_toyota_Exterior_Light_Off_Time));
		String autoDoorLock[][] = {
				{ getStr(R.string.OFF), getStr(R.string.Peugeot_7seconds),
						getStr(R.string.Peugeot_15seconds),
						getStr(R.string.Peugeot_30seconds) },
				{ "83020C04", "83020C05", "83020C06", "83020C07", } };
		item_Exterior_Light_Off_Time.setItemDialogStr(autoDoorLock);

		item_Key_2Press_Unlock
				.setItemTitle(getStr(R.string.E_Key_2_Press_Unlock));
		String split_screen[][] = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020D00", "83020D01" } };
		item_Key_2Press_Unlock.setItemDialogStr(split_screen);

		item_Driver_Side_Door_Open_Unlock
				.setItemTitle(getStr(R.string.E_Open_Door_main));
		String env_light[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020E00", "83020E01" } };
		item_Driver_Side_Door_Open_Unlock.setItemDialogStr(env_light);

		item_Smart_Door_Unlock.setItemTitle(getStr(R.string.E_Open_Door_Auto));
		String str_language[][] = {
				{ getStr(R.string.toyota_all_seats),
						getStr(R.string.toyota_driving_seats) },
				{ "83020F00", "83020F01" } };
		item_Smart_Door_Unlock.setItemDialogStr(str_language);

		item_SmartLock_OneKeyStart
				.setItemTitle(getStr(R.string.E_Lock_And_One_Start));
		String str_beep[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83021000", "83021001" } };
		item_SmartLock_OneKeyStart.setItemDialogStr(str_beep);

		item_Lock_Unlock_Light_Feedback
				.setItemTitle(getStr(R.string.hw_toyota_Lock_Emergency_Lights_On));
		String rain_sensor[][] = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83021100", "83021101" } };
		item_Lock_Unlock_Light_Feedback.setItemDialogStr(rain_sensor);

		item_AirWithAutoKey
				.setItemTitle(getStr(R.string.hw_toyota_AutoKey_Link_HVAC));
		String airWithAutoKey[][] = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83021200", "83021201" } };
		item_AirWithAutoKey.setItemDialogStr(airWithAutoKey);

		item_RecycleWithAutoKey
				.setItemTitle(getStr(R.string.hw_toyota_AutoKey_Link_Cycle));
		String recycleWithAutoKey[][] = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83021300", "83021301" } };
		item_RecycleWithAutoKey.setItemDialogStr(recycleWithAutoKey);

		item_ElectricityDoor.setItemTitle(getStr(R.string.E_AUTOTrunk));
		String electricityDoor[][] = {
				{ getStr(R.string.minute_oil_1), getStr(R.string.minute_oil_2), getStr(R.string.minute_oil_3), getStr(R.string.minute_oil_4), getStr(R.string.minute_oil_5) },
				{ "83021501", "83021502", "83021503", "83021504", "83021505" } };
		item_ElectricityDoor.setItemDialogStr(electricityDoor);

		//倒车摄像头引导线切换
		item_ReverseCameraLeadingLine.setItemTitle(getStr(R.string.reverse_camera_leading_line_switch));
		String[][] str0x16 = {
				{getStr(R.string.Standard),getStr(R.string.kmrRevesinglin1),getStr(R.string.kmrRevesinglin3)},
				{"83021601", "83021602", "83021603"},
		};
		item_ReverseCameraLeadingLine.setItemDialogStr(str0x16);

		item_Convenient_Service
				.setItemTitle(getStr(R.string.convenient_service));
		String convenient_Service[][] = {
				{ getStr(R.string.OFF), getStr(R.string.ON),
						getStr(R.string.convenient_service_1) },
				{ "83022500", "83022501", "83022502" } };
		item_Convenient_Service.setItemDialogStr(convenient_Service);

		// 下车时转向柱移动量调节
		item_ExitCarSteerAdjust.setItemTitle(getStr(R.string.steering_stem));
		String[][] str0x26 = {
				{getStr(R.string.OFF),getStr(R.string.Expansion_only),
						getStr(R.string.Tilt_only),getStr(R.string.Tilt_And_Expansion),},
				{"83022600","83022601","83022602","83022603",},
		};
		item_ExitCarSteerAdjust.setItemDialogStr(str0x26);

		//
		item_RadarVolume.setItemTitle(getStr(R.string.radar_volume));
		String radarVolume[][] = {
				{ getStr(R.string.minute_oil_1), getStr(R.string.minute_oil_2),
						getStr(R.string.minute_oil_3),
						getStr(R.string.minute_oil_4),
						getStr(R.string.minute_oil_5), },
				{ "83022101", "83022102", "83022103", "83022104", "83022105" } };
		item_RadarVolume.setItemDialogStr(radarVolume);

		item_RadarDisplay.setItemTitle(getStr(R.string.ParkAssistSwitch));
		String radarDisplay[][] = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83022200", "83022201" } };
		item_RadarDisplay.setItemDialogStr(radarDisplay);

		item_RadarDistance.setItemTitle(getStr(R.string.RadarDistance_rear));
		String radarDistance[][] = {
				{ getStr(R.string.Green), getStr(R.string.Yellow) },
				{ "83022300", "83022301" } };
		item_RadarDistance.setItemDialogStr(radarDistance);

		item_RadarFrontDistance.setItemTitle(getStr(R.string.RadarFrontDistance));
		String radarFrontDistance[][] = {
				{ getStr(R.string.Green), getStr(R.string.Yellow) },
				{ "83022400", "83022401" } };
		item_RadarFrontDistance.setItemDialogStr(radarFrontDistance);
	}

	private void readSettingInfo(byte[] pData){
		item_DayTime_Running_light.setItemIndex(Util.getData(pData[2], 7));
		item_HeadLamps_On_Sensitivity.setItemIndex(Util.getData(pData[2],4, 6));
		item_Inside_Light_Off_Time.setItemIndex(Util.getData(pData[2], 2, 3));
		item_HeadLamps_Auto_Off_Timer.setItemIndex(Util.getData(pData[2],0, 1));
		item_Auto_Lock_By_Speed.setItemIndex(Util.getData(pData[3], 7));
		item_Auto_Lock_By_Shift_FromP.setItemIndex(Util.getData(pData[3], 6));
		item_Auto_Unlock_By_Shift_ToP.setItemIndex(Util.getData(pData[3], 5));
		item_Remote_2Press_Unlock.setItemIndex(Util.getData(pData[3], 4));
		item_Lock_Unlock_Feedback_Tone.setItemIndex(Util.getData(pData[3], 0, 2));
		item_Key_2Press_Unlock.setItemIndex(Util.getData(pData[4], 7));
		item_Driver_Side_Door_Open_Unlock.setItemIndex(Util.getData(pData[4], 6));
		item_Smart_Door_Unlock.setItemIndex(Util.getData(pData[4], 5));
		item_SmartLock_OneKeyStart.setItemIndex(Util.getData(pData[4], 4));
		item_Lock_Unlock_Light_Feedback.setItemIndex(Util.getData(pData[4], 3));
		item_AirWithAutoKey.setItemIndex(Util.getData(pData[5], 7));
		item_RecycleWithAutoKey.setItemIndex(Util.getData(pData[5], 6));

		item_ReverseCameraLeadingLine.setItemIndex(Util.getData(pData[6],4,5));
		item_ElectricityDoor.setItemIndex(Util.getData(pData[6], 0, 3)-1);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	private void readSettingInfo2(byte[] pData){
		item_Exterior_Light_Off_Time.setItemIndex(Util.getData(pData[2],0,1));
		item_Convenient_Service.setItemIndex(Util.getData(pData[2],2,3));
		item_ExitCarSteerAdjust.setItemIndex(Util.getData(pData[2],4,5));
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	private void readSettingAvailable(byte[] pData){
		item_Auto_Lock_By_Speed.setVisible(Util.getData(pData[2],0) == 1);
		item_Auto_Lock_By_Shift_FromP.setVisible(Util.getData(pData[2],1) == 1);
		item_Auto_Unlock_By_Shift_ToP.setVisible(Util.getData(pData[2],2) == 1);
		item_Driver_Side_Door_Open_Unlock.setVisible(Util.getData(pData[2],3) == 1);
		item_Key_2Press_Unlock.setVisible(Util.getData(pData[2],4) == 1);
		item_Remote_2Press_Unlock.setVisible(Util.getData(pData[2],5) == 1);
		item_Lock_Unlock_Light_Feedback.setVisible(Util.getData(pData[2],6) == 1);
		item_Inside_Light_Off_Time.setVisible(Util.getData(pData[2],7) == 1);

		item_Exterior_Light_Off_Time.setVisible(Util.getData(pData[3],0) == 1);
		item_HeadLamps_On_Sensitivity.setVisible(Util.getData(pData[3],1) == 1);
		item_Smart_Door_Unlock.setVisible(Util.getData(pData[3],2) == 1);
		item_SmartLock_OneKeyStart.setVisible(Util.getData(pData[3],3) == 1);
		item_AirWithAutoKey.setVisible(Util.getData(pData[3],4) == 1);
		item_RecycleWithAutoKey.setVisible(Util.getData(pData[3],5) == 1);
		item_ReverseCameraLeadingLine.setVisible(Util.getData(pData[3],6) == 1);
		item_ElectricityDoor.setVisible(Util.getData(pData[3],7) == 1);
		initSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}


}
