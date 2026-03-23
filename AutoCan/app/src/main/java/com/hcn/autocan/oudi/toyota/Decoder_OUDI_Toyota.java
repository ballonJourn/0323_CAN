package com.hcn.autocan.oudi.toyota;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaCDFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaEQFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaOilFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaPowerFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaScreenFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaTPMSFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
//import com.hcn.input.InputController;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
/***
 * www
 * 2021-11-10
 * 歐迪丰田14代皇冠串口通讯协议V2
 * 空调标灰 不做
 * 胎压标灰 不做
 * 油电混合标灰 不做
 * **/
public class Decoder_OUDI_Toyota extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "OuDI Toyota-->";
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
    SharedPreferencesUtil mSharedPreferencesUtil = null;
    int mHaveRightVedio = 0;
    private CanbusData_Raise_Toyota mCanbusData;
    private int flag_auto_eq = 0;//标记是否手动进入功放界面
   // private InputController mInputController;
    int[] AIR_INVISIBLE_ID = {R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up, R.id.air_set_wind_down,
            R.id.air_set_wind_palle, R.id.air_set_steer,};

    int[] VISIBLE_ID = {
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_wind_mode,
            R.id.air_set_eco,
            R.id.air_set_max_front,
            R.id.air_set_ac_max,
            R.id.air_set_right_heat,
            R.id.air_set_left_heat,
            R.id.air_manual,
            R.id.air_set_ion,
            R.id.air_set_wind_mode_right,
            R.id.air_set_rear_switch,
//            R.id.air_set_rear,
            R.id.air_set_front_glass,
            R.id.air_set_auto_swing,
            R.id.air_set_left_chair_wind, R.id.air_set_right_chair_wind
    };


    int[][] Menu = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_power_n, R.string.main_power},
            {R.drawable.can_eq, R.string.main_careq},
//            {R.drawable.can_air, R.string.main_carAir},
//            { R.drawable.can_cd, R.string.main_carcd },
//            { R.drawable.can_screen, R.string.can_screen },
//            { R.drawable.can_usb, R.string.str_host_mode_usb },
    };


    public int[][] getMainMenuItemData() {
        return Menu;
    }

    public Decoder_OUDI_Toyota(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        air_obj_rear = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                air_obj_rear);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
                this);
        mRadarVedioView.SetRadarDisplay(0, true);

        mRadarOnClick = new ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            //
            @Override
            public void OnTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    return;
                }
                byte[] data = new byte[8];
                data[0] = (byte) 0x88;
                data[1] = 0x05;
                data[2] = Util.HiByte((char) event.getX());
                data[3] = Util.LoByte((char) event.getX());
                data[4] = Util.HiByte((char) event.getY());
                data[5] = Util.LoByte((char) event.getY());
                data[6] = 0x00;// 00释放 01按下
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    data[6] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    data[6] = 0x01;
                }
                sendCmdToCan(data, data.length);

            }
        });

        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanbusData_Raise_Toyota();
            mCanbusData.muteViewVisable=View.GONE;
            mCanbusData.rightAuxVisable=View.GONE;
        }
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();
    }

    @Override
    public void RequestData() {
        sendStringCmd("90023000");
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_Raise_Toyota();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;
    private byte[] airArr = null;
    private byte[] airArr2 = null;
    private int flag_rear = 0;
    private byte[] eqArr = null;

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
                ReadOilInfo(pData, size);
                break;
            case 0x22:
                ReadOilInfo(pData, size);
                break;
            case 0x23:
                ReadOilInfo(pData, size);
                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                break;
            case (byte) 0x25:
                ReadTPMSInfo(pData, size);
                break;
            case 0x26:
            case 0x50:
            case 0x52:
                ReadSettingInfo(pData, size);
                break;
            case 0x27:
                ReadOilInfo(pData, size);
                break;
            case 0x28:
                ReadAirInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[0]);
                break;
            case 0x1F:
                ReadPowerInfo(pData, size);
                break;
            case 0x1D:
            case 0x1E:
                ReadRadarInfo(pData, size);
                break;
            case 0x29:
                ReadAngleInfo(pData, size);
                break;
            case (byte) 0x30:
                ReadVersionInfo(pData, size);
                break;
            case (byte) 0x32:
                ReadEQCTRLInfo(pData, size);
                break;
            case (byte) 0x31:
