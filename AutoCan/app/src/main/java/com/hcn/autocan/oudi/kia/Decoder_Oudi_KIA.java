package com.hcn.autocan.oudi.kia;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;

import static android.carsource.McuConstant.*;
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
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.pm.ResolveInfo;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View; 
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/**
 * 欧迪起亚协议，用睿志诚的模拟器，和睿志诚的旧协议基本没差异
 *协议用：韩系车型CAN_SCI_19200_V0.23.pdf
 * @author lhr
 * 2020-05-11
 */
public class Decoder_Oudi_KIA extends CanDataBaseDecorder {
    private static String TAG = MyContants.TAG + "riase kia-->";
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;

    private CanbusData_U_KIA mCanbusData;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
            R.id.air_set_wind_up,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down
    };
    int[] VISIBLE_ID = {
            R.id.air_set_wind_mode,
    };

    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
			 	{ R.drawable.can_info, R.string.main_carinfo },
			{R.drawable.can_eq, R.string.main_caneq},
            //{ R.drawable.can_eq, R.string. main_caneq},
            //	{ R.drawable.can_air, R.string. main_carAir },
    };
    int[][] Menu_eq = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            //	{ R.drawable.can_air, R.string. main_carAir },
    };

    public int[][] getMainMenuItemData() {
        return Menu;
    }

    private UIEQDataInfo mEqDataInfo = null;
    private int lastMode = 0;   //默认FM
	    
	    //KIA 360 menu
	    private ImageButton imgv=null;
		private LinearLayout layout_kia_360=null;
		private LinearLayout layout_page1 = null;
		private LinearLayout layout_page2 = null;
		private LinearLayout layout_page3f = null;
		private LinearLayout layout_page3r = null;
		private Button poSetting = null;
    public Decoder_Oudi_KIA(Context mContext) {
        super(mContext);

        air_obj = new AIR();

        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        
    	if (mCanbusData == null) {
			mCanbusData = new CanbusData_U_KIA();
		}  
    	initSetting(); 
    	
    	if (mEqDataInfo == null) {
    	    mEqDataInfo = new UIEQDataInfo();
    	    mEqDataInfo.m_bMaxCurrVol = 35;	
		    mEqDataInfo.m_bMaxBalance = 15;
		    mEqDataInfo.m_bMaxTre = 20;
		    mEqDataInfo.m_bMaxBass = 20;
		    mEqDataInfo.m_bMaxMid = 20;
		    mEqDataInfo.m_bMaxBoom = 20;
		    
		     
		    mEqDataInfo.m_bHaveMute = false;
		    mEqDataInfo.m_bHaveReset=false;
		    mEqDataInfo.m_bHaveBoom=false;
		    mEqDataInfo.m_bHaveSpeedOfLinkage = false;
		    mEqDataInfo.m_bHaveSurroundSound = false;
		    mEqDataInfo.m_bHaveOnOffTemp= false;
		    
		    mEqDataInfo.title_sourround=getStr(R.string.bnr_nissan_hr); 
		    //mEqDataInfo.title_mid=getStr(R.string.bnr_nissan_hr_volume); 
		    mEqDataInfo.title_onOffTemp=getStr(R.string.bnr_nissan_sound_driver);
		     
    	    mEqDataInfo.setOnClickInterface(new EqPageOnClick());
    	}
    	
    	new Thread(myRunnable).start();
    	
    	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_KIA_19SANTA_IX45_A
    			|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_KIA_19SANTA_IX45_B
    			|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_KIA_19TUCSON_HI) {
    		//get views
    		layout_kia_360=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_360);
			ScrollView scrollView=(ScrollView)layout_kia_360.getParent();
			scrollView.setVisibility(View.VISIBLE);
    		layout_page1 = (LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page1);
    		layout_page2 = (LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page2);
    		layout_page3f = (LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page3_front);
    		layout_page3r = (LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page3_rear);
    		poSetting = (Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po_setting);
    		//set Click/Touch listener
    		mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
	      	mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
	       @Override
	       public void OnTouch(View v, MotionEvent  event) {
	       	switch(event.getAction())
	       	{
	       	case MotionEvent.ACTION_DOWN: 
				ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.VISIBLE );
				camera_close=null;
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_KIA_19SANTA_IX45_B){
					imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				    imgv.setVisibility(View.VISIBLE);
				}else{
					layout_kia_360.setVisibility(View.VISIBLE);
				}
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
    	
	}

	@Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null){
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class.getName());
        }else if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
    }

	@Override
	public void RequestData() {
		
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_U_KIA();
		}
		return mCanbusData;
	}

	 private byte [] carinfoArr=null;
	 private byte [] airArr=null;
	private byte [] airArr_disp=null;
	 private byte[] cutTheHead(byte[] pData) {
		 int size = pData.length-1;
		 byte [] temp=new byte [size ];
		 for(int i=0;i<size;i++) {
			 temp[i]=pData[i+1];
		 }
		 return temp;
		 
	 }
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[1])
		{
		case 0x02:
			if(!Util.checkDiff(pData,carinfoArr,pData[0],2))
			{
				return false;
			}  
			
			if(pData[0]==5) {
				ReadCarInfo_len_5(pData,size);
				carinfoArr=pData;
				return false;
			}

			ReadCarInfo(pData,size);
			carinfoArr=pData;
			break;
		case 0x03:
			if(!Util.checkDiff(pData,airArr,pData[0],2))
			{
				return false;
			} 
				ReadAirInfo(pData, size); 
			airArr=pData; 
			 mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			  NotifyUI(mCanbusData, pData[1]);
			break; 
		case 0x01:
			Log.i(TAG, "temp data "+pData[2]);
			if(pData[0]==5) {
				if(Util.get1byteToShort(pData[2])!=0xff) {
					Log.i(TAG, "outdoor "+pData[2] );
					if(Util.getData(pData[2], 7, 7)==1) {
						mCanbusData.outdoortemp = "-"+pData[2] + " ℃";
					}else {
						mCanbusData.outdoortemp = pData[2] + " ℃";
					}
					
				}
			}else if(pData[0]==6) {
				if(Util.get1byteToShort(pData[3])!=0xff) {
					mCanbusData.outdoortemp = Util.get1byteToShort(pData[3]) + "℉ ";
				}
	
				if(Util.get1byteToShort(pData[2])!=0xff) {
					if(Util.getData(pData[2], 7, 7)==1) {
						mCanbusData.outdoortemp = "-"+Util.getData(pData[2], 0, 6) + " ℃";
					}else {
						mCanbusData.outdoortemp = Util.getData(pData[2], 0, 6) + " ℃";
					}
				} 
				
			}
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			  NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x04: 
				ReadRadarInfo(pData, size);  
			break;
//		case 0x27: 
//			ReadCarMsg(pData, size);
//			break;
		case 0x05:
			ReadDoorInfo(pData, size);
			break;
		case 0x06:
			if(!Util.checkDiff(pData,airArr_disp,pData[0],2))
			{
				return false;
			}
			displayAir();
			airArr_disp=pData;
			break;
		case 0x29: 
			readAngleInfo( pData,   size);
			break;  
		case 0x7f:
			ReadVersionInfo(pData, size);
			break;
		case 0x52:
			readSettingInfo(pData, size);
			break;
		case 0x40:
			read360State(pData, size);
			break;
		case 0x41:
			readParkSetting(pData, size);
			break;
		case 0x42:
			readBackCamera(pData, size);
			break;
		case 0x51:
			readSeatChangeInfo(pData, size);
			break;
		}
		
		return false;
	}  
	private void displayAir(){
	 	if(air_obj==null) {
			return;
		}
		if(Util.isPort()){
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>=0)
					&&CanApp.air_show ) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else{
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>0)
					&&CanApp.air_show ) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}
	}
    public void changeMode() {
//		if (mICBMManager != null) { //LBW
//				Log.i(TAG, "request ----");
//				int modeNow=mCurMode;
//				Log.i(TAG, " current mode="+modeNow);
//				Log.i(TAG, "request last mode="+getLastMode());
//			  mICBMManager.request(getLastMode());
//
//		}
    }

    public int getLastMode() {
        return lastMode;
    }

    public void setLastMode(int lastMode) {
        this.lastMode = lastMode;
    }

    private void SaveFrontAvinType() {
        //当前模式 不为FRONT_AUX 的时候才请求。如果已经是FRONT_AUX 则不请求 FRONT_AUX。避免多次请求
        int modeNow = mCurMode;
//		if (mICBMManager != null&&modeNow!=AppMode.FRONT_AUX) {  //LBW
//				mICBMManager.request(AppMode.FRONT_AUX);
//		}
    }

	private void ReadEqInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub 
		Log.i(TAG, "eq data comming");
		mEqDataInfo.m_bCurrVol = (byte) (pData[2]);
		mEqDataInfo.m_bFad = (byte) (pData[6] +5);
		mEqDataInfo.m_bBal = (byte) (pData[5] +5);
		
		mEqDataInfo.m_bTre = (byte) (pData[4]+5 );
		mEqDataInfo.m_bMid = (byte) (pData[9] +5); 
		
		mEqDataInfo.m_bBass = (byte) (pData[3]+5 );
		
		mEqDataInfo.m_bSpeedOfLinkage = (byte)  pData[7 ];
		mEqDataInfo.m_bSurroundSound = (byte) pData[8];
		mEqDataInfo.m_bOnOffTemp = (byte) pData[10];
		
 mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);
 		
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
			    Rid = R.string.bnr_nissan_level_1;
			    break;
			case 2:
			    Rid = R.string.bnr_nissan_level_2;
			    break;
			case 3:
			    Rid = R.string.bnr_nissan_level_3;
			    break;
			case 4:
			    Rid = R.string.bnr_nissan_level_4;
			    break;
			case 5:
			    Rid = R.string.bnr_nissan_level_5;
			    break;
			default:
			    break;
			}
			return Rid;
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
			  mDoorView.mFront=Util.getData(pData[2],5,5);
			 mDoorView.mRear=Util.getData(pData[2],4,4);
			mDoorView.mRearLeft=Util.getData(pData[2],2,2);
			mDoorView.mRearRight=Util.getData(pData[2],3,3);
			mDoorView.mFrontLeft=Util.getData(pData[2],0,0);
			mDoorView.mFrontRight=Util.getData(pData[2],1,1);
			
			int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
					+ mDoorView.mFrontLeft + mDoorView.mFrontRight
					+ mDoorView.mRearLeft + mDoorView.mRearRight;
			if (nIsHasOneOpen == 0 ) {
				mDoorView.HideMsg();
			} else { 
						if(old_door_data!=Util.getData(pData[2], 0, 5))
						mDoorView.RefreshWithoutTimeout();
			}
			old_door_data=Util.getData(pData[2], 0, 5);
		}
	
		
	private void ReadCarInfo_len_5(byte[] pData, int size) {
		Log.i(TAG, "kia +key len 5  "+(pData[2] & 0xff) );
		release_type=1; 
		if((pData[2] & 0xff) != 0){
			press_type=1; 
			handleSWCPress(pData[2] & 0xFF);
		}else if((pData[2] & 0xff) == 0){ 
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}
	private void ReadCarInfo(byte[] pData, int size) {
        //方控
		release_type=1;
		if((pData[3] & 0xff) == 1 || (pData[3] & 0xff) == 2){//长按时按下只发2不发1
			press_type=1;
			handleSWCPress(pData[2] & 0xFF);
		}else if((pData[3] & 0xff) == 0){
			handleSWCRelease(mCurrentSWCKeyCode);
		} 
	}
	 
	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
			mRadarVedioView.mRearLeft = getRadarLevel(Util.getData(pData[3], 6, 7) ,4);
			mRadarVedioView.mRearMidLeft = getRadarLevel(Util.getData(pData[3], 4, 5),4);
			mRadarVedioView.mRearMidRight =getRadarLevel(Util.getData(pData[3], 2, 3),4);
			mRadarVedioView.mRearRight =getRadarLevel(Util.getData(pData[3], 0, 1),4);
			mFrontRadarView.mRearLeft = getRadarLevel(Util.getData(pData[3], 6, 7),4);
			mFrontRadarView.mRearMidLeft = getRadarLevel(Util.getData(pData[3], 4, 5),4);
			mFrontRadarView.mRearMidRight =getRadarLevel(Util.getData(pData[3], 2, 3),4);
			mFrontRadarView.mRearRight =getRadarLevel(Util.getData(pData[3], 0, 1),4);
		  
			mRadarVedioView.mFrontLeft = getRadarLevel(Util.getData(pData[2], 6, 7),4);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(Util.getData(pData[2], 4, 5),4);
			mRadarVedioView.mFrontMidRight = getRadarLevel(Util.getData(pData[2], 2, 3),4);
			mRadarVedioView.mFrontRight = getRadarLevel(Util.getData(pData[2], 0, 1),4);
			mFrontRadarView.mFrontLeft = getRadarLevel(Util.getData(pData[2], 6, 7),4);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(Util.getData(pData[2], 4,5),4);
			mFrontRadarView.mFrontMidRight =getRadarLevel(Util.getData(pData[2], 2, 3),4);
			mFrontRadarView.mFrontRight = getRadarLevel(Util.getData(pData[2], 0, 1),4); 
		   
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	 
		if (mFrontRadarView.getShow()) {
			mFrontRadarView.RefreshUpdata();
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
				    	level_temp=1;
				    }else if(radarData==2)
				    {
				    	level_temp=4;
				    }else if(radarData==3)
				    {
				    	level_temp=7;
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
				    }
					break;
				case 6: 
					if(radarData==1)
				    {
				    	level_temp=7;
				    }else if(radarData==2)
				    {
				    	level_temp=5;
				    }else if(radarData==3)
				    {
				    	level_temp=4;
				    }else if(radarData==4)
				    {
				    	level_temp=3;
				    } else if(radarData==5)
				    {
				    	level_temp=2;
				    }else if(radarData==6)
				    {
				    	level_temp=1;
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
			 Log.i(TAG, "lhr version "+isoString);
			mCanbusData.CanVersion = isoString;
			 mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		        NotifyUI(mCanbusData, pData[1]); 
	}

	/**
	 * @param pData
	 * @param size
	 */ 
	int  old_outdoor_data=0;
	int temp_unit=0;
	float step =0.5f;
	int old_rear_data=0;
	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.windLevelMax(8); 
		air_obj.windLevel( Util.get1byteToShort(pData[4])); 
		
		if(Util.getData(pData[5], 7, 7)==1) {
			 air_obj.cycleMode(1); 
		}else {
			air_obj.cycleMode(2); 
		}
		 air_obj.rearDisFog(Util.getData(pData[5],5,5));
		 air_obj.frontDisFog(Util.getData(pData[5],6,6));
		
		 air_obj.AC(Util.getData(pData[5],0,0)); 
		 air_obj.Sync(Util.getData(pData[5], 1, 1));
		 air_obj.autoMode(Util.getData(pData[5], 2, 2));
		 
//		air_obj.airPower(Util.getData(pData[2],0,0));  
		
		air_obj.windMode(dealWindMode(Util.getData(pData[5],3,4)));  
		// air_obj.dual(Util.getData(pData[3], 0, 0)); 
		 
		 float left_temp=0;
		 float right_temp=0;
		 left_temp=pData[2];
		 right_temp=pData[3];
		 Log.i(TAG, "left temp "+left_temp);
		 if(left_temp==(byte)0xFF) {
			 air_obj.setLeftTemp("_._");
		 }else if(left_temp>=0&&left_temp<=30) {
			  if(left_temp==0) {
				  air_obj.setLeftTemp("LO");
			  }else if(left_temp==30) {
				  air_obj.setLeftTemp("HI");
			  }else {
				  air_obj.setLeftTemp(""+(17+left_temp*0.5)+"℃");
			  }
		 }else if(left_temp>=62&&left_temp<=90) {
			 air_obj.setLeftTemp(""+left_temp+"℉");
		 }
		 
		 Log.i(TAG, "right temp "+right_temp);
		 if(right_temp==(byte)0xFF) {
			 air_obj.setRightTemp("_._");
		 }else if(right_temp>=0&&right_temp<=30) {
			  if(right_temp==0) {
				  air_obj.setRightTemp("LO");
			  }else if(right_temp==30) {
				  air_obj.setRightTemp("HI");
			  }else {
				  air_obj.setRightTemp(""+(17+right_temp*0.5)+"℃");
			  }
		 }else if(right_temp>=62&&right_temp<=90) {
			 air_obj.setRightTemp(""+right_temp+"℉");
		 }	 
 
       try {
    	   if((pData[0]==0x0a) ) {
  			 float left_temp_rear=0;
  			 left_temp_rear=pData[6];
  			 int wind_level=Util.get1byteToShort(pData[7]);
  			 //风速不为0 且数据发生变化才刷新后空调
  			 if(wind_level!=0&& old_rear_data!=Util.get2byteToInt(pData[6],pData[7])){
				 Log.i(TAG, "left temp "+left_temp);
				 if(left_temp_rear==(byte)0xFF) {
					 air_obj.setLeftTemp("_._");
				 }else if(left_temp_rear>=0&&left_temp_rear<=30) {
					 if(left_temp_rear==0) {
						 air_obj.setLeftTemp("LOW");
					 }else if(left_temp_rear==32) {
						 air_obj.setLeftTemp("HIGH");
					 }else {
						 air_obj.setLeftTemp(""+(17+left_temp_rear*0.5)+"℃");
					 }
				 }

				 air_obj.setRightTemp("REAR");
				 air_obj.windLevel(wind_level);
				 old_rear_data=Util.get2byteToInt(pData[6],pData[7]);
			 }

  		 }

		   if((pData[0]==0x0b) ){
			   air_obj.setAirQuality(pData[8]);
		   }
	} catch (Exception e) {
		Log.i(TAG, "Err in read air data");
	}



		if(Util.isPort()){
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>=0)
					&&CanApp.air_show ) { 
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else{
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>0)
					&&CanApp.air_show ) { 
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
        	case  0x10:
        		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
        	break;
        	case 0x11:
        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
        		break;
            case 0x12:
         	   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
         	break;
         case 0x13:
         	   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
         	break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;  
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;  
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x84:
            case 0x19:
            	goToOffset(1,  OpandoraKeyIndex.KEY_VOL_ADD); 
            	break;
            case 0x85:
            case 0x1A:
            	goToOffset(1,  OpandoraKeyIndex.KEY_VOL_DEC); 
            	break; 
            case 0x16:
            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
    			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
	        	 {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
	        	 }else
	        	 {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
	        	 }
            	break;
            case 0x17:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
            	break;
            case 0x30:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
            	break; 
            case 0x18:
            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;  
                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break; 
            case 0x1B:
            	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_KIA_KX5_H
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_KIA_K3) {
            		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
            	}else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;//K_BAND;
                }
                break;
            case 0x1C:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_KIA_KX5_H
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_KIA_K3) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;//K_NAVI;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;//K_MUSIC;
                }
                break;
            case 0x1D:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_KIA_KS ||
                        CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_KIA_KX4) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP; // K_PREV;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                            BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;// K_BT;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;//K_HANGDOWN;
                    }
                }
                break;
            case 0x1E:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_KIA_KX4
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_KIA_KS
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_KIA_K3) {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                            BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;// K_BT;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;//K_HANGDOWN;
                    }

                } else {
                    mCurrentSWCKeyCode = K_BACKLIGHT;
                }
            	break;
			case 0x1F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
            case 0x20:
            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x21:
            case 0x22:
            case 0x23:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
            	break;  
            case 0x24:
            	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_KIA_KX4||
    			CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_KIA_KS) {
                    mCurrentSWCKeyCode = K_BACKLIGHT;
            	}else {
            		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
            	}
            	break;
            case 0x25:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
            	break;
            case 0x26:
            	 goToOffset(1,  OpandoraKeyIndex.KEY_SMART_CCW);
            	break;
            case 0x27:
            	 goToOffset(1,  OpandoraKeyIndex.KEY_SMART_CW);
            	break;
            case 0x28://UVO
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x29:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_KIA_KX5_H
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_KIA_K3) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND ;//K_BAND;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;//K_HOME;
                }
                break;
            case 0x2A:
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND ;//K_BAND;
            	break;
            case 0x2C:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
            	break;
            case 0x2D:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
            	break;
            case 0x2E:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
            	break;
            case 0x2F:
            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x31:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
            	break;
            case 0x32:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
            	break;
            case 0x33:
           	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
        	 {
        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
        	 }else
        	 {
        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
        	 }
            	break;
            case 0x34:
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
                        KEY_LONG_PRESS);
                break;
		case OpandoraKeyIndex.KEY_SEEK_DOWN:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
                        KEY_LONG_PRESS);
                break;
		case OpandoraKeyIndex.KEY_SEEK_STEP_UP:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,
                        KEY_LONG_PRESS);
                break;
		case OpandoraKeyIndex.KEY_SEEK_STEP_DOWN:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
                        KEY_LONG_PRESS);
                break;
		case OpandoraKeyIndex.KEY_POWER:// Power键
			PerformSWCKey(OpandoraKeyIndex.KEY_POWER,
                        KEY_LONG_PRESS);
                break;
		case OpandoraKeyIndex.KEY_CALL_ON:// 长按为挂电话
			PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
                break;
		case OpandoraKeyIndex.KEY_MODE:// 长按切源为进设置
            PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
                break;
            case OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_XTRAIL_360) {
                    sendStringCmd("C70101");
                }
                break;
            default:
                break;
        }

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
			return MyContants.WM_DOWN; 
		case 0x03:
			return MyContants.WM_PARALLEL_DOWN; 
