package com.hcn.autocan.hiworld.Toyota;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanMessageWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.cd.CD_Item;
import com.hcn.autocan.ui.cd.CD_Item_Bar;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.radio.I_Radio_Item;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.radio.RadioItem;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import com.hcn.common.*;
import com.hcn.util.VoiceCtrlContants;

public class ToyotaDataDecorder extends CanDataBaseDecorder {

    private final String TAG = "Toyota";
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_wind_up,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_filter,
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_auto,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_cycle_btn,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_down,
            R.id.air_set_rear_lock,//后空调锁？
            R.id.air_set_dual,
            R.id.air_set_sync,
            R.id.air_set_wind_mode,
            R.id.air_set_wind_mode_right,
            R.id.air_set_mode_add,
            R.id.air_set_mode_sub,
            R.id.air_set_rear,
            R.id.air_set_eco,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_front_glass,
    };

    int[] VISIBLE_ID_HARRIER = {
            R.id.air_set_filter,
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_auto,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_cycle_btn,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_down,
            R.id.air_set_rear_lock,//后空调锁？
            R.id.air_set_dual,
            R.id.air_set_wind_mode,
            R.id.air_set_wind_mode_right,
            R.id.air_set_mode_add,
            R.id.air_set_mode_sub,
            R.id.air_set_rear,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_front_sear_blower,
            R.id.air_set_front_glass,
    };

    int[] INVISIBLE_ID_REAR = {
            R.id.air_set_dual_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_back_heat_rear,
            R.id.air_set_wind_up_down_rear,
    };

    int[] VISIBLE_ID_REAR = {
            R.id.air_set_left_chair_wind_rear,
            R.id.air_set_right_chair_wind_rear,
            R.id.air_set_left_heat_rear,
            R.id.air_set_right_heat_rear,
            R.id.air_set_wind_down_rear,
            R.id.air_set_wind_palle_rear,
            R.id.air_set_wind_pall_down_rear,
    };

    CanbusData_Toyota mCanbusData = null;
    byte[] mDataTemp = new byte[20];
    byte[] pDataRadio = new byte[15];
    byte[] mDoorArray = new byte[20];

    private int mCurSource = CanDataBaseDecorder.POWER_OFF;
    int[][] ToyotaMenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_power_n, R.string.main_power},
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_kmrodb, R.string.main_carinfo},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };
    int[][] ToyotaMenuItemData_CDC = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_power_n, R.string.main_power},
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_cd, R.string.main_carcd},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_tpms, R.string.TPMS},
    };
    int[][] Toyota_AVALON = {        //顺序不可中间插入
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_power_n, R.string.main_power},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_eq, R.string.main_careq},
    };
    int[][] Toyota_BPZ = {        //顺序不可中间插入
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_power_n, R.string.main_power},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_tpms, R.string.TPMS},
    };
    int[][] Toyota_kll_high = {        //顺序不可中间插入
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_power_n, R.string.main_power},
            {R.drawable.can_info, R.string.main_carinfo},
    };
    int[][] Toyota_kll_low = {        //顺序不可中间插入
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_power_n, R.string.main_power},
            {R.drawable.can_info, R.string.main_carinfo},
    };
    int[][] LexusES200 = {
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_cd, R.string.main_carcd},
            {R.drawable.can_info, R.string.main_carinfo},
            { R.drawable.radio_n, R.string.main_radio},
    };
    int[][] LexusES350 = {
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_cd, R.string.main_carcd},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_info, R.string.main_carinfo},
            { R.drawable.radio_n, R.string.main_radio},
    };

    int[][] Sienna21Item = {
            {R.drawable.can_kmrodb, R.string.main_carinfo},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air_set, R.string.main_carAir},
    };

    int[][] PRADO = {
            {R.drawable.can_kmrodb, R.string.main_carinfo},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air_set, R.string.main_carAir},
    };

    int[][] ItemPrado = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[][] Menu_no_air = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_power_n, R.string.main_power},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[][] Menu_Alphard = {
            {R.drawable.can_power_n, R.string.main_power},
    };

    private boolean curMute = false;
    private RadarOnClick mRadarOnClick = null;
    private ChangAnRadarOnTouch mRadarOnTouch = null;
    Context mContext = null;

    //胎压相关
    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();

    public ArrayList<ITpms> getTpms() {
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

    public ToyotaDataDecorder(Context mContext) {
        super(mContext);
        this.mContext = mContext;
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
                this);

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_HIWORD){
            mRadarVedioView.SetRadarDisplay(2, true);
        }else {
            mRadarVedioView.SetRadarDisplay(0, true);
        }

        air_obj = new AIR();
        air_obj_rear = new AIR();
        if( isHARRIER() || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_NOAH ){
            air_obj.setVisibleID(VISIBLE_ID_HARRIER);
        }else {
            air_obj.setVisibleID(VISIBLE_ID);
        }
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        air_obj.setVisibleID_REAR(VISIBLE_ID_REAR);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        mRadarOnClick = new ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarOnTouch = new ChangAnRadarOnTouch();
        mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
            //
            @Override
            public void OnTouch(View v, MotionEvent event) {
                Log.i(TAG, "touch");
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_18ES200_CD
                                || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09ES350_CD
                                || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09ES350
                                || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09_18ES_H
                                || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09_18ES_L
                        ) {
                            return;
                        }
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(
                                R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);

                        imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
                                R.id.camera_change);
                        imgv.setVisibility(View.GONE);
                        ImageButton camera_close =
                                (ImageButton) mRadarVedioView.getLayout().findViewById(
                                        R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        camera_close = null;

                        Button btn_temp;
                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_most_left);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_middle_right);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_most_right);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_top_left);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                        btn_temp.setVisibility(View.GONE);
                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                        btn_temp.setVisibility(View.GONE);

                        myHandler.removeMessages(DISMISS_ICON);
                        myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                        break;
                    case MotionEvent.ACTION_MOVE:
                        break;
                    case MotionEvent.ACTION_UP:
                        byte[] data = new byte[8];
                        data[0] = 0x06;
                        data[1] = 0x2C;
                        data[2] = 0x01;
                        int mX = (char)(event.getX()/Util.getResolutionX() * 1023);
                        int mY = (char)(event.getY()/Util.getResolutionY() * 1000);
                        data[3] = (byte)(mX / 256);
                        data[4] = (byte)(mX % 256);
                        data[5] = (byte)(mY / 256);
                        data[6] = (byte)(mY % 256);
                        data[7] = 0x00;
                        sendCmdToCan(data, data.length);
                        break;
                }
            }
        });

        mCanbusData = (CanbusData_Toyota) getCanbusData();
        mCanbusData.RefreshType = CanBaseData.CanUINoneType;
        ConnectCanBox(true);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_20_RAV4
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_RAV4) {
            mCanbusData.m_bHaveAVM = 0x01;
        }
        initSetting();
        initCdData();
        initEQ();
        initRadio();
        initTpmsView(mContext);
    }

    //EQ info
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

            mEqDataInfo.title_sourround = getStr(R.string.hw_haval_hr);
            mEqDataInfo.title_Mute = getStr(R.string.jeep_Speed_linkage_volume_control);
            mEqDataInfo.m_bHaveOnOffTemp = false;
            mEqDataInfo.m_bHaveSurroundSound = true;
            mEqDataInfo.m_bHaveReset=false;
            mEqDataInfo.m_bHaveBoom=false;//是否有重低音
            mEqDataInfo.m_bHaveMid = true;//没有中音
            mEqDataInfo.m_bHaveSpeedOfLinkage = false;
            mEqDataInfo.m_bHaveALC = false;
            mEqDataInfo.m_bHaveVol = true;
            mEqDataInfo.m_bHaveMute = true;
            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }
    }

    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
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
                    data[3] = (byte)0xFF;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_up:
                    data[2] = 0x03;
                    if (mEqDataInfo.m_bFad <= 0) {
                        data[3] = 0x00;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_down:
                    data[2] = 0x03;
                    if (mEqDataInfo.m_bFad >= 0x0E) {
                        data[3] = 0x0E;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_right:
                    if (mEqDataInfo.m_bBal >= 0x0E) {
                        data[3] = 0x0E;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal + 1);
                    }
                    data[2] = 0x02;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_left:
                    if (mEqDataInfo.m_bBal <= 0) {
                        data[3] = 0x00;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal - 1);
                    }
                    data[2] = 0x02;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass >= 0x0A) {
                        data[3] = 0x0A;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass + 1);
                    }
                    data[2] = 0x04;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass <= 0) {
                        data[3] = 0x00;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass - 1);
                    }
                    data[2] = 0x04;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid >= 0x0A) {
                        data[3] = 0x0A;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid + 1);
                    }
                    data[2] = 0x05;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid <= 0x00) {
                        data[3] = 0x00;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid - 1);
                    }
                    data[2] = 0x05;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_add:
                    if (mEqDataInfo.m_bTre >= 0x0A) {
                        data[3] = 0x11;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre + 1);
                    }
                    data[2] = 0x06;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre <= 0) {
                        data[3] = 0x00;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre - 1);
                    }
                    data[2] = 0x06;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_mute:
                    data[2] = (byte) 0x08;
                    if( mEqDataInfo.m_bMute > 0) {
                        data[3] = 0x00;
                    }else {
                        data[3] = 0x01;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = (byte) 0x07;
                    if( mEqDataInfo.m_bSurroundSound > 0) {
                        data[3] = 0x00;
                    }else {
                        data[3] = 0x01;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                default:
                    break;
            }
        }
    }



    /**
     * 源信息切换
     */
    @Override
    public void ModeChangCallBack(int arg0, String arg1) {
        if (mCurSource != arg0) {
            mCurSource = arg0;
        }
        SendData(canBusSource, arg0, 0);
    }

    /**
     * 解析数据
     */
    String tempData = "";
    private byte[] airArr = null;
    private byte[] airArr_p = null;
    private byte[] airArr_0x37 = null;
    private byte[] airArr_0xE0 = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        if (pData[1] == 0x48) {
            ReadTPMSInfo(pData, size);
            return false;
        }
        switch (pData[1]) {
            case 0x11:
                if (tempData.equals(ConvertHelper.byte2HexString(pData))) {
                    return false;
                }

                tempData = ConvertHelper.byte2HexString(pData);
                ReadCarStateInfo(pData, size);
                if (pData[5] == 0x01) {
                    handleSWCPress(pData[4] & 0xFF);
                } else {
                    handleSWCRelease(mCurrentSWCKeyCode);
                    prekeycode = 0;
                }
                ReadDoorInfo(pData, size);
                ReadAngleInfo(pData, size);
                break;
            case 0x41:
                ReadRadarRearInfo(pData, size);
                break;
            case 0x1F:
                ReadPowerInfo(pData, size);
                break;
            case 0x13:
                ReadOilInfo(pData, size);
                break;
            case 0x16:
                ReadOilInfo(pData, size);
                break;
            case 0x17:
                ReadOilInfo(pData, size);
                break;
            case 0x62:
                ReadSettingInfo(pData, size);
                break;
            case 0x27:
                ReadOilInfo(pData, size);
                break;
            case (byte) 0x82:    //横屏
                if (!Util.checkDiff(pData, airArr, pData[0], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, 0);
                break;
            case 0x31:
                if (!Util.checkDiff(pData, airArr_p, pData[0], 2)) {
                    return false;
                }
                ReadAirInfoPort(pData, size);
                airArr_p = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x12:
            case 0x18:
            case 0x32:
            case (byte)0x84:
                readCarInfo(pData,size);
                break;
            case 0x37:
                if (!Util.checkDiff(pData, airArr_0x37, pData[0], 2)) {
                    return false;
                }
                ReadAirInfo_0x37(pData, size);
                airArr_0x37 = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case (byte) 0xF0:
                updateVersionInfo(mCanbusData, pData, size);
                break;
            case (byte) 0xA6:
                ReadEQValueInfo(pData, size);
                break;
            case (byte) 0xC5:
                ReadCallInfo(pData, size);
                break;
            case (byte) 0xE8:
                Read360Info(pData, size);
                break;
            case (byte) 0xE0:
                if (!Util.checkDiff(pData, airArr_0xE0, pData[0], 2)) {
                    return false;
                }
                switchSource(pData, size);
                airArr_0xE0 = pData;
                break;
            case 0x21:
                readPanelButton(pData);
                break;
            case 0x22:
                panelKnob(pData,size);
                break;
            case 0x23:
                readAirType(pData,size);
                break;
            case (byte) 0x86://CD info
            case (byte) 0xA8://CD song name
                readCdInfo(pData);
                break;
            default:
                break;
        }
        NotifyUI(mCanbusData, pData[1]);
        return false;
    }

    private void readAirType(byte[] pData,int size){
        itemAirType.setItemIndex( (pData[2] & 0xff) - 1);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void Read360Info(byte[] pData, int size) {
        // TODO Auto-generated method stub
        int flag = Util.get1byteToShort(pData[5]);
        if (flag == 1) {
            handle360Video(true);
        } else if (flag == 0) {
            handle360Video(false);
        }
    }

    private void switchSource(byte[] pData, int size) {
        Intent it = null;
        ComponentName cn = null;
        switch (pData[2] & 0xff) {
            case 0x00:
                break;
            case 0x20:
            case 0x21:
                PerformSWCKey(K_BAND);
                break;
            case 0x26:
                try {
                    Util.goToFragment(mContext,CanCDFragment.class.getName());
                }catch (Exception e){
                    e.printStackTrace();
                }
                break;
            case 0x27:
                PerformSWCKey(K_AUX_IN);
                break;
            case 0x22:
                if (mCurMode != AppMode.MUSIC && mCurMode != AppMode.VIDEO) {
                    PerformSWCKey(K_MUSIC);
                }
                break;
            case 0x23:
                if (mCurMode != AppMode.BTA2DP) {
                    if (mContext != null) {
                        Util.startA2Dp(mContext);
                    }
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
    }

    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();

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
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x03:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x05://售后20200620：实车反馈0x05是复合键。普通模式、来电：KEY_CALL_ON 。通话中，去电则KEY_CALL_OFF。
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x0D:// 上
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;

            case 0x0E:// 下
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x0F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;

            default:
                mCurrentSWCKeyCode = 0;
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
//        if (keycode == OpandoraKeyIndex.KEY_POWER) {
//            keycode = OpandoraKeyIndex.KEY_MUTE;
//        }
        if (keycode != 0x00) {
            PerformSWCKey(keycode);
        }
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_18ES200_CD) {
            return LexusES200;
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09ES350_CD|| CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09_18ES_H) {
            return LexusES350;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09ES350
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09_18ES_L) {
            LexusES350[3][0] = 0;
            return LexusES350;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_02_09_PRADO){
            return ItemPrado;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_19_RAVA4
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_19_COROllA
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_23_YARIS
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_23_Sienta){
            return Menu_no_air;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_22_Corolla_high) {
            return Toyota_kll_high;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_22_Corolla_low) {
            return Toyota_kll_low;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_02_Alphard) {
            return Menu_Alphard;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_06_REIZ_Keep
        || CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_10_14_Sienna||CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_Lexus_18ES200) {
            return ToyotaMenuItemData_CDC;
        }
        switch (CanApp.getCanBusType()) {
            case AutoCanBusType.eCBT_TOYOTA_PRADO:
                ToyotaMenuItemData[2][0] = 0;
                ToyotaMenuItemData[3][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
                ToyotaMenuItemData[6][0] = 0;
                break;
            case AutoCanBusType.eCBT_TOYOTA_PRADO_18:
//                ToyotaMenuItemData[3][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
//                ToyotaMenuItemData[6][0] = 0;
                break;
            case AutoCanBusType.eCBT_TOYOTA:
            case AutoCanBusType.CBT_HW_TOYOTA_2013_2016_RAV4:
            case AutoCanBusType.CBT_HW_TOYOTA_2015_Highlander:
            case AutoCanBusType.eCBT_HW_TOYOTA_13_16RAV4:
                ToyotaMenuItemData[3][0] = 0;
                ToyotaMenuItemData[4][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
                ToyotaMenuItemData[6][0] = 0;
                break;
            case AutoCanBusType.CBT_HW_TOYOTA_2013_Prius:
            case AutoCanBusType.CBT_HW_TOYOTA_2013_YARiS:
            case AutoCanBusType.CBT_HW_TOYOTA_13_RAV4:
            case AutoCanBusType.CBT_HW_TOYOTA_18C_HR:
            case AutoCanBusType.eCBT_TOYOTA_HW_Alpha:
            case AutoCanBusType.CBT_HW_TOYOTA_16_Present_C_HR:
                ToyotaMenuItemData[5][0] = 0;
                break;
            case AutoCanBusType.eCBT_TOYOTA_06_REIZ_Change:
                ToyotaMenuItemData[2][0] = 0;
//                ToyotaMenuItemData[4][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
                ToyotaMenuItemData[6][0] = 0;
                break;
            case AutoCanBusType.CBT_HW_TOYOTA_13_Levin:
            case AutoCanBusType.CBT_HW_TOYOTA_18_Levin:
            case AutoCanBusType.eCBT_TOYOTA_HW_20_RAV4:
                ToyotaMenuItemData[4][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
                ToyotaMenuItemData[6][0] = 0;
                break;
            case AutoCanBusType.eCBT_TOYOTA_HW_22_RAV4:
                ToyotaMenuItemData[4][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
                break;
            case AutoCanBusType.eCBT_TOYOTA_HW_23_HIWORD:
            case AutoCanBusType.eCBT_TOYOTA_HW_22_HIWORD:
            case AutoCanBusType.eCBT_TOYOTA_HW_23_CROSS:
                ToyotaMenuItemData[2][0] = 0;
                ToyotaMenuItemData[3][0] = 0;
                ToyotaMenuItemData[4][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
                ToyotaMenuItemData[6][0] = 0;
                break;
            case AutoCanBusType.eCBT_TOYOTA_CAMRY_18:
            case AutoCanBusType.eCBT_TOYOTA_CAMRY_POWER:
            case AutoCanBusType.CBT_HW_TOYOTA_19_Corolla:
            case AutoCanBusType.eCBT_TOYOTA_COROLLA_14:
            case AutoCanBusType.eCBT_TOYOTA_COROLLA_18:
                ToyotaMenuItemData[4][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
                break;
            case AutoCanBusType.eCBT_TOYOTA_HW_12_13_KMR_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_15_16KMR_12RZ_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_09_KMR_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_09HLD_AUTO_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_09HLD_MAN_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_15HLD_AUTO_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_15HLD_MANUL_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_07_KLL_AUTO_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_14_KLL_AUTO_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_02_09_PRADO_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_AEF_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_09RAV4_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_13RAV4_P:
                ToyotaMenuItemData[3][0] = 0;
                ToyotaMenuItemData[4][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
                break;
            case AutoCanBusType.eCBT_TOYOTA_HW_12LX_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_14BD_AUTO_P:
            case AutoCanBusType.eCBT_TOYOTA_HW_14BD_MAN_P:
            case AutoCanBusType.CBT_HW_TOYOTA_07_15_LandCruiser:
                ToyotaMenuItemData[3][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
                break;
            case AutoCanBusType.eCBT_TOYOTA_CAMRY_12:
                ToyotaMenuItemData[2][0] = 0;
                ToyotaMenuItemData[3][0] = 0;
                ToyotaMenuItemData[4][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
                break;
            case AutoCanBusType.eCBT_TOYOTA_CROWN:
                ToyotaMenuItemData[1][0] = 0;
                ToyotaMenuItemData[2][0] = 0;
                ToyotaMenuItemData[3][0] = 0;
                ToyotaMenuItemData[4][0] = 0;
                ToyotaMenuItemData[5][0] = 0;
                ToyotaMenuItemData[6][0] = 0;
                break;
            case AutoCanBusType.eCBT_TOYOTA_HW_AVALON:
            case AutoCanBusType.CBT_HW_TOYOTA_15_17_Avalon:
            case AutoCanBusType.CBT_HW_TOYOTA_19_Present_Avalon:
                if (!Util.isPort()) {        //横屏无空调反控，竖屏有
                    return Toyota_AVALON;
                }
                return Toyota_AVALON;
            case AutoCanBusType.eCBT_TOYOTA_HW_20_BPZ_P:
                if (!Util.isPort()) {        //横屏无空调反控，竖屏有
                    return Toyota_BPZ;
                }
                return Toyota_BPZ;
            case AutoCanBusType.eCBT_TOYOTA_HW_14CROWN_LO:
                Toyota_AVALON[2][0] = 0;
                Toyota_AVALON[3][0] = 0;
                Toyota_AVALON[4][0] = 0;
                return Toyota_AVALON;
            case AutoCanBusType.eCBT_TOYOTA_HW_21SIENNA:
            case AutoCanBusType.CBT_HW_TOYOTA_10_11_Camry:
            case AutoCanBusType.eCBT_HW_TOYOTA_21_Sienna:
            case AutoCanBusType.eCBT_HW_TOYOTA_22_Camry:
            case AutoCanBusType.CBT_HW_TOYOTA_21_Present_Sienna:
                ToyotaMenuItemData[4][0] = 0;
                break;
            case AutoCanBusType.eCBT_HW_TOYOTA_13_HARRIER:
                ToyotaMenuItemData[4][0] = 0;
                ToyotaMenuItemData[6][0] = 0;
                break;
            case AutoCanBusType.eCBT_HW_TOYOTA_21_Tacoma:
                ToyotaMenuItemData[6][0] = 0;
                break;
            case AutoCanBusType.CBT_HW_TOYOTA_21_Rav4:
                ToyotaMenuItemData[3][0] = 0;
                ToyotaMenuItemData[4][0] = 0;
                ToyotaMenuItemData[6][0] = 0;
                break;
            default:
                break;
        }
        return ToyotaMenuItemData;
    }

    private String getAirTemp_0x82(int data) {
        String tTemp = 0 + "℃";
        if (data == 0x00) {
            tTemp = 0 + "℃";
        } else if (data == 0x01) {
            tTemp = "LOW";
        } else if (data == 0xFF) {
            tTemp = "HI";
        } else {
            tTemp = (data * 0.5f - 40) + "℃";
        }
        return tTemp;
    }

    private String getAirTemp_0x37(int data) {
        String tTemp = 0 + getStr(R.string.Centigrade);
        if (data == 0xFE) {
            tTemp = "LOW";
        } else if (data == 0xFF) {
            tTemp = "HI";
        } else {
            if (temp_unit == 0){
                tTemp = data * 0.5f + getStr(R.string.Centigrade);
            }else{
                tTemp = data * 0.5f + getStr(R.string.Fahrenheit);
            }

        }
        return tTemp;
    }

    private int dealWindMode_0x82(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_UP;
            case 0x2:
                return MyContants.WM_PARALLEL;
            case 0x03:
                return MyContants.WM_UP_PARALLEL;
            case 0x04:
                return MyContants.WM_DOWN;
            case 0x05:
                return MyContants.WM_UP_DOWN;
            case 0x06:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x07:
                return MyContants.WM_UP_PARALLEL_DOWN;
        }
        return 0;
    }

    private int dealWindMode_0x82_Rear(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_DOWN;
            case 0x2:
                return MyContants.WM_PARALLEL;
            case 0x03:
                return MyContants.WM_PARALLEL_DOWN;
        }
        return 0;
    }

    private int rear_old_temp = 0;

    private void ReadAirInfo_0x37(byte[] pData, int size) {
        air_obj.setWindModeRight(dealWindMode(pData[2]));
        air_obj_rear.setRightTemp(getAirTemp_0x37(Util.get1byteToShort(pData[3])));

        //后排座位加热吹风
        air_obj_rear.rightChairWind(Util.getData(pData[4], 6,7));
        air_obj_rear.leftChairWind(Util.getData(pData[4], 4,5));
        air_obj_rear.rightChairHeat(Util.getData(pData[4], 2,3));
        air_obj_rear.leftChairHeat(Util.getData(pData[4], 0,1));

        if (Util.get2byteToInt(pData[3],pData[4]) != rear_old_temp
                && CanApp.air_show) {
            rear_old_temp = Util.get2byteToInt(pData[3],pData[4]);
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
            mAirView_rear.mIsRearUpdate = true;
            mAirView_rear.Refresh();

        } else if (CanApp.air_show) {
            if (mAirView_rear.getShow()) {
                mAirView_rear.HideMsg();
            }
            mAirView.mIsRearUpdate = false;
            mAirView.Refresh();
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    int rear_old_data2 = 0;
    int rear_old_data = 0;

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 6, 6));
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.rear(Util.getData(pData[3], 7, 7));    //Rear锁
        air_obj.AC(Util.getData(pData[3], 6, 6));
        air_obj.rearDisFog(Util.getData(pData[3], 5, 5));
        air_obj.maxFront(Util.getData(pData[3], 4, 4));

        if(Util.getData(pData[3],0) == 1){
            air_obj.cycleMode(3);
        }else {
            if (Util.getData(pData[3], 3, 3) == 1) {
                air_obj.cycleMode(1);
            } else {
                air_obj.cycleMode(2);
            }
        }

        air_obj.dual(Util.getData(pData[3], 2, 2));
        air_obj.setEcon(Util.getData(pData[3], 1, 1));
        air_obj.setLeftTemp(getAirTemp_0x82(Util.get1byteToShort(pData[4])));
        air_obj.setRightTemp(getAirTemp_0x82(Util.get1byteToShort(pData[5])));
        air_obj.windMode(dealWindMode_0x82(Util.getData(pData[6], 4, 6)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[6], 0, 3));
        air_obj_rear.autoMode(Util.getData(pData[2], 5, 5));
        air_obj_rear.airPower(Util.getData(pData[2], 4, 4));
        air_obj_rear.windMode(dealWindMode_0x82_Rear(pData[7]));
        air_obj_rear.windLevelMax(7);
        air_obj_rear.windLevel(pData[8]);
        air_obj_rear.setLeftTemp(getAirTemp_0x82(Util.get1byteToShort(pData[9])));
        Log.i("air_test","CanApp.air_show = " + CanApp.air_show + "rear windLevel = " + air_obj_rear.getWind_level() + " power = " + air_obj_rear.getPowerFlag()
                + " " + air_obj.getPowerFlag() + " " +  air_obj.getWind_level());
        if ((air_obj_rear.getWind_level() > 0 || air_obj_rear.getPowerFlag() > 0)
                && (Util.getData(pData[2], 5, 5) != rear_old_data2
                || Util.get3byteToInt(pData[7], pData[8], pData[9]) != rear_old_data)
                && CanApp.air_show) {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
            rear_old_data2 = Util.getData(pData[2], 5, 5);
            rear_old_data = Util.get3byteToInt(pData[7], pData[8], pData[9]);
            mAirView_rear.mIsRearUpdate = true;
            mAirView_rear.Refresh();

        } else if ((air_obj.getPowerFlag() > 0 || air_obj.getWind_level() >= 0)
                && CanApp.air_show) {
            if (mAirView_rear.getShow()) {
                mAirView_rear.HideMsg();
            }
            mAirView.mIsRearUpdate = false;
            mAirView.Refresh();
        }
    }

    private void ReadDoorInfo(byte[] pData, int size) {
        if (mDoorArray[6] != pData[6]) {
            mCanbusData.m_bIG = pData[7];
            mDoorView.mFront = Util.getData(pData[6], 2, 2);
            mDoorView.mRear = Util.getData(pData[6], 3, 3);
            mDoorView.mFrontLeft = Util.getData(pData[6], 6, 6);
            mDoorView.mFrontRight = Util.getData(pData[6], 7, 7);
            mDoorView.mRearLeft = Util.getData(pData[6], 4, 4);
            mDoorView.mRearRight = Util.getData(pData[6], 5, 5);

            int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                    + mDoorView.mFrontLeft + mDoorView.mFrontRight
                    + mDoorView.mRearLeft + mDoorView.mRearRight;
            if (nIsHasOneOpen == 0) {
                mDoorView.HideMsg();
            } else {
                mDoorView.RefreshWithoutTimeout();
            }
        } else {
            if (mDoorView.getShow()) {
                mDoorView.HideMsg();
            }
        }

        for (int i = 0; i < size; i++) {
            mDoorArray[i] = pData[i];
        }
    }

    private int GetRadarLevel(int data, int level) {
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
                } else {
                    level_temp = 8;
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
                } else {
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

    private void ReadRadarRearInfo(byte[] pData, int size) {

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_NOAH
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_CROSS
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_CROSS){
            mRadarView.mRearMidLeft = GetRadarLevel(pData[3],5);
            mRadarView.mRearMidRight = GetRadarLevel(pData[4],5);
            mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[3],5);
            mRadarVedioView.mRearMidRight = GetRadarLevel(pData[4],5);
        }else {
            mRadarView.mRearMidLeft = GetRadarLevel(pData[3],4);
            mRadarView.mRearMidRight = GetRadarLevel(pData[4],4);
            mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[3],4);
            mRadarVedioView.mRearMidRight = GetRadarLevel(pData[4],4);
        }

        mRadarView.mRearLeft = GetRadarLevel(pData[2],4);
        mRadarView.mRearRight = GetRadarLevel(pData[5],4);
        mRadarVedioView.mRearLeft = GetRadarLevel(pData[2],4);
        mRadarVedioView.mRearRight = GetRadarLevel(pData[5],4);
        mRadarView.mFrontLeft = GetRadarLevel(pData[6],4);
        mRadarView.mFrontMidLeft = GetRadarLevel(pData[7],4);
        mRadarView.mFrontMidRight = GetRadarLevel(pData[8],4);
        mRadarView.mFrontRight = GetRadarLevel(pData[9],4);
        mRadarVedioView.mFrontLeft = GetRadarLevel(pData[6],4);
        mRadarVedioView.mFrontMidLeft = GetRadarLevel(pData[7],4);
        mRadarVedioView.mFrontMidRight = GetRadarLevel(pData[8],4);
        mRadarVedioView.mFrontRight = GetRadarLevel(pData[9],4);


        //售后问题 屏蔽 不然会导致无法弹窗
//        mbackCarStatus = pData[12];
        if (Util.getData(pData[12],0,7) == 1) {
            if (mbackCarStatus == START) {
                if (mRadarVedioView.getShow()) {
                    mRadarVedioView.RefreshUpdata();
                }
            } else {
                if (mRadarView.getShow()) {
                    mRadarView.RefreshUpdata();
                }
            }
        }
    }

    private void ReadPowerInfo(byte[] pData, int size) {
        /*
         * if (Util.getData(pData[2], 7) == 0x01) {// 是否为油电混合
         * ToyotaMenuItemData[2][0] = R.drawable.can_power_n; } else {
         * ToyotaMenuItemData[2][0] = 0; }
         */
        mCanbusData.mBattery = Util.getData(pData[2], 0, 3);
        mCanbusData.mMotorToBattery = Util.getData(pData[3], 0);
        mCanbusData.mMotorToWheel = Util.getData(pData[3], 1);
        mCanbusData.mEngineToMotor = Util.getData(pData[3], 2);
        mCanbusData.mEngineToWheel = Util.getData(pData[3], 3);
        mCanbusData.mBatteryToMotor = Util.getData(pData[3], 4);
        mCanbusData.mWheelToMotor = Util.getData(pData[3], 5);
        mCanbusData.mBatteryToMotorWheel = Util.getData(pData[3],6);
        mCanbusData.mMotorWheelToBattery = Util.getData(pData[3],7);
    }

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList_0x01 = new ArrayList<ISettingItem>();
    IMenuItem menuSetting_0x01 = new MenuItem();
    ArrayList<ISettingItem> settingList_0x02 = new ArrayList<ISettingItem>();
    IMenuItem menuSetting_0x02 = new MenuItem();
    ArrayList<ISettingItem> settingList_0x03 = new ArrayList<ISettingItem>();
    IMenuItem menuSetting_0x03 = new MenuItem();
    ArrayList<ISettingItem> settingList_other = new ArrayList<ISettingItem>();
    IMenuItem menuSetting_other = new MenuItem();

    ISettingItem item_lang = new SettingItem();

    ISettingItem item_0x0101 = new SettingItem();
    ISettingItem item_0x0102 = new SettingItem();
    ISettingItem item_0x0103 = new SettingItem();
    ISettingItem item_0x0104 = new SettingItem();
    ISettingItem item_0x0105 = new SettingItem();
    ISettingItem item_0x0106 = new SettingItem();
    ISettingItem item_0x0107 = new SettingItem();
    ISettingItem item_0x0108 = new SettingItem();
    ISettingItem item_0x0109 = new SettingItem();
    ISettingItem item_0x010A1 = new SettingItem();
    ISettingItem item_0x010A2 = new SettingItem();
    ISettingItem item_0x010B = new SettingItem();
    ISettingItem item_0x010C = new SettingItem();
    ISettingItem item_0x010D = new SettingItem();
    ISettingItem item_0x010E = new SettingItem();
    ISettingItem item_0x010F = new SettingItem();
    ISettingItem item_0x0110 = new SettingItem();
    ISettingItem item_0x0111 = new SettingItem();
    ISettingItem item_0x0112 = new SettingItem();
    ISettingItem item_0x0113 = new SettingItem();
    ISettingItem item_0x0114 = new SettingItem();
    ISettingItem item_0x0115 = new SettingItem();
    ISettingItem item_0x0201 = new SettingItem();
    ISettingItem item_0x0202 = new SettingItem();
    ISettingItem item_0x0203 = new SettingItem();
    ISettingItem item_0x0204 = new SettingItem();
    ISettingItem item_0x0205 = new SettingItem();
    ISettingItem item_0x0206 = new SettingItem();
    ISettingItem item_0x0207 = new SettingItem();
    ISettingItem item_0x0301 = new SettingItem();
    ISettingItem item_0x0302 = new SettingItem();
    ISettingItem item_0x0303 = new SettingItem();
    ISettingItem item_0x0304 = new SettingItem();
    ISettingItem item_0x0305 = new SettingItem();
    ISettingItem item_0x0306 = new SettingItem();
    ISettingItem item_0x9A00 = new SettingItem(); //语言设置

    ISettingItem itemAirType = new SettingItem(); //空调面板设置指令

    private void initSetting() {
        String[][] str_lang = {
                {getStr(R.string.HDF1_EN), getStr(R.string.Chinese), getStr(R.string.ChineseTW),getStr(R.string.French),getStr(R.string.Spanish),getStr(R.string.Portuguese)
                        ,getStr(R.string.raise_language_arabic),getStr(R.string.Turkish),getStr(R.string.korean),getStr(R.string.Russian),getStr(R.string.tailand)
                        ,getStr(R.string.viet),getStr(R.string.Indonesian),getStr(R.string.Malaysian)},
                {"029A0101", "029A0102", "029A0103","029A0105","029A0107","029A0109","029A010F","029A0110","029A0111","029A0112","029A0113","029A011E"
                        ,"029A012A","029A012B"}
        };
        item_lang.setItemDialogStr(str_lang);
        item_lang.setItemTitle(getStr(R.string.djgm_Language));

        String[][] str_0x0101 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A010100", "036A010101"}
        };
        item_0x0101.setItemDialogStr(str_0x0101);
        item_0x0101.setItemTitle(getStr(R.string.hw_gm_auto_lock));
        String[][] str_0x0102 = {
                {getStr(R.string.hw_toyota_sub_alldoors), getStr(
                        R.string.hw_toyota_sub_diver_door_only)},
                {"036A010200", "036A010201"}
        };
        item_0x0102.setItemDialogStr(str_0x0102);
        item_0x0102.setItemTitle(getStr(R.string.hw_toyota_IntelligentUnlock));
        String[][] str_0x0103 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A010300", "036A010301"}
        };
        item_0x0103.setItemDialogStr(str_0x0103);
        item_0x0103.setItemTitle(getStr(R.string.hw_toyota_Dirver_Door_Link_Unlock));
        String[][] str_0x0104 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A010400", "036A010401"}
        };
        item_0x0104.setItemDialogStr(str_0x0104);
        item_0x0104.setItemTitle(getStr(R.string.hw_toyota_AutoUNLock_By_Shirt_From_P));
        String[][] str_0x0105 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A010500", "036A010501"}
        };
        item_0x0105.setItemDialogStr(str_0x0105);
        item_0x0105.setItemTitle(getStr(R.string.hw_toyota_AutoLock_By_Shirt_From_P));
        String[][] str_0x0106 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A010600", "036A010601"}
        };
        item_0x0106.setItemDialogStr(str_0x0106);
        item_0x0106.setItemTitle(getStr(R.string.hw_toyota_AutoKey_Link_HVAC));
        String[][] str_0x0107 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A010700", "036A010701"}
        };
        item_0x0107.setItemDialogStr(str_0x0107);
        item_0x0107.setItemTitle(getStr(R.string.hw_toyota_AutoKey_Link_Cycle));
        String[][] str_0x0108 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A010800", "036A010801"}
        };
        item_0x0108.setItemDialogStr(str_0x0108);
        item_0x0108.setItemTitle(getStr(R.string.hw_toyota_DisPlay_Off));
        String[][] str_0x0109 = {
                {"1", "2", "3", "4", "5"},
                {"036A010901", "036A010902", "036A010903", "036A010904", "036A010905"}
        };
        item_0x0109.setItemDialogStr(str_0x0109);
        item_0x0109.setItemTitle(getStr(R.string.hw_toyota_Volomue_Rader_DisPlay_Off));
        String[][] str_0x010A1 = {
                {"1", "2"},
                {"", ""}
        };
        item_0x010A1.setItemDialogStr(str_0x010A1);
        item_0x010A1.setItemTitle(getStr(R.string.hw_toyota_sub_f_rader));
        item_0x010A1.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);
        String[][] str_0x010A2 = {
                {"1", "2"},
                {"", ""}
        };
        item_0x010A2.setItemDialogStr(str_0x010A2);
        item_0x010A2.setItemTitle(getStr(R.string.hw_toyota_sub_b_rader));
        item_0x010A2.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

        String[][] str_0x010B = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"036A010B00", "036A010B01"}
        };
        item_0x010B.setItemDialogStr(str_0x010B);
        item_0x010B.setItemTitle(getStr(R.string.hw_chAn_day_light));

        String[][] str_0x010C = {
                {"-2", "-1", "0", "1", "2"},
                {"036A010C00", "036A010C01", "036A010C02", "036A010C03", "036A010C04"}
        };
        item_0x010C.setItemDialogStr(str_0x010C);
        item_0x010C.setItemTitle(getStr(R.string.left_front_seat_temp_auto));

        String[][] str_0x010D = {
                {"-2", "-1", "0", "1", "2"},
                {"036A010D00", "036A010D01", "036A010D02", "036A010D03", "036A010D04"}
        };
        item_0x010D.setItemDialogStr(str_0x010D);
        item_0x010D.setItemTitle(getStr(R.string.right_front_seat_temp_auto));

        String[][] str_0x010E = {
                {"-3", "-2", "-1", "0", "1", "2", "3"},
                {"036A010E00", "036A010E01", "036A010E02", "036A010E03",
                        "036A010E04", "036A010E05", "036A010E06"}
        };
        item_0x010E.setItemDialogStr(str_0x010E);
        item_0x010E.setItemTitle(getStr(R.string.smoke_sensor_sensitivity));

        String[][] str_0x010F = {
                {getStr(R.string.hw_gm_close), getStr(R.string.Tilt_only),
                        getStr(R.string.Expansion_only), getStr(R.string.Tilt_And_Expansion)},
                {"036A010F00", "036A010F01", "036A010F02", "036A010F03"}
        };
        item_0x010F.setItemDialogStr(str_0x010F);
        item_0x010F.setItemTitle(getStr(R.string.steering_stem));

        String[][] str_0x0110 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.str_part), getStr(R.string.JeepAllStart)},
                {"036A011000", "036A011001", "036A011002"}
        };
        item_0x0110.setItemDialogStr(str_0x0110);
        item_0x0110.setItemTitle(getStr(R.string.left_heat_stem));

        String[][] strArray0111 = {
                {getStr(R.string.close), getStr(R.string.open)},
                {"036A011100", "036A011101"}
        };
        item_0x0111.setItemDialogStr(strArray0111);
        String strTitle0111 = "ACC " + getStr(R.string.jeep_custom);
        item_0x0111.setItemTitle(strTitle0111);

        String[][] strArray0112 = {
                {getStr(R.string.close), getStr(R.string.OnWhileStopped),getStr(R.string.open)},
                {"036A011200", "036A011201", "036A011202"}
        };
        item_0x0112.setItemDialogStr(strArray0112);
        item_0x0112.setItemTitle(getStr(R.string.str_vehicle_advice));

        String[][] strArray0113 = {
                {getStr(R.string.GMLeftHand), getStr(R.string.GMRightHand)},
                {"036A011300", "036A011301", "036A011302"}
        };
        item_0x0113.setItemDialogStr(strArray0113);
        item_0x0113.setItemTitle(getStr(R.string.car_left_right_rudder_set));

        String[][] strArray0114 = {
                {getStr(R.string.mpgUS), getStr(R.string.kmL),getStr(R.string.L100km),getStr(R.string.mpgUK)},
                {"036A011400", "036A011401", "036A011402","036A011403"}
        };
        item_0x0114.setItemDialogStr(strArray0114);
        item_0x0114.setItemTitle(getStr(R.string.Peugeot_OilUnit));

        String[][] strArray0115 = {
                {getStr(R.string.hw_ford_temp_c), getStr(R.string.hw_ford_temp_f)},
                {"036A011500", "036A011501"}
        };
        item_0x0115.setItemDialogStr(strArray0115);
        item_0x0115.setItemTitle(getStr(R.string.Peugeot_TempUnit));

        String[][] str_0x0201 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A020100", "036A020101"}
        };
        item_0x0201.setItemDialogStr(str_0x0201);
        item_0x0201.setItemTitle(getStr(R.string.hw_toyota_Lock_Emergency_Lights_On));
        String[][] str_0x0202 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A020200", "036A020201"}
        };
        item_0x0202.setItemDialogStr(str_0x0202);
        item_0x0202.setItemTitle(getStr(R.string.hw_toyota_Intellingent_Lock));
        String[][] str_0x0203 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A020300", "036A020301"}
        };
        item_0x0203.setItemDialogStr(str_0x0203);
        item_0x0203.setItemTitle(getStr(R.string.hw_toyota_Key_2_Press_Unlock));
        String[][] str_0x0204 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A020400", "036A020401"}
        };
        item_0x0204.setItemDialogStr(str_0x0204);
        item_0x0204.setItemTitle(getStr(R.string.hw_toyota_Remote_2_Press_Unlock));

        String[][] str_0x0205 = {
                {"0","1","2","3","4","5","6","7"},
                {"036A020500","036A020501","036A020502","036A020503"
                        ,"036A020504","036A020505","036A020506","036A020507"}
        };
        item_0x0205.setItemDialogStr(str_0x0205);
        item_0x0205.setItemTitle(getStr(R.string.str_lock_unlock_feedback_volume));

        String[][] str_0x0206 = {
                {getStr(R.string.OFF),"30"+getStr(R.string.bnr_jp_sec),"60"+getStr(R.string.bnr_jp_sec),"120"+getStr(R.string.bnr_jp_sec)},
                {"036A020600","036A020601","036A020602","036A020603"}
        };
        item_0x0206.setItemDialogStr(str_0x0206);
        item_0x0206.setItemTitle(getStr(R.string.E_AutoRelock));

        String[][] str_0x0207 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"036A020700", "036A020701"}
        };
        item_0x0207.setItemDialogStr(str_0x0207);
        item_0x0207.setItemTitle(getStr(R.string.door_open_wireless_lock));


        String[][] str_0x0301 = {
                {getStr(R.string.hw_toyota_sub_lever1), getStr(R.string.hw_toyota_sub_lever2),
                        getStr(R.string.hw_toyota_sub_lever3), getStr(
                        R.string.hw_toyota_sub_lever4), getStr(R.string.hw_toyota_sub_lever5)},
                {"036A030100", "036A030101", "036A030102", "036A030103", "036A030104"}
        };

        item_0x0301.setItemDialogStr(str_0x0301);
        item_0x0301.setItemTitle(getStr(R.string.hw_toyota_Headlamps_ON_Sensitivity));
        String[][] str_0x0302 = {
                {getStr(R.string.hw_toyota_sub_invalid), getStr(R.string.hw_toyota_sub_five_m),
                        getStr(R.string.hw_toyota_sub_fifteen_m), getStr(
                        R.string.hw_toyota_sub_thirty_m)},
                {"036A030200", "036A030201", "036A030202", "036A030203"}
        };
        item_0x0302.setItemDialogStr(str_0x0302);
        item_0x0302.setItemTitle(getStr(R.string.hw_toyota_Interior_Light_Off_Time));

        String[][] str_0x0303 = {
                {getStr(R.string.hw_toyota_sub_invalid), getStr(R.string.hw_toyota_sub_five_m),
                        getStr(R.string.hw_toyota_sub_fifteen_m), getStr(
                        R.string.hw_toyota_sub_thirty_m)},
                {"036A030300", "036A030301", "036A030302", "036A030303"}
        };
        item_0x0303.setItemDialogStr(str_0x0303);
        item_0x0303.setItemTitle(getStr(R.string.hw_toyota_Exterior_Light_Off_Time));

        String[][] str_0x0304 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.Low), getStr(R.string.Middle),
                getStr(R.string.High)},
                {"036A030400","036A030401","036A030402","036A030403",}
        };
        item_0x0304.setItemTitle(getStr(R.string.changan_enlight_brightness));
        item_0x0304.setItemDialogStr(str_0x0304);

        String[][] str_0x0305 = {
                {getStr(R.string.golf_white), getStr(R.string.str_beige), getStr(R.string.yellow),
                        getStr(R.string.orange), getStr(R.string.red), getStr(R.string.str_magenta),
                        getStr(R.string.pink), getStr(R.string.purple), getStr(R.string.str_blue_purple),
                        getStr(R.string.blue), getStr(R.string.light_blue), getStr(R.string.str_turquoise),
                        getStr(R.string.green),getStr(R.string.str_light_green)},
                {"036A030500","036A030501","036A030502","036A030503",
                "036A030504", "036A030505", "036A030506","036A030507",
                "036A030508", "036A030509", "036A03050A","036A03050B",
                "036A03050C", "036A03050D"},
        };
        item_0x0305.setItemTitle(getStr(R.string.AmbientLightColor));
        item_0x0305.setItemDialogStr(str_0x0305);

        String[][] str_0x0306 = {
                {getStr(R.string.OFF),"30"+getStr(R.string.bnr_jp_sec),"60"+getStr(R.string.bnr_jp_sec),"90"+getStr(R.string.bnr_jp_sec)},
                {"036A030600","036A030601","036A030602","036A030603"}
        };
        item_0x0306.setItemTitle(getStr(R.string.auto_headlight_off_time));
        item_0x0306.setItemDialogStr(str_0x0306);

        String[][] str_0x9A00 = {
                {getStr(R.string.English), getStr(R.string.Chinese),
                        getStr(R.string.ChineseTW),getStr(R.string.French),getStr(R.string.Spanish),
                        getStr(R.string.Portuguese),getStr(R.string.raise_language_arabic),getStr(R.string.Turkish),getStr(R.string.korean),getStr(R.string.Russian),
                        getStr(R.string.tailand),getStr(R.string.viet),getStr(R.string.Indonesian),
                        getStr(R.string.Malaysian)},
                {"029A0101", "029A0102", "029A0103", "029A0105", "029A0107", "029A0109"
                        , "029A010F", "029A0110","029A0111","029A0112", "029A0113", "029A011E", "029A012A", "029A012B"}
        };
        item_0x9A00.setItemDialogStr(str_0x9A00);
        item_0x9A00.setItemTitle(getStr(R.string.HDF1_Language));

        String[][] strAirType = {
                {getStr(R.string.str_horizontal_panel) + "1", getStr(R.string.str_vertical_panel) + "1"},
                {"022A0100", "022A0200"}
        };
        itemAirType.setItemTitle(getStr(R.string.hw_bk_set_airpanel));
        itemAirType.setItemDialogStr(strAirType);

        settingList_0x01.clear();
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0101);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0102);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0103);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0104);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0105);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0106);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0107);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0108);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0109);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_AVALON
        ||CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_15_17_Avalon
        || CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_19_Present_Avalon) {
            settingList_0x01.clear();
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0101);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0102);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0103);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0104);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0105);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0106);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0107);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_CAMRY_POWER
        || CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_19_Corolla) {
            settingList_0x01.clear();
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0101);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0102);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0103);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0104);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0105);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0106);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0107);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_18ES200_CD) {
            settingList_0x01.clear();
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0101);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0102);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0103);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0104);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0105);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0106);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0107);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x010B);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x010C);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x010D);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x010E);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x010F);
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_21SIENNA || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_21_Sienna
                || CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_10_11_Camry
        || isHARRIER() ){
            settingList_0x01.clear();
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0101);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0102); //智能自动解锁
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0103); //车门联动
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0104); //自动解锁
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0105); //自动落锁
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0106); //空调与Auto联动
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0107); //内外循环 8 显示关闭雷达  9 警报声音
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0108);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0109);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x010B);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x9A00);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_NOAH
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_CROSS ) {
            settingList_0x01.clear();
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0111);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0112);
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_CROSS
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_HIWORD
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_HIWORD) {
            settingList_0x01.clear();
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_GRANVRA
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_VELOZ
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_21_FORTUNER
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_INNOVA
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_17_FORTUNER
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_13_VELLFIRE ){
            settingList_0x01.clear();
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x9A00);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0101);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0103);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0104);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0105);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0106);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0107);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0108);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0110);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0112);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_21_Tacoma) {
            settingList_0x01.clear();
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0101);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0105);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0103);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0104);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0106);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0107);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x010B);

        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_16_Prius_V) {
            settingList_0x01.clear();
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0101);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0102);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0103);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0104);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0105);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0106);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0107);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0112);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_21_Present_Sienna) {
            settingList_0x01.clear();
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0101);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0102);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0103);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0104);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0105);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0106);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0107);
        }

        if( isHARRIER() ){
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0110 );
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_23_YARIS_SOUTHEAST){
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0110);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0111);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0112);
        }

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_06_REIZ_Keep
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_06_REIZ_Change
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09_18ES_H
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09_18ES_L
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09ES350){
            settingList_0x01 = addToSettingItem(settingList_0x01, itemAirType);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_lang);
        }

        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x010A1);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x010A2);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0113);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0114);
        settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0115);

        settingList_0x02.clear();
        settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0201);
        settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0202);
        settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0203);
        settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0204);
        settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0205);
        settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0206);
        settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0207);

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_AVALON
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_18ES200_CD
                ||CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_15_17_Avalon
                || CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_19_Present_Avalon) {
            settingList_0x02.clear();
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0201);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0202);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0204);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0205);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_CAMRY_POWER
                || CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_19_Corolla) {
            settingList_0x02.clear();
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0201);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0203);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0204);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0205);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_21SIENNA || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_21_Sienna
                || CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_10_11_Camry
                || isHARRIER() ){
            settingList_0x02.clear();
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0201);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0202);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0203);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_NOAH
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_CROSS){
            settingList_0x02.clear();
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0201);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0202);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0205);
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_CROSS
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_HIWORD
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_HIWORD) {
            settingList_0x02.clear();
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_GRANVRA
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_VELOZ
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_21_FORTUNER
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_INNOVA
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_17_FORTUNER
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_13_VELLFIRE ){
            settingList_0x02.clear();
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0201);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0202);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0203);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0204);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0205);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_21_Tacoma) {
            settingList_0x02.clear();
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0203);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0204);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0207);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0202);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0206);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0201);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0205);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_16_Prius_V) {
            settingList_0x02.clear();
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0201);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0202);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0203);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0204);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0205);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0206);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0207);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_21_Present_Sienna) {
            settingList_0x02.clear();
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0201);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0202);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0203);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0206);
            settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0207);
        }

        settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0206);
        settingList_0x02 = addToSettingItem(settingList_0x02, item_0x0207);

        settingList_0x03.clear();
        settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0301);
        settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0302);
        settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0303);
        settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0304);
        settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0305);
        settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0306);

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_23_YARIS
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_23_YARIS_SOUTHEAST) {
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0304);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0305);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_CAMRY_POWER
                || CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_19_Corolla) {
            settingList_0x03.clear();
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0301);
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0302);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_HIWORD
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_HIWORD
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_CROSS){
            settingList_0x03.clear();
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_GRANVRA
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_VELOZ
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_21_FORTUNER
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_INNOVA
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_17_FORTUNER
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_13_VELLFIRE ){
            settingList_0x03.clear();
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0301);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_21_Tacoma) {
            settingList_0x03.clear();
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0301);
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0302);
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0303);
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0306);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_16_Prius_V) {
            settingList_0x03.clear();
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0301);
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0302);
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0303);
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0306);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_21_Present_Sienna) {
            settingList_0x03.clear();
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0301);
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0302);
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0303);
            settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0306);
        }

        settingList_0x03 = addToSettingItem(settingList_0x03, item_0x0306);

        settingList_other.clear();
        settingList_other = addToSettingItem(settingList_other, item_0x9A00);

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09_18ES_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09_18ES_L
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09ES350
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09ES350_CD){
            settingList_0x01.clear();
            settingList_0x02.clear();
            settingList_0x03.clear();
            settingList_other.clear();
            settingList_0x01 = addToSettingItem(settingList_0x01, itemAirType);
            settingList_0x01 = addToSettingItem(settingList_0x01, item_lang);
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_19_RAVA4 || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_19_COROllA){
            settingList_0x01 = addToSettingItem(settingList_0x01, item_0x0112);
        }

        menuSetting_0x01.setMenuTitle(getStr(R.string.hw_car_infor));
        menuSetting_0x01.setSettingItem(settingList_0x01);
        menuSetting_0x02.setMenuTitle(getStr(R.string.remote_control_settings));
        menuSetting_0x02.setSettingItem(settingList_0x02);
        menuSetting_0x03.setMenuTitle(getStr(R.string.lights_control_settings));
        menuSetting_0x03.setSettingItem(settingList_0x03);
        menuSetting_other.setMenuTitle(getStr(R.string.CarLanguage));
        menuSetting_other.setSettingItem(settingList_other);

        allMenu = addToMenu(allMenu, menuSetting_0x01);
        allMenu = addToMenu(allMenu, menuSetting_0x02);
        allMenu = addToMenu(allMenu, menuSetting_0x03);
        allMenu = addToMenu(allMenu, menuSetting_other);

    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.djgm_Language))) {
            iSettingItem.setItemIndex(which);
        }else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_toyota_sub_f_rader))){
            sendStringCmd("036A010A01");
        }else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_toyota_sub_b_rader))){
            sendStringCmd("036A010A02");
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 1);
    }

    private void ReadSettingInfo(byte[] pData, int size) {
        item_0x0108.setItemIndex(Util.getData(pData[2], 7, 7));
        item_0x0109.setItemIndex(Util.getData(pData[2], 4, 6) - 1);
        item_0x010A1.setShowValue(Util.getData(pData[2], 2, 3)+getStr(R.string.hw_gm_ge));
        item_0x010A2.setShowValue(Util.getData(pData[2], 0, 1)+getStr(R.string.hw_gm_ge));
        item_0x0101.setItemIndex(Util.getData(pData[3], 6, 6));
        item_0x0102.setItemIndex(Util.getData(pData[3], 5, 5));
        item_0x0103.setItemIndex(Util.getData(pData[3], 4, 4));
        item_0x0104.setItemIndex(Util.getData(pData[3], 3, 3));
        item_0x0105.setItemIndex(Util.getData(pData[3], 2, 2));
        item_0x0106.setItemIndex(Util.getData(pData[3], 1, 1));
        item_0x0107.setItemIndex(Util.getData(pData[3], 0, 0));
        item_0x010B.setItemIndex(Util.getData(pData[5], 7));
        item_0x010C.setItemIndex(Util.getData(pData[6], 5, 7));
        item_0x010D.setItemIndex(Util.getData(pData[6], 2, 4));
        item_0x010E.setItemIndex(Util.getData(pData[4], 1, 3));
        item_0x010F.setItemIndex(Util.getData(pData[6], 0, 1));
        item_0x0201.setItemIndex(Util.getData(pData[4], 7, 7));
        item_0x0204.setItemIndex(Util.getData(pData[4], 6, 6));
        item_0x0202.setItemIndex(Util.getData(pData[4], 5, 5));
        item_0x0203.setItemIndex(Util.getData(pData[4], 4, 4));
        item_0x0303.setItemIndex(Util.getData(pData[5], 5, 6));
        item_0x0302.setItemIndex(Util.getData(pData[5], 3, 4));
        item_0x0301.setItemIndex(Util.getData(pData[5], 0, 2));
        item_0x0110.setItemIndex(Util.getData(pData[8], 6, 7));
        item_0x0111.setItemIndex(Util.getData(pData[8], 3, 3));
        item_0x0112.setItemIndex(Util.getData(pData[8], 4, 5));
        item_0x0113.setItemIndex(Util.getData(pData[8], 2, 2));
        item_0x0207.setItemIndex(Util.getData(pData[4],0));
        //不确定是否会越界
        try{
            item_0x0205.setItemIndex(Util.get1byteToShort(pData[7]));
            item_0x0304.setItemIndex(Util.getData(pData[9],4,7));
            item_0x0305.setItemIndex(Util.getData(pData[9],0,3));
            item_0x0206.setItemIndex(Util.getData(pData[10],2,3));
            item_0x0306.setItemIndex(Util.getData(pData[10],0,1));
        }catch (Exception e){
            Log.i(TAG,"Exception msg "+e.getMessage());
        }


        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[0]);
    }

    private void ReadOilInfo(byte[] pData, int size) {
        float dIndex;
        switch (pData[1]) {
            case 0x13: {
                mCanbusData.m_fAveSpeed = GetTheSpeed(pData[10], pData[11]);
                mCanbusData.m_ElapsedTime = Util.get2byteToInt(pData[8], pData[9]);

                mCanbusData.m_CruisingRange = Util
                        .get2byteToInt(pData[4], pData[5]);
                mCanbusData.m_fBestOil = Util.get2byteToInt(pData[6], pData[7]);
                mCanbusData.m_CurrentCousum = Util.get2byteToInt(pData[2], pData[3]) / 10;

                mCanbusData.m_unitType = pData[13];
                mCanbusData.m_n15Unit = pData[12];
                mCanbusData.m_unit = pData[12];
            }
            break;
            case 0x16: {
                mCanbusData.m_n15Unit = pData[14];
                mCanbusData.m_unit = pData[14];
                mCanbusData.m_fCurOil = GetTheOil(pData[2], pData[3]);
                mCanbusData.m_fTrip1Oil = GetTheOil(pData[4], pData[5]);
                mCanbusData.m_fTrip2Oil = GetTheOil(pData[6], pData[7]);
                mCanbusData.m_fTrip3Oil = GetTheOil(pData[8], pData[9]);
                mCanbusData.m_fTrip4Oil = GetTheOil(pData[10], pData[11]);
                mCanbusData.m_fTrip5Oil = GetTheOil(pData[12], pData[13]);

            }
            break;
            case 0x17: {
                mCanbusData.m_n15Unit = pData[62];
                mCanbusData.m_unit = pData[62];
                mCanbusData.m_fOilMinute30 = GetTheOil(pData[60], pData[61]);
                mCanbusData.m_fOilMinute29 = GetTheOil(pData[58], pData[59]);
                mCanbusData.m_fOilMinute28 = GetTheOil(pData[56], pData[57]);
                mCanbusData.m_fOilMinute27 = GetTheOil(pData[54], pData[55]);
                mCanbusData.m_fOilMinute26 = GetTheOil(pData[52], pData[53]);
                mCanbusData.m_fOilMinute25 = GetTheOil(pData[50], pData[51]);
                mCanbusData.m_fOilMinute24 = GetTheOil(pData[48], pData[49]);
                mCanbusData.m_fOilMinute23 = GetTheOil(pData[46], pData[47]);
                mCanbusData.m_fOilMinute22 = GetTheOil(pData[44], pData[45]);
                mCanbusData.m_fOilMinute21 = GetTheOil(pData[42], pData[43]);
                mCanbusData.m_fOilMinute20 = GetTheOil(pData[40], pData[41]);
                mCanbusData.m_fOilMinute19 = GetTheOil(pData[38], pData[39]);
                mCanbusData.m_fOilMinute18 = GetTheOil(pData[36], pData[37]);
                mCanbusData.m_fOilMinute17 = GetTheOil(pData[34], pData[35]);
                mCanbusData.m_fOilMinute16 = GetTheOil(pData[32], pData[33]);
                mCanbusData.m_fOilMinute15 = GetTheOil(pData[30], pData[31]);
                mCanbusData.m_fOilMinute14 = GetTheOil(pData[28], pData[29]);
                mCanbusData.m_fOilMinute13 = GetTheOil(pData[26], pData[27]);
                mCanbusData.m_fOilMinute12 = GetTheOil(pData[24], pData[25]);
                mCanbusData.m_fOilMinute11 = GetTheOil(pData[22], pData[23]);
                mCanbusData.m_fOilMinute10 = GetTheOil(pData[20], pData[21]);
                mCanbusData.m_fOilMinute9 = GetTheOil(pData[18], pData[19]);
                mCanbusData.m_fOilMinute8 = GetTheOil(pData[16], pData[17]);
                mCanbusData.m_fOilMinute7 = GetTheOil(pData[14], pData[15]);
                mCanbusData.m_fOilMinute6 = GetTheOil(pData[12], pData[13]);
                mCanbusData.m_fOilMinute5 = GetTheOil(pData[10], pData[11]);
                mCanbusData.m_fOilMinute4 = GetTheOil(pData[8], pData[9]);
                mCanbusData.m_fOilMinute3 = GetTheOil(pData[6], pData[7]);
                mCanbusData.m_fOilMinute2 = GetTheOil(pData[4], pData[5]);
                mCanbusData.m_fOilMinute1 = GetTheOil(pData[2], pData[3]);
            }
            break;
        }
        //油耗单位
        item_0x0114.setItemIndex(mCanbusData.m_unit);
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[0]);

        mCanbusData.setRefreshType(CanBaseData.CanOilType);
    }

    private int mtemp = -1;

    private void ReadCarStateInfo(byte[] pData, int size) {
        boolean needNotifyUI = false;
        if ((Util.getData(pData[2], 7) == 1 && !mIsMute)) {
            //处于SOS需要静音且当前未静音，或者需要解除静音且当前已静音时
            PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
        }

        if (mDataTemp[0] != pData[2]) {
            mDataTemp[0] = pData[2];
            // 手刹
            mCanbusData.mHaveRadar = Util.getData(pData[2], 5) == 1 ? true
                    : false;
            if (mtemp != Util.getData(pData[2], 3)) {
                mtemp = Util.getData(pData[2], 3);
                if (mtemp == 1) {
                    mCanbusData.bHandBrake = R.string.ODB_Isdown;
                } else {
                    mCanbusData.bHandBrake = R.string.ODB_Notdown;
                }
                needNotifyUI = true;
                updateItemOBDData(mCanbusData.mItemOBDDatas,
                        R.string.ODB_Handbrake, R.drawable.odb_handbrake,
                        (mtemp == 1 ? false : true), mCanbusData.bHandBrake);

            }

            mCanbusData.mIllState = (byte) Util.getData(pData[2], 1);
            mCanbusData.mAccState = (byte) Util.getData(pData[2], 0);

            if (Util.getData(pData[2], 7) != mCanbusData.mMuteState) {
                mCanbusData.mMuteState = (byte) Util.getData(pData[2], 7);
            }
        }
    }

    private void ReadCarDriveInfo(byte[] pData, int size) {
        if (CanApp.GetInstance().getCarCompany() == AutoCanBusType.XP) {
            // 总里程
            if (mCanbusData.dwTotalMileage != (int) (((Util
                    .get1byteToShort(pData[3])) << 16)
                    | (Util.get1byteToShort(pData[4]) << 8) | (Util
                    .get1byteToShort(pData[5])))) {
                mCanbusData.dwTotalMileage = (int) (((Util
                        .get1byteToShort(pData[3])) << 16)
                        | (Util.get1byteToShort(pData[4]) << 8) | (Util
                        .get1byteToShort(pData[5])));
            }
            // TRIP A
            if (mCanbusData.dwTrip_A != (float) (((Util
                    .get1byteToShort(pData[8])) << 16)
                    | (Util.get1byteToShort(pData[9]) << 8) | (Util
                    .get1byteToShort(pData[10])))) {
                mCanbusData.dwTrip_A = (float) (((Util
                        .get1byteToShort(pData[8])) << 16)
                        | (Util.get1byteToShort(pData[9]) << 8) | (Util
                        .get1byteToShort(pData[10])));
            }
            // TRIP B
            if (mCanbusData.dwTrip_B != (float) (((Util
                    .get1byteToShort(pData[11])) << 16)
                    | (Util.get1byteToShort(pData[12]) << 8) | (Util
                    .get1byteToShort(pData[13])))) {
                mCanbusData.dwTrip_B = (float) (((Util
                        .get1byteToShort(pData[11])) << 16)
                        | (Util.get1byteToShort(pData[12]) << 8) | (Util
                        .get1byteToShort(pData[13])));
            }
            // 瞬时速度
            if (mCanbusData.dwMomentSpeed != (short) (((Util
                    .get1byteToShort(pData[14])) << 8) | (Util
                    .get1byteToShort(pData[15])))) {
                mCanbusData.dwMomentSpeed = (short) (((Util
                        .get1byteToShort(pData[14])) << 8) | (Util
                        .get1byteToShort(pData[15])));
            }

        } else if (CanApp.GetInstance().getCarCompany() == AutoCanBusType.XBS) {
            if (mCanbusData.bBatteryVoltage != (float) Util
                    .get1byteToShort(pData[2])) {
                mCanbusData.bBatteryVoltage = (float) Util
                        .get1byteToShort(pData[2]);
            }
            if (mCanbusData.dwSurplusOil != (float) (((Util
                    .get1byteToShort(pData[3])) << 8) | (Util
                    .get1byteToShort(pData[4])))) {
                mCanbusData.dwSurplusOil = (float) (((Util
                        .get1byteToShort(pData[3])) << 8) | (Util
                        .get1byteToShort(pData[4])));
            }
            if (mCanbusData.dwEngineSpeed != (short) (((Util
                    .get1byteToShort(pData[5])) << 8) | (Util
                    .get1byteToShort(pData[6])))) {
                mCanbusData.dwEngineSpeed = (short) (((Util
                        .get1byteToShort(pData[5])) << 8) | (Util
                        .get1byteToShort(pData[6])));
            }
            if (mCanbusData.dwTotalMileage != (int) (((Util
                    .get1byteToShort(pData[7])) << 16)
                    | (Util.get1byteToShort(pData[8]) << 8) | (Util
                    .get1byteToShort(pData[9])))) {
                mCanbusData.dwTotalMileage = (int) (((Util
                        .get1byteToShort(pData[7])) << 16)
                        | (Util.get1byteToShort(pData[8]) << 8) | (Util
                        .get1byteToShort(pData[9])));
            }
            if (mCanbusData.dwMomentSpeed != (short) (((Util
                    .get1byteToShort(pData[10])) << 8) | (Util
                    .get1byteToShort(pData[11])))) {
                mCanbusData.dwMomentSpeed = (short) (((Util
                        .get1byteToShort(pData[10])) << 8) | (Util
                        .get1byteToShort(pData[11])));
            }
            if (mCanbusData.bOutdoorTemp != pData[12]) {
                mCanbusData.bOutdoorTemp = pData[12];
            }
            if (mCanbusData.dwTrip_A != (double) (((Util
                    .get1byteToShort(pData[13])) << 16)
                    | (Util.get1byteToShort(pData[14]) << 8) | (Util
                    .get1byteToShort(pData[15])))) {
                mCanbusData.dwTrip_A = (float) (((Util
                        .get1byteToShort(pData[13])) << 16)
                        | (Util.get1byteToShort(pData[14]) << 8) | (Util
                        .get1byteToShort(pData[15])));
            }

            if (mCanbusData.dwTrip_B != (float) (((Util
                    .get1byteToShort(pData[16])) << 16)
                    | (Util.get1byteToShort(pData[17]) << 8) | (Util
                    .get1byteToShort(pData[18])))) {
                mCanbusData.dwTrip_B = (float) (((Util
                        .get1byteToShort(pData[16])) << 16)
                        | (Util.get1byteToShort(pData[17]) << 8) | (Util
                        .get1byteToShort(pData[18])));
            }
        }

        mCanbusData.setRefreshType(CanBaseData.OdbInfoType);

    }

    private void ReadAngleInfo(byte[] pData, int size) {
        if (mCanbusData.m_bHaveAVM == 0x01) {// 有全景不显示雷达
            return;
        }
        int eps = 0;
        int direction;
        short data = (short) (((pData[8] & 0xFF) << 8) + (pData[9] & 0xFF));
        if (data > 0) {
            direction = -1;
            eps = (int) ((data * 54.0) / 0x021C);
        } else {
            direction = 1;
            eps = (int) ((-data * 54.0) / 0x021C);
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    private void ReadEQCTRLInfo(byte[] pData, int size) {
        mCanbusData.m_bRearPANode = (byte) Util.getData(pData[2], 1);
        mCanbusData.m_bHaveAVM = (byte) Util.getData(pData[2], 2);// 有无全景
        mCanbusData.m_bInAVM = (byte) Util.getData(pData[2], 3);// 是否切入全景
        mCanbusData.m_bPAPower = (byte) Util.getData(pData[2], 6);
        mCanbusData.m_bMute = (byte) Util.getData(pData[2], 7, 7);
        /*
         * if (Util.getData(pData[2], 7) == 0x01) { ToyotaMenuItemData[4][0] =
         * R.drawable.can_eq; } else { ToyotaMenuItemData[4][0] = 0; }
         */
        if (mCanbusData.m_bHaveAVM == 0x01) {// 有全景不显示雷达
			if (mRadarVedioView != null) {
				mRadarVedioView.SetRadarDisplay(2, true);
			}
        } else {
			if (mRadarVedioView != null) {
				mRadarVedioView.SetRadarDisplay(0, true);
			}
        }
    }

    private void ReadCallInfo(byte[] pData, int size) {
        if (pData[2] == 0x01) {
            PerformSWCKey(OpandoraKeyIndex.KEY_CALL_ON);
        } else if (pData[2] == 0x02 || pData[5] == 0x05) {
            PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
        }
    }

    private void ReadEQValueInfo(byte[] pData, int size) {
        mEqDataInfo.m_bCurrVol = (byte)(pData[2]);
        mEqDataInfo.m_bBal = (byte)(pData[3]);
        mEqDataInfo.m_bFad = (byte)(pData[4]);
        mEqDataInfo.m_bBass = (byte)(pData[5]);
        mEqDataInfo.m_bMid = (byte)(pData[6]);
        mEqDataInfo.m_bTre = (byte)(pData[7]);
        mEqDataInfo.m_bMute = (byte)Util.getData(pData[8],0);
        mEqDataInfo.m_bSurroundSound = (byte)Util.getData(pData[8],1);
        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, 0);
    }

    private void ReadTPMSInfo(byte[] pData, int size) {
        if (Util.getData(pData[2], 7, 7) == 1 && Util.getData(pData[2],6) == 1) {
            front_left_tpms.setTyrePressMsg(getStr(R.string.str_tpms_warn_red));
            front_right_tpms.setTyrePressMsg(getStr(R.string.str_tpms_warn_red));
            rear_left_tpms.setTyrePressMsg(getStr(R.string.str_tpms_warn_red));
            rear_right_tpms.setTyrePressMsg(getStr(R.string.str_tpms_warn_red));
        } else if (Util.getData(pData[2], 7, 7) == 1 && Util.getData(pData[2],6) == 0) {
            front_left_tpms.setTyrePressMsg("");
            front_right_tpms.setTyrePressMsg("");
            rear_left_tpms.setTyrePressMsg("");
            rear_right_tpms.setTyrePressMsg("");
        }
        int tpmsFL = Util.get1byteToShort(pData[4]) + Util.get1byteToShort(pData[9]);
        if(tpmsFL == 0xFE) {
            front_left_tpms.setPressureStr("---");
        }else {
            front_left_tpms.setPressureStr(tpmsFL + " kPa");
        }

        int tpmsFR = Util.get1byteToShort(pData[5]) + Util.get1byteToShort(pData[10]);
        if(tpmsFR == 0xFE) {
            front_right_tpms.setPressureStr("---");
        }else {
            front_right_tpms.setPressureStr(tpmsFR + " kPa");
        }

        int tpmsRL = Util.get1byteToShort(pData[6]) + Util.get1byteToShort(pData[11]);
        if(tpmsRL == 0xFE) {
            rear_left_tpms.setPressureStr("---");
        }else {
            rear_left_tpms.setPressureStr(tpmsRL + " kPa");
        }

        int tpmsRR = Util.get1byteToShort(pData[7]) + Util.get1byteToShort(pData[12]);
        if(tpmsRR == 0xFE) {
            rear_right_tpms.setPressureStr("---");
        }else {
            rear_right_tpms.setPressureStr(tpmsRR + " kPa");
        }

        int tpmsbk = Util.get1byteToShort(pData[8]) + Util.get1byteToShort(pData[13]);
        if(tpmsbk == 0xFE) {
            bk_tpms.setPressureStr("---");
        }else {
            bk_tpms.setPressureStr(tpmsbk + " kPa");
        }

        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_Toyota();
        }
        return mCanbusData;
    }

    @Override
    public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
        // TODO Auto-generated method stub
        byte[] candata = new byte[15];
        int len = 0;
        switch (wParam) {
            case canBusSource:
                if (lParamH != AppMode.MUSIC && lParamH != AppMode.VIDEO) {
                    MediaInfo.Clear();
                }
                if (lParamH == AppMode.BACKCAR) {
                    len = 0;
                    break;
                } else if (lParamH == AppMode.TUNER) {
                    RadioInfo();
                    break;
                }

                len = SendSource(candata, 30);
                break;

            case canBusMediaInfo:
                if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
                    sendMediaInfo();
                }
                break;
            default:
                break;
        }

        if (len == 0) {
            return false;
        }
        sendCmdToCan(candata, len);

        return false;
    }

    public float GetTheOil2(short data, short data2, short oilindex) {
        mCanbusData.isHave[oilindex] = 1;
        if (data2 == 0xff && data == 0xff) {
            mCanbusData.isHave[oilindex] = 0;
            return 0;
        }
        return (data * 256 + data2) * 0.1f;
    }

    public float GetTheOil(byte data, byte data2) {
        if (data2 == 0xff && data == 0xff) {
            return 0xffff;
        }
        return Util.get2byteToInt(data, data2) * 0.1f;
    }

    public float GetTheSpeed(byte data, byte data2) {
        if (data2 == 0xff && data == 0xff) {
            return 0xffff;
        }
        return Util.get2byteToInt(data, data2);
    }

    @Override
    public boolean RadioInfo() {

        Log.d(TAG, "radio freq=" + RadioInfoData.RadioInfo_Freq
                + " radio freqNum=" + RadioInfoData.RadioInfo_FreqNum
                + " radio band =" + RadioInfoData.RadioInfo_band);

        int mFreqNum = RadioInfoData.RadioInfo_FreqNum;
        int mFrep = RadioInfoData.RadioInfo_Freq;
        int mBand = RadioInfoData.RadioInfo_band;

        String sendData = null;
        if (RadioInfoData.RadioInfo_band < 3) {

            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(mFrep);
            float freq = bdFreq.divide(bd).floatValue();
            Log.d(TAG, "freq = " + freq);
            sendData = (mFrep >= 10000) ? (String.format("%02d", mFreqNum) + "     ")
                    : (String.format("%02d", mFreqNum) + "      ");

            sendData = sendData + freq;

        } else {

            sendData = (RadioInfoData.RadioInfo_Freq >= 1000) ? (String.format(
                    "%02d", mFreqNum) + "      " + mFrep) : (String.format(
                    "%02d", mFreqNum) + "       " + mFrep);
        }

        Log.d(TAG,
                "The result sendData =" + sendData + " length = "
                        + sendData.length());

        pDataRadio[0] = 0x0D;
        pDataRadio[1] = (byte) 0x91;
        pDataRadio[2] = (byte) (mBand + 1);

        for (int i = 0; i < sendData.length(); i++) {
            if (sendData.length() <= pDataRadio.length - 3) {
                pDataRadio[i + 3] = (byte) sendData.charAt(i);
            }
        }

        if (mCurMode == AppMode.TUNER) {
            Log.e(TAG, "send data success");
            sendCmdToCan(pDataRadio, pDataRadio.length);
        }
        return false;

    }

    boolean StringToByte(byte[] data, String string, int begin, int needLen) {
        for (int i = 0; i < needLen; i++) {
            data[i + begin] = 0;
        }
        char[] str = string.toCharArray();

        int begin2 = (needLen - str.length) / 2;
        int len = str.length;
        if (begin2 < 0) {
            begin2 = 0;
            len = needLen;
        }
        for (int j = 0; j < len; j++) {
            data[j + begin + begin2] = (byte) (str[j] & 0xff);
        }

        return true;
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
            int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
            String mTitle, String mAlbum, String mArtist, String mDisplayname,
            int mHour, int mMinute, int mSecond) {
        // // TODO Auto-generated method stub
        SendData(canBusMediaInfo, 0, 0);
    }



    private int SendSource(byte[] pData, int len) {
        int len2 = 0;
        // if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
        // len2 = SendMedioInfo(pData, len);
        // } else {
        pData[0] = (byte) 0x0d;
        pData[1] = (byte) 0x91;
        switch (mCurSource) {
            case AppMode.DVD:
                pData[2] = 0x07;
                StringToByte(pData, "DVD", 3, 12);
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:// usb
                sendStringCmd("02F30106");
                pData[2] = 0x0D;
                StringToByte(pData, "USB", 3, 12);
                break;
            case AppMode.NAVI:
                pData[2] = 0x09;
                StringToByte(pData, "NAVI", 3, 12);
                sendStringCmd("02F30105");
                break;
            case AppMode.AUX:
                StringToByte(pData, "AUX", 3, 12);
                pData[2] = 0x0c;
                sendStringCmd("02F30105");
                break;
            case AppMode.FRONT_AUX:
                StringToByte(pData, "FRONT_AUX", 3, 12);
                pData[2] = 0x0c;
                break;
            case AppMode.TV:
                StringToByte(pData, "TV", 3, 12);
                pData[2] = 0x08;
                break;
            case AppMode.BTHFP:
                pData[2] = 0x05;
                StringToByte(pData, "Phone", 3, 12);
                break;
            case AppMode.BTA2DP:
                pData[2] = 0x0a;
                StringToByte(pData, "Bt Music", 3, 12);
                break;
            case AppMode.IPOD:
                pData[2] = 0x0b;
                StringToByte(pData, "IPOD", 3, 12);
                break;
            case CanDataBaseDecorder.POWER_OFF:
                pData[2] = 0x00;
                StringToByte(pData, "Power off", 3, 12);
                break;
            default:
                pData[2] = 0x0c;
                StringToByte(pData, "Other", 3, 12);
                sendStringCmd("02F30100");
                break;
        }

        len2 = 15;
        sendCmdToCan(pData, len2);
        return 0;
    }

    @Override
    public void BtInfo(int id) {
        Log.d(TAG, "BtInfo id==" + id);
        switch (id) {
            case 0x01:// mic status
            case 0x02:// audio status

            case 0x04:// Call status
                sendCallStatus();
                break;
            case 0x03:// connect status
                break;
            case 0x06: // number and name
                sendCallStatus();
                break;
            default:
                break;
        }
    }

    public void sendCallStatus() {
        byte[] pData = new byte[0x1B];
        pData[0] = (byte) 0x1B;
        pData[1] = (byte) 0xCD;
        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
            pData[2] = 0x02;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
            pData[2] = 0x01;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
            pData[2] = 0x04;
        } else {
            pData[2] = 0x00;
        }

        String tempString = null;
        if (BTinfo.mBTCALLNumber != null && BTinfo.mBTCALLNumber.length() > 0) {
            tempString = BTinfo.mBTCALLNumber;
        }
        try {
            byte[] temArray;
            int len = tempString.getBytes("UTF-16LE").length;
            if (len > 0 && len < 24) {
                temArray = new byte[len];
                try {
                    temArray = tempString.getBytes("UTF-16LE");
                } catch (UnsupportedEncodingException e) {
                    // // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                System.arraycopy(temArray, 0, pData, 3, len);
            }
        } catch (Exception e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }

        sendCmdToCan(pData, 0x1D);
    }

    private void sendMediaInfo() {
        if (MediaInfo.mUpdateType == 0) {
            SendMediaInfo(MediaInfo.MediaInfo_mTitle, (byte) 0x92);
            SendMediaInfo(MediaInfo.MediaInfo_mAlbum, (byte) 0x93);
            SendMediaInfo(MediaInfo.MediaInfo_mArts, (byte) 0x94);
            SendMediaInfo("USB", (byte) 0x97);
        }
    }

    public void SendMediaInfo(String info, byte cmd) {
        Log.d(TAG, "SendMediaInfo" + info.length());
        synchronized (this) {
            int temp = 0;
            if (info.length() > 0) {
                byte[] pDataTitle = new byte[0x20 + 2];
                for (int i = 2; i < pDataTitle.length; i++) {
                    pDataTitle[i] = 0x00;
                }
                byte[] temArray = null;
                try {
                    if (info.getBytes("UTF-16BE").length > 0) {
                        temp = info.getBytes("UTF-16LE").length;
                        temArray = new byte[temp];
                        if (temArray != null) {
                            temArray = info.getBytes("UTF-16LE");
                        }
                    }
                } catch (UnsupportedEncodingException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }

                if (temArray.length < 0x20) {
                    for (int i = 0; i < temArray.length; i++) {
                        pDataTitle[i + 2] = temArray[i];
                    }
                } else {
                    for (int i = 0; i < 0x20; i++) {
                        pDataTitle[i + 2] = temArray[i];
                    }
                }
                pDataTitle[0] = 0x20;
                pDataTitle[1] = cmd;
                if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
                    sendCmdToCan(pDataTitle, 0x22);
                    Log.d(TAG, "send data" + pDataTitle.length);
                }
            }
        }

    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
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
    public void RequestData() {
        // TODO Auto-generated method stub
        if (CanApp.GetInstance().getCarCompany() == AutoCanBusType.XP) {
            byte[] request_data = {(byte) 0x90, 0x02, 0x1F, 0x00};
            // 请求油电混合
            sendCmdToCan(request_data, request_data.length);
            request_data[2] = 0x1E;
            // 请求设置
            sendCmdToCan(request_data, request_data.length);
            request_data[2] = 0x1A;
            // 请求中控自适应
            sendCmdToCan(request_data, request_data.length);
        }
        if (CanApp.GetInstance().getCarCompany() == AutoCanBusType.XBS) {
            SendData(1, 0, 0x24);//
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_12_13_KMR_P ) {
            byte[] data = {0x02, 0x24, (byte) 0x81, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_13_19Reiz){
            byte[] data = {0x02, 0x24, (byte) 0x82, 0x01};
            sendCmdToCan(data, data.length);
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_CAMRY_12 ){
            byte[] data = {0x02, 0x24, (byte) 0x19, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_02_09_PRADO_P){
            byte[] data = {0x02, 0x24, (byte) 0x8D, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_07_15_LandCruiser) {
            byte[] data = {0x02, 0x24, (byte) 0x54, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_18C_HR || CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_16_Present_C_HR) {
            byte[] data = {0x02, 0x24, (byte) 0x10, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_18_Present_IZOA) {
            byte[] data = {0x02, 0x24, (byte) 0x14, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_10_11_Camry) {
            byte[] data = {0x02, 0x24, (byte) 0x18, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_CAMRY_12) {
            byte[] data = {0x02, 0x24, (byte) 0x19, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_2013_2016_RAV4 || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_13_16RAV4) {
            byte[] data = {0x02, 0x24, (byte) 0x20, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_21SIENNA|| CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_20_RAV4) {
            byte[] data = {0x02, 0x24, (byte) 0x21, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_09_13_Reiz) {
            byte[] data = {0x02, 0x24, (byte) 0x28, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_13_RAV4 || CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_13_Present_Reiz) {
            byte[] data = {0x02, 0x24, (byte) 0x29, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_19_Corolla) {
            byte[] data = {0x02, 0x24, (byte) 0x24, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_2015_Highlander) {
            byte[] data = {0x02, 0x24, (byte) 0x30, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_2013_YARiS) {
            byte[] data = {0x02, 0x24, (byte) 0x1C, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_2013_Prius) {
            byte[] data = {0x02, 0x24, (byte) 0x2C, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_15_16KMR_12RZ_P) {
            byte[] data = {0x02, 0x24, (byte) 0x82, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_14BD_AUTO_P||CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_10_13Reiz_Menul||
                CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_16_21LandCruiser_Auto) {
            byte[] data = {0x02, 0x24, (byte) 0x83, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_AVALON) {
            byte[] data = {0x02, 0x24, (byte) 0x40, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_15_17_Avalon) {
            byte[] data = {0x02, 0x24, (byte) 0x41, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_19_Present_Avalon) {
            byte[] data = {0x02, 0x24, (byte) 0x42, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_COROLLA_14 || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_COROLLA_18) {
            byte[] data = {0x02, 0x24, (byte) 0x24, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_13_Levin || CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_18_Levin) {
            byte[] data = {0x02, 0x24, (byte) 0x68, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_PRADO_18) {
            byte[] data = {0x02, 0x24, (byte) 0x3F, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_PRADO) {
            byte[] data = {0x02, 0x24, (byte) 0x3D, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_10_14_Sienna) {
            byte[] data = {0x02, 0x24, (byte) 0x44, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_11_17_Sienna) {
            byte[] data = {0x02, 0x24, (byte) 0xB2, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_18_20_Sienna) {
            byte[] data = {0x02, 0x24, (byte) 0xB3, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_21_Present_Sienna_NorthAmerica) {
            byte[] data = {0x02, 0x24, (byte) 0xB9, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_10_12_Sequoia) {
            byte[] data = {0x02, 0x24, (byte) 0x48, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_14_17_Tundra) {
            byte[] data = {0x02, 0x24, (byte) 0x4C, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_18_Present_Tundra) {
            byte[] data = {0x02, 0x24, (byte) 0x4D, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_16_Present_Hilux) {
            byte[] data = {0x02, 0x24, (byte) 0x50, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_16_Present_LandCruiser) {
            byte[] data = {0x02, 0x24, (byte) 0x55, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_19_Present_ProACECity) {
            byte[] data = {0x02, 0x24, (byte) 0x5C, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_07_Present_Previa) {
            byte[] data = {0x02, 0x24, (byte) 0x60, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_21_Present_HIACE) {
            byte[] data = {0x02, 0x24, (byte) 0x64, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_20_Present_Willander) {
            byte[] data = {0x02, 0x24, (byte) 0x95, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_19_Present_Levin) {
            byte[] data = {0x02, 0x24, (byte) 0x69, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_14BD_MAN_P||CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_10_13Reiz_Auto||
                CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_16_21LandCruiser_Menul) {
            byte[] data = {0x02, 0x24, (byte) 0x84, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_09_KMR_P||CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_06_11Camry) {
            byte[] data = {0x02, 0x24, (byte) 0x85, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_12LX_P) {
            byte[] data = {0x02, 0x24, (byte) 0x86, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_15HLD_AUTO_P) {
            byte[] data = {0x02, 0x24, (byte) 0x87, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_15HLD_MANUL_P) {
            byte[] data = {0x02, 0x24, (byte) 0x88, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_09HLD_AUTO_P) {
            byte[] data = {0x02, 0x24, (byte) 0x89, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_09HLD_MAN_P) {
            byte[] data = {0x02, 0x24, (byte) 0x8A, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_07_KLL_AUTO_P) {
            byte[] data = {0x02, 0x24, (byte) 0x8B, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_14_KLL_AUTO_P) {
            byte[] data = {0x02, 0x24, (byte) 0x8C, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_02_09_PRADO) {
            byte[] data = {0x02, 0x24, (byte) 0x3C, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_09RAV4_P) {
            byte[] data = {0x02, 0x24, (byte) 0x8E, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_14CROWN_LO) {
            byte[] data = {0x02, 0x24, (byte) 0x6C, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_Alpha) {
            byte[] data = {0x02, 0x24, (byte) 0x58, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_13RAV4_P) {
            byte[] data = {0x02, 0x24, (byte) 0x90, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_20_BPZ_P) {
            byte[] data = {0x02, 0x24, (byte) 0x91, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_AEF_P) {
            byte[] data = {0x02, 0x24, (byte) 0x8f, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_21_Sienna) {
            byte[] data = {0x02, 0x24, (byte) 0x92, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22HARRIER||CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_Present_Venza) {
            byte[] data = {0x02, 0x24, (byte) 0x93, 0x01};
            sendCmdToCan(data, data.length);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_Present_Highlander||CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_Present_Highlander) {
            byte[] data = {0x02, 0x24, (byte) 0x94, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22KLUGER){
            byte[] data = {0x02, 0x24, (byte) 0x95, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22Corolla_Cross){
            byte[] data = {0x02, 0x24, (byte) 0x96, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22Frontlander){
            byte[] data = {0x02, 0x24, (byte) 0x97, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_20||CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_CAMRY_18 ||CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_CAMRY_POWER){
            byte[] data = {0x02, 0x24, (byte) 0x98, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_06_REIZ_Keep){
            byte[] data = {0x02, 0x24, (byte) 0x9B, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_06_REIZ_Change){
            byte[] data = {0x02, 0x24, (byte) 0x9C, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09_18ES_H||CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09ES350_CD
                ||CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_Lexus_18ES200 ||CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_18ES200_CD){
            byte[] data = {0x02, 0x24, (byte) 0x99, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_LEXUS_HW_09_18ES_L){
            byte[] data = {0x02, 0x24, (byte) 0x9A, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_RAV4 ){
            byte[] data = {0x02, 0x24, (byte) 0x9D, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_13_20_Yaris) {
            byte[] data = {0x02, 0x24, (byte) 0x1C, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_20_Present_Yaris) {
            byte[] data = {0x02, 0x24, (byte) 0x1D, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_10_20_Prius) {
            byte[] data = {0x02, 0x24, (byte) 0xB6, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_14_17_Prado) {
            byte[] data = {0x02, 0x24, (byte) 0x3E, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_13_Present_RAV4) {
            byte[] data = {0x02, 0x24, (byte) 0xB8, 0x01};
            sendCmdToCan(data, data.length);
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_NOAH){
            byte[] data = {0x02, 0x24, (byte) 0x9E, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_HIWORD){
            byte[] data = {0x02, 0x24, (byte) 0xA0, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_HIWORD){
            byte[] data = {0x02, 0x24, (byte) 0x9F, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_CROSS){
            byte[] data = {0x02, 0x24, (byte) 0xA2, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_CROSS){
            byte[] data = {0x02, 0x24, (byte) 0xA1, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_22_Corolla_low){
            byte[] data = {0x02, 0x24, (byte) 0xA3, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_22_Corolla_high){
            byte[] data = {0x02, 0x24, (byte) 0xA4, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_GRANVRA){
            byte[] data = {0x02, 0x24, (byte) 0xA5, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_VELOZ){
            byte[] data = {0x02, 0x24, (byte) 0xA6, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_21_FORTUNER){
            byte[] data = {0x02, 0x24, (byte) 0xA7, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_23_INNOVA){
            byte[] data = {0x02, 0x24, (byte) 0xA8, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_17_FORTUNER){
            byte[] data = {0x02, 0x24, (byte) 0xA9, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_13_VELLFIRE){
            byte[] data = {0x02, 0x24, (byte) 0xAA, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_19_RAVA4 ){
            byte[] data = {0x02, 0x24, (byte) 0xAB, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_19_COROllA){
            byte[] data = {0x02, 0x24, (byte) 0xAC, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_23_YARIS){
            byte[] data = {0x02, 0x24, (byte) 0xAD, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_23_Sienta){
            byte[] data = {0x02, 0x24, (byte) 0xAE, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_02_Alphard){
            byte[] data = {0x02, 0x24, (byte) 0xAF, 0x01};
            sendCmdToCan(data, data.length);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_23_YARIS_SOUTHEAST){
            byte[] data = {0x02, 0x24, (byte) 0xB0, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_13_HARRIER) {
            byte[] data = {0x02, 0x24, (byte) 0xB1, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_16_Sienna_L) {
            byte[] data = {0x02, 0x24, (byte) 0x45, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_21_Tacoma) {
            byte[] data = {0x02, 0x24, (byte) 0xB4, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_12_Present_Camry) {
            byte[] data = {0x02, 0x24, (byte) 0xB5, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_TOYOTA_22_Camry) {
            byte[] data = {0x02, 0x24, (byte) 0x98, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_18_Prius) {
            byte[] data = {0x02, 0x24, (byte) 0x2C, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_16_Prius_V) {
            byte[] data = {0x02, 0x24, (byte) 0xB7, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_21_Rav4) {
            byte[] data = {0x02, 0x24, (byte) 0x21, 0x01};
            sendCmdToCan(data, data.length);
        } else if (CanApp.getCanBusType() == AutoCanBusType.CBT_HW_TOYOTA_21_Present_Sienna) {
            byte[] data = {0x02, 0x24, (byte) 0x92, 0x01};
            sendCmdToCan(data, data.length);
        } else {
            byte[] data = {0x02, 0x24, (byte) 0xF0, 0x01};
            sendCmdToCan(data, data.length);
        }
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    private int updateItemOBDData(
            ArrayList<ItemOBDData_hiworld> itemOBDData_hiworlds, int nameRid,
            int imageRid, boolean signal, Object value) {
        int n = 0;
        int index = 0;
        for (index = 0; index < itemOBDData_hiworlds.size(); index++) {
            if (itemOBDData_hiworlds.get(index).mNameRid == nameRid) {
                n = 1;
                break;
            }
        }
        if (n == 1) {
            itemOBDData_hiworlds.get(index).mValue = value;
            itemOBDData_hiworlds.get(index).mSignal = signal;
        } else {
            ItemOBDData_hiworld itemOBDData = new ItemOBDData_hiworld(true,
                    nameRid, imageRid, signal, value);
            itemOBDData_hiworlds.add(itemOBDData);
        }
        return n;
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.camera_change:
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("03FAFF0101");
                    sendStringCmd("03FAFF0100");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("03FAFF0301");
                    sendStringCmd("03FAFF0300");
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("03FAFF0401");
                    sendStringCmd("03FAFF0400");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("03FAFF0501");
                    sendStringCmd("03FAFF0500");
                    break;
                case R.id.crtl_360_left_right:
                    break;
                case R.id.crtl_360_vision_set:
                    break;
                case R.id.camera_close:
                    handle360Video(false);

                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                default:
                    break;
            }
            myHandler.removeMessages(DISMISS_ICON);
            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    /***
     * 底部虚拟按键的onTouch事件
     * @author lwl
     *
     */
    private RelativeLayout rl_rav4_prado = null;
    private LinearLayout ll_rav4_prado_bottom = null;
    private Button btn_left_bottom_everage = null;
    private Button btn_right_mid_bottom_everage = null;
    private Button btn_right_bottom_everage = null;
    private Button btn_rav4_prado_left_mid_bottom = null;

    class ChangAnRadarOnTouch implements OnTouchListener {
        @Override
        public boolean onTouch(View v, MotionEvent event) {
            switch (v.getId()) {
                case R.id.btn_rav4_prado_left_bottom:

                    break;
                case R.id.btn_rav4_prado_right_mid_bottom:
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        sendStringCmd("03FAFF0301");
                    } else if (event.getAction() == MotionEvent.ACTION_UP) {
                        sendStringCmd("03FAFF0300");
                    }
                    break;
                case R.id.btn_rav4_prado_right_bottom:
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        sendStringCmd("03FAFF0401");
                    } else if (event.getAction() == MotionEvent.ACTION_UP) {
                        sendStringCmd("03FAFF0400");
                    }
                    break;
                case R.id.btn_rav4_prado_left_mid_bottom:
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        sendStringCmd("03FAFF0501");
                    } else if (event.getAction() == MotionEvent.ACTION_UP) {
                        sendStringCmd("03FAFF0500");
                    }
                    break;
                default:
                    break;
            }
            return false;
        }
    }

    private static final int DIALOG_SHOW = 1;
    private static final int DISMISS_ICON = 2;
    Handler myHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {

            switch (msg.what) {
                case DIALOG_SHOW:
                    break;
                case DISMISS_ICON:
                    layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(
                            R.id.layout_360_ctrl);
                    layout_360_ctrl.setVisibility(View.GONE);
                    layout_360_ctrl = null;

                    imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
                            R.id.camera_change);
                    imgv.setVisibility(View.GONE);
                    ImageButton camera_close =
                            (ImageButton) mRadarVedioView.getLayout().findViewById(
                                    R.id.camera_close);
                    camera_close.setVisibility(View.GONE);
                    camera_close = null;
                    break;
            }
        }


    };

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
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_oil) {
            canActivity.switchFragment(
                    com.hcn.autocan.hiworld.Toyota.ToyotaOilFragment.class.getName());
        } else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class.getName());
        } else if (imageID == R.drawable.can_power_n) {
            canActivity.switchFragment(
                    com.hcn.autocan.hiworld.Toyota.ToyotaPowerFragment.class.getName());
        } else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        } else if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_cd) {
            sendStringCmd("02F30104");
            canActivity.switchFragment(CanCDFragment.class.getName());
        }else if (imageID == R.drawable.can_kmrodb) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }else if (imageID == R.drawable.radio_n) {
            ((CanActivity) canActivity)
                    .switchFragment(CanRadioFragment.class.getName());
        }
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

    int old_rear_data = 0;
    float old_outdoor_data = 0;
    float step = 0.5f;

    private void ReadAirInfoPort(byte[] pData, int size) {

        temp_unit=Util.getData(pData[2],0);
        float outdoorData = Util.get1byteToShort(pData[13]) * step - 40+Util.getData(pData[2],0);
        if (outdoorData != old_outdoor_data) {
            mCanbusData.outdoortemp = getOutsideTemp(pData[13]);
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[0]);
            old_outdoor_data = outdoorData;
        }
        
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_02_09_PRADO){
            return;
        }

        air_obj.airPower(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }
        air_obj.rear(Util.getData(pData[2], 4, 4));
        air_obj_rear.airPower(Util.getData(pData[2], 4, 4));//后左空调开关？
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.Sync(Util.getData(pData[2], 2, 2));
        if( isHARRIER() || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22_NOAH ){
            air_obj.setFrontSeatBlower(Util.getData(pData[2], 1, 1));
        }
        //温度单位
        item_0x0115.setItemIndex(Util.getData(pData[2],0));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[0]);
        air_obj.LockRear(Util.getData(pData[3], 7, 7));//不行
        air_obj.setRearLock(Util.getData(pData[3], 7, 7));
        air_obj.AC(Util.getData(pData[3], 6, 6));
        air_obj.setAirQuality(Util.getData(pData[3], 5, 5));//空气质量？？？
        air_obj.setEcon(Util.getData(pData[3],1,1));//省电模式
        if (Util.getData(pData[3], 4, 4) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[3], 4, 4) == 1) {
            air_obj.cycleMode(1);
        }
        if (Util.getData(pData[3], 3, 3) == 1) {
            air_obj.cycleMode(3);
        }
        air_obj.dual(Util.getData(pData[3], 2, 2));
        air_obj.setManual(Util.getData(pData[3], 1, 1));
        air_obj.setFilter(Util.getData(pData[3], 0, 0));//空气净化？
        air_obj_rear.autoMode(Util.getData(pData[4], 7, 7));
        air_obj.autoDisFog(Util.getData(pData[4], 6, 6));//自动除雾？？？？？叫UI设计
        air_obj.rearDisFog(Util.getData(pData[4], 5, 5));
        air_obj.frontDisFog(Util.getData(pData[4], 4, 4));//前窗除雾==前除霜
        air_obj.rightChairHeat(Util.getData(pData[4], 2, 3));
        air_obj.leftChairHeat(Util.getData(pData[4], 0, 1));
        air_obj.rightChairWind(Util.getData(pData[5], 6, 7));
        air_obj.leftChairWind(Util.getData(pData[5], 4, 5));
        air_obj.GlassFrontGlass(Util.getData(pData[5], 3));
        air_obj.windMode(dealWindMode(pData[6]));
//		air_obj.setWindModeRight(dealWindMode(Util.getData(pData[6],4,7)));
        air_obj.windLevelMax(7);
        if (pData[7] <= 7) {
            air_obj.windLevel(pData[7]);
        } else {
            air_obj.windLevel(7);
        }
        if ((pData[8] & 0xFF) == 0xFE) {    //温度不行
            air_obj.setLeftTemp("LOW");
        } else if ((pData[8] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else {
            if (temp_unit == 0){
                air_obj.setLeftTemp(pData[8] * 0.5f + "℃");
            }else {
                air_obj.setLeftTemp((pData[8]&0xff) * 0.5f + "℉");
            }
        }
        if ((pData[9] & 0xFF) == 0xFE) {
            air_obj.setRightTemp("LOW");
        } else if ((pData[9] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("HI");
        } else {
            if (temp_unit == 0){
                air_obj.setRightTemp(pData[9] * 0.5f + "℃");
            }else {
                air_obj.setRightTemp((pData[9]&0xff) * 0.5f + "℉");
            }

        }
        air_obj_rear.windMode(dealWindModeRear(pData[10]));
        air_obj_rear.windLevelMax(8);
        air_obj_rear.windLevel(pData[11]);
        if (pData[12] == (byte) 0xFE) {
            air_obj_rear.setLeftTemp("LOW");
        } else if (pData[12] == (byte) 0xFF) {
            air_obj_rear.setLeftTemp("HI");
        } else {
            if (temp_unit == 0){
                air_obj_rear.setLeftTemp(pData[12] * 0.5f + "℃");
            }else {
                air_obj_rear.setLeftTemp(pData[12] * 0.5f + "℉");
            }
        }
        try {
            if (air_obj_rear.getRightTempNum()!=null && air_obj_rear.getRightTempNum()!=null ){
                if (temp_unit == 0){
                    air_obj_rear.setRightTemp(extractTemperature(air_obj_rear.getRightTempNum()) + "℃");
                }else {
                    air_obj_rear.setRightTemp(extractTemperature(air_obj_rear.getRightTempNum()) + "℉");
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        byte data = (byte)Util.getData(pData[4],7);
        int rearAirData = Util.get4byteToInt(data,pData[10], pData[11], pData[12]);
        /*if (Util.getData(pData[2], 7, 7) == 0) {    //空调菜单隐藏----------->均不显示
            mAirView.HideMsg();
            mAirView_rear.HideMsg();
        } else {*/
            if (CanApp.air_show && (rearAirData != old_rear_data) &&
                    (air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() > 0)) {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
                mAirView_rear.mIsRearUpdate = true;
                mAirView_rear.Refresh();
                old_rear_data = rearAirData;
            } else if (CanApp.air_show) {
//				if(CanApp.air_show && (air_obj.getPowerFlag()==1||air_obj.getWind_level()>0)){
                if (mAirView_rear.getShow()) {
                    mAirView_rear.HideMsg();
                }
                mAirView.mIsRearUpdate = false;
                mAirView.Refresh();
//			}else {
//				mAirViewPort.HideMsg();
//				mAirView_rear.HideMsg();
            }
        //}
    }
    public  double extractTemperature(String temperatureString) {
        String temperatureValue = temperatureString.replaceAll("[^0-9.]", "");
        return Double.parseDouble(temperatureValue);
    }
    int temp_unit = 0;

    private String getOutsideTemp(byte data) {
        String tmpString = " ";
        float Temp = 0;
        if (Util.get1byteToShort(data) >= 0x0 &&
                Util.get1byteToShort(data) <= 0xB4) {
            Temp = Util.get1byteToShort(data) * 0.5f - 40f;
        }
        if (temp_unit == 0) {
            tmpString = String.format("%.1f", Temp) + mServiceContext.getString(
                    R.string.Centigrade);
        } else {
            tmpString = String.format("%.1f", ((Temp * 1.8f) + 32f)) + mServiceContext.getString(
                    R.string.Fahrenheit);
        }
        return tmpString;
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x00:
                return 0;
            case 0x01:
                return MyContants.WM_AUTO;//自动
            case 0x03:
                return MyContants.WM_DOWN;//脚
            case 0x05:
                return MyContants.WM_PARALLEL_DOWN;//身+脚
            case 0x06:
                return MyContants.WM_PARALLEL;//身
//		case 0x0B:
//			return MyContants.WM_UP;//前窗
            case 0x0C:
                return MyContants.WM_UP_DOWN;//前窗+脚
            case 0x0D:
                return MyContants.WM_UP_PARALLEL;//前窗+身
            case 0x0E:
                return MyContants.WM_UP_PARALLEL_DOWN;//前窗+身+脚
        }
        return 0;
    }

    private int dealWindModeRear(int data) {
        switch (data) {
            case 0x00:
                return 0;
            case 0x01:
                return MyContants.WM_DOWN;
            case 0x02:
                return MyContants.WM_PARALLEL;
            case 0x03:
                return MyContants.WM_PARALLEL_DOWN;
        }
        return 0;
    }

    @Override
    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0100");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0101");
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0200");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0201");
                }
                break;
            case R.id.air_set_sync:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0300");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0301");
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0400");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0401");
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0500");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0501");
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0600");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0601");
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0700");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0701");
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0B00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0B01");
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0C00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0C01");
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0D00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0D01");
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0E00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0E01");
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D0F00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D0F01");
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1000");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1001");
                }
                break;
            case R.id.air_set_left_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1100");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1101");
                }
                break;
            case R.id.air_set_right_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1200");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1201");
                }
                break;
            case R.id.air_set_mode_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1500");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1501");
                }
                break;
            case R.id.air_set_mode_sub:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1600");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1601");
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1600");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1601");
                }
                break;
            case R.id.air_set_left_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1700");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1701");
                }
                break;
            case R.id.air_set_right_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1800");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1801");
                }
                break;
            case R.id.air_set_filter:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1900");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1901");
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1A00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1A01");
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1B00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1B01");
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1C00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1C01");
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D1D00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D1D01");
                }
                break;
            case R.id.air_set_left_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D2000");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D2001");
                }
                break;
            case R.id.air_set_left_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D2100");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D2101");
                }
                break;
            case R.id.air_set_rear_lock:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D2200");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D2201");
                }
                break;
            case R.id.air_set_eco:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D2300");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D2301");
                }
                break;
            case R.id.air_set_wind_mode_right:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D2400");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D2401");
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D2900");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D2901");
                }
                break;
            case R.id.air_set_fan_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D2A00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D2A01");
                }
                break;
            case R.id.air_set_fan_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D2B00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D2B01");
                }
                break;
            case R.id.air_set_air_off_on_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D2E00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D2E01");
                }
                break;
            case R.id.air_set_right_t_add_rear:
            if (event.getAction() == MotionEvent.ACTION_UP) {
                sendStringCmd("023D4000");
            } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendStringCmd("023D4001");
            }
            break;
            case R.id.air_set_right_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D4100");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D4101");
                }
                break;
            case R.id.air_set_auto_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D4200");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D4201");
                }
                break;
            case R.id.air_set_left_heat_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D4300");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D4301");
                }
                break;
            case R.id.air_set_right_heat_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D4400");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D4401");
                }
                break;
            case R.id.air_set_left_chair_wind_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D4500");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D4501");
                }
                break;
            case R.id.air_set_right_chair_wind_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D4600");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D4601");
                }
                break;
            case R.id.air_set_wind_down_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D5100");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D5101");
                }
                break;
            case R.id.air_set_wind_palle_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D5200");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D5201");
                }
                break;
            case R.id.air_set_wind_pall_down_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D5300");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D5301");
                }
                break;
            case R.id.air_set_front_sear_blower:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D5400");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D5401");
                }
                break;
            case R.id.air_set_front_glass:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("023D2C00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("023D2C01");
                }
                break;

            default:
                break;
        }
        return super.callBackOnTouch(v, event);
    }

    private void readPanelButton(byte[] pData){
        if(pData[3] == 0x01){
            panelClick(pData[2]&0xFF);
        }else if(pData[3] == 0x00){
            handleSWCRelease(mCurrentSWCKeyCode);
            prepanelcode=0x00;
        }
    }

    private int prepanelcode = 0x00;
    public void panelClick(int keycode) {
        // TODO Auto-generated method stub
        if(keycode == prepanelcode) {
            return;
        }
        prepanelcode = keycode;

        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch (keycode) {
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                break;
            case 0x03:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x20:
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x24:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x10:
            case 0x2A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x2C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x2F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x28:
            case 0x30:
                if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
                        BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
                {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else
                {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x33:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x34:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x35:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x39:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                break;
            case 0x3B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x45:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x46:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x4B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x61:
                dealAirSet();
                break;
        }
    }


    private int preKnobValue = 0;

    private int mKnobVolume = 0;
    private int mKnobSelect = 0;
    private void panelKnob(byte[] pData, int size){
        int curValue = pData[3];
        int needKnob = 0;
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
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    needKnob = -needKnob;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                }
                break;

        }
        for (int i = 0; i < needKnob; i++) {
            PerformSWCKey(mCurrentSWCKeyCode);
        }
        mCurrentSWCKeyCode = 0;
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);
        if (AccOn == 1) {
            preKnobValue = 0;
        }
    }

    //原车CD相关
    private CD_Data mCD_data;
    private boolean mRandom, mRepeat, mForward, mBackward = false;
    private int totalNum;

    @Override
    public CD_Data getCdData() {
        return mCD_data;
    }

    private void initCdData() {
        mCD_data = new CD_Data();
        mCD_data.setItem_status(new CD_Item());
        mCD_data.getItem_status().setVisible(true);

        mCD_data.setItem_tv_song_name(new CD_Item());
        mCD_data.getItem_tv_song_name().setVisible(true);

        mCD_data.setItem_tv_current_time(new CD_Item());
        mCD_data.getItem_tv_current_time().setVisible(true);

        mCD_data.setItem_tv_total_time(new CD_Item());
        mCD_data.getItem_tv_total_time().setVisible(true);
        mCD_data.getItem_tv_total_time().setText("--:--");

        mCD_data.setItem_progressbar_time(new CD_Item_Bar());
        mCD_data.getItem_progressbar_time().setVisible(true);

        mCD_data.setItem_other_msg(new CD_Item());
        mCD_data.getItem_other_msg().setVisible(true);
        mCD_data.getItem_other_msg().setTextSize(20);

        mCD_data.setItem_tv_id3_index_msg(new CD_Item());
        mCD_data.getItem_tv_id3_index_msg().setVisible(true);

        mCD_data.setItem_btn_play(new CD_Item());
        mCD_data.getItem_btn_play().setVisible(true);
        mCD_data.getItem_btn_play().setText("Play");
        mCD_data.getItem_btn_play().setTextSize(28);

        mCD_data.setItem_btn_pause(new CD_Item());
        mCD_data.getItem_btn_pause().setVisible(true);
        mCD_data.getItem_btn_pause().setText("Pause");
        mCD_data.getItem_btn_pause().setTextSize(28);

        mCD_data.setItem_btn_repeat(new CD_Item());
        mCD_data.getItem_btn_repeat().setVisible(true);
        mCD_data.getItem_btn_repeat().setText("Repeat OFF");
        mCD_data.getItem_btn_repeat().setTextSize(28);

        mCD_data.setItem_btn_temp_one(new CD_Item());
        mCD_data.getItem_btn_temp_one().setVisible(true);
        mCD_data.getItem_btn_temp_one().setText("Scan OFF");
        mCD_data.getItem_btn_temp_one().setTextSize(28);

        mCD_data.setItem_btn_random(new CD_Item());
        mCD_data.getItem_btn_random().setVisible(true);
        mCD_data.getItem_btn_random().setText("Random OFF");
        mCD_data.getItem_btn_random().setTextSize(28);

        mCD_data.setItem_btn_seek_up(new CD_Item());
        mCD_data.getItem_btn_seek_up().setVisible(true);
        mCD_data.getItem_btn_seek_up().setText("Disc Up");
        mCD_data.getItem_btn_seek_up().setTextSize(28);

        mCD_data.setItem_btn_seek_down(new CD_Item());
        mCD_data.getItem_btn_seek_down().setVisible(true);
        mCD_data.getItem_btn_seek_down().setText("Disc Down");
        mCD_data.getItem_btn_seek_down().setTextSize(28);

        mCD_data.setItem_btn_temp_two(new CD_Item());
        mCD_data.getItem_btn_temp_two().setVisible(true);
        mCD_data.getItem_btn_temp_two().setText("Track Up");
        mCD_data.getItem_btn_temp_two().setTextSize(28);

        mCD_data.setItem_btn_temp_three(new CD_Item());
        mCD_data.getItem_btn_temp_three().setVisible(true);
        mCD_data.getItem_btn_temp_three().setText("Track down");
        mCD_data.getItem_btn_temp_three().setTextSize(28);

        mCD_data.setItem_btn_pre(new CD_Item());
        mCD_data.getItem_btn_pre().setVisible(true);
        mCD_data.getItem_btn_pre().setText("Fast Down");
        mCD_data.getItem_btn_pre().setTextSize(28);

        mCD_data.setItem_btn_next(new CD_Item());
        mCD_data.getItem_btn_next().setVisible(true);
        mCD_data.getItem_btn_next().setText("Fast Up");
        mCD_data.getItem_btn_next().setTextSize(28);

        mCD_data.setItem_btn_temp_four(new CD_Item());
        mCD_data.getItem_btn_temp_four().setVisible(true);
        mCD_data.getItem_btn_temp_four().setText("Rear");
        mCD_data.getItem_btn_temp_four().setTextSize(28);

        mCD_data.setItem_btn_temp_five(new CD_Item());
        mCD_data.getItem_btn_temp_five().setVisible(true);
        mCD_data.getItem_btn_temp_five().setText("Enter");
        mCD_data.getItem_btn_temp_five().setTextSize(28);

        mCD_data.setItem_btn_temp_six(new CD_Item());
        mCD_data.getItem_btn_temp_six().setVisible(true);
        mCD_data.getItem_btn_temp_six().setText("↑");
        mCD_data.getItem_btn_temp_six().setTextSize(28);

        mCD_data.setItem_btn_temp_eight(new CD_Item());
        mCD_data.getItem_btn_temp_eight().setVisible(true);
        mCD_data.getItem_btn_temp_eight().setText("↓");
        mCD_data.getItem_btn_temp_eight().setTextSize(28);

        mCD_data.setItem_btn_temp_nine(new CD_Item());
        mCD_data.getItem_btn_temp_nine().setVisible(true);
        mCD_data.getItem_btn_temp_nine().setText("←");
        mCD_data.getItem_btn_temp_nine().setTextSize(28);

        mCD_data.setItem_btn_temp_ten(new CD_Item());
        mCD_data.getItem_btn_temp_ten().setVisible(true);
        mCD_data.getItem_btn_temp_ten().setText("→");
        mCD_data.getItem_btn_temp_ten().setTextSize(28);

//		mCD_data.setItem_btn_repeat(new CD_Item());
//		mCD_data.getItem_btn_repeat().setVisible(true);
//		mCD_data.setItem_btn_random(new CD_Item());
//		mCD_data.getItem_btn_random().setVisible(true);
    }

    private void readCdInfo(byte[] pData) {
        if (pData[1] == (byte) 0x86) {
            //当前CD & Changer Status
            String state = "";
            if (Util.getData(pData[2], 4, 7) == 0xF) {
                state = "Single CD";
            } else {
                state = "Disk " + Util.getData(pData[2], 4, 7);
            }
            switch (pData[9]) {
                case 0x00:
                    state += "   reading TOC";
                    break;
                case 0x02:
                    state += "   Play";
                    break;
                case 0x03:
                    state += "   Fast";
                    break;
                case 0x04:
                    state += "   User search";
                    break;
                case 0x05:
                    state += "   Internal search";
                    break;
                case 0x06:
                    state += "   Stop";
                    break;
                case 0x07:
                    state += "   Rom read";
                    break;
                case 0x08:
                    state += "   Rom search";
                    break;
                case 0x09:
                    state += "   Retrieving";
                    break;
                case 0x0A:
                    state += "   Disc changing(User)";
                    break;
                case 0x0B:
                    state += "   Disc changing(Internal)";
                    break;
                case 0x0C:
                    state += "   Eject";
                    break;
                default:
                    break;
            }
            mCD_data.getItem_status().setText(state);
            //Disc状态
            mCD_data.getItem_other_msg().setText(
                    "Disk 1 : " + (Util.getData(pData[3], 0) == 1 ? "have disk\n" : "no disk\n")
                            + "Disk 2 : " + (Util.getData(pData[3], 1) == 1 ? "have disk\n"
                            : "no disk\n")
                            + "Disk 3 : " + (Util.getData(pData[3], 2) == 1 ? "have disk\n"
                            : "no disk\n")
                            + "Disk 4 : " + (Util.getData(pData[3], 3) == 1 ? "have disk\n"
                            : "no disk\n")
                            + "Disk 5 : " + (Util.getData(pData[3], 4) == 1 ? "have disk\n"
                            : "no disk\n")
                            + "Disk 6 : " + (Util.getData(pData[3], 5) == 1 ? "have disk\n"
                            : "no disk\n"));
            //当前曲目号
            int curSong = 10 * Util.getData(pData[5], 4, 7) + Util.getData(pData[5], 0, 3);
            mCD_data.getItem_tv_id3_index_msg().setText(getStr(R.string.xbs_cur_song) + curSong);
            //当前播放时间
            if (pData[6] == (byte) 0xFF || pData[7] == (byte) 0xFF) {
                mCD_data.getItem_tv_current_time().setText("--:--");
            } else {
                mCD_data.getItem_tv_current_time().setText(
                        (pData[6] & 0xFF) + ":" + (pData[7] & 0xFF));
            }
            //播放模式
            if( (pData[9] & 0xff) == 0x02){
                mCD_data.getItem_btn_play().setBackground(R.drawable.radio_preset_p);
            }else {
                mCD_data.getItem_btn_play().setBackground(R.drawable.radio_preset_n);
            }

            if( (pData[9] & 0xff) == 0x06){
                mCD_data.getItem_btn_pause().setBackground(R.drawable.radio_preset_p);
            }else {
                mCD_data.getItem_btn_pause().setBackground(R.drawable.radio_preset_n);
            }

            if (Util.getData(pData[8], 6, 7) == 0) {
                mCD_data.getItem_btn_temp_one().setText("Scan OFF");
                mCD_data.getItem_btn_temp_one().setBackground(R.drawable.radio_preset_n);
            } else if (Util.getData(pData[8], 6, 7) == 1){
                mCD_data.getItem_btn_temp_one().setText("Disc Scan On");
                mCD_data.getItem_btn_temp_one().setBackground(R.drawable.radio_preset_p);
            }else {
                mCD_data.getItem_btn_temp_one().setText("Scan On");
                mCD_data.getItem_btn_temp_one().setBackground(R.drawable.radio_preset_p);
            }

            if (Util.getData(pData[8], 4, 5) == 0) {
                mCD_data.getItem_btn_repeat().setText("Repeat OFF");
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_n);
            } else if (Util.getData(pData[8], 4, 5) == 1){
                mCD_data.getItem_btn_repeat().setText("Disc Repeat");
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
            }else {
                mCD_data.getItem_btn_repeat().setText("Repeat ON");
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
            }

            if (Util.getData(pData[8], 2, 3) == 0) {
                mCD_data.getItem_btn_random().setText("Random OFF");
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_n);
            } else if (Util.getData(pData[8], 2, 3) == 1){
                mCD_data.getItem_btn_random().setText("Disc Random");
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
            }else {
                mCD_data.getItem_btn_random().setText("Random ON");
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
            }

            if (Util.getData(pData[8],0) == 1){
                mCD_data.getItem_btn_temp_four().setBackground(R.drawable.radio_preset_p);
            }
        }
        if (pData[1] == (byte) 0xA8) {
            int size = pData[0];
            byte[] data = new byte[size];
            System.arraycopy(pData, 2, data, 0, size);
            String isoString = "";
            try {
                isoString = new String(data, "UTF-16LE");
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                Log.i(TAG, "0xA8 CD song name error. " + e.getMessage());
                e.printStackTrace();
            }
            mCD_data.getItem_tv_song_name().setText(isoString);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        sendTimeInfo();
    }

    Calendar calendar = null;
    Time time = null;
    int old_minute=-1;
    private void sendTimeInfo()
    {
        ContentResolver cv = null;
        String strTimeFormat =  null;
        time = new Time();
        time.setToNow();
        if(old_minute==time.minute)
        {
            calendar=null;
            time=null;
            return;
        }
        calendar = Calendar.getInstance();
        cv = CanApp.GetInstance().getContentResolver();
        strTimeFormat =  android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);

        byte []srcCmd=new byte[12];
        for(int index=0;index<srcCmd.length;index++)
        {
            srcCmd[index]=0x00;
        }
        srcCmd[0] = 0x0A;
        srcCmd[1] = (byte) 0xCB;
        srcCmd[3]=(byte) time.hour;
        srcCmd[4]=(byte) time.minute;
        if(strTimeFormat != null && strTimeFormat.equals("24"))
        {
            srcCmd[7]=0x01;
        }else
        {
            srcCmd[7]=0x00;
        }
        if(calendar.get(Calendar.YEAR)-2000>0)
        {
            srcCmd[8]=(byte) (calendar.get(Calendar.YEAR)-2000);
        }
        srcCmd[9]=(byte) (calendar.get(Calendar.MONTH)+1);
        srcCmd[10]=(byte) calendar.get(Calendar.DATE);

        old_minute=time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd=null;
        calendar=null;
        strTimeFormat=null;
        time=null;
        cv=null;
    }

    //语音控制
    @Override
    public void voiceCtrl(int voice_key) {
        super.voiceCtrl(voice_key);
        switch (voice_key){
            case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
                sendStringCmd("036A060101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
                sendStringCmd("036A060100");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
                sendStringCmd("036A060201");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
                sendStringCmd("036A060200");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
                sendStringCmd("036A060801");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
                sendStringCmd("036A060800");
                break;
            case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
                sendStringCmd("036A060F01");
                break;
            case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
                sendStringCmd("036A060F00");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
                sendStringCmd("036A060401");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
                sendStringCmd("036A060400");
                break;
            case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
                sendStringCmd("036A061001");
                break;
            case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
                sendStringCmd("036A061000");
                break;
            case VoiceCtrlContants.AIR_OPEN_AIR:
                sendStringCmd("036A062001");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR:
                sendStringCmd("036A062000");
                break;
            case VoiceCtrlContants.AIR_OPEN_AC:
                sendStringCmd("036A062101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AC:
                sendStringCmd("036A062100");
                break;
            case VoiceCtrlContants.AIR_FAN_ADD:
                sendStringCmd("036A062200");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC:
                sendStringCmd("036A062201");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
                sendStringCmd("036A062301");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
                sendStringCmd("036A062300");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
                sendStringCmd("036A062401");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
                sendStringCmd("036A062400");
                break;
            case VoiceCtrlContants.AIR_OPEN_AUTO:
                sendStringCmd("036A062501");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AUTO:
                sendStringCmd("036A062500");
                break;
            case VoiceCtrlContants.AIR_INNER_CYCLE:
                sendStringCmd("036A062600");
                break;
            case VoiceCtrlContants.AIR_OUT_CYCLE:
                sendStringCmd("036A062601");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
                sendStringCmd("036A062801");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
                sendStringCmd("036A062800");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
                sendStringCmd("036A062701");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
                sendStringCmd("036A062700");
                break;
            case VoiceCtrlContants.AIR_OPEN_DUAL:
                sendStringCmd("036A062901");
                break;
            case VoiceCtrlContants.AIR_CLOSE_DUAL:
                sendStringCmd("036A062900");
                break;
            case VoiceCtrlContants.AIR_PALL_WIND_MODE:
                sendStringCmd("036A062A00");
                break;
            case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
                sendStringCmd("036A062A01");
                break;
            case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
                sendStringCmd("036A062A02");
                break;
            case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
                sendStringCmd("036A062A03");
                break;
        }
    }

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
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

    ICarInfoItem item_0x32Date02= new CarInfoItem(); //发动机转速
    ICarInfoItem item_0x32Date04= new CarInfoItem(); //瞬时车速
    ICarInfoItem item_0x32Date09= new CarInfoItem(); //水温
    ICarInfoItem item_0x34Date04= new CarInfoItem(); //总里程
    ICarInfoItem item_0x34Date07= new CarInfoItem(); //单次平均油耗
    ICarInfoItem item_0x34Date09= new CarInfoItem(); //小计里程
    ICarInfoItem item_0x34Date12= new CarInfoItem(); //平均油耗
    ICarInfoItem item_0x18Date07= new CarInfoItem(); //右转向灯
    ICarInfoItem item_0x18Date06= new CarInfoItem(); //左转向灯
    ICarInfoItem item_0x18Date03= new CarInfoItem(); //右转向灯
    ICarInfoItem item_Gear= new CarInfoItem();  //档位
    ICarInfoItem item_UIcolor= new CarInfoItem();  //UI 颜色
    ICarInfoItem itemAngle = new CarInfoItem();

    ICarInfoItem itemRadio = new CarInfoItem();

    private void readCarInfo(byte[] pData, int size) {
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
            myCarInfoList.clear();
        }

        if(pData[1] == (byte)0x32){
            int mOilSpeed = Util.get2byteToInt(pData[4],pData[5]);
            int mSpeed = Util.get2byteToInt(pData[6],pData[7]);
            int mWaterTemp = (pData[11] & 0xff) - 40;

            String sOilSpeed = mOilSpeed+"";
            String sSpeed = mSpeed+"";
            String sWaterTemp = mWaterTemp + getStr(R.string.Centigrade);

            setICarInfoItem(item_0x32Date02,getStr(R.string.HWN_Rotation),sOilSpeed);
            setICarInfoItem(item_0x32Date04,getStr(R.string.raise_instant_speed),sSpeed);
            setICarInfoItem(item_0x32Date09,getStr(R.string.WaterTemperature),sWaterTemp);

        }else if(pData[1] == (byte)0x18){
            float m0x18Date07 = Util.getData(pData[3],7);
            float m0x18Date06 = Util.getData(pData[3],6);
            float m0x18Date03 = Util.getData(pData[3],3);

            String s0x18Date07 = getResult(m0x18Date07,0,getStr(R.string.OFF),getStr(R.string.ON));
            String s0x18Date06 = getResult(m0x18Date06,0,getStr(R.string.OFF),getStr(R.string.ON));
            String s0x18Date03 = getResult(m0x18Date03,0,getStr(R.string.OFF),getStr(R.string.ON));

            setICarInfoItem(item_0x18Date07,getStr(R.string.hw_gm_right_light),s0x18Date07);
            setICarInfoItem(item_0x18Date06,getStr(R.string.hw_gm_left_light),s0x18Date06);
            setICarInfoItem(item_0x18Date03,getStr(R.string.hw_cq_light_two),s0x18Date03);

            itemAngle.setTitle(getStr(R.string.str_front_rear_angle));
            if( (pData[11] & 0xff) == 0xff){
                itemAngle.setValue("--");
            }else {
                if( (pData[11] & 0xff) >= 0x01 && (pData[11] & 0xff) <= 0x1E) {
                    itemAngle.setValue(getStr(R.string.str_lean_forward) + " " + (pData[11] & 0xff) + "°");
                }else if( (pData[11] & 0xff) >= 0x80 && (pData[11] & 0xff) <= 0x9E){
                    int value = ((pData[11] & 0xff) - 0x80) + 1;
                    itemAngle.setValue(getStr(R.string.str_reclining) + " " + value + "°");
                }
            }
            if (!myCarInfoList.contains(itemAngle)) {
                myCarInfoList.add(itemAngle);
            }

            front_left_tpms.setTempStr((pData[4] & 0xff) - 40  + getStr(R.string.Centigrade));
            front_right_tpms.setTempStr((pData[5] & 0xff) - 40  + getStr(R.string.Centigrade));
            rear_left_tpms.setTempStr((pData[6] & 0xff) - 40  + getStr(R.string.Centigrade));
            rear_right_tpms.setTempStr((pData[7] & 0xff) - 40  + getStr(R.string.Centigrade));
            mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
            NotifyUI(mCanbusData, 0);
        }else if(pData[1] == (byte)0x12){
            int mGear = Util.get1byteToShort(pData[3]);
            int mUIcolor = Util.get1byteToShort(pData[11]);

            String sGear = getResult(mGear,getStr(R.string.od_carinfo_p),getStr(R.string.od_carinfo_n),getStr(R.string.od_carinfo_r),getStr(R.string.od_carinfo_d));
            String sUIcolor = getResult(mUIcolor,getStr(R.string.raise_hd_color_blue),getStr(R.string.bnr_atmos_lamp_blue1),getStr(R.string.pink),getStr(R.string.yellow));

            setICarInfoItem(item_Gear,getStr(R.string.HWN_Gear),sGear);
            setICarInfoItem(item_UIcolor,"UI"+getStr(R.string.str_atmosphere_color),sUIcolor);
        }else if(pData[1] == (byte) 0x84){
            String strBand = "";
            String unit = "";
            if( (pData[2] & 0xff) == 0x00){
                strBand = "FM";
            }else if( (pData[2] & 0xff) == 0x01 ){
                strBand = "AM";
                unit = "KHz";
            }else if( (pData[2] & 0xff) == 0x02 ){
                strBand = "FM1";
                unit = "MHz";
            }else if( (pData[2] & 0xff) == 0x03 ){
                strBand = "FM2";
                unit = "MHz";
            }else if( (pData[2] & 0xff) == 0x04 ){
                strBand = "MW";
            }else if( (pData[2] & 0xff) == 0x05 ){
                strBand = "LW";
            }

            float value = 0.0f;
            if( (pData[2] & 0xff) == 0x02
            || (pData[2] & 0xff) == 0x03 ){
                value =  ((pData[4] & 0xff) * 255 + (pData[3] & 0xff)) * 0.01f;
            }else {
                value =  (pData[4] & 0xff) * 255 + (pData[3] & 0xff);
            }

            String status = "";
            if( (pData[7] & 0xff) == 0x01){
                status = "SEEK+";
            }else if( (pData[7] & 0xff) == 0x02){
                status = "SEEK-";
            }else if( (pData[7] & 0xff) == 0x03){
                status = "Auto Seek";
            }else if( (pData[7] & 0xff) == 0x04){
                status = "Tune +";
            }else if( (pData[7] & 0xff) == 0x05){
                status = "Tune -";
            }else if( (pData[7] & 0xff) == 0x06){
                status = "SCAN";
            }

            setICarInfoItem(itemRadio,getStr(R.string.tuner_band),strBand + " " + value + unit + " " + status);
            doCarRadioInfo(pData,size);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }
    private int mScanStauts = 0;
    private void doCarRadioInfo(byte[] pData, int size){
        if(pData[2] == 0x02){
            mRadioData.getItem_tv_type().setText("FM1");
            mRadioData.getItem_tv_freq().setText(String.format("%.1f",Util.get2byteToInt(pData[4],pData[3]) * 0.01f) + "");
        } else if(pData[2] == 0x03){
            mRadioData.getItem_tv_type().setText("FM2");
            mRadioData.getItem_tv_freq().setText(String.format("%.1f",Util.get2byteToInt(pData[4],pData[3]) * 0.01f) + "");
        } else if(pData[2] == 0x01){
            mRadioData.getItem_tv_type().setText("AM");
            mRadioData.getItem_tv_freq().setText( Util.get2byteToInt(pData[4],pData[3]) + "");
        } else if(pData[2] == 0x00){
            mRadioData.getItem_tv_type().setText("FM");
            mRadioData.getItem_tv_freq().setText(String.format("%.1f",Util.get2byteToInt(pData[4],pData[3]) * 0.01f) + "");
        }
        for (int i = 0; i < 6; i++) {
            mRadioData.getList_preset_item().get(i).setChecked(false);
            mRadioData.getList_preset_item().get(i).setBackground(R.drawable.radio_preset_n);
        }
        int selectIndex = pData[5];
        if (selectIndex >= 1 && selectIndex <= 6) {
            mRadioData.getList_preset_item().get(selectIndex - 1).setChecked(true);
            mRadioData.getList_preset_item().get(selectIndex - 1).setBackground(
                    R.drawable.radio_preset_p);
        }

        if(Util.getData(pData[6],7) == 1){
            mRadioData.getItem_status_as().setBackground(R.drawable.btn_status_as_p);
        }else {
            mRadioData.getItem_status_as().setBackground(R.drawable.btn_status_as_n);
        }

        int st=Util.getData(pData[6],6);
        if(st==1){
            mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_p);
        }else{
            mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_n);
        }

        if((pData[7] & 0xff) == 0x01){
            mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekup_p);
        }else {
            mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekup_n);
        }
        if((pData[7] & 0xff) == 0x02){
            mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekdown_p);
        }else {
            mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekdown_n);
        }
        if((pData[7] & 0xff) == 0x03){
            mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_ps_p);
        }else {
            mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_ps_n);
        }

        if((pData[7] & 0xff) == 0x04){
            mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekup_p);
        }else {
            mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekup_n);
        }
        if((pData[7] & 0xff) == 0x05){
            mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekdown_p);
        }else {
            mRadioData.getItem_status_scan().setBackground(R.drawable.radio_seekdown_n);
        }

        if((pData[7] & 0xff) == 0x06){
            mScanStauts = 1;
            mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_p);
        }else {
            mScanStauts = 0;
            mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_n);
        }

        mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
        NotifyUI(mCanbusData,0);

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


    private I_Radio_Item item_temp = null;
    private void writePresetValue(int position, int value, int type) {
        item_temp = mRadioData.getList_preset_item().get(position - 1);
        if (type == 0) {
            item_temp.setText(value  + "");
        } else {
            float sum = value * 0.1f;
            item_temp.setText(String.format("%.1f",sum) + "");
        }
    }
    @Override
    public RadioData getRadioData() {
        return mRadioData;
    }
    RadioData mRadioData;
    private void initRadio() {
        mRadioData=new RadioData();
        mRadioData.setItem_tv_freq(new RadioItem());
        mRadioData.getItem_tv_freq().setVisible(true);

        mRadioData.setItem_tv_type(new RadioItem());
        mRadioData.getItem_tv_type().setVisible(true);
        mRadioData.getItem_tv_type().setTextSize(30);

        mRadioData.setItem_tv_unit(new RadioItem());
        mRadioData.getItem_tv_unit().setVisible(true);
        mRadioData.getItem_tv_unit().setTextSize(30);

        mRadioData.setNum_preset(6);
        ArrayList<I_Radio_Item> list_pre_item=new ArrayList<I_Radio_Item>();
        for(int index =0;index<mRadioData.getNum_preset();index++){
            I_Radio_Item item=new RadioItem();
            item.setVisible(true);
            list_pre_item.add(item);
        }
        mRadioData.setList_preset_item(list_pre_item);

        mRadioData.setItem_status_rds(new RadioItem());
        mRadioData.getItem_status_rds().setVisible(false);

        mRadioData.setItem_status_scan(new RadioItem());
        mRadioData.getItem_status_scan().setVisible(true);

        mRadioData.setItem_status_stereo(new RadioItem());
        mRadioData.getItem_status_stereo().setVisible(true);

        mRadioData.setItem_status_ps(new RadioItem());
        mRadioData.getItem_status_ps().setVisible(false);

        mRadioData.setItem_tv_temp(new RadioItem());
        mRadioData.getItem_tv_temp().setVisible(false);

        mRadioData.setItem_status_as(new RadioItem());
        mRadioData.getItem_status_as().setVisible(false);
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

    private String getResult(float value ,String str1, String str2, String str3, String str4) {
        String mResult = null;
        if(value == 1){
            mResult = str1;
        }else if(value == 2){
            mResult = str2;
        }else if(value == 3){
            mResult = str3;
        }else if(value == 4){
            mResult = str4;
        }else{
            mResult = getStr(R.string.HDF1_INVALUE);
        }
        return mResult;
    }

    private boolean isHARRIER(){ //YHF 这几款车同种功能
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22HARRIER
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22KLUGER
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22Corolla_Cross
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_TOYOTA_HW_22Frontlander){
            return true;
        }
        return false;
    }

    @Override
    public void callBackOnCDClick(View v) {
        super.callBackOnCDClick(v);
        byte[] data = new byte[4];
        data[0] = 0x02;
        data[1] = (byte) 0xF2;
        switch (v.getId()){
            case R.id.btn_play:
                data[2] = 0x01;
                data[3] = 0x00;
                break;
            case R.id.btn_pause:
                data[2] = 0x02;
                data[3] = 0x00;
                break;
            case R.id.btn_repeat:
                data[2] = 0x03;
                if(mCD_data.getItem_btn_repeat().getText().equals("Repeat OFF")){
                    data[3] = 0x01;
                }else if(mCD_data.getItem_btn_repeat().getText().equals("Repeat ON")){
                    data[3] = 0x02;
                }else{
                    data[3] = 0x00;
                }
                break;
            case R.id.btn_temp_one:
                data[2] = 0x04;
                if(mCD_data.getItem_btn_temp_one().getText().equals("Scan OFF")){
                    data[3] = 0x01;
                }else if(mCD_data.getItem_btn_temp_one().getText().equals("Scan ON")){
                    data[3] = 0x02;
                }else {
                    data[3] = 0x00;
                }
                break;
            case R.id.btn_random:
                data[2] = 0x05;
                if(mCD_data.getItem_btn_random().getText().equals("Random OFF")){
                    data[3] = 0x01;
                }else if(mCD_data.getItem_btn_random().getText().equals("Random ON")){
                    data[3] = 0x02;
                }else{
                    data[3] = 0x00;
                }
                break;
            case R.id.btn_seek_down:
                data[2] = 0x06;
                data[3] = 0x00;
                break;
            case R.id.btn_seek_up:
                data[2] = 0x06;
                data[3] = 0x01;
                break;
            case R.id.btn_temp_two:
                data[2] = 0x07;
                data[3] = 0x01;
                break;
            case R.id.btn_temp_three:
                data[2] = 0x07;
                data[3] = 0x00;
                break;
            case R.id.btn_pre:
                data[2] = 0x08;
                data[3] = 0x00;
                break;
            case R.id.btn_next:
                data[2] = 0x08;
                data[3] = 0x01;
                break;
            case R.id.btn_temp_four:
                data[2] = 0x11;
                data[3] = 0x00;
                break;
            case R.id.btn_temp_five:
                data[2] = 0x16;
                data[3] = 0x00;
                break;
            case R.id.btn_temp_six:
                data[2] = 0x17;
                data[3] = 0x00;
                break;
            case R.id.btn_temp_eight:
                data[2] = 0x18;
                data[3] = 0x00;
                break;
            case R.id.btn_temp_nine:
                data[2] = 0x19;
                data[3] = 0x00;
                break;
            case R.id.btn_temp_ten:
                data[2] = 0x1A;
                data[3] = 0x00;
                break;
        }
        sendCmdToCan(data, data.length);
    }

    @Override
    public void deal360() {
        super.deal360();
        sendStringCmd("03FAFF0601");
        sendStringCmd("03FAFF0600");
        handle360Video(true);
    }
}
