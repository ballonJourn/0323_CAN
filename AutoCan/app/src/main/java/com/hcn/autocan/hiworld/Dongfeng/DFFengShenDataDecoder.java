package com.hcn.autocan.hiworld.Dongfeng;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;

import android.content.Context;
import android.os.Message; 
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.common.*;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.CanWarningWindow;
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
import com.hcn.util.Utility;

public class DFFengShenDataDecoder extends CanDataBaseDecorder{

    CanbusDataDFFS mCanbusData = null;
    CanWarningWindow mWarning = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    protected CanAirWindowDisp mAirViewPort = null;
    protected CanAirWindowDisp mAirView_rear = null;
    
    int[][] mMenuItemData = {
            { R.drawable.can_info, R.string.main_carinfo },
            { R.drawable.can_air, R.string. main_carAir },
            { R.drawable.can_setting, R.string.main_canset },
    };
    int[][] mMenuItemData_P = {
            { R.drawable.can_info, R.string.main_carinfo },
            { R.drawable.can_air, R.string. main_carAir }, 
    };
    
    int[] VISIBLE_ID = { 
           R.id.air_set_air_off_on,
           R.id.air_set_ac,
//           R.id.air_set_sync,
           R.id.air_set_auto,
           R.id.air_set_fornt_heat,
           R.id.air_set_back_heat,
           R.id.air_set_wind_up,
           R.id.air_set_wind_palle,
           R.id.air_set_wind_down,
//           R.id.air_set_left_heat,
//           R.id.air_set_right_heat,
//           R.id.air_set_rear,
//           R.id.air_set_air_off_on_rear,
           R.id.air_set_wind_mode,
//           R.id.air_set_left_chair_wind,
//           R.id.air_set_right_chair_wind,
//           R.id.air_set_filter,
           R.id.air_set_wind_pall_down,
           R.id.air_set_wind_up_down,
//           R.id.air_set_ac_max,
//           R.id.air_set_rear_lock,
//           R.id.air_manual,
//           R.id.air_set_wind_mode_right,
//           R.id.air_set_dual,
    };
    int[] AIR_INVISIBLE_ID = { 
            R.id.air_set_dual,
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
       };
    int[] INVISIBLE_ID_REAR = {
            R.id.air_set_dual_rear,
            R.id.air_set_auto_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_wind_palle_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_wind_down_rear,
            R.id.air_set_wind_up_down_rear,
            R.id.air_set_wind_pall_down_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_back_heat_rear,
    };
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    public DFFengShenDataDecoder(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        air_obj_rear = new AIR();
        air_obj.setVisibleID(VISIBLE_ID);
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        mAirViewPort = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mWarning = new CanWarningWindow(R.layout.warning_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);

        mRadarVedioView.SetRadarDisplay(0, true);
        mRadarOnClick = new  ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        layout_360_ctrl.setVisibility(View.INVISIBLE);
                        layout_360_ctrl = null;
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
        mCanbusData = new CanbusDataDFFS();
        initSetting();
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        byte[] setCarType = new byte[4];
        setCarType[0] = (byte) 0x02;
        setCarType[1] = (byte) 0x24;
        setCarType[2] = (byte) 0x00;
        setCarType[3] = (byte) 0x26;
        
        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_DF_FS_AX7_LOW) {
            setCarType[2] = (byte) 0x03;//低配
        }else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_DF_FS_AX5) {
            setCarType[2] = (byte) 0x04;
        }else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_DF_FS_AX7_HIGH_NO360){
            setCarType[2] = (byte) 0x0B;//中配 不带360
        }else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_DF_FS_AX7_HIGH_360) {
            setCarType[2] = (byte) 0x0A;//高配 带360
        }
        sendCmdToCan(setCarType, setCarType.length);
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if(mCanbusData == null) mCanbusData = new CanbusDataDFFS();
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        if(Util.isPort()) {
            return mMenuItemData_P; 
        }
        return mMenuItemData;
    }
    
    private byte[] airArr = null;
    private byte[] radar_arr = null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch(pData[1]&0xFF){
            case 0x11:
                readBasicInfo(pData, size);
                break;
            case 0x12://安全带，车门
                readDetailInfo(pData, size);
                break;
            case 0x13:
                readCarPC(pData);
                break;
            case 0x21:
                handlePanelInfo(pData, size);
                break;
            case 0x31:
                if (!Util.checkDiff(pData, airArr, pData[0], 2)) {
                    return false;
                }
                readAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x32://发动机转速，瞬时车速
                readSpeedInfo(pData, size);
                break;
            case 0x41:
                if(!Util.checkDiff(pData,radar_arr,pData[0], 2))
                {
                    return false;
                }
                radar_arr=pData;
                readRadarInfo(pData, size);
                break;
            case 0x72://车身警告,弹窗
                readWarnInfo(pData, size);
                break;
            case 0xE8://全景状态信息
                if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_DF_FS_AX7_HIGH_360){
                    read360Info(pData, size);
                }
                break;
            case 0x18://左右方向灯
                readCarLight(pData, size);
                break;
            case 0x61:
                readSettingInfo(pData);
                break;
            case 0xF0:
                updateVersionInfo(mCanbusData,pData, size);
                break;
        }
        
        return false;
    }

    private int prePanel = 0;
    private void handlePanelInfo(byte[] pData, int size){
        if(pData[3] == 0x01) {
            if(prePanel == pData[2])
                return;
            prePanel = pData[2];
            mbSWCLongPress = false;
            mSWCKeyIntervalTime = System.currentTimeMillis();
            mHandler.removeMessages(SWC_LONG_PRESS);
            if (pData[2] == 0x01) {
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            }
        }else if(pData[3] == 0x00){
            handleSWCRelease(mCurrentSWCKeyCode);
            prePanel = 0;
        }
    }

    private int prekeycode = 0x00;
    @Override
    public void handleSWCPress(int keycode) {
        // TODO Auto-generated method stub
        if(keycode == prekeycode) return;//SWC 没有release
        prekeycode = keycode;
    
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x04: 
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                
                break;
            case 0x08:
                if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x09:
                if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING
                || BTinfo2.bt_status==BTinfo2.CALL_STATE_DIALING
                || BTinfo2.bt_status==BTinfo2.CALL_STATE_INCALL) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            default:
                mCurrentSWCKeyCode =0;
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
            return;
        }
        mHandler.removeMessages(SWC_LONG_PRESS);
        if (keycode != 0x00 ) {
            PerformSWCKey(keycode);
        }
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
    }
    
    @Override
    public void handleSWCLongPress() {
        // TODO Auto-generated method stub
        mSWCKeyIntervalTime = System.currentTimeMillis();
        super.handleSWCLongPress();
    }
    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
            int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
            String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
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

    private void readBasicInfo(byte[] pData, int size){
        //Park REV ACC
        mCanbusData.m_REV = Util.getData(pData[2], 2);
        
        if(pData[5] == 0x01){
            handleSWCPress(pData[4] & 0xFF);
        }else if(pData[5] == 0x00){
            handleSWCRelease(mCurrentSWCKeyCode);
            prekeycode = 0x00;
        }
        readAngleInfo(pData[8], pData[9]);
    }
    
    private void readAngleInfo(byte high, byte low) {
        char eps = (char) 0;
        int direction;
        
        int tmpdata = Util.get2byteToInt(high, low);
        
        if(Util.getData(high, 7) ==  0) direction = -1;//right
        else {
            direction = 1;//left
            tmpdata = 65535 - tmpdata;
        }

       eps = (char) (tmpdata / 10);
        if (eps > 54) {
            eps = 54;
        }
        
        if (CanRadarVedioWindow.getInst() != null) {
            Log.e("XYG", "angle direction is "+direction+"  eps is "+(float)eps);
            CanRadarVedioWindow.getInst().UpdateBackCarView(direction, eps);
        }
    }
    
    private int mPreDoor = -1;
    private void readDetailInfo(byte[] pData, int size){
        mCanbusData.mSafetyBelt = Util.getData(pData[4], 1);//协议是Bit2
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
        
        if(mPreDoor == -1){
                mPreDoor = Util.getData(pData[4], 2,7);
        }else{
            if(mPreDoor  == Util.getData(pData[4], 2,7)){
                return;
            }else{
                mPreDoor = Util.getData(pData[4], 2,7);
            }
        }
        //门状态
        mDoorView.mFront = Util.getData(pData[4], 2);
        mDoorView.mRear = Util.getData(pData[4], 3);
        mDoorView.mFrontLeft = Util.getData(pData[4], 7);
        mDoorView.mFrontRight = Util.getData(pData[4], 6);
        mDoorView.mRearLeft = Util.getData(pData[4], 5);
        mDoorView.mRearRight = Util.getData(pData[4], 4);
    
        int nIsHasOneOpen = mDoorView.mRear + mDoorView.mFront
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            mDoorView.RefreshWithoutTimeout();
        }
    }
    
    float old_outdoor_data = 0;
    float step = 0.5f;
    private void readAirInfo(byte[] pData, int size){
        air_obj.airPower(Util.getData(pData[2],6,6));
        air_obj.autoMode(Util.getData(pData[2],3,3));
        air_obj.AC(Util.getData(pData[3],6,6));
        if (Util.getData(pData[3],4,4) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[3],4,4) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.rearDisFog(Util.getData(pData[4],5,5));
        air_obj.frontDisFog(Util.getData(pData[4],4,4)); 
        air_obj.windMode(dealWindMode(pData[6]));
        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[7]);
        if ((pData[8]&0xFF) == 0xFE) {  //温度不行
            air_obj.setLeftTemp("LOW");
        } else if((pData[8]&0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else {
            air_obj.setLeftTemp(pData[8]*0.5f+"℃");
        }
        air_obj.setRightTemp("NONE");
        float outdoorData = Util.get1byteToShort(pData[13]) * step - 40;
        if (outdoorData != old_outdoor_data) {
//            mCanbusData.outdoortemp = getOutsideTemp(pData[13]);
            mCanbusData.outdoortemp = ((pData[13]&0xff)*0.5f - 40)
                    +CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[0]);
            old_outdoor_data = outdoorData;
            return;
        }
       if(CanApp.air_show && 
               ((air_obj.getPowerFlag()>0) || (air_obj.getWind_level()>0))){
           mAirViewPort.mIsRearUpdate = false;
           mAirViewPort.Refresh();
       }else {
           mAirViewPort.HideMsg();
       }
       mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
       NotifyUI(mCanbusData, 1);
    }
    
    private byte[] mPreWarn = null;
    private void readWarnInfo(byte[] pData, int size){
            if(mPreWarn == null){
                mPreWarn = pData;
        }else{
            if(Arrays.equals(mPreWarn, pData)){
                return;
            }else{
                mPreWarn = pData;
            }
        }
        
        mWarning.key_stil = Util.getData(pData[2], 7);
        mWarning.power_off = Util.getData(pData[2], 6);
        mWarning.oil_low = Util.getData(pData[2], 5);
        mWarning.release_hander = Util.getData(pData[2], 4);
        mWarning.high_temp = Util.getData(pData[2], 3);
        mWarning.light_off = Util.getData(pData[2], 2);
        mWarning.add_oil = Util.getData(pData[2], 1);
        mWarning.maintain = Util.getData(pData[2], 0);
        mWarning.over_speed = Util.getData(pData[3], 7);
        mWarning.fixcar = Util.getData(pData[3], 6);
        mWarning.driver_belt=Util.getData(pData[4],7);
        mWarning.passenger_belt=Util.getData(pData[4],6);
    
        int nIsHas = mWarning.key_stil + mWarning.power_off + mWarning.oil_low + mWarning.release_hander + mWarning.high_temp
                + mWarning.light_off + mWarning.add_oil + mWarning.maintain + mWarning.over_speed + mWarning.fixcar
                + mWarning.driver_belt + mWarning.passenger_belt;
        if (nIsHas == 0) {
            mWarning.HideMsg();
        } else {
            mWarning.RefreshWithoutTimeout();
        }
    }
    
    private void read360Info(byte[] pData, int size){
        
        if(pData[5] == 0x01){
                handle360Video(true);
        }
        else if(pData[5] == 0x00){
                handle360Video(false);
        }
    }
    
    private void readCarLight(byte[] pData, int size){
        mCanbusData.mLeftLight = Util.getData(pData[3], 6);
        mCanbusData.mRightLight = Util.getData(pData[3], 7);
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }
    
    private void readSpeedInfo(byte[] pData, int size){
        mCanbusData.mRotationalSpeed = Util.get2byteToInt(pData[4], pData[5]);
        mCanbusData.mInstantSpeed = Util.get2byteToInt(pData[6], pData[7]);
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }
    
    public boolean callBackOnTouch(View v, MotionEvent event) {
        switch (v.getId()) {
        case R.id.air_set_air_off_on:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0100");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0101");
            }
            break;
        case R.id.air_set_ac:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0200");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0201");
            }
            break;
        case R.id.air_set_sync:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0300");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0301");
            }
            break;       
        case R.id.air_set_auto:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0400");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0401");
            }
            break;
        case R.id.air_set_fornt_heat:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0500");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0501");
            }
            break;
        case R.id.air_set_back_heat:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0600");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0601");
            }
            break;
        case R.id.air_set_cycle_btn:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0700");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0701");
            }
            break;
        case R.id.air_set_wind_up:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0800");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0801");
            }
            break;
        case R.id.air_set_wind_palle:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0900");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0901");
            }
            break;
        case R.id.air_set_wind_down:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0A00");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0A01");
            }
            break;            
        case R.id.air_set_fan_add:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0B00");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0B01");
            }
            break;
        case R.id.air_set_fan_dec:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0C00");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0C01");
            }
            break;
        case R.id.air_set_left_t_add:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0D00");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0D01");
            }
            break;
        case R.id.air_set_left_t_dec:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0E00");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0E01");
            }
            break;
        case R.id.air_set_right_t_add:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D0F00");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D0F01");
            }
            break;
        case R.id.air_set_right_t_dec:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D1000");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D1001");
            }
            break;          
        case R.id.air_set_left_heat:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D1100");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D1101");
            }
            break;
        case R.id.air_set_right_heat:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D1200");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D1201");
            }
            break;
        case R.id.air_set_air_off_on_rear:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D1300");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D1301");
            }
            break;          
        case R.id.air_set_wind_mode:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D1500");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D1501");
            }
            break; 
        case R.id.air_set_left_chair_wind:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D1700");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D1701");
            }
            break;
        case R.id.air_set_right_chair_wind:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D1800");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D1801");
            }
            break;
        case R.id.air_set_filter:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D1900");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D1901");
            }
            break;          
        case R.id.air_set_wind_pall_down:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D1B00");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D1B01");
            }
            break;
        case R.id.air_set_wind_up_down:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D1C00");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D1C01");
            }
            break;
        case R.id.air_set_ac_max:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D1E00");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D1E01");
            }
            break;
        case R.id.air_set_left_t_add_rear:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D2000");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D2001");
            }
            break;    
        case R.id.air_set_left_t_dec_rear:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D2100");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D2101");
            }
            break; 
        case R.id.air_set_rear_lock:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D2200");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D2201");
            }
            break;
        case R.id.air_manual:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D2300");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D2301");
            }
            break; 
        case R.id.air_set_wind_mode_right:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D2400");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D2401");
            }
            break;
        case R.id.air_set_dual:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D2900");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D2901");
            }
            break;
            default:
                break;
        }
        return super.callBackOnTouch(v, event);
    }
    
    public void sendStringCmd(String str) {
        byte [] cmdArr=null;
        cmdArr=ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr,cmdArr.length);
        cmdArr=null;
    }
    
    private int dealWindMode(int data) {
        switch (data) {
        case 0x00:
            return 0;
        case 0x03:
            return MyContants.WM_DOWN;//脚
        case 0x05:
            return MyContants.WM_PARALLEL_DOWN;//身+脚
        case 0x06:
            return MyContants.WM_PARALLEL;//身
        case 0x0C:
            return MyContants.WM_UP_DOWN;//前窗+脚
         default:
            break;
        }
        return 0;
    }
    
    int temp_unit = 0;
    private String getOutsideTemp(byte data){
        String tmpString = " ";
        float Temp = 0;
        if (Util.get1byteToShort(data) >= 0x0 &&
                Util.get1byteToShort(data) <= 0xB4) {
            Temp = Util.get1byteToShort(data) * 0.5f - 40f;
        }
        if (temp_unit == 0) {
            tmpString = String.format("%.1f", Temp) + mServiceContext.getString(R.string.Centigrade);
        } else {
            tmpString = String.format("%.1f", ((Temp*1.8f) + 32f)) + mServiceContext.getString(R.string.Fahrenheit);
        }
        return tmpString;
    }
    
    /**=========================================================*/
    public IAir getAirBean() {
        if (air_obj == null) {
            air_obj = new AIR();
        }
        return air_obj;
    }
    public IAir getAirBean_rear(){
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }
    public CanAirWindowDisp getAirWindow() {
        if (mAirViewPort == null) {
            mAirViewPort = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        }
        return mAirViewPort;
    }
    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }
    
    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_info) {
            ((CanActivity) canActivity).switchFragment(DFFSCarInfoFragment.class.getName());
        }else if(imageID == R.drawable.can_air) {
            ((CanActivity) canActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
        }else if(imageID == R.drawable.can_setting) {
            ((CanActivity) canActivity).switchFragment(HW_SettingFragmet.class.getName());
        }
    }
    
    @Override
    public void dealAirSet() {
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext,
                    Fragment_AirSetMondeo.class.getName());
        }
    }

    private void readCarPC(byte[] pData){
        mCanbusData.mTotalTrip = Util.get3byteToInt(pData[4],pData[5],pData[6]);
        mCanbusData.mLeftOil = pData[7]&0xFF;
        mCanbusData.mLeftTrip = Util.get2byteToInt(pData[8],pData[9]);

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    private void readRadarInfo(byte[] pData, int size){
        mRadarVedioView.mRearLeft = getRadarLevelFormDis(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
        mRadarVedioView.mRearMidRight =getRadarLevelFormDis(pData[4]);
        mRadarVedioView.mRearRight =getRadarLevelFormDis(pData[5]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }

    private int getRadarLevelFormDis(int data){
        int result = 8;
        switch(data){
            case 0x01:
                result = 7;
                break;
            case 0x02:
                result = 5;
                break;
            case 0x03:
                result = 3;
                break;
            case 0x04:
                result = 1;
                break;
        }
        return result;
    }

    //设置项
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ISettingItem itemSet1 = new SettingItem();
    ISettingItem itemSet2 = new SettingItem();
    ISettingItem itemSet3 = new SettingItem();
    ISettingItem itemSet4 = new SettingItem();
    ISettingItem itemSet5 = new SettingItem();
    ISettingItem itemSet6 = new SettingItem();
    ISettingItem itemSet7 = new SettingItem();
    ISettingItem itemSet8 = new SettingItem();
    ISettingItem itemSet9 = new SettingItem();
    ISettingItem itemSet10 = new SettingItem();
    ISettingItem itemSet11= new SettingItem();
    ISettingItem itemSet12 = new SettingItem();
    ISettingItem itemSet13 = new SettingItem();
    ISettingItem itemSet14 = new SettingItem();

    String str1[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"046F0100FFFF", "046F0101FFFF"}};
    String str2[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"046F0200FFFF", "046F0201FFFF"}};
    String str3[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"046F0300FFFF", "046F0301FFFF"}};
    String str4[][] =
            {{"15s", "30s","45s","60s"},
                    {"046F0401FFFF", "046F0402FFFF", "046F0403FFFF", "046F0404FFFF"}};
    String str5[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"046F0500FFFF", "046F0501FFFF"}};
    String str6[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"046F0600FFFF", "046F0601FFFF"}};
    String str7[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"046F0700FFFF", "046F0701FFFF"}};
    String str8[][] =
            {{getStr(R.string.hw_bk_set_reset),},
                    {"046F0801FFFF",}};
    String str9[][] =
            {{"1","2","3","4","5","6"},
                    {"046F0901FFFF", "046F0902FFFF",
                            "046F0903FFFF", "046F0904FFFF",
                            "046F0905FFFF", "046F0906FFFF",}};
    String str10[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"046F1000FFFF", "046F1001FFFF"}};
    String str11[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"046F1100FFFF", "046F1101FFFF"}};
    String str12[][] =
            {{getStr(R.string.process)},
                    {"046F1201FFFF"}};
    String str13[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"046F1300FFFF", "046F1301FFFF"}};
    String str14[][] =
            {{getStr(R.string.HDF1_EN), getStr(R.string.HDF1_CN)},
                    {"029A0101", "029A0102"}};

    private void initSetting() {
        itemSet1.setItemTitle(getStr(R.string.HWN_CarSpeedAutoLock));
        itemSet1.setItemDialogStr(str1);
        itemSet2.setItemTitle(getStr(R.string.HWN_AccOffAutoUnlock));
        itemSet2.setItemDialogStr(str2);
        itemSet3.setItemTitle(getStr(R.string.HWN_AccompanyHome));
        itemSet3.setItemDialogStr(str3);
        itemSet4.setItemTitle(getStr(R.string.rs_hm_follow_home_time));
        itemSet4.setItemDialogStr(str4);
        itemSet5.setItemTitle(getStr(R.string.raise_vw_lamp_down));
        itemSet5.setItemDialogStr(str5);
        itemSet6.setItemTitle(getStr(R.string.GMLeaveAutoLock));
        itemSet6.setItemDialogStr(str6);
        itemSet7.setItemTitle(getStr(R.string.voice_control_skylight));
        itemSet7.setItemDialogStr(str7);
        itemSet8.setItemTitle(getStr(R.string.TirePressureReset));
        itemSet8.setItemDialogStr(str8);
        itemSet9.setItemTitle(getStr(R.string.instrument_backlight_brightness));
        itemSet9.setItemDialogStr(str9);
        itemSet10.setItemTitle(getStr(R.string.fast_lower_tempreture));
        itemSet10.setItemDialogStr(str10);
        itemSet11.setItemTitle(getStr(R.string.care_of_baby));
        itemSet11.setItemDialogStr(str11);
        itemSet12.setItemTitle(getStr(R.string.stop_car_mode));
        itemSet12.setItemDialogStr(str12);
        itemSet13.setItemTitle(getStr(R.string.rain_snow_mode));
        itemSet13.setItemDialogStr(str13);
        itemSet14.setItemTitle(getStr(R.string.HDF1_Language));
        itemSet14.setItemDialogStr(str14);

        settingList.clear();
        settingList = addToSettingItem(settingList, itemSet1);
        settingList = addToSettingItem(settingList, itemSet2);
        settingList = addToSettingItem(settingList, itemSet3);
        settingList = addToSettingItem(settingList, itemSet4);
        settingList = addToSettingItem(settingList, itemSet5);
        settingList = addToSettingItem(settingList, itemSet6);
        settingList = addToSettingItem(settingList, itemSet7);
        settingList = addToSettingItem(settingList, itemSet8);
        settingList = addToSettingItem(settingList, itemSet9);
        settingList = addToSettingItem(settingList, itemSet10);
        settingList = addToSettingItem(settingList, itemSet11);
        settingList = addToSettingItem(settingList, itemSet12);
        settingList = addToSettingItem(settingList, itemSet13);
        settingList = addToSettingItem(settingList, itemSet14);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if(iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Language))){
            itemSet14.setItemIndex(which);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.stop_car_mode))){
            itemSet12.setItemIndex(which);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readSettingInfo(byte[] pData){
        itemSet1.setItemIndex(Util.getData(pData[2], 7));//车速自动闭锁
        itemSet2.setItemIndex(Util.getData(pData[2], 6));//熄火自动解锁
        itemSet3.setItemIndex(Util.getData(pData[2], 5));//伴我回家开关
        itemSet4.setItemIndex(Util.getData(pData[2], 0, 3)-1);//伴我回家时间
        itemSet5.setItemIndex(Util.getData(pData[3], 7));//陡坡降缓启动
        itemSet6.setItemIndex(Util.getData(pData[2], 4));//离车后自动落锁
        itemSet7.setItemIndex(Util.getData(pData[3], 6));//语音控制天窗
//        itemSet8.setItemIndex(Util.getData(pData[3], 5));//胎压重置
        itemSet9.setItemIndex(Util.getData(pData[3], 0, 3) - 1);//仪表背光亮度
        itemSet10.setItemIndex(Util.getData(pData[4], 7));//快速降温
        itemSet11.setItemIndex(Util.getData(pData[4], 6));//呵护宝宝
        itemSet13.setItemIndex(Util.getData(pData[4], 5));//雨雪模式

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub


            switch (v.getId()) {
                case R.id.camera_change: {
                    byte[] data = new byte[4];
                    data[0] = (byte) 0x02;
                    data[1] = (byte) 0xFD;
                    data[2] = (byte) 0x01;
                    data[3] = (byte) 0xFF;
                    sendCmdToCan(data, data.length);
                }
                break;
                case R.id.crtl_360_front:
                    break;
                case R.id.crtl_360_rear:
                    break;
                case R.id.crtl_360_left:
                    break;
                case R.id.crtl_360_right:
                    break;
                case R.id.crtl_360_left_right:
                    break;
                case R.id.crtl_360_vision_set:
                    break;
                case R.id.camera_close:

                    handle360Video(false);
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
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DIALOG_SHOW = 1;
    private static final int DISMISS_ICON = 2;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DIALOG_SHOW:

                break;
            case DISMISS_ICON:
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
}
