/**
 *
 */
package com.hcn.autocan.XBS.VWMQB;

import static android.carsource.McuConstant.K_ASSISTANT;
import static android.carsource.McuConstant.K_BACK;
import static android.carsource.McuConstant.K_BAND;
import static android.carsource.McuConstant.K_BT;
import static android.carsource.McuConstant.K_EQ;
import static android.carsource.McuConstant.K_HANGDOWN;
import static android.carsource.McuConstant.K_HOME;
import static android.carsource.McuConstant.K_MUSIC;
import static android.carsource.McuConstant.K_MUTE;
import static android.carsource.McuConstant.K_NAVI;
import static android.carsource.McuConstant.K_NEXT;
import static android.carsource.McuConstant.K_POWER;
import static android.carsource.McuConstant.K_PREV;
import static android.carsource.McuConstant.K_SCROLL_L;
import static android.carsource.McuConstant.K_SCROLL_R;
import static android.carsource.McuConstant.K_SETUP;
import static android.carsource.McuConstant.K_SOURCE;
import static android.carsource.McuConstant.K_STEP_BACKWARD;
import static android.carsource.McuConstant.K_STEP_FORWARD;
import static android.carsource.McuConstant.K_VOLUME_DEC;
import static android.carsource.McuConstant.K_VOLUME_INC;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.content.Intent;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.RadarView;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.VWGolfMQB.VW_GOLF_TYPES;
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
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.raise.VW_MQB.CanDrivingModeWin;
import com.hcn.autocan.raise.VW_MQB.Data_Raise_VW_MQB;
import com.hcn.autocan.raise.VW_MQB.DrivingModeInfo;
import com.hcn.autocan.raise.VW_MQB.ElectricManagementBaseDecoder;
import com.hcn.autocan.raise.VW_MQB.ElectricManagementFragment;
import com.hcn.autocan.raise.VW_MQB.ElectricManagementInfo;
import com.hcn.autocan.raise.VW_MQB.RaiseVW_MQB_PowerFragment;
import com.hcn.autocan.raise.VW_MQB.VWGolfInfoFragmentRaise;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.HCNConstants.SettingsConstant;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;


public class Decoder_XBS_VW_MQB extends ElectricManagementBaseDecoder implements DrivingModeInfo.callBack {


