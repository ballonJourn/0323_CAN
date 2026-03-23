package com.hcn.autocan.raise.ruichi;

import android.content.Context;
import android.os.Message;
import android.text.format.Time;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

public class RaiseRuichiDecoder extends CanDataBaseDecorder {

	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	CanBaseData mCanbusData = null;

	int[][] Menu = {
			{ R.drawable.can_air_set, R.string.main_carAir },
	};

	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up,
			R.id.air_set_wind_down,
			R.id.air_set_wind_palle,
			R.id.air_set_ac_max,
	};
	int [] VISIBLE_ID= {
			R.id.air_set_wind_mode,
			R.id.air_set_heat,
	};

	public RaiseRuichiDecoder(Context mContext) {
		super(mContext);

		if(mCanbusData == null){
			mCanbusData  = getCanbusData();
		}

		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null) {
			return;
		}
		if(imageID == R.drawable.can_air_set){
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
	}

	@Override
	public int[][] getMainMenuItemData() {
		return Menu;
	}

	@Override
	public void RequestData() {

		sendStringCmd("90023000");
	}

	private byte[] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch(pData[0]&0xFF){
			case 0x20:
				readSWCInfo(pData, size);
				break;
			case 0x24:
				readDoorInfo(pData, size);
				break;
			case 0x28:
				if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
					return false;
				}
				readAirInfo(pData, size);
				airArr = pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, 0);
				break;
			case 0x29:
				readAngleInfo(pData,size);
				break;
			case 0x30:
				updateVersionInfo(mCanbusData,pData, size);
				break;
			case 0x1D:
			case 0x1E:
				readRadarInfo(pData, size);
				break;
		}
		return false;
	}

	private void readRadarInfo(byte[] pData, int size){
		if(mRadarVedioView == null){
			return;
		}
		if (pData[0] == 0x1e) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
		}
		if (pData[0] == 0x1d) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
		}
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	private int getRadarLevel(int data) {
		int radarData = 0;
		radarData = data & 0xff;
		int level_temp = 0;

		if (radarData == 0) {
			level_temp = 8;
		}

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
		return level_temp;
	}

	private void readAirInfo(byte[] pData, int size){
		air_obj.airPower(Util.getData(pData[2],7));
		air_obj.AC(Util.getData(pData[2],6));
		if(Util.getData(pData[2],5) == 0){
			air_obj.cycleMode(2);
		}else {
			air_obj.cycleMode(1);
		}
		air_obj.autoMode(Util.getData(pData[2],4));
		air_obj.setHeat(Util.getData(pData[2],3));
		air_obj.dual(Util.getData(pData[2],2));
		air_obj.frontDisFog(Util.getData(pData[2],1));
		air_obj.rearDisFog(Util.getData(pData[2],0));

		air_obj.windMode(Util.getData(pData[3],5,7));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3],0,3));

		if( (pData[4] & 0xff) == 0x00){
			air_obj.setLeftTemp("LO");
		}else if( (pData[4] & 0xff) == 0xff){
			air_obj.setLeftTemp("HIGH");
		}else {
			air_obj.setLeftTemp( String.format("%.1f", (pData[4] & 0xff) * 0.5f) + getStr(R.string.Centigrade));
		}

		if( (pData[5] & 0xff) == 0x00){
			air_obj.setRightTemp("LO");
		}else if( (pData[5] & 0xff) == 0xff){
			air_obj.setRightTemp("HIGH");
		}else {
			air_obj.setRightTemp( String.format("%.1f", (pData[5] & 0xff) * 0.5f) + getStr(R.string.Centigrade));
		}
		if (CanApp.air_show && Util.getData(pData[3],4) == 1) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public CanBaseData getCanbusData() {
		if(mCanbusData == null){
			mCanbusData = new CanBaseData() {};
		}
		return mCanbusData;
	}

	private int old_door_data;
	private void readDoorInfo(byte[] pData, int size) {
		mDoorView.mFront = Util.getData(pData[2], 2, 2);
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
			if (old_door_data != Util.getData(pData[2], 2, 7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data = Util.getData(pData[2], 2, 7);

	}

	private void readSWCInfo(byte[] pData, int size){
		if(pData[3] == 0x01){
			handleSWCPress(pData[2]&0xFF);
		} else if(pData[3] == 0x00){
			handleSWCRelease(mCurrentSWCKeyCode);
			prekeycode = 0x00;
		}
	}

	private int prekeycode = 0x00;
	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		if(keycode == prekeycode) {
			return;
		}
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
			case 0x07:
				if ( BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING ) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				}
				break;
			case 0x08:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL ||
						BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				}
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
		if(keycode == OpandoraKeyIndex.KEY_POWER) {
			keycode = OpandoraKeyIndex.KEY_MUTE;
		}
		if (keycode != 0x00 ) {
			PerformSWCKey(keycode);
		}
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	private void readAngleInfo(byte[] pData, int size){
		int eps = 0;
		int direction = 0;
		eps = Util.get2byteToInt(pData[3], pData[2]);
		if(Util.getData(pData[3], 7) == 1){
			direction = -1;
			eps = (65536 - eps)/9;
		}else{
			direction = 1;
			eps = eps/9;
		}
		if(eps > 54) {
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}

	@Override
	public void HandleCanbusMessage(Message msg) {

	}


	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
		byte[] musicArr=new byte[64];
		musicArr[0]= (byte) 0xC0;
		musicArr[1]=0x63;
		musicArr[2]=0x03;
		musicArr[3]=0x00;
		String music=MediaInfo.MediaInfo_mArts+"-"+MediaInfo.MediaInfo_mTitle;
		if (music.length() > 0) {
			try {
				int len = music.getBytes("UTF-16LE").length;
				byte[] AlbumArray = new byte[len];
				if (AlbumArray != null) {
					AlbumArray = music
							.getBytes("UTF-16LE");
					if (AlbumArray.length > 63) {
						System.arraycopy(AlbumArray, 0, musicArr, 4, 63);
					} else {
						musicArr[1]= (byte) (AlbumArray.length+4);
						System.arraycopy(AlbumArray, 0, musicArr, 4, AlbumArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}

		} else {
			for (int j = 4; j < musicArr.length; j++) {
				musicArr[j] = 0x00;
			}
		}
		sendCmdToCan(musicArr,musicArr.length);
		byte[] pData = new byte[5];
		pData[0] = (byte) 0xc1;
		pData[1] = 0x04;
		pData[2] = (byte) mUsbState;
		if (mPlayState==0){
			pData[3] = (byte) 0x01;
		}else if (mPlayState==1){
			pData[3] = (byte) 0x00;
		}else {
			pData[3] = (byte) 0x02;
		}
		pData[4] = (byte) volume;

		sendCmdToCan(pData,pData.length);
	}

	@Override
	public boolean RadioInfo() {
		byte[] radioArr=new byte[10];
		radioArr[0]= (byte) 0xC0;
		radioArr[1]=0x05;
		radioArr[2]=0x01;
		if (RadioInfoData.RadioInfo_band>2){
			radioArr[3]=0x10;
			radioArr[5]= (byte) (RadioInfoData.RadioInfo_Freq&0xff);
			radioArr[4]= (byte) ((byte) (RadioInfoData.RadioInfo_Freq>>8)&0xff);
		}else {
			radioArr[3]=0x00;
			radioArr[5]= (byte) ((RadioInfoData.RadioInfo_Freq/10&0xff));
			radioArr[4]= (byte) ((byte) ((RadioInfoData.RadioInfo_Freq/10>>8))&0xff);
		}
		sendCmdToCan(radioArr,radioArr.length);


		return false;
	}

	private byte volume=0x00;
	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		volume= (byte) vol;
		if (!isMute) {
			volume = (byte) (vol | 0x40);
		}
	}

	@Override
	public void eqBalanceInfoChang() {

	}

	Time time = null;
	private int old_minute = -1;
	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		time = new Time();
		time.setToNow();
		if (time.second % 5 == 0) {
			sendStringCmd("E20101");
		}

		if (old_minute != time.minute) {
			sendStringCmd("90023000");
			old_minute = time.minute;
		}
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] data = new byte[4];
		data[0] = (byte) 0xE0;
		data[1] = 0x02;
		switch(v.getId()){
			case R.id.air_set_air_off_on:
				data[2] = 0x01;
				break;
			case R.id.air_set_left_t_dec:
				data[2] = 0x02;
				break;
			case R.id.air_set_left_t_add:
				data[2] = 0x03;
				break;
			case R.id.air_set_right_t_dec:
				data[2] = 0x04;
				break;
			case R.id.air_set_right_t_add:
				data[2] = 0x05;
				break;
			case R.id.air_set_wind_mode:
				data[2] = 0x07;
				break;
			case R.id.air_set_fan_dec:
				data[2] = 0x09;
				break;
			case R.id.air_set_fan_add:
				data[2] = 0x0A;
				break;
			case R.id.air_set_dual:
				data[2] = 0x10;
				break;
			case R.id.air_set_fornt_heat:
				data[2] = 0x13;
				break;
			case R.id.air_set_back_heat:
				data[2] = 0x14;
				break;
			case R.id.air_set_auto:
				data[2] = 0x15;
				break;
			case R.id.air_set_ac:
				data[2] = 0x17;
				break;
			case R.id.air_set_heat:
				data[2] = 0x18;
				break;
			case R.id.air_set_cycle_btn:
				data[2] = 0x19;
				break;
			default:
				return false;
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

	//空调
	@Override
	public IAir getAirBean() {
		if(air_obj==null) {
			air_obj=new AIR();
		}
		return air_obj;
	}

	@Override
	public CanAirWindowDisp getAirWindow() {
		if(mAirView==null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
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

	@Override
	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key){
			case VoiceCtrlContants.AIR_OPEN_AIR:
				if(mServiceContext != null) {
					dealAirSet();
				}
				if(air_obj.getPowerFlag() != 1){
					sendStringCmd("E0020101");
					sendStringCmd("E0020100");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR:
				if(air_obj.getPowerFlag() != 0){
					sendStringCmd("E0020101");
					sendStringCmd("E0020100");
				}
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
				sendStringCmd("E0020201");
				sendStringCmd("E0020200");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
				sendStringCmd("E0020301");
				sendStringCmd("E0020300");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
				sendStringCmd("E0020401");
				sendStringCmd("E0020400");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
				sendStringCmd("E0020501");
				sendStringCmd("E0020500");
				break;
			case VoiceCtrlContants.AIR_WIND_MODE:
				sendStringCmd("E0020701");
				sendStringCmd("E0020700");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC:
				sendStringCmd("E0020901");
				sendStringCmd("E0020900");
				break;
			case VoiceCtrlContants.AIR_FAN_ADD:
				sendStringCmd("E0020A01");
				sendStringCmd("E0020A00");
				break;
			case VoiceCtrlContants.AIR_OPEN_DUAL:
				if(air_obj.getDual() != 1) {
					sendStringCmd("E0021001");
					sendStringCmd("E0021000");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_DUAL:
				if(air_obj.getDual() != 0) {
					sendStringCmd("E0021001");
					sendStringCmd("E0021000");
				}
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
				if(air_obj.getFrontDisFog() != 1) {
					sendStringCmd("E0021301");
					sendStringCmd("E0021300");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
				if(air_obj.getFrontDisFog() != 0) {
					sendStringCmd("E0021301");
					sendStringCmd("E0021300");
				}
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
				if(air_obj.getRearDisFog() != 1) {
					sendStringCmd("E0021401");
					sendStringCmd("E0021400");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
				if(air_obj.getRearDisFog() != 0) {
					sendStringCmd("E0021401");
					sendStringCmd("E0021400");
				}
				break;
			case VoiceCtrlContants.AIR_OPEN_AUTO:
				if(air_obj.getAutoMode() != 1) {
					sendStringCmd("E0021501");
					sendStringCmd("E0021500");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_AUTO:
				if(air_obj.getAutoMode() != 0) {
					sendStringCmd("E0021501");
					sendStringCmd("E0021500");
				}
				break;

			case VoiceCtrlContants.AIR_OPEN_AC:
				if(air_obj.getACFlag() != 1) {
					sendStringCmd("E0021701");
					sendStringCmd("E0021700");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_AC:
				if(air_obj.getACFlag() != 0) {
					sendStringCmd("E0021701");
					sendStringCmd("E0021700");
				}
				break;
			case VoiceCtrlContants.AIR_HEAT_CLOSE:
				if(air_obj.getHeat() != 0) {
					sendStringCmd("E0021801");
					sendStringCmd("E0021800");
				}
				break;
			case VoiceCtrlContants.AIR_HEAT_OPEN:
				if(air_obj.getHeat() != 1) {
					sendStringCmd("E0021801");
					sendStringCmd("E0021800");
				}
				break;
			case VoiceCtrlContants.AIR_INNER_CYCLE:
				if(air_obj.getCycleMode() != 1) {
					sendStringCmd("E0021901");
					sendStringCmd("E0021900");
				}
				break;
			case VoiceCtrlContants.AIR_OUT_CYCLE:
				if(air_obj.getCycleMode() != 2) {
					sendStringCmd("E0021901");
					sendStringCmd("E0021900");
				}
				break;
		}
	}

	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		// TODO Auto-generated method stub
		super.ModeChangCallBack(curMode, arg1);
		switch (curMode) {
			case AppMode.AUX:
				sendStringCmd("C00106");
				break;
			case AppMode.TUNER:
				sendStringCmd("C00101");
				break;
			case AppMode.MUSIC:
				sendStringCmd("C00102");
				break;
			case AppMode.NAVI:
				sendStringCmd("C00107");
				break;
			case AppMode.DVD:
				sendStringCmd("C00103");
				break;
			case AppMode.BTA2DP:
				sendStringCmd("C00104");
				break;
			default:
				sendStringCmd("C00100");
				break;
		}
	}

	@Override
	public void BtInfo(int type) {
		super.BtInfo(type);
		sendCallStatus(type);

	}
	int isbtCall = BTinfo2.CALL_STATE_FREE;
	public void sendCallStatus(int id) {
		byte[] pData = new byte[20];
		pData[0] = (byte) 0xC5;
		pData[1] = 0x02;
		pData[2] = 0x55;	//bit4-7:信号；bit0-3:电池；82不支持，使用假定值
		if (id == BTinfo2.BT_INFO) {
			isbtCall = BTinfo2.CALL_STATE_INCALL;
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {   //通话中
				pData[3] = 0x04;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {   //去电/拨号中
				pData[3] = 0x02;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {  //待机
				pData[3] = 0x00;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {   //来电中
				pData[3] = 0x01;
			}
		}
		if (id == BTinfo2.BT_CONNECT) {
			if (BTinfo.state == 2) { //disconnect
				pData[3] = 0x00;
			} else if (BTinfo.state == 1) { //connect
				pData[3] = (byte) (pData[3]|0x10);
			}
		}
		sendCmdToCan(pData, 4);
		String bt_phone_name=	 BTinfo.mPhoneName  ;
		if(BTinfo.mPhoneName ==null) {
			bt_phone_name="";
		}
		if(bt_phone_name!=null) {
			if(bt_phone_name.length()>14) {
				bt_phone_name=bt_phone_name.substring(0, 13)+"...";
			}
		}
		int length_title=0;
		try {
			if(bt_phone_name.length()>0) {
				length_title= bt_phone_name.getBytes("UTF-8").length;
				byte []  title_arr=new byte[length_title];
				for(int index=0;index<title_arr.length;index++)
				{
					title_arr[index]=(byte) 0x00;
				}
				for (int i=0;i<=title_arr.length;i++){
					pData[4+i]=title_arr[i];
				}
				pData[1]= (byte) (length_title+3);
			}
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		sendCmdToCan(pData,pData.length);
	}
}
