package com.hcn.autocan.oudi.baic;

import static android.carsource.McuConstant.K_MUSIC;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.bnr.honda.Decoder_BNR_Honda_Accord;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.raise.Mazda.Mazda_CanbusData;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.util.ArrayList;

public class OD_BJ80_Decoder extends CanDataBaseDecorder {

    private String TAG = MyContants.TAG + "oudi OD_BJ80_Decoder-->";
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
    private LinearLayout layout_360_ctrl = null;
    private ImageButton imgv = null;
    private static final int DISMISS_ICON = 2;
    CanBaseData mCanbusData;
    protected CanAirWindowDisp mAirView = null;
    ContentResolver mResolver = null;

    int[][] menu = {
            { R.drawable.can_setting, R.string.main_canset },
    };

    int[][] menu_air = {
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_air, R.string.main_carAir },
    };

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_up,
            R.id.air_set_ac_max,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_wind_palle,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_mode,
            R.id.air_set_ion,
            R.id.air_set_quality,

    };

    private IAir air_obj;

    public OD_BJ80_Decoder(Context mContext) {
        super(mContext);
        air_obj=new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);

        mCanbusData = getCanbusData();
        //行车雷达
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);

        mDoorView = new CanDoorWindow(R.layout.door_layout);

        mRadarOnClick = new BJ80_Radar_OnClick();
        mResolver = mContext.getContentResolver();
        if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_BJ80) {
            initSetting();
        }else {
            initBJ30Setting();
        }

        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl = null;
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.INVISIBLE);
                        camera_close = null;
                        imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.GONE);

                        Button btn_temp;
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.raise_haval_rear_v);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.baic_nomal_view);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(150, 60);
                        lp.topMargin = 100;
                        btn_temp.setLayoutParams(lp);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setText(R.string.baic_overlook_view);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_temp.setText(R.string.baic_bird_eye_view);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                        btn_temp.setVisibility(View.GONE);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_temp.setVisibility(View.GONE);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                        btn_temp.setVisibility(View.GONE);

                        btn_temp = null;

                        mHandler.removeMessages(DISMISS_ICON);
                        mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                        break;
                    case MotionEvent.ACTION_MOVE:
                        break;
                    case MotionEvent.ACTION_UP:
                        break;
                }
            }
        });
    }

    @Override
    public int[][] getMainMenuItemData() {
        if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_BJ80) {
            return menu;
        }
        return menu_air;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if(canActivity == null){
            return ;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        if(iSettingItem.getItemTitle().equals(item_C208.getItemTitle())){
            int value = Integer.parseInt(item_C208.getShowValue());
            if(value <= 255){
                value ++;
            }
            iSettingItem.setShowValue(value + "");
        }else if(iSettingItem.getItemTitle().equals(item_C209.getItemTitle())){
            int value = Integer.parseInt(item_C209.getShowValue());
            if(value <= 255){
                value ++;
            }
            iSettingItem.setShowValue(value + "");
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData,0);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);
        if(iSettingItem.getItemTitle().equals(item_C208.getItemTitle())){
            int value = Integer.parseInt(item_C208.getShowValue());
            if(value > 0){
                value --;
            }
            iSettingItem.setShowValue(value + "");
        }else if(iSettingItem.getItemTitle().equals(item_C209.getItemTitle())){
            int value = Integer.parseInt(item_C209.getShowValue());
            if(value > 0){
                value --;
            }
            iSettingItem.setShowValue(value + "");
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null){
            mCanbusData = new CanBaseData() {
            };
        }
        return mCanbusData;
    }

    ISettingItem item_C102 = new SettingItem();
    String[][] str_C102 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hm_15s),
                    getStr(R.string.hm_30s), getStr(R.string.hm_45s),},
            {"C1020200", "C1020201","C1020202","C1020203"}};

    ISettingItem item_C103 = new SettingItem();
    String[][] str_C103 = {
            {getStr(R.string.GMOnlyLight), getStr(R.string.GMLightOrHorn),},
            {"C1020300", "C1020301"}};

    ISettingItem item_C104 = new SettingItem();
    String[][] str_C104 = {
            {getStr(R.string.Close), getStr(R.string.Low),getStr(R.string.Middle), getStr(R.string.High),},
            {"C1020400", "C1020401","C1020402", "C1020403"}};

    ISettingItem item_C105 = new SettingItem();
    String[][] str_C105 = {
            {"1","2","3","4","5","6","7"},
            {"C1020500", "C1020501","C1020502", "C1020503","C1020504", "C1020505","C1020506", "C1020507"}};

    ISettingItem item_C106 = new SettingItem();
    String[][] str_C106 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C1020600", "C1020601"}};

    ISettingItem item_C107 = new SettingItem();
    String[][] str_C107 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C1020700", "C1020701"}};

    ISettingItem item_C108 = new SettingItem();
    String[][] str_C108 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C1020800", "C1020801"}};
    ISettingItem item_C109 = new SettingItem();
    String[][] str_C109 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C1020900", "C1020901"}};
    ISettingItem item_C10A = new SettingItem();
    String[][] str_C10A = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C1020A00", "C1020A01"}};
    ISettingItem item_C10B = new SettingItem();
    String[][] str_C10B = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C1020B00", "C1020B01"}};
    ISettingItem item_C10C = new SettingItem();
    String[][] str_C10C = {
            {getStr(R.string.Doblo_Metric_system), getStr(R.string.Doblo_American_system)},
            {"C1020C00", "C1020C01"}};
    ISettingItem item_C10D = new SettingItem();
    String[][] str_C10D = {
            {getStr(R.string.bnr_jp_c), getStr(R.string.bnr_jp_f)},
            {"C1020D00", "C1020D01"}};

    ISettingItem item_C10E = new SettingItem();
    String[][] str_C10E = {
            {getStr(R.string.b70_mode_24), getStr(R.string.b70_mode_12)},
            {"C1020E00", "C1020E01"}};

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ISettingItem item_C201 = new SettingItem();
    String[][] str_C201 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hm_10s),
                    getStr(R.string.hm_20s), getStr(R.string.hm_30s),getStr(R.string.hm_60s),getStr(R.string.HDF1_120s)},
            {"C2020101", "C2020102","C2020103","C1020204","C2020105","C1020206"}};

    ISettingItem item_C202 = new SettingItem();
    String[][] str_C202 = {
            {getStr(R.string.hw_gm_close), "5km/h","10km/h", "15km/h","20km/h"},
            {"C2020201", "C2020202", "C2020203", "C2020204", "C2020205"}};

    ISettingItem item_C203 = new SettingItem();
    String[][] str_C203 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C2020300", "C2020301"}};

    ISettingItem item_C204 = new SettingItem();
    String[][] str_C204 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C2020400", "C2020401"}};

    ISettingItem item_C205 = new SettingItem();
    String[][] str_C205 = {
            {getStr(R.string.jac_static_sigle_color), getStr(R.string.jac_breath_sigle_color),
                    getStr(R.string.str_bicolor_breathing),getStr(R.string.str_speed_mode),getStr(R.string.musical_rhythm)},
            {"C2020501", "C2020502","C2020503", "C2020504", "C2020505"}};

    ISettingItem item_C206 = new SettingItem();
    String[][] str_C206 = {
            {"1","2","3","4"},
            {"C2020601", "C2020602","C2020603", "C2020604"}};

    ISettingItem item_C207 = new SettingItem();
    String[][] str_C207 = {
            {getStr(R.string.str_follow_position_lamp), getStr(R.string.str_forced_opening)},
            {"C2020700", "C2020701"}};

    ISettingItem item_C208 = new SettingItem();
    ISettingItem item_C209 = new SettingItem();

    ISettingItem item_C20A = new SettingItem();
    String[][] str_C20A = {
            {"1","2","3","4","5","6","7","8"},
            {"C2020A01", "C2020A02","C2020A03", "C2020A04",
            "C2020A05", "C2020A06","C2020A07", "C2020A08",}};

    private void initBJ30Setting(){
        item_C201.setItemTitle(getStr(R.string.djgm_LockILLDelay));
        item_C201.setItemDialogStr(str_C201);

        item_C202.setItemTitle(getStr(R.string.E_AUTO_LOCK));
        item_C202.setItemDialogStr(str_C202);

        item_C203.setItemTitle(getStr(R.string.jac_atmos_lamp_switch));
        item_C203.setItemDialogStr(str_C203);

        item_C204.setItemTitle(getStr(R.string.main_atmosphere));
        item_C204.setItemDialogStr(str_C204);

        item_C205.setItemTitle(getStr(R.string.str_atmosphere_model));
        item_C205.setItemDialogStr(str_C205);

        item_C206.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
        item_C206.setItemDialogStr(str_C206);

        item_C207.setItemTitle(getStr(R.string.str_opening_mode_atmosphere));
        item_C207.setItemDialogStr(str_C207);

        item_C208.setItemTitle(getStr(R.string.AmbientLightColor) + "A");
        item_C208.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_C208.setShowValue("0");

        item_C209.setItemTitle(getStr(R.string.AmbientLightColor) + "B");
        item_C209.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_C209.setShowValue("0");

        item_C20A.setItemTitle(getStr(R.string.str_atmosphere_lamp_breathing));
        item_C20A.setItemDialogStr(str_C20A);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_C201);
        settingList = addToSettingItem(settingList, item_C202);
        settingList = addToSettingItem(settingList, item_C203);
        settingList = addToSettingItem(settingList, item_C204);
        settingList = addToSettingItem(settingList, item_C205);
        settingList = addToSettingItem(settingList, item_C206);
        settingList = addToSettingItem(settingList, item_C207);
        settingList = addToSettingItem(settingList, item_C208);
        settingList = addToSettingItem(settingList, item_C209);
        settingList = addToSettingItem(settingList, item_C20A);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    private void initSetting() {
        item_C102.setItemTitle(getStr(R.string.djgm_LockILLDelay));
        item_C102.setItemDialogStr(str_C102);

        item_C103.setItemTitle(getStr(R.string.GMRemoteLockFeedback));
        item_C103.setItemDialogStr(str_C103);

        item_C104.setItemTitle(getStr(R.string.main_atmosphere));
        item_C104.setItemDialogStr(str_C104);

        item_C105.setItemTitle(getStr(R.string.str_streaming_rearview_brightness));
        item_C105.setItemDialogStr(str_C105);

        item_C106.setItemTitle(getStr(R.string.str_streaming_rearview_auto_anti_glare));
        item_C106.setItemDialogStr(str_C106);

        item_C107.setItemTitle(getStr(R.string.tyre_monitor));
        item_C107.setItemDialogStr(str_C107);

        item_C108.setItemTitle(getStr(R.string.daytime_driving_light));
        item_C108.setItemDialogStr(str_C108);

        item_C109.setItemTitle(getStr(R.string.SeatWelcomeFunc));
        item_C109.setItemDialogStr(str_C109);

        item_C10A.setItemTitle(getStr(R.string.str_p_unlock2));
        item_C10A.setItemDialogStr(str_C10A);

        item_C10B.setItemTitle(getStr(R.string.GMAutoMirrorFolding));
        item_C10B.setItemDialogStr(str_C10B);

        item_C10C.setItemTitle(getStr(R.string.str_unit_speed_oil));
        item_C10C.setItemDialogStr(str_C10C);

        item_C10D.setItemTitle(getStr(R.string.Peugeot_TempUnit));
        item_C10D.setItemDialogStr(str_C10D);

        item_C10E.setItemTitle(getStr(R.string.b70_set_mode));
        item_C10E.setItemDialogStr(str_C10E);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_C102);
        settingList = addToSettingItem(settingList, item_C103);
        settingList = addToSettingItem(settingList, item_C104);
        settingList = addToSettingItem(settingList, item_C105);
        settingList = addToSettingItem(settingList, item_C106);
        settingList = addToSettingItem(settingList, item_C107);
        settingList = addToSettingItem(settingList, item_C108);
        settingList = addToSettingItem(settingList, item_C109);
        settingList = addToSettingItem(settingList, item_C10A);
        settingList = addToSettingItem(settingList, item_C10B);
        settingList = addToSettingItem(settingList, item_C10C);
        settingList = addToSettingItem(settingList, item_C10D);
        settingList = addToSettingItem(settingList, item_C10E);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    class BJ80_Radar_OnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {

            switch (v.getId()) {
                case R.id.camera_change:

                    break;
                case R.id.crtl_360_front:    // 标准模式
                    sendStringCmd("330100");
                    break;
                case R.id.crtl_360_rear://广角模式
                    sendStringCmd("330101");
                    break;
                case R.id.crtl_360_left: //俯角模式
                    sendStringCmd("330102");
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
//					case R.id.crtl_360_right:
//						sendStringCmd("83020A04");
//						break;
//					case R.id.crtl_360_vision_set:
//						sendStringCmd("83020A05");
//						break;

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

    @Override
    public void RequestData() {

    }

    //空调
    private byte[] airArr = null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0] & 0xFF) {
            case 0x20: // 方控信息
                if(pData[3] == 0x01){
                    handleSWCPress(pData[2]&0xFF);
                }else if(pData[3] == 0x00){
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x21:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                readAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, 0);
                break;
            case 0x22: // 后方雷达
                ReadRearRadarInfo(pData, size);
                break;
            case 0x23:
                ReadFrontRadarInfo(pData, size);
                break;
            case 0x24:
                readDoorInfo(pData);
                break;
            case 0x29:
                readAngleInfo(pData,size);
                break;
            case 0x40:
                readSettingInfo(pData,size);
                break;
            case 0x41:
                readSettingInfo0x41(pData,size);
                break;
        }
        return false;
    }

    private int old_outdoor_temp = 0;
    private void readAirInfo(byte[] pData, int size){
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if (Util.getData(pData[2], 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.dual(Util.getData(pData[2], 2));
        air_obj.frontDisFog(Util.getData(pData[2], 1));
        air_obj.rearDisFog(Util.getData(pData[2], 0));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));

        if ((pData[4] & 0xFF) == 0x24) {
            air_obj.setLeftTemp("LO");
        } else if ((pData[4] & 0xFF) == 0x3F) {
            air_obj.setLeftTemp("HI");
        } else if( pData[4]>= 0x25 && pData[4]<=0x3B ){
            float temp = ((pData[4] & 0xff) - 0x25) * 0.5f + 18.5f;
            air_obj.setLeftTemp(temp + "℃");
        } else{
            air_obj.setLeftTemp("--");
        }

        if ((pData[5] & 0xFF) == 0x24) {
            air_obj.setRightTemp("LO");
        } else if ((pData[5] & 0xFF) == 0x3F) {
            air_obj.setRightTemp("HI");
        } else if( pData[5]>= 0x25 && pData[5]<=0x3B ){
            float temp = ((pData[5] & 0xff) - 0x25) * 0.5f + 18.5f;
            air_obj.setRightTemp(temp + "℃");
        } else{
            air_obj.setRightTemp("--");
        }
        air_obj.setAirQuality(Util.getData(pData[6],5));
        air_obj.setIon(Util.getData(pData[6],2));
        air_obj.leftChairHeat(Util.getData(pData[7],4,7));
        air_obj.rightChairHeat(Util.getData(pData[7],0,3));


        if(Util.getData(pData[6], 7) == 1) {
            air_obj.setAutoLevel(3);
        } else {
            air_obj.setAutoLevel(0);
        }

        if(old_outdoor_temp != (pData[7] & 0xFF)){
            mCanbusData.outdoortemp = ((pData[7]&0xFF)*0.5 - 40.0f) + mServiceContext.getString(R.string.Centigrade);
            old_outdoor_temp = pData[7]&0xFF;
        }

        if (CanApp.air_show && air_obj.getPowerFlag() == 1) {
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

    @Override
    public void ModeChangCallBack(int curMode, String packageName) {
        super.ModeChangCallBack(curMode, packageName);
        byte[] pData = new byte[10];
        pData[0] = (byte) 0xC0;
        pData[1] = (byte) 0x08;
        switch (curMode) {
            case AppMode.TUNER:
                sendRadioInfo();
                break;
            case AppMode.BTA2DP:
                pData[2] = 0x0B;
                sendCmdToCan(pData, pData.length);
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                pData[2] = 0x08;
                sendCmdToCan(pData, pData.length);
                break;
            case AppMode.AUX:
                pData[2] = 0x07;
                sendCmdToCan(pData, pData.length);
                break;
            default:
                break;
        }
    }

    private void sendRadioInfo(){
        byte[] pData = new byte[10];
        pData[0] = (byte)0xC0;
        pData[1] = (byte)0x08;
        pData[2] = (byte) 0x01;
        pData[3] = (byte) 0x01;
        if(RadioInfoData.RadioInfo_band == 0){
            pData[4] = 0x01;
        }else if( RadioInfoData.RadioInfo_band == 1 ){
            pData[4] = 0x02;
        }else if( RadioInfoData.RadioInfo_band == 2 ){
            pData[4] = 0x03;
        }else {
            pData[4] = 0x11;
        }

        pData[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        pData[6] = (byte) ((RadioInfoData.RadioInfo_Freq >> 8) & 0xff);
        pData[7] = (byte) RadioInfoData.RadioInfo_FreqNum;

        sendCmdToCan(pData,pData.length);
    }

    private void readSettingInfo(byte[] pData, int size){
        item_C102.setItemIndex(pData[2] & 0xff);
        item_C103.setItemIndex(pData[3] & 0xff);
        item_C104.setItemIndex(pData[4] & 0xff);
        item_C105.setItemIndex(pData[5] & 0xff);
        item_C106.setItemIndex(pData[6] & 0xff);
        item_C107.setItemIndex(pData[7] & 0xff);
        item_C108.setItemIndex(pData[8] & 0xff);
        item_C109.setItemIndex(pData[9] & 0xff);
        item_C10A.setItemIndex(pData[10] & 0xff);
        item_C10B.setItemIndex(pData[11] & 0xff);
        item_C10C.setItemIndex(pData[12] & 0xff);
        item_C10D.setItemIndex(pData[13] & 0xff);
        item_C10E.setItemIndex(pData[14] & 0xff);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void readSettingInfo0x41(byte[] pData, int size){
        item_C201.setItemIndex( (pData[2] & 0xff) - 1);
        item_C202.setItemIndex( (pData[3] & 0xff) - 1);
        item_C203.setItemIndex(pData[4] & 0xff);
        item_C204.setItemIndex(pData[5] & 0xff);
        item_C205.setItemIndex( (pData[6] & 0xff) - 1);
        item_C206.setItemIndex( (pData[7] & 0xff) - 1);
        item_C207.setItemIndex(pData[8] & 0xff);
        item_C20A.setItemIndex(pData[11] & 0xff);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        if(CanApp.getCanBusType()== AutoCanBusType.OD_BAIC_BJ80){
            sendTimeInfoBJ80();
        }else {
            sendTimeInfo();
        }
    }

    private void sendTimeInfoBJ80(){
        time = new Time();
        time.setToNow();

        byte[] srcCmd = new byte[8];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = (byte) 0x85;
        srcCmd[1] = (byte) 0x06;
        srcCmd[2] = (byte) (time.year - 2000);
        srcCmd[3] = (byte) (time.month + 1);
        srcCmd[4] = (byte) time.monthDay;
        srcCmd[5] = (byte) time.hour;
        srcCmd[6] = (byte) time.minute;
        srcCmd[7] = (byte) time.second;

        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    Time time = null;
    int old_minute = -1;
    private void sendTimeInfo() {
        time = new Time();
        time.setToNow();

        byte[] srcCmd = new byte[9];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = (byte) 0x85;
        srcCmd[1] = (byte) 0x07;
        srcCmd[2] = (byte) (time.year - 2000);
        srcCmd[3] = (byte) (time.month + 1);
        srcCmd[4] = (byte) time.monthDay;
        srcCmd[5] = (byte) time.hour;
        srcCmd[6] = (byte) time.minute;
        srcCmd[7] = (byte) time.second;
        String timeFormat = android.provider.Settings.System.getString(
                mResolver, android.provider.Settings.System.TIME_12_24);
        if (timeFormat != null && timeFormat.equals("24")) {
            srcCmd[8] = 0x01;
        } else {
            srcCmd[8] = 0x00;
        }

        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    @Override
    public void handleSWCPress(int keycode) {
        if(mCurrentSWCKeyCode != 0x00) {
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
            case 0x05:
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x06:
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                }
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x0A:
            case 0x20:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x19:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x21:
                mCurrentSWCKeyCode = K_MUSIC;
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
        }
    }

    @Override
    public void handleSWCRelease(int keycode) {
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
    }

    private int preDoorData = -1;
    private void readDoorInfo(byte[] pData){
        mDoorView.mFront = Util.getData(pData[2],2);
        mDoorView.mRear = Util.getData(pData[2], 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7);
        int nIsHasOneOpen =
                mDoorView.mRear + mDoorView.mFront
                        + mDoorView.mFrontLeft + mDoorView.mFrontRight
                        + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        }else{
            if(Util.getData(pData[2],3,7) != preDoorData) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        preDoorData = Util.getData(pData[3],3,7);
    }

    /**
     * 0到54 范围
     * -x : 左
     * x : 右
     *
     * @param pData
     */
    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 1;
        short tmpdata = (short) ((pData[2] & 0xFF) + ((pData[3] & 0xFF) << 8));

        if (tmpdata > ( 0x1e80 & 0xffff) ) {
            direction = 1;
            eps = (tmpdata - (0x1e80 & 0xffff)) / 109;
        } else {
            direction = -1;
            eps = ( (0x1e80 & 0xffff) - tmpdata ) / 109;
        }

        if (eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    private void ReadFrontRadarInfo(byte[] pData, int size) {

        mRadarVedioView.mFrontLeft = getRadarLevel(Util.byteToInt(pData[2]),4);
        mRadarView.mFrontLeft = getRadarLevel(Util.byteToInt(pData[2]),4);
        mRadarVedioView.mFrontMidLeft = getRadarLevel(Util.byteToInt(pData[3]),4);
        mRadarView.mFrontMidLeft = getRadarLevel(Util.byteToInt(pData[3]),4);
        mRadarVedioView.mFrontMidRight = getRadarLevel(Util.byteToInt(pData[4]),4);
        mRadarView.mFrontMidRight = getRadarLevel(Util.byteToInt(pData[4]),4);

        mRadarVedioView.mFrontRight = getRadarLevel(Util.byteToInt(pData[5]),4);
        mRadarView.mFrontRight = getRadarLevel(Util.byteToInt(pData[5]),4);

        if (mbackCarStatus == START) {
            mRadarVedioView.RefreshUpdata();
        } else {
            // mRadarView.Refresh();
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
    }

    private void ReadRearRadarInfo(byte[] pData, int size) {

        mRadarVedioView.mRearLeft = getRadarLevel(Util.byteToInt(pData[2]),4);
        mRadarView.mRearLeft = getRadarLevel(Util.byteToInt(pData[2]),4);
        mRadarVedioView.mRearMidLeft = getRadarLevel(Util.byteToInt(pData[3]),4);
        mRadarView.mRearMidLeft = getRadarLevel(Util.byteToInt(pData[3]),4);
        mRadarVedioView.mRearMidRight = getRadarLevel(Util.byteToInt(pData[4]),4);
        mRadarView.mRearMidRight = getRadarLevel(Util.byteToInt(pData[4]),4);

        mRadarVedioView.mRearRight = getRadarLevel(Util.byteToInt(pData[5]),4);
        mRadarView.mRearRight = getRadarLevel(Util.byteToInt(pData[5]),4);

        if (mbackCarStatus == START) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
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
                    level_temp = 2;
                } else if (radarData == 5) {
                    level_temp = 1;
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
                if (radarData < 8) {
                    level_temp = 8 - radarData;
                }
                Log.i(TAG, "level temp " + level_temp);
                break;
        }

        return level_temp;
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

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte cmdByte[] = new byte[4];
        cmdByte[0] = (byte) 0xA8;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x00;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x02;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x03;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if( air_obj.getCycleMode() == 1){
                        cmdByte[2] = 0x04;
                        cmdByte[3] = 0x01;
                    }else {
                        cmdByte[2] = 0x05;
                        cmdByte[3] = 0x01;
                    }
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x06;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x07;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x08;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x09;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0A;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0B;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0C;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0D;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0E;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0F;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x11;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x12;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_ion:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x13;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_quality:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x14;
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
    public IAir getAirBean() {
        if(air_obj==null) {
            air_obj=new AIR();
        }
        return air_obj;
    }

    @Override
    public CanAirWindowDisp getAirWindow() {
        if(mAirView==null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        }
        return  mAirView;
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