    String TAG = MyContants.TAG + "Raise_VW_MQB->";
    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_back_heat,
            R.id.air_set_ac_max,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_auto,
            R.id.air_set_steer,
            R.id.air_set_auto,
            R.id.air_set_ac_max,
            R.id.air_set_max_front,
            R.id.air_set_fornt_heat,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_steer_heat_rank,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_rear,
            R.id.air_set_auto_level,
            R.id.air_set_rear_lock,
            R.id.air_set_steer_heat,
    };
    int[] INVISIBLE_ID_REAR = {
            R.id.air_set_air_off_on_rear,
            R.id.air_set_back_heat_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_wind_up_down_rear,
            R.id.air_set_wind_pall_down_rear,
            // R.id.air_set_wind_down_rear,
            R.id.air_set_wind_up_rear,
            // R.id.air_set_wind_palle_rear,
            R.id.air_set_cycle_btn_rear,
            R.id.air_set_left_heat_rear,
            R.id.air_set_right_heat_rear,
            R.id.air_set_ac_rear,
            //R.id.air_set_auto_rear,
            R.id.air_set_dual_rear
    };
    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    private Data_Raise_VW_MQB mCanbusData;
    private IAir air_obj;
    private IAir air_obj_rear;
    private RadarOnClick mRadarOnClick = null;
    private OnClickInterface mEQClick = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    CanDrivingModeWin mCanDrivingModeSelect = null;
    private UIEQDataInfo eqDataInfo = null;

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
    }


    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity
                    .switchFragment(HW_SettingFragmet.class
                            .getName());
        }
        if (imageID == R.drawable.can_tpms) {
            canActivity
                    .switchFragment(TpmsFragment.class
                            .getName());
        }
        if (imageID == R.drawable.can_air) {
            canActivity
                    .switchFragment(Fragment_AirSetMondeo.class
                            .getName());
        }
        if (imageID == R.drawable.can_info) {
            canActivity
                    .switchFragment(VWGolfInfoFragmentRaise.class
                            .getName());
        }
        if (imageID == R.drawable.can_eq) {
            canActivity
                    .switchFragment(UIEQFragment.class
                            .getName());
        }
        if (imageID == R.drawable.can_power_n) {
            canActivity
                    .switchFragment(RaiseVW_MQB_PowerFragment.class
                            .getName());
            byte[] data = new byte[4];
            data[0] = (byte) 0x90;
            data[1] = 0x02;
            data[2] = 0x52;
            data[3] = 0x52;
            sendCmdToCan(data, data.length);
        }
        if (imageID == R.drawable.can_control_n) {
            canActivity
                    .switchFragment(ElectricManagementFragment.class
                            .getName());
        }
    }

    public Context mContext = null;

    /**
     * @param
     */
    public Decoder_XBS_VW_MQB(Context ctx) {
        super(ctx);
        mContext = ctx;
        // TODO Auto-generated constructor stub
        mCanbusData = (Data_Raise_VW_MQB) getCanbusData();

        eqDataInfo = new UIEQDataInfo();
        eqDataInfo.m_bHaveSurroundSound = false;
        eqDataInfo.m_bHaveReset = false;
        eqDataInfo.m_bMaxCurrVol = 30;
        eqDataInfo.m_bMaxTre = 18;
        eqDataInfo.m_bMaxMid = 18;
        eqDataInfo.m_bMaxBass = 18;
        eqDataInfo.m_bMaxBalance = 19;//前后，左右
        eqDataInfo.m_bMedCurrVol = 15;

        mEQClick = new EQclickListener();
        eqDataInfo.setOnClickInterface(mEQClick);
        air_obj = new AIR();
        air_obj_rear = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);


        RadarView.setIsRardar_16(true);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.setMisRardar_16(true);
        mRadarVedioView.SetRadarDisplay(0, true);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        mRadarView = new CanRadarWindow(R.layout.radar_layout);


        mDoorView = new CanDoorWindow(R.layout.door_layout);
        /** 待mode 售后验证后打开
         if (mDrivingModeInfo == null) {
         mDrivingModeInfo = new DrivingModeInfo();
         mDrivingModeInfo.SetCallBack(this);
         }
         mCanDrivingModeSelect = new CanDrivingModeWin(
         R.layout.drive_mode_layout_raise, this, mServiceContext);
         */
        front_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        front_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        bk_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());

        initSetting();
        InitSetResetSetting();

        mRadarOnClick = new ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);

        mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {

            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl = null;
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.GONE);
                        imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.GONE);
                        //倒车界面下的按键
                        Button btn_temp;
                        //前后左右，雷达微视图开关
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button1);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.peugoet_quanjing_standard);
                        btn_temp.setTextSize(16);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button2);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_panorama_setting_side_view);
                        btn_temp.setTextSize(16);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button3);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_look_up);
                        btn_temp.setTextSize(16);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button4);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.wide_angle_view);
                        btn_temp.setTextSize(16);

                        mHandler.sendEmptyMessage(UPDATE_RADAR_UI);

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

        byte[] data = {00, 00, 00, 00};

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_TIGUAN_L_360) {
            mHandler.sendEmptyMessage(CHECK_BACKCAR_STATUS);
            // mHandler.sendEmptyMessageDelayed(SHOW_LOG,500);
        }
    }

    @Override
    public ElectricManagementFragment.ElectricManagementCallBack getElectricManagementCallBack() {
        return null;
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        sendStringCmd("810101");
//        sendStringCmd("90022700");
//        sendStringCmd("90023000");
//        sendStringCmd("90024000");
//        sendStringCmd("90024100");
//        sendStringCmd("90026500");
//        sendStringCmd("90026600");
//        sendStringCmd("90026800");
//        sendStringCmd("90024040");
//        sendStringCmd("90024050");
//        sendStringCmd("90024063");
//        sendStringCmd("90025000");
//        sendStringCmd("90025080");
//        sendStringCmd("A503000700");
//        sendStringCmd("A503010700");
//        sendStringCmd("A503020700");
//        sendStringCmd("A503030700");
//
//        sendStringCmd("90026310");
//        sendStringCmd("90026311");
//        sendStringCmd("90026320");
//        sendStringCmd("90026321");
//        sendStringCmd("90026322");
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new Data_Raise_VW_MQB();
            return mCanbusData;
        }
        return mCanbusData;
    }

    private byte[] airArr = null;
    private byte[] airArr_rear = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x01:
                ReadBackLight(pData, size);
                break;
            case 0x02:
                ReadKeyInfo(pData, size);
                break;
            case 0x03:
                ReadAirInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x04:
            case 0x05:
                ReadRearFrontRadarInfo(pData, size);
                break;
            case 0x06:
                ReadDoorInfo(pData, size);
                break;
            case 0x07:
                ReadBackCarAssist(pData, size);
                break;
            case 0x09:
                ReadOutDoorTemp(pData, size);
                break;
            case 0x0A:
                readAngleInfo(pData, size);
                break;
            case 0x0B:
                ReadSetInfo(pData, size);
                break;
            case 0x0C:// //
                ReadCarDrivingInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
                NotifyUI(mCanbusData, 0x0c);
                break;
            case 0x0D: // //
                mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
                ReadTipInfo(pData, size);
                NotifyUI(mCanbusData, 0x0d);
                break;
            case 0x0F:
                ReadConunmInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
                NotifyUI(mCanbusData, 0x0f);
                break;
            case 0x10:
                ReadCarServiceInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
                NotifyUI(mCanbusData, VW_GOLF_TYPES.RefreshType_CarNumOther);
                break;
            case 0x11:
            case 0x12:
                ReadLeftAndRightRadarInfo(pData, size);
                break;
            case 0x13:
                dealTheKey(pData);
                break;
            case 0x15:
                ReadAirInfo_Rear(pData, size);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x16:
                ReadTpmsInfo(pData, size);
                break;
            case 0x17:
                readDriveMode(pData);
                break;
            case 0x7F:
                ReadVersionInfo(pData, size);
                break;

        }
        return false;
    }

    private void readDriveMode(byte[] pData) {
        item_driver_mode.setItemIndex(Util.getData(pData[2],0,7)-1);
        item_idv_front_light.setItemIndex(Util.getData(pData[3],4,5));
        item_idv_drive.setItemIndex(Util.getData(pData[3],2,3));
        item_idv_air.setItemIndex(Util.getData(pData[4],7));
        item_idv_turn.setItemIndex(Util.getData(pData[4],6));
        item_yy_four_dirve.setItemIndex(Util.getData(pData[6],5));
        item_yy_lamp_assist.setItemIndex(Util.getData(pData[6],4));
        item_yy_lamp_start.setItemIndex(Util.getData(pData[6],3));
        item_yy_park_assist.setItemIndex(Util.getData(pData[6],2));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    ArrayList<ICarInfoItem> myCarInfoList = null;

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    ICarInfoItem itemEngineSpeed = new CarInfoItem();
    ICarInfoItem itemCarSpeed = new CarInfoItem();
    ICarInfoItem itemCarOil = new CarInfoItem();
    ICarInfoItem itemMileage = new CarInfoItem();
    ICarInfoItem itemAverageOil = new CarInfoItem();
    ICarInfoItem itemEnduranceMileage = new CarInfoItem();

    private void readCarInfo(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }


        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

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
    public void NaviInfoChange(Intent intent) {
        if (mSendNaviInfo == null) {
            mSendNaviInfo = new byte[0x12];
        }
        int type = intent.getIntExtra("KEY_TYPE", 0);
        Log.i(TAG, "NaviInfoChange　type:" + type);
        mSendNaviInfo[0] = (byte) 0x8C;
        mSendNaviInfo[1] = (byte) 0x0A;

        int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
        if (BEGIN_INITIALIZATIONCOMPLETED == state) {    //导航模拟时能标致
            mSendNaviInfo[2] = (byte) 0x01;
            mNextdistance = 0;
        } else if (End_NAVI == state) {
            mSendNaviInfo[2] = (byte) 0x04;
            mNextdistance = 0;
        }
        if (mSendNaviInfo[2] == 0) {
            for (int i = 4; i < mSendNaviInfo.length; i++) {
                mSendNaviInfo[i] = 0;
            }
            //车身方向
            int cardirection = intent.getIntExtra(GuideInfoExtraKey.CAR_DIRECTION, 0);
            //路径剩余距离
            int remainDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0);
            if (mCurNextdistance < remainDistance) {
                mNextdistance = remainDistance;
            }
            mCurNextdistance = remainDistance;     //下一个点距离
            mSendNaviInfo[3] = (byte) getCarDirection(cardirection);
            mSendNaviInfo[4] = (byte) (remainDistance & 0xff);
            mSendNaviInfo[5] = (byte) (remainDistance >> 8);
            mSendNaviInfo[6] = (byte) (remainDistance >> 16);
            //预测到目的地的实际时间（总行驶时间）(秒)
            int totalSecond = intent.getIntExtra(GuideInfoExtraKey.ROUTE_ALL_TIME, 0);
            int totalMin = (totalSecond / 60);

            //到达目的地还要行驶的时间(秒)
            int remainSecond = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_TIME, 0);
            int remainMin = (remainSecond / 60);
            mSendNaviInfo[7] = (byte) (totalMin & 0xff);
            mSendNaviInfo[8] = (byte) (totalMin >> 8);
            mSendNaviInfo[9] = (byte) ((totalMin - remainMin) & 0xff);
            mSendNaviInfo[10] = (byte) ((totalMin - remainMin) >> 8);
            Log.i(TAG, "NaviInfoChange　nextdistance:" + remainDistance);
            sendCmdToCan(mSendNaviInfo, mSendNaviInfo.length);

            //转向图标编号
            int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
            //当前导航段剩余距离
            int nextPotDistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS,0);
            //道路名称
            String roadName = intent.getStringExtra(GuideInfoExtraKey.CUR_ROAD_NAME);
            int length_title = 0;
            try {
                if (roadName == null){
                    length_title = 0;
                }else {
                    length_title = roadName.getBytes("UTF-16LE").length;
                }

            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            byte[] title_arr = new byte[length_title + 7];
            for (int index = 0; index < title_arr.length; index++) {
                title_arr[index] = (byte) 0x00;
            }

            title_arr[0] = (byte) 0x8D;
            title_arr[1] = (byte) (length_title+5);
            title_arr[2] = (byte) getNaviDirection(naviIcon);
            title_arr[3] = (byte) (nextPotDistance&0xff);
            title_arr[4] = (byte) (nextPotDistance >> 8);
            title_arr[5] = (byte) 0x10;
            sendSrcCmdByCharSet(title_arr, roadName, 6, "UTF-16LE");
            title_arr = null;

        }

    }

    private int getNaviDirection(int direction){
        int ndirection = 0;
        if (direction == 1) {
            ndirection = 0;
        }
        else if (direction == 9) {//直行图标
            ndirection = 0;
        }
        else if (direction == 3) {//右转图标
            ndirection = 1;
        }
        else if (direction == 8) {//左转掉头图标
            ndirection = 4;
        }
        else if (direction == 2) {//左转图标
            ndirection = 3;
        }
        return ndirection;
    }


    private int getCarDirection(int cardirection) {
        if (cardirection >= 23 && cardirection <= 68) {
            return 5;
        } else if (cardirection >= 69 && cardirection <= 113) {
            return 1;
        } else if (cardirection >= 114 && cardirection <= 158) {
            return 7;
        } else if (cardirection >= 159 && cardirection <= 203) {
            return 2;
        } else if (cardirection >= 204 && cardirection <= 248) {
            return 8;
        } else if (cardirection >= 249 && cardirection <= 303) {
            return 3;
        } else if (cardirection >= 304 && cardirection <= 348) {
            return 6;
        } else {
            return 4;
        }
    }




    /**
     * @param pData
     */
    private void dealTheKey(byte[] pData) {
        // TODO Auto-generated method stub
        switch (pData[2]) {
            case 0x01:
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                break;
            case 0x02:
            case 0x03:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                break;
            case 0x11:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
        PerformSWCKey(mCurrentSWCKeyCode);
        handleSWCRelease(mCurrentSWCKeyCode);
    }

    /**
     * @param pData
     * @param size
     */
    int old_radar_mute = 0;
    int park_flag = 0;
    boolean flag_360;

    private void ReadBackCarAssist(byte[] pData, int size) {
        // TODO Auto-generated method stub
        //泊车雷达为1 则400ms请求后雷达数据。为0 停止请求。
        park_flag = Util.getData(pData[2], 1, 1);
        Log.i(TAG, "tiguan park flag " + park_flag);
        if (park_flag == 1) {
            mHandler.sendEmptyMessageDelayed(REQUEST_REAR_RADA, 400);
        } else {
            mHandler.removeMessages(REQUEST_REAR_RADA);
        }
        //mHandler.sendEmptyMessage(SHOW_LOG);


        mCanbusData.setRadar_mute(Util.getData(pData[2], 0, 0));
        if (old_radar_mute != mCanbusData.getRadar_mute()) {
            old_radar_mute = mCanbusData.getRadar_mute();
            return;
        }
        mCanbusData.setHaveRadar(Util.getData(pData[2], 1, 1));
        if (SystemInfo.getInstance().hasAVM()) {
            return;
        }
        if (mCanbusData.getHaveRadar() == 0) {
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.HideMsg();
            }
            if (mRadarView.getShow()) {
                mRadarView.HideMsg();
            }
        } else {
            if (!mRadarView.getShow()) {
                mRadarView.RefreshWithoutTimeout();
            }
            if (mbackCarStatus == START) {
                if (!mRadarVedioView.getShow()) {
                    mRadarVedioView.RefreshWithoutTimeout();
                }
            }
        }
    }

    @Override
    public void beforeBack() {
        super.beforeBack();
    }

    @Override
    public void afterBack() {
        super.afterBack();
        click_video_ctrl = false;
    }

    private void ReadCarDrivingInfo(byte[] pData, int size) {

        switch (pData[2]) {
            case 0x10: {
                if (mCanbusData.m_RangeUint != (byte) Util.getData(pData[3], 0, 0)
                        || mCanbusData.m_RangeXuHang != Util.MakeWord(pData[4],
                        pData[5])) {
                    mCanbusData.m_RangeUint = (byte) Util.getData(pData[3], 0, 0);
                    mCanbusData.m_RangeXuHang = Util.MakeWord(pData[4], pData[5]);
                    mCanbusData.m_RangeOilXuHang = Util.MakeWord(pData[4], pData[5]);
                }
            }
            break;
            case 0x20: {
                if (mCanbusData.m_DistanceStartUint != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_DistanceStart != CALDRIVINGDistance(
                        pData[4], pData[5], pData[6], pData[7])) {
                    mCanbusData.m_DistanceStartUint = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_DistanceStart = CALDRIVINGDistance(pData[4],
                            pData[5], pData[6], pData[7]);
                    if (AdjustNums(mCanbusData.m_DistanceStart) == 7) {
                        mCanbusData.m_DistanceStart /= 10;
                    } else if (AdjustNums(mCanbusData.m_DistanceStart) == 8) {
                        mCanbusData.m_DistanceStart /= 100;
                    } else if (AdjustNums(mCanbusData.m_DistanceStart) == 9) {
                        mCanbusData.m_DistanceStart /= 1000;
                    } else if (AdjustNums(mCanbusData.m_DistanceStart) == 10) {
                        mCanbusData.m_DistanceStart /= 10000;
                    }

                }

            }
            break;
            case 0x21: {
                if (mCanbusData.m_DistanceRefuelUnit != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_DistanceRefuel != CALDRIVINGDistance(
                        pData[4], pData[5], pData[6], pData[7])) {
                    mCanbusData.m_DistanceRefuelUnit = (byte) Util.getData(
                            pData[3], 0, 0);
                    mCanbusData.m_DistanceRefuel = CALDRIVINGDistance(pData[4],
                            pData[5], pData[6], pData[7]);
                    if (AdjustNums(mCanbusData.m_DistanceRefuel) == 7) {
                        mCanbusData.m_DistanceRefuel /= 10;
                    } else if (AdjustNums(mCanbusData.m_DistanceRefuel) == 8) {
                        mCanbusData.m_DistanceRefuel /= 100;
                    } else if (AdjustNums(mCanbusData.m_DistanceRefuel) == 9) {
                        mCanbusData.m_DistanceRefuel /= 1000;
                    } else if (AdjustNums(mCanbusData.m_DistanceRefuel) == 10) {
                        mCanbusData.m_DistanceRefuel /= 10000;
                    }
                }

            }
            break;
            case 0x22: {
                if (mCanbusData.m_DistanceLongTermUnit != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_DistanceLongTerm != CALDRIVINGDistance(
                        pData[4], pData[5], pData[6], pData[7])) {
                    mCanbusData.m_DistanceLongTermUnit = (byte) Util.getData(
                            pData[3], 0, 0);
                    mCanbusData.m_DistanceLongTerm = CALDRIVINGDistance(pData[4],
                            pData[5], pData[6], pData[7]);
                    if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 7) {
                        mCanbusData.m_DistanceLongTerm /= 10;
                    } else if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 8) {
                        mCanbusData.m_DistanceLongTerm /= 100;
                    } else if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 9) {
                        mCanbusData.m_DistanceLongTerm /= 1000;
                    } else if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 10) {
                        mCanbusData.m_DistanceLongTerm /= 10000;
                    }
                }
            }
            break;
            case 0x30: {
                if (mCanbusData.m_AvgConsumStartUnit != pData[3]
                        || mCanbusData.m_AvgConsumStart != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgConsumStartUnit = pData[3];
                    mCanbusData.m_AvgConsumStart = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);
                }
            }
            break;
            case 0x31: {
                if (mCanbusData.m_AvgConsumRefulUnit != pData[3]
                        || mCanbusData.m_AvgConsumReful != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgConsumRefulUnit = pData[3];
                    mCanbusData.m_AvgConsumReful = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);
                }
            }
            break;
            case 0x32: {
                if (mCanbusData.m_AvgConsumLongUnit != pData[3]
                        || mCanbusData.m_AvgConsumLong != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgConsumLongUnit = pData[3];
                    mCanbusData.m_AvgConsumLong = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);
                }
            }
            break;
            case 0x40: {
                if (mCanbusData.m_AvgSpeedStartUnit != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_AvgSpeedStart != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgSpeedStartUnit = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_AvgSpeedStart = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);
                }
            }
            break;
            case 0x41: {
                if (mCanbusData.m_AvgSpeedRefulUnit != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_AvgSpeedReful != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgSpeedRefulUnit = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_AvgSpeedReful = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);
                }
            }
            break;
            case 0x42: {
                if (mCanbusData.m_AvgSpeedLongUnit != (byte) Util.getData(pData[3],
                        0, 0)
                        || mCanbusData.m_AvgSpeedLong != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgSpeedLongUnit = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_AvgSpeedLong = CalDrivingSpeedAndConsum(pData[4],
                            pData[5]);
                }
            }
            break;
            case 0x50: {
                if (mCanbusData.m_TravelTimeStart != CalDrivingTimes(pData[3],
                        pData[4], pData[5])) {
                    mCanbusData.m_TravelTimeStart = CalDrivingTimes(pData[3],
                            pData[4], pData[5]);
                }
            }
            break;
            case 0x51: {
                if (mCanbusData.m_TravelTimeReful != CalDrivingTimes(pData[3],
                        pData[4], pData[5])) {
                    mCanbusData.m_TravelTimeReful = CalDrivingTimes(pData[3],
                            pData[4], pData[5]);
                }
            }
            break;
            case 0x52: {
                if (mCanbusData.m_TravelTimeLong != CalDrivingTimes(pData[3],
                        pData[4], pData[5])) {
                    mCanbusData.m_TravelTimeLong = CalDrivingTimes(pData[3],
                            pData[4], pData[5]);
                }
            }
            break;
            case 0x60: {
                if (mCanbusData.m_ConvConsumerUnit != (byte) Util.getData(pData[3],
                        0, 0)
                        || mCanbusData.m_ConvConsumer != CalConvConsumer(pData[4],
                        pData[5])) {
                    mCanbusData.m_ConvConsumerUnit = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_ConvConsumer = CalConvConsumer(pData[4], pData[5]);
                }
            }
            break;
            case 0x61: {
                if (mCanbusData.m_InstantConsumUnit != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_InstantConsum != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_InstantConsumUnit = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_InstantConsum = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);
                }
            }
            break;
            case 0x70:
                if (mCanbusData.m0x70Unit != Util.getData(pData[3], 0)
                        || mCanbusData.m0x70AvgEletric != Util.MakeWord(pData[4], pData[5])) {
                    mCanbusData.m0x70Unit = (byte) Util.getData(pData[3], 0);
                    if (Util.getData(pData[5], 7) == 0) {
                        mCanbusData.m0x70AvgEletric = Util.MakeWord(pData[4], pData[5]);
                    } else {
                        mCanbusData.m0x70AvgEletric = -(65536 - Util.MakeWord(pData[4], pData[5]));
                    }
                }
                break;
            case 0x71:
                if (mCanbusData.m0x71Unit != Util.getData(pData[3], 0)
                        || mCanbusData.m0x71AvgEletric != Util.MakeWord(pData[4], pData[5])) {
                    mCanbusData.m0x71Unit = (byte) Util.getData(pData[3], 0);
                    if (Util.getData(pData[5], 7) == 0) {
                        mCanbusData.m0x71AvgEletric = Util.MakeWord(pData[4], pData[5]);
                    } else {
                        mCanbusData.m0x71AvgEletric = -(65536 - Util.MakeWord(pData[4], pData[5]));
                    }
                }
                break;
            case 0x72:
                if (mCanbusData.m0x72Unit != Util.getData(pData[3], 0)
                        || mCanbusData.m0x72AvgEletric != Util.MakeWord(pData[4], pData[5])) {
                    mCanbusData.m0x72Unit = (byte) Util.getData(pData[3], 0);
                    if (Util.getData(pData[5], 7) == 0) {
                        mCanbusData.m0x72AvgEletric = Util.MakeWord(pData[4], pData[5]);
                    } else {
                        mCanbusData.m0x72AvgEletric = -(65536 - Util.MakeWord(pData[4], pData[5]));
                    }
                }
                break;
            case (byte) 0x80: {
                mCanbusData.mOilDisplay = pData[3] & 0xFF;
                mCanbusData.mOilStatus = pData[4] & 0xFF;
            }
            break;
            default:
                break;
        }
    }

    private void ReadCarServiceInfo(byte[] pData, int size) {
        switch (pData[2]) {
            case 0x00: {
                String isoString = null;
                try {
                    isoString = new String(pData, "ISO-8859-1");
                } catch (UnsupportedEncodingException e) {
                    // // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                mCanbusData.m_CarNoInfo = isoString;
            }
            break;
            case 0x10: {
                if (mCanbusData.m_VolInspecTionDaysUnit != (byte) Util.getData(
                        pData[3], 0, 3)
                        || mCanbusData.m_VolInspecTionDays != CalConvConsumer(
                        pData[4], pData[5])) {
                    mCanbusData.m_VolInspecTionDaysUnit = (byte) Util.getData(
                            pData[3], 0, 3);
                    mCanbusData.m_VolInspecTionDays = CalConvConsumer(pData[4],
                            pData[5]);
                }
            }
            break;
            case 0x11: {
                if (mCanbusData.m_VolInspecTionDisUnit != (byte) Util.getData(
                        pData[3], 0, 3)
                        || mCanbusData.m_VolDisUnit != (byte) Util.getData(
                        pData[3], 4, 7)
                        || mCanbusData.m_VolInspecDistance != CalConvService(
                        pData[4], pData[5])) {

                    mCanbusData.m_VolInspecTionDisUnit = (byte) Util.getData(
                            pData[3], 0, 3);
                    mCanbusData.m_VolDisUnit = (byte) Util.getData(pData[3], 4, 7);
                    Log.i(TAG, "unit check mile " + mCanbusData.m_VolDisUnit);
                    mCanbusData.m_VolInspecDistance = CalConvService(pData[4],
                            pData[5]);
                }
            }
            break;
            case 0x20: {
                if (mCanbusData.m_ChangeSerDayUnit != (byte) Util.getData(pData[3],
                        0, 3)
                        || mCanbusData.m_ChangeSerDay != CalConvConsumer(pData[4],
                        pData[5])) {
                    mCanbusData.m_ChangeSerDayUnit = (byte) Util.getData(pData[3],
                            0, 3);
                    mCanbusData.m_ChangeSerDay = CalConvConsumer(pData[4], pData[5]);
                }
            }
            break;
            case 0x21: {
                if (mCanbusData.m_ChangeSerDisUnit != (byte) Util.getData(pData[3],
                        0, 3)
                        || mCanbusData.m_ChangeDisUnit != (byte) Util.getData(
                        pData[3], 4, 7)
                        || mCanbusData.m_ChangeSerDis != CalConvService(pData[4],
                        pData[5])) {

                    mCanbusData.m_ChangeSerDisUnit = (byte) Util.getData(pData[3],
                            0, 3);
                    mCanbusData.m_ChangeDisUnit = (byte) Util.getData(pData[3], 4,
                            7);
                    Log.i(TAG, "unit check m_ChangeDisUnit " + mCanbusData.m_ChangeDisUnit);
                    mCanbusData.m_ChangeSerDis = CalConvService(pData[4], pData[5]);
                }
            }
            break;
            default:
                break;
        }

    }

    private void ReadTipInfo(byte[] pData, int size) {
        mCanbusData.m_TotalTips = pData[2];
        mCanbusData.m_Tip1 = Util.get1byteToShort(pData[3]);
        mCanbusData.m_Tip2 = Util.get1byteToShort(pData[4]);
        mCanbusData.m_Tip3 = Util.get1byteToShort(pData[5]);
        mCanbusData.m_Tip4 = Util.get1byteToShort(pData[6]);
        mCanbusData.m_Tip5 = Util.get1byteToShort(pData[7]);
        mCanbusData.m_Tip6 = Util.get1byteToShort(pData[8]);
    }

    private void ReadConunmInfo(byte[] pData, int size) {
        mCanbusData.m_TotalInfo = pData[2];
        mCanbusData.m_ConvInfo1 = Util.get1byteToShort(pData[3]);
        mCanbusData.m_ConvInfo2 = Util.get1byteToShort(pData[4]);
        mCanbusData.m_ConvInfo3 = Util.get1byteToShort(pData[5]);
    }

    private long CALDRIVINGDistance(byte x, byte y, byte z, byte m) {
        return Util.get4byteToInt(m, z, y, x);
    }

    private int CalDrivingSpeedAndConsum(byte x, byte y) {
        return ((Util.byteToInt(x) + (Util.byteToInt(y) * 256)));
    }

    private long CalDrivingTimes(byte x, byte y, byte z) {
        return Util.get3byteToInt(z, y, x);
    }

    private int CalConvConsumer(byte x, byte y) {
        return (Util.byteToInt(x) + (Util.byteToInt(y) * 256));
    }

    private int CalConvService(byte x, byte y) {
        return ((Util.byteToInt(x) + (Util.byteToInt(y) * 256)) * 100);
    }

    private byte AdjustNums(double bt) {
        byte len = 1;
        if (bt / 1000000000 >= 1) {
            len = 10;
        } else if (bt / 100000000 >= 1) {
            len = 9;
        } else if (bt / 10000000 >= 1) {
            len = 8;
        } else if (bt / 1000000 >= 1) {
            len = 7;
        } else if (bt / 100000 >= 1) {
            len = 6;
        } else if (bt / 10000 >= 1) {
            len = 5;
        } else if (bt / 1000 >= 1) {
            len = 4;
        } else if (bt / 100 >= 1) {
            len = 3;
        } else if (bt / 10 >= 1) {
            len = 2;
        } else if (bt / 1 >= 1) {
            len = 1;
        }
        return len;
    }

    //单位设置-距离
    ISettingItem item_Unit_Distance = null;
    //单位设置-速度
    ISettingItem item_Unit_Speed = null;
    //单位设置-温度
    ISettingItem item_Unit_Temperature = null;
    //单位设置-容积
    ISettingItem item_Unit_Volume = null;
    //单位设置-油耗
    ISettingItem item_Unit_Consurmption = null;
    //单位设置-轮胎压力
    ISettingItem item_Unit_Pressure = null;
    //单位设置-耗电量（纯电）
    ISettingItem item_Unit_Electric = null;

    ArrayList<ISettingItem> UnitList = null;
    IMenuItem Unitmenu = null;

    //混动设置项
    ISettingItem item_eletric_unit = null;
    ISettingItem item_reset_eletric = null;
    ISettingItem item_e_mode = null;
    ISettingItem item_hybrid = null;
    ISettingItem item_max_current = null;
    ISettingItem item_inner_temp = null;
    ISettingItem item_eletric_air = null;
    ISettingItem item_battery_lower_limit = null;
    ArrayList<ISettingItem> HybridList = null;
    IMenuItem HybridMenu = null;

    //仪表模式
    ISettingItem itemInstrumentMode = null;
    ISettingItem itemLeftInstruDisplay = null;
    ISettingItem itemRightInstruDisplay = null;
    ArrayList<ISettingItem> InstruList = null;
    IMenuItem InstruMenu = null;

    //ESC运动模式
    ISettingItem item_esc_ESCSystem = null; //#
    //自动启停
    ISettingItem itemAutoStartStop = null;

    ArrayList<ISettingItem> escList = null;
    IMenuItem escmenu = null;

    //当前消耗
    ISettingItem item_dispaly_CurConsumption = null;
    //平均消耗
    ISettingItem item_dispaly_AveConsumption = null;
    //舒适性用电器消耗
    ISettingItem item_dispaly_ConvenienceConsumer = null;
    //经济运行提示
    ISettingItem item_dispaly_EcoTips = null;
    //行驶时间
    ISettingItem item_dispaly_TravellingTime = null;
    //行驶里程
    ISettingItem item_dispaly_DistanceTravelled = null;
    //平均车速
    ISettingItem item_dispaly_AveSpeed = null;
    //数字式车速显示
    ISettingItem item_dispaly_DigitalSpeedDisplay = null;
    //车速报警
    ISettingItem item_dispaly_SpeedWarning = null;
    //机油温度
    ISettingItem item_dispaly_OilTemperature = null;
    //复位自启动起的行驶数据
    ISettingItem item_dispaly_resetSince = null;
    //雨刮器在维护位置
    ISettingItem item_wiper_in_fix = null;
    //复位保养周期
    ISettingItem item_reset_maintain_cycle = null;
    //复位累计的行驶数据
    ISettingItem item_dispaly_reseLong = null;
    ArrayList<ISettingItem> dispalyList = null;
    IMenuItem dispalymenu = null;
    //便捷开启
    ISettingItem item_open_ConvenienceOpen = null;
    //前部车窗
    ISettingItem item_front_win = null;
    //后部车窗
    ISettingItem item_rear_win = null;
    //滑动车窗
    ISettingItem item_slide_win = null;
    //室内监控系统
    ISettingItem item_indoor_monitoring_system = null;
    //声音反馈
    ISettingItem item_voice_feedback = null;

    //接近时车辆解锁
    ISettingItem item_near_car_unlock = null;
    //无钥匙闭锁、启动系统
    ISettingItem item_no_key_lock_start_system = null;

    //上锁时自动关闭
    ISettingItem item_auto_close_when_lock = null;

    //车门解锁
    ISettingItem item_open_DoorUnlock = null;
    //自动上锁
    ISettingItem item_open_AutoLock = null;
    //汽车钥匙已激活
    ISettingItem item_chiar_active = null;
    //座椅遥控钥匙记忆匹配
    ISettingItem item_open_SeatKeyMemoryMatching = null;
    //驾驶座椅
    ISettingItem item_open_DriverSeat = null;
    //感应式行李箱盖
    ISettingItem item_open_Inductive = null;
    ArrayList<ISettingItem> openList = null;
    IMenuItem openmenu = null;

    //同步调节
    ISettingItem item_mirrors_SyncAdjustment = null;
    //倒车时后视镜下转
    ISettingItem item_mirrors_LowerWhileReversing = null;
    //驻车时后视镜内折
    ISettingItem item_mirrors_FoldInWhenParked = null;
    //雨天自动刮水
    ISettingItem item_mirrors_AutoWipingInrain = null;
    //倒车时后窗玻璃刮水
    ISettingItem item_mirrors_RearWindowWiping = null;
    ArrayList<ISettingItem> mirrorsList = null;
    IMenuItem mirrorsmenu = null;

    //动态灯光辅助
    ISettingItem item_light_DynamicLightAssist = null;
    //动态大灯随动
    ISettingItem item_light_DynamicBendLight = null;
    //打开时间
    ISettingItem item_light_switchON = null;
    //雨天自动行车灯
    ISettingItem item_light_RainAutomaticHeadlightControl = null;
    //弯道转向灯
    ISettingItem item_light_LaneChangeFlash = null;
    //旅行模式
    ISettingItem item_light_TravelMode = null;
    //日间行车灯
    ISettingItem item_light_DayLight = null;
    //仪表开关照明
    ISettingItem item_light_IstrumentSwitch = null;
    //车门环境照明
    ISettingItem item_light_DoorBackground = null;
    //脚步空间照明
    ISettingItem item_light_Footwell = null;
    //回家照明
    ISettingItem item_light_comingHome = null;
    //离家照明
    ISettingItem item_light_Leaving = null;

    //回家照明-功能模式
    ISettingItem item_light_comingHomeMode = null;
    //离家照明-功能模式
    ISettingItem item_light_LeavingMode = null;

    // 环境照明开关
    ISettingItem item_light_env_switch = null;
    //车内照明手扶箱环境照明灯调节
    ISettingItem item_light_ArmrestBoxLamp = null;
    //环境照明车型选择
    ISettingItem item_light_cartype = null;
    //土耳其斯柯达SUPERB中低配
    ISettingItem item_background_lighting = null;
    //环境照明颜色
    ISettingItem item_light_AmbientLightingColor = null;
    //车内（车顶）氛围照明
    ISettingItem item_light_InteriorAtmosphereLighting = null;
    //右前室（前部）调照明
    ISettingItem item_light_FrontAdjustableLighting = null;
    //全部亮度调节
    ISettingItem item_light_AllBrightnessLevel = null;
    //大灯照明距离调节
    ISettingItem item_light_HeadlightIlluminationDistanceAdjustment = null;

    //车型9的颜色1
    ISettingItem itemColor1 = new SettingItem();
    //车型9的颜色2
    ISettingItem itemColor2 = new SettingItem();
    //车型9 颜色1颜色2同步
    ISettingItem itemColor1sync2 = new SettingItem();
    //车型9 氛围灯
    ISettingItem itemEnvironmentLamp = new SettingItem();

    //变道辅助系统调节
    ISettingItem item_light_LaneChangeAuxiliarySystemAdjustment = null;
    ArrayList<ISettingItem> lightList = null;
    IMenuItem lightmenu = null;

    //自适应巡航--行驶程序
    ISettingItem item_driver_Driving_program = null;
    //自适应巡航--上次选择的车距
    ISettingItem item_driver_Last_Distance_selected = null;
    //自适应巡航--车距
    ISettingItem item_driver_Distance = null;
    //前部辅助系统--激活
    ISettingItem item_driver_FrontAssist = null;
    //前部辅助系统--预警
    ISettingItem item_driver_Advance_Warning = null;
    //前部辅助系统--显示距离报警
    ISettingItem item_driver_DisPlayDistanceWarn = null;
    //adaptive lane Guidance 自适应车道导向
    ISettingItem item_driver_adaptiveLaneGuidance = null;
    //Show in MFD显示MFD
    ISettingItem item_driver_ShowInMFD = null;
    //疲劳驾驶识别系统--激活
    ISettingItem item_driver_AlertSystem = null;
    //陡坡缓降系统
    ISettingItem item_lamp_down = null;
    //疲劳驾驶识别系统--盲区监控
    ISettingItem item_driver_BlindAreaMonitoring = null;
    //预警提示
    ISettingItem item_golf_c_warn_tips = null;
    //预防式乘员保护系统
    ISettingItem item_prevent_passenger_protect_system = null;
    //变道辅助系统（盲区监控亮度）
    ISettingItem item_change_lane_system_blind_monitoring_area_brightness = null;
    //
    //预防式成员保护系统--激活
    ISettingItem item_driver_ProactiveOccupationprotection = null;
    //车道保持辅助系统--激活
    ISettingItem item_driver_LaneKeepingAssistSystem = null;
    ArrayList<ISettingItem> driverList = null;
    IMenuItem drivermenu = null;

    //轮胎压力监控显示
    ISettingItem item_tyre_pressure = null;
    //冬季轮胎车速报警
    ISettingItem item_tyre_Winter_speed_alarm = null;
    //车速报警值
    ISettingItem item_tyre_alarm_value = null;
    //直接式胎压检测
    ISettingItem item_tyre_pressure_check = null;
    ArrayList<ISettingItem> tyreList = null;
    IMenuItem tyremenu = null;

    //自动激活
    ISettingItem item_parking_ActivateAuto = null;
    //前部音量
    ISettingItem item_parking_FrontVol = null;
    //前部提示音调
    ISettingItem item_parking_FrontTone = null;
    //后部提示音量
    ISettingItem item_parking_RearVol = null;
    //后部提示音调
    ISettingItem item_parking_RearToneVol = null;
    //驶出车位辅助
    ISettingItem item_parking_park = null;
    //泊车方式
    ISettingItem item_parking_mode = null;
    //雷达声音
    ISettingItem item_parking_RadarVol = null;
    //泊车制动
    ISettingItem item_parking_ParkingBrake = null;
    //使出车位辅助
    ISettingItem item_drive_assist = null;
    //退出泊车辅助
    ISettingItem itemExitParkAssist = null;

    //P-MENU
    ISettingItem item_ParkingAidSystem = null;
    ISettingItem item_ParkingDirectionSystem = null;

    //倒车模式
//		ISettingItem item_backcar_choose=null;
    //OFF ROAD
    ISettingItem item_off_road_Key = null;
    //OFF ROAD
    ISettingItem item_off_road_Pic = null;

    ArrayList<ISettingItem> parkingList = null;
    IMenuItem parkingmenu = null;

    //所有设置
    ISettingItem item_all_setting_reset = null;
    //空调
    ISettingItem item_air_reset = null;
    //Automatic supplementary heater
    ISettingItem itemAutomaticSupplementaryHeater = null;
    //str_purified_air_automatic
    ISettingItem itemPurified = null;

    //新风
    ISettingItem itemFreshWind = null;
    //手部加热
    ISettingItem itemHandHeat = null;
    //脚部降温
    ISettingItem itemFootCool = null;
    //脚部加热
    ISettingItem itemFootHeat = null;
    //除霜
    ISettingItem itemDefrost = null;
    //冷却
    ISettingItem itemRapidCooling = null;

    //环境照明
    ISettingItem item_env_lamp = null;
    //驾驶员辅助系统
    ISettingItem item_driver_Assustance_reset = null;
    //驻车和调车
    ISettingItem item_parking_and_Manoeurvring_reset = null;
    //车灯
    ISettingItem item_Light_reset = null;
    //后视镜和刮水器
    ISettingItem item_MirrorsAndWipers_reset = null;
    //打开和关闭
    ISettingItem item_OpenAndClose_reset = null;
    //多功能显示
    ISettingItem item_MuitifunctionDisplay_reset = null;
    //座椅
    ISettingItem item_Seat_reset = null;

    ArrayList<ISettingItem> resetListMenu = null;
    IMenuItem resetmenuMeter = null;

    //个性化设置
    ArrayList<ISettingItem> individualList = null;
    IMenuItem individualMenu = null;

    //驾驶模式
    ISettingItem item_driver_mode = null;
    //转向
    ISettingItem item_idv_turn = null;
    //驱动装置
    ISettingItem item_idv_drive = null;
    //空调
    ISettingItem item_idv_air = null;
    //模式复位
    ISettingItem item_idv_reset = null;
    //前灯设置
    ISettingItem item_idv_front_light = null;

    //越野个性化
    ArrayList<ISettingItem> YYList = null;
    IMenuItem YYMenu = null;
    //转向
    ISettingItem item_yy_turn = null;
    //驱动装置
    ISettingItem item_yy_drive_set = null;
    //四轮驱动
    ISettingItem item_yy_four_dirve = null;
    //空调
    ISettingItem item_yy_air = null;
    //下坡辅助系统
    ISettingItem item_yy_lamp_assist = null;
    //坡道起步系统
    ISettingItem item_yy_lamp_start = null;
    //park_assist 驻车辅助系统
    ISettingItem item_yy_park_assist = null;
    //模式复位
    ISettingItem item_yy_mode_set = null;

    ISettingItem item_idv_language = null;

    IMenuItem airMenu = null;
    ArrayList<ISettingItem> airList = new ArrayList<ISettingItem>();

    //其他设置
    IMenuItem othersettingMenu = null;
    ArrayList<ISettingItem> othersettingList = null;

    ISettingItem item_beep = null;

    private void ReadSetInfo(byte[] data, int size) {
        if (data[2] == 0x00) {
            if (data[3] <= 0x0D) {
                item_idv_language.setItemIndex(data[3] & 0xFF);
            } else if (data[3] == 0x10) {
                item_idv_language.setItemIndex(0x0D + 1);
            } else if (data[3] == 0x11) {
                item_idv_language.setItemIndex(0x0D + 2);
            } else if (data[3] == 0x12) {
                item_idv_language.setItemIndex(0x0D + 3);
            } else if (data[3] == 0x14) {
                item_idv_language.setItemIndex(0x0D + 4);
            } else if (data[3] == 0x16) {
                item_idv_language.setItemIndex(0x0D + 5);
            } else if (data[3] == 0x17) {
                item_idv_language.setItemIndex(0x0D + 6);
            } else if (data[3] == 0x19) {
                item_idv_language.setItemIndex(0x0D + 7);
            } else if (data[3] == 0x1A) {
                item_idv_language.setItemIndex(0x0D + 8);
            } else if (data[3] == 0x1D) {
                item_idv_language.setItemIndex(0x0D + 9);
            } else if (data[3] == 0x1E) {
                item_idv_language.setItemIndex(0x0D + 10);
            } else if (data[3] == 0x1F) {
                item_idv_language.setItemIndex(0x0D + 11);
            } else if (data[3] == 0x20) {
                item_idv_language.setItemIndex(0x0D + 12);
            } else if (data[3] == 0x21) {
                item_idv_language.setItemIndex(0x0D + 13);
            } else if (data[3] >= 0x25 && data[3] <= 0x2B) {
                item_idv_language.setItemIndex(0x0D + 14 + (data[3] & 0xFF) - 0x25);
            }
        }

        if (data[2] == (byte) 0xA0) {
            item_driver_mode.setItemIndex(Util.getData(data[3], 0, 3));
            item_idv_turn.setItemIndex(Util.getData(data[4], 0, 3));
            item_idv_drive.setItemIndex(Util.getData(data[4], 4, 7));

            if (Util.getData(data[5], 0, 3) == 0) {
                item_idv_air.setItemIndex(0);
            } else if (Util.getData(data[5], 0, 3) == 2) {
                item_idv_air.setItemIndex(1);
            }
            item_idv_front_light.setItemIndex(Util.getData(data[5], 4, 7));
        }

        if (data[2] == (byte) 0xB1) {
            if (Util.getData(data[3], 0, 3) == 0) {
                item_yy_turn.setItemIndex(0);
            } else if (Util.getData(data[3], 0, 3) == 1) {
                item_yy_turn.setItemIndex(1);
            }

            if (Util.getData(data[3], 4, 7) == 0) {
                item_yy_drive_set.setItemIndex(0);
            } else if (Util.getData(data[3], 4, 7) == 1) {
                item_yy_drive_set.setItemIndex(1);
            }

            if (Util.getData(data[4], 4, 7) >= 0 && Util.getData(data[4], 4, 7) <= 1) {
                item_yy_four_dirve.setItemIndex(Util.getData(data[4], 4, 7));
            }

            if (Util.getData(data[4], 0, 3) == 0) {
                item_yy_air.setItemIndex(0);
            } else if (Util.getData(data[4], 0, 3) == 2) {
                item_yy_air.setItemIndex(1);
            }

            item_yy_lamp_assist.setItemIndex(Util.getData(data[5], 7, 7));
            item_yy_lamp_start.setItemIndex(Util.getData(data[5], 6, 6));
            item_yy_lamp_start.setItemIndex(Util.getData(data[5], 6, 6));
        }

        if (data[2] == (byte) 0x90) {
            item_Unit_Distance.setItemIndex(Util.getData(data[3], 0, 0));
            if (Util.getData(data[3], 0) == 1) {
                mCanbusData.eletricUnit = getStr(R.string.raise_vw_unit_mi);
            } else {
                mCanbusData.eletricUnit = "km";
            }
            mCanbusData.setRefreshType(CanBaseData.CanBattery);
            NotifyUI(mCanbusData, 0);

            item_Unit_Speed.setItemIndex(Util.getData(data[3], 1, 1));
            item_Unit_Temperature.setItemIndex(Util.getData(data[3], 2, 2));
            item_Unit_Volume.setItemIndex(Util.getData(data[3], 4, 7));
            item_Unit_Consurmption.setItemIndex(Util.getData(data[4], 0, 3));
            item_Unit_Pressure.setItemIndex(Util.getData(data[4], 4, 7));
            item_Unit_Electric.setItemIndex(Util.getData(data[5], 0, 1));
        }

        if (data[2] == (byte) 0xA0) {
            int index = Util.getData(data[6], 0, 2);
            item_e_mode.setItemIndex(index <= 3 ? index : 0);
        }

        if (data[2] == (byte) 0xC0) {
            item_max_current.setItemIndex(Util.getData(data[3], 0, 1));

            if (data[4] == 0x00) {
                item_inner_temp.setShowValue("LO");
            } else if (data[4] == 0xFF) {
                item_inner_temp.setShowValue("HI");
            } else if ((data[4] & 0xFF) >= (0x3C & 0xFF) && (data[4] & 0xFF) <= (0xC3 & 0xFF)) {
                item_inner_temp.setShowValue(String.format("%.1f", ((data[4] & 0xFF) * 0.1f + 10.0f)));
            }

            item_eletric_air.setItemIndex(Util.getData(data[5], 7));
            item_battery_lower_limit.setShowValue(data[6] + "%");
        }

        if (data[2] == (byte) 0xC1) {
            if (data[3] == 0x02) {
                itemInstrumentMode.setItemIndex(0);
            } else if (data[3] == 0x03) {
                itemInstrumentMode.setItemIndex(1);
            } else if (data[3] == 0x04) {
                itemInstrumentMode.setItemIndex(2);
            } else if (data[3] == 0x05) {
                itemInstrumentMode.setItemIndex(3);
            }
        }
        if (data[2] == (byte) 0xC1) {
            itemRightInstruDisplay.setItemIndex((data[5] & 0xFF));
            itemLeftInstruDisplay.setItemIndex((data[4] & 0xFF));
        }
        if (data[2] == (byte) 0x10) {
            if ((data[3] & 0xff) >= 1) {
                item_esc_ESCSystem.setItemIndex(1);
            } else {
                item_esc_ESCSystem.setItemIndex(0);
            }
        }

        if (data[2] == (byte) 0x80) {
            item_dispaly_CurConsumption.setItemIndex(Util.getData(data[3], 0, 0));
            item_dispaly_AveConsumption.setItemIndex(Util.getData(data[3], 1, 1));
            item_dispaly_ConvenienceConsumer.setItemIndex(Util.getData(data[3], 2, 2));
            item_dispaly_EcoTips.setItemIndex(Util.getData(data[3], 3, 3));
            item_dispaly_TravellingTime.setItemIndex(Util.getData(data[3], 4, 4));
            item_dispaly_DistanceTravelled.setItemIndex(Util.getData(data[3], 5, 5));
            item_dispaly_AveSpeed.setItemIndex(Util.getData(data[3], 6, 6));
            item_dispaly_DigitalSpeedDisplay.setItemIndex(Util.getData(data[3], 7, 7));
            item_dispaly_SpeedWarning.setItemIndex(Util.getData(data[4], 0, 0));
            item_dispaly_OilTemperature.setItemIndex(Util.getData(data[4], 1, 1));
        }
        if (data[2] == (byte) 0x70) {
            item_front_win.setItemIndex(Util.getData(data[4], 2, 2));
            item_voice_feedback.setItemIndex(Util.getData(data[4], 6, 6));
            item_open_DoorUnlock.setItemIndex(Util.getData(data[3], 4, 7));
            item_open_AutoLock.setItemIndex(Util.getData(data[4], 0, 0));
            item_rear_win.setItemIndex(Util.getData(data[4], 3, 3));
            item_slide_win.setItemIndex(Util.getData(data[4], 4, 4));
            item_open_Inductive.setItemIndex(Util.getData(data[4], 1, 1));
            item_indoor_monitoring_system.setItemIndex(Util.getData(data[4], 5, 5));
            if (Util.getData(data[3], 0, 3) <= 2) {
                item_open_ConvenienceOpen.setItemIndex(Util.getData(data[3], 0, 3));
            }
            if (item_near_car_unlock != null) {
                item_near_car_unlock.setItemIndex(Util.getData(data[4], 7));
            }
            if (item_no_key_lock_start_system != null) {
                item_no_key_lock_start_system.setItemIndex(Util.getData(data[5], 7));
            }
            if (item_auto_close_when_lock != null) {
                item_auto_close_when_lock.setItemIndex(Util.getData(data[5], 6));
            }
        }

        if (data[2] == (byte) 0x10) {
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_GOLF8) {
                itemAutoStartStop.setItemIndex(Util.getData(data[4], 7));
            }
        }
        if (data[2] == (byte) 0xB0) {
            item_chiar_active.setItemIndex(Util.getData(data[3], 0, 0));
            item_open_SeatKeyMemoryMatching.setItemIndex(Util.getData(data[3], 1, 1));
            item_open_DriverSeat.setItemIndex(Util.getData(data[3], 2));
        }
        if (data[2] == (byte) 0x60) {
            item_mirrors_SyncAdjustment.setItemIndex(Util.getData(data[3], 0, 0));
            item_mirrors_LowerWhileReversing.setItemIndex(Util.getData(data[3], 1, 1));
            item_mirrors_FoldInWhenParked.setItemIndex(Util.getData(data[4], 0, 0));
            item_mirrors_AutoWipingInrain.setItemIndex(Util.getData(data[3], 2, 2));
            item_mirrors_RearWindowWiping.setItemIndex(Util.getData(data[3], 3, 3));
        }
        if (data[2] == (byte) 0x51) {
            item_light_DynamicLightAssist.setItemIndex(Util.getData(data[6], 1, 1));
            item_light_DynamicBendLight.setItemIndex(Util.getData(data[6], 0, 0));
            item_light_TravelMode.setItemIndex(Util.getData(data[3], 0, 0));
        }
        if (data[2] == (byte) 0x50 & Util.getData(data[3], 0, 3) >= 0 & Util.getData(data[3], 0, 3) <= 2) {
            item_light_switchON.setItemIndex(Util.getData(data[3], 0, 3));
        }
        if (data[2] == (byte) 0x50) {
            item_light_RainAutomaticHeadlightControl.setItemIndex(Util.getData(data[3], 4, 4));
            item_light_LaneChangeFlash.setItemIndex(Util.getData(data[3], 5, 5));
            item_light_DayLight.setItemIndex(Util.getData(data[3], 6, 6));
            item_light_IstrumentSwitch.setItemIndex(Util.get1byteToShort(data[4]));

            item_light_comingHome.setItemIndex(Util.getData(data[5], 0, 5));
            item_light_comingHomeMode.setItemIndex(Util.getData(data[5], 7));

            item_light_Leaving.setItemIndex(Util.getData(data[6], 0, 5));
            item_light_LeavingMode.setItemIndex(Util.getData(data[6], 7));
        }

        if (data[2] == (byte) 0x51) {
            item_light_Footwell.setItemIndex(Util.get1byteToShort(data[5]));
        }
        if (data[2] == (byte) 0x51) {
            item_light_DoorBackground.setItemIndex(Util.get1byteToShort(data[4]));
        }
        if (data[2] == (byte) 0x52) {
            item_light_env_switch.setItemIndex(Util.getData(data[5], 6, 7));
            if (Util.getData(data[6], 3) == 0) {
                item_background_lighting.setItemIndex(0);
            } else {
                if (Util.getData(data[6], 4, 7) == 1) {
                    item_background_lighting.setItemIndex(1);
                } else if (Util.getData(data[6], 4, 7) == 4) {
                    item_background_lighting.setItemIndex(2);
                } else if (Util.getData(data[6], 4, 7) == 5) {
                    item_background_lighting.setItemIndex(3);
                }
            }
            item_light_InteriorAtmosphereLighting.setItemIndex(Util.get1byteToShort(data[3]));
            item_light_FrontAdjustableLighting.setItemIndex(Util.get1byteToShort(data[4]));
            item_light_AllBrightnessLevel.setItemIndex(Util.get1byteToShort(data[6]));
        }

        if (data[2] == (byte) 0x53) {
            item_light_ArmrestBoxLamp.setItemIndex(Util.get1byteToShort(data[3]));
        }
        if (data[2] == (byte) 0x51) {
            item_light_HeadlightIlluminationDistanceAdjustment.setItemIndex(Util.getData(data[3], 1, 3));
        }
        if (data[2] == (byte) 0x53) {
            itemColor1.setItemIndex(Util.get1byteToShort(data[5]) - 1);
        }
        if (data[2] == (byte) 0x53) {
            itemColor2.setItemIndex(Util.get1byteToShort(data[6]) - 1);
        }
        if (data[2] == (byte) 0x53) {
            itemColor1sync2.setItemIndex(Util.getData(data[4], 7));
        }
        if (data[2] == (byte) 0x53) {
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_22Caddy) {
                itemEnvironmentLamp.setItemIndex(Util.getData(data[4], 0, 3) == 1 ? 0 : 1);
            } else {
                if (Util.getData(data[4], 0, 3) == 1) {
                    itemEnvironmentLamp.setItemIndex(Util.getData(data[4], 0, 3) - 1);
                } else {
                    itemEnvironmentLamp.setItemIndex(Util.getData(data[4], 0, 3) - 2);
                }
            }
        }
        if (data[2] == (byte) 0x31) {
            item_driver_FrontAssist.setItemIndex(Util.getData(data[3], 1, 1));
            item_driver_Advance_Warning.setItemIndex(Util.getData(data[3], 2, 2));
            item_driver_DisPlayDistanceWarn.setItemIndex(Util.getData(data[3], 3, 3));
            item_lamp_down.setItemIndex(Util.getData(data[5], 0, 0));
            item_change_lane_system_blind_monitoring_area_brightness.setItemIndex(Util.getData(data[5], 4, 7));
            item_golf_c_warn_tips.setItemIndex(Util.getData(data[5], 2, 3));
            item_driver_BlindAreaMonitoring.setItemIndex(Util.getData(data[5], 1, 1));
            item_driver_Last_Distance_selected.setItemIndex(Util.getData(data[3], 0, 0));
            //Log.i(TAG, "warn index "+Util.getData(data[3], 3, 3));
        }
        if (data[2] == (byte) 0x30) {
            item_driver_adaptiveLaneGuidance.setItemIndex(Util.getData(data[3], 0, 0));
            item_driver_AlertSystem.setItemIndex(Util.getData(data[3], 1, 1));
            item_prevent_passenger_protect_system.setItemIndex(Util.getData(data[4], 1));
            item_driver_LaneKeepingAssistSystem.setItemIndex(Util.getData(data[4], 0));
        }

        if (data[2] == (byte) 0x31 && Util.getData(data[4], 0, 3) <= 3 && Util.getData(data[4], 0, 3) >= 0) {
            item_driver_Driving_program.setItemIndex(Util.getData(data[4], 0, 3));
        }
        if (data[2] == (byte) 0x31 && Util.getData(data[4], 4, 7) <= 4) {
            item_driver_Distance.setItemIndex(Util.getData(data[4], 4, 7));
        }

        if (data[2] == (byte) 0x20) {
            item_tyre_Winter_speed_alarm.setItemIndex(Util.get1byteToShort(data[3]));
            item_tyre_alarm_value.setItemIndex(Util.get1byteToShort(data[4]));
            Log.i(TAG, "index " + item_tyre_alarm_value.getItemIndex());
            item_tyre_pressure_check.setItemIndex(Util.get1byteToShort(data[5]));
        }
        if (data[2] == (byte) 0x40) {
            item_parking_ActivateAuto.setItemIndex(Util.getData(data[3], 0, 0));
            video_mode = Util.getData(data[6], 4, 6);
            Log.i(TAG, "tiguan video mode " + video_mode);
            item_parking_FrontVol.setItemIndex(Util.getData(data[4], 0, 3));
            item_parking_FrontTone.setItemIndex(Util.getData(data[4], 4, 7));
            item_parking_RearVol.setItemIndex(Util.getData(data[5], 0, 3));
            item_parking_RearToneVol.setItemIndex(Util.getData(data[5], 4, 7));
            item_parking_ParkingBrake.setItemIndex(Util.getData(data[3], 2, 2));
            item_drive_assist.setItemIndex(Util.getData(data[3], 3, 3));
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void initSetting() {
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_17PASSAT_B8
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_22Caddy
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_22TCROSS) {
            String[][] air_automatic_supple =
                    {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                            , {"8a022B00", "8a022B01"}};
            if (itemAutomaticSupplementaryHeater == null) {
                itemAutomaticSupplementaryHeater = new SettingItem();
            }
            itemAutomaticSupplementaryHeater.setItemTitle(getStr(R.string.str_automatic_supplementary));
            itemAutomaticSupplementaryHeater.setItemDialogStr(air_automatic_supple);
            airList = addToSettingItem(airList, itemAutomaticSupplementaryHeater);

            if (itemPurified == null) {
                itemPurified = new SettingItem();
            }

            String[][] air_purified =
                    {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                            , {"8a02AF00", "8a02AF01"}};
            itemPurified.setItemTitle(getStr(R.string.str_purified_air_automatic));
            itemPurified.setItemDialogStr(air_purified);
            airList = addToSettingItem(airList, itemPurified);

            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_22Caddy) {
                itemFreshWind = new SettingItem();
                itemFreshWind.setItemTitleRid(R.string.str_fresh_air);
                itemHandHeat = new SettingItem();
                itemHandHeat.setItemTitleRid(R.string.str_hand_heating);
                itemFootHeat = new SettingItem();
                itemFootHeat.setItemTitleRid(R.string.str_foot_heating);
                itemFootCool = new SettingItem();
                itemFootCool.setItemTitleRid(R.string.str_cool_down_feet);
                itemDefrost = new SettingItem();
                itemDefrost.setItemTitleRid(R.string.deicer);
                itemRapidCooling = new SettingItem();
                itemRapidCooling.setItemTitle(getStr(R.string.str_rapid_cooling));

                String[][] str1 = {
                        {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                        {"8a02D600", "8a02D680"}};
                itemFreshWind.setItemDialogStr(str1);
                String[][] str2 = {
                        {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                        {"8a02D600", "8a02D620"}};
                itemHandHeat.setItemDialogStr(str2);
                String[][] str3 = {
                        {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                        {"8a02D600", "8a02D610"}};
                itemFootCool.setItemDialogStr(str3);
                String[][] str4 = {
                        {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                        {"8a02D600", "8a02D608"}};
                itemFootHeat.setItemDialogStr(str4);
                String[][] str5 = {
                        {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                        {"8a02D600", "8a02D604"}};
                itemDefrost.setItemDialogStr(str5);
                String[][] str6 = {
                        {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                        {"8a02D600", "8a02D601"}};
                itemRapidCooling.setItemDialogStr(str6);

                airList = addToSettingItem(airList, itemFreshWind);
                airList = addToSettingItem(airList, itemHandHeat);
                airList = addToSettingItem(airList, itemFootCool);
                airList = addToSettingItem(airList, itemFootHeat);
                airList = addToSettingItem(airList, itemDefrost);
                airList = addToSettingItem(airList, itemRapidCooling);
            }

            airMenu = new MenuItem();
            airMenu.setMenuTitle(getStr(R.string.main_carAir));
            airMenu.setSettingItem(airList);
            allMenu = addToMenu(allMenu, airMenu);
        }

        if (individualList == null) {
            individualList = new ArrayList<ISettingItem>();
            individualMenu = new MenuItem();
            individualMenu.setMenuTitle(getStr(R.string.raise_vw_dividual_setting));
            individualMenu.setSettingItem(individualList);
        }
        individualList.clear();
        if (item_idv_language == null) {
            item_idv_language = new SettingItem();
            Object[][] nobject =
                    {{R.string.German, R.string.england, R.string.america, R.string.French, R.string.Italian, R.string.Spanish, R.string.Portuguese, R.string.Polish,
                            R.string.Czech, R.string.magyar, R.string.danish, R.string.swedish, R.string.finnish, R.string.Dutch, R.string.Russian, R.string.greek,
                            R.string.korean, R.string.mexican, R.string.Turkish, R.string.HDF1_CN, R.string.jp_Arab, R.string.Brazil, R.string.Norwegian, R.string.paraguay, R.string.srpski,
                            R.string.slovak, R.string.romanian, R.string.bosnia_and_herzegovina, R.string.Slovenia, R.string.bulgarian, R.string.Austra, R.string.eesti, R.string.Lithuania, R.string.ykpaihcbka,}
                            , {"8a020000", "8a020001", "8a020002", "8a020003", "8a020004", "8a020005", "8a020006", "8a020007", "8a020008", "8a020009", "8a02000A", "8a02000B", "8a02000C", "8a02000D", "8a020010", "8a020011",
                            "8a020012", "8a020014", "8a020016", "8a020017", "8a020019", "8a02001A", "8a02001D", "8a02001E", "8a02001F", "8a020020", "8a020021", "8a020025", "8a020026", "8a020027", "8a020028", "8a020029", "8a02002A", "8a02002B",}};
            item_idv_language.setItemDialogObject(nobject);
            item_idv_language.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_idv_language.setItemTitleRid(R.string.HDF1_Language);
        }

        individualList = addToSettingItem(individualList, item_idv_language);

        if (item_driver_mode == null) {
            item_driver_mode = new SettingItem();
            Object[][] nobject =
                    {{R.string.hw_bk_comfort,R.string.NormalMode, R.string.SportMode,
                            R.string.ECOMode, R.string.GolfDriveBtnChange, R.string.SnowMode,
                            R.string.CrossCountryMode, R.string.raise_vw_yy_individual}
                            , {"90020101", "90020102", "90020103",
                            "90020104", "90020105", "90020106", "90020107", "90020108"}};
            item_driver_mode.setItemDialogObject(nobject);
            item_driver_mode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_driver_mode.setItemTitleRid(R.string.GolfDriveMode);
        }

        individualList = addToSettingItem(individualList, item_driver_mode);

        if (item_idv_turn == null) {
            item_idv_turn = new SettingItem();
            Object[][] nobject =
                    {{R.string.NormalMode, R.string.SportMode}
                            , {"90020600", "90020601"}};
            item_idv_turn.setItemDialogObject(nobject);
            item_idv_turn.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_idv_turn.setItemTitleRid(R.string.raise_vw_div_trun);
        }

        individualList = addToSettingItem(individualList, item_idv_turn);

        if (item_idv_drive == null) {
            item_idv_drive = new SettingItem();
            Object[][] nobject =
                    {{R.string.NormalMode, R.string.SportMode, R.string.ECOMode}
                            , {"90020400", "90020401", "90020402"}};
            item_idv_drive.setItemDialogObject(nobject);
            item_idv_drive.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_idv_drive.setItemTitleRid(R.string.DrivingDevice);
        }

        individualList = addToSettingItem(individualList, item_idv_drive);

        if (item_idv_air == null) {
            item_idv_air = new SettingItem();
            Object[][] nobject =
                    {{R.string.NormalMode, R.string.ECOMode}
                            , {"90020800", "90020801"}};
            item_idv_air.setItemDialogObject(nobject);
            item_idv_air.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_idv_air.setItemTitleRid(R.string.AirCondition);
        }
        individualList = addToSettingItem(individualList, item_idv_air);
//
        if (item_idv_front_light == null) {
            item_idv_front_light = new SettingItem();
            Object[][] nobject =
                    {{R.string.NormalMode, R.string.SportMode, R.string.ECOMode}
                            , {"90020300", "90020301", "90020302"}};
            item_idv_front_light.setItemDialogObject(nobject);
            item_idv_front_light.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_idv_front_light.setItemTitleRid(R.string.raise_vw_div_front_light);
        }

        individualList = addToSettingItem(individualList, item_idv_front_light);
//
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_L) {

        } else {
            allMenu = addToMenu(allMenu, individualMenu);
        }

        if (YYList == null) {
            YYList = new ArrayList<ISettingItem>();
            YYMenu = new MenuItem();
            YYMenu.setMenuTitle(getStr(R.string.raise_vw_yy_individual));
            YYMenu.setSettingItem(YYList);
        }
        YYList.clear();

        if (item_yy_four_dirve == null) {
            item_yy_four_dirve = new SettingItem();
            Object[][] nobject =
                    {{R.string.NormalMode, R.string.CrossCountryMode}
                            , {"90020700", "90020701"}};
            item_yy_four_dirve.setItemDialogObject(nobject);
            item_yy_four_dirve.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_yy_four_dirve.setItemTitleRid(R.string.FourwheelDrive);
        }
        YYList = addToSettingItem(YYList, item_yy_four_dirve);


        if (item_yy_lamp_assist == null) {
            item_yy_lamp_assist = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"90020900", "90020901"}};
            item_yy_lamp_assist.setItemDialogObject(nobject);
            item_yy_lamp_assist.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_yy_lamp_assist.setItemTitleRid(R.string.raise_vw_lamp_assist);
        }
        YYList = addToSettingItem(YYList, item_yy_lamp_assist);

        if (item_yy_lamp_start == null) {
            item_yy_lamp_start = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"90020A00", "90020A01"}};
            item_yy_lamp_start.setItemDialogObject(nobject);
            item_yy_lamp_start.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_yy_lamp_start.setItemTitleRid(R.string.rasie_vw_lamp_start);
        }
        YYList = addToSettingItem(YYList, item_yy_lamp_start);

        if (item_yy_park_assist == null) {
            item_yy_park_assist = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"90020B00", "90020B01"}};
            item_yy_park_assist.setItemDialogObject(nobject);
            item_yy_park_assist.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_yy_park_assist.setItemTitleRid(R.string.raise_vw_park_assist);
        }
        YYList = addToSettingItem(YYList, item_yy_park_assist);
        allMenu = addToMenu(allMenu, YYMenu);


        //单位设置-距离里程
        if (item_Unit_Distance == null) {
            item_Unit_Distance = new SettingItem();
            Object[][] nObject =
                    {{R.string.km, R.string.raise_vw_unit_mi}
                            , {"8a029000", "8a029001"}};
            item_Unit_Distance.setItemDialogObject(nObject);
            item_Unit_Distance.setItemTitleRid(R.string.UnitDistance);
            item_Unit_Distance.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (UnitList == null) {
            UnitList = new ArrayList<ISettingItem>();
        }
        UnitList.clear();
        UnitList = addToSettingItem(UnitList, item_Unit_Distance);
//			//单位设置-速度
        if (item_Unit_Speed == null) {
            item_Unit_Speed = new SettingItem();
            Object[][] nObject =
                    {{R.string.mileHour, R.string.mph}
                            , {"8a029100", "8a029101"}};
            item_Unit_Speed.setItemDialogObject(nObject);
            item_Unit_Speed.setItemTitleRid(R.string.UnitSpeed);
            item_Unit_Speed.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        UnitList = addToSettingItem(UnitList, item_Unit_Speed);
//			//单位设置-温度
        if (item_Unit_Temperature == null) {
            item_Unit_Temperature = new SettingItem();
            Object[][] nObject =
                    {{R.string.Centigrade, R.string.Fahrenheit}
                            , {"8a029200", "8a029201"}};
            item_Unit_Temperature.setItemDialogObject(nObject);
            item_Unit_Temperature.setItemTitleRid(R.string.UnitTemp);
            item_Unit_Temperature.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        UnitList = addToSettingItem(UnitList, item_Unit_Temperature);
//			//单位设置-容积
        if (item_Unit_Volume == null) {
            item_Unit_Volume = new SettingItem();
            Object[][] nObject =
                    {{R.string.L, R.string.galUK, R.string.galUS}
                            , {"8a029300", "8a029301", "8a029302"}};
            item_Unit_Volume.setItemDialogObject(nObject);
            item_Unit_Volume.setItemTitleRid(R.string.UnitVolm);
            item_Unit_Volume.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        UnitList = addToSettingItem(UnitList, item_Unit_Volume);
//			//单位设置-油耗
        if (item_Unit_Consurmption == null) {
            item_Unit_Consurmption = new SettingItem();
            Object[][] nObject =
                    {{R.string.mpgUK, R.string.L100km, R.string.mpgUS, R.string.kmL}
                            , {"8a029400", "8a029401", "8a029402", "8a029403"}};
            item_Unit_Consurmption.setItemDialogObject(nObject);
            item_Unit_Consurmption.setItemTitleRid(R.string.UnitConsum);
            item_Unit_Consurmption.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        UnitList = addToSettingItem(UnitList, item_Unit_Consurmption);
//			//单位设置-轮胎压力
        if (item_Unit_Pressure == null) {
            item_Unit_Pressure = new SettingItem();
            Object[][] nObject =
                    {{R.string.bar, R.string.psi, R.string.kPa}
                            , {"8a029500", "8a029501", "8a029502"}};
            item_Unit_Pressure.setItemDialogObject(nObject);
            item_Unit_Pressure.setItemTitleRid(R.string.UnitPress);
            item_Unit_Pressure.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        UnitList = addToSettingItem(UnitList, item_Unit_Pressure);
        //单位设置-耗电量
        if (item_Unit_Electric == null) {
            item_Unit_Electric = new SettingItem();
            Object[][] nObject =
                    {{R.string.UnitEletric_0, R.string.UnitEletric_1, R.string.UnitEletric_2, R.string.UnitEletric_3}
                            , {"8a029600", "8a029601", "8a029602", "8a029603"}};
            item_Unit_Electric.setItemDialogObject(nObject);
            item_Unit_Electric.setItemTitleRid(R.string.hybrid_eletricity);
            item_Unit_Electric.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_Electric
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_HYBRID) {
            UnitList = addToSettingItem(UnitList, item_Unit_Electric);
        }
        if (Unitmenu == null) {
            Unitmenu = new MenuItem();
        }
        Unitmenu.setMenuTitle(getStr(R.string.Doblo_Unit));
        Unitmenu.setSettingItem(UnitList);
        allMenu = addToMenu(allMenu, Unitmenu);

        //混动相关
        if (HybridList == null) {
            HybridList = new ArrayList<ISettingItem>();
        }
        HybridList.clear();
        Object[][] eletric_reset =
                {{R.string.space}
                        , {"8a02CA01"}};

        item_reset_eletric = initItem(item_reset_eletric, R.string.reset_eletric, eletric_reset,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1, 0);
        HybridList = addToSettingItem(HybridList, item_reset_eletric);
        //
        if (item_e_mode == null) {
            item_e_mode = new SettingItem();
            Object[][] nObject =
                    {{R.string.e_mode, R.string.hybrid_power,
                            R.string.battery_keep, R.string.battery_charge}
                            , {"8a02F000", "8a02F001", "8a02F002", "8a02F003"}};
            item_e_mode.setItemDialogObject(nObject);
            item_e_mode.setItemTitleRid(R.string.e_mode);
            item_e_mode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        HybridList = addToSettingItem(HybridList, item_e_mode);

        if (item_hybrid == null) {
            item_hybrid = new SettingItem();
            item_hybrid.setItemTitleRid(R.string.hybrid_power);
            item_hybrid.setItemTitle(getStr(R.string.hybrid_power));
            item_hybrid.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
            item_hybrid.setShowValue("0");
        }
        HybridList = addToSettingItem(HybridList, item_hybrid);

        //
        if (item_max_current == null) {
            item_max_current = new SettingItem();
            Object[][] nObject =
                    {{R.string.ampere5, R.string.ampere10,
                            R.string.ampere13, R.string.raise_hd_max}
                            , {"8a02F100", "8a02F101", "8a02F102", "8a02F103"}};
            item_max_current.setItemDialogObject(nObject);
            item_max_current.setItemTitleRid(R.string.max_charging_current);
            item_max_current.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        HybridList = addToSettingItem(HybridList, item_max_current);
        //
        if (item_inner_temp == null) {
            item_inner_temp = new SettingItem();
            item_inner_temp.setItemTitleRid(R.string.inner_temp);
            item_inner_temp.setItemTitle(getStr(R.string.inner_temp));
            item_inner_temp.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
            item_inner_temp.setShowValue("LO");
        }

        HybridList = addToSettingItem(HybridList, item_inner_temp);
        //
        if (item_eletric_air == null) {
            item_eletric_air = new SettingItem();
            Object[][] nObject =
                    {{R.string.hw_gm_close, R.string.hw_gm_open}
                            , {"8a02F300", "8a02F301"}};
            item_eletric_air.setItemDialogObject(nObject);
            item_eletric_air.setItemTitleRid(R.string.eletric_air);
            item_eletric_air.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        HybridList = addToSettingItem(HybridList, item_eletric_air);
        //
        if (item_battery_lower_limit == null) {
            item_battery_lower_limit = new SettingItem();
            item_battery_lower_limit.setItemTitleRid(R.string.battery_lower_limit);
            item_battery_lower_limit.setItemTitle(getStr(R.string.battery_lower_limit));
            item_battery_lower_limit.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
            item_battery_lower_limit.setShowValue("10%");
        }

        HybridList = addToSettingItem(HybridList, item_battery_lower_limit);

        if (HybridMenu == null) {
            HybridMenu = new MenuItem();
        }
        HybridMenu.setMenuTitle(getStr(R.string.hybrid_set));
        HybridMenu.setSettingItem(HybridList);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_HYBRID) {
            allMenu = addToMenu(allMenu, HybridMenu);
        }
        //仪表相关
        if (InstruList == null) {
            InstruList = new ArrayList<ISettingItem>();
        }
        InstruList.clear();
        if (itemInstrumentMode == null) {
            itemInstrumentMode = new SettingItem();
            itemInstrumentMode.setItemTitle(getStr(R.string.instrument_mode));
            String[][] strInsMode = {
                    {getStr(R.string.classical), getStr(R.string.mp_page2) + "1", getStr(R.string.mp_page2) + "2", getStr(R.string.mp_page2) + "3"},
                    {"8a02E902", "8a02E903", "8a02E904", "8a02E905",}
            };
            itemInstrumentMode.setItemDialogStr(strInsMode);
        }

        if (itemLeftInstruDisplay == null) {
            itemLeftInstruDisplay = new SettingItem();
            itemLeftInstruDisplay.setItemTitle(getStr(R.string.left_instrument_display));
            String[][] strInsLeft = {
                    {getStr(R.string.instrument_select1), getStr(R.string.instrument_select2), getStr(R.string.instrument_select3),
                            getStr(R.string.instrument_select4), getStr(R.string.instrument_select5), getStr(R.string.instrument_select6),
                            getStr(R.string.mileage), getStr(R.string.drivingtime), getStr(R.string.hw_bk_navi),},
                    {"8a02EA00", "8a02EA01", "8a02EA02",
                            "8a02EA03", "8a02EA04", "8a02EA05",
                            "8a02EA06", "8a02EA07", "8a02EA08",}
            };
            itemLeftInstruDisplay.setItemDialogStr(strInsLeft);
        }

        if (itemRightInstruDisplay == null) {
            itemRightInstruDisplay = new SettingItem();
            itemRightInstruDisplay.setItemTitle(getStr(R.string.right_instrument_dispaly));
            String[][] strInsRight = {
                    {getStr(R.string.instrument_select1), getStr(R.string.instrument_select2), getStr(R.string.instrument_select3),
                            getStr(R.string.instrument_select4), getStr(R.string.instrument_select5), getStr(R.string.instrument_select6),
                            getStr(R.string.mileage), getStr(R.string.drivingtime), getStr(R.string.hw_bk_navi),},
                    {"8a02EB00", "8a02EB01", "8a02EB02",
                            "8a02EB03", "8a02EB04", "8a02EB05",
                            "8a02EB06", "8a02EB07", "8a02EB08",}
            };
            itemRightInstruDisplay.setItemDialogStr(strInsRight);
        }

        InstruList = addToSettingItem(InstruList, itemInstrumentMode);
        InstruList = addToSettingItem(InstruList, itemLeftInstruDisplay);
        InstruList = addToSettingItem(InstruList, itemRightInstruDisplay);
        if (InstruMenu == null) {
            InstruMenu = new MenuItem();
        }
        InstruMenu.setMenuTitle(getStr(R.string.digital_driver_room));
        InstruMenu.setSettingItem(InstruList);
        allMenu = addToMenu(allMenu, InstruMenu);

        //
        if (item_esc_ESCSystem == null) {
            item_esc_ESCSystem = new SettingItem();
            String[][] nObject =
                    {{getStr(R.string.asroff), getStr(R.string.Movement_pattern),}
                            , {"8a021000", "8a021002"}};
            String[][] nObjectMi =
                    {{getStr(R.string.asroff), getStr(R.string.Activation),}
                            , {"8a021000", "8a021001",}};
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_GOLF8
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_22TCROSS
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
                item_esc_ESCSystem.setItemDialogStr(nObjectMi);
            } else {
                item_esc_ESCSystem.setItemDialogStr(nObject);
            }
            item_esc_ESCSystem.setItemTitleRid(R.string.ESCSystem);
            item_esc_ESCSystem.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (escList == null) {
            escList = new ArrayList<ISettingItem>();
        }
        escList.clear();
        escList = addToSettingItem(escList, item_esc_ESCSystem);

        //自动启停
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_GOLF8
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_17PASSAT_B8
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_22Caddy) {
            if (itemAutoStartStop == null) {
                itemAutoStartStop = new SettingItem();
                Object[][] nObject =
                        {{R.string.OFF, R.string.ON,},
                                {"8a021100", "8a021101"}};
                itemAutoStartStop.setItemDialogObject(nObject);
                itemAutoStartStop.setItemTitleRid(R.string.jp_auto_start_stop);
                itemAutoStartStop.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            }

            escList = addToSettingItem(escList, itemAutoStartStop);
        }
        if (escmenu == null) {
            escmenu = new MenuItem();
        }
        escmenu.setMenuTitle(getStr(R.string.ESCSystem));
        escmenu.setSettingItem(escList);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_L
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_H) {

        } else {
            allMenu = addToMenu(allMenu, escmenu);
        }

//			//当前消耗
        if (item_dispaly_CurConsumption == null) {
            item_dispaly_CurConsumption = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028000", "8a028001"}};
            item_dispaly_CurConsumption.setItemDialogObject(nobject);
            item_dispaly_CurConsumption.setItemTitleRid(R.string.CurConsum);
            item_dispaly_CurConsumption.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (dispalyList == null) {
            dispalyList = new ArrayList<ISettingItem>();
        }
        dispalyList.clear();
        dispalyList = addToSettingItem(dispalyList, item_dispaly_CurConsumption);
        //平均消耗
        if (item_dispaly_AveConsumption == null) {
            item_dispaly_AveConsumption = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028100", "8a028101"}};
            item_dispaly_AveConsumption.setItemDialogObject(nobject);
            item_dispaly_AveConsumption.setItemTitleRid(R.string.AverConsum);
            item_dispaly_AveConsumption.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        dispalyList = addToSettingItem(dispalyList, item_dispaly_AveConsumption);
//			//舒适性用电器消耗
        if (item_dispaly_ConvenienceConsumer == null) {
            item_dispaly_ConvenienceConsumer = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028200", "8a028201"}};
            item_dispaly_ConvenienceConsumer.setItemDialogObject(nobject);
            item_dispaly_ConvenienceConsumer.setItemTitleRid(R.string.CovenienceConsum);
            item_dispaly_ConvenienceConsumer.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        dispalyList = addToSettingItem(dispalyList, item_dispaly_ConvenienceConsumer);
        //经济运行提示
        if (item_dispaly_EcoTips == null) {
            item_dispaly_EcoTips = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028300", "8a028301"}};
            item_dispaly_EcoTips.setItemDialogObject(nobject);
            item_dispaly_EcoTips.setItemTitleRid(R.string.EcoTips);
            item_dispaly_EcoTips.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        dispalyList = addToSettingItem(dispalyList, item_dispaly_EcoTips);
//			//行驶时间
        if (item_dispaly_TravellingTime == null) {
            item_dispaly_TravellingTime = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028400", "8a028401"}};
            item_dispaly_TravellingTime.setItemDialogObject(nobject);
            item_dispaly_TravellingTime.setItemTitleRid(R.string.TravelTime);
            item_dispaly_TravellingTime.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        dispalyList = addToSettingItem(dispalyList, item_dispaly_TravellingTime);
        //行驶里程
        if (item_dispaly_DistanceTravelled == null) {
            item_dispaly_DistanceTravelled = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028500", "8a028501"}};
            item_dispaly_DistanceTravelled.setItemDialogObject(nobject);
            item_dispaly_DistanceTravelled.setItemTitleRid(R.string.Distance);
            item_dispaly_DistanceTravelled.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        dispalyList = addToSettingItem(dispalyList, item_dispaly_DistanceTravelled);
//			//平均车速
        if (item_dispaly_AveSpeed == null) {
            item_dispaly_AveSpeed = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028600", "8a028601"}};
            item_dispaly_AveSpeed.setItemDialogObject(nobject);
            item_dispaly_AveSpeed.setItemTitleRid(R.string.AverSpeed);
            item_dispaly_AveSpeed.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        dispalyList = addToSettingItem(dispalyList, item_dispaly_AveSpeed);
//			//数字式车速显示
        if (item_dispaly_DigitalSpeedDisplay == null) {
            item_dispaly_DigitalSpeedDisplay = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028700", "8a028701"}};
            item_dispaly_DigitalSpeedDisplay.setItemDialogObject(nobject);
            item_dispaly_DigitalSpeedDisplay.setItemTitleRid(R.string.DigSpeedDisPlay);
            item_dispaly_DigitalSpeedDisplay.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        dispalyList = addToSettingItem(dispalyList, item_dispaly_DigitalSpeedDisplay);
        //车速报警
        if (item_dispaly_SpeedWarning == null) {
            item_dispaly_SpeedWarning = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028800", "8a028801"}};
            item_dispaly_SpeedWarning.setItemDialogObject(nobject);
            item_dispaly_SpeedWarning.setItemTitleRid(R.string.SpeedWarningDisplay);
            item_dispaly_SpeedWarning.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        dispalyList = addToSettingItem(dispalyList, item_dispaly_SpeedWarning);
//			//机油温度

        if (item_dispaly_OilTemperature == null) {
            item_dispaly_OilTemperature = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028900", "8a028901"}};
            item_dispaly_OilTemperature.setItemDialogObject(nobject);
            item_dispaly_OilTemperature.setItemTitleRid(R.string.OilTempeture);
            item_dispaly_OilTemperature.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        dispalyList = addToSettingItem(dispalyList, item_dispaly_OilTemperature);
//
//			//复位自启动起的行驶数据
        if (item_dispaly_resetSince == null) {
            item_dispaly_resetSince = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028A00", "8a028A01"}};
            item_dispaly_resetSince.setItemDialogObject(nobject);
            item_dispaly_resetSince.setItemTitleRid(R.string.ResetSincetartdrivingData);
            item_dispaly_resetSince.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        dispalyList = addToSettingItem(dispalyList, item_dispaly_resetSince);
//			//复位累计的行驶数据
        if (item_dispaly_reseLong == null) {
            item_dispaly_reseLong = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028B00", "8a028B01"}};
            item_dispaly_reseLong.setItemDialogObject(nobject);
            item_dispaly_reseLong.setItemTitleRid(R.string.ResetSinceLongtermdrivingdata);
            item_dispaly_reseLong.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        dispalyList = addToSettingItem(dispalyList, item_dispaly_reseLong);

        if (item_wiper_in_fix == null) {
            item_wiper_in_fix = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a028C00", "8a028C01"}};
            item_wiper_in_fix.setItemDialogObject(nobject);
            item_wiper_in_fix.setItemTitleRid(R.string.raise_vw_wiper_in_fix);
            item_wiper_in_fix.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        dispalyList = addToSettingItem(dispalyList, item_wiper_in_fix);

        if (item_reset_maintain_cycle == null) {
            item_reset_maintain_cycle = new SettingItem();
            Object[][] nobject =
                    {{R.string.space}
                            , {"8a028D01"}};
            item_reset_maintain_cycle.setItemDialogObject(nobject);
            item_reset_maintain_cycle.setItemTitleRid(R.string.raise_vw_reset_maintain_period);
            item_reset_maintain_cycle.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
        }
        dispalyList = addToSettingItem(dispalyList, item_reset_maintain_cycle);

        if (dispalymenu == null) {
            dispalymenu = new MenuItem();
        }
        dispalymenu.setMenuTitle(getStr(R.string.MultifunctionalDisplay));
        dispalymenu.setSettingItem(dispalyList);
        allMenu = addToMenu(allMenu, dispalymenu);

        if (openList == null) {
            openList = new ArrayList<ISettingItem>();
        }
        openList.clear();
        if (item_front_win == null) {
            item_front_win = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a026600", "8a026601"}};
            item_front_win.setItemDialogObject(nobject);
            item_front_win.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_front_win.setItemTitleRid(R.string.raise_vw_front_win);
        }

        openList = addToSettingItem(openList, item_front_win);

        if (item_rear_win == null) {
            item_rear_win = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a026700", "8a026701"}};
            item_rear_win.setItemDialogObject(nobject);
            item_rear_win.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_rear_win.setItemTitleRid(R.string.raise_vw_rear_win);
        }

        openList = addToSettingItem(openList, item_rear_win);

        if (item_slide_win == null) {
            item_slide_win = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a026800", "8a026801"}};
            item_slide_win.setItemDialogObject(nobject);
            item_slide_win.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_slide_win.setItemTitleRid(R.string.raise_vw_slide_win);
        }
        openList = addToSettingItem(openList, item_slide_win);

        if (item_indoor_monitoring_system == null) {
            item_indoor_monitoring_system = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a027300", "8a027301"}};
            item_indoor_monitoring_system.setItemDialogObject(nobject);
            item_indoor_monitoring_system.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_indoor_monitoring_system.setItemTitleRid(R.string.indoor_monitoring_system);
        }
        openList = addToSettingItem(openList, item_indoor_monitoring_system);

        if (item_voice_feedback == null) {
            item_voice_feedback = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open}
                            , {"8a027500", "8a027501"}};
            item_voice_feedback.setItemDialogObject(nobject);
            item_voice_feedback.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_voice_feedback.setItemTitleRid(R.string.voice_feedback);
        }

        openList = addToSettingItem(openList, item_voice_feedback);

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_22Caddy) {
            if (item_near_car_unlock == null) {
                item_near_car_unlock = new SettingItem();
                Object[][] nearCarUnlock =
                        {{R.string.close, R.string.open}
                                , {"8a027600", "8a027601"}};
                item_near_car_unlock.setItemDialogObject(nearCarUnlock);
                item_near_car_unlock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
                item_near_car_unlock.setItemTitleRid(R.string.raise_near_car_unlock);
            }
            openList = addToSettingItem(openList, item_near_car_unlock);

            if (item_no_key_lock_start_system == null) {
                item_no_key_lock_start_system = new SettingItem();
                Object[][] noKeyLock =
                        {{R.string.close, R.string.open}
                                , {"8a027700", "8a027701"}};
                item_no_key_lock_start_system.setItemDialogObject(noKeyLock);
                item_no_key_lock_start_system.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
                item_no_key_lock_start_system.setItemTitleRid(R.string.raise_no_key_lock_start_system);
            }
            openList = addToSettingItem(openList, item_no_key_lock_start_system);
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_22TCROSS) {
            if (item_auto_close_when_lock == null) {
                item_auto_close_when_lock = new SettingItem();
                Object[][] noKeyLock =
                        {{R.string.close, R.string.open}
                                , {"8a027900", "8a027901"}};
                item_auto_close_when_lock.setItemDialogObject(noKeyLock);
                item_auto_close_when_lock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
                item_auto_close_when_lock.setItemTitleRid(R.string.str_automatic_locking);
            }
            openList = addToSettingItem(openList, item_auto_close_when_lock);
        }

        if (item_open_ConvenienceOpen == null) {
            item_open_ConvenienceOpen = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.DriverSideWindow, R.string.AllWindows}
                            , {"8a027000", "8a027001", "8a027002"}};
            item_open_ConvenienceOpen.setItemDialogObject(nobject);
            item_open_ConvenienceOpen.setItemTitleRid(R.string.ConvOpen);
            item_open_ConvenienceOpen.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        openList = addToSettingItem(openList, item_open_ConvenienceOpen);

//			//车门解锁;
        if (item_open_DoorUnlock == null) {
            item_open_DoorUnlock = new SettingItem();
            Object[][] nobject =
                    {{R.string.VehicleSide, R.string.OneDoor, R.string.AllDoor}
                            , {"8a027100", "8a027101", "8a027102"}};
            item_open_DoorUnlock.setItemDialogObject(nobject);
            item_open_DoorUnlock.setItemTitleRid(R.string.DoorUnlock);
            item_open_DoorUnlock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        openList = addToSettingItem(openList, item_open_DoorUnlock);

//			//自动上锁
        if (item_open_AutoLock == null) {
            item_open_AutoLock = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open,}
                            , {"8a027200", "8a027201"}};
            item_open_AutoLock.setItemDialogObject(nobject);
            item_open_AutoLock.setItemTitleRid(R.string.AutoLock);
            item_open_AutoLock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        openList = addToSettingItem(openList, item_open_AutoLock);
        //item_chiar_active
        if (item_chiar_active == null) {
            item_chiar_active = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open,}
                            , {"8a02CA00", "8a02CA01"}};
            item_chiar_active.setItemDialogObject(nobject);
            item_chiar_active.setItemTitleRid(R.string.raise_vw_chiar_active);
            item_chiar_active.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        openList = addToSettingItem(openList, item_chiar_active);

//			//座椅遥控钥匙记忆匹配
        if (item_open_SeatKeyMemoryMatching == null) {
            item_open_SeatKeyMemoryMatching = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open,}
                            , {"8a02CB00", "8a02CB01"}};
            item_open_SeatKeyMemoryMatching.setItemDialogObject(nobject);
            item_open_SeatKeyMemoryMatching.setItemTitleRid(R.string.SeatKeyMatching);
            item_open_SeatKeyMemoryMatching.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        openList = addToSettingItem(openList, item_open_SeatKeyMemoryMatching);
        //驾驶座椅
        if (item_open_DriverSeat == null) {
            item_open_DriverSeat = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open,}
                            , {"8a02C900", "8a02C901"}};
            item_open_DriverSeat.setItemDialogObject(nobject);
            item_open_DriverSeat.setItemTitleRid(R.string.driver_seat);
            item_open_DriverSeat.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        openList = addToSettingItem(openList, item_open_DriverSeat);


//			//感应式行李箱盖
        if (item_open_Inductive == null) {
            item_open_Inductive = new SettingItem();
            Object[][] nobject =
                    {{R.string.close, R.string.open,}
                            , {"8a027400", "8a027401"}};
            item_open_Inductive.setItemDialogObject(nobject);
            item_open_Inductive.setItemTitleRid(R.string.InductiveTrunk);
            item_open_Inductive.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        openList = addToSettingItem(openList, item_open_Inductive);
        if (openmenu == null) {
            openmenu = new MenuItem();
        }
        openmenu.setMenuTitle(getStr(R.string.openAndClose));
        openmenu.setSettingItem(openList);
        allMenu = addToMenu(allMenu, openmenu);

        //同步调节
        if (item_mirrors_SyncAdjustment == null) {
            item_mirrors_SyncAdjustment = new SettingItem();
            Object[][] mirrors_SyncAdjustment =
                    {{R.string.close, R.string.open}
                            , {"8a026000", "8a026001"}};
            item_mirrors_SyncAdjustment.setItemDialogObject(mirrors_SyncAdjustment);
            item_mirrors_SyncAdjustment.setItemTitleRid(R.string.SynAdjust);
            item_mirrors_SyncAdjustment.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        //item_mirrors_SyncAdjustment.setVisible(Util.getData(data[2], 7) == 1);
        if (mirrorsList == null) {
            mirrorsList = new ArrayList<ISettingItem>();
        }
        mirrorsList.clear();
        mirrorsList = addToSettingItem(mirrorsList, item_mirrors_SyncAdjustment);
//
        //倒车时后视镜下转
        if (item_mirrors_LowerWhileReversing == null) {
            item_mirrors_LowerWhileReversing = new SettingItem();
            Object[][] mirrors_SyncAdjustment =
                    {{R.string.close, R.string.open}
                            , {"8a026100", "8a026101"}};
            item_mirrors_LowerWhileReversing.setItemDialogObject(mirrors_SyncAdjustment);
            item_mirrors_LowerWhileReversing.setItemTitleRid(R.string.Lowerrever);
            item_mirrors_LowerWhileReversing.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        mirrorsList = addToSettingItem(mirrorsList, item_mirrors_LowerWhileReversing);
//			//驻车时后视镜内折
        if (item_mirrors_FoldInWhenParked == null) {
            item_mirrors_FoldInWhenParked = new SettingItem();
            Object[][] nObject =
                    {{R.string.close, R.string.open}
                            , {"8a026400", "8a026401"}};
            item_mirrors_FoldInWhenParked.setItemDialogObject(nObject);
            item_mirrors_FoldInWhenParked.setItemTitleRid(R.string.Incarrearviewmirrorinsidethefold);
            item_mirrors_FoldInWhenParked.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        mirrorsList = addToSettingItem(mirrorsList, item_mirrors_FoldInWhenParked);
        //	雨天自动刮水
        if (item_mirrors_AutoWipingInrain == null) {
            item_mirrors_AutoWipingInrain = new SettingItem();
            Object[][] nObject =
                    {{R.string.close, R.string.open}
                            , {"8a026200", "8a026201"}};
            item_mirrors_AutoWipingInrain.setItemDialogObject(nObject);
            item_mirrors_AutoWipingInrain.setItemTitleRid(R.string.AutoWiping);
            item_mirrors_AutoWipingInrain.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        mirrorsList = addToSettingItem(mirrorsList, item_mirrors_AutoWipingInrain);
        //倒车时后窗玻璃刮水
        if (item_mirrors_RearWindowWiping == null) {
            item_mirrors_RearWindowWiping = new SettingItem();
            Object[][] nObject =
                    {{R.string.close, R.string.open}
                            , {"8a026300", "8a026301"}};
            item_mirrors_RearWindowWiping.setItemDialogObject(nObject);
            item_mirrors_RearWindowWiping.setItemTitleRid(R.string.RearWindowWip);
            item_mirrors_RearWindowWiping.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        mirrorsList = addToSettingItem(mirrorsList, item_mirrors_RearWindowWiping);

        if (mirrorsmenu == null) {
            mirrorsmenu = new MenuItem();
        }
        mirrorsmenu.setMenuTitle(getStr(R.string.mirrorsAndWipers));
        mirrorsmenu.setSettingItem(mirrorsList);
        allMenu = addToMenu(allMenu, mirrorsmenu);
//
        //动态灯光辅助
        if (item_light_DynamicLightAssist == null) {
            item_light_DynamicLightAssist = new SettingItem();
            Object[][] light_DynamicLightAssist =
                    {{R.string.close, R.string.open}
                            , {"8a025A00", "8a025A01"}};
            item_light_DynamicLightAssist.setItemDialogObject(light_DynamicLightAssist);
            item_light_DynamicLightAssist.setItemTitleRid(R.string.Dynamiclightauxiliary);
            item_light_DynamicLightAssist.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (lightList == null) {
            lightList = new ArrayList<ISettingItem>();
        }
        lightList.clear();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_light_DynamicLightAssist.setVisible(false);
        }
        lightList = addToSettingItem(lightList, item_light_DynamicLightAssist);
        //动态大灯随动
        if (item_light_DynamicBendLight == null) {
            item_light_DynamicBendLight = new SettingItem();
            Object[][] light_DynamicLightAssist =
                    {{R.string.close, R.string.open}
                            , {"8a025900", "8a025901"}};
            item_light_DynamicBendLight.setItemDialogObject(light_DynamicLightAssist);
            item_light_DynamicBendLight.setItemTitleRid(R.string.Dynamicheadlightfollowup);
            item_light_DynamicBendLight.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_light_DynamicBendLight.setVisible(false);
        }
        lightList = addToSettingItem(lightList, item_light_DynamicBendLight);

        //打开时间
        if (item_light_switchON == null) {
            item_light_switchON = new SettingItem();
            Object[][] light_switchON =
                    {{R.string.Advance, R.string.Timely, R.string.Delayed}
                            , {"8a025000", "8a025001", "8a025002"}};
            item_light_switchON.setItemDialogObject(light_switchON);
            item_light_switchON.setItemTitleRid(R.string.LightFuZu);
            item_light_switchON.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_light_switchON.setVisible(false);
        }
        lightList = addToSettingItem(lightList, item_light_switchON);

        //雨天自动行车灯
        if (item_light_RainAutomaticHeadlightControl == null) {
            item_light_RainAutomaticHeadlightControl = new SettingItem();
            Object[][] ight_RainAutomaticHeadlightControl =
                    {{R.string.close, R.string.open}
                            , {"8a025100", "8a025101"}};
            item_light_RainAutomaticHeadlightControl.setItemDialogObject(ight_RainAutomaticHeadlightControl);
            item_light_RainAutomaticHeadlightControl.setItemTitleRid(R.string.AutoHeadLight);
            item_light_RainAutomaticHeadlightControl.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_light_RainAutomaticHeadlightControl.setVisible(false);
        }
        lightList = addToSettingItem(lightList, item_light_RainAutomaticHeadlightControl);

        //弯道转向灯
        if (item_light_LaneChangeFlash == null) {
            item_light_LaneChangeFlash = new SettingItem();
            Object[][] light_LaneChangeFlash =
                    {{R.string.close, R.string.open}
                            , {"8a025200", "8a025201"}};
            item_light_LaneChangeFlash.setItemDialogObject(light_LaneChangeFlash);
            item_light_LaneChangeFlash.setItemTitleRid(R.string.LaneChangeLight);
            item_light_LaneChangeFlash.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        lightList = addToSettingItem(lightList, item_light_LaneChangeFlash);
//
        //旅行模式
        if (item_light_TravelMode == null) {
            item_light_TravelMode = new SettingItem();
            Object[][] light_TravelMode =
                    {{R.string.DrivingOnTheRight, R.string.DrivingOnTheLeft}
                            , {"8a025600", "8a025601"}};
            item_light_TravelMode.setItemDialogObject(light_TravelMode);
            item_light_TravelMode.setItemTitleRid(R.string.TravelMode);
            item_light_TravelMode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_light_TravelMode.setVisible(false);
        }
        lightList = addToSettingItem(lightList, item_light_TravelMode);

        //			//日间行车灯
        if (item_light_DayLight == null) {
            item_light_DayLight = new SettingItem();
            Object[][] light_DayLight =
                    {{R.string.close, R.string.open}
                            , {"8a02C800", "8a02C801"}};
            item_light_DayLight.setItemDialogObject(light_DayLight);
            item_light_DayLight.setItemTitleRid(R.string.DaytimeRunningLight);
            item_light_DayLight.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_light_DayLight.setVisible(false);
        }
        lightList = addToSettingItem(lightList, item_light_DayLight);
//
        //仪表开关照明
        if (item_light_IstrumentSwitch == null) {
            item_light_IstrumentSwitch = new SettingItem();
            Object[][] light_IstrumentSwitch =
                    {{R.string.golf_Minimum}
                            , {"8a0253"}};
            item_light_IstrumentSwitch.setItemDialogObject(light_IstrumentSwitch);
            item_light_IstrumentSwitch.setItemTitleRid(R.string.InstrumentLight);
            item_light_IstrumentSwitch.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_light_IstrumentSwitch.setItemIndexMax(100);
            item_light_IstrumentSwitch.setItemIndexMin(0);
            item_light_IstrumentSwitch.setItemIndexSetup(10);
            item_light_IstrumentSwitch.setUnit("%");
        }

        lightList = addToSettingItem(lightList, item_light_IstrumentSwitch);
//
        //车门环境照明
        if (item_light_DoorBackground == null) {
            item_light_DoorBackground = new SettingItem();
            Object[][] light_DoorBackground =
                    {{R.string.golf_Minimum}
                            , {"8a0257"}};
            item_light_DoorBackground.setItemDialogObject(light_DoorBackground);
            item_light_DoorBackground.setItemTitleRid(R.string.DoorEnvLight);
            item_light_DoorBackground.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_light_DoorBackground.setItemIndexMax(100);
            item_light_DoorBackground.setItemIndexMin(0);
            item_light_DoorBackground.setItemIndexSetup(10);
            item_light_DoorBackground.setUnit("%");
        }


        lightList = addToSettingItem(lightList, item_light_DoorBackground);
//
        //脚步空间照明
        if (item_light_Footwell == null) {
            item_light_Footwell = new SettingItem();
            Object[][] light_Footwell =
                    {{R.string.golf_Minimum}
                            , {"8a0258"}};
            item_light_Footwell.setItemDialogObject(light_Footwell);
            item_light_Footwell.setItemTitleRid(R.string.FootEnvLight);
            item_light_Footwell.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_light_Footwell.setItemIndexMax(100);
            item_light_Footwell.setItemIndexMin(0);
            item_light_Footwell.setItemIndexSetup(10);
            item_light_Footwell.setUnit("%");
        }

        lightList = addToSettingItem(lightList, item_light_Footwell);

        //回家照明
        if (item_light_comingHome == null) {
            item_light_comingHome = new SettingItem();
            Object[][] light_comingHome =
                    {{R.string.golf_Minimum}
                            , {"8a0254"}};
            item_light_comingHome.setItemDialogObject(light_comingHome);
            item_light_comingHome.setItemTitleRid(R.string.ComeHomeFun);
            item_light_comingHome.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_light_comingHome.setItemIndexMax(30);
            item_light_comingHome.setItemIndexMin(0);
            item_light_comingHome.setItemIndexSetup(5);
            item_light_comingHome.setUnit("s");
        }
        lightList = addToSettingItem(lightList, item_light_comingHome);
//
        //离家照明
        if (item_light_Leaving == null) {
            item_light_Leaving = new SettingItem();
            Object[][] light_Leaving =
                    {{R.string.golf_Minimum}
                            , {"8a0255"}};
            item_light_Leaving.setItemDialogObject(light_Leaving);
            item_light_Leaving.setItemTitleRid(R.string.LeaveHomeFun);
            item_light_Leaving.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_light_Leaving.setItemIndexMax(30);
            item_light_Leaving.setItemIndexMin(0);
            item_light_Leaving.setItemIndexSetup(5);
            item_light_Leaving.setUnit("s");
        }
        lightList = addToSettingItem(lightList, item_light_Leaving);

        //回家照明-功能模式
        if (item_light_comingHomeMode == null) {
            item_light_comingHomeMode = new SettingItem();
            Object[][] light_comingHomeMode =
                    {{R.string.Standard, R.string.raise_dynamic},
                            {"8a027800", "8a027801"}};
            item_light_comingHomeMode.setItemDialogObject(light_comingHomeMode);
            item_light_comingHomeMode.setItemTitle(getStr(R.string.ComeHomeFun) + getStr(R.string.raise_function_mode));
            item_light_comingHomeMode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        //离家照明-功能模式
        if (item_light_LeavingMode == null) {
            item_light_LeavingMode = new SettingItem();
            Object[][] light_leavingMode =
                    {{R.string.Standard, R.string.raise_dynamic},
                            {"8a027800", "8a027801"}};
            item_light_LeavingMode.setItemDialogObject(light_leavingMode);
            item_light_LeavingMode.setItemTitle(getStr(R.string.LeaveHomeFun) + getStr(R.string.raise_function_mode));
            item_light_LeavingMode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_22Caddy) {
            lightList = addToSettingItem(lightList, item_light_comingHomeMode);
            lightList = addToSettingItem(lightList, item_light_LeavingMode);
        }


        if (lightmenu == null) {
            lightmenu = new MenuItem();
        }
        lightmenu.setMenuTitle(getStr(R.string.golf_Light_info));
        lightmenu.setSettingItem(lightList);
        allMenu = addToMenu(allMenu, lightmenu);

        //环境照明开关
        if (item_light_env_switch == null) {
            item_light_env_switch = new SettingItem();
            Object[][] env_switch =
                    {{R.string.close, R.string.hw_gm_mannual, R.string.hw_gm_auto}
                            , {"8a024A00", "8a024A01", "8a024A02"}};
            item_light_env_switch.setItemDialogObject(env_switch);
            item_light_env_switch.setItemTitleRid(R.string.golf_env_light_switch);
            item_light_env_switch.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_light_env_switch.setVisible(false);
        }
        lightList = addToSettingItem(lightList, item_light_env_switch);
        //仅海外土耳其斯柯达superb中低配
        //item_background_lighting
        if (item_background_lighting == null) {
            item_background_lighting = new SettingItem();
            Object[][] backgroundLighting =
                    {{R.string.close, R.string.golf_white, R.string.green, R.string.blue,},
                            {"8a024C00", "8a024C01", "8a024C04", "8a024C05",
                            }};
            item_background_lighting.setItemDialogObject(backgroundLighting);
            item_background_lighting.setItemTitleRid(R.string.LightingColorSelection);
            item_background_lighting.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_MID);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VM_MQB_Turkey_SKODA_SUPERB_LM) {
            lightList = addToSettingItem(lightList, item_background_lighting);
        }
        //环境照明颜色
        if (item_light_AmbientLightingColor == null) {
            item_light_AmbientLightingColor = new SettingItem();
            Object[][] light_AmbientLightingColor =
                    {{R.string.close, R.string.golf_white, R.string.golf_orange, R.string.golf_blue,
                            R.string.golf_c_red, R.string.golf_c_ju_yellow, R.string.golf_c_yellow, R.string.golf_c_qian_green,
                            R.string.golf_c_bs_blue, R.string.golf_c_deep_blue, R.string.golf_c_pink}
                            , {"8a025E00", "8a025E01", "8a025E02", "8a025E03",
                            "8a025E04", "8a025E05", "8a025E06", "8a025E07",
                            "8a025E08", "8a025E09", "8a025E0A"}};

            String[][] light_AmbientLightingColor_B8 =
                    {{getStr(R.string.close),
                            getStr(R.string.golf_white),
                            getStr(R.string.golf_orange),
                            getStr(R.string.golf_blue),
                            getStr(R.string.golf_c_red),
                            getStr(R.string.golf_c_ju_yellow),
                            getStr(R.string.golf_c_yellow),
                            getStr(R.string.golf_c_qian_green),
                            getStr(R.string.golf_c_bs_blue),
                            getStr(R.string.golf_c_deep_blue),
                            getStr(R.string.golf_c_pink),
                            getStr(R.string.str_atmosphere_color) + "11",
                            getStr(R.string.str_atmosphere_color) + "12",
                            getStr(R.string.str_atmosphere_color) + "13",
                            getStr(R.string.str_atmosphere_color) + "14",
                            getStr(R.string.str_atmosphere_color) + "15",
                            getStr(R.string.str_atmosphere_color) + "16",
                            getStr(R.string.str_atmosphere_color) + "17",
                            getStr(R.string.str_atmosphere_color) + "18",
                            getStr(R.string.str_atmosphere_color) + "19",
                            getStr(R.string.str_atmosphere_color) + "20"}
                            , {"8a025E00", "8a025E01", "8a025E02", "8a025E03",
                            "8a025E04", "8a025E05", "8a025E06", "8a025E07",
                            "8a025E08", "8a025E09", "8a025E0A", "8a025E0B", "8a025E0C", "8a025E0D",
                            "8a025E0E", "8a025E0F", "8a025E10", "8a025E11", "8a025E12", "8a025E13",
                            "8a025E14", "8a025E15", "8a025E16", "8a025E17", "8a025E18", "8a025E19",
                            "8a025E1A", "8a025E1B",}};

            String[][] light_AmbientLightingColor_LEON =
                    {{getStr(R.string.close),
                            getStr(R.string.str_atmosphere_color) + "11",
                            getStr(R.string.str_atmosphere_color) + "13",
                            getStr(R.string.str_atmosphere_color) + "21",
                            getStr(R.string.str_atmosphere_color) + "22",
                            getStr(R.string.str_atmosphere_color) + "23",
                            getStr(R.string.str_atmosphere_color) + "24",
                            getStr(R.string.str_atmosphere_color) + "25",
                            getStr(R.string.str_atmosphere_color) + "26",
                            getStr(R.string.str_atmosphere_color) + "27",
                            getStr(R.string.str_atmosphere_color) + "28",}
                            , {"8a025E00", "8a025E0B", "8a025E0D", "8a025E15", "8a025E16", "8a025E17",
                            "8a025E18", "8a025E19", "8a025E1A", "8a025E1B", "8a025E1C",}};
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_17PASSAT_B8) {
                item_light_AmbientLightingColor.setItemDialogStr(light_AmbientLightingColor_B8);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
                item_light_AmbientLightingColor.setItemDialogStr(light_AmbientLightingColor_LEON);
            } else {
                item_light_AmbientLightingColor.setItemDialogObject(light_AmbientLightingColor);
            }
            item_light_AmbientLightingColor.setItemTitleRid(R.string.InteriorAmbientLighting);
        }
        lightList = addToSettingItem(lightList, item_light_AmbientLightingColor);
        //环境照明车型选择
        if (item_light_cartype == null) {
            item_light_cartype = new SettingItem();
            Object[][] light_cartype =
                    {{R.string.cartype_1, R.string.cartype_2, R.string.cartype_3}
                            , {"8a024B01", "8a024B02", "8a024B03"}};
            item_light_cartype.setItemDialogObject(light_cartype);
            item_light_cartype.setItemTitleRid(R.string.env_light_cartype);
            item_light_cartype.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        lightList = addToSettingItem(lightList, item_light_cartype);
        //车内（车顶）氛围照明
        if (item_light_InteriorAtmosphereLighting == null) {
            item_light_InteriorAtmosphereLighting = new SettingItem();
            Object[][] light_InteriorAtmosphereLighting =
                    {{R.string.golf_Minimum}
                            , {"8a025B"}};
            item_light_InteriorAtmosphereLighting.setItemDialogObject(light_InteriorAtmosphereLighting);
            item_light_InteriorAtmosphereLighting.setItemTitleRid(R.string.str_raise_top_light);
            item_light_InteriorAtmosphereLighting.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_light_InteriorAtmosphereLighting.setItemIndexMax(100);
            item_light_InteriorAtmosphereLighting.setItemIndexMin(0);
            item_light_InteriorAtmosphereLighting.setItemIndexSetup(10);
            item_light_InteriorAtmosphereLighting.setUnit("%");
        }
        lightList = addToSettingItem(lightList, item_light_InteriorAtmosphereLighting);
        //右前室（前部）调照明
        if (item_light_FrontAdjustableLighting == null) {
            item_light_FrontAdjustableLighting = new SettingItem();
            Object[][] light_FrontAdjustableLighting =
                    {{R.string.golf_Minimum}
                            , {"8a025C"}};
            item_light_FrontAdjustableLighting.setItemDialogObject(light_FrontAdjustableLighting);
            item_light_FrontAdjustableLighting.setItemTitleRid(R.string.golf_Frontlighting);
            item_light_FrontAdjustableLighting.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_light_FrontAdjustableLighting.setItemIndexMax(100);
            item_light_FrontAdjustableLighting.setItemIndexMin(0);
            item_light_FrontAdjustableLighting.setItemIndexSetup(10);
            item_light_FrontAdjustableLighting.setUnit("%");
        }
        lightList = addToSettingItem(lightList, item_light_FrontAdjustableLighting);
//
        //全部亮度调节#
        if (item_light_AllBrightnessLevel == null) {
            item_light_AllBrightnessLevel = new SettingItem();
            Object[][] light_AllBrightnessLevel =
                    {{R.string.golf_Minimum}
                            , {"8a025D"}};
            item_light_AllBrightnessLevel.setItemDialogObject(light_AllBrightnessLevel);
            item_light_AllBrightnessLevel.setItemTitleRid(R.string.golf_AllLighting);
            item_light_AllBrightnessLevel.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_light_AllBrightnessLevel.setItemIndexMax(100);
            item_light_AllBrightnessLevel.setItemIndexMin(0);
            item_light_AllBrightnessLevel.setItemIndexSetup(10);
            item_light_AllBrightnessLevel.setUnit("%");
        }
        lightList = addToSettingItem(lightList, item_light_AllBrightnessLevel);

        //手扶箱照明灯
        if (item_light_ArmrestBoxLamp == null) {
            item_light_ArmrestBoxLamp = new SettingItem();
            Object[][] light_FrontAdjustableLighting =
                    {{R.string.golf_Minimum}
                            , {"8a024D"}};
            item_light_ArmrestBoxLamp.setItemDialogObject(light_FrontAdjustableLighting);
            item_light_ArmrestBoxLamp.setItemTitleRid(R.string.armrest_box_lamp);
            item_light_ArmrestBoxLamp.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_light_ArmrestBoxLamp.setItemIndexMax(100);
            item_light_ArmrestBoxLamp.setItemIndexMin(0);
            item_light_ArmrestBoxLamp.setItemIndexSetup(10);
            item_light_ArmrestBoxLamp.setUnit("%");
        }

        lightList = addToSettingItem(lightList, item_light_ArmrestBoxLamp);
//
        //大灯照明距离调节 #
        if (item_light_HeadlightIlluminationDistanceAdjustment == null) {
            item_light_HeadlightIlluminationDistanceAdjustment = new SettingItem();
            Object[][] light_HeadlightIlluminationDistanceAdjustment =
                    {{R.string.close, R.string.golf_one, R.string.golf_two, R.string.golf_three, R.string.golf_four, R.string.golf_five, R.string.golf_six}
                            , {"8a025F00", "8a025F01", "8a025F02", "8a025F03", "8a025F04", "8a025F05", "8a025F06"}};
            item_light_HeadlightIlluminationDistanceAdjustment.setItemDialogObject(light_HeadlightIlluminationDistanceAdjustment);
            item_light_HeadlightIlluminationDistanceAdjustment.setItemTitleRid(R.string.golf_HeadlampIlluminationDistance);
            item_light_HeadlightIlluminationDistanceAdjustment.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        lightList = addToSettingItem(lightList, item_light_HeadlightIlluminationDistanceAdjustment);

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_GOLF8
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_22Caddy) {
            //车型9仅有
            if (lightList == null) {
                lightList = new ArrayList<>();
            }
            //颜色1
            if (itemColor1 == null) {
                itemColor1 = new SettingItem();
                Object[][] color1 =
                        {{R.string.golf_1c, R.string.golf_2c,
                                R.string.golf_3c, R.string.golf_4c,
                                R.string.golf_5c, R.string.golf_6c,
                                R.string.golf_7c, R.string.golf_8c,
                                R.string.golf_9c, R.string.golf_10c,
                                R.string.golf_11c, R.string.golf_12c,
                                R.string.golf_13c, R.string.golf_14c,
                                R.string.golf_15c, R.string.golf_16c,
                                R.string.golf_17c, R.string.golf_18c,
                                R.string.golf_19c, R.string.golf_20c,
                                R.string.golf_21c, R.string.golf_22c,
                                R.string.golf_23c, R.string.golf_24c,
                                R.string.golf_25c, R.string.golf_26c,
                                R.string.golf_27c, R.string.golf_28c,
                                R.string.golf_29c, R.string.golf_30c},
                                {"8a024E01", "8a024E02", "8a024E03", "8a024E04", "8a024E05",
                                        "8a024E06", "8a024E07", "8a024E08", "8a024E09", "8a024E0A",
                                        "8a024E0B", "8a024E0C", "8a024E0D", "8a024E0E", "8a024E0F",
                                        "8a024E10", "8a024E11", "8a024E12", "8a024E13", "8a024E14",
                                        "8a024E15", "8a024E16", "8a024E17", "8a024E18", "8a024E19",
                                        "8a024E1A", "8a024E1B", "8a024E1C", "8a024E1D", "8a024E1E"}};
                itemColor1.setItemDialogObject(color1);
                itemColor1.setItemTitleRid(R.string.color1);
                itemColor1.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            }
            lightList = addToSettingItem(lightList, itemColor1);
            //颜色2
            if (itemColor2 == null) {
                itemColor2 = new SettingItem();
                Object[][] color2 =
                        {{R.string.golf_1c, R.string.golf_2c,
                                R.string.golf_3c, R.string.golf_4c,
                                R.string.golf_5c, R.string.golf_6c,
                                R.string.golf_7c, R.string.golf_8c,
                                R.string.golf_9c, R.string.golf_10c,
                                R.string.golf_11c, R.string.golf_12c,
                                R.string.golf_13c, R.string.golf_14c,
                                R.string.golf_15c, R.string.golf_16c,
                                R.string.golf_17c, R.string.golf_18c,
                                R.string.golf_19c, R.string.golf_20c,
                                R.string.golf_21c, R.string.golf_22c,
                                R.string.golf_23c, R.string.golf_24c,
                                R.string.golf_25c, R.string.golf_26c,
                                R.string.golf_27c, R.string.golf_28c,
                                R.string.golf_29c, R.string.golf_30c},
                                {"8a024E81", "8a024E82", "8a024E83", "8a024E84", "8a024E85",
                                        "8a024E86", "8a024E87", "8a024E88", "8a024E89", "8a024E8A",
                                        "8a024E8B", "8a024E8C", "8a024E8D", "8a024E8E", "8a024E8F",
                                        "8a024E90", "8a024E91", "8a024E92", "8a024E93", "8a024E94",
                                        "8a024E95", "8a024E96", "8a024E97", "8a024E98", "8a024E99",
                                        "8a024E9A", "8a024E9B", "8a024E9C", "8a024E9D", "8a024E9E"}};
                itemColor2.setItemDialogObject(color2);
                itemColor2.setItemTitleRid(R.string.color2);
                itemColor2.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            }
            lightList = addToSettingItem(lightList, itemColor2);
            //颜色1与颜色2同步
            if (itemColor1sync2 == null) {
                itemColor1sync2 = new SettingItem();
                Object[][] color1Sync2 =
                        {{R.string.same, R.string.different},
                                {"8a024F00", "8a024F01",}};
                itemColor1sync2.setItemDialogObject(color1Sync2);
                itemColor1sync2.setItemTitleRid(R.string.color1sync2);
                itemColor1sync2.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            }
            lightList = addToSettingItem(lightList, itemColor1sync2);
            //氛围灯
            if (itemEnvironmentLamp == null) {
                itemEnvironmentLamp = new SettingItem();
                Object[][] color1Sync2 =
                        {{R.string.GolfDriveBtnChange, R.string.raise_auto_color, R.string.infinite,
                                R.string.permanent, R.string.desire,
                                R.string.drunk, R.string.energy,
                                R.string.HDF1_OFF,},
                                {"8a026501", "8a026502", "8a026503", "8a026504", "8a026505", "8a026506",
                                        "8a026507", "8a026508",}};
                Object[][] color1Sync2Two =
                        {{R.string.GolfDriveBtnChange, R.string.HDF1_OFF,},
                                {"8a026501", "8a026508",}};
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_22Caddy) {
                    itemEnvironmentLamp.setItemDialogObject(color1Sync2Two);
                } else {
                    itemEnvironmentLamp.setItemDialogObject(color1Sync2);
                }
                itemEnvironmentLamp.setItemTitleRid(R.string.rs_cherry_ATMSLight);
                itemEnvironmentLamp.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            }
            lightList = addToSettingItem(lightList, itemEnvironmentLamp);
        }

//			//变道辅助系统调节#
//			if (item_light_LaneChangeAuxiliarySystemAdjustment == null){
//				item_light_LaneChangeAuxiliarySystemAdjustment = new SettingItem();
//				Object light_LaneChangeAuxiliarySystemAdjustment[][]=
//					 {{R.string.golf_one , R.string.golf_two , R.string.golf_three , R.string.golf_four, R.string.golf_five }
//					 , { "8a025F01" , "8a025F02" , "8a025F03" , "8a025F04" , "8a025F05"}};
//				item_light_LaneChangeAuxiliarySystemAdjustment.setItemDialogObject(light_LaneChangeAuxiliarySystemAdjustment);
//				item_light_LaneChangeAuxiliarySystemAdjustment.setItemTitleRid(R.string.golf_LaneAssistSystemBrightness);
//				item_light_LaneChangeAuxiliarySystemAdjustment.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
//			}
//			item_light_LaneChangeAuxiliarySystemAdjustment.setItemIndex(data[7] - 1);
//			item_light_LaneChangeAuxiliarySystemAdjustment.setVisible(Util.getData(data[2], 2) == 1);
//			lightList = addToSettingItem(lightList, item_light_LaneChangeAuxiliarySystemAdjustment);
        if (lightmenu == null) {
            lightmenu = new MenuItem();
        }
        lightmenu.setMenuTitle(getStr(R.string.golf_Light_info));
        lightmenu.setSettingItem(lightList);
        allMenu = addToMenu(allMenu, lightmenu);

        //自适应巡航-行驶程序 #
        if (item_driver_Driving_program == null) {
            Object[][] driver_Driving_program =
                    {{R.string.rs_gl_comfort, R.string.Standard, R.string.sports, R.string.economic}
                            , {"8a023700", "8a023701", "8a023702", "8a023703"}};
            item_driver_Driving_program = new SettingItem();
            item_driver_Driving_program.setItemDialogObject(driver_Driving_program);
            item_driver_Driving_program.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_driver_Driving_program.setItemTitleRid(R.string.AcConSysPro);
        }
        if (driverList == null) {
            driverList = new ArrayList<ISettingItem>();
        }
        driverList.clear();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_driver_Driving_program.setVisible(false);
        }
        driverList = addToSettingItem(driverList, item_driver_Driving_program);
        //自适应巡航--上次选择的车距#
        if (item_driver_Last_Distance_selected == null) {
            Object[][] driver_Last_Distance_selected =
                    {{R.string.close, R.string.open}
                            , {"8a023200", "8a023201"}};
            item_driver_Last_Distance_selected = new SettingItem();
            item_driver_Last_Distance_selected.setItemDialogObject(driver_Last_Distance_selected);
            item_driver_Last_Distance_selected.setItemTitleRid(R.string.AcConSysSelDis);
            item_driver_Last_Distance_selected.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_driver_Last_Distance_selected.setVisible(false);
        }
        driverList = addToSettingItem(driverList, item_driver_Last_Distance_selected);

        //自适应巡航--车距#
        if (item_driver_Distance == null) {
            Object[][] driver_Distance =
                    {{R.string.Minimum, R.string.Small, R.string.Medium, R.string.Big, R.string.maximum}
                            , {"8a023800", "8a023801", "8a023802", "8a023803", "8a023804"}};
            item_driver_Distance = new SettingItem();
            item_driver_Distance.setItemDialogObject(driver_Distance);
            item_driver_Distance.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_driver_Distance.setItemTitleRid(R.string.AcConSysDis);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_driver_Distance.setVisible(false);
        }
        driverList = addToSettingItem(driverList, item_driver_Distance);

        //前部辅助系统--激活#
        if (item_driver_FrontAssist == null) {
            Object[][] driver_FrontAssist =
                    {{R.string.close, R.string.open}
                            , {"8a023300", "8a023301"}};
            item_driver_FrontAssist = new SettingItem();
            item_driver_FrontAssist.setItemDialogObject(driver_FrontAssist);
            item_driver_FrontAssist.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_driver_FrontAssist.setItemTitleRid(R.string.FontAssSys);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_driver_FrontAssist.setVisible(false);
        }
        driverList = addToSettingItem(driverList, item_driver_FrontAssist);
        //前部辅助系统--预警  17款途观L有4项 #
        if (item_driver_Advance_Warning == null) {
            Object[][] driver_Advance_Warning =
                    {{R.string.close, R.string.open}
                            , {"8a023400", "8a023401"}};
            item_driver_Advance_Warning = new SettingItem();
            item_driver_Advance_Warning.setItemDialogObject(driver_Advance_Warning);
            item_driver_Advance_Warning.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_driver_Advance_Warning.setItemTitleRid(R.string.FrontAssWarn);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_driver_Advance_Warning.setVisible(false);
        }
        driverList = addToSettingItem(driverList, item_driver_Advance_Warning);

        //前部辅助系统--显示距离报警 #
        if (item_driver_adaptiveLaneGuidance == null) {
            Object[][] driver_DisPlayDistanceWarn =
                    {{R.string.close, R.string.open}
                            , {"8a023500", "8a023501"}};
            item_driver_DisPlayDistanceWarn = new SettingItem();
            item_driver_DisPlayDistanceWarn.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_driver_DisPlayDistanceWarn.setItemDialogObject(driver_DisPlayDistanceWarn);
            item_driver_DisPlayDistanceWarn.setItemTitleRid(R.string.DisplayDistanceAlarm);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_driver_DisPlayDistanceWarn.setVisible(false);
        }
        driverList = addToSettingItem(driverList, item_driver_DisPlayDistanceWarn);
        //adaptive lane Guidance 自适应车道导向 #
        if (item_driver_adaptiveLaneGuidance == null) {
            Object[][] driver_adaptiveLaneGuidance =
                    {{R.string.close, R.string.open}
                            , {"8a023000", "8a023001"}};
            item_driver_adaptiveLaneGuidance = new SettingItem();
            item_driver_adaptiveLaneGuidance.setItemTitleRid(R.string.Adaptivelaneorientation);
            item_driver_adaptiveLaneGuidance.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_driver_adaptiveLaneGuidance.setItemDialogObject(driver_adaptiveLaneGuidance);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_driver_adaptiveLaneGuidance.setVisible(false);
        }
        driverList = addToSettingItem(driverList, item_driver_adaptiveLaneGuidance);
        //Show in MFD显示MFD
//			 Object driver_ShowInMFD[][]=
//				 {{ R.string.close  ,  R.string.open  }
//				 , {"8a020500"  ,  "8a020501"} };
//			 item_driver_ShowInMFD = initItem(item_driver_ShowInMFD ,  R.string.DisplayMFD  , driver_ShowInMFD ,
//						MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[5], 7) ,
//						Util.getData(data[12],  7));
//			 driverList = addToSettingItem(driverList,item_driver_ShowInMFD);
        //疲劳驾驶识别系统--激活 #
        if (item_driver_AlertSystem == null) {
            Object[][] driver_AlertSystem =
                    {{R.string.close, R.string.open}
                            , {"8a023100", "8a023101"}};
            item_driver_AlertSystem = new SettingItem();
            item_driver_AlertSystem.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_driver_AlertSystem.setItemDialogObject(driver_AlertSystem);
            item_driver_AlertSystem.setItemTitleRid(R.string.DriveAlertSys);
        }
        driverList = addToSettingItem(driverList, item_driver_AlertSystem);

        if (item_lamp_down == null) {
            Object[][] driver_AlertSystem =
                    {{R.string.close, R.string.open}
                            , {"8a023900", "8a023901"}};
            item_lamp_down = new SettingItem();
            item_lamp_down.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_lamp_down.setItemDialogObject(driver_AlertSystem);
            item_lamp_down.setItemTitleRid(R.string.raise_vw_lamp_down);
        }
        driverList = addToSettingItem(driverList, item_lamp_down);

        if (item_driver_BlindAreaMonitoring == null) {
            Object[][] driver_AlertSystem =
                    {{R.string.close, R.string.open}
                            , {"8a023D00", "8a023D01"}};
            item_driver_BlindAreaMonitoring = new SettingItem();
            item_driver_BlindAreaMonitoring.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_driver_BlindAreaMonitoring.setItemDialogObject(driver_AlertSystem);
            item_driver_BlindAreaMonitoring.setItemTitleRid(R.string.golf_c_blind);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_driver_BlindAreaMonitoring.setVisible(false);
        }
        driverList = addToSettingItem(driverList, item_driver_BlindAreaMonitoring);
        //预防式乘员保护系统
        if (item_prevent_passenger_protect_system == null) {
            Object[][] prevent_passenger_protect_system =
                    {{R.string.close, R.string.open}
                            , {"8a023E00", "8a023E01"}};
            item_prevent_passenger_protect_system = new SettingItem();
            item_prevent_passenger_protect_system.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_prevent_passenger_protect_system.setItemDialogObject(prevent_passenger_protect_system);
            item_prevent_passenger_protect_system.setItemTitleRid(R.string.prevent_passenger_protect_system);
        }

        driverList = addToSettingItem(driverList, item_prevent_passenger_protect_system);
        //变道辅助系统（盲区监控亮度）
        if (item_change_lane_system_blind_monitoring_area_brightness == null) {
            Object[][] change_lane_system_blind_monitoring_area_brightness =
                    {{R.string.str_nissan_num_1, R.string.str_nissan_num_2, R.string.str_nissan_num_3,
                            R.string.str_nissan_num_4, R.string.str_nissan_num_5}
                            , {"8a023F00", "8a023F01", "8a023F02", "8a023F03", "8a023F04"}};
            item_change_lane_system_blind_monitoring_area_brightness = new SettingItem();
            item_change_lane_system_blind_monitoring_area_brightness.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_change_lane_system_blind_monitoring_area_brightness.setItemDialogObject(change_lane_system_blind_monitoring_area_brightness);
            item_change_lane_system_blind_monitoring_area_brightness.setItemTitleRid(R.string.change_lane_system_blind_monitoring_area_brightness);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_change_lane_system_blind_monitoring_area_brightness.setVisible(false);
        }
        driverList = addToSettingItem(driverList, item_change_lane_system_blind_monitoring_area_brightness);

        if (item_golf_c_warn_tips == null) {
            Object[][] golf_c_warn_tips =
                    {{R.string.close, R.string.golf_delay, R.string.golf_on_time, R.string.golf_before}
                            , {"8a023C00", "8a023C01", "8a023C02", "8a023C03"}};
            item_golf_c_warn_tips = new SettingItem();
            item_golf_c_warn_tips.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_golf_c_warn_tips.setItemDialogObject(golf_c_warn_tips);
            item_golf_c_warn_tips.setItemTitleRid(R.string.golf_c_warn_tips);
        }
        driverList = addToSettingItem(driverList, item_golf_c_warn_tips);


        //预防式成员保护系统--激活
//			 Object driver_ProactiveOccupationprotection[][]=
//				 {{ R.string.close  ,  R.string.open  }
//				 , {"8a020700"  ,  "8a020701"} };
//			 item_driver_ProactiveOccupationprotection = initItem(item_driver_ProactiveOccupationprotection , R.string.ProactiveOccupationprotection  , driver_ProactiveOccupationprotection ,
//						MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[7],7) ,
//						Util.getData(data[14] ,  7));
//			 driverList = addToSettingItem(driverList , item_driver_ProactiveOccupationprotection);
        //车道保持辅助系统--激活
        Object[][] driver_LaneKeepingAssistSystem =
                {{R.string.close, R.string.open}
                        , {"8a023600", "8a023601"}};
//		 item_driver_LaneKeepingAssistSystem =  initItem(item_driver_LaneKeepingAssistSystem ,  R.string.LaneAssist  , driver_LaneKeepingAssistSystem ,
//					MyContants.SETTING_ITEM_TYPE_MULTI , Util.getData(data[8],7) ,
//					Util.getData(data[15] ,  7));
        if (item_driver_LaneKeepingAssistSystem == null) {
            item_driver_LaneKeepingAssistSystem = new SettingItem();
            item_driver_LaneKeepingAssistSystem.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_driver_LaneKeepingAssistSystem.setItemDialogObject(driver_LaneKeepingAssistSystem);
            item_driver_LaneKeepingAssistSystem.setItemTitleRid(R.string.LaneAssist);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_driver_LaneKeepingAssistSystem.setVisible(false);
        }
        driverList = addToSettingItem(driverList, item_driver_LaneKeepingAssistSystem);

        if (drivermenu == null) {
            drivermenu = new MenuItem();
        }
        drivermenu.setMenuTitle(getStr(R.string.DriveSys));
        drivermenu.setSettingItem(driverList);
        allMenu = addToMenu(allMenu, drivermenu);

        //轮胎压力监控显示
        Object[][] tyre_pressure =
                {{R.string.space}
                        , {"8a022201"}};
        item_tyre_pressure = initItem(item_tyre_pressure, R.string.raise_vw_tpms_set, tyre_pressure,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1,
                0);
        if (tyreList == null) {
            tyreList = new ArrayList<ISettingItem>();
        }
        tyreList.clear();
        tyreList = addToSettingItem(tyreList, item_tyre_pressure);
        //冬季轮胎车速报警  #
        if (item_tyre_Winter_speed_alarm == null) {
            item_tyre_Winter_speed_alarm = new SettingItem();
            Object[][] tyre_Winter_speed_alarm =
                    {{R.string.hw_gm_close, R.string.hw_gm_open}
                            , {"8a022000", "8a022001"}};
            item_tyre_Winter_speed_alarm.setItemDialogObject(tyre_Winter_speed_alarm);
            item_tyre_Winter_speed_alarm.setItemTitleRid(R.string.SpeedWarning);
            item_tyre_Winter_speed_alarm.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        tyreList = addToSettingItem(tyreList, item_tyre_Winter_speed_alarm);
        //车速报警值 #
        if (item_tyre_alarm_value == null) {
            item_tyre_alarm_value = new SettingItem();
            Object[][] tyre_alarm_value =
                    {{R.string.space}
                            , {"8a0221"}};

            item_tyre_alarm_value.setItemDialogObject(tyre_alarm_value);
            item_tyre_alarm_value.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_tyre_alarm_value.setItemTitleRid(R.string.SpeedWarningData);
            item_tyre_alarm_value.setItemIndexMax(240);
            item_tyre_alarm_value.setItemIndexMin(30);
            item_tyre_alarm_value.setItemIndexSetup(10);
            item_tyre_alarm_value.setUnit("Km/h");
        }

        tyreList = addToSettingItem(tyreList, item_tyre_alarm_value);
        //直接式胎压检测 #
        // isHaveTPMS = Util.getData(data[2], 5) == 1 ? true :false;
        if (item_tyre_pressure_check == null) {
            Object[][] tyre_pressure_check =
                    {{R.string.Standard, R.string.comfortable, R.string.fullLoad}
                            , {"8a022300", "8a022301", "8a022302"}};

            item_tyre_pressure_check = new SettingItem();
            item_tyre_pressure_check.setItemTitleRid(R.string.directTirePressureTest);
            item_tyre_pressure_check.setItemDialogObject(tyre_pressure_check);
            item_tyre_pressure_check.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON) {
            item_tyre_pressure_check.setVisible(false);
        }
        tyreList = addToSettingItem(tyreList, item_tyre_pressure_check);

        if (tyremenu == null) {
            tyremenu = new MenuItem();
        }
        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, 0);
        tyremenu.setMenuTitle(getStr(R.string.tireSetting));
        tyremenu.setSettingItem(tyreList);
        allMenu = addToMenu(allMenu, tyremenu);
        //自动激活
        if (item_parking_ActivateAuto == null) {
            Object[][] parking_ActivateAuto =
                    {{R.string.hw_gm_close, R.string.hw_gm_open}
                            , {"8a024000", "8a024001"}};

            item_parking_ActivateAuto = new SettingItem();
            item_parking_ActivateAuto.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_parking_ActivateAuto.setItemDialogObject(parking_ActivateAuto);
            item_parking_ActivateAuto.setItemTitleRid(R.string.ActiveAuto);
        }

        if (parkingList == null) {
            parkingList = new ArrayList<ISettingItem>();
        }
        parkingList.clear();
        parkingList = addToSettingItem(parkingList, item_parking_ActivateAuto);
        //前部音量 #
        if (item_parking_FrontVol == null) {
            Object[][] parking_FrontVol =
                    {{R.string.space}
                            , {"8a0241"}};
            item_parking_FrontVol = new SettingItem();
            item_parking_FrontVol.setItemDialogObject(parking_FrontVol);
            item_parking_FrontVol.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_parking_FrontVol.setItemTitleRid(R.string.FrontVol);
            item_parking_FrontVol.setItemIndexMax(9);
            item_parking_FrontVol.setItemIndexMin(1);
            item_parking_FrontVol.setItemIndexSetup(1);
        }
        parkingList = addToSettingItem(parkingList, item_parking_FrontVol);
        //前部提示音调 #

        if (item_parking_FrontTone == null) {
            Object[][] parking_FrontTone =
                    {{R.string.space}
                            , {"8a0242"}};
            item_parking_FrontTone = new SettingItem();
            item_parking_FrontTone.setItemDialogObject(parking_FrontTone);
            item_parking_FrontTone.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_parking_FrontTone.setItemTitleRid(R.string.FrontToneSet);

            item_parking_FrontTone.setItemIndexMax(9);
            item_parking_FrontTone.setItemIndexMin(1);
            item_parking_FrontTone.setItemIndexSetup(1);
        }
        parkingList = addToSettingItem(parkingList, item_parking_FrontTone);
        //后部提示音量 #
        if (item_parking_RearVol == null) {
            Object[][] parking_RearVol =
                    {{R.string.space}
                            , {"8a0243"}};
            item_parking_RearVol = new SettingItem();
            item_parking_RearVol.setItemDialogObject(parking_RearVol);
            item_parking_RearVol.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_parking_RearVol.setItemTitleRid(R.string.RearVol);
            item_parking_RearVol.setItemIndexMax(9);
            item_parking_RearVol.setItemIndexMin(1);
            item_parking_RearVol.setItemIndexSetup(1);
        }
        parkingList = addToSettingItem(parkingList, item_parking_RearVol);
        //后部提示音调 #
        if (item_parking_RearToneVol == null) {
            Object[][] parking_RearToneVol =
                    {{R.string.space}
                            , {"8a0244"}};
            item_parking_RearToneVol = new SettingItem();
            item_parking_RearToneVol.setItemDialogObject(parking_RearToneVol);
            item_parking_RearToneVol.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_parking_RearToneVol.setItemTitleRid(R.string.RearToneSet);
            item_parking_RearToneVol.setItemIndexMax(9);
            item_parking_RearToneVol.setItemIndexMin(1);
            item_parking_RearToneVol.setItemIndexSetup(1);
        }

        parkingList = addToSettingItem(parkingList, item_parking_RearToneVol);
			 /*倒车模式
			 if(item_backcar_choose==null) {
				 item_backcar_choose=new SettingItem();
				 Object car_mode[][]=
					 {{ R.string.raise_vw_bc_vertical , R.string.raise_vw_bc_side,R.string.raise_vw_bc_ov_look,R.string.raise_vw_bc_narrow }
					 ,{"8a024600","8a024601","8a024602","8a024603"}};
				 item_backcar_choose.setItemDialogObject(car_mode);
				 item_backcar_choose.setItemTitleRid(R.string.raise_vw_backcar_choose);
				 item_backcar_choose.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			 }
			 if(data[2]==(byte)0x40) {
				 item_backcar_choose.setItemIndex(Util.getData(data[6], 0, 3));
			 }
			 parkingList=addToSettingItem(parkingList, item_backcar_choose);
			 */
        //驶出车位辅助
//			 Object parking_park[][]=
//				 {{ R.string.hw_gm_close , R.string.hw_gm_open }
//				 ,{"8a020900","8a020901"}};
//			 item_parking_park =  initItem(item_parking_park, R.string.DriveAid ,parking_park,
//						MyContants.SETTING_ITEM_TYPE_MULTI,Util.getData(data[2],2),
//						Util.getData(data[3], 6));
//			 parkingList=addToSettingItem(parkingList, item_parking_park);
        //泊车方式

//			 boolean packhave = (Util.getData(data[2],1) == 1) && Util.getData(data[8], 6,7) > 0;
//			 Object parking_mode[][]=
//				 {{ R.string.reverseStallParking, R.string.roadsideParking }
//				 ,{"8a020701","027A0200"}};
//				if (item_parking_mode == null) {
//					item_parking_mode = new  SettingItem();
//					item_parking_mode.setItemTitleRid(R.string.parkmode);
//					item_parking_mode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
//					item_parking_mode.setItemDialogObject(parking_mode);
//		        }
//				item_parking_mode.setVisible(packhave);
//			if( Util.getData(data[8], 6,7) > 0){
//				item_parking_mode.setItemIndex(Util.getData(data[8], 6,7) - 1);
//			}
//			 parkingList = addToSettingItem(parkingList, item_parking_mode);
//
        //泊车制动
        if (item_parking_ParkingBrake == null) {
            Object[][] parking_ParkingBrake =
                    {{R.string.hw_gm_close, R.string.hw_gm_open}
                            , {"8a023A00", "8a023A01"}};
            item_parking_ParkingBrake = new SettingItem();
            item_parking_ParkingBrake.setItemDialogObject(parking_ParkingBrake);
            item_parking_ParkingBrake.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_parking_ParkingBrake.setItemTitleRid(R.string.parkingBrake);
        }

        parkingList = addToSettingItem(parkingList, item_parking_ParkingBrake);
        //使出车位辅助
        if (item_drive_assist == null) {
            Object[][] drive_assist =
                    {{R.string.hw_gm_close, R.string.hw_gm_open}
                            , {"8a023B00", "8a023B01"}};
            item_drive_assist = new SettingItem();
            item_drive_assist.setItemDialogObject(drive_assist);
            item_drive_assist.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_drive_assist.setItemTitleRid(R.string.golf_c_drive_assist);
        }
        parkingList = addToSettingItem(parkingList, item_drive_assist);

        //退出泊车辅助
        if (itemExitParkAssist == null) {
            Object[][] exit_park =
                    {{R.string.space,}
                            , {"8a026900"}};
            itemExitParkAssist = new SettingItem();
            itemExitParkAssist.setItemDialogObject(exit_park);
            itemExitParkAssist.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
            itemExitParkAssist.setItemTitleRid(R.string.exit_park_assist);
        }
        parkingList = addToSettingItem(parkingList, itemExitParkAssist);

        //P-MENU
        if (item_ParkingAidSystem == null) {
            Object[][] park_aid =
                    {{R.string.space,}
                            , {"8a026901"}};
            item_ParkingAidSystem = new SettingItem();
            item_ParkingAidSystem.setItemDialogObject(park_aid);
            item_ParkingAidSystem.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
            item_ParkingAidSystem.setItemTitleRid(R.string.raise_parking_aid_system);
        }
        parkingList = addToSettingItem(parkingList, item_ParkingAidSystem);

        if (item_ParkingDirectionSystem == null) {
            Object[][] park_dir =
                    {{R.string.space,}
                            , {"8a026902"}};
            item_ParkingDirectionSystem = new SettingItem();
            item_ParkingDirectionSystem.setItemDialogObject(park_dir);
            item_ParkingDirectionSystem.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
            item_ParkingDirectionSystem.setItemTitleRid(R.string.raise_parking_turn_system);
        }
        parkingList = addToSettingItem(parkingList, item_ParkingDirectionSystem);

        //雷达声音
//			 Object parking_RadarVol[][]=
//				 {{R.string.hw_gm_close , R.string.hw_gm_open }
//				 ,{"8a02AB00","8a02AB01"}};
//			 item_parking_RadarVol = initItem(item_parking_RadarVol , R.string.CarReadarVol,parking_RadarVol,
//						MyContants.SETTING_ITEM_TYPE_MULTI, Util.getData(data[2],0),
//						Util.getData(data[8], 5));
//			 mRadarVedioView.mRadarMute = Util.getData(data[8], 5);
//			 mRadarVedioView.mRadarMuteHave = Util.getData(data[2],0) == 1;
//			 if (mRadarVedioView.getShow()) {
//				 mRadarVedioView.RefreshUpdata();
//			 }
//			 parkingList=addToSettingItem(parkingList, item_parking_RadarVol);

        if (parkingmenu == null) {
            parkingmenu = new MenuItem();
        }
        parkingmenu.setMenuTitle(getStr(R.string.parkandmanoeuvring));
        parkingmenu.setSettingItem(parkingList);

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_L
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_H) {

        } else {
            allMenu = addToMenu(allMenu, parkingmenu);
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_22TCROSS) {
            if (othersettingList == null) {
                othersettingList = new ArrayList<ISettingItem>();
                othersettingMenu = new MenuItem();
                othersettingMenu.setMenuTitle(getStr(R.string.other_setting));
                othersettingMenu.setSettingItem(othersettingList);
            }
            if (item_beep == null) {
                item_beep = new SettingItem();
                Object[][] nObject =
                        {{R.string.OFF, R.string.ON,},
                                {"8a02ff00", "8a02ff01"}};
                item_beep.setItemDialogObject(nObject);
                item_beep.setItemTitleRid(R.string.beep);
                item_beep.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            }
            //othersettingList.clear();
            othersettingList = addToSettingItem(othersettingList, item_beep);
            allMenu = addToMenu(allMenu, othersettingMenu);
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void InitSetResetSetting() {
        //所有设置
        Object[][] all_setting =
                {{R.string.space}
                        , {"8a02C701"}};

        item_all_setting_reset = initItem(item_all_setting_reset, R.string.AllSetting, all_setting,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1, 0);
        //空调
        Object[][] air_setting_reset =
                {{R.string.space}
                        , {"8a02AA01"}};

        item_air_reset = initItem(item_air_reset, R.string.bnr_profile_climate, air_setting_reset,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1, 0);


        //驾驶员辅助系统
        Object[][] driver_Assustance_reset =
                {{R.string.space}
                        , {"8a02C101"}};
        item_driver_Assustance_reset = initItem(item_driver_Assustance_reset, R.string.DriverAssistance, driver_Assustance_reset,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1, 0);

        //驻车和调车
        Object[][] parking_and_Manoeurvring_reset =
                {{R.string.space}
                        , {"8a02C201"}};
        item_parking_and_Manoeurvring_reset = initItem(item_parking_and_Manoeurvring_reset, R.string.InTheCarAndShunting, parking_and_Manoeurvring_reset,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1, 0);
        //车灯
        Object[][] Light_reset =
                {{R.string.space}
                        , {"8a02C301"}};
        item_Light_reset = initItem(item_Light_reset, R.string.AutomativeLighting, Light_reset,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1, 0);
        //后视镜和刮水器
        Object[][] MirrorsAndWipers_reset =
                {{R.string.space}
                        , {"8a02C401"}};
        item_MirrorsAndWipers_reset = initItem(item_MirrorsAndWipers_reset, R.string.MirrWipReversed, MirrorsAndWipers_reset,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1, 0);

        //打开和关闭
        Object[][] OpenAndClose_reset =
                {{R.string.space}
                        , {"8a02C501"}};
        item_OpenAndClose_reset = initItem(item_OpenAndClose_reset, R.string.DoorAndWindowSwitch, OpenAndClose_reset,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1, 0);
        //多功能显示

        Object[][] MuitifunctionDisplay_reset =
                {{R.string.space}
                        , {"8a02C601"}};
        item_MuitifunctionDisplay_reset = initItem(item_MuitifunctionDisplay_reset, R.string.MultifunctionalDisplay, MuitifunctionDisplay_reset,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1, 0);
        //环境照明
        Object[][] env_lamp =
                {{R.string.space}
                        , {"8a02CF01"}};
        item_env_lamp = initItem(item_env_lamp, R.string.Environment_lighting, env_lamp,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1, 0);

        //座椅 恢复
        Object[][] seat_reset =
                {{R.string.space}
                        , {"8a02CE01"}};
        item_Seat_reset = initItem(item_Seat_reset, R.string.hw_gm_chair, seat_reset,
                MyContants.SETTING_ITEM_TYPE_SINGLE, 1, 0);

        if (resetListMenu == null) {
            resetListMenu = new ArrayList<ISettingItem>();
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_L
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_H) {

        } else {
            resetListMenu = addToSettingItem(resetListMenu, item_all_setting_reset);
            resetListMenu = addToSettingItem(resetListMenu, item_driver_Assustance_reset);
            resetListMenu = addToSettingItem(resetListMenu, item_parking_and_Manoeurvring_reset);
            resetListMenu = addToSettingItem(resetListMenu, item_Light_reset);
            resetListMenu = addToSettingItem(resetListMenu, item_MirrorsAndWipers_reset);
            resetListMenu = addToSettingItem(resetListMenu, item_OpenAndClose_reset);
            resetListMenu = addToSettingItem(resetListMenu, item_MuitifunctionDisplay_reset);
            resetListMenu = addToSettingItem(resetListMenu, item_Seat_reset);
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_GOLF8
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_17PASSAT_B8
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_22Caddy
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_20TAYRON
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_22TCROSS) {
                resetListMenu = addToSettingItem(resetListMenu, item_air_reset);
                resetListMenu = addToSettingItem(resetListMenu, item_env_lamp);
            }
        }

        if (resetmenuMeter == null) {
            resetmenuMeter = new MenuItem();
        }

        resetmenuMeter.setMenuTitle(getStr(R.string.Restorefactorysettings));
        resetmenuMeter.setSettingItem(resetListMenu);
        if (allMenu == null) {
            allMenu = new ArrayList<IMenuItem>();
        }
        allMenu = addToMenu(allMenu, resetmenuMeter);

    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitleRid() == R.string.ResetSincetartdrivingData) {
            item_dispaly_resetSince.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitleRid() == R.string.ResetSinceLongtermdrivingdata) {
            item_dispaly_reseLong.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitleRid() == R.string.raise_vw_wiper_in_fix) {
            item_wiper_in_fix.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitleRid() == R.string.env_light_cartype) {
            item_light_cartype.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitleRid() == R.string.beep) {
            item_beep.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitleRid() == R.string.InteriorAmbientLighting) {
            item_light_AmbientLightingColor.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }

    private ISettingItem initItem(ISettingItem settingItem, int itemTitle, Object[][] settings, int dialogtype, int have
            , int curValue) {
        if (settingItem == null) {
            settingItem = new SettingItem();
            settingItem.setItemTitleRid(itemTitle);
            settingItem.setItemType(dialogtype);
            settingItem.setItemDialogObject(settings);
        }
        settingItem.setVisible(have == 1 ? true : false);
        settingItem.setItemIndex(curValue);
        return settingItem;
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadOutDoorTemp(byte[] pData, int size) {
        mCanbusData.m_UnitTemp = (byte) Util.getData(pData[2], 0, 0);
        mCanbusData.m_EnvirmentTempeture = (short) Util.MakeWord(pData[3],
                pData[4]);
        if (mCanbusData.m_EnvirmentTempeture >= -580
                && mCanbusData.m_EnvirmentTempeture <= 1710) {
            if (mCanbusData.m_UnitTemp == 0) {
                float ftemp = (float) (mCanbusData.m_EnvirmentTempeture / 10.0);
                mCanbusData.outdoortemp = String.valueOf(ftemp)
                        + mServiceContext.getString(R.string.Centigrade);
            } else {
                mCanbusData.outdoortemp = String
                        .valueOf((int) (mCanbusData.m_EnvirmentTempeture / 10))
                        + mServiceContext.getString(R.string.Fahrenheit);
            }
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, 0);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadBackLight(byte[] pData, int size) {
        // TODO Auto-generated method stub
        float light = ((float) 100 / (float) 0XFF) * Util.get1byteToShort(pData[2]);
        if (light >= 0 && light <= 100) {
            Log.i(TAG, "light " + light);
            handleCanIlluminPWM((int) light);
        }
    }


    private void dealTpmsWarn(int err_flag, byte warn, int index) {
        String msg = "";
        if (err_flag == 1) {
            msg = msg + getStr(R.string.hw_tire_bar_err) + '\n';
        }

        if (warn == 0x02 && err_flag == 1) {
            msg = msg + getStr(R.string.FordWarning8_6) + '\n';
        }
        if (warn == 0x03 && err_flag == 1) {
            msg = msg + getStr(R.string.hw_tire_bar_low) + '\n';
        }
        if (warn == 0x04 && err_flag == 1) {
            msg = msg + getStr(R.string.raise_vw_tpms_lost) + '\n';
        }

        tpmsList.get(index).setTyrePressMsg(msg);
        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);
    }

    /**
     * @param pData
     * @param size
     */
    float barTemp;
    int tempTemp;
    int unit_tpms = 0;

    private void ReadTpmsInfo(byte[] pData, int size) {
        //左前胎压处理
        unit_tpms = Util.getData(pData[2], 0, 1);

        if (Util.getData(pData[2], 7) == 0) {
            return;
        }


        tpmsList.clear();
        //String pressMsg = "";
        //Log.i(TAG, ""+dealTheBar(pData[6])+" bar");
        front_left_tpms = dealTheBar(pData[3], front_left_tpms);
        //front_left_tpms.setPressureStr(dealTheBar(pData[3])+" bar");
        //	front_left_tpms.setTempStr(dealTheTemp(pData[2])+"℃");
        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        //front_left_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(front_left_tpms);

        //pressMsg = "";
        front_right_tpms = dealTheBar(pData[4], front_right_tpms);
        //	front_right_tpms.setTempStr(dealTheTemp(pData[3])+"℃");
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        //front_right_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(front_right_tpms);

        //pressMsg = "";
        rear_left_tpms = dealTheBar(pData[5], rear_left_tpms);
        //	rear_left_tpms.setTempStr(dealTheTemp(pData[4])+"℃");
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        //rear_left_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(rear_left_tpms);

        //pressMsg = "";
        rear_right_tpms = dealTheBar(pData[6], rear_right_tpms);
        //rear_right_tpms.setTempStr(dealTheTemp(pData[5])+"℃");
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        //rear_right_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(rear_right_tpms);

        //pressMsg = "";
        bk_tpms.setPressureStr("_._");
        bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
        //bk_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(bk_tpms);

        try {
            dealTpmsWarn(Util.getData(pData[11], 0, 0), pData[3], MyContants.TYRE_FRONT_LEFT);
            dealTpmsWarn(Util.getData(pData[11], 1, 1), pData[3], MyContants.TYRE_FRONT_RIGHT);
            dealTpmsWarn(Util.getData(pData[11], 2, 2), pData[3], MyContants.TYRE_REAR_LEFT);
            dealTpmsWarn(Util.getData(pData[11], 3, 3), pData[3], MyContants.TYRE_REAR_RIGHT);
        } catch (Exception e) {
            // TODO: handle exception
        }

        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);

    }

    private ITpms dealTheBar(byte pData, ITpms tpms) {
        float value = 0;
        if (unit_tpms == 0) {
            value = Util.floatCutOne((float) ((float) Util.get1byteToShort(pData) / 10f));
            tpms.setPressureStr(value + "bar");
        } else if (unit_tpms == 1) {
            value = Util.floatCutOne((float) ((float) Util.get1byteToShort(pData) / 2f));
            tpms.setPressureStr(value + "psi");
        } else if (unit_tpms == 2) {
            value = Util.floatCutOne((float) ((float) Util.get1byteToShort(pData) * 10f));
            tpms.setPressureStr(value + "kPa");
        }

        return tpms;
    }


    private void ReadLeftAndRightRadarInfo(byte[] pData, int size) {

        if (Util.get1byteToShort(pData[2]) == 255) {
            pData[2] = 0;
        }
        if (Util.get1byteToShort(pData[3]) == 255) {
            pData[3] = 0;
        }
        if (Util.get1byteToShort(pData[4]) == 255) {
            pData[4] = 0;
        }
        if (Util.get1byteToShort(pData[5]) == 255) {
            pData[5] = 0;
        }

        dealRadarDistance(Util.get1byteToShort(pData[2]), 0x5a, 7);
        if (pData[0] == (byte) 0x11) {
            mRadarView.mFrontLeftWide = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x5a, 6);
            mRadarView.mFrontLeftMidWide = dealRadarDistance(Util.get1byteToShort(pData[3]), 0x5a, 6);
            mRadarView.mRearLeftMidWide = dealRadarDistance(Util.get1byteToShort(pData[4]), 0x5a, 6);
            mRadarView.mRearLeftWide = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x5a, 6);

            mRadarVedioView.mFrontLeftWide = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x5a, 6);
            mRadarVedioView.mFrontLeftMidWide = dealRadarDistance(Util.get1byteToShort(pData[3]), 0x5a, 6);
            mRadarVedioView.mRearLeftMidWide = dealRadarDistance(Util.get1byteToShort(pData[4]), 0x5a, 6);
            mRadarVedioView.mRearLeftWide = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x5a, 6);

        }
        if (pData[0] == (byte) 0x12) {
            mRadarView.mFrontRightWide = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x5a, 6);
            mRadarView.mFrontRightMidWide = dealRadarDistance(Util.get1byteToShort(pData[3]), 0x5a, 6);
            mRadarView.mRearRightMidWide = dealRadarDistance(Util.get1byteToShort(pData[4]), 0x5a, 6);
            mRadarView.mRearRightWide = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x5a, 6);

            mRadarVedioView.mFrontRightWide = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x5a, 6);
            mRadarVedioView.mFrontRightMidWide = dealRadarDistance(Util.get1byteToShort(pData[3]), 0x5a, 6);
            mRadarVedioView.mRearRightMidWide = dealRadarDistance(Util.get1byteToShort(pData[4]), 0x5a, 6);
            mRadarVedioView.mRearRightWide = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x5a, 6);

        }

        if (mbackCarStatus == START || mCanbusData.getHaveRadar() == 1) {
            if (mRadarVedioView.getShow()
                    || mRadarView.getShow()) {// //更新
                mRadarVedioView.RefreshUpdata();
                mRadarView.RefreshUpdata();
            }
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_TIGUAN_L_360
                && park_flag == 1 && video_mode == 7) {
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
    }

    /**
     * '
     *
     * @param distance 实际距离
     * @param max      距离最大值
     * @param level    转换的级数
     * @return
     */
    private int dealRadarDistance(int distance, int max, int level) {
        Log.i(TAG, "radar " + distance);
        if (distance == -1
                || distance > max) {
            return 0;
        }
        Log.i(TAG, "radar " + distance);
        int base = max / level;
        //Log.i(TAG, "base "+base);
        int real = distance / base;
        if (real == 0) {  //0 为最近
            real = 1;
        } else if (real > level) {  //超出则不显示
            real = 0;
        }
        //	Log.i(TAG, "real radar "+real);
        return real;
    }

    private void ReadRearFrontRadarInfo(byte[] pData, int size) {
        if (pData[0] == (byte) 0x04) {
            mRadarView.mRearLeft = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x3c, 7);
            mRadarView.mRearMidLeft = dealRadarDistance(Util.get1byteToShort(pData[3]), 0xA5, 8);
            Log.i(TAG, "mRadarView.mRearMidLeft  " + mRadarView.mRearMidLeft);

            mRadarView.mRearMidRight = dealRadarDistance(Util.get1byteToShort(pData[4]), 0xA5, 8);
            mRadarView.mRearRight = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x3c, 7);

            mRadarVedioView.mRearLeft = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x3c, 7);
            mRadarVedioView.mRearMidLeft = dealRadarDistance(Util.get1byteToShort(pData[3]), 0xA5, 8);
            mRadarVedioView.mRearMidRight = dealRadarDistance(Util.get1byteToShort(pData[4]), 0xA5, 8);
            mRadarVedioView.mRearRight = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x3c, 7);
        }

        if (pData[0] == 0x05) {
            mRadarView.mFrontLeft = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x3c, 7);
            mRadarView.mFrontMidLeft = dealRadarDistance(Util.get1byteToShort(pData[3]), 0x78, 8);
            mRadarView.mFrontMidRight = dealRadarDistance(Util.get1byteToShort(pData[4]), 0x78, 8);
            mRadarView.mFrontRight = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x3c, 7);

            mRadarVedioView.mFrontLeft = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x3c, 7);
            mRadarVedioView.mFrontMidLeft = dealRadarDistance(Util.get1byteToShort(pData[3]), 0x78, 8);
            mRadarVedioView.mFrontMidRight = dealRadarDistance(Util.get1byteToShort(pData[4]), 0x78, 8);
            mRadarVedioView.mFrontRight = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x3c, 7);
        }
        if (mbackCarStatus == START || mCanbusData.getHaveRadar() == 1) {
            if (mRadarVedioView.getShow()
                    || mRadarView.getShow()) {// //更新
                Log.i(TAG, "update radar");
                mRadarVedioView.RefreshUpdata();
                mRadarView.RefreshUpdata();
            }
        }
    }

    int old_outdoor_data = 0;
    int temp_unit = 0;
    float step = 0.5f;

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 7, 7));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }

        if (Util.getData(pData[6], 5, 5) == 1) {
            air_obj.cycleMode(3);
        }
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.maxFront(Util.getData(pData[2], 1, 1));
        air_obj.setRearLock(Util.getData(pData[2], 0));

