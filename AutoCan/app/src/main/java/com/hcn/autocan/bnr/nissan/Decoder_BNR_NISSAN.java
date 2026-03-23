package com.hcn.autocan.bnr.nissan;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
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
import android.sourceservice.ExtAudioMuxer;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

/**
 * 比纳瑞
 *
 * @author lhr
 * 2018-09-30
 */
public class Decoder_BNR_NISSAN extends CanDataBaseDecorder {
    private static String TAG = MyContants.TAG + "bnr Nissan-->";
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;

    private CanData_BNR_NISSAN mCanbusData;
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
            //	{ R.drawable.can_setting, R.string. main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
    };
    int[][] Menu_xtrail = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_panorama, R.string.panoram},
    };

    public int[][] getMainMenuItemData() {
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_NISSAN_XTRAIL_360
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_NISSAN_2014_XTRAIL_H
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_NISSAN_2014_XTRAIL_L
                ) {
            return Menu_xtrail;
        }
        return Menu;
    }

    private UIEQDataInfo mEqDataInfo = null;

    private int lastMode = 0;   //默认FM

    public Decoder_BNR_NISSAN(Context mContext) {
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
            mCanbusData = new CanData_BNR_NISSAN();
        }
        initSetting();

        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxCurrVol = 40;
            mEqDataInfo.m_bMaxBalance = 10;
            mEqDataInfo.m_bMaxTre = 10;
            mEqDataInfo.m_bMaxBass = 10;
            mEqDataInfo.m_bMaxMid = 10;
            mEqDataInfo.m_bMaxBoom = 10;
            mEqDataInfo.m_bHaveMute = false;
            mEqDataInfo.m_bHaveReset = false;
            mEqDataInfo.m_bHaveBoom = false;
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.m_bHaveSurroundSound = true;
            mEqDataInfo.m_bHaveOnOffTemp = true;

            mEqDataInfo.title_sourround = getStr(R.string.bnr_nissan_hr);
            mEqDataInfo.title_mid = getStr(R.string.bnr_nissan_hr_volume);
            mEqDataInfo.title_onOffTemp = getStr(R.string.bnr_nissan_sound_driver);

            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }

        mRadarOnClick = new ChangAnRadarOnClick();

        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.GONE);
                        layout_360_ctrl = null;
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        camera_close = null;
                        imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.VISIBLE);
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
	sendStringCmd("810101");
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanData_BNR_NISSAN();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;
    private byte[] pannelArr = null;
    private byte[] airArr = null;
    private byte[] air_rear_arr = null;
    private byte[] rightVArr = null;
    private int flag_rear = 0;

    private byte[] eqArr = null;
    private byte[] sosArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x20:
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }

                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x21:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x22:
            case 0x23:
                ReadRadarInfo(pData, size);
                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                break;
            case 0x29:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_NISSAN_XTRAIL_360) {
                    return false;
                }
                readAngleInfo(pData[3], pData[2]);
                break;
            case 0x2F:
                switch (pData[2]) {
                    case 0x01:
                    case 0x02:
                    case 0x03:
                    case 0x09:
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                        break;
                    case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX; 
                        break;
                    case 0x05:
                    case 0x06:
                    case 0x0A:
                    case 0x0F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO; 
                        break;
                    case 0x07:
                        Util.startA2Dp(mServiceContext);
                        mCurrentSWCKeyCode = 0;
                        break;
                    case 0x04:
                    case 0x0B:
                    case 0x0C:
                    case 0x0D:
			case 0x0E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x10:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV; 
				break;
			case 0x11:
				 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
    			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
	        	 {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
	        	 }else
	        	 {
	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
	        	 }
				break;
			case 0x12:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			}
                PerformSWCKey(mCurrentSWCKeyCode);
                mCurrentSWCKeyCode = 0;
                break;
            case (byte) 0x30:
                ReadVersionInfo(pData, size);
                break;
            case 0x32:
                ReadSettingInfo(pData, size);
                break;
            case (byte) 0xD1: // 低配不带右视
                ReadRightVideo(pData, size);
                break;
            case (byte) 0x91:
                if (!Util.checkDiff(pData, sosArr, pData[1], 2)) {
                    return false;
                }
                ReadSOSInfo(pData, size);
                sosArr = pData;
                break;
            case (byte) 0x93:
                if (!Util.checkDiff(pData, eqArr, pData[1], 2)) {
                    return false;
                }
                ReadEqInfo(pData, size);
                eqArr = pData;
                break;
            case 0x40:
                ReadSysInfo(pData, size);
                break;
        }

        return false;
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSOSInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        // 非1G机器不支持
        if (!ExtAudioMuxer.ExtAudioAvailable)
            return;

        int Mode = mCurMode;

        if (pData[2] == 1) {  //request channel to aux

            if (Mode != AppMode.FRONT_AUX) {
                setLastMode(Mode);
            }
            SaveFrontAvinType();
        } else {   //release aux to old mode
            changeMode();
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

    /**
     * @param pData
     * @param size
     */
    private void ReadSysInfo(byte[] pData, int size) {
        if (Util.getData(pData[2], 3, 3) == 1) {
            handle360Video(true);
        } else {
            handle360Video(false);
        }

        mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void ReadEqInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        Log.i(TAG, "eq data comming");
        mEqDataInfo.m_bCurrVol = (byte) (pData[2]);
        mEqDataInfo.m_bFad = (byte) (pData[6] + 5);
        mEqDataInfo.m_bBal = (byte) (pData[5] + 5);

        mEqDataInfo.m_bTre = (byte) (pData[4] + 5);
        mEqDataInfo.m_bMid = (byte) (pData[9] + 5);

        mEqDataInfo.m_bBass = (byte) (pData[3] + 5);

        //	mEqDataInfo.m_bBoom = (byte) (pData[8] );
        mEqDataInfo.m_bSpeedOfLinkage = (byte) pData[7];
        mEqDataInfo.m_bSurroundSound = (byte) pData[8];
        mEqDataInfo.m_bOnOffTemp = (byte) pData[10];

        mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);

//		if(mEqDataInfo.m_bSurroundSound==0)
//		{
//			mEqDataInfo.title_sourround=getStr(R.string.hw_haval_hr);
//		}else
//		{
//			mEqDataInfo.title_sourround=getStr(R.string.hw_haval_lt);
//		}
        Log.i(TAG, "m_bBal " + mEqDataInfo.m_bBal);
        Log.i(TAG, "m_bFad " + mEqDataInfo.m_bFad);
        Log.i(TAG, "bass " + mEqDataInfo.m_bBass);
        Log.i(TAG, "m_bMid " + mEqDataInfo.m_bMid);
        Log.i(TAG, "m_bTre " + mEqDataInfo.m_bTre);
        Log.i(TAG, "m_bCurrVol " + mEqDataInfo.m_bCurrVol);
        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[1]);

    }

    private int getEQSting(byte index) {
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


    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        initSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    //车门数据有变化才刷新
    int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {
        // mDoorView.mFront=Util.getData(pData[2],2,2);
        mDoorView.mRear = Util.getData(pData[2], 3, 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[2], 3, 7))
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = Util.getData(pData[2], 3, 7);
    }

    private void ReadCarInfo(byte[] pData, int size) {

        //方控
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private void ReadRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (pData[0] == 0x22) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 4);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 4);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 4);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5], 4);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 4);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 4);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 4);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5], 4);
        }
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 4);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 4);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 4);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 4);
            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 4);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 4);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 4);
            mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 4);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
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

    private int getRadarLevel(int data, int level) {
        int radarData = 0;
        radarData = data & 0xff;
        int level_temp = 0;

        if (radarData == 0) {
            level_temp = 8;
        }
        switch (level) {
            case 4:
                if (radarData == 1) {
                    level_temp = 1;
                } else if (radarData == 2) {
                    level_temp = 3;
                } else if (radarData == 3) {
                    level_temp = 5;
                } else if (radarData == 4) {
                    level_temp = 7;
                }

                break;
            case 5:
                if (radarData == 1) {
                    level_temp = 7;
                } else if (radarData == 2) {
                    level_temp = 5;
                } else if (radarData == 3) {
                    level_temp = 3;
                } else if (radarData == 4) {
                    level_temp = 2;
                } else if (radarData == 5) {
                    level_temp = 1;
                }
                break;
            case 6:
                if (radarData == 1) {
                    level_temp = 7;
                } else if (radarData == 2) {
                    level_temp = 5;
                } else if (radarData == 3) {
                    level_temp = 4;
                } else if (radarData == 4) {
                    level_temp = 3;
                } else if (radarData == 5) {
                    level_temp = 2;
                } else if (radarData == 6) {
                    level_temp = 1;
                }
                break;
            case 3:
                if (radarData == 1) {
                    level_temp = 7;
                } else if (radarData == 2) {
                    level_temp = 4;
                } else if (radarData == 3) {
                    level_temp = 1;
                }
                break;
            case 7:
                Log.i(TAG, "radar data" + radarData);
                if (radarData < 8) {
                    level_temp = 8 - radarData;
                }
                Log.i(TAG, "level temp " + level_temp);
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
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {
            isoString = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            //// TODO Auto-generated catch block
            e.printStackTrace();
        }
        Log.i(TAG, "lhr version " + isoString);
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    int old_outdoor_data = 0;
    int temp_unit = 0;
    float step = 0.5f;

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7, 7));
        //		air_obj.ACMax(Util.getData(pData[2],5,5));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        air_obj.rearDisFog(Util.getData(pData[2], 4, 4));
        //air_obj.Sync(Util.getData(pData[2], 4, 4));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.maxFront(Util.getData(pData[2], 1, 1));

        air_obj.frontWinHeatSp(Util.getData(pData[6], 4, 4));

        air_obj.frontDisFog(Util.getData(pData[6], 4, 4));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        //air_obj.setWindModeRight(dealWindModeR(Util.getData(pData[7], 0, 2)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));

        if( Util.getData(pData[6], 2, 2) == 1){
            air_obj.ACMax(2);
        }else {
            air_obj.ACMax(0);
        }

        temp_unit = Util.getData(pData[6], 0, 0); //0 摄氏度 1 华氏度
        if (Util.getData(pData[5], 7, 7) == 1) {
            step = 1.0f;
        } else {
            step = 0.5f;
        }

        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LOW");
        } else if ((pData[4] & 0xFF) == 0x7F) {
            air_obj.setLeftTemp("HI");
        } else {
            float temp = Util.get1byteToShort(pData[4]) * step;
            if (temp_unit == 1) {
                air_obj.setLeftTemp("" + temp + "℉");
            } else {
                air_obj.setLeftTemp("" + temp + "℃");
            }
        }

        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LOW");
        } else if ((pData[5] & 0xFF) == 0x7F) {
            air_obj.setRightTemp("HI");
        } else {
            float temp = Util.get1byteToShort(pData[5]) * step;
            if (temp_unit == 1) {
                air_obj.setRightTemp("" + temp + "℉");
            } else {
                air_obj.setRightTemp("" + temp + "℃");
            }
        }
