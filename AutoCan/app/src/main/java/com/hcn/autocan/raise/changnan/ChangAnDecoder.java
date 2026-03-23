/**
 *
 */
package com.hcn.autocan.raise.changnan;

import static android.carsource.McuConstant.K_BACKLIGHT;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Set;

import com.hcn.autocan.View.RadarView;
import com.hcn.common.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.DialogInterface.OnClickListener;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

/**
 * @author lhr
 * 2018-08-24
 */

public class ChangAnDecoder extends CanDataBaseDecorder {

    String TAG = MyContants.TAG + "ChangAnDecoder->";
    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };
    int[][] Menu_cs75 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_panorama, R.string.raz_chAn_cam},
    };
    int[][] Menu_18CS55 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_panorama, R.string.raz_chAn_cam},
    };

    int[][] arrayMenuRaeton = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    /*
	CX70 带右视需配出设置项
	 */
    int[][] Menu_CX70 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_air, R.string.main_carAir},
    };

    int[][] Menu_Kesai = {
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_setting, R.string.main_canset},
    };

    int[][] Menu_V7 = {
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[][] Menu_20X7 = {
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_air, R.string.main_carAir},
    };

    int[][] Menu_19CS15 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_info, R.string.main_carinfo},
    };
    int[][] Menu_set = {
            {R.drawable.can_setting, R.string.main_canset},
    };

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_right_heat,
            R.id.air_set_left_heat,
            R.id.air_set_dual,
            R.id.air_set_ac_max,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up
    };
    int[] AIR_VISIBLE_ID = {
            R.id.air_set_rear_switch,
            R.id.air_set_wind_mode,
    };

    int[] AIR_INVISIBLE_ID_22BENBEN_High = {
            R.id.air_set_right_heat,
            R.id.air_set_left_heat,
            R.id.air_set_dual,
            R.id.air_set_ac_max,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up,
            R.id.air_set_auto,
            R.id.air_set_back_heat,
            R.id.air_set_auto,
            R.id.air_set_rear_switch
    };
    int[] AIR_VISIBLE_ID_22BENBEN_High = {
            R.id.air_set_wind_mode,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down

    };

    int[] AIR_VISIBLE_ID_20X7 = {
            R.id.air_set_rear_switch,
            R.id.air_set_wind_mode,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_out_cycle,
            R.id.air_set_inner_cycle,
//			R.id.air_set_ac_max,默认就是显示的
    };

    int[] AIR_INVISIBLE_ID_20X7 = {
            R.id.air_set_right_heat,
            R.id.air_set_left_heat,
            R.id.air_set_dual,
            R.id.air_set_wind_up,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_cycle_btn,
            R.id.air_set_rear_switch,
    };

    int[] AIR_INVISIBLE_ID_OSKS = {
            R.id.air_set_right_heat,
            R.id.air_set_left_heat,
            R.id.air_set_dual,
            R.id.air_set_wind_up,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_cycle_btn,
            R.id.air_set_rear_switch,
            R.id.air_set_ac_max,
    };

    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();
    private FrontRadarWindow mFrontRadarView = null;
    protected CanAirWindowDisp mAirView = null;
    private ChangAnData mCanbusData;
    private IAir air_obj;
    private RadarOnClick mRadarOnClick = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    SharedPreferencesUtil mSharedPreferencesUtil = null;


    /**
     * @param mContext
     */
    public ChangAnDecoder(Context mContext) {
        super(mContext);
        // TODO Auto-generated constructor stub
        mCanbusData = (ChangAnData) getCanbusData();
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);

        air_obj = new AIR();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_20X7) {
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_20X7);
            air_obj.setVisibleID(AIR_VISIBLE_ID_20X7);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_OSKS) {
            air_obj.setVisibleID(AIR_VISIBLE_ID_20X7);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_OSKS);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22_BENBEN_High) {
            air_obj.setVisibleID(AIR_VISIBLE_ID_22BENBEN_High);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_22BENBEN_High);
        } else {
            air_obj.setInvisibleID(AIR_INVISIBLE_ID);
            air_obj.setVisibleID(AIR_VISIBLE_ID);
        }
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        front_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        front_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        bk_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18CS55) {
            //带左右雷达
            RadarView.setIsRardar_16(true);
            mRadarVedioView.setMisRardar_16(true);
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_CS75
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18CS55
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19V7
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS15
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_KeSai
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19YD
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18_20_CS75
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS35_PLUS
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_OSKS) {
            mRadarVedioView.SetRadarDisplay(1, true);
            mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
            mRadarOnClick = new ChangAnRadarOnClick();
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
            mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {

                @Override
                public void OnTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                            ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE);
                            Button btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_vision_set);
                            btnTemp.setVisibility(View.VISIBLE);
                            btnTemp.setTextSize(16);
                            btnTemp.setText(getStr(R.string.front_video_view180));
                            btnTemp = (Button) layout_360_ctrl.findViewById(R.id.ctrl_360_serven);
                            btnTemp.setVisibility(View.VISIBLE);
                            btnTemp.setTextSize(16);
                            btnTemp.setText(getStr(R.string.rear_video_view120));
                            btnTemp = (Button) layout_360_ctrl.findViewById(R.id.quanjing_autoview);
                            btnTemp.setVisibility(View.VISIBLE);
                            btnTemp.setTextSize(16);
                            btnTemp.setText(getStr(R.string.view120));
                            btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_front);
                            btnTemp.setVisibility(View.VISIBLE);
                            btnTemp.setTextSize(16);
                            btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_rear);
                            btnTemp.setVisibility(View.VISIBLE);
                            btnTemp.setTextSize(16);
                            btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left);
                            btnTemp.setVisibility(View.VISIBLE);
                            btnTemp.setTextSize(16);
                            btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_right);
                            btnTemp.setVisibility(View.VISIBLE);
                            btnTemp.setTextSize(16);
                            btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left_right);
                            btnTemp.setVisibility(View.VISIBLE);
                            btnTemp.setTextSize(16);

                            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19V7
                                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS15
                                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19YD
                                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS35_PLUS) {
                                layout_360_ctrl.setVisibility(View.GONE);
                                camera_close.setVisibility(View.GONE);
                            } else {
                                layout_360_ctrl.setVisibility(View.VISIBLE);
                            }
                            layout_360_ctrl = null;
                            imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                            imgv.setVisibility(View.VISIBLE);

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

        } else {
            mRadarVedioView.SetRadarDisplay(0, true);
            mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        }
        initSetting();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19V7
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_20X7
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS15) {
            initInfoItem();
        } else {
            //V19.1 之后的协议取消了灯光信息处理 0x3C
            // initLight();
        }
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0x90;
        cmdByte[1] = 0x02;
        cmdByte[2] = 0x21;
        cmdByte[3] = 0x00;
        sendCmdToCan(cmdByte, cmdByte.length);

        cmdByte[2] = 0x38;
        sendCmdToCan(cmdByte, cmdByte.length);

        cmdByte[2] = 0x3A;
        sendCmdToCan(cmdByte, cmdByte.length);

        cmdByte[2] = 0x3C;
        sendCmdToCan(cmdByte, cmdByte.length);

        cmdByte[2] = 0x52;
        sendCmdToCan(cmdByte, cmdByte.length);

        cmdByte[2] = (byte) 0xff;
        sendCmdToCan(cmdByte, cmdByte.length);
        int air_type_value = (Integer) mSharedPreferencesUtil.get(AIR_TYPE, 1);
        //手动
        if (air_type_value == 1) {
            sendStringCmd("83028001");
        } else if (air_type_value == 2) {
            //自动
            sendStringCmd("83028002");
        }
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        // TODO Auto-generated method stub
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }
        if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }

        if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class
                    .getName());
        }
        if (imageID == R.drawable.can_panorama) {
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_CS75) {
                byte[] cmdChange = new byte[4];
                cmdChange[0] = (byte) 0x85;
                cmdChange[1] = 0x02;
                cmdChange[2] = 0x00;
                cmdChange[3] = 0x00;

                sendCmdToCan(cmdChange, cmdChange.length);

                cmdChange[3] = 0x01 << 6;
                sendCmdToCan(cmdChange, cmdChange.length);
            }
            handle360Video(true);
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new ChangAnData();
            return mCanbusData;
        }
        return mCanbusData;
    }

    private byte[] airArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x20:
                if (pData[2] == 0x21
                        || pData[2] == 0x22) {
                    if (pData[2] == 0x21) {
                        goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_ADD);
                    }

                    if (pData[2] == 0x22) {
                        goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_DEC);
                    }

                    return false;
                }
                ReadKeyInfo(pData, size);
                break;
            case 0x21:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x22:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18CS55) {
                    read18CS55Radar(pData);
                } else {
                    ReadRearRadar(pData, size);
                }
                break;
            case 0x23:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18CS55) {
                    read18CS55Radar(pData);
                } else {
                    ReadFrontRadar(pData, size);
                }
                break;
            case 0x24:
            case 0x25:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18CS55) {
                    read18CS55Radar(pData);
                }
                break;
            case 0x26:
            case 0x27:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_20X7) {
                    readRadarInfo(pData);
                }
                break;
            case 0x29:
                //如果是右视。则不显示 轨迹。
                if (mCanbusData.getRightVideo() == 1) {
                    CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
                    return false;
                }
                if (AutoCanBusType.eCBT_RAISE_CHANGAN_OSKS == CanApp.getCanBusType()) {//带全景的车型屏蔽轨迹
                    return false;
                }
                readAngleInfo(pData);
                break;
            case 0x30:
                if (mHaveRightVedio == 2 || mHaveRightVedio == 3) {
                    ReadRightVideo(pData, size);
                    break;
                }
            case 0x31:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_CS75
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18CS55) {
                    Read360Info(pData, size);
                }
                break;
            case 0x38:
                ReadTpmsInfo(pData, size);
                break;
            case 0x39:
                ReadTpmsWarnInfo(pData, size);
                break;
            case 0x3A:
                ReadDoorInfo(pData, size);
                break;
            case 0x3B:
                ReadBackLight(pData, size);
                break;
            case 0x3C:
                //V19.1 之后协议 取消了灯光信息处理
                //ReadLightInfo(pData, size);
                break;
            case 0x52:
                ReadSettingInfo(pData, size);
                break;
            case 0x53:
                ReadSettingInfo_0x53(pData, size);
                break;
            case 0x54:
                readCarStatus(pData, size);
                break;
            case (byte) 0xFF:
                ReadVersionInfo(pData, size);
                break;
            //add by lwl 附件协议3.2/
            case 0x7D:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_15CX70) {
                    break;
                }
                readCarInfo(pData, size);
                break;
            case 0x7E:
                readFuction(pData, size);
                break;
        }
        return false;
    }


    //以下为0x54车辆信息
    ICarInfoItem item_5401 = new CarInfoItem();
    ICarInfoItem item_5402 = new CarInfoItem();
    ICarInfoItem item_5403 = new CarInfoItem();
    ICarInfoItem item_5404 = new CarInfoItem();
    ICarInfoItem item_5405 = new CarInfoItem();
    ICarInfoItem item_5406 = new CarInfoItem();
    ICarInfoItem item_5407 = new CarInfoItem();

    private void readCarStatus(byte[] pData, int size) {

        item_5401.setTitle(getStr(R.string.GolfstartStop13));
        item_5401.setValue(Util.getData(pData[2], 0, 7) + "%");

        if (!myCarInfoList.contains(item_5401)) {
            myCarInfoList.add(item_5401);
        }

        item_5402.setTitle(getStr(R.string.battery_volt));
        item_5402.setValue(String.format("%.1f", Util.getData(pData[3], 0, 7) / 10f));

        if (!myCarInfoList.contains(item_5402)) {
            myCarInfoList.add(item_5402);
        }

        item_5403.setTitle(getStr(R.string.residualoil));
        item_5403.setValue(Util.getData(pData[4], 0, 7) + "%");

        if (!myCarInfoList.contains(item_5403)) {
            myCarInfoList.add(item_5403);
        }

        item_5404.setTitle("EPS");
        item_5404.setValue(Util.getData(pData[5], 3) == 0 ? getStr(R.string.ODB_Normal) : getStr(R.string.malfunction));

        if (!myCarInfoList.contains(item_5404)) {
            myCarInfoList.add(item_5404);
        }

        item_5405.setTitle("ABS");
        item_5405.setValue(Util.getData(pData[5], 2) == 0 ? getStr(R.string.ODB_Normal) : getStr(R.string.malfunction));

        if (!myCarInfoList.contains(item_5405)) {
            myCarInfoList.add(item_5405);
        }

        item_5406.setTitle(getStr(R.string.Power_System));
        item_5406.setValue(Util.getData(pData[5], 1) == 0 ? getStr(R.string.ODB_Normal) : getStr(R.string.malfunction));

        if (!myCarInfoList.contains(item_5406)) {
            myCarInfoList.add(item_5406);
        }

        item_5407.setTitle(getStr(R.string.Engine_Cooling_System));
        item_5407.setValue(Util.getData(pData[5], 0) == 0 ? getStr(R.string.ODB_Normal) : getStr(R.string.malfunction));

        if (!myCarInfoList.contains(item_5407)) {
            myCarInfoList.add(item_5407);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    /**
     * 倒车时 不处理。非倒车时 主动进入倒车。
     *
     * @param pData
     * @param size
     */
    private void Read360Info(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mCanbusData.setCam_360(Util.getData(pData[2], 7, 7));
        Log.i(TAG, "cam 360 " + mCanbusData.getCam_360());
        if (mbackCarStatus == START) {
            return;
        }

        if (mCanbusData.getCam_360() == 1) {
            handle360Video(true);
        } else {
            handle360Video(false);
        }
    }

    /**
     * 打开右视：不显示雷达，不显示轨迹。
     * 倒车状态下 则把信号切到AUX。
     * 非倒车状态下，先打开倒车APP，然后切AUX。
     * <p>
     * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。
     * 倒车状态下，将信号切到 倒车信号。
     * 非倒车情况下。如果进入过右视，则退出倒车APP。如果没进入过，则不操作。
     *
     * @param pData
     * @param size
     */

    private void ReadRightVideo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mCanbusData.setRightVideo(Util.getData(pData[2], 7, 7));
        Log.i(TAG, "right video " + mCanbusData.getRightVideo());

        if (mCanbusData.getRightVideo() == 1) //打开右视
        {
            handleRightVideo(true);
        }

        if (mCanbusData.getRightVideo() == 0) {
            handleRightVideo(false);
        }

    }

    ICarInfoItem itemBattery = new CarInfoItem();

    private void ReadSettingInfo_0x53(byte[] pData, int size) {

        if (Util.getData(pData[10], 0) == 1) {
            item_8402.setItemIndex(0);
        } else {
            item_8402.setItemIndex(1);
        }

        if (Util.getData(pData[10], 1) == 1) {
            item_8403.setItemIndex(0);
        } else {
            item_8403.setItemIndex(1);
        }

        if ((pData[11] & 0xff) == 0x3C) {
            item_8404.setItemIndex(0);
        } else {
            item_8404.setItemIndex(1);
        }

        if ((pData[12] & 0xff) == 0x08) {
            item_8405.setItemIndex(0);
        } else if ((pData[12] & 0xff) == 0x0A) {
            item_8405.setItemIndex(1);
        } else if ((pData[12] & 0xff) == 0x10) {
            item_8405.setItemIndex(2);
        } else {
            item_8405.setItemIndex(3);
        }

        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }
        try {
            itemBattery.setTitle(getStr(R.string.item2_available_battery));
            itemBattery.setValue((pData[15] & 0xff) + "%");
            if (!myCarInfoList.contains(itemBattery)) {
                myCarInfoList.add(itemBattery);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        ISettingItem item = null;
        switch (pData[2]) {
            case 0x01:
                item = updateNomalItem(hw_rear_mirror, pData);
                break;
            case 0x02:
                item = updateNomalItem(hw_wiper_help, pData);
                break;
            case 0x03:
                item = updateNomalItem(hw_elec_unlock, pData);
                break;
            case 0x04:
                item = updateNomalItem(hw_run_auto_lock, pData);
                break;
            case 0x05:
                item = updateNomalItem(hw_off_auto_lock, pData);
                break;
            case 0x06:
                item = updateNomalItem(hw_rain_win_set, pData);
                break;
            case 0x07:
                item = updateNomalItem(hw_unlock_auto_gas, pData);
                break;
            case 0x08:
                item = updateNomalItem(hw_unlock_fall_win, pData);
                break;
            case 0x09:
                item = updateNomalItem(hw_air_auto_dry, pData);
                break;
            case 0x0A:
                if (pData[3] >= 0 & pData[3] < 5) {
                    item = hw_front_light_delay;
                    hw_front_light_delay.setItemIndex(pData[3]);
                }
                break;
            case 0x0B:
                if (pData[3] >= 0 & pData[3] <= 3) {
                    item = hw_light_turn;
                    hw_light_turn.setItemIndex(pData[3]);
                }
                break;
            case 0x0C:
                break;
            case 0x0D:
                if (pData[3] >= 1 && pData[3] <= 3) {
                    item = hw_voice_welcome;
                    hw_voice_welcome.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x0E:
                if (pData[3] >= 1 && pData[3] <= 3) {
                    item = hw_voice_tips;
                    hw_voice_tips.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x0F:
                if (pData[3] >= 1 && pData[3] <= 3) {
                    item = hw_voice_warn;
                    hw_voice_warn.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x10:
                item = updateNomalItem(hw_stop_auto_unlock, pData);
                break;
            case 0x11:
                item = updateNomalItem(hw_air_auto_clean, pData);
                break;
            case 0x12:
                if (pData[3] >= 0 && pData[3] < 5) {
                    item = hw_win_delay;
                    hw_win_delay.setItemIndex(pData[3]);
                }
                break;
            case 0x13:
                item = updateNomalItem(hw_side_win_light, pData);
                break;
            case 0x14:
                item = updateNomalItem(hw_win_elec, pData);
                break;
            case 0x15:
                if (pData[3] >= 1 && pData[3] <= 4) {
                    item = hw_speaker_voice;
                    hw_speaker_voice.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x16:
                if (pData[3] >= 1 && pData[3] <= 3) {
                    item = hw_lock_unlock_mode;
                    hw_lock_unlock_mode.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x17:
                item = updateNomalItem(hw_bt_low_wind, pData);
                break;
            case 0x18:
                item = updateNomalItem(hw_day_drive_light, pData);
                break;
            case 0x19:
                item = updateNomalItem(hw_envlight_brightness, pData);
                break;
            case 0x1A:
                item = updateNomalItem(item0x1A, pData);
                break;
            case 0x1B:
                item = updateNomalItem(item0x1B, pData);
                break;
            case 0x1C:
                if (pData[3] >= 0 && pData[3] <= 3) {
                    item = item0x1C;
                    item0x1C.setItemIndex(pData[3]);
                }
                break;
            case 0x1D:
                item = updateNomalItem(item0x1D, pData);
                break;
            case 0x1E:
                if (pData[3] >= 0 && pData[3] <= 2) {
                    item = item0x1E;
                    item0x1E.setItemIndex(pData[3]);
                }
                break;
            case 0x1F:
                item = updateNomalItem(item0x1F, pData);
                break;
            case 0x20:
                if (pData[3] >= 0 && pData[3] <= 1) {
                    item = item0x20;
                    item0x20.setItemIndex(pData[3]);
                }
                break;
            case 0x21:
                if (pData[3] >= 1 && pData[3] <= 4) {
                    item = item0x21;
                    item0x21.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x22:
                if (pData[3] >= 1 && pData[3] <= 3) {
                    item = item0x22;
                    item0x22.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x23:
                item = updateNomalItem(item0x23, pData);
                break;
            case 0x24:
                item = updateNomalItem(item0x24, pData);
                break;
            case 0x25:
                item = updateNomalItem(item0x25, pData);
                break;
            case 0x26:
                item = updateNomalItem(item0x26, pData);
                break;
            case 0x27:
                if (pData[3] >= 0 && pData[3] <= 6) {
                    item = item0x27;
                    item0x27.setItemIndex(pData[3]);
                }
                break;
            case 0x28:
                if (pData[3] >= 0 && pData[3] <= 2) {
                    item = item0x28;
                    item0x28.setItemIndex(pData[3]);
                }
                break;
            case 0x29:
                if (pData[3] >= 0 && pData[3] <= 0x14) {
                    item = item0x29;
                    item0x29.setItemIndex(pData[3]);
                }
                break;
            case 0x2A:
                item = updateNomalItem(item0x2A, pData);
                break;
            case 0x2B:
                item = updateNomalItem(item0x2B, pData);
                break;
            case 0x2C:
                item = updateNomalItem(item0x2C, pData);
                break;
            case 0x2D:
                item = updateNomalItem(item0x2D, pData);
                break;
            case 0x2E:
                item = updateNomalItem(item0x2E, pData);
                break;
            case 0x2F:
                item = updateNomalItem(hw_vioce_control_sunroof, pData);
                break;
            case 0x30:
                item = updateNomalItem(hw_remote_control_sunroof, pData);
                break;
            case 0x31:
                item = updateNomalItem(hw_rain_sense_sunroof, pData);
                break;
            case 0x32:
                if (pData[3] >= 1 && pData[3] <= 7) {
                    item = hw_envlight_color;
                    hw_envlight_color.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x33:
                item = updateNomalItem(item_right_blind_turnlight_auto, pData);
                break;
            case 0x34:
                item = updateNomalItem(item_right_blind_front_radar, pData);
                break;
            case 0x35:
                item = updateNomalItem(item_drive_mode_memory, pData);
                break;
            case 0x36:
                item = updateNomalItem(item_atmoslight_auto_ajust, pData);
                break;
            case 0x37:
                if (pData[3] >= 1 && pData[3] <= 2) {
                    item = item_atmoslight_ajust_mode;
                    item_atmoslight_ajust_mode.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x38:
                if (pData[3] >= 1 && pData[3] <= 3) {
                    item = item_volume;
                    item_volume.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x39:
                if (pData[3] >= 1 && pData[3] <= 2) {
                    item = item_language;
                    item_language.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x3A:
                if (pData[3] >= 1 && pData[3] <= 4) {
                    item = item_panel_theme;
                    item_panel_theme.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x3B:
                item = updateNomalItem(item_secondary_padlock, pData);
                break;
            case 0x3C:
                item = updateNomalItem(item0x3C, pData);
                break;
            case 0x3D:
                item = updateNomalItem(item0x3D, pData);
                break;
            case 0x3E:
                item = updateNomalItem(item0x3E, pData);
                break;
            case 0x3F:
                if (pData[3] >= 1 && pData[3] <= 3) {
                    item = item0x3F;
                    item0x3F.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x40:
                if (pData[3] >= 1 && pData[3] <= 3) {
                    item = item0x40;
                    item0x40.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x41:
                if (pData[3] >= 1 && pData[3] <= 3) {
                    item = item0x41;
                    item0x41.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x42:
                if (pData[3] >= 1 && pData[3] <= 4) {
                    item = item0x42;
                    item0x42.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x43:
                if (pData[3] >= 1 && pData[3] <= 3) {
                    item = item0x43;
                    item0x43.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x44:
                if (pData[3] >= 1 && pData[3] <= 0x0C) {
                    item = item0x44;
                    item0x44.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x45:
                if (pData[3] >= 1 && pData[3] <= 0x0D) {
                    item = item0x45;
                    item0x45.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x46:
                if (pData[3] >= 1 && pData[3] <= 0x08) {
                    item = item0x46;
                    item0x46.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x47:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item0x47;
                    item0x47.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x48:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item0x48;
                    item0x48.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x49:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item0x49;
                    item0x49.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x4A:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item0x4A;
                    item0x4A.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x4B:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item0x4B;
                    item0x4B.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x4C:
                if (pData[3] >= 0 && pData[3] <= 0x03) {
                    item = item0x4C;
                    item0x4C.setItemIndex(pData[3]);
                }
                break;
            case 0x4D:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item0x4D;
                    item0x4D.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x4E:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item0x4E;
                    item0x4E.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x4F:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item0x4F;
                    item0x4F.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x50:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item0x50;
                    item0x50.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x51:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item0x51;
                    item0x51.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x52:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item0x52;
                    item0x52.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x54:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item_8354;
                    item_8354.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x55:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item_8355;
                    item_8355.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x56:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item_8356;
                    item_8356.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x57:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item_8357;
                    item_8357.setItemIndex(pData[3] - 1);
                }
                break;
            case 0x58:
                if (pData[3] >= 1 && pData[3] <= 0x02) {
                    item = item_8358;
                    item_8358.setItemIndex(pData[3] - 1);
                }
                break;
        }

        if (pData[2] == 0x0c) {
            //dialog
            if (pData[3] == 1) {
                Message msg = new Message();
                msg.what = DIALOG_SHOW;
                msg.arg1 = R.string.hw_chAn_tire_run_reset;
                mHandler.sendMessage(msg);
            } else if (pData[3] == 2) {
                Message msg = new Message();
                msg.what = DIALOG_SHOW;
                msg.arg1 = R.string.hw_chAn_tire_reset_fail;
                mHandler.sendMessage(msg);
            } else if (pData[3] == 3) {
                Message msg = new Message();
                msg.what = DIALOG_SHOW;
                msg.arg1 = R.string.hw_chAn_tire_reset_success;
                mHandler.sendMessage(msg);
            }
        }

        if (!settingList.contains(item) && item != null) {
            settingList = addToSettingItem(settingList, item);
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * only update nomal setting item ,pData[3]==1 set index 1 .pData[3]==2 set indext 0
     *
     * @param item
     * @param pData
     * @return
     */
    public ISettingItem updateNomalItem(ISettingItem item, byte[] pData) {
        if (pData[3] == 1) {
            item.setItemIndex(1);
        } else if (pData[3] == 2) {
            item.setItemIndex(0);
        } else {
            item = null;
        }
        return item;
    }

    //恢复车辆设置 0x00
    ISettingItem hw_reset = new SettingItem();
    //后视镜自动折叠 0x01
    ISettingItem hw_rear_mirror = new SettingItem();
    //倒车后雨刮辅助 0x02
    ISettingItem hw_wiper_help = new SettingItem();
    //遥控解锁 0x03
    ISettingItem hw_elec_unlock = new SettingItem();
    //行车自动落锁 0x04
    ISettingItem hw_run_auto_lock = new SettingItem();
    //熄火自动落锁 0x05
    ISettingItem hw_off_auto_lock = new SettingItem();
    //雨量关天窗设置 0x06
    ISettingItem hw_rain_win_set = new SettingItem();
    //解锁主动换气 0x07
    ISettingItem hw_unlock_auto_gas = new SettingItem();
    //解锁降窗通风 0x08
    ISettingItem hw_unlock_fall_win = new SettingItem();
    //空调自动干燥 0x09
    ISettingItem hw_air_auto_dry = new SettingItem();
    //前照灯延时 0x0A
    ISettingItem hw_front_light_delay = new SettingItem();
    //转向灯 0x0B
    ISettingItem hw_light_turn = new SettingItem();
    //胎压重置 0x0C
    ISettingItem hw_tire_reset = new SettingItem();
    //迎宾声音 0x0D
    ISettingItem hw_voice_welcome = new SettingItem();
    //仪表提示音声音 0x0E
    ISettingItem hw_voice_tips = new SettingItem();
    //报警提示音 0x0F
    ISettingItem hw_voice_warn = new SettingItem();
    //驻车自动解锁 0x10
    ISettingItem hw_stop_auto_unlock = new SettingItem();
    //空气净化系统自动开启 0x11
    ISettingItem hw_air_auto_clean = new SettingItem();
    //车窗延时 0x12
    ISettingItem hw_win_delay = new SettingItem();
    //侧窗灯功能 0x13
    ISettingItem hw_side_win_light = new SettingItem();
    //车窗遥控功能 0x14
    ISettingItem hw_win_elec = new SettingItem();
    //电喇叭声音 0x15
    ISettingItem hw_speaker_voice = new SettingItem();
    //解闭锁反馈方式 0x16
    ISettingItem hw_lock_unlock_mode = new SettingItem();
    //蓝牙电话降风速 0x17
    ISettingItem hw_bt_low_wind = new SettingItem();
    //日间行车灯 0x18
    ISettingItem hw_day_drive_light = new SettingItem();
    //氛围灯亮度 0x19
    ISettingItem hw_envlight_brightness = new SettingItem();
    //声控天窗 0x2F
    ISettingItem hw_vioce_control_sunroof = new SettingItem();
    //遥控天窗 0x30
    ISettingItem hw_remote_control_sunroof = new SettingItem();
    //雨量感应天窗 0x31
    ISettingItem hw_rain_sense_sunroof = new SettingItem();
    //氛围灯颜色 0x32
    ISettingItem hw_envlight_color = new SettingItem();
    //右侧盲区-转向灯自动激活 0x33
    ISettingItem item_right_blind_turnlight_auto = new SettingItem();
    //右侧盲区影像-前雷达自动激活 0x34
    ISettingItem item_right_blind_front_radar = new SettingItem();
    //驾驶模式记忆 0x35
    ISettingItem item_drive_mode_memory = new SettingItem();
    //氛围灯自动调节 0x36
    ISettingItem item_atmoslight_auto_ajust = new SettingItem();
    //氛围灯调节模式 0x37
    ISettingItem item_atmoslight_ajust_mode = new SettingItem();
    //音量 0x38
    ISettingItem item_volume = new SettingItem();
    //语言 0x39
    ISettingItem item_language = new SettingItem();
    //仪表风格 0x3A
    ISettingItem item_panel_theme = new SettingItem();
    //二次落锁 0x3B
    ISettingItem item_secondary_padlock = new SettingItem();

    ISettingItem itemLeftHeat = new SettingItem();
    String[][] strLeftHeat = {{getStr(R.string.str_to_switch)}, {"83029001"}};
    ISettingItem itemRightHeat = new SettingItem();
    String[][] strRightHeat = {{getStr(R.string.str_to_switch)}, {"83029101"}};

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    String[][] private_reset = {{""}, {"83020001"}};
    String[][] rear_miroor =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83020102", "83020101"}};

    String[][] wiper_help =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83020202", "83020201"}};

    String[][] lec_unlock =
            {{getStr(R.string.hw_gm_all_door), getStr(R.string.hw_gm_driver_door)}
                    , {"83020302", "83020301"}};

    String[][] un_auto_lock =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83020402", "83020401"}};
    String[][] off_auto_lock =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83020502", "83020501"}};

    String[][] rain_win_set =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83020602", "83020601"}};
    String[][] unlock_auto_gas =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83020702", "83020701"}};

    String[][] unlock_fall_win =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83020802", "83020801"}};

    String[][] air_auto_dry =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83020902", "83020901"}};

    String[][] front_light_delay =
            {{getStr(R.string.hw_gm_close), "10" + getStr(R.string.hw_time_unit_sec), "30" + getStr(R.string.hw_time_unit_sec), "60" + getStr(R.string.hw_time_unit_sec), "120" + getStr(R.string.hw_time_unit_sec)}
                    , {"83020A00", "83020A01", "83020A02", "83020A03", "83020A04"}};

    String[][] light_turn =
            {{getStr(R.string.hw_gm_close), "3" + getStr(R.string.hw_unit_times), "5" + getStr(R.string.hw_unit_times), "7" + getStr(R.string.hw_unit_times)}
                    , {"83020B00", "83020B01", "83020B02", "83020B03"}};

    String[][] tire_reset = {{""}, {"83020C01"}};

    String[][] voice_welcome =
            {{getStr(R.string.hw_chAn_voice_one), getStr(R.string.hw_chAn_voice_two), getStr(R.string.hw_chAn_voice_three)}
                    , {"83020D01", "83020D02", "83020D03"}};
    String[][] voice_tips =
            {{getStr(R.string.hw_chAn_voice_one), getStr(R.string.hw_chAn_voice_two), getStr(R.string.hw_chAn_voice_three)}
                    , {"83020E01", "83020E02", "83020E03"}};

    String[][] voice_warn =
            {{getStr(R.string.hw_chAn_voice_one), getStr(R.string.hw_chAn_voice_two), getStr(R.string.hw_chAn_voice_three)}
                    , {"83020F01", "83020F02", "83020F03"}};

    String[][] stop_auto_unlock =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83021002", "83021001"}};

    String[][] air_auto_clean =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83021102", "83021101"}};

    String[][] win_delay =
            {{getStr(R.string.hw_gm_close), "30" + getStr(R.string.hw_time_unit_sec), "60" + getStr(R.string.hw_time_unit_sec), "90" + getStr(R.string.hw_time_unit_sec), "120" + getStr(R.string.hw_time_unit_sec)}
                    , {"83021200", "83021201", "83021202", "83021203", "83021204"}};

    String[][] side_win_light =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83021302", "83021301"}};

    String[][] win_elec =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83021402", "83021401"}};

    String[][] speaker_voice =
            {{getStr(R.string.hw_chAn_find_unlock), getStr(R.string.hw_chAn_find_car), getStr(R.string.hw_chAn_unlock_door), getStr(R.string.hw_gm_close)}
                    , {"83021501", "83021502", "83021503", "83021504"}};

    String[][] lock_unlock_mode =
            {{getStr(R.string.hw_chAn_light_voice), getStr(R.string.hw_chAn_only_light), getStr(R.string.hw_chAn_only_voice)}
                    , {"83021601", "83021602", "83021603"}};

    String[][] bt_low_wind =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83021702", "83021701"}};

    String[][] day_drive_light =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83021802", "83021801"}};


    String[][] voice_sunroof =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83022F02", "83022F01"}};

    String[][] remote_sunroof =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023002", "83023001"}};

    String[][] rain_sunroof =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023102", "83023101"}};
    String[][] envlight_color =
            {{getStr(R.string.changan_red), getStr(R.string.changan_purple), getStr(R.string.changan_blue),
                    getStr(R.string.changan_white), getStr(R.string.changan_orange), getStr(R.string.changan_baolan),
                    getStr(R.string.changan_green)}
                    , {"83023201", "83023202", "83023203", "83023204", "83023205", "83023206", "83023207"}};
    String[][] envlight_brightness =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83021902", "83021901"}};
    String[][] right_vedio =
            {{getStr(R.string.hw_gm_close), getStr(R.string.str_turn_right), getStr(R.string.str_key_switch), getStr(R.string.hw_gm_open)}
                    , {"", "", "", ""}};
    String[][] secondary_padlock =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023B02", "83023B01"}};
    String[][] right_blind_turnlight_auto =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83023302", "83023301"}
            };
    String[][] right_blind_front_radar =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83023402", "83023401"}};

    String[][] drive_mode_memory =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83023502", "83023501"}};

    String[][] atmoslight_auto_adjust =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83023602", "83023601"}};

    String[][] atmoslight_ajust_mode =
            {{getStr(R.string.darker_when_running), getStr(R.string.off_when_running)},
                    {"83023701", "83023702"}};
    //
    String[][] volume =
            {{getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
                    {"83023801", "83023802", "83023803"}};
    //
    String[][] language =
            {{getStr(R.string.HDF1_CN), getStr(R.string.HDF1_EN)},
                    {"83023901", "83023902"}};
    //
    String[][] panel_theme =
            {{getStr(R.string.hw_gm_auto), getStr(R.string.classical), getStr(R.string.hw_bk_drive_sport), getStr(R.string.technology)},
                    {"83023A01", "83023A02", "83023A03", "83023A04"}};

    //补充遗漏的设置项
    ISettingItem item0x1A = new SettingItem();
    String[][] str0x1A =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83021A02", "83021A01"}};
    ISettingItem item0x1B = new SettingItem();
    String[][] str0x1B =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83021B02", "83021B01"}};
    ISettingItem item0x1C = new SettingItem();

    String[][] str0x1C =
            {{getStr(R.string.hw_gm_close), getStr(R.string.only_recognize_tip),
                    getStr(R.string.only_disappear_tip), getStr(R.string.recognition_disappear_tip),},
                    {"83021C00", "83021C01", "83021C02", "83021C03"}};
    ISettingItem item0x1D = new SettingItem();
    String[][] str0x1D =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83021D02", "83021D01"}};
    ISettingItem item0x1E = new SettingItem();
    String[][] str0x1E =
            {{getStr(R.string.High), getStr(R.string.yocto_standard), getStr(R.string.Low)},
                    {"83021E00", "83021E01", "83021E02"}};
    ISettingItem item0x1F = new SettingItem();
    String[][] str0x1F =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83021F02", "83021F01"}};
    ISettingItem item0x20 = new SettingItem();
    String[][] str0x20 =
            {{getStr(R.string.High), getStr(R.string.yocto_standard)},
                    {"83022000", "83022001"}};
    ISettingItem item0x21 = new SettingItem();
    String[][] str0x21 =
            {{getStr(R.string.only_early_warn), getStr(R.string.only_adjust),
                    getStr(R.string.early_warn_adjust), getStr(R.string.hw_gm_close)},
                    {"83022101", "83022102", "83022103", "83022104"}};
    ISettingItem item0x22 = new SettingItem();
    String[][] str0x22 =
            {{getStr(R.string.bnr_jp_sound), getStr(R.string.shaking),
                    getStr(R.string.sound_shake)},
                    {"83022201", "83022202", "83022203"}};
    ISettingItem item0x23 = new SettingItem();
    String[][] str0x23 =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022302", "83022301"}};
    ISettingItem item0x24 = new SettingItem();
    String[][] str0x24 =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022402", "83022401"}};
    ISettingItem item0x25 = new SettingItem();
    String[][] str0x25 =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022502", "83022501"}};
    ISettingItem item0x26 = new SettingItem();
    String[][] str0x26 =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022602", "83022601"}};
    ISettingItem item0x27 = new SettingItem();
    String[][] str0x27 =
            {{"0", "1", "2", "3", "4", "5", "6",},
                    {"83022700", "83022701", "83022702", "83022703", "83022704", "83022705", "83022706",}};
    ISettingItem item0x28 = new SettingItem();
    String[][] str0x28 =
            {{getStr(R.string.High), getStr(R.string.yocto_standard), getStr(R.string.Low)},
                    {"83022800", "83022801", "83022802"}};
    ISettingItem item0x29 = new SettingItem();
    String[][] str0x29 =
            {{"-10KM/H", "-9KM/H", "-8KM/H", "-7KM/H", "-6KM/H",
                    "-5KM/H", "-4KM/H", "-3KM/H", "-2KM/H", "-1KM/H",
                    "0M/H", "1KM/H", "2KM/H", "3KM/H", "4KM/H",
                    "5KM/H", "6KM/H", "7KM/H", "8KM/H", "9KM/H", "10KM/H",},
                    {"83022900", "83022901", "83022902", "83022903", "83022904",
                            "83022905", "83022906", "83022907", "83022908", "83022909",
                            "8302290A", "8302290B", "8302290C", "8302290D", "8302290E",
                            "8302290F", "83022910", "83022911", "83022912", "83022913", "83022914",}};
    ISettingItem item0x2A = new SettingItem();
    String[][] str0x2A =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022A02", "83022A01"}};
    ISettingItem item0x2B = new SettingItem();
    String[][] str0x2B =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022B02", "83022B01"}};
    ISettingItem item0x2C = new SettingItem();
    String[][] str0x2C =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022C02", "83022C01"}};
    ISettingItem item0x2D = new SettingItem();
    String[][] str0x2D =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022D02", "83022D01"}};
    ISettingItem item0x2E = new SettingItem();
    String[][] str0x2E =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022E02", "83022E01"}};
    //车型3专属
    ISettingItem item0x3C = new SettingItem();
    String[][] str0x3C = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"83023C02", "83023C01"}};
    ISettingItem item0x3D = new SettingItem();
    String[][] str0x3D = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"83023D02", "83023D01"}};
    ISettingItem item0x3E = new SettingItem();
    String[][] str0x3E = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"83023E02", "83023E01"}};
    ISettingItem item0x3F = new SettingItem();
    String[][] str0x3F = {
            {getStr(R.string.hw_cq_comfort), getStr(R.string.hw_cq_sport), getStr(R.string.BYD_cheap)},
            {"83023F01", "83023F02", "83023F03"}};
    ISettingItem item0x40 = new SettingItem();
    String[][] str0x40 = {
            {getStr(R.string.hw_cq_comfort), getStr(R.string.hw_cq_sport), getStr(R.string.portable)},
            {"83024001", "83024002", "83024003"}};
    ISettingItem item0x41 = new SettingItem();
    String[][] str0x41 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.ventilate), getStr(R.string.hw_gm_open)},
            {"83024101", "83024102", "83024103"}};
    ISettingItem item0x42 = new SettingItem();
    String[][] str0x42 = {
            {getStr(R.string.hw_cq_comfort), getStr(R.string.hw_cq_sport), getStr(R.string.BYD_cheap), getStr(R.string.custom)},
            {"83024201", "83024202", "83024203", "83024204"}};

    ISettingItem item0x43 = new SettingItem();
    String[][] str0x43 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.str_set_default), getStr(R.string.custom)},
            {"83024301", "83024302", "83024303"}};
    ISettingItem item0x44 = new SettingItem();
    String[][] str0x44 = {
            {"6:30", "7:00", "7:30", "8:00", "8:30", "9:00", "9:30", "10:00"
                    , "10:30", "11:00", "11:30", "12:00"},
            {"83024401", "83024402", "83024403", "83024404", "83024405"
                    , "83024406", "83024407", "83024408", "83024409"
                    , "8302440A", "8302440B", "8302440C"}};
    ISettingItem item0x45 = new SettingItem();
    String[][] str0x45 = {
            {"12:30", "13:00", "13:30", "14:00", "14:30", "15:00", "15:30", "16:00"
                    , "16:30", "17:00", "17:30", "18:00", "18:30"},
            {"83024501", "83024502", "83024503", "83024504", "83024505"
                    , "83024506", "83024507", "83024508", "83024509"
                    , "8302450A", "8302450B", "8302450C", "8302450D"}};

    ISettingItem item0x46 = new SettingItem();
    String[][] str0x46 = {
            {"19:00", "19:30", "20:00", "20:30", "21:00", "21:30", "22:00", "22:30"},
            {"83024601", "83024602", "83024603", "83024604", "83024605"
                    , "83024606", "83024607", "83024608"}};

    ISettingItem item0x47 = new SettingItem();
    String[][] str0x47 = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83024701", "83024702"},
    };
    ISettingItem item0x48 = new SettingItem();
    String[][] str0x48 = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83024801", "83024802"},
    };
    ISettingItem item0x49 = new SettingItem();
    String[][] str0x49 = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83024901", "83024902"},
    };

    ISettingItem item0x4A = new SettingItem();
    String[][] str0x4A = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83024A01", "83024A02"},
    };

    ISettingItem item0x4B = new SettingItem();
    String[][] str0x4B = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83024B01", "83024B02"},
    };

    ISettingItem item0x4C = new SettingItem();
    String[][] str0x4C = {
            {getStr(R.string.hw_gm_close), getStr(R.string.HDF1_30s), getStr(R.string.HDF1_60s), getStr(R.string.HDF1_120s)},
            {"83024C00", "83024C01", "83024C02", "83024C03"},
    };

    ISettingItem item0x4D = new SettingItem();
    String[][] str0x4D = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83024D01", "83024D02"},
    };

    ISettingItem item0x4E = new SettingItem();
    String[][] str0x4E = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83024E01", "83024E02"},
    };

    ISettingItem item0x4F = new SettingItem();
    String[][] str0x4F = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83024F01", "83024F02"},
    };

    ISettingItem item0x50 = new SettingItem();
    String[][] strArray0x50 = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83025001", "83025002"},
    };

    ISettingItem item0x51 = new SettingItem();
    String[][] strArray0x51 = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83025101", "83025102"},
    };

    ISettingItem item0x52 = new SettingItem();
    String[][] strArray0x52 = {
            {getStr(R.string.NormalMode), getStr(R.string.Eco), getStr(R.string.sports)},
            {"83025201", "83025202", "83025202"},
    };

    ISettingItem item_air_type = new SettingItem();
    String[][] str0x80 = {
            {getStr(R.string.hw_gm_mannual), getStr(R.string.hw_gm_auto)},
            {"83028001", "83028002"},
    };

    //右视开关
    ISettingItem item_right_vedio = new SettingItem();
    int mHaveRightVedio = 0;

    ISettingItem item_timeWaring = new SettingItem();
    String[][] str_timeWaring = {
            {""},
            {""},
    };
    ISettingItem item_starHour = new SettingItem();
    ISettingItem item_starMin = new SettingItem();
    ISettingItem item_endHour = new SettingItem();
    ISettingItem item_endMin = new SettingItem();

    ISettingItem item_8402 = new SettingItem();
    String[][] str_8402 = {
            {getStr(R.string.strong), getStr(R.string.Weak)},
            {"84020201", "84020202"},
    };

    ISettingItem item_8403 = new SettingItem();
    String[][] str_8403 = {
            {getStr(R.string.open), getStr(R.string.close)},
            {"84020301", "84020302"},
    };

    ISettingItem item_8404 = new SettingItem();
    String[][] str_8404 = {
            {getStr(R.string.str_long_battery), getStr(R.string.str_long_cruising_range)},
            {"8402043C", "84020464"},
    };

    ISettingItem item_8405 = new SettingItem();
    String[][] str_8405 = {
            {"8A", "10A", "16A", "32A"},
            {"84020508", "8402050A", "84020510", "84020520"},
    };

    ISettingItem item_8354 = new SettingItem();
    String[][] str_8354 = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83025401", "83025402"},
    };

    ISettingItem item_8355 = new SettingItem();
    String[][] str_8355 = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83025501", "83025502"},
    };

    ISettingItem item_8356 = new SettingItem();
    String[][] str_8356 = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83025601", "83025602"},
    };

    ISettingItem item_8357 = new SettingItem();
    String[][] str_8357 = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83025701", "83025702"},
    };

    ISettingItem item_8358 = new SettingItem();
    String[][] str_8358 = {
            {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
            {"83025801", "83025802"},
    };


    /**
     * 关键信息：add by lhr
     * 睿志诚反馈 设置项可根据0x52 是否接收到有相关设置项 决定显示与否  .ReadSettingInfo 处理是否显示设置项。
     */
    private void initSetting() {
        hw_reset.setItemTitle(getStr(R.string.hw_chAn_reset));
        hw_reset.setItemDialogStr(private_reset);
        hw_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        //后视镜自动折叠
        hw_rear_mirror.setItemTitle(getStr(R.string.hw_chAn_rear_mirror));
        hw_rear_mirror.setItemDialogStr(rear_miroor);

        //倒车后雨刮辅助
        hw_wiper_help.setItemTitle(getStr(R.string.hw_chAn_bkc_wriper_help));
        hw_wiper_help.setItemDialogStr(wiper_help);
        //遥控解锁
        hw_elec_unlock.setItemTitle(getStr(R.string.hw_chAn_elec_unlock));
        hw_elec_unlock.setItemDialogStr(lec_unlock);
        //行车自动落锁
        hw_run_auto_lock.setItemTitle(getStr(R.string.hw_chAn_run_auto_lock));
        hw_run_auto_lock.setItemDialogStr(un_auto_lock);

        hw_off_auto_lock.setItemTitle(getStr(R.string.hw_chAn_off_auto_lock));
        hw_off_auto_lock.setItemDialogStr(off_auto_lock);

        hw_rain_win_set.setItemTitle(getStr(R.string.hw_chAn_rain_close_win));
        hw_rain_win_set.setItemDialogStr(rain_win_set);

        hw_unlock_auto_gas.setItemTitle(getStr(R.string.hw_chAn_unlock_auto_gas));
        hw_unlock_auto_gas.setItemDialogStr(unlock_auto_gas);

        hw_unlock_fall_win.setItemTitle(getStr(R.string.hw_chAn_unlock_fall_win));
        hw_unlock_fall_win.setItemDialogStr(unlock_fall_win);

        hw_air_auto_dry.setItemTitle(getStr(R.string.hw_chAn_auto_dry));
        hw_air_auto_dry.setItemDialogStr(air_auto_dry);

        hw_front_light_delay.setItemTitle(getStr(R.string.hw_chAn_front_light_delay));
        hw_front_light_delay.setItemDialogStr(front_light_delay);

        hw_light_turn.setItemTitle(getStr(R.string.hw_chAn_turn));
        hw_light_turn.setItemDialogStr(light_turn);


        hw_tire_reset.setItemTitle(getStr(R.string.hw_chAn_tire_reset));
        hw_tire_reset.setItemDialogStr(tire_reset);
        hw_tire_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        hw_voice_welcome.setItemTitle(getStr(R.string.hw_chAn_voice_welcome));
        hw_voice_welcome.setItemDialogStr(voice_welcome);

        hw_voice_warn.setItemTitle(getStr(R.string.hw_chAn_voice_warn));
        hw_voice_warn.setItemDialogStr(voice_warn);

        hw_voice_tips.setItemTitle(getStr(R.string.hw_chAn_voice_tips));
        hw_voice_tips.setItemDialogStr(voice_tips);

        hw_stop_auto_unlock.setItemTitle(getStr(R.string.hw_chAn_stop_auto_unlock));
        hw_stop_auto_unlock.setItemDialogStr(stop_auto_unlock);

        hw_air_auto_clean.setItemTitle(getStr(R.string.hw_chAn_air_clean_sys));
        hw_air_auto_clean.setItemDialogStr(air_auto_clean);

        hw_win_delay.setItemTitle(getStr(R.string.hw_chAn_win_delay));
        hw_win_delay.setItemDialogStr(win_delay);

        hw_side_win_light.setItemTitle(getStr(R.string.hw_chAn_side_win_light));
        hw_side_win_light.setItemDialogStr(side_win_light);

        hw_win_elec.setItemTitle(getStr(R.string.hw_chAn_win_elec));
        hw_win_elec.setItemDialogStr(win_elec);

        hw_speaker_voice.setItemTitle(getStr(R.string.hw_chAn_speaker_tips));
        hw_speaker_voice.setItemDialogStr(speaker_voice);

        hw_lock_unlock_mode.setItemTitle(getStr(R.string.hw_chAn_lock_unlock_mode));
        hw_lock_unlock_mode.setItemDialogStr(lock_unlock_mode);

        hw_bt_low_wind.setItemTitle(getStr(R.string.hw_chAn_bt_slow_winspeed));
        hw_bt_low_wind.setItemDialogStr(bt_low_wind);

        hw_day_drive_light.setItemTitle(getStr(R.string.hw_chAn_day_light));
        hw_day_drive_light.setItemDialogStr(day_drive_light);

        //
        hw_vioce_control_sunroof.setItemTitle(getStr(R.string.changan_voice_sunroof));
        hw_vioce_control_sunroof.setItemDialogStr(voice_sunroof);
        hw_remote_control_sunroof.setItemTitle(getStr(R.string.changan_remote_sunroof));
        hw_remote_control_sunroof.setItemDialogStr(remote_sunroof);
        hw_rain_sense_sunroof.setItemTitle(getStr(R.string.changan_rain_sunroof));
        hw_rain_sense_sunroof.setItemDialogStr(rain_sunroof);
        hw_envlight_brightness.setItemTitle(getStr(R.string.changan_enlight_brightness));
        hw_envlight_brightness.setItemDialogStr(envlight_brightness);
        hw_envlight_color.setItemTitle(getStr(R.string.changan_envlight_color));
        hw_envlight_color.setItemDialogStr(envlight_color);

        int value = (Integer) mSharedPreferencesUtil.get(RIGHT_VIDEO_TYPE, 0);
        item_right_vedio.setItemDialogStr(right_vedio);
        item_right_vedio.setItemIndex(value);
        mHaveRightVedio = value;
        item_right_vedio.setItemTitle(getStr(R.string.honda_right_video));
        item_right_vedio.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

        item_secondary_padlock.setItemTitle(getStr(R.string.str_secondary_padlock));
        item_secondary_padlock.setItemDialogStr(secondary_padlock);

        item_right_blind_turnlight_auto.setItemTitle(getStr(R.string.right_blind_turnlight_auto));
        item_right_blind_turnlight_auto.setItemDialogStr(right_blind_turnlight_auto);
        //
        item_right_blind_front_radar.setItemTitle(getStr(R.string.right_blind_front_radar));
        item_right_blind_front_radar.setItemDialogStr(right_blind_front_radar);
        //
        item_drive_mode_memory.setItemTitle(getStr(R.string.drive_mode_memory));
        item_drive_mode_memory.setItemDialogStr(drive_mode_memory);
        //
        item_atmoslight_auto_ajust.setItemTitle(getStr(R.string.atmoslight_auto_ajust));
        item_atmoslight_auto_ajust.setItemDialogStr(atmoslight_auto_adjust);
        //
        item_atmoslight_ajust_mode.setItemTitle(getStr(R.string.atmoslight_ajust_mode));
        item_atmoslight_ajust_mode.setItemDialogStr(atmoslight_ajust_mode);
        //
        item_volume.setItemTitle(getStr(R.string.volume));
        item_volume.setItemDialogStr(volume);
        //
        item_language.setItemTitle(getStr(R.string.Doblo_Language));
        item_language.setItemDialogStr(language);
        //
        item_panel_theme.setItemTitle(getStr(R.string.panel_theme));
        item_panel_theme.setItemDialogStr(panel_theme);

        //补充设置项定义
        item0x1A.setItemTitle(getStr(R.string.AutomaticHighBeams));
        item0x1A.setItemDialogStr(str0x1A);
        item0x1B.setItemTitle(getStr(R.string.integrated_adaptive_cruise));
        item0x1B.setItemDialogStr(str0x1B);
        item0x1C.setItemTitle(getStr(R.string.target_wanring_tone));
        item0x1C.setItemDialogStr(str0x1C);
        item0x1D.setItemTitle(getStr(R.string.front_collision_early_warning));
        item0x1D.setItemDialogStr(str0x1D);
        item0x1E.setItemTitle(getStr(R.string.front_collision_early_warning_sensitivity));
        item0x1E.setItemDialogStr(str0x1E);
        item0x1F.setItemTitle(getStr(R.string.auto_emergency_brake));
        item0x1F.setItemDialogStr(str0x1F);
        item0x20.setItemTitle(getStr(R.string.lane_assist_sensitivity));
        item0x20.setItemDialogStr(str0x20);
        item0x21.setItemTitle(getStr(R.string.lane_assist_fuction));
        item0x21.setItemDialogStr(str0x21);
        item0x22.setItemTitle(getStr(R.string.lane_assist_warning_way));
        item0x22.setItemDialogStr(str0x22);
        item0x23.setItemTitle(getStr(R.string.lane_assist_speed_limit));
        item0x23.setItemDialogStr(str0x23);
        item0x24.setItemTitle(getStr(R.string.lane_assist_over_speed_warn));
        item0x24.setItemDialogStr(str0x24);

        item0x25.setItemTitle(getStr(R.string.str_360_low_speed_turn));
        item0x25.setItemDialogStr(str0x25);
        item0x26.setItemTitle(getStr(R.string.str_360_front_radar_auto_active));
        item0x26.setItemDialogStr(str0x26);

        item0x27.setItemTitle(getStr(R.string.jac_atmos_lamp_level));
        item0x27.setItemDialogStr(str0x27);
        item0x28.setItemTitle(getStr(R.string.lane_assist_shaking_strength));
        item0x28.setItemDialogStr(str0x28);
        item0x29.setItemTitle(getStr(R.string.lane_assist_over_speed_offset));
        item0x29.setItemDialogStr(str0x29);
        item0x2A.setItemTitle(getStr(R.string.lane_assist_overspeed_warning_tone));
        item0x2A.setItemDialogStr(str0x2A);
        item0x2B.setItemTitle(getStr(R.string.rear_warning_plying_assist));
        item0x2B.setItemDialogStr(str0x2B);
        item0x2C.setItemTitle(getStr(R.string.rear_warning_backcar_warn));
        item0x2C.setItemDialogStr(str0x2C);
        item0x2D.setItemTitle(getStr(R.string.rear_warning_rear_ended_warn));
        item0x2D.setItemDialogStr(str0x2D);
        item0x2E.setItemTitle(getStr(R.string.rear_warning_rear_ended_sound));
        item0x2E.setItemDialogStr(str0x2E);
        //
        item0x3C.setItemTitle(getStr(R.string.Intelligentwelcomelight));
        item0x3C.setItemDialogStr(str0x3C);
        item0x3D.setItemTitle(getStr(R.string.lock_auto_close_window2));
        item0x3D.setItemDialogStr(str0x3D);
        item0x3E.setItemTitle(getStr(R.string.only_driver_door_unlock));
        item0x3E.setItemDialogStr(str0x3E);
        item0x3F.setItemTitle(getStr(R.string.customized_driving_power_mode));
        item0x3F.setItemDialogStr(str0x3F);
        item0x40.setItemTitle(getStr(R.string.customized_driving_turn_mode));
        item0x40.setItemDialogStr(str0x40);
        item0x41.setItemTitle(getStr(R.string.shortcut_window));
        item0x41.setItemDialogStr(str0x41);
        item0x42.setItemTitle(getStr(R.string.shortcut_driving_mode));
        item0x42.setItemDialogStr(str0x42);

        item0x43.setItemTitle(getStr(R.string.str_air_pre_adjust));
        item0x43.setItemDialogStr(str0x43);

        item0x44.setItemTitle(getStr(R.string.str_air_adjust_am));
        item0x44.setItemDialogStr(str0x44);

        item0x45.setItemTitle(getStr(R.string.str_air_adjust_pm));
        item0x45.setItemDialogStr(str0x45);

        item0x46.setItemTitle(getStr(R.string.str_air_adjust_nm));
        item0x46.setItemDialogStr(str0x46);

        item0x47.setItemTitle(getStr(R.string.lamp_set_atmosphere_lamp));
        item0x47.setItemDialogStr(str0x47);
        item0x48.setItemTitle(getStr(R.string.lamp_set_atmos_lamp_link_music));
        item0x48.setItemDialogStr(str0x48);
        item0x49.setItemTitle(getStr(R.string.car_set_wireless_charging));
        item0x49.setItemDialogStr(str0x49);
        item0x4A.setItemTitle(getStr(R.string.str_setting_breathing_light));
        item0x4A.setItemDialogStr(str0x4A);

        item0x4B.setItemTitle(getStr(R.string.hw_gm_light_setting) + "-" + getStr(R.string.Peugeot_WelcomeLight));
        item0x4B.setItemDialogStr(str0x4B);
        item0x4C.setItemTitle(getStr(R.string.hw_gm_light_setting) + "-" + getStr(R.string.company_home));
        item0x4C.setItemDialogStr(str0x4C);
        item0x4D.setItemTitle(getStr(R.string.str_smart_key_unlock));
        item0x4D.setItemDialogStr(str0x4D);
        item0x4E.setItemTitle(getStr(R.string.str_smart_key_lockout));
        item0x4E.setItemDialogStr(str0x4E);
        item0x4F.setItemTitle(getStr(R.string.str_air_timed_ventilation));
        item0x4F.setItemDialogStr(str0x4F);
        item0x50.setItemTitle(getStr(R.string.str_electronic_stability_system));
        item0x50.setItemDialogStr(strArray0x50);
        item0x51.setItemTitle(getStr(R.string.str_park_assist_front));
        item0x51.setItemDialogStr(strArray0x51);
        item0x52.setItemTitle(getStr(R.string.letin_driving_mode));
        item0x52.setItemDialogStr(strArray0x52);

        int air_type_value = (Integer) mSharedPreferencesUtil.get(AIR_TYPE, 1);
        item_air_type.setItemTitle(getStr(R.string.air_type));
        item_air_type.setItemDialogStr(str0x80);
        item_air_type.setItemIndex(air_type_value - 1);

        item_timeWaring.setItemTitle(getStr(R.string.str_appointment_time_warning));
        item_timeWaring.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);
        item_timeWaring.setItemDialogStr(str_timeWaring);

        item_starHour.setItemTitle(getStr(R.string.hwt_begin_hour));
        item_starHour.setItemTitle(getStr(R.string.hwt_begin_hour));
        item_starHour.setShowValue("0");
        item_starHour.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);

        item_starMin.setItemTitle(getStr(R.string.hwt_begin_min));
        item_starMin.setItemTitle(getStr(R.string.hwt_begin_min));
        item_starMin.setShowValue("0");
        item_starMin.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);

        item_endHour.setItemTitle(getStr(R.string.hwt_end_hour));
        item_endHour.setItemTitle(getStr(R.string.hwt_end_hour));
        item_endHour.setShowValue("0");
        item_endHour.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);

        item_endMin.setItemTitle(getStr(R.string.hwt_end_min));
        item_endMin.setItemTitle(getStr(R.string.hwt_end_min));
        item_endMin.setShowValue("0");
        item_endMin.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);

        item_8402.setItemTitle(getStr(R.string.str_energy_recovery));
        item_8402.setItemDialogStr(str_8402);

        item_8403.setItemTitle(getStr(R.string.letin_creep_switc));
        item_8403.setItemDialogStr(str_8403);

        item_8404.setItemTitle(getStr(R.string.str_adjustable_charging_current));
        item_8404.setItemDialogStr(str_8404);

        item_8405.setItemTitle(getStr(R.string.str_charging_current_adjustable));
        item_8405.setItemDialogStr(str_8405);

        itemLeftHeat.setItemTitle(getStr(R.string.GolfLeftseatheating));
        itemLeftHeat.setItemDialogStr(strLeftHeat);

        itemRightHeat.setItemTitle(getStr(R.string.GolfRightseatheating));
        itemRightHeat.setItemDialogStr(strRightHeat);

        item_8354.setItemTitle(getStr(R.string.long_range_setting));
        item_8354.setItemDialogStr(str_8354);

        item_8355.setItemTitle(getStr(R.string.fast_lower_tempreture));
        item_8355.setItemDialogStr(str_8355);

        item_8356.setItemTitle(getStr(R.string.defog_defrost));
        item_8356.setItemDialogStr(str_8356);

        item_8357.setItemTitle(getStr(R.string.one_click_warm));
        item_8357.setItemDialogStr(str_8357);

        item_8358.setItemTitle(getStr(R.string.care_of_baby));
        item_8358.setItemDialogStr(str_8358);

        settingList.clear();
        //所有车型 设置项
        settingList = addToSettingItem(settingList, item_air_type);
        settingList = addToSettingItem(settingList, item_right_vedio);
        settingList = addToSettingItem(settingList, hw_reset);
        settingList = addToSettingItem(settingList, hw_rear_mirror);
        settingList = addToSettingItem(settingList, hw_wiper_help);
        settingList = addToSettingItem(settingList, hw_elec_unlock);
        settingList = addToSettingItem(settingList, hw_run_auto_lock);
        settingList = addToSettingItem(settingList, hw_off_auto_lock);
        settingList = addToSettingItem(settingList, hw_rain_win_set);
        settingList = addToSettingItem(settingList, hw_unlock_auto_gas);
        settingList = addToSettingItem(settingList, hw_unlock_fall_win);
        settingList = addToSettingItem(settingList, hw_air_auto_dry);
        settingList = addToSettingItem(settingList, hw_front_light_delay);
        settingList = addToSettingItem(settingList, hw_light_turn);
        settingList = addToSettingItem(settingList, hw_tire_reset);
        settingList = addToSettingItem(settingList, hw_voice_welcome);
        settingList = addToSettingItem(settingList, hw_voice_tips);
        settingList = addToSettingItem(settingList, hw_voice_warn);
        settingList = addToSettingItem(settingList, hw_stop_auto_unlock);
        settingList = addToSettingItem(settingList, hw_day_drive_light);
        settingList = addToSettingItem(settingList, item_drive_mode_memory);
        settingList = addToSettingItem(settingList, item_volume);
        settingList = addToSettingItem(settingList, item_language);
        settingList = addToSettingItem(settingList, item_secondary_padlock);

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19V7) {
            settingList = addToSettingItem(settingList, itemLeftHeat);
            settingList = addToSettingItem(settingList, itemRightHeat);
        } else if (AutoCanBusType.eCBT_RAISE_CHANGAN_19CS15 == CanApp.getCanBusType()) {
            settingList = addToSettingItem(settingList, hw_tire_reset);
        } else if (AutoCanBusType.eCBT_RAISE_CHANGAN_21CS15 == CanApp.getCanBusType()) {
            settingList = addToSettingItem(settingList, item_timeWaring);
            settingList = addToSettingItem(settingList, item_starHour);
            settingList = addToSettingItem(settingList, item_starMin);
            settingList = addToSettingItem(settingList, item_endHour);
            settingList = addToSettingItem(settingList, item_endMin);
            settingList = addToSettingItem(settingList, item_8402);
            settingList = addToSettingItem(settingList, item_8403);
            settingList = addToSettingItem(settingList, item_8404);
            settingList = addToSettingItem(settingList, item_8405);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22_BENBEN_High) {
            settingList = addToSettingItem(settingList, hw_air_auto_dry);
            settingList = addToSettingItem(settingList, item0x4C);
            settingList = addToSettingItem(settingList, item_8354);
            settingList = addToSettingItem(settingList, item_8355);
            settingList = addToSettingItem(settingList, item_8356);
            settingList = addToSettingItem(settingList, item_8357);
            settingList = addToSettingItem(settingList, item_8358);
            settingList = addToSettingItem(settingList, item_starHour);
            settingList = addToSettingItem(settingList, item_starMin);
            settingList = addToSettingItem(settingList, item_endHour);
            settingList = addToSettingItem(settingList, item_endMin);
            settingList = addToSettingItem(settingList, item_8402);
            settingList = addToSettingItem(settingList, item_8403);
            settingList = addToSettingItem(settingList, item_8404);
            settingList = addToSettingItem(settingList, item_8405);
        }

        menuSetting.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    ISettingItem right_light = new SettingItem();
    ISettingItem left_light = new SettingItem();
    ISettingItem rear_fog_light = new SettingItem();
    ISettingItem front_fog_light = new SettingItem();
    ISettingItem far_light = new SettingItem();
    ISettingItem near_light = new SettingItem();
    ISettingItem show_light = new SettingItem();

    ArrayList<ISettingItem> lightList = new ArrayList<ISettingItem>();
    IMenuItem menu_light_info = new MenuItem();
    String[][] str_open_close =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"", ""}};

    private void initLight() {
        right_light.setItemTitle(getStr(R.string.hw_chAn_right_light));
        right_light.setItemDialogStr(str_open_close);
        right_light.setItemType(MyContants.SETTING_NO_DIALOG);

        left_light.setItemTitle(getStr(R.string.hw_chAn_left_light));
        left_light.setItemDialogStr(str_open_close);
        left_light.setItemType(MyContants.SETTING_NO_DIALOG);

        rear_fog_light.setItemTitle(getStr(R.string.hw_chAn_rear_fog_light));
        rear_fog_light.setItemDialogStr(str_open_close);
        rear_fog_light.setItemType(MyContants.SETTING_NO_DIALOG);

        front_fog_light.setItemTitle(getStr(R.string.hw_chAn_front_fog_light));
        front_fog_light.setItemDialogStr(str_open_close);
        front_fog_light.setItemType(MyContants.SETTING_NO_DIALOG);

        far_light.setItemTitle(getStr(R.string.hw_chAn_far_light));
        far_light.setItemDialogStr(str_open_close);
        far_light.setItemType(MyContants.SETTING_NO_DIALOG);

        near_light.setItemTitle(getStr(R.string.hw_chAn_near_light));
        near_light.setItemDialogStr(str_open_close);
        near_light.setItemType(MyContants.SETTING_NO_DIALOG);

        show_light.setItemTitle(getStr(R.string.hw_chAn_show_light));
        show_light.setItemDialogStr(str_open_close);
        show_light.setItemType(MyContants.SETTING_NO_DIALOG);

        lightList.clear();
        lightList = addToSettingItem(lightList, right_light);
        lightList = addToSettingItem(lightList, left_light);
        lightList = addToSettingItem(lightList, rear_fog_light);
        lightList = addToSettingItem(lightList, front_fog_light);
        lightList = addToSettingItem(lightList, far_light);
        lightList = addToSettingItem(lightList, near_light);
        lightList = addToSettingItem(lightList, show_light);

        menu_light_info.setMenuTitle(getStr(R.string.hw_chAn_menu_light));
        menu_light_info.setSettingItem(lightList);

        allMenu = addToMenu(allMenu, menu_light_info);
    }

    public final String RIGHT_VIDEO_TYPE = "changan_right_vedio";
    public final String AIR_TYPE = "changan_air_type";

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.honda_right_video))) {
            item_right_vedio.setItemIndex(which);
            mSharedPreferencesUtil.put(RIGHT_VIDEO_TYPE, which);
            mHaveRightVedio = which;

        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.air_type))) {
            item_air_type.setItemIndex(which);
            mSharedPreferencesUtil.put(AIR_TYPE, which + 1);
            if (which == 0) {

            } else if (which == 1) {

            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadLightInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        right_light.setItemIndex(Util.getData(pData[2], 6, 6));
        left_light.setItemIndex(Util.getData(pData[2], 5, 5));
        rear_fog_light.setItemIndex(Util.getData(pData[2], 4, 4));
        front_fog_light.setItemIndex(Util.getData(pData[2], 3, 3));
        far_light.setItemIndex(Util.getData(pData[2], 2, 2));
        near_light.setItemIndex(Util.getData(pData[2], 1, 1));
        show_light.setItemIndex(Util.getData(pData[2], 0, 0));

        initLight();


        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadBackLight(byte[] pData, int size) {
        // TODO Auto-generated method stub
        float light = ((float) 100 / (float) 21) * Util.get1byteToShort(pData[2]);

        if (light >= 0 && light <= 100) {
            handleCanIlluminPWM((int) light);
        }
        //方向盘转角
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadTpmsWarnInfo(byte[] pData, int size) {
        if (tpmsList.size() < 5) {
            return;
        }
        try {
            dealTpmsWarn(pData[2], MyContants.TYRE_FRONT_LEFT);
            dealTpmsWarn(pData[3], MyContants.TYRE_FRONT_RIGHT);
            dealTpmsWarn(pData[4], MyContants.TYRE_REAR_LEFT);
            dealTpmsWarn(pData[5], MyContants.TYRE_REAR_RIGHT);

        } catch (Exception e) {
            // TODO: handle exception
            Log.i(TAG, "tpms err " + e.getMessage());
        }

    }

    private void dealTpmsWarn(byte warn, int index) {
        String msg = "";


        if (Util.getData(warn, 0, 0) == 0x01) {
            msg = msg + getStr(R.string.hw_tire_bar_high) + '\n';
        }

        if (Util.getData(warn, 1, 1) == 0x01) {
            msg = msg + getStr(R.string.hw_tire_bar_low) + '\n';
        }

        if (Util.getData(warn, 2, 2) == 0x01) {
            msg = msg + getStr(R.string.hw_tire_bar_err) + '\n';
        }

        if (Util.getData(warn, 3, 3) == 0x01) {
            msg = msg + getStr(R.string.hw_tire_temp_err) + '\n';
        }

        if (Util.getData(warn, 4, 4) == 0x01) {
            msg = msg + getStr(R.string.str_rapid_leak) + '\n';
        }
        if (Util.getData(warn, 5, 5) == 0x01) {
            msg = msg + getStr(R.string.str_sensor_loss) + '\n';
        }

        if (Util.getData(warn, 6, 6) == 0x01) {
            msg = msg + getStr(R.string.str_sensor_battery_low) + '\n';
        }

        if (Util.getData(warn, 7, 7) == 0x01) {
            msg = msg + getStr(R.string.str_sensor_fault) + '\n';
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

    private void ReadTpmsInfo(byte[] pData, int size) {
        //左前胎压处理
        tpmsList.clear();
        //String pressMsg = "";
        Log.i(TAG, "" + dealTheBar(pData[6]) + " bar");

        front_left_tpms.setPressureStr(dealTheBar(pData[6]) + " bar");
        front_left_tpms.setTempStr(dealTheTemp(pData[2]) + "℃");
        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        //front_left_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(front_left_tpms);

        //pressMsg = "";
        front_right_tpms.setPressureStr(dealTheBar(pData[7]) + " bar");
        front_right_tpms.setTempStr(dealTheTemp(pData[3]) + "℃");
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        //front_right_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(front_right_tpms);

        //pressMsg = "";
        rear_left_tpms.setPressureStr(dealTheBar(pData[8]) + " bar");
        rear_left_tpms.setTempStr(dealTheTemp(pData[4]) + "℃");
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        //rear_left_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(rear_left_tpms);

        //pressMsg = "";
        rear_right_tpms.setPressureStr(dealTheBar(pData[9]) + " bar");
        rear_right_tpms.setTempStr(dealTheTemp(pData[5]) + "℃");
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        //rear_right_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(rear_right_tpms);

        //pressMsg = "";
        bk_tpms.setPressureStr("_._");
        bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
        //bk_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(bk_tpms);

        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);

    }

    private float dealTheBar(byte pData) {
        return Util.floatCutOne((float) ((float) Util.get1byteToShort(pData) / 70 - 0.1));
    }

    private float dealTheTemp(byte pData) {
        return Util.floatCutOne(Util.get1byteToShort(pData) - 40);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadFrontRadar(byte[] pData, int size) {

        mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
        mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
        mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3]);
        mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4]);
        mFrontRadarView.mFrontRight = getRadarLevel(pData[5]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }

    }

    /**
     * @param pData
     * @param size
     */
    private void ReadRearRadar(byte[] pData, int size) {

        mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
        mFrontRadarView.mRearLeft = getRadarLevel(pData[2]);
        mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3]);
        mFrontRadarView.mRearMidRight = getRadarLevel(pData[4]);
        mFrontRadarView.mRearRight = getRadarLevel(pData[5]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }

    }

    int old_outdoor_data = 0;

    private void ReadAirInfo(byte[] pData, int size) {
        if (Util.getData(pData[2], 5) == 1) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }
        air_obj.autoMode(Util.getData(pData[2], 4, 4));
        air_obj.AC(Util.getData(pData[2], 3, 3));
        if (Util.getData(pData[2], 2, 2) == 1) {
            air_obj.cycleMode(1);//in
            air_obj.setInnerCycle(1);
            air_obj.setOuterCycle(0);
        } else {
            air_obj.cycleMode(2);//out
            air_obj.setInnerCycle(0);
            air_obj.setOuterCycle(1);
        }

        air_obj.frontDisFog(Util.getData(pData[2], 1, 1));
        air_obj.rearDisFog(Util.getData(pData[2], 0, 0));
        air_obj.rear(Util.getData(pData[2], 6));

        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[3]);
        air_obj.windMode(dealWindMode(pData[4]));
        if (air_obj.getWind_level() > 0) {
            air_obj.airPower(1);
        } else {
            air_obj.airPower(0);
        }
        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LOW");
            air_obj.setRightTemp("LOW");
        } else if ((pData[5] & 0xFF) == 0x1E) {
            air_obj.setLeftTemp("HI");
            air_obj.setRightTemp("HI");
        } else {
            float temp = (float) (18 + (pData[5] - 1) * 0.5);
            air_obj.setLeftTemp("" + temp + "℃");
            air_obj.setRightTemp("" + temp + "℃");
        }
