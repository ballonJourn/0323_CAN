/**
 * 
 */
package com.hcn.autocan.hiworld.haval;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;
import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.RadarView;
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
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.jeep.EQDataInfo;
import com.hcn.autocan.hiworld.jeep.EQDataInfo.OnClickInterface;
import com.hcn.autocan.raise.VW_MQB.ElectricManagementFragment;
import com.hcn.autocan.raise.VW_MQB.RaiseVW_MQB_PowerFragment;
import com.hcn.autocan.raise.VW_MQB.VWGolfInfoFragmentRaise;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder; 
import com.hcn.util.Util;
import com.hcn.util.Utility;
import android.content.ContentResolver;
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
import com.hcn.util.VoiceCtrlContants;

import static android.carsource.McuConstant.*;
/**
 * @author lhr
 *2018-10-10
 */
public class Decoder_Coupe extends CanDataBaseDecorder{

	private String TAG=MyContants.TAG+"haval H6_C-->";
	protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>(); 
    private RadarOnClick mRadarOnClick = null;
	 private  CanData_Haval mCanbusData;
		int [] AIR_INVISIBLE_ID= { 
				R.id.air_set_ac_max,  
				R.id.air_set_ion,
				R.id.air_set_left_heat,
				R.id.air_set_right_heat,
				R.id.air_set_wind_up,
		};
		 
		int [] VISIBLE_ID= {
				R.id.air_set_wind_pall_down,
				R.id.air_set_wind_up_down
		};
	int [] AIR_INVISIBLE_H6_COUPE={
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_wind_up,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_dual,
			R.id.air_set_auto,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_cycle_btn,
			R.id.air_set_air_off_on,
			R.id.air_set_ac,
			R.id.air_set_left_t_add,
			R.id.air_set_right_t_add,
			R.id.air_set_left_t_dec,
			R.id.air_set_right_t_dec,
			R.id.air_set_left_t_show,
			R.id.air_set_right_t_show,
			R.id.air_set_fan_add,
			R.id.air_set_fan_dec,
	};
	int[] AIR_VISIBLE_H6_COUPE={
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_right_chair_wind,
			R.id.air_set_left_chair_wind,
	};
		
		int[][] Menu_C_18 = { 
				{ R.drawable.can_setting, R.string. main_canset},
				{ R.drawable.can_air, R.string.main_carAir },
				};  
		
		/**
		 * 16 couple 带功放。
		 */
		int[][] Menu_16_16 = { 
				{ R.drawable.can_setting, R.string. main_canset},  
				{ R.drawable.can_eq, R.string. main_caneq},
				{ R.drawable.can_air, R.string.main_carAir },
				};  
	 
