package com.hcn.autocan.raise.Peugeot;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanMessageWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.CanRaiseMassageWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.atmospherelamp.AtmosphereLampFragmet;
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
import com.hcn.autocan.hiworld.peugeot.ISpeedItem;
import com.hcn.autocan.hiworld.peugeot.SpeedItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.hiworld.warn.IWarnItem;
import com.hcn.autocan.hiworld.warn.WarnFragment;
import com.hcn.autocan.hiworld.warn.WarnItem;
import com.hcn.autocan.raise.Peugeot.dvr.PeugeotDvrFloatWindowManager;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.text.format.Time;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.hcn.common.*;

/**
 * 2018-09-30
 * 2021-10-26 单位转换 按语言转换未实现
 */
public class Decoder_Raise_Peugeot extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "raise Peugeot-->";
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    CanMessageWindow nCanMessageWindow = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;
    SharedPreferencesUtil mSharedPreferencesUtil = null;
    int mHaveRightVedio = 0;
    private CanBusDataRaise_Peugeot mCanbusData;

    //座椅按摩弹窗
    CanRaiseMassageWindow canRaiseMassageWindow = null;

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
//			R.id.air_set_fornt_heat,
//			R.id.air_set_back_heat,
            R.id.air_set_steer,
//			R.id.air_set_cycle_btn,
            R.id.air_set_max_front,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat};

    int[] VISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_wind_up,
            R.id.air_set_WindIntensity,
            R.id.air_aqs, R.id.air_set_rear_switch,
            R.id.air_set_wind_mode,

            // R.id.air_set_left_heat, R.id.air_set_right_heat,
            // R.id.air_set_left_chair_wind, R.id.air_set_right_chair_wind
    };

    int[][] Menu = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_warn, R.string.main_canwarn},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_car_pc, R.string.hw_bk_carpc},
            {R.drawable.can_speed, R.string.hw_bk_speed_set},
            {R.drawable.can_eq, R.string.main_caneq},
            { R.drawable.can_info, R.string.main_carinfo }
    };


    int[][] Menu3008 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_car_pc, R.string.hw_bk_carpc},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_dvr, R.string.main_dvr},
            {R.drawable.can_panorama, R.string.raz_chAn_cam},
            { R.drawable.can_info, R.string.main_carinfo }
    };

    int[][] Menu408 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_car_pc, R.string.hw_bk_carpc},
            {R.drawable.can_speed, R.string.hw_bk_speed_set},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_panorama, R.string.raz_chAn_cam},
            { R.drawable.can_info, R.string.main_carinfo }
    };

    int[][] Menu_407 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            { R.drawable.can_info, R.string.main_carinfo }
    };

    int[][] Menu_Opel = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_car_pc, R.string.hw_bk_carpc},
            {R.drawable.can_warn, R.string.main_canwarn},
            {R.drawable.can_speed, R.string.hw_bk_speed_set},
            {R.drawable.can_eq, R.string.main_caneq},
            { R.drawable.can_info, R.string.main_carinfo }
    };
    private UIEQDataInfo mEqDataInfo = null;

    @Override
    public int[][] getMainMenuItemData() {

        if (AutoCanBusType.eCBT_RAISE_Peugeot_407 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot_407_CD == CanApp.getCanBusType()) {
            return Menu_407;
        }

        if (AutoCanBusType.eCBT_RAISE_Peugeot3008 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot3008_Screen == CanApp.getCanBusType()) {
            return Menu3008;
        }
        if (AutoCanBusType.eCBT_RAISE_19Peugeot408 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot_2014_408_NO_AIR == CanApp.getCanBusType()) {
            return Menu408;
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_22_CROSSLAND
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_22_COSRA_F
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_21_COMBO
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_22_MOKKA) {
            return Menu_Opel;
        }

        if (AutoCanBusType.eCBT_RAISE_Peugeot2008 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_DS5LS == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_C4L == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot_2013_C4L_NO_AIR == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_14Peugeot408 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_shijia == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_16Peugeot308 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot4008 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot508L == CanApp.getCanBusType()) {
        } else {//不是这些车型屏蔽车速设置
            Menu[4][0] = 0;
        }
        if (AutoCanBusType.eCBT_RAISE_Peugeot2008 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_14Peugeot408 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_19Peugeot408 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot_2014_408_NO_AIR == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_16Peugeot308 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot4008 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot508L == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_PeugeotRZC_C3_NoAIR == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot_2021_2023_C3 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot_FuKang_ES600 == CanApp.getCanBusType()
        ) {
        } else {//不是这几个车型，屏蔽空调控制
            Menu[2][0] = 0;
        }
        //Menu[1][0] = 0;
        return Menu;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
        if (imageID == R.drawable.can_car_pc) {
            canActivity.switchFragment(Raise_CarPCFragment.class.getName());
        }
        if (imageID == R.drawable.can_warn) {
            canActivity.switchFragment(WarnFragment.class.getName());
        }
        if (imageID == R.drawable.can_speed) {
            canActivity.switchFragment(Raise_MemSpeedFragment.class.getName());
        }
        if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class.getName());
        }
        if (imageID == R.drawable.can_dvr) {
            PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
            PeugeotDvrFloatWindowManager.getInstance().init(mServiceContext);
            PeugeotDvrFloatWindowManager.getInstance().showDvrView();
        }
        if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
        if (imageID == R.drawable.can_panorama) {
            handle360Video(true);
            sendStringCmd("04A801");
        }
    }

    public Decoder_Raise_Peugeot(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        air_obj_rear = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                air_obj_rear);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
                this);
        mRadarVedioView.SetRadarDisplay(0, true);

        canRaiseMassageWindow = new CanRaiseMassageWindow(R.layout.raise_massage_layout, new CanRaiseMassageWindow.RaiseMassageCallBack() {
            @Override
            public void checkboxStatus(int type, int value) {
                sendMassegeCmd(type, 0, value);
            }

            @Override
            public void btnStatus(int type, int value) {
                sendMassegeCmd(type, 1, value);
            }
        });

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_19Peugeot408||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_14_present_408
                || AutoCanBusType.eCBT_RAISE_Peugeot_2014_408_NO_AIR == CanApp.getCanBusType()
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot3008
                || AutoCanBusType.eCBT_RAISE_Peugeot3008_Screen == CanApp.getCanBusType()) {
            /**add 360 camera**/
            mRadarOnClick = new ChangAnRadarOnClick();
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
            mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
                @Override
                public void OnTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                            layout_360_ctrl = null;
                            imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                            imgv.setVisibility(View.GONE);
                            Button btn = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                            btn.setVisibility(View.GONE);
                            Button btn1 = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                            btn1.setVisibility(View.GONE);
                            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setVisibility(View.GONE);
                            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setVisibility(View.GONE);
                            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setVisibility(View.GONE);
                            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setVisibility(View.GONE);
                            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot3008
                                    || AutoCanBusType.eCBT_RAISE_Peugeot3008_Screen == CanApp.getCanBusType()) {
                                Button btnTemp;
                                btnTemp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                                btnTemp.setText(getStr(R.string.str_baic_front));
                                btnTemp.setVisibility(View.VISIBLE);
                                btnTemp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                                btnTemp.setText("360°");
                                btnTemp.setVisibility(View.VISIBLE);
                                btnTemp = mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                                btnTemp.setText(getStr(R.string.str_baic_rear));
                                btnTemp.setVisibility(View.VISIBLE);
                            }
                            //Peugoet
                            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_19Peugeot408||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_14_present_408
                                    || AutoCanBusType.eCBT_RAISE_Peugeot_2014_408_NO_AIR == CanApp.getCanBusType()) {
                                bt_standard = (Button) mRadarVedioView.getLayout().findViewById(R.id.quanjing_standard);
                                bt_180view = (Button) mRadarVedioView.getLayout().findViewById(R.id.quanjing_180view);
                                bt_largerview = (Button) mRadarVedioView.getLayout().findViewById(R.id.quanjing_largerview);
                                bt_autoview = (Button) mRadarVedioView.getLayout().findViewById(R.id.quanjing_autoview);
                                bt_standard.setVisibility(View.VISIBLE);
                                bt_180view.setVisibility(View.VISIBLE);
                                bt_largerview.setVisibility(View.VISIBLE);
                                bt_autoview.setVisibility(View.VISIBLE);
                            }
