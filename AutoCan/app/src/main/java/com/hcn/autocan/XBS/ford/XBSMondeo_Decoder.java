/**
 *
 */
package com.hcn.autocan.XBS.ford;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import static android.carsource.McuConstant.*;
import com.hcn.common.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.base.CanDataBaseDecorder.BTinfo2;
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
 * 2018-08-18
 */
public class XBSMondeo_Decoder extends CanDataBaseDecorder {

    String TAG = MyContants.TAG + "xbs_decoder";
    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
    };

    private XBSCanBusData_ford mCanbusData;
    protected CanAirWindowDisp mAirView = null;
    private RadarOnClick mRadarOnClick = null;
    private IAir air_obj;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    /**
     * @param mContext
     */
    public XBSMondeo_Decoder(Context mContext) {
        super(mContext);
        mCanbusData = (XBSCanBusData_ford) getCanbusData();

        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        initSetting();
    }

    @Override
    public void RequestData() {
	sendStringCmd("FF017F");
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            ((CanActivity) canActivity).
                    switchFragment(HW_SettingFragmet.class.getName());
        }
    }

    @Override
    public int[][] getMainMenuItemData() {

        return Menu;
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new XBSCanBusData_ford();
        }
        return mCanbusData;
    }

    private byte[] airArr = null;
//		 private byte [] pannelArr=null;	//面板

    @Override
    public boolean ParseData(byte[] pData, int size) {
        Log.d("LWL", "XBSMondeo_Decoder pData[0]==" + pData[0]);
        switch (pData[0]) {
            case 0x01:
                ReadKeyInfo(pData, size);
                break;

            case 0x02:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                airArr = pData;
                ReadAirInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;

            case 0x04://前后雷达
                ReadRadarInfo(pData, size);
                if (mRadarVedioView.getShow()) {
                    mRadarVedioView.RefreshUpdata();
                }

            case 0x0b://车门状态
                ReadDoorInfo(pData, size);
                break;

            case 0x0c:
                ReadSettingInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCanbusData, pData[1]);
                break;

            case 0x7f:    //解码盒版本信息
                Log.d("LWL", "ReadVersionInfo 0x7f!!!");
                ReadVersionInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanVersionType);
                NotifyUI(mCanbusData, pData[1]);
                break;

            case 0x0e:    //背光亮度

                break;
            case 0x10:    //车身日期时间信息

                break;
            case 0x11:    //室外温度
                ReadOutdoorInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
