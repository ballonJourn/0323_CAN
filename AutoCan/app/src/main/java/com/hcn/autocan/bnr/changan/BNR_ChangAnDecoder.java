/**
 * 
 */
package com.hcn.autocan.bnr.changan;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
 

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.Fragment_AirSetAll;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.common.*;

/**
 * @author lhr
 *2018-08-24
 */
public class BNR_ChangAnDecoder extends CanDataBaseDecorder{
	String TAG="BNR_ChangAnDecoder->";
	
	int[][] Menu = {
			{ R.drawable.can_setting, R.string.main_canset }, 
			{ R.drawable.can_air, R.string. main_carAir },  
			{ R.drawable.can_panorama, R.string.raz_chAn_cam }, 
//			{ R.drawable.can_tpms, R.string.TPMS }, 
			//{ R.drawable.can_power_n, R.string. main_power },  
			};
	
	int [] AIR_INVISIBLE_ID= {
 			R.id.air_set_right_heat,
 			R.id.air_set_left_heat,
 		//	R.id.air_set_air_off_on,
			R.id.air_set_dual,
//			R.id.air_set_right_heat
	};
	
	int [] AIR_VISIBLE_ID= {
 			R.id.air_set_back_heat,
	};
	
	byte [] cmdRear_miorr =new byte[4];
	
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();
	
	private IAir air_obj;
	private BNR_ChangAnData mCanbusData;
    protected CanAirWindowDisp mAirView = null;
    private FrontRadarWindow mFrontRadarView = null;
    private RadarOnClick mRadarOnClick = null;
    
    ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();

	SharedPreferencesUtil mSharedPreferencesUtil = null;
	
	/**
	 * @param mContext
	 */
	public BNR_ChangAnDecoder(Context mContext) {
		super(mContext);
		mCanbusData=(BNR_ChangAnData) getCanbusData();
	
	    air_obj=new AIR(); 
	    air_obj.setInvisibleID(AIR_INVISIBLE_ID);
	    
	    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
	    mDoorView = new CanDoorWindow(R.layout.door_layout);
	    
	    front_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
    	front_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
    	rear_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
    	rear_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
    	bk_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
    	 
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);

		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
    
    	// 带全景车型 不显示雷达。
//    	   if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_CHANGAN_CS75
//    	           || CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_CHANGAN_KeSai)  { 
    	    mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
    	    
    	    mRadarOnClick = new ChangAnRadarOnClick();
    	    
    	    mRadarVedioView.SetRadarDisplay(1, true);
   			mRadarVedioView.setRadarOnClick(mRadarOnClick);
   			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
   	            @Override
   	            public void OnTouch(View v, MotionEvent  event) {
   	            	switch(event.getAction())
   	            	{
   	            	case MotionEvent.ACTION_DOWN:
   	            		if(mCanbusData.getRightVideo() ==1)	//右视隐藏倒车的东西
   	            			return ;
   	            		
   	            		layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
   	            		layout_360_ctrl.setVisibility(View.GONE);
   	 					layout_360_ctrl=null;
   	 					imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
   	 					imgv.setVisibility(View.VISIBLE);
   	 					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
   	 					camera_close.setVisibility(View.VISIBLE);
   	 					camera_close=null;
   	 				
   	            		myHandler.removeMessages(DISMISS_ICON);
   	            		myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
   	            		
   						byte[] data_down = new byte[8];
   						data_down[0] = (byte) 0xE3;
   						data_down[1] = 0x05;
   						data_down[2] = 0x01;
   						data_down[3] = Util.HiByte((char) ((800/1024)*event.getX()));
   						data_down[4] = Util.LoByte((char) ((800/1024)*event.getX()));
   						data_down[5] = Util.HiByte((char) ((480/1024)*event.getY()));
   						data_down[6] = Util.LoByte((char) ((480/1024)*event.getY()));
   						data_down[7] = 0x00;// 保留
//   						Log.d(TAG, "data_down event.getX()="+event.getX());
//   						Log.d(TAG, "data_down event.getY()="+event.getY());
//   						Log.d(TAG, "data_down Data1="+data_down[3]);
//   						Log.d(TAG, "data_down Data2="+data_down[4]);
//   						Log.d(TAG, "data_down Data3="+data_down[5]);
//   						Log.d(TAG, "data_down Data4="+data_down[7]);
   						Log.i(TAG, "touch msg "+ConvertHelper.byte2HexString(data_down));//Hextochar
   						sendCmdToCan(data_down, data_down.length);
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
//   	    }  else  {
    			mRadarVedioView.SetRadarDisplay(0, true);
    	    	mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
//    	   }
    	   initSetting();
    	   initLight(); 
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[3];
		cmdByte[0]=(byte) 0xE2;
		cmdByte[1]=0x01;
		cmdByte[2]=0x00;
		Time t = new Time();
		t.setToNow();
		if (t.second % 0x03 == 0) {
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_CHANGAN_CS75L_SDAIR) {
				cmdByte[2] = 0x00;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_CHANGAN_CS75M_AUTOAIR) {
				cmdByte[2] = 0x01;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_CHANGAN_CS75H_AUTOAIR_RIGHTVIDIO) {
				cmdByte[2] = 0x02;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_CHANGAN_CS75L_SDAIR_360) {
				cmdByte[2] = 0x03;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_CHANGAN_CS75_2017) {
				cmdByte[2] = 0x04;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_CHANGAN_CS35_2017) {
				cmdByte[2] = 0x05;
			}
			sendCmdToCan(cmdByte,cmdByte.length);
		}

	}

