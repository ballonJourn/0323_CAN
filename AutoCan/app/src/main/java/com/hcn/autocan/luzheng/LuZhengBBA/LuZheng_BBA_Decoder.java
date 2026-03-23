package com.hcn.autocan.luzheng.LuZhengBBA;

import static android.carsource.McuConstant.K_1;
import static android.carsource.McuConstant.K_2;
import static android.carsource.McuConstant.K_3;
import static android.carsource.McuConstant.K_4;
import static android.carsource.McuConstant.K_5;
import static android.carsource.McuConstant.K_6;
import static android.carsource.McuConstant.K_7;
import static android.carsource.McuConstant.K_8;
import static android.carsource.McuConstant.K_DOWN;
import static android.carsource.McuConstant.K_EJECT;
import static android.carsource.McuConstant.K_ENTER;
import static android.carsource.McuConstant.K_LEFT;
import static android.carsource.McuConstant.K_MENU;
import static android.carsource.McuConstant.K_NEXT;
import static android.carsource.McuConstant.K_PREV;
import static android.carsource.McuConstant.K_RIGHT;
import static android.carsource.McuConstant.K_UP;
import static android.carsource.McuConstant.K_VOLUME_INC;

import static com.hcn.common.OpandoraKeyIndex.KEY_UICC_AUX;
import static com.hcn.common.OpandoraKeyIndex.KEY_UICC_HOME;

import android.Configures.HConfig;
import android.carstatus.CarStatus;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Message;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.luzheng.bmw.Luzheng_Bmw_Data;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.virtual_button.VirtualButtonData;
import com.hcn.autocan.ui.virtual_button.VirtualButtonFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.LogUtil;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

public class LuZheng_BBA_Decoder extends CanDataBaseDecorder {

    private static final String TAG = "Luzheng_BBA_Decoder";
    private IAir air_obj;
    protected CanAirWindowDisp mAirView = null;
    Context mContext = null;
    CanBaseData mCanbusData = null;
    private CarStatus mCarStatus = null;
    SharedPreferencesUtil mSharedPreferencesUtil = null;
    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();


    private int mMileUnit = 0;
    private int mTempUnit = 0;

