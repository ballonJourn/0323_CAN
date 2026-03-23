package com.hcn.autocan.bnr.Toyota;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Locale;


import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarUpdateAndInit;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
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
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaCDFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaEQFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaOilFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaPowerFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaScreenFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaTPMSFragment;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.LogUtil;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.common.*;

import static android.carsource.McuConstant.*;
/**
 * 2018-09-30
 */
public class Decoder_bnr_Toyota extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "raise Toyota-->";
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    CanRadarVedioWindow_360camera_toyota mCanRadarVedioWindow_360camera;
    ToyotaRadarUpdateAndInit mToyotaRadarUpdateAndInit;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    SharedPreferencesUtil mSharedPreferencesUtil = null;
    HandlerThread mHandlerThread = null;
    Handler mloopHandler = null;
    private static final int MS_CAMERA_TOUCH_UP = 1;
    private static final int MS_CAMERA_TOUCH_DOWN = 2;
    private static final int MS_CAMERA_TOUCH_DOWN_ing = 3;
    private static final int MS_SEND_CAR = 4;
    private static final int MS_ReqSWC = 5;
    int mCameraX = 0;
    int mCameraY = 0;
    int mCameraUpDown = 0;
    int mHaveRightVedio = 0;
    private CanbusData_Raise_Toyota mCanbusData;

    int[] AIR_INVISIBLE_ID = {R.id.air_set_ion, R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down, R.id.air_set_ac_max,
            R.id.air_set_wind_down, R.id.air_set_wind_mode,
            R.id.air_set_wind_up, R.id.air_set_wind_palle,
            R.id.air_set_steer};

    int[] VISIBLE_ID = {
            R.id.air_set_right_heat, R.id.air_set_left_heat,
            R.id.air_set_air_off_on, R.id.air_set_dual, R.id.air_set_auto,
            R.id.air_set_ac, R.id.air_set_max_front, R.id.air_set_fornt_heat,
            R.id.air_set_back_heat, R.id.air_set_rear, R.id.air_set_filter,
            R.id.air_set_wind_mode,
    };

    //07~15老兰顶配
    int[] VISIBLE_ID_2 = {
            R.id.air_set_right_heat, R.id.air_set_left_heat,
            R.id.air_set_air_off_on, R.id.air_set_wind_mode_left,
            R.id.air_set_dual, R.id.air_set_auto, R.id.air_set_wind_mode_right,
            R.id.air_set_ac, R.id.air_set_max_front, R.id.air_set_fornt_heat,
            R.id.air_set_back_heat, R.id.air_set_rear, R.id.air_set_filter,
            R.id.air_set_wind_up_down
    };
    //丰田坦途
    int[] VISIBLE_ID_3 = {
            R.id.air_set_left_chair_wind, R.id.air_set_right_chair_wind,
            R.id.air_set_right_heat, R.id.air_set_left_heat,
            R.id.air_set_air_off_on, R.id.air_set_dual, R.id.air_set_auto,
            R.id.air_set_ac, R.id.air_set_max_front, R.id.air_set_fornt_heat,
            R.id.air_set_back_heat, R.id.air_set_rear, R.id.air_set_filter,
            R.id.air_set_wind_mode,
    };
    //丰田凯美瑞
    int[] VISIBLE_ID_4 = {
            R.id.air_set_right_heat, R.id.air_set_left_heat,
            R.id.air_set_air_off_on, R.id.air_set_dual, R.id.air_set_auto,
            R.id.air_set_ac, R.id.air_set_max_front, R.id.air_set_fornt_heat,
            R.id.air_set_back_heat, R.id.air_set_rear, R.id.air_set_filter,
            R.id.air_set_wind_mode, R.id.air_set_nanoe
    };

    int[] AIR_REAR_INVISIBLE_ID = {R.id.air_set_dual_rear, R.id.air_set_auto_rear, R.id.air_set_ac_rear,
            R.id.air_set_wind_palle_rear, R.id.air_set_wind_up_rear, R.id.air_set_wind_down_rear,
            R.id.air_set_wind_pall_down_rear, R.id.air_set_wind_up_down_rear,
            R.id.air_set_fornt_heat_rear, R.id.air_set_back_heat_rear,
            R.id.air_set_left_heat_rear, R.id.air_set_left_chair_wind_rear,
            R.id.air_set_cycle_btn_rear, R.id.air_set_right_chair_wind_rear,
            R.id.air_set_right_heat_rear, R.id.air_set_wind_mode_rear};

    int[] REAR_VISIBLE_ID = {R.id.air_set_front,
            R.id.air_set_air_lock_rear, R.id.air_set_air_off_on_rear
    };

    int[][] Menu = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_power_n, R.string.main_power},
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_screen, R.string.can_screen}};

    int[][] Menu_PRADO = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_air, R.string.main_carAir}};
    int[][] Menu_PRADO_T = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_screen, R.string.can_screen}};

    public int[][] getMainMenuItemData() {

        if (AutoCanBusType.eCBT_BNR_TOYOTA_20 == CanApp
                .getCanBusType()
                || AutoCanBusType.eCBT_BNR_TOYOTA_12 == CanApp
                .getCanBusType()
                || AutoCanBusType.eCBT_BNR_TOYOTA_14 == CanApp
                .getCanBusType()
                || AutoCanBusType.eCBT_BNR_TOYOTA_04 == CanApp
                .getCanBusType()
                || AutoCanBusType.eCBT_BNR_TOYOTA_05 == CanApp
                .getCanBusType()
                || AutoCanBusType.eCBT_BNR_TOYOTA_19 == CanApp
                .getCanBusType()
                || AutoCanBusType.eCBT_BNR_TOYOTA_01 == CanApp
                .getCanBusType()) {
            // Menu[4][0] = 0;
            Menu[6][0] = 0;
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_04 == CanApp
                .getCanBusType()
                || AutoCanBusType.eCBT_BNR_TOYOTA_18 == CanApp
                .getCanBusType()
        ) {
            return Menu_PRADO;
        }
        return Menu;
    }

    public Decoder_bnr_Toyota(Context mContext) {
        super(mContext);
        if (mCanRadarVedioWindow_360camera == null && CanApp.getCanBusType() != AutoCanBusType.eCBT_BNR_TOYOTA_20) {
            mCanRadarVedioWindow_360camera = new CanRadarVedioWindow_360camera_toyota();
            mToyotaRadarUpdateAndInit = new ToyotaRadarUpdateAndInit();
        }
        air_obj = new AIR();
        air_obj_rear = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_19) {

            air_obj.setVisibleID(VISIBLE_ID_2);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_15
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_16) {

            air_obj.setVisibleID(VISIBLE_ID_3);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_01
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_02
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_05
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_20) {

            air_obj.setVisibleID(VISIBLE_ID_4);
        } else {
            air_obj.setVisibleID(VISIBLE_ID);
        }
        air_obj.setInvisibleID_REAR(AIR_REAR_INVISIBLE_ID);
        air_obj.setVisibleID_REAR(REAR_VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                air_obj_rear);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
                this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mRadarVedioView.setRadarUpdate(mToyotaRadarUpdateAndInit);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_20) {
            mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
                //竖屏Y 260->780  X 0->768
                @Override
                public void OnTouch(View v, MotionEvent event) {
                    mCameraX = (int) event.getX();

                    if (Util.isPort()) {
                        int temp = (int) event.getY();
                        if (temp < 260) {
                            temp = 260;
                        }
                        if (temp > 780) {
                            temp = 780;
                        }
                        mCameraY = temp - 260;
                    } else {
                        mCameraY = (int) event.getY();
                    }
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        mCameraUpDown = 0;
                        if (mloopHandler.hasMessages(MS_CAMERA_TOUCH_DOWN_ing)) {
                            mloopHandler.removeMessages(MS_CAMERA_TOUCH_DOWN_ing);
                        }
                        if (mloopHandler.hasMessages(MS_CAMERA_TOUCH_UP)) {
                            mloopHandler.removeMessages(MS_CAMERA_TOUCH_UP);
                        }
                        mloopHandler.sendEmptyMessage(MS_CAMERA_TOUCH_UP);

                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        mCameraUpDown = 1;
                        if (mloopHandler.hasMessages(MS_CAMERA_TOUCH_DOWN_ing)) {
                            mloopHandler.removeMessages(MS_CAMERA_TOUCH_DOWN_ing);
                        }
                        if (mloopHandler.hasMessages(MS_CAMERA_TOUCH_UP)) {
                            mloopHandler.removeMessages(MS_CAMERA_TOUCH_UP);
                        }
                        mloopHandler.sendEmptyMessage(MS_CAMERA_TOUCH_DOWN);
                    }
                }
            });
            mRadarVedioView.SetRadarDisplay(2, true);

        }


        mHandlerThread = new HandlerThread("quanjian");
        mHandlerThread.start();
        mloopHandler = new Handler(mHandlerThread.getLooper()) {
            private byte[] mdata = new byte[5];


            public void handleMessage(Message msg) {
                if (msg.what == MS_CAMERA_TOUCH_UP || msg.what == MS_CAMERA_TOUCH_DOWN ||
                        msg.what == MS_CAMERA_TOUCH_DOWN_ing) {
                    mdata[0] = (byte) 0x85;
                    mdata[1] = (byte) 0x03;
                    if (Util.isPort()) {
                        mdata[2] = (byte) (mCameraY / 520.0f * 255);
                        mdata[3] = (byte) (mCameraX / 768.0f * 255);
                    } else {
                        mdata[2] = (byte) (mCameraY / 600.0f * 255);
                        mdata[3] = (byte) (mCameraX / 1024.0f * 255);
                    }
                }
                switch (msg.what) {
                    case MS_CAMERA_TOUCH_UP:
                        if (mbackCarStatus == START) {
                            mdata[4] = 0;
                            sendCmdToCan(mdata, mdata.length);
                            if (mloopHandler.hasMessages(MS_CAMERA_TOUCH_UP)) {
                                mloopHandler.removeMessages(MS_CAMERA_TOUCH_UP);
                            }
                            mloopHandler.sendEmptyMessageDelayed(MS_CAMERA_TOUCH_UP, 1000);
                        } else if (mbackCarStatus == STOP) {
                            mCameraUpDown = 0;
                            mCameraY = 0;
                            mCameraX = 0;
                        }
                        break;
                    case MS_CAMERA_TOUCH_DOWN:
                        if (mbackCarStatus == START) {
                            mdata[4] = 1;
                            sendCmdToCan(mdata, mdata.length);
                            mloopHandler.sendEmptyMessageDelayed(MS_CAMERA_TOUCH_DOWN_ing, 100);
                        } else if (mbackCarStatus == STOP) {
                            mCameraUpDown = 0;
                            mCameraY = 0;
                            mCameraX = 0;
                        }
                        break;
                    case MS_CAMERA_TOUCH_DOWN_ing:
                        if (mCameraUpDown == 1 && mbackCarStatus == START) {
                            mdata[4] = 2;
                            sendCmdToCan(mdata, mdata.length);
                            mloopHandler.sendEmptyMessageDelayed(MS_CAMERA_TOUCH_DOWN_ing, 100);
                        } else if (mbackCarStatus == STOP) {
                            mCameraUpDown = 0;
                            mCameraY = 0;
                            mCameraX = 0;
                        }
                        break;
                    case MS_SEND_CAR:
                        SendCarType();
                        break;
                    case MS_ReqSWC:
                        //SendReqSwc();
                        break;
                    default:
                        break;
                }
            }
        };

        if (mloopHandler != null) {
            mloopHandler.removeMessages(MS_SEND_CAR);
            mloopHandler.sendEmptyMessageDelayed(MS_SEND_CAR, 3000);
        }

        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanbusData_Raise_Toyota();
        }
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();
    }

    @Override
    public void RequestData() {
        sendStringCmd("810101"); // connect cmd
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

    private byte[] carinfoswc = null;
    private byte[] airArr = null;
    private byte[] airArr2 = null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        size = pData.length;
        switch (pData[0]) {
            case 0x20:
                if (!Util.checkDiff(pData, carinfoswc, pData[1], 2)) {
                    return false;
                }
                ReadSWCInfo(pData, size);
                carinfoswc = pData;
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
                ReadSettingInfo(pData, size);
                break;
            case 0x27:
                ReadOilInfo(pData, size);
                break;
            case 0x28:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }

                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x29:
                ReadAngleInfo(pData, size);
                break;
            case (byte) 0x30:
                updateVersionInfo(mCanbusData, pData, size);
                break;
            case (byte) 0x31:
                ReadEQValueInfo(pData, size);
                break;
            case (byte) 0x32:
                ReadEQCTRLInfo(pData, size);
                break;
            case 0x1F:
                ReadPowerInfo(pData, size);
                break;
            case 0x1D:
            case 0x1E:
                ReadRadarInfo(pData, size);
                break;
            case 0x35:
                if (!Util.checkDiff(pData, airArr2, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo2(pData, size);
                airArr2 = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;

//		case (byte) 0x61:
//		case (byte) 0x62:
//			doCDInfo(pData, size);
//			break;
            case 0x52:
                if (mHaveRightVedio == 0) {
                    break;
                }
                if (Util.getData(pData[2], 7) == 1) {
                    mCanbusData.setRightVideo(1);
                    handleRightVideo(true);
                } else {
                    mCanbusData.setRightVideo(0);
                    handleRightVideo(false);
                }
                break;
            case (byte) 0x66:
                doScreenInfo(pData, size);
                break;
        }
        return false;
    }

    private void ReadSettingInfo(byte[] pData, int size) {
        if (pData[0] == 0x26) {

            item_DayTime_Running_light.setItemIndex(Util.getData(pData[2], 7));
            item_HeadLamps_On_Sensitivity.setItemIndex(Util.getData(pData[2],
                    4, 6));
            item_HeadLamps_Auto_Off_Timer.setItemIndex(Util.getData(pData[2],
                    0, 1));
            item_Inside_Light_Off_Time.setItemIndex(Util
                    .getData(pData[2], 2, 3));

            item_Auto_Lock_By_Speed.setItemIndex(Util.getData(pData[3], 7));
            item_Auto_Lock_By_Shift_FromP.setItemIndex(Util
                    .getData(pData[3], 6));
            item_Auto_Unlock_By_Shift_ToP.setItemIndex(Util
                    .getData(pData[3], 5));
            item_Remote_2Press_Unlock.setItemIndex(Util.getData(pData[3], 4));

            item_Lock_Unlock_Feedback_Tone.setItemIndex(Util.getData(pData[3],
                    0, 2));

            item_Key_2Press_Unlock.setItemIndex(Util.getData(pData[4], 7));
            item_Driver_Side_Door_Open_Unlock.setItemIndex(Util.getData(
                    pData[4], 6));
            item_Smart_Door_Unlock.setItemIndex(Util.getData(pData[4], 5));
            item_SmartLock_OneKeyStart.setItemIndex(Util.getData(pData[4], 4));
            item_Lock_Unlock_Light_Feedback.setItemIndex(Util.getData(pData[4],
                    3));
            item_ElectricityDoor.setItemIndex(Util.getData(pData[4], 0, 2));

            item_AirWithAutoKey.setItemIndex(Util.getData(pData[5], 7));
            item_RecycleWithAutoKey.setItemIndex(Util.getData(pData[5], 6));
            item_AutoRelockTimer.setItemIndex(Util.getData(pData[5], 0, 1));
            item_CameraSetting.setItemIndex(Util.getData(pData[5], 2, 3));
            if (Util.getData(pData[6], 0, 1) >= 2) {
                item_Convenient_Service.setItemIndex(2);
            } else {
                item_Convenient_Service.setItemIndex(Util.getData(pData[6], 0, 1));
            }

            item_Adjustment_of_steering_column_movement.setItemIndex(Util.getData(pData[7], 0, 2));
        }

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

//		if (mCanbusData.m_bSoundSwitch != (byte) Util.getData(pData[6], 0, 0)) {
//			mCanbusData.m_bSoundSwitch = (byte) Util.getData(pData[6], 0, 0);
//		}

        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[0]);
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

    private void ReadSWCInfo(byte[] pData, int size) {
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
//				item_ScreenOilUnit.setItemIndex(pData[2]);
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

        mCanbusData.mEVMode = Util.getData(pData[4], 1);
        mCanbusData.mECOMode = Util.getData(pData[4], 0);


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
            if (Util.getData(pData[6], 7, 7) == 0) {
                mRadarVedioView.SetRadarDisplay(2, true);
            } else {
                if (AutoCanBusType.eCBT_BNR_TOYOTA_20 == CanApp.getCanBusType()
                        || mCanbusData.m_bHaveAVM == 1) {
                    mRadarVedioView.SetRadarDisplay(2, true);

                } else {
                    mRadarVedioView.SetRadarDisplay(0, true);
                }

            }
            item_RadarDistance.setItemIndex(Util.getData(pData[6], 6, 6));
            item_RadarFrontDistance.setItemIndex(Util.getData(pData[6], 4, 4));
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
    float old_outdoor_data = 0;
    int temp_unit = 0;
    float step = 0.5f;

    private void ReadAirInfo(byte[] pData, int size) {
        LogUtil.i(TAG, "ReadAirInfo");
        air_obj.airPower(Util.getData(pData[2], 7, 7));
        // air_obj.ACMax(Util.getData(pData[2],5,5));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        // air_obj.Sync(Util.getData(pData[2], 4, 4));

        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }

        air_obj.setNanoe(Util.getData(pData[2], 4, 4));
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.maxFront(Util.getData(pData[2], 1, 1));

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_19 && pData[1] >= 0x0A) {
            if (Util.getData(pData[11], 4) == 1) {
                air_obj.windMode(MyContants.WM_UP_DOWN);
                air_obj.setWindModeRight(MyContants.WM_UP_DOWN);
            } else {
                if (Util.getData(pData[11], 0, 1) == 0) {
                    air_obj.windMode(MyContants.WM_NULL);
                } else if (Util.getData(pData[11], 0, 1) == 1) {
                    air_obj.windMode(MyContants.WM_PARALLEL);
                } else if (Util.getData(pData[11], 0, 1) == 2) {
                    air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
                } else if (Util.getData(pData[11], 0, 1) == 2) {
                    air_obj.windMode(MyContants.WM_DOWN);
                }

                if (Util.getData(pData[11], 2, 3) == 0) {
                    air_obj.setWindModeRight(MyContants.WM_NULL);
                } else if (Util.getData(pData[11], 2, 3) == 1) {
                    air_obj.setWindModeRight(MyContants.WM_PARALLEL);
                } else if (Util.getData(pData[11], 2, 3) == 2) {
                    air_obj.setWindModeRight(MyContants.WM_PARALLEL_DOWN);
                } else if (Util.getData(pData[11], 2, 3) == 2) {
                    air_obj.setWindModeRight(MyContants.WM_DOWN);
                }
            }
        } else {
            air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        }

        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));
        temp_unit = Util.getData(pData[6], 0, 0); // 0 摄氏度 1 华氏度

        air_obj.setLeftTemp(getTemp(pData[4]));
        air_obj.setRightTemp(getTemp(pData[5]));

        air_obj.setFilter(Util.getData(pData[6], 7));
        air_obj.rearDisFog(Util.getData(pData[6], 6));
        air_obj.frontDisFog(Util.getData(pData[6], 5));
        air_obj.setEcon(Util.getData(pData[6], 4, 4));

        if (1 == Util.getData(pData[6], 3, 3)) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }

        float outdoorData = Util.get1byteToShort(pData[7]) * step - 40;

        if (outdoorData != old_outdoor_data) {
            mCanbusData.outdoortemp = getOutsideTemp(pData[7]);
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[0]);
            old_outdoor_data = outdoorData;
            return;
        }
        boolean isRearChang = false;

        if (air_obj_rear.getLockRear() != Util.getData(pData[6], 2)) {
            air_obj_rear.LockRear(Util.getData(pData[6], 2));
            isRearChang = true;
            LogUtil.i(TAG, "ReadAirInfo isRearChang true 1");
        }

        if (air_obj_rear.getDual() != Util.getData(pData[6], 1)) {
            air_obj_rear.dual(Util.getData(pData[6], 1));
            isRearChang = true;
            LogUtil.i(TAG, "ReadAirInfo isRearChang true 2");
        }

        if (pData[1] >= 0x0a) {
            if (airArr[11] != pData[11]) {
                isRearChang = false;
            }
            air_obj_rear.airPower(Util.getData(pData[9], 7));
            air_obj_rear.windLevelMax(7);
            air_obj_rear.windLevel(Util.getData(pData[9], 0, 3));
            air_obj_rear.setRightTemp(getTemp(pData[10]));
        }
        if (pData[1] >= 0x08) {
            air_obj_rear.setLeftTemp(getTemp(pData[8]));
        }

        LogUtil.i(TAG, "ReadAirInfo isRearChang:" + isRearChang);

        if (isRearChang) {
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

        } else {
            if (Util.isPort()) {
                if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
                        && CanApp.air_show) {
                    if (mAirView_rear.getShow()) {
                        mAirView_rear.HideMsg();
                    }
                    mAirView.Refresh();
                } else {
                    if (mAirView.getShow()) {
                        mAirView.HideMsg();
                    }
                }
            } else {
                if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                        && CanApp.air_show) {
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
        }

    }

    private void ReadAirInfo2(byte[] pData, int size) {
        air_obj.leftChairHeat(Util.getData(pData[2], 0, 3));
        air_obj.leftChairWind(Util.getData(pData[2], 4, 7));
        air_obj.rightChairHeat(Util.getData(pData[3], 0, 3));
        air_obj.rightChairWind(Util.getData(pData[3], 4, 7));
        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
            mAirView.Refresh();
        }
    }

    private String getTemp(byte data) {
        String tmpString = " ";
        if (temp_unit == 0) {
            if ((data & 0xFF) == 0x00) {
                tmpString = "LOW";
            } else if ((data & 0xFF) == 0x1F) {
                tmpString = "HI";
            } else {
                float Temp = 0;
                if (Util.get1byteToShort(data) >= 0x21 &&
                        Util.get1byteToShort(data) <= 0x26) {
                    Temp = Util.get1byteToShort(data) * 0.5f - 1.5f;
                    tmpString = String.format("%.1f", Temp) + "℃";
                } else if (Util.get1byteToShort(data) >= 0x01 && Util.get1byteToShort(data) <= 0x1D) {
                    Temp = (float) (17.5 + Util.get1byteToShort(data)
                            * 0.5f);
                    tmpString = String.format("%.1f", Temp) + "℃";
                }

            }
        } else {
            int Temp = 0;
            if ((data & 0xFF) == 0x00) {
                tmpString = "LOW";
            } else if ((data & 0xFF) == 0x1F) {
                tmpString = "HI";
            } else {
                if (Util.get1byteToShort(data) >= 0x21 &&
                        Util.get1byteToShort(data) <= 0x26) {
                    Temp = Util.get1byteToShort(data) + 23;
                    tmpString = String.format("%d", Temp) + mServiceContext.getString(R.string.Fahrenheit);
                } else if (Util.get1byteToShort(data) >= 0x01 && Util.get1byteToShort(data) <= 0x1D) {
                    Temp = (Util.get1byteToShort(data) + 64);
                    tmpString = String.format("%d", Temp) + mServiceContext.getString(R.string.Fahrenheit);
                }
            }
        }
        return tmpString;
    }

    private String getOutsideTemp(byte data) {
        String tmpString = " ";

        float Temp = 0;
        if (Util.get1byteToShort(data) >= 0x0 &&
                Util.get1byteToShort(data) <= 0xB4) {
            Temp = Util.get1byteToShort(data) * 0.5f - 40f;
        }
        if (temp_unit == 0) {
            tmpString = String.format("%.1f", Temp) + mServiceContext.getString(R.string.Centigrade);
        } else {
            tmpString = String.format("%.1f", ((Temp * 1.8f) + 32f)) + mServiceContext.getString(R.string.Fahrenheit);
        }
        return tmpString;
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
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
            case 0x83:
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
            case 0x88:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x09:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
//		case 0x0B:
//			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
//			break;
            case 0x86:// 上
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
                break;
            case 0x85:// 下
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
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
            case 0x20:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x24:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x25:
            case 0x26:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x30:
                dealAirSet();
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
        super.handleSWCLongPress();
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
        return CanApp.GetInstance().getApplicationContext().getResources()
                .getString(str_id);
    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     *
     * @param pData
     */
    private void ReadAngleInfo(byte[] pData, int size) {
        if (mCanbusData.m_bHaveAVM == 0x01) {// 有全景不显示雷达
            CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
            return;
        }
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

        if (mCanbusData.m_bHaveAVM == 1) {
            if (mCanbusData.m_bInAVM == 1) {
                handle360Video(true);
            } else {
                handle360Video(false);
            }
        }
        mCanbusData.m_bPAPower = (byte) Util.getData(pData[2], 6);
        if (Util.getData(pData[2], 6) == 0x01) {
            Menu[4][0] = R.drawable.can_eq;
        } else {
            Menu[4][0] = 0;
        }
        if (mCanbusData.m_bMute != (byte) Util.getData(pData[2], 7, 7)) {
            mCanbusData.m_bMute = (byte) Util.getData(pData[2], 7, 7);
            mCanbusData.setRefreshType(CanBaseData.CanEQType);
            NotifyUI(mCanbusData, pData[0]);
        }

        if (mCanbusData.m_bHaveAVM == 0x01) {// 有全景不显示雷达
            if (mRadarVedioView != null)
                mRadarVedioView.SetRadarDisplay(2, true);
        } else {
            if (mRadarVedioView != null)
                mRadarVedioView.SetRadarDisplay(0, true);
        }
    }

    private void doScreenInfo(byte[] pData, int size) {
        mCanbusData.screen_status = pData[2];
        mCanbusData.screen_media_status = Util.getData(pData[3], 4, 7);
        mCanbusData.screen_errStatus = Util.getData(pData[3], 0, 3);
        mCanbusData.screen_power = Util.getData(pData[4], 7);
        mCanbusData.screen_lock = Util.getData(pData[4], 6);
        mCanbusData.setRefreshType(CanBaseData.CanScreen);
        NotifyUI(mCanbusData, pData[0]);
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
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                             int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                             String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub

    }

    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub

    }


    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);
    }

    @Override
    public boolean RadioInfo() {
        return false;
    }

    private boolean curMute = false;

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        if (curMute != isMute) {
            curMute = isMute;
            if (curMute) {
                SendData(0x84, 0x0a, 1);
            } else {
                SendData(0x84, 0x0a, 0);
            }
        }
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        //横竖屏都使用dealPortAir
//		if (Util.isPort()) {
        return dealPortAir(v, event);
