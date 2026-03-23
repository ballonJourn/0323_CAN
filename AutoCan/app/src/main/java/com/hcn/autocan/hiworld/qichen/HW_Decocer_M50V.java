package com.hcn.autocan.hiworld.qichen;
import java.io.UnsupportedEncodingException;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir; 
import com.hcn.autocan.hiworld.gm.setting.MyContants; 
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
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout; 
/**
 * @author lhr
 *2018-09-30
 */
public class HW_Decocer_M50V extends CanDataBaseDecorder{
	private String TAG=MyContants.TAG+"HW_M50V-->";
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
	  
		int[][] Menu = {  
				{ R.drawable.can_panorama, R.string. panoram }, 
				};  
	  
		public int[][] getMainMenuItemData() {   
		 
			return Menu;
		}
		
	public HW_Decocer_M50V(Context mContext) {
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
 		       
 		    
 		      	if(mCanbusData.getRev_status()==1) //倒挡时，切视角是 后视角
 		      	{
 		      		  btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
 		      		btn_temp.setVisibility(View.VISIBLE );
 		      		btn_temp.setText(R.string.hw_qic_rear);
 		      		
 		      	  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(150,60); 
 		 		    lp.topMargin=100;
 		 		       btn_temp.setLayoutParams(lp);
 		 		       
 		      	 btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
		      		btn_temp.setVisibility(View.GONE );
 		      	}else  //非倒挡时 是前视角 
 		      	{
 		      	   btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
		      		btn_temp.setVisibility(View.VISIBLE );
		      		btn_temp.setText(R.string.hw_qic_front);
		      		
		      	  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(150,60); 
		 		    lp.topMargin=100;
		 		       btn_temp.setLayoutParams(lp);
		 		       
		 		       
		      	   btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
		      		btn_temp.setVisibility(View.GONE );
 		      	}
 		      	
 		        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
	      		btn_temp.setVisibility(View.GONE );
	      		
	      	   btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
	      	   btn_temp.setText(R.string.hw_qic_vision);
	      	 	
	      	    btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
		      	 btn_temp.setText(R.string.hw_qic_left);
		      	 
		      	 btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
		      	 btn_temp.setText(R.string.hw_qic_right);
		      	 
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
	}

	@Override
	public void RequestData() {
		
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
  
	 
		}
		return false;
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
		
	private void ReadCarInfo(byte[] pData, int size) {
        //方控
		mCanbusData.setRev_status(Util.getData(pData[2], 2, 2));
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
            case 0x08://上一曲，菜单左
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
               break;
              case 0x09://下一曲，菜单右
                   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                  break;
              case 0x0B:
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
	 
		private  ImageButton imgv=null;
		private LinearLayout layout_360_ctrl=null;
		class ChangAnRadarOnClick implements RadarOnClick{
			@Override
			
			public void OnClick(View v, int value, boolean fromUser) { 
				
				 byte [] cmdChange =new byte[4];
				 cmdChange[0]= 0x02;
				 cmdChange[1]=(byte) 0xFD;
				 cmdChange[2]=0x04;
				 
				switch (v.getId()) {
				case R.id.camera_change:
				{
					 cmdChange[3]=0x02;
				}
					break; 
				case R.id.crtl_360_left:
					cmdChange[3]=0x05;
					break;
				case R.id.crtl_360_right:
					cmdChange[3]=0x04;
					break;
				case R.id.crtl_360_vision_set:
					cmdChange[3]=0x03;
					break;
				case R.id.crtl_360_rear:
				case R.id.crtl_360_front:
					  cmdChange[3]=0x06;
					break;
				case R.id.camera_close:
					handle360Video(false);
					cmdChange[3]=0x02;
					break;
				default:
					break;
				}
				
				 sendCmdToCan(cmdChange, cmdChange.length);
				 cmdChange=null;
				mHandler.removeMessages(DISMISS_ICON);
				mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
			}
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

				break;
		}
	}
		  
}
