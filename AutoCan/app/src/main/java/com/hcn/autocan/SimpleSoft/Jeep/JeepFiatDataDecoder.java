package com.hcn.autocan.SimpleSoft.Jeep;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Message;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.common.OpandoraKeyIndex;
import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.raise.Mazda.Mazda_CanbusData;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;
import android.text.format.DateFormat;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * Created by xieyuguang
 * Date: 2019/12/5
 * Description:
 * 欣朴软件-JEEP&克莱斯勒&菲亚特系列(CH-SS-03A&05&06&07&FT-SS-03&05)_通用型串口通讯协议_V1.25.003
 * RP5-FT-002/RP5-FT-003
 */
public class JeepFiatDataDecoder extends CanDataBaseDecorder {

    //
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_wind_up,
            R.id.air_set_max_front,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_ac_max,
//          R.id.air_set_wind_up,
			R.id.air_set_steer,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
//          R.id.air_set_rear,
            R.id.air_set_air_lock_rear,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
    };

    int[][] MenuCdEq = {
            { R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_eq, R.string.main_caneq },
            { R.drawable.can_info, R.string.main_carinfo },
            { R.drawable.can_air, R.string.main_carAir },
            { R.drawable.can_cd, R.string.main_carcd },
    };

    int[][] MenuOil={
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_info, R.string.main_carinfo },
    };

    int[][] Menu={
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_air, R.string.main_carAir },
            { R.drawable.can_info, R.string.main_carinfo },
    };

    int[][] MenuNoAir={
            { R.drawable.can_setting, R.string.main_canset },
    };

    Mazda_CanbusData mCanbusData;

    private UIEQDataInfo mEqDataInfo = null;

    public JeepFiatDataDecoder(Context mContext) {
        super(mContext);
        //
        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        //
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_16Cherokee
        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_15FiatDoblo){
            mRadarVedioView.SetRadarDisplay(2, false);
        }else {
            mRadarVedioView.SetRadarDisplay(0, true);
        }
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            //
            @Override
            public void OnTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    return;
                }
                byte[] data = new byte[7];
                data[0] = (byte) 0x85;
                data[1] = 0x05;
                data[2] = Util.HiByte((char) (event.getX()));
                data[3] = Util.LoByte((char) (event.getX()));
                data[4] = Util.HiByte((char) (event.getY() * 1.27));
                data[5] = Util.LoByte((char) (event.getY() * 1.27));
                data[6] = 0x00;
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendCmdToCan(data, data.length);
                }
            }
        });
        //
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        //
        if(mCanbusData == null){
            mCanbusData = new Mazda_CanbusData();
        }

        initSettings();
        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxCurrVol = 38;
            mEqDataInfo.m_bMaxBalance = 19;
            mEqDataInfo.m_bMaxTre = 0x13;
            mEqDataInfo.m_bMinTre = 1;
            mEqDataInfo.m_bMaxBass = 0x13;
            mEqDataInfo.m_bMinBass = 1;
            mEqDataInfo.m_bMaxMid = 0x13;
            mEqDataInfo.m_bMinMid = 1;

            mEqDataInfo.m_bHaveBoom=false;
            mEqDataInfo.m_bHaveMute = false;
            mEqDataInfo.m_bHaveOnOffTemp= true;
            mEqDataInfo.m_bHaveReset=true;
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.m_bHaveSurroundSound = true;

            mEqDataInfo.title_sourround=getStr(R.string.bnr_nissan_hr);
            mEqDataInfo.title_onOffTemp=getStr(R.string.bnr_jp_eq_switch);//功放开关

            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }
    }

    @Override
    public void RequestData() {

    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null){
            mCanbusData = new Mazda_CanbusData();
        }
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_16Cherokee
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_17Compass
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_14GrandCherokee){
            return MenuCdEq;
        }
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_16FiatAegea
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_15FiatDoblo){
            return MenuOil;
        }
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_16Renegade){
            return MenuNoAir;
        }
        return Menu;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if(canActivity == null){
            return ;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }
        if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
        if(imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
        if(imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class.getName());
        }
        if(imageID == R.drawable.can_cd) {
            canActivity.switchFragment(SimpleSoftJeepCDFragment.class.getName());
        }
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[0]&0xFF){
            case 0x07://车辆行驶油耗信息
                readCarInfo(pData);
                break;
            case 0x14://背光调节
                break;
            case 0x17://功放状态
                readEQInfo(pData);
                break;
            case 0x27:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_14GrandCherokee){
                    return false;
                }
                readOutdoorsTempreture(pData);
                break;
            case 0x20:
                readSwcButton(pData);
                break;
            case 0x21:
                readAirInfo(pData);
                break;
            case 0x22:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_16Renegade
                     || CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_16FiatAegea
                     || CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_17Compass
                     || CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_18Renegade) {
                    readRearRadar(pData);
                }
                break;
            case 0x23:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_16Renegade
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_17Compass) {
                    readFrontRadar(pData);
                }
                break;
            case 0x24:
                readDoorInfo(pData);
                break;
            case 0x26://车身时间信息，做主机发给Can盒的0xC7
                break;
            case 0x29:
                readAngleInfo(pData);
                break;
            case 0x30:
                readVersionInfo(pData, size);
                break;
            case 0x40://中控设置
                readSettingInfo(pData);
                break;
            case 0x42://CD状态
            case 0x43://CD播放时间
            case 0x44://CD播放曲目信息
                readCDInfo(pData);
                break;
            case 0x50:
                //雷达警报声，主机不用处理
                break;
            case 0x28://车速转速
                break;
        }
        return false;
    }

    private int prekeycode = 0x00;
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
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x14://screen off
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x16://ENTER
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x1B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x31:
            case 0x35:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x32:
            case 0x33:
            case 0x34:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x36:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x37:
                dealAirSet();
                break;
            case 0x38:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x39:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x3A:
                mCurrentSWCKeyCode = K_MUSIC;
                break;
            case 0x3B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x3C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x3D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x3E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
                break;
            case 0x3F:
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x40:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x45:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x46:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x47:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x48:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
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
        if (mCurrentSWCKeyCode == 0
                || this.press_type != release_type) {
            return;
        }

        if (!mbSWCLongPress) {
            if (mCurrentSWCKeyCode == K_POWER) {
                PerformSWCKey(K_MUTE);
            } else {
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

    @Override
    public void handleSWCLongPress() {
        // TODO Auto-generated method stub
        mSWCKeyIntervalTime = System.currentTimeMillis();
        super.handleSWCLongPress();
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
            int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
            String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        //第一行媒体文本
        byte[] ID3data = new byte[34];
        ID3data[0] = (byte) 0x70;
        ID3data[1] = (byte) 0x20;//length
        ID3data[2] = 0x10;//Unicode
        if (MediaInfo.MediaInfo_mTitle.length() > 0) {
            try {
                int len = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8").length;
                byte[] TitleArray = new byte[len];
                if (TitleArray != null) {
                    TitleArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8");
                    if (TitleArray.length > 30) {
                        System.arraycopy(TitleArray, 0, ID3data, 3, 30);
                    } else {
                        System.arraycopy(TitleArray, 0, ID3data, 3,TitleArray.length);
                    }
                }
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            for (int j = 2; j < ID3data.length; j++) {
                ID3data[j] = 0x00;
            }
        }
        if (mCurMode == AppMode.MUSIC){
            sendCmdToCan(ID3data, ID3data.length);
        }
    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        if(type == 0x05){
            String bt_phone_name=	 BTinfo.mPhoneName  ;
            if(BTinfo.mPhoneName ==null) {
                bt_phone_name="";
            }
            if(bt_phone_name!=null) {
                if(bt_phone_name.length()>14) {
                    bt_phone_name=bt_phone_name.substring(0, 13)+"...";
                }
            }
            int length_title=0;
            try {
                if(bt_phone_name.length()>0) {
                    length_title= bt_phone_name.getBytes("ISO-8859-1").length;
                    byte []  title_arr=new byte[length_title+4];
                    for(int index=0;index<title_arr.length;index++)
                    {
                        title_arr[index]=(byte) 0x00;
                    }
                    title_arr[0] = (byte) 0x70;
                    title_arr[1] =(byte) (length_title+1);
                    title_arr[2]=0x01;
                    sendSrcCmdByCharSet(title_arr,bt_phone_name,3,"ISO-8859-1");
                }
            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

        }
    }

    @Override
    public synchronized void  sendSrcCmdByCharSet(byte [] srcCmd,String cmd,int offset,String charSet) {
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
            if(tem.length>srcCmd.length -offset) {
                temp = srcCmd.length - offset;
            } else {
                temp=tem.length;
            }

            for(i=0;i<temp;i++)
            {
                srcCmd[i+offset]= tem[i];

            }
            sendCmdToCan(srcCmd, srcCmd.length);
        } catch (Exception e) {
            // TODO: handle exception
        }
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

    }

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        Calendar mCalendar = Calendar.getInstance();
            byte[] data = new byte[8];
			for (int index = 0; index < data.length; index++) {
            	data[index] = 0x00;
        	}
            data[0] = (byte) 0xC7;
            data[1] = 0x06;
            data[2] = (byte) (mCalendar.get(Calendar.YEAR) - 2000);
            data[3] = (byte) (mCalendar.get(Calendar.MONTH) + 1);
            data[4] = (byte) mCalendar.get(Calendar.DATE);
            //String strTimeFormat =  android.provider.Settings.System.getString(
            //        mServiceContext.getContentResolver(),
            //        android.provider.Settings.System.TIME_12_24);
            //if(strTimeFormat == null || strTimeFormat.equals("24")) {
			if(DateFormat.is24HourFormat(mServiceContext)){
                data[5] = (byte) (mCalendar.get(Calendar.HOUR_OF_DAY)&0x7F);
            }else {
                data[5] = (byte) (0x80 + mCalendar.get(Calendar.HOUR));
            }
            data[6] = (byte) mCalendar.get(Calendar.MINUTE);
            data[7] = (byte) mCalendar.get(Calendar.SECOND);
            sendCmdToCan(data, data.length);
    }

    //
    private void readOutdoorsTempreture(byte[] pData){
        if(pData[3] == 0x00) {
            mCanbusData.outdoortemp = String.format("%.1f", (-39 + (pData[2]&0xFF - 1)*0.5f)) +"℃";
        }else{
            mCanbusData.outdoortemp = (pData[2]&0xFF - 40) + "℉";
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, 0);
    }

    private void readSwcButton(byte[] pData){
        //方控
        release_type=1;
        if(pData[2] == 0x17){
            goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_VOL_ADD);
        }else if(pData[2] == 0x18){
            goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_VOL_DEC);
        }else if(pData[2] == 0x19){
            goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SMART_CCW);
        }else if(pData[2] == 0x1A){
            goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SMART_CW);
        }else if ((pData[2] & 0xff) == 0x41) {
            goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_VOL_DEC);
        } else if ((pData[2] & 0xff) == 0x42) {
            goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_VOL_ADD);
        } else if ((pData[2] & 0xff) == 0x43) {
            goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SEEK_UP);
        } else if ((pData[2] & 0xff) == 0x44) {
            goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SEEK_DOWN);
        }else{
            if ((pData[3] & 0xff) == 1) {
                press_type = 1;
                handleSWCPress(pData[2]&0xFF);
            }else if( (pData[3] & 0xff) == 2){
                handleSWCContinuePress();
            }
            else  {
                handleSWCRelease(mCurrentSWCKeyCode);
            }
        }
    }

    //空调相关
    @Override
    public IAir getAirBean() {
        if (air_obj == null) {
            air_obj = new AIR();
        }
        return air_obj;
    }

    @Override
    public CanAirWindowDisp getAirWindow() {
        if (mAirView == null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        }
        return mAirView;
    }

    private void readAirInfo(byte[] pData){
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2],6));
        if (Util.getData(pData[2], 5) == 0) {
            air_obj.cycleMode(2);//out
        } else if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);//in
        }
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.dual(Util.getData(pData[2], 2));

        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));
        if(Util.getData(pData[3], 0, 3) == 0x0F){
            air_obj.setAutoLevel(3);
        }else{
            air_obj.setAutoLevel(0);
        }
        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));

        if(Util.getData(pData[6], 0) == 0){
            if(pData[4] == 0x00){
                air_obj.setLeftTemp("LOW");
            }else if((pData[4]&0xFF) == 0xFF){
                air_obj.setLeftTemp("HIGH");
            }else{
                air_obj.setLeftTemp(String.format("%.1f",(0.5f*(pData[4]&0xFF))) + "℃");
            }
            if(pData[5] == 0x00){
                air_obj.setRightTemp("LOW");
            }else if((pData[5]&0xFF) == 0xFF){
                air_obj.setRightTemp("HIGH");
            }else{
                air_obj.setRightTemp(String.format("%.1f",(0.5f*(pData[5]&0xFF))) + "℃");
            }
        }else{
            if(pData[4] == 0x00){
                air_obj.setLeftTemp("LOW");
            }else if((pData[4]&0xFF) == 0xFF){
                air_obj.setLeftTemp("HIGH");
            }else{
                air_obj.setLeftTemp((pData[4]&0xFF) + "℉");
            }
            if(pData[5] == 0x00){
                air_obj.setRightTemp("LOW");
            }else if((pData[5]&0xFF) == 0xFF){
                air_obj.setRightTemp("HIGH");
            }else{
                air_obj.setRightTemp((pData[5]&0xFF) + "℉");
            }
        }
        air_obj.frontDisFog(Util.getData(pData[6],7));
        air_obj.rearDisFog(Util.getData(pData[6],6));
        if(Util.getData(pData[6],3) == 1){
            air_obj.ACMax(2);
        }else{
            air_obj.ACMax(0);
        }
        air_obj.leftChairHeat(Util.getData(pData[7], 4, 6));
        air_obj.rightChairHeat(Util.getData(pData[7],0,2));
        air_obj.setHeatSteer(Util.getData(pData[9], 7));
        air_obj.leftChairWind(Util.getData(pData[9],4, 6));
        air_obj.rightChairWind(Util.getData(pData[9],0, 2));

        if (CanApp.air_show) {
            mAirView.Refresh();
        }

        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);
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

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
            byte[] data = new byte[4];
            data[0] = (byte) 0x82;
            data[1] = 0x02;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                data[2] = 0x01;
                data[3] = 0x10;
                break;
            case R.id.air_set_ac:
                data[2] = 0x01;
                data[3] = 0x01;
                break;
            case R.id.air_set_ac_max:
                data[2] = 0x01;
                data[3] = 0x0F;
                break;
            case R.id.air_set_max_front:

                break;
            case R.id.air_set_auto:
                data[2] = 0x01;
                data[3] = 0x02;
                break;
            case R.id.air_set_dual:
                data[2] = 0x01;
                data[3] = 0x0D;
                break;
		    case R.id.air_set_steer:
                data[2] = 0x01;
                data[3] = 0x18;
			    break;
            case R.id.air_set_fornt_heat:
                data[2] = 0x01;
                data[3] = 0x0C;
                break;
            case R.id.air_set_back_heat:
                data[2] = 0x01;
                data[3] = 0x0E;
                break;
            case R.id.air_set_left_heat:
                data[2] = 0x01;
                data[3] = 0x11;
                break;
            case R.id.air_set_right_heat:
                data[2] = 0x01;
                data[3] = 0x12;
                break;
            case R.id.air_set_left_chair_wind:
                data[2] = 0x01;
                data[3] = 0x16;
                break;
            case R.id.air_set_right_chair_wind:
                data[2] = 0x01;
                data[3] = 0x17;
                break;
            case R.id.air_set_cycle_btn:
                data[2] = 0x01;
                data[3] = 0x03;
                break;
            case R.id.air_set_fan_add:
                data[2] = 0x01;
                data[3] = 0x06;
                break;
            case R.id.air_set_fan_dec:
                data[2] = 0x01;
                data[3] = 0x07;
                break;
            case R.id.air_set_left_t_add:
                data[2] = 0x01;
                data[3] = 0x04;
                break;
            case R.id.air_set_left_t_dec:
                data[2] = 0x01;
                data[3] = 0x05;
                break;
            case R.id.air_set_right_t_add:
                data[2] = 0x01;
                data[3] = 0x14;
                break;
            case R.id.air_set_right_t_dec:
                data[2] = 0x01;
                data[3] = 0x15;
                break;
            case R.id.air_set_wind_down:
                data[2] = 0x01;
                data[3] = 0x0A;
                break;
            case R.id.air_set_wind_palle:
                data[2] = 0x01;
                data[3] = 0x08;
                break;
             case R.id.air_set_wind_pall_down:
                 data[2] = 0x01;
                 data[3] = 0x09;
                break;
            case R.id.air_set_wind_up:

                break;
            case R.id.air_set_wind_up_down:
                data[2] = 0x01;
                data[3] = 0x0B;
                break;
            case R.id.air_set_left_t_add_rear:

                break;
            case R.id.air_set_left_t_dec_rear:

                break;
            case R.id.air_set_fan_dec_rear:

                break;
            case R.id.air_set_fan_add_rear:

                break;
            case R.id.air_set_air_off_on_rear:

                break;
            case R.id.air_set_air_lock_rear:

                break;
        }
        //仅按下发送。没有释放
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            sendCmdToCan(data, data.length);
        }
        return super.callBackOnTouch(v, event);
    }

    private void readRearRadar(byte[] pData){
        mRadarVedioView.mRearLeft = getRadarLevel(pData[2],2);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],1);
        mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 1);
        mRadarVedioView.mRearRight = getRadarLevel(pData[5], 2);
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }

    private void readFrontRadar(byte[] pData){
        mRadarVedioView.mFrontLeft = getRadarLevel(pData[2],2);
        mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3],3);
        mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 3);
        mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 2);
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }

    // 1: 紅2 黃3 。藍2。
    // 2: 紅2 黃3 。藍1。
    // 3 :紅2 黃3 。
    // 4: 紅2 黃2 。
    // 5: 紅2 黃1 。
    // 6: 紅2
    // 7: 紅1
    // 8: 無
    //处理1-6,其他值都返回8不显示

    /**
     *
     * @param data 雷达数值
     * @param type 类型1-后雷达中间，2-前后雷达两侧，3-前雷达两侧
     * @return
     */
    private int getRadarLevel(int data, int type){
        int result = 8;
        if(type == 1){
            switch(data){
                case 1:
                    result = 7;
                    break;
                case 2:
                    result = 6;
                    break;
                case 3:
                    result = 5;
                    break;
                case 4:
                    result = 4;
                    break;
                case 5:
                    result = 3;
                    break;
                case 6:
                    result = 1;
                    break;
            }
        }else if(type == 2){
            if(data == 1){
                result = 7;
            }else if(data ==2){
                result = 1;
            }
        }else if(type == 3){
            switch(data){
                case 1:
                    result = 7;
                    break;
                case 2:
                    result = 5;
                    break;
                case 3:
                    result = 3;
                    break;
                case 4:
                    result = 1;
                    break;
            }
        }
        return result;
    }

    private void readDoorInfo(byte[] pData){
        mDoorView.mFront = Util.getData(pData[2], 2);
        mDoorView.mRear = Util.getData(pData[2], 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7);

        int nIsHasOneOpen =
				mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        }else{
            if(Util.getData(pData[2],0) == 1) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
    }

    private void readAngleInfo(byte[] pData){
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(pData[3], pData[2]);
        if (Util.getData(pData[3], 7) == 0) {//正数右转
            direction = -1;
        } else {//负数左转
            direction = 1;
            eps = (65536 - eps);
        }
        //16自由光，18大指挥官，16自由侠，17指南：-4600~+4600
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_16Cherokee
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_16Renegade
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_17Compass) {
            eps = eps / 85;
        }
        // 14大切诺基，18牧马人：-1200~+1200
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_14GrandCherokee) {
            eps = eps / 22;
        }

        if(eps > 54) {//防止错误数据过大
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    private void readVersionInfo(byte[] pData, int size){
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {
            isoString = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

    //中控设置
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingList_two=new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingList_three=new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingList_four=new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingList_five=new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingList_type=new ArrayList<ISettingItem>();

    IMenuItem menuSetting_one =new MenuItem();
    IMenuItem menuSetting_two =new MenuItem();
    IMenuItem menuSetting_three =new MenuItem();
    IMenuItem menuSetting_four =new MenuItem();
    IMenuItem menuSetting_five =new MenuItem();
    IMenuItem menuSetting_type =new MenuItem();

    //设置一：显示
    ISettingItem itemLanguage = new SettingItem();
    String[][] strLanguage = {
            { getStr(R.string.English)+"(US)", getStr(R.string.French),
                    getStr(R.string.German),getStr(R.string.Spanish),
                    getStr(R.string.Italian),getStr(R.string.Dutch),
                    getStr(R.string.Polish),"(PT)",
                    getStr(R.string.Turkish),getStr(R.string.Chinese),
                    getStr(R.string.English)+"(UK)","(BR)",
                    getStr(R.string.Russian),},
            {"C6020001","C6020002",
             "C6020003","C6020004",
             "C6020005","C6020006",
             "C6020007","C6020008",
             "C6020009","C602000A",
             "C602000B","C602000C",
             "C602000D",}
    };

    ISettingItem itemUnit = new SettingItem();
    String[][] strUnit={
            {getStr(R.string.Doblo_American_system),getStr(R.string.Doblo_Metric_system)},
            {"C6020100", "C6020101"}
    };
    ISettingItem itemDistance = new SettingItem();
    String[][] strDistance={
            {"km", "mi"},
            {"C6020300", "C6020301"}
    };
    ISettingItem itemTempreture = new SettingItem();
    String[][] strTempreture={
            {getStr(R.string.bnr_jp_c), getStr(R.string.bnr_jp_f)},
            {"C6020400", "C6020401"}
    };

    ISettingItem itemFuelConsumption = new SettingItem();
    String[][] strFuelConsumption={
            {"L/100KM", "KM/L", "MPG(US)", "MPG(UK)"},
            {"C6020500","C6020501","C6020502","C6020503"}
    };

    ISettingItem itemTripB = new SettingItem();
    String[][] strTripB={
            {"OFF", "ON"},
            {"C6020600", "C6020601"}
    };

    ISettingItem itemPressure = new SettingItem();
    String[][] strPressure={
            {"psi", "kPa", "bar"},
            {"C6020700", "C6020701", "C6020702"}
    };

    ISettingItem itemSpeed = new SettingItem();
    String[][]strSpeed ={
            {"km/h", "MPH"},
            {"C6020800", "C6020801"}
    };

    ISettingItem itemResetTripA = new SettingItem();
    String[][] strResetTripA={
            {getStr(R.string.bnr_gz_tpms_reset)},
            {"C6020A01"}
    };
    ISettingItem itemResetTripB = new SettingItem();
    String[][] strResetTripB={
            {getStr(R.string.bnr_gz_tpms_reset)},
            {"C6020B01"}
    };

    ISettingItem itemHeadlightOffDelay = new SettingItem();
    String[][] strHeadlightOffDelay={
            {"0s", "30s", "60s", "90s"},
            {"C6022000", "C602201E", "C602203C", "C602205A"}
    };

    ISettingItem itemIlluminationOnApproach = new SettingItem();
    String[][] strIlluminationOnApproach={
            {"0s", "30s", "60s", "90s"},
            {"C6022100", "C602211E", "C602213C", "C602215A"}
    };

    ISettingItem itemFlashLightsWithLock = new SettingItem();
    String[][] strFlashLightsWithLock={
            {"OFF", "ON"},
            {"C6022300", "C6022301"}
    };

    ISettingItem itemDayTimeRunningLights = new SettingItem();
    String[][] strDayTimeRunningLights = {
            {"OFF", "ON"},
            {"C6022400", "C6022401"}
    };

    ISettingItem itemCorneringLights = new SettingItem();
    String[][] strCorneringLights={
            {"OFF", "ON"},
            {"C6022500", "C6022501"}
    };

    ISettingItem itemHeadlightsWithWipers = new SettingItem();
    String[][] strHeadlightsWithWipers={
            {"OFF", "ON"},
            {"C6022600", "C6022601"}
    };

    ISettingItem itemMirrorDimmer = new SettingItem();
    String[][] strMirrorDimmer={
            {"OFF", "ON"},
            {"C6022700", "C6022701"}
    };

    ISettingItem itemAutoDimHighBeams = new SettingItem();
    String[][] strAutoDimHighBeams={
            {"OFF", "ON"},
            {"C6022800", "C6022801"}
    };

    ISettingItem itemHeadlightSensitivity = new SettingItem();
    String[][] strHeadlightSensitivity={
            {"1", "2","3"},
            {"C6022901", "C6022902", "C6022903"}
    };

    ISettingItem itemGreetingLights = new SettingItem();
    String[][] strGreetingLights={
            {"OFF", "ON"},
            {"C6022A00", "C6022A01"}
    };

    ISettingItem itemInteriorAmbientLighting = new SettingItem();
    String[][] strInteriorAmbientLighting={
            {"0", "1", "2","3","4","5","6"},
            {"C6022B00", "C6022B01", "C6022B02", "C6022B03",
                    "C6022B04","C6022B05","C6022B06",}
    };

    ISettingItem itemHighbeam = new SettingItem();
    String[][] strHighbeam={
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6022C00", "C6022C01"}
    };

    ISettingItem item_0x2D = new SettingItem();
    String[][] str_0x2D={
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6022D00", "C6022D01"}
    };

    ISettingItem itemAutoDoorLocks = new SettingItem();
    String[][] strAutoDoorLocks={
            {"OFF", "ON"},
            {"C6023000", "C6023001"}
    };
    ISettingItem itemAutoUnlockOnExit = new SettingItem();
    String[][] strAutoUnlockOnExit={
            {"OFF", "ON"},
            {"C6023100", "C6023101"}
    };
    ISettingItem itemFlashLightWithLock = new SettingItem();
    String[][] strFlashLightWithLock={
            {"OFF", "ON"},
            {"C6023200", "C6023201"}
    };

    ISettingItem item1stPressKeyFobUnlock = new SettingItem();
    String[][] str1stPressKeyFobUnlock={
            {getStr(R.string.all_door), getStr(R.string.only_driving_door)},
            {"C6023400", "C6023401"}
    };

    ISettingItem itemAutoClose = new SettingItem();
    String[][] strAutoClose = {
            {"OFF", "ON"},
            {"C6023500", "C6023501"}
    };
    ISettingItem itemPassiveEntry = new SettingItem();
    String[][] strPassiveEntry={
            {"OFF", "ON"},
            {"C6023600", "C6023601"}
    };
    ISettingItem itemSoundHornLock = new SettingItem();
    String[][] strSoundHornLock = {
            {"OFF", "1st Press", "2nd Press"},
            {"C6023700", "C6023701", "C6023702"}
    };
    ISettingItem itemIntelligentKey = new SettingItem();
    String[][] strIntelligentKey={
            {"OFF", "ON"},
            {"C6023800", "C6023801"}
    };
    ISettingItem itemElectricRearDoorAlert = new SettingItem();
    String[][] strEletricRearDoorAlert={
            {"OFF", "ON"},
            {"C6023900", "C6023901"}
    };
    ISettingItem itemPowerLifegateAlert = new SettingItem();
    String[][] strPowerLifegateAlert={
            {"OFF", "ON"},
            {"C6023A00", "C6023A01"}
    };
    ISettingItem itemHornRemoteStart = new SettingItem();
    String[][] strHornRemoteStart={
            {"OFF", "ON"},
            {"C6023B00", "C6023B01"}
    };

    ISettingItem itemRemoteDoorUnlock = new SettingItem();
    String[][] strRemoteDoorUnlock={
            {getStr(R.string.all_door), getStr(R.string.only_driving_door)},
            {"C6023C00", "C6023C01"}
    };

    ISettingItem itemEngineOffOptionHeadlightOffDelay = new SettingItem();
    String[][] strEngineOffOptionHeadlightOffDelay={
            {"0s", "30s", "60s", "90s"},
            {"C6024000", "C602401E", "C602403C", "C602405A"}
    };

    ISettingItem itemEngineOffDelay = new SettingItem();
    String[][] strEngineOffDelay={
            {"0s", "45s", "5min", "10min"},
            {"C6024100", "C6024103", "C6024114", "C6024128"}
    };
    ISettingItem itemSeatConvenient = new SettingItem();
    String[][] strSeatConvenient={
            {"OFF", "ON"},
            {"C6024200", "C6024201"}
    };

    ISettingItem item_0x43 = new SettingItem();
    String[][] str_0x43 = {
            {"Acc Off + Door Open", "Acc Off"},
            {"C6024300", "C6024301"}
    };

    ISettingItem item_0x44 = new SettingItem();
    String[][] str_0x44 = {
            {getStr(R.string.ON), getStr(R.string.OFF)},
            {"C6024400", "C6024401"}
    };

    ISettingItem item_0x60 = new SettingItem();
    String[][] str_0x60 = {
            {getStr(R.string.str_xp_latching), getStr(R.string.str_xp_momentary)},
            {"C6026000", "C6026001"}
    };

    ISettingItem item_0x61 = new SettingItem();
    String[][] str_0x61 = {
            {getStr(R.string.str_xp_battery), getStr(R.string.str_xp_Ignition)},
            {"C6026100", "C6026101"}
    };

    ISettingItem item_0x62 = new SettingItem();
    String[][] str_0x62 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6026200", "C6026201"}
    };

    ISettingItem item_0x63 = new SettingItem();
    String[][] str_0x63 = {
            {getStr(R.string.str_xp_latching), getStr(R.string.str_xp_momentary)},
            {"C6026300", "C6026301"}
    };

    ISettingItem item_0x64 = new SettingItem();
    String[][] str_0x64 = {
            {getStr(R.string.str_xp_battery), getStr(R.string.str_xp_Ignition)},
            {"C6026400", "C6026401"}
    };

    ISettingItem item_0x65 = new SettingItem();
    String[][] str_0x65 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6026500", "C6026501"}
    };

    ISettingItem item_0x66 = new SettingItem();
    String[][] str_0x66 = {
            {getStr(R.string.str_xp_latching), getStr(R.string.str_xp_momentary)},
            {"C6026600", "C6026601"}
    };

    ISettingItem item_0x67 = new SettingItem();
    String[][] str_0x67 = {
            {getStr(R.string.str_xp_battery), getStr(R.string.str_xp_Ignition)},
            {"C6026700", "C6026701"}
    };

    ISettingItem item_0x68 = new SettingItem();
    String[][] str_0x68 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6026800", "C6026801"}
    };

    ISettingItem item_0x69 = new SettingItem();
    String[][] str_0x69 = {
            {getStr(R.string.str_xp_latching), getStr(R.string.str_xp_momentary)},
            {"C6026900", "C6026901"}
    };

    ISettingItem item_0x6A = new SettingItem();
    String[][] str_0x6A = {
            {getStr(R.string.str_xp_battery), getStr(R.string.str_xp_Ignition)},
            {"C6026A00", "C6026A01"}
    };

    ISettingItem item_0x6B = new SettingItem();
    String[][] str_0x6B = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6026B00", "C6026B01"}
    };

    ISettingItem item_0x72 = new SettingItem();
    String[][] str_0x72 = {
            {getStr(R.string.ON), getStr(R.string.OFF)},
            {"C6027200", "C6027201"}
    };

    ISettingItem item_0x73 = new SettingItem();
    String[][] str_0x73 = {
            {getStr(R.string.ON), getStr(R.string.OFF)},
            {"C6027300", "C6027301"}
    };

    ISettingItem item_0x74 = new SettingItem();
    String[][] str_0x74 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6027400", "C6027401"}
    };

    ISettingItem item_0x75 = new SettingItem();
    String[][] str_0x75 = {
            {getStr(R.string.ON), getStr(R.string.OFF)},
            {"C6027500", "C6027501"}
    };

    ISettingItem item_0x76 = new SettingItem();
    String[][] str_0x76 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6027600", "C6027601"}
    };

    ISettingItem item_0x77 = new SettingItem();
    String[][] str_0x77 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6027700", "C6027701"}
    };

    ISettingItem item_0x78 = new SettingItem();
    String[][] str_0x78 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6027800", "C6027801"}
    };

    ISettingItem item_0x79 = new SettingItem();
    String[][] str_0x79 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6027900", "C6027901"}
    };

    ISettingItem item_0x82= new SettingItem();
    String[][] str_0x82 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6028200", "C6028201"}
    };

    ISettingItem item_0x83= new SettingItem();
    String[][] str_0x83 = {
            {getStr(R.string.mp_batterycharge), getStr(R.string.str_battery_charge)},
            {"C6028300", "C6028301"}
    };

    ISettingItem itemAutoOnComfort = new SettingItem();
    String[][] strAutoOnComfort={
            {"OFF", getStr(R.string.JeepRemote), getStr(R.string.JeepAllStart)},
            {"C6029000", "C6029001", "C6029002"}
    };

    ISettingItem item_0x9A= new SettingItem();
    String[][] str_0x9A = {
            {getStr(R.string.OFF), getStr(R.string.warning_auto_brake)},
            {"C6029A00", "C6029A03"}
    };

    ISettingItem item_0x9B= new SettingItem();
    String[][] str_0x9B = {
            {getStr(R.string.only_vibration), getStr(R.string.str_steering_correction), getStr(R.string.str_vibration_steering_correction)},
            {"C6029B00", "C6029B01", "C6029B02"}
    };

    ISettingItem item_0x9C = new SettingItem();
    String[][] str_0x9C = {
            {getStr(R.string.Low), getStr(R.string.Middle),getStr(R.string.High)},
            {"C6029C00", "C6029C01", "C6029C02"}
    };

    ISettingItem item_0x9D= new SettingItem();
    String[][] str_0x9D = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6029D00", "C6029D01"}
    };

    ISettingItem itemLaneDepartAlert = new SettingItem();
    String[][] strLaneDepartAlert={
            {getStr(R.string.hw_gm_close), getStr(R.string.JeepSoundOnly), getStr(R.string.JeepSoundDisplay)},
            {"C6029E00", "C6029E01", "C6029E02"}
    };

    ISettingItem itemLaneDepartAlertVolume = new SettingItem();
    String[][] strLaneDepartAlertVolume={
            {getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
            {"C6029F00", "C6029F01", "C6029F02"}
    };

    ISettingItem itemParkSenseRadarPark = new SettingItem();
    String[][] strParkSenseRadarPark={
            {getStr(R.string.JeepSoundOnly), getStr(R.string.JeepSoundDisplay)},
            {"C602A000", "C602A001"}
    };

    ISettingItem itemFrontParkSenseVolume = new SettingItem();
    String[][] strFrontParkSenseVolume={
            {getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
            {"C602A100", "C602A101", "C602A102"}
    };

    ISettingItem itemRearParkSenseVolume = new SettingItem();
    String[][] strRearParkSenseVolume={
            {getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
            {"C602A200", "C602A201", "C602A202"}
    };

    ISettingItem itemRearParkSenseRadarBrakingAssist = new SettingItem();
    String[][] strRearParkSenseRadarBrakingAssist={
            {"OFF", "ON"},
            {"C602A300", "C602A301"}
    };

    ISettingItem itemParkViewBackupCameraActiveGuidelines = new SettingItem();
    String[][] strParkViewBackupCameraActiveGuidelines={
            {"OFF", "ON"},
            {"C602A400", "C602A401"}
    };

    ISettingItem itemParkViewBackupCameraFixedGuidelines = new SettingItem();
    String[][] strParkViewBackupCameraFixedGuidelines={
            {"OFF", "ON"},
            {"C602A500", "C602A501"}
    };

    ISettingItem itemHillStartAssist = new SettingItem();
    String[][] strHillStartAssist={
            {"OFF", "ON"},
            {"C602A600", "C602A601"}
    };

    ISettingItem itemPaddleShifting = new SettingItem();
    String[][] strPaddleShifting={
            {getStr(R.string.Peugeot_Disable), getStr(R.string.Peugeot_Enable)},
            {"C602A700", "C602A701"}
    };

    ISettingItem itemPowerSteering = new SettingItem();
    String[][] strPowerSteering = {
            {getStr(R.string.rs_gl_tpms_normal), getStr(R.string.rs_gl_sport), getStr(R.string.rs_gl_comfort)},
            {"C602A800", "C602A801", "C602A802"}
    };

    ISettingItem itemLaneSenseWarningEarly = new SettingItem();
    String[][] strLaneSenseWarningEarly = {
            {getStr(R.string.JeepEarly), getStr(R.string.JeepNormal), getStr(R.string.JeepLate)},
            {"C602A900", "C602A901", "C602A902"}
    };

    ISettingItem itemForwardCollisionWarning = new SettingItem();
    String[][] strForwardCollisionWarning = {
            {getStr(R.string.near), getStr(R.string.far), getStr(R.string.JeepNormal)},
            {"C602AA00", "C602AA01", "C602AA02"}
    };

    ISettingItem itemForwardCollisionActiveBraking = new SettingItem();
    String[][] strForwardCollisionActiveBraking={
            {"OFF", getStr(R.string.only_brake), getStr(R.string.only_warn), getStr(R.string.warn_brake)},
            {"C602AB00", "C602AB01", "C602AB02", "C602AB03"}
    };

    ISettingItem itemBlindSpotAlert = new SettingItem();
    String[][] strBlindSpotAlert = {
            {getStr(R.string.hw_gm_close), getStr(R.string.bnr_jp_carlight), getStr(R.string.bnr_jp_carl_warn)},
            {"C602AC00", "C602AC01", "C602AC02"}
    };

    ISettingItem itemBackcarRearMirror = new SettingItem();
    String[][] strBackcarRearMirror = {
            {"OFF", "ON"},
            {"C602AD00", "C602AD01"}
    };

    ISettingItem itemLaneSenseStrength = new SettingItem();
    String[][] strLaneSenseStrength = {
            {getStr(R.string.Low), "ON", getStr(R.string.High)},
            {"C602AE00", "C602AE01", "C602AE02"}
    };

    ISettingItem itemRainSensingAutoWipers = new SettingItem();
    String[][] strRainSensingAutoWipers = {
            {"OFF", "ON"},
            {"C602AF00", "C602AF01"}
    };

    ISettingItem itemRearRadarAutoParkAssist = new SettingItem();
    String[][] strRearRadarAutoParkAssist = {
            {"OFF", "ON"},
            {"C602F000", "C602F001"}
    };

    ISettingItem itemAutoParkBrake = new SettingItem();
    String[][] strAutoParkBrake = {
            {"OFF", "ON"},
            {"C602F100", "C602F101"}
    };

    ISettingItem itemCompassOffset = new SettingItem();
    String[][] strCompassOffset = {
            {"1"},
            {""}
    };

    ISettingItem itemCompassCalibration = new SettingItem();
    String[][] strCompassCalibration = {
            {getStr(R.string.adjustover),getStr(R.string.adjusting)},
            {"C602B101","C602B100"}//正在校准发送的数据无效,校准完成有效
    };

    ISettingItem itemRetrackParkBrakeAllowBrakeSystemService = new SettingItem();
    String[][] strRetrackParkBrakeAllowBrakeSystemService = {
            {getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes)},
            {"C602C000", "C602C001"}
    };

    ISettingItem itemServiceModeAutoParkBrake = new SettingItem();
    String[][] strServiceModeAutoParkBrake = {
            {"OFF", "ON"},
            {"C602C100", "C602C101"}
    };

    ISettingItem itemSuspensionUpDownAutoAdjust = new SettingItem();
    String[][] strSuspensionUpDownAutoAdjust = {
            {"OFF", "ON"},
            {"C602D000", "C602D001"}
    };

    ISettingItem itemSuspensionTyreJack = new SettingItem();
    String[][] strSuspensionTyreJack={
            {"OFF", "ON"},
            {"C602D100", "C602D101"}
    };

    ISettingItem itemSuspensionTransportMode = new SettingItem();
    String[][] strSuspensionTransportMode={
            {"OFF", "ON"},
            {"C602D200", "C602D201"}
    };

    ISettingItem itemSuspensionTyreCalibrationMode = new SettingItem();
    String[][] strSuspensionTyreCalibrationMode={
            {"OFF", "ON"},
            {"C602D300", "C602D301"}
    };

    ISettingItem itemSuspensionShowInfo = new SettingItem();
    String[][] strSuspensionShowInfo={
            {getStr(R.string.bnr_jp_all), getStr(R.string.bnr_jp_warn)},
            {"C602D400", "C602D401"}
    };

    ISettingItem item_0xD5 = new SettingItem();
    String[][] str_0xD5={
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602D500", "C602D501"}
    };

    ISettingItem item_jp_car_type =  new SettingItem();;
    String[][] str_jp_car_type =
            {{"Type 1", "Type 2","Type 3"  }
                    ,{"","",""}};
    private void initSettings(){
        //初始化所有设置项
        //显示与单位
        itemLanguage.setItemTitle(getStr(R.string.honda_language));
        itemLanguage.setItemDialogStr(strLanguage);
        itemUnit.setItemTitle(getStr(R.string.bnr_jp_unit));
        itemUnit.setItemDialogStr(strUnit);
        itemDistance.setItemTitle(getStr(R.string.bnr_jp_trip));
        itemDistance.setItemDialogStr(strDistance);
        itemTempreture.setItemTitle(getStr(R.string.bnr_jp_temp));
        itemTempreture.setItemDialogStr(strTempreture);
        itemFuelConsumption.setItemTitle(getStr(R.string.bnr_jp_oil));
        itemFuelConsumption.setItemDialogStr(strFuelConsumption);
        itemTripB.setItemTitle(getStr(R.string.Doblo_DisplayTripB));
        itemTripB.setItemDialogStr(strTripB);
        itemPressure.setItemTitle(getStr(R.string.bnr_jp_press));
        itemPressure.setItemDialogStr(strPressure);
        itemSpeed.setItemTitle(getStr(R.string.bnr_ford_speed));
        itemSpeed.setItemDialogStr(strSpeed);
        itemResetTripA.setItemTitle(getStr(R.string.Doblo_ResetTripA));
        itemResetTripA.setItemDialogStr(strResetTripB);
        itemResetTripB.setItemTitle(getStr(R.string.Doblo_ResetTripB));
        itemResetTripB.setItemDialogStr(strResetTripB);
        //灯光
        itemHeadlightOffDelay.setItemTitle(getStr(R.string.bnr_jp_big_light_delay));
        itemHeadlightOffDelay.setItemDialogStr(strHeadlightOffDelay);
        itemIlluminationOnApproach.setItemTitle(getStr(R.string.bnr_jp_near_light_on));
        itemIlluminationOnApproach.setItemDialogStr(strIlluminationOnApproach);
        itemFlashLightsWithLock.setItemTitle(getStr(R.string.Jeep_LockTurnLightsFlashing));
        itemFlashLightsWithLock.setItemDialogStr(strFlashLightsWithLock);
        itemDayTimeRunningLights.setItemTitle(getStr(R.string.bnr_jp_day_drive_light));
        itemDayTimeRunningLights.setItemDialogStr(strDayTimeRunningLights);
        itemCorneringLights.setItemTitle(getStr(R.string.CorneringLights));
        itemCorneringLights.setItemDialogStr(strCorneringLights);
        itemHeadlightsWithWipers.setItemTitle(getStr(R.string.Jeep_StartAutomaticallyWhenTheHeadlightsStartWiper));
        itemHeadlightsWithWipers.setItemDialogStr(strHeadlightsWithWipers);
        itemMirrorDimmer.setItemTitle(getStr(R.string.MirrorDimmer));
        itemMirrorDimmer.setItemDialogStr(strMirrorDimmer);
        itemAutoDimHighBeams.setItemTitle(getStr(R.string.LightAutoDim));
        itemAutoDimHighBeams.setItemDialogStr(strAutoDimHighBeams);
        itemHeadlightSensitivity.setItemTitle(getStr(R.string.Jeep_HeadlightSensitivity));
        itemHeadlightSensitivity.setItemDialogStr(strHeadlightSensitivity);
        itemGreetingLights.setItemTitle(getStr(R.string.GreetingLights));
        itemGreetingLights.setItemDialogStr(strGreetingLights);
        itemInteriorAmbientLighting.setItemTitle(getStr(R.string.InteriorAmbientLighting));
        itemInteriorAmbientLighting.setItemDialogStr(strInteriorAmbientLighting);

        itemHighbeam.setItemTitle(getStr(R.string.str_adaptive_high_beam));
        itemHighbeam.setItemDialogStr(strHighbeam);
        item_0x2D.setItemTitle(getStr(R.string.str_headlight_follow_steering));
        item_0x2D.setItemDialogStr(str_0x2D);
        item_0x43.setItemTitle(getStr(R.string.str_headunit_power_mode));
        item_0x43.setItemDialogStr(str_0x43);
        item_0x44.setItemTitle(getStr(R.string.str_automatic_start_power));
        item_0x44.setItemDialogStr(str_0x44);
        item_0x60.setItemTitle(getStr(R.string.str_aux_type) + "1");
        item_0x60.setItemDialogStr(str_0x60);
        item_0x61.setItemTitle("Aux 1" + getStr(R.string.str_key_power));
        item_0x61.setItemDialogStr(str_0x61);
        item_0x62.setItemTitle("Aux 1" + getStr(R.string.str_recalled_last_state));
        item_0x62.setItemDialogStr(str_0x62);
        item_0x63.setItemTitle(getStr(R.string.str_aux_type) + "2");
        item_0x63.setItemDialogStr(str_0x63);
        item_0x64.setItemTitle("Aux 2" + getStr(R.string.str_key_power));
        item_0x64.setItemDialogStr(str_0x64);
        item_0x65.setItemTitle("Aux 2" + getStr(R.string.str_recalled_last_state));
        item_0x65.setItemDialogStr(str_0x65);

        item_0x66.setItemTitle(getStr(R.string.str_aux_type) + "3");
        item_0x66.setItemDialogStr(str_0x66);
        item_0x67.setItemTitle("Aux 3" + getStr(R.string.str_key_power));
        item_0x67.setItemDialogStr(str_0x67);
        item_0x68.setItemTitle("Aux 3" + getStr(R.string.str_recalled_last_state));
        item_0x68.setItemDialogStr(str_0x68);

        item_0x66.setItemTitle(getStr(R.string.str_aux_type) + "3");
        item_0x66.setItemDialogStr(str_0x66);
        item_0x67.setItemTitle("Aux 3" + getStr(R.string.str_key_power));
        item_0x67.setItemDialogStr(str_0x67);
        item_0x68.setItemTitle("Aux 3" + getStr(R.string.str_recalled_last_state));
        item_0x68.setItemDialogStr(str_0x68);

        item_0x69.setItemTitle(getStr(R.string.str_aux_type) + "4");
        item_0x69.setItemDialogStr(str_0x69);
        item_0x6A.setItemTitle("Aux 4" + getStr(R.string.str_key_power));
        item_0x6A.setItemDialogStr(str_0x6A);
        item_0x6B.setItemTitle("Aux 4" + getStr(R.string.str_recalled_last_state));
        item_0x6B.setItemDialogStr(str_0x6B);

        item_0x72.setItemTitle(getStr(R.string.str_automatic_start_stop));
        item_0x72.setItemDialogStr(str_0x72);
        item_0x73.setItemTitle(getStr(R.string.body_stabilization_system));
        item_0x73.setItemDialogStr(str_0x73);
        item_0x74.setItemTitle(getStr(R.string.raise_vw_lamp_down));
        item_0x74.setItemDialogStr(str_0x74);
        item_0x75.setItemTitle(getStr(R.string.hw_gm_park_sys));
        item_0x75.setItemDialogStr(str_0x75);
        item_0x76.setItemTitle(getStr(R.string.FordECOMode));
        item_0x76.setItemDialogStr(str_0x76);
        item_0x77.setItemTitle(getStr(R.string.sports) + getStr(R.string.mode));
        item_0x77.setItemDialogStr(str_0x77);
        item_0x78.setItemTitle(getStr(R.string.RH_FrontCrashWarningSystem));
        item_0x78.setItemDialogStr(str_0x78);
        item_0x79.setItemTitle(getStr(R.string.lane_departure_warning));
        item_0x79.setItemDialogStr(str_0x79);
        item_0x82.setItemTitle(getStr(R.string.str_max_regeneration));
        item_0x82.setItemDialogStr(str_0x82);
        item_0x83.setItemTitle(getStr(R.string.str_esave_charging));
        item_0x83.setItemDialogStr(str_0x83);

        item_0x9A.setItemTitle(getStr(R.string.str_emergency_braking_pedestrians));
        item_0x9A.setItemDialogStr(str_0x9A);
        item_0x9B.setItemTitle(getStr(R.string.hw_bk_road_keep_assist));
        item_0x9B.setItemDialogStr(str_0x9B);
        item_0x9C.setItemTitle(getStr(R.string.shaking_strength));
        item_0x9C.setItemDialogStr(str_0x9C);
        item_0x9D.setItemTitle(getStr(R.string.bnr_jp_rear_mirror_fold));
        item_0x9D.setItemDialogStr(str_0x9D);
        item_0xD5.setItemTitle(getStr(R.string.str_automatic_suspension));
        item_0xD5.setItemDialogStr(str_0xD5);
        //车门与锁
        itemAutoDoorLocks.setItemTitle(getStr(R.string.Doblo_AutomaticDoorLock));
        itemAutoDoorLocks.setItemDialogStr(strAutoDoorLocks);
        itemAutoUnlockOnExit.setItemTitle(getStr(R.string.bnr_jp_lev_car_auto_unlock));
        itemAutoUnlockOnExit.setItemDialogStr(strAutoUnlockOnExit);
        itemFlashLightWithLock.setItemTitle(getStr(R.string.Jeep_LockTurnLightsFlashing));
        itemFlashLightWithLock.setItemDialogStr(strFlashLightWithLock);
        item1stPressKeyFobUnlock.setItemTitle(getStr(R.string.Jeep_ForTheFirstTimeToUnlockTheCarKeys));
        item1stPressKeyFobUnlock.setItemDialogStr(str1stPressKeyFobUnlock);
        itemAutoClose.setItemTitle("Auto Close");
        itemAutoClose.setItemDialogStr(strAutoClose);
        itemPassiveEntry.setItemTitle(getStr(R.string.bnr_jp_no_keyin));
        itemPassiveEntry.setItemDialogStr(strPassiveEntry);
        itemSoundHornLock.setItemTitle(getStr(R.string.bnr_jp_sound_w_lock));
        itemSoundHornLock.setItemDialogStr(strSoundHornLock);
        itemIntelligentKey.setItemTitle(getStr(R.string.bnr_jp_smart_key_priv));
        itemIntelligentKey.setItemDialogStr(strIntelligentKey);
        itemElectricRearDoorAlert.setItemTitle(getStr(R.string.Jeep_ElectricTailDoorAlarm));
        itemElectricRearDoorAlert.setItemDialogStr(strEletricRearDoorAlert);
        itemPowerLifegateAlert.setItemTitle(getStr(R.string.Jeep_DoorAlarm));
        itemPowerLifegateAlert.setItemDialogStr(strPowerLifegateAlert);
        itemHornRemoteStart.setItemTitle(getStr(R.string.bnr_jp_remote_boot_sound));
        itemHornRemoteStart.setItemDialogStr(strHornRemoteStart);
        itemRemoteDoorUnlock.setItemTitle(getStr(R.string.bnr_jp_remote_unlock));
        itemRemoteDoorUnlock.setItemDialogStr(strRemoteDoorUnlock);
        //车辆设定，驾驶辅助
        itemEngineOffOptionHeadlightOffDelay.setItemTitle(getStr(R.string.bnr_jp_engine_light_close_delay));
        itemEngineOffOptionHeadlightOffDelay.setItemDialogStr(strEngineOffOptionHeadlightOffDelay);
        itemEngineOffDelay.setItemTitle(getStr(R.string.bnr_jp_engine_close_power_delay));
        itemEngineOffDelay.setItemDialogStr(strEngineOffDelay);
        itemSeatConvenient.setItemTitle(getStr(R.string.bnr_jp_chair_easy_out));
        itemSeatConvenient.setItemDialogStr(strSeatConvenient);
        itemAutoOnComfort.setItemTitle(getStr(R.string.Jeep_AutomaticOpeningComfortSystem));
        itemAutoOnComfort.setItemDialogStr(strAutoOnComfort);
        itemLaneDepartAlert.setItemTitle(getStr(R.string.LaneDepartureAlert));
        itemLaneDepartAlert.setItemDialogStr(strLaneDepartAlert);
        itemLaneDepartAlertVolume.setItemTitle(getStr(R.string.LaneDepartureAlertVolume));
        itemLaneDepartAlertVolume.setItemDialogStr(strLaneDepartAlertVolume);
        itemParkSenseRadarPark.setItemTitle(getStr(R.string.bnr_jp_radar_park));
        itemParkSenseRadarPark.setItemDialogStr(strParkSenseRadarPark);
        itemFrontParkSenseVolume.setItemTitle(getStr(R.string.Jeep_FrontRadarVolume));
        itemFrontParkSenseVolume.setItemDialogStr(strFrontParkSenseVolume);
        itemRearParkSenseVolume.setItemTitle(getStr(R.string.Jeep_AfterRadarVolume));
        itemRearParkSenseVolume.setItemDialogStr(strRearParkSenseVolume);
        itemRearParkSenseRadarBrakingAssist.setItemTitle(getStr(R.string.Jeep_RearRadarParkingBrakeAssist));
        itemRearParkSenseRadarBrakingAssist.setItemDialogStr(strRearParkSenseRadarBrakingAssist);
        itemParkViewBackupCameraActiveGuidelines.setItemTitle(getStr(R.string.bnr_jp_park_v_park_dynamic_line));
        itemParkViewBackupCameraActiveGuidelines.setItemDialogStr(strParkViewBackupCameraActiveGuidelines);
        itemParkViewBackupCameraFixedGuidelines.setItemTitle(getStr(R.string.bnr_jp_park_v_park_static_line));
        itemParkViewBackupCameraFixedGuidelines.setItemDialogStr(strParkViewBackupCameraFixedGuidelines);
        itemHillStartAssist.setItemTitle(getStr(R.string.bnr_jp_lamp_boot_assist));
        itemHillStartAssist.setItemDialogStr(strHillStartAssist);
        itemPaddleShifting.setItemTitle(getStr(R.string.PaddleShifting));
        itemPaddleShifting.setItemDialogStr(strPaddleShifting);

        itemPowerSteering.setItemTitle(getStr(R.string.TurnDirectionHelpingMode));
        itemPowerSteering.setItemDialogStr(strPowerSteering);
        itemLaneSenseWarningEarly.setItemTitle(getStr(R.string.Jeep_LaneDepartureWarning));
        itemLaneSenseWarningEarly.setItemDialogStr(strLaneSenseWarningEarly);
        itemForwardCollisionWarning.setItemTitle(getStr(R.string.Jeep_ForwardCollisionWarning));
        itemForwardCollisionWarning.setItemDialogStr(strForwardCollisionWarning);
        itemForwardCollisionActiveBraking.setItemTitle(getStr(R.string.Jeep_ForwardCollisionWarningAutomaticBraking));
        itemForwardCollisionActiveBraking.setItemDialogStr(strForwardCollisionActiveBraking);
        itemBlindSpotAlert.setItemTitle(getStr(R.string.bnr_jp_blind_warn));
        itemBlindSpotAlert.setItemDialogStr(strBlindSpotAlert);
        itemBackcarRearMirror.setItemTitle(getStr(R.string.bnr_jp_bk_lean_mirror));
        itemBackcarRearMirror.setItemDialogStr(strBackcarRearMirror);
        itemLaneSenseStrength.setItemTitle(getStr(R.string.Jeep_LaneDepartureReadjustment));
        itemLaneSenseStrength.setItemDialogStr(strLaneSenseStrength);
        itemRainSensingAutoWipers.setItemTitle(getStr(R.string.bnr_jp_wiper_rainfull));
        itemRainSensingAutoWipers.setItemDialogStr(strRainSensingAutoWipers);
        //
        itemRearRadarAutoParkAssist.setItemTitle(getStr(R.string.bnr_jp_rear_radar_park));
        itemRearRadarAutoParkAssist.setItemDialogStr(strRearRadarAutoParkAssist);
//        itemRearParkSenseRadarBrakingAssist.setItemTitle(getStr(R.string.bnr_jp_rear_radar_park));
//        itemRearParkSenseRadarBrakingAssist.setItemDialogStr(strRearParkSenseRadarBrakingAssist);
        itemAutoParkBrake.setItemTitle(getStr(R.string.bnr_jp_auto_park_brake));
        itemAutoParkBrake.setItemDialogStr(strAutoParkBrake);
        //罗盘偏差
//        itemCompassOffset.setItemTitle(getStr(R.string.bnr_jp_compass_pc));
//        itemCompassOffset.setItemDialogStr(strCompassOffset);
//        itemCompassOffset.setItemTitleRid(R.string.bnr_jp_compass_pc);
        itemCompassOffset.setItemTitle(getStr(R.string.bnr_jp_compass_pc));
        itemCompassOffset.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);
        itemCompassOffset.setItemDialogStr(strCompassOffset);
        //
        itemCompassCalibration.setItemTitle(getStr(R.string.bnr_jp_compass_correct));
        itemCompassCalibration.setItemDialogStr(strCompassCalibration);
        itemRetrackParkBrakeAllowBrakeSystemService.setItemTitle(getStr(R.string.bnr_jp_manual_brake));
        itemRetrackParkBrakeAllowBrakeSystemService.setItemDialogStr(strRetrackParkBrakeAllowBrakeSystemService);
        itemServiceModeAutoParkBrake.setItemTitle(getStr(R.string.Peugeot_AutoStopCar));
        itemServiceModeAutoParkBrake.setItemDialogStr(strServiceModeAutoParkBrake);
        itemSuspensionUpDownAutoAdjust.setItemTitle(getStr(R.string.UpDownAutoAdjustSuspension));
        itemSuspensionUpDownAutoAdjust.setItemDialogStr(strSuspensionUpDownAutoAdjust);
        itemSuspensionTyreJack.setItemTitle(getStr(R.string.Jeep_TireJack));
        itemSuspensionTyreJack.setItemDialogStr(strSuspensionTyreJack);
        itemSuspensionTransportMode.setItemTitle(getStr(R.string.Jeep_TransportMode));
        itemSuspensionTransportMode.setItemDialogStr(strSuspensionTransportMode);
        itemSuspensionTyreCalibrationMode.setItemTitle(getStr(R.string.Jeep_WheelAlignmentModel));
        itemSuspensionTyreCalibrationMode.setItemDialogStr(strSuspensionTyreCalibrationMode);
        itemSuspensionShowInfo.setItemTitle(getStr(R.string.Jeep_DisplaySuspensionInformation));
        itemSuspensionShowInfo.setItemDialogStr(strSuspensionShowInfo);

        //type
        item_jp_car_type.setItemTitle(getStr(R.string.select_cartype));
        item_jp_car_type.setItemDialogStr(str_jp_car_type);
        item_jp_car_type.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        int value_type= Settings.System.getInt(mServiceContext.getContentResolver(),key_jp_car_type,0);
        item_jp_car_type.setItemIndex(value_type);
       // sendCarType(value_type);
        //列表清空
        settingList_one.clear();
        settingList_two.clear();
        settingList_three.clear();
        settingList_four.clear();
        settingList_five.clear();
        settingList_type.clear();
        //显示设置项导入列表一
        settingList_one=addToSettingItem(settingList_one, itemLanguage);
        settingList_one=addToSettingItem(settingList_one, itemUnit);
        settingList_one=addToSettingItem(settingList_one, itemDistance);
        settingList_one=addToSettingItem(settingList_one, itemTempreture);
        settingList_one=addToSettingItem(settingList_one, itemFuelConsumption);
        settingList_one=addToSettingItem(settingList_one, itemTripB);
        settingList_one=addToSettingItem(settingList_one, itemPressure);
        settingList_one=addToSettingItem(settingList_one, itemSpeed);
        settingList_one=addToSettingItem(settingList_one, itemResetTripA);
        settingList_one=addToSettingItem(settingList_one, itemResetTripB);
        //灯光设置加入列表二
        settingList_two=addToSettingItem(settingList_two, itemHeadlightOffDelay);
        settingList_two=addToSettingItem(settingList_two, itemIlluminationOnApproach);
        settingList_two=addToSettingItem(settingList_two, itemFlashLightsWithLock);//
        settingList_two=addToSettingItem(settingList_two, itemDayTimeRunningLights);
        settingList_two=addToSettingItem(settingList_two, itemCorneringLights);
        settingList_two=addToSettingItem(settingList_two, itemHeadlightsWithWipers);
        settingList_two=addToSettingItem(settingList_two, itemMirrorDimmer);
        settingList_two=addToSettingItem(settingList_two, itemAutoDimHighBeams);
        settingList_two=addToSettingItem(settingList_two, itemHeadlightSensitivity);
        settingList_two=addToSettingItem(settingList_two, itemGreetingLights);
        settingList_two=addToSettingItem(settingList_two, itemInteriorAmbientLighting);
        if( CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_14GrandCherokee){
            settingList_two=addToSettingItem(settingList_two, itemHighbeam);
            settingList_two=addToSettingItem(settingList_two, item_0x2D);
        }
        // 车门与锁
        settingList_three=addToSettingItem(settingList_three, itemAutoDoorLocks);
        settingList_three=addToSettingItem(settingList_three, itemAutoUnlockOnExit);
        settingList_three=addToSettingItem(settingList_three, itemFlashLightWithLock);
        settingList_three=addToSettingItem(settingList_three, item1stPressKeyFobUnlock);
        settingList_three=addToSettingItem(settingList_three, itemAutoClose);
        settingList_three=addToSettingItem(settingList_three, itemPassiveEntry);
        settingList_three=addToSettingItem(settingList_three, itemSoundHornLock);
        settingList_three=addToSettingItem(settingList_three, itemIntelligentKey);
        settingList_three=addToSettingItem(settingList_three, itemElectricRearDoorAlert);
        settingList_three=addToSettingItem(settingList_three, itemPowerLifegateAlert);
        settingList_three=addToSettingItem(settingList_three, itemHornRemoteStart);
        settingList_three=addToSettingItem(settingList_three, itemRemoteDoorUnlock);
        //设置
        settingList_four=addToSettingItem(settingList_four, itemEngineOffOptionHeadlightOffDelay);
        settingList_four=addToSettingItem(settingList_four, itemEngineOffDelay);
        settingList_four=addToSettingItem(settingList_four, itemSeatConvenient);
        settingList_four=addToSettingItem(settingList_four, itemAutoOnComfort);
        settingList_four=addToSettingItem(settingList_four, itemLaneDepartAlert);
        settingList_four=addToSettingItem(settingList_four, itemLaneDepartAlertVolume);
        settingList_four=addToSettingItem(settingList_four, itemParkSenseRadarPark);
        settingList_four=addToSettingItem(settingList_four, itemFrontParkSenseVolume);
        settingList_four=addToSettingItem(settingList_four, itemRearParkSenseVolume);
        settingList_four=addToSettingItem(settingList_four, itemRearParkSenseRadarBrakingAssist);
        settingList_four=addToSettingItem(settingList_four, itemParkViewBackupCameraActiveGuidelines);
        settingList_four=addToSettingItem(settingList_four, itemParkViewBackupCameraFixedGuidelines);
        settingList_four=addToSettingItem(settingList_four, itemHillStartAssist);
        settingList_four=addToSettingItem(settingList_four, itemPaddleShifting);
        settingList_four=addToSettingItem(settingList_four, itemPowerSteering);
        settingList_four=addToSettingItem(settingList_four, itemLaneSenseWarningEarly);//车道偏离警告：早中迟
        settingList_four=addToSettingItem(settingList_four, itemForwardCollisionWarning);
        settingList_four=addToSettingItem(settingList_four, itemForwardCollisionActiveBraking);
        settingList_four=addToSettingItem(settingList_four, itemBlindSpotAlert);
        settingList_four=addToSettingItem(settingList_four, itemBackcarRearMirror);
        settingList_four=addToSettingItem(settingList_four, itemLaneSenseStrength);
        settingList_four=addToSettingItem(settingList_four, itemRainSensingAutoWipers);
        settingList_four=addToSettingItem(settingList_four, itemRearRadarAutoParkAssist);
        settingList_four=addToSettingItem(settingList_four, itemAutoParkBrake);
        settingList_four=addToSettingItem(settingList_four, itemCompassOffset);
        settingList_four=addToSettingItem(settingList_four, itemCompassCalibration);
        settingList_four=addToSettingItem(settingList_four, itemRetrackParkBrakeAllowBrakeSystemService);
        settingList_four=addToSettingItem(settingList_four, itemServiceModeAutoParkBrake);
        if( CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_14GrandCherokee){
            settingList_four=addToSettingItem(settingList_four, item_0x43);
            settingList_four=addToSettingItem(settingList_four, item_0x44);
            settingList_four=addToSettingItem(settingList_four, item_0x60);
            settingList_four=addToSettingItem(settingList_four, item_0x61);
            settingList_four=addToSettingItem(settingList_four, item_0x62);
            settingList_four=addToSettingItem(settingList_four, item_0x63);
            settingList_four=addToSettingItem(settingList_four, item_0x64);
            settingList_four=addToSettingItem(settingList_four, item_0x65);
            settingList_four=addToSettingItem(settingList_four, item_0x66);
            settingList_four=addToSettingItem(settingList_four, item_0x67);
            settingList_four=addToSettingItem(settingList_four, item_0x68);
            settingList_four=addToSettingItem(settingList_four, item_0x69);
            settingList_four=addToSettingItem(settingList_four, item_0x6A);
            settingList_four=addToSettingItem(settingList_four, item_0x6B);
            settingList_four=addToSettingItem(settingList_four, item_0x72);
            settingList_four=addToSettingItem(settingList_four, item_0x73);
            settingList_four=addToSettingItem(settingList_four, item_0x74);
            settingList_four=addToSettingItem(settingList_four, item_0x75);
            settingList_four=addToSettingItem(settingList_four, item_0x76);
            settingList_four=addToSettingItem(settingList_four, item_0x77);
            settingList_four=addToSettingItem(settingList_four, item_0x78);
            settingList_four=addToSettingItem(settingList_four, item_0x79);
            settingList_four=addToSettingItem(settingList_four, item_0x82);
            settingList_four=addToSettingItem(settingList_four, item_0x83);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_17Compass){
            settingList_four=addToSettingItem(settingList_four, item_0x9A);
            settingList_four=addToSettingItem(settingList_four, item_0x9B);
            settingList_four=addToSettingItem(settingList_four, item_0x9C);
            settingList_four=addToSettingItem(settingList_four, item_0x9D);
        }
        //悬架
        settingList_five=addToSettingItem(settingList_five, itemSuspensionUpDownAutoAdjust);
        settingList_five=addToSettingItem(settingList_five, itemSuspensionTyreJack);
        settingList_five=addToSettingItem(settingList_five, itemSuspensionTransportMode);
        settingList_five=addToSettingItem(settingList_five, itemSuspensionTyreCalibrationMode);
        settingList_five=addToSettingItem(settingList_five, itemSuspensionShowInfo);
        if( CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_JEEP_14GrandCherokee){
            settingList_five=addToSettingItem(settingList_five, item_0xD5);
        }

        //车型配置切换
        settingList_type=addToSettingItem(settingList_type, item_jp_car_type);

        //列表命名加入menu
        menuSetting_one.setMenuTitle(getStr(R.string.show));
        menuSetting_one.setSettingItem(settingList_one);
        menuSetting_two.setMenuTitle(getStr(R.string.hw_gm_light));
        menuSetting_two.setSettingItem(settingList_two);
        menuSetting_three.setMenuTitle(getStr(R.string.CarDoorAndLock));
        menuSetting_three.setSettingItem(settingList_three);
        menuSetting_four.setMenuTitle(getStr(R.string.hw_car_infor));
        menuSetting_four.setSettingItem(settingList_four);
        menuSetting_five.setMenuTitle(getStr(R.string.Suspension));
        menuSetting_five.setSettingItem(settingList_five);

        menuSetting_type.setMenuTitle(getStr(R.string.instrument_panel_config));
        menuSetting_type.setSettingItem(settingList_type);

        //所有menu汇总
        allMenu=addToMenu(allMenu, menuSetting_one);
        allMenu=addToMenu(allMenu, menuSetting_two);
        allMenu=addToMenu(allMenu, menuSetting_three);
        allMenu=addToMenu(allMenu, menuSetting_four);
        allMenu=addToMenu(allMenu, menuSetting_five);
        allMenu=addToMenu(allMenu, menuSetting_type);
    }

    int showValue=1;
    private String key_jp_car_type="key_jp_car_type";
    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_jp_manual_brake))) {
            itemRetrackParkBrakeAllowBrakeSystemService.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }else 	if (iSettingItem.getItemTitle().equals(getStr(R.string.select_cartype))) {
            item_jp_car_type.setItemIndex(which);
            Settings.System.putInt(mServiceContext.getContentResolver(),key_jp_car_type,which);
            sendCarType(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_jp_compass_pc))) {
            showValue=Integer.parseInt(strCompassOffset[0][0]);
            popDialog();
        }
    }
    //
    private void sendCarType(int  value){
        if (value == 0) {
            sendStringCmd("CA0100");
        } else if (value== 1) {
            sendStringCmd("CA0101");
        } else if (value == 2) {
            sendStringCmd("CA0102");
        }
    }
    private void popDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
        builder.setPositiveButton(" + ", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                showValue++;
                if(showValue>15) {
                    showValue=1;
                }
                //弹框的值刷新
                ((AlertDialog)dialog).setMessage("  "+showValue);
                //设置项的值刷新
                strCompassOffset[0][0] = ""+showValue;
                itemCompassOffset.setItemDialogStr(strCompassOffset);
                //发送加指令
                byte[] data = new byte[4];
                data[0] = (byte) 0xC6;
                data[1] = 0x02;
                data[2] = (byte) 0xB0;
                data[3] = 0x01;
                sendCmdToCan(data, data.length);
                //刷新设置UI
                mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCanbusData, 0);
                //设置"+"按钮之后不消失弹框
                try {
                    Field field =dialog.getClass().getSuperclass().getDeclaredField("mShowing");
                    field.setAccessible(true);
                    field.set(dialog, false);
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
        });
        builder.setNegativeButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //设置"OK"按钮之后可以消失
                try {
                    Field field =dialog.getClass().getSuperclass().getDeclaredField("mShowing");
                    field.setAccessible(true);
                    field.set(dialog, true);
                } catch (Exception e){
                    e.printStackTrace();
                }