//		case 0x04:
//			return MyContants.WM_UP_DOWN;  
//		case 0x05:
//			return MyContants.WM_UP;
		 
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
	 * @param pData
	 */
    private void readAngleInfo( byte[] pData, int size) {
    	  
    	if(mCanbusData.getRightVideo()==1) {
			 CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
			 return ;
		}
    	byte dataH=pData[2];
    	byte dataL=pData[3];
    	
    	int eps = 0;
		int direction = 0;
		eps =(int) (( (dataH&0x7f)*256+Util.get1byteToShort(dataL)) );
		 
    	if(Util.getData(dataH, 7, 7)==1)
    	{
    		direction = -1;
    		eps=eps/100;
    	}else
    	{
    		direction = 1; 
    	    eps=eps/100;
    	
    	}  
		Log.i(TAG, "esp "+eps);
		Log.i(TAG, "direction "+direction);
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
			int mHour, int mMinute, int mSecond) { 
		// TODO Auto-generated method stub
		byte mediaArr[]=new byte[0x08];
		mediaArr[0]=(byte) 0x0A;
		mediaArr[1]=(byte)0x09;
		mediaArr[2]=(byte)0x16; 
//		mediaArr[4]=Util.LoByte((char)mTotleIndex);
//		mediaArr[5]=Util.HiByte((char)mTotleIndex);
		mediaArr[3]=Util.LoByte((char)mCurrentIndex);
		mediaArr[4]=Util.HiByte((char)mCurrentIndex);
		mediaArr[5]=(byte) mHour;  
		mediaArr[6]=(byte) mMinute;  
		mediaArr[7]=(byte) mSecond; 
		sendCmdToCan(mediaArr, mediaArr.length);
		mediaArr=null;
	}
	
	private int old_state_bt=0;
	@Override
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
		super.BtInfo(type); 
		byte btArr[]=new byte[0x04];
		btArr[0]=(byte) 0x06;
		btArr[1]=(byte)0x09;
		btArr[2]=(byte)0x0B;
		int btStatus=0;
		Log.i(TAG, "bt status "+BTinfo2.bt_status);
		if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_DIALING) {
			btArr[3]=(byte)0x03;
			sendCmdToCan(btArr, btArr.length);
		}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_INCALL) {
			btArr[3]=(byte)0x02;
			sendCmdToCan(btArr, btArr.length);
		}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_RINGING) {
			btArr[3]=(byte)0x01;
			sendCmdToCan(btArr, btArr.length);
		}
		if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_FREE) {
			Log.i(TAG, "BTinfo.state "+BTinfo.state);
		 if(BTinfo.state ==3) //bt conn
			{
				btArr[3]=(byte)0x04;
				sendCmdToCan(btArr, btArr.length);
			}  else {
				btArr[3]=(byte)0x05;
				sendCmdToCan(btArr, btArr.length);
			}
		}
		 
