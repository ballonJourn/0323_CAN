package com.hcn.autocan.SimpleSoft.FIAT15Doblo;

import java.io.UnsupportedEncodingException;
import java.util.Calendar;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Message;
import android.util.Log;

import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class FIAT_Doblo15DataDecorder extends CanDataBaseDecorder {

	private static final String TAG = "Doblo";

	CanbusData_15Doblo mCanbusData = null;
	int[][] DobloMenuItemData = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil }};

	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;

	public FIAT_Doblo15DataDecorder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		mCanbusData = new CanbusData_15Doblo();
		air_obj = new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0x02, true);
		mCanbusData.RefreshType = CanBaseData.CanUINoneType;
	}

	private byte[] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {

		// // TODO Auto-generated method stub
		Log.i(TAG, pData[0] + " " + pData[1] + " " + pData[2] + " " + pData[3]);
		switch (pData[0]) {
		case 0x07:// 油耗
			ReadOilInfo(pData, size);
			break;
		case 0x14:// 背光
			int brightness=(pData[2] & 0xFF);
			if (brightness==0) {
				return false;//有些车0是关闭大灯，过滤无用数据
			}
			handleCanIlluminPWM(brightness * 80 / 0xA7);
			break;
		case 0x20:// SWC
			if (pData[3] == 0x01) {
				handleSWCPress(pData[2] & 0xFF);
			} else if (pData[3] == 0x02) {// 连续按键有效
				handleSWCContinuePress();
			} else {// 释放按键
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;
		case 0x21:// 空调
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			ReadAirInfo(pData, size);
			airArr = pData;
			break;
		case 0x24:// 车门
			ReadDoorInfo(pData, size);
			break;
		case 0x27:// 室外温度
			ReadOutsideTempInfo(pData, size);
			break;
		case 0x29:// 轨迹
			ReadAngleInfo(pData, size);
			break;
		case 0x30:// 版本
			ReadVersionInfo(pData, size);
			break;
		case 0x40:
			ReadSetInfo(pData, size);
			break;
		default:
			break;
		}

		return false;
	}

	private void ReadOilInfo(byte[] pData, int size) {
		switch (pData[2]) {
		case 0x01:
			mCanbusData.mCanDriverDistance = Util.get2byteToInt(pData[3],
					pData[4]);
			break;
		case 0x02:
			if ((pData[3] & 0xFF) == 0xFF && (pData[4] & 0xFF) == 0xFF) {
				mCanbusData.mCurrentOil = -1;
			} else {
				mCanbusData.mCurrentOil = (float) (((pData[3] & 0xF0)>>4) * 10
						+ (pData[3] & 0x0F) + ((pData[4] & 0xF0)>>4) * 0.1 + (pData[4] & 0x0F) * 0.01);
			}
			break;
		case 0x03:
			if ((pData[3] & 0xFF) == 0xFF && (pData[4] & 0xFF) == 0xFF) {
				mCanbusData.mTripAOil = -1;
			} else {
				mCanbusData.mTripAOil = (float) (((pData[3] & 0xF0)>>4) * 10
						+ (pData[3] & 0x0F) + ((pData[4] & 0xF0)>>4) * 0.1 + (pData[4] & 0x0F) * 0.01);
			}
			break;
		case 0x04:
			if ((pData[3] & 0xFF) == 0xFF && (pData[4] & 0xFF) == 0xFF) {
				mCanbusData.mTripASpeed = -1;
			} else {
				mCanbusData.mTripASpeed = Util
						.get2byteToInt(pData[3], pData[4]);
			}
			break;
		case 0x05:
			if ((pData[3] & 0xFF) == 0xFF && (pData[4] & 0xFF) == 0xFF
					&& (pData[5] & 0xFF) == 0xFF) {
				mCanbusData.mTripADistance = -1;
			} else {
				mCanbusData.mTripADistance = Util.get3byteToInt(pData[3],
						pData[4], pData[5])*0.1f;
			}
			break;
		case 0x06:
			mCanbusData.mTripATime = Util.get2byteToInt(pData[3], pData[4]);
			mCanbusData.mTripATime = mCanbusData.mTripATime * 60 + pData[5];
			break;
		case 0x07:
			if ((pData[3] & 0xFF) == 0xFF && (pData[4] & 0xFF) == 0xFF) {
				mCanbusData.mTripBOil = -1;
			} else {
				mCanbusData.mTripBOil = (float) (((pData[3] & 0xF0)>>4) * 10
						+ (pData[3] & 0x0F) + ((pData[4] & 0xF0)>>4) * 0.1 + (pData[4] & 0x0F) * 0.01);
			}
			break;
		case 0x08:
			if ((pData[3] & 0xFF) == 0xFF && (pData[4] & 0xFF) == 0xFF) {
				mCanbusData.mTripBSpeed = -1;
			} else {
				mCanbusData.mTripBSpeed = Util
						.get2byteToInt(pData[3], pData[4]);
			}
			break;
		case 0x09:
			if ((pData[3] & 0xFF) == 0xFF && (pData[4] & 0xFF) == 0xFF
					&& (pData[5] & 0xFF) == 0xFF) {
				mCanbusData.mTripBDistance = -1;
			} else {
				mCanbusData.mTripBDistance = Util.get3byteToInt(pData[3],
						pData[4], pData[5])*0.1f;
			}
			break;
		case 0x0A:
			mCanbusData.mTripBTime = Util.get2byteToInt(pData[3], pData[4]);
			mCanbusData.mTripBTime = mCanbusData.mTripBTime * 60 + pData[5];
			break;

		default:
			break;
		}
		mCanbusData.setRefreshType(CanBaseData.CanOilType);
		NotifyUI(mCanbusData, pData[0]);
	}

	private void ReadVersionInfo(byte[] pData, int size) {
		String isoString = "";
		try {
			isoString = new String(pData, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		isoString = isoString.substring(2, 17);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		NotifyUI(mCanbusData, pData[0]);
	}

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.airPower(Util.getData(pData[2], 7));
		air_obj.AC(Util.getData(pData[2], 6));
		if( Util.getData(pData[2], 5) == 1){
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}
		air_obj.autoMode(Util.getData(pData[2], 3));
		air_obj.dual(Util.getData(pData[2], 2));
		air_obj.windMode(dealWindMode(Util.getData(pData[3],5,7)));
		int mDisplayReq = Util.getData(pData[3], 4);
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3], 0, 3));

		int mLeftTemperature = 0;
		int mRightTemperature = 0;
		if (Util.getData(pData[6], 1) == 0x00) {// 自动空调
			mLeftTemperature = pData[4];
			mRightTemperature = pData[5];
		}
		int mUnit = Util.getData(pData[6], 0);
		if ( mLeftTemperature != 0x00
				&& mLeftTemperature != 0xFF) {
			if( mUnit == 0){
				air_obj.setLeftTemp((mLeftTemperature * 0.5f) + getStr(R.string.Centigrade));
			}else {
				air_obj.setLeftTemp((mLeftTemperature * 0.5f) + getStr(R.string.Fahrenheit));
			}
		}
		if ( mRightTemperature != 0x00
				&& mRightTemperature != 0xFF) {
			if( mUnit == 0){
				air_obj.setRightTemp((mRightTemperature * 0.5f) + getStr(R.string.Centigrade));
			}else {
				air_obj.setRightTemp((mRightTemperature * 0.5f) + getStr(R.string.Fahrenheit));
			}
		}
		air_obj.frontDisFog(Util.getData(pData[6], 7));
		air_obj.rearDisFog(Util.getData(pData[6], 6));
		air_obj.ACMax(Util.getData(pData[6], 3));
		air_obj.leftChairHeat(Util.getData(pData[7], 4, 6));
		air_obj.rightChairHeat(Util.getData(pData[7], 0, 2));

		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
				&& CanApp.air_show ) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}

	}

	/**
	 * @param data
	 * @return
	 */
	private int dealWindMode(int data) {
		switch (data){
			case 0:
			default:
				air_obj.windMode(MyContants.WM_NULL);
				break;
			case 1:
				air_obj.windMode(MyContants.WM_DOWN);
				break;
			case 2:
				air_obj.windMode(MyContants.WM_PARALLEL);
				break;
			case 3:
				air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
				break;
			case 4:
				air_obj.windMode(MyContants.WM_UP);
				break;
			case 5:
				air_obj.windMode(MyContants.WM_UP_DOWN);
				break;
			case 6:
				air_obj.windMode(MyContants.WM_UP_PARALLEL);
				break;
			case 7:
				air_obj.windMode(MyContants.WM_UP_PARALLEL_DOWN);
				break;
		}
		return 0;
	}

	private void ReadDoorInfo(byte[] pData, int size) {

		mDoorView.mFront = Util.getData(pData[2], 2);
		mDoorView.mRear = Util.getData(pData[2], 3);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7);
		mDoorView.mRearLeft = Util.getData(pData[2], 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;

		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			mDoorView.RefreshWithoutTimeout();
		}

	}

	private void ReadOutsideTempInfo(byte[] pData, int size) {

		mCanbusData.m_UnitTemp = (byte) Util.getData(pData[3], 0, 0);
		mCanbusData.m_EnvirmentTempeture = (short) Util
				.get1byteToShort(pData[2]);
		if (mCanbusData.m_EnvirmentTempeture==0x00) {
			mCanbusData.outdoortemp="--";
		}else{
			float ftemp = (float) ((mCanbusData.m_EnvirmentTempeture - 1) * 0.5 - 39);
			if (mCanbusData.m_UnitTemp == 0) {
				mCanbusData.outdoortemp = String.valueOf(ftemp)
						+ mServiceContext.getString(R.string.Centigrade);
			} else {
				mCanbusData.outdoortemp = String.valueOf((int) (32 + ftemp * 1.8))
						+ mServiceContext.getString(R.string.Fahrenheit);
			}
		}

		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[0]);
	}

	private void ReadAngleInfo(byte[] pData, int size) {
		int eps = 0;
		int direction = 1;
		short tmpdata = (short) ((pData[2] & 0xFF) + ((pData[3] & 0xFF) << 8));
		if (tmpdata > 0) {
			direction = -1;
			eps = tmpdata / 85;
		} else {
			direction = 1;
			eps = -(tmpdata / 85);
		}
		if (eps > 54) {
			eps = 54;
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}

	private void ReadSetInfo(byte[] pData, int size) {
		switch (pData[2]) {
		case 0x00:
			mCanbusData.itemData[CanbusData_15Doblo.Language][6] = pData[3]-1;
			break;
		case 0x01:
			mCanbusData.itemData[CanbusData_15Doblo.Unit][6] = Util
					.getData(pData[3], 0); // unit
			mCanbusData.itemData[CanbusData_15Doblo.Oil][6] = Util.getData(
					pData[3], 1, 2);
			mCanbusData.itemData[CanbusData_15Doblo.Distance][6] = Util
					.getData(pData[3], 3);

			mCanbusData.itemData[CanbusData_15Doblo.TirePressure][6] = Util
					.getData(pData[3], 5, 6);
			mCanbusData.itemData[CanbusData_15Doblo.Temperature][6] = Util
					.getData(pData[3], 4);
			break;
		case 0x03:
			mCanbusData.itemData[CanbusData_15Doblo.DisplayTripB][6] = Util
					.getData(pData[3], 0);
			break;
		case 0x20:
			mCanbusData.itemData[CanbusData_15Doblo.DaytimeDrivingLights][6] = Util
					.getData(pData[5], 0);
			break;
		case 0x30:
			mCanbusData.itemData[CanbusData_15Doblo.AutomaticDoorLock][6] = Util
					.getData(pData[3], 0);
			break;
		default:
			break;
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[0]);
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

		byte[] pData = new byte[64];
		int len = 0;
		switch (wParam) {
		case canBusSendSetData:
			pData[0] = (byte) 0xC6;
			pData[1] = 2;
			pData[2] = (byte) lParamH;
			pData[3] = (byte) lParamL;
			len = 4;
			break;
		}
		if (len == 0) {
			return false;
		}
		sendCmdToCan(pData, len);
		return true;
	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_15Doblo();
		}
		return mCanbusData;
	}

	public void ModeChangCallBack(int arg0, String arg1) {
		switch (arg0) {
		case AppMode.TUNER:

			break;
		case AppMode.MUSIC:

			break;
		case AppMode.VIDEO:

			break;
		case AppMode.DVD:

			break;
		case AppMode.NAVI:

			break;
		case AppMode.AUX:

			break;
		case AppMode.FRONT_AUX:

			break;
		case AppMode.TV:

			break;
		case AppMode.BACKCAR:

			break;
		case AppMode.BTHFP:

			break;
		case AppMode.BTA2DP:

			break;
		case AppMode.IPOD:

			break;

		case POWER_OFF:

		default:
			break;
		}
	}

	// //
	@Override
	public boolean RadioInfo() {
		// // TODO Auto-generated method stub
		return false;
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
	}

	@Override
	public void TimeChangCallBack() {
		if (mCanbusData.mShowOilPage) {
			// 每秒请求瞬时油耗
			byte[] RequestOilData = new byte[6];
			RequestOilData[0] = (byte) 0x90;
			RequestOilData[1] = (byte) 0x04;
			RequestOilData[2] = (byte) 0x07;
			RequestOilData[3] = (byte) 0x02;
			sendCmdToCan(RequestOilData, RequestOilData.length);
			//循环请求其它油耗信息
			if (mCanbusData.mRequestOilType==0x00) {
				mCanbusData.mRequestOilType=0x01;
			}
			RequestOilData[3] = (byte) mCanbusData.mRequestOilType;
			mCanbusData.mRequestOilType=(byte) ((++mCanbusData.mRequestOilType)%0x0B);
			sendCmdToCan(RequestOilData, RequestOilData.length);
		}

		Calendar mCalendar=Calendar.getInstance();
		byte[] pData = new byte[0x08];
		pData[0] = (byte) 0xC7;
		pData[1] = 0x06;
		pData[2] = (byte) (mCalendar.get(Calendar.YEAR) - 2000);
		pData[3] = (byte) (mCalendar.get(Calendar.MONTH) + 1);
		pData[4] = (byte) (mCalendar.get(Calendar.DAY_OF_MONTH));
		ContentResolver cv = mServiceContext.getContentResolver();
		String strTimeFormat = android.provider.Settings.System.getString(cv,
				android.provider.Settings.System.TIME_12_24);

		if (strTimeFormat == null || strTimeFormat.equals("12")) {
			if (mCalendar.get(Calendar.HOUR)==0x00){
				pData[5] = (byte)(0x80 | 12);
			}else {
				pData[5] = (byte) (mCalendar.get(Calendar.HOUR) | 0x80);
			}
		} else {
			pData[5] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
		}
		pData[6] = (byte) mCalendar.get(Calendar.MINUTE);
		pData[7] = (byte) mCalendar.get(Calendar.SECOND);

		sendCmdToCan(pData, pData.length);
	}

	public void volumeMuteInfo(Boolean isMute) {


	}

	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = 0;
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch (keycode) {
		case 0x01:// 音量长按500MS
		case 0x17:
			mCurrentSWCKeyCode = K_VOLUME_INC;
			PerformSWCKey(K_VOLUME_INC);
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
			break;
		case 0x02:
		case 0x18:
			mCurrentSWCKeyCode = K_VOLUME_DEC;
			PerformSWCKey(K_VOLUME_DEC);
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
			break;
		case 0x03:
			mCurrentSWCKeyCode = K_NEXT;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04:
			mCurrentSWCKeyCode = K_PREV;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x06:
			mCurrentSWCKeyCode = K_MUTE;
			break;
		case 0x07:
		case 0x08://Speech
			mCurrentSWCKeyCode = K_SOURCE;
			break;
		
		case 0x13:
			mCurrentSWCKeyCode = K_MUTE;
			break;
		case 0x09:
			mCurrentSWCKeyCode = K_BT;
			break;
		case 0x0A:
			mCurrentSWCKeyCode = K_HANGDOWN;
			break;
		case 0x12:
			mCurrentSWCKeyCode = K_PLAY_PAUSE;
			break;
		case 0x14:// SCREEN OFF
			mCurrentSWCKeyCode = K_BACKLIGHT;//特殊按键
			break;
		case 0x15:
			mCurrentSWCKeyCode = K_BACK;
			break;
		case 0x16:
			mCurrentSWCKeyCode = K_ENTER;
			break;
		case 0x19:
			mCurrentSWCKeyCode = K_SCROLL_R;
			break;
		case 0x1A:
			mCurrentSWCKeyCode = K_SCROLL_L;
			break;
		case 0x1B:
			mCurrentSWCKeyCode = K_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
		// TODO Auto-generated method stub
		mHandler.removeMessages(SWC_LONG_PRESS);
		if (mbSWCLongPress) {
			mbSWCLongPress = false;
			return;
		}
		if (keycode != 0x00 && keycode != K_POWER// Power只处理长按
				&& keycode != K_VOLUME_INC// Vol只处理按下和长按
				&& keycode != K_VOLUME_DEC) {
			PerformSWCKey(keycode);
		}
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		byte[] pData = new byte[6];
		pData[0] = (byte) 0x90;
		pData[1] = (byte) 0x04;
		pData[2] = (byte) 0x14;// 请求背光
		pData[3] = (byte) 0x00;
		sendCmdToCan(pData, pData.length);
		pData[2] = (byte) 0x24;// 请求车门
		sendCmdToCan(pData, pData.length);
		pData[2] = (byte) 0x27;// 请求室外温度
		sendCmdToCan(pData, pData.length);
		pData[2] = (byte) 0x40;// 请求中控设置
		pData[3] = (byte) 0xFF;
		sendCmdToCan(pData, pData.length);
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		return DobloMenuItemData;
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

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null ) return;
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(FIAT_Doblo15SettingFragment.class.getName());
		} else if (imageID == R.drawable.can_oil) {
			canActivity.switchFragment(FIAT_15Doblo_Oil_Fragment.class.getName());
		}
	}
}