//	                    mRadarVedioView.getLayout().findViewById(R.id.quanjing_standard).setVisibility(View.VISIBLE);
//	                    mRadarVedioView.getLayout().findViewById(R.id.quanjing_180view).setVisibility(View.VISIBLE);
//	                    mRadarVedioView.getLayout().findViewById(R.id.quanjing_largerview).setVisibility(View.VISIBLE);
//	                    mRadarVedioView.getLayout().findViewById(R.id.quanjing_autoview).setVisibility(View.VISIBLE);

                            ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE);
                            camera_close = null;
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
        nCanMessageWindow = new CanMessageWindow(R.layout.can_warning_layout);
        nCanMessageWindow.setTextSize(25);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanBusDataRaise_Peugeot();
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_TY_Citroen) {
            mCanbusData.instant_speed_show = 1;
        }
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initAirPreset();
        initSetting();
        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxBalance = 15;
            mEqDataInfo.m_bMaxTre = 14;
            mEqDataInfo.m_bMaxBass = 14;
            mEqDataInfo.m_bMaxMid = 14;

            mEqDataInfo.m_bSubwooferInsteadVol = true;
            mEqDataInfo.m_bMaxCurrVol = 6;//替代Subwoofer
            mEqDataInfo.m_bMedCurrVol = 3;
            mEqDataInfo.title_Volume = R.string.subwoofer;

            mEqDataInfo.m_bHaveMute = true;//用来替代Loudness开关
            mEqDataInfo.title_Mute = getStr(R.string.loudness);
            mEqDataInfo.m_bHaveSurroundSound = true;//用来替代VolumeLinkedSpeed开关
            mEqDataInfo.title_Surround = R.string.jeep_SpeedOfLinkage;
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;//用来替代音效模式选择
            mEqDataInfo.title_SpeedOfLinkgae = R.string.sound_effect;
            mEqDataInfo.m_bHaveOnOffTemp = true;//用来替代CentrikSpeaker开关
            mEqDataInfo.title_OffOn = R.string.centrik_speaker;

            mEqDataInfo.m_bHaveReset = false;
            mEqDataInfo.m_bHaveBoom = false;

            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }

        //new Thread(myRunnable).start();

    }

    @Override
    public void ConnectCanBox(boolean connect) {
        if (connect) {
            RequestData();
        }
    }

    @Override
    public void RequestData() {
        byte[] requestData = new byte[3];
        requestData[0] = 0x04;
        requestData[1] = (byte) 0x8F;
        requestData[2] = (byte) 0x7F;
        sendCmdToCan(requestData, requestData.length);
        requestData[2] = (byte) 0x33;
        sendCmdToCan(requestData, requestData.length);
        requestData[2] = (byte) 0x34;
        sendCmdToCan(requestData, requestData.length);
        requestData[2] = (byte) 0x35;
        sendCmdToCan(requestData, requestData.length);
        requestData[2] = (byte) 0x38;
        sendCmdToCan(requestData, requestData.length);
        sendCarType();
    }

    private void sendCarType() {
        //主动发一次车型配置
        int type = (int) new SharedPreferencesUtil(mServiceContext).get("PSA_CAR_TYPE", 0);
        byte[] data = new byte[5];
        data[0] = 0x06;
        data[1] = (byte) 0xA7;
        data[3] = (byte) type;
        data[4] = 0x00;
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot3008) {
            data[2] = 0x00;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_19Peugeot408
        ) {
            data[2] = 0x01;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot4008) {
            data[2] = 0x02;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_PSA_BRAZIL_C4) {
            data[2] = 0x04;
        } else if (AutoCanBusType.eCBT_RAISE_Peugeot3008_Screen == CanApp.getCanBusType()) {
            data[2] = 0x05;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_FuKang_ES600) {
            data[2] = 0x06;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_22_CROSSLAND
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_22_COSRA_F
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_21_COMBO
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_22_MOKKA) {
            data[2] = 0x07;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_14Peugeot408) {
            data[2] = 0x08;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_PeugeotRZC_C3_NoAIR
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_2022_ES600_NO_AIR
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_2014_408_NO_AIR
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_2013_C4L_NO_AIR
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_14_present_408
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_2014_present_C4L_NOAIR
        ) {
            data[2] = 0x50;
        } else {
            data[2] = 0x03;
        }
        sendCmdToCan(data, data.length);
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanBusDataRaise_Peugeot();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;
    private byte[] airArr = null;
    private byte[] setArr1 = null;
    private byte[] setArr2 = null;

    private int flag_rear = 0;
    private byte[] eqArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[2]) {
            case 0x01:
                readLight(pData);
                break;
            case 0x02:
                if (pData[3] == 0x00) {
                    handleSWCRelease(mCurrentSWCKeyCode);
                } else {
                    handleSWCPress(pData[3] & 0xff);
                }
                break;
            case 0x21:
                if (!Util.checkDiff(pData, airArr, pData[1], 3)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x22://空调预设状态
                readAirPreset(pData);
                break;
            case 0x32:
                ReadRadarInfo(pData, size);
                break;
            case 0x33:
            case 0x34:
            case 0x35:
                ReadCarPcInfo(pData, size);
                break;
            case 0x38:
                if (!Util.checkDiff(pData, setArr1, pData[1], 3)) {
                    return false;
                }
                ReadDoorInfo(pData, size);
                ReadSettingInfo(pData, size);
                setArr1 = pData;
                break;
            case 0x27:
//			ReadSettingInfo(pData, size);
                readLanguageSet(pData);
                break;
            case 0x29:
                readAngleInfo(pData[3], pData[4]);
                break;
            case 0x37:
                ReadWarnInfo(pData, size);
                break;
            case (byte) 0x7F:
                ReadVersionInfo(pData, size);
                break;
            case 0x36:
                ReadAirInfo(pData, size);
                break;
            case 0x3B:
            case 0x3D:
                ReadSpeedInfo(pData, size);
                break;
            case 0x3F:
                readSpeedWindows(pData);
                break;
            case 0x40:
                read360State(pData, size);
                break;
            case 0x41:
                if (!Util.checkDiff(pData,setArr2 , pData[1], 3)) {
                    return false;
                }
                readSettingInfo2(pData);
                setArr2 = pData;
                break;
            case 0x43:
                readChairInfo(pData, size);
                break;
            case 0x4E:
                readInCarInfo(pData);
            case 0x60:
            case 0x61:
                readDvrInfo(pData);
                break;
            case 0x54:
                readSource(pData);
                break;
            case 0x4F://油动驾驶模式状态
                readDriveStatus(pData);
                break;
            case 0x50:
            case 0x51:
            case 0x52:
            case 0x53:
                break;
        }

        return false;
    }
    private void readSpeedWindows(byte[] pData){
        if (Util.getData(pData[3],7)==0x01){
            if (Util.getData(pData[3],6)==0x01){
                nCanMessageWindow.strWarning=getStr(R.string.peugeot_speed_limit)+"\n"+getStr(R.string.PeugeotCruiseSpeed);
                nCanMessageWindow.Refresh(3000);
            }else {
                nCanMessageWindow.strWarning=getStr(R.string.peugeot_speed_limit);
                nCanMessageWindow.Refresh(3000);
            }
        }else  if (Util.getData(pData[3],6)==0x01){
            nCanMessageWindow.strWarning=getStr(R.string.PeugeotCruiseSpeed);
            nCanMessageWindow.Refresh(3000);
        }else {
                nCanMessageWindow.Hide();
        }
    }

    public void readAirPreset(byte[] pData){
        item_air_preset_on.setItemIndex(Util.getData(pData[3],7));
        item_monday.setItemIndex(Util.getData(pData[3],6));
        item_tuesday.setItemIndex(Util.getData(pData[3],5));
        item_wednesday.setItemIndex(Util.getData(pData[3],4));
        item_thursday.setItemIndex(Util.getData(pData[3],3));
        item_friday.setItemIndex(Util.getData(pData[3],2));
        item_saturday.setItemIndex(Util.getData(pData[3],1));
        item_sunday.setItemIndex(Util.getData(pData[3],0));
        preset_min1=pData[4]&0xff;
        preset_min2=pData[5]&0xff;
        int sum=preset_min1*256+preset_min2;
        item_sum_minute.setShowValue(sum/60+":"+sum%60);
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    ICarInfoItem item_Oil_drv_status=new CarInfoItem();
    public void readDriveStatus(byte[] pData){
        item_Oil_drv_status.setTitle(getStr(R.string.str_oil_drv_status));
        if (Util.getData(pData[2],4,7)==0x00){
            item_Oil_drv_status.setValue(getStr(R.string.Standard));
        }else  if (Util.getData(pData[2],4,7)==0x01){
            item_Oil_drv_status.setValue(getStr(R.string.esp)+getStr(R.string.close));
        }else  if (Util.getData(pData[2],4,7)==0x02){
            item_Oil_drv_status.setValue(getStr(R.string.str_sand));
        }else  if (Util.getData(pData[2],4,7)==0x03){
            item_Oil_drv_status.setValue(getStr(R.string.str_muddy_road));
        }else  if (Util.getData(pData[2],4,7)==0x04){
            item_Oil_drv_status.setValue(getStr(R.string.snaow));
        }
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }
        if (!myCarInfoList.contains(item_Oil_drv_status)){
            myCarInfoList.add(item_Oil_drv_status);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }
    public void readLight(byte[] pData){
        item_light_adj.setShowValue(Integer.toString(pData[4]));
    }

    private void readInCarInfo(byte[] pData) {
        item8501.setItemIndex(Util.getData(pData[3], 6, 7));
        item8502.setItemIndex(Util.getData(pData[4], 0, 7));
        item8503.setItemIndex(Util.getData(pData[5], 0, 7));
        item8504.setItemIndex(Util.getData(pData[6], 0, 7));
        item8505.setItemIndex(Util.getData(pData[7], 0, 7));
        item850602.setItemIndex(Util.getData(pData[8], 4, 5));
        item850601.setItemIndex(Util.getData(pData[8], 0, 3) - 1);
        item850702.setItemIndex(Util.getData(pData[9], 4, 5));
        item850701.setItemIndex(Util.getData(pData[9], 0, 3) - 1);

        if (Util.getData(pData[8], 7) == 1 || Util.getData(pData[9], 7) == 1) {
            if (Util.getData(pData[8], 7) == 1) {
                //主驾驶座椅
                canRaiseMassageWindow.type = 0;
                canRaiseMassageWindow.setBtnStatus(Util.getData(pData[8], 4, 5));
                canRaiseMassageWindow.setCheckBoxStatus(Util.getData(pData[8], 0, 3) - 1);
            } else if (Util.getData(pData[9], 7) == 1) {
                //副驾驶座椅
                canRaiseMassageWindow.type = 1;
                canRaiseMassageWindow.setBtnStatus(Util.getData(pData[9], 4, 5));
                canRaiseMassageWindow.setCheckBoxStatus(Util.getData(pData[9], 0, 3) - 1);
            }
            canRaiseMassageWindow.RefreshWithoutTimeout();
        } else {
            canRaiseMassageWindow.Hide();
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);

    }

    private void readChairInfo(byte[] pData, int size) {
        if (Util.getData(pData[3], 7) == 1 || Util.getData(pData[4], 7) == 1) {
            if (Util.getData(pData[3], 7) == 1) {
                //主驾驶座椅
                canRaiseMassageWindow.type = 0;
                if (Util.getData(pData[3], 6) == 0) {
                    canRaiseMassageWindow.setBtnStatus(0);
                } else {
                    canRaiseMassageWindow.setBtnStatus(Util.getData(pData[3], 4, 5) + 1);
                }
                canRaiseMassageWindow.setCheckBoxStatus(Util.getData(pData[3], 0, 3) - 1);
            } else if (Util.getData(pData[4], 7) == 1) {
                //副驾驶座椅
                canRaiseMassageWindow.type = 1;

                if (Util.getData(pData[4], 6) == 0) {
                    canRaiseMassageWindow.setBtnStatus(0);
                } else {
                    canRaiseMassageWindow.setBtnStatus(Util.getData(pData[4], 4, 5) + 1);
                }
                canRaiseMassageWindow.setCheckBoxStatus(Util.getData(pData[4], 0, 3) - 1);
            }
            canRaiseMassageWindow.RefreshWithoutTimeout();
        } else {
            canRaiseMassageWindow.Hide();
        }
    }

    private void readSource(byte[] pData) {
        byte[] cmdData = new byte[4];
        cmdData[0] = (byte) 0x05;
        cmdData[1] = (byte) 0xC6;
        cmdData[2] = pData[2];
        if (pData[2] == 0x01) {
            cmdData[3] = pData[5];
        } else if (pData[2] == 0x02 || pData[2] == 0x03) {
            cmdData[3] = pData[8];
        } else {
            cmdData[3] = 0x04;
        }
        sendCmdToCan(cmdData, cmdData.length);
    }

    ArrayList<ISpeedItem> speedList = null;
    ISpeedItem speedItem = null;

    private void ReadSpeedInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (speedList == null) {
            speedList = new ArrayList<ISpeedItem>();
        }

        if (speedItem == null) {
            speedItem = new SpeedItem();
        }

        if (pData[2] == (byte) 0x3B) {

            mCanbusData.setMem_start(Util.getData(pData[3], 7, 7) == 1 ? true
                    : false);

            addItem(mCanbusData.getMemSpeedTitle()[0],
                    Util.get1byteToShort(pData[4]),
                    Util.getData(pData[3], 6, 6) == 1 ? true : false);
            addItem(mCanbusData.getMemSpeedTitle()[1],
                    Util.get1byteToShort(pData[5]),
                    Util.getData(pData[3], 5, 5) == 1 ? true : false);
            addItem(mCanbusData.getMemSpeedTitle()[2],
                    Util.get1byteToShort(pData[6]),
                    Util.getData(pData[3], 4, 4) == 1 ? true : false);
            addItem(mCanbusData.getMemSpeedTitle()[3],
                    Util.get1byteToShort(pData[7]),
                    Util.getData(pData[3], 3, 3) == 1 ? true : false);
            addItem(mCanbusData.getMemSpeedTitle()[4],
                    Util.get1byteToShort(pData[8]),
                    Util.getData(pData[3], 2, 2) == 1 ? true : false);
        }

        if (pData[2] == (byte) 0x3D) {
            addItem(mCanbusData.getCruSpeedTitle()[0],
                    Util.get1byteToShort(pData[3]), true);
            addItem(mCanbusData.getCruSpeedTitle()[1],
                    Util.get1byteToShort(pData[4]), true);
            addItem(mCanbusData.getCruSpeedTitle()[2],
                    Util.get1byteToShort(pData[5]), true);
            addItem(mCanbusData.getCruSpeedTitle()[3],
                    Util.get1byteToShort(pData[6]), true);
            addItem(mCanbusData.getCruSpeedTitle()[4],
                    Util.get1byteToShort(pData[7]), true);
            addItem(mCanbusData.getCruSpeedTitle()[5],
                    Util.get1byteToShort(pData[8]), true);
            addItem(mCanbusData.getSpeedLimitTitle()[0],
                    Util.get1byteToShort(pData[9]), true);
            addItem(mCanbusData.getSpeedLimitTitle()[1],
                    Util.get1byteToShort(pData[10]), true);
            addItem(mCanbusData.getSpeedLimitTitle()[2],
                    Util.get1byteToShort(pData[11]), true);
            addItem(mCanbusData.getSpeedLimitTitle()[3],
                    Util.get1byteToShort(pData[12]), true);
            addItem(mCanbusData.getSpeedLimitTitle()[4],
                    Util.get1byteToShort(pData[13]), true);
            addItem(mCanbusData.getSpeedLimitTitle()[5],
                    Util.get1byteToShort(pData[14]), true);
        }
        speedItem = null;
        mCanbusData.setSpeedList(speedList);
        mCanbusData.setRefreshType(CanBaseData.CanSpeedType);
        NotifyUI(mCanbusData, pData[1]);
    }

    public void addItem(String title, int value, boolean check) {
        int index = findIndex(speedList, title);
        if (index != -1) {
            speedList.get(index).setTitle(title);
            speedList.get(index).setValue(Util.get1byteToShort(value));
            speedList.get(index).setChecked(check);
        } else {
            speedItem = new SpeedItem();
            speedItem.setTitle(title);
            speedItem.setValue(Util.get1byteToShort(value));
            speedItem.setChecked(check);
            speedList = addToSpeedList(speedList, speedItem);
            speedItem = null;
        }

    }

    public int findIndex(ArrayList<ISpeedItem> speedList, String title) {
        if (speedList == null) {
            return -1;
        }
        if (speedList.size() == 0) {
            return -1;
        }

        for (int index = 0; index < speedList.size(); index++) {
            if (speedList.get(index).getTitle().equals(title)) {
                return index;
            }
        }
        return -1;
    }

    public ArrayList<ISpeedItem> addToSpeedList(
            ArrayList<ISpeedItem> speedList, ISpeedItem menu) {
        // 元素不为空，且一级菜单为空，则直接添加
        if (speedList.size() == 0) {
            speedList.add(menu);
            return speedList;
        }

        // 菜单已经存在，则不添加。
        for (int i = 0; i < speedList.size(); i++) {
            if (speedList.get(i).getTitle().equals(menu.getTitle())) {
                return speedList;
            }
        }
        // 有元素才添加
        speedList.add(menu);
        return speedList;
    }

    /**
     * @param pData
     */
    private void readLanguageSet(byte[] pData) {
        if (pData[3] >= 0 && pData[3] <= 31) {
            itemLanguage27.setItemIndex(pData[3] & 0xFF);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        item_rear_wiper.setItemIndex(Util.getData(pData[4], 7, 7));
        item_driver_assistance.setItemIndex(Util.getData(pData[4], 6, 6));
        item_driver_assistance_2.setItemIndex(Util.getData(pData[4], 3, 3));
        item_temp_unit.setItemIndex(Util.getData(pData[4], 5, 5));
        item_doorself_locking.setItemIndex(Util.getData(pData[4], 4, 4));
        item_central_door_lock.setItemIndex(Util.getData(pData[4], 2, 2));
        // item_current_page.setItemIndex(Util.getData(pData[4], 0, 1));
        item_raise_light.setItemIndex(Util.getData(pData[5], 7, 7));
        item_atmosphereLight.setItemIndex(Util.getData(pData[6], 5, 7));
        item_radar_switch.setItemIndex(Util.getData(pData[6], 3, 3));
        item_homeLight.setItemIndex(Util.getData(pData[7], 6, 7));
        item_welcomeLight.setItemIndex(Util.getData(pData[7], 4, 5));
        item_EQSetting.setItemIndex(Util.getData(pData[7], 1, 2));
        item_stop_auto_fold_backmirror.setItemIndex(Util.getData(pData[7], 0));
        item_oil_unit.setItemIndex(Util.getData(pData[5], 3, 4));
        if (2 != Util.getData(pData[8], 0, 3)) {
            item_lagType.setItemIndex(Util.getData(pData[8], 0, 3));
        } else if (AutoCanBusType.eCBT_RAISE_Peugeot3008 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot3008_Screen == CanApp.getCanBusType()) {
            item_lagType.setItemIndex(Util.getData(pData[8], 0, 3));
        }
        item_blindAreaOff.setItemIndex(Util.getData(pData[8], 7, 7));
        item_transmitter.setItemIndex(Util.getData(pData[8], 6, 6));
        item_welcomeFunc.setItemIndex(Util.getData(pData[8], 5, 5));
        item_carDoorSelect.setItemIndex(Util.getData(pData[8], 4, 4));
        item_afs.setItemIndex(Util.getData(pData[5], 0, 0));
        item_lock_the_trunk.setItemIndex(Util.getData(pData[6], 4, 4));
        item_tired_check.setItemIndex(Util.getData(pData[9], 7, 7));
        item_pull_ctrl.setItemIndex(Util.getData(pData[9], 6, 6));
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot2008) {
            if (Util.getData(pData[9], 2, 5) == 0) {
                item_theme_color.setItemIndex(0);
            } else if (Util.getData(pData[9], 2, 5) == 1) {
                item_theme_color.setItemIndex(1);
            } else if (Util.getData(pData[9], 2, 5) == 2) {
                item_theme_color.setItemIndex(2);
            }
        } else {
            if (Util.getData(pData[9], 2, 5) == 0) {
                item_theme_color.setItemIndex(0);
            } else if (Util.getData(pData[9], 2, 5) == 7) {
                item_theme_color.setItemIndex(4);
            } else if (Util.getData(pData[9], 2, 5) == 8) {
                item_theme_color.setItemIndex(1);
            } else if (Util.getData(pData[9], 2, 5) == 6) {
                item_theme_color.setItemIndex(3);
            } else if (Util.getData(pData[9], 2, 5) == 5) {
                item_theme_color.setItemIndex(2);
            }
        }

        item_emergency_park.setItemIndex(Util.getData(pData[5], 1, 2));

        //
        itemElectricTrunk.setItemIndex(Util.getData(pData[5], 6));
        itemTrunkAutoOpen.setItemIndex(Util.getData(pData[5], 5));
        itemDoorMirrorAutoAdjust.setItemIndex(Util.getData(pData[7], 3));
        itemOverSpeedAlarm.setItemIndex(Util.getData(pData[9], 1));
        itemTrafficIconRecognization.setItemIndex(Util.getData(pData[9], 0));
        //
        item_0x24.setItemIndex(Util.getData(pData[9], 7));
        item_0x25.setItemIndex(Util.getData(pData[9], 6));
        item_0x26.setItemIndex(Util.getData(pData[9], 5));
        item_0x27.setItemIndex(Util.getData(pData[2], 0));
        item_0x28.setItemIndex(Util.getData(pData[9], 3));
        item_0x29.setItemIndex(Util.getData(pData[9], 4));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void readSettingInfo2(byte[] pData) {
        itemMergeAssistant.setItemIndex(Util.getData(pData[3], 7));
        itemAntiCollision.setItemIndex(Util.getData(pData[3], 6));
        //Bit5-3喇叭响
        itemDecoderMergeAntiCollisonSound.setItemIndex(Util.getData(pData[3], 2));
        itemNoKeyEnterSystem.setItemIndex(Util.getData(pData[3], 1));
        itemFarNearLight.setItemIndex(Util.getData(pData[3], 0));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }


    /**
     * @param pData
     * @param size
     */
    private void Read360Info(byte[] pData, int size) {
    }

    @Override
    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    // 车门数据有变化才刷新
    int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {

        // 协议上没有这项数据
        //mDoorView.mFront = Util.getData(pData[3], 2, 2);
        mDoorView.mRear = Util.getData(pData[3], 3, 3);
        mDoorView.mRearLeft = Util.getData(pData[3], 5, 5);
        mDoorView.mRearRight = Util.getData(pData[3], 4, 4);
        mDoorView.mFrontLeft = Util.getData(pData[3], 7, 7);
        mDoorView.mFrontRight = Util.getData(pData[3], 6, 6);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[3], 3, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[3], 3, 7);
    }

    private void ReadCarInfo(byte[] pData, int size) {
        // 方控
        release_type = 1;
        if ((pData[3] & 0xff) != 0) {
            press_type = 1;
            handleSWCPress(pData[3] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private void ReadRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mRadarVedioView.mRearLeft = GetRadarLevel(pData[4]);
        mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[5]);
        mRadarVedioView.mRearMidRight = GetRadarLevel(pData[5]);
        mRadarVedioView.mRearRight = GetRadarLevel(pData[6]);
        mFrontRadarView.mRearLeft = GetRadarLevel(pData[4]);
        mFrontRadarView.mRearMidLeft = GetRadarLevel(pData[5]);
        mFrontRadarView.mRearMidRight = GetRadarLevel(pData[5]);
        mFrontRadarView.mRearRight = GetRadarLevel(pData[6]);
        mRadarView.mRearLeft = GetRadarLevel(pData[4]);
        mRadarView.mRearMidLeft = GetRadarLevel(pData[5]);
        mRadarView.mRearMidRight = GetRadarLevel(pData[5]);
        mRadarView.mRearRight = GetRadarLevel(pData[6]);

        mRadarVedioView.mFrontLeft = GetRadarLevel(pData[7]);
        mRadarVedioView.mFrontMidLeft = GetRadarLevel(pData[8]);
        mRadarVedioView.mFrontMidRight = GetRadarLevel(pData[8]);
        mRadarVedioView.mFrontRight = GetRadarLevel(pData[9]);
        mFrontRadarView.mFrontLeft = GetRadarLevel(pData[7]);
        mFrontRadarView.mFrontMidLeft = GetRadarLevel(pData[8]);
        mFrontRadarView.mFrontMidRight = GetRadarLevel(pData[8]);
        mFrontRadarView.mFrontRight = GetRadarLevel(pData[9]);
        mRadarView.mFrontLeft = GetRadarLevel(pData[7]);
        mRadarView.mFrontMidLeft = GetRadarLevel(pData[8]);
        mRadarView.mFrontMidRight = GetRadarLevel(pData[8]);
        mRadarView.mFrontRight = GetRadarLevel(pData[9]);


        if (mbackCarStatus == START) {
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshUpdata();
            } else {
                if (mFrontRadarView.getShow()) {
                    mFrontRadarView.RefreshUpdata();
                }
            }
        } else {
            int type = (int) new SharedPreferencesUtil(mServiceContext).get("PSA_RADAR_WINDOW", 0);
            if (type == 1) {
                mRadarView.RefreshWithoutTimeout();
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

    private int GetRadarLevel(int data) {
        int radarData = 0;
        if (data == 5) {
            radarData = 8;
        } else if (data == 0) {
            radarData = 7;
        } else if (data == 1) {
            radarData = 6;
        } else if (data == 2) {
            radarData = 4;
        } else if (data == 3) {
            radarData = 2;
        } else if (data == 4) {
            radarData = 1;
        }
        return radarData;
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadCarPcInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (pData[2] == 0x33) {
            mCanbusData.setInstant_oil_value(Util.get2byteToInt(pData[3],
                    pData[4]) * 0.1f);
            mCanbusData.setConti_mile_value(Util.get2byteToInt(pData[5],
                    pData[6]));
            mCanbusData.setset_mile_value(Util
                    .get2byteToInt(pData[7], pData[8]));
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_TY_Citroen) {
                mCanbusData.setInstant_speed_value((pData[12] * 256 + pData[13]) / 100f);
            }
        } else if (pData[2] == 0x34) {
            mCanbusData.setAvg_oil_value_two(Util.get2byteToInt(pData[3],
                    pData[4]) * 0.1f);
            mCanbusData.setAvg_speed_value_two(Util.get2byteToInt(pData[5],
                    pData[6]));
            mCanbusData.setSum_mile_value_two(Util.get2byteToInt(pData[7],
                    pData[8]));
        } else if (pData[2] == 0x35) {
            mCanbusData.setAvg_oil_value_three(Util.get2byteToInt(pData[3],
                    pData[4]) * 0.1f);
            mCanbusData.setAvg_speed_value_three(Util.get2byteToInt(pData[5],
                    pData[6]));
            mCanbusData.setSum_mile_value_three(Util.get2byteToInt(pData[7],
                    pData[8]));
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarPC);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadVersionInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 3];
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
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    ArrayList<IWarnItem> warnList = null;
//    IWarnItem warnItem = null;
    private void ReadWarnInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (warnList == null) {
            warnList = new ArrayList<IWarnItem>();
        }

//        if (warnItem == null) {
//            warnItem = new WarnItem();
//        }
        warnList.clear();

        if (Util.getData(pData[3],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.warning_engine_high_temp));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[3],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_cold_lequild));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[3],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_engi_oil));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[3],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_Engine_oil_pressure_fault));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[3],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.FordFesta_warn11));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[3],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_atom_filter_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[3],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_hang_err_90));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[3],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_ford_assis_turn_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[4],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_brake_slice_wear));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[4],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Please_replace_the_brake_pads));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[4],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_brake_slice_wear));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[4],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_tail_lost_lmt_speed));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[4],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.FordFesta_warn09));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[4],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_ESP_ASR_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[4],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_hang_sys_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[4],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_ford_assis_turn_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[5],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_headlight_fault));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[5],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.GolfReportHiwold110));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[5],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_Airbag_failure));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[5],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Engine_Hood_Open_Sensor_Fault));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[5],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_gear_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[5],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_diesel_filter_with_water));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[5],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.GolfReportHiwold100));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[6],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_atom_filter_add_less));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[6],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_park_assist_sys_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[6],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_battery_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[6],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Vehicle_Approaching));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[6],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_dist_mes_err_low));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[6],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Conditions_Not_Met_Cannot_Activate));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[6],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Cruise_Control_Paused_Rechecking));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[7],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Speed)+getStr(R.string.raise_ford_adjust)+getStr(R.string.close));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[7],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Record_Tire_Pressure));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[7],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_tpms_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[7],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[7],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.ODB_Isdown));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[7],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Automatic_Handbrake_System_Off));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[7],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa1));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[8],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_filling_anti_pollution_additive));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[8],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_anti_pollution_fault));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[8],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa2));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[8],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_anti_pollution_fault));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[8],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Peugeot_Transmitter));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[8],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa3));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[8],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Dynamic_Mode_Off));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[8],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.No_Dynamic_Mode));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[9],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_close_headlight));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[9],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Please_Remove_the_Key));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[9],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa4));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[9],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa5));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[9],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.switch_p_file));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[9],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_care_ice));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[9],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.warning_plz_release_hander));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[9],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa6));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[10],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_oil_low));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[10],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_oil_cut));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[10],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa7));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[10],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.Shift_to_Neutral_N));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[10],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa8));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[10],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa9));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[10],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa10));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[10],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa11));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[11],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa12));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[11],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_hard_ctrl_f));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[11],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_stop_hard_ctrl));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[11],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_hard_fold_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[11],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.hw_bk_rear_wind_unclosed));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[11],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa13));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[11],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa14));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[11],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa15));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[12],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_adjust_the_clock));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[12],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_cruise_system_failure));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[12],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_battery_low));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[12],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa16));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[12],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa17));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[12],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa18));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[12],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa19));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[12],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa20));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[13],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa21));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[13],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.dj_ford_warn22));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[13],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_take_out_key));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[13],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa22));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[13],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa23));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[13],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_cruise_control)+getStr(R.string.bnr_jp_pause));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[13],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_cruise_control)+getStr(R.string.malfunction));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[13],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa24));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[14],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_lock_fault));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[14],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa25));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[14],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa25));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[14],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa27));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[14],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_electronic_fault));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[14],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.GolfReportHiwold100));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[15],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa28));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[15],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa29));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[15],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa30));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[15],3) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_hybrid_power_system_failure_3));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[15],4) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_hybrid_power_system_failure_2));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[15],5) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_hybrid_power_system_failure));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[15],6) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa31));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[15],7) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa32));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[16],0) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa33));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[16],1) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.peugeot_trailer_connection_failure));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.getData(pData[16],2) == 1) {
            IWarnItem warnItem = new WarnItem();
            warnItem.setTitle(getStr(R.string.str_warn_psa34));
            warnList = addToWarnList(warnList, warnItem);
        }


        mCanbusData.setWarnList(warnList);
        mCanbusData.setRefreshType(CanBaseData.CanWanrType);
        NotifyUI(mCanbusData, pData[1]);

        if (haveWarningInfo(pData)){
            nCanMessageWindow.strWarning=getWarnTitle(warnList);
            nCanMessageWindow.Refresh(MyContants.CanMessageWindowNoHide);
        }else {
            nCanMessageWindow.Hide();
        }


    }

    private boolean haveWarningInfo(byte[] pdata){
        int count =0;
        for (int i = 3 ;i<pdata[1];i++){
            count = count + (pdata[i]&0xff);
        }
        return count != 0;
    }

    private String getWarnTitle(ArrayList<IWarnItem> warnList){
        StringBuilder title = new StringBuilder();
        for (int i = 0; i < warnList.size(); i++) {
            title.append(warnList.get(i).getTitle()).append("\n");
        }
        return title.toString();
    }

    public ArrayList<IWarnItem> addToWarnList(ArrayList<IWarnItem> warnList,
                                              IWarnItem menu) {

        // 元素不为空，且一级菜单为空，则直接添加
        if (warnList.size() == 0) {
            warnList.add(menu);
            return warnList;
        }

        // 菜单已经存在，则不添加。
        for (int i = 0; i < warnList.size(); i++) {
            if (warnList.get(i).getTitle().equals(menu.getTitle())) {
                 Log.i(TAG, "lhr menu is exist "+menu.getTitle());
                return warnList;
            }
        }
        // 有元素才添加
        warnList.add(menu);
        return warnList;
    }

    /**
     * @param pData
     * @param size
     */
    int old_outdoor_data = 0;
    int temp_unit = 0;
    float step = 0.5f;

    private void ReadAirInfo(byte[] pData, int size) {
        if (pData[2] == 0x21) {
            air_obj.airPower(Util.getData(pData[3], 7, 7));
            air_obj.AC(Util.getData(pData[3], 6, 6));
            // air_obj.Sync(Util.getData(pData[2], 4, 4));
            if (Util.getData(pData[3], 5, 5) == 0) {
                air_obj.cycleMode(2);
            } else if (Util.getData(pData[3], 5, 5) == 1) {
                air_obj.cycleMode(1);
            }
            if (Util.getData(pData[3], 4, 4) == 1) {
                air_obj.cycleMode(3);
            }
            air_obj.autoMode(Util.getData(pData[3], 3, 3));
            air_obj.dual(Util.getData(pData[3], 2, 2));
            air_obj.rearDisFog(Util.getData(pData[3], 0, 0));
            air_obj.frontDisFog(Util.getData(pData[7], 7, 7));
            if (1 == Util.getData(pData[7], 3, 3)) {
                air_obj.ACMax(2);
            } else {
                air_obj.ACMax(0);
            }
//			if (Util.getData(pData[7],1) == 1) {
//				nCanMessageWindow.strWarning = getStr(R.string.air_conditioner_resetting);
//				nCanMessageWindow.Refresh(MyContants.CanMessageWindowNoHide);
//			}else {
//				nCanMessageWindow.HideMsg();
//			}
            air_obj.windMode(dealWindMode(Util.getData(pData[4], 5, 7)));
            air_obj.setWindIntensity(Util.getData(pData[9], 6, 7) + 1);
            air_obj.windLevelMax(8);
            if (Util.getData(pData[4], 0, 3) > 0) {
                air_obj.windLevel(Util.getData(pData[4], 0, 3) - 1);
            }

            //售后20220221 只针对标致这车，power off 时 风速设置为0 。因为原车数据 power off 是发的风速为1 。
            if (air_obj.getPowerFlag() == 0) {
                air_obj.windLevel(0);
            }
            if (Util.getData(pData[4], 0, 3) == 0) {
                air_obj.SmallAuto(1);
            } else {
                air_obj.SmallAuto(0);
            }

            temp_unit = Util.getData(pData[7], 0, 0); // 0 摄氏度 1 华氏度
            step = 0.5f;

            int value = (Integer) mSharedPreferencesUtil.get("temp_value", 0);

            if ((pData[5] & 0xFF) == 0x00) {
                air_obj.setLeftTemp("LOW");
            } else if ((pData[5] & 0xFF) == 0xFF) {
                air_obj.setLeftTemp("HI");
            } else {
                float temp = Util.get1byteToShort(pData[5]) * step;
                if (temp_unit == 1) {
                    air_obj.setLeftTemp("" + String.format("%.1f", temp + value) + "℉");
                } else {
                    air_obj.setLeftTemp("" + String.format("%.1f", temp + value) + "℃");
                }
            }

            if ((pData[6] & 0xFF) == 0x00) {
                air_obj.setRightTemp("LOW");
            } else if ((pData[6] & 0xFF) == 0xFF) {
                air_obj.setRightTemp("HI");
            } else {
                float temp = Util.get1byteToShort(pData[6]) * step;
                if (temp_unit == 1) {
                    air_obj.setRightTemp("" + String.format("%.1f", temp + value) + "℉");
                } else {
                    air_obj.setRightTemp("" + String.format("%.1f", temp + value) + "℃");
                }
            }
            air_obj.rear(Util.getData(pData[8], 7, 7));
            air_obj.setWindModeRight(dealWindMode(Util.getData(pData[10], 5, 7)));
        } else if (pData[2] == 0x36) {
            int outdoorTemp = Util.getData(pData[3], 0, 6);
            int outdoorData = Util.getData(pData[3], 0, 6);
            if (outdoorData != old_outdoor_data) {
                if (temp_unit == 0) {
                    if (Util.getData(pData[3], 7, 7) == 0) {
                        mCanbusData.outdoortemp = String.format("%d",
                                outdoorTemp)
                                + mServiceContext
                                .getString(R.string.Centigrade);
                    } else {
                        mCanbusData.outdoortemp = "-"
                                + String.format("%d", outdoorTemp)
                                + mServiceContext
                                .getString(R.string.Centigrade);
                    }
                } else if (temp_unit == 1) {
                    if (Util.getData(pData[3], 7, 7) == 0) {
                        outdoorTemp = (int) (((float) outdoorTemp) * 1.8f + 32);
                        mCanbusData.outdoortemp = String.format("%d",
                                outdoorTemp)
                                + mServiceContext
                                .getString(R.string.Fahrenheit);
                    } else {
                        outdoorTemp = (int) (((float) outdoorTemp) * 1.8f + 32);
                        mCanbusData.outdoortemp = "-"
                                + String.format("%d", outdoorTemp)
                                + mServiceContext
                                .getString(R.string.Fahrenheit);
                    }
                }
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                old_outdoor_data = outdoorData;
            }
            return;
        }
        if (Util.isPort()) {
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                    && CanApp.air_show
                // && Util.getData(pData[4], 4, 4) == 1
            ) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        } else {
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                    && CanApp.air_show
                // && Util.getData(pData[4], 4, 4) == 1
            ) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }
    }

    private void ReadAirInfo_Rear(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7, 7));
        // air_obj.autoMode(Util.getData(pData[10], 7, 7));
        // air_obj.windMode(dealWindMode(Util.getData(pData[9], 5, 7)));
        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[8]);
        air_obj.setRightTemp("REAR");

        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                && CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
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
            case 0x01://氛围模式
                Util.goToFragment(mServiceContext,HW_SettingFragmet.class
                        .getName());
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x13:
            case 0x03:// 上一曲，菜单上
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x12:
            case 0x04:// 下一曲，菜单下
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:// 上一曲，菜单OK
                //售后20200204 eCBT_RAISE_16DS6_high
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_16DS6_high) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                }
                break;
            case 0x08:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_16DS6_high) {
                    Util.addBrightness();
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                }
                break;
            case 0x55:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x10:
            case 0x61:
            case 0x2C:
            case 0x4A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x09://AUDIO
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x11:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_16DS6_high) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                } else {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                    }
                }
                break;
            case 0x14:
            case 0x81:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x58:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_16DS6_high) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x15:
            case 0x82:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x59:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_16DS6_high) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x16:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_16DS6_high) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                }
                break;
            case 0x5D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x20:
                if (mServiceContext != null) {
                    Util.goToFragment(mServiceContext,
                            Raise_CarPCFragment.class.getName());
                }
                break;
            case 0x19:
            case 0x21:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_16DS6_high) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                }
                break;
            //2024/9/14 售后问题屏蔽处理