//		if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_FREE) {
//			btArr[3]=(byte)0x04;
//			sendCmdToCan(btArr, btArr.length);
//		} 
//		// 0 disconnect //1 connecting //2 disconnecting //3 connected
		int btConn=0; 
		
		Log.i(TAG, "state "+BTinfo.state); 
		//蓝牙连接 状态有变化才发
		if(old_state_bt!=BTinfo.state) {
					if(BTinfo.state ==0){
						btArr[3]=(byte)0x05;
						sendCmdToCan(btArr, btArr.length);
					}else if(BTinfo.state ==1)
					{ 
					}else if(BTinfo.state ==3)
					{
						btArr[3]=(byte)0x04;
						sendCmdToCan(btArr, btArr.length);
					}   
		}
		
		old_state_bt=BTinfo.state;
	}
	
	public void  sendSrcCmd(byte [] srcCmd,String cmd,int offset)
	{
		try {
			if(cmd.length()==0||cmd==null||srcCmd==null) {
				return;
			}
			byte[] tem=null;
			int temp=0;
			int i=0;
			Log.i(TAG, "cmd str "+cmd);
			
			try {
				tem=new byte[cmd.getBytes("ISO-8859-1").length];
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				tem=cmd.getBytes("ISO-8859-1");
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			if(tem.length>srcCmd.length-offset)
				temp=srcCmd.length -offset;
			else 
				temp=tem.length;
			 
			for(i=0;i<temp;i++)
			{ 
				srcCmd[i+offset]= tem[i];	 
				
			}
			
				sendCmdToCan(srcCmd, srcCmd.length); 
		} catch (Exception e) {
			// TODO: handle exception
			Log.i(TAG, "send err "+e.getMessage());
		}
		
	}
	
	/**
	 * 
	 * @param srcCmd 所有数据
	 * @param cmd 真实数据字符串
	 * @param offset   
	 */
	public synchronized void  sendSrcCmdByCharSet(byte [] srcCmd,String cmd,int offset,String charSet)
	{ 
		try {
		if(cmd.length()==0||cmd==null||srcCmd==null) {
			return;
		}
		byte[] tem=null;
		int temp=0;
		int i=0;
		//Log.i(TAG, "cmd str "+cmd);
		try {
			tem=new byte[cmd.getBytes(charSet).length];
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			tem=cmd.getBytes(charSet);
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if(tem.length>srcCmd.length -offset)
			temp=srcCmd.length -offset;
		else 
			temp=tem.length;
		 
		for(i=0;i<temp;i++)
		{ 
			srcCmd[i+offset]= tem[i];	 
			
		}
			sendCmdToCan(srcCmd, srcCmd.length); 
	} catch (Exception e) {
		// TODO: handle exception
		Log.i(TAG, e.getMessage());
	}
		
	}
   @Override
public synchronized void ModeChangCallBack(int curMode, String arg1) {
	// TODO Auto-generated method stub
	super.ModeChangCallBack(curMode, arg1);

	switch(curMode)
	{
	case AppMode.TUNER:
		//sendStringCmd("820101");
		 sendStringCmd("C0020101");
		break;
	case AppMode.MUSIC:
	case AppMode.VIDEO:
	//	sendStringCmd("820104");
		 sendStringCmd("C0020813");
		break;
	case AppMode.AUX:
		//sendStringCmd("820103");
		sendStringCmd("C0080730000000000000");
		break;
	case AppMode.BTA2DP:
		//sendStringCmd("820106");
		//sendStringCmd("C0020B40");
		break;
	}
	if(curMode!=AppMode.TUNER
			&&curMode!=AppMode.MUSIC
			&&curMode!=AppMode.VIDEO
			&&curMode!=AppMode.AUX
			&&curMode!=AppMode.BTA2DP ) {
		sendStringCmd("C0080000000000000000");
	}
}
	@Override
	public boolean RadioInfo() { 
		byte radioArr[]=new byte[0x06];
		radioArr[0]=0x08;
		radioArr[1]=0x09;
		radioArr[2]=0x02;
		radioArr[3]=0x00;
		radioArr[4]=0x00;
		Log.i(TAG, "RadioInfoData.RadioInfo_Freq "+RadioInfoData.RadioInfo_Freq);
		
		if(RadioInfoData.RadioInfo_band<3) //fm
		{
			radioArr[3]=0x00;
			radioArr[4]=(byte) ( (RadioInfoData.RadioInfo_Freq/100)&0xff);
			radioArr[5]=(byte) ((RadioInfoData.RadioInfo_Freq%100)&0xff);
		}else { //am
			radioArr[3]=0x04;
			radioArr[4]=(byte) ((RadioInfoData.RadioInfo_Freq/100)&0xff);
			radioArr[5]=(byte) ((RadioInfoData.RadioInfo_Freq%100)>>8&0xff);
		}  
		sendCmdToCan(radioArr, radioArr.length);
		radioArr=null;
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
//		int int_mute=0;
//		if(isMute) {
//			int_mute=1;
//		}else {
//			int_mute=0;
//		}
//		byte volumeArr[]=new byte[3];
//		volumeArr[0]=(byte) 0xC4;
//		volumeArr[1]=0x01;
//		volumeArr[2]=(byte) (int_mute<<7|vol);
//		sendCmdToCan(volumeArr, volumeArr.length);
//		volumeArr=null;
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub
		
	}
	
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		 byte cmdByte[] = new byte[7];
		 cmdByte[0]=(byte) 0xE1;
		 cmdByte[1]=(byte) 0x05;
		 cmdByte[2]=0x00;
		 cmdByte[3]=0x00; 
		 cmdByte[4]=0x00; 
		 cmdByte[5]=0x00; 
		 cmdByte[6]=0x00; 
		switch(v.getId())
		{ 
		case R.id.air_set_air_off_on:
			  if(event.getAction()==MotionEvent.ACTION_UP)
				{  
				  cmdByte[2]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{  
					  cmdByte[2]=(byte) 0x80;
					}
			  
				break;
				
		case R.id.air_set_ac: 
			if(event.getAction()==MotionEvent.ACTION_UP)
			{  
				cmdByte[2]=(byte) 0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{  
				cmdByte[2]=(byte) 0x02;
				}
			break; 
		case R.id.air_set_auto:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{  
				cmdByte[2]=(byte) 0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{  
				cmdByte[2]=(byte) 0x20;
				}
			break;
		case R.id.air_set_dual:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{  
				cmdByte[3]=(byte) 0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{  
				cmdByte[3]=(byte) 0x08;
				}
			break; 
		case R.id.air_set_fornt_heat_sp:
			
			if(event.getAction()==MotionEvent.ACTION_UP)
			{  
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{  
				}
			break;
		case R.id.air_set_fornt_heat:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{  
				cmdByte[2]=(byte) 0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{  
				cmdByte[2]=(byte) 0x10;
				}
			break;
		case R.id.air_set_back_heat:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{  
				cmdByte[3]=(byte) 0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{  
				cmdByte[3]=(byte) 0x04;
				}
			break; 
		case R.id.air_set_cycle_btn: 
						if(event.getAction()==MotionEvent.ACTION_UP)
						{  
							cmdByte[2]=(byte) 0x00;
						} else if(event.getAction()==MotionEvent.ACTION_DOWN)
						{  
							cmdByte[2]=(byte) 0x08;
							} 
			break;
		case R.id.air_set_wind_down: 
			if(event.getAction()==MotionEvent.ACTION_UP)
			{  
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{  
				}
			break;
	case R.id.air_set_wind_palle: 
		if(event.getAction()==MotionEvent.ACTION_UP)
		{  
		} else if(event.getAction()==MotionEvent.ACTION_DOWN)
		{  
			}
		break;
	 
	case R.id.air_set_fan_add: 
		if(event.getAction()==MotionEvent.ACTION_UP)
		{  
			cmdByte[3]=(byte) 0x00;
		} else if(event.getAction()==MotionEvent.ACTION_DOWN)
		{  
			cmdByte[3]=(byte) 0x02;
			}
		break;
	case R.id.air_set_fan_dec: 
		if(event.getAction()==MotionEvent.ACTION_UP)
		{  
			cmdByte[3]=(byte) 0x00;
		} else if(event.getAction()==MotionEvent.ACTION_DOWN)
		{ 
			cmdByte[3]=(byte) 0x01;
			}
		break;
		case R.id.air_set_left_t_add:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
				cmdByte[5]=(byte) 0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				cmdByte[5]=(byte) 0x02;
				}
			break;
		case R.id.air_set_left_t_dec:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
				cmdByte[5]=(byte) 0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				cmdByte[5]=(byte) 0x01;
				}
			break;   
		case R.id.air_set_right_t_add:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
				cmdByte[6]=(byte) 0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				cmdByte[6]=(byte) 0x02;
				}
			break;   
		case R.id.air_set_right_t_dec:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
				cmdByte[6]=(byte) 0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				cmdByte[6]=(byte) 0x01;
				}
			break;   
		case R.id.air_set_wind_pall_down:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{  
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{  
				}
			break;
		case R.id.air_set_wind_up_down:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{  
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
			 
				}
			break;
		case R.id.air_set_wind_mode:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
				cmdByte[2]=(byte) 0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				cmdByte[2]=(byte) 0x40;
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
	 
			@Override
			public void AccOffOnStatus(int AccOn) {
				// TODO Auto-generated method stub
				super.AccOffOnStatus(AccOn);
				//acc 上电时，发送时间信息。
				if(AccOn==1)
				{
					   sendTimeInfo(); 
						sendStringCmd("050400");
				}else if(AccOn==0) {
					sendStringCmd("050401");
				}
			}
			@Override
			public void TimeChangCallBack() {
				// TODO Auto-generated method stub
				super.TimeChangCallBack();
				   sendTimeInfo();
			} 
		 
			 Time time = null;
			 int old_minute=-1; 
			 GregorianCalendar ca = null;  
				private void sendTimeInfo()
				{ 
					ContentResolver cv = null;  
					 String strTimeFormat =  null; 
					 cv = CanApp.GetInstance().getContentResolver();  
					  strTimeFormat =  android.provider.Settings.System.getString(cv,
												android.provider.Settings.System.TIME_12_24);
					  int timeFormat=0;
					  if(strTimeFormat!=null && strTimeFormat.equals("24"))
					   {
						  timeFormat=0x00;
					   }else
					   {
						   timeFormat=1;
					   }
					  
					time = new Time();
					time.setToNow();
					ca = new GregorianCalendar();  
					if(old_minute==time.minute)
					{ 
						time=null;
						ca = null;  
						return;
					} 
 				 
					byte []srcCmd=new byte[5];  
					for(int index=0;index<srcCmd.length;index++)
					{
						srcCmd[index]=0x00; 
					}
					srcCmd[0] = (byte) 0x07;
					srcCmd[1] = (byte) 0x06;   
					srcCmd[2] = (byte) time.minute;
					srcCmd[3]=(byte) ( time.hour );
				   
				   if(timeFormat==0) { //24
					   srcCmd[4]=0x01; 
				   }else { 
					   srcCmd[4]=0x00; 
				   } 
					 old_minute=time.minute;
					sendCmdToCan(srcCmd, srcCmd.length);

				if (time.second%3==0x00){
					byte[] carTypeData = new byte[4];
					carTypeData[0] = 0x06;
					carTypeData[1] = (byte) 0xEE;
					carTypeData[2] = 0x20;

					if(CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_KIA_ZP) {
						carTypeData[3]=0x01;
						sendCmdToCan(carTypeData, carTypeData.length);
					}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_KIA_TS){
						carTypeData[3]=0x02;
						sendCmdToCan(carTypeData, carTypeData.length);
					}
				}
			}
						
				
	//设置项
	ISettingItem item_Language=null;  
	ISettingItem item_blind=null;
	//
	ISettingItem item_air_system=null;
	ISettingItem item_seat_3left=null;
	ISettingItem item_seat_3right=null;
	ISettingItem item_swc_heat=null;
	ISettingItem item_seat_heat=null;
	ISettingItem item_seat_change=null;//relate to hasSeatChange
	ISettingItem item_back_camera=null;
	
	ArrayList<ISettingItem> settingList=null; 
	IMenuItem menuSetting =null; 
		 
	String  str_language[][]=
		{{getStr(R.string.raise_hd_ch),getStr(R.string.raise_hd_eng)  }
		,{"06030100","06030101" }}; 
		
	String  str_blind[][]=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
		 ,{"06830102","06830101" }}; 
	
	
		private void initSetting() {
			if(item_Language==null) {
				item_Language=new SettingItem(); 
				item_blind=new SettingItem();
				item_air_system=new SettingItem(); 
				item_seat_3left=new SettingItem(); 
				item_seat_3right=new SettingItem(); 
				item_swc_heat=new SettingItem(); 
				item_seat_heat=new SettingItem(); 
				item_seat_change=new SettingItem(); 
				item_back_camera=new SettingItem(); 
				 
				settingList=new ArrayList<ISettingItem>();
				menuSetting =new MenuItem(); 
			}
			item_Language.setItemTitle(getStr(R.string.hw_gm_private_language));
			item_Language.setItemDialogStr(str_language); 
			item_Language.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			item_blind.setItemTitle(getStr(R.string.raise_kia_blind));
			item_blind.setItemDialogStr(str_blind); 
			item_blind.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			
			//
			String  air_system[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
			  ,{"06830202","06830201" }}; 
			item_air_system.setItemTitle(getStr(R.string.kia_air_system));
			item_air_system.setItemDialogStr(air_system); 
			item_air_system.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			
			String  seat_3left[][]=
				{{getStr(R.string.kia_fold),getStr(R.string.kia_unfold)  }
				  ,{"06830301","06830302" }}; 
			item_seat_3left.setItemTitle(getStr(R.string.kia_seat_3left));
			item_seat_3left.setItemDialogStr(seat_3left); 
			item_seat_3left.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			
			String  seat_3right[][]=
				{{getStr(R.string.kia_fold),getStr(R.string.kia_unfold)  }
				  ,{"06830401","06830402" }}; 
			item_seat_3right.setItemTitle(getStr(R.string.kia_seat_3right));
			item_seat_3right.setItemDialogStr(seat_3right); 
			item_seat_3right.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			
			String  swc_heat[][]=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
				  ,{"06830502","06830501" }};
			item_swc_heat.setItemTitle(getStr(R.string.kia_swc_heat));
			item_swc_heat.setItemDialogStr(swc_heat); 
			item_swc_heat.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			
			String  seat_heat[][]=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
				  ,{"06830602","06830601" }};
			item_seat_heat.setItemTitle(getStr(R.string.kia_seat_heat));
			item_seat_heat.setItemDialogStr(seat_heat); 
			item_seat_heat.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			
			String  seat_change[][]=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
				  ,{"06830702","06830701" }};
			item_seat_change.setItemTitle(getStr(R.string.kia_seat_change));
			item_seat_change.setItemDialogStr(seat_change); 
			item_seat_change.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			
			String  back_camera[][]=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
				  ,{"06830802","06830801" }};
			item_back_camera.setItemTitle(getStr(R.string.kia_back_camera));
			item_back_camera.setItemDialogStr(back_camera); 
			item_back_camera.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			//
			settingList.clear();
			settingList = addToSettingItem(settingList, item_Language);
			settingList = addToSettingItem(settingList, item_blind);
			settingList = addToSettingItem(settingList, item_air_system);


			menuSetting.setMenuTitle(getStr(R.string.raise_hd_set_one));
			menuSetting.setSettingItem(settingList);  
			allMenu=addToMenu(allMenu, menuSetting);
		} 
	
		private void readSettingInfo(byte[] pData, int size){
			if(pData[2] == 0x02){
				if(pData[3] == 0x02)
					item_air_system.setItemIndex(0);
				else
					item_air_system.setItemIndex(1);
			}
			
			if(pData[2] == 0x03){
				item_seat_3left.setItemIndex(pData[3]-1);
			}
			if(pData[2] == 0x04){
				item_seat_3right.setItemIndex(pData[3]-1);
			}
			
			if(pData[2] == 0x05){
				if(pData[3] == 0x02)
					item_swc_heat.setItemIndex(0);
				else
					item_swc_heat.setItemIndex(1);
			}
			if(pData[2] == 0x06){
				if(pData[3] == 0x02)
					item_seat_heat.setItemIndex(0);
				else
					item_seat_heat.setItemIndex(1);
			}
			if(pData[2] == 0x07){
				if(pData[3] == 0x02){
					item_seat_change.setItemIndex(0);
					hasSeatChange = 0;
				}
				else{
					item_seat_change.setItemIndex(1);
					hasSeatChange = 1;
				}
			}
			if(pData[2] == 0x08){
				if(pData[3] == 0x02)
					item_back_camera.setItemIndex(0);
				else
					item_back_camera.setItemIndex(1);
			}
			
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
		
		@Override
		public void callBackSetClick(ISettingItem iSettingItem, int which) {
			super.callBackSetClick(iSettingItem, which);
			if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_gm_private_language)))
			{
				item_Language.setItemIndex(which);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
			}else if(iSettingItem.getItemTitle().equals(getStr(R.string.raise_kia_blind))) {
				item_blind.setItemIndex(which);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
			}
		}
		
		@Override
		public void callBackSetClickLeft(ISettingItem iSettingItem) {
			// TODO Auto-generated method stub
			super.callBackSetClickLeft(iSettingItem);  
		}
		
		@Override
		public void callBackSetClickRight(ISettingItem iSettingItem) {
			// TODO Auto-generated method stub
			super.callBackSetClickRight(iSettingItem);  
		}
		
		public ArrayList<IMenuItem> getMenuItemList()
		{
			return allMenu;
		} 
		//设置end
		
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
		 boolean key_press=false;
		 boolean key_release=false;
		 int right_v=0;
		private void ReadRightVideo(byte[] pData, int size) {
			if (mCanbusData.getRightVideo() == 1) //打开右视
			{
				handleRightVideo(true);
			}

			if (mCanbusData.getRightVideo() == 0) {
				handleRightVideo(false);
			}
		}
	 
		 public  Runnable myRunnable=new Runnable() {
				@Override
				public void run() {
					try { 
						Thread.sleep(3000);
						sendStringCmd("050400");
						Thread.sleep(500);
					 	sendStringCmd("06907F00"); //connect cmd
						Thread.sleep(500);  
					} catch (InterruptedException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			};   
			
			public void sendStringCmd(String str)
			{
				byte [] cmdArr=null;
				cmdArr=ConvertHelper.hexString2ByteArray(str);
				sendCmdToCan(cmdArr,cmdArr.length);
				cmdArr=null;
			}
			
			class ChangAnRadarOnClick implements RadarOnClick{
				@Override
				
				public void OnClick(View v, int value, boolean fromUser) {  
 
					//0x84
					byte[] data = new byte[3];
					//0x85
					byte[] cmd = new byte[4];
					
					switch (v.getId()) {
					case R.id.camera_change://右视的切影像
						cmd[0] = 0x06;
						cmd[1] = (byte)0x83;
						cmd[2] = 0x09;
						cmd[3] = 0x01;
						sendCmdToCan(cmd, cmd.length);
						break;  
					case R.id.btn_hide_right_radar:
						mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
						break;
					case R.id.btn_show_right_radar:
						mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
						break;   
					case R.id.camera_close:
			              handle360Video(false);
						break;
					//页面切换
					case R.id.kia_po_setting://切入page2，隐藏page1与自身
						layout_page2.setVisibility(View.VISIBLE);
						layout_page1.setVisibility(View.GONE);
						poSetting.setVisibility(View.GONE);
						break;
					case R.id.kia_page2_back://返回page1，显示setting
						layout_page2.setVisibility(View.GONE);
						layout_page1.setVisibility(View.VISIBLE);
						poSetting.setVisibility(View.VISIBLE);
						break;
					case R.id.kia_set3://切入page3f
						layout_page3f.setVisibility(View.VISIBLE);
						layout_page2.setVisibility(View.GONE);
						break;
					case R.id.kia_set4://切入page3r
						layout_page3r.setVisibility(View.VISIBLE);
						layout_page2.setVisibility(View.GONE);
						break;
					case R.id.kia_page3f_back://返回page2
						layout_page3f.setVisibility(View.GONE);
						layout_page2.setVisibility(View.VISIBLE);
						break;
					case R.id.kia_page3r_back://返回page2
						layout_page3r.setVisibility(View.GONE);
						layout_page2.setVisibility(View.VISIBLE);
						break;
					//发送全景指令
					case R.id.kia_po1:
						data[0] = 0x05;
						data[1] = (byte)0x84;
						data[2] = 0x01;
						sendCmdToCan(data, data.length);
						break;
					case R.id.kia_po2:
						data[0] = 0x05;
						data[1] = (byte)0x84;
						data[2] = 0x02;
						sendCmdToCan(data, data.length);
						break;
					case R.id.kia_po3:
						data[0] = 0x05;
						data[1] = (byte)0x84;
						data[2] = 0x03;
						sendCmdToCan(data, data.length);
						break;
					case R.id.kia_po4:
						data[0] = 0x05;
						data[1] = (byte)0x84;
						data[2] = 0x04;
						sendCmdToCan(data, data.length);
						break;
					case R.id.kia_po5:
						data[0] = 0x05;
						data[1] = (byte)0x84;
						data[2] = 0x05;
						sendCmdToCan(data, data.length);
						break;
					case R.id.kia_po6:
						data[0] = 0x05;
						data[1] = (byte)0x84;
						data[2] = 0x06;
						sendCmdToCan(data, data.length);
						break;
					case R.id.kia_po7:
						data[0] = 0x05;
						data[1] = (byte)0x84;
						data[2] = 0x07;
						sendCmdToCan(data, data.length);
						break;
					case R.id.kia_po8:
						data[0] = 0x05;
						data[1] = (byte)0x84;
						data[2] = 0x08;
						sendCmdToCan(data, data.length);
						break;
					case R.id.kia_po9:
						data[0] = 0x05;
						data[1] = (byte)0x84;
						data[2] = 0x09;
						sendCmdToCan(data, data.length);
						break;
					case R.id.kia_poA:
						data[0] = 0x05;
						data[1] = (byte)0x84;
						data[2] = 0x0A;
						sendCmdToCan(data, data.length);
						break;
					case R.id.kia_set1:
						cmd[0] = 0x06;
						cmd[1] = (byte)0x85;
						cmd[2] = 0x01;
						cmd[3] = (byte)(1-kia_set1);
						sendCmdToCan(cmd, cmd.length);
						break;
					case R.id.kia_set2:
						cmd[0] = 0x06;
						cmd[1] = (byte)0x85;
						cmd[2] = 0x02;
						cmd[3] = (byte)(1-kia_set2);
						sendCmdToCan(cmd, cmd.length);
						break;
					case R.id.kia_3f_1:
						cmd[0] = 0x06;
						cmd[1] = (byte)0x85;
						cmd[2] = 0x03;
						cmd[3] = 0x01;
						sendCmdToCan(cmd, cmd.length);
						break;
					case R.id.kia_3f_2:
						cmd[0] = 0x06;
						cmd[1] = (byte)0x85;
						cmd[2] = 0x03;
						cmd[3] = 0x02;
						sendCmdToCan(cmd, cmd.length);
						break;
					case R.id.kia_3f_3:
						cmd[0] = 0x06;
						cmd[1] = (byte)0x85;
						cmd[2] = 0x03;
						cmd[3] = 0x03;
						sendCmdToCan(cmd, cmd.length);
						break;
					case R.id.kia_3f_4:
						cmd[0] = 0x06;
						cmd[1] = (byte)0x85;
						cmd[2] = 0x03;
						cmd[3] = 0x04;
						sendCmdToCan(cmd, cmd.length);
						break;
					case R.id.kia_3r_1:
						cmd[0] = 0x06;
						cmd[1] = (byte)0x85;
						cmd[2] = 0x04;
						cmd[3] = 0x01;
						sendCmdToCan(cmd, cmd.length);
						break;
					case R.id.kia_3r_2:
						cmd[0] = 0x06;
						cmd[1] = (byte)0x85;
						cmd[2] = 0x04;
						cmd[3] = 0x02;
						sendCmdToCan(cmd, cmd.length);
						break;
					case R.id.kia_3r_3:
						cmd[0] = 0x06;
						cmd[1] = (byte)0x85;
						cmd[2] = 0x04;
						cmd[3] = 0x03;
						sendCmdToCan(cmd, cmd.length);
						break;
					case R.id.kia_3r_4:
						cmd[0] = 0x06;
						cmd[1] = (byte)0x85;
						cmd[2] = 0x04;
						cmd[3] = 0x04;
						sendCmdToCan(cmd, cmd.length);
						break;
					default:
						break;
					}
					myHandler.removeMessages(DISMISS_ICON);
		       		myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		       		data = null;
		       		cmd = null;
				}
			} 
				 
				private static final int DISMISS_ICON=2;
				private static final int SHOW_DIALOG=3;
				private static final int CHANG_BG=1; 
					Handler myHandler =new Handler() 
					{
						public void handleMessage(Message msg) {
							
							switch(msg.what)
							{  
						case CHANG_BG: 
							 
							break;
						case DISMISS_ICON:
							Log.i(TAG, "dismiss ctrl icon");
							layout_kia_360.setVisibility(View.GONE);
							imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				 			imgv.setVisibility(View.GONE);
				 			ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				 			camera_close.setVisibility(View.GONE);
				 			camera_close=null;
							break;
						case SHOW_DIALOG:
						 
							break;
						}
					};
				};  
				
				  public Object getPageDataInfo() {
						return mEqDataInfo;
					    }
				  
				 class EqPageOnClick implements OnClickInterface{

						@Override
						public void onClick(View v) {
						    // TODO Auto-generated method stub
						    byte[] data = new byte[0x03];
						    data[0] = (byte) 0x05;
						    data[1] = (byte) 0x05; 
						    
						    byte[] dataEq = new byte[0x05];
						    dataEq[0] = (byte) 0x07;
						    dataEq[1] = (byte) 0x08; 
						    dataEq[2]=mEqDataInfo.m_bBass;
						    dataEq[3]=mEqDataInfo.m_bMid;
						    dataEq[4]=mEqDataInfo.m_bTre;
						    
						    byte[] dataBalance = new byte[0x04];
						    dataBalance[0] = (byte) 0x06;
						    dataBalance[1] = (byte) 0x07; 
						    dataBalance[2]=mEqDataInfo.m_bFad; //前后
						    dataBalance[3]=mEqDataInfo.m_bBal; //左右
						    switch (v.getId()) {
						    case R.id.btn_reset_eq:   
								break;
						    case R.id.btn_treb_add: 
						  	  if(mEqDataInfo.m_bTre<=20) {
								  mEqDataInfo.m_bTre=(byte) (mEqDataInfo.m_bTre+1);
							  }
							  if(mEqDataInfo.m_bTre>=20) {
								  mEqDataInfo.m_bTre=20;
							  }
							  dataEq[4]=mEqDataInfo.m_bTre;
							  sendCmdToCan(dataEq, dataEq.length); 
					 
							break;
						    case R.id.btn_treb_sub: 
						    	 if(mEqDataInfo.m_bTre>=0) {
									  mEqDataInfo.m_bTre=(byte) (mEqDataInfo.m_bTre-1);
								  }
								  if(mEqDataInfo.m_bTre<=0) {
									  mEqDataInfo.m_bTre=0;
								  }
								  dataEq[4]=mEqDataInfo.m_bTre;
								  sendCmdToCan(dataEq, dataEq.length); 
							break;
						    case R.id.btn_mid_add:  
						    	  if(mEqDataInfo.m_bMid<=20) {
									  mEqDataInfo.m_bMid=(byte) (mEqDataInfo.m_bMid+1);
								  }
								  if(mEqDataInfo.m_bMid>=20) {
									  mEqDataInfo.m_bMid=20;
								  }
								  dataEq[3]=mEqDataInfo.m_bMid;
								  sendCmdToCan(dataEq, dataEq.length); 
							break;
						    case R.id.btn_mid_sub: 
						    	 if(mEqDataInfo.m_bMid>=0) {
									  mEqDataInfo.m_bMid=(byte) (mEqDataInfo.m_bMid-1);
								  }
								  if(mEqDataInfo.m_bMid<=0) {
									  mEqDataInfo.m_bMid=0;
								  }
								  dataEq[3]=mEqDataInfo.m_bMid;
								  sendCmdToCan(dataEq, dataEq.length); 
							break;
						    case R.id.btn_bass_add: 
						    	  if(mEqDataInfo.m_bBass<=20) {
									  mEqDataInfo.m_bBass=(byte) (mEqDataInfo.m_bBass+1);
								  }
								  if(mEqDataInfo.m_bBass>=20) {
									  mEqDataInfo.m_bBass=20;
								  }
								  dataEq[2]=mEqDataInfo.m_bBass;
								  sendCmdToCan(dataEq, dataEq.length); 
							break;
						    case R.id.btn_bass_sub: 
						    	 if(mEqDataInfo.m_bBass>=0) {
									  mEqDataInfo.m_bBass=(byte) (mEqDataInfo.m_bBass-1);
								  }
								  if(mEqDataInfo.m_bBass<=0) {
									  mEqDataInfo.m_bBass=0;
								  }
								  dataEq[2]=mEqDataInfo.m_bBass;
								  sendCmdToCan(dataEq, dataEq.length); 
							break;
						    case R.id.btn_balance_left: 
						    	  if(mEqDataInfo.m_bBal>=1) {
									  mEqDataInfo.m_bBal=(byte) (mEqDataInfo.m_bBal-1);
								  }
								  if(mEqDataInfo.m_bBal<=0) {
									  mEqDataInfo.m_bBal=0;
								  }
								  dataBalance[3]=mEqDataInfo.m_bBal;
								  sendCmdToCan(dataBalance, dataBalance.length); 
							break;
						    case R.id.btn_balance_right: 
						    	  if(mEqDataInfo.m_bBal<14) {
									  mEqDataInfo.m_bBal=(byte) (mEqDataInfo.m_bBal+1);
								  }
								  if(mEqDataInfo.m_bBal>=14) {
									  mEqDataInfo.m_bBal=14;
								  }
								  dataBalance[3]=mEqDataInfo.m_bBal;
								  sendCmdToCan(dataBalance, dataBalance.length); 
							break;
						    case R.id.btn_balance_down:  
						    	  if(mEqDataInfo.m_bFad<14) {
									  mEqDataInfo.m_bFad=(byte) (mEqDataInfo.m_bFad+1);
								  }
								  if(mEqDataInfo.m_bFad>=14) {
									  mEqDataInfo.m_bFad=14;
								  }
								  dataBalance[2]=mEqDataInfo.m_bFad;
								  sendCmdToCan(dataBalance, dataBalance.length); 
							break; 
						    case R.id.btn_balance_up: 
						    	  if(mEqDataInfo.m_bFad>=1) {
									  mEqDataInfo.m_bFad=(byte) (mEqDataInfo.m_bFad-1);
								  }
								  if(mEqDataInfo.m_bFad<=0) {
									  mEqDataInfo.m_bFad=0;
								  }
								  dataBalance[2]=mEqDataInfo.m_bFad;
								  sendCmdToCan(dataBalance, dataBalance.length); 
							break;

						    case R.id.btn_vol_add: 
						    	
									  if(mEqDataInfo.m_bCurrVol<35) {
										  mEqDataInfo.m_bCurrVol=(byte) (mEqDataInfo.m_bCurrVol+1);
									  }
									  if(mEqDataInfo.m_bCurrVol>=35) {
										  mEqDataInfo.m_bCurrVol=35;
									  }
									data[2]= mEqDataInfo.m_bCurrVol;
									  sendCmdToCan(data, data.length);
										
							break;
						    case R.id.btn_vol_sub: 
						    	  if(mEqDataInfo.m_bCurrVol>0) {
									  mEqDataInfo.m_bCurrVol=(byte) (mEqDataInfo.m_bCurrVol-1);
								  }
								  if(mEqDataInfo.m_bCurrVol<=0) {
									  mEqDataInfo.m_bCurrVol=0;
								  }
								data[2]= mEqDataInfo.m_bCurrVol;
								  sendCmdToCan(data, data.length);
							break;
						    case R.id.tv_SurroundSound: 
						    	 
						   	 data[2] = 0x27;
						    	if(mEqDataInfo.m_bSurroundSound==0) {
									  data[3] = 0x01;
						    	}else {
						    		data[3] = 0x00;
						    	}
						    	sendCmdToCan(data, data.length); 
						  	break;
						    case R.id.tv_on_off_temp:
						    	 data[2] = 0x29;
						    	if(mEqDataInfo.m_bOnOffTemp==0) { 
									  data[3] = 0x01;
						    	}else {
						    		data[3] = 0x00;
						    	}
						    	sendCmdToCan(data, data.length);
						  		break;
						    case R.id.btn_speed_add: 
						      	//if (mEqDataInfo.m_bSpeedOfLinkage <=5&&mEqDataInfo.m_bFad >= 0) {
									  data[2] = 0x26;
									  data[3] = 0x21;
									sendCmdToCan(data, data.length);
								//}  
						  	break;
						    case R.id.btn_speed_sub: 
						     //	if (mEqDataInfo.m_bSpeedOfLinkage <=5&&mEqDataInfo.m_bFad >= 0) {
									  data[2] = 0x26;
									  data[3] = 0x31;
									sendCmdToCan(data, data.length);
								//}  
						  	break;
						  	
						    default:
							break;
						 
						    }
							mCanbusData.setRefreshType(CanBaseData.CanEQType);
							NotifyUI(mCanbusData, 1);
						}
				 }
				 
				 public static void RunApp(String packageName, String classname) {
				 
						if (classname != null) {
//							Print.i(TAG, "RunApp with classname:" + classname);
							Intent intent = new Intent(Intent.ACTION_MAIN);
							intent.addCategory(Intent.CATEGORY_LAUNCHER);
							intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
									| Intent.FLAG_ACTIVITY_CLEAR_TOP
									| Intent.FLAG_ACTIVITY_SINGLE_TOP);
							ComponentName cn = new ComponentName(packageName, classname);
							intent.setComponent(cn);
							CanApp.GetInstance().getApplicationContext().startActivity(intent);
						} else {
//							Print.i(TAG, "RunApp without classname");
							PackageInfo pi;
							try {
								pi = CanApp.GetInstance().getApplicationContext().getPackageManager()
										.getPackageInfo(packageName, 0);
								Intent resolveIntent = new Intent(Intent.ACTION_MAIN, null);
								// resolveIntent.addCategory(Intent.CATEGORY_LAUNCHER);
								resolveIntent.setPackage(pi.packageName);
								PackageManager pManager = CanApp.GetInstance().getApplicationContext().getPackageManager();
								List<ResolveInfo> apps = pManager.queryIntentActivities(
										resolveIntent, 0);

								ResolveInfo ri = apps.iterator().next();
								if (ri != null) {
									packageName = ri.activityInfo.packageName;
									String className = ri.activityInfo.name;

									Intent intent = new Intent(Intent.ACTION_MAIN);
									intent.addCategory(Intent.CATEGORY_LAUNCHER);
									intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
											| Intent.FLAG_ACTIVITY_CLEAR_TOP
											| Intent.FLAG_ACTIVITY_SINGLE_TOP);

									ComponentName cn = new ComponentName(packageName, className);

									intent.setComponent(cn);
									CanApp.GetInstance().getApplicationContext().startActivity(intent);
								}
							} catch (NameNotFoundException e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							} catch (Exception e) {
								Log.e(TAG, "RunApp erre-->" +e);
								e.printStackTrace();
							}
						}
					}	 
		/*
					ArrayList<ICarInfoItem> myCarInfoList =null;
					public ArrayList<ICarInfoItem> getCarInfoList()
					{
						return myCarInfoList;
					}
		*/			
					ICarInfoItem item_cont_trip=null;
					ICarInfoItem item_sum_trip=null; 
					private void ReadCarMsg(byte[] pData, int size) {
						if(myCarInfoList==null)
						{
							myCarInfoList=new ArrayList<ICarInfoItem>();
							item_cont_trip=new CarInfoItem();
							item_sum_trip=new CarInfoItem(); 
						}
						 
						if(pData[0]==(byte)0x27) {
							String unit_cont_trip=" km";
							String unit_sum_trip=" km";
							if(Util.getData(pData[2], 1, 1)==1) {
								unit_cont_trip=" mile";
							}else {
								unit_cont_trip=" km";
							}
							
							if(Util.getData(pData[2], 0, 0)==1) {
								unit_sum_trip=" mile";
							}else {
								unit_sum_trip=" km";
							} 
			 
							float cont_trip=Util.get4byteToInt(pData[6], pData[5], pData[4], pData[3]) ;
							item_cont_trip.setTitle(getStr(R.string.lefttrip));
							item_cont_trip.setValue(Util.floatCutOne(cont_trip)+unit_cont_trip);
							if((int)cont_trip==0xFFFFFFFF)
							{
								item_cont_trip.setValue("_._");
							}else
							{
								if(!myCarInfoList.contains(item_cont_trip)) {
									myCarInfoList.add(item_cont_trip);
								}
							} 
							 
							float sum_trip=Util.get2byteToInt(pData[8], pData[7])*0.1f;
							item_sum_trip.setTitle(getStr(R.string.hw_jac_sum_mile));
							item_sum_trip.setValue(Util.floatCutOne(sum_trip)+unit_sum_trip); 
							if((int)sum_trip==0xFFFF)
							{
								item_sum_trip.setValue("_._");
							}else {
								if(!myCarInfoList.contains(item_sum_trip)) {
									myCarInfoList.add(item_sum_trip);
								}
							}
						
						}
					   
						 
						mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
						NotifyUI(mCanbusData, pData[1]);
					}
					
		
	public synchronized void sendCmdToCan(byte[] data, int len) {
        mServiceContext.sendData(data, len);
    }
	//全景图标高亮相关
	public int 	kia_po1 = 0;
	public int 	kia_po2 = 0;
	public int 	kia_po3 = 0;
	public int 	kia_po4 = 0;
	public int 	kia_po5 = 0;
	public int 	kia_po6 = 0;
	public int 	kia_po7 = 0;
	public int 	kia_po8 = 0;
	public int 	kia_po9 = 0;
	public int 	kia_poA = 0;
	public int  kia_set1= 0;
	public int  kia_set2= 0;
	public int  kia_3f_1 =0;
	public int  kia_3f_2 =0;
	public int  kia_3f_3 =0;
	public int  kia_3f_4 =0;
	public int  kia_3r_1 =0;
	public int  kia_3r_2 =0;
	public int  kia_3r_3 =0;
	public int  kia_3r_4 =0;
	
	private void resetKiaPo(){
	    kia_po1 = 0;
		kia_po2 = 0;
		kia_po3 = 0;
		kia_po4 = 0;
		kia_po5 = 0;
		kia_po6 = 0;
		kia_po7 = 0;
		kia_po8 = 0;
		kia_po9 = 0;
		kia_poA = 0;
	}
	
	//全景信息
	private void read360State(byte[] pData, int size){
		if(pData[2] == 0x00){
			handle360Video(false);
            exit360HideViews();
            return;
		}
		if(pData[2] == 0x01 && mbackCarStatus == STOP ){
			handle360Video(true);
            show360FrontMode();
		}
		if(pData[2] == 0x02 && mbackCarStatus == STOP ){
			handle360Video(true);
            show360RearMode();
		}
		
		switch(pData[3]){
		case 0x00:
			//前面退出全景
			break;
		case 0x01:
			resetKiaPo();
			kia_po1 = 1;
			break;
		case 0x02:
			resetKiaPo();
			kia_po2 = 1;
			break;
		case 0x03:
			resetKiaPo();
			kia_po3 = 1;
			break;
		case 0x04:
			resetKiaPo();
			kia_po4 = 1;
			break;
		case 0x05:
			resetKiaPo();
			kia_po5 = 1;
			break;
		case 0x06:
			resetKiaPo();
			kia_po6 = 1;
			break;
		case 0x07:
			resetKiaPo();
			kia_po7 = 1;
			break;
		case 0x08:
			resetKiaPo();
			kia_po8 = 1;
			break;
		case 0x09:
			resetKiaPo();
			kia_po9 = 1;
			break;
		case 0x0A:
			resetKiaPo();
			kia_poA = 1;
			break;
		}
		mRadarVedioView.RefreshWithoutTimeout();
	}
	
	//全景-前向模式
	private void show360FrontMode(){
		mRadarVedioView.getLayout().findViewById(R.id.kia_po1).setVisibility(View.VISIBLE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po2).setVisibility(View.VISIBLE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po3).setVisibility(View.VISIBLE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po4).setVisibility(View.VISIBLE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po5).setVisibility(View.VISIBLE);
	}
	
	private void show360RearMode(){
		mRadarVedioView.getLayout().findViewById(R.id.kia_po6).setVisibility(View.VISIBLE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po7).setVisibility(View.VISIBLE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po8).setVisibility(View.VISIBLE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po9).setVisibility(View.VISIBLE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_poA).setVisibility(View.VISIBLE);
	}
	
	private void exit360HideViews(){
		mRadarVedioView.getLayout().findViewById(R.id.kia_po1).setVisibility(View.GONE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po2).setVisibility(View.GONE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po3).setVisibility(View.GONE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po4).setVisibility(View.GONE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po5).setVisibility(View.GONE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po6).setVisibility(View.GONE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po7).setVisibility(View.GONE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po8).setVisibility(View.GONE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_po9).setVisibility(View.GONE);
		mRadarVedioView.getLayout().findViewById(R.id.kia_poA).setVisibility(View.GONE);
	}
					
	//泊车设置信息
	private void readParkSetting(byte[] pData, int size){
		kia_set1 = Util.getData(pData[2], 7);
		kia_set2 = Util.getData(pData[2], 6);
		if(Util.getData(pData[3], 0, 3) == 0x01){
			kia_3f_1 = 1;
			kia_3f_2 = 0;
			kia_3f_3 = 0;
			kia_3f_4 = 0;
		}else if(Util.getData(pData[3], 0, 3) == 0x02){
			kia_3f_1 = 0;
			kia_3f_2 = 1;
			kia_3f_3 = 0;
			kia_3f_4 = 0;
		}
		else if(Util.getData(pData[3], 0, 3) == 0x03){
			kia_3f_1 = 0;
			kia_3f_2 = 0;
			kia_3f_3 = 1;
			kia_3f_4 = 0;
		}else if(Util.getData(pData[3], 0, 3) == 0x04){
			kia_3f_1 = 0;
			kia_3f_2 = 0;
			kia_3f_3 = 0;
			kia_3f_4 = 1;
		}
		
		if(Util.getData(pData[4], 0, 3) == 0x01){
			kia_3r_1 = 1;
			kia_3r_2 = 0;
			kia_3r_3 = 0;
			kia_3r_4 = 0;
		}else if(Util.getData(pData[4], 0, 3) == 0x02){
			kia_3r_1 = 0;
			kia_3r_2 = 1;
			kia_3r_3 = 0;
			kia_3r_4 = 0;
		}
		else if(Util.getData(pData[4], 0, 3) == 0x03){
			kia_3r_1 = 0;
			kia_3r_2 = 0;
			kia_3r_3 = 1;
			kia_3r_4 = 0;
		}else if(Util.getData(pData[4], 0, 3) == 0x04){
			kia_3r_1 = 0;
			kia_3r_2 = 0;
			kia_3r_3 = 0;
			kia_3r_4 = 1;
		}	
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshWithoutTimeout();
		}
	}	
	
	//带右视车型信息
	private void readBackCamera(byte[] pData, int size){
		if(pData[2] == 0){
			handle360Video(false);
		}else{
			handle360Video(true);
		}
	}
	//
	//座椅变更信息
	ArrayList<ICarInfoItem> myCarInfoList =null;
	public ArrayList<ICarInfoItem> getCarInfoList()
	{
		return myCarInfoList;
	}
	ICarInfoItem seat_front = new CarInfoItem();
	ICarInfoItem seat_rear = new CarInfoItem();
	ICarInfoItem seat_up = new CarInfoItem();
	ICarInfoItem seat_down = new CarInfoItem();
	ICarInfoItem seat_high = new CarInfoItem();
	ICarInfoItem seat_low = new CarInfoItem();
	ICarInfoItem back_front = new CarInfoItem();
	ICarInfoItem back_rear = new CarInfoItem();
	ICarInfoItem back_up = new CarInfoItem();
	ICarInfoItem back_down = new CarInfoItem();
	
	//座椅变更信息	
	private int hasSeatChange = 0;
	private void readSeatChangeInfo(byte[] pData, int size){
			if(hasSeatChange == 0) return;
			if(myCarInfoList==null)
			{
				myCarInfoList=new ArrayList<ICarInfoItem>();
			}
			seat_front.setTitle(getStr(R.string.kia_seat_front));
			seat_front.setValue(Util.getData(pData[2], 0)==1 ? getStr(R.string.kia_open) : getStr(R.string.kia_close));
			if(!myCarInfoList.contains(seat_front)) {
			 	myCarInfoList.add(seat_front); 
			}
			seat_rear.setTitle(getStr(R.string.kia_seat_rear));
			seat_rear.setValue(Util.getData(pData[2], 1)==1 ? getStr(R.string.kia_open) : getStr(R.string.kia_close));
			if(!myCarInfoList.contains(seat_rear)) {
			 	myCarInfoList.add(seat_rear); 
			}
			seat_up.setTitle(getStr(R.string.kia_seat_up));
			seat_up.setValue(Util.getData(pData[2], 2)==1 ? getStr(R.string.kia_open) : getStr(R.string.kia_close));
			if(!myCarInfoList.contains(seat_up)) {
			 	myCarInfoList.add(seat_up); 
			}
			seat_down.setTitle(getStr(R.string.kia_seat_down));
			seat_down.setValue(Util.getData(pData[2], 3)==1 ? getStr(R.string.kia_open) : getStr(R.string.kia_close));
			if(!myCarInfoList.contains(seat_down)) {
			 	myCarInfoList.add(seat_down); 
			}
			seat_high.setTitle(getStr(R.string.kia_seat_high));
			seat_high.setValue(Util.getData(pData[2], 4)==1 ? getStr(R.string.kia_open) : getStr(R.string.kia_close));
			if(!myCarInfoList.contains(seat_high)) {
			 	myCarInfoList.add(seat_high); 
			}
			seat_low.setTitle(getStr(R.string.kia_seat_low));
			seat_low.setValue(Util.getData(pData[2], 5)==1 ? getStr(R.string.kia_open) : getStr(R.string.kia_close));
			if(!myCarInfoList.contains(seat_low)) {
			 	myCarInfoList.add(seat_low); 
			}
			//
			back_front.setTitle(getStr(R.string.kia_back_front));
			back_front.setValue(Util.getData(pData[3], 0)==1 ? getStr(R.string.kia_open) : getStr(R.string.kia_close));
			if(!myCarInfoList.contains(back_front)) {
			 	myCarInfoList.add(back_front); 
			}
			back_rear.setTitle(getStr(R.string.kia_back_rear));
			back_rear.setValue(Util.getData(pData[3], 1)==1 ? getStr(R.string.kia_open) : getStr(R.string.kia_close));
			if(!myCarInfoList.contains(back_rear)) {
			 	myCarInfoList.add(back_rear); 
			}
			back_up.setTitle(getStr(R.string.kia_back_up));
			back_up.setValue(Util.getData(pData[3], 2)==1 ? getStr(R.string.kia_open) : getStr(R.string.kia_close));
			if(!myCarInfoList.contains(back_up)) {
			 	myCarInfoList.add(back_up); 
			}
			back_down.setTitle(getStr(R.string.kia_back_down));
			back_down.setValue(Util.getData(pData[3], 3)==1 ? getStr(R.string.kia_open) : getStr(R.string.kia_close));
			if(!myCarInfoList.contains(back_down)) {
			 	myCarInfoList.add(back_down); 
			}
			mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
			NotifyUI(mCanbusData, pData[1]);
	}

	
	
}