		public int[][] getMainMenuItemData() {  
			  if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_C_16
					  ||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_C_16_RV)
				{
						return Menu_16_16;
				}
			return Menu_C_18;
		}
		
	    private EQDataInfo mEqDataInfo = null;

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null){
			return ;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity
					.switchFragment(HW_SettingFragmet.class
							.getName());
		}

		if (imageID == R.drawable.can_air) {
			canActivity
					.switchFragment(Fragment_AirSetMondeo.class
							.getName());
		}
		if (imageID == R.drawable.can_eq) {
			canActivity
					.switchFragment(UIEQFragment.class
							.getName());
		}
	}

	public Decoder_Coupe(Context mContext) {
		super(mContext);
		air_obj=new AIR();
 	    air_obj.setInvisibleID(AIR_INVISIBLE_H6_COUPE);
 	    air_obj.setVisibleID(AIR_VISIBLE_H6_COUPE);
	    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
	     
		RadarView.setIsRardar_16(true);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.setMisRardar_16(true);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
    	if (mCanbusData == null) {
			mCanbusData = new CanData_Haval();
		} 
    	
    	if (mEqDataInfo == null) {
    	    mEqDataInfo = new EQDataInfo();
    	    mEqDataInfo.m_bMaxCurrVol = 39;	
		    mEqDataInfo.m_bMaxBalance = 21;
		    mEqDataInfo.m_bMaxTre = 20;
		    mEqDataInfo.m_bMaxBass = 20;
		    mEqDataInfo.m_bMaxMid = 20;
		    mEqDataInfo.m_bHaveMute = false;
		    mEqDataInfo.m_bHaveSpeedOfLinkage = true;
		    mEqDataInfo.m_bHaveSurroundSound = true;
		    mEqDataInfo.title_sourround=getStr(R.string.hw_haval_hr);
    	    mEqDataInfo.setOnClickInterface(new EqPageOnClick());
    	}
    	// 带全景车型 不显示雷达。
   	   if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_C_18_360)
  	    { 
   		mRadarVedioView.SetRadarDisplay(2, true);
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
  	 					camera_close.setVisibility(View.GONE );
  	 					camera_close=null;
  	 					Button temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
  	 					temp.setVisibility(View.GONE);
  	 					
  	 					temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
  	 					temp.setVisibility(View.GONE);

						mHandler.removeMessages(DISMISS_ICON);
						mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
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
    	initSetting();
	}

	@Override
	public void RequestData() {
		byte  carTypeData []=new byte[4];
		carTypeData[0]=0x02;
		carTypeData[1]=0x24;
		carTypeData[2]=0x03;  //默认是couple
		carTypeData[3]=0x11;
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_C_18
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_C_18_360)
		{
			carTypeData[2]=0x07;
			carTypeData[3]=0x11;
		}
		sendCmdToCan(carTypeData,4);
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
	 private byte [] pannelArr=null; 
	 private byte [] knobArr=null;
	 private byte [] eqArr=null;
	 private byte [] rightVArr=null;
	 
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[1])
		{
		case 0x11:
			if(!Util.checkDiff(pData,carinfoArr,pData[0],2))
			{
				return false;
			}
			ReadCarInfo(pData,size);
			carinfoArr=pData;
			break;
		case 0x12:
			ReadDoorInfo(pData, size);
			break;
		case 0x21:
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_16)
				return false;
			
			if(!Util.checkDiff(pData,pannelArr,pData[0],2))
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
		case 0x22:
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_16)
				return false;
			
			if(!Util.checkDiff(pData,knobArr,pData[0],2))
			{
				return false;
			}
			knobArr=pData; 
			 ReadKnob(pData, size);
			break;
		case 0x31:
			readAirInfo(pData,size);
		case 0x32:
			ReadCarMsg(pData, size);
			break;
		case 0x41:
			ReadRearFrontRadarInfo(pData, size);
			break;
		case 0x42:
			ReadLeftAndRightRadarInfo(pData, size);
			break;
		case (byte) 0xF0:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case (byte) 0xE8:
			if(!Util.checkDiff(pData,rightVArr,pData[0],2))
			{
				return false;
			}  
			 
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_C_16_RV)
			{
				ReadRightVideo(pData, size); 
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_C_18_360)
			{
				Read360Info(pData, size);
			}
			rightVArr=pData; 
			break;
		case 0x62:  
			ReadSettingInfo(pData,size);
			break;
		case (byte) 0xA6:
				if(!Util.checkDiff(pData,eqArr,pData[0],2))
				{
					return false;
				}  
			ReadEqInfo(pData,size);
			eqArr=pData; 
			break;
		}
		
		return false;
	}

	public void readAirInfo(byte[] pData,int size){
		air_obj.leftChairHeat(Util.getData(pData[4],0,1));
		air_obj.rightChairHeat(Util.getData(pData[4],2,3));
		air_obj.rightChairWind(Util.getData(pData[5],2,3));
		air_obj.leftChairWind(Util.getData(pData[5],0,1));
		if (CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadEqInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub 
		
		mEqDataInfo.m_bCurrVol = (byte) (pData[2]);
		mEqDataInfo.m_bBal = (byte) (pData[3] );
		mEqDataInfo.m_bFad = (byte) (pData[4] );
		mEqDataInfo.m_bBass = (byte) (pData[5] );
		mEqDataInfo.m_bMid = (byte) (pData[6] );
		mEqDataInfo.m_bTre = (byte) (pData[7] );
		mEqDataInfo.m_bSpeedOfLinkage = (byte) Util.getData(pData[8], 2,3);
		mEqDataInfo.m_bSurroundSound = (byte) Util.getData(pData[8], 0,1);
		mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);
		
		if(mEqDataInfo.m_bSurroundSound==0)
		{
			mEqDataInfo.title_sourround=getStr(R.string.hw_haval_hr);
		}else
		{
			mEqDataInfo.title_sourround=getStr(R.string.hw_haval_lt);
		}
		Log.i(TAG, "m_bBal "+mEqDataInfo.m_bBal);
		Log.i(TAG, "m_bFad "+mEqDataInfo.m_bFad);
		Log.i(TAG, "bass "+mEqDataInfo.m_bBass);
		Log.i(TAG, "m_bMid "+mEqDataInfo.m_bMid);
		Log.i(TAG, "m_bTre "+mEqDataInfo.m_bTre);
		Log.i(TAG, "m_bCurrVol "+mEqDataInfo.m_bCurrVol);
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[1]);
		
	}
	  private int getEQSting(byte index){
			int Rid = R.string.space;
			switch (index) {
			case 0:
			    Rid = R.string.close;
			    break;
			case 1:
			    Rid = R.string.jeep_One;
			    break;
			case 2:
			    Rid = R.string.jeep_Two;
			    break;
			case 3:
			    Rid = R.string.jeep_Three;
			    break;
			default:
			    break;
			}
			return Rid;
		    }
		    
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(pData[1]==0x62)
		{
							if(Util.getData(pData[2], 7, 7)==1)
							{
								item_top_light_time.setVisible(true);
							}else
							{
								item_top_light_time.setVisible(false);
							}
							if(Util.getData(pData[2], 6, 6)==1)
							{
								item_follow_home.setVisible(true);
							}else
							{
								item_follow_home.setVisible(false);
							}
							if(Util.getData(pData[2], 5, 5)==1)
							{
								item_save_time.setVisible(true);
							}else
							{
								item_save_time.setVisible(false);
							}
							if(Util.getData(pData[2], 4, 4)==1)
							{
								item_rain_light.setVisible(true);
							}else
							{
								item_rain_light.setVisible(false);
							}
							if(Util.getData(pData[2], 4, 4)==1)
							{
								item_pull_car.setVisible(true);
							}else
							{
								item_pull_car.setVisible(false);
							}
							
								if(Util.getData(pData[6], 4, 5)<4&Util.getData(pData[6], 4, 5)>=0)
								{
								item_follow_home.setItemIndex(Util.getData(pData[6], 4, 5));
								}
								
								if(Util.getData(pData[6], 6, 7)<4&Util.getData(pData[6], 6, 7)>=0)
								{
									item_top_light_time.setItemIndex(Util.getData(pData[6], 6, 7));
								}
								
								if(Util.getData(pData[6], 2, 3)<3&Util.getData(pData[6], 2, 3)>=0)
								{
								item_save_time.setItemIndex(Util.getData(pData[6], 2, 3));
								}
								 
								item_pull_car.setItemIndex(Util.getData(pData[6], 0, 0));
								item_rain_light.setItemIndex(Util.getData(pData[6], 1, 1));
								//item_mirror.setItemIndex(Util.getData(pData[2], 1, 1));
								//item_smart_start.setItemIndex(Util.getData(pData[2], 0, 0));
		} 
			initSetting() ;
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadCarMsg(byte[] pData, int size) {
		// TODO Auto-generated method stub
		float volt=Util.floatCutOne(Util.get1byteToShort(pData[8])*0.1f);
		mCanbusData.setVolt(volt);
		
		float liquid_temp=Util.floatCutOne(Util.get1byteToShort(pData[11])-40);
		mCanbusData.setLiquid_temp(liquid_temp);
		
		float gear_temp=Util.floatCutOne(Util.get1byteToShort(pData[14]));
		mCanbusData.setGear_temp(gear_temp);
		 
		float rotation=Util.floatCutOne(Util.get2byteToInt(pData[4], pData[5]));
		mCanbusData.setRotation(rotation); 
		
		float speed=Util.floatCutOne(Util.get2byteToInt(pData[6], pData[7]));
		mCanbusData.setSpeed(speed);
		
		
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		  NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void Read360Info(byte[] pData, int size) {
		// TODO Auto-generated method stub
	 
		mCanbusData.setStatus_360(pData[5]);
		
		if(mCanbusData.getStatus_360()==0)
		{
			 handle360Video(false);  
		}else if(mCanbusData.getStatus_360()==1)
		{
			handle360Video(true);  
		}
		
	}

	private int mCurrentValue = 0;
	private void ReadKnob(byte[] pData, int size) {
		// TODO Auto-generated method stub

		 switch(pData[2])
		 {
		 case 0x01:
		 	if(pData[3] > 0){
				if( (pData[3] & 0xff) < mCurrentValue )
				{
					goToOffset( mCurrentValue - (pData[3] & 0xff),OpandoraKeyIndex.KEY_VOL_DEC);
				}else if( (pData[3] & 0xff) > mCurrentValue )
				{
					goToOffset((pData[3] & 0xff) - mCurrentValue,OpandoraKeyIndex.KEY_VOL_ADD);
				}
			}else if(pData[3] < 0){
		 		if( mCurrentValue  == 0){
		 			goToOffset(256 - (pData[3] & 0xff),OpandoraKeyIndex.KEY_VOL_DEC);
				}else if( (pData[3] & 0xff) < mCurrentValue){
					goToOffset( mCurrentValue - (pData[3] & 0xff),OpandoraKeyIndex.KEY_VOL_DEC);
				}else if( (pData[3] & 0xff) > mCurrentValue ){
					goToOffset((pData[3] & 0xff) - mCurrentValue,OpandoraKeyIndex.KEY_VOL_ADD);
				}
			}
		 	mCurrentValue = (pData[3] & 0xff);
		 	break;
		 case 0x02: 
			 if(pData[3]<0){
			 	goToOffset(-pData[3],  K_SCROLL_L);
			 }else if(pData[3]>0)
			 {
			 	goToOffset(pData[3],  K_SCROLL_R);
			 }
			 break;
		 }
	}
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
	             case 0x06:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
	            	 break;
	             case 0x09:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
	            	 break;
	             case 0x25:
	            	 //短按 导航。长按 repeat
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
	            	 break;
	             case 0x40:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
	            	 break;
	             case 0x41:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU ;
	            	 break;
	             case 0x42:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
	            	 break;
	              default:
	              break;
	             }
	     }  
	public void goToOffset(int counter,int keyCode)
	{ 
		for(int i=0;i<counter;i++)
		{
			PerformSWCKey(keyCode);
		} 
	}
	//车门数据有变化才刷新
		int old_door_data;
		private void ReadDoorInfo(byte[] pData, int size)
		{
			// mDoorView.mFront=Util.getData(pData[4],2,2);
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
        //方控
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
		// TODO Auto-generated method stub  
//			mCanbusData.setShow_radar(0);
//		 
//		// 16 H 6 才有雷达开关。
//		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_16)
//		{
//	 	radar_Handler.sendEmptyMessage(SHOW_RADAR);
//		}
		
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
	int  old_outdoor_data=0;
	int temp_unit=1;
	 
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
                //remain 
                break;
            case 0x04:
            	 //ctrlVoice();
                break;
            case 0x05:
            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
    			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
	        	 {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
	        	 }else
	        	 {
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
            case 0x0A:
          	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
          	break; 
            case 0x67:
            	//手机互联
            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
    			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
	        	 {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
	        	 }else
	        	 {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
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
	 
	private int dealWindMode(int data)
	{
		switch(data)
		{
		case 0x00:
			return 0;  
		case 0x01:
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
	public String getStr(int str_id)
	{
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
	}
	
	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 * 右视不显示轨迹
	 * @param dataH
	 */
    private void readAngleInfo(byte dataH,byte dataL) { 
    	
     	if(mCanbusData.getRightVideo()==1)
    		{
    			 CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
    			 return ;
    		}
     	//360 和右视 不显示轨迹。
    	if(AutoCanBusType.eCBT_HW_HAVAL_H6_C_18_360==CanApp.getCanBusType() )
    	{
    		return ;
    	}
    	
    	int eps = 0;
		int direction = 0;
		eps =(int) (( (dataH&0xff)*256+Util.get1byteToShort(dataL)) );
		 
    	if(Util.getData(dataH, 7, 7)==1)
    	{
    		direction = 1;
    	    eps=(65535-eps);
    	    eps=eps/10;
    	}else
    	{
    		direction = -1;
    		eps=eps/10;
    	}  
			
		 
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
			 Calendar calendar = null; 
			 Time time = null;
			 int old_minute=-1; 
				private void sendTimeInfo()
				{
					time = new Time();
					time.setToNow();
					if(old_minute==time.minute)
					{
						calendar=null;
						time=null;
						return;
					}
					calendar = Calendar.getInstance();
					 
					byte []srcCmd=new byte[12];  
					for(int index=0;index<srcCmd.length;index++)
					{
						srcCmd[index]=0x00; 
					}
					srcCmd[0] = 0x0A;
					srcCmd[1] = (byte) 0xCB;  
					srcCmd[3]=(byte) time.hour;
				   srcCmd[4]=(byte) time.minute;

					old_minute=time.minute;
					sendCmdToCan(srcCmd, srcCmd.length);
					calendar=null;
					time=null;
				}
		 
		  
		ISettingItem item_follow_home =new SettingItem(); 
		ISettingItem item_top_light_time =new SettingItem(); 
		ISettingItem item_save_time =new SettingItem(); 
		ISettingItem item_mirror =new SettingItem(); 
		ISettingItem item_smart_start =new SettingItem(); 
		
		ISettingItem item_language =new SettingItem(); 
		ISettingItem item_rain_light=new SettingItem(); 
		ISettingItem item_pull_car =new SettingItem(); 
		
		ArrayList<ISettingItem> settingList=new ArrayList<ISettingItem>();
		IMenuItem menuSetting =new MenuItem();
		String rain_light[][]=
			{{getStr(R.string.hw_haval_rain_europ),getStr(R.string.hw_haval_rain_asia)}
		 ,{"046F1300FFFF","046F1301FFFF" }};
		
		String pull_car[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
		 ,{"046F1400FFFF","046F1401FFFF" }};
		
		String language[][]=
			{{getStr(R.string.hw_gm_private_lang_ch),getStr(R.string.hw_gm_private_lang_eng)  }
		 ,{"029A0102","029A0101" }};
		
		String top_light_time[][]=
			{{"3 "+getStr(R.string.hw_time_unit_sec),"10 "+getStr(R.string.hw_time_unit_sec) 
			,"20 "+getStr(R.string.hw_time_unit_sec),"30 "+getStr(R.string.hw_time_unit_sec) }
		 ,{"046F1000FFFF","046F1001FFFF" ,"046F1002FFFF","046F1003FFFF"  }};
		
		String follow_home [][]=
			{{"30 "+getStr(R.string.hw_time_unit_sec),"1 "+getStr(R.string.hw_time_unit_min) 
			,"2 "+getStr(R.string.hw_time_unit_min),"3 "+getStr(R.string.hw_time_unit_min) }
		 ,{"046F1100FFFF","046F1101FFFF" ,"046F1102FFFF","046F1103FFFF"  }}; 
		String save_time[][]=
			{{"10"+getStr(R.string.hw_time_unit_min),"20"+getStr(R.string.hw_time_unit_min) 
			,"30"+getStr(R.string.hw_time_unit_min)  }
		 ,{"046F1200FFFF","046F1201FFFF" ,"046F1202FFFF"  }}; 
		
		String mirror[][]=
			{{getStr(R.string.Manual),getStr(R.string.Auto) }
		 ,{"046D0000FFFF","046D0001FFFF" }}; 
		
		String smart_start[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
		 ,{"046D0100FFFF","046D0101FFFF" }}; 
		
		
		private void initSetting() { 
			item_follow_home.setItemTitle(getStr(R.string.hw_haval_follow_home));
			item_follow_home.setItemDialogStr(follow_home);
			
			item_top_light_time.setItemTitle(getStr(R.string.hw_haval_top_light_time));
			item_top_light_time.setItemDialogStr(top_light_time);
			
			item_save_time.setItemTitle(getStr(R.string.hw_haval_save_time));
			item_save_time.setItemDialogStr( save_time);
			
			item_mirror.setItemTitle(getStr(R.string.hw_haval_mirror));
			item_mirror.setItemDialogStr( mirror);
			
			item_smart_start.setItemTitle(getStr(R.string.hw_haval_smart_start));
			item_smart_start.setItemDialogStr( smart_start);
			
			item_rain_light.setItemTitle(getStr(R.string.hw_haval_rain_light));
			item_rain_light.setItemDialogStr( rain_light);
			
			item_pull_car.setItemTitle(getStr(R.string.hw_haval_pull_car));
			item_pull_car.setItemDialogStr( pull_car); 
			
			item_language. setItemTitle(getStr(R.string.hw_gm_private_language));
			item_language.setItemDialogStr( language);
			
			settingList.clear();
			settingList=addToSettingItem(settingList, item_follow_home); 
			settingList=addToSettingItem(settingList, item_top_light_time); 
			settingList=addToSettingItem(settingList, item_save_time);  
			if(AutoCanBusType.eCBT_HW_HAVAL_H6_C_18==CanApp.getCanBusType()
					||AutoCanBusType.eCBT_HW_HAVAL_H6_C_18_360==CanApp.getCanBusType())
			{
				settingList=addToSettingItem(settingList, item_mirror); 
			}
			//settingList=addToSettingItem(settingList, item_smart_start); 
			settingList=addToSettingItem(settingList, item_rain_light); 
			settingList=addToSettingItem(settingList, item_pull_car); 
			settingList=addToSettingItem(settingList, item_language); 
			
			menuSetting.setMenuTitle("setting");
			menuSetting.setSettingItem(settingList);
			
			allMenu=addToMenu(allMenu, menuSetting);
		} 
		
		public ArrayList<IMenuItem> getMenuItemList()
		{
			return allMenu;
		} 

		private void ReadRightVideo(byte[] pData, int size) {
			// TODO Auto-generated method stub
			mCanbusData.setRightVideo(pData[4]);
			Log.i(TAG, "right video "+mCanbusData.getRightVideo());
			
			if(mCanbusData.getRightVideo()==1) //打开右视
			{
			   handleRightVideo(true);
			}else {
				handleRightVideo(false);
			}
			
		}

		private void ReadLeftAndRightRadarInfo(byte[] pData, int size) {
			 
			mRadarView.mRearLeftWide =   getRadar4Level(pData[6],2);
			//mRadarView.mRearLeftMidWide =  Utility.getRadarLevel(Util.get1byteToShort(pData[8]),4) ;
			//mRadarView.mFrontLeftMidWide =  GetRadarLevel_6(Util.get1byteToShort(pData[7])) ;
			mRadarView.mFrontLeftWide =   getRadar4Level(pData[9],2);
			
			//mRadarView.mRearRightMidWide =  GetRadarLevel_6(Util.get1byteToShort(pData[2])) ;
		 	mRadarView.mRearRightWide =   getRadar4Level(pData[5],2);
			  mRadarView.mFrontRightWide =   getRadar4Level(pData[2],2);
			// mRadarView.mFrontRightMidWide =  GetRadarLevel_6(Util.get1byteToShort(pData[5])) ;

			mRadarVedioView.mRearLeftWide =  getRadar4Level(pData[9],2);
			//mRadarVedioView.mRearLeftMidWide =  GetRadarLevel_6(Util.get1byteToShort(pData[8])) ;
		//	mRadarVedioView.mFrontLeftMidWide =  GetRadarLevel_6(Util.get1byteToShort(pData[7])) ;
			mRadarVedioView.mFrontLeftWide =  getRadar4Level(pData[6],2);
			
		//	mRadarVedioView.mRearRightMidWide =  GetRadarLevel_6(Util.get1byteToShort(pData[4])) ;
			 mRadarVedioView.mRearRightWide = getRadar4Level(pData[5],2);;
			mRadarVedioView.mFrontRightWide =  getRadar4Level(pData[2],2);
		//	mRadarVedioView.mFrontRightMidWide =  GetRadarLevel_6(Util.get1byteToShort(pData[5])) ;

			if (mbackCarStatus == START) {
				if (mRadarVedioView.getShow()) {// //更新
					mRadarVedioView.RefreshUpdata();
					//mRadarView.RefreshUpdata();
				}
			} else {
				if (mCanbusData.ismHaveRadar()) {
					if (mRadarView.getShow()) {
						//mRadarView.RefreshUpdata();
					}
					else if (!mRadarView.isManualClosed) {
						//mRadarView.RefreshWithoutTimeout();
					}
				}
				else {
					if (mRadarView.getShow()) {
					//	mRadarView.HideMsg();
					}
				}
			}
		}
		 
		private void ReadRearFrontRadarInfo(byte[] pData, int size) { 
			mRadarView.mRearLeft =  getRadar4Level(pData[2],2);
			mRadarView.mRearMidLeft =  getRadar4Level(pData[3],4);
			mRadarView.mRearMidRight =getRadar4Level(pData[4],4);
			mRadarView.mRearRight =  getRadar4Level(pData[5],2);
			
			mRadarVedioView.mRearLeft =  getRadar4Level(pData[2],2);
			mRadarVedioView.mRearMidLeft =   getRadar4Level(pData[3],4);
			mRadarVedioView.mRearMidRight =  getRadar4Level(pData[4],4);
			mRadarVedioView.mRearRight =  getRadar4Level(pData[5],2);
			
			int frontLeft = Util.get1byteToShort(pData[6]);
			int frontMidleft = Util.get1byteToShort(pData[7]);
			int frontMidRight = Util.get1byteToShort(pData[8]);
			int frontFrontRight = Util.get1byteToShort(pData[9]);
			
			mRadarView.mFrontLeft =  getRadar4Level(frontLeft,2) ;
			mRadarView.mFrontMidLeft =  getRadar4Level(frontMidleft,3) ;
			mRadarView.mFrontMidRight =  getRadar4Level(frontMidRight,3) ;
			mRadarView.mFrontRight =  getRadar4Level(frontFrontRight,2) ;
			
			mRadarVedioView.mFrontLeft =  getRadar4Level(frontLeft,2) ;
			mRadarVedioView.mFrontMidLeft =  getRadar4Level(frontMidleft,3) ;
			mRadarVedioView.mFrontMidRight =  getRadar4Level(frontMidRight,3) ;
			mRadarVedioView.mFrontRight =  getRadar4Level(frontFrontRight,2) ;

			if (mbackCarStatus == START) {
				if (mRadarVedioView.getShow()) {// //更新 
					mRadarVedioView.RefreshUpdata();
					//mRadarView.RefreshUpdata();
				}
			} else {
				if (mCanbusData.ismHaveRadar()) {
					if (mRadarView.getShow()) { 
						//mRadarView.RefreshUpdata();
					}
					else if (!mRadarView.isManualClosed) { 
						//mRadarView.RefreshWithoutTimeout();
					}
				}
				else {
					if (mRadarView.getShow()) { 
						//mRadarView.HideMsg();
					}
				}
			}
		}

		private int getRadar4Level(int data ,int level)
		{
			int temp_level=0;
			switch(level)
			{
			case 2:
				if(data==1)
				{
					temp_level=1;
				}else if(data==2)
				{
					temp_level=6;
				}
				break;
			case 3:
				if(data==1)
				{
					temp_level=1;
				}else if(data==2)
				{
					temp_level=4;
				}else if(data==3)
				{
					temp_level=7;
				}
				break;
			case 4:
				if(data==1)
				{
					temp_level=1;
				}else if(data==2)
				{
					temp_level=3;
				}else if(data==3)
				{
					temp_level=5;
				}else if(data==4)
				{
					temp_level=7;
				}
				break;
			case 7:
				if(data>0&data<8)
				{
					temp_level=data;
				} 
				break;
			case 8:
				if(data>0&data<9)
				{
					temp_level=data;
				} 
				break;
			}
			
			return temp_level;
		}
		
		@Override
		public void callBackSetClick(ISettingItem iSettingItem, int which) {
			// TODO Auto-generated method stub
			super.callBackSetClick(iSettingItem, which);
			if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_gm_private_language)))
			{ 
				item_language.setItemIndex(which);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 1);
			}else if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_haval_mirror))){
				item_mirror.setItemIndex(which);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 1); 
			}
		}
		
		private  ImageButton imgv=null;
		private LinearLayout layout_360_ctrl=null;
		class ChangAnRadarOnClick implements RadarOnClick{

			@Override
			public void OnClick(View v, int value, boolean fromUser) {
				// TODO Auto-generated method stub
				
				 byte [] cmdChange =new byte[4];
				 cmdChange[0]=(byte) 0x02;
				 cmdChange[1]=(byte) 0xFD;
				switch (v.getId()) {
				case R.id.crtl_360_front:
				{
					 cmdChange[2]=0x03;
					 cmdChange[3]=0x04; 
					 sendCmdToCan(cmdChange, cmdChange.length);
					 cmdChange=null;
				}
					break;
				case R.id.crtl_360_rear:
				{ 
					 cmdChange[2]=0x03;
					 cmdChange[3]=0x05; 
					 sendCmdToCan(cmdChange, cmdChange.length);
					 cmdChange=null;
				}
					break;
				case R.id.crtl_360_left:
				{ 
					 cmdChange[2]=0x03;
					 cmdChange[3]=0x06; 
					 sendCmdToCan(cmdChange, cmdChange.length);
					 cmdChange=null;
				}
					break;
				case R.id.crtl_360_right:
				{ 
					 cmdChange[2]=0x03;
					 cmdChange[3]=0x07; 
					 sendCmdToCan(cmdChange, cmdChange.length);
					 cmdChange=null;
				}
					break;
					
				case R.id.camera_close:
					handle360Video(false);
					break;
				default:
					break;
				}
				mHandler.removeMessages(DISMISS_ICON);
	       		mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
			}
		}
	private static final  int DIALOG_SHOW=1;
	private static final int DISMISS_ICON=2; 
	private static final int SHOW_RADAR=3;
	RelativeLayout relLayout=null;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch(msg.what)
		{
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
		
		  public Object getPageDataInfo() {
				return mEqDataInfo;
			    }
		  
		 class EqPageOnClick implements OnClickInterface{

				@Override
				public void onClick(View v) {
				    // TODO Auto-generated method stub
				    byte[] data = new byte[0x04];
				    data[0] = (byte) 0x02;
				    data[1] = (byte) 0xAD; 
				    
				    switch (v.getId()) {
				    case R.id.btn_treb_add: 
					if (mEqDataInfo.m_bTre >= 0x14) {
					    data[3] = (byte) 0x14;
					}
					else {
					    data[3] = (byte) (mEqDataInfo.m_bTre+1);
					}
					data[2] = 0x06;
					
					sendCmdToCan(data, data.length);
					break;
				    case R.id.btn_treb_sub: 
					if (mEqDataInfo.m_bTre <= 0) {
					    data[3] = 0;
					}
					else {
					    data[3] = (byte) (mEqDataInfo.m_bTre - 1);
					}
					data[2] = 0x06; 
					sendCmdToCan(data, data.length);
					break;
				    case R.id.btn_mid_add: 
					if (mEqDataInfo.m_bMid >= 0x14) {
					    data[3] = 0x14;
					}
					else {
					    data[3] = (byte) (mEqDataInfo.m_bMid  + 1);
					}
					data[2] = 0x05;
					
					sendCmdToCan(data, data.length);
					break;
				    case R.id.btn_mid_sub: 
					if (mEqDataInfo.m_bMid <= 0) {
					    data[3] = (byte) 0;
					}
					else {
					    data[3] = (byte) (mEqDataInfo.m_bMid- 1);
					}
					data[2] = 0x05;
					
					sendCmdToCan(data, data.length);
					break;
				    case R.id.btn_bass_add: 
					if (mEqDataInfo.m_bBass >= 0x14) {
					    data[3] = (byte) 0x14;
					}
					else {
					    data[3] = (byte) (mEqDataInfo.m_bBass  + 1);
					}
					data[2] = 0x04;
					
					sendCmdToCan(data, data.length);
					break;
				    case R.id.btn_bass_sub: 
					if (mEqDataInfo.m_bBass <= 0) {
					    data[3] = (byte) 0;
					}
					else {
					    data[3] = (byte) (mEqDataInfo.m_bBass - 1);
					}
					data[2] = 0x04;
					
					sendCmdToCan(data, data.length);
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
					data[3] = 0x01;
					/*if (mEqDataInfo.m_bCurrVol >= 39) {
					    data[3] = 39;
					}
					else {
					    data[3] = (byte) (mEqDataInfo.m_bCurrVol + 1);
					}*/
//					Log.i(TAG, "vol "+mEqDataInfo.m_bCurrVol );
					sendCmdToCan(data, data.length);
					break;
				    case R.id.btn_vol_sub: 
					data[2] = 0x01;
					data[3] = (byte)0xFF;
					/*if (mEqDataInfo.m_bCurrVol <= 0) {
					    data[3] = 0;
					} else {
					    data[3] = (byte) (mEqDataInfo.m_bCurrVol - 1);
					}*/
//					Log.i(TAG, "vol "+mEqDataInfo.m_bCurrVol );
					sendCmdToCan(data, data.length);
					break;
				    case R.id.tv_SurroundSound: 
				  	data[2] = 0x08;
				  	data[3] = (byte) ((mEqDataInfo.m_bSurroundSound + 1) % 2);
				  	sendCmdToCan(data, data.length);
				  	break;
				    case R.id.btn_speed_add: 
				  	data[2] = 0x07;
				  	if (mEqDataInfo.m_bSpeedOfLinkage >= 3) {
				  	    data[3] = 3;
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
	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] airArr=new byte[4];
		airArr[0]=0x02;
		airArr[1]=0x3D;
		airArr[2]=0x00;
		airArr[3]=0x00;
		switch (v.getId()){
			case R.id.air_set_left_heat:
				airArr[2]=0x11;
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					airArr[3]=0x01;
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					airArr[3]=0x00;
				}
				break;
			case R.id.air_set_right_heat:
				airArr[2]=0x12;
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					airArr[3]=0x01;
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					airArr[3]=0x00;
				}
				break;
			case R.id.air_set_left_chair_wind:
				airArr[2]=0x17;
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					airArr[3]=0x01;
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					airArr[3]=0x00;
				}
				break;
			case R.id.air_set_right_chair_wind:
				airArr[2]=0x18;
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					airArr[3]=0x01;
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					airArr[3]=0x00;
				}
				break;
		} if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(airArr,airArr.length);
			airArr=null;
		}
		return super.callBackOnTouch(v, event);
	}
	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key){
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
				sendStringCmd("046d1501ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
				sendStringCmd("046d1500ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
				sendStringCmd("046d0601ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
				sendStringCmd("046d0600ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
				sendStringCmd("046d0301ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
				sendStringCmd("046d0300ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
				sendStringCmd("046d0201ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
				sendStringCmd("046d0200ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
				sendStringCmd("046d0501ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
				sendStringCmd("046d0500ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
				sendStringCmd("046d0401ffff");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
				sendStringCmd("046d0400ffff");
				break;
			case VoiceCtrlContants.AIR_OPEN_AIR:
				if(mServiceContext != null) {
					dealAirSet();
				}
				if(air_obj.getPowerFlag() != 1){
					sendStringCmd("023d0101");
					sendStringCmd("023d0100");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR:
				if(air_obj.getPowerFlag() != 0){
					sendStringCmd("023d0101");
					sendStringCmd("023d0100");
				}
				break;
			case VoiceCtrlContants.AIR_OPEN_AC:
				if(air_obj.getACFlag() != 1) {
					sendStringCmd("023d0201");
					sendStringCmd("023d0200");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_AC:
				if(air_obj.getACFlag() != 0) {
					sendStringCmd("023d0201");
					sendStringCmd("023d0200");
				}
				break;
			case VoiceCtrlContants.AIR_FAN_ADD:
				sendStringCmd("023d0b01");
				sendStringCmd("023d0b00");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC:
				sendStringCmd("023d0c01");
				sendStringCmd("023d0c00");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
				sendStringCmd("023d0d01");
				sendStringCmd("023d0d00");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
				sendStringCmd("023d0e01");
				sendStringCmd("023d0e00");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
				sendStringCmd("023d0f01");
				sendStringCmd("023d0f00");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
				sendStringCmd("023d1001");
				sendStringCmd("023d1000");
				break;
			case VoiceCtrlContants.AIR_OPEN_AUTO:
				if(air_obj.getAutoMode() != 1) {
					sendStringCmd("023d0401");
					sendStringCmd("023d0400");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_AUTO:
				if(air_obj.getAutoMode() != 0) {
					sendStringCmd("023d0401");
					sendStringCmd("023d0400");
				}
				break;
			case VoiceCtrlContants.AIR_INNER_CYCLE:
				if(air_obj.getCycleMode() != 1) {
					sendStringCmd("023d0701");
					sendStringCmd("023d0700");
				}
				break;
			case VoiceCtrlContants.AIR_OUT_CYCLE:
				if(air_obj.getCycleMode() != 2) {
					sendStringCmd("023d0701");
					sendStringCmd("023d0700");
				}
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
				if(air_obj.getFrontDisFog() != 1) {
					sendStringCmd("023d0501");
					sendStringCmd("023d0500");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
				if(air_obj.getFrontDisFog() != 0) {
					sendStringCmd("023d0501");
					sendStringCmd("023d0500");
				}
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
				if(air_obj.getRearDisFog() != 1) {
					sendStringCmd("023d0601");
					sendStringCmd("023d0600");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
				if(air_obj.getRearDisFog() != 0) {
					sendStringCmd("023d0601");
					sendStringCmd("023d0600");
				}
				break;
			case VoiceCtrlContants.AIR_OPEN_DUAL:
				if(air_obj.getDual() != 1) {
					sendStringCmd("023d2901");
					sendStringCmd("023d2900");
				}
				break;
			case VoiceCtrlContants.AIR_CLOSE_DUAL:
				if(air_obj.getDual() != 0) {
					sendStringCmd("023d2901");
					sendStringCmd("023d2900");
				}
				break;
			case VoiceCtrlContants.AIR_WIND_MODE:
				sendStringCmd("023d1501");
				sendStringCmd("023d1500");
				break;
			case VoiceCtrlContants.AIR_PALL_WIND_MODE:
				sendStringCmd("023d1a01");
				sendStringCmd("023d1a00");
				break;
			case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
				sendStringCmd("023d1b01");
				sendStringCmd("023d1b00");
				break;
			case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
				sendStringCmd("023d1d01");
				sendStringCmd("023d1d00");
				break;
			case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
				sendStringCmd("023d1c01");
				sendStringCmd("023d1c00");
				break;

		}
	}
}
