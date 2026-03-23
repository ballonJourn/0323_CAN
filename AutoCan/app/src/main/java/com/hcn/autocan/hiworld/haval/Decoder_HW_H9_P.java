/**
 * 
 */
package com.hcn.autocan.hiworld.haval;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList; 
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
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
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import com.hcn.util.Utility; 
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import com.hcn.common.*;
/**
 * @author lhr
 *2018-09-30
 */
public class Decoder_HW_H9_P extends CanDataBaseDecorder{

	private String TAG="Decoder_HW_H9_P";
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    private FrontRadarWindow mFrontRadarView = null;
	/**
	 * @param mContext
	 */
	 private  CanData_Haval mCanbusData;
		int [] AIR_INVISIBLE_ID= { 
				R.id.air_set_ac_max,
				R.id.air_set_ion,
				R.id.air_set_wind_up_down,
				R.id.air_set_wind_down,
				R.id.air_set_wind_up,
				R.id.air_set_wind_pall_down,
				R.id.air_set_wind_palle,
		};
		 
		int [] VISIBLE_ID= {
				R.id.air_set_rear,
				R.id.air_set_front,
				R.id.air_set_air_off_on,
				R.id.air_set_ac,
				R.id.air_set_auto,
				R.id.air_set_fornt_heat,
				R.id.air_set_back_heat,
				R.id.air_set_cycle_btn,
				R.id.air_set_left_heat,
				R.id.air_set_right_heat,
				R.id.air_set_air_off_on_rear,
				R.id.air_set_wind_mode,
				R.id.air_set_dual,
				R.id.air_set_auto_rear,
				R.id.air_set_wind_mode_rear,
				R.id.air_set_left_massage,
				R.id.air_set_right_massage,
				R.id.air_set_left_waist,
				R.id.air_set_right_waist,
				R.id.air_set_left_chair_wind,
				R.id.air_set_right_chair_wind,
		};
		
		int[] INVISIBLE_ID_REAR = {
		        R.id.air_set_dual_rear,
		        R.id.air_set_ac_rear,
		        R.id.air_set_fornt_heat_rear,
		        R.id.air_set_back_heat_rear,
		        R.id.air_set_wind_up_rear,
		        R.id.air_set_wind_up_down_rear,
			};
		int[] VISIBLE_ID_REAR = {
				
			};
		Button btn_temp1,btn_temp2,btn_temp3,btn_temp4;  
		private UIEQDataInfo mEqDataInfo = null;
		private RadarOnClick mRadarOnClick = null;
		ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>(); 
		
		int[][] Menu_H9 = { 
				{ R.drawable.can_air, R.string. main_carAir }, 
				{ R.drawable.can_setting, R.string.main_canset },
				{ R.drawable.can_eq, R.string.main_careq },
				{ R.drawable.can_info, R.string. main_carinfo }, 
				}; 
		
