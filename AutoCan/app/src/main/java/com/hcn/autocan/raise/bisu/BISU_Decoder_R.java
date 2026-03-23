/**
 * 
 */
package com.hcn.autocan.raise.bisu;

import static android.carsource.McuConstant.K_BACKLIGHT;

import java.io.UnsupportedEncodingException;
import java.util.Calendar;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants; 
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout; 

/**
 * @author lhr
 *2018-08-24
 * 睿志诚-比速汽车串口通讯协议V1.07.000
 */
public class BISU_Decoder_R extends CanDataBaseDecorder{

	/**
	 * @param mContext
	 */
	String TAG=MyContants.TAG+"bisu->";
	int[][] Menu = {
			//{ R.drawable.can_setting, R.string.main_canset }, 
			//{ R.drawable.can_tpms, R.string.TPMS }, 
			//{ R.drawable.can_power_n, R.string. main_power },  
			}; 
    private FrontRadarWindow mFrontRadarView = null;
    private BISU_Data_R mCanbusData;
    private RadarOnClick mRadarOnClick = null;
    //
	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj_rear;
	protected CanAirWindowDisp mAirView_rear = null;
    
    
	public BISU_Decoder_R(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		mCanbusData=(BISU_Data_R) getCanbusData();
		
	    air_obj=new AIR(); 
	    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		air_obj_rear = new AIR();
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
	    //
	    mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
    	mRadarVedioView.SetRadarDisplay(0, true);
    	mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
    	mRadarOnClick = new ChangAnRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
		   @Override
		   public void OnTouch(View v, MotionEvent  event) {
			switch(event.getAction()) {
				case MotionEvent.ACTION_DOWN:
					if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T3) {
						initRadarSound();
					}
					if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T5_HI){
						init360Touch();
					}
					break;
				case MotionEvent.ACTION_MOVE:
					break;
				case MotionEvent.ACTION_UP:
					break;
				}
			}
   		});
	}

	//雷达告警音
	private void initRadarSound(){
		layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(
				R.id.layout_360_ctrl);
		layout_360_ctrl.setVisibility(View.VISIBLE);
		layout_360_ctrl = null;
		ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(
				R.id.camera_close);
		camera_close.setVisibility(View.INVISIBLE);
		imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
		imgv.setVisibility(View.GONE);
		Button btn_temp;
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
		btn_temp.setVisibility(View.GONE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp.setText(R.string.raise_vw_radar_sound_close);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(150, 60);
		if (Util.getProp("persist.sys.hcnport", "0").equals("1")) {
			lp.topMargin = 350;
		} else {
			lp.topMargin = 30;
		}
		btn_temp.setLayoutParams(lp);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
		btn_temp.setVisibility(View.GONE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
		btn_temp.setVisibility(View.GONE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
		btn_temp.setVisibility(View.GONE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
		btn_temp.setVisibility(View.GONE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
				R.id.crtl_360_vision_set);
		btn_temp.setVisibility(View.GONE);
		mHandler.removeMessages(DISMISS_ICON);
		mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
	}

	private void init360Touch(){
		layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
		layout_360_ctrl.setVisibility(View.VISIBLE);
		ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
		camera_close.setVisibility(View.VISIBLE);
		imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
		imgv.setVisibility(View.GONE);
		Button btn_temp;
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.quanjing_autoview);
		btn_temp.setText(getStr(R.string.switch_3D_view));
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
		btn_temp.setText(getStr(R.string.switch_2D_view));
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
		btn_temp.setTextSize(18);
		btn_temp.setText(getStr(R.string.full_screen_right_view));
		btn_temp.setVisibility(View.VISIBLE);
		btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
		btn_temp.setText(getStr(R.string.str_key_return));
		btn_temp.setVisibility(View.VISIBLE);
		mHandler.removeMessages(DISMISS_ICON);
		mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
	}


	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		sendStringCmd("90027F00");
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if(mCanbusData==null) {
			mCanbusData= new BISU_Data_R();
			return  mCanbusData;
		}
		return mCanbusData;
	}

	 private byte [] airArr=null; 
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[0])
		{
		case 0x20:
			ReadKeyInfo(pData);
			break;
		case 0x21:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T5_LO
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T5_HI){
				if(pData[3] == 0x01){
					handlePanelPress(pData[2]&0xFF);
				}else if(pData[3] == 0x00){
					handleSWCRelease(mCurrentSWCKeyCode);
				}
			}
			break;
		case 0x22:
			ReadRearRadar(pData, size);
			break;
		case 0x23:
			ReadFrontRadar(pData, size);
			break; 
		case 0x24:
			ReadDoorInfo(pData, size);
			break;
		case 0x25:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T3) {
				ReadRadarMute(pData, size);
			}
			break;
		case 0x26:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T5_LO
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T5_HI){
				readAirInfo(pData);
			}
			break;
		case 0x29: 
			readAngleInfo(pData);
			break;
		case 0x7f:
			ReadVersionInfo(pData, size);
			break;
		}
		return false;
	}
	private void ReadRadarMute(byte[] pData, int size) {
		// TODO Auto-generated method stub 
			mCanbusData.setRadar_mute(Util.getData(pData[2], 0, 0)); 
			//刷新UI 
		mHandler.sendEmptyMessage(MUTE_STATE);
	}

	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 * @param pData
	 */
	  private void readAngleInfo(byte[] pData) {
		  
		  int eps =pData[2]*256+pData[3];
		
		  int direction =1; 
		if(Util.getData(pData[2], 7, 7)==1)
		{
			direction=-1; 
			eps=-eps/100;
		}else 
		{
 			eps=Util.get2byteToInt(pData[2], pData[3]); 
			direction=1;
			eps=eps/100; 
		}   
 		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	    }
	//车门数据有变化才刷新
			int old_door_data;
			private void ReadDoorInfo(byte[] pData, int size)
			{
				mDoorView.mFront=Util.getData(pData[2],2,2);
				mDoorView.mRear=Util.getData(pData[2],3,3);
				mDoorView.mRearLeft=Util.getData(pData[2],4,4);
				mDoorView.mRearRight=Util.getData(pData[2],5,5);
				mDoorView.mFrontLeft=Util.getData(pData[2],6,6);
				mDoorView.mFrontRight=Util.getData(pData[2],7,7);
				
				int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
						+ mDoorView.mFrontLeft + mDoorView.mFrontRight
						+ mDoorView.mRearLeft + mDoorView.mRearRight;
				if (nIsHasOneOpen == 0 ) {
					mDoorView.HideMsg();
				} else { 
							if(old_door_data!=Util.getData(pData[2], 2, 7))
							mDoorView.RefreshWithoutTimeout();
				}
				old_door_data=Util.getData(pData[2], 2, 7);
			}
			/**
			 * @param pData
			 * @param size
			 */
			private void ReadFrontRadar(byte[] pData, int size) { 
				
				mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
				mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
				mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
				mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
				mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
				mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3]);
				mFrontRadarView.mFrontMidRight =getRadarLevel(pData[4]);
				mFrontRadarView.mFrontRight = getRadarLevel(pData[5]);
				
				if (mRadarVedioView.getShow()) {
					mRadarVedioView.RefreshUpdata();
			}
			else {
				if (mFrontRadarView.getShow()) {
					mFrontRadarView.RefreshUpdata();
				}
			}
			
			}

			/**
			 * @param pData
			 * @param size
			 */
			private void ReadRearRadar(byte[] pData, int size) { 
				 
				mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
				mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
				mRadarVedioView.mRearMidRight =getRadarLevel(pData[4]);
				mRadarVedioView.mRearRight =getRadarLevel(pData[5]);
				mFrontRadarView.mRearLeft = getRadarLevel(pData[2]);
				mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3]);
				mFrontRadarView.mRearMidRight =getRadarLevel(pData[4]);
				mFrontRadarView.mRearRight =getRadarLevel(pData[5]);
				 
				if (mRadarVedioView.getShow()) {
					mRadarVedioView.RefreshUpdata();
			}
			else {
				if (mFrontRadarView.getShow()) {
					mFrontRadarView.RefreshUpdata();
				}
			}
			
			}
			//1:  紅2 黃3 。藍2。
			//2:  紅2 黃3 。藍1。
			//3  :紅2 黃3 。 
			//4:  紅2 黃2 。 
			//5:  紅2  黃1 。
			//6:  紅2  
			//7:  紅1  
			//8:  無
			private int getRadarLevel(int data){
				int radarData = 0;
				radarData=data&0xff;
				int level=0;
				if( radarData==1 ){
					level = 7;
				} else if(radarData==2 ){
					level = 4;
				} else if( radarData==3){
					level = 2;
				} else if( radarData==4){
					level = 1;
				} else{
					level = 8;
				}
				return level;
			}
			 

	private void ReadKeyInfo(byte[] pData) {
		if((pData[3] & 0xff) == 1){
			handleSWCPress(pData[2] & 0xFF);
		}else if((pData[3] & 0xff) == 0){
			handleSWCRelease(mCurrentSWCKeyCode);
		} 
	
	}

	private byte preRearAir = 0;
	private void readAirInfo(byte[] pData) {
		air_obj.airPower(Util.getData(pData[2],7));
		air_obj.AC(Util.getData(pData[2], 6));
		if(Util.getData(pData[2],5) == 1){
			air_obj.cycleMode(1);
		}else{
			air_obj.cycleMode(2);
		}
		air_obj.frontDisFog(Util.getData(pData[2],4));
		air_obj.autoMode(Util.getData(pData[2],3));
		air_obj.dual(Util.getData(pData[2],2));
		air_obj.ACMax(Util.getData(pData[2],1));
//		air_obj.maxFront(Util.getData(pData[2],1));
		air_obj.rearDisFog(Util.getData(pData[2],0));
		air_obj.windMode(Util.getData(pData[3],5,7));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3],0,3));
		if(pData[4] == 0x00){
			air_obj.setLeftTemp("LO");
		}else if(pData[4] == 0x1F){
			air_obj.setLeftTemp("HI");
		}else if(pData[4] >= 0x01 && pData[4] <= 0x1D){
			air_obj.setLeftTemp((pData[4]*0.5f + 17.5f) + "℃");
		}else{
			air_obj.setLeftTemp("--");
		}
		if(pData[5] == 0x00){
			air_obj.setRightTemp("LO");
		}else if(pData[5] == 0x1F){
			air_obj.setRightTemp("HI");
		}else if(pData[5] >= 0x01 && pData[5] <= 0x1D){
			air_obj.setRightTemp((pData[5]*0.5f + 17.5f) + "℃");
		}else{
			air_obj.setRightTemp("--");
		}
		//后空调
		if(preRearAir != pData[6]) {
			air_obj_rear.airPower(Util.getData(pData[6],7));
			//后座风速0-3
			air_obj_rear.windLevelMax(6);
			air_obj_rear.windLevel(Util.getData(pData[6], 4, 6)*2);
			air_obj_rear.setLeftTemp("Rear");
			air_obj_rear.setRightTemp("Rear");
			if (CanApp.air_show && (air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() > 0)) {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
				mAirView_rear.Refresh();
			} else {
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
			}
			preRearAir = pData[6];
		}else {
		//前空调
			if (CanApp.air_show && (air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)) {
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}
	}

	private int dealWindMode(int data)
	{
		switch(data)
		{
		case 0x01:
			return MyContants.WM_PARALLEL;
		case 0x02:
			return MyContants.WM_PARALLEL_DOWN;
		case 0x3:
			return MyContants.WM_DOWN;
		case 0x04:
			return MyContants.WM_UP_DOWN;
		case 0x05:
			return MyContants.WM_UP;
		case 0x06:
			return MyContants.WM_UP_PARALLEL;
		case 0x07:
			return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return 0;
	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadVersionInfo(byte[] pData, int size) {
		  byte[] data  = new byte[size];
			for(int i = 0;i < size - 2;i++)
			{
				data[i] = pData[i+2];
			}
			String isoString = "";
			try {
				isoString = new String(data,"ISO-8859-1");
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
			mCanbusData.CanVersion = isoString;
			 mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		        NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
			int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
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
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		if(AccOn==0)
		{
			old_door_data=0;
		}
	}
	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
	 
		return  Menu;
	} 
	public void goToOffset(int counter,int keyCode)
	{ 
		for(int i=0;i<counter;i++)
		{
			PerformSWCKey(keyCode);
		} 
	}
	@Override
	public void handleSWCPress(int keycode) {
	if(mCurrentSWCKeyCode != 0){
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
            case 0x03:
              	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
   		    		  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
   		    	 } else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE) {
               		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
   	                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
   		    	 }
               	break;
            case 0x04:
              	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_INCALL
              	 		||BTinfo2.bt_status==BTinfo2.CALL_STATE_DIALING){
   	    		 		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
   	    	 		}else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE){
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
						mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
              		}
               	break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x06:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
            	break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
            }
    
	}

	private void handlePanelPress(int keycode){
		if(mCurrentSWCKeyCode != 0){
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
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_A2DP;
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x0E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
//				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x0F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x10:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x11:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
    	if(mCurrentSWCKeyCode == 0){
			return;
		}
    	if(!mbSWCLongPress){
    	 if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER){
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			}else{
				PerformSWCKey(mCurrentSWCKeyCode);
			}
    	}
    	mbSWCLongPress = false;
		mHandler.removeMessages(SWC_LONG_PRESS);
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	public void handleSWCLongPress() {
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}  
	
	public void sendStringCmd(String str)
	{
		byte [] cmdArr=null;
		cmdArr=ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr,cmdArr.length);
		cmdArr=null;
	}
	
	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	class ChangAnRadarOnClick implements RadarOnClick{
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
			case R.id.camera_change:
				break; 
			case R.id.crtl_360_front:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T3) {
					// 雷达声音开关
					if (mCanbusData.getRadar_mute() == 1) {
						sendStringCmd("820100"); //open -> close
					} else {
						sendStringCmd("820101"); //close ->open
					}
				}
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T5_HI){
					sendStringCmd("8303010100");
				}
				break;
			case R.id.crtl_360_rear:
				sendStringCmd("8303010200");
				break;
			case R.id.crtl_360_left:
				sendStringCmd("8303010300");
				break;
			case R.id.crtl_360_right:
				sendStringCmd("8303010400");
				break;
			case R.id.quanjing_autoview:
				sendStringCmd("8303010500");
				break;
			case R.id.crtl_360_left_right:
				sendStringCmd("8303010600");
				break;
			case R.id.crtl_360_vision_set:
				sendStringCmd("8303010700");
				break;
			case R.id.ctrl_360_serven:
				sendStringCmd("8303010800");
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
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	} 
		 
		private static final int DISMISS_ICON=2;
		private static final int MUTE_STATE=4;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch(msg.what)
		{
			case MUTE_STATE:
				Button radar_mute=	( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
				if(mCanbusData.getRadar_mute()==1) {
					radar_mute.setText(getStr(R.string.raise_vw_radar_sound_open));
				}else {
					radar_mute.setText(getStr(R.string.raise_vw_radar_sound_close));
				}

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
	}
		
		public String getStr(int str_id)
		{
			return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
		}

	@Override
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
		if(Calendar.getInstance().get(Calendar.SECOND)%59 == 0){
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_M3){
				sendStringCmd("E20101");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T3){
				sendStringCmd("E20102");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T5_LO){
				sendStringCmd("E20104");
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BISU_T5_HI){
				sendStringCmd("E20105");
			}
		}
	}
}
