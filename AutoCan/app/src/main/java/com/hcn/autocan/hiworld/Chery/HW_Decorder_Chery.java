package com.hcn.autocan.hiworld.Chery;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Locale;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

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
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

public class HW_Decorder_Chery extends CanDataBaseDecorder {

    private final String TAG = "Chery";

    CanBaseData mCanbusData;

    private RadarOnClick mRadarOnClick = null;
    private FrontRadarWindow mFrontRadarView = null;

    int[][] CheryMenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
            { R.drawable.can_info, R.string.main_carinfo },
    };
    int[][] CheryMenuItemData_X70 = {
            {R.drawable.can_panorama, R.string.panoram},
            {R.drawable.can_dvr, R.string.main_dvr},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
            { R.drawable.can_info, R.string.main_carinfo },
    };

    private int mAirLeftTemp = 0x00;
    private int mAirRightTemp = 0x00;
    private int mOutsideTemp = 0x00;

    protected int mCurrentBoardKeyCode = 0;
    protected boolean mbBoardLongPress = false;
    public static final int BOARD_LONG_PRESS = 0x01;

    private int mKnobCounter = 0x00;

    private int mCurMinute = -1;

    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;

    SharedPreferencesUtil mSharedPreferencesUtil = null;

    int[] INVISIBLE_ID = {
            R.id.air_set_wind_up,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_front_glass,
    };

    int[] VISIBLE_ID_ARRIZOE = {
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_front_glass,
            R.id.air_set_wind_mode,
    };

    int[] VISIBLE_ID_X70 = {
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_ac_max,
            R.id.air_set_front_glass,
    };

    public HW_Decorder_Chery(Context mContext) {
        super(mContext);
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        air_obj=new AIR();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_JT_22X70){
            air_obj.setVisibleID(VISIBLE_ID_X70);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_23ARRIZOE){
            air_obj.setVisibleID(VISIBLE_ID_ARRIZOE);
        } else {
            air_obj.setVisibleID(VISIBLE_ID);
        }
        air_obj.setInvisibleID(INVISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);

        if (CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_TIGGO3||
                CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_TIGGO3X){
            mRadarVedioView.SetRadarDisplay(1, true);
            //CheryMenuItemData[0][0]=0x00;
        }else {
            mRadarVedioView.SetRadarDisplay(0, true);
            mRadarOnClick = new CheryRadarOnClick();
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
            mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
                //
                @Override
                public void OnTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {

                        int mX = (int) (event.getX() / Util.getResolutionX() * 1024);
                        int mY = (int) (event.getY() / Util.getResolutionY() * 600);

                        byte[] data = new byte[8];
                        data[0] = 0x06;
                        data[1] = 0x2C;
                        data[2] = 0x01;
                        data[3] = (byte) (mX / 256);
                        data[4] = (byte) (mX % 256);
                        data[5] = (byte) (mY / 256);
                        data[6] = (byte) (mY % 256);
                        data[7] = 0x00;// 保留
                        sendCmdToCan(data, data.length);
                    }
                    else if( event.getAction() == MotionEvent.ACTION_DOWN){
                        ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        camera_close=null;
                        layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl=null;
                        btn_360_front = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_360_right = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_360_left = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_360_rear = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        //售后20200925 坐标可以直接控制360 全景切换视角，不需要显示前后左右按钮控制。
//                        btn_360_front.setVisibility(View.GONE);
//                        btn_360_rear.setVisibility(View.GONE);
//                        btn_360_left.setVisibility(View.GONE);
//                        btn_360_right.setVisibility(View.GONE);

                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right).setVisibility(View.GONE);

                        mHandler.removeMessages(UPDATE_UI);
                        mHandler.sendEmptyMessage(UPDATE_UI);

                        mHandler.removeMessages(DISMISS_ICON);
                        mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                    }
                }
            });
            mRadarVedioView.SetRadarDisplay(0, true);
        }
        initSetting();
        mCanbusData = getCanbusData();
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new CanBaseData() {
            };
        }
        return mCanbusData;
    }

    //中控设置
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ISettingItem item_8C01 = new SettingItem();
    String[][] strArray01 = {
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C0100","028C0101"}
    };
    ISettingItem item_8C02 = new SettingItem();
    String[][] strArray02 ={
            {getStr(R.string.CheryLightOnly),getStr(R.string.CherySpeakerOnly),getStr(R.string.CheryLightSpeaker)},
            {"028C0200","028C0201","028C0202"}
    };
    ISettingItem item_8C03 = new SettingItem();

    ISettingItem item_8C04 = new SettingItem();
    String[][] strArray04={
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C0400","028C0401"}
    };
    ISettingItem item_8C05 = new SettingItem();
    String[][] strArray05 ={
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C0500","028C0501"}
    };
    ISettingItem item_8C06 = new SettingItem();
    String[][] strArray06={
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C0600","028C0601"}
    };
    ISettingItem item_8C07 = new SettingItem();

    ISettingItem item_8C08 = new SettingItem();
    String[][] strArray08 ={
            {"1","2","3","4","5","6","7","8","9","10"},
            {"028C0801","028C0802","028C0803","028C0804","028C0805","028C0806","028C0807","028C0808","028C0809","028C080A"}
    };

    ISettingItem item_8C09 = new SettingItem();
    String[][] strArray09 ={
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C0900","028C0901"}
    };
    ISettingItem item_8C0A = new SettingItem();
    String[][] strArray0A={
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C0A00","028C0A01"}
    };
    ISettingItem item_8C0B = new SettingItem();
    String[][] strArray0B={
            {getStr(R.string.OFF),getStr(R.string.CheryStaticState),getStr(R.string.CheryStaticDynamic)},
            {"028C0B00","028C0B01","028C0B02"}
    };
    ISettingItem item_8C0C = new SettingItem();
    String[][] strArray0C = {
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C0C00","028C0C01"}
    };
    ISettingItem item_8C0D = new SettingItem();
    String[][] strArray0D={
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C0D00","028C0D01"}
    };
    ISettingItem item_8C0E = new SettingItem();
    String[][] strArray0E={
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C0E00","028C0E01"}
    };
    ISettingItem item_8C0F = new SettingItem();
    String[][] strArray0F={
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C0F00","028C0F01"}
    };
    ISettingItem item_8C10 = new SettingItem();
    String[][] strArray10={
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C1000","028C1001"}
    };
    ISettingItem item_8C11 = new SettingItem();
    String[][] strArray11 ={
            {getStr(R.string.CheryLightOnly),getStr(R.string.CherySpeakerOnly),getStr(R.string.CheryLightSpeaker)},
            {"028C1100","028C1101","028C1102"}
    };
    ISettingItem item_8C12 = new SettingItem();
    String[][] strArray12 = {
            {getStr(R.string.Cancel),getStr(R.string.OK)},
            {"028C1200","028C1201"}
    };
    ISettingItem item_8C13 = new SettingItem();
    String[][] strArray13={
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C1300","028C1301"}
    };
    ISettingItem item_8C14 = new SettingItem();
    String[][] strArray14 = {
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C1400","028C1401"}
    };

    ISettingItem item_8C1A = new SettingItem();
    String[][] strArray1A ={
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C1A00","028C1A01"}
    };

    ISettingItem item_8C15 = new SettingItem();
    String[][] strArray15 ={
            {getStr(R.string.HDF1_OFF),getStr(R.string.Peugeot_30seconds),getStr(R.string.Peugeot_60seconds)},
            {"028C1500","028C1501","028C1502"}
    };

    ISettingItem item_8C16 = new SettingItem();
    String[][] strArray16 ={
            {getStr(R.string.HDF1_OFF),getStr(R.string.Chery3times),getStr(R.string.Chery5times),getStr(R.string.Chery7times)},
            {"028C1600","028C1601","028C1602","028C1603"}
    };

    ISettingItem item_8C17 = new SettingItem();
    String[][] strArray17 ={
            {getStr(R.string.bnr_jp_comfort),getStr(R.string.bnr_jp_sport)},
            {"028C1700","028C1701"}
    };

    ISettingItem item_8C18 = new SettingItem();
    String[][] strArray18 ={
            {getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),},
            {"028C1800","028C1801"}
    };

    ISettingItem item_8C1B = new SettingItem();
    String[][] strArray1B = {
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C1B00","028C1B01"}
    };
    ISettingItem item_8C1C = new SettingItem();
    String[][] strArray1C = {
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C1C00","028C1C01"}
    };

    ISettingItem item_8C1D = new SettingItem();
    String[][] strArray1D = {
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C1D00","028C1D01"}
    };

    ISettingItem item_8C1E = new SettingItem();
    String[][] strArray1E = {
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C1E00","028C1E01"}
    };

    ISettingItem item_8C1F = new SettingItem();
    String[][] strArray1F = {
            {getStr(R.string.HDF1_OFF),getStr(R.string.HDF1_ON)},
            {"028C1F00","028C1F01"}
    };

    ISettingItem itemLanguage = new SettingItem();
    String[][] strLanguage = {
            {getStr(R.string.djgm_EN),getStr(R.string.djgm_CNA)},
            {"029A0101","029A0102"}
    };

    private void initSetting(){

        itemLanguage.setItemTitle(getStr(R.string.str_language_settings));
        itemLanguage.setItemDialogStr(strLanguage);
        int value = (Integer) mSharedPreferencesUtil.get("hiword_chery_language", 0);
        itemLanguage.setItemIndex(value);

        item_8C01.setItemTitle(getStr(R.string.CheryEmergencyBrakeAlarm));
        item_8C01.setItemDialogStr(strArray01);

        item_8C02.setItemTitle(getStr(R.string.CheryEmergencyBrakeAlarmBy));
        item_8C02.setItemDialogStr(strArray02);

        item_8C03.setItemTitle(getStr(R.string.CheryVolumeSet));
        item_8C03.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_8C03.setShowValue("0");

        item_8C04.setItemTitle(getStr(R.string.CheryAutomaticLocking));
        item_8C04.setItemDialogStr(strArray04);

        item_8C05.setItemTitle(getStr(R.string.CheryHeadlampDelay));
        item_8C05.setItemDialogStr(strArray05);

        item_8C06.setItemTitle(getStr(R.string.NightLamp));
        item_8C06.setItemDialogStr(strArray06);

        item_8C07.setItemTitle(getStr(R.string.CherySpeedAlarm));
        item_8C07.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_8C07.setShowValue("0");

        item_8C08.setItemTitle(getStr(R.string.CheryInstrumentBacklight));
        item_8C08.setItemDialogStr(strArray08);

        item_8C09.setItemTitle(getStr(R.string.CheryTurnStartAVM));
        item_8C09.setItemDialogStr(strArray09);

        item_8C0A.setItemTitle(getStr(R.string.CheryAVMStartAnimation));
        item_8C0A.setItemDialogStr(strArray0A);

        item_8C0B.setItemTitle(getStr(R.string.CheryCarLine));
        item_8C0B.setItemDialogStr(strArray0B);

        item_8C0C.setItemTitle(getStr(R.string.CheryOnlyRemoteControlTrunk));
        item_8C0C.setItemDialogStr(strArray0C);

        item_8C0D.setItemTitle(getStr(R.string.GMAutoUnlock));
        item_8C0D.setItemDialogStr(strArray0D);

        item_8C0E.setItemTitle(getStr(R.string.GMAutoMirrorFolding));
        item_8C0E.setItemDialogStr(strArray0E);

        item_8C0F.setItemTitle(getStr(R.string.CheryBlindAreaDetect));
        item_8C0F.setItemDialogStr(strArray0F);

        item_8C10.setItemTitle(getStr(R.string.CheryDriveWayDiviate));
        item_8C10.setItemDialogStr(strArray10);

        item_8C11.setItemTitle(getStr(R.string.CheryFortificationHint));
        item_8C11.setItemDialogStr(strArray11);

        item_8C12.setItemTitle(getStr(R.string.t70_avm_defaultset));
        item_8C12.setItemDialogStr(strArray12);

        item_8C13.setItemTitle(getStr(R.string.CheryEnableGesture));
        item_8C13.setItemDialogStr(strArray13);

        item_8C14.setItemTitle(getStr(R.string.CheryGestureScuttle));
        item_8C14.setItemDialogStr(strArray14);

        item_8C1A.setItemTitle(getStr(R.string.bnr_jp_turn_assist_light));
        item_8C1A.setItemDialogStr(strArray1A);

        item_8C15.setItemTitle(getStr(R.string.rs_hm_follow_home));
        item_8C15.setItemDialogStr(strArray15);

        item_8C16.setItemTitle(getStr(R.string.rs_cherry_TurnLight));
        item_8C16.setItemDialogStr(strArray16);

        item_8C17.setItemTitle(getStr(R.string.CheryEPSDirection));
        item_8C17.setItemDialogStr(strArray17);

        item_8C18.setItemTitle(getStr(R.string.CheryWelcomeFunction));
        item_8C18.setItemDialogStr(strArray18);

        item_8C1B.setItemTitle(getStr(R.string.RCheryAirBlowerAheadOn));
        item_8C1B.setItemDialogStr(strArray1B);

        item_8C1C.setItemTitle(getStr(R.string.RCheryAirBlowerDelayOff));
        item_8C1C.setItemDialogStr(strArray1C);

        item_8C1D.setItemTitle(getStr(R.string.str_automatic_headlights));
        item_8C1D.setItemDialogStr(strArray1D);

        item_8C1E.setItemTitle(getStr(R.string.greeting_light));
        item_8C1E.setItemDialogStr(strArray1E);

        item_8C1F.setItemTitle(getStr(R.string.key_sensor_unlock_lock));
        item_8C1F.setItemDialogStr(strArray1F);

        menuSetting.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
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
    public IAir getAirBean()
    {
        if(air_obj==null)
        {
            air_obj=new AIR();
        }
        return air_obj;
    }

    @Override
    public CanAirWindowDisp getAirWindow()
    {
        if(mAirView==null)
        {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        }
        return  mAirView;
    }

    /**
     * 解析数据
     */
    private byte[] carinfoArr = null;
    private byte[] pannelArr = null;
    private byte[] airArr;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch ((pData[1] & 0xFF)) {
            case 0x11:
                if (!checkDiff(pData, carinfoArr)) {
                    return false;
                }
                Log.e(TAG,"Parsedata 0x11");
                carinfoArr = pData;
                ReadCarInfo_0x11(pData, size);
                if (Util.getData(pData[2], 0) == 0x00) {
                    mKnobCounter = 0;
                }
                ReadAngleInfo(pData, size);
                break;
            case 0x12:
                ReadDoorInfo(pData, size);
                readBeltInfo(pData);
                break;
            case 0x21:// 面板按键
                if (!checkDiff(pData, pannelArr)) {
                    return false;
                }
                pannelArr = pData;
                release_type = 2;
                if ((pData[3] & 0xff) == 1) {
                    Log.i(TAG,"panel key "+(pData[2] & 0xFF));
                    panelClick(pData[2] & 0xFF);
                    press_type = 2;
                } else {
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x22:
                panelKnob(pData, size);
                break;
            case 0x31:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                break;
            case 0x32:
                ReadCarInfo(pData, size);
                break;
            case 0x41:
                ReadRadarInfo(pData, size);
                break;
            case 0x87:
                ReadSettingInfo(pData, size);
                break;
            case 0xE8:
                ReadCameraState(pData, size);
                break;
            case 0xF0:
                updateVersionInfo(mCanbusData,pData, size);
                break;
            default:
                break;
        }
        return false;
    }


    ICarInfoItem info_driver_belt=new CarInfoItem();
    ICarInfoItem info_passenger_belt=new CarInfoItem();
    private void readBeltInfo(byte[] pData){
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
            myCarInfoList.clear();
        }
        info_driver_belt.setTitle(getStr(R.string.rsw_driver_seat_belt));
        info_driver_belt.setValue((Util.getData(pData[4],2)==1)?getStr(R.string.belt_ok):getStr(R.string.belt_no));
        info_passenger_belt.setTitle(getStr(R.string.CheryPassengerBelt));
        info_passenger_belt.setValue((Util.getData(pData[4],1)==1)?getStr(R.string.belt_ok):getStr(R.string.belt_no));

        if(!myCarInfoList.contains(info_driver_belt)) {
            myCarInfoList.add(info_driver_belt);
        }
        if(!myCarInfoList.contains(info_passenger_belt)) {
            myCarInfoList.add(info_passenger_belt);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     *
     * @param real
     * @param temp
     * @return 不一致返回true。 一致 返回false。
     */
    public boolean checkDiff(byte[] real, byte[] temp) {
        if (real == null || temp == null){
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
    private void ReadCarInfo_0x11(byte[] pData, int size) {
        // TODO Auto-generated method stub
        Log.e(TAG,"ReadCarInfo_0x11");
        // 方控
        release_type = 1;
        if ((pData[5] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[4] & 0xFF);
        } else {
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
                Log.e(TAG,"KEY_VOL_ADD");
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                Log.e(TAG,"KEY_VOL_DEC");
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
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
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
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }

    @Override
    public void handleSWCRelease(int keycode) {

        //方控无作用暂时屏蔽 待验证
//        if (mCurrentSWCKeyCode == 0 || this.press_type != release_type) {
//            Log.e(TAG,"handleSWCRelease return    mCurrentSWCKeyCode ==="+mCurrentSWCKeyCode+"   press_type ===="+ press_type+"    release_type==="+release_type);
//            return;
//        }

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
        Log.e(TAG,"handleSWCRelease Success");

    }

    @Override
    public void handleSWCLongPress() {
        mSWCKeyIntervalTime = System.currentTimeMillis();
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
            case OpandoraKeyIndex.KEY_MODE://
                PerformSWCKey(OpandoraKeyIndex.KEY_MENU,
                        CallbackConstant.KeyStatus.KeyLongPress);
                break;
            default:
                break;
        }
    }

    /**
     * 按下的方控和释放的方控类型 不一致 则return。 1:为 方控。 2:为 面板。
     */
    private int press_type = -1;
    private int release_type = -1;

    private void panelClick(int keyCode) {
        // TODO Auto-generated method stu
        if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keyCode) {
            case 0x01://Power
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x17:
            case 0x45:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x18:
            case 0x46:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x19:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x1A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x25://Navi(17 TIGGO High level)   Phone(Low level)
                if (CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_TIGGO7_LOW
                        || CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_21_ARRIZO_GXEX){
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                }else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_JT_X70
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_JT_22X70){
                    if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                    }else if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    }else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                }else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                }
                break;
            case 0x2A://OK
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x2B://Home
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x37://SetUp
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x43://云服务
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }

    private int mKnobVolume = 0;
    private int mKnobSelect = 0;
    private void panelKnob(byte[] pData, int size){
        //售后20201124 要带符号位算偏移值。不能取与操作。
        int curValue = pData[3];
        int needKnob = 0;
        Log.i("XYG", "curValue "+curValue);
        Log.i("XYG", "mKnobVolume "+mKnobVolume);

        switch(pData[2]&0xFF){
            case 0x01:
                needKnob = curValue - mKnobVolume;
                mKnobVolume = curValue;
                if(needKnob <0) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                    needKnob = -needKnob;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                }

                break;
            case 0x02:
                needKnob = curValue - mKnobSelect;
                mKnobSelect = curValue;
                if(needKnob <0) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
                    needKnob = -needKnob;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
                }
                break;

        }
        for (int i = 0; i < needKnob; i++) {
            PerformSWCKey(mCurrentSWCKeyCode);
        }
        mCurrentSWCKeyCode = 0;
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_JT_X70
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_JT_22X70) {
            return CheryMenuItemData_X70;
        }
        return CheryMenuItemData;
    }

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 6));
        if( Util.getData(pData[2], 5) == 1){
            air_obj.ACMax(2);
        }else {
            air_obj.ACMax(0);
        }
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.AC(Util.getData(pData[3], 6));
        if(Util.getData(pData[3], 4) == 1){
            air_obj.cycleMode(1);
        }else {
            air_obj.cycleMode(2);
        }
        air_obj.dual(Util.getData(pData[3], 2));
        air_obj.GlassFrontGlass(Util.getData(pData[4], 6));
        air_obj.rearDisFog(Util.getData(pData[4], 5));
        air_obj.frontDisFog(Util.getData(pData[4], 4));
        air_obj.windMode(dealWindMode(pData[6] & 0xFF));
        air_obj.windLevelMax(7);
        air_obj.windLevel(pData[7] & 0xFF);

        mAirLeftTemp = (pData[8] & 0xFF);
        if (mAirLeftTemp == 0xFE) {
            air_obj.setLeftTemp("LO");
        } else if (mAirLeftTemp == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else {
            air_obj.setLeftTemp( (mAirLeftTemp * 0.5f) + getStr(R.string.Centigrade));
        }

        mAirRightTemp = (pData[9] & 0xFF);
        if (mAirRightTemp == 0xFE) {
            air_obj.setRightTemp("LO");
        } else if (mAirRightTemp == 0xFF) {
            air_obj.setRightTemp("HI");
        } else {
            air_obj.setRightTemp( (mAirRightTemp * 0.5f) + getStr(R.string.Centigrade));
        }
        if(Util.getData(pData[5],0) == 1){
            dealAirSet();
        }
        if (mOutsideTemp != (pData[13] & 0xFF)) {
            mOutsideTemp = (pData[13] & 0xFF);
            mCanbusData.outdoortemp = String.format("%.1f", (mOutsideTemp * 0.5 - 40))
                    + mServiceContext.getString(R.string.Centigrade);
            if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_21_ARRIZO_GXEX){
                mCanbusData.outdoortemp="";
            }
        }else {
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                    && CanApp.air_show ) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }

        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private int dealWindMode(int data){
        switch (data) {
            case 0x00://off
                return MyContants.WM_NULL;
            case 0x01://auto
                return MyContants.WM_AUTO;
            case 0x03://foot
                return MyContants.WM_DOWN;
            case 0x05://horizontal and foot
                return MyContants.WM_PARALLEL_DOWN;
            case 0x06://horizontal
                return MyContants.WM_PARALLEL;
            case 0x0B:
                return MyContants.WM_UP;
            case 0x0C://Window and foot
                return MyContants.WM_UP_DOWN;
            case 0x0D://Window and horizontal
                return MyContants.WM_UP_PARALLEL;
            case 0x0E://Window,horizontal and foot
                return MyContants.WM_UP_PARALLEL_DOWN;
        }
        return MyContants.WM_NULL;
    }

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList()
    {
        return myCarInfoList;
    }
    ArrayList<ICarInfoItem> myCarInfoList =null;
    ICarInfoItem itemEngineSpeed = new CarInfoItem(); //发动机转速
    ICarInfoItem itemCurrentSpeed= new CarInfoItem(); //瞬时车速
    private void ReadCarInfo(byte[] pData, int size) {
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
            myCarInfoList.clear();
        }

        itemEngineSpeed.setTitle(getStr(R.string.enginespeed));
        int EngineSpeedValue = (pData[4] & 0xff) * 256 + (pData[5] & 0xff);
        itemEngineSpeed.setValue( EngineSpeedValue + " r");
        if(!myCarInfoList.contains(itemEngineSpeed)) {
            myCarInfoList.add(itemEngineSpeed);
        }

        itemCurrentSpeed.setTitle(getStr(R.string.UnitSpeed));
        int currentSpeed = (pData[6] & 0xff) * 256 + (pData[7] & 0xff);
        itemCurrentSpeed.setValue( currentSpeed + " " + getStr(R.string.bnr_jp_unit_kmh));
        if(!myCarInfoList.contains(itemCurrentSpeed)) {
            myCarInfoList.add(itemCurrentSpeed);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    //车门数据有变化才刷新
    int old_door_data;
    private void ReadDoorInfo(byte[] pData, int size) {
        mDoorView.mFrontLeft = Util.getData(pData[4], 7,7);
        mDoorView.mFrontRight = Util.getData(pData[4], 6,6);
        mDoorView.mRearLeft = Util.getData(pData[4], 5,5);
        mDoorView.mRearRight = Util.getData(pData[4], 4,4);
        mDoorView.mRear = Util.getData(pData[4], 3,3);
        mDoorView.mFront=Util.getData(pData[4],0,0);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[4], 3, 7)){
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[4], 3, 7);
    }

    private int GetRadarLevel(int data) {
        int radarData = 8;
        if (data == 1) {
            radarData = 7;
        } else if (data == 2) {
            radarData = 5;
        } else if (data == 3) {
            radarData = 3;
        } else if (data == 4) {
            radarData = 1;
        } else if (data == 0) {
            radarData = 8;
        } else {
            radarData = 8;
        }
        return radarData;
    }

    private void ReadRadarInfo(byte[] pData, int size) {

        mRadarVedioView.mRearLeft = GetRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight = GetRadarLevel(pData[4]);
        mRadarVedioView.mRearRight = GetRadarLevel(pData[5]);
        mFrontRadarView.mRearLeft = GetRadarLevel(pData[2]);
        mFrontRadarView.mRearMidLeft = GetRadarLevel(pData[3]);
        mFrontRadarView.mRearMidRight = GetRadarLevel(pData[4]);
        mFrontRadarView.mRearRight = GetRadarLevel(pData[5]);

        mRadarVedioView.mFrontLeft = GetRadarLevel(pData[6]);
        mRadarVedioView.mFrontMidLeft = GetRadarLevel(pData[7]);
        mRadarVedioView.mFrontMidRight = GetRadarLevel(pData[8]);
        mRadarVedioView.mFrontRight = GetRadarLevel(pData[9]);
        mFrontRadarView.mFrontLeft = GetRadarLevel(pData[6]);
        mFrontRadarView.mFrontMidLeft = GetRadarLevel(pData[7]);
        mFrontRadarView.mFrontMidRight = GetRadarLevel(pData[8]);
        mFrontRadarView.mFrontRight = GetRadarLevel(pData[9]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
        else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }
    }

    private void ReadSettingInfo(byte[] pData, int size) {

        settingList.clear();
        settingList = addToSettingItem(settingList, itemLanguage);

        if( Util.getData(pData[2],7) == 1){
            settingList = addToSettingItem(settingList, item_8C01);
            settingList = addToSettingItem(settingList, item_8C02);
        }

        settingList = addToSettingItem(settingList, item_8C03);

        if( Util.getData(pData[2],6) == 1 ){
            settingList = addToSettingItem(settingList, item_8C04);
        }
        if( Util.getData(pData[2],5) == 1 ){
            settingList = addToSettingItem(settingList, item_8C05);
        }
        if( Util.getData(pData[2],4) == 1 ){
            settingList = addToSettingItem(settingList, item_8C06);
        }
        if( Util.getData(pData[2],3) == 1 ){
            settingList = addToSettingItem(settingList, item_8C09);
        }
        if( Util.getData(pData[2],2) == 1 ){
            settingList = addToSettingItem(settingList, item_8C0A);
        }
        if( Util.getData(pData[2],1) == 1 ){
            settingList = addToSettingItem(settingList, item_8C0B);
        }
        if( Util.getData(pData[2],0) == 1 ){
            settingList = addToSettingItem(settingList, item_8C07);
        }
        if( Util.getData(pData[3],7) == 1 ){
            settingList = addToSettingItem(settingList, item_8C08);
        }
        if( Util.getData(pData[3],6) == 1 ){
            settingList = addToSettingItem(settingList, item_8C0C);
        }
        if( Util.getData(pData[3],5) == 1 ){
            settingList = addToSettingItem(settingList, item_8C0D);
        }
        if( Util.getData(pData[3],4) == 1 ){
            settingList = addToSettingItem(settingList, item_8C0E);
        }
        if( Util.getData(pData[3],3) == 1 ){
            settingList = addToSettingItem(settingList, item_8C0F);
        }
        if( Util.getData(pData[3],2) == 1 ){
            settingList = addToSettingItem(settingList, item_8C10);
        }
        if( Util.getData(pData[3],1) == 1 ){
            settingList = addToSettingItem(settingList, item_8C11);
        }

        if( Util.getData(pData[3],0) == 1 ){
            settingList = addToSettingItem(settingList, item_8C1A);
        }

        settingList = addToSettingItem(settingList, item_8C12);
        settingList = addToSettingItem(settingList, item_8C13);
        settingList = addToSettingItem(settingList, item_8C14);


        if( Util.getData(pData[9],5) == 1 ){
            settingList = addToSettingItem(settingList, item_8C17);
        }

        if( Util.getData(pData[9], 4) == 1){
            settingList = addToSettingItem(settingList, item_8C1F);
        }

        if( Util.getData(pData[9], 3) == 1){
            settingList = addToSettingItem(settingList, item_8C1E);
        }

        if( Util.getData(pData[9], 2) == 1){
            settingList = addToSettingItem(settingList, item_8C1D);
        }
        if( Util.getData(pData[9],1) == 1 ){
            settingList = addToSettingItem(settingList, item_8C1C);
        }
        if( Util.getData(pData[9],0) == 1 ){
            settingList = addToSettingItem(settingList, item_8C1B);
        }

        item_8C01.setItemIndex(Util.getData(pData[4],7));
        item_8C02.setItemIndex(Util.getData(pData[4],5,6));
        item_8C04.setItemIndex(Util.getData(pData[4],4));
        item_8C05.setItemIndex(Util.getData(pData[4],3));
        item_8C06.setItemIndex(Util.getData(pData[4],2));
        item_8C09.setItemIndex(Util.getData(pData[4],1));
        item_8C0A.setItemIndex(Util.getData(pData[4],0));
        item_8C0B.setItemIndex(Util.getData(pData[5],6,7));
        if( Util.getData(pData[5],0,4) == 0){
            item_8C07.setShowValue("0");
        }else {
            int value = 25 + Util.getData(pData[5],0,4) * 5;
            item_8C07.setShowValue(value + "");
        }
        item_8C1A.setItemIndex(Util.getData(pData[5],5));
        item_8C08.setItemIndex(Util.getData(pData[6],4,7));
        item_8C0C.setItemIndex(Util.getData(pData[6],3));
        item_8C0D.setItemIndex(Util.getData(pData[6],2));
        item_8C0E.setItemIndex(Util.getData(pData[6],1));
        item_8C0F.setItemIndex(Util.getData(pData[6],0));
        item_8C10.setItemIndex(Util.getData(pData[7],7));
        item_8C11.setItemIndex(Util.getData(pData[7],5,6));
        item_8C13.setItemIndex(Util.getData(pData[7],4));
        item_8C14.setItemIndex(Util.getData(pData[7],3));
        item_8C1F.setItemIndex(Util.getData(pData[8],5));
        item_8C1E.setItemIndex(Util.getData(pData[8],4));
        item_8C17.setItemIndex(Util.getData(pData[8],3));
        item_8C1D.setItemIndex(Util.getData(pData[8],2));
        item_8C1C.setItemIndex(Util.getData(pData[8],1));
        item_8C1B.setItemIndex(Util.getData(pData[8],0));

        item_8C15.setItemIndex(Util.getData(pData[8],6,7));
        item_8C16.setItemIndex(Util.getData(pData[8],4,5));
        item_8C18.setItemIndex(Util.getData(pData[8],2));

        if(Util.getData(pData[9],7) == 1){
            settingList = addToSettingItem(settingList, item_8C15);
        }

        if(Util.getData(pData[9],6) == 1){
            settingList = addToSettingItem(settingList, item_8C16);
        }

        if(Util.getData(pData[9],5) == 1){
            settingList = addToSettingItem(settingList, item_8C17);
        }

        if(Util.getData(pData[9],4) == 1){
            settingList = addToSettingItem(settingList, item_8C18);
        }

        if(Util.getData(pData[9],3) == 1){
            settingList = addToSettingItem(settingList, item_8C1E);
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void ReadAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction;
        short data = (short) (((pData[8] & 0xFF) << 8) + (pData[9] & 0xFF));
        if (data > 0) {
            direction = -1;
            eps = (int) ((data * 54.0) / 0x2710);
        } else {
            direction = 1;
            eps = (int) ((-data * 54.0) / 0x2710);
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);
        if (AccOn == 0x00) {
//            mPreCarDetail = -1;
            mKnobVolume = 0;
            mKnobSelect = 0;
        }
    }

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        Time t = new Time();
        t.setToNow();
        Calendar mCalendar=Calendar.getInstance();
        if (mCurMinute != t.minute) {
            mCurMinute = t.minute;
            byte[] TimeData = new byte[12];
            TimeData[0] = (byte) 0x0A;
            TimeData[1] = (byte) 0xCB;
            TimeData[2] = 0x00;
            TimeData[3] = (byte) t.hour; // 0-23
            TimeData[4] = (byte) t.minute;
            ContentResolver cv = mServiceContext.getContentResolver();
            String strTimeFormat = android.provider.Settings.System.getString(
                    cv, android.provider.Settings.System.TIME_12_24);

            if (strTimeFormat == null || "12".equals(strTimeFormat)) {
                TimeData[7] = 0x00;
            } else {
                TimeData[7] = 0x01;
            }
            TimeData[8] = (byte) (mCalendar.get(Calendar.YEAR) - 2000);
            TimeData[9] = (byte) (mCalendar.get(Calendar.MONTH) + 1);
            TimeData[10] = (byte) mCalendar.get(Calendar.DATE);
            sendCmdToCan(TimeData, TimeData.length);
        }
    }

    /**
     * 源信息切换
     */
    @Override
    public void ModeChangCallBack(int arg0, String arg1) {
        byte[] ModeData = new byte[15];
        ModeData[0] = 0x0D;
        ModeData[1] = (byte) 0x91;
        Arrays.fill(ModeData, 3, ModeData.length - 1, (byte) 0x20);
        switch (arg0) {
            case AppMode.TUNER:
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                return;
            case AppMode.NAVI:
            case AppMode.BACKCAR:
            case AppMode.BTHFP:
                return;
            case AppMode.AUX:
                ModeData[2] = 0x0C;
                break;
            case AppMode.FRONT_AUX:
                ModeData[2] = 0x0C;
                break;
            case AppMode.BTA2DP:
                ModeData[2] = (byte) 0x85;
                break;
            case POWER_OFF:
                ModeData[2] = 0x00;
                break;
            default:
                ModeData[2] = 0x00;
                break;
        }
        sendCmdToCan(ModeData, ModeData.length);
    }

    @Override
    public boolean RadioInfo() {
        byte[] RadioData = new byte[15];
        RadioData[0] = 0x0D;
        RadioData[1] = (byte) 0x91;
        RadioData[2] = (byte) (RadioInfoData.RadioInfo_band + 1);
        Arrays.fill(RadioData, 3, RadioData.length - 1, (byte) 0x20);
        String str = null;
        if (RadioInfoData.RadioInfo_band < 3) {
            if (RadioInfoData.RadioInfo_Freq >= 10000) {
                str = String.format(Locale.ENGLISH, "%02d %.2f", RadioInfoData.RadioInfo_FreqNum, RadioInfoData.RadioInfo_Freq * 0.01f);
            } else {
                str = String.format(Locale.ENGLISH, "%02d  %.2f", RadioInfoData.RadioInfo_FreqNum, RadioInfoData.RadioInfo_Freq * 0.01f);
            }
        } else {
            str = String.format(Locale.ENGLISH, "%02d %d", RadioInfoData.RadioInfo_FreqNum, RadioInfoData.RadioInfo_Freq);
        }
        if (str != null) {
            try {
                byte[] data = str.getBytes("ISO-8859-1");
                if (data.length > 0 && data.length < 12) {
                    System.arraycopy(data, 0, RadioData, 3, data.length);
                } else if (data.length > 12) {
                    System.arraycopy(data, 0, RadioData, 3, 12);
                }
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            sendCmdToCan(RadioData, RadioData.length);
        }
        return false;
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                             int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                             String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        byte[] MediaData = new byte[15];
        MediaData[0] = 0x0D;
        MediaData[1] = (byte) 0x91;
        MediaData[2] = 0x0D;
        Arrays.fill(MediaData, 3, MediaData.length - 1, (byte) 0x20);
        String str = String.format(Locale.ENGLISH, "%d/%d %02d:%02d", mCurrentIndex, mTotleIndex, mMinute, mSecond);
        if (str != null) {
            try {
                byte[] data = str.getBytes("ISO-8859-1");
                if (data.length > 0 && data.length < 12) {
                    System.arraycopy(data, 0, MediaData, 3, data.length);
                } else if (data.length > 12) {
                    System.arraycopy(data, 0, MediaData, 3, 12);
                }
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            sendCmdToCan(MediaData, MediaData.length);

                byte[] ID3data = new byte[34];
                ID3data[0] = (byte) 0x20;//length
                ID3data[1] = (byte) 0x92;//comId 歌曲名
                if (MediaInfo.MediaInfo_mTitle.length() > 0) {
                    try {
                        int len = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8").length;
                        byte[] TitleArray = new byte[len];
                        if (TitleArray != null) {
                            TitleArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8");
                            if (TitleArray.length > 31) {
                                System.arraycopy(TitleArray, 0, ID3data, 2, 31);
                            } else {
                                System.arraycopy(TitleArray, 0, ID3data, 2,TitleArray.length);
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
                if (mCurMode == AppMode.MUSIC) {
                    sendCmdToCan(ID3data, ID3data.length);
                }

                Arrays.fill(ID3data, (byte) 0x00);
                ID3data[0] = (byte) 0x20;//length
                ID3data[1] = (byte) 0x93;// 专辑 comId

                if (MediaInfo.MediaInfo_mAlbum.length() > 0) {
                    try {
                        int len = MediaInfo.MediaInfo_mAlbum.getBytes("UTF-8").length;
                        byte[] AlbumArray = new byte[len];
                        if (AlbumArray != null) {
                            AlbumArray = MediaInfo.MediaInfo_mAlbum
                                    .getBytes("UTF-8");
                            if (AlbumArray.length > 32) {
                                System.arraycopy(AlbumArray, 0, ID3data, 2, 31);
                            } else {
                                System.arraycopy(AlbumArray, 0, ID3data, 2, AlbumArray.length);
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
                if (mCurMode == AppMode.MUSIC) {
                    sendCmdToCan(ID3data, ID3data.length);
                }

        }
    }


    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        byte[] CarTypeData = new byte[4];
        CarTypeData[0] = 0x02;
        CarTypeData[1] = 0x24;
        if (CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_TIGGO3){
            CarTypeData[2] = 0x12;
        }else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_TIGGO3X){
            CarTypeData[2] = 0x0B;
        }else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_TIGGO5){
            CarTypeData[2] = 0x13;
        }else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_TIGGO7||
                CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_TIGGO7_LOW ||
                CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_TIGGO7_360 ||
                CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_TIGGO_5X){
            CarTypeData[2] = 0x14;
        }else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_ARRIZO5){
            CarTypeData[2] = 0x0E;
        }else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_ARRIZO7){
            CarTypeData[2] = 0x15;
        }else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_ARRIZO_GXEX
                ||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_21_ARRIZO_GXEX){
            CarTypeData[2] = 0x16;
        }
        else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_JT_X70){
            CarTypeData[2] = 0x17;
        }
        else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_TIGGO8){
            CarTypeData[2] = 0x18;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_JT_22X70){
            CarTypeData[2] = 0x19;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_M1AEV_FL1){
            CarTypeData[2] = 0x1A;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_23RUIHU_3X){
            CarTypeData[2] = 0x1B;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_23ARRIZOE){
            CarTypeData[2] = 0x1C;
        }
        //瑞虎3 0x12，瑞虎3X 0x0B，艾瑞泽5 0x0E，瑞虎5 0x13，瑞虎7 0x14
        CarTypeData[3] = (byte)0x35;
        sendCmdToCan(CarTypeData, CarTypeData.length);
        byte[] RequestData = new byte[5];
        RequestData[0] = 0x03;
        RequestData[1] = (byte) 0x6A;
        RequestData[2] = 0x05;
        RequestData[3] = 0x01;
        RequestData[4] = 0x12;//request belt
        sendCmdToCan(RequestData, RequestData.length);
        RequestData[4] = 0x32;//request carinfo
        sendCmdToCan(RequestData, RequestData.length);
        RequestData[4] = (byte) 0x87;//request setting
        sendCmdToCan(RequestData, RequestData.length);
        RequestData[4] = (byte) 0xF0;//request version
        sendCmdToCan(RequestData, RequestData.length);

        int value = (Integer) mSharedPreferencesUtil.get("hiword_chery_language", 0);
        if(value == 0){
            sendStringCmd("029A0101");
        }else {
            sendStringCmd("029A0102");
        }
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    private int mA360_front = 0x00;
    private int mA360_rear = 0x00;
    private int mA360_left = 0x00;
    private int mA360_right = 0x00;
    private void ReadCameraState(byte[] pData, int size){

        mA360_front = pData[7];
        mA360_rear = pData[8];
        mA360_left = pData[6];
        mA360_right = pData[4];
        int mA360_Open= pData[5];

        if(mA360_Open == 0x01 || mA360_left == 0x01 || mA360_right == 0x01 || mA360_Open == 0x02
                || mA360_front == 0x01 || mA360_rear == 0x01){
            handle360Video(true);
        }
        else if(mA360_Open == 0x00
                && mA360_left == 0x00
                && mA360_right == 0x00
                && mA360_front == 0x00
                && mA360_rear == 0x00){
            handle360Video(false);
        }
    }


    private LinearLayout layout_360_ctrl = null;
    private Button btn_360_front = null;
    private Button btn_360_rear = null;
    private Button btn_360_left = null;
    private Button btn_360_right = null;
    private static final int DISMISS_ICON=2;
    private static final int UPDATE_UI=3;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch(msg.what)
        {
            case BOARD_LONG_PRESS:

                break;
            case DISMISS_ICON:
                ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                camera_close=null;
                break;
            case UPDATE_UI:
                Button crtl_360_vision_set =(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                crtl_360_vision_set.setVisibility(View.GONE );
                if(AutoCanBusType.eCBT_HW_CHERY_JT_X70==CanApp.getCanBusType()){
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
    private boolean is_dvr=false;

    class CheryRadarOnClick implements RadarOnClick{

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub

            mRadarVedioView.BtnShowOrHideRightRadar(v.getId());

            switch (v.getId()) {
                case R.id.camera_close:
                    is_dvr=false;
                    sendStringCmd("02FD0403");
                    mHandler.removeMessages(UPDATE_UI);
                    mHandler.sendEmptyMessage(UPDATE_UI);
                    handle360Video(false);

                    break;
                case R.id.crtl_360_vision_set:  //进入 退出 DVR 功能
                    if(is_dvr){
                        is_dvr=false;
                        sendStringCmd("02FD0403");
                    }else {
                        is_dvr=true;
                        sendStringCmd("02FD0408");
                    }
                    mHandler.removeMessages(UPDATE_UI);
                    mHandler.sendEmptyMessage(UPDATE_UI);
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("02FD0404");
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("02FD0406");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("02FD0407");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("02FD0405");
                    break;
                default:
                    break;
            }
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    /**
     * 导航信息变化
     * */
    //初始化完成
    private static final int BEGIN_INITIALIZATIONCOMPLETED = 1;

    private static final int End_NAVI = 2;
    //开始导航
    private static final int BEGIN_NAVIGATION = 8;
    private static final int END_NAVIGATION = 9;

    //开始模拟导航
    public static final int BEGIN_SIMULATE_NAVIGATION = 10;
    private static final int PAUSE_SIMULATE_NAVIGATION = 11;
    private static final int END_SIMULATE_NAVIGATION = 12;
    private byte[] mSendNaviInfo = null;
    private byte[] mSendNaviRaodInfo = null;
    private int mNextdistance = 0;
    private int mCurNextdistance = 0;

    @Override
    public void NaviInfoChange(Intent intent){
        if (mSendNaviInfo == null) {
            mSendNaviInfo = new byte[0x15];
        }
        int type = intent.getIntExtra("KEY_TYPE", 0);
        Log.i(TAG, "NaviInfoChange　type:"+type);
        mSendNaviInfo[0] = 0x13;
        mSendNaviInfo[1] = (byte) 0xE4;
        if(type == 10019){
            int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
            if (BEGIN_INITIALIZATIONCOMPLETED == state){    //导航模拟时能标致
                mSendNaviInfo[2] = (byte) 0x80;
                mNextdistance = 0;
            }  else if (End_NAVI == state){
                mSendNaviInfo[2] = (byte) 0x00;
                mNextdistance = 0;
            }
            if (mSendNaviInfo[2] == 0) {
                for (int i = 4; i < mSendNaviInfo.length; i++) {
                    mSendNaviInfo[i] = 0;
                }
                sendCmdToCan(mSendNaviInfo, 21);
            }
        }  else if (type == 10001) {
            int nextdistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS, 0);
            if (mCurNextdistance < nextdistance) {
                mNextdistance = nextdistance;
            }
            mCurNextdistance = nextdistance;     //下一个点距离
            mSendNaviInfo[3] = 0x00;
            mSendNaviInfo[4] = 0x00;
            mSendNaviInfo[5] = 0x00;
            mSendNaviInfo[6] = (byte) (nextdistance>>8);
            mSendNaviInfo[7] = (byte) (nextdistance&0xFF);
            Log.i(TAG, "NaviInfoChange　nextdistance:"+nextdistance);
            if (mNextdistance == 0) {
                mSendNaviInfo[8] = 0 ;   //到下一个点的百分比
            } else {
                mSendNaviInfo[8] =  (byte) (nextdistance * 100 / mNextdistance ) ;
            }
            int nextdistanceTager = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0);
            mSendNaviInfo[11] = (byte) (nextdistanceTager>>8);
            mSendNaviInfo[12] = (byte) (nextdistanceTager&0xFF);
            Log.i(TAG, "NaviInfoChange　nextdistanceTager:"+nextdistanceTager);
            int cardirection = intent.getIntExtra(GuideInfoExtraKey.CAR_DIRECTION, 0);
            mSendNaviInfo[13] = (byte) getCarDirection(cardirection);   //汽车行驶方向
            mSendNaviInfo[14] = 0x00;
            mSendNaviInfo[15] = 0x00;
            mSendNaviInfo[16] = 0x00;
            mSendNaviInfo[17] = 0x00;
            int times = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_TIME, 0);
            int naviDirection = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
            Log.i(TAG, "NaviInfoChange　naviDirection:"+naviDirection);
            mSendNaviInfo[18] = (byte) getNaviDirection(naviDirection);
            mSendNaviInfo[19] = (byte) 0x00;    //精度1米
//            mSendNaviInfo[19] = (byte) 0x01;  //精度0.1千米
//            mSendNaviInfo[20] = (byte) getNaviDirection(naviDirection);
            mSendNaviInfo[20] = 0x00;
            sendCmdToCan(mSendNaviInfo, 21);

            String curnaviRoad = intent.getStringExtra(GuideInfoExtraKey.CUR_ROAD_NAME);
            Log.i(TAG, "NaviInfoChange　curnaviRoad:"+curnaviRoad);
            if (mSendNaviRaodInfo == null) {
                mSendNaviRaodInfo = new byte[0x21];
            }
            else {
                zeroByte(mSendNaviRaodInfo);
            }
            mSendNaviRaodInfo[0] = 0x1f;
            mSendNaviRaodInfo[1] = (byte) 0xE5;
            mSendNaviRaodInfo[2] = 0;
            if (curnaviRoad == null || curnaviRoad.isEmpty()) {

            } else {
                getString(mSendNaviRaodInfo,3,curnaviRoad);
            }
            sendCmdToCan(mSendNaviRaodInfo, 0x21);
        }
    }

    private int getNaviDirection(int direction){
        int ndirection = 0;
        if (direction == 1) {
            ndirection = 0;
        }
        else if (direction == 9) {//直行图标
            ndirection = 1;
        }
        else if (direction == 5) {//右前方图标
            ndirection = 2;
        }
        else if (direction == 3) {//右转图标
            ndirection = 3;
        }
        else if (direction == 7) {//右后方图标
            ndirection = 4;
        }
        else if (direction == 8) {//左转掉头图标？？
            ndirection = 5;
        }
        else if (direction == 6) {//左后方图标
            ndirection = 6;
        }
        else if (direction == 2) {//左转图标
            ndirection = 7;
        }
        else if (direction == 4) {//左前方图标
            ndirection = 8;
        }
//        else if (direction == 11) {//进入环岛图标，右侧通行地区的逆时针环岛
//            ndirection = 10;
//        }
//        else if (direction == 17) {//+进入环岛图标，左侧通行地区的顺时针环岛
//            ndirection = 11;
//        }
//        else if (direction == 12) {//+驶出环岛图标，右侧通行地区的逆时针环岛
//            ndirection = 12;
//        }
//        else if (direction == 18) {//驶出环岛图标，左侧通行地区的顺时针环岛
//            ndirection = 13;
//        }
        else if (direction == 15) {//到达目的地图标
            ndirection = 14;
            mNextdistance = 0;
        }
        else {
            ndirection = 9;//其他
        }
        return ndirection;
    }

    private int getCarDirection(int cardirection){
        if (cardirection >= 23 && cardirection <= 68) {
            return 8;
        }
        else if (cardirection >= 69 && cardirection <= 113) {
            return 1;
        }
        else if (cardirection >= 114 && cardirection <= 158) {
            return 2;
        }
        else if (cardirection >= 159 && cardirection <= 203) {
            return 3;
        }
        else if (cardirection >= 204 && cardirection <= 248) {
            return 4;
        }
        else if (cardirection >= 249 && cardirection <= 303) {
            return 5;
        }
        else if (cardirection >= 304 && cardirection <= 348) {
            return 6;
        }
        else  {
            return 7;
        }
    }


    void zeroByte(byte[] data){
        for (int i = 0; i < data.length; i++) {
            data[i] = 0;
        }
    }

    /**
     *
     * @param srcCmd
     *            所有数据
     * @param cmd
     *            真实数据字符串
     * @param offset
     */
    @Override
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
            if (tem.length > srcCmd.length - offset){
                temp = srcCmd.length - offset;
            } else {
                temp = tem.length;
            }

            for (i = 0; i < temp; i++) {
                srcCmd[i + offset] = tem[i];

            }
            sendCmdToCan(srcCmd, srcCmd.length);
        } catch (Exception e) {
            // TODO: handle exception
            Log.i(TAG, e.getMessage());
        }

    }

    void getString(byte[]data,int begin, String string){
        if (string == null || string.isEmpty()) {
            string = "   ";
        }
        byte[] stringByte = getStringByte(string);
        int indexLen = 0;
        if (stringByte.length >= data.length - begin) {
            indexLen = data.length - begin;
        }
        else {
            indexLen = stringByte.length;
        }
        for (int i = 0; i < indexLen; i++) {
            data[begin+i]  = stringByte[i];
        }
    }

    byte[] getStringByte(String string){
        byte[] b = null;
        try {
            b = string.getBytes("UTF-16BE");
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return b;
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if(iSettingItem.getItemTitle().equals(getStr(R.string.str_language_settings))){
            iSettingItem.setItemIndex(which);
            mSharedPreferencesUtil.put("hiword_chery_language",which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if(imageID == R.drawable.can_setting){
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if(imageID == R.drawable.can_air_set){
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }else if (imageID == R.drawable.can_kmrodb){
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }else if(imageID == R.drawable.can_panorama){
            sendStringCmd("02FD0401");
            handle360Video(true);
        }else if(imageID == R.drawable.can_dvr){
            sendStringCmd("02FD0408");
            is_dvr=true;
            mRadarVedioView.SetRadarDisplay(1, true);
            handle360Video(true);
        }else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
    }

    @Override
    public void voiceCtrl(int voice_key) {
        super.voiceCtrl(voice_key);
        switch (voice_key){
            case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
                sendStringCmd("028C1901");
                break;
            case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
                sendStringCmd("028C1900");
                break;
            case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:

                break;
            case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:

                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:

                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:

                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:

                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:

                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:

                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:

                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:

                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:

                break;
            case VoiceCtrlContants.AIR_OPEN_AIR:
                sendStringCmd("023D0101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR:
                sendStringCmd("023D0101");
                break;
            case VoiceCtrlContants.AIR_OPEN_AC:
                sendStringCmd("023D0201");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AC:
                sendStringCmd("023D0201");
                break;
            case VoiceCtrlContants.AIR_FAN_ADD:
                sendStringCmd("023D0B01");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC:
                sendStringCmd("023D0C01");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
                sendStringCmd("023D0D01");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
                sendStringCmd("023D0E01");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
                sendStringCmd("023D0F01");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
                sendStringCmd("023D1001");
                break;
            case VoiceCtrlContants.AIR_OPEN_AUTO:
                sendStringCmd("023D0401");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AUTO:
                sendStringCmd("023D0401");
                break;
            case VoiceCtrlContants.AIR_INNER_CYCLE:
                sendStringCmd("023D0701");
                break;
            case VoiceCtrlContants.AIR_OUT_CYCLE:
                sendStringCmd("023D0701");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
                sendStringCmd("023D0501");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
                sendStringCmd("023D0501");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:

                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:

                break;
            case VoiceCtrlContants.AIR_OPEN_DUAL:
                sendStringCmd("023D0301");
                break;
            case VoiceCtrlContants.AIR_CLOSE_DUAL:
                sendStringCmd("023D0301");
                break;
            case VoiceCtrlContants.AIR_PALL_WIND_MODE:
                sendStringCmd("023D1901");
                break;
            case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
                sendStringCmd("023D1A01");
                break;
            case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
                sendStringCmd("023D1C01");
                break;
            case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
                sendStringCmd("023D1B01");
                break;
            case VoiceCtrlContants.AIR_OPEN_WINDOW_ROLLER:

                break;
            case VoiceCtrlContants.AIR_CLOSE_WINDOW_ROLLER:

                break;
            case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW_TILT:

                break;
            case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW_TILT:

                break;
            case VoiceCtrlContants.AIR_COLD_MODE:

                break;
            case VoiceCtrlContants.AIR_HEAT_MODE:

                break;
        }
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        switch (v.getId()){
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x01, 0x01);
                }else {
                    SendAirCMD(0x01, 0x00);
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x02, 0x01);
                }else {
                    SendAirCMD(0x02, 0x00);
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x03, 0x01);
                }else {
                    SendAirCMD(0x03, 0x00);
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x04, 0x01);
                }else {
                    SendAirCMD(0x04, 0x00);
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x05, 0x01);
                }else {
                    SendAirCMD(0x05, 0x00);
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x06, 0x01);
                }else {
                    SendAirCMD(0x06, 0x00);
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x07, 0x01);
                }else {
                    SendAirCMD(0x07, 0x00);
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x0B, 0x01);
                }else {
                    SendAirCMD(0x0B, 0x00);
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x0C, 0x01);
                }else {
                    SendAirCMD(0x0C, 0x00);
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x0D, 0x01);
                }else {
                    SendAirCMD(0x0D, 0x00);
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x0E, 0x01);
                }else {
                    SendAirCMD(0x0E, 0x00);
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x0F, 0x01);
                }else {
                    SendAirCMD(0x0F, 0x00);
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x10, 0x01);
                }else {
                    SendAirCMD(0x10, 0x00);
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x15, 0x01);
                }else {
                    SendAirCMD(0x15, 0x00);
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x19, 0x01);
                }else {
                    SendAirCMD(0x19, 0x00);
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x1A, 0x01);
                }else {
                    SendAirCMD(0x1A, 0x00);
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x1B, 0x01);
                }else {
                    SendAirCMD(0x1B, 0x00);
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x1C, 0x01);
                }else {
                    SendAirCMD(0x1C, 0x00);
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x1E, 0x01);
                }else {
                    SendAirCMD(0x1E, 0x00);
                }
                break;
            case R.id.air_set_front_glass:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x2C, 0x01);
                }else {
                    SendAirCMD(0x2C, 0x00);
                }
                break;
        }
        return super.callBackOnTouch(v, event);
    }

    void SendAirCMD(int cmd, int para) {
        byte[] data = new byte[4];
        data[0] = (byte) 0x02;
        data[1] = (byte) 0x3D;
        data[2] = (byte) cmd;
        data[3] = (byte) para;
        sendCmdToCan(data,data.length);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);

        byte[] data = new byte[4];
        data[0] = 0x02;
        data[1] = (byte) 0x8C;
        if(iSettingItem.getItemTitle().equals(getStr(R.string.CherySpeedAlarm))) {
            data[2] = 0x07;
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if(value <  130){
                if( value == 0 ){
                    value += 30;
                }else {
                    value += 5;
                }
                iSettingItem.setShowValue(value + "");
                if( value == 30 ){
                    data[3] = 0x01;
                }else {
                    data[3] = (byte) (((value - 30) / 5) + 1);
                }
                sendCmdToCan(data,data.length);
            }
        }

        if(iSettingItem.getItemTitle().equals(getStr(R.string.CheryVolumeSet))){
            data[2] = 0x03;
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if( value < 30){
                value ++ ;
                iSettingItem.setShowValue(value + "");
                data[3] = (byte) value;
            }
            sendCmdToCan(data,data.length);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);
        byte[] data = new byte[4];
        data[0] = 0x02;
        data[1] = (byte) 0x8C;
        if(iSettingItem.getItemTitle().equals(getStr(R.string.CherySpeedAlarm))) {
            data[2] = 0x07;
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if( value > 0 ){
                if( value == 30 ){
                    value = 0;
                }else {
                    value -= 5;
                }
                iSettingItem.setShowValue(value + "");
                if( value == 0){
                    data[3] = 0x00;
                }else {
                    data[3] = (byte) (((value - 30) / 5) + 1);
                }
                sendCmdToCan(data,data.length);
            }
        }

        if(iSettingItem.getItemTitle().equals(getStr(R.string.CheryVolumeSet))){
            data[2] = 0x03;
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if( value > 0){
                value -- ;
                iSettingItem.setShowValue(value + "");
                data[3] = (byte) value;
            }
            sendCmdToCan(data,data.length);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }
}
