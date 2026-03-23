package com.hcn.autocan.raise.HaiMaM8;

/**
 * 
 */ 
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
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
import com.hcn.util.Util;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout; 

/**
 * @author lhr
 *2018-08-24
 */
public class HaiMa_Decoder_Young_R extends CanDataBaseDecorder{

	/**
	 * @param mContext
	 */
	String TAG=MyContants.TAG+"haima_young ->";
	int[][] Menu = {
			 { R.drawable.can_setting, R.string.main_canset }, 
			{ R.drawable.can_air, R.string. main_carAir },  
			{ R.drawable.can_panorama, R.string. panoram }, 
			//{ R.drawable.can_power_n, R.string. main_power },  
			}; 
	int [] AIR_INVISIBLE_ID= { 
			R.id.air_set_ac_max,  
			R.id.air_set_ion,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up,
			R.id.air_set_dual,
//			R.id.air_set_back_heat,
//			R.id.air_set_fornt_heat
	};
	 
	int [] VISIBLE_ID= { 
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_down,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_mode,
	};
    private FrontRadarWindow mFrontRadarView = null;
    protected CanAirWindowDisp mAirView = null;   
    private CanbusData_M8 mCanbusData;   
    private IAir air_obj;    
    private RadarOnClick mRadarOnClick = null;     
    
    public void OnItemClickCanMenuFragment(CanActivity canActivity,int imageID) {
	    if (canActivity == null) {
	      return;
	     }
	     if(imageID == R.drawable.can_air)
	     {
	         canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
	       }else  if(imageID == R.drawable.can_setting)
		     {
		         canActivity.switchFragment(HW_SettingFragmet.class.getName());
		       }else if( imageID == R.drawable.can_panorama) {
	    	    sendStringCmd("8B0101");
				 
				handle360Video(true);
	       }
	  }
    
	public HaiMa_Decoder_Young_R(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		mCanbusData=(CanbusData_M8) getCanbusData();
		
	    air_obj=new AIR(); 
	    air_obj.setVisibleID(VISIBLE_ID);
        air_obj.setInvisibleID(AIR_INVISIBLE_ID); 
        
	    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
	    mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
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
    	      		btn_temp.setVisibility(View.VISIBLE );
    	      		btn_temp.setText(R.string.raz_chAn_cam_front);
    	      	  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(150,60); 
    	      	  if(Util.getProp("persist.sys.hcnport", "0").equals("1")) {
    	      		 lp.topMargin=350;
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
    	 		      	 
    	        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
    	        btn_temp.setVisibility(View.GONE );
	      		
    	      	 btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
    	      	btn_temp.setVisibility(View.VISIBLE );
    	      	btn_temp.setText(R.string.raz_chAn_cam_right);
    	      	 
    	     	 btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
    	     	 
    	     	btn_temp.setText(R.string.rs_hm_assist_line_close);
    	     	if(mCanbusData.getAssist_line()==1) {
    	     		btn_temp.setText(R.string.rs_hm_assist_line_open);
    	     	}else {
    	     		btn_temp.setText(R.string.rs_hm_assist_line_close);
    	     	}
    		      btn_temp.setVisibility(View.VISIBLE );
    		      	
        		btn_temp=null;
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
          	
          	 initSetting();
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		sendStringCmd("90017F");
		sendStringCmd("900140");
		sendStringCmd("900123");
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if(mCanbusData==null)
		{
			 mCanbusData= new CanbusData_M8();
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
		case 0x21:
			ReadKeyInfo(pData, size);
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
//		case 0x22:
//			ReadRearRadar(pData, size);
//			break;
//		case 0x23:
//			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BAIC_BJ20) {
//				ReadFrontRadarBJ20(pData, size);
//			}else {
//			ReadFrontRadar(pData, size);
//			}
//			break; 
		case 0x28:
			ReadDoorInfo(pData, size);
			break;
//		case 0x25:
//			ReadRadarMute(pData, size);
//			break;
		case 0x50:
			Read360Info(pData, size);
			break;
		case 0x29: 
			readAngleInfo(pData); 
			break;
		case 0x40:
			ReadSettingInfo(pData, size);
			break;
		case 0x7F:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		}
		return false;
	}
	
	 
	
	private void ReadSettingInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		item_rs_hm_line_out.setItemIndex(Util.getData(pData[3], 7, 7));
		mCanbusData.setFollow_home(Util.getData(pData[2], 7, 7));
		mCanbusData.setFollow_home_time(Util.getData(pData[2], 0, 6));
		item_follow_home_time.setShowValue(""+mCanbusData.getFollow_home_time()+"s");
		Log.i(TAG, "home time "+mCanbusData.getFollow_home_time());
		Log.i(TAG, "home  "+mCanbusData.getFollow_home());
		 if(mCanbusData.getFollow_home()==1) {
			 item_follow_home.setShowValue(getStr(R.string.hw_gm_open));
		 }else {
			 item_follow_home.setShowValue(getStr(R.string.hw_gm_close));
		 }
		 initSetting();
		 mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		  NotifyUI(mCanbusData, pData[1]);
	
	}
	public ArrayList<IMenuItem> getMenuItemList()
	{
		return allMenu;
	}
	
		ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>(); 
		ISettingItem item_rs_hm_line_out =null; 
		ISettingItem item_follow_home=null;
		ISettingItem item_follow_home_time=null;
	 String rs_hm_line_out[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		 ,{"80020200","80020201" }};
	 