//		}
		/*
		byte dataAir[] = new byte[7];
		dataAir[0] = (byte) 0xC7;
		dataAir[1] = (byte) 0x05;
		switch (v.getId()) {
		case R.id.air_set_air_off_on:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[2] = (byte) (dataAir[2] | 0x80);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[2] = (byte) (dataAir[2] & 0x7F);
			}
			break;

		case R.id.air_set_ac:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[2] = (byte) (dataAir[2] & 0xFD);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[2] = (byte) (dataAir[2] | 0x02);
			}
			break;

		case R.id.air_set_auto:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[2] = (byte) (dataAir[2] & 0xDF);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[2] = (byte) (dataAir[2] | 0x20);
			}
			break;
		case R.id.air_set_mode:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[2] = (byte) (dataAir[2] & 0xBF);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[2] = (byte) (dataAir[2] | 0x40);
			}
			break;
		case R.id.air_set_dual:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[3] = (byte) (dataAir[3] & 0xF7);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[3] = (byte) (dataAir[3] | 0x08);
			}
			break;

		case R.id.air_set_fornt_heat:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[2] = (byte) (dataAir[2] & 0xEF);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[2] = (byte) (dataAir[2] | 0x10);
			}
			break;
		case R.id.air_set_back_heat:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[3] = (byte) (dataAir[3] & 0xFB);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[3] = (byte) (dataAir[3] | 0x04);
			}
			break;
		case R.id.air_set_cycle_btn:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				dataAir[4] = (byte) (dataAir[4] & 0xFE);
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				dataAir[4] = (byte) (dataAir[4] | 0x01);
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
		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(dataAir, dataAir.length);
			dataAir = null;
		}

		return super.callBackOnTouch(v, event);
		*/
    }

    public boolean dealPortAir(View v, MotionEvent event) {
        LogUtil.i(TAG, "id:" + v.getId());
        byte cmdByte[] = new byte[4];
        cmdByte[0] = (byte) 0xE0;
        cmdByte[1] = (byte) 0x02;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                cmdByte[2] = 0x01;
                break;
            case R.id.air_set_ac:
                cmdByte[2] = 0x17;
                break;
            case R.id.air_set_auto:
                cmdByte[2] = 0x15;
                break;
            case R.id.air_set_dual:
                cmdByte[2] = 0x10;
                break;
            case R.id.air_set_left_heat:
                cmdByte[2] = 0x0B;
                break;
            case R.id.air_set_right_heat:
                cmdByte[2] = 0x0D;
                break;
            case R.id.air_set_fornt_heat:
                cmdByte[2] = 0x48;
                break;
            case R.id.air_set_back_heat:
                cmdByte[2] = 0x14;
                break;
            case R.id.air_set_wind_mode:
                cmdByte[2] = 0x08;
                break;
            case R.id.air_set_cycle_btn:
                cmdByte[2] = 0x19;
                break;
            case R.id.air_set_wind_mode_right:
                cmdByte[2] = 0x45;
                break;
            case R.id.air_set_wind_mode_left:
                cmdByte[2] = 0x43;
                break;
            case R.id.air_set_fan_add:
                cmdByte[2] = 0x0A;
                break;
            case R.id.air_set_fan_dec:
                cmdByte[2] = 0x09;
                break;
            case R.id.air_set_left_t_add:
                cmdByte[2] = 0x03;
                break;
            case R.id.air_set_left_t_dec:
                cmdByte[2] = 0x02;
                break;
            case R.id.air_set_right_t_add:
                cmdByte[2] = 0x05;
                break;
            case R.id.air_set_right_t_dec:
                cmdByte[2] = 0x04;
                break;
            case R.id.air_set_left_chair_wind:
                cmdByte[2] = 0x0c;
                break;
            case R.id.air_set_right_chair_wind:
                cmdByte[2] = 0x0e;
                break;
            case R.id.air_set_max_front:
                cmdByte[2] = 0x13;
                break;
            case R.id.air_set_rear:
                cmdByte[2] = 0x04;
                break;
            case R.id.air_set_filter:
                cmdByte[2] = 0x20;
                break;
            case R.id.air_set_nanoe:
                cmdByte[2] = 0x21;
                break;
            case R.id.air_set_air_lock_rear:
                cmdByte[2] = 0x2a;
                break;
            case R.id.air_set_air_off_on_rear:
                cmdByte[2] = 0x2c;
                break;
            case R.id.air_set_left_t_add_rear:
                cmdByte[2] = 0x27;
                break;
            case R.id.air_set_left_t_dec_rear:
                cmdByte[2] = 0x26;
                break;
            case R.id.air_set_right_t_add_rear:
                cmdByte[2] = 0x42;
                break;
            case R.id.air_set_right_t_dec_rear:
                cmdByte[2] = 0x41;
                break;
            case R.id.air_set_fan_dec_rear:
                cmdByte[2] = 0x28;
                break;
            case R.id.air_set_fan_add_rear:
                cmdByte[2] = 0x29;
                break;
            case R.id.air_set_mod_dialog_add:
                cmdByte[2] = 0x8;
                break;
            case R.id.air_set_mod_dialog_dec:
                cmdByte[2] = 0x7;
                break;
            case R.id.air_set_wind_up_down:
                cmdByte[2] = 0x44;
                break;

        }

        if (event.getAction() == MotionEvent.ACTION_UP) {
            cmdByte[3] = 0x00;
        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
            cmdByte[3] = 0x01;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }

        return super.callBackOnTouch(v, event);
    }

    public void languageChang(int language) {
        byte[] data = new byte[4];
        data[0] = (byte) 0x83;
        data[1] = (byte) 0x02;
        data[2] = 0x24;
        if (languageEn == language) {
            data[3] = 0x01;
        } else {
            data[3] = 0x00;
        }
        sendCmdToCan(data, 4);
    }

    ;

    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        // acc 上电时，发送时间信息。
        if (AccOn == 1) {
            int id = languageCH;
            String language = Locale.getDefault().getLanguage();
            String country = Locale.getDefault().getCountry();
            if (language.compareTo("zh") == 0) {
                if (country.compareTo("TW") == 0) {
                    id = languageTW;
                } else {
                    id = languageCH;
                }
            } else {
                id = languageEn;
            }
            languageChang(id);
        }
    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        // sendTimeInfo();
    }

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
    ISettingItem item_AutoRelockTimer = new SettingItem();
    ISettingItem item_RadarVolume = new SettingItem();
    ISettingItem item_RadarDisplay = new SettingItem();
    ISettingItem item_RadarDistance = new SettingItem();
    ISettingItem item_RadarFrontDistance = new SettingItem();
    ISettingItem item_ScreenColor = new SettingItem();
    //	ISettingItem item_ScreenOilUnit = new SettingItem();
    ISettingItem item_PanoramaSetting = new SettingItem();
    ISettingItem item_CameraSetting = new SettingItem();
    ISettingItem item_ElectricityDoor = new SettingItem();
    ISettingItem item_Convenient_Service = new SettingItem();
    ISettingItem item_CarLanguage = new SettingItem();
    ISettingItem item_Adjustment_of_steering_column_movement = new SettingItem();

    //	ISettingItem item_Exterior_Light_Off_Time = new SettingItem();