//		air_obj.frontDisFog(Util.getData(pData[6], 7, 7));
        air_obj.rearDisFog(Util.getData(pData[6], 6, 6));
        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));

        air_obj.setAutoLevel(Util.getData(pData[8], 0, 1) + 1);

//		if(itemAutomaticSupplementaryHeater != null){
//			itemAutomaticSupplementaryHeater.setItemIndex(Util.getData(pData[7],3));
//		}
//		if(itemPurified != null){
//			itemPurified.setItemIndex(Util.getData(pData[6],2));
//		}
//		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
//		NotifyUI(mCanbusData,0);

        if (Util.getData(pData[6], 3, 3) == 1) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }
//		air_obj.setEcon(Util.getData(pData[6], 4, 4));

        air_obj.leftChairHeat(Util.getData(pData[7], 4, 6));
        air_obj.rightChairHeat(Util.getData(pData[7], 0, 2));
//		//自动辅助加热器开关
//		air_obj.setHeat(Util.getData(pData[7], 3));

//		air_obj.leftChairWind(Util.getData(pData[8], 6,7));
//		air_obj.rightChairWind(Util.getData(pData[8], 4,5));

        temp_unit = Util.getData(pData[6], 0, 0); //0 摄氏度 1 华氏度
        if (temp_unit == 1) {
            step = 1.0f;
        } else {
            step = 0.5f;
        }

        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LOW");
            air_obj.setLeftTempValue(0x00);
        } else if ((pData[4] & 0xFF) == 0x1F) {
            air_obj.setLeftTemp("HI");
            air_obj.setLeftTempValue(0x1f);
        } else {
            air_obj.setLeftTempValue(pData[4]&0xff);
            if (temp_unit == 1) {
                float temp = 60 + Util.get1byteToShort(pData[4] - 1) * step;
                air_obj.setLeftTemp("" + temp + "℉");
            } else {
                float temp = 16 + Util.get1byteToShort(pData[4] - 1) * step;
                air_obj.setLeftTemp("" + temp + "℃");
            }
        }

        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LOW");
            air_obj.setRightTempValue(0x00);
        } else if ((pData[5] & 0xFF) == 0x1F) {
            air_obj.setRightTemp("HI");
            air_obj.setRightTempValue(0x1f);
        } else {
            air_obj.setRightTempValue(pData[5]&0xff);
            if (temp_unit == 1) {
                float temp = 60 + Util.get1byteToShort(pData[5] - 1) * step;
                air_obj.setRightTemp("" + temp + "℉");
            } else {
                float temp = 16 + Util.get1byteToShort(pData[5] - 1) * step;
                air_obj.setRightTemp("" + temp + "℃");
            }
        }

        if (Util.isPort()) {
            if ((air_obj.getPowerFlag() == 1
                    || air_obj.getWind_level() >= 0)
                    && CanApp.air_show) {
                if (mAirView_rear.getShow()) {
                    mAirView_rear.HideMsg();
                }
                mAirView.mIsRearUpdate = false;
                mAirView.Refresh();

            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        } else {
            if ((air_obj.getPowerFlag() == 1
                    || air_obj.getWind_level() > 0)
                    && CanApp.air_show) {
                if (mAirView_rear.getShow()) {
                    mAirView_rear.HideMsg();
                }
                mAirView.mIsRearUpdate = false;
                mAirView.Refresh();

            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }
    }

    private void ReadAirInfo_Rear(byte[] pData, int size) {
        air_obj_rear.setEcon(0);
        air_obj_rear.rearDisFog(0);

        air_obj_rear.steerChairHeat(Util.getData(pData[2], 5));
        air_obj_rear.setHeatSteer(Util.getData(pData[2], 4));

        air_obj_rear.airPower(Util.getData(pData[4], 7, 7));
//		air_obj.AC(Util.getData(pData[2],6,6));
        air_obj_rear.autoMode(Util.getData(pData[4], 3, 3));

        air_obj_rear.windMode(dealWindMode(Util.getData(pData[5], 5, 7)));
        air_obj_rear.windLevelMax(7);
        air_obj_rear.windLevel(Util.getData(pData[5], 0, 3));
        air_obj_rear.leftChairHeat(Util.getData(pData[6], 4, 6));
        air_obj_rear.rightChairHeat(Util.getData(pData[6], 0, 2));

//		temp_unit=Util.getData(pData[6], 0, 0); //0 摄氏度 1 华氏度
        if (temp_unit == 1) {
            step = 1.0f;
        } else {
            step = 0.5f;
        }
        if ((pData[3] & 0xFF) == 0x00) {
            air_obj_rear.setLeftTemp("LOW");
            air_obj_rear.setLeftTempValue(0x00);
        } else if ((pData[3] & 0xFF) == 0x1F) {
            air_obj_rear.setLeftTemp("HI");
            air_obj_rear.setLeftTempValue(0x1f);
        } else {
            air_obj_rear.setLeftTempValue(pData[3]&0xff);
            if (temp_unit == 1) {
                float temp = 60 + Util.get1byteToShort(pData[3] - 1) * step;
                air_obj_rear.setLeftTemp(temp + "℉");
            } else {
                float temp = 16 + Util.get1byteToShort(pData[3] - 1) * step;
                air_obj_rear.setLeftTemp(temp + "℃");
            }
        }

        air_obj_rear.setRightTemp("REAR");

        if (CanApp.air_show && air_obj_rear.getWind_level() > 0) {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
            mAirView_rear.Refresh();
        } else {
            if (mAirView_rear.getShow()) {
                mAirView_rear.HideMsg();
            }
        }
    }


    /**
     * 0到54 范围
     * -1 右
     * 1 左
     *
     * @param pData
     */
    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 1;
        int tmpdata = Util.get2byteToInt(pData[4], pData[3]);

        if (Util.getData(pData[2], 0) == 0) {
            direction = -1;
            eps = (tmpdata * 54) / 540;
        } else {
            direction = 1;
            eps = (tmpdata * 54) / 540;
        }

        if (eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    //车门数据有变化才刷新
    int old_door_data;
    int old_backcar;
    int gear_mode = 0;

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

        gear_mode = Util.getData(pData[3], 0, 1);
        //mHandler.sendEmptyMessage(SHOW_LOG);

    }

    /**
     * @param pData
     * @param size
     */
    private void ReadKeyInfo(byte[] pData, int size) {
        if ((pData[2] & 0xff) == 0x11) {
            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_ADD);
        } else if ((pData[2] & 0xff) == 0x12) {
            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_DEC);
        } else if ((pData[2] & 0xff) == 0x13) {
            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_SEEK_UP);
        } else if ((pData[2] & 0xff) == 0x14) {
            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_SEEK_DOWN);
        } else {
            release_type = 1;
            if ((pData[3] & 0xff) == 1) {
                press_type = 1;
                handleSWCPress(pData);
            } else if ((pData[3] & 0xff) == 2) {
                handleSWCContinuePress();
            } else {
                handleSWCRelease(mCurrentSWCKeyCode);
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

    /**
     * @param pData
     * @param size
     */
    String strCanVersion = "";

    private void ReadVersionInfo(byte[] pData, int size) {
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {
            isoString = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        strCanVersion = isoString;
        mCanbusData.CanVersion = strCanVersion + "  " + strPM25;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }


    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        byte[] mediaArr = new byte[0x0A];
        mediaArr[0] = (byte) 0x82;
        mediaArr[1] = (byte) 0x08;
        mediaArr[2] = (byte) 0x08;
        mediaArr[3] = (byte) 0x11;

        mediaArr[4] = Util.LoByte((char) mTotleIndex);
        mediaArr[5] = Util.HiByte((char) mTotleIndex);
        mediaArr[6] = Util.LoByte((char) mCurrentIndex);
        mediaArr[7] = Util.HiByte((char) mCurrentIndex);
        mediaArr[8] = (byte) mMinute;
        mediaArr[9] = (byte) mSecond;
        sendCmdToCan(mediaArr, mediaArr.length);
        mediaArr = null;

        if (mTitle != null) {
            if (mTitle.length() > 20) {
                mTitle = mTitle.substring(0, 19) + "...";
            }
        }
        int length_title = 0;
        try {
            length_title = mTitle.getBytes("US-ASCII").length;

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        byte[] title_arr = new byte[length_title + 3];
        for (int index = 0; index < title_arr.length; index++) {
            title_arr[index] = (byte) 0x00;
        }
        title_arr[0] = (byte) 0x84;
        title_arr[1] = (byte) (length_title + 1);
        title_arr[2] = 0x01;
        sendSrcCmdByCharSet(title_arr, mTitle, 3, "US-ASCII");
        title_arr = null;

        int len_alblum = 0;
        if (mAlbum != null) {
            if (mAlbum.length() > 20) {
                mAlbum = mAlbum.substring(0, 19) + "...";
            }
        }
        try {
            len_alblum = mAlbum.getBytes("US-ASCII").length;

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        byte[] mAlbumArr = new byte[len_alblum + 3];
        for (int index = 0; index < mAlbumArr.length; index++) {
            mAlbumArr[index] = (byte) 0x00;
        }
        mAlbumArr[0] = (byte) 0x85;
        mAlbumArr[1] = (byte) (len_alblum + 1);
        mAlbumArr[2] = 0x01;
        sendSrcCmdByCharSet(mAlbumArr, mAlbum, 3, "US-ASCII");
        mAlbumArr = null;

        int len_atist = 0;
        if (mArtist != null) {
            if (mArtist.length() > 20) {
                mArtist = mArtist.substring(0, 19) + "...";
            }
        }
        try {
            len_atist = mArtist.getBytes("US-ASCII").length;

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        byte[] mArtistArr = new byte[len_atist + 3];
        for (int index = 0; index < mArtistArr.length; index++) {
            mArtistArr[index] = (byte) 0x00;
        }
        mArtistArr[0] = (byte) 0x86;
        mArtistArr[1] = (byte) (len_atist + 1);
        mArtistArr[2] = 0x01;
        sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "US-ASCII");
        mArtistArr = null;

    }

    /**
     * @param srcCmd 所有数据
     * @param cmd    真实数据字符串
     * @param offset
     */
    @Override
    public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd, int offset, String charSet) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
            //Log.i(TAG, "cmd str "+cmd);
            try {
                tem = new byte[cmd.getBytes(charSet).length];
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes(charSet);
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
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

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);

        switch (curMode) {
            case AppMode.TUNER:
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                break;
            case AppMode.AUX:
                //sendStringCmd("820103");
                sendStringCmd("82080730000000000000");
                break;
            case AppMode.BTA2DP:
                //sendStringCmd("820106");
                //sendStringCmd("C0020B40");
                break;
        }
        if (curMode != AppMode.TUNER
                && curMode != AppMode.MUSIC
                && curMode != AppMode.VIDEO
                && curMode != AppMode.AUX
                && curMode != AppMode.BTA2DP) {
            //sendStringCmd("C0080000000000000000");
        }
    }


    @Override
    public boolean RadioInfo() {
        byte[] radioArr = new byte[0x0A];
        radioArr[0] = (byte) 0x82;
        radioArr[1] = 0x08;
        radioArr[2] = 0x01;
        radioArr[3] = 0x01;
        radioArr[4] = 0x00;
        //RadioInfoData.RadioInfo_Freq=RadioInfoData.RadioInfo_Freq/10;
        Log.i(TAG, "RadioInfoData.RadioInfo_Freq " + RadioInfoData.RadioInfo_Freq);


        if (RadioInfoData.RadioInfo_band < 3) //fm
        {
            radioArr[4] = 0x00;
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);

        } else { //am
            radioArr[4] = 0x10;
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
        }

        radioArr[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
        radioArr[8] = 0x00;
        radioArr[9] = 0x00;
        Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

        sendCmdToCan(radioArr, radioArr.length);
        radioArr = null;
//
        return false;

    }

    @Override
    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        int int_mute = 0;
        if (isMute) {
            int_mute = 1;
        } else {
            int_mute = 0;
        }
        byte[] volumeArr = new byte[3];
        volumeArr[0] = (byte) 0x87;
        volumeArr[1] = 0x01;
        volumeArr[2] = (byte) (int_mute << 7 | vol);
        sendCmdToCan(volumeArr, volumeArr.length);
        volumeArr = null;
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    public void handlePannelPress(byte[] pData) {
        if (mCurrentSWCKeyCode != 0
                || mbSWCLongPress == true) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (pData[2] & 0xff) {
            case 0x01:
                mCurrentSWCKeyCode = K_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                mCurrentSWCKeyCode = K_EQ;
                break;
            case 0x06:
                mCurrentSWCKeyCode = K_MUTE;
                break;
            case 0x21:
                goToOffset(pData[3] & 0xff, K_VOLUME_INC);
                break;
            case 0x22:
                goToOffset(pData[3] & 0xff, K_VOLUME_DEC);
                break;
            case 0x29:
                mCurrentSWCKeyCode = K_PREV;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x30:
                mCurrentSWCKeyCode = K_NEXT;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x35:
                mCurrentSWCKeyCode = K_SETUP;
                break;
            case 0x36:
                mCurrentSWCKeyCode = K_NAVI;
                break;
            case 0x37:
                mCurrentSWCKeyCode = K_MUSIC;
                break;
            case 0x38:
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x39:
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x40:
                break;
            case 0x41:
                break;
            case 0x42:
                break;
            case 0x43:
                goToOffset(pData[3], K_SCROLL_R);
                break;
            case 0x44:
                goToOffset(pData[3], K_SCROLL_L);
                break;
            case 0x45:
                mCurrentSWCKeyCode = K_BT;
                break;
            case 0x46:
                mCurrentSWCKeyCode = K_HOME;
                break;
            case 0x47:
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }

    }

    @Override
    public void goToOffset(int counter, int keyCode) {
        Log.i(TAG, "offset " + counter + "  keycode " + keyCode);
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    public void handleSWCPress(byte[] pData) {
        if (mCurrentSWCKeyCode != 0
                || mbSWCLongPress == true) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (pData[2]) {
            case 0x01:
                mCurrentSWCKeyCode = K_VOLUME_INC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                mCurrentSWCKeyCode = K_VOLUME_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:
            case 0x0B://DOWN
            case 0x0E:
                mCurrentSWCKeyCode = K_NEXT;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
            case 0x0A://UP
            case 0x0F:
                mCurrentSWCKeyCode = K_PREV;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05:
                mCurrentSWCKeyCode = K_SOURCE;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = K_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = K_BT;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0X09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x10:
                mCurrentSWCKeyCode = K_BACK;
                break;
            case 0x15:
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x16:
                mCurrentSWCKeyCode = K_NAVI;
                break;
            case 0x17:
                mCurrentSWCKeyCode = K_MUSIC;
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }

    }

    /**
     * 按下的方控和释放的方控类型 不一致 则return。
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
    public void handleSWCLongPress() {
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mbSWCLongPress = true;
        switch (mCurrentSWCKeyCode) {
            case K_VOLUME_INC:
                PerformSWCKey(K_VOLUME_INC);
                break;
            case K_VOLUME_DEC:
                PerformSWCKey(K_VOLUME_DEC);
                break;
            case K_PREV:
                PerformSWCKey(K_PREV, KEY_LONG_PRESS);
                break;
            case K_NEXT:
                PerformSWCKey(K_NEXT, KEY_LONG_PRESS);
                break;
            case K_STEP_BACKWARD:
                PerformSWCKey(K_PREV, KEY_LONG_PRESS);
                break;
            case K_STEP_FORWARD:
                PerformSWCKey(K_NEXT, KEY_LONG_PRESS);
                break;
            case K_POWER:// Power键
                PerformSWCKey(K_POWER, KEY_LONG_PRESS);
                break;
            case K_BT:// 长按为挂电话
                PerformSWCKey(K_HANGDOWN);
                break;
            case K_SOURCE://
                PerformSWCKey(K_SETUP, KEY_LONG_PRESS);
                break;
            default:
                break;
        }
    }

    @Override
    public void BtInfo(int id) {
        // TODO Auto-generated method stub
        super.BtInfo(id);


        sendCallStatus(id);
        switch (id) {
//            case 0x04://Call Status
//                //计算通话时间0xC7
//                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL && !flagIncall) {
//                    Thread t1 = new IncallTimerThread();
//                    flagIncall = true;
//                    t1.start();
//                }
//                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE && flagIncall) {
//                    flagIncall = false;
//                }
//                break;
            case 0x05:// phone name
            {
                String bt_phone_name = BTinfo.mPhoneName;
                if (BTinfo.mPhoneName == null) {
                    bt_phone_name = "";
                }
                if (bt_phone_name != null) {
                    if (bt_phone_name.length() > 14) {
                        bt_phone_name = bt_phone_name.substring(0, 13) + "...";
                    }
                }
                int length_title = 0;
                try {
                    if (bt_phone_name.length() > 0) {
                        length_title = bt_phone_name.getBytes("ISO-8859-1").length;
                        byte[] title_arr = new byte[length_title + 4];
                        for (int index = 0; index < title_arr.length; index++) {
                            title_arr[index] = (byte) 0x00;
                        }
                        title_arr[0] = (byte) 0x89;
                        title_arr[1] = (byte) (length_title + 2);
                        title_arr[2] = 0x01;
                        title_arr[3] = 0x01;
                        sendSrcCmdByCharSet(title_arr, bt_phone_name, 4, "ISO-8859-1");
                        title_arr = null;
                    }
                } catch (UnsupportedEncodingException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }

            }
            break;
            case 0x06: {// number and name
                Log.i(TAG, "bt user " + BTinfo.mBTCALLUser);
                //  mHandler.sendEmptyMessage(TOAST_MSG);

                String bt_phone_user = BTinfo.mBTCALLUser;
                if (BTinfo.mBTCALLUser == null) {
                    bt_phone_user = "     ";

                }
                if (bt_phone_user.length() > 0) {
                    if (bt_phone_user != null) {
                        if (bt_phone_user.length() > 14) {
                            bt_phone_user = bt_phone_user.substring(0, 13) + "...";
                        }
                    }
                    int length_user = 0;
                    try {
                        length_user = bt_phone_user.getBytes("UTF-16BE").length;
                        byte[] user_arr = new byte[length_user + 4];
                        for (int index = 0; index < user_arr.length; index++) {
                            user_arr[index] = (byte) 0x00;
                        }
                        user_arr[0] = (byte) 0x89;
                        user_arr[1] = (byte) (length_user + 2);
                        user_arr[2] = 0x02;
                        user_arr[3] = 0x01;
                        sendSrcCmdByCharSet(user_arr, bt_phone_user, 4, "ISO-8859-1");
                        user_arr = null;

                    } catch (UnsupportedEncodingException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }

            {
                Log.i(TAG, "bt user " + BTinfo.mBTCALLUser);
                String bt_phone_num = BTinfo.mBTCALLNumber;
                if (BTinfo.mBTCALLNumber == null) {
                    bt_phone_num = "";
                }
                if (bt_phone_num.length() > 0) {
                    if (bt_phone_num != null) {
                        if (bt_phone_num.length() > 14) {
                            bt_phone_num = bt_phone_num.substring(0, 13) + "...";
                        }
                    }
                    int length_num = 0;
                    try {
                        length_num = bt_phone_num.getBytes("ISO-8859-1").length;
                        byte[] num_arr = new byte[length_num + 4];
                        for (int index = 0; index < num_arr.length; index++) {
                            num_arr[index] = (byte) 0x00;
                        }
                        num_arr[0] = (byte) 0x89;
                        num_arr[1] = (byte) (length_num + 2);
                        num_arr[2] = 0x03;
                        num_arr[3] = 0x01;
                        sendSrcCmdByCharSet(num_arr, bt_phone_num, 4, "ISO-8859-1");
                        num_arr = null;
                    } catch (UnsupportedEncodingException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }

            break;
            default:
                break;
        }
    }

    int isbtCall = BTinfo2.CALL_STATE_FREE;

    public void sendCallStatus(int id) {
        byte[] pData = new byte[4];
        pData[0] = (byte) 0x88;
        pData[1] = 0x02;

        if (BTinfo2.bt_signal != -1) {
            pData[2] = (byte) (BTinfo2.bt_signal % 6 << 4);
        } else {
            pData[2] = 0;
        }
        if (BTinfo2.bt_battery != -1) {
            pData[2] = (byte) ((byte) (BTinfo2.bt_battery % 5) | pData[2]);
        }
        if (BTinfo2.bt_mic == 0) {
            pData[3] = 1 << 5;
        }

        if (id == BTinfo2.BT_INFO) {
            Log.i(TAG, "BTinfo2.BT_INFO " + BTinfo2.bt_status);
            isbtCall = BTinfo2.CALL_STATE_INCALL;
            if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                pData[3] |= 0x04;
            } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
                pData[3] |= 0x02;
            } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                pData[3] = 0x00;
            } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                pData[3] |= 0x01;
            }
            pData[3] = (byte) (1 << 4 | pData[3]);
            sendCmdToCan(pData, 4);
        }
        if (id == BTinfo2.BT_CONNECT) {
            Log.i(TAG, "BTinfo2.BT_CONNECT " + BTinfo.state);
            if (BTinfo.state == BTinfo2.BT_CONNECT_DISCONNECT) { //disconnect
                pData[3] |= 0x06;
                pData[3] = (byte) (0xEF & pData[3]);
                sendCmdToCan(pData, 4);
            } else if (BTinfo.state == BTinfo2.BT_CONNECT_CONNECTED) { //connected
                pData[3] = 0x00;
                pData[3] = (byte) (1 << 4 | pData[3]);
                sendCmdToCan(pData, 4);
            }
        }

    }

    //通话时间计算线程
    private long incallSecond = 0;
    private boolean flagIncall = false;

//    private class IncallTimerThread extends Thread {
//        @Override
//        public void run() {
//            super.run();
//            while (flagIncall) {
//                incallSecond++;
//                sendIncallTime();
//                try {
//                    Thread.sleep(1000);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//            }
//            incallSecond = 0;
//            sendIncallTime();
//        }
//    }
//
//    private void sendIncallTime() {
//        byte[] data = new byte[5];
//        data[0] = (byte) 0xC7;
//        data[1] = 0x03;
//        data[2] = (byte) (incallSecond / 3600);
//        data[3] = (byte) ((incallSecond % 3600) / 60);
//        data[4] = (byte) (incallSecond % 60);
//        sendCmdToCan(data, data.length);
//    }


    int toast_int = 0;
    private ImageButton imgv = null;
    private View layout_360_ctrl = null;
    private boolean click_video_ctrl;

    class ChangAnRadarOnClick implements RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub
            switch (v.getId()) {

                case R.id.backcar_button1:
                    sendStringCmd("8F0601");
                    click_video_ctrl = true;
                    break;
                case R.id.backcar_button2:
                    sendStringCmd("8F0602");
                    click_video_ctrl = true;
                    break;
                case R.id.backcar_button3:
                    sendStringCmd("8F0607");
                    click_video_ctrl = true;
                    break;
                case R.id.backcar_button4:
                    sendStringCmd("8F0608");
                    click_video_ctrl = true;
                    break;
                default:
                    break;
            }
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        if (AccOn == 1) {
            sendTimeInfo();

        }
    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        sendTimeInfo();
    }

    Time time = null;
    int old_minute = -1;
    GregorianCalendar ca = null;
    Calendar calendar = Calendar.getInstance();

    private void sendTimeInfo() {
        ContentResolver cv = null;
        String strTimeFormat = null;
        cv = CanApp.GetInstance().getContentResolver();
        strTimeFormat = android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);
        int timeFormat = 0;
        if (strTimeFormat != null && strTimeFormat.equals("24")) {
            timeFormat = 0x00;
        } else {
            timeFormat = 1;
        }
        if (time == null) {
            time = new Time();
            ca = new GregorianCalendar();
        }

        time.setToNow();
        byte[] srcCmd = new byte[9];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        calendar = Calendar.getInstance();
        srcCmd[0] = (byte) 0x8B;
        srcCmd[1] = (byte) 0x07;
        srcCmd[2] = (byte) (calendar.get(Calendar.YEAR) - 2000);
        srcCmd[3] = (byte) (calendar.get(Calendar.MONTH) + 1);
        srcCmd[4] = (byte) calendar.get(Calendar.DATE);
        srcCmd[5] = (byte) ((time.hour & 0x7F) | timeFormat << 7);
        srcCmd[6] = (byte) time.minute;
        srcCmd[7] = (byte) time.second;
        srcCmd[8] = (byte) 0;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    @Override
    public void handleSWCPress(int keycode) {
        // TODO Auto-generated method stub

    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }


    @Override
    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }

    @Override
    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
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


    @Override
    public void callBackOnClick(View v) {
        // TODO Auto-generated method stub

        super.callBackOnClick(v);

    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte[] cmd = new byte[4];
        cmd[0] = (byte) 0x8E;
        cmd[1] = 0x02;
        cmd[2] = (byte) 0x00;
        cmd[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getPowerFlag() == 0) {
                        sendStringCmd("8E020101");
                    } else {
                        sendStringCmd("8E020100");
                    }
                }
                break;
            case R.id.air_set_air_off_on_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj_rear.getPowerFlag() == 0) {
                        sendStringCmd("8E021101");
                    } else {
                        sendStringCmd("8E021100");
                    }
                }
                break;
            case R.id.air_set_auto_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj_rear.getAutoMode() == 0) {
                        sendStringCmd("8E021201");
                    } else {
                        sendStringCmd("8E021200");
                    }
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {

                    if (air_obj.getDual() == 0) {
                        sendStringCmd("8E020301");
                    } else {
                        sendStringCmd("8E020300");
                    }
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {

                } else if (event.getAction() == MotionEvent.ACTION_UP) {

                }
                break;
            case R.id.air_set_rear_lock:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getRearLock() == 0) {
                        sendStringCmd("8E020401");
                    } else {
                        sendStringCmd("8E020400");
                    }
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getCycleMode() == 1) {
                        sendStringCmd("8E020500");
                    } else {
                        sendStringCmd("8E020501");
                    }
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getACFlag() == 0) {
                        sendStringCmd("8E020201");
                    } else {
                        sendStringCmd("8E020200");
                    }
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN
                            || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
                            || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL
                            || air_obj.getWindMode() == MyContants.WM_PARALLEL) {
                        sendStringCmd("8E020600");
                    } else {
                        sendStringCmd("8E020601");
                    }
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN
                            || air_obj.getWindMode() == MyContants.WM_DOWN
                            || air_obj.getWindMode() == MyContants.WM_UP_DOWN
                            || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN) {
                        sendStringCmd("8E020700");
                    } else {
                        sendStringCmd("8E020701");
                    }
                }
                break;
            case R.id.air_set_wind_up:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getWindMode() == MyContants.WM_UP
                            || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
                            || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL
                            || air_obj.getWindMode() == MyContants.WM_UP_DOWN) {
                        sendStringCmd("8E020800");
                    } else {
                        sendStringCmd("8E020801");
                    }
                }
                break;
            case R.id.air_set_wind_palle_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj_rear.getWindMode() == MyContants.WM_PARALLEL_DOWN
                            || air_obj_rear.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
                            || air_obj_rear.getWindMode() == MyContants.WM_UP_PARALLEL
                            || air_obj_rear.getWindMode() == MyContants.WM_PARALLEL) {
                        sendStringCmd("8E021300");
                    } else {
                        sendStringCmd("8E021301");
                    }
                }
                break;
            case R.id.air_set_wind_down_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj_rear.getWindMode() == MyContants.WM_PARALLEL_DOWN
                            || air_obj_rear.getWindMode() == MyContants.WM_DOWN
                            || air_obj_rear.getWindMode() == MyContants.WM_UP_DOWN
                            || air_obj_rear.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN) {
                        sendStringCmd("8E021400");
                    } else {
                        sendStringCmd("8E021401");
                    }
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {

                } else if (event.getAction() == MotionEvent.ACTION_UP) {

                }
                break;
            case R.id.air_set_fan_add:

                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmd[2] = (byte) 0x0A;
                    if (air_obj.getWind_level() >= 7) {
                        cmd[3] = 0x07;
                    } else {
                        cmd[3] = (byte) (air_obj.getWind_level() + 1);
                    }
                    sendCmdToCan(cmd, cmd.length);
                }
                break;

            case R.id.air_set_fan_dec:

                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmd[2] = (byte) 0x0A;
                    if (air_obj.getWind_level() <= 0) {
                        cmd[3] = 0x00;
                    } else {
                        cmd[3] = (byte) (air_obj.getWind_level() - 1);
                    }
                    sendCmdToCan(cmd, cmd.length);
                }
                break;
            case R.id.air_set_fan_add_rear:

                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmd[2] = (byte) 0x15;
                    if (air_obj_rear.getWind_level() >= 7) {
                        cmd[3] = 0x07;
                    } else {
                        cmd[3] = (byte) (air_obj_rear.getWind_level() + 1);
                    }
                    sendCmdToCan(cmd, cmd.length);
                }
                break;

            case R.id.air_set_fan_dec_rear:

                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmd[2] = (byte) 0x15;
                    if (air_obj_rear.getWind_level() <= 0) {
                        cmd[3] = 0x00;
                    } else {
                        cmd[3] = (byte) (air_obj_rear.getWind_level() - 1);
                    }
                    sendCmdToCan(cmd, cmd.length);
                }
                break;
            case R.id.air_set_left_t_add:

                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmd[2] = (byte) 0x0B;
                    if (air_obj.getLeftTempValue() == 0) {
                        cmd[3] = 0x01;
                    } else if (air_obj.getLeftTempValue() == 0x1f){
                        cmd[3] = 0x1f;
                    }else if (air_obj.getLeftTempValue()<0x1C && air_obj.getLeftTempValue()>=0x01){
                        cmd[3] = (byte) (air_obj.getLeftTempValue()+1);
                    } else if (air_obj.getLeftTempValue() == 0x1c) {
                        cmd[3] = 0x1f;
                    }
                    sendCmdToCan(cmd, cmd.length);
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmd[2] = (byte) 0x0B;
                    if (air_obj.getLeftTempValue() == 0) {
                        cmd[3] = 0x00;
                    } else if (air_obj.getLeftTempValue() == 0x1f) {
                        cmd[3] = 0x1C;
                    } else if (air_obj.getLeftTempValue() > 0x01 && air_obj.getLeftTempValue() <= 0x1c) {
                        cmd[3] = (byte) (air_obj.getLeftTempValue() - 1);
                    } else if (air_obj.getLeftTempValue() == 0x01) {
                        cmd[3] = 0x00;
                    }
                    sendCmdToCan(cmd, cmd.length);
                }
                break;
            case R.id.air_set_right_t_add:

                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmd[2] = (byte) 0x0C;
                    if (air_obj.getRightTempValue() == 0) {
                        cmd[3] = 0x01;
                    } else if (air_obj.getRightTempValue() == 0x1f){
                        cmd[3] = 0x1f;
                    }else if (air_obj.getRightTempValue()<0x1C && air_obj.getRightTempValue()>=0x01){
                        cmd[3] = (byte) (air_obj.getRightTempValue()+1);
                    } else if (air_obj.getRightTempValue() == 0x1c) {
                        cmd[3] = 0x1f;
                    }
                    sendCmdToCan(cmd, cmd.length);
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmd[2] = (byte) 0x0C;
                    if (air_obj.getRightTempValue() == 0) {
                        cmd[3] = 0x00;
                    } else if (air_obj.getRightTempValue() == 0x1f) {
                        cmd[3] = 0x1C;
                    } else if (air_obj.getRightTempValue() > 0x01 && air_obj.getRightTempValue() <= 0x1c) {
                        cmd[3] = (byte) (air_obj.getRightTempValue() - 1);
                    } else if (air_obj.getRightTempValue() == 0x01) {
                        cmd[3] = 0x00;
                    }
                    sendCmdToCan(cmd, cmd.length);
                }
                break;
            case R.id.air_set_left_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmd[2] = (byte) 0x0D;
                    if (air_obj_rear.getLeftTempValue() == 0) {
                        cmd[3] = 0x01;
                    } else if (air_obj_rear.getLeftTempValue() == 0x1f){
                        cmd[3] = 0x1f;
                    }else if (air_obj_rear.getLeftTempValue()<0x1C && air_obj_rear.getLeftTempValue()>=0x01){
                        cmd[3] = (byte) (air_obj_rear.getLeftTempValue()+1);
                    } else if (air_obj_rear.getLeftTempValue() == 0x1c) {
                        cmd[3] = 0x1f;
                    }
                    sendCmdToCan(cmd, cmd.length);
                }
                break;
            case R.id.air_set_left_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmd[2] = (byte) 0x0D;
                    if (air_obj_rear.getLeftTempValue() == 0) {
                        cmd[3] = 0x00;
                    } else if (air_obj_rear.getLeftTempValue() == 0x1f) {
                        cmd[3] = 0x1C;
                    } else if (air_obj_rear.getLeftTempValue() > 0x01 && air_obj_rear.getLeftTempValue() <= 0x1c) {
                        cmd[3] = (byte) (air_obj_rear.getLeftTempValue() - 1);
                    } else if (air_obj_rear.getLeftTempValue() == 0x01) {
                        cmd[3] = 0x00;
                    }
                    sendCmdToCan(cmd, cmd.length);
                }
                break;
            case R.id.air_set_auto_level:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmd[2] = (byte) 0x09;
                    if (air_obj.getAutoLevel() == 1) {
                        cmd[3] = 0x01;
                    } else if (air_obj.getAutoLevel() == 2) {
                        cmd[3] = 0x02;
                    } else if (air_obj.getAutoLevel() == 3) {
                        cmd[3] = 0x00;
                    }
                    sendCmdToCan(cmd, cmd.length);
                }
                break;
            case R.id.air_set_steer_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getSteerChairHeat() == 0) {
                        sendStringCmd("8E021001");
                    } else {
                        sendStringCmd("8E021000");
                    }
                }
                break;
        }
//		if(event.getAction()!=MotionEvent.ACTION_MOVE)
//		{
//		sendCmdToCan(cmdByte,cmdByte.length);
//		cmdByte=null;
//		}

        return super.callBackOnTouch(v, event);
    }

    private void dialog(int textId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());

        builder.setPositiveButton(R.string.hw_gm_sure, new OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub


                dialog.dismiss();

            }
        });
        builder.setTitle(textId);
        builder.show();
    }

    /*81在case FRESH_ANGLE处等价处理
     */
    @Override
    public void RequestEvery200ms() {
        super.RequestEvery200ms();
    }

    private static final int DIALOG_SHOW = 1;
    private static final int DISMISS_ICON = 2;
    private static final int TOAST_MSG = 3;
    private static final int UPDATE_RADAR_UI = 4;
    //private static final int FRESH_ANGLE=5;
    private static final int CHECK_BACKCAR_STATUS = 6;
    private static final int STOP_BACK_CAR = 7;
    private static final int UPDATE_RADAR_MINI_VIEW = 8;
    private static final int REQUEST_REAR_RADA = 9;
    private static final int SHOW_RADAR_TIGUAN = 10;
    private static final int HIDE_RADAR_TIGUAN = 11;
    private static final int START_BACK_CAR = 13;
    private static final int SHOW_LOG = 12;

    // 0 front ;1 left;2 right ;3 right ,4 all 全视图的时候显示泊车。
    private int video_mode = -1;

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case CHECK_BACKCAR_STATUS:
                /**
                 * video mode 0 1 2 3 是前左右后视角 显示左边雷达，4 是泊车视角 需显示泊车雷达，7没有实际 需退出 。
                 */
                if (mRadarView == null || mRadarVedioView == null) {
                    return;
                }

                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_TIGUAN_L_360) {
                    //泊车泊车视角
                    if (video_mode == 4) {
                        Log.i(TAG, "park video view " + video_mode);
                        if (mbackCarStatus == STOP) {
                            handle360Video(true);
                            // flag_360 = true;
                        }

                        if (!mRadarView.getShow()) {
                            mRadarView.RefreshWithoutTimeout();
                        }
                        mRadarVedioView.SetRadarDisplay(2, true); //隐藏雷达，但支持触摸动作显示视角切换。
                        if (!mRadarVedioView.getShow()) {
                            mRadarVedioView.RefreshWithoutTimeout();
                        }
                        mRadarView.setCloseRadarVisible(false);
                        mRadarView.isManualClosed = false;
                    }

                    if (video_mode >= 0 && video_mode <= 3) { // 非泊车视角
                        Log.i(TAG, "normal video view H_Camera " + video_mode);
                        if (mbackCarStatus == STOP) {
                            Log.i(TAG, "normal video view mode--------- H_Camera");
                            handle360Video(true);
                            // flag_360 = true;
                        }

                        if (mRadarView.getShow()) {
                            mRadarView.HideMsg();
                        }
                        mRadarVedioView.SetRadarDisplay(0, true);
                        if (!mRadarVedioView.getShow()) {
                            mRadarVedioView.RefreshWithoutTimeout();
                        }
                        mRadarView.setCloseRadarVisible(false);
                        mRadarView.isManualClosed = false;
                    }

                    //雷达触发的 泊车状态 此时没全景图像
                    if (video_mode == 7 && park_flag == 1) {
                        Log.i(TAG, "park radar now");
                        if (mbackCarStatus == START) {
                            // flag_360=false;
                            handle360Video(false);
                        }

                        if (!mRadarView.getShow() && !mRadarView.isManualClosed) {
                            mRadarView.RefreshWithoutTimeout();
                        }

                        mRadarView.setCloseRadarVisible(true);
                    }


                    //非泊车、非倒车、则退出
                    if (park_flag == 0 && video_mode == 7) { //退出。
                        if (mRadarView.getShow()) {
                            mRadarView.HideMsg();
                        }
                        mRadarVedioView.SetRadarDisplay(2, true);
                        if (mRadarVedioView.getShow()) {
                            mRadarVedioView.HideMsg();
                        }

                        if (mbackCarStatus == START) {
                            //flag_360=false;
                            Log.i(TAG, "back car ing  need to exit");
                            handle360Video(false);
                        }
                    }
//                    Log.i(TAG,"park_flag ="+park_flag+" ;mbackCarStatus ="+mbackCarStatus+" ;video_mode "+video_mode
//                    +"reversing "+mCarStatus.getReversing());

                    mHandler.removeMessages(CHECK_BACKCAR_STATUS);
                    mHandler.sendEmptyMessageDelayed(CHECK_BACKCAR_STATUS, 300);
                }
                break;

            case START_BACK_CAR:
                Log.i(TAG, "tiguan start back car");

                break;
            case STOP_BACK_CAR:
                Log.i(TAG, "stop back car");

                break;
            case UPDATE_RADAR_UI:
                Button btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button13);
                if (mCanbusData.getRadar_mute() == 1) {
                    btn_temp.setText(R.string.raise_vw_radar_sound_open);
                } else {
                    btn_temp.setText(R.string.raise_vw_radar_sound_close);
                }
                btn_temp = null;
                break;
            case UPDATE_RADAR_MINI_VIEW:
                Button button = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button5);
                if (mCanbusData.getRadarMiniView() == 1) {
                    button.setText(R.string.radar_mini_view_switch_open);
                } else {
                    button.setText(R.string.radar_mini_view_switch_close);
                }
                break;
            case TOAST_MSG:
                Toast.makeText(CanApp.GetInstance().getActivity(), BTinfo.mBTCALLUser + "", Toast.LENGTH_SHORT).show();
                break;
            case DIALOG_SHOW:
                dialog(msg.arg1);
                break;
            case DISMISS_ICON:
                Log.i(TAG, "dismiss ctrl icon");
                layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;

                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                camera_close = null;
                break;
            case REQUEST_REAR_RADA:
                if (park_flag == 1) {
                    mHandler.removeMessages(REQUEST_REAR_RADA);
                    sendStringCmd("90022200");
                    mHandler.sendEmptyMessageDelayed(REQUEST_REAR_RADA, 500);
                }

                break;
            case SHOW_LOG:

                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_TIGUAN_L_360) {
                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button1);
                    btn_temp.setVisibility(View.VISIBLE);
                    btn_temp.setText("p=" + park_flag);

                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button2);
                    btn_temp.setVisibility(View.VISIBLE);
                    btn_temp.setText("v=" + video_mode);

                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button3);
                    btn_temp.setVisibility(View.VISIBLE);
                    btn_temp.setText("g=" + gear_mode);

                    mHandler.removeMessages(SHOW_LOG);
                    mHandler.sendEmptyMessageDelayed(SHOW_LOG, 500);
                }
                break;
        }
    }


    @Override
    public Object getPageDataInfo() {
        // TODO Auto-generated method stub
        if (eqDataInfo == null) {
            eqDataInfo = new UIEQDataInfo();
        }
        return eqDataInfo;
    }

    class EQclickListener implements OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[4];
            data[0] = (byte) 0xA8;
            data[1] = (byte) 0x02;
            switch (v.getId()) {
                case R.id.btn_treb_add:
                    data[2] = 0x01;
                    if (eqDataInfo.m_bTre >= 18) {
                        data[3] = 18;
                    } else {
                        data[3] = (byte) (eqDataInfo.m_bTre + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    data[2] = 0x01;
                    if (eqDataInfo.m_bTre <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (eqDataInfo.m_bTre - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    data[2] = 0x02;
                    if (eqDataInfo.m_bMid >= 18) {
                        data[3] = 18;
                    } else {
                        data[3] = (byte) (eqDataInfo.m_bMid + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_sub:
                    data[2] = 0x02;
                    if (eqDataInfo.m_bMid <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (eqDataInfo.m_bMid - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    data[2] = 0x03;
                    if (eqDataInfo.m_bBass >= 18) {
                        data[3] = 18;
                    } else {
                        data[3] = (byte) (eqDataInfo.m_bBass + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    data[2] = 0x03;
                    if (eqDataInfo.m_bBass <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (eqDataInfo.m_bBass - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_add:
                    data[2] = 0x00;
                    if (eqDataInfo.m_bCurrVol >= 30) {
                        data[3] = 30;
                    } else {
                        data[3] = (byte) (eqDataInfo.m_bCurrVol + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_sub:
                    data[2] = 0x00;
                    if (eqDataInfo.m_bCurrVol <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (eqDataInfo.m_bCurrVol - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_add:
                    data[2] = 0x06;
                    if (mCanbusData.eqSpeedSlide >= 7) {
                        data[3] = 7;
                    } else {
                        mCanbusData.eqSpeedSlide += 1;
                        data[3] = (byte) mCanbusData.eqSpeedSlide;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_sub:
                    data[2] = 0x06;
                    if (mCanbusData.eqSpeedSlide <= 0) {
                        data[3] = 0;
                    } else {
                        mCanbusData.eqSpeedSlide -= 1;
                        data[3] = (byte) mCanbusData.eqSpeedSlide;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_up:
                    data[2] = 0x04;
                    if ((18 - eqDataInfo.m_bFad) >= 18) {
                        data[3] = 18;
                    } else {
                        data[3] = (byte) (18 - eqDataInfo.m_bFad + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_down:
                    data[2] = 0x04;
                    if ((18 - eqDataInfo.m_bFad) <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (18 - eqDataInfo.m_bFad - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_right:
                    data[2] = 0x05;
                    if (eqDataInfo.m_bBal >= 18) {
                        data[3] = 18;
                    } else {
                        data[3] = (byte) (eqDataInfo.m_bBal + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_left:
                    data[2] = 0x05;
                    if (eqDataInfo.m_bBal <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (eqDataInfo.m_bBal - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
            }
        }

    }

    //0xA0 数据解析
    private void ReadDrivingModeData0XA0(byte[] data, int size) {
        mDrivingModeInfo.m_bDriveMode = (byte) (Util.getData(data[3], 0, 3));

        Log.i(TAG, "current mode " + mDrivingModeInfo.m_bDriveMode);
        mDrivingModeInfo.m_bSteeringSet = (byte) Util.getData(data[4], 0, 3);
        Log.i(TAG, "m_bSteeringSet idv " + mDrivingModeInfo.m_bSteeringSet);
        mDrivingModeInfo.m_bDrivingDeviceSet = (byte) Util.getData(data[4], 4, 7);
        Log.i(TAG, "m_bDrivingDeviceSet idv " + mDrivingModeInfo.m_bDrivingDeviceSet);

        mDrivingModeInfo.m_bDynamicHeadlightSet = (byte) Util.getData(data[5], 4, 7);
        mDrivingModeInfo.m_bAirSet = (byte) Util.getData(data[5], 0, 3);
        if (mDrivingModeInfo.m_bAirSet == 2) {
            mDrivingModeInfo.m_bAirSet = 1;
        }
    }

    //0xB0 数据解析
    private void ReadDrivingModeData0xB1(byte[] data, int size) {
        Log.i(TAG, "B1 current mode " + mDrivingModeInfo.m_bDriveMode);
        mDrivingModeInfo.m_bDrivingDeviceSet_CrossCountry = (byte) Util.getData(data[3], 4, 7);
        mDrivingModeInfo.m_bSteeringSet_CrossCountry = (byte) Util.getData(data[3], 0, 3);
        Log.i(TAG, "m_bSteeringSet_CrossCountry " + mDrivingModeInfo.m_bSteeringSet_CrossCountry);

        mDrivingModeInfo.m_bFourWheelDriveSet_CrossCountry = (byte) Util.getData(data[4], 4, 7);
        //mDrivingModeInfo.m_bDynamicHeadlightSet_CrossCountry = (byte) Util.getData(data[4], 4, 7);
        mDrivingModeInfo.m_bAirSet_CrossCountry = (byte) Util.getData(data[4], 0, 3);

        if (mDrivingModeInfo.m_bAirSet_CrossCountry == 2) {
            mDrivingModeInfo.m_bAirSet_CrossCountry = 1;
        }

        mDrivingModeInfo.m_bDownhillAssistSysSet_CrossCountry = (byte) Util.getData(data[5], 7, 7);
        mDrivingModeInfo.m_bRampAssistSet_CrossCountry = (byte) Util.getData(data[5], 6, 6);
    }

    private List<Integer> mHaveDrivingModeList = null;
    DrivingModeInfo mDrivingModeInfo = null;
    byte[] mDataDrving = null;

    //窗口初始化
    private void ReadDrivingModeInfo(byte[] data, int size) {
        if (mHaveDrivingModeList == null) {
            mHaveDrivingModeList = new ArrayList<Integer>();
        }

        if (mDataDrving == null) {
            mDataDrving = new byte[6];
            mDrivingModeInfo.mIsModeChange = true;
        }
        mDrivingModeInfo.mIsModeChange = true;

        mHaveDrivingModeList.clear();
        mDrivingModeInfo.m_bNormalMode = 1;
        mHaveDrivingModeList.add(DrivingModeInfo.MODE_normal);

        mDrivingModeInfo.m_bSportMode = 1;
        mHaveDrivingModeList.add(DrivingModeInfo.MODE_Sport);
        mDrivingModeInfo.m_bEcoMode = 1;
        mHaveDrivingModeList.add(DrivingModeInfo.MODE_Eco);

        mDrivingModeInfo.m_bIndivdualMode = 1;
        mHaveDrivingModeList.add(DrivingModeInfo.MODE_Individual);

        mDrivingModeInfo.m_bSnowfieldMode = 1;
        mHaveDrivingModeList.add(DrivingModeInfo.MODE_SnowLand);

        mDrivingModeInfo.m_bCrossCountryMode = 1;
        mHaveDrivingModeList.add(DrivingModeInfo.MODE_CrossCountry);

        mDrivingModeInfo.m_bCrossCountryPersonalization = 1;
        mHaveDrivingModeList.add(DrivingModeInfo.MODE_CrossCountryIndividual);

        //individual func show init
        mDrivingModeInfo.m_bDynamicHeadlightSetHave = 1;
        mDrivingModeInfo.m_bDrivingDeviceSetHave = 1;
        mDrivingModeInfo.m_bACCAdaptiveCruiseSetHave = 0;
        mDrivingModeInfo.m_bAirSetHave = 1;
        mDrivingModeInfo.m_bSteeringSetHave = 1;

        //individual cross country func show init
        //	mDrivingModeInfo.m_bDynamicHeadlightSet_CrossCountryHave = 1;
        mDrivingModeInfo.m_bDrivingDeviceSet_CrossCountryHave = 1;
        //mDrivingModeInfo.m_bACCAdaptiveCruiseSet_CrossCountryHave = 1;
        mDrivingModeInfo.m_bAirSet_CrossCountryHave = 1;
        mDrivingModeInfo.m_bSteeringSet_CrossCountryHave = 1;
        mDrivingModeInfo.m_bFourWheelDriveSet_CrossCountryHave = 1;
        mDrivingModeInfo.m_bDownhillAssistSysSet_CrossCountryHave = 1;
        mDrivingModeInfo.m_bRampAssistSet_CrossCountryHave = 1;
        mDrivingModeInfo.m_bParkingAssistSet_CrossCountryHave = 1;

        if (mCanDrivingModeSelect.getShow()) {
            mCanDrivingModeSelect.RefreshUpdata();
        }
    }

    private int nextMode() {
        // TODO Auto-generated method stub
        if (mHaveDrivingModeList != null && mHaveDrivingModeList.size() > 0) {
            for (int i = 0; i < mHaveDrivingModeList.size(); i++) {
                if (mDrivingModeInfo.m_bDriveMode == mHaveDrivingModeList.get(i)) {
                    int n = (i + 1) % mHaveDrivingModeList.size();
                    return mHaveDrivingModeList.get(n);
                }
            }
        }
        return 0;
    }

    @Override
    public Object getPageDataInfoOfMode() {
        return mDrivingModeInfo;
    }

    @Override
    public void onClickDiving(int id, int value) {
        // TODO Auto-generated method stub
        Log.i(TAG, "click driving " + id);
        switch (id) {
            case R.id.line_ResetMode:
                if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
                    SendData(canBusSendSetData, 0xD4, 0x01);
                } else if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                    SendData(canBusSendSetData, 0xE8, 0x01);
                }
                break;
//			case R.drawable.drive_mode_comfort:
//				SendData(canBusSendSetData, Util.MakeWord((byte)0x01, (byte)0x8B), Util.MakeWord((byte)0, (byte)0x00));
//				break;
            case R.drawable.drive_mode_normal:
                Log.i(TAG, "click driving drive_mode_normal");
                mDrivingModeInfo.mIsModeChange = true;
                SendData(canBusSendSetData, 0xD0, 0x00);
                break;
            case R.drawable.drive_mode_sport:
                Log.i(TAG, "click driving drive_mode_sport");
                mDrivingModeInfo.mIsModeChange = true;
                SendData(canBusSendSetData, 0xD0, 0x01);
                break;
            case R.drawable.drive_mode_eco:
                Log.i(TAG, "click driving drive_mode_eco");
                mDrivingModeInfo.mIsModeChange = true;
                SendData(canBusSendSetData, 0xD0, 0x02);
                break;
            case R.drawable.drive_mode_individual:
                Log.i(TAG, "click driving drive_mode_individual");
                mDrivingModeInfo.mIsModeChange = true;
                SendData(canBusSendSetData, 0xD0, 0x03);
                break;
            case R.drawable.drive_mode_snowfield:
                Log.i(TAG, "click driving drive_mode_snowfield");
                mDrivingModeInfo.mIsModeChange = true;
                SendData(canBusSendSetData, 0xD0, 0x04);
                break;
            case R.drawable.drive_mode_crosscountry:
                Log.i(TAG, "click driving drive_mode_crosscountry");
                mDrivingModeInfo.mIsModeChange = true;
                SendData(canBusSendSetData, 0xD0, 0x05);
                break;
            case R.drawable.drive_mode_crosscountryindivdual:
                Log.i(TAG, "click driving drive_mode_crosscountryindivdual");
                mDrivingModeInfo.mIsModeChange = true;
                SendData(canBusSendSetData, 0xD0, 0x06);
                break;
            case R.id.line_DynamicHeadlight:
                Log.i(TAG, "click driving line_DynamicHeadlight");
                if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
                    SendData(canBusSendSetData, 0xD5, value);
                }
                break;
            case R.id.line_DrivingDevice:
                Log.i(TAG, "click driving line_DrivingDevice");
                if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
                    SendData(canBusSendSetData, 0xD2, value);
                } else if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                    SendData(canBusSendSetData, 0xE2, value);
                }
                break;
            case R.id.line_AirCondition:
                if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
                    if (value == 1) {
                        value = 2;
                    }
                    SendData(canBusSendSetData, 0xD3, value);
                } else if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                    if (value == 1) {
                        value = 2;
                    }
                    SendData(canBusSendSetData, 0xE4, value);
                }
                break;
            case R.id.line_SteeringWheel:
                if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
                    Log.i(TAG, "MODE_Individual line_SteeringWheel " + value);
                    SendData(canBusSendSetData, 0xD1, value);
                } else if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                    SendData(canBusSendSetData, 0xE1, value);
                }
                break;
            case R.id.line_FourwheelDrive:
                if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                    SendData(canBusSendSetData, 0xE2, value);
                }
                break;
            case R.id.line_DownhillAssistSystem:
                if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                    SendData(canBusSendSetData, 0xE5, value);
                }
                break;
            case R.id.line_RampAssist:
                if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                    SendData(canBusSendSetData, 0xE6, value);
                }
                break;
            case R.id.line_ParkingAssist:
                if (mDrivingModeInfo.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                    mDrivingModeInfo.m_bParkingAssistSet_CrossCountry = (byte) value;
                    SendData(canBusSendSetData, 0xE7, value);
                }
                break;
            default:
                break;
        }
    }

    byte[] mSendData = new byte[50];

    @Override
    public synchronized boolean SendData(int wParam, int p1, int p2) {
        int len = 0;
        switch (wParam) {
            case canBusSendSetData:
                mSendData[0] = (byte) 0xC6;
                mSendData[1] = 0x02;
                mSendData[2] = (byte) p1;
                mSendData[3] = (byte) p2;
                len = 4;
                break;
        }
        if (len == 0) {
            return false;
        }
        sendCmdToCan(mSendData, len);
        return true;
    }

    /**
     * 如果有差异，则需子类复写实现跳转
     */
    @Override
    public void dealAirSet() {
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
        }
    }

    public static boolean checkDiff(byte[] real, byte[] temp, int length, int offset) {
        if (real == null || temp == null) {
            return true;
        }
        try {
            for (int i = offset; i < real.length - 1; i++) {//
                if (real[i] != temp[i]) {
                    Log.i(MyContants.TAG, "diff");
                    return true;
                }
            }
        } catch (Exception e) {
            return true;
        }
        return false;
    }


    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.inner_temp))) {
            byte[] data = new byte[4];
            data[0] = (byte) 0xC6;
            data[1] = 0x02;
            data[2] = (byte) 0xF2;
            if (item_inner_temp.getShowValue().equals("LO")) {

            } else if (item_inner_temp.getShowValue().equals("HI")) {
                data[3] = (byte) 0xC3;
                sendCmdToCan(data, data.length);
                item_inner_temp.setShowValue("29.5");
            } else if (item_inner_temp.getShowValue().equals("16.0")) {
                data[3] = (byte) 0x00;
                sendCmdToCan(data, data.length);
                item_inner_temp.setShowValue("LO");
            } else {
                float temp = Float.parseFloat(item_inner_temp.getShowValue());
                if (temp == 16.0f) {
                    data[3] = 0x00;
                } else {
                    data[3] = (byte) ((temp - 10) * 10 - 5);
                }
                sendCmdToCan(data, data.length);
                item_inner_temp.setShowValue(String.format("%.1f", temp - 0.5));
            }
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.battery_lower_limit))) {
            byte[] data = new byte[4];
            data[0] = (byte) 0xC6;
            data[1] = 0x02;
            data[2] = (byte) 0xF4;
            int index = Integer.parseInt(item_battery_lower_limit.getShowValue().replace("%", ""));
            if (index > 10) {
                index -= 10;
            } else {
                index = 10;
            }
            data[3] = (byte) index;
            sendCmdToCan(data, data.length);
            item_battery_lower_limit.setShowValue(index + "%");
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.hybrid_power))) {
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value--;
                sendStringCmd("8a02F0F0");
            }
            iSettingItem.setShowValue(value + "");
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);

    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.inner_temp))) {
            byte[] data = new byte[4];
            data[0] = (byte) 0xC6;
            data[1] = 0x02;
            data[2] = (byte) 0xF2;
            if (item_inner_temp.getShowValue().equals("LO")) {
                data[3] = (byte) 0x3C;
                sendCmdToCan(data, data.length);
                item_inner_temp.setShowValue("16.0");
            } else if (item_inner_temp.getShowValue().equals("HI")) {

            } else if (item_inner_temp.getShowValue().equals("29.5")) {
                data[3] = (byte) 0xFF;
                sendCmdToCan(data, data.length);
                item_inner_temp.setShowValue("HI");
            } else {
                float temp = Float.parseFloat(item_inner_temp.getShowValue());
                if (temp == 29.5f) {
                    data[3] = (byte) 0x7F;
                } else {
                    data[3] = (byte) ((temp - 10) * 10 + 5);
                }
                sendCmdToCan(data, data.length);
                item_inner_temp.setShowValue(String.format("%.1f", temp + 0.5));
            }
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.battery_lower_limit))) {
            byte[] data = new byte[4];
            data[0] = (byte) 0xC6;
            data[1] = 0x02;
            data[2] = (byte) 0xF4;
            int index = Integer.parseInt(item_battery_lower_limit.getShowValue().replace("%", ""));
            if (index < 100) {
                index += 10;
            } else {
                index = 100;
            }
            data[3] = (byte) index;
            sendCmdToCan(data, data.length);
            item_battery_lower_limit.setShowValue(index + "%");
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.hybrid_power))) {
            int value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 10) {
                value++;
                sendStringCmd("8a02F0F0");
            }
            iSettingItem.setShowValue(value + "");
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readEletricInfo(byte[] pData) {
        mCanbusData.availableTrip = Util.get2byteToInt(pData[2], pData[3]);
        mCanbusData.batteryTrip = Util.get2byteToInt(pData[4], pData[5]);
        mCanbusData.powerStreamDirection = Util.getData(pData[6], 6, 7);
        mCanbusData.engineBright = Util.getData(pData[6], 5);
        mCanbusData.tyreDrive = Util.getData(pData[6], 2, 4);
        mCanbusData.batteryEletricity = pData[7];
        mCanbusData.drivingDistance = Util.get2byteToInt(pData[8], pData[9]);
        mCanbusData.zeroOuput = Util.get2byteToInt(pData[10], pData[11]);
        mCanbusData.zoPercent = pData[12] & 0xFF;

        mCanbusData.setRefreshType(CanBaseData.CanBattery);
        NotifyUI(mCanbusData, 0);
    }

    private void readEnergyRecycle(byte[] pData) {
        if (mCanbusData.energyList == null) {
            mCanbusData.energyList = new HashMap<>();
            for (int i = 0; i < 30; i++) {
                mCanbusData.energyList.put(i, 0);
            }
        }
        if (pData[2] == 0x00) {
            mCanbusData.energy_recycle_value = Util.get2byteToInt(pData[4], pData[3]) / 10;
        }
        if (pData[2] == 0x10) {
            for (int i = 0; i < 15; i++) {
                mCanbusData.energyList.put(i, Util.get2byteToInt(pData[2 * i + 4], pData[2 * i + 3]) / 10);
            }
        }
        if (pData[2] == 0x11) {
            for (int i = 0; i < 15; i++) {
                mCanbusData.energyList.put(i + 15, Util.get2byteToInt(pData[2 * i + 4], pData[2 * i + 3]) / 10);
            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanBattery);
        NotifyUI(mCanbusData, 0);
    }

    String strPM25 = "";

    private void readPM25(byte[] pData) {
        int pm25 = Util.get2byteToInt(pData[2], pData[3]);
        strPM25 = getStr(R.string.byd_inside) + getStr(R.string.pm_info) + ":";
        if (pm25 >= 0x00 && pm25 <= 0x23) {
            strPM25 += getStr(R.string.Excellent);
        } else if (pm25 >= 0x24 && pm25 <= 0x4B) {
            strPM25 += getStr(R.string.bnr_jp_liang);
        } else if (pm25 >= 0x4C && pm25 <= 0x73) {
            strPM25 += getStr(R.string.bnr_jp_qd_worst);
        } else if (pm25 >= 0x74 && pm25 <= 0x96) {
            strPM25 += getStr(R.string.bnr_jp_mid_worst);
        } else if (pm25 >= 0x97 && pm25 <= 0xFA) {
            strPM25 += getStr(R.string.bnr_jp_zd_worst);
        } else if (pm25 >= 0xFB && pm25 <= 0x3E8) {
            strPM25 += getStr(R.string.bnr_jp_yz_worst);
        } else {
            strPM25 += "--";
        }
        mCanbusData.CanVersion = strCanVersion + "  " + strPM25;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

/*
  if(mRadarView==null||mRadarVedioView==null){
                    return;
                }

                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_TIGUAN_L_360) {
                    if(park_flag==1 && video_mode==4){
                        if (!mRadarView.getShow()) {
                            mRadarView.RefreshWithoutTimeout();
                        }
                        mRadarVedioView.SetRadarDisplay(2, true); //隐藏雷达，但支持触摸动作显示视角切换。
                        if (!mRadarVedioView.getShow()) {
                            mRadarVedioView.RefreshWithoutTimeout();
                        }
                    }

                    if(park_flag == 1&&video_mode<=3){ // 非泊车视角
                        if (mRadarView.getShow()) {
                            mRadarView.HideMsg();
                        }
                        mRadarVedioView.SetRadarDisplay(0, true);
                        if (!mRadarVedioView.getShow()) {
                            mRadarVedioView.RefreshWithoutTimeout();
                        }
                    }

                    if(video_mode==7||mbackCarStatus==STOP){ //退出。
                        if (mRadarView.getShow()) {
                            mRadarView.HideMsg();
                        }
                        mRadarVedioView.SetRadarDisplay(2, true);
                        if (mRadarVedioView.getShow()) {
                            mRadarVedioView.HideMsg();
                        }
                    }

                    mHandler.removeMessages(CHECK_BACKCAR_STATUS);
                    mHandler.sendEmptyMessageDelayed(CHECK_BACKCAR_STATUS,200);
                }
 */

	/*
	   case CHECK_BACKCAR_STATUS:

                 * 1：泊车时，倒挡状态为2 。泊车时，点击视角要切换到 左边显示雷达。
                 * 2：倒车时，倒挡状态为3 。

                if(mRadarView==null||mRadarVedioView==null){
        return;
         }

                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_TIGUAN_L_360) {
        if (park_flag == 1&&gear_mode==2&&!click_video_ctrl) { //泊车. 并且没点击前后左右视角
            if (!mRadarView.getShow()) {
                mRadarView.RefreshWithoutTimeout();
            }
            mRadarVedioView.SetRadarDisplay(2, true); //隐藏雷达，但支持触摸动作显示视角切换。
            if (!mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshWithoutTimeout();
            }
        }

        if(click_video_ctrl&&park_flag == 1&&gear_mode==2){ //泊车点了视角切换
            if (mRadarView.getShow()) {
                mRadarView.HideMsg();
            }
            mRadarVedioView.SetRadarDisplay(0, true);
            if (!mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshWithoutTimeout();
            }
        }

        if(gear_mode==3){//倒挡
            mRadarVedioView.SetRadarDisplay(0, true);
            if (!mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshWithoutTimeout();
            }
            if (mRadarView.getShow()) {
                mRadarView.HideMsg();
            }
        }

        if(park_flag==0&&gear_mode==0){ //退出倒车
            mRadarVedioView.SetRadarDisplay(2, true);
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.HideMsg();
            }
            if (mRadarView.getShow()) {
                mRadarView.HideMsg();
            }
        }
        //非泊车状态退出泊车界面
        if(park_flag==0){
            if (mRadarView.getShow()) {
                mRadarView.HideMsg();
            }
        }
        //非倒车则退出倒车。
        if(mbackCarStatus==STOP){
            mRadarVedioView.SetRadarDisplay(2, true);
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.HideMsg();
            }
        }

        mHandler.removeMessages(CHECK_BACKCAR_STATUS);
        mHandler.sendEmptyMessageDelayed(CHECK_BACKCAR_STATUS,300);
    }
                break;
	 **/

    private void resetAirSettingsStr(byte[] pData) {
        if (pData == null || pData.length < 11) {
            return;
        }
        byte state = pData[11];
        byte[] cmd = new byte[4];
        cmd[0] = (byte) 0xC6;
        cmd[1] = 0x02;
        cmd[2] = (byte) 0xD6;
//        Log.d(TAG, "state = "+byteToHexString(state));
        cmd[3] = (byte) (state & 0x7F);
        String strC = ConvertHelper.byte2HexString(cmd);
//        Log.d(TAG, "Close = "+strC);
        cmd[3] = (byte) (state | 0x80);
        String strO = ConvertHelper.byte2HexString(cmd);
//        Log.d(TAG, "Open = "+strO);
        String[][] str1 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {strC, strO}};
        itemFreshWind.setItemDialogStr(str1);

        cmd[3] = (byte) (state & 0xDF);
        strC = ConvertHelper.byte2HexString(cmd);
        cmd[3] = (byte) (state | 0x20);
        strO = ConvertHelper.byte2HexString(cmd);
        String[][] str2 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {strC, strO}};
        itemHandHeat.setItemDialogStr(str2);

        cmd[3] = (byte) (state & 0xEF);
        strC = ConvertHelper.byte2HexString(cmd);
        cmd[3] = (byte) (state | 0x10);
        strO = ConvertHelper.byte2HexString(cmd);
        String[][] str3 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {strC, strO}};
        itemFootCool.setItemDialogStr(str3);

        cmd[3] = (byte) (state & 0xF7);
        strC = ConvertHelper.byte2HexString(cmd);
        cmd[3] = (byte) (state | 0x08);
        strO = ConvertHelper.byte2HexString(cmd);
        String[][] str4 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {strC, strO}};
        itemFootHeat.setItemDialogStr(str4);

        cmd[3] = (byte) (state & 0xFB);
        strC = ConvertHelper.byte2HexString(cmd);
        cmd[3] = (byte) (state | 0x04);
        strO = ConvertHelper.byte2HexString(cmd);
        String[][] str5 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {strC, strO}};
        itemDefrost.setItemDialogStr(str5);
    }

    public static String byteToHexString(byte mByte) {
        char[] Digit = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        char[] arr = new char[2];
        arr[0] = Digit[(mByte >>> 4) & 0X0F];
        arr[1] = Digit[mByte & 0X0F];
        String tmp = new String(arr);
        return tmp;
    }

}
