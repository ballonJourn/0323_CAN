package com.hcn.autocan.raise.Dongfeng;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;  
import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.RadarView;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SetUpData;
import com.hcn.util.Util;

import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

/**
 * @author lhr 东风景逸X5
 *2018-09-30
 */
public class Decoder_X5_R extends CanDataBaseDecorder{
	private String TAG=MyContants.TAG+"raise X5 -->";
	protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
	private CanData_Raise_AX7 mCanbusData;

	int[] AIR_VISIBLE_ID = {
		R.id.air_set_wind_down,
		R.id.air_set_wind_palle,
		R.id.air_set_wind_pall_down,
		R.id.air_set_wind_up_down,
		R.id.air_set_back_heat,
		R.id.air_set_fornt_heat,
		R.id.air_set_rear_switch,
		R.id.air_set_right_heat,
		R.id.air_set_left_heat,
		R.id.air_set_left_chair_wind,
		R.id.air_set_right_chair_wind,
	};

	int[] INVISIBLE_ID = {
		R.id.air_set_ac_max,
		R.id.air_set_wind_up,
		R.id.air_set_dual,
	};

	int[] AIR_VISIBLE_ID_S60EVE = {
			R.id.air_set_wind_down,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_back_heat,
			R.id.air_set_fornt_heat,
			R.id.air_set_rear_switch,
			R.id.air_set_left_heat,
	};

	int[] INVISIBLE_ID_S60EVE = {
			R.id.air_set_ac_max,
			R.id.air_set_wind_up,
			R.id.air_set_dual,
			R.id.air_set_right_heat,
	};



	int[][] Menu = { { R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_dvr, R.string.main_dvr },};

