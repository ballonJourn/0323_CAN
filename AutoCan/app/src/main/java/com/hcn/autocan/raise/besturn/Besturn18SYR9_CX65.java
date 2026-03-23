package com.hcn.autocan.raise.besturn;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import com.hcn.util.SharedPreferencesUtil;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarUpdateAndInit;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.LogUtil;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import com.hcn.common.*;
import static android.carsource.McuConstant.*;
public class Besturn18SYR9_CX65 extends CanDataBaseDecorder {

    private static final String TAG = "AutoCan_Besturn";
    CanbusDataBesturn18SYR9_CX65 mCanbusData = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    private IAir air_obj;
    protected CanAirWindowDisp mAirView = null;
    SharedPreferencesUtil mSharedPreferencesUtil = null;

    int[] MANUAL_AIR_INVISIBLE_ID = {R.id.air_set_air_off_on,
            R.id.air_set_ion, R.id.air_set_max_front, R.id.air_set_steer,
            R.id.air_set_left_heat, R.id.air_set_right_heat,
            R.id.air_set_ac_max, R.id.air_set_fornt_heat, R.id.air_set_dual,
            R.id.air_set_auto, R.id.air_set_wind_mode};

    int[] MANUAL_VISIBLE_ID = {R.id.air_set_wind_up,
            R.id.air_set_wind_up_down, R.id.air_set_wind_pall_down,
            R.id.air_set_back_heat};
    int[][] Menu = {{R.drawable.can_setting, R.string.main_canset},};
    int[][] Menu_air = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},};

    int[][] Menu_air_auto = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},};
	int[][] Menu_PANOR_PORT = {{R.drawable.can_panorama, R.string.raz_chAn_cam }};
	 private RadarOnClick mRadarOnClick = null;

	private boolean isManuAir;
	
	public int[][] getMainMenuItemData() {
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_16B30_LOW) {
            return null;
        }
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_17X80) {
			return Menu_PANOR_PORT;
	    }
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_01) {
				return Menu;
		}
		if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_BESTURN_19B50
				&& CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_BESTURN_B50_PORT){
			Menu[0][0] = 0;
		} else {
			int type = (Integer) mSharedPreferencesUtil.get("car_type_air", 0);
			if (type == 0) {
				Menu = Menu_air;
				isManuAir = true;
			} else if (type == 1) {
				Menu = Menu_air_auto;
				isManuAir = false;
			}
		}
		return Menu;
	}

    public Besturn18SYR9_CX65(Context mContext) {
        super(mContext);

        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);

        mDoorView = new CanDoorWindow(R.layout.door_layout);
        air_obj = new AIR();
        air_obj.setInvisibleID(MANUAL_AIR_INVISIBLE_ID);
        air_obj.setVisibleID(MANUAL_VISIBLE_ID);

        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_16B30_LOW){
            mRadarVedioView.SetRadarDisplay(2, false);
        }else{
            mRadarVedioView.SetRadarDisplay(0, true);
        }

        mCanbusData = new CanbusDataBesturn18SYR9_CX65();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_19B50) {
            initSetting();
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_01) {
            initSettingCamera();
            initPanorama();
        } else {
            mSharedPreferencesUtil.put("KIA_panoram", 0);
        }
		 mRadarOnClick = new Ruihu5XOnClick();
         mRadarVedioView.setRadarOnClick(mRadarOnClick);
         mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
      @Override
      public void OnTouch(View v, MotionEvent  event) {
         switch(event.getAction())
         {
         case MotionEvent.ACTION_DOWN:
             layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
             if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_17X80 ) {
             layout_360_ctrl.setVisibility(View.VISIBLE); 
             }else {
            	 layout_360_ctrl.setVisibility(View.GONE); 
             }

                 ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                 camera_close.setVisibility(View.VISIBLE );
                 camera_close=null;
                 Button crtl_360_left_right=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                 crtl_360_left_right.setVisibility(View.GONE );
                 crtl_360_left_right=null;
                 Button crtl_360_vision_set =(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                 crtl_360_vision_set.setVisibility(View.GONE );
                 crtl_360_vision_set=null;
                 imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);//右下角的泊车模式
                 imgv.setVisibility(View.GONE);

                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_01){
                     layout_360_ctrl.setVisibility(View.VISIBLE);
                     Button btn_temp;
                     btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                     btn_temp.setVisibility(View.VISIBLE);

                     btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                     btn_temp.setVisibility(View.VISIBLE);

                     btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                     btn_temp.setVisibility(View.VISIBLE);

                     btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                     btn_temp.setVisibility(View.VISIBLE);

                     }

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
	
	 private  ImageButton imgv=null;
	    private LinearLayout layout_360_ctrl=null;
	    class Ruihu5XOnClick implements RadarOnClick{
	        @Override
	        
	        public void OnClick(View v, int value, boolean fromUser) {  
	            switch (v.getId()) {
	            case R.id.camera_change:
	            { 
	            }
	                break; 
	            
	            case R.id.crtl_360_left: 
	                sendStringCmd("A70103");
	                break;
	            case R.id.crtl_360_right: 
	                sendStringCmd("A70104");
	                break;
	            case R.id.crtl_360_vision_set: 
	                break;
	            case R.id.crtl_360_rear:
	                sendStringCmd("A70102");
	                break;
	            case R.id.crtl_360_front: 
	                sendStringCmd("A70101");
	                break;
	            case R.id.btn_hide_right_radar:
	                mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
	                break;
	            case R.id.btn_show_right_radar:
	                mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
	                break;   
	            case R.id.camera_close:
//	            	sendStringCmd("840100");
	            	 handle360Video(false);  
	            default:
	                break;
	            }
	            mHandler.removeMessages(DISMISS_ICON);
	            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
	        }
	    } 

    private byte[] airArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {

        switch (pData[0]) {
            case (byte) 0x20:
                if (pData[3] == 0x00)
                    handleSWCRelease(mCurrentSWCKeyCode);
                else if (pData[3] == 0x01)
                    handleSWCPress(pData[2] & 0xff);
                break;
            case (byte) 0x21:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_16B30_LOW){
                    return false;
				}
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                readAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case (byte) 0x22:
                readRearRadarInfo(pData, size);
                break;
            case (byte) 0x23:
                readFrontRadarInfo(pData, size);
                break;
            case (byte) 0x24:
                if (pData[2] == 0x02
                        || pData[2] == 0x03
                        || pData[2] == 0x09
                        || pData[2] == 0x0A) {
                    panelKnob(pData);
                } else {
                    if (pData[3] == 0x00)
                        handleSWCRelease(mCurrentSWCKeyCode);
                    else if (pData[3] == 0x01)
                        panelClick(pData[2] & 0xff);
                }
                break;
            case (byte) 0x28:
                readBasicInfo(pData, size);
                break;
            case (byte) 0x30:
			readAngleInfo(pData[2], pData[3]);
			break;
		case (byte) 0x40:
			if(AutoCanBusType.eCBT_RAISE_BESTURN_17X80==CanApp.getCanBusType()) {
				if((pData[2]&0xFF)==0x02|| (pData[2]&0xFF)==0x03
						|| (pData[2]&0xFF)==0x04|| (pData[2]&0xFF)==0x05||(pData[2]&0xFF)==0x06) {
					handle360Video(true);  
				}else {
					handle360Video(false);  
				}
			}else {
				ReadPanoramaInfo(pData, size);
			}
                break;
            case (byte) 0x7f:
                updateVersionInfo(mCanbusData,pData, size);
                break;
            case (byte) 0x52:
                ReadSettingInfo(pData, size);
                break;
            default:
                break;
        }
        return false;
    }

    public void initPanorama() {
        Integer def = (Integer) CanApp.GetInstance().GetSharedPreference().get("KIA_panoram", 0);
        if (def == 0) {
            mCanbusData.setmHavePanorama(false);
            mRadarVedioView.SetRadarDisplay(0, true);
        } else {
            mCanbusData.setmHavePanorama(true);
            mRadarVedioView.SetRadarDisplay(2, true);
        }
        if (item_camera != null) {
            item_camera.setItemIndex(def);
        }
    }

    private void ReadPanoramaInfo(byte[] pdata, int size) {
        mCanbusData.setmPanoramaMode(pdata[2]);
        Integer def = (Integer) CanApp.GetInstance().GetSharedPreference().get("KIA_panoram", 0);
        if (def == 0) {
            return;
        }
        if (mCanbusData.getmPanoramaMode() == 0) {

            handle360Video(false);  
        } else if (mCanbusData.getmPanoramaMode() == 2
                || mCanbusData.getmPanoramaMode() == 3
                || mCanbusData.getmPanoramaMode() == 4
                || mCanbusData.getmPanoramaMode() == 5
                || mCanbusData.getmPanoramaMode() == 6) {
            handle360Video(true);  
        }
        LogUtil.i(TAG, "ReadPanoramaInfo cameraopen = " + mCanbusData.getmPanoramaMode());

        if (mRadarVedioView.getShow()) {////更新
            mRadarVedioView.RefreshUpdata();
        }
    }

    @Override
    public void handleSWCPress(int keycode) {
        // TODO Auto-generated method stub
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
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_18CX65
					&& BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x04:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_18CX65
					&& (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
							|| BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING)) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x09:
			if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
				 || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x0A:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING)
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			else {
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_18SYR9)
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				else
					mCurrentSWCKeyCode = 0;
			}
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
		// TODO Auto-generated method stub
		if (mbSWCLongPress) {
			mbSWCLongPress = false;
			mHandler.removeMessages(SWC_LONG_PRESS);
			mCurrentSWCKeyCode = 0;
			mSWCKeyIntervalTime = 0;
			isShortPower = false;
			return;
		}
		mHandler.removeMessages(SWC_LONG_PRESS);

		if (keycode == OpandoraKeyIndex.KEY_POWER && isShortPower)
			keycode = OpandoraKeyIndex.KEY_MUTE;
		if (keycode != 0x00) {
			PerformSWCKey(keycode);
		}
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
		isShortPower = false;
	}

	@Override
	public void handleSWCLongPress() {
		// TODO Auto-generated method stub
		mSWCKeyIntervalTime = System.currentTimeMillis();
		super.handleSWCLongPress();
	}

	private static final int DISMISS_ICON=2;
		private static final int MUTE_STATE=4;
	@Override
	public void HandleCanbusMessage(Message msg) {
		switch(msg.what){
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

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        return mCanbusData;
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);
        if (curMode == AppMode.BTA2DP) {
            byte[] sourceInfo = new byte[10];
            for (int i = 0; i < 10; i++) {
                sourceInfo[i] = 0;
            }
            sourceInfo[0] = (byte) 0xC0;
            sourceInfo[1] = (byte) 0x08;
            sourceInfo[2] = (byte) 0x0B;
            sendCmdToCan(sourceInfo, 10);

            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        String text1 = CanApp.GetInstance().getApplicationContext().getString(R.string.Besturn_a2dp);
                        int len = text1.getBytes("GBK").length;
                        byte[] SourceText1 = new byte[len + 3];
                        SourceText1[0] = (byte) 0x70;//dataType
                        SourceText1[1] = (byte) (len + 1);//length
                        SourceText1[2] = (byte) 0x02;//code type
                        byte[] TitleArray = new byte[len];
                        if (TitleArray != null) {
                            TitleArray = text1.getBytes("GBK");
                            System.arraycopy(TitleArray, 0, SourceText1, 3, TitleArray.length);
                        }
                        sendCmdToCan(SourceText1, SourceText1.length);
                    } catch (UnsupportedEncodingException e) {
                        // // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }, 450);

            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        String text2 = "--";
                        int len2 = text2.getBytes("GBK").length;
                        byte[] SourceText2 = new byte[len2 + 3];
                        SourceText2[0] = (byte) 0x71;//dataType
                        SourceText2[1] = (byte) (len2 + 1);//length
                        SourceText2[2] = (byte) 0x02;//code type
                        byte[] TitleArray2 = new byte[len2];
                        if (TitleArray2 != null) {
                            TitleArray2 = text2.getBytes("GBK");
                            System.arraycopy(TitleArray2, 0, SourceText2, 3, TitleArray2.length);
                        }
                        sendCmdToCan(SourceText2, SourceText2.length);
                    } catch (UnsupportedEncodingException e) {
                        // // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }, 900);

        }
    }

    private String titleName = "";
    private int playMode = 5;

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
                             int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
                             String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        if (titleName.equals(MediaInfo.MediaInfo_mTitle) && (playMode == MediaInfo.MediaInfo_CurPlayMode))
            return;
        else {
            titleName = MediaInfo.MediaInfo_mTitle;
            playMode = MediaInfo.MediaInfo_CurPlayMode;
            sendMediaInfo();
        }

    }

    private void sendMediaInfo() {
        if (MediaInfo.mUpdateType == 0) {
            //
            byte[] sourceInfo = new byte[10];
            for (int i = 0; i < 10; i++) {
                sourceInfo[i] = 0;
            }
            sourceInfo[0] = (byte) 0xC0;
            sourceInfo[1] = (byte) 0x08;
            sourceInfo[2] = (byte) 0x08;
            if (mCurMode == AppMode.MUSIC) {
                if (MediaInfo.MediaInfo_CurPlayMode == 2)
                    sourceInfo[6] = (byte) 0x03;
                else if (MediaInfo.MediaInfo_CurPlayMode == 0)
                    sourceInfo[6] = (byte) 0x01;
                else
                    sourceInfo[6] = (byte) 0x02;
            } else if (mCurMode == AppMode.VIDEO) {
                sourceInfo[6] = (byte) 0x10;
            }
            sendCmdToCan(sourceInfo, 10);

            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        String text1 = "--";
                        if (mCurMode == AppMode.VIDEO) {
                            text1 = CanApp.GetInstance().getApplicationContext().getString(R.string.Besturn_usb_vedio);
                        } else {
                            if (MediaInfo.MediaInfo_mTitle.length() > 0 && mCurMode == AppMode.MUSIC) {
                                text1 = MediaInfo.MediaInfo_mTitle;
                            }
                        }
                        int len = text1.getBytes("GBK").length;
                        byte[] SourceText1 = new byte[len + 3];
                        SourceText1[0] = (byte) 0x70;//dataType
                        SourceText1[1] = (byte) (len + 1);//length
                        SourceText1[2] = (byte) 0x02;//code type
                        byte[] TitleArray = new byte[len];
                        if (TitleArray != null) {
                            TitleArray = text1.getBytes("GBK");
                            System.arraycopy(TitleArray, 0, SourceText1, 3, TitleArray.length);
                        }
                        sendCmdToCan(SourceText1, SourceText1.length);

                    } catch (UnsupportedEncodingException e) {
                        // // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }, 200);
            //
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        String text2 = "--";
                        if (MediaInfo.MediaInfo_mAlbum.length() > 0) {
                            text2 = MediaInfo.MediaInfo_mAlbum;
                        }
                        int len2 = text2.getBytes("GBK").length;
                        byte[] SourceText2 = new byte[len2 + 3];
                        SourceText2[0] = (byte) 0x71;//dataType
                        SourceText2[1] = (byte) (len2 + 1);//length
                        SourceText2[2] = (byte) 0x02;//code type
                        byte[] TitleArray2 = new byte[len2];
                        if (TitleArray2 != null) {
                            TitleArray2 = text2.getBytes("GBK");
                            System.arraycopy(TitleArray2, 0, SourceText2, 3, TitleArray2.length);
                        }
                        sendCmdToCan(SourceText2, SourceText2.length);
                    } catch (UnsupportedEncodingException e) {
                        // // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }, 400);

        }

    }

    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        if (mCurMode == AppMode.TUNER) {
            byte[] sourceInfo = new byte[10];
            for (int i = 0; i < 10; i++) {
                sourceInfo[i] = 0;
            }
            sourceInfo[0] = (byte) 0xC0;
            sourceInfo[1] = (byte) 0x08;
            sourceInfo[2] = (byte) 0x01;
            if (RadioInfoData.RadioInfo_band == 3) {//AM
                sourceInfo[4] = (byte) 0x10;
            }
            sendCmdToCan(sourceInfo, 10);

            mHandler.postDelayed(new Runnable() {

                @Override
                public void run() {
                    try {
                        BigDecimal bd = new BigDecimal(100);
                        BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
                        float freq = bdFreq.divide(bd).floatValue();
                        String text1 = "" + freq;
                        int len = text1.getBytes("GBK").length;
                        byte[] SourceText1 = new byte[len + 3];
                        SourceText1[0] = (byte) 0x70;//dataType
                        SourceText1[1] = (byte) (len + 1);//length
                        SourceText1[2] = (byte) 0x02;//code type
                        byte[] TitleArray = new byte[len];
                        if (TitleArray != null) {
                            TitleArray = text1.getBytes("GBK");
                            System.arraycopy(TitleArray, 0, SourceText1, 3, TitleArray.length);
                        }
                        sendCmdToCan(SourceText1, SourceText1.length);
                    } catch (UnsupportedEncodingException e) {
                        // // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }, 450);
            //
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        String text2 = "--";
                        int len2 = text2.getBytes("GBK").length;
                        byte[] SourceText2 = new byte[len2 + 3];
                        SourceText2[0] = (byte) 0x71;//dataType
                        SourceText2[1] = (byte) (len2 + 1);//length
                        SourceText2[2] = (byte) 0x02;//code type
                        byte[] TitleArray2 = new byte[len2];
                        if (TitleArray2 != null) {
                            TitleArray2 = text2.getBytes("GBK");
                            System.arraycopy(TitleArray2, 0, SourceText2, 3, TitleArray2.length);
                        }
                        sendCmdToCan(SourceText2, SourceText2.length);
                    } catch (UnsupportedEncodingException e) {
                        // // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }, 900);
        }
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_18CX65
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_B50_PORT) {
			byte[] volData = new byte[3];
			volData[0] = (byte) 0xC4;
			volData[1] = (byte) 0x01;
			if (vol != 0) {
				volData[2] = (byte) (vol & 0x7f);
			} else
				volData[2] = (byte) 0x80;
			sendCmdToCan(volData, 3);
		}
	}

	private int preSec = -1;

	@SuppressWarnings("unused")
	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_18CX65
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BESTURN_B50_PORT) {
			ContentResolver cv = mServiceContext.getContentResolver();
			Calendar mCalendar = Calendar.getInstance();
			if (preSec != mCalendar.get(Calendar.SECOND)) {
				preSec = mCalendar.get(Calendar.SECOND);
				byte[] set_data = new byte[9];
				set_data[0] = (byte) 0xA6;// DataType
				set_data[1] = (byte) 0x07;// length
				set_data[2] = (byte) (mCalendar.get(Calendar.YEAR) - 2000);
				set_data[3] = (byte) (mCalendar.get(Calendar.MONTH) + 1);
				set_data[4] = (byte) mCalendar.get(Calendar.DATE);
				set_data[5] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
				set_data[6] = (byte) mCalendar.get(Calendar.MINUTE);
				set_data[7] = (byte) mCalendar.get(Calendar.SECOND);
				set_data[8] = (byte) 0x00;
				if (set_data[5] > 23 || set_data[6] > 59 || set_data[7] > 59
						|| set_data[5] < 0 || set_data[6] < 0
						|| set_data[7] < 0) {
					LogUtil.i(TAG, "Error in TimeChange");
				} else
					sendCmdToCan(set_data, set_data.length);
			}
		}
	}

    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type); 
        if (type == 4) {
            byte[] phoneState = new byte[4];
            phoneState[0] = (byte) 0xC5;
            phoneState[1] = (byte) 0x02;
            phoneState[2] = 0x00;
            switch (BTinfo2.bt_status) {
                case BTinfo2.CALL_STATE_FREE:
                    phoneState[3] = (byte) 0x05;
                    break;
                case BTinfo2.CALL_STATE_RINGING:
                    phoneState[3] = (byte) 0x01;
                    break;
                case BTinfo2.CALL_STATE_DIALING:
                    phoneState[3] = (byte) 0x02;
                    break;
                case BTinfo2.CALL_STATE_INCALL:
                    phoneState[3] = (byte) 0x04;
                    break;
                default:
                    phoneState[3] = (byte) 0x05;
                    break;
            }
            sendCmdToCan(phoneState, phoneState.length);
        }
        if (type == 6) {
            mHandler.postDelayed(new Runnable() {

                @Override
                public void run() { 
				 String text = null;
                    byte textId = (byte) 0x03;
                    if (BTinfo.mBTCALLUser != null) {
                        text = BTinfo.mBTCALLUser;
                    } else {
                        text = BTinfo.mBTCALLNumber;
                        textId = (byte) 0x04;
                    }
                    if (text != null) {
                        try {
                            int len = text.getBytes("GBK").length;
                            byte[] phoneText = new byte[len + 4];
                            phoneText[0] = (byte) 0xCA;
                            phoneText[1] = (byte) (len + 2);
                            phoneText[2] = textId;
                            phoneText[3] = (byte) 0x02;//code type
                            byte[] TitleArray = new byte[len];
                            if (TitleArray != null) {
                                TitleArray = text.getBytes("GBK");
                                System.arraycopy(TitleArray, 0, phoneText, 4, TitleArray.length);
                            }
                            sendCmdToCan(phoneText, phoneText.length);
                        } catch (UnsupportedEncodingException e) {
                            // // TODO Auto-generated catch block
                            e.printStackTrace();
                        }
                    }
                    //end run
                }
            }, 500);
        }

    }

    /**
     * =======================
     **/

    private void readAirInfo(byte[] pData, int size) {
        //

        air_obj.setEcon(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        mCanbusData.setACFlag(Util.getData(pData[2], 6));
        if (Util.getData(pData[2], 4, 5) == 0) {
            air_obj.cycleMode(2);
            mCanbusData.setCycleMode(2);
        } else if (Util.getData(pData[2], 4, 5) == 1) {
            air_obj.cycleMode(1);
            mCanbusData.setCycleMode(1);
        }
        air_obj.BigAuto(Util.getData(pData[2], 3));
        air_obj.autoMode(Util.getData(pData[2], 3));
        mCanbusData.setAutoMode(Util.getData(pData[2], 3));
        air_obj.dual(Util.getData(pData[2], 2));
        air_obj.rearDisFog(Util.getData(pData[2], 1));
        mCanbusData.rearDisFog(Util.getData(pData[2], 1));
        //
        switch (pData[3] & 0xff) {
            case 1:
                air_obj.windMode(2);
                mCanbusData.setWindMode(2);
                break;
            case 2:
                air_obj.windMode(3);
                mCanbusData.setWindMode(3);
                break;
            case 3:
                air_obj.windMode(1);
                mCanbusData.setWindMode(1);
                break;
            case 4:
                air_obj.windMode(5);
                mCanbusData.setWindMode(5);
                break;
            case 5:
                air_obj.windMode(4);
                mCanbusData.setWindMode(4);
                break;
            default:
                air_obj.windMode(0);
                mCanbusData.setWindMode(0);
                break;
        }
        //
        air_obj.windLevel(pData[4] & 0xff);
        if (pData[4] == 0) {
            air_obj.airPower(0);
            mCanbusData.setmAirOffON(0);
        } else {
            air_obj.airPower(1);
            mCanbusData.setmAirOffON(1);
        }
        mCanbusData.setWind_level(pData[4] & 0xff);
        //
        if (Util.getData(pData[5], 7) == 0) {// 等级
            air_obj.setLeftTemp(Util.getData(pData[5], 0, 4) + "");
            mCanbusData.setLeftTempNum(Util.getData(pData[5], 0, 4) + "");
        } else {// temperature
            if (pData[5] == (byte) 0xF1) {
                air_obj.setLeftTemp("LO");
                mCanbusData.setLeftTempNum("LO");
            } else if (pData[5] == (byte) 0xF2) {
                air_obj.setLeftTemp("HI");
                mCanbusData.setLeftTempNum("HI");
            } else {
                String temp = 18
                        + (Util.getData(pData[5], 0, 4) * 0.5f)
                        + CanApp.GetInstance().getApplicationContext()
                        .getString(R.string.Centigrade);
                air_obj.setLeftTemp(temp);
                mCanbusData.setLeftTempNum(temp);
            }
        }
        if (Util.getData(pData[6], 7) == 0) {// 等级
            air_obj.setRightTemp("" + Util.getData(pData[6], 0, 4));
            mCanbusData.setRightTempNum("" + Util.getData(pData[6], 0, 4));
        } else {// temperature
            if (pData[6] == (byte) 0xF1) {
                air_obj.setRightTemp("LO");
                mCanbusData.setRightTempNum("LO");
            } else if (pData[6] == (byte) 0xF2) {
                air_obj.setRightTemp("HI");
                mCanbusData.setRightTempNum("HI");
            } else {
                String rightTemp = (18 + (Util.getData(pData[6], 0, 4) * 0.5f))
                        + CanApp.GetInstance().getApplicationContext()
                        .getString(R.string.Centigrade);
                air_obj.setRightTemp(rightTemp);
                mCanbusData.setRightTempNum(rightTemp);
            }
        }
		
		if(Util.isPort()){
			mAirView.Refresh();
		} else {
			if (air_obj.getWind_level() > 0 && CanApp.air_show) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}
	}

	private int calRadarBar(byte data) {
		int result = 8;
		switch (data) {
		case 0x01:
			result = 0;
			break;
		case 0x02:
			result = 2;
			break;
		case 0x03:
			result = 4;
			break;
		case 0x04:
			result = 6;
			break;
		default:
			result = 8;
			break;
		}
		return result;
	}

	private void readRearRadarInfo(byte[] pData, int size) {
		mRadarVedioView.mRearLeft = calRadarBar(pData[2]);
		mRadarVedioView.mRearMidLeft = calRadarBar(pData[3]);
		mRadarVedioView.mRearMidRight = calRadarBar(pData[4]);
		mRadarVedioView.mRearRight = calRadarBar(pData[5]);
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshWithoutTimeout();
		}
	}

	private void readFrontRadarInfo(byte[] pData, int size) {
		mRadarVedioView.mFrontLeft = calRadarBar(pData[2]);
		mRadarVedioView.mFrontMidLeft = calRadarBar(pData[3]);
		mRadarVedioView.mFrontMidRight = calRadarBar(pData[4]);
		mRadarVedioView.mFrontRight = calRadarBar(pData[5]);
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshWithoutTimeout();
		}
	}

	private boolean isShortPower = false;

	private void panelClick(int keycode) {
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
		case 0x01:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			isShortPower = true;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x05:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x08:// SEL
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x0B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
			break;
		case 0x0C:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
			break;
		case 0x0D:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
			break;
		case 0x0E:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
			break;
		case 0x0F:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
			break;
		case 0x10:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
			break;
		case 0x11:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x12:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x13:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x14:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x15:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RANDOM;
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
			break;
		case 0x17:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			break;
		case 0x18:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x19:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP; 
                break;
		case 0x1A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			break;
		case 0x1B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
			break;
		case 0x1C:// DISP 关屏
                mCurrentSWCKeyCode = K_POWER;
                break;
		case 0x1D:
			if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
			 || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x1E:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		case 0x1F:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x20:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x21:// Carlife
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			break;
		case 0x22:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
		}

	}

	private void panelKnob(byte[] pData) {
		switch (pData[2] & 0xff) {
		case 2:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			break;
		case 3:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			break;
		case 9:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			break;
		}
		int num = pData[3] & 0xff;
		for (int i = 0; i < num; i++) {
			PerformSWCKey(mCurrentSWCKeyCode);
		}
		mCurrentSWCKeyCode = 0;
	}

    private int preCarDoor = 0;

    private void readBasicInfo(byte[] pData, int size) {
        if (mDoorView != null) {
            if (Util.getData(pData[2], 2, 7) != preCarDoor) {
                mDoorView.mFrontLeft = Util.getData(pData[2], 6);
                mDoorView.mFrontRight = Util.getData(pData[2], 7);
                mDoorView.mRearLeft = Util.getData(pData[2], 4);
                mDoorView.mRearRight = Util.getData(pData[2], 5);
                mDoorView.mRear = Util.getData(pData[2], 3);
                mDoorView.mFront = Util.getData(pData[2], 2);
                preCarDoor = Util.getData(pData[2], 2, 7);
                int nIsHasOneOpen = mDoorView.mRear + mDoorView.mFront
                        + mDoorView.mFrontLeft + mDoorView.mFrontRight
                        + mDoorView.mRearLeft + mDoorView.mRearRight;
                if (nIsHasOneOpen == 0) {
                    mDoorView.HideMsg();
                } else {
                    mDoorView.RefreshWithoutTimeout();
                }
            }
        }
        //室外温度
        if ( (pData[3] & 0xff) == 0xff) {
            mCanbusData.outdoortemp = "-- " + CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
        } else if ( (pData[3] & 0xff) == 0xfe) {
            mCanbusData.outdoortemp = "";
        } else {
            mCanbusData.outdoortemp = ((pData[3] & 0xff) - 40) + CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
        }

        mCanbusData.RefreshType = CanBaseData.OutdoorTempType;
        NotifyUI(mCanbusData, pData[1]);
    }

    private void readAngleInfo(byte high, byte low) {
        char eps = (char) 0;
        int direction;

        if (Util.getData(high, 7, 7) == 1) {
            direction = -1;//right
        } else {
            direction = 1;//left
        }
        int tmpdata = Util.get2byteToInt((byte) (high & 0x7f), low);
        eps = (char) (tmpdata / 100);// 0x0000~0x1518
        if (eps > 54) {
            eps = 54;
        }
        if (CanRadarVedioWindow.getInst() != null) {
//            Log.e("XYG", "angle direction is "+direction+"  eps is "+(float)eps);
            Integer def = (Integer) CanApp.GetInstance().GetSharedPreference().get("KIA_panoram", 0);
            if (def == 1 && mCanbusData.getmHavePanorama()) {
                CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) 0);
            } else {
                CanRadarVedioWindow.getInst().UpdateBackCarView(direction, eps);
            }
        }
    }



    ISettingItem item_Air_type = new SettingItem();

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    private void initSetting() {
        item_Air_type.setItemTitle(getStr(R.string.raise_besturn_air_type));
        String str_air[][] = {
                {getStr(R.string.raise_besturn_air_manual),
                        getStr(R.string.raise_besturn_air_auto)},
                {"83020100", "83020101"}};
        item_Air_type.setItemDialogStr(str_air);
        int type = (Integer) mSharedPreferencesUtil.get("car_type_air", 0);
        if (type == 0) {
            item_Air_type.setItemIndex(0);
        } else if (type == 1) {
            item_Air_type.setItemIndex(1);
        }

        settingList.clear();

        settingList = addToSettingItem(settingList, item_Air_type);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    /**
     * @param pData
     * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		if (pData[2] == 0x01) {
			item_Air_type.setItemIndex(pData[3]);
			if (pData[3] == 0x00) {
//				Menu[2][0] = 0;
				isManuAir = true;
			} else if (pData[3] == 1) {
//				Menu[1][0] = 0;
				isManuAir = false;
			}
			mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
			NotifyUI(mCanbusData, pData[1]);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
		}
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);
		if (iSettingItem.getItemTitleRid() == R.string.SettingPanorama) {
			try {
				LogUtil.i(TAG, "callBackSetClick KIA_panoram:" + which);
				mSharedPreferencesUtil.put("KIA_panoram", which);
				iSettingItem.setItemIndex(which);
				initPanorama();	
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
		else {
			try {
				mSharedPreferencesUtil.put("car_type_air", which);
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
		

	}

	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[4];
		cmdByte[0] = (byte) 0xA8;
		cmdByte[1] = (byte) 0x02;
		switch (v.getId()) {
		case R.id.air_set_air_off_on:
			cmdByte[2] = 0x00;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}

			break;

		case R.id.air_set_ac:
			cmdByte[2] = 0x01;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_auto:
			cmdByte[2] = 0x02;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;

		case R.id.air_set_wind_up:
			cmdByte[2] = 0x06;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;

		case R.id.air_set_wind_palle:
			cmdByte[2] = 0x07;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;

		case R.id.air_set_wind_pall_down:
			cmdByte[2] = 0x08;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;

		case R.id.air_set_wind_down:
			cmdByte[2] = 0x09;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_wind_up_down:
			cmdByte[2] = 0x0A;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;

		case R.id.air_set_cycle_btn:
			cmdByte[2] = 0x15;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;

		case R.id.air_set_fan_add:
			cmdByte[2] = 0x0B;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fan_dec:
			cmdByte[2] = 0x0C;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_right_t_add:
			break;
		case R.id.air_set_right_t_dec:
			break;
		case R.id.air_set_left_t_add:
			cmdByte[2] = 0x0D;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_t_dec:
			cmdByte[2] = 0x0E;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_back_heat:
			cmdByte[2] = 0x17;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_wind_mode:
			cmdByte[2] = 0x11;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		// case R.id.air_set_wind_pall_down:
		// if (event.getAction() == MotionEvent.ACTION_UP) {
		// cmdByte[3] = 0x21;
		// } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
		// cmdByte[3] = 0x00;
		// }
		// break;

		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}

		return super.callBackOnTouch(v, event);
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub

	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	/**
	 * 如果有差异，则需子类复写实现跳转
	 */
	public void dealAirSet() {
		if(!Util.isPort()) return;
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BESTURN_17X80 
				&& Util.isPort()) {
			super.dealAirSet();
			return;
		}
		Log.d(TAG, "dealAirSet getAirSetShow()=="+getAirSetShow());
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			if(isManuAir) {
				Util.goToFragment(mServiceContext,Fragment_AirSetMondeo.class.getName());
			}else {
				Util.goToFragment(mServiceContext,Besturn_AirFragment.class.getName());
			}
		}
	}

	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

		byte[] pData = new byte[255];
		int len = 0;
		switch (wParam) {
		case canBusSet360Camera:
			pData[0] = (byte) 0xA7;
			pData[1] = 0x01;
			pData[2] = (byte) lParamL;
			len = 3;
			break;
			
		}
	
		if (len == 0) {
			return false;
		}
		sendCmdToCan(pData, len);
		return true;
	}
	
	ISettingItem item_camera = null;
	
	ArrayList<ISettingItem> cameraList = null;
	IMenuItem cameramenu = null;
	private void initSettingCamera(){
		if (item_camera == null){
			item_camera = new SettingItem();
			Object object[][]=
				 {{R.string.close,R.string.open} 
				 , {"",""}};
			item_camera.setItemDialogObject(object);
			item_camera.setItemTitleRid(R.string.SettingPanorama);
			item_camera.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
		}
		if (cameraList == null) {
			cameraList = new ArrayList<ISettingItem>();
		}
		cameraList.clear();
		cameraList = addToSettingItem(cameraList, item_camera);
		if (cameramenu == null) {
			cameramenu = new MenuItem();
		}
		cameramenu.setMenuTitle("settingcamera");
		cameramenu.setSettingItem(cameraList);

		allMenu = addToMenu(allMenu, cameramenu);
	}
	
	 public void OnItemClickCanMenuFragment(CanActivity canActivity,int imageID) {
		 if (canActivity == null) {
    		return;
		 }
		 if(imageID == R.drawable.can_setting){
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		 }else if(imageID == R.drawable.can_panorama){
			 Log.d(TAG, "OnItemClickCanMenuFragment!!");
			 sendStringCmd("8401FF");
			 handle360Video(true);  
			}
	 }
	 
}