	@Override
	public CanBaseData getCanbusData() {
		if(mCanbusData==null) {
			mCanbusData= new BNR_ChangAnData();
			return  mCanbusData;
		}
		return mCanbusData;
	}
	
	private byte [] airArr=null; 
	@Override
	public boolean ParseData(byte[] pData, int size) { 
		switch(pData[0]) {
		case 0x16:		//车速
			break;
				
		case 0x20:
			ReadKeyInfo(pData,size);
			break;
			
		case 0x21:
			if(!Util.checkDiff(pData,airArr,pData[1],2)) {
				return false;
			}
			ReadAirInfo(pData, size);
			airArr = pData; 
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
			
		case 0x22:
			ReadRearRadar(pData, size);
			break;
			
		case 0x23:
			ReadFrontRadar(pData, size);
			break;
			
		case 0x29:	
		    //如果是右视。则不显示 轨迹。
			if(mCanbusData.getRightVideo()==1) {
				CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
				return false;
			}
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_CHANGAN_CS75L_SDAIR_360) {
				return false;
			}
			readAngleInfo(pData);
			break;
		case 0x30:
				Read360Info(pData, size);
			break;
		
		case (byte) 0xd2:		
			ReadTpmsInfo(pData, size);
			ReadTpmsWarnInfo(pData, size);
			break;
			
		case 0x3A:
			ReadDoorInfo(pData, size);	
		    mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		    NotifyUI(mCanbusData, pData[1]);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
			break;
		
		case 0x50:	//发动机转速
			break;
		
		case 0x66:
			ReadSettingInfo(pData, size);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
			break;
			
		case 0x67:
			ReadLightInfo(pData, size);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
			break;
		
		case (byte) 0xff:	//附加信息未加
			ReadVersionInfo(pData, size);
			break;
		}
		return false;
	}
	
	/**
	 * 倒车时 不处理。非倒车时 主动进入倒车。
	 * @param pData
	 * @param size
	 */
	private void Read360Info(byte[] pData, int size) {
		mCanbusData.setCam_360(Util.getData(pData[2], 7, 7));
		Log.i(TAG, "Read360Info cam 360 "+mCanbusData.getCam_360());
		Log.i(TAG, "Read360Info mbackCarStatus"+mbackCarStatus);	//别过滤，否则关不了倒车
		//关掉
		int valueIndex = (Integer) mSharedPreferencesUtil.get("BNR_CANGAN", 0);
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_CHANGAN_CS75H_AUTOAIR_RIGHTVIDIO){
			if( valueIndex != 1){
				return;
			}
		}

		if(mCanbusData.getCam_360()==1) {
			handle360Video(true);
		}else {
			handle360Video(false);
		}
	}

	/** 打开右视：不显示雷达，不显示轨迹。
	 * 倒车状态下 则把信号切到AUX。
	 * 非倒车状态下，先打开倒车APP，然后切AUX。
	 * 
	 * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。
	 * 倒车状态下，将信号切到 倒车信号。
	 * 非倒车情况下。如果进入过右视，则退出倒车APP。如果没进入过，则不操作。
	 * @param
	 * @param
	 */ 
	 
	private void ReadRightVideo() {
		if(mCanbusData.getRightVideo() == 1) {
			mCanbusData.setRightVideo(0);
		}else {
			mCanbusData.setRightVideo(1);
		}
		Log.i(TAG, "ReadRightVideo right video "+mCanbusData.getRightVideo());
		if(mCanbusData.getRightVideo() == 1)  { 
			handleRightVideo(true);
		}
	 if(mCanbusData.getRightVideo()==0) {	//原来==0
	 	handleRightVideo(false);
	 }
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		Log.d(TAG, "ReadSettingInfo pData=="+pData);
		item_elec_unlock.setItemIndex(Util.getData(pData[2],7,7));	//位置相反，未调
		item_run_auto_lock.setItemIndex(Util.getData(pData[2],6,6));
		item_off_auto_lock.setItemIndex(Util.getData(pData[2],5,5));
		
		item_front_light_delay.setItemIndex(Util.getData(pData[3],5,7));
		item_light_turn.setItemIndex(Util.getData(pData[3],3,4));
		
		item_wiper_help.setItemIndex(Util.getData(pData[4],6,6));
		
		item_unlock_auto_gas.setItemIndex(Util.getData(pData[5],7,7));
		Log.d(TAG, "ReadSettingInfo Util.getData(pData[5],5,6)=="
				+Util.getData(pData[5],5,6));
		if(Util.getData(pData[5],5,6) < 2) {
			item_unlock_fall_win.setItemIndex(Util.getData(pData[5],5,6));	//去掉了4S
		}
		item_air_auto_clean.setItemIndex(Util.getData(pData[5],4,4));
		
		initSetting();
	}

