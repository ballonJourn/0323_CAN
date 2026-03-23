/**
 *
 */
package com.hcn.autocan.hiworld.Nissan;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;


import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.View.layout.CustomizedFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;

import com.hcn.common.*;

import static android.carsource.McuConstant.*;

import android.widget.TextView;

/**
 * @author lhr
 *2018-09-30
 */
public class Decoder_HW_INFINITI extends CanDataBaseDecorder {

    private String TAG = "Decoder_HW_INFINITI";
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    private FrontRadarWindow mFrontRadarView = null;
    private HW_Nissan_INFINITI_OilUtils utils_oil = null;
    private UIEQDataInfo mEqDataInfo = null;
    private int mCurSource = CanDataBaseDecorder.POWER_OFF;
    /**
     * @param mContext
     */
    private HW_Nissan_INFINITICanData mCanbusData;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_palle,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_rear,
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_auto,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_cycle_btn,
            R.id.air_set_wind_mode,
            R.id.air_set_wind_mode_right,
            R.id.air_set_mode_add,
            R.id.air_set_mode_sub,
            R.id.air_set_dual,
            R.id.air_set_front,
            R.id.air_set_quality,
            R.id.air_set_wind_up,
//				R.id.air_set_wind_mode_rear,
//				R.id.air_set_air_lock_rear,
    };
    int[] VISIBLE_ID_NO_REAR = {
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_auto,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_cycle_btn,
            R.id.air_set_wind_mode,
            R.id.air_set_wind_mode_right,
            R.id.air_set_mode_add,
            R.id.air_set_mode_sub,
            R.id.air_set_dual,
            R.id.air_set_front,
            R.id.air_set_quality,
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
    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    int[][] Menu = {
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_oil, R.string.oil},
    };

    int[][] Menu_14QX50 = {
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_oil, R.string.oil},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[][] Menu_14QX70 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_oil, R.string.oil},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[][] Menu_air_set_eq = {
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
    };

    int[][] Menu_air= {
            {R.drawable.can_air, R.string.main_carAir},
    };

    int[][] Menu_air_tpms = {
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_tpms, R.string.TPMS},
    };

    int[][] Menu_16Q50L_P = {
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_oil, R.string.oil},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_cd, R.string.main_carcd},
    };
    int[][] Menu_17TL = {
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_oil, R.string.oil},
    };

    int[][] Menu_20QX60 = {
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_cd, R.string.main_carcd},
    };
    int[][] Menu_20Q70 = {
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_cd, R.string.main_carcd},
    };

    @Override
    public int[][] getMainMenuItemData() {
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_16Q50L_P
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14Q50_LOW) {
            if (Util.isPort()) {
                return Menu_16Q50L_P;
            }
            return Menu_air_set_eq;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_10G37) {
            Menu[2][0] = 0;
            Menu[3][0] = 0;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_17TULE) {
            return Menu_17TL;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_08_12TEANA_REMOVE){
            return Menu_air_set_eq;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_08_12TEANA_KEEP){
            return Menu_air;
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX50){
            return Menu_14QX50;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX70){
            return Menu_14QX70;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX60){
            return Menu_air;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_15Q70_REMOVE
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_15Q70_KEEP){
            return Menu_14QX70;
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_16Q50L ){
            return Menu_air;
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_11FX35 ){
            return Menu_air;
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_20QX60_CD ){
            return Menu_20QX60;
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_20Q70_CD ){
            return Menu_20Q70;
        }
        return Menu;
    }

    public Decoder_HW_INFINITI(Context mContext) {
        super(mContext);

        air_obj = new AIR();
        air_obj_rear = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        if (!Util.isPort() && CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_16Q50L) {
            air_obj.setVisibleID(VISIBLE_ID_NO_REAR);
        } else {
            air_obj.setVisibleID(VISIBLE_ID);
        }
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        if (tpmsList == null) {
            tpmsList = new ArrayList<ITpms>();
        }
        front_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        front_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        bk_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        if (mCanbusData == null) {
            mCanbusData = new HW_Nissan_INFINITICanData();
        }
        mCanbusData.RefreshType = CanBaseData.CanUINoneType;
        InitSetting();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14Q50_LOW ){
            if (mEqDataInfo == null) {
                mEqDataInfo = new UIEQDataInfo();
                mEqDataInfo.m_bHaveMid = false;
                mEqDataInfo.m_bHaveBoom = true;
                mEqDataInfo.m_bHaveReset = false;
                mEqDataInfo.m_bMaxCurrVol = 40;
                mEqDataInfo.m_bMaxBalance = 11;
                mEqDataInfo.m_bMaxTre = 10;
                mEqDataInfo.m_bMaxMid = 10;
                mEqDataInfo.m_bMaxBass = 10;
                mEqDataInfo.m_bMaxBoom = 10; //环绕音量
                mEqDataInfo.m_bHaveSpeedOfLinkage = false;   //车速联动
                mEqDataInfo.m_bHaveSurroundSound = false;    //环绕音开关
                mEqDataInfo.m_bHaveMute = false;

                mEqDataInfo.m_bHaveOnOffTemp = true;
                mEqDataInfo.title_boom = getStr(R.string.bnr_nissan_hr_volume);//环绕音量
                mEqDataInfo.title_onOffTemp = getStr(R.string.bnr_nissan_sound_driver);//驾驶座音场
                mEqDataInfo.title_Mute = getStr(R.string.str_bass_amplifier);
                mEqDataInfo.setOnClickInterface(new EqPageOnClick());
            }
        }else {
            if (mEqDataInfo == null) {
                mEqDataInfo = new UIEQDataInfo();
                mEqDataInfo.m_bHaveMid = true;
                mEqDataInfo.m_bHaveBoom = true;
                mEqDataInfo.m_bHaveReset = false;
                mEqDataInfo.m_bMaxCurrVol = 40;
                mEqDataInfo.m_bMaxBalance = 11;
                mEqDataInfo.m_bMaxTre = 10;
                mEqDataInfo.m_bMaxMid = 10;
                mEqDataInfo.m_bMaxBass = 10;
                mEqDataInfo.m_bMaxBoom = 10; //环绕音量
                mEqDataInfo.m_bHaveSpeedOfLinkage = true;   //车速联动
                mEqDataInfo.m_bHaveSurroundSound = true;    //环绕音开关
                mEqDataInfo.m_bHaveMute = true;

                mEqDataInfo.m_bHaveOnOffTemp = true;
                mEqDataInfo.title_boom = getStr(R.string.bnr_nissan_hr_volume);//环绕音量
                mEqDataInfo.title_onOffTemp = getStr(R.string.bnr_nissan_sound_driver);//驾驶座音场
                mEqDataInfo.title_Mute = getStr(R.string.str_bass_amplifier);
                mEqDataInfo.setOnClickInterface(new EqPageOnClick());
            }
        }

        sendCarType();
    }

    @Override
    public void RequestData() {
        byte[] cmdByte = new byte[3];
        cmdByte[0] = 0x01;
        cmdByte[1] = 0x6A;
        cmdByte[2] = 0x11;
        sendCmdToCan(cmdByte, cmdByte.length);
        cmdByte[2] = 0x12;
        sendCmdToCan(cmdByte, cmdByte.length);
        cmdByte[2] = 0x31;
        sendCmdToCan(cmdByte, cmdByte.length);
        cmdByte[2] = (byte) 0xA6;
        sendCmdToCan(cmdByte, cmdByte.length);
        cmdByte[2] = 0x32;
        sendCmdToCan(cmdByte, cmdByte.length);
        cmdByte[2] = 0x41;
        sendCmdToCan(cmdByte, cmdByte.length);
        cmdByte[2] = 0x62;
        sendCmdToCan(cmdByte, cmdByte.length);
        cmdByte[2] = (byte) 0xF0;
        sendCmdToCan(cmdByte, cmdByte.length);
        cmdByte[2] = (byte) 0xE8;
        sendCmdToCan(cmdByte, cmdByte.length);
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new HW_Nissan_INFINITICanData();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;
    private byte[] airArr = null;
    private byte[] radar_arr = null;
    private byte[] setting_air = null;
    private byte[] pannelArr = null;
    private byte[] panelArr2A = null;
    private byte[] knobArr = null;
    private int rear_air_data = -1;
    private boolean click_air;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[1]) {
            case 0x11:
                if (!Util.checkDiff(pData, carinfoArr, pData[0], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                readCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x12:
                ReadDoorInfo(pData, size);
                break;
            case 0x21:
                if (!Util.checkDiff(pData, pannelArr, pData[0], 2)) {
                    return false;
                }
                release_type = 2;
                if ((pData[3] & 0xff) == 1) {
                    press_type = 2;
                    panelClick(pData[2] & 0xFF);
                } else {
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                pannelArr = pData;
                break;
            case 0x2A:
                if (!Util.checkDiff(pData, panelArr2A, pData[0], 2)) {
                    return false;
                }
                release_type = 2;
                if ((pData[3] & 0xff) == 1) {
                    press_type = 2;
                    panelClick2A(pData[2] & 0xFF);
                } else {
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                panelArr2A = pData;
                break;
            case 0x22:
                if (!Util.checkDiff(pData, knobArr, pData[0], 2)) {
                    return false;
                }
                readKnobInfo(pData);
                knobArr = pData;
                break;
            case 0x31:
                if (Util.get1byteToShort(pData[5]) == 1) {
                    click_air = true;
                } else if (Util.get1byteToShort(pData[5]) == 0) {
                    if (click_air) {
                        dealAirSet();
                        click_air = false;
                        return false;
                    }
                    click_air = false;
                }

                if (!Util.checkDiff(pData, airArr, pData[0], 2)) {
                    return false;
                }
                //后排空调的数据
                int tempData = Util.get3byteToInt(pData[10], pData[11], pData[12])
                        + Util.getData(pData[2], 4) + Util.getData(pData[3], 0, 1);
                if (rear_air_data != tempData) {
                    ReadAirInfoRear(pData, size);
                    rear_air_data = tempData;
                } else {

                    ReadAirInfo(pData, size);
                }
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x32:
                readCarInfo(pData, size);
                break;
            case 0x35:
                ReadAirSettingInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x41:
                if (!checkDiff(pData, radar_arr)) {
                    return false;
                }
                radar_arr = pData;
                ReadRadarInfo(pData, size);
                break;
            case 0x48:
                ReadTpmsInfo(pData, size);
                break;
            case 0x61:
                if (!checkDiff(pData, setting_air)) {//OK
                    return false;
                }
                setting_air = pData;
                ReadSettingInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x62:
                ReadSettingInfo_0x62(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case (byte) 0xF0:
                updateVersionInfo(mCanbusData, pData, size);
                break;
            case 0x16:
				if ( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_16Q50L ) {
					return false;
				}
                ReadOilInfo(pData);
                break;
            case 0x17:
				if ( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_16Q50L ) {
					return false;
				}
                ReadOilHistoryInfo(pData);
                break;
            case (byte) 0xA6:
                ReadEqInfo(pData, size);
                break;
            case (byte) 0xA9:
                ReadSourceInfo(pData, size);
                readRadioInfo(pData, size);
                dataType = 9;
                ReadMediaPlayerInfo(pData, size);
                break;
            case (byte) 0xA8:
                ReadCDCText(pData);
                dataType = 8;
                ReadMediaPlayerInfo(pData, size);
                break;
        }
        return false;
    }

    private byte lastSourceType = 0x00;

    private void ReadSourceInfo(byte[] pData, int size) {
        mCanbusData.sourceSwitch = Util.getData(pData[2], 7);
        mCanbusData.sourceType = Util.getData(pData[2], 4, 6);
//		if (lastSourceType != pData[2]) {
        if (mCanbusData.sourceSwitch == 1) {
            switch (mCanbusData.sourceType) {
                case 1:// FM
                case 4:// AM
                    Util.goToFragment(mServiceContext, HWInfinitiCarRadioFragment.class.getName());
                    break;
                case 2:// cd
                case 5:// DVD
                    //mICBMManager.request(AppMode.AUX);//LBW
                    Util.goToFragment(mServiceContext, HW_INFINITI_CD_Fragment.class.getName());
                    break;
                case 3:// aux
                    PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
                    break;
                default:
                    break;
            }
        }
//		}
//		lastSourceType = pData[2];
    }

    int dataType = -1;

    private void ReadMediaPlayerInfo(byte[] pData, int size) {
        if (dataType == 8) {
            mCanbusData.setSong_name(mCanbusData.CDCText);
        } else {
            mCanbusData.setCurrent_time(Util.get2byteToInt(pData[6], pData[7]));
            mCanbusData.setCurrent_song(Util.get1byteToShort(pData[8]));
            mCanbusData.setCd_total_song(Util.get1byteToShort(pData[9]));
        }
        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void readRadioInfo(byte[] pData, int size) {
        mCanbusData.mBand = Util.getData(pData[2], 4, 6);
        mCanbusData.mPreset = pData[5] & 0xFF;
        mCanbusData.mCurFreq = (Util.get2byteToInt(pData[3], pData[4]));
        mCanbusData.setRefreshType(CanBaseData.CanRadioUI);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void ReadCDCText(byte[] pData) {
        String isoString = "";
        try {
            isoString = new String(pData, "UTF-16LE");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        if(isoString.length() >= 17) {
            isoString = isoString.substring(1, 17);
        }

        mCanbusData.CDCText = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanCDType);
    }

    private void ReadOilInfo(byte[] pData) {
        int instan_oil = Util.get2byteToInt(pData[2], pData[3]);
        mCanbusData.setInstant_oil(instan_oil);
        int progress_instan_oil;
        if (instan_oil == 0xffff) {
            progress_instan_oil = 0;
        } else {
            instan_oil = instan_oil / 10;
            progress_instan_oil = (int) (100 - (float) (6553 - instan_oil) / 6553f * 100);
        }
        mCanbusData.setInstant_oil_pro(progress_instan_oil);

        int current_avg_oil = Util.get2byteToInt(pData[4], pData[5]);
        mCanbusData.setCurrent_avg_oil(current_avg_oil);
        int progress_cur_avg_oil;
        if (current_avg_oil == 0xffff) {
            progress_cur_avg_oil = 0;
        } else {
            current_avg_oil = current_avg_oil / 10;
            progress_cur_avg_oil = (int) (100 - (float) (6553 - current_avg_oil) / 6553f * 100);
        }
        mCanbusData.setCurrent_avg_oil_pro(progress_cur_avg_oil);

        int total_mile = Util.get3byteToInt(pData[6], pData[7], pData[8]);
        mCanbusData.setTotal_mile(total_mile);
        int progress_total_mile;
        if (total_mile == 0xffffff) {
            progress_total_mile = 0;
        } else {
            progress_total_mile = (int) (100 - (float) (16777215 - total_mile) / 16777215f * 100);
        }
        mCanbusData.setTotal_mile_pro(progress_total_mile);

        int endurance_mile = Util.get2byteToInt(pData[12], pData[13]);
        mCanbusData.setEndurance_mil(endurance_mile);
        int progress_endu_mile;
        if (endurance_mile == 0xffff) {
            progress_endu_mile = 0;
        } else {
            endurance_mile = endurance_mile / 10;
            progress_endu_mile = (int) (100 - (float) (6553 - endurance_mile) / 6553f * 100);
        }
        mCanbusData.setEndurance_mil_pro(progress_endu_mile);

        radar_Handler.sendEmptyMessage(UPDATE_OIL);


    }

    private void ReadOilHistoryInfo(byte[] pData) {
        int temp_progress;
        for (int i = 0; i < mCanbusData.getArr_history_oil().length; i++) {
            mCanbusData.getArr_history_oil()[i] = Util.get2byteToInt(pData[i * 2 + 2],
                    pData[i * 2 + 3]);
            temp_progress = mCanbusData.getArr_history_oil()[i];
            if (temp_progress == 0xffff) {
                temp_progress = 0;
            } else {
                temp_progress = temp_progress / 10;
                temp_progress = (int) (100 - (float) (6553 - temp_progress) / 6553f * 100);
            }
            mCanbusData.getArr_history_oil_pro()[i] = temp_progress;
        }
        radar_Handler.sendEmptyMessage(UPDATE_OIL);
    }

    private TextView tv_title;

    @Override
    public void setCustomizedLayout(RelativeLayout customizedLayout) {
        if (utils_oil == null) {
            utils_oil = new HW_Nissan_INFINITI_OilUtils(mServiceContext);
        }
        if (tv_title == null) {
            tv_title = new TextView(mServiceContext);
            tv_title.setTextSize(30);
            tv_title.setText(R.string.str_oil_mile);
            setCustomizedTitle(tv_title);
        }
        utils_oil.initOilView(customizedLayout);
        utils_oil.initHistoryOil(customizedLayout);
        utils_oil.showOil();
        utils_oil.hideHistoryOil();
        PAGE_ID = PAGE_ID_OIL;
        mCanbusData.setRefreshType(CanBaseData.CanOilType);
        NotifyUI(mCanbusData, 1);
        radar_Handler.sendEmptyMessage(UPDATE_OIL);
    }

    //0 普通油耗。1历史油耗。
    int PAGE_ID;

    @Override
    public void callBackCustomizedClick(View view) {
        for (int i = 0; i < utils_oil.getCtrl_btn().getList_view().size(); i++) {
            if (view.equals(utils_oil.getCtrl_btn().getList_view().get(i))) {
                if (i == 0) {
                    PAGE_ID = 1;
                    radar_Handler.sendEmptyMessage(UPDATE_OIL);
                }
            }
        }
        for (int i = 0; i < utils_oil.getCtrl_btn_his().getList_view().size(); i++) {
            if (view.equals(utils_oil.getCtrl_btn_his().getList_view().get(i))) {
                if (i == 0) {
                    PAGE_ID = 0;
                    radar_Handler.sendEmptyMessage(UPDATE_OIL);
                } else if (i == 1) {
                    sendStringCmd("046F0C01FFFF");
                }
            }
        }
    }

    /**
     *
     * @param real
     * @param temp
     * @return 不一致返回true。 一致 返回false。
     */
    public boolean checkDiff(byte[] real, byte[] temp) {
		if (real == null || temp == null) {
			return true;
		}
        try {
            // 第三个数据开始才是真实数据内容。
            for (int i = 2; i < real[0] + 2; i++) {
                if (real[i] != temp[i]) {
                    Log.i(TAG, "diff");
                    return true;
                }
            }
        } catch (Exception e) {
            Log.i(TAG, "check diff err");
            return true;
        }
        return false;
    }

    private ISettingItem item_rada_show;
    private ISettingItem item_angle_radar_sens;
    private ISettingItem item_center_radar_sens;
    private ISettingItem item_rada_onoff;

    private ISettingItem item_doorlock_light_auto;
    private ISettingItem item_autolight_sens;
    private ISettingItem item_autooff_light;
    private ISettingItem item_choose_lock;
    private ISettingItem item_smart_unlock;
    private ISettingItem item_reset;

    private ISettingItem item_up_steer_when_leave;
    private ISettingItem item_rear_steer_when_leave;
    private ISettingItem item_eco_pedal;
    private ISettingItem item_move_obj_detect;
    private ISettingItem item_assist_park_front;
    private ISettingItem item_park_radar_auto_disp;
    private ISettingItem item_park_radar_sensitivity;
    private ISettingItem item_first_disp_pic;
    private ISettingItem item_second_disp_pic;
    private ISettingItem item_third_disp_pic;
    private ISettingItem item_speed_rain;
    private ISettingItem item_0x16;
    private ISettingItem item_0x17;
    private ISettingItem item_0x18;
    private ISettingItem item_0x19;
    private ISettingItem item_0x1A;
    private ISettingItem item_0x1B;
    private ISettingItem item_0x1C;
    private ISettingItem item_0x1D;
    private ISettingItem item_0x1E;
    private ISettingItem item_0x1F;
    private ISettingItem item_0x21;
    private ISettingItem item_0x22;
    private ISettingItem item_0x23;
    private ISettingItem item_0x24;
    private ISettingItem item_0x25;

    private ISettingItem item_0x6E_0x01;
    private ISettingItem item_0x6E_0x02;
    private ISettingItem item_0x6E_0x03;
    private ISettingItem item_0x6E_0x04;
    private ISettingItem item_0x6E_0x05;
    private ISettingItem item_0x6E_0x06;
    private ISettingItem item_0x6E_0x07;
    private ISettingItem item_0x6E_0x08;
    private ISettingItem item_0x6E_0x09;
    private ISettingItem item_0x6E_0x0A;
    private ISettingItem item_0x6E_0x0B;
    private ISettingItem item_0x6E_0x0C;
    private ISettingItem item_0x6E_0x0D;
    private ISettingItem item_0x6E_0x0E;
    private ISettingItem item_0x6E_0x0F;
    private ISettingItem item_0x6E_0x10;
    private ISettingItem item_0x6E_0x11;
    private ISettingItem item_0x6E_0x12;
    private ISettingItem item_0x6E_0x13;
    private ISettingItem item_0x6E_0xFF;
    private ISettingItem item_lang;


    //车外臭气传感灵敏度
    private ISettingItem item_odor_level;
    //调整自动除霜
    private ISettingItem item_auto_dis_fog;
    //自然风
    private ISettingItem item_natrual_wind;
    //风量强度
    private ISettingItem item_wind_level;
    //芳香
    private ISettingItem item_fragrant;

    private ArrayList<ISettingItem> settingList_1;
    private IMenuItem menuSetting_1;
    private ArrayList<ISettingItem> settingList_2;
    private IMenuItem menuSetting_2;
    private ArrayList<ISettingItem> settingList_3;
    private IMenuItem menuSetting_3;
    private ArrayList<ISettingItem> settingList_4;
    private IMenuItem menuSetting_4;
    private ArrayList<ISettingItem> settingListAir;
    private IMenuItem menuSettingAir;

    private String[][] rada_show = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F0100FFFF", "046F0101FFFF"}};

    private String[][] angle_radar_sens = {
            {getStr(R.string.hw_one_level), getStr(R.string.hw_two_level),
                    getStr(R.string.hw_three_level), getStr(R.string.hw_four_level)},
            {"046F0201FFFF", "046F0202FFFF", "046F0203FFFF", "046F0204FFFF"}};

    private String[][] center_radar_sens = {
            {getStr(R.string.hw_one_level), getStr(R.string.hw_two_level),
                    getStr(R.string.hw_three_level), getStr(R.string.hw_four_level)},
            {"046F0301FFFF", "046F0302FFFF", "046F0303FFFF", "046F0304FFFF"}};

    private String[][] radar_onoff = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F2000FFFF", "046F2001FFFF"}};

    private String[][] doorlock_light_auto = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F0400FFFF", "046F0401FFFF"}};

    private String[][] autolight_sens = {
            {getStr(R.string.media_mdi_invalid), getStr(R.string.hw_one_level), getStr(
                    R.string.hw_two_level)
                    , getStr(R.string.hw_three_level), getStr(R.string.hw_four_level)},
            {"", "046F0501FFFF", "046F0502FFFF", "046F0503FFFF", "046F0504FFFF"}};

    private String[][] autooff_light = {
            {"0 s", "30 s", "45 s", "60 s", "90 s", "120 s", "150 s", "180 s"},
            {"046F0600FFFF", "046F0601FFFF", "046F0602FFFF", "046F0603FFFF",
                    "046F0604FFFF", "046F0605FFFF", "046F0606FFFF", "046F0607FFFF"}};

    private String[][] choose_lock = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F0700FFFF", "046F0701FFFF"}};

    private String[][] smart_unlock = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F0800FFFF", "046F0801FFFF"}};

    private String[][] reset =
            {{getStr(R.string.bnr_hd_radio_no), getStr(R.string.bnr_hd_radio_yes)}
                    , {"046F0900FFFF", "046F0901FFFF"}};

    private String[][] str_inf_up_steer_when_leave =
            {{getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)}
                    , {"046F0A00FFFF", "046F0A01FFFF"}};
    private String[][] str_inf_rear_steer_when_leave =
            {{getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)}
                    , {"046F0B00FFFF", "046F0B01FFFF"}};
    private String[][] str_inf_eco_pedal =
            {{getStr(R.string.hwt_off), getStr(R.string.Weak), getStr(R.string.Normal)}
                    , {"046F0D00FFFF", "046F0D01FFFF", "046F0D02FFFF"}};

    private String[][] str_inf_move_obj_detect =
            {{getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)}
                    , {"046F0E00FFFF", "046F0E01FFFF"}};
    private String[][] str_inf_assist_park_front =
            {{getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)}
                    , {"046F0F00FFFF", "046F0F01FFFF"}};

    private String[][] str_inf_park_radar_auto_disp =
            {{getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)}
                    , {"046F1000FFFF", "046F1001FFFF"}};

    private String[][] str_inf_park_radar_sensitivity =
            {{"1", "2", "3"}
                    , {"046F1101FFFF", "046F1102FFFF", "046F1103FFFF"}};
    private String[][] str_inf_first_disp_pic =
            {{getStr(R.string.str_inf_overlook), getStr(R.string.str_inf_side_cam), getStr(
                    R.string.str_inf_extend_cam)}
                    , {"046F1200FFFF", "046F1201FFFF", "046F1202FFFF"}};
    private String[][] str_inf_second_disp_pic =
            {{getStr(R.string.str_inf_overlook), getStr(R.string.str_inf_side_cam), getStr(
                    R.string.str_inf_extend_cam)}
                    , {"046F1300FFFF", "046F1301FFFF", "046F1302FFFF"}};
    private String[][] str_inf_third_disp_pic =
            {{getStr(R.string.str_inf_overlook), getStr(R.string.str_inf_side_cam), getStr(
                    R.string.str_inf_extend_cam)}
                    , {"046F1400FFFF", "046F1401FFFF", "046F1402FFFF"}};
    private String[][] str_speed_rain = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F1500FFFF", "046F1501FFFF"}};
    private String[][] str_0x16 = {
            {getStr(R.string.raise_hd_off), getStr(R.string.SpeedWarning), getStr(R.string.p_out)},
            {"046F1600FFFF", "046F1601FFFF", "046F1602FFFF"}};
    private String[][] str_0x17 = {
            {getStr(R.string.raise_hd_off), getStr(R.string.ignition_switch_off), getStr(
                    R.string.switch_p_file)},
            {"046F1700FFFF", "046F1701FFFF", "046F1702FFFF"}};
    private String[][] str_0x18 = {
            {getStr(R.string.convenience), getStr(R.string.setting_safe)},
            {"046F1800FFFF", "046F1801FFFF"}};
    private String[][] str_0x19 = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F1900FFFF", "046F1901FFFF"}};
    private String[][] str_0x1A = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F1A00FFFF", "046F1A01FFFF"}};
    private String[][] str_0x1B = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F1B00FFFF", "046F1B01FFFF"}};
    private String[][] str_0x1C = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F1C00FFFF", "046F1C01FFFF"}};
    private String[][] str_0x1D = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F1D00FFFF", "046F1D01FFFF"}};
    private String[][] str_0x1E = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046F1E00FFFF", "046F1E01FFFF"}};
    private String[][] str_0x1F = {
            {getStr(R.string.hw_one_level), getStr(R.string.hw_two_level), getStr(
                    R.string.hw_three_level)},
            {"046F1F01FFFF", "046F1F02FFFF", "046F1F03FFFF"}};
    private String[][] str_0x21 = {
            {getStr(R.string.bnr_jp_sport), getStr(R.string.BYD_Standard), getStr(R.string.snaow)},
            {"046F2100FFFF", "046F2101FFFF", "046F2102FFFF"}};
    private String[][] str_0x22 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"046F2200FFFF", "046F2201FFFF"}};
    private String[][] str_0x23 = {
            {getStr(R.string.HDF1_low), getStr(R.string.HDF1_high)},
            {"046F2300FFFF", "046F2301FFFF"}};
    private String[][] str_0x24 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"046F2400FFFF", "046F2401FFFF"}};
    private String[][] str_0x25 = {
            {getStr(R.string.light), getStr(R.string.BYD_Standard), getStr(R.string.weight)},
            {"046F2500FFFF", "046F2501FFFF", "046F2502FFFF"}};

    private String[][] str_0x6E_0x01 = {
            {""},
            {"046E0100FFFF"}};
    private String[][] str_0x6E_0x02 = {
            {"KPA", "psi", "BAR", "KGF/CM2"},
            {"046E0200FFFF", "046E0201FFFF", "046E0202FFFF", "046E0203FFFF"}};
    private String[][] str_0x6E_0x05 = {
            {"KM/L", "L/100KM"},
            {"046E0500FFFF", "046E0501FFFF"}};
    private String[][] str_0x6E_0x06 = {
            {getStr(R.string.Centigrade), getStr(R.string.Fahrenheit)},
            {"046E0600FFFF", "046E0601FFFF"}};
    private String[][] str_0x6E_0x07 = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E0700FFFF", "046E0701FFFF"}};
    private String[][] str_0x6E_0x08 = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E0800FFFF", "046E0801FFFF"}};
    private String[][] str_0x6E_0x09 = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E0900FFFF", "046E0901FFFF"}};
    private String[][] str_0x6E_0x0A = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E0A00FFFF", "046E0A01FFFF"}};
    private String[][] str_0x6E_0x0B = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E0B00FFFF", "046E0B01FFFF"}};
    private String[][] str_0x6E_0x0C = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E0C00FFFF", "046E0C01FFFF"}};
    private String[][] str_0x6E_0x0D = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E0D00FFFF", "046E0D01FFFF"}};
    private String[][] str_0x6E_0x0E = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E0E00FFFF", "046E0E01FFFF"}};
    private String[][] str_0x6E_0x0F = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E0F00FFFF", "046E0F01FFFF"}};
    private String[][] str_0x6E_0x10 = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E1000FFFF", "046E1001FFFF"}};
    private String[][] str_0x6E_0x11 = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E1100FFFF", "046E1101FFFF"}};
    private String[][] str_0x6E_0x12 = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E1200FFFF", "046E1201FFFF"}};
    private String[][] str_0x6E_0x13 = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046E1300FFFF", "046E1301FFFF"}};
    private String[][] str_0x6E_0xFF = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"046EFF00FFFF", "046EFF01FFFF"}};

    private String[][] str_0x6E_0x03 = {
            {"200", "210", "220", "230", "240", "250", "260", "270", "280", "290", "300", "310",
                    "320", "330", "340"}
            , {"046E0301FFFF", "046E0302FFFF", "046E0303FFFF", "046E0304FFFF", "046E0305FFFF",
            "046E0306FFFF",
            "046E0307FFFF", "046E0308FFFF", "046E0309FFFF", "046E030AFFFF", "046E030BFFFF",
            "046E030CFFFF",
            "046E030DFFFF", "046E030EFFFF", "046E030FFFFF"}};

    private String[][] str_0x6E_0x04 = {
            {"200", "210", "220", "230", "240", "250", "260", "270", "280", "290", "300", "310",
                    "320", "330", "340"}
            , {"046E0401FFFF", "046E0402FFFF", "046E0403FFFF", "046E0404FFFF", "046E0405FFFF",
            "046E0406FFFF",
            "046E0407FFFF", "046E0408FFFF", "046E0409FFFF", "046E040AFFFF", "046E040BFFFF",
            "046E040CFFFF",
            "046E040DFFFF", "046E040EFFFF", "046E040FFFFF"}};

    private String[][] str_lang = {
            {getStr(R.string.bnr_lang_english_us), getStr(R.string.Chinese)
                    , getStr(R.string.ChineseTW), getStr(R.string.korean), getStr(
                    R.string.Russian),getStr(R.string.bnr_lang_english_uk)},
            {"029A01", "029A02", "029A03", "029A11", "029A12","029A13"}};

    private String[][] str_inf_odor_level =
            {{"1", "2", "3", "4", "5"}
                    , {"023B0301", "023B0302", "023B0303", "023B0304", "023B0305"}};
    private String[][] str_inf_auto_dis_fog =
            {{"1", "2", "3", "4", "5"}
                    , {"023B0B01", "023B0B02", "023B0B03", "023B0B04", "023B0B05"}};
    private String[][] str_inf_wind_level = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"023B1600", "023B1601"}};
    private String[][] str_inf_natural_wind = {
            {getStr(R.string.Weak), getStr(R.string.strong)},
            {"023B1500", "023B1501"}};
    private String[][] str_inf_fragrant = {
            {getStr(R.string.raise_hd_off), getStr(R.string.raise_hd_on)},
            {"023B1700", "023B1701"}};


    private void ReadAirSettingInfo(byte[] pData, int size) {
        int odor_value = Util.getData(pData[7], 4, 7);
        if (odor_value >= 1 && odor_value <= 5) {
            item_odor_level.setItemIndex(odor_value - 1);
        }
        int dis_fog_value = Util.getData(pData[7], 0, 3);
        if (dis_fog_value >= 1 && dis_fog_value <= 5) {
            item_auto_dis_fog.setItemIndex(dis_fog_value - 1);
        }
        item_natrual_wind.setItemIndex(Util.getData(pData[8], 7, 7));
        item_wind_level.setItemIndex(Util.getData(pData[8], 6, 6));
        item_fragrant.setItemIndex(Util.getData(pData[8], 5, 5));
        InitSetting();
    }

    private void ReadSettingInfo(byte[] pData, int size) {
        item_rada_show.setItemIndex(Util.getData(pData[2], 7, 7));
        if (Util.getData(pData[2], 7, 7) == 1) {
            mCanbusData.setShow_radar(1);
        } else if (Util.getData(pData[2], 7, 7) == 0) {
            mCanbusData.setShow_radar(0);
        }
        radar_Handler.sendEmptyMessage(SHOW_RADAR);
        Log.d(TAG, "Util.getData(pData[2], 4, 6)=" + Util.getData(pData[2], 4, 6));
        Log.d(TAG, "Util.getData(pData[2], 1, 3)=" + Util.getData(pData[2], 1, 3));
        if (Util.getData(pData[2], 4, 6) > 0) {
            item_angle_radar_sens.setItemIndex(Util.getData(pData[2], 4, 6) - 1);
        }
        if (Util.getData(pData[2], 1, 3) > 0) {
            item_center_radar_sens.setItemIndex(Util.getData(pData[2], 1, 3) - 1);
        }
        item_rada_onoff.setItemIndex(Util.getData(pData[2], 0, 0));

        item_doorlock_light_auto.setItemIndex(Util.getData(pData[3], 7, 7));
        item_autolight_sens.setItemIndex(Util.getData(pData[3], 4, 6));
        item_autooff_light.setItemIndex(Util.getData(pData[3], 1, 3));
        item_choose_lock.setItemIndex(Util.getData(pData[3], 0, 0));
        item_smart_unlock.setItemIndex(Util.getData(pData[4], 7, 7));

        item_up_steer_when_leave.setItemIndex(Util.getData(pData[4], 6, 6));
        item_rear_steer_when_leave.setItemIndex(Util.getData(pData[4], 5, 5));
        int eco_pedal_value = Util.getData(pData[4], 3, 4);
        if (eco_pedal_value >= 0 && eco_pedal_value <= 2) {
            item_eco_pedal.setItemIndex(eco_pedal_value);
        }
        item_move_obj_detect.setItemIndex(Util.getData(pData[4], 2, 2));
        item_assist_park_front.setItemIndex(Util.getData(pData[4], 1, 1));
        item_park_radar_auto_disp.setItemIndex(Util.getData(pData[4], 0, 0));
        int park_sensitivity = Util.getData(pData[5], 6, 7);
        if (park_sensitivity >= 1 && park_sensitivity <= 3) {
            item_park_radar_sensitivity.setItemIndex(park_sensitivity - 1);
        }
        int first_disp_value = Util.getData(pData[5], 4, 5);
        int second_disp_value = Util.getData(pData[5], 2, 3);
        int third_disp_value = Util.getData(pData[5], 0, 1);
        if (first_disp_value >= 0 && first_disp_value <= 2) {
            item_first_disp_pic.setItemIndex(first_disp_value);
        }
        if (second_disp_value >= 0 && second_disp_value <= 2) {
            item_second_disp_pic.setItemIndex(second_disp_value);
        }
        if (third_disp_value >= 0 && third_disp_value <= 2) {
            item_third_disp_pic.setItemIndex(third_disp_value);
        }
        item_speed_rain.setItemIndex(Util.getData(pData[6], 7, 7));
        item_0x16.setItemIndex(Util.getData(pData[6], 5, 6));
        item_0x17.setItemIndex(Util.getData(pData[6], 3, 4));
        item_0x18.setItemIndex(Util.getData(pData[6], 2, 2));
        item_0x19.setItemIndex(Util.getData(pData[6], 1, 1));
        item_0x1A.setItemIndex(Util.getData(pData[6], 0, 0));
        item_0x1B.setItemIndex(Util.getData(pData[7], 7, 7));
        item_0x1C.setItemIndex(Util.getData(pData[7], 6, 6));
        item_0x1D.setItemIndex(Util.getData(pData[7], 5, 5));
        item_0x1E.setItemIndex(Util.getData(pData[7], 4, 4));
        item_0x1F.setItemIndex(Util.getData(pData[7], 2, 3) - 1);
        item_0x21.setItemIndex(Util.getData(pData[7], 0, 1));
        item_0x22.setItemIndex(Util.getData(pData[8], 4, 4));
        item_0x23.setItemIndex(Util.getData(pData[8], 3, 3));
        item_0x24.setItemIndex(Util.getData(pData[8], 2, 2));
        item_0x25.setItemIndex(Util.getData(pData[8], 0, 1));
        //设置项没有使能位
//		InitSetting();
    }

    private void ReadSettingInfo_0x62(byte[] pData, int size) {
        item_0x6E_0x02.setItemIndex(Util.getData(pData[2], 6, 7));
        item_0x6E_0x05.setItemIndex(Util.getData(pData[2], 5, 5));
        item_0x6E_0x06.setItemIndex(Util.getData(pData[2], 4, 4));
        item_0x6E_0x07.setItemIndex(Util.getData(pData[3], 4, 4));
        item_0x6E_0x03.setItemIndex(Util.getData(pData[4], 4, 7) - 1);
        item_0x6E_0x04.setItemIndex(Util.getData(pData[4], 0, 3) - 1);
        item_0x6E_0x08.setItemIndex(Util.getData(pData[5], 7, 7));
        item_0x6E_0x09.setItemIndex(Util.getData(pData[5], 6, 6));
        item_0x6E_0x0A.setItemIndex(Util.getData(pData[5], 5, 5));
        item_0x6E_0x0B.setItemIndex(Util.getData(pData[5], 4, 4));
        item_0x6E_0x0C.setItemIndex(Util.getData(pData[5], 3, 3));
        item_0x6E_0x0D.setItemIndex(Util.getData(pData[5], 2, 2));
        item_0x6E_0x0E.setItemIndex(Util.getData(pData[5], 1, 1));
        item_0x6E_0x0F.setItemIndex(Util.getData(pData[5], 0, 0));
        item_0x6E_0x10.setItemIndex(Util.getData(pData[6], 7, 7));
        item_0x6E_0x11.setItemIndex(Util.getData(pData[6], 6, 6));
        item_0x6E_0x12.setItemIndex(Util.getData(pData[6], 5, 5));

        if(pData[0] >= 8){
            item_0x6E_0xFF.setItemIndex(Util.getData(pData[9], 7,7));
            item_0x6E_0x13.setItemIndex(Util.getData(pData[9], 6,6));
        }
    }

    public void InitSetting() {
        if (item_rada_show == null) {
            item_rada_show = new SettingItem();
            item_angle_radar_sens = new SettingItem();
            item_center_radar_sens = new SettingItem();
            item_rada_onoff = new SettingItem();

            item_doorlock_light_auto = new SettingItem();
            item_autolight_sens = new SettingItem();
            item_autooff_light = new SettingItem();
            item_choose_lock = new SettingItem();
            item_smart_unlock = new SettingItem();
            item_reset = new SettingItem();

            item_up_steer_when_leave = new SettingItem();
            item_rear_steer_when_leave = new SettingItem();
            item_eco_pedal = new SettingItem();
            item_move_obj_detect = new SettingItem();
            item_assist_park_front = new SettingItem();
            item_park_radar_auto_disp = new SettingItem();
            item_park_radar_sensitivity = new SettingItem();
            item_first_disp_pic = new SettingItem();
            item_second_disp_pic = new SettingItem();
            item_third_disp_pic = new SettingItem();
            item_speed_rain = new SettingItem();
            item_0x16 = new SettingItem();
            item_0x17 = new SettingItem();
            item_0x18 = new SettingItem();
            item_0x19 = new SettingItem();
            item_0x1A = new SettingItem();
            item_0x1B = new SettingItem();
            item_0x1C = new SettingItem();
            item_0x1D = new SettingItem();
            item_0x1E = new SettingItem();
            item_0x1F = new SettingItem();
            item_0x21 = new SettingItem();
            item_0x22 = new SettingItem();
            item_0x23 = new SettingItem();
            item_0x24 = new SettingItem();
            item_0x25 = new SettingItem();

            item_0x6E_0x01 = new SettingItem();
            item_0x6E_0x02 = new SettingItem();
            item_0x6E_0x03 = new SettingItem();
            item_0x6E_0x04 = new SettingItem();
            item_0x6E_0x05 = new SettingItem();
            item_0x6E_0x06 = new SettingItem();
            item_0x6E_0x07 = new SettingItem();
            item_0x6E_0x08 = new SettingItem();
            item_0x6E_0x09 = new SettingItem();
            item_0x6E_0x0A = new SettingItem();
            item_0x6E_0x0B = new SettingItem();
            item_0x6E_0x0C = new SettingItem();
            item_0x6E_0x0D = new SettingItem();
            item_0x6E_0x0E = new SettingItem();
            item_0x6E_0x0F = new SettingItem();
            item_0x6E_0x10 = new SettingItem();
            item_0x6E_0x11 = new SettingItem();
            item_0x6E_0x12 = new SettingItem();
            item_0x6E_0x13 = new SettingItem();
            item_0x6E_0xFF = new SettingItem();

            item_lang = new SettingItem();

            item_odor_level = new SettingItem();
            item_auto_dis_fog = new SettingItem();
            item_natrual_wind = new SettingItem();
            item_wind_level = new SettingItem();
            item_fragrant = new SettingItem();

            settingList_1 = new ArrayList<ISettingItem>();
            settingList_2 = new ArrayList<ISettingItem>();
            settingList_3 = new ArrayList<ISettingItem>();
            settingList_4 = new ArrayList<ISettingItem>();
            settingListAir = new ArrayList<ISettingItem>();

            menuSetting_1 = new MenuItem();
            menuSetting_2 = new MenuItem();
            menuSetting_3 = new MenuItem();
            menuSetting_4 = new MenuItem();
            menuSettingAir = new MenuItem();
        }
        item_rada_show.setItemTitle(getStr(R.string.hw_rada_show));
        item_rada_show.setItemDialogStr(rada_show);
        item_angle_radar_sens.setItemTitle(getStr(R.string.hw_sidangle_rada_sens));
        item_angle_radar_sens.setItemDialogStr(angle_radar_sens);
        item_center_radar_sens.setItemTitle(getStr(R.string.hw_center_rada_sens));
        item_center_radar_sens.setItemDialogStr(center_radar_sens);
        item_rada_onoff.setItemTitle(getStr(R.string.djgm_RadarSwitch));
        item_rada_onoff.setItemDialogStr(radar_onoff);

        settingList_1.clear();
        settingList_1 = addToSettingItem(settingList_1, item_rada_show);
        settingList_1 = addToSettingItem(settingList_1, item_angle_radar_sens);
        settingList_1 = addToSettingItem(settingList_1, item_center_radar_sens);
        settingList_1 = addToSettingItem(settingList_1, item_0x1F);
        settingList_1 = addToSettingItem(settingList_1, item_rada_onoff);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_17TULE) {
            settingList_1.clear();
            settingList_1 = addToSettingItem(settingList_1, item_rada_show);
            settingList_1 = addToSettingItem(settingList_1, item_angle_radar_sens);
            settingList_1 = addToSettingItem(settingList_1, item_center_radar_sens);
        } else if ( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_16Q50L_P) {
            settingList_1.clear();
            settingList_1 = addToSettingItem(settingList_1, item_0x1F);
            settingList_1 = addToSettingItem(settingList_1, item_rada_onoff);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX50
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_15Q70_REMOVE) {
            settingList_1.clear();
            settingList_1 = addToSettingItem(settingList_1, item_rada_show);
            settingList_1 = addToSettingItem(settingList_1, item_angle_radar_sens);
            settingList_1 = addToSettingItem(settingList_1, item_center_radar_sens);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX70 ){
            settingList_1.clear();
            settingList_1 = addToSettingItem(settingList_1, item_rada_show);
            settingList_1 = addToSettingItem(settingList_1, item_rada_onoff);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX60){
            settingList_1.clear();
            settingList_1 = addToSettingItem(settingList_1, item_rada_show);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI ){
            settingList_1.clear();
            settingList_1 = addToSettingItem(settingList_1, item_rada_show);
            settingList_1 = addToSettingItem(settingList_1, item_angle_radar_sens);
            settingList_1 = addToSettingItem(settingList_1, item_center_radar_sens);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_QX50_P){
            settingList_1.clear();
            settingList_1 = addToSettingItem(settingList_1, item_rada_show);
            settingList_1 = addToSettingItem(settingList_1, item_angle_radar_sens);
            settingList_1 = addToSettingItem(settingList_1, item_center_radar_sens);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_15Q70_KEEP){
            settingList_1.clear();
            settingList_1 = addToSettingItem(settingList_1, item_rada_show);
            settingList_1 = addToSettingItem(settingList_1, item_angle_radar_sens);
            settingList_1 = addToSettingItem(settingList_1, item_center_radar_sens);
        }

        menuSetting_1.setMenuTitle(getStr(R.string.hw_rada_infor));
        menuSetting_1.setSettingItem(settingList_1);
        if (CanApp.getCanBusType() != AutoCanBusType.eCBT_HW_INFINITI_10G37) {
            allMenu = addToMenu(allMenu, menuSetting_1);
        }

        item_doorlock_light_auto.setItemTitle(getStr(R.string.hw_doorunlock_auto_light));
        item_doorlock_light_auto.setItemDialogStr(doorlock_light_auto);
        item_autolight_sens.setItemTitle(getStr(R.string.hw_auto_light_sens));
        item_autolight_sens.setItemDialogStr(autolight_sens);
        item_autooff_light.setItemTitle(getStr(R.string.hw_autooff_light_time));
        item_autooff_light.setItemDialogStr(autooff_light);
        item_choose_lock.setItemTitle(getStr(R.string.hw_choose_unlock));
        item_choose_lock.setItemDialogStr(choose_lock);
        item_smart_unlock.setItemTitle(getStr(R.string.hw_smart_unlock));
        item_smart_unlock.setItemDialogStr(smart_unlock);
        item_reset.setItemTitle(getStr(R.string.hw_car_reset));
        item_reset.setItemDialogStr(reset);

        item_up_steer_when_leave.setItemTitle(getStr(R.string.str_inf_up_steer_when_leave));
        item_up_steer_when_leave.setItemDialogStr(str_inf_up_steer_when_leave);

        item_rear_steer_when_leave.setItemTitle(getStr(R.string.str_inf_rear_steer_when_leave));
        item_rear_steer_when_leave.setItemDialogStr(str_inf_rear_steer_when_leave);

        item_eco_pedal.setItemTitle(getStr(R.string.str_inf_eco_pedal));
        item_eco_pedal.setItemDialogStr(str_inf_eco_pedal);

        item_move_obj_detect.setItemTitle(getStr(R.string.str_inf_move_obj_detect));
        item_move_obj_detect.setItemDialogStr(str_inf_move_obj_detect);

        item_assist_park_front.setItemTitle(getStr(R.string.str_inf_assist_park_front));
        item_assist_park_front.setItemDialogStr(str_inf_assist_park_front);

        item_park_radar_auto_disp.setItemTitle(getStr(R.string.str_inf_park_radar_auto_disp));
        item_park_radar_auto_disp.setItemDialogStr(str_inf_park_radar_auto_disp);

        item_park_radar_sensitivity.setItemTitle(getStr(R.string.str_inf_park_radar_sensitivity));
        item_park_radar_sensitivity.setItemDialogStr(str_inf_park_radar_sensitivity);

        item_first_disp_pic.setItemTitle(getStr(R.string.str_inf_first_disp_pic));
        item_first_disp_pic.setItemDialogStr(str_inf_first_disp_pic);

        item_second_disp_pic.setItemTitle(getStr(R.string.str_inf_second_disp_pic));
        item_second_disp_pic.setItemDialogStr(str_inf_second_disp_pic);

        item_third_disp_pic.setItemTitle(getStr(R.string.str_inf_third_disp_pic));
        item_third_disp_pic.setItemDialogStr(str_inf_third_disp_pic);

        item_speed_rain.setItemTitle(getStr(R.string.str_nissan_speed_sensing));
        item_speed_rain.setItemDialogStr(str_speed_rain);

        item_0x16.setItemTitle(getStr(R.string.E_AUTO_LOCK));
        item_0x16.setItemDialogStr(str_0x16);
        item_0x17.setItemTitle(getStr(R.string.smart_nlock_mart_key));
        item_0x17.setItemDialogStr(str_0x17);
        item_0x18.setItemTitle(getStr(R.string.remote_response));
        item_0x18.setItemDialogStr(str_0x18);
        item_0x19.setItemTitle(getStr(R.string.power_saving_mode));
        item_0x19.setItemDialogStr(str_0x19);
        item_0x1A.setItemTitle(getStr(R.string.change_lanes));
        item_0x1A.setItemDialogStr(str_0x1A);
        item_0x1B.setItemTitle(getStr(R.string.wipe_off_raindrops));
        item_0x1B.setItemDialogStr(str_0x1B);
        item_0x1C.setItemTitle(getStr(R.string.headlight_flashing_answer));
        item_0x1C.setItemDialogStr(str_0x1C);
        item_0x1D.setItemTitle(getStr(R.string.touch_sensor_door));
        item_0x1D.setItemDialogStr(str_0x1D);
        item_0x1E.setItemTitle(getStr(R.string.lock_unlock_sensorch));
        item_0x1E.setItemDialogStr(str_0x1E);
        item_0x1F.setItemTitle(getStr(R.string.radar_volume));
        item_0x1F.setItemDialogStr(str_0x1F);
        item_0x21.setItemTitle(getStr(R.string.engine_gearbox));
        item_0x21.setItemDialogStr(str_0x21);
        item_0x22.setItemTitle(getStr(R.string.active_track_control));
        item_0x22.setItemDialogStr(str_0x22);
        item_0x23.setItemTitle(getStr(R.string.active_lane_feedback));
        item_0x23.setItemDialogStr(str_0x23);
        item_0x24.setItemTitle(getStr(R.string.active_lane_control));
        item_0x24.setItemDialogStr(str_0x24);
        item_0x25.setItemTitle(getStr(R.string.steering_force));
        item_0x25.setItemDialogStr(str_0x25);

        if ( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_16Q50L_P ) {
            settingList_2.clear();
            settingList_2 = addToSettingItem(settingList_2, item_doorlock_light_auto);
            settingList_2 = addToSettingItem(settingList_2, item_autolight_sens);
            settingList_2 = addToSettingItem(settingList_2, item_autooff_light);
            settingList_2 = addToSettingItem(settingList_2, item_choose_lock);
            settingList_2 = addToSettingItem(settingList_2, item_reset);
            settingList_2 = addToSettingItem(settingList_2, item_assist_park_front);
            settingList_2 = addToSettingItem(settingList_2, item_park_radar_auto_disp);
            settingList_2 = addToSettingItem(settingList_2, item_park_radar_sensitivity);
            settingList_2 = addToSettingItem(settingList_2, item_first_disp_pic);
            settingList_2 = addToSettingItem(settingList_2, item_second_disp_pic);
            settingList_2 = addToSettingItem(settingList_2, item_third_disp_pic);
            settingList_2 = addToSettingItem(settingList_2, item_speed_rain);
            settingList_2 = addToSettingItem(settingList_2, item_0x16);
            settingList_2 = addToSettingItem(settingList_2, item_0x17);
            settingList_2 = addToSettingItem(settingList_2, item_0x18);
            settingList_2 = addToSettingItem(settingList_2, item_0x19);
            settingList_2 = addToSettingItem(settingList_2, item_0x1A);
            settingList_2 = addToSettingItem(settingList_2, item_0x1B);
            settingList_2 = addToSettingItem(settingList_2, item_0x1C);
            settingList_2 = addToSettingItem(settingList_2, item_0x1D);
            settingList_2 = addToSettingItem(settingList_2, item_0x1E);
            settingList_2 = addToSettingItem(settingList_2, item_0x21);
            settingList_2 = addToSettingItem(settingList_2, item_0x22);
            settingList_2 = addToSettingItem(settingList_2, item_0x23);
            settingList_2 = addToSettingItem(settingList_2, item_0x24);
            settingList_2 = addToSettingItem(settingList_2, item_0x25);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_17TULE) {
            settingList_2.clear();
            settingList_2 = addToSettingItem(settingList_2, item_doorlock_light_auto);
            settingList_2 = addToSettingItem(settingList_2, item_autolight_sens);
            settingList_2 = addToSettingItem(settingList_2, item_autooff_light);
            settingList_2 = addToSettingItem(settingList_2, item_choose_lock);
            settingList_2 = addToSettingItem(settingList_2, item_smart_unlock);
            settingList_2 = addToSettingItem(settingList_2, item_reset);
            settingList_2 = addToSettingItem(settingList_2, item_speed_rain);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_08_12TEANA_REMOVE) {
            settingList_2.clear();
            settingList_2 = addToSettingItem(settingList_2, item_doorlock_light_auto);
            settingList_2 = addToSettingItem(settingList_2, item_autolight_sens);
            settingList_2 = addToSettingItem(settingList_2, item_autooff_light);
            settingList_2 = addToSettingItem(settingList_2, item_smart_unlock);
            settingList_2 = addToSettingItem(settingList_2, item_speed_rain);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX50
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_15Q70_REMOVE
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_10G37
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_15Q70_KEEP) {
            settingList_2.clear();
            settingList_2 = addToSettingItem(settingList_2, item_doorlock_light_auto);
            settingList_2 = addToSettingItem(settingList_2, item_autolight_sens);
            settingList_2 = addToSettingItem(settingList_2, item_autooff_light);
            settingList_2 = addToSettingItem(settingList_2, item_choose_lock);
            settingList_2 = addToSettingItem(settingList_2, item_smart_unlock);
            settingList_2 = addToSettingItem(settingList_2, item_reset);
            settingList_2 = addToSettingItem(settingList_2, item_up_steer_when_leave);
            settingList_2 = addToSettingItem(settingList_2, item_rear_steer_when_leave);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX70 ){
            settingList_2.clear();
            settingList_2 = addToSettingItem(settingList_2, item_doorlock_light_auto);
            settingList_2 = addToSettingItem(settingList_2, item_autolight_sens);
            settingList_2 = addToSettingItem(settingList_2, item_autooff_light);
            settingList_2 = addToSettingItem(settingList_2, item_choose_lock);
            settingList_2 = addToSettingItem(settingList_2, item_smart_unlock);
            settingList_2 = addToSettingItem(settingList_2, item_reset);
            settingList_2 = addToSettingItem(settingList_2, item_up_steer_when_leave);
            settingList_2 = addToSettingItem(settingList_2, item_rear_steer_when_leave);
            settingList_2 = addToSettingItem(settingList_2, item_move_obj_detect);
            settingList_2 = addToSettingItem(settingList_2, item_assist_park_front);
            settingList_2 = addToSettingItem(settingList_2, item_park_radar_auto_disp);
            settingList_2 = addToSettingItem(settingList_2, item_park_radar_sensitivity);
            settingList_2 = addToSettingItem(settingList_2, item_first_disp_pic);
            settingList_2 = addToSettingItem(settingList_2, item_second_disp_pic);
            settingList_2 = addToSettingItem(settingList_2, item_third_disp_pic);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX60
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX60_P ){
            settingList_2.clear();
            settingList_2 = addToSettingItem(settingList_2, item_eco_pedal);
            settingList_2 = addToSettingItem(settingList_2, item_move_obj_detect);
            settingList_2 = addToSettingItem(settingList_2, item_assist_park_front);
            settingList_2 = addToSettingItem(settingList_2, item_park_radar_sensitivity);
            settingList_2 = addToSettingItem(settingList_2, item_first_disp_pic);
            settingList_2 = addToSettingItem(settingList_2, item_second_disp_pic);
            settingList_2 = addToSettingItem(settingList_2, item_third_disp_pic);
            settingList_2 = addToSettingItem(settingList_2, item_speed_rain);
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI ){
            settingList_2.clear();
            settingList_2 = addToSettingItem(settingList_2, item_doorlock_light_auto);
            settingList_2 = addToSettingItem(settingList_2, item_autolight_sens);
            settingList_2 = addToSettingItem(settingList_2, item_autooff_light);
            settingList_2 = addToSettingItem(settingList_2, item_choose_lock);
            settingList_2 = addToSettingItem(settingList_2, item_smart_unlock);
            settingList_2 = addToSettingItem(settingList_2, item_reset);
            settingList_2 = addToSettingItem(settingList_2, item_speed_rain);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_QX50_P){
            settingList_2.clear();
            settingList_2 = addToSettingItem(settingList_2, item_doorlock_light_auto);
            settingList_2 = addToSettingItem(settingList_2, item_autolight_sens);
            settingList_2 = addToSettingItem(settingList_2, item_autooff_light);
            settingList_2 = addToSettingItem(settingList_2, item_choose_lock);
            settingList_2 = addToSettingItem(settingList_2, item_smart_unlock);
            settingList_2 = addToSettingItem(settingList_2, item_reset);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14Q50_LOW ){
            settingList_2.clear();
            settingList_2 = addToSettingItem(settingList_2, item_doorlock_light_auto);
            settingList_2 = addToSettingItem(settingList_2, item_autolight_sens);
            settingList_2 = addToSettingItem(settingList_2, item_autooff_light);
            settingList_2 = addToSettingItem(settingList_2, item_choose_lock);
            settingList_2 = addToSettingItem(settingList_2, item_reset);
            settingList_2 = addToSettingItem(settingList_2, item_park_radar_auto_disp);
            settingList_2 = addToSettingItem(settingList_2, item_speed_rain);
            settingList_2 = addToSettingItem(settingList_2, item_0x16);
            settingList_2 = addToSettingItem(settingList_2, item_0x17);
            settingList_2 = addToSettingItem(settingList_2, item_0x18);
            settingList_2 = addToSettingItem(settingList_2, item_0x19);
            settingList_2 = addToSettingItem(settingList_2, item_0x1A);
            settingList_2 = addToSettingItem(settingList_2, item_0x1B);
            settingList_2 = addToSettingItem(settingList_2, item_0x1C);
            settingList_2 = addToSettingItem(settingList_2, item_0x21);
            settingList_2 = addToSettingItem(settingList_2, item_0x22);
            settingList_2 = addToSettingItem(settingList_2, item_0x25);
        }

        menuSetting_2.setMenuTitle(getStr(R.string.hw_car_infor));
        menuSetting_2.setSettingItem(settingList_2);
        allMenu = addToMenu(allMenu, menuSetting_2);

        item_0x6E_0x01.setItemTitle(getStr(R.string.reset_tire_monitoring));
        item_0x6E_0x01.setItemDialogStr(str_0x6E_0x01);
        item_0x6E_0x01.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
        item_0x6E_0x02.setItemTitle(getStr(R.string.bnr_jp_unit_tpms));
        item_0x6E_0x02.setItemDialogStr(str_0x6E_0x02);
        item_0x6E_0x05.setItemTitle(getStr(R.string.fuel_economy_unit));
        item_0x6E_0x05.setItemDialogStr(str_0x6E_0x05);
        item_0x6E_0x06.setItemTitle(getStr(R.string.Peugeot_TempUnit));
        item_0x6E_0x06.setItemDialogStr(str_0x6E_0x06);
        item_0x6E_0x07.setItemTitle(getStr(R.string.low_temperature_alarm));
        item_0x6E_0x07.setItemDialogStr(str_0x6E_0x07);
        item_0x6E_0x08.setItemTitle(getStr(R.string.vehicle_control));
        item_0x6E_0x08.setItemDialogStr(str_0x6E_0x08);
        item_0x6E_0x09.setItemTitle(getStr(R.string.idling));
        item_0x6E_0x09.setItemDialogStr(str_0x6E_0x09);
        item_0x6E_0x0A.setItemTitle(getStr(R.string.idling_stop_car));
        item_0x6E_0x0A.setItemDialogStr(str_0x6E_0x0A);
        item_0x6E_0x0B.setItemTitle(getStr(R.string.hw_bk_navi));
        item_0x6E_0x0B.setItemDialogStr(str_0x6E_0x0B);
        item_0x6E_0x0C.setItemTitle(getStr(R.string.HWN_AverageSpeed));
        item_0x6E_0x0C.setItemDialogStr(str_0x6E_0x0C);
        item_0x6E_0x0D.setItemTitle(getStr(R.string.fuel_economy));
        item_0x6E_0x0D.setItemDialogStr(str_0x6E_0x0D);
        item_0x6E_0x0E.setItemTitle(getStr(R.string.home));
        item_0x6E_0x0E.setItemDialogStr(str_0x6E_0x0E);
        item_0x6E_0x0F.setItemTitle(getStr(R.string.TPMS));
        item_0x6E_0x0F.setItemDialogStr(str_0x6E_0x0F);
        item_0x6E_0x10.setItemTitle(getStr(R.string.driving_distance_time));
        item_0x6E_0x10.setItemDialogStr(str_0x6E_0x10);
        item_0x6E_0x11.setItemTitle(getStr(R.string.hw_bk_conti_mile));
        item_0x6E_0x11.setItemDialogStr(str_0x6E_0x11);
        item_0x6E_0x12.setItemTitle(getStr(R.string.sound));
        item_0x6E_0x12.setItemDialogStr(str_0x6E_0x12);
        item_0x6E_0x13.setItemTitle(getStr(R.string.GMRightHand));
        item_0x6E_0x13.setItemDialogStr(str_0x6E_0x13);
        item_0x6E_0xFF.setItemTitle(getStr(R.string.str_q50l_cannot_entered));
        item_0x6E_0xFF.setItemDialogStr(str_0x6E_0xFF);
        item_0x6E_0x03.setItemTitle(getStr(R.string.recommended_tire_front));
        item_0x6E_0x03.setItemDialogStr(str_0x6E_0x03);
        item_0x6E_0x04.setItemTitle(getStr(R.string.recommended_tire_back));
        item_0x6E_0x04.setItemDialogStr(str_0x6E_0x04);

        settingList_3.clear();

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX70){
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x02);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x05);
        }else {
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x01);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x02);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x03);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x04);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x05);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x06);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x07);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x08);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x09);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x0A);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x0B);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x0C);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x0D);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x0E);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x0F);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x10);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x11);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x12);
            settingList_3 = addToSettingItem(settingList_3, item_0x6E_0xFF);
        }
        settingList_3 = addToSettingItem(settingList_3, item_0x6E_0x13);

        menuSetting_3.setMenuTitle(getStr(R.string.str_other_setting));
        menuSetting_3.setSettingItem(settingList_3);
        if (AutoCanBusType.eCBT_HW_INFINITI_16Q50L_P == CanApp.getCanBusType()
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX70
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14Q50_LOW) {
            allMenu = addToMenu(allMenu, menuSetting_3);
        }

        item_lang.setItemTitle(getStr(R.string.raise_hd_launguage_mode));
        item_lang.setItemDialogStr(str_lang);

        settingList_4.clear();
        settingList_4 = addToSettingItem(settingList_4, item_lang);
        menuSetting_4.setMenuTitle(getStr(R.string.djgm_Language));

        menuSetting_4.setSettingItem(settingList_4);
        if (AutoCanBusType.eCBT_HW_INFINITI_16Q50L_P == CanApp.getCanBusType()
        || AutoCanBusType.eCBT_HW_INFINITI_14Q50_LOW == CanApp.getCanBusType() ) {
            allMenu = addToMenu(allMenu, menuSetting_4);
        }

        item_odor_level.setItemTitle(getStr(R.string.str_inf_odor_level));
        item_odor_level.setItemDialogStr(str_inf_odor_level);

        item_auto_dis_fog.setItemTitle(getStr(R.string.str_inf_auto_dis_fog));
        item_auto_dis_fog.setItemDialogStr(str_inf_auto_dis_fog);

        item_natrual_wind.setItemTitle(getStr(R.string.str_inf_natural_wind));
        item_natrual_wind.setItemDialogStr(str_inf_natural_wind);

        item_wind_level.setItemTitle(getStr(R.string.str_inf_wind_level));
        item_wind_level.setItemDialogStr(str_inf_wind_level);

        item_fragrant.setItemTitle(getStr(R.string.str_inf_fragrant));
        item_fragrant.setItemDialogStr(str_inf_fragrant);

        settingListAir.clear();
        settingListAir = addToSettingItem(settingListAir, item_odor_level);
        settingListAir = addToSettingItem(settingListAir, item_auto_dis_fog);
        settingListAir = addToSettingItem(settingListAir, item_natrual_wind);
        settingListAir = addToSettingItem(settingListAir, item_wind_level);
        settingListAir = addToSettingItem(settingListAir, item_fragrant);
        menuSettingAir.setMenuTitle(getStr(R.string.main_carAir));
        menuSettingAir.setSettingItem(settingListAir);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI) {
            allMenu = addToMenu(allMenu, menuSettingAir);
        }
    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    //车门数据有变化才刷新
    int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {
        //mDoorView.mFront=Util.getData(pData[4],2,2);
        mDoorView.mFrontLeft = Util.getData(pData[4], 7, 7);
        mDoorView.mFrontRight = Util.getData(pData[4], 6, 6);
        mDoorView.mRear = Util.getData(pData[4], 3, 3);
        mDoorView.mRearLeft = Util.getData(pData[4], 5, 5);
        mDoorView.mRearRight = Util.getData(pData[4], 4, 4);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
			if (old_door_data != Util.getData(pData[4], 3, 7)) {
				mDoorView.RefreshWithoutTimeout();
			}
        }
        old_door_data = Util.getData(pData[4], 3, 7);
    }

    private void ReadCarInfo(byte[] pData, int size) {
        release_type = 1;
        if ((pData[5] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[4] & 0xFF);
        } else {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
        readAngleInfo(pData[8], pData[9]);
    }

    private void ReadRadarInfo(byte[] pData, int size) {
        mRadarVedioView.mRearLeft = getRadarLevel4Four(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarLevel4Four(pData[3]);
        mRadarVedioView.mRearMidRight = getRadarLevel4Four(pData[4]);
        mRadarVedioView.mRearRight = getRadarLevel4Four(pData[5]);
        mFrontRadarView.mRearLeft = getRadarLevel4Four(pData[2]);
        mFrontRadarView.mRearMidLeft = getRadarLevel4Four(pData[3]);
        mFrontRadarView.mRearMidRight = getRadarLevel4Four(pData[4]);
        mFrontRadarView.mRearRight = getRadarLevel4Four(pData[5]);

        mRadarVedioView.mFrontLeft = getRadarLevel4Four(pData[6]);
        mRadarVedioView.mFrontMidLeft = getRadarLevel4Four(pData[7]);
        mRadarVedioView.mFrontMidRight = getRadarLevel4Four(pData[8]);
        mRadarVedioView.mFrontRight = getRadarLevel4Four(pData[9]);
        mFrontRadarView.mFrontLeft = getRadarLevel4Four(pData[6]);
        mFrontRadarView.mFrontMidLeft = getRadarLevel4Four(pData[7]);
        mFrontRadarView.mFrontMidRight = getRadarLevel4Four(pData[8]);
        mFrontRadarView.mFrontRight = getRadarLevel4Four(pData[9]);

        if (pData[12] == 1) {
            mCanbusData.setShow_radar(1);
        } else if (pData[12] == 0) {
            mCanbusData.setShow_radar(0);
        }
        radar_Handler.sendEmptyMessage(SHOW_RADAR);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }
    }

    //1:  紅2 黃3 。藍2。	10
    //2:  紅2 黃3 。藍1。89
    //3  :紅2 黃3 。 67
    //4:  紅2 黃2 。 5
    //5:  紅2  黃1 。34
    //6:  紅2  2
    //7:  紅1  1
    //8:  無

    private int getRadarLevel4Four(int data) {
        int radarData = 0;
        radarData = data & 0xff;
        int level = 8;
        if (radarData == 0xFF) {
            level = 8;
        } else if (radarData == 1) {
            level = 7;
        } else if (radarData == 2) {
            level = 5;
        } else if (radarData == 3) {
            level = 3;
        } else if (radarData == 4) {
            level = 1;
        }
        Log.i(TAG, "level " + level);
        return level;
    }

    /**
     * @param pData
     * @param size
     */

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 6, 6));
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.rightChairHeat(Util.getData(pData[2], 0, 2));
        air_obj.AC(Util.getData(pData[3], 6, 6));
        if (Util.getData(pData[3], 3, 4) == 0) {
            air_obj.cycleMode(2); //外
        } else if (Util.getData(pData[3], 3, 4) == 1) {
            air_obj.cycleMode(1); //内
        } else if (Util.getData(pData[3], 3, 4) == 2) {
            air_obj.cycleMode(3); //自动内外循环
        }
        air_obj.dual(Util.getData(pData[3], 2, 2));
        air_obj.autoDisFog(Util.getData(pData[4], 6, 6));
        air_obj.setAirQuality(Util.getData(pData[4], 7, 7));
        air_obj.rearDisFog(Util.getData(pData[4], 5, 5));
        air_obj.frontDisFog(Util.getData(pData[4], 4, 4));
        air_obj.leftChairHeat(Util.getData(pData[4], 0, 2));
        //主驾驶风向
        air_obj.windMode(dealWindMode(Util.getData(pData[6], 0, 3)));
        if (Util.getData(pData[3], 7, 7) == 1) {        //上出风口,上出风口 和 吹风模式中的 上吹风 有任意一个为1  则显示 上吹风图标
            air_obj.windMode(MyContants.WM_UP);
        }
        //副驾驶风向
        air_obj.setWindModeRight(dealWindModeRight(Util.getData(pData[6], 4, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(pData[7]);

        if ((pData[8] & 0xFF) == 0xFE) {
            air_obj.setLeftTemp("LOW");
        } else if ((pData[8] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else {
            float temp = (float) (Util.get1byteToShort(pData[8]) * 0.5f);
            air_obj.setLeftTemp("" + temp + "℃");
        }

        if ((pData[9] & 0xFF) == 0xFE) {
            air_obj.setRightTemp("LOW");
        } else if ((pData[9] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("HI");
        } else {
            float temp = (float) (Util.get1byteToShort(pData[9]) * 0.5f);
            air_obj.setRightTemp("" + temp + "℃");
        }

        if (CanApp.air_show &&
                (air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)) {
            mAirView.Refresh();
        } else {
            mAirView.HideMsg();
        }
    }

    private void ReadAirInfoRear(byte[] pData, int size) {
        try {
            air_obj_rear.airPower(Util.getData(pData[4], 4, 4));
            air_obj_rear.AC(Util.getData(pData[3], 6, 6));
            air_obj_rear.windMode(dealWindModeRear(pData[10]));
            air_obj_rear.autoMode(Util.getData(pData[3], 0));
            air_obj_rear.rear(Util.getData(pData[3], 1));
            air_obj_rear.windLevelMax(5);
            air_obj_rear.windLevel(pData[11]);
            if ((pData[12] & 0xFF) == 0xFE) {
                air_obj_rear.setLeftTemp("LOW");
            } else if ((pData[12] & 0xFF) == 0xFF) {
                air_obj_rear.setLeftTemp("HI");
            } else {
                float temp = (float) (Util.get1byteToShort(pData[12]) * 0.5f);
                air_obj_rear.setLeftTemp("" + temp + "℃");
            }

            air_obj_rear.setRightTemp("REAR");
            if (CanApp.air_show &&
                    (air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() > 0)) {
                mAirView_rear.Refresh();
            } else {
                mAirView_rear.HideMsg();
            }
        } catch (Exception e) {
            Log.i(TAG, "air " + e.getMessage());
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
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x05:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x08://上一曲，菜单左
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09://下一曲，菜单右
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }

    private void panelClick2A(int keycode) {
        {
            // TODO Auto-generated method stub
            if (mCurrentSWCKeyCode != 0
                    || mbSWCLongPress == true) {
                return;
            }

            mbSWCLongPress = false;
            mSWCKeyIntervalTime = System.currentTimeMillis();
            mHandler.removeMessages(SWC_LONG_PRESS);

            switch (keycode) {
                case 0x01:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    break;
                case 0x06:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                    break;
                case 0x16:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                    break;
                case 0x17:
                case 0x19:
                case 0x1B:
                case 0x1D:
                case 0x4D:
                case 0x58:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    break;
                case 0x18:
                case 0x1A:
                case 0x1C:
                case 0x1E:
                case 0x4E:
                case 0x57:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    break;
                case 0x10:    //DEST
                case 0x11:    //ROUTE
                case 0x12:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                    break;
                case 0x13:    //INFO
                case 0x14:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
                    break;
                case 0x15:    //STATUS
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                    break;
                case 0x24:    //media
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                    break;
                case 0x33:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                    break;
                case 0x61://BRIGHT+
                    Util.addBrightness();
                    break;
                case 0x62://BRIGHT-
                    Util.subBrightness();
                    break;
                default:
                    break;
            }
        }
    }

    private void panelClick(int keycode) {
        // TODO Auto-generated method stub
        if (mCurrentSWCKeyCode != 0
                || mbSWCLongPress == true) {
            return;
        }

        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keycode) {
            case 0x01:  //power 短按是静音 长按是power。
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
                break;
            case 0x0F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x17:
            case 0x19:
            case 0x1B:
            case 0x1D:
            case 0x58:
            case 0x4D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x18:
            case 0x1A:
            case 0x1C:
            case 0x1E:
            case 0x4E:
            case 0x57:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x1F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            case 0x20:
            case 0x21:
            case 0x25:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x28:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x2C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x31:
            case 0x39:
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x37:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x3F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x40:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x41:
                Util.goToBand(mServiceContext);
                break;
            case 0x42:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x43:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x45:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x46:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x4B:
                Util.goToBand(mServiceContext);
                break;
            case 0x56:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x61://BRIGHT+
                Util.addBrightness();
                break;
            case 0x62://BRIGHT-
                Util.subBrightness();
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
            if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) {
                PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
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
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x00:
                return 0;
            case 0x03:
                return MyContants.WM_DOWN;
            case 0x05:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x06:
                return MyContants.WM_PARALLEL;
            case 0x0C:
                return MyContants.WM_UP_DOWN;

        }
        return 0;
    }

    private int dealWindModeRight(int data) {
        switch (data) {
            case 0x00:
                return 0;
            case 0x03:
                return MyContants.WM_DOWN;
            case 0x05:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x06:
                return MyContants.WM_PARALLEL;
            case 0x0C:
                return MyContants.WM_UP_DOWN;

        }
        return 0;
    }

    private int dealWindModeRear(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_AUTO;
            case 0x02:
                return MyContants.WM_DOWN;
            case 0x03:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x04:
                return MyContants.WM_PARALLEL;
            case 0x00:
                return 0;

        }
        return 0;
    }

    @Override
    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources()
                .getString(str_id);
    }

    /**
     * 0到54 范围
     * -1 右
     * 1 左
     * @param
     */
    private void readAngleInfo(byte dataH, byte dataL) {
        int eps = Util.get2byteToInt(dataH, dataL);
        Log.d(TAG, "readAngleInfo start eps==" + eps + "Util.getData(dataH, 7, 7)=" + Util.getData(
                dataH, 7, 7));
        int direction = 0;
        if (Util.getData(dataH, 7, 7) == 1) {    //左
            direction = 1;
            eps = (65535 - eps) / 10;
        } else {        //右
            direction = -1;
            eps = eps / 10;
        }
        if (eps >= 54) {
            eps = 54;
        }
        Log.d(TAG, "readAngleInfo direction== " + direction);
        Log.d(TAG, "readAngleInfo end angle==" + eps);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        }
        return mAirView_rear;
    }

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
            int mTotleIndex,
            int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist,
            String mDisplayname,
            int mHour, int mMinute, int mSecond) {
        if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
            sendMediaInfo();
        }
    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        Log.d(TAG, "BtInfo type==" + type);
        byte[] pData = new byte[15];
        pData[0] = 0x0d;
        pData[1] = (byte) 0x91;
        pData[2] = 0x0A;
        sendCmdToCan(pData, pData.length);
    }

    @Override
    public void ModeChangCallBack(int arg0, String arg1) {
        byte[] pData = new byte[15];
        mCurSource = arg0;
        switch (arg0) {
            case AppMode.TUNER:
                RadioInfo();
                return;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                pData[2] = 0x0d;
                break;
            case AppMode.DVD:
                pData[2] = 0x07;
                break;
            case AppMode.TV:
                pData[2] = 0x08;
                break;
            case AppMode.NAVI:
                pData[2] = 0x09;
                break;
            case AppMode.BTHFP:
                pData[2] = 0x0A;
                break;
            case AppMode.IPOD:
                pData[2] = 0x0b;
                break;
            case AppMode.AUX:
                pData[2] = 0x0c;
                break;
            case AppMode.BTA2DP:
                pData[2] = 0x17;
                break;
        }
        pData[0] = 0x0d;
        pData[1] = (byte) 0x91;
        sendCmdToCan(pData, pData.length);
    }

    @Override
    public boolean RadioInfo() {
        byte[] pData = new byte[15];
        String sendData = null;
        if (RadioInfoData.RadioInfo_band == 0) {
            pData[2] = 0x01;
            if (RadioInfoData.RadioInfo_Freq >= 10000) {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
            } else {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        } else if (RadioInfoData.RadioInfo_band == 1) {
            pData[2] = 0x02;
            if (RadioInfoData.RadioInfo_Freq >= 10000) {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
            } else {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        } else if (RadioInfoData.RadioInfo_band == 2) {
            pData[2] = 0x03;
            if (RadioInfoData.RadioInfo_Freq >= 10000) {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
            } else {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        } else if (RadioInfoData.RadioInfo_band == 3) {
            pData[2] = 0x04;
            sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " "
                    + RadioInfoData.RadioInfo_Freq;
        } else if (RadioInfoData.RadioInfo_band == 4) {
            pData[2] = 0x05;
            sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " "
                    + RadioInfoData.RadioInfo_Freq;
        }
        pData[0] = 0x0d;
        pData[1] = (byte) 0x91;

        for (int i = 0; i < sendData.length(); i++) {
            pData[i + 3] = (byte) sendData.charAt(i);
        }

        if (mCurSource == AppMode.TUNER) {
            sendCmdToCan(pData, pData.length);
        }
        return false;
    }

    private void sendMediaInfo() {
        byte[] sendData = new byte[15];
        sendData[0] = 0x0d;
        sendData[1] = (byte) 0x91;
        sendData[2] = 0x0d;
        String index = String.format("%03d", MediaInfo.mCurrentIndex);
        String minute = String.format("%02d", MediaInfo.MediaInfo_CurPos / 60);
        String second = String.format("%02d", MediaInfo.MediaInfo_CurPos % 60);

        String sendStr = index + " " + minute + second;
        for (int k = 0; k < sendStr.length(); k++) {
            sendData[k + 3] = (byte) sendStr.charAt(k);
        }
        if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
            sendCmdToCan(sendData, sendData.length);
        }
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0x02;
        cmdByte[1] = (byte) 0x3D;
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
                    cmdByte[2] = 0x02;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x02;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x04;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x04;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x05;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x05;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x06;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x06;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_cycle_btn:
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
                    cmdByte[2] = 0x0B;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0B;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0C;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0C;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0D;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0D;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0E;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0E;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0F;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0F;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_mode_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x15;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x15;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_mode_sub:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x16;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x16;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_mode_right:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x24;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x24;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add_rear:
            case R.id.air_set_right_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec_rear:
            case R.id.air_set_right_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x21;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x21;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x2A;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x2A;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x2B;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x2B;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_air_off_on_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x2E;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x2E;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_quality:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x38;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x38;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_up:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x39;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x39;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x3A;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x3A;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_mode:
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
                    cmdByte[2] = 0x29;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x29;
                    cmdByte[3] = 0x01;
                }
                break;

            case R.id.air_set_left_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x11;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x11;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x12;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x12;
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
    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }


    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        //acc 上电时，发送时间信息。
        if (AccOn == 1) {
//					sendTimeInfo();
        }
    }

    private int mCurMinute = -1;

    @Override
    public void TimeChangCallBack() {
        Time t = new Time();
        t.setToNow();
        if (mCurMinute != t.minute) {
            mCurMinute = t.minute;
            byte[] pData = new byte[12];
            pData[0] = 0x0A;
            pData[1] = (byte) 0xCB;
            pData[2] = 0;
            pData[3] = 0;
            pData[4] = 0;
            pData[5] = (byte) t.hour; // 0-23
            pData[6] = (byte) t.minute;
            ContentResolver cv = mServiceContext.getContentResolver();
            String strTimeFormat = android.provider.Settings.System.getString(
                    cv, android.provider.Settings.System.TIME_12_24);

            if (strTimeFormat != null && strTimeFormat.equals("24")) {
                pData[7] = 0x01;
            } else {
                pData[7] = 0;
                if (t.hour == 0x00) {
                    pData[5] = 12;
                }
            }
            if (t.hour > 11) {
                pData[8] = 0x01;
            } else {
                pData[8] = 0x00;
            }
            sendCmdToCan(pData, pData.length);
        }
        sendCarType();
    }

    private final static int SHOW_RADAR = 1;
    private final static int UPDATE_OIL = 2;
    private final static int INIT_OIL = 3;
    private final static int PAGE_ID_OIL = 0;
    private final static int PAGE_ID_HISTORY_OIL = 1;

    RelativeLayout relLayout = null;

    Handler radar_Handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            // TODO Auto-generated method stub
            super.handleMessage(msg);
            switch (msg.what) {
                case SHOW_RADAR:
                    relLayout = (RelativeLayout) mRadarVedioView.getLayout().findViewById(
                            R.id.radar_right_show_layout);
                    if (mCanbusData.getShow_radar() == 1) {
                        relLayout.setVisibility(View.VISIBLE);
                    } else {
                        relLayout.setVisibility(View.GONE);
                    }
                    relLayout = null;
                    break;
                case UPDATE_OIL:
                    if (utils_oil == null) {
                        utils_oil = new HW_Nissan_INFINITI_OilUtils(mServiceContext);
                    }
                    if (tv_title == null) {
                        return;
                    }
                    switch (PAGE_ID) {
                        case PAGE_ID_OIL:
                            utils_oil.hideHistoryOil();
                            utils_oil.showOil();
                            tv_title.setText(R.string.str_oil_mile);
                            break;
                        case PAGE_ID_HISTORY_OIL:
                            utils_oil.hideOil();
                            utils_oil.showHistoryOil();
                            tv_title.setText(R.string.str_oil_history);
                            break;
                    }
                    utils_oil.updateOil();
                    utils_oil.updateHistoryOil();
                    mCanbusData.setRefreshType(CanBaseData.CanOilType);
                    NotifyUI(mCanbusData, 1);
                    break;
            }
        }
    };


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
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }

        if (imageID == R.drawable.can_air) {
            ((CanActivity) canActivity)
                    .switchFragment(Fragment_AirSetMondeo.class
                            .getName());
        } else if (imageID == R.drawable.can_setting) {
            ((CanActivity) canActivity)
                    .switchFragment(HW_SettingFragmet.class
                            .getName());
        } else if (imageID == R.drawable.can_tpms) {
            ((CanActivity) canActivity)
                    .switchFragment(TpmsFragment.class
                            .getName());
        } else if (imageID == R.drawable.can_oil) {
            ((CanActivity) canActivity)
                    .switchFragment(CustomizedFragment.class
                            .getName());
        } else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class.getName());
        } else if (imageID == R.drawable.can_cd) {
            canActivity.switchFragment(HW_INFINITI_CD_Fragment.class.getName());
        } else if(imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }

    }


    private void ReadTpmsInfo(byte[] pData, int size) {
        //左前胎压处理
        tpmsList.clear();
        if (Util.get1byteToShort(pData[4]) == 0xff) {
            front_left_tpms.setPressureStr("_._");
        } else {
            front_left_tpms.setPressureStr(dealTheBar(pData[4]) + " bar");
        }
        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        tpmsList.add(front_left_tpms);

        if (Util.get1byteToShort(pData[5]) == 0xff) {
            front_right_tpms.setPressureStr("_._");
        } else {
            front_right_tpms.setPressureStr(dealTheBar(pData[5]) + " bar");
        }
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        tpmsList.add(front_right_tpms);

        if (Util.get1byteToShort(pData[6]) == 0xff) {
            rear_left_tpms.setPressureStr("_._");
        } else {
            rear_left_tpms.setPressureStr(dealTheBar(pData[6]) + " bar");
        }
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        tpmsList.add(rear_left_tpms);

        if (Util.get1byteToShort(pData[7]) == 0xff) {
            rear_right_tpms.setPressureStr("_._");
        } else {
            rear_right_tpms.setPressureStr(dealTheBar(pData[7]) + " bar");
        }
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        tpmsList.add(rear_right_tpms);

        bk_tpms.setPressureStr("_._");
        bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
        tpmsList.add(bk_tpms);

        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);

    }

    private float dealTheBar(byte pData) {
        return Util.floatCutOne(Util.get1byteToShort(pData) * 0.1f);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().
                equals(getStr(R.string.hw_car_reset))) {
            item_reset.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_launguage_mode))) {
            item_lang.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.reset_tire_monitoring))) {
            item_0x6E_0x01.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_jp_unit_tpms))) {
            item_0x6E_0x02.setItemIndex(which);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }

    private void ReadEqInfo(byte[] pData, int size) {
        mEqDataInfo.m_bCurrVol = (byte) pData[2];
        mEqDataInfo.m_bBal = getEqData(pData[3]);
        mEqDataInfo.m_bFad = getEqData(pData[4]);
        mEqDataInfo.m_bBass = getEqData(pData[5]);
        mEqDataInfo.m_bMid = getEqData(pData[6]);
        mEqDataInfo.m_bTre = getEqData(pData[7]);
        mEqDataInfo.m_bMute = (byte)(Util.getData(pData[8],5,5));
        mEqDataInfo.m_bOnOffTemp = (byte) (Util.getData(pData[8], 4, 4));

        mEqDataInfo.m_bSurroundSound = (byte) (Util.getData(pData[8], 3, 3));
        if (pData[0] > 7) {
            mEqDataInfo.m_bBoom = (byte) (Util.getData(pData[9], 0, 3));//环绕音量，模拟器数据长度不够
        }

        mEqDataInfo.m_bSpeedOfLinkage = (byte) (Util.getData(pData[8], 0, 2));
        mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);

        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private byte getEqData(int index) {
        byte data = 0;
        if (index == 0xFB) {
            data = 0;
        } else if (index == 0xFC) {
            data = 1;
        } else if (index == 0xFD) {
            data = 2;
        } else if (index == 0xFE) {
            data = 3;
        } else if (index == 0xFF) {
            data = 4;
        } else {
            data = (byte) (index + 5);
        }
        return data;
    }

    private int getEQSting(byte index) {
        int Rid = R.string.space;
        switch (index) {
            case 0:
                Rid = R.string.close;
                break;
            case 1:
                Rid = R.string.baic_1l;
                break;
            case 2:
                Rid = R.string.baic_2l;
                break;
            case 3:
                Rid = R.string.baic_3l;
                break;
            case 4:
                Rid = R.string.baic_4l;
                break;
            case 5:
                Rid = R.string.baic_5l;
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

    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
        @Override
        public void onClick(View v) {
            byte[] data = new byte[0x04];
            data[0] = (byte) 0x02;
            data[1] = (byte) 0xAD;
            switch (v.getId()) {
                case R.id.btn_vol_add:
                    data[2] = 0x01;
                    data[3] = 0x01;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_sub:
                    data[2] = 0x01;
                    data[3] = (byte) 0xFF;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_add:
                    data[2] = 0x06;
                    data[3] = 1;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    data[2] = 0x06;
                    data[3] = data[3] = (byte) 0xFF;
                    ;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    data[2] = 0x05;
                    data[3] = 1;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_sub:
                    data[2] = 0x05;
                    data[3] = data[3] = (byte) 0xFF;
                    ;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    data[2] = 0x04;
                    data[3] = 1;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    data[2] = 0x04;
                    data[3] = data[3] = (byte) 0xFF;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_down:
                    data[2] = 0x03;
                    data[3] = 1;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_up:
                    data[2] = 0x03;
                    data[3] = data[3] = (byte) 0xFF;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_left:
                    data[2] = 0x02;
                    data[3] = data[3] = (byte) 0xFF;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_right:
                    data[2] = 0x02;
                    data[3] = 1;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_add:
                    data[2] = 0x07;
                    data[3] = 0x01;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_sub:
                    data[2] = 0x07;
                    data[3] = (byte) 0xFF;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_boom_add:
                    data[2] = 0x08;
                    data[3] = 0x01;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_boom_sub:
                    data[2] = 0x08;
                    data[3] = (byte) 0xFF;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = 0x09;
                    if (mEqDataInfo.m_bSurroundSound == 0) {
                        data[3] = 1;
                    } else {
                        data[3] = 0;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_on_off_temp:
                    data[2] = 0x0A;
                    if (mEqDataInfo.m_bOnOffTemp == 0) {
                        data[3] = 1;
                    } else {
                        data[3] = 0;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_mute:
                    data[2] = 0x0B;
                    if (mEqDataInfo.m_bMute == 0) {
                        data[3] = 1;
                    } else {
                        data[3] = 0;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                default:
                    break;
            }
        }
    }

    // 0x22 面板旋钮
    private byte preKnobValue = 0x00;

    private void readKnobInfo(byte[] pData) {
        int currKnobValue = pData[3] - preKnobValue;
        if (pData[2] == 0x01) {
            if (currKnobValue > 0) {
                goToOffset(currKnobValue, OpandoraKeyIndex.KEY_VOL_ADD);
            } else {
                goToOffset(-currKnobValue, OpandoraKeyIndex.KEY_VOL_DEC);
            }
        } else if (pData[2] == 0x02) {
            if (currKnobValue > 0) {
                goToOffset(currKnobValue, OpandoraKeyIndex.KEY_SMART_CCW);
            } else {
                goToOffset(-currKnobValue, OpandoraKeyIndex.KEY_SMART_CW);
            }
        }
        preKnobValue = pData[3];
    }

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList()
    {
        return myCarInfoList;
    }

    ArrayList<ICarInfoItem> myCarInfoList =null;
    ICarInfoItem item_Speed= new CarInfoItem();
    ICarInfoItem item_Oil= new CarInfoItem();
    ICarInfoItem item_ParkingRadar = new CarInfoItem();
    ICarInfoItem item_Park= new CarInfoItem();
    ICarInfoItem item_Reverse= new CarInfoItem();
    ICarInfoItem item_Ill= new CarInfoItem();
    ICarInfoItem item_Acc= new CarInfoItem();
    ICarInfoItem getItem_Light= new CarInfoItem();

    ICarInfoItem item_0x32Date02= new CarInfoItem(); //发动机转速
    ICarInfoItem item_0x32Date04= new CarInfoItem(); //瞬时车速

    private void readCarInfo(byte[] pData, int size) {
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }
        myCarInfoList.clear();
        if(pData[1] == (byte)0x11){
            int mAcc = Util.getData(pData[2],0);
            int mIll = Util.getData(pData[2],1);
            int mReverse = Util.getData(pData[2],2);
            int mPark = Util.getData(pData[2],3);

            String sAcc = getResult(mAcc,0,getStr(R.string.str_power_off),getStr(R.string.str_power_on));
            String sIll = getResult(mIll,0,getStr(R.string.peugeot_close_headlight),getStr(R.string.peugeot_open_headlight));
            String sReverse = getResult(mReverse,0,getStr(R.string.bnr_gs_reverse_no),getStr(R.string.bnr_gs_reverse_yes));
            String sPark = getResult(mPark,0,getStr(R.string.bnr_ford_hand_park_0),getStr(R.string.bnr_ford_hand_park_1));

            setICarInfoItem(item_Park,"PARK",sPark);
            setICarInfoItem(item_Reverse,"REVERSE",sReverse);
            setICarInfoItem(item_Ill,"ILL",sIll);
            setICarInfoItem(item_Acc,"ACC",sAcc);
        }else if(pData[1] == (byte)0x32){
            float mDate02 = Util.get2byteToInt(pData[4],pData[5]);
            float mDate04 = Util.get2byteToInt(pData[6],pData[7]);

            String sDate02 = mDate02+"";
            String sDate04 = mDate04+"";

            setICarInfoItem(item_0x32Date02,getStr(R.string.hw_cq_rotation),sDate02);
            setICarInfoItem(item_0x32Date04,getStr(R.string.hw_cq_speed),sDate04);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    private void setICarInfoItem(ICarInfoItem item, String mTitle, String sValue) {
        if(item == null){
            item= new CarInfoItem();
        }
        item.setTitle(mTitle);
        item.setValue(sValue);
        if (!myCarInfoList.contains(item)) {
            myCarInfoList.add(item);
        }
    }

    private String getResult(float value, int mParam ,String str0, String str1) {
        String mResult = null;
        if(value == mParam){
            mResult = str0;
        }else{
            mResult = str1;
        }
        return mResult;
    }

    /**
     * 发送车型信息
     */
    private void sendCarType(){
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI){
            sendStringCmd("02240131");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_15Q70_KEEP){
            sendStringCmd("02240231");
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_15Q70_REMOVE){
            sendStringCmd("02240331");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX60){
            sendStringCmd("02240431");
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX60_P){
            sendStringCmd("02240531");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_16Q50L){
            sendStringCmd("02240631");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_16Q50L_P){
            sendStringCmd("02240731");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_21Q50L){
            sendStringCmd("02240831");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_QX50_P){
            sendStringCmd("02240931");
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX50){
            sendStringCmd("02240A31");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_08_12TEANA_KEEP){
            sendStringCmd("02240B31");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_08_12TEANA_REMOVE){
            sendStringCmd("02240C31");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_11FX35){
            sendStringCmd("02240D31");
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_10G37){
            sendStringCmd("02240E31");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14QX70){
            sendStringCmd("02240F31");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_14Q50_LOW){
            sendStringCmd("02241031");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_20QX60_CD){
            sendStringCmd("02241331");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_20QX60_CD_P){
            sendStringCmd("02241431");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_08_14Murano_P
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_08_14Murano){
            sendStringCmd("02241531");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_08_14Murano_P_Remove||
                CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_08_14Murano_Remove){
            sendStringCmd("02241631");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_INFINITI_20Q70_CD){
            sendStringCmd("02241731");
        }
    }
}