	 Object follow_home[][]=
		 {{R.string.hw_gm_close} 
		 , {"000000"  }};
	 Object follow_home_time[][]=
		 {{"0"} 
		 , {"000000"  }};
	 ArrayList<ISettingItem> settingList=new ArrayList<ISettingItem>();
		IMenuItem menuSetting =new MenuItem();
		
	
	private void initSetting() {
		// TODO Auto-generated method stub
		if(item_rs_hm_line_out==null) {
			 item_rs_hm_line_out =new SettingItem(); 
			 item_follow_home=new SettingItem();
			 item_follow_home_time=new SettingItem();
			
		}
		 item_rs_hm_line_out.setItemTitle(getStr(R.string.rs_hm_line_out ));
			item_rs_hm_line_out.setItemDialogStr(rs_hm_line_out);
			
			item_follow_home.setItemDialogObject(follow_home);
			item_follow_home.setItemTitleRid(R.string.rs_hm_follow_home);
			item_follow_home.setItemTitle(getStr(R.string.rs_hm_follow_home));
			item_follow_home.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
			 if(mCanbusData.getFollow_home()==1) {
				 item_follow_home.setShowValue(getStr(R.string.hw_gm_open));
			 }else {
				 item_follow_home.setShowValue(getStr(R.string.hw_gm_close));
			 }
			
			item_follow_home_time.setItemDialogObject(follow_home_time);
			item_follow_home_time.setItemTitleRid(R.string.rs_hm_follow_home_time);
			item_follow_home_time.setItemTitle(getStr(R.string.rs_hm_follow_home_time));
			item_follow_home_time.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
			item_follow_home_time.setShowValue(""+mCanbusData.getFollow_home_time()+"s");
			item_follow_home_time.setUnit("s");
		
		settingList.clear();
		settingList=addToSettingItem(settingList, item_rs_hm_line_out);
		settingList=addToSettingItem(settingList, item_follow_home);
		settingList=addToSettingItem(settingList, item_follow_home_time);
		menuSetting.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
		menuSetting.setSettingItem(settingList);
		
		allMenu=addToMenu(allMenu, menuSetting);
	}
	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickLeft(iSettingItem);   
		byte cmdArr[]=new byte[4];
		cmdArr[0]=(byte) 0x80;
		cmdArr[1]=0x02;
		cmdArr[2]=0x01;
		cmdArr[3]=0x00; 
		if(iSettingItem.getItemTitle().equals(getStr(R.string.rs_hm_follow_home_time))) {
			int showValue=0;
			Log.i(TAG, "home time call back");
			 showValue=mCanbusData.getFollow_home_time();
			 showValue=showValue-1;
			 if(showValue<=0) {
				 showValue=0;
			 }  
					cmdArr[3]=(byte) (mCanbusData.getFollow_home()<<7|(byte) showValue); 
					item_follow_home_time.setShowValue(""+showValue+"s");
					sendCmdToCan(cmdArr, cmdArr.length);
					cmdArr=null;
		} else  if(iSettingItem.getItemTitle().equals(getStr(R.string.rs_hm_follow_home))) {
			if(mCanbusData.getFollow_home()==0) {
				return;
			}
			mCanbusData.setFollow_home(mCanbusData.getFollow_home()-1); ;
			cmdArr[3]=(byte) (mCanbusData.getFollow_home()<<7|mCanbusData.getFollow_home_time());
			item_follow_home.setShowValue(getStr(R.string.hw_gm_close));
			sendCmdToCan(cmdArr, cmdArr.length);
			cmdArr=null;
		}
		
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}
	
	
	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickRight(iSettingItem);  
		int showValue=0;
		byte cmdArr[]=new byte[4];
		cmdArr[0]=(byte) 0x80;
		cmdArr[1]=0x02;
		cmdArr[2]=0x01;
		cmdArr[3]=0x00; 
		if(iSettingItem.getItemTitle().equals(getStr(R.string.rs_hm_follow_home_time))) {  
			Log.i(TAG, "real "+item_follow_home_time.getShowValue());
			 showValue=mCanbusData.getFollow_home_time();;
			 showValue=showValue+1; 
			 Log.i(TAG, "show value in right home time "+showValue);
			 if(showValue>60) {
				 showValue=60;
			 } 
						cmdArr[3]=(byte) (mCanbusData.getFollow_home()<<7|showValue); 
						item_follow_home_time.setShowValue(""+(showValue+"s"));
						sendCmdToCan(cmdArr, cmdArr.length);
						cmdArr=null;
		} else  if(iSettingItem.getItemTitle().equals(getStr(R.string.rs_hm_follow_home))) {
			if(mCanbusData.getFollow_home()==1) {
				return;
			}
			mCanbusData.setFollow_home(mCanbusData.getFollow_home()+1); ;
			cmdArr[3]=(byte) (mCanbusData.getFollow_home()<<7|mCanbusData.getFollow_home_time());
			item_follow_home.setShowValue(getStr(R.string.hw_gm_open));
			sendCmdToCan(cmdArr, cmdArr.length);
			cmdArr=null;
		}  
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}
	private void Read360Info(byte[] pData, int size) {
		// TODO Auto-generated method stub
		mCanbusData.setAssist_line(Util.getData(pData[3], 6, 6));
		updateRadarViewStatus();
		if(Util.getData(pData[2], 7, 7)==1) {
			  handle360Video(true);
		}else {
			  handle360Video(false);
		}
	}

	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 * @param pData
	 */
	  private void readAngleInfo(byte[] pData) {
		  
		  int eps =Util.get2byteToInt(pData[2], pData[3]);
		  eps=eps-0x1E40;
		  eps=eps/100;
 		  int direction =1;
 		  if(eps>0) {
 			 direction=1;
 		  }else {
 			 direction=-1;
 			eps=-eps;
 		  } 
		 
 		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	    }
	   
	//车门数据有变化才刷新
			int old_door_data;
			private void ReadDoorInfo(byte[] pData, int size)
			{
				//mDoorView.mFront=Util.getData(pData[2],2,2);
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
			private void ReadFrontRadarBJ20(byte[] pData, int size) {  
				mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
				mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[2]);
				mRadarVedioView.mFrontMidRight = getRadarLevel(pData[5]);
				mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
				mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
				mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[2]);
				mFrontRadarView.mFrontMidRight =getRadarLevel(pData[5]);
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
					level = 1;
				} else if(radarData==2 ){
					level = 3;
				} else if( radarData==3){
					level = 5;
				} else if( radarData==4){
					level = 7;
				} else{
					level = 8;
				}
				return level;
			}
			 

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadKeyInfo(byte[] pData, int size) {
		release_type=1;
		if((pData[3] & 0xff) == 1){
			press_type=1;
			handleSWCPress(pData[2] & 0xFF);
		}else if((pData[3] & 0xff) == 0){
			handleSWCRelease(mCurrentSWCKeyCode);
		} 
	
	}
	int  old_outdoor_data=0;
	int temp_unit=0; //BJ20
	private void ReadAirInfo(byte[] pData, int size)
	{
		 air_obj.airPower(Util.getData(pData[2], 7, 7));
		 air_obj.AC(Util.getData(pData[2], 6, 6));
		 if(Util.getData(pData[2],5,5)==1)
			{
				air_obj.cycleMode(1); 
			}else
			{
				air_obj.cycleMode(2); 
			}
		  
		 	air_obj.autoMode(Util.getData(pData[2], 3, 3));
			air_obj.rearDisFog(Util.getData(pData[2],1,1)); 
			air_obj.frontDisFog(Util.getData(pData[2],0,0));
//		 air_obj.dual(Util.getData(pData[2], 2, 2));
//		 air_obj.maxFront(Util.getData(pData[2], 1, 1));
		// air_obj.rear(Util.getData(pData[2], 0, 0));
			air_obj.windMode(dealWindMode(Util.get1byteToShort(pData[3])));
			air_obj.windLevelMax(7);	 
			air_obj.windLevel(Util.get1byteToShort(pData[4])); 
	  
		  
		int temp_left ;
	//	int temp_right=Util.get1byteToShort(pData[5]);
		 
		
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HM_YOUNG
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HM_YOUNG_H) {
			temp_left=Util.get1byteToShort(pData[6]);
			if(temp_left==0x00) {
				 air_obj.setLeftTemp( "LOW"); 
			}else if(temp_left==0x1E) {
				 air_obj.setLeftTemp( "HI"); 
			}else { 
				    	float temp  = (17.5f+0.5f*temp_left);
				    	 air_obj.setLeftTemp(temp+"℃");
			}
			air_obj.setRightTemp( "ONE"); 
//			if(temp_right==0x00) {
//				 air_obj.setRightTemp( "LOW"); 
//			}else if(temp_right==0xFF) {
//				 air_obj.setRightTemp( "HI"); 
//			}else {
//				    if(temp_unit==0) {
//				    	float temp  = (15.5f+0.5f*temp_right);
//				    	 air_obj.setRightTemp(temp+"℃");
//				    }else {
//				    	float temp  = (59+ temp_right);
//				    	 air_obj.setRightTemp(temp+"℉");
//				    }
//			}
		}else {
			 temp_left=Util.get1byteToShort(pData[5]);
			air_obj.setLeftTemp(""+temp_left+getStr(R.string.hw_haval_air_level));
			air_obj.setRightTemp("ONE");
		} 
	  
		if ( CanApp.air_show&&air_obj.getWind_level()>0) {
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
		}
		return 0;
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
				break;
		}
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
			int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		sendMediaInfo();
	}

	@Override
	public boolean RadioInfo() {
		byte[] pData = new byte[15];
		if (RadioInfoData.RadioInfo_band == 0 || RadioInfoData.RadioInfo_band == 1
				|| RadioInfoData.RadioInfo_band == 2) {
			pData[2] = 0x01;

		}  else if (RadioInfoData.RadioInfo_band == 3 || RadioInfoData.RadioInfo_band == 4) {
			pData[2] = 0x04;

		}
		pData[0] = (byte) 0xC4;
		pData[1] = (byte) 0x05;
		pData[3] = (byte) 0x00;
		pData[4] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xFF);
		pData[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xFF);

		if (mCurSource == AppMode.TUNER) {
			Log.e(TAG, "send data success");
			sendCmdToCan(pData, pData.length);
		}
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
		Time t=new Time();
		t.setToNow();
		if (t.second%3==0x00){
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HM_YOUNG) {
				sendStringCmd("8C0100");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HM_YOUNG_H) {
				sendStringCmd("8C0101");
			}
		}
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
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP; 
                 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x04:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN; 
                 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break; 
            case 0x06:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
            	break; 
            case 0x08:
            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
	  			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
	        	 {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
	        	 }else
	        	 {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
	        	 }
            	break;
            case 0x09:
            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
	  			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
	        	 {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
	        	 }else
	        	 {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
	        	 }
            	break;
            case 0x0A: 
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
            	break; 
            case 0x0B:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
            	break;
            case 0x0C:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
            	break;
            case 0x0D:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
            	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x0E:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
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
		case OpandoraKeyIndex.KEY_MODE:// 
			PerformSWCKey(OpandoraKeyIndex.KEY_MENU,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		default:
			break;
		}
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
					sendStringCmd("8B0103");
				break;
				case R.id.crtl_360_rear: 
					sendStringCmd("8B0104");
				break; 
			case R.id.crtl_360_left:  
				sendStringCmd("8B0105");
				break;
			case R.id.crtl_360_left_right:  
