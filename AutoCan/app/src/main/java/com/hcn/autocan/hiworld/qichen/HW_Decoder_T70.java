package com.hcn.autocan.hiworld.qichen;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList; 
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem; 
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;  
import com.hcn.util.Util; 
import android.content.Context; 
import android.os.Handler;
import android.os.Message; 
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout; 
/**
 * @author lhr
 *2018-09-30
 */
public class HW_Decoder_T70 extends CanDataBaseDecorder{
	private String TAG=MyContants.TAG+"HW_T70-->";
	protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    private RadarOnClick mRadarOnClick = null;
	 private  HW_CanData_QiChen mCanbusData;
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
		
		int[][] Menu_set = { 
				{ R.drawable.can_setting, R.string. main_canset},  
				};  
		int[][] Menu_null = {  
				};  
		
		int[][] Menu = {  
				};  
	  
		public int[][] getMainMenuItemData() {   
		 
			return Menu;
		}
		
	public HW_Decoder_T70(Context mContext) {
		super(mContext);
		
		air_obj=new AIR();
 	    air_obj.setInvisibleID(AIR_INVISIBLE_ID); 
 	    air_obj.setVisibleID(VISIBLE_ID);
	    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
	     
	    mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(2, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        
    	if (mCanbusData == null) {
			mCanbusData = new HW_CanData_QiChen();
		} 
    	 
    	initSetting();
    
      	 mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
      	mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent  event) { 
            	switch(event.getAction())
            	{
            	case MotionEvent.ACTION_DOWN:
            		layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
            		layout_360_ctrl.setVisibility(View.INVISIBLE); 
 					layout_360_ctrl=null; 
 					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
 					camera_close.setVisibility(View.GONE );
 					camera_close=null;
 			    	imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
 		      		imgv.setVisibility(View.VISIBLE);
 		      		imgv.setBackground(CanApp.GetInstance().getApplicationContext().getResources().getDrawable(R.drawable.version_se));
 		      		imgv.setImageResource(R.drawable.version_se);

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

	@Override
	public void RequestData() {
		setCarFlag();
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new HW_CanData_QiChen();
		}
		return mCanbusData;
	}

	 private byte [] carinfoArr=null;  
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
		case (byte) 0xF0:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case (byte) 0xE8:  
			if(!Util.checkDiff(pData,rightVArr,pData[0],2))
			{
				return false;
			}  
		Read360Info(pData,size);
				rightVArr=pData;
			break;
		case (byte) 0x87:  
			 ReadSettingInfo(pData,size);
			break;
	 
		}
		return false;
	}
 
	private void ReadSettingInfo(byte[] pData, int size) {  
		
		Log.i(TAG, "valid "+Util.getData(pData[3], 6, 6));
		if(Util.getData(pData[3], 6, 6)==1)
		{
			    Menu=Menu_set;
		    	mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
			   NotifyUI(mCanbusData, pData[1]);
		}else {
			Menu=Menu_null;
			mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
			  NotifyUI(mCanbusData, pData[1]);
			  return;
		}
	  
		hw_qic_elec_in.setItemIndex(Util.getData(pData[6], 3, 3));
		hw_qic_auto_start.setItemIndex(Util.getData(pData[6], 2, 2));
		hw_qic_avm_amination.setItemIndex(Util.getData(pData[6], 1, 1));
		
			initSetting() ;
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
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
		
	private void ReadCarInfo(byte[] pData, int size) {
        //方控
		release_type=1;
		if((pData[5] & 0xff) == 1){
			press_type=1;
			handleSWCPress(pData[4] & 0xFF);
		}else{
			handleSWCRelease(mCurrentSWCKeyCode);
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
            case 0x0C: 
          	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
          	break; 
            case 0x0D://上一曲，菜单左
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
               break;
              case 0x0E://下一曲，菜单右
                   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
 
	public String getStr(int str_id)
	{
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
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
			  
		ISettingItem hw_qic_elec_in=null; 
		ISettingItem hw_qic_auto_start=null;   
		ISettingItem hw_qic_avm_amination=null;   
		ISettingItem hw_qic_reset=null; 
		  ArrayList<IMenuItem> allMenu=null; 
		ArrayList<ISettingItem> settingList=null;
		IMenuItem menuSetting =null;
		 
		 String qic_elec_in[][]=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
			 ,{"028C0C00","028C0C01" }};
		 
		 String  auto_start[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
		 ,{"028C0D00","028C0D01" }};
		 
		 String qic_avm_amination[][]=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
			 ,{"028C0E00","028C0E01" }};
		 
		 String qic_reset[][]=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
			 ,{"028C0F00","028C0F01" }};
		  
		private void initSetting() {  
			if(hw_qic_elec_in==null)
			{
				 allMenu=new ArrayList<IMenuItem>();
					 hw_qic_elec_in=new SettingItem(); 
					 hw_qic_auto_start=new SettingItem();   
					 hw_qic_avm_amination=new SettingItem();   
					 hw_qic_reset=new SettingItem();   
					settingList=new ArrayList<ISettingItem>();
					menuSetting =new MenuItem();
			}
			hw_qic_elec_in.setItemTitle(getStr(R.string.hw_qic_elec_in ));
			hw_qic_elec_in.setItemDialogStr( qic_elec_in);
			
			hw_qic_auto_start.setItemTitle(getStr(R.string.hw_qic_auto_start ));
			hw_qic_auto_start.setItemDialogStr( auto_start);
			
			hw_qic_avm_amination.setItemTitle(getStr(R.string.hw_qic_avm_amination ));
			hw_qic_avm_amination.setItemDialogStr(  qic_avm_amination);
			
			hw_qic_reset.setItemTitle(getStr(R.string.hw_qic_reset ));
			hw_qic_reset.setItemDialogStr(  qic_reset);
			
			settingList.clear();  
			settingList=addToSettingItem(settingList, hw_qic_elec_in);
			settingList=addToSettingItem(settingList, hw_qic_auto_start);    
			settingList=addToSettingItem(settingList, hw_qic_avm_amination);    
			settingList=addToSettingItem(settingList, hw_qic_reset);  
			
			menuSetting.setMenuTitle("setting");
			menuSetting.setSettingItem(settingList);
			allMenu=addToMenu(allMenu, menuSetting);
		}  
	  
		public ArrayList<IMenuItem> getMenuItemList()
		{
			return allMenu;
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
					 cmdChange[0]= 0x02;
					 cmdChange[1]=(byte) 0xFD;
					 cmdChange[2]=0x02;
					 cmdChange[3]=0x02;
					 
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
			 cmdByte[3]=0x26;
			 if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_T70 )
			 {
				 cmdByte[2]=0x06;   
					sendCmdToCan(cmdByte,cmdByte.length); 
			 } 
			 cmdByte=null;
		} 
		private static final int DISMISS_ICON=2;
		@Override
		public void HandleCanbusMessage(Message msg) {
			// TODO Auto-generated method stub
			switch(msg.what)
			{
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
		ArrayList<ICarInfoItem> myCarInfoList =null;
		public ArrayList<ICarInfoItem> getCarInfoList()
		{
			return myCarInfoList;
		}

		@Override
		public void callBackSetClick(ISettingItem iSettingItem, int which) {
			// TODO Auto-generated method stub
			super.callBackSetClick(iSettingItem, which);
			if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_qic_reset)))
			{
				//dialog
				hw_qic_reset.setItemIndex(which);
			}
		}
	}