//	       		 air_obj.setRightTemp("ONE");

        if (CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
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
    private void readAngleInfo(byte[] pData) {

        int eps = Util.get2byteToInt(pData[2], pData[3]);

        int direction = 0;

        if (Util.getData(pData[2], 7, 7) == 1) {
            direction = -1;
            //Log.i(TAG, "eps in right "+eps);
            eps = (eps - 60000) / 100;
            eps = 54 - eps;
        } else {
            eps = Util.get2byteToInt(pData[2], pData[3]);
            // Log.i(TAG, "eps in left "+eps);
            direction = 1;
            eps = eps / 100;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    //车门数据有变化才刷新
    int old_door_data;
    int old_backcar;

    private void ReadDoorInfo(byte[] pData, int size) {
        mDoorView.mFront = Util.getData(pData[2], 0, 0);
        mDoorView.mRear = Util.getData(pData[2], 1, 1);
        mDoorView.mRearLeft = Util.getData(pData[2], 3, 3);
        mDoorView.mRearRight = Util.getData(pData[2], 2, 2);
        mDoorView.mFrontLeft = Util.getData(pData[2], 5, 5);
        mDoorView.mFrontRight = Util.getData(pData[2], 4, 4);
        mDoorView.mLouver = Util.getData(pData[2], 6, 6);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight
                + mDoorView.mLouver;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[2], 0, 6)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[2], 0, 6);

        mCanbusData.setRemindMile(Util.get2byteToInt(pData[3], pData[4]));
        if (mCanbusData.getRemindMile() != 0) {
            mCanbusData.CanVersion = versionString + "     " + getStr(R.string.changan_remain_oil) + mCanbusData.getRemindMile() + "KM";
            mCanbusData.setRefreshType(CanBaseData.CanVersionType);
            NotifyUI(mCanbusData, pData[1]);
        } else {
            mCanbusData.CanVersion = versionString;
            mCanbusData.setRefreshType(CanBaseData.CanVersionType);
            NotifyUI(mCanbusData, pData[1]);
        }

    }

    /**
     * @param pData
     * @param size
     */
    private void ReadKeyInfo(byte[] pData, int size) {
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }

    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x00:
                return MyContants.WM_PARALLEL;
            case 0x01:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x02:
                return MyContants.WM_DOWN;
            case 0x03:
                return MyContants.WM_UP;
            case 0x04:
                return MyContants.WM_UP_DOWN;

//		case 0x05:
//			return MyContants.WM_UP;
//		case 0x06:
//			return MyContants.WM_UP;
//		case 0x07:
//			return MyContants.WM_UP_PARALLEL_DOWN;

        }
        return 0;
    }

    /**
     * @param pData
     * @param size
     */
    String versionString = "";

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
        if (mCanbusData.getRemindMile() != 0) {
            mCanbusData.CanVersion = isoString + "     " + getStr(R.string.changan_remain_oil) + mCanbusData.getRemindMile() + "KM";
        } else {
            mCanbusData.CanVersion = isoString;
        }
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
        versionString = isoString;
    }

    String old_title = "";
    String old_artist = "";

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        if (AutoCanBusType.eCBT_RAISE_CHANGAN_18_20_CS75 == CanApp.getCanBusType()) {

            sendMediaInfo();
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            if (mTitle != null) {
                if (mTitle.length() > 23) {
                    mTitle = mTitle.substring(0, 22) + "...";
                }
            }
            int length_title = 0;
            try {
                length_title = mTitle.getBytes("UTF-8").length;

            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            byte[] title_arr = new byte[length_title + 7];
            for (int index = 0; index < title_arr.length; index++) {
                title_arr[index] = (byte) 0x00;
            }
            title_arr[0] = (byte) 0xC0;
            title_arr[1] = (byte) (length_title + 5);
            title_arr[2] = 0x08;
            title_arr[3] = (byte) 0xFF;
            title_arr[4] = (byte) 0x12;
            title_arr[5] = 0x01;
            title_arr[6] = (byte) length_title;
            if (!old_title.equals(mTitle) && mTitle != null) {
                Log.i(TAG, "length_title arr " + length_title);
                Log.i(TAG, "title length  " + mTitle.length());
                sendSrcCmdByCharSet(title_arr, mTitle, 7, "UTF-8");
            }
            old_title = mTitle;
            title_arr = null;

            int len_atist = 0;
            if (mArtist != null) {
                if (mArtist.length() > 23) {
                    mArtist = mArtist.substring(0, 22) + "...";
                }
            }
            try {
                len_atist = mArtist.getBytes("UTF-8").length;

            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            byte[] mArtistArr = new byte[len_atist + 7];
            for (int index = 0; index < mArtistArr.length; index++) {
                mArtistArr[index] = (byte) 0x00;
            }
            mArtistArr[0] = (byte) 0xC0;
            mArtistArr[1] = (byte) (len_atist + 5);
            mArtistArr[2] = 0x08;
            mArtistArr[3] = (byte) 0xFF;
            mArtistArr[4] = (byte) 0x12;
            mArtistArr[5] = 0x02;
            mArtistArr[6] = (byte) len_atist;
            //上面有7个数据。所以偏移是7
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            if (!old_artist.equals(mArtist) && mArtist != null) {
                sendSrcCmdByCharSet(mArtistArr, mArtist, 7, "UTF-8");
            }
            old_artist = mArtist;
            mArtistArr = null;

        }
    }

    private void sendMediaInfo() {

        byte[] sendData = new byte[0x0C];
        sendData[0] = (byte) 0xC0;
        sendData[1] = (byte) 0x0A;
        sendData[2] = 0x08;
        sendData[3] = 0;


        sendData[5] = (byte) (MediaInfo.MediaInfo_TotalNum & 0xFF);
        sendData[4] = (byte) ((MediaInfo.MediaInfo_TotalNum >> 8) & 0xFF);

        sendData[7] = (byte) (MediaInfo.mCurrentIndex & 0xFF);
        sendData[6] = (byte) ((MediaInfo.mCurrentIndex >> 8) & 0xFF);


        int second = MediaInfo.MediaInfo_CurPos % 60;
//		int minute = MediaInfo.MediaInfo_CurPos / 60;
//		int hour = MediaInfo.MediaInfo_CurPos / 3600;

        sendData[8] = (byte) 0;
        sendData[9] = (byte) 0;

        sendData[11] = (byte) (MediaInfo.MediaInfo_CurPos & 0xff);
        sendData[10] = (byte) ((MediaInfo.MediaInfo_CurPos >> 8) & 0xff);


        if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
            sendCmdToCan(sendData, sendData.length);
        }


    }

    private int mCurSource = 0;

    @Override
    public void ModeChangCallBack(int curMode, String packageName) {
        super.ModeChangCallBack(curMode, packageName);
        mCurSource = curMode;
        byte[] cmdArr = new byte[0x0C];
        cmdArr[0] = (byte) 0xC0;
        cmdArr[1] = 0x0A;
        cmdArr[2] = 0x07;
        cmdArr[3] = 0x00;
        switch (curMode) {
            case AppMode.AUX:
                cmdArr[2] = 0x07;
                sendCmdToCan(cmdArr, cmdArr.length);
                break;
            case AppMode.BTA2DP:
                cmdArr[2] = 0x0B;
                sendCmdToCan(cmdArr, cmdArr.length);
                break;
        }

    }

    private int bt_old_state = -1;

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        if (AutoCanBusType.eCBT_RAISE_CHANGAN_18_20_CS75 == CanApp.getCanBusType()) {

            byte[] pData = new byte[4];
            pData[0] = (byte) 0xC0;
            pData[2] = 0x05;
            Log.e(TAG, "btStatus :" + BTinfo2.bt_status + "  type:" + type);
            if (type == 4 || type == 6) {
                switch (BTinfo2.bt_status) {
                    case BTinfo2.CALL_STATE_FREE: {
                        pData[1] = 3;
                        pData[2] = 0x05;
                        pData[3] = 0x00;
                    }
                    break;
                    case BTinfo2.CALL_STATE_DIALING:
                        pData[3] = 0x03;
                        break;
                    case BTinfo2.CALL_STATE_INCALL:
                        pData[3] = 0x02;
                        break;
                    case BTinfo2.CALL_STATE_RINGING:
                        pData[3] = 0x01;
                        break;
                }
                //状态有变化才发送
                if (bt_old_state == pData[3]) {
                    return;
                }
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    sendCmdToCan(pData, 4);
                }
                bt_old_state = pData[3];
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
                    String phone_num = BTinfo.mBTCALLNumber;
                    Log.i(TAG, "phone_num " + phone_num);
                    if (phone_num == null || phone_num.length() == 0) {
                        return;
                    }
                    if (phone_num != null) {
                        if (phone_num.length() > 23) {
                            phone_num = phone_num.substring(0, 22) + "...";
                        }
                    }
                    int length_title = 0;
                    try {
                        length_title = phone_num.getBytes("UTF-8").length;
                    } catch (UnsupportedEncodingException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }

                    byte[] bt_arr = new byte[length_title + 8];
                    for (int index = 0; index < bt_arr.length; index++) {
                        bt_arr[index] = (byte) 0x00;
                    }
                    bt_arr[0] = (byte) 0xC0;
                    bt_arr[1] = (byte) (length_title + 6);
                    bt_arr[2] = 0x05;
                    bt_arr[3] = pData[3];
                    bt_arr[4] = 0;
                    bt_arr[5] = 0;
                    bt_arr[6] = 0x01;
                    bt_arr[7] = (byte) length_title;
                    try {
                        Thread.sleep(50);
                        sendSrcCmdByCharSet(bt_arr, phone_num, 8, "UTF-8");
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }


                }
            }

        }
    }

    private int old_radio_data = -1;

    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        {
            // // TODO Auto-generated method stub

            byte[] pData = new byte[7];
            if (RadioInfoData.RadioInfo_band == 0) {
                pData[3] = 0x01;

            } else if (RadioInfoData.RadioInfo_band == 1) {
                pData[3] = 0x02;

            } else if (RadioInfoData.RadioInfo_band == 2) {
                pData[3] = 0x03;

            } else if (RadioInfoData.RadioInfo_band == 3) {
                pData[3] = 0x10;

            } else if (RadioInfoData.RadioInfo_band == 4) {
                pData[3] = 0x11;

            }
            pData[0] = (byte) 0xC0;
            pData[1] = (byte) 0x05;
            pData[2] = 0x01;
            pData[4] = (byte) (RadioInfoData.RadioInfo_Freq & 0xFF);
            pData[5] = (byte) ((RadioInfoData.RadioInfo_Freq >> 8) & 0xFF);
            pData[6] = (byte) RadioInfoData.RadioInfo_FreqNum;

            if (old_radio_data == Util.get2byteToInt(pData[4], pData[5])) {
                return false;
            }
            old_radio_data = Util.get2byteToInt(pData[4], pData[5]);
            if (mCurSource == AppMode.TUNER) {
                Log.e(TAG, "send data success");
                sendCmdToCan(pData, pData.length);
            }

            return false;
        }
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub

    }


    int preMin = -1;

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        Time t = new Time();
        t.setToNow();
        if (t.second % 0x03 == 0) {
            sendCarType();
        }
        //发送LCD屏显示信息,周期发送
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19YX_LOW) {
            byte[] data = new byte[10];
            data[0] = 0x75;
            data[1] = 0x08;
            switch (mCurMode) {
                case CanDataBaseDecorder.POWER_OFF:
                    data[2] = 0x00;
                    break;
                case AppMode.TUNER:
                    data[2] = 0x01;
                    break;
                case AppMode.MUSIC:
                case AppMode.VIDEO:
                    data[2] = 0x03;
                    break;
                case AppMode.AUX:
                case AppMode.FRONT_AUX:
                    data[2] = 0x05;
                    break;
                case AppMode.BTHFP:
                    data[2] = 0x06;
                    break;
            }
            if (data[2] == 0x01) {
                if (RadioInfoData.RadioInfo_band <= 2) {
                    data[3] = 0x01;//FM
                } else {
                    data[3] = 0x03;//AM
                }
                data[4] = (byte) ((RadioInfoData.RadioInfo_Freq / 10) >> 8);
                data[5] = (byte) (RadioInfoData.RadioInfo_Freq / 10);
                data[6] = (byte) RadioInfoData.RadioInfo_FreqNum;
            }
            if (data[2] == 0x03) {
                //音乐播放器传上来的都是1，无法区分顺序，单曲循环，随机
//				data[7] = (byte) MediaInfo.MediaInfo_CurPlayMode;
            }
            if (mIsMute) {
                data[9] = 0x02;
            } else {
                data[9] = 0x01;
            }
            if (t.second % 4 == 0) {
                sendCmdToCan(data, data.length);
            }
        }
        //发送时间
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS15
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19YX_LOW
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_23BENBEN) {
            ContentResolver cv = mServiceContext.getContentResolver();
            String strTimeFormat = android.provider.Settings.System.getString(cv, android.provider.Settings.System.TIME_12_24);
            Calendar mCalendar = Calendar.getInstance();
            if (preMin == mCalendar.get(Calendar.MINUTE)) {
                return;
            }
            preMin = mCalendar.get(Calendar.MINUTE);
            byte[] data = new byte[5];
            data[0] = (byte) 0xC8;
            data[1] = (byte) 0x03;
            data[2] = (byte) mCalendar.get(Calendar.MINUTE);
            if (strTimeFormat != null && strTimeFormat.equals("12")) {
                data[3] = (byte) mCalendar.get(Calendar.HOUR);
                data[4] = 0x00;
            } else {
                data[3] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
                data[4] = 0x01;
            }
            sendCmdToCan(data, data.length);
        }
    }

    private void sendCarType() {
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0xEE;
        cmdByte[1] = 0x02;
        cmdByte[2] = 0x03;  //请求基本信息
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18X70A) {
            cmdByte[3] = 0x01;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18LX) {
            cmdByte[3] = 0x02;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18YDDT) {
            cmdByte[3] = 0x03;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18A600) {
            cmdByte[3] = 0x04;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_CX70
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_15CX70) {
            cmdByte[3] = 0x05;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_KeSai) {
            cmdByte[3] = 0x06;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18_20_CS75) {
            cmdByte[3] = 0x07;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19V7) {
            cmdByte[3] = 0x08;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS15) {
            cmdByte[3] = 0x09;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_20X7) {
            cmdByte[3] = 0x0A;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19YD) {
            cmdByte[3] = 0x0B;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS35_PLUS) {
            cmdByte[3] = 0x0C;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_OSKS) {
            cmdByte[3] = 0x0D;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19YX_LOW) {
            cmdByte[3] = 0x0E;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_21CS15) {
            cmdByte[3] = 0x0F;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22Lumin) {
            cmdByte[3] = 0x10;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22RAETONCC) {
            cmdByte[3] = 0x11;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_HUNTER_H) {
            cmdByte[3] = 0x12;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_23BENBEN) {
            cmdByte[3] = 0x13;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22_BENBEN_High) {
            cmdByte[3] = 0x14;
        }
        sendCmdToCan(cmdByte, cmdByte.length);
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_CS75
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_OSKS) {
            return Menu_cs75;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_CX70
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_15CX70) {
            return Menu_CX70;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_KeSai) {
            return Menu_Kesai;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19V7) {
            return Menu_V7;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS15) {
            return Menu_19CS15;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_20X7) {
            return Menu_20X7;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19YD
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS35_PLUS
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19YX_LOW) {
            //19逸动  18 20款CS75只有设置
            return Menu_set;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18CS55) {
            return Menu_18CS55;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22RAETONCC
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_HUNTER_H) {
            return arrayMenuRaeton;
        } else {
            return Menu;
        }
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x21:
                goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_ADD);
                break;
            case 0x22:
                goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_DEC);
                break;
            case 0x29:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x30:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x35:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x36:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x37:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x38:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x39:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x40:
                break;
            case 0x41:
                break;
            case 0x42:
                break;
            case 0x43:
                goToOffset(pData[3], OpandoraKeyIndex.KEY_SMART_CCW);
                break;
            case 0x44:
                goToOffset(pData[3], OpandoraKeyIndex.KEY_SMART_CW);
                break;
            case 0x45:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x46:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_CS55
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19V7
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS15
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_20X7
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS35_PLUS
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19YX_LOW
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_21CS15
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22Lumin
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22RAETONCC) {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING)    //add by lwl for ringing
                    {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                        mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    }
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_KeSai) {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                        mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    }
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x04:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_CS55
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19V7
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS15
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_20X7
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS35_PLUS
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19YX_LOW
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_21CS15
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22Lumin
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22RAETONCC) {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                        mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    }
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_KeSai
                ) {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                        mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    }
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x05:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18X70A
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18A600) {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                    }
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                }
                break;
            case 0x06:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18X70A
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_18A600) {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                        mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    }
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x07:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_A800
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22Lumin
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_22RAETONCC) {  //与pickup &语音键复用
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                    }
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case (byte) 0x88:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x19:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x1A:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
                }
                break;
            case 0x1B:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
                }
                break;
            case 0x1C:
                if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RANDOM;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
                }
                break;
            case 0x1D:
                if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
                }
                break;
            case 0x1E:
                if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
