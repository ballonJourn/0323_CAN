package com.hcn.autocan.luzheng.infiniti;

import static android.carsource.McuConstant.K_MUTE;
import static android.carsource.McuConstant.K_POWER;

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
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaTPMSFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * @Author: yuhaifeng
 * @Describe:路征英菲尼迪FX35串口通讯协议V1.05
 * @Time: 2023/02/06
 */
public class Decoder_Luzheng_Infiniti_FX35 extends CanDataBaseDecorder {

    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;

    private FrontRadarWindow mFrontRadarView = null;
    private LinearLayout layout_360_ctrl = null;
    private ImageButton imgv = null;

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    int[][] menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            { R.drawable.can_tpms, R.string.TPMS },
    };

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_fornt_heat,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_wind_up,
            R.id.air_set_wind_down,
            R.id.air_set_wind_palle,
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_fornt_heat,
            R.id.air_set_wind_mode,
            R.id.air_set_back_heat,
            R.id.air_set_dual,
    };

    float step = 0.5f;

    int old_door_data;
    private String TAG = MyContants.TAG + "Luzheng Ford-->";
    private CanBaseData mCanbusData;
    private IAir air_obj;
    private byte[] carinfoArr = null;
    private byte[] airArr = null;
    private int flag_rear = 0;

    private int press_type = -1;
    private int release_type = -1;

    public Decoder_Luzheng_Infiniti_FX35(Context mContext) {
        super(mContext);

        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        mCanbusData = getCanbusData();

        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);

        initSetting();
        initTpmsView(mContext);
    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ISettingItem item_C600 = new SettingItem();
    String[][] str_00 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"C603000000", "C603000100"}};

    ISettingItem item_C601 = new SettingItem();
    String[][] str_01 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"C603010000", "C603010100"}};

    ISettingItem item_C602 = new SettingItem();
    String[][] str_02 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"C603020000", "C603020100"}};

    ISettingItem item_C603 = new SettingItem();
    String[][] str_03 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"C603030000", "C603030100"}};

    ISettingItem item_C604 = new SettingItem();
    String[][] str_04= {
            {"OFF", "Unlock", "Lock", "Lock and Unlock"},
            {"C603040000", "C603040100","C603040200","C603040300"}
    };
    ISettingItem item_C605 = new SettingItem();
    String[][] str_05= {
            {getStr(R.string.hw_gm_close), getStr(R.string.HDF1_1) + getStr(R.string.bnr_jp_min), getStr(R.string.HDF1_5) + getStr(R.string.bnr_jp_min)},
            {"C603050000", "C603050100","C603050200"}
    };

    ISettingItem item_C606 = new SettingItem();
    String[][] str_06= {
            {getStr(R.string.hw_one_level), getStr(R.string.hw_two_level), getStr(R.string.hw_three_level),
                    getStr(R.string.hw_four_level)},
            {"C603060000", "C603060100","C603060200","C603060300"}
    };

    ISettingItem item_C607 = new SettingItem();
    String[][] str_07= {
            {getStr(R.string.hw_gm_close), "30 s", "45 s", "60 s","90 s","120 s","150 s","180 s"},
            {"C603070000", "C603070100","C603070200","C603070300","C603070400","C603070500","C603070600"}
    };

    ISettingItem item_C608 = new SettingItem();
    String[][] str_C608 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"C603080000", "C603080100"}};

    ISettingItem item_C609 = new SettingItem();
    String[][] str_C609 = {
            { getStr(R.string.close),getStr(R.string.beep), getStr(R.string.Chery_Trumpet)},
            {"C603090000", "C603090100", "C603090200"}};

    ISettingItem item_C60A = new SettingItem();
    String[][] str_C60A = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"C6030A0000", "C6030A0100"}};

    ISettingItem item_C6FF = new SettingItem();
    String[][] str_C6FF = {
            {getStr(R.string.bnr_jp_yes),},
            {"C603FF0000"}};

    private void initSetting(){

        settingList.clear();

        item_C600.setItemTitle(getStr(R.string.AdjustDriverSeatWhenExitVehicle));
        item_C600.setItemDialogStr(str_00);

        item_C601.setItemTitle(getStr(R.string.steering_stem));
        item_C601.setItemDialogStr(str_01);

        item_C602.setItemTitle(getStr(R.string.E_Open_Door_Auto));
        item_C602.setItemDialogStr(str_02);

        item_C603.setItemTitle(getStr(R.string.KeylessRemoteResponseHorn));
        item_C603.setItemDialogStr(str_03);

        item_C604.setItemTitle(getStr(R.string.KeylessRemoteResponseLights));
        item_C604.setItemDialogStr(str_04);

        item_C605.setItemTitle(getStr(R.string.E_AutoRelock));
        item_C605.setItemDialogStr(str_05);

        item_C606.setItemTitle(getStr(R.string.bnr_jp_front_light_sensor));
        item_C606.setItemDialogStr(str_06);

        item_C607.setItemTitle(getStr(R.string.str_headLamps_auto_off));
        item_C607.setItemDialogStr(str_07);

        item_C608.setItemTitle(getStr(R.string.str_wiper_rain_sensor));
        item_C608.setItemDialogStr(str_C608);

        item_C609.setItemTitle(getStr(R.string.str_intelligent_key_response_sound));
        item_C609.setItemDialogStr(str_C609);

        item_C60A.setItemTitle(getStr(R.string.IntelligentKeyUnlockResponseBeepSound));
        item_C60A.setItemDialogStr(str_C60A);

        item_C6FF.setItemTitle(getStr(R.string.reset_all));
        item_C6FF.setItemDialogStr(str_C6FF);

        settingList = addToSettingItem(settingList, item_C600);
        settingList = addToSettingItem(settingList, item_C601);
        settingList = addToSettingItem(settingList, item_C602);
        settingList = addToSettingItem(settingList, item_C603);
        settingList = addToSettingItem(settingList, item_C604);
        settingList = addToSettingItem(settingList, item_C605);
        settingList = addToSettingItem(settingList, item_C606);
        settingList = addToSettingItem(settingList, item_C607);
        settingList = addToSettingItem(settingList, item_C608);
        settingList = addToSettingItem(settingList, item_C609);
        settingList = addToSettingItem(settingList, item_C60A);
        settingList = addToSettingItem(settingList, item_C6FF);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    //全景界面触摸显示延时
    private static final int DIALOG_SHOW = 1;
    private static final int DISMISS_ICON = 2;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DIALOG_SHOW:
                break;
            case DISMISS_ICON:
                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;
                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                break;
        }
    }

    private boolean is3D = false;
    private boolean backViewFlag = false;
    class LZX7OnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub
            switch (v.getId()) {
                case R.id.camera_change:
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("C6021902");
                    break;
                case R.id.crtl_360_rear:  //侧边模式
                    sendStringCmd("C6021903");
                    break;
                case R.id.crtl_360_left: //俯视模式
                    sendStringCmd("C6021904");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("C6021905");
                    break;
                case R.id.crtl_360_left_right: //3D 开关
                    if( is3D ) {
                        is3D = false;
                        sendStringCmd("C6021907");
                    }else {
                        is3D = true;
                        sendStringCmd("C6021906");
                    }
                    break;
                case R.id.crtl_360_vision_set:
                    if( backViewFlag ) {
                        backViewFlag = false;
                        sendStringCmd("C602190B");
                    }else {
                        backViewFlag = true;
                        sendStringCmd("C602190A");
                    }
                    break;
                default:
                    break;
            }
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new CanBaseData() {
            };
        }
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        return menu;
    }

    @Override
    public void RequestData() {
        sendStringCmd("810101");
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]) {
            case 0x20:
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadSWCInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                break;
            case 0x27:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
            case (byte)0x29:
                readAngleInfo(pData, size);
                break;
            case (byte) 0x30:
                ReadVersionInfo(pData, size);
                break;
            case (byte) 0x35:
                readCarInfo(pData,size);
                break;
            case (byte) 0x36:
                readTpms(pData,size);
                break;
            case (byte) 0x38:
                readSetting(pData,size);
                break;
            case 0x04:
            case 0x05:
                ReadRadarInfo(pData, size);
                break;
        }
        return false;
    }

    private void readSetting(byte[] pData,int size){
        item_C600.setItemIndex(pData[2] & 0xff);
        item_C601.setItemIndex(pData[3] & 0xff);
        item_C602.setItemIndex(pData[4] & 0xff);
        item_C603.setItemIndex(pData[5] & 0xff);
        item_C604.setItemIndex(pData[6] & 0xff);
        item_C605.setItemIndex(pData[7] & 0xff);
        item_C606.setItemIndex(pData[8] & 0xff);
        item_C607.setItemIndex(pData[9] & 0xff);
        item_C608.setItemIndex(pData[10] & 0xff);
        item_C609.setItemIndex(pData[11] & 0xff);
        item_C60A.setItemIndex(pData[12] & 0xff);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData,0);
    }

    ArrayList<ICarInfoItem> myCarInfoList =null;
    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }
    ICarInfoItem itemLiquidTemp = new CarInfoItem();
    ICarInfoItem itemTotalMiles = new CarInfoItem();
    ICarInfoItem itemEngineSpeed = new CarInfoItem();

    private void readCarInfo(byte[] pData, int size){

        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }
        boolean isF = Util.getData(pData[12],7) == 1;
        itemLiquidTemp.setTitle(getStr(R.string.hw_haval_liquid_temp));
        if( isF ){
            int value = (int)(( -40 + (pData[2] & 0x7f)) * 1.8f + 32);
            itemLiquidTemp.setValue( value + getStr(R.string.Fahrenheit));
        }else {
            itemLiquidTemp.setValue(  (-40 + (pData[2] & 0x7f)) + getStr(R.string.Centigrade));
        }
        if(!myCarInfoList.contains(itemLiquidTemp)){
            myCarInfoList.add(itemLiquidTemp);
        }

        itemTotalMiles.setTitle(getStr(R.string.hw_jac_sum_mile));
        itemTotalMiles.setValue(Util.get2byteToInt(pData[4], pData[5]) + getStr(R.string.km));
        if(!myCarInfoList.contains(itemTotalMiles)){
            myCarInfoList.add(itemTotalMiles);
        }

        itemEngineSpeed.setTitle(getStr(R.string.ODB_Enginespeed));
        itemEngineSpeed.setValue(Util.get2byteToInt(pData[6], pData[7]) + getStr(R.string.str_rpm));
        if(!myCarInfoList.contains(itemEngineSpeed)){
            myCarInfoList.add(itemEngineSpeed);
        }

        if(isF){
            mCanbusData.outdoortemp = (int)((-40 + (pData[8] & 0x7f)) * 1.8f) + getStr(R.string.Fahrenheit);
        }else {
            mCanbusData.outdoortemp = -40 + (pData[8] & 0x7f) + getStr(R.string.Centigrade);
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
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
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        byte[] title_arr = new byte[8];
        title_arr[0] = (byte) 0xc3;
        title_arr[1] = 0x06;
        title_arr[2] = 0x10;
        title_arr[3] = 0x00;
        title_arr[4] = (byte)mCurrentIndex;
        title_arr[5] = 0;

        sendCmdToCan(title_arr, title_arr.length);
        title_arr = null;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    private void ReadSWCInfo(byte[] pData, int size) {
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

    /**
     * 胎压和里程油耗
     * @param pData
     */
    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();

    @Override
    public ArrayList<ITpms> getTpms(){
        return tpmsList;
    }

    private void initTpmsView(Context mContext){
        front_left_tpms=new TPMS(mContext);
        front_right_tpms=new TPMS(mContext);
        rear_left_tpms=new TPMS(mContext);
        rear_right_tpms=new TPMS(mContext);
        bk_tpms=new TPMS(mContext);

        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        bk_tpms.setTpmsIndex(MyContants.TYRE_BK);

        tpmsList.add(front_left_tpms);
        tpmsList.add(front_right_tpms);
        tpmsList.add(rear_left_tpms);
        tpmsList.add(rear_right_tpms);
        tpmsList.add(bk_tpms);
    }

    private void readTpms(byte[] pData, int size){
        tpmsList.clear();
        front_left_tpms.setPressureStr( 1.72f * (pData[2]&0xFF)  + " kPa");
        tpmsList.add(front_left_tpms);
        front_right_tpms.setPressureStr( 1.72f * (pData[3]&0xFF) + " kPa");
        tpmsList.add(front_right_tpms);
        rear_left_tpms.setPressureStr( 1.72f * (pData[4]&0xFF) + " kPa");
        tpmsList.add(rear_left_tpms);
        rear_right_tpms.setPressureStr( 1.72f * (pData[5]&0xFF) + " kPa");
        tpmsList.add(rear_right_tpms);
        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);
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
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
        if(canActivity == null){
            return;
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        }else if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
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

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7, 7));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(1);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(2);
        }
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.dual(Util.getData(pData[2],2));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(pData[8] & 0xff);

        air_obj.frontDisFog(Util.getData(pData[6], 7));
        air_obj.rearDisFog(Util.getData(pData[6], 6));

        boolean isF = Util.getData(pData[6],0) == 1;

        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LO");
        } else if ((pData[4] & 0xFF) == 0x1F) {
            air_obj.setLeftTemp("HI");
        }else if( (pData[4] & 0xff) >= 0x01 && (pData[4] & 0xff) <= 0x1f ){
            if( isF ){
                air_obj.setLeftTemp( (pData[4] & 0xff) + 59 + getStr(R.string.Fahrenheit) );
            }else {
                float temp = (pData[4] & 0xff) * 0.5f + 17.5f;
                air_obj.setLeftTemp(temp + getStr(R.string.Centigrade));
            }
        }

        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LO");
        } else if ((pData[5] & 0xFF) == 0x1F) {
            air_obj.setRightTemp("HI");
        }else if( (pData[5] & 0xff) >= 0x01 && (pData[5] & 0xff) <= 0x1f ){
            if( isF ){
                air_obj.setRightTemp( (pData[5] & 0xff) + 59 + getStr(R.string.Fahrenheit) );
            }else {
                float temp = (pData[5] & 0xff) * 0.5f + 17.5f;
                air_obj.setRightTemp(temp + getStr(R.string.Centigrade));
            }
        }

        if(Util.isPort()){
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
                    && CanApp.air_show ) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }else{
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                    && CanApp.air_show ) {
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

    private void ReadRadarInfo(byte[] pData, int size) {

        if (pData[0] == 0x04) {
            //后雷达
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2],4);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],4);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4],4);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5],4);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2],4);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3],4);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4],4);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5],4);
        }
        //前雷达
        if (pData[0] == 0x05) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2],4);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3],4);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4],4);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5],4);
            mRadarVedioView.mFrontLeftWide = getRadarLevel(pData[7],4);
            mRadarVedioView.mFrontRightWide = getRadarLevel(pData[6],4);

            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2],4);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3],4);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4],4);
            mFrontRadarView.mFrontRight = getRadarLevel(pData[5],4);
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


    private void ReadDoorInfo(byte[] pData, int size) {
        mDoorView.mFront = Util.getData(pData[2], 2, 2);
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
            if (old_door_data != Util.getData(pData[2], 2, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[2], 2, 7);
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
    private void readAngleInfo(byte[] pData, int size){
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(pData[3], pData[2]);
        if(Util.getData(pData[3], 7) == 1){
            direction = 1;
            eps = (65536 - eps)/144;
        }else{
            direction = -1;
            eps = eps/144;
        }
        if(eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0xC5;
        cmdByte[1] = (byte) 0x02;
        switch (v.getId()) {
            case R.id.air_set_left_t_add:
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
            case R.id.air_set_right_t_add:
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
            case R.id.air_set_auto:
                cmdByte[2] = 0x05;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_air_off_on:
                cmdByte[2] = 0x06;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fornt_heat:
                cmdByte[2] = 0x07;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_back_heat:
                cmdByte[2] = 0x08;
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
            case R.id.air_set_fan_dec:
                cmdByte[2] = 0x09;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_cycle_btn:
                cmdByte[2] = 0x0C;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_dual:
                cmdByte[2] = 0x0E;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_mode:
                cmdByte[2] = 0x0D;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_ac:
                cmdByte[2] = 0x0B;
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
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        sendTimeInfo();
    }

    Time time = null;
    int old_minute = -1;
    private void sendTimeInfo() {
        time = new Time();
        time.setToNow();

        if(old_minute==time.minute) {
            time=null;
            return;
        }

        byte[] srcCmd = new byte[8];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = (byte) 0xC6;
        srcCmd[1] = (byte) 0x06;
        srcCmd[2] = (byte) 0x01;
        srcCmd[3] = (byte) (time.year - 2000);
        srcCmd[4] = (byte) (time.month + 1);
        srcCmd[5] = (byte) time.monthDay;
        srcCmd[6] = (byte) time.hour;
        srcCmd[7] = (byte) time.minute;

        old_minute=time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    @Override
    public void ModeChangCallBack(int arg0, String arg1) {
    }

    @Override
    public boolean RadioInfo() {
        byte[] data = new byte[6];
        data[0] = (byte) 0xC2;
        data[1] = 0x04;

        if(RadioInfoData.RadioInfo_band == 0
        || RadioInfoData.RadioInfo_band == 1
        || RadioInfoData.RadioInfo_band == 2){//FM
            data[2] = 0x00;
        }else if(RadioInfoData.RadioInfo_band == 3
        || RadioInfoData.RadioInfo_band == 4){//AM
            data[2] = 0x10;
        }

        data[3] = (byte) RadioInfoData.RadioInfo_Freq;
        data[4] = (byte) (RadioInfoData.RadioInfo_Freq>>8);
        data[5] = (byte) RadioInfoData.RadioInfo_FreqNum;
        sendCmdToCan(data, data.length);
        return false;
    }


}