		int[][] Menu_H9_360 = {
				{ R.drawable.can_air, R.string. main_carAir },
				{ R.drawable.can_setting, R.string.main_canset },
				{ R.drawable.can_eq, R.string.main_careq },
				{ R.drawable.can_info, R.string. main_carinfo },
				{ R.drawable.can_panorama, R.string.panoram },
				};
	int[][] Menu_H8 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_info, R.string. main_carinfo },
			{ R.drawable.can_panorama, R.string.panoram },
		};
		
		public int[][] getMainMenuItemData() {  
			if(AutoCanBusType.eCBT_HW_HAVAL_H9_360_P == CanApp.getCanBusType()){
				return Menu_H9_360;
			}
			if(AutoCanBusType.eCBT_HW_HAVAL_H8 == CanApp.getCanBusType()){
				return Menu_H8;
			}
			return Menu_H9;
		}
		
	public Decoder_HW_H9_P(Context mContext) {
		super(mContext);
		air_obj=new AIR();
		air_obj_rear = new AIR();
 	    air_obj.setInvisibleID(AIR_INVISIBLE_ID); 
 	    air_obj.setVisibleID(VISIBLE_ID);
 	   air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
	    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
	    mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj_rear);
	    mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        
    	if (mCanbusData == null) {
			mCanbusData = new CanData_Haval();
		}
    	
    	// 带全景车型 支持雷达，默认隐藏雷达。
  	   if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H9_360_P
	   		|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H8) {
  		   mRadarVedioView.SetRadarDisplay(0, true);
  		   mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
 	        mRadarOnClick = new ChangAnRadarOnClick();
 			mRadarVedioView.setRadarOnClick(mRadarOnClick);  
     		
 			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
 	            @Override
 	            public void OnTouch(View v, MotionEvent  event) { 
 	            	switch(event.getAction())
 	            	{
 	            	case MotionEvent.ACTION_DOWN:
 	            		if(mCanbusData.getRightVideo()==1) 
 	            			return;
 	            		
 	            		layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
 	            		layout_360_ctrl.setVisibility(View.VISIBLE); 
 	            		
 	 					layout_360_ctrl=null; 
 	 					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
 	 					camera_close.setVisibility(View.VISIBLE );
 	 					camera_close=null;
 	 					
    			    	imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
    		        	imgv.setVisibility(View.GONE);
    		        	
    		        	  Button btn_temp;   
    	    	      	   btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
    	    	      		btn_temp.setVisibility(View.VISIBLE);
    	    	      		btn_temp.setText(R.string.raz_chAn_cam_front);
    	    	      	  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(150,60); 
    	    	      	  if(Utility.getSystemProperty("persist.sys.hcnport", "0").equals("1")) {
    	    	      		  Log.d(TAG, "layout_360_ctrl!!");
    	    	      		 lp.topMargin=1;
    	    	      	  }else {
    	    	 		    lp.topMargin=30;
    	    	      	  }
    	    	 		       btn_temp.setLayoutParams(lp);
    	    	      	
    	    	 		 btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
    	    	 		btn_temp.setVisibility(View.VISIBLE );
    		      		btn_temp.setText(R.string.raz_chAn_cam_rear);
    	    	 	    	   
    	    	 	     btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
    	    	 	    btn_temp.setVisibility(View.VISIBLE );
    		      		btn_temp.setText(R.string.raz_chAn_cam_left);
    	    	 		      	 
    	    	      	 btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
    	    	      	btn_temp.setVisibility(View.VISIBLE );
    	    	      	btn_temp.setText(R.string.raz_chAn_cam_right);
    	    	      	
   	    	      	 btn_temp1=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_state);
   	    	      	btn_temp1.setVisibility(View.VISIBLE );
   	    	      	btn_temp1.setText(R.string.hw_haval_line_change);
  	    	      	 btn_temp2=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
  	    	      	btn_temp2.setVisibility(View.VISIBLE );
  	    	      	btn_temp2.setText(R.string.hw_haval_line);
 	    	      	 btn_temp3=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
 	    	      	btn_temp3.setVisibility(View.VISIBLE );
 	    	      	btn_temp3.setText(R.string.hw_haval_car_line);
 	    	      	 btn_temp4=( Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
 	    	      	btn_temp4.setVisibility(View.VISIBLE );
 	    	      	btn_temp4.setText(R.string.hw_haval_stop_line);
 	 				 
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
 	    } 
  	   else 
  	   {
  			mRadarVedioView.SetRadarDisplay(0, true);
  	    	mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
  	   }
  	 mCanbusData.RefreshType = CanBaseData.CanUINoneType;
  	 InitSetting();

 	if (mEqDataInfo == null) {
         mEqDataInfo = new UIEQDataInfo();
         mEqDataInfo.m_bMaxCurrVol = 39;
         mEqDataInfo.m_bMaxBalance = 0x15;
         mEqDataInfo.m_bMaxTre = 0x14;
         mEqDataInfo.m_bMaxBass = 0x14;
         mEqDataInfo.m_bMaxMid = 0x14;

         mEqDataInfo.m_bHaveMute = false;
         mEqDataInfo.m_bHaveReset=false;
         mEqDataInfo.m_bHaveBoom=false;
         
         mEqDataInfo.m_bHaveSpeedOfLinkage = true;
         mEqDataInfo.m_bHaveSurroundSound = true;
         mEqDataInfo.title_sourround=getStr(R.string.RH_surround_sound);
         mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanData_Haval();
		}
		return mCanbusData;
	}

	 private byte [] carinfoArr=null;
	 private byte [] airArr=null;
	 private byte[] radar_arr = null;
	 private byte[] setting_air = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch(pData[1]) {
		case 0x11:
			if(!Util.checkDiff(pData,carinfoArr,pData[0],2)) {
				return false;
			}
			ReadCarInfo(pData,size);	//转角有问题
			carinfoArr=pData;
			break;
		case 0x12:
			ReadDoorInfo(pData, size);
			break;
		case 0x31: 
			if(!Util.checkDiff(pData,airArr,pData[0],2)) 	{ 
				return false;
			}
			ReadAirInfo(pData, size);
			airArr=pData; 
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x32:	//有改动,OK
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H8){
				readCarInfo(pData);
			}else {
				ReadCarMsg(pData, size);
			}
			break;
		case 0x41:
			if (!checkDiff(pData, radar_arr)) {
				return false;
			}
			radar_arr = pData;
			ReadRadarInfo(pData, size);
			break;
		case (byte) 0xA6:
//			ReadEQValueInfo(pData, size);
			ReadEqInfo(pData, size);
			break;
		case 0x62:
			if (!checkDiff(pData, setting_air)) {//OK
				return false;
			}
			setting_air = pData;
			ReadSettingInfo(pData, size);
			break;	
		case (byte) 0xF0:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case (byte) 0xE8:
			if(AutoCanBusType.eCBT_HW_HAVAL_H9_360_P==CanApp.getCanBusType()
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H8) {
				Read360Info(pData, size);
			}
			break;
		}
		
		return false;
	}
	
	/**
	 * 
	 * @param real
	 * @param temp
	 * @return 不一致返回true。 一致 返回false。
	 */
	public boolean checkDiff(byte[] real, byte[] temp) {
		if (real == null || temp == null)
			return true;
		try {
			// 第三个数据开始才是真实数据内容。
			for (int i = 2; i < real[0] + 2; i++) {
				if (real[i] != temp[i]) { 
					return true;
				}
			}
		} catch (Exception e) {
			Log.i(TAG, "check diff err");
			return true;
		}
		return false;
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadCarMsg(byte[] pData, int size) {
		mCanbusData.setSlopDerection(Util.getData(pData[12], 7, 7)); 
		mCanbusData.setSlop(Util.getData(pData[12],0, 6));
		mCanbusData.setAngleDerection(Util.getData(pData[13],7, 7));
		mCanbusData.setAngle(Util.getData(pData[13],0, 6));
		float front=Util.floatCutOne(Util.get1byteToShort(pData[15]));
		mCanbusData.setFrontPerc(front);
		
		float rotation=Util.floatCutOne(Util.get2byteToInt(pData[4], pData[5]));
		mCanbusData.setRotation(rotation);
		
		float speed=Util.floatCutOne(Util.get2byteToInt(pData[6], pData[7]));
		mCanbusData.setSpeed(speed);
		
		float liquid_temp=Util.floatCutOne(Util.get1byteToShort(pData[11])-40);
		mCanbusData.setLiquid_temp(liquid_temp);
		
		float gear_temp=Util.floatCutOne(Util.get1byteToShort(pData[14]));
		mCanbusData.setGear_temp(gear_temp);
		 
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		  NotifyUI(mCanbusData, pData[1]);
	}
	
	private void ReadEQValueInfo(byte[] pData, int size) {	//未调
		if (mCanbusData.m_bFad != pData[4]) {
			mCanbusData.m_bFad = pData[4];
		}
		if (mCanbusData.m_bBal != pData[3]) {
			mCanbusData.m_bBal = pData[3];
		}
		if (mCanbusData.m_bBass != pData[5]) {
			mCanbusData.m_bBass = pData[5];
		}
		if (mCanbusData.m_bTre != pData[7]) {
			mCanbusData.m_bTre = pData[7];
		}
		if (mCanbusData.m_bMid != pData[6]) {
			mCanbusData.m_bMid = pData[6];
		}
		if (mCanbusData.m_bAsl != (byte) Util.getData(pData[8], 1, 1)) {
			mCanbusData.m_bAsl = (byte) Util.getData(pData[8], 1, 1);
		}
		if (mCanbusData.m_bCurrVol != pData[2]) {
			mCanbusData.m_bCurrVol = pData[2];
		}
		Log.d(TAG,"ReadEQValueInfo 2,6=" +pData[2] + ">>>>" + pData[6]);
		Log.d(TAG,"ReadEQValueInfo mCanbusData.m_bBass=" +mCanbusData.m_bBass+ ">>>>"
		+ "mCanbusData.m_bTre="+mCanbusData.m_bTre+"mCanbusData.m_bMid="+mCanbusData.m_bMid);
//		if (mCanbusData.m_bSoundSwitch != (byte) Util.getData(pData[8], 0, 1)) {
//			mCanbusData.m_bSoundSwitch = (byte) Util.getData(pData[8], 0, 1);
//		}
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
//		NotifyUI(mCanbusData, pData[1]);
	}
	
	
	 //当前语言选择状态
//	ISettingItem item_light_delay =new SettingItem();
//	ISettingItem item_follow_gohome =new SettingItem();
//	ISettingItem item_save_elct =new SettingItem();
//	ISettingItem item_run_light =new SettingItem();
//	ISettingItem item_afs =new SettingItem();
//	ISettingItem item_stop_car =new SettingItem();
//	ISettingItem item_prev =new SettingItem();
//	ISettingItem item_rear_mirror =new SettingItem();
//	ISettingItem item_door_and_lock =new SettingItem();
//	ISettingItem item_chair =new SettingItem();
//	ISettingItem item_ecle_foot =new SettingItem();
	
	ISettingItem item_light_delay_time =new SettingItem();
	ISettingItem item_follow_delay =new SettingItem();
	ISettingItem item_save_elec =new SettingItem();
	ISettingItem item_run_light2 =new SettingItem();
	ISettingItem item_afs2 =new SettingItem();
	
	ISettingItem item_stop_car2 =new SettingItem();
	ISettingItem item_prev2 =new SettingItem();
	ISettingItem item_rear_mirror2 =new SettingItem();
	ISettingItem item_door_and_lock2 =new SettingItem();
	ISettingItem item_chair2 =new SettingItem();
	
	ISettingItem item_elec1 =new SettingItem();
	ISettingItem item_elec2 =new SettingItem();
	ISettingItem item_elec3 =new SettingItem();
	ISettingItem item_elec4 =new SettingItem();
	
	ArrayList<ISettingItem> settingList_1=new ArrayList<ISettingItem>();
	IMenuItem menuSetting_1 =new MenuItem();
	ArrayList<ISettingItem> settingList_2 = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_2 =new MenuItem();
	ArrayList<ISettingItem> settingList_3 = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_3 = new MenuItem();
	ArrayList<ISettingItem> settingList_4 = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_4 = new MenuItem();
	
	ISettingItem item_language =new SettingItem();
	ArrayList<ISettingItem> settingList_lang = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_lang = new MenuItem();
	String language[][] = {
			{getStr(R.string.raise_hd_eng), getStr(R.string.raise_hd_ch)},
			{ "029A0101","029A0102"} };
	
	String light_delay_time[][]= {
			{ getStr(R.string.hw_haval_light_time_3), getStr(R.string.hw_haval_light_time_10)
				,getStr(R.string.hw_haval_light_time_20),getStr(R.string.hw_haval_light_time_30)},
			{"046F1000FFFF","046F1001FFFF","046F1002FFFF","046F1003FFFF"} };
	
	String follow_delay[][]=
		{{getStr(R.string.hw_haval_light_time_30),getStr(R.string.hw_haval_follow_gome_1),
			getStr(R.string.hw_haval_follow_2),getStr(R.string.hw_haval_follow3) }
		 ,{"046F1100FFFF","046F1101FFFF","046F1102FFFF","046F1103FFFF"}};
	
	String save_elec[][]=
		{{getStr(R.string.hw_haval_10),getStr(R.string.hw_haval_20),
			getStr(R.string.hw_haval_30) }
		 ,{"046F1200FFFF","046F1201FFFF","046F1202FFFF"}};
	
	String run_light2[][]=
		{{getStr(R.string.hw_haval_ou),getStr(R.string.hw_haval_als_rar)}
		 ,{"046F1300FFFF","046F1301FFFF"}};
	
	String afs2[][]=
		{{getStr(R.string.hw_haval_mormal_mode),getStr(R.string.hw_haval_temp_mode)}
		 ,{"046F1400FFFF","046F1401FFFF"}};
	
	String stop_car2[][]=
		{{getStr(R.string.hw_haval_auto),getStr(R.string.hw_haval_manual)}
		 ,{"046F1500FFFF","046F1501FFFF"}};
		
	String prev2[][]=
		{{getStr(R.string.raise_hd_off),getStr(R.string.hw_haval_10),
			getStr(R.string.hw_haval_20),getStr(R.string.hw_haval_30)}
		 ,{"046F1600FFFF","046F1601FFFF","046F1602FFFF","046F1603FFFF"}};
	
	String rear_mirror2[][]=
		{{getStr(R.string.hw_haval_rear_miroor_auto),getStr(R.string.hw_haval_rear_miroor_manual)}
		 ,{"046F1700FFFF","046F1701FFFF"}};
	
	String door_and_lock2[][]=
		{{getStr(R.string.hw_haval_four_door),getStr(R.string.hw_haval_diver_door)}
		 ,{"046F1800FFFF","046F1801FFFF"}};
	
	String chair2[][]=
		{{getStr(R.string.str_log_close),getStr(R.string.str_log_open)}
		 ,{"046F1900FFFF","046F1901FFFF"}};
	String elec1[][]=
		{{getStr(R.string.str_log_close),getStr(R.string.str_log_open)}
		 ,{"046F1A00FFFF","046F1A01FFFF"}};
	String elec2[][]=
		{{getStr(R.string.str_log_close),getStr(R.string.str_log_open)}
		 ,{"046F1B00FFFF","046F1B01FFFF"}};
	String elec3[][]=
		{{getStr(R.string.str_log_close),getStr(R.string.str_log_open)}
		 ,{"046F1C00FFFF","046F1C01FFFF"}};
	
	
	private void ReadSettingInfo(byte[] pData, int size) {
		if (Util.getData(pData[2], 7, 7) == 1) {
			item_light_delay_time.setVisible(true);
		} else {
			item_light_delay_time.setVisible(false);
		}
		if (Util.getData(pData[2], 6, 6) == 1) {
			item_follow_delay.setVisible(true);
		} else {
			item_follow_delay.setVisible(false);
		}
		if (Util.getData(pData[2], 5, 5) == 1) {
			item_save_elec.setVisible(true);
		} else {
			item_save_elec.setVisible(false);
		}
		if (Util.getData(pData[2], 4, 4) == 1) {
			item_run_light2.setVisible(true);
		} else {
			item_run_light2.setVisible(false);
		}
		if (Util.getData(pData[2], 3, 3) == 1) {
			item_afs2.setVisible(true);
		} else {
			item_afs2.setVisible(false);
		}

		if (Util.getData(pData[3], 7, 7) == 1) {
			item_stop_car2.setVisible(true);
		} else {
			item_stop_car2.setVisible(false);
		}
		if (Util.getData(pData[3], 6, 6) == 1) {
			item_prev2.setVisible(true);
		} else {
			item_prev2.setVisible(false);
		}
		if (Util.getData(pData[3], 5, 5) == 1) {
			item_rear_mirror2.setVisible(true);
		} else {
			item_rear_mirror2.setVisible(false);
		}
		if (Util.getData(pData[3], 4, 4) == 1) {
			item_door_and_lock2.setVisible(true);
		} else {
			item_door_and_lock2.setVisible(false);
		}
		if (Util.getData(pData[3], 3, 3) == 1) {
			item_chair2.setVisible(true);
		} else {
			item_chair2.setVisible(false);
		}
		if (Util.getData(pData[3], 2, 2) == 1) {
			item_elec1.setVisible(true);
		} else {
			item_elec1.setVisible(false);
		}
		
		if ((Util.getData(pData[3], 2, 2) == 1)&&(Util.getData(pData[8], 7, 7) == 1)) {
//			item_elec2.setVisible(true);
//			item_elec3.setVisible(true);
			item_elec2.setItemIndex(Util.getData(pData[8],6));
			item_elec3.setItemIndex(Util.getData(pData[8],5));
		} else {
//			item_elec2.setVisible(false);
//			item_elec3.setVisible(false);
		}

		item_light_delay_time.setItemIndex(Util.getData(pData[6], 6, 7));
		item_follow_delay.setItemIndex(Util.getData(pData[6], 4, 5));
		item_save_elec.setItemIndex(Util.getData(pData[6], 2, 3));
		item_run_light2.setItemIndex(Util.getData(pData[6], 1, 1));
		item_afs2.setItemIndex(Util.getData(pData[6], 0, 0));
		item_stop_car2.setItemIndex(Util.getData(pData[7], 7, 7));
		item_prev2.setItemIndex(Util.getData(pData[7], 5, 6));
		item_rear_mirror2.setItemIndex(Util.getData(pData[7], 4, 4));
		item_door_and_lock2.setItemIndex(Util.getData(pData[7], 3, 3));
		item_chair2.setItemIndex(Util.getData(pData[7], 2, 2));
		
		item_elec1.setItemIndex(Util.getData(pData[8],7,7));


		//空调信息更新
		air_obj.leftChairWind(Util.getData(pData[4],6,7));
		air_obj.leftWaist(Util.getData(pData[4],1,3));
		air_obj.leftMassage(Util.getData(pData[4],4,5));
		air_obj.rightChairWind(Util.getData(pData[5],6,7));
		air_obj.rightWaist(Util.getData(pData[5],1,3));
		air_obj.rightMassage(Util.getData(pData[5],4,5));

		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
//		item_elec2.setItemIndex(Util.getData(pData[8],6,6));
//		item_elec3.setItemIndex(Util.getData(pData[8],5,5));
		

		InitSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}
	
	public void InitSetting() {
		item_language.setItemTitle(getStr(R.string.raise_hd_launguage_mode));
		item_language.setItemDialogStr(language);
		settingList_lang.clear();
		settingList_lang = addToSettingItem(settingList_lang, item_language);
		menuSetting_lang.setMenuTitle(getStr(R.string.djgm_Language));
		menuSetting_lang.setSettingItem(settingList_lang);
		allMenu = addToMenu(allMenu, menuSetting_lang);
		
		item_light_delay_time.setItemTitle(getStr(R.string.hw_haval_light_time));
		item_light_delay_time.setItemDialogStr(light_delay_time);
		item_follow_delay.setItemTitle(getStr(R.string.hw_haval_follow_gome));
		item_follow_delay.setItemDialogStr(follow_delay);
		item_save_elec.setItemTitle(getStr(R.string.hw_haval_save_ele));
		item_save_elec.setItemDialogStr(save_elec);
		item_run_light2.setItemTitle(getStr(R.string.hw_haval_run_light));
		item_run_light2.setItemDialogStr(run_light2);
		item_afs2.setItemTitle(getStr(R.string.hw_haval_afs));
		item_afs2.setItemDialogStr(afs2);
		settingList_1.clear();
		settingList_1 = addToSettingItem(settingList_1, item_light_delay_time);
		settingList_1 = addToSettingItem(settingList_1, item_follow_delay);
		settingList_1 = addToSettingItem(settingList_1, item_save_elec);
		settingList_1 = addToSettingItem(settingList_1, item_run_light2);
		settingList_1 = addToSettingItem(settingList_1, item_afs2);
		menuSetting_1.setMenuTitle(getStr(R.string.hw_haval_light_set));
		menuSetting_1.setSettingItem(settingList_1);
		allMenu = addToMenu(allMenu, menuSetting_1);

		item_stop_car2.setItemTitle(getStr(R.string.hw_haval_stop_car));
		item_stop_car2.setItemDialogStr(stop_car2);
		item_prev2.setItemTitle(getStr(R.string.hw_haval_prev));
		item_prev2.setItemDialogStr(prev2);
		item_rear_mirror2.setItemTitle(getStr(R.string.hw_haval_rear_miroor));
		item_rear_mirror2.setItemDialogStr(rear_mirror2);
		item_door_and_lock2.setItemTitle(getStr(R.string.hw_haval_door_set));
		item_door_and_lock2.setItemDialogStr(door_and_lock2);
		item_chair2.setItemTitle(getStr(R.string.hw_haval_chair_set));
		item_chair2.setItemDialogStr(chair2);
		settingList_2.clear();
		settingList_2 = addToSettingItem(settingList_2, item_stop_car2);
		settingList_2 = addToSettingItem(settingList_2, item_prev2);
		settingList_2 = addToSettingItem(settingList_2, item_rear_mirror2);
		settingList_2 = addToSettingItem(settingList_2, item_door_and_lock2);
		settingList_2 = addToSettingItem(settingList_2, item_chair2);
		menuSetting_2.setMenuTitle(getStr(R.string.hw_haval_cmfort_set));
		menuSetting_2.setSettingItem(settingList_2);
		allMenu = addToMenu(allMenu, menuSetting_2);
		
		item_elec1.setItemTitle(getStr(R.string.hw_haval_rear_elec_sys));
		item_elec1.setItemDialogStr(elec1);
		item_elec2.setItemTitle(getStr(R.string.hw_haval_car_top));
		item_elec2.setItemDialogStr(elec2);
		item_elec3.setItemTitle(getStr(R.string.hw_haval_all_floor));
		item_elec3.setItemDialogStr(elec3);
		settingList_3.clear();
		settingList_3 = addToSettingItem(settingList_3, item_elec1);
		settingList_3 = addToSettingItem(settingList_3, item_elec2);
		settingList_3 = addToSettingItem(settingList_3, item_elec3);
		menuSetting_3.setMenuTitle(getStr(R.string.hw_haval_rear_elec_set));
		menuSetting_3.setSettingItem(settingList_3);
		allMenu = addToMenu(allMenu, menuSetting_3);
	}
	
	
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}


	/**
	 * @param pData
	 * @param size
	 */
	int right_video_save=0;
	private void Read360Info(byte[] pData, int size) {
		// TODO Auto-generated method stub 
//		mCanbusData.setSet_360(pData[3]); 
//		
//		if(right_video_save!=pData[2])
//		{
//		ReadRightVideo(pData, size); 
//		}
//		right_video_save=pData[2];
		if((pData[4]==1)||(pData[5]==1)||(pData[6]==1)||(pData[7]==1)||(pData[4]==8)) {
			handle360Video(true);
		}else {
			 	handle360Video(false);
		}
	}

	//车门数据有变化才刷新
		int old_door_data;
		private void ReadDoorInfo(byte[] pData, int size)
		{
			//mDoorView.mFront=Util.getData(pData[4],2,2);
			mDoorView.mFrontLeft=Util.getData(pData[4],7,7);
			mDoorView.mFrontRight=Util.getData(pData[4],6,6);
			mDoorView.mRear=Util.getData(pData[4],3,3);
			mDoorView.mRearLeft=Util.getData(pData[4],5,5);
			mDoorView.mRearRight=Util.getData(pData[4],4,4);
			
			int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
					+ mDoorView.mFrontLeft + mDoorView.mFrontRight
					+ mDoorView.mRearLeft + mDoorView.mRearRight;
			if (nIsHasOneOpen == 0 ) {
				mDoorView.HideMsg();
			} else { 
						if(old_door_data!=Util.getData(pData[4], 3, 7))
						mDoorView.RefreshWithoutTimeout();
			}
			old_door_data=Util.getData(pData[4], 3, 7);
		}
		
	private void ReadCarInfo(byte[] pData, int size) {
		release_type=1;
		if((pData[5] & 0xff) == 1){
			press_type=1;
			handleSWCPress(pData[4] & 0xFF);
		}else{
			handleSWCRelease(mCurrentSWCKeyCode);
		}
		readAngleInfo(pData[8],pData[9]);
	}
	
	private void ReadRadarInfo(byte[] pData, int size) {
		mRadarVedioView.mRearLeft = getRadarLevel4Four(pData[2]);
		mRadarVedioView.mRearMidLeft = getRadarLevelTen(pData[3]);
		mRadarVedioView.mRearMidRight = getRadarLevelTen(pData[4]);
		mRadarVedioView.mRearRight = getRadarLevel4Four(pData[5]);
		mFrontRadarView.mRearLeft = getRadarLevel4Four(pData[2]);
		mFrontRadarView.mRearMidLeft = getRadarLevelTen(pData[3]);
		mFrontRadarView.mRearMidRight = getRadarLevelTen(pData[4]);
		mFrontRadarView.mRearRight = getRadarLevel4Four(pData[5]);

		mRadarVedioView.mFrontLeft = getRadarLevel4Four(pData[6]);
		mRadarVedioView.mFrontMidLeft = getRadarLevel7Four(pData[7]);
		mRadarVedioView.mFrontMidRight = getRadarLevel7Four(pData[8]);
		mRadarVedioView.mFrontRight = getRadarLevel4Four(pData[9]);
		mFrontRadarView.mFrontLeft = getRadarLevel4Four(pData[6]);
		mFrontRadarView.mFrontMidLeft = getRadarLevel7Four(pData[7]);
		mFrontRadarView.mFrontMidRight = getRadarLevel7Four(pData[8]);
		mFrontRadarView.mFrontRight = getRadarLevel4Four(pData[9]);

		if(pData[12]==1) {
			mCanbusData.setShow_radar(1);
		}else if(pData[12]==0) {
			mCanbusData.setShow_radar(0);
		}
		radar_Handler.sendEmptyMessage(SHOW_RADAR);
		
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}
	}
	
	//1:  紅2 黃3 。藍2。	10
			//2:  紅2 黃3 。藍1。89
			//3  :紅2 黃3 。 67
			//4:  紅2 黃2 。 5
			//5:  紅2  黃1 。34
			//6:  紅2  2
			//7:  紅1  1
			//8:  無
			private int getRadarLevelTen(int data){
				int radarData = 0;
				radarData=data&0xff;
				int level=8;
			    if(radarData==0xFF)  {
			    	level=8;
			    }else if(radarData==1) {
			    	level=7;
			    }else if(radarData==2) {
			    	level=6;
			    }else if((radarData==3)||(radarData==4)) {
			    	level=5;
			    }else if(radarData==5) {
			    	level=4;
			    }else if((radarData==6)||(radarData==7)) {
			    	level=3;
			    }else if((radarData==8)||(radarData==9)) {
			    	level=2;
			    }else if(radarData==10) {
			    	level=1;
			    }
			    Log.i(TAG, "level "+level);
				return level;
			}
			
			
			private int getRadarLevel4Four(int data){
				int radarData = 0;
				radarData=data&0xff;
				int level=8;
			    if(radarData==0xFF) {
			    	level=8;
			    }else if(radarData==1) {
			    	level= 7;
			    }else if(radarData==2) {
			    	level= 5;
			    }else if(radarData==3)  {
			    	level= 3;
			    }else if(radarData==4)  {
			    	level= 1;
			    }
			    Log.i(TAG, "level "+level);
				return level;
			}
		
			private int getRadarLevel7Four(int data){
				int radarData = 0;
				radarData=data&0xff;
				int level=8;
			    if(radarData==0xFF) {
			    	level=8;
			    }else {
			    	level = 8-radarData;
			    } 
				return level;
			}

	/**
	 * @param pData
	 * @param size
	 */ 
	int  old_outdoor_data=0;
	int old_rear_auto = 0;
	int old_rear_data = 0;
	int temp_unit=1;
	private void ReadAirInfo(byte[] pData, int size) { 
		air_obj.airPower(Util.getData(pData[2],6,6)); 
		air_obj_rear.autoMode(Util.getData(pData[2],5,5));
		air_obj_rear.airPower(Util.getData(pData[2],4,4));
		air_obj.autoMode(Util.getData(pData[2],3,3));
		air_obj.AC(Util.getData(pData[3],6,6)); 
		  if(Util.getData(pData[3],4,4)==0)  {
			  air_obj.cycleMode(2); 
		  }else if(Util.getData(pData[3],4,4)==1) {
			  air_obj.cycleMode(1); //内 
		  } 
		air_obj.dual(Util.getData(pData[3], 2, 2));
		air_obj.rearDisFog(Util.getData(pData[4],5,5));   
		air_obj.frontDisFog(Util.getData(pData[4],4,4));
		air_obj.leftChairHeat(Util.getData(pData[4],2,3));
		air_obj.rightChairHeat(Util.getData(pData[4],0,1));
		air_obj.windMode(dealWindMode(pData[6]));
		air_obj.windLevelMax(7);
		air_obj.windLevel(pData[7] ); 
		
		 if((pData[8]&0xFF) == 0xFE){
			 air_obj.setLeftTemp( "LOW"); 
	        }else if((pData[8]&0xFF) == 0xFF){
	        	 air_obj.setLeftTemp( "HI"); 
	        }else{  
	        	float temp=  (float) (Util.get1byteToShort(pData[8])*0.5f);
	        		 air_obj.setLeftTemp( ""+temp+"℃");  
	        }
		 
	        if((pData[9]&0xFF) == 0xFE) {
	       	 air_obj.setRightTemp( "LOW"); 
	        }else if((pData[9]&0xFF) == 0xFF){
	       	 air_obj.setRightTemp( "HI"); 
	        }else{
	        	float   temp=  (float) (Util.get1byteToShort(pData[9])*0.5f);
	        	air_obj.setRightTemp( ""+temp+"℃");   
	        }
		
	        air_obj_rear.windMode(dealWindModeRear(pData[10]));
	        air_obj_rear.windLevelMax(5);
	        air_obj_rear.windLevel(pData[11]); 
			 if((pData[12]&0xFF) == 0xFE){
				 air_obj_rear.setLeftTemp( "LOW"); 
		        }else if((pData[12]&0xFF) == 0xFF){
		        	air_obj_rear.setLeftTemp( "HI"); 
		        }else{  
		        	float temp=  (float) (Util.get1byteToShort(pData[12])*0.5f);
		        	air_obj_rear.setLeftTemp( ""+temp+"℃");  
		        }
			 air_obj_rear.setRightTemp("REAR"); 
			 
			 int rearAuto = Util.getData(pData[2],5,5);
			 int rearAirData = Util.get3byteToInt(pData[10],pData[11],pData[12]);
			 if(CanApp.air_show && ((rearAuto!=old_rear_auto)||(rearAirData!=old_rear_data)) &&
				(air_obj_rear.getPowerFlag()== 1 ||air_obj_rear.getWind_level()>=0)) {
					if (mAirView.getShow()) {
						mAirView.HideMsg();
					}
					mAirView_rear.mIsRearUpdate = true;
					mAirView_rear.Refresh();
					old_rear_auto = rearAuto;
					old_rear_data = rearAirData;
			 }else if(CanApp.air_show && 
					 (air_obj.getPowerFlag()==1||air_obj.getWind_level()>0)){
					if (mAirView_rear.getShow()) {
						mAirView_rear.HideMsg();
					}
					mAirView.mIsRearUpdate = false;
					mAirView.Refresh();
				}else {
					mAirView.HideMsg();
					mAirView_rear.HideMsg();
				}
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
            case 0x03:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;  
                break;
            case 0x05:
            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
    			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
	        	 }else {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
	        	 }
                break; 
            case 0x06:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
            	break;
            case 0x08://上一曲，菜单左
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09://下一曲，菜单右
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
               mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
               break;
            case 0x0C:
            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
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
	
	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}
	 
	private int dealWindMode(int data) 	{
		switch(data) {
		case 0x00:
			return 0;  
		case 0x03:
			return MyContants.WM_DOWN; 
		case 0x05:
			return MyContants.WM_PARALLEL_DOWN; 
		case 0x06:
			return MyContants.WM_PARALLEL; 
		case 0x0C:
			return MyContants.WM_UP_DOWN;
			
		}
		return 0;
	}
	private int dealWindModeRear(int data) 	{
		switch(data) {
		case 0x01:
			return MyContants.WM_AUTO;  
		case 0x02:
			return MyContants.WM_DOWN; 
		case 0x03:
			return MyContants.WM_PARALLEL_DOWN; 
		case 0x04:
			return MyContants.WM_PARALLEL; 
		case 0x00:
			return 0;
			
		}
		return 0;
	}
	
	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources()
				.getString(str_id);
	}
	
	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 */
    private void readAngleInfo(byte dataH,byte dataL) {
		  int eps =Util.get2byteToInt(dataH,dataL); 
		  int direction =0;
		if(Util.getData(dataH, 7, 7)==1) {	//左
			direction = 1;
			eps = (65535-eps)/10;
		}else { 		//右
			direction = -1;
			eps = eps/10;
		}
		if(eps >= 54) {
			eps=54;
		} 
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	   }
    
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
	
	public boolean callBackOnTouch(View v, MotionEvent event) {
    	boolean isCarSetting = false;
		 byte cmdByte[] = new byte[4];
		 cmdByte[0]=(byte) 0x02;
		 cmdByte[1]=(byte) 0x3D;
		 cmdByte[2]=0x00;
		 cmdByte[3]=0x00;

		 byte cmdByteCar[] = new byte[6];
		 cmdByteCar[0] = (byte)0x04;
		 cmdByteCar[1]=(byte) 0x6F;
		 cmdByteCar[2]=0x00;
		 cmdByteCar[3]=0x00;
		 cmdByteCar[4]=0x00;
		 cmdByteCar[5]=0x00;
		switch(v.getId()) { 
			case R.id.air_set_air_off_on:
			  if(event.getAction()==MotionEvent.ACTION_UP) { 
				 cmdByte[2]=0x01;
				 cmdByte[3]=0x00; 
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) { 
					  cmdByte[2]=0x01;
					  cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_ac: 
			if(event.getAction()==MotionEvent.ACTION_UP) { 
			    cmdByte[2]=0x02;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN) { 
				  cmdByte[2]=0x02;
				  cmdByte[3]=0x01; 
				}
			break; 
		case R.id.air_set_auto: 
			if(event.getAction()==MotionEvent.ACTION_UP) { 
			    cmdByte[2]=0x04;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN) { 
				  cmdByte[2]=0x04;
				  cmdByte[3]=0x01; 
				}
			break; 
		case R.id.air_set_fornt_heat:
			if(event.getAction()==MotionEvent.ACTION_UP) { 
			   cmdByte[2]=0x05;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN) { 
				  cmdByte[2]=0x05;
				 cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_back_heat:
			if(event.getAction()==MotionEvent.ACTION_UP) { 
			   cmdByte[2]=0x06;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN) { 
				  cmdByte[2]=0x06;
				 cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_cycle_btn: 
			if(event.getAction()==MotionEvent.ACTION_UP) { 
			    cmdByte[2]=0x07;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN) { 
				  cmdByte[2]=0x07;
					cmdByte[3]=0x01; 
				}
			break;
	case R.id.air_set_fan_add: 
		if(event.getAction()==MotionEvent.ACTION_UP) { 
		  cmdByte[2]=0x0B;
			cmdByte[3]=0x00; 
		} else if(event.getAction()==MotionEvent.ACTION_DOWN) { 
			  cmdByte[2]=0x0B;
				cmdByte[3]=0x01; 
			}
		break;
	case R.id.air_set_fan_dec: 
		if(event.getAction()==MotionEvent.ACTION_UP)
		{ 
		  cmdByte[2]=0x0C;
			cmdByte[3]=0x00; 
		} else if(event.getAction()==MotionEvent.ACTION_DOWN)
		{ 
			  cmdByte[2]=0x0C;
				cmdByte[3]=0x01; 
			}
		break;
		case R.id.air_set_left_t_add:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x0D;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x0D;
					cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_left_t_dec:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x0E;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x0E;
					cmdByte[3]=0x01; 
				}
			break;  
		case R.id.air_set_right_t_add:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x0F;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x0F;
					cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_right_t_dec:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x10;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x10;
					cmdByte[3]=0x01; 
				}
			break; 
		case R.id.air_set_left_heat:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x11;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x11;
					cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_right_heat:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x12;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x12;
					cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_air_off_on_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x13;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x13;
					cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_wind_mode:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x15;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x15;
					cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_left_t_add_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x20;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x20;
					cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_left_t_dec_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x21;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x21;
					cmdByte[3]=0x01; 
				}
			break;  
		case R.id.air_set_dual:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x29;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x29;
					cmdByte[3]=0x01; 
				}
			break;	
		case R.id.air_set_fan_add_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x2A;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x2A;
					cmdByte[3]=0x01; 
				}
			break;	
		case R.id.air_set_fan_dec_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x2B;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x2B;
					cmdByte[3]=0x01; 
				}
			break;	
		case R.id.air_set_auto_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x2C;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x2C;
					cmdByte[3]=0x01; 
				}
			break;	
		case R.id.air_set_wind_mode_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x2D;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x2D;
					cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_left_chair_wind:
			if(event.getAction()==MotionEvent.ACTION_DOWN){
				isCarSetting = true;
				cmdByteCar[2] = 0x1D;
				cmdByteCar[3] = (byte)((air_obj.getLeftChairWind() + 1) % 4);
				cmdByteCar[4] = (byte) 0xFF;
				cmdByteCar[5] = (byte)0xFF;
			}
			break;
		case R.id.air_set_left_waist:
				if(event.getAction()==MotionEvent.ACTION_DOWN){
					isCarSetting = true;
					cmdByteCar[2] = 0x1F;
					cmdByteCar[3] = (byte)((air_obj.getLeftWaist() + 1) % 6);
					cmdByteCar[4] = (byte) 0xFF;
					cmdByteCar[5] = (byte)0xFF;
				}
				break;
		case R.id.air_set_left_massage:
				if(event.getAction()==MotionEvent.ACTION_DOWN){
					isCarSetting = true;
					cmdByteCar[2] = 0x1E;
					cmdByteCar[3] = (byte)((air_obj.getLeftMassage() + 1) % 3);
					cmdByteCar[4] = (byte) 0xFF;
					cmdByteCar[5] = (byte)0xFF;
				}
				break;
			case R.id.air_set_right_chair_wind:
				if(event.getAction()==MotionEvent.ACTION_DOWN){
					isCarSetting = true;
					cmdByteCar[2] = 0x20;
					cmdByteCar[3] = (byte)((air_obj.getRightChairWind() + 1) % 4);
					cmdByteCar[4] = (byte) 0xFF;
					cmdByteCar[5] = (byte)0xFF;
				}
				break;
			case R.id.air_set_right_waist:
				if(event.getAction()==MotionEvent.ACTION_DOWN){
					isCarSetting = true;
					cmdByteCar[2] = 0x22;
					cmdByteCar[3] = (byte)((air_obj.getRightWaist() + 1) % 6);
					cmdByteCar[4] = (byte) 0xFF;
					cmdByteCar[5] = (byte)0xFF;
				}
				break;
			case R.id.air_set_right_massage:
				if(event.getAction()==MotionEvent.ACTION_DOWN){
					isCarSetting = true;
					cmdByteCar[2] = 0x21;
					cmdByteCar[3] = (byte)((air_obj.getRightMassage() + 1) % 3);
					cmdByteCar[4] = (byte) 0xFF;
					cmdByteCar[5] = (byte)0xFF;
				}
				break;
		}
		if(event.getAction()!=MotionEvent.ACTION_MOVE)
		{
			if( !isCarSetting ){
				sendCmdToCan(cmdByte,cmdByte.length);
				cmdByte=null;
			}else {
				sendCmdToCan(cmdByteCar,cmdByteCar.length);
				cmdByteCar=null;
			}
		}
		 
		return super.callBackOnTouch(v, event);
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
							sendStringCmd("02FD0304");
						break;
						case R.id.crtl_360_rear: 
							sendStringCmd("02FD0305");
						break; 
					case R.id.crtl_360_left:  
						sendStringCmd("02FD0306");
						break;
					case R.id.btn_hide_right_radar:
						mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
						break;
					case R.id.btn_show_right_radar:
						mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
						break;  
					case R.id.crtl_360_right:   
						sendStringCmd("02FD0307");
						break;
					case R.id.crtl_360_state:  
						sendStringCmd("02FD0401");
						break;
					case R.id.crtl_360_left_right: 
						sendStringCmd("02FD0C00");
						break;
					case R.id.crtl_360_vision_set:  
						 sendStringCmd("02FD0C01");
						 break;
					case R.id.ctrl_360_serven:   
						sendStringCmd("02FD0C02");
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
			
			@Override
			public void AccOffOnStatus(int AccOn) {
				// TODO Auto-generated method stub
				super.AccOffOnStatus(AccOn);
				//acc 上电时，发送时间信息。
				if(AccOn==1)
				{
					sendTimeInfo();
				}
			}
			@Override
			public void TimeChangCallBack() {
				// TODO Auto-generated method stub
				super.TimeChangCallBack();
			
				  sendTimeInfo();
			} 
			 Time time = null; 
				private void sendTimeInfo()
				{ 
					if(time==null)
					{
					time = new Time();
					}
					
					time.setToNow();  
					byte []srcCmd=new byte[12];  
					srcCmd[0] = (byte) 0x0A;
					srcCmd[1] = (byte) 0xCB;  
//				   srcCmd[2]=(byte) time.hour;
				   srcCmd[3]=(byte) time.hour;
				   srcCmd[4]=(byte) time.minute; 
					sendCmdToCan(srcCmd, srcCmd.length);
					srcCmd=null; 
				}
				
				private final static int SHOW_RADAR=1;
				RelativeLayout relLayout=null;
				
				Handler radar_Handler=new Handler()
				{
					@Override
					public void handleMessage(Message msg) {
						// TODO Auto-generated method stub
						super.handleMessage(msg);
						switch(msg.what)
						{
						case SHOW_RADAR:
							relLayout=(RelativeLayout)mRadarVedioView.getLayout().findViewById(R.id.radar_right_show_layout);
							if(mCanbusData.getShow_radar()==1)
							{
								relLayout.setVisibility(View.VISIBLE);
							}else
							{ 
								relLayout.setVisibility(View.GONE);
							}
							relLayout=null;
							break;
						}
				}
		};
		
		/** 打开右视：不显示雷达，不显示轨迹。
		 * 倒车状态下 则把信号切到AUX。
		 * 非倒车状态下，先打开倒车APP，然后切AUX。
		 * 
		 * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。
		 * 倒车状态下，将信号切到 倒车信号。
		 * 非倒车情况下。如果进入过右视，则退出倒车APP。如果没进入过，则不操作。
		 * @param pData
		 * @param size
		 */ 
		 
		private void ReadRightVideo(byte[] pData, int size) {
			// TODO Auto-generated method stub
			mCanbusData.setRightVideo(pData[2]); 
			
			if(mCanbusData.getRightVideo()==1) //打开右视
			{
			    //如果是右视。则不显示 轨迹。不显示雷达。 
				if(mbackCarStatus == START)  //已经倒车了
				{ 
					handleRightVideo(true);
				}
			}
			
			if(mCanbusData.getRightVideo()==0)
			{ 
					handleRightVideo(false);
			
			}
		 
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
		public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
			super.OnItemClickCanMenuFragment(canActivity, imageID);
			if(canActivity==null) return;
			if (imageID == R.drawable.can_air) {
				((CanActivity) canActivity)
						.switchFragment(Fragment_AirSetMondeo.class
								.getName());
			}else if (imageID == R.drawable.can_info) {
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H8){
					canActivity.switchFragment(CarInfoUIFragment.class.getName());
				}else {//原本H9
					((CanActivity) canActivity)
							.switchFragment(CarInfoFragment_haval.class
									.getName());
				}
			}else if (imageID == R.drawable.can_setting) {
				((CanActivity) canActivity)
						.switchFragment(HW_SettingFragmet.class
								.getName());
			}else if (imageID == R.drawable.can_eq) {
				((CanActivity) canActivity)
				.switchFragment(UIEQFragment.class.getName());
			}else if (imageID == R.drawable.can_panorama) {
			 
				handle360Video(true);  
			}
		}
		
		@Override
		public void callBackSetClick(ISettingItem iSettingItem, int which) {
			super.callBackSetClick(iSettingItem, which);
			 if (iSettingItem.getItemTitle().
						equals(getStr(R.string.raise_hd_launguage_mode))) {
						item_language.setItemIndex(which);
					}
					mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
					NotifyUI(mCanbusData, 0);
		}
		
		
		public Object getPageDataInfo() {
            return mEqDataInfo;
        }
		
		private void ReadEqInfo(byte[] pData, int size) {
	        mEqDataInfo.m_bCurrVol = (byte) (pData[2]);
	        
	        mEqDataInfo.m_bFad = (byte) (pData[4] );
	        mEqDataInfo.m_bBal = (byte) (pData[3] );
	        
	        mEqDataInfo.m_bTre = (byte) (pData[7] );
	        mEqDataInfo.m_bMid = (byte) (pData[6] );
	        mEqDataInfo.m_bBass = (byte) (pData[5] );
	        
	        mEqDataInfo.m_bSpeedOfLinkage = (byte)  Util.getData(pData[8],2,3);
	        mEqDataInfo.m_bSurroundSound = (byte) (Util.getData(pData[8],0,1));
	        mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);
	         
	        mCanbusData.setRefreshType(CanBaseData.CanEQType);
	        NotifyUI(mCanbusData, pData[0]);
	        
	    }
		
		private int getEQSting(byte index){
            int Rid = R.string.space;
            switch (index) {
            case 0:
                Rid = R.string.close;
                break;
//            case 1:
//                Rid = R.string.open;
//                break;
            case 1:
                Rid = R.string.hw_gm_low;
                break;
            case 2:
                Rid = R.string.hw_gm_mid;
                break;
            case 3:
                Rid = R.string.hw_gm_high;
                break;
            default:
                break;
            }
            return Rid;
            }
		
		class EqPageOnClick implements OnClickInterface{

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD; 
                
                switch (v.getId()) {
                case R.id.btn_reset_eq:  
                    break;
            case R.id.btn_treb_add: 
                data[2] = 0x06;
                if (mEqDataInfo.m_bTre >= 0x14) {
                    data[3] = (byte) 0x14;
                } else {
                    data[3] = (byte) (mEqDataInfo.m_bTre+1);
                }
                sendCmdToCan(data, data.length);
                break;
            case R.id.btn_treb_sub: 
                    data[2] = 0x06;
                if (mEqDataInfo.m_bTre <= 0) {
                    data[3] = 0;
                } else {
                    data[3] = (byte) (mEqDataInfo.m_bTre - 1);
                }
                sendCmdToCan(data, data.length);
                break;
           case R.id.btn_mid_add: 
                if (mEqDataInfo.m_bMid >= 0x14) {
                    data[3] = (byte) 0x14;
                } else {
                    data[3] = (byte) (mEqDataInfo.m_bMid  + 1);
                }
                data[2] = 0x05;
                sendCmdToCan(data, data.length);
                break;
           case R.id.btn_mid_sub: 
                if (mEqDataInfo.m_bMid <= 0) {
                    data[3] = (byte) 0;
                } else {
                    data[3] = (byte) (mEqDataInfo.m_bMid- 1);
                }
                data[2] = 0x05;
                sendCmdToCan(data, data.length);
                break;
           case R.id.btn_bass_add: 
                if (mEqDataInfo.m_bBass >= 0x14) {
                    data[3] = (byte) 0x14;
                } else {
                    data[3] = (byte) (mEqDataInfo.m_bBass  + 1);
                }
                data[2] = 0x04;
                sendCmdToCan(data, data.length);
                break;
           case R.id.btn_bass_sub: 
                if (mEqDataInfo.m_bBass <= 0) {
                    data[3] = (byte) 0;
                } else {
                    data[3] = (byte) (mEqDataInfo.m_bBass - 1);
                }
                data[2] = 0x04;
                sendCmdToCan(data, data.length);
                break;
                case R.id.btn_boom_add: 
                    break;
                case R.id.btn_boom_sub: 
                    break;
          case R.id.btn_balance_left: 
                if (mEqDataInfo.m_bBal <= 0) {
                    data[3] = (byte)0;
                }
                else {
                    data[3] = (byte) (mEqDataInfo.m_bBal - 1);
                }
                data[2] = 0x02;
                sendCmdToCan(data, data.length);
                break;
           case R.id.btn_balance_up: 
                if (mEqDataInfo.m_bFad <= 0) {
                    data[3] = (byte) 0;
                }
                else {
                    data[3] = (byte) (mEqDataInfo.m_bFad  - 1);
                }
                data[2] = 0x03;
                sendCmdToCan(data, data.length);
                break;
           case R.id.btn_balance_right: 
                if (mEqDataInfo.m_bBal >= 0x14) {
                    data[3] = (byte) 0x14;
                }
                else {
                    data[3] = (byte) (mEqDataInfo.m_bBal   + 1);
                }
                data[2] = 0x02;
                sendCmdToCan(data, data.length);
                break;
           case R.id.btn_balance_down: 
                if (mEqDataInfo.m_bFad >= 0x14) {
                    data[3] = (byte) 0x14;
                }
                else {
                    data[3] = (byte) (mEqDataInfo.m_bFad  + 1);
                }
                data[2] = 0x03;
                sendCmdToCan(data, data.length);
                break;
           case R.id.btn_vol_add: 
                data[2] = 0x01;
			   data[3]=1;//统一设置为1 步进
                sendCmdToCan(data, data.length);
                break;
          case R.id.btn_vol_sub: 
                data[2] = 0x01;
			  data[3]=(byte)0xFF; //统一设置为-1 步进
                sendCmdToCan(data, data.length);
                break;
        case R.id.tv_SurroundSound: 	//环绕立体声
                data[2] = 0x08;
                if( mEqDataInfo.m_bSurroundSound == 0)
                    data[3] = (byte) 1;
                else 
                    data[3] = (byte) 0;
                sendCmdToCan(data, data.length);
                break;
        case R.id.btn_speed_add: //音量随速
                data[2] = 0x07;
                if (mEqDataInfo.m_bSpeedOfLinkage >= 4) {
                    data[3] = 4;
                }
                else {
                    data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
                }
                sendCmdToCan(data, data.length);
                break;
         case R.id.btn_speed_sub: 
                data[2] = 0x07;
                if (mEqDataInfo.m_bSpeedOfLinkage <= 0) {
                    data[3] = 0;
                }
                else {
                    data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage - 1);
                }
                sendCmdToCan(data, data.length);
                break;
                
                default:
                break;
                }
            }
     }
		 public  Runnable myRunnable=new Runnable() {
				@Override
				public void run() {
					try { 
						 byte cmdByte[] = new byte[3]; 
						 cmdByte[0]=0x01;
						 cmdByte[1]=0x6A;
						 cmdByte[2]=0x11;
						Thread.sleep(100);
						sendCmdToCan(cmdByte,cmdByte.length); 
						 cmdByte[2]=0x12;
						Thread.sleep(100);
						sendCmdToCan(cmdByte,cmdByte.length); 
						 cmdByte[2]=0x31;
						Thread.sleep(100);
						sendCmdToCan(cmdByte,cmdByte.length);
							 cmdByte[2]=(byte) 0xA6;
							Thread.sleep(100);
							sendCmdToCan(cmdByte,cmdByte.length); 
							cmdByte[2]=0x32;
							Thread.sleep(100);
							sendCmdToCan(cmdByte,cmdByte.length); 
							cmdByte[2]=0x41;
							Thread.sleep(100);
							sendCmdToCan(cmdByte,cmdByte.length); 
							cmdByte[2]=0x62;
							Thread.sleep(100);
							sendCmdToCan(cmdByte,cmdByte.length); 
							cmdByte[2]=(byte) 0xF0;
							Thread.sleep(100);
							sendCmdToCan(cmdByte,cmdByte.length); 
							cmdByte[2]=(byte) 0xE8;
							Thread.sleep(100);
							sendCmdToCan(cmdByte,cmdByte.length); 
	 					 cmdByte=null;
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
			};

	//
	ArrayList<ICarInfoItem> myCarInfoList =null;
	public ArrayList<ICarInfoItem> getCarInfoList()
	{
		return myCarInfoList;
	}
	ICarInfoItem itemRotation = new CarInfoItem();
	ICarInfoItem itemSpeed = new CarInfoItem();
	ICarInfoItem itemBattery = new CarInfoItem();
	ICarInfoItem itemAtmosPressure = new CarInfoItem();
	ICarInfoItem itemCoolant = new CarInfoItem();
	ICarInfoItem itemSlope = new CarInfoItem();
	ICarInfoItem itemAngle = new CarInfoItem();
	ICarInfoItem itemTransmission = new CarInfoItem();
	ICarInfoItem itemTorquemoment = new CarInfoItem();

	private void readCarInfo(byte[] pData) {

		if (myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
		}

		itemRotation.setTitle(getStr(R.string.HWN_Rotation));
		if(Util.get2byteToInt(pData[4], pData[5]) == 0xFFFF){
			itemRotation.setValue("--");
		}else {
			itemRotation.setValue(Util.get2byteToInt(pData[4], pData[5]) + "");
		}
		if (!myCarInfoList.contains(itemRotation)) {
			myCarInfoList.add(itemRotation);
		}

		itemSpeed.setTitle(getStr(R.string.hw_cq_speed));
		if(Util.get2byteToInt(pData[6], pData[7]) == 0xFFFF){
			itemSpeed.setValue("--");
		}else {
			itemSpeed.setValue(Util.get2byteToInt(pData[6], pData[7]) + "");
		}
		if (!myCarInfoList.contains(itemSpeed)) {
			myCarInfoList.add(itemSpeed);
		}

		itemBattery.setTitle(getStr(R.string.ODB_Batteryvoltage));
		itemBattery.setValue(String.format("%.1f",(pData[8]&0xFF)*0.1f) +" V");
		if (!myCarInfoList.contains(itemBattery)) {
			myCarInfoList.add(itemBattery);
		}

		itemAtmosPressure.setTitle(getStr(R.string.atmosphere_pressure));
		itemAtmosPressure.setValue(((pData[9]&0xFF)*4.5f) +" hPa");
		if (!myCarInfoList.contains(itemAtmosPressure)) {
			myCarInfoList.add(itemAtmosPressure);
		}

		itemCoolant.setTitle(getStr(R.string.hw_haval_liquid_temp));
		itemCoolant.setValue(((pData[11]&0xFF) - 40) +" ℃");
		if (!myCarInfoList.contains(itemCoolant)) {
			myCarInfoList.add(itemCoolant);
		}

		itemSlope.setTitle(getStr(R.string.RH_PoDu));
		if(Util.getData(pData[12],7) == 1) {
			itemSlope.setValue(getStr(R.string.hw_haval_slop_down) + (pData[12] & 0x7F) + "°");
		}else{
			itemSlope.setValue(getStr(R.string.hw_haval_slop_up) + (pData[12] & 0x7F) + "°");
		}
		if (!myCarInfoList.contains(itemSlope)){
			myCarInfoList.add(itemSlope);
		}

		itemAngle.setTitle(getStr(R.string.RH_SlideAngle));
		if(Util.getData(pData[13],7) == 1) {
			itemAngle.setValue(getStr(R.string.hw_haval_angle_right) +(pData[13] & 0x7F) + "°");
		}else{
			itemAngle.setValue(getStr(R.string.hw_haval_angle_left) +(pData[13] & 0x7F) + "°");
		}
		if (!myCarInfoList.contains(itemAngle)){
			myCarInfoList.add(itemAngle);
		}

		itemTransmission.setTitle(getStr(R.string.hw_haval_gear_temp));
		itemTransmission.setValue((pData[14]&0xFF) +" ℃");
		if (!myCarInfoList.contains(itemTransmission)) {
			myCarInfoList.add(itemTransmission);
		}

		itemTorquemoment.setTitle(getStr(R.string.hw_haval_front_perc));
		itemTorquemoment.setValue((pData[15]&0xFF) +"%");
		if (!myCarInfoList.contains(itemTorquemoment)) {
			myCarInfoList.add(itemTorquemoment);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}



}