	int[][] Menu_m5 = {
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_dvr, R.string.main_dvr },};

	public int[][] getMainMenuItemData() {
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_S50
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_S50EV
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_SX6 ) {
			return null;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_22_M7
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_23_S60EVE){
			return Menu_m5;
		}
		return Menu;
	}

	public Decoder_X5_R(Context mContext) {
		super(mContext);
		air_obj=new AIR();
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_23_S60EVE){
			air_obj.setVisibleID(AIR_VISIBLE_ID_S60EVE);
			air_obj.setInvisibleID(INVISIBLE_ID_S60EVE);
		}else {
			air_obj.setVisibleID(AIR_VISIBLE_ID);
			air_obj.setInvisibleID(INVISIBLE_ID);
		}
	    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);

	    if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_22_M7){
			RadarView.setIsRardar_16(true);
			mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
			mRadarVedioView.setMisRardar_16(true);
			mRadarVedioView.SetRadarDisplay(0, true);
			mRadarView = new CanRadarWindow(R.layout.radar_layout);
		}else {
			mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
			mRadarVedioView.SetRadarDisplay(0, true);
			mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
			mDoorView = new CanDoorWindow(R.layout.door_layout);
		}
        
    	if (mCanbusData == null) {
			mCanbusData = new CanData_Raise_AX7();
		}  
    	initSetting();
		mRadarOnClick = new RadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				if(!is_dvr){
					return;
				}
				float point_x=0f;
				float point_y=0f;
				byte pointData[]=new byte[8];
				pointData[0]=(byte)0x83;
				pointData[1]=0x06;
				pointData[2]=0x03;
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
							layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
							layout_360_ctrl.setVisibility(View.GONE);
							layout_360_ctrl = null;
							ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
							camera_close.setVisibility(View.VISIBLE);
							camera_close = null;
							imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
							imgv.setVisibility(View.GONE);
							pointData[3]=0x01;
							point_x=event.getX();
							point_y=event.getY();
							mHandler.removeMessages(DISMISS_ICON);
							mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
						break;
					case MotionEvent.ACTION_MOVE:
						break;
					case MotionEvent.ACTION_UP:
						pointData[3]=0x00;
						point_x=event.getX();
						point_y=event.getY();
						break;
				}
				if(event.getAction()== MotionEvent.ACTION_UP
						||event.getAction()== MotionEvent.ACTION_DOWN){
					float point_x_800=point_x*(800f/1024f);
					float point_y_480=point_y*(480f/600f);
					Log.i(TAG,"x to 800 screen is "+point_x_800);
					Log.i(TAG,"y to 480 screen is "+point_y_480);
					pointData[4]=(byte)((int)point_x_800>>8);  //x high
					pointData[5]=(byte)((int)point_x_800&0xff);//x low
					pointData[6]=(byte)((int)point_y_480>>8);  //y high
					pointData[7]=(byte)((int)point_y_480&0xff);//x low;//y low
					sendCmdToCan(pointData,pointData.length);
				}

			}
		});

	}

	@Override
	public void RequestData() {
		sendStringCmd("90017F");
		sendStringCmd("900140");
	}

	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_X5
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_23_S60EVE) {
			sendTimeInfo();
		}
		sendCarType();
	}
	int preMin = -1;
	private void sendCarType() {
		Time t = new Time();
		t.setToNow();
		if (t.second%3==0x00) {//car type
			byte[] data = new byte[3];
			data[0] = (byte) 0xee;
			data[1] = (byte) 0x01;
			data[2] = (byte) 0x00;
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_S50) {
				data[2] = (byte) 0x01;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_S50EV) {
				data[2] = (byte) 0x02;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_SX6) {
				data[2] = 0x03;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_22_M7) {
				data[2] = 0x04;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_23_S60EVE){
				data[2] = 0x05;
			}
			sendCmdToCan(data, 3);
		}
	}

	Time time = null;
	byte[] oldSourceInfo = null;
	private void sendTimeInfo() {
		 if(time==null) {
			time = new Time();
		  }
		 time.setToNow(); 
		 byte TimeArr[] = new byte[5];
		 TimeArr[0]= 0x76;
		 TimeArr[1]= 0x03;
		 TimeArr[2]=(byte) time.hour;
		 TimeArr[3]=(byte) time.minute; 
		 TimeArr[4]=(byte) time.second;  
		 sendCmdToCan(TimeArr, TimeArr.length);
		 TimeArr = null;  
		
		//sendSource
		byte[] pData = new byte[10];
		pData[0] = (byte) 0x75;
		pData[1] = (byte) 0x08;
		switch (mCurMode) {
		case CanDataBaseDecorder.POWER_OFF:
			pData[2] = 0x07;
			break;
		case AppMode.TUNER:
			pData[2] = 0x01;
			RadioInfo();
			return;
		// case AppMode.CD:
		// pData[2] = 0x02;
		// break;
		case AppMode.VIDEO:// usb
			pData[2] = 0x03;
			break;
		case AppMode.MUSIC:
			pData[2] = 0x04;
			break;
		case AppMode.AUX:
			pData[2] = 0x05;
			break;
		case AppMode.BTA2DP:
			pData[2] = 0x06;
			break;
		case AppMode.BTHFP:
			pData[2] = 0x06;
			break;
		default:
			pData[2] = 0x00;
			break;
		}
			if (mIsMute) {
				pData[9] = 0x02;
			} else {
				pData[9] = 0x01;
			}

		for (int i = 3; i < 8; i++) {
			pData[i] = 0;
		}
		
		if(Util.checkDiff(pData, oldSourceInfo, pData[1], 2)){
			sendCmdToCan(pData, pData.length);
			oldSourceInfo = pData;
		}
		pData = null;	
		time = null;
	}

	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		//POWER_OFF时补发
		if(curMode == CanDataBaseDecorder.POWER_OFF){
			byte[] pData = new byte[10];
			pData[0] = (byte) 0x75;
			pData[1] = (byte) 0x08;
			pData[2] = 0x07;
				if (mIsMute) {
					pData[9] = 0x02;
				} else {
					pData[9] = 0x01;
				}


			for (int i = 3; i < 8; i++) {
				pData[i] = 0;
			}
			sendCmdToCan(pData, pData.length);
		}else{
			oldSourceInfo = new byte[10];
		}
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanData_Raise_AX7();
		}
		return mCanbusData;
	}

	 private byte [] carinfoArr=null;
	 private byte [] pannelArr=null; 
	 private byte [] airArr=null; 
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[0])
		{
		case 0x21:
			if(!Util.checkDiff(pData,carinfoArr,pData[1],2))
			{
				return false;
			}
			ReadCarInfo(pData,size);
			carinfoArr=pData;
			break;
		case 0x22:  
			if ((pData[2] & 0xff) >= 0x0E && (pData[2] & 0xff) <= 0x0F) {
                switch (pData[2] & 0xff) {
                    case 0x0E:
                        goToOffset(Util.get1byteToShort(pData[3]), OpandoraKeyIndex.KEY_VOL_DEC);
                        break;
                    case 0x0F:
                        goToOffset(Util.get1byteToShort(pData[3]), OpandoraKeyIndex.KEY_VOL_ADD);
                        break;
                }
                return false;
            }
			if ((pData[2] & 0xff) >= 0x0B && (pData[2] & 0xff) <= 0x0C) {
				switch (pData[2] & 0xff) {
					case 0x0B:
						goToOffset( 1,  OpandoraKeyIndex.KEY_SMART_CW);
						break;
					case 0x0C:
						goToOffset( 1,  OpandoraKeyIndex.KEY_SMART_CCW);
						break;
				}
				return false;
			}
			
			if(!Util.checkDiff(pData,pannelArr,pData[1],2))
			{
				return false;
			}
			pannelArr=pData;
			release_type=2;
			if((pData[3] & 0xff) == 1){
				panelClick(pData[2] & 0xFF);
				press_type=2;
			}else if((pData[3] & 0xff) == 0){
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;
		case 0x23:
			if(!Util.checkDiff(pData,airArr,pData[1],2))
			{
				return false;
			}
			ReadAirInfo(pData, size);
			airArr=pData; 
			 mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			  NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x36:
			ReadOutDoorTemp(pData, size);
			 mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			  NotifyUI(mCanbusData, pData[1]);
			break; 
		case 0x24:
		case 0x25:
		case 0x26:
			if(AutoCanBusType.eCBT_RAISE_DF_22_M7 == CanApp.getCanBusType()){
				ReadM5RadarInfo(pData, size);
			}else {
				ReadRadarInfo(pData, size);
			}
			break;
		case 0x28:
			ReadDoorInfo(pData, size);
			break;
		case 0x30:
			if(manual_backcar){//手动进后视 隐藏动态轨迹
				CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
				return false;
			}
			readAngleInfo(pData[2], pData[3]);
			break; 
		case (byte) 0x7F:
			ReadVersionInfo(pData, size);
			break; 
		case 0x40: 
			ReadSettingInfo(pData,size);
			break;
			
		}
		
		return false;
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadOutDoorTemp(byte[] pData, int size) {
		// TODO Auto-generated method stub
				String outDoorTemp="";
				if(Util.getData(pData[2], 7, 7)==1) {
					outDoorTemp="-";
				}else {
					outDoorTemp="";
				}
		
				int outdoorTemp=Util.getData(pData[2], 0, 6); 
	        	mCanbusData.outdoortemp = outDoorTemp+String.format("%d", outdoorTemp)
	                    + mServiceContext.getString(R.string.Centigrade);
//	       	 mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
//			  NotifyUI(mCanbusData, pData[1]); 
			 
	}
	int  old_outdoor_data=0;
	private void ReadAirInfo(byte[] pData, int size)
	{
		air_obj.airPower(Util.getData(pData[2], 7, 7));
		air_obj.AC(Util.getData(pData[2],6,6)); 
		 if(Util.getData(pData[2], 5, 5)==1) {
			 air_obj.cycleMode(1);
		 }else {
			 air_obj.cycleMode(2);
		 }
		 air_obj.rear(Util.getData(pData[2],4,4));
		 air_obj.autoMode(Util.getData(pData[2],3,3)); 
		 air_obj.dual(Util.getData(pData[2], 2, 2));
		 air_obj.rearDisFog(Util.getData(pData[2],1,1)); 
		air_obj.frontDisFog(Util.getData(pData[2],0,0));
		air_obj.rear(Util.getData(pData[2],4));

		if( pData[1] >= 8 ){
			air_obj.leftChairHeat(Util.getData(pData[8],4,7));
			air_obj.rightChairHeat(Util.getData(pData[8],0,3));
			air_obj.leftChairWind(Util.getData(pData[9],4,7));
			air_obj.rightChairWind(Util.getData(pData[9],0,3));
		}

		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[4]);
		air_obj.windMode(dealWindMode(pData[3]));
		if(air_obj.getWind_level()>0) {
			air_obj.airPower(1);
		}else {
			air_obj.airPower(0);
		}
		 if((pData[5]&0xFF) == 0x00){
			 air_obj.setLeftTemp( "LOW"); 
	        }else if((pData[5]&0xFF) == 0xFF){
	        	 air_obj.setLeftTemp( "HI"); 
	        } else  if((pData[5]&0xFF) == 0xFE) 
	        {
	        	air_obj.setLeftTemp( "_._"); 
	        }else
			{
	        	float temp=(float) (Util.get1byteToShort(pData[5]));
	        	 air_obj.setLeftTemp( ""+temp+"℃");  
	        }
		 
		 if((pData[6]&0xFF) == 0x00){
			 air_obj.setRightTemp( "LOW"); 
	        }else if((pData[6]&0xFF) == 0xFF){
	        	 air_obj.setRightTemp( "HI"); 
	        }else  if((pData[6]&0xFF) == 0xFE) 
	        {
	        	air_obj.setRightTemp( "_._"); 
	        }else{
	        	float temp=(float) (Util.get1byteToShort(pData[6]));
	        	 air_obj.setRightTemp( ""+temp+"℃");  
	        }
		 	  
	    
		if ( CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}
	private int dealWindMode(int data)
	{
		switch(data)
		{
		case 0x00:
			return MyContants.WM_PARALLEL;
		case 0x01:
			return MyContants.WM_PARALLEL_DOWN;
		case 0x2:
			return MyContants.WM_DOWN;
		case 0x03:
			return MyContants.WM_UP_DOWN;
		case 0x04:
			return MyContants.WM_UP; 
		}
		return 0;
	}

	@Override
	public void dealAirSet() {
		if(isAppTopRunning("com.hcn.autocan")&&getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		}else {
			Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
		}
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) { 
		
		item_top_light_delay.setItemIndex(Util.getData(pData[2], 6, 7));
		if(Util.getData(pData[2], 4, 5)>=0&&Util.getData(pData[2], 4, 5)<=2) {
		item_save_time.setItemIndex(Util.getData(pData[2], 4, 5));
		}
		 item_speed_lock.setItemIndex(Util.getData(pData[3], 7, 7));
		 item_auto_relock.setItemIndex(Util.getData(pData[3], 6, 6));
		 item_remote_lock.setItemIndex(Util.getData(pData[3], 5));
		 item_remote_window.setItemIndex(Util.getData(pData[3], 4));
		 item_mirror_fold.setItemIndex(Util.getData(pData[3], 3));
			initSetting() ;
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
	} 
	 private boolean manual_backcar;
	private boolean set_rev_line;
	  private void panelClick(int keyCode ) {
			// TODO Auto-generated method stu 
			if(mCurrentSWCKeyCode != 0
					||mbSWCLongPress==true){
				return;
			}
			mbSWCLongPress = false;
			mSWCKeyIntervalTime = System.currentTimeMillis();
			mHandler.removeMessages(SWC_LONG_PRESS);
			
	             switch(keyCode){ 
	             case 0x01: 
	            	    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;  
	                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x02:  //link bt
	            	//定制版进听伴
					 if(AutoCanBusType.eCBT_RAISE_DF_X5_H_CUSTOMIZED==CanApp.getCanBusType()) {
						 Util.startAPP(mServiceContext, "com.edog.car", "com.kaolafm.kradio.HubActivity");
					 }else{ //其他配置 蓝牙功能
						 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
						 {
							 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
						 }else
						 {
							 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
						 }
					 }
	            	 break;
	             case 0x03:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
	            	 break;
	             case 0x04:
	            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
	    			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
		        	 {
		        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
		        	 }else
		        	 {
		        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
		        	 }
	            	 break;
	             case 0x05:
	             	//DISP 定制版 进后视
					 if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_X5_H_CUSTOMIZED
							 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_S50
							 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_S50EV
							 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_SX6) {
						 if (mbackCarStatus == START) {
							 if(set_rev_line){ //如果设置过隐藏静态辅助线 则显示
								 SetUpData.getInstance(mServiceContext).setReverseLineValue(true);
								 set_rev_line=false;
							 }
							 handle360Video(false);
							 manual_backcar=false;
						 } else if (mbackCarStatus == STOP) {
						 	//手动进倒车，如果有静态辅助线则隐藏
							 if(SetUpData.getInstance(mServiceContext).getReverseLineValue()) {
								 set_rev_line=true;
								 SetUpData.getInstance(mServiceContext).setReverseLineValue(false);
							 }
							 handle360Video(true);
							 manual_backcar = true; //手动进倒车 不显示轨迹

						 }
					 } else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_X5_H) {
					 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
							 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
					 {
						 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					 }else
					 {
						 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					 }
				 }else {
					 mCurrentSWCKeyCode =K_BACKLIGHT;
				 }
	            	 break;
	             case 0x06:
	             	//实车是home edited by lhr
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
	            	 break;
	             case 0x07:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
	            	 break;
	             case 0x08:
	            	 mCurrentSWCKeyCode =K_BAND;
	            	 break;
	             case 0x09:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
	            	 break;
	             case 0x0A:
					 if(AutoCanBusType.eCBT_RAISE_DF_X5_H_CUSTOMIZED==CanApp.getCanBusType()) {
					 	mServiceContext.sendBroadcast(new Intent("action.event.enter"));
						// mCurrentSWCKeyCode = K_ENTER;
					 }else{
						 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
					 }
	            	 break;

	             case 0x0D:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
	            	 break;
	             case 0x0E:
	            	   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
		                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x0F:
	            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
	                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x10:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
	            	 break;
	             case 0x11:
	            	   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
		                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x12:
	            	   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
		                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x13:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
	            	 break;
	             case 0x14:
	            	 if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_X5_H) {
	            		 mCurrentSWCKeyCode =K_BACKLIGHT;
	            	 }else { 
						if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
								|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
							mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
						} else {
							mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
						}
				}
			break;
		case 0x15:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x16:// Media
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x17:// AS/PS
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
			break;
		case 0x18:// CLOCK
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
			break;
		case 0x19:// SEL(原车进高中低音设置)
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
			break;
		case 0x1A:
			if(isRadioMode()){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			}
			break;
		case 0x1B:
			if(isRadioMode()){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
			}
			break;
		case 0x1C:
			if(isRadioMode()){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
			}
			break;
		case 0x1D:
			if(isRadioMode()){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RANDOM;
			}
			break;
		case 0x1E:
			if(isRadioMode()){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP; //F-
			}
			break;
		case 0x1F:
			if(isRadioMode()){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;//F+
			}
			break;
	              default:
	              break;
	             }
	     }  
	public void goToOffset(int counter,int keyCode)
	{
		Log.i(TAG, "cw ccw " + counter);
		for(int i=0;i<counter;i++)
		{
			PerformSWCKey(keyCode);
		} 
	}
	private boolean isRadioMode(){

		if (AppMode.TUNER == mCurMode) {
			return true;
		}
		return false;
	}
	//车门数据有变化才刷新
		int old_door_data;
		private void ReadDoorInfo(byte[] pData, int size)
		{
			// mDoorView.mFront=Util.getData(pData[2],2,2);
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
						if(old_door_data!=Util.getData(pData[2], 3, 7))
						mDoorView.RefreshWithoutTimeout();
			}
			old_door_data=Util.getData(pData[2], 3, 7);
		}
		
	private void ReadCarInfo(byte[] pData, int size) {
        //方控
		release_type=1;
		if((pData[3] & 0xff) == 1){
			press_type=1;
			handleSWCPress(pData[2] & 0xFF);
		}else if((pData[3] & 0xff) == 0){
			handleSWCRelease(mCurrentSWCKeyCode);
		} 
	}

	private void ReadM5RadarInfo(byte[] pData, int size){

		if(pData[0]==0x24) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2],3);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],4);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4],4);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5],3);
			mRadarView.mRearLeft = getRadarLevel(pData[2],3);
			mRadarView.mRearMidLeft = getRadarLevel(pData[3],4);
			mRadarView.mRearMidRight = getRadarLevel(pData[4],4);
			mRadarView.mRearRight = getRadarLevel(pData[5],3);
		}else if(pData[0]==0x25) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2],3);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3],4);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4],4);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5],3);
			mRadarView.mFrontLeft = getRadarLevel(pData[2],3);
			mRadarView.mFrontMidLeft = getRadarLevel(pData[3],4);
			mRadarView.mFrontMidRight =getRadarLevel(pData[4],4);
			mRadarView.mFrontRight = getRadarLevel(pData[5],3);
		}else if(pData[0]==0x26) {
			mRadarView.mFrontLeftWide = getRadarLevel(pData[2],3);
			mRadarView.mFrontLeftMidWide = getRadarLevel(pData[2],3);
			mRadarView.mFrontRightWide = getRadarLevel(pData[3],3);
			mRadarView.mFrontRightMidWide = getRadarLevel(pData[3],3);
			mRadarView.mRearLeftWide = getRadarLevel(pData[4],3);
			mRadarView.mRearLeftMidWide = getRadarLevel(pData[4],3);
			mRadarView.mRearRightWide = getRadarLevel(pData[5],3);
			mRadarView.mRearRightMidWide = getRadarLevel(pData[5],3);

			mRadarVedioView.mFrontLeftWide = getRadarLevel(pData[2],3);
			mRadarVedioView.mFrontLeftMidWide = getRadarLevel(pData[2],3);
			mRadarVedioView.mFrontRightWide = getRadarLevel(pData[3],3);
			mRadarVedioView.mFrontRightMidWide = getRadarLevel(pData[3],3);
			mRadarVedioView.mRearLeftWide = getRadarLevel(pData[4],3);
			mRadarVedioView.mRearLeftMidWide = getRadarLevel(pData[4],3);
			mRadarVedioView.mRearRightWide = getRadarLevel(pData[5],3);
			mRadarVedioView.mRearRightMidWide = getRadarLevel(pData[5],3);
		}

		if (mbackCarStatus == START ) {
			if (mRadarVedioView.getShow()
					|| mRadarView.getShow()) {// //更新
				Log.i(TAG, "update radar");
				mRadarVedioView.RefreshUpdata();
				mRadarView.RefreshUpdata();
			}
		}
	}

	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
			if(pData[0]==0x24) {
				mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 3);
				mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 4);
				mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 4);
				mRadarVedioView.mRearRight = getRadarLevel(pData[5], 3);
				mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 3);
				mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 4);
				mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 4);
				mFrontRadarView.mRearRight = getRadarLevel(pData[5], 3);
			}else if(pData[0]==0x25) {
				mRadarVedioView.mFrontLeft = getRadarLevel(pData[2],3);
				mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3],4);
				mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4],4);
				mRadarVedioView.mFrontRight = getRadarLevel(pData[5],3);
				mFrontRadarView.mFrontLeft = getRadarLevel(pData[2],3);
				mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3],4);
				mFrontRadarView.mFrontMidRight =getRadarLevel(pData[4],4);
				mFrontRadarView.mFrontRight = getRadarLevel(pData[5],3);
			}
		 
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

		private int getRadarLevel(int data,int level){
			int radarData = 0;
			radarData=data&0xff;
			int level_temp=0;

			 if(radarData==0)
				{
					level_temp=8;
				}
			switch(level)
			{
			case 4:
				if(radarData==1)
				{
					level_temp=7;
				}else if(radarData==2)
				{
					level_temp=5;
				}else if(radarData==3)
				{
					level_temp=3;
				}else if(radarData==4)
				{
					level_temp=1;
				} else {
					level_temp=8;
				}
			break;
			case 3:
					if(radarData==1)
					{
						level_temp=7;
					}else if(radarData==2)
					{
						level_temp=4;
					}else if(radarData==3)
					{
						level_temp=1;
					} else {
						level_temp=8;
					}
			break;
			case 2:
				  if(radarData==1)
					{
						level_temp=6;
					}else if(radarData==2)
					{
						level_temp=1;
					}  else
					{
						level_temp=8;
					}
			break;
			}

			return level_temp;
		}

			
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadVersionInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		  byte[] data  = new byte[size];
			for(int i = 0;i < size - 2;i++)
			{
				data[i] = pData[i+2];
			}
			String isoString = "";
			try {
				isoString = new String(data,"ISO-8859-1");
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			 Log.i(TAG, "lhr version "+isoString);
			mCanbusData.CanVersion = isoString;
			 mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		        NotifyUI(mCanbusData, pData[1]);
	}
 
	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0
				||mbSWCLongPress==true){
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
            case 0x06:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
            	break;
            case 0x07:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break; 
            case 0x08:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
            	break; 
            case 0x03://上一曲，  
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
               break;
              case 0x04://下一曲， 
                  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                  break;
            case 0x09:
			case 0x0A:
           	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
        	 {
        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
        	 }else
        	 {
        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
        	 }
            	break;
			case 0x0B:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING ){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x0C:
				if( BTinfo2.bt_status==BTinfo2.CALL_STATE_INCALL
						||BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING
						||BTinfo2.bt_status==BTinfo2.CALL_STATE_DIALING){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x0F:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING ){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}
				break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
            }
    
	}

	/**
     * 按下的方控和释放的方控类型 不一致 则return。
     * 1:为 方控。   
     * 2:为 面板。 
     */
    private int press_type=-1;
    private int release_type=-1;
    
	@Override
	public void handleSWCRelease(int keycode) {
		 
		if(mCurrentSWCKeyCode == 0
    			||this.press_type!=release_type){
			return;
		}
    	
    	if(!mbSWCLongPress){
    	 if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER){
    	 		if(AutoCanBusType.eCBT_RAISE_DF_X5_H_CUSTOMIZED==CanApp.getCanBusType()) {
					PerformSWCKey(OpandoraKeyIndex.KEY_POWER);
				}else{
					PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
				}
			}else{
				PerformSWCKey(mCurrentSWCKeyCode);
			}
    	}
    	mbSWCLongPress = false;
		mHandler.removeMessages(SWC_LONG_PRESS);
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0; 
		press_type=-1;
		release_type=-1;
	}
	
	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}
	  
	public String getStr(int str_id)
	{
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
	}
	
	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 * 右视不显示轨迹
	 */
	
    private void readAngleInfo(byte dataH,byte dataL) {  
    	int eps = 0;
		int direction = 1;
	 	eps =(int) Util.get2byteToInt(dataH, dataL);
	 	
	 	eps=eps-7784;
 
		 if(eps<0)
		 {
			 	direction = -1;
	    		eps=-eps/100;
		 }else {
			 direction = 1;
	    		eps=eps/100;
		 }
 
			
		Log.i(TAG, "esp "+eps);
		Log.i(TAG, "direction "+direction);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    } 
 
	public IAir getAirBean()
	{
		if(air_obj==null)
		{
			 air_obj=new AIR();
		}
		return air_obj;
	}
	public CanAirWindowDisp getAirWindow()
	{
		if(mAirView==null)
		{
		    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
			int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub

	}

	int mRadioInfo_Freq = 0;
	@Override
	public boolean RadioInfo() {
		Log.d(TAG, "RadioInfo!!!!");
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_X5) {
			byte radioArr[] = new byte[10];
			radioArr[0] = (byte) 0x75;
			radioArr[1] = 0x08;
			radioArr[2] = 0x01;
			Log.i(TAG, "RadioInfoData.RadioInfo_Freq "
					+ RadioInfoData.RadioInfo_Freq);
			mRadioInfo_Freq = RadioInfoData.RadioInfo_Freq / 10;
			if (RadioInfoData.RadioInfo_band < 3) {
				radioArr[3] = 0x01;
				radioArr[4] = (byte) (mRadioInfo_Freq >> 8 & 0xFF);
				radioArr[5] = (byte) (mRadioInfo_Freq & 0xFF);
			} else { // am
				radioArr[3] = 0x03;
				radioArr[4] = (byte) (mRadioInfo_Freq >> 8 & 0xFF);
				radioArr[5] = (byte) (mRadioInfo_Freq & 0xFF);
			}
			radioArr[6] = 0;
			radioArr[7] = 0;
			radioArr[8] = 0;
				if (mIsMute) {
					radioArr[9] = 0x02;
				} else {
					radioArr[9] = 0x01;
				}

			Log.i(TAG, ConvertHelper.byte2HexString(radioArr));
			if(Util.checkDiff(radioArr, oldSourceInfo, radioArr[1], 2)){
				sendCmdToCan(radioArr, radioArr.length);
				oldSourceInfo = radioArr;
			}
			radioArr = null;
		}
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub
		
	} 
		  
		ISettingItem item_top_light_delay=new SettingItem(); 
		ISettingItem item_save_time =new SettingItem();  
		ISettingItem item_speed_lock =new SettingItem();  
		ISettingItem item_auto_relock =new SettingItem();  
		//
		ISettingItem item_remote_lock = new SettingItem();
		ISettingItem item_remote_window = new SettingItem();
		ISettingItem item_mirror_fold = new SettingItem();
		
		ArrayList<ISettingItem> settingList=new ArrayList<ISettingItem>();
		IMenuItem menuSetting =new MenuItem();
		 
		
		String top_light_delay[][]=
			{{getStr(R.string.rs_df_no),"10 "+getStr(R.string.hw_time_unit_sec)  
			,"20 "+getStr(R.string.hw_time_unit_sec),"30 "+getStr(R.string.hw_time_unit_sec)  }
		 ,{"80020000","80020001","80020002","80020003" }}; 
		
		String save_time[][]=
			{{"10 "+getStr(R.string.hw_time_unit_min),"20 "+getStr(R.string.hw_time_unit_min)
			,"30 "+getStr(R.string.hw_time_unit_min)}
		 ,{"80020100","80020101","80020102" }}; 
		String speed_lock[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
		 ,{"80020200","80020201" }}; 
		String auto_relock[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
		 ,{"80020300","80020301" }};
		//
		String remote_lock[][]=
			{{getStr(R.string.GMOnlyLight),getStr(R.string.GMLightOrHorn)  }
		 ,{"80020400","80020401" }};
		String remote_window[][]=
			{{getStr(R.string.short_press),getStr(R.string.long_press)  }
		 ,{"80020500","80020501" }};
		String mirror_fold[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
		 ,{"80020600","80020601" }};
		
		
		private void initSetting() { 
			item_top_light_delay.setItemTitle(getStr(R.string.rs_df_top_light_delay));
			item_top_light_delay.setItemDialogStr(top_light_delay);
			
			item_save_time.setItemTitle(getStr(R.string.rs_df_save_time));
			item_save_time.setItemDialogStr(save_time); 
			
			item_speed_lock.setItemTitle(getStr(R.string.rs_df_speed_lock));
			item_speed_lock.setItemDialogStr( speed_lock);  
			
			item_auto_relock.setItemTitle(getStr(R.string.rs_df_auto_relock));
			item_auto_relock.setItemDialogStr( auto_relock); 
			//
			item_remote_lock.setItemTitle(getStr(R.string.remote_lock_car));
			item_remote_lock.setItemDialogStr( remote_lock);
			item_remote_window.setItemTitle(getStr(R.string.remote_close_window));
			item_remote_window.setItemDialogStr( remote_window);
			item_mirror_fold.setItemTitle(getStr(R.string.hw_gm_mirror_auto_fold));
			item_mirror_fold.setItemDialogStr( mirror_fold);
			
			settingList.clear();

			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_22_M7){
				if( Util.isPort()){
					settingList=addToSettingItem(settingList, item_top_light_delay);
					settingList=addToSettingItem(settingList, item_remote_lock);
					settingList=addToSettingItem(settingList, item_remote_window);
					settingList=addToSettingItem(settingList, item_mirror_fold);
				}else {
					settingList=addToSettingItem(settingList, item_top_light_delay);
					settingList=addToSettingItem(settingList, item_save_time);
					settingList=addToSettingItem(settingList, item_speed_lock);
					settingList=addToSettingItem(settingList, item_auto_relock);
				}
			}else {
				settingList=addToSettingItem(settingList, item_top_light_delay);
				settingList=addToSettingItem(settingList, item_save_time);
				settingList=addToSettingItem(settingList, item_speed_lock);
				settingList=addToSettingItem(settingList, item_auto_relock);
				settingList=addToSettingItem(settingList, item_remote_lock);
				settingList=addToSettingItem(settingList, item_remote_window);
				settingList=addToSettingItem(settingList, item_mirror_fold);

			}
			menuSetting.setMenuTitle("setting");
			menuSetting.setSettingItem(settingList);
			allMenu=addToMenu(allMenu, menuSetting);
		} 
		
		/**
		 * @param iSettingItem
		 * @param which
		 */
		public void callBackSetClick(ISettingItem iSettingItem, int which) {
		 
		}
		
		public ArrayList<IMenuItem> getMenuItemList()
		{
			return allMenu;
		}
		  
			public void sendStringCmd(String str)
			{
				byte [] cmdArr=null;
				cmdArr=ConvertHelper.hexString2ByteArray(str);
				sendCmdToCan(cmdArr,cmdArr.length);
				cmdArr=null;
			}
			  
		    public void OnItemClickCanMenuFragment(CanActivity canActivity,int imageID) {
		    	    if (canActivity == null) {
		    	      return;
		    	     }
		    	     if(imageID == R.drawable.can_setting)
		    	     {
		    	         canActivity.switchFragment(HW_SettingFragmet.class.getName());
					 }else if(imageID == R.drawable.can_dvr){
		    	    	//DVR 功能 走AUX 视频输入 。类似右视
						 sendStringCmd("8306010000000000");
						 mRadarVedioView.SetRadarDisplay(2, true);
		    	    	handleRightVideo(true);
						 showRadarPage(1);
						 is_dvr=true;
					 }else if (imageID == R.drawable.can_air) {
						canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
					}
		    	  }

	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;
	private static final int DISMISS_ICON = 2;
	private boolean is_dvr=false;
	class RadarOnClick implements CanRadarVedioWindow.RadarOnClick {
		@Override

		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.camera_close:
					handleRightVideo(false);
					sendStringCmd("8306020000000000");
					 mRadarVedioView.SetRadarDisplay(0, true);
					showRadarPage(0);
					is_dvr=false;
					break;
				default:
					break;
			}
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case DISMISS_ICON:
				Log.i(TAG, "dismiss ctrl icon");
				layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl = null;

				imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				camera_close = null;
				break;
		}
	}

	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[4];
		cmdByte[0] = (byte) 0xA8;
		cmdByte[1] = (byte) 0x02;
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				cmdByte[2] = 0x00;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_ac:
				cmdByte[2] = 0x01;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_auto:
				cmdByte[2] = 0x02;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_fornt_heat:
				cmdByte[2] = 0x06;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_palle:
				cmdByte[2] = 0x07;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_pall_down:
				cmdByte[2] = 0x08;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_down:
				cmdByte[2] = 0x09;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_up_down:
				cmdByte[2] = 0x0A;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_fan_add:
				cmdByte[2] = 0x0B;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_fan_dec:
				cmdByte[2] = 0x0C;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_left_t_add:
				cmdByte[2] = 0x0D;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_left_t_dec:
				cmdByte[2] = 0x0E;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_right_t_add:
				cmdByte[2] = 0x0F;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_right_t_dec:
				cmdByte[2] = 0x10;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_back_heat:
				cmdByte[2] = 0x17;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_cycle_btn:
				if(air_obj.getCycleMode() == 1){
					cmdByte[2] = 0x05;
				}else {
					cmdByte[2] = 0x04;
				}
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_rear_switch:
				cmdByte[2] = 0x15;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_left_heat:
				cmdByte[2] = 0x18;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_right_heat:
				cmdByte[2] = 0x19;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_left_chair_wind:
				cmdByte[2] = 0x1A;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_right_chair_wind:
				cmdByte[2] = 0x1B;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}

		return super.callBackOnTouch(v, event);
	}
}
