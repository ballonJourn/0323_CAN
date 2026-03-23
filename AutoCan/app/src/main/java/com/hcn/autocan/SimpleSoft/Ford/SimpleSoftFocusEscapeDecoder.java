package com.hcn.autocan.SimpleSoft.Ford;

import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_DOWN;
import static android.carsource.McuConstant.K_ENTER;
import static android.carsource.McuConstant.K_LEFT;
import static android.carsource.McuConstant.K_RIGHT;
import static android.carsource.McuConstant.K_UP;

import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.SimpleSoft.Focus12.CanbusData_Focus;
import com.hcn.autocan.SimpleSoft.Focus12.FocusActiveParkFragment;
import com.hcn.autocan.SimpleSoft.Focus12.FocusWaringView;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.sync.SyncData;
import com.hcn.autocan.ui.sync.SyncFragment;
import com.hcn.autocan.ui.sync.SyncItem;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.util.Utility;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

/**
 * Created by xieyuguang
 * Date: 2020/3/19
 * Description:
 * 协议：欣朴软件_福特福克斯、翼搏、翼虎、嘉年华串口通讯协议（美版&中国版 SYNC）V1.52.002
 */
public class SimpleSoftFocusEscapeDecoder extends CanDataBaseDecorder {

    CanbusData_Focus mCanBaseData;