//			old_outdoor_data = outdoorData;
                break;

        }
        return false;
    }

    private void ReadOutdoorInfo(byte[] pData, int size) {
//		Log.d("LWL", "ReadAirInfo pData[2]==" + pData[2]);
//		int outdoorTemp = Util.get1byteToShort(pData[2]);
//		int outdoorData = Util.get1byteToShort(pData[2]);
        int outdoorTemp = pData[2];
        Log.d("LWL", "ReadAirInfo temp_unit==" + temp_unit);
//		if (outdoorData != old_outdoor_data) {
        if (temp_unit == 0) {
            mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
                    + mServiceContext.getString(R.string.Centigrade);
        } else if (temp_unit == 1) {
            mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
                    + mServiceContext.getString(R.string.Fahrenheit);
//				outdoorTemp = (int) (((float) outdoorTemp) * 1.8f + 32);
//				mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
//						+ mServiceContext.getString(R.string.Fahrenheit);
        }
//		}
    }
	
	public void sendStringCmd(String str)
	{
		byte [] cmdArr=null;
		cmdArr=ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr,cmdArr.length);
		cmdArr=null;
	}
	 
	 //当前语言选择状态
	ISettingItem item_g1_lang_ch =null;
	
	ArrayList<ISettingItem> settingList=new ArrayList<ISettingItem>();
	IMenuItem menuSetting =new MenuItem();
	
			String str_current_language[][]=
				{{getStr(R.string.hw_gm_private_lang_eng),getStr(R.string.hw_gm_private_lang_ch) }
			 ,{"","" }};
		 
	private void initSetting() { 
		 if(item_g1_lang_ch == null) {
			 item_g1_lang_ch =new SettingItem();
		 }
		 
		 item_g1_lang_ch.setItemTitle(getStr(R.string.raise_hd_launguage_mode));
		 item_g1_lang_ch.setItemDialogStr(str_current_language); 
		 item_g1_lang_ch.setItemType(MyContants.SETTING_NO_DIALOG);//只做显示
		
		settingList.clear();
		settingList=addToSettingItem(settingList, item_g1_lang_ch);
		
		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		
		allMenu=addToMenu(allMenu, menuSetting);
	} 
	
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		Log.d("LWL", "pData[2]=="+pData[2]);
		if(pData[2] >= 0 && pData[2] <= 1) {	//目前只用了bit0,其他的预留
		item_g1_lang_ch.setItemIndex(pData[2]);
		}
		initSetting() ;
		
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadKeyInfo(byte[] pData, int size) {
		release_type = 1;	
		if((pData[3] & 0xff) == 1){		//按键按下
			press_type = 1;
			handleSWCPress(pData[2] & 0xFF);	
		}else if((pData[3] & 0xff) == 0){	//按键释放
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
        	 // Util.goToBand(mServiceContext);	34
        	//CD   OpandoraKeyIndex.KEY_AUDIO	35
        	// 
        	//OpandoraKeyIndex.KEY_SMART_CCW
        	//OpandoraKeyIndex.KEY_SMART_CC 
        	//Util.onOffScreen(mServiceContext);  DISPLAY	59
       	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
       	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
       	 break;
        case 0x02:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
       	 	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
       	 	break;
        case 0x03:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
        	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
        	break;
        case 0x04:
       	 	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
       	 	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
       	 	break; 
        case 0x07:  
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
       	 	break; 
        case 0x0E:  
          	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
           	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
          	 break; 
        case 0x0F: 
          	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
           	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
         	 break; 
        case 0x10:  
          	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
           	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
         	 break; 
        case 0x11:  
          	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
           	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
         	 break; 
        case 0x12: 
        	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
        	 break; 
        case 0x13:
          	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
          	 break;
          	 //////////福特锐界//////////
        case 0x20:
         	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_0;
         	 break;
        case 0x21:
        	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
        	 break;
        case 0x22:
        	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
        	 break;
        case 0x23:
        	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
        	 break;
        case 0x24:
        	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
        	 break;
        case 0x25:
        	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
        	 break;
        case 0x26:
        	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
        	 break;
        case 0x27:
        	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_7;
        	 break;
        case 0x28:
       	 	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_8;
       	 	break;
        case 0x29:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_9;
       	 break;
        case 0x2A:
//        	mCurrentSWCKeyCode = OpandoraKeyIndex.;
       	 break;
        case 0x2B:
//        	mCurrentSWCKeyCode = OpandoraKeyIndex.;
       	 break;
        case 0x33:
//        	mCurrentSWCKeyCode = OpandoraKeyIndex.;
       	 break;
            case 0x34:
//        	mCurrentSWCKeyCode = K_UICC_RAIDO;
                mCurrentSWCKeyCode = K_BAND;
       	 break;
        case 0x35:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
       	 break;
        case 0x36:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
       	 break;
        case 0x37:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
       	 break;
        case 0x38:	//SOUND
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
       	 break;
        case 0x39:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
       	 break;
        case 0x3D:	//CLOCK
//        	mCurrentSWCKeyCode = OpandoraKeyIndex.C
       	 break;
        case 0x3F:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
       	 break;
        case 0x48:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
       	 break;
        case 0x49:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
       	 break;
        case 0x4A:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
       	 break;
        case 0x4B:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
       	 break;
        case 0x4C:
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
       	 break;
       case 0x52:	//|<</接电话
     	if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE )
       	 {
       		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
       	 }else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
       	 {
       		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON; 
       	 } 
     	break;
       case 0x53:	//|>>/挂电话
     	if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE )
       	 {
       		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
       	 }else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
       	 {
       		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF; 
       	 } 
     	break;