//
//		        int outdoorTemp=(int) (Util.get1byteToShort(pData[7]));
//		        int outdoorData=Util.get1byteToShort(pData[7]);
//		        if(outdoorData!=old_outdoor_data)
//		        {
//		        	mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
//		                    + mServiceContext.getString(R.string.Centigrade);
//		       	 mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
//				  NotifyUI(mCanbusData, pData[1]);
//				  old_outdoor_data=outdoorData;
//				  return;
//		        }
        //售后20201104 不根据空调显示标志位判断是否显示空调。根据数据是否变化来处理
		if(Util.isPort()){        
			if ((air_obj.getPowerFlag()== 1 ||air_obj.getWind_level()>=0) &&CanApp.air_show) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else{
			if ((air_obj.getPowerFlag()== 1 ||air_obj.getWind_level()>0) &&CanApp.air_show) {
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
        if (mCurrentSWCKeyCode != 0
                || mbSWCLongPress == true) {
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
            case 0x07:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break; 
            case 0x08:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
            	break;
            case 0x09:
            	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_NISSAN_XIMA) {
            		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
            	}else {
		            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
		    			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
			        	 {
			        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
			        	 }else
			        	 {
			        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
			        	 }
            	}
                break; 
            case 0x0A:
            	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_NISSAN_XIMA) {
            		 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
                			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
            	        	 {
            	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
            	        	 }else
            	        	 {
            	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
            	        	 }
            	}else {
            		
            		  if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_NISSAN_XTRAIL_360
                              ||CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_NISSAN_2014_XTRAIL_H
                              ||CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_NISSAN_2014_XTRAIL_L)
            		  {
            				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE ) {
                    			sendStringCmd("C6020201");
                    			mCurrentSWCKeyCode=0; 
                    			return ;
            				} 
            		  }
            				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
            		   
            	}	  
            	 
            	
            	break;