//				sendStringCmd("82020203");
				break;
			case R.id.btn_hide_right_radar:
				mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
				break;
			case R.id.btn_show_right_radar:
				mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
				break;  
			case R.id.crtl_360_right:   
				sendStringCmd("8B0106");
				break;
			case R.id.crtl_360_vision_set:  
				 if(mCanbusData.getAssist_line()==1) {
					 sendStringCmd("8B0108");
				 }else {
					 sendStringCmd("8B0107");
				 }
				updateRadarViewStatus();
				break;

			case R.id.camera_close:
				sendStringCmd("8B0102");
				handle360Video(false);
				break;
			default:
				break;
			}
			  
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	} 

	private void updateRadarViewStatus(){
		mHandler.post(new Runnable() {
			@Override
			public void run() {
				Button  btn_temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
				if(mCanbusData.getAssist_line()==1) {
					btn_temp.setText(R.string.rs_hm_assist_line_open);
				}else {
					btn_temp.setText(R.string.rs_hm_assist_line_close);
				}
			}
		});
	}

		private static final int DISMISS_ICON=2;
		
		@Override
		public boolean callBackOnTouch(View v, MotionEvent event) {
			// TODO Auto-generated method stub
			byte [] cmd=new byte[4];
			cmd[0]=(byte) 0x8A;
			cmd[1]=0x02;
			cmd[2]=(byte) 0x00;
			cmd[3]=0x01;
			switch(v.getId())
			{ 
			case R.id.air_set_air_off_on:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					cmd[2]=(byte) 0x00;
					cmd[3]=0x01;
					sendCmdToCan(cmd,cmd.length); 
				} 
				break;  
			case R.id.air_set_wind_mode:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x03;
					cmd[3]=0x01;
					sendCmdToCan(cmd,cmd.length); 
				} 
				break;
			case R.id.air_set_auto:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					if(air_obj.getAutoMode()==1) {
						cmd[2]=(byte) 0x09;
						cmd[3]=0x02;
						sendCmdToCan(cmd,cmd.length); 
						}else {
							cmd[2]=(byte) 0x09;
							cmd[3]=0x01;
							sendCmdToCan(cmd,cmd.length); 
						}
				} 
				break;
