package com.hcn.autocan.hiworld.changan;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.dogen.gm.DogenGMInfoFrag;
import com.hcn.autocan.dogen.gm.DogenGMOnStarFrag;
import com.hcn.autocan.dogen.gm.DogenGMSettingFrag;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Message; 
import android.util.Log; 
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
/**
 * @author lhr
 *2018-09-30
 */
public class HW_Decoder_ChangAn extends CanDataBaseDecorder{
	private String TAG=MyContants.TAG+"HW_Decoder_ChangAn -->";
	protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>(); 
	 
	 private  HW_CanData_ChangAn mCanbusData;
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
		
		int[][] Menu = { 
				{ R.drawable.can_setting, R.string. main_canset},  
				};

	int[][] Menu_x70A = {
			{ R.drawable.can_setting, R.string. main_canset},
			{ R.drawable.can_tpms, R.string.TPMS },
	};

	public int[][] getMainMenuItemData() {
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHANG_AN_OS) {
			return Menu_x70A;
		}
		return Menu;
	}
		
	public HW_Decoder_ChangAn(Context mContext) {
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
			mCanbusData = new HW_CanData_ChangAn();
		} 
    	
    	imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
      	imgv.setVisibility(View.VISIBLE); 
      	imgv.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) { 
				 byte [] cmdChange =new byte[4];
				 cmdChange[0]=0x02;
				 cmdChange[1]=(byte) 0x4A;
				 cmdChange[2]=0x01;
				 cmdChange[3]=0x00;
				 if(mRadarVedioView.getLayout()!=null)
				 { 
					 if(mCanbusData.getCamDirection()==2)  
					 {
					  imgv.setImageResource(R.drawable.cam_horiz);
					  mCanbusData.setCamDirection(1);
					  cmdChange[3]=0x01;
					 }else if(mCanbusData.getCamDirection()==1)
					 {
						 imgv.setImageResource(R.drawable.cam_vertical);
						 mCanbusData.setCamDirection(0);
						  cmdChange[3]=0x00;
					 }else if(mCanbusData.getCamDirection()==0)
					 {
						 imgv.setImageResource(R.drawable.cam_no_line);
						 mCanbusData.setCamDirection(2);
						 CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
						  cmdChange[3]=0x02;
					 }
				 }
				 sendCmdToCan(cmdChange, cmdChange.length);
				 cmdChange=null;
			}
		});
 
      	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_OS)
      	{
      		initSetting_OS();
      	}else
      	{
    	initSetting();
      	}

      	initTpms(mContext);
    
	}

	@Override
	public void RequestData() {
		setCarFlag();
		//请求胎压数据
		sendStringCmd("036a050148");
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new HW_CanData_ChangAn();
		}
		return mCanbusData;
	}

	 private byte [] carinfoArr=null; 
	 private byte [] airArr=null ;
	 private byte [] rightVArr=null;
	 private byte [] pannelArr=null;
	 private byte [] modeArr=null;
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
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_YDDT
			||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_OS) {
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
				} 
		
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
		 
		//	ReadCarMsg(pData, size);
			break;
		case 0x41: 
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_OS) {
			ReadRadarInfoOS(pData, size);
			}else {
				ReadRadarInfo(pData, size);
			} 
			break;
		case 0x48:
			readTmpsInfo(pData,size);
			break;
		case (byte) 0xF0:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case (byte) 0xE8: 
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_YDDT) {
				return false;
			}
		
			if(!Util.checkDiff(pData,rightVArr,pData[0],2))
			{
				return false;
			}  
		
				ReadRightVideo(pData, size); 
				rightVArr=pData;
			break;
		case (byte) 0x87:  
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_OS)
			{
				ReadSettingInfo_OS(pData,size);
			}else {
			ReadSettingInfo(pData,size);
			}
			break;
		case 0x45:
			if(!Util.checkDiff(pData,modeArr,pData[0],2))
			{
				return false;
			}
			ReadCamModeInfo(pData,size);
			modeArr=pData;
			break;
		}
		return false;
	}

	private void initTpms(Context mContext) {
		front_left_tpms = new TPMS(mContext);
		front_right_tpms = new TPMS(mContext);
		rear_left_tpms = new TPMS(mContext);
		rear_right_tpms = new TPMS(mContext);
		bk_tpms = new TPMS(mContext);
	}

	//胎压相关
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();
	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}
	private void readTmpsInfo(byte[] pData,int size){

		front_left_tpms.setTempStr(((pData[9]&0xFF)-40)+"℃");
		front_right_tpms.setTempStr(((pData[10]&0xFF)-40)+"℃");
		rear_left_tpms.setTempStr(((pData[11]&0xFF)-40)+"℃");
		rear_right_tpms.setTempStr(((pData[12]&0xFF)-40)+"℃");

		if(pData[4] == (byte)0xFF){
			front_left_tpms.setPressureStr("--bar");
		}else {
			front_left_tpms.setPressureStr(((pData[4]&0xff)/10.0f) + "bar");
		}
		if(pData[5] == (byte)0xFF){
			front_right_tpms.setPressureStr("--bar");
		}else {
			front_right_tpms.setPressureStr(((pData[5]&0xff)/10.0f) + "bar");
		}
		if(pData[6] == (byte)0xFF){
			rear_left_tpms.setPressureStr("--bar");
		}else {
			rear_left_tpms.setPressureStr(((pData[6]&0xff)/10.0f) + "bar");
		}
		if(pData[7] == (byte)0xFF){
			rear_right_tpms.setPressureStr("--bar");
		}else {
			rear_right_tpms.setPressureStr(((pData[7]&0xff)/10.0f) + "bar");
		}

		front_left_tpms.setTyrePressMsg(getTpmsWarning(Util.getData(pData[3],7)));
		front_right_tpms.setTyrePressMsg(getTpmsWarning(Util.getData(pData[3],6)));
		rear_left_tpms.setTyrePressMsg(getTpmsWarning(Util.getData(pData[3],5)));
		rear_right_tpms.setTyrePressMsg(getTpmsWarning(Util.getData(pData[3],4)));

		if(!tpmsList.contains(front_left_tpms)) {
			tpmsList.add(front_left_tpms);
		}
		if(!tpmsList.contains(front_right_tpms)) {
			tpmsList.add(front_right_tpms);
		}
		if(!tpmsList.contains(rear_left_tpms)) {
			tpmsList.add(rear_left_tpms);
		}
		if(!tpmsList.contains(rear_right_tpms)) {
			tpmsList.add(rear_right_tpms);
		}
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}

	private String getTpmsWarning(int data){
		String result = "";
		switch(data){
			case 0:
				result = "";
				break;
			case 1:
				result = getStr(R.string.PressAbnomal);
				break;
			default:
				break;
		}
		return result;
	}


	/**
	 * @param pData
	 * @param size
	 */
	private void ReadCamModeInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		Log.i(TAG, "direction "+Util.getData(pData[3], 0, 1));
	
		 if(Util.getData(pData[3], 0, 1)==0)
		 { 
			 mCanbusData.setCamDirection(0);
		 }else if(Util.getData(pData[3], 0, 1)==1)
		 { 
			  mCanbusData.setCamDirection(1);
		 }else if(Util.getData(pData[3], 0, 1)==2)
		 { 
			 mCanbusData.setCamDirection(2);
		 }
			mHandler.sendEmptyMessage(CHANG_BG);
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
	             case 0x01:  //power 短按是静音 长按是power。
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
	             case 0x09:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
	            	 break;
	             case 0x2B:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
	            	 break;
	             case 0x33:
					 mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_BAND;
	            	 break;
	             case 0x45:
	            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;  
	                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x46:
	            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;  
	                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x2D:
	            	 if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_YDDT) {
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
	            	 }
	            	 break;
	          
	                 default:
	                         break;
	             }
	     }  
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		if(Util.getData(pData[2], 0, 0) ==1) {
			hw_elec_unlock.setVisible(true);
		}else  {
			hw_elec_unlock.setVisible(false);
		}
		if(Util.getData(pData[2], 1, 1) ==1) {
			hw_run_auto_lock.setVisible(true);
		}else  {
			hw_run_auto_lock.setVisible(false);
		}
		if(Util.getData(pData[2], 2, 2) ==1) {
			hw_off_auto_lock.setVisible(true);
		}else  {
			hw_off_auto_lock.setVisible(false);
		}
		if(Util.getData(pData[2], 3, 3) ==1) {
			hw_front_light_delay.setVisible(true);
		}else  {
			hw_front_light_delay.setVisible(false);
		}
		if(Util.getData(pData[2], 4, 4) ==1) {
			hw_light_turn.setVisible(true);
		}else  {
			hw_light_turn.setVisible(false);
		}
		if(Util.getData(pData[2], 5, 5) ==1) {
			hw_wiper_help.setVisible(true);
		}else  {
			 hw_wiper_help.setVisible(false);
		}
		if(Util.getData(pData[2], 6, 6) ==1) {
			hw_rear_mirror.setVisible(true);
		}else  {
			hw_rear_mirror.setVisible(false);
		}
		if(Util.getData(pData[2], 7, 7) ==1) {
			hw_unlock_auto_gas.setVisible(true);
		}else  {
			hw_unlock_auto_gas.setVisible(false);
		}
		if(Util.getData(pData[3],0, 0) ==1) {
			hw_air_auto_dry.setVisible(true);
		}else  {
			hw_air_auto_dry.setVisible(false);
		}
		
		if(Util.getData(pData[3], 7,7)==1)
		{
			hw_unlock_win.setVisible(true);
		}else 
		{
			hw_unlock_win.setVisible(false);
		}
		
	 hw_light_turn.setItemIndex(Util.getData(pData[5], 6, 7));
	 if(Util.getData(pData[5], 3, 5)>=0&&Util.getData(pData[5], 3, 5)<5)  {
	hw_front_light_delay.setItemIndex(Util.getData(pData[5], 3, 5));
	 }
	 
	 hw_off_auto_lock.setItemIndex(Util.getData(pData[5], 2, 2));
	 hw_run_auto_lock.setItemIndex(Util.getData(pData[5],1, 1));
	 hw_elec_unlock.setItemIndex(Util.getData(pData[5], 0, 0));
	 
	 hw_air_auto_dry.setItemIndex(Util.getData(pData[6], 3, 3));
	 hw_unlock_auto_gas.setItemIndex(Util.getData(pData[6], 2, 2));
	 hw_rear_mirror.setItemIndex(Util.getData(pData[6], 1, 1));
	 hw_wiper_help.setItemIndex(Util.getData(pData[6], 0, 0));
	 hw_unlock_win.setItemIndex(Util.getData(pData[6],4 , 4));
	 
			initSetting() ;
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo_OS(byte[] pData, int size) {
		
		 if(Util.getData(pData[2], 7, 7)==1) {
			 hw_os_key_unlock_wind.setVisible(true);
		 }else {
			 hw_os_key_unlock_wind.setVisible(false);
		 }
		 if(Util.getData(pData[2], 4, 4)==1) {
			 hw_os_turn_light.setVisible(true);
		 }else {
			 hw_os_turn_light.setVisible(false);
		 }
		 if(Util.getData(pData[2], 3, 3)==1) {
			 hw_os_follow_home_time.setVisible(true);
		 }else {
			 hw_os_follow_home_time.setVisible(false);
		 }
		 if(Util.getData(pData[2], 2, 2)==1) {
			 hw_os_park_auto_unlock.setVisible(true);
		 }else {
			 hw_os_park_auto_unlock.setVisible(false);
		 }
		 if(Util.getData(pData[2], 1, 1)==1) {
			 item_os_run_auto_unlock.setVisible(true);
		 }else {
			 item_os_run_auto_unlock.setVisible(false);
		 }
		 if(Util.getData(pData[3], 6, 6)==1) {
			 hw_os_speeker.setVisible(true);
		 }else {
			 hw_os_speeker.setVisible(false);
		 }
		 if(Util.getData(pData[3], 5, 5)==1) {
			 hw_os_side_light_set.setVisible(true);
		 }else {
			 hw_os_side_light_set.setVisible(false);
		 }
		 if(Util.getData(pData[3], 4, 4)==1) {
			 hw_os_win_delay_set.setVisible(true);
		 }else {
			 hw_os_win_delay_set.setVisible(false);
		 }
		 if(Util.getData(pData[3], 3, 3)==1) {
			 hw_os_unlock_callback.setVisible(true);
		 }else {
			 hw_os_unlock_callback.setVisible(false);
		 }
		 if(Util.getData(pData[3], 2, 2)==1) {
			 hw_os_tele_set.setVisible(true);
		 }else {
			 hw_os_tele_set.setVisible(false);
		 }
		 if(Util.getData(pData[3], 1, 1)==1) {
			 hw_os_key_lp_wind.setVisible(true);
		 }else {
			 hw_os_key_lp_wind.setVisible(false);
		 }
		 if(Util.getData(pData[3], 1, 1)==1) {
			 hw_os_key_lock_wind.setVisible(true);
		 }else {
			 hw_os_key_lock_wind.setVisible(false);
		 }
		 
		 hw_os_turn_light.setItemIndex(Util.getData(pData[5], 6, 7));
		 if(Util.getData(pData[5],3, 5)<5&Util.getData(pData[5],3, 5)>=0)  {
			 hw_os_follow_home_time.setItemIndex(Util.getData(pData[5],3, 5));
		 }
		 hw_os_park_auto_unlock.setItemIndex(Util.getData(pData[5],2, 2));
		 item_os_run_auto_unlock.setItemIndex(Util.getData(pData[5],1, 1));
		 
		 hw_os_key_lock_wind.setItemIndex(Util.getData(pData[6],3, 3));
		 hw_os_key_unlock_wind.setItemIndex(Util.getData(pData[6],2, 2));
		
	 
		 if(Util.getData(pData[7],6, 7)<3&Util.getData(pData[7],6, 7)>=0) {
			 hw_os_speeker.setItemIndex(Util.getData(pData[7],6, 7));
		 }
		 hw_os_side_light_set.setItemIndex(Util.getData(pData[7],5, 5));
		 
		 if(Util.getData(pData[7],2, 4)<5&Util.getData(pData[7],2, 4)>=0)  {
			 hw_os_win_delay_set.setItemIndex(Util.getData(pData[7],2, 4));
		 }
		 if(Util.getData(pData[7],0, 1)<3&Util.getData(pData[7],0, 1)>=0) {
			 hw_os_unlock_callback.setItemIndex(Util.getData(pData[7],0, 1));
		 }
		 hw_os_tele_set.setItemIndex(Util.getData(pData[8],1, 1));
		 hw_os_key_lp_wind.setItemIndex(Util.getData(pData[8],0, 0));

		 if(Util.getData(pData[2],5) == 1){
			 item_0x06.setVisible(true);
		 }else {
			 item_0x06.setVisible(false);
		 }
		item_0x06.setItemIndex(Util.getData(pData[6],0));

		if(Util.getData(pData[3],5) == 1){
			item_0x0C.setVisible(true);
		}else {
			item_0x0C.setVisible(false);
		}
		item_0x0C.setItemIndex(Util.getData(pData[7],5));

		if(Util.getData(pData[3],3) == 1){
			item_0x0A.setVisible(true);
		}else {
			item_0x0A.setVisible(false);
		}
		item_0x0A.setItemIndex(Util.getData(pData[7],0,1));

		if(Util.getData(pData[3],0) == 1){
			item_0x09.setVisible(true);
		}else {
			item_0x09.setVisible(false);
		}
		item_0x09.setItemIndex(Util.getData(pData[6],3));

		initSetting_OS();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}
	/**
	 * @param pData
	 * @param size
	 */
	ICarInfoItem item_temp=null;;
	private void ReadCarMsg(byte[] pData, int size) { 
		if(myCarInfoList==null)
		{
			myCarInfoList=new ArrayList<ICarInfoItem>();
			item_temp=new CarInfoItem();
		}
		myCarInfoList.clear();
		
		item_temp=new CarInfoItem();
		float rotation=Util.get2byteToInt(pData[4], pData[5]);
		item_temp.setTitle(getStr(R.string.hw_haval_rotation));
		item_temp.setValue(rotation+" rpm");
		if(rotation==0)
		{
			item_temp.setValue("_._");
		}
		myCarInfoList.add(item_temp);
		
		item_temp=new CarInfoItem();
		float speed=Util.get2byteToInt(pData[6], pData[7]);
		item_temp.setTitle(getStr(R.string.hw_haval_speed));
		item_temp.setValue(speed+" km/h");
		if(speed==0)
		{
			item_temp.setValue("_._");
		} 
		myCarInfoList.add(item_temp);
		
		item_temp=new CarInfoItem();
		float volt=Util.get1byteToShort(pData[8])*0.1f;
		item_temp.setTitle(getStr(R.string.hw_haval_volt));
		item_temp.setValue(volt+" V"); 
		if(volt==0)
		{
			item_temp.setValue("_._");
		}else {
		myCarInfoList.add(item_temp);
		}
		
		item_temp=new CarInfoItem();
		float gas_door=Util.get1byteToShort(pData[9]) ;
		item_temp.setTitle(getStr(R.string.hw_chAn_gas_door_loc));
		item_temp.setValue(gas_door+" % ");
		if(gas_door==0)
		{
			item_temp.setValue("_._");
		}else {
		myCarInfoList.add(item_temp);
		}
		item_temp=new CarInfoItem();
		float lq_temp=Util.get1byteToShort(pData[10])*0.5f-40 ;
		item_temp.setTitle(getStr(R.string.hw_haval_liquid_temp));
		item_temp.setValue(lq_temp+"  ℃ ");
		if(Util.get1byteToShort(pData[10])==0)
		{
			item_temp.setValue("_._");
		}else
		{
		myCarInfoList.add(item_temp);
		}
		
		item_temp=new CarInfoItem();
		float hw_chAn_oil_press=Util.get2byteToInt(pData[12], pData[13]) ;
		item_temp.setTitle(getStr(R.string.hw_haval_liquid_temp));
		item_temp.setValue(hw_chAn_oil_press+"  KPa ");
		if(hw_chAn_oil_press==0)
		{
			item_temp.setValue("_._");
		}else
		{
		myCarInfoList.add(item_temp);
		}
		 
		item_temp=null;
		
	 
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void Read360Info(byte[] pData, int size) {
		// TODO Auto-generated method stub
	 
		mCanbusData.setStatus_360(pData[4]);
		
		if(mCanbusData.getStatus_360()==0)
		{
			  byte[] cmd = new byte[1];
              cmd[0] = 0x00;
              //OpandoraManager.getInstance().SndCmd4(0x6C, cmd, 0x01);//LBW
              cmd=null;
		}else if(mCanbusData.getStatus_360()==1)
		{
			 byte[] cmd = new byte[1];
             cmd[0] = 0x01;
             //OpandoraManager.getInstance().SndCmd4(0x6C, cmd, 0x01);//LBW
             cmd=null;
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
			 mDoorView.mFront=Util.getData(pData[4],2,2);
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
						if(old_door_data!=Util.getData(pData[4], 2, 7))
						mDoorView.RefreshWithoutTimeout();
			}
			old_door_data=Util.getData(pData[4], 2, 7);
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
	
	//欧尚雷达解析
	public void ReadRadarInfoOS(byte[] pData, int size)
	{ 
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2],3);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],3);
			mRadarVedioView.mRearMidRight =getRadarLevel(pData[4],3);
			mRadarVedioView.mRearRight =getRadarLevel(pData[5],3);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[2],3);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3],3);
			mFrontRadarView.mRearMidRight =getRadarLevel(pData[4],3);
			mFrontRadarView.mRearRight =getRadarLevel(pData[5],3);
			
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[6],3);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[7],3);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[8],3);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[9],3);
			mFrontRadarView.mFrontLeft = getRadarLevel(pData[6],3);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[7],3);
			mFrontRadarView.mFrontMidRight =getRadarLevel(pData[8],3);
			mFrontRadarView.mFrontRight = getRadarLevel(pData[9],3);
		 
		 