//                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LEXUS_17NX200) {
//                    if (!Util.isForeground(mServiceContext, "CanActivity")) {
//                        Util.goToFragment(mServiceContext, Raise_ToyotaEQFragment.class.getName());
//                        flag_auto_eq = 1;
//                    }
//                    mHandler.removeMessages(RETURN_HOME);
//                    mHandler.sendEmptyMessageDelayed(RETURN_HOME, 3000);
//                }
                ReadEQValueInfo(pData, size);
                break;
            case 0x51:
                int temp = pData[2] & 0xff;
                if (temp == 0x81 || temp == 0x82 || temp == 0x85 || temp == 0x86) {
                    switch (pData[2] & 0xff) {
                        case 0x81:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
                            break;
                        case 0x82:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
                            break;
                        case 0x85:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_DOWN);
                            break;
                        case 0x86:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_UP);
                            break;
                    }
                    return false;
                } else {
                    if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                        return false;
                    }
                    ReadCarInfo(pData, size);
                    carinfoArr = pData;
                }
                break;
            case (byte) 0x58:
                if (!Util.checkDiff(pData, airArr2, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo2(pData, size);
                airArr2 = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[0]);
                break;
        }
        return false;
    }

    boolean release_click = true;
    int status = -1;
    public final int ORI_UP = 1;
    public final int ORI_DOWN = 2;
    public final int ORI_LEFT = 3;
    public final int ORI_RIGHT = 4;
	/*
    private void readPanalPosition(byte[] pData) {
        if (mInputController == null) {
            mInputController = new InputController();
            mInputController.setHaveTouchPad(true);
        }
        switch (pData[2]) {
            case 0x00:
                switch (status) {
                    case ORI_UP:
                        mInputController.sendTouchEventMove(0, -10);
                        break;
                    case ORI_DOWN:
                        mInputController.sendTouchEventMove(0, 10);
                        break;
                    case ORI_LEFT:
                        mInputController.sendTouchEventMove(-10, 0);
                        break;
                    case ORI_RIGHT:
                        mInputController.sendTouchEventMove(10, 0);
                        break;
                }
                break;
            case 0x01:
                status = ORI_UP;
                break;
            case 0x02:
                status = ORI_DOWN;
                break;
            case 0x03:
                status = ORI_LEFT;
                break;
            case 0x04:
                status = ORI_RIGHT;
                break;
            case 0x05:
                status = -1;
                mInputController.sendTouchEventDown();
                mInputController.sendTouchEventUp();
                break;
        }

    }

*/
    private void ReadSettingInfo(byte[] pData, int size) {
        if (pData[0] == 0x26) {
            item_Auto_Lock_By_Speed.setItemIndex(Util.getData(pData[3], 7));
            item_Auto_Lock_By_Shift_FromP.setItemIndex(Util
                    .getData(pData[3], 6));
            item_Auto_Unlock_By_Shift_ToP.setItemIndex(Util
                    .getData(pData[3], 5));
            item_Remote_2Press_Unlock.setItemIndex(Util.getData(pData[3], 4));
            item_DayTime_Running_light.setItemIndex(Util.getData(pData[2], 7));
            item_Lock_Unlock_Feedback_Tone.setItemIndex(Util.getData(pData[3],
                    0, 2));
            item_HeadLamps_On_Sensitivity.setItemIndex(Util.getData(pData[2],
                    4, 6));
            item_HeadLamps_Auto_Off_Timer.setItemIndex(Util.getData(pData[2],
                    0, 1));
            item_Inside_Light_Off_Time.setItemIndex(Util
                    .getData(pData[2], 2, 3));
            item_Key_2Press_Unlock.setItemIndex(Util.getData(pData[4], 7));
            item_Driver_Side_Door_Open_Unlock.setItemIndex(Util.getData(
                    pData[4], 6));
            item_Smart_Door_Unlock.setItemIndex(Util.getData(pData[4], 5));
            item_SmartLock_OneKeyStart.setItemIndex(Util.getData(pData[4], 4));
            item_Lock_Unlock_Light_Feedback.setItemIndex(Util.getData(pData[4],
                    3));
            item_AirWithAutoKey.setItemIndex(Util.getData(pData[5], 7));
            item_RecycleWithAutoKey.setItemIndex(Util.getData(pData[5], 6));
            item_AutoRelockTimer.setItemIndex(Util.getData(pData[5], 0, 1));
            item_CameraSetting.setItemIndex(Util.getData(pData[5], 2, 3));
            item_ElectricityDoor.setItemIndex(Util.getData(pData[4], 0, 2));
        }
        if (pData[0] == 0x50) {
            item_Convenient_Service.setItemIndex(Util.getData(pData[2], 2, 3));
            item_Exterior_Light_Off_Time.setItemIndex(Util.getData(pData[2], 0,
                    1));
            if (pData[3] <= 0x15) {
                item_CarLanguage.setItemIndex(pData[3]);
            }
        }
        if (pData[0] == 0x52) {
            item_ScreenOilUnit.setItemIndex(Util.getData(pData[3], 7));
            item_RadarFrontDistance.setItemIndex(Util.getData(pData[2], 7));
//            item_0x8330.setItemType(Util.getData(pData[2], 4, 6));
            item_ScreenColor.setItemIndex(Util.getData(pData[4], 0, 2));

        }

        // TODO Auto-generated method stub

        initSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[0]);
    }

    private void ReadEQValueInfo(byte[] pData, int size) {
        if (mCanbusData.m_bFad != (byte) Util.getData(pData[2], 4, 7)) {
            mCanbusData.m_bFad = (byte) Util.getData(pData[2], 4, 7);
        }

        if (mCanbusData.m_bBal != (byte) Util.getData(pData[2], 0, 3)) {
            mCanbusData.m_bBal = (byte) Util.getData(pData[2], 0, 3);
        }

        if (mCanbusData.m_bBass != (byte) Util.getData(pData[3], 4, 7)) {
            mCanbusData.m_bBass = (byte) Util.getData(pData[3], 4, 7);
        }

        if (mCanbusData.m_bTre != (byte) Util.getData(pData[3], 0, 3)) {
            mCanbusData.m_bTre = (byte) Util.getData(pData[3], 0, 3);
        }

        if (mCanbusData.m_bMid != (byte) Util.getData(pData[4], 4, 7)) {
            mCanbusData.m_bMid = (byte) Util.getData(pData[4], 4, 7);
        }

        if (mCanbusData.m_bAsl != (byte) Util.getData(pData[4], 0, 3)) {
            mCanbusData.m_bAsl = (byte) Util.getData(pData[4], 0, 3);
        }

        if (mCanbusData.m_bCurrVol != pData[5]) {
            mCanbusData.m_bCurrVol = pData[5];
        }

        if (mCanbusData.m_bSoundSwitch != (byte) Util.getData(pData[6], 0, 0)) {
            mCanbusData.m_bSoundSwitch = (byte) Util.getData(pData[6], 0, 0);
        }

        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[0]);
    }

    /**
     * @param pData
     * @param size
     */
    private void Read360Info(byte[] pData, int size) {
    }

    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    // 车门数据有变化才刷新
    int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {
        mCanbusData.m_bIG = (byte) Util.getData(pData[3], 1, 1);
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
            if (old_door_data != Util.getData(pData[2], 2, 7))
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = Util.getData(pData[2], 2, 7);
    }

    private void ReadTPMSInfo(byte[] pData, int size) {
        mCanbusData.m_unit_ppa = (byte) Util.getData(pData[2], 0, 1);
        mCanbusData.m_display_mode = (byte) Util.getData(pData[2], 2, 2);
        mCanbusData.m_sp_show = (byte) Util.getData(pData[2], 5, 5);
        mCanbusData.m_warn_flag = (byte) Util.getData(pData[2], 6, 6);
        mCanbusData.m_tpms_have = (byte) Util.getData(pData[2], 7, 7);

        mCanbusData.m_fl_ppa = (int) (Util.get1byteToShort(pData[3]));
        mCanbusData.m_fr_ppa = (int) (Util.get1byteToShort(pData[4]));
        mCanbusData.m_rl_ppa = (int) (Util.get1byteToShort(pData[5]));
        mCanbusData.m_rr_ppa = (int) (Util.get1byteToShort(pData[6]));
        mCanbusData.m_sp_ppa = (int) (Util.get1byteToShort(pData[7]));

        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, 0);
    }

    private void ReadCarInfo(byte[] pData, int size) {
        // 方控
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private void ReadOilInfo(byte[] pData, int size) {
        int i = 0;
        double dIndex;
        switch (pData[0]) {
            case 0x21: {
                dIndex = (Util.get1byteToShort(pData[2]) * 256 + Util
                        .get1byteToShort(pData[3])) * 0.1;
                if (mCanbusData.m_fAveSpeed != dIndex) {
                    i++;
                    mCanbusData.m_fAveSpeed = dIndex;
                }
                dIndex = Util.get1byteToShort(pData[4]) * 256
                        + Util.get1byteToShort(pData[5]);
                if (mCanbusData.m_fElapsedTime != dIndex) {
                    i++;
                    mCanbusData.m_fElapsedTime = dIndex;
                }
                dIndex = Util.get1byteToShort(pData[6]) * 256
                        + Util.get1byteToShort(pData[7]);
                if (mCanbusData.m_fCruisingRange != dIndex) {
                    i++;
                    mCanbusData.m_fCruisingRange = dIndex;
                }
                dIndex = pData[8];
                if (mCanbusData.m_unitType != dIndex) {
                    i++;
                    mCanbusData.m_unitType = (byte) dIndex;
                }
            }
            break;
            case 0x22: {
                dIndex = pData[2];
                if (mCanbusData.m_n15Unit != dIndex) {
                    i++;
                    mCanbusData.m_n15Unit = (byte) dIndex;
                }

                dIndex = (Util.get1byteToShort(pData[3]) * 256 + Util
                        .get1byteToShort(pData[4])) * 0.1;
                if (mCanbusData.m_CurrentCousum != dIndex) {
                    i++;
                    mCanbusData.m_CurrentCousum = dIndex;
                }
            }
            break;
            case 0x23: {
                dIndex = pData[2];
                if (mCanbusData.m_unit != dIndex) {
                    i++;
                    mCanbusData.m_unit = (byte) dIndex;
                    item_ScreenOilUnit.setItemIndex(pData[2]);
                    mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                    NotifyUI(mCanbusData, pData[0]);
                }
                if (mCanbusData.m_fCurOil != GetTheOil2(
                        Util.get1byteToShort(pData[3]),
                        Util.get1byteToShort(pData[4]), (byte) 5)) {
                    i++;
                    mCanbusData.m_fCurOil = GetTheOil2(
                            Util.get1byteToShort(pData[3]),
                            Util.get1byteToShort(pData[4]), (byte) 5);
                }

                if (mCanbusData.m_fTrip1Oil != GetTheOil2(
                        Util.get1byteToShort(pData[5]),
                        Util.get1byteToShort(pData[6]), (byte) 0)) {
                    i++;
                    mCanbusData.m_fTrip1Oil = GetTheOil2(
                            Util.get1byteToShort(pData[5]),
                            Util.get1byteToShort(pData[6]), (byte) 0);
                }

                if (mCanbusData.m_fTrip2Oil != GetTheOil2(
                        Util.get1byteToShort(pData[7]),
                        Util.get1byteToShort(pData[8]), (byte) 1)) {
                    i++;
                    mCanbusData.m_fTrip2Oil = GetTheOil2(
                            Util.get1byteToShort(pData[7]),
                            Util.get1byteToShort(pData[8]), (byte) 1);
                }
                if (mCanbusData.m_fTrip3Oil != GetTheOil2(
                        Util.get1byteToShort(pData[9]),
                        Util.get1byteToShort(pData[10]), (byte) 2)) {
                    i++;
                    mCanbusData.m_fTrip3Oil = GetTheOil2(
                            Util.get1byteToShort(pData[9]),
                            Util.get1byteToShort(pData[10]), (byte) 2);
                }

                if (mCanbusData.m_fTrip4Oil != GetTheOil2(
                        Util.get1byteToShort(pData[11]),
                        Util.get1byteToShort(pData[12]), (byte) 3)) {
                    i++;
                    mCanbusData.m_fTrip4Oil = GetTheOil2(
                            Util.get1byteToShort(pData[11]),
                            Util.get1byteToShort(pData[12]), (byte) 3);
                }

                if (mCanbusData.m_fTrip5Oil != GetTheOil2(
                        Util.get1byteToShort(pData[13]),
                        Util.get1byteToShort(pData[14]), (byte) 4)) {
                    i++;
                    mCanbusData.m_fTrip5Oil = GetTheOil2(
                            Util.get1byteToShort(pData[13]),
                            Util.get1byteToShort(pData[14]), (byte) 4);
                }
            }
            break;
            case 0x27: {
                dIndex = pData[2];
                if (mCanbusData.m_n15Unit != dIndex) {
                    i++;
                    mCanbusData.m_n15Unit = (byte) dIndex;
                }

                if (mCanbusData.m_fOilMinute15 != GetTheOil(
                        Util.get1byteToShort(pData[3]),
                        Util.get1byteToShort(pData[4]))) {
                    i++;
                    mCanbusData.m_fOilMinute15 = GetTheOil(
                            Util.get1byteToShort(pData[3]),
                            Util.get1byteToShort(pData[4]));
                }
                if (mCanbusData.m_fOilMinute14 != GetTheOil(
                        Util.get1byteToShort(pData[5]),
                        Util.get1byteToShort(pData[6]))) {
                    i++;
                    mCanbusData.m_fOilMinute14 = GetTheOil(
                            Util.get1byteToShort(pData[5]),
                            Util.get1byteToShort(pData[6]));
                }

                if (mCanbusData.m_fOilMinute13 != GetTheOil(
                        Util.get1byteToShort(pData[7]),
                        Util.get1byteToShort(pData[8]))) {
                    i++;
                    mCanbusData.m_fOilMinute13 = GetTheOil(
                            Util.get1byteToShort(pData[7]),
                            Util.get1byteToShort(pData[8]));
                }

                if (mCanbusData.m_fOilMinute12 != GetTheOil(
                        Util.get1byteToShort(pData[9]),
                        Util.get1byteToShort(pData[10]))) {
                    i++;
                    mCanbusData.m_fOilMinute12 = GetTheOil(
                            Util.get1byteToShort(pData[9]),
                            Util.get1byteToShort(pData[10]));
                }
                if (mCanbusData.m_fOilMinute11 != GetTheOil(
                        Util.get1byteToShort(pData[11]),
                        Util.get1byteToShort(pData[12]))) {
                    i++;
                    mCanbusData.m_fOilMinute11 = GetTheOil(
                            Util.get1byteToShort(pData[11]),
                            Util.get1byteToShort(pData[12]));
                }
                if (mCanbusData.m_fOilMinute10 != GetTheOil(
                        Util.get1byteToShort(pData[13]),
                        Util.get1byteToShort(pData[14]))) {
                    i++;
                    mCanbusData.m_fOilMinute10 = GetTheOil(
                            Util.get1byteToShort(pData[13]),
                            Util.get1byteToShort(pData[14]));
                }
                if (mCanbusData.m_fOilMinute9 != GetTheOil(
                        Util.get1byteToShort(pData[15]),
                        Util.get1byteToShort(pData[16]))) {
                    i++;
                    mCanbusData.m_fOilMinute9 = GetTheOil(
                            Util.get1byteToShort(pData[15]),
                            Util.get1byteToShort(pData[16]));
                }
                if (mCanbusData.m_fOilMinute8 != GetTheOil(
                        Util.get1byteToShort(pData[17]),
                        Util.get1byteToShort(pData[18]))) {
                    i++;
                    mCanbusData.m_fOilMinute8 = GetTheOil(
                            Util.get1byteToShort(pData[17]),
                            Util.get1byteToShort(pData[18]));
                }
                if (mCanbusData.m_fOilMinute7 != GetTheOil(
                        Util.get1byteToShort(pData[19]),
                        Util.get1byteToShort(pData[20]))) {
                    i++;
                    mCanbusData.m_fOilMinute7 = GetTheOil(
                            Util.get1byteToShort(pData[19]),
                            Util.get1byteToShort(pData[20]));
                }
                if (mCanbusData.m_fOilMinute6 != GetTheOil(
                        Util.get1byteToShort(pData[21]),
                        Util.get1byteToShort(pData[22]))) {
                    i++;
                    mCanbusData.m_fOilMinute6 = GetTheOil(
                            Util.get1byteToShort(pData[21]),
                            Util.get1byteToShort(pData[22]));
                }
                if (mCanbusData.m_fOilMinute5 != GetTheOil(
                        Util.get1byteToShort(pData[23]),
                        Util.get1byteToShort(pData[24]))) {
                    i++;
                    mCanbusData.m_fOilMinute5 = GetTheOil(
                            Util.get1byteToShort(pData[23]),
                            Util.get1byteToShort(pData[24]));
                }
                if (mCanbusData.m_fOilMinute4 != GetTheOil(
                        Util.get1byteToShort(pData[25]),
                        Util.get1byteToShort(pData[26]))) {
                    i++;
                    mCanbusData.m_fOilMinute4 = GetTheOil(
                            Util.get1byteToShort(pData[25]),
                            Util.get1byteToShort(pData[26]));
                }

                if (mCanbusData.m_fOilMinute3 != GetTheOil(
                        Util.get1byteToShort(pData[27]),
                        Util.get1byteToShort(pData[28]))) {
                    i++;
                    mCanbusData.m_fOilMinute3 = GetTheOil(
                            Util.get1byteToShort(pData[27]),
                            Util.get1byteToShort(pData[28]));
                }

                if (mCanbusData.m_fOilMinute2 != GetTheOil(
                        Util.get1byteToShort(pData[29]),
                        Util.get1byteToShort(pData[30]))) {
                    i++;
                    mCanbusData.m_fOilMinute2 = GetTheOil(
                            Util.get1byteToShort(pData[29]),
                            Util.get1byteToShort(pData[30]));
                }

                if (mCanbusData.m_fOilMinute1 != GetTheOil(
                        Util.get1byteToShort(pData[31]),
                        Util.get1byteToShort(pData[32]))) {
                    i++;
                    mCanbusData.m_fOilMinute1 = GetTheOil(
                            Util.get1byteToShort(pData[31]),
                            Util.get1byteToShort(pData[32]));
                }
            }
            break;
        }
        if (i > 0) {
            mCanbusData.setRefreshType(CanBaseData.CanOilType);
            NotifyUI(mCanbusData, pData[0]);
        }
    }

    public float GetTheOil2(short data, short data2, short oilindex) {
        mCanbusData.isHave[oilindex] = 1;
        if (data2 == 0xff && data == 0xff) {
            mCanbusData.isHave[oilindex] = 0;
            return 0;
        }
        return (data * 256 + data2) * 0.1f;
    }

    public float GetTheOil(short data, short data2) {
        if (data2 == 0xff && data == 0xff) {
            return 0xffff * 0.1f;
        }
        return (data * 256 + data2) * 0.1f;
    }

    private void ReadPowerInfo(byte[] pData, int size) {
        if (Util.getData(pData[2], 7) == 0x01) {// 是否为油电混合
            Menu[3][0] = R.drawable.can_power_n;
        } else {
            Menu[3][0] = 0;
        }
        mCanbusData.mBattery = Util.getData(pData[2], 0, 3);
        mCanbusData.mMotorToBattery = Util.getData(pData[3], 0);
        mCanbusData.mMotorToWheel = Util.getData(pData[3], 1);
        mCanbusData.mEngineToMotor = Util.getData(pData[3], 2);
        mCanbusData.mEngineToWheel = Util.getData(pData[3], 3);
        mCanbusData.mBatteryToMotor = Util.getData(pData[3], 4);
        mCanbusData.mWheelToMotor = Util.getData(pData[3], 5);
        NotifyUI(mCanbusData, pData[0]);
    }

    private void ReadRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (pData[0] == 0x1E) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 5);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 5);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 5);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5], 5);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 5);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 5);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 5);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5], 5);
            if (Util.getData(pData[6], 0, 2) >= 1
                    && Util.getData(pData[6], 0, 2) <= 5) {
                item_RadarVolume.setItemIndex(Util.getData(pData[6], 0, 2) - 1);
            }
            item_RadarDisplay.setItemIndex(Util.getData(pData[6], 7, 7));
            item_RadarDistance.setItemIndex(Util.getData(pData[6], 6, 6));
            initSetting();
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, pData[0]);
        }
        if (pData[0] == 0x1D) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 5);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 5);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 5);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 5);
            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 5);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 5);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 5);
            mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 5);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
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
                    level_temp = 7;
                } else if (radarData == 2) {
                    level_temp = 5;
                } else if (radarData == 3) {
                    level_temp = 3;
                } else if (radarData == 4) {
                    level_temp = 1;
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
                    level_temp = 1;
                } else if (radarData == 0) {
                    level_temp = 8;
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
                if (radarData == 1) {
                    level_temp = 7;
                } else if (radarData >= 2 && radarData <= 6) {
                    level_temp = 6;
                } else if (radarData >= 7 && radarData <= 11) {
                    level_temp = 5;
                } else if (radarData >= 12 && radarData <= 16) {
                    level_temp = 4;
                } else if (radarData >= 17 && radarData <= 21) {
                    level_temp = 3;
                } else if (radarData >= 22 && radarData <= 26) {
                    level_temp = 2;
                } else if (radarData >= 27 && radarData <= 31) {
                    level_temp = 1;
                }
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
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        Log.i(TAG, "version " + isoString);
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[0]);
    }

    /**
     * @param pData
     * @param size
     */
    float old_outdoor_data = 0;
    int temp_unit = 0;
    float step = 0.5f;

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7, 7));
        // air_obj.ACMax(Util.getData(pData[2],5,5));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        // air_obj.Sync(Util.getData(pData[2], 4, 4));

        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }

        if (Util.getData(pData[6], 5, 5) == 1) {
            air_obj.cycleMode(3);
        }

        air_obj.BigAuto(Util.getData(pData[2], 4, 4));
        air_obj.autoMode(Util.getData(pData[2], 4, 4));
        air_obj.SmallAuto(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.maxFront(Util.getData(pData[2], 1, 1));
        air_obj.rearDisFog(Util.getData(pData[6], 6, 6));
        air_obj.frontDisFog(Util.getData(pData[6], 7, 7));
        air_obj.setEcon(Util.getData(pData[6], 4, 4));
        air_obj.rear(Util.getData(pData[6], 3));


        // air_obj.setHeatSteer(Util.getData(pData[6], 3, 3));
        if (1 == Util.getData(pData[6], 3, 3)) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }
        air_obj.setManual(Util.getData(pData[6], 1, 1));
        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));

        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));
        temp_unit = Util.getData(pData[6], 0, 0); // 0 摄氏度 1 华氏度
        step = 0.5f;

        if (temp_unit == 0) {
            if ((pData[4] & 0xFF) == 0x00) {
                air_obj.setLeftTemp("LOW");
            } else if ((pData[4] & 0xFF) == 0x1F) {
                air_obj.setLeftTemp("HI");
            } else {
                float leftTemp = 0;
                if (Util.get1byteToShort(pData[4]) == 0x20
                        || Util.get1byteToShort(pData[4]) == 0x21
                        || Util.get1byteToShort(pData[4]) == 0x22
                        || Util.get1byteToShort(pData[4]) == 0x23) {
                    leftTemp = Util.get1byteToShort(pData[4]) * step;
                } else if (Util.get1byteToShort(pData[4]) == 0x24) {
                    leftTemp = 15.0f;
                } else if (Util.get1byteToShort(pData[4]) == 0x25) {
                    leftTemp = 15.5f;
                } else if (Util.get1byteToShort(pData[4]) >= 0x01 && Util.get1byteToShort(pData[4]) <= 0x1D) {
                    leftTemp = (float) (17.5 + Util.get1byteToShort(pData[4])
                            * step);
                }
                air_obj.setLeftTemp("" + leftTemp + "℃");
            }
        } else {
            if ((pData[4] & 0xFF) == 0x00) {
                air_obj.setLeftTemp("LOW");
            } else if ((pData[4] & 0xFF) == 0xFF) {
                air_obj.setLeftTemp("HI");
            } else {
                float temp = Util.get1byteToShort(pData[4]);
                air_obj.setLeftTemp("" + temp + "℉");
            }
        }

        if (temp_unit == 0) {
            if ((pData[5] & 0xFF) == 0x00) {
                air_obj.setRightTemp("LOW");
            } else if ((pData[5] & 0xFF) == 0x1F) {
                air_obj.setRightTemp("HI");
            } else {
                float temp = 0;
                if (Util.get1byteToShort(pData[5]) == 0x20
                        || Util.get1byteToShort(pData[5]) == 0x21
                        || Util.get1byteToShort(pData[5]) == 0x22
                        || Util.get1byteToShort(pData[5]) == 0x23) {
                    temp = Util.get1byteToShort(pData[5]) * step;
                } else if (Util.get1byteToShort(pData[5]) == 0x24) {
                    temp = 15.0f;
                } else if (Util.get1byteToShort(pData[5]) == 0x25) {
                    temp = 15.5f;
                } else if (Util.get1byteToShort(pData[5]) >= 0x01 && Util.get1byteToShort(pData[5]) <= 0x1D) {
                    temp = (float) (17.5 + Util.get1byteToShort(pData[5])
                            * step);
                }
                air_obj.setRightTemp("" + temp + "℃");
            }
        } else {
            if ((pData[5] & 0xFF) == 0x00) {
                air_obj.setRightTemp("LOW");
            } else if ((pData[5] & 0xFF) == 0xFF) {
                air_obj.setRightTemp("HI");
            } else {
                float temp = Util.get1byteToShort(pData[5]);
                air_obj.setRightTemp("" + temp + "℉");
            }
        }

        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                && CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    boolean leftChairHeatSubFlag = false;
    boolean rightChairHeatSubFlag = false;

    private void ReadAirInfo2(byte[] pData, int size) {

        air_obj.leftChairHeat(Util.getData(pData[2], 4, 7));
        air_obj.rightChairHeat(Util.getData(pData[2], 0, 3));
        air_obj.setWindModeRight(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.leftChairWind(Util.getData(pData[4], 4, 7));
        air_obj.rightChairWind(Util.getData(pData[4], 0, 3));

        if (air_obj.getLeftChairHeat() == 4) {
            leftChairHeatSubFlag = true;
        } else if (air_obj.getLeftChairHeat() == 0) {
            leftChairHeatSubFlag = false;
        }

        if (air_obj.getRightChairHeat() == 4) {
            rightChairHeatSubFlag = true;
        } else if (air_obj.getRightChairHeat() == 0) {
            rightChairHeatSubFlag = false;
        }

        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                && CanApp.air_show) {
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
                return MyContants.WM_NULL;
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

    private void ReadAirInfo_Rear(byte[] pData, int size) {
        try {
            air_obj_rear.airPower(Util.getData(pData[9], 7));
            air_obj_rear.autoMode(Util.getData(pData[9], 4));
            air_obj_rear.windMode(dealWindMode(Util.getData(pData[9], 5, 6)));
            air_obj_rear.windLevelMax(7);
            air_obj_rear.windLevel(Util.getData(pData[9], 0, 3));
            temp_unit = Util.getData(pData[6], 0, 0); // 0 摄氏度 1 华氏度
            step = 0.5f;

            if (temp_unit == 0) {
                if ((pData[8] & 0xFF) == 0x00) {
                    air_obj_rear.setLeftTemp("LOW");
                } else if ((pData[8] & 0xFF) == 0x1F) {
                    air_obj_rear.setLeftTemp("HI");
                } else {
                    float leftTemp = 0;
                    if (Util.get1byteToShort(pData[8]) >= 0x20) {
                        leftTemp = (float) (Util.get1byteToShort(pData[8]) * step - 1.5);
                    } else {
                        leftTemp = (float) (17.5 + Util.get1byteToShort(pData[8])
                                * step);
                    }
                    air_obj_rear.setLeftTemp("" + leftTemp + "℃");
                }
            } else {
                if ((pData[8] & 0xFF) == 0x00) {
                    air_obj_rear.setLeftTemp("LOW");
                } else if ((pData[8] & 0xFF) == 0xFF) {
                    air_obj_rear.setLeftTemp("HI");
                } else {
                    if (Util.get1byteToShort(pData[8]) >= 0x21) {
                        float temp = Util.get1byteToShort(pData[8]) + 26;
                        air_obj_rear.setLeftTemp("" + temp + "℉");
                    } else {
                        float temp = Util.get1byteToShort(pData[8]) + 64;
                        air_obj_rear.setLeftTemp("" + temp + "℉");
                    }
                }
            }

            if (temp_unit == 0) {
                if ((pData[10] & 0xFF) == 0x00) {
                    air_obj_rear.setRightTemp("LOW");
                } else if ((pData[10] & 0xFF) == 0x1F) {
                    air_obj_rear.setRightTemp("HI");
                } else {
                    float temp = 0;
                    if (Util.get1byteToShort(pData[10]) >= 0x20) {
                        temp = (float) (Util.get1byteToShort(pData[10]) * step - 1.5);
                    } else {
                        temp = (float) (17.5 + Util.get1byteToShort(pData[10])
                                * step);
                    }
                    air_obj_rear.setRightTemp("" + temp + "℃");
                }
            } else {
                if ((pData[10] & 0xFF) == 0x00) {
                    air_obj_rear.setRightTemp("LOW");
                } else if ((pData[10] & 0xFF) == 0xFF) {
                    air_obj_rear.setRightTemp("HI");
                } else {
                    if (Util.get1byteToShort(pData[10]) >= 0x21) {
                        float temp = Util.get1byteToShort(pData[10]) + 26;
                        air_obj_rear.setRightTemp("" + temp + "℉");
                    } else {
                        float temp = Util.get1byteToShort(pData[10]) + 64;
                        air_obj_rear.setRightTemp("" + temp + "℉");
                    }
                }
            }

            if (((air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() > 0) && CanApp.air_show)) {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
                mAirView_rear.Refresh();
            } else {
                if (mAirView_rear.getShow()) {
                    mAirView_rear.HideMsg();
                }
            }
        } catch (Exception e) {
            Log.i(TAG, "e xx " + e.getMessage());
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
            case 0x81:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
            case 0x82:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:
            case 0x84:
            case 0x86:
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
            case 0x83:
            case 0x85:
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
            case 0x88:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x87: // power 短按是静音 长按是power。
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }

    }

    /**
     * 按下的方控和释放的方控类型 不一致 则return。 1:为 方控。 2:为 面板。
     */
    private int press_type = -1;
    private int release_type = -1;

    @Override
    public void handleSWCRelease(int keycode) {

        if (mCurrentSWCKeyCode == 0 || this.press_type != release_type) {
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
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mbSWCLongPress = true;
        switch (mCurrentSWCKeyCode) {
            case OpandoraKeyIndex.KEY_VOL_ADD://
                PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD,
                        CallbackConstant.KeyStatus.KeyLongPress);
                break;
            case OpandoraKeyIndex.KEY_VOL_DEC://
                PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC,
                        CallbackConstant.KeyStatus.KeyLongPress);
                break;
            case OpandoraKeyIndex.KEY_SEEK_DOWN://
                PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
                        CallbackConstant.KeyStatus.KeyLongPress);
                break;
            case OpandoraKeyIndex.KEY_SEEK_UP://
                PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,
                        CallbackConstant.KeyStatus.KeyLongPress);
                break;
            case OpandoraKeyIndex.KEY_MODE://
                PerformSWCKey(OpandoraKeyIndex.KEY_MUTE,
                        CallbackConstant.KeyStatus.KeyLongPress);
                break;
            case OpandoraKeyIndex.KEY_POWER://
                PerformSWCKey(OpandoraKeyIndex.KEY_POWER,
                        CallbackConstant.KeyStatus.KeyLongPress);
                break;
            case OpandoraKeyIndex.KEY_CALL_ON:// 长按为挂电话
                PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
                break;
            default:
                break;
        }
    }


    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources()
                .getString(str_id);
    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     *
     * @param pData
     */
    private void ReadAngleInfo(byte[] pData, int size) {
        char eps = 0;
        int direction;
        int data;
        data = Util.get2byteToInt(pData[3], pData[2]);
        if (pData[3] > 5) {
            direction = -1;// right
            data = 0xFFF - Util.get2byteToInt(pData[3], pData[2]);
        } else {
            direction = 1; // left
        }
        if (data >= 380) {
            data = 380;
        }
        eps = (char) (data / 7);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, eps);
    }


    private void ReadEQCTRLInfo(byte[] pData, int size) {
        mCanbusData.m_bRearPANode = (byte) Util.getData(pData[2], 1);
        mCanbusData.m_bHaveAVM = (byte) Util.getData(pData[2], 2);// 有无全景
        mCanbusData.m_bInAVM = (byte) Util.getData(pData[2], 3);// 是否切入全景
        mCanbusData.m_bMute = (byte) Util.getData(pData[2], 7);
        mCanbusData.m_bPAPower = (byte) Util.getData(pData[2], 6);

        mCanbusData.m_bPAPower = (byte) Util.getData(pData[2], 6);

//        if (mCanbusData.m_bMute != (byte) Util.getData(pData[2], 7, 7)) {
//            mCanbusData.m_bMute = (byte) Util.getData(pData[2], 7, 7);
//            mCanbusData.setRefreshType(CanBaseData.CanEQType);
//            NotifyUI(mCanbusData, pData[0]);
//        }

        if (mCanbusData.m_bHaveAVM == 0x01) {// 有全景不显示雷达
            if (mRadarVedioView != null)
                mRadarVedioView.SetRadarDisplay(2, true);
        } else {
            if (mRadarVedioView != null)
                mRadarVedioView.SetRadarDisplay(0, true);
        }

    }
    public IAir getAirBean() {
        if (air_obj == null) {
            air_obj = new AIR();
        }
        return air_obj;
    }

    public IAir getAirBean_rear() {
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

    public CanAirWindowDisp getAirWindow() {
        if (mAirView == null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        }
        return mAirView;
    }

    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }


    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                             int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                             String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub

        byte[] tem = null;
        int temp = 0;
        int i = 0;
        byte[] ID3_candata = new byte[0X23];
        ID3_candata[0] = (byte) 0x99;
        ID3_candata[1] = 0x21;
        ID3_candata[2] = 0x04;
        try {
            tem = new byte[mTitle.getBytes("UTF-16LE").length];
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        try {
            tem = mTitle.getBytes("UTF-16LE");
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        if (tem.length > 0x20)
            temp = 0x20;
        else
            temp = tem.length;
        for (i = 0; i < temp; i++)
            ID3_candata[i + 3] = tem[i];
        for (; (i + 3) < 0x23; i++)
            ID3_candata[i + 3] = (byte) 0x0;
        sendCmdToCan(ID3_candata, ID3_candata.length);
    }

    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type);
        byte[] bt_candata = new byte[0X23];
        bt_candata[0] = (byte) 0x99;
        bt_candata[1] = 0x21;
        bt_candata[2] = (byte) 0x85;
        sendCmdToCan(bt_candata, bt_candata.length);

        switch (type) {
            case 0x01:// mic status
            case 0x02:// audio status

            case 0x04:// Call status
                sendCallStatus();
                break;
            case 0x03:// connect status
                if (BTinfo.state == BTinfo2.BT_CONNECT_CONNECTED) {
                    byte[] ID3_candata = new byte[0X1C];
                    ID3_candata[0] = (byte) 0x9B;
                    ID3_candata[1] = 0x19;
                    ID3_candata[2] = 0x06;
                    sendCmdToCan(ID3_candata, ID3_candata.length);
                }

                if (BTinfo.state == BTinfo2.BT_CONNECT_DISCONNECT) {
                    byte[] ID3_candata = new byte[0X1C];
                    ID3_candata[0] = (byte) 0x9B;
                    ID3_candata[1] = 0x19;
                    ID3_candata[2] = 0x05;
                    sendCmdToCan(ID3_candata, ID3_candata.length);
                }
                break;
            case 0x06: // number and name
                if (BTinfo.mBTCALLUser == null) {
                    BTinfo.mBTCALLUser = "";
                }
                byte[] tem = null;
                int i = 0;
                byte[] ID3_candata = new byte[0X22];
                ID3_candata[0] = (byte) 0x9A;
                ID3_candata[1] = 0x20;
                try {
                    Log.i(TAG, "lhr bt user " + BTinfo.mBTCALLUser);

                    if (BTinfo.mBTCALLUser.length() > 16) {
                        BTinfo.mBTCALLUser = BTinfo.mBTCALLUser.substring(0, 13)
                                + "...";
                    }
                    tem = new byte[BTinfo.mBTCALLUser.getBytes("UTF-16LE").length];
                } catch (UnsupportedEncodingException e1) {
                    // // TODO Auto-generated catch block
                    e1.printStackTrace();
                }
                try {
                    tem = BTinfo.mBTCALLUser.getBytes("UTF-16LE");
                } catch (UnsupportedEncodingException e1) {
                    // // TODO Auto-generated catch block
                    e1.printStackTrace();
                }

                for (i = 0; i < tem.length; i++)
                    ID3_candata[i + 2] = tem[i];
                for (; (i + 2) < 0x22; i++)
                    ID3_candata[i + 2] = (byte) 0x0;
                sendCmdToCan(ID3_candata, ID3_candata.length);
                break;
            default:
                break;
        }
    }

    public void sendCallStatus() {
        if (BTinfo.mBTCALLNumber == null) {
            BTinfo.mBTCALLNumber = "";
        }
        byte[] tem = null;
        int i = 0;
        byte[] ID3_candata = new byte[0X1C];
        ID3_candata[0] = (byte) 0x9B;
        ID3_candata[1] = 0x19;

        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
                || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
            if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
                ID3_candata[2] = 0x02;
            } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                ID3_candata[2] = 0x01;// CALL_STATE_RINGING
            } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                ID3_candata[2] = 0x03;
            }
            try {
                Log.i(TAG, "lhr bt num " + BTinfo.mBTCALLNumber);
                tem = new byte[BTinfo.mBTCALLNumber.getBytes("UTF-16LE").length];
            } catch (UnsupportedEncodingException e1) {
                // // TODO Auto-generated catch block
                e1.printStackTrace();
            }
            try {
                tem = BTinfo.mBTCALLNumber.getBytes("UTF-16LE");
            } catch (UnsupportedEncodingException e1) {
                // // TODO Auto-generated catch block
                e1.printStackTrace();
            }

            for (i = 0; i < tem.length; i++) {
                if (i == ID3_candata.length - 4) {
                    break;
                }
                ID3_candata[i + 3] = tem[i];
            }
            for (; (i + 3) < 0x1C; i++) {
                ID3_candata[i + 3] = (byte) 0x0;
            }
        }
        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
                || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
            sendCmdToCan(ID3_candata, ID3_candata.length);
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
            ID3_candata = new byte[0X1C];
            ID3_candata[0] = (byte) 0x9B;
            ID3_candata[1] = 0x19;
            ID3_candata[2] = 0x04;

            sendCmdToCan(ID3_candata, ID3_candata.length);
        }
    }

    /**
     * @param srcCmd 所有数据
     * @param cmd    真实数据字符串
     * @param offset
     */
    public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd,
                                                 int offset, String charSet) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
            try {
                tem = new byte[cmd.getBytes(charSet).length];
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes(charSet);
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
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

    public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {

        byte[] tem = null;
        int temp = 0;
        int i = 0;

        try {
            tem = new byte[cmd.getBytes("ISO-8859-1").length];
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        try {
            tem = cmd.getBytes("ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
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
    }

    /**
     * @param srcCmd 所有数据
     * @param cmd    真实数据字符串
     * @param offset
     */
    public void sendSrcCmdUTF8(byte[] srcCmd, String cmd, int offset) {

        byte[] tem = null;
        int temp = 0;
        int i = 0;

        try {
            tem = new byte[cmd.getBytes("UTF-8").length];
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        try {
            tem = cmd.getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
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
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);
        byte[] pData = new byte[16];
        switch (curMode) {
            case AppMode.TUNER:
                RadioInfo();
                if (AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN == CanApp.getCanBusType()) {
                    sendStringCmd("85022005");
                }
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                if (AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN == CanApp.getCanBusType()) {
                    sendStringCmd("85022005");
                }
                break;
            case AppMode.AUX:
                byte[] ID3_candata = new byte[0X03];
                ID3_candata[0] = (byte) 0x99;
                ID3_candata[1] = 0x21;
                ID3_candata[2] = 0x07;
                sendCmdToCan(ID3_candata, ID3_candata.length);
                break;
            case AppMode.NAVI:
                byte[] navi_candata = new byte[0X03];
                navi_candata[0] = (byte) 0x99;
                navi_candata[1] = 0x21;
                navi_candata[2] = 0x08;
                sendCmdToCan(navi_candata, navi_candata.length);

                if (AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN == CanApp.getCanBusType()) {
                    sendStringCmd("85022005");
                }

                break;
            case AppMode.BTA2DP:
                byte[] bt_candata = new byte[0X23];
                bt_candata[0] = (byte) 0x99;
                bt_candata[1] = 0x21;
                bt_candata[2] = (byte) 0x85;
                sendCmdToCan(bt_candata, bt_candata.length);

                if (AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN == CanApp.getCanBusType()) {
                    sendStringCmd("85022005");
                }
                break;
        }
    }

    @Override
    public boolean RadioInfo() {
        String freq = Integer.toString(RadioInfoData.RadioInfo_Freq);

        byte[] tem = null;
        int temp = 0;
        int i = 0;
        byte[] ID3_candata = new byte[0X23];
        ID3_candata[0] = (byte) 0x99;
        ID3_candata[1] = 0x21;

        if (RadioInfoData.RadioInfo_band < 3) // fm
        {
            ID3_candata[2] = 0x01;

            if (freq.length() < 2)
                return false;

            freq = freq.substring(0, freq.length() - 2) + "."
                    + freq.substring(freq.length() - 2, freq.length()) + " MHz";
            Log.i(TAG, "freq str " + freq);
        }
        if (RadioInfoData.RadioInfo_band == 3)// am
        {
            ID3_candata[2] = 0x02;
            freq = freq + " KHz";
        }

        try {
            tem = new byte[freq.getBytes("UTF-16LE").length];
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        try {
            tem = freq.getBytes("UTF-16LE");
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        if (tem.length > 0x20)
            temp = 0x20;
        else
            temp = tem.length;
        for (i = 0; i < temp; i++)
            ID3_candata[i + 3] = tem[i];
        for (; (i + 3) < 0x23; i++)
            ID3_candata[i + 3] = (byte) 0x0;
        sendCmdToCan(ID3_candata, ID3_candata.length);
        return false;
    }

    private boolean curMute = false;

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		/*删除主机音量变化同步原车功放音量
		byte[] volumeArr = new byte[4];
		volumeArr[0] = (byte)0x84;
		volumeArr[1] = (byte)0x02;
		volumeArr[2] = (byte)0x07;
		volumeArr[3] = (byte)vol;
		sendCmdToCan(volumeArr,volumeArr.length);
		// TODO Auto-generated method stub
		if (curMute != isMute) {
			curMute = isMute;
			if (curMute) {
				SendData(0x84, 0x0a, 1);
			} else {
				SendData(0x84, 0x0a, 0);
			}
		}
		*/
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub

        if (Util.isPort()) {
            return dealPortAir(v, event);
        }
        byte dataAir[] = new byte[8];
        dataAir[0] = (byte) 0xC7;
        dataAir[1] = (byte) 0x06;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[2] = (byte) (dataAir[2] | 0x80);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[2] = (byte) (dataAir[2] & 0x7F);
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[2] = (byte) (dataAir[2] & 0xBF);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[2] = (byte) (dataAir[2] | 0x40);
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[2] = (byte) (dataAir[2] & 0xDF);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[2] = (byte) (dataAir[2] | 0x20);
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[2] = (byte) (dataAir[2] & 0xEF);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[2] = (byte) (dataAir[2] | 0x10);
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[3] = (byte) (dataAir[2] & 0xFD);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[3] = (byte) (dataAir[2] | 0x02);
                }
                break;
            case R.id.air_set_ion:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[3] = (byte) (dataAir[3] | 0x80);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[3] = (byte) (dataAir[3] & 0x7F);
                }
                break;
            case R.id.air_set_auto_swing:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[3] = (byte) (dataAir[3] & 0xBF);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[3] = (byte) (dataAir[3] | 0x40);
                }
                break;
            case R.id.air_set_filter:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[3] = (byte) (dataAir[3] & 0xDF);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[3] = (byte) (dataAir[3] | 0x20);
                }
                break;
            case R.id.air_set_front_glass:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[3] = (byte) (dataAir[3] & 0xEF);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[3] = (byte) (dataAir[3] | 0x10);
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[3] = (byte) (dataAir[3] & 0xF7);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[3] = (byte) (dataAir[3] | 0x08);
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[3] = (byte) (dataAir[3] & 0xFB);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[3] = (byte) (dataAir[3] | 0x04);
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[3] = (byte) (dataAir[3] & 0x0D);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[3] = (byte) (dataAir[3] | 0x02);
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[3] = (byte) (dataAir[3] & 0xFE);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[3] = (byte) (dataAir[3] | 0x01);
                }
                break;
            case R.id.air_set_left_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[4] = (byte) (dataAir[4] & 0xBF);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[4] = (byte) (dataAir[4] | 0x40);
                }
                break;
            case R.id.air_set_right_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[4] = (byte) (dataAir[4] & 0xDF);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[4] = (byte) (dataAir[4] | 0x20);
                }
                break;
            case R.id.air_set_left_heat:
                if (leftChairHeatSubFlag) {
                    //--
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        dataAir[4] = (byte) (dataAir[4] & 0xF7);
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        dataAir[4] = (byte) (dataAir[4] | 0x08);
                    }
                } else {
                    //++
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        dataAir[4] = (byte) (dataAir[4] & 0xEF);
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        dataAir[4] = (byte) (dataAir[4] | 0x10);
                    }
                }

                break;
            case R.id.air_set_right_heat:
                if (rightChairHeatSubFlag) {
                    //--
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        dataAir[4] = (byte) (dataAir[4] & 0x0D);
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        dataAir[4] = (byte) (dataAir[4] | 0x02);
                    }

                } else {
                    //++
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        dataAir[4] = (byte) (dataAir[4] & 0xFB);
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        dataAir[4] = (byte) (dataAir[4] | 0x04);
                    }
                }

                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[4] = (byte) (dataAir[4] & 0xFE);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[4] = (byte) (dataAir[4] | 0x01);
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[5] = (byte) (dataAir[5] & 0x0D);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[5] = (byte) (dataAir[5] | 0x02);
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[5] = (byte) (dataAir[5] & 0xFE);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[5] = (byte) (dataAir[5] | 0x01);
                }
                break;
            case R.id.air_set_rear_switch:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[6] = (byte) (dataAir[6] & 0xF7);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[6] = (byte) (dataAir[6] | 0x08);
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[6] = (byte) (dataAir[6] & 0xFD);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[6] = (byte) (dataAir[6] | 0x02);
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[6] = (byte) (dataAir[6] & 0xFE);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[6] = (byte) (dataAir[6] | 0x01);
                }
                break;
            case R.id.air_set_eco:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[6] = (byte) (dataAir[6] & 0xFB);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[6] = (byte) (dataAir[6] | 0x04);
                }
                break;
            case R.id.air_set_air_off_on_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[7] = (byte) (dataAir[7] & 0xBF);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[7] = (byte) (dataAir[7] | 0x40);
                }
                break;
            case R.id.air_set_fan_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[7] = (byte) (dataAir[7] & 0xDF);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[7] = (byte) (dataAir[7] | 0x20);
                }
                break;
            case R.id.air_set_fan_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[7] = (byte) (dataAir[7] & 0xEF);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[7] = (byte) (dataAir[7] | 0x10);
                }
                break;
            case R.id.air_set_mode_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[7] = (byte) (dataAir[7] & 0xF7);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[7] = (byte) (dataAir[7] | 0x08);
                }

                break;
            case R.id.air_set_auto_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[7] = (byte) (dataAir[7] & 0xFB);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[7] = (byte) (dataAir[7] | 0x04);
                }
                break;
            case R.id.air_set_left_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[7] = (byte) (dataAir[7] & 0x0D);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[7] = (byte) (dataAir[7] | 0x02);
                }
                break;
            case R.id.air_set_left_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[7] = (byte) (dataAir[7] & 0xFE);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[7] = (byte) (dataAir[7] | 0x01);
                }
                break;

        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(dataAir, dataAir.length);
            dataAir = null;
        }

        return super.callBackOnTouch(v, event);
    }

    public boolean dealPortAir(View v, MotionEvent event) {

        byte cmdByte[] = new byte[4];
        cmdByte[0] = (byte) 0xE0;
        cmdByte[1] = (byte) 0x02;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                cmdByte[2] = 0x01;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                cmdByte[2] = 0x02;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add:
                cmdByte[2] = 0x03;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                cmdByte[2] = 0x04;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                cmdByte[2] = 0x05;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_mode_sub:
                cmdByte[2] = 0x07;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_mode_add:
                cmdByte[2] = 0x08;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                cmdByte[2] = 0x09;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_add:
                cmdByte[2] = 0x0A;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_heat:
                cmdByte[2] = 0x0B;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_heat:
                cmdByte[2] = 0x0D;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_dual:
                cmdByte[2] = 0x10;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fornt_heat:
                cmdByte[2] = 0x13;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_back_heat:
                cmdByte[2] = 0x14;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto:
                cmdByte[2] = 0x15;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_ac:
                cmdByte[2] = 0x17;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_cycle_btn:
                cmdByte[2] = 0x19;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            //前吹风
            case R.id.air_set_wind_up_down:
                cmdByte[2] = 0x20;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            //13 CROWN
            case R.id.air_set_filter:
                cmdByte[2] = 0x20;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            //13 CROWN
            case R.id.air_set_ion:
                cmdByte[2] = 0x21;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec_rear:
                cmdByte[2] = 0x26;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add_rear:
                cmdByte[2] = 0x27;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec_rear:
                cmdByte[2] = 0x28;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_add_rear:
                cmdByte[2] = 0x29;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_rear_switch:
                cmdByte[2] = 0x2A;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_mode_rear:
                cmdByte[2] = 0x2B;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_air_off_on_rear:
                cmdByte[2] = 0x2C;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto_rear:
//		case R.id.air_set_fornt_heat_rear:
//		case R.id.air_set_back_heat_rear:
                cmdByte[2] = 0x2D;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;

            case R.id.air_set_right_t_dec_rear:
                cmdByte[2] = 0x41;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_add_rear:
                cmdByte[2] = 0x42;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_front_glass:
                cmdByte[2] = 0x48;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            //13 CROWN
            case R.id.air_set_auto_swing:
                cmdByte[2] = 0x50;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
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
        // acc 上电时，发送时间信息。
        if (AccOn == 1 && CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN) {
            int value = (Integer) mSharedPreferencesUtil.get("raise_13crown_src_flag", 0);
            changeSrc(value);
        }
    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        Time t = new Time();
        t.setToNow();
        if (t.second % 0x03 == 0) {
            sendPortType();
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LEXUS_17NX200) {
            sendTimeInfo();
        }
    }

    public void sendPortType() {
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_18_H) {
            sendStringCmd("E20181");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_18_21_H) {
            sendStringCmd("E20180");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_21ASIANLION_H) {
            sendStringCmd("E20181");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H) {
            sendStringCmd("E20182");
        }

        if (Util.isPort()) {
            if (AutoCanBusType.eCBT_RAISE_TOYOTA_P00 == CanApp.getCanBusType()) {
                sendStringCmd("E20100");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P01 == CanApp.getCanBusType()) {
                sendStringCmd("E20101");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P02 == CanApp.getCanBusType()) {
                sendStringCmd("E20102");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P03 == CanApp.getCanBusType()) {
                sendStringCmd("E20103");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P05 == CanApp.getCanBusType()) {
                sendStringCmd("E20105");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P06 == CanApp.getCanBusType()) {
                sendStringCmd("E20106");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P08 == CanApp.getCanBusType()) {
                sendStringCmd("E20108");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P09 == CanApp.getCanBusType()) {
                sendStringCmd("E20109");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0A == CanApp.getCanBusType()) {
                sendStringCmd("E2010A");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0B == CanApp.getCanBusType()) {
                sendStringCmd("E2010B");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0C == CanApp.getCanBusType()) {
                sendStringCmd("E2010C");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0D == CanApp.getCanBusType()) {
                sendStringCmd("E2010D");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0E == CanApp.getCanBusType()) {
                sendStringCmd("E2010E");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0F == CanApp.getCanBusType()) {
                sendStringCmd("E2010F");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P10 == CanApp.getCanBusType()) {
                sendStringCmd("E20110");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P11 == CanApp.getCanBusType()) {
                sendStringCmd("E20111");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P12 == CanApp.getCanBusType()) {
                sendStringCmd("E20112");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P13 == CanApp.getCanBusType()) {
                sendStringCmd("E20113");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P14 == CanApp.getCanBusType()) {
                sendStringCmd("E20114");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P15 == CanApp.getCanBusType()) {
                sendStringCmd("E20115");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P16 == CanApp.getCanBusType()) {
                sendStringCmd("E20116");
            } else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P17 == CanApp.getCanBusType()) {
                sendStringCmd("E20117");
            }
        }
    }

    Time time = null;
    int old_minute = -1;

    private void sendTimeInfo() {
        ContentResolver cv = null;
        String strTimeFormat = null;
        cv = CanApp.GetInstance().getContentResolver();
        strTimeFormat = android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);
        int timeFormat = 0;
        if (strTimeFormat != null && strTimeFormat.equals("24")) {
            timeFormat = 0x00;
        } else {
            timeFormat = 1;
        }

        time = new Time();
        time.setToNow();
        if (old_minute == time.minute) {
            time = null;
            return;
        }

        byte[] srcCmd = new byte[5];
        srcCmd[0] = (byte) 0x9D;
        srcCmd[1] = (byte) 0x03;
        srcCmd[2] = (byte) time.hour;
        srcCmd[3] = (byte) time.minute;
        srcCmd[4] = (byte) timeFormat;
        old_minute = time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    private final static int SHOW_RADAR = 1;
    RelativeLayout relLayout = null;

    Handler radar_Handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            // TODO Auto-generated method stub
            super.handleMessage(msg);
            switch (msg.what) {
                case SHOW_RADAR:
                    // relLayout=(RelativeLayout)mRadarVedioView.getLayout().findViewById(R.id.radar_right_show_layout);
                    // if(mCanbusData.getShow_radar()==1)
                    // {
                    // relLayout.setVisibility(View.VISIBLE);
                    // }else
                    // {
                    // relLayout.setVisibility(View.GONE);
                    // }
                    // relLayout=null;
                    break;
            }
        }
    };

    ISettingItem item_Auto_Lock_By_Speed = new SettingItem();
    ISettingItem item_Auto_Lock_By_Shift_FromP = new SettingItem();
    ISettingItem item_Auto_Unlock_By_Shift_ToP = new SettingItem();
    ISettingItem item_Remote_2Press_Unlock = new SettingItem();
    ISettingItem item_DayTime_Running_light = new SettingItem();
    ISettingItem item_Lock_Unlock_Feedback_Tone = new SettingItem();
    ISettingItem item_HeadLamps_On_Sensitivity = new SettingItem();
    ISettingItem item_HeadLamps_Auto_Off_Timer = new SettingItem();
    ISettingItem item_Inside_Light_Off_Time = new SettingItem();
    ISettingItem item_Key_2Press_Unlock = new SettingItem();
    ISettingItem item_Driver_Side_Door_Open_Unlock = new SettingItem();
    ISettingItem item_Smart_Door_Unlock = new SettingItem();
    ISettingItem item_SmartLock_OneKeyStart = new SettingItem();
    ISettingItem item_Lock_Unlock_Light_Feedback = new SettingItem();
    ISettingItem item_AirWithAutoKey = new SettingItem();
    ISettingItem item_RecycleWithAutoKey = new SettingItem();
    ISettingItem item_AutoACModel = new SettingItem();
    ISettingItem item_EffectiVeventilationMode = new SettingItem();
    ISettingItem item_AutoRelockTimer = new SettingItem();
    ISettingItem item_RadarVolume = new SettingItem();
    ISettingItem item_RadarDisplay = new SettingItem();
    ISettingItem item_RadarDistance = new SettingItem();
    ISettingItem item_RadarFrontDistance = new SettingItem();
    ISettingItem item_SmokeSensitivity = new SettingItem();
    ISettingItem item_ScreenColor = new SettingItem();
    ISettingItem item_ScreenOilUnit = new SettingItem();
    //下车时驾驶员座椅滑动调节
    ISettingItem item_0x8330 = new SettingItem();
    ISettingItem item_PanoramaSetting = new SettingItem();
    ISettingItem item_CameraSetting = new SettingItem();
    ISettingItem item_ElectricityDoor = new SettingItem();
    ISettingItem item_Convenient_Service = new SettingItem();
    ISettingItem item_Exterior_Light_Off_Time = new SettingItem();
    ISettingItem item_CarLanguage = new SettingItem();
    ISettingItem item_TACHOMETER_SET = new SettingItem();
    // 右视开关，与协议无关：打开右视开关的时候才支持右视切换。
    // 因为有的车 打右转向等 也出发了 右视。但他的车不带右视功能的（作用）
    ISettingItem item_right_vedio = new SettingItem();
    /////车速&转速主动上报间隔////////////V2.37开始取消此功能
    ISettingItem item_rotation_time = new SettingItem();
    ISettingItem item_speed_time = new SettingItem();

    //
    ISettingItem itemAirInfoShow = new SettingItem();

    ISettingItem item_steering_stem = new SettingItem();
    ISettingItem item_touch_panel_feedback = new SettingItem();
    ISettingItem item_left_front_seat_temp_auto = new SettingItem();
    ISettingItem item_right_front_seat_temp_auto = new SettingItem();
    ISettingItem item_time_set = new SettingItem();
    ISettingItem item_time_info = new SettingItem();

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    private void initSetting() {
        Object rotation_time[][] = {{"0"}
                , {"000000"}};
        item_rotation_time.setItemDialogObject(rotation_time);
        item_rotation_time.setItemTitleRid(R.string.bnr_ford_rotation_time);
        item_rotation_time.setItemTitle(getStr(R.string.bnr_ford_rotation_time));
        item_rotation_time.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_rotation_time.setItemIndexMax(255);
        item_rotation_time.setItemIndexMin(0);
        item_rotation_time.setUnit("ms");
        Object speed_time[][] = {{"0"}
                , {"000000"}};
        item_speed_time.setItemDialogObject(speed_time);
        item_speed_time.setItemTitleRid(R.string.bnr_ford_speed_time);
        item_speed_time.setItemTitle(getStr(R.string.bnr_ford_speed_time));
        item_speed_time.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_speed_time.setItemIndexMax(255);
        item_speed_time.setItemIndexMin(0);
        item_speed_time.setUnit("ms");

        item_Auto_Lock_By_Speed.setItemTitle(getStr(R.string.E_Auto_Speed));
        String str_sport[][] = {{getStr(R.string.OFF), getStr(R.string.ON)},
                {"83020000", "83020001"}};
        item_Auto_Lock_By_Speed.setItemDialogStr(str_sport);

        item_Auto_Lock_By_Shift_FromP
                .setItemTitle(getStr(R.string.E_Auto_From_P));
        String str_light[][] = {{getStr(R.string.OFF), getStr(R.string.ON)},
                {"83020100", "83020101"}};
        item_Auto_Lock_By_Shift_FromP.setItemDialogStr(str_light);

        item_Auto_Unlock_By_Shift_ToP
                .setItemTitle(getStr(R.string.E_Auto_To_P));
        String ford_msg[][] = {{getStr(R.string.OFF), getStr(R.string.ON)},
                {"83020200", "83020201"}};
        item_Auto_Unlock_By_Shift_ToP.setItemDialogStr(ford_msg);

        item_Remote_2Press_Unlock
                .setItemTitle(getStr(R.string.E_Remote_2_Press_Unlock));
        String warn[][] = {{getStr(R.string.OFF), getStr(R.string.ON)},
                {"83020300", "83020301"}};
        item_Remote_2Press_Unlock.setItemDialogStr(warn);

        item_DayTime_Running_light
                .setItemTitle(getStr(R.string.daytime_driving_light));
        String str_parkingaid[][] = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"83020400", "83020401"}};
        item_DayTime_Running_light.setItemDialogStr(str_parkingaid);

        item_Lock_Unlock_Feedback_Tone
                .setItemTitle(getStr(R.string.E_Lock_Unlock_Feedback_By_l));
        String str_video_zoom[][] = {
                {getStr(R.string.zero), getStr(R.string.minute_oil_1),
                        getStr(R.string.minute_oil_2),
                        getStr(R.string.minute_oil_3),
                        getStr(R.string.minute_oil_4),
                        getStr(R.string.minute_oil_5),
                        getStr(R.string.minute_oil_6)},
                {"83020500", "83020501", "83020502", "83020503", "83020504",
                        "83020505", "83020506"}};
        item_Lock_Unlock_Feedback_Tone.setItemDialogStr(str_video_zoom);

        item_HeadLamps_On_Sensitivity
                .setItemTitle(getStr(R.string.headlight_on_sensitivity));
        String dialogStr_0x8306[][] = {
                {getStr(R.string.zero), getStr(R.string.minute_oil_1),
                        getStr(R.string.minute_oil_2),
                        getStr(R.string.minute_oil_3),
                        getStr(R.string.minute_oil_4),},
                {"83020600", "83020601", "83020602", "83020603", "83020604"}};
        String dialogStr_0x8306_1[][] = {
                {getStr(R.string.HDF1_f2), getStr(R.string.HDF1_f1),
                        getStr(R.string.HDF1_0),
                        getStr(R.string.HDF1_1),
                        getStr(R.string.HDF1_2),},
                {"83020600", "83020601", "83020602", "83020603", "83020604"}};


        if (AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType()) {
            item_HeadLamps_On_Sensitivity.setItemDialogStr(dialogStr_0x8306_1);
        } else {
            item_HeadLamps_On_Sensitivity.setItemDialogStr(dialogStr_0x8306);

        }
        item_HeadLamps_Auto_Off_Timer
                .setItemTitle(getStr(R.string.E_HeadLamps_Auto_off));
        String headLamps_Auto_Off_Timer[][] = {
                {getStr(R.string.OFF), getStr(R.string.Peugeot_30seconds),
                        getStr(R.string.Peugeot_60seconds),
                        getStr(R.string.time90s),},
                {"83020700", "83020701", "83020702", "83020703"}};
        item_HeadLamps_Auto_Off_Timer
                .setItemDialogStr(headLamps_Auto_Off_Timer);

        item_Inside_Light_Off_Time
                .setItemTitle(getStr(R.string.E_Light_Open_Close_Time));
        String mile_unit[][] = {
                {getStr(R.string.OFF), getStr(R.string.Peugeot_7seconds),
                        getStr(R.string.Peugeot_15seconds),
                        getStr(R.string.Peugeot_30seconds)},
                {"83020C00", "83020C01", "83020C02", "83020C03",}};
        item_Inside_Light_Off_Time.setItemDialogStr(mile_unit);

        item_Key_2Press_Unlock
                .setItemTitle(getStr(R.string.E_Key_2_Press_Unlock));
        String split_screen[][] = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"83020D00", "83020D01"}};
        item_Key_2Press_Unlock.setItemDialogStr(split_screen);

        item_Driver_Side_Door_Open_Unlock
                .setItemTitle(getStr(R.string.E_Open_Door_main));
        String env_light[][] = {{getStr(R.string.OFF), getStr(R.string.ON)},
                {"83020E00", "83020E01"}};
        item_Driver_Side_Door_Open_Unlock.setItemDialogStr(env_light);

        item_Smart_Door_Unlock.setItemTitle(getStr(R.string.E_Open_Door_Auto));
        String str_language[][] = {
                {getStr(R.string.toyota_all_seats),
                        getStr(R.string.toyota_driving_seats)},
                {"83020F00", "83020F01"}};
        item_Smart_Door_Unlock.setItemDialogStr(str_language);

        item_SmartLock_OneKeyStart
                .setItemTitle(getStr(R.string.E_Lock_And_One_Start));
        String str_beep[][] = {{getStr(R.string.OFF), getStr(R.string.ON)},
                {"83021000", "83021001"}};
        item_SmartLock_OneKeyStart.setItemDialogStr(str_beep);

        item_Lock_Unlock_Light_Feedback
                .setItemTitle(getStr(R.string.hw_toyota_Lock_Emergency_Lights_On));
        String rain_sensor[][] = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"83021100", "83021101"}};
        item_Lock_Unlock_Light_Feedback.setItemDialogStr(rain_sensor);

        item_AirWithAutoKey
                .setItemTitle(getStr(R.string.hw_toyota_AutoKey_Link_HVAC));
        String airWithAutoKey[][] = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"83021200", "83021201"}};
        item_AirWithAutoKey.setItemDialogStr(airWithAutoKey);

        item_RecycleWithAutoKey
                .setItemTitle(getStr(R.string.hw_toyota_AutoKey_Link_Cycle));
        String recycleWithAutoKey[][] = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"83021300", "83021301"}};
        item_RecycleWithAutoKey.setItemDialogStr(recycleWithAutoKey);
        item_AutoACModel.setItemTitle(getStr(R.string.auto_ac_mode));
        String AutoACModel[][] = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"83022500", "83022501"}};
        item_AutoACModel.setItemDialogStr(AutoACModel);

        item_EffectiVeventilationMode.setItemTitle(getStr(R.string.ventilate_mode));
        String EffectiVeventilationMode[][] = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"83022600", "83022601"}};
        item_EffectiVeventilationMode.setItemDialogStr(EffectiVeventilationMode);


        item_AutoRelockTimer.setItemTitle(getStr(R.string.E_AutoRelock));
        //V2.37以前的协议显示和反控不统一，分别为120s 90s，参照比纳瑞丰田90s
        String autoRelockTimer[][] = {
                {getStr(R.string.OFF), getStr(R.string.Peugeot_30seconds),
                        getStr(R.string.Peugeot_60seconds),
                        getStr(R.string.time90s)},
                {"83021400", "83021401", "83021402", "83021403"}};
        item_AutoRelockTimer.setItemDialogStr(autoRelockTimer);

        item_RadarVolume.setItemTitle(getStr(R.string.radar_volume));
        String radarVolume[][] = {
                {getStr(R.string.minute_oil_1), getStr(R.string.minute_oil_2),
                        getStr(R.string.minute_oil_3),
                        getStr(R.string.minute_oil_4),
                        getStr(R.string.minute_oil_5),},
                {"83021501", "83021502", "83021503", "83021504", "83021505"}};
        item_RadarVolume.setItemDialogStr(radarVolume);

        item_RadarDisplay.setItemTitle(getStr(R.string.ParkAssistSwitch));
        String radarDisplay[][] = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"83021600", "83021601"}};
        item_RadarDisplay.setItemDialogStr(radarDisplay);

        item_RadarDistance.setItemTitle(getStr(R.string.RadarDistance_rear));
        String radarDistance[][] = {
                {getStr(R.string.near), getStr(R.string.far)},
                {"83021700", "83021701"}};
        item_RadarDistance.setItemDialogStr(radarDistance);

        item_RadarFrontDistance
                .setItemTitle(getStr(R.string.RadarFrontDistance));
        String radarFrontDistance[][] = {
                {getStr(R.string.near), getStr(R.string.far)},
                {"83021702", "83021703"}};
        item_RadarFrontDistance.setItemDialogStr(radarFrontDistance);

        item_SmokeSensitivity.setItemTitle(getStr(R.string.smoke_sensor_sensitivity));
        String smokeSensitivity[][] = {
                {"1", "2", "3", "4", "5", "6", "7"},
                {"83021801", "83021702", "83021803", "83021704",
                        "83021805", "83021706", "83021807",}
        };
        item_SmokeSensitivity.setItemDialogStr(smokeSensitivity);

        item_ScreenColor.setItemTitle(getStr(R.string.DisplayColor));
        String screenColor[][] = {
                {getStr(R.string.ClearBlue), getStr(R.string.ClearTurquoise),
                        getStr(R.string.DeepOrange),
                        getStr(R.string.RadiantOrange)},
                {"83021800", "83021801", "83021802", "83021803"}};
        item_ScreenColor.setItemDialogStr(screenColor);
        item_ScreenColor.setItemType(MyContants.SETTING_NO_DIALOG);

        item_ScreenOilUnit.setItemTitle(getStr(R.string.Peugeot_OilUnit));
        String screenOilUnit[][] = {
                {getStr(R.string.raise_oil_unit_mgp), getStr(R.string.kmL),
                        getStr(R.string.L100km)},
                {"83022400", "83022401", "83022402"}};
        item_ScreenOilUnit.setItemDialogStr(screenOilUnit);

        item_0x8330.setItemTitle(getStr(R.string.left_heat_stem));
        String dialogStr_0x8330[][] = {
                {getStr(R.string.OFF), getStr(R.string.left_part_move), getStr(R.string.left_all_move)
                },
                {"83021D00", "83021D01", "83021D02"}};
        item_0x8330.setItemDialogStr(dialogStr_0x8330);

        item_CameraSetting.setItemTitle(getStr(R.string.reverse_trajectory));
        String cameraSetting[][] = {
                {getStr(R.string.reverse_trajectory_1),
                        getStr(R.string.reverse_trajectory_2),
                        getStr(R.string.reverse_trajectory_3)},
                {"83022200", "83022201", "83022202"}};
        item_CameraSetting.setItemDialogStr(cameraSetting);

        item_PanoramaSetting.setItemTitle(getStr(R.string.panorama_trajectory));
        String panorama[][] = {
                {getStr(R.string.panorama_trajectory_1),
                        getStr(R.string.panorama_trajectory_2),
                        getStr(R.string.panorama_trajectory_3),
                        getStr(R.string.panorama_trajectory_4),
                        getStr(R.string.panorama_trajectory_5),
                        getStr(R.string.panorama_trajectory_6),
                        getStr(R.string.panorama_trajectory_7)},
                {"83022100", "83022101", "83022102", "83022103", "83022104",
                        "83022105", "83022106"}};
        item_PanoramaSetting.setItemDialogStr(panorama);

        item_ElectricityDoor.setItemTitle(getStr(R.string.E_AUTOTrunk));
        String electricityDoor[][] = {
                {getStr(R.string.minute_oil_1), getStr(R.string.minute_oil_2),
                        getStr(R.string.minute_oil_3),
                        getStr(R.string.minute_oil_4),
                        getStr(R.string.minute_oil_5)},
                {"83022300", "83022301", "83022302", "83022303", "83022304"}};
        item_ElectricityDoor.setItemDialogStr(electricityDoor);

        item_Convenient_Service
                .setItemTitle(getStr(R.string.convenient_service));
        String convenient_Service[][] = {
                {getStr(R.string.OFF), getStr(R.string.ON),
                        getStr(R.string.convenient_service_1)},
                {"83022500", "83022501", "83022502"}};
        item_Convenient_Service.setItemDialogStr(convenient_Service);

        item_Exterior_Light_Off_Time
                .setItemTitle(getStr(R.string.hw_toyota_Exterior_Light_Off_Time));
        String autoDoorLock[][] = {
                {getStr(R.string.OFF), getStr(R.string.Peugeot_7seconds),
                        getStr(R.string.Peugeot_15seconds),
                        getStr(R.string.Peugeot_30seconds)},
                {"83020C04", "83020C05", "83020C06", "83020C07",}};
        item_Exterior_Light_Off_Time.setItemDialogStr(autoDoorLock);

        item_CarLanguage.setItemTitle(getStr(R.string.CarLanguage));
        String language[][] = {
                {getStr(R.string.Chinese), getStr(R.string.ChineseTW),
                        getStr(R.string.bnr_lang_english_uk), getStr(R.string.German),
                        getStr(R.string.French), getStr(R.string.Spanish),
                        getStr(R.string.Italian), getStr(R.string.Portuguese),
                        getStr(R.string.Dutch), getStr(R.string.Swedish),
                        getStr(R.string.Norwegian), getStr(R.string.danish),
                        getStr(R.string.Russian), getStr(R.string.finnish),
                        getStr(R.string.greek), getStr(R.string.Polish),
                        getStr(R.string.ykpaihcbka), getStr(R.string.Turkish),
                        getStr(R.string.magyar), getStr(R.string.cesky),
                        getStr(R.string.slovak), getStr(R.string.romanian),
                        getStr(R.string.bnr_lang_english_us),},
                {"83022600", "83022601",
                        "83022602", "83022603",
                        "83022604", "83022605",
                        "83022606", "83022607",
                        "83022608", "83022609",
                        "8302260A", "8302260B",
                        "8302260C", "8302260D",
                        "8302260E", "8302260F",
                        "83022610", "83022611",
                        "83022612", "83022613",
                        "83022614", "83022615",
                        "83022616",}};
        item_CarLanguage.setItemDialogStr(language);

        item_TACHOMETER_SET.setItemTitle(getStr(R.string.honda_TACHOMETER_SET));
        String TACHOMETER[][] = {
                {getStr(R.string.DD_South), getStr(R.string.DD_Southwest),
                        getStr(R.string.DD_west),
                        getStr(R.string.DD_Northwest),
                        getStr(R.string.DD_North),
                        getStr(R.string.DD_Northeast),
                        getStr(R.string.DD_East),
                        getStr(R.string.DD_Southeast),
                        getStr(R.string.TD_South),
                        getStr(R.string.TD_Southwest),
                        getStr(R.string.TD_west),
                        getStr(R.string.TD_Northwest),
                        getStr(R.string.TD_North),
                        getStr(R.string.TD_Northeast),
                        getStr(R.string.TD_East), getStr(R.string.TD_Southeast)},
                {"83023000", "83023001", "83023002", "83023003", "83023004",
                        "83023005", "83023006", "83023007", "83023080",
                        "83023081", "83023082", "83023083", "83023084",
                        "83023085", "83023086", "83023087"}};
        item_TACHOMETER_SET.setItemDialogStr(TACHOMETER);

        String right_vedio[][] = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"", ""}};
        int value = (Integer) mSharedPreferencesUtil.get("honda_right_vedio", 0);
        item_right_vedio.setItemDialogStr(right_vedio);
        item_right_vedio.setItemIndex(value);
        mHaveRightVedio = value;
        item_right_vedio.setItemTitle(getStr(R.string.honda_right_video));
        item_right_vedio.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

        //丰田所有车型，空调信息显示
        itemAirInfoShow.setItemTitle(getStr(R.string.show_air_info));
        String[][] strAirShow = {
                {getStr(R.string.xbs_hide), getStr(R.string.xbs_show)},
                {"83023200", "83023201"},
        };
        itemAirInfoShow.setItemDialogStr(strAirShow);
        itemAirInfoShow.setItemIndex(1);

        item_steering_stem.setItemTitle(getStr(R.string.steering_stem));
        String[][] steering_stem = {
                {getStr(R.string.close), getStr(R.string.Tilt_And_Expansion),
                        getStr(R.string.Tilt_only), getStr(R.string.Expansion_only)},
                {"83021C00", "83021C01", "83021C02", "83021C03"},
        };
        item_steering_stem.setItemDialogStr(steering_stem);

        item_touch_panel_feedback.setItemTitle(getStr(R.string.str_touch_panel_feedback));
        String[][] touch_panel_feedback = {
                {"0", "1", "2", "3"},
                {"83021900", "83021901", "83021902", "83021903"},
        };
        item_touch_panel_feedback.setItemDialogStr(touch_panel_feedback);

        item_left_front_seat_temp_auto.setItemTitle(getStr(R.string.left_front_seat_temp_auto));
        String[][] left_front_seat_temp_auto = {
                {"-2", "-1", "0", "+1", "+2"},
                {"83021A03", "83021A04", "83021A05", "83021A06", "83021A07"},
        };
        item_left_front_seat_temp_auto.setItemDialogStr(left_front_seat_temp_auto);

        item_right_front_seat_temp_auto.setItemTitle(getStr(R.string.right_front_seat_temp_auto));
        String[][] right_front_seat_temp_auto = {
                {"-2", "-1", "0", "+1", "+2"},
                {"83021B03", "83021B04", "83021B05", "83021B06", "83021B07"},
        };
        item_right_front_seat_temp_auto.setItemDialogStr(right_front_seat_temp_auto);

        item_time_set.setItemTitle(getStr(R.string.hw_mzd_conset_time));
        String[][] time_set = {
                {getStr(R.string.hw_mzd_conset_min) + "+", getStr(R.string.hw_mzd_conset_min) + "-",
                        getStr(R.string.hw_mzd_conset_hour) + "+", getStr(R.string.hw_mzd_conset_hour) + "-",
                        getStr(R.string.hw_mzd_gps_automatic_adjustment) + getStr(R.string.raise_hd_on),
                        getStr(R.string.hw_mzd_gps_automatic_adjustment) + getStr(R.string.raise_hd_off)},
                {"83024101", "83024102", "83024110", "83024111", "83024120", "83024121"},
        };
        item_time_set.setItemDialogStr(time_set);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_Auto_Lock_By_Speed);
        settingList = addToSettingItem(settingList, item_Auto_Lock_By_Shift_FromP);
        settingList = addToSettingItem(settingList, item_Auto_Unlock_By_Shift_ToP);
        settingList = addToSettingItem(settingList, item_Remote_2Press_Unlock);
        settingList = addToSettingItem(settingList, item_DayTime_Running_light);
        settingList = addToSettingItem(settingList, item_Lock_Unlock_Feedback_Tone);
        settingList = addToSettingItem(settingList, item_HeadLamps_On_Sensitivity);
