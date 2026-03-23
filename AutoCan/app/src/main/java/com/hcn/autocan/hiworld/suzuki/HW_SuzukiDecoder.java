package com.hcn.autocan.hiworld.suzuki;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanMessageWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanWarningWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.Toyota.CanbusData_Toyota;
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
import com.hcn.autocan.hiworld.kaiwei.CanbusData_KaWei;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaPowerFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * @Author: yuhaifeng
 * Date: 2023/06/14
 * Description:
 * LMP001 铃木全兼容
 */
public class HW_SuzukiDecoder extends CanDataBaseDecorder {

    private final String TAG = "KaWeiDecoder";

    private CanbusData_Raise_Toyota mCanbusData;
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();
    private FrontRadarWindow mFrontRadarView = null;

    private boolean isHasDoorInfo = false;
    private boolean isHasAngleInfo = false;

    CanMessageWindow nCanMessageWindow = null;

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion, R.id.air_set_wind_up,
            R.id.air_set_ac_max, R.id.air_set_max_front,
            R.id.air_set_left_heat,R.id.air_set_dual,R.id.air_set_back_heat,
            R.id.air_set_right_heat, R.id.air_set_steer,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_wind_down,R.id.air_set_wind_up_down,
            R.id.air_set_wind_palle,R.id.air_set_wind_pall_down,
            R.id.air_set_wind_mode
    };

    public HW_SuzukiDecoder(Context mContext) {
        super(mContext);
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_Raise_Toyota();
            mCanbusData.muteViewVisable=View.GONE;
            mCanbusData.rightAuxVisable=View.GONE;
        }

        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        front_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
        front_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
        bk_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        int mDownX = (int) (event.getX() / 1024.0 * 1920.0);
                        int mDownY = (int) (event.getY() / 600.0 * 1080.0);
                        byte[] dataDown = new byte[8];
                        dataDown[0] = 0x06;
                        dataDown[1] = (byte) 0x2C;
                        dataDown[2] = 0x01;
                        dataDown[3] = (byte) (mDownX >> 8);
                        dataDown[4] = (byte) (mDownX & 0xff);
                        dataDown[5] = (byte) (mDownY >> 8);
                        dataDown[6] = (byte) (mDownY & 0xff);
                        dataDown[7] = 0x00;
                        sendCmdToCan(dataDown, dataDown.length);
                        break;
                    case MotionEvent.ACTION_MOVE:
                        break;
                    case MotionEvent.ACTION_UP:
                        //发送坐标，原车分辨率1280x720
                        int mX = (int) (event.getX() / 1024.0 * 1280.0);
                        int mY = (int) (event.getY() / 600.0 * 720.0);
                        byte[] data = new byte[8];
                        data[0] = 0x06;
                        data[1] = (byte) 0x2C;
                        data[2] = 0x00;
                        data[3] = (byte) (mX >> 8);
                        data[4] = (byte) (mX & 0xff);
                        data[5] = (byte) (mY >> 8);
                        data[6] = (byte) (mY & 0xff);
                        sendCmdToCan(data, data.length);
                        break;
                }
            }
        });

        initSetting();
        nCanMessageWindow = new CanMessageWindow(R.layout.can_warning_layout);
        nCanMessageWindow.setTextSize(16);
        //发送车型 0x24
        mHandler.postDelayed(
                new Runnable() {
                    @Override
                    public void run() {
                        byte[] cmd = new byte[4];
                        cmd[0] = 0x02;
                        cmd[1] = 0x24;
                        cmd[3] = 0x41;
                        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_SUZUKI_22SCROOS_L){
                            cmd[2] = 0x01;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_SUZUKI_22SCROOS_M){
                            cmd[2] = 0x02;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_SUZUKI_22SCROOS_H){
                            cmd[2] = 0x03;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_SUZUKI_23BALENO){
                            cmd[2] = 0x04;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_SUZUKI_23FRONT){
                            cmd[2] = 0x05;
                        }
                        sendCmdToCan(cmd, cmd.length);
                    }
                }
                , 2000);
    }

    // 中控设置
    private ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }
    private ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    private IMenuItem menuSetting =new MenuItem();

    ISettingItem item_6F01 = new SettingItem();
    String[][] str_6F01 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.str_associated_with_door),getStr(R.string.str_associated_lights_door)},
            {"046F0100FFFF", "046F0101FFFF", "046F0102FFFF"}};

    ISettingItem item_6F02 = new SettingItem();
    String[][] str_6F02 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F0200FFFF", "046F0201FFFF"}};

    ISettingItem item_6F11 = new SettingItem();
    String[][] str_6F11 = {
            {getStr(R.string.hwt_cycle_once), getStr(R.string.hw_gm_open),},
            {"046F1100FFFF", "046F1101FFFF"}};
    ISettingItem item_6F12 = new SettingItem();
    String[][] str_6F12 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F1200FFFF", "046F1201FFFF"}};

    ISettingItem item_6F21 = new SettingItem();
    String[][] str_6F21 = {
            {getStr(R.string.hw_cq_comfort), getStr(R.string.hw_cq_standard), getStr(R.string.Eco),},
            {"046F2100FFFF", "046F2101FFFF", "046F2101FFFF"}};

    ISettingItem item_6F31 = new SettingItem();
    String[][] str_6F31 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F3100FFFF", "046F3101FFFF"}};
    ISettingItem item_6F32 = new SettingItem();
    String[][] str_6F32 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F3200FFFF", "046F3201FFFF"}};
    ISettingItem item_6F33 = new SettingItem();
    String[][] str_6F33 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F3300FFFF", "046F3301FFFF"}};
    ISettingItem item_6F34 = new SettingItem();
    String[][] str_6F34 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F3400FFFF", "046F3401FFFF"}};
    ISettingItem item_6F35 = new SettingItem();
    String[][] str_6F35 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F3500FFFF", "046F3501FFFF"}};
    ISettingItem item_6F36 = new SettingItem();
    String[][] str_6F36 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F3600FFFF", "046F3601FFFF"}};
    ISettingItem item_6F37 = new SettingItem();
    String[][] str_6F37 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F3700FFFF", "046F3701FFFF"}};
    ISettingItem item_6F38 = new SettingItem();
    String[][] str_6F38 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F3800FFFF", "046F3801FFFF"}};

    ISettingItem item_6F41 = new SettingItem();
    String[][] str_6F41 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F4100FFFF", "046F4101FFFF"}};

    ISettingItem item_6F51 = new SettingItem();
    String[][] str_6F51 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F5100FFFF", "046F5101FFFF"}};

    ISettingItem item_6F52 = new SettingItem();
    String[][] str_6F52 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F5200FFFF", "046F5201FFFF"}};

    ISettingItem item_6F53 = new SettingItem();
    String[][] str_6F53 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),},
            {"046F5300FFFF", "046F5301FFFF"}};

    ISettingItem item_language = new SettingItem();
    String[][] str_Language = {
            {getStr(R.string.English), getStr(R.string.Chinese),getStr(R.string.German),
                    getStr(R.string.Italian), getStr(R.string.French),getStr(R.string.Swedish),
                    getStr(R.string.Spanish), getStr(R.string.Dutch),getStr(R.string.Portuguese),
                    getStr(R.string.Norwegian),getStr(R.string.finnish),getStr(R.string.danish),
                    getStr(R.string.greek),getStr(R.string.raise_language_arabic),getStr(R.string.Turkish),
                    getStr(R.string.Russian),getStr(R.string.rome),getStr(R.string.ykpaihcbka),
                    getStr(R.string.Polish),getStr(R.string.slovak),getStr(R.string.Czech),
                    getStr(R.string.magyar),getStr(R.string.Serbian),getStr(R.string.Brazil),
                    getStr(R.string.hrvatski),getStr(R.string.bulgarian),getStr(R.string.eesti),
                    getStr(R.string.flemish),getStr(R.string.str_lan_hebrew),getStr(R.string.India),
                    getStr(R.string.str_lan_persia),getStr(R.string.Latvian),getStr(R.string.Lithuanian),
                    getStr(R.string.Slovenscina),getStr(R.string.str_espanol_america)},
            {"029A0101", "029A0102","029A0103", "029A0104",
                    "029A0105", "029A0106","029A0107", "029A0108",
                    "029A0109", "029A010B","029A010C", "029A010D",
                    "029A010E", "029A010F","029A0110", "029A0112",
                    "029A0114", "029A0116","029A0117", "029A0118",
                    "029A0119", "029A011A","029A011C", "029A011D",
                    "029A011F", "029A0120","029A0121", "029A0122",
                    "029A0123", "029A0124","029A0125", "029A0126",
                    "029A0127", "029A0128","029A0129", }};

    private void initSetting(){
        item_6F01.setItemTitle(getStr(R.string.str_foot_lamp));
        item_6F01.setItemDialogStr(str_6F01);

        item_6F02.setItemTitle(getStr(R.string.str_one_key_steering));
        item_6F02.setItemDialogStr(str_6F02);

        item_6F11.setItemTitle(getStr(R.string.DoorUnlock));
        item_6F11.setItemDialogStr(str_6F11);

        item_6F12.setItemTitle(getStr(R.string.raise_ford_beep));
        item_6F12.setItemDialogStr(str_6F12);

        item_6F21.setItemTitle(getStr(R.string.str_idle_air_mode));
        item_6F21.setItemDialogStr(str_6F21);

        item_6F31.setItemTitle(getStr(R.string.str_vehicle_alarm));
        item_6F31.setItemDialogStr(str_6F31);

        item_6F32.setItemTitle(getStr(R.string.Peugeot_CarDoorSelect));
        item_6F32.setItemDialogStr(str_6F32);

        item_6F33.setItemTitle(getStr(R.string.car_handlebrake));
        item_6F33.setItemDialogStr(str_6F33);

        item_6F34.setItemTitle(getStr(R.string.seat_belt_tips));
        item_6F34.setItemDialogStr(str_6F34);

        item_6F35.setItemTitle(getStr(R.string.str_low_oil_content));
        item_6F35.setItemDialogStr(str_6F35);

        item_6F36.setItemTitle(getStr(R.string.str_car_keys_are_dead));
        item_6F36.setItemDialogStr(str_6F36);

        item_6F37.setItemTitle(getStr(R.string.hw_bk_care_ice));
        item_6F37.setItemDialogStr(str_6F37);

        item_6F38.setItemTitle(getStr(R.string.TPMS));
        item_6F38.setItemDialogStr(str_6F38);

        item_6F41.setItemTitle(getStr(R.string.str_vehicle_warning));
        item_6F41.setItemDialogStr(str_6F41);

        item_6F51.setItemTitle(getStr(R.string.factory_reset));
        item_6F51.setItemDialogStr(str_6F51);

        item_6F52.setItemTitle(getStr(R.string.str_clearing_mileage_history) + "-Trip");
        item_6F52.setItemDialogStr(str_6F52);

        item_6F53.setItemTitle(getStr(R.string.str_clearing_mileage_history) + "-" + getStr(R.string.SelfrefuelingStr));
        item_6F53.setItemDialogStr(str_6F53);

        item_language.setItemTitle(getStr(R.string.HDF1_Language));
        item_language.setItemDialogStr(str_Language);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_language);
        settingList = addToSettingItem(settingList, item_6F01);
        settingList = addToSettingItem(settingList, item_6F02);
        settingList = addToSettingItem(settingList, item_6F11);
        settingList = addToSettingItem(settingList, item_6F12);
        settingList = addToSettingItem(settingList, item_6F21);
        settingList = addToSettingItem(settingList, item_6F31);
        settingList = addToSettingItem(settingList, item_6F32);
        settingList = addToSettingItem(settingList, item_6F33);
        settingList = addToSettingItem(settingList, item_6F34);
        settingList = addToSettingItem(settingList, item_6F35);
        settingList = addToSettingItem(settingList, item_6F36);
        settingList = addToSettingItem(settingList, item_6F37);
        settingList = addToSettingItem(settingList, item_6F38);
        settingList = addToSettingItem(settingList, item_6F41);
        settingList = addToSettingItem(settingList, item_6F51);
        settingList = addToSettingItem(settingList, item_6F52);
        settingList = addToSettingItem(settingList, item_6F53);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS },
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_power_n, R.string.main_power},
            {R.drawable.can_panorama, R.string.panoram},
    };

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_Raise_Toyota();
        }
        return mCanbusData;
    }

    @Override
    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if(imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_panorama) {
            sendStringCmd("02F20F01");
            handle360Video(true);
        } else if (imageID == R.drawable.can_power_n) {
            canActivity.switchFragment(Raise_ToyotaPowerFragment.class.getName());
        }
    }

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
    }

    @Override
    public void RequestData() {
        byte[] RequestData = new byte[5];
        RequestData[0] = 0x03;
        RequestData[1] = (byte) 0x6A;
        RequestData[2] = 0x05;
        sendCmdToCan(RequestData, RequestData.length);
    }

    private byte[] airArr = null;
    private byte[] radar_arr=null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[1] & 0xFF) {
            case 0x11:
                if ((pData[5] & 0xFF) == 0x01) {
                    handleSWCPress(pData[4] & 0xFF);
                } else {
                    handleSWCRelease(mCurrentSWCKeyCode);
                    prekeycode = 0x00;
                }
                readAngleInfo(pData[8],pData[9]);
                break;
            case 0x12:
                readDoorInfo(pData,size);
                break;
            case 0x13:
            case 0x16:
            case 0x17:
                readCarInfo(pData,size);
                break;
            case (byte)0x3F:
                readPowerInfo(pData,size);
                break;
            case 0x31:
                if(!Util.checkDiff(pData,airArr,pData[0],2)) 	{
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x41:
                if(!Util.checkDiff(pData,radar_arr,pData[0],2))
                {
                    return false;
                }
                radar_arr=pData;
                ReadRadarInfo(pData, size);
                break;
            case 0x48:
                tpmsList.clear();
                ReadTpmsWarnInfo(pData, size);
                break;
            case 0x61:
                readSetting(pData,size);
                break;
            case 0xF0:
                updateVersionInfo(mCanbusData,pData, size);
                break;
            case (byte)0x1A:
                read360Info(pData, size);
                break;
            case 0xE8:
                readOther360Info(pData,size);
                break;
        }
        return false;
    }

    private void readPowerInfo(byte[] pData, int size){
        if(Util.getData(pData[8],4,7) == 0){
            mCanbusData.mMotorToWheel = 0;
        }else {
            mCanbusData.mMotorToWheel = 1;
        }

        if(Util.getData(pData[9],6,7) == 0){
            mCanbusData.mWheelToMotor = 0;
            mCanbusData.mEngineToWheel = 0;
        }else if(Util.getData(pData[9],6,7) == 1){
            mCanbusData.mWheelToMotor = 1;
            mCanbusData.mEngineToWheel = 0;
        }else {
            mCanbusData.mEngineToWheel = 1;
            mCanbusData.mWheelToMotor = 0;
        }

        if(Util.getData(pData[10],6,7) == 0){
            mCanbusData.mMotorToBattery = 0;
            mCanbusData.mBatteryToMotor = 0;
        }else if(Util.getData(pData[10],6,7) == 1){
            mCanbusData.mMotorToBattery = 1;
            mCanbusData.mBatteryToMotor = 0;
        }else if(Util.getData(pData[10],6,7) == 2) {
            mCanbusData.mBatteryToMotor = 1;
            mCanbusData.mMotorToBattery = 0;
        }

        mCanbusData.mBattery = (pData[13] & 0xff)/12;
        NotifyUI(mCanbusData, 0x1F);
    }

    private void readOther360Info(byte[] pData,int size){
        if( (pData[6] & 0xff) == 0x01){
            handle360Video(true);
        }else {
            handle360Video(false);
        }
    }

    private void read360Info(byte[] pData, int size){
        if( !isHasDoorInfo ){
            read360DoorInfo(pData, size);
        }

        if( !isHasAngleInfo ){
            readAngleInfo(pData[8], pData[9]);
        }

        if( (pData[10] & 0xff) == 1){
            handle360Video(true);
        }else {
            handle360Video(false);
        }
    }


    private void readSetting(byte[] pData, int size){
        item_6F01.setItemIndex(Util.getData(pData[2],0,1));
        item_6F02.setItemIndex(Util.getData(pData[2],2));
        item_6F11.setItemIndex(Util.getData(pData[3],0));
        item_6F12.setItemIndex(Util.getData(pData[3],1));
        item_6F21.setItemIndex(Util.getData(pData[4],0,1));

        item_6F31.setItemIndex(Util.getData(pData[5],0));
        item_6F32.setItemIndex(Util.getData(pData[5],1));
        item_6F33.setItemIndex(Util.getData(pData[5],2));
        item_6F34.setItemIndex(Util.getData(pData[5],3));
        item_6F35.setItemIndex(Util.getData(pData[5],4));
        item_6F36.setItemIndex(Util.getData(pData[5],5));
        item_6F37.setItemIndex(Util.getData(pData[5],6));
        item_6F38.setItemIndex(Util.getData(pData[5],7));

        item_6F41.setItemIndex(Util.getData(pData[6],0));

        String strWarning = getStr(R.string.main_canwarn) + ":";
        if(Util.getData(pData[5],0) == 1){
            if(Util.getData(pData[7],1) == 1 && item_6F32.getItemIndex() == 1 ) {
                strWarning += getStr(R.string.str_door_opening) + " ";
            }
            if(Util.getData(pData[7],2) == 1 && item_6F33.getItemIndex() == 1){
                strWarning += getStr(R.string.str_handbrake) + " ";
            }
            if(Util.getData(pData[7],3) == 1 && item_6F34.getItemIndex() == 1){
                strWarning += getStr(R.string.car_belt) + " ";
            }
            if(Util.getData(pData[7],4) == 1 && item_6F35.getItemIndex() == 1){
                strWarning += getStr(R.string.str_low_oil_content) + " ";
            }
            if(Util.getData(pData[7],5) == 1 && item_6F36.getItemIndex() == 1){
                strWarning += getStr(R.string.str_car_keys_are_dead) + " ";
            }
            if(Util.getData(pData[7],6) == 1 && item_6F37.getItemIndex() == 1){
                strWarning += getStr(R.string.str_icy_road_surface) + " ";
            }
            if(Util.getData(pData[7],7) == 1 && item_6F38.getItemIndex() == 1){
                strWarning += getStr(R.string.UnitPress) + " ";
            }
        }

        if(Util.getData(pData[6],0) == 1){
            if(Util.getData(pData[8],1) == 1 && item_6F41.getItemIndex() == 1){
                strWarning += getStr(R.string.str_checking_engine) + " ";
            }
            if(Util.getData(pData[8],2) == 1 && item_6F41.getItemIndex() == 1){
                strWarning += getStr(R.string.str_transmission_anomalies) + " ";
            }

            if(Util.getData(pData[8],3) == 1 && item_6F41.getItemIndex() == 1){
                strWarning += getStr(R.string.str_airbag_failure) + " ";
            }
            if(Util.getData(pData[8],4) == 1 && item_6F41.getItemIndex() == 1){
                strWarning += getStr(R.string.str_engine_temperature_high) + " ";
            }
            if(Util.getData(pData[8],5) == 1 && item_6F41.getItemIndex() == 1){
                strWarning += "EPS error"+ " ";
            }
            if(Util.getData(pData[8],6) == 1 && item_6F41.getItemIndex() == 1){
                strWarning += "ESP error" + " ";
            }
        }

        if( (Util.getData(pData[5],0) == 1 && (pData[7] & 0xff) != 0x00)
                || (Util.getData(pData[6],0) == 1 &&  (pData[8] & 0xff) != 0x00)){
            nCanMessageWindow.strWarning = strWarning;
            nCanMessageWindow.RefreshWithoutTimeout();
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[0]);
    }

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }
    ArrayList<ICarInfoItem> myCarInfoList =null;
    ICarInfoItem item_Current_AvageOil = new CarInfoItem();
    ICarInfoItem item_Current_InstantOil = new CarInfoItem();
    ICarInfoItem item_Current_AvageSpeed = new CarInfoItem();
    ICarInfoItem item_Current_CruisingRange = new CarInfoItem();
    ICarInfoItem item_Current_Mileage = new CarInfoItem();
    ICarInfoItem item_Current_Time = new CarInfoItem();

    ICarInfoItem item_trip1_mile = new CarInfoItem();
    ICarInfoItem item_trip2_mile = new CarInfoItem();
    ICarInfoItem item_trip3_mile = new CarInfoItem();
    ICarInfoItem item_trip4_mile = new CarInfoItem();
    ICarInfoItem item_trip5_mile = new CarInfoItem();
    ICarInfoItem item_trip1_consumption = new CarInfoItem();
    ICarInfoItem item_trip2_consumption = new CarInfoItem();
    ICarInfoItem item_trip3_consumption = new CarInfoItem();
    ICarInfoItem item_trip4_consumption = new CarInfoItem();
    ICarInfoItem item_trip5_consumption = new CarInfoItem();

    ICarInfoItem item_refuelling1_mile = new CarInfoItem();
    ICarInfoItem item_refuelling2_mile = new CarInfoItem();
    ICarInfoItem item_refuelling3_mile = new CarInfoItem();
    ICarInfoItem item_refuelling4_mile = new CarInfoItem();
    ICarInfoItem item_refuelling5_mile = new CarInfoItem();
    ICarInfoItem item_refuelling1_consumption = new CarInfoItem();
    ICarInfoItem item_refuelling2_consumption = new CarInfoItem();
    ICarInfoItem item_refuelling3_consumption = new CarInfoItem();
    ICarInfoItem item_refuelling4_consumption = new CarInfoItem();
    ICarInfoItem item_refuelling5_consumption = new CarInfoItem();

    ICarInfoItem item_battyer = new CarInfoItem();
    private void readCarInfo(byte[] pData,int size){

        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }

        if( (pData[1] & 0xFF) == 0x13 ){
            float valueCurrentAvageOil = ((pData[2] & 0xff) * 256 + (pData[3] & 0xff))  * 0.1f;
            item_Current_AvageOil.setTitle(getStr(R.string.str_current_mileage) + "-" + getStr(R.string.str_average_consumption));
            if( (pData[2] & 0xff) == 0xff && (pData[3] & 0xff) == 0xff){
                item_Current_AvageOil.setValue("--");
            }else {
                item_Current_AvageOil.setValue(String.format("%.1f",valueCurrentAvageOil) + "kWh/100km");
            }
            if(!myCarInfoList.contains(item_Current_AvageOil)){
                myCarInfoList.add(item_Current_AvageOil);
            }

            float valueCurrentInstantoil = ((pData[4] & 0xff) * 256 + (pData[5] & 0xff)) * 0.1f;
            item_Current_InstantOil.setTitle(getStr(R.string.str_current_mileage) + "-" + getStr(R.string.str_instantaneous_consumption));
            if( (pData[4] & 0xff) == 0xff && (pData[5] & 0xff) == 0xff){
                item_Current_InstantOil.setValue("--");
            }else {
                item_Current_InstantOil.setValue(String.format("%.1f",valueCurrentInstantoil) + "kWh/100km");
            }
            if(!myCarInfoList.contains(item_Current_InstantOil)){
                myCarInfoList.add(item_Current_InstantOil);
            }

            float valueCurrentAvageSpeed = ((pData[6] & 0xff) * 256 + (pData[7] & 0xff)) * 0.1f;
            item_Current_AvageSpeed.setTitle(getStr(R.string.str_current_mileage) + "-" + getStr(R.string.raise_average_speed));
            if( (pData[6] & 0xff) == 0xff && (pData[7] & 0xff) == 0xff){
                item_Current_AvageSpeed.setValue("--");
            }else {
                item_Current_AvageSpeed.setValue(String.format("%.1f",valueCurrentAvageSpeed) + "km/h");
            }
            if(!myCarInfoList.contains(item_Current_AvageSpeed)){
                myCarInfoList.add(item_Current_AvageSpeed);
            }

            float valueCurrentLeftTrip = ((pData[8] & 0xff) * 256 + (pData[9] & 0xff)) * 0.1f;
            item_Current_CruisingRange.setTitle(getStr(R.string.str_current_mileage) + "-" + getStr(R.string.raise_available_trip));
            if( (pData[8] & 0xff) == 0xff && (pData[9] & 0xff) == 0xff){
                item_Current_CruisingRange.setValue("--");
            }else {
                item_Current_CruisingRange.setValue(String.format("%.1f",valueCurrentLeftTrip) + "km/h");
            }
            if(!myCarInfoList.contains(item_Current_CruisingRange)){
                myCarInfoList.add(item_Current_CruisingRange);
            }

            float valueCurrentSumMile = ( (pData[10] & 0xff) * 256 * 256 + (pData[11] & 0xff) * 256 + (pData[12] & 0xff)) * 0.1f;
            item_Current_Mileage.setTitle(getStr(R.string.str_current_mileage) + "-" + getStr(R.string.hw_bk_sum_mile));
            if( (pData[10] & 0xff) == 0xff && (pData[11] & 0xff) == 0xff && (pData[12] & 0xff) == 0xff ){
                item_Current_Mileage.setValue("--");
            }else {
                item_Current_Mileage.setValue(String.format("%.1f",valueCurrentSumMile) + "km/h");
            }
            if(!myCarInfoList.contains(item_Current_Mileage)){
                myCarInfoList.add(item_Current_Mileage);
            }

            float valueCurrentTimeHour = ((pData[13] & 0xff) * 256 + (pData[14] & 0xff) )* 0.1f;
            float valueCurrentTimeMin = (pData[15] & 0xff) / 6 * 0.1f;
            item_Current_Time.setTitle(getStr(R.string.str_current_mileage) + "-" + getStr(R.string.drivingtime));
            if( (pData[13] & 0xff) == 0xff && (pData[14] & 0xff) == 0xff && (pData[15] & 0xff) == 0xff ){
                item_Current_Time.setValue("--");
            }else {
                item_Current_Time.setValue(String.format("%.1f",valueCurrentTimeHour + valueCurrentTimeMin) + "H");
            }
            if(!myCarInfoList.contains(item_Current_Time)){
                myCarInfoList.add(item_Current_Time);
            }
        }else if( (pData[1] & 0xFF) == 0x16 ){
            item_trip1_mile.setTitle("Trip1 - " + getStr(R.string.trip));
            item_trip1_mile.setValue( (pData[2] & 0xff) * 256 + (pData[3] & 0xff) + "km");
            if(!myCarInfoList.contains(item_trip1_mile)){
                myCarInfoList.add(item_trip1_mile);
            }

            item_trip2_mile.setTitle("Trip2 - " + getStr(R.string.trip));
            item_trip2_mile.setValue( (pData[4] & 0xff) * 256 + (pData[5] & 0xff) + "km");
            if(!myCarInfoList.contains(item_trip2_mile)){
                myCarInfoList.add(item_trip2_mile);
            }

            item_trip3_mile.setTitle("Trip3 - " + getStr(R.string.trip));
            item_trip3_mile.setValue( (pData[6] & 0xff) * 256 + (pData[7] & 0xff) + "km");
            if(!myCarInfoList.contains(item_trip3_mile)){
                myCarInfoList.add(item_trip3_mile);
            }

            item_trip4_mile.setTitle("Trip4 - " + getStr(R.string.trip));
            item_trip4_mile.setValue( (pData[8] & 0xff) * 256 + (pData[9] & 0xff) + "km");
            if(!myCarInfoList.contains(item_trip4_mile)){
                myCarInfoList.add(item_trip4_mile);
            }

            item_trip5_mile.setTitle("Trip5 - " + getStr(R.string.trip));
            item_trip5_mile.setValue( (pData[10] & 0xff) * 256 + (pData[11] & 0xff) + "km");
            if(!myCarInfoList.contains(item_trip5_mile)){
                myCarInfoList.add(item_trip5_mile);
            }

            item_trip1_consumption.setTitle("Trip1 - " + getStr(R.string.instrument_select6));
            float trip1ConsumptionValue = ((pData[12] & 0xff) * 256 + (pData[13] & 0xff)) * 0.1f;
            item_trip1_consumption.setValue(String.format("%.1f",trip1ConsumptionValue) + "km/L");
            if(!myCarInfoList.contains(item_trip1_consumption)){
                myCarInfoList.add(item_trip1_consumption);
            }

            item_trip2_consumption.setTitle("Trip2 - " + getStr(R.string.instrument_select6));
            float trip2ConsumptionValue = ((pData[14] & 0xff) * 256 + (pData[15] & 0xff)) * 0.1f;
            item_trip2_consumption.setValue(String.format("%.1f",trip2ConsumptionValue) + "km/L");
            if(!myCarInfoList.contains(item_trip2_consumption)){
                myCarInfoList.add(item_trip2_consumption);
            }

            item_trip3_consumption.setTitle("Trip3 - " + getStr(R.string.instrument_select6));
            float trip3ConsumptionValue = ((pData[16] & 0xff) * 256 + (pData[17] & 0xff)) * 0.1f;
            item_trip3_consumption.setValue( String.format("%.1f",trip3ConsumptionValue) + "km/L");
            if(!myCarInfoList.contains(item_trip3_consumption)){
                myCarInfoList.add(item_trip3_consumption);
            }

            item_trip4_consumption.setTitle("Trip4 - " + getStr(R.string.instrument_select6));
            float trip4ConsumptionValue = Util.get2byteToInt(pData[18],pData[19])* 0.1f;
            item_trip4_consumption.setValue(String.format("%.1f",trip4ConsumptionValue)  + "km/L");
            if(!myCarInfoList.contains(item_trip4_consumption)){
                myCarInfoList.add(item_trip4_consumption);
            }

            item_trip5_consumption.setTitle("Trip5 - " + getStr(R.string.instrument_select6));
            float trip5ConsumptionValue = Util.get2byteToInt(pData[20],pData[21])* 0.1f;
            item_trip5_consumption.setValue(String.format("%.1f",trip5ConsumptionValue) + "km/L");
            if(!myCarInfoList.contains(item_trip5_consumption)){
                myCarInfoList.add(item_trip5_consumption);
            }
        }else if( (pData[1] & 0xFF) == 0x17 ){
            item_refuelling1_mile.setTitle(getStr(R.string.str_refuelling) + "1 - " + getStr(R.string.trip));
            item_refuelling1_mile.setValue( (pData[2] & 0xff) * 256 + (pData[3] & 0xff) + "km");
            if(!myCarInfoList.contains(item_refuelling1_mile)){
                myCarInfoList.add(item_refuelling1_mile);
            }

            item_refuelling2_mile.setTitle(getStr(R.string.str_refuelling) + "2 - " + getStr(R.string.trip));
            item_refuelling2_mile.setValue( (pData[4] & 0xff) * 256 + (pData[5] & 0xff) + "km");
            if(!myCarInfoList.contains(item_refuelling2_mile)){
                myCarInfoList.add(item_refuelling2_mile);
            }

            item_refuelling3_mile.setTitle(getStr(R.string.str_refuelling) + "3 - " + getStr(R.string.trip));
            item_refuelling3_mile.setValue( (pData[6] & 0xff) * 256 + (pData[7] & 0xff) + "km");
            if(!myCarInfoList.contains(item_refuelling3_mile)){
                myCarInfoList.add(item_refuelling3_mile);
            }

            item_refuelling4_mile.setTitle(getStr(R.string.str_refuelling) + "4 - " + getStr(R.string.trip));
            item_refuelling4_mile.setValue( (pData[8] & 0xff) * 256 + (pData[9] & 0xff) + "km");
            if(!myCarInfoList.contains(item_refuelling4_mile)){
                myCarInfoList.add(item_refuelling4_mile);
            }

            item_refuelling5_mile.setTitle(getStr(R.string.str_refuelling) + "5 - " + getStr(R.string.trip));
            item_refuelling5_mile.setValue( (pData[10] & 0xff) * 256 + (pData[11] & 0xff) + "km");
            if(!myCarInfoList.contains(item_refuelling5_mile)){
                myCarInfoList.add(item_refuelling5_mile);
            }

            item_refuelling1_consumption.setTitle(getStr(R.string.str_refuelling) + "1 - " + getStr(R.string.instrument_select6));
            float refuelling1Value =  Util.get2byteToInt(pData[12],pData[13])* 0.1f;
            item_refuelling1_consumption.setValue(String.format("%.1f",refuelling1Value) + "km/L");
            if(!myCarInfoList.contains(item_refuelling1_consumption)){
                myCarInfoList.add(item_refuelling1_consumption);
            }

            item_refuelling2_consumption.setTitle(getStr(R.string.str_refuelling) + "2 - " + getStr(R.string.instrument_select6));
            float refuelling2Value =  Util.get2byteToInt(pData[14],pData[15])* 0.1f;
            item_refuelling2_consumption.setValue(String.format("%.1f",refuelling2Value) + "km/L");
            if(!myCarInfoList.contains(item_refuelling2_consumption)){
                myCarInfoList.add(item_refuelling2_consumption);
            }

            item_refuelling3_consumption.setTitle(getStr(R.string.str_refuelling) + "3 - " + getStr(R.string.instrument_select6));
            float refuelling3Value =  Util.get2byteToInt(pData[16],pData[17])* 0.1f;
            item_refuelling3_consumption.setValue(String.format("%.1f",refuelling3Value) + "km/L");
            if(!myCarInfoList.contains(item_refuelling3_consumption)){
                myCarInfoList.add(item_refuelling3_consumption);
            }

            item_refuelling4_consumption.setTitle(getStr(R.string.str_refuelling) + "4 - " + getStr(R.string.instrument_select6));
            float refuelling4Value =  Util.get2byteToInt(pData[18],pData[19])* 0.1f;
            item_refuelling4_consumption.setValue(String.format("%.1f",refuelling4Value) + "km/L");
            if(!myCarInfoList.contains(item_refuelling4_consumption)){
                myCarInfoList.add(item_refuelling4_consumption);
            }

            item_refuelling5_consumption.setTitle(getStr(R.string.str_refuelling) + "5 - " + getStr(R.string.instrument_select6));
            float refuelling5Value =  Util.get2byteToInt(pData[20],pData[21])* 0.1f;
            item_refuelling5_consumption.setValue(String.format("%.1f",refuelling5Value) + "km/L");
            if(!myCarInfoList.contains(item_refuelling5_consumption)){
                myCarInfoList.add(item_refuelling5_consumption);
            }
        }else if( (pData[1] & 0xFF) == 0x3F ){
            item_battyer.setTitle(getStr(R.string.bnr_ht_battyer));
            item_battyer.setValue(pData[13] + "%");
            if(!myCarInfoList.contains(item_battyer)){
                myCarInfoList.add(item_battyer);
            }
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    int old_door_data;
    private void readDoorInfo(byte[] pData, int size) {

        mDoorView.mFrontLeft = Util.getData(pData[4], 7);
        mDoorView.mFrontRight = Util.getData(pData[4], 6);
        mDoorView.mRearLeft = Util.getData(pData[4], 5);
        mDoorView.mRearRight = Util.getData(pData[4], 4);
        mDoorView.mRear = Util.getData(pData[4], 3);

        int nIsHasOneOpen =  + mDoorView.mRear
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

    int old_door_data_360;
    private void read360DoorInfo(byte[] pData, int size) {

        mDoorView.mFrontLeft = Util.getData(pData[3], 7);
        mDoorView.mFrontRight = Util.getData(pData[3], 6);
        mDoorView.mRearLeft = Util.getData(pData[3], 5);
        mDoorView.mRearRight = Util.getData(pData[3], 4);
        mDoorView.mRear = Util.getData(pData[3], 3);
        mDoorView.mFront = Util.getData(pData[3], 2);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;

        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data_360 != Util.getData(pData[3], 2, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data_360 = Util.getData(pData[3], 2, 7);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mRadarVedioView.mRearLeft = getRadarLevelFormDis(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
        mRadarVedioView.mRearMidRight =getRadarLevelFormDis(pData[4]);
        mRadarVedioView.mRearRight =getRadarLevelFormDis(pData[5]);
        mFrontRadarView.mRearLeft = getRadarLevelFormDis(pData[2]);
        mFrontRadarView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
        mFrontRadarView.mRearMidRight =getRadarLevelFormDis(pData[4]);
        mFrontRadarView.mRearRight =getRadarLevelFormDis(pData[5]);

        mRadarVedioView.mFrontLeft = getRadarLevelFormDis(pData[6]);
        mRadarVedioView.mFrontMidLeft = getRadarLevelFormDis(pData[7]);
        mRadarVedioView.mFrontMidRight = getRadarLevelFormDis(pData[8]);
        mRadarVedioView.mFrontRight = getRadarLevelFormDis(pData[9]);
        mFrontRadarView.mFrontLeft = getRadarLevelFormDis(pData[6]);
        mFrontRadarView.mFrontMidLeft = getRadarLevelFormDis(pData[7]);
        mFrontRadarView.mFrontMidRight =getRadarLevelFormDis(pData[8]);
        mFrontRadarView.mFrontRight = getRadarLevelFormDis(pData[9]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
        else {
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
    private int getRadarLevelFormDis(int data){
        int radarData = 0;
        radarData=data&0xff;
        int level=0 ;
        if(radarData==1){
            level=7;
        }else if(radarData==2){
            level=6;
        }else if(radarData==3){
            level=5;
        }else if(radarData==4){
            level=4;
        }else if(radarData==5){
            level=3;
        }else if(radarData==6){
            level=1;
        } else{
            level=8;
        }
        return level;
    }
    private int prekeycode = 0x00;
    @Override
    public void handleSWCPress(int keycode) {
        if (keycode == prekeycode) {
            return;
        }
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
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
        }
    }

    @Override
    public void handleSWCLongPress() {
        // TODO Auto-generated method stub
        mSWCKeyIntervalTime = System.currentTimeMillis();
        super.handleSWCLongPress();
    }

    @Override
    public void handleSWCRelease(int keycode) {
        if (mbSWCLongPress) {
            mbSWCLongPress = false;
            mHandler.removeMessages(SWC_LONG_PRESS);
            mCurrentSWCKeyCode = 0;
            mSWCKeyIntervalTime = 0;
            return;
        }
        mHandler.removeMessages(SWC_LONG_PRESS);
        if (keycode == OpandoraKeyIndex.KEY_POWER) {
            keycode = OpandoraKeyIndex.KEY_MUTE;
        }
        if (keycode != 0x00) {
            PerformSWCKey(keycode);
        }
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
                             int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
                             String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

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
        sendTimeInfo();
    }

    private void sendTimeInfo(){
        String strTimeFormat = android.provider.Settings.System.getString(mServiceContext.getContentResolver(),android.provider.Settings.System.TIME_12_24);
        Calendar mCalendar = Calendar.getInstance();
        int year = mCalendar.get(Calendar.YEAR) - 2000;
        int month = mCalendar.get(Calendar.MONTH)+1;
        int day = mCalendar.get(Calendar.DAY_OF_MONTH);
        int hour = mCalendar.get(Calendar.HOUR_OF_DAY);
        if(strTimeFormat != null && strTimeFormat.equals("12")) {
            if (hour > 12) {
                hour %= 12;
            }
        }
        int minute = mCalendar.get(Calendar.MINUTE);
        byte[] data = new byte[12];
        data[0] = (byte) 0x0A;
        data[1] = (byte) 0xCB;
        data[2] = (byte) 0x00;
        data[3] = (byte) hour;
        data[4] = (byte) minute;
        data[5] = (byte) 0x00;
        data[6] = (byte) 0x00;
        if(strTimeFormat != null && strTimeFormat.equals("12")) {
            data[7] = 0;
        }else{
            data[7] = 1;
        }
        data[8] = (byte) year;
        data[9] = (byte) month;
        data[10] = (byte) day;
        data[11] = 0x01;//YYYY-MM-DD
        if(mCalendar.get(Calendar.SECOND)%30 == 0){
            sendCmdToCan(data,data.length);
        }
    }

    private String dealTheTemp(byte pData) {
        if(pData == 0xff) {
            return "-.-";
        }
        return  Util.get1byteToShort(pData)-50+"";
    }

    private String dealTheBar(byte pData,int unitIndex) {
        if(pData == 0xff) {
            return "-.-";
        }
        short bar = Util.get1byteToShort(pData);
        if(unitIndex == 0) {
            return  String.format("%.4f",bar*1.3725);
        }
        return  String.format("%.3f",bar*3.137);
    }

    private ITpms dealITpms(int iTpmsIndex) {
        ITpms t_ITpms = null;
        if(iTpmsIndex == 1) {
            t_ITpms = front_left_tpms;
        }else  if(iTpmsIndex == 2) {
            t_ITpms = front_right_tpms;
        }else  if(iTpmsIndex == 3) {
            t_ITpms = rear_left_tpms;
        }else  if(iTpmsIndex == 4) {
            t_ITpms = rear_right_tpms;
        }else{
            t_ITpms = null;
        }
        return  t_ITpms;
    }

    private int dealITpmsIndex(ITpms iTpms) {
        int t_ITpms_index = 0;
        if(iTpms == front_left_tpms) {
            t_ITpms_index = MyContants.TYRE_FRONT_LEFT;
        }else  if(iTpms == front_right_tpms) {
            t_ITpms_index = MyContants.TYRE_FRONT_RIGHT;
        }else  if(iTpms == rear_left_tpms) {
            t_ITpms_index = MyContants.TYRE_REAR_LEFT;
        }else  if(iTpms == rear_right_tpms) {
            t_ITpms_index = MyContants.TYRE_REAR_RIGHT;
        }else{
            t_ITpms_index = 0;
        }
        return  t_ITpms_index;
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadTpmsWarnInfo(byte[] pData, int size) {

        tpmsList.clear();
        front_left_tpms.setPressureStr(String.format("%.1f", Util.get2byteToInt(pData[4],pData[5]) * 0.1f) + "KPa");
        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        front_left_tpms.setTyrePressMsg("");
        tpmsList.add(front_left_tpms);

        front_right_tpms.setPressureStr(String.format("%.1f", Util.get2byteToInt(pData[6],pData[7]) * 0.1f) + "KPa");
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        front_right_tpms.setTyrePressMsg("");
        tpmsList.add(front_right_tpms);

        rear_left_tpms.setPressureStr(String.format("%.1f", Util.get2byteToInt(pData[8],pData[9]) * 0.1f) + "KPa");
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        rear_left_tpms.setTyrePressMsg("");
        tpmsList.add(rear_left_tpms);

        rear_right_tpms.setPressureStr(String.format("%.1f", Util.get2byteToInt(pData[10],pData[11]) * 0.1f) + "KPa");
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        rear_right_tpms.setTyrePressMsg("");
        tpmsList.add(rear_right_tpms);

        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);
    }

    private void readAngleInfo(byte high, byte low) {
        int direction = -1;//右
        int eps = Util.get2byteToInt(high, low);
        if (Util.getData(high, 7) == 1) {
            direction = 1;//负数，左
            eps = 65536 - eps;
        }
        eps /= 10;// -540  0  540
        if (eps > 54) {
            eps = 54;
        }
        if (CanRadarVedioWindow.getInst() != null) {
            CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
        }
    }

    int old_outdoor_data = 0;
    int old_outdoor_data_inner = 0;
    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 6, 6));
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.AC(Util.getData(pData[3], 6, 6));
        if(Util.getData(pData[3], 4, 4)==1) {
            air_obj.cycleMode(1);
        }else {
            air_obj.cycleMode(2);
        }
        air_obj.frontDisFog(Util.getData(pData[4], 4, 4));
        air_obj.windMode(dealWindMode(pData[6]));
        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[7]);
        if ((pData[8] & 0xFF) == 0xFE) {
            air_obj.setLeftTemp("LOW");
            air_obj.setRightTemp("LOW");
        } else if ((pData[8] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
            air_obj.setRightTemp("HI");
        } else {
            air_obj.setLeftTemp(pData[8]*0.5 + "℃");
            air_obj.setRightTemp(pData[8]*0.5 + "℃");
        }

        int outdoorTemp_inner = pData[12];
        int outdoorTemp = pData[13];
        int outdoorData_inner = Util.get1byteToShort(pData[12]);
        int outdoorData = Util.get1byteToShort(pData[13]);
        if ((outdoorData != old_outdoor_data) || (outdoorData_inner != old_outdoor_data_inner)) {
            mCanbusData.outdoortemp = mServiceContext.getString(R.string.str_out_temp)+
                    String.format("%.1f", outdoorTemp*0.5-40) + mServiceContext.getString(R.string.Centigrade)
                    + mServiceContext.getString(R.string.str_inner_temp)+
                    String.format("%.1f", outdoorTemp_inner*0.5-40) + mServiceContext.getString(R.string.Centigrade);
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data = outdoorData;
            old_outdoor_data_inner = outdoorData_inner;
            return;
        }

        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)&& CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private int dealWindMode(int data) {
        switch(data) {
            case 0x00:
                return MyContants.WM_NULL;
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
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if(iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Language))){
            iSettingItem.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }

    @Override
    public void deal360() {
        sendStringCmd("02F20F01");
        handle360Video(true);
    }
}