///////////////////////////////车身设置//////////////////////
	ISettingItem item_reset = new SettingItem();
	ISettingItem item_reset_maintain = new SettingItem();	//保养信息重置
	ISettingItem item_maintain_info = new SettingItem(); 	//保养提醒：只有发送命令无回调，主动刷UI
	ISettingItem item_rear_mirror = new SettingItem(); 	//后视镜
	ISettingItem item_wiper_help = new SettingItem(); 	//舒适操作->倒车后雨刮辅助
	ISettingItem item_elec_unlock = new SettingItem(); 	//门窗->遥控解锁
	ISettingItem item_run_auto_lock = new SettingItem(); 	//门窗->行车自动落
	ISettingItem item_off_auto_lock = new SettingItem(); 	//门窗->熄火自动解
	ISettingItem item_unlock_auto_gas = new SettingItem(); 	//空调自动通风-锁主动换气
	ISettingItem item_unlock_fall_win = new SettingItem(); 	//空调自动通风->解锁降窗通风
	ISettingItem item_front_light_delay = new SettingItem(); 	//灯光->前照灯延时
	ISettingItem item_light_turn = new SettingItem(); 	//灯光->一键转向
	ISettingItem item_air_auto_clean = new SettingItem();	//空调自动通风->智能空气净化
	
	IMenuItem menuSetting = new MenuItem();
	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	
	String private_reset[][]={{""},{"8802ff00" }};
	String private_reset_maintain[][]={{""},{"88020A00" }};
	 
	String  maintain_notice[][]=
			{{getStr(R.string.bnr_changan_maintain_unnotice),getStr(R.string.bnr_changan_maintain_notice)  }
			 ,{"","" }};	//组合命令在callsetonClick中发送
	String rear_miroor[][]=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
			,{"","" }};		//组合命令在callsetonClick中发送
	 
	String wiper_help[][]=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		,{"88020600","88020601" }};
	String lec_unlock[][]=
		{{getStr(R.string.hw_gm_all_door),getStr(R.string.hw_gm_driver_door)}
		 ,{"88020000","88020001" }};
	String un_auto_lock[][]=
		 {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		   ,{"88020100","88020101" }};
	String off_auto_lock[][]=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		  ,{"88020200","88020201" }};
	String unlock_auto_gas[][]=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		 ,{"88020700","88020701" }};
	String unlock_fall_win[][]=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
		 ,{"88020800","88020801" }};
	String air_clean_sys[][]=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		 ,{"88020900","88020901" }};
	String front_light_delay[][]=
		{{getStr(R.string.hw_gm_close),"10"+getStr(R.string.hw_time_unit_sec) ,"30"+getStr(R.string.hw_time_unit_sec),
		 "60"+getStr(R.string.hw_time_unit_sec),"120"+getStr(R.string.hw_time_unit_sec)}
			 ,{"88020300","88020301","88020302" ,"88020303","88020304"}};
	String light_turn[][]=
		{{getStr(R.string.hw_gm_close),"3"+getStr(R.string.hw_unit_times),
			"5"+getStr(R.string.hw_unit_times),"7"+getStr(R.string.hw_unit_times) }
		 ,{"88020400","88020401","88020402" ,"88020403"}};
	String air_auto_clean[][]=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		 ,{"88020900","88020901"}};

	// 右视开关，与协议无关：打开右视开关的时候才支持右视切换。
	ISettingItem item_right_vedio = new SettingItem();
	String right_vedio[][] =
			{{getStr(R.string.hw_gm_close), getStr(R.string.str_key_switch),getStr(R.string.str_turn_right)}
					, {"", "",""}};
	int mHaveRightVedio = 0;
		 
	private void initSetting() { 
		item_reset.setItemTitle(getStr(R.string.hw_chAn_reset));
		item_reset.setItemDialogStr(private_reset);
		item_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		
		item_reset_maintain.setItemTitle(getStr(R.string.raise_hd_reset_maintenan));	//保养信息重置
		item_reset_maintain.setItemDialogStr(private_reset_maintain);
		item_reset_maintain.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		
		item_maintain_info.setItemTitle(getStr(R.string.bnr_changan_maintain_infor));
		item_maintain_info.setItemDialogStr(maintain_notice);
		
		item_rear_mirror.setItemTitle(getStr(R.string.hw_chAn_rear_mirror ));	
		item_rear_mirror.setItemDialogStr(rear_miroor);
		
		item_wiper_help.setItemTitle(getStr(R.string.hw_chAn_bkc_wriper_help ));
		item_wiper_help.setItemDialogStr(wiper_help);
		
		item_elec_unlock.setItemTitle(getStr(R.string.hw_chAn_elec_unlock ));
		item_elec_unlock.setItemDialogStr(lec_unlock);
		
		item_run_auto_lock.setItemTitle(getStr(R.string.hw_chAn_run_auto_lock ));
		item_run_auto_lock.setItemDialogStr(un_auto_lock);
		
		item_off_auto_lock.setItemTitle(getStr(R.string.hw_chAn_off_auto_lock ));
		item_off_auto_lock.setItemDialogStr(off_auto_lock);
		
		item_unlock_auto_gas.setItemTitle(getStr(R.string.hw_chAn_unlock_auto_gas ));
		item_unlock_auto_gas.setItemDialogStr(unlock_auto_gas);
		
		item_unlock_fall_win.setItemTitle(getStr(R.string.hw_chAn_unlock_fall_win ));
		item_unlock_fall_win.setItemDialogStr(unlock_fall_win);
		
		item_front_light_delay.setItemTitle(getStr(R.string.hw_chAn_front_light_delay ));
		item_front_light_delay.setItemDialogStr(front_light_delay);
		
		item_light_turn.setItemTitle(getStr(R.string.hw_chAn_turn ));
		item_light_turn.setItemDialogStr(light_turn);
		
		item_air_auto_clean.setItemTitle(getStr(R.string.hw_chAn_air_clean_sys ));
		item_air_auto_clean.setItemDialogStr(air_auto_clean);

		//0 关。1 默认。 2 右舵车，左转向灯触发。  3 左舵车，右转向灯触发。
		int valueIndex = (Integer) mSharedPreferencesUtil.get("BNR_CANGAN", 0);
		item_right_vedio.setItemDialogStr(right_vedio);
		item_right_vedio.setItemIndex(valueIndex);
		mHaveRightVedio = valueIndex;
		item_right_vedio.setItemTitle(getStr(R.string.zotye_360));
		item_right_vedio.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        
		settingList.clear();
		settingList=addToSettingItem(settingList, item_reset);
		settingList=addToSettingItem(settingList, item_reset_maintain);
		settingList=addToSettingItem(settingList, item_maintain_info);
		settingList=addToSettingItem(settingList, item_rear_mirror);
		settingList=addToSettingItem(settingList, item_wiper_help);
		settingList=addToSettingItem(settingList, item_elec_unlock);
		settingList=addToSettingItem(settingList, item_run_auto_lock);
		settingList=addToSettingItem(settingList, item_off_auto_lock);
		settingList=addToSettingItem(settingList, item_air_auto_clean);
		settingList=addToSettingItem(settingList, item_unlock_auto_gas);
		settingList=addToSettingItem(settingList, item_unlock_fall_win);
		settingList=addToSettingItem(settingList, item_front_light_delay);
		settingList=addToSettingItem(settingList, item_light_turn);
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_CHANGAN_CS75H_AUTOAIR_RIGHTVIDIO){
			settingList=addToSettingItem(settingList, item_right_vedio);
		}
		menuSetting.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
		menuSetting.setSettingItem(settingList);
		
		allMenu=addToMenu(allMenu, menuSetting);
	} 
	
