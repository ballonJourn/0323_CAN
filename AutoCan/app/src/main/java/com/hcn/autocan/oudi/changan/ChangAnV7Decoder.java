/**
 * 
 */
package com.hcn.autocan.oudi.changan;

import java.io.UnsupportedEncodingException;

import com.hcn.common.*;
import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick; 
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants; 
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

import android.content.Context;
import android.os.Message;
import android.view.View;
import android.widget.ImageButton;

/**
 * @author lhr
 *2018-08-24
 */
public class ChangAnV7Decoder extends CanDataBaseDecorder{

	/**
	 * @param mContext
	 */
	String TAG=MyContants.TAG+"ChangAnV7Decoder->";
	int[][] Menu = {
			//{ R.drawable.can_setting, R.string.main_canset }, 
			//{ R.drawable.can_tpms, R.string.TPMS }, 
			//{ R.drawable.can_power_n, R.string. main_power },  
			};
    private FrontRadarWindow mFrontRadarView = null;
    protected CanAirWindowDisp mAirView = null;
    private ChangAnData mCanbusData;
    private IAir air_obj;
    private RadarOnClick mRadarOnClick = null;
    
	public ChangAnV7Decoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
	mCanbusData=(ChangAnData) getCanbusData();
		
	    air_obj=new AIR(); 
	    mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
	    mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
    	mRadarVedioView.SetRadarDisplay(2, true);
    	mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
//	    V7 高配 带360全景
	    if(CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_CHANGAN_V7_HIGH)
	    { 
	    	 mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
				
		 if(mRadarVedioView.getLayout()!=null)
		 {  
			 //send cmd
			 byte [] cmdChange =new byte[4];
			 cmdChange[0]=(byte) 0x85;
			 cmdChange[1]=0x02;
			 cmdChange[2]=0x01;
			 cmdChange[3]=0x00;
			 sendCmdToCan(cmdChange, cmdChange.length);
			 cmdChange=null;
			 imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
			  imgv.setImageResource(R.drawable.cam_vertical);
			  mCanbusData.setCamDirection(1);
			 imgv.setVisibility(View.VISIBLE);
			
		 }
	    } 
		
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if(mCanbusData==null)
		{
			 mCanbusData= new ChangAnData();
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
		case 0x22:
			ReadPanelnfo(pData, size);
			break;
		case 0x23:
			if(!Util.checkDiff(pData,airArr,pData[1],2))
			{
				return false;
			}
			airArr=pData;
			ReadAirInfo(pData, size);
			break;
		case 0x28:
			ReadDoorInfo(pData, size);
			break;
		case 0x30:
			//原车设置无轨迹的时候则 return。
	    
			readAngleInfo(pData);
			break;
		case 0x7f:
			ReadVersionInfo(pData, size);
			break;
			
		}
		return false;
	}
	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 * @param pData
	 */
	  private void readAngleInfo(byte[] pData) {
		  
		  int eps =pData[2]*256+pData[3];
		
		  int direction =0;
		//  Log.i(TAG, "derection "+Util.getData(pData[2], 7, 7));
		if(Util.getData(pData[2], 7, 7)==1)
		{
			direction=1;
			// Log.i(TAG, "eps in left "+eps);
			eps=-eps/100;
		}else 
		{
			eps=Util.get2byteToInt(pData[2], pData[3]);
			//  Log.i(TAG, "eps in right "+eps);
			direction=-1;
			eps=eps/100; 
		} 
		
			if(mCanbusData.getCamDirection()==2&&
					CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_CHANGAN_V7_HIGH)
			{
				 direction=0;
				 eps=0;
			}
			
			// Log.i(TAG, "direction "+direction);
			//  Log.i(TAG, "angle "+eps);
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
							if(old_door_data!=pData[2])
							mDoorView.RefreshWithoutTimeout();
				}
				old_door_data=pData[2];
			}
			
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadPanelnfo(byte[] pData, int size) {
		release_type=1;
		if((pData[3] & 0xff) == 1){
			press_type=1;
			handlePannelPress(pData );
		}else if((pData[3] & 0xff) == 0){
			handleSWCRelease(mCurrentSWCKeyCode);
		} 
	
	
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

	private void ReadAirInfo(byte[] pData, int size)
	{
		air_obj.AC(Util.getData(pData[2], 6, 6));
		air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
		air_obj.frontDisFog(Util.getData(pData[2], 0, 0));
		air_obj.windMode(dealWindMode(pData[3]));
		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[4]); 	   
		if (CanApp.air_show) {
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
	public void handlePannelPress(byte[] pData) { 
		if(mCurrentSWCKeyCode != 0
					||mbSWCLongPress==true){
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		
	        switch (pData[2]&0xff) {
	            case 0x01:
	                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER; 
	                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	                break;
	            case 0x05:
	                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;  
	                break;
//	            case 0x06:
//	                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
//	                break;
	            case 0x21:
	            	goToOffset(pData[3]&0xff,OpandoraKeyIndex.KEY_VOL_ADD);
	            	break;
	            case 0x22:
	            	goToOffset(pData[3]&0xff,OpandoraKeyIndex.KEY_VOL_DEC);
	            	break;
	            case 0x29:
	            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
	            	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	break;
	            case 0x30:
	            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
	            	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	break;
	            case 0x35:
	            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
	            	break;
	            case 0x36:
	            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
	            	break;
	            case 0x37:
	            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
	            	break;
	            case 0x38:
					mCurrentSWCKeyCode= OpandoraKeyIndex.KEY_BAND;
	            	break;
	            case 0x39:
					mCurrentSWCKeyCode= OpandoraKeyIndex.KEY_BAND;
	            	break;
	            case 0x40:
	            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;  
	            	  PerformSWCKey(mCurrentSWCKeyCode);
	            	  mCurrentSWCKeyCode=0;
	            	break;
	            case 0x41:
	            		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
	            	break;
	            case 0x42:
					Util.startFileManager(mServiceContext);
	            	break;
	            case 0x43:
	            	goToOffset(pData[3], K_SCROLL_R);
	            	break;
	            case 0x44:
	            	goToOffset(pData[3], K_SCROLL_L);
	            	break;
	            case 0x45:
	            	if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
				          mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			         } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
				          mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			         }
	            	break;
	            case 0x46:
	            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
	            	break;
	            case 0x47:
	            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
	            	break;
	            default:
	                mCurrentSWCKeyCode = 0;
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
            case 0x0b:
           	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
		    	 {
		    		  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
		    	 } else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE)
		    	 {
            		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
	                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
		    	 }
            	break;
            case 0x0c:
           	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_INCALL
           	 ||BTinfo2.bt_status==BTinfo2.CALL_STATE_DIALING
           	 )
	    	 {
	    		  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
	    	 } else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE)
	    	 {
            	  	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
	                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
    	 if(mCurrentSWCKeyCode == K_POWER){
				PerformSWCKey(K_MUTE);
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
	private  ImageButton imgv;
	class ChangAnRadarOnClick implements RadarOnClick{

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			 byte [] cmdChange =new byte[4];
			 cmdChange[0]=(byte) 0x85;
			 cmdChange[1]=0x02;
			 cmdChange[2]=0x01;
			 cmdChange[3]=0x00;
			
			switch (v.getId()) {
			case R.id.camera_change:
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
				break;
			 
			default:
				break;
			}
			 sendCmdToCan(cmdChange, cmdChange.length);
			 cmdChange=null;
		}
	}
}
