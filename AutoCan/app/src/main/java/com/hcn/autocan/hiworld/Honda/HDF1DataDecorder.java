package com.hcn.autocan.hiworld.Honda;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.bnr.haval.BNR_HAVAL_Decoder;
import com.hcn.autocan.bnr.honda.Decoder_BNR_Honda;
import com.hcn.autocan.hiworld.VWGolfMQB.AirSetFragment_Golf_Hiwold;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.ui.oil.CanOILFragment;
import com.hcn.autocan.ui.oil.OIL_Data;
import com.hcn.autocan.ui.oil.OIL_Data_Current;
import com.hcn.autocan.ui.oil.OIL_Data_History;
import com.hcn.autocan.ui.oil.OIL_Item;
import com.hcn.autocan.ui.oil.OIL_Item_Bar;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.radio.I_Radio_Item;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.radio.RadioItem;
import com.hcn.autocan.ui.usb.CanUSBFragment;
import com.hcn.autocan.ui.usb.USB_Data;
import com.hcn.autocan.ui.usb.USB_Item;
import com.hcn.autocan.ui.usb.USB_Item_Bar;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;

import android.text.format.Time;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.hcn.common.*;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;

public class HDF1DataDecorder extends CanDataBaseDecorder {

    private static final String TAG = "HDF1";
    public final static int SWITCH_TO_AIR_FRAG = 20180828;