//	ISettingItem item_TACHOMETER_SET = new SettingItem();
    // 右视开关
    ISettingItem item_right_vedio = new SettingItem();

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    private void initSetting() {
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
                .setItemTitle(getStr(R.string.E_HeadLamps_on));
        String str_mirror_keep[][] = {
                {getStr(R.string.zero), getStr(R.string.minute_oil_1),
                        getStr(R.string.minute_oil_2),
                        getStr(R.string.minute_oil_3),
                        getStr(R.string.minute_oil_4),},
                {"83020600", "83020601", "83020602", "83020603", "83020604"}};
        item_HeadLamps_On_Sensitivity.setItemDialogStr(str_mirror_keep);

        item_HeadLamps_Auto_Off_Timer
                .setItemTitle(getStr(R.string.E_HeadLamps_Auto_off));
        String headLamps_Auto_Off_Timer[][] = {
                {getStr(R.string.OFF), getStr(R.string.Peugeot_30seconds),
                        getStr(R.string.Peugeot_60seconds),
                        getStr(R.string.honda_90seconds),},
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

        item_AutoRelockTimer.setItemTitle(getStr(R.string.E_AutoRelock));
        String autoRelockTimer[][] = {
                {getStr(R.string.OFF), getStr(R.string.Peugeot_30seconds),
                        getStr(R.string.Peugeot_60seconds),
                        getStr(R.string.HDF1_90s)},
                {"83021400", "83021401", "83021402", "83021403"}};
        item_AutoRelockTimer.setItemDialogStr(autoRelockTimer);

        item_RadarVolume.setItemTitle(getStr(R.string.ParkAssistVol));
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

        item_RadarDistance.setItemTitle(getStr(R.string.RadarDistance));
        String radarDistance[][] = {
                {getStr(R.string.near), getStr(R.string.far)},
                {"83021700", "83021701"}};
        item_RadarDistance.setItemDialogStr(radarDistance);

        item_RadarFrontDistance
                .setItemTitle(getStr(R.string.RadarFrontDistance));
        String radarFrontDistance[][] = {
                {getStr(R.string.near), getStr(R.string.far)},
                {"83021800", "83021801"}};
        item_RadarFrontDistance.setItemDialogStr(radarFrontDistance);

//		item_ScreenColor.setItemTitle(getStr(R.string.DisplayColor));
//		String screenColor[][] = {
//				{ getStr(R.string.ClearBlue), getStr(R.string.ClearTurquoise),
//						getStr(R.string.DeepOrange),
//						getStr(R.string.RadiantOrange) },
//				{ "83021800", "83021801", "83021802", "83021803" } };
//		item_ScreenColor.setItemDialogStr(screenColor);
//		item_ScreenColor.setItemType(MyContants.SETTING_NO_DIALOG);
/*
		item_ScreenOilUnit.setItemTitle(getStr(R.string.Peugeot_OilUnit));
		String screenOilUnit[][] = {
				{ getStr(R.string.raise_oil_unit_mgp), getStr(R.string.kmL),
						getStr(R.string.L100km) },
				{ "83022400", "83022401", "83022402" } };
		item_ScreenOilUnit.setItemDialogStr(screenOilUnit);
*/
        item_CameraSetting.setItemTitle(getStr(R.string.reverse_trajectory));
        String cameraSetting[][] = {
                {getStr(R.string.reverse_trajectory_1),
                        getStr(R.string.reverse_trajectory_2),
                        getStr(R.string.reverse_trajectory_3)},
                {"83022200", "83022201", "83022202"}};
        item_CameraSetting.setItemDialogStr(cameraSetting);

//		item_PanoramaSetting.setItemTitle(getStr(R.string.panorama_trajectory));
//		String panorama[][] = {
//				{ getStr(R.string.panorama_trajectory_1),
//						getStr(R.string.panorama_trajectory_2),
//						getStr(R.string.panorama_trajectory_3),
//						getStr(R.string.panorama_trajectory_4),
//						getStr(R.string.panorama_trajectory_5),
//						getStr(R.string.panorama_trajectory_6),
//						getStr(R.string.panorama_trajectory_7) },
//				{ "83022100", "83022101", "83022102", "83022103", "83022104",
//						"83022105", "83022106" } };
//		item_PanoramaSetting.setItemDialogStr(panorama);

        item_ElectricityDoor.setItemTitle(getStr(R.string.E_AUTOTrunk));
        String electricityDoor[][] = {
                {getStr(R.string.minute_oil_1), getStr(R.string.minute_oil_2),
                        getStr(R.string.minute_oil_3),
                        getStr(R.string.minute_oil_4),
                        getStr(R.string.minute_oil_5)},
                {"83022301", "83022302", "83022303", "83022304", "83022305"}};
        item_ElectricityDoor.setItemDialogStr(electricityDoor);

        item_Convenient_Service
                .setItemTitle(getStr(R.string.convenient_service));
        String convenient_Service[][] = {
                {getStr(R.string.OFF), getStr(R.string.convenient_service_1),
                        getStr(R.string.ON)},
                {"83022500", "83022501", "83022502"}};
        item_Convenient_Service.setItemDialogStr(convenient_Service);


        item_CarLanguage.setItemTitle(getStr(R.string.CarLanguage));
        String language[][] = {
                {getStr(R.string.HDF1_CN), getStr(R.string.English)},
                {"83022400", "83022401"}};
        item_CarLanguage.setItemDialogStr(language);

        item_Adjustment_of_steering_column_movement.setItemTitle(getStr(R.string.steering_stem));
        String steering_column_movement[][] = {
                {getStr(R.string.close), getStr(R.string.Expansion_only),
                        getStr(R.string.Tilt_only), getStr(R.string.Tilt_And_Expansion)},
                {"83022600", "83022601", "83022602", "83022603"}};
        item_Adjustment_of_steering_column_movement.setItemDialogStr(steering_column_movement);


        String right_vedio[][] = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"", ""}};
        int value = (Integer) mSharedPreferencesUtil.get("honda_right_vedio", 0);
        item_right_vedio.setItemDialogStr(right_vedio);
        item_right_vedio.setItemIndex(value);
        mHaveRightVedio = value;
        item_right_vedio.setItemTitle(getStr(R.string.honda_right_video));
        item_right_vedio.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

        settingList.clear();

        settingList = addToSettingItem(settingList, item_Auto_Lock_By_Speed);
        settingList = addToSettingItem(settingList,
                item_Auto_Lock_By_Shift_FromP);
        settingList = addToSettingItem(settingList,
                item_Auto_Unlock_By_Shift_ToP);
        settingList = addToSettingItem(settingList, item_Remote_2Press_Unlock);
        settingList = addToSettingItem(settingList, item_DayTime_Running_light);
        settingList = addToSettingItem(settingList,
                item_Lock_Unlock_Feedback_Tone);
        settingList = addToSettingItem(settingList,
                item_HeadLamps_On_Sensitivity);
        settingList = addToSettingItem(settingList,
                item_HeadLamps_Auto_Off_Timer);
        settingList = addToSettingItem(settingList, item_Inside_Light_Off_Time);
        settingList = addToSettingItem(settingList, item_Key_2Press_Unlock);
        settingList = addToSettingItem(settingList,
                item_Driver_Side_Door_Open_Unlock);
        settingList = addToSettingItem(settingList, item_Smart_Door_Unlock);
        settingList = addToSettingItem(settingList, item_SmartLock_OneKeyStart);
        settingList = addToSettingItem(settingList,
                item_Lock_Unlock_Light_Feedback);
        settingList = addToSettingItem(settingList, item_AirWithAutoKey);
        settingList = addToSettingItem(settingList, item_RecycleWithAutoKey);
        settingList = addToSettingItem(settingList, item_AutoRelockTimer);
        settingList = addToSettingItem(settingList, item_RadarVolume);
        settingList = addToSettingItem(settingList, item_RadarDisplay);
        settingList = addToSettingItem(settingList, item_RadarDistance);
        settingList = addToSettingItem(settingList, item_RadarFrontDistance);
        //settingList = addToSettingItem(settingList, item_ScreenColor);
