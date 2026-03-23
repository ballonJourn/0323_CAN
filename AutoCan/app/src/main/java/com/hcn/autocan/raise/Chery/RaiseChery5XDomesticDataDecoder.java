package com.hcn.autocan.raise.Chery;

import static android.carsource.McuConstant.K_BACKLIGHT;

import android.app.TimePickerDialog;
import android.carsource.McuManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Handler;
import android.os.LocaleList;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.telephony.TelephonyManager;
import android.text.format.Time;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TimePicker;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanMessageWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.FrontRadarWindow;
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
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * @Author yuhaifeng
 * @Describe 新增 5X国内版的定制车型，单独处理，否则翻译会乱，命名会比较乱
 */

public class RaiseChery5XDomesticDataDecoder extends CanDataBaseDecorder{

    private String TAG="RaiseCheryArrizoGXDataDecoder_";
    RaiseCheryCanData mCandata = null;
    private RadarOnClick mRadarOnClick = null;
    private String strDeviceId;
    private String strVersion;

    int[][] CheryMenuItemData_NO_PAR = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir}
    };

    private IAir air_obj;
    protected CanAirWindowDisp mAirView = null;
    private FrontRadarWindow mFrontRadarView = null;
    private AudioManager audioManager;
    SharedPreferencesUtil mSharedPreferencesUtil = null;
    McuManager mcuManager = null;

    CanMessageWindow nCanMessageWindow = null;
    private int mDriveMode = 0x01;


    int[] VISIBLE_ID_RUIHU5X = {
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_air_off_on,
            R.id.air_set_max_front,
            R.id.air_set_ac,
            R.id.air_set_cycle_btn,
            R.id.air_set_chery_front_heat,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
    };

    int[] INVISIBLE_ID_RUIHU5X = {
            R.id.air_set_wind_up,
            R.id.air_set_ac_max,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_dual,
            R.id.air_set_auto,
    };
    private SoundHelper soundHelper;
    private boolean isOpenLightDelay = false;
    private boolean isAirBlowerDelay = false;
    private boolean isAirBlowerAheadOn = false;
    private boolean isWelcomeLight = false;
    private boolean isSmartKey = false;
    private Context mContext = null;
    String strSettingLang = "";
    String CurrentSettingLang = "";
    public RaiseChery5XDomesticDataDecoder(Context mContext) {
        super(mContext);
        this.mContext = mContext;
        air_obj = new AIR();
        air_obj.setVisibleID(VISIBLE_ID_RUIHU5X);
        air_obj.setInvisibleID(INVISIBLE_ID_RUIHU5X);
        air_obj.setAirWindModeType(1);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mDoorView = new CanDoorWindow(R.layout.door_layout);
        nCanMessageWindow = new CanMessageWindow(R.layout.can_tip_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mCandata = new RaiseCheryCanData();

        strSettingLang = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "system_locales");
        if(strSettingLang == null || strSettingLang.length() == 0){
            CurrentSettingLang = "";
        }else {
            CurrentSettingLang = strSettingLang;
        }
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();
        SystemInfo.getInstance().setHasAtmosphereLamp(false);

        final TelephonyManager tm = (TelephonyManager) mServiceContext.getSystemService(Context.TELEPHONY_SERVICE);
        strDeviceId = tm.getDeviceId();

        audioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        mcuManager = McuManager.getsInstance();

//        // 奇瑞 瑞虎5x定制车型安空调面板无声音需要主机发声
//        // 创建 SoundHelper 实例并加载音频文件
        // 20250401 前装回复 空调板不需要主机发声屏蔽此功能
//        soundHelper = new SoundHelper(mServiceContext, R.raw.chery_air_sound);
    }

    public void sendCarType() {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic){
            sendStringCmd("EE020412");
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24Ruihu5X){
            sendStringCmd("EE020416");
        }

    }
    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        byte[] data = new byte[3];
        data[0] = (byte) 0x81;
        data[1] = (byte) 0x01;
        data[2] = (byte) 0x01;
        sendCmdToCan(data, data.length);

        sendStringCmd("90023000");
        sendStringCmd("90024000");

        for(int i=0;i<3;i++) {
            sendStringCmd("C6020501");
        }
        Handler handler = new Handler(Looper.getMainLooper());

        sendVersioninfo();
        //第二遍发送
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                sendVersioninfo();
            }
        }, 450);  // 延迟450毫秒

        Settings.System.putInt(mServiceContext.getContentResolver(),KEY_CAR_SPEED_VALUE,0);
    }


    private void sendVersioninfo() {

        Handler handler = new Handler(Looper.getMainLooper());
        // 执行第一个方法
        sendECUSystemCode();

        // 延迟50毫秒后执行第二个方法
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                sendECUSoftCode();
            }
        }, 50);

        // 延迟100毫秒后执行第三个方法
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                sendECUCode();
            }
        }, 100);

        // 延迟150毫秒后执行第四个方法
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                sendSupplierCode();
            }
        }, 150);

        // 延迟200毫秒后执行第五个方法
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                sendPartNumber();
            }
        }, 200);

        // 延迟250毫秒后执行第六个方法
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                sendBrightNess();
            }
        }, 250);

        // 延迟300毫秒后执行第七个方法
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                sendDeviceId();
            }
        }, 300);

        // 延迟350毫秒后执行第八个方法
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                sendRadioStatus();
            }
        }, 350);

        // 延迟400毫秒后执行第九个方法
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                sendErrorCode();
            }
        }, 400);
    }


    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if(mCandata == null) {
            mCandata = new RaiseCheryCanData();
        }
        return mCandata;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if(canActivity == null){
            return ;
        }
        if(imageID == R.drawable.can_setting){
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if(imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        return CheryMenuItemData_NO_PAR;
    }

    private byte [] airArr=null;
    private boolean is_left_turn;
    private boolean is_right_turn;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch(pData[0] & 0xff){
            case 0x10:
                ReadTempInfo(pData, size);
                break;
            case 0x20:
                if(pData[2]==0x20||pData[2]==0x21 || pData[2] == 0x40){
                    if(pData[2]==0x20){
                        //售后20220121 旋钮旋多，会多上报多组数据，但pdata[3] 都是1
                        //2E 20 02 21 01 BB
                        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24Ruihu5X){
                            goToOffset(1, OpandoraKeyIndex.KEY_VOL_DEC);
                        }else {
                            goToOffset(1, OpandoraKeyIndex.KEY_VOL_ADD);
                        }
                    }

                    if(pData[2]==0x21){
                        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic
                                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24Ruihu5X){
                            goToOffset(1, OpandoraKeyIndex.KEY_VOL_ADD);
                        }else {
                            goToOffset(1,OpandoraKeyIndex.KEY_VOL_DEC);
                        }
                    }


//                    //空调面板按键按下 主机播放声音
                    // 20250401 前装回复 空调板不需要主机发声屏蔽此功能
//                    if (pData[2] == 0x40){
//                        soundHelper.playSound();
//                    }

                    return false;
                }
                readSwcKeyInfo(pData, size);
                break;
            case 0x21:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCandata.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCandata, pData[1]);
                break;
            case 0x22:
                readRearRadarInfo(pData, size);
                break;
            case 0x23:
                ReadFrontRadarInfo(pData, size);
                break;
            case 0x24:
                readBasicInfo(pData, size);
                break;
            case 0x29:
                readAngleInfo(pData, size);
                break;
            case 0x30:
                readVersionInfo(pData, size);
                break;
            case 0x40:
            case 0x41:
                ReadSettingInfo(pData, size);
                break;
            case 0x50:
                readDriveMode(pData,size);
                break;
            case 0x60:
                if( (pData[7] & 0xff) % 3 == 0) {
                    readTimeInfo(pData, size);
                }
                break;
            case (byte)0x4A: //uds检测
                readUdsCmd(pData,size);
                break;
            case 0xA6:
                readTimeInfo_0xA6(pData,size);
                break;
            case 0x7D:
                readCarInfo(pData, size);
                break;
            default:
                break;
        }
        return false;
    }

    @Override
    public void RequestEvery200ms() {
        // TODO Auto-generated method stub
        if (!isSameSpeed) {
            isSameSpeed = true;
            Settings.System.putInt(mServiceContext.getContentResolver(), KEY_CAR_SPEED_VALUE, carSpeed);
        }
    }

    private static final String KEY_CAR_SPEED_VALUE = "car_speed_value";
    private int carSpeed = 0;
    private boolean isSameSpeed = true;
    private void readCarInfo(byte[] pData, int size){
        if(pData[2]==0x03){
            int speed = Util.get2byteToInt(pData[4],pData[3]) / 100;
            if(speed != carSpeed){
                carSpeed = speed;
                isSameSpeed = false;
            }
        }
    }

    private void readTimeInfo(byte[] pData,int size){
        int hour = (pData[5] & 0xff);
        int minute = (pData[6] & 0xff);
        setSystemTime(hour,minute);
    }

    private void readTimeInfo_0xA6(byte[] pData,int size){
        int hour = Util.getData(pData[5],0,6);
        int minute = (pData[6] & 0xff);
        setSystemTime(hour,minute);
    }

    private void setSystemTime(int hour, int minute){
        Calendar mCalendar = Calendar.getInstance();
        mCalendar.set(Calendar.HOUR_OF_DAY,hour);
        mCalendar.set(Calendar.MINUTE, minute);
        long timeMills = mCalendar.getTimeInMillis();
        SystemClock.setCurrentTimeMillis(timeMills);
    }

    private void readDriveMode(byte[] pData,int size){
        if( (pData[2] & 0xff) != 0x01 && (pData[2] & 0xff) != 0x02){
            return;
        }
        if( (pData[2] & 0xff) != mDriveMode ){
            mDriveMode = (pData[2] & 0xff);
            if(mDriveMode == 1) {
                nCanMessageWindow.strWarning = getStr(R.string.hw_jh_drive_mode) + getStr(R.string.mode_2);
            }else if(mDriveMode == 2){
                nCanMessageWindow.strWarning = getStr(R.string.hw_jh_drive_mode) + getStr(R.string.mode_1);
            }
            nCanMessageWindow.RefreshWithoutTimeout();
        }
    }

    @Override
    public void handleSWCPress(int keycode) {

    }

    private boolean isGetRepose = false;
    private final String ACTION_VOLUMD_CHANGE_AUTO = "android.intent.action.VolumdChangeAuto";
    private final String AUTO_KEY_VOLUMD_CHANGE_INDEX = "autokey.VolumdChangeIndex";
    private boolean isHasAutoLock = true;
    private boolean isHasMorror = true;
    private boolean isHasWelcomeLight = true;
    private boolean isHaskeyLock = true;
    private void readUdsCmd(byte[] pData, int size){
        if( (pData[2] & 0xff) == 0x01
        || (pData[2] & 0xff) == 0x18 && (pData[3] & 0xff) == 0x03 ){ //重启
            reBoot();
        }else if( (pData[2] & 0xff) == 0x15 && (pData[3] & 0xff) == 0x03){
            PerformSWCKey(OpandoraKeyIndex.KEY_POWER);
        }else if( (pData[2] & 0xff) == 0x16 && (pData[3] & 0xff) == 0x03){
            int index = pData[4] & 0xFF;
            AudioManager mAudioManager = (AudioManager) mServiceContext.getSystemService(Context.AUDIO_SERVICE);
            mAudioManager.setStreamVolume(AudioManager.STREAM_MUSIC, index, 0);
            mServiceContext.sendBroadcast(new Intent(ACTION_VOLUMD_CHANGE_AUTO).putExtra(AUTO_KEY_VOLUMD_CHANGE_INDEX, index));
        }else if( (pData[2] & 0xff) == 0x11 && (pData[3] & 0xff) == 0x03){
            if( (pData[4] & 0xff) == 0x02){
                Util.setAudioBalance(0,0,0,0);
            }else if( (pData[4] & 0xff) == 0x01){
                Util.setAudioBalance(10,0,0,0);
            }
        } else if( (pData[2] & 0xff) == 0x12 && (pData[3] & 0xff) == 0x03){
            if( (pData[4] & 0xff) == 0x02){
                Util.setAudioBalance(0,0,0,0);
            }else if( (pData[4] & 0xff) == 0x01){
                Util.setAudioBalance(0,10,0,0);
            }
        } else if( (pData[2] & 0xff) == 0x13 && (pData[3] & 0xff) == 0x03){
            if( (pData[4] & 0xff) == 0x02){
                Util.setAudioBalance(0,0,0,0);
            }else if( (pData[4] & 0xff) == 0x01){
                Util.setAudioBalance(0,0,10,0);
            }
        } else if( (pData[2] & 0xff) == 0x14 && (pData[3] & 0xff) == 0x03){
            if( (pData[4] & 0xff) == 0x02){
                Util.setAudioBalance(0,0,0,0);
            }else if( (pData[4] & 0xff) == 0x01){
                Util.setAudioBalance(0,0,0,10);
            }
        } else if((pData[2] & 0xff) == 0x17 && (pData[3] & 0xff) == 0x03){
            PerformSWCKey(OpandoraKeyIndex.KEY_BAND);
            PerformSWCKey(OpandoraKeyIndex.KEY_SCAN);
        } else if((pData[2] & 0xff) == 0xff){
            if( (pData[3] & 0xff) == 0x01){
                sendPartNumber();
            }else if(((pData[3] & 0xff) == 0x02)){
                sendSupplierCode();
            }else if((pData[3] & 0xff) == 0x03){
                sendECUCode();
            }else if((pData[3] & 0xff) == 0x04){
                sendECUSoftCode();
            }else if((pData[3] & 0xff) == 0x05){
                sendECUSystemCode();
            }else if((pData[3] & 0xff) == 0x09){
                sendDeviceId();
            }else if((pData[3] & 0xff) == 0x0A){
                sendRadioStatus();
            }else if((pData[3] & 0xff) == 0xAA){
                sendErrorCode();
            }else if((pData[3] & 0xff) == 0xFF){
                sendVersioninfo();
            }
        }else if((pData[2] & 0xff) == 0x16){
            if( (pData[3] & 0xff) == 0x03){
                if((pData[4] & 0xff) <= 40 ) {
                    setSystemVolume((pData[4] & 0xff));
                }
            }
        }else if((pData[2] & 0xff) == 0xEA){
            isGetRepose = true;
            switchLanguage(Util.getData(pData[5],0,4));

            if(item_auto_lock != null){
                isHasAutoLock = Util.getData(pData[7],1) == 1;
                item_auto_lock.setVisible(Util.getData(pData[7],1) == 1);
            }

            /*
            if( item_rearview_morror_fold != null){
                isHasMorror = Util.getData(pData[7],2) == 1;
                item_rearview_morror_fold.setVisible(Util.getData(pData[7],2) == 1);
            }*/

            initSetting();
            mCandata.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCandata, 0);
        }else if((pData[2] & 0xff) == 0xF0){
            isGetRepose = true;
            if( (pData[3] & 0xff) == 0x02 ){

                if(item_welcome_light != null){
                    isHasWelcomeLight = Util.getData(pData[5],3) == 1;
                    item_welcome_light.setVisible(Util.getData(pData[5],3) == 1);
                }

                if( item_keyLock != null ){
                    isHaskeyLock = Util.getData(pData[5],4) == 1;
                    item_keyLock.setVisible(Util.getData(pData[5],4) == 1);
                }

                initSetting();
                mCandata.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCandata, 0);
            }
        }
    }

    private void switchLanguage(int data){
        String strLocaleL;
        String curCurrent = CurrentSettingLang;
        switch (data){
            case 0x00:
                strLocaleL = "zh-Hans-CN";
                break;
            case 0x01:
                strLocaleL = "en-US";
                break;
            case 0x02:
                strLocaleL = "ru-RU";
                break;
            case 0x03:
                strLocaleL = "ar-AE";
                break;
            case 0x04:
                strLocaleL = "pt-PT";
                break;
            case 0x05:
                strLocaleL = "fa";
                break;
            case 0x06:
                strLocaleL = "es";
                break;
            case 0x07:
                strLocaleL = "it";
                break;
            case 0x08:
                strLocaleL = "tur";
                break;
            case 0x09:
                strLocaleL = "UA";
                break;
            default:
                strLocaleL = "zh-Hans-CN";
                break;
        }
        String strLang = getSystemLanguageStr(strLocaleL);
        if(!curCurrent.equals(strLang)) {
            LocaleList local_lists = LocaleList.forLanguageTags(strLang);
            Util.setLanguage(local_lists);
            Settings.System.putString(mServiceContext.getContentResolver(),
                    "system_locales", CurrentSettingLang);
        }
    }

    private String getSystemLanguageStr(String language){

        //如果获取的默认设置为空的，由于配置人员失误忘记配置的情况
        if(CurrentSettingLang == null || CurrentSettingLang.length() == 0){
            CurrentSettingLang += language + ",";
            return CurrentSettingLang;
        }

        //如果写入的跟第一个语言是一样的就直接返回，无需修改
        if( language.equals(CurrentSettingLang.split(",")[0])){
            return CurrentSettingLang;
        }
        //如果当前列表包含这个语言，直接把字符串删除，放到第一位
        if(CurrentSettingLang.contains(language)){
            CurrentSettingLang = CurrentSettingLang.replace("," + language,"");
            CurrentSettingLang = language + "," + CurrentSettingLang;
            return CurrentSettingLang;
        }else {
            //如果没有包含先把语言加到第一位
            //其次语言种类超过四种，就把不是设置里面的语言删除
            CurrentSettingLang = language + "," + CurrentSettingLang;
            if(CurrentSettingLang.split(",").length > 4){
                String[] strArr = CurrentSettingLang.split(",");
                //如果配置列表为空的情况下，超过四个语言直接去掉最后的
                //一般不是配置失误不会为空，防止配置为空导致的闪退问题
                if(strSettingLang == null || strSettingLang.length() == 0){
                    CurrentSettingLang = CurrentSettingLang.replace("," + strArr[4], "");
                }else {
                    for(int i = 1;i < strArr.length;i++){
                        if(!strSettingLang.contains(strArr[i])) {
                            CurrentSettingLang = CurrentSettingLang.replace("," + strArr[i], "");
                        }
                    }
                }
            }
            return CurrentSettingLang;
        }
    }

    private void reBoot() {
        try {
            Intent i = new Intent(Intent.ACTION_REBOOT);
            i.putExtra("nowait", 1);
            i.putExtra("interval", 1);
            i.putExtra("window", 0);
            mServiceContext.sendBroadcast(i);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 捷途 通过转向判断切全景逻辑：转向灯是 开关 开关 状态持续发送给主机。主机接收到关不能马上退出，而是延时五秒才退出。
     *
     */
    private final int CLOSE_360=1;
    Handler handler360=new Handler(){
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch(msg.what){
                case CLOSE_360:
                    sendStringCmd("A70110");
                    handle360Video(false);
                    break;
            }
        }
    };

    public void handleSWCPress(byte[] pData) {
        if(mCurrentSWCKeyCode != 0
                ||mbSWCLongPress==true){
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (pData[2]) {
            case 0x01:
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
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x10:
                if(Util.isPort()) {
                    Util.goToBand(mServiceContext);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                }
                break;
            case 0x11:
                if(Util.isPort()) {
                    Util.goToBand(mServiceContext);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                }
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
                break;
            case 0x19://set
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x20:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x24:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x25:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x26:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x27://Link
                Util.JumpToApp(mContext,"net.easyconn","net.easyconn.ui.StandMainActivity"); //跳转到亿连
                break;
            case 0x28:
                if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
                        BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }
                break;
            case 0x29:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x2A:  //DISP
                mCurrentSWCKeyCode =  K_BACKLIGHT;
                break;
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x2E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x2F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
        if (mCurrentSWCKeyCode == 0
                || this.press_type != release_type) {
            return;
        }

        if (!mbSWCLongPress) {
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic
                    ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24Ruihu5X) {
                PerformSWCKey(mCurrentSWCKeyCode);
            }else {
                if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
                } else {
                    PerformSWCKey(mCurrentSWCKeyCode);
                }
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
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }


    String old_title="";
    String old_artist="";
    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
                             int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
                             String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if (mTitle != null) {
            if (mTitle.length() > 23) {
                mTitle = mTitle.substring(0, 22) + "...";
            }
        }
        int length_title = 0;
        try {
            length_title = mTitle.getBytes("UTF-8").length;

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        byte[] title_arr = new byte[length_title + 3];
        for (int index = 0; index < title_arr.length; index++) {
            title_arr[index] = (byte) 0x00;
        }
        title_arr[0] = (byte) 0x70;
        title_arr[1] = (byte) (length_title + 1);
        title_arr[2] = 0x12;
        if(!old_title.equals(mTitle)&&mTitle!=null) {
            Log.i(TAG,"length_title arr "+length_title);
            Log.i(TAG,"title length  "+mTitle.length());
            sendSrcCmdByCharSet(title_arr, mTitle, 3, "UTF-8");
        }
        old_title=mTitle;
        title_arr = null;

        int len_atist = 0;
        if (mArtist != null) {
            if (mArtist.length() > 23) {
                mArtist = mArtist.substring(0, 22) + "...";
            }
        }
        try {
            len_atist = mArtist.getBytes("UTF-8").length;

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        byte[] mArtistArr = new byte[len_atist + 3];
        for (int index = 0; index < mArtistArr.length; index++) {
            mArtistArr[index] = (byte) 0x00;
        }
        mArtistArr[0] = (byte) 0x71;
        mArtistArr[1] = (byte) (len_atist + 1);
        mArtistArr[2] = 0x12;

        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if(!old_artist.equals(mArtist)&&mArtist!=null) {
            Log.i(TAG,"mArtist   "+mArtist);
            sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "UTF-8");
        }
        old_artist=mArtist;
        mArtistArr = null;
    }

    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        byte[] pData = new byte[10];
        String sendData = null;
        if(RadioInfoData.RadioInfo_band == 0){//FM1
            pData[4] = 0x01;
            if(RadioInfoData.RadioInfo_Freq >= 10000){
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
            }else{
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        }else if(RadioInfoData.RadioInfo_band == 1){//FM2
            pData[4] = 0x02;
            if(RadioInfoData.RadioInfo_Freq >= 10000){
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
            }else{
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        }else if(RadioInfoData.RadioInfo_band == 2){//FM3
            pData[4] = 0x03;
            if(RadioInfoData.RadioInfo_Freq >= 10000){
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
            }else{
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        }else if(RadioInfoData.RadioInfo_band == 3){//AM1
            pData[4] = 0x11;
            sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
        }else if(RadioInfoData.RadioInfo_band == 4){//AM2
            pData[4] = 0x12;
            sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
        }

        pData[0] = (byte) 0xC0;
        pData[1] = (byte) 0x08;
        pData[2] = (byte) 0x01;
        pData[3] = (byte) 0x01;

        pData[5] = (byte) (RadioInfoData.RadioInfo_Freq &0xFF);
        pData[6] = (byte) ((RadioInfoData.RadioInfo_Freq >> 8)&0xFF);
        pData[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
        pData[8] = 0x00;
        pData[9] = 0x00;

        if (mCurMode == AppMode.TUNER) {
            sendCmdToCan(pData, pData.length);
        }
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21ANTEQ1){
            //仪表音量显示信息
            return;
        }
        if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual){
            if(vol >= 0 && vol <= 28){
                byte[] volData = new byte[3];
                volData[0] = (byte) 0xC4;
                volData[1] = (byte) 0x01;
                volData[2] = (byte) vol;
                sendCmdToCan(volData, 3);
            }
        }else {
            if(vol >= 0 && vol <= 31){
                byte[] volData = new byte[3];
                volData[0] = (byte) 0xC4;
                volData[1] = (byte) 0x01;
                volData[2] = (byte) vol;
                sendCmdToCan(volData, 3);
            }
        }
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    private int preMinute = -1;
    Time time = null;
    int oldErrorData = -1;
    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        time=new Time();
        time.setToNow();
        byte[] srcCmd = new byte[8];
        srcCmd[0] = (byte) 0xB6;
        srcCmd[1] = (byte) 0x06;
        srcCmd[2] = (byte) (time.year - 2000);
        srcCmd[3] = (byte) (time.month + 1);
        srcCmd[4] = (byte) time.monthDay;
        srcCmd[5] = (byte) time.hour;
        srcCmd[6] = (byte) time.minute;
        srcCmd[7] = (byte) time.second;
        sendCmdToCan(srcCmd, srcCmd.length);

        if( time.second%5==0){
            sendCarType();
            if(!isGetRepose) {
                sendStringCmd("90014A"); //一直发送直到回复 0xEA
            }

            byte[] cmdData = new byte[6];
            cmdData[0] = (byte) 0x5A;
            cmdData[1] = (byte) 0x04;
            cmdData[2] = (byte) 0xAA;


            float voltage = Util.getVoltage();
            if(voltage < 6.0f){
                cmdData[3] = (byte) 0x80;
            }else if(voltage > 16.5f){
                cmdData[3] = (byte) 0x40;
            }else if (voltage >= 6.0f && voltage <= 16.0f){
                cmdData[3] = (byte) 0x00;
            }
            cmdData[4] = (byte) 0x00;
            cmdData[5] = (byte) 0x00;
            if (oldErrorData != (cmdData[3]&0xff)){
                sendCmdToCan(cmdData,cmdData.length);
                oldErrorData = (cmdData[3]&0xff);
            }
        }
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21ANTEQ1){
            //媒体源信息
            return;
        }
        byte[] pData = new byte[10];
        pData[0] = (byte) 0xC0;
        pData[1] = (byte)0x08;
        switch (mCurMode) {
            case AppMode.TUNER:
                RadioInfo();
                return;
            case AppMode.MUSIC:
            case AppMode.VIDEO://usb
                pData[2] = 0x08;
                break;
            case AppMode.DVD:
                break;
            case AppMode.NAVI:
                break;
            case AppMode.AUX:
                pData[2] = 0x07;
                break;
            case AppMode.FRONT_AUX:
                break;
            case AppMode.TV:
                break;
            case AppMode.BTA2DP:
                pData[2] = 0x0B;
                break;
            case AppMode.BTHFP:
                break;
            case AppMode.IPOD:
                pData[2] = 0x06;
                break;
            case CanDataBaseDecorder.POWER_OFF:
                pData[2] = 0x00;
                break;
            default:
                return;
        }
        for(int i=3; i<10; i++){
            pData[i] = 0;
        }
        sendCmdToCan(pData, pData.length);
    }



    private int old_state;
    @SuppressWarnings("deprecation")
    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type);
        Log.i(TAG,"BtInfo "+BTinfo2.bt_status);
//        if(type == 4){
        String text = BTinfo.mBTCALLNumber;
        int len = 0;
        if(text != null) {
            len = text.getBytes().length;
        }
        byte[] phoneState = new byte[5+len];
        phoneState[0] = (byte)0xC5;
        phoneState[1] = (byte) (len+2);//checksum remove
        switch(BTinfo2.bt_status){
            case BTinfo2.CALL_STATE_FREE:
                phoneState[2] = (byte)0x00;
                if(mInCallThread != null){
                    isInCall = false;
                    mInCallTime = 0;
                    mInCallThread = null;
                }
                break;
            case BTinfo2.CALL_STATE_RINGING:
                phoneState[2] = (byte)0x01;
                break;
            case BTinfo2.CALL_STATE_DIALING:
                phoneState[2] = (byte)0x03;
                break;
            case BTinfo2.CALL_STATE_INCALL:
                if(mInCallThread == null) {
                    phoneState[2] = (byte) 0x02;
                    mInCallThread = new InCallTimeThread();
                    isInCall = true;
                    mInCallThread.start();
                }
                break;
            //default:
            //    phoneState[2] = (byte)0x00;
            //    break;
        }
        phoneState[3] = 0x01;

        if(len != 0){
            for(int i =0; i< len; i++){
                phoneState[4+i] = text.getBytes()[i];
            }
        }

        if(old_state != BTinfo2.bt_status ) {
            sendCmdToCan(phoneState, phoneState.length);
        }
        old_state = BTinfo2.bt_status;


    }
    private byte [] phoneArr=null;

    Thread mInCallThread = null;
    long mInCallTime = 0;
    boolean isInCall = false;
    private class InCallTimeThread extends Thread{
        @Override
        public void run() {
            // TODO Auto-generated method stub
            super.run();
            while(isInCall){
                byte[] data = new byte[6];
                data[0] = (byte) 0xC3;
                data[1] = (byte) 0x04;
                data[2] = (byte) (mInCallTime % 60);
                data[3] = (byte) ((mInCallTime/60) % 60);
                data[4] = (byte) ((mInCallTime/3600) % 24);
                data[5] = (byte) ((mInCallTime/3600) / 24);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();

                }
                sendCmdToCan(data, data.length);
                mInCallTime ++;
            }
        }
    }

    /**========private method =================*/

    private void readSwcKeyInfo(byte[] pData, int size){
        if((pData[2]&0xff) == 0x2C) {   //TUNE+旋钮
            goToOffset(1, OpandoraKeyIndex.KEY_SEEK_DOWN);
        }else if((pData[2]&0xff) == 0x2D) {
            goToOffset(1, OpandoraKeyIndex.KEY_SEEK_UP);
        }else {

            release_type = 1;
            if ((pData[3] & 0xff) == 1) {
                press_type = 1;
                handleSWCPress(pData);
            } else if ((pData[3] & 0xff) == 0) {
                handleSWCRelease(mCurrentSWCKeyCode);
            }

        }
    }

    private void ReadAirInfo(byte[] pData, int size) {
        if (1 == Util.getData(pData[2], 7, 7)) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }
        air_obj.AC(Util.getData(pData[2],6,6));
        if (Util.getData(pData[2], 4, 5) == 0) {
            air_obj.cycleMode(2);
        } else {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2],3,3));
        air_obj.dual(Util.getData(pData[2],2,2));
        air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
        air_obj.setPTC(Util.getData(pData[3], 7));
        air_obj.frontDisFog(Util.getData(pData[2], 0, 0));
        air_obj.windMode(dealWindMode(pData[3]));
        if( (pData[3] & 0xff) == 6) {
            air_obj.maxFront(1);
        }else {
            air_obj.maxFront(0);
        }
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[4],0,3));
        if( air_obj.getWind_level() > 0){
            air_obj.airPower(1);
        }else {
            air_obj.airPower(0);
        }

        air_obj.setLeftTemp(getTemp(pData[5] & 0xFF));
        air_obj.setRightTemp(getTemp(pData[6] & 0xFF));

        if(pData[1] >= 6){
            air_obj.leftChairHeat(Util.getData(pData[7],6,7));
            air_obj.rightChairHeat(Util.getData(pData[7],4,5));
            air_obj.leftChairWind(Util.getData(pData[7],2,3));
            air_obj.rightChairWind(Util.getData(pData[7],0,1));
        }

        if (CanApp.air_show){
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private String getTemp(int data) {
        String tDataStr = "";
        if(data == 0) {
            tDataStr = "17.0" + getStr(R.string.Centigrade);
        }else if(data == 30) {
            tDataStr = "32.0" + getStr(R.string.Centigrade);
        }else if(data < 30) {
            tDataStr = data*0.5f + 17.5 + getStr(R.string.Centigrade);
        }else {
            tDataStr = "_._";
        }
        return tDataStr;
    }

    private int dealWindMode(int data) {
        switch (data) {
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

    private int mPreCarDetail = -1;
    private void readBasicInfo(byte[] pData, int size){//door
        mCandata.mREV = Util.getData(pData[3], 0);
        if(mPreCarDetail == -1){
            mPreCarDetail = Util.getData(pData[2], 2,7);
        }else{
            if(mPreCarDetail == Util.getData(pData[2], 2,7)){
                return;
            }else{
                mPreCarDetail = Util.getData(pData[2], 2,7);
            }
        }

        //门状态
        mDoorView.mFront = Util.getData(pData[2], 2);
        mDoorView.mRear = Util.getData(pData[2], 3);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7);
        mDoorView.mRearLeft = Util.getData(pData[2], 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5);

        int nIsHasOneOpen = mDoorView.mRear + mDoorView.mFront
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            mDoorView.RefreshWithoutTimeout();
        }
    }

    private void readAngleInfo(byte[] pData, int size){
        int eps = 0;
        int direction;
        int data = Util.get2byteToInt(pData[3], pData[2]);

        if (data < 0x8000) {
            direction = -1;
            eps = (int) (0x8000 - data)/161;
        } else {
            direction = 1;
            eps = (int) (data - 0x8000)/161;
        }
        if(eps > 54){
            eps = 54;
        }
        Log.e("XYG", "esp = "+eps);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    public void readVersionInfo(byte[] pData, int size){

        if((pData[1]+2) > size) {
            return;
        }

        String isoString = "";
        try {
            isoString = new String(pData, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        isoString = isoString.substring(2, 1+pData[1]);//pData[2}~pData[2+length-1]
        mCandata.CanVersion = isoString;
        mCandata.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCandata, pData[1]);
    }

    private  ImageButton imgv=null;
    private LinearLayout layout_360_ctrl=null;
    private boolean is_dvr=false;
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
                case R.id.crtl_360_vision_set:  //进入 退出 DVR 功能
                    if(is_dvr){
                        is_dvr=false;
                        sendStringCmd("A9020100");
                    }else {
                        is_dvr=true;
                        sendStringCmd("A9020101");
                    }

                    mHandler.removeMessages(UPDATE_UI);
                    mHandler.sendEmptyMessage(UPDATE_UI);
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
                    if(is_dvr){ //exit dvr
                        sendStringCmd("A9020100");
                    }
                    handle360Video(false);
                    sendStringCmd("A70110");
                    is_dvr=false;
                    mHandler.removeMessages(UPDATE_UI);
                    mHandler.sendEmptyMessage(UPDATE_UI);
                    break;
                default:
                    break;
            }
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON=2;
    private static final int UPDATE_UI=1;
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
            case UPDATE_UI:
                Button crtl_360_vision_set =(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                crtl_360_vision_set.setVisibility(View.GONE );
                if(AutoCanBusType.eCBT_RAISE_CHERY_X70==CanApp.getCanBusType()){
                    crtl_360_vision_set.setVisibility(View.VISIBLE);
                    if(is_dvr){
                        crtl_360_vision_set.setText(R.string.exit_dvr);
                    }else{
                        crtl_360_vision_set.setText(R.string.start_dvr);
                    }
                }
                break;
        }
    }

    @Override
    public void sendStringCmd(String str) {
        byte [] cmdArr=null;
        cmdArr=ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr,cmdArr.length);
        cmdArr=null;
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

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020001");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020000");
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020101");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020100");
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020201");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020200");
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020301");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020300");
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(air_obj.getCycleMode() == 1) {   //内循环
                        sendStringCmd("A8020501");  //外循环
                    }else {
                        sendStringCmd("A8020401");
                    }
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    if(air_obj.getCycleMode() == 1) {
                        sendStringCmd("A8020500");
                    }else {
                        sendStringCmd("A8020400");
                    }
                }
                break;
            case R.id.air_set_chery_wind_up:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021201");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021200");
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020701");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020700");
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020801");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020800");
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020901");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020900");
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020A01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020A00");
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020B01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020B00");
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020C01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020C00");
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020D01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020D00");
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020E01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020E00");
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020F01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020F00");
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021001");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021000");
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021101");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021100");
                }
                break;
            case R.id.air_set_max_front:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021201");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021200");
                }
                break;
            case R.id.air_set_ptc:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021301");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021300");
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021401");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021400");
                }
                break;
            case R.id.air_set_fornt_heat:
            case R.id.air_set_chery_front_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020601");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020600");
                }
                break;
            case R.id.air_set_left_heat:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        if(air_obj.getLeftChairHeat() == 0){
                            sendStringCmd("A8021704");
                        }else if(air_obj.getLeftChairHeat() == 1){
                            sendStringCmd("A8021701");
                        }else if(air_obj.getLeftChairHeat() == 2){
                            sendStringCmd("A8021702");
                        }else {
                            sendStringCmd("A8021703");
                        }
                    }
                }else {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        sendStringCmd("A8021501");
                    }else if (event.getAction() == MotionEvent.ACTION_UP) {
                        sendStringCmd("A8021500");
                    }
                }
                break;
            case R.id.air_set_right_heat:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        if(air_obj.getRightChairHeat() == 0){
                            sendStringCmd("A8021804");
                        }else if(air_obj.getRightChairHeat() == 1){
                            sendStringCmd("A8021801");
                        }else if(air_obj.getRightChairHeat() == 2){
                            sendStringCmd("A8021802");
                        }else {
                            sendStringCmd("A8021803");
                        }
                    }
                }else {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        sendStringCmd("A8021601");
                    }else if (event.getAction() == MotionEvent.ACTION_UP) {
                        sendStringCmd("A8021600");
                    }
                }
                break;
            case R.id.air_set_left_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(air_obj.getLeftChairWind() == 3) {
                        sendStringCmd("A8021901");
                    }else if(air_obj.getLeftChairWind() == 0) {
                        sendStringCmd("A8021902");
                    }else if(air_obj.getLeftChairWind() == 1) {
                        sendStringCmd("A8021903");
                    }else if(air_obj.getLeftChairWind() == 2) {
                        sendStringCmd("A8021904");
                    }
                }
                break;
            case R.id.air_set_right_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(air_obj.getRightChairWind() == 3) {
                        sendStringCmd("A8021A01");
                    }else if(air_obj.getRightChairWind() == 0) {
                        sendStringCmd("A8021A02");
                    }else if(air_obj.getRightChairWind() == 1) {
                        sendStringCmd("A8021A03");
                    }else if(air_obj.getRightChairWind() == 2) {
                        sendStringCmd("A8021A04");
                    }
                }
                break;
            default:
                break;
        }
        return super.callBackOnTouch(v, event);
    }

    private void readRearRadarInfo(byte[] pData, int size) {
        mRadarView.mRearLeft = getRadarLevel(pData[2]);
        mRadarView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarView.mRearMidRight = getRadarLevel(pData[4]);
        mRadarView.mRearRight = getRadarLevel(pData[5]);
        mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mRearRight = getRadarLevel(pData[5]);

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual){
            mRadarView.mRearMidRight = getRadarLevel(pData[3]);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[3]);
        }

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }
    }

    private void ReadFrontRadarInfo(byte[] pData, int size) {

        mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
        mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
        mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3]);
        mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4]);
        mFrontRadarView.mFrontRight = getRadarLevel(pData[5]);

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual){
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[3]);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[3]);
        }

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }

    }

    private int getRadarLevel(int data) {
        int radarData = 8;
        switch (data) {
            case 0:
                radarData=8;
                break;
            case 1:
                radarData=7;
                break;
            case 2:
                radarData=5;
                break;
            case 3:
                radarData=3;
                break;
            case 4:
                radarData=1;
                break;
            default:
                break;
        }
        return radarData;
    }

    private void ReadTempInfo(byte[] pData, int size){
        String unitStr = "";
        if (Util.getData(pData[2], 0) == 0) {
            unitStr = mServiceContext.getString(R.string.Centigrade);
        }else {
            unitStr = mServiceContext.getString(R.string.Fahrenheit);
        }
        if((pData[3]&0xff)==0xff){
            mCandata.outdoortemp="";
        }else {
            mCandata.outdoortemp = String.format("%.1f", (Util.get1byteToShort(pData[3]) * 0.5 - 55)) + unitStr;
        }
        mCandata.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCandata,0);
    }


    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    //车况显示
    IMenuItem menuStatusDisplay = new MenuItem();
    //行车续航
    IMenuItem menuDrivingLife = new MenuItem();
    //能量回收
    IMenuItem menuEnergyRecovery = new MenuItem();
    //仪表
    IMenuItem menuIntelligent = new MenuItem();
    //其他设置
    IMenuItem mOherMenu = new MenuItem();


    ISettingItem item_auto_lock = new SettingItem();
    ISettingItem item_setupdefence_hint = new SettingItem();
    ISettingItem item_language = new SettingItem();
    ISettingItem item_factory_reset = new SettingItem();
    ISettingItem item_welcome_light = new SettingItem();
    ISettingItem item_keyLock = new SettingItem();
    ISettingItem item_overspeed_warning = new SettingItem();
    ISettingItem item_dashboard_backLight = new SettingItem();
    ISettingItem item_car_set_time = new SettingItem();
    ISettingItem item_airBlower_aheadOn = new SettingItem();
    ISettingItem item_airBlower_delayOff = new SettingItem();
    ISettingItem item_daytime_light = new SettingItem();
    ISettingItem item_front_light_delay = new SettingItem();

    ArrayList<ISettingItem> status_displayList = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> driving_lifeList = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> energy_recoveryList = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> fatigue_drivingList = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> other_setting = new ArrayList<ISettingItem>();

    private void initSetting() {
        item_auto_lock.setItemTitle(getStr(R.string.raise_chery_5x_auto_lock));
        String[][] str_auto_lock = {
                {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
                , {"C6020300", "C6020301"}};
        item_auto_lock.setItemDialogStr(str_auto_lock);

        item_setupdefence_hint.setItemTitle(getStr(R.string.raise_chery_5x_security_tips));
        String[][] str_setupdefence_hint = {
                {getStr(R.string.raise_chery_5x_horn), getStr(R.string.raise_chery_5x_lights), getStr(R.string.raise_chery_5x_lights_horn)}
                , {"C6020100", "C6020101", "C6020102"}};
        item_setupdefence_hint.setItemDialogStr(str_setupdefence_hint);

        item_language.setItemTitle(getStr(R.string.raise_chery_5x_language_title));
        String[][] str_language = {
                {getStr(R.string.hw_gm_private_lang_ch), getStr(R.string.hw_gm_private_lang_eng)}
                , {"C6020000", "C6020001"}};
        item_language.setItemDialogStr(str_language);
        if(CurrentSettingLang == null || CurrentSettingLang.length() == 0){
            item_language.setItemIndex(0);
        }else {
            if( CurrentSettingLang.split(",")[0].contains("zh")){
                item_language.setItemIndex(0);
            }else {
                item_language.setItemIndex(1);
            }
        }

        item_factory_reset.setItemTitle(getStr(R.string.raise_chery_5x_restore_defaults));
        String[][] str_factory_reset_multilingual = {
                {getStr(R.string.raise_chery_cancel), getStr(R.string.raise_chery_ok)}
                , {"C602FF00", "C602FF01"}};
        item_factory_reset.setItemDialogStr(str_factory_reset_multilingual);

        item_welcome_light.setItemTitle(getStr(R.string.raise_chery_5x_courtesy_lights));
        String[][] str_welcome_light = {
                {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
                , {"C6021C00", "C6021C01"}};
        item_welcome_light.setItemDialogStr(str_welcome_light);

        item_keyLock.setItemTitle(getStr(R.string.raise_chery_5x_intelligent_key));
        String[][] str_keyLock = {
                {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
                , {"C6021D00", "C6021D01"}};
        item_keyLock.setItemDialogStr(str_keyLock);

        item_overspeed_warning.setItemTitle(getStr(R.string.raise_chery_5x_speed_alarm));
        String[][] str_overspeed_warning_multilingual = {
                {getStr(R.string.raise_chery_off), getStr(R.string.raise_chery_30kmh), getStr(R.string.raise_chery_35kmh), getStr(R.string.raise_chery_40kmh),
                        getStr(R.string.raise_chery_45kmh), getStr(R.string.raise_chery_50kmh), getStr(R.string.raise_chery_55kmh), getStr(R.string.raise_chery_60kmh),
                        getStr(R.string.raise_chery_65kmh), getStr(R.string.raise_chery_70kmh), getStr(R.string.raise_chery_75kmh), getStr(R.string.raise_chery_80kmh),
                        getStr(R.string.raise_chery_85kmh), getStr(R.string.raise_chery_90kmh), getStr(R.string.raise_chery_95kmh), getStr(R.string.raise_chery_100kmh),
                        getStr(R.string.raise_chery_105kmh), getStr(R.string.raise_chery_110kmh), getStr(R.string.raise_chery_115kmh), getStr(R.string.raise_chery_120kmh),
                        getStr(R.string.raise_chery_125kmh), getStr(R.string.raise_chery_130kmh),}
                , {"C6020900", "C6020901", "C6020902","C6020903", "C6020904", "C6020905","C6020906", "C6020907", "C6020908", "C6020909","C602090A", "C602090B",
                "C602090C","C602090D", "C602090E", "C602090F","C6020910", "C6020911", "C6020912", "C6020913", "C6020914", "C6020915"} };
        item_overspeed_warning.setItemDialogStr(str_overspeed_warning_multilingual);

        item_dashboard_backLight.setItemTitle(getStr(R.string.raise_chery_5x_cluster_backlight));
        String[][] str_dashboard_backLight = {
                {getStr(R.string.RChery01), getStr(R.string.RChery02), getStr(R.string.RChery03), getStr(R.string.RChery04),
                        getStr(R.string.RChery05), getStr(R.string.RChery06), getStr(R.string.RChery07), getStr(R.string.RChery08), getStr(R.string.RChery09), getStr(R.string.RChery10),},
                {"C6020A01","C6020A02", "C6020A03", "C6020A04","C6020A05", "C6020A06", "C6020A07", "C6020A08", "C6020A09", "C6020A0A"} };
        item_dashboard_backLight.setItemDialogStr(str_dashboard_backLight);
        item_dashboard_backLight.setItemIndex(9);

        item_car_set_time.setItemTitle(getStr(R.string.raise_chery_5x_cluster_time));
        item_car_set_time.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

        item_airBlower_delayOff.setItemTitle(getStr(R.string.raise_chery_5x_cabin_self_cleaning));
        String[][] str_airBlower_delayOff_multilingual = {
                {getStr(R.string.raise_chery_off), getStr(R.string.raise_chery_on)}
                , {"C6021A00", "C6021A01"}};
        item_airBlower_delayOff.setItemDialogStr(str_airBlower_delayOff_multilingual);

        item_airBlower_aheadOn.setItemTitle(getStr(R.string.raise_chery_5x_cabin_active_ventilation));
        String[][] str_airBlower_aheadOn = {
                {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
                , {"C6021900", "C6021901"}};
        item_airBlower_aheadOn.setItemDialogStr(str_airBlower_aheadOn);

        item_daytime_light.setItemTitle(getStr(R.string.raise_chery_5x_drl));
        String[][] str_daytime_light = {
                {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
                , {"C6020500", "C6020501"}};
        item_daytime_light.setItemDialogStr(str_daytime_light);

        item_front_light_delay.setItemTitle(getStr(R.string.raise_chery_5x_auto_light));
        String[][] str_front_light_delay = {
                {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
                , {"C6020400", "C6020401"}};
        item_front_light_delay.setItemDialogStr(str_front_light_delay);

        status_displayList.clear();
        driving_lifeList.clear();
        energy_recoveryList.clear();
        fatigue_drivingList.clear();

        status_displayList = addToSettingItem(status_displayList, item_auto_lock);
        status_displayList = addToSettingItem(status_displayList, item_setupdefence_hint);
        status_displayList = addToSettingItem(status_displayList, item_language);
        status_displayList = addToSettingItem(status_displayList, item_factory_reset);

        driving_lifeList = addToSettingItem(driving_lifeList, item_welcome_light);
        driving_lifeList = addToSettingItem(driving_lifeList, item_keyLock);

        energy_recoveryList = addToSettingItem(energy_recoveryList, item_overspeed_warning);
        energy_recoveryList = addToSettingItem(energy_recoveryList, item_dashboard_backLight);
        energy_recoveryList = addToSettingItem(energy_recoveryList, item_car_set_time);

        fatigue_drivingList = addToSettingItem(fatigue_drivingList, item_airBlower_aheadOn);
        fatigue_drivingList = addToSettingItem(fatigue_drivingList, item_airBlower_delayOff);

        other_setting = addToSettingItem(other_setting, item_front_light_delay);

        menuStatusDisplay.setMenuTitle(getStr(R.string.raise_chery_5x_intelligent_key_title));
        menuStatusDisplay.setSettingItem(driving_lifeList);
        menuDrivingLife.setMenuTitle(getStr(R.string.raise_chery_5x_cluster));
        menuDrivingLife.setSettingItem(energy_recoveryList);
        mOherMenu.setMenuTitle(getStr(R.string.raise_chery_5x_lights_text));
        mOherMenu.setSettingItem(other_setting);
        menuEnergyRecovery.setMenuTitle(getStr(R.string.raise_chery_5x_ac));
        menuEnergyRecovery.setSettingItem(fatigue_drivingList);
        menuIntelligent.setMenuTitle(getStr(R.string.raise_chery_5x_basic_info));
        menuIntelligent.setSettingItem(status_displayList);

        allMenu.clear();
        allMenu = addToMenu(allMenu, menuStatusDisplay);
        allMenu = addToMenu(allMenu, menuDrivingLife);
        allMenu = addToMenu(allMenu, mOherMenu);
        allMenu = addToMenu(allMenu, menuEnergyRecovery);
        allMenu = addToMenu(allMenu, menuIntelligent);
    }

    private void ReadSettingInfo(byte[] pData, int size) {
        if((pData[0] & 0xff) == 0x41){

        }else{
            switch (pData[2]&0xff) {
                case 0x00:
                    if(item_language.getItemIndex() != (pData[3] & 0xff) ){
                        //测试过发现相同的语言配置会导致系统重启的时候闪一次，
                        //控制相同语言配置下不做设置
                        item_language.setItemIndex(pData[3]);
                        String strLang = "";
                        String curLang = CurrentSettingLang;
                        if( (pData[3] & 0xff) == 0x00) {
                            strLang = getSystemLanguageStr("zh-Hans-CN");
                        }else if( (pData[3] & 0xff) == 0x01){
                            strLang = getSystemLanguageStr("en-US");
                        }

                        if(!curLang.equals(strLang)) {
                            Util.setLanguage(LocaleList.forLanguageTags(strLang));
                            Settings.System.putString(mServiceContext.getContentResolver(),
                                    "system_locales", CurrentSettingLang);
                        }
                    }
                    break;
                case 0x01:
                    if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
                        item_setupdefence_hint.setItemIndex(pData[3] - 1);
                    }else {
                        item_setupdefence_hint.setItemIndex(pData[3]);
                    }
                    break;
                case 0x03:
                    item_auto_lock.setItemIndex(pData[3]);
                    break;
                case 0x04:
                    item_front_light_delay.setItemIndex(pData[3]);
                    break;
                case 0x05:
                    item_daytime_light.setItemIndex(pData[3]);
                    break;
                case 0x09:
                    item_overspeed_warning.setItemIndex(pData[3]);
                    break;
                case 0x0A:
                    item_dashboard_backLight.setItemIndex(pData[3]-1);
                    break;
                case 0x19:
                    item_airBlower_aheadOn.setItemIndex(pData[3]);
                    break;
                case 0x1A:
                    item_airBlower_delayOff.setItemIndex(pData[3]);
                    break;
                case 0x1C:
                    item_welcome_light.setItemIndex(pData[3]);
                    break;
                case 0x1D:
                    item_keyLock.setItemIndex(pData[3]);
                    break;
                case 0xFF:
                    item_factory_reset.setItemIndex(pData[3]);
                    break;
                default:
                    break;
            }
        }


        if ( isOpenLightDelay && item_front_light_delay.getItemIndex() == 1 ) {
            isOpenLightDelay = false;
            nCanMessageWindow.strWarning = getStr(R.string.raise_chery_5x_auto_light_tip);
            nCanMessageWindow.RefreshWithoutTimeout();
        }

        if ( isAirBlowerDelay && item_airBlower_delayOff.getItemIndex() == 1 ) {
            isAirBlowerDelay = false;
            nCanMessageWindow.strWarning = getStr(R.string.raise_chery_5x_cabin_self_cleaning_tip);
            nCanMessageWindow.RefreshWithoutTimeout();
        }

        if (isAirBlowerAheadOn && item_airBlower_aheadOn.getItemIndex() == 1) {
            isAirBlowerAheadOn = false;
            nCanMessageWindow.strWarning = getStr(R.string.raise_chery_5x_cabin_active_ventilation_tip);
            nCanMessageWindow.RefreshWithoutTimeout();
        }

        if (isWelcomeLight && item_welcome_light.getItemIndex() == 1) {
            isWelcomeLight = false;
            nCanMessageWindow.strWarning = getStr(R.string.raise_chery_5x_courtesy_lights_tip);
            nCanMessageWindow.RefreshWithoutTimeout();
        }

        if (isSmartKey && item_keyLock.getItemIndex() == 1) {
            isSmartKey = false;
            nCanMessageWindow.strWarning = getStr(R.string.raise_chery_5x_intelligent_key_tip);
            nCanMessageWindow.RefreshWithoutTimeout();
        }

        mCandata.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCandata, pData[1]);
    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }
    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if(iSettingItem.getItemTitle().equals(getStr(R.string.raise_chery_5x_cluster_time))){
            Calendar mCalendar=Calendar.getInstance();
            TimePickerDialog dialog = new TimePickerDialog(CanApp.GetInstance().getActivity(), new TimePickerDialog.OnTimeSetListener() {
                @Override
                public void onTimeSet(TimePicker timePicker, int hour, int min) {
                    setCarTime(hour, min);
                }
            }, mCalendar.get(Calendar.HOUR_OF_DAY), mCalendar.get(Calendar.MINUTE), true);
            if (dialog.getWindow() != null) {
                WindowManager.LayoutParams lp = dialog.getWindow().getAttributes();
                lp.width = 300; // 宽度，可根据屏幕宽度进行计算
                lp.gravity = Gravity.CENTER;
                dialog.getWindow().setAttributes(lp);
            }
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.raise_chery_5x_auto_light))){
            if(which == 1){
                isOpenLightDelay = true;
                mHandle.removeMessages(1);
                mHandle.sendEmptyMessageDelayed(1,1200);
            }else {
                isOpenLightDelay = false;
            }
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.raise_chery_5x_cabin_self_cleaning))){
            if(which == 1){
                isAirBlowerDelay = true;
                mHandle.removeMessages(2);
                mHandle.sendEmptyMessageDelayed(2,1200);
            }else {
                isAirBlowerDelay = false;
            }
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.raise_chery_5x_cabin_active_ventilation))){
            if(which == 1){
                isAirBlowerAheadOn = true;
                mHandle.removeMessages(3);
                mHandle.sendEmptyMessageDelayed(3,1200);
            }else {
                isAirBlowerAheadOn = false;
            }
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.raise_chery_5x_courtesy_lights))){
            if(which == 1){
                isWelcomeLight = true;
                mHandle.removeMessages(4);
                mHandle.sendEmptyMessageDelayed(4,1200);
            }else {
                isWelcomeLight = false;
            }
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.raise_chery_5x_intelligent_key))){
            if(which == 1){
                isSmartKey = true;
                mHandle.removeMessages(5);
                mHandle.sendEmptyMessageDelayed(5,1200);
            }else {
                isSmartKey = false;
            }
        }
    }

    private void setCarTime(int hour, int min){
        time=new Time();
        time.setToNow();
        Calendar mCalendar=Calendar.getInstance();

        ContentResolver cv = null;
        String strTimeFormat = null;
        cv = CanApp.GetInstance().getContentResolver();
        strTimeFormat = Settings.System.getString(cv,
                Settings.System.TIME_12_24);
        int timeFormat = 0;
        if (strTimeFormat != null && strTimeFormat.equals("24")) {
            timeFormat = 0x00;
        } else {
            timeFormat = 1;
        }
        preMinute = mCalendar.get(Calendar.MINUTE);
        byte[] data = new byte[9];
        data[0] = (byte) 0xA6;
        data[1] = (byte) 0x07;
        data[2] = (byte) (time.year - 2000);
        data[3] = (byte) (time.month + 1);
        data[4] = (byte) time.monthDay;
        if (timeFormat==1) { //12
            data[5] = (byte) ( hour | 0x80);
        } else { //24
            data[5] = (byte) hour;
        }
        data[6] = (byte) min;
        data[7] = (byte) 0x00;
        data[8] = (byte) 0x00;
        sendCmdToCan(data, data.length);
    }




    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);
        if (AccOn == 1) {
            ModeChangCallBack(mCurMode, "");
        }
        sendACCStatus(AccOn);
    }

    /**
     * 发送背光
     */
    public void sendBrightNess(){
        int screenBrightness = 30;
        try {
            screenBrightness = Settings.System.getInt(CanApp.GetInstance()
                            .getApplicationContext().getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS);
            byte[] cmd = new byte[5];
            cmd[0] = 0x5A;
            cmd[1] = 0x03;
            cmd[2] = 0x0B;
            cmd[3] = 0x01;
            cmd[4] = (byte) (screenBrightness / 255 * 10);
            sendCmdToCan(cmd,cmd.length);
        } catch (Exception localException) {

        }
    }

    /**
     * 发送ACC状态
     */
    private void sendACCStatus(int data){
        if(data == 1){
            sendStringCmd("5A030C0101");
        }else {
            sendStringCmd("5A030C0100");
        }
    }

    Handler mHandle = new Handler(){
        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            switch (msg.what){
                case 1:
                    isOpenLightDelay = false;
                    break;
                case 2:
                    isAirBlowerDelay = false;
                    break;
                case 3:
                    isAirBlowerAheadOn = false;
                    break;
                case 4:
                    isWelcomeLight = false;
                    break;
                case 5:
                    isSmartKey = false;
                    break;
            }
        }
    };
    /**
     * 零件号发送
     */
    private void sendPartNumber(){
        byte[] cmdData = new byte[17];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = 0x0F;
        cmdData[2] = 0x01;
        /**
        String strValue = "ZJP-CY1000096";
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
            strValue = "ZJP-CY1000139";
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia){
            strValue = "ZJP-CY1000133";
        }
         */
        String strValue = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcn_part_number");
        if(strValue != null && strValue.length() != 0) {
            System.arraycopy(strValue.getBytes(), 0, cmdData, 3, strValue.length());
            sendCmdToCan(cmdData, cmdData.length);
        }
    }

    /**
     * 供应商代码发送
     */
    private void sendSupplierCode(){
        byte[] cmdData = new byte[6];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = 0x04;
        cmdData[2] = 0x02;
		/* String strValue = "4TM"; */
        String strValue = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcn_vendor_code");
        if(strValue != null && strValue.length() != 0) {
            System.arraycopy(strValue.getBytes(), 0, cmdData, 3, strValue.length());
            sendCmdToCan(cmdData, cmdData.length);
        }
    }

    /**
     * 主机厂ECU硬件版本号
     */
    private void sendECUCode(){
        byte[] cmdData = new byte[8];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = 0x06;
        cmdData[2] = 0x03;
		/* String strValue = "3.0.9"; */
        String strValue = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcn_ecu_hardware");
        if( strValue != null && strValue.length() != 0) {
            System.arraycopy(strValue.getBytes(), 0, cmdData, 3, strValue.length());
            sendCmdToCan(cmdData,cmdData.length);
        }
    }

    /**
     * 主机厂ECU软件版本号
     */
    private void sendECUSoftCode(){
        byte[] cmdData = new byte[11];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = 0x09;
        cmdData[2] = 0x04;
        /*String strValue = "23.02.21";
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia){
            strValue = "23.07.07";
        }*/
        String strValue = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcn_ecu_software");
        if(strValue != null && strValue.length() != 0) {
            System.arraycopy(strValue.getBytes(), 0, cmdData, 3, strValue.length());
            sendCmdToCan(cmdData, cmdData.length);
        }
    }

    /**
     * 主机厂ECU系统供应商
     */
    private void sendECUSystemCode(){
        byte[] cmdData = new byte[13];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = 0x0B;
        cmdData[2] = 0x05;

        String strValue = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcn_ecu_system_code");
        if(strValue != null && strValue.length() != 0) {
            System.arraycopy(strValue.getBytes(), 0, cmdData, 3, strValue.length());
            sendCmdToCan(cmdData, cmdData.length);
        }
    }

    /**
     * 主机信息
     */
    public void sendDeviceId(){
        byte[] cmdData = new byte[strDeviceId.length() + 3];

        int len = strDeviceId.getBytes().length;

        cmdData[0] = (byte) 0x5A;
        if( len > 24){
            cmdData[1] = (byte) 0x19;
        }else {
            cmdData[1] = (byte) (len + 1);
        }
        cmdData[2] = 0x09;
        System.arraycopy(strDeviceId.getBytes(), 0, cmdData, 3, len);
        sendCmdToCan(cmdData,cmdData.length);
    }

    /**
     * 设置系统音量
     * @param data
     */
    private void setSystemVolume(int data){
        if(audioManager != null ) {
            audioManager.setStreamVolume(AudioManager.STREAM_SYSTEM, data, 0);
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, data, 0);
        }
    }

    private void sendErrorCode(){
        byte[] cmdData = new byte[6];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = (byte) 0x04;
        cmdData[2] = (byte) 0xAA;


        float voltage = Util.getVoltage();
        if(voltage < 6.0f){
            cmdData[3] = (byte) 0x80;
        }else if(voltage > 16.5f){
            cmdData[3] = (byte) 0x40;
        }else if (voltage >= 6.0f && voltage <= 16.0f){
            cmdData[3] = (byte) 0x00;
        }
        cmdData[4] = (byte) 0x00;
        cmdData[5] = (byte) 0x00;
        sendCmdToCan(cmdData,cmdData.length);
    }

    private void sendRadioStatus(){
        byte[] cmdData = new byte[5];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = (byte) 0x03;
        cmdData[2] = 0x0A;
        cmdData[3] = 0x01;
        cmdData[4] = 0x01;
        sendCmdToCan(cmdData,cmdData.length);
    }

    @Override
    public void languageChang(int language) {
        super.languageChang(language);
        initSetting();
        mCandata.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCandata, 0);
    }

    public void onReceive(Context context, Intent intent) {
        byte adjustReason;
        switch (intent.getAction()) {
            case Intent.ACTION_TIME_CHANGED:
                break;

        }
    }

    @Override
    public void timeSet(Time time) {
        super.timeSet(time);

        ContentResolver cv = null;
        String strTimeFormat = null;
        cv = CanApp.GetInstance().getContentResolver();
        strTimeFormat = Settings.System.getString(cv,
                Settings.System.TIME_12_24);
        int timeFormat = 0;
        if (strTimeFormat != null && strTimeFormat.equals("24")) {
            timeFormat = 0x00;
        } else {
            timeFormat = 1;
        }

        byte[] data = new byte[9];
        data[0] = (byte) 0xA6;
        data[1] = (byte) 0x07;
        data[2] = (byte) (time.year - 2000);
        data[3] = (byte) (time.month + 1);
        data[4] = (byte) time.monthDay;
        if (timeFormat==1) { //12
            data[5] = (byte) ( time.hour | 0x80);
        } else { //24
            data[5] = (byte) time.hour;
        }
        data[6] = (byte) time.minute;
        data[7] = (byte) 0x00;
        data[8] = (byte) 0x00;
        sendCmdToCan(data, data.length);
    }

    //语音控制
    @Override
    public void voiceCtrl(int voice_key) {
        super.voiceCtrl(voice_key);
        switch (voice_key) {
            case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
                sendStringCmd("EF037D0101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
                sendStringCmd("EF037D0100");
                break;
            case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
                sendStringCmd("EF047D02100B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
                sendStringCmd("EF047D021001");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
                sendStringCmd("EF047D02000B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
                sendStringCmd("EF047D020001");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
                sendStringCmd("EF047D02020B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
                sendStringCmd("EF047D020201");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
                sendStringCmd("EF047D02010B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
                sendStringCmd("EF047D020101");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
                sendStringCmd("EF047D02030B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
                sendStringCmd("EF047D020301");
                break;
            case VoiceCtrlContants.AIR_OPEN_AIR:
                sendStringCmd("EF037D4001");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR:
                sendStringCmd("EF037D4000");
                break;
            case VoiceCtrlContants.AIR_OPEN_AC:
                sendStringCmd("EF037D4101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AC:
                sendStringCmd("EF037D4100");
                break;
            case VoiceCtrlContants.AIR_FAN_ADD:
                sendStringCmd("EF037D4480");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC:
                sendStringCmd("EF037D4481");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
                sendStringCmd("EF047D450080");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
                sendStringCmd("EF047D450081");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
                sendStringCmd("EF047D450180");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
                sendStringCmd("EF047D450181");
                break;
            case VoiceCtrlContants.AIR_OPEN_AUTO:
                break;
            case VoiceCtrlContants.AIR_CLOSE_AUTO:
                break;
            case VoiceCtrlContants.AIR_INNER_CYCLE:
                sendStringCmd("EF037D4200");
                break;
            case VoiceCtrlContants.AIR_OUT_CYCLE:
                sendStringCmd("EF037D4201");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
                sendStringCmd("EF037D4701");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
                sendStringCmd("EF037D4700");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
                sendStringCmd("EF037D4801");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
                sendStringCmd("EF037D4800");
                break;
            case VoiceCtrlContants.AIR_OPEN_DUAL:
                break;
            case VoiceCtrlContants.AIR_CLOSE_DUAL:
                break;
            case VoiceCtrlContants.AIR_PALL_WIND_MODE:
                sendStringCmd("EF037D4301");
                break;
            case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
                sendStringCmd("EF037D4302");
                break;
            case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
                sendStringCmd("EF037D4303");
                break;
            case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
                sendStringCmd("EF037D4304");
                break;
            case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW_TILT:
                sendStringCmd("EF037D0401");
                break;
            case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW_TILT:
                sendStringCmd("EF037D0400");
                break;
        }
    }
}