    //空调
    protected CanAirWindowDisp mAirView;
    private IAir air_obj;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_max_front,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_my_temp,
            R.id.air_set_air_lock_rear,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_steer,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_max_front,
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
            R.id.air_set_auto_rear,
            R.id.air_set_dual_rear
    };

    int[][] Menu = {
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_air, R.string.main_carAir },
            { R.drawable.can_park_n, R.string.FordActivePark },
            {R.drawable.can_car_pc, R.string.main_sync}
    };

    SharedPreferencesUtil mSharedPreferencesUtil = null;

    public SimpleSoftFocusEscapeDecoder(Context mContext) {
        super(mContext);
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        //
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        mRadarVedioView.SetRadarDisplay(0, true);
        //
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        //
        mCanBaseData = (CanbusData_Focus)getCanbusData();
        //
        mWarningView = new FocusWaringView(mContext, R.layout.ford_warn, mCanBaseData);

        initSetting();
    }

    @Override
    public void RequestData() {
        if(mSharedPreferencesUtil != null){
            mLED_key = (Integer) mSharedPreferencesUtil.get("xp_ford_direct_key", 0);
            mLED_sound = (Integer) mSharedPreferencesUtil.get("xp_ford_sound_key", 0);
            mLED_disc = (Integer) mSharedPreferencesUtil.get("xp_ford_disc_key", 0);

            byte[] data = new byte[4];
            data[0] = (byte) 0xC6;
            data[1] = 0x02;
            data[2] = (byte) 0xA2;
            data[3] = (byte) (mLED_disc + 2*mLED_sound + 4*mLED_key);
            sendCmdToCan(data, data.length);
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanBaseData == null){
            mCanBaseData = new CanbusData_Focus();
        }
        return mCanBaseData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if(canActivity == null){
            return ;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
        if (imageID == R.drawable.can_park_n) {
            canActivity.switchFragment(FocusActiveParkFragment.class.getName());
        }
        if (imageID == R.drawable.can_car_pc) {
            canActivity.switchFragment(SyncFragment.class.getName());
        }
    }

    private byte [] airArr=null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[0]&0xFF){
            case 0x14://背光
                break;
            case 0x16://车速
                break;
            case 0x20:
                if(pData[2] == (byte)0xF0){
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_VOL_ADD);
                }else if(pData[2] == (byte)0xF1){
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_VOL_DEC);
                }else if(pData[2] == (byte)0xF2){
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SMART_CCW);
                }else if(pData[2] == (byte)0xF3){
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SMART_CW);
                }else{
                    if(pData[3] == 0x01){
                        handleSWCPress(pData[2]&0xFF);
                    }else if(pData[3] == 0x00){
                        handleSWCRelease(mCurrentSWCKeyCode);
                    }
                }
                break;
            case 0x21:
                if(!Util.checkDiff(pData,airArr,pData[1],2)) {
                    return false;
                }

                readAirInfo(pData);
                airArr=pData;
                break;
            case 0x2A://报警信息
                ReadWarningInfo(pData, size);//搬运FOCUS_XP01做法
                break;
            case 0x22:
                readRearRadar(pData);
                break;
            case 0x23:
                readFrontRadar(pData);
                break;
            case 0x24://车门，设置信息
                readBasicInfo(pData);
                break;
            case 0x25:
                readRadarAvailable(pData);
                break;
            case 0x30:
                readVersionInfo(pData, size);
                break;
            case 0x27://语言设定信息
                readLanguage(pData);
                break;
            case 0x28://自动泊车控制命令
                ReadActiveParkInfo(pData, size);//搬运FOCUS_XP01做法
                break;
            case 0x35:
                readAngleInfo(pData);
                break;
            case 0x70://美版
            case 0x71://美版
            case 0x72://美版
            case 0x78:
            case 0x79:
            case 0x40:
            case 0x50:
            case 0x51:
            case 0x52:
            case 0x53:
            case 0x56:
                //SYNC
                readSyncInfo(pData);
                break;
        }
        return false;
    }


    @Override
    public void onTouchSyncEvent(View v, MotionEvent event) {
        super.onTouchSyncEvent(v, event);
        byte[] data = new byte[5];
        data[0] = (byte) 0xC6;
        data[1] = 0x03;
        data[2] = (byte) 0xA1;
        switch (v.getId()) {
            case R.id.sync_btm_voice:
                data[3] = 0x01;
                break;
            case R.id.sync_btm_phone:
                data[3] = 0x03;
                break;
            case R.id.sync_btm_aux:
                data[3] = 0x1B;
                break;
            case R.id.sync_btm_menu:
                data[3] = 0x02;
                break;
            case R.id.sync_btm_prev:
                data[3] = 0x08;
                break;
            case R.id.sync_btm_next:
                data[3] = 0x09;
                break;
            case R.id.sync_btn1:
                data[3] = 0x1C;
                break;
            case R.id.sync_btn2:
                data[3] = 0x1D;
                break;
            case R.id.sync_btn3:
                data[3] = 0x1E;
                break;
            case R.id.sync_btn4:
                data[3] = 0x1F;
                break;
            //
            case R.id.btn_info:
                data[3] = 0x06;
                break;
            case R.id.btn_shuff:
                data[3] = 0x07;
                break;
            case R.id.btn_media:
                data[3] = (byte) 0x81;
                break;
            case R.id.sync_control_up:
                data[3] = 0x0A;
                break;
            case R.id.sync_control_left:
                data[3] = 0x19;
                break;
            case R.id.sync_control_ok:
                data[3] = 0x0C;
                break;
            case R.id.sync_control_down:
                data[3] = 0x0B;
                break;
            case R.id.sync_control_right:
                data[3] = 0x1A;
                break;
            //
            case R.id.sync_num1:
                data[3] = 0x0E;
                break;
            case R.id.sync_num2:
                data[3] = 0x0F;
                break;
            case R.id.sync_num3:
                data[3] = 0x10;
                break;
            case R.id.sync_num4:
                data[3] = 0x11;
                break;
            case R.id.sync_num5:
                data[3] = 0x12;
                break;
            case R.id.sync_num6:
                data[3] = 0x13;
                break;
            case R.id.sync_num7:
                data[3] = 0x14;
                break;
            case R.id.sync_num8:
                data[3] = 0x15;
                break;
            case R.id.sync_num9:
                data[3] = 0x16;
                break;
            case R.id.sync_pound:
                data[3] = 0x18;
                break;
            case R.id.sync_num0:
                data[3] = 0x0D;
                break;
            case R.id.sync_star:
                data[3] = 0x17;
                break;
            case R.id.sync_call:
                data[3] = 0x05;
                break;
            case R.id.sync_hang:
                data[3] = 0x04;
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            sendCmdToCan(data, data.length);
        }
    }

    //SYNC
    private SyncData mSyncData = new SyncData();

    @Override
    public SyncData getSyncData() {
        return mSyncData;
    }

    private void readSyncInfo(byte[] pData) {
        if (pData[0] == 0x40) {//版本信息
            switch (pData[2]) {
                case 0:
                    mSyncData.setSyncScreen("SYNC_VERSION_NONE");
                    break;
                case 1:
                    mSyncData.setSyncScreen("SYNC_VERSION_V1");
                    break;
                case 2:
                    mSyncData.setSyncScreen("SYNC_VERSION_V2");
                    break;
                case 3:
                    mSyncData.setSyncScreen("SYNC_VERSION_V3");
                    break;
            }
        }
        if (pData[0] == 0x50) {//菜单:图标与当前选中//对话框:类型与选中项
            mSyncData.setSyncItemArray(null);//清空列表
            if (pData[2] != 0) {//菜单
                switch (pData[2]) {//菜单类型
                    case 0x02:
                        mSyncData.setSyncScreen(getStr(R.string.browser_phone_histroy));
                        break;
                    case 0x03:
                        mSyncData.setSyncScreen(getStr(R.string.media_cur_source));
                        break;
                    case 0x04:
                        mSyncData.setSyncScreen(getStr(R.string.general_setting_menu));
                        break;
                    case 0x05:
                        mSyncData.setSyncScreen(getStr(R.string.phonebook));
                        break;
                    case 0x06:
                        mSyncData.setSyncScreen(getStr(R.string.speeddial));
                        break;
                    case 0x07:
                        mSyncData.setSyncScreen(getStr(R.string.GMOnstarCall));
                        break;
                    default:
                        mSyncData.setSyncScreen("--");
                        break;
                }
                switch (pData[7]) {//当前菜单大图标
                    case 0x02:
                        mSyncData.setSyncScreenIcon(R.drawable.sync_icon_41);
                        break;
                    case 0x0A:
                        mSyncData.setSyncScreenIcon(R.drawable.sync_icon_11);
                        break;
                    case 0x08:
                        mSyncData.setSyncScreenIcon(R.drawable.sync_icon_90);
                        break;
                    case 0x05:
                        mSyncData.setSyncScreenIcon(R.drawable.sync_icon_6);
                        break;
                    case 0x0C:
                        mSyncData.setSyncScreenIcon(R.drawable.sync_icon_33);
                        break;
                    default:
                        mSyncData.setSyncScreenIcon(0);
                        break;
                }
            } else if (pData[5] != 0) {//对话框
                mSyncData.setSyncScreen(getStr(R.string.dialog));
                mSyncData.setSyncScreenIcon(R.drawable.sync_icon_130);
            } else {//无效
                mSyncData.setSyncScreen("--");
                mSyncData.setSyncScreenIcon(0);
            }
        }
        if (pData[0] == 0x51) {//行:左icon/文本内容/右icon
            if (mSyncData.getSyncItemArray() == null) {
                mSyncData.setSyncItemArray(new ArrayList<>());
            }
            ArrayList<SyncItem> list = mSyncData.getSyncItemArray();
            if (pData[2] >= 1 && pData[2] <= 5) {//普通菜单文本行
                int positon = pData[2] - 1;
                SyncItem item = new SyncItem();
                if (Util.getData(pData[3], 0, 3) == 0
                        || Util.getData(pData[3], 0, 3) == 1) {
                    //高亮文本
                    item.setSelected(true);
                }
                item.setIconFrontRid(getSyncIcon(pData[4]));
                item.setIconRearRid(getSyncIcon(pData[5]));
                item.setItemText(getSyncText(pData));
                if (list.size() == positon) {//新增下一行
                    list.add(item);
                } else if (list.size() > positon) {//已满方可替换某一行
                    list.remove(positon);
                    list.add(positon, item);
                }
            }
            if (pData[2] >= 6 && pData[2] <= 10) {//对话框文本行
                int positon = pData[2] - 6;
                SyncItem item = new SyncItem();
                if (Util.getData(pData[3], 0, 3) == 0
                        || Util.getData(pData[3], 0, 3) == 1) {
                    //高亮文本
                    item.setSelected(true);
                }
                item.setIconFrontRid(getSyncIcon(pData[4]));
                item.setIconRearRid(getSyncIcon(pData[5]));
                item.setItemText(getSyncText(pData));
                if (list.size() == positon) {
                    list.add(item);
                } else if (list.size() > positon) {
                    list.remove(positon);
                    list.add(positon, item);
                }
            }
            if (pData[2] >= 11 && pData[2] <= 18) {//4个按钮
                switch (pData[2]) {
                    case 11:
                    case 15:
                        mSyncData.setSyncBtnText1(getSyncText(pData));
                        break;
                    case 12:
                    case 16:
                        mSyncData.setSyncBtnText2(getSyncText(pData));
                        break;
                    case 13:
                    case 17:
                        mSyncData.setSyncBtnText3(getSyncText(pData));
                        break;
                    case 14:
                    case 18:
                        mSyncData.setSyncBtnText4(getSyncText(pData));
                        break;
                }
            }
            mSyncData.setSyncItemArray(list);
        }
        if (pData[0] == 0x52) {//曲目播放时间
            mSyncData.setSyncItemArray(null);//清空列表
            mSyncData.setSyncScreenIcon(R.drawable.sync_icon_33);
            mSyncData.setSyncScreen(getStr(R.string.disk_current_time));
            ArrayList<SyncItem> list = new ArrayList<>();
            SyncItem item = new SyncItem();
            int hour = pData[2];
            int min = pData[3];
            int sec = pData[4];
            item.setItemText(hour + ":" + min + ":" + sec);
            list.add(item);
            mSyncData.setSyncItemArray(list);
        }
        if (pData[0] == 0x53) {//通话时间
            mSyncData.setSyncItemArray(null);//清空列表
            mSyncData.setSyncScreenIcon(R.drawable.sync_icon_41);
            mSyncData.setSyncScreen(getStr(R.string.hw_gm_phone_time));
            ArrayList<SyncItem> list = new ArrayList<>();
            SyncItem item = new SyncItem();
            int hour = pData[2];
            int min = pData[3];
            int sec = pData[4];
            item.setItemText(hour + ":" + min + ":" + sec);
            list.add(item);
            mSyncData.setSyncItemArray(list);
        }
        if (pData[0] == 0x56) {//Sync指令 细节
            //调频 按FM
            if (pData[2] == 0x20) {
                if ((pData[3] & 0xff) <= 0x01) {
                    int value = Util.get2byteToInt(pData[5], pData[4]) / 10;
                    Utility.runRadioApp("com.hcn.autoradio",
                            "com.hcn.autoradio.RadioMain",
                            "com.hcn.autoradio.toitem",
                            value);
                }

            }
            //0x02 打开预设电台
            //0x11-0x12 CD控制
            return;
        }
        if (pData[0] == 0x78) {//SYNC状态
            //手机电池,信号
            return;
        }
        if (pData[0] == 0x79) {//AUDIO切换请求
            return;
        }
        mCanBaseData.setRefreshType(CanBaseData.CanSetUIType2);
        NotifyUI(mCanBaseData, 0);
    }


    private String getSyncText(byte[] pData) {
        String text = "";
        try {
            int length = pData.length - 6;
            byte[] temp = new byte[length];
            System.arraycopy(pData, 6, temp, 0, length);
            text = new String(temp, "UTF-16BE");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return text;
    }


    private int getSyncIcon(byte data) {
        int rId = 0;
        switch (data) {
            case 0x01:
                rId = R.drawable.sync_icon_40;
                break;
            case 0x02:
                rId = R.drawable.sync_icon_39;
                break;
            case 0x03:
                rId = R.drawable.sync_icon_145;
                break;
            case 0x04:
                rId = R.drawable.sync_icon_147;
                break;
            case 0x05:
                rId = R.drawable.sync_icon_214;
                break;
            case 0x06:
                rId = R.drawable.sync_icon_213;
                break;
            case 0x07:
                rId = R.drawable.sync_icon_17;
                break;
            case 0x08:
                rId = R.drawable.sync_icon_118;
                break;
            case 0x09:
                rId = R.drawable.sync_icon_93;
                break;
            case 0x0A:
                rId = R.drawable.sync_icon_76;
                break;
            case 0x0B:
                rId = R.drawable.sync_icon_36;
                break;
            case 0x0C:
                rId = R.drawable.sync_icon_33;
                break;
            case 0x0D:
                rId = R.drawable.sync_icon_78;
                break;
            case 0x0E:
                rId = R.drawable.sync_icon_79;
                break;
            case 0x0F:
                rId = R.drawable.sync_icon_71;
                break;
            case 0x10:
                rId = R.drawable.sync_icon_81;
                break;
            case 0x11:
                rId = R.drawable.sync_icon_83;
                break;
            case 0x12:
                rId = R.drawable.sync_icon_84;
                break;
            case 0x13:
                rId = R.drawable.sync_icon_23;
                break;
            case 0x14:
                rId = R.drawable.sync_icon_144;
                break;
            case 0x15:
                rId = R.drawable.sync_icon_21;
                break;
            case 0x16:
                rId = R.drawable.sync_icon_90;
                break;
            case 0x17:
                rId = R.drawable.sync_icon_92;
                break;
            case 0x18:
                rId = R.drawable.sync_icon_41;
                break;
            case 0x19:
                rId = R.drawable.sync_icon_121;
                break;
            case 0x1A:
                rId = R.drawable.sync_icon_70;
                break;
            case 0x1B:
                rId = R.drawable.sync_icon_129;
                break;
            case 0x1C:
                rId = R.drawable.sync_icon_119;
                break;
            case 0x1D:
                rId = R.drawable.sync_icon_9;
                break;
            case 0x1E:
                rId = R.drawable.sync_icon_205;
                break;
            case 0x1F:
                rId = R.drawable.sync_icon_31;
                break;
            case 0x20:
                rId = R.drawable.sync_icon_11;
                break;
            case 0x21:
                rId = R.drawable.sync_icon_28;
                break;
            case 0x22:
                rId = R.drawable.sync_icon_73;
                break;
            case 0x23:
                rId = R.drawable.sync_icon_229;
                break;
            case 0x24:
                rId = R.drawable.sync_icon_38;
                break;
            case 0x25:
                rId = R.drawable.sync_icon_37;
                break;
            case 0x26:
                rId = R.drawable.sync_icon_signal_zero;
                break;
            case 0x27:
                rId = R.drawable.sync_icon_signal_one;
                break;
            case 0x28:
                rId = R.drawable.sync_icon_signal_two;
                break;
            case 0x29:
                rId = R.drawable.sync_icon_signal_three;
                break;
            case 0x2A:
                rId = R.drawable.sync_icon_signal_four;
                break;
            case 0x2B:
                rId = R.drawable.sync_icon_247;
                break;
            case 0x2C:
                rId = R.drawable.sync_icon_battery_one;
                break;
            case 0x2D:
                rId = R.drawable.sync_icon_battery_two;
                break;
            case 0x2E:
                rId = R.drawable.sync_icon_battery_three;
                break;
            case 0x2F:
            case 0x30://电池4,5共用
                rId = R.drawable.sync_icon_battery_full;
                break;
            case 0x31:
                rId = R.drawable.sync_icon_29;
                break;
            case 0x32:
                rId = R.drawable.sync_icon_30;
                break;
            //3-0没有图
        }
        return rId;
    }
    @Override
    public void handleSWCPress(int keycode) {
        if(mCurrentSWCKeyCode != 0){
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch(keycode){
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
            case 0x0E:
                mCurrentSWCKeyCode = K_UP;
                break;
            case 0x0F:
                mCurrentSWCKeyCode = K_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x10:
                mCurrentSWCKeyCode = K_LEFT;
                break;
            case 0x11:
                mCurrentSWCKeyCode = K_RIGHT;
                break;
            case 0x12:
                mCurrentSWCKeyCode = K_ENTER;
                break;
            case 0x20:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_0;
                break;
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
                break;
            case 0x24:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
                break;
            case 0x25:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
                break;
            case 0x26:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
                break;
            case 0x27:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_7;
                break;
            case 0x28:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_8;
                break;
            case 0x29:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_9;
                break;
            case 0x2A://*
                break;
            case 0x2B://#
                break;
            case 0x33:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x34:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x35:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x36:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            case 0x37:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x38://SOUND
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x39:
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                    || BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x3D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
                break;
            case 0x3F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x48:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x49:
                mCurrentSWCKeyCode = K_LEFT;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x4A:
                mCurrentSWCKeyCode = K_RIGHT;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x4B:
                mCurrentSWCKeyCode = K_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x4C:
                mCurrentSWCKeyCode = K_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x52:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x53:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x54:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x56://TA
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x57:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x59:
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x5A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x5B://DISPLAY
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            case 0x5C://左
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5D://左中
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5E://右中
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5F://右
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x6F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x86:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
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
        if (msg.what == UPDATE_ACTIVE_PARK) {
            if (mbackCarStatus == START) {
                mHandler.removeMessages(HIDE_ACTIVE_PARK_MSGBOX);
                switch (mCanBaseData.mActiveParkStatus) {
                    case 0x01:
                        mRadarVedioView.UpdateFordActivePark(true, 0x00, 0x00,
                                R.string.FordActiveParkStatus1, 0x00);
                        mHandler.sendEmptyMessage(HIDE_ACTIVE_PARK);
                        break;
                    case 0x02:
                        mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
                                R.string.FordActiveParkStatus2);
                        mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
                                5000);
                        break;
                    case 0x03:
                        mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
                                R.string.FordActiveParkStatus3);
                        mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
                                5000);
                        break;
                    case 0x04:
                        mRadarVedioView.UpdateFordActivePark(true, 0x00,
                                R.drawable.ford_right,
                                R.string.FordActiveParkStatus4, 0x00);
                        break;
                    case 0x05:
                        mRadarVedioView.UpdateFordActivePark(true,
                                R.drawable.ford_left, 0x00,
                                R.string.FordActiveParkStatus4, 0x00);
                        break;
                    case 0x06:
                        mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
                                R.string.FordActiveParkStatus6);
                        mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
                                5000);
                        break;
                    case 0x07:
                    case 0x09:
                    case 0x08:
                    case 0x0A:
                        mRadarVedioView.UpdateFordActivePark(true,
                                R.drawable.ford_up, 0x00,
                                R.string.FordActiveParkStatus7, 0x00);

                        break;
                    case 0x0B:
                    case 0x0C:
                        mRadarVedioView.UpdateFordActivePark(true,
                                R.drawable.ford_stop, 0x00,
                                R.string.FordActiveParkStatusB, 0x00);
                        break;
                    case 0x0D:
                    case 0x0E:
                        mRadarVedioView.UpdateFordActivePark(true,
                                R.drawable.ford_r, 0x00,
                                R.string.FordActiveParkStatusD, 0x00);
                        break;
                    case 0x0F:
                    case 0x11:
                    case 0x10:
                    case 0x12:
                        mRadarVedioView.UpdateFordActivePark(true,
                                R.drawable.ford_down, 0x00,
                                R.string.FordActiveParkStatusF, 0x00);
                        break;
                    case 0x13:
                    case 0x14:
                        mRadarVedioView.UpdateFordActivePark(true,
                                R.drawable.ford_stop, 0x00,
                                R.string.FordActiveParkStatus13, 0x00);
                        break;
                    case 0x15:
                    case 0x16:
                    case 0x23:
                    case 0x24:
                        mRadarVedioView.UpdateFordActivePark(true,
                                R.drawable.ford_up, 0x00,
                                R.string.FordActiveParkStatus13, 0x00);
                        break;
                    case 0x17:
                    case 0x18:
                        mRadarVedioView.UpdateFordActivePark(true,
                                R.drawable.ford_stop, 0x00,
                                R.string.FordActiveParkStatusF, 0x00);
                        break;
                    case 0x19:
                    case 0x25:
                    case 0x1A:
                    case 0x26:
                        mRadarVedioView.UpdateFordActivePark(true,
                                R.drawable.ford_down, 0x00,
                                R.string.FordActiveParkStatusF, 0x00);
                        break;
                    case 0x1B:
                        mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
                                R.string.FordActiveParkStatus1B);
                        mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
                                5000);
                        break;
                    case 0x1C:
                        mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
                                R.string.FordActiveParkStatus1C);
                        mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
                                5000);
                        break;
                    case 0x1D:
                    case 0x27:
                        mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
                                R.string.FordActiveParkStatus1D);
                        mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
                                5000);
                        break;
                    case 0x1E:
                        mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
                                R.string.FordActiveParkStatus1E);
                        mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
                                5000);
                        break;
                    case 0x1F:
                        mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
                                R.string.FordActiveParkStatus1F);
                        mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
                                5000);
                        break;
                    case 0x20:
                        mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
                                R.string.FordActiveParkStatus20);
                        mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
                                5000);
                        break;
                    case 0x21:
                        mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
                                R.string.FordActiveParkStatus21);
                        mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
                                5000);
                        break;
                    case 0x22:
                        mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
                                R.string.FordActiveParkStatus22);
                        mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
                                5000);
                        break;
                    default:
                        break;
                }
            }
        } else if (msg.what == HIDE_ACTIVE_PARK_MSGBOX) {
            mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1, -1);
        } else if (msg.what == HIDE_ACTIVE_PARK) {
            mRadarVedioView.UpdateFordActivePark(false, -1, -1, -1, -1);
        }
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
    public void goToOffset(int counter,int keyCode) {
        for(int i=0;i<counter;i++) {
            PerformSWCKey(keyCode);
        }
    }

    //空调相关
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

    private void readAirInfo(byte[] pData){
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2],6));
        if (Util.getData(pData[2], 5) == 0) {
            air_obj.cycleMode(2);//out
        } else if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);//in
        }
        air_obj.autoMode(Util.getData(pData[2],3));
        air_obj.dual(Util.getData(pData[2],2));
        air_obj.maxFront(Util.getData(pData[2],1));
        //
        air_obj.windMode(getWindMode(Util.getData(pData[3],5, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));
        //
        if(Util.getData(pData[6], 6) == 0) {
            air_obj.setLeftTemp(getTemp(pData[4]));
            air_obj.setRightTemp(getTemp(pData[5]));
        }else{
            air_obj.setLeftTemp(getTempF(pData[4]));
            air_obj.setRightTemp(getTempF(pData[5]));
        }
        //
        if(Util.getData(pData[6],2) == 1) {
            air_obj.ACMax(2);
        }else{
            air_obj.ACMax(0);
        }

        if(Util.getData(pData[6], 6) == 1){
            mCanBaseData.outdoortemp = (int)((pData[7]&0xff)*1.8f+32) +"℉";
        }else{
            mCanBaseData.outdoortemp = pData[7] +"℃";
        }

        if (CanApp.air_show && air_obj.getPowerFlag() == 1) {
            mAirView.Refresh();
        }
        mCanBaseData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanBaseData, pData[1]);
    }

    private int getWindMode(int data){
        switch (data){
            case 0:
            default:
                return MyContants.WM_NULL;
            case 1:
                return MyContants.WM_DOWN;
            case 2:
                return MyContants.WM_PARALLEL;
            case 3:
                return MyContants.WM_PARALLEL_DOWN;
            case 4:
                return  MyContants.WM_UP;
            case 5:
                return  MyContants.WM_UP_DOWN;
            case 6:
                return  MyContants.WM_UP_PARALLEL;
            case 7:
                return  MyContants.WM_UP_PARALLEL_DOWN;
        }
    }

    private String getTemp(byte pData){
        String result = "";
        if(pData == 0x00){
            result = "LO";
        }else if(pData == 0x7F){
            result = "HI";
        }else if(pData >= 0x1F && pData <= 0x3B){
            result = String.format("%.1f",(pData*0.5f))+"℃";
        }
        return result;
    }

    private String getTempF(byte pData){
        String result = "";
        if(pData == 0x00){
            result = "LO";
        }else if(pData == 0x7F){
            result = "HI";
        }else if(pData >= 0x1F && pData <= 0x3B){
            result = String.format("%.1f",((pData&0xff)*0.5f)*1.8f+32)+"℉";
        }
        return result;
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        byte[] data = new byte[4];
        data[0] = (byte) 0xC6;
        data[1] = 0x02;
        data[2] = (byte) 0xAC;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                data[3] = 0x01;
                break;
            case R.id.air_set_ac:
                data[3] = 0x02;
                break;
            case R.id.air_set_cycle_btn:
                data[3] = 0x03;
                break;
            case R.id.air_set_ac_max:
                data[3] = 0x04;
                break;
            case R.id.air_set_auto:
                data[3] = 0x17;
                break;
            case R.id.air_set_dual:
                data[3] = 0x18;
                break;
            case R.id.air_set_max_front:
                data[3] = 0x19;
                break;
            case R.id.air_set_left_t_add:
                data[3] = 0x1A;
                break;
            case R.id.air_set_left_t_dec:
                data[3] = 0x1B;
                break;
            case R.id.air_set_right_t_add:
                data[3] = 0x1C;
                break;
            case R.id.air_set_right_t_dec:
                data[3] = 0x1D;
                break;
            case R.id.air_set_fan_add:
                data[3] = 0x1E;
                break;
            case R.id.air_set_fan_dec:
                data[3] = 0x1F;
                break;
            case R.id.air_set_wind_up:
                data[3] = 0x20;
                break;
            case R.id.air_set_wind_palle:
                data[3] = 0x21;
                break;
            case R.id.air_set_wind_down:
                data[3] = 0x22;
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            sendCmdToCan(data, data.length);
        }
        if(event.getAction() == MotionEvent.ACTION_UP){
            data[3] = 0x00;
            sendCmdToCan(data, data.length);
        }
        return super.callBackOnTouch(v, event);
    }

    //车身报警
    private FocusWaringView mWarningView;
    private void ReadWarningInfo(byte[] pData, int size) {
        boolean isDataChange = false;
        boolean isNoWarning = true;// 没有警告信息
        for (int i = 0; i < mCanBaseData.mWarnArray.length; i++) {
            if (mCanBaseData.mWarnArray[i] != pData[i + 2]) {
                isDataChange = true;
                mCanBaseData.mWarnArray[i] = pData[i + 2];
            }
            if (pData[i + 2] != 0) {
                isNoWarning = false;
            }
        }
        if (isDataChange && !isNoWarning) {
            mWarningView.Refresh();
        }
        if (isNoWarning) {
            System.arraycopy(mCanBaseData.mWarnArray, 0,
                    mCanBaseData.mWarnArrayBackUp, 0,
                    mCanBaseData.mWarnArray.length);
            if (mWarningView.getShow()) {
                mWarningView.HideMsg();
            }
        }
    }

    //
    private boolean hasRearRadar = false;
    private boolean hasFrontRadar = false;
    private void readRearRadar(byte[] pData){
        if(hasRearRadar){
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2]&0xFF);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]&0xFF);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]&0xFF);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5]&0xFF);
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshUpdata();
            }
        }
    }
    private void readFrontRadar(byte[] pData){
        if(hasFrontRadar) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2] & 0xFF);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3] & 0xFF);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4] & 0xFF);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5] & 0xFF);
            mRadarVedioView.mFrontRightWide = getRadarLevel(pData[6] & 0xFF);
            mRadarVedioView.mFrontLeftWide = getRadarLevel(pData[7] & 0xFF);
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshUpdata();
            }
        }
    }

    private void readRadarAvailable(byte[] pData){
        if(Util.getData(pData[2],2)==1){
            hasFrontRadar = true;
        }else{
            hasFrontRadar = false;
        }
        if(Util.getData(pData[2],3)==1){
            hasRearRadar = true;
        }else{
            hasRearRadar = false;
        }
    }


    private int getRadarLevel(int data){
        if(data > 0x00 && data <= 0x31){
            if(data < 4){
                return 7;
            }
            if(data < 8){
                return 6;
            }
            if(data < 12){
                return 5;
            }
            if(data < 16){
                return 4;
            }
            if(data < 24){
                return 3;
            }
            if(data < 28){
                return 2;
            }
             return 1;
        }
        return 8;
    }

    //
    private int old_door_data;
    private void readBasicInfo(byte[] pData){
        mDoorView.mRear = Util.getData(pData[2], 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7);

        int nIsHasOneOpen = mDoorView.mRear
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
        //
        itemTractiveForceControl.setItemIndex(Util.getData(pData[4], 0));
        itemTurnSignalLamp .setItemIndex(Util.getData(pData[4],1));
        itemMesageRemindingSound.setItemIndex(Util.getData(pData[4],2));
        itemWarnningSound.setItemIndex(Util.getData(pData[4],3));
        itemWarnSoundControl.setItemIndex(Util.getData(pData[4],4, 6));
        itemMileageUnit.setItemIndex(Util.getData(pData[4],7));
        itemBrightness.setItemIndex(Util.getData(pData[5],7));
        itemRainSensor.setItemIndex(Util.getData(pData[7],0));
        itemInnerLamp.setItemIndex(Util.getData(pData[7],1));
        itemParkLockCtrl.setItemIndex(Util.getData(pData[7],2));
        itemHillStartAssist.setItemIndex(Util.getData(pData[7],3));
        itemBackcarVideo.setItemIndex(Util.getData(pData[7],6));

        itemEnvLight.setItemIndex(Util.getData(pData[7],3));

        mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanBaseData,0);
    }

    private void readLanguage(byte[] pData){
        if(pData[2] <= 0x0C && pData[2]>=2) {
            itemLanguage.setItemIndex(pData[2] - 2);
        }else{
            switch(pData[2]){
                case 0x0E:
                    itemLanguage.setItemIndex(11);
                    break;
                case 0x12:
                    itemLanguage.setItemIndex(12);
                    break;
                case 0x16:
                    itemLanguage.setItemIndex(13);
                    break;
                case 0x17:
                    itemLanguage.setItemIndex(14);
                    break;
                case 0x1b:
                    itemLanguage.setItemIndex(15);
                    break;
                case 0x1c:
                    itemLanguage.setItemIndex(16);
                    break;
            }
        }
        mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanBaseData,0);
    }

    private void readVersionInfo(byte[] pData, int size) {
        String isoString = "";
        try {
            isoString = new String(pData, "ISO-8859-1");
            isoString = isoString.substring(2, size-1);
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        mCanBaseData.CanVersion = isoString;
        mCanBaseData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanBaseData, pData[0]);
    }

    //自动泊车控制
    public final int UPDATE_ACTIVE_PARK = 0x01;
    public final int HIDE_ACTIVE_PARK_MSGBOX = 0x02;
    public final int HIDE_ACTIVE_PARK = 0x03;
    private void ReadActiveParkInfo(byte[] pData, int size) {
        if (mCanBaseData.mActiveParkOpen != Util.getData(pData[2], 0)) {
            mCanBaseData.mActiveParkOpen = (short) Util.getData(pData[2], 0);
            if (mCanBaseData.mActiveParkOpen == 0x01 && mbackCarStatus == STOP) {
                if (mServiceContext != null) {
                    Intent intent = new Intent(mServiceContext,
                            CanActivity.class);
                    intent.putExtra("ToFragment",
                            FocusActiveParkFragment.class.getName());
                    mServiceContext.startActivity(intent);
                }
            }
        }

        mCanBaseData.mActiveParkStatus = (short) (pData[3] & 0xFF);
        mCanBaseData.setRefreshType(CanBaseData.CanSetUIType2);
        NotifyUI(mCanBaseData, pData[0]);
        if (mbackCarStatus == START) {
            if (mCanBaseData.mActiveParkOpen == 0x01) {
                mHandler.sendEmptyMessage(UPDATE_ACTIVE_PARK);
            }else {
                mHandler.sendEmptyMessage(HIDE_ACTIVE_PARK);
            }
        }
    }

    //范围:-10800~0~10800
    private void readAngleInfo(byte[] pData){
        int eps = 0;
        int direction = 1;
        short tmpdata = (short) ((pData[2] & 0xFF) + ((pData[3] & 0xFF) << 8));
        if (tmpdata > 0) {
            direction = -1;
            eps = tmpdata / 200;
        } else {
            direction = 1;
            eps = -(tmpdata / 200);
        }
        if (eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    //设置相关
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }
    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ISettingItem itemTempUnit = new SettingItem();
    //
    private int mLED_disc,mLED_sound,mLED_key;
    ISettingItem itemLED_disc = new SettingItem();
    ISettingItem itemLED_sound = new SettingItem();
    ISettingItem itemLED_key = new SettingItem();
    //
    ISettingItem itemTractiveForceControl = new SettingItem();
    ISettingItem itemTurnSignalLamp = new SettingItem();
    ISettingItem itemMesageRemindingSound = new SettingItem();
    ISettingItem itemWarnningSound = new SettingItem();
    ISettingItem itemWarnSoundControl = new SettingItem();
    ISettingItem itemMileageUnit = new SettingItem();
    ISettingItem itemBrightness = new SettingItem();
    //
    ISettingItem itemLanguage = new SettingItem();
    ISettingItem itemRainSensor = new SettingItem();
    ISettingItem itemInnerLamp = new SettingItem();
    ISettingItem itemParkLockCtrl = new SettingItem();
    ISettingItem itemHillStartAssist = new SettingItem();
    ISettingItem itemTyreMonitor = new SettingItem();
    ISettingItem itemBackcarVideo = new SettingItem();

    ISettingItem itemEnvLight = new SettingItem();
    String[][] strEnvLight = {
            { getStr(R.string.OFF),getStr(R.string.ON)},
            { "C602A800", "C602A801" } };

    private void initSetting(){
        itemTempUnit.setItemTitle(getStr(R.string.ras_hanten_temp));
        String[][] str1 = {
                { getStr(R.string.hw_ford_temp_c),getStr(R.string.hw_ford_temp_f)},
                { "C602A000", "C602A001" } };
        itemTempUnit.setItemDialogStr(str1);
        //
        itemLED_disc.setItemTitle(getStr(R.string.disc_state_light));
        itemLED_disc.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);//回调时组装指令
        String[][] str2 = {
                { getStr(R.string.have_disc),getStr(R.string.no_disc)},
                { "", "" } };
        itemLED_disc.setItemDialogStr(str2);
        int nDiscKey = (Integer) mSharedPreferencesUtil.get("xp_ford_disc_key", 0);
        itemLED_disc.setItemIndex(nDiscKey);

        itemLED_sound.setItemTitle(getStr(R.string.sound_key_light));
        itemLED_sound.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        String[][] str3 = {
                { getStr(R.string.device_off),getStr(R.string.device_on)},
                { "", "" } };
        itemLED_sound.setItemDialogStr(str3);
        int nSoundKey = (Integer) mSharedPreferencesUtil.get("xp_ford_sound_key", 0);
        itemLED_sound.setItemIndex(nSoundKey);

        itemLED_key.setItemTitle(getStr(R.string.five_direct_key_light));
        itemLED_key.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        String[][] str4 = {
                { getStr(R.string.light_off),getStr(R.string.light_on)},
                { "", "" } };
        itemLED_key.setItemDialogStr(str4);
        int nDirectKey = (Integer) mSharedPreferencesUtil.get("xp_ford_direct_key", 0);
        itemLED_key.setItemIndex(nDirectKey);

        itemTractiveForceControl.setItemTitle(getStr(R.string.raise_pull_ctrl));
        String[][] str5 = {
                { getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
                { "C602A302", "C602A301" } };
        itemTractiveForceControl.setItemDialogStr(str5);
        itemTurnSignalLamp.setItemTitle(getStr(R.string.bnr_ford_turning_light));
        String[][] str6 = {
                { getStr(R.string.hw_ford_twinkle_1),getStr(R.string.hw_ford_twinkle_3)},
                { "C602A303", "C602A304" } };
        itemTurnSignalLamp.setItemDialogStr(str6);
        itemMesageRemindingSound.setItemTitle(getStr(R.string.raise_ford_msg));
        String[][] str7 = {
                { getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
                { "C602A305", "C602A306" } };
        itemMesageRemindingSound.setItemDialogStr(str7);
        itemWarnningSound.setItemTitle(getStr(R.string.bnr_ford_warning_alarm));
        String[][] str8 = {
                { getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
                { "C602A307", "C602A308" } };
        itemWarnningSound.setItemDialogStr(str8);
        itemWarnSoundControl.setItemTitle(getStr(R.string.bnr_ford_current_voice));
        String[][] str9 = {
                { getStr(R.string.hw_gm_close),getStr(R.string.bnr_ford_current_voice1),
                   getStr(R.string.bnr_ford_current_voice2),getStr(R.string.bnr_ford_current_voice3),
                   getStr(R.string.bnr_ford_current_voice4)},
                { "C602A309", "C602A30A", "C602A30B", "C602A30C", "C602A30D" } };
        itemWarnSoundControl.setItemDialogStr(str9);
        itemMileageUnit.setItemTitle(getStr(R.string.raise_ford_mile_unit));
        String[][] strA = {
                { getStr(R.string.dj_ford_unit_kilo),getStr(R.string.dj_ford_unit_mile)},
                { "C602A30E", "C602A30F" } };
        itemMileageUnit.setItemDialogStr(strA);
        itemBrightness.setItemTitle(getStr(R.string.bnr_ford_brightness));
        String[][] strB = {
                { getStr(R.string.Manual),getStr(R.string.Auto)},
                { "C602A310", "C602A311" } };
        itemBrightness.setItemDialogStr(strB);
        //
        itemLanguage.setItemTitle(getStr(R.string.honda_language));
        String[][] strC= {
                { getStr(R.string.bnr_lang_english_uk),getStr(R.string.bnr_lang_english_us),
                        getStr(R.string.German),getStr(R.string.Italian),
                        getStr(R.string.French),getStr(R.string.French)+"(US)",
                        getStr(R.string.Spanish),getStr(R.string.Spanish)+"(US)",
                        getStr(R.string.Turkish),getStr(R.string.Russian),
                        getStr(R.string.Dutch),getStr(R.string.Polish),
                        getStr(R.string.Swedish),getStr(R.string.Portuguese),
                        getStr(R.string.Brazil),getStr(R.string.Chinese),
                        getStr(R.string.ChineseTW),},
                { "C602A402", "C602A403",
                        "C602A404", "C602A405",
                        "C602A406", "C602A407",
                        "C602A408", "C602A409",
                        "C602A40A", "C602A40B",
                        "C602A40C", "C602A40E",
                        "C602A412", "C602A416",
                        "C602A417", "C602A41B",
                        "C602A41C", } };
        itemLanguage.setItemDialogStr(strC);
        //
        itemRainSensor.setItemTitle(getStr(R.string.RainSensor));
        String[][] strD = {
                { getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
                { "C602A500", "C602A501" } };
        itemRainSensor.setItemDialogStr(strD);
        itemInnerLamp.setItemTitle(getStr(R.string.carinner));
        String[][] strE = {
                { getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
                { "C602A600", "C602A601" } };
        itemInnerLamp.setItemDialogStr(strE);
        itemParkLockCtrl.setItemTitle(getStr(R.string.park_lock_ctrl));
        String[][] strF = {
                { getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
                { "C602A700", "C602A701" } };
        itemParkLockCtrl.setItemDialogStr(strF);
        itemHillStartAssist.setItemTitle(getStr(R.string.Jeep_HillStartAssist));
        String[][] str10 = {
                { getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
                { "C602A800", "C602A801" } };
        itemHillStartAssist.setItemDialogStr(str10);
        itemTyreMonitor.setItemTitle(getStr(R.string.tyre_monitor));
        String[][] str11 = {
                { getStr(R.string.ON)},
                { "C602A901" } };
        itemTyreMonitor.setItemDialogStr(str11);
        //
        itemBackcarVideo.setItemTitle(getStr(R.string.raise_ford_video_zoom));
        String[][] str12 = {
                { getStr(R.string.restore),getStr(R.string.str_baic_amplification)},
                { "C602AB00", "C602AB01" } };
        itemBackcarVideo.setItemDialogStr(str12);

        itemEnvLight.setItemTitle(getStr(R.string.hw_ford_env_light));
        itemEnvLight.setItemDialogStr(strEnvLight);

        settingList.clear();
        settingList = addToSettingItem(settingList, itemTempUnit);
        settingList = addToSettingItem(settingList, itemLED_disc);
        settingList = addToSettingItem(settingList, itemLED_sound);
        settingList = addToSettingItem(settingList, itemLED_key);

        settingList = addToSettingItem(settingList, itemTurnSignalLamp);
        settingList = addToSettingItem(settingList, itemMesageRemindingSound);
        settingList = addToSettingItem(settingList, itemWarnningSound);
        settingList = addToSettingItem(settingList, itemWarnSoundControl);
        settingList = addToSettingItem(settingList, itemMileageUnit);

        settingList = addToSettingItem(settingList, itemLanguage);

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_FORD_2009_2012FIESTA ){
            settingList = addToSettingItem(settingList, itemEnvLight);
        }else {
            settingList = addToSettingItem(settingList, itemTractiveForceControl);
            settingList = addToSettingItem(settingList, itemBrightness);
            settingList = addToSettingItem(settingList, itemRainSensor);
            settingList = addToSettingItem(settingList, itemInnerLamp);
            settingList = addToSettingItem(settingList, itemParkLockCtrl);
            settingList = addToSettingItem(settingList, itemHillStartAssist);
            settingList = addToSettingItem(settingList, itemTyreMonitor);
            settingList = addToSettingItem(settingList, itemBackcarVideo);
        }

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if(iSettingItem.getItemTitle().equals(getStr(R.string.disc_state_light))){
            itemLED_disc.setItemIndex(which);
            mLED_disc = which;
            mSharedPreferencesUtil.put("xp_ford_disc_key", mLED_disc);
            byte[] data = new byte[4];
            data[0] = (byte) 0xC6;
            data[1] = 0x02;
            data[2] = (byte) 0xA2;
            data[3] = (byte) (mLED_disc + 2*mLED_sound + 4*mLED_key);
            sendCmdToCan(data, data.length);
            mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanBaseData,0);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.sound_key_light))){
            itemLED_sound.setItemIndex(which);
            mLED_sound = which;
            mSharedPreferencesUtil.put("xp_ford_sound_key", mLED_sound);
            byte[] data = new byte[4];
            data[0] = (byte) 0xC6;
            data[1] = 0x02;
            data[2] = (byte) 0xA2;
            data[3] = (byte) (mLED_disc + 2*mLED_sound + 4*mLED_key);
            sendCmdToCan(data, data.length);
            mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanBaseData,0);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.five_direct_key_light))){
            itemLED_key.setItemIndex(which);
            mLED_key = which;
            mSharedPreferencesUtil.put("xp_ford_direct_key", which);
            byte[] data = new byte[4];
            data[0] = (byte) 0xC6;
            data[1] = 0x02;
            data[2] = (byte) 0xA2;
            data[3] = (byte) (mLED_disc + 2*mLED_sound + 4*mLED_key);
            sendCmdToCan(data, data.length);
            mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanBaseData,0);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.ras_hanten_temp))){
            itemTempUnit.setItemIndex(which);
            mCanBaseData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanBaseData,0);
        }
    }


}