    int[][] MenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},//设置
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_car_pc, R.string.control_car},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[] AIR_INVISIBLE_ID = {R.id.air_set_ion,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat};

    int[] VISIBLE_ID = {
            R.id.air_set_wind_up,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_sync,

    };


    @Override
    public int[][] getMainMenuItemData() {

        LogUtil.i(TAG, "getMainMenuItemData cartype" + CanApp.getCanBusType());
        return MenuItemData;

    }

    @Override
    public VirtualButtonData getVirtualButtonData() {
        return mVBData;
    }

    @Override
    public ArrayList<ITpms> getTpms() {
        // TODO Auto-generated method stub
        return tpmsList;
    }

    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());//公用设置fragment
        } else if (imageID == R.drawable.can_car_pc) {
            canActivity.switchFragment(VirtualButtonFragment.class.getName());
        } else if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        } else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        }
    }

    public LuZheng_BBA_Decoder(Context mContext) {
        super(mContext);
        this.mContext = mContext;
        // TODO Auto-generated constructor stub
        mCanbusData = new CanBaseData() {

        };
        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        front_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        front_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());

        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
                this);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        int mX = (int) (event.getX() / Util.getResolutionX() * 1280);
                        int mY = (int) (event.getY() / Util.getResolutionY() * 480);
                        byte[] data = new byte[7];
                        data[0] = (byte) 0xC8;
                        data[1] = 0x05;
                        data[2] = 0x00;

                        data[3] = (byte) (mX / 256);
                        data[4] = (byte) (mX % 256);
                        data[5] = (byte) (mY / 256);
                        data[6] = (byte) (mY % 256);
                        sendCmdToCan(data, data.length);
                        break;
                    case MotionEvent.ACTION_UP:
                        sendStringCmd("C8050000000000");
                        break;
                    case MotionEvent.ACTION_MOVE:
                        break;
                }
            }
        });
        mCarStatus = new CarStatus();
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();
        initVirtualButton();
    }

    private VirtualButtonData mVBData;

    private void initVirtualButton() {
        mVBData = new VirtualButtonData();
        mVBData.buttonText = new ArrayList<>();

        mVBData.buttonText.add("L TUNE+");
        mVBData.buttonText.add("L TUNE-");
        mVBData.buttonText.add("R TUNE+");
        mVBData.buttonText.add("R TUNE-");
        mVBData.buttonText.add("radar");
        mVBData.buttonText.add(getStr(R.string.hang));
        int index = (Integer) mSharedPreferencesUtil.get("luzheng_bba_button_type", 0);
        if (index == 0) {
            mVBData.buttonText.add("ESP");
        } else {
            mVBData.buttonText.add("sport");
        }

        mVBData.hasButton = new ArrayList<>();
        for (int i = 0; i < mVBData.buttonText.size(); i++) {
            mVBData.hasButton.add(true);
        }
    }

    @Override
    public void onTouchVirtualButton(View v, MotionEvent event) {
        super.onTouchVirtualButton(v, event);
        byte[] data = new byte[3];
        data[0] = (byte) 0xCB;
        data[1] = 0x01;
        switch (v.getId()) {
            case R.id.button1:
                data[2] = 0x01;
                break;
            case R.id.button2:
                data[2] = 0x02;
                break;
            case R.id.button3:
                data[2] = 0x03;
                break;
            case R.id.button4:
                data[2] = 0x04;
                break;
            case R.id.button5:
                data[2] = 0x05;
                break;
            case R.id.button6:
                data[2] = 0x07;
                break;
            case R.id.button7:
                int index = (Integer) mSharedPreferencesUtil.get("luzheng_bba_button_type", 0);
                if (index == 0) {
                    data[2] = 0x08;
                } else {
                    data[2] = 0x06;
                }

                break;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            data[2] = 0x00;
            sendCmdToCan(data, data.length);
        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
            sendCmdToCan(data, data.length);
        }
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        //请求版本信息
        sendStringCmd("90023000");
    }

    @Override
    public void ModeChangCallBack(int arg0, String arg1) {
        switch (arg0) {
            case AppMode.AUX:
                //isAUXKEY不确定是否有问题
//                if (!isAUXKEY) {
                    //切换原车AUX媒体指令
                    sendStringCmd("CA0400008400");
//                    isAUXKEY = true;
//                }
                break;
            default:
                //退出原车AUX媒体指令
                sendStringCmd("CA0400000000");
                break;
        }

    }


    private byte[] airArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        byte bType = pData[0];
        switch (bType) {
            case 0x14:
                if (pData[2] != 0) {
                    handleCanIlluminPWM((pData[2] & 0xFF) * 100);
                }
                break;
            case 0x20:
                //原车界面（在AUX界面时）屏蔽方控
                if ((pData[2] & 0xFF) == 0x08 || !Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase().contains("com.auto.hcamera.videoinactivity")) {
                    ReadSWCInfo(pData, size);
                }
                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                onLuZhengBbaReverseCar(pData);
                readRadarParkInfo(pData);
                break;
            case 0x27:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, 0);
                break;
            case 0x22:
            case 0x23:
                ReadRadarInfo(pData, size);
                break;
            case 0x29:
                readAngleInfo(pData, size);
                break;
            case 0x30:
                ReadVersionInfo(pData, size);
                break;
            case 0x31:
                readTmpsInfo(pData, size);
                break;
            case 0x32:
                readVirtualInfo(pData, size);
                break;
            case 0x37:
                readAuxInfo(pData, size);
                break;
            case 0x39:
                readAuxInfo(pData, size);
                ReadSettingInfo(pData, size);
                break;
            case 0x38:
                ReadSettingInfo(pData, size);
                break;
            case 0x35:
                ReadCarMsg(pData, size);
                break;
            default:
                break;
        }
        return false;
    }

    /**
     * 泊车雷达
     * @param pData
     */
    private void readRadarParkInfo(byte[] pData) {
        if (Util.getData(pData[3], 7) == 1) {
            if (!mRadarView.getShow()) {
                mRadarView.RefreshWithoutTimeout();
            }
        }else {
            if (mRadarView.getShow()) {
                mRadarView.HideMsg();
            }
        }

    }


    //    Boolean ISRIGHT = false;
    ICarInfoItem item_aux = new CarInfoItem();
    ICarInfoItem item_aux_status = new CarInfoItem();

    private void readAuxInfo(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
            item_aux = new CarInfoItem();
            item_aux_status = new CarInfoItem();
        }
        if ((pData[0] & 0xff) == 0x37) {
            item_aux.setTitle(getStr(R.string.original_car_aux_status));
            if ((pData[2] & 0xff) == 0) {
                item_aux.setValue(getStr(R.string.no_aux_status));
            } else if ((pData[2] & 0xff) == 1) {
                item_aux.setValue(getStr(R.string.not_aux_state));
            } else if ((pData[2] & 0xff) == 2) {
                item_aux.setValue(getStr(R.string.in_aux_state));
            }
            if (!myCarInfoList.contains(item_aux)) {
                myCarInfoList.add(item_aux);
            }
        } else if ((pData[0] & 0xff) == 0x39) {
            item_aux_status.setTitle(getStr(R.string.aux_activation_feedback));
            if ((pData[2] & 0xff) == 0) {
                item_aux_status.setValue(getStr(R.string.activating_deactivating));
            } else if ((pData[2] & 0xff) == 1) {
                item_aux_status.setValue(getStr(R.string.activation_success));
            } else if ((pData[2] & 0xff) == 2) {
                item_aux_status.setValue(getStr(R.string.activation_failure));
            }
            if (!myCarInfoList.contains(item_aux_status)) {
                myCarInfoList.add(item_aux_status);
            }
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void readVirtualInfo(byte[] pData, int size) {
        if (Util.getData(pData[2], 6, 7) == 0) {
            mVBData.buttonText.set(4, "radar  " + getStr(R.string.OFF));
        } else if (Util.getData(pData[2], 6, 7) == 1) {
            mVBData.buttonText.set(4, "radar  " + getStr(R.string.bright));
        } else if (Util.getData(pData[2], 6, 7) == 2) {
            mVBData.buttonText.set(4, "radar  " + getStr(R.string.blink));
        }

        if (Util.getData(pData[2], 0, 1) == 0) {
            mVBData.buttonText.set(5, getStr(R.string.hang) + "  " + getStr(R.string.OFF));
        } else if (Util.getData(pData[2], 0, 1) == 1) {
            mVBData.buttonText.set(5, getStr(R.string.hang) + "  " + getStr(R.string.bright));
        } else if (Util.getData(pData[2], 0, 1) == 2) {
            mVBData.buttonText.set(5, getStr(R.string.hang) + "  " + getStr(R.string.blink));
        }

        int index = (Integer) mSharedPreferencesUtil.get("luzheng_bba_button_type", 0);
        if (index == 0) {
            if (Util.getData(pData[3], 6, 7) == 0) {
                mVBData.buttonText.set(6, "ESP  " + getStr(R.string.OFF));
            } else if (Util.getData(pData[3], 6, 7) == 1) {
                mVBData.buttonText.set(6, "ESP  " + getStr(R.string.bright));
            } else if (Util.getData(pData[3], 6, 7) == 2) {
                mVBData.buttonText.set(6, "ESP  " + getStr(R.string.blink));
            }
        } else {
            if (Util.getData(pData[2], 2, 3) == 0) {
                mVBData.buttonText.set(6, "sport  " + getStr(R.string.OFF));
            } else if (Util.getData(pData[2], 2, 3) == 1) {
                mVBData.buttonText.set(6, "sport  " + getStr(R.string.bright));
            } else if (Util.getData(pData[2], 2, 3) == 2) {
                mVBData.buttonText.set(6, "sport  " + getStr(R.string.blink));
            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
        NotifyUI(mCanbusData, pData[1]);
    }


    private void readTmpsInfo(byte[] pData, int size) {    //需要调试
        tpmsList.clear();

        front_left_tpms.setPressureStr(Util.getData(pData[2], 7) == 0 ? getStr(R.string.ODB_Normal) : getStr(R.string.raise_vw_tpms_tpms_err));
        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        tpmsList.add(front_left_tpms);

        front_right_tpms.setPressureStr(Util.getData(pData[2], 6) == 0 ? getStr(R.string.ODB_Normal) : getStr(R.string.raise_vw_tpms_tpms_err));
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        tpmsList.add(front_right_tpms);

        rear_left_tpms.setPressureStr(Util.getData(pData[2], 5) == 0 ? getStr(R.string.ODB_Normal) : getStr(R.string.raise_vw_tpms_tpms_err));
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        tpmsList.add(rear_left_tpms);

        rear_right_tpms.setPressureStr(Util.getData(pData[2], 4) == 0 ? getStr(R.string.ODB_Normal) : getStr(R.string.raise_vw_tpms_tpms_err));
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        tpmsList.add(rear_right_tpms);


        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);
    }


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

    private void ReadAirInfo(byte[] pData, int size) {
        int mUnit = (byte) Util.getData(pData[7], 0, 0);
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);
        } else {
            air_obj.cycleMode(2);
        }
        air_obj.autoMode(Util.getData(pData[2], 4));
        air_obj.frontDisFog(Util.getData(pData[2], 3));
        air_obj.rearDisFog(Util.getData(pData[2], 1));
        air_obj.Sync(Util.getData(pData[2], 0));
        if (Util.getData(pData[3], 4) == 0) {
            air_obj.windMode((Util.getData(pData[3], 5, 7)));
        } else {
            air_obj.windMode(8);
        }
        if (Util.getData(pData[3], 0) == 0) {
            air_obj.setWindModeRight((Util.getData(pData[3], 1, 3)));
        } else {
            air_obj.setWindModeRight(8);
        }
        int mLeftTemperature = (pData[4] & 0xFF);
        if (mLeftTemperature == 0x00) {
            air_obj.setLeftTemp("Lo");
        } else if (mLeftTemperature == 0xFF) {
            air_obj.setLeftTemp("Hi");
        } else {
            if (mUnit == 1) {
                air_obj.setLeftTemp(((mLeftTemperature * 0.5f) * 9 / 5) + 32 + getStr(R.string.Fahrenheit));
            } else {
                if (mLeftTemperature >= 0x1e && mLeftTemperature <= 0x40) {
                    air_obj.setLeftTemp(mLeftTemperature * 0.5f + getStr(R.string.Centigrade));
                }
            }
        }
        int mRightTemperature = (pData[5] & 0xFF);
        if (mRightTemperature == 0x00) {
            air_obj.setRightTemp("Lo");
        } else if (mRightTemperature == 0xFF) {
            air_obj.setRightTemp("Hi");
        } else {
            if (mUnit == 1) {
                air_obj.setRightTemp(((mRightTemperature * 0.5f) * 9 / 5) + 32 + getStr(R.string.Fahrenheit));
            } else {
                if (mRightTemperature >= 0x1e && mRightTemperature <= 0x40) {
                    air_obj.setRightTemp(mRightTemperature * 0.5f + getStr(R.string.Centigrade));
                }
            }
        }
        air_obj.SmallAuto(Util.getData(pData[6], 4, 4));
        air_obj.windLevelMax(12);
        air_obj.windLevel(Util.getData(pData[6], 0, 3));
        air_obj.leftChairHeat(Util.getData(pData[7], 5, 7) / 2);
        air_obj.rightChairHeat(Util.getData(pData[7], 2, 4) / 2);
        if (CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    /**
     * 处理PWM亮度的方法 亮度值范围（0-100）
     *
     * @param value
     */
    public void handleCanIlluminPWM(int value) {
        mCarStatus.setDashboardBrightness(value);
    }

    private void ReadSWCInfo(byte[] pData, int size) {
        //方控
        if (pData[2] == 0x06) {
            goToOffset(pData[3] & 0xff, K_RIGHT);
        } else if (pData[2] == 0x07) {
            goToOffset(pData[3] & 0xff, K_LEFT);
        } else {
            release_type = 1;
            if ((pData[3] & 0xff) == 1) { //按下
                press_type = 1;
                handleSWCPress(pData[2] & 0xFF);
            } else if ((pData[3] & 0xff) == 0) { //抬起
                handleSWCRelease(mCurrentSWCKeyCode);
            }
        }
    }

    @Override
    public void handleSWCLongPress() {
        // TODO Auto-generated method stub
        super.handleSWCLongPress();
        switch (mCurrentSWCKeyCode) {
            case KEY_UICC_HOME:
                if (Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase().contains("com.auto.hcamera.videoinactivity")) {
                    PerformSWCKey(KEY_UICC_HOME);
                } else {
                    PerformSWCKey(KEY_UICC_AUX);
                }
                break;
        }
    }

    Boolean isAUXKEY = false;
    private long nStartHomeTime = 0L;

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
                mCurrentSWCKeyCode = K_UP;
                break;
            case 0x02:
                mCurrentSWCKeyCode = K_DOWN;
                break;
            case 0x03:
                mCurrentSWCKeyCode = K_LEFT;
                break;
            case 0x04:
                mCurrentSWCKeyCode = K_RIGHT;
                break;
            case 0x05:
                mCurrentSWCKeyCode = K_ENTER;
                break;
            case 0x08:
                nStartHomeTime = System.currentTimeMillis();
                mCurrentSWCKeyCode = KEY_UICC_HOME;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = KEY_UICC_AUX;
                break;
            case 0x0B:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0D:
                mCurrentSWCKeyCode = K_MENU;
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x0F:
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x13: //*键
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                break;
            case 0x17:
                mCurrentSWCKeyCode = K_PREV;
                break;
            case 0x18:
                mCurrentSWCKeyCode = K_NEXT;
                break;
            case 0x19:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x1A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x1B:
                mCurrentSWCKeyCode = K_EJECT;
                break;
            case 0x1C: //上滚动+ 旋钮
                break;
            case 0x1D://下滚动- 旋钮
                break;
            case 0x1E://右上拨(↗)
                break;
            case 0x1F://右下拨(↘)
                break;
            case 0x20://左下拨(↙)
                break;
            case 0x21://左上拨(↖)
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x24:
                initSetting();
                Util.goToFragment(mContext, HW_SettingFragmet.class.getName());
                break;
            case 0x31:
                mCurrentSWCKeyCode = K_1;
                break;
            case 0x32:
                mCurrentSWCKeyCode = K_2;
                break;
            case 0x33:
                mCurrentSWCKeyCode = K_3;
                break;
            case 0x34:
                mCurrentSWCKeyCode = K_4;
                break;
            case 0x35:
                mCurrentSWCKeyCode = K_5;
                break;
            case 0x36:
                mCurrentSWCKeyCode = K_6;
                break;
            case 0x37:
                mCurrentSWCKeyCode = K_7;
                break;
            case 0x38:
                mCurrentSWCKeyCode = K_8;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }

    }

    /* 按下的方控和释放的方控类型 不一致 则return。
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
            //当前界面在AUX时屏蔽 KEY_UICC_HOME 的短按
            if (keycode == KEY_UICC_HOME && Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase().contains("com.auto.hcamera.videoinactivity")) {
                if (System.currentTimeMillis() - nStartHomeTime < 1200) {
                    mHandler.removeMessages(SWC_LONG_PRESS);
                    return;
                }
            }
            if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) { //power 按键 短按静音 长按才power
                PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
            }else {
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

    //车门数据有变化才刷新
    int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {
        if (Util.getData(pData[2], 0) == 1) {
            mDoorView.mFront = Util.getData(pData[2], 2);
            mDoorView.mFrontLeft = Util.getData(pData[2], 6);
            mDoorView.mFrontRight = Util.getData(pData[2], 7);
            mDoorView.mRear = Util.getData(pData[2], 3, 3);
            mDoorView.mRearLeft = Util.getData(pData[2], 4);
            mDoorView.mRearRight = Util.getData(pData[2], 5);

            int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                    + mDoorView.mFrontLeft + mDoorView.mFrontRight
                    + mDoorView.mRearLeft + mDoorView.mRearRight;
            if (nIsHasOneOpen == 0) {
                mDoorView.HideMsg();
            } else {
                if (old_door_data != pData[2])
                    mDoorView.RefreshWithoutTimeout();
            }
            old_door_data = pData[2];
        }
    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     *
     * @param
     */
    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 0;
        direction = Util.get1byteToShort(pData[2]) == 0 ? -1 : 1;
        eps = (pData[3] & 0xff) * 54 / 50;
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    private void ReadRadarInfo(byte[] pData, int size) {
        if (pData[0] == 0x22) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
            mRadarView.mRearLeft = getRadarLevel(pData[2]);
            mRadarView.mRearMidLeft = getRadarLevel(pData[3]);
            mRadarView.mRearMidRight = getRadarLevel(pData[4]);
            mRadarView.mRearRight = getRadarLevel(pData[5]);
        } else if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
            mRadarView.mFrontLeft = getRadarLevel(pData[2]);
            mRadarView.mFrontMidLeft = getRadarLevel(pData[3]);
            mRadarView.mFrontMidRight = getRadarLevel(pData[4]);
            mRadarView.mFrontRight = getRadarLevel(pData[5]);
        }

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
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
    private int getRadarLevel(int data) {
        if (data == 0x00) {
            data = 0x08;
        } else if (data == 0x0A) {
            data = 0x01;
        } else if (data == 0x09) {
            data = 0x01;
        } else if (data == 0x08) {
            data = 0x02;
        } else if (data == 0x07) {
            data = 0x02;
        } else if (data == 0x06) {
            data = 0x03;
        } else if (data == 0x05) {
            data = 0x03;
        } else if (data == 0x04) {
            data = 0x04;
        } else if (data == 0x03) {
            data = 0x05;
        } else if (data == 0x02) {
            data = 0x06;
        } else if (data == 0x01) {
            data = 0x07;
        }
        return data;
    }

    private void ReadSettingInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if ((pData[0] & 0xff) == 0x39) {
            if ((pData[2] & 0xff) == 0) {
                item_aux_callback.setShowValue(getStr(R.string.activating_deactivating));
            } else if ((pData[2] & 0xff) == 1) {
                item_aux_callback.setShowValue(getStr(R.string.activation_success));
            } else if ((pData[2] & 0xff) == 2) {
                item_aux_callback.setShowValue(getStr(R.string.activation_failure));
            }
        } else if ((pData[0] & 0xff) == 0x38) {
            item_0x02.setItemIndex(Util.getData(pData[2], 7));
            item_0x03.setItemIndex(Util.getData(pData[2], 4));
            item_0x04.setItemIndex(Util.getData(pData[2], 0, 1));

            item_0x07.setItemIndex(Util.getData(pData[4], 6));

            item_0x0a.setItemIndex(pData[5] & 0xff);

            item_0x0c.setItemIndex(Util.getData(pData[4], 4));

        }

        initSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }


    ISettingItem item_button_type = new SettingItem();
    ISettingItem item_0x02 = new SettingItem();
    ISettingItem item_0x03 = new SettingItem();
    ISettingItem item_0x04 = new SettingItem();
    ISettingItem item_0x05 = new SettingItem();
    ISettingItem item_0x07 = new SettingItem();
    ISettingItem item_0x09 = new SettingItem();
    ISettingItem item_0x0a = new SettingItem();
    ISettingItem item_0x0b = new SettingItem();
    ISettingItem item_0x0c = new SettingItem();
    ISettingItem item_0x0d = new SettingItem();



    ISettingItem item_aux_callback = new SettingItem();


    ArrayList<ISettingItem> settingList_one = new ArrayList<>();
    IMenuItem menuSetting_one = new MenuItem();
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    String[][] str_button_type = {
            {getStr(R.string.esp_button), getStr(R.string.sport_button)},
            {"", ""}
    };

    String[][] str_0x02 = {
            {getStr(R.string.ON), getStr(R.string.OFF)},
            {"C6020200", "C6020201"}
    };
    String[][] str_0x03 = {
            {"IDrive_A（CCC）", "IDrive_B（CCC）"},
            {"C6020300", "C6020301"}
    };
    String[][] str_0x04 = {
            {"6.5", "8.8", "8.8H"},
            {"C6020400", "C6020401", "C6020402"}
    };
    String[][] str_0x05_benz = {
            {"NTG4.0 576*124", "NTG4.0 800*480", "NTG4.5 800*480", "NTG5.0 800*480", "NTG5.0 960*540", "NTG4.5 400*240", "NTG5.5 1920*720", "NTG6.0 1920*720","NTG4.0 400*240"},
            {"C6020520", "C6020521", "C6020522", "C6020523", "C6020524", "C6020525", "C6020526", "C6020527", "C6020528"}
    };
    String[][] str_0x05_bwm = {
            {"CCC1", "CCC2", "CCC3", "CCC4", "CIC 800*480", "CIC 1280*480", "NBT 800*480", "NBT 1280*480", "EVO 800*480", "EVO 1280*480", "EVO 1440*540_1", "EVO 1440*540_2", "CIC 800*480_2", "CCC 5", "CCC 6"},
            {"C6020500", "C6020501", "C6020502", "C6020503", "C6020504", "C6020505", "C6020506", "C6020507", "C6020508", "C6020509", "C602050A", "C602050B", "C602050C", "C602050D", "C602050E"}
    };
    String[][] str_0x05_audi = {
            {"09~16 A4L/Q5L 400*240", "09~16 A4L/Q5H 400*240", "09~16 A4L/Q5L 800*480", "17 A4L 400*240", "17 A4L 800*480", "17 A4L 1024*480", "09~16 Q3H 400*240", "AUDI-2G 480*240"},
            {"C6020510", "C6020511", "C6020512", "C6020513", "C6020514", "C6020515", "C6020516", "C6020517"}
    };
    String[][] str_0x07 = {
            {getStr(R.string.cd_original_car), "android"},
            {"C6020700", "C6020701"}
    };

    String[][] str_0x0a = {
            {"NTG4.0", "NTG4.5"},
            {"C6020A00", "C6020A01"}
    };

    String[][] str_0x0b = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6020B00", "C6020B01"}
    };
    String[][] str_0x0c = {
            {"CIC", "CCC"},
            {"C6020C00", "C6020C01"}
    };
    String[][] str_0x0d = {
            {getStr(R.string.move_left), getStr(R.string.move_right)},
            {"C6020D00", "C6020D01"}
    };




    private void initSetting() {
        if (allMenu == null) {
            allMenu = new ArrayList<IMenuItem>();
        }
        if (settingList_one == null) {
            settingList_one = new ArrayList<ISettingItem>();
        }

        item_button_type.setItemTitle(getStr(R.string.panel_buttons));
        item_button_type.setItemDialogStr(str_button_type);
        int index = (Integer) mSharedPreferencesUtil.get("luzheng_bba_button_type", 0);
        item_button_type.setItemIndex(index);

        item_0x02.setItemTitle(getStr(R.string.original_car_video));
        item_0x02.setItemDialogStr(str_0x02);
        item_0x03.setItemTitle(getStr(R.string.idrive_type));
        item_0x03.setItemDialogStr(str_0x03);
        item_0x04.setItemTitle(getStr(R.string.evo_type));
        item_0x04.setItemDialogStr(str_0x04);
        item_0x05.setItemTitle(getStr(R.string.screen_parameters_type));
        item_0x07.setItemTitle(getStr(R.string.map_button_configuration));
        item_0x07.setItemDialogStr(str_0x07);
        item_0x09.setItemTitle(getStr(R.string.aux_activation));
        item_0x09.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);
        item_0x0a.setItemTitle(getStr(R.string.benz_model_selection));
        item_0x0a.setItemDialogStr(str_0x0a);
        item_0x0b.setItemTitle(getStr(R.string.front_view_switch));
        item_0x0b.setItemDialogStr(str_0x0b);
        item_0x0c.setItemTitle(getStr(R.string.cic_ccc_type));
        item_0x0c.setItemDialogStr(str_0x0c);
        item_0x0d.setItemTitle(getStr(R.string.original_display_adjustment));
        item_0x0d.setItemDialogStr(str_0x0d);

        item_aux_callback.setItemTitle(getStr(R.string.aux_activation_feedback));
        item_aux_callback.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);



        settingList_one.clear();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LZ_BBA_BENZ) {
            settingList_one = addToSettingItem(settingList_one, item_button_type);
            item_0x05.setItemDialogStr(str_0x05_benz);
            settingList_one = addToSettingItem(settingList_one, item_0x05);
            settingList_one = addToSettingItem(settingList_one, item_0x09);
            settingList_one = addToSettingItem(settingList_one, item_aux_callback);
            settingList_one = addToSettingItem(settingList_one, item_0x0a);
            settingList_one = addToSettingItem(settingList_one, item_0x0b);
            settingList_one = addToSettingItem(settingList_one, item_0x0c);
            settingList_one = addToSettingItem(settingList_one, item_0x0d);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LZ_BBA_BWM) {
            settingList_one = addToSettingItem(settingList_one, item_button_type);
            settingList_one = addToSettingItem(settingList_one, item_0x02);
            settingList_one = addToSettingItem(settingList_one, item_0x03);
            settingList_one = addToSettingItem(settingList_one, item_0x04);
            item_0x05.setItemDialogStr(str_0x05_bwm);
            settingList_one = addToSettingItem(settingList_one, item_0x05);
            settingList_one = addToSettingItem(settingList_one, item_0x07);
            settingList_one = addToSettingItem(settingList_one, item_0x0b);
            settingList_one = addToSettingItem(settingList_one, item_0x0c);
            settingList_one = addToSettingItem(settingList_one, item_0x0d);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LZ_BBA_AUDI) {
            settingList_one = addToSettingItem(settingList_one, item_button_type);
            item_0x05.setItemDialogStr(str_0x05_audi);
            settingList_one = addToSettingItem(settingList_one, item_0x05);
            settingList_one = addToSettingItem(settingList_one, item_0x09);
            settingList_one = addToSettingItem(settingList_one, item_aux_callback);
            settingList_one = addToSettingItem(settingList_one, item_0x0b);
            settingList_one = addToSettingItem(settingList_one, item_0x0c);
            settingList_one = addToSettingItem(settingList_one, item_0x0d);
        }



        menuSetting_one.setMenuTitle(getStr(R.string.luzheng_bmw_system_configuration));
        menuSetting_one.setSettingItem(settingList_one);


        allMenu = addToMenu(allMenu, menuSetting_one);

    }

    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);

        if (iSettingItem.getItemTitle().equals(getStr(R.string.panel_buttons))) {
            iSettingItem.setItemIndex(which);
            mSharedPreferencesUtil.put("luzheng_bba_button_type", iSettingItem.getItemIndex());
            initVirtualButton();
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.screen_parameters_type))) {
            iSettingItem.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.front_view_switch))) {
            iSettingItem.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.original_display_adjustment))) {
            iSettingItem.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.aux_activation))) {
            sendStringCmd("C6020900");
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 1);
    }

    //复写该方法。
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<>();

    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    ICarInfoItem item_car_type = new CarInfoItem();
    ICarInfoItem item_environment_temp = new CarInfoItem();
    ICarInfoItem item_speed = new CarInfoItem();
    ICarInfoItem item_engine_speed = new CarInfoItem();
    ICarInfoItem item_total_mile = new CarInfoItem();
    ICarInfoItem item_temp_unit = new CarInfoItem();
    ICarInfoItem item_mile_unit = new CarInfoItem();
    ICarInfoItem item_oil = new CarInfoItem();


    private void ReadCarMsg(byte[] pData, int size) {
        if (myCarInfoList == null) {
        }
        //原车AUX,不用处理右转向灯
//        if (Util.getData(pData[2], 5) == 1) {
//            handleRightVideo(true);
//            ISRIGHT = true;
//        } else {
//            if (ISRIGHT) {
//                handleRightVideo(false);
//                ISRIGHT = false;
//            }
//        }
        item_speed.setTitle(getStr(R.string.hw_cq_speed));
        item_speed.setValue((pData[3] & 0xff) + "km/h");
        if (!myCarInfoList.contains(item_speed)) {
            myCarInfoList.add(item_speed);
        }
        item_engine_speed.setTitle(getStr(R.string.ODB_Enginespeed));
        item_engine_speed.setValue(Util.get2byteToInt(pData[6], pData[7]) + "rpm");
        if (!myCarInfoList.contains(item_engine_speed)) {
            myCarInfoList.add(item_engine_speed);
        }

        mTempUnit = Util.getData(pData[12], 7);
        mMileUnit = Util.getData(pData[12], 6);

        item_environment_temp.setTitle(getStr(R.string.ODB_OutsideT));
        if (mTempUnit == 1) {
            item_environment_temp.setValue((((pData[8] & 0xff) / 2f) - 40) * 9 / 5 + 32 + getStr(R.string.Fahrenheit));
            mCanbusData.outdoortemp = (((pData[8] & 0xff) / 2f) - 40) * 9 / 5 + 32 + getStr(R.string.Fahrenheit);
        } else {
            item_environment_temp.setValue(((pData[8] & 0xff) / 2f) - 40 + getStr(R.string.Centigrade));
            mCanbusData.outdoortemp = ((pData[8] & 0xff) / 2f) - 40 + getStr(R.string.Centigrade);
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, 0);

        if (!myCarInfoList.contains(item_environment_temp)) {
            myCarInfoList.add(item_environment_temp);
        }
        item_total_mile.setTitle(getStr(R.string.raise_total_trip));
        if (mMileUnit == 0) {
            item_total_mile.setValue(Util.get3byteToInt(pData[9], pData[10], pData[11]) + "km");
        } else {
            item_total_mile.setValue(Util.get3byteToInt(pData[9], pData[10], pData[11]) * 0.62f + "mil");
        }
        if (!myCarInfoList.contains(item_total_mile)) {
            myCarInfoList.add(item_total_mile);
        }
        item_temp_unit.setTitle(getStr(R.string.Peugeot_TempUnit));
        item_temp_unit.setValue(mTempUnit == 0 ? getStr(R.string.Centigrade) : getStr(R.string.Fahrenheit));
        if (!myCarInfoList.contains(item_temp_unit)) {
            myCarInfoList.add(item_temp_unit);
        }
        item_mile_unit.setTitle(getStr(R.string.bnr_gz_distance_unit));
        item_mile_unit.setValue(mMileUnit == 0 ? "km" : "mil");
        if (!myCarInfoList.contains(item_mile_unit)) {
            myCarInfoList.add(item_mile_unit);
        }
        item_oil.setTitle(getStr(R.string.remain_fuel));
        item_oil.setValue((pData[13] & 0xff) + "L");
        if (!myCarInfoList.contains(item_oil)) {
            myCarInfoList.add(item_oil);
        }
        item_car_type.setTitle(getStr(R.string.car_type));
        if ((pData[14] & 0xff) == 0) {
            item_car_type.setValue("BWM");
        } else if ((pData[14] & 0xff) == 1) {
            item_car_type.setValue("AUDI");
        } else if ((pData[14] & 0xff) == 2) {
            item_car_type.setValue("BENZ");
        }
        if (!myCarInfoList.contains(item_car_type)) {
            myCarInfoList.add(item_car_type);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new Luzheng_Bmw_Data();
        }
        return mCanbusData;
    }


    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
    }

    @Override
    public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

        return true;
    }


    @Override
    public boolean RadioInfo() {
        // // TODO Auto-generated method stub

        return false;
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
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    private int preMin = -1;



    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        //当前界面为AUX时（原车界面）发送指令进入原车界面
        if (Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase().contains("com.auto.hcamera.videoinactivity")) {
            sendStringCmd("C00200");
        } else if (!Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).toLowerCase().contains("com.auto.hcamera.videoinactivity")) {
            sendStringCmd("C00201");
        }

    }

    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    public void onLuZhengBbaReverseCar(byte[] pData) {
        //系统设置里的倒车控制为关时屏蔽主机倒车，当车状态为倒车时进入AUX原车倒车（倒车控制为开，进入主机倒车界面）
        String srtSupport = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcnhw/car_revs_support");
        if ("1".equals(srtSupport)) {
            if (Util.getData(pData[3], 2) == 1) {
                handleRightVideo(true);
            } else {
                handleRightVideo(false);
            }
        }
    }
}