//			case R.id.air_set_ac_max:
//				if(event.getAction()==MotionEvent.ACTION_DOWN)
//				{  
//				} 
//				break;
//			case R.id.air_set_max_front:
//				if(event.getAction()==MotionEvent.ACTION_DOWN)
//				{  
//				} 
//				break;
			case R.id.air_set_fornt_heat:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					if(air_obj.getFrontDisFog()==1) {
						cmd[2]=(byte) 0x07;
						cmd[3]=0x02;
						sendCmdToCan(cmd,cmd.length); 
						}else {
							cmd[2]=(byte) 0x07;
							cmd[3]=0x01;
							sendCmdToCan(cmd,cmd.length); 
						}
				} 
				break;
			case R.id.air_set_back_heat:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					if(air_obj.getRearDisFog()==1) {
						cmd[2]=(byte) 0x06;
						cmd[3]=0x02;
						sendCmdToCan(cmd,cmd.length); 
						}else {
							cmd[2]=(byte) 0x06;
							cmd[3]=0x01;
							sendCmdToCan(cmd,cmd.length); 
						}
				} 
				break;
			case R.id.air_set_cycle_btn:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					if(air_obj.getCycleMode()==1) { //if in ,then to out
						cmd[2]=(byte) 0x05;
						cmd[3]=0x01;
						sendCmdToCan(cmd,cmd.length); 
					}else {
						cmd[2]=(byte) 0x05;
						cmd[3]=0x02;
						sendCmdToCan(cmd,cmd.length); 
					} 
				} 
				break;
			case R.id.air_set_ac:
					if(event.getAction()==MotionEvent.ACTION_DOWN)
					{ 
						if(air_obj.getACFlag()==1) {
						cmd[2]=(byte) 0x04;
						cmd[3]=0x02;
						sendCmdToCan(cmd,cmd.length); 
						}else {
							cmd[2]=(byte) 0x04;
							cmd[3]=0x01;
							sendCmdToCan(cmd,cmd.length); 
						}
					}  
				break;
			case R.id.air_set_wind_palle:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					cmd[2]=(byte) 0x08;
					cmd[3]=0x01;
					sendCmdToCan(cmd,cmd.length); 
				} 
				break;
			case R.id.air_set_wind_down: 
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x08;
					cmd[3]=0x03;
					sendCmdToCan(cmd,cmd.length);
				} 
				break;
			case R.id.air_set_wind_up_down:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					cmd[2]=(byte) 0x08;
					cmd[3]=0x04;
					sendCmdToCan(cmd,cmd.length);
				} 
				break;
			case R.id.air_set_wind_pall_down:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					cmd[2]=(byte) 0x08;
					cmd[3]=0x02;
					sendCmdToCan(cmd,cmd.length);
				} 
				break; 
			case R.id.air_set_fan_add:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x01;
					cmd[3]=0x01;
					sendCmdToCan(cmd,cmd.length); 
				} 
				break;
			case R.id.air_set_fan_dec:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					cmd[2]=(byte) 0x01;
					cmd[3]=0x02;
					sendCmdToCan(cmd,cmd.length); 
				} 
				break;  
			case R.id.air_set_left_t_add:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					cmd[2]=(byte) 0x02;
					cmd[3]=0x01;
					sendCmdToCan(cmd,cmd.length); 
				} 
				break;
			case R.id.air_set_left_t_dec:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{ 
					cmd[2]=(byte) 0x02;
					cmd[3]=0x02;
					sendCmdToCan(cmd,cmd.length); 
				} 
				break;