//            case 0x13:
//            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
//                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
//            	break;
//            case 0x14:
//            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
//                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
//            	break;
            case 0x15:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
            	break;
            case 0x16:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
            	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x70:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
            	break;
            case 0x87:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
            	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
           	break;
            case 0x60:  //up
            case 0x61: //right up
            case 0x67: //left up 
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x62: //right
           	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;  
             mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x63: //right down
            case 0x64: //down
            case 0x65://left down
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x66:
           	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;  
             mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break; 
            case 0x71:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
            	break;
            case 0x72:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
            	break;
            case 0x73:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
            	break;
            case 0x74: //right  
			 		 goToOffset(1,  OpandoraKeyIndex.KEY_SMART_CCW); 
            	break; 
            case 0x75: //left 
			 		 goToOffset(1,  OpandoraKeyIndex.KEY_SMART_CW);
            	break;
            case 0x19:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
            	break; 
            case 0x30:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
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
		case OpandoraKeyIndex.KEY_MODE:// 长按切源为进设置
            PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
            break;
		case OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE: 
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_NISSAN_XTRAIL_360
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_NISSAN_2014_XTRAIL_H
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_NISSAN_2014_XTRAIL_L) {
                        handle360Video(true);
					} 
			break;
		default:
			break;
		}
	
		mSWCKeyIntervalTime = System.currentTimeMillis();
	} 

    private int dealWindMode(int data) {
        switch (data) {
            case 0x00:
                return 0;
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
            case 0x07:
                return MyContants.WM_UP_PARALLEL_DOWN;
        }
        return 0;
    }

    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
    }

    /**
     * 0到54 范围
     * -1 右
     * 1 左
     * 右视不显示轨迹
     *
     * @param dataH
     */
    private void readAngleInfo(byte dataH, byte dataL) {
        if (mCanbusData.getRightVideo() == 1) {
            CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
            return;
        }

        int eps = 0;
        int direction = 0;
        eps = (int) (((dataH & 0xff) * 256 + Util.get1byteToShort(dataL)));

        if (Util.getData(dataH, 7, 7) == 1) {
            direction = 1;
            eps = (65535 - eps);
            eps = eps / 100;
        } else {
            direction = -1;
            eps = eps / 100;
        }
        eps = (int) ((eps / 46f) * 54);
//		Log.i(TAG, "esp "+eps);
//		Log.i(TAG, "direction "+direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        byte mediaArr[] = new byte[0x0A];
        mediaArr[0] = (byte) 0xC0;
        mediaArr[1] = (byte) 0x08;
        mediaArr[2] = (byte) 0x08;
        mediaArr[3] = (byte) 0x11;

        mediaArr[4] = Util.LoByte((char) mTotleIndex);
        mediaArr[5] = Util.HiByte((char) mTotleIndex);
        mediaArr[6] = Util.LoByte((char) mCurrentIndex);
        mediaArr[7] = Util.HiByte((char) mCurrentIndex);
        mediaArr[8] = (byte) mMinute;
        mediaArr[9] = (byte) mSecond;
        sendCmdToCan(mediaArr, mediaArr.length);
        mediaArr = null;

//		byte []  title_arr=new byte[36];
//		for(int index=0;index<title_arr.length;index++)
//		{
//			title_arr[index]=(byte) 0x00;
//		}
//		title_arr[0] = (byte) 0xCB;
//		title_arr[1] = (byte) 34;
//		title_arr[2]=0x02;
//		title_arr[3]=0x02;
//		sendSrcCmdByCharSet(title_arr,mTitle,4,"UTF-16LE");
//		title_arr=null;
//
//		byte []  mAlbumArr=new byte[36];
//		for(int index=0;index<mAlbumArr.length;index++)
//		{
//			mAlbumArr[index]=(byte) 0x00;
//		}
//		mAlbumArr[0] = (byte) 0xCB;
//		mAlbumArr[1] = (byte) 34;
//		mAlbumArr[2]=0x03;
//		mAlbumArr[3]=0x02;
//		sendSrcCmdByCharSet(mAlbumArr,mAlbum,4,"UTF-16LE");
//		mAlbumArr=null;
//
//		byte []  mArtistArr=new byte[36];
//		for(int index=0;index<mArtistArr.length;index++)
//		{
//			mArtistArr[index]=(byte) 0x00;
//		}
//		mArtistArr[0] = (byte) 0xCB;
//		mArtistArr[1] = (byte) 34;
//		mArtistArr[2]=0x04;
//		mArtistArr[3]=0x02;
//		sendSrcCmdByCharSet(mArtistArr,mArtist,4,"UTF-16LE");
//		mArtistArr=null;
    }

    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type);
