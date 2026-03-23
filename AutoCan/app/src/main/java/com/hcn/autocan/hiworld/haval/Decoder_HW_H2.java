/**
 * 
 */
package com.hcn.autocan.hiworld.haval;
import java.io.UnsupportedEncodingException;
import com.hcn.common.*;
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
import com.hcn.autocan.hiworld.gm.setting.MyContants; 
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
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
public class Decoder_HW_H2 extends CanDataBaseDecorder{

	private String TAG=MyContants.TAG+"haval-->";
	protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
	/**
	 * @param mContext
	 */
	 private  CanData_Haval mCanbusData;
		int [] AIR_INVISIBLE_ID= { 
				R.id.air_set_ac_max,
				R.id.air_set_auto,
				R.id.air_set_dual,
				R.id.air_set_back_heat,
				R.id.air_set_ion,
				R.id.air_set_left_heat,
				R.id.air_set_right_heat,
				R.id.air_set_wind_up,
		};
		 
		int [] VISIBLE_ID= {
				R.id.air_set_wind_pall_down,
				R.id.air_set_wind_up_down
				
		};
		private RadarOnClick mRadarOnClick = null;
		
		int[][] Menu = { 
				{ R.drawable.can_air, R.string. main_carAir }, 
				{ R.drawable.can_info, R.string. main_carinfo }, 
				}; 
		
		int[][] Menu_360 = { 
				{ R.drawable.can_air, R.string. main_carAir }, 
				{ R.drawable.can_info, R.string. main_carinfo }, 
				//{ R.drawable.can_panorama, R.string. panoram }, 
				}; 
	