//            settingList = addToSettingItem(settingList, item_HeadLamps_Auto_Off_Timer);
        settingList = addToSettingItem(settingList, item_Inside_Light_Off_Time);
        settingList = addToSettingItem(settingList, item_Key_2Press_Unlock);
        settingList = addToSettingItem(settingList, item_Driver_Side_Door_Open_Unlock);
        settingList = addToSettingItem(settingList, item_Smart_Door_Unlock);
        settingList = addToSettingItem(settingList, item_SmartLock_OneKeyStart);
        settingList = addToSettingItem(settingList, item_Lock_Unlock_Light_Feedback);
        settingList = addToSettingItem(settingList, item_AutoACModel);
        settingList = addToSettingItem(settingList, item_EffectiVeventilationMode);
//            settingList = addToSettingItem(settingList, item_AirWithAutoKey);
//            settingList = addToSettingItem(settingList, item_RecycleWithAutoKey);
//            settingList = addToSettingItem(settingList, item_AutoRelockTimer);
        settingList = addToSettingItem(settingList, item_RadarVolume);
        settingList = addToSettingItem(settingList, item_RadarDisplay);
        settingList = addToSettingItem(settingList, item_RadarDistance);
        settingList = addToSettingItem(settingList, item_RadarFrontDistance);
//            settingList = addToSettingItem(settingList, item_SmokeSensitivity);
        settingList = addToSettingItem(settingList, item_ScreenColor);
        settingList = addToSettingItem(settingList, item_ScreenOilUnit);
        settingList = addToSettingItem(settingList, item_PanoramaSetting);
        settingList = addToSettingItem(settingList, item_CameraSetting);
