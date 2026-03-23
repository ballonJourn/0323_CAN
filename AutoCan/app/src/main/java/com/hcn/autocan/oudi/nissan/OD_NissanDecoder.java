package com.hcn.autocan.oudi.nissan;

import java.io.UnsupportedEncodingException;
import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.text.format.Time;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import com.hcn.common.*;

public class OD_NissanDecoder extends CanDataBaseDecorder{

	CanBaseData mCanbusData = null;
	
	int[][] Menu = {
			{ R.drawable.can_panorama, R.string.raz_chAn_cam }
			};
	
	private RadarOnClick mRadarOnClick = null;
	public OD_NissanDecoder(Context mContext){
		super(mContext);
		// TODO Auto-generated constructor stub
		
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		
		//切换全景影像
		mRadarOnClick = new ChangAnRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
      	mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
       @Override
       public void OnTouch(View v, MotionEvent  event) {
       	switch(event.getAction()){
       	case MotionEvent.ACTION_DOWN: 
			ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
			camera_close.setVisibility(View.VISIBLE );
			camera_close=null;
			mRadarVedioView.getLayout().findViewById(R.id.camera_change).setVisibility(View.VISIBLE);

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

		if(mCanbusData == null)
			mCanbusData = new CanBaseData() {};
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if(mCanbusData == null)
			mCanbusData = new CanBaseData() {};
		return mCanbusData;
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		return Menu;
	}
	
	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		// TODO Auto-generated method stub
		if (canActivity == null) {
            return;
        }
        if(imageID == R.drawable.can_panorama){
        	handle360Video(true);
        }
	}
	
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[0]){
		case 0x20:
			if(pData[2]>= 0x74 && pData[2]<=0x75){//旋钮
				switch (pData[2] & 0xff) {
				case 0x74:
					goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_DOWN);
					break;
				case 0x75:
					goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_UP);
					break;
				}
			}else{//按键
				if(pData[3] == 0x01){
		            handleSWCPress(pData[2] & 0xFF);
		        }else if(pData[3] == 0x00){
		            handleSWCRelease(mCurrentSWCKeyCode);
		            prekeycode = 0x00;
		        }
			}
			break;
		case 0x22:
		case 0x23:
			readRadarInfo(pData, size);
			break;
		case 0x28:
			readDoorInfo(pData, size);
			break;
		case 0x29:
			readAngleInfo(pData, size);
			break;
		case 0x30:
			readVersionInfo(pData, size);
			break;
		}
		return false;
	}

	private int prekeycode = 0x00;

	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		if (keycode == prekeycode)
			return;// SWC 没有release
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
		case 0x03://seek right
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04://seek left
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x09:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0A:
			if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x15:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x87:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x88:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x60:
		case 0x61:
		case 0x66:
		case 0x67:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x62:
		case 0x63:
		case 0x64:
		case 0x65:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x70:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x71:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x72:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x73:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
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
		if (keycode == OpandoraKeyIndex.KEY_POWER)
			keycode = OpandoraKeyIndex.KEY_MUTE;
		if (keycode != 0x00) {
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
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
		//发送当前源,当前曲目/总曲目,时分秒
		byte[] sendData = new byte[10]; 
		sendData[0] = (byte) 0xC0;
		sendData[1] = (byte) 0x08;
		sendData[2] = 0x08;
		sendData[3] = 0x13;
		sendData[4] = (byte) (MediaInfo.mCurrentIndex & 0xFF);
		sendData[5] = (byte) ((MediaInfo.mCurrentIndex >> 8) & 0xFF);
		int second = MediaInfo.MediaInfo_CurPos % 60;
		int minute = MediaInfo.MediaInfo_CurPos / 60;
		int hour = MediaInfo.MediaInfo_CurPos / 3600;
		sendData[7] = (byte) hour;
		sendData[8] = (byte) minute;
		sendData[9] = (byte) second;	
		sendCmdToCan(sendData, sendData.length);
		//
		byte[] pData =new byte[100];
		byte[] temArray = null;
		int i = 0;
		if (MediaInfo.mUpdateType == 0) {
			//if (MediaInfo.MediaInfo_CurMediaType == 1) {
			//	MediaInfo.MediaInfo_mArts = "Unknown";
			//	MediaInfo.MediaInfo_mTitle = MediaInfo.MediaInfo_mDisplayname;
			//}
			
			try {
				if (MediaInfo.MediaInfo_mTitle.getBytes("UTF-16LE").length != 0) {
					temArray = new byte[MediaInfo.MediaInfo_mTitle.getBytes("UTF-16LE").length];
					try {
						if (temArray != null) {
							temArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-16LE");
						}
					} catch (UnsupportedEncodingException e) {
						// // TODO Auto-generated catch block
						e.printStackTrace();
					}
				} else {
					temArray = new byte[1];
				}

			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				temArray = new byte[1];
				temArray[0] = ' ';
				e.printStackTrace();
			}
			if(temArray.length < 95){
				for (i = 0; i < temArray.length; i++){
					pData[i + 3] = temArray[i];
				}
			}else{
				for (i = 0; i < 95; i++){
					pData[i + 3] = temArray[i];
				}
			}
			pData[0] = (byte) 0x70;
			pData[1] = (byte) (temArray.length + 1);
			pData[2] = 0x11;
			sendCmdToCan(pData, temArray.length + 3);
		}
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		byte[] data = new byte[10];
		for(int i=0; i<data.length;i++){
			data[i]=0x00;
		}
		data[0]=(byte) 0xC0;
		data[1]=0x08;
		data[2]=0x01;
		data[3]=0x01;
		if (RadioInfoData.RadioInfo_band == 0) {
			data[4] = 0x01;
		} else if (RadioInfoData.RadioInfo_band == 1) {
			data[4] = 0x02;
		} else if (RadioInfoData.RadioInfo_band == 2) {
			data[4] = 0x03;
		} else if (RadioInfoData.RadioInfo_band == 3) {
			data[4] = 0x10;
		} else if (RadioInfoData.RadioInfo_band == 4) {
			data[4] = 0x11;
		}
		data[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xFF);
		data[6] = (byte) ((RadioInfoData.RadioInfo_Freq >> 8) & 0xFF);
		data[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
		sendCmdToCan(data, data.length);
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
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		// TODO Auto-generated method stub
		super.ModeChangCallBack(curMode, arg1);
		byte[] data = new byte[10];
		for(int i=0; i<data.length;i++){
			data[i]=0x00;
		}
		data[0]=(byte) 0xC0;
		data[1]=0x08;
		switch(curMode){
		case AppMode.TUNER:
			RadioInfo();
			return;
		case AppMode.MUSIC:
		case AppMode.VIDEO:
			//USB
			return;
		case AppMode.TV:
			data[2]=0x03;
			break;
		case AppMode.NAVI:
			data[2] = 0x09;
			break;
		case AppMode.IPOD:
			data[2] = 0x06;
			break;
		case AppMode.AUX:
			data[2] = 0x07;
			break;
		case AppMode.FRONT_AUX:
			break;
		case AppMode.BTA2DP: 
			data[2] = 0x0B;
			break;
		case AppMode.BTHFP:
			break;
		//case AppMode.HCN4G:
			//break;
		case CanDataBaseDecorder.POWER_OFF:
			data[2]=0x00;
			break;
		}
		sendCmdToCan(data, data.length);
	}
	
	@Override
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
		super.BtInfo(type);
		byte[] pData = new byte[50];
		pData[0] = (byte) 0xC5;
		pData[1] = 0x02;
		if (type == 3) {
			if (BTinfo.state == 0) {
				pData[2] = (byte) 0x00;
			} else {
				pData[2] = (byte) 0x02;
			}
			
			pData[3] = 0x01;

			sendCmdToCan(pData, pData.length);
		}
		if (type == 4 || type == 6) {
			switch (BTinfo2.bt_status) {
			case BTinfo2.CALL_STATE_RINGING: {
				pData[1] = (byte) (BTinfo.mBTCALLNumber.length() + 2);
				pData[2] = 0x01;
				pData[3] = 0x01;
				for (int i = 0; i < BTinfo.mBTCALLNumber.length(); i++) {
					pData[i + 4] = (byte) BTinfo.mBTCALLNumber.charAt(i);
				}
				sendCmdToCan(pData, pData.length);
			}
				break;
			}
			
		}
	}
	
	int preMin = -1;
	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		Time t = new Time();
		t.setToNow();
		if(preMin == t.minute)
			return;
		preMin = t.minute;
		byte[] pData = new byte[5];
		pData[0] = (byte) 0xC8;
		pData[1] = (byte) 0x03;
		pData[2] = (byte) t.minute;//0-23
		pData[3] = (byte) t.hour;
		ContentResolver cv = mServiceContext.getContentResolver();
		String format = Settings.System.getString(cv, android.provider.Settings.System.TIME_12_24);
		if(format.equals("12")){
			pData[4] = 0x00;
		}else{
			pData[4] = 0x01;
		}
		sendCmdToCan(pData, pData.length);
	}
	
	
	//
	private void readRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		if (pData[0] == 0x22) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
		}
		if (pData[0] == 0x23) {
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
		int result = 8;
		if (data == 1) {
			result = 1;
		} else if (data == 2) {
			result = 3;
		} else if (data == 3) {
			result = 5;
		} else if (data == 4) {
			result = 7;
		}
		return result;
	}

	// 车门数据有变化才刷新
	int old_door_data;

	private void readDoorInfo(byte[] pData, int size) {
		mDoorView.mFront = Util.getData(pData[2], 2);
		mDoorView.mRear = Util.getData(pData[2], 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7);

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
	
	private void readAngleInfo(byte[] pData, int size){
		int eps = 0;
		int direction = 0;
		eps = Util.get2byteToInt((byte)(pData[2]&0x7F), pData[3]);
		if (Util.getData(pData[2], 7) == 1) {//负数 -右
			direction = -1;
			eps = eps/100;
		} else {
			direction = 1;
			eps = eps/100;
		}
		if(eps > 54)
			eps = 54;
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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
	
	//全景touch
	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	class ChangAnRadarOnClick implements RadarOnClick{
		
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
			case R.id.camera_change://切影像
				byte[] cmd = new byte[3];
				cmd[0] = (byte) 0xC7;
				cmd[1] = 0x01;
				cmd[2] = 0x01;
				sendCmdToCan(cmd, cmd.length);
				cmd=null;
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
			default:
				break;
			}
			myHandler.removeMessages(DISMISS_ICON);
       		myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	} 
	
	private static final int DISMISS_ICON=2;
	private static final int SHOW_DIALOG=3;
	private static final int CHANG_BG=1; 
		@SuppressLint("HandlerLeak")
		Handler myHandler =new Handler()
		{
			public void handleMessage(Message msg) {
				
				switch(msg.what)
				{  
			case CHANG_BG: 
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
			case SHOW_DIALOG:
			 
				break;
			}
		};
	};  
	
	
}