    int[][] mHDF1MenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_power_n, R.string.main_power},
    };

    int[][] m17CRVMenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_air_set, R.string.main_carAir},
    };

    int[][] m19CRVMenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_power_n, R.string.main_power},
    };

    int[][] MenuItemDataUSB = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_power_n, R.string.main_power},
            {R.drawable.can_usb, R.string.str_host_mode_usb},
    };

    int[][] m16CRVMenuItemData = {
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };


    int[][] m15SiboruiMenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_usb, R.string.str_host_mode_usb},
    };

    int[][] m15SiboruiRadioMenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_radio, R.string.main_radio},
    };

    int[][] mCompound2Menu = {
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[][] m09CRV = {
            {R.drawable.can_air_set, R.string.main_carAir},
    };

    CanbusData_HDF1 mCanbusData = null;
    Context mContext = null;

    private IAir air_obj;
    private IAir air_obj_rear;
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;

    int[] VISIBLE_ID = {
            R.id.air_set_air_off_on,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_ac,
    };

    int[] INVISIBLE_ID = {
            R.id.air_set_auto,
            R.id.air_set_cycle_btn,
            R.id.air_set_sync,
            R.id.air_set_dual,
            R.id.air_set_ac_max,
            R.id.air_set_wind_up,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
    };

    int[] VISIBLE_ID_PORT = {
            R.id.air_set_air_off_on,
            R.id.air_set_sync,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_ac,
            R.id.air_set_rear,
    };

    int[] INVISIBLE_ID_PORT = {
            R.id.air_set_dual,
            R.id.air_set_wind_up,
    };

    int[] VISIBLE_ID_17MDX = {
            R.id.air_set_air_off_on,
            R.id.air_set_sync,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_ac,
            R.id.air_set_rear,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_rear_lock,
            R.id.air_set_ac_max
    };

    int[] VISIBLE_ID_REAR_17MDX = {
            R.id.air_set_wind_pall_down_rear,
            R.id.air_set_wind_down_rear,
            R.id.air_set_wind_palle_rear,
            R.id.air_set_auto_rear,
    };

    int[] INVISIBLE_ID_REAR_17MAX = {
            R.id.air_set_ac_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_back_heat_rear,
            R.id.air_set_dual_rear,
            R.id.air_set_wind_up_down_rear,
    };

    private View honda_video_mode = null;
    private static final int DISMISS_ICON = 2;

    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    public HDF1DataDecorder(Context mContext) {
        super(mContext);
        // TODO Auto-generated constructor stub
        air_obj = new AIR();
        air_obj_rear = new AIR();

        if (Util.isPort()) {
            air_obj.setVisibleID(VISIBLE_ID_PORT);
            air_obj.setInvisibleID(INVISIBLE_ID_PORT);
        } else {
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_17ACURA_MDX) {
                air_obj.setVisibleID(VISIBLE_ID_17MDX);
                air_obj.setInvisibleID(INVISIBLE_ID_PORT);
                air_obj.setVisibleID_REAR(VISIBLE_ID_REAR_17MDX);
                air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR_17MAX);
            } else {
                air_obj.setVisibleID(VISIBLE_ID);
                air_obj.setInvisibleID(INVISIBLE_ID);
            }
        }

        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        this.mContext = mContext;

        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);

        mRadarOnClick = new ChangAnRadarOnClick();

        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    Log.e("XYG", "x=" + event.getX() + " y=" + event.getY());
                    char mX = 0, mY = 0;
                    if (SystemInfo.getInstance().is1280X720()) {
                        mX = (char) (event.getX() / 1280.0 * 1560.0);
                        mY = (char) (event.getY() / 720.0 * 1900.0);
                    } else if (SystemInfo.getInstance().is1024x600()) {
                        mX = (char) (event.getX() / 1024.0 * 1560.0);
                        mY = (char) (event.getY() / 600.0 * 1900.0);
                    }
                    byte[] data = new byte[8];
                    data[0] = 0x06;
                    data[1] = 0x2C;
                    data[2] = 0x01;
                    data[3] = Util.HiByte((char) mX);
                    data[4] = Util.LoByte((char) mX);
                    data[5] = Util.HiByte((char) mY);
                    data[6] = Util.LoByte((char) mY);
                    data[7] = 0x00;//保留
                    sendCmdToCan(data, data.length);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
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
                    btn_temp.setTextSize(20);
                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                    btn_temp.setVisibility(View.VISIBLE);
                    btn_temp.setText(R.string.raise_hd_stand_mode);
                    btn_temp.setTextSize(20);
                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                    btn_temp.setText(R.string.raise_hd_gj_mode);
                    btn_temp.setTextSize(20);
                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                    btn_temp.setText(R.string.raise_hd_fs_mode);
                    btn_temp.setTextSize(20);
                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                    btn_temp.setText(R.string.HDF1_BackcarCamera);
                    btn_temp.setTextSize(20);
                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                    btn_temp.setVisibility(View.GONE);

                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                    btn_temp.setVisibility(View.GONE);

                    btn_temp = null;

                    mHandler.removeMessages(DISMISS_ICON);
                    mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                }
            }
        });

        mCanbusData = new CanbusData_HDF1();
        mCanbusData.RefreshType = CanBaseData.CanUINoneType;

        initSetting();

        if (Util.isPort() && CanApp.getCanBusType() == AutoCanBusType.eCBT_HDF1) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    byte[] carData = new byte[4];
                    carData[0] = 2;
                    carData[1] = 0x24;
                    carData[2] = 0x20;
                    carData[3] = 0x02;
                    sendCmdToCan(carData, carData.length);
                }
            }, 2500);
        } else if (Util.isPort() && CanApp.getCanBusType() == AutoCanBusType.eCBT_HDF1_H_P) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    byte[] carData = new byte[4];
                    carData[0] = 2;
                    carData[1] = 0x24;
                    carData[2] = 0x21;
                    carData[3] = 0x02;
                    sendCmdToCan(carData, carData.length);
                }
            }, 2500);
        }
        initOilData();
        initRadio();
        initUsbData();
    }


    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.crtl_360_front:// 标准模式
                    sendStringCmd("02F202FF");
                    break;
                case R.id.crtl_360_rear://广角模式
                    sendStringCmd("02F201FF");
                    break;
                case R.id.crtl_360_left: //俯角模式
                    sendStringCmd("02F203FF");
                    break;
                case R.id.crtl_360_left_right: //后摄像头
                    sendStringCmd("02F20D05");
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


    //原车USB
    private USB_Data mUSB_data;

    @Override
    public USB_Data getUsbData() {
        return mUSB_data;
    }

    private void initUsbData() {
        mUSB_data = new USB_Data();
        mUSB_data.setItem_status(new USB_Item());
        mUSB_data.getItem_status().setVisible(true);
        mUSB_data.getItem_status().setText(getStr(R.string.raise_device_disconnected));

        mUSB_data.setItem_tv_current_time(new USB_Item());
        mUSB_data.getItem_tv_current_time().setVisible(true);


        mUSB_data.setItem_progressbar_time(new USB_Item_Bar());
        mUSB_data.getItem_progressbar_time().setVisible(true);

        mUSB_data.setItem_other_msg(new USB_Item());
        mUSB_data.getItem_other_msg().setVisible(true);

        mUSB_data.setItem_tv_id3_index_msg(new USB_Item());
        mUSB_data.getItem_tv_id3_index_msg().setVisible(true);

        mUSB_data.setItem_btn_play(new USB_Item());
        mUSB_data.getItem_btn_play().setVisible(true);

        mUSB_data.setItem_btn_pause(new USB_Item());
        mUSB_data.getItem_btn_pause().setVisible(true);

        mUSB_data.setItem_btn_pre(new USB_Item());
        mUSB_data.getItem_btn_pre().setVisible(true);

        mUSB_data.setItem_btn_next(new USB_Item());
        mUSB_data.getItem_btn_next().setVisible(true);
    }


    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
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


    RadioData mRadioData;

    private void initRadio() {
        mRadioData = new RadioData();
        mRadioData.setItem_tv_freq(new RadioItem());
        mRadioData.getItem_tv_freq().setVisible(true);

        mRadioData.setItem_tv_type(new RadioItem());
        mRadioData.getItem_tv_type().setVisible(true);
        mRadioData.getItem_tv_type().setTextSize(30);

        mRadioData.setItem_tv_unit(new RadioItem());
        mRadioData.getItem_tv_unit().setVisible(true);
        mRadioData.getItem_tv_unit().setTextSize(30);

        mRadioData.setNum_preset(12);
        ArrayList<I_Radio_Item> list_pre_item = new ArrayList<I_Radio_Item>();
        for (int index = 0; index < mRadioData.getNum_preset(); index++) {
            I_Radio_Item item = new RadioItem();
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
    }

    boolean isUsbHide = true;

    @Override
    public void fragmentHidden(String fragmentname, boolean isHide) {
        if (fragmentname.equals(CanUSBFragment.class.getName())) {
            if (isHide) {
                isUsbHide = true;
            } else {
                isUsbHide = false;
            }
        }
    }

    @Override
    public RadioData getRadioData() {
        return mRadioData;
    }

    I_Radio_Item item_temp = null;

    private int cameraMode = 0;

    public int getCameraMode() {
        return cameraMode;
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_17CRV) {
            return mHDF1MenuItemData;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_19CRV
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15Odessey_TW
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_18Odessey_TW
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15ODYSSEY_SubTop
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15_18_Odyssey_SMALL_MAX_360
        ) {
            return m19CRVMenuItemData;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound1) {
            return m15SiboruiMenuItemData;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_15_Civic_Low_North_American
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16_CRV_LOW_North_American) {
            return MenuItemDataUSB;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_15_SIBORUI) {
            return m15SiboruiRadioMenuItemData;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound2
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16CRV_H
                || CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HONDA_12_15Civic_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_12CRV
        ) {
            return mCompound2Menu;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_09CRV_AUTO
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_06CRV_AUTO
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_09CRV_MANUAL
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_06CRV_MANUAL
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_06CRV_AUTO2
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_09CRV_AUTO2) {
            return m09CRV;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_16CRV) {
            return m16CRVMenuItemData;
        } else {
            return mHDF1MenuItemData;
        }
    }

    boolean isFirstClick = true;

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
       /* if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(HDF1Info.class.getName());
        }*/
        else if (imageID == R.drawable.can_oil) {
            canActivity.switchFragment(CanOILFragment.class.getName());
        } else if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(HDF1EQFragment.class.getName());
        } else if (imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        } else if (imageID == R.drawable.can_power_n) {
            canActivity.switchFragment(HDF1PowerFragment.class.getName());
        } else if (imageID == R.drawable.can_radio) {
            canActivity.switchFragment(CanRadioFragment.class.getName());
        } else if (imageID == R.drawable.can_usb) {
            ((CanActivity) canActivity).switchFragment(CanUSBFragment.class.getName());
            isUsbHide = false;
        }

    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_09CRV_AUTO) {
            sendStringCmd("022A0400");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_06CRV_AUTO) {
            sendStringCmd("022A0200");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_09CRV_MANUAL) {
            sendStringCmd("022A0300");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_06CRV_MANUAL) {
            sendStringCmd("022A0100");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_06CRV_AUTO2) {
            sendStringCmd("022A0500");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_09CRV_AUTO2) {
            sendStringCmd("022A0600");
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_HDF1();
        }
        return mCanbusData;
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
//        Log.i("XYG", pData[0] + " " + pData[1] + " " + pData[2] + " " + pData[3]+ " " + pData[4]+ " " + pData[5]+ " " + pData[6]+ " " + pData[7]+ " " + pData[8]);
        switch (pData[1]) {
            case 0x11://车身基本信息
                handleCarBasicInfo(pData, size);
                break;
            case 0x12://车身详细信息
                handleCarDetailInfo(pData, size);
                break;
            case 0x16://当前油耗，里程
                readCurrentOilInfo(pData, size);
                NotifyUI(mCanbusData, 0);
                break;
            case 0x17://历史油耗，里程
                readHistoryOilInfo(pData, size);
                NotifyUI(mCanbusData, 0);
                break;
            case 0x21://面板按键
                //仅17CRV
                panelClick(pData, size);
                break;
            case 0x31://空调信息
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound1
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound2) {
                    return false;
                }
                readAirInfo(pData, size);
                break;
            case 0x32:
                readCarInfo(pData, size);
                break;
            case 0x1F:
                readOilEleInfo(pData, size);
                break;
            case 0x41://雷达信息
                readRadarInfo(pData, size);
                break;
            case (byte) 0xF0://version
                updateVersionInfo(mCanbusData, pData, size);
                break;
            case (byte) 0xE8://原车屏
                readScreenInfo(pData, size);
                break;
            case (byte) 0x67://灯光设定
                readSettingLight(pData, size);
                break;
            case (byte) 0x66://遥控设定
                readSettingRemote(pData, size);
                break;
            case (byte) 0x65://门锁设定
                readSettingDoor(pData, size);
                break;
            case (byte) 0x68://驾驶辅助
                readSettingDriveSupport(pData, size);
                break;
            case (byte) 0x69://设置屏状态
                readSettingScreenState(pData, size);
                break;
            case (byte) 0x64://驾驶姿势个性化
                readDrivePostureSetting(pData, size);
                break;
            case (byte) 0x75://rear door
                readRearDoor(pData, size);
                break;
            case (byte) 0xA6://功放
                readEqSettings(pData, size);
                break;
            case (byte) 0xE0://操作仪表盘，请求切源
                switchSource(pData, size);
                break;
            case (byte) 0x84:
                readRadioInfo(pData, size);
                break;
            case (byte) 0x85:
                readRadioPresetInfo(pData, size);
                break;
            case (byte) 0xA4:
                readUSBinfo(pData);
                break;
            default:
                break;
        }
        return false;
    }

    private void readUSBinfo(byte[] pData) {
        String source = getStr(R.string.media_cur_source);
        if (Util.getData(pData[2], 0, 3) == 0x0d) {
            source = source + "USB";
        } else if (Util.getData(pData[2], 0, 3) == 0x0e) {
            source = source + "Ipod";
        }
        String MDIStatus = "MDI：";
        if (Util.getData(pData[3], 6) == 0) {
            MDIStatus = MDIStatus + getStr(R.string.not_support);
        } else {
            MDIStatus = MDIStatus + getStr(R.string.support);
        }

        mUSB_data.getItem_other_msg().setText(source + "\n" + MDIStatus);
        mUSB_data.getItem_tv_id3_index_msg().setText(getStr(R.string.bnr_mazda_current_total_song) + Util.get2byteToInt(pData[6], pData[5]) + "/" + Util.get2byteToInt(pData[8], pData[7]));
        mUSB_data.getItem_tv_current_time().setText(Util.getData(pData[9], 0, 7) + ":" + Util.getData(pData[10], 0, 7));
        mUSB_data.getItem_progressbar_time().setProgress(Util.getData(pData[11], 0, 7));
        mUSB_data.getItem_status().setText(getStr(R.string.oudi_media_state) + dealUsbStatus(Util.getData(pData[12], 0, 7)));
        mCanbusData.setRefreshType(CanBaseData.CanUsbType);
        NotifyUI(mCanbusData, 0);

    }

    private String dealUsbStatus(int data) {
        String result = "";
        switch (data) {
            case 0x01:
                result = getStr(R.string.bnr_jp_pause);
                break;
            case 0x02:
                result = getStr(R.string.bnr_jp_play);
                break;
            case 0x03:
                result = getStr(R.string.bnr_jp_pre);
                break;
            case 0x06:
                result = getStr(R.string.stop);
                break;
            case 0x09:
                result = getStr(R.string.bnr_jp_next);
                break;
            case 0x0c:
                result = getStr(R.string.eject);
                break;
            case 0x0d:
                result = getStr(R.string.media_mdi_loading);
                break;
            case 0xff:
                result = getStr(R.string.media_mdi_invalid);
        }
        return result;
    }

    private void readRadioPresetInfo(byte[] pData, int size) {
        if (Util.getData(pData[2], 0, 7) == 1) {
            for (int i = 0; i < 6; i++) {
                writePresetValue(i, Util.get2byteToInt(pData[i * 2 + 4], pData[i * 2 + 3]));
            }
            for (int i = 6; i < 12; i++) {
                item_temp = mRadioData.getList_preset_item().get(i);
                item_temp.setVisible(false);
            }
        } else {
            for (int i = 0; i < 12; i++) {
                writePresetValue(i, Util.get2byteToInt(pData[i * 2 + 4], pData[i * 2 + 3]));
            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
        NotifyUI(mCanbusData, 0);
    }


    private void writePresetValue(int position, int value) {
        item_temp = mRadioData.getList_preset_item().get(position);
        if (radioType.contains("FM")) {
            item_temp.setText((value / 10f) + "");
        } else {
            item_temp.setText(value + "");
        }
        item_temp.setChecked(false);
        item_temp.setVisible(true);
        item_temp.setBackground(R.drawable.radio_preset_n);
    }

    String radioType = "FM";
    int presetPosition = -1;

    private void readRadioInfo(byte[] pData, int size) {
        mRadioData.getItem_tv_type().setText(Util.getData(pData[2], 0, 7) == 0 ? "FM" : "AM");
        radioType = Util.getData(pData[2], 0, 7) == 0 ? "FM" : "AM";
        int Frequency = Util.get2byteToInt(pData[4], pData[3]);
        if (Util.getData(pData[2], 0, 7) == 0) {
            mRadioData.getItem_tv_freq().setText(String.format("%.1f", Frequency / 10f));
            mRadioData.getItem_tv_unit().setText("MHz");
        } else {
            mRadioData.getItem_tv_freq().setText(Frequency + "");
            mRadioData.getItem_tv_unit().setText("KHz");
        }

        if (Util.getData(pData[5], 0, 7) > 0) {
            hideAllPresetItem();
            item_temp = mRadioData.getList_preset_item().get(Util.getData(pData[5], 0, 7) - 1);
            presetPosition = Util.getData(pData[5], 0, 7);
            item_temp.setChecked(true);
            item_temp.setBackground(R.drawable.radio_preset_p);
        } else {
//            hideAllPresetItem();
        }

        if (Util.getData(pData[6], 0, 7) == 1) {
            mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_p);
            mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_n);
        } else if (Util.getData(pData[6], 0, 7) == 2) {
            mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_n);
            mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_p);
        } else {
            mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_n);
            mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_n);
        }

        mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
        NotifyUI(mCanbusData, 0);
    }

    public void hideAllPresetItem() {
        for (int i = 0; i < mRadioData.getNum_preset(); i++) {
            item_temp = mRadioData.getList_preset_item().get(i);
            item_temp.setChecked(false);
            item_temp.setBackground(R.drawable.radio_preset_n);
        }

    }

    @Override
    public void callBackOnUSBClick(View v) {
        super.callBackOnUSBClick(v);
        byte[] data = new byte[4];
        data[0] = (byte) 0x02;
        data[1] = (byte) 0xAC;
        data[2] = 0x00;
        data[3] = 0x00;
        switch (v.getId()) {
            case R.id.btn_play:
                data[2] = 0x01;
                data[3] = 0x00;
                break;
            case R.id.btn_pause:
                data[2] = 0x02;
                data[3] = 0x00;
                break;
            case R.id.btn_pre:
                data[2] = 0x07;
                data[3] = 0x00;
                break;
            case R.id.btn_next:
                data[2] = 0x07;
                data[3] = 0x01;
                break;
        }
        sendCmdToCan(data, data.length);

    }

    @Override
    public void callBackOnRadioClick(View v) {
        super.callBackOnRadioClick(v);
        byte[] data = new byte[4];
        data[0] = (byte) 0x02;
        data[1] = (byte) 0xf1;
        data[2] = 0x00;
        data[3] = 0x00;
        switch (v.getId()) {
            case R.id.btn_pre_set_1:
                data[2] = 0x04;
                data[3] = 0x01;
                break;
            case R.id.btn_pre_set_2:
                data[2] = 0x04;
                data[3] = 0x02;
                break;
            case R.id.btn_pre_set_3:
                data[2] = 0x04;
                data[3] = 0x03;
                break;
            case R.id.btn_pre_set_4:
                data[2] = 0x04;
                data[3] = 0x04;
                break;
            case R.id.btn_pre_set_5:
                data[2] = 0x04;
                data[3] = 0x05;
                break;
            case R.id.btn_pre_set_6:
                data[2] = 0x04;
                data[3] = 0x06;
                break;
            case R.id.btn_pre_set_7:
                data[2] = 0x04;
                data[3] = 0x07;
                break;
            case R.id.btn_pre_set_8:
                data[2] = 0x04;
                data[3] = 0x08;
                break;
            case R.id.btn_pre_set_9:
                data[2] = 0x04;
                data[3] = 0x09;
                break;
            case R.id.btn_pre_set_10:
                data[2] = 0x04;
                data[3] = 0x0a;
                break;
            case R.id.btn_pre_set_11:
                data[2] = 0x04;
                data[3] = 0x0b;
                break;
            case R.id.btn_pre_set_12:
                data[2] = 0x04;
                data[3] = 0x0c;
                break;
            case R.id.btn_radio_seek_down:
                data[2] = (byte) 0x01;
                data[3] = 0x01;
                break;
            case R.id.btn_radio_seek_up:
                data[2] = (byte) 0x01;
                data[3] = 0x00;
                break;
            case R.id.btn_scan:
                if (mRadioData.getItem_status_scan().getBackground() == R.drawable.btn_status_scan_p) {
                    data[2] = 0x05;
                    data[3] = 0x00;
                } else {
                    data[2] = 0x05;
                    data[3] = 0x01;
                }
                break;
            case R.id.tv_type:
                if (radioType.equals("FM")) {
                    data[2] = 0x03;
                    data[3] = 0x00;
                } else {
                    data[2] = 0x03;
                    data[3] = 0x01;
                }
                break;
            case R.id.btn_save:
                if (presetPosition > 0) {
                    data[2] = 0x08;
                    data[3] = (byte) presetPosition;
                }
                break;
        }
        sendCmdToCan(data, data.length);

    }


    private int prekeycode = 0x00;

    @Override
    public void handleSWCPress(int keycode) {

        mPressType = PT_SWC;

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
                //remain
                mCurrentSWCKeyCode = 0;
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x06:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                }
                break;
            case 0x07:
                //remain
                mCurrentSWCKeyCode = 0;
                break;
            case 0x08://上一曲，菜单左
                if (isUsbHide) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else {
                    sendStringCmd("02ac0700");
                }
                break;
            case 0x09://下一曲，菜单右
                if (isUsbHide) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else {
                    sendStringCmd("02ac0701");
                }
                break;
            case 0x0A://Menu,信息，静音
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_Fengfan
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_VEZEL_HI) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                }
                break;
            case 0x0B://切源
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x0C://页面切换
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x0D://菜单上 CRV实车操作仪表盘的切源功能
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_15_SIBORUI) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                }
                break;
            case 0x0E://菜单下
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_15_SIBORUI) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                }
                break;
            case 0x0F://OK
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x22://仅17款冠道 APPS
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x23://17CRV FM
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x24://17CRV AM
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x25://17CRV USB

                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x26://17CRV Audio on
                if (MediaInfo.MediaInfo_PlayState == 0) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                } else {
                    mCurrentSWCKeyCode = 0;
                }
                break;
            case 0x27://17CRV Audio off
                if (MediaInfo.MediaInfo_PlayState == 1) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                } else {
                    mCurrentSWCKeyCode = 0;
                }
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }


    private int mPressType = 0;
    private final int PT_SWC = 1;
    private final int PT_PANEL = 2;

    @Override
    public void handleSWCRelease(int keycode) {

        if (mPressType == PT_PANEL) {
            return;
        }

        if (mbSWCLongPress) {
            mbSWCLongPress = false;
            mHandler.removeMessages(SWC_LONG_PRESS);
            mCurrentSWCKeyCode = 0;
            mSWCKeyIntervalTime = 0;
            return;
        }
        mHandler.removeMessages(SWC_LONG_PRESS);
        if (keycode != 0x00) {
            PerformSWCKey(keycode);
        }
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
    }

    private void releasePanelClick(int keycode) {

        if (mPressType == PT_SWC) {
            return;
        }

        if (mbSWCLongPress) {
            mbSWCLongPress = false;
            mHandler.removeMessages(SWC_LONG_PRESS);
            mCurrentSWCKeyCode = 0;
            mSWCKeyIntervalTime = 0;
            return;
        }
        mHandler.removeMessages(SWC_LONG_PRESS);
        if (keycode != 0x00) {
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
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
                             int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
                             String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        //不支持0xE3/0XE4/0xE5/0x98的车型不发
//    	if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15Odessey_TW
//                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_18Odessey_TW
//                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15ODYSSEY_SubTop
//                ||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HONDA_15_18_Odyssey_SMALL_MAX_360){
//            return;
//        }
        sendMediaInfo();

    }

    int oldCurrentIndex = 0;
    int oldTotalNum = 0;

    private int sendMediaInfo() {
        //媒体播放信息
        byte[] pData = new byte[18];
        pData[0] = (byte) 0x10;//length
        pData[1] = (byte) 0x98;//comId

        pData[2] = 0x00;//no use
        pData[3] = 0x00;//no use
        pData[4] = 0x00;//no use
        pData[5] = 0x00;//no use
        /*
        pData[3] = (byte) MediaInfo.mProgress;
        pData[4] = (byte) (MediaInfo.mCurrentIndex & 0xff);
        pData[5] = (byte) (MediaInfo.mCurrentIndex >> 8 & 0xff);
        */
        pData[6] = (byte) (MediaInfo.MediaInfo_CurPos / 60);//minute
        pData[7] = (byte) (MediaInfo.MediaInfo_CurPos % 60);//second

        if ((mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO)) {
            sendCmdToCan(pData, pData.length);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound1 ||
                CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound2
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16CRV_H
                || CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HONDA_12_15Civic_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_15_Civic_Low_North_American
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_15_Civic_High_North_American
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16_CRV_LOW_North_American
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16_CRV_High_North_American
        ) {
            byte[] data = new byte[15];
            data[0] = 0x0d;
            data[1] = (byte) 0xe1;
            data[2] = 0x0d;

            String sendData = String.format(Locale.ENGLISH, "%03d", MediaInfo.mCurrentIndex) + " " + String.format(Locale.ENGLISH, "%02d", MediaInfo.mMinute) + String.format(Locale.ENGLISH, "%02d", MediaInfo.mSecond);
            for (int i = 0; i < sendData.length(); i++) {
                data[i + 3] = (byte) sendData.charAt(i);
            }
            if ((mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO)) {
                sendCmdToCan(data, data.length);
            }
        } else {
            byte[] data = new byte[15];
            data[0] = 0x0d;
            data[1] = (byte) 0xe1;
            data[2] = 0x0d;

            String sendData = String.format(Locale.ENGLISH, "%03d", MediaInfo.mCurrentIndex) + " " + String.format(Locale.ENGLISH, "%02d", MediaInfo.MediaInfo_TotalNum) + "  ";
            for (int i = 0; i < sendData.length(); i++) {
                data[i + 3] = (byte) sendData.charAt(i);
            }
            if ((mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO)) {
                if (MediaInfo.mCurrentIndex != oldCurrentIndex || MediaInfo.MediaInfo_TotalNum != oldTotalNum) {
                    sendCmdToCan(data, data.length);
                    oldCurrentIndex = MediaInfo.mCurrentIndex;
                    oldTotalNum = MediaInfo.MediaInfo_TotalNum;
                }
            }
        }


        if (MediaInfo.mUpdateType == 0) {


            String className = "UTF-8";
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound2
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16CRV_H
                    || CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HONDA_12_15Civic_H
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16_CRV_High_North_American) {
                className = "UTF-16BE";
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_16_21_Civic
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22CIVI
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_Fengfan || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22CRIDE
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_19_present_Envix
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_21HY
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22YAGE
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_23XRV
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_23_24_Breeze
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HDF1_H_P
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_21CRV
                    ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_HRV_Oceania
                    ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_17_21STEPWGN
                    || CanApp.getCanBusType() ==AutoCanBusType.eCBT_HW_HONDA_22_CRV
            ) {
                className = "GBK";
            } else {
                className = "UTF-8";
            }

            byte[] ID3data = new byte[34];
            ID3data[0] = (byte) 0x20;//length
            ID3data[1] = (byte) 0xE4;//comId 歌曲名
            if (MediaInfo.MediaInfo_mTitle.length() > 0) {
                try {
                    int len = MediaInfo.MediaInfo_mTitle.getBytes(className).length;
                    byte[] TitleArray = new byte[len];
                    if (TitleArray != null) {
                        TitleArray = MediaInfo.MediaInfo_mTitle.getBytes(className);
                        if (TitleArray.length > 31) {
                            System.arraycopy(TitleArray, 0, ID3data, 2, 31);
                        } else {
                            System.arraycopy(TitleArray, 0, ID3data, 2, TitleArray.length);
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
            if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
                sendCmdToCan(ID3data, ID3data.length);
            }

            Arrays.fill(ID3data, (byte) 0x00);
            ID3data[0] = (byte) 0x20;//length
            ID3data[1] = (byte) 0xE3;// 专辑 comId

            String className1 = "UTF-8";
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound2
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16CRV_H
                    || CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HONDA_12_15Civic_H) {
                className1 = "UTF-16BE";
            } else {
                className1 = "UTF-8";
            }
            if (MediaInfo.MediaInfo_mAlbum.length() > 0) {
                try {
                    int len = MediaInfo.MediaInfo_mAlbum.getBytes(className1).length;
                    byte[] AlbumArray = new byte[len];
                    if (AlbumArray != null) {
                        AlbumArray = MediaInfo.MediaInfo_mAlbum
                                .getBytes(className1);
                        if (AlbumArray.length > 31) {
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
            if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
                sendCmdToCan(ID3data, ID3data.length);
            }


            Arrays.fill(ID3data, (byte) 0x00);
            ID3data[0] = (byte) 0x20;
            ID3data[1] = (byte) 0xE2;// 艺术家

            if (MediaInfo.MediaInfo_mArts.length() > 0) {
                try {
                    int len = MediaInfo.MediaInfo_mArts.getBytes("UTF-16BE").length;
                    byte[] ArtArray = new byte[len];
                    if (ArtArray != null) {
                        ArtArray = MediaInfo.MediaInfo_mArts.getBytes("UTF-16BE");
                        if (ArtArray.length > 31) {
                            System.arraycopy(ArtArray, 0, ID3data, 2, 31);
                        } else {
                            System.arraycopy(ArtArray, 0, ID3data, 2,
                                    ArtArray.length);
                        }
                    }
                } catch (UnsupportedEncodingException e) {
                    // // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            } else {
                for (int j = 3; j < ID3data.length; j++) {
                    ID3data[j] = 0x00;
                }
            }
            if (mCurMode == AppMode.MUSIC) {
                sendCmdToCan(ID3data, ID3data.length);
            }
            /*
            Arrays.fill(ID3data, (byte) 0x00);
            ID3data[0] = (byte) 0x20;//length
            ID3data[1] = (byte) 0xE5;//comId 文件夹名
            if (MediaInfo.MediaInfo_mDisplayname.length() > 0) {
                try {
                    int len = MediaInfo.MediaInfo_mArts.getBytes("UTF-16LE").length;
                    byte[] ArtArray = new byte[len];
                    if (ArtArray != null) {
                        ArtArray = MediaInfo.MediaInfo_mArts
                                .getBytes("UTF-16LE");
                        if (ArtArray.length > 32) {
                            System.arraycopy(ArtArray, 0, ID3data, 2, 31);
                        } else {
                            System.arraycopy(ArtArray, 0, ID3data, 2,ArtArray.length);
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
            */
        }

        return 0;
    }


    @Override
    public boolean RadioInfo() {
        //不支持0xE1的车型不发
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15Odessey_TW
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_18Odessey_TW
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15ODYSSEY_SubTop
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15_18_Odyssey_SMALL_MAX_360) {
            return false;
        }

        byte[] pData = new byte[15];
        String sendData = null;
        if (RadioInfoData.RadioInfo_band == 0) {
            pData[2] = 0x01;
            if (RadioInfoData.RadioInfo_Freq >= 10000) {
                sendData = String.format(Locale.ENGLISH, "%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
            } else {
                sendData = String.format(Locale.ENGLISH, "%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        } else if (RadioInfoData.RadioInfo_band == 1) {
            pData[2] = 0x02;
            if (RadioInfoData.RadioInfo_Freq >= 10000) {
                sendData = String.format(Locale.ENGLISH, "%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
            } else {
                sendData = String.format(Locale.ENGLISH, "%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        } else if (RadioInfoData.RadioInfo_band == 2) {
            pData[2] = 0x03;
            if (RadioInfoData.RadioInfo_Freq >= 10000) {
                sendData = String.format(Locale.ENGLISH, "%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
            } else {
                sendData = String.format(Locale.ENGLISH, "%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        } else if (RadioInfoData.RadioInfo_band == 3) {
            pData[2] = 0x04;
            sendData = String.format(Locale.ENGLISH, "%02d", RadioInfoData.RadioInfo_FreqNum) + " " + RadioInfoData.RadioInfo_Freq;
        } else if (RadioInfoData.RadioInfo_band == 4) {
            pData[2] = 0x05;
            sendData = String.format(Locale.ENGLISH, "%02d", RadioInfoData.RadioInfo_FreqNum) + " " + RadioInfoData.RadioInfo_Freq;
        }

        pData[0] = 0x0D;
        pData[1] = (byte) 0xE1;

        for (int i = 0; i < sendData.length(); i++) {
            pData[i + 3] = (byte) sendData.charAt(i);
        }

        if (mCurMode == AppMode.TUNER) {
            Log.e(TAG, "send data success");
            sendCmdToCan(pData, pData.length);
        }

        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        int decade = vol / 10;
        int unit = vol % 10;

        byte[] volData = new byte[15];
        volData[0] = (byte) 0x0D;
        volData[1] = (byte) 0xE1;
        volData[2] = (byte) 0x20;
        volData[3] = (byte) 86;
        volData[4] = (byte) 79;
        volData[5] = (byte) 76;
        volData[6] = (byte) 32;
        volData[7] = (byte) (48 + decade);
        volData[8] = (byte) (48 + unit);
        volData[9] = (byte) 32;
        volData[10] = (byte) 32;
        volData[11] = (byte) 32;
        volData[12] = (byte) 32;
        volData[13] = (byte) 32;
        volData[14] = (byte) 32;
        sendCmdToCan(volData, 15);
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }


    private int preMin = -1;

    @Override
    public void TimeChangCallBack() {
        // 本田凌派不支持时间设置
        super.TimeChangCallBack();

        Time t = new Time();
        t.setToNow();
        if (t.second % 0x03 == 0) {
            byte[] data = new byte[4];
            data[0] = 0x02;
            data[1] = (byte) 0x24;
            data[3] = 0x02;
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_12CRV) {
                data[2] = 0x1A;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HDF1) {
                data[2] = 0x58;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HDF1_H_P) {
                data[2] = 0x21;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_17CRV
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_19CRV) {
                data[2] = 0x22;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound1
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16_CRV_LOW_North_American) {
                data[2] = 0x1D;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound2 || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_16CRV) {
                data[2] = 0x1F;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15Odessey_TW) {
                data[2] = 0x24;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_18Odessey_TW) {
                data[2] = 0x25;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_19SPIRIOR) {
                data[2] = 0x29;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_20_VE1) {
                data[2] = 0x2A;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_21CRV||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22_CRV) {
                data[2] = 0x2B;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_21HY) {
                data[2] = 0x2C;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22CIVI) {
                data[2] = 0x2D;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22YAGE) {
                data[2] = 0x2E;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22CRIDE) {
                data[2] = 0x2F;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_21FIT) {
                data[2] = 0x30;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_19ELYSION) {
                data[2] = 0x28;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15ODYSSEY_SubTop) {
                data[2] = (byte) 0x27;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_20ODYSSEY_MACAO) {
                data[2] = (byte) 0x33;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22STEP_SWG) {
                data[2] = (byte) 0x34;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_17ACURA_MDX) {
                data[2] = (byte) 0x35;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_23XRV
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_14_present_XRV) {
                data[2] = (byte) 0x36;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_14_present_Vezel
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_VEZEL_HI) {
                data[2] = (byte) 0x57;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_17_present_Gienia) {
                data[2] = (byte) 0x5A;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_15_Civic_Low_North_American) {
                data[2] = (byte) 0x1D;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_15_Civic_High_North_American) {
                data[2] = (byte) 0x1C;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_16_21_Civic) {
                data[2] = (byte) 0x3F;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_17_present_Avancier) {
                data[2] = (byte) 0x5E;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_16_18_Elysion) {
                data[2] = (byte) 0x41;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15_present_City) {
                data[2] = (byte) 0x5B;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_Fengfan) {
                data[2] = (byte) 0x2F;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15_present_Greiz) {
                data[2] = (byte) 0x59;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_15_SIBORUI) {
                data[2] = (byte) 0x5D;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_18_Present_Clarity) {
                data[2] = (byte) 0x37;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16_CRV_High_North_American) {
                data[2] = (byte) 0x1C;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15_18_Odyssey_High_360) {
                data[2] = (byte) 0x26;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15_18_Odyssey_MAX_360) {
                data[2] = (byte) 0x27;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15_18_Odyssey_SMALL_MAX_360) {
                data[2] = (byte) 0x31;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_19_present_Odyssey) {
                data[2] = (byte) 0x40;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_13_17_Accord) {
                data[2] = (byte) 0x42;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_18_21_Accord) {
                data[2] = (byte) 0x23;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_14_20_Freed) {
                data[2] = (byte) 0x43;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_23_present_Freed) {
                data[2] = (byte) 0x44;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22_present_ZRV) {
                data[2] = (byte) 0x50;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_23_present_HRV) {
                data[2] = (byte) 0x51;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_17_present_URV) {
                data[2] = (byte) 0x52;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_21_present_LIFE) {
                data[2] = (byte) 0x53;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_21_present_MNV) {
                data[2] = (byte) 0x54;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_19_present_Envix) {
                data[2] = (byte) 0x55;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22_present_Integra) {
                data[2] = (byte) 0x56;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_14_present_Jazz) {
                data[2] = (byte) 0x5C;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15_present_Pilot_North_American) {
                data[2] = (byte) 0x38;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_19_present_Passport_North_American) {
                data[2] = (byte) 0x39;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_18_present_Insight_North_American) {
                data[2] = (byte) 0x3A;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_16_21_ACURA_CDX) {
                data[2] = (byte) 0x32;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_23_24_Breeze) {
                data[2] = (byte) 0x5F;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_17_21_CRV_L) {
                data[2] = (byte) 0x10;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_17_21_CRV_H) {
                data[2] = (byte) 0x11;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_12_Civic) {
                data[2] = (byte) 0x1A;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_14_Civic_L) {
                data[2] = (byte) 0x1B;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_14_Civic_H) {
                data[2] = (byte) 0x1E;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_LXNA) {
                data[2] = (byte) 0x60;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_EXNA) {
                data[2] = (byte) 0x61;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_EXLNA_S) {
                data[2] = (byte) 0x62;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_EXLNA_R) {
                data[2] = (byte) 0x63;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_EXLNA_N) {
                data[2] = (byte) 0x64;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_EXLNA_NR) {
                data[2] = (byte) 0x65;
                sendCmdToCan(data, data.length);
            }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_Tour) {
                data[2] = (byte) 0x66;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_Tour_Elite) {
                data[2] = (byte) 0x67;
                sendCmdToCan(data, data.length);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_HRV_Oceania) {
                data[2] = (byte) 0x6A;
                sendCmdToCan(data, data.length);
            }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_17_21STEPWGN) {
                data[2] = (byte) 0x6B;
                sendCmdToCan(data, data.length);
            }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16CRV_H||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HONDA_12_15Civic_H) {
                data[2] = (byte) 0x19;
                sendCmdToCan(data, data.length);
            } else {
                data[2] = (byte) 0x01;
                sendCmdToCan(data, data.length);
            }

            data = null;
        }


        ContentResolver cv = mServiceContext.getContentResolver();
        String strTimeFormat = android.provider.Settings.System.getString(cv, android.provider.Settings.System.TIME_12_24);
        Calendar mCalendar = Calendar.getInstance();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_15_SIBORUI
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound1
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_16CRV
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound2
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16CRV_H
                || CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HONDA_12_15Civic_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12CRV
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15CRV_HI
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_15_Civic_Low_North_American
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_15_Civic_High_North_American
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16_CRV_LOW_North_American
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16_CRV_High_North_American
        ) {
            byte[] set_data = new byte[12];
            set_data[0] = (byte) 0x0A;
            set_data[1] = (byte) 0xCB;
            set_data[2] = (byte) 0x00;
            set_data[3] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
            set_data[4] = (byte) mCalendar.get(Calendar.MINUTE);
            set_data[5] = (byte) mCalendar.get(Calendar.SECOND);
            if (mCalendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                set_data[6] = 7;
            } else {
                set_data[6] = (byte) (mCalendar.get(Calendar.DAY_OF_WEEK) - 1);
            }
            set_data[7] = (byte) 0x00;
            set_data[8] = (byte) (mCalendar.get(Calendar.YEAR) - 2000);
            set_data[9] = (byte) (mCalendar.get(Calendar.MONTH) + 1);
            set_data[10] = (byte) mCalendar.get(Calendar.DATE);
            set_data[11] = (byte) 0x00;
            sendCmdToCan(set_data, set_data.length);
        } else {
            if (preMin != mCalendar.get(Calendar.MINUTE)) {
                preMin = mCalendar.get(Calendar.MINUTE);
                byte[] set_data = new byte[5];
                set_data[0] = (byte) 0x03;//length
                set_data[1] = (byte) 0xB5;//comId
                if (strTimeFormat == null || "12".equals(strTimeFormat)) {
                    int hour = mCalendar.get(Calendar.HOUR_OF_DAY);
                    if (hour > 12) {
                        hour = hour - 12;
                    }
                    set_data[2] = (byte) hour;
                } else {
                    set_data[2] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
                }
                set_data[3] = (byte) mCalendar.get(Calendar.MINUTE);
                set_data[4] = (byte) mCalendar.get(Calendar.SECOND);

                if (set_data[2] > 23 || set_data[3] > 59 || set_data[4] > 59 || set_data[2] < 0 || set_data[3] < 0 || set_data[4] < 0) {
                    Log.e("XYG", "HDF1 Data Error in TimeChange");
                } else {
                    sendCmdToCan(set_data, set_data.length);
                }
            }
        }

//        sendSpeedInfo();
    }

    private void sendSpeedInfo() {
        Calendar mCalendar = Calendar.getInstance();
        if (mCalendar.get(Calendar.SECOND) % 3 == 0) {
            byte[] set_data = new byte[5];
            set_data[0] = (byte) 0x03;//length
            set_data[1] = (byte) 0x6A;//comId
            set_data[2] = (byte) 0x32;
            set_data[3] = (byte) 0x32;
            set_data[4] = (byte) 0x32;

            sendCmdToCan(set_data, set_data.length);
        }
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        Log.d("LWL", "ModeChangCallBack curMode==" + curMode);
        byte[] pData = new byte[15];
        pData[0] = (byte) 0x0D;//length
        pData[1] = (byte) 0xE1;//comId
        switch (mCurMode) {
            case AppMode.TUNER:
                RadioInfo();
                return;
            case AppMode.MUSIC:
            case AppMode.VIDEO://usb
                pData[2] = 0x0D;
                break;
            case AppMode.DVD:
                pData[2] = 0x06;
                break;
            case AppMode.NAVI:
                pData[2] = 0x09;
                break;
            case AppMode.AUX:
                pData[2] = 0x0C;
                break;
            case AppMode.FRONT_AUX:
                break;
            case AppMode.TV:
                pData[2] = 0x08;
                break;
            case AppMode.BTA2DP:
                Log.d("LWL", "ModeChangCallBack curMode BTA2DP==" + curMode);
                pData[2] = (byte) 0x85;
                break;
            case AppMode.BTHFP:
                break;
            case AppMode.IPOD:
                pData[2] = 0x0B;
                break;
            case CanDataBaseDecorder.POWER_OFF:
                pData[2] = 0x00;
                break;
            default:
                return;
        }
        for (int i = 3; i < 15; i++) {
            pData[i] = 0;
        }
        sendCmdToCan(pData, pData.length);
    }

    //
    private void handleCarBasicInfo(byte[] pData, int size) {

        mCanbusData.m_ACC = Util.getData(pData[2], 0, 0);
        mCanbusData.m_ILL = Util.getData(pData[2], 1, 1);
        mCanbusData.m_REV = Util.getData(pData[2], 2, 2);
        mCanbusData.m_PARK = Util.getData(pData[2], 3, 3);
        mCanbusData.m_Speed = pData[3];

        //方控
        if (pData[5] == 0x01) {//按下
            handleSWCPress(pData[4] & 0xFF);
        } else if (pData[5] == 0x00) {// 释放按键
            handleSWCRelease(mCurrentSWCKeyCode);
            prekeycode = 0x00;
        }

        //显示亮度
        int illuminPWM = pData[7] & 0xff;
        if (illuminPWM >= 0 && illuminPWM <= 100) {
            handleCanIlluminPWM(illuminPWM);
        }
        //方向盘转角
        readAngleInfo(pData[8], pData[9]);

    }

    //
    private void readAngleInfo(byte high, byte low) {
        char eps = (char) 0;
        int direction;

        if (Util.getData(high, 7, 7) == 0) {
            direction = -1;//right
        } else {
            direction = 1;//left
        }

        int tmpdata = Util.get2byteToInt((byte) (high & 0x7f), low);
//        int tmpdata = (high&0x7f)*256+low;
//        Log.e("XYG", "tmpdata is "+tmpdata);
        eps = (char) (tmpdata / 96);// 0x0000~0x1450
        if (eps > 54) {
            eps = 54;
        }
        if (CanRadarVedioWindow.getInst() != null) {
//            Log.e("XYG", "angle direction is "+direction+"  eps is "+(float)eps);
            CanRadarVedioWindow.getInst().UpdateBackCarView(direction, eps);
        }
    }

    //
    private int mPreCarDetail = -1;

    private void handleCarDetailInfo(byte[] pData, int size) {
        if (mPreCarDetail == -1) {
            mPreCarDetail = Util.getData(pData[4], 2, 7);
        } else {
            if (mPreCarDetail == Util.getData(pData[4], 2, 7)) {
                return;
            } else {
                mPreCarDetail = Util.getData(pData[4], 2, 7);
            }
        }

        //门状态
        mDoorView.mFront = Util.getData(pData[4], 2);
        mDoorView.mRear = Util.getData(pData[4], 3);
        mDoorView.mFrontLeft = Util.getData(pData[4], 7);
        mDoorView.mFrontRight = Util.getData(pData[4], 6);
        mDoorView.mRearLeft = Util.getData(pData[4], 5);
        mDoorView.mRearRight = Util.getData(pData[4], 4);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            mDoorView.RefreshWithoutTimeout();
        }
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);
        if (AccOn == 0x00) {
            mPreCarDetail = -1;
        }
    }

    public int mCurrentOilRange = 0; // 当前页面油耗量程
    public int mHistoryOilRange = 0;// 历史页面油耗量程
    String mCurHistoryOilUnit = "mpg";

    private void readCurrentOilInfo(byte[] pData, int size) {
        float fInstantOil = pData[2];
        if (fInstantOil > 21 || fInstantOil < 0) {
            fInstantOil = -1;
        }
        float fCurAverageOil = dealDate(Util.get2byteToInt(pData[3], pData[4]), (byte) 0xFFFF, 0.1f);
        float fLastTimeAverageOil = dealDate(Util.get2byteToInt(pData[5], pData[6]), (byte) 0xFFFF, 0.1f);
        float fAvrageoil = dealDate(Util.get2byteToInt(pData[7], pData[8]), (byte) 0xFFFF, 0.1f);
        float fTrip_A = dealDate(Util.get3byteToInt(pData[9], pData[10], pData[11]), (byte) 0xFFFFFF, 0.1f);
        float fDriveDistance = dealDate(Util.get2byteToInt(pData[12], pData[13]), (byte) 0xFFFF, 1f);

        float fAverageSpeed = dealDate(Util.get1byteToShort(pData[16]), (byte) 0xFFFF, 1f);
        float fTimeHour = dealDate(Util.get1byteToShort(pData[17]), (byte) 0xFFFF, 1f);
        float fTimeMinutes = dealDate(Util.get1byteToShort(pData[18]), (byte) 0xFFFF, 1f);

        String sInstantOil = dealDateInvalid(fInstantOil, -1, "----");
        String sCurAverageOil = dealDateInvalid(fCurAverageOil, -1, "----");
        String sLastTimeAverageOil = dealDateInvalid(fLastTimeAverageOil, -1, "----");
        String sAvrageoil = dealDateInvalid(fAvrageoil, -1, "----");
        String sTrip_A = dealDateInvalid(fTrip_A, -1, "----");
        String sDriveDistance = dealDateInvalid(fDriveDistance, -1, "----");
        String sAverageSpeed = dealDateInvalid(fAverageSpeed, -1, "----");
        String sTimeHour = dealDateInvalid(fTimeHour, -1, "----");
        String sTimeMinutes = dealDateInvalid(fTimeMinutes, -1, "----");

        String mDriveDistanceUnit = getUnit(Util.getData(pData[14], 7), "km", "mile");
        String mTripAUnit = getUnit(Util.getData(pData[14], 6), "km", "mile");
        String mAverageOilUnit = getUnit(Util.getData(pData[14], 4, 5), "mpg", "km/L", "L/100mk");
        mCurHistoryOilUnit = getUnit(Util.getData(pData[14], 2, 3), "mpg", "km/L", "L/100mk");
        String mInstantOilUnit = getUnit(Util.getData(pData[14], 0, 1), "mpg", "km/L", "L/100mk");

        mCurrentOilRange = getOilRange(pData);

        mOIL_data.getoIL_Data_Current1().getItem_progressbar().setProgress_max(mCurrentOilRange);
        mOIL_data.getoIL_Data_Current1().getItem_progressbar().setProgress((int) fInstantOil);
        mOIL_data.getoIL_Data_Current1().getItem_oil_vaule().setText(sInstantOil + mInstantOilUnit);

        mOIL_data.getoIL_Data_Current2().getItem_progressbar().setProgress_max(mCurrentOilRange);
        mOIL_data.getoIL_Data_Current2().getItem_progressbar().setProgress((int) fCurAverageOil);
        mOIL_data.getoIL_Data_Current2().getItem_oil_vaule().setText(sCurAverageOil + mCurHistoryOilUnit);

        mOIL_data.getoIL_Data_Current3().getItem_progressbar().setProgress_max(mCurrentOilRange);
        mOIL_data.getoIL_Data_Current3().getItem_progressbar().setProgress((int) fLastTimeAverageOil);
        mOIL_data.getoIL_Data_Current3().getItem_oil_vaule().setText(sLastTimeAverageOil + mCurHistoryOilUnit);

        mOIL_data.getoIL_Data_Current4().getItem_progressbar().setProgress_max(mCurrentOilRange);
        mOIL_data.getoIL_Data_Current4().getItem_progressbar().setProgress((int) fAvrageoil);
        mOIL_data.getoIL_Data_Current4().getItem_oil_vaule().setText(sAvrageoil + mAverageOilUnit);

        mOIL_data.getItem_drive_distance_vaule().setText(sDriveDistance + mDriveDistanceUnit);
        mOIL_data.getItem_tripA_vaule().setText(sTrip_A + mTripAUnit);

        mOIL_data.getItem_average_speed_vaule().setText(sAverageSpeed + "km/h");
        mOIL_data.getItem_time_vaule().setText(sTimeHour + "h/" + sTimeMinutes + "m");

        mCanbusData.setRefreshType(CanBaseData.CanOilType);
    }

    public float dealDate(float mDate, byte value, float param) {
        float mResult = 0;
        if (mDate == value) {
            mResult = -1;
        } else {
            mResult = mDate * param;
        }
        return mResult;
    }

    public String dealDateInvalid(float mDate, int value, String Invalid) {
        String mResult = "----";
        if (mDate == value) {
            mResult = Invalid;
        } else {
            mResult = String.format("%.1f", mDate);
        }
        return mResult;
    }

    public String getUnit(float value, String aUnit, String bUnit) {
        String mResult = "km";
        if (value == 0) {
            mResult = aUnit;
        } else if (value == 1) {
            mResult = bUnit;
        }
        return mResult;
    }

    public String getUnit(float value, String aUnit, String bUnit, String cUnit) {
        String mResult = "mpg";
        if (value == 0) {
            mResult = aUnit;
        } else if (value == 1) {
            mResult = bUnit;
        } else if (value == 2) {
            mResult = cUnit;
        }
        return mResult;
    }

    public int getOilRange(byte[] pData) {
        int mCurrentOilRange = 60;
        switch (pData[15]) {
            case 0x00:
                mCurrentOilRange = 60;
                break;
            case 0x01:
                mCurrentOilRange = 10;
                break;
            case 0x02:
                mCurrentOilRange = 12;
                break;
            case 0x03:
                mCurrentOilRange = 20;
                break;
            case 0x04:
                mCurrentOilRange = 30;
                break;
            case 0x05:
                mCurrentOilRange = 40;
                break;
            case 0x06:
                mCurrentOilRange = 50;
                break;
            case 0x07:
                mCurrentOilRange = 70;
                break;
            case 0x08:
                mCurrentOilRange = 80;
                break;
            case 0x09:
                mCurrentOilRange = 90;
                break;
            case 0x0A:
                mCurrentOilRange = 100;
                break;
            default:
                mCurrentOilRange = 60;
                break;
        }
        return mCurrentOilRange;
    }

    private void readHistoryOilInfo(byte[] pData, int size) {

        float fHistory1Mileage = dealDate(Util.get3byteToInt(pData[2], pData[3], pData[4]), (byte) 0xFFFFFF, 0.1f);
        float fHistory1Oil = dealDate(Util.get2byteToInt(pData[5], pData[6]), (byte) 0xFFFF, 0.1f);

        float fHistory2Mileage = dealDate(Util.get3byteToInt(pData[7], pData[8], pData[9]), (byte) 0xFFFFFF, 0.1f);
        float fHistory2Oil = dealDate(Util.get2byteToInt(pData[10], pData[11]), (byte) 0xFFFF, 0.1f);

        float fHistory3Mileage = dealDate(Util.get3byteToInt(pData[12], pData[13], pData[14]), (byte) 0xFFFFFF, 0.1f);
        float fHistory3Oil = dealDate(Util.get2byteToInt(pData[15], pData[16]), (byte) 0xFFFF, 0.1f);

        String sHistory1Mileage = dealDateInvalid(fHistory1Mileage, -1, "----");
        String sHistory1Oil = dealDateInvalid(fHistory1Oil, -1, "----");

        String sHistory2Mileage = dealDateInvalid(fHistory2Mileage, -1, "----");
        String sHistory2Oil = dealDateInvalid(fHistory2Oil, -1, "----");

        String sHistory3Mileage = dealDateInvalid(fHistory3Mileage, -1, "----");
        String sHistory3Oil = dealDateInvalid(fHistory3Oil, -1, "----");

        if (mCurrentOilRange != 0) {
            mHistoryOilRange = mCurrentOilRange;
        } else {
            mHistoryOilRange = 100;
        }

        mOIL_data.getoIL_Data_History1().getItem_progressbar().setProgress_max(mHistoryOilRange);
        mOIL_data.getoIL_Data_History1().getItem_progressbar().setProgress((int) fHistory1Oil);
        mOIL_data.getoIL_Data_History1().getItem_oil_vaule().setText(sHistory1Oil + mCurHistoryOilUnit);
        mOIL_data.getoIL_Data_History1().getItem_mileage_vaule().setText(sHistory1Mileage + "km");

        mOIL_data.getoIL_Data_History2().getItem_progressbar().setProgress_max(mHistoryOilRange);
        mOIL_data.getoIL_Data_History2().getItem_progressbar().setProgress((int) fHistory2Oil);
        mOIL_data.getoIL_Data_History2().getItem_oil_vaule().setText(sHistory2Oil + mCurHistoryOilUnit);
        mOIL_data.getoIL_Data_History2().getItem_mileage_vaule().setText(sHistory2Mileage + "km");

        mOIL_data.getoIL_Data_History3().getItem_progressbar().setProgress_max(mHistoryOilRange);
        mOIL_data.getoIL_Data_History3().getItem_progressbar().setProgress((int) fHistory3Oil);
        mOIL_data.getoIL_Data_History3().getItem_oil_vaule().setText(sHistory3Oil + mCurHistoryOilUnit);
        mOIL_data.getoIL_Data_History3().getItem_mileage_vaule().setText(sHistory3Mileage + "km");

        mCanbusData.setRefreshType(CanBaseData.CanOilType);
    }

    //17 CRV
    private void panelClick(byte[] pData, int size) {
        if (pData[3] == 0x01) {//按下
            mPressType = PT_PANEL;

            if ((pData[2] & 0xFF) == prekeycode) {
                return;
            }
            prekeycode = pData[2] & 0xFF;

            switch (pData[2]) {
                case 0x02:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    break;
                case 0x03:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    break;
                case 0x09:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                    break;
                case 0x10:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                    break;
                case 0x1F:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                    break;
                case 0x45://VOL+
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    break;
                case 0x46://VOL-
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    break;
                case 0x4B:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                    break;
                case 0x54://xm1
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                    break;
                case 0x55://xm2
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                    break;
                case 0x56://disc
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                    break;
                case 0x57://TUNE SKIP+
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_DOWN;
                    break;
                case 0x58://TUNE SKIP-
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_UP;
                    break;
                case 0x5B://TUNE SCAN+
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    break;
                case 0x5C://TUNESCAN-
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    break;
                case 0x5D://CH FOLDER+ FMAM预存台切换
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
                    break;
                case 0x5E://CH FOLDER- FMAM预存台切换
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
                    break;
                default:
                    mCurrentSWCKeyCode = 0;
                    break;
            }
        } else if (pData[3] == 0x00) {
            releasePanelClick(mCurrentSWCKeyCode);
            prekeycode = 0;
        }
    }

    int old_rear_data = 0;
    /*15奥德赛
     * 15锋范，16哥瑞
     * 16思域
     * 18雅阁
     */
    private byte[] previousData = null;
    private int preClimate = 0;

    private void readAirInfo(byte[] pData, int size) {
        if (previousData == null) {
            previousData = pData;
        } else {
            if (Arrays.equals(previousData, pData)) {
                return;
            } else {
                previousData = pData;
            }
        }
        item_6F1A.setItemIndex(Util.getData(pData[2], 7));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
        int unit = Util.getData(pData[2], 7);
        air_obj.airPower(Util.getData(pData[2], 6));
        if (Util.getData(pData[2], 6) == 0) {
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            return;
        }
        air_obj.ACMax(Util.getData(pData[2], 5) == 0 ? 0 : 2);

        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.Sync(Util.getData(pData[2], 2));
        air_obj.AC(Util.getData(pData[2], 0));
        if (Util.getData(pData[3], 4) == 1) {
            air_obj.cycleMode(1);
        } else {
            air_obj.cycleMode(2);
        }

        air_obj.leftChairWind(Util.getData(pData[3], 0, 1));
        air_obj.rightChairWind(Util.getData(pData[3], 2, 3));
        air_obj.rearDisFog(Util.getData(pData[4], 5));
        air_obj.frontDisFog(Util.getData(pData[4], 4));
        air_obj_rear.autoMode(Util.getData(pData[4], 7));
        air_obj.LockRear(Util.getData(pData[4], 6));
        air_obj_rear.windLevelMax(5);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_17ACURA_MDX) {
            air_obj_rear.autoMode(Util.getData(pData[4], 7));
            air_obj.setRearLock(Util.getData(pData[4], 6));
            air_obj_rear.windLevelMax(5);
            if (Util.getData(pData[10], 0, 7) == 0) {
                air_obj_rear.airPower(0);
                air_obj_rear.windLevel(0);
            } else {
                air_obj_rear.airPower(1);
                air_obj_rear.windLevel(pData[10] & 0xff);
            }

            air_obj_rear.windMode(windModeRear(Util.getData(pData[11], 0, 7)));
            if ((pData[12] & 0xFF) == 0xFE) {
                air_obj_rear.setLeftTemp("LO");
                air_obj_rear.setRightTemp("LO");
            } else if ((pData[12] & 0xFF) == 0xFF) {
                air_obj_rear.setLeftTemp("HI");
                air_obj_rear.setRightTemp("HI");
            } else {
                if (unit == 0) {
                    air_obj_rear.setLeftTemp((pData[12] & 0xFF) * 0.5f + getStr(R.string.Centigrade));
                    air_obj_rear.setRightTemp((pData[12] & 0xFF) * 0.5f + getStr(R.string.Centigrade));
                } else {
                    air_obj_rear.setLeftTemp((pData[12] & 0xFF) * 0.5f + getStr(R.string.Fahrenheit));
                    air_obj_rear.setRightTemp((pData[12] & 0xFF) * 0.5f + getStr(R.string.Fahrenheit));
                }

            }
        }

        //仅17冠道
        air_obj.leftChairHeat(Util.getData(pData[4], 0, 1));
        air_obj.rightChairHeat(Util.getData(pData[4], 2, 3));

        switch (Util.getData(pData[6], 0, 3)) {//主驾吹风模式
            case 0x02:
                air_obj.windMode(MyContants.WM_UP);
                break;
            case 0x03:
                air_obj.windMode(MyContants.WM_DOWN);
                break;
            case 0x04:
                air_obj.windMode(MyContants.WM_UP_DOWN);
                break;
            case 0x05:
                air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
                break;
            case 0x06:
                air_obj.windMode(MyContants.WM_PARALLEL);
                break;
            case 0x07:
                air_obj.windMode(MyContants.WM_UP_PARALLEL);
                break;
            case 0x0A:
                air_obj.windMode(MyContants.WM_UP_PARALLEL_DOWN);
                break;
            default:
                air_obj.windMode(MyContants.WM_NULL);
                break;
        }

        switch (Util.getData(pData[6], 4, 7)) {//副驾吹风模式
            case 0x02:
                air_obj.setWindModeRight(MyContants.WM_UP);
                break;
            case 0x03:
                air_obj.setWindModeRight(MyContants.WM_DOWN);
                break;
            case 0x04:
                air_obj.setWindModeRight(MyContants.WM_UP_DOWN);
                break;
            case 0x05:
                air_obj.setWindModeRight(MyContants.WM_PARALLEL_DOWN);
                break;
            case 0x06:
                air_obj.setWindModeRight(MyContants.WM_PARALLEL);
                break;
            case 0x07:
                air_obj.setWindModeRight(MyContants.WM_UP_PARALLEL);
                break;
            case 0x0A:
                air_obj.setWindModeRight(MyContants.WM_UP_PARALLEL_DOWN);
                break;
            default:
                air_obj.setWindModeRight(MyContants.WM_NULL);
                break;
        }

        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[7], 0, 3));

        if ((pData[8] & 0xFF) == 0xFE) {
            air_obj.setLeftTemp("LO");
        } else if ((pData[8] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else {
            if (unit == 0) {
                air_obj.setLeftTemp((pData[8] & 0xFF) * 0.5f + getStr(R.string.Centigrade));
            } else {
                air_obj.setLeftTemp((pData[8] & 0xFF) * 0.5f + getStr(R.string.Fahrenheit));
            }

        }
        if ((pData[9] & 0xFF) == 0xFE) {
            air_obj.setRightTemp("LO");
        } else if ((pData[9] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("HI");
        } else {
            if (unit == 0) {
                air_obj.setRightTemp((pData[9] & 0xFF) * 0.5f + getStr(R.string.Centigrade));
            } else {
                air_obj.setRightTemp((pData[9] & 0xFF) * 0.5f + getStr(R.string.Fahrenheit));
            }

        }

//      pData[10];//后排空调开关暂不显示  0x00关, 1~5, 其他无效
        air_obj_rear.windLevel(pData[10]);
        air_obj_rear.windMode(dealRearWindMode(pData[11] & 0xff));
        if ((pData[12] & 0xFF) == 0xFE) {
            air_obj_rear.setLeftTemp("LO");
        } else if ((pData[12] & 0xFF) == 0xFF) {
            air_obj_rear.setLeftTemp("HI");
        } else {
            if (unit == 0) {
                air_obj_rear.setLeftTemp((pData[12] & 0xFF) * 0.5f + getStr(R.string.Centigrade));
            } else {
                air_obj_rear.setLeftTemp((pData[12] & 0xFF) * 0.5f + getStr(R.string.Fahrenheit));
            }

        }
        air_obj_rear.setRightTemp("REAR");

        if (CanApp.getCanBusType() != AutoCanBusType.eCBT_HW_15_SIBORUI) {//除了15思铂睿 其他支持Climate
            if (preClimate == 0 && pData[5] != 0x00) {//Climate 弹出空调菜单
                if (mServiceContext != null) {
                    Util.goToFragment(mServiceContext,
                            Fragment_AirSetMondeo.class.getName());
                }
            }
            preClimate = (int) pData[5];
        }
        int oldrearData = Util.getData(pData[4], 7) + Util.get3byteToInt(pData[10], pData[11], pData[12]);
        if (oldrearData != old_rear_data && CanApp.air_show) {
            mAirView_rear.Refresh();
            mAirView.HideMsg();
            old_rear_data = oldrearData;
            return;
        }

        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                && CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }

        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private int dealRearWindMode(int data) {
        switch (data) {
            case 1:
                return MyContants.WM_DOWN;
            case 2:
                return MyContants.WM_PARALLEL;
            case 3:
                return MyContants.WM_PARALLEL_DOWN;
        }
        return MyContants.WM_NULL;
    }

    private int windModeRear(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_DOWN;
            case 0x02:
                return MyContants.WM_PARALLEL;
            case 0x03:
                return MyContants.WM_PARALLEL_DOWN;
            default:
                return MyContants.WM_NULL;
        }
    }

    private void readRadarInfo(byte[] pData, int size) {

        int mRadarOpen = pData[12] & 0xFF;
        if (mRadarOpen == 0) {
            mRadarVedioView.mRearLeft = 8;
            mRadarVedioView.mRearMidLeft = 8;
            mRadarVedioView.mRearMidRight = 8;
            mRadarVedioView.mRearRight = 8;
            mRadarVedioView.mFrontLeft = 8;
            mRadarVedioView.mFrontRight = 8;
            mRadarVedioView.mFrontMidLeft = 8;
            mRadarVedioView.mFrontMidRight = 8;
        } else {
            mRadarVedioView.mRearLeft = pData[2] * 2 - 2;
            Log.e("XYG", "mRadarView.mRearLeft" + mRadarVedioView.mRearLeft);
            if (mRadarVedioView.mRearLeft < 0 || mRadarVedioView.mRearLeft > 8) {
                mRadarVedioView.mRearLeft = 8;
            }
            mRadarVedioView.mRearMidLeft = pData[3] * 2 - 2;
            if (mRadarVedioView.mRearMidLeft < 0 || mRadarVedioView.mRearMidLeft > 8) {
                mRadarVedioView.mRearMidLeft = 8;
            }
            mRadarVedioView.mRearMidRight = pData[4] * 2 - 2;
            if (mRadarVedioView.mRearMidRight < 0 || mRadarVedioView.mRearMidRight > 8) {
                mRadarVedioView.mRearMidRight = 8;
            }
            mRadarVedioView.mRearRight = pData[5] * 2 - 2;
            if (mRadarVedioView.mRearRight < 0 || mRadarVedioView.mRearRight > 8) {
                mRadarVedioView.mRearRight = 8;
            }
            mRadarVedioView.mFrontLeft = pData[6] * 2 - 2;
            if (mRadarVedioView.mFrontLeft < 0 || mRadarVedioView.mFrontLeft > 8) {
                mRadarVedioView.mFrontLeft = 8;
            }
            mRadarVedioView.mFrontMidLeft = pData[7] * 2 - 2;
            if (mRadarVedioView.mFrontMidLeft < 0 || mRadarVedioView.mFrontMidLeft > 8) {
                mRadarVedioView.mFrontMidLeft = 8;
            }
            mRadarVedioView.mFrontMidRight = pData[8] * 2 - 2;
            if (mRadarVedioView.mFrontMidRight < 0 || mRadarVedioView.mFrontMidRight > 8) {
                mRadarVedioView.mFrontMidRight = 8;
            }
            mRadarVedioView.mFrontRight = pData[9] * 2 - 2;
            if (mRadarVedioView.mFrontRight < 0 || mRadarVedioView.mFrontRight > 8) {
                mRadarVedioView.mFrontRight = 8;
            }
        }
        mRadarVedioView.mRearLeft_backup = mRadarVedioView.mRearLeft;
        mRadarVedioView.mRearMidLeft_backup = mRadarVedioView.mRearMidLeft;
        mRadarVedioView.mRearMidRight_backup = mRadarVedioView.mRearMidRight;
        mRadarVedioView.mRearRight_backup = mRadarVedioView.mRearRight;
        mRadarVedioView.mFrontLeft_backup = mRadarVedioView.mFrontLeft;
        mRadarVedioView.mFrontRight_backup = mRadarVedioView.mFrontRight;
        mRadarVedioView.mFrontMidLeft_backup= mRadarVedioView.mFrontMidLeft;
        mRadarVedioView.mFrontMidRight_backup= mRadarVedioView.mFrontMidRight;
        if (mRadarVedioView.getShow()) {
//            Log.e("XYG", "mRadarVideoView show");
//            mRadarView.RefreshWithoutTimeout();
            mRadarVedioView.RefreshWithoutTimeout();
//            mRadarVedioView.RefreshUpdata();
        }

    }

    private void readScreenInfo(byte[] pData, int size) {
        switch (pData[3]) {
            case 0x01:
                item_F2F2.setItemIndex(0);
                cameraMode = 0;
                break;
            case 0x02:
                item_F2F2.setItemIndex(1);
                cameraMode = 1;
                break;
            case 0x03:
                item_F2F2.setItemIndex(2);
                cameraMode = 2;
                break;
        }
        if (mRadarVedioView.getShow()) {
            //刷新雷达界面UI
            mRadarVedioView.RefreshWithoutTimeout();
        }

        mCanbusData.mRightVedio = pData[4];
        rightVedio();

        item_F20C.setItemIndex(Util.getData(pData[5], 0));
        new SharedPreferencesUtil(mContext).put("honda_right_vedio", item_F20C.getItemIndex());
        int timeIndex = Util.getData(pData[5], 2, 3);
        if (timeIndex >= 0 && timeIndex <= 1) {
            item_F20C_2.setItemIndex(timeIndex);
        }

        //TODO 切源
        if (Util.getData(pData[5], 7, 7) == 1) {
        } else {

        }

        item_F20D.setItemIndex(Util.getData(pData[8], 0));
        item_F20D_2.setItemIndex(Util.getData(pData[8], 1));
        item_F20D_3.setItemIndex(Util.getData(pData[8], 2));
        item_F20D_4.setItemIndex(Util.getData(pData[8], 3));

        item_F20E.setItemIndex(Util.getData(pData[7], 0, 7));
        item_F20F.setItemIndex(Util.getData(pData[6], 0, 7));
        if (Util.getData(pData[6], 0, 7) == 1) {
            handle360Video(true);
        } else {
            handle360Video(false);
        }
        //
        item_F214.setItemIndex(Util.getData(pData[2], 4));
        item_F215.setItemIndex(Util.getData(pData[2], 5));
        item_F213.setItemIndex(Util.getData(pData[2], 2, 3));
        item_F212.setItemIndex(Util.getData(pData[2], 0, 1));
        item_F211.setItemIndex(Util.getData(pData[8], 5));
        item_F210.setItemIndex(Util.getData(pData[8], 4));

        item_F208.setItemIndex(Util.getData(pData[5], 2, 3));
        item_F207.setItemIndex(Util.getData(pData[4], 0, 7));
        if (Util.getData(pData[4], 0, 7) == 1) {
            handleRightVideo(true);
        } else {
            handleRightVideo(false);
        }

        //item_F2F2.setItemIndex(Util.getData(pData[3],0,7));

        mCanbusData.m360CameraState = (pData[6] & 0xff);
        if (mCanbusData.m360CameraState == 0x01) {
            mRadarVedioView.SetRadarDisplay(2, true);
            if (CanRadarVedioWindow.getInst() != null) {
                CanRadarVedioWindow.getInst().UpdateBackCarView(-1, (char) 0);
            }
        } else {
            mRadarVedioView.SetRadarDisplay(0, true);
        }


        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);

    }

    private void readSettingLight(byte[] pData, int size) {
        item_6C06.setItemIndex(Util.getData(pData[3], 7, 7));
        item_6C05.setItemIndex(Util.getData(pData[2], 3, 3));
        item_6C04.setItemIndex(Util.getData(pData[2], 0, 2));
        item_6C03.setItemIndex(Util.getData(pData[3], 4, 6));
        item_6C02.setItemIndex(Util.getData(pData[3], 2, 3));
        item_6C01.setItemIndex(Util.getData(pData[3], 0, 1));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void readSettingRemote(byte[] pData, int size) {
        item_6B05.setItemIndex(Util.getData(pData[3], 4));
        item_6B04.setItemIndex(Util.getData(pData[3], 3));
        item_6B03.setItemIndex(Util.getData(pData[3], 2));
        item_6B02.setItemIndex(Util.getData(pData[3], 1));
        item_6B01.setItemIndex(Util.getData(pData[3], 0));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readSettingDoor(byte[] pData, int size) {
        item_6D09.setItemIndex(Util.getData(pData[2], 2));
        item_6D08.setItemIndex(Util.getData(pData[2], 3));
        item_6D07.setItemIndex(Util.getData(pData[2], 1));
        item_6D06.setItemIndex(Util.getData(pData[2], 0));
        item_6D05.setItemIndex(Util.getData(pData[3], 6, 7));
        item_6D04.setItemIndex(Util.getData(pData[3], 4, 5));
        item_6D03.setItemIndex(Util.getData(pData[3], 3));
        item_6D02.setItemIndex(Util.getData(pData[3], 1, 2));
        item_6D01.setItemIndex(Util.getData(pData[3], 0));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readSettingDriveSupport(byte[] pData, int size) {
        //item_6E06.setItemIndex(Util.getData(pData[2], 1,3));
        item_6E08.setItemIndex(Util.getData(pData[2], 0));
        item_6E07.setItemIndex(Util.getData(pData[3], 6, 7));
        item_6E04.setItemIndex(Util.getData(pData[3], 4, 5));
        item_6E03.setItemIndex(Util.getData(pData[3], 3));
        item_6E02.setItemIndex(Util.getData(pData[3], 2));
        item_6E01.setItemIndex(Util.getData(pData[3], 0, 1));
        item_6E0A.setItemIndex(Util.getData(pData[2], 4));
        item_6E0B.setItemIndex(Util.getData(pData[2], 5));
        item_6E09.setItemIndex(Util.getData(pData[2], 1, 3));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readSettingScreenState(byte[] pData, int size) {
        item_6F0A.setItemIndex(Util.getData(pData[2], 7));
        item_6F09.setItemIndex(Util.getData(pData[2], 6));
        item_6F06.setItemIndex(Util.getData(pData[2], 5));
        item_6F07.setItemIndex(Util.getData(pData[2], 4));
        item_6F08.setItemIndex(Util.getData(pData[2], 3));
        item_6F05.setItemIndex(Util.getData(pData[2], 2));
        item_6F04.setItemIndex(Util.getData(pData[2], 0, 1));
        item_6F0D.setItemIndex(Util.getData(pData[3], 7));
        item_6F03.setItemIndex(Util.getData(pData[3], 5, 6));
        item_6F02.setItemIndex(Util.getData(pData[3], 3, 4));
        item_6F01.setItemIndex(Util.getData(pData[3], 0, 2));

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readDrivePostureSetting(byte[] pData, int size) {

        item_6F10.setItemIndex(Util.getData(pData[2], 5));
        item_6F0F.setItemIndex(Util.getData(pData[2], 4));
        item_6F0E.setItemIndex(Util.getData(pData[2], 0, 3));
        item_6F0B.setItemIndex(Util.getData(pData[4], 1));
        item_6F0C.setItemIndex(Util.getData(pData[4], 0));

        item_6F12.setItemIndex(Util.getData(pData[2], 6));
        item_6F11.setItemIndex(Util.getData(pData[3], 1));
        item_6F14.setItemIndex(Util.getData(pData[3], 2));
        item_6F13.setItemIndex(Util.getData(pData[3], 0));
        item_6F15.setItemIndex(Util.getData(pData[5], 7));
        item_6F16.setItemIndex(Util.getData(pData[5], 6));
        item_6F17.setItemIndex(Util.getData(pData[5], 4, 5));
        if (Util.getData(pData[5], 2, 3) == 0) {
            item_phoneCharge.setShowValue(getStr(R.string.no_tips));
        } else if (Util.getData(pData[5], 2, 3) == 2) {
            item_phoneCharge.setShowValue(getStr(R.string.bnr_gs_hand_down));
        } else if (Util.getData(pData[5], 2, 3) == 3) {
            item_phoneCharge.setShowValue(getStr(R.string.mp_charging));
        }

        if (Util.getData(pData[6], 4, 7) >= 1) {
            item_6F18.setItemIndex(Util.getData(pData[6], 4, 7) - 1);
        }
        item_6F19.setItemIndex(Util.getData(pData[6], 3));
        item_6F20.setItemIndex(Util.getData(pData[9],0,3));
        item_6F23.setItemIndex(Util.getData(pData[9],4));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readRearDoor(byte[] pData, int size) {

        item_7A01.setItemIndex(Util.getData(pData[3], 0));
        item_7A02.setItemIndex(Util.getData(pData[3], 1));
        item_7A03.setItemIndex(Util.getData(pData[3], 2));
        item_7A04.setItemIndex(Util.getData(pData[3], 3));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readEqSettings(byte[] pData, int size) {
        int vol = Util.byteToInt(pData[2]);
        int balace = Util.byteToInt(pData[3]);
        int fade = Util.byteToInt(pData[4]);
        int bass = Util.byteToInt(pData[5]);
        int mid = Util.byteToInt(pData[6]);
        int treb = Util.byteToInt(pData[7]);

        int surround = Util.getData(pData[8], 0);//
        int carSpeedVol = Util.getData(pData[8], 1, 2);//
        int megabass = Util.getData(pData[8], 4, 7);

        mCanbusData.m_bSoundSwitch = (byte) surround;

        if (mCanbusData.m_bCarSpeedVol != carSpeedVol) {
            mCanbusData.m_bCarSpeedVol = (byte) carSpeedVol;
        }

        if (mCanbusData.m_bFad != fade) {
            mCanbusData.m_bFad = (byte) (fade);
        }

        if (mCanbusData.m_bBal != balace) {
            mCanbusData.m_bBal = (byte) (balace);
        }

        if (mCanbusData.m_bBass != bass) {
            mCanbusData.m_bBass = (byte) (bass);
        }

        if (mCanbusData.m_bTre != treb) {
            mCanbusData.m_bTre = (byte) (treb);
        }

        if (mCanbusData.m_bMid != mid) {
            mCanbusData.m_bMid = (byte) (mid);
        }

        if (mCanbusData.m_bmegabass != megabass) {
            mCanbusData.m_bmegabass = (byte) (megabass);
        }

        if (mCanbusData.m_bCurrVol != vol) {
            mCanbusData.m_bCurrVol = (byte) vol;
        }
        Log.e(TAG, "vol:" + vol + " mCanbusData.m_bFad:" + mCanbusData.m_bFad + " mCanbusData.m_bBal:" + mCanbusData.m_bBal);

        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, 0);

        Log.e(TAG, "vol:" + vol + " balance:" + balace + " fade:" + fade + " bass:" + bass + " treb:" + treb + " surround:" + surround);
    }

    private void switchSource(byte[] pData, int size) {
        Intent it = null;
        ComponentName cn = null;
        switch (pData[2] & 0xff) {
            case 0x20:
            case 0x21:
                if (mCurMode != AppMode.TUNER) {
                    PerformSWCKey(K_BAND);
                }
                break;
            case 0x22:
                if (mCurMode != AppMode.MUSIC && mCurMode != AppMode.VIDEO) {
                    PerformSWCKey(K_MUSIC);
                }
                break;
            case 0x23:
                if (mCurMode != AppMode.BTA2DP) {
                    Util.startA2Dp(mContext);
                }
                break;
            case 0x24:
                if (mCurMode != AppMode.AUX) {
                    PerformSWCKey(K_AUX_IN);
                }
                break;
            case 0x25://17 CRV AudioApps
                PerformSWCKey(K_NAVI);
                break;
            default:
                break;
        }
    }

    private void rightVedio() {
        int value = (Integer) new SharedPreferencesUtil(mContext).get("honda_right_vedio", 0);
        if (value == 0) {
            return;
        }

        if (mCanbusData.mRightVedio == 0) {//右視开关关闭
            if (mbackCarStatus != START) {
                handleRightVideo(false);
            }
        } else {
            if (mbackCarStatus != START) {
                handleRightVideo(true);
            }
        }
    }
    //end

    /**
     * 判断某个界面是否在前台
     *
     * @param context   Context
     * @param className 界面的类名
     * @return 是否在前台显示
     */
    @SuppressWarnings("deprecation")
    public static boolean isForeground(Context context, String className) {
        if (context == null || TextUtils.isEmpty(className)) {
            return false;
        }
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> list = am.getRunningTasks(1);
//        boolean flag=false;
        for (ActivityManager.RunningTaskInfo taskInfo : list) {
            if (taskInfo.topActivity.getShortClassName().contains(className)) { // 说明它已经启动了
//                flag = true;
                return true;
            }
        }
        return false;
    }

    /**
     * 如果有差异，则需子类复写实现跳转
     */
    @Override
    public void dealAirSet() {
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext,
                    Fragment_AirSetMondeo.class.getName());
        }
    }

    //原车USB
    private OIL_Data mOIL_data;

    @Override
    public OIL_Data getOilData() {
        return mOIL_data;
    }

    private void initOilData() {
        mOIL_data = new OIL_Data();

        mOIL_data.setItem_layout_history_page(new OIL_Item());
        mOIL_data.getItem_layout_history_page().setVisible(false);
        mOIL_data.setItem_layout_current_page(new OIL_Item());
        mOIL_data.getItem_layout_current_page().setVisible(true);

        //瞬时油耗
        setCurrentText(mOIL_data, 0, getStr(R.string.instantoil), "0", "mpg");
        //本次平均油耗
        setCurrentText(mOIL_data, 1, getStr(R.string.curaverageoil), "0", "mpg");
        //瞬时油耗
        setCurrentText(mOIL_data, 2, getStr(R.string.lastaverageoil), "0", "mpg");
        //平均油耗
        setCurrentText(mOIL_data, 3, getStr(R.string.avrageoil), "0", "mpg");

        //续航里程
        mOIL_data.setItem_drive_distance_title(new OIL_Item());
        mOIL_data.getItem_drive_distance_title().setVisible(true);
        mOIL_data.getItem_drive_distance_title().setText(getStr(R.string.hw_bk_conti_mile));
        mOIL_data.setItem_drive_distance_vaule(new OIL_Item_Bar());
        mOIL_data.getItem_drive_distance_vaule().setVisible(true);
        mOIL_data.setItem_tripA_title(new OIL_Item());
        mOIL_data.getItem_tripA_title().setVisible(true);
        mOIL_data.setItem_tripA_vaule(new OIL_Item());
        mOIL_data.getItem_tripA_vaule().setVisible(true);

        mOIL_data.setItem_btn_curCanInfo(new OIL_Item());
        mOIL_data.getItem_btn_curCanInfo().setVisible(true);

        mOIL_data.setItem_average_speed_title(new OIL_Item());
        mOIL_data.getItem_average_speed_title().setVisible(true);
        mOIL_data.setItem_average_speed_vaule(new OIL_Item_Bar());
        mOIL_data.getItem_average_speed_vaule().setVisible(true);
        mOIL_data.setItem_time_title(new OIL_Item());
        mOIL_data.getItem_time_title().setVisible(true);
        mOIL_data.setItem_time_vaule(new OIL_Item());
        mOIL_data.getItem_time_vaule().setVisible(true);
        mOIL_data.setItem_layout_average_speed(new OIL_Item());
        mOIL_data.getItem_layout_average_speed().setVisible(false);
        mOIL_data.setItem_btn_historyBtn(new OIL_Item());
        mOIL_data.getItem_btn_historyBtn().setVisible(true);

        //平均车速
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_P_12CRV) {
            mOIL_data.getItem_layout_average_speed().setVisible(true);
            mOIL_data.getItem_btn_historyBtn().setVisible(false);
        }

        setHistoryText(mOIL_data, 0, getStr(R.string.honda_HistoryOil1), "0", "MPG", "km", true);
        setHistoryText(mOIL_data, 1, getStr(R.string.honda_HistoryOil2), "0", "MPG", "km", true);
        setHistoryText(mOIL_data, 2, getStr(R.string.honda_HistoryOil3), "0", "MPG", "km", true);
    }

    private void setCurrentText(OIL_Data mOIL_data, int num, String title, String value, String unit) {
        OIL_Data_Current mOIL_Data_Current = mOIL_data.getList_item_Current().get(num);
        if (mOIL_Data_Current != null) {
            mOIL_Data_Current.setItem_oil_title(new OIL_Item());
            mOIL_Data_Current.getItem_oil_title().setVisible(true);
            mOIL_Data_Current.getItem_oil_title().setText(title);

            mOIL_Data_Current.setItem_progressbar(new OIL_Item_Bar());
            mOIL_Data_Current.getItem_progressbar().setVisible(true);
            mOIL_Data_Current.getItem_progressbar().setText(value);

            mOIL_Data_Current.setItem_oil_vaule(new OIL_Item());
            mOIL_Data_Current.getItem_oil_vaule().setVisible(true);
            mOIL_Data_Current.getItem_oil_vaule().setText(unit);
        }
    }

    private void setHistoryText(OIL_Data mOIL_data, int num, String title, String value, String unit, String unit2, boolean flag) {

        OIL_Data_History mOIL_Data_History = mOIL_data.getList_item_Histroy().get(num);
        if (mOIL_Data_History != null) {
            mOIL_Data_History.setItem_oil_title(new OIL_Item());
            mOIL_Data_History.getItem_oil_title().setVisible(true);
            mOIL_Data_History.getItem_oil_title().setText(title);

            mOIL_Data_History.setItem_progressbar(new OIL_Item_Bar());
            mOIL_Data_History.getItem_progressbar().setVisible(true);
            mOIL_Data_History.getItem_progressbar().setText(value);

            mOIL_Data_History.setItem_oil_vaule(new OIL_Item());
            mOIL_Data_History.getItem_oil_vaule().setVisible(true);
            mOIL_Data_History.getItem_oil_vaule().setText(unit);

            mOIL_Data_History.setItem_mileage_vaule(new OIL_Item());
            mOIL_Data_History.getItem_mileage_vaule().setVisible(true);
            mOIL_Data_History.getItem_mileage_vaule().setText(unit2);

            mOIL_Data_History.setItem_layout(new OIL_Item());
            mOIL_Data_History.getItem_layout().setVisible(flag);
        }
    }

    @Override
    public void callBackOnOILClick(View v) {
        super.callBackOnOILClick(v);

        switch (v.getId()) {
            case R.id.historyBtn:
                mOIL_data.getItem_layout_history_page().setVisible(true);
                mOIL_data.getItem_layout_current_page().setVisible(false);
                break;
            case R.id.curCanInfo:
                mOIL_data.getItem_layout_history_page().setVisible(false);
                mOIL_data.getItem_layout_current_page().setVisible(true);
                break;
        }
        mCanbusData.setRefreshType(CanBaseData.CanOilType);
        NotifyUI(mCanbusData, 0);
    }

    ArrayList<ICarInfoItem> myCarInfoList = null;

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    ICarInfoItem item_Engine_Speed = new CarInfoItem();
    ICarInfoItem item_speed = new CarInfoItem();
    //电池电量
    ICarInfoItem item_battery_volume = new CarInfoItem();
    //车轮驱动电机
    ICarInfoItem item_wheel_motor = new CarInfoItem();
    //电池驱动电机
    ICarInfoItem item_battery_motor = new CarInfoItem();
    //发动机驱动车轮
    ICarInfoItem item_engine_wheel = new CarInfoItem();
    //发动机驱动车轮
    ICarInfoItem item_engine_motor = new CarInfoItem();
    //电机驱动车轮
    ICarInfoItem item_motor_wheel = new CarInfoItem();
    //电机驱动电池
    ICarInfoItem item_motor_battery = new CarInfoItem();

    private void readOilEleInfo(byte[] pData, int size) {
        mCanbusData.mBattery = Util.getData(pData[2], 0, 6) * 8 / 100;
        mCanbusData.mMotorToBattery = Util.getData(pData[3], 0);
        mCanbusData.mMotorToWheel = Util.getData(pData[3], 1);
        mCanbusData.mEngineToMotor = Util.getData(pData[3], 2);
        mCanbusData.mEngineToWheel = Util.getData(pData[3], 3);
        mCanbusData.mBatteryToMotor = Util.getData(pData[3], 4);
        mCanbusData.mWheelToMotor = Util.getData(pData[3], 5);
//        mCanbusData.mBatteryToMotorWheel = Util.getData(pData[3],6);
//        mCanbusData.mMotorWheelToBattery = Util.getData(pData[3],7);
        mCanbusData.setRefreshType(CanBaseData.CanOilType);
        NotifyUI(mCanbusData, 0x1f);
    }

    private void readCarInfo(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }

        float engine_Speed = Util.get2byteToInt(pData[4], pData[5]);
        item_Engine_Speed.setTitle(getStr(R.string.hw_cq_rotation));
        item_Engine_Speed.setValue(Util.floatCutOne(engine_Speed) + "");
        if (engine_Speed == 0xffff) {
            item_Engine_Speed.setValue("_._");
        }
        if (!myCarInfoList.contains(item_Engine_Speed)) {
            myCarInfoList.add(item_Engine_Speed);
        }

        float temp_speed = Util.get2byteToInt(pData[6], pData[7]);
        item_speed.setTitle(getStr(R.string.hw_cq_speed));
        item_speed.setValue(Util.floatCutOne(temp_speed) + "");
        if (temp_speed == 0xffff) {
            item_speed.setValue("_._");
        }
        if (!myCarInfoList.contains(item_speed)) {
            myCarInfoList.add(item_speed);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    //开始导航
    private static final int BEGIN_NAVIGATION = 8;
    private static final int END_NAVIGATION = 9;

    //开始模拟导航
    public static final int BEGIN_SIMULATE_NAVIGATION = 10;
    private static final int PAUSE_SIMULATE_NAVIGATION = 11;
    private static final int END_SIMULATE_NAVIGATION = 12;
    private boolean isNavi = false;
    private int mCurNextdistance = 0;
    private int mNextdistance = 0;

    @Override
    public void NaviInfoChange(Intent intent) {
        super.NaviInfoChange(intent);
        int type = intent.getIntExtra("KEY_TYPE", 0);
        if (type == 10019) {
            int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
            if (state == BEGIN_NAVIGATION || state == BEGIN_SIMULATE_NAVIGATION) {
                isNavi = true;
            } else if (state == END_NAVIGATION || state == PAUSE_SIMULATE_NAVIGATION || state == END_SIMULATE_NAVIGATION) {
                isNavi = false;
            }
        }
        if (type != 10001) {//引导信息
            return;
        }
        //当前导航路段剩余距离（到一个点的距离）
        int nextPotDistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS, 0);
        //转向图标编号
        int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
        //限速速度
        int mCAMERA_SPEED = intent.getIntExtra(GuideInfoExtraKey.CAMERA_SPEED, 0);
        //车辆指南针方向，正北顺时针转角度数，自己算方向
        int direction = intent.getIntExtra(GuideInfoExtraKey.CAR_DIRECTION, 0);
        mNextdistance = 0;
        int nextdistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS, 0);
        if (mCurNextdistance < nextdistance) {
            mNextdistance = nextdistance;
        }

        byte[] data = new byte[21];
        data[0] = 19;
        data[1] = (byte) 0x94;
        if (isNavi) {
            data[2] = (byte) 0x80;
        } else {
            data[2] = 0x00;
        }
        data[3] = (byte) 0x80;
        data[4] = 0x00;
        data[5] = 0x00;
        data[6] = 0x00;
        data[7] = 0x00;
        Log.i(TAG, "NaviInfoChange　nextdistance:" + nextdistance);
        if (mNextdistance == 0) {
            data[8] = 0;   //到下一个点的百分比
        } else {
            data[8] = (byte) (nextdistance * 100 / mNextdistance);
        }
        data[9] = 0x00;
        data[10] = 0x00;
        data[11] = (byte) ((nextPotDistance * 10) >> 8);
        data[12] = (byte) (nextPotDistance * 10);
        data[13] = getDirection(direction);
        data[14] = 0x00;
        data[15] = 0x00;
        data[16] = 0x00;
        data[17] = 0x00;
        data[18] = getIcon(naviIcon);
        data[19] = 0x01;
        data[20] = (byte) mCAMERA_SPEED;
        sendCmdToCan(data, data.length);
    }

    private byte getIcon(int icon) {
        byte rIcon = 0;
        switch (icon) {
            case GuideInfoExtraKey.ICON_GO_STRAIGHT_LINE:
                rIcon = 1;
                break;
            case GuideInfoExtraKey.ICON_RIGHT_FRONT:
                rIcon = 2;
                break;
            case GuideInfoExtraKey.ICON_TURN_RIGHT:
                rIcon = 3;
                break;
            case GuideInfoExtraKey.ICON_RIGHT_REAR:
                rIcon = 4;
                break;
            case GuideInfoExtraKey.ICON_LEFT_TURN_AROUNT:
            case GuideInfoExtraKey.ICON_TURN_AROUND_RIGHT:
                rIcon = 5;
                break;
            case GuideInfoExtraKey.ICON_LEFT_REAR:
                rIcon = 6;
                break;
            case GuideInfoExtraKey.ICON_TURN_LEFT:
                rIcon = 7;
                break;
            case GuideInfoExtraKey.ICON_LEFT_FRONT:
                rIcon = 8;
                break;
            default:
                rIcon = 9;
                break;
        }
        return rIcon;
    }

    private byte getDirection(int direction) {
        byte result = 0x00;
        //根据正北顺时针角度划分方位
        if ((direction >= 0 && direction < 30) || direction >= 300) {
            result = 0x07;//北
        } else if (direction >= 30 && direction < 60) {
            result = 0x08;//东北
        } else if (direction >= 60 && direction < 120) {
            result = 0x01;//东
        } else if (direction >= 120 && direction < 150) {
            result = 0x02;// 东南
        } else if (direction >= 150 && direction < 210) {
            result = 0x03;// 南
        } else if (direction >= 210 && direction < 240) {
            result = 0x04;// 西南
        } else if (direction >= 240 && direction < 300) {
            result = 0x05;// 西
        } else if (direction >= 300 && direction < 330) {
            result = 0x06;// 西北
        }
        return result;
    }

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    IMenuItem menuSetting = new MenuItem();

    ISettingItem item_F2F2 = new SettingItem();
    String[][] item_F2F2_tip = {
            {getStr(R.string.HDF1_CameraMode_WideAngle), getStr(R.string.HDF1_CameraMode_Standard), getStr(R.string.HDF1_CameraMode_Overlook)},
            {"02F201FF", "02F202FF", "02F203FF"}};

    ISettingItem item_F206 = new SettingItem();

    ISettingItem item_F207 = new SettingItem();
    String[][] item_F207_tip = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"02F20700", "02F20701"}};

    ISettingItem item_F208 = new SettingItem();
    String[][] item_F208_tip = {
            {getStr(R.string.HDF1_0s), getStr(R.string.HDF1_2s)},
            {"02F20800", "02F20801"}};

    ISettingItem item_F20C = new SettingItem();
    String[][] item_F20C_tip = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"02F20C00", "02F20C01"}};

    ISettingItem item_F20C_2 = new SettingItem();
    String[][] item_F20C_2_tip = {
            {getStr(R.string.HDF1_0s), getStr(R.string.HDF1_2s)},
            {"02F20C04", "02F20C05"}};

    ISettingItem item_F20D = new SettingItem();
    String[][] item_F20D_tip = {
            {getStr(R.string.HDF1_Hide), getStr(R.string.HDF1_Show)},
            {"02F20D00", "02F20D01"}};

    ISettingItem item_F20D_2 = new SettingItem();
    String[][] item_F20D_2_tip = {
            {getStr(R.string.HDF1_Hide), getStr(R.string.HDF1_Show)},
            {"02F20D02", "02F20D03"}};

    ISettingItem item_F20D_3 = new SettingItem();
    String[][] item_F20D_3_tip = {
            {getStr(R.string.HDF1_Hide), getStr(R.string.HDF1_Show)},
            {"02F20D04", "02F20D05"}};

    ISettingItem item_F20D_4 = new SettingItem();
    String[][] item_F20D_4_tip = {
            {getStr(R.string.HDF1_Narrow), getStr(R.string.HDF1_Broad)},
            {"02F20D06", "02F20D07"}};

    ISettingItem item_F20E = new SettingItem();
    String[][] item_F20E_tip = {
            {getStr(R.string.HDF1_Hide), getStr(R.string.HDF1_Show)},
            {"02F20E00", "02F20E01"}};

    ISettingItem item_F20F = new SettingItem();
    String[][] item_F20F_tip = {
            {getStr(R.string.HDF1_Hide), getStr(R.string.HDF1_Show)},
            {"02F20F00", "02F20F01"}};

    ISettingItem item_F210 = new SettingItem();
    String[][] item_F210_tip = {
            {getStr(R.string.HDF1_Hide), getStr(R.string.HDF1_Show)},
            {"02F21000", "02F21001"}};

    ISettingItem item_F211 = new SettingItem();
    String[][] item_F211_tip = {
            {getStr(R.string.HDF1_BackStop), getStr(R.string.HDF1_ParallelStop)},
            {"02F21100", "02F21101"}};

    ISettingItem item_F212 = new SettingItem();
    String[][] item_F212_tip = {
            {getStr(R.string.HDF1_FrontNormalSight_Q), getStr(R.string.HDF1_PreScreen)
                    , getStr(R.string.FrontWideSight), getStr(R.string.FrontSidesSight)},
            {"02F21200", "02F21201", "02F21202", "02F21203"}};

    ISettingItem item_F213 = new SettingItem();
    String[][] item_F213_tip = {
            {getStr(R.string.HDF1_RearNormalSight_Q), getStr(R.string.HDF1_PreScreen), getStr(R.string.RearWideSight), getStr(R.string.RearNormalSight)},
            {"02F21300", "02F21301", "02F21302", "02F21303"}};

    ISettingItem item_F214 = new SettingItem();
    String[][] item_F214_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"02F21400", "02F21401"}};

    ISettingItem item_F215 = new SettingItem();
    String[][] item_F215_tip = {
            {getStr(R.string.GMLeftHand), getStr(R.string.GMRightHand)},
            {"02F21500", "02F21501"}};

    ISettingItem item_6C01 = new SettingItem();
    String[][] item_6C01_tip = {
            {getStr(R.string.HDF1_INVALUE), getStr(R.string.HDF1_15s), getStr(R.string.HDF1_30s), getStr(R.string.HDF1_60s)},
            {"026C0100", "026C0101", "026C0102", "026C0103"}};

    ISettingItem item_6C02 = new SettingItem();
    String[][] item_6C02_tip = {
            {getStr(R.string.HDF1_INVALUE), getStr(R.string.HDF1_15s), getStr(R.string.HDF1_30s), getStr(R.string.HDF1_60s)},
            {"026C0200", "026C0201", "026C0202", "026C0203"}};

    ISettingItem item_6C03 = new SettingItem();
    String[][] item_6C03_tip = {
            {getStr(R.string.HDF1_lowest), getStr(R.string.HDF1_lower), getStr(R.string.HDF1_medium), getStr(R.string.HDF1_higer), getStr(R.string.HDF1_highest)},
            {"026C0300", "026C0301", "026C0302", "026C0303", "026C0304"}};

    ISettingItem item_6C04 = new SettingItem();
    String[][] item_6C04_tip = {
            {getStr(R.string.HDF1_lowest), getStr(R.string.HDF1_lower), getStr(R.string.HDF1_medium), getStr(R.string.HDF1_higer), getStr(R.string.HDF1_highest)},
            {"026C0400", "026C0401", "026C0402", "026C0403", "026C0404"}};

    ISettingItem item_6C05 = new SettingItem();
    String[][] item_6C05_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026C0500", "026C0501"}};

    ISettingItem item_6C06 = new SettingItem();
    String[][] item_6C06_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026C0600", "026C0601"}};

    ISettingItem item_6B01 = new SettingItem();
    String[][] item_6B01_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026B0100", "026B0101"}};

    ISettingItem item_6B02 = new SettingItem();
    String[][] item_6B02_tip = {
            {getStr(R.string.HDF1_Small), getStr(R.string.HDF1_Big)},
            {"026B0200", "026B0201"}};

    ISettingItem item_6B03 = new SettingItem();
    String[][] item_6B03_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026B0300", "026B0301"}};

    ISettingItem item_6B04 = new SettingItem();
    String[][] item_6B04_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026B0400", "026B0401"}};
    ISettingItem item_6B05 = new SettingItem();
    String[][] item_6B05_tip = {
            {getStr(R.string.PeugeotDriverDoor), getStr(R.string.PeugeotAllDoor)},
            {"026B0500", "026B0501"}};

    ISettingItem item_6D01 = new SettingItem();
    String[][] item_6D01_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026D0100", "026D0101"}};

    ISettingItem item_6D02 = new SettingItem();
    String[][] item_6D02_tip = {
            {getStr(R.string.HDF1_INVALUE), getStr(R.string.HDF1_30s), getStr(R.string.HDF1_60s), getStr(R.string.HDF1_90s)},
            {"026D0200", "026D0201", "026D0202", "026D0203"}};

    ISettingItem item_6D03 = new SettingItem();
    String[][] item_6D03_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026D0300", "026D0301"}};

    ISettingItem item_6D04 = new SettingItem();
    String[][] item_6D04_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_LiandongSpeed), getStr(R.string.HDF1_LiandongRemoveP)},
            {"026D0400", "026D0401", "026D0402"}};

    ISettingItem item_6D05 = new SettingItem();
    String[][] item_6D05_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_LiandongP), getStr(R.string.raise_hd_ig_off), getStr(R.string.driver_door_open_linkage)},
            {"026D0500", "026D0501", "026D0502", "026D0503"}};

    ISettingItem item_6D06 = new SettingItem();
    String[][] item_6D06_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026D0600", "026D0601"}};

    ISettingItem item_6D07 = new SettingItem();
    String[][] item_6D07_tip = {
            {getStr(R.string.PeugeotDriverDoor), getStr(R.string.PeugeotAllDoor)},
            {"026D0700", "026D0701"}};
    ISettingItem item_6D08 = new SettingItem();
    String[][] item_6D08_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026D0800", "026D0801"}};
    ISettingItem item_6D09 = new SettingItem();
    String[][] item_6D09_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026D0900", "026D0901"}};

    ISettingItem item_6E01 = new SettingItem();
    String[][] item_6E01_tip = {
            {getStr(R.string.HDF1_INVALUE), getStr(R.string.HDF1_far), getStr(R.string.HDF1_medium), getStr(R.string.HDF1_near)},
            {"026E0100", "026E0101", "026E0102", "026E0103"}};

    ISettingItem item_6E02 = new SettingItem();
    String[][] item_6E02_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026E0200", "026E0201"}};

    ISettingItem item_6E03 = new SettingItem();
    String[][] item_6E03_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026E0300", "026E0301"}};

    ISettingItem item_6E04 = new SettingItem();
    String[][] item_6E04_tip = {
            {getStr(R.string.HDF1_INVALUE), getStr(R.string.HDF1_medium), getStr(R.string.HDF1_wide), getStr(R.string.HDF1_onlyAlarm)},
            {"026E0400", "026E0401", "026E0402", "026E0403"}};

    ISettingItem item_6E05 = new SettingItem();
    String[][] item_6E05_tip = {
            {getStr(R.string.hw_bk_set_reset)},
            {"026E0501"}};

    ISettingItem item_6E06 = new SettingItem();
    String[][] item_6E06_tip = {
            {getStr(R.string.hw_bk_set_reset)},
            {"026E0601"}};

    ISettingItem item_6E07 = new SettingItem();
    String[][] item_6E07_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_sight_alarm), getStr(R.string.HDF1_sight_touch_alarm)},
            {"026E0700", "026E0701", "026E0702"}};

    ISettingItem item_6E08 = new SettingItem();
    String[][] item_6E08_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026E0800", "026E0801"}};

    ISettingItem item_6E09 = new SettingItem();
    String[][] item_6E09_tip = {
            {getStr(R.string.HDF1_INVALUE), getStr(R.string.HDF1_standard), getStr(R.string.HDF1_delay), getStr(R.string.HDF1_onlyAlarm), getStr(R.string.HDF1_advance)},
            {"026E0900", "026E0901", "026E0902", "026E0903", "026E0904"}};

    ISettingItem item_6E0A = new SettingItem();
    String[][] item_6E0A_tip = {
            {getStr(R.string.str_activated_during_control), getStr(R.string.str_automatic_specified_speed_range)},
            {"026E0A00", "026E0A01"}};

    ISettingItem item_6E0B = new SettingItem();
    String[][] item_6E0B_tip = {
            {getStr(R.string.raise_hd_attention_vision_warn), getStr(R.string.raise_hd_attention_touch_vision_warn)},
            {"026E0B00", "026E0B01"}};
    ISettingItem item_6E0C = new SettingItem();
    String[][] item_6E0C_tip = {
            {getStr(R.string.reset_oil_and_filter), getStr(R.string.reset_chassis_inspection),
                    getStr(R.string.reset_tire_rotation), getStr(R.string.reset_dust_and_pollen_filter),
                    getStr(R.string.reset_transmission_oil), getStr(R.string.reset_spark_plugs),
                    getStr(R.string.reset_engine_coolant), getStr(R.string.reset_brake_fluid), getStr(R.string.reset_air_cleaner_element)},
            {"026E0C01", "026E0C03", "026E0C04", "026E0C05", "026E0C06", "026E0C07",
                    "026E0C08", "026E0C0A", "026E0C0B"}};

    ISettingItem item_6F01 = new SettingItem();
    String[][] item_6F01_tip = {
            {getStr(R.string.HDF1_INVALUE), getStr(R.string.HDF1_f3), getStr(R.string.HDF1_f2), getStr(R.string.HDF1_f1), getStr(R.string.HDF1_0), getStr(R.string.HDF1_1), getStr(R.string.HDF1_2), getStr(R.string.HDF1_3)},
            {"026F0100", "026F0101", "026F0102", "026F0103", "026F0104", "026F0105", "026F0106", "026F0107"}};

    ISettingItem item_6F02 = new SettingItem();
    String[][] item_6F02_tip = {
            {getStr(R.string.link_to_charge), getStr(R.string.HDF1_LiandongAddOil), getStr(R.string.HDF1_LiandongIgniteOff), getStr(R.string.HDF1_Handmode),},
            {"026F0200", "026F0201", "026F0202", "026F0203"}};

    ISettingItem item_6F03 = new SettingItem();
    String[][] item_6F03_tip = {
            {getStr(R.string.link_to_charge), getStr(R.string.HDF1_LiandongAddOil), getStr(R.string.HDF1_LiandongIgniteOff), getStr(R.string.HDF1_Handmode),},
            {"026F0300", "026F0301", "026F0302", "026F0303"}};

    ISettingItem item_6F04 = new SettingItem();
    String[][] item_6F04_tip = {
            {getStr(R.string.HDF1_INVALUE), getStr(R.string.HDF1_higer), getStr(R.string.HDF1_medium), getStr(R.string.HDF1_lower)},
            {"026F0400", "026F0401", "026F0402", "026F0403"}};

    ISettingItem item_6F05 = new SettingItem();
    String[][] item_6F05_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F0500", "026F0501"}};

    ISettingItem item_6F06 = new SettingItem();
    String[][] item_6F06_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F0600", "026F0601"}};

    ISettingItem item_6F07 = new SettingItem();
    String[][] item_6F07_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F0700", "026F0701"}};

    ISettingItem item_6F08 = new SettingItem();
    String[][] item_6F08_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F0800", "026F0801"}};

    ISettingItem item_6F09 = new SettingItem();
    String[][] item_6F09_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F0900", "026F0901"}};

    ISettingItem item_6F0A = new SettingItem();
    String[][] item_6F0A_tip = {
            {getStr(R.string.HDF1_Unlock), getStr(R.string.HDF1_Lock)},
            {"026F0A00", "026F0A01"}};

    ISettingItem item_6F0B = new SettingItem();
    String[][] item_6F0B_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F0B00", "026F0B01"}};

    ISettingItem item_6F0C = new SettingItem();
    String[][] item_6F0C_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F0C00", "026F0C01"}};

    ISettingItem item_6F0D = new SettingItem();
    String[][] item_6F0D_tip = {
            {getStr(R.string.HDF1_smallIconOff), getStr(R.string.HDF1_smallIconOn)},
            {"026F0D00", "026F0D01"}};

    ISettingItem item_6F0E = new SettingItem();
    String[][] item_6F0E_tip = {
            {getStr(R.string.setting_one), getStr(R.string.setting_two), getStr(R.string.setting_three)},
            {"026F0E00", "026F0E01", "026F0E02"}};

    ISettingItem item_6F0F = new SettingItem();
    String[][] item_6F0F_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F0F00", "026F0F01"}};

    ISettingItem item_6F10 = new SettingItem();
    String[][] item_6F10_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F1000", "026F1001"}};

    ISettingItem item_6F11 = new SettingItem();
    String[][] item_6F11_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F1100", "026F1101"}};

    ISettingItem item_6F12 = new SettingItem();
    String[][] item_6F12_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F1200", "026F1201"}};

    ISettingItem item_6F13 = new SettingItem();
    String[][] item_6F13_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F1300", "026F1301"}};

    ISettingItem item_6F14 = new SettingItem();
    String[][] item_6F14_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F1400", "026F1401"}};

    ISettingItem item_6F15 = new SettingItem();
    String[][] item_6F15_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F1500", "026F1501"}};

    ISettingItem item_6F16 = new SettingItem();
    String[][] item_6F16_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"026F1600", "026F1601"}};

    ISettingItem item_6F17 = new SettingItem();
    String[][] item_6F17_tip = {
            {"+0 km/h", "+" + getStr(R.string.RChery5kmh),
                    "+" + getStr(R.string.RChery10kmh),
                    "+" + getStr(R.string.RChery15kmh),},
            {"026F1700", "026F1701", "026F1702", "026F1703"}};
    ISettingItem item_6F18 = new SettingItem();
    String[][] item_6F18_tip = {
            {"-5℉", "-4℉", "-3℉", "-2℉", "-1℉", "0℉", "+1℉", "+2℉", "+3℉", "+4℉", "+5℉"},
            {"026F1801", "026F1802", "026F1803", "026F1804", "026F1805",
                    "026F1806", "026F1807", "026F1808", "026F1809", "026F180A",
                    "026F180B"
            }};
    ISettingItem item_6F19 = new SettingItem();
    String[][] item_6F19_tip = {
            {"km/h·km", "mph·miles"},
            {"026F1900", "026F1901"}};

    ISettingItem item_6F1A = new SettingItem();
    String[][] item_6F1A_tip = {
            {getStr(R.string.bnr_jp_c), getStr(R.string.bnr_jp_f)},
            {"026F1A00", "026F1A01"}};

    ISettingItem item_6F20=new SettingItem();
    String[][] str_6F20={
            {getStr(R.string.instrument_select4)+getStr(R.string.display),getStr(R.string.hw_bk_carpc),getStr(R.string.str_wallpaper),getStr(R.string.raise_hd_min)+getStr(R.string.display)}
            ,{"026F2000","026F2001","026F2002","026F2003"}
    };
    ISettingItem item_6F21=new SettingItem();
    String[][] str_6F21={
            {getStr(R.string.Jeep_Yes)},{"026F2101"}
    };
    ISettingItem item_6F22=new SettingItem();
    String[][] str_6F22={
            {getStr(R.string.Jeep_Yes)},{"026F2201"}
    };
    ISettingItem item_6F23=new SettingItem();
    String[][] str_6F23={
            {getStr(R.string.OFF),getStr(R.string.ON)},{"026F2300","026F2301"}
    };

    ISettingItem item_7A01 = new SettingItem();
    String[][] item_7A01_tip = {
            {getStr(R.string.HDF1_anytime), getStr(R.string.HDF1_afterunlock)},
            {"027A0100", "027A0101"}};

    ISettingItem item_7A02 = new SettingItem();
    String[][] item_7A02_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"027A0200", "027A0201"}};

    ISettingItem item_7A03 = new SettingItem();
    String[][] item_7A03_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"027A0300", "027A0301"}};

    ISettingItem item_7A04 = new SettingItem();
    String[][] item_7A04_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"027A0400", "027A0401"}};

    ISettingItem item_9A01 = new SettingItem();
    String[][] item_9A01_tip = {
            {getStr(R.string.English), getStr(R.string.Chinese), getStr(R.string.ChineseTW), getStr(R.string.French), getStr(R.string.Spanish)},
            {"029A0101", "029A0102", "029A0103", "029A0105", "029A0107"}};

    ISettingItem item_4B04 = new SettingItem();
    String[][] item_4B04_tip = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"024B0400", "024B0401"}};

    ISettingItem item_phoneCharge = new SettingItem();

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    private void initSetting() {
        item_F2F2.setItemTitle(getStr(R.string.HDF1_CameraMode));
        item_F2F2.setItemDialogStr(item_F2F2_tip);
        item_F206.setItemTitle(getStr(R.string.HDF1_ClearHistoryOilInfo));
        item_F206.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);
        item_F207.setItemTitle(getStr(R.string.HDF1_RightCameraState));
        item_F207.setItemDialogStr(item_F207_tip);
        item_F208.setItemTitle(getStr(R.string.HDF1_RightLaneOffWatch));
        item_F208.setItemDialogStr(item_F208_tip);
        item_F20C.setItemTitle(getStr(R.string.HDF1_LaneWatchState));
        item_F20C.setItemDialogStr(item_F20C_tip);
        item_F20C_2.setItemTitle(getStr(R.string.HDF1_LaneWatchTime));
        item_F20C_2.setItemDialogStr(item_F20C_2_tip);
        item_F20D.setItemTitle(getStr(R.string.HDF1_StaticLine));
        item_F20D.setItemDialogStr(item_F20D_tip);
        item_F20D_2.setItemTitle(getStr(R.string.HDF1_DynamicLine));
        item_F20D_2.setItemDialogStr(item_F20D_2_tip);
        item_F20D_3.setItemTitle(getStr(R.string.HDF1_BackcarCamera));
        item_F20D_3.setItemDialogStr(item_F20D_3_tip);
        item_F20D_4.setItemTitle(getStr(R.string.HDF1_BackcarWidth));
        item_F20D_4.setItemDialogStr(item_F20D_4_tip);
        item_F20E.setItemTitle(getStr(R.string.HDF1_BacksightReminder));
        item_F20E.setItemDialogStr(item_F20E_tip);
        item_F20F.setItemTitle(getStr(R.string.HDF1_360Camera));
        item_F20F.setItemDialogStr(item_F20F_tip);
        item_F210.setItemTitle(getStr(R.string.HDF1_CameraShowSpeedLow));
        item_F210.setItemDialogStr(item_F210_tip);
        item_F211.setItemTitle(getStr(R.string.HDF1_PreParkMode));
        item_F211.setItemDialogStr(item_F211_tip);
        item_F212.setItemTitle(getStr(R.string.HDF1_CameraStateWhenDriving));
        item_F212.setItemDialogStr(item_F212_tip);
        item_F213.setItemTitle(getStr(R.string.HDF1_BackcarViewCameraOn));
        item_F213.setItemDialogStr(item_F213_tip);
        item_F214.setItemTitle(getStr(R.string.HDF1_CrossListener));
        item_F214.setItemDialogStr(item_F214_tip);
        item_F215.setItemTitle(getStr(R.string.car_left_right_rudder_set));
        item_F215.setItemDialogStr(item_F215_tip);

        item_6C01.setItemTitle(getStr(R.string.HDF1_InteLightReduceTime));
        item_6C01.setItemDialogStr(item_6C01_tip);
        item_6C02.setItemTitle(getStr(R.string.HDF1_FrontHeadlightTime));
        item_6C02.setItemDialogStr(item_6C02_tip);
        item_6C03.setItemTitle(getStr(R.string.HDF1_AutoLightSensitivity));
        item_6C03.setItemDialogStr(item_6C03_tip);
        item_6C04.setItemTitle(getStr(R.string.HDF1_InteLightSensitivity));
        item_6C04.setItemDialogStr(item_6C04_tip);
        item_6C05.setItemTitle(getStr(R.string.HDF1_RainbrushILL));
        item_6C05.setItemDialogStr(item_6C05_tip);
        item_6C06.setItemTitle(getStr(R.string.str_IntelliBeam));
        item_6C06.setItemDialogStr(item_6C06_tip);

        item_6B01.setItemTitle(getStr(R.string.HDF1_RemoteControlSystem));
        item_6B01.setItemDialogStr(item_6B01_tip);
        item_6B02.setItemTitle(getStr(R.string.HDF1_VoiceAlarmSystemVolume));
        item_6B02.setItemDialogStr(item_6B02_tip);
        item_6B03.setItemTitle(getStr(R.string.HDF1_RemoteControlDoorLockLight));
        item_6B03.setItemDialogStr(item_6B03_tip);
        item_6B04.setItemTitle(getStr(R.string.HDF1_RemoteControlDoorLockBuzzer));
        item_6B04.setItemDialogStr(item_6B04_tip);
        item_6B05.setItemTitle(getStr(R.string.honda_DoorUnlockMode));
        item_6B05.setItemDialogStr(item_6B05_tip);

        item_6D01.setItemTitle(getStr(R.string.HDF1_DoorRemoteLockHint));
        item_6D01.setItemDialogStr(item_6D01_tip);
        item_6D02.setItemTitle(getStr(R.string.HDF1_DoorAutoRelock));
        item_6D02.setItemDialogStr(item_6D02_tip);
        item_6D03.setItemTitle(getStr(R.string.HDF1_DoorLeavingLock));
        item_6D03.setItemDialogStr(item_6D03_tip);
        item_6D04.setItemTitle(getStr(R.string.HDF1_DoorAutoLock));
        item_6D04.setItemDialogStr(item_6D04_tip);
        item_6D05.setItemTitle(getStr(R.string.HDF1_DoorAutoUnlock));
        item_6D05.setItemDialogStr(item_6D05_tip);
        item_6D06.setItemTitle(getStr(R.string.OutMirror));
        item_6D06.setItemDialogStr(item_6D06_tip);
        item_6D07.setItemTitle(getStr(R.string.raise_hd_key_remote_unlock));
        item_6D07.setItemDialogStr(item_6D07_tip);
        item_6D08.setItemTitle(getStr(R.string.hw_gm_tele_win_ctrl));
        item_6D08.setItemDialogStr(item_6D08_tip);
        item_6D09.setItemTitle(getStr(R.string.str_lock_pre_set));
        item_6D09.setItemDialogStr(item_6D09_tip);
        item_6E01.setItemTitle(getStr(R.string.HDF1_FrontDangerAlarm));
        item_6E01.setItemDialogStr(item_6E01_tip);
        item_6E02.setItemTitle(getStr(R.string.HDF1_ACCFrontcarDectection));
        item_6E02.setItemDialogStr(item_6E02_tip);
        item_6E03.setItemTitle(getStr(R.string.HDF1_PauseLKAS));
        item_6E03.setItemDialogStr(item_6E03_tip);
        item_6E04.setItemTitle(getStr(R.string.HDF1_VehicleLaneDeviationFix));
        item_6E04.setItemDialogStr(item_6E04_tip);
        item_6E05.setItemTitle(getStr(R.string.HDF1_FractoryReset));
        item_6E05.setItemDialogStr(item_6E05_tip);
        item_6E06.setItemTitle(getStr(R.string.HDF1_ResetCarMaintainInfo));
        item_6E06.setItemDialogStr(item_6E06_tip);
        item_6E07.setItemTitle(getStr(R.string.HDF1_DriverAttemtion));
        item_6E07.setItemDialogStr(item_6E07_tip);
        item_6E08.setItemTitle(getStr(R.string.HDF1_UpheadAlarm));
        item_6E08.setItemDialogStr(item_6E08_tip);
        item_6E09.setItemTitle(getStr(R.string.HDF1_VehicleLaneAvoidDeviationSystem));
        item_6E09.setItemDialogStr(item_6E09_tip);
        item_6E0A.setItemTitle(getStr(R.string.str_straight_line_driving));
        item_6E0A.setItemDialogStr(item_6E0A_tip);
        item_6E0B.setItemTitle(getStr(R.string.CheryBlindAreaDetect));
        item_6E0B.setItemDialogStr(item_6E0B_tip);
        item_6E0C.setItemTitle(getStr(R.string.reset_maintenance));
        item_6E0C.setItemDialogStr(item_6E0C_tip);

        item_6F01.setItemTitle(getStr(R.string.HDF1_AdjustOutdoorTemperature));
        item_6F01.setItemDialogStr(item_6F01_tip);
        item_6F02.setItemTitle(getStr(R.string.HDF1_TripAResetTerm));
        item_6F02.setItemDialogStr(item_6F02_tip);
        item_6F03.setItemTitle(getStr(R.string.HDF1_TripBResetTerm));
        item_6F03.setItemDialogStr(item_6F03_tip);
        item_6F04.setItemTitle(getStr(R.string.HDF1_AdjustAlarmVolume));
        item_6F04.setItemDialogStr(item_6F04_tip);
        item_6F05.setItemTitle(getStr(R.string.HDF1_BacklightEnergyConservation));
        item_6F05.setItemDialogStr(item_6F05_tip);
        item_6F06.setItemTitle(getStr(R.string.HDF1_RotationRateHint));
        item_6F06.setItemDialogStr(item_6F06_tip);
        item_6F07.setItemTitle(getStr(R.string.HDF1_NewMessageTip));
        item_6F07.setItemDialogStr(item_6F07_tip);
        item_6F08.setItemTitle(getStr(R.string.HDF1_EngineAutoConservation));
        item_6F08.setItemDialogStr(item_6F08_tip);
        item_6F09.setItemTitle(getStr(R.string.HDF1_BackcarHintVoice));
        item_6F09.setItemDialogStr(item_6F09_tip);
        item_6F0A.setItemTitle(getStr(R.string.HDF1_SwitchLock));
        item_6F0A.setItemDialogStr(item_6F0A_tip);
        item_6F0B.setItemTitle(getStr(R.string.HDF1_DrivePostureRememberSeat));
        item_6F0B.setItemDialogStr(item_6F0B_tip);
        item_6F0C.setItemTitle(getStr(R.string.HDF1_DrivePostureSafetyBelt));
        item_6F0C.setItemDialogStr(item_6F0C_tip);
        item_6F0D.setItemTitle(getStr(R.string.HDF1_TransportTagRegonizeSystem));
        item_6F0D.setItemDialogStr(item_6F0D_tip);
        item_6F0E.setItemTitle(getStr(R.string.instrument_panel_config));
        item_6F0E.setItemDialogStr(item_6F0E_tip);
        item_6F0F.setItemTitle(getStr(R.string.hw_ford_warn));
        item_6F0F.setItemDialogStr(item_6F0F_tip);
        item_6F10.setItemTitle(getStr(R.string.turn_by_turn_display));
        item_6F10.setItemDialogStr(item_6F10_tip);
        item_6F11.setItemTitle(getStr(R.string.raise_seat_move));
        item_6F11.setItemDialogStr(item_6F11_tip);
        item_6F12.setItemTitle(getStr(R.string.str_rear_seat_warning));
        item_6F12.setItemDialogStr(item_6F12_tip);
        item_6F13.setItemTitle(getStr(R.string.turning_point_sign));
        item_6F13.setItemDialogStr(item_6F13_tip);
        item_6F14.setItemTitle(getStr(R.string.str_route_display));
        item_6F14.setItemDialogStr(item_6F14_tip);
        item_6F15.setItemTitle(getStr(R.string.str_traffic_sign_display));
        item_6F15.setItemDialogStr(item_6F15_tip);
        item_6F16.setItemTitle(getStr(R.string.str_traffic_sign_limit));
        item_6F16.setItemDialogStr(item_6F16_tip);
        item_6F17.setItemTitle(getStr(R.string.str_limit_warning_threshold));
        item_6F17.setItemDialogStr(item_6F17_tip);
        item_6F18.setItemTitle(getStr(R.string.HDF1_AdjustOutdoorTemperature) + "℉");
        item_6F18.setItemDialogStr(item_6F18_tip);
        item_6F19.setItemTitle(getStr(R.string.raise_hd_speed_unit));
        item_6F19.setItemDialogStr(item_6F19_tip);
        item_6F1A.setItemTitle(getStr(R.string.Peugeot_TempUnit));
        item_6F1A.setItemDialogStr(item_6F1A_tip);
        item_6F20.setItemTitle(getStr(R.string.display_mode));
        item_6F20.setItemDialogStr(str_6F20);
        item_6F21.setItemTitle(getStr(R.string.Doblo_ResetTripA));
        item_6F21.setItemDialogStr(str_6F21);
        item_6F22.setItemTitle(getStr(R.string.Doblo_ResetTripB));
        item_6F22.setItemDialogStr(str_6F22);
        item_6F23.setItemTitle(getStr(R.string.str_rear_power));
        item_6F23.setItemDialogStr(str_6F23);
        item_7A01.setItemTitle(getStr(R.string.HDF1_ReardoorRemote));
        item_7A01.setItemDialogStr(item_7A01_tip);
        item_7A02.setItemTitle(getStr(R.string.HDF1_ReardoorOutsideHandler));
        item_7A02.setItemDialogStr(item_7A02_tip);
        item_7A03.setItemTitle(getStr(R.string.str_back_box_induction));
        item_7A03.setItemDialogStr(item_7A03_tip);
        item_7A04.setItemTitle(getStr(R.string.str_auto_trunk_lid));
        item_7A04.setItemDialogStr(item_7A04_tip);

        item_9A01.setItemTitle(getStr(R.string.HDF1_Language));
        item_9A01.setItemDialogStr(item_9A01_tip);
        item_4B04.setItemTitle(getStr(R.string.HDF1_TPMSCheck));
        item_4B04.setItemDialogStr(item_4B04_tip);
        item_phoneCharge.setItemTitle(getStr(R.string.Mobile_phone_wireless_charging_tips));
        item_phoneCharge.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

        settingList.clear();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_Compound2
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_12_16CRV_H
                || CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HONDA_12_15Civic_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15Odessey_TW
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_18Odessey_TW
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15ODYSSEY_SubTop
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15_18_Odyssey_SMALL_MAX_360) {
            //settingList=addToSettingItem(settingList, item_F207);
            settingList = addToSettingItem(settingList, item_9A01);
            settingList = addToSettingItem(settingList, item_F20F);
            settingList = addToSettingItem(settingList, item_F214);
            settingList = addToSettingItem(settingList, item_F213);
            settingList = addToSettingItem(settingList, item_F212);
            settingList = addToSettingItem(settingList, item_F211);
            settingList = addToSettingItem(settingList, item_F210);
            settingList = addToSettingItem(settingList, item_F20D);
            settingList = addToSettingItem(settingList, item_F20D_2);
            settingList = addToSettingItem(settingList, item_F20D_3);
            settingList = addToSettingItem(settingList, item_F20D_4);
        } else {

            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_20_VE1
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22CIVI
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_21FIT
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22CRIDE) {
                //十字路口
                item_F214.setVisible(false);
                item_F213.setVisible(false);
                item_F212.setVisible(false);
                item_F211.setVisible(false);
                item_F210.setVisible(false);
                //全影像系统状态
                item_F20D.setVisible(false);
                item_F20D_2.setVisible(false);
                item_F20D_3.setVisible(false);
                item_F20D_4.setVisible(false);
                item_6C06.setVisible(false);
                item_6B05.setVisible(false);
                item_6D07.setVisible(false);
                item_6E09.setVisible(false);
                item_6E0C.setVisible(false);
            }

            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_19SPIRIOR) {
//                item_6D04.setVisible(false);
//                item_6D05.setVisible(false);
//                item_6D06.setVisible(false);
                item_F20E.setVisible(false);
                item_6F12.setVisible(false);
                item_6F13.setVisible(false);
                item_7A03.setVisible(false);
                item_6F0F.setVisible(false);
                item_6F10.setVisible(false);
                item_6C06.setVisible(false);
                item_6B05.setVisible(false);
                item_6D07.setVisible(false);
                item_6E09.setVisible(false);
                item_6E0C.setVisible(false);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_20_VE1) {
//                item_6D04.setVisible(false);
//                item_6D05.setVisible(false);
//                item_6D06.setVisible(false);
                item_F20E.setVisible(false);
                item_6F11.setVisible(false);
                item_6F12.setVisible(false);
                item_7A03.setVisible(false);
                item_7A04.setVisible(false);
                item_6F0F.setVisible(false);
                item_6F10.setVisible(false);
                item_6C06.setVisible(false);
                item_6B05.setVisible(false);
                item_6D07.setVisible(false);
                item_6E09.setVisible(false);
                item_6E0C.setVisible(false);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_21CRV
                    ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_HRV_Oceania
                    ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_17_21STEPWGN
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22STEP_SWG
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_20ODYSSEY_MACAO) {
//                item_6D04.setVisible(false);
//                item_6D05.setVisible(false);
//                item_6D06.setVisible(false);
                item_6F12.setVisible(false);
                item_6F13.setVisible(false);
                item_6F11.setVisible(false);
                item_F20E.setVisible(false);
                item_7A03.setVisible(false);
                item_7A04.setVisible(false);
                item_6F0F.setVisible(false);
                item_6F10.setVisible(false);
                item_6C06.setVisible(false);
                item_6B05.setVisible(false);
                item_6D07.setVisible(false);
                item_6E09.setVisible(false);
                item_6E0C.setVisible(false);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_21HY) {
//                item_6D04.setVisible(false);
//                item_6D05.setVisible(false);
                item_6F12.setVisible(false);
                item_6F13.setVisible(false);
                item_6F11.setVisible(false);
                item_F20E.setVisible(false);
                item_7A04.setVisible(false);
                item_6F0F.setVisible(false);
                item_6F10.setVisible(false);
                item_6C06.setVisible(false);
                item_6B05.setVisible(false);
                item_6D07.setVisible(false);
                item_6E09.setVisible(false);
                item_6E0C.setVisible(false);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22CIVI) {
                item_7A03.setVisible(false);
                item_7A04.setVisible(false);
                item_6F13.setVisible(false);
                item_6F11.setVisible(false);
//                item_6D04.setVisible(false);
//                item_6D05.setVisible(false);
//                item_6D06.setVisible(false);
                item_F20E.setVisible(false);
                item_6F06.setVisible(false);
                item_6F10.setVisible(false);
                item_6C06.setVisible(false);
                item_6B05.setVisible(false);
                item_6D07.setVisible(false);
                item_6E09.setVisible(false);
                item_6E0C.setVisible(false);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22YAGE) {
//                item_6D04.setVisible(false);
//                item_6D05.setVisible(false);
                item_6F13.setVisible(false);
                item_6F11.setVisible(false);
                item_F20E.setVisible(false);
                item_7A03.setVisible(false);
                item_7A04.setVisible(false);
                item_6F0F.setVisible(false);
                item_6F10.setVisible(false);
                item_6C06.setVisible(false);
                item_6B05.setVisible(false);
                item_6D07.setVisible(false);
                item_6E09.setVisible(false);
                item_6E0C.setVisible(false);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_22CRIDE) {
                item_7A03.setVisible(false);
                item_7A04.setVisible(false);
                item_F20E.setVisible(false);
//                item_6D04.setVisible(false);
//                item_6D05.setVisible(false);
//                item_6D06.setVisible(false);
                item_6F0F.setVisible(false);
                item_6F10.setVisible(false);
                item_6C06.setVisible(false);
                item_6B05.setVisible(false);
                item_6D07.setVisible(false);
                item_6E09.setVisible(false);
                item_6E0C.setVisible(false);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_21FIT) {
//                item_6D04.setVisible(false);
//                item_6D05.setVisible(false);
//                item_6D06.setVisible(false);
                item_F20E.setVisible(false);
                item_6F13.setVisible(false);
                item_6F11.setVisible(false);
                item_6F14.setVisible(false);
                item_6F12.setVisible(false);
                item_6F0F.setVisible(false);
                item_6F10.setVisible(false);
                item_6C06.setVisible(false);
                item_6B05.setVisible(false);
                item_6D07.setVisible(false);
                item_6E09.setVisible(false);
                item_6E0C.setVisible(false);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_23XRV) {
                item_6F0D.setVisible(false);
                item_6F0E.setVisible(false);
                item_6F0F.setVisible(false);
                item_6F10.setVisible(false);
                item_6F11.setVisible(false);
                item_6F13.setVisible(false);
                item_6B05.setVisible(false);
                item_6D07.setVisible(false);
                item_6E09.setVisible(false);
                item_6E0C.setVisible(false);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_18_Present_Clarity) {
                item_6B01.setVisible(false);
                item_6B02.setVisible(false);
                item_6E04.setVisible(false);
                item_6E07.setVisible(false);
                item_6E08.setVisible(false);
                item_6E0A.setVisible(false);
                item_6E0B.setVisible(false);
                item_6F06.setVisible(false);
                item_6F08.setVisible(false);
                item_6F0A.setVisible(false);
                item_6F0B.setVisible(false);
                item_6F0C.setVisible(false);
                item_6F0D.setVisible(false);
                item_6F0F.setVisible(false);
                item_6F11.setVisible(false);
                item_6F12.setVisible(false);
                item_6F13.setVisible(false);
                item_6F14.setVisible(false);
                item_6F15.setVisible(false);
                item_6F16.setVisible(false);
                item_6F17.setVisible(false);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_23_24_Breeze) {
                item_6D06.setVisible(false);
                item_6D05.setVisible(false);
                item_6D04.setVisible(false);
            }
        }

        settingList = addToSettingItem(settingList, item_F2F2);
        settingList = addToSettingItem(settingList, item_F206);
        settingList = addToSettingItem(settingList, item_F207);
        settingList = addToSettingItem(settingList, item_F208);
        settingList = addToSettingItem(settingList, item_F20C);
        settingList = addToSettingItem(settingList, item_F20C_2);
        settingList = addToSettingItem(settingList, item_F20D);
        settingList = addToSettingItem(settingList, item_F20D_2);
        settingList = addToSettingItem(settingList, item_F20D_3);
        settingList = addToSettingItem(settingList, item_F20D_4);
        settingList = addToSettingItem(settingList, item_F20E);
        settingList = addToSettingItem(settingList, item_F20F);
        settingList = addToSettingItem(settingList, item_F210);
        settingList = addToSettingItem(settingList, item_F211);
        settingList = addToSettingItem(settingList, item_F212);
        settingList = addToSettingItem(settingList, item_F213);
        settingList = addToSettingItem(settingList, item_F214);
        settingList = addToSettingItem(settingList, item_F215);

        settingList = addToSettingItem(settingList, item_6C01);
        settingList = addToSettingItem(settingList, item_6C02);
        settingList = addToSettingItem(settingList, item_6C03);
        settingList = addToSettingItem(settingList, item_6C04);
        settingList = addToSettingItem(settingList, item_6C05);
        settingList = addToSettingItem(settingList, item_6C06);


        settingList = addToSettingItem(settingList, item_6B01);
        settingList = addToSettingItem(settingList, item_6B02);
        settingList = addToSettingItem(settingList, item_6B03);
        settingList = addToSettingItem(settingList, item_6B04);
        settingList = addToSettingItem(settingList, item_6B05);


        settingList = addToSettingItem(settingList, item_6D01);
        settingList = addToSettingItem(settingList, item_6D02);
        settingList = addToSettingItem(settingList, item_6D03);
        settingList = addToSettingItem(settingList, item_6D04);
        settingList = addToSettingItem(settingList, item_6D05);
        settingList = addToSettingItem(settingList, item_6D06);
        settingList = addToSettingItem(settingList, item_6D07);
        settingList = addToSettingItem(settingList, item_6D08);
        settingList = addToSettingItem(settingList, item_6D09);

        settingList = addToSettingItem(settingList, item_6E01);
        settingList = addToSettingItem(settingList, item_6E02);
        settingList = addToSettingItem(settingList, item_6E03);
        settingList = addToSettingItem(settingList, item_6E04);
        settingList = addToSettingItem(settingList, item_6E05);
        settingList = addToSettingItem(settingList, item_6E06);
        settingList = addToSettingItem(settingList, item_6E07);
        settingList = addToSettingItem(settingList, item_6E08);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HDF1) {
            settingList = addToSettingItem(settingList, item_6E09);
        }
        settingList = addToSettingItem(settingList, item_6E0A);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_23XRV) {
            settingList = addToSettingItem(settingList, item_6E0B);
        }
        settingList = addToSettingItem(settingList, item_6E09);
        settingList = addToSettingItem(settingList, item_6E0B);
        settingList = addToSettingItem(settingList, item_6E0C);


        settingList = addToSettingItem(settingList, item_6F01);
        settingList = addToSettingItem(settingList, item_6F02);
        settingList = addToSettingItem(settingList, item_6F03);
        settingList = addToSettingItem(settingList, item_6F04);
        settingList = addToSettingItem(settingList, item_6F05);
        settingList = addToSettingItem(settingList, item_6F06);
        settingList = addToSettingItem(settingList, item_6F07);
        settingList = addToSettingItem(settingList, item_6F08);
        settingList = addToSettingItem(settingList, item_6F09);
        settingList = addToSettingItem(settingList, item_6F0A);
        settingList = addToSettingItem(settingList, item_6F0B);
        settingList = addToSettingItem(settingList, item_6F0C);
        settingList = addToSettingItem(settingList, item_6F0D);
        settingList = addToSettingItem(settingList, item_6F0E);
        settingList = addToSettingItem(settingList, item_6F0F);
        settingList = addToSettingItem(settingList, item_6F10);
        settingList = addToSettingItem(settingList, item_6F11);
        settingList = addToSettingItem(settingList, item_6F12);
        settingList = addToSettingItem(settingList, item_6F13);
        settingList = addToSettingItem(settingList, item_6F14);
        settingList = addToSettingItem(settingList, item_6F15);
        settingList = addToSettingItem(settingList, item_6F16);
        settingList = addToSettingItem(settingList, item_6F17);
        settingList = addToSettingItem(settingList, item_6F18);
        settingList = addToSettingItem(settingList, item_6F19);
        settingList = addToSettingItem(settingList, item_6F1A);
        settingList = addToSettingItem(settingList, item_6F20);
        settingList = addToSettingItem(settingList, item_6F21);
        settingList = addToSettingItem(settingList, item_6F22);
        settingList = addToSettingItem(settingList, item_6F23);

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_23XRV) {
            settingList = addToSettingItem(settingList, item_6F15);
            settingList = addToSettingItem(settingList, item_6F16);
            settingList = addToSettingItem(settingList, item_6F17);
        }
        settingList = addToSettingItem(settingList, item_7A01);
        settingList = addToSettingItem(settingList, item_7A02);
        settingList = addToSettingItem(settingList, item_7A03);
        settingList = addToSettingItem(settingList, item_7A04);
        settingList = addToSettingItem(settingList, item_9A01);
        settingList = addToSettingItem(settingList, item_4B04);
        settingList = addToSettingItem(settingList, item_phoneCharge);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Language))) {
            item_9A01.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_TPMSCheck))) {
            item_4B04.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.reset_maintenance))) {
            item_6E0C.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_ClearHistoryOilInfo))) {
            sendStringCmd("02F206ff");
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
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x01, 0x01);
                } else {
                    SendAirCMD(0x01, 0x00);
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getACFlag() == 1) {
                        SendAirCMD(0x02, 0x00);
                    } else {
                        SendAirCMD(0x02, 0x01);
                    }
                }
                break;
            case R.id.air_set_sync:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x03, 0x01);
                } else {
                    SendAirCMD(0x03, 0x00);
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x04, 0x01);
                } else {
                    SendAirCMD(0x04, 0x00);
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x05, 0x01);
                } else {
                    SendAirCMD(0x05, 0x00);
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x06, 0x01);
                } else {
                    SendAirCMD(0x06, 0x00);
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x07, 0x01);
                } else {
                    SendAirCMD(0x07, 0x00);
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x0D, 0x01);
                } else {
                    SendAirCMD(0x0D, 0x00);
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x0E, 0x01);
                } else {
                    SendAirCMD(0x0E, 0x00);
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x0F, 0x01);
                } else {
                    SendAirCMD(0x0F, 0x00);
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x10, 0x01);
                } else {
                    SendAirCMD(0x10, 0x00);
                }
                break;
            case R.id.air_set_left_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x11, 0x01);
                } else {
                    SendAirCMD(0x11, 0x00);
                }
                break;
            case R.id.air_set_right_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x12, 0x01);
                } else {
                    SendAirCMD(0x12, 0x00);
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x09, 0x01);
                } else {
                    SendAirCMD(0x09, 0x00);
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x0A, 0x01);
                } else {
                    SendAirCMD(0x0A, 0x00);
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x17, 0x01);
                } else {
                    SendAirCMD(0x17, 0x00);
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x18, 0x01);
                } else {
                    SendAirCMD(0x18, 0x00);
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getWind_level() < air_obj.getWindLevMax()) {
                        SendAirCMD(0x19, air_obj.getWind_level() + 1);
                    }
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getWind_level() > 0) {
                        SendAirCMD(0x19, air_obj.getWind_level() - 1);
                    }
                }
                break;
            case R.id.air_set_air_off_on_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x2E, 0x01);
                } else {
                    SendAirCMD(0x2E, 0x00);
                }
                break;
            case R.id.air_set_rear_lock:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x22, 0x01);
                } else {
                    SendAirCMD(0x22, 0x00);
                }
                break;
            case R.id.air_set_left_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x13, 0x01);
                } else {
                    SendAirCMD(0x13, 0x00);
                }
                break;
            case R.id.air_set_right_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x14, 0x01);
                } else {
                    SendAirCMD(0x14, 0x00);
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x1E, 0x01);
                } else {
                    SendAirCMD(0x1E, 0x00);
                }
                break;
            case R.id.air_set_left_t_add_rear:
            case R.id.air_set_right_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x20, 0x01);
                } else {
                    SendAirCMD(0x20, 0x00);
                }
                break;
            case R.id.air_set_left_t_dec_rear:
            case R.id.air_set_right_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x21, 0x01);
                } else {
                    SendAirCMD(0x21, 0x00);
                }
                break;
            case R.id.air_set_fan_add_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x2A, 0x01);
                } else {
                    SendAirCMD(0x2A, 0x00);
                }
                break;
            case R.id.air_set_fan_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x2B, 0x01);
                } else {
                    SendAirCMD(0x2B, 0x00);
                }
                break;
            case R.id.air_set_auto_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x42, 0x01);
                } else {
                    SendAirCMD(0x42, 0x00);
                }
                break;
            case R.id.air_set_wind_down_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x51, 0x01);
                } else {
                    SendAirCMD(0x51, 0x00);
                }
                break;
            case R.id.air_set_wind_palle_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x52, 0x01);
                } else {
                    SendAirCMD(0x52, 0x00);
                }
                break;
            case R.id.air_set_wind_pall_down_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    SendAirCMD(0x53, 0x01);
                } else {
                    SendAirCMD(0x53, 0x00);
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
        sendCmdToCan(data, data.length);
    }
}