//		case 0x22:
//			if (mServiceContext != null) {
//				Util.goToFragment(mServiceContext,
//						Raise_MemSpeedFragment.class.getName());
//			}
//			break;
            case 0x23:
            case 0x62:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x29: // power 短按是静音 长按是power。
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x2A:
            case 0x2E:
            case 0x34:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
                break;
            case 0x2B:
            case 0x32:
            case 0x35:
            case 0x37:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x2D:
                mCurrentSWCKeyCode = K_BT;
                break;
            case 0x2F:
                if (mServiceContext != null) {
                    Util.goToFragment(mServiceContext,
                            Fragment_AirSetMondeo.class.getName());
                }
                break;
            case 0x30:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x31:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x33:
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x36:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x38:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x39:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x40://left
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x41://right
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x42:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x43:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x44:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
                break;
            case 0x45:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
                break;
            case 0x46:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
                break;
            case 0x47:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
                break;
            case 0x48:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
                break;
            case 0x49:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
                break;
            case 0x50:// Band
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_16DS6_high) {
                    Util.subBrightness();
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                }
                break;
            case 0x52:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x53:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x51:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_16DS6_high) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                } else {
                    //售后20210309 list 按钮为接听挂断电话功能
                    //Util.startFileManager(mServiceContext);
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                }
                break;
            case 0x54:
                lightSub();
                break;
            case 0x57:

                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x56:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x60:// check
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x80:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;

            case 0x5A:
            case 0x5B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
                break;
            case 0x5E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;

            default:
                mCurrentSWCKeyCode = 0;
                break;
        }

    }

    private void lightSub() {
        if (getScreenBrightness() > 0) {
            saveScreenBrightness(getScreenBrightness() - 1);
        }
    }

    private int getScreenBrightness() {
        int screenBrightness = 30;
        try {
            screenBrightness = Settings.System.getInt(CanApp.GetInstance()
                            .getApplicationContext().getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS);
        } catch (Exception localException) {

        }
        return screenBrightness;
    }

    private void saveScreenBrightness(int paramInt) {
        try {
            Settings.System.putInt(CanApp.GetInstance().getApplicationContext()
                            .getContentResolver(), Settings.System.SCREEN_BRIGHTNESS,
                    paramInt);
        } catch (Exception localException) {
            localException.printStackTrace();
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
                return MyContants.WM_AUTO;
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
    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources()
                .getString(str_id);
    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     *
     * @param dataH
     */
    private void readAngleInfo(byte dataH, byte dataL) {
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(dataL, dataH);
        if (dataL < 0) {
            direction = -1;
            eps = (65536 - eps);
            eps = eps / 100;
        } else {
            direction = 1;
            eps = eps / 100;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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
        //发文本信息
        if (MediaInfo.MediaInfo_mTitle.length() > 0) {
            try {
                byte[] titleArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8");
                int titleLen = titleArray.length;
                byte[] data = new byte[3 + titleLen];
                data[0] = (byte) (4 + titleLen);
                data[1] = (byte) 0xC3;
                data[2] = 0x03;//UTF-8
                System.arraycopy(titleArray, 0, data, 3, titleArray.length);
                if (mCurMode == AppMode.MUSIC) {
                    sendCmdToCan(data, data.length);
                }
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        //发USB源+当前曲目/总曲目
        byte[] data = new byte[8];
        data[0] = 0x09;
        data[1] = (byte) 0xC0;
        data[2] = (byte) 0x08;
        data[3] = 0x01;
        data[4] = (byte) (mTotleIndex >> 8);
        data[5] = (byte) mTotleIndex;
        data[6] = (byte) (mCurrentIndex >> 8);
        data[7] = (byte) mCurrentIndex;
        sendCmdToCan(data, data.length);
    }

    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type);
        //begin xyg
        if (type == 4) {
            byte[] data = new byte[8];
            for (int i = 0; i < data.length; i++) {
                data[i] = 0x00;
            }
            data[0] = 0x09;
            data[1] = (byte) 0xC0;
            data[2] = 0x05;//phone
            data[3] = 0x01;
            if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                data[4] = 0x01;
            } else {
                data[4] = 0x00;
            }
            sendCmdToCan(data, data.length);
        }

        //end xyg
        // byte btStatusArr[] = new byte[6];
        // btStatusArr[0] = (byte) 0xC7;
        // btStatusArr[1] = 0x04;
        // btStatusArr[2] = (byte) (BTinfo2.bt_signal << 4 |
        // BTinfo2.bt_battery);
        // int btStatus = 0;
        // if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
        // btStatus = 2;
        // } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
        // btStatus = 3;
        // } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
        // btStatus = 6;
        // }
        //
        // // 0 disconnect //1 connecting //2 disconnecting //3 connected
        // int btConn = 0;
        // if (BTinfo.state == 0) {
        // btConn = 0;
        // } else if (BTinfo.state == 1) {
        // } else if (BTinfo.state == 3) {
        // btConn = 1;
        // }
        //
        // if (btStatus == 0) {
        // btStatusArr[3] = (byte) btConn;
        // } else {
        // btStatusArr[3] = (byte) btStatus;
        // }
        //
        // // btStatusArr[4]= (byte) (BTinfo.mCallSecond);
        // // btStatusArr[5]= (byte) (btConn<<4|btStatus);
        // btStatusArr[4] = (byte) (BTinfo.mCallSecond >> 8 & 0xFF);
        // btStatusArr[5] = (byte) (BTinfo.mCallSecond & 0xFF);
        // sendCmdToCan(btStatusArr, btStatusArr.length);
        //
        // String name = BTinfo.mPhoneName;
        // byte[] name_arr = new byte[23];
        // for (int index = 0; index < name_arr.length; index++) {
        // name_arr[index] = 0x46; // ASSIIC F
        // }
        // name_arr[0] = (byte) 0xCA;
        // name_arr[1] = (byte) 21;
        // name_arr[2] = (byte) 0x01;
        // Log.i(TAG, "bt number " + BTinfo.mBTCALLNumber);
        // sendSrcCmdByCharSet(name_arr, name, 3, "UTF-16BE");
        // name_arr = null;
        //
        // byte[] btName_arr = new byte[23];
        // String btName = BTinfo.mBTCALLUser;
        // for (int index = 0; index < btName_arr.length; index++) {
        // btName_arr[index] = 0x00; // ASSIIC F
        // }
        // btName_arr[0] = (byte) 0xCA;
        // btName_arr[1] = (byte) 21;
        // btName_arr[2] = (byte) 0x03;
        // Log.i(TAG, "bt mBTCALLUser " + BTinfo.mBTCALLUser);
        // sendSrcCmdByCharSet(btName_arr, btName, 3, "UTF-16BE");
        // btName_arr = null;
    }

    /**
     * @param srcCmd 所有数据
     * @param cmd    真实数据字符串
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
            if (tem.length > srcCmd.length - offset) {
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
        if (tem.length > srcCmd.length - offset) {
            temp = srcCmd.length - offset;
        } else {
            temp = tem.length;
        }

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
        temp = tem.length;

        byte[] SpliceArray = new byte[temp + 3];
        SpliceArray[0] = (byte) (temp + 4);
        SpliceArray[1] = srcCmd[1];
        SpliceArray[2] = srcCmd[2];
        for (i = 0; i < temp; i++) {
            SpliceArray[i + 3] = tem[i];
        }

        sendCmdToCan(SpliceArray, SpliceArray.length);
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        byte[] data = new byte[8];
        for (int i = 0; i < data.length; i++) {
            data[i] = 0x00;
        }
        data[0] = 0x09;
        data[1] = (byte) 0xC0;
        data[3] = 0x01;
        switch (curMode) {
            case CanDataBaseDecorder.POWER_OFF:
                data[2] = (byte) 0x00;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.TUNER:
                RadioInfo();
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                //USB处理
                break;
            case AppMode.AUX:
                data[2] = (byte) 0x07;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.BTA2DP:
                data[2] = (byte) 0x0B;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.BTHFP:
                data[2] = (byte) 0x05;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.DVD:
                data[2] = (byte) 0x11;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.IPOD:
                data[2] = (byte) 0x06;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.TV:
                data[2] = (byte) 0x03;
                sendCmdToCan(data, data.length);
                break;
        }
        super.ModeChangCallBack(curMode, arg1);
        byte[] pData = new byte[14];
        switch (curMode) {
            case AppMode.TUNER:
                pData[0] = (byte) 0x0F;
                pData[1] = (byte) 0xC0;
                pData[2] = (byte) 0x01;
                sendCmdToCan(pData, pData.length);
                RadioInfo();
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                pData[0] = (byte) 0x0F;
                pData[1] = (byte) 0xC0;
                pData[2] = (byte) 0x08;
                sendCmdToCan(pData, pData.length);
                break;
            case AppMode.AUX:
                pData[0] = (byte) 0x0F;
                pData[1] = (byte) 0xC0;
                pData[2] = (byte) 0x07;
                sendCmdToCan(pData, pData.length);
                break;
            case AppMode.BTA2DP:
                pData[0] = (byte) 0x0F;
                pData[1] = (byte) 0xC0;
                pData[2] = (byte) 0x0B;
                sendCmdToCan(pData, pData.length);
                break;
            case AppMode.BTHFP:
                pData[0] = (byte) 0x0F;
                pData[1] = (byte) 0xC0;
                pData[2] = (byte) 0x05;
                sendCmdToCan(pData, pData.length);
                break;
            case AppMode.DVD:
                pData[0] = (byte) 0x0F;
                pData[1] = (byte) 0xC0;
                pData[2] = (byte) 0x11;
                sendCmdToCan(pData, pData.length);
                break;
            case AppMode.IPOD:
                pData[0] = (byte) 0x0F;
                pData[1] = (byte) 0xC0;
                pData[2] = (byte) 0x06;
                sendCmdToCan(pData, pData.length);
                break;
            case AppMode.TV:
                pData[0] = (byte) 0x0F;
                pData[1] = (byte) 0xC0;
                pData[2] = (byte) 0x03;
                sendCmdToCan(pData, pData.length);
                break;
        }
    }

    @Override
    public boolean RadioInfo() {
        //xyg begin
        byte[] data = new byte[8];
        for (int i = 0; i < data.length; i++) {
            data[i] = 0x00;
        }
        data[0] = 0x09;
        data[1] = (byte) 0xC0;
        data[2] = 0x01;//tuner
        data[3] = 0x01;
        if (RadioInfoData.RadioInfo_band < 3) {//0,1,2FM
            data[4] = 0x00;//FM
        } else {
            data[4] = 0x10;//AM
        }
        data[5] = (byte) (RadioInfoData.RadioInfo_Freq / 256);
        data[6] = (byte) (RadioInfoData.RadioInfo_Freq % 256);
        data[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
        sendCmdToCan(data, data.length);
        //xyg end
        byte[] radioArr = new byte[0x03];
        radioArr[0] = 0x00;
        radioArr[1] = (byte) 0xC3;
        radioArr[2] = 0x03;
        // RadioInfoData.RadioInfo_Freq=RadioInfoData.RadioInfo_Freq/10;
        Log.i(TAG, "RadioInfoData.RadioInfo_Freq "
                + RadioInfoData.RadioInfo_Freq);

        sendSrcCmdUTF8(radioArr, String.format("%.2f",
                (double) RadioInfoData.RadioInfo_Freq / 100), 3);
        radioArr = null;
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        // byte volumeArr[] = new byte[3];
        // volumeArr[0] = (byte) 0xC2;
        // volumeArr[1] = 0x01;
        // volumeArr[2] = (byte) vol;
        // sendCmdToCan(volumeArr, volumeArr.length);
        // volumeArr = null;
        byte[] data = new byte[3];
        data[0] = 0x04;
        data[1] = (byte) 0xC4;
        if (isMute || vol == 0) {
            data[2] = (byte) 0x80;
        } else {
            if (vol <= 30 && vol >= 0) {
                data[2] = (byte) vol;
            }
        }
        sendCmdToCan(data, data.length);
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0x05;
        cmdByte[1] = (byte) 0x8A;
        switch (v.getId()) {

            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = (byte) 0x0C;
                    cmdByte[3] = (byte) 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x0C;
                    //if (air_obj.getPowerFlag() == 0) {
                    //	cmdByte[3] = (byte) 0x01;
                    //} else if (air_obj.getPowerFlag() == 1) {
                    cmdByte[3] = (byte) 0x01;
                    //}
                }
                break;
            case R.id.air_set_rear_switch:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x0F;
                    if (air_obj.getRear() == 0) {
                        cmdByte[3] = (byte) 0x01;
                    } else if (air_obj.getRear() == 1) {
                        cmdByte[3] = (byte) 0x00;
                    }
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x02;
                    if (air_obj.getACFlag() == 0) {
                        cmdByte[3] = (byte) 0x01;
                    } else if (air_obj.getACFlag() == 1) {
                        cmdByte[3] = (byte) 0x00;
                    }
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x03;
                    if (air_obj.getACMax() == 0) {
                        cmdByte[3] = (byte) 0x01;
                    } else if (air_obj.getACMax() == 1) {
                        cmdByte[3] = (byte) 0x00;
                    }
                }
                break;
            case R.id.air_set_WindIntensity:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x09;
                    if (air_obj.getWindIntensity() == 1) {
                        cmdByte[3] = (byte) 0x01;
                    } else if (air_obj.getWindIntensity() == 2) {
                        cmdByte[3] = (byte) 0x02;
                    } else if (air_obj.getWindIntensity() == 3) {
                        cmdByte[3] = (byte) 0x00;
                    }
                }
                break;

            case R.id.air_aqs:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x0D;
                    if (air_obj.getCycleMode() == 3) {
                        cmdByte[3] = (byte) 0x00;
                    } else {
                        cmdByte[3] = (byte) 0x01;
                    }
                }
                break;

            case R.id.air_set_max_front:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x19;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x00;
                }
                break;

            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x01;
                    if (air_obj.getAutoMode() == 0) {
                        cmdByte[3] = (byte) 0x01;
                    } else if (air_obj.getAutoMode() == 1) {
                        cmdByte[3] = (byte) 0x00;
                    }
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x0B;
                    if (air_obj.getDual() == 0) {
                        cmdByte[3] = (byte) 0x01;
                    } else if (air_obj.getDual() == 1) {
                        cmdByte[3] = (byte) 0x00;
                    }
                }
                break;

            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x08;
                    if (air_obj.getWindMode() == dealWindMode(MyContants.WM_DOWN)
                            || air_obj.getWindMode() == dealWindMode(MyContants.WM_PARALLEL_DOWN)
                            || air_obj.getWindMode() == dealWindMode(MyContants.WM_UP_DOWN)
                            || air_obj.getWindMode() == dealWindMode(MyContants.WM_UP_PARALLEL_DOWN)) {
                        cmdByte[3] = (byte) 0x00;
                    } else {
                        cmdByte[3] = (byte) 0x01;
//					byte cmdByte2[] = new byte[4];
//					cmdByte2[0] = (byte) 0x05;
//					cmdByte2[1] = (byte) 0x8A;
//					cmdByte2[2] = (byte) 0x06;
//					cmdByte2[3] = (byte) 0x00;
//					sendCmdToCan(cmdByte2, cmdByte2.length);
//					cmdByte2[2] = (byte) 0x07;
//					cmdByte2[3] = (byte) 0x00;
//					sendCmdToCan(cmdByte2, cmdByte2.length);
                    }

                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x06;
                    if (air_obj.getWindMode() == dealWindMode(MyContants.WM_PARALLEL)
                            || air_obj.getWindMode() == dealWindMode(MyContants.WM_PARALLEL_DOWN)
                            || air_obj.getWindMode() == dealWindMode(MyContants.WM_UP_PARALLEL)
                            || air_obj.getWindMode() == dealWindMode(MyContants.WM_UP_PARALLEL_DOWN)) {
                        cmdByte[3] = (byte) 0x00;
                    } else {
                        cmdByte[3] = (byte) 0x01;
//					byte cmdByte2[] = new byte[4];
//					cmdByte2[0] = (byte) 0x05;
//					cmdByte2[1] = (byte) 0x8A;
//					cmdByte2[2] = (byte) 0x07;
//					cmdByte2[3] = (byte) 0x00;
//					sendCmdToCan(cmdByte2, cmdByte2.length);
//					cmdByte2[2] = (byte) 0x08;
//					cmdByte2[3] = (byte) 0x00;
//					sendCmdToCan(cmdByte2, cmdByte2.length);
                    }

                }
                break;

            case R.id.air_set_wind_up:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x07;
                    if (air_obj.getWindMode() == dealWindMode(MyContants.WM_UP)
                            || air_obj.getWindMode() == dealWindMode(MyContants.WM_UP_DOWN)
                            || air_obj.getWindMode() == dealWindMode(MyContants.WM_UP_PARALLEL)
                            || air_obj.getWindMode() == dealWindMode(MyContants.WM_UP_PARALLEL_DOWN)) {
                        cmdByte[3] = (byte) 0x00;
                    } else {
                        cmdByte[3] = (byte) 0x01;
//					byte cmdByte2[] = new byte[4];
//					cmdByte2[0] = (byte) 0x05;
//					cmdByte2[1] = (byte) 0x8A;
//					cmdByte2[2] = (byte) 0x06;
//					cmdByte2[3] = (byte) 0x00;
//					sendCmdToCan(cmdByte2, cmdByte2.length);
//					cmdByte2[2] = (byte) 0x08;
//					cmdByte2[3] = (byte) 0x00;
//					sendCmdToCan(cmdByte2, cmdByte2.length);
                    }
                }
                break;

            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x0A;
                    cmdByte[3] = (byte) 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x0A;
                    cmdByte[3] = (byte) 0x02;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x04;
                    cmdByte[3] = (byte) 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x04;
                    cmdByte[3] = (byte) 0x02;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x05;
                    cmdByte[3] = (byte) 0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x05;
                    cmdByte[3] = (byte) 0x02;
                }
                break;
            case R.id.air_set_cycle_btn:
                cmdByte[2] = (byte) 0x0E;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = (byte) 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) 0x01;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x11;
                    if (air_obj.getFrontDisFog() == 1) {
                        cmdByte[3] = (byte) 0x00;
                    } else {
                        cmdByte[3] = (byte) 0x01;
                    }
                }
                break;
            case R.id.air_set_back_heat:
                cmdByte[2] = (byte) 0x12;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = (byte) 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) 0x01;
                }
                break;
            case R.id.air_set_wind_mode:
                cmdByte[2] = (byte) 0x13;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = (byte) 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) 0x01;
                }
                break;
            default:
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
        if (AccOn == 1) {
            sendTimeInfo();
        }
    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        sendTimeInfo();
        sendCarType();
    }

    private Time time = null;

    private void sendTimeInfo() {
        time = new Time();
        time.setToNow();
        byte[] srcCmd = new byte[7];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = (byte) 0x08;
        srcCmd[1] = (byte) 0xA6;
        srcCmd[2] = (byte) (time.year - 2000);
        srcCmd[3] = (byte) (time.month + 1);
        srcCmd[4] = (byte) time.monthDay;
        srcCmd[5] = (byte) time.hour;
        srcCmd[6] = (byte) time.minute;
        if (time.second % 30 == 0) {
            sendCmdToCan(srcCmd, srcCmd.length);
        }
        time = null;
    }

    ISettingItem item_rear_wiper = new SettingItem();
    ISettingItem item_driver_assistance = new SettingItem();
    ISettingItem item_driver_assistance_2 = new SettingItem();
    ISettingItem item_temp_unit = new SettingItem();
    ISettingItem item_doorself_locking = new SettingItem();
    ISettingItem item_central_door_lock = new SettingItem();
    // ISettingItem item_current_page = new SettingItem();
    ISettingItem item_raise_light = new SettingItem();
    ISettingItem item_atmosphereLight = new SettingItem();
    ISettingItem item_radar_switch = new SettingItem();
    ISettingItem item_homeLight = new SettingItem();
    ISettingItem item_welcomeLight = new SettingItem();
    ISettingItem item_EQSetting = new SettingItem();
    ISettingItem item_oil_unit = new SettingItem();
    ISettingItem item_lagType = new SettingItem();
    ISettingItem item_blindAreaOff = new SettingItem();
    ISettingItem item_transmitter = new SettingItem();
    ISettingItem item_forever_transmitter = new SettingItem();
    ISettingItem item_welcomeFunc = new SettingItem();
    ISettingItem item_carDoorSelect = new SettingItem();
    ISettingItem item_tpmCalibration = new SettingItem();
    ISettingItem item_afs = new SettingItem();
    ISettingItem item_lock_the_trunk = new SettingItem();
    ISettingItem item_tired_check = new SettingItem();
    ISettingItem item_pull_ctrl = new SettingItem();
    ISettingItem item_theme_color = new SettingItem();
    ISettingItem itemStartStop = new SettingItem();
    //
    ISettingItem item_lcd_meters_left = new SettingItem();
    ISettingItem item_lcd_meters_right = new SettingItem();
    private int lcd_left, lcd_right = 0;
    //
    ISettingItem item_emergency_park = new SettingItem();
    ISettingItem item_stop_auto_fold_backmirror = new SettingItem();
    //
    ISettingItem itemElectricTrunk = new SettingItem();
    ISettingItem itemTrunkAutoOpen = new SettingItem();
    ISettingItem itemDoorMirrorAutoAdjust = new SettingItem();
    ISettingItem itemOverSpeedAlarm = new SettingItem();
    ISettingItem itemTrafficIconRecognization = new SettingItem();
    //另开0x27语言
    ISettingItem itemLanguage27 = new SettingItem();
    //
    ISettingItem itemMergeAssistant = new SettingItem();//并线辅助
    ISettingItem itemAntiCollision = new SettingItem();//防碰撞
    ISettingItem itemNoKeyEnterSystem = new SettingItem();//无钥匙进入系统
    ISettingItem itemFarNearLight = new SettingItem();//远近光智能辅助系统
    ISettingItem itemDecoderMergeAntiCollisonSound = new SettingItem();//解码端并线和防碰撞发声

    //车型配置
    ISettingItem item_cartype = new SettingItem();

    ISettingItem item_0x26 = new SettingItem();
    ISettingItem item_0x24 = new SettingItem();
    ISettingItem item_0x25 = new SettingItem();
    ISettingItem item_0x27 = new SettingItem();
    ISettingItem item_0x28 = new SettingItem();
    ISettingItem item_0x2A = new SettingItem();
    ISettingItem item_0x2B = new SettingItem();
    ISettingItem item_0x2C = new SettingItem();
    //雷达弹窗开关
    ISettingItem item_radar_window = new SettingItem();

    ISettingItem item_reset_air = new SettingItem();

    ISettingItem item8501 = new SettingItem();
    ISettingItem item8502 = new SettingItem();
    ISettingItem item8503 = new SettingItem();
    ISettingItem item8504 = new SettingItem();
    ISettingItem item8505 = new SettingItem();
    ISettingItem item850601 = new SettingItem();
    ISettingItem item850602 = new SettingItem();
    ISettingItem item850701 = new SettingItem();
    ISettingItem item850702 = new SettingItem();
    ISettingItem item85ff = new SettingItem();
    ISettingItem tempSet = new SettingItem();
    //0x8D灯光亮度
    ISettingItem item_light_adj=new SettingItem();

    String[][] str_8028 = {
            {getStr(R.string.OFF),
                    getStr(R.string.ON)},
            {"05802800", "05802801"}};

    ISettingItem item_0x29 = new SettingItem();
    String[][] str_8029 = {
            {getStr(R.string.OFF),
                    getStr(R.string.ON)},
            {"05802900", "05802901"}};

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ArrayList<ISettingItem> settingListCar = new ArrayList<ISettingItem>();
    IMenuItem menuSettingCar = new MenuItem();

    Object[][] light_obj = {{R.string.golf_Minimum}, {"000000"}};

    private void initSetting() {
        item_light_adj.setItemTitle(getStr(R.string.str_light_intensity));
        item_light_adj.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_light_adj.setShowValue("0");

        item_rear_wiper.setItemTitle(getStr(R.string.raise_rear_wiper));
        String[][] str_rear_wiper = {
                {getStr(R.string.raise_rear_wiper_stop),
                        getStr(R.string.raise_rear_wiper_start)},
                {"05800200", "05800201"}};
        item_rear_wiper.setItemDialogStr(str_rear_wiper);

        item_driver_assistance
                .setItemTitle(getStr(R.string.raise_driver_assistance));
        String[][] str_driver_assistance = {
                {getStr(R.string.raise_driver_assistance_stop),
                        getStr(R.string.raise_driver_assistance_start)},
                {"05801100", "05801101"}};
        item_driver_assistance.setItemDialogStr(str_driver_assistance);

        item_driver_assistance_2
                .setItemTitle(getStr(R.string.ParkingAssist));
        String[][] str_driver_assistance_2 = {
                {getStr(R.string.raise_driver_assistance_stop_2),
                        getStr(R.string.raise_driver_assistance_start_2)},
                {"05800100", "05800101"}};
        item_driver_assistance_2.setItemDialogStr(str_driver_assistance_2);

        item_temp_unit.setItemTitle(getStr(R.string.Peugeot_TempUnit));
        String[][] temp_unit = {
                {getStr(R.string.hw_ford_temp_c),
                        getStr(R.string.hw_ford_temp_f)},
                {"05801400", "05801401"}};
        item_temp_unit.setItemDialogStr(temp_unit);

        item_doorself_locking
                .setItemTitle(getStr(R.string.raise_CarDoorSelf_locking));
        String[][] doorself_locking = {
                {getStr(R.string.raise_CarDoorSelf_locking_stop),
                        getStr(R.string.raise_CarDoorSelf_locking_start)},
                {"048F06", "048F05"}};
        item_doorself_locking.setItemDialogStr(doorself_locking);
        item_doorself_locking.setItemType(MyContants.SETTING_NO_DIALOG);

        item_central_door_lock
                .setItemTitle(getStr(R.string.raise_Central_door_lock));
        String[][] str_central_door_lock = {
                {getStr(R.string.raise_Central_door_lock_no),
                        getStr(R.string.raise_Central_door_lock_yes)},
                {"048F08", "048F07"}};
        item_central_door_lock.setItemDialogStr(str_central_door_lock);
        item_central_door_lock.setItemType(MyContants.SETTING_NO_DIALOG);


        item_raise_light.setItemTitle(getStr(R.string.raise_light));
        String[][] str_raise_light = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05800300", "05800301"}};
        item_raise_light.setItemDialogStr(str_raise_light);

        item_atmosphereLight
                .setItemTitle(getStr(R.string.raise_AtmosphereLight));
        String[][] atmosphereLight = {
                {getStr(R.string.hw_gm_close),
                        getStr(R.string.hw_toyota_sub_lever0),
                        getStr(R.string.hw_toyota_sub_lever1),
                        getStr(R.string.hw_toyota_sub_lever2),
                        getStr(R.string.hw_toyota_sub_lever3),
                        getStr(R.string.hw_toyota_sub_lever4),
                        getStr(R.string.hw_toyota_sub_lever5),
                        getStr(R.string.golf_six),},
                {"05800500", "05800501", "05800502", "05800503", "05800504",
                        "05800505", "05800506", "05800507"}};
        item_atmosphereLight.setItemDialogStr(atmosphereLight);

        item_radar_switch.setItemTitle(getStr(R.string.raise_radar_switch));
        String[][] radar_switch = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05800600", "05800601"}};
        item_radar_switch.setItemDialogStr(radar_switch);

        item_homeLight.setItemTitle(getStr(R.string.raise_HomeLight));
        String[][] homeLight = {
                {getStr(R.string.hw_gm_close),
                        getStr(R.string.raise_HomeLight_15s),
                        getStr(R.string.raise_HomeLight_30s),
                        getStr(R.string.raise_HomeLight_60s)},
                {"05800700", "05800701", "05800702", "05800703"}};
        item_homeLight.setItemDialogStr(homeLight);

        item_welcomeLight.setItemTitle(getStr(R.string.Peugeot_WelcomeLight));
        String[][] welcomeLight = {
                {getStr(R.string.hw_gm_close),
                        getStr(R.string.raise_HomeLight_15s),
                        getStr(R.string.raise_HomeLight_30s),
                        getStr(R.string.raise_HomeLight_60s)},
                {"05800800", "05800801", "05800802", "05800803"}};
        item_welcomeLight.setItemDialogStr(welcomeLight);

        item_EQSetting.setItemTitle(getStr(R.string.Peugeot_EQSetting));
        String[][] str_EQSetting = {
                {getStr(R.string.Peugeot_ClassicSound),
                        getStr(R.string.Peugeot_CrystalMelody),
                        getStr(R.string.Peugeot_UrbanRhythm),
                        getStr(R.string.Peugeot_JungleFantasy)},
                {"05800901", "05800902", "05800903", "05800904"}};
        item_EQSetting.setItemDialogStr(str_EQSetting);

        item_oil_unit.setItemTitle(getStr(R.string.raise_oil_unit));
        String[][] oil_unit = {
                {getStr(R.string.raise_oil_unit_km),
                        getStr(R.string.raise_oil_unit_l),
                        getStr(R.string.raise_oil_unit_mgp)},
                {"05800A00", "05800A01", "05800A02"}};
        item_oil_unit.setItemDialogStr(oil_unit);

        item_blindAreaOff.setItemTitle(getStr(R.string.raise_df_blind));
        String[][] blindAreaOff = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05800C00", "05800C01"}};
        item_blindAreaOff.setItemDialogStr(blindAreaOff);

        item_transmitter.setItemTitle(getStr(R.string.Peugeot_Transmitter));
        String[][] transmitter = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"", ""}};
        item_transmitter.setItemDialogStr(transmitter);

        item_forever_transmitter.setItemTitle(getStr(R.string.str_permanently_engine));
        String[][] strPermanently = {
                {getStr(R.string.str_permanently_closed), getStr(R.string.str_permanently_controllable)},
                {"", ""}};
        item_forever_transmitter.setItemDialogStr(strPermanently);

        item_welcomeFunc.setItemTitle(getStr(R.string.Peugeot_WelcomeFunc));
        String[][] welcomeFunc = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05800E00", "05800E01"}};
        item_welcomeFunc.setItemDialogStr(welcomeFunc);

        item_carDoorSelect.setItemTitle(getStr(R.string.Peugeot_CarDoorSelect));
        String[][] carDoorSelect = {
                {getStr(R.string.raise_only_driver_door),
                        getStr(R.string.raise_all_doors)},
                {"05800F00", "05800F01"}};
        item_carDoorSelect.setItemDialogStr(carDoorSelect);

        item_tpmCalibration
                .setItemTitle(getStr(R.string.Peugeot_TpmCalibration));
        String[][] tpmCalibration = {
                {getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes)},
                {"05801000", "05801001"}};
        item_tpmCalibration.setItemDialogStr(tpmCalibration);

        item_afs.setItemTitle(getStr(R.string.raise_afs));
        String[][] str_afs = {
                {getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes)},
                {"05801200", "05801201"}};
        item_afs.setItemDialogStr(str_afs);

        item_lock_the_trunk.setItemTitle(getStr(R.string.raise_Lock_the_trunk));
        String[][] str_lock_the_trunk = {
                {getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes)},
                {"05801300", "05801301"}};
        item_lock_the_trunk.setItemDialogStr(str_lock_the_trunk);

        item_tired_check.setItemTitle(getStr(R.string.raise_tired_check));
        String[][] str_tired_check = {
                {getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes)},
                {"05801500", "05801501"}};
        item_tired_check.setItemDialogStr(str_tired_check);

        item_pull_ctrl.setItemTitle(getStr(R.string.raise_pull_ctrl));
        String[][] str_pull_ctrl = {
                {getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes)},
                {"05801600", "05801601"}};
        item_pull_ctrl.setItemDialogStr(str_pull_ctrl);

        item_theme_color.setItemTitle(getStr(R.string.hw_bk_theme_color));
        String[][] theme_color = {
                {getStr(R.string.hw_bk_blue), getStr(R.string.hw_bk_brown),
                        getStr(R.string.color_magenta),
                        getStr(R.string.color_skyblue),
                        getStr(R.string.color_brown)},
                {"05801700", "05801701", "05801706", "05801707", "05801708"}};
        String[][] strColor2008 = {
                {getStr(R.string.hw_bk_blue), getStr(R.string.AgateRed), getStr(R.string.EmeraldGreen),},
                {"05801700", "05801702", "05801703"},};
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot2008) {
            item_theme_color.setItemDialogStr(strColor2008);
        } else {
            item_theme_color.setItemDialogStr(theme_color);
        }

        String[][] strLCD = {
                {getStr(R.string.text_null), getStr(R.string.hw_bk_temp),
                        getStr(R.string.hw_bk_rotation_speed), getStr(R.string.hw_bk_carpc),
                        getStr(R.string.str_media), getStr(R.string.tired_detect)},
                {"", "", "", "", "", ""}};
        item_lcd_meters_left.setItemTitle(getStr(R.string.peugeot_lcd_meters_left));
        item_lcd_meters_left.setItemDialogStr(strLCD);
        item_lcd_meters_left.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_lcd_meters_right.setItemTitle(getStr(R.string.peugeot_lcd_meters_right));
        item_lcd_meters_right.setItemDialogStr(strLCD);
        item_lcd_meters_right.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        //
        item_emergency_park.setItemTitle(getStr(R.string.emergency_park));
        String[][] emergency_park = {
                {getStr(R.string.hw_gm_close), getStr(R.string.raise_hd_near), getStr(R.string.hw_bk_drive_standard), getStr(R.string.bnr_jp_far)},
                {"05801800", "05801801", "05801802", "05801803"}};
        item_emergency_park.setItemDialogStr(emergency_park);
        //
        item_stop_auto_fold_backmirror.setItemTitle(getStr(R.string.stop_auto_fold_backmirror));
        String[][] stop_auto_fold = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05801900", "05801901"}};
        item_stop_auto_fold_backmirror.setItemDialogStr(stop_auto_fold);

        item_cartype.setItemTitle(getStr(R.string.set_cartype));
        String[][] cartype = {
                {getStr(R.string.rs_df_no), getStr(R.string.set_low), getStr(R.string.set_mid), getStr(R.string.set_high)},
                {"", "", "", ""}//空数据内容
        };
        item_cartype.setItemDialogStr(cartype);
        int type = (int) new SharedPreferencesUtil(mServiceContext).get("PSA_CAR_TYPE", 0);
        item_cartype.setItemIndex(type);

        //
        itemElectricTrunk.setItemTitle(getStr(R.string.electric_trunk));
        String[][] elecTrunk = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05801A00", "05801A01"}
        };
        itemElectricTrunk.setItemDialogStr(elecTrunk);
        //
        itemTrunkAutoOpen.setItemTitle(getStr(R.string.trunk_auto_lock));
        String[][] trunkAutoOpen = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05801B00", "05801B01"}
        };
        itemTrunkAutoOpen.setItemDialogStr(trunkAutoOpen);
        //
        itemOverSpeedAlarm.setItemTitle(getStr(R.string.hw_bk_limit_speed));
        String[][] speedAlarm = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05801C00", "05801C01"}
        };
        itemOverSpeedAlarm.setItemDialogStr(speedAlarm);
        //
        itemTrafficIconRecognization.setItemTitle(getStr(R.string.raise_hd_traffic_icon));
        String[][] trafficIcon = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05801D00", "05801D01"}
        };
        itemTrafficIconRecognization.setItemDialogStr(trafficIcon);
        //
        itemDoorMirrorAutoAdjust.setItemTitle(getStr(R.string.rearview_mirror_auto_refold));
        String[][] doorMirror = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05801E00", "05801E01"}
        };
        itemDoorMirrorAutoAdjust.setItemDialogStr(doorMirror);
        //
        itemLanguage27.setItemTitle(getStr(R.string.Doblo_Language));
        String[][] language = {
                {getStr(R.string.English), getStr(R.string.Chinese), getStr(R.string.French),
                        getStr(R.string.Spanish), getStr(R.string.Brazil), getStr(R.string.German),
                        getStr(R.string.Italian), getStr(R.string.Portuguese), getStr(R.string.Dutch),
                        getStr(R.string.greek), getStr(R.string.Polish), getStr(R.string.Turkish),
                        getStr(R.string.Russian), getStr(R.string.Czech), getStr(R.string.hrvatski),
                        getStr(R.string.magyar), getStr(R.string.raise_language_arabic), getStr(R.string.danish),
                        getStr(R.string.bulgarian), getStr(R.string.eesti), getStr(R.string.finnish),
                        getStr(R.string.Norwegian), getStr(R.string.romanian), getStr(R.string.srpski),
                        getStr(R.string.swedish), getStr(R.string.ykpaihcbka), getStr(R.string.viet),
                        getStr(R.string.ChineseTW), getStr(R.string.japanese), getStr(R.string.korean),
                        getStr(R.string.str_lan_hebrew), getStr(R.string.str_lan_persia)},
                {"05800B00", "05800B01", "05800B02", "05800B03", "05800B04",
                        "05800B05", "05800B06", "05800B07", "05800B08", "05800B09",
                        "05800B0A", "05800B0B", "05800B0C", "05800B0D", "05800B0E",
                        "05800B0F", "05800B10", "05800B11", "05800B12", "05800B13",
                        "05800B14", "05800B15", "05800B16", "05800B17", "05800B18",
                        "05800B19", "05800B1A", "05800B1B", "05800B1C", "05800B1D", "05800B1E", "05800B1F"}
        };
        itemLanguage27.setItemDialogStr(language);

        itemMergeAssistant.setItemTitle(getStr(R.string.str_merge_line_assist));
        String[][] strMerge = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05801F00", "05801F01"}
        };
        itemMergeAssistant.setItemDialogStr(strMerge);

        itemAntiCollision.setItemTitle(getStr(R.string.jp_avoid_crash));
        String[][] strAntiCollision = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05802000", "05802001"}
        };
        itemAntiCollision.setItemDialogStr(strAntiCollision);

        itemNoKeyEnterSystem.setItemTitle(getStr(R.string.NoKeyEnterSystem));
        String[][] str0x21 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05802100", "05802101"}
        };
        itemNoKeyEnterSystem.setItemDialogStr(str0x21);

        itemFarNearLight.setItemTitle(getStr(R.string.FarNearLightIntelligentSystem));
        String[][] str0x22 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05802200", "05802201"}
        };
        itemFarNearLight.setItemDialogStr(str0x22);

        itemDecoderMergeAntiCollisonSound.setItemTitle(getStr(R.string.DecoderMergeAntiCollisionSound));
        String[][] str0x23 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05802300", "05802301"}
        };
        itemDecoderMergeAntiCollisonSound.setItemDialogStr(str0x23);

        item_0x24.setItemTitle(getStr(R.string.str_luggage_lock));
        String[][] str0x24 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05802400", "05802401"}
        };
        item_0x24.setItemDialogStr(str0x24);

        item_0x2A.setItemTitle(getStr(R.string.str_keyless_inductive_automatic));
        String[][] str0x2A = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05802A00", "05802A01"}
        };
        item_0x2A.setItemDialogStr(str0x2A);

        item_0x25.setItemTitle(getStr(R.string.str_steering_retracts_automatically));
        String[][] str0x25 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05802500", "05802501"}
        };
        item_0x25.setItemDialogStr(str0x25);

        item_0x26.setItemTitle(getStr(R.string.str_automatic_headlights));
        String[][] str0x26 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05802600", "05802601"}
        };
        item_0x26.setItemDialogStr(str0x26);

        item_0x27.setItemTitle(getStr(R.string.bnr_jp_beep_ctrl));
        String[][] str0x27 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05802700", "05802701"}
        };
        item_0x27.setItemDialogStr(str0x27);

        item_0x28.setItemTitle(getStr(R.string.hw_gm_adapt_front_light));
        item_0x28.setItemDialogStr(str_8028);
        item_0x29.setItemTitle(getStr(R.string.ldw));
        item_0x29.setItemDialogStr(str_8029);

        item_0x2B.setItemTitle(getStr(R.string.blind_spot_monitor));
        String[][] str0x2B = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05802B00", "05802B01"}
        };
        item_0x2B.setItemDialogStr(str0x2B);

        item_0x2C.setItemTitle(getStr(R.string.str_examine));
        String[][] str0x2C = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"05802C00", "05802C01"}
        };
        item_0x2C.setItemDialogStr(str0x2C);

        item_radar_window.setItemTitle(getStr(R.string.radar_popup_switch));
        String[][] strRadarWindow = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"", ""}
        };
        item_radar_window.setItemDialogStr(strRadarWindow);
        int carType = (int) new SharedPreferencesUtil(mServiceContext).get("PSA_RADAR_WINDOW", 0);
        item_radar_window.setItemIndex(carType);

        item_reset_air.setItemTitle(getStr(R.string.hw_bk_set_reset) + getStr(R.string.air));
        item_reset_air.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

        item8501.setItemTitle(getStr(R.string.in_car_mode));
        String[][] str8501 = {
                {getStr(R.string.Peugeot_Disable), getStr(R.string.raise_dynamic), getStr(R.string.bnr_jp_comfort)},
                {"05850100", "05850101", "05850102"}
        };
        item8501.setItemDialogStr(str8501);

        item8502.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
        String[][] str8502 = {
                {"0", "1", "2", "3", "4", "5", "6"},
                {"05850200", "05850201", "05850202", "05850203", "05850204", "05850205", "05850206"}
        };
        item8502.setItemDialogStr(str8502);

        item8503.setItemTitle(getStr(R.string.Ion_generator));
        String[][] str8503 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_bk_clean), getStr(R.string.hw_bk_comfort)},
                {"05850300", "05850301", "05850302"}
        };
        item8503.setItemDialogStr(str8503);

        item8504.setItemTitle(getStr(R.string.sound_effect));
        String[][] str8504 = {
                {getStr(R.string.eq_user), getStr(R.string.classical1), getStr(R.string.eq_jazz_blue),
                        getStr(R.string.popular), getStr(R.string.vocal), getStr(R.string.electronic_music)},
                {"05850400", "05850401", "05850402", "05850403", "05850404", "05850405"}
        };
        item8504.setItemDialogStr(str8504);

        item8505.setItemTitle(getStr(R.string.GolfDriveMode));
        String[][] str8505 = {
                {getStr(R.string.kmrRevesinglin2), getStr(R.string.sports)},
                {"05850500", "05850501"}
        };
        item8505.setItemDialogStr(str8505);

        item850601.setItemTitle(getStr(R.string.str_driver_massage) + getStr(R.string.type));
        String[][] str850601 = {
                {"1", "2", "3", "4", "5"},
                {"", "", "", "", ""}
        };
        item850601.setItemDialogStr(str850601);

        item850602.setItemTitle(getStr(R.string.str_driver_massage) + getStr(R.string.level));
        String[][] str850602 = {
                {getStr(R.string.OFF), getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
                {"", "", "", ""}
        };
        item850602.setItemDialogStr(str850602);

        item850701.setItemTitle(getStr(R.string.str_passenger_massage) + getStr(R.string.type));
        String[][] str850701 = {
                {"1", "2", "3", "4", "5"},
                {"", "", "", "", ""}
        };
        item850701.setItemDialogStr(str850701);

        item850702.setItemTitle(getStr(R.string.str_passenger_massage) + getStr(R.string.level));
        String[][] str850702 = {
                {getStr(R.string.OFF), getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
                {"", "", "", ""}
        };
        item850702.setItemDialogStr(str850702);


        item85ff.setItemTitle(getStr(R.string.hw_bk_init_mode));
        String[][] str85ff = {
                {getStr(R.string.initialize_dynamic_mode), getStr(R.string.initialize_comfort_mode)},
                {"0585ff00", "0585ff01"}
        };
        item85ff.setItemDialogStr(str85ff);

        tempSet.setItemTitle(getStr(R.string.UnitTemp));
        tempSet.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        int value = (Integer) mSharedPreferencesUtil.get("temp_value", 0);
        tempSet.setShowValue(value + "");

        settingList = addToSettingItem(settingList, item_transmitter);
        settingList = addToSettingItem(settingList, item_forever_transmitter);
        settingList = addToSettingItem(settingList, item_light_adj);

        //支持后雨刷器
        settingList = addToSettingItem(settingList, item_rear_wiper);
        settingList = addToSettingItem(settingList, item_driver_assistance_2);
        settingList = addToSettingItem(settingList, item_doorself_locking);
        settingList = addToSettingItem(settingList, item_central_door_lock);
        settingList = addToSettingItem(settingList, item_blindAreaOff);
        settingList = addToSettingItem(settingList, item_welcomeFunc);
        settingList = addToSettingItem(settingList, item_carDoorSelect);

        //all 胎压标定
        settingList = addToSettingItem(settingList, item_tpmCalibration);
        settingList = addToSettingItem(settingList, item_driver_assistance);
        settingList = addToSettingItem(settingList, item_afs);
        settingList = addToSettingItem(settingList, item_lock_the_trunk);

        settingList = addToSettingItem(settingList, item_0x2A);
        //all v2.07.004增加2个
        settingList = addToSettingItem(settingList, itemMergeAssistant);
        settingList = addToSettingItem(settingList, itemAntiCollision);

        settingList = addToSettingItem(settingList, itemDecoderMergeAntiCollisonSound);

        //====》设置项1

        settingList = addToSettingItem(settingList, item_temp_unit);//温度单位
        //行车电脑当前页（去掉）
        settingList = addToSettingItem(settingList, item_raise_light);//日间照明灯
        settingList = addToSettingItem(settingList, itemElectricTrunk);//电动后备箱
        settingList = addToSettingItem(settingList, itemTrunkAutoOpen);//后备箱自动开启
        settingList = addToSettingItem(settingList, item_oil_unit);//油耗单位设置
        settingList = addToSettingItem(settingList, item_emergency_park);//紧急制动
        settingList = addToSettingItem(settingList, item_atmosphereLight);//氛围照明状态
        settingList = addToSettingItem(settingList, item_radar_switch);//倒车雷达停用
        //倒车状态,P档或手刹，小灯状态（只是信息）
        settingList = addToSettingItem(settingList, item_homeLight);//伴我回家照明
        settingList = addToSettingItem(settingList, item_welcomeLight);//迎宾照明
        settingList = addToSettingItem(settingList, itemDoorMirrorAutoAdjust);//后视镜自适应
        settingList = addToSettingItem(settingList, item_EQSetting);//音效设置
        settingList = addToSettingItem(settingList, item_stop_auto_fold_backmirror);//禁用自动折叠后视镜
        settingList = addToSettingItem(settingList, itemLanguage27);//语言0x27全
        settingList = addToSettingItem(settingList, item_tired_check);//疲劳检测系统
        settingList = addToSettingItem(settingList, item_pull_ctrl);//牵引力控制系统
        settingList = addToSettingItem(settingList, item_theme_color);//主题颜色
        settingList = addToSettingItem(settingList, itemOverSpeedAlarm);//限速提示
        settingList = addToSettingItem(settingList, itemTrafficIconRecognization);//交通标志识别
        //=====》设置项2
        settingList = addToSettingItem(settingList, itemNoKeyEnterSystem);//无钥匙进入系统
        settingList = addToSettingItem(settingList, itemFarNearLight);//远近光智能辅助系统
        //
        settingList = addToSettingItem(settingList, item_lcd_meters_left);//液晶仪表自定义模式
        settingList = addToSettingItem(settingList, item_lcd_meters_right);
        //
        settingList = addToSettingItem(settingList, item_cartype);//车型配置
        settingList = addToSettingItem(settingList, item_0x24);
        settingList = addToSettingItem(settingList, item_0x25);
        settingList = addToSettingItem(settingList, item_0x26);
        settingList = addToSettingItem(settingList, item_0x27);
        settingList = addToSettingItem(settingList, item_0x2B);
        settingList = addToSettingItem(settingList, item_reset_air);
        settingListCar = addToSettingItem(settingListCar, item8501);
        settingListCar = addToSettingItem(settingListCar, item8502);
        settingListCar = addToSettingItem(settingListCar, item8503);
        settingListCar = addToSettingItem(settingListCar, item8504);
        settingListCar = addToSettingItem(settingListCar, item8505);
        settingListCar = addToSettingItem(settingListCar, item850601);
        settingListCar = addToSettingItem(settingListCar, item850602);
        settingListCar = addToSettingItem(settingListCar, item850701);
        settingListCar = addToSettingItem(settingListCar, item850702);
        settingListCar = addToSettingItem(settingListCar, item85ff);

        settingList = addToSettingItem(settingList, item_0x29);
        settingList = addToSettingItem(settingList, item_0x2C);
        settingList = addToSettingItem(settingList, item_radar_window);
        settingList = addToSettingItem(settingList, tempSet);
        menuSetting.setMenuTitle(getStr(R.string.str_other_setting));
        menuSetting.setSettingItem(settingList);

        menuSettingCar.setMenuTitle(getStr(R.string.in_car_mode));
        menuSettingCar.setSettingItem(settingListCar);

        allMenu = addToMenu(allMenu, menuSetting);
        allMenu = addToMenu(allMenu, menuSettingCar);
    }

    ArrayList<ISettingItem> air_setting=new ArrayList<>();
    IMenuItem menu_air_preset=new MenuItem();
    int air_preset_value=0;
    ISettingItem item_air_preset_on=new SettingItem();
    String[][] obj_air_preset={
            {getStr(R.string.OFF),getStr(R.string.ON)},
            {"",""}
    };
    int monday_value=0;
    ISettingItem item_monday=new SettingItem();
    String[][] obj_monday={
            {getStr(R.string.OFF),getStr(R.string.ON)},
            {"",""}
    };
    int tuesday_value=0;
    ISettingItem item_tuesday=new SettingItem();
    String[][] obj_tuesday={
            {getStr(R.string.OFF),getStr(R.string.ON)},
            {"",""}
    };
    int wednesday_value=0;
    ISettingItem item_wednesday=new SettingItem();
    String[][] obj_wednesday={
            {getStr(R.string.OFF),getStr(R.string.ON)},
            {"",""}
    };
    int thursday_value=0;
    ISettingItem item_thursday=new SettingItem();
    String[][] obj_thursday={
            {getStr(R.string.OFF),getStr(R.string.ON)},
            {"",""}
    };
    int friday_value=0;
    ISettingItem item_friday=new SettingItem();
    String[][] obj_friday={
            {getStr(R.string.OFF),getStr(R.string.ON)},
            {"",""}
    };
    int saturday_value=0;
    ISettingItem item_saturday=new SettingItem();
    String[][] obj_saturday={
            {getStr(R.string.OFF),getStr(R.string.ON)},
            {"",""}
    };
    int sunday_value=0;
    ISettingItem item_sunday=new SettingItem();
    String[][] obj_sunday={
            {getStr(R.string.OFF),getStr(R.string.ON)},
            {"",""}
    };
    ISettingItem item_sum_minute=new SettingItem();
    public void initAirPreset(){
        item_air_preset_on.setItemTitle(getStr(R.string.switch_off_on));
        item_air_preset_on.setItemDialogStr(obj_air_preset);
        air_setting=addToSettingItem(air_setting,item_air_preset_on);

        item_monday.setItemTitle(getStr(R.string.monday));
        item_monday.setItemDialogStr(obj_monday);
        air_setting=addToSettingItem(air_setting,item_monday);

        item_tuesday.setItemTitle(getStr(R.string.tuesday));
        item_tuesday.setItemDialogStr(obj_tuesday);
        air_setting=addToSettingItem(air_setting,item_tuesday);

        item_wednesday.setItemTitle(getStr(R.string.wednesday));
        item_wednesday.setItemDialogStr(obj_wednesday);
        air_setting=addToSettingItem(air_setting,item_wednesday);

        item_thursday.setItemTitle(getStr(R.string.thursday));
        item_thursday.setItemDialogStr(obj_thursday);
        air_setting=addToSettingItem(air_setting,item_thursday);

        item_friday.setItemTitle(getStr(R.string.friday));
        item_friday.setItemDialogStr(obj_friday);
        air_setting=addToSettingItem(air_setting,item_friday);

        item_saturday.setItemTitle(getStr(R.string.saturday));
        item_saturday.setItemDialogStr(obj_saturday);
        air_setting=addToSettingItem(air_setting,item_saturday);

        item_sunday.setItemTitle(getStr(R.string.sunday));
        item_sunday.setItemDialogStr(obj_sunday);
        air_setting=addToSettingItem(air_setting,item_sunday);

        item_sum_minute.setItemTitle(getStr(R.string.total_minute));
        item_sum_minute.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_sum_minute.setShowValue("0");
        air_setting=addToSettingItem(air_setting,item_sum_minute);

        menu_air_preset.setMenuTitle(getStr(R.string.air_preset_setting));
        menu_air_preset.setSettingItem(air_setting);
        allMenu = addToMenu(allMenu, menu_air_preset);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(
                getStr(R.string.Peugeot_TpmCalibration))) {
            item_tpmCalibration.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
        if (iSettingItem.getItemTitle().equals(
                getStr(R.string.peugeot_lcd_meters_left))) {
            item_lcd_meters_left.setItemIndex(which);
            lcd_left = which;
            sendLcdCmd();
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
        if (iSettingItem.getItemTitle().equals(
                getStr(R.string.peugeot_lcd_meters_right))) {
            item_lcd_meters_right.setItemIndex(which);
            lcd_right = which;
            sendLcdCmd();
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.set_cartype))) {
            new SharedPreferencesUtil(mServiceContext).put("PSA_CAR_TYPE", (which));
            item_cartype.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
            byte[] data = new byte[5];
            data[0] = 0x06;
            data[1] = (byte) 0xA7;
            data[3] = (byte) (which);
            data[4] = 0x00;
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot3008) {
                data[2] = 0x00;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_14Peugeot408
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_19Peugeot408) {
                data[2] = 0x01;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot4008 ) {
                data[2] = 0x02;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_PSA_BRAZIL_C4) {
                data[2] = 0x04;
            } else if (AutoCanBusType.eCBT_RAISE_Peugeot3008_Screen == CanApp.getCanBusType()
            ) {
                data[2] = 0x05;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_PeugeotRZC_C3_NoAIR
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_2022_ES600_NO_AIR
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_2014_408_NO_AIR
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_2013_C4L_NO_AIR
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_14_present_408
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Peugeot_2014_present_C4L_NOAIR) {
                data[2] = 0x50;
            } else {
                data[2] = 0x03;
            }
            sendCmdToCan(data, data.length);
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.Peugeot_Transmitter))) {
            iSettingItem.setItemIndex(which);
            sendStarStopCmd(which, item_forever_transmitter.getItemIndex());
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_permanently_engine))) {
            iSettingItem.setItemIndex(which);
            sendStarStopCmd(item_transmitter.getItemIndex(), which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.radar_popup_switch))) {
            iSettingItem.setItemIndex(which);
            new SharedPreferencesUtil(mServiceContext).put("PSA_RADAR_WINDOW", which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_bk_set_reset) + getStr(R.string.air))) {
            sendStringCmd("058affff");
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_driver_massage) + getStr(R.string.type))) {
            iSettingItem.setItemIndex(which);
            byte[] data = new byte[4];
            data[0] = 0x05;
            data[1] = (byte) 0x85;
            data[2] = 0x06;
            data[3] = (byte) (((item850601.getItemIndex() + 1) << 4) | item850602.getItemIndex());
            sendCmdToCan(data, data.length);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_driver_massage) + getStr(R.string.level))) {
            iSettingItem.setItemIndex(which);
            byte[] data = new byte[4];
            data[0] = 0x05;
            data[1] = (byte) 0x85;
            data[2] = 0x06;
            data[3] = (byte) (((item850601.getItemIndex() + 1) << 4) | item850602.getItemIndex());
            sendCmdToCan(data, data.length);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_passenger_massage) + getStr(R.string.type))) {
            iSettingItem.setItemIndex(which);
            byte[] data = new byte[4];
            data[0] = 0x05;
            data[1] = (byte) 0x85;
            data[2] = 0x07;
            data[3] = (byte) (((item850701.getItemIndex() + 1) << 4) | item850702.getItemIndex());
            sendCmdToCan(data, data.length);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_passenger_massage) + getStr(R.string.level))) {
            iSettingItem.setItemIndex(which);
            byte[] data = new byte[4];
            data[0] = 0x05;
            data[1] = (byte) 0x85;
            data[2] = 0x07;
            data[3] = (byte) (((item850701.getItemIndex() + 1) << 4) | item850702.getItemIndex());
            sendCmdToCan(data, data.length);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_bk_init_mode))) {
            iSettingItem.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

        //空调预设
        if (iSettingItem.getItemTitle().equals(getStr(R.string.switch_off_on))) {
            iSettingItem.setItemIndex(which);
            air_preset_value=which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.monday))) {
            iSettingItem.setItemIndex(which);
            monday_value=which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.tuesday))) {
            iSettingItem.setItemIndex(which);
            tuesday_value=which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.wednesday))) {
            iSettingItem.setItemIndex(which);
            wednesday_value=which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.thursday))) {
            iSettingItem.setItemIndex(which);
            thursday_value=which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.friday))) {
            iSettingItem.setItemIndex(which);
            friday_value=which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.saturday))) {
            iSettingItem.setItemIndex(which);
            saturday_value=which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.sunday))) {
            iSettingItem.setItemIndex(which);
            sunday_value=which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }

    private static int preset_min2=0;
    private static int preset_min1=0;
    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.UnitTemp))) {
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > -10) {
                value--;
                iSettingItem.setShowValue(value + "");
                mSharedPreferencesUtil.put("temp_value", value);
            }
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_light_intensity))){
            int lightValue=Integer.parseInt(iSettingItem.getShowValue());
            if (lightValue>0){
                lightValue--;
                iSettingItem.setShowValue(lightValue+"");
                byte[] cmdArr=new byte[3];
                cmdArr[0]=0x04;
                cmdArr[1]= (byte) 0x8D;
                cmdArr[2]= (byte) lightValue;
                sendCmdToCan(cmdArr,cmdArr.length);
            }
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.total_minute))) {
            if (preset_min2==0){
                preset_min1--;
                preset_min2=255;
            }else {
                preset_min2--;
            }
            byte[] airPreset=new byte[5];
            airPreset[0]=0x06;
            airPreset[1]= (byte) 0x8B;
            airPreset[2]= (byte) (sunday_value+saturday_value*2+friday_value*4+thursday_value*8+wednesday_value*16+tuesday_value*32+monday_value*64+air_preset_value*128);
            airPreset[3]= (byte) preset_min1;
            airPreset[4]= (byte) preset_min2;
            sendCmdToCan(airPreset,airPreset.length);
            int sum=preset_min1*256+preset_min2;
            item_sum_minute.setShowValue(sum/60+":"+sum%60);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.UnitTemp))) {
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 10) {
                value += 1;
                iSettingItem.setShowValue(value + "");
                mSharedPreferencesUtil.put("temp_value", value);
            }
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_light_intensity))){
            int lightValue=Integer.parseInt(iSettingItem.getShowValue());
            if (lightValue<15){
                lightValue++;
                iSettingItem.setShowValue(lightValue+"");
                byte[] cmdArr=new byte[3];
                cmdArr[0]=0x04;
                cmdArr[1]= (byte) 0x8D;
                cmdArr[2]= (byte) lightValue;
                sendCmdToCan(cmdArr,cmdArr.length);
            }
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.total_minute))) {
            if (preset_min2==255){
                preset_min1++;
                preset_min2=0;
            }else {
                preset_min2++;
            }
            byte[] airPreset=new byte[5];
            airPreset[0]=0x06;
            airPreset[1]= (byte) 0x8B;
            airPreset[2]= (byte) (sunday_value+saturday_value*2+friday_value*4+thursday_value*8+wednesday_value*16+tuesday_value*32+monday_value*64+air_preset_value*128);
            airPreset[3]= (byte)  preset_min1;
            airPreset[4]= (byte)  preset_min2;
            int sum=preset_min1*256+preset_min2;
            item_sum_minute.setShowValue(sum/60+":"+sum%60);
            sendCmdToCan(airPreset,airPreset.length);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void sendStarStopCmd(int type, int index) {
        if (type == 0 && index == 0) {
            sendStringCmd("05800D00");
        } else if (type == 1 && index == 0) {
            sendStringCmd("05800D01");
        } else if (type == 1 && index == 1) {
            sendStringCmd("05800D81");
        } else {
            sendStringCmd("05800D80");
        }
    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    @Override
    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;
    private Button bt_standard = null;
    private Button bt_180view = null;
    private Button bt_largerview = null;
    private Button bt_autoview = null;

    class ChangAnRadarOnClick implements RadarOnClick {
        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.camera_change:
                    break;
                case R.id.crtl_360_left://360度 3008
                    sendStringCmd("04A807");
                    break;
                case R.id.crtl_360_right:
//				sendStringCmd("83020A04");
                    break;
                case R.id.crtl_360_vision_set:
//				sendStringCmd("83020A05");
                    break;
                case R.id.crtl_360_rear://后视 3008
                    sendStringCmd("04A808");
                    break;
                case R.id.crtl_360_front://前视 3008
                    sendStringCmd("04A806");
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    sendStringCmd("04A800");
                    break;
                case R.id.quanjing_standard:
                    sendStringCmd("04A802");
//			    byte cmdByte[] = new byte[3];
//		        cmdByte[0] = (byte) 0x01;
//		        cmdByte[1] = (byte) 0xA8;
//		        cmdByte[1] = (byte) 0x02;
                    break;
                case R.id.quanjing_180view:
                    sendStringCmd("04A803");
                    break;
                case R.id.quanjing_largerview:
                    sendStringCmd("04A804");
                    break;
                case R.id.quanjing_autoview:
                    sendStringCmd("04A805");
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

            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON = 2;

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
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
        }
    }

    ArrayList<ICarInfoItem> myCarInfoList = null;

    @Override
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
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    private int eqMode = 1;

    class EqPageOnClick implements OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[10];
            data[0] = (byte) 11;//协议0x08不对
            data[1] = (byte) 0xC5;

            switch (v.getId()) {
                case R.id.btn_reset_eq:
                    break;
                case R.id.btn_treb_add:
                    if (mEqDataInfo.m_bTre < 14) {
                        mEqDataInfo.m_bTre++;
                    }
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre > 0) {
                        mEqDataInfo.m_bTre--;
                    }
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid < 14) {
                        mEqDataInfo.m_bMid++;
                    }
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid > 0) {
                        mEqDataInfo.m_bMid--;
                    }
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass < 14) {
                        mEqDataInfo.m_bBass++;
                    }
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass > 0) {
                        mEqDataInfo.m_bBass--;
                    }
                    break;
                case R.id.btn_balance_left:
                    if (mEqDataInfo.m_bBal >= 1) {
                        mEqDataInfo.m_bBal = (byte) (mEqDataInfo.m_bBal - 1);
                    }
                    if (mEqDataInfo.m_bBal <= 0) {
                        mEqDataInfo.m_bBal = 0;
                    }
                    break;
                case R.id.btn_balance_right:
                    if (mEqDataInfo.m_bBal < 14) {
                        mEqDataInfo.m_bBal = (byte) (mEqDataInfo.m_bBal + 1);
                    }
                    if (mEqDataInfo.m_bBal >= 14) {
                        mEqDataInfo.m_bBal = 14;
                    }
                    break;
                case R.id.btn_balance_down:
                    if (mEqDataInfo.m_bFad < 14) {
                        mEqDataInfo.m_bFad = (byte) (mEqDataInfo.m_bFad + 1);
                    }
                    if (mEqDataInfo.m_bFad >= 14) {
                        mEqDataInfo.m_bFad = 14;
                    }
                    break;
                case R.id.btn_balance_up:
                    if (mEqDataInfo.m_bFad >= 1) {
                        mEqDataInfo.m_bFad = (byte) (mEqDataInfo.m_bFad - 1);
                    }
                    if (mEqDataInfo.m_bFad <= 0) {
                        mEqDataInfo.m_bFad = 0;
                    }
                    break;
                case R.id.btn_vol_add://Subwoofer add
                    if (mEqDataInfo.m_bCurrVol < 6) {
                        mEqDataInfo.m_bCurrVol = (byte) (mEqDataInfo.m_bCurrVol + 1);
                    }
                    break;
                case R.id.btn_vol_sub://Subwoofer sub
                    if (mEqDataInfo.m_bCurrVol > 0) {
                        mEqDataInfo.m_bCurrVol = (byte) (mEqDataInfo.m_bCurrVol - 1);
                    }
                    break;
                case R.id.btn_speed_add:
                    if (mEqDataInfo.m_bSpeedOfLinkage < 5) {
                        mEqDataInfo.m_bSpeedOfLinkage++;
                    }
                    break;
                case R.id.btn_speed_sub:
                    if (mEqDataInfo.m_bSpeedOfLinkage > 0) {
                        mEqDataInfo.m_bSpeedOfLinkage--;
                    }
                    break;
                case R.id.tv_mute://Loudness
                    mEqDataInfo.m_bMute = (byte) (1 - mEqDataInfo.m_bMute);
                    break;
                case R.id.tv_SurroundSound://VolumeLinkedSpeed
                    mEqDataInfo.m_bSurroundSound = (byte) (1 - mEqDataInfo.m_bSurroundSound);
                    break;
                case R.id.tv_on_off_temp://CentrikSpeaker
                    mEqDataInfo.m_bOnOffTemp = (byte) (1 - mEqDataInfo.m_bOnOffTemp);
                    break;
                default:
                    break;
            }
            switch (mEqDataInfo.m_bSpeedOfLinkage) {
                case 0x00:
                    mEqDataInfo.m_bSpeedOfLinkageRid = R.string.eq_user;
                    break;
                case 0x01:
                    mEqDataInfo.m_bSpeedOfLinkageRid = R.string.eq_classical;
                    break;
                case 0x02:
                    mEqDataInfo.m_bSpeedOfLinkageRid = R.string.eq_jazz_blue;
                    break;
                case 0x03:
                    mEqDataInfo.m_bSpeedOfLinkageRid = R.string.eq_pop_rock;
                    break;
                case 0x04:
                    mEqDataInfo.m_bSpeedOfLinkageRid = R.string.eq_vocal;
                    break;
                case 0x05:
                    mEqDataInfo.m_bSpeedOfLinkageRid = R.string.eq_techno;
                    break;
            }
            data[2] = mEqDataInfo.m_bFad;
            data[3] = mEqDataInfo.m_bBal;
            data[4] = mEqDataInfo.m_bBass;
            data[5] = mEqDataInfo.m_bTre;
            data[6] = mEqDataInfo.m_bMid;
            data[7] = (byte) (128 * mEqDataInfo.m_bMute
                    + 64 * mEqDataInfo.m_bSurroundSound + mEqDataInfo.m_bSpeedOfLinkage);
            data[8] = (byte) (16 * mEqDataInfo.m_bOnOffTemp + mEqDataInfo.m_bCurrVol);
            data[9] = (byte) eqMode;//功放1
            sendCmdToCan(data, data.length);
            mCanbusData.setRefreshType(CanBaseData.CanEQType);
            NotifyUI(mCanbusData, 1);
        }
    }

    /**
     * 如果有差异，则需子类复写实现跳转
     */
    @Override
    public void dealAirSet() {
        if (AutoCanBusType.eCBT_RAISE_14Peugeot408 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_16Peugeot308 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot4008 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_19Peugeot408 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot_2014_408_NO_AIR == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_Peugeot508L == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_PSA_BRAZIL_C4 == CanApp.getCanBusType()) {
            if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
                CanApp.GetInstance().getActivity().finish();
            } else {
                Util.goToFragment(mServiceContext,
                        Fragment_AirSetMondeo.class.getName());
            }
        } else {
            Toast.makeText(mServiceContext,
                    getStr(R.string.air_conditioning_not_support),
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * ================================================
     */

    private void read360State(byte[] pData, int size) {// pData[0] = 0xFD ,pData[1] = length, pData[2]=type
        if (Util.getData(pData[3], 7) == 1) {
            handle360Video(true);
        }
        if (Util.getData(pData[3], 7) == 0) {
            handle360Video(false);
        }
        readPanoMode(Util.getData(pData[3], 0, 3));
    }

    private void readPanoMode(int mode) {
        if (bt_standard == null || bt_180view == null || bt_autoview == null || bt_largerview == null) {
            return;
        }
        switch (mode) {
            case 0x01:
                bt_standard.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
                bt_autoview.setTextColor(mServiceContext.getColor(R.color.black));
                bt_largerview.setTextColor(mServiceContext.getColor(R.color.black));
                bt_180view.setTextColor(mServiceContext.getColor(R.color.black));
                break;
            case 0x02:
                bt_standard.setTextColor(mServiceContext.getColor(R.color.black));
                bt_autoview.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
                bt_largerview.setTextColor(mServiceContext.getColor(R.color.black));
                bt_180view.setTextColor(mServiceContext.getColor(R.color.black));
                break;
            case 0x03:
                bt_standard.setTextColor(mServiceContext.getColor(R.color.black));
                bt_autoview.setTextColor(mServiceContext.getColor(R.color.black));
                bt_largerview.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
                bt_180view.setTextColor(mServiceContext.getColor(R.color.black));
                break;
            case 0x04:
                bt_standard.setTextColor(mServiceContext.getColor(R.color.black));
                bt_autoview.setTextColor(mServiceContext.getColor(R.color.black));
                bt_largerview.setTextColor(mServiceContext.getColor(R.color.black));
                bt_180view.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
                break;
        }
    }

    //DVR
    Handler msgHandler = null;

    public void setMsgHandler(Handler msgHandler) {
        this.msgHandler = msgHandler;
    }

    private void readDvrInfo(byte[] pData) {
        if (msgHandler != null) {
            if (pData[2] == 0x60) {
                Message msg = msgHandler.obtainMessage(1, pData);
                msgHandler.sendMessage(msg);
            }
            if (pData[2] == 0x61) {
                Message msg = msgHandler.obtainMessage(2, pData);
                msgHandler.sendMessage(msg);
            }
        }
    }

    private void sendLcdCmd() {
        byte[] data = new byte[4];
        data[0] = 0x05;
        data[1] = (byte) 0x8C;
        data[2] = (byte) lcd_left;
        data[3] = (byte) lcd_right;
        sendCmdToCan(data, data.length);
    }

    private void sendMassegeCmd(int type, int cmd, int value) {
        byte[] data = new byte[4];
        data[0] = 0x05;
        data[1] = (byte) 0x84;
        if (type == 0) {
            if (cmd == 0) {
                data[2] = (byte) 0x03;
                data[3] = (byte) (value + 1);
            } else {
                if (value == 0) {
                    data[2] = (byte) 0x01;
                    data[3] = (byte) 0x00;
                } else {
                    data[2] = (byte) 0x02;
                    data[3] = (byte) (value - 1);
                }
            }
        } else {
            if (cmd == 0) {
                data[2] = (byte) 0x06;
                data[3] = (byte) (value + 1);
            } else {
                if (value == 0) {
                    data[2] = (byte) 0x04;
                    data[3] = (byte) 0x00;
                } else {
                    data[2] = (byte) 0x05;
                    data[3] = (byte) (value - 1);
                }
            }
        }
        sendCmdToCan(data, data.length);
    }


}
