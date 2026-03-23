package com.hcn.autocan.bnr.jmc;
import java.io.UnsupportedEncodingException; 
 

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.activity.CanActivity; 
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp; 
import com.hcn.autocan.hiworld.gm.air.IAir;  
import com.hcn.autocan.hiworld.gm.setting.MyContants; 
import com.hcn.autocan.tc.AutoCanBusType;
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
import android.widget.ImageButton;
import android.widget.LinearLayout;
import com.hcn.common.*;
import static android.carsource.McuConstant.*;
/**
 * 
比纳瑞 江铃 奴胜S350
 * @author lhr
 *2018-09-30 
 */
public class Decoder_BNR_JMC extends CanDataBaseDecorder{
	private static String TAG=MyContants.TAG+"bnr jmc-->";
	protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null; 
    private RadarOnClick mRadarOnClick = null;
	
	 private  CanData_BNR_JMC mCanbusData;
		int[][] Menu  = { 
			 //	{ R.drawable.can_setting, R.string. main_canset},    
			//	{ R.drawable.can_panorama, R.string.raz_chAn_cam }, 
				};  
		int[][] Menu_360  = { 
				 //	{ R.drawable.can_setting, R.string. main_canset},    
					{ R.drawable.can_panorama, R.string.raz_chAn_cam },
					};  
		public int[][] getMainMenuItemData() {    
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_JMC_NS_360) {
				return Menu_360;
			}
			return Menu  ;
		}
	 
	public Decoder_BNR_JMC(Context mContext) {
		super(mContext);
		if (mCanbusData == null) {
			mCanbusData = new CanData_BNR_JMC();
		}   
		air_obj=new AIR();
	    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj); 
        mDoorView = new CanDoorWindow(R.layout.door_layout);
     
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
         
    	    mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
    	    
    	    mRadarOnClick = new ChangAnRadarOnClick();
    	   
    			mRadarVedioView.SetRadarDisplay(0, true); 
    	  mRadarOnClick = new ChangAnRadarOnClick();
    	  
    	  if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_JMC_NS_360) {
    	   mRadarVedioView.SetRadarDisplay(1, true);
 			mRadarVedioView.setRadarOnClick(mRadarOnClick);
    	  }
 			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
 	            @Override
 	            public void OnTouch(View v, MotionEvent  event) {
 	            	switch(event.getAction())
 	            	{
 	            	case MotionEvent.ACTION_DOWN:  
 	            		Log.i(TAG, "touch ");
 	            		layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
 	            		layout_360_ctrl.setVisibility(View.GONE);
 	 					layout_360_ctrl=null;
 	 					imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
 	 					imgv.setVisibility(View.GONE);
 	 					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
 	 					camera_close.setVisibility(View.VISIBLE);
 	 					camera_close=null;
 	 				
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

	@Override
	public void RequestData() {
		sendStringCmd("810101"); //connect cmd
		sendStringCmd("90017F");
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanData_BNR_JMC();
		}
		return mCanbusData;
	}

	 private byte [] airArr=null;  
	 private byte [] carinfoArr=null;
 
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub 
		 
		switch(pData[0])
		{
		case 0x20:
			if(!Util.checkDiff(pData,carinfoArr,pData[1],2))
			{
				return false;
			}  
			ReadCarInfo(pData,size);
			carinfoArr=pData;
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
		case 0x24: 
				ReadRadarInfo(pData, size);  
			break;
		case 0x28:
			ReadDoorInfo(pData, size);
			break;
		case 0x30: 
			readAngleInfo(pData[3],pData[2]);
			break;
		case (byte) 0x7F:
			ReadVersionInfo(pData, size);
			break;  
		case (byte) 0xD1: // 低配不带右视   
			break;  
		}
		return false;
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
			//  mDoorView.mFront=Util.getData(pData[2],2,2);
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
	 
	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
			mRadarVedioView.mRearLeft = getRadarLevel(pData[3],4);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[4],4);
			mRadarVedioView.mRearMidRight =getRadarLevel(pData[5],4);
			mRadarVedioView.mRearRight =getRadarLevel(pData[6],4);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[3],4);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[4],4);
			mFrontRadarView.mRearMidRight =getRadarLevel(pData[5],4);
			mFrontRadarView.mRearRight =getRadarLevel(pData[6],4);
 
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
				    } 
			
					break; 
				case 7:
					Log.i(TAG, "radar data"+radarData);
				  if(radarData<8)
				    {
				    	level_temp=8-radarData;
				    } 
					Log.i(TAG, "level temp "+level_temp);
					break;
				} 
	
				return level_temp;
			} 
		 
			/**
			 * @param pData
			 * @param size
			 */ 
			int  old_outdoor_data=0;
			int temp_unit=0;
			float step =0.5f;
			private void ReadAirInfo(byte[] pData, int size) { 
				air_obj.airPower(Util.getData(pData[2],7,7));  
				air_obj.AC(Util.getData(pData[2],6,6)); 
				air_obj.rearDisFog(Util.getData(pData[2],4,4));    
				  if(Util.getData(pData[2],5,5)==0) 
				  {
					  air_obj.cycleMode(2); 
				  }else   
				  {
					  air_obj.cycleMode(1);   
				  }   
				   
				 air_obj.autoMode(Util.getData(pData[2], 3, 3)); 
				 air_obj.rearDisFog(Util.getData(pData[2],1,1));
				 
				air_obj.windMode(dealWindMode(Util.get1byteToShort(pData[3]))); 
				air_obj.windLevelMax(8); 
				air_obj.windLevel( Util.get1byteToShort(pData[4]) ); 
			  
			 
					 if((pData[5]&0xFF) == 0x00){
						 air_obj.setLeftTemp( "LOW"); 
				        }else if((pData[5]&0xFF) == 0x1E){
				        	 air_obj.setLeftTemp( "HI"); 
				        }else{  
				        	float   temp=  (15.5f+Util.get1byteToShort(pData[5])*0.5f) ;
				        		 air_obj.setLeftTemp( ""+temp+"℃");   
				        }
				       	 air_obj.setRightTemp( "ONE"); 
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
			 Log.i(TAG, "version "+isoString);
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
           	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
  			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
        	 { 
        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
        		    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
        	 }else
        	 {
        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
        	 }
            	break;
            case 0x0B:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;  
                 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x0C:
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
		//super.handleSWCLongPress();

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
		case OpandoraKeyIndex.KEY_POWER:// Power键
			PerformSWCKey(OpandoraKeyIndex.KEY_POWER,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_CALL_ON:// 长按切全景
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_JMC_NS_360) {
				send360CMD();
			}
			break; 
		default:
			break;
		}
	
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	private void send360CMD() {
		new Thread(() -> {
			// TODO Auto-generated method stub
			try {
				sendStringCmd("8C0101");
				Thread.sleep(200);
				sendStringCmd("8C0100");
				Thread.sleep(200);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}).start();
	}

	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 * 右视不显示轨迹
	 * @param pData
	 */
    private void readAngleInfo(byte dataH,byte dataL) {  
    	
    	int eps = 0;
		int direction = 0;
		eps =(int) (( (dataH&0xff)*256+Util.get1byteToShort(dataL)) );
		 
    	if(Util.getData(dataH, 7, 7)==1)
    	{
    		direction = -1;
    	    eps=(65535-eps);
    	    eps=eps/100;
    	}else
    	{
    		direction = 1;
    		eps=eps/100;
    	}  
    	eps=(int) ((eps/46f)*54);	
//		Log.i(TAG, "esp "+eps);
//		Log.i(TAG, "direction "+direction);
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
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
			int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) { }
	
	@Override
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
		super.BtInfo(type);
 
	}
	 
   @Override