//        case 0x52: //下一曲 复合 接听
//       	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE ) {
//       		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
//       	 }else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
//       	 {
//       		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON; 
//       	 } 
//        	break;
//        case 0x112:
//        	if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE )
//          	 {
//          		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
//          	 }else {
//          		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF; 
//          	 } 
//        	break;
        case 0x54:	//EJECT
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
       	 break;
        case 0x56:	//TA
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
       	 break;
        case 0x57:	//INFO
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
       	 break;
        case 0x59:	//DSP
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
       	 break;
        case 0x5A:	
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
       	 break;
            case 0x5B:    //DISPLAY
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x5C:

                break;
            case 0x5D:

                break;
            case 0x5E:

                break;
            case 0x5F:
        	
       	 break;
        case 0xF0:	//音量旋钮加（注1
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
          	 break;
        case 0xF1:	//音量旋钮减（注1
        	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
          	 break;
          	 
         default:
         break;
        }
    
    }

    /**
     * 按下的方控和释放的方控类型 不一致 则return。
     * 1:为 方控。
     * 2:为 面板。
     */
    private int press_type = -1;
    private int release_type = -1;

    @Override
    public void handleSWCRelease(int keycode) {
        // TODO Auto-generated method stub
        if (mCurrentSWCKeyCode == 0
                || this.press_type != release_type) {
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
        press_type = -1;
        release_type = -1;

    }

	public void handleSWCLongPress() {
		Log.d("LWL", "handleSWCLongPress!!");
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

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadRadarInfo(byte[] pData, int size) {
		mRadarVedioView.mRearLeft = getLeftRightRadarLevel(pData[2]);
		mRadarVedioView.mRearMidLeft = getMidRadarLevel(pData[3]);
		mRadarVedioView.mRearMidRight =getMidRadarLevel(pData[4]);
		mRadarVedioView.mRearRight =getLeftRightRadarLevel(pData[5]);
	}
	
	//车门数据有变化才刷新
	int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size) {
			mDoorView.mRear=Util.getData(pData[2],3,3);
			mDoorView.mRearLeft=Util.getData(pData[2],4,4);
			mDoorView.mRearRight=Util.getData(pData[2],5,5);
			mDoorView.mFrontLeft=Util.getData(pData[2],6,6);
			mDoorView.mFrontRight=Util.getData(pData[2],7,7);
			
			int nIsHasOneOpen = mDoorView.mRear
					+ mDoorView.mFrontLeft + mDoorView.mFrontRight
					+ mDoorView.mRearLeft + mDoorView.mRearRight;
			if (nIsHasOneOpen == 0 ) {//当全部为关，则隐藏
				mDoorView.HideMsg();
			} else { 
				if(old_door_data!=Util.getData(pData[2], 3, 7))
					mDoorView.RefreshWithoutTimeout();
			}
			old_door_data = Util.getData(pData[2], 3, 7);
		}
		
		/**
		 * @param pData
		 * @param size
		 */
		String version="";

    private void ReadVersionInfo(byte[] pData, int size) {
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        version = "";
        try {
            version = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        mCanbusData.CanVersion = version;
        Log.d("LWL", "ReadVersionInfo version==" + version);
    }

    int old_outdoor_data = 0;
    int temp_unit = 0;

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 7, 7));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);    //内循环
        } else {
            air_obj.cycleMode(2);    //外循环
        }
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.maxFront(Util.getData(pData[2], 1, 1));
        air_obj.rearDisFog(Util.getData(pData[2], 0, 0));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));

        air_obj.setLeftTemp(dealTemp(pData[4]));
        air_obj.setRightTemp(dealTemp(pData[5]));

        air_obj.setUnit(Util.getData(pData[6], 6, 6));    //温度模式
        if (Util.getData(pData[6], 6, 6) == 1) {
            temp_unit = 1;
        } else {
            temp_unit = 0;
        }
        if (Util.getData(pData[6], 2, 2) == 1) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }

