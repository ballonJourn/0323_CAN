package com.hcn.autocan.tangdu.ford;

import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_BAND;
import static android.carsource.McuConstant.K_MUTE;
import static android.carsource.McuConstant.K_POWER;

import android.content.Context;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.besturn.Besturn16B50Decoder;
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
import com.hcn.autocan.luzheng.Ford.CanData_Luzheng_Ford;
import com.hcn.autocan.raise.Ford.RaiseFordHybridPowerFrag;
import com.hcn.autocan.raise.Ford.Raise_FocusActiveParkFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.cd.CD_Item;
import com.hcn.autocan.ui.cd.CD_Item_Bar;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.radio.I_Radio_Item;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.radio.RadioItem;
import com.hcn.autocan.ui.virtual_button.VirtualButtonData;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class TDFordDecoder extends CanDataBaseDecorder {
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    SharedPreferencesUtil mSharedPreferencesUtil = null;
    //原车收音
    RadioData mRadioData;
    int[][] Menu_YEMA_CD = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_radio, R.string.main_radio},
            {R.drawable.can_cd, R.string.main_carcd},
    };
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_fornt_heat,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_wind_up,
            R.id.air_set_steer,
            R.id.air_set_rear,
            R.id.air_set_air_lock_rear,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_auto,
            R.id.air_set_max_front,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_ac,
            R.id.air_set_cycle_btn,
            R.id.air_set_ac_max,
            R.id.air_set_air_off_on,
    };
    int[] INVISIBLE_ID_REAR = {
            R.id.air_set_back_heat_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_wind_up_down_rear,
            R.id.air_set_wind_pall_down_rear,
            R.id.air_set_wind_down_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_wind_palle_rear,
            R.id.air_set_cycle_btn_rear,
            R.id.air_set_left_heat_rear,
            R.id.air_set_right_heat_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_auto_rear,
            R.id.air_set_dual_rear
    };
    /**
     * @param pData
     * @param size
     */
    int old_outdoor_data = 0;
    int temp_unit = 0;
    float step = 0.5f;
    // 车门数据有变化才刷新
    int old_door_data;
    ISettingItem item_mile_unit = new SettingItem();//里程单位
    ISettingItem item_dvd_source = new SettingItem(); //音源状态
    ISettingItem item_dvd_video = new SettingItem(); //
    ISettingItem item_language = new SettingItem();
    ISettingItem item_news = new SettingItem();
    ISettingItem item_dsp_bearing = new SettingItem();
    ISettingItem item_speed_sensing_volume_compensation = new SettingItem();
    ISettingItem item_car_setting = new SettingItem();
    ISettingItem item_Air = new SettingItem();
    ISettingItem item_atoms_lamp_color = new SettingItem();
    ISettingItem item_atoms_lamp_bright = new SettingItem();
    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    ICarInfoItem info_front_radar = new CarInfoItem();
    ICarInfoItem info_rear_radar = new CarInfoItem();
    ArrayList<ICarInfoItem> myCarInfoList = null;
    int selectIndex = -1;
    I_Radio_Item item_temp = null;
    private String TAG = MyContants.TAG + "Luzheng Ford-->";
    private CanData_Luzheng_Ford mCanbusData;
    private IAir air_obj;
    private IAir air_obj_rear;
    private FrontRadarWindow mFrontRadarView = null;
    private UIEQDataInfo mEqDataInfo = null;
    private byte[] carinfoArr = null;
    private byte[] airArr = null;
    private int flag_rear = 0;
    /**
     * 按下的方控和释放的方控类型 不一致 则return。 1:为 方控。 2:为 面板。
     */
    private int press_type = -1;
    private int release_type = -1;
    private int band = 0;//FM   1:AM
    private CD_Data mCD_data;
    private boolean mRandom, mRepeat, mForward, mFast, mBackward = false;
    private int totalNum;
    private int carSet = 0;
    private int carAir = 0;

    public TDFordDecoder(Context mContext) {
        super(mContext);

        air_obj = new AIR();
        air_obj_rear = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanData_Luzheng_Ford();
        }

        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);

        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();
        initRadio();
        initCdData();
        initVirtualButton();

        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxCurrVol = 30;
            mEqDataInfo.m_bMaxBalance = 15;
            mEqDataInfo.m_bMaxTre = 14;
            mEqDataInfo.m_bMinTre = 0;
            mEqDataInfo.m_bMaxBass = 14;
            mEqDataInfo.m_bMinBass = 0;
            mEqDataInfo.m_bMaxMid = 14;
            mEqDataInfo.m_bMinMid = 0;

            mEqDataInfo.m_bHaveMute = true;
            mEqDataInfo.m_bHaveReset = false;
            mEqDataInfo.m_bHaveResetAll = false;
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.m_bHaveSurroundSound = true;

            mEqDataInfo.m_bHaveBoom = false;
            mEqDataInfo.m_bHaveOnOffTemp = true;
            mEqDataInfo.title_onOffTemp = "AF";
            mEqDataInfo.title_Mute = "RDS";
            mEqDataInfo.title_sourround = "TA";
            mEqDataInfo.title_SpeedOfLinkgae = R.string.DSP_equalizer;

            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }
    }

    @Override
    public RadioData getRadioData() {
        return mRadioData;

    }

    @Override
    public int[][] getMainMenuItemData() {
        return Menu_YEMA_CD;
    }

    @Override
    public void RequestData() {
        sendStringCmd("810101");
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new CanData_Luzheng_Ford();
        }
        return mCanbusData;
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]) {
            case 0x20:
                if (((pData[2] & 0xff) >= 0xF0 && (pData[2] & 0xff) <= 0xF3)) {
                    switch (pData[2] & 0xff) {
                        case 0xF0:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
                            break;
                        case 0xF1:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
                            break;
                    }
                    return false;
                }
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
                ReadSettingInfo(pData, size);
                break;
            case 0x25:
                ReadCarMsg(pData, size);
                break;
            case 0x27://语言设置项
                ReadSettingInfo(pData, size);
                break;
            case (byte) 0x30:
                ReadVersionInfo(pData, size);
                break;
            case 0x60:
            case 0x61:
                readRadioInfo(pData);
                break;
            case 0x62:
                readCdInfo(pData);
                break;
            case 0x63:
                ReadEqInfo(pData, size);
                ReadSettingInfo(pData, size);
                break;
            case 0x64:
                if ((pData[2] & 0xFF) == 1) {
                    Util.goToFragment(mServiceContext, CanRadioFragment.class.getName());
                } else if ((pData[2] & 0xFF) == 2) {
                    Util.goToFragment(mServiceContext, CanCDFragment.class.getName());
                } else if ((pData[2] & 0xFF) == 0) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_POWER);
                }
                break;
            case (byte)0x66:
                readAngleInfo(pData, size);
                break;
        }
        return false;
    }

    @Override
    public void handleSWCRelease(int keycode) {
        if (mCurrentSWCKeyCode == 0 || this.press_type != release_type) {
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

    private VirtualButtonData mVBData;
    private void initVirtualButton(){
        mVBData = new VirtualButtonData();
        mVBData.buttonText = new ArrayList<>();
        mVBData.buttonText.add("PROWER");
        mVBData.buttonText.add("CD OUT");
        mVBData.buttonText.add("SOURCE");
        mVBData.buttonText.add("SOUND");
        mVBData.buttonText.add("PREV");
        mVBData.buttonText.add("NEXT");
        mVBData.buttonText.add("TUNE+");
        mVBData.buttonText.add("TUNE-");
        mVBData.buttonText.add("VOL+");
        mVBData.buttonText.add("VOL-");
        mVBData.buttonText.add("MUTE");
        mVBData.buttonText.add("STOP/ON");
        mVBData.buttonText.add("CAMERA");
        mVBData.buttonText.add("MEDIA");
        mVBData.hasButton = new ArrayList<>();
        for(int i=0; i<mVBData.buttonText.size(); i++){
            mVBData.hasButton.add(true);
        }
    }

    @Override
    public VirtualButtonData getVirtualButtonData() {
        return mVBData;
    }

    @Override
    public void onTouchVirtualButton(View v, MotionEvent event) {
        super.onTouchVirtualButton(v, event);
        byte[] data = new byte[4];
        data[0] = (byte) 0xAC;
        data[1] = 0x02;
        data[2] = (byte)0xAC;
        switch (v.getId()){
            case R.id.button1:
                data[3] = 0x60;
                break;
            case R.id.button2:
                data[3] = 0x61;
                break;
            case R.id.button3:
                data[3] = 0x62;
                break;
            case R.id.button4:
                data[3] = 0x63;
                break;
            case R.id.button5:
                data[3] = 0x64;
                break;
            case R.id.button6:
                data[3] = 0x65;
                break;
            case R.id.button7:
                data[3] = 0x66;
                break;
            case R.id.button8:
                data[3] = 0x67;
                break;
            case R.id.button9:
                data[3] = 0x68;
                break;
            case R.id.buttonA:
                data[3] = 0x69;
                break;
            case R.id.buttonB:
                data[3] = 0x6A;
                break;
            case R.id.buttonC:
                data[3] = 0x6B;
                break;
            case R.id.buttonD:
                data[3] = 0x6C;
                break;
            case R.id.buttonE:
                data[3] = 0x6D;
                break;
            default:
                return;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            data[3] = 0x00;
            sendCmdToCan(data, data.length);
        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
            sendCmdToCan(data, data.length);
        }
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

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

    private void ReadCarInfo(byte[] pData, int size) {
        // 方控
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 2) {
            handleSWCContinuePress();
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    @Override
    public void handleSWCPress(int keycode) {
        if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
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
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x04:
                if ( BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x05:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0F:// 下一曲，菜单下
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x10:// 上一曲，菜单左
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x11:// 下一曲，菜单右
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x12:// 上一曲，菜单OK
            case 0x80:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x5A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                break;
            case 0x72:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x73:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x74:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }

    }

    @Override
    public void handleSWCLongPress() {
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
            case Besturn16B50Decoder.SHORT_PRESS_RPT:// 长按RPT进导航
                PerformSWCKey(OpandoraKeyIndex.KEY_NAV);
                break;
            case OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP://语音长按接电话
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
                } else {
                    PerformSWCKey(OpandoraKeyIndex.KEY_CALL_ON);
                }
                break;
            default:
                break;
        }
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class
                    .getName());
        } else if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class
                    .getName());
        } else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class.getName());
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_park_n) {
            canActivity.switchFragment(Raise_FocusActiveParkFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_radio) {
            canActivity.switchFragment(CanRadioFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_cd) {
            canActivity.switchFragment(CanCDFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_power) {
            canActivity.switchFragment(RaiseFordHybridPowerFrag.class
                    .getName());
        }
    }

    private void ReadAirInfo_Rear(byte[] pData, int size) {
        air_obj_rear.windLevelMax(7);
        air_obj_rear.windLevel(Util.getData(pData[8], 4, 6));
        air_obj_rear.setLeftTemp(Util.getData(pData[8], 0, 3) + getStr(R.string.hw_haval_air_level));
        air_obj_rear.setRightTemp("REAR");
        air_obj_rear.LockRear(Util.getData(pData[6], 0));

        air_obj_rear.airPower(Util.getData(pData[8], 7));

        if ((air_obj_rear.getPowerFlag() == 1)
                && CanApp.air_show) {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
            mAirView_rear.Refresh();
        } else {
            if (mAirView_rear.getShow()) {
                mAirView_rear.HideMsg();
            }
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
    public IAir getAirBean_rear() {
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

    @Override
    public CanAirWindowDisp getAirWindow() {
        if (mAirView == null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        }
        return mAirView;
    }

    @Override
    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.rearDisFog(Util.getData(pData[2],4));
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.dual(Util.getData(pData[2], 2));
        air_obj.maxFront(Util.getData(pData[2], 1));

        air_obj.windMode(dealWindMode(Util.getData(pData[3],5,7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3],0,3));
        temp_unit = Util.getData(pData[6], 6, 6); // 0 摄氏度 1 华氏度
        step = 0.5f;
        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LO");
        } else if ((pData[4] & 0xFF) == 0x7F) {
            air_obj.setLeftTemp("HI");
        } else if ((pData[4] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("--");
        } else {
            float temp = Util.get1byteToShort(pData[4]) * step;
            if (temp_unit == 1) {
                air_obj.setLeftTemp("" + temp + "℉");
            } else {
                air_obj.setLeftTemp("" + temp + "℃");
            }
        }

        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LO");
        } else if ((pData[5] & 0xFF) == 0x7F) {
            air_obj.setRightTemp("HI");
        } else if ((pData[5] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("--");
        } else {
            float temp = Util.get1byteToShort(pData[5]) * step;
            if (temp_unit == 1) {
                air_obj.setRightTemp("" + temp + "℉");
            } else {
                air_obj.setRightTemp("" + temp + "℃");
            }
        }

        if(Util.getData(pData[6],2) == 1) {
            air_obj.ACMax(2);
        }else {
            air_obj.ACMax(0);
        }


        int outdoorData = pData[7];
        if (outdoorData != old_outdoor_data) {
            if (temp_unit == 0) {
                mCanbusData.outdoortemp = String.format("%d", outdoorData)
                        + mServiceContext.getString(R.string.Centigrade);
            } else if (temp_unit == 1) {
                outdoorData = (int) (((float) outdoorData) * 1.8f + 32);
                mCanbusData.outdoortemp = String.format("%d", outdoorData)
                        + mServiceContext.getString(R.string.Fahrenheit);
            }
            if (pData[7] < (byte) -40 || pData[7] > 86) {//范围外显示--
                mCanbusData.outdoortemp = "--";
            }
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data = outdoorData;
        }

        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                && CanApp.air_show && Util.getData(pData[3], 4, 4) == 1) {
            if (mAirView_rear.getShow()) {
                mAirView_rear.HideMsg();
            }
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }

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

    private void ReadRadarInfo(byte[] pData, int size) {

        if (pData[0] == 0x22) {
            //后雷达
            mRadarVedioView.mRearLeft = calRadarData(pData[2]);
            mRadarVedioView.mRearMidLeft = calRadarData(pData[3]);
            mRadarVedioView.mRearMidRight = calRadarData(pData[4]);
            mRadarVedioView.mRearRight = calRadarData(pData[5]);
            mFrontRadarView.mRearLeft = calRadarData(pData[2]);
            mFrontRadarView.mRearMidLeft = calRadarData(pData[3]);
            mFrontRadarView.mRearMidRight = calRadarData(pData[4]);
            mFrontRadarView.mRearRight = calRadarData(pData[5]);
        }
        //前雷达
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = calRadarData(pData[2]);
            mRadarVedioView.mFrontMidLeft = calRadarData(pData[3]);
            mRadarVedioView.mFrontMidRight = calRadarData(pData[4]);
            mRadarVedioView.mFrontRight = calRadarData(pData[5]);
            mRadarVedioView.mFrontLeftWide = calRadarData(pData[7]);
            mRadarVedioView.mFrontRightWide = calRadarData(pData[6]);

            mFrontRadarView.mFrontLeft = calRadarData(pData[2]);
            mFrontRadarView.mFrontMidLeft = calRadarData(pData[3]);
            mFrontRadarView.mFrontMidRight = calRadarData(pData[4]);
            mFrontRadarView.mFrontRight = calRadarData(pData[5]);
            mFrontRadarView.mFrontLeftWide = calRadarData(pData[7]);
            mFrontRadarView.mFrontRightWide = calRadarData(pData[6]);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }
    }

    private int calRadarData(int data) {
        int result = 0;
        if (data == 0x01) {
            result = 6;
        } else if (data <= 0x07 && data >= 0x02) {
            result = 5;
        } else if (data <= 0x0D && data >= 0x08) {
            result = 4;
        } else if (data <= 0x13 && data >= 0x0E) {
            result = 3;
        } else if (data <= 0x19 && data >= 0x14) {
            result = 2;
        } else if (data <= 0x1F && data >= 0x1A) {
            result = 1;
        }
        return result;
    }

    private void ReadDoorInfo(byte[] pData, int size) {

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
            if (old_door_data != Util.getData(pData[2], 3, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[2], 3, 7);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        if ((pData[0] & 0xff) == 0x24) {
            item_mile_unit.setItemIndex(Util.getData(pData[4], 7, 7));
        } else if ((pData[0] & 0xff) == 0x27) {
            switch (pData[2]) {
                case 0x02:
                    item_language.setItemIndex(0);
                    break;
                case 0x03:
                    item_language.setItemIndex(1);
                    break;
                case 0x04:
                    item_language.setItemIndex(2);
                    break;
                case 0x05:
                    item_language.setItemIndex(3);
                    break;
                case 0x06:
                    item_language.setItemIndex(4);
                    break;
                case 0x07:
                    item_language.setItemIndex(5);
                    break;
                case 0x08:
                    item_language.setItemIndex(6);
                    break;
                case 0x09:
                    item_language.setItemIndex(7);
                    break;
                case 0x0A:
                    item_language.setItemIndex(8);
                    break;
                case 0x0B:
                    item_language.setItemIndex(9);
                    break;
                case 0x0C:
                    item_language.setItemIndex(10);
                    break;
                case 0x0E:
                    item_language.setItemIndex(11);
                    break;
                case 0x12:
                    item_language.setItemIndex(12);
                    break;
                case 0x16:
                    item_language.setItemIndex(13);
                    break;
                case 0x17:
                    item_language.setItemIndex(14);
                    break;
                case 0x1B:
                    item_language.setItemIndex(15);
                    break;
                case 0x1C:
                    item_language.setItemIndex(16);
                    break;
            }
        } else if ((pData[0] & 0xff) == 0x63) {
            item_news.setItemIndex(Util.getData(pData[6], 6));
            item_dsp_bearing.setItemIndex(Util.getData(pData[6], 7));
            item_speed_sensing_volume_compensation.setShowValue(Util.getData(pData[5], 0, 3) + "");
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void initSetting() {
        item_mile_unit.setItemTitle(getStr(R.string.raise_ford_mile_unit));
        String[][] mile_unit = {
                {getStr(R.string.hw_ford_kmile), getStr(R.string.hw_ford_mile)},
                {"C602A30E", "C602A30F"}};
        item_mile_unit.setItemDialogStr(mile_unit);


        item_dvd_source.setItemTitle(getStr(R.string.dvd_source));
        String[][] strDvdSource = {
                {getStr(R.string.post_installed_host), getStr(R.string.original_car_source)},
                {"C602A600", "C602A601"}};
        item_dvd_source.setItemDialogStr(strDvdSource);

        item_dvd_video.setItemTitle("DVD" + getStr(R.string.video));
        String[][] strDvdVideo = {
                {"SYNC", "CVBS"},
                {"C602A700", "C602A701"}};
        item_dvd_video.setItemDialogStr(strDvdVideo);

        item_language.setItemTitle(getStr(R.string.hw_gm_private_language));
        String[][] str_language = {
                {getStr(R.string.bnr_lang_english_uk), getStr(R.string.bnr_lang_english_us),
                        getStr(R.string.German), getStr(R.string.Italian),
                        getStr(R.string.French), getStr(R.string.French_US),
                        getStr(R.string.raise_language_spanish), getStr(R.string.Spanish_US),
                        getStr(R.string.Turkish), getStr(R.string.Russian),
                        getStr(R.string.Dutch), getStr(R.string.Polish),
                        getStr(R.string.Swedish), getStr(R.string.Portuguese),
                        getStr(R.string.portugues_do_brasil), getStr(R.string.Chinese),
                        getStr(R.string.ChineseTW)
                },
                {"C602A40200", "C602A40300", "C602A40400", "C602A40500", "C602A40600",
                        "C602A40700", "C602A40800", "C602A40900", "C602A40A00", "C602A40B00",
                        "C602A40C00", "C602A40E00", "C602A41200", "C602A41600", "C602A41700"
                        , "C602A41B00", "C602A41C00"}
        };
        item_language.setItemDialogStr(str_language);

        item_news.setItemTitle(getStr(R.string.title_news));
        String[][] str_news = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C0020700", "C0020701"}};
        item_news.setItemDialogStr(str_news);

        item_dsp_bearing.setItemTitle(getStr(R.string.dsp_bearing));
        String[][] str_dsp_bearing = {
                {getStr(R.string.overall_optimization), getStr(R.string.optimize_driving_position)},
                {"C0020600", "C0020601"}};
        item_dsp_bearing.setItemDialogStr(str_dsp_bearing);

        item_speed_sensing_volume_compensation.setItemTitle(getStr(R.string.speed_sensing_volume_compensation));
        Object[][] object = {{"1"}
                , {"000000"}};
        item_speed_sensing_volume_compensation.setItemTitleRid(R.string.speed_sensing_volume_compensation);
        item_speed_sensing_volume_compensation.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_speed_sensing_volume_compensation.setItemIndexMax(7);
        item_speed_sensing_volume_compensation.setItemIndexMin(0);
        item_speed_sensing_volume_compensation.setItemDialogObject(object);
        item_speed_sensing_volume_compensation.setShowValue("0");

        int carSetValue = (Integer) mSharedPreferencesUtil.get("Luzheng_ford_carset", 0);
        item_car_setting.setItemTitle(getStr(R.string.set_cartype));
        String[][] str_carset = {
                {getStr(R.string.carset_low), getStr(R.string.carset_high)},
                {"", ""}};
        item_car_setting.setItemDialogStr(str_carset);
        item_car_setting.setItemIndex(carSetValue);

        int carAirValue = (Integer) mSharedPreferencesUtil.get("Luzheng_ford_carair", 0);
        item_Air.setItemTitle(getStr(R.string.GMAir));
        String[][] str_Air = {
                {getStr(R.string.hw_gm_auto), getStr(R.string.hw_gm_mannual)},
                {"", ""}};
        item_Air.setItemDialogStr(str_Air);
        item_Air.setItemIndex(carAirValue);

        int lamp_bright = (Integer) mSharedPreferencesUtil.get("Luzheng_ford_atoms_lamp_bright", 0);
        Object[][] atoms_lamp_bright = {{R.string.space}, {"C602B1"}};
        item_atoms_lamp_bright.setItemDialogObject(atoms_lamp_bright);
        item_atoms_lamp_bright.setItemTitle(getStr(R.string.bnr_ford_atoms_brightness));
        item_atoms_lamp_bright.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
        item_atoms_lamp_bright.setItemIndexMax(100);
        item_atoms_lamp_bright.setItemIndexMin(0);
        item_atoms_lamp_bright.setItemIndexSetup(1);
        item_atoms_lamp_bright.setItemIndex(lamp_bright);

        int amp_color = (Integer) mSharedPreferencesUtil.get("Luzheng_ford_atoms_lamp_color", 0);
        item_atoms_lamp_color.setItemTitle(getStr(R.string.bnr_ford_atoms_color));
        String[][] str_atoms_color = {
                {getStr(R.string.bnr_atmos_lamp_blue1), getStr(R.string.bnr_atmos_lamp_orange), getStr(R.string.bnr_atmos_lamp_blue2),
                        getStr(R.string.bnr_atmos_lamp_red), getStr(R.string.bnr_atmos_lamp_green), getStr(R.string.bnr_atmos_lamp_blue3),
                        getStr(R.string.bnr_atmos_lamp_purple)},
                {"C602B201", "C602B202", "C602B203", "C602B204", "C602B205", "C602B206", "C602B207"}
        };
        item_atoms_lamp_color.setItemDialogStr(str_atoms_color);
        item_atoms_lamp_color.setItemIndex(amp_color);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_mile_unit);
        settingList = addToSettingItem(settingList, item_language);
        settingList = addToSettingItem(settingList, item_news);
        settingList = addToSettingItem(settingList, item_dsp_bearing);
        settingList = addToSettingItem(settingList, item_speed_sensing_volume_compensation);
        settingList = addToSettingItem(settingList, item_car_setting);
        settingList = addToSettingItem(settingList, item_Air);
        settingList = addToSettingItem(settingList, item_atoms_lamp_bright);
        settingList = addToSettingItem(settingList, item_atoms_lamp_color);

        menuSetting.setMenuTitle(getStr(R.string.kia_po_setting));
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    private void ReadCarMsg(byte[] pData, int size) {

        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }

        if (pData[0] == 0x25) {
            info_front_radar.setTitle(getStr(R.string.front_radar_work_state));
            info_front_radar.setValue(Util.getData(pData[2], 2) == 1 ? getStr(R.string.hw_gm_open) : getStr(R.string.hw_gm_close));
            if (!myCarInfoList.contains(info_front_radar)) {
                myCarInfoList.add(info_front_radar);
            }

            info_rear_radar.setTitle(getStr(R.string.rear_radar_work_state));
            info_rear_radar.setValue(Util.getData(pData[2], 3) == 1 ? getStr(R.string.hw_gm_open) : getStr(R.string.hw_gm_close));
            if (!myCarInfoList.contains(info_rear_radar)) {
                myCarInfoList.add(info_rear_radar);
            }

        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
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
        isoString = new String(data, StandardCharsets.ISO_8859_1);
        Log.i(TAG, "version " + isoString);
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     *
     * @param
     */
    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(pData[3], pData[2]);
        if (Util.getData(pData[3], 7) == 1) {
            direction = 1;
            eps = (65536 - eps);
            eps = eps / 128;
        } else {
            direction = -1;
            eps = eps / 128;
        }
        if (eps > 54) {
            eps = 54;
        }
        // Log.i(TAG, "esp "+eps);
        // Log.i(TAG, "direction "+direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0xC6;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = (byte) 0xAC;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x02;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x03;
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x04;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x05;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x06;
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x07;
                }
                break;
            case R.id.air_set_air_off_on_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x11;
                }
                break;
            case R.id.air_set_left_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x13;
                }
                break;
            case R.id.air_set_left_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x14;
                }
                break;
            case R.id.air_set_fan_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x15;
                }
                break;
            case R.id.air_set_fan_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x16;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x17;
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x18;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x31;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x32;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x33;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x34;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x35;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x36;
                }
                break;
            case R.id.air_set_wind_up:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x37;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x38;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x39;
                }
                break;

            case R.id.air_set_steer:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x29;
                }
                break;
            case R.id.air_set_left_heat:
                break;

        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }

        return super.callBackOnTouch(v, event);
    }

    private void ReadEqInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mEqDataInfo.m_bSpeedOfLinkage = (byte) Util.getData(pData[6], 0, 2);
        mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);
        mEqDataInfo.m_bTre = (byte) Util.getData(pData[5], 4, 7);
        mEqDataInfo.m_bMid = (byte) Util.getData(pData[3], 0, 3);
        mEqDataInfo.m_bBass = (byte) Util.getData(pData[3], 4, 7);
        mEqDataInfo.m_bFad = (byte) Util.getData(pData[4], 4, 7);
        mEqDataInfo.m_bBal = (byte) Util.getData(pData[4], 0, 3);
        mEqDataInfo.m_bCurrVol = pData[2];
        mEqDataInfo.m_bMute = (byte) Util.getData(pData[6], 4);
        mEqDataInfo.m_bSurroundSound = (byte) Util.getData(pData[6], 3);
        mEqDataInfo.m_bOnOffTemp = (byte) Util.getData(pData[6], 5);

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
                Rid = R.string.eq_pop_rock;
                break;
            case 2:
                Rid = R.string.popular;
                break;
            case 3:
                Rid = R.string.classical1;
                break;
            case 4:
                Rid = R.string.dialogue;
                break;
            default:
                break;
        }
        return Rid;
    }

    @Override
    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    private void initRadio() {
        mRadioData = new RadioData();
        //频点显示
        mRadioData.setItem_tv_freq(new RadioItem());
        mRadioData.getItem_tv_freq().setVisible(true);
        //波段显示
        mRadioData.setItem_tv_type(new RadioItem());
        mRadioData.getItem_tv_type().setVisible(true);
        //单位显示
        mRadioData.setItem_tv_unit(new RadioItem());
        mRadioData.getItem_tv_unit().setVisible(true);
        //预存台 设置6个并显示
        mRadioData.setNum_preset(6);
        ArrayList<I_Radio_Item> list_pre_item = new ArrayList<I_Radio_Item>();
        for (int index = 0; index < mRadioData.getNum_preset(); index++) {
            I_Radio_Item item = new RadioItem();
            item.setVisible(true);
            list_pre_item.add(item);
        }
        mRadioData.setList_preset_item(list_pre_item);
        //临时文本显示
        mRadioData.setItem_tv_temp(new RadioItem());
        mRadioData.getItem_tv_temp().setVisible(true);
        //搜台图标
        mRadioData.setItem_status_scan(new RadioItem());
        mRadioData.getItem_status_scan().setVisible(false);
        //立体声图标
        mRadioData.setItem_status_stereo(new RadioItem());
        mRadioData.getItem_status_stereo().setVisible(false);
        //PS图标
        mRadioData.setItem_status_ps(new RadioItem());
        mRadioData.getItem_status_ps().setVisible(false);
    }

    private void readRadioInfo(byte[] pData) {
        if (pData[0] == 0x60) {
            switch (pData[2] & 0xFF) {
                case 0:
                    band = 0;
                    mRadioData.getItem_tv_type().setText("FM");
                    break;
                case 1:
                    band = 1;
                    mRadioData.getItem_tv_type().setText("FM1");
                    break;
                case 2:
                    band = 2;
                    mRadioData.getItem_tv_type().setText("FM2");
                    break;
                case 3:
                    band = 3;
                    mRadioData.getItem_tv_type().setText("AM1");
                    break;
                case 4:
                    band = 4;
                    mRadioData.getItem_tv_type().setText("AM2");
                    break;
            }
            int value = Util.get2byteToInt(pData[4], pData[5]);
            if ((pData[2] & 0xFF) <= 2) {//FM
                float freq = value / 100.00f;
                mRadioData.getItem_tv_freq().setText("" + freq);
                mRadioData.getItem_tv_unit().setText("MHz");
            } else {//AM
                mRadioData.getItem_tv_freq().setText("" + value);
                mRadioData.getItem_tv_unit().setText("KHz");
            }
            selectIndex = pData[6] & 0xFF;
            for (int i = 0; i < mRadioData.getList_preset_item().size(); i++) {
                mRadioData.getList_preset_item().get(i).setChecked(false);
                mRadioData.getList_preset_item().get(i).setBackground(R.drawable.radio_preset_n);
            }
            if (selectIndex >= 1 && selectIndex <= 6) {
                mRadioData.getList_preset_item().get(selectIndex - 1).setChecked(true);
                mRadioData.getList_preset_item().get(selectIndex - 1).setBackground(R.drawable.radio_preset_p);
            }
            if ((pData[3] & 0xFF) == 1) {
                mRadioData.getItem_tv_temp().setText("SEEK");
            } else if ((pData[3] & 0xFF) == 2) {
                mRadioData.getItem_tv_temp().setText(getStr(R.string.fast_browsing));
            } else {
                mRadioData.getItem_tv_temp().setText(getStr(R.string.ODB_Normal));
            }

        } else if (pData[0] == 0x61) {
            writePresetValue(pData[3], Util.getStrFromASCII(pData, pData.length));

        }

        mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
        NotifyUI(mCanbusData, 0);
    }

    private void writePresetValue(int position, String value) {
        item_temp = mRadioData.getList_preset_item().get(position - 1);
        if (band == 0) {
            item_temp.setText(value + "");
        } else {
            item_temp.setText(value + "");
        }
        if (selectIndex == position) {
            item_temp.setChecked(true);
            item_temp.setBackground(R.drawable.radio_preset_p);
        } else {
            item_temp.setChecked(false);
            item_temp.setBackground(R.drawable.radio_preset_n);
        }
    }

    @Override
    public CD_Data getCdData() {
        return mCD_data;
    }

    private void initCdData() {
        mCD_data = new CD_Data();
        mCD_data.setItem_status(new CD_Item());
        mCD_data.getItem_status().setVisible(true);

        mCD_data.setItem_tv_current_time(new CD_Item());
        mCD_data.getItem_tv_current_time().setVisible(true);

        mCD_data.setItem_tv_total_time(new CD_Item());
        mCD_data.getItem_tv_total_time().setVisible(false);

        mCD_data.setItem_progressbar_time(new CD_Item_Bar());
        mCD_data.getItem_progressbar_time().setVisible(false);

        mCD_data.setItem_other_msg(new CD_Item());
        mCD_data.getItem_other_msg().setVisible(true);

        mCD_data.setItem_tv_id3_index_msg(new CD_Item());
        mCD_data.getItem_tv_id3_index_msg().setVisible(true);

        mCD_data.setItem_btn_play(new CD_Item());
        mCD_data.getItem_btn_play().setText("FF FR STOP");
        mCD_data.getItem_btn_play().setVisible(true);
        mCD_data.setItem_btn_pause(new CD_Item());
        mCD_data.getItem_btn_pause().setText("EJECT");
        mCD_data.getItem_btn_pause().setVisible(true);
        mCD_data.setItem_btn_pre(new CD_Item());
        mCD_data.getItem_btn_pre().setVisible(true);
        mCD_data.setItem_btn_next(new CD_Item());
        mCD_data.getItem_btn_next().setVisible(true);
        mCD_data.setItem_btn_seek_down(new CD_Item());
        mCD_data.getItem_btn_seek_down().setText("FR");
        mCD_data.getItem_btn_seek_down().setVisible(true);
        mCD_data.setItem_btn_seek_up(new CD_Item());
        mCD_data.getItem_btn_seek_up().setText("FF");
        mCD_data.getItem_btn_seek_up().setVisible(true);
        mCD_data.setItem_btn_repeat(new CD_Item());
        mCD_data.getItem_btn_repeat().setVisible(true);
        mCD_data.setItem_btn_random(new CD_Item());
        mCD_data.getItem_btn_random().setVisible(true);
        //
        mCD_data.setItem_btn_temp_one(new CD_Item());
        mCD_data.getItem_btn_temp_one().setVisible(true);
        mCD_data.getItem_btn_temp_one().setText(getStr(R.string.fast_browsing));
    }

    private void readCdInfo(byte[] pData) {
        String discState = "";
        switch (pData[3] & 0xff) {
            case 0x00:
                discState = getStr(R.string.media_mdi_play);
                break;
            case 0x01:
                discState = getStr(R.string.bnr_jp_quick_next);
                break;
            case 0x02:
                discState = getStr(R.string.bnr_jp_quick_pre);
                break;
            case 0x03:
                discState = getStr(R.string.bnr_jp_pause);
                break;
            case 0x04:
                discState = getStr(R.string.bnr_jp_cd_stop);
                break;
            case 0x05:
                discState = getStr(R.string.dogen_crown_loading);
                break;
        }
        mCD_data.getItem_status().setText(discState);
        mRandom = Util.getData(pData[4], 6) == 1;
        mRepeat = Util.getData(pData[4], 7) == 1;
        if (mRandom) {
            mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
        } else {
            mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_n);
        }
        if (mRepeat) {
            mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
        } else {
            mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_n);
        }
        int curMin = pData[7] & 0xFF;
        int curSec = pData[8] & 0xFF;
        mCD_data.getItem_tv_current_time().setText(curMin + ":" + curSec);
        mCD_data.getItem_tv_total_time().setVisible(false);
        mCD_data.getItem_tv_id3_index_msg().setText(pData[5]
                + "/" + pData[6]);

        String cdState = "";
        switch (pData[2] & 0xff) {
            case 0x00:
                cdState = getStr(R.string.no_display);
                break;
            case 0x01:
                cdState = getStr(R.string.no_cd);
                break;
            case 0x02:
                cdState = getStr(R.string.bnr_mazda_play_status_3);
                break;
            case 0x03:
                cdState = getStr(R.string.remove_disc);
                break;
            case 0x04:
                cdState = getStr(R.string.bnr_jp_loading);
                break;
            case 0x05:
                cdState = getStr(R.string.disc_read_normally);
                break;
            case 0x06:
                cdState = getStr(R.string.disc_read_failure);
                break;

        }
        mCD_data.getItem_other_msg().setText(cdState);

        mFast = Util.getData(pData[4], 5) == 1;
        if (mFast) {
            mCD_data.getItem_btn_temp_one().setBackground(R.drawable.radio_preset_p);
        } else {
            mCD_data.getItem_btn_temp_one().setBackground(R.drawable.radio_preset_n);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackOnRadioClick(View v) {
        byte[] data = new byte[4];
        data[0] = (byte) 0xC0;
        data[1] = 0x02;
        data[2] = 0x0D;
        switch (v.getId()) {
            case R.id.btn_radio_seek_up:
                data[3] = 0x0A;
                break;
            case R.id.btn_radio_seek_down:
                data[3] = 0x09;
                break;
            case R.id.btn_type:
                if (band < 4) {//AM
                    data[3] = (byte) (band + 1);
                } else {//FM
                    data[3] = 0;
                }
                break;
            case R.id.btn_pre_set_1:
                data[3] = 0x21;
                break;
            case R.id.btn_pre_set_2:
                data[3] = 0x22;
                break;
            case R.id.btn_pre_set_3:
                data[3] = 0x23;
                break;
            case R.id.btn_pre_set_4:
                data[3] = 0x24;
                break;
            case R.id.btn_pre_set_5:
                data[3] = 0x25;
                break;
            case R.id.btn_pre_set_6:
                data[3] = 0x26;
                break;
            case R.id.btn_scan:
                data[3] = 0x07;
                break;
            case R.id.btn_save:
                data[3] = 0x05;
                break;
            case R.id.btn_loc:
                data[3] = 0x06;
                break;
        }
        sendCmdToCan(data, data.length);
    }

    @Override
    public void callBackOnRadioLongClick(View v) {
        super.callBackOnRadioLongClick(v);
        byte[] data = new byte[4];
        data[0] = (byte) 0xC0;
        data[1] = 0x02;
        data[2] = 0x0D;
        switch (v.getId()) {
            case R.id.btn_radio_seek_up:
                data[3] = 0x0B;
                break;
            case R.id.btn_radio_seek_down:
                data[3] = 0x0C;
                break;
            case R.id.btn_pre_set_1:
                data[3] = 0x31;
                break;
            case R.id.btn_pre_set_2:
                data[3] = 0x32;
                break;
            case R.id.btn_pre_set_3:
                data[3] = 0x33;
                break;
            case R.id.btn_pre_set_4:
                data[3] = 0x34;
                break;
            case R.id.btn_pre_set_5:
                data[3] = 0x35;
                break;
            case R.id.btn_pre_set_6:
                data[3] = 0x36;
                break;
        }
        sendCmdToCan(data, data.length);
    }

    @Override
    public void callBackOnCDClick(View v) {
        super.callBackOnCDClick(v);
        byte[] data = new byte[4];
        data[0] = (byte) 0xC0;
        data[1] = 0x02;
        data[2] = 0x0E;
        switch (v.getId()) {
            case R.id.btn_pre:
                data[3] = 0x07;
                break;
            case R.id.btn_next:
                data[3] = 0x06;
                break;
            case R.id.btn_play:
                data[3] = 0x0A;
                break;
            case R.id.btn_pause:
                data[3] = 0x0B;
                break;
            case R.id.btn_repeat:
                if (mRepeat) {
                    mRepeat = false;
                    data[3] = 0x01;
                } else {
                    mRepeat = true;
                    data[3] = 0x00;
                }
                break;
            case R.id.btn_random:
                if (mRandom) {
                    mRandom = false;
                    data[3] = 0x03;
                } else {
                    mRandom = true;
                    data[3] = 0x02;
                }
                break;
            case R.id.btn_seek_down:
                data[3] = 0x09;
                break;
            case R.id.btn_seek_up:
                data[3] = 0x08;
                break;
            case R.id.btn_temp_one:
                if (mFast) {
                    mFast = false;
                    data[3] = 0x05;
                } else {
                    mFast = true;
                    data[3] = 0x04;
                }
                return;
        }
        sendCmdToCan(data, data.length);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);
        byte[] data = new byte[4];
        data[0] = (byte) 0xC0;
        data[1] = 0x02;
        data[2] = 0x0B;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.speed_sensing_volume_compensation))) {
            int value = Integer.parseInt(item_speed_sensing_volume_compensation.getShowValue());
            if (value > 0) {
                value--;
                item_speed_sensing_volume_compensation.setShowValue(value + "");
                data[3] = (byte) value;
                sendCmdToCan(data, data.length);
            }

        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        byte[] data = new byte[4];
        data[0] = (byte) 0xC0;
        data[1] = 0x02;
        data[2] = 0x0B;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.speed_sensing_volume_compensation))) {
            int value = Integer.parseInt(item_speed_sensing_volume_compensation.getShowValue());
            if (value < 7) {
                value++;
                item_speed_sensing_volume_compensation.setShowValue(value + "");
                data[3] = (byte) value;
                sendCmdToCan(data, data.length);
            }

        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(
                getStr(R.string.set_cartype))) {
            item_car_setting.setItemIndex(which);
            carSet = which;
            mSharedPreferencesUtil.put("Luzheng_ford_carset", which);
            byte[] data = new byte[4];
            data[0] = (byte) 0xC1;
            data[1] = 0x02;
            data[2] = (byte) ((carSet << 7) | (carAir << 6));
            data[3] = 0;
            sendCmdToCan(data, data.length);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.GMAir))) {
            item_Air.setItemIndex(which);
            carAir = which;
            mSharedPreferencesUtil.put("Luzheng_ford_carair", which);
            byte[] data = new byte[4];
            data[0] = (byte) 0xC1;
            data[1] = 0x02;
            data[2] = (byte) ((carSet << 7) | (carAir << 6));
            data[3] = 0;
            sendCmdToCan(data, data.length);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.bnr_ford_atoms_brightness))) {
            item_atoms_lamp_bright.setItemIndex(which);
            mSharedPreferencesUtil.put("Luzheng_ford_atoms_lamp_bright", which);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.bnr_ford_atoms_color))) {
            item_atoms_lamp_color.setItemIndex(which);
            mSharedPreferencesUtil.put("Luzheng_ford_atoms_lamp_color", which);
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[4];
            data[0] = (byte) 0xC0;
            data[1] = 0x02;
            data[2] = 0x00;
            switch (v.getId()) {
                case R.id.btn_treb_add:
                    data[2] = 0x03;
                    if (mEqDataInfo.m_bTre >= 0x0d) {
                        data[3] = 0x0e;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre <= 1) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre - 1);
                    }
                    data[2] = 0x03;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid >= 0x0d) {
                        data[3] = 0X0E;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid + 1);
                    }
                    data[2] = 0x02;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid <= 1) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid - 1);
                    }
                    data[2] = 0x02;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass >= 0x0d) {
                        data[3] = 0x0e;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass + 1);
                    }
                    data[2] = 0x01;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass <= 1) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass - 1);
                    }
                    data[2] = 0x01;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_up:
                    if (mEqDataInfo.m_bFad <= 1) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad - 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_down:
                    if (mEqDataInfo.m_bFad >= 13) {
                        data[3] = 0x0e;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad + 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;

                case R.id.btn_balance_right:
                    if (mEqDataInfo.m_bBal >= 13) {
                        data[3] = 0x0e;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal + 1);
                    }
                    data[2] = 0x05;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_left:
                    if (mEqDataInfo.m_bBal <= 1) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal - 1);
                    }
                    data[2] = 0x05;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_add:
                    if (mEqDataInfo.m_bCurrVol <= 29) {
                        data[3] = 0x01;
                        data[2] = 0x00;
                        sendCmdToCan(data, data.length);
                    }

                    break;
                case R.id.btn_vol_sub:
                    if (mEqDataInfo.m_bCurrVol >= 1) {
                        data[3] = 0x00;
                        data[2] = 0x00;
                        sendCmdToCan(data, data.length);
                    }
                    break;

                case R.id.btn_speed_add:
                    data[2] = (byte) 0x0A;
                    if (mEqDataInfo.m_bSpeedOfLinkage < 4) {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
                        sendCmdToCan(data, data.length);
                    }
                    break;

                case R.id.btn_speed_sub:
                    data[2] = (byte) 0x0A;
                    if (mEqDataInfo.m_bSpeedOfLinkage > 0) {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage - 1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.tv_mute:
                    data[2] = (byte) 0x09;
                    if (mEqDataInfo.m_bMute == 1) {
                        data[3] = 0;
                    } else {
                        data[3] = 0x01;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = (byte) 0x0c;
                    if (mEqDataInfo.m_bSurroundSound == 1) {
                        data[3] = 0;
                    } else {
                        data[3] = 0x01;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_on_off_temp:
                    data[2] = (byte) 0x08;
                    if (mEqDataInfo.m_bOnOffTemp == 1) {
                        data[3] = 0;
                    } else {
                        data[3] = 0x01;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                default:
                    break;
            }
        }
    }
}