//		Log.i(TAG, "BTinfo2.bt_signal "+BTinfo2.bt_signal);
//		Log.i(TAG, "BTinfo2.bt_battery "+BTinfo2.bt_battery);
//		byte btStatusArr[]=new byte[4];
//		btStatusArr[0]=(byte) 0xC5;
//		btStatusArr[1]=0x02;
//		btStatusArr[2]=(byte) (BTinfo2.bt_signal<<4 |BTinfo2.bt_battery);
//		int btStatus=0;
//		if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_DIALING) {
//			btStatus=2;
//		}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_INCALL) {
//			btStatus=4;
//		}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_RINGING) {
//			btStatus=1;
//		}
//
//		// 0 disconnect //1 connecting //2 disconnecting //3 connected
//		int btConn=0;
//		if(BTinfo.state ==0){
//			btConn=0;
//		}else if(BTinfo.state ==1)
//		{
//		}else if(BTinfo.state ==3)
//		{
//			btConn=1;
//		}
//
//		btStatusArr[3]= (byte) (btConn<<4|btStatus);
//		sendCmdToCan (btStatusArr,btStatusArr.length);

        String btNum = "" + BTinfo.mBTCALLNumber;
        byte[] btinfo_arr = new byte[0x23];
        for (int index = 0; index < btinfo_arr.length; index++) {
            btinfo_arr[index] = 0x46;  //ASSIIC F
        }
        btinfo_arr[0] = (byte) 0xCB;
        btinfo_arr[1] = (byte) 0x21;
        btinfo_arr[2] = (byte) 0x01;
        Log.i(TAG, "bt number " + BTinfo.mBTCALLNumber);
        if (btNum.length() > 1) {
            sendStringCmd("C0020B40");
        }
        btNum = btNum.replace(" ", "");
        sendSrcCmd(btinfo_arr, btNum, 3);
        btinfo_arr = null;