//			case R.id.air_set_right_t_add:
//				if(event.getAction()==MotionEvent.ACTION_DOWN)
//				{ 
//					cmd[2]=0x0F;
//				} 
//				break;
//			case R.id.air_set_right_t_dec:
//				if(event.getAction()==MotionEvent.ACTION_DOWN)
//				{ 
//					cmd[2]=0x10;
//				} 
//				break;
//			case R.id.air_set_auto_level:
//				if(event.getAction()==MotionEvent.ACTION_DOWN)
//				{ 
//				}  
//				break;
//			case R.id.air_set_right_heat:
//				if(event.getAction()==MotionEvent.ACTION_DOWN) { }
//				break;
//			case R.id.air_set_left_heat:
//				if(event.getAction()==MotionEvent.ACTION_DOWN) { }
//				break;  
			}
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
				cmd[3]=0x00;
				sendCmdToCan(cmd,cmd.length); 
			cmd=null;
			}
			 
			return super.callBackOnTouch(v, event);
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
		public String getStr(int str_id)
		{
			return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
		}
		
		/**
		 * 如果有差异，则需子类复写实现跳转
		 */
		public void dealAirSet() {
			//19 s5 不带空调
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HM_19S5) {
				super.dealAirSet();
				return ;
			}
			if(isAppTopRunning("com.hcn.autocan")&&getAirSetShow()) {
				CanApp.GetInstance().getActivity().finish();
			}else {
			Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
			}
		}

	private int mCurSource = -1;
	public void ModeChangCallBack(int arg0, String arg1) {
		byte[] pData = new byte[10];
		mCurSource = arg0;
		switch (arg0) {
			case AppMode.TUNER:
				RadioInfo();
				return;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				sendMediaInfo();
				return;
			case AppMode.BTA2DP:
				pData[2] = 0x0b;
				break;
			case AppMode.BTHFP:
				break;
			default:
				pData[2] = 0x0C;
				break;
		}
		pData[0] = (byte) 0xC4;
		pData[1] = (byte) 0x01;
		sendCmdToCan(pData, pData.length);
	}

	/**
	 * @author yinzhi for just send mediaTitle
	 * */
	private void sendMediaInfo() {
		byte[] temArray = null;

		try {
			temArray = MediaInfo.MediaInfo_mTitle.getBytes("GB2312");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			temArray = new byte[1];
			temArray[0] = ' ';
			e.printStackTrace();
		}
		byte[] sendData = new byte[temArray.length+4];

		sendData[0] = (byte) 0xC4;
		sendData[1] = (byte)(temArray.length+2);
		sendData[2] = 0x09;
		sendData[3] = 0x00;

		System.arraycopy(temArray,0,sendData,4,temArray.length);

		if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
			sendCmdToCan(sendData, sendData.length);
		}
	}
}