//		if(pData[12]==1)
//		{
//			mCanbusData.setShow_radar(1);
//		}else 	 
//		{
//			mCanbusData.setShow_radar(0);
//		}
		//  欧尚才有雷达显示开关
	 //	radar_Handler.sendEmptyMessage(SHOW_RADAR); 
	 	
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
	}
	else {
		if (mFrontRadarView.getShow()) {
			mFrontRadarView.RefreshUpdata();
		}
	}
	
	}
	private void ReadRadarInfo(byte[] pData, int size) { 
	 
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2],2);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],3);
			mRadarVedioView.mRearMidRight =getRadarLevel(pData[4],3);
			mRadarVedioView.mRearRight =getRadarLevel(pData[5],2);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[2],2);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3],3);
			mFrontRadarView.mRearMidRight =getRadarLevel(pData[4],3);
			mFrontRadarView.mRearRight =getRadarLevel(pData[5],2);
			
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[6],2);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[7],4);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[8],2);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[9],2);
			mFrontRadarView.mFrontLeft = getRadarLevel(pData[6],2);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[7],4);
			mFrontRadarView.mFrontMidRight =getRadarLevel(pData[8],2);
			mFrontRadarView.mFrontRight = getRadarLevel(pData[9],2);
	 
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
		
		public static int getRadarLevel(int data,int level){
			int radarData = 0;
			radarData=data&0xff;
			int level_temp=0;
			
			 if(radarData==0)  {
			    	level_temp=8;
			    }  
			switch(level)
			{
			case 2:
				 if(radarData==1) {
				    	level_temp=6;
				    }else if(radarData==2)
				    {
				    	level_temp=1;
				    } else {
				    	level_temp=8;
				    }
				break;
			case 4: 
			    if(radarData==1)  {
			    	level_temp=7;
			    }else if(radarData==2)  {
			    	level_temp=5;
			    }else if(radarData==3)  {
			    	level_temp=3;
			    }else if(radarData==4)  {
			    	level_temp=1;
			    } else {
			    	level_temp=8;
			    }
		
				break;
			case 5: 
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
			    	level_temp=2;
			    } else if(radarData==5)
			    {
			    	level_temp=1;
			    }else {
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
			case 7: 
			  if(radarData<8)
			    {
			    	level_temp=8-radarData;
			    }  else {
			    	level_temp=8;
			    }
				break;
			} 

			return level_temp;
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
					if( radarData >0&&radarData<=30 ){
						level = 7;
					} else if( radarData >30&&radarData<=60 ){
						level = 6;
					}else if( radarData >60&&radarData<=90 ){
						level = 5;
					}else if( radarData >90&&radarData<=120 ){
						level = 4;
					}else if( radarData >120&&radarData<=140 ){
						level = 3;
					}else if( radarData >140&&radarData<=160){
						level = 2;
					}else if( radarData >=160&&radarData<=180){
						level = 1;
					}else{
						level = 8;
					}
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
		
		 if(CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_CHANG_AN_YDDT) {
		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		 }
		
		  if(Util.getData(pData[3],4,4)==0) 
		  {
			  air_obj.cycleMode(2); 
		  }else    if(Util.getData(pData[3],4,4)==1)
		  {
			  air_obj.cycleMode(1);   
		  }  
		  if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_YDDT)
		  {
		  air_obj.ACMax(Util.getData(pData[2], 5, 5) == 0 ? 0 : 2);
		  }
		  air_obj.AC(Util.getData(pData[2], 0, 1));
		  
		  //欧尚没有前窗除雾
			 if(CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_CHANG_AN_OS) {
				 	air_obj.frontDisFog(Util.getData(pData[4],4,4));
			 }
		//逸动没有后窗除雾
		 if(CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_CHANG_AN_YDDT) {
			 air_obj.rearDisFog(Util.getData(pData[4],5,5));   
		 }
		
		air_obj.windMode(dealWindMode( pData[6]));
		air_obj.windLevelMax(8); 
		air_obj.windLevel( pData[7] ); 
		//单区手动空调 14 cs75
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_CS75_14
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_YDDT
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_OS
				)
		{
			if(pData[8]==1)
			{
				 air_obj.setLeftTemp( "LOW"); 
			}else if(pData[8]==16)
			{
				 air_obj.setLeftTemp( "HI"); 
			}else if(pData[8]==0)
			{
				 air_obj.setLeftTemp( "_._"); 
			}else 
			{
				 air_obj.setLeftTemp(Util.get1byteToShort(pData[8])+getStr(R.string.hw_haval_air_level));
			}
			air_obj.setRightTemp( "_._");   
		}else   //
		{
			 if((pData[8]&0xFF) == 0xFE){
				 air_obj.setLeftTemp( "LOW"); 
		        }else if((pData[8]&0xFF) == 0xFF){
		        	 air_obj.setLeftTemp( "HI"); 
		        }else{  
		        	float   temp=  (float) (Util.get1byteToShort(pData[8])*0.5f);
		        		 air_obj.setLeftTemp( ""+temp+"℃");  
		        }
			air_obj.setRightTemp( "_._");   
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
				if( BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				}
                break;
            case 0x04:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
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
            case 0x08:
             case 0x0D://下一曲，菜单右
            		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_OS)
                	{
            			  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                	} else {
                   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN; 
                	}
            		  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                  break;
              case 0x09:
            case 0x0E://上一曲，菜单左
            	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_OS)
            	{
            		   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN; 
            	}else
            	{
                 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
            	}
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0C:
				if ( BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING ) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				}
          	break; 
            case 0x0F:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
            	break;
            case 0x10:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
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
		case 0x05:
			return MyContants.WM_PARALLEL_DOWN;  
		case 0x06:
			return MyContants.WM_PARALLEL;  
		case 0x0C:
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
    	
     	if(mCanbusData.getRightVideo()==1
     			||mCanbusData.getCamDirection()==2  )
    		{
    			 CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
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
		  
		ISettingItem hw_unlock_auto_gas =new SettingItem(); 
		ISettingItem hw_rear_mirror =new SettingItem();  
		ISettingItem hw_wiper_help =new SettingItem(); 
		ISettingItem hw_light_turn =new SettingItem();  
		ISettingItem hw_front_light_delay =new SettingItem(); 
		ISettingItem hw_elec_unlock =new SettingItem(); 
		ISettingItem hw_run_auto_lock =new SettingItem(); 
		ISettingItem hw_off_auto_lock =new SettingItem();  
		ISettingItem hw_air_auto_dry =new SettingItem();   
		ISettingItem hw_unlock_win =new SettingItem();   
		ISettingItem hw_reset =new SettingItem();   
		ArrayList<ISettingItem> settingList=new ArrayList<ISettingItem>();
		IMenuItem menuSetting =new MenuItem();
		 
		 String unlock_auto_gas[][]=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
			 ,{"028C0800","028C0801" }};
		 
		 String rear_miroor[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		 ,{"028C0700","028C0701" }};
		  
		 String wiper_help[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		 ,{"028C0600","028C0601" }};
		 
		 String light_turn[][]=
				{{getStr(R.string.hw_gm_close),"3"+getStr(R.string.hw_unit_times),"5"+getStr(R.string.hw_unit_times),"7"+getStr(R.string.hw_unit_times) }
			 ,{"028C0500","028C0501","028C0502" ,"028C0503"}};
		 
			 String lec_unlock[][]=
				{{getStr(R.string.hw_gm_all_door),getStr(R.string.hw_gm_driver_door)}
			 ,{"028C0100","028C0101" }};
		 
			 String run_auto_lock[][]=
					{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
				 ,{"028C0200","028C0201" }};
			 
			 String off_auto_lock[][]=
					{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
				 ,{"028C0300","028C0301" }}; 
			 
			 String air_auto_dry[][]=
					{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
				 ,{"028C0900","028C0901" }};
			 
			 String unlock_win[][]=
					{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
				 ,{"028C1000","028C1001" }};
			  
			 String front_light_delay[][]=
		{{getStr(R.string.hw_gm_close),"10"+getStr(R.string.hw_time_unit_sec) ,"30"+getStr(R.string.hw_time_unit_sec),"60"+getStr(R.string.hw_time_unit_sec),"120"+getStr(R.string.hw_time_unit_sec)}
				 ,{"028C0400","028C0401","028C0402" ,"028C0403","028C0404"}};
			 
			 String str_reset[][]=
					{{"",""}
				 ,{"","" }};
			  
		private void initSetting() {  
			
			hw_unlock_auto_gas.setItemTitle(getStr(R.string.hw_chAn_unlock_auto_gas ));
			hw_unlock_auto_gas.setItemDialogStr(unlock_auto_gas);
			
			hw_rear_mirror.setItemTitle(getStr(R.string.hw_chAn_rear_mirror ));
			hw_rear_mirror.setItemDialogStr(rear_miroor);
			
			hw_wiper_help.setItemTitle(getStr(R.string.hw_chAn_bkc_wriper_help ));
			hw_wiper_help.setItemDialogStr(wiper_help);
			
			hw_light_turn.setItemTitle(getStr(R.string.hw_chAn_turn ));
			hw_light_turn.setItemDialogStr(light_turn);
			
			hw_front_light_delay.setItemTitle(getStr(R.string.hw_chAn_front_light_delay ));
			hw_front_light_delay.setItemDialogStr(front_light_delay);
			
			hw_run_auto_lock.setItemTitle(getStr(R.string.hw_chAn_run_auto_lock ));
			hw_run_auto_lock.setItemDialogStr(run_auto_lock);
			
			hw_off_auto_lock.setItemTitle(getStr(R.string.hw_chAn_off_auto_lock ));
			hw_off_auto_lock.setItemDialogStr(off_auto_lock);
			
			hw_elec_unlock.setItemTitle(getStr(R.string.hw_chAn_elec_unlock ));
			hw_elec_unlock.setItemDialogStr(lec_unlock);
			 
			hw_air_auto_dry.setItemTitle(getStr(R.string.hw_chAn_auto_dry ));
			hw_air_auto_dry.setItemDialogStr(air_auto_dry); 
			
			hw_unlock_win.setItemTitle(getStr(R.string.hw_chAn_unlock_win ));
			hw_unlock_win.setItemDialogStr(unlock_win);  
			
			hw_reset.setItemTitle(getStr(R.string.factory_reset ));
			hw_reset.setItemType(MyContants.SETTING_NO_DIALOG);
			hw_reset.setItemDialogStr(str_reset);  
			
			settingList.clear(); 
			
			settingList=addToSettingItem(settingList, hw_elec_unlock);
			settingList=addToSettingItem(settingList, hw_run_auto_lock); 
			settingList=addToSettingItem(settingList, hw_off_auto_lock);
			settingList=addToSettingItem(settingList, hw_front_light_delay);
			settingList=addToSettingItem(settingList, hw_light_turn);
			settingList=addToSettingItem(settingList, hw_wiper_help);
			settingList=addToSettingItem(settingList, hw_rear_mirror);
			settingList=addToSettingItem(settingList, hw_unlock_auto_gas); 
			settingList=addToSettingItem(settingList, hw_air_auto_dry);
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_YDDT)
			{
			settingList=addToSettingItem(settingList, hw_unlock_win);
			settingList=addToSettingItem(settingList, hw_reset);
			}
			
			 
			menuSetting.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
			menuSetting.setSettingItem(settingList);
			
			allMenu=addToMenu(allMenu, menuSetting);
		}  
		ISettingItem item_os_run_auto_unlock =null;  
		ISettingItem hw_os_park_auto_unlock =null; 
		ISettingItem hw_os_follow_home_time =null;  
		ISettingItem hw_os_turn_light =null;  
		ISettingItem hw_os_key_unlock_wind =null;  
		ISettingItem hw_os_key_lock_wind =null;  
		ISettingItem hw_os_unlock_callback =null;  
		ISettingItem hw_os_win_delay_set =null;  
		ISettingItem hw_os_side_light_set =null;  
		ISettingItem hw_os_speeker =null;  
		ISettingItem hw_os_key_lp_wind =null;  
		ISettingItem hw_os_tele_set =null;  
		
		ArrayList<ISettingItem> settingList_os=null;
		IMenuItem menuSetting_os =null;
		 
		 String os_run_auto_unlock[][]=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
			 ,{"028C0200","028C0201" }};
		 
		 String os_park_auto_unlock[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		 ,{"028C0300","028C0301" }};
		  
		 String os_follow_home_time[][]=
				{{getStr(R.string.hw_gm_close),"10"+getStr(R.string.hw_time_unit_sec) ,"30"+getStr(R.string.hw_time_unit_sec),"60"+getStr(R.string.hw_time_unit_sec),"120"+getStr(R.string.hw_time_unit_sec)}
						 ,{"028C0400","028C0401","028C0402" ,"028C0403","028C0404"}};
					 
		 String os_turn_light[][]=
				{{getStr(R.string.hw_gm_close),"3"+getStr(R.string.hw_unit_times),"5"+getStr(R.string.hw_unit_times),"7"+getStr(R.string.hw_unit_times) }
			 ,{"028C0500","028C0501","028C0502" ,"028C0503"}};
		 
			 String os_key_unlock_wind[][]=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
			 ,{"028C0800","028C0801" }};
		 
			 String  os_key_lock_wind[][]=
					{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
				 ,{"028C0900","028C0901" }};
			 
			 String os_unlock_callback[][]=
					{{getStr(R.string.hw_os_light_voice),getStr(R.string.hw_os_only_light),getStr(R.string.hw_os_only_voice)  }
				 ,{"028C0A00","028C0A01" ,"028C0A02"}}; 
			 
			 
			 String os_win_delay_set[][]=
			{{getStr(R.string.hw_gm_close),"10"+getStr(R.string.hw_time_unit_sec) ,"30"+getStr(R.string.hw_time_unit_sec),"60"+getStr(R.string.hw_time_unit_sec),"120"+getStr(R.string.hw_time_unit_sec)}
					 ,{"028C0B00","028C0B01","028C0B02" ,"028C0B03","028C0B04"}};
				 
			 String os_side_light_set[][]=
					{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
				 ,{"028C0C00","028C0C01" }};
			 
			 String os_speeker[][]=
					{{getStr(R.string.hw_os_find_car_door),getStr(R.string.hw_os_find_car),getStr(R.string.hw_os_unlock_door) }
				 ,{"028C0D00","028C0D01" ,"028C0D02" }};
			 
			 String os_key_lp_wind[][]=
					{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
				 ,{"028C0E00","028C0E01" }};
			 
			 String os_tele_set[][]=
					{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
				 ,{"028C0F00","028C0F01" }};
			
			 String str_0x06[][] = {
					 {getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
							 ,{"028C0600","028C0601" }
			 };

			String str_0x09[][] = {
					{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"028C0900","028C0901" }
			};

			String str_0x0C[][] = {
					{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"028C0C00","028C0C01" }
			};

			String str_0x0A[][] = {
					{getStr(R.string.hw_chAn_light_voice),getStr(R.string.hw_gm_light_only),getStr(R.string.hw_os_only_voice) }
					,{"028C0A00","028C0A01","028C0A02" }
			};

			ISettingItem item_0x06 =null;
			ISettingItem item_0x09 =null;
			ISettingItem item_0x0C =null;
			ISettingItem item_0x0A =null;

			ISettingItem item_front_left_tmps = null;
			ISettingItem item_front_right_tmps = null;
			ISettingItem item_rear_left_tmps = null;
			ISettingItem item_rear_right_tmps = null;

	private void initSetting_OS() {
			if(item_os_run_auto_unlock==null)
			{
				 item_os_run_auto_unlock =new SettingItem();  
				 hw_os_park_auto_unlock =new SettingItem(); 
				 hw_os_follow_home_time =new SettingItem(); 
				 hw_os_turn_light =new SettingItem(); 
				 hw_os_key_unlock_wind =new SettingItem(); 
				 hw_os_key_lock_wind =new SettingItem(); 
				 hw_os_unlock_callback =new SettingItem(); 
				 hw_os_win_delay_set =new SettingItem(); 
				 hw_os_side_light_set =new SettingItem(); 
				 hw_os_speeker =new SettingItem(); 
				 hw_os_key_lp_wind =new SettingItem(); 
				 hw_os_tele_set =new SettingItem();
				 item_0x06 = new SettingItem();
				 item_0x09 = new SettingItem();
				 item_0x0C = new SettingItem();
				 item_0x0A = new SettingItem();

				item_front_left_tmps = new SettingItem();
				item_front_right_tmps = new SettingItem();
				item_rear_left_tmps = new SettingItem();
				item_rear_right_tmps = new SettingItem();

				settingList_os=new ArrayList<ISettingItem>();
			   menuSetting_os =new MenuItem();
			}

		item_front_left_tmps.setItemTitle(getStr(R.string.str_left_front_pressure_calibration));
		item_front_left_tmps.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_front_left_tmps.setShowValue("0");

		item_front_right_tmps.setItemTitle(getStr(R.string.str_right_front_pressure_calibration));
		item_front_right_tmps.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_front_right_tmps.setShowValue("0");

		item_rear_left_tmps.setItemTitle(getStr(R.string.str_left_rear_pressure_calibration));
		item_rear_left_tmps.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_rear_left_tmps.setShowValue("0");

		item_rear_right_tmps.setItemTitle(getStr(R.string.str_right_rear_pressure_calibration));
		item_rear_right_tmps.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_rear_right_tmps.setShowValue("0");


			item_os_run_auto_unlock.setItemTitle(getStr(R.string.hw_os_run_auto_unlock ));
			item_os_run_auto_unlock.setItemDialogStr( os_run_auto_unlock);
			
			hw_os_park_auto_unlock.setItemTitle(getStr(R.string.hw_os_park_auto_unlock ));
			hw_os_park_auto_unlock.setItemDialogStr(os_park_auto_unlock);
			
			hw_os_follow_home_time.setItemTitle(getStr(R.string.hw_os_follow_home_time ));
			hw_os_follow_home_time.setItemDialogStr(os_follow_home_time);
			
			hw_os_turn_light.setItemTitle(getStr(R.string.hw_os_turn_light ));
			hw_os_turn_light.setItemDialogStr(os_turn_light);
			
			hw_os_key_unlock_wind.setItemTitle(getStr(R.string.hw_os_key_unlock_wind ));
			hw_os_key_unlock_wind.setItemDialogStr(os_key_unlock_wind);
			
			hw_os_key_lock_wind.setItemTitle(getStr(R.string.hw_os_key_lock_wind ));
			hw_os_key_lock_wind.setItemDialogStr(os_key_lock_wind);
			
			hw_os_unlock_callback.setItemTitle(getStr(R.string.hw_os_unlock_callback ));
			hw_os_unlock_callback.setItemDialogStr(os_unlock_callback);
			
			hw_os_win_delay_set.setItemTitle(getStr(R.string.hw_os_win_delay_set ));
			hw_os_win_delay_set.setItemDialogStr(os_win_delay_set);
			 
			hw_os_side_light_set.setItemTitle(getStr(R.string.hw_os_side_light_set ));
			hw_os_side_light_set.setItemDialogStr(os_side_light_set); 
			
			hw_os_speeker.setItemTitle(getStr(R.string.hw_os_speeker ));
			hw_os_speeker.setItemDialogStr(os_speeker);  
			
			hw_os_key_lp_wind.setItemTitle(getStr(R.string.hw_os_key_lp_wind ));
			hw_os_key_lp_wind.setItemDialogStr(os_key_lp_wind);  
			
			hw_os_tele_set.setItemTitle(getStr(R.string.hw_os_tele_set ));
			hw_os_tele_set.setItemDialogStr(os_tele_set);

		 	item_0x06.setItemTitle(getStr(R.string.hw_chAn_bkc_wriper_help));
		 	item_0x06.setItemDialogStr(str_0x06);

			item_0x09.setItemTitle(getStr(R.string.hw_os_key_lock_wind));
			item_0x09.setItemDialogStr(str_0x09);

			item_0x0A.setItemTitle(getStr(R.string.hw_chAn_lock_unlock_mode));
			item_0x0A.setItemDialogStr(str_0x0A);

			item_0x0C.setItemTitle(getStr(R.string.hw_os_side_light_set));
			item_0x0C.setItemDialogStr(str_0x0C);
			
			settingList_os.clear(); 
			settingList_os=addToSettingItem(settingList_os, item_os_run_auto_unlock);
			settingList_os=addToSettingItem(settingList, hw_os_park_auto_unlock); 
			settingList_os=addToSettingItem(settingList, hw_os_follow_home_time);
			settingList_os=addToSettingItem(settingList, hw_os_turn_light);
			settingList_os=addToSettingItem(settingList, hw_os_key_unlock_wind);
			settingList_os=addToSettingItem(settingList, hw_os_key_lock_wind);
			settingList_os=addToSettingItem(settingList, hw_os_unlock_callback);
			settingList_os=addToSettingItem(settingList, hw_os_win_delay_set); 
			settingList_os=addToSettingItem(settingList, hw_os_side_light_set); 
			settingList_os=addToSettingItem(settingList, hw_os_speeker); 
			settingList_os=addToSettingItem(settingList, hw_os_key_lp_wind); 
			settingList_os=addToSettingItem(settingList, hw_os_tele_set);

			settingList_os=addToSettingItem(settingList, item_0x06);
			settingList_os=addToSettingItem(settingList, item_0x09);
			settingList_os=addToSettingItem(settingList, item_0x0A);
			settingList_os=addToSettingItem(settingList, item_0x0C);

			settingList_os=addToSettingItem(settingList,item_front_left_tmps);
			settingList_os=addToSettingItem(settingList,item_front_right_tmps);
			settingList_os=addToSettingItem(settingList,item_rear_left_tmps);
			settingList_os=addToSettingItem(settingList,item_rear_right_tmps);

			menuSetting_os.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
			menuSetting_os.setSettingItem(settingList_os);
			
			allMenu=addToMenu(allMenu, menuSetting_os);
		} 
		
		public ArrayList<IMenuItem> getMenuItemList()
		{
			return allMenu;
		} 
		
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
			Log.i(TAG, "right video "+mCanbusData.getRightVideo());
			
			if(mCanbusData.getRightVideo()==1) //打开右视
			{
			    handleRightVideo(true);
			}else {
				handleRightVideo(false);
			}
			
		}
 
		private  ImageButton imgv=null;
		private LinearLayout layout_360_ctrl=null;
		class ChangAnRadarOnClick implements RadarOnClick{
			@Override
			public void OnClick(View v, int value, boolean fromUser) { 
				switch (v.getId()) {
				case R.id.camera_change:
				{
					 byte [] cmdChange =new byte[4];
					 cmdChange[0]=(byte) 0x4A;
					 cmdChange[1]=0x02;
					 cmdChange[2]=0x01;
					 cmdChange[3]=0x00;
					 if(mRadarVedioView.getLayout()!=null)
					 { 
						 if(mCanbusData.getCamDirection()==2)  
						 {
						  imgv.setImageResource(R.drawable.cam_horiz);
						  mCanbusData.setCamDirection(0);
						  cmdChange[2]=0x02;
						 }else if(mCanbusData.getCamDirection()==0)
						 {
							 imgv.setImageResource(R.drawable.cam_vertical);
							 mCanbusData.setCamDirection(1);
							  cmdChange[2]=0x01;
						 }else if(mCanbusData.getCamDirection()==1)
						 {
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
				default:
					break;
				}
				mHandler.removeMessages(DISMISS_ICON);
	       		mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
			}
		}
		
		@Override
		public void AccOffOnStatus(int AccOn) {
			// TODO Auto-generated method stub
			super.AccOffOnStatus(AccOn);
			if(AccOn==1)
			{
				setCarFlag();
			}
		}
		
		public void setCarFlag()
		{
			 byte cmdByte[] = new byte[4];
			 cmdByte[0]=0x02;
			 cmdByte[1]=0x24;
			 cmdByte[3]=0x13;
			 if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_CS75_14
					 ||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_CS75_17)
			 {
				 cmdByte[2]=0x01;   
					sendCmdToCan(cmdByte,cmdByte.length); 
			 }  else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_YDDT)
			 {
				 cmdByte[2]=0x07;   
					sendCmdToCan(cmdByte,cmdByte.length); 
			 }else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHANG_AN_OS)
			 {
				 cmdByte[2]=0x04;   
					sendCmdToCan(cmdByte,cmdByte.length); 
			 }
			 cmdByte=null;
		} 
			 
	private static final int DISMISS_ICON=2;
	private static final int SHOW_DIALOG=3;
	private static final int CHANG_BG=1;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch(msg.what)
		{
			case CHANG_BG:
				if(mCanbusData.getCamDirection()==0)
				{
					imgv.setImageResource(R.drawable.cam_vertical);
				}else if(mCanbusData.getCamDirection()==1)
				{
					imgv.setImageResource(R.drawable.cam_horiz);
					Log.i(TAG, "set horiz ");
				}else if(mCanbusData.getCamDirection()==2)
				{
					imgv.setImageResource(R.drawable.cam_no_line);
					CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
				}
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
			case SHOW_DIALOG:
				resetDialog();
				break;
		}
	}
			
			ArrayList<ICarInfoItem> myCarInfoList =null;
			public ArrayList<ICarInfoItem> getCarInfoList()
			{
				return myCarInfoList;
			}
			
			@Override
			public void callBackSetClick(ISettingItem iSettingItem, int which) {
				// TODO Auto-generated method stub
				super.callBackSetClick(iSettingItem, which);
				if(iSettingItem.getItemTitle().equals(getStr(R.string.factory_reset)))
				{
					//dialog
					mHandler.sendEmptyMessage(SHOW_DIALOG);
				}
			}
			
		 
			byte resetByte[] =null;
			private void resetDialog( ) {
				resetByte = new byte[4];
				resetByte[0]=0x02;
				resetByte[1]=(byte) 0x8C;
				resetByte[2]=0x11;
				
				   AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
				  		builder.setTitle(getStr(R.string.factory_reset));
		                builder.setPositiveButton(R.string.hw_gm_sure, new  DialogInterface.OnClickListener() {
							
							@Override
							public void onClick(DialogInterface dialog, int which) {
								// TODO Auto-generated method stub
								resetByte[3]=0x01;
								sendCmdToCan(resetByte, resetByte.length);
								resetByte=null;
							}
						});
		                builder.setNegativeButton(R.string.Cancel, new  DialogInterface.OnClickListener() {
							
							@Override
							public void onClick(DialogInterface dialog, int which) {
								// TODO Auto-generated method stub
								resetByte[3]=0x00;
								sendCmdToCan(resetByte, resetByte.length);
								resetByte=null;
							}
						});
		          
		            builder.show();
			}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		} else if (imageID == R.drawable.can_tpms) {
			canActivity.switchFragment(TpmsFragment.class.getName());
		}
	}

	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		super.callBackSetClickLeft(iSettingItem);
		int currentValue = 0;
		byte cmdData[] = new byte[4];
		cmdData[0] = (byte) 0x4D;
		cmdData[1] = 0x02;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_left_front_pressure_calibration))){
			currentValue = (int) (Float.valueOf(iSettingItem.getShowValue()) * 10);
			if(currentValue > 0 ){
				currentValue --;
				cmdData[2] = 0x01;
				cmdData[3] = (byte) currentValue;
				iSettingItem.setShowValue( currentValue * 1.0f / 10 + "");
 			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_right_front_pressure_calibration))){
			currentValue = (int) (Float.valueOf(iSettingItem.getShowValue()) * 10);
			if(currentValue > 0 ){
				currentValue --;
				cmdData[2] = 0x02;
				cmdData[3] = (byte) currentValue;
				iSettingItem.setShowValue( currentValue * 1.0f / 10 + "");
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_left_rear_pressure_calibration))){
			currentValue = (int) (Float.valueOf(iSettingItem.getShowValue()) * 10);
			if(currentValue > 0 ){
				currentValue --;
				cmdData[2] = 0x03;
				cmdData[3] = (byte) currentValue;
				iSettingItem.setShowValue( currentValue * 1.0f / 10 + "");
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_right_rear_pressure_calibration))){
			currentValue = (int) (Float.valueOf(iSettingItem.getShowValue()) * 10);
			if(currentValue > 0 ){
				currentValue --;
				cmdData[2] = 0x04;
				cmdData[3] = (byte) currentValue;
				iSettingItem.setShowValue( currentValue * 1.0f / 10 + "");
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		super.callBackSetClickLeft(iSettingItem);
		int currentValue = 0;
		byte cmdData[] = new byte[4];
		cmdData[0] = (byte) 0x4D;
		cmdData[1] = 0x02;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_left_front_pressure_calibration))){
			currentValue = (int) (Float.valueOf(iSettingItem.getShowValue()) * 10);
			if(currentValue < 255 ){
				currentValue ++;
				cmdData[2] = 0x04;
				cmdData[3] = (byte) currentValue;
				iSettingItem.setShowValue( (currentValue / 10.0f) + "");
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_right_front_pressure_calibration))){
			currentValue = (int) (Float.valueOf(iSettingItem.getShowValue()) * 10);
			if(currentValue < 255 ){
				currentValue ++;
				cmdData[2] = 0x02;
				cmdData[3] = (byte) currentValue;
				iSettingItem.setShowValue( (currentValue / 10.0f) + "");
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_left_rear_pressure_calibration))){
			currentValue = (int) (Float.valueOf(iSettingItem.getShowValue()) * 10);
			if(currentValue < 255 ){
				currentValue ++;
				cmdData[2] = 0x03;
				cmdData[3] = (byte) currentValue;
				iSettingItem.setShowValue( (currentValue / 10.0f) + "");
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_right_rear_pressure_calibration))){
			currentValue = (int) (Float.valueOf(iSettingItem.getShowValue()) * 10);
			if(currentValue < 255 ){
				currentValue ++;
				cmdData[2] = 0x04;
				cmdData[3] = (byte) currentValue;
				iSettingItem.setShowValue( (currentValue / 10.0f) + "");
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}
}