///////////////////////////////灯光信息//////////////////////
	ISettingItem item_light_info =new SettingItem(); 
	
	IMenuItem menu_light_info =new MenuItem();
	ArrayList<ISettingItem> lightList=new ArrayList<ISettingItem>();
	
	 String light_info[][]=
		 {{getStr(R.string.hw_gm_close),getStr(R.string.hw_chAn_left_light) ,
		   getStr(R.string.hw_chAn_right_light),getStr(R.string.HWN_DoubleFlash)}
		 ,{"670100","670101","670110" ,"670111"}};
	 
	private void initLight() {	
		item_light_info.setItemTitle(getStr(R.string.hw_gm_turn_light ));
		item_light_info.setItemDialogStr(light_info);
		item_light_info.setItemType(MyContants.SETTING_NO_DIALOG);
		
		lightList.clear();
		lightList=addToSettingItem(lightList, item_light_info);
		 
		menu_light_info.setMenuTitle(getStr(R.string.hw_chAn_menu_light));
		menu_light_info.setSettingItem(lightList);
			
		allMenu = addToMenu(allMenu, menu_light_info);
	}
	
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadLightInfo(byte[] pData, int size) {
		Log.d(TAG, "ReadLightInfo item_light_info"+Util.getData(pData[2],0,1));
		item_light_info.setItemIndex(Util.getData(pData[2],0,1));
		initLight();

		//左右试图
		if(AutoCanBusType.eCBT_BNR_CHANGAN_CS75H_AUTOAIR_RIGHTVIDIO == CanApp.getCanBusType()){
			int value = (Integer) mSharedPreferencesUtil.get("BNR_CANGAN", 0);
			int light_left = Util.getData(pData[2], 0, 0);
			int light_right = Util.getData(pData[2], 1, 1);

			if( value == 2 && light_right == 1){
				handle360Video(true);
				myRightVideHandler.removeMessages(MSG_CHECK_360);
				return;
			}

			myRightVideHandler.removeMessages(MSG_CHECK_360);
			myRightVideHandler.sendEmptyMessageDelayed(MSG_CHECK_360,2000);
		}
	}

	/**
	 * 售后20220104 左右转向切左右视闪问题：
	 * 延时两秒，再关闭右视。
	 */
	public static final int MSG_CHECK_360 = 1;
	Handler myRightVideHandler=new Handler(){
		@Override
		public void handleMessage(Message msg) {
			super.handleMessage(msg);
			switch (msg.what){
				case MSG_CHECK_360:
					handle360Video(false);
					break;
			}
		}
	};
	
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
		} else {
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
		} else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}
	}
	
	int  old_outdoor_data=0;
	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.autoMode(Util.getData(pData[2],4,4)); 
		air_obj.AC(Util.getData(pData[2],3,3)); 
		if(Util.getData(pData[2],2,2) == 1) {
			air_obj.cycleMode(1); 
		}else {
			air_obj.cycleMode(2); 
		}
		air_obj.frontDisFog(Util.getData(pData[2],1,1));
		air_obj.rearDisFog(Util.getData(pData[2],0,0));
		
		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[3]);
		if(air_obj.getWind_level()>0) {
			air_obj.airPower(1);
		}else {
			air_obj.airPower(0);
		}
		air_obj.windMode(dealWindMode(pData[4]));
		
		Log.d(TAG,"ReadAirInfo pData[5]&0xFF=="+(pData[5]&0xFF));
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_CHANGAN_CS75L_SDAIR
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_CHANGAN_CS75L_SDAIR_360) {
			air_obj.setLeftTemp((pData[5]&0xFF)+ 
					getStr(R.string.hw_haval_air_level)); 
		}else {
			if((pData[5]&0xFF) == 0x00){	//温度未调
				air_obj.setLeftTemp( "LOW"); 
			}else if((pData[5]&0xFF) == 0xFF){
				air_obj.setLeftTemp( "HI"); 
			}else{
				float temp=(float) (18+(pData[5]-1)*0.5);
				air_obj.setLeftTemp( ""+temp+"℃");  
			}
		}
	       	air_obj.setRightTemp("ONE");  
		
		if ( CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}
	
	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 * @param pData
	 */
	  private void readAngleInfo(byte[] pData) {
		 int eps = Util.get2byteToInt(pData[2], pData[3]);
		 int direction =0;
		 if(Util.getData(pData[3], 7, 7)==0) {
			direction = 1;		//10进制：25-1
			if(eps>=1 && eps <25) {
				eps = (int) Math.rint(eps*2.2);
			} else if(eps == 25){
				eps = 54;
			} 
		}else { 
			direction = -1;	//255-230
			if(eps>230 && eps<=255) {
				eps =  (256-eps)*2+1;
			} else if(eps == 230) {
				eps = 54;
			}
		 
		}   
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	 }
	  
	//车门数据有变化才刷新
		int old_door_data;
		private void ReadDoorInfo(byte[] pData, int size){
			mDoorView.mFrontLeft=Util.getData(pData[2],5,5);
			mDoorView.mFrontRight=Util.getData(pData[2],4,4);
			mDoorView.mRearLeft=Util.getData(pData[2],3,3);
			mDoorView.mRearRight=Util.getData(pData[2],2,2);
			mDoorView.mRear=Util.getData(pData[2],1,1);
			mDoorView.mFront=Util.getData(pData[2],0,0);
				
			int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
			if (nIsHasOneOpen == 0 ) {//当全部为关，则隐藏
				mDoorView.HideMsg();
			} else { 
				if(old_door_data != Util.getData(pData[2],0,5)) {
					Log.d(TAG, "ReadDoorInfo old_door_data=="+old_door_data);
					mDoorView.RefreshWithoutTimeout();
				}
			}
			old_door_data = Util.getData(pData[2],0,5);
				
			mCanbusData.setRemindMile(Util.get2byteToInt(pData[3], pData[4]));
			Log.d(TAG, "ReadDoorInfo mCanbusData.getRemindMile()="+mCanbusData.getRemindMile());
			if(mCanbusData.getRemindMile() != 0){
				  mCanbusData.CanVersion = versionString +  "     "+getStr(R.string.changan_remain_oil) + mCanbusData.getRemindMile()+"KM";
//				    mCanbusData.setRefreshType(CanBaseData.CanVersionType);
//	                NotifyUI(mCanbusData, pData[1]);
			} else{
				   mCanbusData.CanVersion = versionString;
//				    mCanbusData.setRefreshType(CanBaseData.CanVersionType);
//				    NotifyUI(mCanbusData, pData[1]);
			}
			item_rear_mirror.setItemIndex(Util.getData(pData[5],7,7));
			initSetting();
		} 

	/**
	 * @param pData
	 * @param size
	 */
	 private void ReadKeyInfo(byte[] pData, int size) {
		release_type=1;
		if((pData[3] & 0xff) == 1){
			press_type=1;
			handleSWCPress(pData);
		}else if((pData[3] & 0xff) == 0){
			handleSWCRelease(mCurrentSWCKeyCode);
		} 
	 }
	
	private int dealWindMode(int data) {
		switch(data) {
		case 0x00:
			return MyContants.WM_PARALLEL;
		case 0x01:
			return MyContants.WM_PARALLEL_DOWN;
		case 0x02:
			return MyContants.WM_DOWN;
		case 0x03:
			return MyContants.WM_UP;
		case 0x04:
			return MyContants.WM_UP_DOWN;
		}
		return 0;
	}
	
	/**
	 * @param pData
	 * @param size
	 */
	String versionString = "";
	private void ReadVersionInfo(byte[] pData, int size) {
		  byte[] data  = new byte[size];
			for(int i = 0;i < size - 2;i++) {
				data[i] = pData[i+2];
			}
			String isoString = "";
			try {
				isoString = new String(data,"ISO-8859-1");
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
			if(mCanbusData.getRemindMile() != 0) {
			    mCanbusData.CanVersion = isoString + "     "+getStr(R.string.changan_remain_oil) + mCanbusData.getRemindMile()+"KM";
			    Log.d(TAG, "ReadVersionInfo mCanbusData.CanVersion=="+mCanbusData.CanVersion);
			} else
			 mCanbusData.CanVersion = isoString;
			 mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		     NotifyUI(mCanbusData, pData[1]);
		     versionString = isoString;
		     Log.d(TAG, "ReadVersionInfo isoString=="+isoString);
	} 
	
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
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
	public int[][] getMainMenuItemData() {
		return  Menu;
	}
	
	 
	public void handleSWCPress(byte[] pData) { 
	if(mCurrentSWCKeyCode != 0 ||mbSWCLongPress==true){
		return;
	}
	mbSWCLongPress = false;
	mSWCKeyIntervalTime = System.currentTimeMillis();
	mHandler.removeMessages(SWC_LONG_PRESS);
        switch (pData[2]) {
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
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE; 
                break;
            case 0x07:  
            	if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
   		 			BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)  {
       	 			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
       	 		}else {
       	 			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
       	 		}
            	break;
            case 0x08:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
            	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);	//非常重要，否则后面不响应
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
    	if(mCurrentSWCKeyCode == 0 ||this.press_type!=release_type){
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
		press_type=-1;
		release_type=-1;
    
	}

	///////////////////////长按处理///////////////
	public void handleSWCLongPress() {
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mbSWCLongPress = true;
		switch (mCurrentSWCKeyCode) {
		case OpandoraKeyIndex.KEY_VOL_ADD:
			PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
			break;
		case OpandoraKeyIndex.KEY_VOL_DEC:
			PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			break;
		case OpandoraKeyIndex.KEY_SEEK_UP:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_SEEK_DOWN:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_SEEK_STEP_UP:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_SEEK_STEP_DOWN:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_POWER:// Power键
			PerformSWCKey(OpandoraKeyIndex.KEY_POWER,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_CALL_ON:// 长按为挂电话
			PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
			break;
		case OpandoraKeyIndex.KEY_CALL_OFF:// 长按为右视频开关，待处理hand up
			ReadRightVideo();	//记得设置长按呀！！！！！
			break;
		case OpandoraKeyIndex.KEY_MODE:// 
			PerformSWCKey(OpandoraKeyIndex.KEY_MENU,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		default:
			break;
		}
	} 
	
//	mCanbusData.getCamDirection() ; //low，获取轨迹
	
	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	class ChangAnRadarOnClick implements RadarOnClick{
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
			case R.id.camera_change:
			 
				{
				 byte [] cmdChange =new byte[4];
				 cmdChange[0]=(byte) 0x85;
				 cmdChange[1]=0x02;
				 cmdChange[2]=0x01;
				 cmdChange[3]=0x00;
				 if(mRadarVedioView.getLayout()!=null)  { 
					 if(mCanbusData.getCamDirection()==2) {
						 imgv.setImageResource(R.drawable.cam_horiz);
						 mCanbusData.setCamDirection(0);
						 cmdChange[2]=0x02;
					 }else if(mCanbusData.getCamDirection()==0) {
						 imgv.setImageResource(R.drawable.cam_vertical);
						 mCanbusData.setCamDirection(1);
						  cmdChange[2]=0x01;
					 }else if(mCanbusData.getCamDirection()==1) {
						 imgv.setImageResource(R.drawable.cam_no_line);
						 mCanbusData.setCamDirection(2);
						 CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
						 cmdChange[2]=0x03;
					 }
				 }
				 sendCmdToCan(cmdChange, cmdChange.length);
				 cmdChange=null;
				}
				break;
			case R.id.camera_close:
				Log.d(TAG, "RadarOnClick camera_close");
				   	handle360Video(false);
			
				break;
			case R.id.btn_hide_right_radar:
				Log.d(TAG, "RadarOnClick btn_hide_right_radar");
                mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                break;
            case R.id.btn_show_right_radar:
            	Log.d(TAG, "RadarOnClick btn_show_right_radar");
                mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                break;   
			default:
				break;
			}
			myHandler.removeMessages(DISMISS_ICON);
       		myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}
	
	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);

	}

	
	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
	}
		
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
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
		int level=0;
		int radarData = 0;
		radarData=data&0xff;
		if( radarData == 1 ){
			level = 1;
		} else if(radarData == 2 ){
			level = 3;
		} else if( radarData == 3){
			level = 7;
		} else{
			level = 8;
		}
		return level;
	}
	
	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().
				getResources().getString(str_id);
	}
	
	public IAir getAirBean() {
		if(air_obj==null) {
			air_obj=new AIR();
		}
		return air_obj;
	}
	
	public CanAirWindowDisp getAirWindow() {
		if(mAirView==null) {
		    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
	}
	
	public void sendStringCmd(String str) {
		byte [] cmdArr=null;
		cmdArr=ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr,cmdArr.length);
		cmdArr=null;
	}
	
	@Override
	public void callBackOnClick(View v) {
		super.callBackOnClick(v);
		
	}
	
	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		switch(v.getId()) {
			case R.id.air_set_air_off_on:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020101");
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020100");
				}
				break;
			case R.id.air_set_left_t_dec:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020201");
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020200");
				}
				break;			
			case R.id.air_set_left_t_add:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020301");
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020300");
				}
				break;