		public int[][] getMainMenuItemData() {  
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H2_360
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2_360) {
				return Menu_360;
			}
			return Menu;
		}
		
	public Decoder_HW_H2(Context mContext) {
		super(mContext);
		air_obj=new AIR();
 	    air_obj.setInvisibleID(AIR_INVISIBLE_ID); 
 	    air_obj.setVisibleID(VISIBLE_ID);
	    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
	     
	    mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        
    	if (mCanbusData == null) {
			mCanbusData = new CanData_Haval();
		}
    	
    	// 带全景车型 不显示雷达。
  	   if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H2_360
	   		|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2_360)  {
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
 	            		
 	            		layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl_haval);
 	            		layout_360_ctrl.setVisibility(View.VISIBLE); 
 	            		
 	 					layout_360_ctrl=null; 
 	 					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
 	 					camera_close.setVisibility(View.VISIBLE );
 	 					camera_close=null;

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
	 private byte [] pannelArr=null;
	 private byte [] airArr=null;
	 private byte [] knobArr=null;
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
			if(!Util.checkDiff(pData,pannelArr,pData[0],2))
			{
				return false;
			}
			pannelArr=pData;
			release_type=2;
			if((pData[3] & 0xff) != 0){  //01短按，02长按
				panelClick(pData[2] & 0xFF);
				press_type=2;
			}else if((pData[3] & 0xff) == 0){
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;
		case 0x22:
			if(!Util.checkDiff(pData,knobArr,pData[0],2))
			{
				return false;
			}
			knobArr=pData; 
			 ReadKnob(pData, size);
			break;
		case 0x31:
			if(!Util.checkDiff(pData,airArr,pData[0],2))
			{
				return false;
			}
			ReadAirInfo(pData, size);
			airArr=pData; 
			 mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			  NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x32:
			ReadCarMsg(pData, size);
			break;
		case 0x41:
			ReadRadarInfo(pData, size);
			break;
		case (byte) 0xF0:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case (byte) 0xE8:
			if(AutoCanBusType.eCBT_HW_HAVAL_H2_360==CanApp.getCanBusType()
			|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2_360) {
			Read360Info(pData, size);
			}
			break;
		}
		
		return false;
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
		
		float gear_temp=Util.floatCutOne(Util.get1byteToShort(pData[14])-40);
		mCanbusData.setGear_temp(gear_temp);
		 
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		  NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	int right_video_save=0;
	private void Read360Info(byte[] pData, int size) {
		// TODO Auto-generated method stub 
		mCanbusData.setSet_360(pData[5]);
		
		if(right_video_save!=pData[4])
		{
		ReadRightVideo(pData, size); 
		}
		right_video_save=pData[4];
	}

	int old_knob=0;
	private void ReadKnob(byte[] pData, int size) {
		// TODO Auto-generated method stub
		
	 switch(pData[2])
	 {
	 case 1:
		 if(pData[3]-old_knob>0)
		 { 
			 old_knob=Math.abs(pData[3]-old_knob);
			 goToOffset(old_knob,  OpandoraKeyIndex.KEY_VOL_ADD);
		 } else if(pData[3]-old_knob<0)
		 {
			 old_knob=Math.abs(pData[3]-old_knob);
			 goToOffset(old_knob ,  OpandoraKeyIndex.KEY_VOL_DEC);
		 }
		 
		 break; 
	 case 2: 
	 case 3: 
	 case 4: 
	 case 5:
		 //正旋 
		 if(pData[3]-old_knob>0){
			 old_knob=Math.abs(pData[3]-old_knob);
			 		 goToOffset(old_knob,  OpandoraKeyIndex.KEY_SMART_CCW);
		 }
		  else if(pData[3]-old_knob<0)
		 { 
			  old_knob=Math.abs(pData[3]-old_knob);
			 		 goToOffset(old_knob,  OpandoraKeyIndex.KEY_SMART_CW);
		 }
		 break;
		 
	 }
	 old_knob=pData[3];	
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
	             case 0x01:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
	            	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x02:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
	            	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x03:
	              	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
	            	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x2C:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
	            	 break;
	             case 0x3F:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
	            	 break;
	             case 0x43:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
	            	 break;
	             case 0x47:
	            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
        			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
		        	 {
		        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
		        	 }else
		        	 {
		        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
		        	 }
	            	 break;
	             case 0x48:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
	            	 break;
	             case 0x49:
					 mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_BAND;
	            	 break;
	             case 0x4A:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
	            	 break;
	             case 0x4B:
	             	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2
						 || CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2_H
						 || CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2_360)  {
						if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
								BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
							mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
						} else {
							mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
						}
					}else {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
					}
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
		mRadarVedioView.mRearLeft = getRadarLevelFormDis4Four(pData[2]);
		mRadarVedioView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
		mRadarVedioView.mRearMidRight =getRadarLevelFormDis(pData[4]);
		mRadarVedioView.mRearRight =getRadarLevelFormDis4Four(pData[5]);
		mFrontRadarView.mRearLeft = getRadarLevelFormDis4Four(pData[2]);
		mFrontRadarView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
		mFrontRadarView.mRearMidRight =getRadarLevelFormDis(pData[4]);
		mFrontRadarView.mRearRight =getRadarLevelFormDis4Four(pData[5]);
		  
		if(pData[12]==1)
		{
			mCanbusData.setShow_radar(1);
		}else 	if(pData[12]==2)
		{
			mCanbusData.setShow_radar(0);
		}
		
		radar_Handler.sendEmptyMessage(SHOW_RADAR);
		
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
			private int getRadarLevelFormDis(int data){
				int radarData = 0;
				radarData=data&0xff;
				int level=0;
			    if(radarData==0)
			    {
			    	level=8;
			    }else 
			    {
			    	level=8-radarData;
			    }
			    Log.i(TAG, "level "+level);
				return level;
			}
			
			
			private int getRadarLevelFormDis4Four(int data){
				int radarData = 0;
				radarData=data&0xff;
				int level=0;
			    if(radarData==0)
			    {
			    	level=8;
			    }else if(radarData==1) 
			    {
			    	level= 7;
			    }else if(radarData==2) 
			    {
			    	level= 4;
			    }else if(radarData==3)
			    {
			    	level= 1;
			    }
			    Log.i(TAG, "level "+level);
				return level;
			}


	/**
	 * @param pData
	 * @param size
	 */ 
	int  old_outdoor_data=0;
	int temp_unit=1;
	private void ReadAirInfo(byte[] pData, int size) { 
		 
		air_obj.airPower(Util.getData(pData[2],6,6)); 
//		air_obj.ACMax(Util.getData(pData[2],5,5));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.AC(Util.getData(pData[2],0,1)); 
	 
		air_obj.autoMode(Util.getData(pData[3], 3, 3));
		  if(Util.getData(pData[3],4,4)==0) 
		  {
			  air_obj.cycleMode(1); 
		  }else    if(Util.getData(pData[3],4,4)==1)
		  {
			  air_obj.cycleMode(2); //内 
		  }  
		  
		air_obj.frontDisFog(Util.getData(pData[4],4,4));
		air_obj.rearDisFog(Util.getData(pData[4],5,5));   
		
		air_obj.windMode(dealWindMode( pData[6]));
		air_obj.windLevelMax(8);
		air_obj.windLevel( pData[7] ); 
		
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H2_H
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H2_360
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2_H
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2_360)
		{
		 if((pData[8]&0xFF) == 0x00){
			 air_obj.setLeftTemp( "LOW"); 
	        }else if((pData[8]&0xFF) == 0xFF){
	        	 air_obj.setLeftTemp( "HI"); 
	        }else{  
	        	float   temp=  (float) (Util.get1byteToShort(pData[8]));
	        		 air_obj.setLeftTemp( ""+temp+"℃");  
	        }
		 
	        if((pData[9]&0xFF) == 0x00) {
	       	 air_obj.setRightTemp( "LOW"); 
	        }else if((pData[9]&0xFF) == 0xFF){
	       	 air_obj.setRightTemp( "HI"); 
	        }else{
	        	float   temp=  (float) (Util.get1byteToShort(pData[9]));
	        	air_obj.setRightTemp( ""+temp+"℃");   
	        }
		}
		
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H2
		|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2) {
			 if((pData[8]&0xFF) == 0x00){
				 air_obj.setLeftTemp( "LOW"); 
		        }else if((pData[8]&0xFF) == 0xFF){
		        	 air_obj.setLeftTemp( "HI"); 
		        }else{  
		        	int   level=   (Util.get1byteToShort(pData[8]));
		        		 air_obj.setLeftTemp( ""+level+getStr(R.string.hw_haval_air_level));  
		        }
			 
		        if((pData[9]&0xFF) == 0x00) {
		       	 air_obj.setRightTemp( "LOW"); 
		        }else if((pData[9]&0xFF) == 0xFF){
		       	 air_obj.setRightTemp( "HI"); 
		        }else{
		        	int   level=    (Util.get1byteToShort(pData[9]));
		        	air_obj.setRightTemp( ""+level+getStr(R.string.hw_haval_air_level));   
		        }
			
		}
		
	        float outdoorTemp=(Util.get1byteToShort(pData[13])*0.5f-40);
	        int outdoorData=Util.get1byteToShort(pData[13]);
	        if(outdoorData!=old_outdoor_data)
	        {
	        	mCanbusData.outdoortemp = String.format("%.1f", outdoorTemp)
	                    + mServiceContext.getString(R.string.Centigrade);
	       	 mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			  NotifyUI(mCanbusData, pData[1]);
			  old_outdoor_data=outdoorData;
			  return;
	        }
	    if(Util.isPort()){
	    	if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>=0)
					&&CanApp.air_show) { 
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}	
	    }else{
	    	if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>0)
					&&CanApp.air_show) { 
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}	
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
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2
						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2_H
						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2_360) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
            	break;
            case 0x0C:
            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
            	break;
              case 0x0D://下一曲，菜单右
                   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                  break;
            case 0x0E://上一曲，菜单左
                 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0A:// 
               // mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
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
		case 0x02:
			return MyContants.WM_UP;  
		case 0x03:
			return MyContants.WM_DOWN; 
		case 0x04:
			return MyContants.WM_UP_DOWN; 
		case 0x05:
			return MyContants.WM_PARALLEL_DOWN; 
		case 0x06:
			return MyContants.WM_PARALLEL; 
		case 0x07:
			return MyContants.WM_UP_PARALLEL;
		case 0x0A:
			return MyContants.WM_UP_PARALLEL_DOWN;
			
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
	 * @param dataH
	 */
    private void readAngleInfo(byte dataH,byte dataL) { 
    	
    	if(mCanbusData.getRightVideo()==1)
		{
			 CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
			 return ;
		}
    	
    	
    	int eps = 0;
		int direction = 0;
		eps =(int) (( (dataH&0xff)*256+Util.get1byteToShort(dataL)) *0.1);
		
    	if(Util.getData(dataH, 7, 7)==1) {
    		direction = 1;
    	    eps=-(6000-eps);
    	    eps=eps/10;
    	    eps=(55-eps);
    	}else {
    		direction = -1;
    		eps=eps/10;
    	}  
    	if(eps>=54) {
    		eps=54;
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
	
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		 byte cmdByte[] = new byte[4];
		 cmdByte[0]=(byte) 0x02;
		 cmdByte[1]=(byte) 0x3D;
		 cmdByte[2]=0x00;
		 cmdByte[3]=0x00; 
		switch(v.getId())
		{ 
		case R.id.air_set_air_off_on:
			  if(event.getAction()==MotionEvent.ACTION_UP)
				{ 
				  cmdByte[2]=0x01;
					cmdByte[3]=0x00; 
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					  cmdByte[2]=0x01;
						cmdByte[3]=0x01; 
					}
			  
				break;
				
		case R.id.air_set_ac: 
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x02;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x02;
					cmdByte[3]=0x01; 
				}
			break; 
		case R.id.air_set_fornt_heat:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x05;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x05;
					cmdByte[3]=0x01; 
				}
			break;
			 
		case R.id.air_set_cycle_btn: 
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x07;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x07;
					cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_wind_down: 
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x1D;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x1D;
					cmdByte[3]=0x01; 
				}
			break;
	case R.id.air_set_wind_palle: 
		if(event.getAction()==MotionEvent.ACTION_UP)
		{ 
		  cmdByte[2]=0x1A;
			cmdByte[3]=0x00; 
		} else if(event.getAction()==MotionEvent.ACTION_DOWN)
		{ 
			  cmdByte[2]=0x1A;
				cmdByte[3]=0x01; 
			}
		break;
	case R.id.air_set_wind_up:   
		if(event.getAction()==MotionEvent.ACTION_UP)
		{ 
			cmdByte[2]=0x1B;
 			cmdByte[3]=0x00; 
		} else if(event.getAction()==MotionEvent.ACTION_DOWN)
		{ 
				cmdByte[2]=0x1B;
 				cmdByte[3]=0x01; 
			}
		break;
	case R.id.air_set_fan_add: 
		if(event.getAction()==MotionEvent.ACTION_UP)
		{ 
		  cmdByte[2]=0x0B;
			cmdByte[3]=0x00; 
		} else if(event.getAction()==MotionEvent.ACTION_DOWN)
		{ 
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
		case R.id.air_set_wind_pall_down:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x1B;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x1B;
					cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_wind_up_down:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x1C;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x1C;
					cmdByte[3]=0x01; 
				}
			break;
		}
		if(event.getAction()!=MotionEvent.ACTION_MOVE)
		{
		sendCmdToCan(cmdByte,cmdByte.length); 
		cmdByte=null;
		}
		 
		return super.callBackOnTouch(v, event);
	}	

	 private  ImageButton imgv=null;
		private LinearLayout layout_360_ctrl=null;
			class ChangAnRadarOnClick implements RadarOnClick{
				@Override
				public void OnClick(View v, int value, boolean fromUser) {
					 byte [] cmdChange =new byte[4];
					 cmdChange[0]=0x02;
					 cmdChange[1]=(byte) 0xF2;
					 cmdChange[2]=0x00;
					 cmdChange[3]=0x00; 
					 
					switch (v.getId()) {
				 
					case R.id.crtl_360_rear_haval:
					{
						 cmdChange[2]=0x0A;
						 cmdChange[3]=0x01; 
						 sendCmdToCan(cmdChange, cmdChange.length);
						 cmdChange=null;
						 Button temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear_haval);
							temp.setBackground(CanApp.GetInstance().getApplicationContext().getResources().getDrawable(R.drawable.haval_rear_down));
							temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_ce_haval);
							temp.setBackground(CanApp.GetInstance().getApplicationContext().getResources().getDrawable(R.drawable.haval_ce));
							temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vertical_haval);
							temp.setBackground(CanApp.GetInstance().getApplicationContext().getResources().getDrawable(R.drawable.haval_vertical));
							temp=null;
					}
						break;
					case R.id.crtl_360_ce_haval:
					{ 
						 cmdChange[2]=0x0A;
						 cmdChange[3]=0x02; 
						 sendCmdToCan(cmdChange, cmdChange.length);
						 cmdChange=null;
						 
						 Button temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear_haval);
							temp.setBackground(CanApp.GetInstance().getApplicationContext().getResources().getDrawable(R.drawable.haval_rear));
							temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_ce_haval);
							temp.setBackground(CanApp.GetInstance().getApplicationContext().getResources().getDrawable(R.drawable.haval_ce_down));
							temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vertical_haval);
							temp.setBackground(CanApp.GetInstance().getApplicationContext().getResources().getDrawable(R.drawable.haval_vertical));
							temp=null;
					}
						break;
					case R.id.crtl_360_vertical_haval:
					{ 
						 cmdChange[2]=0x0A;
						 cmdChange[3]=0x03; 
						 sendCmdToCan(cmdChange, cmdChange.length);
						 cmdChange=null;
						 
						 Button temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear_haval);
							temp.setBackground(CanApp.GetInstance().getApplicationContext().getResources().getDrawable(R.drawable.haval_rear));
							temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_ce_haval);
							temp.setBackground(CanApp.GetInstance().getApplicationContext().getResources().getDrawable(R.drawable.haval_ce));
							temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vertical_haval);
							temp.setBackground(CanApp.GetInstance().getApplicationContext().getResources().getDrawable(R.drawable.haval_vertical_down));
					}
						break;
				 
					case R.id.camera_close:
						cmdChange[2]=0x06;
						cmdChange[3]=0x00;
						sendCmdToCan(cmdChange, cmdChange.length);
						handle360Video(false);
						break;
					default:
						break;
					}
					mHandler.removeMessages(DISMISS_ICON);
		       		mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
				}
			}

	private static final int DISMISS_ICON=2;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch(msg.what)
		{
			case DISMISS_ICON:
				layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl_haval);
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
					byte []srcCmd=new byte[5];  
					srcCmd[0] = (byte) 0x03;
					srcCmd[1] = (byte) 0xB5;  
				   srcCmd[2]=(byte) time.hour;
				   srcCmd[3]=(byte) time.minute;
				   srcCmd[4]=(byte) time.second; 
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
			mCanbusData.setRightVideo(pData[4]);
			Log.i(TAG,"right video "+mCanbusData.getRightVideo());
			if(mCanbusData.getRightVideo()==1) //打开右视
			{
			    handleRightVideo(true);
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

	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity,imageID);
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if (imageID == R.drawable.can_info) {
			 canActivity.switchFragment(CarInfoFragment_haval.class.getName());
		}
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H2_360
			||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18H2_360) {
			if (imageID == R.drawable.can_panorama){
				byte [] cmdChange =new byte[4];
				cmdChange[0]=0x02;
				cmdChange[1]=(byte) 0xF2;
				cmdChange[2]=0x06;
				cmdChange[3]=0x01;
				sendCmdToCan(cmdChange, cmdChange.length);
				handle360Video(true);
				 
			}
		}
	}

}