//		settingList = addToSettingItem(settingList, item_ScreenOilUnit);
        //settingList = addToSettingItem(settingList, item_PanoramaSetting);
        settingList = addToSettingItem(settingList, item_CameraSetting);
        settingList = addToSettingItem(settingList, item_ElectricityDoor);
        settingList = addToSettingItem(settingList, item_Convenient_Service);
        settingList = addToSettingItem(settingList, item_CarLanguage);
        settingList = addToSettingItem(settingList, item_Adjustment_of_steering_column_movement);
        settingList = addToSettingItem(settingList, item_right_vedio);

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
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.honda_right_video))) {
            item_right_vedio.setItemIndex(which);
            mSharedPreferencesUtil.put("honda_right_vedio", which);
            mHaveRightVedio = which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

        if (iSettingItem.getItemTitle().equals(
                getStr(R.string.CarLanguage))) {
            item_CarLanguage.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }

    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    /**
     * 打开右视：不显示雷达，不显示轨迹。 倒车状态下 则把信号切到AUX。 非倒车状态下，先打开倒车APP，然后切AUX。
     * <p>
     * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。 倒车状态下，将信号切到 倒车信号。 非倒车情况下。如果进入过右视，则退出倒车APP。如果没进入过，则不操作。
     *
     * @param pData
     * @param size
     */
    boolean key_press = false;
    boolean key_release = false;
    int right_v = 0;

    private void ReadRightVideo() {
        // TODO Auto-generated method stub
        Log.i(TAG, "right video " + mCanbusData.getRightVideo());

        if (mCanbusData.getRightVideo() == 1) // 打开右视
        {
            // 如果是右视。则不显示 轨迹。不显示雷达。
            if (mbackCarStatus == START) // 已经倒车了
            {
                handleRightVideo(true);
            }
        }

        if (mCanbusData.getRightVideo() == 0) {
            handleRightVideo(false);
        }

    }

    private void SendCarType() {
        //横竖屏都发送
//		if (Util.isPort()) {
        if (AutoCanBusType.eCBT_BNR_TOYOTA_01 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20100");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_02 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20101");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_03 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20102");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_04 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20103");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_05 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20105");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_06 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20106");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_07 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20108");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_08 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20109");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_09 == CanApp
                .getCanBusType()) {
            sendStringCmd("E2010A");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_10 == CanApp
                .getCanBusType()) {
            sendStringCmd("E2010B");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_11 == CanApp
                .getCanBusType()) {
            sendStringCmd("E2010C");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_12 == CanApp
                .getCanBusType()) {
            sendStringCmd("E2010D");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_13 == CanApp
                .getCanBusType()) {
            sendStringCmd("E2010E");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_14 == CanApp
                .getCanBusType()) {
            sendStringCmd("E2010F");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_15 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20110");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_16 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20111");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_17 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20112");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_18 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20113");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_19 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20114");
        } else if (AutoCanBusType.eCBT_BNR_TOYOTA_20 == CanApp
                .getCanBusType()) {
            sendStringCmd("E20115");
        }
        if (mloopHandler != null) {
            mloopHandler.removeMessages(MS_SEND_CAR);
            mloopHandler.sendEmptyMessageDelayed(MS_SEND_CAR, 3000);
        }

    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    private static final int DISMISS_ICON = 2;
    private static final int SHOW_DIALOG = 3;
    private static final int CHANG_BG = 1;
    Handler myHandler = new Handler() {
        public void handleMessage(Message msg) {

            switch (msg.what) {
                case CHANG_BG:

                    break;
                case DISMISS_ICON:
                    Log.i(TAG, "dismiss ctrl icon");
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
                case SHOW_DIALOG:

                    break;
            }
        }

        ;
    };

    ArrayList<ICarInfoItem> myCarInfoList = null;

    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    ICarInfoItem item_temp = null;
    ;

    private void ReadCarMsg(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
            item_temp = new CarInfoItem();
        }
        myCarInfoList.clear();

        item_temp = new CarInfoItem();
        float lq_temp = Util.get1byteToShort(pData[2]) * 0.75f - 48;
        item_temp.setTitle(getStr(R.string.hw_haval_liquid_temp));
        item_temp.setValue(Util.floatCutOne(lq_temp) + "  ℃ ");
        if (Util.get1byteToShort(pData[2]) == 0) {
            item_temp.setValue("_._");
        } else {
            myCarInfoList.add(item_temp);
        }

        item_temp = new CarInfoItem();
        float gear_temp = Util.get1byteToShort(pData[3]) - 40;
        item_temp.setTitle(getStr(R.string.hw_haval_gear_temp));
        item_temp.setValue(Util.floatCutOne(gear_temp) + " ℃ ");
        if (gear_temp == 0) {
            item_temp.setValue("_._");
        } else {
            myCarInfoList.add(item_temp);
        }

        item_temp = new CarInfoItem();
        float volt = Util.get1byteToShort(pData[4]) * 0.25f;
        item_temp.setTitle(getStr(R.string.hw_haval_volt));
        item_temp.setValue(Util.floatCutOne(volt) + " V");
        if (volt == 0) {
            item_temp.setValue("_._");
        } else {
            myCarInfoList.add(item_temp);
        }

        item_temp = null;
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[0]);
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


    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            ((CanActivity) canActivity)
                    .switchFragment(HW_SettingFragmet.class
                            .getName());
        } else if (imageID == R.drawable.can_oil) {
            ((CanActivity) canActivity)
                    .switchFragment(Raise_ToyotaOilFragment.class
                            .getName());
        } else if (imageID == R.drawable.can_power_n) {
            ((CanActivity) canActivity)
                    .switchFragment(Raise_ToyotaPowerFragment.class
                            .getName());
        } else if (imageID == R.drawable.can_tpms) {
            ((CanActivity) canActivity)
                    .switchFragment(Raise_ToyotaTPMSFragment.class
                            .getName());
        } else if (imageID == R.drawable.can_eq) {
            ((CanActivity) canActivity)
                    .switchFragment(Raise_ToyotaEQFragment.class
                            .getName());
        } else if (imageID == R.drawable.can_air) {
            ((CanActivity) canActivity)
                    .switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_cd) {
            ((CanActivity) canActivity).switchFragment(Raise_ToyotaCDFragment.class.getName());
        } else if (imageID == R.drawable.can_screen) {
            ((CanActivity) canActivity).switchFragment(Raise_ToyotaScreenFragment.class.getName());
        }
    }

    class ToyotaRadarUpdateAndInit implements RadarUpdateAndInit {

        @Override
        public void update() {
            // TODO Auto-generated method stub
            LogUtil.i(TAG, "ToyotaRadarUpdateAndInit update");
            if (mCanRadarVedioWindow_360camera != null) {
                mCanRadarVedioWindow_360camera.update();
                if (mCanbusData.m_bHaveAVM == 0x01) {// 有全景不显示雷达
                    CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
                }
            }


        }

        @Override
        public void initView() {
            // TODO Auto-generated method stub
        }

        @Override
        public void initView(View layout, Context context) {
            // TODO Auto-generated method stub
            LogUtil.i(TAG, "ToyotaRadarUpdateAndInit initView");
            if (mCanRadarVedioWindow_360camera != null) {
                mCanRadarVedioWindow_360camera.initView_Toyota(layout, context, Decoder_bnr_Toyota.this);
            }
        }

    }

    public RadarUpdateAndInit getRadarUpdateAndInit() {
        return mToyotaRadarUpdateAndInit;
    }
}