//                dialog.dismiss();
            }
        });
        builder.setTitle(getStr(R.string.bnr_jp_compass_pc));
        builder.setMessage("  "+showValue);
        builder.show();
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);

    }

    private void readSettingInfo(byte[] pData){

        if(pData[2] == 0x00){
            itemLanguage.setItemIndex((pData[3]&0xFF) -1);
        }

        if(pData[2] == 0x01){
            itemUnit.setItemIndex(Util.getData(pData[3],0));
            itemFuelConsumption.setItemIndex(Util.getData(pData[3],1,2));
            itemDistance.setItemIndex(Util.getData(pData[3],3));
            itemTempreture.setItemIndex(Util.getData(pData[3],4));
            itemPressure.setItemIndex(Util.getData(pData[3],5, 6));
            itemSpeed.setItemIndex(Util.getData(pData[3],7));
        }

        if(pData[2] == 0x03){
            itemTripB.setItemIndex(Util.getData(pData[3], 0));

        }

        if(pData[2] == (byte)0x20){
            if(Util.getData(pData[3],0, 6) == 0) {
                itemHeadlightOffDelay.setItemIndex(0);
            }else if(Util.getData(pData[3],0, 6) == 30) {
                itemHeadlightOffDelay.setItemIndex(1);
            }else if(Util.getData(pData[3],0, 6) == 60) {
                itemHeadlightOffDelay.setItemIndex(2);
            }else if(Util.getData(pData[3],0, 6) == 90) {
                itemHeadlightOffDelay.setItemIndex(3);
            }
            itemHighbeam.setItemIndex(Util.getData(pData[3],7));
            itemFlashLightsWithLock.setItemIndex(Util.getData(pData[4], 7));

            if(Util.getData(pData[4],0, 6) == 0) {
                itemIlluminationOnApproach.setItemIndex(0);
            }else if(Util.getData(pData[4],0, 6) == 30) {
                itemIlluminationOnApproach.setItemIndex(1);
            }else if(Util.getData(pData[4],0, 6) == 60) {
                itemIlluminationOnApproach.setItemIndex(2);
            }else if(Util.getData(pData[4],0, 6) == 90) {
                itemIlluminationOnApproach.setItemIndex(3);
            }

            itemDayTimeRunningLights.setItemIndex(Util.getData(pData[5], 0));
            itemCorneringLights.setItemIndex(Util.getData(pData[5], 1));
            itemHeadlightsWithWipers.setItemIndex(Util.getData(pData[5],2));
            itemMirrorDimmer.setItemIndex(Util.getData(pData[5],3));
            itemAutoDimHighBeams.setItemIndex(Util.getData(pData[5],4));
            itemHeadlightSensitivity.setItemIndex(Util.getData(pData[5],5, 6));
            itemGreetingLights.setItemIndex(Util.getData(pData[5],7));
        }

        if(pData[2] == (byte)0x21){
            item_0x2D.setItemIndex(Util.getData(pData[3],7));
            itemInteriorAmbientLighting.setItemIndex(Util.getData(pData[3], 0, 3));
        }

        if(pData[2] == (byte)0x30){
            itemAutoDoorLocks.setItemIndex(Util.getData(pData[3], 0));
            itemAutoUnlockOnExit.setItemIndex(Util.getData(pData[3], 1));
            itemFlashLightWithLock.setItemIndex(Util.getData(pData[3], 2));
            itemSoundHornLock.setItemIndex(Util.getData(pData[3], 3, 4));
            itemIntelligentKey.setItemIndex(Util.getData(pData[3], 5));
            itemElectricRearDoorAlert.setItemIndex(Util.getData(pData[3], 6));//协议标灰色了
            itemPowerLifegateAlert.setItemIndex(Util.getData(pData[3], 7));
            item1stPressKeyFobUnlock.setItemIndex(Util.getData(pData[4], 0));
            itemAutoClose.setItemIndex(Util.getData(pData[4], 1));
            itemPassiveEntry.setItemIndex(Util.getData(pData[4], 2));
            itemHornRemoteStart.setItemIndex(Util.getData(pData[5], 0));
            itemRemoteDoorUnlock.setItemIndex(Util.getData(pData[5], 1));
        }

        if(pData[2] == (byte)0x40){
            if(pData[3] == 0) {
                itemEngineOffOptionHeadlightOffDelay.setItemIndex(0);
            }else if(pData[3] == 30) {
                itemEngineOffOptionHeadlightOffDelay.setItemIndex(1);
            }else if(pData[3] == 60) {
                itemEngineOffOptionHeadlightOffDelay.setItemIndex(2);
            }else if(pData[3] == 90) {
                itemEngineOffOptionHeadlightOffDelay.setItemIndex(3);
            }

            if(pData[4] == 0) {
                itemEngineOffDelay.setItemIndex(0);
            }else if(pData[4] == 3) {
                itemEngineOffDelay.setItemIndex(1);
            }else if(pData[4] == 20) {
                itemEngineOffDelay.setItemIndex(2);
            }else if(pData[4] == 40) {
                itemEngineOffDelay.setItemIndex(3);
            }
            item_0x43.setItemIndex(Util.getData(pData[5],1));
            item_0x44.setItemIndex(Util.getData(pData[5],2));
            itemSeatConvenient.setItemIndex(Util.getData(pData[5], 0));
        }

        if(pData[2] == (byte) 0x60){
            item_0x60.setItemIndex(Util.getData(pData[3],7));
            item_0x61.setItemIndex(Util.getData(pData[3],6));
            item_0x62.setItemIndex(Util.getData(pData[3],5));
            item_0x63.setItemIndex(Util.getData(pData[3],3));
            item_0x64.setItemIndex(Util.getData(pData[3],2));
            item_0x65.setItemIndex(Util.getData(pData[3],1));
            item_0x66.setItemIndex(Util.getData(pData[4],7));
            item_0x67.setItemIndex(Util.getData(pData[4],6));
            item_0x68.setItemIndex(Util.getData(pData[4],5));
            item_0x69.setItemIndex(Util.getData(pData[4],3));
            item_0x6A.setItemIndex(Util.getData(pData[4],2));
            item_0x6B.setItemIndex(Util.getData(pData[4],1));
        }
        if( pData[2] == (byte) 0x70 ){
            item_0x72.setItemIndex(Util.getData(pData[4],7));
            item_0x73.setItemIndex(Util.getData(pData[4],6));
            item_0x74.setItemIndex(Util.getData(pData[4],5));
            item_0x75.setItemIndex(Util.getData(pData[4],4));
            item_0x76.setItemIndex(Util.getData(pData[4],3));
            item_0x77.setItemIndex(Util.getData(pData[4],2));
            item_0x78.setItemIndex(Util.getData(pData[4],1));
            item_0x79.setItemIndex(Util.getData(pData[4],0));
        }
        if( pData[2] == (byte) 0x80 ){
            item_0x82.setItemIndex(Util.getData(pData[4],7));
            item_0x83.setItemIndex(Util.getData(pData[4],6));
        }
        if(pData[2] == (byte)0x90){
            itemAutoOnComfort.setItemIndex(Util.getData(pData[3],0,1));
        }

        if(pData[2] == (byte)0xA0){
            itemParkSenseRadarPark.setItemIndex(Util.getData(pData[3],0));
            itemRearParkSenseRadarBrakingAssist.setItemIndex(Util.getData(pData[3],1));
            itemParkViewBackupCameraActiveGuidelines.setItemIndex(Util.getData(pData[3],2));
            itemParkViewBackupCameraFixedGuidelines.setItemIndex(Util.getData(pData[3],3));
            itemHillStartAssist.setItemIndex(Util.getData(pData[3],4));
            itemBlindSpotAlert.setItemIndex(Util.getData(pData[3],6, 7));
            itemFrontParkSenseVolume.setItemIndex(Util.getData(pData[4],0, 1));
            itemRearParkSenseVolume.setItemIndex(Util.getData(pData[4],2,3));
            itemForwardCollisionWarning.setItemIndex(Util.getData(pData[4],4));
            itemForwardCollisionActiveBraking.setItemIndex(Util.getData(pData[4],5, 6));
            itemBackcarRearMirror.setItemIndex(Util.getData(pData[4],7));
            itemLaneSenseStrength.setItemIndex(Util.getData(pData[5],0,1));
            itemRainSensingAutoWipers.setItemIndex(Util.getData(pData[5],2));
            itemRearRadarAutoParkAssist.setItemIndex(Util.getData(pData[5],3));
            itemAutoParkBrake.setItemIndex(Util.getData(pData[5],4));
            itemLaneSenseWarningEarly.setItemIndex(Util.getData(pData[5],6,7));
            item_0x9D.setItemIndex(Util.getData(pData[5],5));
        }

        if(pData[2] == (byte)0xA1){
            //前方碰撞警告 ForwardCollisionSensitivity 18AEGEA
            itemPaddleShifting.setItemIndex(Util.getData(pData[3],3));
            itemPowerSteering.setItemIndex(Util.getData(pData[3],0, 1));

            if(Util.getData(pData[3],4,5) == 3){
                item_0x9A.setItemIndex(1);
            }else {
                item_0x9A.setItemIndex(0);
            }
            item_0x9B.setItemIndex(Util.getData(pData[4],2,3));
            item_0x9C.setItemIndex(Util.getData(pData[4],0,1));

            itemLaneDepartAlert.setItemIndex(Util.getData(pData[4],6, 7));
            itemLaneDepartAlertVolume.setItemIndex(Util.getData(pData[4],4, 5));
        }

        if(pData[2] == (byte)0xB0){
            itemCompassCalibration.setItemIndex(Util.getData(pData[3],4));
            strCompassOffset[0][0] = ""+Util.getData(pData[4],0, 3);
            itemCompassOffset.setItemDialogStr(strCompassOffset);
        }

        if(pData[2] == (byte)0xC0){
            itemServiceModeAutoParkBrake.setItemIndex(Util.getData(pData[3],1));
        }

        if(pData[2] == (byte)0xD0){
            itemSuspensionUpDownAutoAdjust.setItemIndex(Util.getData(pData[3],0));
            itemSuspensionTyreJack.setItemIndex(Util.getData(pData[3],1));
            itemSuspensionTransportMode.setItemIndex(Util.getData(pData[3],2));
            itemSuspensionTyreCalibrationMode.setItemIndex(Util.getData(pData[3],3));
            itemSuspensionShowInfo.setItemIndex(Util.getData(pData[3],4));
            item_0xD5.setItemIndex(Util.getData(pData[3],5));
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        super.ModeChangCallBack(curMode, arg1);
        byte[] data = new byte[10];
        data[0] = (byte) 0xC0;
        data[1] = 0x08;
        switch (curMode) {
            case AppMode.TUNER:
                data[2] = 0x01;
                data[3] = 0x01;
//                RadioInfo();
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                data[2] = (byte) 0x08;
                break;
            case AppMode.AUX:
                data[2] = (byte) 0x07;
                data[3] = 0x00;
                break;
            case AppMode.BTA2DP:
                data[2] = (byte) 0x0B;
                data[3] = 0x00;
                break;
            case CanDataBaseDecorder.POWER_OFF:
                data[2] = 0x00;
                data[3] = 0x00;
                break;
            default:
                return;
        }
        sendCmdToCan(data, data.length);
    }

    //车辆行驶油耗信息
    ArrayList<ICarInfoItem> myCarInfoList =null;
    @Override
    public ArrayList<ICarInfoItem> getCarInfoList()
    {
        return myCarInfoList;
    }
    ICarInfoItem itemAvailableTrip = new CarInfoItem();
    ICarInfoItem itemCurrentFuelConsumption = new CarInfoItem();
    ICarInfoItem itemTripAAvgFC = new CarInfoItem();
    ICarInfoItem itemTripAAvgSpeed = new CarInfoItem();
    ICarInfoItem itemTripADistance = new CarInfoItem();
    ICarInfoItem itemTripATime = new CarInfoItem();
    ICarInfoItem itemTripBAvgFC = new CarInfoItem();
    ICarInfoItem itemTripBAvgSpeed = new CarInfoItem();
    ICarInfoItem itemTripBDistance = new CarInfoItem();
    ICarInfoItem itemTripBTime = new CarInfoItem();

    private void readCarInfo(byte[] pData){

        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }

        if(pData[2] == 0x01) {
            itemAvailableTrip.setTitle(getStr(R.string.endurance_mileage));
            if(itemUnit.getItemIndex() == 0) {//美制
                itemAvailableTrip.setValue(Util.get2byteToInt(pData[3], pData[4]) + " MP");
            }else{//公制
                itemAvailableTrip.setValue(Util.get2byteToInt(pData[3], pData[4]) + " KM");
            }
            if (!myCarInfoList.contains(itemAvailableTrip)) {
                myCarInfoList.add(itemAvailableTrip);
            }
        }

        if(pData[2] == 0x02) {
            itemCurrentFuelConsumption.setTitle(getStr(R.string.CurConsum));
            if(Util.get2byteToInt(pData[3], pData[4]) == 0xFFFF){
                itemCurrentFuelConsumption.setValue(" -- ");
            }else {
                if(itemFuelConsumption.getItemIndex() == 0) {
                    itemCurrentFuelConsumption.setValue(
                            (pData[3] & 0xFF) + "." + (pData[4] & 0xFF) + "L/100KM");
                }else{
                    itemCurrentFuelConsumption.setValue(
                            (pData[3] & 0xFF) + "." + (pData[4] & 0xFF) + "L/100MP");
                }
            }
            if (!myCarInfoList.contains(itemCurrentFuelConsumption)) {
                myCarInfoList.add(itemCurrentFuelConsumption);
            }
        }

        if(pData[2] == 0x03) {
            itemTripAAvgFC.setTitle("TripA"+ getStr(R.string.AverConsum));
            if(Util.get2byteToInt(pData[3], pData[4]) == 0xFFFF){
                itemTripAAvgFC.setValue(" -- ");
            }else {
                if(itemFuelConsumption.getItemIndex() == 0) {
                    itemTripAAvgFC.setValue(
                            (pData[3] & 0xFF) + "." + (pData[4] & 0xFF) + "L/100KM");
                }else{
                    itemTripAAvgFC.setValue(
                            (pData[3] & 0xFF) + "." + (pData[4] & 0xFF) + "L/100MP");
                }
            }
            if (!myCarInfoList.contains(itemTripAAvgFC)) {
                myCarInfoList.add(itemTripAAvgFC);
            }
        }

        if(pData[2] == 0x04) {
            itemTripAAvgSpeed.setTitle("TripA"+getStr(R.string.avgspeed));
            if(Util.get2byteToInt(pData[3], pData[4]) == 0xFFFF){
                itemTripAAvgSpeed.setValue(" -- ");
            }else {
                if(itemSpeed.getItemIndex() == 0) {
                    itemTripAAvgSpeed.setValue(
                            Util.get2byteToInt(pData[3], pData[4])+ "KM/H");
                }else{
                    itemTripAAvgSpeed.setValue(
                            Util.get2byteToInt(pData[3], pData[4]) + "MP/H");
                }
            }
            if (!myCarInfoList.contains(itemTripAAvgSpeed)) {
                myCarInfoList.add(itemTripAAvgSpeed);
            }
        }

        if(pData[2] == 0x05) {
            itemTripADistance.setTitle("TripA"+getStr(+R.string.driving_distance));
            if(Util.get2byteToInt(pData[3], pData[4]) == 0xFFFF){
                itemTripADistance.setValue(" -- ");
            }else {
                if (itemUnit.getItemIndex() == 0) {//美制
                    itemTripADistance.setValue(
                            String.format("%.1f",Util.get2byteToInt(pData[3], pData[4])*0.1f) + " MP");
                } else {//公制
                    itemTripADistance.setValue(
                            String.format("%.1f",Util.get2byteToInt(pData[3], pData[4])*0.1f)+ " KM");
                }
            }
            if (!myCarInfoList.contains(itemTripADistance)) {
                myCarInfoList.add(itemTripADistance);
            }
        }

        if(pData[2] == 0x06) {
            itemTripATime.setTitle("TripA"+getStr(+R.string.drivingtime));
            itemTripATime.setValue(Util.get2byteToInt(pData[3],pData[4])+"h"+(pData[5]&0xFF)+"min");
            if (!myCarInfoList.contains(itemTripATime)) {
                myCarInfoList.add(itemTripATime);
            }
        }

        if(pData[2] == 0x07) {
            itemTripBAvgFC.setTitle("TripB"+ getStr(R.string.AverConsum));
            if(Util.get2byteToInt(pData[3], pData[4]) == 0xFFFF){
                itemTripBAvgFC.setValue(" -- ");
            }else {
                if(itemFuelConsumption.getItemIndex() == 0) {
                    itemTripBAvgFC.setValue(
                            (pData[3] & 0xFF) + "." + (pData[4] & 0xFF) + "L/100KM");
                }else{
                    itemTripBAvgFC.setValue(
                            (pData[3] & 0xFF) + "." + (pData[4] & 0xFF) + "L/100MP");
                }
            }
            if (!myCarInfoList.contains(itemTripBAvgFC)) {
                myCarInfoList.add(itemTripBAvgFC);
            }
        }

        if(pData[2] == 0x08) {
            itemTripBAvgSpeed.setTitle("TripB"+getStr(R.string.avgspeed));
            if(Util.get2byteToInt(pData[3], pData[4]) == 0xFFFF){
                itemTripBAvgSpeed.setValue(" -- ");
            }else {
                if(itemSpeed.getItemIndex() == 0) {
                    itemTripBAvgSpeed.setValue(
                            Util.get2byteToInt(pData[3], pData[4])+ "KM/H");
                }else{
                    itemTripBAvgSpeed.setValue(
                            Util.get2byteToInt(pData[3], pData[4]) + "MP/H");
                }
            }
            if (!myCarInfoList.contains(itemTripBAvgSpeed)) {
                myCarInfoList.add(itemTripBAvgSpeed);
            }
        }

        if(pData[2] == 0x09) {
            itemTripBDistance.setTitle("TripB"+getStr(+R.string.driving_distance));
            if(Util.get2byteToInt(pData[3], pData[4]) == 0xFFFF){
                itemTripBDistance.setValue(" -- ");
            }else {
                if (itemUnit.getItemIndex() == 0) {//美制
                    itemTripBDistance.setValue(
                            String.format("%.1f",Util.get2byteToInt(pData[3], pData[4])*0.1f) + " MP");
                } else {//公制
                    itemTripBDistance.setValue(
                            String.format("%.1f",Util.get2byteToInt(pData[3], pData[4])*0.1f)+ " KM");
                }
            }
            if (!myCarInfoList.contains(itemTripBDistance)) {
                myCarInfoList.add(itemTripBDistance);
            }
        }

        if(pData[2] == 0x0A) {
            itemTripBTime.setTitle("TripB"+getStr(+R.string.drivingtime));
            itemTripBTime.setValue(Util.get2byteToInt(pData[3],pData[4])+"h"+(pData[5]&0xFF)+"min");
            if (!myCarInfoList.contains(itemTripBTime)) {
                myCarInfoList.add(itemTripBTime);
            }
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    // 功放控制
    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[4];
            data[0] = (byte) 0x84;
            data[1] = (byte) 0x02;
            switch (v.getId()) {
                case R.id.btn_reset_eq:
                    data[2] = 0x08;
                    data[3] = (byte) 0xAA;
                    break;
                case R.id.btn_treb_add:
                    if(mEqDataInfo.m_bTre < 0x13) {
                        mEqDataInfo.m_bTre++;
                    }
                    data[2] = 0x06;
                    data[3] = mEqDataInfo.m_bTre;
                    break;
                case R.id.btn_treb_sub:
                    if(mEqDataInfo.m_bTre > 0x01) {
                        mEqDataInfo.m_bTre--;
                    }
                    data[2] = 0x06;
                    data[3] = mEqDataInfo.m_bTre;
                    break;
                case R.id.btn_mid_add:
                    if(mEqDataInfo.m_bMid < 0x13) {
                        mEqDataInfo.m_bMid++;
                    }
                    data[2] = 0x07;
                    data[3] = mEqDataInfo.m_bMid;
                    break;
                case R.id.btn_mid_sub:
                    if(mEqDataInfo.m_bMid > 0x01) {
                        mEqDataInfo.m_bMid--;
                    }
                    data[2] = 0x07;
                    data[3] = mEqDataInfo.m_bMid;
                    break;
                case R.id.btn_bass_add:
                    if(mEqDataInfo.m_bBass < 0x13) {
                        mEqDataInfo.m_bBass++;
                    }
                    data[2] = 0x05;
                    data[3] = mEqDataInfo.m_bBass;
                    break;
                case R.id.btn_bass_sub:
                    if(mEqDataInfo.m_bBass > 0x01) {
                        mEqDataInfo.m_bBass--;
                    }
                    data[2] = 0x05;
                    data[3] = mEqDataInfo.m_bBass;
                    break;
                case R.id.btn_balance_left:
                    if(mEqDataInfo.m_bBal > 0) {
                        mEqDataInfo.m_bBal--;
                    }
                    data[2] = 0x04;
                    data[3] = (byte) (mEqDataInfo.m_bBal+1);
                    break;
                case R.id.btn_balance_right:
                    if(mEqDataInfo.m_bBal < 18) {
                        mEqDataInfo.m_bBal++;
                    }
                    data[2] = 0x04;
                    data[3] = (byte) (mEqDataInfo.m_bBal+1);
                    break;
                case R.id.btn_balance_down:
                    if(mEqDataInfo.m_bFad < 18) {
                        mEqDataInfo.m_bFad++;
                    }
                    data[2] = 0x03;
                    data[3] = (byte) (mEqDataInfo.m_bFad+1);
                    break;
                case R.id.btn_balance_up:
                    if(mEqDataInfo.m_bFad > 0) {
                        mEqDataInfo.m_bFad--;
                    }
                    data[2] = 0x03;
                    data[3] = (byte) (mEqDataInfo.m_bFad+1);
                    break;
                case R.id.btn_vol_add:
                    if(mEqDataInfo.m_bCurrVol < 38) {
                        mEqDataInfo.m_bCurrVol=(byte) (mEqDataInfo.m_bCurrVol+1);
                    }
                    data[2] = 0x02;
                    data[3]= mEqDataInfo.m_bCurrVol;
                    break;
                case R.id.btn_vol_sub:
                    if(mEqDataInfo.m_bCurrVol > 0) {
                        mEqDataInfo.m_bCurrVol=(byte) (mEqDataInfo.m_bCurrVol-1);
                    }
                    if(mEqDataInfo.m_bCurrVol<=0) {
                        mEqDataInfo.m_bCurrVol=0;
                    }
                    data[2] = 0x02;
                    data[3]= mEqDataInfo.m_bCurrVol;
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = 0x0A;
                    if(mEqDataInfo.m_bSurroundSound==0) {
                        data[3] = 0x01;
                    }else {
                        data[3] = 0x00;
                    }
                    break;
                case R.id.tv_on_off_temp:
                    data[2] = 0x01;
                    if(mEqDataInfo.m_bOnOffTemp==0) {
                        data[3] = 0x01;
                    }else {
                        data[3] = 0x00;
                    }
                    break;
                case R.id.btn_speed_add:
                    if (mEqDataInfo.m_bSpeedOfLinkage <3) {
                        mEqDataInfo.m_bSpeedOfLinkage++;
                    }
                    data[2] = 0x09;
                    data[3] = mEqDataInfo.m_bSpeedOfLinkage;
                    break;
                case R.id.btn_speed_sub:
                    if (mEqDataInfo.m_bSpeedOfLinkage > 0) {
                        mEqDataInfo.m_bSpeedOfLinkage--;
                    }
                    data[2] = 0x09;
                    data[3] = mEqDataInfo.m_bSpeedOfLinkage;
                    break;
                default:
                    break;
            }
            sendCmdToCan(data, data.length);
            mCanbusData.setRefreshType(CanBaseData.CanEQType);
            NotifyUI(mCanbusData, 1);
        }
    }

    @Override
    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    private void readEQInfo(byte[] pData){
        mEqDataInfo.m_bOnOffTemp = (byte) Util.getData(pData[2], 0);
        mEqDataInfo.m_bCurrVol = pData[3];
        mEqDataInfo.m_bFad = (byte) (pData[4]-1);
        mEqDataInfo.m_bBal = (byte) (pData[5]-1);
        mEqDataInfo.m_bBass = pData[6];
        mEqDataInfo.m_bTre = pData[7];
        mEqDataInfo.m_bMid = pData[8];
        mEqDataInfo.m_bOnOffTemp = (byte) Util.getData(pData[2], 0);//功放开关，不是"是否有功放"
        mEqDataInfo.m_bSurroundSound = (byte) Util.getData(pData[9], 6);
        int speedOfLinkage = (byte) Util.getData(pData[9], 0, 3);
        if(speedOfLinkage == 0){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_gm_close;
        }else if(speedOfLinkage == 1){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.golf_one;
        }else if(speedOfLinkage == 2){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.golf_two;
        }else if(speedOfLinkage == 3){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.golf_three;
        }
        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void readCDInfo(byte[] pData){
        if(pData[0] == 0x42) {
            mCanbusData.cdState = pData[2] & 0xFF;
            mCanbusData.repeatMode = Util.getData(pData[3], 0);
            mCanbusData.randomMode = Util.getData(pData[3], 1);
        }
        if(pData[0] == 0x43) {
            mCanbusData.currTrack = Util.get2byteToInt(pData[2], pData[3]);
            mCanbusData.totalTrack = Util.get2byteToInt(pData[10], pData[11]);
            mCanbusData.totalTimeHour = pData[4] & 0xFF;
            mCanbusData.totalTimeMin = pData[5] & 0xFF;
            mCanbusData.totalTimeSec = pData[6] & 0xFF;
            mCanbusData.currTimeHour = pData[7] & 0xFF;
            mCanbusData.currTimeMin = pData[8] & 0xFF;
            mCanbusData.currTimeSec = pData[9] & 0xFF;
        }
        if(pData[0] == 0x44){
            mCanbusData.textType = pData[2]&0xFF;
            mCanbusData.trackNum = Util.get2byteToInt(pData[4], pData[5]);
            if(pData[1] <= 4){
                return;
            }
            int length = pData[1]-4;
            byte[] data = new byte[length];
            for(int i=0; i<length; i++){
                data[i] = pData[i+6];
            }
            String text = "";
            try {
                if(pData[3] == 0x01){
                    text = new String(data, "ISO-8859-1");
                }else if(pData[3] == 0x02){
                    text = new String(data, "GB2312");
                }else if(pData[3] == 0x10){
                    text = new String(data, "UTF-16LE");
                }else if(pData[3] == 0x11){
                    text = new String(data, "UTF-16BE");
                }
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            if(text.trim().length() > 0){
               mCanbusData.textContent = text;
            }
        }

        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);
        if(AccOn==1){
            //int value_type= Settings.System.getInt(mServiceContext.getContentResolver(),key_jp_car_type,0);
           // sendCarType(value_type);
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
}