//			case R.id.air_set_right_t_dec:
//				if((event.getAction()==MotionEvent.ACTION_DOWN) {
//					sendStringCmd("e0020401");
//				}else if(event.getAction()==MotionEvent.ACTION_UP) {
//					sendStringCmd("e0020400");
//				}
//				break;			
//			case R.id.air_set_right_t_add:
//				if((event.getAction()==MotionEvent.ACTION_DOWN) {
//					sendStringCmd("e0020501");
//				}else if(event.getAction()==MotionEvent.ACTION_UP) {
//					sendStringCmd("e0020500");
//				}
//				break;	
//			case R.id.air_set_wind_palle:
//				if((event.getAction()==MotionEvent.ACTION_DOWN) {
//					sendStringCmd("e0020701");
//				}else if(event.getAction()==MotionEvent.ACTION_UP) {
//					sendStringCmd("e0020700");
//				}
//				break;
//			case R.id.air_set_wind_down:
//				if((event.getAction()==MotionEvent.ACTION_DOWN) {
//					sendStringCmd("e0020801");
//				}else if(event.getAction()==MotionEvent.ACTION_UP) {
//					sendStringCmd("e0020800");
//				}
//				break;	
			case R.id.air_set_fan_dec:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020901");
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020900");
				}
				break;
			case R.id.air_set_fan_add:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020A01");
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020A00");
				}
				break;	
			case R.id.air_set_fornt_heat:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0021301");
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
						sendStringCmd("e0021300");
				}
				break;
			case R.id.air_set_back_heat:
				Log.d(TAG, "air_set_back_heat on click!!");
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0021401");
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0021400");
				}
				break;					
			case R.id.air_set_auto:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0021501");
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0021500");
				}
				break;		
			case R.id.air_set_ac:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0021701");
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0021700");
				}
				break;
			case R.id.air_set_cycle_btn:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_CHANGAN_CX70) {
					if(event.getAction()==MotionEvent.ACTION_DOWN) {
						sendStringCmd("e0021901");	
					}else if(event.getAction()==MotionEvent.ACTION_UP) {
						sendStringCmd("e0021900");
					}
				} else {
					if(air_obj.getCycleMode() == 1) {	//内循环
						if(event.getAction()==MotionEvent.ACTION_DOWN) {
							sendStringCmd("e0022301");	
						}else if(event.getAction()==MotionEvent.ACTION_UP) {
							sendStringCmd("e0022300");
						}
					} else if(air_obj.getCycleMode() == 2) {	//外循环
						if(event.getAction()==MotionEvent.ACTION_DOWN) {
							sendStringCmd("e0022201");	
						}else if(event.getAction()==MotionEvent.ACTION_UP) {
							sendStringCmd("e0022200");
						}
					}
				}
				break;
			case R.id.air_set_wind_mode:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0022401");	
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0022400");
				}
				break;			
			
		}
		return super.callBackOnTouch(v, event);
	}
	
	private void dialog(int textId) {
		 AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
          
          builder.setPositiveButton(R.string.hw_gm_sure, new OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which) {
					dialog.dismiss();
				}
			});
          builder.setTitle(textId);
          builder.show();
	}
	
	private static final  int DIALOG_SHOW=1;
	private static final int DISMISS_ICON=2;
	Handler myHandler =new Handler()
	{
		public void handleMessage(Message msg) {
			
			switch(msg.what)
			{
			case DIALOG_SHOW:
				dialog(msg.arg1);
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
			}
		};
	};
	
	/**
	 * @param pData
	 * @param size
	 */
	 float barTemp;
	 int tempTemp;
	private void ReadTpmsInfo(byte[] pData, int size) {
		//左前胎压处理
		tpmsList.clear();
		Log.i(TAG, "ReadTpmsInfo pData[3]=="+pData[3]);
		Log.i(TAG, "ReadTpmsInfo pData[5]=="+pData[5]);
		Log.i(TAG, "ReadTpmsInfo pData[7]=="+pData[7]);
		Log.i(TAG, "ReadTpmsInfo pData[9]=="+pData[9]);
		
		//String pressMsg = "";
		front_left_tpms.setPressureStr(dealTheBar(pData[3])+" bar");
		front_left_tpms.setTempStr(dealTheTemp(pData[4])+"℃");
		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		//front_left_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(front_left_tpms);
		
		//pressMsg = "";
		front_right_tpms.setPressureStr(dealTheBar(pData[5])+" bar");
		front_right_tpms.setTempStr(dealTheTemp(pData[6])+"℃");
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		//front_right_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(front_right_tpms);
		
		//pressMsg = "";
		rear_left_tpms.setPressureStr(dealTheBar((pData[7]))+" bar");
		rear_left_tpms.setTempStr(dealTheTemp(pData[8])+"℃");
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		//rear_left_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(rear_left_tpms);
		
		//pressMsg = "";
		rear_right_tpms.setPressureStr(dealTheBar((pData[9]))+" bar");
		rear_right_tpms.setTempStr(dealTheTemp(pData[10])+"℃");
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		//rear_right_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(rear_right_tpms);
		
		
		//pressMsg = "";
		bk_tpms.setPressureStr("_._");
		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
		//bk_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(bk_tpms);
		
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}
	
	private int dealTheBar(byte pData) {
		int last = -1;
		if((pData&0x3f)>0x00 && (pData&0x3f)<0x3f) {
			last = pData&0x3f;
		}
		return last;
	}
	
	private float dealTheTemp(byte pData) {
		return  Util.floatCutOne(Util.get1byteToShort(pData)-40);
	}
	
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadTpmsWarnInfo(byte[] pData, int size) {
		if(tpmsList.size()<5) return;
		 try {
			 dealTpmsWarn(pData[3],MyContants.TYRE_FRONT_LEFT);	//2
			 dealTpmsWarn(pData[5],MyContants.TYRE_FRONT_RIGHT);
			 dealTpmsWarn(pData[7],MyContants.TYRE_REAR_LEFT);
			 dealTpmsWarn(pData[9],MyContants.TYRE_REAR_RIGHT);	//5
		} catch (Exception e) {
			Log.i(TAG, "ReadTpmsWarnInfo tpms err "+e.getMessage());
		}
	}
	
	private void dealTpmsWarn(byte warn,int index) {
		String msg="";
		 if(Util.getData(warn,7,7)==0x01)  {	
			 msg=msg+getStr(R.string.hw_tire_bar_high)+'\n';
		 }
		 if(Util.getData(warn,6,6)==0x01)  {
			 msg=msg+getStr(R.string.hw_tire_bar_low)+'\n';
 		 } 
//		 if(warn==0x00 || warn==0x3F)  {	//两端无效
//			 msg=msg+getStr(R.string.hw_tire_bar_err)+'\n';
//		 }
//		 if(Util.getData(warn, 3, 3)==0x01) {
//			 msg=msg+getStr(R.string.hw_tire_temp_err)+'\n';
//		 } 
		 tpmsList.get(index).setTyrePressMsg(msg);
		 mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		 NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}
	
	public ArrayList<ITpms> getTpms() {
			 return tpmsList;
	}
	
	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().			//保养信息，无回调，主动刷UI+向下发送命令
				equals(getStr(R.string.bnr_changan_maintain_infor))) {	
			 byte [] cmd_maintain = new byte[4];
			 cmd_maintain[0]=(byte) 0x85;
			 cmd_maintain[1]=0x02;
			 cmd_maintain[2]=(byte) mCanbusData.getCamDirection(); //平行模式等
			 cmd_maintain[3]=0x00;
			int mirror_state = item_rear_mirror.getItemIndex();
			if(which == 0) {
				cmd_maintain[3]=(byte) (0x00<<7|mirror_state<<6);
			}else {  
				cmd_maintain[3]=(byte) (0x01<<7|mirror_state<<6);
			}
			Log.d(TAG, "callBackSetClick bnr_changan_maintain_infor!!");
			sendCmdToCan(cmd_maintain, cmd_maintain.length);
			item_maintain_info.setItemIndex(which);		//没有回调接收，主动刷UI
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			
		}else if (iSettingItem.getItemTitle().
				equals(getStr(R.string.hw_chAn_rear_mirror))) {
			 byte [] cmd_miorr = new byte[4];
			 cmd_miorr[0]=(byte) 0x85;
			 cmd_miorr[1]=0x02;
			 cmd_miorr[2]=(byte) mCanbusData.getCamDirection(); //平行模式等
			 cmd_miorr[3]=0x00;
			int maintain_state = item_maintain_info.getItemIndex();
			if(which == 0) {
				cmd_miorr[3]=(byte) (maintain_state<<7|0x00<<6);
			}else {  
				cmd_miorr[3]=(byte) (maintain_state<<7|0x01<<6);
			}
			sendCmdToCan(cmd_miorr, cmd_miorr.length);
			Log.d(TAG, "callBackSetClick hw_chAn_rear_mirror!!");
//			item_maintain_info.setItemIndex(which);		//回调接收，被动刷UI
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.zotye_360))){
			item_right_vedio.setItemIndex(which);
			mSharedPreferencesUtil.put("BNR_CANGAN", which);
			mHaveRightVedio = which;
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
		
	}
	
	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		 if (imageID == R.drawable.can_setting){
				((CanActivity) canActivity).
				switchFragment(HW_SettingFragmet.class.getName());
	        }else if (imageID == R.drawable.can_air){
				((CanActivity) canActivity).
				switchFragment(Fragment_AirSetAll.class.getName());
	        } else if(imageID == R.drawable.can_tpms) {
				((CanActivity) canActivity)
				.switchFragment(TpmsFragment.class
						.getName());
	        } else if (imageID == R.drawable.can_panorama) {
	        	Log.d(TAG, "OnItemClickCanMenuFragment can_panorama");
				 byte [] cmdChange =new byte[4];
				 cmdChange[0]=(byte) 0x85;
				 cmdChange[1]=0x02;
				 cmdChange[2]=0x00; 
				 cmdChange[3]=0x00; 
				 sendCmdToCan(cmdChange, cmdChange.length);
//				 cmdChange[3]=0x01<<6; 
//				 CanApp.GetInstance().GetCanbusManager().sendCmd(cmdChange, cmdChange.length);
				 	handle360Video(true);
	             Log.d(TAG, "OnItemClickCanMenuFragment send msg to mcu ");
//	             CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);	//去掉轨迹线
	        }
	}
	 	/**
	 * 如果有差异，则需子类复写实现跳转
	 */
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetAll.class.getName());
		}
	}
}