//					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_;顺序播放
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
                }
                break;
            case 0x1F:
                if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RANDOM;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
                }
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x24:
                goToOffset(pData[3], OpandoraKeyIndex.KEY_SMART_CCW);
                break;
            case 0x25:
                goToOffset(pData[3], OpandoraKeyIndex.KEY_SMART_CW);
                break;
            case 0x26:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x27:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x28:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x29:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x2A:
                mCurrentSWCKeyCode = K_BACKLIGHT;
//          	  	PerformSWCKey(mCurrentSWCKeyCode);
//          	  	mCurrentSWCKeyCode=0;
                break;
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x2C:
                Util.startFileManager(mServiceContext);
                break;
            case 0x2D:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x2E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x2F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x30:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x31:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x33:
                dealAirSet();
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
            case OpandoraKeyIndex.KEY_CALL_OFF:
                byte[] cmd = new byte[4];
                cmd[0] = (byte) 0x85;
                cmd[1] = 0x02;
                cmd[2] = 0x00;
                cmd[3] = 0x00;
                sendCmdToCan(cmd, cmd.length);

                cmd[3] = 0x01 << 6;
                sendCmdToCan(cmd, cmd.length);
                if (mbackCarStatus == START) {
                    handle360Video(false);
                } else {
                    handle360Video(true);
                }
                break;
            case OpandoraKeyIndex.KEY_MODE://
                cmdChange[0] = (byte) 0x85;
                cmdChange[1] = 0x02;

                cmdChange[3] = 1 << 5;
                sendCmdToCan(cmdChange, cmdChange.length);

                cmdChange[3] = 0;
                sendCmdToCan(cmdChange, cmdChange.length);