public synchronized void ModeChangCallBack(int curMode, String arg1) {
	// TODO Auto-generated method stub
	super.ModeChangCallBack(curMode, arg1);

 
}
	@Override
	public boolean RadioInfo() { 
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) { 
		
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub
		
	}    
			
			public void sendStringCmd(String str)
			{
				byte [] cmdArr=null;
				cmdArr=ConvertHelper.hexString2ByteArray(str);
				sendCmdToCan(cmdArr,cmdArr.length);
				cmdArr=null;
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
				case 0x05:
					return MyContants.WM_UP; 
				}
				return 0;
			}
			
			private  ImageButton imgv=null;
			private LinearLayout layout_360_ctrl=null;
			class ChangAnRadarOnClick implements RadarOnClick{
				@Override
				public void OnClick(View v, int value, boolean fromUser) {
					switch (v.getId()) {
					case R.id.camera_change: 
						break; 
					case R.id.camera_close:
						send360CMD();
//						handle360Video(false);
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
			public String getStr(int str_id)
			{
				return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
			}
			
			@Override
			public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
				super.OnItemClickCanMenuFragment(canActivity, imageID);
				  if (imageID == R.drawable.can_panorama) {
					  send360CMD();
//					  handle360Video(true);
			        }
			}

	@Override
	public void deal360() {
		send360CMD();
//		handle360Video(true);
	}
}