//			int outdoorTemp = Util.get1byteToShort(pData[7]);
//			int outdoorData = Util.get1byteToShort(pData[7]);
//			Log.d("LWL", "ReadAirInfo outdoorTemp==" + outdoorTemp);
//			Log.d("LWL", "ReadAirInfo outdoorData==" + outdoorData);
//			Log.d("LWL", "ReadAirInfo temp_unit==" + temp_unit);
//			if (outdoorData != old_outdoor_data) {
//				if (temp_unit == 0) {
//					mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
//							+ mServiceContext.getString(R.string.Centigrade);
//				} else if (temp_unit == 1) {
//					outdoorTemp = (int) (((float) outdoorTemp) * 1.8f + 32);
//					mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
//							+ mServiceContext.getString(R.string.Fahrenheit);
//				}
//				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
//				NotifyUI(mCanbusData, pData[1]);
//				old_outdoor_data = outdoorData;
//				return;
//			}
			if(Util.isPort()){
				mAirView.Refresh();
			}else{
				if (CanApp.air_show && air_obj.getWind_level()>0) {
					mAirView.Refresh();
				} else {
					if (mAirView.getShow()) {
						mAirView.HideMsg();
					}
				}
			}
		}
    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
    }


    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);

    }

    @Override
    public void BtInfo(int type) {
        Log.d("LWL", "BtInfo type==" + type);
//		super.BtInfo(type); 
//		int btStatus=0;
//		if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_DIALING) {
//			btStatus=2;
//			sendStringCmd("C5020002");
//		}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_INCALL) {
//			btStatus=4;
//			sendStringCmd("C5020004");
//		}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_RINGING) {
//			btStatus=1;
//			sendStringCmd("C5020001");
//		}
//		if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_FREE) {
//			 
//			sendStringCmd("C5020000");
//		}
//		
//		// 0 disconnect //1 connecting //2 disconnecting //3 connected
//		int btConn=0; 
//		
//		if(BTinfo.state ==0){
//			btConn=0; 
//		}else if(BTinfo.state ==1)
//		{ 
//		}else if(BTinfo.state ==3)
//		{
//			btConn=1;
//		}  
    }

    @Override
    public boolean RadioInfo() {
        Log.d("LWL", "RadioInfo RadioInfo==");
//		byte radioArr[]=new byte[7];
//		radioArr[0]=(byte) 0xC0;
//		radioArr[1]=0x05;
//		radioArr[2]=0x01;
//		radioArr[3]=0x01;
//		Log.i(TAG, "RadioInfoData.RadioInfo_Freq "+RadioInfoData.RadioInfo_Freq);
//		
//		if(RadioInfoData.RadioInfo_band<3) //fm
//		{
//			radioArr[4]=0x00;
//			radioArr[6]=(byte) (RadioInfoData.RadioInfo_Freq>>8&0xff);
//			radioArr[5]=(byte) ( RadioInfoData.RadioInfo_Freq&0xff);
//		}else { //am
//			radioArr[4]=0x10;
//			radioArr[6]=(byte) (RadioInfoData.RadioInfo_Freq>>8&0xff);
//			radioArr[5]=(byte) (RadioInfoData.RadioInfo_Freq&0xff);
//		} 
//		
//		sendCmdToCan(radioArr, radioArr.length);
//		radioArr=null;
        return false;
    }

    private int mute_flag = 2;

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
//		if(isMute)
//		{
//			mute_flag=2;
//		}else {
//			mute_flag=1;
//		}
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    //1:  紅2 黃3 。藍2。
    //2:  紅2 黃3 。藍1。
    //3  :紅2 黃3 。
    //4:  紅2 黃2 。
    //5:  紅2  黃1 。
    //6:  紅2
    //7:  紅1
    //8:  無
    private int getRadarLevel(int data) {
        int radarData = 0;
        radarData = data & 0xff;
        int level = 0;
        if (radarData == 1) {
            level = 7;
        } else if (radarData == 2) {
            level = 6;
        } else if (radarData == 3) {
            level = 5;
        } else if (radarData == 4) {
            level = 4;
        } else if (radarData == 5) {
            level = 3;
        } else if (radarData == 6) {
            level = 2;
        } else if (radarData == 7) {
            level = 1;
        } else {
            level = 8;
        }
        return level;
    }

    private int getLeftRightRadarLevel(int data) {
        int radarData = 0;
        radarData = data & 0xff;
        int level = 0;
        if (radarData == 1) {
            level = 6;
        } else if (radarData == 2) {
            level = 3;
        } else if (radarData == 3) {
            level = 1;
        } else {
            level = 8;
        }
        return level;
    }

    private int getMidRadarLevel(int data) {
        int radarData = 0;
        radarData = data & 0xff;
        int level = 0;
        if (radarData == 1) {
            level = 7;
        } else if (radarData == 2 || radarData == 3) {
            level = 6;
        } else if (radarData == 4 || radarData == 5) {
            level = 5;
        } else if (radarData == 6 || radarData == 7) {
            level = 4;
        } else if (radarData == 8 || radarData == 9) {
            level = 3;
        } else if (radarData == 10) {
            level = 2;
        } else if (radarData == 11) {
            level = 1;
        } else {
            level = 8;
        }
        return level;
    }

    private int dealWindMode(int data) {
        Log.d("LWL", "dealWindMode data==" + data);
        switch (data) {
            case 0x01:
                return MyContants.WM_DOWN;
            case 0x02:
                return MyContants.WM_PARALLEL;
            case 0x03:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x04:
                return MyContants.WM_UP;
            case 0x05:
                return MyContants.WM_UP_DOWN;
            case 0x06:
                return MyContants.WM_UP_PARALLEL;
        }
        return 0;
    }

    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
    }

    public String dealTemp(byte temp) {
        Log.d("LWL", "dealTemp temp==" + temp);
        float tempf = 0.0f;
        if ((temp & 0xFF) == 0x00) {    //0x00：LO
            return "LO";
        } else if ((temp & 0xFF) == 0xFF) {    //0xFF: HI
            return "HI";
            //0x1F-0x3B : 15.5℃-29.5℃ (步进0.5)
        } else if ((temp & 0xFF) > 0x1E && (temp & 0xFF) < 0x3C) {
            Log.d("LWL", "dealTemp tempC==" + temp);
            tempf = (float) temp / 2;
            return tempf + "℃";
            // 0x3C-0x55：60F-85F(步进1F)
        } else if ((temp & 0xFF) > 0x3B && (temp & 0xFF) < 0x56) {
            Log.d("LWL", "dealTemp tempF==" + temp);
            tempf = temp;
            return tempf + "F";
        }
        return "_._";
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);
        Log.d("LWL", "AccOffOnStatus AccOn==" + AccOn);
        //acc 上电时，发送时间信息。
        if (AccOn == 1) {
//			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_X3) {
//				sendTimeInfo_X3();
//			}else {
//				   sendTimeInfo(); 
//			}
        }
    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();

    }


    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            Log.d("LWL", "ChangAnRadarOnClick OnClick==");
            // TODO Auto-generated method stub
            switch (v.getId()) {
                case R.id.camera_change:

                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("820104");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("820105");
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("820102");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("820103");
                    break;
                case R.id.crtl_360_left_right:
                    break;
                case R.id.crtl_360_vision_set:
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
                case R.id.mute_switch:

                    break;
                default:
                    break;
            }
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON = 2;
    @Override
    public void HandleCanbusMessage(Message msg) {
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
                camera_close = null;
                break;
        }
    }

    public IAir getAirBean() {
        if (air_obj == null) {
            air_obj = new AIR();
        }
        return air_obj;
    }

    public CanAirWindowDisp getAirWindow() {
        if (mAirView == null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        }
        return mAirView;
    }

}
