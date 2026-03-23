package com.hcn.autocan.luzheng.Nissan;

import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_PREV;

import android.content.Context;
import android.os.Message;
import android.support.annotation.UiThread;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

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
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.jeep.EQFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.raise.gm.GMOnstarFragment_Raise;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.cd.CD_Item;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.autocan.ui.virtual_button.VirtualButtonData;
import com.hcn.autocan.ui.virtual_button.VirtualButtonFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.security.AuthProvider;
import java.util.ArrayList;

/**
 * @Author: yuhaifeng
 * @Time: 2023/01/17
 * @Describe: 路征2003-2007款Teana串口通讯协议V1.11
 */
public class LZ_Nissan_TeanaDataDecorder extends CanDataBaseDecorder {

    CanBaseData mCanbusData;
    SharedPreferencesUtil mSharedPreferencesUtil = null;

    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    private IAir air_obj;
    private IAir air_obj_rear;

    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();
    private FrontRadarWindow mFrontRadarView = null;

    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            { R.drawable.can_tpms, R.string.TPMS },
            {R.drawable.can_cd, R.string.main_carcd},
    };

    int[][] Menu_GTR = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            { R.drawable.can_tpms, R.string.TPMS },
            { R.drawable.can_car_pc, R.string.muti_media_buttons },
            { R.drawable.can_eq, R.string.main_caneq },
    };

    int[] AIR_INVISIBLE_ID= {
            R.id.air_set_ion,
            R.id.air_set_wind_up,
            R.id.air_set_max_front,
            R.id.air_set_ac_max,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_auto,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_wind_mode,
            R.id.air_set_dual,
    };

    public LZ_Nissan_TeanaDataDecorder(Context mContext) {
        super(mContext);

        air_obj = new AIR();
        air_obj_rear = new AIR();

        mCanbusData = getCanbusData();
        air_obj.setVisibleID(VISIBLE_ID);
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_luzheng_NISSAN_08_15GTR){
            mRadarVedioView.SetRadarDisplay(0, true);
        }else {
            mRadarVedioView.SetRadarDisplay(2, true);
        }
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();
        initCdData();
        initVirtualButton();
        initEQ();
        initTpms(mContext);
    }

    ISettingItem item_C60D = new SettingItem();
    String[][] str_C60D = {{ getStr(R.string.hw_bk_avg_oil), getStr(R.string.mileage)}
            ,{"C6030D0000","C6030D0100"}};

    ISettingItem item_C602 = new SettingItem();
    String[][] str_C602 = {{ getStr(R.string.OFF), getStr(R.string.ON)}
            ,{"C603020000","C603020100"}};

    ISettingItem item_C606 = new SettingItem();
    String[][] str_C606 = {{ getStr(R.string.hw_one_level),getStr(R.string.hw_two_level),
            getStr(R.string.hw_three_level),getStr(R.string.hw_four_level)}
            ,{"C603060000","C603060100","C603060200","C603060300"}};

    ISettingItem item_C607 = new SettingItem();
    String[][] str_C607 = {{ getStr(R.string.OFF), "30 sec", "45 sec","60 sec","90 sec",
            "120 sec","150 sec","180 sec"}
            ,{"C603070000","C603070100","C603070200","C603070300","C603070400",
            "C603070500","C603070600","C603070700"}};

    ISettingItem item_C608 = new SettingItem();
    String[][] str_C608 = {{ getStr(R.string.OFF), getStr(R.string.ON)}
            ,{"C603080000","C603080100"}};

    ISettingItem item_C6FF = new SettingItem();
    String[][] str_C6FF = {{ getStr(R.string.raise_re_set)}
            ,{"C603FF0000"}};

    ISettingItem item_C60B = new SettingItem();
    String[][] str_C60B = {{ getStr(R.string.OFF),getStr(R.string.ON)}
            ,{"C6030B0000","C6030B0100"}};

    ISettingItem item_C60C = new SettingItem();
    String[][] str_C60C = {{ getStr(R.string.OFF),getStr(R.string.ON)}
            ,{"C6030C0000","C6030C0100"}};

    ISettingItem item_C60f = new SettingItem();
    String[][] str_C60f = {{ getStr(R.string.OFF),getStr(R.string.ON)}
            ,{"C6030f0000","C6030f0100"}};

    ISettingItem item_C610 = new SettingItem();
    String[][] str_C610 = {{ getStr(R.string.OFF),getStr(R.string.ON)}
            ,{"C603100000","C603100100"}};

    ISettingItem item_C611 = new SettingItem();
    String[][] str_C611 = {{ "0","1","2"}
            ,{"C603110000","C603110100","C603110200"}};

    ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }
    private void initSetting(){

        settingList_one.clear();

        item_C60D.setItemTitle(getStr(R.string.reset_f));
        item_C60D.setItemDialogStr(str_C60D);

        item_C602.setItemTitle(getStr(R.string.str_nissan_selective_door));
        item_C602.setItemDialogStr(str_C602);

        item_C606.setItemTitle(getStr(R.string.bnr_jp_front_light_sensor));
        item_C606.setItemDialogStr(str_C606);

        item_C607.setItemTitle(getStr(R.string.RCheryFrontLightDelay));
        item_C607.setItemDialogStr(str_C607);

        item_C608.setItemTitle(getStr(R.string.str_wiper_rain_sensor));
        item_C608.setItemDialogStr(str_C608);

        item_C60B.setItemTitle(getStr(R.string.str_nissan_intelligent_key));
        item_C60B.setItemDialogStr(str_C60B);

        item_C60C.setItemTitle(getStr(R.string.str_nissan_intelligent_key));
        item_C60C.setItemDialogStr(str_C60C);

        item_C6FF.setItemTitle(getStr(R.string.reset_all));
        item_C6FF.setItemDialogStr(str_C6FF);

        item_C60f.setItemTitle(getStr(R.string.ParkAssistSwitch));
        item_C60f.setItemDialogStr(str_C60f);

        item_C610.setItemTitle(getStr(R.string.str_show_right_radar_only));
        item_C610.setItemDialogStr(str_C610);

        item_C611.setItemTitle(getStr(R.string.str_radar_sensitivity));
        item_C611.setItemDialogStr(str_C611);

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_luzheng_NISSAN_08_15GTR){
            settingList_one=addToSettingItem(settingList_one, item_C602);
            settingList_one=addToSettingItem(settingList_one, item_C606);
            settingList_one=addToSettingItem(settingList_one, item_C607);
            settingList_one=addToSettingItem(settingList_one, item_C608);
            settingList_one=addToSettingItem(settingList_one, item_C60B);
            settingList_one=addToSettingItem(settingList_one, item_C60C);
            settingList_one=addToSettingItem(settingList_one, item_C6FF);
            settingList_one=addToSettingItem(settingList_one, item_C60D);
            settingList_one=addToSettingItem(settingList_one, item_C60f);
            settingList_one=addToSettingItem(settingList_one, item_C610);
            settingList_one=addToSettingItem(settingList_one, item_C611);
        }else {
            settingList_one=addToSettingItem(settingList_one, item_C60D);
        }



        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList_one);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }else if( imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }else if( imageID == R.drawable.can_cd ){
            sendStringCmd("C00101");
            canActivity.switchFragment(CanCDFragment.class.getName());
        }else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        }else if(imageID == R.drawable.can_car_pc){
            canActivity.switchFragment(VirtualButtonFragment.class.getName());
        }else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class.getName());
        }
    }

    private void initTpms(Context mContext) {
        front_left_tpms = new TPMS(mContext);
        front_right_tpms = new TPMS(mContext);
        rear_left_tpms = new TPMS(mContext);
        rear_right_tpms = new TPMS(mContext);
        bk_tpms = new TPMS(mContext);
    }

    @Override
    public void RequestData() {
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_luzheng_NISSAN_03_07TEANA){
            sendStringCmd("C6030E0100");
        }else {
            sendStringCmd("C6030E0000");
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null){
            mCanbusData = new CanBaseData() {
            };
        }
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_luzheng_NISSAN_08_15GTR){
            return Menu_GTR;
        }
        return Menu;
    }

    private byte[] airInfo=null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]&0xFF){
            case 0x20:
                if(pData[2] == 0x15){
                    goToOffset(pData[3],OpandoraKeyIndex.KEY_VOL_ADD);
                }else if(pData[2] == 0x16){
                    goToOffset(pData[3],OpandoraKeyIndex.KEY_VOL_DEC);
                }else if(pData[2] == 0x18){
                    goToOffset(pData[3],OpandoraKeyIndex.KEY_SEEK_DOWN);
                }else if(pData[2] == 0x19){
                    goToOffset(pData[3],OpandoraKeyIndex.KEY_SEEK_UP);
                }
                if(pData[3] == 0x01){
                    handleSWCPress(pData[2]&0xFF);
                }else if(pData[3] == 0x00){
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x22:
            case 0x23:
                readRadarInfo(pData,size);
                break;
            case 0x27:
                if(!Util.checkDiff(pData,airInfo,pData[0],2)) {
                    return false;
                }
                ReadAirInfo(pData,size);
                airInfo=pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x24:
                readDoorInfo(pData,size);
                break;
            case 0x29:
                readAngleInfo(pData,size);
                break;
            case (byte)0x30:
                readVersionInfo(pData,size);
                break;
            case 0x34:
            case 0x35:
            case 0x37:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_luzheng_NISSAN_08_15GTR){
                    readGTRCarMsg(pData,size);
                }else {
                    readCarMsg(pData,size);
                }
                break;
            case 0x36:
                readTpmsInfo(pData,size);
                break;
            case 0x38:
                readSetting(pData,size);
                break;
            case 0x39:
                if(CanApp.getCanBusType()  == AutoCanBusType.eCBT_luzheng_NISSAN_08_15GTR){
                    readEqInfo(pData,size);
                }else {
                    readDiscInfo(pData, size);
                }
                break;
            default:
                break;
        }
        return false;
    }

    private void readRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (pData[0] == 0x22) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 4);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 4);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 4);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5], 4);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 4);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 4);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 4);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5], 4);
        }
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 4);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 4);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 4);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 4);
            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 4);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 4);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 4);
            mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 4);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }
    }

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
                if (radarData < 8) {
                    level_temp = 8 - radarData;
                }
                break;
        }

        return level_temp;
    }

    private void readSetting(byte[] pData,int size){
        if( ((pData[4] & 0xff) >= 0x00) && (pData[4] & 0xff) <= 0x01 ){
            item_C602.setItemIndex(pData[4] & 0xff );
        }
        if( (pData[8] & 0xff) >= 0x00 && (pData[8] & 0xff) <= 0x03 ){
            item_C606.setItemIndex(pData[8] & 0xff );
        }
        if( (pData[9] & 0xff) >= 0x00 && (pData[9] & 0xff) <= 0x03 ){
            item_C607.setItemIndex(pData[9] & 0xff );
        }
        if( (pData[10] & 0xff) >= 0x00 && (pData[10] & 0xff) <= 0x03 ){
            item_C608.setItemIndex(pData[10] & 0xff );
        }
        item_C60B.setItemIndex(Util.getData(pData[13],7));
        item_C60C.setItemIndex(Util.getData(pData[13],6));
        item_C60f.setItemIndex(Util.getData(pData[13],5));
        item_C610.setItemIndex(Util.getData(pData[13],4));
        item_C611.setItemIndex(Util.getData(pData[14],6,7));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private int rptStatus = 0;
    private int rdmStatus = 0;
    private int playStatus = 2;
    private void readDiscInfo(byte[] pData, int size){
        String msg=
                getStr(R.string.disc1)+":"+ getDiscState(Util.getData(pData[2],0))+"\n"
                        +getStr(R.string.disc2)+":"+ getDiscState(Util.getData(pData[2],1))+"\n"
                        +getStr(R.string.disc3)+":"+ getDiscState(Util.getData(pData[2],2))+"\n"
                        +getStr(R.string.disc4)+":"+ getDiscState(Util.getData(pData[2],3))+"\n"
                        +getStr(R.string.disc5)+":"+ getDiscState(Util.getData(pData[2],4))+"\n"
                        +getStr(R.string.disc6)+":"+ getDiscState(Util.getData(pData[2],5))+"\n";
        mCD_data.getItem_other_msg().setText(msg);

        String discState = "CD/DVD-"+ Util.getData(pData[4],0,3);
        mCD_data.getItem_status().setText(discState);

        mCD_data.getItem_tv_id3_index_msg().setText(pData[5] + "");

        mCD_data.getItem_tv_current_time().setText(getStr(R.string.current_play_time)
                +"    "+pData[6]+":"+pData[7]);

        if(Util.getData(pData[4],4,7) == 1) {
            playStatus = 1;
            mCD_data.getItem_btn_play().setText(getStr(R.string.bnr_mazda_play));
        }else if(Util.getData(pData[4],4,7) == 2) {
            playStatus = 2;
            mCD_data.getItem_btn_play().setText(getStr(R.string.bnr_mazda_pause));
        }

        if(Util.getData(pData[3],4,7) == 0){
            rptStatus = 0;
            mCD_data.getItem_btn_repeat().setText(getStr(R.string.rpt_off));
            mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_n);
        }else if(Util.getData(pData[3],4,7) == 1){
            rptStatus = 1;
            mCD_data.getItem_btn_repeat().setText(getStr(R.string.all_disc_rpt));
            mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
        }else if(Util.getData(pData[3],4,7) == 2){
            rptStatus = 2;
            mCD_data.getItem_btn_repeat().setText(getStr(R.string.track_repeat));
            mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
        }else {
            rptStatus = 3;
            mCD_data.getItem_btn_repeat().setText(getStr(R.string.one_disc_rpt));
            mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
        }

        if(Util.getData(pData[3],0,3) == 0){
            rdmStatus = 0;
            mCD_data.getItem_btn_random().setText(getStr(R.string.rdm_off));
            mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_n);
        }else if(Util.getData(pData[3],0,3) == 1){
            rdmStatus = 1;
            mCD_data.getItem_btn_random().setText(getStr(R.string.all_disc_rdm));
            mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
        }else {
            rdmStatus = 2;
            mCD_data.getItem_btn_random().setText(getStr(R.string.one_disc_rdm));
            mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private String getDiscState(int data){
        switch (data){
            case 1:
                return "DVD";
            default:
                return getStr(R.string.dogen_crown_no_disk);
        }
    }

    @Override
    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }

    private void readTpmsInfo(byte[] pData, int size) {
        //左前胎压处理
        tpmsList.clear();
        //前左
        if( Util.getData(pData[6],6) == 0){
            front_left_tpms.setPressureStr("***");
        }else {
            int valueKpa = Util.getData(pData[6],2) * 256 + (pData[3] & 0xff);
            front_left_tpms.setPressureStr( valueKpa +" KPA");
        }
        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        tpmsList.add(front_left_tpms);

        //前右
        if( Util.getData(pData[6],7) == 0){
            front_right_tpms.setPressureStr("***");
        }else {
            int valueKpa = Util.getData(pData[6],3) * 256 + (pData[2] & 0xff);
            front_right_tpms.setPressureStr( valueKpa +" KPA");
        }
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        tpmsList.add(front_right_tpms);

        //后左
        if( Util.getData(pData[6],4) == 0){
            rear_left_tpms.setPressureStr("***");
        }else {
            int valueKpa = Util.getData(pData[6],0) * 256 + (pData[5] & 0xff);
            rear_left_tpms.setPressureStr( valueKpa +" KPA");
        }
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        tpmsList.add(rear_left_tpms);

        //后右
        if( Util.getData(pData[6],5) == 0){
            rear_right_tpms.setPressureStr("***");
        }else {
            int valueKpa = Util.getData(pData[6],1) * 256 + (pData[4] & 0xff);
            rear_right_tpms.setPressureStr( valueKpa +" KPA");
        }
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        tpmsList.add(rear_right_tpms);

        //备胎
        bk_tpms.setPressureStr("");
        bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
        bk_tpms.setTyrePressMsg("");
        tpmsList.add(bk_tpms);
        //刷新
        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);
    }

    @Override
    public CD_Data getCdData() {
        return mCD_data;
    }

    ArrayList<ICarInfoItem> myCarInfoList = null;
    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    ICarInfoItem itemGTRDis = new CarInfoItem();
    ICarInfoItem itemGTRTotalDis = new CarInfoItem();
    ICarInfoItem itemGTRLiquidTemp = new CarInfoItem();
    ICarInfoItem itemBrakePedal = new CarInfoItem();
    ICarInfoItem itemAccelPedal = new CarInfoItem();
    ICarInfoItem itemEgnOilTemp = new CarInfoItem();
    ICarInfoItem itemTransOilTemp = new CarInfoItem();
    ICarInfoItem itemEngOilPre = new CarInfoItem();
    ICarInfoItem itemTransOilPre = new CarInfoItem();

    ICarInfoItem itemBoost = new CarInfoItem();
    ICarInfoItem itemGear = new CarInfoItem();

    private void readGTRCarMsg(byte pData[],int size){

        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }

        if(pData[0] == (byte)0x35){
            int valueDistanceAble = Util.get2byteToInt(pData[4],pData[5]);
            itemGTRDis.setTitle(getStr(R.string.Distance_able));
            if(valueDistanceAble == 0){
                itemGTRDis.setValue("--");
            }else {
                itemGTRDis.setValue(valueDistanceAble + getStr(R.string.km));
            }
            if(!myCarInfoList.contains(itemGTRDis)){
                myCarInfoList.add(itemGTRDis);
            }

            int valueTotalDistance = Util.get3byteToInt(pData[9],pData[10],pData[11]);
            itemGTRTotalDis.setTitle(getStr(R.string.hw_jh_sum_mile));
            if(valueTotalDistance == 0){
                itemGTRTotalDis.setValue("--");
            }else {
                itemGTRTotalDis.setValue(valueTotalDistance + getStr(R.string.km));
            }
            if(!myCarInfoList.contains(itemGTRTotalDis)){
                myCarInfoList.add(itemGTRTotalDis);
            }

            float temp =  -40 + (pData[8] & 0x7f);
            if(Util.getData(pData[12],7) == 0){
                mCanbusData.outdoortemp = temp + getStr(R.string.Centigrade);
            }else {
                mCanbusData.outdoortemp =  String.format("%.0f",temp * 1.8f + 32) + getStr(R.string.Fahrenheit);
            }
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);

            String strLiquidTemp = "";
            float LiquidTemp = -40 + (pData[2] & 0x7f);
            if(Util.getData(pData[12],7) == 0){
                strLiquidTemp = LiquidTemp + getStr(R.string.Centigrade);
            }else {
                strLiquidTemp =  String.format("%.0f",LiquidTemp * 1.8f + 32) + getStr(R.string.Fahrenheit);
            }
            itemGTRLiquidTemp.setTitle(getStr(R.string.hw_haval_liquid_temp));
            itemGTRLiquidTemp.setValue(strLiquidTemp);
            if(!myCarInfoList.contains(itemGTRLiquidTemp)){
                myCarInfoList.add(itemGTRLiquidTemp);
            }
        }else {
            int brakeValue = pData[2] & 0xff;
            itemBrakePedal.setTitle(getStr(R.string.car_brakepedal));
            itemBrakePedal.setValue(brakeValue + getStr(R.string.xbs_bnbn_unit_bfb));
            if(!myCarInfoList.contains(itemBrakePedal)){
                myCarInfoList.add(itemBrakePedal);
            }

            int accelValue = pData[3] & 0xff;
            itemAccelPedal.setTitle("accel pedal");
            itemAccelPedal.setValue(accelValue + getStr(R.string.xbs_bnbn_unit_bfb));
            if(!myCarInfoList.contains(itemAccelPedal)){
                myCarInfoList.add(itemAccelPedal);
            }

            float egnValue = -40 + (pData[4] & 0xff);
            String strEgnOilTemp = "";
            if(Util.getData(pData[12],7) == 0){
                strEgnOilTemp = egnValue + getStr(R.string.Centigrade);
            }else {
                strEgnOilTemp =  String.format("%.0f",egnValue * 1.8f + 32) + getStr(R.string.Fahrenheit);
            }
            itemEgnOilTemp.setTitle("egn oil temp");
            itemEgnOilTemp.setValue(strEgnOilTemp);
            if(!myCarInfoList.contains(itemEgnOilTemp)){
                myCarInfoList.add(itemEgnOilTemp);
            }

            float transValue = -40 + (pData[5] & 0xff);
            String strTransOilTemp = "";
            if(Util.getData(pData[12],7) == 0){
                strTransOilTemp = transValue + getStr(R.string.Centigrade);
            }else {
                strTransOilTemp =  String.format("%.0f",transValue * 1.8f + 32) + getStr(R.string.Fahrenheit);
            }
            itemTransOilTemp.setTitle("trans oil temp");
            itemTransOilTemp.setValue(strTransOilTemp);
            if(!myCarInfoList.contains(itemTransOilTemp)){
                myCarInfoList.add(itemTransOilTemp);
            }

            int transPresValue = Util.get2byteToInt(pData[6],pData[7]);
            itemEngOilPre.setTitle("eng oil temp");
            itemEngOilPre.setValue(transPresValue + getStr(R.string.kPa));
            if(!myCarInfoList.contains(itemEngOilPre)){
                myCarInfoList.add(itemEngOilPre);
            }

            int transOilPresValue = pData[8] & 0xff;
            itemTransOilPre.setTitle("trans oil pres");
            itemTransOilPre.setValue(transOilPresValue + "" );
            if(!myCarInfoList.contains(itemTransOilPre)){
                myCarInfoList.add(itemTransOilPre);
            }

            int boostValue = Util.get2byteToInt(pData[9],pData[10]);
            if( Util.getData(pData[9],7) == 1 ){
                boostValue = boostValue - 256 * 256 ;
            }
            itemBoost.setTitle("BOOST");
            itemBoost.setValue(boostValue + getStr(R.string.kPa));
            if(!myCarInfoList.contains(itemBoost)){
                myCarInfoList.add(itemBoost);
            }

            itemGear.setTitle("gear");
            String strGearValue = "";
            switch (pData[11] & 0xff){
                case 0x00:
                    strGearValue = "P";
                    break;
                case 0x01:
                    strGearValue = "R";
                    break;
                case 0x02:
                    strGearValue = "N";
                    break;
                case 0x03:
                case 0x04:
                case 0x05:
                case 0x06:
                case 0x07:
                case 0x08:
                    strGearValue = ((pData[11] & 0xff) - 2) + "";
                    break;
            }
            itemGear.setValue(strGearValue);
            if(!myCarInfoList.contains(itemGear)){
                myCarInfoList.add(itemGear);
            }
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[0]);
    }

    ICarInfoItem itemAverageOil = new CarInfoItem();
    ICarInfoItem itemOil = new CarInfoItem();
    ICarInfoItem itemDistance = new CarInfoItem();
    ICarInfoItem itemAverageSpeed = new CarInfoItem();

    ICarInfoItem itemDistanceAble = new CarInfoItem();
    ICarInfoItem itemTotalDistance = new CarInfoItem();

    private void readCarMsg(byte[] pData, int size){
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }

        if(pData[0] == (byte)0x37){
            int valueAverageOil = Util.get2byteToInt(pData[2],pData[3]);
            itemAverageOil.setTitle(getStr(R.string.hw_bk_avg_oil));
            if(valueAverageOil == 0){
                itemAverageOil.setValue("--");
            }else {
                itemAverageOil.setValue( String.format("%.1f",valueAverageOil * 0.1f) + getStr(R.string.L100km));
            }
            if(!myCarInfoList.contains(itemAverageOil)){
                myCarInfoList.add(itemAverageOil);
            }

            int valueOil = Util.get2byteToInt(pData[4],pData[5]);
            itemOil.setTitle(getStr(R.string.instantoil));
            if(valueOil == 0){
                itemOil.setValue("--");
            }else {
                itemOil.setValue( String.format("%.1f",valueOil * 0.1f) + getStr(R.string.L100km));
            }
            if(!myCarInfoList.contains(itemOil)){
                myCarInfoList.add(itemOil);
            }

            int valueDistance = Util.get3byteToInt(pData[6],pData[7],pData[8]);
            itemDistance.setTitle(getStr(R.string.raise_drive_trip));
            if(valueDistance == 0){
                itemDistance.setValue("--");
            }else {
                itemDistance.setValue( String.format("%.1f",valueDistance * 0.1f) + getStr(R.string.km));
            }
            if(!myCarInfoList.contains(itemDistance)){
                myCarInfoList.add(itemDistance);
            }

            int valueSpeed= Util.get2byteToInt(pData[9],pData[10]);
            itemAverageSpeed.setTitle(getStr(R.string.avgspeed));
            if(valueSpeed == 0){
                itemAverageSpeed.setValue("--");
            }else {
                itemAverageSpeed.setValue(  String.format("%.1f",valueSpeed * 0.1f) + getStr(R.string.bnr_jp_unit_kmh));
            }
            if(!myCarInfoList.contains(itemAverageSpeed)){
                myCarInfoList.add(itemAverageSpeed);
            }
        }else {
            int valueDistanceAble = Util.get2byteToInt(pData[4],pData[5]);
            itemDistanceAble.setTitle(getStr(R.string.Distance_able));
            if(valueDistanceAble == 0){
                itemDistanceAble.setValue("--");
            }else {
                itemDistanceAble.setValue(valueDistanceAble + getStr(R.string.km));
            }
            if(!myCarInfoList.contains(itemDistanceAble)){
                myCarInfoList.add(itemDistanceAble);
            }

            int valueTotalDistance = Util.get3byteToInt(pData[9],pData[10],pData[11]);
            itemTotalDistance.setTitle(getStr(R.string.hw_jh_sum_mile));
            if(valueTotalDistance == 0){
                itemTotalDistance.setValue("--");
            }else {
                itemTotalDistance.setValue(valueTotalDistance + getStr(R.string.km));
            }
            if(!myCarInfoList.contains(itemTotalDistance)){
                myCarInfoList.add(itemTotalDistance);
            }

            float temp =  -40 + (pData[8] & 0x7f);
            if(Util.getData(pData[12],7) == 0){
                mCanbusData.outdoortemp = temp + getStr(R.string.Centigrade);
            }else {
                mCanbusData.outdoortemp =  String.format("%.0f",temp * 1.8f + 32) + getStr(R.string.Fahrenheit);
            }

            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[0]);
    }

    /**
     * 5135 - 3025
     * @param pData
     */
    private void readAngleInfo(byte[] pData, int size){
        int eps;
        int direction;
        eps = Util.get2byteToInt(pData[3],pData[2]);
        if (Util.getData(pData[3],7) == 1) {
            direction = 1;
            eps = (65536 - eps) / 87;
        } else {//左转
            direction = -1;
            eps = eps / 87 ;
        }
        if(eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    @Override
    public void handleSWCPress(int keycode) {
        if(mCurrentSWCKeyCode != 0 || mbSWCLongPress == true){
            //按键尚未释放，当前键值不为0
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);
        //
        switch (keycode) {
            case 0x01:
            case 0x44:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
            case 0x45:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:
            case 0x12:
            case 0x11:
            case 0x47:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
            case 0x0F:
            case 0x0E:
            case 0x46:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x0D:
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
                break;
            case 0x1A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x1D:
            case 0x1E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            case 0x2A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x2C:
            case 0x2F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x2E:
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x30:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_0;
                break;
            case 0x31:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
                break;
            case 0x32:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
                break;
            case 0x33:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
                break;
            case 0x34:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
                break;
            case 0x35:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
                break;
            case 0x36:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
                break;
            case 0x37:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_7;
                break;
            case 0x38:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_8;
                break;
            case 0x39:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_9;
                break;
            case 0x43:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x4F://DEST
            case 0x50:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x52:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            default:
                break;
        }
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
        if(keycode == OpandoraKeyIndex.KEY_POWER) {
            keycode = OpandoraKeyIndex.KEY_MUTE;
        }
        if (keycode != 0x00 ) {
            PerformSWCKey(keycode);
        }
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
    }

    @Override
    public void handleSWCLongPress() {
        // TODO Auto-generated method stub
        mSWCKeyIntervalTime = System.currentTimeMillis();
        super.handleSWCLongPress();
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

    // 车门数据有变化才刷新
    int old_door_data;
    private void readDoorInfo(byte[] pData, int size) {
        if(Util.getData(pData[2],0) == 1){
            mDoorView.mRear = Util.getData(pData[2], 3);
            mDoorView.mFront = Util.getData(pData[2],2);
            mDoorView.mRearLeft = Util.getData(pData[2], 4);
            mDoorView.mRearRight = Util.getData(pData[2], 5);
            mDoorView.mFrontLeft = Util.getData(pData[2], 6);
            mDoorView.mFrontRight = Util.getData(pData[2], 7);

            int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                    + mDoorView.mFrontLeft + mDoorView.mFrontRight
                    + mDoorView.mRearLeft + mDoorView.mRearRight;
            if (nIsHasOneOpen == 0) {
                mDoorView.HideMsg();
            } else {
                if (old_door_data != Util.getData(pData[2], 2, 7)) {
                    mDoorView.RefreshWithoutTimeout();
                }
            }
            old_door_data = Util.getData(pData[2], 2, 7);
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
    public IAir getAirBean_rear() {
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

    @Override
    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        }
        return mAirView_rear;
    }

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2],7));
        air_obj.AC(Util.getData(pData[2],6));
        if(Util.getData(pData[2],5) == 0){
            air_obj.cycleMode(1);
        }else {
            air_obj.cycleMode(2);
        }
        air_obj.autoMode(Util.getData(pData[2],3));
        air_obj.dual(Util.getData(pData[2],2));
        air_obj.windMode(dealWindMode(Util.getData(pData[3],5,7)));

        boolean isF = Util.getData(pData[6],0) == 1;
        if(pData[4] == 0x00){
            air_obj.setLeftTemp("LO");
        }else if(pData[4] == (byte)0xff){
            air_obj.setLeftTemp("HI");
        }else {
            if( isF ){
                air_obj.setLeftTemp( 59 + (pData[4] & 0xff) + getStr(R.string.Fahrenheit));
            }else {
                if( (pData[4] & 0xff) >= 0x01 && (pData[4] & 0xff) <= 0x1D  ) {
                    air_obj.setLeftTemp(17.5f + (pData[4] & 0xff) * 0.5f + getStr(R.string.Centigrade));
                }else {
                    air_obj.setLeftTemp(16.0f + (pData[4] & 0xff - 0x30) * 0.5f + getStr(R.string.Centigrade));
                }
            }
        }
        air_obj.frontDisFog(Util.getData(pData[6],7));
        air_obj.rearDisFog(Util.getData(pData[6],6));
        if(pData[5] == 0x00){
            air_obj.setRightTemp("LO");
        }else if(pData[5] == (byte)0xff){
            air_obj.setRightTemp("HI");
        }else {
            if( isF ){
                air_obj.setRightTemp( 59 + (pData[5] & 0xff) + getStr(R.string.Fahrenheit));
            }else {
                if( (pData[5] & 0xff) >= 0x01 && (pData[5] & 0xff) <= 0x1D  ) {
                    air_obj.setRightTemp(17.5f + (pData[5] & 0xff) * 0.5f + getStr(R.string.Centigrade));
                }else {
                    air_obj.setLeftTemp(16.0f + (pData[5] & 0xff - 0x30) * 0.5f + getStr(R.string.Centigrade));
                }
            }
        }

        air_obj.windLevelMax(7);
        air_obj.windLevel( pData[8] & 0xff );

        if(Util.isPort()){
            if ((air_obj.getPowerFlag()== 1
                    ||air_obj.getWind_level()>=0)
                    &&CanApp.air_show) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }else{
            if ((air_obj.getPowerFlag()== 1
                    ||air_obj.getWind_level()>0)
                    &&CanApp.air_show) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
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

    private void readVersionInfo(byte[] pData, int size){
        String isoString = "";
        try {
            isoString = new String(pData, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        isoString = isoString.substring(2, size-1);
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0xC5;
        cmdByte[1] = (byte) 0x02;
        switch (v.getId()){
            case R.id.air_set_left_t_add:
                cmdByte[2] = 0x01;
                break;
            case R.id.air_set_left_t_dec:
                cmdByte[2] = 0x02;
                break;
            case R.id.air_set_right_t_add:
                cmdByte[2] = 0x03;
                break;
            case R.id.air_set_right_t_dec:
                cmdByte[2] = 0x04;
                break;
            case R.id.air_set_auto:
                cmdByte[2] = 0x05;
                break;
            case R.id.air_set_air_off_on:
                cmdByte[2] = 0x06;
                break;
            case R.id.air_set_fornt_heat:
                cmdByte[2] = 0x07;
                break;
            case R.id.air_set_back_heat:
                cmdByte[2] = 0x08;
                break;
            case R.id.air_set_fan_add:
                cmdByte[2] = 0x0A;
                break;
            case R.id.air_set_fan_dec:
                cmdByte[2] = 0x09;
                break;
            case R.id.air_set_ac:
                cmdByte[2] = 0x0B;
                break;
            case R.id.air_set_cycle_btn:
                cmdByte[2] = 0x0C;
                break;
            case R.id.air_set_wind_mode:
                cmdByte[2] = 0x0D;
                break;
            case R.id.air_set_dual:
                cmdByte[2] = 0x0E;
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            cmdByte[3] = 0x00;
        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
            cmdByte[3] = 0x01;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
        }
        return super.callBackOnTouch(v, event);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if( iSettingItem.getItemTitle().equals(getStr(R.string.reset_f))){
            iSettingItem.setItemIndex(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.select_cartype))){
            iSettingItem.setItemIndex(which);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    //CD fragment
    private CD_Data mCD_data;
    private void initCdData(){
        mCD_data=new CD_Data();
        mCD_data.setItem_status(new CD_Item());
        mCD_data.getItem_status().setVisible(true);

        mCD_data.setItem_tv_current_time(new CD_Item());
        mCD_data.getItem_tv_current_time().setVisible(true);

        mCD_data.setItem_other_msg(new CD_Item());
        mCD_data.getItem_other_msg().setVisible(true);

        mCD_data.setItem_tv_id3_index_msg(new CD_Item());
        mCD_data.getItem_tv_id3_index_msg().setVisible(true);

        mCD_data.setItem_btn_play(new CD_Item());
        mCD_data.getItem_btn_play().setVisible(true);
        mCD_data.getItem_btn_play().setText(getStr(R.string.play));

        //选择CD碟片
        mCD_data.setItem_btn_pause(new CD_Item());
        mCD_data.getItem_btn_pause().setVisible(false);
        mCD_data.getItem_btn_pause().setText(getStr(R.string.select_disk_to_load));

        //虚拟按键TITLE
        mCD_data.setItem_btn_pre(new CD_Item());
        mCD_data.getItem_btn_pre().setVisible(false);

        //上一曲
        mCD_data.setItem_btn_pre(new CD_Item());
        mCD_data.getItem_btn_pre().setVisible(true);
        mCD_data.getItem_btn_pre().setText("<");
        //下一曲
        mCD_data.setItem_btn_next(new CD_Item());
        mCD_data.getItem_btn_next().setVisible(true);
        mCD_data.getItem_btn_next().setText(">");

        //DISC RPT
        mCD_data.setItem_btn_repeat(new CD_Item());
        mCD_data.getItem_btn_repeat().setVisible(true);
        mCD_data.getItem_btn_repeat().setText(getStr(R.string.rpt_off));
        //random
        mCD_data.setItem_btn_random(new CD_Item());
        mCD_data.getItem_btn_random().setVisible(true);
        mCD_data.getItem_btn_random().setText(getStr(R.string.rdm_off));

        //快退
        mCD_data.setItem_btn_seek_up(new CD_Item());
        mCD_data.getItem_btn_seek_up().setVisible(true);

        //快进
        mCD_data.setItem_btn_seek_down(new CD_Item());
        mCD_data.getItem_btn_seek_down().setVisible(true);

        //disc in
        mCD_data.setItem_btn_temp_one(new CD_Item());
        mCD_data.getItem_btn_temp_one().setVisible(true);
        mCD_data.getItem_btn_temp_one().setText("DISC INC");
        //disc dec
        mCD_data.setItem_btn_temp_two(new CD_Item());
        mCD_data.getItem_btn_temp_two().setVisible(true);
        mCD_data.getItem_btn_temp_two().setText("DISC DEC");
    }

    private boolean fastForward = false;
    private boolean fastBackward = false;
    @Override
    public void callBackOnCDClick(View v) {
        super.callBackOnCDClick(v);

        switch (v.getId()) {
            case R.id.btn_play:
                if(playStatus == 1){
                    sendStringCmd("C8020100");
                }else if(playStatus == 2){
                    sendStringCmd("C8020000");
                }
                break;
            case R.id.btn_next:
                sendStringCmd("C8020200");
                break;
            case R.id.btn_pre:
                sendStringCmd("C8020300");
                break;
            case R.id.btn_seek_up:
                if(fastBackward){
                    fastBackward = false;
                    sendStringCmd("C8020400");
                    mCD_data.getItem_btn_seek_up().setBackground(R.drawable.radio_preset_n);
                }else{
                    fastBackward = true;
                    sendStringCmd("C8020401");
                    mCD_data.getItem_btn_seek_up().setBackground(R.drawable.radio_preset_p);
                }
                mCanbusData.setRefreshType(CanBaseData.CanCDType);
                NotifyUI(mCanbusData, 0);
                break;
            case R.id.btn_seek_down:
                if(fastForward){
                    fastForward = false;
                    sendStringCmd("C8020500");
                    mCD_data.getItem_btn_seek_down().setBackground(R.drawable.radio_preset_n);
                }else{
                    fastForward = true;
                    sendStringCmd("C8020501");
                    mCD_data.getItem_btn_seek_down().setBackground(R.drawable.radio_preset_p);
                }
                mCanbusData.setRefreshType(CanBaseData.CanCDType);
                NotifyUI(mCanbusData, 0);
                break;
            case R.id.btn_random:
                if( rdmStatus == 0 ){
                    sendStringCmd("C8020601");
                }else {
                    sendStringCmd("C8020600");
                }
                break;
            case R.id.btn_repeat:
                if(rptStatus == 0){
                    sendStringCmd("C8020701");
                }else if(rptStatus == 1){
                    sendStringCmd("C8020702");
                }else {
                    sendStringCmd("C8020700");
                }
                break;
            case R.id.btn_temp_one:
                sendStringCmd("C8020800");
                break;
            case R.id.btn_temp_two:
                sendStringCmd("C8020900");
                break;
        }
    }

    @Override
    public void ModeChangCallBack(int curMode, String packageName) {
        super.ModeChangCallBack(curMode, packageName);
        switch (curMode) {
            case AppMode.TUNER:
            case AppMode.MUSIC:
            case AppMode.VIDEO:
            case AppMode.AUX:
            case AppMode.NAVI:
            case AppMode.BTA2DP:
            case AppMode.BTHFP:
                sendStringCmd("C00100");
                break;
        }
    }

    //多媒体按键
    private VirtualButtonData mVBData;
    private void initVirtualButton(){
        mVBData = new VirtualButtonData();
        mVBData.buttonText = new ArrayList<>();
        mVBData.buttonText.add("STATUS");
        mVBData.buttonText.add("INFO");
        mVBData.buttonText.add("SETTING");
        mVBData.buttonText.add("LEFT BACK");
        mVBData.buttonText.add("RIGHT BACK");
        mVBData.buttonText.add("BRIGHT+");
        mVBData.buttonText.add("BRIGHT-");
        mVBData.buttonText.add(getStr(R.string.honda_BACKLIGHT_MODE));
        mVBData.buttonText.add(getStr(R.string.bnr_mazda_up));
        mVBData.buttonText.add(getStr(R.string.bnr_mazda_down));
        mVBData.buttonText.add(getStr(R.string.bnr_mazda_left));
        mVBData.buttonText.add(getStr(R.string.bnr_mazda_right));
        mVBData.hasButton = new ArrayList<>();
        for(int i=0; i<12; i++){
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
        byte[] data = new byte[3];
        data[0] = (byte) 0xC7;
        data[1] = 0x01;
        switch (v.getId()){
            case R.id.button1:
                data[2] = 0x01; //STATUS
                break;
            case R.id.button2: //INFO
                data[2] = 0x02;
                return;
            case R.id.button3: //SETTING
                data[2] = 0x03;
                return;
            case R.id.button4:
                data[2] = 0x04;
                break;
            case R.id.button5:
                data[2] = 0x05;
                break;
            case R.id.button6:
                data[2] = 0x06;
                break;
            case R.id.button7:
                data[2] = 0x07;
                break;
            case R.id.button8://旋钮
                data[2] = 0x08;
                return;
            case R.id.button9://旋钮
                data[2] = 0x09;
                return;
            case R.id.buttonA:
                data[2] = 0x0A;
                break;
            case R.id.buttonB:
                data[2] = 0x0B;
                break;
            case R.id.buttonC:
                data[2] = 0x0C;
                break;
            case R.id.buttonD:
                data[2] = 0x0D;
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            data[2] = 0x00;
            sendCmdToCan(data, data.length);
        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
            sendCmdToCan(data, data.length);
        }
    }

    private UIEQDataInfo mEqDataInfo = null;
    @Override
    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    private void initEQ(){
        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            //
            mEqDataInfo.m_bMaxBass = 10;
            mEqDataInfo.m_bMaxTre = 10;
            mEqDataInfo.m_bMaxMid = 10;
            mEqDataInfo.m_bMaxBalance = 15;

            mEqDataInfo.m_bMinTre = 0;
            mEqDataInfo.m_bMinBass = 0;
            mEqDataInfo.m_bMinBalance = 0;


            mEqDataInfo.m_bMaxCurrVol = 63;
            mEqDataInfo.m_bMedCurrVol = 32;

            mEqDataInfo.title_Mute = getStr(R.string.jeep_Speed_linkage_volume_control);
            mEqDataInfo.m_bHaveOnOffTemp = false;
            mEqDataInfo.m_bHaveSurroundSound = false;
            mEqDataInfo.m_bHaveReset=false;
            mEqDataInfo.m_bHaveBoom=false;//是否有重低音
            mEqDataInfo.m_bHaveMid = true;//没有中音
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.m_bHaveALC = false;
            mEqDataInfo.m_bHaveVol = true;
            mEqDataInfo.m_bHaveMute = false;
            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }
    }

    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[0x04];
            data[0] = (byte) 0xC9;
            data[1] = (byte) 0x02;
            switch (v.getId()) {
                case R.id.btn_vol_add:
                    data[2] = 0x00;
                    data[3] = 0x01;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_sub:
                    data[2] = 0x00;
                    data[3] = 0x00;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    data[2] = 0x01;
                    data[3] = 0x01;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    data[2] = 0x01;
                    data[3] = 0x00;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_add:
                    data[2] = 0x03;
                    data[3] = 0x01;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    data[2] = 0x03;
                    data[3] = 0x00;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_up:
                    data[2] = 0x04;
                    data[3] = 0x01;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_down:
                    data[2] = 0x04;
                    data[3] = 0x00;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_right:
                    data[2] = 0x05;
                    data[3] = 0x00;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_left:
                    data[2] = 0x05;
                    data[3] = 0x01;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_add:
                    data[2] = 0x06;
                    data[3] = 0x01;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_sub:
                    data[2] = 0x06;
                    data[3] = 0x00;
                    sendCmdToCan(data, data.length);
                    break;
                default:
                    break;
            }
        }
    }

    private void readEqInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mEqDataInfo.m_bSpeedOfLinkage = (byte)(pData[7] & 0x0F);
        mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);
        mEqDataInfo.m_bCurrVol = pData[2];
        mEqDataInfo.m_bBass = (byte) (pData[3] + 5);
        mEqDataInfo.m_bTre = (byte) (pData[4] + 5);
        mEqDataInfo.m_bBal = (byte) (pData[5] + 5);
        mEqDataInfo.m_bFad = (byte) (pData[6] + 5);

        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, 0);
    }

    private int getEQSting(byte index) {
        int Rid = R.string.space;
        switch (index) {
            case 0:
                Rid = R.string.zero;
                break;
            case 1:
                Rid = R.string.Peugeot_data_1;
                break;
            case 2:
                Rid = R.string.Peugeot_data_2;
                break;
            case 3:
                Rid = R.string.Peugeot_data_3;
                break;
            case 4:
                Rid = R.string.Peugeot_data_4;
                break;
            case 5:
                Rid = R.string.Peugeot_data_5;
                break;
            default:
                break;
        }
        return Rid;
    }
}