//            settingList = addToSettingItem(settingList, item_ElectricityDoor);
//            settingList = addToSettingItem(settingList, item_Convenient_Service);
//            settingList = addToSettingItem(settingList, item_Exterior_Light_Off_Time);
//            settingList = addToSettingItem(settingList, item_right_vedio);
//            settingList = addToSettingItem(settingList, itemAirInfoShow);
//            settingList = addToSettingItem(settingList, item_steering_stem);
//            settingList = addToSettingItem(settingList, item_touch_panel_feedback);
//            settingList = addToSettingItem(settingList, item_left_front_seat_temp_auto);
//            settingList = addToSettingItem(settingList, item_right_front_seat_temp_auto);
//            settingList = addToSettingItem(settingList, item_time_set);


        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(
                getStr(R.string.panorama_trajectory))) {
            item_PanoramaSetting.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.honda_TACHOMETER_SET))) {
            item_TACHOMETER_SET.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.honda_right_video))) {
            item_right_vedio.setItemIndex(which);
            mSharedPreferencesUtil.put("honda_right_vedio", which);
            mHaveRightVedio = which;
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.show_air_info))) {
            itemAirInfoShow.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_str_src_change))) {
            item_src.setItemIndex(which);
            mSharedPreferencesUtil.put("raise_13crown_src_flag", which);
            changeSrc(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_mzd_conset_time))) {
            item_time_set.setItemIndex(which);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    /**
     * 打开右视：不显示雷达，不显示轨迹。 倒车状态下 则把信号切到AUX。 非倒车状态下，先打开倒车APP，然后切AUX。
     * <p>
     * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。 倒车状态下，将信号切到 倒车信号。
     * 非倒车情况下。如果进入过右视，则退出倒车APP。如果没进入过，则不操作。
     *
     * @param pData
     * @param size
     */
    boolean key_press = false;
    boolean key_release = false;
    int right_v = 0;

    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;
    private RelativeLayout rav4_prado_avm = null;
    private Button btn_left_bottom = null;
    private Button btn_mid_bottom = null;
    private Button btn_right_bottom = null;
    private Button btn_left_top = null;
    private Button btn_mid_top = null;
    private Button btn_right_top = null;

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.btn_rav4_prado_avm_left_top:
                    if ((mCanbusData.m_bInAVM == 1)
                            && (AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_360 == CanApp.getCanBusType()
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO == CanApp.getCanBusType()
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType())
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4 == CanApp.getCanBusType()) {    //全景切入
                        sendStringCmd("83022101");   //001
                    }
                    break;
                case R.id.btn_rav4_prado_avm_left_bottom:
                    Log.d("LWL", "ChangAnRadarOnClick btn_rav4_prado_avm_left_bottom");
                    if ((mCanbusData.m_bInAVM == 1)
                            && (AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_360 == CanApp.getCanBusType()
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO == CanApp.getCanBusType()
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType())
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4 == CanApp.getCanBusType()) {    //全景切入
                        sendStringCmd("83022102");   //010
                    } else {
                        sendStringCmd("83022104");   //100
                    }
                    break;
                case R.id.btn_rav4_prado_avm_mid_bottom:
                    if (AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_360 == CanApp.getCanBusType()
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO == CanApp.getCanBusType()
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType()
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4 == CanApp.getCanBusType()) {
                        sendStringCmd("83022107");   //111
                    }
                    break;
                case R.id.btn_rav4_prado_avm_right_bottom:
                    if ((mCanbusData.m_bInAVM == 0)
                            && (AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_360 == CanApp.getCanBusType()
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO == CanApp.getCanBusType()
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType())
                            || AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4 == CanApp.getCanBusType()) {    //倒挡切入
                        sendStringCmd("83022103");   //001
                    }
                    break;

                case R.id.camera_change: {
                }
                break;
                case R.id.crtl_360_left:
                    sendStringCmd("83020A03");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("83020A04");
                    break;
                case R.id.crtl_360_vision_set:
                    sendStringCmd("83020A05");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("83020A02");
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("83020A01");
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
                default:
                    break;
            }

            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON = 2;
    private static final int RETURN_HOME = 3;

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DISMISS_ICON:
                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout()
                        .findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;

                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
                        R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView
                        .getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                camera_close = null;
                break;
            case RETURN_HOME:
                if (Util.isForeground(mServiceContext, "CanActivity") && flag_auto_eq == 1) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_UICC_HOME);
                    flag_auto_eq = 0;
                }
                break;
        }
    }

    ArrayList<ICarInfoItem> myCarInfoList = null;

    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    ICarInfoItem item_power_cons_unit = new CarInfoItem();
    ICarInfoItem item_power_cons = new CarInfoItem();
    ICarInfoItem item_instance = new CarInfoItem();

    private void ReadCarMsg(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }

        item_power_cons_unit.setTitle(getStr(R.string.power_cons) + "-" + getStr(R.string.bnr_jp_unit));
        if (pData[2] == 0) {
            mCanbusData.m_power_cons_unit = " KWh/100km";
        } else if (pData[2] == 1) {
            mCanbusData.m_power_cons_unit = " KWh/km";
        }
        item_power_cons_unit.setValue(mCanbusData.m_power_cons_unit);
        if (!myCarInfoList.contains(item_power_cons_unit)) {
            myCarInfoList.add(item_power_cons_unit);
        }

        item_power_cons.setTitle(getStr(R.string.power_cons));
        if (Util.get2byteToInt(pData[3], pData[4]) > 300) {
            item_power_cons.setValue("30+ " + mCanbusData.m_power_cons_unit);
        } else {
            item_power_cons.setValue(Util.get2byteToInt(pData[3], pData[4]) * 0.1f + mCanbusData.m_power_cons_unit);
        }
        if (!myCarInfoList.contains(item_power_cons)) {
            myCarInfoList.add(item_power_cons);
        }

        item_instance.setTitle(getStr(R.string.one_way_distance));
        item_instance.setValue(Util.get2byteToInt(pData[5], pData[6]) * 0.1f + getDistanceUnit(mCanbusData.m_unitType));
        if (!myCarInfoList.contains(item_instance)) {
            myCarInfoList.add(item_instance);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[0]);
    }

    private String getDistanceUnit(int index) {
        String distanceUnit = "";
        switch (index) {
            case 0:
                distanceUnit = "";
                break;
            case 1:
                distanceUnit = getStr(R.string.imperial);
                break;
            case 2:
                distanceUnit = getStr(R.string.metric);
                break;
        }
        return distanceUnit;
    }

    /**
     * 如果有差异，则需子类复写实现跳转
     */
    public void dealAirSet() {
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext,
                    Fragment_AirSetMondeo.class.getName());
        }
    }

    private void readPanelButton(byte[] pData) {
        //面板按键
        release_type = 2;
        if ((pData[3] & 0xff) == 1) {
            press_type = 2;
            handlePanelPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private void handlePanelPress(int keycode) {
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x0C://CD/DISC
                Util.goToFragment(mServiceContext, Raise_ToyotaCDFragment.class.getName());
                sendStringCmd("85022004");
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x0F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x11:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_19AVALON) {
                    Util.goToFragment(mServiceContext, Raise_ToyotaOilFragment.class.getName());
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                }
                break;
            case 0x12:
                handleBrightnessChange(true);
                break;
            case 0x13:
                handleBrightnessChange(false);
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x19:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x1A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x1B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x20://AMP进入功放,3s后自动返回Home
                Util.goToFragment(mServiceContext, Raise_ToyotaEQFragment.class.getName());
                flag_auto_eq = 1;
                mHandler.removeMessages(RETURN_HOME);
                mHandler.sendEmptyMessageDelayed(RETURN_HOME, 3000);
                break;
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            default:
                break;
        }
    }//handlePanelPress

    private void handleBrightnessChange(boolean isAdd) {
        if (isAutoBrightness(mServiceContext)) {
            autoBrightness(mServiceContext, false);
        }
        int brightness = getScreenBrightness(mServiceContext);
        if (isAdd) {
            if (brightness < 255) {
                brightness++;
            } else {
                return;
            }
        } else {
            if (brightness > 0) {
                brightness--;
            } else {
                return;
            }
        }
        saveBrightness(mServiceContext, brightness);
    }

    public static boolean isAutoBrightness(Context context) {
        ContentResolver resolver = context.getContentResolver();
        boolean automicBrightness = false;
        try {
            automicBrightness = Settings.System.getInt(resolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC;
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
        }
        return automicBrightness;
    }

    public static boolean autoBrightness(Context context, boolean flag) {
        int value = 0;
        if (flag) {
            value = Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC; //开启
        } else {
            value = Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL;//关闭
        }
        return Settings.System.putInt(context.getContentResolver(),
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                value);
    }

    public static int getScreenBrightness(Context context) {
        int nowBrightnessValue = 0;
        ContentResolver resolver = context.getContentResolver();
        try {
            nowBrightnessValue = android.provider.Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return nowBrightnessValue;
    }

    public static void saveBrightness(Context context, int brightness) {
        ContentResolver resolver = context.getContentResolver();
        Uri uri = android.provider.Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS);
        android.provider.Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, brightness);
        resolver.notifyChange(uri, null);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickLeft(iSettingItem);
        int currentValue_rotation = 0;
        byte cmdArr_rotation[] = new byte[3];
        cmdArr_rotation[0] = (byte) 0x89;
        cmdArr_rotation[1] = 0x01;

        int currentValue_speed = 0;
        byte cmdArr_speed[] = new byte[3];
        cmdArr_speed[0] = (byte) 0x8A;
        cmdArr_speed[1] = 0x01;

        if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_rotation_time))) {
            currentValue_rotation = item_rotation_time.getItemIndex();
            if (currentValue_rotation > 0) {
                item_rotation_time.setItemIndex(currentValue_rotation - 1);
                cmdArr_rotation[2] = (byte) (currentValue_rotation - 1);
                sendCmdToCan(cmdArr_rotation, cmdArr_rotation.length);
            }
            item_rotation_time.setShowValue("" + item_rotation_time.getItemIndex() * 100 + "ms");
            cmdArr_rotation = null;
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_speed_time))) {
            currentValue_speed = item_speed_time.getItemIndex();
            if (currentValue_speed > 0) {
                item_speed_time.setItemIndex(currentValue_speed - 1);
                cmdArr_speed[2] = (byte) (currentValue_speed - 1);
                sendCmdToCan(cmdArr_speed, cmdArr_speed.length);
            }
            item_speed_time.setShowValue("" + item_speed_time.getItemIndex() * 100 + "ms");
            cmdArr_speed = null;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }


    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickRight(iSettingItem);
        int currentValue_rotation = 0;
        byte cmdArr_rotation[] = new byte[3];
        cmdArr_rotation[0] = (byte) 0x89;
        cmdArr_rotation[1] = 0x01;

        int currentValue_speed = 0;
        byte cmdArr_speed[] = new byte[3];
        cmdArr_speed[0] = (byte) 0x8A;
        cmdArr_speed[1] = 0x01;

        if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_rotation_time))) {
            currentValue_rotation = item_rotation_time.getItemIndex();
            if (currentValue_rotation < 255) {
                item_rotation_time.setItemIndex(currentValue_rotation + 1);
                cmdArr_rotation[2] = (byte) (currentValue_rotation + 1);
                sendCmdToCan(cmdArr_rotation, cmdArr_rotation.length);
            }
            item_rotation_time.setShowValue("" + item_rotation_time.getItemIndex() * 100 + "ms");
            cmdArr_rotation = null;
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_speed_time))) {
            currentValue_speed = item_speed_time.getItemIndex();
            if (currentValue_speed < 255) {
                item_speed_time.setItemIndex(currentValue_speed + 1);
                cmdArr_speed[2] = (byte) (currentValue_speed + 1);
                sendCmdToCan(cmdArr_speed, cmdArr_speed.length);
            }
            item_speed_time.setShowValue("" + item_speed_time.getItemIndex() * 100 + "ms");
            cmdArr_speed = null;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void voiceStatus(int voiceStatus) {
        super.voiceStatus(voiceStatus);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_CHR_EV) {
            if (voiceStatus == 1) {
                sendStringCmd("83023101");
            } else if (voiceStatus == 0) {
                sendStringCmd("83023100");
            }
        }
    }

    @Override
    public void NaviInfoChange(Intent intent) {
        //只有20荣放/20威兰达支持/18-21凯美瑞顶配支持/
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_CHR_EV
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_18_21_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LEXUS_17NX200) {
            if (intent.getIntExtra("KEY_TYPE", 0) != 10001) {
                return;
            }
            byte[] mSendNaviRaodInfo = new byte[24];
            mSendNaviRaodInfo[0] = (byte) 0x9C;
            mSendNaviRaodInfo[1] = 0x16;
            int naviDirection = intent.getIntExtra(GuideInfoExtraKey.ICON, -1);
            mSendNaviRaodInfo[2] = (byte) getNaviDirection(naviDirection);
            mSendNaviRaodInfo[3] = 0x00;
            //当前导航路段剩余距离（到一个点的距离）
            int nextPotDistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS, 0);
            if (nextPotDistance >= 1000) {
                int kiloDistance = nextPotDistance / 100;
                mSendNaviRaodInfo[4] = (byte) (kiloDistance >> 8);
                mSendNaviRaodInfo[5] = (byte) (kiloDistance);
                mSendNaviRaodInfo[6] = 0x01;
            } else {
                mSendNaviRaodInfo[4] = (byte) ((nextPotDistance * 10) >> 8);
                mSendNaviRaodInfo[5] = (byte) (nextPotDistance * 10);
                mSendNaviRaodInfo[6] = 0x00;
            }
            String curnaviRoad = intent.getStringExtra(GuideInfoExtraKey.CUR_ROAD_NAME);
            if (curnaviRoad == null || curnaviRoad.isEmpty()) {

            } else {
                //			getString(mSendNaviRaodInfo,3,curnaviRoad);
                sendSrcCmdByCharSet(mSendNaviRaodInfo, curnaviRoad, 7, "UTF-16LE");
            }
            sendCmdToCan(mSendNaviRaodInfo, mSendNaviRaodInfo.length);
        }
    }

    private int getNaviDirection(int direction) {
        int ndirection = -1;
        switch (direction) {
            case GuideInfoExtraKey.ICON_GO_STRAIGHT_LINE:
                ndirection = 0x01;
                break;
            case GuideInfoExtraKey.ICON_LEFT_FRONT:
                ndirection = 0x02;
                break;
            case GuideInfoExtraKey.ICON_RIGHT_FRONT:
                ndirection = 0x03;
                break;
            case GuideInfoExtraKey.ICON_TURN_LEFT:
                ndirection = 0x04;
                break;
            case GuideInfoExtraKey.ICON_TURN_RIGHT:
                ndirection = 0x05;
                break;
            case GuideInfoExtraKey.ICON_LEFT_TURN_AROUNT:
                ndirection = 0x08;
                break;
            case GuideInfoExtraKey.ICON_TURN_AROUND_RIGHT:
                ndirection = 0x09;
                break;
        }
        return ndirection;
    }

    @Override
    public void voiceCtrl(int voice_key) {
        super.voiceCtrl(voice_key);
        switch (voice_key) {
            case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
                sendStringCmd("87020101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
                sendStringCmd("87020100");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
                sendStringCmd("87020301");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
                sendStringCmd("87020300");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
                sendStringCmd("87020201");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
                sendStringCmd("87020200");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
                sendStringCmd("87020501");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
                sendStringCmd("87020500");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
                sendStringCmd("87020401");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
                sendStringCmd("87020400");
                break;
            case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
                sendStringCmd("87020601");
                break;
            case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
                sendStringCmd("87020600");
                break;
            case VoiceCtrlContants.AIR_OPEN_AIR:
                sendStringCmd("87020701");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR:
                sendStringCmd("87020700");
                break;
            case VoiceCtrlContants.AIR_OPEN_AC:
                sendStringCmd("87020801");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AC:
                sendStringCmd("87020800");
                break;
            case VoiceCtrlContants.AIR_FAN_ADD:
                sendStringCmd("87020901");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC:
                sendStringCmd("87020900");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
                sendStringCmd("87020B01");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
                sendStringCmd("87020B00");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
                sendStringCmd("87020D01");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
                sendStringCmd("87020D00");
                break;
            case VoiceCtrlContants.AIR_OPEN_AUTO:
                sendStringCmd("87020F01");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AUTO:
                sendStringCmd("87020F00");
                break;
            case VoiceCtrlContants.AIR_INNER_CYCLE:
                sendStringCmd("87021000");
                break;
            case VoiceCtrlContants.AIR_OUT_CYCLE:
                sendStringCmd("87021001");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
                sendStringCmd("87021101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
                sendStringCmd("87021100");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
                sendStringCmd("87021201");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
                sendStringCmd("87021200");
                break;
            case VoiceCtrlContants.AIR_OPEN_DUAL:
                sendStringCmd("87021301");
                break;
            case VoiceCtrlContants.AIR_CLOSE_DUAL:
                sendStringCmd("87021300");
                break;
            case VoiceCtrlContants.AIR_PALL_WIND_MODE:
                sendStringCmd("87021400");
                break;
            case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
                sendStringCmd("87021401");
                break;
            case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
                sendStringCmd("87021402");
                break;
            case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
                sendStringCmd("87021403");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR_REAR:
                sendStringCmd("87021500");
                break;
            case VoiceCtrlContants.AIR_OPEN_AIR_REAR:
                sendStringCmd("87021501");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC_REAR:
                sendStringCmd("87021600");
                break;
            case VoiceCtrlContants.AIR_FAN_ADD_REAR:
                sendStringCmd("87021601");
                break;
            case VoiceCtrlContants.AIR_TEMP_DEC_REAR:
                sendStringCmd("87021800");
                break;
            case VoiceCtrlContants.AIR_TEMP_ADD_REAR:
                sendStringCmd("87021801");
                break;


        }
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            ((CanActivity) canActivity).switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_oil) {
            ((CanActivity) canActivity).switchFragment(Raise_ToyotaOilFragment.class.getName());
        } else if (imageID == R.drawable.can_power_n) {
            ((CanActivity) canActivity).switchFragment(Raise_ToyotaPowerFragment.class.getName());
        } else if (imageID == R.drawable.can_tpms) {
            ((CanActivity) canActivity).switchFragment(Raise_ToyotaTPMSFragment.class.getName());
        } else if (imageID == R.drawable.can_eq) {
            ((CanActivity) canActivity).switchFragment(Raise_ToyotaEQFragment.class.getName());
        } else if (imageID == R.drawable.can_air) {
            ((CanActivity) canActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_cd) {
            ((CanActivity) canActivity).switchFragment(Raise_ToyotaCDFragment.class.getName());
            sendStringCmd("85022004");
        } else if (imageID == R.drawable.can_screen) {
            ((CanActivity) canActivity).switchFragment(Raise_ToyotaScreenFragment.class.getName());
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
    }

    //原车控制切换
    ISettingItem item_src = new SettingItem();
    String str_src[][] = {
            {"AM", "Disc", getStr(R.string.post_installed_host), "FM", "FM2",},
            {"", "", "", "", ""}};


    private void changeSrc(int index) {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN) {
            return;
        }
        byte[] pData = new byte[4];
        pData[0] = (byte) 0x85;
        pData[1] = (byte) 0x02;
        pData[2] = (byte) 0x20;
        pData[3] = (byte) (index + 3);
        sendCmdToCan(pData, pData.length);
    }
}