//
//		byte []  btName_arr=new byte[0x23];
//		String btName=BTinfo.mBTCALLUser;
//		for(int index=0;index<btName_arr.length;index++)
//		{
//			btName_arr[index]=0x00;  //ASSIIC F
//		}
//		btName_arr[0] = (byte) 0xCB;
//		btName_arr[1] = (byte) 0x21;
//		btName_arr[2] = (byte) 0x05;
//		Log.i(TAG, "bt mBTCALLUser "+BTinfo.mBTCALLUser);
//		sendSrcCmdByCharSet(btName_arr,btName,3,"UTF-16LE");
//		btName_arr=null;
    }

    public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
            Log.i(TAG, "cmd str " + cmd);

            try {
                tem = new byte[cmd.getBytes("ISO-8859-1").length];
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes("ISO-8859-1");
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            if (tem.length > srcCmd.length - offset)
                temp = srcCmd.length - offset;
            else
                temp = tem.length;

            for (i = 0; i < temp; i++) {
                srcCmd[i + offset] = tem[i];

            }

            sendCmdToCan(srcCmd, srcCmd.length);
        } catch (Exception e) {
            // TODO: handle exception
            Log.i(TAG, "send err " + e.getMessage());
        }

    }

    /**
     * @param srcCmd 所有数据
     * @param cmd    真实数据字符串
     * @param offset
     */
    public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd, int offset, String charSet) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
            //Log.i(TAG, "cmd str "+cmd);
            try {
                tem = new byte[cmd.getBytes(charSet).length];
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes(charSet);
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            if (tem.length > srcCmd.length - offset)
                temp = srcCmd.length - offset;
            else
                temp = tem.length;

            for (i = 0; i < temp; i++) {
                srcCmd[i + offset] = tem[i];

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

        switch (curMode) {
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
        if (curMode != AppMode.TUNER
                && curMode != AppMode.MUSIC
                && curMode != AppMode.VIDEO
                && curMode != AppMode.AUX
                && curMode != AppMode.BTA2DP) {
            sendStringCmd("C0080000000000000000");
        }
    }

    @Override
    public boolean RadioInfo() {

        byte radioArr[] = new byte[0x0A];
        radioArr[0] = (byte) 0xC0;
        radioArr[1] = 0x08;
        radioArr[2] = 0x01;
        radioArr[3] = 0x01;
        radioArr[4] = 0x00;
        //RadioInfoData.RadioInfo_Freq=RadioInfoData.RadioInfo_Freq/10;
        Log.i(TAG, "RadioInfoData.RadioInfo_Freq " + RadioInfoData.RadioInfo_Freq);


        if (RadioInfoData.RadioInfo_band < 3) //fm
        {
            radioArr[4] = 0x00;
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);

        } else { //am
            radioArr[4] = 0x10;
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
        }

        radioArr[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
        radioArr[8] = 0x00;
        radioArr[9] = 0x00;
        Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

        sendCmdToCan(radioArr, radioArr.length);
        radioArr = null;
//
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        int int_mute = 0;
        if (isMute) {
            int_mute = 1;
        } else {
            int_mute = 0;
        }
        byte volumeArr[] = new byte[3];
        volumeArr[0] = (byte) 0xC4;
        volumeArr[1] = 0x01;
        volumeArr[2] = (byte) (int_mute << 7 | vol);
        sendCmdToCan(volumeArr, volumeArr.length);
        volumeArr = null;
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte cmdByte[] = new byte[4];
        cmdByte[0] = (byte) 0xE0;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x01;
                }

                break;

            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x17;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x17;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x15;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x15;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fornt_heat_sp:

                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x27;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x27;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fornt_heat:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x27;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x27;
					cmdByte[3]=0x01; 
				}
			break;
		case R.id.air_set_max_front:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{ 
			  cmdByte[2]=0x13;
				cmdByte[3]=0x00; 
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{ 
				  cmdByte[2]=0x13;
					cmdByte[3]=0x01; 
				}
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x14;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x14;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x08;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x08;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x07;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x07;
                    cmdByte[3] = 0x01;
                }
                break;

            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0A;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0A;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x09;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x09;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x03;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x03;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x02;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x02;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x05;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x05;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x04;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x04;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x21;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x21;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x24;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x24;
                    cmdByte[3] = 0x01;
                }
                break;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }

        return super.callBackOnTouch(v, event);
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        //acc 上电时，发送时间信息。
        if (AccOn == 1) {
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
     int old_minute = -1;
     int old_timeformat = 0;
     GregorianCalendar ca = null;
        private void sendTimeInfo()
        {

            ContentResolver cv = null;
             String strTimeFormat =  null;
             cv = CanApp.GetInstance().getContentResolver();
              strTimeFormat =  android.provider.Settings.System.getString(cv,
                                        android.provider.Settings.System.TIME_12_24);
              int timeFormat=0;
              if("24".equals(strTimeFormat))
               {
                  timeFormat=0x00;
               }else
               {
                   timeFormat=1;
               }

            time = new Time();
            time.setToNow();
            if (time.second % 0x03 == 0) {
            sendCarType();
            }
            ca = new GregorianCalendar();
            if(old_minute==time.minute && old_timeformat == timeFormat)
            {
                time=null;
                ca = null;
                return;
            }

            byte []srcCmd=new byte[6];
            for(int index=0;index<srcCmd.length;index++)
            {
                srcCmd[index]=0x00;
            }
            srcCmd[0] = (byte) 0xC6;
            srcCmd[1] = (byte) 0x04;
            srcCmd[2] = (byte) 0x01;
            if(timeFormat==0) { //24
                   srcCmd[3]=(byte) ( time.hour&0x7F);
               }else {//12
                   if(( time.hour&0x7F)>12)
                       srcCmd[3]=(byte) (( time.hour&0x7F)- 12);
                   else
                       srcCmd[3]=(byte) ( time.hour&0x7F);
               }
           srcCmd[4]=(byte) time.minute;
           if(timeFormat==0) { //24
               srcCmd[5]=0x00;
           }else { //12 am /pm d
               if(ca.get(GregorianCalendar.AM_PM)==0  ) { //am
                   srcCmd[5]=1<<6 ;
               }else {
                   srcCmd[5]=(byte) (1<<6|1<<7)  ;   //pm
               }
           }
             old_minute=time.minute;
             old_timeformat = timeFormat;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    byte [] typeCmd=new byte[3];
    private void sendCarType(){
        typeCmd[0]=(byte)0xe2;
        typeCmd[1]=(byte)0x01;
        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_NISSAN_2014_XTRAIL_H){
            typeCmd[2]=0x00;
        }else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_NISSAN_2014_XTRAIL_L){
            typeCmd[2]=0x01;
        }else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_NISSAN_2016_QASHQAI_MANNUL){
            typeCmd[2]=0x03;
        }else if(CanApp.getCanBusType()==AutoCanBusType.CBT_BNR_NISSAN_2016_QASHQAI_AUTO){
            typeCmd[2]=0x02;
        }else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_NISSAN_2013_TEANA_MANNUL){
            typeCmd[2]=0x05;
        }else if(CanApp.getCanBusType()==AutoCanBusType.CBT_BNR_NISSAN_2013_TEANA_AUTO){
            typeCmd[2]=0x04;
        }else if(CanApp.getCanBusType()==AutoCanBusType.CBT_BNR_NISSAN_08_12_TEANA_MANNUL){
            typeCmd[2]=0x07;
        }else if(CanApp.getCanBusType()==AutoCanBusType.CBT_BNR_NISSAN_08_12_TEANA_AUTO){
            typeCmd[2]=0x06;
        } else if(CanApp.getCanBusType()==AutoCanBusType.CBT_BNR_NISSAN_11_16_TIIDA_MANNUL){
            typeCmd[2]=0x09;
        }  else if(CanApp.getCanBusType()==AutoCanBusType.CBT_BNR_NISSAN_11_16_TIIDA_AUTO){
            typeCmd[2]=0x08;
        }
        sendCmdToCan(typeCmd,typeCmd.length);
    }

    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if(canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            ((CanActivity) canActivity)
                    .switchFragment(HW_SettingFragmet.class
                            .getName());
        }else if (imageID == R.drawable.can_air) {
            ((CanActivity) canActivity)
                    .switchFragment(Fragment_AirSetMondeo.class
                            .getName());
        }else  if (imageID == R.drawable.can_eq) {
            ((CanActivity) canActivity)
                    .switchFragment(UIEQFragment.class.getName());
        }else if (imageID == R.drawable.can_panorama) {
            sendStringCmd("C6020201");
             handle360Video(true);
        }
    }
    //默认凌派
    ISettingItem item_Language = null;

    ArrayList<ISettingItem> settingList = null;

    IMenuItem menuSetting = null;
    String str_language[][] = {{""}, {"C6020202"}};


    private void initSetting() {
        if (item_Language == null) {
            item_Language = new SettingItem();

            settingList = new ArrayList<ISettingItem>();
            menuSetting = new MenuItem();
        }
        item_Language.setItemTitle(getStr(R.string.hw_gm_private_language));
        item_Language.setItemDialogStr(str_language);
        item_Language.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_Language);


        menuSetting.setMenuTitle(getStr(R.string.raise_hd_set_one));
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }


    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_launguage_mode))) {
            //	item_launguage_mode.setItemIndex(which);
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

    public ArrayList<IMenuItem> getMenuItemList() {

        return allMenu;
    }

    /**
     * 打开右视：不显示雷达，不显示轨迹。
     * 倒车状态下 则把信号切到AUX。
     * 非倒车状态下，先打开倒车APP，然后切AUX。
     * <p>
     * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。
     * 倒车状态下，将信号切到 倒车信号。
     * 非倒车情况下。如果进入过右视，则退出倒车APP。如果没进入过，则不操作。
     *
     * @param pData
     * @param size
     */
    boolean key_press = false;
    boolean key_release = false;
    int right_v = 0;

    private void ReadRightVideo(byte[] pData, int size) {
        // TODO Auto-generated method stub


        Log.i(TAG, "right video " + mCanbusData.getRightVideo());

        if (mCanbusData.getRightVideo() == 1) //打开右视
        {
            handleRightVideo(true);
        }

        if (mCanbusData.getRightVideo() == 0) {
            handleRightVideo(false);
        }

    }

    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.camera_change:
                    byte[] data = new byte[3];
                    data[0] = (byte) 0xC7;
                    data[1] = 0x01;
                    data[2] = 0x01;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    sendStringCmd("C6020201");
                    handle360Video(false);
                    break;
                default:
                    break;
            }
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    @Override
    public void deal360() {
        sendStringCmd("C6020201");
        handle360Video(true);
    }

    @Override
    public void RequestEvery200ms() {
        super.RequestEvery200ms();
        if (mbackCarStatus == START) {
            sendStringCmd("900129");
        }
    }

    private static final int DISMISS_ICON = 2;//LBW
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
                camera_close = null;
                break;
        }
    }

    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    class EqPageOnClick implements OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[0x04];
            data[0] = (byte) 0x83;
            data[1] = (byte) 0x02;

            switch (v.getId()) {
                case R.id.btn_reset_eq:
//								data[2] = 0x0A;
//								data[3] = 0x00;
//								sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_add:
                    if (mEqDataInfo.m_bTre <= 0x0A && mEqDataInfo.m_bTre >= 0) {
                        data[2] = 0x23;
                        data[3] = 0x21;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre <= 0x0A && mEqDataInfo.m_bTre >= 0) {
                        data[2] = 0x23;
                        data[3] = 0x31;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid <= 0x0A && mEqDataInfo.m_bMid >= 0) {
                        data[2] = 0x28;
                        data[3] = 0x21;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid <= 0x0A && mEqDataInfo.m_bMid >= 0) {
                        data[2] = 0x28;
                        data[3] = 0x31;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass <= 0x0A && mEqDataInfo.m_bBass >= 0) {
                        data[2] = 0x22;
                        data[3] = 0x21;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass <= 0x0A && mEqDataInfo.m_bBass >= 0) {
                        data[2] = 0x22;
                        data[3] = 0x31;
                        sendCmdToCan(data, data.length);
                    }
                    break;

                case R.id.btn_balance_left:
                    if (mEqDataInfo.m_bBal <= 0x0A && mEqDataInfo.m_bBal >= 0) {
                        data[2] = 0x24;
                        data[3] = 0x31;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_balance_right:
                    if (mEqDataInfo.m_bBal <= 0x0A && mEqDataInfo.m_bBal >= 0) {
                        data[2] = 0x24;
                        data[3] = 0x21;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_balance_up:
                    if (mEqDataInfo.m_bFad <= 0x0A && mEqDataInfo.m_bFad >= 0) {
                        data[2] = 0x25;
                        data[3] = 0x31;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_balance_down:
                    if (mEqDataInfo.m_bFad <= 0x0A && mEqDataInfo.m_bFad >= 0) {
                        data[2] = 0x25;
                        data[3] = 0x21;
                        sendCmdToCan(data, data.length);
                    }
                    break;

                case R.id.btn_vol_add:
                    if (mEqDataInfo.m_bCurrVol <= 40 && mEqDataInfo.m_bFad >= 0) {
                        data[2] = 0x21;
                        data[3] = 0x21;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_vol_sub:
                    if (mEqDataInfo.m_bCurrVol <= 40 && mEqDataInfo.m_bFad >= 0) {
                        data[2] = 0x21;
                        data[3] = 0x31;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.tv_SurroundSound:

                    data[2] = 0x27;
                    if (mEqDataInfo.m_bSurroundSound == 0) {
                        data[3] = 0x01;
                    } else {
                        data[3] = 0x00;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_on_off_temp:
                    data[2] = 0x29;
                    if (mEqDataInfo.m_bOnOffTemp == 0) {
                        data[3] = 0x01;
                    } else {
                        data[3] = 0x00;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_add:
                    if (mEqDataInfo.m_bSpeedOfLinkage <= 5 && mEqDataInfo.m_bFad >= 0) {
                        data[2] = 0x26;
                        data[3] = 0x21;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_speed_sub:
                    if (mEqDataInfo.m_bSpeedOfLinkage <= 5 && mEqDataInfo.m_bFad >= 0) {
                        data[2] = 0x26;
                        data[3] = 0x31;
                        sendCmdToCan(data, data.length);
                    }
                    break;

                default:
                    break;
            }
        }
}
	@Override
	public void dealAirSet() {
		// TODO Auto-generated method stub
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
	}		 
}