//			PerformSWCKey(OpandoraKeyIndex.KEY_MENU,
//					CallbackConstant.KeyStatus.KeyLongPress);
                break;
            default:
                break;
        }
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;
    byte[] cmdChange = new byte[4];

    class ChangAnRadarOnClick implements RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub


            switch (v.getId()) {
                case R.id.camera_change: {
                    cmdChange[0] = (byte) 0x85;
                    cmdChange[1] = 0x02;
                    cmdChange[2] = 0x01;
                    cmdChange[3] = 0x00;
                    if (mRadarVedioView.getLayout() != null) {
                        if (mCanbusData.getCamDirection() == 2) {
                            imgv.setImageResource(R.drawable.cam_horiz);
                            mCanbusData.setCamDirection(0);
                            cmdChange[2] = 0x02;
                        } else if (mCanbusData.getCamDirection() == 0) {
                            imgv.setImageResource(R.drawable.cam_vertical);
                            mCanbusData.setCamDirection(1);
                            cmdChange[2] = 0x01;
                        } else if (mCanbusData.getCamDirection() == 1) {
                            imgv.setImageResource(R.drawable.cam_no_line);
                            mCanbusData.setCamDirection(2);
                            CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
                            cmdChange[2] = 0x03;
                        }
                    }
                    sendCmdToCan(cmdChange, cmdChange.length);

                }
                break;
                case R.id.crtl_360_front: {
                    byte[] cmdChange = new byte[3];
                    cmdChange[0] = (byte) 0xA7;
                    cmdChange[1] = 0x01;
                    cmdChange[2] = 0x01;
                    sendCmdToCan(cmdChange, cmdChange.length);
                    cmdChange = null;
                }
                break;
                case R.id.crtl_360_rear: {
                    byte[] cmdChange = new byte[3];
                    cmdChange[0] = (byte) 0xA7;
                    cmdChange[1] = 0x01;
                    cmdChange[2] = 0x02;
                    sendCmdToCan(cmdChange, cmdChange.length);
                    cmdChange = null;
                }
                break;
                case R.id.crtl_360_left: {
                    byte[] cmdChange = new byte[3];
                    cmdChange[0] = (byte) 0xA7;
                    cmdChange[1] = 0x01;
                    cmdChange[2] = 0x03;
                    sendCmdToCan(cmdChange, cmdChange.length);
                    cmdChange = null;
                }
                break;
                case R.id.crtl_360_right: {
                    byte[] cmdChange = new byte[3];
                    cmdChange[0] = (byte) 0xA7;
                    cmdChange[1] = 0x01;
                    cmdChange[2] = 0x04;
                    sendCmdToCan(cmdChange, cmdChange.length);
                    cmdChange = null;
                }
                break;
                case R.id.crtl_360_left_right: {
                    byte[] cmdChange = new byte[3];
                    cmdChange[0] = (byte) 0xA7;
                    cmdChange[1] = 0x01;
                    cmdChange[2] = 0x05;
                    sendCmdToCan(cmdChange, cmdChange.length);
                    cmdChange = null;
                }
                break;
                case R.id.crtl_360_vision_set://前视频180
                    sendStringCmd("A70111");
                    break;
                case R.id.ctrl_360_serven://后视频180
                    sendStringCmd("A70112");
                    break;
                case R.id.quanjing_autoview://120视图
                    sendStringCmd("A70110");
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
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        if (AccOn == 1) {
            sendCarType();
        }
    }


    @Override
    public void handleSWCPress(int keycode) {
        // TODO Auto-generated method stub

    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    //1:  紅2 黃3 。藍2。
    //2:  紅2 黃3 。藍1。
    //3  :紅2 黃3 。
    //4:  紅2 黃2 。
    //5:  紅2  黃1 。
    //6:  紅2
    //7:  紅1
    //8:  無
    private int getRadarLevel(int data) {
        int radarData = 0;
        radarData = data & 0xff;
        int level = 0;
        if (radarData == 1) {
            level = 1;
        } else if (radarData == 2) {
            level = 4;
        } else if (radarData == 3) {
            level = 7;
        } else {
            level = 8;
        }
        return level;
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
    public void callBackOnClick(View v) {
        // TODO Auto-generated method stub

        super.callBackOnClick(v);

    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[8];
        cmdByte[0] = (byte) 0x86;
        cmdByte[1] = 0x06;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        cmdByte[4] = 0x00;
        cmdByte[5] = 0x00;
        cmdByte[6] = 0x00;
        cmdByte[7] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) (0x01 << 7);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01 << 6;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01 << 5;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01 << 4;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01 << 2;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01 << 1;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01 << 2;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01 << 1;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[5] = 0x01 << 1;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[5] = 0x00;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[5] = 0x01;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[5] = 0x00;
                }
                break;
            case R.id.air_set_rear_switch:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[7] = 0x01 << 2;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[7] = 0x00;
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = 0x01 << 4;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[4] = 0x00;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = 0x01 << 3;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[4] = 0x00;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = 0x01 << 2;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[4] = 0x00;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = 0x01 << 1;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[4] = 0x00;
                }
                break;
            case R.id.air_set_out_cycle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01 << 3;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_inner_cycle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01 << 2;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }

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

    private static final int DIALOG_SHOW = 1;
    private static final int DISMISS_ICON = 2;

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DIALOG_SHOW:
                dialog(msg.arg1);
                break;
            case DISMISS_ICON:
                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;

                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                camera_close = null;
                break;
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

    /**
     * 售后20220104 左右转向切左右视闪问题：
     * 延时两秒，再关闭右视。
     */
    public static final int MSG_CHECK_360 = 1;
    public static final int MSG_CHECK_RIGHT_VIDEO = 2;
    Handler myRightVideHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case MSG_CHECK_360:
                    handle360Video(false);
                    break;
                case MSG_CHECK_RIGHT_VIDEO:
                    handleRightVideo(false);
                    break;
            }
        }
    };

    /**
     * ====add by lwl like RaiseJMCDataDecoder 3.2版的附件协议===============
     **/
    private void readCarInfo(byte[] pData, int size) {
        switch (pData[2]) {
            case 0x00:
                readVersionInfo(pData, size);
                break;
            case 0x01:
                int value = (Integer) mSharedPreferencesUtil.get(RIGHT_VIDEO_TYPE, 0);
                if (value == 0) {
                    return;
                }
                int light_right = Util.getData(pData[3], 3, 3);
                if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_CHANGAN_18CS55) {
                    //左舵车 右转向灯触发右视
                    if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_CS75) {
                        if (light_right == 1 && (value == 1 || value == 3)) {
                            handle360Video(true);
                            myRightVideHandler.removeMessages(MSG_CHECK_360);
                            return;
                        }
                        myRightVideHandler.removeMessages(MSG_CHECK_360);
                        myRightVideHandler.sendEmptyMessageDelayed(MSG_CHECK_360, 2000);
                    } else {
                        if (light_right == 1 && (value == 1 || value == 3)) {
                            handleRightVideo(true);
                            myRightVideHandler.removeMessages(MSG_CHECK_RIGHT_VIDEO);
                            return;
                        }
                        myRightVideHandler.removeMessages(MSG_CHECK_RIGHT_VIDEO);
                        myRightVideHandler.sendEmptyMessageDelayed(MSG_CHECK_RIGHT_VIDEO, 2000);
                    }
                }
                break;
            case 0x02:
            case 0x03:
            case 0x04:
            case 0x06:
            case 0x07:
            case 0x09:
            case 0x0A:
            case 0x0B:
                readInfoListItem(pData, size);
                break;
            case 0x05:
                readDoorInfo(pData, size);
                break;
            case 0x08:
                readAngleInfo(pData, size);
                break;
            case (byte) 0xFF:
                break;
        }
    }

    private void readVersionInfo(byte[] pData, int size) {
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
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, 0);
    }

    // 车门数据有变化才刷新
    int old_door_data_common;
    boolean hasDoor = false;

    private void readDoorInfo(byte[] pData, int size) {
        mDoorView.mFront = Util.getData(pData[3], 2);
        mDoorView.mRear = Util.getData(pData[3], 3);
        mDoorView.mRearLeft = Util.getData(pData[3], 4);
        mDoorView.mRearRight = Util.getData(pData[3], 5);
        mDoorView.mFrontLeft = Util.getData(pData[3], 6);
        mDoorView.mFrontRight = Util.getData(pData[3], 7);

        int nIsHasOneOpen =
                mDoorView.mFront + mDoorView.mRear
                        + mDoorView.mFrontLeft + mDoorView.mFrontRight
                        + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0 || !hasDoor) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data_common != Util.getData(pData[3], 2, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data_common = Util.getData(pData[3], 0, 4);
    }

    boolean hasAngle = false;

    private void readAngleInfo(byte[] pData, int size) {
        if (!hasAngle) {
            return;
        }
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(pData[4], pData[3]);
        if (Util.getData(pData[4], 7) == 1) {//负数 -左
            direction = 1;
            eps = (65536 - eps);
            eps = eps / 10;
        } else {//右
            direction = -1;
            eps = eps / 10;
        }
        if (eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<>();

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }


    ArrayList<ICarInfoItem> item_lightbub = null;
    int[] lightbub_string = {
            R.string.raise_lightbub1,
            R.string.raise_lightbub2,
            R.string.raise_lightbub3,
            R.string.raise_lightbub4,
            R.string.raise_lightbub5,
            R.string.raise_lightbub6,
            R.string.raise_lightbub7};

    ICarInfoItem item_rain_brush = null;

    ICarInfoItem item_instant_speed = null;
    ICarInfoItem item_average_speed = null;

    ICarInfoItem item_total_trip = null;
    ICarInfoItem item_available_trip = null;
    ICarInfoItem item_trip_a = null;
    ICarInfoItem item_trip_b = null;

    ICarInfoItem item_left_safetybelt = null;
    ICarInfoItem item_right_safetybelt = null;
    ICarInfoItem item_acc = null;
    ICarInfoItem item_light = null;
    ICarInfoItem item_reverse = null;
    ICarInfoItem item_handpark = null;

    ICarInfoItem item_instant_oil = null;
    ICarInfoItem item_average_oil = null;
    ICarInfoItem item_water_temp = null;
    ICarInfoItem item_env_temp = null;
    ICarInfoItem item_oil_temp = null;
    ICarInfoItem item_rotation = null;
    ICarInfoItem item_volt = null;

    private void readInfoListItem(byte[] pData, int size) {

        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }

        initInfoItem();

        if (pData[2] == 0x01) {
            if (item_lightbub == null) {
                item_lightbub = new ArrayList<>();
                for (int i = 0; i < 7; i++) {
                    ICarInfoItem item_temp = new CarInfoItem();
                    item_temp.setTitle(getStr(lightbub_string[i]));
                    item_temp.setValue(Util.getData(pData[3], i + 1) == 1 ? "ON" : "OFF");
                    item_lightbub.add(item_temp);
                }
            } else {
                for (int i = 0; i < 7; i++) {
                    item_lightbub.get(i).setTitle(getStr(lightbub_string[i]));
                    item_lightbub.get(i).setValue(Util.getData(pData[3], i + 1) == 1 ? "ON" : "OFF");
                }
            }
        }

        if (pData[2] == 0x02) {
            item_rain_brush.setTitle(getStr(R.string.raise_rainbrush));
            if (Util.getData(pData[3], 0, 2) == 0) {
                item_rain_brush.setValue(getStr(R.string.raise_rainbrush_off));
            } else {
                item_rain_brush.setValue(Util.getData(pData[3], 0, 2)
                        + getStr(R.string.raise_rank));
            }
        }

        if (pData[2] == 0x03) {
            item_instant_speed.setTitle(getStr(R.string.raise_instant_speed));
            item_instant_speed.setValue(Util.get2byteToInt(pData[4], pData[3]) + "KM/H");
            item_average_speed.setTitle(getStr(R.string.raise_average_speed));
            item_average_speed.setValue(Util.get2byteToInt(pData[6], pData[5]) + "KM/H");
        }

        if (pData[2] == 0x04) {
            item_total_trip.setTitle(getStr(R.string.raise_total_trip));
            item_total_trip.setValue(Util.get3byteToInt(pData[5], pData[4], pData[3]) + "KM");
            item_available_trip.setTitle(getStr(R.string.raise_available_trip));
            item_available_trip.setValue(Util.get2byteToInt(pData[7], pData[6]) + "KM");
            item_trip_a.setTitle(getStr(R.string.trip_a));
            item_trip_a.setValue(Util.get3byteToInt(pData[10], pData[9], pData[8]) + "KM");
            item_trip_b.setTitle(getStr(R.string.trip_b));
            item_trip_b.setValue(Util.get3byteToInt(pData[13], pData[12], pData[11]) + "KM");
        }

        if (pData[2] == 0x06) {
            item_left_safetybelt.setTitle(getStr(R.string.raise_left_belt));
            item_left_safetybelt.setValue(Util.getData(pData[3], 5) == 1 ?
                    getStr(R.string.belt_ok) : getStr(R.string.belt_no));
            item_right_safetybelt.setTitle(getStr(R.string.raise_right_belt));
            item_right_safetybelt.setValue(Util.getData(pData[3], 4) == 1 ?
                    getStr(R.string.belt_ok) : getStr(R.string.belt_no));
            item_acc.setTitle(getStr(R.string.raise_acc));
            item_acc.setValue(Util.getData(pData[3], 3) == 1 ? "ON" : "OFF");
            item_light.setTitle(getStr(R.string.raise_jmc_light));
            item_light.setValue(Util.getData(pData[3], 2) == 1 ? "ON" : "OFF");
            item_reverse.setTitle(getStr(R.string.raise_jmc_rev));
            item_reverse.setValue(Util.getData(pData[3], 1) == 1 ?
                    getStr(R.string.raise_jmc_rev_1) : getStr(R.string.raise_jmc_rev_0));
            item_handpark.setTitle(getStr(R.string.raise_handpark));
            item_handpark.setValue(Util.getData(pData[3], 0) == 1 ? "ON" : "OFF");
        }

        if (pData[2] == 0x07) {
            item_instant_oil.setTitle(getStr(R.string.raise_instant_oil));
            item_instant_oil.setValue((Util.get2byteToInt(pData[4], pData[3]) / 10) + "L/100Km");
            item_average_oil.setTitle(getStr(R.string.raise_average_oil));
            item_average_oil.setValue((Util.get2byteToInt(pData[6], pData[5]) / 10) + "L/100Km");
        }

        if (pData[2] == 0x09) {
            item_water_temp.setTitle(getStr(R.string.raise_water_temp));
            item_water_temp.setValue((pData[3] - 40) + "℃");
            item_env_temp.setTitle(getStr(R.string.raise_env_temp));
            item_env_temp.setValue((pData[4] - 40) + "℃");
            item_oil_temp.setTitle(getStr(R.string.raise_oil_temp));
            item_oil_temp.setValue((pData[5] - 40) + "℃");
        }

        if (pData[2] == 0x0A) {
            item_rotation.setTitle(getStr(R.string.raise_rotaion));
            item_rotation.setValue((Util.get2byteToInt(pData[4], pData[3]) / 4) + "rpm");
        }

        if (pData[2] == 0x0B) {
            item_volt.setTitle(getStr(R.string.raise_volt));
            item_volt.setValue((Util.get2byteToInt(pData[4], pData[3]) / 1000) + "V");
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    private void readFuction(byte[] pData, int size) {
        myCarInfoList = null;
        myCarInfoList = new ArrayList<ICarInfoItem>();

        for (int i = 0; i < 7; i++) {
            if (Util.getData(pData[2], i + 1) == 1 && item_lightbub.get(i) != null) {
                if (!myCarInfoList.contains(item_lightbub.get(i))) {
                    myCarInfoList.add(item_lightbub.get(i));
                }
            }
        }

        checkout(Util.getData(pData[3], 7), item_rain_brush);
        checkout(Util.getData(pData[4], 7), item_instant_speed);
        checkout(Util.getData(pData[4], 6), item_average_speed);
        checkout(Util.getData(pData[5], 7), item_total_trip);
        checkout(Util.getData(pData[5], 6), item_available_trip);
        checkout(Util.getData(pData[5], 5), item_trip_a);
        checkout(Util.getData(pData[5], 4), item_trip_b);

        if (Util.getData(pData[6], 7) == 1) {
            hasDoor = true;
        } else {
            hasDoor = false;
        }
        checkout(Util.getData(pData[7], 5), item_right_safetybelt);
        checkout(Util.getData(pData[7], 4), item_handpark);
        checkout(Util.getData(pData[7], 3), item_left_safetybelt);
        checkout(Util.getData(pData[7], 2), item_acc);
        checkout(Util.getData(pData[7], 1), item_reverse);
        checkout(Util.getData(pData[7], 0), item_light);
        checkout(Util.getData(pData[8], 7), item_instant_oil);
        checkout(Util.getData(pData[8], 6), item_average_oil);

        if (Util.getData(pData[9], 7) == 1) {
            hasAngle = true;
        } else {
            hasAngle = false;
        }
        checkout(Util.getData(pData[10], 7), item_water_temp);
        checkout(Util.getData(pData[10], 6), item_env_temp);
        checkout(Util.getData(pData[10], 5), item_oil_temp);
        checkout(Util.getData(pData[11], 7), item_rotation);
        checkout(Util.getData(pData[11], 6), item_volt);

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0xFF);
    }

    private void checkout(int hasFunc, final ICarInfoItem object) {
        if (hasFunc == 1) {
            if (!myCarInfoList.contains(object)) {
                myCarInfoList.add(object);
            }
        }
    }

    private void initInfoItem() {
        if (item_rain_brush == null) {
            item_rain_brush = new CarInfoItem();
        }
        if (item_instant_speed == null) {
            item_instant_speed = new CarInfoItem();
        }
        if (item_average_speed == null) {
            item_average_speed = new CarInfoItem();
        }
        if (item_total_trip == null) {
            item_total_trip = new CarInfoItem();
        }
        if (item_available_trip == null) {
            item_available_trip = new CarInfoItem();
        }
        if (item_trip_a == null) {
            item_trip_a = new CarInfoItem();
        }
        if (item_trip_b == null) {
            item_trip_b = new CarInfoItem();
        }

        if (item_left_safetybelt == null) {
            item_left_safetybelt = new CarInfoItem();
        }
        if (item_right_safetybelt == null) {
            item_right_safetybelt = new CarInfoItem();
        }
        if (item_acc == null) {
            item_acc = new CarInfoItem();
        }
        if (item_light == null) {
            item_light = new CarInfoItem();
        }
        if (item_reverse == null) {
            item_reverse = new CarInfoItem();
        }
        if (item_handpark == null) {
            item_handpark = new CarInfoItem();
        }

        if (item_instant_oil == null) {
            item_instant_oil = new CarInfoItem();
        }
        if (item_average_oil == null) {
            item_average_oil = new CarInfoItem();
        }
        if (item_water_temp == null) {
            item_water_temp = new CarInfoItem();
        }
        if (item_env_temp == null) {
            item_env_temp = new CarInfoItem();
        }
        if (item_oil_temp == null) {
            item_oil_temp = new CarInfoItem();
        }
        if (item_rotation == null) {
            item_rotation = new CarInfoItem();
        }
        if (item_volt == null) {
            item_volt = new CarInfoItem();
        }

        if (item_lightbub == null) {
            item_lightbub = new ArrayList<>();
        }
        for (int i = 0; i < 7; i++) {
            ICarInfoItem item_temp = new CarInfoItem();
            item_temp.setTitle(getStr(lightbub_string[i]));
            item_lightbub.add(item_temp);
        }
        item_rain_brush.setTitle(getStr(R.string.raise_rainbrush));
        item_instant_speed.setTitle(getStr(R.string.raise_instant_speed));
        item_average_speed.setTitle(getStr(R.string.raise_average_speed));
        item_total_trip.setTitle(getStr(R.string.raise_total_trip));
        item_available_trip.setTitle(getStr(R.string.raise_available_trip));
        item_trip_a.setTitle(getStr(R.string.trip_a));
        item_trip_b.setTitle(getStr(R.string.trip_b));
        item_left_safetybelt.setTitle(getStr(R.string.raise_left_belt));
        item_right_safetybelt.setTitle(getStr(R.string.raise_right_belt));
        item_acc.setTitle(getStr(R.string.raise_acc));
        item_light.setTitle(getStr(R.string.raise_jmc_light));
        item_reverse.setTitle(getStr(R.string.raise_jmc_rev));
        item_handpark.setTitle(getStr(R.string.raise_handpark));
        item_instant_oil.setTitle(getStr(R.string.raise_instant_oil));
        item_average_oil.setTitle(getStr(R.string.raise_average_oil));
        item_water_temp.setTitle(getStr(R.string.raise_water_temp));
        item_env_temp.setTitle(getStr(R.string.raise_env_temp));
        item_oil_temp.setTitle(getStr(R.string.raise_oil_temp));
        item_rotation.setTitle(getStr(R.string.raise_rotaion));
        item_volt.setTitle(getStr(R.string.raise_volt));
    }

    private void readRadarInfo(byte[] pData) {
        if (pData[0] == 0x26) {
            mRadarVedioView.mRearLeft = getRadarData(pData[2] & 0xFF);
            mRadarVedioView.mRearMidLeft = getRadarData(pData[3] & 0xFF);
            mRadarVedioView.mRearMidRight = getRadarData(pData[4] & 0xFF);
            mRadarVedioView.mRearRight = getRadarData(pData[5] & 0xFF);
        }
        if (pData[0] == 0x27) {
            mRadarVedioView.mFrontLeft = getRadarData(pData[2] & 0xFF);
            mRadarVedioView.mFrontMidLeft = getRadarData(pData[3] & 0xFF);
            mRadarVedioView.mFrontMidRight = getRadarData(pData[4] & 0xFF);
            mRadarVedioView.mFrontRight = getRadarData(pData[5] & 0xFF);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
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
    private int getRadarData(int data) {
        int result = 8;
        if (data == 0x00) {
            result = 7;//最近
        } else if (data >= 1 && data < 22) {
            result = 6;
        } else if (data >= 22 && data < 44) {
            result = 5;
        } else if (data >= 44 && data < 66) {
            result = 4;
        } else if (data >= 66 && data < 99) {
            result = 3;
        } else if (data >= 99 && data < 132) {
            result = 2;
        } else if (data >= 132 && data <= 150) {
            result = 1;
        }
        return result;
    }

    /**
     * 导航信息
     * 道路名称暂不添加
     *
     * @param intent 高德地图广播
     */
    @Override
    public void NaviInfoChange(Intent intent) {
        //只有 19逸动 支持
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19YD
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_19CS35_PLUS) {
            if (intent.getIntExtra("KEY_TYPE", 0) != 10001) {
                return;
            }
            byte[] data = new byte[6];
            data[0] = (byte) 0xF2;
            data[1] = 0x04;
            // X = (Data1+Data2*256)/10;X单位m，转换为km
            int totalDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_ALL_DIS, 0) / 100;

            int remainDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0);

            data[2] = (byte) ((remainDistance >> 16) & 0xff);
            data[3] = (byte) ((remainDistance >> 8) & 0xff);
            data[4] = (byte) (remainDistance & 0xFF);
            Log.i(TAG, "remain distance " + remainDistance);
            int naviDirection = intent.getIntExtra(GuideInfoExtraKey.ICON, -1);
            Log.i(TAG, "get icon is  " + naviDirection);
            data[5] = (byte) getNaviDirection(naviDirection);
            int icon = intent.getIntExtra(GuideInfoExtraKey.ICON, -1);
            int round_about_num = intent.getIntExtra(GuideInfoExtraKey.ROUND_ABOUT_NUM, -1);
            Log.i(TAG, "get round_about_num is  " + round_about_num);
            //只有有环岛相关时才处理环岛数据
            if (icon == GuideInfoExtraKey.ICON_IN_ROUND_ABOUT_RIGHT_COUNTERCLOCKWISE
                    || icon == GuideInfoExtraKey.ICON_OUT_ROUND_ABOUT_RIGHT_COUNTERCLOCKWISE
                    || icon == GuideInfoExtraKey.ICON_IN_ROUND_ABOUT_LEFT_CLOCKWISE
                    || icon == GuideInfoExtraKey.ICON_OUT_ROUND_ABOUT_LEFT_CLOCKWISE) {
                if (round_about_num != -1) {
                    data[5] = (byte) round_about_num;
                }
            }
            sendCmdToCan(data, data.length);
        }
    }

    private int getNaviDirection(int direction) {
        int ndirection = -1;
        switch (direction) {
            case GuideInfoExtraKey.ICON_DESTINATION:
                ndirection = 0x03;
                break;
            case GuideInfoExtraKey.ICON_TOLL:
                ndirection = 0x0B;
                break;
            case GuideInfoExtraKey.ICON_TUNNEL:
                ndirection = 0x0D;
                break;
            case GuideInfoExtraKey.ICON_PARK_SERVICE:
                ndirection = 0x0F;
                break;
            case GuideInfoExtraKey.ICON_GO_STRAIGHT_LINE:
                ndirection = 0x10;
                break;
            case GuideInfoExtraKey.ICON_RIGHT_FRONT:
                ndirection = 0x11;
                break;
            case GuideInfoExtraKey.ICON_LEFT_FRONT:
                ndirection = 0x12;
                break;
            case GuideInfoExtraKey.ICON_TURN_LEFT:
                ndirection = 0x13;
                break;
            case GuideInfoExtraKey.ICON_TURN_RIGHT:
                ndirection = 0x14;
                break;
            case GuideInfoExtraKey.ICON_LEFT_TURN_AROUNT:
                ndirection = 0x17;
                break;
            case GuideInfoExtraKey.ICON_TURN_AROUND_RIGHT:
                ndirection = 0x18;
                break;
        }
        return ndirection;
    }

    //18CS55带左右雷达
    private void read18CS55Radar(byte[] pData) {
        if (pData[0] == 0x22) {
            //后雷达
            mRadarVedioView.mRearLeft = getRadarRank(pData[2]);
            mRadarVedioView.mRearMidLeft = getRadarRank(pData[3]);
            mRadarVedioView.mRearMidRight = getRadarRank(pData[4]);
            mRadarVedioView.mRearRight = getRadarRank(pData[5]);
        }
        //前雷达
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = getRadarRank(pData[2]);
            mRadarVedioView.mFrontMidLeft = getRadarRank(pData[3]);
            mRadarVedioView.mFrontMidRight = getRadarRank(pData[4]);
            mRadarVedioView.mFrontRight = getRadarRank(pData[5]);
        }
        //左雷达
        if (pData[0] == 0x24) {
            mRadarVedioView.mFrontLeftWide = getRadarRank(pData[2]);
            mRadarVedioView.mFrontLeftMidWide = getRadarRank(pData[3]);
            mRadarVedioView.mRearLeftMidWide = getRadarRank(pData[4]);
            mRadarVedioView.mRearLeftWide = getRadarRank(pData[5]);
        }
        //右雷达
        if (pData[0] == 0x25) {
            mRadarVedioView.mFrontRightWide = getRadarRank(pData[2]);
            mRadarVedioView.mFrontRightMidWide = getRadarRank(pData[3]);
            mRadarVedioView.mRearRightMidWide = getRadarRank(pData[4]);
            mRadarVedioView.mRearRightWide = getRadarRank(pData[5]);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }

    private int getRadarRank(byte data) {
        int result = 0;
        if (data == 0x01) {
            result = 6;
        }
        if (data == 0x02) {
            result = 4;
        }
        if (data == 0x03) {
            result = 1;
        }
        return result;
    }

    private int startTimeHour = 0x00;
    private int startTimeMin = 0x00;
    private int endTimeHour = 0x00;
    private int endTimeMin = 0x00;

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_begin_hour))) {
            int beginHour = Integer.parseInt(iSettingItem.getShowValue());
            if (beginHour < 23) {
                beginHour++;
                iSettingItem.setShowValue(beginHour + "");
            }
            startTimeHour = beginHour;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_begin_min))) {
            int beginMin = Integer.parseInt(iSettingItem.getShowValue());
            if (beginMin < 59) {
                beginMin++;
                iSettingItem.setShowValue(beginMin + "");
            }
            startTimeMin = beginMin;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_end_hour))) {
            int endHour = Integer.parseInt(iSettingItem.getShowValue());
            if (endHour < 23) {
                endHour++;
                iSettingItem.setShowValue(endHour + "");
            }
            endTimeHour = endHour;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_end_min))) {
            int endMin = Integer.parseInt(iSettingItem.getShowValue());
            if (endMin < 59) {
                endMin++;
                iSettingItem.setShowValue(endMin + "");
            }
            endTimeMin = endMin;
        }

        if ((endTimeHour * 60 + endTimeMin) - (startTimeHour * 60 + startTimeMin) > 30) {
            byte[] cmdData = new byte[7];
            cmdData[0] = (byte) 0x84;
            cmdData[1] = (byte) 0x05;
            cmdData[2] = (byte) 0x01;
            cmdData[3] = (byte) startTimeHour;
            cmdData[4] = (byte) startTimeMin;
            cmdData[5] = (byte) endTimeHour;
            cmdData[6] = (byte) endTimeMin;
            sendCmdToCan(cmdData, cmdData.length);
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);

        if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_begin_hour))) {
            int beginHour = Integer.parseInt(iSettingItem.getShowValue());
            if (beginHour > 0) {
                beginHour--;
                iSettingItem.setShowValue(beginHour + "");
            }
            startTimeHour = beginHour;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_begin_min))) {
            int beginMin = Integer.parseInt(iSettingItem.getShowValue());
            if (beginMin > 0) {
                beginMin--;
                iSettingItem.setShowValue(beginMin + "");
            }
            startTimeMin = beginMin;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_end_hour))) {
            int endHour = Integer.parseInt(iSettingItem.getShowValue());
            if (endHour > 0) {
                endHour--;
                iSettingItem.setShowValue(endHour + "");
            }
            endTimeHour = endHour;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_end_min))) {
            int endMin = Integer.parseInt(iSettingItem.getShowValue());
            if (endMin > 0) {
                endMin--;
                iSettingItem.setShowValue(endMin + "");
            }
            endTimeMin = endMin;
        }

        if ((endTimeHour * 60 + endTimeMin) - (startTimeHour * 60 + startTimeMin) > 30) {
            byte[] cmdData = new byte[7];
            cmdData[0] = (byte) 0x84;
            cmdData[1] = (byte) 0x05;
            cmdData[2] = (byte) 0x01;
            cmdData[3] = (byte) startTimeHour;
            cmdData[4] = (byte) startTimeMin;
            cmdData[5] = (byte) endTimeHour;
            cmdData[6] = (byte) endTimeMin;
            sendCmdToCan(cmdData, cmdData.length);
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }
}
