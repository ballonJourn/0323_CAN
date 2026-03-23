package com.hcn.autocan.tangdu.TOYOTA;

import static android.carsource.McuConstant.K_MUTE;
import static android.carsource.McuConstant.K_POWER;
import static android.carsource.McuConstant.K_VIDEO;

import android.content.Context;
import android.os.Message;
import android.text.format.Time;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class TDToyotaLexusDecoder extends CanDataBaseDecorder {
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
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_back_heat,
            R.id.air_set_auto,
            R.id.air_set_fornt_heat,
            R.id.air_set_ac,
            R.id.air_set_cycle_btn,
            R.id.air_set_air_off_on,
            R.id.air_set_wind_mode,
            R.id.air_set_dual,
            R.id.air_set_filter,
            R.id.air_set_rear,
            R.id.air_set_rear_switch,
            R.id.air_set_auto_rear,
            R.id.air_set_manual_status_rear,

    };
    int[] VISIBLE_ID_4zone = {
            R.id.air_set_back_heat,
            R.id.air_set_auto,
            R.id.air_set_fornt_heat,
            R.id.air_set_ac,
            R.id.air_set_cycle_btn,
            R.id.air_set_air_off_on,
            R.id.air_set_wind_mode,
            R.id.air_set_dual,
            R.id.air_set_filter,
            R.id.air_set_rear,
            R.id.air_set_rear_switch,
            R.id.air_set_auto_rear,
            R.id.air_set_manual_status_rear,
            R.id.air_set_auto_swing,
            R.id.air_set_wind_mode_right,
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
    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    ArrayList<ICarInfoItem> myCarInfoList = null;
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
    private int carSet = 0;
    private int carAir = 0;

    public TDToyotaLexusDecoder(Context mContext) {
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
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    char mX = (char) (event.getX() / Util.getResolutionX() * 255);
                    char mY = (char) (event.getY() / Util.getResolutionY() * 255);
                    byte[] data = new byte[5];
                    data[0] = (byte) 0x85;
                    data[1] = 0x03;
                    data[2] = (byte) mX;
                    data[3] = (byte) mY;
                    data[4] = 0X01;
                    sendCmdToCan(data, data.length);
                }
            }
        });

        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_07_15_LANDCRUISER_High || CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_16_20_LANDCRUISER_High){
            air_obj.setVisibleID(VISIBLE_ID_4zone);
        }else {
            air_obj.setVisibleID(VISIBLE_ID);
        }
        air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);

        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();
        initRadio();
        initCdData();

        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxCurrVol = 65;
            mEqDataInfo.m_bMaxBalance = 15;
            mEqDataInfo.m_bMaxTre = 14;
            mEqDataInfo.m_bMinTre = 0;
            mEqDataInfo.m_bMaxBass = 14;
            mEqDataInfo.m_bMinBass = 0;
            mEqDataInfo.m_bMaxMid = 14;
            mEqDataInfo.m_bMinMid = 0;

            mEqDataInfo.m_bHaveMute = false;
            mEqDataInfo.m_bHaveReset = false;
            mEqDataInfo.m_bHaveResetAll = false;
            mEqDataInfo.m_bHaveSpeedOfLinkage = false;
            mEqDataInfo.m_bHaveSurroundSound = true;

            mEqDataInfo.m_bHaveBoom = false;
            mEqDataInfo.m_bHaveOnOffTemp = true;
            mEqDataInfo.title_onOffTemp = getStr(R.string.bnr_jp_eq_switch);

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
        if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_05_07_LANDCRUISER_High) {
            sendStringCmd("e20101");
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_05_07_LANDCRUISER_Mid) {
            sendStringCmd("e20102");
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_05_07_LANDCRUISER_Low_Manual) {
            sendStringCmd("e20103");
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_05_07_LANDCRUISER_Low_Auto) {
            sendStringCmd("e20104");
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_07_15_LANDCRUISER_High) {
            sendStringCmd("e20114");
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_16_20_LANDCRUISER_High) {
            sendStringCmd("e2011b");
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_13_Lexus_GX) {
            sendStringCmd("e2011c");
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_14_Lexus_GX) {
            sendStringCmd("e2011d");
        }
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
            case 0x16:
                ReadCarMsg(pData, size);
                break;
            case 0x1d:
            case 0x1e:
                ReadRadarInfo(pData, size);
                break;
            case 0x20:
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                break;
            case 0x28:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, 0);
                break;
            case (byte) 0x30:
                ReadVersionInfo(pData, size);
                break;
            case 0x31:
                ReadEqInfo(pData, size);
                break;
            case 0x32:
                ReadCarMsg(pData, size);
                break;
            case 0x50:
                ReadCarMsg(pData, size);
                break;
            case 0x61:
                readCdInfo(pData);
                break;
            case 0x62:
                readModeInfo(pData);
            case (byte) 0x66:
                ReadCarMsg(pData, size);
                break;
            case 0x68:
                ReadSettingInfo(pData, size);
                break;
            case (byte) 0X70:
                ReadCarMsg(pData, size);
                break;
        }
        return false;
    }

    private Time time = null;
    private int old_minute = -1;

    @Override
    public void TimeChangCallBack() {
        time = new Time();
        time.setToNow();
        if (old_minute == time.minute) {
            time = null;
            return;
        }

        byte[] srcCmd = new byte[8];
        srcCmd[0] = (byte) 0x82;
        srcCmd[1] = (byte) 0x06;

        srcCmd[2] = (byte) (time.year - 2000);
        srcCmd[3] = (byte) (time.month + 1);
        srcCmd[4] = (byte) time.monthDay;
        srcCmd[5] = (byte) time.hour;
        srcCmd[6] = (byte) time.minute;
        old_minute = time.minute;
//        srcCmd[7] = (byte) time.second;

        sendCmdToCan(srcCmd, srcCmd.length);
        time = null;
    }

    private void readModeInfo(byte[] pData) {
        if ((pData[2] & 0xff) == 1) {
            Util.goToFragment(mServiceContext, CanRadioFragment.class.getName());
            if ((pData[3] & 0xff) == 0x01) {
                switch (pData[4] & 0xFF) {
                    case 0x00:
                        band = 0;
                        mRadioData.getItem_tv_type().setText("FM");
                        break;
                    case 0x01:
                        band = 1;
                        mRadioData.getItem_tv_type().setText("FM1");
                        break;
                    case 0x02:
                        band = 2;
                        mRadioData.getItem_tv_type().setText("FM2");
                        break;
                    case 0x10:
                        band = 3;
                        mRadioData.getItem_tv_type().setText("AM");
                        break;
                    case 0x11:
                        band = 4;
                        mRadioData.getItem_tv_type().setText("AM1");
                        break;
                    case 0x12:
                        band = 5;
                        mRadioData.getItem_tv_type().setText("AM2");
                        break;
                }
                if ((pData[4] & 0xFF) <= 2) {//FM
                    writePresetValue(1, Util.get2byteToInt(pData[6], pData[5]) / 100.00f);
                    writePresetValue(2, Util.get2byteToInt(pData[8], pData[7]) / 100.00f);
                    writePresetValue(3, Util.get2byteToInt(pData[10], pData[9]) / 100.00f);
                    writePresetValue(4, Util.get2byteToInt(pData[12], pData[11]) / 100.00f);
                    writePresetValue(5, Util.get2byteToInt(pData[14], pData[13]) / 100.00f);
                    writePresetValue(6, Util.get2byteToInt(pData[16], pData[15]) / 100.00f);
                } else {
                    writePresetValue(1, Util.get2byteToInt(pData[6], pData[5]));
                    writePresetValue(2, Util.get2byteToInt(pData[8], pData[7]));
                    writePresetValue(3, Util.get2byteToInt(pData[10], pData[9]));
                    writePresetValue(4, Util.get2byteToInt(pData[12], pData[11]));
                    writePresetValue(5, Util.get2byteToInt(pData[14], pData[13]));
                    writePresetValue(6, Util.get2byteToInt(pData[16], pData[15]));
                }


            } else if ((pData[3] & 0xff) == 0x00) {
                switch (pData[4] & 0xFF) {
                    case 0x00:
                        band = 0;
                        mRadioData.getItem_tv_type().setText("FM");
                        break;
                    case 0x01:
                        band = 1;
                        mRadioData.getItem_tv_type().setText("FM1");
                        break;
                    case 0x02:
                        band = 2;
                        mRadioData.getItem_tv_type().setText("FM2");
                        break;
                    case 0x10:
                        band = 3;
                        mRadioData.getItem_tv_type().setText("AM");
                        break;
                    case 0x11:
                        band = 4;
                        mRadioData.getItem_tv_type().setText("AM1");
                        break;
                    case 0x12:
                        band = 5;
                        mRadioData.getItem_tv_type().setText("AM2");
                        break;
                }
                int value = Util.get2byteToInt(pData[7], pData[6]);
                if ((pData[4] & 0xFF) <= 2) {//FM
                    float freq = value / 100.00f;
                    mRadioData.getItem_tv_freq().setText("" + freq);
                    mRadioData.getItem_tv_unit().setText("MHz");
                } else {//AM
                    mRadioData.getItem_tv_freq().setText("" + value);
                    mRadioData.getItem_tv_unit().setText("KHz");
                }
            }


            mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
            NotifyUI(mCanbusData, 0);
        } else if ((pData[2] & 0xff) == 2) {
            //当前曲目号
            int curSong = Util.get2byteToInt(pData[9], pData[8]);
            mCD_data.getItem_tv_id3_index_msg().setText(getStr(R.string.xbs_cur_song) + curSong);
            //当前播放时间
            if (pData[13] == (byte) 0xFF || pData[14] == (byte) 0xFF || pData[15] == (byte) 0xFF) {
                mCD_data.getItem_tv_current_time().setText("--:--:--");
            } else {
                mCD_data.getItem_tv_current_time().setText(
                        (pData[13] & 0xFF) + ":" + (pData[14] & 0xFF) + ":" + (pData[15] & 0xFF));
            }
            //总时间
            if (pData[10] == (byte) 0xFF || pData[11] == (byte) 0xFF || pData[12] == (byte) 0xFF) {
                mCD_data.getItem_tv_total_time().setText("--:--:--");
            } else {
                mCD_data.getItem_tv_total_time().setText(
                        (pData[10] & 0xFF) + ":" + (pData[11] & 0xFF) + ":" + (pData[12] & 0xFF));
            }
            //循环状态
            if (Util.getData(pData[5], 4, 7) == 0) {
                mCD_data.getItem_btn_repeat().setText(getStr(R.string.repeat_1));
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_n);
            } else if (Util.getData(pData[5], 4, 7) == 1) {
                mCD_data.getItem_btn_repeat().setText(getStr(R.string.repeat_2));
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
            } else {
                mCD_data.getItem_btn_repeat().setText(getStr(R.string.bnr_hd_cd_sigal));
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
            }
            //播放模式
            if (Util.getData(pData[5], 0, 0) == 0) {
                mCD_data.getItem_btn_random().setText(getStr(R.string.random_1));
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_n);
            } else if (Util.getData(pData[5], 0, 3) == 1) {
                mCD_data.getItem_btn_random().setText(getStr(R.string.random_2));
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
            }
            mCanbusData.setRefreshType(CanBaseData.CanCDType);
            NotifyUI(mCanbusData, 0);
            Util.goToFragment(mServiceContext, CanCDFragment.class.getName());
        } else if ((pData[2] & 0xff) == 3) {
            PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
        } else if ((pData[2] & 0xff) == 4) {
            PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
        } else if ((pData[2] & 0xff) == 5) {

        }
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


    @Override
    public void onTouchVirtualButton(View v, MotionEvent event) {
        super.onTouchVirtualButton(v, event);
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        byte[] title_arr = new byte[10];
        title_arr[0] = (byte) 0xc0;
        title_arr[1] = 0x08;
        title_arr[2] = 0x08;
        title_arr[3] = 0x21;

        title_arr[4] = (byte) (MediaInfo.mCurrentIndex & 0xff);
        title_arr[5] = (byte) (MediaInfo.MediaInfo_TotalNum & 0xff);


        title_arr[7] = (byte) (mHour);
        title_arr[8] = (byte) (mMinute);
        title_arr[9] = (byte) (mSecond);

        sendCmdToCan(title_arr, title_arr.length);
        title_arr = null;
    }

    @Override
    public boolean RadioInfo() {
        byte[] cmdData = new byte[7];
        cmdData[0] = (byte) 0xC0;
        cmdData[1] = 0x08;
        cmdData[2] = 0x01;
        cmdData[3] = 0x01;
        if (RadioInfoData.RadioInfo_band < 3) {
            cmdData[4] = 0x00;
        } else {
            cmdData[4] = 0x10;
        }
        cmdData[5] = (byte) (RadioInfoData.RadioInfo_Freq % 256);
        cmdData[6] = (byte) (RadioInfoData.RadioInfo_Freq / 256);
        sendCmdToCan(cmdData, cmdData.length);
        return false;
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
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0a:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x87:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0xB1:
                mCurrentSWCKeyCode = K_VIDEO;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0xB2:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0xB3:
            case 0xB4:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0xB5:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0xB6:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0xB7:
                Util.goToFragment(mServiceContext, CanCDFragment.class.getName());
                break;
            case 0xB8:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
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
                if (CanDataBaseDecorder.BTinfo2.bt_status == CanDataBaseDecorder.BTinfo2.CALL_STATE_INCALL) {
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

    int old_rear_heat_data = 0;

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.setNanoe(Util.getData(pData[2], 4));
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.dual(Util.getData(pData[2], 2));
        air_obj.maxFront(Util.getData(pData[2], 1));
        air_obj.frontDisFog(Util.getData(pData[2], 0));
        if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_07_15_LANDCRUISER_High || CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_16_20_LANDCRUISER_High) {
            //4区空调
            if (Util.getData(pData[11],4) == 0){
                air_obj.windMode(dealWindMode4zone(Util.getData(pData[11], 0, 1)));
                air_obj.setWindModeRight(dealWindMode4zone(Util.getData(pData[11], 2, 3)));
            }else {
                air_obj.windMode(MyContants.WM_UP_DOWN);
                air_obj.setWindModeRight(MyContants.WM_UP_DOWN);
            }
            air_obj.setAutoSwing(Util.getData(pData[11],6));
        } else {
            air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        }
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));
        temp_unit = Util.getData(pData[6], 0); // 0 摄氏度 1 华氏度
        step = 0.5f;
        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LO");
        } else if ((pData[4] & 0xFF) == 0x1F) {
            air_obj.setLeftTemp("HI");
        } else if ((pData[4] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("--");
        } else if ((pData[4] & 0xFF) >= 0x01 && (pData[4] & 0xFF) <= 0x1D) {
            float temp = (float) (Util.get1byteToShort(pData[4]) * step + 17.5);
            if (temp_unit == 1) {
                air_obj.setLeftTemp("" + Util.get1byteToShort(pData[4]) + 64 + "℉");
            } else {
                air_obj.setLeftTemp("" + temp + "℃");
            }
        } else if ((pData[4] & 0xFF) >= 0x21 && (pData[4] & 0xFF) <= 0x26) {
            float temp = (float) (Util.get1byteToShort(pData[4]) * step - 1.5);
            if (temp_unit == 1) {
                air_obj.setLeftTemp("" + Util.get1byteToShort(pData[4]) + 26 + "℉");
            } else {
                air_obj.setLeftTemp("" + temp + "℃");
            }
        }

        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LO");
        } else if ((pData[5] & 0xFF) == 0x1F) {
            air_obj.setRightTemp("HI");
        } else if ((pData[5] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("--");
        } else if ((pData[5] & 0xFF) >= 0x01 && (pData[5] & 0xFF) <= 0x1D) {
            float temp = (float) (Util.get1byteToShort(pData[5]) * step + 17.5);
            if (temp_unit == 1) {
                air_obj.setRightTemp("" + Util.get1byteToShort(pData[5]) + 64 + "℉");
            } else {
                air_obj.setRightTemp("" + temp + "℃");
            }
        } else if ((pData[5] & 0xFF) >= 0x21 && (pData[5] & 0xFF) <= 0x26) {
            float temp = (float) (Util.get1byteToShort(pData[5]) * step - 1.5);
            if (temp_unit == 1) {
                air_obj.setRightTemp("" + Util.get1byteToShort(pData[5]) + 26 + "℉");
            } else {
                air_obj.setRightTemp("" + temp + "℃");
            }
        }

        air_obj.setFilter(Util.getData(pData[6], 7));
        air_obj.rearDisFog(Util.getData(pData[6], 6));
        if (Util.getData(pData[6], 5) == 1) {
            air_obj.cycleMode(3);
        }
        air_obj.rear(Util.getData(pData[6], 2));


        int outdoorData = pData[7] & 0xff;
        if (outdoorData != old_outdoor_data) {
            if (temp_unit == 0) {
                mCanbusData.outdoortemp = String.format("%.1f", outdoorData * 0.5 - 40)
                        + mServiceContext.getString(R.string.Centigrade);
            } else if (temp_unit == 1) {
                outdoorData = (int) (((float) outdoorData * 0.5 - 40) * 1.8f + 32);
                mCanbusData.outdoortemp = String.format("%d", outdoorData)
                        + mServiceContext.getString(R.string.Fahrenheit);
            }

            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data = outdoorData;
        }

        if ((pData[8] & 0xFF) == 0x00) {
            air_obj_rear.setLeftTemp("LO");
        } else if ((pData[8] & 0xFF) == 0x1F) {
            air_obj_rear.setLeftTemp("HI");
        } else if ((pData[8] & 0xFF) == 0xFF) {
            air_obj_rear.setLeftTemp("--");
        } else if ((pData[8] & 0xFF) >= 0x01 && (pData[8] & 0xFF) <= 0x1D) {
            float temp = (float) (Util.get1byteToShort(pData[8]) * step + 17.5);
            if (temp_unit == 1) {
                air_obj_rear.setLeftTemp("" + Util.get1byteToShort(pData[8]) + 64 + "℉");
            } else {
                air_obj_rear.setLeftTemp("" + temp + "℃");
            }
        } else if ((pData[8] & 0xFF) >= 0x21 && (pData[8] & 0xFF) <= 0x26) {
            float temp = (float) (Util.get1byteToShort(pData[8]) * step - 1.5);
            if (temp_unit == 1) {
                air_obj_rear.setLeftTemp("" + Util.get1byteToShort(pData[8]) + 26 + "℉");
            } else {
                air_obj_rear.setLeftTemp("" + temp + "℃");
            }
        }
        air_obj_rear.airPower(Util.getData(pData[9], 7));
        air_obj_rear.autoMode(Util.getData(pData[9], 4));
        air_obj_rear.windLevelMax(7);
        air_obj_rear.windLevel(Util.getData(pData[9], 0, 3));

        if ((pData[10] & 0xFF) == 0x00) {
            air_obj_rear.setRightTemp("LO");
        } else if ((pData[10] & 0xFF) == 0x1F) {
            air_obj_rear.setRightTemp("HI");
        } else if ((pData[10] & 0xFF) == 0xFF) {
            air_obj_rear.setRightTemp("--");
        } else if ((pData[10] & 0xFF) >= 0x01 && (pData[10] & 0xFF) <= 0x1D) {
            float temp = (float) (Util.get1byteToShort(pData[10]) * step + 17.5);
            if (temp_unit == 1) {
                air_obj_rear.setRightTemp("" + Util.get1byteToShort(pData[10]) + 64 + "℉");
            } else {
                air_obj_rear.setRightTemp("" + temp + "℃");
            }
        } else if ((pData[10] & 0xFF) >= 0x21 && (pData[10] & 0xFF) <= 0x26) {
            float temp = (float) (Util.get1byteToShort(pData[10]) * step - 1.5);
            if (temp_unit == 1) {
                air_obj_rear.setRightTemp("" + Util.get1byteToShort(pData[10]) + 26 + "℉");
            } else {
                air_obj_rear.setRightTemp("" + temp + "℃");
            }
        }
        //可能没有数据
        try {
            if (Util.getData(pData[12], 0) == 1) {
                air_obj_rear.windLevel(1);
            }
            if (Util.getData(pData[12], 1) == 1) {
                air_obj_rear.windLevel(7);
            }
            air_obj_rear.AC(Util.getData(pData[12], 2));
        } catch (Exception e) {
            e.printStackTrace();
        }


        //协议不清楚，pdata[12]可能没有 try防止闪退
        int oldRearHeatData = 0;
        try {
            oldRearHeatData = Util.get4byteToInt(pData[8], pData[9], pData[10], pData[12]);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (oldRearHeatData != old_rear_heat_data && CanApp.air_show && Util.getData(pData[3], 4, 4) == 1) {
            if (mAirView.getShow() == true) {
                mAirView.HideMsg();
            }
            mAirView_rear.mIsRearUpdate = true;
            mAirView_rear.Refresh();
            old_rear_heat_data = oldRearHeatData;
            return;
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

    private int dealWindMode4zone(int data) {
        switch (data) {
            case 0x00:
                return  MyContants.WM_NULL;
            case 0x01:
                return MyContants.WM_PARALLEL;
            case 0x02:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x03:
                return MyContants.WM_DOWN;
        }
        return 0;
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

        if (pData[0] == 0x1e) {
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
        if (pData[0] == 0x1d) {
            mRadarVedioView.mFrontLeft = calRadarData(pData[2]);
            mRadarVedioView.mFrontMidLeft = calRadarData(pData[3]);
            mRadarVedioView.mFrontMidRight = calRadarData(pData[4]);
            mRadarVedioView.mFrontRight = calRadarData(pData[5]);

            mFrontRadarView.mFrontLeft = calRadarData(pData[2]);
            mFrontRadarView.mFrontMidLeft = calRadarData(pData[3]);
            mFrontRadarView.mFrontMidRight = calRadarData(pData[4]);
            mFrontRadarView.mFrontRight = calRadarData(pData[5]);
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
        if (data == 0x00) {
            result = 8;
        } else if (data == 1) {
            result = 7;
        } else if (data == 2) {
            result = 5;
        } else if (data == 3) {
            result = 3;
        } else if (data == 4) {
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
        item0x8d01.setItemIndex(Util.getData(pData[2], 0));
        item0x8d02.setItemIndex(Util.getData(pData[2], 1));
        item0x8d03.setItemIndex(Util.getData(pData[2], 2));
        item0x8d04.setItemIndex(Util.getData(pData[2], 3));
        item0x8d05.setItemIndex(Util.getData(pData[2], 4));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    ISettingItem item0x89 = new SettingItem();
    ISettingItem item0x8a = new SettingItem();

    ISettingItem item0x8d01 = new SettingItem();
    ISettingItem item0x8d02 = new SettingItem();
    ISettingItem item0x8d03 = new SettingItem();
    ISettingItem item0x8d04 = new SettingItem();
    ISettingItem item0x8d05 = new SettingItem();
    ISettingItem itemResetOil = new SettingItem();

    String[][] str0x8d01 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"8d020100", "8d020101"}
    };

    String[][] str0x8d02 = {
            {"2010", "2016"},
            {"8d020200", "8d020201"}
    };
    String[][] str0x8d03 = {
            {getStr(R.string.GMLeftHand), getStr(R.string.GMRightHand)},
            {"8d020300", "8d020301"}
    };
    String[][] str0x8d04 = {
            {getStr(R.string.GMLeftHand), getStr(R.string.GMRightHand)},
            {"8d020400", "8d020401"}
    };
    String[][] str0x8d05 = {
            {getStr(R.string.not_mandatory), getStr(R.string.force_celsius)},
            {"8d020500", "8d020501"}
    };

    private void initSetting() {
        item0x89.setItemTitle(getStr(R.string.engine_speed_report_interval));
        item0x89.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item0x89.setShowValue("0");
        item0x8a.setItemTitle(getStr(R.string.vehicle_speed_report_interval));
        item0x8a.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item0x8a.setShowValue("0");
        item0x8d01.setItemTitle(getStr(R.string.door_open_hazard));
        item0x8d01.setItemDialogStr(str0x8d01);
        item0x8d02.setItemTitle(getStr(R.string.reverse_360_camera_year));
        item0x8d02.setItemDialogStr(str0x8d02);
        item0x8d03.setItemTitle(getStr(R.string.ac_button_steering_setting));
        item0x8d03.setItemDialogStr(str0x8d03);
        item0x8d04.setItemTitle(getStr(R.string.ac_status_steering_setting));
        item0x8d04.setItemDialogStr(str0x8d04);
        item0x8d05.setItemTitle(getStr(R.string.force_ac_display_celsius));
        item0x8d05.setItemDialogStr(str0x8d05);
        itemResetOil.setItemTitle(getStr(R.string.raise_re_set) + getStr(R.string.oil));
        itemResetOil.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

        settingList.clear();
        settingList = addToSettingItem(settingList, item0x89);
        settingList = addToSettingItem(settingList, item0x8a);
        settingList = addToSettingItem(settingList, item0x8d01);
        settingList = addToSettingItem(settingList, item0x8d02);
        settingList = addToSettingItem(settingList, item0x8d03);
        settingList = addToSettingItem(settingList, item0x8d04);
        settingList = addToSettingItem(settingList, item0x8d05);
        settingList = addToSettingItem(settingList, itemResetOil);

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

    ICarInfoItem itemSpeed = new CarInfoItem();
    ICarInfoItem item0x32b0 = new CarInfoItem();
    ICarInfoItem item0x32b1 = new CarInfoItem();
    ICarInfoItem item0x32b2 = new CarInfoItem();
    ICarInfoItem item0x32b3 = new CarInfoItem();
    ICarInfoItem item0x32b6 = new CarInfoItem();
    ICarInfoItem item0x32b7 = new CarInfoItem();

    ICarInfoItem itemRPM = new CarInfoItem();
    ICarInfoItem item0x66b7 = new CarInfoItem();
    ICarInfoItem item0x66b6 = new CarInfoItem();

    ICarInfoItem item0x70b1 = new CarInfoItem();
    ICarInfoItem item0x70b2 = new CarInfoItem();
    ICarInfoItem item0x70b3 = new CarInfoItem();
    ICarInfoItem item0x70b4 = new CarInfoItem();
    ICarInfoItem item0x70b5 = new CarInfoItem();


    private void ReadCarMsg(byte[] pData, int size) {

        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }

        if (pData[0] == 0x32) {
            item0x32b0.setTitle(getStr(R.string.original_amp_node));
            item0x32b0.setValue(Util.getData(pData[2], 0) == 1 ? getStr(R.string.hw_gm_has) : getStr(R.string.hw_gm_no));
            if (!myCarInfoList.contains(item0x32b0)) {
                myCarInfoList.add(item0x32b0);
            }
            item0x32b1.setTitle(getStr(R.string.original_rear_seat_node));
            item0x32b1.setValue(Util.getData(pData[2], 1) == 1 ? getStr(R.string.hw_gm_has) : getStr(R.string.hw_gm_no));
            if (!myCarInfoList.contains(item0x32b1)) {
                myCarInfoList.add(item0x32b1);
            }
            item0x32b2.setTitle(getStr(R.string.original_panoramic_camera_node));
            item0x32b2.setValue(Util.getData(pData[2], 2) == 1 ? getStr(R.string.hw_gm_has) : getStr(R.string.hw_gm_no));
            if (!myCarInfoList.contains(item0x32b2)) {
                myCarInfoList.add(item0x32b2);
            }
            item0x32b3.setTitle(getStr(R.string.panoramic_view_activation));
            item0x32b3.setValue(Util.getData(pData[2], 3) == 1 ? getStr(R.string.hw_gm_has) : getStr(R.string.hw_gm_no));
            if (!myCarInfoList.contains(item0x32b3)) {
                myCarInfoList.add(item0x32b3);
            }
            item0x32b6.setTitle(getStr(R.string.amp_power_on_off));
            item0x32b6.setValue(Util.getData(pData[2], 6) == 1 ? getStr(R.string.device_on) : getStr(R.string.device_off));
            if (!myCarInfoList.contains(item0x32b6)) {
                myCarInfoList.add(item0x32b6);
            }
            mEqDataInfo.m_bOnOffTemp = (byte) Util.getData(pData[2], 6);
            mCanbusData.setRefreshType(CanBaseData.CanEQType);
            NotifyUI(mCanbusData, pData[1]);
            item0x32b7.setTitle(getStr(R.string.mute_switch));
            item0x32b7.setValue(Util.getData(pData[2], 7) == 1 ? getStr(R.string.str_mute) : getStr(R.string.unmute));
            if (!myCarInfoList.contains(item0x32b7)) {
                myCarInfoList.add(item0x32b7);
            }

        } else if ((pData[0] & 0xff) == 0x16) {
            itemSpeed.setTitle(getStr(R.string.honda_LOCK_WITH_PARAM0));
            itemSpeed.setValue(Util.get2byteToInt(pData[3], pData[2]) / 16 + "km/h");
            if (!myCarInfoList.contains(itemSpeed)) {
                myCarInfoList.add(itemSpeed);
            }
            item0x89.setShowValue((pData[4]&0xff)+"");
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, pData[1]);
        } else if ((pData[0] & 0xff) == 0x50) {
            itemRPM.setTitle(getStr(R.string.speed_information));
            itemRPM.setValue(Util.get2byteToInt(pData[3], pData[2]) + "rpm");
            if (!myCarInfoList.contains(itemRPM)) {
                myCarInfoList.add(itemRPM);
            }
            item0x8a.setShowValue((pData[4]&0xff)+"");
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, pData[1]);
        } else if ((pData[0] & 0xff) == 0x66) {
            item0x66b7.setTitle(getStr(R.string.can_screen) + getStr(R.string.str_key_power));
            item0x66b7.setValue(Util.getData(pData[4], 7) == 1 ? getStr(R.string.ON) : getStr(R.string.OFF));
            if (!myCarInfoList.contains(item0x66b7)) {
                myCarInfoList.add(item0x66b7);
            }
            item0x66b6.setTitle(getStr(R.string.can_screen) + getStr(R.string.screen_lock));
            item0x66b6.setValue(Util.getData(pData[4], 6) == 1 ? getStr(R.string.locking_1) : getStr(R.string.not_locking));
            if (!myCarInfoList.contains(item0x66b6)) {
                myCarInfoList.add(item0x66b6);
            }
        } else if ((pData[0] & 0xff) == 0x70) {
            item0x70b1.setTitle(getStr(R.string.instantoil));
            item0x70b1.setValue(String.format("%1.f", Util.get2byteToInt(pData[3], pData[2]) * 0.1f) + "L/100KM");
            if (!myCarInfoList.contains(item0x70b1)) {
                myCarInfoList.add(item0x70b1);
            }
            item0x70b2.setTitle(getStr(R.string.averageoil_add));
            item0x70b2.setValue(String.format("%1.f", Util.get2byteToInt(pData[5], pData[4]) * 0.1f) + "L/100KM");
            if (!myCarInfoList.contains(item0x70b2)) {
                myCarInfoList.add(item0x70b2);
            }
            item0x70b3.setTitle(getStr(R.string.crusingrange));
            item0x70b3.setValue(Util.get2byteToInt(pData[7], pData[6]) + "KM");
            if (!myCarInfoList.contains(item0x70b3)) {
                myCarInfoList.add(item0x70b3);
            }
            item0x70b4.setTitle(getStr(R.string.mileage));
            item0x70b4.setValue(Util.get2byteToInt(pData[9], pData[8]) + "KM");
            if (!myCarInfoList.contains(item0x70b4)) {
                myCarInfoList.add(item0x70b4);
            }
            item0x70b5.setTitle(getStr(R.string.raise_average_speed));
            item0x70b5.setValue((pData[10] & 0xff) + "KM/H");
            if (!myCarInfoList.contains(item0x70b5)) {
                myCarInfoList.add(item0x70b5);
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

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0xe0;
        cmdByte[1] = (byte) 0x02;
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
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_filter:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto_swing:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x4a;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x4a;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x48;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x48;
                    cmdByte[3] = 0x01;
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
            case R.id.air_set_wind_mode:
                if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_07_15_LANDCRUISER_High || CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_16_20_LANDCRUISER_High){
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x43;
                        cmdByte[3] = 0x00;
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        cmdByte[2] = 0x43;
                        cmdByte[3] = 0x01;
                    }
                }else {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x08;
                        cmdByte[3] = 0x00;
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        cmdByte[2] = 0x08;
                        cmdByte[3] = 0x01;
                    }
                }
                break;
            case R.id.air_set_wind_mode_right:
                if (CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_07_15_LANDCRUISER_High || CanApp.getCanBusType() == AutoCanBusType.CBT_DT_TOYOTA_16_20_LANDCRUISER_High){
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x45;
                        cmdByte[3] = 0x00;
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        cmdByte[2] = 0x45;
                        cmdByte[3] = 0x01;
                    }
                }
                break;
            case R.id.air_set_air_off_on_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x2c;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x2c;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x26;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x26;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x27;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x27;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x28;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x28;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x29;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x29;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_rear_switch:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x2a;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x2a;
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
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0a;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0a;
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
            case R.id.air_set_auto_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x34;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x34;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x41;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x41;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x42;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x42;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_manual_status_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x4c;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x4c;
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

    private void ReadEqInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mEqDataInfo.m_bFad = (byte) Util.getData(pData[2], 4, 7);
        mEqDataInfo.m_bBal = (byte) Util.getData(pData[2], 0, 3);
        mEqDataInfo.m_bBass = (byte) Util.getData(pData[3], 4, 7);
        mEqDataInfo.m_bTre = (byte) Util.getData(pData[3], 0, 3);
        mEqDataInfo.m_bMid = (byte) Util.getData(pData[4], 4, 7);

        mEqDataInfo.m_bAsl = (byte) Util.getData(pData[4], 0, 3);

        mEqDataInfo.m_bCurrVol = pData[5];
        mEqDataInfo.m_bSurroundSound = (byte) Util.getData(pData[6], 0);

        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[1]);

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


    private void writePresetValue(int position, int value) {
        item_temp = mRadioData.getList_preset_item().get(position - 1);
        item_temp.setText(value + "");
        item_temp.setChecked(false);
        item_temp.setBackground(R.drawable.radio_preset_n);
    }

    private void writePresetValue(int position, float value) {
        item_temp = mRadioData.getList_preset_item().get(position - 1);
        item_temp.setText(value + "");
        item_temp.setChecked(false);
        item_temp.setBackground(R.drawable.radio_preset_n);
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
        mCD_data.getItem_tv_total_time().setVisible(true);

        mCD_data.setItem_progressbar_time(new CD_Item_Bar());
        mCD_data.getItem_progressbar_time().setVisible(false);

        mCD_data.setItem_other_msg(new CD_Item());
        mCD_data.getItem_other_msg().setVisible(true);

        mCD_data.setItem_tv_id3_index_msg(new CD_Item());
        mCD_data.getItem_tv_id3_index_msg().setVisible(true);

        mCD_data.setItem_btn_play(new CD_Item());
        mCD_data.getItem_btn_play().setVisible(true);
        mCD_data.setItem_btn_pause(new CD_Item());
        mCD_data.getItem_btn_pause().setVisible(true);
        mCD_data.setItem_btn_pre(new CD_Item());
        mCD_data.getItem_btn_pre().setVisible(true);
        mCD_data.setItem_btn_next(new CD_Item());
        mCD_data.getItem_btn_next().setVisible(true);
        mCD_data.setItem_btn_seek_down(new CD_Item());
        mCD_data.getItem_btn_seek_down().setVisible(true);
        mCD_data.setItem_btn_seek_up(new CD_Item());
        mCD_data.getItem_btn_seek_up().setVisible(true);
        mCD_data.setItem_btn_repeat(new CD_Item());
        mCD_data.getItem_btn_repeat().setText(getStr(R.string.repeat_1));
        mCD_data.getItem_btn_repeat().setVisible(true);
        mCD_data.setItem_btn_random(new CD_Item());
        mCD_data.getItem_btn_random().setText(getStr(R.string.random_1));
        mCD_data.getItem_btn_random().setVisible(true);
        //
        mCD_data.setItem_btn_temp_one(new CD_Item());
        mCD_data.getItem_btn_temp_one().setVisible(true);
        mCD_data.getItem_btn_temp_one().setText(getStr(R.string.fast_browsing));
    }

    private void readCdInfo(byte[] pData) {
        String state = "";
        state = "Disk " + Util.getData(pData[4], 0, 3);

        switch (Util.getData(pData[3], 4, 7)) {
            case 0x00:
                state += "   " + getStr(R.string.idle_state);
                break;
            case 0x01:
                state += "   " + getStr(R.string.load_state);
                break;
            case 0x02:
                state += "   " + getStr(R.string.wait_state);
                break;
            case 0x03:
                state += "   " + getStr(R.string.disc_reading_state);
                break;
            case 0x04:
                state += "   " + getStr(R.string.play_state);
                break;
            case 0x05:
                state += "   " + getStr(R.string.eject_state);
                break;
            case 0x0F:
                state += "   " + getStr(R.string.error_state);
                break;
            default:
                break;
        }
        if (Util.getData(pData[4], 4) == 1) {
            mCD_data.getItem_btn_temp_one().setBackground(R.drawable.radio_preset_p);
        } else {
            mCD_data.getItem_btn_temp_one().setBackground(R.drawable.radio_preset_n);
        }

        mCD_data.getItem_status().setText(state);

        //是否有Disc
        mCD_data.getItem_other_msg().setText(
                "Disk 1 : " + (Util.getData(pData[2], 0) == 1 ? "have disk\n" : "no disk\n")
                        + "Disk 2 : " + (Util.getData(pData[2], 1) == 1 ? "have disk\n"
                        : "no disk\n")
                        + "Disk 3 : " + (Util.getData(pData[2], 2) == 1 ? "have disk\n"
                        : "no disk\n")
                        + "Disk 4 : " + (Util.getData(pData[2], 3) == 1 ? "have disk\n"
                        : "no disk\n")
                        + "Disk 5 : " + (Util.getData(pData[2], 4) == 1 ? "have disk\n"
                        : "no disk\n")
                        + "Disk 6 : " + (Util.getData(pData[2], 5) == 1 ? "have disk\n"
                        : "no disk\n"));


        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackOnRadioClick(View v) {
        byte[] data = new byte[4];
        data[0] = (byte) 0x84;
        data[1] = 0x02;
        data[2] = 0x00;
        data[3] = 0x00;
        switch (v.getId()) {
            case R.id.btn_radio_seek_up:
                data[2] = 0x23;
                data[3] = 0x00;
                break;
            case R.id.btn_radio_seek_down:
                data[2] = 0x22;
                data[3] = 0x00;
                break;
            case R.id.btn_pre_set_1:
                data[2] = 0x20;
                data[3] = 0x01;
                break;
            case R.id.btn_pre_set_2:
                data[2] = 0x20;
                data[3] = 0x02;
                break;
            case R.id.btn_pre_set_3:
                data[2] = 0x20;
                data[3] = 0x03;
                break;
            case R.id.btn_pre_set_4:
                data[2] = 0x20;
                data[3] = 0x04;
                break;
            case R.id.btn_pre_set_5:
                data[2] = 0x20;
                data[3] = 0x05;
                break;
            case R.id.btn_pre_set_6:
                data[2] = 0x20;
                data[3] = 0x06;
                break;
            case R.id.btn_scan:
                data[2] = 0x24;
                data[3] = 0x00;
                break;
            case R.id.btn_save:
                data[2] = 0x21;
                data[3] = 0x00;
                break;
        }
        sendCmdToCan(data, data.length);
    }

    @Override
    public void callBackOnRadioLongClick(View v) {
        super.callBackOnRadioLongClick(v);
    }

    @Override
    public void callBackOnCDClick(View v) {
        super.callBackOnCDClick(v);
        byte[] data = new byte[4];
        data[0] = (byte) 0x84;
        data[1] = 0x02;
        data[2] = 0x00;
        data[3] = 0x00;
        switch (v.getId()) {
            case R.id.btn_pre:
                data[2] = 0x14;
                data[3] = 0x00;
                break;
            case R.id.btn_next:
                data[2] = 0x13;
                data[3] = 0x00;
                break;
            case R.id.btn_play:
                data[2] = 0x12;
                data[3] = 0x00;
                break;
            case R.id.btn_pause:
                data[2] = 0x12;
                data[3] = 0x00;
                break;
            case R.id.btn_repeat:
                data[2] = 0x11;
                data[3] = 0x00;
                break;
            case R.id.btn_random:
                data[2] = 0x10;
                data[3] = 0x00;
                break;
            case R.id.btn_seek_down:
                data[2] = 0x18;
                data[3] = 0x01;
                sendCmdToCan(data, data.length);
                data[2] = 0x18;
                data[3] = 0x00;
                sendCmdToCan(data, data.length);
                break;
            case R.id.btn_seek_up:
                data[2] = 0x19;
                data[3] = 0x01;
                sendCmdToCan(data, data.length);
                data[2] = 0x19;
                data[3] = 0x00;
                sendCmdToCan(data, data.length);
                break;
            case R.id.btn_temp_one:
                data[2] = 0x1A;
                data[3] = 0x00;
                break;
        }
        sendCmdToCan(data, data.length);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);

        if (iSettingItem.getItemTitle().equals(getStr(R.string.engine_speed_report_interval))) {
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value--;
                iSettingItem.setShowValue(value + "");
                byte[] data = new byte[3];
                data[0] = (byte) 0x89;
                data[1] = 0x01;
                data[2] = (byte) value;
                sendCmdToCan(data, data.length);
            }
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.vehicle_speed_report_interval))) {
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value--;
                iSettingItem.setShowValue(value + "");
                byte[] data = new byte[3];
                data[0] = (byte) 0x8a;
                data[1] = 0x01;
                data[2] = (byte) value;
                sendCmdToCan(data, data.length);
            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.engine_speed_report_interval))) {
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 255) {
                value++;
                iSettingItem.setShowValue(value + "");
                byte[] data = new byte[3];
                data[0] = (byte) 0x89;
                data[1] = 0x01;
                data[2] = (byte) value;
                sendCmdToCan(data, data.length);
            }
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.vehicle_speed_report_interval))) {
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 255) {
                value++;
                iSettingItem.setShowValue(value + "");
                byte[] data = new byte[3];
                data[0] = (byte) 0x8a;
                data[1] = 0x01;
                data[2] = (byte) value;
                sendCmdToCan(data, data.length);
            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_re_set) + getStr(R.string.oil))) {
            byte[] data = new byte[3];
            data[0] = (byte) 0xe4;
            data[1] = 0x01;
            data[2] = 0x01;
            sendCmdToCan(data, data.length);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        if (vol == 0) {
            sendStringCmd("e50101");
        } else {
            sendStringCmd("e50100");
        }
    }

    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[4];
            data[0] = (byte) 0x84;
            data[1] = 0x02;
            data[2] = 0x00;
            switch (v.getId()) {
                case R.id.btn_treb_add:
                    data[2] = 0x05;
                    if (mEqDataInfo.m_bTre >= 0x09) {
                        data[3] = 0x0C;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre <= 3) {
                        data[3] = 2;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre - 1);
                    }
                    data[2] = 0x05;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid >= 0x09) {
                        data[3] = 0X0C;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid + 1);
                    }
                    data[2] = 0x06;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid <= 3) {
                        data[3] = 2;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid - 1);
                    }
                    data[2] = 0x06;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass >= 0x09) {
                        data[3] = 0x0C;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass + 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass <= 3) {
                        data[3] = 2;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass - 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_up:
                    if (mEqDataInfo.m_bFad <= 1) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad - 1);
                    }
                    data[2] = 0x01;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_down:
                    if (mEqDataInfo.m_bFad >= 13) {
                        data[3] = 0x0e;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad + 1);
                    }
                    data[2] = 0x01;

                    sendCmdToCan(data, data.length);
                    break;

                case R.id.btn_balance_right:
                    if (mEqDataInfo.m_bBal >= 13) {
                        data[3] = 0x0e;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal + 1);
                    }
                    data[2] = 0x02;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_left:
                    if (mEqDataInfo.m_bBal <= 1) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal - 1);
                    }
                    data[2] = 0x02;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_add:
                    if (mEqDataInfo.m_bCurrVol <= 62) {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol + 1);
                        data[2] = 0x07;
                        sendCmdToCan(data, data.length);
                    }

                    break;
                case R.id.btn_vol_sub:
                    if (mEqDataInfo.m_bCurrVol >= 1) {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol - 1);
                        data[2] = 0x07;
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = (byte) 0x09;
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
